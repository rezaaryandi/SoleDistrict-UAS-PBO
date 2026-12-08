package id.soledistrict.repository;

import id.soledistrict.database.KatalogTxtManager;
import id.soledistrict.exception.AutentikasiException;
import id.soledistrict.exception.EntitasTidakDitemukanException;
import id.soledistrict.exception.OtorisasiException;
import id.soledistrict.exception.SoleDistrictException;
import id.soledistrict.exception.StokTidakCukupException;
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
import id.soledistrict.model.SesiPengguna;
import id.soledistrict.model.StatusTransaksi;
import id.soledistrict.model.TipeDiskon;
import id.soledistrict.model.Transaksi;
import id.soledistrict.model.VarianBarang;
import id.soledistrict.model.Voucher;
import id.soledistrict.model.Wishlist;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Repositori in-memory untuk pengujian unit dan verifikasi lokal terisolasi tanpa koneksi jaringan.
 * Menerapkan seluruh aturan otorisasi, kepemilikan data, idempotency key, dan atomisitas stok
 * yang sama dengan fungsi RPC & RLS Supabase.
 */
public class InMemoryPenyimpananData implements PenyimpananData {

    private final Map<String, Akun> akunById = new LinkedHashMap<>();
    private final Map<String, String> passwordUjiByEmail = new HashMap<>();
    private final Map<String, Kategori> kategoriMap = new LinkedHashMap<>();
    private final Map<String, Merek> merekMap = new LinkedHashMap<>();
    private final Map<String, Barang> barangMap = new LinkedHashMap<>();
    private final Map<String, VarianBarang> varianMap = new LinkedHashMap<>();
    private final Map<String, Promo> promoMap = new LinkedHashMap<>();
    private final Map<String, Voucher> voucherMap = new LinkedHashMap<>();
    private final Map<String, Keranjang> keranjangByCustomer = new HashMap<>();
    private final Map<String, Wishlist> wishlistByCustomer = new HashMap<>();
    private final Map<String, Transaksi> transaksiMap = new LinkedHashMap<>();
    private final Map<String, String> transaksiIdByIdempotency = new HashMap<>();
    private final Map<String, Invoice> invoiceByTransaksi = new LinkedHashMap<>();

    public InMemoryPenyimpananData() {
        inisialisasiDataUji();
    }

    private void inisialisasiDataUji() {
        try {
            // Akun uji terisolasi (hanya aktif di repositori in-memory)
            Admin admin = new Admin("00000000-0000-0000-0000-000000000001",
                    "admin_sole", "admin@soledistrict.test", "Raka Pratama (Admin)",
                    "081100001111", "Gudang Utama SoleDistrict, Banda Aceh", "Head of Operations");
            Customer cust1 = new Customer("00000000-0000-0000-0000-000000000002",
                    "nadia_k", "pelanggan@soledistrict.test", "Nadia Kusuma",
                    "081234567890", "Jl. Teuku Umar No. 45, Banda Aceh");
            Customer cust2 = new Customer("00000000-0000-0000-0000-000000000003",
                    "farhan_r", "farhan@soledistrict.test", "Farhan Ramadhan",
                    "081298765432", "Jl. Sultan Iskandar Muda No. 12, Banda Aceh");

            daftarkanAkunInternal(admin, "admin1234");
            daftarkanAkunInternal(cust1, "pelanggan1234");
            daftarkanAkunInternal(cust2, "farhan1234");

            Path pBarang = Paths.get("data", "barang.txt");
            Path pVarian = Paths.get("data", "varian.txt");
            if (Files.exists(pBarang)) {
                List<Barang> daftar = new KatalogTxtManager().imporDariTxt(pBarang, pVarian);
                for (Barang b : daftar) {
                    kategoriMap.putIfAbsent(b.getKategori().getId(), b.getKategori());
                    merekMap.putIfAbsent(b.getMerek().getId(), b.getMerek());
                    barangMap.put(b.getId(), b);
                    for (VarianBarang v : b.getDaftarVarian()) {
                        varianMap.put(v.getId(), v);
                    }
                }
            }

            // Promo & voucher uji konsisten dengan supabase/seed.sql
            simpanPromoInternal(new Promo("PRM01", "SD001", "Editorial Drop 10%", TipeDiskon.PERSEN, 10,
                    LocalDate.of(2026, 11, 1), LocalDate.of(2027, 1, 31), true));
            simpanPromoInternal(new Promo("PRM02", "SD004", "Warm Sand Special", TipeDiskon.NOMINAL, 150_000L,
                    LocalDate.of(2026, 11, 1), LocalDate.of(2027, 1, 31), true));
            simpanPromoInternal(new Promo("PRM03", "SD007", "Run Season 15%", TipeDiskon.PERSEN, 15,
                    LocalDate.of(2026, 11, 1), LocalDate.of(2027, 1, 31), true));
            simpanPromoInternal(new Promo("PRM04", "SD012", "Heritage Classic Off", TipeDiskon.NOMINAL, 200_000L,
                    LocalDate.of(2026, 11, 1), LocalDate.of(2027, 1, 31), true));
            simpanPromoInternal(new Promo("PRM05", "SD018", "Matchday Boost 12%", TipeDiskon.PERSEN, 12,
                    LocalDate.of(2026, 11, 1), LocalDate.of(2027, 1, 31), true));
            simpanPromoInternal(new Promo("PRM06", "SD021", "Trail Explorer 10%", TipeDiskon.PERSEN, 10,
                    LocalDate.of(2026, 11, 1), LocalDate.of(2027, 1, 31), true));

            voucherMap.put("VCR01", new Voucher("VCR01", "SOLE10", "Diskon 10% Semua Sepatu",
                    TipeDiskon.PERSEN, 10, 1_000_000L, 250_000L,
                    LocalDate.of(2026, 11, 1), LocalDate.of(2027, 1, 31), true));
            voucherMap.put("VCR02", new Voucher("VCR02", "STREET100K", "Potongan Langsung Rp100.000",
                    TipeDiskon.NOMINAL, 100_000L, 1_500_000L, null,
                    LocalDate.of(2026, 11, 1), LocalDate.of(2027, 1, 31), true));
            voucherMap.put("VCR03", new Voucher("VCR03", "NEWDROP15", "Promo Koleksi Baru 15%",
                    TipeDiskon.PERSEN, 15, 2_000_000L, 350_000L,
                    LocalDate.of(2026, 11, 1), LocalDate.of(2027, 1, 31), true));
            voucherMap.put("VCR04", new Voucher("VCR04", "EXPIRED25", "Voucher Uji Kedaluwarsa",
                    TipeDiskon.PERSEN, 20, 500_000L, 200_000L,
                    LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31), true));
        } catch (Exception ex) {
            throw new IllegalStateException("Gagal menginisialisasi data uji in-memory: " + ex.getMessage(), ex);
        }
    }

    private void daftarkanAkunInternal(Akun akun, String password) {
        akunById.put(akun.getId(), akun);
        passwordUjiByEmail.put(akun.getEmail().toLowerCase(), password);
        if (akun instanceof Customer) {
            keranjangByCustomer.put(akun.getId(), ((Customer) akun).getKeranjang());
            wishlistByCustomer.put(akun.getId(), ((Customer) akun).getWishlist());
        }
    }

    private void simpanPromoInternal(Promo p) {
        promoMap.put(p.getId(), p);
        Barang b = barangMap.get(p.getBarangId());
        if (b != null && p.isAktifPada(LocalDate.now())) {
            b.setPromoAktif(p);
        }
    }

    @Override
    public String getNamaBackend() {
        return "Mode Uji Lokal (In-Memory — Konfigurasi .env Supabase belum diisi)";
    }

    @Override
    public synchronized SesiPengguna login(String email, String password) throws SoleDistrictException {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new AutentikasiException("Email dan kata sandi wajib diisi.");
        }
        String normEmail = email.trim().toLowerCase();
        String expected = passwordUjiByEmail.get(normEmail);
        if (expected == null || !expected.equals(password)) {
            throw new AutentikasiException("Email atau kata sandi tidak sesuai.");
        }
        Akun akun = akunById.values().stream()
                .filter(a -> a.getEmail().equalsIgnoreCase(normEmail))
                .findFirst()
                .orElseThrow(() -> new AutentikasiException("Akun tidak ditemukan."));
        return new SesiPengguna(akun, "local-jwt-" + akun.getId(), "local-refresh-" + akun.getId(),
                Instant.now().plusSeconds(3600));
    }

    @Override
    public synchronized SesiPengguna registerPelanggan(String username, String email, String nama,
                                                       String telepon, String alamat, String password)
            throws SoleDistrictException {
        if (password == null || password.length() < 6) {
            throw new ValidasiException("password", "Kata sandi minimal 6 karakter.");
        }
        String normEmail = email == null ? "" : email.trim().toLowerCase();
        String normUser = username == null ? "" : username.trim();
        for (Akun a : akunById.values()) {
            if (a.getEmail().equalsIgnoreCase(normEmail)) {
                throw new ValidasiException("email", "Email sudah terdaftar.");
            }
            if (a.getUsername().equalsIgnoreCase(normUser)) {
                throw new ValidasiException("username", "Username sudah dipakai pengguna lain.");
            }
        }
        // Registrasi publik SELALU menghasilkan Customer, bukan Admin
        Customer baru = new Customer(UUID.randomUUID().toString(), normUser, normEmail, nama, telepon, alamat);
        daftarkanAkunInternal(baru, password);
        return new SesiPengguna(baru, "local-jwt-" + baru.getId(), "local-refresh-" + baru.getId(),
                Instant.now().plusSeconds(3600));
    }

    @Override
    public SesiPengguna segarkanSesiJikaPerlu(SesiPengguna sesi) {
        return sesi;
    }

    @Override
    public void logout(SesiPengguna sesi) {
        // Tidak ada state server yang perlu dibersihkan pada mode in-memory
    }

    @Override
    public synchronized Akun perbaruiProfil(SesiPengguna sesi, String nama, String telepon, String alamat)
            throws SoleDistrictException {
        pastikanSesi(sesi);
        Akun akun = akunById.get(sesi.getAkun().getId());
        if (akun == null) {
            throw new EntitasTidakDitemukanException("Akun", sesi.getAkun().getId());
        }
        akun.setNama(nama);
        akun.setTelepon(telepon);
        akun.setAlamat(alamat);
        return akun;
    }

    @Override
    public synchronized List<Kategori> muatSemuaKategori(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        return new ArrayList<>(kategoriMap.values());
    }

    @Override
    public synchronized Kategori simpanKategori(SesiPengguna sesi, Kategori kategori) throws SoleDistrictException {
        pastikanAdmin(sesi);
        boolean namaDuplikat = kategoriMap.values().stream()
                .anyMatch(k -> !k.getId().equals(kategori.getId()) && k.getNama().equalsIgnoreCase(kategori.getNama()));
        if (namaDuplikat) {
            throw new ValidasiException("nama", "Nama kategori '" + kategori.getNama() + "' sudah ada.");
        }
        kategoriMap.put(kategori.getId(), kategori);
        return kategori;
    }

    @Override
    public synchronized void hapusKategori(SesiPengguna sesi, String kategoriId) throws SoleDistrictException {
        pastikanAdmin(sesi);
        boolean dipakai = barangMap.values().stream()
                .anyMatch(b -> b.getKategori().getId().equals(kategoriId));
        if (dipakai) {
            throw new ValidasiException("kategori", "Kategori tidak dapat dihapus karena masih digunakan oleh produk.");
        }
        kategoriMap.remove(kategoriId);
    }

    @Override
    public synchronized List<Merek> muatSemuaMerek(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        return new ArrayList<>(merekMap.values());
    }

    @Override
    public synchronized Merek simpanMerek(SesiPengguna sesi, Merek merek) throws SoleDistrictException {
        pastikanAdmin(sesi);
        boolean namaDuplikat = merekMap.values().stream()
                .anyMatch(m -> !m.getId().equals(merek.getId()) && m.getNama().equalsIgnoreCase(merek.getNama()));
        if (namaDuplikat) {
            throw new ValidasiException("nama", "Nama merek '" + merek.getNama() + "' sudah ada.");
        }
        merekMap.put(merek.getId(), merek);
        return merek;
    }

    @Override
    public synchronized void hapusMerek(SesiPengguna sesi, String merekId) throws SoleDistrictException {
        pastikanAdmin(sesi);
        boolean dipakai = barangMap.values().stream()
                .anyMatch(b -> b.getMerek().getId().equals(merekId));
        if (dipakai) {
            throw new ValidasiException("merek", "Merek tidak dapat dihapus karena masih digunakan oleh produk.");
        }
        merekMap.remove(merekId);
    }

    @Override
    public synchronized List<Barang> muatSemuaBarang(SesiPengguna sesi, boolean sertakanNonaktif)
            throws SoleDistrictException {
        pastikanSesi(sesi);
        LocalDate hariIni = LocalDate.now();
        for (Barang b : barangMap.values()) {
            Promo aktif = promoMap.values().stream()
                    .filter(p -> p.getBarangId().equals(b.getId()) && p.isAktifPada(hariIni))
                    .findFirst()
                    .orElse(null);
            b.setPromoAktif(aktif);
        }
        return barangMap.values().stream()
                .filter(b -> (sertakanNonaktif && sesi.isAdmin()) || b.isAktif())
                .collect(Collectors.toList());
    }

    @Override
    public synchronized Barang simpanBarang(SesiPengguna sesi, Barang barang) throws SoleDistrictException {
        pastikanAdmin(sesi);
        barangMap.put(barang.getId(), barang);
        for (VarianBarang v : barang.getDaftarVarian()) {
            varianMap.put(v.getId(), v);
        }
        return barang;
    }

    @Override
    public synchronized void hapusAtauNonaktifkanBarang(SesiPengguna sesi, String barangId)
            throws SoleDistrictException {
        pastikanAdmin(sesi);
        Barang b = barangMap.get(barangId);
        if (b == null) {
            throw new EntitasTidakDitemukanException("Barang", barangId);
        }
        boolean pernahDipesan = transaksiMap.values().stream()
                .flatMap(t -> t.getDaftarDetail().stream())
                .anyMatch(d -> d.getBarangId().equals(barangId));
        if (pernahDipesan) {
            b.setAktif(false);
        } else {
            barangMap.remove(barangId);
            varianMap.values().removeIf(v -> v.getBarangId().equals(barangId));
        }
    }

    @Override
    public synchronized VarianBarang simpanVarian(SesiPengguna sesi, VarianBarang varian) throws SoleDistrictException {
        pastikanAdmin(sesi);
        Barang induk = barangMap.get(varian.getBarangId());
        if (induk == null) {
            throw new EntitasTidakDitemukanException("Barang", varian.getBarangId());
        }
        boolean skuDuplikat = varianMap.values().stream()
                .anyMatch(v -> !v.getId().equals(varian.getId()) && v.getSku().equalsIgnoreCase(varian.getSku()));
        if (skuDuplikat) {
            throw new ValidasiException("sku", "SKU " + varian.getSku() + " sudah digunakan varian lain.");
        }
        induk.tambahVarian(varian);
        varianMap.put(varian.getId(), varian);
        return varian;
    }

    @Override
    public synchronized void hapusVarian(SesiPengguna sesi, String varianId) throws SoleDistrictException {
        pastikanAdmin(sesi);
        VarianBarang v = varianMap.get(varianId);
        if (v == null) {
            return;
        }
        boolean pernahDipesan = transaksiMap.values().stream()
                .flatMap(t -> t.getDaftarDetail().stream())
                .anyMatch(d -> d.getVarianId().equals(varianId));
        if (pernahDipesan || v.getStokReservasi() > 0) {
            v.setAktif(false);
        } else {
            varianMap.remove(varianId);
            Barang induk = barangMap.get(v.getBarangId());
            if (induk != null) {
                List<VarianBarang> sisa = induk.getDaftarVarian().stream()
                        .filter(x -> !x.getId().equals(varianId))
                        .collect(Collectors.toList());
                induk.setDaftarVarian(sisa);
            }
        }
    }

    @Override
    public synchronized VarianBarang sesuaikanStokFisik(SesiPengguna sesi, String varianId, int stokFisikBaru)
            throws SoleDistrictException {
        pastikanAdmin(sesi);
        VarianBarang v = varianMap.get(varianId);
        if (v == null) {
            throw new EntitasTidakDitemukanException("VarianBarang", varianId);
        }
        v.sesuaikanStokFisik(stokFisikBaru);
        return v;
    }

    @Override
    public synchronized List<Promo> muatSemuaPromo(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        return new ArrayList<>(promoMap.values());
    }

    @Override
    public synchronized Promo simpanPromo(SesiPengguna sesi, Promo promo) throws SoleDistrictException {
        pastikanAdmin(sesi);
        promoMap.put(promo.getId(), promo);
        Barang b = barangMap.get(promo.getBarangId());
        if (b != null) {
            b.setPromoAktif(promo.isAktifPada(LocalDate.now()) ? promo : null);
        }
        return promo;
    }

    @Override
    public synchronized void hapusPromo(SesiPengguna sesi, String promoId) throws SoleDistrictException {
        pastikanAdmin(sesi);
        Promo removed = promoMap.remove(promoId);
        if (removed != null) {
            Barang b = barangMap.get(removed.getBarangId());
            if (b != null) {
                b.setPromoAktif(null);
            }
        }
    }

    @Override
    public synchronized List<Voucher> muatSemuaVoucher(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        return new ArrayList<>(voucherMap.values());
    }

    @Override
    public synchronized Voucher simpanVoucher(SesiPengguna sesi, Voucher voucher) throws SoleDistrictException {
        pastikanAdmin(sesi);
        boolean kodeDuplikat = voucherMap.values().stream()
                .anyMatch(v -> !v.getId().equals(voucher.getId()) && v.getKode().equalsIgnoreCase(voucher.getKode()));
        if (kodeDuplikat) {
            throw new ValidasiException("kode", "Kode voucher " + voucher.getKode() + " sudah digunakan.");
        }
        voucherMap.put(voucher.getId(), voucher);
        return voucher;
    }

    @Override
    public synchronized void hapusVoucher(SesiPengguna sesi, String voucherId) throws SoleDistrictException {
        pastikanAdmin(sesi);
        voucherMap.remove(voucherId);
    }

    @Override
    public synchronized Keranjang muatKeranjang(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        return keranjangByCustomer.computeIfAbsent(
                sesi.getAkun().getId(), id -> new Keranjang("CART-" + id, id));
    }

    @Override
    public synchronized void simpanItemKeranjang(SesiPengguna sesi, String barangId, String varianId,
                                                 int jumlah, boolean dipilih) throws SoleDistrictException {
        pastikanSesi(sesi);
        Keranjang k = muatKeranjang(sesi);
        Barang b = barangMap.get(barangId);
        VarianBarang v = varianMap.get(varianId);
        if (b == null || v == null || !b.isAktif() || !v.isAktif()) {
            throw new ValidasiException("item", "Produk atau varian tidak tersedia.");
        }
        if (jumlah > v.getStokTersedia()) {
            throw new StokTidakCukupException(v.getSku(), jumlah, v.getStokTersedia());
        }
        k.muatItemLangsung(new ItemKeranjang("ITEM-" + varianId, b, v, jumlah, dipilih));
    }

    @Override
    public synchronized void hapusItemKeranjang(SesiPengguna sesi, String varianId) throws SoleDistrictException {
        pastikanSesi(sesi);
        muatKeranjang(sesi).hapusItem(varianId);
    }

    @Override
    public synchronized Wishlist muatWishlist(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        return wishlistByCustomer.computeIfAbsent(sesi.getAkun().getId(), Wishlist::new);
    }

    @Override
    public synchronized void tambahWishlist(SesiPengguna sesi, String barangId) throws SoleDistrictException {
        pastikanSesi(sesi);
        muatWishlist(sesi).tambah(barangId);
    }

    @Override
    public synchronized void hapusWishlist(SesiPengguna sesi, String barangId) throws SoleDistrictException {
        pastikanSesi(sesi);
        muatWishlist(sesi).hapus(barangId);
    }

    @Override
    public synchronized Transaksi checkoutAtomik(SesiPengguna sesi, String idempotencyKey,
                                                 String namaPenerima, String telepon, String alamat,
                                                 MetodePembayaran metode, String namaBankSimulasi,
                                                 String kodeVoucher, List<String> daftarVarianId)
            throws SoleDistrictException {
        pastikanSesi(sesi);
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new ValidasiException("idempotencyKey", "Idempotency key wajib diisi.");
        }
        String existingId = transaksiIdByIdempotency.get(idempotencyKey);
        if (existingId != null) {
            Transaksi lama = transaksiMap.get(existingId);
            if (lama != null && lama.getCustomerId().equals(sesi.getAkun().getId())) {
                return lama;
            }
        }
        if (daftarVarianId == null || daftarVarianId.isEmpty()) {
            throw new ValidasiException("daftarVarianId", "Pilih minimal satu item keranjang untuk checkout.");
        }

        Keranjang keranjang = muatKeranjang(sesi);
        List<ItemKeranjang> itemCheckout = new ArrayList<>();
        for (String vid : daftarVarianId) {
            ItemKeranjang item = keranjang.cariItemBerdasarkanVarian(vid)
                    .orElseThrow(() -> new ValidasiException("keranjang", "Item varian " + vid + " tidak ada di keranjang."));
            itemCheckout.add(item);
        }

        // Validasi ulang seluruh stok & produk SEBELUM mutasi (atomik!)
        LocalDate hariIni = LocalDate.now();
        long subtotalAsli = 0L;
        long diskonProduk = 0L;
        for (ItemKeranjang item : itemCheckout) {
            Barang b = barangMap.get(item.getBarang().getId());
            VarianBarang v = varianMap.get(item.getVarian().getId());
            if (b == null || !b.isAktif() || v == null || !v.isAktif()) {
                throw new ValidasiException("barang", "Produk " + item.getBarang().getNama() + " sudah tidak aktif.");
            }
            if (item.getJumlah() > v.getStokTersedia()) {
                throw new StokTidakCukupException(v.getSku(), item.getJumlah(), v.getStokTersedia());
            }
            long potongan = b.hitungNominalDiskonPada(hariIni);
            subtotalAsli += b.getHargaAsli() * item.getJumlah();
            diskonProduk += potongan * item.getJumlah();
        }

        long subtotalSetelahPromo = Math.max(0L, subtotalAsli - diskonProduk);
        long diskonVoucher = 0L;
        String kodeClean = kodeVoucher == null ? "" : kodeVoucher.trim().toUpperCase();
        if (!kodeClean.isEmpty()) {
            Voucher voucher = voucherMap.values().stream()
                    .filter(vc -> vc.getKode().equalsIgnoreCase(kodeClean))
                    .findFirst()
                    .orElseThrow(() -> new ValidasiException("kodeVoucher", "Kode voucher " + kodeClean + " tidak ditemukan."));
            diskonVoucher = voucher.validasiDanHitungPotongan(subtotalSetelahPromo, hariIni);
        }

        long ongkir = Transaksi.ONGKIR_STANDAR;
        long total = Math.max(0L, subtotalSetelahPromo - diskonVoucher) + ongkir;

        String trxId = "TRX-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        String nomorPesanan = "SD-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + "-" + trxId.substring(4, 10);

        // Reservasi stok atomik & buat snapshot detail
        List<DetailTransaksi> details = new ArrayList<>();
        for (ItemKeranjang item : itemCheckout) {
            Barang b = barangMap.get(item.getBarang().getId());
            VarianBarang v = varianMap.get(item.getVarian().getId());
            v.reservasi(item.getJumlah());
            long hargaAkhir = b.hitungHargaAkhirPada(hariIni);
            details.add(new DetailTransaksi(
                    "DET-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                    trxId, b.getId(), v.getId(), v.getSku(), b.getNama(),
                    b.getMerek().getNama(), b.getKategori().getNama(),
                    v.getUkuran(), v.getWarna(), b.getHargaAsli(), hargaAkhir, item.getJumlah()));
        }

        Pembayaran pembayaran = Pembayaran.buat("PAY-" + trxId.substring(4), metode, total, namaBankSimulasi);
        pembayaran.prosesPembayaran();

        Customer cust = sesi.getAkun() instanceof Customer ? (Customer) sesi.getAkun() : null;
        Transaksi trx = new Transaksi(
                trxId, nomorPesanan, idempotencyKey, sesi.getAkun().getId(), cust, details,
                LocalDateTime.now(), null, StatusTransaksi.MENUNGGU,
                namaPenerima, telepon, alamat, metode, pembayaran, kodeClean,
                subtotalAsli, diskonProduk, diskonVoucher, ongkir, total, "");

        transaksiMap.put(trxId, trx);
        transaksiIdByIdempotency.put(idempotencyKey, trxId);
        // Hapus HANYA item yang berhasil dipesan dari keranjang
        keranjang.hapusItemYangDipilih(daftarVarianId);
        return trx;
    }

    @Override
    public synchronized Invoice terimaTransaksiAtomik(SesiPengguna sesi, String transaksiId)
            throws SoleDistrictException {
        pastikanAdmin(sesi);
        Transaksi trx = transaksiMap.get(transaksiId);
        if (trx == null) {
            throw new EntitasTidakDitemukanException("Transaksi", transaksiId);
        }
        if (trx.getStatus() != StatusTransaksi.MENUNGGU) {
            throw new ValidasiException("status",
                    "Transaksi " + trx.getNomorPesanan() + " sudah berstatus " + trx.getStatus().getLabel() + ".");
        }

        // Validasi semua varian terlebih dahulu sebelum pengurangan stok fisik & reservasi
        for (DetailTransaksi d : trx.getDaftarDetail()) {
            VarianBarang v = varianMap.get(d.getVarianId());
            if (v == null || v.getStokFisik() < d.getJumlah() || v.getStokReservasi() < d.getJumlah()) {
                throw new ValidasiException("stok", "Invarian stok tidak konsisten untuk SKU " + d.getSkuSnapshot());
            }
        }
        for (DetailTransaksi d : trx.getDaftarDetail()) {
            varianMap.get(d.getVarianId()).konfirmasiPengurangan(d.getJumlah());
        }

        LocalDateTime now = LocalDateTime.now();
        trx.terima(now);

        Invoice invoice = new Invoice(
                "INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                "INV-" + trx.getNomorPesanan(), trx, trx.getPembayaran(), now);
        invoiceByTransaksi.put(trx.getId(), invoice);

        Akun pemilik = akunById.get(trx.getCustomerId());
        if (pemilik instanceof Customer) {
            ((Customer) pemilik).tambahInvoiceSelesai(invoice);
        }
        return invoice;
    }

    @Override
    public synchronized Transaksi tolakTransaksiAtomik(SesiPengguna sesi, String transaksiId, String alasan)
            throws SoleDistrictException {
        pastikanAdmin(sesi);
        Transaksi trx = transaksiMap.get(transaksiId);
        if (trx == null) {
            throw new EntitasTidakDitemukanException("Transaksi", transaksiId);
        }
        trx.tolak(alasan, LocalDateTime.now());
        for (DetailTransaksi d : trx.getDaftarDetail()) {
            VarianBarang v = varianMap.get(d.getVarianId());
            if (v != null && v.getStokReservasi() >= d.getJumlah()) {
                v.lepaskanReservasi(d.getJumlah());
            }
        }
        return trx;
    }

    @Override
    public synchronized List<Transaksi> muatTransaksiPelanggan(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        String uid = sesi.getAkun().getId();
        return transaksiMap.values().stream()
                .filter(t -> t.getCustomerId().equals(uid))
                .sorted(Comparator.comparing(Transaksi::getTanggalPesan).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public synchronized List<Transaksi> muatSemuaTransaksi(SesiPengguna sesi) throws SoleDistrictException {
        pastikanAdmin(sesi);
        return transaksiMap.values().stream()
                .sorted(Comparator.comparing(Transaksi::getTanggalPesan).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public synchronized List<Invoice> muatInvoicePelanggan(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        String uid = sesi.getAkun().getId();
        return invoiceByTransaksi.values().stream()
                .filter(inv -> inv.getTransaksi().getCustomerId().equals(uid))
                .sorted(Comparator.comparing(Invoice::getTanggalTerbit).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public synchronized Optional<Invoice> muatInvoiceBerdasarkanTransaksi(SesiPengguna sesi, String transaksiId)
            throws SoleDistrictException {
        pastikanSesi(sesi);
        Invoice inv = invoiceByTransaksi.get(transaksiId);
        if (inv == null) {
            return Optional.empty();
        }
        if (!sesi.isAdmin() && !inv.getTransaksi().getCustomerId().equals(sesi.getAkun().getId())) {
            throw new OtorisasiException("Anda tidak berwenang melihat invoice milik akun lain.");
        }
        return Optional.of(inv);
    }

    private static void pastikanSesi(SesiPengguna sesi) throws AutentikasiException {
        if (sesi == null || sesi.getAkun() == null) {
            throw new AutentikasiException("Sesi pengguna tidak valid.");
        }
    }

    private static void pastikanAdmin(SesiPengguna sesi) throws SoleDistrictException {
        pastikanSesi(sesi);
        if (!sesi.isAdmin()) {
            throw new OtorisasiException("Hanya admin yang berwenang melakukan tindakan ini.");
        }
    }
}
