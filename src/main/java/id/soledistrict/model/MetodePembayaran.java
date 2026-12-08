package id.soledistrict.model;

/**
 * Metode pembayaran simulasi yang tersedia saat checkout.
 */
public enum MetodePembayaran {
    QRIS("QRIS (Simulasi)", "Pindai kode QRIS simulasi SoleDistrict"),
    BANK("Transfer Bank (Simulasi)", "Transfer ke Virtual Account simulasi SoleDistrict"),
    COD("Bayar di Tempat / COD", "Bayar tunai kepada kurir saat sepatu diterima");

    private final String label;
    private final String deskripsi;

    MetodePembayaran(String label, String deskripsi) {
        this.label = label;
        this.deskripsi = deskripsi;
    }

    public String getLabel() {
        return label;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public static MetodePembayaran dariTeks(String teks) {
        if (teks == null) {
            return QRIS;
        }
        switch (teks.trim().toUpperCase()) {
            case "BANK":
                return BANK;
            case "COD":
                return COD;
            default:
                return QRIS;
        }
    }
}
