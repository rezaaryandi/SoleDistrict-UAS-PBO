package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;

/**
 * Snapshot permanen satu baris item dalam transaksi agar riwayat tetap akurat
 * meskipun nama, harga, atau status produk diubah oleh admin di kemudian hari.
 */
public class DetailTransaksi {

    private final String id;
    private final String transaksiId;
    private final String barangId;
    private final String varianId;
    private final String skuSnapshot;
    private final String namaBarangSnapshot;
    private final String merekSnapshot;
    private final String kategoriSnapshot;
    private final int ukuranSnapshot;
    private final String warnaSnapshot;
    private final long hargaAsliSnapshot;
    private final long hargaAkhirSnapshot;
    private final int jumlah;
    private final long subtotal;

    public DetailTransaksi(String id, String transaksiId, String barangId, String varianId,
                           String skuSnapshot, String namaBarangSnapshot, String merekSnapshot,
                           String kategoriSnapshot, int ukuranSnapshot, String warnaSnapshot,
                           long hargaAsliSnapshot, long hargaAkhirSnapshot, int jumlah)
            throws ValidasiException {
        if (barangId == null || barangId.isBlank() || varianId == null || varianId.isBlank()) {
            throw new ValidasiException("detail", "Referensi barang dan varian pada detail transaksi wajib diisi.");
        }
        if (jumlah <= 0) {
            throw new ValidasiException("jumlah", "Jumlah pada detail transaksi minimal 1.");
        }
        if (hargaAsliSnapshot < 0 || hargaAkhirSnapshot < 0) {
            throw new ValidasiException("harga", "Harga snapshot tidak boleh negatif.");
        }
        this.id = id;
        this.transaksiId = transaksiId;
        this.barangId = barangId;
        this.varianId = varianId;
        this.skuSnapshot = skuSnapshot == null ? "" : skuSnapshot;
        this.namaBarangSnapshot = namaBarangSnapshot == null ? "" : namaBarangSnapshot;
        this.merekSnapshot = merekSnapshot == null ? "" : merekSnapshot;
        this.kategoriSnapshot = kategoriSnapshot == null ? "" : kategoriSnapshot;
        this.ukuranSnapshot = ukuranSnapshot;
        this.warnaSnapshot = warnaSnapshot == null ? "" : warnaSnapshot;
        this.hargaAsliSnapshot = hargaAsliSnapshot;
        this.hargaAkhirSnapshot = hargaAkhirSnapshot;
        this.jumlah = jumlah;
        this.subtotal = hargaAkhirSnapshot * jumlah;
    }

    public String getId() {
        return id;
    }

    public String getTransaksiId() {
        return transaksiId;
    }

    public String getBarangId() {
        return barangId;
    }

    public String getVarianId() {
        return varianId;
    }

    public String getSkuSnapshot() {
        return skuSnapshot;
    }

    public String getNamaBarangSnapshot() {
        return namaBarangSnapshot;
    }

    public String getMerekSnapshot() {
        return merekSnapshot;
    }

    public String getKategoriSnapshot() {
        return kategoriSnapshot;
    }

    public int getUkuranSnapshot() {
        return ukuranSnapshot;
    }

    public String getWarnaSnapshot() {
        return warnaSnapshot;
    }

    public long getHargaAsliSnapshot() {
        return hargaAsliSnapshot;
    }

    public long getHargaAkhirSnapshot() {
        return hargaAkhirSnapshot;
    }

    public int getJumlah() {
        return jumlah;
    }

    public long getSubtotal() {
        return subtotal;
    }

    public long getDiskonProdukTotal() {
        return Math.max(0L, hargaAsliSnapshot - hargaAkhirSnapshot) * jumlah;
    }

    public String getLabelVarianSnapshot() {
        return warnaSnapshot + " / EU " + ukuranSnapshot;
    }
}
