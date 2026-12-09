# SOLEDISTRICT. — Aplikasi Desktop E-Commerce Sepatu (UAS Praktikum PBO)

**SOLEDISTRICT.** adalah aplikasi desktop e-commerce sepatu berbahasa Indonesia yang dibangun dengan **Java Swing + Nimbus Look and Feel + Custom Styling** bergaya **Urban Streetwear × Warm Editorial**, **Maven**, dan **Supabase (PostgreSQL)** sebagai database utama.

## Anggota Kelompok 2

| No | Nama | NIM | Peran |
|----|------|-----|-------|
| 1  | Muhammad Reza Aryandi | 250810701100015 | Core System, Model OOP & Autentikasi |
| 2  | Rafid Khaulika | 250810701100016 | Database Supabase, Repository & Transaksi |
| 3  | Ahmad Damanhuri | 250810701100046 | Frontend / GUI Pelanggan & Aset Produk |
| 4  | Reza Nurhakim | 250810701100053 | Frontend / GUI Admin, Tema & Integrasi Pengujian |

---

## 1. Prasyarat Lingkungan

- **JDK 11 atau lebih baru** (diuji pada JDK 21 dengan target kompilasi `--release 11`).
- **Maven Wrapper (`mvnw.cmd` / `mvnw`)** sudah disertakan di proyek sehingga tidak wajib menginstal Maven global.
- **VS Code** dengan *Extension Pack for Java* dan *Maven for Java*.
- **Proyek Supabase** (gratis di [supabase.com](https://supabase.com)) untuk penyimpanan cloud PostgreSQL.

---

## 2. Konfigurasi Supabase (Langkah Cepat)

Panduan lengkap tersedia di [docs/supabase-setup-guide.md](docs/supabase-setup-guide.md). Ringkasannya:

1. Buat proyek baru di dashboard Supabase.
2. Jalankan keempat skrip SQL berikut secara berurutan di **Supabase SQL Editor**:
   - `supabase/migrations/001_schema.sql`
   - `supabase/migrations/002_rls_policies.sql`
   - `supabase/migrations/003_rpc_functions.sql`
   - `supabase/seed.sql` (mengisi 24 produk awal & 97 varian secara idempoten)
3. Salin `.env.example` menjadi `.env` di root proyek, lalu isi **Project URL** dan **Publishable Key** (jangan pernah menaruh `service_role`, `sb_secret_`, atau password database):
   ```powershell
   Copy-Item .env.example .env
   ```
4. Buat akun pelanggan dari tombol **Daftar** di aplikasi, dan promosikan satu akun menjadi admin melalui SQL Editor:
   ```sql
   SELECT public.promosikan_admin('email.admin.anda@contoh.com');
   ```

> Jika berkas `.env` belum diisi, aplikasi tetap dapat dijalankan untuk demo lokal melalui **Mode Uji Lokal (In-Memory)** yang ditandai secara jelas di layar Login.

---

## 3. Cara Build, Uji, dan Menjalankan

### Menjalankan Pengujian Unit & Integrasi (Windows PowerShell)
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
.\mvnw.cmd test
```

### Build Runnable JAR (`mvn clean package`)
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
.\mvnw.cmd clean package
```

### Menjalankan Aplikasi Desktop
```powershell
java -jar target\soledistrict-1.0.0.jar
```
Atau langsung dari VS Code dengan membuka `src/main/java/id/soledistrict/Main.java` lalu klik **Run**.

---

## 4. Hubungan File TXT dengan Supabase

- `data/barang.txt` menyimpan 24 produk sepatu awal (`SD001`–`SD024`, UTF-8, pemisah kolom `|`).
- `data/varian.txt` menyimpan 97 varian ukuran EU dan warna awal (termasuk varian stok habis `0` dan stok menipis `<= 5` untuk pengujian validasi).
- Kelas `KatalogTxtManager` (`id.soledistrict.database`) mengimplementasikan interface `SinkronisasiKatalogTxt` untuk:
  - Membaca dan memvalidasi `data/barang.txt` & `data/varian.txt`,
  - Menghasilkan `supabase/seed.sql` yang idempoten (`ON CONFLICT DO NOTHING`),
  - Mengekspor katalog terbaru dari aplikasi Admin kembali ke `data/barang.txt` & `data/varian.txt` melalui tombol **Ekspor TXT** pada halaman Manajemen Produk.

---

## 5. Penerapan Konsep PBO (Rubrik UAS)

| Kriteria | Implementasi pada Kode |
|---|---|
| **Encapsulation** | Seluruh atribut model bersifat `private` dengan validasi ketat di constructor dan setter (`Akun`, `Barang`, `VarianBarang`, `Promo`, `Voucher`, `Transaksi`, `Invoice`). |
| **Inheritance** | `Akun <|-- Customer`, `Akun <|-- Admin`; `Driver <|-- CustomerDriver`, `Driver <|-- AdminDriver`; `Pembayaran <|-- QRIS`, `Bank`, `COD`. |
| **Abstraction** | Kelas abstrak `Akun`, `Driver`, dan `Pembayaran` dengan method abstrak (`getRole()`, `tampilkanMenu()`, `prosesPembayaran()`, `isLunasOtomatisSaatDiterima()`). |
| **Polymorphism** | Pemanggilan polimorfik `Pembayaran.prosesPembayaran()` & `isLunasOtomatisSaatDiterima()`, routing `Driver.tampilkanMenu()`, serta kontrak `DapatDihitungDiskon` dan `PenyimpananData`. |
| **Interface** | `Repositori<T, ID>`, `PencetakInvoice`, `DapatDihitungDiskon`, `SinkronisasiKatalogTxt` (semuanya memiliki kontrak operasional nyata). |
| **Collection** | `ArrayList` (`ListBarang`, `Keranjang`, `Transaksi`, `invoiceSelesai`), `LinkedHashSet`/`TreeSet` (`Wishlist`, daftar warna/ukuran), `Map`/`LinkedHashMap` (laporan penjualan, cache, agregasi kategori/merek). |
| **Exception** | Hierarki `SoleDistrictException` -> `ValidasiException`, `AutentikasiException`, `OtorisasiException`, `StokTidakCukupException`, `PenyimpananException`, `EntitasTidakDitemukanException` yang ditangani secara informatif di lapisan GUI. |

---

## 6. Dokumentasi & Diagram

- **Class Diagram (Resmi + Pengembangan):** [docs/class-diagram/class-diagram.md](docs/class-diagram/class-diagram.md)
- **ERD Database PostgreSQL:** [docs/erd/erd.md](docs/erd/erd.md)
- **Panduan Konfigurasi Supabase:** [docs/supabase-setup-guide.md](docs/supabase-setup-guide.md)
- **Tangkapan Layar Aktual:** `docs/screenshots/` (`01-login.png`, `02-customer-beranda.png`, `03-admin-dashboard.png`)

---

## 7. Pintasan & Fitur Antarmuka

- `F11`: Masuk/keluar mode layar penuh (*fullscreen*).
- `Esc`: Keluar dari mode layar penuh.
- `Enter`: Submit form login/pencarian.
- Jendela *resizable* (awal `1280×800`, minimum `1000×650`) memakai Layout Manager (`BorderLayout`, `GridBagLayout`, `BoxLayout`, `GridLayout`, `WrapLayout`) tanpa `setLayout(null)`.
