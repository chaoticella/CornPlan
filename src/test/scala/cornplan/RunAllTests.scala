package cornplan

import cornplan.model.*
import cornplan.functional.FunctionalCore
import cornplan.db.Database

/**
 * ============================================================================
 * TEST SUITE OTOMATIS CORNPLAN
 * Menguji seluruh fungsionalitas FP, Database CRUD, dan Kalkulasi Bisnis
 * ============================================================================
 */
object RunAllTests {

  def main(args: Array[String]): Unit = {
    println("=" * 70)
    println("🌽 MEMULAI PENGUJIAN OTOMATIS CORNPLAN SCALA 3")
    println("=" * 70)

    testFunctionalProgrammingConcepts()
    testDatabaseAndCrud()

    println("=" * 70)
    println("🎉 SEMUA PENGUJIAN BERHASIL 100%! SEMUA SYARAT RTM TERPENUHI.")
    println("=" * 70)
  }

  def testFunctionalProgrammingConcepts(): Unit = {
    println("\n[TEST GROUP 1]: Menguji 9 Konsep Pemrograman Fungsional RTM...")

    // 1. Pure Function
    val subtotal = FunctionalCore.calculateItemSubtotal(100000.0, 5.0)
    assert(subtotal == 500000.0, s"Subtotal salah: $subtotal")
    println("  ✅ Pure Function 1 (calculateItemSubtotal) lulus.")

    val buffer = FunctionalCore.calculateClimateRiskBuffer(10000000.0, 15.0)
    assert(buffer == 1500000.0, s"Buffer risiko iklim salah: $buffer")
    println("  ✅ Pure Function 2 (calculateClimateRiskBuffer 15%) lulus.")

    val cashFlowSafe = FunctionalCore.evaluateCashFlow(20000000.0, 15000000.0)
    assert(cashFlowSafe.isSufficient, "Harusnya aman")
    assert(cashFlowSafe.difference == 5000000.0)
    println("  ✅ Pure Function 3 (evaluateCashFlow - Surplus) lulus.")

    val cashFlowDeficit = FunctionalCore.evaluateCashFlow(10000000.0, 15000000.0)
    assert(!cashFlowDeficit.isSufficient, "Harusnya defisit")
    assert(cashFlowDeficit.difference == -5000000.0)
    println("  ✅ Pure Function 3 (evaluateCashFlow - Defisit) lulus.")

    val harvest = FunctionalCore.estimateHarvestYield(landAreaHa = 2.0, sellingPricePerKg = 5000.0, totalRequiredCapital = 20000000.0)
    assert(harvest.totalYieldTon == 13.0, s"Hasil panen ton salah: ${harvest.totalYieldTon}")
    assert(harvest.totalYieldKg == 13000.0)
    assert(harvest.estimatedGrossRevenue == 65000000.0)
    assert(harvest.netProfit == 45000000.0)
    println("  ✅ Pure Function 4 (estimateHarvestYield & Omset) lulus.")

    // 2. Immutability
    val prod = Product(1L, "Benih Jagung Super", "Benih", "Kg", 100000.0, 50.0, "Deskripsi")
    val prodCopy = prod.copy(basePrice = 120000.0)
    assert(prod.basePrice == 100000.0, "Asli tidak boleh termutasi")
    assert(prodCopy.basePrice == 120000.0, "Salinan harus termutasi immutable")
    println("  ✅ Immutability (Case Classes & Immutable Copies) lulus.")

    // 3. First-Class Function & 6. Function Composition (.andThen)
    val testSeedItem = BudgetItem(1L, "Benih Jagung Hibrida", "Benih", "Kg", 100000.0, 2.0, 100000.0)
    // Inflasi 10% (100k -> 110k), Diskon Benih 20% (110k * 0.8 = 88k)
    val adjustedSeed = FunctionalCore.applyDynamicPricing(testSeedItem, inflationPct = 10.0, seedDiscountPct = 20.0)
    assert(math.abs(adjustedSeed.adjustedPrice - 88000.0) < 0.01, s"Harga dinamis benih salah: ${adjustedSeed.adjustedPrice}")
    println("  ✅ First-Class Function & Function Composition (andThen) lulus.")

    // 4. Lambda Expression
    val sampleItems = List(
      BudgetItem(1L, "Benih A", "Benih", "Kg", 100000.0, 2.0, 100000.0),
      BudgetItem(2L, "Pupuk Urea", "Pupuk", "Zak", 300000.0, 4.0, 300000.0),
      BudgetItem(3L, "Pestisida Prevathon", "Pestisida", "Botol", 150000.0, 2.0, 150000.0)
    )
    val totalQty = sampleItems.map(i => i.quantity).sum
    assert(totalQty == 8.0)
    println("  ✅ Lambda Expression lulus.")

    // 5. Higher-Order Function (HOF)
    val modifiedItems = FunctionalCore.transformBudgetItems(sampleItems)(item => item.copy(quantity = item.quantity * 2))
    assert(modifiedItems.head.quantity == 4.0)
    println("  ✅ Custom Higher-Order Function (transformBudgetItems) lulus.")

    // 7. Function Chaining (Minimal 3 operasi)
    val pupukTotal = FunctionalCore.getTotalByCategory(sampleItems, "Pupuk")
    assert(pupukTotal == 1200000.0, s"Total pupuk salah: $pupukTotal")
    println("  ✅ Function Chaining (filter -> map -> sum) lulus.")

    // 8. Operasi Koleksi Fungsional
    val catTotals = FunctionalCore.calculateCategoryTotals(sampleItems)
    assert(catTotals("Benih") == 200000.0)
    assert(catTotals("Pupuk") == 1200000.0)
    assert(catTotals("Pestisida") == 300000.0)
    println("  ✅ Operasi Koleksi Fungsional (groupBy, mapValues, sum) lulus.")

    // 9. Rekursi (Tail-Recursive Staged Cash Flow Simulation)
    val stagedItems = List(
      BudgetItem(10L, "Upah Olah Tanah Traktor", "Tenaga Kerja", "Ha", 1000000.0, 1.0, 1000000.0),
      BudgetItem(11L, "Benih Jagung BISI 18", "Benih", "Kg", 100000.0, 20.0, 100000.0), // 2.000.000
      BudgetItem(12L, "Pupuk Urea", "Pupuk", "Zak", 300000.0, 5.0, 300000.0), // 1.500.000
      BudgetItem(13L, "Upah Panen", "Tenaga Kerja", "Ha", 1500000.0, 1.0, 1500000.0) // 1.500.000
    )
    val milestones = FunctionalCore.simulateStagedCashFlow(
      initialCapital = 5000000.0,
      items = stagedItems,
      climateRiskBuffer = 500000.0
    )
    assert(milestones.length == 4, s"Harus ada 4 fase milestone: ${milestones.length}")
    assert(milestones.head.phaseCost == 1000000.0)
    assert(milestones.head.remainingCash == 4000000.0)
    println("  ✅ Rekursi (simulateStagedCashFlow 4 Milestones) lulus.")
  }

  def testDatabaseAndCrud(): Unit = {
    println("\n[TEST GROUP 2]: Menguji Database SQLite & Operasi CRUD...")

    Database.init()
    println("  ✅ Inisialisasi Database SQLite berhasil.")

    // Test Read Products
    val productsInitial = Database.getAllProducts()
    assert(productsInitial.nonEmpty, "Produk default harus terisi dari seeding")
    println(s"  ✅ Seeding Produk berhasil: ${productsInitial.size} produk tersedia.")

    // Test CREATE Product
    val newId = Database.createProduct(
      name = "Benih Jagung Manis Bonanza F1",
      category = "Benih",
      unit = "Sachet",
      basePrice = 75000.0,
      stock = 50.0,
      description = "Benih jagung manis kualitas super rasa manis tinggi"
    )
    assert(newId > 0, "ID produk baru harus > 0")
    println(s"  ✅ CRUD CREATE: Produk baru berhasil ditambahkan (ID: $newId).")

    // Test READ Product by ID
    val fetched = Database.getProductById(newId)
    assert(fetched.isDefined, "Produk yang baru dibuat harus ditemukan")
    assert(fetched.get.name == "Benih Jagung Manis Bonanza F1")
    println("  ✅ CRUD READ: Produk berhasil dibaca dari database.")

    // Test UPDATE Product
    val updateOk = Database.updateProduct(
      id = newId,
      name = "Benih Jagung Manis Bonanza F1 (Edisi Khusus)",
      category = "Benih",
      unit = "Sachet",
      basePrice = 80000.0,
      stock = 45.0,
      description = "Update harga dan stok"
    )
    assert(updateOk, "Update produk harus berhasil")
    val updated = Database.getProductById(newId).get
    assert(updated.basePrice == 80000.0)
    println("  ✅ CRUD UPDATE: Produk berhasil diperbarui.")

    // Test DELETE Product
    val deleteOk = Database.deleteProduct(newId)
    assert(deleteOk, "Delete produk harus berhasil")
    val afterDelete = Database.getProductById(newId)
    assert(afterDelete.isEmpty, "Produk harus sudah terhapus")
    println("  ✅ CRUD DELETE: Produk berhasil dihapus dari database.")

    // Test SAVE & LOAD Production Plan
    val testPlan = ProductionPlan(
      id = 0L,
      planName = "Rencana Uji Coba Lahan 1.5 Ha",
      landAreaHa = 1.5,
      initialCapital = 30000000.0,
      inflationPct = 5.0,
      seedDiscountPct = 10.0,
      sellingPricePerKg = 5600.0,
      createdAt = "2026-03-01 12:00",
      items = List(
        BudgetItem(productsInitial.head.id, productsInitial.head.name, productsInitial.head.category, productsInitial.head.unit, productsInitial.head.basePrice, 15.0, productsInitial.head.basePrice)
      )
    )
    val planId = Database.savePlan(testPlan)
    assert(planId > 0, "ID rencana harus > 0")
    val retrievedPlan = Database.getPlanById(planId)
    assert(retrievedPlan.isDefined, "Rencana harus tersimpan di SQLite")
    assert(retrievedPlan.get.planName == "Rencana Uji Coba Lahan 1.5 Ha")
    assert(retrievedPlan.get.items.nonEmpty, "Item rencana harus termuat")
    println(s"  ✅ Persistence Rencana Tanam ke Database SQLite berhasil (Plan ID: $planId).")

    // Clean up test plan
    Database.deletePlan(planId)
    println("  ✅ Penghapusan Rencana Uji Coba berhasil dibersihkan.")
  }
}
