package id.soledistrict.view.admin;

import id.soledistrict.driver.AdminDriver;
import id.soledistrict.model.Barang;
import id.soledistrict.model.VarianBarang;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.SearchField;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Modul inventaris varian sepatu: menampilkan stok fisik, reservasi, tersedia, dan status
 * beserta penyesuaian stok fisik aman (tidak boleh di bawah reservasi aktif).
 */
public class AdminInventarisPanel extends JPanel {

    private static class BarisInv {
        final Barang barang;
        final VarianBarang varian;

        BarisInv(Barang barang, VarianBarang varian) {
            this.barang = barang;
            this.varian = varian;
        }
    }

    private final AdminDriver driver;
    private final Runnable onDataBerubah;

    private final JLabel lblRingkasan = new JLabel();
    private final SearchField tfCari = new SearchField("Cari SKU, produk, atau warna...", 20);
    private final JComboBox<String> cbFilter = new JComboBox<>(
            new String[] {"Semua Varian", "Stok Menipis (<= 5)", "Stok Habis (0)", "Ada Reservasi"});
    private final DefaultTableModel model;
    private final JTable tabel;

    private List<BarisInv> semuaBaris = Collections.emptyList();
    private List<BarisInv> tampilBaris = Collections.emptyList();

    public AdminInventarisPanel(AdminDriver driver, Runnable onDataBerubah) {
        this.driver = driver;
        this.onDataBerubah = onDataBerubah;

        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(20, 26, 26, 26));

        JPanel atas = new JPanel(new BorderLayout(0, 10));
        atas.setOpaque(false);

        lblRingkasan.setFont(ThemeSoleDistrict.fontBodyBold(13));
        lblRingkasan.setForeground(ThemeSoleDistrict.MUTED_BROWN);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.setOpaque(false);
        tfCari.setPreferredSize(new Dimension(250, 36));
        ThemeSoleDistrict.gayaCombo(cbFilter);
        cbFilter.setPreferredSize(new Dimension(176, 36));
        EditorialButton btnCari = new EditorialButton("Cari", EditorialButton.Gaya.OUTLINE);
        btnCari.addActionListener(e -> renderTabel());
        tfCari.addActionListener(e -> renderTabel());
        cbFilter.addActionListener(e -> renderTabel());
        kiri.add(tfCari);
        kiri.add(cbFilter);
        kiri.add(btnCari);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        EditorialButton btnSesuaikan = new EditorialButton("Sesuaikan Stok Fisik", EditorialButton.Gaya.PRIMARY);
        btnSesuaikan.addActionListener(e -> sesuaikanStokTerpilih());
        kanan.add(btnSesuaikan);

        toolbar.add(kiri, BorderLayout.WEST);
        toolbar.add(kanan, BorderLayout.EAST);

        atas.add(lblRingkasan, BorderLayout.NORTH);
        atas.add(toolbar, BorderLayout.SOUTH);

        model = new DefaultTableModel(
                new Object[] {"SKU", "Produk", "Warna", "EU", "Stok Fisik", "Reservasi", "Tersedia", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(model);
        ThemeSoleDistrict.gayaTabel(tabel);

        CardPanel card = new CardPanel(new BorderLayout(), ThemeSoleDistrict.PURE_WHITE, 14);
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        card.add(ThemeSoleDistrict.bungkusScrollHalus(tabel), BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);
    }

    public void muatData(List<Barang> barangList) {
        List<BarisInv> semua = new ArrayList<>();
        int habis = 0, menipis = 0, reservasi = 0;
        for (Barang b : barangList) {
            for (VarianBarang v : b.getDaftarVarian()) {
                semua.add(new BarisInv(b, v));
                if (v.getStokTersedia() <= 0) habis++;
                else if (v.isStokMenipis(VarianBarang.AMBANG_STOK_MENIPIS_DEFAULT)) menipis++;
                reservasi += v.getStokReservasi();
            }
        }
        this.semuaBaris = semua;
        lblRingkasan.setText("Total SKU: " + semua.size()
                + "   •   Habis: " + habis
                + "   •   Menipis (<=5): " + menipis
                + "   •   Total Unit Direservasi: " + reservasi + " pasang");
        renderTabel();
    }

    private void renderTabel() {
        String q = tfCari.getText() == null ? "" : tfCari.getText().trim().toLowerCase();
        int idxFilter = cbFilter.getSelectedIndex();

        List<BarisInv> hasil = new ArrayList<>();
        for (BarisInv b : semuaBaris) {
            boolean cocokCari = q.isEmpty()
                    || b.varian.getSku().toLowerCase().contains(q)
                    || b.barang.getNama().toLowerCase().contains(q)
                    || b.varian.getWarna().toLowerCase().contains(q);
            if (!cocokCari) continue;

            if (idxFilter == 1 && !b.varian.isStokMenipis(VarianBarang.AMBANG_STOK_MENIPIS_DEFAULT)) continue;
            if (idxFilter == 2 && b.varian.getStokTersedia() > 0) continue;
            if (idxFilter == 3 && b.varian.getStokReservasi() <= 0) continue;

            hasil.add(b);
        }
        this.tampilBaris = hasil;

        model.setRowCount(0);
        for (BarisInv bi : tampilBaris) {
            VarianBarang v = bi.varian;
            String status = v.getStokTersedia() <= 0
                    ? "HABIS"
                    : (v.isStokMenipis(VarianBarang.AMBANG_STOK_MENIPIS_DEFAULT) ? "MENIPIS" : "AMAN");
            model.addRow(new Object[] {
                v.getSku(), bi.barang.getNama(), v.getWarna(), "EU " + v.getUkuran(),
                v.getStokFisik(), v.getStokReservasi(), v.getStokTersedia(), status
            });
        }
    }

    private void sesuaikanStokTerpilih() {
        int r = tabel.getSelectedRow();
        if (r < 0 || r >= tampilBaris.size()) {
            JOptionPane.showMessageDialog(this, "Pilih baris SKU varian terlebih dahulu.",
                    "Inventaris", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BarisInv bi = tampilBaris.get(r);
        VarianBarang v = bi.varian;

        String input = JOptionPane.showInputDialog(this,
                "Sesuaikan stok fisik untuk " + bi.barang.getNama() + " (" + v.getSku() + ")\n"
                        + "Stok fisik saat ini: " + v.getStokFisik()
                        + " | Reservasi aktif: " + v.getStokReservasi() + "\n"
                        + "Masukkan jumlah stok fisik baru (minimal " + v.getStokReservasi() + "):",
                String.valueOf(v.getStokFisik()));
        if (input == null) {
            return;
        }
        try {
            int baru = Integer.parseInt(input.trim());
            driver.sesuaikanStok(v.getId(), baru);
            onDataBerubah.run();
            JOptionPane.showMessageDialog(this, "Stok fisik " + v.getSku() + " berhasil diubah menjadi " + baru + ".",
                    "Stok Diperbarui", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Masukkan angka bulat yang valid.",
                    "Validasi Stok", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Penyesuaian Ditolak", JOptionPane.WARNING_MESSAGE);
        }
    }
}
