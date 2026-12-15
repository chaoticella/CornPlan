package cornplan.web.templates

import cornplan.utils.HtmlUtils.{escapeHtml, icon}
import cornplan.web.components.UiComponents

object AuthPage {

  private val cornPlantSvg: String =
    """<svg width="160" height="160" viewBox="0 0 160 160" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <circle cx="80" cy="80" r="72" stroke="#E6EDE4" stroke-opacity="0.2" stroke-width="1.5" stroke-dasharray="4 4"/>
      <path d="M80 134V34" stroke="#E6EDE4" stroke-width="2.5" stroke-linecap="round"/>
      <path d="M80 108C58 104 42 90 38 72C54 74 68 86 80 108Z" stroke="#E6EDE4" stroke-width="2" fill="#789778" fill-opacity="0.22" stroke-linejoin="round"/>
      <path d="M80 92C102 88 118 74 122 56C106 58 92 70 80 92Z" stroke="#E6EDE4" stroke-width="2" fill="#789778" fill-opacity="0.22" stroke-linejoin="round"/>
      <path d="M80 70C64 64 54 52 52 38C64 42 74 54 80 70Z" stroke="#E6EDE4" stroke-width="2" fill="#E6EDE4" fill-opacity="0.16" stroke-linejoin="round"/>
      <rect x="73" y="42" width="14" height="30" rx="7" fill="#D9A441" fill-opacity="0.85" stroke="#E6EDE4" stroke-width="1.8"/>
      <path d="M80 34L74 22M80 34L80 20M80 34L86 22" stroke="#E6EDE4" stroke-width="2" stroke-linecap="round"/>
    </svg>"""

  def render(
      errorOpt: Option[String] = None,
      username: String = "",
      noticeOpt: Option[String] = None
  ): String = {
    val safeUsername = escapeHtml(username)
    val noticeHtml = noticeOpt.map(msg => UiComponents.alertBox(msg, "success")).getOrElse("")
    val errorHtml = errorOpt.map(msg => UiComponents.alertBox(msg, "danger")).getOrElse("")

    s"""<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Sign In - CornPlan</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="/public/css/main.css" rel="stylesheet">
  <link href="/public/css/components.css" rel="stylesheet">
  <link href="/public/css/pages/auth.css" rel="stylesheet">
</head>
<body class="cp-auth-body">
  <main class="cp-auth-shell">
    <div class="cp-auth-card">
      <div class="cp-auth-brand">
        <div class="cp-auth-brand-content">
          <div class="cp-auth-logo">
            <span class="cp-auth-logo-mark">${icon("sprout")}</span>
            <span>CornPlan</span>
          </div>
          <p class="cp-auth-tagline">
            Platform perencanaan produksi jagung, simulasi anggaran lahan, dan mitigasi risiko iklim operasional.
          </p>
          <div class="cp-auth-illustration">
            $cornPlantSvg
          </div>
        </div>

        <div class="cp-auth-features">
          <div class="cp-auth-feature">
            ${icon("calculator")}
            <span>Simulasi anggaran sarana produksi terstruktur</span>
          </div>
          <div class="cp-auth-feature">
            ${icon("alert-triangle")}
            <span>Cadangan risiko iklim 15% otomatis</span>
          </div>
          <div class="cp-auth-feature">
            ${icon("chart-no-axes-combined")}
            <span>Proyeksi hasil panen, omset, dan ROI</span>
          </div>
        </div>
      </div>

      <div class="cp-auth-form-panel">
        <h1 class="cp-auth-title">Welcome Back</h1>
        <p class="cp-auth-subtitle">Sign in to continue managing your corn production plans.</p>

        $noticeHtml
        $errorHtml

        <form action="/login" method="POST" autocomplete="on">
          <div class="cp-form-group">
            <label for="username" class="cp-form-label">Username</label>
            <input type="text"
                   class="cp-form-control"
                   id="username"
                   name="username"
                   value="$safeUsername"
                   placeholder="Masukkan username"
                   autocomplete="username"
                   autofocus
                   required>
          </div>

          <div class="cp-form-group">
            <label for="password" class="cp-form-label">Password</label>
            <div class="cp-password-wrap">
              <input type="password"
                     class="cp-form-control"
                     id="password"
                     name="password"
                     placeholder="Masukkan password"
                     autocomplete="current-password"
                     required>
              <button type="button"
                      class="cp-password-toggle"
                      id="togglePassword"
                      title="Tampilkan atau sembunyikan password"
                      aria-label="Tampilkan atau sembunyikan password">
                ${icon("eye")}
              </button>
            </div>
          </div>

          <button type="submit" class="cp-btn cp-btn-primary cp-auth-submit">
            ${icon("log-out")}
            <span>Sign In</span>
          </button>
        </form>
      </div>
    </div>
  </main>

  <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
  <script src="https://unpkg.com/lucide@latest"></script>
  <script src="/public/js/main.js"></script>
</body>
</html>"""
  }
}
