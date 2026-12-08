package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Kelas abstrak metode pembayaran simulasi sesuai diagram kelas resmi ({@code Pembayaran}).
 * Subclass ({@link QRIS}, {@link Bank}, {@link COD}) meng-override {@link #prosesPembayaran()} secara polimorfik.
 * Tidak meminta atau menyimpan data kartu/rekening asli.
 */
public abstract class Pembayaran {

    private final String id;
    private final long nominal;
    private String statusSimulasi;
    private String referensiSimulasi;
    private LocalDateTime waktuDiproses;

    protected Pembayaran(String id, long nominal) throws ValidasiException {
        if (id == null || id.isBlank()) {
            throw new ValidasiException("id", "ID pembayaran wajib diisi.");
        }
        if (nominal < 0) {
            throw new ValidasiException("nominal", "Nominal pembayaran tidak boleh negatif.");
        }
        this.id = id.trim();
        this.nominal = nominal;
        this.statusSimulasi = "MENUNGGU_SIMULASI";
        this.referensiSimulasi = "";
    }

    public String getId() {
        return id;
    }

    public long getNominal() {
        return nominal;
    }

    public String getStatusSimulasi() {
        return statusSimulasi;
    }

    protected void setStatusSimulasi(String statusSimulasi) {
        this.statusSimulasi = statusSimulasi;
    }

    public String getReferensiSimulasi() {
        return referensiSimulasi;
    }

    protected void setReferensiSimulasi(String referensiSimulasi) {
        this.referensiSimulasi = referensiSimulasi;
    }

    public LocalDateTime getWaktuDiproses() {
        return waktuDiproses;
    }

    protected void setWaktuDiproses(LocalDateTime waktuDiproses) {
        this.waktuDiproses = waktuDiproses;
    }

    /**
     * Memulihkan metadata pembayaran hasil pembacaan dari penyimpanan.
     *
     * @param status status simulasi tersimpan
     * @param referensi kode referensi simulasi
     * @param waktu waktu pemrosesan
     */
    public void pulihkanStatus(String status, String referensi, LocalDateTime waktu) {
        if (status != null && !status.isBlank()) {
            this.statusSimulasi = status;
        }
        if (referensi != null) {
            this.referensiSimulasi = referensi;
        }
        this.waktuDiproses = waktu;
    }

    /**
     * Mengembalikan jenis metode pembayaran.
     *
     * @return enum metode pembayaran
     */
    public abstract MetodePembayaran getMetode();

    /**
     * Menjalankan simulasi proses pembayaran sesuai karakteristik masing-masing metode.
     *
     * @return ringkasan hasil simulasi untuk ditampilkan ke pengguna
     */
    public abstract String prosesPembayaran();

    /**
     * Mengembalikan instruksi simulasi pembayaran yang ramah pengguna.
     *
     * @return teks instruksi
     */
    public abstract String getInstruksiPembayaran();

    /**
     * Menentukan apakah metode ini dapat ditandai terbayar (simulasi) saat admin menerima transaksi.
     * COD mengembalikan {@code false} karena pembayaran dilakukan ketika barang sampai.
     *
     * @return {@code true} untuk QRIS/Bank simulasi, {@code false} untuk COD
     */
    public abstract boolean isLunasOtomatisSaatDiterima();

    /**
     * Factory polimorfik untuk membentuk objek pembayaran dari enum metode.
     *
     * @param id ID pembayaran
     * @param metode metode pembayaran
     * @param nominal total tagihan dalam rupiah
     * @param bankTujuan opsional nama bank simulasi untuk metode BANK
     * @return instance konkret {@link Pembayaran}
     * @throws ValidasiException jika parameter tidak valid
     */
    public static Pembayaran buat(String id, MetodePembayaran metode, long nominal, String bankTujuan)
            throws ValidasiException {
        if (metode == null) {
            throw new ValidasiException("metodePembayaran", "Metode pembayaran wajib dipilih.");
        }
        switch (metode) {
            case QRIS:
                return new QRIS(id, nominal);
            case BANK:
                return new Bank(id, nominal, bankTujuan);
            case COD:
                return new COD(id, nominal);
            default:
                throw new ValidasiException("metodePembayaran", "Metode pembayaran tidak dikenali.");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Pembayaran)) {
            return false;
        }
        Pembayaran that = (Pembayaran) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
