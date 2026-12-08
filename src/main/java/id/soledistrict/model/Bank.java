package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;
import java.time.LocalDateTime;

/**
 * Implementasi simulasi pembayaran melalui transfer Virtual Account bank.
 * Tidak pernah meminta nomor rekening pribadi atau data kartu pengguna.
 */
public class Bank extends Pembayaran {

    private final String namaBankSimulasi;

    public Bank(String id, long nominal) throws ValidasiException {
        this(id, nominal, "BCA Virtual Account (Simulasi)");
    }

    public Bank(String id, long nominal, String namaBankSimulasi) throws ValidasiException {
        super(id, nominal);
        this.namaBankSimulasi = (namaBankSimulasi == null || namaBankSimulasi.isBlank())
                ? "BCA Virtual Account (Simulasi)"
                : namaBankSimulasi.trim();
    }

    public String getNamaBankSimulasi() {
        return namaBankSimulasi;
    }

    @Override
    public MetodePembayaran getMetode() {
        return MetodePembayaran.BANK;
    }

    @Override
    public String prosesPembayaran() {
        String suffix = String.valueOf(Math.abs(getId().hashCode() % 90000000) + 10000000);
        String va = "VA-SD-" + suffix;
        setReferensiSimulasi(va);
        setStatusSimulasi("SIMULASI_TRANSFER_TERCATAT");
        setWaktuDiproses(LocalDateTime.now());
        return "Simulasi Transfer " + namaBankSimulasi + " (" + va + ") tercatat. Menunggu verifikasi admin.";
    }

    @Override
    public String getInstruksiPembayaran() {
        return "Simulasi Transfer Bank (" + namaBankSimulasi + ") ke nomor VA simulasi "
                + getReferensiSimulasi() + ". Tidak menggunakan rekening asli.";
    }

    @Override
    public boolean isLunasOtomatisSaatDiterima() {
        return true;
    }
}
