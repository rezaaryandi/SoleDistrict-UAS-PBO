package id.soledistrict.view.components;

import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;

/**
 * Komponen paragraf multi-baris transparan yang membungkus kata secara dinamis mengikuti lebar
 * kontainer aktual, tahan terhadap penskalaan DPI Windows, dan tidak pernah terpotong di tepi kanan.
 */
public class EditorialParagraph extends JComponent {

    private String teks;
    private final int lebarIdeal;
    private int lebarTerakhir = -1;
    private boolean rataTengah;

    public EditorialParagraph(String teks, Font font, Color warna, int lebarIdeal) {
        this.teks = teks == null ? "" : teks;
        this.lebarIdeal = Math.max(120, lebarIdeal);
        setFont(font == null ? ThemeSoleDistrict.fontBody(14) : font);
        setForeground(warna == null ? ThemeSoleDistrict.MUTED_BROWN : warna);
        setOpaque(false);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = getWidth();
                if (w > 0 && w != lebarTerakhir) {
                    lebarTerakhir = w;
                    revalidate();
                    repaint();
                }
            }
        });
    }

    public void setText(String teksBaru) {
        this.teks = teksBaru == null ? "" : teksBaru;
        revalidate();
        repaint();
    }

    public void setRataTengah(boolean rataTengah) {
        this.rataTengah = rataTengah;
        repaint();
    }

    private List<String> pecahBaris(FontMetrics fm, int maxLebar) {
        List<String> baris = new ArrayList<>();
        int batas = Math.max(60, maxLebar);
        for (String paragraf : teks.split("\n")) {
            String[] kata = paragraf.trim().split("\\s+");
            StringBuilder saatIni = new StringBuilder();
            for (String k : kata) {
                if (k.isEmpty()) {
                    continue;
                }
                if (saatIni.length() == 0) {
                    saatIni.append(k);
                } else {
                    String kandidat = saatIni + " " + k;
                    if (fm.stringWidth(kandidat) <= batas) {
                        saatIni.append(' ').append(k);
                    } else {
                        baris.add(saatIni.toString());
                        saatIni.setLength(0);
                        saatIni.append(k);
                    }
                }
            }
            if (saatIni.length() > 0) {
                baris.add(saatIni.toString());
            }
        }
        return baris;
    }

    private int tinggiBaris(FontMetrics fm) {
        return Math.max(fm.getHeight(), (int) Math.ceil(fm.getHeight() * 1.28));
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int targetW = getWidth() > 0 ? getWidth() : lebarIdeal;
        List<String> baris = pecahBaris(fm, targetW);
        int h = Math.max(fm.getHeight(), baris.size() * tinggiBaris(fm));
        return new Dimension(targetW, h);
    }

    @Override
    public Dimension getMinimumSize() {
        Dimension pref = getPreferredSize();
        return new Dimension(120, pref.height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Object hints = Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
        if (hints instanceof Map<?, ?>) {
            g2.addRenderingHints((Map<?, ?>) hints);
        } else {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        }
        g2.setFont(getFont());
        g2.setColor(getForeground());

        FontMetrics fm = g2.getFontMetrics();
        int maxW = Math.max(60, getWidth() - 2);
        List<String> baris = pecahBaris(fm, maxW);
        int step = tinggiBaris(fm);
        int y = fm.getAscent();
        for (String b : baris) {
            int x = rataTengah ? Math.max(0, (getWidth() - fm.stringWidth(b)) / 2) : 0;
            g2.drawString(b, x, y);
            y += step;
        }
        g2.dispose();
    }
}
