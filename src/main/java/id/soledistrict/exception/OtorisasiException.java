package id.soledistrict.exception;

/**
 * Exception yang dilempar ketika akun tidak memiliki hak akses untuk operasi tertentu.
 */
public class OtorisasiException extends SoleDistrictException {

    public OtorisasiException(String pesan) {
        super(pesan);
    }
}
