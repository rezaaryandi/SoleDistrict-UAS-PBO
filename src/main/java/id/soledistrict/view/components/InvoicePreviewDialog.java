package id.soledistrict.view.components;

import id.soledistrict.exception.SoleDistrictException;
import id.soledistrict.interfaces.PencetakInvoice;
import id.soledistrict.model.Invoice;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Dialog pratinjau invoice berlatar putih bersih dengan opsi cetak atau cetak ulang via dialog printer.
 */
public class InvoicePreviewDialog extends JDialog {

    public InvoicePreviewDialog(Window owner, Invoice invoice, PencetakInvoice pencetak) {
        super(owner, "Invoice Resmi — " + invoice.getNomorInvoice(), ModalityType.APPLICATION_MODAL);
        setSize(680, 620);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(ThemeSoleDistrict.WARM_CREAM);
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel logo = new JLabel("SOLEDISTRICT.");
        logo.setFont(ThemeSoleDistrict.fontBrand(24));
        logo.setForeground(ThemeSoleDistrict.SOFT_BLACK);

        JLabel sub = new JLabel("Pratinjau Invoice • " + invoice.getNomorInvoice());
        sub.setFont(ThemeSoleDistrict.fontBodyBold(13));
        sub.setForeground(ThemeSoleDistrict.MUTED_BROWN);

        header.add(logo, BorderLayout.WEST);
        header.add(sub, BorderLayout.EAST);

        JTextArea area = new JTextArea(pencetak.buatTeksPreview(invoice));
        area.setEditable(false);
        area.setFont(ThemeSoleDistrict.fontMono(12));
        area.setBackground(ThemeSoleDistrict.PURE_WHITE);
        area.setForeground(ThemeSoleDistrict.SOFT_BLACK);
        area.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        area.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(ThemeSoleDistrict.BORDER_HALUS, 1));

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tombol.setOpaque(false);

        EditorialButton btnCetak = new EditorialButton("Cetak Invoice", EditorialButton.Gaya.ACCENT);
        EditorialButton btnTutup = new EditorialButton("Tutup", EditorialButton.Gaya.OUTLINE);

        btnCetak.addActionListener(e -> {
            try {
                boolean dicetak = pencetak.cetak(invoice);
                if (dicetak) {
                    JOptionPane.showMessageDialog(this,
                            "Perintah cetak untuk " + invoice.getNomorInvoice() + " telah dikirim ke printer.",
                            "Cetak Invoice", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SoleDistrictException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Gagal Mencetak", JOptionPane.WARNING_MESSAGE);
            }
        });
        btnTutup.addActionListener(e -> dispose());

        tombol.add(btnTutup);
        tombol.add(btnCetak);

        root.add(header, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        root.add(tombol, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnCetak);
    }
}
