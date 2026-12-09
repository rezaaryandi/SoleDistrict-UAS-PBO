package id.soledistrict.view.auth;

import id.soledistrict.driver.AplikasiKonteks;
import id.soledistrict.model.SesiPengguna;
import id.soledistrict.view.components.AssetGambarUtil;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.EditorialParagraph;
import id.soledistrict.view.components.GradientPanel;
import id.soledistrict.view.components.StatusBadge;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/**
 * Layar login bersama pelanggan dan admin bergaya Urban Streetwear × Warm Editorial.
 * Menggunakan komposisi visual sepatu menyatu dengan gradasi hangat di kiri dan kartu form bersih di kanan.
 */
public class LoginPanel extends GradientPanel {

    private final AplikasiKonteks konteks;
    private final Consumer<SesiPengguna> onLoginBerhasil;
    private final Runnable onBukaRegister;

    private final JTextField tfEmail = new JTextField(22);
    private final JPasswordField pfPassword = new JPasswordField(22);
    private final JCheckBox cbTampilSandi = new JCheckBox("Tampilkan kata sandi");
    private final JLabel lblError = new JLabel(" ");
    private final EditorialButton btnMasuk = new EditorialButton("Masuk", EditorialButton.Gaya.PRIMARY);

    public LoginPanel(AplikasiKonteks konteks, Consumer<SesiPengguna> onLoginBerhasil, Runnable onBukaRegister) {
        super(Varian.EDITORIAL_HERO, new GridLayout(1, 2, 0, 0));
        this.konteks = konteks;
        this.onLoginBerhasil = onLoginBerhasil;
        this.onBukaRegister = onBukaRegister;

        add(buatPanelEditorialKiri());
        add(buatPanelFormKanan());
    }

    private JPanel buatPanelEditorialKiri() {
        JPanel kiri = new JPanel(new BorderLayout(0, 12));
        kiri.setOpaque(false);
        kiri.setBorder(BorderFactory.createEmptyBorder(38, 48, 36, 24));

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));

        JLabel wordmark = new JLabel("SOLEDISTRICT.");
        wordmark.setFont(ThemeSoleDistrict.fontBrand(34));
        wordmark.setForeground(ThemeSoleDistrict.SOFT_BLACK);
        wordmark.setAlignmentX(LEFT_ALIGNMENT);

        JLabel tag = new JLabel("URBAN STREETWEAR × WARM EDITORIAL FOOTWEAR");
        tag.setFont(ThemeSoleDistrict.fontBodyBold(11));
        tag.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        tag.setAlignmentX(LEFT_ALIGNMENT);

        atas.add(wordmark);
        atas.add(Box.createVerticalStrut(4));
        atas.add(tag);

        // Visual sepatu menyatu tanpa kotak kaku
        JPanel kanvasSepatu = new JPanel() {
            private BufferedImage img;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int w = Math.max(240, getWidth());
                int h = Math.max(200, getHeight());
                if (img == null || img.getWidth() != w || img.getHeight() != h) {
                    img = AssetGambarUtil.buatVisualHeroMenyatu(w, h);
                }
                g.drawImage(img, 0, 0, null);
            }
        };
        kanvasSepatu.setOpaque(false);
        kanvasSepatu.setPreferredSize(new Dimension(460, 320));

        JPanel bawah = new JPanel(new GridBagLayout());
        bawah.setOpaque(false);

        JLabel headline1 = new JLabel("Setiap Langkah,");
        headline1.setFont(ThemeSoleDistrict.fontHeading(32));
        headline1.setForeground(ThemeSoleDistrict.SOFT_BLACK);

        JLabel headline2 = new JLabel("Sebuah Karakter.");
        headline2.setFont(ThemeSoleDistrict.fontEditorialBold(34));
        headline2.setForeground(ThemeSoleDistrict.BURNT_ORANGE);

        EditorialParagraph deskripsi = ThemeSoleDistrict.buatParagraf(
                "Koleksi kurasi 24 siluet sepatu pilihan dari Sneakers, Running, hingga Outdoor. "
                        + "Masuk dengan akun pelanggan atau admin untuk memulai.",
                13,
                ThemeSoleDistrict.MUTED_BROWN);

        JPanel statusWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statusWrap.setOpaque(false);
        statusWrap.add(konteks.isModeSupabaseAktif()
                ? StatusBadge.sukses("Terhubung ke Supabase PostgreSQL")
                : StatusBadge.menunggu("Mode Uji Lokal (.env Supabase belum diisi)"));

        GridBagConstraints gb = new GridBagConstraints();
        gb.gridx = 0;
        gb.weightx = 1.0;
        gb.fill = GridBagConstraints.HORIZONTAL;
        gb.anchor = GridBagConstraints.WEST;

        gb.gridy = 0; gb.insets = new Insets(0, 0, 0, 0); bawah.add(headline1, gb);
        gb.gridy = 1; gb.insets = new Insets(0, 0, 10, 0); bawah.add(headline2, gb);
        gb.gridy = 2; gb.insets = new Insets(0, 0, 14, 0); bawah.add(deskripsi, gb);
        gb.gridy = 3; gb.insets = new Insets(0, 0, 0, 0); bawah.add(statusWrap, gb);

        kiri.add(atas, BorderLayout.NORTH);
        kiri.add(kanvasSepatu, BorderLayout.CENTER);
        kiri.add(bawah, BorderLayout.SOUTH);
        return kiri;
    }

    private JPanel buatPanelFormKanan() {
        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setOpaque(false);
        kanan.setBorder(BorderFactory.createEmptyBorder(30, 24, 30, 48));

        CardPanel kartu = new CardPanel(new BorderLayout(0, 14), ThemeSoleDistrict.PURE_WHITE, 18);
        kartu.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        kartu.setPreferredSize(new Dimension(450, 548));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Selamat Datang Kembali");
        judul.setFont(ThemeSoleDistrict.fontHeading(22));
        judul.setForeground(ThemeSoleDistrict.SOFT_BLACK);
        judul.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Masuk menggunakan email dan kata sandi akun Anda.");
        sub.setFont(ThemeSoleDistrict.fontBody(13));
        sub.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        header.add(judul);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        ThemeSoleDistrict.gayaInput(tfEmail);
        ThemeSoleDistrict.gayaPassword(pfPassword);

        g.gridy = 0;
        g.insets = new Insets(4, 0, 4, 0);
        form.add(buatLabelField("Email"), g);

        g.gridy = 1;
        g.insets = new Insets(0, 0, 14, 0);
        form.add(tfEmail, g);

        g.gridy = 2;
        g.insets = new Insets(4, 0, 4, 0);
        form.add(buatLabelField("Kata Sandi"), g);

        g.gridy = 3;
        g.insets = new Insets(0, 0, 8, 0);
        form.add(pfPassword, g);

        cbTampilSandi.setOpaque(false);
        cbTampilSandi.setFont(ThemeSoleDistrict.fontBody(12));
        cbTampilSandi.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        char defaultEcho = pfPassword.getEchoChar();
        cbTampilSandi.addActionListener(e -> pfPassword.setEchoChar(cbTampilSandi.isSelected() ? (char) 0 : defaultEcho));
        g.gridy = 4;
        g.insets = new Insets(0, 0, 10, 0);
        form.add(cbTampilSandi, g);

        lblError.setFont(ThemeSoleDistrict.fontBodyBold(12));
        lblError.setForeground(ThemeSoleDistrict.STATUS_DANGER_FG);
        g.gridy = 5;
        g.insets = new Insets(0, 0, 10, 0);
        form.add(lblError, g);

        btnMasuk.setPreferredSize(new Dimension(200, 42));
        btnMasuk.addActionListener(e -> prosesLogin());
        pfPassword.addActionListener(e -> prosesLogin());
        g.gridy = 6;
        g.insets = new Insets(4, 0, 8, 0);
        form.add(btnMasuk, g);

        JPanel barisDaftar = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        barisDaftar.setOpaque(false);
        JLabel tanya = new JLabel("Belum punya akun pelanggan?");
        tanya.setFont(ThemeSoleDistrict.fontBody(12));
        tanya.setForeground(ThemeSoleDistrict.MUTED_BROWN);

        EditorialButton btnDaftar = new EditorialButton("Daftar Sekarang", EditorialButton.Gaya.GHOST);
        btnDaftar.setMargin(new Insets(4, 6, 4, 6));
        btnDaftar.addActionListener(e -> onBukaRegister.run());
        barisDaftar.add(tanya);
        barisDaftar.add(btnDaftar);

        g.gridy = 7;
        g.insets = new Insets(6, 0, 0, 0);
        form.add(barisDaftar, g);

        // Catatan informatif (jika mode uji lokal aktif, tampilkan akun uji terisolasi; jika Supabase aktif, tampilkan info aman)
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(ThemeSoleDistrict.IVORY_MIST);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeSoleDistrict.BORDER_HALUS, 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        String teksInfo = konteks.isModeSupabaseAktif()
                ? "<html><b>Supabase Auth Aktif:</b> Role Pelanggan atau Admin ditentukan otomatis dari profil akun di database.</html>"
                : "<html><b>Mode Uji Lokal (Offline):</b> Isi berkas <code>.env</code> untuk koneksi Supabase.<br>"
                        + "Pelanggan: <code>pelanggan@soledistrict.test</code> / <code>pelanggan1234</code><br>"
                        + "Admin: <code>admin@soledistrict.test</code> / <code>admin1234</code></html>";
        JLabel lblInfo = new JLabel(teksInfo);
        lblInfo.setFont(ThemeSoleDistrict.fontBody(11));
        lblInfo.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        footer.add(lblInfo, BorderLayout.CENTER);

        kartu.add(header, BorderLayout.NORTH);
        kartu.add(form, BorderLayout.CENTER);
        kartu.add(footer, BorderLayout.SOUTH);

        kanan.add(kartu);
        return kanan;
    }

    private void prosesLogin() {
        String email = tfEmail.getText().trim();
        String password = new String(pfPassword.getPassword());
        if (email.isEmpty() || password.isEmpty()) {
            lblError.setText("Email dan kata sandi wajib diisi.");
            if (email.isEmpty()) {
                tfEmail.requestFocusInWindow();
            } else {
                pfPassword.requestFocusInWindow();
            }
            return;
        }

        lblError.setText(" ");
        btnMasuk.setEnabled(false);
        btnMasuk.setText("Memverifikasi...");

        new SwingWorker<SesiPengguna, Void>() {
            private Exception error;

            @Override
            protected SesiPengguna doInBackground() {
                try {
                    return konteks.getAuthService().login(email, password);
                } catch (Exception ex) {
                    this.error = ex;
                    return null;
                }
            }

            @Override
            protected void done() {
                btnMasuk.setEnabled(true);
                btnMasuk.setText("Masuk");
                if (error != null) {
                    lblError.setText("<html>" + error.getMessage() + "</html>");
                    pfPassword.setText("");
                    pfPassword.requestFocusInWindow();
                    return;
                }
                try {
                    SesiPengguna sesi = get();
                    if (sesi != null) {
                        pfPassword.setText("");
                        onLoginBerhasil.accept(sesi);
                    }
                } catch (Exception ex) {
                    lblError.setText("Gagal menyelesaikan login: " + ex.getMessage());
                }
            }
        }.execute();
    }

    public void resetForm() {
        lblError.setText(" ");
        pfPassword.setText("");
        tfEmail.requestFocusInWindow();
    }

    public EditorialButton getTombolDefault() {
        return btnMasuk;
    }

    private static JLabel buatLabelField(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(ThemeSoleDistrict.fontBodyBold(12));
        l.setForeground(ThemeSoleDistrict.SOFT_BLACK);
        return l;
    }
}
