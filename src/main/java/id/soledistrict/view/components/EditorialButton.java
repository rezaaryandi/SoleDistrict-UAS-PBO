package id.soledistrict.view.components;

import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Tombol kustom rounded / pill dengan efek hover ringan menggunakan {@link MouseAdapter}.
 * Memakai {@link BasicButtonUI} dan inset geometris {@link RoundRectangle2D} agar padding konsisten
 * dan garis border tidak pernah terpotong oleh batas klip Nimbus maupun penskalaan DPI Windows.
 */
public class EditorialButton extends JButton {

    public enum Gaya {
        PRIMARY,
        ACCENT,
        OUTLINE,
        GHOST,
        DANGER,
        PILL_DARK,
        PILL_OUTLINE
    }

    private Gaya gaya;
    private boolean hovered;
    private boolean aktifNavigasi;

    public EditorialButton(String teks, Gaya gaya) {
        super(teks);
        this.gaya = gaya;
        setUI(new BasicButtonUI());
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(gaya == Gaya.GHOST
                ? ThemeSoleDistrict.fontMedium(13)
                : ThemeSoleDistrict.fontSemiBold(13));

        if (gaya == Gaya.PILL_DARK || gaya == Gaya.PILL_OUTLINE) {
            setMargin(new Insets(10, 22, 10, 22));
        } else if (gaya == Gaya.GHOST) {
            setMargin(new Insets(7, 12, 7, 12));
        } else {
            setMargin(new Insets(9, 16, 9, 16));
        }

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    hovered = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
        perbaruiWarnaTeks();
    }

    @Override
    public void setMargin(Insets m) {
        super.setMargin(new Insets(0, 0, 0, 0));
        if (m != null) {
            setBorder(BorderFactory.createEmptyBorder(m.top, m.left, m.bottom, m.right));
        }
    }

    public void setGaya(Gaya gaya) {
        this.gaya = gaya;
        perbaruiWarnaTeks();
        repaint();
    }

    public void setAktifNavigasi(boolean aktif) {
        this.aktifNavigasi = aktif;
        if (gaya == Gaya.GHOST) {
            setFont(aktif ? ThemeSoleDistrict.fontSemiBold(13) : ThemeSoleDistrict.fontMedium(13));
        }
        perbaruiWarnaTeks();
        repaint();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (!enabled) {
            hovered = false;
        }
        setCursor(enabled ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        perbaruiWarnaTeks();
        repaint();
    }

    private void perbaruiWarnaTeks() {
        if (!isEnabled()) {
            setForeground(ThemeSoleDistrict.MUTED_BROWN);
            return;
        }
        switch (gaya) {
            case PRIMARY:
            case ACCENT:
            case DANGER:
            case PILL_DARK:
                setForeground(ThemeSoleDistrict.PURE_WHITE);
                break;
            case GHOST:
                setForeground(aktifNavigasi || hovered ? ThemeSoleDistrict.BURNT_ORANGE : ThemeSoleDistrict.SOFT_BLACK);
                break;
            case OUTLINE:
            case PILL_OUTLINE:
            default:
                setForeground(hovered ? ThemeSoleDistrict.BURNT_ORANGE : ThemeSoleDistrict.SOFT_BLACK);
                break;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int w = getWidth();
        int h = getHeight();
        double pad = 1.5;
        double rw = Math.max(2.0, w - (pad * 2.0));
        double rh = Math.max(2.0, h - (pad * 2.0));
        double arc = (gaya == Gaya.PILL_DARK || gaya == Gaya.PILL_OUTLINE) ? rh : 10.0;
        RoundRectangle2D.Double shape = new RoundRectangle2D.Double(pad, pad, rw, rh, arc, arc);

        perbaruiWarnaTeks();

        if (!isEnabled()) {
            g2.setColor(new Color(0xE4DCD1));
            g2.fill(shape);
        } else {
            switch (gaya) {
                case PRIMARY:
                case PILL_DARK:
                    g2.setColor(hovered ? ThemeSoleDistrict.BURNT_ORANGE : ThemeSoleDistrict.SOFT_BLACK);
                    g2.fill(shape);
                    break;
                case ACCENT:
                    g2.setColor(hovered ? ThemeSoleDistrict.BURNT_ORANGE_DARK : ThemeSoleDistrict.BURNT_ORANGE);
                    g2.fill(shape);
                    break;
                case DANGER:
                    g2.setColor(hovered ? new Color(0x8C1E17) : ThemeSoleDistrict.STATUS_DANGER_FG);
                    g2.fill(shape);
                    break;
                case OUTLINE:
                case PILL_OUTLINE:
                    g2.setColor(hovered ? ThemeSoleDistrict.IVORY_MIST : ThemeSoleDistrict.PURE_WHITE);
                    g2.fill(shape);
                    g2.setColor(hovered ? ThemeSoleDistrict.BURNT_ORANGE : ThemeSoleDistrict.EARTH_TAUPE);
                    g2.setStroke(new BasicStroke(1.3f));
                    g2.draw(shape);
                    break;
                case GHOST:
                    if (aktifNavigasi) {
                        g2.setColor(new Color(206, 182, 154, 95));
                        g2.fill(shape);
                    } else if (hovered) {
                        g2.setColor(new Color(206, 182, 154, 50));
                        g2.fill(shape);
                    }
                    break;
                default:
                    break;
            }
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
