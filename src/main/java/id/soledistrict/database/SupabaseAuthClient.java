package id.soledistrict.database;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import id.soledistrict.exception.AutentikasiException;
import id.soledistrict.exception.SoleDistrictException;
import id.soledistrict.exception.ValidasiException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Klien autentikasi untuk endpoint {@code /auth/v1} Supabase (login email/password, signup pelanggan,
 * refresh token, dan logout). Tidak pernah menyimpan password pengguna di penyimpanan lokal.
 */
public class SupabaseAuthClient {

    /**
     * Hasil mentah operasi autentikasi sebelum profil lengkap akun dimuat dari tabel {@code public.akun}.
     */
    public static class HasilAuth {
        private final String userId;
        private final String email;
        private final String accessToken;
        private final String refreshToken;
        private final Instant kedaluwarsaPada;
        private final boolean butuhVerifikasiEmail;

        public HasilAuth(String userId, String email, String accessToken, String refreshToken,
                         Instant kedaluwarsaPada, boolean butuhVerifikasiEmail) {
            this.userId = userId;
            this.email = email;
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.kedaluwarsaPada = kedaluwarsaPada;
            this.butuhVerifikasiEmail = butuhVerifikasiEmail;
        }

        public String getUserId() {
            return userId;
        }

        public String getEmail() {
            return email;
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

        public boolean isButuhVerifikasiEmail() {
            return butuhVerifikasiEmail;
        }
    }

    private final SupabaseHttpClient http;

    public SupabaseAuthClient(SupabaseHttpClient http) {
        this.http = http;
    }

    public HasilAuth login(String email, String password) throws SoleDistrictException {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new AutentikasiException("Email dan kata sandi wajib diisi.");
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("email", email.trim().toLowerCase());
        body.put("password", password);

        try {
            JsonElement res = http.postAuth("/token?grant_type=password", null, body);
            return parseHasilAuth(res.getAsJsonObject(), false);
        } catch (ValidasiException ex) {
            throw new AutentikasiException(terjemahkanPesanAuth(ex.getMessage()), ex);
        } catch (AutentikasiException ex) {
            throw new AutentikasiException(terjemahkanPesanAuth(ex.getMessage()), ex);
        }
    }

    public HasilAuth registerPelanggan(String email, String password, String username,
                                       String nama, String telepon, String alamat)
            throws SoleDistrictException {
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("username", username.trim());
        meta.put("nama", nama.trim());
        meta.put("telepon", telepon == null ? "" : telepon.trim());
        meta.put("alamat", alamat == null ? "" : alamat.trim());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("email", email.trim().toLowerCase());
        body.put("password", password);
        body.put("data", meta);

        try {
            JsonElement res = http.postAuth("/signup", null, body);
            return parseHasilAuth(res.getAsJsonObject(), true);
        } catch (ValidasiException ex) {
            throw new ValidasiException("email", terjemahkanPesanAuth(ex.getMessage()));
        } catch (AutentikasiException ex) {
            throw new AutentikasiException(terjemahkanPesanAuth(ex.getMessage()), ex);
        }
    }

    public HasilAuth refreshSession(String refreshToken) throws SoleDistrictException {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new AutentikasiException("Refresh token tidak tersedia. Silakan login kembali.");
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("refresh_token", refreshToken);
        JsonElement res = http.postAuth("/token?grant_type=refresh_token", null, body);
        return parseHasilAuth(res.getAsJsonObject(), false);
    }

    public void logout(String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            return;
        }
        try {
            http.postAuth("/logout", accessToken, Map.of());
        } catch (SoleDistrictException ignored) {
            // Logout lokal tetap membersihkan sesi meskipun server tidak terjangkau.
        }
    }

    private static HasilAuth parseHasilAuth(JsonObject obj, boolean modeSignup) throws AutentikasiException {
        String accessToken = ambilString(obj, "access_token");
        String refreshToken = ambilString(obj, "refresh_token");
        long expiresIn = obj.has("expires_in") && !obj.get("expires_in").isJsonNull()
                ? obj.get("expires_in").getAsLong()
                : 3600L;

        JsonObject userObj = obj.has("user") && obj.get("user").isJsonObject()
                ? obj.getAsJsonObject("user")
                : obj;

        String userId = ambilString(userObj, "id");
        String email = ambilString(userObj, "email");

        if (userId.isEmpty()) {
            throw new AutentikasiException("Respons autentikasi Supabase tidak menyertakan ID pengguna.");
        }

        boolean butuhVerifikasi = modeSignup && accessToken.isEmpty();
        Instant kedaluwarsa = Instant.now().plusSeconds(expiresIn);
        return new HasilAuth(userId, email, accessToken, refreshToken, kedaluwarsa, butuhVerifikasi);
    }

    private static String ambilString(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return "";
        }
        return obj.get(key).getAsString();
    }

    private static String terjemahkanPesanAuth(String pesan) {
        if (pesan == null || pesan.isBlank()) {
            return "Email atau kata sandi salah.";
        }
        String lower = pesan.toLowerCase();
        if (lower.contains("invalid login credentials")) {
            return "Email atau kata sandi tidak sesuai.";
        }
        if (lower.contains("email not confirmed")) {
            return "Email belum dikonfirmasi. Periksa kotak masuk atau nonaktifkan Confirm Email di pengaturan Supabase Auth untuk pengujian.";
        }
        if (lower.contains("user already registered")) {
            return "Email ini sudah terdaftar. Silakan gunakan halaman masuk.";
        }
        if (lower.contains("email address") && lower.contains("invalid")) {
            return "Email ditolak oleh filter validasi Supabase. Gunakan alamat email yang lebih spesifik/asli (bukan email uji singkat) atau nonaktifkan Confirm Email di Supabase Auth.";
        }
        if (lower.contains("rate limit")) {
            return "Batas pengiriman email Supabase tercapai. Nonaktifkan Confirm Email di Authentication > Providers > Email pada dashboard Supabase.";
        }
        return pesan;
    }
}
