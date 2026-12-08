package id.soledistrict.view.customer;

import id.soledistrict.model.Barang;
import id.soledistrict.model.Kategori;
import id.soledistrict.model.Merek;
import id.soledistrict.model.UrutanKatalog;
import id.soledistrict.model.Wishlist;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.EditorialTextField;
import id.soledistrict.view.components.ProductCard;
import id.soledistrict.view.components.SearchField;
import id.soledistrict.view.components.WrapLayout;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.Scrollable;

/**
 * Halaman katalog produk pelanggan dengan sidebar filter lengkap (pencarian, kategori, merek,
 * ukuran EU, warna, rentang harga, promo), penyortiran, empty state, dan grid responsif.
 */
public class KatalogPelangganPanel extends JPanel {

    private final Consumer<Barang> onBukaDetail;
    private final Consumer<Barang> onToggleWishlist;

    private final SearchField tfCari = new SearchField("Cari nama / merek...", 16);
    private final JComboBox<Object> cbKategori = new JComboBox<>();
    private final JComboBox<Object> cbMerek = new JComboBox<>();
    private final JComboBox<String> cbUkuran = new JComboBox<>();
    private final JComboBox<String> cbWarna = new JComboBox<>();
    private final EditorialTextField tfHargaMin = new EditorialTextField("Contoh: 500000", 10);
    private final EditorialTextField tfHargaMax = new EditorialTextField("Contoh: 3000000", 10);
    private final JCheckBox cbHanyaPromo = new JCheckBox("Hanya Produk Promo");
    private final JComboBox<UrutanKatalog> cbUrutan = new JComboBox<>(UrutanKatalog.values());

    private final JLabel lblRingkasan = new JLabel("Menampilkan 0 produk");
    private final JPanel gridProduk = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));

    private List<Barang> sumberBarang = Collections.emptyList();
    private Wishlist wishlistAktif;

    public KatalogPelangganPanel(Consumer<Barang> onBukaDetail, Consumer<Barang> onToggleWishlist) {
        this.onBukaDetail = onBukaDetail;
        this.onToggleWishlist = onToggleWishlist;

        setOpaque(false);
        setLayout(new BorderLayout(20, 0));
        setBorder(BorderFactory.createEmptyBorder(20, 28, 24, 28));

        add(buatSidebarFilter(), BorderLayout.WEST);
        add(buatAreaUtama(), BorderLayout.CENTER);
    }

    private JPanel buatSidebarFilter() {
        CardPanel sidebar = new CardPanel(new BorderLayout(), ThemeSoleDistrict.PURE_WHITE, 14);
        sidebar.setPreferredSize(new Dimension(274, 580));
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 16));

        ScrollableFilterPanel isi = new ScrollableFilterPanel();
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(2, 2, 6, 4));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        JLabel judul = new JLabel("Filter Katalog");
        judul.setFont(ThemeSoleDistrict.fontHeading(16));
        judul.setForeground(ThemeSoleDistrict.SOFT_BLACK);

        JSeparator garisAtas = new JSeparator();
        garisAtas.setForeground(ThemeSoleDistrict.BORDER_HALUS);

        ThemeSoleDistrict.gayaCombo(cbKategori);
        ThemeSoleDistrict.gayaCombo(cbMerek);
        ThemeSoleDistrict.gayaCombo(cbUkuran);
        ThemeSoleDistrict.gayaCombo(cbWarna);

        Dimension dimInput = new Dimension(200, 36);
        tfCari.setPreferredSize(dimInput);
        cbKategori.setPreferredSize(dimInput);
        cbMerek.setPreferredSize(dimInput);
        cbUkuran.setPreferredSize(dimInput);
        cbWarna.setPreferredSize(dimInput);
        tfHargaMin.setPreferredSize(dimInput);
        tfHargaMax.setPreferredSize(dimInput);

        cbHanyaPromo.setOpaque(false);
        cbHanyaPromo.setFocusPainted(false);
        cbHanyaPromo.setFont(ThemeSoleDistrict.fontBodyBold(12));
        cbHanyaPromo.setForeground(ThemeSoleDistrict.BURNT_ORANGE);

        EditorialButton btnTerapkan = new EditorialButton("Terapkan Filter", EditorialButton.Gaya.PRIMARY);
        btnTerapkan.setPreferredSize(new Dimension(200, 38));
        btnTerapkan.addActionListener(e -> renderGrid());

        EditorialButton btnReset = new EditorialButton("Reset Filter", EditorialButton.Gaya.OUTLINE);
        btnReset.setPreferredSize(new Dimension(200, 38));
        btnReset.addActionListener(e -> resetFilter());

        tfCari.addActionListener(e -> renderGrid());
        tfHargaMin.addActionListener(e -> renderGrid());
        tfHargaMax.addActionListener(e -> renderGrid());
        cbKategori.addActionListener(e -> renderGrid());
        cbMerek.addActionListener(e -> renderGrid());
        cbUkuran.addActionListener(e -> renderGrid());
        cbWarna.addActionListener(e -> renderGrid());
        cbHanyaPromo.addActionListener(e -> renderGrid());

        int row = 0;
        g.gridy = row++; g.insets = new Insets(0, 0, 10, 0); isi.add(judul, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 14, 0); isi.add(garisAtas, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 5, 0); isi.add(label("Cari Nama / Merek"), g);
        g.gridy = row++; g.insets = new Insets(0, 0, 12, 0); isi.add(tfCari, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 5, 0); isi.add(label("Kategori"), g);
        g.gridy = row++; g.insets = new Insets(0, 0, 12, 0); isi.add(cbKategori, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 5, 0); isi.add(label("Merek"), g);
        g.gridy = row++; g.insets = new Insets(0, 0, 12, 0); isi.add(cbMerek, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 5, 0); isi.add(label("Ukuran EU"), g);
        g.gridy = row++; g.insets = new Insets(0, 0, 12, 0); isi.add(cbUkuran, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 5, 0); isi.add(label("Warna"), g);
        g.gridy = row++; g.insets = new Insets(0, 0, 12, 0); isi.add(cbWarna, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 5, 0); isi.add(label("Harga Minimum (Rp)"), g);
        g.gridy = row++; g.insets = new Insets(0, 0, 10, 0); isi.add(tfHargaMin, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 5, 0); isi.add(label("Harga Maksimum (Rp)"), g);
        g.gridy = row++; g.insets = new Insets(0, 0, 12, 0); isi.add(tfHargaMax, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 16, 0); isi.add(cbHanyaPromo, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 8, 0); isi.add(btnTerapkan, g);
        g.gridy = row++; g.insets = new Insets(0, 0, 4, 0); isi.add(btnReset, g);

        g.gridy = row; g.weighty = 1.0; isi.add(Box.createVerticalGlue(), g);

        JScrollPane sp = ThemeSoleDistrict.bungkusScrollHalus(isi);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sidebar.add(sp, BorderLayout.CENTER);
        return sidebar;
    }

    private static final class ScrollableFilterPanel extends JPanel implements Scrollable {
        ScrollableFilterPanel() {
            super(new GridBagLayout());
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

    private JPanel buatAreaUtama() {
        JPanel utama = new JPanel(new BorderLayout(0, 14));
        utama.setOpaque(false);

        JPanel barAtas = new JPanel(new BorderLayout());
        barAtas.setOpaque(false);

        lblRingkasan.setFont(ThemeSoleDistrict.fontHeading(16));
        lblRingkasan.setForeground(ThemeSoleDistrict.SOFT_BLACK);

        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sortPanel.setOpaque(false);
        JLabel lSort = new JLabel("Urutkan:");
        lSort.setFont(ThemeSoleDistrict.fontBodyBold(12));
        lSort.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        ThemeSoleDistrict.gayaCombo(cbUrutan);
        cbUrutan.addActionListener(e -> renderGrid());
        sortPanel.add(lSort);
        sortPanel.add(cbUrutan);

        barAtas.add(lblRingkasan, BorderLayout.WEST);
        barAtas.add(sortPanel, BorderLayout.EAST);

        gridProduk.setOpaque(false);
        JScrollPane scroll = ThemeSoleDistrict.bungkusScrollHalus(gridProduk);

        utama.add(barAtas, BorderLayout.NORTH);
        utama.add(scroll, BorderLayout.CENTER);
        return utama;
    }

    public void muatData(List<Kategori> kategoriList, List<Merek> merekList,
                         List<Barang> katalogAktif, Wishlist wishlist) {
        this.sumberBarang = katalogAktif == null ? Collections.emptyList() : katalogAktif;
        this.wishlistAktif = wishlist;

        Object prevKat = cbKategori.getSelectedItem();
        Object prevMrk = cbMerek.getSelectedItem();

        cbKategori.removeAllItems();
        cbKategori.addItem("Semua Kategori");
        for (Kategori k : kategoriList) {
            cbKategori.addItem(k);
        }
        if (prevKat != null) {
            cbKategori.setSelectedItem(prevKat);
        }

        cbMerek.removeAllItems();
        cbMerek.addItem("Semua Merek");
        for (Merek m : merekList) {
            cbMerek.addItem(m);
        }
        if (prevMrk != null) {
            cbMerek.setSelectedItem(prevMrk);
        }

        Set<Integer> semuaUkuran = new TreeSet<>();
        Set<String> semuaWarna = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Barang b : sumberBarang) {
            semuaUkuran.addAll(b.getDaftarUkuran());
            semuaWarna.addAll(b.getDaftarWarna());
        }

        cbUkuran.removeAllItems();
        cbUkuran.addItem("Semua Ukuran");
        for (Integer u : semuaUkuran) {
            cbUkuran.addItem("EU " + u);
        }

        cbWarna.removeAllItems();
        cbWarna.addItem("Semua Warna");
        for (String w : semuaWarna) {
            cbWarna.addItem(w);
        }

        renderGrid();
    }

    public void terapkanFilterDariLuar(String kataKunci, String kategoriId, boolean hanyaPromo, UrutanKatalog urutan) {
        tfCari.setText(kataKunci == null ? "" : kataKunci);
        cbHanyaPromo.setSelected(hanyaPromo);
        if (urutan != null) {
            cbUrutan.setSelectedItem(urutan);
        }
        cbKategori.setSelectedIndex(0);
        if (kategoriId != null && !kategoriId.isBlank()) {
            for (int i = 0; i < cbKategori.getItemCount(); i++) {
                Object it = cbKategori.getItemAt(i);
                if (it instanceof Kategori && ((Kategori) it).getId().equalsIgnoreCase(kategoriId)) {
                    cbKategori.setSelectedIndex(i);
                    break;
                }
            }
        }
        cbMerek.setSelectedIndex(0);
        cbUkuran.setSelectedIndex(0);
        cbWarna.setSelectedIndex(0);
        tfHargaMin.setText("");
        tfHargaMax.setText("");
        renderGrid();
    }

    public void resetFilter() {
        tfCari.setText("");
        if (cbKategori.getItemCount() > 0) cbKategori.setSelectedIndex(0);
        if (cbMerek.getItemCount() > 0) cbMerek.setSelectedIndex(0);
        if (cbUkuran.getItemCount() > 0) cbUkuran.setSelectedIndex(0);
        if (cbWarna.getItemCount() > 0) cbWarna.setSelectedIndex(0);
        tfHargaMin.setText("");
        tfHargaMax.setText("");
        cbHanyaPromo.setSelected(false);
        cbUrutan.setSelectedItem(UrutanKatalog.TERBARU);
        renderGrid();
    }

    public void renderGrid() {
        String kategoriId = (cbKategori.getSelectedItem() instanceof Kategori)
                ? ((Kategori) cbKategori.getSelectedItem()).getId() : null;
        String merekId = (cbMerek.getSelectedItem() instanceof Merek)
                ? ((Merek) cbMerek.getSelectedItem()).getId() : null;

        Integer ukuran = null;
        Object selUkuran = cbUkuran.getSelectedItem();
        if (selUkuran instanceof String && ((String) selUkuran).startsWith("EU ")) {
            ukuran = Integer.parseInt(((String) selUkuran).substring(3).trim());
        }

        String warna = null;
        Object selWarna = cbWarna.getSelectedItem();
        if (selWarna instanceof String && !"Semua Warna".equals(selWarna)) {
            warna = (String) selWarna;
        }

        Long minHarga = parseLongNullable(tfHargaMin.getText());
        Long maxHarga = parseLongNullable(tfHargaMax.getText());
        UrutanKatalog urutan = (UrutanKatalog) cbUrutan.getSelectedItem();

        id.soledistrict.model.ListBarang lb = new id.soledistrict.model.ListBarang(sumberBarang);
        List<Barang> hasil = lb.cariDanFilter(
                tfCari.getText(), kategoriId, merekId, ukuran, warna,
                minHarga, maxHarga, cbHanyaPromo.isSelected(), urutan, Collections.emptyMap());

        gridProduk.removeAll();
        lblRingkasan.setText("Menampilkan " + hasil.size() + " produk");

        if (hasil.isEmpty()) {
            CardPanel empty = new CardPanel(new BorderLayout(0, 10), ThemeSoleDistrict.PURE_WHITE, 14);
            empty.setBorder(BorderFactory.createEmptyBorder(36, 48, 36, 48));
            JLabel l1 = new JLabel("Tidak ada sepatu yang sesuai filter Anda", JLabel.CENTER);
            l1.setFont(ThemeSoleDistrict.fontHeading(16));
            l1.setForeground(ThemeSoleDistrict.SOFT_BLACK);

            JLabel l2 = new JLabel("Coba ubah kata kunci pencarian atau reset filter untuk melihat seluruh 24 koleksi.", JLabel.CENTER);
            l2.setFont(ThemeSoleDistrict.fontBody(13));
            l2.setForeground(ThemeSoleDistrict.MUTED_BROWN);

            JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
            btnWrap.setOpaque(false);
            EditorialButton btnReset = new EditorialButton("Reset Semua Filter", EditorialButton.Gaya.ACCENT);
            btnReset.addActionListener(e -> resetFilter());
            btnWrap.add(btnReset);

            empty.add(l1, BorderLayout.NORTH);
            empty.add(l2, BorderLayout.CENTER);
            empty.add(btnWrap, BorderLayout.SOUTH);
            gridProduk.add(empty);
        } else {
            for (Barang b : hasil) {
                gridProduk.add(new ProductCard(b, wishlistAktif != null && wishlistAktif.mengandung(b.getId()),
                        onBukaDetail, onToggleWishlist));
            }
        }

        gridProduk.revalidate();
        gridProduk.repaint();
    }

    private static Long parseLongNullable(String teks) {
        if (teks == null || teks.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(teks.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(ThemeSoleDistrict.fontBodyBold(12));
        l.setForeground(ThemeSoleDistrict.SOFT_BLACK);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }
}
