package cornplan.web

import cornplan.model.*
import cornplan.functional.FunctionalCore

object ViewTemplates {

  private def escapeHtml(text: String): String = {
    Option(text)
      .getOrElse("")
      .replace("&", "&amp;")
      .replace("<", "&lt;")
      .replace(">", "&gt;")
      .replace("\"", "&quot;")
      .replace("'", "&#39;")
  }

  private def userMenuHtml(currentUser: Option[Account]): String = {
    currentUser
      .map { account =>
        val displayName = escapeHtml(account.fullName)
        val username = escapeHtml(account.username)
        val role = escapeHtml(account.role)
        s"""
      <div class="ms-auto dropdown">
        <button class="btn btn-outline-light btn-sm dropdown-toggle d-flex align-items-center gap-2" type="button" data-bs-toggle="dropdown" aria-expanded="false">
          <i class="bi bi-person-circle fs-5"></i>
          <span class="d-none d-sm-inline fw-semibold">$displayName</span>
        </button>
        <ul class="dropdown-menu dropdown-menu-end shadow">
          <li>
            <h6 class="dropdown-header mb-1">Masuk sebagai</h6>
            <div class="px-3 pb-2 small">
              <div class="fw-bold text-dark">$displayName</div>
              <div class="text-muted">@$username &middot; $role</div>
            </div>
          </li>
          <li><hr class="dropdown-divider"></li>
          <li>
            <form action="/logout" method="POST" class="px-3 pb-2">
              <button type="submit" class="btn btn-sm btn-outline-danger w-100">
                <i class="bi bi-box-arrow-right me-1"></i> Keluar
              </button>
            </form>
          </li>
        </ul>
      </div>
      """
      }
      .getOrElse("")
  }

  def layout(
      title: String,
      activeTab: String,
      content: String,
      currentUser: Option[Account] = None
  ): String = {
    val userMenu = userMenuHtml(currentUser)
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
      $userMenu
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
        <a class="sidebar-link ${if (activeTab == "simulasi") "active"
      else ""}" href="/" title="Rencana & Simulasi">
          <i class="bi bi-calculator"></i>
          <span class="sidebar-text">Rencana &amp; Simulasi</span>
        </a>
        <a class="sidebar-link ${if (activeTab == "produk") "active"
      else ""}" href="/products" title="Sarana Produksi">
          <i class="bi bi-box-seam"></i>
          <span class="sidebar-text">Sarana Produksi</span>
        </a>
        <a class="sidebar-link ${if (activeTab == "riwayat") "active"
      else ""}" href="/plans" title="Riwayat Rencana">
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

  def loginPage(
      errorOpt: Option[String] = None,
      username: String = "",
      noticeOpt: Option[String] = None
  ): String = {
    val safeUsername = escapeHtml(username)

    val errorHtml = errorOpt
      .map { message =>
        s"""
      <div class="alert alert-danger d-flex align-items-start gap-2 py-2 px-3 mb-3" role="alert">
        <i class="bi bi-exclamation-triangle-fill mt-1"></i>
        <div class="small fw-semibold">${escapeHtml(message)}</div>
      </div>
      """
      }
      .getOrElse("")

    val noticeHtml = noticeOpt
      .map { message =>
        s"""
      <div class="alert alert-success d-flex align-items-start gap-2 py-2 px-3 mb-3" role="alert">
        <i class="bi bi-check-circle-fill mt-1"></i>
        <div class="small fw-semibold">${escapeHtml(message)}</div>
      </div>
      """
      }
      .getOrElse("")

    s"""<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Masuk - CornPlan</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
  <style>
    :root {
      --primary-green: #198754;
      --dark-green: #0f5132;
      --corn-gold: #ffc107;
    }
    body {
      min-height: 100vh;
      margin: 0;
      font-family: 'Segoe UI', system-ui, -apple-system, sans-serif;
      color: #1e293b;
      background:
        radial-gradient(circle at 12% 18%, rgba(255, 193, 7, 0.18), transparent 38%),
        radial-gradient(circle at 88% 82%, rgba(25, 135, 84, 0.20), transparent 42%),
        linear-gradient(135deg, #0b3d25 0%, #0f5132 38%, #198754 100%);
    }
    .login-shell {
      width: 100%;
      max-width: 980px;
      padding: 24px 16px;
    }
    .login-card {
      border: 0;
      border-radius: 22px;
      overflow: hidden;
      box-shadow: 0 24px 70px rgba(4, 30, 18, 0.35);
    }
    .brand-panel {
      background:
        radial-gradient(circle at 20% 15%, rgba(255, 193, 7, 0.22), transparent 40%),
        linear-gradient(150deg, #0f5132 0%, #198754 100%);
      color: #ffffff;
      min-height: 100%;
    }
    .brand-badge {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 64px;
      height: 64px;
      border-radius: 18px;
      background: rgba(255, 255, 255, 0.14);
      border: 1px solid rgba(255, 255, 255, 0.25);
      font-size: 2rem;
    }
    .feature-item {
      display: flex;
      align-items: flex-start;
      gap: 12px;
      padding: 10px 0;
      border-bottom: 1px solid rgba(255, 255, 255, 0.12);
    }
    .feature-item:last-child {
      border-bottom: 0;
    }
    .feature-item i {
      color: var(--corn-gold);
      font-size: 1.1rem;
      margin-top: 2px;
    }
    .form-panel {
      background: #ffffff;
      padding: 48px 42px;
    }
    .login-title {
      font-weight: 800;
      letter-spacing: -0.02em;
    }
    .input-group-text {
      background: #f8fafc;
      border-right: 0;
      color: #64748b;
    }
    .form-control.login-input {
      border-left: 0;
      padding: 12px 14px;
    }
    .form-control.login-input:focus {
      box-shadow: none;
      border-color: #ced4da;
    }
    .input-group:focus-within {
      border-radius: 0.5rem;
      box-shadow: 0 0 0 0.2rem rgba(25, 135, 84, 0.18);
    }
    .input-group:focus-within .input-group-text,
    .input-group:focus-within .form-control {
      border-color: #198754;
    }
    .btn-login {
      background: linear-gradient(135deg, #198754 0%, #0f5132 100%);
      color: #fff;
      font-weight: 700;
      border: 0;
      border-radius: 10px;
      padding: 13px 18px;
      box-shadow: 0 8px 20px rgba(15, 81, 50, 0.25);
      transition: transform 0.15s, box-shadow 0.15s;
    }
    .btn-login:hover {
      color: #fff;
      transform: translateY(-1px);
      box-shadow: 0 12px 26px rgba(15, 81, 50, 0.32);
    }
    .demo-box {
      background: #fffbeb;
      border: 1px dashed #f0c244;
      border-radius: 12px;
      padding: 12px 14px;
    }
    .toggle-password {
      border-left: 0;
      background: #f8fafc;
      color: #64748b;
    }
    @media (max-width: 767.98px) {
      .form-panel {
        padding: 34px 26px;
      }
    }
  </style>
</head>
<body class="d-flex align-items-center justify-content-center">

  <main class="login-shell">
    <div class="card login-card">
      <div class="row g-0">

        <!-- PANEL BRANDING -->
        <div class="col-md-5 brand-panel d-none d-md-flex flex-column justify-content-between p-4 p-lg-5">
          <div>
            <div class="brand-badge mb-4">🌽</div>
            <h2 class="fw-bold mb-2">CornPlan</h2>
            <p class="opacity-75 mb-4" style="line-height: 1.6;">
              Sistem Perencanaan Produksi, Simulasi Anggaran Lahan, dan Mitigasi Risiko Operasional Pertanian Jagung.
            </p>
          </div>
          <div>
            <div class="feature-item">
              <i class="bi bi-calculator-fill"></i>
              <div>
                <div class="fw-semibold">Simulasi Anggaran</div>
                <small class="opacity-75">Hitung kebutuhan modal dan biaya sarana produksi.</small>
              </div>
            </div>
            <div class="feature-item">
              <i class="bi bi-shield-check"></i>
              <div>
                <div class="fw-semibold">Mitigasi Risiko Iklim</div>
                <small class="opacity-75">Cadangan dana 15% untuk cuaca ekstrem.</small>
              </div>
            </div>
            <div class="feature-item">
              <i class="bi bi-graph-up-arrow"></i>
              <div>
                <div class="fw-semibold">Proyeksi Panen &amp; Laba</div>
                <small class="opacity-75">Estimasi hasil panen, omset, dan ROI.</small>
              </div>
            </div>
          </div>
        </div>

        <!-- PANEL FORM LOGIN -->
        <div class="col-md-7 form-panel">
          <div class="mb-4">
            <h3 class="login-title mb-1">Masuk ke CornPlan</h3>
            <p class="text-muted mb-0">Silakan masukkan username dan password akun Anda.</p>
          </div>

          $noticeHtml
          $errorHtml

          <form action="/login" method="POST" autocomplete="on">
            <div class="mb-3">
              <label for="username" class="form-label fw-semibold small text-uppercase text-muted">Username</label>
              <div class="input-group">
                <span class="input-group-text"><i class="bi bi-person"></i></span>
                <input type="text" class="form-control login-input" id="username" name="username"
                       value="$safeUsername" placeholder="Masukkan username" autocomplete="username" autofocus required>
              </div>
            </div>

            <div class="mb-4">
              <label for="password" class="form-label fw-semibold small text-uppercase text-muted">Password</label>
              <div class="input-group">
                <span class="input-group-text"><i class="bi bi-key"></i></span>
                <input type="password" class="form-control login-input" id="password" name="password"
                       placeholder="Masukkan password" autocomplete="current-password" required>
                <button class="btn toggle-password" type="button" id="togglePassword" title="Tampilkan / sembunyikan password" tabindex="-1">
                  <i class="bi bi-eye" id="togglePasswordIcon"></i>
                </button>
              </div>
            </div>

            <button type="submit" class="btn btn-login w-100">
              <i class="bi bi-box-arrow-in-right me-2"></i> Masuk ke Aplikasi
            </button>
          </form>
      </div>
    </div>
  </main>

  <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
  <script>
    (function() {
      const passwordInput = document.getElementById('password');
      const toggleButton = document.getElementById('togglePassword');
      const toggleIcon = document.getElementById('togglePasswordIcon');
      toggleButton.addEventListener('click', function() {
        const isHidden = passwordInput.type === 'password';
        passwordInput.type = isHidden ? 'text' : 'password';
        toggleIcon.className = isHidden ? 'bi bi-eye-slash' : 'bi bi-eye';
      });
    })();
  </script>
</body>
</html>
"""
  }

  def simulationPage(
      products: List[Product],
      reportOpt: Option[FullSimulationReport] = None,
      savedMessage: Option[String] = None,
      currentUser: Option[Account] = None,
      optimizationOpt: Option[HasilOptimasiAnggaran] = None
  ): String = {

    val alertHtml = savedMessage
      .map { msg =>
        s"""
      <div class="alert alert-success alert-dismissible fade show d-flex align-items-center" role="alert">
        <i class="bi bi-check-circle-fill fs-4 me-2"></i>
        <div><strong>Berhasil!</strong> $msg</div>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
      """
      }
      .getOrElse("")

    val initialCapitalDefault =
      reportOpt.map(_.plan.initialCapital.toLong).getOrElse(40000000L)
    val landAreaDefault = reportOpt.map(_.plan.landAreaHa).getOrElse(2.0)
    val inflationDefault = reportOpt.map(_.plan.inflationPct).getOrElse(5.0)
    val seedDiscountDefault =
      reportOpt.map(_.plan.seedDiscountPct).getOrElse(10.0)
    val sellingPriceDefault =
      reportOpt.map(_.plan.sellingPricePerKg.toLong).getOrElse(5500L)
    val planNameDefault =
      reportOpt.map(_.plan.planName).getOrElse("Rencana Tanam Musim Kemarau 1")

    val itemQtyMap: Map[Long, Double] = reportOpt
      .map(_.plan.items.map(i => i.productId -> i.quantity).toMap)
      .getOrElse(Map.empty)

    val productsRowsHtml = products.zipWithIndex
      .map { case (p, idx) =>
        val defaultQty =
          math.max(0, math.floor(itemQtyMap.getOrElse(p.id, 0.0))).toInt
        val badgeColor = p.category match {
          case "Benih"        => "bg-success"
          case "Pupuk"        => "bg-primary"
          case "Pestisida"    => "bg-warning text-dark"
          case "Tenaga Kerja" => "bg-info text-dark"
          case _              => "bg-secondary"
        }

        s"""
      <tr>
        <td class="text-center align-middle">${idx + 1}</td>
        <td class="align-middle">
          <strong>${p.name}</strong>
        </td>
        <td class="align-middle"><span class="badge $badgeColor">${p.category}</span></td>
        <td class="align-middle text-end currency-text">Rp ${FunctionalCore
            .formatCurrency(p.basePrice)}</td>
        <td class="align-middle text-center">${p.unit}</td>
        <td class="align-middle" style="max-width: 150px;">
          <input type="number" step="1" min="0" 
                 name="qty_${p.id}" 
                 id="qty_${p.id}"
                 value="$defaultQty" 
                 class="form-control form-control-sm text-center fw-bold item-qty-input"
                 data-price="${p.basePrice}"
                 data-category="${p.category}">
        </td>
      </tr>
      """
      }
      .mkString("\n")

    // Bagian Laporan Hasil Simulasi (jika form sudah disubmit)
    val resultSectionHtml = reportOpt
      .map { rep =>
        renderSimulationResult(rep, optimizationOpt)
      }
      .getOrElse {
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
    """

    layout("Perencanaan & Simulasi", "simulasi", content, currentUser)
  }

  private def wizardProgress(activeStep: Int): String = {
    def stepBadge(step: Int, label: String, icon: String): String = {
      val active = step == activeStep
      val done = step < activeStep
      val badgeClass =
        if (active) "bg-success text-white border-success"
        else if (done)
          "bg-success-subtle text-success-emphasis border-success-subtle"
        else "bg-light text-muted border-light-subtle"
      val iconHtml =
        if (done) """<i class="bi bi-check-circle-fill me-1"></i>"""
        else s"""<i class="bi $icon me-1"></i>"""
      s"""<span class="badge rounded-pill border px-3 py-2 $badgeClass">$iconHtml$step. $label</span>"""
    }

    s"""
    <div class="card card-custom p-3 mb-4">
      <div class="d-flex align-items-center justify-content-center flex-wrap gap-2">
        ${stepBadge(1, "Data Lahan & Modal", "bi-house-door")}
        <i class="bi bi-arrow-right text-muted"></i>
        ${stepBadge(2, "Sarana Produksi", "bi-box-seam")}
        <i class="bi bi-arrow-right text-muted"></i>
        ${stepBadge(3, "Laporan Analisis", "bi-clipboard-data")}
      </div>
    </div>
    """
  }

  private def wizardAlert(messageOpt: Option[String]): String = {
    messageOpt
      .map { msg =>
        s"""
      <div class="alert alert-success alert-dismissible fade show d-flex align-items-center" role="alert">
        <i class="bi bi-check-circle-fill fs-4 me-2"></i>
        <div><strong>Berhasil!</strong> ${escapeHtml(msg)}</div>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
      """
      }
      .getOrElse("")
  }

  def simulationStep1Page(
      state: SimulationWizardState,
      currentUser: Option[Account] = None
  ): String = {
    val content = s"""
    ${wizardProgress(1)}

    <form action="/simulate/step-1" method="POST" id="step1Form">
      <div class="card card-custom p-4">
        <div class="border-bottom pb-2 mb-3">
          <h4 class="fw-bold text-dark mb-1">
            <span class="step-number">1</span> Data Lahan &amp; Modal Awal
          </h4>
          <small class="text-muted">Isi profil lahan dan modal yang Anda siapkan. Data ini otomatis tersimpan saat Anda lanjut ke halaman berikutnya.</small>
        </div>

        <div class="row g-4">
          <div class="col-lg-6">
            <div class="mb-3">
              <label class="form-label fw-bold">Nama Rencana Tanam:</label>
              <input type="text" class="form-control" name="planName" value="${escapeHtml(
        state.planName
      )}" required>
              <div class="form-text">Beri nama penanda untuk periode tanam ini.</div>
            </div>

            <div class="mb-3">
              <label class="form-label fw-bold">Estimasi Luas Lahan (Hektar / Ha):</label>
              <div class="input-group">
                <input type="number" step="0.1" min="0.1" class="form-control fw-bold" name="landAreaHa" value="${formatQuantity(
        state.landAreaHa
      )}" required>
                <span class="input-group-text bg-light">Hektar (Ha)</span>
              </div>
              <div class="form-text">Contoh: 1 Ha = 10.000 meter persegi.</div>
            </div>

            <div class="mb-3">
              <label class="form-label fw-bold">Modal Awal yang Disiapkan (Rp):</label>
              <div class="input-group">
                <span class="input-group-text bg-light">Rp</span>
                <input type="number" step="100000" min="0" class="form-control fw-bold currency-text" name="initialCapital" value="${state.initialCapital.toLong}" required>
              </div>
              <div class="form-text">Uang kas yang Anda sediakan untuk modal tanam.</div>
            </div>
          </div>

          <div class="col-lg-6">
            <div class="border-bottom pb-2 mb-3">
              <h6 class="fw-bold text-dark mb-0">
                <span class="step-number">2</span> Penyesuaian Harga Pasar (Dynamic Pricing)
              </h6>
            </div>

            <div class="row g-2 mb-3">
              <div class="col-6">
                <label class="form-label fw-semibold small">Kenaikan Harga Pasar (Inflasi %):</label>
                <div class="input-group input-group-sm">
                  <input type="number" step="0.5" class="form-control text-center" name="inflationPct" value="${formatQuantity(
        state.inflationPct
      )}" required>
                  <span class="input-group-text">%</span>
                </div>
                <div class="form-text small">Kenaikan harga barang di toko tani.</div>
              </div>

              <div class="col-6">
                <label class="form-label fw-semibold small">Diskon Kategori Benih (%):</label>
                <div class="input-group input-group-sm">
                  <input type="number" step="0.5" class="form-control text-center text-success fw-bold" name="seedDiscountPct" value="${formatQuantity(
        state.seedDiscountPct
      )}" required>
                  <span class="input-group-text">%</span>
                </div>
                <div class="form-text small">Diskon khusus pembelian benih.</div>
              </div>
            </div>

            <div class="mb-3">
              <label class="form-label fw-bold">Estimasi Harga Jual Jagung Pipil (Rp / Kg):</label>
              <div class="input-group">
                <span class="input-group-text bg-light">Rp</span>
                <input type="number" step="100" min="1000" class="form-control fw-bold currency-text" name="sellingPricePerKg" value="${state.sellingPricePerKg.toLong}" required>
                <span class="input-group-text bg-light">/ Kg</span>
              </div>
              <div class="form-text">Harga jual jagung pipil saat panen (rata-rata Rp 5.000 - Rp 6.000 / Kg).</div>
            </div>
          </div>
        </div>

        <div class="border-top pt-3 mt-2 d-flex flex-wrap justify-content-end gap-2">
          <a href="/plans" class="btn btn-outline-secondary">
            <i class="bi bi-clock-history me-1"></i> Lihat Riwayat Rencana
          </a>
          <button type="submit" class="btn btn-agri btn-lg px-4 shadow-sm">
            Lanjut ke Sarana Produksi <i class="bi bi-arrow-right ms-1"></i>
          </button>
        </div>
      </div>
    </form>
    """

    layout("Langkah 1 - Data Lahan", "simulasi", content, currentUser)
  }

  def simulationStep2Page(
      products: List[Product],
      state: SimulationWizardState,
      currentUser: Option[Account] = None,
      savedMessage: Option[String] = None
  ): String = {
    val rowsHtml = products.zipWithIndex
      .map { case (product, idx) =>
        val qty = math.max(
          0,
          math.floor(state.quantities.getOrElse(product.id, 0.0)).toInt
        )
        val badgeColor = product.category match {
          case "Benih"        => "bg-success"
          case "Pupuk"        => "bg-primary"
          case "Pestisida"    => "bg-warning text-dark"
          case "Tenaga Kerja" => "bg-info text-dark"
          case _              => "bg-secondary"
        }

        s"""
      <tr>
        <td class="text-center align-middle">${idx + 1}</td>
        <td class="align-middle"><strong>${escapeHtml(
            product.name
          )}</strong></td>
        <td class="align-middle"><span class="badge $badgeColor">${escapeHtml(
            product.category
          )}</span></td>
        <td class="align-middle text-end currency-text">Rp ${FunctionalCore
            .formatCurrency(product.basePrice)}</td>
        <td class="align-middle text-center">${escapeHtml(product.unit)}</td>
        <td class="align-middle" style="max-width: 150px;">
          <input type="number" step="1" min="0"
                 name="qty_${product.id}"
                 id="qty_${product.id}"
                 value="$qty"
                 class="form-control form-control-sm text-center fw-bold item-qty-input"
                 data-price="${product.basePrice}"
                 data-category="${escapeHtml(product.category)}">
        </td>
      </tr>
      """
      }
      .mkString("\n")

    val content = s"""
    ${wizardAlert(savedMessage)}
    ${wizardProgress(2)}

    <div class="card card-custom p-3 mb-3">
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
        <div>
          <span class="badge bg-success-subtle text-success-emphasis px-3 py-1 mb-1">Data Lahan Tersimpan</span>
          <div class="fw-bold text-dark">${escapeHtml(state.planName)}</div>
          <small class="text-muted">
            Luas Lahan: <strong>${formatQuantity(
        state.landAreaHa
      )} Ha</strong> |
            Modal Awal: <strong>Rp ${FunctionalCore.formatCurrency(
        state.initialCapital
      )}</strong> |
            Inflasi: <strong>${formatQuantity(state.inflationPct)}%</strong> |
            Diskon Benih: <strong>${formatQuantity(state.seedDiscountPct)}%</strong>
          </small>
        </div>
        <a href="/simulate/step-1" class="btn btn-sm btn-outline-secondary">
          <i class="bi bi-pencil-square me-1"></i> Ubah Data Lahan
        </a>
      </div>
    </div>

    <form action="/simulate/step-2" method="POST" id="step2Form">
      <div class="card card-custom p-4">
        <div class="d-flex justify-content-between align-items-center border-bottom pb-2 mb-3">
          <div>
            <h4 class="fw-bold text-dark mb-1">
              <span class="step-number">3</span> Pilih Kebutuhan Sarana Produksi
            </h4>
            <small class="text-muted">Masukkan jumlah kebutuhan dalam satuan unit bulat. Kosongkan bila tidak dibutuhkan.</small>
          </div>
          <a href="/products" class="btn btn-sm btn-outline-success">
            <i class="bi bi-plus-circle me-1"></i> Tambah Produk Baru
          </a>
        </div>

        <div class="table-responsive" style="max-height: 520px; overflow-y: auto;">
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
              $rowsHtml
            </tbody>
          </table>
        </div>

        <div class="mt-4 pt-2 border-top d-flex flex-wrap justify-content-between gap-2">
          <a href="/simulate/step-1" class="btn btn-outline-secondary btn-lg px-4">
            <i class="bi bi-arrow-left me-1"></i> Kembali ke Data Lahan
          </a>
          <button type="submit" class="btn btn-agri btn-lg px-4 py-3 shadow">
            <i class="bi bi-play-circle-fill me-2 fs-5"></i> Hitung &amp; Lihat Laporan <i class="bi bi-arrow-right ms-1"></i>
          </button>
        </div>
      </div>
    </form>
    """

    layout("Langkah 2 - Sarana Produksi", "simulasi", content, currentUser)
  }

  def simulationReportPage(
      report: FullSimulationReport,
      optimizationOpt: Option[HasilOptimasiAnggaran] = None,
      currentUser: Option[Account] = None,
      savedMessage: Option[String] = None,
      optimizationOptions: List[HasilOptimasiAnggaran] = Nil
  ): String = {
    val options =
      if (optimizationOptions.nonEmpty) optimizationOptions
      else optimizationOpt.toList

    val optimizationHtml =
      if (options.nonEmpty) Some(renderOptimasiOptions(options))
      else None

    val actionBar = s"""
    <div class="card card-custom p-3 mb-4 border-start border-4 border-success">
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
        <div class="small text-muted">
          <i class="bi bi-info-circle me-1"></i>
          Ingin mengubah isian? Data lahan dan sarana produksi Anda masih tersimpan.
        </div>
        <a href="/simulate/step-2" class="btn btn-outline-secondary">
          <i class="bi bi-arrow-left me-1"></i> Edit Sarana Produksi
        </a>
      </div>
    </div>
    """

    val content = s"""
    ${wizardAlert(savedMessage)}
    ${wizardProgress(3)}
    $actionBar
    ${renderSimulationResult(report, None, optimizationHtml)}
    """

    layout("Langkah 3 - Laporan Analisis", "simulasi", content, currentUser)
  }


  private def formatQuantity(value: Double): String = {
    if (math.abs(value - math.rint(value)) < 0.005) f"${math.rint(value)}%.0f"
    else f"$value%.2f"
  }

  private def formatUnitQuantity(value: Double): String = {
    math.max(0L, math.floor(value).toLong).toString
  }

  private def kategoriBadgeClass(kategori: String): String = kategori match {
    case "Benih"        => "bg-success"
    case "Pupuk"        => "bg-primary"
    case "Pestisida"    => "bg-warning text-dark"
    case "Tenaga Kerja" => "bg-info text-dark"
    case _              => "bg-secondary"
  }

  private def renderOptimasiAnggaran(hasil: HasilOptimasiAnggaran): String = {
    hasil.mode match {
      case ModeOptimasi.PenyelamatAnggaran => renderPenyelamatAnggaran(hasil)
      case ModeOptimasi.OptimasiSurplus    => renderOptimasiSurplus(hasil)
    }
  }


  private def renderPenyelamatAnggaran(hasil: HasilOptimasiAnggaran): String = {
    val totalBiayaAwal =
      hasil.items.map(item => item.hargaSatuan * item.jumlahAwal).sum
    val cadanganRisikoIklimAwal =
      FunctionalCore.calculateClimateRiskBuffer(totalBiayaAwal)
    val totalKebutuhanAwal = totalBiayaAwal + cadanganRisikoIklimAwal
    val totalSaranaRekomendasi = hasil.totalBiayaSaranaRekomendasi
    val itemDisesuaikan = hasil.items.filter(_.isDisesuaikan)

    val rows = if (itemDisesuaikan.isEmpty) {
      """<tr><td colspan="8" class="text-center text-muted py-3">Tidak ada kuantitas yang perlu dipangkas.</td></tr>"""
    } else {
      itemDisesuaikan.zipWithIndex
        .map { case (item, idx) =>
          val statusBadge =
            if (item.jumlahRekomendasi <= 0.0) {
              """<span class="badge bg-danger mb-1">Dihilangkan</span>"""
            } else {
              """<span class="badge bg-warning text-dark mb-1">Dipangkas</span>"""
            }
          s"""
        <tr class="${if (item.jumlahRekomendasi <= 0.0) "table-danger"
            else "table-warning"}">
          <td class="text-center">${idx + 1}</td>
          <td><strong>${escapeHtml(item.nama)}</strong></td>
          <td><span class="badge ${kategoriBadgeClass(
              item.kategori
            )}">${escapeHtml(item.kategori)}</span></td>
          <td class="text-end currency-text">Rp ${FunctionalCore.formatCurrency(
              item.hargaSatuan
            )}</td>
          <td class="text-center">${item.jumlahAwal}</td>
          <td class="text-center fw-bold text-danger">
            $statusBadge<br>${item.jumlahRekomendasi}
          </td>
          <td class="text-end currency-text fw-bold">Rp ${FunctionalCore
              .formatCurrency(item.subtotalRekomendasi)}</td>
          <td class="text-center"><span class="badge bg-secondary">${item.skorPrioritas}</span></td>
        </tr>
        """
        }
        .mkString("\n")
    }

    s"""
    <div class="card card-custom p-4 mb-4 border-start border-4 border-danger">
      <div class="d-flex justify-content-between align-items-start border-bottom pb-2 mb-3">
        <div>
          <span class="badge bg-danger-subtle text-danger-emphasis px-3 py-1 mb-1">Auto-Optimizer</span>
          <h5 class="fw-bold text-dark mb-1">
            <i class="bi bi-shield-exclamation text-danger me-2"></i> Rekomendasi Paket Anggaran Optimal
          </h5>
          <small class="text-muted">Mode Penyelamat Anggaran: kuantitas dipangkas mulai dari rasio efisiensi tertinggi hingga biaya sarana + cadangan risiko iklim masuk ke dalam batas modal.</small>
        </div>
        <span class="badge bg-danger px-3 py-2">Penyelamat Anggaran</span>
      </div>

      <div class="alert alert-warning d-flex align-items-start gap-2 py-2 px-3 mb-3" role="alert">
        <i class="bi bi-exclamation-triangle-fill mt-1"></i>
        <div class="small fw-semibold">
          Total kebutuhan awal <strong>Rp ${FunctionalCore.formatCurrency(
        totalKebutuhanAwal
      )}</strong>
          (biaya sarana Rp ${FunctionalCore.formatCurrency(
        totalBiayaAwal
      )} + cadangan risiko iklim 15% Rp ${FunctionalCore.formatCurrency(
        cadanganRisikoIklimAwal
      )})
          melebihi modal awal. Tabel di bawah hanya menampilkan sarana yang kuantitasnya disesuaikan agar
          biaya sarana + cadangan risiko iklim kembali masuk ke dalam batas modal.
        </div>
      </div>

      <div class="table-responsive">
        <table class="table table-bordered table-sm align-middle">
          <thead class="table-light small">
            <tr>
              <th class="text-center" style="width: 40px;">No</th>
              <th>Nama Produk</th>
              <th>Kategori</th>
              <th class="text-end">Harga Satuan</th>
              <th class="text-center">Kebutuhan Awal</th>
              <th class="text-center">Rekomendasi</th>
              <th class="text-end">Subtotal Rekomendasi</th>
              <th class="text-center">Skor</th>
            </tr>
          </thead>
          <tbody>
            $rows
          </tbody>
        </table>
      </div>

      <div class="row g-3 mt-1">
        <div class="col-md-4">
          <div class="card p-3 border-0 bg-light h-100">
            <div class="text-muted small fw-semibold">Total Kebutuhan Awal (Sarana + Cadangan 15%)</div>
            <div class="fs-5 fw-bold text-secondary currency-text">Rp ${FunctionalCore
        .formatCurrency(totalKebutuhanAwal)}</div>
          </div>
        </div>
        <div class="col-md-4">
          <div class="card p-3 border-0 bg-light h-100 border-start border-3 border-danger">
            <div class="text-muted small fw-semibold">Total Kebutuhan Setelah Optimasi</div>
            <div class="fs-5 fw-bold text-danger currency-text">Rp ${FunctionalCore
        .formatCurrency(hasil.totalBiayaRekomendasi)}</div>
            <div class="small text-muted mt-1">
              Sarana Rp ${FunctionalCore.formatCurrency(
        totalSaranaRekomendasi
      )} + cadangan Rp ${FunctionalCore.formatCurrency(
        hasil.cadanganRisikoIklim
      )}
            </div>
          </div>
        </div>
        <div class="col-md-4">
          <div class="card p-3 border-0 bg-light h-100 border-start border-3 border-success">
            <div class="text-muted small fw-semibold">Sisa Kas</div>
            <div class="fs-5 fw-bold text-success currency-text">Rp ${FunctionalCore
        .formatCurrency(hasil.sisaKas)}</div>
          </div>
        </div>
      </div>

      <small class="text-muted d-block mt-2">Perhitungan ini sudah menyertakan cadangan risiko iklim 15% sebagai biaya wajib, sehingga mode optimasi selalu sinkron dengan banner status modal di atas.</small>

      <div class="alert alert-light border mt-3 mb-0 small">
        <i class="bi bi-info-circle-fill text-primary me-1"></i>
        <strong>Catatan Efisiensi:</strong> ${escapeHtml(
        hasil.catatanEfisiensi
      )}
      </div>
    </div>
    """
  }

  private def renderOptimasiSurplus(hasil: HasilOptimasiAnggaran): String = {
    val totalBiayaAwal =
      hasil.items.map(item => item.hargaSatuan * item.jumlahAwal).sum
    val cadanganRisikoIklimAwal =
      FunctionalCore.calculateClimateRiskBuffer(totalBiayaAwal)
    val totalKebutuhanAwal = totalBiayaAwal + cadanganRisikoIklimAwal
    val totalSaranaRekomendasi = hasil.totalBiayaSaranaRekomendasi
    val itemDitambah = hasil.items.filter(item =>
      item.jumlahRekomendasi > item.jumlahAwal + 0.0001
    )

    val rows = if (itemDitambah.isEmpty) {
      """<tr><td colspan="8" class="text-center text-muted py-3">Seluruh stok katalog untuk kategori prioritas sudah terpenuhi, sehingga belum ada penambahan kuantitas yang disarankan.</td></tr>"""
    } else {
      itemDitambah.zipWithIndex
        .map { case (item, idx) =>
          s"""
        <tr>
          <td class="text-center">${idx + 1}</td>
          <td><strong>${escapeHtml(item.nama)}</strong></td>
          <td><span class="badge ${kategoriBadgeClass(
              item.kategori
            )}">${escapeHtml(item.kategori)}</span></td>
          <td class="text-end currency-text">Rp ${FunctionalCore.formatCurrency(
              item.hargaSatuan
            )}</td>
          <td class="text-center">${item.jumlahAwal}</td>
          <td class="text-center fw-bold text-success">
            <span class="badge bg-success mb-1">Ditambah</span><br>+${item.selisihJumlah}
          </td>
          <td class="text-center fw-bold">${item.jumlahRekomendasi}</td>
          <td class="text-end currency-text fw-bold">Rp ${FunctionalCore
              .formatCurrency(item.subtotalRekomendasi)}</td>
        </tr>
        """
        }
        .mkString("\n")
    }

    s"""
    <div class="card card-custom p-4 mb-4 border-start border-4 border-success">
      <div class="d-flex justify-content-between align-items-start border-bottom pb-2 mb-3">
        <div>
          <span class="badge bg-success-subtle text-success-emphasis px-3 py-1 mb-1">Auto-Optimizer</span>
          <h5 class="fw-bold text-dark mb-1">
            <i class="bi bi-graph-up-arrow text-success me-2"></i> Rekomendasi Paket Anggaran Optimal
          </h5>
          <small class="text-muted">Mode Optimasi Surplus &mdash; Saran Pemanfaatan Sisa Kas: seluruh kebutuhan awal dipertahankan 100%, sisa kas dialokasikan ke sarana prioritas tinggi sesuai stok katalog.</small>
        </div>
        <span class="badge bg-success px-3 py-2">Optimasi Surplus</span>
      </div>

      <div class="alert alert-success d-flex align-items-start gap-2 py-2 px-3 mb-3" role="alert">
        <i class="bi bi-cash-coin mt-1"></i>
        <div class="small fw-semibold">
          Total kebutuhan awal <strong>Rp ${FunctionalCore.formatCurrency(
        totalKebutuhanAwal
      )}</strong>
          (biaya sarana Rp ${FunctionalCore.formatCurrency(
        totalBiayaAwal
      )} + cadangan risiko iklim 15% Rp ${FunctionalCore.formatCurrency(
        cadanganRisikoIklimAwal
      )})
          masih berada di dalam modal awal. Sisa kas setelah cadangan risiko iklim dimanfaatkan untuk
          menambah stok Benih/Pupuk agar potensi hasil panen lebih optimal.
        </div>
      </div>

      <div class="table-responsive">
        <table class="table table-bordered table-sm align-middle">
          <thead class="table-light small">
            <tr>
              <th class="text-center" style="width: 40px;">No</th>
              <th>Nama Produk</th>
              <th>Kategori</th>
              <th class="text-end">Harga Satuan</th>
              <th class="text-center">Kebutuhan Awal</th>
              <th class="text-center">Tambahan</th>
              <th class="text-center">Rekomendasi Akhir</th>
              <th class="text-end">Subtotal Rekomendasi</th>
            </tr>
          </thead>
          <tbody>
            $rows
          </tbody>
        </table>
      </div>

      <div class="row g-3 mt-1">
        <div class="col-md-4">
          <div class="card p-3 border-0 bg-light h-100">
            <div class="text-muted small fw-semibold">Total Kebutuhan Awal (Sarana + Cadangan 15%)</div>
            <div class="fs-5 fw-bold text-secondary currency-text">Rp ${FunctionalCore
        .formatCurrency(totalKebutuhanAwal)}</div>
          </div>
        </div>
        <div class="col-md-4">
          <div class="card p-3 border-0 bg-light h-100 border-start border-3 border-primary">
            <div class="text-muted small fw-semibold">Total Kebutuhan Setelah Optimasi</div>
            <div class="fs-5 fw-bold text-primary currency-text">Rp ${FunctionalCore
        .formatCurrency(hasil.totalBiayaRekomendasi)}</div>
            <div class="small text-muted mt-1">
              Sarana Rp ${FunctionalCore.formatCurrency(
        totalSaranaRekomendasi
      )} + cadangan Rp ${FunctionalCore.formatCurrency(
        hasil.cadanganRisikoIklim
      )}
            </div>
          </div>
        </div>
        <div class="col-md-4">
          <div class="card p-3 border-0 bg-light h-100 border-start border-3 border-success">
            <div class="text-muted small fw-semibold">Sisa Kas Akhir</div>
            <div class="fs-5 fw-bold text-success currency-text">Rp ${FunctionalCore
        .formatCurrency(hasil.sisaKas)}</div>
          </div>
        </div>
      </div>

      <small class="text-muted d-block mt-2">Tabel menampilkan subtotal sarana produksi; cadangan risiko iklim 15% dihitung dari total sarana setelah optimasi dan sudah termasuk pada total kebutuhan di atas.</small>

      <div class="alert alert-light border mt-3 mb-0 small">
        <i class="bi bi-info-circle-fill text-primary me-1"></i>
        <strong>Catatan Efisiensi:</strong> ${escapeHtml(
        hasil.catatanEfisiensi
      )}
      </div>
    </div>
    """
  }

  private def modeBadgeHtml(mode: ModeOptimasi): String = mode match {
    case ModeOptimasi.PenyelamatAnggaran =>
      """<span class="badge bg-danger px-3 py-2">Penyelamat Anggaran</span>"""
    case ModeOptimasi.OptimasiSurplus =>
      """<span class="badge bg-success px-3 py-2">Optimasi Surplus</span>"""
  }

  private def strategiVisual(
      strategi: StrategiOptimasi
  ): (String, String, String) = strategi match {
    case StrategiOptimasi.ProteksiLapangan =>
      ("bi-shield-check", "text-primary", "border-primary")
    case StrategiOptimasi.EfisiensiEkonomis =>
      ("bi-graph-up-arrow", "text-success", "border-success")
    case StrategiOptimasi.SkalaProporsional =>
      ("bi-sliders", "text-warning", "border-warning")
  }

  private def renderOptimasiOptions(
      options: List[HasilOptimasiAnggaran]
  ): String = {
    val mode = options.head.mode

    val tabs = options.zipWithIndex
      .map { case (opsi, idx) =>
        val activeClass = if (idx == 0) "active" else ""
        val selected = if (idx == 0) "true" else "false"
        val (icon, color, _) = strategiVisual(opsi.strategi)
        s"""
      <li class="nav-item" role="presentation">
        <button class="nav-link $activeClass fw-semibold" id="strategi-tab-$idx"
                data-bs-toggle="pill" data-bs-target="#strategi-pane-$idx"
                type="button" role="tab" aria-controls="strategi-pane-$idx" aria-selected="$selected">
          <i class="bi $icon $color me-1"></i> ${escapeHtml(opsi.judulStrategi)}
          <span class="badge bg-light text-dark ms-1">Rp ${FunctionalCore
            .formatCurrency(opsi.totalBiayaRekomendasi)}</span>
        </button>
      </li>
      """
      }
      .mkString("\n")

    val panes = options.zipWithIndex
      .map { case (opsi, idx) =>
        val activeClass = if (idx == 0) "show active" else ""
        s"""
      <div class="tab-pane fade $activeClass" id="strategi-pane-$idx" role="tabpanel"
           aria-labelledby="strategi-tab-$idx" tabindex="0">
        ${renderStrategiOptionCard(opsi)}
      </div>
      """
      }
      .mkString("\n")

    s"""
    <div class="card card-custom p-4 mb-4 border-start border-4 border-primary">
      <div class="d-flex flex-wrap justify-content-between align-items-start gap-2 border-bottom pb-2 mb-3">
        <div>
          <span class="badge bg-primary-subtle text-primary-emphasis px-3 py-1 mb-1">Auto-Optimizer</span>
          <h5 class="fw-bold text-dark mb-1">
            <i class="bi bi-diagram-3 text-primary me-2"></i> 3 Opsi Strategi Rekomendasi Anggaran
          </h5>
          <small class="text-muted">
            Pilih pendekatan yang paling sesuai, lalu klik <strong>Terapkan Opsi Ini</strong>.
            Semua opsi sudah memperhitungkan cadangan risiko iklim 15% dan tidak melebihi modal awal.
          </small>
        </div>
        ${modeBadgeHtml(mode)}
      </div>

      <ul class="nav nav-pills flex-wrap gap-2 mb-3" role="tablist">
        $tabs
      </ul>

      <div class="tab-content">
        $panes
      </div>
    </div>
    """
  }

  private def renderStrategiOptionCard(opsi: HasilOptimasiAnggaran): String = {
    val (icon, color, borderColor) = strategiVisual(opsi.strategi)
    val totalSarana = opsi.items.map(_.subtotalRekomendasi).sum

    val rows = if (opsi.items.isEmpty) {
      """<tr><td colspan="8" class="text-center text-muted py-3">Belum ada sarana produksi yang dipilih pada simulasi ini.</td></tr>"""
    } else {
      opsi.items.zipWithIndex
        .map { case (item, idx) =>
          val (statusBadge, rowClass) =
            if (item.jumlahRekomendasi > item.jumlahAwal) {
              ("""<span class="badge bg-success">Ditambah</span>""", "")
            } else if (item.jumlahRekomendasi < item.jumlahAwal) {
              if (item.jumlahRekomendasi <= 0) {
                (
                  """<span class="badge bg-danger">Dihilangkan</span>""",
                  "table-danger"
                )
              } else {
                (
                  """<span class="badge bg-warning text-dark">Dipangkas</span>""",
                  "table-warning"
                )
              }
            } else {
              ("""<span class="badge bg-secondary">Tetap</span>""", "")
            }

          s"""
        <tr class="$rowClass">
          <td class="text-center">${idx + 1}</td>
          <td><strong>${escapeHtml(item.nama)}</strong></td>
          <td><span class="badge ${kategoriBadgeClass(
              item.kategori
            )}">${escapeHtml(item.kategori)}</span></td>
          <td class="text-end currency-text">Rp ${FunctionalCore.formatCurrency(
              item.hargaSatuan
            )}</td>
          <td class="text-center">${item.jumlahAwal}</td>
          <td class="text-center fw-bold">${item.jumlahRekomendasi}</td>
          <td class="text-end currency-text fw-bold">Rp ${FunctionalCore
              .formatCurrency(item.subtotalRekomendasi)}</td>
          <td class="text-center">$statusBadge</td>
        </tr>
        """
        }
        .mkString("\n")
    }

    s"""
    <div class="card p-3 border $borderColor h-100">
      <div class="d-flex flex-wrap justify-content-between align-items-start gap-2 border-bottom pb-2 mb-3">
        <div>
          <h6 class="fw-bold text-dark mb-1">
            <i class="bi $icon $color me-1"></i> ${escapeHtml(
        opsi.judulStrategi
      )}
          </h6>
          <small class="text-muted">${escapeHtml(
        opsi.deskripsiStrategi
      )}</small>
        </div>
        ${modeBadgeHtml(opsi.mode)}
      </div>

      <div class="table-responsive" style="max-height: 380px; overflow-y: auto;">
        <table class="table table-sm table-bordered align-middle mb-0">
          <thead class="table-light small">
            <tr>
              <th class="text-center" style="width: 36px;">No</th>
              <th>Nama Produk</th>
              <th>Kategori</th>
              <th class="text-end">Harga</th>
              <th class="text-center">Awal</th>
              <th class="text-center">Rekomendasi</th>
              <th class="text-end">Subtotal</th>
              <th class="text-center">Status</th>
            </tr>
          </thead>
          <tbody>
            $rows
          </tbody>
        </table>
      </div>

      <div class="row g-2 mt-2">
        <div class="col-md-4">
          <div class="card p-2 border-0 bg-light h-100">
            <div class="text-muted small fw-semibold">Biaya Sarana</div>
            <div class="fw-bold currency-text">Rp ${FunctionalCore
        .formatCurrency(totalSarana)}</div>
          </div>
        </div>
        <div class="col-md-4">
          <div class="card p-2 border-0 bg-light h-100">
            <div class="text-muted small fw-semibold">Total Kebutuhan (+ Cadangan 15%)</div>
            <div class="fw-bold $color currency-text">Rp ${FunctionalCore
        .formatCurrency(opsi.totalBiayaRekomendasi)}</div>
            <div class="small text-muted">Cadangan Rp ${FunctionalCore
        .formatCurrency(opsi.cadanganRisikoIklim)}</div>
          </div>
        </div>
        <div class="col-md-4">
          <div class="card p-2 border-0 bg-light h-100">
            <div class="text-muted small fw-semibold">Sisa Kas</div>
            <div class="fw-bold text-success currency-text">Rp ${FunctionalCore
        .formatCurrency(opsi.sisaKas)}</div>
          </div>
        </div>
      </div>

      <div class="alert alert-light border mt-3 mb-2 small">
        <i class="bi bi-info-circle-fill text-primary me-1"></i>
        <strong>Catatan:</strong> ${escapeHtml(opsi.catatanEfisiensi)}
      </div>

      <form action="/simulate/step-2" method="GET" class="mt-2">
        <input type="hidden" name="strategi" value="${opsi.strategi}">
        <button type="submit" class="btn btn-agri w-100">
          <i class="bi bi-check2-circle me-1"></i> Terapkan Opsi Ini
        </button>
      </form>
    </div>
    """
  }

  private def renderSimulationResult(
      report: FullSimulationReport,
      optimizationOpt: Option[HasilOptimasiAnggaran],
      optimizationHtmlOverride: Option[String] = None
  ): String = {
    val plan = report.plan
    val b = report.breakdown
    val cf = report.cashFlow
    val h = report.harvest
    val milestones = report.milestones

    val optimasiHtml = optimizationHtmlOverride.getOrElse(
      optimizationOpt.map(renderOptimasiAnggaran).getOrElse("")
    )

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

    val catRows = b.categoryTotals
      .map { case (cat, total) =>
        val pct =
          if (b.totalAdjustedCost > 0) (total / b.totalAdjustedCost) * 100.0
          else 0.0
        s"""
      <tr>
        <td class="fw-semibold">$cat</td>
        <td class="text-end currency-text">Rp ${FunctionalCore.formatCurrency(
            total
          )}</td>
        <td class="text-end">${f"$pct%.1f"}%</td>
      </tr>
      """
      }
      .mkString("\n")

    val milestoneRows = milestones
      .map { m =>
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
        <td class="text-end currency-text text-danger">- Rp ${FunctionalCore
            .formatCurrency(m.phaseCost)}</td>
        <td class="text-end currency-text fw-bold ${if (m.remainingCash < 0)
            "text-danger"
          else "text-success"}">
          Rp ${FunctionalCore.formatCurrency(m.remainingCash)}
        </td>
        <td class="text-center">$statusBadge</td>
      </tr>
      """
      }
      .mkString("\n")

    val itemDetailsRows = plan.items
      .filter(_.quantity > 0)
      .zipWithIndex
      .map { case (item, idx) =>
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
        <td class="text-center">${formatUnitQuantity(
            item.quantity
          )} ${item.unit}</td>
        <td class="text-end currency-text">Rp ${FunctionalCore.formatCurrency(
            item.unitPrice
          )}</td>
        <td class="text-end currency-text text-primary fw-bold">Rp ${FunctionalCore
            .formatCurrency(item.adjustedPrice)}</td>
        <td class="text-end currency-text">Rp ${FunctionalCore.formatCurrency(
            item.adjustedSubtotal
          )}</td>
        <td class="text-end small ${if (item.priceDiff >= 0) "text-danger"
          else "text-success"}">$diffFormatted</td>
      </tr>
      """
      }
      .mkString("\n")

    s"""
    <div class="card card-custom p-4 border-2 border-primary">
      <div class="d-flex justify-content-between align-items-center border-bottom pb-3 mb-4">
        <div>
          <span class="badge bg-success px-3 py-1 mb-1">Hasil Analisis</span>
          <h3 class="fw-bold text-dark mb-0">Laporan Kelayakan: ${plan.planName}</h3>
          <small class="text-muted">Luas Lahan: <strong>${plan.landAreaHa} Ha</strong> | Modal Awal: <strong>Rp ${FunctionalCore
        .formatCurrency(plan.initialCapital)}</strong></small>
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
            ${plan.items
        .map(i =>
          s"""<input type="hidden" name="qty_${i.productId}" value="${formatUnitQuantity(
              i.quantity
            )}">"""
        )
        .mkString("\n")}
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
            <div class="fs-4 fw-bold text-primary currency-text">Rp ${FunctionalCore
        .formatCurrency(b.totalAdjustedCost)}</div>
            <div class="small text-muted mt-1">Biaya murni kebutuhan tanam</div>
          </div>
        </div>

        <div class="col-md-3">
          <div class="card p-3 border-0 bg-light h-100 border-start border-3 border-warning">
            <div class="text-muted small fw-semibold">Cadangan Risiko Iklim (15%):</div>
            <div class="fs-4 fw-bold text-warning currency-text">Rp ${FunctionalCore
        .formatCurrency(b.climateRiskBuffer)}</div>
            <div class="small text-muted mt-1">Mitigasi cuaca tak menentu</div>
          </div>
        </div>

        <div class="col-md-3">
          <div class="card p-3 border-0 bg-light h-100 border-start border-3 border-success">
            <div class="text-muted small fw-semibold">Estimasi Total Panen Jagung:</div>
            <div class="fs-4 fw-bold text-success">${f"${h.totalYieldTon}%.1f"} Ton</div>
            <div class="small text-muted mt-1">(${FunctionalCore.formatCurrency(
        h.totalYieldKg
      )} Kg pipil)</div>
          </div>
        </div>

        <div class="col-md-3">
          <div class="card p-3 border-0 bg-light h-100 border-start border-3 border-info">
            <div class="text-muted small fw-semibold">Proyeksi Omset Penjualan:</div>
            <div class="fs-4 fw-bold text-info currency-text">Rp ${FunctionalCore
        .formatCurrency(h.estimatedGrossRevenue)}</div>
            <div class="small text-muted mt-1">Potensi laba: Rp ${FunctionalCore
        .formatCurrency(h.netProfit)} (ROI ${f"${h.roiPercentage}%.1f"}%)</div>
          </div>
        </div>

      </div>

      <!-- KARTU REKOMENDASI AUTO-OPTIMIZER (PATTERN MATCHING MODE) -->
      $optimasiHtml

      <!-- TABEL RINCIAN PER KATEGORI -->
      <div class="row g-4 mb-4">
        
        <div class="col-12">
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
                  <td class="text-end currency-text">Rp ${FunctionalCore
        .formatCurrency(b.climateRiskBuffer)}</td>
                  <td class="text-end">15.0%</td>
                </tr>
                <tr class="table-dark text-white fw-bold">
                  <td>TOTAL KEBUTUHAN MODAL</td>
                  <td class="text-end currency-text">Rp ${FunctionalCore
        .formatCurrency(b.totalRequiredCapital)}</td>
                  <td class="text-end">100.0%</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

      </div>

      <!-- SIMULASI ARUS KAS BERTAHAP SECARA REKURSIF (FP RECURSION PROOF) -->
      <div class="card card-custom p-4 mb-4 border-start border-4 border-info">
        <h5 class="fw-bold text-dark mb-1">
          <i class="bi bi-clock-history text-info me-2"></i> Simulasi Arus Kas Bertahap
        </h5>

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

  def productsPage(
      products: List[Product],
      messageOpt: Option[String] = None,
      currentUser: Option[Account] = None
  ): String = {

    val alertHtml = messageOpt
      .map { msg =>
        s"""
      <div class="alert alert-success alert-dismissible fade show" role="alert">
        <i class="bi bi-check-circle-fill me-2"></i> $msg
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
      """
      }
      .getOrElse("")

    val rowsHtml = products.zipWithIndex
      .map { case (p, idx) =>
        val badgeColor = p.category match {
          case "Benih"        => "bg-success"
          case "Pupuk"        => "bg-primary"
          case "Pestisida"    => "bg-warning text-dark"
          case "Tenaga Kerja" => "bg-info text-dark"
          case _              => "bg-secondary"
        }

        s"""
      <tr>
        <td class="text-center align-middle">${idx + 1}</td>
        <td class="align-middle">
          <strong>${p.name}</strong>
        </td>
        <td class="align-middle"><span class="badge $badgeColor">${p.category}</span></td>
        <td class="align-middle text-center">${p.unit}</td>
        <td class="align-middle text-end currency-text fw-bold">Rp ${FunctionalCore
            .formatCurrency(p.basePrice)}</td>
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
                      <option value="Benih" ${if (p.category == "Benih")
            "selected"
          else ""}>Benih Jagung</option>
                      <option value="Pupuk" ${if (p.category == "Pupuk")
            "selected"
          else ""}>Pupuk Tanaman</option>
                      <option value="Pestisida" ${if (p.category == "Pestisida")
            "selected"
          else ""}>Pestisida & Obat</option>
                      <option value="Tenaga Kerja" ${if (
            p.category == "Tenaga Kerja"
          ) "selected"
          else ""}>Tenaga Kerja / Operasional</option>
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
      }
      .mkString("\n")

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
                    <option value="Benih">Benih Jagung</option>
                    <option value="Pupuk">Pupuk Tanaman</option>
                    <option value="Pestisida">Pestisida & Obat</option>
                    <option value="Tenaga Kerja">Tenaga Kerja / Alat</option>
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

    layout("Katalog Produk (CRUD)", "produk", content, currentUser)
  }

  def plansHistoryPage(
      plans: List[ProductionPlan],
      messageOpt: Option[String] = None,
      currentUser: Option[Account] = None
  ): String = {
    val alertHtml = messageOpt
      .map { msg =>
        s"""
      <div class="alert alert-success alert-dismissible fade show" role="alert">
        <i class="bi bi-check-circle-fill me-2"></i> $msg
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
      """
      }
      .getOrElse("")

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
      plans.zipWithIndex
        .map { case (p, idx) =>
          s"""
        <tr>
          <td class="text-center">${idx + 1}</td>
          <td><strong>${p.planName}</strong></td>
          <td class="text-center">${p.landAreaHa} Ha</td>
          <td class="text-end currency-text">Rp ${FunctionalCore.formatCurrency(
              p.initialCapital
            )}</td>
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
        }
        .mkString("\n")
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

    layout("Riwayat Rencana", "riwayat", content, currentUser)
  }
}
