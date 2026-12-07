package id.soledistrict.view.customer;

import id.soledistrict.model.Barang;
import id.soledistrict.model.Kategori;
import id.soledistrict.model.Wishlist;
import id.soledistrict.view.components.AssetGambarUtil;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.EditorialIcons;
import id.soledistrict.view.components.EditorialParagraph;
import id.soledistrict.view.components.GradientPanel;
import id.soledistrict.view.components.ProductCard;
import id.soledistrict.view.components.WrapLayout;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Halaman beranda pelanggan dengan hero editorial bergradasi hangat menyatu dengan visual sepatu,
 * pill kategori cepat, koleksi terbaru, dan produk promo pilihan.
 */
public class BerandaPelangganPanel extends JPanel {

    private final Runnable onBukaKatalog;
    private final Runnable onBukaPromo;
    private final Consumer<String> onPilihKategori;
    private final Consumer<Barang> onBukaDetail;
    private final Consumer<Barang> onToggleWishlist;

    private final JPanel panelKategoriPill = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 8));
    private final JPanel gridTerbaru = new JPanel(new WrapLayout(FlowLayout.LEFT, 18, 18));
    private final JPanel gridPromo = new JPanel(new WrapLayout(FlowLayout.LEFT, 18, 18));

    public BerandaPelangganPanel(Runnable onBukaKatalog, Runnable onBukaPromo,
                                 Consumer<String> onPilihKategori,
                                 Consumer<Barang> onBukaDetail,
                                 Consumer<Barang> onToggleWishlist) {
        this.onBukaKatalog = onBukaKatalog;
        this.onBukaPromo = onBukaPromo;
        this.onPilihKategori = onPilihKategori;
        this.onBukaDetail = onBukaDetail;
        this.onToggleWishlist = onToggleWishlist;

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        add(buatHeroSection());
        add(Box.createVerticalStrut(24));

        // Bagian Kategori
        add(buatSectionHeader("Jelajahi Berdasarkan Kategori", "Temukan siluet yang paling cocok dengan gaya harian Anda."));
        panelKategoriPill.setOpaque(false);
        panelKategoriPill.setBorder(BorderFactory.createEmptyBorder(8, 36, 10, 36));
        panelKategoriPill.setAlignmentX(LEFT_ALIGNMENT);
        add(panelKategoriPill);
        add(Box.createVerticalStrut(18));

        // Koleksi Terbaru
        add(buatSectionHeader("Koleksi Terbaru", "Rilisan kurasi terbaru dari merek pilihan dunia."));
        gridTerbaru.setOpaque(false);
        gridTerbaru.setBorder(BorderFactory.createEmptyBorder(6, 28, 16, 28));
        gridTerbaru.setAlignmentX(LEFT_ALIGNMENT);
        add(gridTerbaru);
        add(Box.createVerticalStrut(18));

        // Promo Pilihan
        add(buatSectionHeader("Penawaran Editorial & Promo", "Potongan harga khusus untuk koleksi terpilih."));
        gridPromo.setOpaque(false);
        gridPromo.setBorder(BorderFactory.createEmptyBorder(6, 28, 32, 28));
        gridPromo.setAlignmentX(LEFT_ALIGNMENT);
        add(gridPromo);
    }

    private JPanel buatHeroSection() {
        GradientPanel hero = new GradientPanel(GradientPanel.Varian.EDITORIAL_HERO, new GridLayout(1, 2, 16, 0));
        hero.setPreferredSize(new Dimension(1180, 360));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 380));
        hero.setBorder(BorderFactory.createEmptyBorder(26, 44, 26, 44));
        hero.setAlignmentX(LEFT_ALIGNMENT);

        JPanel teks = new JPanel(new GridBagLayout());
        teks.setOpaque(false);
        teks.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));

        JLabel eyebrow = new JLabel("CURATED FOOTWEAR ARCHIVE • EDISI 2026");
        eyebrow.setFont(ThemeSoleDistrict.fontSemiBold(11));
        eyebrow.setForeground(ThemeSoleDistrict.MUTED_BROWN);

        JLabel h1 = new JLabel("Setiap Langkah,");
        h1.setFont(ThemeSoleDistrict.fontHeading(38));
        h1.setForeground(ThemeSoleDistrict.SOFT_BLACK);

        JLabel h2 = new JLabel("Sebuah Karakter.");
        h2.setFont(ThemeSoleDistrict.fontEditorialBold(40));
        h2.setForeground(ThemeSoleDistrict.BURNT_ORANGE);

        EditorialParagraph sub = ThemeSoleDistrict.buatParagraf(
                "Dari sneaker retro harian, performa lari jarak jauh, hingga jelajah outdoor. "
                        + "Stok transparan per ukuran EU dan invoice resmi otomatis.",
                14,
                ThemeSoleDistrict.MUTED_BROWN);

        JPanel ctaBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        ctaBar.setOpaque(false);

        EditorialButton btnKoleksi = new EditorialButton("Jelajahi Koleksi", EditorialButton.Gaya.PILL_DARK);
        btnKoleksi.setIcon(EditorialIcons.arrowRight(14, ThemeSoleDistrict.PURE_WHITE));
        btnKoleksi.setHorizontalTextPosition(SwingConstants.LEFT);
        btnKoleksi.setIconTextGap(8);
        btnKoleksi.addActionListener(e -> onBukaKatalog.run());

        EditorialButton btnPromo = new EditorialButton("Lihat Promo & Voucher", EditorialButton.Gaya.PILL_OUTLINE);
        btnPromo.addActionListener(e -> onBukaPromo.run());

        ctaBar.add(btnKoleksi);
        ctaBar.add(Box.createHorizontalStrut(12));
        ctaBar.add(btnPromo);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        g.gridy = 0; g.weighty = 1.0; g.insets = new Insets(0, 0, 0, 0); teks.add(Box.createVerticalGlue(), g);
        g.weighty = 0.0;
        g.gridy = 1; g.insets = new Insets(0, 0, 8, 0); teks.add(eyebrow, g);
        g.gridy = 2; g.insets = new Insets(0, 0, 0, 0); teks.add(h1, g);
        g.gridy = 3; g.insets = new Insets(0, 0, 12, 0); teks.add(h2, g);
        g.gridy = 4; g.insets = new Insets(0, 0, 22, 0); teks.add(sub, g);
        g.gridy = 5; g.insets = new Insets(0, 0, 0, 0); teks.add(ctaBar, g);
        g.gridy = 6; g.weighty = 1.0; g.insets = new Insets(0, 0, 0, 0); teks.add(Box.createVerticalGlue(), g);

        JPanel visual = new JPanel() {
            private BufferedImage img;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int w = Math.max(260, getWidth());
                int h = Math.max(220, getHeight());
                if (img == null || img.getWidth() != w || img.getHeight() != h) {
                    img = AssetGambarUtil.buatVisualHeroMenyatu(w, h);
                }
                g.drawImage(img, 0, 0, null);
            }
        };
        visual.setOpaque(false);

        hero.add(teks);
        hero.add(visual);
        return hero;
    }

    private JPanel buatSectionHeader(String judul, String subjudul) {
        JPanel wrap = new JPanel(new BorderLayout(0, 2));
        wrap.setOpaque(false);
        wrap.setBorder(BorderFactory.createEmptyBorder(0, 40, 4, 40));
        wrap.setAlignmentX(LEFT_ALIGNMENT);
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        JLabel lJudul = new JLabel(judul);
        lJudul.setFont(ThemeSoleDistrict.fontHeading(20));
        lJudul.setForeground(ThemeSoleDistrict.SOFT_BLACK);

        JLabel lSub = new JLabel(subjudul);
        lSub.setFont(ThemeSoleDistrict.fontBody(13));
        lSub.setForeground(ThemeSoleDistrict.MUTED_BROWN);

        wrap.add(lJudul, BorderLayout.NORTH);
        wrap.add(lSub, BorderLayout.SOUTH);
        return wrap;
    }

    public void muatData(List<Kategori> kategoriList, List<Barang> katalogAktif, Wishlist wishlist) {
        panelKategoriPill.removeAll();
        EditorialButton btnSemua = new EditorialButton("Semua Koleksi (" + katalogAktif.size() + ")",
                EditorialButton.Gaya.PILL_DARK);
        btnSemua.addActionListener(e -> onPilihKategori.accept(null));
        panelKategoriPill.add(btnSemua);

        for (Kategori k : kategoriList) {
            EditorialButton pill = new EditorialButton(k.getNama(), EditorialButton.Gaya.PILL_OUTLINE);
            pill.addActionListener(e -> onPilihKategori.accept(k.getId()));
            panelKategoriPill.add(pill);
        }

        gridTerbaru.removeAll();
        List<Barang> terbaru = katalogAktif.stream()
                .sorted((a, b) -> b.getTanggalDitambah().compareTo(a.getTanggalDitambah()))
                .limit(4)
                .collect(Collectors.toList());
        for (Barang b : terbaru) {
            gridTerbaru.add(new ProductCard(b, wishlist != null && wishlist.mengandung(b.getId()),
                    onBukaDetail, onToggleWishlist));
        }

        gridPromo.removeAll();
        List<Barang> promo = katalogAktif.stream()
                .filter(b -> b.hitungNominalDiskon() > 0)
                .limit(4)
                .collect(Collectors.toList());
        if (promo.isEmpty()) {
            JLabel kosong = new JLabel("Belum ada produk promo aktif saat ini.");
            kosong.setFont(ThemeSoleDistrict.fontBody(13));
            kosong.setForeground(ThemeSoleDistrict.MUTED_BROWN);
            gridPromo.add(kosong);
        } else {
            for (Barang b : promo) {
                gridPromo.add(new ProductCard(b, wishlist != null && wishlist.mengandung(b.getId()),
                        onBukaDetail, onToggleWishlist));
            }
        }

        revalidate();
        repaint();
    }
}
