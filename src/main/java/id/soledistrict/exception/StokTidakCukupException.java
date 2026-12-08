package id.soledistrict.exception;

/**
 * Exception yang dilempar ketika jumlah pesanan atau pengurangan stok melebihi stok tersedia.
 */
public class StokTidakCukupException extends SoleDistrictException {

    private final String sku;
    private final int diminta;
    private final int tersedia;

    /**
     * Membuat exception kekurangan stok dengan detail SKU dan jumlahnya.
     *
     * @param sku kode SKU varian sepatu
     * @param diminta jumlah unit yang diminta
     * @param tersedia jumlah stok tersedia saat pengecekan
     */
    public StokTidakCukupException(String sku, int diminta, int tersedia) {
        super(String.format(
                "Stok untuk varian %s tidak mencukupi. Diminta %d, tersedia %d pasang.",
                sku, diminta, tersedia));
        this.sku = sku;
        this.diminta = diminta;
        this.tersedia = tersedia;
    }

    public String getSku() {
        return sku;
    }

    public int getDiminta() {
        return diminta;
    }

    public int getTersedia() {
        return tersedia;
    }
}
