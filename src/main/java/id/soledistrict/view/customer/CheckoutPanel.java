package id.soledistrict.view.customer;

import id.soledistrict.driver.CustomerDriver;
import id.soledistrict.model.Customer;
import id.soledistrict.model.ItemKeranjang;
import id.soledistrict.model.Keranjang;
import id.soledistrict.model.MetodePembayaran;
import id.soledistrict.model.Transaksi;
import id.soledistrict.service.BelanjaService;
import id.soledistrict.util.FormatUtil;
import id.soledistrict.view.components.CardPanel;
import id.soledistrict.view.components.EditorialButton;
import id.soledistrict.view.components.EditorialIcons;
import id.soledistrict.view.theme.ThemeSoleDistrict;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/**
 * Halaman checkout dan pemilihan metode pembayaran simulasi (QRIS, Transfer Bank VA Simulasi, COD),
 * validasi voucher, ongkir simulasi Rp20.000, serta pengaman klik ganda via idempotency key.
 */
public class CheckoutPanel extends JPanel {

    private final CustomerDriver driver;
    private final Runnable onKembaliKeranjang;
    private final Consumer<Transaksi> onPesananBerhasil;

    private final JTextField tfNama = new JTextField(24);
    private final JTextField tfTelepon = new JTextField(24);
    private final JTextArea taAlamat = new JTextArea(3, 24);
    private final JRadioButton rbQris = new JRadioButton("QRIS (Simulasi)", true);
    private final JRadioButton rbBank = new JRadioButton("Transfer Bank Virtual Account (Simulasi)");
    private final JRadioButton rbCod = new JRadioButton("Bayar di Tempat / COD (Bayar saat paket tiba)");
    private final JComboBox<String> cbBankSimulasi = new JComboBox<>(new String[] {
        "BCA Virtual Account (Simulasi)",
        "Mandiri Virtual Account (Simulasi)",
        "BNI Virtual Account (Simulasi)",
        "BRI Virtual Account (Simulasi)"
    });
    private final JTextField tfVoucher = new JTextField(16);
    private final JLabel lblInfoVoucher = new JLabel("Opsional. Masukkan kode voucher aktif lalu klik Pakai.");
    private final JPanel panelDaftarItem = new JPanel();

    private final JLabel lblSubtotalAsli = new JLabel("Rp0");
    private final JLabel lblDiskonProduk = new JLabel("-Rp0");
    private final JLabel lblDiskonVoucher = new JLabel("-Rp0");
    private final JLabel lblOngkir = new JLabel(FormatUtil.rupiah(Transaksi.ONGKIR_STANDAR));
    private final JLabel lblTotal = new JLabel("Rp0");
    private final EditorialButton btnBuatPesanan = new EditorialButton("Konfirmasi & Buat Pesanan", EditorialButton.Gaya.ACCENT);

    private Keranjang keranjangAktif;
    private String kodeVoucherTervalidasi = "";
    private String idempotencyKeySesi = UUID.randomUUID().toString();

    public CheckoutPanel(CustomerDriver driver, Runnable onKembaliKeranjang, Consumer<Transaksi> onPesananBerhasil) {
        this.driver = driver;
        this.onKembaliKeranjang = onKembaliKeranjang;
        this.onPesananBerhasil = onPesananBerhasil;

        setOpaque(false);
        setLayout(new BorderLayout(24, 14));
        setBorder(BorderFactory.createEmptyBorder(20, 36, 28, 36));

        JPanel barAtas = new JPanel(new BorderLayout());
        barAtas.setOpaque(false);
        EditorialButton btnKembali = new EditorialButton("Kembali ke Keranjang", EditorialButton.Gaya.OUTLINE);
        btnKembali.setIcon(EditorialIcons.arrowLeft(14, ThemeSoleDistrict.SOFT_BLACK));
        btnKembali.setIconTextGap(6);
        btnKembali.addActionListener(e -> onKembaliKeranjang.run());
        JLabel judul = new JLabel("Checkout & Pembayaran Simulasi");
        judul.setFont(ThemeSoleDistrict.fontHeading(22));
        barAtas.add(btnKembali, BorderLayout.WEST);
        barAtas.add(judul, BorderLayout.EAST);
        add(barAtas, BorderLayout.NORTH);

        // Kiri: Alamat, item, metode pembayaran, voucher
        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));

        kiri.add(buatKartuAlamat());
        kiri.add(Box.createVerticalStrut(14));
        kiri.add(buatKartuPembayaran());
        kiri.add(Box.createVerticalStrut(14));
        kiri.add(buatKartuVoucher());
        kiri.add(Box.createVerticalStrut(14));
        kiri.add(buatKartuItem());

        add(ThemeSoleDistrict.bungkusScrollHalus(kiri), BorderLayout.CENTER);
        add(buatKartuRingkasan(), BorderLayout.EAST);
    }

    private JPanel buatKartuAlamat() {
        CardPanel card = new CardPanel(new BorderLayout(0, 10), ThemeSoleDistrict.PURE_WHITE, 14);
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JLabel h = new JLabel("1. Alamat & Kontak Penerima");
        h.setFont(ThemeSoleDistrict.fontHeading(15));
        card.add(h, BorderLayout.NORTH);

        ThemeSoleDistrict.gayaInput(tfNama);
        ThemeSoleDistrict.gayaInput(tfTelepon);
        ThemeSoleDistrict.gayaTextArea(taAlamat);

        JPanel form = new JPanel(new GridLayout(3, 2, 12, 8));
        form.setOpaque(false);
        form.add(new JLabel("Nama Penerima *"));
        form.add(new JLabel("Nomor Telepon *"));
        form.add(tfNama);
        form.add(tfTelepon);
        form.add(new JLabel("Alamat Lengkap Pengiriman *"));
        form.add(new JLabel(""));

        JScrollPane spAlamat = new JScrollPane(taAlamat);
        spAlamat.setBorder(BorderFactory.createLineBorder(ThemeSoleDistrict.BORDER_HALUS, 1));

        JPanel wrap = new JPanel(new BorderLayout(0, 8));
        wrap.setOpaque(false);
        wrap.add(form, BorderLayout.NORTH);
        wrap.add(spAlamat, BorderLayout.CENTER);
        card.add(wrap, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatKartuPembayaran() {
        CardPanel card = new CardPanel(new BorderLayout(0, 10), ThemeSoleDistrict.PURE_WHITE, 14);
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JLabel h = new JLabel("2. Metode Pembayaran (Simulasi Akademik)");
        h.setFont(ThemeSoleDistrict.fontHeading(15));
        card.add(h, BorderLayout.NORTH);

        ButtonGroup grp = new ButtonGroup();
        grp.add(rbQris);
        grp.add(rbBank);
        grp.add(rbCod);
        for (JRadioButton rb : new JRadioButton[] {rbQris, rbBank, rbCod}) {
            rb.setOpaque(false);
            rb.setFont(ThemeSoleDistrict.fontBodyBold(13));
        }

        ThemeSoleDistrict.gayaCombo(cbBankSimulasi);
        cbBankSimulasi.setEnabled(false);
        rbQris.addActionListener(e -> cbBankSimulasi.setEnabled(false));
        rbBank.addActionListener(e -> cbBankSimulasi.setEnabled(true));
        rbCod.addActionListener(e -> cbBankSimulasi.setEnabled(false));

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.add(rbQris);
        isi.add(Box.createVerticalStrut(6));
        isi.add(rbBank);
        isi.add(Box.createVerticalStrut(4));
        JPanel bankWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 0));
        bankWrap.setOpaque(false);
        bankWrap.setAlignmentX(LEFT_ALIGNMENT);
        bankWrap.add(cbBankSimulasi);
        isi.add(bankWrap);
        isi.add(Box.createVerticalStrut(6));
        isi.add(rbCod);
        isi.add(Box.createVerticalStrut(8));

        JLabel catatan = new JLabel(
                "<html><i>Catatan keamanan: Pembayaran bersifat simulasi. Aplikasi tidak pernah meminta nomor kartu, PIN, atau data rekening asli Anda.</i></html>");
        catatan.setFont(ThemeSoleDistrict.fontBody(11));
        catatan.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        catatan.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(catatan);

        card.add(isi, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatKartuVoucher() {
        CardPanel card = new CardPanel(new BorderLayout(0, 8), ThemeSoleDistrict.PURE_WHITE, 14);
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JLabel h = new JLabel("3. Voucher Belanja (Opsional)");
        h.setFont(ThemeSoleDistrict.fontHeading(15));
        card.add(h, BorderLayout.NORTH);

        ThemeSoleDistrict.gayaInput(tfVoucher);
        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        baris.setOpaque(false);
        EditorialButton btnPakai = new EditorialButton("Pakai Voucher", EditorialButton.Gaya.PRIMARY);
        EditorialButton btnHapus = new EditorialButton("Hapus", EditorialButton.Gaya.OUTLINE);

        btnPakai.addActionListener(e -> terapkanVoucher(tfVoucher.getText().trim()));
        btnHapus.addActionListener(e -> {
            tfVoucher.setText("");
            kodeVoucherTervalidasi = "";
            lblInfoVoucher.setText("Voucher dibatalkan.");
            lblInfoVoucher.setForeground(ThemeSoleDistrict.MUTED_BROWN);
            hitungUlangRingkasan();
        });

        baris.add(tfVoucher);
        baris.add(btnPakai);
        baris.add(btnHapus);

        lblInfoVoucher.setFont(ThemeSoleDistrict.fontBody(12));
        lblInfoVoucher.setForeground(ThemeSoleDistrict.MUTED_BROWN);

        card.add(baris, BorderLayout.CENTER);
        card.add(lblInfoVoucher, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buatKartuItem() {
        CardPanel card = new CardPanel(new BorderLayout(0, 8), ThemeSoleDistrict.PURE_WHITE, 14);
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JLabel h = new JLabel("4. Item yang Dipesan");
        h.setFont(ThemeSoleDistrict.fontHeading(15));
        card.add(h, BorderLayout.NORTH);

        panelDaftarItem.setOpaque(false);
        panelDaftarItem.setLayout(new BoxLayout(panelDaftarItem, BoxLayout.Y_AXIS));
        card.add(panelDaftarItem, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatKartuRingkasan() {
        CardPanel card = new CardPanel(new BorderLayout(0, 14), ThemeSoleDistrict.PURE_WHITE, 16);
        card.setPreferredSize(new Dimension(340, 360));
        card.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel h = new JLabel("Ringkasan Pembayaran");
        h.setFont(ThemeSoleDistrict.fontHeading(17));
        card.add(h, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(baris("Subtotal Harga Asli", lblSubtotalAsli));
        body.add(Box.createVerticalStrut(8));
        body.add(baris("Diskon Promo Produk", lblDiskonProduk));
        body.add(Box.createVerticalStrut(8));
        body.add(baris("Potongan Voucher", lblDiskonVoucher));
        body.add(Box.createVerticalStrut(8));
        body.add(baris("Ongkos Kirim (Simulasi)", lblOngkir));
        body.add(Box.createVerticalStrut(12));
        JPanel sep = new JPanel();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setBackground(ThemeSoleDistrict.BORDER_HALUS);
        body.add(sep);
        body.add(Box.createVerticalStrut(12));

        lblTotal.setFont(ThemeSoleDistrict.fontHeading(20));
        lblTotal.setForeground(ThemeSoleDistrict.BURNT_ORANGE);
        body.add(baris("Total Tagihan", lblTotal));

        btnBuatPesanan.setPreferredSize(new Dimension(280, 46));
        btnBuatPesanan.addActionListener(e -> prosesCheckout());

        card.add(body, BorderLayout.CENTER);
        card.add(btnBuatPesanan, BorderLayout.SOUTH);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(card, BorderLayout.NORTH);
        return wrap;
    }

    private JPanel baris(String label, JLabel nilai) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        JLabel l = new JLabel(label);
        l.setFont(ThemeSoleDistrict.fontBody(13));
        l.setForeground(ThemeSoleDistrict.MUTED_BROWN);
        if (nilai != lblTotal) {
            nilai.setFont(ThemeSoleDistrict.fontBodyBold(13));
        }
        p.add(l, BorderLayout.WEST);
        p.add(nilai, BorderLayout.EAST);
        return p;
    }

    public void siapkanCheckout(Customer customer, Keranjang keranjang) {
        this.keranjangAktif = keranjang;
        this.kodeVoucherTervalidasi = "";
        this.idempotencyKeySesi = UUID.randomUUID().toString();
        tfVoucher.setText("");
        lblInfoVoucher.setText("Opsional. Masukkan kode voucher aktif lalu klik Pakai.");
        lblInfoVoucher.setForeground(ThemeSoleDistrict.MUTED_BROWN);

        if (customer != null) {
            tfNama.setText(customer.getNama());
            tfTelepon.setText(customer.getTelepon());
            taAlamat.setText(customer.getAlamat());
        }

        panelDaftarItem.removeAll();
        if (keranjang != null) {
            for (ItemKeranjang item : keranjang.getItemDipilih()) {
                JLabel row = new JLabel("• " + item.getBarang().getNama() + " ("
                        + item.getVarian().getLabelVarian() + ") × " + item.getJumlah()
                        + " — " + FormatUtil.rupiah(item.hitungSubtotalAkhir()));
                row.setFont(ThemeSoleDistrict.fontBody(13));
                row.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
                panelDaftarItem.add(row);
            }
        }
        hitungUlangRingkasan();
        revalidate();
        repaint();
    }

    private void terapkanVoucher(String kode) {
        if (kode.isEmpty()) {
            kodeVoucherTervalidasi = "";
            hitungUlangRingkasan();
            return;
        }
        try {
            BelanjaService.RingkasanCheckout r = driver.pratinjauCheckout(kode);
            kodeVoucherTervalidasi = r.getKodeVoucherTerpakai();
            lblInfoVoucher.setText("Voucher " + kodeVoucherTervalidasi + " berhasil diterapkan (-"
                    + FormatUtil.rupiah(r.getDiskonVoucher()) + ").");
            lblInfoVoucher.setForeground(ThemeSoleDistrict.STATUS_SUCCESS_FG);
            perbaruiLabelRingkasan(r);
        } catch (Exception ex) {
            kodeVoucherTervalidasi = "";
            lblInfoVoucher.setText(ex.getMessage());
            lblInfoVoucher.setForeground(ThemeSoleDistrict.STATUS_DANGER_FG);
            hitungUlangRingkasan();
        }
    }

    private void hitungUlangRingkasan() {
        try {
            BelanjaService.RingkasanCheckout r = driver.pratinjauCheckout(kodeVoucherTervalidasi);
            perbaruiLabelRingkasan(r);
            btnBuatPesanan.setEnabled(true);
        } catch (Exception ex) {
            lblSubtotalAsli.setText("Rp0");
            lblDiskonProduk.setText("-Rp0");
            lblDiskonVoucher.setText("-Rp0");
            lblTotal.setText("Rp0");
            btnBuatPesanan.setEnabled(false);
        }
    }

    private void perbaruiLabelRingkasan(BelanjaService.RingkasanCheckout r) {
        lblSubtotalAsli.setText(FormatUtil.rupiah(r.getSubtotalAsli()));
        lblDiskonProduk.setText("-" + FormatUtil.rupiah(r.getDiskonProduk()));
        lblDiskonVoucher.setText("-" + FormatUtil.rupiah(r.getDiskonVoucher()));
        lblOngkir.setText(FormatUtil.rupiah(r.getOngkir()));
        lblTotal.setText(FormatUtil.rupiah(r.getTotal()));
    }

    private void prosesCheckout() {
        if (keranjangAktif == null || keranjangAktif.getItemDipilih().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada item yang dipilih.", "Checkout", JOptionPane.WARNING_MESSAGE);
            return;
        }
        MetodePembayaran metode = rbBank.isSelected()
                ? MetodePembayaran.BANK
                : (rbCod.isSelected() ? MetodePembayaran.COD : MetodePembayaran.QRIS);
        String bankSim = rbBank.isSelected() ? String.valueOf(cbBankSimulasi.getSelectedItem()) : "";
        List<ItemKeranjang> itemDipilih = keranjangAktif.getItemDipilih();

        btnBuatPesanan.setEnabled(false);
        btnBuatPesanan.setText("Memproses Pesanan...");

        new SwingWorker<Transaksi, Void>() {
            private Exception error;

            @Override
            protected Transaksi doInBackground() {
                try {
                    return driver.checkout(
                            idempotencyKeySesi,
                            tfNama.getText(), tfTelepon.getText(), taAlamat.getText(),
                            metode, bankSim, kodeVoucherTervalidasi, itemDipilih);
                } catch (Exception ex) {
                    this.error = ex;
                    return null;
                }
            }

            @Override
            protected void done() {
                btnBuatPesanan.setEnabled(true);
                btnBuatPesanan.setText("Konfirmasi & Buat Pesanan");
                if (error != null) {
                    JOptionPane.showMessageDialog(CheckoutPanel.this, error.getMessage(),
                            "Gagal Membuat Pesanan", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                try {
                    Transaksi trx = get();
                    if (trx != null) {
                        idempotencyKeySesi = UUID.randomUUID().toString();
                        onPesananBerhasil.accept(trx);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(CheckoutPanel.this, ex.getMessage(),
                            "Gagal Membuat Pesanan", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
