package cornplan.utils

import cornplan.functional.FunctionalCore
import cornplan.model.Account

object HtmlUtils {

  def canSimulate(currentUser: Option[Account]): Boolean = {
    !currentUser.exists(_.role.equalsIgnoreCase("Pengelola Usaha Pertanian"))
  }

  def escapeHtml(text: String): String = {
    Option(text)
      .getOrElse("")
      .replace("&", "&amp;")
      .replace("<", "&lt;")
      .replace(">", "&gt;")
      .replace("\"", "&quot;")
      .replace("'", "&#39;")
  }

  def formatQuantity(value: Double): String = {
    if (math.abs(value - math.rint(value)) < 0.005) f"${math.rint(value)}%.0f"
    else f"$value%.2f"
  }

  def formatUnitQuantity(value: Double): String = {
    math.max(0L, math.floor(value).toLong).toString
  }

  def formatRupiah(value: Double): String = {
    s"Rp ${FunctionalCore.formatCurrency(value)}"
  }

  def icon(name: String, extraClass: String = ""): String = {
    val cls = if (extraClass.nonEmpty) s""" class="$extraClass"""" else ""
    s"""<i data-lucide="${escapeHtml(name)}"$cls aria-hidden="true"></i>"""
  }

  def categoryIconName(category: String): String = {
    Option(category).getOrElse("").trim.toLowerCase match {
      case "benih" | "seeds"            => "sprout"
      case "pupuk" | "fertilizer"       => "flask-conical"
      case "pestisida" | "irrigation"   => "droplets"
      case "tenaga kerja" | "equipment" => "wrench"
      case _                            => "package"
    }
  }
}
