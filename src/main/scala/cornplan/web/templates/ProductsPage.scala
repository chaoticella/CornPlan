package cornplan.web.templates

import cornplan.model.{Account, Product}
import cornplan.utils.HtmlUtils.{escapeHtml, formatQuantity, formatRupiah, icon}
import cornplan.web.components.UiComponents

object ProductsPage {

  private val categoryOptions: List[(String, String)] = List(
    "Benih" -> "Benih Jagung",
    "Pupuk" -> "Pupuk Tanaman",
    "Pestisida" -> "Pestisida & Obat",
    "Tenaga Kerja" -> "Tenaga Kerja / Operasional"
  )

  def render(
      products: List[Product],
      messageOpt: Option[String] = None,
      currentUser: Option[Account] = None
  ): String = {
    val alertHtml = messageOpt.map(msg => UiComponents.alertBox(msg, "success")).getOrElse("")

    val totalProducts = products.size
    val totalCategories = products.map(_.category).distinct.size
    val avgPrice = if (products.nonEmpty) products.map(_.basePrice).sum / products.size else 0.0

    val header = UiComponents.pageHeader(
      title = "Sarana Produksi",
      subtitle = "Manage production resources and inventory.",
      actionsHtml = s"""
        <button type="button" class="cp-btn cp-btn-primary" data-bs-toggle="modal" data-bs-target="#createModal">
          ${icon("plus")}
          <span>Tambah Produk</span>
        </button>
      """
    )

    val statsGrid = s"""
    <div class="cp-stat-grid cp-stat-grid-3">
      ${UiComponents.statCard("Total Produk", totalProducts.toString, "package", Some("Item sarana produksi terdaftar"))}
      ${UiComponents.statCard("Total Kategori", totalCategories.toString, "boxes", Some("Kategori sarana aktif"))}
      ${UiComponents.statCard("Rata-rata Harga Satuan", formatRupiah(avgPrice), "wallet", Some("Harga dasar katalog saat ini"))}
    </div>
    """

    val tableSection = if (products.isEmpty) {
      UiComponents.contentCard(
        UiComponents.emptyState(
          title = "Belum Ada Sarana Produksi",
          description = "Katalog sarana produksi masih kosong. Tambahkan benih, pupuk, pestisida, atau tenaga kerja pertama Anda.",
          iconName = "package",
          actionHtml = s"""
            <button type="button" class="cp-btn cp-btn-primary" data-bs-toggle="modal" data-bs-target="#createModal">
              ${icon("plus")}
              <span>Tambah Produk Pertama</span>
            </button>
          """
        )
      )
    } else {
      val rowsHtml = products
        .map { p =>
          val desc = if (p.description != null && p.description.trim.nonEmpty) escapeHtml(p.description) else "-"
          s"""
          <tr data-name="${escapeHtml(p.name)}" data-category="${escapeHtml(p.category)}">
            <td><strong>${escapeHtml(p.name)}</strong></td>
            <td>${UiComponents.categoryBadge(p.category)}</td>
            <td class="text-center">${escapeHtml(p.unit)}</td>
            <td class="text-end cp-currency">${formatRupiah(p.basePrice)}</td>
            <td class="text-center">${formatQuantity(p.stock)}</td>
            <td class="cp-text-small cp-text-muted">$desc</td>
            <td class="text-center">
              <div class="cp-table-actions">
                <button type="button"
                        class="cp-btn cp-btn-outline cp-btn-sm"
                        data-bs-toggle="modal"
                        data-bs-target="#editModal${p.id}"
                        title="Edit produk">
                  ${icon("pencil", "lucide-sm")}
                  <span>Edit</span>
                </button>
                <form action="/products/delete/${p.id}"
                      method="POST"
                      class="d-inline"
                      data-confirm="Apakah Anda yakin ingin menghapus produk '${escapeHtml(p.name)}'?">
                  <button type="submit" class="cp-btn cp-btn-danger-outline cp-btn-sm" title="Hapus produk">
                    ${icon("trash-2", "lucide-sm")}
                    <span>Hapus</span>
                  </button>
                </form>
              </div>
            </td>
          </tr>
          """
        }
        .mkString("\n")

      val filterOptions = products.map(_.category).distinct.sorted
        .map(cat => s"""<option value="${escapeHtml(cat)}">${escapeHtml(cat)}</option>""")
        .mkString("\n")

      val toolbar = s"""
      <div class="cp-products-toolbar">
        <div class="cp-search-box">
          ${icon("search", "lucide-sm")}
          <input type="text" id="productSearchInput" class="cp-form-control" placeholder="Cari nama produk...">
        </div>
        <div class="cp-filter-group">
          ${icon("sliders-horizontal", "lucide-sm")}
          <select id="productCategoryFilter" class="cp-form-select" style="width: auto; min-width: 180px;">
            <option value="">Semua Kategori</option>
            $filterOptions
          </select>
        </div>
      </div>
      """

      val tableHeaders =
        """
        <tr>
          <th>Nama Produk</th>
          <th>Kategori</th>
          <th class="text-center">Satuan</th>
          <th class="text-end">Harga</th>
          <th class="text-center">Stok</th>
          <th>Deskripsi</th>
          <th class="text-center" style="width: 170px;">Aksi</th>
        </tr>
        """

      val tableBody =
        s"""
        <tbody id="productsTableBody">
          $rowsHtml
          <tr id="productsEmptyFilterRow" style="display: none;">
            <td colspan="7" class="text-center py-4 cp-text-muted">Tidak ada produk yang cocok dengan filter pencarian.</td>
          </tr>
        </tbody>
        """

      UiComponents.contentCard(
        s"""
        ${UiComponents.sectionHeader("Daftar Sarana Produksi", Some("Data tersinkronisasi langsung dengan database SQLite"))}
        $toolbar
        ${UiComponents.responsiveTable(tableHeaders, tableBody)}
        """
      )
    }

    val editModalsHtml = products.map(renderEditModal).mkString("\n")
    val createModalHtml = renderCreateModal()

    val content = s"""
    $alertHtml
    $header
    $statsGrid
    $tableSection
    $editModalsHtml
    $createModalHtml
    """

    Layout.render(
      title = "Sarana Produksi",
      activeTab = "produk",
      content = content,
      currentUser = currentUser,
      pageCss = Seq("/public/css/pages/products.css"),
      pageJs = Seq("/public/js/pages/products.js")
    )
  }

  private def renderEditModal(p: Product): String = {
    val safeDesc = escapeHtml(Option(p.description).getOrElse(""))
    s"""
    <div class="modal fade" id="editModal${p.id}" tabindex="-1" aria-hidden="true">
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content cp-modal">
          <form action="/products/edit/${p.id}" method="POST">
            <div class="modal-header cp-modal-header">
              <h5 class="modal-title cp-card-title fw-semibold d-flex align-items-center gap-2 mb-0">
                ${icon("pencil")}
                <span>Edit Sarana Produksi</span>
              </h5>
              <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Tutup"></button>
            </div>
            <div class="modal-body cp-modal-body">
              ${UiComponents.formInput(
                name = "name",
                label = "Nama Produk",
                value = p.name,
                required = true
              )}
              <div class="row g-3">
                <div class="col-sm-6">
                  ${UiComponents.formSelect("category", "Kategori", categoryOptions, p.category, required = true)}
                </div>
                <div class="col-sm-6">
                  ${UiComponents.formInput("unit", "Satuan", value = p.unit, placeholder = "Kg, Liter, Zak, HOK", required = true)}
                </div>
              </div>
              <div class="row g-3">
                <div class="col-sm-6">
                  ${UiComponents.formInput("basePrice", "Harga Dasar (Rp)", "number", value = p.basePrice.toString, step = Some("any"), min = Some("0"), prefix = Some("Rp"), required = true)}
                </div>
                <div class="col-sm-6">
                  ${UiComponents.formInput("stock", "Stok", "number", value = p.stock.toString, step = Some("any"), min = Some("0"), required = true)}
                </div>
              </div>
              <div class="cp-form-group mb-0">
                <label class="cp-form-label" for="editDesc${p.id}">Deskripsi</label>
                <textarea class="cp-form-control" id="editDesc${p.id}" name="description" rows="2">$safeDesc</textarea>
              </div>
            </div>
            <div class="modal-footer cp-modal-footer">
              <button type="button" class="cp-btn cp-btn-outline cp-btn-sm" data-bs-dismiss="modal">Batal</button>
              ${UiComponents.primaryButton("Simpan Perubahan", Some("circle-check"), "submit", "cp-btn-sm")}
            </div>
          </form>
        </div>
      </div>
    </div>
    """
  }

  private def renderCreateModal(): String = {
    s"""
    <div class="modal fade" id="createModal" tabindex="-1" aria-hidden="true">
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content cp-modal">
          <form action="/products/create" method="POST">
            <div class="modal-header cp-modal-header">
              <h5 class="modal-title cp-card-title fw-semibold d-flex align-items-center gap-2 mb-0">
                ${icon("plus")}
                <span>Tambah Sarana Produksi</span>
              </h5>
              <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Tutup"></button>
            </div>
            <div class="modal-body cp-modal-body">
              ${UiComponents.formInput(
                name = "name",
                label = "Nama Produk",
                placeholder = "Contoh: Benih Jagung Hibrida BISI 2",
                required = true
              )}
              <div class="row g-3">
                <div class="col-sm-6">
                  ${UiComponents.formSelect("category", "Kategori", categoryOptions, "Benih", required = true)}
                </div>
                <div class="col-sm-6">
                  ${UiComponents.formInput("unit", "Satuan", placeholder = "Kg / Zak / Liter / HOK", required = true)}
                </div>
              </div>
              <div class="row g-3">
                <div class="col-sm-6">
                  ${UiComponents.formInput("basePrice", "Harga Dasar (Rp)", "number", placeholder = "100000", step = Some("any"), min = Some("0"), prefix = Some("Rp"), required = true)}
                </div>
                <div class="col-sm-6">
                  ${UiComponents.formInput("stock", "Stok Awal", "number", value = "100", step = Some("any"), min = Some("0"), required = true)}
                </div>
              </div>
              <div class="cp-form-group mb-0">
                <label class="cp-form-label" for="createDesc">Deskripsi</label>
                <textarea class="cp-form-control" id="createDesc" name="description" rows="2" placeholder="Keterangan singkat spesifikasi produk"></textarea>
              </div>
            </div>
            <div class="modal-footer cp-modal-footer">
              <button type="button" class="cp-btn cp-btn-outline cp-btn-sm" data-bs-dismiss="modal">Batal</button>
              ${UiComponents.primaryButton("Simpan Produk", Some("plus"), "submit", "cp-btn-sm")}
            </div>
          </form>
        </div>
      </div>
    </div>
    """
  }
}
