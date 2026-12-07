package id.soledistrict.database;

import id.soledistrict.exception.PenyimpananException;
import id.soledistrict.exception.ValidasiException;
import id.soledistrict.interfaces.SinkronisasiKatalogTxt;
import id.soledistrict.model.Barang;
import id.soledistrict.model.Kategori;
import id.soledistrict.model.Merek;
import id.soledistrict.model.VarianBarang;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pengelola impor, ekspor, dan pembuatan SQL seed idempoten antara berkas TXT UTF-8 dan Supabase.
 * Format pemisah kolom menggunakan karakter pipa ({@code |}) dengan baris komentar diawali {@code #}.
 */
public class KatalogTxtManager implements SinkronisasiKatalogTxt {

    @Override
    public List<Barang> imporDariTxt(Path pathBarang, Path pathVarian)
            throws ValidasiException, PenyimpananException {
        if (pathBarang == null || !Files.exists(pathBarang)) {
            throw new PenyimpananException("Berkas katalog barang.txt tidak ditemukan di: " + pathBarang);
        }
        try {
            Map<String, Barang> petaBarang = new LinkedHashMap<>();
            Map<String, Merek> petaMerek = new LinkedHashMap<>();
            Map<String, Kategori> petaKategori = new LinkedHashMap<>();

            List<String> barisBarang = Files.readAllLines(pathBarang, StandardCharsets.UTF_8);
            int nomorBaris = 0;
            for (String mentah : barisBarang) {
                nomorBaris++;
                String baris = mentah.trim();
                if (baris.isEmpty() || baris.startsWith("#")) {
                    continue;
                }
                String[] kolom = baris.split("\\|", -1);
                if (kolom.length < 12) {
                    throw new ValidasiException("barang.txt",
                            "Format baris " + nomorBaris + " tidak lengkap (butuh 12 kolom dipisah '|').");
                }
                String id = kolom[0].trim();
                String nama = kolom[1].trim();
                String merekId = kolom[2].trim();
                String merekNama = kolom[3].trim();
                String kategoriId = kolom[4].trim();
                String kategoriNama = kolom[5].trim();
                long harga;
                try {
                    harga = Long.parseLong(kolom[6].trim());
                } catch (NumberFormatException ex) {
                    throw new ValidasiException("harga", "Harga tidak valid pada baris " + nomorBaris + ": " + kolom[6]);
                }
                String material = kolom[7].trim();
                String deskripsi = kolom[8].trim();
                String pathFoto = kolom[9].trim();
                boolean aktif = Boolean.parseBoolean(kolom[10].trim());
                LocalDate tanggal = LocalDate.parse(kolom[11].trim());

                Merek merek = petaMerek.computeIfAbsent(merekId, k -> buatMerekAman(merekId, merekNama));
                Kategori kategori = petaKategori.computeIfAbsent(kategoriId, k -> buatKategoriAman(kategoriId, kategoriNama));

                Barang barang = new Barang(id, nama, merek, kategori, harga, material, deskripsi, pathFoto, aktif, tanggal);
                petaBarang.put(barang.getId(), barang);
            }

            if (pathVarian != null && Files.exists(pathVarian)) {
                List<String> barisVarian = Files.readAllLines(pathVarian, StandardCharsets.UTF_8);
                int barisVarKe = 0;
                for (String mentah : barisVarian) {
                    barisVarKe++;
                    String baris = mentah.trim();
                    if (baris.isEmpty() || baris.startsWith("#")) {
                        continue;
                    }
                    String[] kolom = baris.split("\\|", -1);
                    if (kolom.length < 8) {
                        throw new ValidasiException("varian.txt",
                                "Format varian baris " + barisVarKe + " tidak lengkap (butuh 8 kolom).");
                    }
                    String varId = kolom[0].trim();
                    String barangId = kolom[1].trim().toUpperCase();
                    String sku = kolom[2].trim();
                    int ukuran = Integer.parseInt(kolom[3].trim());
                    String warna = kolom[4].trim();
                    int stokFisik = Integer.parseInt(kolom[5].trim());
                    int stokReservasi = Integer.parseInt(kolom[6].trim());
                    boolean aktif = Boolean.parseBoolean(kolom[7].trim());

                    Barang induk = petaBarang.get(barangId);
                    if (induk != null) {
                        induk.tambahVarian(new VarianBarang(
                                varId, barangId, sku, ukuran, warna, stokFisik, stokReservasi, aktif));
                    }
                }
            }

            return new ArrayList<>(petaBarang.values());
        } catch (IOException ex) {
            throw new PenyimpananException("Gagal membaca berkas TXT katalog: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eksporKeTxt(List<Barang> daftarBarang, Path pathBarang, Path pathVarian)
            throws PenyimpananException {
        try {
            if (pathBarang.getParent() != null) {
                Files.createDirectories(pathBarang.getParent());
            }
            StringBuilder sbBarang = new StringBuilder();
            sbBarang.append("# SOLEDISTRICT. Ekspor Katalog Produk (UTF-8, Delimiter: |)\n");
            sbBarang.append("# Format: id|nama|merek_id|merek_nama|kategori_id|kategori_nama|harga_rp|material|deskripsi|path_foto|aktif|tanggal_ditambah\n");

            StringBuilder sbVarian = new StringBuilder();
            sbVarian.append("# SOLEDISTRICT. Ekspor Varian Produk (UTF-8, Delimiter: |)\n");
            sbVarian.append("# Format: id|barang_id|sku|ukuran|warna|stok_fisik|stok_reservasi|aktif\n");

            for (Barang b : daftarBarang) {
                sbBarang.append(String.join("|",
                        b.getId(),
                        bersihPipa(b.getNama()),
                        b.getMerek().getId(),
                        bersihPipa(b.getMerek().getNama()),
                        b.getKategori().getId(),
                        bersihPipa(b.getKategori().getNama()),
                        String.valueOf(b.getHarga()),
                        bersihPipa(b.getMaterial()),
                        bersihPipa(b.getDeskripsi()),
                        bersihPipa(b.getPathFoto()),
                        String.valueOf(b.isAktif()),
                        b.getTanggalDitambah().toString()
                )).append("\n");

                for (VarianBarang v : b.getDaftarVarian()) {
                    sbVarian.append(String.join("|",
                            v.getId(),
                            v.getBarangId(),
                            v.getSku(),
                            String.valueOf(v.getUkuran()),
                            bersihPipa(v.getWarna()),
                            String.valueOf(v.getStokFisik()),
                            String.valueOf(v.getStokReservasi()),
                            String.valueOf(v.isAktif())
                    )).append("\n");
                }
            }

            Files.writeString(pathBarang, sbBarang.toString(), StandardCharsets.UTF_8);
            if (pathVarian != null) {
                if (pathVarian.getParent() != null) {
                    Files.createDirectories(pathVarian.getParent());
                }
                Files.writeString(pathVarian, sbVarian.toString(), StandardCharsets.UTF_8);
            }
        } catch (IOException ex) {
            throw new PenyimpananException("Gagal mengekspor katalog ke TXT: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void hasilkanSeedSql(List<Barang> daftarBarang, Path outputSql) throws PenyimpananException {
        try {
            if (outputSql.getParent() != null) {
                Files.createDirectories(outputSql.getParent());
            }
            Map<String, Kategori> kategoriMap = new LinkedHashMap<>();
            Map<String, Merek> merekMap = new LinkedHashMap<>();
            for (Barang b : daftarBarang) {
                kategoriMap.putIfAbsent(b.getKategori().getId(), b.getKategori());
                merekMap.putIfAbsent(b.getMerek().getId(), b.getMerek());
            }

            StringBuilder sql = new StringBuilder();
            sql.append("-- Generated idempotent seed SQL dari berkas TXT SoleDistrict\n\n");

            for (Kategori k : kategoriMap.values()) {
                sql.append(String.format(
                        "INSERT INTO public.kategori (id, nama, deskripsi) VALUES ('%s', '%s', '%s') ON CONFLICT (id) DO NOTHING;\n",
                        esc(k.getId()), esc(k.getNama()), esc(k.getDeskripsi())));
            }
            sql.append("\n");

            for (Merek m : merekMap.values()) {
                sql.append(String.format(
                        "INSERT INTO public.merek (id, nama, negara_asal) VALUES ('%s', '%s', '%s') ON CONFLICT (id) DO NOTHING;\n",
                        esc(m.getId()), esc(m.getNama()), esc(m.getNegaraAsal())));
            }
            sql.append("\n");

            for (Barang b : daftarBarang) {
                sql.append(String.format(
                        "INSERT INTO public.barang (id, nama, merek_id, kategori_id, harga, material, deskripsi, path_foto, aktif, tanggal_ditambah) "
                                + "VALUES ('%s', '%s', '%s', '%s', %d, '%s', '%s', '%s', %s, '%s') ON CONFLICT (id) DO NOTHING;\n",
                        esc(b.getId()), esc(b.getNama()), esc(b.getMerek().getId()), esc(b.getKategori().getId()),
                        b.getHarga(), esc(b.getMaterial()), esc(b.getDeskripsi()), esc(b.getPathFoto()),
                        b.isAktif() ? "TRUE" : "FALSE", b.getTanggalDitambah()));

                for (VarianBarang v : b.getDaftarVarian()) {
                    sql.append(String.format(
                            "INSERT INTO public.varian_barang (id, barang_id, sku, ukuran, warna, stok_fisik, stok_reservasi, aktif) "
                                    + "VALUES ('%s', '%s', '%s', %d, '%s', %d, %d, %s) ON CONFLICT (id) DO NOTHING;\n",
                            esc(v.getId()), esc(v.getBarangId()), esc(v.getSku()), v.getUkuran(),
                            esc(v.getWarna()), v.getStokFisik(), v.getStokReservasi(),
                            v.isAktif() ? "TRUE" : "FALSE"));
                }
            }

            Files.writeString(outputSql, sql.toString(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new PenyimpananException("Gagal menulis SQL seed: " + ex.getMessage(), ex);
        }
    }

    private static Merek buatMerekAman(String id, String nama) {
        try {
            return new Merek(id, nama);
        } catch (ValidasiException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Kategori buatKategoriAman(String id, String nama) {
        try {
            return new Kategori(id, nama);
        } catch (ValidasiException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String bersihPipa(String teks) {
        return teks == null ? "" : teks.replace("|", "/").replace("\r", " ").replace("\n", " ").trim();
    }

    private static String esc(String teks) {
        return teks == null ? "" : teks.replace("'", "''");
    }
}
