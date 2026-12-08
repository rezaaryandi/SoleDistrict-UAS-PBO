package id.soledistrict.interfaces;

/**
 * Kontrak untuk objek katalog yang mendukung perhitungan potongan harga dalam integer rupiah.
 */
public interface DapatDihitungDiskon {

    /**
     * Mengembalikan harga asli sebelum potongan dalam rupiah.
     *
     * @return harga asli
     */
    long getHargaAsli();

    /**
     * Menghitung besaran potongan aktif dalam rupiah.
     *
     * @return nominal potongan
     */
    long hitungNominalDiskon();

    /**
     * Menghitung harga akhir setelah diskon dalam rupiah.
     *
     * @return harga akhir minimal nol
     */
    long hitungHargaAkhir();
}
