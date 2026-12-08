package id.soledistrict.exception;

/**
 * Kelas dasar untuk seluruh exception domain dan infrastruktur pada aplikasi SoleDistrict.
 * Digunakan agar batas UI dapat menangkap dan menampilkan pesan kesalahan secara terstruktur.
 */
public class SoleDistrictException extends Exception {

    /**
     * Membuat exception dengan pesan kesalahan yang jelas bagi pengguna atau pengembang.
     *
     * @param pesan deskripsi kesalahan
     */
    public SoleDistrictException(String pesan) {
        super(pesan);
    }

    /**
     * Membuat exception dengan pesan dan penyebab asalnya.
     *
     * @param pesan deskripsi kesalahan
     * @param penyebab exception asal
     */
    public SoleDistrictException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
