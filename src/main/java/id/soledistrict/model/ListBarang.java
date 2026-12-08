package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Pengelola koleksi katalog produk sepatu sesuai kelas {@code ListBarang} pada diagram kelas resmi.
 * Menyediakan operasi pencarian, penyaringan multi-kriteria, dan penyortiran katalog.
 */
public class ListBarang {

    private final ArrayList<Barang> barang;

    public ListBarang() {
        this.barang = new ArrayList<>();
    }

    public ListBarang(List<Barang> daftarAwal) {
        this.barang = new ArrayList<>();
        if (daftarAwal != null) {
            this.barang.addAll(daftarAwal);
        }
    }

    /**
     * Mengembalikan salinan daftar seluruh barang dalam katalog.
     *
     * @return {@link ArrayList} berisi seluruh barang
     */
    public ArrayList<Barang> getBarang() {
        return new ArrayList<>(barang);
    }

    public void gantiSemua(List<Barang> daftarBaru) {
        barang.clear();
        if (daftarBaru != null) {
            barang.addAll(daftarBaru);
        }
    }

    public void tambah(Barang item) throws ValidasiException {
        if (item == null) {
            throw new ValidasiException("barang", "Data barang tidak boleh kosong.");
        }
        boolean duplikat = barang.stream().anyMatch(b -> b.getId().equalsIgnoreCase(item.getId()));
        if (duplikat) {
            throw new ValidasiException("id", "Barang dengan ID " + item.getId() + " sudah terdaftar.");
        }
        barang.add(item);
    }

    public void perbarui(Barang item) throws ValidasiException {
        if (item == null) {
            throw new ValidasiException("barang", "Data barang tidak boleh kosong.");
        }
        for (int i = 0; i < barang.size(); i++) {
            if (barang.get(i).getId().equalsIgnoreCase(item.getId())) {
                barang.set(i, item);
                return;
            }
        }
        barang.add(item);
    }

    public boolean hapus(String id) {
        if (id == null) {
            return false;
        }
        return barang.removeIf(b -> b.getId().equalsIgnoreCase(id.trim()));
    }

    public Optional<Barang> cariBerdasarkanId(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return barang.stream()
                .filter(b -> b.getId().equalsIgnoreCase(id.trim()))
                .findFirst();
    }

    public List<Barang> getAktif() {
        return barang.stream()
                .filter(Barang::isAktif)
                .collect(Collectors.toList());
    }

    /**
     * Mencari, memfilter, dan mengurutkan barang aktif berdasarkan kriteria katalog pelanggan.
     *
     * @param kataKunci pencarian pada nama, merek, kategori, atau material (opsional)
     * @param kategoriId filter ID kategori (opsional)
     * @param merekId filter ID merek (opsional)
     * @param ukuran filter ukuran EU (opsional)
     * @param warna filter warna varian (opsional)
     * @param hargaMin batas harga akhir minimum (opsional)
     * @param hargaMax batas harga akhir maksimum (opsional)
     * @param hanyaPromo jika {@code true}, hanya tampilkan produk berdiskon aktif
     * @param urutan strategi pengurutan katalog
     * @param petaTerjual peta jumlah unit terjual per ID barang untuk urutan TERLARIS
     * @return daftar barang yang memenuhi seluruh filter
     */
    public List<Barang> cariDanFilter(
            String kataKunci,
            String kategoriId,
            String merekId,
            Integer ukuran,
            String warna,
            Long hargaMin,
            Long hargaMax,
            boolean hanyaPromo,
            UrutanKatalog urutan,
            Map<String, Integer> petaTerjual) {

        String q = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        Map<String, Integer> terjual = petaTerjual == null ? Collections.emptyMap() : petaTerjual;

        List<Barang> hasil = barang.stream()
                .filter(Barang::isAktif)
                .filter(b -> q.isEmpty()
                        || b.getNama().toLowerCase().contains(q)
                        || b.getMerek().getNama().toLowerCase().contains(q)
                        || b.getKategori().getNama().toLowerCase().contains(q)
                        || b.getMaterial().toLowerCase().contains(q))
                .filter(b -> kategoriId == null || kategoriId.isBlank()
                        || b.getKategori().getId().equalsIgnoreCase(kategoriId))
                .filter(b -> merekId == null || merekId.isBlank()
                        || b.getMerek().getId().equalsIgnoreCase(merekId))
                .filter(b -> ukuran == null
                        || b.getDaftarVarian().stream().anyMatch(v -> v.isAktif() && v.getUkuran() == ukuran))
                .filter(b -> warna == null || warna.isBlank()
                        || b.getDaftarVarian().stream().anyMatch(v -> v.isAktif() && v.getWarna().equalsIgnoreCase(warna)))
                .filter(b -> hargaMin == null || b.hitungHargaAkhir() >= hargaMin)
                .filter(b -> hargaMax == null || b.hitungHargaAkhir() <= hargaMax)
                .filter(b -> !hanyaPromo || b.hitungNominalDiskon() > 0)
                .collect(Collectors.toList());

        UrutanKatalog mode = urutan == null ? UrutanKatalog.TERBARU : urutan;
        switch (mode) {
            case TERMURAH:
                hasil.sort(Comparator.comparingLong(Barang::hitungHargaAkhir).thenComparing(Barang::getNama));
                break;
            case TERMAHAL:
                hasil.sort(Comparator.comparingLong(Barang::hitungHargaAkhir).reversed().thenComparing(Barang::getNama));
                break;
            case TERLARIS:
                hasil.sort(Comparator.<Barang>comparingInt(b -> terjual.getOrDefault(b.getId(), 0))
                        .reversed()
                        .thenComparing(Barang::getNama));
                break;
            case TERBARU:
            default:
                hasil.sort(Comparator.comparing(Barang::getTanggalDitambah).reversed().thenComparing(Barang::getId));
                break;
        }
        return hasil;
    }

    public int ukuran() {
        return barang.size();
    }
}
