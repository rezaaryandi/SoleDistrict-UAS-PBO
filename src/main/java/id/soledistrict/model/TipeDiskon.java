package id.soledistrict.model;

/**
 * Jenis perhitungan diskon untuk promo produk maupun voucher belanja.
 */
public enum TipeDiskon {
    PERSEN("Persentase (%)"),
    NOMINAL("Nominal (Rp)");

    private final String label;

    TipeDiskon(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static TipeDiskon dariTeks(String teks) {
        if (teks != null && "NOMINAL".equalsIgnoreCase(teks.trim())) {
            return NOMINAL;
        }
        return PERSEN;
    }
}
