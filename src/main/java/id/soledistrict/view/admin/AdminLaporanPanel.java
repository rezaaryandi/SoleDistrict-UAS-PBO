package id.soledistrict.view.admin;

import id.soledistrict.driver.AdminDriver;
import id.soledistrict.model.LaporanPenjualan;
import id.soledistrict.util.FormatUtil;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.EditorialTextField;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Modul laporan penjualan dan produk terlaris admin berdasarkan periode tanggal penerimaan
 * transaksi yang berstatus DITERIMA.
 */
public class AdminLaporanPanel extends JPanel {

    private final AdminDriver driver;

    private final EditorialTextField tfMulai = new EditorialTextField("YYYY-MM-DD", 11);
    private final EditorialTextField tfAkhir = new EditorialTextField("YYYY-MM-DD", 11);
    private final JLabel valNilai = new JLabel("Rp0");
    private final JLabel valTrx = new JLabel("0");
    private final JLabel valUnit = new JLabel("0 pasang");

    private final AdminDashboardPanel.GrafikBatangPanel grafik = new AdminDashboardPanel.GrafikBatangPanel();
    private final DefaultTableModel modelRanking;
    private final DefaultTableModel modelKategori;

    public AdminLaporanPanel(AdminDriver driver) {
        this.driver = driver;

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 26, 28, 26));

        // Filter periode
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        bar.setAlignmentX(LEFT_ALIGNMENT);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        tfMulai.setPreferredSize(new Dimension(122, 36));
        tfAkhir.setPreferredSize(new Dimension(122, 36));
        tfMulai.setText(LocalDate.now().minusDays(6).toString());
        tfAkhir.setText(LocalDate.now().toString());

        EditorialButton btnHitung = new EditorialButton("Tampilkan Laporan", EditorialButton.Gaya.PRIMARY);
        EditorialButton btn7Hari = new EditorialButton("7 Hari", EditorialButton.Gaya.OUTLINE);
        EditorialButton btn30Hari = new EditorialButton("30 Hari", EditorialButton.Gaya.OUTLINE);

        btnHitung.addActionListener(e -> hitungLaporan());
        btn7Hari.addActionListener(e -> {
            tfMulai.setText(LocalDate.now().minusDays(6).toString());
            tfAkhir.setText(LocalDate.now().toString());
            hitungLaporan();
        });
        btn30Hari.addActionListener(e -> {
            tfMulai.setText(LocalDate.now().minusDays(29).toString());
            tfAkhir.setText(LocalDate.now().toString());
            hitungLaporan();
        });

        bar.add(new JLabel("Periode Mulai (YYYY-MM-DD):"));
        bar.add(tfMulai);
        bar.add(new JLabel("Sampai:"));
        bar.add(tfAkhir);
        bar.add(btnHitung);
        bar.add(btn7Hari);
        bar.add(btn30Hari);

        add(bar);
        add(Box.createVerticalStrut(14));

        // 3 Metrik utama
        JPanel metrik = new JPanel(new GridLayout(1, 3, 16, 0));
        metrik.setOpaque(false);
        metrik.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
        metrik.setAlignmentX(LEFT_ALIGNMENT);
        metrik.add(kartuMetrik("Total Nilai Transaksi Diterima", valNilai));
        metrik.add(kartuMetrik("Jumlah Transaksi Diterima", valTrx));
        metrik.add(kartuMetrik("Total Unit Terjual", valUnit));
        add(metrik);
        add(Box.createVerticalStrut(16));

        // Grafik
        CardPanel kartuGrafik = new CardPanel(new BorderLayout(0, 8), ThemeSoleDistrict.PURE_WHITE, 14);
        kartuGrafik.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        kartuGrafik.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        kartuGrafik.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lG = new JLabel("Tren Nilai Transaksi Diterima per Hari");
        lG.setFont(ThemeSoleDistrict.fontHeading(15));
        kartuGrafik.add(lG, BorderLayout.NORTH);
        kartuGrafik.add(grafik, BorderLayout.CENTER);
        add(kartuGrafik);
        add(Box.createVerticalStrut(16));

        // Ranking produk & penjualan kategori
        JPanel bawah = new JPanel(new GridLayout(1, 2, 16, 0));
        bawah.setOpaque(false);
        bawah.setAlignmentX(LEFT_ALIGNMENT);

        modelRanking = new DefaultTableModel(new Object[] {"Peringkat", "Produk", "Kategori", "Unit Terjual", "Nilai"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblRank = new JTable(modelRanking);
        ThemeSoleDistrict.gayaTabel(tblRank);
        CardPanel cRank = new CardPanel(new BorderLayout(0, 8), ThemeSoleDistrict.PURE_WHITE, 14);
        cRank.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel lR = new JLabel("Ranking Produk Terlaris (Berdasarkan Unit Terjual)");
        lR.setFont(ThemeSoleDistrict.fontHeading(14));
        cRank.add(lR, BorderLayout.NORTH);
        cRank.add(ThemeSoleDistrict.bungkusScrollHalus(tblRank), BorderLayout.CENTER);

        modelKategori = new DefaultTableModel(new Object[] {"Kategori", "Total Nilai Produk Terjual"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblKat = new JTable(modelKategori);
        ThemeSoleDistrict.gayaTabel(tblKat);
        CardPanel cKat = new CardPanel(new BorderLayout(0, 8), ThemeSoleDistrict.PURE_WHITE, 14);
        cKat.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel lK = new JLabel("Ringkasan Penjualan per Kategori");
        lK.setFont(ThemeSoleDistrict.fontHeading(14));
        cKat.add(lK, BorderLayout.NORTH);
        cKat.add(ThemeSoleDistrict.bungkusScrollHalus(tblKat), BorderLayout.CENTER);

        bawah.add(cRank);
        bawah.add(cKat);
        add(bawah);
    }

    private JPanel kartuMetrik(String label, JLabel nilai) {
        CardPanel c = new CardPanel(new BorderLayout(0, 6), ThemeSoleDistrict.PURE_WHITE, 14);
        c.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel l = new JLabel(label);
        l.setFont(ThemeSoleDistrict.fontBodyBold(12));
        l.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        nilai.setFont(ThemeSoleDistrict.fontHeading(22));
        nilai.setForeground(ThemeSoleDistrict.BURNT_ORANGE);
        c.add(l, BorderLayout.NORTH);
        c.add(nilai, BorderLayout.CENTER);
        return c;
    }

    public void hitungLaporan() {
        try {
            LocalDate mulai = LocalDate.parse(tfMulai.getText().trim());
            LocalDate akhir = LocalDate.parse(tfAkhir.getText().trim());
            LaporanPenjualan lap = driver.lihatLaporan(mulai, akhir);

            valNilai.setText(FormatUtil.rupiah(lap.getTotalNilaiTransaksiDiterima()));
            valTrx.setText(String.valueOf(lap.getJumlahTransaksiDiterima()));
            valUnit.setText(lap.getTotalUnitTerjual() + " pasang");
            grafik.setData(lap.getPenjualanPerHari());

            modelRanking.setRowCount(0);
            int rank = 1;
            for (LaporanPenjualan.ItemRankingProduk item : lap.getRankingProduk()) {
                modelRanking.addRow(new Object[] {
                    "#" + rank++, item.getNamaBarang(), item.getKategori(),
                    item.getUnitTerjual() + " psg", FormatUtil.rupiah(item.getNilaiTransaksi())
                });
            }
            if (modelRanking.getRowCount() == 0) {
                modelRanking.addRow(new Object[] {"-", "Belum ada penjualan diterima pada periode ini", "-", "-", "-"});
            }

            modelKategori.setRowCount(0);
            for (Map.Entry<String, Long> e : lap.getPenjualanPerKategori().entrySet()) {
                modelKategori.addRow(new Object[] {e.getKey(), FormatUtil.rupiah(e.getValue())});
            }
            if (modelKategori.getRowCount() == 0) {
                modelKategori.addRow(new Object[] {"Belum ada data kategori", "-"});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD (contoh: 2026-12-07).",
                    "Format Tanggal", JOptionPane.WARNING_MESSAGE);
        }
    }
}
