package id.soledistrict.view.components;

import id.soledistrict.service.KatalogService;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Dialog panduan ukuran sepatu EU terhadap estimasi panjang kaki (cm).
 */
public class SizeGuideDialog extends JDialog {

    public SizeGuideDialog(Window owner, String namaProduk, String namaMerek,
                           List<KatalogService.BarisSizeGuide> daftarUkuran) {
        super(owner, "Panduan Ukuran — " + namaProduk, ModalityType.APPLICATION_MODAL);
        setSize(560, 400);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(ThemeSoleDistrict.WARM_CREAM);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        JLabel judul = new JLabel("Panduan Ukuran — " + namaMerek);
        judul.setFont(ThemeSoleDistrict.fontHeading(17));
        judul.setForeground(ThemeSoleDistrict.SOFT_BLACK);

        JLabel catatan = new JLabel(
                "<html>Catatan: Angka panjang kaki di bawah merupakan <b>estimasi standar</b>. "
                        + "Ukuran aktual tiap model dapat berbeda ±0,5 cm.</html>");
        catatan.setFont(ThemeSoleDistrict.fontBody(12));
        catatan.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        header.add(judul, BorderLayout.NORTH);
        header.add(catatan, BorderLayout.SOUTH);

        DefaultTableModel model = new DefaultTableModel(new Object[] {"Ukuran EU", "Estimasi Panjang Kaki", "Keterangan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (KatalogService.BarisSizeGuide b : daftarUkuran) {
            model.addRow(new Object[] {"EU " + b.getEu(), b.getPanjangCm(), b.getCatatan()});
        }
        JTable tabel = new JTable(model);
        ThemeSoleDistrict.gayaTabel(tabel);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(90);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(260);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bawah.setOpaque(false);
        EditorialButton btnTutup = new EditorialButton("Tutup", EditorialButton.Gaya.PRIMARY);
        btnTutup.addActionListener(e -> dispose());
        bawah.add(btnTutup);

        root.add(header, BorderLayout.NORTH);
        root.add(new JScrollPane(tabel), BorderLayout.CENTER);
        root.add(bawah, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnTutup);
    }
}
