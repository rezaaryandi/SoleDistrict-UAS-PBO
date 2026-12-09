package id.soledistrict.driver;

import id.soledistrict.exception.SoleDistrictException;
import id.soledistrict.model.Admin;
import id.soledistrict.model.Barang;
import id.soledistrict.model.Invoice;
import id.soledistrict.model.Kategori;
import id.soledistrict.model.LaporanPenjualan;
import id.soledistrict.model.ListBarang;
import id.soledistrict.model.Merek;
import id.soledistrict.model.Notifikasi;
import id.soledistrict.model.Promo;
import id.soledistrict.model.StatusTransaksi;
import id.soledistrict.model.Transaksi;
import id.soledistrict.model.VarianBarang;
import id.soledistrict.model.Voucher;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller alur administrator sesuai {@code AdminDriver} pada diagram kelas resmi.
 * Mengelola katalog, kategori, merek, varian/inventaris, promo/voucher, transaksi, notifikasi, dan laporan.
 */
public class AdminDriver extends Driver {

    private final Admin akun;
    private ListBarang listBarang;
    private final ArrayList<Transaksi> listTransaksi;

    public AdminDriver(AplikasiKonteks konteks, Admin akun) {
        super(konteks, akun);
        this.akun = akun;
        this.listBarang = konteks.getKatalogService().getCacheKatalog();
        this.listTransaksi = new ArrayList<>();
    }

    public Admin getAkun() {
        return akun;
    }

    public ListBarang getListBarang() {
        return listBarang;
    }

    public ArrayList<Transaksi> getListTransaksi() {
        return new ArrayList<>(listTransaksi);
    }

    @Override
    public void tampilkanMenu() {
        if (aksiTampilkanMenu != null) {
            aksiTampilkanMenu.run();
        }
    }

    public void segarkanSemuaData() throws SoleDistrictException {
        this.listBarang = konteks.getKatalogService().segarkanKatalog(true);
        this.listTransaksi.clear();
        this.listTransaksi.addAll(konteks.getAdminService().muatSemuaTransaksi());
    }

    public List<Barang> lihatSemuaBarang() throws SoleDistrictException {
        this.listBarang = konteks.getKatalogService().segarkanKatalog(true);
        return this.listBarang.getBarang();
    }

    public Barang tambahBarang(Barang barang) throws SoleDistrictException {
        Barang hasil = konteks.getKatalogService().simpanBarang(barang);
        this.listBarang = konteks.getKatalogService().segarkanKatalog(true);
        return hasil;
    }

    public Barang editBarang(Barang barang) throws SoleDistrictException {
        return tambahBarang(barang);
    }

    public void hapusBarang(String barangId) throws SoleDistrictException {
        konteks.getKatalogService().hapusAtauNonaktifkanBarang(barangId);
        this.listBarang = konteks.getKatalogService().segarkanKatalog(true);
    }

    public List<Kategori> lihatKategori() throws SoleDistrictException {
        return konteks.getKatalogService().muatKategori();
    }

    public Kategori simpanKategori(Kategori kategori) throws SoleDistrictException {
        return konteks.getKatalogService().simpanKategori(kategori);
    }

    public void hapusKategori(String kategoriId) throws SoleDistrictException {
        konteks.getKatalogService().hapusKategori(kategoriId);
    }

    public List<Merek> lihatMerek() throws SoleDistrictException {
        return konteks.getKatalogService().muatMerek();
    }

    public Merek simpanMerek(Merek merek) throws SoleDistrictException {
        return konteks.getKatalogService().simpanMerek(merek);
    }

    public void hapusMerek(String merekId) throws SoleDistrictException {
        konteks.getKatalogService().hapusMerek(merekId);
    }

    public VarianBarang simpanVarian(VarianBarang varian) throws SoleDistrictException {
        return konteks.getKatalogService().simpanVarian(varian);
    }

    public void hapusVarian(String varianId) throws SoleDistrictException {
        konteks.getKatalogService().hapusVarian(varianId);
    }

    public VarianBarang sesuaikanStok(String varianId, int stokFisikBaru) throws SoleDistrictException {
        return konteks.getKatalogService().sesuaikanStokFisik(varianId, stokFisikBaru);
    }

    public List<Promo> lihatPromo() throws SoleDistrictException {
        return konteks.getKatalogService().muatPromo();
    }

    public Promo simpanPromo(Promo promo) throws SoleDistrictException {
        return konteks.getKatalogService().simpanPromo(promo);
    }

    public void hapusPromo(String promoId) throws SoleDistrictException {
        konteks.getKatalogService().hapusPromo(promoId);
    }

    public List<Voucher> lihatVoucher() throws SoleDistrictException {
        return konteks.getKatalogService().muatVoucher();
    }

    public Voucher simpanVoucher(Voucher voucher) throws SoleDistrictException {
        return konteks.getKatalogService().simpanVoucher(voucher);
    }

    public void hapusVoucher(String voucherId) throws SoleDistrictException {
        konteks.getKatalogService().hapusVoucher(voucherId);
    }

    public List<Transaksi> lihatTransaksi() throws SoleDistrictException {
        this.listTransaksi.clear();
        this.listTransaksi.addAll(konteks.getAdminService().muatSemuaTransaksi());
        return getListTransaksi();
    }

    public List<Transaksi> filterTransaksi(StatusTransaksi status, String kataKunci, LocalDate dari, LocalDate sampai) {
        return konteks.getAdminService().filterTransaksi(listTransaksi, status, kataKunci, dari, sampai);
    }

    public Invoice terimaTransaksi(String transaksiId) throws SoleDistrictException {
        Invoice inv = konteks.getAdminService().terimaTransaksi(transaksiId);
        segarkanSemuaData();
        return inv;
    }

    public Transaksi tolakTransaksi(String transaksiId, String alasan) throws SoleDistrictException {
        Transaksi trx = konteks.getAdminService().tolakTransaksi(transaksiId, alasan);
        segarkanSemuaData();
        return trx;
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

    public List<Notifikasi> lihatNotifikasi() {
        return konteks.getAdminService().buatNotifikasi(
                listBarang.getBarang(), listTransaksi, VarianBarang.AMBANG_STOK_MENIPIS_DEFAULT);
    }

    public LaporanPenjualan lihatLaporan(LocalDate mulai, LocalDate berakhir) {
        return konteks.getAdminService().buatLaporan(listTransaksi, mulai, berakhir);
    }

    public void eksporKatalogKeTxt(Path pathBarang, Path pathVarian) throws SoleDistrictException {
        konteks.getAdminService().eksporKatalogKeTxt(lihatSemuaBarang(), pathBarang, pathVarian);
    }
}
