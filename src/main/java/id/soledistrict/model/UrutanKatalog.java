package id.soledistrict.model;

/**
 * Urutan penyortiran katalog sepatu.
 */
public enum UrutanKatalog {
    TERBARU("Terbaru"),
    TERMURAH("Harga Termurah"),
    TERMAHAL("Harga Termahal"),
    TERLARIS("Terlaris");

    private final String label;

    UrutanKatalog(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
