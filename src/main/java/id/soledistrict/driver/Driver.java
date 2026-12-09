package id.soledistrict.driver;

import id.soledistrict.model.Akun;
import id.soledistrict.service.AuthService;

/**
 * Kelas abstrak controller utama sesuai kelas {@code Driver} pada diagram kelas resmi.
 * Diimplementasikan secara polimorfik oleh {@link CustomerDriver} dan {@link AdminDriver}.
 */
public abstract class Driver {

    protected final AplikasiKonteks konteks;
    protected Akun akunAktif;
    protected Runnable aksiTampilkanMenu;

    protected Driver(AplikasiKonteks konteks, Akun akunAktif) {
        this.konteks = konteks;
        this.akunAktif = akunAktif;
    }

    public Akun getAkunAktif() {
        return akunAktif;
    }

    public AplikasiKonteks getKonteks() {
        return konteks;
    }

    public void setAksiTampilkanMenu(Runnable aksiTampilkanMenu) {
        this.aksiTampilkanMenu = aksiTampilkanMenu;
    }

    /**
     * Menampilkan menu atau antarmuka utama yang sesuai dengan peran pengguna.
     */
    public abstract void tampilkanMenu();

    /**
     * Membersihkan sesi login aktif.
     */
    public void logout() {
        AuthService auth = konteks.getAuthService();
        auth.logout();
        this.akunAktif = null;
    }
}
