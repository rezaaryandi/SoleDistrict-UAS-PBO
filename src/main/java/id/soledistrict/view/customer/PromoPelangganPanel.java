package id.soledistrict.view.customer;

import id.soledistrict.model.Barang;
import id.soledistrict.model.TipeDiskon;
import id.soledistrict.model.Voucher;
import id.soledistrict.model.Wishlist;
import id.soledistrict.util.FormatUtil;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.GradientPanel;
import id.soledistrict.view.components.ProductCard;
import id.soledistrict.view.components.StatusBadge;
import id.soledistrict.view.components.WrapLayout;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Halaman promo dan voucher aktif dengan tombol salin kode voucher ke clipboard
 * serta daftar produk yang sedang diskon.
 */
public class PromoPelangganPanel extends JPanel {

    private final Consumer<Barang> onBukaDetail;
    private final Consumer<Barang> onToggleWishlist;
    private final JPanel panelVoucher = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 14));
    private final JPanel gridDiskon = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));

    public PromoPelangganPanel(Consumer<Barang> onBukaDetail, Consumer<Barang> onToggleWishlist) {
        this.onBukaDetail = onBukaDetail;
        this.onToggleWishlist = onToggleWishlist;

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 36, 32, 36));

        GradientPanel banner = new GradientPanel(GradientPanel.Varian.EDITORIAL_HERO, new BorderLayout(0, 6));
        banner.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        banner.setAlignmentX(LEFT_ALIGNMENT);

        JLabel h = new JLabel("Promo & Voucher Editorial");
        h.setFont(ThemeSoleDistrict.fontEditorialBold(28));
        h.setForeground(ThemeSoleDistrict.SOFT_BLACK);

        JLabel sub = new JLabel("Salin kode voucher aktif untuk digunakan saat checkout. Diskon produk diterapkan otomatis.");
        sub.setFont(ThemeSoleDistrict.fontBody(13));
        sub.setForeground(ThemeSoleDistrict.MUTED_BROWN);

        banner.add(h, BorderLayout.NORTH);
        banner.add(sub, BorderLayout.CENTER);
        add(banner);
        add(Box.createVerticalStrut(22));

        JLabel lblV = new JLabel("Voucher Belanja Aktif");
        lblV.setFont(ThemeSoleDistrict.fontHeading(18));
        lblV.setAlignmentX(LEFT_ALIGNMENT);
        add(lblV);
        add(Box.createVerticalStrut(8));

        panelVoucher.setOpaque(false);
        panelVoucher.setAlignmentX(LEFT_ALIGNMENT);
        add(panelVoucher);
        add(Box.createVerticalStrut(22));

        JLabel lblP = new JLabel("Produk Sedang Diskon");
        lblP.setFont(ThemeSoleDistrict.fontHeading(18));
        lblP.setAlignmentX(LEFT_ALIGNMENT);
        add(lblP);
        add(Box.createVerticalStrut(8));

        gridDiskon.setOpaque(false);
        gridDiskon.setAlignmentX(LEFT_ALIGNMENT);
        add(gridDiskon);
    }

    public void muatData(List<Voucher> semuaVoucher, List<Barang> katalogAktif, Wishlist wishlist) {
        panelVoucher.removeAll();
        LocalDate hariIni = LocalDate.now();
        List<Voucher> aktif = semuaVoucher.stream()
                .filter(v -> v.isBerlakuPada(hariIni))
                .collect(Collectors.toList());

        if (aktif.isEmpty()) {
            JLabel l = new JLabel("Belum ada voucher aktif saat ini.");
            l.setFont(ThemeSoleDistrict.fontBody(13));
            l.setForeground(ThemeSoleDistrict.MUTED_BROWN);
            panelVoucher.add(l);
        } else {
            for (Voucher v : aktif) {
                panelVoucher.add(buatKartuVoucher(v));
            }
        }

        gridDiskon.removeAll();
        List<Barang> diskon = katalogAktif.stream()
                .filter(b -> b.hitungNominalDiskon() > 0)
                .collect(Collectors.toList());
        if (diskon.isEmpty()) {
            JLabel l = new JLabel("Belum ada produk promo aktif saat ini.");
            l.setFont(ThemeSoleDistrict.fontBody(13));
            l.setForeground(ThemeSoleDistrict.MUTED_BROWN);
            gridDiskon.add(l);
        } else {
            for (Barang b : diskon) {
                gridDiskon.add(new ProductCard(b, wishlist != null && wishlist.mengandung(b.getId()),
                        onBukaDetail, onToggleWishlist));
            }
        }
        revalidate();
        repaint();
    }

    private JPanel buatKartuVoucher(Voucher v) {
        CardPanel card = new CardPanel(new BorderLayout(0, 8), ThemeSoleDistrict.PURE_WHITE, 14);
        card.setPreferredSize(new Dimension(320, 155));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        JLabel kode = new JLabel(v.getKode());
        kode.setFont(ThemeSoleDistrict.fontHeading(18));
        kode.setForeground(ThemeSoleDistrict.BURNT_ORANGE);

        String labelPot = v.getTipeDiskon() == TipeDiskon.PERSEN
                ? "HEMAT " + v.getNilaiDiskon() + "%"
                : "POTONGAN " + FormatUtil.rupiah(v.getNilaiDiskon());
        atas.add(kode, BorderLayout.WEST);
        atas.add(StatusBadge.promo(labelPot), BorderLayout.EAST);

        String maks = v.getMaksimumPotongan() != null
                ? " • Maks. " + FormatUtil.rupiah(v.getMaksimumPotongan()) : "";
        JLabel info = new JLabel("<html><b>" + v.getNama() + "</b><br>"
                + "Min. belanja " + FormatUtil.rupiah(v.getMinimumPembelian()) + maks + "<br>"
                + "Berlaku s/d " + FormatUtil.tanggal(v.getTanggalBerakhir()) + "</html>");
        info.setFont(ThemeSoleDistrict.fontBody(12));
        info.setForeground(ThemeSoleDistrict.MUTED_BROWN);

        EditorialButton btnSalin = new EditorialButton("Salin Kode", EditorialButton.Gaya.OUTLINE);
        btnSalin.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(v.getKode()), null);
            JOptionPane.showMessageDialog(this,
                    "Kode voucher " + v.getKode() + " telah disalin ke clipboard.",
                    "Voucher Disalin", JOptionPane.INFORMATION_MESSAGE);
        });

        card.add(atas, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        card.add(btnSalin, BorderLayout.SOUTH);
        return card;
    }
}
