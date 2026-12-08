package id.soledistrict.view.theme;

import id.soledistrict.view.components.EditorialScrollBarUI;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/**
 * Sistem desain terpusat "Urban Streetwear × Warm Editorial" untuk SOLEDISTRICT.
 * Menggunakan Nimbus Look and Feel yang dikustomisasi dengan palet warna hangat dan tipografi terukur.
 */
public final class ThemeSoleDistrict {

    // Token warna resmi Urban Streetwear × Warm Editorial
    public static final Color IVORY_MIST = new Color(0xF9F4EC);
    public static final Color WARM_CREAM = new Color(0xF5EFE6);
    public static final Color SOFT_SAND = new Color(0xE9DBCA);
    public static final Color NATURAL_BEIGE = new Color(0xCEB69A);
    public static final Color EARTH_TAUPE = new Color(0xA48A70);
    public static final Color BURNT_ORANGE = new Color(0xC65E2A);
    public static final Color BURNT_ORANGE_DARK = new Color(0xA94C1E);
    public static final Color SOFT_BLACK = new Color(0x191816);
    public static final Color SOFT_BLACK_HOVER = new Color(0x322E29);
    public static final Color PURE_WHITE = new Color(0xFFFFFF);
    public static final Color MUTED_BROWN = new Color(0x70675C);

    // Warna status semantik (selalu dipasangkan dengan teks/ikon, tidak warna saja)
    public static final Color STATUS_SUCCESS_BG = new Color(0xE6F2EA);
    public static final Color STATUS_SUCCESS_FG = new Color(0x1E6B3A);
    public static final Color STATUS_WARNING_BG = new Color(0xFCEFE3);
    public static final Color STATUS_WARNING_FG = new Color(0x9A4717);
    public static final Color STATUS_DANGER_BG = new Color(0xFCE8E6);
    public static final Color STATUS_DANGER_FG = new Color(0xA6261E);
    public static final Color BORDER_HALUS = new Color(0xDFD3C3);

    private static final Set<String> FONT_TERSEDIA = new HashSet<>(
            Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));

    private static final String FAMILY_SANS = pilihFont("DM Sans", "Inter", "Segoe UI", "SansSerif");
    private static final String FAMILY_SERIF = pilihFont("Playfair Display", "Georgia", "Serif");
    private static final String FAMILY_BRAND = pilihFont("Barlow Condensed", "Impact", "Segoe UI", "SansSerif");

    private static final Font DM_SANS_REGULAR = muatFontResource("/fonts/DMSans-Regular.ttf", Font.PLAIN);
    private static final Font DM_SANS_MEDIUM = muatFontResource("/fonts/DMSans-Medium.ttf", Font.PLAIN);
    private static final Font DM_SANS_SEMIBOLD = muatFontResource("/fonts/DMSans-SemiBold.ttf", Font.BOLD);
    private static final Font DM_SANS_BOLD = muatFontResource("/fonts/DMSans-Bold.ttf", Font.BOLD);

    private ThemeSoleDistrict() {
    }

    /**
     * Memasang Nimbus Look and Feel dan menyelaraskan token warna dasar UIManager,
     * tipografi DM Sans, serta scrollbar minimalis modern secara global.
     * Harus dipanggil sekali sebelum komponen GUI dibuat.
     */
    public static void pasangNimbus() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
            // Fallback ke Look and Feel sistem bila Nimbus tidak tersedia
        }
        UIManager.put("control", WARM_CREAM);
        UIManager.put("nimbusBase", EARTH_TAUPE);
        UIManager.put("nimbusFocus", BURNT_ORANGE);
        UIManager.put("nimbusLightBackground", PURE_WHITE);
        UIManager.put("nimbusSelectionBackground", SOFT_SAND);
        UIManager.put("nimbusSelectedText", SOFT_BLACK);
        UIManager.put("text", SOFT_BLACK);
        UIManager.put("OptionPane.background", WARM_CREAM);
        UIManager.put("Panel.background", WARM_CREAM);

        Font defaultBody = fontBody(13);
        UIManager.put("defaultFont", defaultBody);
        UIManager.put("Label.font", defaultBody);
        UIManager.put("Button.font", fontSemiBold(13));
        UIManager.put("TextField.font", defaultBody);
        UIManager.put("PasswordField.font", defaultBody);
        UIManager.put("TextArea.font", defaultBody);
        UIManager.put("ComboBox.font", defaultBody);
        UIManager.put("CheckBox.font", fontMedium(12));
        UIManager.put("Table.font", defaultBody);
        UIManager.put("TableHeader.font", fontSemiBold(12));
        UIManager.put("OptionPane.messageFont", defaultBody);
        UIManager.put("OptionPane.buttonFont", fontSemiBold(13));
        UIManager.put("ScrollBarUI", EditorialScrollBarUI.class.getName());
    }

    public static Font fontBrand(int size) {
        return new Font(FAMILY_BRAND, Font.BOLD | Font.ITALIC, size);
    }

    public static Font fontEditorial(int size) {
        return new Font(FAMILY_SERIF, Font.ITALIC, size);
    }

    public static Font fontEditorialBold(int size) {
        return new Font(FAMILY_SERIF, Font.BOLD | Font.ITALIC, size);
    }

    public static Font fontHeading(int size) {
        return DM_SANS_BOLD.deriveFont((float) size);
    }

    public static Font fontBody(int size) {
        return DM_SANS_REGULAR.deriveFont((float) size);
    }

    public static Font fontMedium(int size) {
        return DM_SANS_MEDIUM.deriveFont((float) size);
    }

    public static Font fontSemiBold(int size) {
        return DM_SANS_SEMIBOLD.deriveFont((float) size);
    }

    public static Font fontBodyBold(int size) {
        return DM_SANS_BOLD.deriveFont((float) size);
    }

    public static Font fontMono(int size) {
        return new Font("Monospaced", Font.PLAIN, size);
    }

    /**
     * Membuat komponen paragraf multi-baris transparan berbasis {@link id.soledistrict.view.components.EditorialParagraph}
     * yang membungkus kata otomatis mengikuti lebar kontainer tanpa risiko teks terpotong.
     */
    public static id.soledistrict.view.components.EditorialParagraph buatParagraf(
            String teks, int ukuranFont, Color warna) {
        return new id.soledistrict.view.components.EditorialParagraph(teks, fontBody(ukuranFont), warna, 440);
    }

    public static Border borderInput() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_HALUS, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12));
    }

    public static void gayaInput(JTextField field) {
        field.setFont(fontBody(13));
        field.setBackground(PURE_WHITE);
        field.setForeground(SOFT_BLACK);
        field.setCaretColor(SOFT_BLACK);
        field.setBorder(borderInput());
    }

    public static void gayaPassword(JPasswordField field) {
        field.setFont(fontBody(13));
        field.setBackground(PURE_WHITE);
        field.setForeground(SOFT_BLACK);
        field.setCaretColor(SOFT_BLACK);
        field.setBorder(borderInput());
    }

    public static void gayaTextArea(JTextArea area) {
        area.setFont(fontBody(13));
        area.setBackground(PURE_WHITE);
        area.setForeground(SOFT_BLACK);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
    }

    public static void gayaCombo(JComboBox<?> combo) {
        combo.setFont(fontBody(13));
        combo.setBackground(PURE_WHITE);
        combo.setForeground(SOFT_BLACK);
        combo.setOpaque(false);
        combo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        combo.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 4));
        combo.setUI(new EditorialComboBoxUI());
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(fontBody(13));
                setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                if (isSelected) {
                    setBackground(SOFT_SAND);
                    setForeground(SOFT_BLACK);
                } else {
                    setBackground(PURE_WHITE);
                    setForeground(SOFT_BLACK);
                }
                return this;
            }
        });
    }

    private static final class EditorialComboBoxUI extends BasicComboBoxUI {
        @Override
        protected void installDefaults() {
            super.installDefaults();
            padding = new Insets(0, 0, 0, 0);
        }

        @Override
        protected JButton createArrowButton() {
            JButton btn = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                    double cx = getWidth() / 2.0;
                    double cy = getHeight() / 2.0;
                    Path2D.Double chevron = new Path2D.Double();
                    chevron.moveTo(cx - 4.0, cy - 2.0);
                    chevron.lineTo(cx, cy + 2.5);
                    chevron.lineTo(cx + 4.0, cy - 2.0);
                    g2.setColor(MUTED_BROWN);
                    g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.draw(chevron);
                    g2.dispose();
                }
            };
            btn.setOpaque(false);
            btn.setContentAreaFilled(false);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setPreferredSize(new Dimension(28, 28));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return btn;
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = (BasicComboPopup) super.createPopup();
            popup.setBorder(BorderFactory.createLineBorder(BORDER_HALUS, 1));
            return popup;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            double pad = 1.0;
            double rw = Math.max(2.0, c.getWidth() - pad * 2.0);
            double rh = Math.max(2.0, c.getHeight() - pad * 2.0);
            RoundRectangle2D.Double box = new RoundRectangle2D.Double(pad, pad, rw, rh, 10.0, 10.0);
            g2.setColor(PURE_WHITE);
            g2.fill(box);
            g2.setColor(c.hasFocus() ? BURNT_ORANGE : BORDER_HALUS);
            g2.setStroke(new BasicStroke(c.hasFocus() ? 1.4f : 1.1f));
            g2.draw(box);
            g2.dispose();

            Rectangle r = rectangleForCurrentValue();
            paintCurrentValue(g, r, false);
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            // Latar membulat sudah digambar di paint()
        }

        @Override
        protected Rectangle rectangleForCurrentValue() {
            Insets insets = comboBox.getInsets();
            int arrowW = 28;
            return new Rectangle(
                    insets.left + 2,
                    insets.top,
                    Math.max(0, comboBox.getWidth() - insets.left - insets.right - arrowW),
                    Math.max(0, comboBox.getHeight() - insets.top - insets.bottom));
        }
    }

    public static void gayaTabel(JTable table) {
        table.setFont(fontBody(13));
        table.setRowHeight(36);
        table.setBackground(PURE_WHITE);
        table.setForeground(SOFT_BLACK);
        table.setGridColor(new Color(0xEFE6DA));
        table.setSelectionBackground(SOFT_SAND);
        table.setSelectionForeground(SOFT_BLACK);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new java.awt.Dimension(8, 4));
        table.getTableHeader().setFont(fontSemiBold(12));
        table.getTableHeader().setBackground(IVORY_MIST);
        table.getTableHeader().setForeground(MUTED_BROWN);
        table.getTableHeader().setReorderingAllowed(false);
    }

    public static JScrollPane bungkusScrollHalus(JComponent view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setViewportBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUI(new EditorialScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new EditorialScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.getHorizontalScrollBar().setUnitIncrement(18);
        if (view instanceof JTable) {
            sp.setColumnHeaderView(((JTable) view).getTableHeader());
            sp.getColumnHeader().setOpaque(false);
        }
        return sp;
    }

    private static Font muatFontResource(String resourcePath, int fallbackStyle) {
        try (InputStream is = ThemeSoleDistrict.class.getResourceAsStream(resourcePath)) {
            if (is != null) {
                Font f = Font.createFont(Font.TRUETYPE_FONT, is);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
                return f;
            }
        } catch (Exception ignored) {
            // Fallback ke font sistem jika berkas resource gagal dibaca
        }
        return new Font(FAMILY_SANS, fallbackStyle, 13);
    }

    private static String pilihFont(String... kandidat) {
        for (String k : kandidat) {
            if (FONT_TERSEDIA.contains(k)) {
                return k;
            }
        }
        return "SansSerif";
    }
}
