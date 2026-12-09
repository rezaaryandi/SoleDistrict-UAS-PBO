package id.soledistrict;

import id.soledistrict.driver.AdminDriver;
import id.soledistrict.driver.AplikasiKonteks;
import id.soledistrict.driver.CustomerDriver;
import id.soledistrict.driver.Driver;
import id.soledistrict.exception.SoleDistrictException;
import id.soledistrict.model.Admin;
import id.soledistrict.model.Akun;
import id.soledistrict.model.Customer;
import id.soledistrict.model.RoleAkun;
import id.soledistrict.model.SesiPengguna;
import id.soledistrict.view.MainFrame;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import javax.swing.SwingUtilities;

/**
 * Titik masuk utama aplikasi desktop SOLEDISTRICT. sesuai kelas {@code Main} pada diagram kelas resmi.
 * Menyimpan referensi {@code akun} aktif dan {@code driverAkun} aktif, serta memasang Nimbus Look and Feel
 * dan meluncurkan antarmuka GUI di Event Dispatch Thread ({@link SwingUtilities#invokeLater}).
 */
public class Main {

    public Akun akun;
    public Driver driverAkun;
    private final AplikasiKonteks konteks;

    public Main() {
        this(AplikasiKonteks.buatDefault());
    }

    public Main(AplikasiKonteks konteks) {
        this.konteks = konteks;
    }

    /**
     * Memulai proses login secara programatis (berguna untuk pengujian terintegrasi maupun bootstrap).
     *
     * @param email email akun
     * @param password kata sandi akun
     * @throws SoleDistrictException jika kredensial tidak sesuai atau koneksi gagal
     */
    public void login(String email, String password) throws SoleDistrictException {
        SesiPengguna sesi = konteks.getAuthService().login(email, password);
        this.akun = sesi.getAkun();
        if (this.akun.getRole() == RoleAkun.ADMIN && this.akun instanceof Admin) {
            this.driverAkun = new AdminDriver(konteks, (Admin) this.akun);
        } else if (this.akun instanceof Customer) {
            this.driverAkun = new CustomerDriver(konteks, (Customer) this.akun);
        }
    }

    /**
     * Membuka jendela utama aplikasi pada layar Login sesuai alur resmi UAS PBO.
     */
    public void login() {
        ThemeSoleDistrict.pasangNimbus();
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(konteks, driverBaru -> {
                this.driverAkun = driverBaru;
                this.akun = driverBaru == null ? null : driverBaru.getAkunAktif();
            });
            frame.setVisible(true);
        });
    }

    public AplikasiKonteks getKonteks() {
        return konteks;
    }

    /**
     * Entry point aplikasi desktop SOLEDISTRICT.
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        Main app = new Main();
        app.login();
    }
}
