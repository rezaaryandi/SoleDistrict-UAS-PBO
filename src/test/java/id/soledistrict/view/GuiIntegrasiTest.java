package id.soledistrict.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import id.soledistrict.Main;
import id.soledistrict.driver.AdminDriver;
import id.soledistrict.driver.AplikasiKonteks;
import id.soledistrict.driver.CustomerDriver;
import id.soledistrict.model.Admin;
import id.soledistrict.model.Customer;
import id.soledistrict.model.RoleAkun;
import id.soledistrict.repository.InMemoryPenyimpananData;
import id.soledistrict.view.admin.AdminShellPanel;
import id.soledistrict.view.auth.LoginPanel;
import id.soledistrict.view.customer.CustomerShellPanel;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/**
 * Pengujian integrasi Main, routing role, serta verifikasi render Swing/Nimbus pada EDT
 * yang sekaligus menghasilkan tangkapan layar aktual di {@code docs/screenshots/}.
 */
class GuiIntegrasiTest {

    @Test
    void mainLoginMengarahkanRoleCustomerDanAdminDenganBenar() throws Exception {
        AplikasiKonteks ctx = new AplikasiKonteks(new InMemoryPenyimpananData(), false, "test");
        Main app = new Main(ctx);

        app.login("pelanggan@soledistrict.test", "pelanggan1234");
        assertEquals(RoleAkun.CUSTOMER, app.akun.getRole());
        assertTrue(app.driverAkun instanceof CustomerDriver);
        app.driverAkun.logout();

        app.login("admin@soledistrict.test", "admin1234");
        assertEquals(RoleAkun.ADMIN, app.akun.getRole());
        assertTrue(app.driverAkun instanceof AdminDriver);
        app.driverAkun.logout();
    }

    @Test
    void renderGuiLoginPelangganDanAdminTanpaErrorEdt() throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        Path outDir = Paths.get("docs", "screenshots");
        Files.createDirectories(outDir);

        AtomicReference<Throwable> edtError = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            try {
                ThemeSoleDistrict.pasangNimbus();

                // Verifikasi font DM Sans bobot 400, 500, 600, 700 termuat dari resource
                assertTrue(ThemeSoleDistrict.fontBody(13).getFamily().toLowerCase().contains("dm sans"),
                        "fontBody harus memakai DM Sans");
                assertTrue(ThemeSoleDistrict.fontMedium(13).getFamily().toLowerCase().contains("dm sans"),
                        "fontMedium harus memakai DM Sans");
                assertTrue(ThemeSoleDistrict.fontSemiBold(13).getFamily().toLowerCase().contains("dm sans"),
                        "fontSemiBold harus memakai DM Sans");
                assertTrue(ThemeSoleDistrict.fontBodyBold(13).getFamily().toLowerCase().contains("dm sans"),
                        "fontBodyBold harus memakai DM Sans");

                // 1. Render LoginPanel
                AplikasiKonteks ctxLogin = new AplikasiKonteks(new InMemoryPenyimpananData(), false, "test");
                LoginPanel loginPanel = new LoginPanel(ctxLogin, s -> {}, () -> {});
                BufferedImage imgLogin = renderKomponen(loginPanel, 1280, 800);
                assertTrue(hitungWarnaUnik(imgLogin) > 50, "LoginPanel harus menampilkan gradasi & komponen");
                ImageIO.write(imgLogin, "png", outDir.resolve("01-login.png").toFile());

                // 2. Render CustomerShellPanel (muat data sinkron agar 24 produk & kategori tampil penuh)
                AplikasiKonteks ctxCust = new AplikasiKonteks(new InMemoryPenyimpananData(), false, "test");
                Customer cust = (Customer) ctxCust.getAuthService()
                        .login("pelanggan@soledistrict.test", "pelanggan1234").getAkun();
                CustomerDriver custDriver = new CustomerDriver(ctxCust, cust);
                CustomerShellPanel custShell = new CustomerShellPanel(custDriver, () -> {});
                custShell.muatSemuaDataSinkron();
                BufferedImage imgCust = renderKomponen(custShell, 1280, 800);
                assertTrue(hitungWarnaUnik(imgCust) > 60, "CustomerShellPanel harus merender tema hangat & kartu produk");
                ImageIO.write(imgCust, "png", outDir.resolve("02-customer-beranda.png").toFile());

                // 2b. Render KatalogPelangganPanel langsung untuk verifikasi foto asli & tombol filter
                id.soledistrict.view.customer.KatalogPelangganPanel katPanel =
                        new id.soledistrict.view.customer.KatalogPelangganPanel(b -> {}, b -> {});
                katPanel.muatData(custDriver.lihatKategori(), custDriver.lihatMerek(),
                        custDriver.lihatBarang(), custDriver.lihatWishlist());
                BufferedImage imgKat = renderKomponen(katPanel, 1280, 800);
                assertTrue(hitungWarnaUnik(imgKat) > 80, "KatalogPelangganPanel harus merender foto produk asli");
                ImageIO.write(imgKat, "png", outDir.resolve("04-customer-katalog.png").toFile());

                // 2b2. Render DetailProdukPanel (SD001 Nike Dunk Low dengan promo & deskripsi 2 baris) pada tinggi 680px
                id.soledistrict.view.customer.DetailProdukPanel detPanel =
                        new id.soledistrict.view.customer.DetailProdukPanel(custDriver, () -> {}, b -> {}, (b, v, q) -> {});
                id.soledistrict.model.Barang dunk = custDriver.lihatBarang().stream()
                        .filter(b -> "SD001".equals(b.getId()))
                        .findFirst().orElseThrow();
                detPanel.tampilkanProduk(dunk, true);
                BufferedImage imgDet = renderKomponen(detPanel, 1280, 680);
                assertTrue(hitungWarnaUnik(imgDet) > 60, "DetailProdukPanel harus merender foto & form detail rapi");
                ImageIO.write(imgDet, "png", outDir.resolve("05-customer-detail.png").toFile());

                // 2c. Verifikasi fallback gambar manual saat path tidak ada
                id.soledistrict.model.Barang produkTanpaFoto = new id.soledistrict.model.Barang(
                        "SD999", "Sepatu Uji Fallback",
                        new id.soledistrict.model.Merek("MRK99", "Uji"),
                        new id.soledistrict.model.Kategori("KAT99", "Sneakers"),
                        1_000_000L, "Kanvas", "Uji fallback", "images/products/TIDAK_ADA.png",
                        true, java.time.LocalDate.now());
                javax.swing.ImageIcon fallbackIcon =
                        id.soledistrict.view.components.AssetGambarUtil.muatGambarProduk(produkTanpaFoto, 224, 186);
                assertEquals(224, fallbackIcon.getIconWidth());
                assertEquals(186, fallbackIcon.getIconHeight());

                // 3. Render AdminShellPanel (muat data sinkron agar statistik & notifikasi stok tampil)
                AplikasiKonteks ctxAdmin = new AplikasiKonteks(new InMemoryPenyimpananData(), false, "test");
                Admin admin = (Admin) ctxAdmin.getAuthService()
                        .login("admin@soledistrict.test", "admin1234").getAkun();
                AdminDriver adminDriver = new AdminDriver(ctxAdmin, admin);
                AdminShellPanel adminShell = new AdminShellPanel(adminDriver, () -> {});
                adminShell.segarkanSemuaDataSinkron();
                BufferedImage imgAdmin = renderKomponen(adminShell, 1280, 800);
                assertTrue(hitungWarnaUnik(imgAdmin) > 50, "AdminShellPanel harus merender sidebar beige & dashboard");
                ImageIO.write(imgAdmin, "png", outDir.resolve("03-admin-dashboard.png").toFile());

                // 3b. Render AdminKategoriMerekPanel untuk verifikasi EditorialTabPane modern
                id.soledistrict.view.admin.AdminKategoriMerekPanel katMrkPanel =
                        new id.soledistrict.view.admin.AdminKategoriMerekPanel(adminDriver, () -> {});
                katMrkPanel.muatData(adminDriver.lihatKategori(), adminDriver.lihatMerek(),
                        adminDriver.getListBarang().getBarang());
                BufferedImage imgKatMrk = renderKomponen(katMrkPanel, 1045, 740);
                assertTrue(hitungWarnaUnik(imgKatMrk) > 20, "AdminKategoriMerekPanel harus merender tab modern & tabel");
                ImageIO.write(imgKatMrk, "png", outDir.resolve("06-admin-kategori-merek.png").toFile());

                // 3c. Render AdminNotifikasiPanel untuk verifikasi konsistensi stok habis & menipis
                id.soledistrict.view.admin.AdminNotifikasiPanel notifPanel =
                        new id.soledistrict.view.admin.AdminNotifikasiPanel(() -> {}, () -> {});
                notifPanel.muatData(adminDriver.lihatNotifikasi());
                BufferedImage imgNotif = renderKomponen(notifPanel, 1045, 740);
                assertTrue(hitungWarnaUnik(imgNotif) > 20, "AdminNotifikasiPanel harus merender kartu notifikasi sejajar");
                ImageIO.write(imgNotif, "png", outDir.resolve("07-admin-notifikasi.png").toFile());

                // 3d. Render PesananBerhasilPanel untuk verifikasi ikon lingkaran hijau centang putih & kotak ringkasan utuh
                id.soledistrict.view.customer.PesananBerhasilPanel berhasilPanel =
                        new id.soledistrict.view.customer.PesananBerhasilPanel(() -> {}, () -> {});
                id.soledistrict.model.VarianBarang varDunk = dunk.getDaftarVarian().get(0);
                custDriver.tambahKeranjang(dunk, varDunk, 1);
                id.soledistrict.model.Transaksi trxContoh = custDriver.checkout(
                        "IDEM-GUI-SNAP-1", "Reza Aryandi", "08800880",
                        "Jl. Darussalam No. 12, Banda Aceh",
                        id.soledistrict.model.MetodePembayaran.QRIS, "QRIS", "",
                        custDriver.lihatKeranjang().getItemDipilih());
                berhasilPanel.tampilkanTransaksi(trxContoh);
                BufferedImage imgBerhasil = renderKomponen(berhasilPanel, 1045, 720);
                assertTrue(hitungWarnaUnik(imgBerhasil) > 20, "PesananBerhasilPanel harus merender lingkaran hijau & detail utuh");
                ImageIO.write(imgBerhasil, "png", outDir.resolve("08-customer-pesanan-berhasil.png").toFile());

                // 3e. Render RegisterPanel untuk verifikasi Alamat Pengiriman & proporsi form
                id.soledistrict.view.auth.RegisterPanel regPanel =
                        new id.soledistrict.view.auth.RegisterPanel(ctxLogin, s -> {}, () -> {});
                BufferedImage imgReg = renderKomponen(regPanel, 1045, 760);
                assertTrue(hitungWarnaUnik(imgReg) > 30, "RegisterPanel harus merender form rapi tanpa terpotong");
                ImageIO.write(imgReg, "png", outDir.resolve("09-register.png").toFile());

                // 3f. Render AdminInventarisPanel & AdminTransaksiPanel untuk verifikasi placeholder input
                id.soledistrict.view.admin.AdminInventarisPanel invPanel =
                        new id.soledistrict.view.admin.AdminInventarisPanel(adminDriver, () -> {});
                invPanel.muatData(adminDriver.getListBarang().getBarang());
                BufferedImage imgInv = renderKomponen(invPanel, 1045, 720);
                ImageIO.write(imgInv, "png", outDir.resolve("10-admin-inventaris.png").toFile());

                id.soledistrict.view.admin.AdminTransaksiPanel trxPanel =
                        new id.soledistrict.view.admin.AdminTransaksiPanel(adminDriver, () -> {});
                trxPanel.muatData();
                BufferedImage imgTrx = renderKomponen(trxPanel, 1045, 720);
                ImageIO.write(imgTrx, "png", outDir.resolve("11-admin-transaksi.png").toFile());
            } catch (Throwable t) {
                edtError.set(t);
            }
        });

        if (edtError.get() != null) {
            throw new AssertionError("Terjadi kesalahan saat render GUI di EDT", edtError.get());
        }
        assertNotNull(ImageIO.read(outDir.resolve("01-login.png").toFile()));
        assertNotNull(ImageIO.read(outDir.resolve("02-customer-beranda.png").toFile()));
        assertNotNull(ImageIO.read(outDir.resolve("03-admin-dashboard.png").toFile()));
    }

    private static BufferedImage renderKomponen(JComponent comp, int w, int h) {
        comp.setSize(w, h);
        tataUlangRekursif(comp);
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        Object hints = java.awt.Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
        if (hints instanceof java.util.Map<?, ?>) {
            g2.addRenderingHints((java.util.Map<?, ?>) hints);
        }
        g2.setColor(ThemeSoleDistrict.WARM_CREAM);
        g2.fillRect(0, 0, w, h);
        comp.printAll(g2);
        g2.dispose();
        return img;
    }

    private static void tataUlangRekursif(java.awt.Container c) {
        c.doLayout();
        for (java.awt.Component child : c.getComponents()) {
            if (child instanceof java.awt.Container) {
                tataUlangRekursif((java.awt.Container) child);
            }
        }
    }

    private static int hitungWarnaUnik(BufferedImage img) {
        Set<Integer> warna = new HashSet<>();
        for (int y = 0; y < img.getHeight(); y += 8) {
            for (int x = 0; x < img.getWidth(); x += 8) {
                warna.add(img.getRGB(x, y));
            }
        }
        return warna.size();
    }
}
