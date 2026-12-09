package id.soledistrict.service;

import id.soledistrict.exception.SoleDistrictException;
import id.soledistrict.exception.ValidasiException;
import id.soledistrict.model.Barang;
import id.soledistrict.model.Kategori;
import id.soledistrict.model.ListBarang;
import id.soledistrict.model.Merek;
import id.soledistrict.model.Promo;
import id.soledistrict.model.SesiPengguna;
import id.soledistrict.model.UrutanKatalog;
import id.soledistrict.model.VarianBarang;
import id.soledistrict.model.Voucher;
import id.soledistrict.repository.PenyimpananData;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Layanan katalog produk, kategori, merek, varian, inventaris, promo, voucher, dan panduan ukuran.
 */
public class KatalogService {

    /**
     * Baris tabel panduan ukuran sepatu (EU vs estimasi panjang kaki cm).
     */
    public static class BarisSizeGuide {
        private final int eu;
        private final String panjangCm;
        private final String catatan;

        public BarisSizeGuide(int eu, String panjangCm, String catatan) {
            this.eu = eu;
            this.panjangCm = panjangCm;
            this.catatan = catatan;
        }

        public int getEu() {
            return eu;
        }

        public String getPanjangCm() {
            return panjangCm;
        }

        public String getCatatan() {
            return catatan;
        }
    }

    private final PenyimpananData penyimpanan;
    private final AuthService authService;
    private final ListBarang cacheKatalog;

    public KatalogService(PenyimpananData penyimpanan, AuthService authService) {
        this.penyimpanan = penyimpanan;
        this.authService = authService;
        this.cacheKatalog = new ListBarang();
    }

    public ListBarang segarkanKatalog(boolean sertakanNonaktif) throws SoleDistrictException {
        SesiPengguna sesi = authService.getSesiAktif();
        List<Barang> semua = penyimpanan.muatSemuaBarang(sesi, sertakanNonaktif);
        cacheKatalog.gantiSemua(semua);
        return cacheKatalog;
    }

    public ListBarang getCacheKatalog() {
        return cacheKatalog;
    }

    public List<Barang> cariDanFilter(String kataKunci, String kategoriId, String merekId,
                                      Integer ukuran, String warna, Long hargaMin, Long hargaMax,
                                      boolean hanyaPromo, UrutanKatalog urutan,
                                      Map<String, Integer> petaTerjual) throws SoleDistrictException {
        if (cacheKatalog.ukuran() == 0) {
            segarkanKatalog(false);
        }
        return cacheKatalog.cariDanFilter(kataKunci, kategoriId, merekId, ukuran, warna,
                hargaMin, hargaMax, hanyaPromo, urutan, petaTerjual);
    }

    public List<Kategori> muatKategori() throws SoleDistrictException {
        return penyimpanan.muatSemuaKategori(authService.getSesiAktif());
    }

    public Kategori simpanKategori(Kategori kategori) throws SoleDistrictException {
        return penyimpanan.simpanKategori(authService.getSesiAktif(), kategori);
    }

    public void hapusKategori(String id) throws SoleDistrictException {
        penyimpanan.hapusKategori(authService.getSesiAktif(), id);
    }

    public List<Merek> muatMerek() throws SoleDistrictException {
        return penyimpanan.muatSemuaMerek(authService.getSesiAktif());
    }

    public Merek simpanMerek(Merek merek) throws SoleDistrictException {
        return penyimpanan.simpanMerek(authService.getSesiAktif(), merek);
    }

    public void hapusMerek(String id) throws SoleDistrictException {
        penyimpanan.hapusMerek(authService.getSesiAktif(), id);
    }

    public Barang simpanBarang(Barang barang) throws SoleDistrictException {
        if (barang.getDaftarVarian().isEmpty()) {
            throw new ValidasiException("varian", "Produk harus memiliki minimal satu varian ukuran dan warna.");
        }
        Barang tersimpan = penyimpanan.simpanBarang(authService.getSesiAktif(), barang);
        cacheKatalog.perbarui(tersimpan);
        return tersimpan;
    }

    public void hapusAtauNonaktifkanBarang(String barangId) throws SoleDistrictException {
        penyimpanan.hapusAtauNonaktifkanBarang(authService.getSesiAktif(), barangId);
        segarkanKatalog(true);
    }

    public VarianBarang simpanVarian(VarianBarang varian) throws SoleDistrictException {
        VarianBarang v = penyimpanan.simpanVarian(authService.getSesiAktif(), varian);
        segarkanKatalog(true);
        return v;
    }

    public void hapusVarian(String varianId) throws SoleDistrictException {
        penyimpanan.hapusVarian(authService.getSesiAktif(), varianId);
        segarkanKatalog(true);
    }

    public VarianBarang sesuaikanStokFisik(String varianId, int stokFisikBaru) throws SoleDistrictException {
        VarianBarang v = penyimpanan.sesuaikanStokFisik(authService.getSesiAktif(), varianId, stokFisikBaru);
        segarkanKatalog(true);
        return v;
    }

    public List<Promo> muatPromo() throws SoleDistrictException {
        return penyimpanan.muatSemuaPromo(authService.getSesiAktif());
    }

    public Promo simpanPromo(Promo promo) throws SoleDistrictException {
        Promo p = penyimpanan.simpanPromo(authService.getSesiAktif(), promo);
        segarkanKatalog(true);
        return p;
    }

    public void hapusPromo(String promoId) throws SoleDistrictException {
        penyimpanan.hapusPromo(authService.getSesiAktif(), promoId);
        segarkanKatalog(true);
    }

    public List<Voucher> muatVoucher() throws SoleDistrictException {
        return penyimpanan.muatSemuaVoucher(authService.getSesiAktif());
    }

    public Voucher simpanVoucher(Voucher voucher) throws SoleDistrictException {
        return penyimpanan.simpanVoucher(authService.getSesiAktif(), voucher);
    }

    public void hapusVoucher(String voucherId) throws SoleDistrictException {
        penyimpanan.hapusVoucher(authService.getSesiAktif(), voucherId);
    }

    /**
     * Mengembalikan panduan ukuran EU ke panjang kaki (cm). Ditandai secara eksplisit sebagai
     * panduan estimasi standar karena ukuran resmi tiap model dapat berbeda tipis.
     *
     * @param merek nama merek sepatu
     * @return daftar baris tabel panduan ukuran
     */
    public List<BarisSizeGuide> ambilPanduanUkuran(String merek) {
        String catatanMerek = "Estimasi standar";
        if (merek != null) {
            String m = merek.toLowerCase();
            if (m.contains("nike") || m.contains("salomon")) {
                catatanMerek = "Estimasi (cenderung pas/snug, pertimbangkan +0.5 untuk kaki lebar)";
            } else if (m.contains("converse") || m.contains("dr. martens")) {
                catatanMerek = "Estimasi (cenderung lega, periksa panjang cm)";
            }
        }
        return List.of(
                new BarisSizeGuide(39, "24.5 cm", catatanMerek),
                new BarisSizeGuide(40, "25.0 cm", catatanMerek),
                new BarisSizeGuide(41, "26.0 cm", catatanMerek),
                new BarisSizeGuide(42, "26.5 cm", catatanMerek),
                new BarisSizeGuide(43, "27.5 cm", catatanMerek),
                new BarisSizeGuide(44, "28.0 cm", catatanMerek),
                new BarisSizeGuide(45, "29.0 cm", catatanMerek));
    }

    public Map<String, Integer> hitungJumlahProdukPerKategori(List<Barang> semuaBarang) {
        Map<String, Integer> peta = new LinkedHashMap<>();
        for (Barang b : semuaBarang) {
            peta.merge(b.getKategori().getId(), 1, Integer::sum);
        }
        return peta;
    }

    public Map<String, Integer> hitungJumlahProdukPerMerek(List<Barang> semuaBarang) {
        Map<String, Integer> peta = new LinkedHashMap<>();
        for (Barang b : semuaBarang) {
            peta.merge(b.getMerek().getId(), 1, Integer::sum);
        }
        return peta;
    }
}
