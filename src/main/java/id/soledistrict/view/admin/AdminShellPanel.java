package id.soledistrict.view.admin;

import id.soledistrict.driver.AdminDriver;
import id.soledistrict.model.Barang;
import id.soledistrict.model.Kategori;
import id.soledistrict.model.LaporanPenjualan;
import id.soledistrict.model.Merek;
import id.soledistrict.model.Notifikasi;
import id.soledistrict.model.Promo;
import id.soledistrict.model.Transaksi;
import id.soledistrict.model.Voucher;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.GradientPanel;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;

/**
 * Kerangka utama panel admin dengan sidebar beige tetap (Soft Sand), header notifikasi,
 * dan navigasi CardLayout menuju 8 modul operasional admin.
 */
public class AdminShellPanel extends GradientPanel {

    private static final String PAGE_DASHBOARD = "DASHBOARD";
    private static final String PAGE_PRODUK = "PRODUK";
    private static final String PAGE_KAT_MRK = "KAT_MRK";
    private static final String PAGE_INVENTARIS = "INVENTARIS";
    private static final String PAGE_TRANSAKSI = "TRANSAKSI";
    private static final String PAGE_PROMO = "PROMO";
    private static final String PAGE_LAPORAN = "LAPORAN";
    private static final String PAGE_NOTIF = "NOTIF";

    private final AdminDriver driver;
    private final Runnable onLogout;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel konten = new JPanel(cardLayout);
    private final Map<String, EditorialButton> tombolMenu = new LinkedHashMap<>();

    private final JLabel lblJudulHalaman = new JLabel("Dashboard Statistik");
    private final EditorialButton btnNotifHeader = new EditorialButton("Notifikasi (0)", EditorialButton.Gaya.OUTLINE);

    private final AdminDashboardPanel dashboardPanel;
    private final AdminProdukPanel produkPanel;
    private final AdminKategoriMerekPanel katMrkPanel;
    private final AdminInventarisPanel inventarisPanel;
    private final AdminTransaksiPanel transaksiPanel;
    private final AdminPromoVoucherPanel promoVoucherPanel;
    private final AdminLaporanPanel laporanPanel;
    private final AdminNotifikasiPanel notifikasiPanel;

    public AdminShellPanel(AdminDriver driver, Runnable onLogout) {
        super(Varian.ADMIN_LATAR, new BorderLayout());
        this.driver = driver;
        this.onLogout = onLogout;

        dashboardPanel = new AdminDashboardPanel(
                () -> bukaHalaman(PAGE_TRANSAKSI, "Transaksi & Verifikasi"),
                () -> bukaHalaman(PAGE_INVENTARIS, "Inventaris & Stok Varian"));
        produkPanel = new AdminProdukPanel(driver, this::segarkanSemuaDataAsync);
        katMrkPanel = new AdminKategoriMerekPanel(driver, this::segarkanSemuaDataAsync);
        inventarisPanel = new AdminInventarisPanel(driver, this::segarkanSemuaDataAsync);
        transaksiPanel = new AdminTransaksiPanel(driver, this::segarkanSemuaDataAsync);
        promoVoucherPanel = new AdminPromoVoucherPanel(driver, this::segarkanSemuaDataAsync);
        laporanPanel = new AdminLaporanPanel(driver);
        notifikasiPanel = new AdminNotifikasiPanel(
                () -> bukaHalaman(PAGE_INVENTARIS, "Inventaris & Stok Varian"),
                () -> bukaHalaman(PAGE_TRANSAKSI, "Transaksi & Verifikasi"));

        konten.setOpaque(false);
        konten.add(ThemeSoleDistrict.bungkusScrollHalus(dashboardPanel), PAGE_DASHBOARD);
        konten.add(produkPanel, PAGE_PRODUK);
        konten.add(katMrkPanel, PAGE_KAT_MRK);
        konten.add(inventarisPanel, PAGE_INVENTARIS);
        konten.add(transaksiPanel, PAGE_TRANSAKSI);
        konten.add(promoVoucherPanel, PAGE_PROMO);
        konten.add(ThemeSoleDistrict.bungkusScrollHalus(laporanPanel), PAGE_LAPORAN);
        konten.add(notifikasiPanel, PAGE_NOTIF);

        add(buatSidebarBeige(), BorderLayout.WEST);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.add(buatHeaderAdmin(), BorderLayout.NORTH);
        kanan.add(konten, BorderLayout.CENTER);
        add(kanan, BorderLayout.CENTER);

        bukaHalaman(PAGE_DASHBOARD, "Dashboard Statistik");
        segarkanSemuaDataAsync();
    }

    private JPanel buatSidebarBeige() {
        GradientPanel sidebar = new GradientPanel(Varian.SIDEBAR_ADMIN, new BorderLayout(0, 14));
        sidebar.setPreferredSize(new Dimension(235, 700));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, ThemeSoleDistrict.BORDER_HALUS),
                BorderFactory.createEmptyBorder(22, 16, 20, 16)));

        JPanel brandBox = new JPanel();
        brandBox.setOpaque(false);
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel("SOLEDISTRICT.");
        logo.setFont(ThemeSoleDistrict.fontBrand(25));
        logo.setForeground(ThemeSoleDistrict.SOFT_BLACK);
        JLabel roleLbl = new JLabel("PANEL ADMINISTRATOR");
        roleLbl.setFont(ThemeSoleDistrict.fontBodyBold(10));
        roleLbl.setForeground(ThemeSoleDistrict.BURNT_ORANGE);
        brandBox.add(logo);
        brandBox.add(Box.createVerticalStrut(2));
        brandBox.add(roleLbl);

        JPanel menuList = new JPanel();
        menuList.setOpaque(false);
        menuList.setLayout(new BoxLayout(menuList, BoxLayout.Y_AXIS));

        tambahTombolMenu(menuList, PAGE_DASHBOARD, "Dashboard", "Dashboard Statistik");
        tambahTombolMenu(menuList, PAGE_PRODUK, "Produk", "Manajemen Produk");
        tambahTombolMenu(menuList, PAGE_KAT_MRK, "Kategori & Merek", "Kategori & Merek");
        tambahTombolMenu(menuList, PAGE_INVENTARIS, "Inventaris", "Inventaris & Stok Varian");
        tambahTombolMenu(menuList, PAGE_TRANSAKSI, "Transaksi", "Transaksi & Verifikasi");
        tambahTombolMenu(menuList, PAGE_PROMO, "Promo & Voucher", "Promo & Voucher");
        tambahTombolMenu(menuList, PAGE_LAPORAN, "Laporan", "Laporan Penjualan");
        tambahTombolMenu(menuList, PAGE_NOTIF, "Notifikasi", "Notifikasi Stok & Antrean");

        EditorialButton btnKeluar = new EditorialButton("Keluar", EditorialButton.Gaya.OUTLINE);
        btnKeluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnKeluar.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Keluar dari sesi Admin?",
                    "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                driver.logout();
                onLogout.run();
            }
        });

        sidebar.add(brandBox, BorderLayout.NORTH);
        sidebar.add(menuList, BorderLayout.CENTER);
        sidebar.add(btnKeluar, BorderLayout.SOUTH);
        return sidebar;
    }

    private void tambahTombolMenu(JPanel container, String key, String label, String judulHalaman) {
        EditorialButton btn = new EditorialButton(label, EditorialButton.Gaya.GHOST);
        btn.setHorizontalAlignment(EditorialButton.LEFT);
        btn.setMargin(new Insets(10, 14, 10, 14));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.addActionListener(e -> bukaHalaman(key, judulHalaman));
        tombolMenu.put(key, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(4));
    }

    private JPanel buatHeaderAdmin() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ThemeSoleDistrict.PURE_WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeSoleDistrict.BORDER_HALUS),
                BorderFactory.createEmptyBorder(14, 26, 14, 26)));

        lblJudulHalaman.setFont(ThemeSoleDistrict.fontHeading(20));
        lblJudulHalaman.setForeground(ThemeSoleDistrict.SOFT_BLACK);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kanan.setOpaque(false);

        EditorialButton btnSegarkan = new EditorialButton("Segarkan Data", EditorialButton.Gaya.OUTLINE);
        btnSegarkan.addActionListener(e -> segarkanSemuaDataAsync());

        btnNotifHeader.addActionListener(e -> bukaHalaman(PAGE_NOTIF, "Notifikasi Stok & Antrean"));

        JLabel identitas = new JLabel(driver.getAkun().getNama() + " (" + driver.getAkun().getUsername() + ")");
        identitas.setFont(ThemeSoleDistrict.fontBodyBold(12));
        identitas.setForeground(ThemeSoleDistrict.MUTED_BROWN);

        kanan.add(btnSegarkan);
        kanan.add(btnNotifHeader);
        kanan.add(identitas);

        header.add(lblJudulHalaman, BorderLayout.WEST);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    private void bukaHalaman(String page, String judul) {
        lblJudulHalaman.setText(judul);
        for (Map.Entry<String, EditorialButton> e : tombolMenu.entrySet()) {
            e.getValue().setAktifNavigasi(e.getKey().equals(page));
        }
        cardLayout.show(konten, page);
    }

    public void segarkanSemuaDataSinkron() throws Exception {
        driver.segarkanSemuaData();
        List<Barang> barangList = driver.getListBarang().getBarang();
        List<Transaksi> transaksiList = driver.getListTransaksi();
        List<Kategori> kategoriList = driver.lihatKategori();
        List<Merek> merekList = driver.lihatMerek();
        List<Promo> promoList = driver.lihatPromo();
        List<Voucher> voucherList = driver.lihatVoucher();
        List<Notifikasi> notifs = driver.lihatNotifikasi();
        LaporanPenjualan lap7 = driver.lihatLaporan(LocalDate.now().minusDays(6), LocalDate.now());

        btnNotifHeader.setText("Notifikasi (" + notifs.size() + ")");
        dashboardPanel.muatData(barangList, transaksiList, lap7, notifs);
        produkPanel.muatData(barangList, kategoriList, merekList);
        katMrkPanel.muatData(kategoriList, merekList, barangList);
        inventarisPanel.muatData(barangList);
        transaksiPanel.muatData();
        promoVoucherPanel.muatData(barangList, promoList, voucherList);
        laporanPanel.hitungLaporan();
        notifikasiPanel.muatData(notifs);
    }

    public void segarkanSemuaDataAsync() {
        new SwingWorker<Void, Void>() {
            private List<Barang> barangList;
            private List<Kategori> kategoriList;
            private List<Merek> merekList;
            private List<Promo> promoList;
            private List<Voucher> voucherList;
            private List<Transaksi> transaksiList;
            private Exception error;

            @Override
            protected Void doInBackground() {
                try {
                    driver.segarkanSemuaData();
                    barangList = driver.getListBarang().getBarang();
                    transaksiList = driver.getListTransaksi();
                    kategoriList = driver.lihatKategori();
                    merekList = driver.lihatMerek();
                    promoList = driver.lihatPromo();
                    voucherList = driver.lihatVoucher();
                } catch (Exception ex) {
                    this.error = ex;
                }
                return null;
            }

            @Override
            protected void done() {
                if (error != null) {
                    JOptionPane.showMessageDialog(AdminShellPanel.this,
                            "Gagal menyegarkan data admin: " + error.getMessage(),
                            "Kesalahan Data", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                List<Notifikasi> notifs = driver.lihatNotifikasi();
                LaporanPenjualan lap7 = driver.lihatLaporan(LocalDate.now().minusDays(6), LocalDate.now());

                btnNotifHeader.setText("Notifikasi (" + notifs.size() + ")");
                dashboardPanel.muatData(barangList, transaksiList, lap7, notifs);
                produkPanel.muatData(barangList, kategoriList, merekList);
                katMrkPanel.muatData(kategoriList, merekList, barangList);
                inventarisPanel.muatData(barangList);
                transaksiPanel.muatData();
                promoVoucherPanel.muatData(barangList, promoList, voucherList);
                laporanPanel.hitungLaporan();
                notifikasiPanel.muatData(notifs);
            }
        }.execute();
    }
}
