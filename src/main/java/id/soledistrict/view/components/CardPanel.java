package id.soledistrict.view.components;

import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/**
 * Panel kartu sudut membulat dengan border halus antialias yang tidak terpotong pada tepi komponen.
 */
public class CardPanel extends JPanel {

    private Color warnaLatar;
    private Color warnaBorder;
    private Color warnaBorderHover;
    private int radius;
    private boolean hovered;

    public CardPanel(LayoutManager layout) {
        this(layout, ThemeSoleDistrict.PURE_WHITE, 12);
    }

    public CardPanel(LayoutManager layout, Color warnaLatar, int radius) {
        super(layout);
        this.warnaLatar = warnaLatar;
        this.warnaBorder = ThemeSoleDistrict.BORDER_HALUS;
        this.warnaBorderHover = ThemeSoleDistrict.BURNT_ORANGE;
        this.radius = radius;
        setOpaque(false);
    }

    public void setHovered(boolean hovered) {
        this.hovered = hovered;
        repaint();
    }

    public void setWarnaLatar(Color warnaLatar) {
        this.warnaLatar = warnaLatar;
        repaint();
    }

    public void setWarnaBorder(Color warnaBorder) {
        this.warnaBorder = warnaBorder;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        double pad = 1.5;
        double rw = Math.max(2.0, getWidth() - pad * 2.0);
        double rh = Math.max(2.0, getHeight() - pad * 2.0);
        RoundRectangle2D.Double shape = new RoundRectangle2D.Double(pad, pad, rw, rh, radius, radius);

        g2.setColor(warnaLatar);
        g2.fill(shape);

        g2.setColor(hovered ? warnaBorderHover : warnaBorder);
        g2.setStroke(new BasicStroke(hovered ? 1.5f : 1.0f));
        g2.draw(shape);

        g2.dispose();
        super.paintComponent(g);
    }
}
