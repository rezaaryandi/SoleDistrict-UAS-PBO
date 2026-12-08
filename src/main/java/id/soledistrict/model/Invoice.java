package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Dokumen invoice resmi yang diterbitkan tepat satu kali saat admin menerima transaksi.
 * Mengikuti kelas {@code Invoice} pada diagram kelas resmi (mengacu ke {@link Transaksi} dan {@link Pembayaran}).
 */
public class Invoice {

    private final String id;
    private final String nomorInvoice;
    private final Transaksi transaksi;
    private final Pembayaran pembayaran;
    private final LocalDateTime tanggalTerbit;

    public Invoice(String id, String nomorInvoice, Transaksi transaksi, Pembayaran pembayaran,
                   LocalDateTime tanggalTerbit) throws ValidasiException {
        if (id == null || id.isBlank() || nomorInvoice == null || nomorInvoice.isBlank()) {
            throw new ValidasiException("invoice", "ID dan nomor invoice wajib diisi.");
        }
        if (transaksi == null) {
            throw new ValidasiException("transaksi", "Invoice harus terhubung dengan satu transaksi.");
        }
        if (transaksi.getStatus() != StatusTransaksi.DITERIMA) {
            throw new ValidasiException("status", "Invoice hanya dapat diterbitkan untuk transaksi berstatus DITERIMA.");
        }
        this.id = id.trim();
        this.nomorInvoice = nomorInvoice.trim();
        this.transaksi = transaksi;
        this.pembayaran = pembayaran != null ? pembayaran : transaksi.getPembayaran();
        this.tanggalTerbit = tanggalTerbit == null ? LocalDateTime.now() : tanggalTerbit;
    }

    public String getId() {
        return id;
    }

    public String getNomorInvoice() {
        return nomorInvoice;
    }

    public Transaksi getTransaksi() {
        return transaksi;
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public LocalDateTime getTanggalTerbit() {
        return tanggalTerbit;
    }

    /**
     * Mengembalikan label status pembayaran yang akurat untuk ditampilkan pada invoice.
     * COD tidak diklaim lunas hanya karena transaksi diterima admin.
     *
     * @return status pembayaran untuk ditampilkan pada cetakan invoice
     */
    public String getStatusPembayaranTampilan() {
        if (pembayaran == null) {
            return "Menunggu Verifikasi";
        }
        if (pembayaran.getMetode() == MetodePembayaran.COD) {
            return "COD - Bayar Tunai Saat Barang Tiba";
        }
        return "Terverifikasi (Simulasi " + pembayaran.getMetode().getLabel() + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Invoice)) {
            return false;
        }
        Invoice invoice = (Invoice) o;
        return Objects.equals(nomorInvoice, invoice.nomorInvoice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nomorInvoice);
    }
}
