package id.soledistrict.view.components;

import id.soledistrict.model.Barang;
import id.soledistrict.util.FormatUtil;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Kartu produk bergaya editorial hangat yang menampilkan foto sepatu asli dari resources
 * dengan rasio aspek terjaga (tidak gepeng), badge promo, tombol wishlist proporsional,
 * dan fallback ilustrasi manual otomatis apabila foto tidak tersedia.
 */
public class ProductCard extends CardPanel {

    public ProductCard(Barang barang, boolean diWishlist,
                       Consumer<Barang> aksiBukaDetail,
                       Consumer<Barang> aksiToggleWishlist) {
        super(new BorderLayout(0, 10), ThemeSoleDistrict.PURE_WHITE, 14);
        setPreferredSize(new Dimension(252, 368));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 14, 12));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel areaFoto = new JPanel(new BorderLayout(0, 8));
        areaFoto.setOpaque(false);

        JPanel barAtas = new JPanel(new BorderLayout());
        barAtas.setOpaque(false);

        if (barang.hitungNominalDiskon() > 0 && barang.getPromoAktif() != null) {
            barAtas.add(StatusBadge.promo(barang.getPromoAktif().getLabelSingkat()), BorderLayout.WEST);
        } else {
            JLabel kat = new JLabel(barang.getKategori().getNama().toUpperCase());
            kat.setFont(ThemeSoleDistrict.fontBodyBold(10));
            kat.setForeground(ThemeSoleDistrict.MUTED_BROWN);
            barAtas.add(kat, BorderLayout.WEST);
        }

        EditorialButton btnWish = new EditorialButton(
                "",
                diWishlist ? EditorialButton.Gaya.ACCENT : EditorialButton.Gaya.OUTLINE);
        btnWish.setIcon(EditorialIcons.heart(14,
                diWishlist ? ThemeSoleDistrict.PURE_WHITE : ThemeSoleDistrict.SOFT_BLACK, diWishlist));
        btnWish.setMargin(new Insets(0, 0, 0, 0));
        btnWish.setPreferredSize(new Dimension(32, 32));
        btnWish.setToolTipText(diWishlist ? "Hapus dari Wishlist" : "Simpan ke Wishlist");
        btnWish.addActionListener(e -> {
            if (aksiToggleWishlist != null) {
                aksiToggleWishlist.accept(barang);
            }
        });
        barAtas.add(btnWish, BorderLayout.EAST);

        JLabel lblFoto = new JLabel(AssetGambarUtil.muatGambarProduk(barang, 224, 186));
        lblFoto.setHorizontalAlignment(JLabel.CENTER);

        areaFoto.add(barAtas, BorderLayout.NORTH);
        areaFoto.add(lblFoto, BorderLayout.CENTER);
        add(areaFoto, BorderLayout.CENTER);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(BorderFactory.createEmptyBorder(2, 2, 0, 2));

        JLabel lblMerek = new JLabel(barang.getMerek().getNama() + " • " + barang.getKategori().getNama());
        lblMerek.setFont(ThemeSoleDistrict.fontBody(11));
        lblMerek.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        lblMerek.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblNama = new JLabel(barang.getNama());
        lblNama.setFont(ThemeSoleDistrict.fontHeading(14));
        lblNama.setForeground(ThemeSoleDistrict.SOFT_BLACK);
        lblNama.setAlignmentX(LEFT_ALIGNMENT);

        JPanel panelHarga = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelHarga.setOpaque(false);
        panelHarga.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblHargaAkhir = new JLabel(FormatUtil.rupiah(barang.hitungHargaAkhir()));
        lblHargaAkhir.setFont(ThemeSoleDistrict.fontBodyBold(14));
        lblHargaAkhir.setForeground(barang.hitungNominalDiskon() > 0
                ? ThemeSoleDistrict.BURNT_ORANGE : ThemeSoleDistrict.SOFT_BLACK);
        panelHarga.add(lblHargaAkhir);

        if (barang.hitungNominalDiskon() > 0) {
            JLabel lblAsli = new JLabel("<html><strike>" + FormatUtil.rupiah(barang.getHargaAsli()) + "</strike></html>");
            lblAsli.setFont(ThemeSoleDistrict.fontBody(11));
            lblAsli.setForeground(ThemeSoleDistrict.MUTED_BROWN);
            panelHarga.add(lblAsli);
        }

        int stok = barang.getTotalStokTersedia();
        JLabel lblStok = new JLabel(stok > 0 ? "Tersedia " + stok + " pasang" : "Stok habis");
        lblStok.setFont(ThemeSoleDistrict.fontBody(11));
        lblStok.setForeground(stok > 0 ? ThemeSoleDistrict.MUTED_BROWN : ThemeSoleDistrict.STATUS_DANGER_FG);
        lblStok.setAlignmentX(LEFT_ALIGNMENT);

        info.add(lblMerek);
        info.add(Box.createVerticalStrut(3));
        info.add(lblNama);
        info.add(Box.createVerticalStrut(6));
        info.add(panelHarga);
        info.add(Box.createVerticalStrut(4));
        info.add(lblStok);

        add(info, BorderLayout.SOUTH);

        MouseAdapter klikDanHover = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setHovered(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setHovered(false);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (aksiBukaDetail != null) {
                    aksiBukaDetail.accept(barang);
                }
            }
        };
        addMouseListener(klikDanHover);
        lblFoto.addMouseListener(klikDanHover);
        info.addMouseListener(klikDanHover);
    }
}
