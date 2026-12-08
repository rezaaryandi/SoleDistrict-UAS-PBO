package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;
import java.util.Objects;

/**
 * Satu baris item di dalam keranjang belanja yang mengikat produk, varian ukuran/warna, dan jumlah.
 */
public class ItemKeranjang {

    private String id;
    private final Barang barang;
    private final VarianBarang varian;
    private int jumlah;
    private boolean dipilih;

    public ItemKeranjang(String id, Barang barang, VarianBarang varian, int jumlah, boolean dipilih)
            throws ValidasiException {
        if (barang == null || varian == null) {
            throw new ValidasiException("item", "Produk dan varian pada item keranjang wajib diisi.");
        }
        this.id = (id == null || id.isBlank()) ? "ITEM-" + varian.getId() : id.trim();
        this.barang = barang;
        this.varian = varian;
        setJumlah(jumlah);
        this.dipilih = dipilih;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id != null && !id.isBlank()) {
            this.id = id.trim();
        }
    }

    public Barang getBarang() {
        return barang;
    }

    public VarianBarang getVarian() {
        return varian;
    }

    public int getJumlah() {
        return jumlah;
    }

    public final void setJumlah(int jumlah) throws ValidasiException {
        if (jumlah <= 0) {
            throw new ValidasiException("jumlah", "Jumlah item minimal 1 pasang.");
        }
        this.jumlah = jumlah;
    }

    public boolean isDipilih() {
        return dipilih;
    }

    public void setDipilih(boolean dipilih) {
        this.dipilih = dipilih;
    }

    public long hitungSubtotalAsli() {
        return barang.getHargaAsli() * jumlah;
    }

    public long hitungSubtotalAkhir() {
        return barang.hitungHargaAkhir() * jumlah;
    }

    public long hitungTotalDiskonProduk() {
        return barang.hitungNominalDiskon() * jumlah;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ItemKeranjang)) {
            return false;
        }
        ItemKeranjang that = (ItemKeranjang) o;
        return Objects.equals(varian.getId(), that.varian.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(varian.getId());
    }
}
