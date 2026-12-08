package id.soledistrict.service;

import id.soledistrict.exception.SoleDistrictException;
import id.soledistrict.exception.StokTidakCukupException;
import id.soledistrict.exception.ValidasiException;
import id.soledistrict.model.Barang;
import id.soledistrict.model.Customer;
import id.soledistrict.model.Invoice;
import id.soledistrict.model.ItemKeranjang;
import id.soledistrict.model.Keranjang;
import id.soledistrict.model.MetodePembayaran;
import id.soledistrict.model.SesiPengguna;
import id.soledistrict.model.Transaksi;
import id.soledistrict.model.VarianBarang;
import id.soledistrict.model.Voucher;
import id.soledistrict.model.Wishlist;
import id.soledistrict.repository.PenyimpananData;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Layanan belanja pelanggan: wishlist, keranjang, pratinjau biaya checkout, checkout atomik,
 * riwayat pesanan, dan pengambilan invoice resmi.
 */
public class BelanjaService {

    /**
     * Ringkasan kalkulasi biaya sebelum pesanan dikonfirmasi, dihitung dalam integer rupiah.
     */
    public static class RingkasanCheckout {
        private final long subtotalAsli;
        private final long diskonProduk;
        private final long subtotalSetelahPromo;
        private final long diskonVoucher;
        private final long ongkir;
        private final long total;
        private final String kodeVoucherTerpakai;

        public RingkasanCheckout(long subtotalAsli, long diskonProduk, long subtotalSetelahPromo,
                                 long diskonVoucher, long ongkir, long total, String kodeVoucherTerpakai) {
            this.subtotalAsli = subtotalAsli;
            this.diskonProduk = diskonProduk;
            this.subtotalSetelahPromo = subtotalSetelahPromo;
            this.diskonVoucher = diskonVoucher;
            this.ongkir = ongkir;
            this.total = total;
            this.kodeVoucherTerpakai = kodeVoucherTerpakai;
        }

        public long getSubtotalAsli() {
            return subtotalAsli;
        }

        public long getDiskonProduk() {
            return diskonProduk;
        }

        public long getSubtotalSetelahPromo() {
            return subtotalSetelahPromo;
        }

        public long getDiskonVoucher() {
            return diskonVoucher;
        }

        public long getOngkir() {
            return ongkir;
        }

        public long getTotal() {
            return total;
        }

        public String getKodeVoucherTerpakai() {
            return kodeVoucherTerpakai;
        }
    }

    private final PenyimpananData penyimpanan;
    private final AuthService authService;

    public BelanjaService(PenyimpananData penyimpanan, AuthService authService) {
        this.penyimpanan = penyimpanan;
        this.authService = authService;
    }

    public Keranjang muatKeranjang() throws SoleDistrictException {
        SesiPengguna sesi = authService.getSesiAktif();
        Keranjang keranjang = penyimpanan.muatKeranjang(sesi);
        if (sesi.getAkun() instanceof Customer) {
            ((Customer) sesi.getAkun()).setKeranjang(keranjang);
        }
        return keranjang;
    }

    public Keranjang tambahKeKeranjang(Barang barang, VarianBarang varian, int jumlah)
            throws SoleDistrictException {
        SesiPengguna sesi = authService.getSesiAktif();
        Keranjang keranjang = muatKeranjang();
        keranjang.tambahItem(barang, varian, jumlah);
        ItemKeranjang item = keranjang.cariItemBerdasarkanVarian(varian.getId()).orElseThrow();
        penyimpanan.simpanItemKeranjang(sesi, barang.getId(), varian.getId(), item.getJumlah(), item.isDipilih());
        return keranjang;
    }

    public Keranjang ubahJumlahKeranjang(String varianId, int jumlahBaru) throws SoleDistrictException {
        SesiPengguna sesi = authService.getSesiAktif();
        Keranjang keranjang = muatKeranjang();
        keranjang.ubahJumlah(varianId, jumlahBaru);
        ItemKeranjang item = keranjang.cariItemBerdasarkanVarian(varianId).orElseThrow();
        penyimpanan.simpanItemKeranjang(sesi, item.getBarang().getId(), varianId, item.getJumlah(), item.isDipilih());
        return keranjang;
    }

    public Keranjang ubahPilihanKeranjang(String varianId, boolean dipilih) throws SoleDistrictException {
        SesiPengguna sesi = authService.getSesiAktif();
        Keranjang keranjang = muatKeranjang();
        keranjang.setDipilih(varianId, dipilih);
        ItemKeranjang item = keranjang.cariItemBerdasarkanVarian(varianId).orElse(null);
        if (item != null) {
            penyimpanan.simpanItemKeranjang(sesi, item.getBarang().getId(), varianId, item.getJumlah(), dipilih);
        }
        return keranjang;
    }

    public Keranjang hapusDariKeranjang(String varianId) throws SoleDistrictException {
        SesiPengguna sesi = authService.getSesiAktif();
        penyimpanan.hapusItemKeranjang(sesi, varianId);
        return muatKeranjang();
    }

    public Wishlist muatWishlist() throws SoleDistrictException {
        SesiPengguna sesi = authService.getSesiAktif();
        Wishlist wishlist = penyimpanan.muatWishlist(sesi);
        if (sesi.getAkun() instanceof Customer) {
            ((Customer) sesi.getAkun()).setWishlist(wishlist);
        }
        return wishlist;
    }

    public boolean toggleWishlist(String barangId) throws SoleDistrictException {
        SesiPengguna sesi = authService.getSesiAktif();
        Wishlist wishlist = muatWishlist();
        if (wishlist.mengandung(barangId)) {
            penyimpanan.hapusWishlist(sesi, barangId);
            wishlist.hapus(barangId);
            return false;
        } else {
            penyimpanan.tambahWishlist(sesi, barangId);
            wishlist.tambah(barangId);
            return true;
        }
    }

    /**
     * Menghitung ringkasan harga checkout termasuk diskon produk, validasi voucher, dan ongkir tetap Rp20.000.
     *
     * @param keranjang keranjang aktif pelanggan
     * @param kodeVoucher kode voucher opsional
     * @return ringkasan biaya dalam integer rupiah
     * @throws SoleDistrictException jika item kosong, stok kurang, atau voucher tidak valid
     */
    public RingkasanCheckout hitungRingkasanCheckout(Keranjang keranjang, String kodeVoucher)
            throws SoleDistrictException {
        List<ItemKeranjang> dipilih = keranjang.getItemDipilih();
        if (dipilih.isEmpty()) {
            throw new ValidasiException("keranjang", "Pilih minimal satu item di keranjang untuk checkout.");
        }
        for (ItemKeranjang item : dipilih) {
            if (item.getJumlah() > item.getVarian().getStokTersedia()) {
                throw new StokTidakCukupException(
                        item.getVarian().getSku(), item.getJumlah(), item.getVarian().getStokTersedia());
            }
        }

        long subtotalAsli = keranjang.hitungSubtotalAsliDipilih();
        long diskonProduk = keranjang.hitungDiskonProdukDipilih();
        long subtotalSetelahPromo = Math.max(0L, subtotalAsli - diskonProduk);

        long diskonVoucher = 0L;
        String kodeTerpakai = "";
        if (kodeVoucher != null && !kodeVoucher.isBlank()) {
            String kodeClean = kodeVoucher.trim().toUpperCase();
            List<Voucher> daftarVoucher = penyimpanan.muatSemuaVoucher(authService.getSesiAktif());
            Voucher voucher = daftarVoucher.stream()
                    .filter(v -> v.getKode().equalsIgnoreCase(kodeClean))
                    .findFirst()
                    .orElseThrow(() -> new ValidasiException("kodeVoucher",
                            "Kode voucher '" + kodeClean + "' tidak ditemukan."));
            diskonVoucher = voucher.validasiDanHitungPotongan(subtotalSetelahPromo, LocalDate.now());
            kodeTerpakai = voucher.getKode();
        }

        long ongkir = Transaksi.ONGKIR_STANDAR;
        long total = Math.max(0L, subtotalSetelahPromo - diskonVoucher) + ongkir;
        return new RingkasanCheckout(
                subtotalAsli, diskonProduk, subtotalSetelahPromo, diskonVoucher, ongkir, total, kodeTerpakai);
    }

    /**
     * Mengirim checkout secara atomik ke Supabase/repositori memakai idempotency key unik.
     */
    public Transaksi buatPesanan(String idempotencyKey, String namaPenerima, String telepon, String alamat,
                                 MetodePembayaran metode, String bankSimulasi, String kodeVoucher,
                                 List<ItemKeranjang> itemDipilih) throws SoleDistrictException {
        SesiPengguna sesi = authService.getSesiAktif();
        if (itemDipilih == null || itemDipilih.isEmpty()) {
            throw new ValidasiException("keranjang", "Tidak ada item yang dipilih untuk dipesan.");
        }
        if (namaPenerima == null || namaPenerima.trim().length() < 2) {
            throw new ValidasiException("namaPenerima", "Nama penerima wajib diisi minimal 2 karakter.");
        }
        if (telepon == null || telepon.trim().length() < 8) {
            throw new ValidasiException("telepon", "Nomor telepon penerima minimal 8 digit.");
        }
        if (alamat == null || alamat.trim().length() < 10) {
            throw new ValidasiException("alamat", "Alamat pengiriman wajib diisi lengkap minimal 10 karakter.");
        }
        if (metode == null) {
            throw new ValidasiException("metodePembayaran", "Pilih metode pembayaran terlebih dahulu.");
        }

        String key = (idempotencyKey == null || idempotencyKey.isBlank())
                ? UUID.randomUUID().toString()
                : idempotencyKey.trim();

        List<String> varianIds = itemDipilih.stream()
                .map(i -> i.getVarian().getId())
                .collect(Collectors.toList());

        return penyimpanan.checkoutAtomik(
                sesi, key, namaPenerima.trim(), telepon.trim(), alamat.trim(),
                metode, bankSimulasi, kodeVoucher, varianIds);
    }

    public List<Transaksi> muatPesananSaya() throws SoleDistrictException {
        return penyimpanan.muatTransaksiPelanggan(authService.getSesiAktif());
    }

    public List<Invoice> muatRiwayatInvoice() throws SoleDistrictException {
        SesiPengguna sesi = authService.getSesiAktif();
        List<Invoice> daftar = penyimpanan.muatInvoicePelanggan(sesi);
        if (sesi.getAkun() instanceof Customer) {
            ((Customer) sesi.getAkun()).setInvoiceSelesai(daftar);
        }
        return daftar;
    }

    public Optional<Invoice> muatInvoiceUntukTransaksi(String transaksiId) throws SoleDistrictException {
        return penyimpanan.muatInvoiceBerdasarkanTransaksi(authService.getSesiAktif(), transaksiId);
    }
}
