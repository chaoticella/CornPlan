package cornplan.db

import cornplan.model.*
import java.sql.{Connection, DriverManager, PreparedStatement, ResultSet}
import scala.util.Using

/**
 * ============================================================================
 * MODUL DATABASE PERSISTENCE (SQLite via JDBC)
 * 
 * Memenuhi Syarat:
 * 1. "Sambungkan ke database, sehingga penyimpanannya adalah menggunakan database,
 *    bukan penyimpanan/memori lokal."
 * 2. Operasi CRUD untuk sarana produksi / produk pertanian yang dapat dibeli.
 * 3. Penyimpanan data akun immutable (Account) dan rencana produksi (ProductionPlan).
 * ============================================================================
 */
object Database {

  private val DbUrl = "jdbc:sqlite:cornplan.db"

  // Pastikan driver SQLite terdaftar
  Class.forName("org.sqlite.JDBC")

  private def getConnection: Connection = DriverManager.getConnection(DbUrl)

  /**
   * Inisialisasi struktur tabel database dan data awal (seeding)
   */
  def init(): Unit = {
    Using.resource(getConnection) { conn =>
      val stmt = conn.createStatement()

      // 1. Tabel Produk / Sarana Produksi Pertanian Jagung (CRUD)
      stmt.execute(
        """
        CREATE TABLE IF NOT EXISTS products (
          id INTEGER PRIMARY KEY AUTOINCREMENT,
          name TEXT NOT NULL,
          category TEXT NOT NULL,
          unit TEXT NOT NULL,
          base_price REAL NOT NULL,
          stock REAL NOT NULL,
          description TEXT
        );
        """
      )

      // 2. Tabel Rencana Produksi & Simulasi Anggaran Lahan
      stmt.execute(
        """
        CREATE TABLE IF NOT EXISTS production_plans (
          id INTEGER PRIMARY KEY AUTOINCREMENT,
          plan_name TEXT NOT NULL,
          land_area_ha REAL NOT NULL,
          initial_capital REAL NOT NULL,
          inflation_pct REAL NOT NULL,
          seed_discount_pct REAL NOT NULL,
          selling_price_per_kg REAL NOT NULL,
          created_at TEXT NOT NULL
        );
        """
      )

      // 3. Tabel Rincian Alokasi Produk per Rencana
      stmt.execute(
        """
        CREATE TABLE IF NOT EXISTS plan_items (
          id INTEGER PRIMARY KEY AUTOINCREMENT,
          plan_id INTEGER NOT NULL,
          product_id INTEGER NOT NULL,
          product_name TEXT NOT NULL,
          category TEXT NOT NULL,
          unit TEXT NOT NULL,
          unit_price REAL NOT NULL,
          quantity REAL NOT NULL,
          adjusted_price REAL NOT NULL,
          FOREIGN KEY (plan_id) REFERENCES production_plans(id) ON DELETE CASCADE
        );
        """
      )

      stmt.close()
    }

    // Seeding data awal jika tabel produk kosong
    seedDefaultData()
  }

  private def seedDefaultData(): Unit = {
    // Seed Sarana Produksi Pertanian Jagung (Produk yang dapat dibeli)
    val products = getAllProducts()
    if (products.isEmpty) {
      val defaultProducts = List(
        ("Benih Jagung Hibrida BISI 18", "Benih", "Kg", 115000.0, 250.0, "Benih unggul tongkol ganda, potensi hasil 12-13 ton/Ha, tahan karat daun."),
        ("Benih Jagung Pioneer P35", "Benih", "Kg", 125000.0, 180.0, "Benih tahan kekeringan, rendemen tinggi, cocok untuk tanah tadah hujan."),
        ("Benih Jagung NK 212", "Benih", "Kg", 105000.0, 200.0, "Tahan penyakit bulai, batang kokoh dan berbobot berat saat dipipil."),
        ("Pupuk Urea Prill Petrokimia", "Pupuk", "Zak (50Kg)", 320000.0, 120.0, "Pupuk nitrogen murni untuk memacu pertumbuhan vegetatif awal jagung."),
        ("Pupuk NPK Phonska Plus 15-15-15", "Pupuk", "Zak (50Kg)", 450000.0, 100.0, "Pupuk majemuk untuk pembentukan tongkol jagung padat dan berbobot."),
        ("Pupuk Organik Granul Kompos", "Pupuk", "Karung (40Kg)", 45000.0, 300.0, "Meningkatkan kegemburan tanah dan kapasitas serap air lahan jagung."),
        ("Herbisida Gramoxone 276 SL", "Pestisida", "Liter", 98000.0, 80.0, "Pengendalian gulma berdaun lebar dan rumput liar saat olah tanah pra-tanam."),
        ("Insektisida Prevathon 50 SC", "Pestisida", "Botol (250ml)", 145000.0, 60.0, "Efektif membasmi ulat grayak jagung (Spodoptera frugiperda / FAW)."),
        ("Fungisida Amistartop 325 SC", "Pestisida", "Botol (250ml)", 170000.0, 50.0, "Mencegah penyakit hawar daun dan busuk pelepah pada jagung."),
        ("Upah Olah Tanah & Bajak Traktor", "Tenaga Kerja", "Ha", 1200000.0, 100.0, "Sewa traktor dan operator untuk membajak dan membuat bedengan."),
        ("Upah Tanam & Pemupukan Dasar", "Tenaga Kerja", "HOK", 90000.0, 500.0, "Hari Orang Kerja penugalan benih dan pemupukan awal secara presisi."),
        ("Upah Pemeliharaan & Semprot", "Tenaga Kerja", "HOK", 85000.0, 500.0, "Hari Orang Kerja penyiangan gulma dan pemeliharaan rutin."),
        ("Upah Panen & Angkut Tongkol", "Tenaga Kerja", "Ha", 1500000.0, 100.0, "Pemetikan jagung dari ladang dan pengangkutan ke tempat penjemuran.")
      )
      defaultProducts.foreach { case (name, cat, unit, price, stock, desc) =>
        createProduct(name, cat, unit, price, stock, desc)
      }
    }
  }

  // ==========================================================================
  // OPERASI CRUD PRODUK / SARANA PRODUKSI PERTANIAN JAGUNG
  // ==========================================================================

  /**
   * CREATE: Tambah Produk Baru ke Database
   */
  def createProduct(name: String, category: String, unit: String, basePrice: Double, stock: Double, description: String): Long = {
    Using.resource(getConnection) { conn =>
      val sql = "INSERT INTO products (name, category, unit, base_price, stock, description) VALUES (?, ?, ?, ?, ?, ?)"
      val ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)
      ps.setString(1, name.trim)
      ps.setString(2, category.trim)
      ps.setString(3, unit.trim)
      ps.setDouble(4, basePrice)
      ps.setDouble(5, stock)
      ps.setString(6, description.trim)
      ps.executeUpdate()
      val rs = ps.getGeneratedKeys
      val id = if (rs.next()) rs.getLong(1) else -1L
      rs.close()
      ps.close()
      id
    }
  }

  /**
   * READ: Ambil Semua Produk dari Database
   */
  def getAllProducts(): List[Product] = {
    Using.resource(getConnection) { conn =>
      val stmt = conn.createStatement()
      val rs = stmt.executeQuery("SELECT id, name, category, unit, base_price, stock, description FROM products ORDER BY category ASC, name ASC")
      val buffer = collection.mutable.ListBuffer[Product]()
      while (rs.next()) {
        buffer += Product(
          id = rs.getLong("id"),
          name = rs.getString("name"),
          category = rs.getString("category"),
          unit = rs.getString("unit"),
          basePrice = rs.getDouble("base_price"),
          stock = rs.getDouble("stock"),
          description = rs.getString("description")
        )
      }
      rs.close()
      stmt.close()
      buffer.toList
    }
  }

  /**
   * READ: Ambil Produk berdasarkan ID
   */
  def getProductById(id: Long): Option[Product] = {
    Using.resource(getConnection) { conn =>
      val ps = conn.prepareStatement("SELECT id, name, category, unit, base_price, stock, description FROM products WHERE id = ?")
      ps.setLong(1, id)
      val rs = ps.executeQuery()
      val result = if (rs.next()) {
        Some(Product(
          id = rs.getLong("id"),
          name = rs.getString("name"),
          category = rs.getString("category"),
          unit = rs.getString("unit"),
          basePrice = rs.getDouble("base_price"),
          stock = rs.getDouble("stock"),
          description = rs.getString("description")
        ))
      } else None
      rs.close()
      ps.close()
      result
    }
  }

  /**
   * UPDATE: Perbarui Data Produk yang Sudah Ada
   */
  def updateProduct(id: Long, name: String, category: String, unit: String, basePrice: Double, stock: Double, description: String): Boolean = {
    Using.resource(getConnection) { conn =>
      val sql = "UPDATE products SET name = ?, category = ?, unit = ?, base_price = ?, stock = ?, description = ? WHERE id = ?"
      val ps = conn.prepareStatement(sql)
      ps.setString(1, name.trim)
      ps.setString(2, category.trim)
      ps.setString(3, unit.trim)
      ps.setDouble(4, basePrice)
      ps.setDouble(5, stock)
      ps.setString(6, description.trim)
      ps.setLong(7, id)
      val rows = ps.executeUpdate()
      ps.close()
      rows > 0
    }
  }

  /**
   * DELETE: Hapus Produk dari Database
   */
  def deleteProduct(id: Long): Boolean = {
    Using.resource(getConnection) { conn =>
      val ps = conn.prepareStatement("DELETE FROM products WHERE id = ?")
      ps.setLong(1, id)
      val rows = ps.executeUpdate()
      ps.close()
      rows > 0
    }
  }

  // ==========================================================================
  // OPERASI RENCANA PRODUKSI (PRODUCTION PLANS)
  // ==========================================================================

  def savePlan(plan: ProductionPlan): Long = {
    Using.resource(getConnection) { conn =>
      conn.setAutoCommit(false)
      try {
        val planSql = """
          INSERT INTO production_plans (plan_name, land_area_ha, initial_capital, inflation_pct, seed_discount_pct, selling_price_per_kg, created_at)
          VALUES (?, ?, ?, ?, ?, ?, ?)
        """
        val psPlan = conn.prepareStatement(planSql, java.sql.Statement.RETURN_GENERATED_KEYS)
        psPlan.setString(1, plan.planName)
        psPlan.setDouble(2, plan.landAreaHa)
        psPlan.setDouble(3, plan.initialCapital)
        psPlan.setDouble(4, plan.inflationPct)
        psPlan.setDouble(5, plan.seedDiscountPct)
        psPlan.setDouble(6, plan.sellingPricePerKg)
        psPlan.setString(7, plan.createdAt)
        psPlan.executeUpdate()

        val rs = psPlan.getGeneratedKeys
        val planId = if (rs.next()) rs.getLong(1) else throw new RuntimeException("Gagal memperoleh ID rencana")
        rs.close()
        psPlan.close()

        val itemSql = """
          INSERT INTO plan_items (plan_id, product_id, product_name, category, unit, unit_price, quantity, adjusted_price)
          VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """
        val psItem = conn.prepareStatement(itemSql)
        for (item <- plan.items) {
          psItem.setLong(1, planId)
          psItem.setLong(2, item.productId)
          psItem.setString(3, item.productName)
          psItem.setString(4, item.category)
          psItem.setString(5, item.unit)
          psItem.setDouble(6, item.unitPrice)
          psItem.setDouble(7, item.quantity)
          psItem.setDouble(8, item.adjustedPrice)
          psItem.addBatch()
        }
        psItem.executeBatch()
        psItem.close()

        conn.commit()
        planId
      } catch {
        case ex: Throwable =>
          conn.rollback()
          throw ex
      }
    }
  }

  def getAllPlans(): List[ProductionPlan] = {
    Using.resource(getConnection) { conn =>
      val stmt = conn.createStatement()
      val rs = stmt.executeQuery("SELECT id, plan_name, land_area_ha, initial_capital, inflation_pct, seed_discount_pct, selling_price_per_kg, created_at FROM production_plans ORDER BY id DESC")
      val buffer = collection.mutable.ListBuffer[ProductionPlan]()
      while (rs.next()) {
        val planId = rs.getLong("id")
        buffer += ProductionPlan(
          id = planId,
          planName = rs.getString("plan_name"),
          landAreaHa = rs.getDouble("land_area_ha"),
          initialCapital = rs.getDouble("initial_capital"),
          inflationPct = rs.getDouble("inflation_pct"),
          seedDiscountPct = rs.getDouble("seed_discount_pct"),
          sellingPricePerKg = rs.getDouble("selling_price_per_kg"),
          createdAt = rs.getString("created_at"),
          items = Nil // Lazy atau dimuat saat detail dibuka
        )
      }
      rs.close()
      stmt.close()
      buffer.toList
    }
  }

  def getPlanById(id: Long): Option[ProductionPlan] = {
    Using.resource(getConnection) { conn =>
      val ps = conn.prepareStatement("SELECT id, plan_name, land_area_ha, initial_capital, inflation_pct, seed_discount_pct, selling_price_per_kg, created_at FROM production_plans WHERE id = ?")
      ps.setLong(1, id)
      val rs = ps.executeQuery()
      if (rs.next()) {
        val planId = rs.getLong("id")
        val planName = rs.getString("plan_name")
        val landAreaHa = rs.getDouble("land_area_ha")
        val initialCapital = rs.getDouble("initial_capital")
        val inflationPct = rs.getDouble("inflation_pct")
        val seedDiscountPct = rs.getDouble("seed_discount_pct")
        val sellingPricePerKg = rs.getDouble("selling_price_per_kg")
        val createdAt = rs.getString("created_at")
        rs.close()
        ps.close()

        // Ambil item
        val psItem = conn.prepareStatement("SELECT product_id, product_name, category, unit, unit_price, quantity, adjusted_price FROM plan_items WHERE plan_id = ? ORDER BY id ASC")
        psItem.setLong(1, planId)
        val rsItem = psItem.executeQuery()
        val itemBuffer = collection.mutable.ListBuffer[BudgetItem]()
        while (rsItem.next()) {
          itemBuffer += BudgetItem(
            productId = rsItem.getLong("product_id"),
            productName = rsItem.getString("product_name"),
            category = rsItem.getString("category"),
            unit = rsItem.getString("unit"),
            unitPrice = rsItem.getDouble("unit_price"),
            quantity = rsItem.getDouble("quantity"),
            adjustedPrice = rsItem.getDouble("adjusted_price")
          )
        }
        rsItem.close()
        psItem.close()

        Some(ProductionPlan(
          id = planId,
          planName = planName,
          landAreaHa = landAreaHa,
          initialCapital = initialCapital,
          inflationPct = inflationPct,
          seedDiscountPct = seedDiscountPct,
          sellingPricePerKg = sellingPricePerKg,
          createdAt = createdAt,
          items = itemBuffer.toList
        ))
      } else {
        rs.close()
        ps.close()
        None
      }
    }
  }

  def deletePlan(id: Long): Boolean = {
    Using.resource(getConnection) { conn =>
      val ps1 = conn.prepareStatement("DELETE FROM plan_items WHERE plan_id = ?")
      ps1.setLong(1, id)
      ps1.executeUpdate()
      ps1.close()

      val ps2 = conn.prepareStatement("DELETE FROM production_plans WHERE id = ?")
      ps2.setLong(1, id)
      val rows = ps2.executeUpdate()
      ps2.close()
      rows > 0
    }
  }
}
