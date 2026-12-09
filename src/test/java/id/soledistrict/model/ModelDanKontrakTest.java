package id.soledistrict.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import id.soledistrict.exception.StokTidakCukupException;
import id.soledistrict.exception.ValidasiException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Pengujian unit Modul 1 untuk model domain, enkapsulasi, polimorfisme, state machine, dan exception.
 */
class ModelDanKontrakTest {

    @Test
    void varianMenjagaInvarianStokFisikDanReservasi() throws Exception {
        VarianBarang varian = new VarianBarang(
                "VAR-01", "SD001", "SD001-BW-42", 42, "Hitam Putih", 10, 0, true);

        assertEquals(10, varian.getStokTersedia());

        varian.reservasi(2);
        assertEquals(10, varian.getStokFisik());
        assertEquals(2, varian.getStokReservasi());
        assertEquals(8, varian.getStokTersedia());

        assertThrows(ValidasiException.class, () -> varian.sesuaikanStokFisik(1));
        assertThrows(StokTidakCukupException.class, () -> varian.reservasi(9));

        varian.konfirmasiPengurangan(2);
        assertEquals(8, varian.getStokFisik());
        assertEquals(0, varian.getStokReservasi());
        assertEquals(8, varian.getStokTersedia());

        varian.reservasi(3);
        varian.lepaskanReservasi(3);
        assertEquals(8, varian.getStokFisik());
        assertEquals(0, varian.getStokReservasi());
        assertEquals(8, varian.getStokTersedia());
    }

    @Test
    void keranjangMemvalidasiJumlahGabunganTerhadapStokTersedia() throws Exception {
        Merek nike = new Merek("MRK01", "Nike", "Amerika Serikat");
        Kategori sneakers = new Kategori("KAT01", "Sneakers", "Sepatu gaya harian");
        Barang dunk = new Barang("SD001", "Nike Dunk Low", nike, sneakers, 1_850_000L,
                "Kulit sintetis", "Siluet klasik low-top", "images/products/SD001.png", true, LocalDate.of(2026, 12, 1));
        VarianBarang v42 = new VarianBarang("VAR-01", "SD001", "SD001-BW-42", 42, "Panda", 4, 1, true);
        dunk.tambahVarian(v42);

        Keranjang keranjang = new Keranjang("CART-1", "CUST-1");
        keranjang.tambahItem(dunk, v42, 2);
        keranjang.tambahItem(dunk, v42, 1);
        assertEquals(3, keranjang.getTotalJumlahItem());

        assertThrows(StokTidakCukupException.class, () -> keranjang.tambahItem(dunk, v42, 1));
    }

    @Test
    void promoDanVoucherMenghitungRupiahIntegerDenganBenar() throws Exception {
        Merek adidas = new Merek("MRK02", "Adidas", "Jerman");
        Kategori running = new Kategori("KAT02", "Running", "Sepatu lari");
        Barang ub = new Barang("SD007", "Adidas Ultraboost", adidas, running, 2_500_000L,
                "Primeknit", "Bantalan responsif", "", true, LocalDate.of(2026, 12, 1));

        Promo promo = new Promo("PRM01", "SD007", "Diskon Akhir Tahun", TipeDiskon.PERSEN,
                20, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), true);
        ub.setPromoAktif(promo);

        LocalDate tgl = LocalDate.of(2026, 12, 7);
        assertEquals(500_000L, ub.hitungNominalDiskonPada(tgl));
        assertEquals(2_000_000L, ub.hitungHargaAkhirPada(tgl));

        Voucher voucher = new Voucher("VCR01", "SOLE15", "Hemat 15%", TipeDiskon.PERSEN,
                15, 1_000_000L, 250_000L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), true);

        // 15% dari 2.000.000 = 300.000, tetapi dibatasi maksimum 250.000
        assertEquals(250_000L, voucher.validasiDanHitungPotongan(2_000_000L, tgl));

        // Gagal jika di bawah minimum pembelian
        assertThrows(ValidasiException.class, () -> voucher.validasiDanHitungPotongan(500_000L, tgl));

        // Gagal jika kedaluwarsa
        assertThrows(ValidasiException.class,
                () -> voucher.validasiDanHitungPotongan(2_000_000L, LocalDate.of(2027, 1, 1)));
    }

    @Test
    void polimorfismePembayaranDanAturanCodSertaTransaksiStateMachine() throws Exception {
        Customer cust = new Customer("u-1", "budi_s", "budi@example.com", "Budi Santoso", "081234567890", "Jl. Sudirman 1");
        DetailTransaksi detail = new DetailTransaksi(
                "DET-1", "TRX-1", "SD001", "VAR-01", "SD001-BW-42",
                "Nike Dunk Low", "Nike", "Sneakers", 42, "Panda",
                1_850_000L, 1_850_000L, 1);

        Pembayaran qris = Pembayaran.buat("PAY-1", MetodePembayaran.QRIS, 1_870_000L, null);
        Pembayaran bank = Pembayaran.buat("PAY-2", MetodePembayaran.BANK, 1_870_000L, "Mandiri VA (Simulasi)");
        Pembayaran cod = Pembayaran.buat("PAY-3", MetodePembayaran.COD, 1_870_000L, null);

        assertTrue(qris.prosesPembayaran().contains("QRIS"));
        assertTrue(bank.prosesPembayaran().contains("VA-SD-"));
        assertTrue(cod.prosesPembayaran().contains("COD"));
        assertTrue(qris.isLunasOtomatisSaatDiterima());
        assertTrue(bank.isLunasOtomatisSaatDiterima());
        assertFalse(cod.isLunasOtomatisSaatDiterima());

        Transaksi trx = new Transaksi("TRX-1", "SD-20261207-0001", "IDEM-1", cust.getId(), cust,
                List.of(detail), LocalDateTime.now(), null, StatusTransaksi.MENUNGGU,
                cust.getNama(), cust.getTelepon(), cust.getAlamat(),
                MetodePembayaran.COD, cod, "", 1_850_000L, 0L, 0L, Transaksi.ONGKIR_STANDAR, 1_870_000L, "");

        // Invoice tidak boleh diterbitkan sebelum transaksi diterima
        assertThrows(ValidasiException.class,
                () -> new Invoice("INV-1", "INV-SD-0001", trx, cod, LocalDateTime.now()));

        // Terima transaksi berhasil sekali, aksi ganda ditolak
        trx.terima(LocalDateTime.now());
        assertEquals(StatusTransaksi.DITERIMA, trx.getStatus());
        assertThrows(ValidasiException.class, () -> trx.terima(LocalDateTime.now()));
        assertThrows(ValidasiException.class, () -> trx.tolak("Sudah diterima", LocalDateTime.now()));

        Invoice inv = new Invoice("INV-1", "INV-SD-0001", trx, cod, LocalDateTime.now());
        assertTrue(inv.getStatusPembayaranTampilan().contains("COD"));
        cust.tambahInvoiceSelesai(inv);
        assertEquals(1, cust.getInvoiceSelesai().size());
        assertEquals(1, cust.getTransaksiSelesai().size());
    }

    @Test
    void penolakanTransaksiWajibAlasan() throws Exception {
        Customer cust = new Customer("u-2", "sari_w", "sari@example.com", "Sari Wijaya", "081234567891", "Jl. Merdeka 2");
        DetailTransaksi detail = new DetailTransaksi(
                "DET-2", "TRX-2", "SD002", "VAR-02", "SD002-GR-41",
                "New Balance 550", "New Balance", "Sneakers", 41, "Putih Hijau",
                2_100_000L, 2_100_000L, 1);
        Pembayaran qris = Pembayaran.buat("PAY-4", MetodePembayaran.QRIS, 2_120_000L, null);
        Transaksi trx = new Transaksi("TRX-2", "SD-20261207-0002", "IDEM-2", cust.getId(), cust,
                List.of(detail), LocalDateTime.now(), null, StatusTransaksi.MENUNGGU,
                cust.getNama(), cust.getTelepon(), cust.getAlamat(),
                MetodePembayaran.QRIS, qris, "", 2_100_000L, 0L, 0L, Transaksi.ONGKIR_STANDAR, 2_120_000L, "");

        assertThrows(ValidasiException.class, () -> trx.tolak("   ", LocalDateTime.now()));
        trx.tolak("Alamat pengiriman di luar jangkauan", LocalDateTime.now());
        assertEquals(StatusTransaksi.DITOLAK, trx.getStatus());
        assertEquals("Alamat pengiriman di luar jangkauan", trx.getAlasanPenolakan());
    }

    @Test
    void listBarangFilterDanUrutkanDenganBenar() throws Exception {
        Merek nike = new Merek("MRK01", "Nike", "AS");
        Merek vans = new Merek("MRK03", "Vans", "AS");
        Kategori sneakers = new Kategori("KAT01", "Sneakers", "");
        Kategori casual = new Kategori("KAT03", "Casual", "");

        Barang b1 = new Barang("SD001", "Nike Dunk Low", nike, sneakers, 1_850_000L,
                "Kulit", "Desc", "", true, LocalDate.of(2026, 12, 1));
        b1.tambahVarian(new VarianBarang("V1", "SD001", "SD001-42", 42, "Hitam", 5, 0, true));

        Barang b2 = new Barang("SD011", "Vans Old Skool", vans, casual, 1_100_000L,
                "Kanvas", "Desc", "", true, LocalDate.of(2026, 12, 5));
        b2.tambahVarian(new VarianBarang("V2", "SD011", "SD011-41", 41, "Hitam", 8, 0, true));

        ListBarang katalog = new ListBarang(List.of(b1, b2));
        List<Barang> termurah = katalog.cariDanFilter(null, null, null, null, null, null, null,
                false, UrutanKatalog.TERMURAH, Map.of("SD001", 10, "SD011", 3));
        assertEquals("SD011", termurah.get(0).getId());

        List<Barang> terlaris = katalog.cariDanFilter(null, null, null, null, null, null, null,
                false, UrutanKatalog.TERLARIS, Map.of("SD001", 10, "SD011", 3));
        assertEquals("SD001", terlaris.get(0).getId());

        List<Barang> filterUkuran = katalog.cariDanFilter(null, null, null, 42, null, null, null,
                false, UrutanKatalog.TERBARU, Map.of());
        assertEquals(1, filterUkuran.size());
        assertEquals("SD001", filterUkuran.get(0).getId());
    }
}
