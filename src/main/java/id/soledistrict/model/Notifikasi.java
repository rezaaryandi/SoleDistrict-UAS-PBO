package id.soledistrict.model;

import java.time.LocalDateTime;

/**
 * Model notifikasi turunan untuk dashboard admin (stok menipis, stok habis, dan pesanan menunggu).
 * Tidak membutuhkan tabel database tersendiri karena dihitung langsung dari data aktual.
 */
public class Notifikasi {

    public enum Tipe {
        STOK_HABIS("Stok Habis"),
        STOK_MENIPIS("Stok Menipis"),
        TRANSAKSI_MENUNGGU("Pesanan Menunggu");

        private final String label;

        Tipe(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final Tipe tipe;
    private final String judul;
    private final String pesan;
    private final String referensiId;
    private final LocalDateTime waktu;

    public Notifikasi(Tipe tipe, String judul, String pesan, String referensiId, LocalDateTime waktu) {
        this.tipe = tipe;
        this.judul = judul;
        this.pesan = pesan;
        this.referensiId = referensiId;
        this.waktu = waktu == null ? LocalDateTime.now() : waktu;
    }

    public Tipe getTipe() {
        return tipe;
    }

    public String getJudul() {
        return judul;
    }

    public String getPesan() {
        return pesan;
    }

    public String getReferensiId() {
        return referensiId;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }
}
