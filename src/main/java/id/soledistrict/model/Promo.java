package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Promo potongan harga khusus untuk satu produk dalam rentang tanggal aktif tertentu.
 * Seluruh perhitungan memakai integer rupiah ({@code long}) dengan pembulatan ke bawah yang konsisten.
 */
public class Promo {

    private String id;
    private String barangId;
    private String namaPromo;
    private TipeDiskon tipeDiskon;
    private long nilaiDiskon;
    private LocalDate tanggalMulai;
    private LocalDate tanggalBerakhir;
    private boolean aktif;

    public Promo(String id, String barangId, String namaPromo, TipeDiskon tipeDiskon,
                 long nilaiDiskon, LocalDate tanggalMulai, LocalDate tanggalBerakhir, boolean aktif)
            throws ValidasiException {
        setId(id);
        setBarangId(barangId);
        setNamaPromo(namaPromo);
        setTipeDiskon(tipeDiskon);
        setNilaiDiskon(nilaiDiskon);
        setPeriode(tanggalMulai, tanggalBerakhir);
        this.aktif = aktif;
    }

    public String getId() {
        return id;
    }

    public final void setId(String id) throws ValidasiException {
        if (id == null || id.isBlank()) {
            throw new ValidasiException("id", "ID promo wajib diisi.");
        }
        this.id = id.trim();
    }

    public String getBarangId() {
        return barangId;
    }

    public final void setBarangId(String barangId) throws ValidasiException {
        if (barangId == null || barangId.isBlank()) {
            throw new ValidasiException("barangId", "ID barang pada promo wajib diisi.");
        }
        this.barangId = barangId.trim();
    }

    public String getNamaPromo() {
        return namaPromo;
    }

    public final void setNamaPromo(String namaPromo) throws ValidasiException {
        if (namaPromo == null || namaPromo.isBlank()) {
            throw new ValidasiException("namaPromo", "Nama promo wajib diisi.");
        }
        this.namaPromo = namaPromo.trim();
    }

    public TipeDiskon getTipeDiskon() {
        return tipeDiskon;
    }

    public final void setTipeDiskon(TipeDiskon tipeDiskon) throws ValidasiException {
        if (tipeDiskon == null) {
            throw new ValidasiException("tipeDiskon", "Tipe diskon promo wajib dipilih.");
        }
        this.tipeDiskon = tipeDiskon;
    }

    public long getNilaiDiskon() {
        return nilaiDiskon;
    }

    public final void setNilaiDiskon(long nilaiDiskon) throws ValidasiException {
        if (nilaiDiskon <= 0) {
            throw new ValidasiException("nilaiDiskon", "Nilai diskon promo harus lebih dari 0.");
        }
        if (this.tipeDiskon == TipeDiskon.PERSEN && nilaiDiskon > 90) {
            throw new ValidasiException("nilaiDiskon", "Persentase diskon promo maksimal 90%.");
        }
        this.nilaiDiskon = nilaiDiskon;
    }

    public LocalDate getTanggalMulai() {
        return tanggalMulai;
    }

    public LocalDate getTanggalBerakhir() {
        return tanggalBerakhir;
    }

    public final void setPeriode(LocalDate mulai, LocalDate berakhir) throws ValidasiException {
        if (mulai == null || berakhir == null) {
            throw new ValidasiException("periode", "Tanggal mulai dan berakhir promo wajib diisi.");
        }
        if (berakhir.isBefore(mulai)) {
            throw new ValidasiException("periode", "Tanggal berakhir promo tidak boleh mendahului tanggal mulai.");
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

    /**
     * Memeriksa apakah promo aktif pada tanggal yang diminta.
     *
     * @param tanggal tanggal pengecekan
     * @return {@code true} jika promo aktif dan dalam rentang tanggal
     */
    public boolean isAktifPada(LocalDate tanggal) {
        if (!aktif || tanggal == null) {
            return false;
        }
        return !tanggal.isBefore(tanggalMulai) && !tanggal.isAfter(tanggalBerakhir);
    }

    /**
     * Menghitung besaran potongan harga terhadap harga asli produk pada tanggal tertentu.
     *
     * @param hargaAsli harga asli produk dalam rupiah
     * @param tanggal tanggal transaksi
     * @return nominal potongan dalam rupiah (tidak pernah melebihi harga asli)
     */
    public long hitungPotongan(long hargaAsli, LocalDate tanggal) {
        if (hargaAsli <= 0 || !isAktifPada(tanggal)) {
            return 0L;
        }
        long potongan;
        if (tipeDiskon == TipeDiskon.PERSEN) {
            potongan = (hargaAsli * nilaiDiskon) / 100L;
        } else {
            potongan = nilaiDiskon;
        }
        return Math.min(hargaAsli, Math.max(0L, potongan));
    }

    public String getLabelSingkat() {
        if (tipeDiskon == TipeDiskon.PERSEN) {
            return "-" + nilaiDiskon + "%";
        }
        return "-Rp" + String.format("%,d", nilaiDiskon).replace(',', '.');
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Promo)) {
            return false;
        }
        Promo promo = (Promo) o;
        return Objects.equals(id, promo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
