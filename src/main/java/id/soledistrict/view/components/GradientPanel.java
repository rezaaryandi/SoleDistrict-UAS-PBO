package id.soledistrict.view.components;

import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import javax.swing.JPanel;

/**
 * Panel latar bergradasi hangat khas SOLEDISTRICT (Ivory/Warm Cream -> Soft Sand -> Natural Beige)
 * dengan cahaya radial lembut untuk menjaga nuansa Urban Streetwear × Warm Editorial.
 */
public class GradientPanel extends JPanel {

    public enum Varian {
        EDITORIAL_HERO,
        HALAMAN_PELANGGAN,
        ADMIN_LATAR,
        SIDEBAR_ADMIN
    }

    private final Varian varian;

    public GradientPanel(Varian varian, LayoutManager layout) {
        super(layout);
        this.varian = varian;
        setOpaque(true);
    }

    public GradientPanel(Varian varian) {
        this.varian = varian;
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (varian == Varian.EDITORIAL_HERO) {
            LinearGradientPaint lg = new LinearGradientPaint(
                    0, 0, w, h,
                    new float[] {0.0f, 0.52f, 1.0f},
                    new Color[] {ThemeSoleDistrict.IVORY_MIST, ThemeSoleDistrict.SOFT_SAND, ThemeSoleDistrict.NATURAL_BEIGE});
            g2.setPaint(lg);
            g2.fillRect(0, 0, w, h);

            // Cahaya radial hangat di kanan-tengah agar visual sepatu terasa menyatu
            float radius = Math.max(w, h) * 0.65f;
            RadialGradientPaint rg = new RadialGradientPaint(
                    new Point2D.Float(w * 0.72f, h * 0.48f),
                    Math.max(1f, radius),
                    new float[] {0.0f, 0.55f, 1.0f},
                    new Color[] {new Color(255, 250, 242, 170), new Color(233, 219, 202, 70), new Color(206, 182, 154, 0)});
            g2.setPaint(rg);
            g2.fillRect(0, 0, w, h);
        } else if (varian == Varian.HALAMAN_PELANGGAN) {
            LinearGradientPaint lg = new LinearGradientPaint(
                    0, 0, 0, h,
                    new float[] {0.0f, 0.6f, 1.0f},
                    new Color[] {ThemeSoleDistrict.IVORY_MIST, ThemeSoleDistrict.WARM_CREAM, ThemeSoleDistrict.SOFT_SAND});
            g2.setPaint(lg);
            g2.fillRect(0, 0, w, h);
        } else if (varian == Varian.ADMIN_LATAR) {
            LinearGradientPaint lg = new LinearGradientPaint(
                    0, 0, w, h,
                    new float[] {0.0f, 1.0f},
                    new Color[] {ThemeSoleDistrict.IVORY_MIST, ThemeSoleDistrict.WARM_CREAM});
            g2.setPaint(lg);
            g2.fillRect(0, 0, w, h);
        } else {
            LinearGradientPaint lg = new LinearGradientPaint(
                    0, 0, 0, h,
                    new float[] {0.0f, 1.0f},
                    new Color[] {ThemeSoleDistrict.SOFT_SAND, new Color(0xDFCEB9)});
            g2.setPaint(lg);
            g2.fillRect(0, 0, w, h);
        }

        g2.dispose();
    }
}
