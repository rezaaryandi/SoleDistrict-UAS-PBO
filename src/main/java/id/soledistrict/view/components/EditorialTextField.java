package id.soledistrict.view.components;

import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BasicStroke;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicTextFieldUI;

/**
 * Kolom input teks editorial membulat dengan indikator fokus Burnt Orange dan placeholder opsional.
 * Menggunakan {@link BasicTextFieldUI} agar bentuk border seragam dengan {@link SearchField}.
 */
public class EditorialTextField extends JTextField {

    private final String placeholder;
    private boolean focused;

    public EditorialTextField(String placeholder, int columns) {
        super(columns);
        this.placeholder = placeholder == null ? "" : placeholder;
        setUI(new BasicTextFieldUI());
        setOpaque(false);
        setFont(ThemeSoleDistrict.fontBody(13));
        setForeground(ThemeSoleDistrict.SOFT_BLACK);
        setCaretColor(ThemeSoleDistrict.SOFT_BLACK);
        setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));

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
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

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

        if (getText().isEmpty() && !placeholder.isEmpty()) {
            Graphics2D gPh = (Graphics2D) g.create();
            gPh.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            gPh.setFont(getFont());
            gPh.setColor(ThemeSoleDistrict.MUTED_BROWN);
            FontMetrics fm = gPh.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            gPh.drawString(placeholder, 12, y);
            gPh.dispose();
        }
    }
}
