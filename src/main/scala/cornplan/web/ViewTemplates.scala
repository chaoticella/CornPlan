package cornplan.web

import cornplan.model.*
import cornplan.functional.FunctionalCore

/**
 * ============================================================================
 * MODUL TEMPLATE TAMPILAN WEB (VIEW TEMPLATES)
 * 
 * Didesain SESIMPLE MUNGKIN dan ORANG GAPTEK FRIENDLY:
 * 1. Bahasa Indonesia yang mudah dipahami (tidak berbelit-belit).
 * 2. Visual yang ramah mata (Warna Hijau Pertanian & Kuning Jagung).
 * 3. Indikator status besar, jelas, dan kontras (Hijau = Aman, Merah = Kurang).
 * 4. Tombol aksi yang jelas dengan ikon dan tulisan yang lugas.
 * 5. Bantuan otomatis ("Isi Kebutuhan Rekomendasi Otomatis") agar orang awam
 *    tidak bingung menghitung kebutuhan benih dan pupuk.
 * ============================================================================
 */
object ViewTemplates {

  /**
   * Layout Pembungkus Utama (HTML5 Skeleton dengan Bootstrap 5 & Bootstrap Icons)
   */
  def layout(title: String, activeTab: String, content: String): String = {
    s"""<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>$title - CornPlan</title>
  <!-- Bootstrap 5 CSS -->
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
  <!-- Bootstrap Icons -->
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
  <style>
    :root {
      --primary-green: #198754;
      --dark-green: #0f5132;
      --corn-gold: #ffc107;
      --soft-bg: #f8fafc;
      --card-border: #e2e8f0;
    }
    body {
      background-color: var(--soft-bg);
      font-family: 'Segoe UI', system-ui, -apple-system, sans-serif;
      color: #1e293b;
    }
    .navbar-agri {
      background: linear-gradient(135deg, #198754 0%, #0f5132 100%);
      box-shadow: 0 4px 12px rgba(15, 81, 50, 0.15);
    }
    .card-custom {
      border: 1px solid var(--card-border);
      border-radius: 12px;
      box-shadow: 0 2px 8px rgba(0,0,0,0.04);
      background: #ffffff;
      transition: transform 0.2s, box-shadow 0.2s;
    }
    .btn-agri {
      background-color: #198754;
      color: #fff;
      font-weight: 600;
      border: none;
      border-radius: 8px;
    }
    .btn-agri:hover {
      background-color: #146c43;
      color: #fff;
    }
    .status-badge-safe {
      background-color: #d1e7dd;
      color: #0f5132;
      border: 2px solid #a3cfbb;
      padding: 12px 18px;
      border-radius: 10px;
    }
    .status-badge-danger {
      background-color: #f8d7da;
      color: #842029;
      border: 2px solid #f5c2c7;
      padding: 12px 18px;
      border-radius: 10px;
    }
    .step-number {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 28px;
      height: 28px;
      border-radius: 50%;
      background-color: #198754;
      color: white;
      font-weight: bold;
      margin-right: 8px;
    }
    .currency-text {
      font-family: 'Courier New', Courier, monospace;
      font-weight: bold;
    }
    thead.sticky-top {
      top: 0;
      z-index: 10;
    }
    .app-wrapper {
      display: flex;
      min-height: calc(100vh - 66px);
    }
    .sidebar {
      width: 250px;
      flex-shrink: 0;
      background-color: #ffffff;
      border-right: 1px solid var(--card-border);
      transition: width 0.25s ease, margin-left 0.25s ease;
      overflow-x: hidden;
    }
    .sidebar.collapsed {
      width: 72px;
    }
    .sidebar .sidebar-link {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px 16px;
      margin: 4px 10px;
      border-radius: 10px;
      color: #475569;
      text-decoration: none;
      font-weight: 500;
      white-space: nowrap;
      transition: background-color 0.15s, color 0.15s;
    }
    .sidebar .sidebar-link:hover {
      background-color: #f1f5f9;
      color: var(--primary-green);
    }
    .sidebar .sidebar-link.active {
      background-color: #d1e7dd;
      color: var(--dark-green);
      font-weight: 700;
    }
    .sidebar .sidebar-link i {
      font-size: 1.2rem;
      min-width: 20px;
      text-align: center;
    }
    .sidebar.collapsed .sidebar-text,
    .sidebar.collapsed .sidebar-heading {
      display: none;
    }
    .sidebar.collapsed .sidebar-link {
      justify-content: center;
      padding: 12px;
    }
    .main-wrapper {
      flex: 1;
      min-width: 0;
      display: flex;
      flex-direction: column;
    }
    @media (max-width: 991.98px) {
      .sidebar {
        position: fixed;
        top: 66px;
        bottom: 0;
        left: 0;
        z-index: 1030;
        margin-left: 0;
      }
      .sidebar.collapsed {
        width: 250px;
        margin-left: -250px;
      }
    }
  </style>
</head>
<body>

  <!-- NAVBAR UTAMA -->
  <nav class="navbar navbar-dark navbar-agri sticky-top py-2 px-3">
    <div class="container-fluid d-flex align-items-center justify-content-start gap-3">
      <button class="btn btn-outline-light border-0 fs-4 px-2 py-1" type="button" id="sidebarToggle" title="Buka/Tutup Menu">
        <i class="bi bi-list"></i>
      </button>
      <a class="navbar-brand fw-bold fs-4 d-flex align-items-center mb-0" href="/">
        <span class="fs-2 me-2">🌽</span> CornPlan
      </a>
    </div>
  </nav>

  <!-- LAYOUT SIDEBAR + KONTEN -->
  <div class="app-wrapper">
    <!-- SIDEBAR KIRI -->
    <aside class="sidebar py-3" id="sidebar">
      <div class="px-3 mb-2 text-uppercase text-muted fw-bold sidebar-heading" style="font-size: 0.72rem; letter-spacing: 0.05em;">
        Menu Utama
      </div>
      <nav class="nav flex-column">
        <a class="sidebar-link ${if (activeTab == "simulasi") "active" else ""}" href="/" title="Rencana & Simulasi">
          <i class="bi bi-calculator"></i>
          <span class="sidebar-text">Rencana &amp; Simulasi</span>
        </a>
        <a class="sidebar-link ${if (activeTab == "produk") "active" else ""}" href="/products" title="Sarana Produksi">
          <i class="bi bi-box-seam"></i>
          <span class="sidebar-text">Sarana Produksi</span>
        </a>
        <a class="sidebar-link ${if (activeTab == "riwayat") "active" else ""}" href="/plans" title="Riwayat Rencana">
          <i class="bi bi-journal-check"></i>
          <span class="sidebar-text">Riwayat Rencana</span>
        </a>
      </nav>
    </aside>

    <!-- KONTEN UTAMA & FOOTER -->
    <div class="main-wrapper">
      <main class="container-fluid px-4 my-4 flex-grow-1">
        $content
      </main>

      <!-- FOOTER -->
      <footer class="bg-white border-top py-4 mt-auto">
        <div class="container-fluid px-4 text-center text-muted">
          <p class="mb-1 fw-semibold text-dark">CornPlan: Sistem Perencanaan Produksi, Simulasi Anggaran Lahan &amp; Mitigasi Risiko Operasional Pertanian Jagung</p>
          <small>By kelompok 6</small>
        </div>
      </footer>
    </div>
  </div>

  <!-- Bootstrap 5 JS Bundle -->
  <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
  <script>
    (function() {
      const sidebar = document.getElementById('sidebar');
      const toggleBtn = document.getElementById('sidebarToggle');
      if (localStorage.getItem('cornplan_sidebar_collapsed') === 'true') {
        sidebar.classList.add('collapsed');
      }
      toggleBtn.addEventListener('click', function() {
        sidebar.classList.toggle('collapsed');
        localStorage.setItem('cornplan_sidebar_collapsed', sidebar.classList.contains('collapsed'));
      });
    })();
  </script>
</body>
</html>
"""
  }

  // ==========================================================================
  // 1. HALAMAN SIMULASI & PERENCANAAN LAHAN (GAPTEK FRIENDLY)
  // ==========================================================================
  def simulationPage(
      products: List[Product],
      reportOpt: Option[FullSimulationReport] = None,
      savedMessage: Option[String] = None
  ): String = {

    val alertHtml = savedMessage.map { msg =>
      s"""
      <div class="alert alert-success alert-dismissible fade show d-flex align-items-center" role="alert">
        <i class="bi bi-check-circle-fill fs-4 me-2"></i>
        <div><strong>Berhasil!</strong> $msg</div>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
      """
    }.getOrElse("")

    val initialCapitalDefault = reportOpt.map(_.plan.initialCapital.toLong).getOrElse(40000000L)
    val landAreaDefault = reportOpt.map(_.plan.landAreaHa).getOrElse(2.0)
    val inflationDefault = reportOpt.map(_.plan.inflationPct).getOrElse(5.0)
    val seedDiscountDefault = reportOpt.map(_.plan.seedDiscountPct).getOrElse(10.0)
    val sellingPriceDefault = reportOpt.map(_.plan.sellingPricePerKg.toLong).getOrElse(5500L)
    val planNameDefault = reportOpt.map(_.plan.planName).getOrElse("Rencana Tanam Musim Kemarau 1")

    // Mapping kuantitas jika ada report sebelumnya
    val itemQtyMap: Map[Long, Double] = reportOpt.map(_.plan.items.map(i => i.productId -> i.quantity).toMap).getOrElse(Map.empty)

    // Tabel Pilihan Sarana Produksi
    val productsRowsHtml = products.zipWithIndex.map { case (p, idx) =>
      val defaultQty = itemQtyMap.getOrElse(p.id, 0.0)
      val icon = p.category match {
        case "Benih" => "🌱"
        case "Pupuk" => "🧪"
        case "Pestisida" => "🛡️"
        case "Tenaga Kerja" => "🧑‍🌾"
        case _ => "📦"
      }
      val badgeColor = p.category match {
        case "Benih" => "bg-success"
        case "Pupuk" => "bg-primary"
        case "Pestisida" => "bg-warning text-dark"
        case "Tenaga Kerja" => "bg-info text-dark"
        case _ => "bg-secondary"
      }

      s"""
      <tr>
        <td class="text-center align-middle">${idx + 1}</td>
        <td class="align-middle">
          <strong>$icon ${p.name}</strong>
          <br><small class="text-muted">${p.description}</small>
        </td>
        <td class="align-middle"><span class="badge $badgeColor">${p.category}</span></td>
        <td class="align-middle text-end currency-text">Rp ${FunctionalCore.formatCurrency(p.basePrice)}</td>
        <td class="align-middle text-center">${p.unit}</td>
        <td class="align-middle" style="max-width: 150px;">
          <input type="number" step="any" min="0" 
                 name="qty_${p.id}" 
                 id="qty_${p.id}"
                 value="$defaultQty" 
                 class="form-control form-control-sm text-center fw-bold item-qty-input"
                 data-price="${p.basePrice}"
                 data-category="${p.category}">
        </td>
      </tr>
      """
    }.mkString("\n")

    // Bagian Laporan Hasil Simulasi (jika form sudah disubmit)
    val resultSectionHtml = reportOpt.map { rep =>
      renderSimulationResult(rep)
    }.getOrElse {
      """
      <div class="card card-custom p-4 text-center text-muted">
        <i class="bi bi-info-circle display-4 text-success mb-3"></i>
        <h5 class="fw-bold">Belum Ada Simulasi yang Dihitung</h5>
        <p class="mb-0">Silakan isi formulir di atas dan klik tombol hijau <strong>"Hitung & Analisis Rencana Tanam"</strong> untuk melihat hasil kelayakan modal, cadangan iklim 15%, dan estimasi panen.</p>
      </div>
      """
    }

    val content = s"""
    $alertHtml

    <!-- FORMULIR INPUT RENCANA -->
    <form action="/simulate" method="POST" id="simForm">
      <div class="row g-4">
        
        <!-- KOLOM 1: PARAMETER LAHAN & MODAL -->
        <div class="col-lg-5">
          <div class="card card-custom p-4 h-100">
            <h5 class="fw-bold text-dark border-bottom pb-2 mb-3">
              <span class="step-number">1</span> Data Lahan & Modal Awal
            </h5>

            <div class="mb-3">
              <label class="form-label fw-bold">Nama Rencana Tanam:</label>
              <input type="text" class="form-control" name="planName" value="$planNameDefault" required>
              <div class="form-text">Beri nama penanda untuk periode tanam ini.</div>
            </div>

            <div class="mb-3">
              <label class="form-label fw-bold">Estimasi Luas Lahan (Hektar / Ha):</label>
              <div class="input-group">
                <input type="number" step="0.1" min="0.1" class="form-control fw-bold" id="landArea" name="landAreaHa" value="$landAreaDefault" required>
                <span class="input-group-text bg-light">Hektar (Ha)</span>
              </div>
              <div class="form-text">Contoh: 1 Ha = 10.000 meter persegi.</div>
            </div>

            <div class="mb-3">
              <label class="form-label fw-bold">Modal Awal yang Disiapkan (Rp):</label>
              <div class="input-group">
                <span class="input-group-text bg-light">Rp</span>
                <input type="number" step="100000" min="0" class="form-control fw-bold currency-text" name="initialCapital" value="$initialCapitalDefault" required>
              </div>
              <div class="form-text">Uang kas yang Anda sediakan untuk modal tanam.</div>
            </div>

            <h6 class="fw-bold text-dark border-bottom pb-2 mt-4 mb-3">
              <span class="step-number">2</span> Penyesuaian Harga Pasar (Dynamic Pricing)
            </h6>

            <div class="row g-2 mb-3">
              <div class="col-6">
                <label class="form-label fw-semibold small">Kenaikan Harga Pasar (Inflasi %):</label>
                <div class="input-group input-group-sm">
                  <input type="number" step="0.5" class="form-control text-center" name="inflationPct" value="$inflationDefault" required>
                  <span class="input-group-text">%</span>
                </div>
                <div class="form-text small">Kenaikan harga barang di toko tani.</div>
              </div>

              <div class="col-6">
                <label class="form-label fw-semibold small">Diskon Kategori Benih (%):</label>
                <div class="input-group input-group-sm">
                  <input type="number" step="0.5" class="form-control text-center text-success fw-bold" name="seedDiscountPct" value="$seedDiscountDefault" required>
                  <span class="input-group-text">%</span>
                </div>
                <div class="form-text small">Diskon khusus pembelian benih.</div>
              </div>
            </div>

            <div class="mb-3">
              <label class="form-label fw-bold">Estimasi Harga Jual Jagung Pipil (Rp / Kg):</label>
              <div class="input-group">
                <span class="input-group-text bg-light">Rp</span>
                <input type="number" step="100" min="1000" class="form-control fw-bold currency-text" name="sellingPricePerKg" value="$sellingPriceDefault" required>
                <span class="input-group-text bg-light">/ Kg</span>
              </div>
              <div class="form-text">Harga jual jagung pipil saat panen (rata-rata Rp 5.000 - Rp 6.000 / Kg).</div>
            </div>

          </div>
        </div>

        <!-- KOLOM 2: TABEL INPUT SARANA PRODUKSI -->
        <div class="col-lg-7">
          <div class="card card-custom p-4 h-100">
            <div class="d-flex justify-content-between align-items-center border-bottom pb-2 mb-3">
              <h5 class="fw-bold text-dark mb-0">
                <span class="step-number">3</span> Pilih Kebutuhan Sarana Produksi
              </h5>
              <a href="/products" class="btn btn-sm btn-outline-success">
                <i class="bi bi-plus-circle me-1"></i> Tambah Produk Baru
              </a>
            </div>

            <div class="table-responsive" style="max-height: 480px; overflow-y: auto;">
              <table class="table table-hover table-bordered align-middle">
                <thead class="table-light sticky-top">
                  <tr class="small text-muted">
                    <th class="text-center" style="width: 40px;">No</th>
                    <th>Nama Sarana Produksi</th>
                    <th>Kategori</th>
                    <th class="text-end">Harga Satuan</th>
                    <th class="text-center">Satuan</th>
                    <th class="text-center" style="width: 120px;">Kebutuhan</th>
                  </tr>
                </thead>
                <tbody>
                  $productsRowsHtml
                </tbody>
              </table>
            </div>

            <div class="mt-4 pt-2 border-top d-flex gap-2">
              <button type="submit" class="btn btn-agri btn-lg w-100 py-3 shadow">
                <i class="bi bi-play-circle-fill me-2 fs-5"></i> Hitung & Analisis Rencana Tanam
              </button>
            </div>

          </div>
        </div>

      </div>
    </form>

    <!-- HASIL ANALISIS LENGKAP -->
    <div class="mt-5">
      $resultSectionHtml
    </div>

    <!-- JAVASCRIPT BANTUAN UNTUK PENGGUNA GAPTEK -->
    <script>
      function autoFillRecommendations() {
        const land = parseFloat(document.getElementById('landArea').value) || 1.0;
        
        // Standar kebutuhan agronomi jagung per 1 Hektar:
        // - Benih: ~20 Kg / Ha
        // - Urea: ~300 Kg (6 Zak 50Kg) / Ha
        // - NPK Phonska: ~200 Kg (4 Zak 50Kg) / Ha
        // - Kompos Organik: ~20 Karung / Ha
        // - Herbisida: ~3 Liter / Ha
        // - Insektisida: ~2 Botol / Ha
        // - Fungisida: ~1 Botol / Ha
        // - Olah Tanah: 1 Ha
        // - Tanam: ~20 HOK / Ha
        // - Pemeliharaan: ~25 HOK / Ha
        // - Panen: 1 Ha

        const inputs = document.querySelectorAll('.item-qty-input');
        inputs.forEach(input => {
          const rowText = input.closest('tr').innerText.toLowerCase();
          
          if (rowText.includes('bisi 18') || rowText.includes('benih')) {
            input.value = (20 * land).toFixed(0);
          } else if (rowText.includes('urea')) {
            input.value = (6 * land).toFixed(0);
          } else if (rowText.includes('phonska')) {
            input.value = (4 * land).toFixed(0);
          } else if (rowText.includes('kompos') || rowText.includes('organik')) {
            input.value = (20 * land).toFixed(0);
          } else if (rowText.includes('gramoxone') || rowText.includes('herbisida')) {
            input.value = (3 * land).toFixed(0);
          } else if (rowText.includes('prevathon') || rowText.includes('insektisida')) {
            input.value = (2 * land).toFixed(0);
          } else if (rowText.includes('amistartop') || rowText.includes('fungisida')) {
            input.value = (1 * land).toFixed(0);
          } else if (rowText.includes('olah tanah')) {
            input.value = land.toFixed(1);
          } else if (rowText.includes('tanam &')) {
            input.value = (20 * land).toFixed(0);
          } else if (rowText.includes('pemeliharaan')) {
            input.value = (25 * land).toFixed(0);
          } else if (rowText.includes('panen & angkut')) {
            input.value = land.toFixed(1);
          }
        });

        alert("Takaran sarana produksi berhasil disesuaikan secara otomatis untuk lahan seluas " + land + " Hektar!");
      }
    </script>
    """

    layout("Perencanaan & Simulasi", "simulasi", content)
  }

  // ==========================================================================
  // RENDER HASIL SIMULASI DENGAN CARD & BADGE RAMAH GAPTEK
  // ==========================================================================
  private def renderSimulationResult(report: FullSimulationReport): String = {
    val plan = report.plan
    val b = report.breakdown
    val cf = report.cashFlow
    val h = report.harvest
    val milestones = report.milestones

    // Status Badge & Alert
    val statusBox = if (cf.isSufficient) {
      s"""
      <div class="status-badge-safe d-flex align-items-center mb-4">
        <i class="bi bi-shield-check display-3 me-3"></i>
        <div>
          <h3 class="fw-bold mb-1">STATUS: MODAL AMAN & MENCUKUPI</h3>
          <p class="mb-0 fs-5">${cf.adviceMessage}</p>
        </div>
      </div>
      """
    } else {
      s"""
      <div class="status-badge-danger d-flex align-items-center mb-4">
        <i class="bi bi-exclamation-triangle-fill display-3 me-3"></i>
        <div>
          <h3 class="fw-bold mb-1">⚠️ PERINGATAN DINI: MODAL TIDAK CUKUP</h3>
          <p class="mb-0 fs-5">${cf.adviceMessage}</p>
        </div>
      </div>
      """
    }

    // Tabel Rekap Kategori
    val catRows = b.categoryTotals.map { case (cat, total) =>
      val pct = if (b.totalAdjustedCost > 0) (total / b.totalAdjustedCost) * 100.0 else 0.0
      s"""
      <tr>
        <td class="fw-semibold">$cat</td>
        <td class="text-end currency-text">Rp ${FunctionalCore.formatCurrency(total)}</td>
        <td class="text-end">${f"$pct%.1f"}%</td>
      </tr>
      """
    }.mkString("\n")

    // Tabel Milestone Rekursi
    val milestoneRows = milestones.map { m =>
      val statusBadge = if (m.isDeficit) {
        "<span class=\"badge bg-danger\">Defisit (Kas Macet)</span>"
      } else {
        "<span class=\"badge bg-success\">Sisa Kas Aman</span>"
      }
      s"""
      <tr class="${if (m.isDeficit) "table-danger" else ""}">
        <td class="text-center fw-bold">${m.phaseStep}</td>
        <td>
          <strong>${m.phaseName}</strong>
          <br><small class="text-muted">${m.itemsDescription}</small>
        </td>
        <td class="text-end currency-text text-danger">- Rp ${FunctionalCore.formatCurrency(m.phaseCost)}</td>
        <td class="text-end currency-text fw-bold ${if (m.remainingCash < 0) "text-danger" else "text-success"}">
          Rp ${FunctionalCore.formatCurrency(m.remainingCash)}
        </td>
        <td class="text-center">$statusBadge</td>
      </tr>
      """
    }.mkString("\n")

    // Tabel Rincian Item Dynamic Pricing
    val itemDetailsRows = plan.items.filter(_.quantity > 0).zipWithIndex.map { case (item, idx) =>
      val diffFormatted = if (item.priceDiff >= 0) {
        s"+Rp ${FunctionalCore.formatCurrency(item.priceDiff)}"
      } else {
        s"-Rp ${FunctionalCore.formatCurrency(math.abs(item.priceDiff))}"
      }
      s"""
      <tr>
        <td class="text-center">${idx + 1}</td>
        <td><strong>${item.productName}</strong></td>
        <td><span class="badge bg-secondary">${item.category}</span></td>
        <td class="text-center">${item.quantity} ${item.unit}</td>
        <td class="text-end currency-text">Rp ${FunctionalCore.formatCurrency(item.unitPrice)}</td>
        <td class="text-end currency-text text-primary fw-bold">Rp ${FunctionalCore.formatCurrency(item.adjustedPrice)}</td>
        <td class="text-end currency-text">Rp ${FunctionalCore.formatCurrency(item.adjustedSubtotal)}</td>
        <td class="text-end small ${if (item.priceDiff >= 0) "text-danger" else "text-success"}">$diffFormatted</td>
      </tr>
      """
    }.mkString("\n")

    s"""
    <div class="card card-custom p-4 border-2 border-primary">
      <div class="d-flex justify-content-between align-items-center border-bottom pb-3 mb-4">
        <div>
          <span class="badge bg-success px-3 py-1 mb-1">Hasil Analisis</span>
          <h3 class="fw-bold text-dark mb-0">Laporan Kelayakan: ${plan.planName}</h3>
          <small class="text-muted">Luas Lahan: <strong>${plan.landAreaHa} Ha</strong> | Modal Awal: <strong>Rp ${FunctionalCore.formatCurrency(plan.initialCapital)}</strong></small>
        </div>
        <div>
          <!-- FORM SIMPAN KE DATABASE -->
          <form action="/save-plan" method="POST" class="d-inline">
            <input type="hidden" name="planName" value="${plan.planName}">
            <input type="hidden" name="landAreaHa" value="${plan.landAreaHa}">
            <input type="hidden" name="initialCapital" value="${plan.initialCapital}">
            <input type="hidden" name="inflationPct" value="${plan.inflationPct}">
            <input type="hidden" name="seedDiscountPct" value="${plan.seedDiscountPct}">
            <input type="hidden" name="sellingPricePerKg" value="${plan.sellingPricePerKg}">
            ${plan.items.map(i => s"""<input type="hidden" name="qty_${i.productId}" value="${i.quantity}">""").mkString("\n")}
            <button type="submit" class="btn btn-outline-success">
              <i class="bi bi-save me-1"></i> Simpan Rencana ke Database SQLite
            </button>
          </form>
        </div>
      </div>

      <!-- KOTAK INDIKATOR KELAYAKAN BESAR -->
      $statusBox

      <!-- 4 KARTU RINGKASAN METRIK UTAMA -->
      <div class="row g-3 mb-4">
        
        <div class="col-md-3">
          <div class="card p-3 border-0 bg-light h-100">
            <div class="text-muted small fw-semibold">Total Biaya Sarana Disesuaikan:</div>
            <div class="fs-4 fw-bold text-primary currency-text">Rp ${FunctionalCore.formatCurrency(b.totalAdjustedCost)}</div>
            <div class="small text-muted mt-1">Biaya murni kebutuhan tanam</div>
          </div>
        </div>

        <div class="col-md-3">
          <div class="card p-3 border-0 bg-light h-100 border-start border-3 border-warning">
            <div class="text-muted small fw-semibold">Cadangan Risiko Iklim (15%):</div>
            <div class="fs-4 fw-bold text-warning currency-text">Rp ${FunctionalCore.formatCurrency(b.climateRiskBuffer)}</div>
            <div class="small text-muted mt-1">Mitigasi cuaca tak menentu</div>
          </div>
        </div>

        <div class="col-md-3">
          <div class="card p-3 border-0 bg-light h-100 border-start border-3 border-success">
            <div class="text-muted small fw-semibold">Estimasi Total Panen Jagung:</div>
            <div class="fs-4 fw-bold text-success">${f"${h.totalYieldTon}%.1f"} Ton</div>
            <div class="small text-muted mt-1">(${FunctionalCore.formatCurrency(h.totalYieldKg)} Kg pipil)</div>
          </div>
        </div>

        <div class="col-md-3">
          <div class="card p-3 border-0 bg-light h-100 border-start border-3 border-info">
            <div class="text-muted small fw-semibold">Proyeksi Omset Penjualan:</div>
            <div class="fs-4 fw-bold text-info currency-text">Rp ${FunctionalCore.formatCurrency(h.estimatedGrossRevenue)}</div>
            <div class="small text-muted mt-1">Potensi laba: Rp ${FunctionalCore.formatCurrency(h.netProfit)} (ROI ${f"${h.roiPercentage}%.1f"}%)</div>
          </div>
        </div>

      </div>

      <!-- TABEL RINCIAN PER KATEGORI & DANA CADANGAN IKILIM -->
      <div class="row g-4 mb-4">
        
        <div class="col-lg-6">
          <div class="card card-custom p-3 h-100">
            <h5 class="fw-bold text-dark border-bottom pb-2">
              <i class="bi bi-pie-chart-fill text-success me-2"></i> Rekapitulasi Biaya per Kategori
            </h5>
            <table class="table table-sm align-middle mt-2">
              <thead class="table-light">
                <tr>
                  <th>Kategori Sarana</th>
                  <th class="text-end">Subtotal Biaya</th>
                  <th class="text-end">Porsi (%)</th>
                </tr>
              </thead>
              <tbody>
                $catRows
                <tr class="table-warning fw-bold">
                  <td>Cadangan Risiko Cuaca & Iklim (15%)</td>
                  <td class="text-end currency-text">Rp ${FunctionalCore.formatCurrency(b.climateRiskBuffer)}</td>
                  <td class="text-end">15.0%</td>
                </tr>
                <tr class="table-dark text-white fw-bold">
                  <td>TOTAL KEBUTUHAN MODAL</td>
                  <td class="text-end currency-text">Rp ${FunctionalCore.formatCurrency(b.totalRequiredCapital)}</td>
                  <td class="text-end">100.0%</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <div class="col-lg-6">
          <div class="card card-custom p-3 h-100">
            <h5 class="fw-bold text-dark border-bottom pb-2">
              <i class="bi bi-cloud-lightning-rain-fill text-warning me-2"></i> Penjelasan Mitigasi Risiko Iklim 15%
            </h5>
            <div class="small text-secondary mt-2">
              <p>Sesuai proposal <strong>Bab 3.1.3</strong>, pertanian jagung sangat rentan terhadap anomali cuaca (hujan berlebih atau kemarau panjang). Dana cadangan <strong>15% (Rp ${FunctionalCore.formatCurrency(b.climateRiskBuffer)})</strong> secara otomatis dihitung oleh sistem fungsional untuk mengantisipasi:</p>
              <ul>
                <li>Penyulaman benih jagung jika terjadi gagal tumbuh akibat curah hujan tinggi.</li>
                <li>Penyemprotan insektisida darurat jika terjadi ledakan hama ulat grayak.</li>
                <li>Biaya pompa irigasi tambahan jika terjadi kekeringan mendadak.</li>
              </ul>
              <div class="alert alert-light border small mb-0">
                <strong>Rumus Fungsional Murni:</strong><br>
                <code>Total Modal = Biaya Produksi Disesuaikan + (Biaya Disesuaikan × 15%)</code>
              </div>
            </div>
          </div>
        </div>

      </div>

      <!-- SIMULASI ARUS KAS BERTAHAP SECARA REKURSIF (FP RECURSION PROOF) -->
      <div class="card card-custom p-4 mb-4 border-start border-4 border-info">
        <h5 class="fw-bold text-dark mb-1">
          <i class="bi bi-clock-history text-info me-2"></i> Simulasi Arus Kas Bertahap (Hasil Eksekusi Fungsi Rekursif FP)
        </h5>
        <p class="small text-muted mb-3">
          Fungsi rekursif <code>simulateStagedCashFlow</code> menelusuri pengeluaran modal per tahapan tanam untuk mendeteksi apakah petani kehabisan uang kas di tengah jalan sebelum panen.
        </p>

        <div class="table-responsive">
          <table class="table table-bordered align-middle">
            <thead class="table-light">
              <tr class="small text-muted">
                <th class="text-center" style="width: 50px;">Tahap</th>
                <th>Nama Tahapan Operasional</th>
                <th class="text-end">Biaya Dikeluarkan</th>
                <th class="text-end">Sisa Saldo Kas</th>
                <th class="text-center" style="width: 140px;">Status Kas</th>
              </tr>
            </thead>
            <tbody>
              $milestoneRows
            </tbody>
          </table>
        </div>
      </div>

      <!-- TABEL RINCIAN DYNAMIC PRICING -->
      <div class="card card-custom p-4">
        <h5 class="fw-bold text-dark border-bottom pb-2 mb-3">
          <i class="bi bi-table text-primary me-2"></i> Rincian Seluruh Produk Setelah Dynamic Pricing (Inflasi ${plan.inflationPct}% & Diskon Benih ${plan.seedDiscountPct}%)
        </h5>
        <div class="table-responsive">
          <table class="table table-hover table-sm align-middle">
            <thead class="table-light small">
              <tr>
                <th class="text-center">No</th>
                <th>Nama Produk</th>
                <th>Kategori</th>
                <th class="text-center">Jumlah</th>
                <th class="text-end">Harga Dasar</th>
                <th class="text-end">Harga Dinamis</th>
                <th class="text-end">Subtotal</th>
                <th class="text-end">Efek Penyesuaian</th>
              </tr>
            </thead>
            <tbody>
              $itemDetailsRows
            </tbody>
          </table>
        </div>
      </div>

    </div>
    """
  }

  // ==========================================================================
  // 2. HALAMAN KELOLA SARANA PRODUKSI (CRUD PRODUK / BARANG PERTANIAN)
  // ==========================================================================
  def productsPage(products: List[Product], messageOpt: Option[String] = None): String = {

    val alertHtml = messageOpt.map { msg =>
      s"""
      <div class="alert alert-success alert-dismissible fade show" role="alert">
        <i class="bi bi-check-circle-fill me-2"></i> $msg
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
      """
    }.getOrElse("")

    val rowsHtml = products.zipWithIndex.map { case (p, idx) =>
      val icon = p.category match {
        case "Benih" => "🌱"
        case "Pupuk" => "🧪"
        case "Pestisida" => "🛡️"
        case "Tenaga Kerja" => "🧑‍🌾"
        case _ => "📦"
      }
      val badgeColor = p.category match {
        case "Benih" => "bg-success"
        case "Pupuk" => "bg-primary"
        case "Pestisida" => "bg-warning text-dark"
        case "Tenaga Kerja" => "bg-info text-dark"
        case _ => "bg-secondary"
      }

      s"""
      <tr>
        <td class="text-center align-middle">${idx + 1}</td>
        <td class="align-middle">
          <strong>$icon ${p.name}</strong>
          <br><small class="text-muted">${p.description}</small>
        </td>
        <td class="align-middle"><span class="badge $badgeColor">${p.category}</span></td>
        <td class="align-middle text-center">${p.unit}</td>
        <td class="align-middle text-end currency-text fw-bold">Rp ${FunctionalCore.formatCurrency(p.basePrice)}</td>
        <td class="align-middle text-center">${p.stock}</td>
        <td class="align-middle text-center">
          <div class="btn-group btn-group-sm">
            <!-- TOMBOL EDIT (MEMICU MODAL) -->
            <button class="btn btn-outline-primary" data-bs-toggle="modal" data-bs-target="#editModal${p.id}">
              <i class="bi bi-pencil-square"></i> Edit
            </button>
            <!-- TOMBOL HAPUS -->
            <form action="/products/delete/${p.id}" method="POST" class="d-inline" onsubmit="return confirm('Apakah Anda yakin ingin menghapus produk ini?');">
              <button type="submit" class="btn btn-outline-danger">
                <i class="bi bi-trash"></i> Hapus
              </button>
            </form>
          </div>
        </td>
      </tr>

      <!-- MODAL EDIT PRODUK -->
      <div class="modal fade" id="editModal${p.id}" tabindex="-1">
        <div class="modal-dialog">
          <div class="modal-content">
            <form action="/products/edit/${p.id}" method="POST">
              <div class="modal-header bg-primary text-white">
                <h5 class="modal-title fw-bold"><i class="bi bi-pencil-square me-2"></i>Edit Sarana Produksi</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
              </div>
              <div class="modal-body">
                <div class="mb-3">
                  <label class="form-label fw-bold">Nama Produk / Sarana:</label>
                  <input type="text" class="form-control" name="name" value="${p.name}" required>
                </div>
                <div class="row g-2 mb-3">
                  <div class="col-6">
                    <label class="form-label fw-bold">Kategori:</label>
                    <select class="form-select" name="category" required>
                      <option value="Benih" ${if (p.category == "Benih") "selected" else ""}>Benih Jagung</option>
                      <option value="Pupuk" ${if (p.category == "Pupuk") "selected" else ""}>Pupuk Tanaman</option>
                      <option value="Pestisida" ${if (p.category == "Pestisida") "selected" else ""}>Pestisida & Obat</option>
                      <option value="Tenaga Kerja" ${if (p.category == "Tenaga Kerja") "selected" else ""}>Tenaga Kerja / Operasional</option>
                    </select>
                  </div>
                  <div class="col-6">
                    <label class="form-label fw-bold">Satuan:</label>
                    <input type="text" class="form-control" name="unit" value="${p.unit}" placeholder="Kg, Liter, Zak, HOK" required>
                  </div>
                </div>
                <div class="row g-2 mb-3">
                  <div class="col-6">
                    <label class="form-label fw-bold">Harga Dasar Satuan (Rp):</label>
                    <input type="number" step="any" min="0" class="form-control fw-bold currency-text" name="basePrice" value="${p.basePrice}" required>
                  </div>
                  <div class="col-6">
                    <label class="form-label fw-bold">Stok Tersedia:</label>
                    <input type="number" step="any" min="0" class="form-control" name="stock" value="${p.stock}" required>
                  </div>
                </div>
                <div class="mb-3">
                  <label class="form-label fw-bold">Deskripsi / Spesifikasi:</label>
                  <textarea class="form-control" name="description" rows="2">${p.description}</textarea>
                </div>
              </div>
              <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Batal</button>
                <button type="submit" class="btn btn-primary fw-bold">Simpan Perubahan</button>
              </div>
            </form>
          </div>
        </div>
      </div>
      """
    }.mkString("\n")

    val content = s"""
    $alertHtml

    <div class="card card-custom p-4">
      <div class="d-flex justify-content-between align-items-center border-bottom pb-3 mb-4">
        <div>
          <h3 class="fw-bold text-dark mb-1">
            <i class="bi bi-box-seam-fill text-success me-2"></i> Katalog Sarana Produksi Pertanian (CRUD Produk)
          </h3>
          <p class="text-muted mb-0">Kelola daftar benih unggul, pupuk, pestisida, dan tenaga kerja operasional yang dapat dibeli atau dialokasikan.</p>
        </div>
        <!-- TOMBOL TAMBAH PRODUK BARU -->
        <button class="btn btn-agri btn-lg px-4" data-bs-toggle="modal" data-bs-target="#createModal">
          <i class="bi bi-plus-circle-fill me-2"></i> Tambah Sarana Produksi
        </button>
      </div>

      <!-- TABEL DAFTAR PRODUK DARI SQLITE -->
      <div class="table-responsive">
        <table class="table table-hover table-bordered align-middle">
          <thead class="table-light">
            <tr class="small text-muted">
              <th class="text-center" style="width: 40px;">No</th>
              <th>Nama Sarana Produksi</th>
              <th>Kategori</th>
              <th class="text-center">Satuan</th>
              <th class="text-end">Harga Satuan Standar</th>
              <th class="text-center">Stok</th>
              <th class="text-center" style="width: 150px;">Aksi</th>
            </tr>
          </thead>
          <tbody>
            $rowsHtml
          </tbody>
        </table>
      </div>
    </div>

    <!-- MODAL TAMBAH PRODUK BARU (CREATE) -->
    <div class="modal fade" id="createModal" tabindex="-1">
      <div class="modal-dialog">
        <div class="modal-content">
          <form action="/products/create" method="POST">
            <div class="modal-header bg-success text-white">
              <h5 class="modal-title fw-bold"><i class="bi bi-plus-circle me-2"></i>Tambah Sarana Produksi Baru</h5>
              <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
              <div class="mb-3">
                <label class="form-label fw-bold">Nama Produk / Sarana Produksi:</label>
                <input type="text" class="form-control" name="name" placeholder="Contoh: Benih Jagung Hibrida BISI 2" required>
              </div>
              <div class="row g-2 mb-3">
                <div class="col-6">
                  <label class="form-label fw-bold">Kategori:</label>
                  <select class="form-select" name="category" required>
                    <option value="Benih">🌱 Benih Jagung</option>
                    <option value="Pupuk">🧪 Pupuk Tanaman</option>
                    <option value="Pestisida">🛡️ Pestisida & Obat</option>
                    <option value="Tenaga Kerja">🧑‍🌾 Tenaga Kerja / Alat</option>
                  </select>
                </div>
                <div class="col-6">
                  <label class="form-label fw-bold">Satuan:</label>
                  <input type="text" class="form-control" name="unit" placeholder="Kg / Zak / Liter / HOK" required>
                </div>
              </div>
              <div class="row g-2 mb-3">
                <div class="col-6">
                  <label class="form-label fw-bold">Harga Satuan Standar (Rp):</label>
                  <input type="number" step="any" min="0" class="form-control fw-bold currency-text" name="basePrice" placeholder="100000" required>
                </div>
                <div class="col-6">
                  <label class="form-label fw-bold">Stok Awal:</label>
                  <input type="number" step="any" min="0" class="form-control" name="stock" value="100" required>
                </div>
              </div>
              <div class="mb-3">
                <label class="form-label fw-bold">Deskripsi / Catatan Petani:</label>
                <textarea class="form-control" name="description" rows="2" placeholder="Keterangan singkat spesifikasi produk"></textarea>
              </div>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Batal</button>
              <button type="submit" class="btn btn-agri fw-bold">Simpan ke Database</button>
            </div>
          </form>
        </div>
      </div>
    </div>
    """

    layout("Katalog Produk (CRUD)", "produk", content)
  }

  // ==========================================================================
  // 3. HALAMAN RIWAYAT RENCANA TERPANEN / TERSIMPAN
  // ==========================================================================
  def plansHistoryPage(plans: List[ProductionPlan], messageOpt: Option[String] = None): String = {
    val alertHtml = messageOpt.map { msg =>
      s"""
      <div class="alert alert-success alert-dismissible fade show" role="alert">
        <i class="bi bi-check-circle-fill me-2"></i> $msg
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
      """
    }.getOrElse("")

    val rowsHtml = if (plans.isEmpty) {
      """
      <tr>
        <td colspan="7" class="text-center py-4 text-muted">
          <i class="bi bi-inbox fs-2 d-block mb-2"></i>
          Belum ada rencana tanam yang tersimpan di database. Silakan buat simulasi di halaman Perencanaan!
        </td>
      </tr>
      """
    } else {
      plans.zipWithIndex.map { case (p, idx) =>
        s"""
        <tr>
          <td class="text-center">${idx + 1}</td>
          <td><strong>${p.planName}</strong></td>
          <td class="text-center">${p.landAreaHa} Ha</td>
          <td class="text-end currency-text">Rp ${FunctionalCore.formatCurrency(p.initialCapital)}</td>
          <td class="text-center">+${p.inflationPct}% / -${p.seedDiscountPct}%</td>
          <td class="text-center small text-muted">${p.createdAt}</td>
          <td class="text-center">
            <div class="btn-group btn-group-sm">
              <a href="/plans/view/${p.id}" class="btn btn-outline-success">
                <i class="bi bi-eye"></i> Buka Detail
              </a>
              <form action="/plans/delete/${p.id}" method="POST" class="d-inline" onsubmit="return confirm('Apakah Anda yakin ingin menghapus riwayat rencana ini?');">
                <button type="submit" class="btn btn-outline-danger">
                  <i class="bi bi-trash"></i> Hapus
                </button>
              </form>
            </div>
          </td>
        </tr>
        """
      }.mkString("\n")
    }

    val content = s"""
    $alertHtml

    <div class="card card-custom p-4">
      <div class="d-flex justify-content-between align-items-center border-bottom pb-3 mb-4">
        <div>
          <h3 class="fw-bold text-dark mb-1">
            <i class="bi bi-journal-bookmark-fill text-success me-2"></i> Riwayat Rencana Tanam Tersimpan
          </h3>
          <p class="text-muted mb-0">Seluruh simulasi yang telah Anda simpan tersimpan secara aman di database SQLite <code>cornplan.db</code>.</p>
        </div>
        <a href="/" class="btn btn-agri">
          <i class="bi bi-plus-lg me-1"></i> Buat Simulasi Baru
        </a>
      </div>

      <div class="table-responsive">
        <table class="table table-hover table-bordered align-middle">
          <thead class="table-light">
            <tr class="small text-muted">
              <th class="text-center" style="width: 40px;">No</th>
              <th>Nama Rencana</th>
              <th class="text-center">Luas Lahan</th>
              <th class="text-end">Modal Awal</th>
              <th class="text-center">Inflasi / Diskon</th>
              <th class="text-center">Waktu Simpan</th>
              <th class="text-center" style="width: 170px;">Aksi</th>
            </tr>
          </thead>
          <tbody>
            $rowsHtml
          </tbody>
        </table>
      </div>
    </div>
    """

    layout("Riwayat Rencana", "riwayat", content)
  }
}
