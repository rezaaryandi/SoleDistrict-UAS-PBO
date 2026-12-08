package id.soledistrict.view.admin;

import id.soledistrict.model.Notifikasi;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.StatusBadge;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;

/**
 * Panel notifikasi admin untuk memantau varian stok habis, stok menipis (<=5),
 * dan transaksi baru menunggu konfirmasi dengan kolom badge seragam dan teks konsisten.
 */
public class AdminNotifikasiPanel extends JPanel {

    private static final int LEBAR_KOLOM_BADGE = 148;
    private static final Dimension UKURAN_TOMBOL = new Dimension(142, 36);

    private final Runnable onKeInventaris;
    private final Runnable onKeTransaksi;
    private final JLabel lblRingkasan = new JLabel("Memuat ringkasan notifikasi...");
    private final ScrollableDaftarPanel daftarPanel = new ScrollableDaftarPanel();

    public AdminNotifikasiPanel(Runnable onKeInventaris, Runnable onKeTransaksi) {
        this.onKeInventaris = onKeInventaris;
        this.onKeTransaksi = onKeTransaksi;

        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(20, 26, 26, 26));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Notifikasi Stok & Pesanan Menunggu");
        judul.setFont(ThemeSoleDistrict.fontHeading(20));
        judul.setForeground(ThemeSoleDistrict.SOFT_BLACK);
        judul.setAlignmentX(LEFT_ALIGNMENT);

        lblRingkasan.setFont(ThemeSoleDistrict.fontBody(13));
        lblRingkasan.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        lblRingkasan.setAlignmentX(LEFT_ALIGNMENT);

        header.add(judul);
        header.add(Box.createVerticalStrut(4));
        header.add(lblRingkasan);
        add(header, BorderLayout.NORTH);

        daftarPanel.setOpaque(false);
        daftarPanel.setBorder(BorderFactory.createEmptyBorder(2, 2, 12, 4));
        JScrollPane sp = ThemeSoleDistrict.bungkusScrollHalus(daftarPanel);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(sp, BorderLayout.CENTER);
    }

    public void muatData(List<Notifikasi> daftar) {
        daftarPanel.removeAll();
        if (daftar == null || daftar.isEmpty()) {
            lblRingkasan.setText("0 stok habis  •  0 stok menipis  •  0 pesanan menunggu");

            CardPanel empty = new CardPanel(new BorderLayout(), ThemeSoleDistrict.PURE_WHITE, 14);
            empty.setBorder(BorderFactory.createEmptyBorder(30, 24, 30, 24));
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
            JLabel l = new JLabel("Tidak ada notifikasi mendesak saat ini. Semua stok aman.", JLabel.CENTER);
            l.setFont(ThemeSoleDistrict.fontBody(13));
            l.setForeground(ThemeSoleDistrict.STATUS_SUCCESS_FG);
            empty.add(l, BorderLayout.CENTER);

            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = 0;
            gc.gridy = 0;
            gc.weightx = 1.0;
            gc.fill = GridBagConstraints.HORIZONTAL;
            daftarPanel.add(empty, gc);
        } else {
            long jmlHabis = daftar.stream().filter(n -> n.getTipe() == Notifikasi.Tipe.STOK_HABIS).count();
            long jmlMenipis = daftar.stream().filter(n -> n.getTipe() == Notifikasi.Tipe.STOK_MENIPIS).count();
            long jmlTrx = daftar.stream().filter(n -> n.getTipe() == Notifikasi.Tipe.TRANSAKSI_MENUNGGU).count();
            lblRingkasan.setText(jmlHabis + " stok habis  •  " + jmlMenipis + " stok menipis  •  "
                    + jmlTrx + " pesanan menunggu");

            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = 0;
            gc.weightx = 1.0;
            gc.fill = GridBagConstraints.HORIZONTAL;
            gc.anchor = GridBagConstraints.NORTHWEST;

            int row = 0;
            for (Notifikasi n : daftar) {
                gc.gridy = row++;
                gc.insets = new Insets(0, 0, 10, 0);
                daftarPanel.add(buatKartuNotifikasi(n), gc);
            }
            gc.gridy = row;
            gc.weighty = 1.0;
            daftarPanel.add(Box.createVerticalGlue(), gc);
        }
        revalidate();
        repaint();
    }

    private JPanel buatKartuNotifikasi(Notifikasi n) {
        CardPanel card = new CardPanel(new GridBagLayout(), ThemeSoleDistrict.PURE_WHITE, 12);
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        StatusBadge badge = n.getTipe() == Notifikasi.Tipe.STOK_HABIS
                ? StatusBadge.bahaya(n.getTipe().getLabel())
                : (n.getTipe() == Notifikasi.Tipe.STOK_MENIPIS
                        ? StatusBadge.menunggu(n.getTipe().getLabel())
                        : StatusBadge.aksen(n.getTipe().getLabel()));

        JPanel slotBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        slotBadge.setOpaque(false);
        Dimension dimSlot = new Dimension(LEBAR_KOLOM_BADGE, badge.getPreferredSize().height);
        slotBadge.setPreferredSize(dimSlot);
        slotBadge.setMinimumSize(dimSlot);
        slotBadge.add(badge);

        JPanel tengah = new JPanel();
        tengah.setOpaque(false);
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));

        JLabel j = new JLabel(n.getJudul());
        j.setFont(ThemeSoleDistrict.fontBodyBold(14));
        j.setForeground(ThemeSoleDistrict.SOFT_BLACK);
        j.setAlignmentX(LEFT_ALIGNMENT);

        JLabel p = new JLabel(n.getPesan());
        p.setFont(ThemeSoleDistrict.fontBody(12));
        p.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        p.setAlignmentX(LEFT_ALIGNMENT);

        tengah.add(j);
        tengah.add(Box.createVerticalStrut(4));
        tengah.add(p);

        boolean trx = n.getTipe() == Notifikasi.Tipe.TRANSAKSI_MENUNGGU;
        EditorialButton btn = new EditorialButton(
                trx ? "Buka Transaksi" : "Buka Inventaris", EditorialButton.Gaya.OUTLINE);
        btn.setPreferredSize(UKURAN_TOMBOL);
        btn.setMinimumSize(UKURAN_TOMBOL);
        btn.addActionListener(e -> {
            if (trx) {
                onKeTransaksi.run();
            } else {
                onKeInventaris.run();
            }
        });

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.weightx = 0.0;
        c.fill = GridBagConstraints.NONE;
        c.insets = new Insets(0, 0, 0, 14);
        card.add(slotBadge, c);

        c.gridx = 1;
        c.weightx = 1.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 0, 16);
        card.add(tengah, c);

        c.gridx = 2;
        c.weightx = 0.0;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.EAST;
        c.insets = new Insets(0, 0, 0, 0);
        card.add(btn, c);

        return card;
    }

    private static final class ScrollableDaftarPanel extends JPanel implements Scrollable {
        ScrollableDaftarPanel() {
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
            return 72;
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
}
