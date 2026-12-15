# 🌽 CornPlan: Sistem Perencanaan Produksi, Simulasi Anggaran Lahan, dan Mitigasi Risiko Operasional Pertanian Jagung

Website aplikasi berbasis **Scala 3** dengan backend web framework **Cask** dan database **SQLite via JDBC**, dikembangkan berdasarkan proposal pengembangan aplikasi pertanian industri jagung.

---

## 🌟 Fitur Utama & Keunggulan Aplikasi
1. **Katalog & CRUD Sarana Produksi (Produk/Barang yang Dapat Dibeli)**:
   * Menambah produk sarana produksi baru (Benih, Pupuk, Pestisida, Upah Tenaga Kerja/Alat).
   * Menampilkan daftar produk lengkap dengan kategori, satuan, harga standar, stok, dan spesifikasi.
   * Mengedit harga dasar dan stok produk langsung dari modal dialog.
   * Menghapus produk dari database.
2. **Penyimpanan Database Nyata (Bukan Memory/Penyimpanan Lokal Saja)**:
   * Menggunakan **SQLite Database** (`cornplan.db`) via JDBC (`org.xerial:sqlite-jdbc`).
   * Persistent dan mandiri: tidak memerlukan instalasi server database eksternal (zero configuration).
   * Data produk sarana produksi, riwayat rencana tanam, dan rincian alokasi tersimpan permanen saat aplikasi ditutup dan dibuka kembali.
3. **Simulasi Penyesuaian Harga Pasar (Dynamic Pricing) & Diskon Benih**:
   * Menghitung kenaikan harga sarana produksi akibat inflasi pasar.
   * Menerapkan diskon khusus benih jagung secara otomatis menggunakan penggabungan fungsi (*Function Composition*).
4. **Mitigasi Risiko Iklim 15% & Arus Kas (Cash Flow)**:
   * Mengalokasikan dana cadangan 15% untuk mengantisipasi cuaca ekstrem (banjir/kemarau).
   * Mengevaluasi apakah kas mencukupi seluruh biaya produksi + risiko iklim.
5. **Estimasi Hasil Panen (Yield) & Omset Penjualan**:
   * Menghitung estimasi ton jagung pipil yang dihasilkan (rata-rata 6.5 Ton / Ha), proyeksi omset pendapatan kotor, laba bersih, serta ROI (Return on Investment).
6. **Simulasi Arus Kas Multi-Tahap Berbasis Rekursi Fungsional**:
   * Menelusuri penyerapan modal kas per tahapan tanam (Olah Tanah ➔ Tanam/Bibit ➔ Pemupukan & Hama ➔ Panen & Risiko Iklim) secara rekursif (*tail-recursive*) untuk memastikan kas tidak minus di tengah jalan.
7. **Login, Sesi, & Proteksi Halaman**:
   * Halaman login khusus dengan tampilan responsif dan validasi kredensial.
   * Password disimpan sebagai hash **PBKDF2-HMAC-SHA256 + salt** (tidak pernah disimpan dalam bentuk teks biasa).
   * Sesi login menggunakan cookie `HttpOnly` + `SameSite=Lax` dan token acak yang disimpan sebagai hash di tabel `sessions`.
   * Seluruh halaman perencanaan, riwayat, katalog produk, dan API produk hanya dapat diakses setelah login.
   * Tombol **Keluar** tersedia pada menu akun di navbar.

---

## 🗂️ Struktur Proyek
```
CornPlan/
├── build.sbt                                 # Konfigurasi Build SBT (Scala 3.3.3, Cask, SQLite)
├── project/
│   └── build.properties                      # Versi sbt 1.10.2
├── cornplan.db                               # File Database SQLite (Persistent Storage)
├── src/
│   ├── main/
│   │   └── scala/
│   │       └── cornplan/
│   │           ├── model/
│   │           │   └── Models.scala          # Model Data Immutable (Product, BudgetItem, ProductionPlan, dll)
│   │           ├── functional/
│   │           │   └── FunctionalCore.scala  # Pure Functional Core (9 Konsep FP RTM)
│   │           ├── db/
│   │           │   └── Database.scala        # Akses Database SQLite, CRUD & Akun/Sesi
│   │           ├── security/
│   │           │   └── PasswordHasher.scala  # Hash Password PBKDF2 & Token Sesi
│   │           ├── web/
│   │           │   ├── FormParser.scala      # Form URL-Encoded Parser Fungsional Murni
│   │           │   └── ViewTemplates.scala   # Antarmuka Gaptek Friendly (Bootstrap 5)
│   │           └── Main.scala                # Server Web Cask, Routing HTTP & Autentikasi
│   └─
└── README.md
```

---

## 🚀 Cara Menjalankan Aplikasi

Aplikasi dapat dijalankan melalui dua cara standar:

### Opsi A: Menggunakan Scala CLI
Pastikan terminal berada di direktori project `CornPlan`:
```bash
scala-cli run src/main/scala --main-class cornplan.Main
```
Atau cukup:
```bash
scala-cli run .
```

### Opsi B: Menggunakan SBT
```bash
sbt run
```

Setelah server aktif, buka peramban web (browser) di alamat:
👉 **`http://localhost:8080`**

Aplikasi akan mengarahkan Anda ke halaman login. Gunakan akun bawaan berikut:

| Username | Password | Peran |
|----------|----------|-------|
| `admin`  | `admin123` | Administrator |
|`keuangan`| `keuangan123`| `Staff Keuangan`|
|`pengelola`| `pengelola123`| `Pengelola Usaha Pertanian`|

> ⚠️ **Catatan keamanan:** akun bawaan hanya dibuat otomatis saat tabel `accounts` masih kosong. Untuk kebutuhan produksi, segera ganti password bawaan dan gunakan HTTPS (`secure = true` pada cookie sesi di `Main.scala`).

---
