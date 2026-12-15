package cornplan.web.templates

import cornplan.model.{Account, FullSimulationReport, HasilOptimasiAnggaran}
import cornplan.utils.HtmlUtils.{canSimulate, escapeHtml, formatQuantity, formatRupiah, icon}
import cornplan.web.components.UiComponents

object PlanDetailPage {

  def render(
      report: FullSimulationReport,
      optimizationOpt: Option[HasilOptimasiAnggaran] = None,
      currentUser: Option[Account] = None
  ): String = {
    val plan = report.plan
    val allowSimulate = canSimulate(currentUser)

    val deleteFormHtml = if (allowSimulate) {
      s"""
        <form action="/plans/delete/${plan.id}"
              method="POST"
              class="d-inline"
              data-confirm="Apakah Anda yakin ingin menghapus rencana '${escapeHtml(plan.planName)}'?">
          <button type="submit" class="cp-btn cp-btn-danger-outline">
            ${icon("trash-2")}
            <span>Hapus Rencana</span>
          </button>
        </form>
      """
    } else ""

    val header = UiComponents.pageHeader(
      title = plan.planName,
      subtitle = s"Detail rencana produksi tersimpan pada ${plan.createdAt}",
      actionsHtml = s"""
        ${UiComponents.outlineLinkButton("Kembali ke Riwayat", "/plans", Some("arrow-left"))}
        $deleteFormHtml
      """
    )

    val infoCard = UiComponents.contentCard(
      s"""
      ${UiComponents.sectionHeader("Informasi Rencana", Some("Parameter lahan dan ekonomi yang tersimpan"))}
      <div class="cp-detail-info-grid">
        <div class="cp-detail-item">
          <div class="cp-detail-label">Nama Rencana</div>
          <div class="cp-detail-value">${escapeHtml(plan.planName)}</div>
        </div>
        <div class="cp-detail-item">
          <div class="cp-detail-label">Tanggal Dibuat</div>
          <div class="cp-detail-value">${escapeHtml(plan.createdAt)}</div>
        </div>
        <div class="cp-detail-item">
          <div class="cp-detail-label">Luas Lahan</div>
          <div class="cp-detail-value">${formatQuantity(plan.landAreaHa)} Ha</div>
        </div>
        <div class="cp-detail-item">
          <div class="cp-detail-label">Modal Awal</div>
          <div class="cp-detail-value cp-currency">${formatRupiah(plan.initialCapital)}</div>
        </div>
        <div class="cp-detail-item">
          <div class="cp-detail-label">Inflasi / Diskon Benih</div>
          <div class="cp-detail-value">+${formatQuantity(plan.inflationPct)}% / -${formatQuantity(plan.seedDiscountPct)}%</div>
        </div>
        <div class="cp-detail-item">
          <div class="cp-detail-label">Harga Jual / Kg</div>
          <div class="cp-detail-value cp-currency">${formatRupiah(plan.sellingPricePerKg)}</div>
        </div>
      </div>
      """,
      extraClass = "mb-4"
    )

    val content = s"""
    $header
    $infoCard
    ${SimulationPage.renderSimulationResult(report, optimizationOpt.toList, allowApplyStrategy = false)}
    """

    Layout.render(
      title = s"Detail Rencana - ${plan.planName}",
      activeTab = "riwayat",
      content = content,
      currentUser = currentUser,
      pageCss = Seq("/public/css/pages/history.css", "/public/css/pages/simulation.css", "/public/css/pages/products.css"),
      pageJs = Seq("/public/js/pages/simulation.js")
    )
  }
}
