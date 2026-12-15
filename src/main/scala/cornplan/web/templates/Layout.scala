package cornplan.web.templates

import cornplan.model.Account
import cornplan.utils.HtmlUtils.{canSimulate, escapeHtml, icon}
import cornplan.web.components.UiComponents
import java.time.Year

object Layout {

  private case class NavItem(id: String, label: String, href: String, iconName: String)

  private val navItems = List(
    NavItem("dashboard", "Dashboard", "/", "layout-dashboard"),
    NavItem("simulasi", "Perencanaan & Simulasi", "/simulate/step-1", "calculator"),
    NavItem("produk", "Sarana Produksi", "/products", "package"),
    NavItem("riwayat", "Riwayat Rencana", "/plans", "history")
  )

  def render(
      title: String,
      activeTab: String,
      content: String,
      currentUser: Option[Account] = None,
      pageCss: Seq[String] = Nil,
      pageJs: Seq[String] = Nil
  ): String = {
    val currentYear = Year.now().getValue
    val allowSimulate = canSimulate(currentUser)
    val visibleNavItems = navItems.filter(item => item.id != "simulasi" || allowSimulate)
    val extraCssLinks = pageCss
      .map(path => s"""  <link href="${escapeHtml(path)}" rel="stylesheet">""")
      .mkString("\n")
    val extraJsScripts = pageJs
      .map(path => s"""  <script src="${escapeHtml(path)}"></script>""")
      .mkString("\n")

    val navLinksHtml = visibleNavItems
      .map { item =>
        val activeCls = if (item.id == activeTab) " active" else ""
        s"""
        <a class="cp-sidebar-link$activeCls" href="${item.href}" data-tooltip="${escapeHtml(item.label)}" title="${escapeHtml(item.label)}">
          ${icon(item.iconName)}
          <span class="cp-sidebar-text">${escapeHtml(item.label)}</span>
        </a>
        """
      }
      .mkString("\n")

    val userBadgeHtml = currentUser
      .map { acc =>
        val display = escapeHtml(if (acc.fullName.nonEmpty) acc.fullName else acc.username)
        s"""
        <div class="cp-user-pill">
          <span class="cp-user-avatar">${icon("user-round", "lucide-sm")}</span>
          <span class="cp-user-name">$display</span>
        </div>
        """
      }
      .getOrElse("")

    s"""<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>${escapeHtml(title)} - CornPlan</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="/public/css/main.css" rel="stylesheet">
  <link href="/public/css/layout.css" rel="stylesheet">
  <link href="/public/css/components.css" rel="stylesheet">
$extraCssLinks
</head>
<body>
  <div class="cp-shell">
    <div class="cp-sidebar-backdrop" id="sidebarBackdrop"></div>

    <aside class="cp-sidebar" id="sidebar" aria-label="Navigasi Utama">
      <div class="cp-sidebar-brand">
        <a href="/" class="cp-brand-link">
          <span class="cp-brand-mark">${icon("sprout")}</span>
          <span class="cp-brand-text">CornPlan</span>
        </a>
      </div>

      <nav class="cp-sidebar-nav">
        <div class="cp-sidebar-section-label">Menu Utama</div>
        $navLinksHtml
      </nav>

      <div class="cp-sidebar-footer">
        <div class="cp-sidebar-footer-meta">
          <div class="fw-semibold text-white">CornPlan Platform</div>
          <div>Perencanaan Produksi Jagung</div>
        </div>
        <form action="/logout" method="POST">
          <button type="submit" class="cp-sidebar-logout-btn" title="Keluar">
            ${icon("log-out")}
            <span class="cp-sidebar-text">Keluar</span>
          </button>
        </form>
      </div>
    </aside>

    <div class="cp-main-wrapper">
      <header class="cp-topbar">
        <div class="cp-topbar-left">
          <button type="button" class="cp-sidebar-toggle" id="sidebarToggle" aria-label="Buka atau tutup sidebar" title="Buka/Tutup Sidebar">
            ${icon("panel-left-close")}
          </button>
          <div class="cp-topbar-breadcrumb">
            <span class="cp-topbar-brand-mobile">CornPlan</span>
            <span class="d-none d-lg-inline">CornPlan</span>
            <span class="d-none d-lg-inline">/</span>
            <span class="cp-topbar-current">${escapeHtml(title)}</span>
          </div>
        </div>

        <div class="cp-topbar-right">
          $userBadgeHtml
          <form action="/logout" method="POST" class="d-none d-sm-inline">
            <button type="submit" class="cp-btn cp-btn-outline cp-btn-sm" title="Keluar dari akun">
              ${icon("log-out", "lucide-sm")}
              <span>Keluar</span>
            </button>
          </form>
        </div>
      </header>

      <main class="cp-content">
        $content
      </main>

      <footer class="cp-footer">
        <div class="cp-footer-inner">
          <div>&copy; $currentYear CornPlan. Sistem Perencanaan Produksi &amp; Simulasi Anggaran Pertanian Jagung.</div>
          <div>Kelompok 6</div>
        </div>
      </footer>
    </div>
  </div>

  ${UiComponents.confirmationModal()}

  <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
  <script src="https://unpkg.com/lucide@latest"></script>
  <script src="/public/js/main.js"></script>
  <script src="/public/js/sidebar.js"></script>
$extraJsScripts
</body>
</html>"""
  }
}
