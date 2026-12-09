package id.soledistrict.view.components;

import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * UI scrollbar minimalis modern tanpa tombol panah untuk tema Urban Streetwear × Warm Editorial.
 * Merender thumb berbentuk pil tipis dengan warna Earth Taupe transparan dan umpan balik hover halus.
 */
public class EditorialScrollBarUI extends BasicScrollBarUI {

    private static final int LEBAR_BAR = 10;
    private static final Color THUMB_NORMAL = new Color(164, 138, 112, 130);
    private static final Color THUMB_HOVER = new Color(138, 114, 90, 195);
    private static final Color THUMB_DRAG = new Color(112, 103, 92, 235);
    private static final Color TRACK_HOVER = new Color(233, 219, 202, 70);

    public static ComponentUI createUI(JComponent c) {
        return new EditorialScrollBarUI();
    }

    @Override
    protected void configureScrollBarColors() {
        trackColor = new Color(0, 0, 0, 0);
        thumbColor = THUMB_NORMAL;
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        scrollbar.setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
            return new Dimension(LEBAR_BAR, 48);
        }
        return new Dimension(48, LEBAR_BAR);
    }

    @Override
    protected Dimension getMinimumThumbSize() {
        return new Dimension(LEBAR_BAR, 32);
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return buatTombolKosong();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return buatTombolKosong();
    }

    private static JButton buatTombolKosong() {
        JButton b = new JButton();
        Dimension nol = new Dimension(0, 0);
        b.setPreferredSize(nol);
        b.setMinimumSize(nol);
        b.setMaximumSize(nol);
        b.setOpaque(false);
        b.setFocusable(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        return b;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
        if (isThumbRollover() || isDragging) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(TRACK_HOVER);
            g2.fill(new RoundRectangle2D.Double(
                    trackBounds.x + 1.0, trackBounds.y + 2.0,
                    Math.max(2.0, trackBounds.width - 2.0),
                    Math.max(2.0, trackBounds.height - 4.0),
                    8.0, 8.0));
            g2.dispose();
        }
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
        if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        boolean aktif = isDragging || isThumbRollover();
        double inset = aktif ? 1.5 : 2.2;
        double x = thumbBounds.x + inset;
        double y = thumbBounds.y + inset;
        double w = Math.max(4.0, thumbBounds.width - inset * 2.0);
        double h = Math.max(4.0, thumbBounds.height - inset * 2.0);
        double arc = Math.min(w, h);

        g2.setColor(isDragging ? THUMB_DRAG : (isThumbRollover() ? THUMB_HOVER : THUMB_NORMAL));
        g2.fill(new RoundRectangle2D.Double(x, y, w, h, arc, arc));
        g2.dispose();
    }
}
