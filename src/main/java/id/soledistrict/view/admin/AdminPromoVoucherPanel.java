package id.soledistrict.view.admin;

import id.soledistrict.driver.AdminDriver;
import id.soledistrict.model.Barang;
import id.soledistrict.model.Promo;
import id.soledistrict.model.TipeDiskon;
import id.soledistrict.model.Voucher;
import id.soledistrict.util.FormatUtil;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.EditorialTabPane;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Modul pengelolaan Promo diskon produk dan Voucher belanja pada panel admin.
 */
public class AdminPromoVoucherPanel extends JPanel {

    private final AdminDriver driver;
    private final Runnable onDataBerubah;

    private final DefaultTableModel modelPromo;
    private final JTable tblPromo;
    private final DefaultTableModel modelVoucher;
    private final JTable tblVoucher;

    private List<Barang> daftarBarang = Collections.emptyList();
    private List<Promo> daftarPromo = Collections.emptyList();
    private List<Voucher> daftarVoucher = Collections.emptyList();

    public AdminPromoVoucherPanel(AdminDriver driver, Runnable onDataBerubah) {
        this.driver = driver;
        this.onDataBerubah = onDataBerubah;

        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 26, 26, 26));

        modelPromo = new DefaultTableModel(
                new Object[] {"ID", "ID Produk", "Nama Promo", "Tipe", "Nilai", "Periode", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPromo = new JTable(modelPromo);
        ThemeSoleDistrict.gayaTabel(tblPromo);

        modelVoucher = new DefaultTableModel(
                new Object[] {"ID", "Kode", "Nama", "Tipe", "Nilai", "Min. Belanja", "Maks. Potongan", "Periode", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblVoucher = new JTable(modelVoucher);
        ThemeSoleDistrict.gayaTabel(tblVoucher);

        EditorialTabPane tabs = new EditorialTabPane();
        tabs.addTab("Diskon Produk (Promo)", buatKartuTabel(tblPromo), buatAksiPromo());
        tabs.addTab("Kode Voucher", buatKartuTabel(tblVoucher), buatAksiVoucher());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buatKartuTabel(JTable tabel) {
        CardPanel card = new CardPanel(new BorderLayout(), ThemeSoleDistrict.PURE_WHITE, 14);
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        card.add(ThemeSoleDistrict.bungkusScrollHalus(tabel), BorderLayout.CENTER);
        return card;
    }

    private JPanel buatAksiPromo() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bar.setOpaque(false);
        EditorialButton btnAdd = new EditorialButton("+ Tambah Promo", EditorialButton.Gaya.PRIMARY);
        EditorialButton btnEdit = new EditorialButton("Edit", EditorialButton.Gaya.OUTLINE);
        EditorialButton btnDel = new EditorialButton("Hapus", EditorialButton.Gaya.DANGER);

        btnAdd.addActionListener(e -> formPromo(null));
        btnEdit.addActionListener(e -> {
            int r = tblPromo.getSelectedRow();
            if (r >= 0 && r < daftarPromo.size()) formPromo(daftarPromo.get(r));
        });
        btnDel.addActionListener(e -> {
            int r = tblPromo.getSelectedRow();
            if (r < 0 || r >= daftarPromo.size()) return;
            Promo pr = daftarPromo.get(r);
            if (JOptionPane.showConfirmDialog(this, "Hapus promo " + pr.getNamaPromo() + "?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    driver.hapusPromo(pr.getId());
                    onDataBerubah.run();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Promo", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        bar.add(btnEdit);
        bar.add(btnDel);
        bar.add(btnAdd);
        return bar;
    }

    private JPanel buatAksiVoucher() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bar.setOpaque(false);
        EditorialButton btnAdd = new EditorialButton("+ Tambah Voucher", EditorialButton.Gaya.PRIMARY);
        EditorialButton btnEdit = new EditorialButton("Edit", EditorialButton.Gaya.OUTLINE);
        EditorialButton btnDel = new EditorialButton("Hapus", EditorialButton.Gaya.DANGER);

        btnAdd.addActionListener(e -> formVoucher(null));
        btnEdit.addActionListener(e -> {
            int r = tblVoucher.getSelectedRow();
            if (r >= 0 && r < daftarVoucher.size()) formVoucher(daftarVoucher.get(r));
        });
        btnDel.addActionListener(e -> {
            int r = tblVoucher.getSelectedRow();
            if (r < 0 || r >= daftarVoucher.size()) return;
            Voucher v = daftarVoucher.get(r);
            if (JOptionPane.showConfirmDialog(this, "Hapus voucher " + v.getKode() + "?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    driver.hapusVoucher(v.getId());
                    onDataBerubah.run();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Voucher", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        bar.add(btnEdit);
        bar.add(btnDel);
        bar.add(btnAdd);
        return bar;
    }

    private void formPromo(Promo edit) {
        String id = edit != null ? edit.getId() : FormatUtil.buatIdBerikutnya("PRM", daftarPromo.size(), 2);
        JComboBox<Barang> cbBarang = new JComboBox<>(daftarBarang.toArray(new Barang[0]));
        if (edit != null) {
            for (Barang b : daftarBarang) {
                if (b.getId().equals(edit.getBarangId())) {
                    cbBarang.setSelectedItem(b);
                    break;
                }
            }
        }
        JTextField tfNama = new JTextField(edit != null ? edit.getNamaPromo() : "");
        JComboBox<TipeDiskon> cbTipe = new JComboBox<>(TipeDiskon.values());
        if (edit != null) cbTipe.setSelectedItem(edit.getTipeDiskon());
        JTextField tfNilai = new JTextField(edit != null ? String.valueOf(edit.getNilaiDiskon()) : "10");
        JTextField tfMulai = new JTextField(edit != null ? edit.getTanggalMulai().toString() : LocalDate.now().toString());
        JTextField tfAkhir = new JTextField(edit != null ? edit.getTanggalBerakhir().toString() : LocalDate.now().plusMonths(1).toString());
        JCheckBox cbAktif = new JCheckBox("Aktif", edit == null || edit.isAktif());

        Object[] msg = {
            "ID: " + id, "Produk:", cbBarang, "Nama Promo:", tfNama,
            "Tipe Diskon:", cbTipe, "Nilai (Persen 1-90 atau Rupiah):", tfNilai,
            "Tanggal Mulai (YYYY-MM-DD):", tfMulai, "Tanggal Berakhir (YYYY-MM-DD):", tfAkhir, cbAktif
        };
        if (JOptionPane.showConfirmDialog(this, msg, edit != null ? "Edit Promo" : "Tambah Promo",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Barang b = (Barang) cbBarang.getSelectedItem();
                Promo baru = new Promo(id, b.getId(), tfNama.getText(), (TipeDiskon) cbTipe.getSelectedItem(),
                        Long.parseLong(tfNilai.getText().trim()),
                        LocalDate.parse(tfMulai.getText().trim()), LocalDate.parse(tfAkhir.getText().trim()),
                        cbAktif.isSelected());
                driver.simpanPromo(baru);
                onDataBerubah.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Promo", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void formVoucher(Voucher edit) {
        String id = edit != null ? edit.getId() : FormatUtil.buatIdBerikutnya("VCR", daftarVoucher.size(), 2);
        JTextField tfKode = new JTextField(edit != null ? edit.getKode() : "");
        JTextField tfNama = new JTextField(edit != null ? edit.getNama() : "");
        JComboBox<TipeDiskon> cbTipe = new JComboBox<>(TipeDiskon.values());
        if (edit != null) cbTipe.setSelectedItem(edit.getTipeDiskon());
        JTextField tfNilai = new JTextField(edit != null ? String.valueOf(edit.getNilaiDiskon()) : "10");
        JTextField tfMin = new JTextField(edit != null ? String.valueOf(edit.getMinimumPembelian()) : "1000000");
        JTextField tfMax = new JTextField(edit != null && edit.getMaksimumPotongan() != null
                ? String.valueOf(edit.getMaksimumPotongan()) : "");
        JTextField tfMulai = new JTextField(edit != null ? edit.getTanggalMulai().toString() : LocalDate.now().toString());
        JTextField tfAkhir = new JTextField(edit != null ? edit.getTanggalBerakhir().toString() : LocalDate.now().plusMonths(1).toString());
        JCheckBox cbAktif = new JCheckBox("Aktif", edit == null || edit.isAktif());

        Object[] msg = {
            "ID: " + id, "Kode Voucher (huruf kapital/angka):", tfKode, "Nama Voucher:", tfNama,
            "Tipe Diskon:", cbTipe, "Nilai Diskon:", tfNilai, "Minimum Pembelian (Rp):", tfMin,
            "Maksimum Potongan (Rp, kosongkan jika tanpa batas):", tfMax,
            "Mulai (YYYY-MM-DD):", tfMulai, "Berakhir (YYYY-MM-DD):", tfAkhir, cbAktif
        };
        if (JOptionPane.showConfirmDialog(this, msg, edit != null ? "Edit Voucher" : "Tambah Voucher",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Long maks = tfMax.getText().isBlank() ? null : Long.parseLong(tfMax.getText().trim());
                Voucher baru = new Voucher(id, tfKode.getText(), tfNama.getText(),
                        (TipeDiskon) cbTipe.getSelectedItem(), Long.parseLong(tfNilai.getText().trim()),
                        Long.parseLong(tfMin.getText().trim()), maks,
                        LocalDate.parse(tfMulai.getText().trim()), LocalDate.parse(tfAkhir.getText().trim()),
                        cbAktif.isSelected());
                driver.simpanVoucher(baru);
                onDataBerubah.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Voucher", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    public void muatData(List<Barang> barangList, List<Promo> promoList, List<Voucher> voucherList) {
        this.daftarBarang = barangList == null ? Collections.emptyList() : barangList;
        this.daftarPromo = promoList == null ? Collections.emptyList() : promoList;
        this.daftarVoucher = voucherList == null ? Collections.emptyList() : voucherList;

        modelPromo.setRowCount(0);
        for (Promo p : daftarPromo) {
            modelPromo.addRow(new Object[] {
                p.getId(), p.getBarangId(), p.getNamaPromo(), p.getTipeDiskon().name(),
                p.getLabelSingkat(),
                FormatUtil.tanggal(p.getTanggalMulai()) + " - " + FormatUtil.tanggal(p.getTanggalBerakhir()),
                p.isAktif() ? "Aktif" : "Nonaktif"
            });
        }

        modelVoucher.setRowCount(0);
        for (Voucher v : daftarVoucher) {
            String nilai = v.getTipeDiskon() == TipeDiskon.PERSEN
                    ? v.getNilaiDiskon() + "%" : FormatUtil.rupiah(v.getNilaiDiskon());
            String maks = v.getMaksimumPotongan() == null ? "-" : FormatUtil.rupiah(v.getMaksimumPotongan());
            modelVoucher.addRow(new Object[] {
                v.getId(), v.getKode(), v.getNama(), v.getTipeDiskon().name(), nilai,
                FormatUtil.rupiah(v.getMinimumPembelian()), maks,
                FormatUtil.tanggal(v.getTanggalMulai()) + " - " + FormatUtil.tanggal(v.getTanggalBerakhir()),
                v.isAktif() ? "Aktif" : "Nonaktif"
            });
        }
    }
}
