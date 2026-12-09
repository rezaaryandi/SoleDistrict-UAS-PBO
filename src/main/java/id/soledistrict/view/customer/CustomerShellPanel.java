package id.soledistrict.view.customer;

import id.soledistrict.driver.CustomerDriver;
import id.soledistrict.model.Barang;
import id.soledistrict.model.Kategori;
import id.soledistrict.model.Keranjang;
import id.soledistrict.model.Merek;
import id.soledistrict.model.Transaksi;
import id.soledistrict.model.UrutanKatalog;
import id.soledistrict.model.VarianBarang;
import id.soledistrict.model.Voucher;
import id.soledistrict.model.Wishlist;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.GradientPanel;
import id.soledistrict.view.components.SearchField;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/**
 * Kerangka utama antarmuka pelanggan dengan top navbar editorial tetap yang menyatu
 * dan navigasi CardLayout menuju seluruh halaman belanja pelanggan.
 */
public class CustomerShellPanel extends GradientPanel {

    private static final String PAGE_BERANDA = "BERANDA";
    private static final String PAGE_KATALOG = "KATALOG";
    private static final String PAGE_DETAIL = "DETAIL";
    private static final String PAGE_PROMO = "PROMO";
    private static final String PAGE_WISHLIST = "WISHLIST";
    private static final String PAGE_KERANJANG = "KERANJANG";
    private static final String PAGE_CHECKOUT = "CHECKOUT";
    private static final String PAGE_BERHASIL = "BERHASIL";
    private static final String PAGE_PESANAN = "PESANAN";
    private static final String PAGE_PROFIL = "PROFIL";

    private final CustomerDriver driver;
    private final Runnable onLogout;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel konten = new JPanel(cardLayout);

    private final EditorialButton navBeranda = new EditorialButton("Beranda", EditorialButton.Gaya.GHOST);
    private final EditorialButton navKatalog = new EditorialButton("Katalog", EditorialButton.Gaya.GHOST);
    private final EditorialButton navPromo = new EditorialButton("Promo", EditorialButton.Gaya.GHOST);
    private final EditorialButton navWishlist = new EditorialButton("Wishlist", EditorialButton.Gaya.GHOST);
    private final EditorialButton navKeranjang = new EditorialButton("Keranjang (0)", EditorialButton.Gaya.OUTLINE);
    private final EditorialButton navPesanan = new EditorialButton("Pesanan", EditorialButton.Gaya.GHOST);
    private final EditorialButton navProfil = new EditorialButton("Profil", EditorialButton.Gaya.GHOST);
    private final SearchField tfCariNavbar = new SearchField("Cari sepatu...", 15);

    private final BerandaPelangganPanel berandaPanel;
    private final KatalogPelangganPanel katalogPanel;
    private final DetailProdukPanel detailPanel;
    private final WishlistPanel wishlistPanel;
    private final PromoPelangganPanel promoPanel;
    private final KeranjangPanel keranjangPanel;
    private final CheckoutPanel checkoutPanel;
    private final PesananBerhasilPanel berhasilPanel;
    private final PesananDanRiwayatPanel pesananPanel;
    private final ProfilPelangganPanel profilPanel;

    private List<Barang> cacheBarang = List.of();
    private List<Kategori> cacheKategori = List.of();
    private List<Merek> cacheMerek = List.of();
    private List<Voucher> cacheVoucher = List.of();
    private Wishlist cacheWishlist;
    private Keranjang cacheKeranjang;
    private Barang barangSedangDibuka;

    public CustomerShellPanel(CustomerDriver driver, Runnable onLogout) {
        super(Varian.HALAMAN_PELANGGAN, new BorderLayout());
        this.driver = driver;
        this.onLogout = onLogout;

        berandaPanel = new BerandaPelangganPanel(
                () -> bukaKatalog(null, null, false, UrutanKatalog.TERBARU),
                this::bukaPromo,
                katId -> bukaKatalog(null, katId, false, UrutanKatalog.TERBARU),
                this::bukaDetailProduk,
                this::toggleWishlist);

        katalogPanel = new KatalogPelangganPanel(this::bukaDetailProduk, this::toggleWishlist);
        detailPanel = new DetailProdukPanel(
                driver,
                () -> tampilkanHalaman(PAGE_KATALOG),
                this::toggleWishlist,
                this::tambahKeKeranjang);
        wishlistPanel = new WishlistPanel(
                this::bukaDetailProduk,
                this::toggleWishlist,
                () -> bukaKatalog(null, null, false, UrutanKatalog.TERBARU));
        promoPanel = new PromoPelangganPanel(this::bukaDetailProduk, this::toggleWishlist);
        keranjangPanel = new KeranjangPanel(
                this::ubahJumlahKeranjang,
                this::ubahPilihanKeranjang,
                this::hapusItemKeranjang,
                this::bukaCheckout,
                () -> bukaKatalog(null, null, false, UrutanKatalog.TERBARU));
        checkoutPanel = new CheckoutPanel(
                driver,
                () -> tampilkanHalaman(PAGE_KERANJANG),
                this::ketikaCheckoutSukses);
        berhasilPanel = new PesananBerhasilPanel(
                () -> bukaPesanan(false),
                () -> bukaKatalog(null, null, false, UrutanKatalog.TERBARU));
        pesananPanel = new PesananDanRiwayatPanel(driver);
        profilPanel = new ProfilPelangganPanel(driver, this::perbaruiLabelProfilNavbar);

        konten.setOpaque(false);
        JScrollPane scrollBeranda = ThemeSoleDistrict.bungkusScrollHalus(berandaPanel);
        JScrollPane scrollPromo = ThemeSoleDistrict.bungkusScrollHalus(promoPanel);

        konten.add(scrollBeranda, PAGE_BERANDA);
        konten.add(katalogPanel, PAGE_KATALOG);
        konten.add(detailPanel, PAGE_DETAIL);
        konten.add(scrollPromo, PAGE_PROMO);
        konten.add(wishlistPanel, PAGE_WISHLIST);
        konten.add(keranjangPanel, PAGE_KERANJANG);
        konten.add(checkoutPanel, PAGE_CHECKOUT);
        konten.add(berhasilPanel, PAGE_BERHASIL);
        konten.add(pesananPanel, PAGE_PESANAN);
        konten.add(profilPanel, PAGE_PROFIL);

        add(buatTopNavbar(), BorderLayout.NORTH);
        add(konten, BorderLayout.CENTER);

        perbaruiLabelProfilNavbar();
        muatSemuaDataAwal();
    }

    private JPanel buatTopNavbar() {
        JPanel nav = new JPanel(new BorderLayout(10, 0));
        nav.setBackground(ThemeSoleDistrict.IVORY_MIST);
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeSoleDistrict.BORDER_HALUS),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));

        Insets padNav = new Insets(6, 9, 6, 9);
        for (EditorialButton b : new EditorialButton[] {
            navBeranda, navKatalog, navPromo, navWishlist, navPesanan, navProfil
        }) {
            b.setMargin(padNav);
        }
        navKeranjang.setMargin(new Insets(6, 12, 6, 12));

        // Kiri: Logo + menu utama
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        kiri.setOpaque(false);

        EditorialButton btnLogo = new EditorialButton("SOLEDISTRICT.", EditorialButton.Gaya.GHOST);
        btnLogo.setFont(ThemeSoleDistrict.fontBrand(22));
        btnLogo.setMargin(new Insets(2, 2, 2, 8));
        btnLogo.addActionListener(e -> tampilkanHalaman(PAGE_BERANDA));

        navBeranda.addActionListener(e -> tampilkanHalaman(PAGE_BERANDA));
        navKatalog.addActionListener(e -> bukaKatalog(null, null, false, UrutanKatalog.TERBARU));
        navPromo.addActionListener(e -> bukaPromo());

        kiri.add(btnLogo);
        kiri.add(navBeranda);
        kiri.add(navKatalog);
        kiri.add(navPromo);

        // Tengah: Kolom pencarian berikon kaca pembesar
        JPanel tengah = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        tengah.setOpaque(false);
        tfCariNavbar.setPreferredSize(new Dimension(210, 34));
        tfCariNavbar.setToolTipText("Ketik nama sepatu atau merek lalu tekan Enter atau klik ikon kaca pembesar");
        tfCariNavbar.addActionListener(e -> bukaKatalog(tfCariNavbar.getText(), null, false, UrutanKatalog.TERBARU));
        tengah.add(tfCariNavbar);

        // Kanan: Wishlist + Keranjang + Pesanan + Profil + Keluar
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        kanan.setOpaque(false);

        navWishlist.addActionListener(e -> {
            wishlistPanel.muatData(cacheBarang, cacheWishlist);
            tampilkanHalaman(PAGE_WISHLIST);
        });
        navKeranjang.addActionListener(e -> {
            muatKeranjangAsync();
            tampilkanHalaman(PAGE_KERANJANG);
        });
        navPesanan.addActionListener(e -> bukaPesanan(false));
        navProfil.addActionListener(e -> {
            profilPanel.muatData(driver.getAkun());
            tampilkanHalaman(PAGE_PROFIL);
        });

        EditorialButton btnKeluar = new EditorialButton("Keluar", EditorialButton.Gaya.GHOST);
        btnKeluar.setMargin(padNav);
        btnKeluar.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Keluar dari akun pelanggan?",
                    "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                driver.logout();
                onLogout.run();
            }
        });

        kanan.add(navWishlist);
        kanan.add(navKeranjang);
        kanan.add(navPesanan);
        kanan.add(navProfil);
        kanan.add(btnKeluar);

        nav.add(kiri, BorderLayout.WEST);
        nav.add(tengah, BorderLayout.CENTER);
        nav.add(kanan, BorderLayout.EAST);
        return nav;
    }

    private void perbaruiLabelProfilNavbar() {
        String namaDepan = driver.getAkun().getNama().split("\\s+")[0];
        navProfil.setText(namaDepan);
    }

    public void muatSemuaDataSinkron() throws Exception {
        cacheKategori = driver.lihatKategori();
        cacheMerek = driver.lihatMerek();
        cacheBarang = driver.lihatBarang();
        cacheVoucher = driver.lihatVoucherAktif();
        cacheWishlist = driver.lihatWishlist();
        cacheKeranjang = driver.lihatKeranjang();
        segarkanTampilanSemuaPanel();
        tampilkanHalaman(PAGE_BERANDA);
    }

    public void muatSemuaDataAwal() {
        new SwingWorker<Void, Void>() {
            private Exception error;

            @Override
            protected Void doInBackground() {
                try {
                    cacheKategori = driver.lihatKategori();
                    cacheMerek = driver.lihatMerek();
                    cacheBarang = driver.lihatBarang();
                    cacheVoucher = driver.lihatVoucherAktif();
                    cacheWishlist = driver.lihatWishlist();
                    cacheKeranjang = driver.lihatKeranjang();
                } catch (Exception ex) {
                    this.error = ex;
                }
                return null;
            }

            @Override
            protected void done() {
                if (error != null) {
                    JOptionPane.showMessageDialog(CustomerShellPanel.this,
                            "Gagal memuat data katalog: " + error.getMessage(),
                            "Koneksi Data", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                segarkanTampilanSemuaPanel();
                tampilkanHalaman(PAGE_BERANDA);
            }
        }.execute();
    }

    private void segarkanTampilanSemuaPanel() {
        berandaPanel.muatData(cacheKategori, cacheBarang, cacheWishlist);
        katalogPanel.muatData(cacheKategori, cacheMerek, cacheBarang, cacheWishlist);
        wishlistPanel.muatData(cacheBarang, cacheWishlist);
        promoPanel.muatData(cacheVoucher, cacheBarang, cacheWishlist);
        keranjangPanel.muatData(cacheKeranjang);
        perbaruiBadgeNavbar();
        if (barangSedangDibuka != null) {
            cacheBarang.stream()
                    .filter(b -> b.getId().equals(barangSedangDibuka.getId()))
                    .findFirst()
                    .ifPresent(b -> {
                        barangSedangDibuka = b;
                        detailPanel.tampilkanProduk(b, cacheWishlist != null && cacheWishlist.mengandung(b.getId()));
                    });
        }
    }

    private void perbaruiBadgeNavbar() {
        int wishCount = cacheWishlist == null ? 0 : cacheWishlist.ukuran();
        int cartCount = cacheKeranjang == null ? 0 : cacheKeranjang.getTotalJumlahItem();
        navWishlist.setText("Wishlist (" + wishCount + ")");
        navKeranjang.setText("Keranjang (" + cartCount + ")");
    }

    private void tampilkanHalaman(String page) {
        navBeranda.setAktifNavigasi(PAGE_BERANDA.equals(page));
        navKatalog.setAktifNavigasi(PAGE_KATALOG.equals(page) || PAGE_DETAIL.equals(page));
        navPromo.setAktifNavigasi(PAGE_PROMO.equals(page));
        navWishlist.setAktifNavigasi(PAGE_WISHLIST.equals(page));
        navPesanan.setAktifNavigasi(PAGE_PESANAN.equals(page));
        navProfil.setAktifNavigasi(PAGE_PROFIL.equals(page));
        cardLayout.show(konten, page);
    }

    private void bukaKatalog(String kataKunci, String kategoriId, boolean hanyaPromo, UrutanKatalog urutan) {
        katalogPanel.muatData(cacheKategori, cacheMerek, cacheBarang, cacheWishlist);
        katalogPanel.terapkanFilterDariLuar(kataKunci, kategoriId, hanyaPromo, urutan);
        tampilkanHalaman(PAGE_KATALOG);
    }

    private void bukaPromo() {
        promoPanel.muatData(cacheVoucher, cacheBarang, cacheWishlist);
        tampilkanHalaman(PAGE_PROMO);
    }

    private void bukaDetailProduk(Barang barang) {
        this.barangSedangDibuka = barang;
        detailPanel.tampilkanProduk(barang, cacheWishlist != null && cacheWishlist.mengandung(barang.getId()));
        tampilkanHalaman(PAGE_DETAIL);
    }

    private void toggleWishlist(Barang barang) {
        try {
            boolean ditambah = driver.toggleWishlist(barang.getId());
            cacheWishlist = driver.getAkun().getWishlist();
            segarkanTampilanSemuaPanel();
            if (barangSedangDibuka != null && barangSedangDibuka.getId().equals(barang.getId())) {
                detailPanel.perbaruiStatusWishlist(ditambah);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Wishlist", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void tambahKeKeranjang(Barang barang, VarianBarang varian, int jumlah) {
        try {
            cacheKeranjang = driver.tambahKeranjang(barang, varian, jumlah);
            perbaruiBadgeNavbar();
            keranjangPanel.muatData(cacheKeranjang);
            int pilih = JOptionPane.showOptionDialog(this,
                    barang.getNama() + " (" + varian.getLabelVarian() + ") × " + jumlah + " ditambahkan ke keranjang.",
                    "Berhasil Ditambahkan",
                    JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
                    new String[] {"Lihat Keranjang", "Lanjut Belanja"}, "Lihat Keranjang");
            if (pilih == 0) {
                tampilkanHalaman(PAGE_KERANJANG);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Keranjang", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void muatKeranjangAsync() {
        try {
            cacheKeranjang = driver.lihatKeranjang();
            keranjangPanel.muatData(cacheKeranjang);
            perbaruiBadgeNavbar();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Keranjang", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubahJumlahKeranjang(String varianId, int jumlahBaru) {
        try {
            cacheKeranjang = driver.ubahJumlahKeranjang(varianId, jumlahBaru);
            keranjangPanel.muatData(cacheKeranjang);
            perbaruiBadgeNavbar();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Stok Keranjang", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ubahPilihanKeranjang(String varianId, boolean dipilih) {
        try {
            cacheKeranjang = driver.ubahPilihanKeranjang(varianId, dipilih);
            keranjangPanel.muatData(cacheKeranjang);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Keranjang", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusItemKeranjang(String varianId) {
        try {
            cacheKeranjang = driver.hapusItemKeranjang(varianId);
            keranjangPanel.muatData(cacheKeranjang);
            perbaruiBadgeNavbar();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Keranjang", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void bukaCheckout() {
        if (cacheKeranjang == null || cacheKeranjang.getItemDipilih().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih minimal satu item untuk checkout.",
                    "Checkout", JOptionPane.WARNING_MESSAGE);
            return;
        }
        checkoutPanel.siapkanCheckout(driver.getAkun(), cacheKeranjang);
        tampilkanHalaman(PAGE_CHECKOUT);
    }

    private void ketikaCheckoutSukses(Transaksi trx) {
        try {
            cacheBarang = driver.lihatBarang();
            cacheKeranjang = driver.lihatKeranjang();
            segarkanTampilanSemuaPanel();
        } catch (Exception ignored) {
            // Data terbaru tetap bisa dimuat ulang saat membuka katalog
        }
        berhasilPanel.tampilkanTransaksi(trx);
        tampilkanHalaman(PAGE_BERHASIL);
    }

    private void bukaPesanan(boolean fokusRiwayat) {
        try {
            List<Transaksi> daftar = driver.lihatPesananSaya();
            driver.lihatRiwayat();
            pesananPanel.muatData(daftar);
            if (fokusRiwayat) {
                pesananPanel.pilihTabRiwayat();
            }
            tampilkanHalaman(PAGE_PESANAN);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Pesanan", JOptionPane.ERROR_MESSAGE);
        }
    }
}
