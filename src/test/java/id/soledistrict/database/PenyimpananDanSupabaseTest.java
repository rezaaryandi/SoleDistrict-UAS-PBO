package id.soledistrict.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import id.soledistrict.exception.AutentikasiException;
import id.soledistrict.exception.OtorisasiException;
import id.soledistrict.exception.PenyimpananException;
import id.soledistrict.exception.ValidasiException;
import id.soledistrict.model.Barang;
import id.soledistrict.model.Invoice;
import id.soledistrict.model.MetodePembayaran;
import id.soledistrict.model.RoleAkun;
import id.soledistrict.model.SesiPengguna;
import id.soledistrict.model.StatusTransaksi;
import id.soledistrict.model.Transaksi;
import id.soledistrict.model.VarianBarang;
import id.soledistrict.repository.BarangRepositori;
import id.soledistrict.repository.InMemoryPenyimpananData;
import id.soledistrict.repository.SupabasePenyimpananData;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pengujian unit Modul 2 untuk berkas TXT 24 produk, konfigurasi keamanan Supabase,
 * adapter HTTP/Auth/RPC terhadap server simulasi lokal, dan aturan isolasi data.
 */
class PenyimpananDanSupabaseTest {

    @Test
    void katalogTxtMemuat24ProdukDanRoundTripEksporSertaSeedSql(@TempDir Path tempDir) throws Exception {
        KatalogTxtManager manager = new KatalogTxtManager();
        List<Barang> produk = manager.imporDariTxt(Paths.get("data", "barang.txt"), Paths.get("data", "varian.txt"));

        assertEquals(24, produk.size());
        assertEquals("SD001", produk.get(0).getId());
        assertEquals("Nike Dunk Low", produk.get(0).getNama());
        assertEquals("SD024", produk.get(23).getId());
        assertEquals("Columbia Newton Ridge", produk.get(23).getNama());

        long jumlahHabis = produk.stream()
                .flatMap(b -> b.getDaftarVarian().stream())
                .filter(VarianBarang::isHabis)
                .count();
        long jumlahMenipis = produk.stream()
                .flatMap(b -> b.getDaftarVarian().stream())
                .filter(v -> v.isStokMenipis(VarianBarang.AMBANG_STOK_MENIPIS_DEFAULT))
                .count();
        assertTrue(jumlahHabis >= 4, "Harus ada varian habis untuk pengujian UI/stok");
        assertTrue(jumlahMenipis >= 10, "Harus ada varian stok menipis (<=5) untuk pengujian notifikasi admin");

        Path expBarang = tempDir.resolve("ekspor_barang.txt");
        Path expVarian = tempDir.resolve("ekspor_varian.txt");
        Path seedOut = tempDir.resolve("seed_test.sql");

        manager.eksporKeTxt(produk, expBarang, expVarian);
        List<Barang> hasilUlang = manager.imporDariTxt(expBarang, expVarian);
        assertEquals(24, hasilUlang.size());
        assertEquals(produk.get(0).getDaftarVarian().size(), hasilUlang.get(0).getDaftarVarian().size());

        manager.hasilkanSeedSql(produk, seedOut);
        String sql = Files.readString(seedOut, StandardCharsets.UTF_8);
        assertTrue(sql.contains("ON CONFLICT (id) DO NOTHING"));
        assertTrue(sql.contains("'SD001'"));
        assertTrue(sql.contains("'SD024'"));
    }

    @Test
    void supabaseConfigMenolakSecretKeyDanPlaceholder(@TempDir Path tempDir) throws Exception {
        assertThrows(ValidasiException.class,
                () -> new SupabaseConfig("https://YOUR_PROJECT_REF.supabase.co", "sb_publishable_abc123"));
        assertThrows(ValidasiException.class,
                () -> new SupabaseConfig("https://demo.supabase.co", "sb_secret_TIDAK_BOLEH"));
        assertThrows(ValidasiException.class,
                () -> new SupabaseConfig("https://demo.supabase.co", "eyJ_service_role_key"));

        Path envFile = tempDir.resolve(".env");
        Files.writeString(envFile,
                "SUPABASE_URL=https://proyekdemo.supabase.co\nSUPABASE_PUBLISHABLE_KEY=sb_publishable_valid123\n",
                StandardCharsets.UTF_8);
        SupabaseConfig cfg = SupabaseConfig.muatDariLingkungan(envFile);
        assertEquals("https://proyekdemo.supabase.co", cfg.getUrl());
        assertEquals("sb_publishable_valid123", cfg.getPublishableKey());
    }

    @Test
    void supabaseAdapterAuthDanPemetaanHttpErrorMelaluiMockServer() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        int port = server.getAddress().getPort();

        server.createContext("/auth/v1/token", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            if (body.contains("salah@example.com")) {
                kirimJson(exchange, 401, "{\"error_description\":\"Invalid login credentials\"}");
                return;
            }
            kirimJson(exchange, 200,
                    "{\"access_token\":\"jwt-demo-123\",\"refresh_token\":\"ref-123\",\"expires_in\":3600,"
                            + "\"user\":{\"id\":\"11111111-1111-1111-1111-111111111111\",\"email\":\"uji@example.com\"}}");
        });

        server.createContext("/rest/v1/akun", exchange -> kirimJson(exchange, 200,
                "[{\"id\":\"11111111-1111-1111-1111-111111111111\",\"username\":\"uji_user\","
                        + "\"email\":\"uji@example.com\",\"nama\":\"Pengguna Uji\","
                        + "\"telepon\":\"081234567890\",\"alamat\":\"Jl. Uji 1\",\"role\":\"CUSTOMER\"}]"));

        server.createContext("/rest/v1/kategori", exchange -> {
            if ("DELETE".equals(exchange.getRequestMethod())) {
                kirimJson(exchange, 403, "{\"message\":\"Akses RLS ditolak\"}");
                return;
            }
            kirimJson(exchange, 200, "[{\"id\":\"KAT01\",\"nama\":\"Sneakers\",\"deskripsi\":\"Streetwear\"}]");
        });

        server.createContext("/rest/v1/merek", exchange ->
                kirimJson(exchange, 500, "{\"message\":\"Gangguan sementara server\"}"));

        server.start();
        try {
            SupabaseConfig cfg = new SupabaseConfig("http://127.0.0.1:" + port, "sb_publishable_local_test");
            SupabasePenyimpananData repo = new SupabasePenyimpananData(cfg);

            SesiPengguna sesi = repo.login("uji@example.com", "rahasia123");
            assertEquals(RoleAkun.CUSTOMER, sesi.getAkun().getRole());
            assertEquals("uji_user", sesi.getAkun().getUsername());
            assertEquals(1, repo.muatSemuaKategori(sesi).size());

            assertThrows(AutentikasiException.class, () -> repo.login("salah@example.com", "salah"));
            assertThrows(OtorisasiException.class, () -> repo.hapusKategori(sesi, "KAT01"));

            PenyimpananException serverErr = assertThrows(PenyimpananException.class,
                    () -> repo.muatSemuaMerek(sesi));
            assertTrue(serverErr.isDapatDicobaUlang());
            assertEquals(500, serverErr.getStatusHttp());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void alurCheckoutIdempotenReservasiTerimaTolakDanIsolasiAntarAkun() throws Exception {
        InMemoryPenyimpananData repo = new InMemoryPenyimpananData();
        SesiPengguna sesiCust1 = repo.login("pelanggan@soledistrict.test", "pelanggan1234");
        SesiPengguna sesiCust2 = repo.login("farhan@soledistrict.test", "farhan1234");
        SesiPengguna sesiAdmin = repo.login("admin@soledistrict.test", "admin1234");

        // BarangRepositori (implementasi interface Repositori<Barang, String>)
        BarangRepositori barangRepo = new BarangRepositori(repo, () -> sesiCust1);
        assertEquals(24, barangRepo.cariSemua().size());

        // Tambah item VAR001 (stok awal 12) sebanyak 2 pasang
        repo.simpanItemKeranjang(sesiCust1, "SD001", "VAR001", 2, true);
        String idemKey = "IDEM-CHECKOUT-001";
        Transaksi trx1 = repo.checkoutAtomik(sesiCust1, idemKey, "Nadia Kusuma", "081234567890",
                "Jl. Teuku Umar 45", MetodePembayaran.QRIS, "", "SOLE10", List.of("VAR001"));

        // Klik ganda dengan idempotency key sama mengembalikan transaksi yang sama tanpa dobel reservasi
        Transaksi trxUlang = repo.checkoutAtomik(sesiCust1, idemKey, "Nadia Kusuma", "081234567890",
                "Jl. Teuku Umar 45", MetodePembayaran.QRIS, "", "SOLE10", List.of("VAR001"));
        assertEquals(trx1.getId(), trxUlang.getId());

        VarianBarang vSetelahCheckout = barangRepo.cariBerdasarkanId("SD001").orElseThrow()
                .cariVarianBerdasarkanId("VAR001").orElseThrow();
        assertEquals(12, vSetelahCheckout.getStokFisik());
        assertEquals(2, vSetelahCheckout.getStokReservasi());
        assertEquals(10, vSetelahCheckout.getStokTersedia());

        // Pelanggan tidak boleh menerima transaksi atau melihat transaksi akun lain
        assertThrows(OtorisasiException.class, () -> repo.terimaTransaksiAtomik(sesiCust1, trx1.getId()));
        assertTrue(repo.muatTransaksiPelanggan(sesiCust2).isEmpty());

        // Admin menerima transaksi -> stok fisik berkurang jadi 10, reservasi 0, 1 invoice terbit
        Invoice inv = repo.terimaTransaksiAtomik(sesiAdmin, trx1.getId());
        assertEquals(StatusTransaksi.DITERIMA, inv.getTransaksi().getStatus());
        assertEquals(10, vSetelahCheckout.getStokFisik());
        assertEquals(0, vSetelahCheckout.getStokReservasi());
        assertEquals(1, repo.muatInvoicePelanggan(sesiCust1).size());
        assertThrows(OtorisasiException.class,
                () -> repo.muatInvoiceBerdasarkanTransaksi(sesiCust2, trx1.getId()));

        // Transaksi kedua lalu ditolak admin -> stok reservasi kembali, fisik utuh, tanpa invoice
        repo.simpanItemKeranjang(sesiCust1, "SD001", "VAR001", 3, true);
        Transaksi trx2 = repo.checkoutAtomik(sesiCust1, "IDEM-CHECKOUT-002", "Nadia Kusuma", "081234567890",
                "Jl. Teuku Umar 45", MetodePembayaran.COD, "", "", List.of("VAR001"));
        assertEquals(3, vSetelahCheckout.getStokReservasi());

        Transaksi ditolak = repo.tolakTransaksiAtomik(sesiAdmin, trx2.getId(), "Pesanan dibatalkan atas permintaan pembeli");
        assertEquals(StatusTransaksi.DITOLAK, ditolak.getStatus());
        assertEquals(10, vSetelahCheckout.getStokFisik());
        assertEquals(0, vSetelahCheckout.getStokReservasi());
        assertFalse(repo.muatInvoiceBerdasarkanTransaksi(sesiCust1, trx2.getId()).isPresent());
    }

    private static void kirimJson(com.sun.net.httpserver.HttpExchange exchange, int status, String json)
            throws java.io.IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
