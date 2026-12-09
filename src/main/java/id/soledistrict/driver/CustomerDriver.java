package id.soledistrict.driver;

import id.soledistrict.exception.SoleDistrictException;
import id.soledistrict.model.Akun;
import id.soledistrict.model.Barang;
import id.soledistrict.model.Customer;
import id.soledistrict.model.Invoice;
import id.soledistrict.model.ItemKeranjang;
import id.soledistrict.model.Kategori;
import id.soledistrict.model.Keranjang;
import id.soledistrict.model.ListBarang;
import id.soledistrict.model.Merek;
import id.soledistrict.model.MetodePembayaran;
import id.soledistrict.model.Transaksi;
import id.soledistrict.model.UrutanKatalog;
import id.soledistrict.model.VarianBarang;
import id.soledistrict.model.Voucher;
import id.soledistrict.model.Wishlist;
import id.soledistrict.service.BelanjaService;
import id.soledistrict.service.KatalogService;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Controller alur pelanggan sesuai {@code CustomerDriver} pada diagram kelas resmi.
 * Menjembatani lapisan GUI pelanggan dengan layanan katalog, keranjang, checkout, dan riwayat invoice.
 */
public class CustomerDriver extends Driver {

    private Customer akun;
    private ListBarang barang;
    private Transaksi transaksi;

    public CustomerDriver(AplikasiKonteks konteks, Customer akun) {
        super(konteks, akun);
        this.akun = akun;
        this.barang = konteks.getKatalogService().getCacheKatalog();
    }

    public Customer getAkun() {
        return akun;
    }

    public ListBarang getBarang() {
        return barang;
    }

    public Transaksi getTransaksiTerakhir() {
        return transaksi;
    }

    @Override
    public void tampilkanMenu() {
        if (aksiTampilkanMenu != null) {
            aksiTampilkanMenu.run();
        }
    }

    public List<Barang> lihatBarang() throws SoleDistrictException {
        this.barang = konteks.getKatalogService().segarkanKatalog(false);
        return this.barang.getAktif();
    }

    public List<Barang> cariDanFilterBarang(String kataKunci, String kategoriId, String merekId,
                                            Integer ukuran, String warna, Long hargaMin, Long hargaMax,
                                            boolean hanyaPromo, UrutanKatalog urutan)
            throws SoleDistrictException {
        return konteks.getKatalogService().cariDanFilter(
                kataKunci, kategoriId, merekId, ukuran, warna, hargaMin, hargaMax,
                hanyaPromo, urutan, Collections.emptyMap());
    }

    public List<Kategori> lihatKategori() throws SoleDistrictException {
        return konteks.getKatalogService().muatKategori();
    }

    public List<Merek> lihatMerek() throws SoleDistrictException {
        return konteks.getKatalogService().muatMerek();
    }

    public List<Voucher> lihatVoucherAktif() throws SoleDistrictException {
        return konteks.getKatalogService().muatVoucher();
    }

    public List<KatalogService.BarisSizeGuide> lihatPanduanUkuran(String namaMerek) {
        return konteks.getKatalogService().ambilPanduanUkuran(namaMerek);
    }

    public Wishlist lihatWishlist() throws SoleDistrictException {
        Wishlist wl = konteks.getBelanjaService().muatWishlist();
        akun.setWishlist(wl);
        return wl;
    }

    public boolean toggleWishlist(String barangId) throws SoleDistrictException {
        boolean ditambahkan = konteks.getBelanjaService().toggleWishlist(barangId);
        akun.setWishlist(konteks.getBelanjaService().muatWishlist());
        return ditambahkan;
    }

    public Keranjang lihatKeranjang() throws SoleDistrictException {
        Keranjang k = konteks.getBelanjaService().muatKeranjang();
        akun.setKeranjang(k);
        return k;
    }

    public Keranjang tambahKeranjang(Barang item, VarianBarang varian, int jumlah) throws SoleDistrictException {
        Keranjang k = konteks.getBelanjaService().tambahKeKeranjang(item, varian, jumlah);
        akun.setKeranjang(k);
        return k;
    }

    public Keranjang ubahJumlahKeranjang(String varianId, int jumlahBaru) throws SoleDistrictException {
        Keranjang k = konteks.getBelanjaService().ubahJumlahKeranjang(varianId, jumlahBaru);
        akun.setKeranjang(k);
        return k;
    }

    public Keranjang ubahPilihanKeranjang(String varianId, boolean dipilih) throws SoleDistrictException {
        Keranjang k = konteks.getBelanjaService().ubahPilihanKeranjang(varianId, dipilih);
        akun.setKeranjang(k);
        return k;
    }

    public Keranjang hapusItemKeranjang(String varianId) throws SoleDistrictException {
        Keranjang k = konteks.getBelanjaService().hapusDariKeranjang(varianId);
        akun.setKeranjang(k);
        return k;
    }

    public BelanjaService.RingkasanCheckout pratinjauCheckout(String kodeVoucher) throws SoleDistrictException {
        return konteks.getBelanjaService().hitungRingkasanCheckout(lihatKeranjang(), kodeVoucher);
    }

    public Transaksi checkout(String idempotencyKey, String namaPenerima, String telepon, String alamat,
                              MetodePembayaran metode, String bankSimulasi, String kodeVoucher,
                              List<ItemKeranjang> itemDipilih) throws SoleDistrictException {
        this.transaksi = konteks.getBelanjaService().buatPesanan(
                idempotencyKey, namaPenerima, telepon, alamat, metode, bankSimulasi, kodeVoucher, itemDipilih);
        lihatBarang();
        lihatKeranjang();
        return this.transaksi;
    }

    public List<Transaksi> lihatPesananSaya() throws SoleDistrictException {
        return konteks.getBelanjaService().muatPesananSaya();
    }

    public List<Invoice> lihatRiwayat() throws SoleDistrictException {
        List<Invoice> riwayat = konteks.getBelanjaService().muatRiwayatInvoice();
        akun.setInvoiceSelesai(riwayat);
        return riwayat;
    }

    public Optional<Invoice> lihatInvoice(String transaksiId) throws SoleDistrictException {
        return konteks.getBelanjaService().muatInvoiceUntukTransaksi(transaksiId);
    }

    public String buatPreviewInvoice(Invoice invoice) {
        return konteks.getPencetakInvoice().buatTeksPreview(invoice);
    }

    public boolean cetakInvoice(Invoice invoice) throws SoleDistrictException {
        return konteks.getPencetakInvoice().cetak(invoice);
    }

    public Customer perbaruiProfil(String nama, String telepon, String alamat) throws SoleDistrictException {
        Akun diperbarui = konteks.getAuthService().perbaruiProfil(nama, telepon, alamat);
        if (diperbarui instanceof Customer) {
            this.akun = (Customer) diperbarui;
            this.akunAktif = diperbarui;
        }
        return this.akun;
    }
}
