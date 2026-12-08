-- ============================================================================
-- SOLEDISTRICT. — Migrasi 003: Fungsi PostgreSQL RPC Atomik
-- Menjamin atomisitas checkout, reservasi, penerimaan, penolakan, dan stok.
-- ============================================================================

-- 1. RPC Checkout Atomik (validasi ulang harga/promo/voucher/stok di server)
CREATE OR REPLACE FUNCTION public.checkout_pesanan(
    p_idempotency_key TEXT,
    p_nama_penerima TEXT,
    p_telepon TEXT,
    p_alamat TEXT,
    p_metode_pembayaran TEXT,
    p_bank_simulasi TEXT,
    p_kode_voucher TEXT,
    p_varian_ids TEXT[]
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    v_uid UUID := auth.uid();
    v_existing_trx_id TEXT;
    v_keranjang_id TEXT;
    v_trx_id TEXT;
    v_nomor_pesanan TEXT;
    v_pay_id TEXT;
    v_ref_simulasi TEXT;
    v_status_simulasi TEXT;
    v_subtotal_asli BIGINT := 0;
    v_diskon_produk BIGINT := 0;
    v_subtotal_setelah_promo BIGINT := 0;
    v_diskon_voucher BIGINT := 0;
    v_ongkir BIGINT := 20000;
    v_total BIGINT := 0;
    v_voucher RECORD;
    v_voucher_id TEXT := NULL;
    v_kode_voucher_clean TEXT := upper(trim(COALESCE(p_kode_voucher, '')));
    v_metode TEXT := upper(trim(COALESCE(p_metode_pembayaran, '')));
    v_item RECORD;
    v_potongan_item BIGINT;
    v_harga_akhir BIGINT;
    v_jumlah_item INTEGER := 0;
    v_tgl DATE := CURRENT_DATE;
BEGIN
    IF v_uid IS NULL THEN
        RAISE EXCEPTION 'Sesi tidak valid. Silakan login kembali.';
    END IF;

    IF trim(COALESCE(p_idempotency_key, '')) = '' THEN
        RAISE EXCEPTION 'Idempotency key wajib dikirim.';
    END IF;

    IF trim(COALESCE(p_nama_penerima, '')) = '' OR trim(COALESCE(p_alamat, '')) = '' THEN
        RAISE EXCEPTION 'Nama penerima dan alamat pengiriman wajib diisi.';
    END IF;

    IF v_metode NOT IN ('QRIS', 'BANK', 'COD') THEN
        RAISE EXCEPTION 'Metode pembayaran tidak valid: %', v_metode;
    END IF;

    IF p_varian_ids IS NULL OR array_length(p_varian_ids, 1) IS NULL THEN
        RAISE EXCEPTION 'Pilih minimal satu item keranjang untuk checkout.';
    END IF;

    -- Idempotency: jika key yang sama sudah pernah sukses oleh user ini, kembalikan ID lama
    SELECT id INTO v_existing_trx_id
    FROM public.transaksi
    WHERE idempotency_key = p_idempotency_key AND customer_id = v_uid;

    IF v_existing_trx_id IS NOT NULL THEN
        RETURN jsonb_build_object('transaksi_id', v_existing_trx_id, 'idempotent', TRUE);
    END IF;

    SELECT id INTO v_keranjang_id
    FROM public.keranjang
    WHERE customer_id = v_uid;

    IF v_keranjang_id IS NULL THEN
        RAISE EXCEPTION 'Keranjang pelanggan tidak ditemukan.';
    END IF;

    v_trx_id := 'TRX-' || upper(replace(gen_random_uuid()::text, '-', ''));
    v_nomor_pesanan := 'SD-' || to_char(now(), 'YYYYMMDD') || '-' || upper(left(replace(gen_random_uuid()::text, '-', ''), 6));

    -- Lock seluruh varian yang dipesan dalam urutan ID deterministik (cegah deadlock)
    FOR v_item IN
        SELECT
            dk.id AS dk_id,
            dk.jumlah,
            vb.id AS varian_id,
            vb.sku,
            vb.ukuran,
            vb.warna,
            vb.stok_fisik,
            vb.stok_reservasi,
            vb.aktif AS varian_aktif,
            b.id AS barang_id,
            b.nama AS nama_barang,
            b.harga AS harga_asli,
            b.aktif AS barang_aktif,
            m.nama AS nama_merek,
            k.nama AS nama_kategori
        FROM public.detail_keranjang dk
        JOIN public.varian_barang vb ON vb.id = dk.varian_id
        JOIN public.barang b ON b.id = vb.barang_id
        JOIN public.merek m ON m.id = b.merek_id
        JOIN public.kategori k ON k.id = b.kategori_id
        WHERE dk.keranjang_id = v_keranjang_id
          AND dk.varian_id = ANY(p_varian_ids)
        ORDER BY vb.id
        FOR UPDATE OF vb
    LOOP
        v_jumlah_item := v_jumlah_item + 1;

        IF NOT v_item.barang_aktif OR NOT v_item.varian_aktif THEN
            RAISE EXCEPTION 'Produk % (% / EU %) sudah tidak aktif.',
                v_item.nama_barang, v_item.warna, v_item.ukuran;
        END IF;

        IF (v_item.stok_fisik - v_item.stok_reservasi) < v_item.jumlah THEN
            RAISE EXCEPTION 'Stok tidak mencukupi untuk SKU %. Tersedia: %, diminta: %.',
                v_item.sku, (v_item.stok_fisik - v_item.stok_reservasi), v_item.jumlah;
        END IF;

        -- Hitung diskon promo aktif produk (terbesar jika ada lebih dari satu)
        SELECT COALESCE(MAX(
            CASE
                WHEN pr.tipe_diskon = 'PERSEN' THEN LEAST(v_item.harga_asli, (v_item.harga_asli * pr.nilai_diskon) / 100)
                ELSE LEAST(v_item.harga_asli, pr.nilai_diskon)
            END
        ), 0)
        INTO v_potongan_item
        FROM public.promo pr
        WHERE pr.barang_id = v_item.barang_id
          AND pr.aktif = TRUE
          AND v_tgl BETWEEN pr.tanggal_mulai AND pr.tanggal_berakhir;

        v_harga_akhir := GREATEST(0, v_item.harga_asli - v_potongan_item);
        v_subtotal_asli := v_subtotal_asli + (v_item.harga_asli * v_item.jumlah);
        v_diskon_produk := v_diskon_produk + (v_potongan_item * v_item.jumlah);
    END LOOP;

    IF v_jumlah_item = 0 THEN
        RAISE EXCEPTION 'Item yang dipilih tidak ditemukan di keranjang Anda.';
    END IF;

    v_subtotal_setelah_promo := GREATEST(0, v_subtotal_asli - v_diskon_produk);

    -- Validasi voucher opsional atas subtotal setelah promo produk (tidak memotong ongkir)
    IF v_kode_voucher_clean <> '' THEN
        SELECT * INTO v_voucher
        FROM public.voucher
        WHERE kode = v_kode_voucher_clean;

        IF NOT FOUND THEN
            RAISE EXCEPTION 'Kode voucher % tidak ditemukan.', v_kode_voucher_clean;
        END IF;
        IF NOT v_voucher.aktif OR v_tgl < v_voucher.tanggal_mulai OR v_tgl > v_voucher.tanggal_berakhir THEN
            RAISE EXCEPTION 'Voucher % tidak aktif atau sudah kedaluwarsa.', v_kode_voucher_clean;
        END IF;
        IF v_subtotal_setelah_promo < v_voucher.minimum_pembelian THEN
            RAISE EXCEPTION 'Minimal pembelian untuk voucher % adalah Rp%.', v_kode_voucher_clean, v_voucher.minimum_pembelian;
        END IF;

        IF v_voucher.tipe_diskon = 'PERSEN' THEN
            v_diskon_voucher := (v_subtotal_setelah_promo * v_voucher.nilai_diskon) / 100;
        ELSE
            v_diskon_voucher := v_voucher.nilai_diskon;
        END IF;

        IF v_voucher.maksimum_potongan IS NOT NULL THEN
            v_diskon_voucher := LEAST(v_diskon_voucher, v_voucher.maksimum_potongan);
        END IF;

        v_diskon_voucher := LEAST(v_subtotal_setelah_promo, GREATEST(0, v_diskon_voucher));
        v_voucher_id := v_voucher.id;
    END IF;

    v_total := GREATEST(0, v_subtotal_setelah_promo - v_diskon_voucher) + v_ongkir;

    -- Insert header transaksi
    INSERT INTO public.transaksi (
        id, nomor_pesanan, idempotency_key, customer_id, status,
        nama_penerima_snapshot, telepon_snapshot, alamat_snapshot,
        metode_pembayaran, voucher_id, kode_voucher,
        subtotal_asli, diskon_produk, diskon_voucher, ongkir, total
    ) VALUES (
        v_trx_id, v_nomor_pesanan, p_idempotency_key, v_uid, 'MENUNGGU',
        trim(p_nama_penerima), trim(COALESCE(p_telepon, '')), trim(p_alamat),
        v_metode, v_voucher_id, v_kode_voucher_clean,
        v_subtotal_asli, v_diskon_produk, v_diskon_voucher, v_ongkir, v_total
    );

    -- Insert snapshot detail transaksi dan reservasi stok atomik
    FOR v_item IN
        SELECT
            dk.id AS dk_id,
            dk.jumlah,
            vb.id AS varian_id,
            vb.sku,
            vb.ukuran,
            vb.warna,
            b.id AS barang_id,
            b.nama AS nama_barang,
            b.harga AS harga_asli,
            m.nama AS nama_merek,
            k.nama AS nama_kategori
        FROM public.detail_keranjang dk
        JOIN public.varian_barang vb ON vb.id = dk.varian_id
        JOIN public.barang b ON b.id = vb.barang_id
        JOIN public.merek m ON m.id = b.merek_id
        JOIN public.kategori k ON k.id = b.kategori_id
        WHERE dk.keranjang_id = v_keranjang_id
          AND dk.varian_id = ANY(p_varian_ids)
        ORDER BY vb.id
    LOOP
        SELECT COALESCE(MAX(
            CASE
                WHEN pr.tipe_diskon = 'PERSEN' THEN LEAST(v_item.harga_asli, (v_item.harga_asli * pr.nilai_diskon) / 100)
                ELSE LEAST(v_item.harga_asli, pr.nilai_diskon)
            END
        ), 0)
        INTO v_potongan_item
        FROM public.promo pr
        WHERE pr.barang_id = v_item.barang_id
          AND pr.aktif = TRUE
          AND v_tgl BETWEEN pr.tanggal_mulai AND pr.tanggal_berakhir;

        v_harga_akhir := GREATEST(0, v_item.harga_asli - v_potongan_item);

        INSERT INTO public.detail_transaksi (
            id, transaksi_id, barang_id, varian_id,
            sku_snapshot, nama_barang_snapshot, merek_snapshot, kategori_snapshot,
            ukuran_snapshot, warna_snapshot, harga_asli_snapshot, harga_akhir_snapshot,
            jumlah, subtotal
        ) VALUES (
            'DET-' || upper(replace(gen_random_uuid()::text, '-', '')),
            v_trx_id, v_item.barang_id, v_item.varian_id,
            v_item.sku, v_item.nama_barang, v_item.nama_merek, v_item.nama_kategori,
            v_item.ukuran, v_item.warna, v_item.harga_asli, v_harga_akhir,
            v_item.jumlah, (v_harga_akhir * v_item.jumlah)
        );

        UPDATE public.varian_barang
        SET stok_reservasi = stok_reservasi + v_item.jumlah
        WHERE id = v_item.varian_id;

        DELETE FROM public.detail_keranjang WHERE id = v_item.dk_id;
    END LOOP;

    -- Buat catatan simulasi pembayaran
    v_pay_id := 'PAY-' || upper(replace(gen_random_uuid()::text, '-', ''));
    IF v_metode = 'QRIS' THEN
        v_ref_simulasi := 'QRIS-SD-' || upper(left(replace(v_trx_id, 'TRX-', ''), 10));
        v_status_simulasi := 'SIMULASI_QRIS_TERCATAT';
    ELSIF v_metode = 'BANK' THEN
        v_ref_simulasi := 'VA-SD-' || upper(left(replace(v_trx_id, 'TRX-', ''), 10));
        v_status_simulasi := 'SIMULASI_TRANSFER_TERCATAT';
    ELSE
        v_ref_simulasi := 'COD-SD-' || upper(left(replace(v_trx_id, 'TRX-', ''), 10));
        v_status_simulasi := 'MENUNGGU_BAYAR_DI_TEMPAT';
    END IF;

    INSERT INTO public.pembayaran (
        id, transaksi_id, metode, nama_bank_simulasi, nominal, status_simulasi, referensi_simulasi
    ) VALUES (
        v_pay_id, v_trx_id, v_metode, COALESCE(trim(p_bank_simulasi), ''),
        v_total, v_status_simulasi, v_ref_simulasi
    );

    RETURN jsonb_build_object(
        'transaksi_id', v_trx_id,
        'nomor_pesanan', v_nomor_pesanan,
        'total', v_total,
        'referensi_simulasi', v_ref_simulasi,
        'idempotent', FALSE
    );
END;
$$;

-- 2. RPC Admin Menerima Transaksi Atomik (kurangi stok fisik & reservasi, terbitkan 1 invoice)
CREATE OR REPLACE FUNCTION public.terima_transaksi(p_transaksi_id TEXT)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    v_trx RECORD;
    v_det RECORD;
    v_pay_id TEXT;
    v_inv_id TEXT;
    v_nomor_inv TEXT;
BEGIN
    IF NOT public.is_admin() THEN
        RAISE EXCEPTION 'Hanya admin yang berwenang menerima transaksi.';
    END IF;

    SELECT * INTO v_trx
    FROM public.transaksi
    WHERE id = p_transaksi_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Transaksi % tidak ditemukan.', p_transaksi_id;
    END IF;

    IF v_trx.status <> 'MENUNGGU' THEN
        RAISE EXCEPTION 'Transaksi % berstatus % dan tidak dapat diterima lagi.', v_trx.nomor_pesanan, v_trx.status;
    END IF;

    FOR v_det IN
        SELECT dt.varian_id, dt.jumlah, vb.stok_fisik, vb.stok_reservasi, vb.sku
        FROM public.detail_transaksi dt
        JOIN public.varian_barang vb ON vb.id = dt.varian_id
        WHERE dt.transaksi_id = p_transaksi_id
        ORDER BY vb.id
        FOR UPDATE OF vb
    LOOP
        IF v_det.stok_fisik < v_det.jumlah OR v_det.stok_reservasi < v_det.jumlah THEN
            RAISE EXCEPTION 'Invarian stok tidak konsisten pada SKU %.', v_det.sku;
        END IF;

        UPDATE public.varian_barang
        SET stok_fisik = stok_fisik - v_det.jumlah,
            stok_reservasi = stok_reservasi - v_det.jumlah
        WHERE id = v_det.varian_id;
    END LOOP;

    UPDATE public.transaksi
    SET status = 'DITERIMA',
        tanggal_diputuskan = now()
    WHERE id = p_transaksi_id;

    -- COD tidak dianggap lunas otomatis hanya karena pesanan diterima
    UPDATE public.pembayaran
    SET status_simulasi = CASE
            WHEN metode = 'COD' THEN 'MENUNGGU_BAYAR_DI_TEMPAT'
            ELSE 'TERVERIFIKASI_ADMIN'
        END
    WHERE transaksi_id = p_transaksi_id
    RETURNING id INTO v_pay_id;

    v_inv_id := 'INV-' || upper(replace(gen_random_uuid()::text, '-', ''));
    v_nomor_inv := 'INV-' || v_trx.nomor_pesanan;

    INSERT INTO public.invoice (id, nomor_invoice, transaksi_id, pembayaran_id)
    VALUES (v_inv_id, v_nomor_inv, p_transaksi_id, v_pay_id);

    RETURN jsonb_build_object(
        'invoice_id', v_inv_id,
        'nomor_invoice', v_nomor_inv,
        'transaksi_id', p_transaksi_id,
        'status', 'DITERIMA'
    );
END;
$$;

-- 3. RPC Admin Menolak Transaksi Atomik (lepaskan reservasi, wajib alasan, tanpa invoice)
CREATE OR REPLACE FUNCTION public.tolak_transaksi(p_transaksi_id TEXT, p_alasan TEXT)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    v_trx RECORD;
    v_det RECORD;
    v_alasan TEXT := trim(COALESCE(p_alasan, ''));
BEGIN
    IF NOT public.is_admin() THEN
        RAISE EXCEPTION 'Hanya admin yang berwenang menolak transaksi.';
    END IF;

    IF char_length(v_alasan) < 5 THEN
        RAISE EXCEPTION 'Alasan penolakan wajib diisi minimal 5 karakter.';
    END IF;

    SELECT * INTO v_trx
    FROM public.transaksi
    WHERE id = p_transaksi_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Transaksi % tidak ditemukan.', p_transaksi_id;
    END IF;

    IF v_trx.status <> 'MENUNGGU' THEN
        RAISE EXCEPTION 'Transaksi % berstatus % dan tidak dapat ditolak lagi.', v_trx.nomor_pesanan, v_trx.status;
    END IF;

    FOR v_det IN
        SELECT dt.varian_id, dt.jumlah
        FROM public.detail_transaksi dt
        JOIN public.varian_barang vb ON vb.id = dt.varian_id
        WHERE dt.transaksi_id = p_transaksi_id
        ORDER BY vb.id
        FOR UPDATE OF vb
    LOOP
        UPDATE public.varian_barang
        SET stok_reservasi = GREATEST(0, stok_reservasi - v_det.jumlah)
        WHERE id = v_det.varian_id;
    END LOOP;

    UPDATE public.transaksi
    SET status = 'DITOLAK',
        alasan_penolakan = v_alasan,
        tanggal_diputuskan = now()
    WHERE id = p_transaksi_id;

    UPDATE public.pembayaran
    SET status_simulasi = 'DIBATALKAN'
    WHERE transaksi_id = p_transaksi_id;

    RETURN jsonb_build_object(
        'transaksi_id', p_transaksi_id,
        'status', 'DITOLAK',
        'alasan_penolakan', v_alasan
    );
END;
$$;

-- 4. RPC Penyesuaian Stok Fisik Admin (tidak boleh di bawah stok reservasi)
CREATE OR REPLACE FUNCTION public.sesuaikan_stok_fisik(p_varian_id TEXT, p_stok_fisik_baru INTEGER)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    v_var RECORD;
BEGIN
    IF NOT public.is_admin() THEN
        RAISE EXCEPTION 'Hanya admin yang berwenang menyesuaikan stok.';
    END IF;

    IF p_stok_fisik_baru < 0 THEN
        RAISE EXCEPTION 'Stok fisik tidak boleh negatif.';
    END IF;

    SELECT * INTO v_var
    FROM public.varian_barang
    WHERE id = p_varian_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Varian % tidak ditemukan.', p_varian_id;
    END IF;

    IF p_stok_fisik_baru < v_var.stok_reservasi THEN
        RAISE EXCEPTION 'Stok fisik (%) tidak boleh di bawah stok reservasi aktif (%).',
            p_stok_fisik_baru, v_var.stok_reservasi;
    END IF;

    UPDATE public.varian_barang
    SET stok_fisik = p_stok_fisik_baru
    WHERE id = p_varian_id;

    RETURN jsonb_build_object(
        'varian_id', p_varian_id,
        'stok_fisik', p_stok_fisik_baru,
        'stok_reservasi', v_var.stok_reservasi,
        'stok_tersedia', p_stok_fisik_baru - v_var.stok_reservasi
    );
END;
$$;

-- Hak eksekusi RPC ketat: hanya pengguna terautentikasi
REVOKE ALL ON FUNCTION public.checkout_pesanan(TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT[]) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.checkout_pesanan(TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT[]) TO authenticated;

REVOKE ALL ON FUNCTION public.terima_transaksi(TEXT) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.terima_transaksi(TEXT) TO authenticated;

REVOKE ALL ON FUNCTION public.tolak_transaksi(TEXT, TEXT) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.tolak_transaksi(TEXT, TEXT) TO authenticated;

REVOKE ALL ON FUNCTION public.sesuaikan_stok_fisik(TEXT, INTEGER) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.sesuaikan_stok_fisik(TEXT, INTEGER) TO authenticated;

-- 5. Prosedur administratif promosi akun menjadi ADMIN (HANYA dijalankan di Supabase SQL Editor)
CREATE OR REPLACE FUNCTION public.promosikan_admin(p_email TEXT)
RETURNS TEXT
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    v_updated INTEGER;
BEGIN
    UPDATE public.akun
    SET role = 'ADMIN',
        jabatan = 'Administrator SoleDistrict'
    WHERE lower(email) = lower(trim(p_email));

    GET DIAGNOSTICS v_updated = ROW_COUNT;
    IF v_updated = 0 THEN
        RAISE EXCEPTION 'Akun dengan email % belum terdaftar. Daftarkan dulu melalui Auth.', p_email;
    END IF;
    RETURN 'Akun ' || lower(trim(p_email)) || ' berhasil dipromosikan menjadi ADMIN.';
END;
$$;

REVOKE ALL ON FUNCTION public.promosikan_admin(TEXT) FROM PUBLIC, anon, authenticated;
