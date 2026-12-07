package id.soledistrict.database;

import id.soledistrict.exception.ValidasiException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pengelola konfigurasi koneksi Supabase dari environment variable atau berkas lokal {@code .env}.
 * Secara eksplisit menolak kunci rahasia ({@code service_role} atau {@code sb_secret_})
 * agar aplikasi desktop tidak pernah membawa hak akses admin database.
 */
public final class SupabaseConfig {

    public static final String ENV_URL = "SUPABASE_URL";
    public static final String ENV_PUBLISHABLE_KEY = "SUPABASE_PUBLISHABLE_KEY";
    public static final String ENV_LEGACY_ANON_KEY = "SUPABASE_ANON_KEY";

    private final String url;
    private final String publishableKey;

    public SupabaseConfig(String url, String publishableKey) throws ValidasiException {
        if (url == null || url.isBlank()) {
            throw new ValidasiException("SUPABASE_URL", "SUPABASE_URL belum diatur.");
        }
        String cleanUrl = url.trim();
        while (cleanUrl.endsWith("/")) {
            cleanUrl = cleanUrl.substring(0, cleanUrl.length() - 1);
        }
        if (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://localhost")
                && !cleanUrl.startsWith("http://127.0.0.1")) {
            throw new ValidasiException("SUPABASE_URL", "SUPABASE_URL harus memakai HTTPS (atau localhost untuk pengujian).");
        }
        if (cleanUrl.contains("YOUR_PROJECT_REF")) {
            throw new ValidasiException("SUPABASE_URL", "SUPABASE_URL masih berupa placeholder.");
        }
        if (publishableKey == null || publishableKey.isBlank() || publishableKey.contains("YOUR_")) {
            throw new ValidasiException("SUPABASE_PUBLISHABLE_KEY", "SUPABASE_PUBLISHABLE_KEY belum diisi.");
        }
        String cleanKey = publishableKey.trim();
        if (cleanKey.startsWith("sb_secret_") || cleanKey.toLowerCase().contains("service_role")) {
            throw new ValidasiException("SUPABASE_PUBLISHABLE_KEY",
                    "Dilarang keras memakai secret key atau service_role key pada aplikasi desktop.");
        }
        this.url = cleanUrl;
        this.publishableKey = cleanKey;
    }

    public String getUrl() {
        return url;
    }

    public String getPublishableKey() {
        return publishableKey;
    }

    public String getRestUrl() {
        return url + "/rest/v1";
    }

    public String getAuthUrl() {
        return url + "/auth/v1";
    }

    /**
     * Memuat konfigurasi dari environment variable terlebih dahulu, lalu fallback ke berkas {@code .env}
     * di direktori kerja proyek.
     *
     * @return instance {@link SupabaseConfig} yang valid
     * @throws ValidasiException jika konfigurasi belum tersedia atau masih placeholder
     */
    public static SupabaseConfig muatDariLingkungan() throws ValidasiException {
        return muatDariLingkungan(Paths.get(".env"));
    }

    /**
     * Memuat konfigurasi dari environment variable dan berkas {@code .env} tertentu.
     *
     * @param envFile lokasi berkas {@code .env} lokal
     * @return konfigurasi yang telah divalidasi
     * @throws ValidasiException jika belum dikonfigurasi dengan benar
     */
    public static SupabaseConfig muatDariLingkungan(Path envFile) throws ValidasiException {
        Map<String, String> dariFile = bacaBerkasEnv(envFile);

        String url = pilihNilai(System.getenv(ENV_URL), dariFile.get(ENV_URL));
        String key = pilihNilai(System.getenv(ENV_PUBLISHABLE_KEY), dariFile.get(ENV_PUBLISHABLE_KEY));
        if (key == null || key.isBlank()) {
            key = pilihNilai(System.getenv(ENV_LEGACY_ANON_KEY), dariFile.get(ENV_LEGACY_ANON_KEY));
        }

        return new SupabaseConfig(url, key);
    }

    /**
     * Memeriksa apakah konfigurasi Supabase valid sudah tersedia di lingkungan lokal.
     *
     * @return {@code true} jika konfigurasi siap digunakan
     */
    public static boolean isTerkonfigurasi() {
        try {
            muatDariLingkungan();
            return true;
        } catch (ValidasiException ex) {
            return false;
        }
    }

    static Map<String, String> bacaBerkasEnv(Path envFile) {
        Map<String, String> hasil = new HashMap<>();
        if (envFile == null || !Files.exists(envFile)) {
            return hasil;
        }
        try {
            List<String> lines = Files.readAllLines(envFile, StandardCharsets.UTF_8);
            for (String mentah : lines) {
                String baris = mentah.trim();
                if (baris.isEmpty() || baris.startsWith("#")) {
                    continue;
                }
                int idx = baris.indexOf('=');
                if (idx <= 0) {
                    continue;
                }
                String k = baris.substring(0, idx).trim();
                String v = baris.substring(idx + 1).trim();
                if ((v.startsWith("\"") && v.endsWith("\"")) || (v.startsWith("'") && v.endsWith("'"))) {
                    v = v.substring(1, v.length() - 1);
                }
                hasil.put(k, v);
            }
        } catch (IOException ignored) {
            // Diperlakukan sebagai belum dikonfigurasi dan ditangani oleh validator konstruktor.
        }
        return hasil;
    }

    private static String pilihNilai(String utama, String cadangan) {
        if (utama != null && !utama.isBlank()) {
            return utama.trim();
        }
        return cadangan == null ? "" : cadangan.trim();
    }

    @Override
    public String toString() {
        return "SupabaseConfig{url='" + url + "', keyConfigured=true}";
    }
}
