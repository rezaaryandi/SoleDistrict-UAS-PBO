package id.soledistrict.view.admin;

import id.soledistrict.driver.AdminDriver;
import id.soledistrict.model.Barang;
import id.soledistrict.model.Kategori;
import id.soledistrict.model.Merek;
import id.soledistrict.util.FormatUtil;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.EditorialTabPane;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Modul CRUD Kategori dan Merek admin dengan pencegahan duplikasi dan proteksi referensi produk.
 */
public class AdminKategoriMerekPanel extends JPanel {

    private final AdminDriver driver;
    private final Runnable onDataBerubah;

    private final DefaultTableModel modelKat;
    private final JTable tblKat;
    private final DefaultTableModel modelMrk;
    private final JTable tblMrk;

    private List<Kategori> daftarKategori = Collections.emptyList();
    private List<Merek> daftarMerek = Collections.emptyList();

    public AdminKategoriMerekPanel(AdminDriver driver, Runnable onDataBerubah) {
        this.driver = driver;
        this.onDataBerubah = onDataBerubah;

        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 26, 26, 26));

        modelKat = new DefaultTableModel(new Object[] {"ID", "Nama Kategori", "Deskripsi", "Jumlah Produk"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblKat = new JTable(modelKat);
        ThemeSoleDistrict.gayaTabel(tblKat);

        modelMrk = new DefaultTableModel(new Object[] {"ID", "Nama Merek", "Negara Asal", "Jumlah Produk"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblMrk = new JTable(modelMrk);
        ThemeSoleDistrict.gayaTabel(tblMrk);

        EditorialTabPane tabs = new EditorialTabPane();
        tabs.addTab("Kategori Sepatu", buatKartuTabel(tblKat), buatAksiKategori());
        tabs.addTab("Merek Sepatu", buatKartuTabel(tblMrk), buatAksiMerek());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buatKartuTabel(JTable tabel) {
        CardPanel card = new CardPanel(new BorderLayout(), ThemeSoleDistrict.PURE_WHITE, 14);
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        card.add(ThemeSoleDistrict.bungkusScrollHalus(tabel), BorderLayout.CENTER);
        return card;
    }

    private JPanel buatAksiKategori() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bar.setOpaque(false);
        EditorialButton btnAdd = new EditorialButton("+ Tambah Kategori", EditorialButton.Gaya.PRIMARY);
        EditorialButton btnEdit = new EditorialButton("Edit", EditorialButton.Gaya.OUTLINE);
        EditorialButton btnDel = new EditorialButton("Hapus", EditorialButton.Gaya.DANGER);

        btnAdd.addActionListener(e -> formKategori(null));
        btnEdit.addActionListener(e -> {
            int r = tblKat.getSelectedRow();
            if (r >= 0 && r < daftarKategori.size()) {
                formKategori(daftarKategori.get(r));
            }
        });
        btnDel.addActionListener(e -> {
            int r = tblKat.getSelectedRow();
            if (r < 0 || r >= daftarKategori.size()) return;
            Kategori k = daftarKategori.get(r);
            if (JOptionPane.showConfirmDialog(this, "Hapus kategori " + k.getNama() + "?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    driver.hapusKategori(k.getId());
                    onDataBerubah.run();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        bar.add(btnEdit);
        bar.add(btnDel);
        bar.add(btnAdd);
        return bar;
    }

    private JPanel buatAksiMerek() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bar.setOpaque(false);
        EditorialButton btnAdd = new EditorialButton("+ Tambah Merek", EditorialButton.Gaya.PRIMARY);
        EditorialButton btnEdit = new EditorialButton("Edit", EditorialButton.Gaya.OUTLINE);
        EditorialButton btnDel = new EditorialButton("Hapus", EditorialButton.Gaya.DANGER);

        btnAdd.addActionListener(e -> formMerek(null));
        btnEdit.addActionListener(e -> {
            int r = tblMrk.getSelectedRow();
            if (r >= 0 && r < daftarMerek.size()) {
                formMerek(daftarMerek.get(r));
            }
        });
        btnDel.addActionListener(e -> {
            int r = tblMrk.getSelectedRow();
            if (r < 0 || r >= daftarMerek.size()) return;
            Merek m = daftarMerek.get(r);
            if (JOptionPane.showConfirmDialog(this, "Hapus merek " + m.getNama() + "?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    driver.hapusMerek(m.getId());
                    onDataBerubah.run();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        bar.add(btnEdit);
        bar.add(btnDel);
        bar.add(btnAdd);
        return bar;
    }

    private void formKategori(Kategori edit) {
        String id = edit != null ? edit.getId() : FormatUtil.buatIdBerikutnya("KAT", daftarKategori.size(), 2);
        JTextField tfNama = new JTextField(edit != null ? edit.getNama() : "");
        JTextField tfDesc = new JTextField(edit != null ? edit.getDeskripsi() : "");
        Object[] msg = {"ID: " + id, "Nama Kategori *:", tfNama, "Deskripsi:", tfDesc};
        if (JOptionPane.showConfirmDialog(this, msg, edit != null ? "Edit Kategori" : "Tambah Kategori",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                driver.simpanKategori(new Kategori(id, tfNama.getText(), tfDesc.getText()));
                onDataBerubah.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Kategori", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void formMerek(Merek edit) {
        String id = edit != null ? edit.getId() : FormatUtil.buatIdBerikutnya("MRK", daftarMerek.size(), 2);
        JTextField tfNama = new JTextField(edit != null ? edit.getNama() : "");
        JTextField tfNegara = new JTextField(edit != null ? edit.getNegaraAsal() : "");
        Object[] msg = {"ID: " + id, "Nama Merek *:", tfNama, "Negara Asal:", tfNegara};
        if (JOptionPane.showConfirmDialog(this, msg, edit != null ? "Edit Merek" : "Tambah Merek",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                driver.simpanMerek(new Merek(id, tfNama.getText(), tfNegara.getText()));
                onDataBerubah.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Merek", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    public void muatData(List<Kategori> kategoriList, List<Merek> merekList, List<Barang> barangList) {
        this.daftarKategori = kategoriList == null ? Collections.emptyList() : kategoriList;
        this.daftarMerek = merekList == null ? Collections.emptyList() : merekList;
        Map<String, Integer> jmlKat = driver.getKonteks().getKatalogService().hitungJumlahProdukPerKategori(barangList);
        Map<String, Integer> jmlMrk = driver.getKonteks().getKatalogService().hitungJumlahProdukPerMerek(barangList);

        modelKat.setRowCount(0);
        for (Kategori k : daftarKategori) {
            modelKat.addRow(new Object[] {k.getId(), k.getNama(), k.getDeskripsi(), jmlKat.getOrDefault(k.getId(), 0)});
        }

        modelMrk.setRowCount(0);
        for (Merek m : daftarMerek) {
            modelMrk.addRow(new Object[] {m.getId(), m.getNama(), m.getNegaraAsal(), jmlMrk.getOrDefault(m.getId(), 0)});
        }
    }
}
