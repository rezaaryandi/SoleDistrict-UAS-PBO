package id.soledistrict.exception;

/**
 * Exception yang dilempar saat proses login, registrasi, atau validasi sesi gagal.
 */
public class AutentikasiException extends SoleDistrictException {

    public AutentikasiException(String pesan) {
        super(pesan);
    }

    public AutentikasiException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
