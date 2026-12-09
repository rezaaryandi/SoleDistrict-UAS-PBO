package id.soledistrict.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import id.soledistrict.driver.AdminDriver;
import id.soledistrict.driver.AplikasiKonteks;
import id.soledistrict.driver.CustomerDriver;
import id.soledistrict.exception.ValidasiException;
import id.soledistrict.model.Admin;
import id.soledistrict.model.Barang;
import id.soledistrict.model.Customer;
import id.soledistrict.model.Invoice;
import id.soledistrict.model.Keranjang;
import id.soledistrict.model.LaporanPenjualan;
import id.soledistrict.model.MetodePembayaran;
import id.soledistrict.model.Notifikasi;
import id.soledistrict.model.RoleAkun;
import id.soledistrict.model.SesiPengguna;
import id.soledistrict.model.StatusTransaksi;
import id.soledistrict.model.Transaksi;
import id.soledistrict.model.UrutanKatalog;
import id.soledistrict.model.VarianBarang;
import id.soledistrict.repository.InMemoryPenyimpananData;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Pengujian unit Modul 3 untuk seluruh alur layanan bisnis dan controller CustomerDriver serta AdminDriver.
 */
class ServiceDanDriverTest {

    @Test
    void registrasiPelangganSelaluMenghasilkanCustomerDanValidasiKonfirmasi() throws Exception {
        AplikasiKonteks ctx = new AplikasiKonteks(new InMemoryPenyimpananData(), false, "test");
        AuthService auth = ctx.getAuthService();

        assertThrows(ValidasiException.class, () -> auth.registerPelanggan(
                "Dina Putri", "dina_p", "dina@example.com", "081234567899",
                "Jl. Banda Aceh 10", "rahasia123", "berbeda123"));

        SesiPengguna sesi = auth.registerPelanggan(
                "Dina Putri", "dina_p", "dina@example.com", "081234567899",
                "Jl. Banda Aceh 10", "rahasia123", "rahasia123");

        assertEquals(RoleAkun.CUSTOMER, sesi.getAkun().getRole());
        assertTrue(sesi.getAkun() instanceof Customer);

        CustomerDriver driver = new CustomerDriver(ctx, (Customer) sesi.getAkun());
        driver.perbaruiProfil("Dina Putri Utama", "081299998888", "Jl. Darussalam No. 7");
        assertEquals("Dina Putri Utama", driver.getAkun().getNama());
    }

    @Test
    void alurEndToEndBelanjaPelangganTerimaAdminSnapshotRiwayatDanLaporanAktual() throws Exception {
        InMemoryPenyimpananData repo = new InMemoryPenyimpananData();
        AplikasiKonteks ctx = new AplikasiKonteks(repo, false, "test");

        // 1. Pelanggan login dan belanja
        SesiPengguna sesiCust = ctx.getAuthService().login("pelanggan@soledistrict.test", "pelanggan1234");
        CustomerDriver custDriver = new CustomerDriver(ctx, (Customer) sesiCust.getAkun());

        List<Barang> semua = custDriver.lihatBarang();
        assertEquals(24, semua.size());

        // Wishlist toggle
        assertTrue(custDriver.toggleWishlist("SD001"));
        assertTrue(custDriver.lihatWishlist().mengandung("SD001"));

        // Tambah 2 produk ke keranjang: SD001 (dipilih) dan SD002 (tidak dipilih saat checkout)
        Barang dunk = custDriver.getBarang().cariBerdasarkanId("SD001").orElseThrow();
        VarianBarang dunk40 = dunk.cariVarianBerdasarkanId("VAR001").orElseThrow();
        Barang nb550 = custDriver.getBarang().cariBerdasarkanId("SD002").orElseThrow();
        VarianBarang nb40 = nb550.cariVarianBerdasarkanId("VAR006").orElseThrow();

        custDriver.tambahKeranjang(dunk, dunk40, 2);
        custDriver.tambahKeranjang(nb550, nb40, 1);
        custDriver.ubahPilihanKeranjang("VAR006", false);

        BelanjaService.RingkasanCheckout ringkasan = custDriver.pratinjauCheckout("SOLE10");
        assertTrue(ringkasan.getDiskonProduk() > 0, "SD001 memiliki promo aktif 10%");
        assertTrue(ringkasan.getDiskonVoucher() > 0, "Voucher SOLE10 harus memotong subtotal setelah promo");
        assertEquals(Transaksi.ONGKIR_STANDAR, ringkasan.getOngkir());

        Keranjang sebelumCheckout = custDriver.lihatKeranjang();
        Transaksi trx = custDriver.checkout("IDEM-E2E-1", "Nadia Kusuma", "081234567890",
                "Jl. Teuku Umar No. 45, Banda Aceh", MetodePembayaran.BANK, "BCA VA (Simulasi)",
                "SOLE10", sebelumCheckout.getItemDipilih());

        assertEquals(StatusTransaksi.MENUNGGU, trx.getStatus());
        // Item VAR006 yang tidak dipilih harus tetap ada di keranjang!
        Keranjang sesudahCheckout = custDriver.lihatKeranjang();
        assertEquals(1, sesudahCheckout.getDaftarItem().size());
        assertEquals("VAR006", sesudahCheckout.getDaftarItem().get(0).getVarian().getId());

        // 2. Admin login, cek notifikasi, terima transaksi, lalu ubah harga & nonaktifkan SD001
        ctx.getAuthService().logout();
        SesiPengguna sesiAdmin = ctx.getAuthService().login("admin@soledistrict.test", "admin1234");
        AdminDriver adminDriver = new AdminDriver(ctx, (Admin) sesiAdmin.getAkun());
        adminDriver.segarkanSemuaData();

        List<Notifikasi> notifs = adminDriver.lihatNotifikasi();
        assertTrue(notifs.stream().anyMatch(n -> n.getTipe() == Notifikasi.Tipe.TRANSAKSI_MENUNGGU));
        assertTrue(notifs.stream().anyMatch(n -> n.getTipe() == Notifikasi.Tipe.STOK_HABIS));
        assertTrue(notifs.stream().anyMatch(n -> n.getTipe() == Notifikasi.Tipe.STOK_MENIPIS));

        // Tidak boleh menghapus kategori yang masih dipakai produk
        assertThrows(ValidasiException.class, () -> adminDriver.hapusKategori("KAT01"));

        Invoice invoice = adminDriver.terimaTransaksi(trx.getId());
        String preview = adminDriver.buatPreviewInvoice(invoice);
        assertTrue(preview.contains("SOLEDISTRICT."));
        assertTrue(preview.contains(invoice.getNomorInvoice()));
        assertTrue(preview.contains("Nike Dunk Low"));

        // Laporan penjualan hanya menghitung transaksi DITERIMA
        LaporanPenjualan laporan = adminDriver.lihatLaporan(LocalDate.now().minusDays(6), LocalDate.now());
        assertEquals(1, laporan.getJumlahTransaksiDiterima());
        assertEquals(2, laporan.getTotalUnitTerjual());
        assertEquals(trx.getTotal(), laporan.getTotalNilaiTransaksiDiterima());
        assertEquals("SD001", laporan.getRankingProduk().get(0).getBarangId());

        // Admin mengubah harga dan menonaktifkan SD001 — snapshot riwayat transaksi pelanggan tetap utuh!
        long hargaLama = dunk.getHargaAsli();
        dunk.setHarga(3_500_000L);
        adminDriver.editBarang(dunk);
        adminDriver.hapusBarang("SD001"); // Karena pernah dipesan, harus dinonaktifkan, bukan dihapus paksa

        Barang dunkSetelahNonaktif = adminDriver.getListBarang().cariBerdasarkanId("SD001").orElseThrow();
        assertFalse(dunkSetelahNonaktif.isAktif());

        // 3. Pelanggan login ulang, cek riwayat invoice tetap memakai harga snapshot asli!
        ctx.getAuthService().logout();
        SesiPengguna sesiCust2 = ctx.getAuthService().login("pelanggan@soledistrict.test", "pelanggan1234");
        CustomerDriver custDriver2 = new CustomerDriver(ctx, (Customer) sesiCust2.getAkun());
        List<Invoice> riwayat = custDriver2.lihatRiwayat();
        assertEquals(1, riwayat.size());
        assertEquals(hargaLama, riwayat.get(0).getTransaksi().getDaftarDetail().get(0).getHargaAsliSnapshot());

        // Filter produk aktif tidak menampilkan SD001 yang sudah dinonaktifkan
        List<Barang> katalogAktif = custDriver2.cariDanFilterBarang("Dunk", null, null, null, null,
                null, null, false, UrutanKatalog.TERBARU);
        assertTrue(katalogAktif.isEmpty());
    }
}
