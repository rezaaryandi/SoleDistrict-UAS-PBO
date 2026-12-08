package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Entitas transaksi pesanan pelanggan lengkap dengan snapshot alamat, rincian biaya,
 * objek pembayaran polimorfik, dan mesin status ({@link StatusTransaksi}).
 */
public class Transaksi {

    public static final long ONGKIR_STANDAR = 20_000L;

    private final String id;
    private final String nomorPesanan;
    private final String idempotencyKey;
    private final String customerId;
    private Customer akun;
    private final ArrayList<DetailTransaksi> daftarDetail;
    private final LocalDateTime tanggalPesan;
    private LocalDateTime tanggalDiputuskan;
    private StatusTransaksi status;
    private final String namaPenerimaSnapshot;
    private final String teleponSnapshot;
    private final String alamatSnapshot;
    private final MetodePembayaran metodePembayaran;
    private Pembayaran pembayaran;
    private final String kodeVoucher;
    private final long subtotalAsli;
    private final long diskonProduk;
    private final long diskonVoucher;
    private final long ongkir;
    private final long total;
    private String alasanPenolakan;

    public Transaksi(String id, String nomorPesanan, String idempotencyKey, String customerId,
                     Customer akun, List<DetailTransaksi> daftarDetail, LocalDateTime tanggalPesan,
                     LocalDateTime tanggalDiputuskan, StatusTransaksi status,
                     String namaPenerimaSnapshot, String teleponSnapshot, String alamatSnapshot,
                     MetodePembayaran metodePembayaran, Pembayaran pembayaran, String kodeVoucher,
                     long subtotalAsli, long diskonProduk, long diskonVoucher, long ongkir, long total,
                     String alasanPenolakan) throws ValidasiException {
        if (id == null || id.isBlank()) {
            throw new ValidasiException("id", "ID transaksi wajib diisi.");
        }
        if (customerId == null || customerId.isBlank()) {
            throw new ValidasiException("customerId", "ID pelanggan pada transaksi wajib diisi.");
        }
        if (daftarDetail == null || daftarDetail.isEmpty()) {
            throw new ValidasiException("daftarDetail", "Transaksi harus memiliki minimal satu item.");
        }
        if (namaPenerimaSnapshot == null || namaPenerimaSnapshot.isBlank()
                || alamatSnapshot == null || alamatSnapshot.isBlank()) {
            throw new ValidasiException("alamat", "Nama penerima dan alamat pengiriman wajib diisi.");
        }
        if (total < 0) {
            throw new ValidasiException("total", "Total transaksi tidak boleh negatif.");
        }
        this.id = id.trim();
        this.nomorPesanan = (nomorPesanan == null || nomorPesanan.isBlank()) ? this.id : nomorPesanan.trim();
        this.idempotencyKey = idempotencyKey == null ? "" : idempotencyKey.trim();
        this.customerId = customerId.trim();
        this.akun = akun;
        this.daftarDetail = new ArrayList<>(daftarDetail);
        this.tanggalPesan = tanggalPesan == null ? LocalDateTime.now() : tanggalPesan;
        this.tanggalDiputuskan = tanggalDiputuskan;
        this.status = status == null ? StatusTransaksi.MENUNGGU : status;
        this.namaPenerimaSnapshot = namaPenerimaSnapshot.trim();
        this.teleponSnapshot = teleponSnapshot == null ? "" : teleponSnapshot.trim();
        this.alamatSnapshot = alamatSnapshot.trim();
        this.metodePembayaran = metodePembayaran == null ? MetodePembayaran.QRIS : metodePembayaran;
        this.pembayaran = pembayaran;
        this.kodeVoucher = kodeVoucher == null ? "" : kodeVoucher.trim().toUpperCase();
        this.subtotalAsli = subtotalAsli;
        this.diskonProduk = diskonProduk;
        this.diskonVoucher = diskonVoucher;
        this.ongkir = ongkir;
        this.total = total;
        this.alasanPenolakan = alasanPenolakan == null ? "" : alasanPenolakan.trim();
    }

    public String getId() {
        return id;
    }

    public String getNomorPesanan() {
        return nomorPesanan;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getCustomerId() {
        return customerId;
    }

    public Customer getAkun() {
        return akun;
    }

    public void setAkun(Customer akun) {
        this.akun = akun;
    }

    public List<DetailTransaksi> getDaftarDetail() {
        return Collections.unmodifiableList(daftarDetail);
    }

    public LocalDateTime getTanggalPesan() {
        return tanggalPesan;
    }

    public LocalDateTime getTanggalDiputuskan() {
        return tanggalDiputuskan;
    }

    public StatusTransaksi getStatus() {
        return status;
    }

    public String getNamaPenerimaSnapshot() {
        return namaPenerimaSnapshot;
    }

    public String getTeleponSnapshot() {
        return teleponSnapshot;
    }

    public String getAlamatSnapshot() {
        return alamatSnapshot;
    }

    public MetodePembayaran getMetodePembayaran() {
        return metodePembayaran;
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public void setPembayaran(Pembayaran pembayaran) {
        this.pembayaran = pembayaran;
    }

    public String getKodeVoucher() {
        return kodeVoucher;
    }

    public long getSubtotalAsli() {
        return subtotalAsli;
    }

    public long getDiskonProduk() {
        return diskonProduk;
    }

    public long getSubtotalSetelahPromo() {
        return Math.max(0L, subtotalAsli - diskonProduk);
    }

    public long getDiskonVoucher() {
        return diskonVoucher;
    }

    public long getOngkir() {
        return ongkir;
    }

    public long getTotal() {
        return total;
    }

    public String getAlasanPenolakan() {
        return alasanPenolakan;
    }

    public int getTotalUnit() {
        return daftarDetail.stream().mapToInt(DetailTransaksi::getJumlah).sum();
    }

    /**
     * Mengubah status transaksi dari {@code MENUNGGU} menjadi {@code DITERIMA}.
     *
     * @param waktuPenerimaan stempel waktu penerimaan oleh admin
     * @throws ValidasiException jika transaksi sudah diputuskan sebelumnya
     */
    public void terima(LocalDateTime waktuPenerimaan) throws ValidasiException {
        if (!status.dapatDiubahKe(StatusTransaksi.DITERIMA)) {
            throw new ValidasiException("status",
                    "Transaksi " + nomorPesanan + " berstatus " + status.getLabel() + " dan tidak dapat diterima lagi.");
        }
        this.status = StatusTransaksi.DITERIMA;
        this.tanggalDiputuskan = waktuPenerimaan == null ? LocalDateTime.now() : waktuPenerimaan;
        if (this.pembayaran != null && this.pembayaran.isLunasOtomatisSaatDiterima()) {
            this.pembayaran.pulihkanStatus("TERVERIFIKASI_ADMIN",
                    this.pembayaran.getReferensiSimulasi(), this.tanggalDiputuskan);
        }
    }

    /**
     * Mengubah status transaksi dari {@code MENUNGGU} menjadi {@code DITOLAK} dengan alasan wajib.
     *
     * @param alasan alasan penolakan yang akan ditampilkan kepada pelanggan
     * @param waktuPenolakan stempel waktu penolakan
     * @throws ValidasiException jika status bukan MENUNGGU atau alasan kosong
     */
    public void tolak(String alasan, LocalDateTime waktuPenolakan) throws ValidasiException {
        if (!status.dapatDiubahKe(StatusTransaksi.DITOLAK)) {
            throw new ValidasiException("status",
                    "Transaksi " + nomorPesanan + " berstatus " + status.getLabel() + " dan tidak dapat ditolak lagi.");
        }
        if (alasan == null || alasan.trim().length() < 5) {
            throw new ValidasiException("alasanPenolakan", "Alasan penolakan wajib diisi minimal 5 karakter.");
        }
        this.status = StatusTransaksi.DITOLAK;
        this.alasanPenolakan = alasan.trim();
        this.tanggalDiputuskan = waktuPenolakan == null ? LocalDateTime.now() : waktuPenolakan;
        if (this.pembayaran != null) {
            this.pembayaran.pulihkanStatus("DIBATALKAN",
                    this.pembayaran.getReferensiSimulasi(), this.tanggalDiputuskan);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Transaksi)) {
            return false;
        }
        Transaksi that = (Transaksi) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
