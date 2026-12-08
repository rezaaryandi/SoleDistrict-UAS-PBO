package id.soledistrict.view.admin;

import id.soledistrict.driver.AdminDriver;
import id.soledistrict.model.DetailTransaksi;
import id.soledistrict.model.Invoice;
import id.soledistrict.model.StatusTransaksi;
import id.soledistrict.model.Transaksi;
import id.soledistrict.util.FormatUtil;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.EditorialIcons;
import id.soledistrict.view.components.EditorialTextField;
import id.soledistrict.view.components.InvoicePreviewDialog;
import id.soledistrict.view.components.SearchField;
import id.soledistrict.view.components.WrapLayout;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Modul transaksi dan riwayat transaksi admin (filter semua/menunggu/diterima/ditolak,
 * pencarian & tanggal, pratinjau detail lengkap, terima atomik + cetak invoice, dan tolak dengan alasan wajib).
 */
public class AdminTransaksiPanel extends JPanel {

    private final AdminDriver driver;
    private final Runnable onDataBerubah;

    private final JComboBox<String> cbStatus = new JComboBox<>(
            new String[] {"Semua", "Menunggu", "Diterima", "Ditolak"});
    private final SearchField tfCari = new SearchField("No. pesanan / pelanggan...", 16);
    private final EditorialTextField tfDari = new EditorialTextField("YYYY-MM-DD", 10);
    private final EditorialTextField tfSampai = new EditorialTextField("YYYY-MM-DD", 10);

    private final DefaultTableModel model;
    private final JTable tabel;
    private final JTextArea taDetail = new JTextArea();

    private final EditorialButton btnTerima = new EditorialButton("Terima Transaksi", EditorialButton.Gaya.PRIMARY);
    private final EditorialButton btnTolak = new EditorialButton("Tolak Transaksi", EditorialButton.Gaya.DANGER);
    private final EditorialButton btnInvoice = new EditorialButton("Lihat & Cetak Invoice", EditorialButton.Gaya.ACCENT);

    private List<Transaksi> tampilList = Collections.emptyList();
    private Transaksi terpilih;

    public AdminTransaksiPanel(AdminDriver driver, Runnable onDataBerubah) {
        this.driver = driver;
        this.onDataBerubah = onDataBerubah;

        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        btnTerima.setIcon(EditorialIcons.check(13, ThemeSoleDistrict.PURE_WHITE));
        btnTerima.setIconTextGap(6);
        btnTolak.setIcon(EditorialIcons.cross(12, ThemeSoleDistrict.PURE_WHITE));
        btnTolak.setIconTextGap(6);
        setBorder(BorderFactory.createEmptyBorder(20, 26, 26, 26));

        JPanel filterBar = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 4));
        filterBar.setOpaque(false);
        ThemeSoleDistrict.gayaCombo(cbStatus);
        cbStatus.setPreferredSize(new Dimension(118, 36));
        tfCari.setPreferredSize(new Dimension(180, 36));
        tfDari.setPreferredSize(new Dimension(104, 36));
        tfSampai.setPreferredSize(new Dimension(104, 36));
        tfCari.setToolTipText("No. pesanan / nama pelanggan / produk");
        tfDari.setToolTipText("Tanggal mulai (YYYY-MM-DD)");
        tfSampai.setToolTipText("Tanggal akhir (YYYY-MM-DD)");

        EditorialButton btnFilter = new EditorialButton("Terapkan", EditorialButton.Gaya.OUTLINE);
        EditorialButton btnReset = new EditorialButton("Reset", EditorialButton.Gaya.GHOST);
        btnFilter.addActionListener(e -> renderTabel());
        tfCari.addActionListener(e -> renderTabel());
        cbStatus.addActionListener(e -> renderTabel());
        btnReset.addActionListener(e -> {
            cbStatus.setSelectedIndex(0);
            tfCari.setText("");
            tfDari.setText("");
            tfSampai.setText("");
            renderTabel();
        });

        filterBar.add(new JLabel("Status:"));
        filterBar.add(cbStatus);
        filterBar.add(new JLabel("Cari:"));
        filterBar.add(tfCari);
        filterBar.add(new JLabel("Dari:"));
        filterBar.add(tfDari);
        filterBar.add(new JLabel("Sampai:"));
        filterBar.add(tfSampai);
        filterBar.add(btnFilter);
        filterBar.add(btnReset);

        model = new DefaultTableModel(
                new Object[] {"No. Pesanan", "Pelanggan", "Tanggal", "Metode", "Total", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(model);
        ThemeSoleDistrict.gayaTabel(tabel);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihBaris(tabel.getSelectedRow());
            }
        });

        CardPanel kiri = new CardPanel(new BorderLayout(), ThemeSoleDistrict.PURE_WHITE, 14);
        kiri.setPreferredSize(new Dimension(560, 500));
        kiri.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        kiri.add(ThemeSoleDistrict.bungkusScrollHalus(tabel), BorderLayout.CENTER);

        CardPanel kanan = new CardPanel(new BorderLayout(0, 12), ThemeSoleDistrict.PURE_WHITE, 14);
        kanan.setPreferredSize(new Dimension(420, 500));
        kanan.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel lDet = new JLabel("Detail & Keputusan Transaksi");
        lDet.setFont(ThemeSoleDistrict.fontHeading(15));

        taDetail.setEditable(false);
        taDetail.setLineWrap(true);
        taDetail.setWrapStyleWord(true);
        taDetail.setFont(ThemeSoleDistrict.fontMono(12));
        taDetail.setBackground(ThemeSoleDistrict.IVORY_MIST);
        taDetail.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        taDetail.setText("Pilih satu transaksi pada tabel di sebelah kiri untuk melihat rinciannya.");

        JPanel panelAksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelAksi.setOpaque(false);
        btnTerima.setEnabled(false);
        btnTolak.setEnabled(false);
        btnInvoice.setEnabled(false);

        btnTerima.addActionListener(e -> terimaTerpilih());
        btnTolak.addActionListener(e -> tolakTerpilih());
        btnInvoice.addActionListener(e -> bukaInvoiceTerpilih());

        panelAksi.add(btnTolak);
        panelAksi.add(btnTerima);
        panelAksi.add(btnInvoice);

        kanan.add(lDet, BorderLayout.NORTH);
        kanan.add(ThemeSoleDistrict.bungkusScrollHalus(taDetail), BorderLayout.CENTER);
        kanan.add(panelAksi, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, kiri, kanan);
        split.setResizeWeight(0.58);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setOpaque(false);

        add(filterBar, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
    }

    public void muatData() {
        renderTabel();
    }

    private void renderTabel() {
        StatusTransaksi filterStatus = null;
        int idx = cbStatus.getSelectedIndex();
        if (idx == 1) filterStatus = StatusTransaksi.MENUNGGU;
        else if (idx == 2) filterStatus = StatusTransaksi.DITERIMA;
        else if (idx == 3) filterStatus = StatusTransaksi.DITOLAK;

        LocalDate dari = parseDateNullable(tfDari.getText());
        LocalDate sampai = parseDateNullable(tfSampai.getText());

        tampilList = driver.filterTransaksi(filterStatus, tfCari.getText(), dari, sampai);
        model.setRowCount(0);
        for (Transaksi t : tampilList) {
            model.addRow(new Object[] {
                t.getNomorPesanan(),
                t.getNamaPenerimaSnapshot(),
                FormatUtil.waktu(t.getTanggalPesan()),
                t.getMetodePembayaran().name(),
                FormatUtil.rupiah(t.getTotal()),
                t.getStatus().getLabel()
            });
        }
        terpilih = null;
        perbaruiPanelDetail();
    }

    private void pilihBaris(int row) {
        if (row >= 0 && row < tampilList.size()) {
            terpilih = tampilList.get(row);
        } else {
            terpilih = null;
        }
        perbaruiPanelDetail();
    }

    private void perbaruiPanelDetail() {
        if (terpilih == null) {
            taDetail.setText("Pilih satu transaksi pada tabel di sebelah kiri untuk melihat rinciannya.");
            btnTerima.setEnabled(false);
            btnTolak.setEnabled(false);
            btnInvoice.setEnabled(false);
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Nomor Pesanan : ").append(terpilih.getNomorPesanan()).append("\n");
        sb.append("ID Transaksi  : ").append(terpilih.getId()).append("\n");
        sb.append("Status        : ").append(terpilih.getStatus().getLabel()).append("\n");
        sb.append("Tanggal Pesan : ").append(FormatUtil.waktu(terpilih.getTanggalPesan())).append("\n");
        if (terpilih.getTanggalDiputuskan() != null) {
            sb.append("Diputuskan    : ").append(FormatUtil.waktu(terpilih.getTanggalDiputuskan())).append("\n");
        }
        if (!terpilih.getAlasanPenolakan().isEmpty()) {
            sb.append("Alasan Tolak  : ").append(terpilih.getAlasanPenolakan()).append("\n");
        }
        sb.append("\nPENERIMA\n");
        sb.append("Nama    : ").append(terpilih.getNamaPenerimaSnapshot()).append("\n");
        sb.append("Telepon : ").append(terpilih.getTeleponSnapshot()).append("\n");
        sb.append("Alamat  : ").append(terpilih.getAlamatSnapshot()).append("\n");
        sb.append("\nITEM PESANAN\n");
        for (DetailTransaksi d : terpilih.getDaftarDetail()) {
            sb.append(String.format("- %s [%s] (%s)\n  %d x %s = %s\n",
                    d.getNamaBarangSnapshot(), d.getSkuSnapshot(), d.getLabelVarianSnapshot(),
                    d.getJumlah(), FormatUtil.rupiah(d.getHargaAkhirSnapshot()), FormatUtil.rupiah(d.getSubtotal())));
        }
        sb.append("\nBIAYA & PEMBAYARAN\n");
        sb.append("Subtotal Asli  : ").append(FormatUtil.rupiah(terpilih.getSubtotalAsli())).append("\n");
        sb.append("Diskon Produk  : -").append(FormatUtil.rupiah(terpilih.getDiskonProduk())).append("\n");
        sb.append("Diskon Voucher : -").append(FormatUtil.rupiah(terpilih.getDiskonVoucher())).append("\n");
        sb.append("Ongkir         : ").append(FormatUtil.rupiah(terpilih.getOngkir())).append("\n");
        sb.append("TOTAL          : ").append(FormatUtil.rupiah(terpilih.getTotal())).append("\n");
        sb.append("Metode         : ").append(terpilih.getMetodePembayaran().getLabel()).append("\n");
        if (terpilih.getPembayaran() != null) {
            sb.append("Referensi      : ").append(terpilih.getPembayaran().getReferensiSimulasi()).append("\n");
            sb.append("Status Bayar   : ").append(terpilih.getPembayaran().getStatusSimulasi()).append("\n");
        }

        taDetail.setText(sb.toString());
        taDetail.setCaretPosition(0);

        boolean menunggu = terpilih.getStatus() == StatusTransaksi.MENUNGGU;
        boolean diterima = terpilih.getStatus() == StatusTransaksi.DITERIMA;
        btnTerima.setEnabled(menunggu);
        btnTolak.setEnabled(menunggu);
        btnInvoice.setEnabled(diterima);
    }

    private void terimaTerpilih() {
        if (terpilih == null || terpilih.getStatus() != StatusTransaksi.MENUNGGU) {
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Terima transaksi " + terpilih.getNomorPesanan() + "?\n"
                        + "Stok fisik & reservasi akan dikurangi secara atomik dan 1 invoice resmi akan diterbitkan.",
                "Konfirmasi Terima Transaksi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Invoice invoice = driver.terimaTransaksi(terpilih.getId());
            onDataBerubah.run();
            Window owner = SwingUtilities.getWindowAncestor(this);
            new InvoicePreviewDialog(owner, invoice, driver.getKonteks().getPencetakInvoice()).setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menerima Transaksi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tolakTerpilih() {
        if (terpilih == null || terpilih.getStatus() != StatusTransaksi.MENUNGGU) {
            return;
        }
        String alasan = JOptionPane.showInputDialog(this,
                "Masukkan alasan penolakan untuk pesanan " + terpilih.getNomorPesanan()
                        + " (wajib, minimal 5 karakter).\nReservasi stok akan dilepaskan otomatis:",
                "Tolak Transaksi", JOptionPane.WARNING_MESSAGE);
        if (alasan == null) {
            return;
        }
        try {
            driver.tolakTransaksi(terpilih.getId(), alasan);
            onDataBerubah.run();
            JOptionPane.showMessageDialog(this, "Transaksi ditolak dan reservasi stok telah dilepaskan.",
                    "Transaksi Ditolak", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menolak Transaksi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void bukaInvoiceTerpilih() {
        if (terpilih == null) {
            return;
        }
        try {
            Optional<Invoice> opt = driver.lihatInvoice(terpilih.getId());
            if (opt.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Invoice tidak ditemukan.", "Invoice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Window owner = SwingUtilities.getWindowAncestor(this);
            new InvoicePreviewDialog(owner, opt.get(), driver.getKonteks().getPencetakInvoice()).setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invoice", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static LocalDate parseDateNullable(String teks) {
        if (teks == null || teks.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(teks.trim());
        } catch (Exception ex) {
            return null;
        }
    }
}
