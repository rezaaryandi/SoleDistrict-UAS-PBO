package id.soledistrict.view.components;

import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicTextFieldUI;

/**
 * Kolom pencarian kustom dengan ikon kaca pembesar vektor di sisi kiri, teks placeholder
 * informatif, border membulat anti-clip, serta dukungan klik ikon atau tombol Enter untuk mencari.
 */
public class SearchField extends JTextField {

    private static final int AREA_IKON = 34;

    private final String placeholder;
    private boolean focused;

    public SearchField(String placeholder, int columns) {
        super(columns);
        this.placeholder = placeholder == null ? "Cari..." : placeholder;
        setUI(new BasicTextFieldUI());
        setOpaque(false);
        setFont(ThemeSoleDistrict.fontBody(13));
        setForeground(ThemeSoleDistrict.SOFT_BLACK);
        setCaretColor(ThemeSoleDistrict.SOFT_BLACK);
        setBorder(BorderFactory.createEmptyBorder(7, AREA_IKON, 7, 12));

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                focused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                focused = false;
                repaint();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getX() <= AREA_IKON) {
                    postActionEvent();
                }
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                setCursor(e.getX() <= AREA_IKON
                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        double pad = 1.0;
        double rw = Math.max(2.0, getWidth() - pad * 2.0);
        double rh = Math.max(2.0, getHeight() - pad * 2.0);
        RoundRectangle2D.Double box = new RoundRectangle2D.Double(pad, pad, rw, rh, 10.0, 10.0);

        g2.setColor(ThemeSoleDistrict.PURE_WHITE);
        g2.fill(box);

        g2.setColor(focused ? ThemeSoleDistrict.BURNT_ORANGE : ThemeSoleDistrict.BORDER_HALUS);
        g2.setStroke(new BasicStroke(focused ? 1.4f : 1.1f));
        g2.draw(box);
        g2.dispose();

        super.paintComponent(g);

        Graphics2D gIcon = (Graphics2D) g.create();
        gIcon.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gIcon.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        gIcon.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Gambar ikon kaca pembesar di sisi kiri setelah super.paintComponent agar selalu terlihat
        double cy = getHeight() / 2.0;
        double r = 5.0;
        double cx = 16.0;
        gIcon.setColor(focused ? ThemeSoleDistrict.BURNT_ORANGE : ThemeSoleDistrict.MUTED_BROWN);
        gIcon.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        gIcon.draw(new Ellipse2D.Double(cx - r, cy - r - 1.0, r * 2.0, r * 2.0));
        gIcon.draw(new Line2D.Double(cx + r * 0.72, cy + r * 0.72 - 1.0, cx + r + 3.8, cy + r + 2.8));

        // Tampilkan placeholder bila kolom masih kosong
        if (getText().isEmpty()) {
            gIcon.setFont(getFont());
            gIcon.setColor(ThemeSoleDistrict.MUTED_BROWN);
            FontMetrics fm = gIcon.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            gIcon.drawString(placeholder, AREA_IKON, y);
        }

        gIcon.dispose();
    }
}
