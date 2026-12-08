package id.soledistrict.interfaces;

import id.soledistrict.exception.PenyimpananException;
import id.soledistrict.model.Invoice;

/**
 * Kontrak pembuatan pratinjau dan pencetakan invoice resmi SoleDistrict.
 * Terpisah dari lapisan Swing agar domain tidak bergantung pada pustaka GUI.
 */
public interface PencetakInvoice {

    /**
     * Membentuk teks terformat untuk pratinjau dan pencetakan invoice.
     *
     * @param invoice objek invoice yang telah diterbitkan
     * @return teks invoice siap tampil atau cetak
     */
    String buatTeksPreview(Invoice invoice);

    /**
     * Mengirim dokumen invoice ke dialog printer sistem.
     *
     * @param invoice objek invoice yang akan dicetak
     * @return {@code true} jika pengguna mengonfirmasi pencetakan, {@code false} jika dibatalkan
     * @throws PenyimpananException jika perangkat cetak mengalami kegagalan
     */
    boolean cetak(Invoice invoice) throws PenyimpananException;
}
