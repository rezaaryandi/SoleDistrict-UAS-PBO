package id.soledistrict.exception;

/**
 * Exception yang dilempar saat terjadi gangguan koneksi, HTTP error, atau kegagalan persistensi data.
 */
public class PenyimpananException extends SoleDistrictException {

    private final int statusHttp;
    private final boolean dapatDicobaUlang;

    public PenyimpananException(String pesan) {
        this(pesan, 0, false, null);
    }

    public PenyimpananException(String pesan, Throwable penyebab) {
        this(pesan, 0, true, penyebab);
    }

    public PenyimpananException(String pesan, int statusHttp, boolean dapatDicobaUlang, Throwable penyebab) {
        super(pesan, penyebab);
        this.statusHttp = statusHttp;
        this.dapatDicobaUlang = dapatDicobaUlang;
    }

    public int getStatusHttp() {
        return statusHttp;
    }

    public boolean isDapatDicobaUlang() {
        return dapatDicobaUlang;
    }
}
