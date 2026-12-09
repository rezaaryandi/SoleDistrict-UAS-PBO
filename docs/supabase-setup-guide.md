# Panduan Konfigurasi Supabase — SOLEDISTRICT.

Panduan ini menjelaskan langkah demi langkah menghubungkan aplikasi desktop Java Swing **SOLEDISTRICT.** ke proyek Supabase (PostgreSQL) milik Anda secara aman.

> **Keamanan Penting:**
> - **JANGAN PERNAH** membagikan atau memasukkan `service_role` key, `sb_secret_...`, atau password database PostgreSQL ke dalam file `.env`, kode Java, JAR, GitHub, ZIP pengumpulan, maupun prompt AI.
> - Aplikasi desktop hanya memerlukan **Project URL** dan **Publishable Key** (atau legacy `anon` public key). Seluruh kontrol akses dijaga oleh **Row Level Security (RLS)** dan **PostgreSQL RPC** di server Supabase.

---

## Langkah 1: Buat Proyek Supabase

1. Buka [https://supabase.com/dashboard](https://supabase.com/dashboard) dan login.
2. Klik **New Project**.
3. Isi **Project Name** (misalnya `soledistrict-pbo`), buat **Database Password** yang kuat (simpan di tempat pribadi Anda, tidak perlu dimasukkan ke proyek Java), pilih region terdekat (misalnya `Southeast Asia (Singapore)`).
4. Tunggu hingga status proyek menjadi aktif (*Healthy*).

---

## Langkah 2: Jalankan Migrasi SQL Secara Berurutan

Buka menu **SQL Editor** di dashboard Supabase, lalu jalankan keempat berkas SQL berikut satu per satu dengan urutan **wajib**:

1. `supabase/migrations/001_schema.sql` — membuat 14 tabel normalisasi, indeks, fungsi `public.is_admin()`, trigger registrasi otomatis (`role = 'CUSTOMER'`), dan trigger pelindung kolom sensitif.
2. `supabase/migrations/002_rls_policies.sql` — mengaktifkan Row Level Security pada seluruh 14 tabel dan mengatur hak akses minimal.
3. `supabase/migrations/003_rpc_functions.sql` — membuat fungsi PostgreSQL RPC atomik (`checkout_pesanan`, `terima_transaksi`, `tolak_transaksi`, `sesuaikan_stok_fisik`, dan prosedur SQL Editor `promosikan_admin`).
4. `supabase/seed.sql` — mengisi 6 kategori, 16 merek, **24 produk sepatu awal**, 97 varian ukuran/warna, 6 promo, dan 4 voucher secara idempoten (`ON CONFLICT DO NOTHING`).

Verifikasi di menu **Table Editor**: pastikan tabel `barang` berisi 24 baris (`SD001`–`SD024`) dan `varian_barang` berisi 97 baris.

---

## Langkah 3: Atur Supabase Authentication

1. Buka **Authentication → Providers → Email**.
2. Pastikan **Enable Email provider** aktif.
3. Untuk kemudahan pengujian demo UAS tanpa menunggu email verifikasi, Anda dapat menonaktifkan sementara **Confirm email** (opsional; jika tetap aktif, pelanggan perlu mengklik tautan verifikasi di email sebelum login).

---

## Langkah 4: Buat Akun Demo Pelanggan & Admin

1. **Akun Pelanggan**: Daftarkan langsung dari halaman **Daftar** di aplikasi SoleDistrict (atau melalui **Authentication → Users → Add User** di dashboard). Trigger otomatis membuat baris di `public.akun` dengan `role = 'CUSTOMER'` dan keranjang 1:1.
2. **Akun Admin**:
   - Daftarkan dulu akun calon admin melalui **Authentication → Users → Add User** (atau halaman Daftar), misalnya `admin.demo@contoh.com`.
   - Buka **SQL Editor** di dashboard Supabase (role `postgres`), lalu jalankan:
     ```sql
     SELECT public.promosikan_admin('admin.demo@contoh.com');
     ```
   - Fungsi ini terkunci khusus untuk SQL Editor dan tidak bisa dipanggil dari aplikasi klien.

---

## Langkah 5: Konfigurasi `.env` Lokal di VS Code

1. Di dashboard Supabase, buka **Project Settings → API Keys**.
2. Salin **Project URL** (`https://YOUR_PROJECT_REF.supabase.co`) dan **Publishable key** (`sb_publishable_...` atau legacy `anon` public key).
3. Di root proyek `Prak PBO`, salin `.env.example` menjadi `.env`:
   ```powershell
   Copy-Item .env.example .env
   ```
4. Edit `.env` dengan nilai proyek Anda:
   ```env
   SUPABASE_URL=https://YOUR_PROJECT_REF.supabase.co
   SUPABASE_PUBLISHABLE_KEY=sb_publishable_YOUR_PUBLISHABLE_KEY_HERE
   ```
5. File `.env` sudah masuk di `.gitignore` sehingga tidak ikut ter-commit ke GitHub.

---

## Langkah 6: Uji Kebijakan RLS & RPC

Setelah login dengan dua akun pelanggan berbeda dan satu akun admin, pastikan:
- Pelanggan A hanya melihat keranjang, wishlist, transaksi, dan invoice miliknya sendiri.
- Pelanggan A tidak dapat memanggil `terima_transaksi` atau `tolak_transaksi` (ditolak PostgreSQL).
- Mengubah `role` langsung pada tabel `akun` dari sisi pelanggan ditolak oleh RLS dan trigger `jaga_kolom_sensitif_akun`.
- Checkout mengurangi `stok_tersedia` lewat `stok_reservasi`; Terima mengurangi `stok_fisik` dan `stok_reservasi` sekaligus menerbitkan 1 invoice; Tolak melepaskan `stok_reservasi` tanpa mengurangi `stok_fisik`.
