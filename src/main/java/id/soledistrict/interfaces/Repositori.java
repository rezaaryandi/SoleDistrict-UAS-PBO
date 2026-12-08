package id.soledistrict.interfaces;

import id.soledistrict.exception.PenyimpananException;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak generik operasi baca dan tulis data untuk setiap entitas domain.
 *
 * @param <T> tipe entitas domain
 * @param <ID> tipe pengenal unik entitas
 */
public interface Repositori<T, ID> {

    /**
     * Mengambil seluruh data entitas dari penyimpanan.
     *
     * @return daftar entitas
     * @throws PenyimpananException jika gagal mengakses penyimpanan
     */
    List<T> cariSemua() throws PenyimpananException;

    /**
     * Mencari satu entitas berdasarkan ID uniknya.
     *
     * @param id pengenal unik entitas
     * @return entitas jika ditemukan
     * @throws PenyimpananException jika gagal mengakses penyimpanan
     */
    Optional<T> cariBerdasarkanId(ID id) throws PenyimpananException;

    /**
     * Menyimpan entitas baru atau memperbarui entitas yang sudah ada.
     *
     * @param entitas objek yang akan disimpan
     * @return entitas hasil penyimpanan
     * @throws PenyimpananException jika operasi tulis gagal
     */
    T simpan(T entitas) throws PenyimpananException;

    /**
     * Menghapus entitas berdasarkan ID uniknya.
     *
     * @param id pengenal unik entitas
     * @throws PenyimpananException jika penghapusan gagal atau melanggar relasi
     */
    void hapus(ID id) throws PenyimpananException;
}
