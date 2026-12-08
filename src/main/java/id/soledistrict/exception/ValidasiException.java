package id.soledistrict.exception;

/**
 * Exception yang dilempar ketika input pengguna atau aturan bisnis gagal validasi.
 */
public class ValidasiException extends SoleDistrictException {

    private final String namaField;

    /**
     * Membuat exception validasi tanpa mengikat ke satu field tertentu.
     *
     * @param pesan pesan kesalahan validasi
     */
    public ValidasiException(String pesan) {
        this(null, pesan);
    }

    /**
     * Membuat exception validasi dengan nama field terkait.
     *
     * @param namaField nama atribut atau field yang tidak valid
     * @param pesan pesan kesalahan validasi
     */
    public ValidasiException(String namaField, String pesan) {
        super(pesan);
        this.namaField = namaField;
    }

    /**
     * Mengembalikan nama field yang gagal validasi jika tersedia.
     *
     * @return nama field atau {@code null}
     */
    public String getNamaField() {
        return namaField;
    }
}
