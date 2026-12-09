package id.soledistrict.model;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Agregasi laporan penjualan yang dihitung murni dari transaksi berstatus {@code DITERIMA}
 * dalam rentang tanggal penerimaan.
 */
public class LaporanPenjualan {

    /**
     * Baris peringkat produk terlaris berdasarkan unit terjual.
     */
    public static class ItemRankingProduk {
        private final String barangId;
        private final String namaBarang;
        private final String kategori;
        private final int unitTerjual;
        private final long nilaiTransaksi;

        public ItemRankingProduk(String barangId, String namaBarang, String kategori,
                                 int unitTerjual, long nilaiTransaksi) {
            this.barangId = barangId;
            this.namaBarang = namaBarang;
            this.kategori = kategori;
            this.unitTerjual = unitTerjual;
            this.nilaiTransaksi = nilaiTransaksi;
        }

        public String getBarangId() {
            return barangId;
        }

        public String getNamaBarang() {
            return namaBarang;
        }

        public String getKategori() {
            return kategori;
        }

        public int getUnitTerjual() {
            return unitTerjual;
        }

        public long getNilaiTransaksi() {
            return nilaiTransaksi;
        }
    }

    private final LocalDate tanggalMulai;
    private final LocalDate tanggalBerakhir;
    private final long totalNilaiTransaksiDiterima;
    private final int jumlahTransaksiDiterima;
    private final int totalUnitTerjual;
    private final Map<LocalDate, Long> penjualanPerHari;
    private final List<ItemRankingProduk> rankingProduk;
    private final Map<String, Long> penjualanPerKategori;

    public LaporanPenjualan(LocalDate tanggalMulai, LocalDate tanggalBerakhir,
                            long totalNilaiTransaksiDiterima, int jumlahTransaksiDiterima,
                            int totalUnitTerjual, Map<LocalDate, Long> penjualanPerHari,
                            List<ItemRankingProduk> rankingProduk,
                            Map<String, Long> penjualanPerKategori) {
        this.tanggalMulai = tanggalMulai;
        this.tanggalBerakhir = tanggalBerakhir;
        this.totalNilaiTransaksiDiterima = totalNilaiTransaksiDiterima;
        this.jumlahTransaksiDiterima = jumlahTransaksiDiterima;
        this.totalUnitTerjual = totalUnitTerjual;
        this.penjualanPerHari = penjualanPerHari == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(penjualanPerHari));
        this.rankingProduk = rankingProduk == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(rankingProduk);
        this.penjualanPerKategori = penjualanPerKategori == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(penjualanPerKategori));
    }

    public LocalDate getTanggalMulai() {
        return tanggalMulai;
    }

    public LocalDate getTanggalBerakhir() {
        return tanggalBerakhir;
    }

    public long getTotalNilaiTransaksiDiterima() {
        return totalNilaiTransaksiDiterima;
    }

    public int getJumlahTransaksiDiterima() {
        return jumlahTransaksiDiterima;
    }

    public int getTotalUnitTerjual() {
        return totalUnitTerjual;
    }

    public Map<LocalDate, Long> getPenjualanPerHari() {
        return penjualanPerHari;
    }

    public List<ItemRankingProduk> getRankingProduk() {
        return rankingProduk;
    }

    public Map<String, Long> getPenjualanPerKategori() {
        return penjualanPerKategori;
    }
}
