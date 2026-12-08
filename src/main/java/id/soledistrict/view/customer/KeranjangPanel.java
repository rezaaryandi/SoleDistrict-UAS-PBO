package id.soledistrict.view.customer;

import id.soledistrict.model.ItemKeranjang;
import id.soledistrict.model.Keranjang;
import id.soledistrict.util.FormatUtil;
import id.soledistrict.view.components.AssetGambarUtil;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.EditorialIcons;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Halaman keranjang belanja pelanggan: daftar item dengan thumbnail, varian, checkbox pilih checkout,
 * tombol ubah jumlah +/- tervalidasi stok, hapus item, dan ringkasan subtotal otomatis di kanan.
 */
public class KeranjangPanel extends JPanel {

    private final BiConsumer<String, Integer> onUbahJumlah;
    private final BiConsumer<String, Boolean> onUbahPilihan;
    private final Consumer<String> onHapusItem;
    private final Runnable onLanjutCheckout;
    private final Runnable onKeKatalog;

    private final JLabel lblJudul = new JLabel("Keranjang Belanja");
    private final JPanel panelDaftar = new JPanel();
    private final JLabel lblJumlahDipilih = new JLabel("0 item dipilih");
    private final JLabel lblSubtotalAsli = new JLabel("Rp0");
    private final JLabel lblDiskonProduk = new JLabel("-Rp0");
    private final JLabel lblTotalSementara = new JLabel("Rp0");
    private final EditorialButton btnCheckout = new EditorialButton("Lanjut ke Checkout", EditorialButton.Gaya.PRIMARY);

    public KeranjangPanel(BiConsumer<String, Integer> onUbahJumlah,
                          BiConsumer<String, Boolean> onUbahPilihan,
                          Consumer<String> onHapusItem,
                          Runnable onLanjutCheckout,
                          Runnable onKeKatalog) {
        this.onUbahJumlah = onUbahJumlah;
        this.onUbahPilihan = onUbahPilihan;
        this.onHapusItem = onHapusItem;
        this.onLanjutCheckout = onLanjutCheckout;
        this.onKeKatalog = onKeKatalog;

        setOpaque(false);
        setLayout(new BorderLayout(24, 14));
        btnCheckout.setIcon(EditorialIcons.arrowRight(14, ThemeSoleDistrict.PURE_WHITE));
        btnCheckout.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        btnCheckout.setIconTextGap(8);
        setBorder(BorderFactory.createEmptyBorder(24, 36, 28, 36));

        lblJudul.setFont(ThemeSoleDistrict.fontHeading(22));
        lblJudul.setForeground(ThemeSoleDistrict.SOFT_BLACK);
        add(lblJudul, BorderLayout.NORTH);

        panelDaftar.setOpaque(false);
        panelDaftar.setLayout(new BoxLayout(panelDaftar, BoxLayout.Y_AXIS));
        add(ThemeSoleDistrict.bungkusScrollHalus(panelDaftar), BorderLayout.CENTER);

        // Kartu ringkasan kanan
        CardPanel kartuRingkasan = new CardPanel(new BorderLayout(0, 14), ThemeSoleDistrict.PURE_WHITE, 16);
        kartuRingkasan.setPreferredSize(new Dimension(330, 310));
        kartuRingkasan.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel lRing = new JLabel("Ringkasan Keranjang");
        lRing.setFont(ThemeSoleDistrict.fontHeading(17));
        kartuRingkasan.add(lRing, BorderLayout.NORTH);

        JPanel detail = new JPanel();
        detail.setOpaque(false);
        detail.setLayout(new BoxLayout(detail, BoxLayout.Y_AXIS));
        detail.add(lblJumlahDipilih);
        detail.add(Box.createVerticalStrut(12));
        detail.add(buatBarisRingkasan("Subtotal Asli", lblSubtotalAsli));
        detail.add(Box.createVerticalStrut(8));
        detail.add(buatBarisRingkasan("Diskon Promo Produk", lblDiskonProduk));
        detail.add(Box.createVerticalStrut(12));
        JPanel sep = new JPanel();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setBackground(ThemeSoleDistrict.BORDER_HALUS);
        detail.add(sep);
        detail.add(Box.createVerticalStrut(12));
        lblTotalSementara.setFont(ThemeSoleDistrict.fontHeading(18));
        lblTotalSementara.setForeground(ThemeSoleDistrict.BURNT_ORANGE);
        detail.add(buatBarisRingkasan("Subtotal Pilihan", lblTotalSementara));
        detail.add(Box.createVerticalStrut(8));
        JLabel note = new JLabel("<html><i>Ongkir (Rp20.000) & voucher dihitung pada halaman Checkout.</i></html>");
        note.setFont(ThemeSoleDistrict.fontBody(11));
        note.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        note.setAlignmentX(LEFT_ALIGNMENT);
        detail.add(note);

        btnCheckout.setPreferredSize(new Dimension(260, 44));
        btnCheckout.addActionListener(e -> onLanjutCheckout.run());

        kartuRingkasan.add(detail, BorderLayout.CENTER);
        kartuRingkasan.add(btnCheckout, BorderLayout.SOUTH);

        JPanel kananWrap = new JPanel(new BorderLayout());
        kananWrap.setOpaque(false);
        kananWrap.add(kartuRingkasan, BorderLayout.NORTH);
        add(kananWrap, BorderLayout.EAST);
    }

    private JPanel buatBarisRingkasan(String label, JLabel nilai) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        row.setAlignmentX(LEFT_ALIGNMENT);
        JLabel l = new JLabel(label);
        l.setFont(ThemeSoleDistrict.fontBody(13));
        l.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        if (nilai.getFont() == null || nilai.getFont().getSize() < 14) {
            nilai.setFont(ThemeSoleDistrict.fontBodyBold(13));
        }
        row.add(l, BorderLayout.WEST);
        row.add(nilai, BorderLayout.EAST);
        return row;
    }

    public void muatData(Keranjang keranjang) {
        panelDaftar.removeAll();
        int totalUnit = keranjang == null ? 0 : keranjang.getTotalJumlahItem();
        lblJudul.setText("Keranjang Belanja (" + totalUnit + " pasang)");

        if (keranjang == null || keranjang.isKosong()) {
            CardPanel empty = new CardPanel(new BorderLayout(0, 10), ThemeSoleDistrict.PURE_WHITE, 14);
            empty.setBorder(BorderFactory.createEmptyBorder(38, 42, 38, 42));
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
            JLabel l1 = new JLabel("Keranjang belanja Anda masih kosong", JLabel.CENTER);
            l1.setFont(ThemeSoleDistrict.fontHeading(16));
            JLabel l2 = new JLabel("Temukan sepatu favorit Anda di katalog dan pilih ukuran yang pas.", JLabel.CENTER);
            l2.setFont(ThemeSoleDistrict.fontBody(13));
            l2.setForeground(ThemeSoleDistrict.MUTED_BROWN);
            JPanel wrapBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
            wrapBtn.setOpaque(false);
            EditorialButton btn = new EditorialButton("Belanja Sekarang", EditorialButton.Gaya.PRIMARY);
            btn.addActionListener(e -> onKeKatalog.run());
            wrapBtn.add(btn);
            empty.add(l1, BorderLayout.NORTH);
            empty.add(l2, BorderLayout.CENTER);
            empty.add(wrapBtn, BorderLayout.SOUTH);
            panelDaftar.add(empty);

            lblJumlahDipilih.setText("0 item dipilih");
            lblSubtotalAsli.setText("Rp0");
            lblDiskonProduk.setText("-Rp0");
            lblTotalSementara.setText("Rp0");
            btnCheckout.setEnabled(false);
        } else {
            for (ItemKeranjang item : keranjang.getDaftarItem()) {
                panelDaftar.add(buatKartuItem(item));
                panelDaftar.add(Box.createVerticalStrut(12));
            }
            int dipilihCount = keranjang.getItemDipilih().size();
            lblJumlahDipilih.setText(dipilihCount + " varian dipilih untuk checkout");
            lblSubtotalAsli.setText(FormatUtil.rupiah(keranjang.hitungSubtotalAsliDipilih()));
            lblDiskonProduk.setText("-" + FormatUtil.rupiah(keranjang.hitungDiskonProdukDipilih()));
            lblTotalSementara.setText(FormatUtil.rupiah(keranjang.hitungSubtotalDipilih()));
            btnCheckout.setEnabled(dipilihCount > 0);
        }

        revalidate();
        repaint();
    }

    private JPanel buatKartuItem(ItemKeranjang item) {
        CardPanel card = new CardPanel(new BorderLayout(14, 0), ThemeSoleDistrict.PURE_WHITE, 14);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 126));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);

        JCheckBox cb = new JCheckBox();
        cb.setOpaque(false);
        cb.setSelected(item.isDipilih());
        cb.addActionListener(e -> onUbahPilihan.accept(item.getVarian().getId(), cb.isSelected()));

        JLabel thumb = new JLabel(AssetGambarUtil.muatGambarProduk(item.getBarang(), 88, 88));
        kiri.add(cb);
        kiri.add(thumb);

        JPanel tengah = new JPanel();
        tengah.setOpaque(false);
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));

        JLabel nama = new JLabel(item.getBarang().getNama());
        nama.setFont(ThemeSoleDistrict.fontHeading(15));
        JLabel varLbl = new JLabel(item.getVarian().getLabelVarian()
                + "  •  SKU: " + item.getVarian().getSku()
                + "  •  Tersedia: " + item.getVarian().getStokTersedia());
        varLbl.setFont(ThemeSoleDistrict.fontBody(12));
        varLbl.setForeground(ThemeSoleDistrict.MUTED_BROWN);

        JLabel harga = new JLabel(FormatUtil.rupiah(item.getBarang().hitungHargaAkhir())
                + "  ×  " + item.getJumlah() + "  =  " + FormatUtil.rupiah(item.hitungSubtotalAkhir()));
        harga.setFont(ThemeSoleDistrict.fontBodyBold(13));
        harga.setForeground(ThemeSoleDistrict.BURNT_ORANGE);

        tengah.add(Box.createVerticalGlue());
        tengah.add(nama);
        tengah.add(Box.createVerticalStrut(4));
        tengah.add(varLbl);
        tengah.add(Box.createVerticalStrut(6));
        tengah.add(harga);
        tengah.add(Box.createVerticalGlue());

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 26));
        kanan.setOpaque(false);

        EditorialButton btnMin = new EditorialButton("-", EditorialButton.Gaya.OUTLINE);
        btnMin.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnMin.setPreferredSize(new Dimension(32, 32));
        btnMin.setEnabled(item.getJumlah() > 1);
        btnMin.addActionListener(e -> onUbahJumlah.accept(item.getVarian().getId(), item.getJumlah() - 1));

        JLabel lblQ = new JLabel(String.valueOf(item.getJumlah()), JLabel.CENTER);
        lblQ.setPreferredSize(new Dimension(30, 32));
        lblQ.setFont(ThemeSoleDistrict.fontBodyBold(13));

        EditorialButton btnPlus = new EditorialButton("+", EditorialButton.Gaya.OUTLINE);
        btnPlus.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnPlus.setPreferredSize(new Dimension(32, 32));
        btnPlus.setEnabled(item.getJumlah() < item.getVarian().getStokTersedia());
        btnPlus.addActionListener(e -> onUbahJumlah.accept(item.getVarian().getId(), item.getJumlah() + 1));

        EditorialButton btnHapus = new EditorialButton("Hapus", EditorialButton.Gaya.DANGER);
        btnHapus.setMargin(new java.awt.Insets(6, 14, 6, 14));
        btnHapus.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this,
                    "Hapus " + item.getBarang().getNama() + " (" + item.getVarian().getLabelVarian() + ") dari keranjang?",
                    "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                onHapusItem.accept(item.getVarian().getId());
            }
        });

        kanan.add(btnMin);
        kanan.add(lblQ);
        kanan.add(btnPlus);
        kanan.add(Box.createHorizontalStrut(6));
        kanan.add(btnHapus);

        card.add(kiri, BorderLayout.WEST);
        card.add(tengah, BorderLayout.CENTER);
        card.add(kanan, BorderLayout.EAST);
        return card;
    }
}
