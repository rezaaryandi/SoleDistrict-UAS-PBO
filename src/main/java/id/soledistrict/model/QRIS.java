package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;
import java.time.LocalDateTime;

/**
 * Implementasi simulasi pembayaran melalui QRIS SoleDistrict.
 */
public class QRIS extends Pembayaran {

    public QRIS(String id, long nominal) throws ValidasiException {
        super(id, nominal);
    }

    @Override
    public MetodePembayaran getMetode() {
        return MetodePembayaran.QRIS;
    }

    @Override
    public String prosesPembayaran() {
        String kode = "QRIS-SD-" + getId().replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        if (kode.length() > 22) {
            kode = kode.substring(0, 22);
        }
        setReferensiSimulasi(kode);
        setStatusSimulasi("SIMULASI_QRIS_TERCATAT");
        setWaktuDiproses(LocalDateTime.now());
        return "Simulasi QRIS tercatat dengan referensi " + kode + ". Menunggu konfirmasi admin.";
    }

    @Override
    public String getInstruksiPembayaran() {
        return "Simulasi QRIS: Kode referensi " + getReferensiSimulasi()
                + " dibuat otomatis tanpa meminta data dompet digital asli.";
    }

    @Override
    public boolean isLunasOtomatisSaatDiterima() {
        return true;
    }
}
