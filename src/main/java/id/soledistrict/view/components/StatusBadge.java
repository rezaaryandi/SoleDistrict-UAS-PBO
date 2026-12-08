package id.soledistrict.view.components;

import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JLabel;

/**
 * Label badge berbentuk pil untuk status pesanan, stok, atau promo.
 * Menggunakan indikator titik vektor {@link Graphics2D} agar tampil tajam di semua font OS
 * tanpa ketergantungan glif Unicode yang rawan berubah menjadi kotak kosong.
 */
public class StatusBadge extends JLabel {

    private final Color warnaLatar;
    private final boolean denganIndikator;

    public StatusBadge(String teks, Color warnaLatar, Color warnaTeks) {
        this(teks, warnaLatar, warnaTeks, false);
    }

    private StatusBadge(String teks, Color warnaLatar, Color warnaTeks, boolean denganIndikator) {
        super(teks);
        this.warnaLatar = warnaLatar;
        this.denganIndikator = denganIndikator;
        setForeground(warnaTeks);
        setFont(ThemeSoleDistrict.fontSemiBold(11));
        setBorder(denganIndikator
                ? BorderFactory.createEmptyBorder(5, 22, 5, 12)
                : BorderFactory.createEmptyBorder(5, 12, 5, 12));
        setOpaque(false);
    }

    public static StatusBadge sukses(String teks) {
        return new StatusBadge(teks, ThemeSoleDistrict.STATUS_SUCCESS_BG, ThemeSoleDistrict.STATUS_SUCCESS_FG, true);
    }

    public static StatusBadge menunggu(String teks) {
        return new StatusBadge(teks, ThemeSoleDistrict.STATUS_WARNING_BG, ThemeSoleDistrict.STATUS_WARNING_FG, true);
    }

    public static StatusBadge bahaya(String teks) {
        return new StatusBadge(teks, ThemeSoleDistrict.STATUS_DANGER_BG, ThemeSoleDistrict.STATUS_DANGER_FG, true);
    }

    public static StatusBadge promo(String teks) {
        return new StatusBadge(teks, ThemeSoleDistrict.BURNT_ORANGE, ThemeSoleDistrict.PURE_WHITE, false);
    }

    public static StatusBadge aksen(String teks) {
        return new StatusBadge(teks, ThemeSoleDistrict.BURNT_ORANGE, ThemeSoleDistrict.PURE_WHITE, true);
    }

    public static StatusBadge netral(String teks) {
        return new StatusBadge(teks, ThemeSoleDistrict.SOFT_SAND, ThemeSoleDistrict.SOFT_BLACK, false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        double pad = 0.75;
        double rw = Math.max(2.0, getWidth() - pad * 2.0);
        double rh = Math.max(2.0, getHeight() - pad * 2.0);
        g2.setColor(warnaLatar);
        g2.fill(new RoundRectangle2D.Double(pad, pad, rw, rh, rh, rh));

        if (denganIndikator) {
            double d = 6.0;
            double dx = 10.5;
            double dy = (getHeight() - d) / 2.0;
            g2.setColor(getForeground());
            g2.fill(new Ellipse2D.Double(dx, dy, d, d));
        }
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }
}
