package id.soledistrict.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Daftar produk favorit per akun pelanggan berbasis koleksi {@link Set} untuk mencegah duplikasi.
 */
public class Wishlist {

    private final String customerId;
    private final LinkedHashSet<String> daftarBarangId;

    public Wishlist(String customerId) {
        this.customerId = customerId;
        this.daftarBarangId = new LinkedHashSet<>();
    }

    public String getCustomerId() {
        return customerId;
    }

    public boolean tambah(String barangId) {
        if (barangId == null || barangId.isBlank()) {
            return false;
        }
        return daftarBarangId.add(barangId.trim().toUpperCase());
    }

    public boolean hapus(String barangId) {
        if (barangId == null || barangId.isBlank()) {
            return false;
        }
        return daftarBarangId.remove(barangId.trim().toUpperCase());
    }

    public boolean mengandung(String barangId) {
        if (barangId == null || barangId.isBlank()) {
            return false;
        }
        return daftarBarangId.contains(barangId.trim().toUpperCase());
    }

    public Set<String> getSemuaBarangId() {
        return Collections.unmodifiableSet(daftarBarangId);
    }

    public void gantiSemua(Set<String> ids) {
        daftarBarangId.clear();
        if (ids != null) {
            for (String id : ids) {
                tambah(id);
            }
        }
    }

    public int ukuran() {
        return daftarBarangId.size();
    }

    public boolean isKosong() {
        return daftarBarangId.isEmpty();
    }
}
