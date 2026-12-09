package id.soledistrict.view;

import id.soledistrict.driver.AdminDriver;
import id.soledistrict.driver.AplikasiKonteks;
import id.soledistrict.driver.CustomerDriver;
import id.soledistrict.driver.Driver;
import id.soledistrict.model.Admin;
import id.soledistrict.model.Customer;
import id.soledistrict.model.RoleAkun;
import id.soledistrict.model.SesiPengguna;
import id.soledistrict.view.admin.AdminShellPanel;
import id.soledistrict.view.auth.LoginPanel;
import id.soledistrict.view.auth.RegisterPanel;
import id.soledistrict.view.customer.CustomerShellPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * Jendela utama resizable SOLEDISTRICT. dengan ukuran awal 1280×800 (menyesuaikan layar),
 * minimum 1000×650, dukungan toggle fullscreen (F11 / Escape), dan routing berdasarkan role.
 */
public class MainFrame extends JFrame {

    private static final String CARD_LOGIN = "LOGIN";
    private static final String CARD_REGISTER = "REGISTER";
    private static final String CARD_APP = "APP";

    private final AplikasiKonteks konteks;
    private final Consumer<Driver> onDriverAktifBerubah;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel root = new JPanel(cardLayout);
    private final LoginPanel loginPanel;
    private final RegisterPanel registerPanel;
    private final JPanel appHolder = new JPanel(new java.awt.BorderLayout());

    private boolean modeFullscreen;
    private Rectangle batasNormal;

    public MainFrame(AplikasiKonteks konteks, Consumer<Driver> onDriverAktifBerubah) {
        super("SOLEDISTRICT. — Curated Footwear Store");
        this.konteks = konteks;
        this.onDriverAktifBerubah = onDriverAktifBerubah;

        loginPanel = new LoginPanel(konteks, this::arahkanBerdasarkanRole, this::tampilkanRegister);
        registerPanel = new RegisterPanel(konteks, this::arahkanBerdasarkanRole, this::tampilkanLogin);

        root.add(loginPanel, CARD_LOGIN);
        root.add(registerPanel, CARD_REGISTER);
        root.add(appHolder, CARD_APP);

        setContentPane(root);
        aturUkuranResponsif();
        pasangPintasanFullscreen();

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                konfirmasiTutup();
            }
        });

        tampilkanLogin();
    }

    private void aturUkuranResponsif() {
        Rectangle batasLayar = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int initW = Math.min(1280, Math.max(800, batasLayar.width - 40));
        int initH = Math.min(800, Math.max(600, batasLayar.height - 40));
        int minW = Math.min(1000, batasLayar.width - 40);
        int minH = Math.min(650, batasLayar.height - 40);

        setResizable(true);
        setMinimumSize(new Dimension(minW, minH));
        setSize(initW, initH);
        setLocationRelativeTo(null);
    }

    private void pasangPintasanFullscreen() {
        JComponent rp = getRootPane();
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F11, 0), "toggleFullscreen");
        rp.getActionMap().put("toggleFullscreen", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleFullscreen();
            }
        });

        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "keluarFullscreen");
        rp.getActionMap().put("keluarFullscreen", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (modeFullscreen) {
                    toggleFullscreen();
                }
            }
        });
    }

    public void toggleFullscreen() {
        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        if (!modeFullscreen) {
            batasNormal = getBounds();
            if (gd.isFullScreenSupported()) {
                dispose();
                setUndecorated(true);
                setVisible(true);
                gd.setFullScreenWindow(this);
            } else {
                setExtendedState(getExtendedState() | MAXIMIZED_BOTH);
            }
            modeFullscreen = true;
        } else {
            if (gd.getFullScreenWindow() == this) {
                gd.setFullScreenWindow(null);
                dispose();
                setUndecorated(false);
                setVisible(true);
            }
            if (batasNormal != null) {
                setBounds(batasNormal);
            }
            modeFullscreen = false;
        }
    }

    public void tampilkanLogin() {
        appHolder.removeAll();
        if (onDriverAktifBerubah != null) {
            onDriverAktifBerubah.accept(null);
        }
        cardLayout.show(root, CARD_LOGIN);
        getRootPane().setDefaultButton(loginPanel.getTombolDefault());
        loginPanel.resetForm();
        revalidate();
        repaint();
    }

    private void tampilkanRegister() {
        registerPanel.bersihkanForm();
        cardLayout.show(root, CARD_REGISTER);
    }

    private void arahkanBerdasarkanRole(SesiPengguna sesi) {
        if (sesi == null || sesi.getAkun() == null) {
            tampilkanLogin();
            return;
        }

        appHolder.removeAll();
        Driver driverAktif;
        if (sesi.getAkun().getRole() == RoleAkun.ADMIN && sesi.getAkun() instanceof Admin) {
            AdminDriver adminDriver = new AdminDriver(konteks, (Admin) sesi.getAkun());
            AdminShellPanel adminShell = new AdminShellPanel(adminDriver, this::tampilkanLogin);
            adminDriver.setAksiTampilkanMenu(() -> {
                appHolder.removeAll();
                appHolder.add(adminShell, java.awt.BorderLayout.CENTER);
                cardLayout.show(root, CARD_APP);
                revalidate();
                repaint();
            });
            driverAktif = adminDriver;
        } else if (sesi.getAkun() instanceof Customer) {
            CustomerDriver customerDriver = new CustomerDriver(konteks, (Customer) sesi.getAkun());
            CustomerShellPanel customerShell = new CustomerShellPanel(customerDriver, this::tampilkanLogin);
            customerDriver.setAksiTampilkanMenu(() -> {
                appHolder.removeAll();
                appHolder.add(customerShell, java.awt.BorderLayout.CENTER);
                cardLayout.show(root, CARD_APP);
                revalidate();
                repaint();
            });
            driverAktif = customerDriver;
        } else {
            JOptionPane.showMessageDialog(this, "Peran akun tidak valid.", "Login", JOptionPane.ERROR_MESSAGE);
            tampilkanLogin();
            return;
        }

        if (onDriverAktifBerubah != null) {
            onDriverAktifBerubah.accept(driverAktif);
        }
        getRootPane().setDefaultButton(null);
        driverAktif.tampilkanMenu();
    }

    private void konfirmasiTutup() {
        int pilih = JOptionPane.showConfirmDialog(this,
                "Keluar dari aplikasi SOLEDISTRICT.?", "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION);
        if (pilih == JOptionPane.YES_OPTION) {
            konteks.getAuthService().logout();
            dispose();
            System.exit(0);
        }
    }
}
