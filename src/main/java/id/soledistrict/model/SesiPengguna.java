package id.soledistrict.model;

import java.time.Instant;

/**
 * Menyimpan informasi sesi aktif pengguna yang sedang login termasuk JWT Supabase.
 * Token hanya disimpan di memori selama aplikasi berjalan dan dibersihkan saat logout.
 */
public class SesiPengguna {

    private final Akun akun;
    private final String accessToken;
    private final String refreshToken;
    private final Instant kedaluwarsaPada;

    public SesiPengguna(Akun akun, String accessToken, String refreshToken, Instant kedaluwarsaPada) {
        this.akun = akun;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.kedaluwarsaPada = kedaluwarsaPada;
    }

    public Akun getAkun() {
        return akun;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public Instant getKedaluwarsaPada() {
        return kedaluwarsaPada;
    }

    /**
     * Memeriksa apakah token akses telah atau hampir kedaluwarsa (margin 60 detik).
     *
     * @return {@code true} jika perlu refresh token
     */
    public boolean isPerluRefresh() {
        return kedaluwarsaPada != null && Instant.now().plusSeconds(60).isAfter(kedaluwarsaPada);
    }

    public boolean isAdmin() {
        return akun != null && akun.getRole() == RoleAkun.ADMIN;
    }

    public boolean isCustomer() {
        return akun != null && akun.getRole() == RoleAkun.CUSTOMER;
    }
}
