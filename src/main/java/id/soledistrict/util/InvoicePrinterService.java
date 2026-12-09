package id.soledistrict.util;

import id.soledistrict.exception.PenyimpananException;
import id.soledistrict.interfaces.PencetakInvoice;
import id.soledistrict.model.DetailTransaksi;
import id.soledistrict.model.Invoice;
import id.soledistrict.model.Pembayaran;
import id.soledistrict.model.Transaksi;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;

/**
 * Implementasi standar {@link PencetakInvoice} menggunakan dialog printer Java ({@link PrinterJob}).
 * Kegagalan pencetakan hanya melempar exception lokal dan tidak membatalkan transaksi yang telah diterima.
 */
public class InvoicePrinterService implements PencetakInvoice {

    @Override
    public String buatTeksPreview(Invoice invoice) {
        if (invoice == null || invoice.getTransaksi() == null) {
            return "Data invoice tidak tersedia.";
        }
        Transaksi trx = invoice.getTransaksi();
        Pembayaran pay = invoice.getPembayaran();

        StringBuilder sb = new StringBuilder();
        sb.append("==================================================================\n");
        sb.append("                        SOLEDISTRICT.\n");
        sb.append("            Urban Streetwear & Curated Footwear Store\n");
        sb.append("==================================================================\n");
        sb.append(String.format("Nomor Invoice   : %s\n", invoice.getNomorInvoice()));
        sb.append(String.format("Nomor Pesanan   : %s\n", trx.getNomorPesanan()));
        sb.append(String.format("Tanggal Terbit  : %s\n", FormatUtil.waktu(invoice.getTanggalTerbit())));
        sb.append(String.format("Status Pesanan  : %s\n", trx.getStatus().getLabel()));
        sb.append("------------------------------------------------------------------\n");
        sb.append("PENERIMA & PENGIRIMAN\n");
        sb.append(String.format("Nama Penerima   : %s\n", trx.getNamaPenerimaSnapshot()));
        sb.append(String.format("Telepon         : %s\n", trx.getTeleponSnapshot().isEmpty() ? "-" : trx.getTeleponSnapshot()));
        sb.append(String.format("Alamat          : %s\n", trx.getAlamatSnapshot()));
        sb.append("------------------------------------------------------------------\n");
        sb.append("RINCIAN ITEM\n");
        int no = 1;
        for (DetailTransaksi d : trx.getDaftarDetail()) {
            sb.append(String.format("%d. %s [%s]\n", no++, d.getNamaBarangSnapshot(), d.getSkuSnapshot()));
            sb.append(String.format("   Varian: %s | %d x %s = %s\n",
                    d.getLabelVarianSnapshot(),
                    d.getJumlah(),
                    FormatUtil.rupiah(d.getHargaAkhirSnapshot()),
                    FormatUtil.rupiah(d.getSubtotal())));
        }
        sb.append("------------------------------------------------------------------\n");
        sb.append(String.format("%-32s %32s\n", "Subtotal Asli", FormatUtil.rupiah(trx.getSubtotalAsli())));
        if (trx.getDiskonProduk() > 0) {
            sb.append(String.format("%-32s %32s\n", "Diskon Promo Produk", "-" + FormatUtil.rupiah(trx.getDiskonProduk())));
        }
        if (trx.getDiskonVoucher() > 0) {
            sb.append(String.format("%-32s %32s\n",
                    "Voucher (" + trx.getKodeVoucher() + ")", "-" + FormatUtil.rupiah(trx.getDiskonVoucher())));
        }
        sb.append(String.format("%-32s %32s\n", "Ongkos Kirim (Simulasi)", FormatUtil.rupiah(trx.getOngkir())));
        sb.append("==================================================================\n");
        sb.append(String.format("%-32s %32s\n", "TOTAL TAGIHAN", FormatUtil.rupiah(trx.getTotal())));
        sb.append("==================================================================\n");
        sb.append(String.format("Metode Bayar    : %s\n", trx.getMetodePembayaran().getLabel()));
        if (pay != null && !pay.getReferensiSimulasi().isEmpty()) {
            sb.append(String.format("Referensi       : %s\n", pay.getReferensiSimulasi()));
        }
        sb.append(String.format("Status Bayar    : %s\n", invoice.getStatusPembayaranTampilan()));
        sb.append("------------------------------------------------------------------\n");
        sb.append("Terima kasih telah melangkah bersama SOLEDISTRICT.\n");
        sb.append("Simpan invoice ini sebagai bukti transaksi resmi.\n");
        return sb.toString();
    }

    @Override
    public boolean cetak(Invoice invoice) throws PenyimpananException {
        String isi = buatTeksPreview(invoice);
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Invoice-" + invoice.getNomorInvoice());
        job.setPrintable((Graphics graphics, PageFormat pageFormat, int pageIndex) -> {
            if (pageIndex > 0) {
                return Printable.NO_SUCH_PAGE;
            }
            Graphics2D g2 = (Graphics2D) graphics;
            g2.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Monospaced", Font.PLAIN, 10));

            int y = 24;
            int lineHeight = 14;
            for (String line : isi.split("\n")) {
                g2.drawString(line, 18, y);
                y += lineHeight;
            }
            return Printable.PAGE_EXISTS;
        });

        if (!job.printDialog()) {
            return false;
        }
        try {
            job.print();
            return true;
        } catch (PrinterException ex) {
            throw new PenyimpananException(
                    "Gagal mencetak invoice ke printer: " + ex.getMessage()
                            + ". Transaksi tetap tersimpan dan invoice dapat dicetak ulang.", ex);
        }
    }
}
