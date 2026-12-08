package id.soledistrict.model;

/**
 * Peran pengguna yang menentukan hak akses dan halaman tujuan setelah login.
 */
public enum RoleAkun {
    CUSTOMER("Pelanggan"),
    ADMIN("Admin");

    private final String label;

    RoleAkun(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Mengonversi string role dari penyimpanan menjadi enum {@link RoleAkun}.
     *
     * @param teks teks role (case-insensitive)
     * @return enum role yang sesuai
     */
    public static RoleAkun dariTeks(String teks) {
        if (teks == null || teks.isBlank()) {
            return CUSTOMER;
        }
        String normal = teks.trim().toUpperCase();
        if ("ADMIN".equals(normal)) {
            return ADMIN;
        }
        return CUSTOMER;
    }
}
