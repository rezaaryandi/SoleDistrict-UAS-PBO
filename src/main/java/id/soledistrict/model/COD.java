package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;
import java.time.LocalDateTime;

/**
 * Implementasi simulasi pembayaran Bayar di Tempat (Cash on Delivery / COD).
 * Penerimaan pesanan oleh admin tidak otomatis menandai COD sebagai sudah dibayar lunas.
 */
public class COD extends Pembayaran {

    public COD(String id, long nominal) throws ValidasiException {
        super(id, nominal);
    }

    @Override
    public MetodePembayaran getMetode() {
        return MetodePembayaran.COD;
    }

    @Override
    public String prosesPembayaran() {
        String kode = "COD-SD-" + getId().replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        if (kode.length() > 20) {
            kode = kode.substring(0, 20);
        }
        setReferensiSimulasi(kode);
        setStatusSimulasi("MENUNGGU_BAYAR_DI_TEMPAT");
        setWaktuDiproses(LocalDateTime.now());
        return "Pesanan COD tercatat (" + kode + "). Pembayaran tunai dilakukan saat paket tiba.";
    }

    @Override
    public String getInstruksiPembayaran() {
        return "Bayar di Tempat (COD): Siapkan uang pas saat kurir mengantarkan pesanan (Ref: "
                + getReferensiSimulasi() + ").";
    }

    @Override
    public boolean isLunasOtomatisSaatDiterima() {
        return false;
    }
}
