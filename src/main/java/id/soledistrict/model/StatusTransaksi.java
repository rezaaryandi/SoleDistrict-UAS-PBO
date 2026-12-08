package id.soledistrict.model;

/**
 * Status siklus hidup transaksi dengan aturan transisi state machine yang tegas.
 */
public enum StatusTransaksi {
    MENUNGGU("Menunggu Konfirmasi"),
    DITERIMA("Diterima"),
    DITOLAK("Ditolak");

    private final String label;

    StatusTransaksi(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Memeriksa apakah perpindahan dari status saat ini ke status tujuan diizinkan.
     * Hanya status {@code MENUNGGU} yang dapat berubah menjadi {@code DITERIMA} atau {@code DITOLAK}.
     *
     * @param target status tujuan
     * @return {@code true} jika transisi sah
     */
    public boolean dapatDiubahKe(StatusTransaksi target) {
        return this == MENUNGGU && (target == DITERIMA || target == DITOLAK);
    }

    /**
     * Mengonversi string status dari database menjadi enum {@link StatusTransaksi}.
     *
     * @param teks string status
     * @return enum status yang cocok
     */
    public static StatusTransaksi dariTeks(String teks) {
        if (teks == null) {
            return MENUNGGU;
        }
        switch (teks.trim().toUpperCase()) {
            case "DITERIMA":
                return DITERIMA;
            case "DITOLAK":
                return DITOLAK;
            default:
                return MENUNGGU;
        }
    }
}
