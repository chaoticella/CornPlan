package cornplan.web.templates

import cornplan.functional.FunctionalCore
import cornplan.model.*
import cornplan.utils.HtmlUtils.{escapeHtml, formatQuantity, formatRupiah, formatUnitQuantity, icon}
import cornplan.web.components.UiComponents

object SimulationPage {

  private def wizardProgress(activeStep: Int): String = {
    def stepItem(step: Int, label: String, iconName: String): String = {
      val cls =
        if (step == activeStep) " active"
        else if (step < activeStep) " done"
        else ""
      val ic = if (step < activeStep) icon("circle-check", "lucide-sm") else icon(iconName, "lucide-sm")
      s"""<div class="cp-step-item$cls">$ic<span>$step. ${escapeHtml(label)}</span></div>"""
    }

    s"""
    <nav class="cp-stepper" aria-label="Tahapan Simulasi">
      ${stepItem(1, "Input Perencanaan", "land-plot")}
      <span class="cp-step-divider">${icon("arrow-right", "lucide-sm")}</span>
      ${stepItem(2, "Sarana Produksi", "package")}
      <span class="cp-step-divider">${icon("arrow-right", "lucide-sm")}</span>
      ${stepItem(3, "Laporan Analisis", "chart-no-axes-combined")}
    </nav>
    """
  }

  def renderStep1(
      state: SimulationWizardState,
      currentUser: Option[Account] = None
  ): String = {
    val header = UiComponents.pageHeader(
      title = "Perencanaan & Simulasi",
      subtitle = "Langkah 1 dari 3: Tentukan profil lahan, modal awal, dan parameter ekonomi.",
      actionsHtml = UiComponents.outlineLinkButton("Riwayat Rencana", "/plans", Some("history"))
    )

    val formBody = s"""
    <form action="/simulate/step-1" method="POST" id="step1Form">
      <div class="cp-form-section">
        <div class="cp-form-section-title">
          <span class="cp-step-num">1</span>
          <span>Informasi Rencana</span>
        </div>
        <div class="row g-3">
          <div class="col-md-8">
            ${UiComponents.formInput(
              name = "planName",
              label = "Nama Rencana Tanam",
              value = state.planName,
              placeholder = "Contoh: Rencana Tanam Musim Kemarau 1",
              helpText = Some("Beri nama penanda untuk periode tanam ini."),
              required = true
            )}
          </div>
        </div>
      </div>

      <div class="cp-form-section">
        <div class="cp-form-section-title">
          <span class="cp-step-num">2</span>
          <span>Informasi Lahan dan Modal</span>
        </div>
        <div class="row g-3">
          <div class="col-md-6">
            ${UiComponents.formInput(
              name = "landAreaHa",
              label = "Estimasi Luas Lahan (Ha)",
              inputType = "number",
              value = formatQuantity(state.landAreaHa),
              helpText = Some("1 Ha = 10.000 meter persegi."),
              required = true,
              step = Some("0.1"),
              min = Some("0.1"),
              suffix = Some("Hektar (Ha)")
            )}
          </div>
          <div class="col-md-6">
            ${UiComponents.formInput(
              name = "initialCapital",
              label = "Modal Awal Direncanakan",
              inputType = "number",
              value = state.initialCapital.toLong.toString,
              helpText = Some("Anggaran kas yang dialokasikan untuk musim tanam ini."),
              required = true,
              step = Some("100000"),
              min = Some("0"),
              prefix = Some("Rp"),
              extraInputClass = "cp-currency"
            )}
          </div>
        </div>
      </div>

      <div class="cp-form-section">
        <div class="cp-form-section-title">
          <span class="cp-step-num">3</span>
          <span>Parameter Ekonomi (Dynamic Pricing)</span>
        </div>
        <div class="row g-3">
          <div class="col-md-4">
            ${UiComponents.formInput(
              name = "inflationPct",
              label = "Persentase Inflasi (%)",
              inputType = "number",
              value = formatQuantity(state.inflationPct),
              helpText = Some("Kenaikan harga sarana di pasar."),
              required = true,
              step = Some("0.5"),
              suffix = Some("%")
            )}
          </div>
          <div class="col-md-4">
            ${UiComponents.formInput(
              name = "seedDiscountPct",
              label = "Diskon Benih (%)",
              inputType = "number",
              value = formatQuantity(state.seedDiscountPct),
              helpText = Some("Potongan harga khusus kategori benih."),
              required = true,
              step = Some("0.5"),
              suffix = Some("%")
            )}
          </div>
          <div class="col-md-4">
            ${UiComponents.formInput(
              name = "sellingPricePerKg",
              label = "Harga Jual Jagung Pipil",
              inputType = "number",
              value = state.sellingPricePerKg.toLong.toString,
              helpText = Some("Estimasi harga jual saat panen (umumnya Rp 5.000 - Rp 6.000 / Kg)."),
              required = true,
              step = Some("100"),
              min = Some("1000"),
              prefix = Some("Rp"),
              suffix = Some("/ Kg"),
              extraInputClass = "cp-currency"
            )}
          </div>
        </div>
      </div>

      <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 pt-3 mt-3 border-top">
        ${UiComponents.outlineLinkButton("Kembali ke Dashboard", "/", Some("arrow-left"))}
        ${UiComponents.primaryButton("Lanjutkan ke Sarana Produksi", Some("arrow-right"), "submit", "cp-btn-lg")}
      </div>
    </form>
    """

    val content = s"""
    $header
    ${wizardProgress(1)}
    ${UiComponents.contentCard(formBody)}
    """

    Layout.render(
      title = "Langkah 1 - Input Perencanaan",
      activeTab = "simulasi",
      content = content,
      currentUser = currentUser,
      pageCss = Seq("/public/css/pages/simulation.css"),
      pageJs = Seq("/public/js/pages/simulation.js")
    )
  }

  def renderStep2(
      products: List[Product],
      state: SimulationWizardState,
      currentUser: Option[Account] = None,
      savedMessage: Option[String] = None
  ): String = {
    val alertHtml = savedMessage.map(msg => UiComponents.alertBox(msg, "success")).getOrElse("")

    val header = UiComponents.pageHeader(
      title = "Perencanaan & Simulasi",
      subtitle = "Langkah 2 dari 3: Tentukan kuantitas kebutuhan sarana produksi.",
      actionsHtml = UiComponents.outlineLinkButton("Kelola Produk", "/products", Some("package"))
    )

    val summaryStrip = s"""
    <div class="cp-sim-summary-strip">
      <div>
        <div class="d-flex align-items-center gap-2 mb-1">
          ${UiComponents.badge("Data Lahan Tersimpan", "sage")}
          <span class="fw-semibold">${escapeHtml(state.planName)}</span>
        </div>
        <div class="cp-sim-meta-list">
          <span>Luas Lahan: <strong>${formatQuantity(state.landAreaHa)} Ha</strong></span>
          <span>Modal Awal: <strong class="cp-currency">${formatRupiah(state.initialCapital)}</strong></span>
          <span>Inflasi: <strong>${formatQuantity(state.inflationPct)}%</strong></span>
          <span>Diskon Benih: <strong>${formatQuantity(state.seedDiscountPct)}%</strong></span>
        </div>
      </div>
      ${UiComponents.outlineLinkButton("Ubah Data Lahan", "/simulate/step-1", Some("pencil"), "cp-btn-sm")}
    </div>
    """

    val rowsHtml = if (products.isEmpty) {
      """<tbody><tr><td colspan="7" class="text-center py-4 cp-text-muted">Belum ada produk sarana produksi di database.</td></tr></tbody>"""
    } else {
      val trs = products.zipWithIndex
        .map { case (product, idx) =>
          val qty = math.max(0, math.floor(state.quantities.getOrElse(product.id, 0.0)).toInt)
          val subtotal = qty * product.basePrice
          s"""
          <tr>
            <td class="text-center">${idx + 1}</td>
            <td><strong>${escapeHtml(product.name)}</strong></td>
            <td>${UiComponents.categoryBadge(product.category)}</td>
            <td class="text-center">${escapeHtml(product.unit)}</td>
            <td class="text-end cp-currency">${formatRupiah(product.basePrice)}</td>
            <td class="text-center">
              <input type="number"
                     step="1"
                     min="0"
                     name="qty_${product.id}"
                     id="qty_${product.id}"
                     value="$qty"
                     class="cp-form-control cp-qty-input item-qty-input"
                     data-price="${product.basePrice}"
                     data-category="${escapeHtml(product.category)}"
                     aria-label="Kuantitas ${escapeHtml(product.name)}">
            </td>
            <td class="text-end cp-currency item-subtotal-cell">${formatRupiah(subtotal)}</td>
          </tr>
          """
        }
        .mkString("\n")
      s"<tbody>$trs</tbody>"
    }

    val tableHeaders =
      """
      <tr>
        <th class="text-center" style="width: 48px;">No</th>
        <th>Nama Produk</th>
        <th>Kategori</th>
        <th class="text-center">Satuan</th>
        <th class="text-end">Harga Dasar</th>
        <th class="text-center" style="width: 130px;">Kuantitas</th>
        <th class="text-end">Total Biaya</th>
      </tr>
      """

    val formBody = s"""
    ${UiComponents.sectionHeader(
      title = "Pilih Kebutuhan Sarana Produksi",
      subtitle = Some("Masukkan jumlah kebutuhan dalam satuan unit bulat. Isi 0 jika tidak digunakan.")
    )}
    <form action="/simulate/step-2" method="POST" id="step2Form">
      ${UiComponents.responsiveTable(tableHeaders, rowsHtml, maxHeightPx = Some(520))}

      <div class="cp-live-total-bar">
        <div class="cp-text-small cp-text-muted">
          Item terpilih: <strong id="step2SelectedCount">0</strong> produk
        </div>
        <div class="d-flex align-items-center gap-2">
          <span class="cp-text-small cp-text-muted">Estimasi Biaya Dasar:</span>
          <strong class="cp-currency fs-6" id="step2GrandTotal">Rp 0</strong>
        </div>
      </div>

      <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 pt-3 mt-3 border-top">
        ${UiComponents.outlineLinkButton("Kembali", "/simulate/step-1", Some("arrow-left"))}
        ${UiComponents.primaryButton("Hitung & Lihat Laporan", Some("calculator"), "submit", "cp-btn-lg")}
      </div>
    </form>
    """

    val content = s"""
    $alertHtml
    $header
    ${wizardProgress(2)}
    $summaryStrip
    ${UiComponents.contentCard(formBody)}
    """

    Layout.render(
      title = "Langkah 2 - Sarana Produksi",
      activeTab = "simulasi",
      content = content,
      currentUser = currentUser,
      pageCss = Seq("/public/css/pages/simulation.css", "/public/css/pages/products.css"),
      pageJs = Seq("/public/js/pages/simulation.js")
    )
  }

  def renderReport(
      report: FullSimulationReport,
      optimizationOpt: Option[HasilOptimasiAnggaran] = None,
      currentUser: Option[Account] = None,
      savedMessage: Option[String] = None,
      optimizationOptions: List[HasilOptimasiAnggaran] = Nil
  ): String = {
    val alertHtml = savedMessage.map(msg => UiComponents.alertBox(msg, "success")).getOrElse("")
    val options =
      if (optimizationOptions.nonEmpty) optimizationOptions
      else optimizationOpt.toList

    val header = UiComponents.pageHeader(
      title = "Laporan Analisis Simulasi",
      subtitle = s"Rencana: ${report.plan.planName}",
      actionsHtml = s"""
        ${UiComponents.outlineLinkButton("Kembali ke Sarana", "/simulate/step-2", Some("arrow-left"))}
        ${savePlanFormHtml(report.plan)}
      """
    )

    val content = s"""
    $alertHtml
    $header
    ${wizardProgress(3)}
    ${renderSimulationResult(report, options, allowApplyStrategy = true)}
    """

    Layout.render(
      title = "Langkah 3 - Laporan Analisis",
      activeTab = "simulasi",
      content = content,
      currentUser = currentUser,
      pageCss = Seq("/public/css/pages/simulation.css", "/public/css/pages/products.css"),
      pageJs = Seq("/public/js/pages/simulation.js")
    )
  }

  def savePlanFormHtml(plan: ProductionPlan): String = {
    val qtyInputs = plan.items
      .map(i => s"""<input type="hidden" name="qty_${i.productId}" value="${formatUnitQuantity(i.quantity)}">""")
      .mkString("\n")
    s"""
    <form action="/save-plan" method="POST" class="d-inline">
      <input type="hidden" name="planName" value="${escapeHtml(plan.planName)}">
      <input type="hidden" name="landAreaHa" value="${plan.landAreaHa}">
      <input type="hidden" name="initialCapital" value="${plan.initialCapital}">
      <input type="hidden" name="inflationPct" value="${plan.inflationPct}">
      <input type="hidden" name="seedDiscountPct" value="${plan.seedDiscountPct}">
      <input type="hidden" name="sellingPricePerKg" value="${plan.sellingPricePerKg}">
      $qtyInputs
      ${UiComponents.primaryButton("Simpan Rencana", Some("plus"), "submit")}
    </form>
    """
  }

  def renderSimulationResult(
      report: FullSimulationReport,
      optimizationOptions: List[HasilOptimasiAnggaran],
      allowApplyStrategy: Boolean
  ): String = {
    val plan = report.plan
    val b = report.breakdown
    val cf = report.cashFlow
    val h = report.harvest
    val milestones = report.milestones

    val statusBanner = if (cf.isSufficient) {
      s"""
      <div class="cp-status-banner safe">
        <div class="cp-status-banner-icon">${icon("circle-check", "lucide-lg")}</div>
        <div>
          <h2 class="cp-section-title mb-1">STATUS: ${escapeHtml(cf.statusLabel)}</h2>
          <p class="mb-0 cp-text-small">${escapeHtml(cf.adviceMessage)}</p>
        </div>
      </div>
      """
    } else {
      s"""
      <div class="cp-status-banner danger">
        <div class="cp-status-banner-icon">${icon("alert-triangle", "lucide-lg")}</div>
        <div>
          <h2 class="cp-section-title mb-1">PERINGATAN DINI: ${escapeHtml(cf.statusLabel)}</h2>
          <p class="mb-0 cp-text-small">${escapeHtml(cf.adviceMessage)}</p>
        </div>
      </div>
      """
    }

    val metricsGrid = s"""
    <div class="cp-stat-grid">
      ${UiComponents.statCard(
        label = "Total Biaya Produksi",
        value = formatRupiah(b.totalAdjustedCost),
        iconName = "wallet",
        subText = Some(s"Total kebutuhan (+ buffer): ${formatRupiah(b.totalRequiredCapital)}")
      )}
      ${UiComponents.statCard(
        label = "Cadangan Risiko Iklim (15%)",
        value = formatRupiah(b.climateRiskBuffer),
        iconName = "alert-triangle",
        subText = Some("Mitigasi risiko cuaca ekstrem"),
        tone = "warning"
      )}
      ${UiComponents.statCard(
        label = "Estimasi Hasil Panen",
        value = f"${h.totalYieldTon}%.1f Ton",
        iconName = "sprout",
        subText = Some(s"${FunctionalCore.formatCurrency(h.totalYieldKg)} Kg pipil (${formatQuantity(h.landAreaHa)} Ha)")
      )}
      ${UiComponents.statCard(
        label = "Estimasi Pendapatan",
        value = formatRupiah(h.estimatedGrossRevenue),
        iconName = "chart-no-axes-combined",
        subText = Some(s"Laba: ${formatRupiah(h.netProfit)} (ROI ${f"${h.roiPercentage}%.1f"}%)"),
        tone = if (h.netProfit >= 0) "" else "danger"
      )}
    </div>
    """

    val optimizerSection =
      if (optimizationOptions.nonEmpty) renderOptimasiOptions(optimizationOptions, allowApplyStrategy)
      else ""

    val catRows = b.categoryTotals.toList
      .sortBy(_._1)
      .map { case (cat, total) =>
        val pct = if (b.totalAdjustedCost > 0) (total / b.totalAdjustedCost) * 100.0 else 0.0
        s"""
        <tr>
          <td>${UiComponents.categoryBadge(cat)}</td>
          <td class="text-end cp-currency">${formatRupiah(total)}</td>
          <td class="text-end">${f"$pct%.1f"}%</td>
        </tr>
        """
      }
      .mkString("\n")

    val categoryCard = UiComponents.contentCard(
      s"""
      ${UiComponents.sectionHeader("Rekapitulasi Biaya per Kategori", Some("Ringkasan alokasi anggaran dan cadangan risiko iklim"))}
      ${UiComponents.responsiveTable(
        headersHtml = "<tr><th>Kategori Sarana</th><th class=\"text-end\">Subtotal Biaya</th><th class=\"text-end\">Porsi (%)</th></tr>",
        bodyHtml = s"""
          <tbody>
            $catRows
            <tr class="cp-row-warning">
              <td><strong>Cadangan Risiko Cuaca &amp; Iklim (15%)</strong></td>
              <td class="text-end cp-currency">${formatRupiah(b.climateRiskBuffer)}</td>
              <td class="text-end">15.0%</td>
            </tr>
          </tbody>
        """,
        footerHtml = s"""
          <tr>
            <td>TOTAL KEBUTUHAN MODAL</td>
            <td class="text-end cp-currency">${formatRupiah(b.totalRequiredCapital)}</td>
            <td class="text-end">100.0%</td>
          </tr>
        """
      )}
      """,
      extraClass = "mb-4"
    )

    val milestoneRows = milestones
      .map { m =>
        val badge =
          if (m.isDeficit) UiComponents.badge("Defisit (Kas Macet)", "danger")
          else UiComponents.badge("Sisa Kas Aman", "sage")
        val rowCls = if (m.isDeficit) " class=\"cp-row-danger\"" else ""
        s"""
        <tr$rowCls>
          <td class="text-center fw-semibold">${m.phaseStep}</td>
          <td>
            <div class="fw-semibold">${escapeHtml(m.phaseName)}</div>
            <div class="cp-text-xs cp-text-muted">${escapeHtml(m.itemsDescription)}</div>
          </td>
          <td class="text-end cp-currency">- ${formatRupiah(m.phaseCost)}</td>
          <td class="text-end cp-currency">${formatRupiah(m.remainingCash)}</td>
          <td class="text-center">$badge</td>
        </tr>
        """
      }
      .mkString("\n")

    val cashFlowCard = UiComponents.contentCard(
      s"""
      ${UiComponents.sectionHeader("Simulasi Arus Kas Bertahap", Some("Proyeksi pengeluaran kas per tahapan operasional tanam"))}
      ${UiComponents.responsiveTable(
        headersHtml = """<tr><th class="text-center" style="width: 60px;">Tahap</th><th>Tahapan Operasional</th><th class="text-end">Biaya Keluar</th><th class="text-end">Sisa Kas</th><th class="text-center">Status</th></tr>""",
        bodyHtml = s"<tbody>$milestoneRows</tbody>"
      )}
      """,
      extraClass = "mb-4"
    )

    val activeItems = plan.items.filter(_.quantity > 0)
    val itemDetailsRows = if (activeItems.isEmpty) {
      """<tr><td colspan="8" class="text-center py-4 cp-text-muted">Belum ada sarana produksi yang dipilih pada rencana ini.</td></tr>"""
    } else {
      activeItems.zipWithIndex
        .map { case (item, idx) =>
          val diffFormatted =
            if (item.priceDiff >= 0) s"+${formatRupiah(item.priceDiff)}"
            else s"-${formatRupiah(math.abs(item.priceDiff))}"
          s"""
          <tr>
            <td class="text-center">${idx + 1}</td>
            <td><strong>${escapeHtml(item.productName)}</strong></td>
            <td>${UiComponents.categoryBadge(item.category)}</td>
            <td class="text-center">${formatUnitQuantity(item.quantity)} ${escapeHtml(item.unit)}</td>
            <td class="text-end cp-currency">${formatRupiah(item.unitPrice)}</td>
            <td class="text-end cp-currency">${formatRupiah(item.adjustedPrice)}</td>
            <td class="text-end cp-currency">${formatRupiah(item.adjustedSubtotal)}</td>
            <td class="text-end cp-text-small">$diffFormatted</td>
          </tr>
          """
        }
        .mkString("\n")
    }

    val itemsCard = UiComponents.contentCard(
      s"""
      ${UiComponents.sectionHeader(
        title = "Rincian Produk Setelah Dynamic Pricing",
        subtitle = Some(s"Inflasi ${formatQuantity(plan.inflationPct)}% dan Diskon Benih ${formatQuantity(plan.seedDiscountPct)}%")
      )}
      ${UiComponents.responsiveTable(
        headersHtml = """<tr><th class="text-center" style="width: 48px;">No</th><th>Nama Produk</th><th>Kategori</th><th class="text-center">Jumlah</th><th class="text-end">Harga Dasar</th><th class="text-end">Harga Dinamis</th><th class="text-end">Subtotal</th><th class="text-end">Penyesuaian</th></tr>""",
        bodyHtml = s"<tbody>$itemDetailsRows</tbody>"
      )}
      """
    )

    s"""
    $statusBanner
    $metricsGrid
    $optimizerSection
    $categoryCard
    $cashFlowCard
    $itemsCard
    """
  }

  private def renderOptimasiOptions(
      options: List[HasilOptimasiAnggaran],
      allowApplyStrategy: Boolean
  ): String = {
    val mode = options.head.mode
    val modeBadge = mode match {
      case ModeOptimasi.PenyelamatAnggaran => UiComponents.badge("Mode: Penyelamat Anggaran", "danger")
      case ModeOptimasi.OptimasiSurplus    => UiComponents.badge("Mode: Optimasi Surplus", "sage")
    }

    val tabs = options.zipWithIndex
      .map { case (opsi, idx) =>
        val activeCls = if (idx == 0) " active" else ""
        val selected = if (idx == 0) "true" else "false"
        s"""
        <li class="nav-item" role="presentation">
          <button class="cp-strategy-tab$activeCls"
                  id="strategi-tab-$idx"
                  data-bs-toggle="pill"
                  data-bs-target="#strategi-pane-$idx"
                  type="button"
                  role="tab"
                  aria-controls="strategi-pane-$idx"
                  aria-selected="$selected">
            <span>${escapeHtml(opsi.judulStrategi)}</span>
            <span class="cp-tab-price cp-currency">${formatRupiah(opsi.totalBiayaRekomendasi)}</span>
          </button>
        </li>
        """
      }
      .mkString("\n")

    val panes = options.zipWithIndex
      .map { case (opsi, idx) =>
        val activeCls = if (idx == 0) " show active" else ""
        s"""
        <div class="tab-pane fade$activeCls"
             id="strategi-pane-$idx"
             role="tabpanel"
             aria-labelledby="strategi-tab-$idx"
             tabindex="0">
          ${renderStrategiCard(opsi, allowApplyStrategy)}
        </div>
        """
      }
      .mkString("\n")

    UiComponents.contentCard(
      s"""
      ${UiComponents.sectionHeader(
        title = "Rekomendasi Strategi Anggaran (Auto-Optimizer)",
        subtitle = Some("Semua opsi sudah memperhitungkan cadangan risiko iklim 15% dan tidak melebihi modal awal."),
        rightHtml = modeBadge
      )}
      <ul class="nav cp-strategy-tabs" role="tablist">
        $tabs
      </ul>
      <div class="tab-content">
        $panes
      </div>
      """,
      extraClass = "mb-4"
    )
  }

  private def renderStrategiCard(opsi: HasilOptimasiAnggaran, allowApplyStrategy: Boolean): String = {
    val totalSarana = opsi.items.map(_.subtotalRekomendasi).sum
    val rows = if (opsi.items.isEmpty) {
      """<tr><td colspan="8" class="text-center py-3 cp-text-muted">Belum ada sarana produksi yang dipilih pada simulasi ini.</td></tr>"""
    } else {
      opsi.items.zipWithIndex
        .map { case (item, idx) =>
          val (statusBadge, rowCls) =
            if (item.jumlahRekomendasi > item.jumlahAwal) {
              (UiComponents.badge("Ditambah", "sage"), "")
            } else if (item.jumlahRekomendasi < item.jumlahAwal) {
              if (item.jumlahRekomendasi <= 0) (UiComponents.badge("Dihilangkan", "danger"), " class=\"cp-row-danger\"")
              else (UiComponents.badge("Dipangkas", "warning"), " class=\"cp-row-warning\"")
            } else {
              (UiComponents.badge("Tetap", "neutral"), "")
            }

          s"""
          <tr$rowCls>
            <td class="text-center">${idx + 1}</td>
            <td><strong>${escapeHtml(item.nama)}</strong></td>
            <td>${UiComponents.categoryBadge(item.kategori)}</td>
            <td class="text-end cp-currency">${formatRupiah(item.hargaSatuan)}</td>
            <td class="text-center">${item.jumlahAwal}</td>
            <td class="text-center fw-semibold">${item.jumlahRekomendasi}</td>
            <td class="text-end cp-currency">${formatRupiah(item.subtotalRekomendasi)}</td>
            <td class="text-center">$statusBadge</td>
          </tr>
          """
        }
        .mkString("\n")
    }

    val applyForm = if (allowApplyStrategy) {
      s"""
      <form action="/simulate/step-2" method="GET" class="mt-3">
        <input type="hidden" name="strategi" value="${opsi.strategi}">
        ${UiComponents.primaryButton("Terapkan Opsi Ini", Some("circle-check"), "submit", "w-100")}
      </form>
      """
    } else ""

    s"""
    <div class="cp-strategy-panel">
      <div class="mb-3">
        <h3 class="cp-card-title fw-semibold mb-1">${escapeHtml(opsi.judulStrategi)}</h3>
        <p class="cp-text-muted cp-text-small mb-0">${escapeHtml(opsi.deskripsiStrategi)}</p>
      </div>

      ${UiComponents.responsiveTable(
        headersHtml = """<tr><th class="text-center" style="width: 44px;">No</th><th>Nama Produk</th><th>Kategori</th><th class="text-end">Harga</th><th class="text-center">Awal</th><th class="text-center">Rekomendasi</th><th class="text-end">Subtotal</th><th class="text-center">Status</th></tr>""",
        bodyHtml = s"<tbody>$rows</tbody>",
        maxHeightPx = Some(360)
      )}

      <div class="cp-stat-grid cp-stat-grid-3 mt-3 mb-3">
        ${UiComponents.statCard("Biaya Sarana", formatRupiah(totalSarana), "package")}
        ${UiComponents.statCard("Total Kebutuhan (+ 15%)", formatRupiah(opsi.totalBiayaRekomendasi), "wallet", Some(s"Cadangan: ${formatRupiah(opsi.cadanganRisikoIklim)}"))}
        ${UiComponents.statCard("Sisa Kas", formatRupiah(opsi.sisaKas), "circle-check")}
      </div>

      ${UiComponents.alertBox(s"Catatan: ${opsi.catatanEfisiensi}", "info", dismissible = false)}
      $applyForm
    </div>
    """
  }
}
