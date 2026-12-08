package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;
import java.util.Objects;

/**
 * Merek sepatu yang tersedia di SoleDistrict (misalnya Nike, Adidas, New Balance, Asics, Salomon).
 */
public class Merek {

    private String id;
    private String nama;
    private String negaraAsal;

    public Merek(String id, String nama, String negaraAsal) throws ValidasiException {
        setId(id);
        setNama(nama);
        setNegaraAsal(negaraAsal);
    }

    public Merek(String id, String nama) throws ValidasiException {
        this(id, nama, "");
    }

    public String getId() {
        return id;
    }

    public final void setId(String id) throws ValidasiException {
        if (id == null || id.isBlank()) {
            throw new ValidasiException("id", "ID merek wajib diisi.");
        }
        this.id = id.trim();
    }

    public String getNama() {
        return nama;
    }

    public final void setNama(String nama) throws ValidasiException {
        if (nama == null || nama.trim().length() < 2) {
            throw new ValidasiException("nama", "Nama merek minimal 2 karakter.");
        }
        this.nama = nama.trim();
    }

    public String getNegaraAsal() {
        return negaraAsal;
    }

    public final void setNegaraAsal(String negaraAsal) {
        this.negaraAsal = negaraAsal == null ? "" : negaraAsal.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Merek)) {
            return false;
        }
        Merek merek = (Merek) o;
        return Objects.equals(id, merek.id);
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
