package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;
import java.util.Objects;

/**
 * Kategori sepatu pada katalog SoleDistrict (misalnya Sneakers, Running, Casual, Formal, Sports, Outdoor).
 */
public class Kategori {

    private String id;
    private String nama;
    private String deskripsi;

    public Kategori(String id, String nama, String deskripsi) throws ValidasiException {
        setId(id);
        setNama(nama);
        setDeskripsi(deskripsi);
    }

    public Kategori(String id, String nama) throws ValidasiException {
        this(id, nama, "");
    }

    public String getId() {
        return id;
    }

    public final void setId(String id) throws ValidasiException {
        if (id == null || id.isBlank()) {
            throw new ValidasiException("id", "ID kategori wajib diisi.");
        }
        this.id = id.trim();
    }

    public String getNama() {
        return nama;
    }

    public final void setNama(String nama) throws ValidasiException {
        if (nama == null || nama.trim().length() < 2) {
            throw new ValidasiException("nama", "Nama kategori minimal 2 karakter.");
        }
        this.nama = nama.trim();
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public final void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi == null ? "" : deskripsi.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Kategori)) {
            return false;
        }
        Kategori kategori = (Kategori) o;
        return Objects.equals(id, kategori.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nama;
    }
}
