//> using scala 3.3.3
//> using dep com.lihaoyi::cask:0.9.4
//> using dep org.xerial:sqlite-jdbc:3.45.2.0

package cornplan

import cornplan.model.*
import cornplan.functional.FunctionalCore
import cornplan.db.Database
import cornplan.web.{ViewTemplates, FormParser}
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * ============================================================================
 * CORNPLAN: SISTEM PERENCANAAN PRODUKSI & MITIGASI RISIKO PERTANIAN JAGUNG
 * Main Entry Point & Web Server Routing (Scala 3 + Cask)
 * ============================================================================
 */
object Main extends cask.MainRoutes {

  override def host: String = "0.0.0.0"
  override def port: Int = 8080

  private def htmlResponse(body: String): cask.Response[String] = {
    cask.Response(
      data = body,
      statusCode = 200,
      headers = Seq("Content-Type" -> "text/html; charset=utf-8")
    )
  }

  private def jsonResponse(body: String): cask.Response[String] = {
    cask.Response(
      data = body,
      statusCode = 200,
      headers = Seq("Content-Type" -> "application/json; charset=utf-8")
    )
  }

  // ==========================================================================
  // 1. ROUTE UTAMA: PERENCANAAN & SIMULASI LAHAN JAGUNG
  // ==========================================================================

  @cask.get("/")
  def index() = {
    val products = Database.getAllProducts()
    htmlResponse(ViewTemplates.simulationPage(products, None))
  }

  @cask.post("/simulate")
  def handleSimulate(request: cask.Request) = {
    val rawBody = new String(request.readAllBytes(), "UTF-8")
    val form = FormParser.parse(rawBody)

    val planName = FormParser.getString(form, "planName", "Rencana Tanam Jagung")
    val landAreaHa = FormParser.getDouble(form, "landAreaHa", 1.0)
    val initialCapital = FormParser.getDouble(form, "initialCapital", 0.0)
    val inflationPct = FormParser.getDouble(form, "inflationPct", 0.0)
    val seedDiscountPct = FormParser.getDouble(form, "seedDiscountPct", 0.0)
    val sellingPricePerKg = FormParser.getDouble(form, "sellingPricePerKg", 5500.0)

    val products = Database.getAllProducts()

    // Membentuk daftar BudgetItem dari input formulir
    val budgetItems = products.map { p =>
      val qty = FormParser.getDouble(form, s"qty_${p.id}", 0.0)
      BudgetItem(
        productId = p.id,
        productName = p.name,
        category = p.category,
        unit = p.unit,
        unitPrice = p.basePrice,
        quantity = qty,
        adjustedPrice = p.basePrice
      )
    }

    val nowStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
    val plan = ProductionPlan(
      id = 0L,
      planName = planName,
      landAreaHa = landAreaHa,
      initialCapital = initialCapital,
      inflationPct = inflationPct,
      seedDiscountPct = seedDiscountPct,
      sellingPricePerKg = sellingPricePerKg,
      createdAt = nowStr,
      items = budgetItems
    )

    // [EKSEKUSI FP CORE]: Menjalankan seluruh kalkulasi fungsional murni
    val report = FunctionalCore.runFullSimulation(plan)

    htmlResponse(ViewTemplates.simulationPage(products, Some(report)))
  }

  @cask.post("/save-plan")
  def handleSavePlan(request: cask.Request) = {
    val rawBody = new String(request.readAllBytes(), "UTF-8")
    val form = FormParser.parse(rawBody)

    val planName = FormParser.getString(form, "planName", "Rencana Tanam Jagung")
    val landAreaHa = FormParser.getDouble(form, "landAreaHa", 1.0)
    val initialCapital = FormParser.getDouble(form, "initialCapital", 0.0)
    val inflationPct = FormParser.getDouble(form, "inflationPct", 0.0)
    val seedDiscountPct = FormParser.getDouble(form, "seedDiscountPct", 0.0)
    val sellingPricePerKg = FormParser.getDouble(form, "sellingPricePerKg", 5500.0)

    val products = Database.getAllProducts()
    val budgetItems = products.flatMap { p =>
      val qty = FormParser.getDouble(form, s"qty_${p.id}", 0.0)
      if (qty > 0) {
        val adjustedPrice = FunctionalCore.applyDynamicPricing(
          BudgetItem(p.id, p.name, p.category, p.unit, p.basePrice, qty, p.basePrice),
          inflationPct,
          seedDiscountPct
        ).adjustedPrice

        Some(BudgetItem(
          productId = p.id,
          productName = p.name,
          category = p.category,
          unit = p.unit,
          unitPrice = p.basePrice,
          quantity = qty,
          adjustedPrice = adjustedPrice
        ))
      } else None
    }

    val nowStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
    val plan = ProductionPlan(
      id = 0L,
      planName = planName,
      landAreaHa = landAreaHa,
      initialCapital = initialCapital,
      inflationPct = inflationPct,
      seedDiscountPct = seedDiscountPct,
      sellingPricePerKg = sellingPricePerKg,
      createdAt = nowStr,
      items = budgetItems
    )

    Database.savePlan(plan)
    cask.Redirect("/plans?msg=saved")
  }

  // ==========================================================================
  // 2. ROUTE RIWAYAT RENCANA TERSIMPAN (PERSISTENCE)
  // ==========================================================================

  @cask.get("/plans")
  def listPlans(msg: Option[String] = None) = {
    val plans = Database.getAllPlans()
    val messageText = msg match {
      case Some("saved") => Some("Rencana tanam berhasil disimpan ke dalam database SQLite!")
      case Some("deleted") => Some("Rencana tanam berhasil dihapus dari database.")
      case _ => None
    }
    htmlResponse(ViewTemplates.plansHistoryPage(plans, messageText))
  }

  @cask.get("/plans/view/:id")
  def viewPlan(id: Long) = {
    Database.getPlanById(id) match {
      case Some(plan) =>
        val products = Database.getAllProducts()
        val report = FunctionalCore.runFullSimulation(plan)
        htmlResponse(ViewTemplates.simulationPage(products, Some(report), Some(s"Menampilkan Rencana: ${plan.planName} (Tersimpan di Database)")))
      case None =>
        cask.Redirect("/plans")
    }
  }

  @cask.post("/plans/delete/:id")
  def deletePlan(id: Long) = {
    Database.deletePlan(id)
    cask.Redirect("/plans?msg=deleted")
  }

  // ==========================================================================
  // 3. ROUTE CRUD SARANA PRODUKSI / PRODUK (BARANG YANG DAPAT DIBELI)
  // ==========================================================================

  @cask.get("/products")
  def listProducts(msg: Option[String] = None) = {
    val products = Database.getAllProducts()
    val messageText = msg match {
      case Some("created") => Some("Sarana produksi baru berhasil ditambahkan ke database!")
      case Some("updated") => Some("Data sarana produksi berhasil diperbarui!")
      case Some("deleted") => Some("Sarana produksi berhasil dihapus dari database.")
      case _ => None
    }
    htmlResponse(ViewTemplates.productsPage(products, messageText))
  }

  @cask.post("/products/create")
  def createProduct(request: cask.Request) = {
    val rawBody = new String(request.readAllBytes(), "UTF-8")
    val form = FormParser.parse(rawBody)

    val name = FormParser.getString(form, "name", "")
    val category = FormParser.getString(form, "category", "Benih")
    val unit = FormParser.getString(form, "unit", "Kg")
    val basePrice = FormParser.getDouble(form, "basePrice", 0.0)
    val stock = FormParser.getDouble(form, "stock", 0.0)
    val description = FormParser.getString(form, "description", "")

    if (name.nonEmpty) {
      Database.createProduct(name, category, unit, basePrice, stock, description)
    }
    cask.Redirect("/products?msg=created")
  }

  @cask.post("/products/edit/:id")
  def editProduct(id: Long, request: cask.Request) = {
    val rawBody = new String(request.readAllBytes(), "UTF-8")
    val form = FormParser.parse(rawBody)

    val name = FormParser.getString(form, "name", "")
    val category = FormParser.getString(form, "category", "Benih")
    val unit = FormParser.getString(form, "unit", "Kg")
    val basePrice = FormParser.getDouble(form, "basePrice", 0.0)
    val stock = FormParser.getDouble(form, "stock", 0.0)
    val description = FormParser.getString(form, "description", "")

    if (name.nonEmpty) {
      Database.updateProduct(id, name, category, unit, basePrice, stock, description)
    }
    cask.Redirect("/products?msg=updated")
  }

  @cask.post("/products/delete/:id")
  def deleteProduct(id: Long) = {
    Database.deleteProduct(id)
    cask.Redirect("/products?msg=deleted")
  }

  // ==========================================================================
  // 4. REST API JSON (UNTUK INTEGRASI & PENGUJIAN)
  // ==========================================================================

  @cask.get("/api/products")
  def apiProducts() = {
    val products = Database.getAllProducts()
    val json = products.map { p =>
      s"""{"id":${p.id},"name":"${escape(p.name)}","category":"${escape(p.category)}","unit":"${escape(p.unit)}","basePrice":${p.basePrice},"stock":${p.stock},"description":"${escape(p.description)}"}"""
    }.mkString("[", ",", "]")
    jsonResponse(json)
  }

  private def escape(s: String): String = {
    if (s == null) ""
    else s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "")
  }

  // ==========================================================================
  // INISIALISASI DATABASE & SERVER
  // ==========================================================================

  println("=" * 70)
  println("🌽 Inisialisasi CornPlan Database (SQLite)...")
  Database.init()
  println("✅ Database SQLite siap (cornplan.db)")
  println("🌽 Memulai Cask Web Server...")
  println("🌐 Server CornPlan aktif di http://localhost:8080")
  println("=" * 70)

  initialize()
}
