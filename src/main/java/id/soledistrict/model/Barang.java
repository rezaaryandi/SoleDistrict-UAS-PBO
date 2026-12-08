package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;
import id.soledistrict.interfaces.DapatDihitungDiskon;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * Entitas produk sepatu pada katalog SoleDistrict beserta koleksi varian ukuran dan warnanya.
 * Mengimplementasikan {@link DapatDihitungDiskon} agar perhitungan harga promo bersifat polimorfik.
 */
public class Barang implements DapatDihitungDiskon {

    private String id;
    private String nama;
    private Merek merek;
    private Kategori kategori;
    private long harga;
    private String material;
    private String deskripsi;
    private String pathFoto;
    private boolean aktif;
    private LocalDate tanggalDitambah;
    private final ArrayList<VarianBarang> daftarVarian;
    private Promo promoAktif;

    public Barang(String id, String nama, Merek merek, Kategori kategori, long harga,
                  String material, String deskripsi, String pathFoto, boolean aktif,
                  LocalDate tanggalDitambah) throws ValidasiException {
        setId(id);
        setNama(nama);
        setMerek(merek);
        setKategori(kategori);
        setHarga(harga);
        setMaterial(material);
        setDeskripsi(deskripsi);
        setPathFoto(pathFoto);
        this.aktif = aktif;
        this.tanggalDitambah = tanggalDitambah == null ? LocalDate.now() : tanggalDitambah;
        this.daftarVarian = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public final void setId(String id) throws ValidasiException {
        if (id == null || id.isBlank()) {
            throw new ValidasiException("id", "ID barang wajib diisi.");
        }
        this.id = id.trim().toUpperCase();
    }

    public String getNama() {
        return nama;
    }

    public final void setNama(String nama) throws ValidasiException {
        if (nama == null || nama.trim().length() < 2) {
            throw new ValidasiException("nama", "Nama barang minimal 2 karakter.");
        }
        this.nama = nama.trim();
    }

    public Merek getMerek() {
        return merek;
    }

    public final void setMerek(Merek merek) throws ValidasiException {
        if (merek == null) {
            throw new ValidasiException("merek", "Merek barang wajib dipilih.");
        }
        this.merek = merek;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public final void setKategori(Kategori kategori) throws ValidasiException {
        if (kategori == null) {
            throw new ValidasiException("kategori", "Kategori barang wajib dipilih.");
        }
        this.kategori = kategori;
    }

    public long getHarga() {
        return harga;
    }

    @Override
    public long getHargaAsli() {
        return harga;
    }

    public final void setHarga(long harga) throws ValidasiException {
        if (harga <= 0) {
            throw new ValidasiException("harga", "Harga barang harus lebih dari Rp0.");
        }
        this.harga = harga;
    }

    public String getMaterial() {
        return material;
    }

    public final void setMaterial(String material) {
        this.material = material == null ? "" : material.trim();
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public final void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi == null ? "" : deskripsi.trim();
    }

    public String getPathFoto() {
        return pathFoto;
    }

    public final void setPathFoto(String pathFoto) {
        this.pathFoto = pathFoto == null ? "" : pathFoto.trim();
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public LocalDate getTanggalDitambah() {
        return tanggalDitambah;
    }

    public void setTanggalDitambah(LocalDate tanggalDitambah) {
        if (tanggalDitambah != null) {
            this.tanggalDitambah = tanggalDitambah;
        }
    }

    public List<VarianBarang> getDaftarVarian() {
        return Collections.unmodifiableList(daftarVarian);
    }

    public void setDaftarVarian(List<VarianBarang> varianList) {
        this.daftarVarian.clear();
        if (varianList != null) {
            this.daftarVarian.addAll(varianList);
        }
    }

    public void tambahVarian(VarianBarang varian) throws ValidasiException {
        if (varian == null) {
            throw new ValidasiException("varian", "Varian tidak boleh kosong.");
        }
        boolean duplikat = daftarVarian.stream().anyMatch(v ->
                !v.getId().equals(varian.getId())
                        && v.getWarna().equalsIgnoreCase(varian.getWarna())
                        && v.getUkuran() == varian.getUkuran());
        if (duplikat) {
            throw new ValidasiException("varian",
                    "Kombinasi warna " + varian.getWarna() + " dan ukuran EU " + varian.getUkuran() + " sudah ada.");
        }
        daftarVarian.removeIf(v -> v.getId().equals(varian.getId()));
        daftarVarian.add(varian);
    }

    public Optional<VarianBarang> cariVarian(String warna, int ukuran) {
        return daftarVarian.stream()
                .filter(v -> v.getWarna().equalsIgnoreCase(warna) && v.getUkuran() == ukuran)
                .findFirst();
    }

    public Optional<VarianBarang> cariVarianBerdasarkanId(String varianId) {
        return daftarVarian.stream()
                .filter(v -> v.getId().equals(varianId))
                .findFirst();
    }

    public Set<String> getDaftarWarna() {
        Set<String> warnaSet = new LinkedHashSet<>();
        for (VarianBarang v : daftarVarian) {
            warnaSet.add(v.getWarna());
        }
        return warnaSet;
    }

    public Set<Integer> getDaftarUkuran() {
        Set<Integer> ukuranSet = new TreeSet<>();
        for (VarianBarang v : daftarVarian) {
            ukuranSet.add(v.getUkuran());
        }
        return ukuranSet;
    }

    public int getTotalStokTersedia() {
        return daftarVarian.stream().filter(VarianBarang::isAktif).mapToInt(VarianBarang::getStokTersedia).sum();
    }

    public int getTotalStokFisik() {
        return daftarVarian.stream().mapToInt(VarianBarang::getStokFisik).sum();
    }

    public boolean adaStokMenipis(int ambang) {
        return daftarVarian.stream().anyMatch(v -> v.isStokMenipis(ambang));
    }

    public Promo getPromoAktif() {
        return promoAktif;
    }

    public void setPromoAktif(Promo promoAktif) {
        this.promoAktif = promoAktif;
    }

    public boolean memilikiPromoBerlaku(LocalDate tanggal) {
        return promoAktif != null && promoAktif.isAktifPada(tanggal);
    }

    public long hitungNominalDiskonPada(LocalDate tanggal) {
        if (promoAktif == null) {
            return 0L;
        }
        return promoAktif.hitungPotongan(harga, tanggal);
    }

    public long hitungHargaAkhirPada(LocalDate tanggal) {
        return Math.max(0L, harga - hitungNominalDiskonPada(tanggal));
    }

    @Override
    public long hitungNominalDiskon() {
        return hitungNominalDiskonPada(LocalDate.now());
    }

    @Override
    public long hitungHargaAkhir() {
        return hitungHargaAkhirPada(LocalDate.now());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Barang)) {
            return false;
        }
        Barang barang = (Barang) o;
        return Objects.equals(id, barang.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return id + " - " + nama;
    }
}
