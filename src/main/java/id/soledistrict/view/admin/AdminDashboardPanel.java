package id.soledistrict.view.admin;

import id.soledistrict.model.Barang;
import id.soledistrict.model.LaporanPenjualan;
import id.soledistrict.model.Notifikasi;
import id.soledistrict.model.StatusTransaksi;
import id.soledistrict.model.Transaksi;
import id.soledistrict.util.FormatUtil;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Dashboard statistik admin: 4 metrik aktual, grafik batang penjualan 7 hari berbasis Graphics2D,
 * ranking produk terlaris, transaksi terbaru, dan ringkasan notifikasi stok menipis.
 */
public class AdminDashboardPanel extends JPanel {

    private final Runnable onKeTransaksi;
    private final Runnable onKeInventaris;

    private final JLabel valNilaiDiterima = new JLabel("Rp0");
    private final JLabel valJumlahTransaksi = new JLabel("0");
    private final JLabel valProdukAktif = new JLabel("0");
    private final JLabel valMenunggu = new JLabel("0");

    private final GrafikBatangPanel grafik7Hari = new GrafikBatangPanel();
    private final DefaultTableModel modelTerlaris;
    private final DefaultTableModel modelTransaksiBaru;
    private final JPanel panelNotifRingkas = new JPanel();

    public AdminDashboardPanel(Runnable onKeTransaksi, Runnable onKeInventaris) {
        this.onKeTransaksi = onKeTransaksi;
        this.onKeInventaris = onKeInventaris;

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 26, 28, 26));

        JPanel gridStat = new JPanel(new GridLayout(1, 4, 16, 0));
        gridStat.setOpaque(false);
        gridStat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        gridStat.setAlignmentX(LEFT_ALIGNMENT);

        gridStat.add(buatKartuStat("Nilai Transaksi Diterima (7 Hr)", valNilaiDiterima, ThemeSoleDistrict.BURNT_ORANGE));
        gridStat.add(buatKartuStat("Transaksi Diterima (7 Hr)", valJumlahTransaksi, ThemeSoleDistrict.SOFT_BLACK));
        gridStat.add(buatKartuStat("Produk Aktif di Katalog", valProdukAktif, ThemeSoleDistrict.STATUS_SUCCESS_FG));
        gridStat.add(buatKartuStat("Pesanan Menunggu", valMenunggu, ThemeSoleDistrict.STATUS_WARNING_FG));

        add(gridStat);
        add(Box.createVerticalStrut(18));

        // Baris tengah: Grafik 7 hari + Notifikasi stok
        JPanel barisTengah = new JPanel(new GridLayout(1, 2, 18, 0));
        barisTengah.setOpaque(false);
        barisTengah.setPreferredSize(new Dimension(900, 285));
        barisTengah.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        barisTengah.setAlignmentX(LEFT_ALIGNMENT);

        CardPanel kartuGrafik = new CardPanel(new BorderLayout(0, 8), ThemeSoleDistrict.PURE_WHITE, 14);
        kartuGrafik.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel lGraf = new JLabel("Grafik Nilai Transaksi Diterima (7 Hari Terakhir)");
        lGraf.setFont(ThemeSoleDistrict.fontHeading(15));
        kartuGrafik.add(lGraf, BorderLayout.NORTH);
        kartuGrafik.add(grafik7Hari, BorderLayout.CENTER);

        CardPanel kartuNotif = new CardPanel(new BorderLayout(0, 10), ThemeSoleDistrict.PURE_WHITE, 14);
        kartuNotif.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JPanel hNotif = new JPanel(new BorderLayout());
        hNotif.setOpaque(false);
        JLabel lNotif = new JLabel("Peringatan Stok & Antrean");
        lNotif.setFont(ThemeSoleDistrict.fontHeading(15));
        EditorialButton btnInv = new EditorialButton("Buka Inventaris", EditorialButton.Gaya.OUTLINE);
        btnInv.addActionListener(e -> onKeInventaris.run());
        hNotif.add(lNotif, BorderLayout.WEST);
        hNotif.add(btnInv, BorderLayout.EAST);

        panelNotifRingkas.setOpaque(false);
        panelNotifRingkas.setLayout(new BoxLayout(panelNotifRingkas, BoxLayout.Y_AXIS));
        JScrollPane spNotif = ThemeSoleDistrict.bungkusScrollHalus(panelNotifRingkas);
        spNotif.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        kartuNotif.add(hNotif, BorderLayout.NORTH);
        kartuNotif.add(spNotif, BorderLayout.CENTER);

        barisTengah.add(kartuGrafik);
        barisTengah.add(kartuNotif);
        add(barisTengah);
        add(Box.createVerticalStrut(18));

        // Baris bawah: Produk terlaris + Transaksi terbaru
        JPanel barisBawah = new JPanel(new GridLayout(1, 2, 18, 0));
        barisBawah.setOpaque(false);
        barisBawah.setPreferredSize(new Dimension(900, 260));
        barisBawah.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        barisBawah.setAlignmentX(LEFT_ALIGNMENT);

        modelTerlaris = new DefaultTableModel(new Object[] {"Produk", "Kategori", "Unit Terjual", "Nilai"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblTerlaris = new JTable(modelTerlaris);
        ThemeSoleDistrict.gayaTabel(tblTerlaris);
        CardPanel kartuTerlaris = new CardPanel(new BorderLayout(0, 8), ThemeSoleDistrict.PURE_WHITE, 14);
        kartuTerlaris.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel lTer = new JLabel("Produk Terlaris (Data Aktual)");
        lTer.setFont(ThemeSoleDistrict.fontHeading(15));
        kartuTerlaris.add(lTer, BorderLayout.NORTH);
        kartuTerlaris.add(ThemeSoleDistrict.bungkusScrollHalus(tblTerlaris), BorderLayout.CENTER);

        modelTransaksiBaru = new DefaultTableModel(new Object[] {"No. Pesanan", "Pelanggan", "Total", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblTrx = new JTable(modelTransaksiBaru);
        ThemeSoleDistrict.gayaTabel(tblTrx);
        CardPanel kartuTrx = new CardPanel(new BorderLayout(0, 8), ThemeSoleDistrict.PURE_WHITE, 14);
        kartuTrx.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JPanel hTrx = new JPanel(new BorderLayout());
        hTrx.setOpaque(false);
        JLabel lTrx = new JLabel("Transaksi Terbaru");
        lTrx.setFont(ThemeSoleDistrict.fontHeading(15));
        EditorialButton btnTrx = new EditorialButton("Kelola Transaksi", EditorialButton.Gaya.OUTLINE);
        btnTrx.addActionListener(e -> onKeTransaksi.run());
        hTrx.add(lTrx, BorderLayout.WEST);
        hTrx.add(btnTrx, BorderLayout.EAST);
        kartuTrx.add(hTrx, BorderLayout.NORTH);
        kartuTrx.add(ThemeSoleDistrict.bungkusScrollHalus(tblTrx), BorderLayout.CENTER);

        barisBawah.add(kartuTerlaris);
        barisBawah.add(kartuTrx);
        add(barisBawah);
    }

    private JPanel buatKartuStat(String label, JLabel nilai, Color aksen) {
        CardPanel card = new CardPanel(new BorderLayout(0, 8), ThemeSoleDistrict.PURE_WHITE, 14);
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel l = new JLabel(label);
        l.setFont(ThemeSoleDistrict.fontBodyBold(12));
        l.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        nilai.setFont(ThemeSoleDistrict.fontHeading(22));
        nilai.setForeground(aksen);
        card.add(l, BorderLayout.NORTH);
        card.add(nilai, BorderLayout.CENTER);
        return card;
    }

    public void muatData(List<Barang> semuaBarang, List<Transaksi> semuaTransaksi,
                         LaporanPenjualan laporan7Hari, List<Notifikasi> notifikasi) {
        valNilaiDiterima.setText(FormatUtil.rupiah(laporan7Hari.getTotalNilaiTransaksiDiterima()));
        valJumlahTransaksi.setText(String.valueOf(laporan7Hari.getJumlahTransaksiDiterima()));
        long produkAktif = semuaBarang.stream().filter(Barang::isAktif).count();
        valProdukAktif.setText(String.valueOf(produkAktif));
        long menunggu = semuaTransaksi.stream().filter(t -> t.getStatus() == StatusTransaksi.MENUNGGU).count();
        valMenunggu.setText(String.valueOf(menunggu));

        grafik7Hari.setData(laporan7Hari.getPenjualanPerHari());

        modelTerlaris.setRowCount(0);
        for (LaporanPenjualan.ItemRankingProduk r : laporan7Hari.getRankingProduk()) {
            modelTerlaris.addRow(new Object[] {
                r.getNamaBarang(), r.getKategori(), r.getUnitTerjual() + " psg", FormatUtil.rupiah(r.getNilaiTransaksi())
            });
        }
        if (modelTerlaris.getRowCount() == 0) {
            modelTerlaris.addRow(new Object[] {"Belum ada transaksi diterima", "-", "-", "-"});
        }

        modelTransaksiBaru.setRowCount(0);
        semuaTransaksi.stream().limit(6).forEach(t -> modelTransaksiBaru.addRow(new Object[] {
            t.getNomorPesanan(), t.getNamaPenerimaSnapshot(), FormatUtil.rupiah(t.getTotal()), t.getStatus().getLabel()
        }));
        if (modelTransaksiBaru.getRowCount() == 0) {
            modelTransaksiBaru.addRow(new Object[] {"Belum ada transaksi", "-", "-", "-"});
        }

        panelNotifRingkas.removeAll();
        if (notifikasi.isEmpty()) {
            JLabel aman = new JLabel("Semua stok aman dan tidak ada antrean menunggu.");
            aman.setFont(ThemeSoleDistrict.fontBody(13));
            aman.setForeground(ThemeSoleDistrict.STATUS_SUCCESS_FG);
            panelNotifRingkas.add(aman);
        } else {
            notifikasi.stream().limit(7).forEach(n -> {
                String penuh = "[" + n.getTipe().getLabel() + "] " + n.getJudul() + "  •  " + n.getPesan();
                String ringkas = penuh.length() > 68 ? penuh.substring(0, 65) + "..." : penuh;
                JLabel item = new JLabel(ringkas);
                item.setFont(ThemeSoleDistrict.fontBody(12));
                item.setToolTipText(penuh);
                item.setForeground(n.getTipe() == Notifikasi.Tipe.STOK_HABIS
                        ? ThemeSoleDistrict.STATUS_DANGER_FG
                        : ThemeSoleDistrict.SOFT_BLACK);
                item.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
                panelNotifRingkas.add(item);
            });
        }

        revalidate();
        repaint();
    }

    /**
     * Komponen grafik batang kustom berbasis {@link Graphics2D} dengan warna Earth Taupe dan Burnt Orange.
     */
    public static class GrafikBatangPanel extends JPanel {
        private Map<LocalDate, Long> data = Collections.emptyMap();
        private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM");

        public GrafikBatangPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(420, 210));
        }

        public void setData(Map<LocalDate, Long> data) {
            this.data = data == null ? Collections.emptyMap() : data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int padL = 24, padR = 16, padT = 24, padB = 34;

            if (data.isEmpty()) {
                g2.setFont(ThemeSoleDistrict.fontBody(13));
                g2.setColor(ThemeSoleDistrict.MUTED_BROWN);
                g2.drawString("Belum ada data penjualan pada periode ini.", padL, h / 2);
                g2.dispose();
                return;
            }

            long max = data.values().stream().mapToLong(Long::longValue).max().orElse(0L);
            if (max <= 0) {
                max = 1L;
            }

            // Garis dasar
            int baseY = h - padB;
            g2.setColor(ThemeSoleDistrict.BORDER_HALUS);
            g2.drawLine(padL, baseY, w - padR, baseY);

            int n = data.size();
            int slotW = Math.max(24, (w - padL - padR) / Math.max(1, n));
            int barW = Math.min(44, Math.max(14, slotW - 14));
            int availH = Math.max(20, baseY - padT);

            int idx = 0;
            g2.setFont(ThemeSoleDistrict.fontBody(10));
            for (Map.Entry<LocalDate, Long> entry : data.entrySet()) {
                long val = entry.getValue();
                int barH = val == 0 ? 4 : Math.max(8, (int) ((val * availH) / max));
                int x = padL + idx * slotW + (slotW - barW) / 2;
                int y = baseY - barH;

                g2.setColor(val > 0 ? ThemeSoleDistrict.BURNT_ORANGE : ThemeSoleDistrict.SOFT_SAND);
                g2.fillRoundRect(x, y, barW, barH, 8, 8);

                g2.setColor(ThemeSoleDistrict.MUTED_BROWN);
                String tgl = entry.getKey().format(FMT);
                g2.drawString(tgl, x + Math.max(0, (barW - 28) / 2), baseY + 16);

                if (val > 0) {
                    String ringkas = val >= 1_000_000L
                            ? String.format("%.1fjt", val / 1_000_000.0)
                            : (val / 1000) + "rb";
                    g2.setColor(ThemeSoleDistrict.SOFT_BLACK);
                    g2.drawString(ringkas, x, Math.max(12, y - 5));
                }
                idx++;
            }
            g2.dispose();
        }
    }
}
