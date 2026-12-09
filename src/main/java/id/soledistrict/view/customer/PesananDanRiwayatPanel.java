package id.soledistrict.view.customer;

import id.soledistrict.driver.CustomerDriver;
import id.soledistrict.model.DetailTransaksi;
import id.soledistrict.model.Invoice;
import id.soledistrict.model.StatusTransaksi;
import id.soledistrict.model.Transaksi;
import id.soledistrict.util.FormatUtil;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.EditorialTabPane;
import id.soledistrict.view.components.InvoicePreviewDialog;
import id.soledistrict.view.components.SearchField;
import id.soledistrict.view.components.StatusBadge;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Halaman Pesanan Saya dan Riwayat Belanja pelanggan dengan tab Menunggu, Diterima (Riwayat),
 * dan Ditolak, dilengkapi detail transaksi snapshot serta pratinjau/cetak ulang invoice.
 */
public class PesananDanRiwayatPanel extends JPanel {

    private final CustomerDriver driver;
    private final SearchField tfCari = new SearchField("Cari no. pesanan / sepatu...", 20);
    private final EditorialTabPane tabs = new EditorialTabPane();
    private final JPanel panelSemua = buatContainerDaftar();
    private final JPanel panelMenunggu = buatContainerDaftar();
    private final JPanel panelDiterima = buatContainerDaftar();
    private final JPanel panelDitolak = buatContainerDaftar();

    private List<Transaksi> daftarTransaksi = Collections.emptyList();

    public PesananDanRiwayatPanel(CustomerDriver driver) {
        this.driver = driver;

        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(24, 36, 28, 36));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel judul = new JLabel("Pesanan Saya & Riwayat Belanja");
        judul.setFont(ThemeSoleDistrict.fontHeading(22));
        judul.setForeground(ThemeSoleDistrict.SOFT_BLACK);

        JPanel cariPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        cariPanel.setOpaque(false);
        tfCari.setPreferredSize(new Dimension(230, 34));
        tfCari.setToolTipText("Cari nomor pesanan atau nama sepatu");
        EditorialButton btnCari = new EditorialButton("Cari", EditorialButton.Gaya.OUTLINE);
        btnCari.addActionListener(e -> renderTab());
        tfCari.addActionListener(e -> renderTab());
        cariPanel.add(tfCari);
        cariPanel.add(btnCari);

        header.add(judul, BorderLayout.WEST);
        header.add(cariPanel, BorderLayout.EAST);

        tabs.addTab("Semua Pesanan", ThemeSoleDistrict.bungkusScrollHalus(panelSemua));
        tabs.addTab("Menunggu", ThemeSoleDistrict.bungkusScrollHalus(panelMenunggu));
        tabs.addTab("Diterima (Riwayat)", ThemeSoleDistrict.bungkusScrollHalus(panelDiterima));
        tabs.addTab("Ditolak", ThemeSoleDistrict.bungkusScrollHalus(panelDitolak));

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private static JPanel buatContainerDaftar() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(14, 4, 14, 4));
        return p;
    }

    public void pilihTabRiwayat() {
        tabs.setSelectedIndex(2);
    }

    public void muatData(List<Transaksi> daftar) {
        this.daftarTransaksi = daftar == null ? Collections.emptyList() : daftar;
        renderTab();
    }

    private void renderTab() {
        String q = tfCari.getText() == null ? "" : tfCari.getText().trim().toLowerCase();
        List<Transaksi> terfilter = daftarTransaksi.stream()
                .filter(t -> q.isEmpty()
                        || t.getNomorPesanan().toLowerCase().contains(q)
                        || t.getDaftarDetail().stream().anyMatch(d -> d.getNamaBarangSnapshot().toLowerCase().contains(q)))
                .collect(Collectors.toList());

        isiPanel(panelSemua, terfilter, "Belum ada pesanan pada akun ini.");
        isiPanel(panelMenunggu,
                terfilter.stream().filter(t -> t.getStatus() == StatusTransaksi.MENUNGGU).collect(Collectors.toList()),
                "Tidak ada pesanan yang sedang menunggu konfirmasi admin.");
        isiPanel(panelDiterima,
                terfilter.stream().filter(t -> t.getStatus() == StatusTransaksi.DITERIMA).collect(Collectors.toList()),
                "Belum ada transaksi diterima. Transaksi yang diterima admin akan masuk ke riwayat belanja di sini.");
        isiPanel(panelDitolak,
                terfilter.stream().filter(t -> t.getStatus() == StatusTransaksi.DITOLAK).collect(Collectors.toList()),
                "Tidak ada pesanan yang ditolak.");

        revalidate();
        repaint();
    }

    private void isiPanel(JPanel target, List<Transaksi> items, String pesanKosong) {
        target.removeAll();
        if (items.isEmpty()) {
            CardPanel empty = new CardPanel(new BorderLayout(), ThemeSoleDistrict.PURE_WHITE, 14);
            empty.setBorder(BorderFactory.createEmptyBorder(30, 24, 30, 24));
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
            JLabel l = new JLabel(pesanKosong, JLabel.CENTER);
            l.setFont(ThemeSoleDistrict.fontBody(13));
            l.setForeground(ThemeSoleDistrict.MUTED_BROWN);
            empty.add(l, BorderLayout.CENTER);
            target.add(empty);
            return;
        }
        for (Transaksi trx : items) {
            target.add(buatKartuTransaksi(trx));
            target.add(Box.createVerticalStrut(12));
        }
    }

    private JPanel buatKartuTransaksi(Transaksi trx) {
        CardPanel card = new CardPanel(new BorderLayout(0, 10), ThemeSoleDistrict.PURE_WHITE, 14);
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 195));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        JLabel lNo = new JLabel(trx.getNomorPesanan() + "  •  " + FormatUtil.waktu(trx.getTanggalPesan()));
        lNo.setFont(ThemeSoleDistrict.fontBodyBold(13));

        StatusBadge badge = trx.getStatus() == StatusTransaksi.DITERIMA
                ? StatusBadge.sukses(trx.getStatus().getLabel())
                : (trx.getStatus() == StatusTransaksi.DITOLAK
                        ? StatusBadge.bahaya(trx.getStatus().getLabel())
                        : StatusBadge.menunggu(trx.getStatus().getLabel()));
        atas.add(lNo, BorderLayout.WEST);
        atas.add(badge, BorderLayout.EAST);

        StringBuilder ringkasanItem = new StringBuilder("<html>");
        for (DetailTransaksi d : trx.getDaftarDetail()) {
            ringkasanItem.append("<b>").append(d.getNamaBarangSnapshot()).append("</b> (")
                    .append(d.getLabelVarianSnapshot()).append(") × ").append(d.getJumlah()).append("<br>");
        }
        if (trx.getStatus() == StatusTransaksi.DITOLAK && !trx.getAlasanPenolakan().isEmpty()) {
            ringkasanItem.append("<span style='color:#A6261E;'><b>Alasan Penolakan:</b> ")
                    .append(trx.getAlasanPenolakan()).append("</span>");
        }
        ringkasanItem.append("</html>");

        JLabel lDetail = new JLabel(ringkasanItem.toString());
        lDetail.setFont(ThemeSoleDistrict.fontBody(13));
        lDetail.setForeground(ThemeSoleDistrict.MUTED_BROWN);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        JLabel lTotal = new JLabel("Total: " + FormatUtil.rupiah(trx.getTotal())
                + "  (" + trx.getMetodePembayaran().getLabel() + ")");
        lTotal.setFont(ThemeSoleDistrict.fontBodyBold(14));
        lTotal.setForeground(ThemeSoleDistrict.BURNT_ORANGE);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);

        EditorialButton btnDetail = new EditorialButton("Lihat Detail", EditorialButton.Gaya.OUTLINE);
        btnDetail.addActionListener(e -> tampilkanDialogDetail(trx));
        tombol.add(btnDetail);

        if (trx.getStatus() == StatusTransaksi.DITERIMA) {
            EditorialButton btnInvoice = new EditorialButton("Lihat & Cetak Invoice", EditorialButton.Gaya.PRIMARY);
            btnInvoice.addActionListener(e -> bukaInvoice(trx));
            tombol.add(btnInvoice);
        }

        bawah.add(lTotal, BorderLayout.WEST);
        bawah.add(tombol, BorderLayout.EAST);

        card.add(atas, BorderLayout.NORTH);
        card.add(lDetail, BorderLayout.CENTER);
        card.add(bawah, BorderLayout.SOUTH);
        return card;
    }

    private void tampilkanDialogDetail(Transaksi trx) {
        StringBuilder sb = new StringBuilder();
        sb.append("Nomor Pesanan   : ").append(trx.getNomorPesanan()).append("\n");
        sb.append("Tanggal Pesan   : ").append(FormatUtil.waktu(trx.getTanggalPesan())).append("\n");
        sb.append("Status          : ").append(trx.getStatus().getLabel()).append("\n");
        if (trx.getTanggalDiputuskan() != null) {
            sb.append("Diputuskan Pada : ").append(FormatUtil.waktu(trx.getTanggalDiputuskan())).append("\n");
        }
        if (!trx.getAlasanPenolakan().isEmpty()) {
            sb.append("Alasan Ditolak  : ").append(trx.getAlasanPenolakan()).append("\n");
        }
        sb.append("\nPENERIMA & PENGIRIMAN\n");
        sb.append("Nama    : ").append(trx.getNamaPenerimaSnapshot()).append("\n");
        sb.append("Telepon : ").append(trx.getTeleponSnapshot()).append("\n");
        sb.append("Alamat  : ").append(trx.getAlamatSnapshot()).append("\n\n");
        sb.append("ITEM PESANAN (SNAPSHOT)\n");
        for (DetailTransaksi d : trx.getDaftarDetail()) {
            sb.append(String.format("- %s [%s] | %s | %d x %s = %s\n",
                    d.getNamaBarangSnapshot(), d.getSkuSnapshot(), d.getLabelVarianSnapshot(),
                    d.getJumlah(), FormatUtil.rupiah(d.getHargaAkhirSnapshot()), FormatUtil.rupiah(d.getSubtotal())));
        }
        sb.append("\nRINCIAN BIAYA\n");
        sb.append("Subtotal Asli   : ").append(FormatUtil.rupiah(trx.getSubtotalAsli())).append("\n");
        sb.append("Diskon Produk   : -").append(FormatUtil.rupiah(trx.getDiskonProduk())).append("\n");
        sb.append("Diskon Voucher  : -").append(FormatUtil.rupiah(trx.getDiskonVoucher()));
        if (!trx.getKodeVoucher().isEmpty()) {
            sb.append(" (").append(trx.getKodeVoucher()).append(")");
        }
        sb.append("\n");
        sb.append("Ongkir Simulasi : ").append(FormatUtil.rupiah(trx.getOngkir())).append("\n");
        sb.append("TOTAL           : ").append(FormatUtil.rupiah(trx.getTotal())).append("\n\n");
        sb.append("PEMBAYARAN\n");
        sb.append("Metode          : ").append(trx.getMetodePembayaran().getLabel()).append("\n");
        if (trx.getPembayaran() != null) {
            sb.append("Referensi       : ").append(trx.getPembayaran().getReferensiSimulasi()).append("\n");
            sb.append("Status Simulasi : ").append(trx.getPembayaran().getStatusSimulasi()).append("\n");
        }

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(ThemeSoleDistrict.fontMono(12));
        area.setBackground(ThemeSoleDistrict.PURE_WHITE);
        area.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(560, 400));
        JOptionPane.showMessageDialog(this, sp, "Detail Pesanan — " + trx.getNomorPesanan(),
                JOptionPane.PLAIN_MESSAGE);
    }

    private void bukaInvoice(Transaksi trx) {
        try {
            Optional<Invoice> opt = driver.lihatInvoice(trx.getId());
            if (opt.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Invoice untuk pesanan ini belum tersedia.",
                        "Invoice", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Window owner = SwingUtilities.getWindowAncestor(this);
            new InvoicePreviewDialog(owner, opt.get(), driver.getKonteks().getPencetakInvoice()).setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Memuat Invoice", JOptionPane.ERROR_MESSAGE);
        }
    }
}
