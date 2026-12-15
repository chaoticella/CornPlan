package cornplan.web.templates

import cornplan.model.{Account, Product, ProductionPlan}
import cornplan.utils.HtmlUtils.{canSimulate, escapeHtml, formatQuantity, formatRupiah, icon}
import cornplan.web.components.UiComponents

object DashboardPage {

  def render(
      plans: List[ProductionPlan],
      products: List[Product],
      currentUser: Option[Account] = None
  ): String = {
    val allowSimulate = canSimulate(currentUser)
    val totalPlans = plans.size
    val totalLandHa = plans.map(_.landAreaHa).sum
    val totalPlannedCapital = plans.map(_.initialCapital).sum
    val totalProducts = products.size

    val greetingName = currentUser
      .map(u => if (u.fullName.nonEmpty) u.fullName else u.username)
      .getOrElse("Pengguna")

    val welcomeBanner = s"""
    <section class="cp-welcome-banner">
      <div class="cp-welcome-pattern" aria-hidden="true"></div>
      <div class="cp-welcome-content">
        <div class="cp-welcome-greeting">
          ${icon("sprout", "lucide-sm")}
          <span>Halo, ${escapeHtml(greetingName)}</span>
        </div>
        <h1 class="cp-page-title">Dashboard</h1>
        <p class="cp-page-subtitle">Overview of your corn production planning.</p>
      </div>
      <div class="cp-welcome-actions">
        ${if (allowSimulate) UiComponents.primaryLinkButton("Create New Plan", "/simulate/step-1", Some("plus"), "cp-btn-lg") else ""}
      </div>
    </section>
    """

    val statsGrid = s"""
    <section class="cp-stat-grid" aria-label="Ringkasan Statistik">
      ${UiComponents.statCard(
        label = "Total Rencana",
        value = totalPlans.toString,
        iconName = "history",
        subText = Some("Rencana produksi tersimpan")
      )}
      ${UiComponents.statCard(
        label = "Total Luas Lahan",
        value = s"${formatQuantity(totalLandHa)} Ha",
        iconName = "land-plot",
        subText = Some("Akumulasi luas lahan rencana")
      )}
      ${UiComponents.statCard(
        label = "Total Modal Direncanakan",
        value = formatRupiah(totalPlannedCapital),
        iconName = "wallet",
        subText = Some("Akumulasi modal awal rencana")
      )}
      ${UiComponents.statCard(
        label = "Total Sarana Produksi",
        value = totalProducts.toString,
        iconName = "boxes",
        subText = Some("Produk terdaftar di katalog")
      )}
    </section>
    """

    val latestPlanBody = plans.headOption match {
      case Some(latest) =>
        s"""
        ${UiComponents.sectionHeader(
          title = "Rencana Terbaru",
          subtitle = Some("Rencana produksi jagung terakhir yang disimpan"),
          rightHtml = UiComponents.badge(latest.createdAt, "sage")
        )}
        <h3 class="cp-card-title fw-semibold mb-1">${escapeHtml(latest.planName)}</h3>
        <p class="cp-text-muted cp-text-small mb-0">Dibuat pada ${escapeHtml(latest.createdAt)}</p>

        <div class="cp-latest-plan-meta">
          <div class="cp-meta-tile">
            <div class="cp-meta-label">Luas Lahan</div>
            <div class="cp-meta-value">${formatQuantity(latest.landAreaHa)} Ha</div>
          </div>
          <div class="cp-meta-tile">
            <div class="cp-meta-label">Modal Awal</div>
            <div class="cp-meta-value cp-currency">${formatRupiah(latest.initialCapital)}</div>
          </div>
          <div class="cp-meta-tile">
            <div class="cp-meta-label">Inflasi Pasar</div>
            <div class="cp-meta-value">${formatQuantity(latest.inflationPct)}%</div>
          </div>
          <div class="cp-meta-tile">
            <div class="cp-meta-label">Harga Jual / Kg</div>
            <div class="cp-meta-value cp-currency">${formatRupiah(latest.sellingPricePerKg)}</div>
          </div>
        </div>

        <div class="d-flex flex-wrap gap-2">
          ${UiComponents.primaryLinkButton("View Details", s"/plans/view/${latest.id}", Some("arrow-up-right"))}
          ${UiComponents.outlineLinkButton("Lihat Semua Riwayat", "/plans", Some("history"))}
        </div>
        """

      case None =>
        s"""
        ${UiComponents.sectionHeader(
          title = "Rencana Terbaru",
          subtitle = Some("Belum ada rencana produksi tersimpan")
        )}
        ${UiComponents.emptyState(
          title = "Belum Ada Rencana Produksi",
          description = if (allowSimulate) "Anda belum menyimpan rencana produksi jagung. Mulai simulasi pertama untuk menghitung kebutuhan modal dan proyeksi panen." else "Belum ada rencana produksi jagung yang tersimpan.",
          iconName = "calendar-days",
          actionHtml = if (allowSimulate) UiComponents.primaryLinkButton("Buat Rencana Pertama", "/simulate/step-1", Some("plus")) else ""
        )}
        """
    }

    val quickActionsCard = s"""
    ${UiComponents.sectionHeader(
      title = "Aksi Cepat",
      subtitle = Some("Pintasan menuju fitur utama CornPlan")
    )}
    <div class="cp-quick-actions">
      ${if (allowSimulate) {
        s"""
      <a href="/simulate/step-1" class="cp-action-card">
        <span class="cp-action-icon">${icon("calculator")}</span>
        <div class="cp-action-body">
          <div class="cp-action-title">Create New Simulation</div>
          <div class="cp-action-desc">Hitung kebutuhan sarana, arus kas, dan estimasi panen.</div>
        </div>
        ${icon("arrow-up-right", "lucide-sm")}
      </a>
        """
      } else ""}

      <a href="/products" class="cp-action-card">
        <span class="cp-action-icon">${icon("package")}</span>
        <div class="cp-action-body">
          <div class="cp-action-title">Manage Production Resources</div>
          <div class="cp-action-desc">Kelola katalog benih, pupuk, pestisida, dan tenaga kerja.</div>
        </div>
        ${icon("arrow-up-right", "lucide-sm")}
      </a>

      <a href="/plans" class="cp-action-card">
        <span class="cp-action-icon">${icon("history")}</span>
        <div class="cp-action-body">
          <div class="cp-action-title">View Plan History</div>
          <div class="cp-action-desc">Tinjau kembali seluruh rencana produksi yang tersimpan.</div>
        </div>
        ${icon("arrow-up-right", "lucide-sm")}
      </a>
    </div>
    """

    val content = s"""
    $welcomeBanner
    $statsGrid
    <div class="cp-dashboard-grid">
      ${UiComponents.contentCard(latestPlanBody)}
      ${UiComponents.contentCard(quickActionsCard)}
    </div>
    """

    Layout.render(
      title = "Dashboard",
      activeTab = "dashboard",
      content = content,
      currentUser = currentUser,
      pageCss = Seq("/public/css/pages/dashboard.css"),
      pageJs = Seq("/public/js/pages/dashboard.js")
    )
  }
}
