# Class Diagram SOLEDISTRICT.

Dokumen ini memuat dua bagian: transkripsi diagram kelas minimum dari soal resmi UAS PBO (`Projek UAS PBO A (Praktikum)-1.pdf`, halaman 2) dan diagram kelas pengembangan penuh yang diimplementasikan di proyek SoleDistrict.

## 1. Syarat Minimum Diagram Kelas Resmi (Halaman 2 Soal)

- `Main` (`+ akun : Akun`, `+ driverAkun : Driver`, `+ login() : void`) -> `Akun`, `Driver`
- `Akun` (`+ id : String`) <|-- `Customer`, `Admin`
- `Customer` (`+ keranjang : Keranjang`, `+ invoiceSelesai : ArrayList<Invoice>`)
- `Admin`
- `<<abstract>> Driver` <|-- `CustomerDriver`, `AdminDriver`
- `AdminDriver` (`+ akun : Admin`, `+ listBarang : ListBarang`, `+ listTransaksi : ArrayList<Transaksi>`)
- `CustomerDriver` (`+ akun : Customer`, `+ transaksi : Transaksi`, `+ barang : ListBarang`)
- `ListBarang` (`barang : ArrayList<Barang>`) o-- `Barang`
- `Keranjang` (`+ barang : ArrayList<Barang>`)
- `Transaksi` (`+ akun : Customer`, `+ barang : ArrayList<Barang>`)
- `Invoice` (`+ transaksi : Transaksi`, `+ pembayaran : Pembayaran`)
- `<<abstract>> Pembayaran` (`+ id : String`) <|-- `QRIS`, `Bank`, `COD`

## 2. Resolusi Perbedaan Kecil antara Halaman 1, Halaman 2, dan Kebutuhan Supabase

| Topik | Sumber Resmi | Keputusan Implementasi |
|---|---|---|
| Nama koleksi riwayat pelanggan | Halaman 1 menyebut `transaksiSelesai`, diagram halaman 2 menyebut `invoiceSelesai : ArrayList<Invoice>`. | `Customer` menyimpan `invoiceSelesai` dan menyediakan `getInvoiceSelesai()` serta alias `getTransaksiSelesai()`. |
| Item keranjang dan transaksi | Diagram minimum memakai `ArrayList<Barang>`. Spesifikasi SoleDistrict memakai varian ukuran/warna, jumlah, dan snapshot harga. | `Keranjang` menyimpan `List<ItemKeranjang>` (plus `getBarang()` untuk kompatibilitas) dan `Transaksi` menyimpan `List<DetailTransaksi>` sebagai snapshot permanen. |
| Identitas login | Supabase Auth membutuhkan email/password agar tidak membuka daftar email publik dari username. | Login menggunakan email dan password melalui Supabase Auth; `username` tetap disimpan unik di tabel `akun` dan atribut `Akun`. |

## 3. Diagram Kelas Pengembangan SoleDistrict

```mermaid
classDiagram
    class Main {
        +Akun akun
        +Driver driverAkun
        +login(email, password) void
    }
    class Akun {
        <<abstract>>
        -String id
        -String username
        -String email
        -String nama
        -String telepon
        -String alamat
        +getRole()* RoleAkun
    }
    class Customer {
        -Keranjang keranjang
        -Wishlist wishlist
        -ArrayList~Invoice~ invoiceSelesai
        +getInvoiceSelesai() ArrayList~Invoice~
        +getTransaksiSelesai() List~Invoice~
    }
    class Admin {
        -String jabatan
    }
    class Driver {
        <<abstract>>
        +tampilkanMenu()* void
        +logout() void
    }
    class CustomerDriver {
        -Customer akun
        -ListBarang barang
        -Transaksi transaksi
        +lihatBarang() List~Barang~
        +tambahKeranjang() void
        +checkout() Transaksi
        +lihatRiwayat() List~Invoice~
    }
    class AdminDriver {
        -Admin akun
        -ListBarang listBarang
        -ArrayList~Transaksi~ listTransaksi
        +tambahBarang() Barang
        +editBarang() Barang
        +hapusBarang() void
        +lihatTransaksi() List~Transaksi~
        +terimaTransaksi() Invoice
        +tolakTransaksi() Transaksi
    }
    class DapatDihitungDiskon {
        <<interface>>
        +getHargaAsli() long
        +hitungNominalDiskon() long
        +hitungHargaAkhir() long
    }
    class Repositori~T,ID~ {
        <<interface>>
        +cariSemua() List~T~
        +cariBerdasarkanId(ID) Optional~T~
        +simpan(T) T
        +hapus(ID) void
    }
    class PencetakInvoice {
        <<interface>>
        +buatTeksPreview(Invoice) String
        +cetak(Invoice) boolean
    }
    class Pembayaran {
        <<abstract>>
        -String id
        -long nominal
        +getMetode()* MetodePembayaran
        +prosesPembayaran()* String
        +isLunasOtomatisSaatDiterima()* boolean
    }
    class QRIS
    class Bank
    class COD
    class ListBarang {
        -ArrayList~Barang~ barang
        +cariDanFilter() List~Barang~
    }
    class Barang {
        -String id
        -String nama
        -long harga
        -ArrayList~VarianBarang~ daftarVarian
    }
    class VarianBarang {
        -String id
        -String sku
        -int ukuran
        -String warna
        -int stokFisik
        -int stokReservasi
        +getStokTersedia() int
    }
    class Keranjang {
        -ArrayList~ItemKeranjang~ daftarItem
    }
    class ItemKeranjang
    class Wishlist
    class Transaksi {
        -StatusTransaksi status
        -ArrayList~DetailTransaksi~ daftarDetail
        +terima() void
        +tolak() void
    }
    class DetailTransaksi
    class Invoice {
        -String nomorInvoice
        -Transaksi transaksi
        -Pembayaran pembayaran
    }
    class Kategori
    class Merek
    class Promo
    class Voucher
    class StatusTransaksi {
        <<enumeration>>
        MENUNGGU
        DITERIMA
        DITOLAK
    }

    Akun <|-- Customer
    Akun <|-- Admin
    Driver <|-- CustomerDriver
    Driver <|-- AdminDriver
    Pembayaran <|-- QRIS
    Pembayaran <|-- Bank
    Pembayaran <|-- COD
    DapatDihitungDiskon <|.. Barang
    Main --> Akun
    Main --> Driver
    CustomerDriver --> Customer
    CustomerDriver --> ListBarang
    CustomerDriver --> Transaksi
    AdminDriver --> Admin
    AdminDriver --> ListBarang
    AdminDriver --> Transaksi
    Customer *-- Keranjang
    Customer *-- Wishlist
    Customer --> Invoice : invoiceSelesai
    ListBarang o-- Barang
    Barang *-- VarianBarang
    Barang --> Kategori
    Barang --> Merek
    Barang --> Promo
    Keranjang *-- ItemKeranjang
    ItemKeranjang --> VarianBarang
    Wishlist --> Barang
    Transaksi --> Customer
    Transaksi *-- DetailTransaksi
    DetailTransaksi --> VarianBarang
    Transaksi --> StatusTransaksi
    Transaksi --> Voucher
    Invoice --> Transaksi
    Invoice --> Pembayaran
```
