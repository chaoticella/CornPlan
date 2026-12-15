package cornplan.db

import cornplan.model.*
import cornplan.security.PasswordHasher
import java.sql.{Connection, DriverManager, PreparedStatement, ResultSet}
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import scala.util.Using

object Database {

  private val DbUrl = "jdbc:sqlite:cornplan.db"

  Class.forName("org.sqlite.JDBC")

  private def getConnection: Connection = DriverManager.getConnection(DbUrl)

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

      // 4. Tabel Akun Pengguna (Login)
      stmt.execute(
        """
        CREATE TABLE IF NOT EXISTS accounts (
          id INTEGER PRIMARY KEY AUTOINCREMENT,
          username TEXT NOT NULL UNIQUE COLLATE NOCASE,
          password_hash TEXT NOT NULL,
          full_name TEXT NOT NULL,
          role TEXT NOT NULL,
          created_at TEXT NOT NULL
        );
        """
      )

      // 5. Tabel Sesi Login (Token Cookie)
      stmt.execute(
        """
        CREATE TABLE IF NOT EXISTS sessions (
          id INTEGER PRIMARY KEY AUTOINCREMENT,
          account_id INTEGER NOT NULL,
          token_hash TEXT NOT NULL UNIQUE,
          created_at INTEGER NOT NULL,
          expires_at INTEGER NOT NULL,
          FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE
        );
        """
      )

      stmt.close()
    }

    // Seeding data awal jika tabel produk kosong
    seedDefaultData()

    // Akun admin bawaan agar halaman login dapat langsung digunakan
    seedDefaultAccount()
  }

  private def seedDefaultData(): Unit = {
    // Seed Sarana Produksi Pertanian Jagung (Produk yang dapat dibeli)
    val products = getAllProducts()
    if (products.isEmpty) {
      val defaultProducts = List(
        ("Benih Jagung Hibrida BISI 18", "Benih", "Kg", 115000.0, 250.0, ""),
        ("Benih Jagung Pioneer P35", "Benih", "Kg", 125000.0, 180.0, ""),
        ("Benih Jagung NK 212", "Benih", "Kg", 105000.0, 200.0, ""),
        (
          "Pupuk Urea Prill Petrokimia",
          "Pupuk",
          "Zak (50Kg)",
          320000.0,
          120.0,
          ""
        ),
        (
          "Pupuk NPK Phonska Plus 15-15-15",
          "Pupuk",
          "Zak (50Kg)",
          450000.0,
          100.0,
          ""
        ),
        (
          "Pupuk Organik Granul Kompos",
          "Pupuk",
          "Karung (40Kg)",
          45000.0,
          300.0,
          ""
        ),
        ("Herbisida Gramoxone 276 SL", "Pestisida", "Liter", 98000.0, 80.0, ""),
        (
          "Insektisida Prevathon 50 SC",
          "Pestisida",
          "Botol (250ml)",
          145000.0,
          60.0,
          ""
        ),
        (
          "Fungisida Amistartop 325 SC",
          "Pestisida",
          "Botol (250ml)",
          170000.0,
          50.0,
          ""
        ),
        (
          "Upah Olah Tanah & Bajak Traktor",
          "Tenaga Kerja",
          "Ha",
          1200000.0,
          100.0,
          ""
        ),
        (
          "Upah Tanam & Pemupukan Dasar",
          "Tenaga Kerja",
          "HOK",
          90000.0,
          500.0,
          ""
        ),
        (
          "Upah Pemeliharaan & Semprot",
          "Tenaga Kerja",
          "HOK",
          85000.0,
          500.0,
          ""
        ),
        (
          "Upah Panen & Angkut Tongkol",
          "Tenaga Kerja",
          "Ha",
          1500000.0,
          100.0,
          ""
        )
      )
      defaultProducts.foreach { case (name, cat, unit, price, stock, desc) =>
        createProduct(name, cat, unit, price, stock, desc)
      }
    }
  }

  /** CREATE: Tambah Produk Baru ke Database
    */
  def createProduct(
      name: String,
      category: String,
      unit: String,
      basePrice: Double,
      stock: Double,
      description: String
  ): Long = {
    Using.resource(getConnection) { conn =>
      val sql =
        "INSERT INTO products (name, category, unit, base_price, stock, description) VALUES (?, ?, ?, ?, ?, ?)"
      val ps =
        conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)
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

  /** READ: Ambil Semua Produk dari Database
    */
  def getAllProducts(): List[Product] = {
    Using.resource(getConnection) { conn =>
      val stmt = conn.createStatement()
      val rs = stmt.executeQuery(
        "SELECT id, name, category, unit, base_price, stock, description FROM products ORDER BY category ASC, name ASC"
      )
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

  /** READ: Ambil Produk berdasarkan ID
    */
  def getProductById(id: Long): Option[Product] = {
    Using.resource(getConnection) { conn =>
      val ps = conn.prepareStatement(
        "SELECT id, name, category, unit, base_price, stock, description FROM products WHERE id = ?"
      )
      ps.setLong(1, id)
      val rs = ps.executeQuery()
      val result = if (rs.next()) {
        Some(
          Product(
            id = rs.getLong("id"),
            name = rs.getString("name"),
            category = rs.getString("category"),
            unit = rs.getString("unit"),
            basePrice = rs.getDouble("base_price"),
            stock = rs.getDouble("stock"),
            description = rs.getString("description")
          )
        )
      } else None
      rs.close()
      ps.close()
      result
    }
  }

  /** UPDATE: Perbarui Data Produk yang Sudah Ada
    */
  def updateProduct(
      id: Long,
      name: String,
      category: String,
      unit: String,
      basePrice: Double,
      stock: Double,
      description: String
  ): Boolean = {
    Using.resource(getConnection) { conn =>
      val sql =
        "UPDATE products SET name = ?, category = ?, unit = ?, base_price = ?, stock = ?, description = ? WHERE id = ?"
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

  /** DELETE: Hapus Produk dari Database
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

  def savePlan(plan: ProductionPlan): Long = {
    Using.resource(getConnection) { conn =>
      conn.setAutoCommit(false)
      try {
        val planSql = """
          INSERT INTO production_plans (plan_name, land_area_ha, initial_capital, inflation_pct, seed_discount_pct, selling_price_per_kg, created_at)
          VALUES (?, ?, ?, ?, ?, ?, ?)
        """
        val psPlan = conn.prepareStatement(
          planSql,
          java.sql.Statement.RETURN_GENERATED_KEYS
        )
        psPlan.setString(1, plan.planName)
        psPlan.setDouble(2, plan.landAreaHa)
        psPlan.setDouble(3, plan.initialCapital)
        psPlan.setDouble(4, plan.inflationPct)
        psPlan.setDouble(5, plan.seedDiscountPct)
        psPlan.setDouble(6, plan.sellingPricePerKg)
        psPlan.setString(7, plan.createdAt)
        psPlan.executeUpdate()

        val rs = psPlan.getGeneratedKeys
        val planId =
          if (rs.next()) rs.getLong(1)
          else throw new RuntimeException("Gagal memperoleh ID rencana")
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
      val rs = stmt.executeQuery(
        "SELECT id, plan_name, land_area_ha, initial_capital, inflation_pct, seed_discount_pct, selling_price_per_kg, created_at FROM production_plans ORDER BY id DESC"
      )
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
      val ps = conn.prepareStatement(
        "SELECT id, plan_name, land_area_ha, initial_capital, inflation_pct, seed_discount_pct, selling_price_per_kg, created_at FROM production_plans WHERE id = ?"
      )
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
        val psItem = conn.prepareStatement(
          "SELECT product_id, product_name, category, unit, unit_price, quantity, adjusted_price FROM plan_items WHERE plan_id = ? ORDER BY id ASC"
        )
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

        Some(
          ProductionPlan(
            id = planId,
            planName = planName,
            landAreaHa = landAreaHa,
            initialCapital = initialCapital,
            inflationPct = inflationPct,
            seedDiscountPct = seedDiscountPct,
            sellingPricePerKg = sellingPricePerKg,
            createdAt = createdAt,
            items = itemBuffer.toList
          )
        )
      } else {
        rs.close()
        ps.close()
        None
      }
    }
  }

  def deletePlan(id: Long): Boolean = {
    Using.resource(getConnection) { conn =>
      val ps1 =
        conn.prepareStatement("DELETE FROM plan_items WHERE plan_id = ?")
      ps1.setLong(1, id)
      ps1.executeUpdate()
      ps1.close()

      val ps2 =
        conn.prepareStatement("DELETE FROM production_plans WHERE id = ?")
      ps2.setLong(1, id)
      val rows = ps2.executeUpdate()
      ps2.close()
      rows > 0
    }
  }

  private val AccountDateFormat =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

  private def seedDefaultAccount(): Unit = {
    val defaultAccounts = List(
      ("admin", "admin123", "Admin", "Admin"),
      ("keuangan", "keuangan123", "Staff Keuangan", "Staff Keuangan"),
      ("pengelola", "pengelola123", "Pengelola Usaha Pertanian", "Pengelola Usaha Pertanian")
    )

    defaultAccounts.foreach { case (username, password, fullName, role) =>
      if (getAccountByUsername(username).isEmpty) {
        createAccount(
          username = username,
          password = password,
          fullName = fullName,
          role = role
        )
      }
    }
  }

  def countAccounts(): Long = {
    Using.resource(getConnection) { conn =>
      val stmt = conn.createStatement()
      val rs = stmt.executeQuery("SELECT COUNT(*) FROM accounts")
      val count = if (rs.next()) rs.getLong(1) else 0L
      rs.close()
      stmt.close()
      count
    }
  }

  /** CREATE: Mendaftarkan akun baru dengan password yang langsung di-hash.
    */
  def createAccount(
      username: String,
      password: String,
      fullName: String,
      role: String = "Petani"
  ): Long = {
    val passwordHash = PasswordHasher.hashPassword(password)
    val createdAt = LocalDateTime.now().format(AccountDateFormat)

    Using.resource(getConnection) { conn =>
      val sql = """
        INSERT INTO accounts (username, password_hash, full_name, role, created_at)
        VALUES (?, ?, ?, ?, ?)
      """
      val ps =
        conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)
      ps.setString(1, username.trim)
      ps.setString(2, passwordHash)
      ps.setString(3, fullName.trim)
      ps.setString(4, role.trim)
      ps.setString(5, createdAt)
      ps.executeUpdate()
      val rs = ps.getGeneratedKeys
      val id = if (rs.next()) rs.getLong(1) else -1L
      rs.close()
      ps.close()
      id
    }
  }

  /** READ: Mencari akun berdasarkan username (case-insensitive).
    */
  def getAccountByUsername(username: String): Option[Account] = {
    findAccountWithHash(username).map(_._1)
  }

  /** Memvalidasi kredensial login. Mengembalikan akun jika password cocok.
    */
  def authenticate(username: String, password: String): Option[Account] = {
    if (
      username == null || username.trim.isEmpty || password == null || password.isEmpty
    ) None
    else {
      findAccountWithHash(username.trim)
        .filter { case (_, storedHash) =>
          PasswordHasher.verifyPassword(password, storedHash)
        }
        .map(_._1)
    }
  }

  private def findAccountWithHash(
      username: String
  ): Option[(Account, String)] = {
    Using.resource(getConnection) { conn =>
      val sql = """
        SELECT id, username, password_hash, full_name, role, created_at
        FROM accounts
        WHERE username = ? COLLATE NOCASE
      """
      val ps = conn.prepareStatement(sql)
      ps.setString(1, username.trim)
      val rs = ps.executeQuery()
      val result = if (rs.next()) {
        Some(
          (
            Account(
              id = rs.getLong("id"),
              username = rs.getString("username"),
              fullName = rs.getString("full_name"),
              role = rs.getString("role"),
              createdAt = rs.getString("created_at")
            ),
            rs.getString("password_hash")
          )
        )
      } else None
      rs.close()
      ps.close()
      result
    }
  }

  /** Menyimpan sesi login baru. Token yang masuk ke method ini sudah berupa
    * hash.
    */
  def createSession(
      accountId: Long,
      tokenHash: String,
      ttlMillis: Long
  ): Unit = {
    val now = System.currentTimeMillis()
    val expiresAt = now + ttlMillis

    Using.resource(getConnection) { conn =>
      // Bersihkan sesi kedaluwarsa agar tabel tidak membengkak
      val cleanup =
        conn.prepareStatement("DELETE FROM sessions WHERE expires_at <= ?")
      cleanup.setLong(1, now)
      cleanup.executeUpdate()
      cleanup.close()

      val sql =
        "INSERT INTO sessions (account_id, token_hash, created_at, expires_at) VALUES (?, ?, ?, ?)"
      val ps = conn.prepareStatement(sql)
      ps.setLong(1, accountId)
      ps.setString(2, tokenHash)
      ps.setLong(3, now)
      ps.setLong(4, expiresAt)
      ps.executeUpdate()
      ps.close()
    }
  }

  /** Mengambil akun pemilik sesi yang masih berlaku berdasarkan hash token
    * cookie.
    */
  def getAccountBySessionToken(tokenHash: String): Option[Account] = {
    if (tokenHash == null || tokenHash.isEmpty) None
    else {
      Using.resource(getConnection) { conn =>
        val sql = """
          SELECT a.id, a.username, a.full_name, a.role, a.created_at
          FROM sessions s
          JOIN accounts a ON a.id = s.account_id
          WHERE s.token_hash = ? AND s.expires_at > ?
        """
        val ps = conn.prepareStatement(sql)
        ps.setString(1, tokenHash)
        ps.setLong(2, System.currentTimeMillis())
        val rs = ps.executeQuery()
        val result = if (rs.next()) {
          Some(
            Account(
              id = rs.getLong("id"),
              username = rs.getString("username"),
              fullName = rs.getString("full_name"),
              role = rs.getString("role"),
              createdAt = rs.getString("created_at")
            )
          )
        } else None
        rs.close()
        ps.close()
        result
      }
    }
  }

  /** Menghapus sesi (logout) berdasarkan hash token cookie.
    */
  def deleteSession(tokenHash: String): Unit = {
    Using.resource(getConnection) { conn =>
      val ps =
        conn.prepareStatement("DELETE FROM sessions WHERE token_hash = ?")
      ps.setString(1, tokenHash)
      ps.executeUpdate()
      ps.close()
    }
  }
}
