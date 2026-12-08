package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;

/**
 * Representasi akun administrator yang mengelola katalog, stok, promo, transaksi, dan laporan.
 */
public class Admin extends Akun {

    private String jabatan;

    public Admin(String id, String username, String email, String nama, String telepon, String alamat)
            throws ValidasiException {
        this(id, username, email, nama, telepon, alamat, "Administrator SoleDistrict");
    }

    public Admin(String id, String username, String email, String nama, String telepon, String alamat, String jabatan)
            throws ValidasiException {
        super(id, username, email, nama, telepon, alamat);
        this.jabatan = (jabatan == null || jabatan.isBlank()) ? "Administrator SoleDistrict" : jabatan.trim();
    }

    @Override
    public RoleAkun getRole() {
        return RoleAkun.ADMIN;
    }

    public String getJabatan() {
        return jabatan;
    }

    public void setJabatan(String jabatan) {
        if (jabatan != null && !jabatan.isBlank()) {
            this.jabatan = jabatan.trim();
        }
    }
}
