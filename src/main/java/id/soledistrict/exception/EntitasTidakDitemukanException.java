package id.soledistrict.exception;

/**
 * Exception yang dilempar ketika entitas yang diminta tidak ditemukan di penyimpanan.
 */
public class EntitasTidakDitemukanException extends SoleDistrictException {

    public EntitasTidakDitemukanException(String jenisEntitas, String id) {
        super(jenisEntitas + " dengan ID '" + id + "' tidak ditemukan.");
    }
}
