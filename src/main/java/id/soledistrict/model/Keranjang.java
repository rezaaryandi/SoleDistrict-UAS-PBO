package id.soledistrict.model;

import id.soledistrict.exception.StokTidakCukupException;
import id.soledistrict.exception.ValidasiException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Keranjang belanja milik satu pelanggan.
 * Penambahan item ke keranjang memvalidasi stok tersedia namun belum mereservasi stok.
 */
public class Keranjang {

    private final String id;
    private final String customerId;
    private final ArrayList<ItemKeranjang> daftarItem;

    public Keranjang(String id, String customerId) {
        this.id = id;
        this.customerId = customerId;
        this.daftarItem = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public List<ItemKeranjang> getDaftarItem() {
        return Collections.unmodifiableList(daftarItem);
    }

    /**
     * Mengembalikan daftar objek {@link Barang} dalam keranjang sebagai kompatibilitas diagram kelas minimum.
     *
     * @return daftar barang di keranjang
     */
    public ArrayList<Barang> getBarang() {
        ArrayList<Barang> hasil = new ArrayList<>();
        for (ItemKeranjang item : daftarItem) {
            hasil.add(item.getBarang());
        }
        return hasil;
    }

    /**
     * Menambahkan varian produk ke keranjang atau menggabungkan jumlah jika varian yang sama sudah ada.
     *
     * @param barang produk yang ditambahkan
     * @param varian varian ukuran dan warna yang dipilih
     * @param jumlah jumlah tambahan (harus positif)
     * @throws ValidasiException jika jumlah tidak valid atau produk nonaktif
     * @throws StokTidakCukupException jika total gabungan melebihi stok tersedia
     */
    public void tambahItem(Barang barang, VarianBarang varian, int jumlah)
            throws ValidasiException, StokTidakCukupException {
        if (barang == null || varian == null) {
            throw new ValidasiException("item", "Pilih produk dan varian terlebih dahulu.");
        }
        if (!barang.isAktif() || !varian.isAktif()) {
            throw new ValidasiException("item", "Produk atau varian ini sudah tidak tersedia.");
        }
        if (jumlah <= 0) {
            throw new ValidasiException("jumlah", "Jumlah pembelian minimal 1 pasang.");
        }

        Optional<ItemKeranjang> eksisting = cariItemBerdasarkanVarian(varian.getId());
        int totalBaru = jumlah + eksisting.map(ItemKeranjang::getJumlah).orElse(0);
        if (totalBaru > varian.getStokTersedia()) {
            throw new StokTidakCukupException(varian.getSku(), totalBaru, varian.getStokTersedia());
        }

        if (eksisting.isPresent()) {
            eksisting.get().setJumlah(totalBaru);
            eksisting.get().setDipilih(true);
        } else {
            daftarItem.add(new ItemKeranjang("ITEM-" + varian.getId(), barang, varian, jumlah, true));
        }
    }

    public void muatItemLangsung(ItemKeranjang item) {
        if (item == null) {
            return;
        }
        daftarItem.removeIf(i -> i.getVarian().getId().equals(item.getVarian().getId()));
        daftarItem.add(item);
    }

    public void ubahJumlah(String varianId, int jumlahBaru)
            throws ValidasiException, StokTidakCukupException {
        ItemKeranjang item = cariItemBerdasarkanVarian(varianId)
                .orElseThrow(() -> new ValidasiException("item", "Item tidak ditemukan di keranjang."));
        if (jumlahBaru <= 0) {
            throw new ValidasiException("jumlah", "Jumlah item minimal 1 pasang.");
        }
        if (jumlahBaru > item.getVarian().getStokTersedia()) {
            throw new StokTidakCukupException(
                    item.getVarian().getSku(), jumlahBaru, item.getVarian().getStokTersedia());
        }
        item.setJumlah(jumlahBaru);
    }

    public void setDipilih(String varianId, boolean dipilih) {
        cariItemBerdasarkanVarian(varianId).ifPresent(item -> item.setDipilih(dipilih));
    }

    public void hapusItem(String varianId) {
        daftarItem.removeIf(item -> item.getVarian().getId().equals(varianId));
    }

    public void hapusItemYangDipilih(List<String> daftarVarianId) {
        if (daftarVarianId == null) {
            return;
        }
        daftarItem.removeIf(item -> daftarVarianId.contains(item.getVarian().getId()));
    }

    public void kosongkan() {
        daftarItem.clear();
    }

    public Optional<ItemKeranjang> cariItemBerdasarkanVarian(String varianId) {
        return daftarItem.stream()
                .filter(i -> i.getVarian().getId().equals(varianId))
                .findFirst();
    }

    public List<ItemKeranjang> getItemDipilih() {
        return daftarItem.stream()
                .filter(ItemKeranjang::isDipilih)
                .collect(Collectors.toList());
    }

    public long hitungSubtotalDipilih() {
        return getItemDipilih().stream().mapToLong(ItemKeranjang::hitungSubtotalAkhir).sum();
    }

    public long hitungSubtotalAsliDipilih() {
        return getItemDipilih().stream().mapToLong(ItemKeranjang::hitungSubtotalAsli).sum();
    }

    public long hitungDiskonProdukDipilih() {
        return getItemDipilih().stream().mapToLong(ItemKeranjang::hitungTotalDiskonProduk).sum();
    }

    public int getTotalJumlahItem() {
        return daftarItem.stream().mapToInt(ItemKeranjang::getJumlah).sum();
    }

    public boolean isKosong() {
        return daftarItem.isEmpty();
    }
}
