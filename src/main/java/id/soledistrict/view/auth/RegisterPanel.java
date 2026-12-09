package id.soledistrict.view.auth;

import id.soledistrict.driver.AplikasiKonteks;
import id.soledistrict.model.SesiPengguna;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.GradientPanel;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/**
 * Halaman pendaftaran akun pelanggan baru. Pendaftaran publik selalu membuat role CUSTOMER.
 */
public class RegisterPanel extends GradientPanel {

    private final AplikasiKonteks konteks;
    private final Consumer<SesiPengguna> onRegisterLangsungLogin;
    private final Runnable onKembaliLogin;

    private final JTextField tfNama = new JTextField(20);
    private final JTextField tfUsername = new JTextField(20);
    private final JTextField tfEmail = new JTextField(20);
    private final JTextField tfTelepon = new JTextField(20);
    private final JTextArea taAlamat = new JTextArea(3, 20);
    private final JPasswordField pfPassword = new JPasswordField(20);
    private final JPasswordField pfKonfirmasi = new JPasswordField(20);
    private final JLabel lblError = new JLabel(" ");
    private final EditorialButton btnDaftar = new EditorialButton("Buat Akun Pelanggan", EditorialButton.Gaya.PRIMARY);

    public RegisterPanel(AplikasiKonteks konteks,
                         Consumer<SesiPengguna> onRegisterLangsungLogin,
                         Runnable onKembaliLogin) {
        super(Varian.EDITORIAL_HERO, new GridBagLayout());
        this.konteks = konteks;
        this.onRegisterLangsungLogin = onRegisterLangsungLogin;
        this.onKembaliLogin = onKembaliLogin;

        CardPanel kartu = new CardPanel(new BorderLayout(0, 18), ThemeSoleDistrict.PURE_WHITE, 18);
        kartu.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        kartu.setPreferredSize(new Dimension(590, 585));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("SOLEDISTRICT.");
        brand.setFont(ThemeSoleDistrict.fontBrand(24));
        brand.setForeground(ThemeSoleDistrict.BURNT_ORANGE);
        brand.setAlignmentX(LEFT_ALIGNMENT);

        JLabel judul = new JLabel("Daftar Akun Pelanggan");
        judul.setFont(ThemeSoleDistrict.fontHeading(22));
        judul.setForeground(ThemeSoleDistrict.SOFT_BLACK);
        judul.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Lengkapi data diri Anda untuk mulai berbelanja dan melacak pesanan.");
        sub.setFont(ThemeSoleDistrict.fontBody(13));
        sub.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        JSeparator garis = new JSeparator();
        garis.setForeground(ThemeSoleDistrict.BORDER_HALUS);
        garis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        garis.setAlignmentX(LEFT_ALIGNMENT);

        header.add(brand);
        header.add(Box.createVerticalStrut(2));
        header.add(judul);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);
        header.add(Box.createVerticalStrut(14));
        header.add(garis);

        ThemeSoleDistrict.gayaInput(tfNama);
        ThemeSoleDistrict.gayaInput(tfUsername);
        ThemeSoleDistrict.gayaInput(tfEmail);
        ThemeSoleDistrict.gayaInput(tfTelepon);
        ThemeSoleDistrict.gayaTextArea(taAlamat);
        ThemeSoleDistrict.gayaPassword(pfPassword);
        ThemeSoleDistrict.gayaPassword(pfKonfirmasi);

        Dimension dimField = new Dimension(240, 38);
        for (JTextField f : new JTextField[] {tfNama, tfUsername, tfEmail, tfTelepon, pfPassword, pfKonfirmasi}) {
            f.setPreferredSize(dimField);
            f.setMinimumSize(dimField);
        }

        JScrollPane spAlamat = ThemeSoleDistrict.bungkusScrollHalus(taAlamat);
        spAlamat.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        spAlamat.setOpaque(true);
        spAlamat.setBackground(ThemeSoleDistrict.PURE_WHITE);
        spAlamat.getViewport().setOpaque(true);
        spAlamat.getViewport().setBackground(ThemeSoleDistrict.PURE_WHITE);
        spAlamat.setBorder(BorderFactory.createLineBorder(ThemeSoleDistrict.BORDER_HALUS, 1, true));
        Dimension dimAlamat = new Dimension(480, 78);
        spAlamat.setPreferredSize(dimAlamat);
        spAlamat.setMinimumSize(dimAlamat);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.weightx = 0.5;

        // Baris 0-1: Nama & Username
        g.gridx = 0; g.gridy = 0; g.insets = new Insets(0, 0, 5, 14); form.add(label("Nama Lengkap *"), g);
        g.gridx = 1; g.insets = new Insets(0, 0, 5, 0); form.add(label("Username *"), g);
        g.gridx = 0; g.gridy = 1; g.insets = new Insets(0, 0, 12, 14); form.add(tfNama, g);
        g.gridx = 1; g.insets = new Insets(0, 0, 12, 0); form.add(tfUsername, g);

        // Baris 2-3: Email & Telepon
        g.gridx = 0; g.gridy = 2; g.insets = new Insets(0, 0, 5, 14); form.add(label("Email *"), g);
        g.gridx = 1; g.insets = new Insets(0, 0, 5, 0); form.add(label("Nomor Telepon"), g);
        g.gridx = 0; g.gridy = 3; g.insets = new Insets(0, 0, 12, 14); form.add(tfEmail, g);
        g.gridx = 1; g.insets = new Insets(0, 0, 12, 0); form.add(tfTelepon, g);

        // Baris 4-5: Alamat full width dengan tinggi minimum terjaga
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2; g.insets = new Insets(0, 0, 5, 0);
        form.add(label("Alamat Pengiriman"), g);
        g.gridy = 5; g.insets = new Insets(0, 0, 12, 0);
        form.add(spAlamat, g);

        // Baris 6-7: Password & Konfirmasi
        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 6; g.insets = new Insets(0, 0, 5, 14); form.add(label("Kata Sandi * (min. 6)"), g);
        g.gridx = 1; g.insets = new Insets(0, 0, 5, 0); form.add(label("Konfirmasi Kata Sandi *"), g);
        g.gridx = 0; g.gridy = 7; g.insets = new Insets(0, 0, 8, 14); form.add(pfPassword, g);
        g.gridx = 1; g.insets = new Insets(0, 0, 8, 0); form.add(pfKonfirmasi, g);

        // Error
        lblError.setFont(ThemeSoleDistrict.fontSemiBold(12));
        lblError.setForeground(ThemeSoleDistrict.STATUS_DANGER_FG);
        g.gridx = 0; g.gridy = 8; g.gridwidth = 2; g.insets = new Insets(4, 0, 0, 0);
        form.add(lblError, g);

        // Dorong isi form rapat ke atas agar tidak ada ruang kosong mengambang
        g.gridy = 9; g.weighty = 1.0; g.insets = new Insets(0, 0, 0, 0);
        form.add(Box.createVerticalGlue(), g);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        aksi.setOpaque(false);
        EditorialButton btnKembali = new EditorialButton("Kembali ke Masuk", EditorialButton.Gaya.OUTLINE);
        btnKembali.setPreferredSize(new Dimension(164, 40));
        btnDaftar.setPreferredSize(new Dimension(186, 40));
        btnKembali.addActionListener(e -> onKembaliLogin.run());
        btnDaftar.addActionListener(e -> prosesDaftar());
        aksi.add(btnKembali);
        aksi.add(btnDaftar);

        kartu.add(header, BorderLayout.NORTH);
        kartu.add(form, BorderLayout.CENTER);
        kartu.add(aksi, BorderLayout.SOUTH);

        add(kartu);
    }

    private void prosesDaftar() {
        String nama = tfNama.getText().trim();
        String username = tfUsername.getText().trim();
        String email = tfEmail.getText().trim();
        String telepon = tfTelepon.getText().trim();
        String alamat = taAlamat.getText().trim();
        String pass = new String(pfPassword.getPassword());
        String konf = new String(pfKonfirmasi.getPassword());

        lblError.setText(" ");
        btnDaftar.setEnabled(false);
        btnDaftar.setText("Mendaftarkan...");

        new SwingWorker<SesiPengguna, Void>() {
            private Exception error;

            @Override
            protected SesiPengguna doInBackground() {
                try {
                    return konteks.getAuthService().registerPelanggan(
                            nama, username, email, telepon, alamat, pass, konf);
                } catch (Exception ex) {
                    this.error = ex;
                    return null;
                }
            }

            @Override
            protected void done() {
                btnDaftar.setEnabled(true);
                btnDaftar.setText("Buat Akun Pelanggan");
                if (error != null) {
                    lblError.setText("<html>" + error.getMessage() + "</html>");
                    return;
                }
                try {
                    SesiPengguna sesi = get();
                    bersihkanForm();
                    if (sesi != null) {
                        onRegisterLangsungLogin.accept(sesi);
                    } else {
                        JOptionPane.showMessageDialog(RegisterPanel.this,
                                "Pendaftaran berhasil! Silakan verifikasi email Anda melalui tautan dari Supabase lalu masuk.",
                                "Pendaftaran Berhasil", JOptionPane.INFORMATION_MESSAGE);
                        onKembaliLogin.run();
                    }
                } catch (Exception ex) {
                    lblError.setText("Pendaftaran gagal: " + ex.getMessage());
                }
            }
        }.execute();
    }

    public void bersihkanForm() {
        tfNama.setText("");
        tfUsername.setText("");
        tfEmail.setText("");
        tfTelepon.setText("");
        taAlamat.setText("");
        pfPassword.setText("");
        pfKonfirmasi.setText("");
        lblError.setText(" ");
    }

    private static JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(ThemeSoleDistrict.fontSemiBold(12));
        l.setForeground(ThemeSoleDistrict.SOFT_BLACK);
        return l;
    }
}
