package id.soledistrict.repository;

import id.soledistrict.exception.SoleDistrictException;
import id.soledistrict.model.Akun;
import id.soledistrict.model.Barang;
import id.soledistrict.model.Invoice;
import id.soledistrict.model.Kategori;
import id.soledistrict.model.Keranjang;
import id.soledistrict.model.Merek;
import id.soledistrict.model.MetodePembayaran;
import id.soledistrict.model.Promo;
import id.soledistrict.model.SesiPengguna;
import id.soledistrict.model.Transaksi;
import id.soledistrict.model.VarianBarang;
import id.soledistrict.model.Voucher;
import id.soledistrict.model.Wishlist;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak repositori terpadu yang memisahkan seluruh layanan bisnis dari detail penyimpanan.
 * Implementasi utama menggunakan Supabase REST/Auth/RPC ({@link SupabasePenyimpananData}),
 * sedangkan {@link InMemoryPenyimpananData} digunakan untuk pengujian unit terisolasi.
 */
public interface PenyimpananData {

    /**
     * Mengembalikan nama backend aktif untuk ditampilkan di status diagnostik.
     *
     * @return deskripsi backend (mis. "Supabase PostgreSQL" atau "In-Memory Pengujian")
     */
    String getNamaBackend();

    // --- Autentikasi & Profil ---

    SesiPengguna login(String email, String password) throws SoleDistrictException;

    /**
     * Mendaftarkan pelanggan baru (tidak pernah membuat akun admin).
     *
     * @return sesi baru jika langsung aktif, atau {@code null} jika menunggu verifikasi email Supabase
     */
    SesiPengguna registerPelanggan(String username, String email, String nama,
                                   String telepon, String alamat, String password)
            throws SoleDistrictException;

    SesiPengguna segarkanSesiJikaPerlu(SesiPengguna sesi) throws SoleDistrictException;

    void logout(SesiPengguna sesi);

    Akun perbaruiProfil(SesiPengguna sesi, String nama, String telepon, String alamat)
            throws SoleDistrictException;

    // --- Kategori & Merek ---

    List<Kategori> muatSemuaKategori(SesiPengguna sesi) throws SoleDistrictException;

    Kategori simpanKategori(SesiPengguna sesi, Kategori kategori) throws SoleDistrictException;

    void hapusKategori(SesiPengguna sesi, String kategoriId) throws SoleDistrictException;

    List<Merek> muatSemuaMerek(SesiPengguna sesi) throws SoleDistrictException;

    Merek simpanMerek(SesiPengguna sesi, Merek merek) throws SoleDistrictException;

    void hapusMerek(SesiPengguna sesi, String merekId) throws SoleDistrictException;

    // --- Barang, Varian, & Stok ---

    List<Barang> muatSemuaBarang(SesiPengguna sesi, boolean sertakanNonaktif) throws SoleDistrictException;

    Barang simpanBarang(SesiPengguna sesi, Barang barang) throws SoleDistrictException;

    void hapusAtauNonaktifkanBarang(SesiPengguna sesi, String barangId) throws SoleDistrictException;

    VarianBarang simpanVarian(SesiPengguna sesi, VarianBarang varian) throws SoleDistrictException;

    void hapusVarian(SesiPengguna sesi, String varianId) throws SoleDistrictException;

    VarianBarang sesuaikanStokFisik(SesiPengguna sesi, String varianId, int stokFisikBaru)
            throws SoleDistrictException;

    // --- Promo & Voucher ---

    List<Promo> muatSemuaPromo(SesiPengguna sesi) throws SoleDistrictException;

    Promo simpanPromo(SesiPengguna sesi, Promo promo) throws SoleDistrictException;

    void hapusPromo(SesiPengguna sesi, String promoId) throws SoleDistrictException;

    List<Voucher> muatSemuaVoucher(SesiPengguna sesi) throws SoleDistrictException;

    Voucher simpanVoucher(SesiPengguna sesi, Voucher voucher) throws SoleDistrictException;

    void hapusVoucher(SesiPengguna sesi, String voucherId) throws SoleDistrictException;

    // --- Keranjang & Wishlist ---

    Keranjang muatKeranjang(SesiPengguna sesi) throws SoleDistrictException;

    void simpanItemKeranjang(SesiPengguna sesi, String barangId, String varianId, int jumlah, boolean dipilih)
            throws SoleDistrictException;

    void hapusItemKeranjang(SesiPengguna sesi, String varianId) throws SoleDistrictException;

    Wishlist muatWishlist(SesiPengguna sesi) throws SoleDistrictException;

    void tambahWishlist(SesiPengguna sesi, String barangId) throws SoleDistrictException;

    void hapusWishlist(SesiPengguna sesi, String barangId) throws SoleDistrictException;

    // --- Transaksi Atomik & Invoice ---

    Transaksi checkoutAtomik(SesiPengguna sesi, String idempotencyKey,
                             String namaPenerima, String telepon, String alamat,
                             MetodePembayaran metode, String namaBankSimulasi,
                             String kodeVoucher, List<String> daftarVarianId)
            throws SoleDistrictException;

    Invoice terimaTransaksiAtomik(SesiPengguna sesi, String transaksiId) throws SoleDistrictException;

    Transaksi tolakTransaksiAtomik(SesiPengguna sesi, String transaksiId, String alasan)
            throws SoleDistrictException;

    List<Transaksi> muatTransaksiPelanggan(SesiPengguna sesi) throws SoleDistrictException;

    List<Transaksi> muatSemuaTransaksi(SesiPengguna sesi) throws SoleDistrictException;

    List<Invoice> muatInvoicePelanggan(SesiPengguna sesi) throws SoleDistrictException;

    Optional<Invoice> muatInvoiceBerdasarkanTransaksi(SesiPengguna sesi, String transaksiId)
            throws SoleDistrictException;
}
