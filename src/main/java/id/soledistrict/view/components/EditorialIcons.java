package id.soledistrict.view.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/**
 * Kumpulan ikon vektor {@link Graphics2D} (hati wishlist, panah navigasi, centang, silang)
 * yang bebas dari ketergantungan glif Unicode sehingga selalu tajam saat memakai font DM Sans.
 */
public final class EditorialIcons {

    private EditorialIcons() {
    }

    public static Icon heart(int size, Color color, boolean filled) {
        return new VectorIcon(size, size, color) {
            @Override
            protected void paintVector(Graphics2D g2, int w, int h) {
                double s = Math.min(w, h);
                double x = (w - s) / 2.0;
                double y = (h - s) / 2.0;
                Path2D.Double p = new Path2D.Double();
                p.moveTo(x + s * 0.50, y + s * 0.86);
                p.curveTo(x + s * 0.14, y + s * 0.62, x + s * 0.08, y + s * 0.36, x + s * 0.22, y + s * 0.22);
                p.curveTo(x + s * 0.34, y + s * 0.10, x + s * 0.48, y + s * 0.18, x + s * 0.50, y + s * 0.30);
                p.curveTo(x + s * 0.52, y + s * 0.18, x + s * 0.66, y + s * 0.10, x + s * 0.78, y + s * 0.22);
                p.curveTo(x + s * 0.92, y + s * 0.36, x + s * 0.86, y + s * 0.62, x + s * 0.50, y + s * 0.86);
                p.closePath();
                if (filled) {
                    g2.fill(p);
                } else {
                    g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.draw(p);
                }
            }
        };
    }

    public static Icon arrowRight(int size, Color color) {
        return new VectorIcon(size, size, color) {
            @Override
            protected void paintVector(Graphics2D g2, int w, int h) {
                double cy = h / 2.0;
                g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(2.0, cy, w - 3.0, cy));
                Path2D.Double head = new Path2D.Double();
                head.moveTo(w - 6.5, cy - 3.8);
                head.lineTo(w - 2.5, cy);
                head.lineTo(w - 6.5, cy + 3.8);
                g2.draw(head);
            }
        };
    }

    public static Icon arrowLeft(int size, Color color) {
        return new VectorIcon(size, size, color) {
            @Override
            protected void paintVector(Graphics2D g2, int w, int h) {
                double cy = h / 2.0;
                g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(3.0, cy, w - 2.0, cy));
                Path2D.Double head = new Path2D.Double();
                head.moveTo(6.5, cy - 3.8);
                head.lineTo(2.5, cy);
                head.lineTo(6.5, cy + 3.8);
                g2.draw(head);
            }
        };
    }

    public static Icon check(int size, Color color) {
        return new VectorIcon(size, size, color) {
            @Override
            protected void paintVector(Graphics2D g2, int w, int h) {
                float stroke = Math.max(1.7f, size / 7.5f);
                g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D.Double p = new Path2D.Double();
                p.moveTo(w * 0.18, h * 0.54);
                p.lineTo(w * 0.42, h * 0.78);
                p.lineTo(w * 0.84, h * 0.26);
                g2.draw(p);
            }
        };
    }

    public static Icon checkCircle(int size, Color circleColor, Color checkColor) {
        return new VectorIcon(size, size, circleColor) {
            @Override
            protected void paintVector(Graphics2D g2, int w, int h) {
                double pad = 1.0;
                double d = Math.max(4.0, Math.min(w, h) - pad * 2.0);
                double ox = (w - d) / 2.0;
                double oy = (h - d) / 2.0;
                g2.setColor(circleColor);
                g2.fill(new Ellipse2D.Double(ox, oy, d, d));

                float stroke = Math.max(2.4f, (float) (d / 13.5));
                g2.setColor(checkColor);
                g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D.Double p = new Path2D.Double();
                p.moveTo(ox + d * 0.28, oy + d * 0.52);
                p.lineTo(ox + d * 0.44, oy + d * 0.68);
                p.lineTo(ox + d * 0.73, oy + d * 0.35);
                g2.draw(p);
            }
        };
    }

    public static Icon cross(int size, Color color) {
        return new VectorIcon(size, size, color) {
            @Override
            protected void paintVector(Graphics2D g2, int w, int h) {
                g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(w * 0.22, h * 0.22, w * 0.78, h * 0.78));
                g2.draw(new Line2D.Double(w * 0.78, h * 0.22, w * 0.22, h * 0.78));
            }
        };
    }

    private abstract static class VectorIcon implements Icon {
        private final int w;
        private final int h;
        private final Color color;

        VectorIcon(int w, int h, Color color) {
            this.w = w;
            this.h = h;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            g2.setColor(color != null ? color : (c != null ? c.getForeground() : Color.BLACK));
            paintVector(g2, w, h);
            g2.dispose();
        }

        protected abstract void paintVector(Graphics2D g2, int w, int h);

        @Override
        public int getIconWidth() {
            return w;
        }

        @Override
        public int getIconHeight() {
            return h;
        }
    }
}
