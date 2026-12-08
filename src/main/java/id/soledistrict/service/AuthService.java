package id.soledistrict.service;

import id.soledistrict.exception.AutentikasiException;
import id.soledistrict.exception.SoleDistrictException;
import id.soledistrict.exception.ValidasiException;
import id.soledistrict.model.Akun;
import id.soledistrict.model.SesiPengguna;
import id.soledistrict.repository.PenyimpananData;

/**
 * Layanan autentikasi, registrasi pelanggan, pembaruan profil, dan manajemen sesi aktif.
 */
public class AuthService {

    private final PenyimpananData penyimpanan;
    private SesiPengguna sesiAktif;

    public AuthService(PenyimpananData penyimpanan) {
        this.penyimpanan = penyimpanan;
    }

    public SesiPengguna getSesiAktif() throws SoleDistrictException {
        if (sesiAktif == null) {
            throw new AutentikasiException("Belum ada akun yang login.");
        }
        sesiAktif = penyimpanan.segarkanSesiJikaPerlu(sesiAktif);
        return sesiAktif;
    }

    public boolean isSudahLogin() {
        return sesiAktif != null && sesiAktif.getAkun() != null;
    }

    public SesiPengguna login(String email, String password) throws SoleDistrictException {
        if (email == null || email.isBlank()) {
            throw new ValidasiException("email", "Email wajib diisi.");
        }
        if (password == null || password.isEmpty()) {
            throw new ValidasiException("password", "Kata sandi wajib diisi.");
        }
        this.sesiAktif = penyimpanan.login(email.trim().toLowerCase(), password);
        return this.sesiAktif;
    }

    /**
     * Mendaftarkan akun pelanggan baru. Registrasi publik tidak pernah menghasilkan akun admin.
     *
     * @return sesi aktif jika langsung login, atau {@code null} jika menunggu verifikasi email
     */
    public SesiPengguna registerPelanggan(String nama, String username, String email,
                                          String telepon, String alamat,
                                          String password, String konfirmasiPassword)
            throws SoleDistrictException {
        if (nama == null || nama.trim().length() < 2) {
            throw new ValidasiException("nama", "Nama lengkap minimal 2 karakter.");
        }
        if (username == null || !username.trim().matches("^[a-zA-Z0-9._-]{3,32}$")) {
            throw new ValidasiException("username", "Username minimal 3 karakter (huruf, angka, ., _, -).");
        }
        if (email == null || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidasiException("email", "Format email tidak valid.");
        }
        if (password == null || password.length() < 6) {
            throw new ValidasiException("password", "Kata sandi minimal 6 karakter.");
        }
        if (!password.equals(konfirmasiPassword)) {
            throw new ValidasiException("konfirmasiPassword", "Konfirmasi kata sandi tidak cocok.");
        }

        SesiPengguna hasil = penyimpanan.registerPelanggan(
                username.trim(), email.trim().toLowerCase(), nama.trim(),
                telepon == null ? "" : telepon.trim(),
                alamat == null ? "" : alamat.trim(),
                password);
        if (hasil != null) {
            this.sesiAktif = hasil;
        }
        return hasil;
    }

    public Akun perbaruiProfil(String nama, String telepon, String alamat) throws SoleDistrictException {
        SesiPengguna sesi = getSesiAktif();
        if (nama == null || nama.trim().length() < 2) {
            throw new ValidasiException("nama", "Nama lengkap minimal 2 karakter.");
        }
        Akun diperbarui = penyimpanan.perbaruiProfil(sesi, nama.trim(), telepon, alamat);
        this.sesiAktif = new SesiPengguna(
                diperbarui, sesi.getAccessToken(), sesi.getRefreshToken(), sesi.getKedaluwarsaPada());
        return diperbarui;
    }

    public void logout() {
        if (sesiAktif != null) {
            penyimpanan.logout(sesiAktif);
            sesiAktif = null;
        }
    }
}
