package id.soledistrict.view.components;

import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Komponen tab editorial bergaya segmented-pill modern sebagai pengganti JTabbedPane bawaan Nimbus.
 * Mendukung slot aksi kontekstual di sisi kanan baris tab yang sama agar tata letak ringkas tanpa baris kosong.
 */
public class EditorialTabPane extends JPanel {

    private static final Color TRACK_BG = new Color(0xECE2D4);
    private static final Color HOVER_BG = new Color(255, 255, 255, 165);

    private final TrackPanel track = new TrackPanel();
    private final CardLayout aksiLayout = new CardLayout();
    private final JPanel panelAksiKanan = new JPanel(aksiLayout);
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel konten = new JPanel(cardLayout);
    private final List<TabButton> tombolTab = new ArrayList<>();
    private final List<String> kunciTab = new ArrayList<>();
    private boolean adaAksiKanan;
    private int indeksAktif = -1;

    public EditorialTabPane() {
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        JPanel barAtas = new JPanel(new BorderLayout(12, 0));
        barAtas.setOpaque(false);

        JPanel kiriWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        kiriWrap.setOpaque(false);
        kiriWrap.add(track);

        panelAksiKanan.setOpaque(false);
        panelAksiKanan.setVisible(false);

        barAtas.add(kiriWrap, BorderLayout.WEST);
        barAtas.add(panelAksiKanan, BorderLayout.EAST);

        konten.setOpaque(false);

        add(barAtas, BorderLayout.NORTH);
        add(konten, BorderLayout.CENTER);
    }

    public void addTab(String judul, Component isi) {
        addTab(judul, isi, null);
    }

    public void addTab(String judul, Component isi, Component aksiKanan) {
        int idx = tombolTab.size();
        String key = "TAB_" + idx;
        TabButton btn = new TabButton(judul);
        btn.addActionListener(e -> setSelectedIndex(idx));

        tombolTab.add(btn);
        kunciTab.add(key);
        track.add(btn);
        konten.add(isi, key);

        if (aksiKanan != null) {
            adaAksiKanan = true;
            panelAksiKanan.setVisible(true);
            JPanel wrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
            wrap.setOpaque(false);
            wrap.add(aksiKanan);
            panelAksiKanan.add(wrap, key);
        } else {
            JPanel kosong = new JPanel();
            kosong.setOpaque(false);
            panelAksiKanan.add(kosong, key);
        }

        if (indeksAktif < 0) {
            setSelectedIndex(0);
        }
        revalidate();
        repaint();
    }

    public void setSelectedIndex(int index) {
        if (index < 0 || index >= tombolTab.size()) {
            return;
        }
        indeksAktif = index;
        for (int i = 0; i < tombolTab.size(); i++) {
            tombolTab.get(i).setAktif(i == index);
        }
        String key = kunciTab.get(index);
        cardLayout.show(konten, key);
        if (adaAksiKanan) {
            aksiLayout.show(panelAksiKanan, key);
        }
        repaint();
    }

    public int getSelectedIndex() {
        return indeksAktif;
    }

    private static final class TrackPanel extends JPanel {
        TrackPanel() {
            super(new FlowLayout(FlowLayout.LEFT, 4, 0));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            double pad = 0.75;
            double rw = Math.max(2.0, getWidth() - pad * 2.0);
            double rh = Math.max(2.0, getHeight() - pad * 2.0);
            RoundRectangle2D.Double shape = new RoundRectangle2D.Double(pad, pad, rw, rh, 12.0, 12.0);
            g2.setColor(TRACK_BG);
            g2.fill(shape);
            g2.setColor(ThemeSoleDistrict.BORDER_HALUS);
            g2.setStroke(new BasicStroke(1.0f));
            g2.draw(shape);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class TabButton extends JButton {
        private boolean aktif;
        private boolean hovered;

        TabButton(String teks) {
            super(teks);
            setUI(new BasicButtonUI());
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(ThemeSoleDistrict.fontSemiBold(13));
            setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
            setForeground(ThemeSoleDistrict.MUTED_BROWN);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    perbaruiWarna();
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    perbaruiWarna();
                    repaint();
                }
            });
        }

        void setAktif(boolean aktif) {
            this.aktif = aktif;
            perbaruiWarna();
            repaint();
        }

        private void perbaruiWarna() {
            if (aktif) {
                setForeground(ThemeSoleDistrict.PURE_WHITE);
            } else if (hovered) {
                setForeground(ThemeSoleDistrict.SOFT_BLACK);
            } else {
                setForeground(ThemeSoleDistrict.MUTED_BROWN);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            double pad = 0.5;
            double rw = Math.max(2.0, getWidth() - pad * 2.0);
            double rh = Math.max(2.0, getHeight() - pad * 2.0);
            RoundRectangle2D.Double pill = new RoundRectangle2D.Double(pad, pad, rw, rh, 9.0, 9.0);
            if (aktif) {
                g2.setColor(ThemeSoleDistrict.SOFT_BLACK);
                g2.fill(pill);
            } else if (hovered) {
                g2.setColor(HOVER_BG);
                g2.fill(pill);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
