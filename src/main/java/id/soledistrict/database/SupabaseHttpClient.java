package id.soledistrict.database;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import id.soledistrict.exception.AutentikasiException;
import id.soledistrict.exception.OtorisasiException;
import id.soledistrict.exception.PenyimpananException;
import id.soledistrict.exception.SoleDistrictException;
import id.soledistrict.exception.ValidasiException;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

/**
 * Pembungkus {@link HttpClient} JDK 11+ untuk berkomunikasi dengan Supabase Auth, PostgREST, dan RPC.
 * Menerjemahkan status HTTP dan pesan PostgreSQL menjadi exception domain SoleDistrict di batas sistem.
 */
public class SupabaseHttpClient {

    private static final Duration TIMEOUT_KONEKSI = Duration.ofSeconds(10);
    private static final Duration TIMEOUT_REQUEST = Duration.ofSeconds(20);

    private final SupabaseConfig config;
    private final HttpClient httpClient;
    private final Gson gson;

    public SupabaseHttpClient(SupabaseConfig config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(TIMEOUT_KONEKSI)
                .build();
        this.gson = new Gson();
    }

    public SupabaseConfig getConfig() {
        return config;
    }

    public Gson getGson() {
        return gson;
    }

    public JsonElement getRest(String pathDanQuery, String accessToken) throws SoleDistrictException {
        return kirim("GET", config.getRestUrl() + pathDanQuery, accessToken, null, null);
    }

    public JsonElement postRest(String path, String accessToken, Object body, String preferHeader)
            throws SoleDistrictException {
        String prefer = (preferHeader == null || preferHeader.isBlank())
                ? "return=representation"
                : preferHeader;
        return kirim("POST", config.getRestUrl() + path, accessToken, body, prefer);
    }

    public JsonElement patchRest(String pathDanQuery, String accessToken, Object body)
            throws SoleDistrictException {
        return kirim("PATCH", config.getRestUrl() + pathDanQuery, accessToken, body, "return=representation");
    }

    public void deleteRest(String pathDanQuery, String accessToken) throws SoleDistrictException {
        kirim("DELETE", config.getRestUrl() + pathDanQuery, accessToken, null, null);
    }

    public JsonElement postRpc(String namaFungsi, String accessToken, Map<String, Object> argumen)
            throws SoleDistrictException {
        return kirim("POST", config.getRestUrl() + "/rpc/" + namaFungsi, accessToken, argumen, null);
    }

    public JsonElement postAuth(String path, String accessToken, Object body) throws SoleDistrictException {
        return kirim("POST", config.getAuthUrl() + path, accessToken, body, null);
    }

    private JsonElement kirim(String method, String fullUrl, String accessToken, Object body, String prefer)
            throws SoleDistrictException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(fullUrl))
                .timeout(TIMEOUT_REQUEST)
                .header("apikey", config.getPublishableKey())
                .header("Accept", "application/json");

        if (accessToken != null && !accessToken.isBlank()) {
            builder.header("Authorization", "Bearer " + accessToken);
        } else {
            builder.header("Authorization", "Bearer " + config.getPublishableKey());
        }

        if (prefer != null && !prefer.isBlank()) {
            builder.header("Prefer", prefer);
        }

        if (body != null) {
            String json = (body instanceof String) ? (String) body : gson.toJson(body);
            builder.header("Content-Type", "application/json; charset=utf-8");
            builder.method(method, HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8));
        } else if ("POST".equals(method) || "PATCH".equals(method)) {
            builder.header("Content-Type", "application/json; charset=utf-8");
            builder.method(method, HttpRequest.BodyPublishers.ofString("{}", StandardCharsets.UTF_8));
        } else {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        }

        try {
            HttpResponse<String> response = httpClient.send(
                    builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            int status = response.statusCode();
            String payload = response.body() == null ? "" : response.body().trim();

            if (status >= 200 && status < 300) {
                if (payload.isEmpty()) {
                    return new JsonObject();
                }
                return JsonParser.parseString(payload);
            }

            lemparExceptionDariHttp(status, payload);
            return new JsonObject();
        } catch (IOException ex) {
            throw new PenyimpananException(
                    "Koneksi ke server Supabase terputus. Periksa koneksi internet Anda lalu coba lagi.",
                    0, true, ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new PenyimpananException("Permintaan ke server Supabase dibatalkan.", 0, true, ex);
        }
    }

    private void lemparExceptionDariHttp(int status, String payload) throws SoleDistrictException {
        String pesanServer = ekstrakPesanError(payload);

        if (status == 401) {
            throw new AutentikasiException(pesanServer.isEmpty()
                    ? "Email/password salah atau sesi telah kedaluwarsa. Silakan login kembali."
                    : pesanServer);
        }
        if (status == 403) {
            throw new OtorisasiException(pesanServer.isEmpty()
                    ? "Anda tidak memiliki izin untuk melakukan tindakan ini."
                    : pesanServer);
        }
        if (status == 400 || status == 409 || status == 422) {
            throw new ValidasiException(pesanServer.isEmpty()
                    ? "Data ditolak oleh aturan database Supabase (HTTP " + status + ")."
                    : pesanServer);
        }
        boolean retryable = status >= 500 || status == 429;
        throw new PenyimpananException(
                pesanServer.isEmpty()
                        ? "Server Supabase mengembalikan kode HTTP " + status + "."
                        : pesanServer,
                status, retryable, null);
    }

    private static String ekstrakPesanError(String payload) {
        if (payload == null || payload.isBlank()) {
            return "";
        }
        try {
            JsonElement el = JsonParser.parseString(payload);
            if (el.isJsonObject()) {
                JsonObject obj = el.getAsJsonObject();
                for (String key : new String[] {"msg", "message", "error_description", "details", "error"}) {
                    if (obj.has(key) && !obj.get(key).isJsonNull()) {
                        String val = obj.get(key).getAsString().trim();
                        if (!val.isEmpty()) {
                            return val;
                        }
                    }
                }
            }
        } catch (RuntimeException ignored) {
            // Fallback ke payload mentah terbatas
        }
        return payload.length() > 240 ? payload.substring(0, 240) : payload;
    }

    public static String encode(String nilai) {
        return URLEncoder.encode(nilai == null ? "" : nilai, StandardCharsets.UTF_8);
    }
}
