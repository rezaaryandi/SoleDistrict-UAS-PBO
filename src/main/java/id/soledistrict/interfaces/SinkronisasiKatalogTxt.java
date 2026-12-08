package id.soledistrict.interfaces;

import id.soledistrict.exception.PenyimpananException;
import id.soledistrict.exception.ValidasiException;
import id.soledistrict.model.Barang;
import java.nio.file.Path;
import java.util.List;

/**
 * Kontrak impor, ekspor, dan pembuatan SQL seed katalog dari/ke berkas TXT UTF-8.
 */
public interface SinkronisasiKatalogTxt {

    /**
     * Membaca dan memvalidasi daftar produk beserta variannya dari berkas TXT.
     *
     * @param pathBarang lokasi berkas {@code barang.txt}
     * @param pathVarian lokasi berkas {@code varian.txt}
     * @return daftar barang lengkap dengan kategori, merek, promo, dan varian
     * @throws ValidasiException jika format atau data di berkas tidak valid
     * @throws PenyimpananException jika berkas gagal dibaca
     */
    List<Barang> imporDariTxt(Path pathBarang, Path pathVarian)
            throws ValidasiException, PenyimpananException;

    /**
     * Mengekspor katalog produk dan varian ke berkas TXT dengan format terstandar.
     *
     * @param daftarBarang daftar barang yang akan diekspor
     * @param pathBarang lokasi tujuan {@code barang.txt}
     * @param pathVarian lokasi tujuan {@code varian.txt}
     * @throws PenyimpananException jika berkas gagal ditulis
     */
    void eksporKeTxt(List<Barang> daftarBarang, Path pathBarang, Path pathVarian)
            throws PenyimpananException;

    /**
     * Menghasilkan skrip SQL seed idempoten untuk dijalankan di Supabase SQL Editor.
     *
     * @param daftarBarang daftar barang sumber
     * @param outputSql lokasi berkas {@code seed.sql}
     * @throws PenyimpananException jika skrip SQL gagal ditulis
     */
    void hasilkanSeedSql(List<Barang> daftarBarang, Path outputSql)
            throws PenyimpananException;
}
