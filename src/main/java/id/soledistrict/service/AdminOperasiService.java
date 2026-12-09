package id.soledistrict.service;

import id.soledistrict.database.KatalogTxtManager;
import id.soledistrict.exception.OtorisasiException;
import id.soledistrict.exception.SoleDistrictException;
import id.soledistrict.model.Barang;
import id.soledistrict.model.DetailTransaksi;
import id.soledistrict.model.Invoice;
import id.soledistrict.model.LaporanPenjualan;
import id.soledistrict.model.Notifikasi;
import id.soledistrict.model.SesiPengguna;
import id.soledistrict.model.StatusTransaksi;
import id.soledistrict.model.Transaksi;
import id.soledistrict.model.VarianBarang;
import id.soledistrict.repository.PenyimpananData;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Layanan operasional khusus admin: verifikasi transaksi (terima/tolak), notifikasi stok,
 * agregasi statistik & laporan penjualan aktual, serta ekspor katalog ke berkas TXT/SQL.
 */
public class AdminOperasiService {

    private final PenyimpananData penyimpanan;
    private final AuthService authService;
    private final KatalogTxtManager txtManager;

    public AdminOperasiService(PenyimpananData penyimpanan, AuthService authService) {
        this.penyimpanan = penyimpanan;
        this.authService = authService;
        this.txtManager = new KatalogTxtManager();
    }

    private SesiPengguna wajibAdmin() throws SoleDistrictException {
        SesiPengguna sesi = authService.getSesiAktif();
        if (!sesi.isAdmin()) {
            throw new OtorisasiException("Akses ditolak. Layanan ini khusus Administrator.");
        }
        return sesi;
    }

    public List<Transaksi> muatSemuaTransaksi() throws SoleDistrictException {
        return penyimpanan.muatSemuaTransaksi(wajibAdmin());
    }

    public List<Transaksi> filterTransaksi(List<Transaksi> semua, StatusTransaksi status,
                                           String kataKunci, LocalDate dari, LocalDate sampai) {
        String q = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        return semua.stream()
                .filter(t -> status == null || t.getStatus() == status)
                .filter(t -> q.isEmpty()
                        || t.getNomorPesanan().toLowerCase().contains(q)
                        || t.getNamaPenerimaSnapshot().toLowerCase().contains(q)
                        || t.getDaftarDetail().stream().anyMatch(d -> d.getNamaBarangSnapshot().toLowerCase().contains(q)))
                .filter(t -> dari == null || !t.getTanggalPesan().toLocalDate().isBefore(dari))
                .filter(t -> sampai == null || !t.getTanggalPesan().toLocalDate().isAfter(sampai))
                .collect(Collectors.toList());
    }

    public Invoice terimaTransaksi(String transaksiId) throws SoleDistrictException {
        return penyimpanan.terimaTransaksiAtomik(wajibAdmin(), transaksiId);
    }

    public Transaksi tolakTransaksi(String transaksiId, String alasan) throws SoleDistrictException {
        return penyimpanan.tolakTransaksiAtomik(wajibAdmin(), transaksiId, alasan);
    }

    /**
     * Menghasilkan daftar notifikasi aktual yang terurut berdasarkan prioritas:
     * pesanan menunggu, stok habis, lalu stok menipis (<= ambang) dari sisa paling sedikit.
     */
    public List<Notifikasi> buatNotifikasi(List<Barang> semuaBarang, List<Transaksi> semuaTransaksi, int ambang) {
        List<Notifikasi> hasil = new ArrayList<>();

        for (Transaksi t : semuaTransaksi) {
            if (t.getStatus() == StatusTransaksi.MENUNGGU) {
                hasil.add(new Notifikasi(
                        Notifikasi.Tipe.TRANSAKSI_MENUNGGU,
                        "Pesanan " + t.getNomorPesanan(),
                        "Pelanggan: " + t.getNamaPenerimaSnapshot()
                                + "  •  Jumlah: " + t.getTotalUnit() + " pasang  •  Menunggu konfirmasi",
                        t.getId(),
                        t.getTanggalPesan()));
            }
        }

        List<Notifikasi> stokHabis = new ArrayList<>();
        List<Map.Entry<Integer, Notifikasi>> stokMenipis = new ArrayList<>();

        for (Barang b : semuaBarang) {
            if (!b.isAktif()) {
                continue;
            }
            for (VarianBarang v : b.getDaftarVarian()) {
                if (!v.isAktif()) {
                    continue;
                }
                int tersedia = v.getStokTersedia();
                String ringkasanVarian = "SKU " + v.getSku()
                        + "  •  " + v.getWarna() + ", EU " + v.getUkuran()
                        + "  •  Sisa stok: " + tersedia + " pasang";
                if (tersedia <= 0) {
                    stokHabis.add(new Notifikasi(
                            Notifikasi.Tipe.STOK_HABIS,
                            b.getNama(),
                            ringkasanVarian,
                            v.getId(),
                            LocalDateTime.now()));
                } else if (tersedia <= ambang) {
                    stokMenipis.add(Map.entry(tersedia, new Notifikasi(
                            Notifikasi.Tipe.STOK_MENIPIS,
                            b.getNama(),
                            ringkasanVarian,
                            v.getId(),
                            LocalDateTime.now())));
                }
            }
        }

        stokHabis.sort(Comparator.comparing(Notifikasi::getPesan));
        stokMenipis.sort(Comparator.<Map.Entry<Integer, Notifikasi>>comparingInt(Map.Entry::getKey)
                .thenComparing(e -> e.getValue().getPesan()));

        hasil.addAll(stokHabis);
        for (Map.Entry<Integer, Notifikasi> entry : stokMenipis) {
            hasil.add(entry.getValue());
        }
        return hasil;
    }

    /**
     * Menghitung peta jumlah unit terjual per ID produk dari transaksi berstatus DITERIMA.
     */
    public Map<String, Integer> hitungUnitTerjualPerProduk(List<Transaksi> semuaTransaksi) {
        Map<String, Integer> peta = new HashMap<>();
        for (Transaksi t : semuaTransaksi) {
            if (t.getStatus() != StatusTransaksi.DITERIMA) {
                continue;
            }
            for (DetailTransaksi d : t.getDaftarDetail()) {
                peta.merge(d.getBarangId(), d.getJumlah(), Integer::sum);
            }
        }
        return peta;
    }

    /**
     * Membangun laporan penjualan murni dari transaksi berstatus {@code DITERIMA}
     * berdasarkan tanggal penerimaan dalam rentang [{@code mulai}, {@code berakhir}].
     */
    public LaporanPenjualan buatLaporan(List<Transaksi> semuaTransaksi, LocalDate mulai, LocalDate berakhir) {
        LocalDate akhir = berakhir == null ? LocalDate.now() : berakhir;
        LocalDate awal = mulai == null ? akhir.minusDays(6) : mulai;
        if (akhir.isBefore(awal)) {
            LocalDate tmp = awal;
            awal = akhir;
            akhir = tmp;
        }

        Map<LocalDate, Long> perHari = new LinkedHashMap<>();
        for (LocalDate cursor = awal; !cursor.isAfter(akhir); cursor = cursor.plusDays(1)) {
            perHari.put(cursor, 0L);
        }

        long totalNilai = 0L;
        int jumlahTrx = 0;
        int totalUnit = 0;

        Map<String, Integer> unitByBarang = new HashMap<>();
        Map<String, Long> nilaiByBarang = new HashMap<>();
        Map<String, String> namaByBarang = new HashMap<>();
        Map<String, String> katByBarang = new HashMap<>();
        Map<String, Long> perKategori = new LinkedHashMap<>();

        for (Transaksi t : semuaTransaksi) {
            if (t.getStatus() != StatusTransaksi.DITERIMA) {
                continue;
            }
            LocalDate tglRef = (t.getTanggalDiputuskan() != null ? t.getTanggalDiputuskan() : t.getTanggalPesan())
                    .toLocalDate();
            if (tglRef.isBefore(awal) || tglRef.isAfter(akhir)) {
                continue;
            }
            jumlahTrx++;
            totalNilai += t.getTotal();
            perHari.merge(tglRef, t.getTotal(), Long::sum);

            for (DetailTransaksi d : t.getDaftarDetail()) {
                totalUnit += d.getJumlah();
                unitByBarang.merge(d.getBarangId(), d.getJumlah(), Integer::sum);
                nilaiByBarang.merge(d.getBarangId(), d.getSubtotal(), Long::sum);
                namaByBarang.put(d.getBarangId(), d.getNamaBarangSnapshot());
                katByBarang.put(d.getBarangId(), d.getKategoriSnapshot());
                perKategori.merge(d.getKategoriSnapshot(), d.getSubtotal(), Long::sum);
            }
        }

        List<LaporanPenjualan.ItemRankingProduk> ranking = new ArrayList<>();
        for (Map.Entry<String, Integer> e : unitByBarang.entrySet()) {
            String bid = e.getKey();
            ranking.add(new LaporanPenjualan.ItemRankingProduk(
                    bid,
                    namaByBarang.getOrDefault(bid, bid),
                    katByBarang.getOrDefault(bid, "-"),
                    e.getValue(),
                    nilaiByBarang.getOrDefault(bid, 0L)));
        }
        ranking.sort(Comparator.comparingInt(LaporanPenjualan.ItemRankingProduk::getUnitTerjual).reversed()
                .thenComparing(Comparator.comparingLong(LaporanPenjualan.ItemRankingProduk::getNilaiTransaksi).reversed()));

        return new LaporanPenjualan(awal, akhir, totalNilai, jumlahTrx, totalUnit, perHari, ranking, perKategori);
    }

    public void eksporKatalogKeTxt(List<Barang> daftarBarang, Path pathBarang, Path pathVarian)
            throws SoleDistrictException {
        wajibAdmin();
        txtManager.eksporKeTxt(daftarBarang, pathBarang, pathVarian);
    }

    public void hasilkanSeedSql(List<Barang> daftarBarang, Path outputSql) throws SoleDistrictException {
        wajibAdmin();
        txtManager.hasilkanSeedSql(daftarBarang, outputSql);
    }
}
