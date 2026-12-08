package id.soledistrict.view.customer;

import id.soledistrict.driver.CustomerDriver;
import id.soledistrict.model.Barang;
import id.soledistrict.model.VarianBarang;
import id.soledistrict.util.FormatUtil;
import id.soledistrict.view.components.AssetGambarUtil;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.EditorialIcons;
import id.soledistrict.view.components.EditorialParagraph;
import id.soledistrict.view.components.SizeGuideDialog;
import id.soledistrict.view.components.StatusBadge;
import id.soledistrict.view.components.WrapLayout;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Window;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;

/**
 * Halaman detail produk pelanggan: visual besar 1:1, spesifikasi material, pilihan warna & ukuran
 * dengan ukuran habis otomatis nonaktif, dialog panduan ukuran, jumlah, wishlist, dan tambah keranjang.
 * Panel kanan memakai {@link Scrollable} tracking lebar viewport agar seluruh teks dan tombol sejajar rapi
 * tanpa scrollbar horizontal maupun pemotongan di tepi kanan.
 */
public class DetailProdukPanel extends JPanel {

    public interface TambahKeranjangHandler {
        void onTambah(Barang barang, VarianBarang varian, int jumlah);
    }

    private static class ScrollableGridPanel extends JPanel implements Scrollable {
        ScrollableGridPanel() {
            super(new GridBagLayout());
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 60;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private final CustomerDriver driver;
    private final Consumer<Barang> onToggleWishlist;
    private final TambahKeranjangHandler onTambahKeranjang;

    private Barang barangAktif;
    private String warnaDipilih;
    private VarianBarang varianDipilih;
    private int jumlah = 1;

    private final JLabel lblFoto = new JLabel();
    private final JLabel lblMeta = new JLabel();
    private final JLabel lblNama = new JLabel();
    private final JLabel lblHarga = new JLabel();
    private final JLabel lblHargaAsli = new JLabel();
    private final JPanel panelBadgePromo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final JLabel lblMaterial = new JLabel();
    private final EditorialParagraph lblDeskripsi = new EditorialParagraph(
            "", ThemeSoleDistrict.fontBody(13), ThemeSoleDistrict.MUTED_BROWN, 440);
    private final JPanel panelWarna = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
    private final JPanel panelUkuran = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
    private final JLabel lblInfoStok = new JLabel();
    private final JLabel lblJumlah = new JLabel("1", JLabel.CENTER);
    private final EditorialButton btnKurang = new EditorialButton("-", EditorialButton.Gaya.OUTLINE);
    private final EditorialButton btnTambahQty = new EditorialButton("+", EditorialButton.Gaya.OUTLINE);
    private final EditorialButton btnTambahKeranjang = new EditorialButton("Tambah ke Keranjang", EditorialButton.Gaya.PRIMARY);
    private final EditorialButton btnWishlist = new EditorialButton("Simpan Wishlist", EditorialButton.Gaya.OUTLINE);
    private final ScrollableGridPanel box = new ScrollableGridPanel();
    private final JScrollPane spInfo;

    public DetailProdukPanel(CustomerDriver driver, Runnable onKembali,
                             Consumer<Barang> onToggleWishlist,
                             TambahKeranjangHandler onTambahKeranjang) {
        this.driver = driver;
        this.onToggleWishlist = onToggleWishlist;
        this.onTambahKeranjang = onTambahKeranjang;

        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 36, 28, 36));

        JPanel barAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barAtas.setOpaque(false);
        EditorialButton btnBack = new EditorialButton("Kembali ke Katalog", EditorialButton.Gaya.OUTLINE);
        btnBack.setIcon(EditorialIcons.arrowLeft(14, ThemeSoleDistrict.SOFT_BLACK));
        btnBack.setIconTextGap(6);
        btnBack.addActionListener(e -> onKembali.run());
        barAtas.add(btnBack);
        add(barAtas, BorderLayout.NORTH);

        JPanel konten = new JPanel(new GridLayout(1, 2, 24, 0));
        konten.setOpaque(false);

        // Kolom kiri: Foto studio proporsional
        CardPanel kartuFoto = new CardPanel(new BorderLayout(0, 12), ThemeSoleDistrict.PURE_WHITE, 16);
        kartuFoto.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        lblFoto.setHorizontalAlignment(JLabel.CENTER);
        kartuFoto.add(lblFoto, BorderLayout.CENTER);

        lblMaterial.setFont(ThemeSoleDistrict.fontBody(12));
        lblMaterial.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        lblMaterial.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeSoleDistrict.BORDER_HALUS),
                BorderFactory.createEmptyBorder(10, 4, 0, 4)));
        kartuFoto.add(lblMaterial, BorderLayout.SOUTH);

        // Kolom kanan: Detail & interaksi varian sejajar penuh terhadap lebar kartu
        CardPanel kartuInfo = new CardPanel(new BorderLayout(), ThemeSoleDistrict.PURE_WHITE, 16);
        kartuInfo.setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        lblMeta.setFont(ThemeSoleDistrict.fontBodyBold(12));
        lblMeta.setForeground(ThemeSoleDistrict.MUTED_BROWN);

        lblNama.setFont(ThemeSoleDistrict.fontHeading(26));
        lblNama.setForeground(ThemeSoleDistrict.SOFT_BLACK);

        panelBadgePromo.setOpaque(false);

        JPanel panelHarga = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelHarga.setOpaque(false);
        lblHarga.setFont(ThemeSoleDistrict.fontHeading(24));
        lblHarga.setForeground(ThemeSoleDistrict.BURNT_ORANGE);
        lblHargaAsli.setFont(ThemeSoleDistrict.fontBody(14));
        lblHargaAsli.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        lblHargaAsli.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        panelHarga.add(lblHarga);
        panelHarga.add(lblHargaAsli);

        lblDeskripsi.setFont(ThemeSoleDistrict.fontBody(13));
        lblDeskripsi.setForeground(ThemeSoleDistrict.MUTED_BROWN);

        JLabel lWarna = new JLabel("Pilih Warna");
        lWarna.setFont(ThemeSoleDistrict.fontBodyBold(13));
        lWarna.setForeground(ThemeSoleDistrict.SOFT_BLACK);

        panelWarna.setOpaque(false);
        panelWarna.setBorder(BorderFactory.createEmptyBorder(0, -8, 0, 0));

        JPanel headerUkuran = new JPanel(new BorderLayout(8, 0));
        headerUkuran.setOpaque(false);
        JLabel lUk = new JLabel("Pilih Ukuran (EU)");
        lUk.setFont(ThemeSoleDistrict.fontBodyBold(13));
        lUk.setForeground(ThemeSoleDistrict.SOFT_BLACK);
        EditorialButton btnSizeGuide = new EditorialButton("Panduan Ukuran", EditorialButton.Gaya.GHOST);
        btnSizeGuide.setMargin(new Insets(4, 10, 4, 10));
        btnSizeGuide.addActionListener(e -> bukaSizeGuide());
        headerUkuran.add(lUk, BorderLayout.WEST);
        headerUkuran.add(btnSizeGuide, BorderLayout.EAST);

        panelUkuran.setOpaque(false);
        panelUkuran.setBorder(BorderFactory.createEmptyBorder(0, -8, 0, 0));

        lblInfoStok.setFont(ThemeSoleDistrict.fontBodyBold(12));

        // Baris jumlah sejajar rata kiri dengan tinggi minimum terjaga agar tidak terpotong
        JPanel barQty = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barQty.setOpaque(false);
        Dimension dimBarQty = new Dimension(240, 36);
        barQty.setPreferredSize(dimBarQty);
        barQty.setMinimumSize(dimBarQty);
        JLabel lQty = new JLabel("Jumlah:");
        lQty.setFont(ThemeSoleDistrict.fontBodyBold(13));
        lQty.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        Dimension dimQtyVal = new Dimension(38, 34);
        lblJumlah.setPreferredSize(dimQtyVal);
        lblJumlah.setMinimumSize(dimQtyVal);
        lblJumlah.setFont(ThemeSoleDistrict.fontBodyBold(14));
        Dimension dimBtnQty = new Dimension(34, 34);
        btnKurang.setMargin(new Insets(0, 0, 0, 0));
        btnKurang.setPreferredSize(dimBtnQty);
        btnKurang.setMinimumSize(dimBtnQty);
        btnTambahQty.setMargin(new Insets(0, 0, 0, 0));
        btnTambahQty.setPreferredSize(dimBtnQty);
        btnTambahQty.setMinimumSize(dimBtnQty);
        btnKurang.addActionListener(e -> ubahJumlah(-1));
        btnTambahQty.addActionListener(e -> ubahJumlah(1));
        barQty.add(lQty);
        barQty.add(btnKurang);
        barQty.add(lblJumlah);
        barQty.add(btnTambahQty);

        // Baris CTA sejajar rata kiri dan responsif
        JPanel barAksi = new JPanel(new GridLayout(1, 2, 12, 0));
        barAksi.setOpaque(false);
        Dimension dimBarAksi = new Dimension(340, 44);
        barAksi.setPreferredSize(dimBarAksi);
        barAksi.setMinimumSize(dimBarAksi);
        btnTambahKeranjang.setPreferredSize(new Dimension(190, 44));
        btnTambahKeranjang.addActionListener(e -> {
            if (barangAktif == null || varianDipilih == null) {
                JOptionPane.showMessageDialog(this, "Pilih warna dan ukuran terlebih dahulu.",
                        "Varian Belum Dipilih", JOptionPane.WARNING_MESSAGE);
                return;
            }
            onTambahKeranjang.onTambah(barangAktif, varianDipilih, jumlah);
        });
        btnWishlist.setPreferredSize(new Dimension(170, 44));
        btnWishlist.addActionListener(e -> {
            if (barangAktif != null) {
                onToggleWishlist.accept(barangAktif);
            }
        });
        barAksi.add(btnTambahKeranjang);
        barAksi.add(btnWishlist);

        int row = 0;
        g.gridy = row++; g.insets = new Insets(0, 0, 4, 0); box.add(lblMeta, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 6, 0); box.add(lblNama, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 6, 0); box.add(panelBadgePromo, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 10, 0); box.add(panelHarga, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 12, 0); box.add(lblDeskripsi, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 4, 0); box.add(lWarna, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 10, 0); box.add(panelWarna, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 4, 0); box.add(headerUkuran, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 8, 0); box.add(panelUkuran, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 12, 0); box.add(lblInfoStok, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 14, 0); box.add(barQty, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 4, 0); box.add(barAksi, g);
        g.gridy = row; g.weighty = 1.0; box.add(Box.createVerticalGlue(), g);

        this.spInfo = ThemeSoleDistrict.bungkusScrollHalus(box);
        spInfo.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        kartuInfo.add(spInfo, BorderLayout.CENTER);

        konten.add(kartuFoto);
        konten.add(kartuInfo);
        add(konten, BorderLayout.CENTER);
    }

    public void tampilkanProduk(Barang barang, boolean diWishlist) {
        this.barangAktif = barang;
        this.jumlah = 1;
        this.varianDipilih = null;
        this.warnaDipilih = null;

        lblFoto.setIcon(AssetGambarUtil.muatGambarProduk(barang, 420, 360));
        lblMeta.setText(barang.getMerek().getNama().toUpperCase() + "  •  "
                + barang.getKategori().getNama().toUpperCase() + "  •  " + barang.getId());
        lblNama.setText(barang.getNama());
        lblMaterial.setText("<html><b>Material:</b> " + barang.getMaterial() + "</html>");
        lblDeskripsi.setText(barang.getDeskripsi());

        lblHarga.setText(FormatUtil.rupiah(barang.hitungHargaAkhir()));
        panelBadgePromo.removeAll();
        if (barang.hitungNominalDiskon() > 0 && barang.getPromoAktif() != null) {
            lblHargaAsli.setText("<html><strike>" + FormatUtil.rupiah(barang.getHargaAsli()) + "</strike></html>");
            panelBadgePromo.add(StatusBadge.promo(
                    barang.getPromoAktif().getNamaPromo() + " (" + barang.getPromoAktif().getLabelSingkat() + ")"));
            panelBadgePromo.setVisible(true);
        } else {
            lblHargaAsli.setText("");
            panelBadgePromo.setVisible(false);
        }

        perbaruiStatusWishlist(diWishlist);

        Set<String> daftarWarna = barang.getDaftarWarna();
        if (!daftarWarna.isEmpty()) {
            this.warnaDipilih = daftarWarna.iterator().next();
        }
        renderPilihanWarnaDanUkuran();
        box.revalidate();
        spInfo.revalidate();
        spInfo.getVerticalScrollBar().setValue(0);
    }

    public void perbaruiStatusWishlist(boolean diWishlist) {
        btnWishlist.setText(diWishlist ? "Di Wishlist" : "Simpan Wishlist");
        btnWishlist.setIcon(EditorialIcons.heart(14,
                diWishlist ? ThemeSoleDistrict.PURE_WHITE : ThemeSoleDistrict.SOFT_BLACK, diWishlist));
        btnWishlist.setIconTextGap(7);
        btnWishlist.setGaya(diWishlist ? EditorialButton.Gaya.ACCENT : EditorialButton.Gaya.OUTLINE);
    }

    private void renderPilihanWarnaDanUkuran() {
        panelWarna.removeAll();
        panelUkuran.removeAll();

        if (barangAktif == null) {
            return;
        }

        for (String w : barangAktif.getDaftarWarna()) {
            boolean aktif = w.equalsIgnoreCase(warnaDipilih);
            EditorialButton btn = new EditorialButton(w,
                    aktif ? EditorialButton.Gaya.PRIMARY : EditorialButton.Gaya.OUTLINE);
            btn.addActionListener(e -> {
                warnaDipilih = w;
                varianDipilih = null;
                jumlah = 1;
                renderPilihanWarnaDanUkuran();
            });
            panelWarna.add(btn);
        }

        List<VarianBarang> varianWarna = barangAktif.getDaftarVarian().stream()
                .filter(v -> warnaDipilih != null && v.getWarna().equalsIgnoreCase(warnaDipilih))
                .sorted((a, b) -> Integer.compare(a.getUkuran(), b.getUkuran()))
                .collect(Collectors.toList());

        if (varianDipilih == null) {
            varianDipilih = varianWarna.stream().filter(v -> !v.isHabis()).findFirst().orElse(null);
        }

        for (VarianBarang v : varianWarna) {
            boolean habis = v.isHabis();
            boolean dipilih = varianDipilih != null && varianDipilih.getId().equals(v.getId());
            String teks = habis ? "EU " + v.getUkuran() + " (Habis)" : "EU " + v.getUkuran();
            EditorialButton btn = new EditorialButton(teks,
                    dipilih ? EditorialButton.Gaya.ACCENT : EditorialButton.Gaya.OUTLINE);
            btn.setEnabled(!habis);
            btn.addActionListener(e -> {
                varianDipilih = v;
                jumlah = 1;
                renderPilihanWarnaDanUkuran();
            });
            panelUkuran.add(btn);
        }

        perbaruiRingkasanVarian();
        revalidate();
        repaint();
    }

    private void perbaruiRingkasanVarian() {
        lblJumlah.setText(String.valueOf(jumlah));
        if (varianDipilih == null || varianDipilih.isHabis()) {
            lblInfoStok.setText("Semua ukuran untuk warna ini sedang habis.");
            lblInfoStok.setForeground(ThemeSoleDistrict.STATUS_DANGER_FG);
            btnTambahKeranjang.setEnabled(false);
            btnKurang.setEnabled(false);
            btnTambahQty.setEnabled(false);
        } else {
            int tersedia = varianDipilih.getStokTersedia();
            lblInfoStok.setText("SKU: " + varianDipilih.getSku() + " • Stok tersedia: " + tersedia + " pasang");
            lblInfoStok.setForeground(tersedia <= VarianBarang.AMBANG_STOK_MENIPIS_DEFAULT
                    ? ThemeSoleDistrict.BURNT_ORANGE : ThemeSoleDistrict.STATUS_SUCCESS_FG);
            btnTambahKeranjang.setEnabled(true);
            btnKurang.setEnabled(jumlah > 1);
            btnTambahQty.setEnabled(jumlah < tersedia);
        }
    }

    private void ubahJumlah(int delta) {
        if (varianDipilih == null) {
            return;
        }
        int baru = jumlah + delta;
        if (baru >= 1 && baru <= varianDipilih.getStokTersedia()) {
            jumlah = baru;
            perbaruiRingkasanVarian();
        }
    }

    private void bukaSizeGuide() {
        if (barangAktif == null) {
            return;
        }
        Window win = SwingUtilities.getWindowAncestor(this);
        new SizeGuideDialog(win, barangAktif.getNama(), barangAktif.getMerek().getNama(),
                driver.lihatPanduanUkuran(barangAktif.getMerek().getNama())).setVisible(true);
    }
}
