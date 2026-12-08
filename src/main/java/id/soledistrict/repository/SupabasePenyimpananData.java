package id.soledistrict.repository;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import id.soledistrict.database.SupabaseAuthClient;
import id.soledistrict.database.SupabaseConfig;
import id.soledistrict.database.SupabaseHttpClient;
import id.soledistrict.exception.AutentikasiException;
import id.soledistrict.exception.EntitasTidakDitemukanException;
import id.soledistrict.exception.OtorisasiException;
import id.soledistrict.exception.PenyimpananException;
import id.soledistrict.exception.SoleDistrictException;
import id.soledistrict.exception.ValidasiException;
import id.soledistrict.model.Admin;
import id.soledistrict.model.Akun;
import id.soledistrict.model.Barang;
import id.soledistrict.model.Customer;
import id.soledistrict.model.DetailTransaksi;
import id.soledistrict.model.Invoice;
import id.soledistrict.model.ItemKeranjang;
import id.soledistrict.model.Kategori;
import id.soledistrict.model.Keranjang;
import id.soledistrict.model.Merek;
import id.soledistrict.model.MetodePembayaran;
import id.soledistrict.model.Pembayaran;
import id.soledistrict.model.Promo;
import id.soledistrict.model.RoleAkun;
import id.soledistrict.model.SesiPengguna;
import id.soledistrict.model.StatusTransaksi;
import id.soledistrict.model.TipeDiskon;
import id.soledistrict.model.Transaksi;
import id.soledistrict.model.VarianBarang;
import id.soledistrict.model.Voucher;
import id.soledistrict.model.Wishlist;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Implementasi repositori produksi yang terhubung langsung ke Supabase Auth, PostgREST Data API,
 * dan fungsi PostgreSQL RPC atomik melalui HTTPS dengan JWT pengguna aktif.
 */
public class SupabasePenyimpananData implements PenyimpananData {

    private final SupabaseHttpClient http;
    private final SupabaseAuthClient authClient;

    public SupabasePenyimpananData(SupabaseConfig config) {
        this.http = new SupabaseHttpClient(config);
        this.authClient = new SupabaseAuthClient(this.http);
    }

    @Override
    public String getNamaBackend() {
        return "Supabase PostgreSQL (" + http.getConfig().getUrl() + ")";
    }

    @Override
    public SesiPengguna login(String email, String password) throws SoleDistrictException {
        SupabaseAuthClient.HasilAuth hasil = authClient.login(email, password);
        Akun akun = muatProfilAkunDariId(hasil.getUserId(), hasil.getAccessToken());
        return new SesiPengguna(akun, hasil.getAccessToken(), hasil.getRefreshToken(), hasil.getKedaluwarsaPada());
    }

    @Override
    public SesiPengguna registerPelanggan(String username, String email, String nama,
                                          String telepon, String alamat, String password)
            throws SoleDistrictException {
        SupabaseAuthClient.HasilAuth hasil = authClient.registerPelanggan(
                email, password, username, nama, telepon, alamat);
        if (hasil.isButuhVerifikasiEmail()) {
            return null;
        }
        Akun akun = muatProfilAkunDariId(hasil.getUserId(), hasil.getAccessToken());
        return new SesiPengguna(akun, hasil.getAccessToken(), hasil.getRefreshToken(), hasil.getKedaluwarsaPada());
    }

    @Override
    public SesiPengguna segarkanSesiJikaPerlu(SesiPengguna sesi) throws SoleDistrictException {
        if (sesi == null || !sesi.isPerluRefresh()) {
            return sesi;
        }
        SupabaseAuthClient.HasilAuth baru = authClient.refreshSession(sesi.getRefreshToken());
        Akun akun = muatProfilAkunDariId(baru.getUserId(), baru.getAccessToken());
        return new SesiPengguna(akun, baru.getAccessToken(), baru.getRefreshToken(), baru.getKedaluwarsaPada());
    }

    @Override
    public void logout(SesiPengguna sesi) {
        if (sesi != null) {
            authClient.logout(sesi.getAccessToken());
        }
    }

    @Override
    public Akun perbaruiProfil(SesiPengguna sesi, String nama, String telepon, String alamat)
            throws SoleDistrictException {
        pastikanSesi(sesi);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("nama", nama.trim());
        body.put("telepon", telepon == null ? "" : telepon.trim());
        body.put("alamat", alamat == null ? "" : alamat.trim());

        JsonElement res = http.patchRest(
                "/akun?id=eq." + SupabaseHttpClient.encode(sesi.getAkun().getId()),
                sesi.getAccessToken(), body);
        JsonArray arr = asArray(res);
        if (arr.isEmpty()) {
            throw new PenyimpananException("Gagal memperbarui profil akun.");
        }
        return parseAkun(arr.get(0).getAsJsonObject());
    }

    // --- Kategori & Merek ---

    @Override
    public List<Kategori> muatSemuaKategori(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        JsonArray arr = asArray(http.getRest("/kategori?select=*&order=id.asc", sesi.getAccessToken()));
        List<Kategori> hasil = new ArrayList<>();
        for (JsonElement el : arr) {
            hasil.add(parseKategori(el.getAsJsonObject()));
        }
        return hasil;
    }

    @Override
    public Kategori simpanKategori(SesiPengguna sesi, Kategori kategori) throws SoleDistrictException {
        pastikanAdmin(sesi);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", kategori.getId());
        body.put("nama", kategori.getNama());
        body.put("deskripsi", kategori.getDeskripsi());
        JsonArray arr = asArray(http.postRest("/kategori", sesi.getAccessToken(), body,
                "resolution=merge-duplicates,return=representation"));
        return arr.isEmpty() ? kategori : parseKategori(arr.get(0).getAsJsonObject());
    }

    @Override
    public void hapusKategori(SesiPengguna sesi, String kategoriId) throws SoleDistrictException {
        pastikanAdmin(sesi);
        http.deleteRest("/kategori?id=eq." + SupabaseHttpClient.encode(kategoriId), sesi.getAccessToken());
    }

    @Override
    public List<Merek> muatSemuaMerek(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        JsonArray arr = asArray(http.getRest("/merek?select=*&order=id.asc", sesi.getAccessToken()));
        List<Merek> hasil = new ArrayList<>();
        for (JsonElement el : arr) {
            hasil.add(parseMerek(el.getAsJsonObject()));
        }
        return hasil;
    }

    @Override
    public Merek simpanMerek(SesiPengguna sesi, Merek merek) throws SoleDistrictException {
        pastikanAdmin(sesi);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", merek.getId());
        body.put("nama", merek.getNama());
        body.put("negara_asal", merek.getNegaraAsal());
        JsonArray arr = asArray(http.postRest("/merek", sesi.getAccessToken(), body,
                "resolution=merge-duplicates,return=representation"));
        return arr.isEmpty() ? merek : parseMerek(arr.get(0).getAsJsonObject());
    }

    @Override
    public void hapusMerek(SesiPengguna sesi, String merekId) throws SoleDistrictException {
        pastikanAdmin(sesi);
        http.deleteRest("/merek?id=eq." + SupabaseHttpClient.encode(merekId), sesi.getAccessToken());
    }

    // --- Barang, Varian, & Stok ---

    @Override
    public List<Barang> muatSemuaBarang(SesiPengguna sesi, boolean sertakanNonaktif) throws SoleDistrictException {
        pastikanSesi(sesi);
        Map<String, Kategori> petaKategori = new HashMap<>();
        for (Kategori k : muatSemuaKategori(sesi)) {
            petaKategori.put(k.getId(), k);
        }
        Map<String, Merek> petaMerek = new HashMap<>();
        for (Merek m : muatSemuaMerek(sesi)) {
            petaMerek.put(m.getId(), m);
        }

        String filterAktif = sertakanNonaktif ? "" : "&aktif=eq.true";
        JsonArray arrBarang = asArray(http.getRest(
                "/barang?select=*&order=id.asc" + filterAktif, sesi.getAccessToken()));
        JsonArray arrVarian = asArray(http.getRest(
                "/varian_barang?select=*&order=ukuran.asc,warna.asc", sesi.getAccessToken()));
        List<Promo> semuaPromo = muatSemuaPromo(sesi);

        Map<String, List<VarianBarang>> varianPerBarang = new HashMap<>();
        for (JsonElement el : arrVarian) {
            VarianBarang v = parseVarian(el.getAsJsonObject());
            varianPerBarang.computeIfAbsent(v.getBarangId(), k -> new ArrayList<>()).add(v);
        }

        LocalDate hariIni = LocalDate.now();
        Map<String, Promo> promoAktifPerBarang = new HashMap<>();
        for (Promo p : semuaPromo) {
            if (p.isAktifPada(hariIni)) {
                promoAktifPerBarang.putIfAbsent(p.getBarangId(), p);
            }
        }

        List<Barang> hasil = new ArrayList<>();
        for (JsonElement el : arrBarang) {
            JsonObject obj = el.getAsJsonObject();
            String id = str(obj, "id");
            Kategori kat = petaKategori.get(str(obj, "kategori_id"));
            Merek mrk = petaMerek.get(str(obj, "merek_id"));
            if (kat == null || mrk == null) {
                continue;
            }
            Barang b = new Barang(
                    id,
                    str(obj, "nama"),
                    mrk,
                    kat,
                    lng(obj, "harga"),
                    str(obj, "material"),
                    str(obj, "deskripsi"),
                    str(obj, "path_foto"),
                    bool(obj, "aktif", true),
                    parseDate(str(obj, "tanggal_ditambah")));
            b.setDaftarVarian(varianPerBarang.getOrDefault(id, List.of()));
            b.setPromoAktif(promoAktifPerBarang.get(id));
            hasil.add(b);
        }
        return hasil;
    }

    @Override
    public Barang simpanBarang(SesiPengguna sesi, Barang barang) throws SoleDistrictException {
        pastikanAdmin(sesi);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", barang.getId());
        body.put("nama", barang.getNama());
        body.put("merek_id", barang.getMerek().getId());
        body.put("kategori_id", barang.getKategori().getId());
        body.put("harga", barang.getHarga());
        body.put("material", barang.getMaterial());
        body.put("deskripsi", barang.getDeskripsi());
        body.put("path_foto", barang.getPathFoto());
        body.put("aktif", barang.isAktif());
        body.put("tanggal_ditambah", barang.getTanggalDitambah().toString());

        http.postRest("/barang", sesi.getAccessToken(), body,
                "resolution=merge-duplicates,return=representation");

        for (VarianBarang v : barang.getDaftarVarian()) {
            simpanVarian(sesi, v);
        }
        return barang;
    }

    @Override
    public void hapusAtauNonaktifkanBarang(SesiPengguna sesi, String barangId) throws SoleDistrictException {
        pastikanAdmin(sesi);
        try {
            http.deleteRest("/barang?id=eq." + SupabaseHttpClient.encode(barangId), sesi.getAccessToken());
        } catch (ValidasiException ex) {
            // Jika produk pernah dipesan (FK detail_transaksi RESTRICT), nonaktifkan agar riwayat tetap utuh
            Map<String, Object> patch = Map.of("aktif", false);
            http.patchRest("/barang?id=eq." + SupabaseHttpClient.encode(barangId), sesi.getAccessToken(), patch);
        }
    }

    @Override
    public VarianBarang simpanVarian(SesiPengguna sesi, VarianBarang varian) throws SoleDistrictException {
        pastikanAdmin(sesi);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", varian.getId());
        body.put("barang_id", varian.getBarangId());
        body.put("sku", varian.getSku());
        body.put("ukuran", varian.getUkuran());
        body.put("warna", varian.getWarna());
        body.put("stok_fisik", varian.getStokFisik());
        body.put("stok_reservasi", varian.getStokReservasi());
        body.put("aktif", varian.isAktif());

        JsonArray arr = asArray(http.postRest("/varian_barang", sesi.getAccessToken(), body,
                "resolution=merge-duplicates,return=representation"));
        return arr.isEmpty() ? varian : parseVarian(arr.get(0).getAsJsonObject());
    }

    @Override
    public void hapusVarian(SesiPengguna sesi, String varianId) throws SoleDistrictException {
        pastikanAdmin(sesi);
        try {
            http.deleteRest("/varian_barang?id=eq." + SupabaseHttpClient.encode(varianId), sesi.getAccessToken());
        } catch (ValidasiException ex) {
            http.patchRest("/varian_barang?id=eq." + SupabaseHttpClient.encode(varianId),
                    sesi.getAccessToken(), Map.of("aktif", false));
        }
    }

    @Override
    public VarianBarang sesuaikanStokFisik(SesiPengguna sesi, String varianId, int stokFisikBaru)
            throws SoleDistrictException {
        pastikanAdmin(sesi);
        Map<String, Object> args = new LinkedHashMap<>();
        args.put("p_varian_id", varianId);
        args.put("p_stok_fisik_baru", stokFisikBaru);
        http.postRpc("sesuaikan_stok_fisik", sesi.getAccessToken(), args);

        JsonArray arr = asArray(http.getRest(
                "/varian_barang?id=eq." + SupabaseHttpClient.encode(varianId), sesi.getAccessToken()));
        if (arr.isEmpty()) {
            throw new EntitasTidakDitemukanException("VarianBarang", varianId);
        }
        return parseVarian(arr.get(0).getAsJsonObject());
    }

    // --- Promo & Voucher ---

    @Override
    public List<Promo> muatSemuaPromo(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        JsonArray arr = asArray(http.getRest("/promo?select=*&order=id.asc", sesi.getAccessToken()));
        List<Promo> hasil = new ArrayList<>();
        for (JsonElement el : arr) {
            hasil.add(parsePromo(el.getAsJsonObject()));
        }
        return hasil;
    }

    @Override
    public Promo simpanPromo(SesiPengguna sesi, Promo promo) throws SoleDistrictException {
        pastikanAdmin(sesi);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", promo.getId());
        body.put("barang_id", promo.getBarangId());
        body.put("nama_promo", promo.getNamaPromo());
        body.put("tipe_diskon", promo.getTipeDiskon().name());
        body.put("nilai_diskon", promo.getNilaiDiskon());
        body.put("tanggal_mulai", promo.getTanggalMulai().toString());
        body.put("tanggal_berakhir", promo.getTanggalBerakhir().toString());
        body.put("aktif", promo.isAktif());
        JsonArray arr = asArray(http.postRest("/promo", sesi.getAccessToken(), body,
                "resolution=merge-duplicates,return=representation"));
        return arr.isEmpty() ? promo : parsePromo(arr.get(0).getAsJsonObject());
    }

    @Override
    public void hapusPromo(SesiPengguna sesi, String promoId) throws SoleDistrictException {
        pastikanAdmin(sesi);
        http.deleteRest("/promo?id=eq." + SupabaseHttpClient.encode(promoId), sesi.getAccessToken());
    }

    @Override
    public List<Voucher> muatSemuaVoucher(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        JsonArray arr = asArray(http.getRest("/voucher?select=*&order=id.asc", sesi.getAccessToken()));
        List<Voucher> hasil = new ArrayList<>();
        for (JsonElement el : arr) {
            hasil.add(parseVoucher(el.getAsJsonObject()));
        }
        return hasil;
    }

    @Override
    public Voucher simpanVoucher(SesiPengguna sesi, Voucher voucher) throws SoleDistrictException {
        pastikanAdmin(sesi);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", voucher.getId());
        body.put("kode", voucher.getKode());
        body.put("nama", voucher.getNama());
        body.put("tipe_diskon", voucher.getTipeDiskon().name());
        body.put("nilai_diskon", voucher.getNilaiDiskon());
        body.put("minimum_pembelian", voucher.getMinimumPembelian());
        body.put("maksimum_potongan", voucher.getMaksimumPotongan());
        body.put("tanggal_mulai", voucher.getTanggalMulai().toString());
        body.put("tanggal_berakhir", voucher.getTanggalBerakhir().toString());
        body.put("aktif", voucher.isAktif());
        JsonArray arr = asArray(http.postRest("/voucher", sesi.getAccessToken(), body,
                "resolution=merge-duplicates,return=representation"));
        return arr.isEmpty() ? voucher : parseVoucher(arr.get(0).getAsJsonObject());
    }

    @Override
    public void hapusVoucher(SesiPengguna sesi, String voucherId) throws SoleDistrictException {
        pastikanAdmin(sesi);
        http.deleteRest("/voucher?id=eq." + SupabaseHttpClient.encode(voucherId), sesi.getAccessToken());
    }

    // --- Keranjang & Wishlist ---

    @Override
    public Keranjang muatKeranjang(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        String uid = sesi.getAkun().getId();
        String keranjangId = pastikanKeranjangAda(sesi, uid);

        Keranjang keranjang = new Keranjang(keranjangId, uid);
        JsonArray arrDetail = asArray(http.getRest(
                "/detail_keranjang?keranjang_id=eq." + SupabaseHttpClient.encode(keranjangId) + "&select=*",
                sesi.getAccessToken()));
        if (arrDetail.isEmpty()) {
            return keranjang;
        }

        List<Barang> katalog = muatSemuaBarang(sesi, false);
        Map<String, Barang> petaBarang = new HashMap<>();
        for (Barang b : katalog) {
            petaBarang.put(b.getId(), b);
        }

        for (JsonElement el : arrDetail) {
            JsonObject obj = el.getAsJsonObject();
            Barang b = petaBarang.get(str(obj, "barang_id"));
            if (b == null) {
                continue;
            }
            Optional<VarianBarang> vOpt = b.cariVarianBerdasarkanId(str(obj, "varian_id"));
            if (vOpt.isEmpty()) {
                continue;
            }
            keranjang.muatItemLangsung(new ItemKeranjang(
                    str(obj, "id"), b, vOpt.get(),
                    obj.get("jumlah").getAsInt(),
                    bool(obj, "dipilih", true)));
        }
        return keranjang;
    }

    @Override
    public void simpanItemKeranjang(SesiPengguna sesi, String barangId, String varianId, int jumlah, boolean dipilih)
            throws SoleDistrictException {
        pastikanSesi(sesi);
        String keranjangId = pastikanKeranjangAda(sesi, sesi.getAkun().getId());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", "DK-" + sesi.getAkun().getId().substring(0, Math.min(8, sesi.getAkun().getId().length())) + "-" + varianId);
        body.put("keranjang_id", keranjangId);
        body.put("barang_id", barangId);
        body.put("varian_id", varianId);
        body.put("jumlah", jumlah);
        body.put("dipilih", dipilih);

        http.postRest("/detail_keranjang?on_conflict=keranjang_id,varian_id",
                sesi.getAccessToken(), body, "resolution=merge-duplicates,return=representation");
    }

    @Override
    public void hapusItemKeranjang(SesiPengguna sesi, String varianId) throws SoleDistrictException {
        pastikanSesi(sesi);
        String keranjangId = pastikanKeranjangAda(sesi, sesi.getAkun().getId());
        http.deleteRest("/detail_keranjang?keranjang_id=eq." + SupabaseHttpClient.encode(keranjangId)
                + "&varian_id=eq." + SupabaseHttpClient.encode(varianId), sesi.getAccessToken());
    }

    @Override
    public Wishlist muatWishlist(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        Wishlist wishlist = new Wishlist(sesi.getAkun().getId());
        JsonArray arr = asArray(http.getRest(
                "/wishlist?customer_id=eq." + SupabaseHttpClient.encode(sesi.getAkun().getId()) + "&select=barang_id",
                sesi.getAccessToken()));
        Set<String> ids = new LinkedHashSet<>();
        for (JsonElement el : arr) {
            ids.add(str(el.getAsJsonObject(), "barang_id"));
        }
        wishlist.gantiSemua(ids);
        return wishlist;
    }

    @Override
    public void tambahWishlist(SesiPengguna sesi, String barangId) throws SoleDistrictException {
        pastikanSesi(sesi);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("customer_id", sesi.getAkun().getId());
        body.put("barang_id", barangId);
        http.postRest("/wishlist?on_conflict=customer_id,barang_id",
                sesi.getAccessToken(), body, "resolution=ignore-duplicates,return=minimal");
    }

    @Override
    public void hapusWishlist(SesiPengguna sesi, String barangId) throws SoleDistrictException {
        pastikanSesi(sesi);
        http.deleteRest("/wishlist?customer_id=eq." + SupabaseHttpClient.encode(sesi.getAkun().getId())
                + "&barang_id=eq." + SupabaseHttpClient.encode(barangId), sesi.getAccessToken());
    }

    // --- Transaksi Atomik & Invoice ---

    @Override
    public Transaksi checkoutAtomik(SesiPengguna sesi, String idempotencyKey,
                                    String namaPenerima, String telepon, String alamat,
                                    MetodePembayaran metode, String namaBankSimulasi,
                                    String kodeVoucher, List<String> daftarVarianId)
            throws SoleDistrictException {
        pastikanSesi(sesi);
        Map<String, Object> args = new LinkedHashMap<>();
        args.put("p_idempotency_key", idempotencyKey);
        args.put("p_nama_penerima", namaPenerima);
        args.put("p_telepon", telepon == null ? "" : telepon);
        args.put("p_alamat", alamat);
        args.put("p_metode_pembayaran", metode.name());
        args.put("p_bank_simulasi", namaBankSimulasi == null ? "" : namaBankSimulasi);
        args.put("p_kode_voucher", kodeVoucher == null ? "" : kodeVoucher);
        args.put("p_varian_ids", daftarVarianId);

        JsonObject res = http.postRpc("checkout_pesanan", sesi.getAccessToken(), args).getAsJsonObject();
        String trxId = str(res, "transaksi_id");
        return muatSatuTransaksi(sesi, trxId);
    }

    @Override
    public Invoice terimaTransaksiAtomik(SesiPengguna sesi, String transaksiId) throws SoleDistrictException {
        pastikanAdmin(sesi);
        http.postRpc("terima_transaksi", sesi.getAccessToken(), Map.of("p_transaksi_id", transaksiId));
        return muatInvoiceBerdasarkanTransaksi(sesi, transaksiId)
                .orElseThrow(() -> new PenyimpananException("Invoice tidak ditemukan setelah transaksi diterima."));
    }

    @Override
    public Transaksi tolakTransaksiAtomik(SesiPengguna sesi, String transaksiId, String alasan)
            throws SoleDistrictException {
        pastikanAdmin(sesi);
        Map<String, Object> args = new LinkedHashMap<>();
        args.put("p_transaksi_id", transaksiId);
        args.put("p_alasan", alasan);
        http.postRpc("tolak_transaksi", sesi.getAccessToken(), args);
        return muatSatuTransaksi(sesi, transaksiId);
    }

    @Override
    public List<Transaksi> muatTransaksiPelanggan(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        String query = "/transaksi?customer_id=eq." + SupabaseHttpClient.encode(sesi.getAkun().getId())
                + "&select=*&order=tanggal_pesan.desc";
        return muatDaftarTransaksiDenganRelasi(sesi, query);
    }

    @Override
    public List<Transaksi> muatSemuaTransaksi(SesiPengguna sesi) throws SoleDistrictException {
        pastikanAdmin(sesi);
        return muatDaftarTransaksiDenganRelasi(sesi, "/transaksi?select=*&order=tanggal_pesan.desc");
    }

    @Override
    public List<Invoice> muatInvoicePelanggan(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        List<Transaksi> daftarTrx = muatTransaksiPelanggan(sesi);
        Map<String, Transaksi> petaTrx = new HashMap<>();
        for (Transaksi t : daftarTrx) {
            petaTrx.put(t.getId(), t);
        }
        JsonArray arrInv = asArray(http.getRest("/invoice?select=*&order=tanggal_terbit.desc", sesi.getAccessToken()));
        List<Invoice> hasil = new ArrayList<>();
        for (JsonElement el : arrInv) {
            JsonObject obj = el.getAsJsonObject();
            Transaksi trx = petaTrx.get(str(obj, "transaksi_id"));
            if (trx != null && trx.getStatus() == StatusTransaksi.DITERIMA) {
                hasil.add(new Invoice(
                        str(obj, "id"), str(obj, "nomor_invoice"), trx,
                        trx.getPembayaran(), parseDateTime(str(obj, "tanggal_terbit"))));
            }
        }
        return hasil;
    }

    @Override
    public Optional<Invoice> muatInvoiceBerdasarkanTransaksi(SesiPengguna sesi, String transaksiId)
            throws SoleDistrictException {
        pastikanSesi(sesi);
        JsonArray arrInv = asArray(http.getRest(
                "/invoice?transaksi_id=eq." + SupabaseHttpClient.encode(transaksiId) + "&select=*",
                sesi.getAccessToken()));
        if (arrInv.isEmpty()) {
            return Optional.empty();
        }
        JsonObject obj = arrInv.get(0).getAsJsonObject();
        Transaksi trx = muatSatuTransaksi(sesi, transaksiId);
        return Optional.of(new Invoice(
                str(obj, "id"), str(obj, "nomor_invoice"), trx,
                trx.getPembayaran(), parseDateTime(str(obj, "tanggal_terbit"))));
    }

    // --- Helper internal ---

    private Akun muatProfilAkunDariId(String userId, String accessToken) throws SoleDistrictException {
        JsonArray arr = asArray(http.getRest(
                "/akun?id=eq." + SupabaseHttpClient.encode(userId) + "&select=*", accessToken));
        if (arr.isEmpty()) {
            throw new AutentikasiException("Profil akun tidak ditemukan di tabel public.akun. Pastikan migrasi 001 sudah dijalankan.");
        }
        return parseAkun(arr.get(0).getAsJsonObject());
    }

    private String pastikanKeranjangAda(SesiPengguna sesi, String customerId) throws SoleDistrictException {
        JsonArray arr = asArray(http.getRest(
                "/keranjang?customer_id=eq." + SupabaseHttpClient.encode(customerId) + "&select=id",
                sesi.getAccessToken()));
        if (!arr.isEmpty()) {
            return str(arr.get(0).getAsJsonObject(), "id");
        }
        String baru = "CART-" + customerId;
        http.postRest("/keranjang", sesi.getAccessToken(),
                Map.of("id", baru, "customer_id", customerId),
                "resolution=ignore-duplicates,return=minimal");
        return baru;
    }

    private Transaksi muatSatuTransaksi(SesiPengguna sesi, String transaksiId) throws SoleDistrictException {
        List<Transaksi> list = muatDaftarTransaksiDenganRelasi(
                sesi, "/transaksi?id=eq." + SupabaseHttpClient.encode(transaksiId) + "&select=*");
        if (list.isEmpty()) {
            throw new EntitasTidakDitemukanException("Transaksi", transaksiId);
        }
        return list.get(0);
    }

    private List<Transaksi> muatDaftarTransaksiDenganRelasi(SesiPengguna sesi, String queryTransaksi)
            throws SoleDistrictException {
        JsonArray arrTrx = asArray(http.getRest(queryTransaksi, sesi.getAccessToken()));
        if (arrTrx.isEmpty()) {
            return List.of();
        }
        JsonArray arrDet = asArray(http.getRest("/detail_transaksi?select=*", sesi.getAccessToken()));
        JsonArray arrPay = asArray(http.getRest("/pembayaran?select=*", sesi.getAccessToken()));

        Map<String, List<DetailTransaksi>> detailMap = new HashMap<>();
        for (JsonElement el : arrDet) {
            DetailTransaksi d = parseDetailTransaksi(el.getAsJsonObject());
            detailMap.computeIfAbsent(d.getTransaksiId(), k -> new ArrayList<>()).add(d);
        }

        Map<String, Pembayaran> payMap = new HashMap<>();
        for (JsonElement el : arrPay) {
            JsonObject obj = el.getAsJsonObject();
            payMap.put(str(obj, "transaksi_id"), parsePembayaran(obj));
        }

        List<Transaksi> hasil = new ArrayList<>();
        for (JsonElement el : arrTrx) {
            JsonObject obj = el.getAsJsonObject();
            String trxId = str(obj, "id");
            List<DetailTransaksi> details = detailMap.getOrDefault(trxId, List.of());
            if (details.isEmpty()) {
                continue;
            }
            Pembayaran pay = payMap.get(trxId);
            Customer cust = (sesi.getAkun() instanceof Customer && sesi.getAkun().getId().equals(str(obj, "customer_id")))
                    ? (Customer) sesi.getAkun()
                    : null;

            hasil.add(new Transaksi(
                    trxId,
                    str(obj, "nomor_pesanan"),
                    str(obj, "idempotency_key"),
                    str(obj, "customer_id"),
                    cust,
                    details,
                    parseDateTime(str(obj, "tanggal_pesan")),
                    parseDateTimeNullable(str(obj, "tanggal_diputuskan")),
                    StatusTransaksi.dariTeks(str(obj, "status")),
                    str(obj, "nama_penerima_snapshot"),
                    str(obj, "telepon_snapshot"),
                    str(obj, "alamat_snapshot"),
                    MetodePembayaran.dariTeks(str(obj, "metode_pembayaran")),
                    pay,
                    str(obj, "kode_voucher"),
                    lng(obj, "subtotal_asli"),
                    lng(obj, "diskon_produk"),
                    lng(obj, "diskon_voucher"),
                    lng(obj, "ongkir"),
                    lng(obj, "total"),
                    str(obj, "alasan_penolakan")));
        }
        return hasil;
    }

    private static void pastikanSesi(SesiPengguna sesi) throws AutentikasiException {
        if (sesi == null || sesi.getAkun() == null || sesi.getAccessToken() == null || sesi.getAccessToken().isBlank()) {
            throw new AutentikasiException("Sesi tidak aktif. Silakan login terlebih dahulu.");
        }
    }

    private static void pastikanAdmin(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        if (!sesi.isAdmin()) {
            throw new OtorisasiException("Akses ditolak. Fitur ini khusus untuk Admin.");
        }
    }

    private static Akun parseAkun(JsonObject obj) throws ValidasiException {
        RoleAkun role = RoleAkun.dariTeks(str(obj, "role"));
        if (role == RoleAkun.ADMIN) {
            return new Admin(
                    str(obj, "id"), str(obj, "username"), str(obj, "email"),
                    str(obj, "nama"), str(obj, "telepon"), str(obj, "alamat"),
                    str(obj, "jabatan"));
        }
        return new Customer(
                str(obj, "id"), str(obj, "username"), str(obj, "email"),
                str(obj, "nama"), str(obj, "telepon"), str(obj, "alamat"));
    }

    private static Kategori parseKategori(JsonObject obj) throws ValidasiException {
        return new Kategori(str(obj, "id"), str(obj, "nama"), str(obj, "deskripsi"));
    }

    private static Merek parseMerek(JsonObject obj) throws ValidasiException {
        return new Merek(str(obj, "id"), str(obj, "nama"), str(obj, "negara_asal"));
    }

    private static VarianBarang parseVarian(JsonObject obj) throws ValidasiException {
        return new VarianBarang(
                str(obj, "id"), str(obj, "barang_id"), str(obj, "sku"),
                obj.get("ukuran").getAsInt(), str(obj, "warna"),
                obj.get("stok_fisik").getAsInt(), obj.get("stok_reservasi").getAsInt(),
                bool(obj, "aktif", true));
    }

    private static Promo parsePromo(JsonObject obj) throws ValidasiException {
        return new Promo(
                str(obj, "id"), str(obj, "barang_id"), str(obj, "nama_promo"),
                TipeDiskon.dariTeks(str(obj, "tipe_diskon")), lng(obj, "nilai_diskon"),
                parseDate(str(obj, "tanggal_mulai")), parseDate(str(obj, "tanggal_berakhir")),
                bool(obj, "aktif", true));
    }

    private static Voucher parseVoucher(JsonObject obj) throws ValidasiException {
        Long maks = (obj.has("maksimum_potongan") && !obj.get("maksimum_potongan").isJsonNull())
                ? obj.get("maksimum_potongan").getAsLong()
                : null;
        return new Voucher(
                str(obj, "id"), str(obj, "kode"), str(obj, "nama"),
                TipeDiskon.dariTeks(str(obj, "tipe_diskon")), lng(obj, "nilai_diskon"),
                lng(obj, "minimum_pembelian"), maks,
                parseDate(str(obj, "tanggal_mulai")), parseDate(str(obj, "tanggal_berakhir")),
                bool(obj, "aktif", true));
    }

    private static DetailTransaksi parseDetailTransaksi(JsonObject obj) throws ValidasiException {
        return new DetailTransaksi(
                str(obj, "id"), str(obj, "transaksi_id"), str(obj, "barang_id"), str(obj, "varian_id"),
                str(obj, "sku_snapshot"), str(obj, "nama_barang_snapshot"),
                str(obj, "merek_snapshot"), str(obj, "kategori_snapshot"),
                obj.get("ukuran_snapshot").getAsInt(), str(obj, "warna_snapshot"),
                lng(obj, "harga_asli_snapshot"), lng(obj, "harga_akhir_snapshot"),
                obj.get("jumlah").getAsInt());
    }

    private static Pembayaran parsePembayaran(JsonObject obj) throws ValidasiException {
        MetodePembayaran metode = MetodePembayaran.dariTeks(str(obj, "metode"));
        Pembayaran p = Pembayaran.buat(str(obj, "id"), metode, lng(obj, "nominal"), str(obj, "nama_bank_simulasi"));
        p.pulihkanStatus(str(obj, "status_simulasi"), str(obj, "referensi_simulasi"),
                parseDateTimeNullable(str(obj, "waktu_diproses")));
        return p;
    }

    private static JsonArray asArray(JsonElement el) {
        if (el != null && el.isJsonArray()) {
            return el.getAsJsonArray();
        }
        return new JsonArray();
    }

    private static String str(JsonObject obj, String key) {
        return (obj != null && obj.has(key) && !obj.get(key).isJsonNull()) ? obj.get(key).getAsString() : "";
    }

    private static long lng(JsonObject obj, String key) {
        return (obj != null && obj.has(key) && !obj.get(key).isJsonNull()) ? obj.get(key).getAsLong() : 0L;
    }

    private static boolean bool(JsonObject obj, String key, boolean fallback) {
        return (obj != null && obj.has(key) && !obj.get(key).isJsonNull()) ? obj.get(key).getAsBoolean() : fallback;
    }

    private static LocalDate parseDate(String iso) {
        if (iso == null || iso.isBlank()) {
            return LocalDate.now();
        }
        return LocalDate.parse(iso.substring(0, Math.min(10, iso.length())));
    }

    private static LocalDateTime parseDateTime(String iso) {
        LocalDateTime dt = parseDateTimeNullable(iso);
        return dt == null ? LocalDateTime.now() : dt;
    }

    private static LocalDateTime parseDateTimeNullable(String iso) {
        if (iso == null || iso.isBlank()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(iso).toLocalDateTime();
        } catch (RuntimeException ex) {
            try {
                return LocalDateTime.parse(iso);
            } catch (RuntimeException ex2) {
                return LocalDateTime.now();
            }
        }
    }
}
