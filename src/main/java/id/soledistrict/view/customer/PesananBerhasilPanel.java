package id.soledistrict.view.customer;

import id.soledistrict.model.Transaksi;
import id.soledistrict.util.FormatUtil;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.EditorialIcons;
import id.soledistrict.view.components.EditorialParagraph;
import id.soledistrict.view.components.StatusBadge;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Halaman konfirmasi setelah pesanan berhasil dibuat (status MENUNGGU konfirmasi admin,
 * bukan pembayaran lunas otomatis).
 */
public class PesananBerhasilPanel extends JPanel {

    private final JLabel lblNomor = new JLabel("-");
    private final JLabel lblTotal = new JLabel("Rp0");
    private final JLabel lblMetode = new JLabel("-");
    private final EditorialParagraph lblInstruksi = new EditorialParagraph(
            "-", ThemeSoleDistrict.fontBody(12), ThemeSoleDistrict.MUTED_BROWN, 456);

    public PesananBerhasilPanel(Runnable onLihatPesanan, Runnable onKembaliKatalog) {
        setOpaque(false);
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        CardPanel card = new CardPanel(new BorderLayout(0, 20), ThemeSoleDistrict.PURE_WHITE, 18);
        card.setPreferredSize(new Dimension(580, 500));
        card.setBorder(BorderFactory.createEmptyBorder(32, 36, 30, 36));

        JPanel konten = new JPanel(new GridBagLayout());
        konten.setOpaque(false);

        JLabel icon = new JLabel(
                EditorialIcons.checkCircle(56, ThemeSoleDistrict.STATUS_SUCCESS_FG, ThemeSoleDistrict.PURE_WHITE),
                JLabel.CENTER);

        JLabel judul = new JLabel("Pesanan Berhasil Dibuat", JLabel.CENTER);
        judul.setFont(ThemeSoleDistrict.fontHeading(24));
        judul.setForeground(ThemeSoleDistrict.SOFT_BLACK);

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        badgeWrap.setOpaque(false);
        badgeWrap.add(StatusBadge.menunggu("Status: Menunggu Konfirmasi Admin"));

        EditorialParagraph penjelasan = new EditorialParagraph(
                "Stok telah direservasi untuk pesanan Anda. Invoice resmi akan diterbitkan otomatis "
                        + "dan masuk ke Riwayat Belanja setelah admin menerima pesanan.",
                ThemeSoleDistrict.fontBody(13),
                ThemeSoleDistrict.MUTED_BROWN,
                480);
        penjelasan.setRataTengah(true);

        CardPanel infoBox = new CardPanel(new GridBagLayout(), ThemeSoleDistrict.IVORY_MIST, 12);
        infoBox.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        lblNomor.setFont(ThemeSoleDistrict.fontBodyBold(13));
        lblNomor.setForeground(ThemeSoleDistrict.SOFT_BLACK);
        lblTotal.setFont(ThemeSoleDistrict.fontBodyBold(15));
        lblTotal.setForeground(ThemeSoleDistrict.BURNT_ORANGE);
        lblMetode.setFont(ThemeSoleDistrict.fontMedium(13));
        lblMetode.setForeground(ThemeSoleDistrict.SOFT_BLACK);

        GridBagConstraints gi = new GridBagConstraints();
        gi.gridx = 0;
        gi.weightx = 1.0;
        gi.fill = GridBagConstraints.HORIZONTAL;
        gi.anchor = GridBagConstraints.WEST;

        gi.gridy = 0; gi.insets = new Insets(0, 0, 6, 0); infoBox.add(lblNomor, gi);
        gi.gridy = 1; gi.insets = new Insets(0, 0, 6, 0); infoBox.add(lblTotal, gi);
        gi.gridy = 2; gi.insets = new Insets(0, 0, 8, 0); infoBox.add(lblMetode, gi);
        gi.gridy = 3; gi.insets = new Insets(0, 0, 0, 0); infoBox.add(lblInstruksi, gi);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1.0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.CENTER;

        gc.gridy = 0; gc.insets = new Insets(0, 0, 14, 0); konten.add(icon, gc);
        gc.gridy = 1; gc.insets = new Insets(0, 0, 8, 0); konten.add(judul, gc);
        gc.gridy = 2; gc.insets = new Insets(0, 0, 12, 0); konten.add(badgeWrap, gc);
        gc.gridy = 3; gc.insets = new Insets(0, 8, 18, 8); konten.add(penjelasan, gc);
        gc.gridy = 4; gc.insets = new Insets(0, 0, 0, 0); konten.add(infoBox, gc);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        aksi.setOpaque(false);
        EditorialButton btnPesanan = new EditorialButton("Lihat Pesanan Saya", EditorialButton.Gaya.PRIMARY);
        EditorialButton btnKatalog = new EditorialButton("Kembali ke Katalog", EditorialButton.Gaya.OUTLINE);
        btnPesanan.setPreferredSize(new Dimension(176, 40));
        btnKatalog.setPreferredSize(new Dimension(176, 40));
        btnPesanan.addActionListener(e -> onLihatPesanan.run());
        btnKatalog.addActionListener(e -> onKembaliKatalog.run());
        aksi.add(btnKatalog);
        aksi.add(btnPesanan);

        card.add(konten, BorderLayout.CENTER);
        card.add(aksi, BorderLayout.SOUTH);
        add(card);
    }

    public void tampilkanTransaksi(Transaksi trx) {
        if (trx == null) {
            return;
        }
        lblNomor.setText("Nomor Pesanan : " + trx.getNomorPesanan());
        lblTotal.setText("Total Tagihan : " + FormatUtil.rupiah(trx.getTotal()));
        lblMetode.setText("Metode Bayar  : " + trx.getMetodePembayaran().getLabel());
        String instruksi = trx.getPembayaran() != null
                ? trx.getPembayaran().getInstruksiPembayaran()
                : trx.getMetodePembayaran().getDeskripsi();
        lblInstruksi.setText(instruksi);
        revalidate();
        repaint();
    }
}
