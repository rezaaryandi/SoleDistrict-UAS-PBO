package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Kelas abstrak dasar untuk seluruh akun pengguna SoleDistrict.
 * ID menggunakan UUID yang berasal dari Supabase Auth dan tidak menyimpan password atau hash lokal.
 */
public abstract class Akun {

    private String id;
    private String username;
    private String email;
    private String nama;
    private String telepon;
    private String alamat;
    private LocalDateTime dibuatPada;

    protected Akun(String id, String username, String email, String nama, String telepon, String alamat)
            throws ValidasiException {
        setId(id);
        setUsername(username);
        setEmail(email);
        setNama(nama);
        setTelepon(telepon);
        setAlamat(alamat);
        this.dibuatPada = LocalDateTime.now();
    }

    /**
     * Mengembalikan peran akun untuk menentukan hak akses dan tampilan dashboard.
     *
     * @return peran akun
     */
    public abstract RoleAkun getRole();

    public String getId() {
        return id;
    }

    public final void setId(String id) throws ValidasiException {
        if (id == null || id.isBlank()) {
            throw new ValidasiException("id", "ID akun wajib diisi.");
        }
        this.id = id.trim();
    }

    public String getUsername() {
        return username;
    }

    public final void setUsername(String username) throws ValidasiException {
        if (username == null || username.trim().length() < 3) {
            throw new ValidasiException("username", "Username minimal 3 karakter.");
        }
        String bersih = username.trim();
        if (!bersih.matches("^[a-zA-Z0-9._-]+$")) {
            throw new ValidasiException("username", "Username hanya boleh berisi huruf, angka, titik, garis bawah, atau tanda hubung.");
        }
        this.username = bersih;
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) throws ValidasiException {
        if (email == null || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidasiException("email", "Format email tidak valid.");
        }
        this.email = email.trim().toLowerCase();
    }

    public String getNama() {
        return nama;
    }

    public final void setNama(String nama) throws ValidasiException {
        if (nama == null || nama.trim().length() < 2) {
            throw new ValidasiException("nama", "Nama lengkap minimal 2 karakter.");
        }
        this.nama = nama.trim();
    }

    public String getTelepon() {
        return telepon;
    }

    public final void setTelepon(String telepon) throws ValidasiException {
        if (telepon == null || telepon.isBlank()) {
            this.telepon = "";
            return;
        }
        String bersih = telepon.trim();
        if (!bersih.matches("^[0-9+\\-\\s]{8,20}$")) {
            throw new ValidasiException("telepon", "Nomor telepon harus 8-20 digit atau simbol valid.");
        }
        this.telepon = bersih;
    }

    public String getAlamat() {
        return alamat;
    }

    public final void setAlamat(String alamat) {
        this.alamat = alamat == null ? "" : alamat.trim();
    }

    public LocalDateTime getDibuatPada() {
        return dibuatPada;
    }

    public void setDibuatPada(LocalDateTime dibuatPada) {
        this.dibuatPada = dibuatPada == null ? LocalDateTime.now() : dibuatPada;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Akun)) {
            return false;
        }
        Akun akun = (Akun) o;
        return Objects.equals(id, akun.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nama + " (" + username + " - " + getRole().getLabel() + ")";
    }
}
