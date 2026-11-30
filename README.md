# 🌽 CornPlan: Sistem Perencanaan Produksi, Simulasi Anggaran Lahan, dan Mitigasi Risiko Operasional Pertanian Jagung

Website aplikasi berbasis **Scala 3** dengan backend web framework **Cask** dan database **SQLite via JDBC**, dikembangkan berdasarkan proposal pengembangan aplikasi pertanian industri jagung dan memenuhi **100% ketentuan Rencana Tugas Mahasiswa (RTM) Pemrograman Fungsional**.

---

## 🌟 Fitur Utama & Keunggulan Aplikasi
1. **Antarmuka Super Simple & Orang Gaptek Friendly**:
   * Desain visual segar bertema pertanian jagung (Bootstrap 5, warna hijau alami & kuning keemasan).
   * Petunjuk 3 langkah mudah dengan bahasa santun dan lugas.
   * Tombol ajaib **"🪄 Isi Takaran Otomatis Sesuai Luas Lahan"** untuk pengguna awam yang belum tahu takaran benih/pupuk per hektar.
   * Indikator status kelayakan modal yang besar dan kontras (**Hijau = Modal Aman**, **Merah = Peringatan Dini Modal Kurang**).
2. **Katalog & CRUD Sarana Produksi (Produk/Barang yang Dapat Dibeli)**:
   * Menambah produk sarana produksi baru (Benih, Pupuk, Pestisida, Upah Tenaga Kerja/Alat).
   * Menampilkan daftar produk lengkap dengan kategori, satuan, harga standar, stok, dan spesifikasi.
   * Mengedit harga dasar dan stok produk langsung dari modal dialog.
   * Menghapus produk dari database.
3. **Penyimpanan Database Nyata (Bukan Memory/Penyimpanan Lokal Saja)**:
   * Menggunakan **SQLite Database** (`cornplan.db`) via JDBC (`org.xerial:sqlite-jdbc`).
   * Persistent dan mandiri: tidak memerlukan instalasi server database eksternal (zero configuration).
   * Data produk sarana produksi, riwayat rencana tanam, dan rincian alokasi tersimpan permanen saat aplikasi ditutup dan dibuka kembali.
4. **Simulasi Penyesuaian Harga Pasar (Dynamic Pricing) & Diskon Benih**:
   * Menghitung kenaikan harga sarana produksi akibat inflasi pasar.
   * Menerapkan diskon khusus benih jagung secara otomatis menggunakan penggabungan fungsi (*Function Composition*).
6. **Mitigasi Risiko Iklim 15% & Arus Kas (Cash Flow)**:
   * Mengalokasikan dana cadangan 15% untuk mengantisipasi cuaca ekstrem (banjir/kemarau).
   * Mengevaluasi apakah kas mencukupi seluruh biaya produksi + risiko iklim.
7. **Estimasi Hasil Panen (Yield) & Omset Penjualan**:
   * Menghitung estimasi ton jagung pipil yang dihasilkan (rata-rata 6.5 Ton / Ha), proyeksi omset pendapatan kotor, laba bersih, serta ROI (Return on Investment).
8. **Simulasi Arus Kas Multi-Tahap Berbasis Rekursi Fungsional**:
   * Menelusuri penyerapan modal kas per tahapan tanam (Olah Tanah ➔ Tanam/Bibit ➔ Pemupukan & Hama ➔ Panen & Risiko Iklim) secara rekursif (*tail-recursive*) untuk memastikan kas tidak minus di tengah jalan.

---

## 📋 Pemenuhan Syarat RTM Pemrograman Fungsional (Tabel D)

| No | Konsep FP Sesuai RTM | Minimal Syarat | Implementasi Nyata pada CornPlan | Lokasi Kode |
|:--:|:----------------------|:--------------|:--------------------------------|:------------|
| 1 | **Pure Function** | Min. 6 fungsi murni | 7 fungsi murni: `calculateItemSubtotal`, `calculateClimateRiskBuffer`, `evaluateCashFlow`, `estimateHarvestYield`, `calculateCategoryTotals`, `calculateCostBreakdown`, `formatCurrency` | [`FunctionalCore.scala`](file:///c:/kuliah/codes/semester%203/CornPlan/src/main/scala/cornplan/functional/FunctionalCore.scala) |
| 2 | **Immutability** | Min. 3 case class immutable | Model data berbasis case class immutable: `Product`, `BudgetItem`, `ProductionPlan`, `CashFlowStatus`, `HarvestEstimate`, `CashFlowMilestone` | [`Models.scala`](file:///c:/kuliah/codes/semester%203/CornPlan/src/main/scala/cornplan/model/Models.scala) |
| 3 | **First-Class Function** | Min. 1 penggunaan fungsi sebagai nilai | Aturan penyesuaian inflasi dan diskon disimpan sebagai nilai `val applyInflation: Double => Double` dan `val applySeedDiscount: Double => Double` | [`FunctionalCore.scala`](file:///c:/kuliah/codes/semester%203/CornPlan/src/main/scala/cornplan/functional/FunctionalCore.scala) |
| 4 | **Lambda Expression** | Min. 2 penerapan lambda | Transformasi koleksi: `items.map(i => i.quantity * i.adjustedPrice)` dan `items.filter(_.category == "Benih")` | [`FunctionalCore.scala`](file:///c:/kuliah/codes/semester%203/CornPlan/src/main/scala/cornplan/functional/FunctionalCore.scala) |
| 5 | **Higher-Order Function (HOF)** | 1 HOF rancangan sendiri | HOF `transformBudgetItems(items)(modifier: BudgetItem => BudgetItem)` dan `aggregateByPredicate` | [`FunctionalCore.scala`](file:///c:/kuliah/codes/semester%203/CornPlan/src/main/scala/cornplan/functional/FunctionalCore.scala) |
| 6 | **Function Composition** | 1 penerapan `andThen` / `compose` | Komposisi aturan harga dinamis dan diskon benih: `applyInflation.andThen(applySeedDiscount)` | [`FunctionalCore.scala`](file:///c:/kuliah/codes/semester%203/CornPlan/src/main/scala/cornplan/functional/FunctionalCore.scala) |
| 7 | **Function Chaining** | Min. 3 operasi berantai | `items.filter(_.category == cat).map(_.adjustedSubtotal).sum` dan `items.filter(...).map(...).sortBy(...)` | [`FunctionalCore.scala`](file:///c:/kuliah/codes/semester%203/CornPlan/src/main/scala/cornplan/functional/FunctionalCore.scala) |
| 8 | **Operasi Koleksi Fungsional** | map, filter, groupBy, foldLeft, dll. | Penggunaan `map`, `filter`, `groupBy`, `view.mapValues`, `sortBy`, `sum`, `foldLeft` pada seluruh kalkulasi data | [`FunctionalCore.scala`](file:///c:/kuliah/codes/semester%203/CornPlan/src/main/scala/cornplan/functional/FunctionalCore.scala) |
| 9 | **Rekursi** | 1 fungsi rekursif logika aplikasi | `@tailrec def recursiveSchedule(...)` untuk simulasi penyerapan saldo modal di setiap tahapan tanam jagung | [`FunctionalCore.scala`](file:///c:/kuliah/codes/semester%203/CornPlan/src/main/scala/cornplan/functional/FunctionalCore.scala) |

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
│   │           │   └── Database.scala        # Akses Database SQLite & Operasi CRUD
│   │           ├── web/
│   │           │   ├── FormParser.scala      # Form URL-Encoded Parser Fungsional Murni
│   │           │   └── ViewTemplates.scala   # Antarmuka Gaptek Friendly (Bootstrap 5)
│   │           └── Main.scala                # Server Web Cask & Routing HTTP
│   └── test/
│       └── scala/
│           └── cornplan/
│               └── RunAllTests.scala         # Suite Uji Otomatis Seluruh Konsep FP & DB CRUD
└── README.md
```

---

## 🚀 Cara Menjalankan Aplikasi

Aplikasi dapat dijalankan melalui dua cara standar:

### Opsi A: Menggunakan Scala CLI (Rekomendasi Cepat)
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

---

## 🧪 Menjalankan Pengujian Otomatis (Unit Tests)
Untuk menguji seluruh 9 konsep fungsional dan operasi CRUD database secara otomatis:
```bash
scala-cli run src/main/scala src/test/scala --main-class cornplan.RunAllTests
```
Hasil pengujian akan menampilkan status kelulusan 100% untuk setiap konsep FP dan database SQLite.
