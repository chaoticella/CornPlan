package cornplan.web.components

import cornplan.utils.HtmlUtils.{escapeHtml, icon, categoryIconName}

object UiComponents {

  def primaryButton(
      label: String,
      iconName: Option[String] = None,
      btnType: String = "submit",
      extraClass: String = ""
  ): String = {
    val ic = iconName.map(n => icon(n)).getOrElse("")
    s"""<button type="$btnType" class="cp-btn cp-btn-primary $extraClass">$ic<span>${escapeHtml(label)}</span></button>"""
  }

  def primaryLinkButton(
      label: String,
      href: String,
      iconName: Option[String] = None,
      extraClass: String = ""
  ): String = {
    val ic = iconName.map(n => icon(n)).getOrElse("")
    s"""<a href="${escapeHtml(href)}" class="cp-btn cp-btn-primary $extraClass">$ic<span>${escapeHtml(label)}</span></a>"""
  }

  def secondaryLinkButton(
      label: String,
      href: String,
      iconName: Option[String] = None,
      extraClass: String = ""
  ): String = {
    val ic = iconName.map(n => icon(n)).getOrElse("")
    s"""<a href="${escapeHtml(href)}" class="cp-btn cp-btn-secondary $extraClass">$ic<span>${escapeHtml(label)}</span></a>"""
  }

  def outlineLinkButton(
      label: String,
      href: String,
      iconName: Option[String] = None,
      extraClass: String = ""
  ): String = {
    val ic = iconName.map(n => icon(n)).getOrElse("")
    s"""<a href="${escapeHtml(href)}" class="cp-btn cp-btn-outline $extraClass">$ic<span>${escapeHtml(label)}</span></a>"""
  }

  def pageHeader(
      title: String,
      subtitle: String,
      actionsHtml: String = ""
  ): String = {
    val actions = if (actionsHtml.nonEmpty) s"""<div class="cp-page-header-actions">$actionsHtml</div>""" else ""
    s"""
    <div class="cp-page-header">
      <div>
        <h1 class="cp-page-title">${escapeHtml(title)}</h1>
        <p class="cp-page-subtitle">${escapeHtml(subtitle)}</p>
      </div>
      $actions
    </div>
    """
  }

  def sectionHeader(
      title: String,
      subtitle: Option[String] = None,
      rightHtml: String = ""
  ): String = {
    val sub = subtitle.map(s => s"""<p class="cp-text-muted cp-text-small mb-0">${escapeHtml(s)}</p>""").getOrElse("")
    val right = if (rightHtml.nonEmpty) s"""<div>$rightHtml</div>""" else ""
    s"""
    <div class="cp-section-header">
      <div>
        <h2 class="cp-section-title">$title</h2>
        $sub
      </div>
      $right
    </div>
    """
  }

  def statCard(
      label: String,
      value: String,
      iconName: String,
      subText: Option[String] = None,
      tone: String = ""
  ): String = {
    val toneCls = if (tone.nonEmpty) s" $tone" else ""
    val sub = subText.map(s => s"""<div class="cp-stat-sub">${escapeHtml(s)}</div>""").getOrElse("")
    s"""
    <div class="cp-stat-card">
      <div class="cp-stat-top">
        <span class="cp-stat-label">${escapeHtml(label)}</span>
        <span class="cp-stat-icon$toneCls">${icon(iconName)}</span>
      </div>
      <div class="cp-stat-value">${escapeHtml(value)}</div>
      $sub
    </div>
    """
  }

  def contentCard(bodyHtml: String, extraClass: String = ""): String = {
    val cls = if (extraClass.nonEmpty) s" $extraClass" else ""
    s"""<div class="cp-card$cls">$bodyHtml</div>"""
  }

  def alertBox(
      message: String,
      variant: String = "success",
      dismissible: Boolean = true
  ): String = {
    val iconName = variant match {
      case "danger"  => "circle-x"
      case "warning" => "alert-triangle"
      case "info"    => "info"
      case _         => "circle-check"
    }
    val closeBtn = if (dismissible) {
      s"""<button type="button" class="cp-alert-close" data-bs-dismiss="alert" aria-label="Tutup">${icon("x", "lucide-sm")}</button>"""
    } else ""
    s"""
    <div class="cp-alert cp-alert-$variant alert fade show" role="alert">
      ${icon(iconName)}
      <div class="cp-alert-body">${escapeHtml(message)}</div>
      $closeBtn
    </div>
    """
  }

  def badge(label: String, variant: String = "sage"): String = {
    s"""<span class="cp-badge cp-badge-$variant">${escapeHtml(label)}</span>"""
  }

  def categoryBadge(category: String): String = {
    val variant = category match {
      case "Benih"        => "sage"
      case "Pupuk"        => "info"
      case "Pestisida"    => "warning"
      case "Tenaga Kerja" => "neutral"
      case _              => "neutral"
    }
    val ic = categoryIconName(category)
    s"""<span class="cp-category-cell"><span class="cp-cat-icon">${icon(ic)}</span><span class="cp-badge cp-badge-$variant">${escapeHtml(category)}</span></span>"""
  }

  def emptyState(
      title: String,
      description: String,
      iconName: String = "package",
      actionHtml: String = ""
  ): String = {
    s"""
    <div class="cp-empty-state">
      <div class="cp-empty-icon">${icon(iconName, "lucide-xl")}</div>
      <div class="cp-empty-title">${escapeHtml(title)}</div>
      <p class="cp-empty-desc">${escapeHtml(description)}</p>
      $actionHtml
    </div>
    """
  }

  def responsiveTable(
      headersHtml: String,
      bodyHtml: String,
      footerHtml: String = "",
      maxHeightPx: Option[Int] = None
  ): String = {
    val style = maxHeightPx.map(h => s""" style="max-height: ${h}px; overflow-y: auto;" """).getOrElse("")
    val tfoot = if (footerHtml.nonEmpty) s"<tfoot>$footerHtml</tfoot>" else ""
    s"""
    <div class="cp-table-wrap"$style>
      <table class="cp-table">
        <thead>$headersHtml</thead>
        $bodyHtml
        $tfoot
      </table>
    </div>
    """
  }

  def formInput(
      name: String,
      label: String,
      inputType: String = "text",
      value: String = "",
      placeholder: String = "",
      helpText: Option[String] = None,
      required: Boolean = false,
      step: Option[String] = None,
      min: Option[String] = None,
      prefix: Option[String] = None,
      suffix: Option[String] = None,
      extraInputClass: String = ""
  ): String = {
    val reqAttr = if (required) " required" else ""
    val stepAttr = step.map(s => s""" step="$s"""").getOrElse("")
    val minAttr = min.map(m => s""" min="$m"""").getOrElse("")
    val phAttr = if (placeholder.nonEmpty) s""" placeholder="${escapeHtml(placeholder)}"""" else ""
    val leftCls = if (prefix.isDefined) " has-left-addon" else ""
    val rightCls = if (suffix.isDefined) " has-right-addon" else ""
    val cls = s"cp-form-control$leftCls$rightCls${if (extraInputClass.nonEmpty) s" $extraInputClass" else ""}"

    val inputTag =
      s"""<input type="$inputType" class="$cls" name="${escapeHtml(name)}" id="${escapeHtml(name)}" value="${escapeHtml(value)}"$phAttr$stepAttr$minAttr$reqAttr>"""

    val wrappedInput = if (prefix.isDefined || suffix.isDefined) {
      val leftAddon = prefix.map(p => s"""<span class="cp-input-addon cp-input-addon-left">${escapeHtml(p)}</span>""").getOrElse("")
      val rightAddon = suffix.map(s => s"""<span class="cp-input-addon cp-input-addon-right">${escapeHtml(s)}</span>""").getOrElse("")
      s"""<div class="cp-input-group">$leftAddon$inputTag$rightAddon</div>"""
    } else inputTag

    val help = helpText.map(h => s"""<div class="cp-form-help">${escapeHtml(h)}</div>""").getOrElse("")

    s"""
    <div class="cp-form-group">
      <label class="cp-form-label" for="${escapeHtml(name)}">${escapeHtml(label)}</label>
      $wrappedInput
      $help
    </div>
    """
  }

  def formSelect(
      name: String,
      label: String,
      options: List[(String, String)],
      selectedValue: String,
      required: Boolean = false
  ): String = {
    val reqAttr = if (required) " required" else ""
    val optionsHtml = options
      .map { case (optVal, optLabel) =>
        val sel = if (optVal == selectedValue) " selected" else ""
        s"""<option value="${escapeHtml(optVal)}"$sel>${escapeHtml(optLabel)}</option>"""
      }
      .mkString("\n")
    s"""
    <div class="cp-form-group">
      <label class="cp-form-label" for="${escapeHtml(name)}">${escapeHtml(label)}</label>
      <select class="cp-form-select" name="${escapeHtml(name)}" id="${escapeHtml(name)}"$reqAttr>
        $optionsHtml
      </select>
    </div>
    """
  }

  def confirmationModal(): String = {
    s"""
    <div class="modal fade" id="cpConfirmModal" tabindex="-1" aria-hidden="true">
      <div class="modal-dialog modal-dialog-centered modal-sm">
        <div class="modal-content cp-modal">
          <div class="modal-header cp-modal-header">
            <h5 class="modal-title cp-card-title fw-semibold d-flex align-items-center gap-2 mb-0">
              ${icon("alert-triangle")}
              <span>Konfirmasi Hapus</span>
            </h5>
            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Tutup"></button>
          </div>
          <div class="modal-body cp-modal-body">
            <p class="mb-0 cp-text-small" id="cpConfirmMessage">Apakah Anda yakin ingin menghapus data ini?</p>
          </div>
          <div class="modal-footer cp-modal-footer">
            <button type="button" class="cp-btn cp-btn-outline cp-btn-sm" data-bs-dismiss="modal">Batal</button>
            <button type="button" class="cp-btn cp-btn-danger-outline cp-btn-sm" id="cpConfirmAcceptBtn">Ya, Hapus</button>
          </div>
        </div>
      </div>
    </div>
    """
  }
}
