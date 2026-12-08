package id.soledistrict.view.customer;

import id.soledistrict.model.Barang;
import id.soledistrict.model.Wishlist;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.ProductCard;
import id.soledistrict.view.components.WrapLayout;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Halaman daftar produk favorit (wishlist) milik akun pelanggan aktif.
 */
public class WishlistPanel extends JPanel {

    private final Consumer<Barang> onBukaDetail;
    private final Consumer<Barang> onToggleWishlist;
    private final Runnable onKeKatalog;
    private final JLabel lblJudul = new JLabel("Wishlist Saya");
    private final JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 18, 18));

    public WishlistPanel(Consumer<Barang> onBukaDetail, Consumer<Barang> onToggleWishlist, Runnable onKeKatalog) {
        this.onBukaDetail = onBukaDetail;
        this.onToggleWishlist = onToggleWishlist;
        this.onKeKatalog = onKeKatalog;

        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(24, 36, 28, 36));

        lblJudul.setFont(ThemeSoleDistrict.fontHeading(22));
        lblJudul.setForeground(ThemeSoleDistrict.SOFT_BLACK);
        add(lblJudul, BorderLayout.NORTH);

        grid.setOpaque(false);
        add(ThemeSoleDistrict.bungkusScrollHalus(grid), BorderLayout.CENTER);
    }

    public void muatData(List<Barang> katalogAktif, Wishlist wishlist) {
        grid.removeAll();
        List<Barang> favorit = katalogAktif.stream()
                .filter(b -> wishlist != null && wishlist.mengandung(b.getId()))
                .collect(Collectors.toList());

        lblJudul.setText("Wishlist Saya (" + favorit.size() + " produk)");

        if (favorit.isEmpty()) {
            CardPanel empty = new CardPanel(new BorderLayout(0, 10), ThemeSoleDistrict.PURE_WHITE, 14);
            empty.setBorder(BorderFactory.createEmptyBorder(36, 48, 36, 48));
            JLabel l1 = new JLabel("Wishlist Anda masih kosong", JLabel.CENTER);
            l1.setFont(ThemeSoleDistrict.fontHeading(16));
            JLabel l2 = new JLabel("Klik ikon hati pada produk di katalog untuk menyimpannya di sini.", JLabel.CENTER);
            l2.setFont(ThemeSoleDistrict.fontBody(13));
            l2.setForeground(ThemeSoleDistrict.MUTED_BROWN);
            JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
            btnWrap.setOpaque(false);
            EditorialButton btn = new EditorialButton("Jelajahi Katalog", EditorialButton.Gaya.PRIMARY);
            btn.addActionListener(e -> onKeKatalog.run());
            btnWrap.add(btn);
            empty.add(l1, BorderLayout.NORTH);
            empty.add(l2, BorderLayout.CENTER);
            empty.add(btnWrap, BorderLayout.SOUTH);
            grid.add(empty);
        } else {
            for (Barang b : favorit) {
                grid.add(new ProductCard(b, true, onBukaDetail, onToggleWishlist));
            }
        }
        revalidate();
        repaint();
    }
}
