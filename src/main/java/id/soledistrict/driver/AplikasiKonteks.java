package id.soledistrict.driver;

import id.soledistrict.database.SupabaseConfig;
import id.soledistrict.exception.ValidasiException;
import id.soledistrict.interfaces.PencetakInvoice;
import id.soledistrict.repository.InMemoryPenyimpananData;
import id.soledistrict.repository.PenyimpananData;
import id.soledistrict.repository.SupabasePenyimpananData;
import id.soledistrict.service.AdminOperasiService;
import id.soledistrict.service.AuthService;
import id.soledistrict.service.BelanjaService;
import id.soledistrict.service.KatalogService;
import id.soledistrict.util.InvoicePrinterService;

/**
 * Wadah komposisi dependensi aplikasi SoleDistrict (Dependency Injection ringan).
 * Secara otomatis menggunakan Supabase jika {@code .env} atau environment variable telah dikonfigurasi.
 */
public class AplikasiKonteks {

    private final PenyimpananData penyimpanan;
    private final AuthService authService;
    private final KatalogService katalogService;
    private final BelanjaService belanjaService;
    private final AdminOperasiService adminService;
    private final PencetakInvoice pencetakInvoice;
    private final boolean modeSupabaseAktif;
    private final String catatanKonfigurasi;

    public AplikasiKonteks(PenyimpananData penyimpanan, boolean modeSupabaseAktif, String catatanKonfigurasi) {
        this.penyimpanan = penyimpanan;
        this.modeSupabaseAktif = modeSupabaseAktif;
        this.catatanKonfigurasi = catatanKonfigurasi == null ? "" : catatanKonfigurasi;
        this.authService = new AuthService(penyimpanan);
        this.katalogService = new KatalogService(penyimpanan, authService);
        this.belanjaService = new BelanjaService(penyimpanan, authService);
        this.adminService = new AdminOperasiService(penyimpanan, authService);
        this.pencetakInvoice = new InvoicePrinterService();
    }

    /**
     * Membuat konteks default aplikasi: prioritas utama Supabase PostgreSQL; jika {@code .env} belum
     * diisi pengguna, beralih ke mode uji lokal in-memory disertai pemberitahuan eksplisit di layar login.
     *
     * @return konteks aplikasi siap pakai
     */
    public static AplikasiKonteks buatDefault() {
        try {
            SupabaseConfig cfg = SupabaseConfig.muatDariLingkungan();
            return new AplikasiKonteks(
                    new SupabasePenyimpananData(cfg),
                    true,
                    "Terhubung ke Supabase: " + cfg.getUrl());
        } catch (ValidasiException ex) {
            return new AplikasiKonteks(
                    new InMemoryPenyimpananData(),
                    false,
                    "Konfigurasi Supabase belum diisi (" + ex.getMessage()
                            + "). Berjalan di Mode Uji Lokal — isi berkas .env untuk koneksi Supabase cloud.");
        }
    }

    public PenyimpananData getPenyimpanan() {
        return penyimpanan;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public KatalogService getKatalogService() {
        return katalogService;
    }

    public BelanjaService getBelanjaService() {
        return belanjaService;
    }

    public AdminOperasiService getAdminService() {
        return adminService;
    }

    public PencetakInvoice getPencetakInvoice() {
        return pencetakInvoice;
    }

    public boolean isModeSupabaseAktif() {
        return modeSupabaseAktif;
    }

    public String getCatatanKonfigurasi() {
        return catatanKonfigurasi;
    }
}
