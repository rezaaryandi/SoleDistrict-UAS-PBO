package id.soledistrict.view.admin;

import id.soledistrict.driver.AdminDriver;
import id.soledistrict.model.Barang;
import id.soledistrict.model.Kategori;
import id.soledistrict.model.Merek;
import id.soledistrict.model.VarianBarang;
import id.soledistrict.util.FormatUtil;
import id.soledistrict.view.components.AssetGambarUtil;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.SearchField;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.io.File;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Modul CRUD produk sepatu admin lengkap dengan pencarian, filter kategori, dialog detail,
 * form tambah/edit beserta preview foto lokal & tabel varian, konfirmasi hapus/nonaktif,
 * serta ekspor katalog terkini ke berkas {@code data/barang.txt}.
 */
public class AdminProdukPanel extends JPanel {

    private final AdminDriver driver;
    private final Runnable onDataBerubah;

    private final SearchField tfCari = new SearchField("Cari ID, nama sepatu, atau merek...", 20);
    private final JComboBox<Object> cbFilterKategori = new JComboBox<>();
    private final DefaultTableModel tableModel;
    private final JTable tabel;

    private List<Barang> semuaBarang = Collections.emptyList();
    private List<Barang> tampilBarang = Collections.emptyList();
    private List<Kategori> semuaKategori = Collections.emptyList();
    private List<Merek> semuaMerek = Collections.emptyList();

    public AdminProdukPanel(AdminDriver driver, Runnable onDataBerubah) {
        this.driver = driver;
        this.onDataBerubah = onDataBerubah;

        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(20, 26, 26, 26));

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.setOpaque(false);
        tfCari.setPreferredSize(new Dimension(245, 36));
        ThemeSoleDistrict.gayaCombo(cbFilterKategori);
        cbFilterKategori.setPreferredSize(new Dimension(164, 36));
        tfCari.setToolTipText("Cari ID, nama sepatu, atau merek");
        EditorialButton btnCari = new EditorialButton("Filter", EditorialButton.Gaya.OUTLINE);
        btnCari.addActionListener(e -> renderTabel());
        tfCari.addActionListener(e -> renderTabel());
        cbFilterKategori.addActionListener(e -> renderTabel());
        kiri.add(tfCari);
        kiri.add(cbFilterKategori);
        kiri.add(btnCari);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        EditorialButton btnEksporTxt = new EditorialButton("Ekspor TXT", EditorialButton.Gaya.OUTLINE);
        EditorialButton btnDetail = new EditorialButton("Detail", EditorialButton.Gaya.OUTLINE);
        EditorialButton btnEdit = new EditorialButton("Edit", EditorialButton.Gaya.OUTLINE);
        EditorialButton btnHapus = new EditorialButton("Hapus", EditorialButton.Gaya.DANGER);
        EditorialButton btnTambah = new EditorialButton("+ Tambah Produk", EditorialButton.Gaya.PRIMARY);

        btnEksporTxt.addActionListener(e -> eksporTxt());
        btnDetail.addActionListener(e -> lihatDetailTerpilih());
        btnEdit.addActionListener(e -> bukaDialogForm(ambilTerpilih()));
        btnHapus.addActionListener(e -> hapusTerpilih());
        btnTambah.addActionListener(e -> bukaDialogForm(null));

        kanan.add(btnEksporTxt);
        kanan.add(btnDetail);
        kanan.add(btnEdit);
        kanan.add(btnHapus);
        kanan.add(btnTambah);

        toolbar.add(kiri, BorderLayout.WEST);
        toolbar.add(kanan, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new Object[] {"ID", "Nama Produk", "Merek", "Kategori", "Harga", "Varian", "Stok Tersedia", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(tableModel);
        ThemeSoleDistrict.gayaTabel(tabel);

        CardPanel card = new CardPanel(new BorderLayout(), ThemeSoleDistrict.PURE_WHITE, 14);
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        card.add(ThemeSoleDistrict.bungkusScrollHalus(tabel), BorderLayout.CENTER);

        add(toolbar, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);
    }

    public void muatData(List<Barang> barangList, List<Kategori> kategoriList, List<Merek> merekList) {
        this.semuaBarang = barangList == null ? Collections.emptyList() : barangList;
        this.semuaKategori = kategoriList == null ? Collections.emptyList() : kategoriList;
        this.semuaMerek = merekList == null ? Collections.emptyList() : merekList;

        Object prev = cbFilterKategori.getSelectedItem();
        cbFilterKategori.removeAllItems();
        cbFilterKategori.addItem("Semua Kategori");
        for (Kategori k : semuaKategori) {
            cbFilterKategori.addItem(k);
        }
        if (prev != null) {
            cbFilterKategori.setSelectedItem(prev);
        }
        renderTabel();
    }

    private void renderTabel() {
        String q = tfCari.getText() == null ? "" : tfCari.getText().trim().toLowerCase();
        String katId = (cbFilterKategori.getSelectedItem() instanceof Kategori)
                ? ((Kategori) cbFilterKategori.getSelectedItem()).getId() : null;

        tampilBarang = semuaBarang.stream()
                .filter(b -> q.isEmpty()
                        || b.getId().toLowerCase().contains(q)
                        || b.getNama().toLowerCase().contains(q)
                        || b.getMerek().getNama().toLowerCase().contains(q))
                .filter(b -> katId == null || b.getKategori().getId().equals(katId))
                .collect(Collectors.toList());

        tableModel.setRowCount(0);
        for (Barang b : tampilBarang) {
            tableModel.addRow(new Object[] {
                b.getId(),
                b.getNama(),
                b.getMerek().getNama(),
                b.getKategori().getNama(),
                FormatUtil.rupiah(b.getHarga()),
                b.getDaftarVarian().size() + " varian",
                b.getTotalStokTersedia() + " psg",
                b.isAktif() ? "Aktif" : "Nonaktif"
            });
        }
    }

    private Barang ambilTerpilih() {
        int row = tabel.getSelectedRow();
        if (row < 0 || row >= tampilBarang.size()) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris produk terlebih dahulu.",
                    "Produk", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return tampilBarang.get(row);
    }

    private void lihatDetailTerpilih() {
        Barang b = ambilTerpilih();
        if (b == null) {
            return;
        }
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Detail Produk — " + b.getNama(), JDialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(680, 520);
        dlg.setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(16, 12));
        root.setBackground(ThemeSoleDistrict.WARM_CREAM);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel foto = new JLabel(AssetGambarUtil.muatGambarProduk(b, 220, 220));
        foto.setVerticalAlignment(JLabel.TOP);

        StringBuilder info = new StringBuilder("<html>");
        info.append("<h2>").append(b.getNama()).append("</h2>");
        info.append("<b>ID:</b> ").append(b.getId()).append("<br>");
        info.append("<b>Merek:</b> ").append(b.getMerek().getNama()).append(" • <b>Kategori:</b> ").append(b.getKategori().getNama()).append("<br>");
        info.append("<b>Harga:</b> ").append(FormatUtil.rupiah(b.getHarga())).append("<br>");
        info.append("<b>Status:</b> ").append(b.isAktif() ? "Aktif" : "Nonaktif").append("<br>");
        info.append("<b>Material:</b> ").append(b.getMaterial()).append("<br><br>");
        info.append(b.getDeskripsi()).append("</html>");
        JLabel lblInfo = new JLabel(info.toString());
        lblInfo.setFont(ThemeSoleDistrict.fontBody(13));

        JPanel atas = new JPanel(new BorderLayout(16, 0));
        atas.setOpaque(false);
        atas.add(foto, BorderLayout.WEST);
        atas.add(lblInfo, BorderLayout.CENTER);

        DefaultTableModel vm = new DefaultTableModel(new Object[] {"SKU", "Warna", "EU", "Fisik", "Reservasi", "Tersedia"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (VarianBarang v : b.getDaftarVarian()) {
            vm.addRow(new Object[] {v.getSku(), v.getWarna(), v.getUkuran(), v.getStokFisik(), v.getStokReservasi(), v.getStokTersedia()});
        }
        JTable tv = new JTable(vm);
        ThemeSoleDistrict.gayaTabel(tv);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bawah.setOpaque(false);
        EditorialButton btnEdit = new EditorialButton("Edit Produk", EditorialButton.Gaya.PRIMARY);
        EditorialButton btnTutup = new EditorialButton("Tutup", EditorialButton.Gaya.OUTLINE);
        btnEdit.addActionListener(e -> {
            dlg.dispose();
            bukaDialogForm(b);
        });
        btnTutup.addActionListener(e -> dlg.dispose());
        bawah.add(btnTutup);
        bawah.add(btnEdit);

        root.add(atas, BorderLayout.NORTH);
        root.add(new JScrollPane(tv), BorderLayout.CENTER);
        root.add(bawah, BorderLayout.SOUTH);
        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private void bukaDialogForm(Barang editTarget) {
        boolean modeEdit = editTarget != null;
        if (semuaKategori.isEmpty() || semuaMerek.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tambahkan minimal satu kategori dan merek terlebih dahulu.",
                    "Prasyarat", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, modeEdit ? "Edit Produk — " + editTarget.getId() : "Tambah Produk Baru",
                JDialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(760, 650);
        dlg.setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(ThemeSoleDistrict.WARM_CREAM);
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        String idAwal = modeEdit ? editTarget.getId()
                : FormatUtil.buatIdBerikutnya("SD", semuaBarang.size(), 3);
        JTextField tfId = new JTextField(idAwal, 14);
        tfId.setEditable(!modeEdit);
        JTextField tfNama = new JTextField(modeEdit ? editTarget.getNama() : "", 22);
        JComboBox<Merek> cbMerek = new JComboBox<>(semuaMerek.toArray(new Merek[0]));
        JComboBox<Kategori> cbKategori = new JComboBox<>(semuaKategori.toArray(new Kategori[0]));
        JTextField tfHarga = new JTextField(modeEdit ? String.valueOf(editTarget.getHarga()) : "1500000", 14);
        JTextField tfMaterial = new JTextField(modeEdit ? editTarget.getMaterial() : "", 22);
        JTextField tfFoto = new JTextField(modeEdit ? editTarget.getPathFoto() : "", 22);
        JCheckBox cbAktif = new JCheckBox("Produk Aktif di Katalog Pelanggan", !modeEdit || editTarget.isAktif());
        cbAktif.setOpaque(false);
        JTextArea taDeskripsi = new JTextArea(modeEdit ? editTarget.getDeskripsi() : "", 3, 24);

        if (modeEdit) {
            cbMerek.setSelectedItem(editTarget.getMerek());
            cbKategori.setSelectedItem(editTarget.getKategori());
        }

        ThemeSoleDistrict.gayaInput(tfId);
        ThemeSoleDistrict.gayaInput(tfNama);
        ThemeSoleDistrict.gayaCombo(cbMerek);
        ThemeSoleDistrict.gayaCombo(cbKategori);
        ThemeSoleDistrict.gayaInput(tfHarga);
        ThemeSoleDistrict.gayaInput(tfMaterial);
        ThemeSoleDistrict.gayaInput(tfFoto);
        ThemeSoleDistrict.gayaTextArea(taDeskripsi);

        JLabel lblPreviewFoto = new JLabel(AssetGambarUtil.muatPreviewPath(tfFoto.getText(), idAwal, 150, 150));
        lblPreviewFoto.setBorder(BorderFactory.createLineBorder(ThemeSoleDistrict.BORDER_HALUS, 1));

        EditorialButton btnPilihFoto = new EditorialButton("Pilih Foto...", EditorialButton.Gaya.OUTLINE);
        btnPilihFoto.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("Gambar (PNG, JPG, WEBP)", "png", "jpg", "jpeg", "webp"));
            if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                tfFoto.setText(f.getAbsolutePath());
                lblPreviewFoto.setIcon(AssetGambarUtil.muatPreviewPath(f.getAbsolutePath(), idAwal, 150, 150));
            }
        });

        JPanel formAtas = new JPanel(new GridBagLayout());
        formAtas.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 4, 4, 8);

        g.gridx = 0; g.gridy = 0; g.weightx = 0.25; formAtas.add(new JLabel("ID Produk"), g);
        g.gridx = 1; g.weightx = 0.50; formAtas.add(tfId, g);
        g.gridx = 2; g.gridheight = 5; g.weightx = 0.25; g.fill = GridBagConstraints.NONE;
        formAtas.add(lblPreviewFoto, g);

        g.gridheight = 1; g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 1; formAtas.add(new JLabel("Nama Produk *"), g);
        g.gridx = 1; formAtas.add(tfNama, g);

        g.gridx = 0; g.gridy = 2; formAtas.add(new JLabel("Merek *"), g);
        g.gridx = 1; formAtas.add(cbMerek, g);

        g.gridx = 0; g.gridy = 3; formAtas.add(new JLabel("Kategori *"), g);
        g.gridx = 1; formAtas.add(cbKategori, g);

        g.gridx = 0; g.gridy = 4; formAtas.add(new JLabel("Harga (Rp) *"), g);
        g.gridx = 1; formAtas.add(tfHarga, g);

        g.gridx = 0; g.gridy = 5; formAtas.add(new JLabel("Material"), g);
        g.gridx = 1; formAtas.add(tfMaterial, g);
        g.gridx = 2; formAtas.add(btnPilihFoto, g);

        g.gridx = 0; g.gridy = 6; formAtas.add(new JLabel("Path Foto"), g);
        g.gridx = 1; g.gridwidth = 2; formAtas.add(tfFoto, g);

        g.gridx = 0; g.gridy = 7; g.gridwidth = 1; formAtas.add(new JLabel("Deskripsi"), g);
        g.gridx = 1; g.gridwidth = 2;
        JScrollPane spDesc = new JScrollPane(taDeskripsi);
        spDesc.setPreferredSize(new Dimension(240, 62));
        formAtas.add(spDesc, g);

        g.gridx = 1; g.gridy = 8; g.gridwidth = 2; formAtas.add(cbAktif, g);

        // Tabel varian dalam form
        List<VarianBarang> daftarVarianForm = new ArrayList<>();
        if (modeEdit) {
            daftarVarianForm.addAll(editTarget.getDaftarVarian());
        }
        DefaultTableModel vm = new DefaultTableModel(new Object[] {"ID", "SKU", "Warna", "EU", "Stok Fisik", "Reservasi"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        Runnable segarkanTabelVarian = () -> {
            vm.setRowCount(0);
            for (VarianBarang v : daftarVarianForm) {
                vm.addRow(new Object[] {v.getId(), v.getSku(), v.getWarna(), v.getUkuran(), v.getStokFisik(), v.getStokReservasi()});
            }
        };
        segarkanTabelVarian.run();

        JTable tblVar = new JTable(vm);
        ThemeSoleDistrict.gayaTabel(tblVar);

        JPanel panelVarian = new JPanel(new BorderLayout(0, 8));
        panelVarian.setOpaque(false);
        JPanel barVar = new JPanel(new BorderLayout());
        barVar.setOpaque(false);
        JLabel lVar = new JLabel("Daftar Varian Ukuran & Warna (minimal 1)");
        lVar.setFont(ThemeSoleDistrict.fontBodyBold(13));
        JPanel btnVar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btnVar.setOpaque(false);
        EditorialButton btnAddVar = new EditorialButton("+ Tambah Varian", EditorialButton.Gaya.OUTLINE);
        EditorialButton btnDelVar = new EditorialButton("Hapus Varian", EditorialButton.Gaya.DANGER);

        btnAddVar.addActionListener(e -> {
            JTextField tfW = new JTextField("Hitam Putih");
            JTextField tfU = new JTextField("42");
            JTextField tfS = new JTextField("10");
            Object[] msg = {"Warna:", tfW, "Ukuran EU (30-50):", tfU, "Stok Fisik:", tfS};
            if (JOptionPane.showConfirmDialog(dlg, msg, "Tambah Varian", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String bid = tfId.getText().trim().toUpperCase();
                    int uk = Integer.parseInt(tfU.getText().trim());
                    int stk = Integer.parseInt(tfS.getText().trim());
                    String wrn = tfW.getText().trim();
                    String vid = "VAR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
                    String sku = bid + "-" + wrn.replaceAll("[^A-Za-z0-9]", "").toUpperCase()
                            .substring(0, Math.min(3, wrn.replaceAll("[^A-Za-z0-9]", "").length())) + "-" + uk;
                    VarianBarang vb = new VarianBarang(vid, bid, sku, uk, wrn, stk, 0, true);
                    daftarVarianForm.add(vb);
                    segarkanTabelVarian.run();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg, "Input varian tidak valid: " + ex.getMessage(),
                            "Varian", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        btnDelVar.addActionListener(e -> {
            int r = tblVar.getSelectedRow();
            if (r >= 0 && r < daftarVarianForm.size()) {
                if (daftarVarianForm.get(r).getStokReservasi() > 0) {
                    JOptionPane.showMessageDialog(dlg, "Varian masih memiliki reservasi aktif.",
                            "Varian", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                daftarVarianForm.remove(r);
                segarkanTabelVarian.run();
            }
        });

        btnVar.add(btnAddVar);
        btnVar.add(btnDelVar);
        barVar.add(lVar, BorderLayout.WEST);
        barVar.add(btnVar, BorderLayout.EAST);

        panelVarian.add(barVar, BorderLayout.NORTH);
        JScrollPane spVar = new JScrollPane(tblVar);
        spVar.setPreferredSize(new Dimension(680, 150));
        panelVarian.add(spVar, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        aksi.setOpaque(false);
        EditorialButton btnBatal = new EditorialButton("Batal", EditorialButton.Gaya.OUTLINE);
        EditorialButton btnSimpan = new EditorialButton("Simpan Produk", EditorialButton.Gaya.PRIMARY);
        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                long harga = Long.parseLong(tfHarga.getText().replaceAll("[^0-9]", ""));
                Barang b = new Barang(
                        tfId.getText().trim().toUpperCase(),
                        tfNama.getText(),
                        (Merek) cbMerek.getSelectedItem(),
                        (Kategori) cbKategori.getSelectedItem(),
                        harga,
                        tfMaterial.getText(),
                        taDeskripsi.getText(),
                        tfFoto.getText(),
                        cbAktif.isSelected(),
                        modeEdit ? editTarget.getTanggalDitambah() : LocalDate.now());
                for (VarianBarang v : daftarVarianForm) {
                    v.setBarangId(b.getId());
                    b.tambahVarian(v);
                }
                if (modeEdit) {
                    driver.editBarang(b);
                } else {
                    driver.tambahBarang(b);
                }
                AssetGambarUtil.bersihkanCache();
                dlg.dispose();
                onDataBerubah.run();
                JOptionPane.showMessageDialog(this, "Produk " + b.getNama() + " berhasil disimpan.",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Validasi Produk", JOptionPane.WARNING_MESSAGE);
            }
        });
        aksi.add(btnBatal);
        aksi.add(btnSimpan);

        root.add(formAtas, BorderLayout.NORTH);
        root.add(panelVarian, BorderLayout.CENTER);
        root.add(aksi, BorderLayout.SOUTH);
        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private void hapusTerpilih() {
        Barang b = ambilTerpilih();
        if (b == null) {
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Hapus produk " + b.getNama() + " (" + b.getId() + ")?\n"
                        + "Catatan: Produk yang pernah dipesan akan dinonaktifkan otomatis agar riwayat transaksi pelanggan tetap utuh.",
                "Konfirmasi Hapus Produk", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            driver.hapusBarang(b.getId());
            onDataBerubah.run();
            JOptionPane.showMessageDialog(this, "Perubahan produk berhasil diterapkan.",
                    "Produk", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eksporTxt() {
        try {
            driver.eksporKatalogKeTxt(Paths.get("data", "barang.txt"), Paths.get("data", "varian.txt"));
            JOptionPane.showMessageDialog(this,
                    "Katalog terkini berhasil diekspor ke data/barang.txt dan data/varian.txt.",
                    "Ekspor TXT Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ekspor TXT Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }
}
