package id.soledistrict.view.components;

import id.soledistrict.model.Barang;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Pemuat foto produk dari resources atau berkas lokal dengan penjagaan rasio aspek proporsional,
 * bingkai sudut membulat yang menyatu dengan latar studio foto, serta fallback ilustrasi manual
 * berbasis {@link Graphics2D} apabila berkas gambar tidak tersedia atau gagal dimuat.
 */
public final class AssetGambarUtil {

    private static final Map<String, ImageIcon> CACHE = new ConcurrentHashMap<>();

    private AssetGambarUtil() {
    }

    public static void bersihkanCache() {
        CACHE.clear();
    }

    /**
     * Memuat gambar produk asli dari {@code src/main/resources/images/products/} atau path lokal
     * dengan skala proporsional (tidak gepeng). Jika gagal dimuat, mengembalikan ilustrasi manual fallback.
     *
     * @param barang entitas barang
     * @param lebar lebar target ikon dalam piksel
     * @param tinggi tinggi target ikon dalam piksel
     * @return {@link ImageIcon} siap pakai di Swing
     */
    public static ImageIcon muatGambarProduk(Barang barang, int lebar, int tinggi) {
        String id = barang == null ? "EMPTY" : barang.getId();
        String pathFoto = barang == null ? "" : barang.getPathFoto();
        String key = id + "|" + pathFoto + "|" + lebar + "x" + tinggi;
        return CACHE.computeIfAbsent(key, k -> {
            BufferedImage loaded = cobaMuatGambarBarang(id, pathFoto);
            if (loaded != null) {
                return new ImageIcon(skalaProporsionalMenyatu(loaded, lebar, tinggi));
            }
            return new ImageIcon(renderPlaceholderEditorial(barang, lebar, tinggi, false));
        });
    }

    /**
     * Memuat pratinjau langsung dari path berkas lokal atau resource classpath (dipakai form admin).
     */
    public static ImageIcon muatPreviewPath(String pathFoto, String labelFallback, int lebar, int tinggi) {
        BufferedImage loaded = cobaMuatGambarBarang(labelFallback, pathFoto);
        if (loaded != null) {
            return new ImageIcon(skalaProporsionalMenyatu(loaded, lebar, tinggi));
        }
        return new ImageIcon(renderPlaceholderEditorial(null, lebar, tinggi, false, labelFallback, "Sneakers"));
    }

    /**
     * Menghasilkan visual sepatu hero berlatar transparan yang menyatu mulus di atas gradasi editorial.
     * Memuat foto sepatu asli {@code images/banners/hero-sneaker.png} dengan rasio aspek proporsional,
     * dan tetap menyediakan ilustrasi manual sebagai fallback bila berkas hero tidak tersedia.
     */
    public static BufferedImage buatVisualHeroMenyatu(int lebar, int tinggi) {
        int lw = Math.max(120, lebar);
        int lh = Math.max(120, tinggi);
        BufferedImage img = new BufferedImage(lw, lh, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        float cx = lw * 0.50f;
        float cy = lh * 0.48f;
        RadialGradientPaint halo = new RadialGradientPaint(
                new Point2D.Float(cx, cy),
                Math.min(lw, lh) * 0.48f,
                new float[] {0f, 0.65f, 1f},
                new Color[] {new Color(255, 250, 243, 195), new Color(233, 219, 202, 75), new Color(233, 219, 202, 0)});
        g2.setPaint(halo);
        g2.fillOval((int) (cx - lw * 0.48), (int) (cy - lh * 0.46), (int) (lw * 0.96), (int) (lh * 0.92));

        // Bayangan studio lembut di bawah sepatu
        g2.setColor(new Color(164, 138, 112, 52));
        g2.fillOval((int) (lw * 0.14), (int) (lh * 0.72), (int) (lw * 0.72), (int) (lh * 0.13));
        g2.setColor(new Color(25, 24, 22, 48));
        g2.fillOval((int) (lw * 0.22), (int) (lh * 0.75), (int) (lw * 0.56), (int) (lh * 0.08));

        BufferedImage heroFoto = cobaMuatClasspath("images/banners/hero-sneaker.png");
        if (heroFoto != null) {
            double maxW = lw * 0.80;
            double maxH = lh * 0.60;
            double scale = Math.min(maxW / heroFoto.getWidth(), maxH / heroFoto.getHeight());
            int dw = Math.max(1, (int) Math.round(heroFoto.getWidth() * scale));
            int dh = Math.max(1, (int) Math.round(heroFoto.getHeight() * scale));
            int dx = (lw - dw) / 2;
            int dy = (int) Math.round(lh * 0.47 - dh / 2.0);

            Graphics2D gRot = (Graphics2D) g2.create();
            gRot.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            gRot.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            gRot.rotate(Math.toRadians(-8), lw * 0.50, lh * 0.48);
            gRot.drawImage(heroFoto, dx, dy, dw, dh, null);
            gRot.dispose();
        } else {
            g2.rotate(Math.toRadians(-11), cx, cy);
            gambarSiluetSepatu(g2, (int) (lw * 0.13), (int) (lh * 0.27),
                    (int) (lw * 0.74), (int) (lh * 0.44),
                    new Color(0xF8F2E8), ThemeSoleDistrict.SOFT_BLACK, ThemeSoleDistrict.BURNT_ORANGE,
                    new Color(0xD8C1A5), "Sneakers");
        }
        g2.dispose();
        return img;
    }

    /**
     * Mencoba memuat berkas foto dari path absolut/relatif lokal, path resource classpath,
     * serta pola otomatis berdasarkan ID barang di folder {@code images/products/} atau {@code images/}.
     */
    static BufferedImage cobaMuatGambarBarang(String barangId, String pathFoto) {
        if (pathFoto != null && !pathFoto.isBlank()) {
            BufferedImage dariPath = cobaMuatTunggal(pathFoto.trim());
            if (dariPath != null) {
                return dariPath;
            }
        }
        if (barangId != null && !barangId.isBlank()) {
            String kode = barangId.trim().toUpperCase();
            String[] kandidat = {
                "images/products/" + kode + ".png",
                "images/products/" + kode + ".jpg",
                "images/products/" + kode + ".jpeg",
                "images/" + kode + ".png",
                "images/" + kode + ".jpg"
            };
            for (String path : kandidat) {
                BufferedImage img = cobaMuatClasspath(path);
                if (img != null) {
                    return img;
                }
            }
        }
        return null;
    }

    private static BufferedImage cobaMuatTunggal(String pathFoto) {
        try {
            File f = new File(pathFoto);
            if (f.exists() && f.isFile()) {
                BufferedImage img = ImageIO.read(f);
                if (img != null) {
                    return img;
                }
            }
        } catch (IOException ignored) {
            // Lanjut cek classpath
        }
        return cobaMuatClasspath(pathFoto);
    }

    private static BufferedImage cobaMuatClasspath(String path) {
        try {
            String resPath = path.startsWith("/") ? path : "/" + path;
            try (InputStream is = AssetGambarUtil.class.getResourceAsStream(resPath)) {
                if (is != null) {
                    return ImageIO.read(is);
                }
            }
        } catch (IOException ignored) {
            return null;
        }
        return null;
    }

    /**
     * Menskalakan foto secara seragam ({@code scaleX == scaleY}) agar rasio aspek asli 100% terjaga
     * (tidak gepeng), dibingkai sudut membulat dengan latar studio yang serasi dengan sudut foto.
     */
    static BufferedImage skalaProporsionalMenyatu(BufferedImage src, int targetW, int targetH) {
        int tw = Math.max(32, targetW);
        int th = Math.max(32, targetH);
        BufferedImage canvas = new BufferedImage(tw, th, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = canvas.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        RoundRectangle2D.Double clip = new RoundRectangle2D.Double(0, 0, tw, th, 12, 12);
        g2.setClip(clip);

        Color latarSudut = deteksiLatarSudut(src);
        if (latarSudut != null) {
            g2.setColor(latarSudut);
            g2.fillRect(0, 0, tw, th);
        } else {
            g2.setPaint(new GradientPaint(0, 0, ThemeSoleDistrict.IVORY_MIST, tw, th, ThemeSoleDistrict.SOFT_SAND));
            g2.fillRect(0, 0, tw, th);
        }

        int pad = latarSudut == null ? Math.max(6, Math.min(tw, th) / 16) : 2;
        int availW = Math.max(1, tw - pad * 2);
        int availH = Math.max(1, th - pad * 2);

        double rasio = Math.min((double) availW / src.getWidth(), (double) availH / src.getHeight());
        int w = Math.max(1, (int) Math.round(src.getWidth() * rasio));
        int h = Math.max(1, (int) Math.round(src.getHeight() * rasio));
        int x = (tw - w) / 2;
        int y = (th - h) / 2;

        g2.drawImage(src, x, y, w, h, null);

        // Garis tepi super halus agar menyatu di atas kartu putih maupun cream
        g2.setClip(null);
        g2.setColor(new Color(223, 211, 195, 130));
        g2.setStroke(new BasicStroke(1.0f));
        g2.draw(new RoundRectangle2D.Double(0.5, 0.5, tw - 1.0, th - 1.0, 12, 12));

        g2.dispose();
        return canvas;
    }

    /**
     * Mengambil warna sudut foto jika keempat sudut bersifat opak dan senada (studio background),
     * atau {@code null} jika gambar memiliki latar transparan (seperti PNG potongan).
     */
    private static Color deteksiLatarSudut(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        if (w < 4 || h < 4) {
            return null;
        }
        int[] samples = {
            img.getRGB(1, 1),
            img.getRGB(w - 2, 1),
            img.getRGB(1, h - 2),
            img.getRGB(w - 2, h - 2)
        };
        int rSum = 0, gSum = 0, bSum = 0;
        for (int argb : samples) {
            int alpha = (argb >>> 24) & 0xFF;
            if (alpha < 245) {
                return null;
            }
            rSum += (argb >> 16) & 0xFF;
            gSum += (argb >> 8) & 0xFF;
            bSum += argb & 0xFF;
        }
        return new Color(rSum / 4, gSum / 4, bSum / 4);
    }

    private static BufferedImage renderPlaceholderEditorial(Barang barang, int lebar, int tinggi, boolean transparan) {
        String id = barang == null ? "SD" : barang.getId();
        String kategori = barang == null ? "Sneakers" : barang.getKategori().getNama();
        return renderPlaceholderEditorial(barang, lebar, tinggi, transparan, id, kategori);
    }

    private static BufferedImage renderPlaceholderEditorial(Barang barang, int lebar, int tinggi,
                                                            boolean transparan, String labelKode, String kategori) {
        BufferedImage img = new BufferedImage(Math.max(48, lebar), Math.max(48, tinggi), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int seed = Math.abs((labelKode == null ? "SD" : labelKode).hashCode());
        Color[] paletUpper = {
            new Color(0xF7F1E7), new Color(0xEAE0D1), new Color(0x2B2825),
            new Color(0xDCC9B0), new Color(0x3B4B3E), new Color(0x6D4D3B)
        };
        Color[] paletAksen = {
            ThemeSoleDistrict.BURNT_ORANGE, ThemeSoleDistrict.SOFT_BLACK,
            ThemeSoleDistrict.EARTH_TAUPE, new Color(0x8C3B1F), new Color(0x2C3E50), new Color(0x4E5D46)
        };
        Color upper = paletUpper[seed % paletUpper.length];
        Color aksen = paletAksen[(seed / 3) % paletAksen.length];
        Color panel = upper.equals(new Color(0x2B2825)) ? new Color(0xEFE5D6) : ThemeSoleDistrict.SOFT_BLACK;
        Color outsole = new Color(0xC9AF8E);

        if (!transparan) {
            g2.setClip(new RoundRectangle2D.Double(0, 0, lebar, tinggi, 12, 12));
            g2.setPaint(new GradientPaint(0, 0, ThemeSoleDistrict.IVORY_MIST, lebar, tinggi, ThemeSoleDistrict.SOFT_SAND));
            g2.fillRect(0, 0, lebar, tinggi);

            RadialGradientPaint light = new RadialGradientPaint(
                    new Point2D.Float(lebar * 0.5f, tinggi * 0.42f),
                    Math.max(lebar, tinggi) * 0.6f,
                    new float[] {0f, 1f},
                    new Color[] {new Color(255, 252, 247, 175), new Color(233, 219, 202, 0)});
            g2.setPaint(light);
            g2.fillRect(0, 0, lebar, tinggi);
        }

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.20f));
        g2.setColor(ThemeSoleDistrict.SOFT_BLACK);
        g2.fillOval((int) (lebar * 0.16), (int) (tinggi * 0.68), (int) (lebar * 0.68), (int) (tinggi * 0.11));
        g2.setComposite(AlphaComposite.SrcOver);

        gambarSiluetSepatu(g2, (int) (lebar * 0.14), (int) (tinggi * 0.28),
                (int) (lebar * 0.72), (int) (tinggi * 0.44), upper, panel, aksen, outsole, kategori);

        if (lebar >= 120) {
            g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(9, lebar / 24)));
            g2.setColor(new Color(112, 103, 92, 165));
            String teks = (barang != null ? barang.getMerek().getNama().toUpperCase() + " • " : "") + "FALLBACK VISUAL";
            g2.drawString(teks, 12, tinggi - 10);
        }

        g2.dispose();
        return img;
    }

    private static void gambarSiluetSepatu(Graphics2D g2, int x, int y, int w, int h,
                                           Color upper, Color panel, Color aksen, Color outsole, String kategori) {
        boolean boot = "Outdoor".equalsIgnoreCase(kategori);
        boolean formal = "Formal".equalsIgnoreCase(kategori);
        double tinggiKerah = boot ? 0.08 : (formal ? 0.30 : 0.20);

        GeneralPath badan = new GeneralPath();
        badan.moveTo(x + w * 0.08, y + h * 0.76);
        badan.lineTo(x + w * 0.08, y + h * tinggiKerah);
        badan.quadTo(x + w * 0.24, y + h * (tinggiKerah + 0.18), x + w * 0.38, y + h * 0.22);
        badan.lineTo(x + w * 0.64, y + h * 0.46);
        badan.quadTo(x + w * 0.94, y + h * 0.50, x + w * 0.94, y + h * 0.74);
        badan.lineTo(x + w * 0.08, y + h * 0.76);
        badan.closePath();

        g2.setColor(upper);
        g2.fill(badan);

        g2.setColor(panel);
        g2.fillRoundRect((int) (x + w * 0.08), (int) (y + h * 0.46), (int) (w * 0.20), (int) (h * 0.28), 10, 10);
        g2.fillArc((int) (x + w * 0.68), (int) (y + h * 0.50), (int) (w * 0.26), (int) (h * 0.42), 0, 140);

        g2.setColor(aksen);
        g2.setStroke(new BasicStroke(Math.max(3f, w * 0.032f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine((int) (x + w * 0.26), (int) (y + h * 0.60), (int) (x + w * 0.66), (int) (y + h * 0.49));
        if (!formal) {
            g2.setStroke(new BasicStroke(Math.max(2f, w * 0.018f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine((int) (x + w * 0.42), (int) (y + h * 0.32), (int) (x + w * 0.52), (int) (y + h * 0.36));
            g2.drawLine((int) (x + w * 0.47), (int) (y + h * 0.38), (int) (x + w * 0.57), (int) (y + h * 0.42));
        }

        g2.setColor(new Color(0xFAF6F0));
        g2.fillRoundRect((int) (x + w * 0.06), (int) (y + h * 0.72), (int) (w * 0.89), (int) (h * 0.14), 12, 12);

        g2.setColor(outsole);
        g2.fillRoundRect((int) (x + w * 0.06), (int) (y + h * 0.83), (int) (w * 0.89), (int) (h * 0.09), 8, 8);

        g2.setColor(new Color(25, 24, 22, 95));
        g2.setStroke(new BasicStroke(1.3f));
        g2.draw(badan);
    }
}
