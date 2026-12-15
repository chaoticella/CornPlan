package cornplan.web.templates

import cornplan.model.{Account, ProductionPlan}
import cornplan.utils.HtmlUtils.{canSimulate, escapeHtml, formatQuantity, formatRupiah, icon}
import cornplan.web.components.UiComponents

object PlansHistoryPage {

  def render(
      plans: List[ProductionPlan],
      messageOpt: Option[String] = None,
      currentUser: Option[Account] = None
  ): String = {
    val allowSimulate = canSimulate(currentUser)
    val alertHtml =
      messageOpt.map(msg => UiComponents.alertBox(msg, "success")).getOrElse("")

    val header = UiComponents.pageHeader(
      title = "Riwayat Rencana",
      subtitle = "Review and manage your saved production plans.",
      actionsHtml = if (allowSimulate) {
        UiComponents.primaryLinkButton(
          "Buat Simulasi Baru",
          "/simulate/step-1",
          Some("plus")
        )
      } else ""
    )

    val bodyCard = if (plans.isEmpty) {
      UiComponents.contentCard(
        UiComponents.emptyState(
          title = "Belum Ada Riwayat Rencana",
          description = if (allowSimulate) {
            "Belum ada rencana tanam yang tersimpan di database. Buat simulasi pertama Anda untuk melihat hasil analisis."
          } else {
            "Belum ada rencana tanam yang tersimpan di database."
          },
          iconName = "history",
          actionHtml = if (allowSimulate) {
            UiComponents.primaryLinkButton(
              "Buat Simulasi Baru",
              "/simulate/step-1",
              Some("plus")
            )
          } else ""
        )
      )
    } else {
      val rowsHtml = plans
        .map { p =>
          s"""
          <tr>
            <td><strong>${escapeHtml(p.planName)}</strong></td>
            <td class="cp-text-small cp-text-muted">${escapeHtml(
              p.createdAt
            )}</td>
            <td class="text-center">${formatQuantity(p.landAreaHa)} Ha</td>
            <td class="text-end cp-currency">${formatRupiah(
              p.initialCapital
            )}</td>
            <td class="text-center">
              <div class="d-inline-flex align-items-center gap-2">
                <a href="/plans/view/${p.id}" class="cp-btn cp-btn-outline cp-btn-sm">
                  ${icon("arrow-up-right", "lucide-sm")}
                  <span>View Details</span>
                </a>
                ${if (allowSimulate) {
                  s"""
                <form action="/plans/delete/${p.id}"
                      method="POST"
                      class="d-inline"
                      data-confirm="Apakah Anda yakin ingin menghapus rencana '${escapeHtml(
                    p.planName
                  )}'?">
                  <button type="submit" class="cp-btn cp-btn-danger-outline cp-btn-sm" title="Hapus rencana">
                    ${icon("trash-2", "lucide-sm")}
                    <span>Hapus</span>
                  </button>
                </form>
                  """
                } else ""}
              </div>
            </td>
          </tr>
          """
        }
        .mkString("\n")

      val tableHeaders =
        """
        <tr>
          <th>Nama Rencana</th>
          <th>Tanggal Dibuat</th>
          <th class="text-center">Luas Lahan</th>
          <th class="text-end">Modal Awal</th>
          <th class="text-center" style="width: 230px;">Aksi</th>
        </tr>
        """

      UiComponents.contentCard(
        s"""
        ${UiComponents.sectionHeader(
            "Daftar Rencana Tersimpan",
            Some(s"Total ${plans.size} rencana tercatat di database SQLite")
          )}
        ${UiComponents
            .responsiveTable(tableHeaders, s"<tbody>$rowsHtml</tbody>")}
        """
      )
    }

    val content = s"""
    $alertHtml
    $header
    $bodyCard
    """

    Layout.render(
      title = "Riwayat Rencana",
      activeTab = "riwayat",
      content = content,
      currentUser = currentUser,
      pageCss = Seq("/public/css/pages/history.css")
    )
  }
}
