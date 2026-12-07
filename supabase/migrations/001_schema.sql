-- ============================================================================
-- SOLEDISTRICT. — Migrasi 001: Skema Tabel PostgreSQL & Trigger Keamanan Profil
-- Jalankan di Supabase SQL Editor secara berurutan: 001 -> 002 -> 003 -> seed.sql
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- 1. Tabel profil akun (terhubung 1:1 ke auth.users, tanpa menyimpan password/hash)
CREATE TABLE IF NOT EXISTS public.akun (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    username TEXT NOT NULL UNIQUE CHECK (char_length(trim(username)) >= 3),
    email TEXT NOT NULL UNIQUE,
    nama TEXT NOT NULL CHECK (char_length(trim(nama)) >= 2),
    telepon TEXT NOT NULL DEFAULT '',
    alamat TEXT NOT NULL DEFAULT '',
    role TEXT NOT NULL DEFAULT 'CUSTOMER' CHECK (role IN ('CUSTOMER', 'ADMIN')),
    jabatan TEXT NOT NULL DEFAULT '',
    dibuat_pada TIMESTAMPTZ NOT NULL DEFAULT now(),
    diperbarui_pada TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 2. Kategori produk
CREATE TABLE IF NOT EXISTS public.kategori (
    id TEXT PRIMARY KEY,
    nama TEXT NOT NULL UNIQUE CHECK (char_length(trim(nama)) >= 2),
    deskripsi TEXT NOT NULL DEFAULT '',
    dibuat_pada TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 3. Merek produk
CREATE TABLE IF NOT EXISTS public.merek (
    id TEXT PRIMARY KEY,
    nama TEXT NOT NULL UNIQUE CHECK (char_length(trim(nama)) >= 2),
    negara_asal TEXT NOT NULL DEFAULT '',
    dibuat_pada TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 4. Produk sepatu
CREATE TABLE IF NOT EXISTS public.barang (
    id TEXT PRIMARY KEY,
    nama TEXT NOT NULL CHECK (char_length(trim(nama)) >= 2),
    merek_id TEXT NOT NULL REFERENCES public.merek(id) ON DELETE RESTRICT,
    kategori_id TEXT NOT NULL REFERENCES public.kategori(id) ON DELETE RESTRICT,
    harga BIGINT NOT NULL CHECK (harga > 0),
    material TEXT NOT NULL DEFAULT '',
    deskripsi TEXT NOT NULL DEFAULT '',
    path_foto TEXT NOT NULL DEFAULT '',
    aktif BOOLEAN NOT NULL DEFAULT TRUE,
    tanggal_ditambah DATE NOT NULL DEFAULT CURRENT_DATE,
    diperbarui_pada TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_barang_kategori ON public.barang(kategori_id);
CREATE INDEX IF NOT EXISTS idx_barang_merek ON public.barang(merek_id);
CREATE INDEX IF NOT EXISTS idx_barang_aktif ON public.barang(aktif);

-- 5. Varian ukuran & warna per produk
CREATE TABLE IF NOT EXISTS public.varian_barang (
    id TEXT PRIMARY KEY,
    barang_id TEXT NOT NULL REFERENCES public.barang(id) ON DELETE CASCADE,
    sku TEXT NOT NULL UNIQUE,
    ukuran INTEGER NOT NULL CHECK (ukuran BETWEEN 30 AND 50),
    warna TEXT NOT NULL CHECK (char_length(trim(warna)) >= 1),
    stok_fisik INTEGER NOT NULL DEFAULT 0 CHECK (stok_fisik >= 0),
    stok_reservasi INTEGER NOT NULL DEFAULT 0 CHECK (stok_reservasi >= 0),
    aktif BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_varian_barang_warna_ukuran UNIQUE (barang_id, warna, ukuran),
    CONSTRAINT chk_varian_reservasi_tidak_melebihi_fisik CHECK (stok_reservasi <= stok_fisik)
);

CREATE INDEX IF NOT EXISTS idx_varian_barang_id ON public.varian_barang(barang_id);

-- 6. Promo diskon per produk
CREATE TABLE IF NOT EXISTS public.promo (
    id TEXT PRIMARY KEY,
    barang_id TEXT NOT NULL REFERENCES public.barang(id) ON DELETE CASCADE,
    nama_promo TEXT NOT NULL,
    tipe_diskon TEXT NOT NULL CHECK (tipe_diskon IN ('PERSEN', 'NOMINAL')),
    nilai_diskon BIGINT NOT NULL CHECK (nilai_diskon > 0),
    tanggal_mulai DATE NOT NULL,
    tanggal_berakhir DATE NOT NULL,
    aktif BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_promo_periode CHECK (tanggal_berakhir >= tanggal_mulai),
    CONSTRAINT chk_promo_persen CHECK (tipe_diskon <> 'PERSEN' OR nilai_diskon <= 90)
);

CREATE INDEX IF NOT EXISTS idx_promo_barang ON public.promo(barang_id);

-- 7. Voucher belanja
CREATE TABLE IF NOT EXISTS public.voucher (
    id TEXT PRIMARY KEY,
    kode TEXT NOT NULL UNIQUE CHECK (kode = upper(trim(kode)) AND char_length(kode) >= 3),
    nama TEXT NOT NULL,
    tipe_diskon TEXT NOT NULL CHECK (tipe_diskon IN ('PERSEN', 'NOMINAL')),
    nilai_diskon BIGINT NOT NULL CHECK (nilai_diskon > 0),
    minimum_pembelian BIGINT NOT NULL DEFAULT 0 CHECK (minimum_pembelian >= 0),
    maksimum_potongan BIGINT NULL CHECK (maksimum_potongan IS NULL OR maksimum_potongan > 0),
    tanggal_mulai DATE NOT NULL,
    tanggal_berakhir DATE NOT NULL,
    aktif BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_voucher_periode CHECK (tanggal_berakhir >= tanggal_mulai),
    CONSTRAINT chk_voucher_persen CHECK (tipe_diskon <> 'PERSEN' OR nilai_diskon <= 90)
);

-- 8. Keranjang belanja (1:1 per pelanggan)
CREATE TABLE IF NOT EXISTS public.keranjang (
    id TEXT PRIMARY KEY,
    customer_id UUID NOT NULL UNIQUE REFERENCES public.akun(id) ON DELETE CASCADE,
    diperbarui_pada TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 9. Detail item di keranjang
CREATE TABLE IF NOT EXISTS public.detail_keranjang (
    id TEXT PRIMARY KEY,
    keranjang_id TEXT NOT NULL REFERENCES public.keranjang(id) ON DELETE CASCADE,
    barang_id TEXT NOT NULL REFERENCES public.barang(id) ON DELETE CASCADE,
    varian_id TEXT NOT NULL REFERENCES public.varian_barang(id) ON DELETE CASCADE,
    jumlah INTEGER NOT NULL CHECK (jumlah > 0),
    dipilih BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_keranjang_varian UNIQUE (keranjang_id, varian_id)
);

-- 10. Wishlist pelanggan
CREATE TABLE IF NOT EXISTS public.wishlist (
    customer_id UUID NOT NULL REFERENCES public.akun(id) ON DELETE CASCADE,
    barang_id TEXT NOT NULL REFERENCES public.barang(id) ON DELETE CASCADE,
    dibuat_pada TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (customer_id, barang_id)
);

-- 11. Transaksi pesanan
CREATE TABLE IF NOT EXISTS public.transaksi (
    id TEXT PRIMARY KEY,
    nomor_pesanan TEXT NOT NULL UNIQUE,
    idempotency_key TEXT NOT NULL UNIQUE,
    customer_id UUID NOT NULL REFERENCES public.akun(id) ON DELETE RESTRICT,
    tanggal_pesan TIMESTAMPTZ NOT NULL DEFAULT now(),
    tanggal_diputuskan TIMESTAMPTZ NULL,
    status TEXT NOT NULL DEFAULT 'MENUNGGU' CHECK (status IN ('MENUNGGU', 'DITERIMA', 'DITOLAK')),
    nama_penerima_snapshot TEXT NOT NULL,
    telepon_snapshot TEXT NOT NULL DEFAULT '',
    alamat_snapshot TEXT NOT NULL,
    metode_pembayaran TEXT NOT NULL CHECK (metode_pembayaran IN ('QRIS', 'BANK', 'COD')),
    voucher_id TEXT NULL REFERENCES public.voucher(id) ON DELETE SET NULL,
    kode_voucher TEXT NOT NULL DEFAULT '',
    subtotal_asli BIGINT NOT NULL CHECK (subtotal_asli >= 0),
    diskon_produk BIGINT NOT NULL DEFAULT 0 CHECK (diskon_produk >= 0),
    diskon_voucher BIGINT NOT NULL DEFAULT 0 CHECK (diskon_voucher >= 0),
    ongkir BIGINT NOT NULL DEFAULT 20000 CHECK (ongkir >= 0),
    total BIGINT NOT NULL CHECK (total >= 0),
    alasan_penolakan TEXT NOT NULL DEFAULT ''
);

CREATE INDEX IF NOT EXISTS idx_transaksi_customer ON public.transaksi(customer_id);
CREATE INDEX IF NOT EXISTS idx_transaksi_status ON public.transaksi(status);
CREATE INDEX IF NOT EXISTS idx_transaksi_tanggal ON public.transaksi(tanggal_pesan DESC);

-- 12. Snapshot detail transaksi
CREATE TABLE IF NOT EXISTS public.detail_transaksi (
    id TEXT PRIMARY KEY,
    transaksi_id TEXT NOT NULL REFERENCES public.transaksi(id) ON DELETE CASCADE,
    barang_id TEXT NOT NULL REFERENCES public.barang(id) ON DELETE RESTRICT,
    varian_id TEXT NOT NULL REFERENCES public.varian_barang(id) ON DELETE RESTRICT,
    sku_snapshot TEXT NOT NULL,
    nama_barang_snapshot TEXT NOT NULL,
    merek_snapshot TEXT NOT NULL,
    kategori_snapshot TEXT NOT NULL,
    ukuran_snapshot INTEGER NOT NULL,
    warna_snapshot TEXT NOT NULL,
    harga_asli_snapshot BIGINT NOT NULL CHECK (harga_asli_snapshot >= 0),
    harga_akhir_snapshot BIGINT NOT NULL CHECK (harga_akhir_snapshot >= 0),
    jumlah INTEGER NOT NULL CHECK (jumlah > 0),
    subtotal BIGINT NOT NULL CHECK (subtotal >= 0)
);

CREATE INDEX IF NOT EXISTS idx_detail_transaksi_trx ON public.detail_transaksi(transaksi_id);

-- 13. Data pembayaran simulasi (1:1 transaksi)
CREATE TABLE IF NOT EXISTS public.pembayaran (
    id TEXT PRIMARY KEY,
    transaksi_id TEXT NOT NULL UNIQUE REFERENCES public.transaksi(id) ON DELETE CASCADE,
    metode TEXT NOT NULL CHECK (metode IN ('QRIS', 'BANK', 'COD')),
    nama_bank_simulasi TEXT NOT NULL DEFAULT '',
    nominal BIGINT NOT NULL CHECK (nominal >= 0),
    status_simulasi TEXT NOT NULL,
    referensi_simulasi TEXT NOT NULL,
    waktu_diproses TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 14. Invoice resmi (1:0..1 transaksi, unik per transaksi)
CREATE TABLE IF NOT EXISTS public.invoice (
    id TEXT PRIMARY KEY,
    nomor_invoice TEXT NOT NULL UNIQUE,
    transaksi_id TEXT NOT NULL UNIQUE REFERENCES public.transaksi(id) ON DELETE RESTRICT,
    pembayaran_id TEXT NOT NULL REFERENCES public.pembayaran(id) ON DELETE RESTRICT,
    tanggal_terbit TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ============================================================================
-- Fungsi helper peran & trigger registrasi otomatis (role SELALU CUSTOMER)
-- ============================================================================

CREATE OR REPLACE FUNCTION public.is_admin()
RETURNS BOOLEAN
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = ''
AS $$
    SELECT EXISTS (
        SELECT 1
        FROM public.akun
        WHERE id = auth.uid() AND role = 'ADMIN'
    );
$$;

REVOKE ALL ON FUNCTION public.is_admin() FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.is_admin() TO authenticated;

CREATE OR REPLACE FUNCTION public.handle_new_auth_user()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
    v_username TEXT;
    v_nama TEXT;
    v_telepon TEXT;
    v_alamat TEXT;
BEGIN
    v_username := COALESCE(
        NULLIF(trim(NEW.raw_user_meta_data->>'username'), ''),
        'user_' || left(replace(NEW.id::text, '-', ''), 8)
    );
    v_nama := COALESCE(
        NULLIF(trim(NEW.raw_user_meta_data->>'nama'), ''),
        v_username
    );
    v_telepon := COALESCE(trim(NEW.raw_user_meta_data->>'telepon'), '');
    v_alamat := COALESCE(trim(NEW.raw_user_meta_data->>'alamat'), '');

    -- Role pada pendaftaran publik SELALU dikunci ke CUSTOMER
    INSERT INTO public.akun (id, username, email, nama, telepon, alamat, role)
    VALUES (NEW.id, v_username, lower(NEW.email), v_nama, v_telepon, v_alamat, 'CUSTOMER')
    ON CONFLICT (id) DO NOTHING;

    INSERT INTO public.keranjang (id, customer_id)
    VALUES ('CART-' || NEW.id::text, NEW.id)
    ON CONFLICT (customer_id) DO NOTHING;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS on_auth_user_created_soledistrict ON auth.users;
CREATE TRIGGER on_auth_user_created_soledistrict
    AFTER INSERT ON auth.users
    FOR EACH ROW EXECUTE FUNCTION public.handle_new_auth_user();

-- Cegah pelanggan menaikkan role atau mengganti ID/email secara langsung
CREATE OR REPLACE FUNCTION public.jaga_kolom_sensitif_akun()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
BEGIN
    IF auth.uid() IS NOT NULL AND NOT public.is_admin() THEN
        IF NEW.role IS DISTINCT FROM OLD.role THEN
            RAISE EXCEPTION 'Pelanggan tidak diizinkan mengubah role akun.';
        END IF;
        IF NEW.id IS DISTINCT FROM OLD.id THEN
            RAISE EXCEPTION 'ID akun tidak dapat diubah.';
        END IF;
    END IF;
    NEW.diperbarui_pada := now();
    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_jaga_kolom_sensitif_akun ON public.akun;
CREATE TRIGGER trg_jaga_kolom_sensitif_akun
    BEFORE UPDATE ON public.akun
    FOR EACH ROW EXECUTE FUNCTION public.jaga_kolom_sensitif_akun();
