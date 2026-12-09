# Entity-Relationship Diagram (ERD) — Supabase PostgreSQL

Skema database normalisasi **SOLEDISTRICT.** terdiri dari 14 tabel dengan Row Level Security (RLS) aktif pada seluruh tabel dan fungsi PostgreSQL RPC atomik untuk operasi transaksi & stok.

```mermaid
erDiagram
    AUTH_USERS ||--|| AKUN : "id (UUID)"
    AKUN ||--|| KERANJANG : "1:1 customer_id"
    AKUN ||--o{ WISHLIST : "1:N customer_id"
    AKUN ||--o{ TRANSAKSI : "1:N customer_id"

    KATEGORI ||--o{ BARANG : "1:N kategori_id"
    MEREK ||--o{ BARANG : "1:N merek_id"
    BARANG ||--o{ VARIAN_BARANG : "1:N barang_id"
    BARANG ||--o{ PROMO : "1:N barang_id"
    BARANG ||--o{ WISHLIST : "1:N barang_id"

    KERANJANG ||--o{ DETAIL_KERANJANG : "1:N keranjang_id"
    VARIAN_BARANG ||--o{ DETAIL_KERANJANG : "1:N varian_id"

    VOUCHER |o--o{ TRANSAKSI : "0..1 voucher_id"
    TRANSAKSI ||--|{ DETAIL_TRANSAKSI : "1:N transaksi_id"
    VARIAN_BARANG ||--o{ DETAIL_TRANSAKSI : "1:N varian_id"
    TRANSAKSI ||--|| PEMBAYARAN : "1:1 transaksi_id"
    TRANSAKSI ||--o| INVOICE : "1:0..1 transaksi_id"
    PEMBAYARAN ||--o| INVOICE : "1:0..1 pembayaran_id"
```

## Ringkasan 14 Tabel (`supabase/migrations/001_schema.sql`)

| Tabel | Primary Key | Keterangan Utama |
|---|---|---|
| `akun` | `id` (UUID FK `auth.users`) | Profil pengguna (`username` unik, `email` unik, `role`: `CUSTOMER`/`ADMIN`, tanpa password/hash lokal). |
| `kategori` | `id` (TEXT) | 6 kategori awal (`KAT01`–`KAT06`), unik pada `nama`. |
| `merek` | `id` (TEXT) | 16 merek awal (`MRK01`–`MRK16`), unik pada `nama`. |
| `barang` | `id` (TEXT) | 24 produk awal (`SD001`–`SD024`), harga integer `BIGINT` Rupiah. |
| `varian_barang` | `id` (TEXT) | SKU unik, `(barang_id, warna, ukuran)` unik, constraint `stok_reservasi <= stok_fisik`. |
| `promo` | `id` (TEXT) | Diskon produk (`PERSEN` max 90% / `NOMINAL`) dengan rentang tanggal. |
| `voucher` | `id` (TEXT) | Kode voucher unik huruf kapital, minimum pembelian, batas potongan opsional. |
| `keranjang` | `id` (TEXT) | Relasi 1:1 per pelanggan. |
| `detail_keranjang` | `id` (TEXT) | Item keranjang unik per `(keranjang_id, varian_id)` dan status pilih checkout. |
| `wishlist` | `(customer_id, barang_id)` | Produk favorit per pelanggan. |
| `transaksi` | `id` (TEXT) | Header pesanan dengan `idempotency_key` unik, snapshot penerima/alamat, dan status `MENUNGGU`/`DITERIMA`/`DITOLAK`. |
| `detail_transaksi` | `id` (TEXT) | Snapshot permanen SKU, nama, merek, kategori, varian, dan harga saat checkout. |
| `pembayaran` | `id` (TEXT) | Simulasi `QRIS`, `BANK`, `COD` (1:1 transaksi). |
| `invoice` | `id` (TEXT) | Terbit otomatis 1 kali (`UNIQUE transaksi_id`) saat admin menerima transaksi. |
