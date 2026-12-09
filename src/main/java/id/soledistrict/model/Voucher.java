package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Voucher potongan harga belanja yang diterapkan pada subtotal barang setelah promo produk.
 * Voucher tidak pernah memotong ongkos kirim dan tidak menyebabkan total negatif.
 */
public class Voucher {

    private String id;
    private String kode;
    private String nama;
    private TipeDiskon tipeDiskon;
    private long nilaiDiskon;
    private long minimumPembelian;
    private Long maksimumPotongan;
    private LocalDate tanggalMulai;
    private LocalDate tanggalBerakhir;
    private boolean aktif;

    public Voucher(String id, String kode, String nama, TipeDiskon tipeDiskon, long nilaiDiskon,
                   long minimumPembelian, Long maksimumPotongan,
                   LocalDate tanggalMulai, LocalDate tanggalBerakhir, boolean aktif)
            throws ValidasiException {
        setId(id);
        setKode(kode);
        setNama(nama);
        setTipeDiskon(tipeDiskon);
        setNilaiDiskon(nilaiDiskon);
        setMinimumPembelian(minimumPembelian);
        setMaksimumPotongan(maksimumPotongan);
        setPeriode(tanggalMulai, tanggalBerakhir);
        this.aktif = aktif;
    }

    public String getId() {
        return id;
    }

    public final void setId(String id) throws ValidasiException {
        if (id == null || id.isBlank()) {
            throw new ValidasiException("id", "ID voucher wajib diisi.");
        }
        this.id = id.trim();
    }

    public String getKode() {
        return kode;
    }

    public final void setKode(String kode) throws ValidasiException {
        if (kode == null || kode.trim().length() < 3) {
            throw new ValidasiException("kode", "Kode voucher minimal 3 karakter.");
        }
        String normal = kode.trim().toUpperCase();
        if (!normal.matches("^[A-Z0-9_-]+$")) {
            throw new ValidasiException("kode", "Kode voucher hanya boleh huruf kapital, angka, garis bawah, atau tanda hubung.");
        }
        this.kode = normal;
    }

    public String getNama() {
        return nama;
    }

    public final void setNama(String nama) throws ValidasiException {
        if (nama == null || nama.isBlank()) {
            throw new ValidasiException("nama", "Nama voucher wajib diisi.");
        }
        this.nama = nama.trim();
    }

    public TipeDiskon getTipeDiskon() {
        return tipeDiskon;
    }

    public final void setTipeDiskon(TipeDiskon tipeDiskon) throws ValidasiException {
        if (tipeDiskon == null) {
            throw new ValidasiException("tipeDiskon", "Tipe diskon voucher wajib dipilih.");
        }
        this.tipeDiskon = tipeDiskon;
    }

    public long getNilaiDiskon() {
        return nilaiDiskon;
    }

    public final void setNilaiDiskon(long nilaiDiskon) throws ValidasiException {
        if (nilaiDiskon <= 0) {
            throw new ValidasiException("nilaiDiskon", "Nilai diskon voucher harus lebih dari 0.");
        }
        if (this.tipeDiskon == TipeDiskon.PERSEN && nilaiDiskon > 90) {
            throw new ValidasiException("nilaiDiskon", "Persentase diskon voucher maksimal 90%.");
        }
        this.nilaiDiskon = nilaiDiskon;
    }

    public long getMinimumPembelian() {
        return minimumPembelian;
    }

    public final void setMinimumPembelian(long minimumPembelian) throws ValidasiException {
        if (minimumPembelian < 0) {
            throw new ValidasiException("minimumPembelian", "Minimum pembelian tidak boleh negatif.");
        }
        this.minimumPembelian = minimumPembelian;
    }

    public Long getMaksimumPotongan() {
        return maksimumPotongan;
    }

    public final void setMaksimumPotongan(Long maksimumPotongan) throws ValidasiException {
        if (maksimumPotongan != null && maksimumPotongan <= 0) {
            throw new ValidasiException("maksimumPotongan", "Maksimum potongan harus lebih dari 0 jika diisi.");
        }
        this.maksimumPotongan = maksimumPotongan;
    }

    public LocalDate getTanggalMulai() {
        return tanggalMulai;
    }

    public LocalDate getTanggalBerakhir() {
        return tanggalBerakhir;
    }

    public final void setPeriode(LocalDate mulai, LocalDate berakhir) throws ValidasiException {
        if (mulai == null || berakhir == null) {
            throw new ValidasiException("periode", "Periode aktif voucher wajib diisi.");
        }
        if (berakhir.isBefore(mulai)) {
            throw new ValidasiException("periode", "Tanggal berakhir voucher tidak boleh sebelum tanggal mulai.");
        }
        this.tanggalMulai = mulai;
        this.tanggalBerakhir = berakhir;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public boolean isBerlakuPada(LocalDate tanggal) {
        return aktif && tanggal != null
                && !tanggal.isBefore(tanggalMulai)
                && !tanggal.isAfter(tanggalBerakhir);
    }

    /**
     * Memvalidasi kelayakan voucher dan menghitung potongan rupiah terhadap subtotal barang setelah promo.
     *
     * @param subtotalSetelahPromo subtotal barang setelah diskon produk
     * @param tanggal tanggal checkout
     * @return nominal potongan voucher dalam rupiah
     * @throws ValidasiException jika voucher nonaktif, belum/sudah kedaluwarsa, atau belum memenuhi minimum pembelian
     */
    public long validasiDanHitungPotongan(long subtotalSetelahPromo, LocalDate tanggal)
            throws ValidasiException {
        if (!aktif) {
            throw new ValidasiException("kodeVoucher", "Voucher " + kode + " sedang tidak aktif.");
        }
        if (tanggal == null || tanggal.isBefore(tanggalMulai)) {
            throw new ValidasiException("kodeVoucher", "Voucher " + kode + " belum mulai berlaku.");
        }
        if (tanggal.isAfter(tanggalBerakhir)) {
            throw new ValidasiException("kodeVoucher", "Voucher " + kode + " sudah kedaluwarsa.");
        }
        if (subtotalSetelahPromo < minimumPembelian) {
            throw new ValidasiException("kodeVoucher", String.format(
                    "Minimal pembelian untuk voucher %s adalah Rp%,d.", kode, minimumPembelian).replace(',', '.'));
        }
        long potongan;
        if (tipeDiskon == TipeDiskon.PERSEN) {
            potongan = (subtotalSetelahPromo * nilaiDiskon) / 100L;
        } else {
            potongan = nilaiDiskon;
        }
        if (maksimumPotongan != null) {
            potongan = Math.min(potongan, maksimumPotongan);
        }
        return Math.min(subtotalSetelahPromo, Math.max(0L, potongan));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Voucher)) {
            return false;
        }
        Voucher voucher = (Voucher) o;
        return Objects.equals(id, voucher.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
