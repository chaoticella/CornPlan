//> using scala 3.3.3
//> using dep com.lihaoyi::cask:0.9.4
//> using dep org.xerial:sqlite-jdbc:3.45.2.0

package cornplan

import cornplan.model.*
import cornplan.functional.FunctionalCore
import cornplan.db.Database
import cornplan.security.PasswordHasher
import cornplan.web.{ViewTemplates, FormParser}
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import scala.collection.concurrent.TrieMap

object Main extends cask.MainRoutes {

  override def host: String = "0.0.0.0"
  override def port: Int = 8080

  private val SessionCookieName = "cornplan_session"
  private val SessionTtlMillis: Long = 7L * 24 * 60 * 60 * 1000

  val serverBootId: String = UUID.randomUUID().toString

  private def htmlResponse(
      body: String,
      statusCode: Int = 200
  ): cask.Response[String] = {
    cask.Response(
      data = body,
      statusCode = statusCode,
      headers = Seq("Content-Type" -> "text/html; charset=utf-8")
    )
  }

  private def jsonResponse(
      body: String,
      statusCode: Int = 200
  ): cask.Response[String] = {
    cask.Response(
      data = body,
      statusCode = statusCode,
      headers = Seq("Content-Type" -> "application/json; charset=utf-8")
    )
  }

  private def seeOther(url: String): cask.Response[String] = {
    cask.Response("", 303, Seq("Location" -> url))
  }

  private def sessionCookie(
      token: String,
      maxAgeSeconds: Option[Int]
  ): cask.Cookie = {
    cask.Cookie(
      name = SessionCookieName,
      value = token,
      path = "/",
      maxAge = maxAgeSeconds.map(Integer.valueOf).orNull,
      httpOnly = true,
      secure = false,
      sameSite = "Lax"
    )
  }

  private def isCurrentBootToken(token: String): Boolean = {
    token != null && token.startsWith(serverBootId + ".")
  }

  private def currentAccount(request: cask.Request): Option[Account] = {
    request.cookies
      .get(SessionCookieName)
      .map(cookie => cookie.value)
      .filter(token => isCurrentBootToken(token))
      .map(token => PasswordHasher.hashToken(token))
      .flatMap(tokenHash => Database.getAccountBySessionToken(tokenHash))
  }

  private def requireUser(request: cask.Request)(
      onGuest: => cask.Response[String]
  )(
      onUser: Account => cask.Response[String]
  ): cask.Response[String] = {
    currentAccount(request) match {
      case Some(account) => onUser(account)
      case None          => onGuest
    }
  }

  private val wizardStates = TrieMap.empty[Long, SimulationWizardState]

  private def wizardOf(account: Account): SimulationWizardState = {
    wizardStates.getOrElse(account.id, SimulationWizardState.default)
  }

  private def saveWizard(
      account: Account,
      state: SimulationWizardState
  ): Unit = {
    wizardStates.update(account.id, state)
  }

  private def parseStep1(
      form: Map[String, String],
      base: SimulationWizardState
  ): SimulationWizardState = {
    base.copy(
      planName = FormParser.getString(form, "planName", base.planName),
      landAreaHa = FormParser.getDouble(form, "landAreaHa", base.landAreaHa),
      initialCapital =
        FormParser.getDouble(form, "initialCapital", base.initialCapital),
      inflationPct =
        FormParser.getDouble(form, "inflationPct", base.inflationPct),
      seedDiscountPct =
        FormParser.getDouble(form, "seedDiscountPct", base.seedDiscountPct),
      sellingPricePerKg =
        FormParser.getDouble(form, "sellingPricePerKg", base.sellingPricePerKg)
    )
  }

  private def parseStep2(
      form: Map[String, String],
      base: SimulationWizardState,
      products: List[Product]
  ): SimulationWizardState = {
    val quantities = products.map { product =>
      val raw = FormParser.getDouble(
        form,
        s"qty_${product.id}",
        base.quantities.getOrElse(product.id, 0.0)
      )
      product.id -> math.max(0.0, math.floor(raw))
    }.toMap
    base.copy(quantities = quantities)
  }

  private def applyRecommendationToWizard(
      state: SimulationWizardState,
      hasil: HasilOptimasiAnggaran
  ): SimulationWizardState = {
    val hasilMap = hasil.items
      .map(item => item.productId -> item.jumlahRekomendasi.toDouble)
      .toMap
    state.copy(quantities = state.quantities ++ hasilMap)
  }

  private def buildPlanFromWizard(
      state: SimulationWizardState,
      products: List[Product]
  ): ProductionPlan = {
    val nowStr = LocalDateTime
      .now()
      .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
    val budgetItems = products.map { product =>
      BudgetItem(
        productId = product.id,
        productName = product.name,
        category = product.category,
        unit = product.unit,
        unitPrice = product.basePrice,
        quantity = state.quantities.getOrElse(product.id, 0.0),
        adjustedPrice = product.basePrice
      )
    }

    ProductionPlan(
      id = 0L,
      planName = state.planName,
      landAreaHa = state.landAreaHa,
      initialCapital = state.initialCapital,
      inflationPct = state.inflationPct,
      seedDiscountPct = state.seedDiscountPct,
      sellingPricePerKg = state.sellingPricePerKg,
      createdAt = nowStr,
      items = budgetItems
    )
  }

  private def runWizardSimulation(
      state: SimulationWizardState,
      products: List[Product]
  ): (FullSimulationReport, List[HasilOptimasiAnggaran]) = {
    val plan = buildPlanFromWizard(state, products)
    val report = FunctionalCore.runFullSimulation(plan)
    val options = FunctionalCore.generateRecommendationOptions(
      items = report.plan.items,
      modalAwal = report.plan.initialCapital,
      products = products
    )
    (report, options)
  }

  private def parseStrategi(raw: Option[String]): Option[StrategiOptimasi] = {
    raw.flatMap { value =>
      StrategiOptimasi.values.find(_.toString.equalsIgnoreCase(value.trim))
    }
  }

  private def renderStep2(
      account: Account,
      state: SimulationWizardState,
      msg: Option[String]
  ): cask.Response[String] = {
    val messageText = msg match {
      case Some("applied") =>
        Some(
          "Rekomendasi strategi berhasil diterapkan ke kolom kebutuhan sarana produksi."
        )
      case _ => None
    }
    htmlResponse(
      ViewTemplates.simulationStep2Page(
        Database.getAllProducts(),
        state,
        Some(account),
        messageText
      )
    )
  }

  @cask.get("/login")
  def loginPage(request: cask.Request, msg: Option[String] = None) = {
    currentAccount(request) match {
      case Some(_) =>
        cask.Redirect("/")
      case None =>
        val notice = msg.collect { case "logout" =>
          "Anda telah berhasil keluar dari sistem. Sampai jumpa kembali!"
        }
        htmlResponse(ViewTemplates.loginPage(noticeOpt = notice))
    }
  }

  @cask.post("/login")
  def handleLogin(request: cask.Request) = {
    val rawBody = new String(request.readAllBytes(), "UTF-8")
    val form = FormParser.parse(rawBody)

    val username = FormParser.getString(form, "username", "").trim
    val password = FormParser.getString(form, "password", "")

    Database.authenticate(username, password) match {
      case Some(account) =>
        val token = s"$serverBootId.${PasswordHasher.generateSessionToken()}"
        Database.createSession(
          accountId = account.id,
          tokenHash = PasswordHasher.hashToken(token),
          ttlMillis = SessionTtlMillis
        )
        cask.Response(
          data = "",
          statusCode = 303,
          headers = Seq("Location" -> "/"),
          cookies = Seq(sessionCookie(token, None))
        )

      case None =>
        htmlResponse(
          ViewTemplates.loginPage(
            errorOpt = Some(
              "Username atau password salah. Periksa kembali data login Anda."
            ),
            username = username
          ),
          statusCode = 401
        )
    }
  }

  @cask.post("/logout")
  def handleLogout(request: cask.Request) = {
    currentAccount(request).foreach { account =>
      wizardStates.remove(account.id)
    }
    request.cookies.get(SessionCookieName).foreach { cookie =>
      Database.deleteSession(PasswordHasher.hashToken(cookie.value))
    }
    cask.Response(
      data = "",
      statusCode = 303,
      headers = Seq("Location" -> "/login?msg=logout"),
      cookies = Seq(sessionCookie("", Some(0)))
    )
  }

  @cask.staticResources("/public")
  def staticPublic() = "public"

  @cask.get("/")
  def index(request: cask.Request) = {
    requireUser(request)(cask.Redirect("/login")) { account =>
      val plans = Database.getAllPlans()
      val products = Database.getAllProducts()
      htmlResponse(ViewTemplates.dashboardPage(plans, products, Some(account)))
    }
  }

  private def requireSimulator(
      request: cask.Request
  )(onAllowed: Account => cask.Response[String]): cask.Response[String] = {
    requireUser(request)(seeOther("/login")) { account =>
      if (cornplan.utils.HtmlUtils.canSimulate(Some(account))) onAllowed(account)
      else seeOther("/")
    }
  }

  @cask.get("/simulate")
  def simulateEntry(request: cask.Request) = {
    requireSimulator(request) { account =>
      htmlResponse(
        ViewTemplates.simulationStep1Page(wizardOf(account), Some(account))
      )
    }
  }

  @cask.get("/simulate/step-1")
  def simulateStep1(request: cask.Request) = {
    requireSimulator(request) { account =>
      htmlResponse(
        ViewTemplates.simulationStep1Page(wizardOf(account), Some(account))
      )
    }
  }

  /** Menyimpan Halaman 1 ke state server lalu lanjut ke Halaman 2. */
  private def saveStep1AndContinue(
      request: cask.Request,
      account: Account
  ): cask.Response[String] = {
    val rawBody = new String(request.readAllBytes(), "UTF-8")
    val form = FormParser.parse(rawBody)
    val nextState = parseStep1(form, wizardOf(account))
    saveWizard(account, nextState)
    seeOther("/simulate/step-2")
  }

  @cask.post("/simulate/step-1")
  def handleSimulateStep1(request: cask.Request) = {
    requireSimulator(request) { account =>
      saveStep1AndContinue(request, account)
    }
  }

  /** Alias kompatibilitas untuk form lama yang masih mem-POST ke /simulate. */
  @cask.post("/simulate")
  def handleSimulateLegacy(request: cask.Request) = {
    requireSimulator(request) { account =>
      saveStep1AndContinue(request, account)
    }
  }

  @cask.get("/simulate/step-2")
  def simulateStep2(
      request: cask.Request,
      msg: Option[String] = None,
      strategi: Option[String] = None
  ) = {
    requireSimulator(request) { account =>
      wizardStates.get(account.id) match {
        case None =>
          seeOther("/simulate/step-1")

        case Some(state) =>
          parseStrategi(strategi) match {
            case Some(chosen) =>
              val products = Database.getAllProducts()
              val (_, options) = runWizardSimulation(state, products)
              options.find(_.strategi == chosen) match {
                case Some(hasil) =>
                  val updated = applyRecommendationToWizard(state, hasil)
                  saveWizard(account, updated)
                  // Redirect agar refresh tidak menerapkan strategi berulang kali
                  seeOther("/simulate/step-2?msg=applied")
                case None =>
                  renderStep2(account, state, msg)
              }

            case None =>
              renderStep2(account, state, msg)
          }
      }
    }
  }

  @cask.post("/simulate/step-2")
  def handleSimulateStep2(request: cask.Request) = {
    requireSimulator(request) { account =>
      val rawBody = new String(request.readAllBytes(), "UTF-8")
      val form = FormParser.parse(rawBody)
      val products = Database.getAllProducts()
      val nextState = parseStep2(form, wizardOf(account), products)
      saveWizard(account, nextState)
      seeOther("/simulate/report")
    }
  }

  @cask.get("/simulate/report")
  def simulateReport(request: cask.Request) = {
    requireSimulator(request) { account =>
      wizardStates.get(account.id) match {
        case None =>
          seeOther("/simulate/step-1")
        case Some(state) =>
          val products = Database.getAllProducts()
          val (report, options) = runWizardSimulation(state, products)
          htmlResponse(
            ViewTemplates.simulationReportPage(
              report = report,
              currentUser = Some(account),
              optimizationOptions = options
            )
          )
      }
    }
  }

  @cask.post("/simulate/apply-recommendation")
  def handleApplyRecommendation(request: cask.Request) = {
    requireSimulator(request) { account =>
      wizardStates.get(account.id) match {
        case None =>
          seeOther("/simulate/step-1")
        case Some(state) =>
          val products = Database.getAllProducts()
          val (_, options) = runWizardSimulation(state, products)
          val chosen = options
            .find(_.strategi == StrategiOptimasi.EfisiensiEkonomis)
            .orElse(options.headOption)
          chosen.foreach { hasil =>
            saveWizard(account, applyRecommendationToWizard(state, hasil))
          }
          seeOther("/simulate/step-2?msg=applied")
      }
    }
  }

  @cask.post("/save-plan")
  def handleSavePlan(request: cask.Request) = {
    requireSimulator(request) { _ =>
      val rawBody = new String(request.readAllBytes(), "UTF-8")
      val form = FormParser.parse(rawBody)

      val planName =
        FormParser.getString(form, "planName", "Rencana Tanam Jagung")
      val landAreaHa = FormParser.getDouble(form, "landAreaHa", 1.0)
      val initialCapital = FormParser.getDouble(form, "initialCapital", 0.0)
      val inflationPct = FormParser.getDouble(form, "inflationPct", 0.0)
      val seedDiscountPct = FormParser.getDouble(form, "seedDiscountPct", 0.0)
      val sellingPricePerKg =
        FormParser.getDouble(form, "sellingPricePerKg", 5500.0)

      val products = Database.getAllProducts()
      val budgetItems = products.flatMap { p =>
        val qty = FormParser.getDouble(form, s"qty_${p.id}", 0.0)
        if (qty > 0) {
          val adjustedPrice = FunctionalCore
            .applyDynamicPricing(
              BudgetItem(
                p.id,
                p.name,
                p.category,
                p.unit,
                p.basePrice,
                qty,
                p.basePrice
              ),
              inflationPct,
              seedDiscountPct
            )
            .adjustedPrice

          Some(
            BudgetItem(
              productId = p.id,
              productName = p.name,
              category = p.category,
              unit = p.unit,
              unitPrice = p.basePrice,
              quantity = qty,
              adjustedPrice = adjustedPrice
            )
          )
        } else None
      }

      val nowStr = LocalDateTime
        .now()
        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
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
      seeOther("/plans?msg=saved")
    }
  }

  @cask.get("/plans")
  def listPlans(request: cask.Request, msg: Option[String] = None) = {
    requireUser(request)(cask.Redirect("/login")) { account =>
      val plans = Database.getAllPlans()
      val messageText = msg match {
        case Some("saved") =>
          Some("Rencana tanam berhasil disimpan ke dalam database SQLite!")
        case Some("deleted") =>
          Some("Rencana tanam berhasil dihapus dari database.")
        case _ => None
      }
      htmlResponse(
        ViewTemplates.plansHistoryPage(plans, messageText, Some(account))
      )
    }
  }

  @cask.get("/plans/view/:id")
  def viewPlan(id: Long, request: cask.Request) = {
    requireUser(request)(cask.Redirect("/login")) { account =>
      Database.getPlanById(id) match {
        case Some(plan) =>
          val products = Database.getAllProducts()
          val report = FunctionalCore.runFullSimulation(plan)
          val optimization = FunctionalCore.optimizeBudgetAllocation(
            items = report.plan.items,
            modalAwal = report.plan.initialCapital,
            products = products
          )
          htmlResponse(
            ViewTemplates.planDetailPage(
              report = report,
              optimizationOpt = Some(optimization),
              currentUser = Some(account)
            )
          )
        case None =>
          cask.Redirect("/plans")
      }
    }
  }

  @cask.post("/plans/delete/:id")
  def deletePlan(id: Long, request: cask.Request) = {
    requireSimulator(request) { _ =>
      Database.deletePlan(id)
      seeOther("/plans?msg=deleted")
    }
  }

  @cask.get("/products")
  def listProducts(request: cask.Request, msg: Option[String] = None) = {
    requireUser(request)(cask.Redirect("/login")) { account =>
      val products = Database.getAllProducts()
      val messageText = msg match {
        case Some("created") =>
          Some("Sarana produksi baru berhasil ditambahkan ke database!")
        case Some("updated") =>
          Some("Data sarana produksi berhasil diperbarui!")
        case Some("deleted") =>
          Some("Sarana produksi berhasil dihapus dari database.")
        case _ => None
      }
      htmlResponse(
        ViewTemplates.productsPage(products, messageText, Some(account))
      )
    }
  }

  @cask.post("/products/create")
  def createProduct(request: cask.Request) = {
    requireUser(request)(seeOther("/login")) { _ =>
      val rawBody = new String(request.readAllBytes(), "UTF-8")
      val form = FormParser.parse(rawBody)

      val name = FormParser.getString(form, "name", "")
      val category = FormParser.getString(form, "category", "Benih")
      val unit = FormParser.getString(form, "unit", "Kg")
      val basePrice = FormParser.getDouble(form, "basePrice", 0.0)
      val stock = FormParser.getDouble(form, "stock", 0.0)
      val description = FormParser.getString(form, "description", "")

      if (name.nonEmpty) {
        Database.createProduct(
          name,
          category,
          unit,
          basePrice,
          stock,
          description
        )
      }
      seeOther("/products?msg=created")
    }
  }

  @cask.post("/products/edit/:id")
  def editProduct(id: Long, request: cask.Request) = {
    requireUser(request)(seeOther("/login")) { _ =>
      val rawBody = new String(request.readAllBytes(), "UTF-8")
      val form = FormParser.parse(rawBody)

      val name = FormParser.getString(form, "name", "")
      val category = FormParser.getString(form, "category", "Benih")
      val unit = FormParser.getString(form, "unit", "Kg")
      val basePrice = FormParser.getDouble(form, "basePrice", 0.0)
      val stock = FormParser.getDouble(form, "stock", 0.0)
      val description = FormParser.getString(form, "description", "")

      if (name.nonEmpty) {
        Database.updateProduct(
          id,
          name,
          category,
          unit,
          basePrice,
          stock,
          description
        )
      }
      seeOther("/products?msg=updated")
    }
  }

  @cask.post("/products/delete/:id")
  def deleteProduct(id: Long, request: cask.Request) = {
    requireUser(request)(seeOther("/login")) { _ =>
      Database.deleteProduct(id)
      seeOther("/products?msg=deleted")
    }
  }

  @cask.get("/api/products")
  def apiProducts(request: cask.Request) = {
    currentAccount(request) match {
      case None =>
        jsonResponse(
          """{"error":"Unauthorized","message":"Silakan login terlebih dahulu."}""",
          401
        )
      case Some(_) =>
        val products = Database.getAllProducts()
        val json = products
          .map { p =>
            s"""{"id":${p.id},"name":"${escape(p.name)}","category":"${escape(
                p.category
              )}","unit":"${escape(
                p.unit
              )}","basePrice":${p.basePrice},"stock":${p.stock},"description":"${escape(
                p.description
              )}"}"""
          }
          .mkString("[", ",", "]")
        jsonResponse(json)
    }
  }

  private def escape(s: String): String = {
    if (s == null) ""
    else
      s.replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "")
  }

  println("=" * 70)
  println("Inisialisasi CornPlan Database (SQLite)...")
  Database.init()
  println("Database SQLite siap (cornplan.db)")
  println("Akun bawaan: admin / admin123 (ubah sesuai kebutuhan)")
  println("Memulai Cask Web Server...")
  println("Server CornPlan aktif di http://localhost:8080")
  initialize()
}
