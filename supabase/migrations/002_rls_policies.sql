-- ============================================================================
-- SOLEDISTRICT. — Migrasi 002: Row Level Security (RLS) & Hak Akses Minimal
-- Pastikan 001_schema.sql sudah dijalankan terlebih dahulu.
-- ============================================================================

-- Aktifkan RLS pada seluruh 14 tabel publik
ALTER TABLE public.akun ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.kategori ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.merek ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.barang ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.varian_barang ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.promo ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.voucher ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.keranjang ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.detail_keranjang ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.wishlist ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.transaksi ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.detail_transaksi ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.pembayaran ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.invoice ENABLE ROW LEVEL SECURITY;

-- Cabut akses anonim terhadap seluruh tabel data aplikasi
REVOKE ALL ON ALL TABLES IN SCHEMA public FROM anon;

-- Grant minimal untuk role authenticated (pembatasan baris tetap dijaga RLS & RPC)
GRANT SELECT, UPDATE ON public.akun TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.kategori TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.merek TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.barang TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.varian_barang TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.promo TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.voucher TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.keranjang TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.detail_keranjang TO authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.wishlist TO authenticated;
-- Transaksi, detail, pembayaran, dan invoice hanya boleh dibaca via REST;
-- seluruh penulisan wajib lewat fungsi PostgreSQL RPC atomik!
GRANT SELECT ON public.transaksi TO authenticated;
GRANT SELECT ON public.detail_transaksi TO authenticated;
GRANT SELECT ON public.pembayaran TO authenticated;
GRANT SELECT ON public.invoice TO authenticated;

-- ----------------------------------------------------------------------------
-- Policy: akun
-- ----------------------------------------------------------------------------
DROP POLICY IF EXISTS akun_select_sendiri_atau_admin ON public.akun;
CREATE POLICY akun_select_sendiri_atau_admin ON public.akun
    FOR SELECT TO authenticated
    USING (id = auth.uid() OR public.is_admin());

DROP POLICY IF EXISTS akun_update_profil_sendiri ON public.akun;
CREATE POLICY akun_update_profil_sendiri ON public.akun
    FOR UPDATE TO authenticated
    USING (id = auth.uid())
    WITH CHECK (id = auth.uid() AND role = (SELECT a.role FROM public.akun a WHERE a.id = auth.uid()));

-- ----------------------------------------------------------------------------
-- Policy: kategori, merek, barang, varian_barang, promo, voucher
-- ----------------------------------------------------------------------------
DROP POLICY IF EXISTS kategori_select_auth ON public.kategori;
CREATE POLICY kategori_select_auth ON public.kategori
    FOR SELECT TO authenticated USING (TRUE);

DROP POLICY IF EXISTS kategori_manage_admin ON public.kategori;
CREATE POLICY kategori_manage_admin ON public.kategori
    FOR ALL TO authenticated
    USING (public.is_admin())
    WITH CHECK (public.is_admin());

DROP POLICY IF EXISTS merek_select_auth ON public.merek;
CREATE POLICY merek_select_auth ON public.merek
    FOR SELECT TO authenticated USING (TRUE);

DROP POLICY IF EXISTS merek_manage_admin ON public.merek;
CREATE POLICY merek_manage_admin ON public.merek
    FOR ALL TO authenticated
    USING (public.is_admin())
    WITH CHECK (public.is_admin());

DROP POLICY IF EXISTS barang_select_aktif_atau_admin ON public.barang;
CREATE POLICY barang_select_aktif_atau_admin ON public.barang
    FOR SELECT TO authenticated
    USING (aktif = TRUE OR public.is_admin());

DROP POLICY IF EXISTS barang_manage_admin ON public.barang;
CREATE POLICY barang_manage_admin ON public.barang
    FOR ALL TO authenticated
    USING (public.is_admin())
    WITH CHECK (public.is_admin());

DROP POLICY IF EXISTS varian_select_aktif_atau_admin ON public.varian_barang;
CREATE POLICY varian_select_aktif_atau_admin ON public.varian_barang
    FOR SELECT TO authenticated
    USING (
        public.is_admin()
        OR (aktif = TRUE AND EXISTS (SELECT 1 FROM public.barang b WHERE b.id = barang_id AND b.aktif = TRUE))
    );

DROP POLICY IF EXISTS varian_manage_admin ON public.varian_barang;
CREATE POLICY varian_manage_admin ON public.varian_barang
    FOR ALL TO authenticated
    USING (public.is_admin())
    WITH CHECK (public.is_admin());

DROP POLICY IF EXISTS promo_select_aktif_atau_admin ON public.promo;
CREATE POLICY promo_select_aktif_atau_admin ON public.promo
    FOR SELECT TO authenticated
    USING (aktif = TRUE OR public.is_admin());

DROP POLICY IF EXISTS promo_manage_admin ON public.promo;
CREATE POLICY promo_manage_admin ON public.promo
    FOR ALL TO authenticated
    USING (public.is_admin())
    WITH CHECK (public.is_admin());

DROP POLICY IF EXISTS voucher_select_aktif_atau_admin ON public.voucher;
CREATE POLICY voucher_select_aktif_atau_admin ON public.voucher
    FOR SELECT TO authenticated
    USING (aktif = TRUE OR public.is_admin());

DROP POLICY IF EXISTS voucher_manage_admin ON public.voucher;
CREATE POLICY voucher_manage_admin ON public.voucher
    FOR ALL TO authenticated
    USING (public.is_admin())
    WITH CHECK (public.is_admin());

-- ----------------------------------------------------------------------------
-- Policy: keranjang, detail_keranjang, wishlist (ketat per pemilik akun)
-- ----------------------------------------------------------------------------
DROP POLICY IF EXISTS keranjang_milik_sendiri ON public.keranjang;
CREATE POLICY keranjang_milik_sendiri ON public.keranjang
    FOR ALL TO authenticated
    USING (customer_id = auth.uid())
    WITH CHECK (customer_id = auth.uid());

DROP POLICY IF EXISTS detail_keranjang_milik_sendiri ON public.detail_keranjang;
CREATE POLICY detail_keranjang_milik_sendiri ON public.detail_keranjang
    FOR ALL TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM public.keranjang k
            WHERE k.id = keranjang_id AND k.customer_id = auth.uid()
        )
    )
    WITH CHECK (
        EXISTS (
            SELECT 1 FROM public.keranjang k
            WHERE k.id = keranjang_id AND k.customer_id = auth.uid()
        )
    );

DROP POLICY IF EXISTS wishlist_milik_sendiri ON public.wishlist;
CREATE POLICY wishlist_milik_sendiri ON public.wishlist
    FOR ALL TO authenticated
    USING (customer_id = auth.uid())
    WITH CHECK (customer_id = auth.uid());

-- ----------------------------------------------------------------------------
-- Policy: transaksi, detail_transaksi, pembayaran, invoice (READ ONLY via REST)
-- ----------------------------------------------------------------------------
DROP POLICY IF EXISTS transaksi_select_pemilik_atau_admin ON public.transaksi;
CREATE POLICY transaksi_select_pemilik_atau_admin ON public.transaksi
    FOR SELECT TO authenticated
    USING (customer_id = auth.uid() OR public.is_admin());

DROP POLICY IF EXISTS detail_transaksi_select_pemilik_atau_admin ON public.detail_transaksi;
CREATE POLICY detail_transaksi_select_pemilik_atau_admin ON public.detail_transaksi
    FOR SELECT TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM public.transaksi t
            WHERE t.id = transaksi_id
              AND (t.customer_id = auth.uid() OR public.is_admin())
        )
    );

DROP POLICY IF EXISTS pembayaran_select_pemilik_atau_admin ON public.pembayaran;
CREATE POLICY pembayaran_select_pemilik_atau_admin ON public.pembayaran
    FOR SELECT TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM public.transaksi t
            WHERE t.id = transaksi_id
              AND (t.customer_id = auth.uid() OR public.is_admin())
        )
    );

DROP POLICY IF EXISTS invoice_select_pemilik_atau_admin ON public.invoice;
CREATE POLICY invoice_select_pemilik_atau_admin ON public.invoice
    FOR SELECT TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM public.transaksi t
            WHERE t.id = transaksi_id
              AND (t.customer_id = auth.uid() OR public.is_admin())
        )
    );
