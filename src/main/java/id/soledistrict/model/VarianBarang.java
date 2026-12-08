package id.soledistrict.model;

import id.soledistrict.exception.StokTidakCukupException;
import id.soledistrict.exception.ValidasiException;
import java.util.Objects;

/**
 * Varian ukuran dan warna milik satu produk sepatu, lengkap dengan pelacakan stok fisik dan stok reservasi.
 * Aturan invarian: {@code stokFisik >= stokReservasi >= 0}, sehingga {@code stokTersedia = stokFisik - stokReservasi}.
 */
public class VarianBarang {

    public static final int AMBANG_STOK_MENIPIS_DEFAULT = 5;

    private String id;
    private String barangId;
    private String sku;
    private int ukuran;
    private String warna;
    private int stokFisik;
    private int stokReservasi;
    private boolean aktif;

    public VarianBarang(String id, String barangId, String sku, int ukuran, String warna,
                        int stokFisik, int stokReservasi, boolean aktif) throws ValidasiException {
        setId(id);
        setBarangId(barangId);
        setSku(sku);
        setUkuran(ukuran);
        setWarna(warna);
        if (stokFisik < 0 || stokReservasi < 0) {
            throw new ValidasiException("stok", "Stok fisik dan reservasi tidak boleh negatif.");
        }
        if (stokReservasi > stokFisik) {
            throw new ValidasiException("stok", "Stok reservasi tidak boleh melebihi stok fisik.");
        }
        this.stokFisik = stokFisik;
        this.stokReservasi = stokReservasi;
        this.aktif = aktif;
    }

    public String getId() {
        return id;
    }

    public final void setId(String id) throws ValidasiException {
        if (id == null || id.isBlank()) {
            throw new ValidasiException("id", "ID varian wajib diisi.");
        }
        this.id = id.trim();
    }

    public String getBarangId() {
        return barangId;
    }

    public final void setBarangId(String barangId) throws ValidasiException {
        if (barangId == null || barangId.isBlank()) {
            throw new ValidasiException("barangId", "ID barang pada varian wajib diisi.");
        }
        this.barangId = barangId.trim();
    }

    public String getSku() {
        return sku;
    }

    public final void setSku(String sku) throws ValidasiException {
        if (sku == null || sku.isBlank()) {
            throw new ValidasiException("sku", "SKU varian wajib diisi.");
        }
        this.sku = sku.trim().toUpperCase();
    }

    public int getUkuran() {
        return ukuran;
    }

    public final void setUkuran(int ukuran) throws ValidasiException {
        if (ukuran < 30 || ukuran > 50) {
            throw new ValidasiException("ukuran", "Ukuran sepatu EU harus di antara 30 hingga 50.");
        }
        this.ukuran = ukuran;
    }

    public String getWarna() {
        return warna;
    }

    public final void setWarna(String warna) throws ValidasiException {
        if (warna == null || warna.isBlank()) {
            throw new ValidasiException("warna", "Warna varian wajib diisi.");
        }
        this.warna = warna.trim();
    }

    public int getStokFisik() {
        return stokFisik;
    }

    public int getStokReservasi() {
        return stokReservasi;
    }

    /**
     * Menghitung jumlah stok yang masih tersedia untuk dipesan pelanggan.
     *
     * @return stok fisik dikurangi stok reservasi
     */
    public int getStokTersedia() {
        return Math.max(0, stokFisik - stokReservasi);
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public boolean isHabis() {
        return !aktif || getStokTersedia() <= 0;
    }

    public boolean isStokMenipis(int ambang) {
        int tersedia = getStokTersedia();
        return aktif && tersedia > 0 && tersedia <= ambang;
    }

    /**
     * Mereservasi stok saat pelanggan melakukan checkout (status transaksi MENUNGGU).
     *
     * @param jumlah jumlah pasang yang dipesan
     * @throws ValidasiException jika jumlah tidak positif
     * @throws StokTidakCukupException jika stok tersedia tidak mencukupi
     */
    public void reservasi(int jumlah) throws ValidasiException, StokTidakCukupException {
        if (jumlah <= 0) {
            throw new ValidasiException("jumlah", "Jumlah reservasi harus lebih dari 0.");
        }
        if (!aktif || jumlah > getStokTersedia()) {
            throw new StokTidakCukupException(sku, jumlah, getStokTersedia());
        }
        this.stokReservasi += jumlah;
    }

    /**
     * Melepaskan reservasi stok saat admin menolak transaksi tanpa mengubah stok fisik.
     *
     * @param jumlah jumlah pasang yang dibatalkan
     * @throws ValidasiException jika jumlah melebihi reservasi saat ini
     */
    public void lepaskanReservasi(int jumlah) throws ValidasiException {
        if (jumlah <= 0) {
            throw new ValidasiException("jumlah", "Jumlah pelepasan reservasi harus lebih dari 0.");
        }
        if (jumlah > this.stokReservasi) {
            throw new ValidasiException("stokReservasi", "Pelepasan reservasi melebihi stok reservasi saat ini.");
        }
        this.stokReservasi -= jumlah;
    }

    /**
     * Mengurangi stok fisik sekaligus melepaskan reservasi saat admin menerima transaksi.
     *
     * @param jumlah jumlah pasang yang diterima
     * @throws ValidasiException jika jumlah melanggar invarian stok
     */
    public void konfirmasiPengurangan(int jumlah) throws ValidasiException {
        if (jumlah <= 0) {
            throw new ValidasiException("jumlah", "Jumlah pengurangan stok harus lebih dari 0.");
        }
        if (jumlah > this.stokReservasi || jumlah > this.stokFisik) {
            throw new ValidasiException("stok", "Stok fisik atau reservasi tidak mencukupi untuk konfirmasi transaksi.");
        }
        this.stokFisik -= jumlah;
        this.stokReservasi -= jumlah;
    }

    /**
     * Mengubah stok fisik oleh admin. Admin dilarang menurunkan stok fisik di bawah stok reservasi aktif.
     *
     * @param stokFisikBaru jumlah stok fisik baru
     * @throws ValidasiException jika stok baru negatif atau lebih kecil dari stok reservasi
     */
    public void sesuaikanStokFisik(int stokFisikBaru) throws ValidasiException {
        if (stokFisikBaru < 0) {
            throw new ValidasiException("stokFisik", "Stok fisik tidak boleh negatif.");
        }
        if (stokFisikBaru < this.stokReservasi) {
            throw new ValidasiException("stokFisik",
                    "Stok fisik tidak boleh kurang dari stok reservasi aktif (" + this.stokReservasi + " pasang).");
        }
        this.stokFisik = stokFisikBaru;
    }

    public String getLabelVarian() {
        return warna + " / EU " + ukuran;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof VarianBarang)) {
            return false;
        }
        VarianBarang that = (VarianBarang) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return sku + " (" + getLabelVarian() + " | Tersedia: " + getStokTersedia() + ")";
    }
}
