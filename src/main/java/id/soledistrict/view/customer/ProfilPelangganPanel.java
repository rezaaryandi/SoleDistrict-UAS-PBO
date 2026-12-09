package id.soledistrict.view.customer;

import id.soledistrict.driver.CustomerDriver;
import id.soledistrict.model.Customer;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Halaman lihat dan ubah profil pelanggan (nama, telepon, alamat).
 */
public class ProfilPelangganPanel extends JPanel {

    private final CustomerDriver driver;
    private final Runnable onProfilDiperbarui;

    private final JTextField tfUsername = new JTextField(24);
    private final JTextField tfEmail = new JTextField(24);
    private final JTextField tfNama = new JTextField(24);
    private final JTextField tfTelepon = new JTextField(24);
    private final JTextArea taAlamat = new JTextArea(3, 24);

    public ProfilPelangganPanel(CustomerDriver driver, Runnable onProfilDiperbarui) {
        this.driver = driver;
        this.onProfilDiperbarui = onProfilDiperbarui;

        setOpaque(false);
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 36, 28, 36));

        CardPanel card = new CardPanel(new BorderLayout(0, 16), ThemeSoleDistrict.PURE_WHITE, 16);
        card.setPreferredSize(new Dimension(560, 520));
        card.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel judul = new JLabel("Profil Pelanggan");
        judul.setFont(ThemeSoleDistrict.fontHeading(22));
        card.add(judul, BorderLayout.NORTH);

        ThemeSoleDistrict.gayaInput(tfUsername);
        ThemeSoleDistrict.gayaInput(tfEmail);
        ThemeSoleDistrict.gayaInput(tfNama);
        ThemeSoleDistrict.gayaInput(tfTelepon);
        ThemeSoleDistrict.gayaTextArea(taAlamat);
        tfUsername.setEditable(false);
        tfUsername.setBackground(ThemeSoleDistrict.IVORY_MIST);
        tfEmail.setEditable(false);
        tfEmail.setBackground(ThemeSoleDistrict.IVORY_MIST);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        tambahField(form, g, 0, "Username (tetap)", tfUsername);
        tambahField(form, g, 2, "Email Login (tetap)", tfEmail);
        tambahField(form, g, 4, "Nama Lengkap *", tfNama);
        tambahField(form, g, 6, "Nomor Telepon", tfTelepon);

        g.gridy = 8;
        g.insets = new Insets(6, 0, 4, 0);
        JLabel lAl = new JLabel("Alamat Pengiriman");
        lAl.setFont(ThemeSoleDistrict.fontBodyBold(12));
        form.add(lAl, g);

        g.gridy = 9;
        g.insets = new Insets(0, 0, 8, 0);
        JScrollPane sp = ThemeSoleDistrict.bungkusScrollHalus(taAlamat);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setOpaque(true);
        sp.setBackground(ThemeSoleDistrict.PURE_WHITE);
        sp.getViewport().setOpaque(true);
        sp.getViewport().setBackground(ThemeSoleDistrict.PURE_WHITE);
        sp.setBorder(BorderFactory.createLineBorder(ThemeSoleDistrict.BORDER_HALUS, 1, true));
        Dimension dimAlamat = new Dimension(460, 78);
        sp.setPreferredSize(dimAlamat);
        sp.setMinimumSize(dimAlamat);
        form.add(sp, g);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        aksi.setOpaque(false);
        EditorialButton btnBatal = new EditorialButton("Batal", EditorialButton.Gaya.OUTLINE);
        EditorialButton btnSimpan = new EditorialButton("Simpan Perubahan", EditorialButton.Gaya.PRIMARY);

        btnBatal.addActionListener(e -> muatData(driver.getAkun()));
        btnSimpan.addActionListener(e -> simpan());

        aksi.add(btnBatal);
        aksi.add(btnSimpan);

        card.add(form, BorderLayout.CENTER);
        card.add(aksi, BorderLayout.SOUTH);
        add(card);
    }

    private void tambahField(JPanel form, GridBagConstraints g, int row, String label, JTextField field) {
        g.gridy = row;
        g.insets = new Insets(6, 0, 3, 0);
        JLabel l = new JLabel(label);
        l.setFont(ThemeSoleDistrict.fontBodyBold(12));
        form.add(l, g);

        g.gridy = row + 1;
        g.insets = new Insets(0, 0, 6, 0);
        form.add(field, g);
    }

    public void muatData(Customer customer) {
        if (customer == null) {
            return;
        }
        tfUsername.setText(customer.getUsername());
        tfEmail.setText(customer.getEmail());
        tfNama.setText(customer.getNama());
        tfTelepon.setText(customer.getTelepon());
        taAlamat.setText(customer.getAlamat());
    }

    private void simpan() {
        try {
            Customer baru = driver.perbaruiProfil(tfNama.getText(), tfTelepon.getText(), taAlamat.getText());
            muatData(baru);
            onProfilDiperbarui.run();
            JOptionPane.showMessageDialog(this, "Profil berhasil diperbarui.",
                    "Profil Tersimpan", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Gagal Memperbarui Profil", JOptionPane.WARNING_MESSAGE);
        }
    }
}
