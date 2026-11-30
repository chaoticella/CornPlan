package cornplan.functional

import cornplan.model.*
import scala.annotation.tailrec

/**
 * ============================================================================
 * MODUL LOGIKA BISNIS FUNGSIONAL MURNI (PURE FUNCTIONAL CORE)
 * 
 * Modul ini secara ketat memisahkan logika matematika dan bisnis pertanian dari
 * antarmuka (web) serta operasi I/O (database/HTTP), sesuai prinsip RTM:
 * "Struktur program harus dirancang dengan memisahkan logika fungsional
 * dari antarmuka dan operasi input/output."
 * 
 * PEMENUHAN SYARAT RTM PEMROGRAMAN FUNGSIONAL:
 * 1. Pure Function: >= 6 fungsi murni tanpa side effect.
 * 2. Immutability: Menggunakan case class immutable dan immutable List/Map.
 * 3. First-Class Function: Fungsi sebagai nilai yang disimpan dalam val.
 * 4. Lambda Expression: Penerapan ekspresi lambda pada transformasi koleksi.
 * 5. Higher-Order Function: HOF rancangan sendiri yang menerima fungsi sebagai parameter.
 * 6. Function Composition: Menggunakan .andThen untuk menggabungkan aturan inflasi & diskon.
 * 7. Function Chaining: Rangkaian >= 3 operasi fungsional berurutan.
 * 8. Operasi Koleksi Fungsional: map, filter, groupBy, foldLeft, sortBy, sum.
 * 9. Rekursi: Fungsi rekursif (tail-recursive) simulasi penyerapan modal multi-tahap.
 * ============================================================================
 */
object FunctionalCore {

  // ==========================================================================
  // [KONSEP FP 1]: PURE FUNCTIONS (FUNGSI MURNI TANPA EFEK SAMPING)
  // ==========================================================================

  /**
   * Pure Function 1: Menghitung subtotal dasar dari harga satuan dan kuantitas.
   * Input: Double, Double -> Output: Double
   */
  def calculateItemSubtotal(unitPrice: Double, quantity: Double): Double = {
    unitPrice * quantity
  }

  /**
   * Pure Function 2: Menghitung dana cadangan risiko iklim (default 15% sesuai proposal Bab 2.3 & 3.1.3).
   * Input: Double, Double -> Output: Double
   */
  def calculateClimateRiskBuffer(adjustedProductionCost: Double, bufferPct: Double = 15.0): Double = {
    adjustedProductionCost * (bufferPct / 100.0)
  }

  /**
   * Pure Function 3: Validasi kecukupan modal awal dan analisis arus kas (Cash Flow).
   * Menghasilkan status kelayakan modal secara komprehensif.
   * Input: Double, Double -> Output: CashFlowStatus (Immutable)
   */
  def evaluateCashFlow(initialCapital: Double, totalRequiredCapital: Double): CashFlowStatus = {
    val diff = initialCapital - totalRequiredCapital
    val isSufficient = diff >= 0.0

    val (statusLabel, advice) = if (isSufficient) {
      ("AMAN & MENCUKUPI", s"Modal awal Anda sangat mencukupi seluruh biaya produksi dan dana cadangan risiko iklim 15%. Surplus dana tersisa sebesar Rp ${formatCurrency(diff)}.")
    } else {
      ("DEFISIT (PERINGATAN DINI)", s"PERHATIAN: Modal awal Anda TIDAK CUKUP! Anda kekurangan modal sebesar Rp ${formatCurrency(math.abs(diff))}. Disarankan menambah modal awal atau mengurangi luas lahan tanam.")
    }

    CashFlowStatus(
      initialCapital = initialCapital,
      totalRequiredCapital = totalRequiredCapital,
      difference = diff,
      isSufficient = isSufficient,
      statusLabel = statusLabel,
      adviceMessage = advice
    )
  }

  /**
   * Pure Function 4: Estimasi hasil panen (Yield Estimation) dan proyeksi omset penjualan jagung.
   * Produktivitas standar jagung hibrida: ~6.5 Ton / Hektar (6.500 Kg / Ha).
   * Input: Double, Double, Double -> Output: HarvestEstimate (Immutable)
   */
  def estimateHarvestYield(
      landAreaHa: Double,
      sellingPricePerKg: Double,
      totalRequiredCapital: Double,
      avgYieldPerHaTon: Double = 6.5
  ): HarvestEstimate = {
    val totalYieldTon = landAreaHa * avgYieldPerHaTon
    val totalYieldKg = totalYieldTon * 1000.0
    val grossRevenue = totalYieldKg * sellingPricePerKg
    val netProfit = grossRevenue - totalRequiredCapital
    val roi = if (totalRequiredCapital > 0.0) (netProfit / totalRequiredCapital) * 100.0 else 0.0

    HarvestEstimate(
      landAreaHa = landAreaHa,
      yieldPerHaTon = avgYieldPerHaTon,
      totalYieldKg = totalYieldKg,
      totalYieldTon = totalYieldTon,
      sellingPricePerKg = sellingPricePerKg,
      estimatedGrossRevenue = grossRevenue,
      netProfit = netProfit,
      roiPercentage = roi
    )
  }

  /**
   * Pure Function 5: Rekapitulasi subtotal pengeluaran per kategori secara fungsional.
   * Mengelompokkan item berdasarkan kategori (Benih, Pupuk, Pestisida, Tenaga Kerja)
   * Input: List[BudgetItem] -> Output: Map[String, Double]
   */
  def calculateCategoryTotals(items: List[BudgetItem]): Map[String, Double] = {
    items
      .groupBy(_.category)
      .view
      .mapValues(group => group.map(_.adjustedSubtotal).sum)
      .toMap
  }

  /**
   * Pure Function 6: Rekapitulasi total seluruh biaya produksi dan buffer risiko.
   * Menggabungkan total biaya dasar, biaya penyesuaian pasar, dan cadangan risiko iklim 15%.
   * Input: List[BudgetItem], Double -> Output: CostBreakdown (Immutable)
   */
  def calculateCostBreakdown(items: List[BudgetItem], climateBufferPct: Double = 15.0): CostBreakdown = {
    val totalBase = items.map(_.baseSubtotal).sum
    val totalAdjusted = items.map(_.adjustedSubtotal).sum
    val categoryMap = calculateCategoryTotals(items)
    val climateBuffer = calculateClimateRiskBuffer(totalAdjusted, climateBufferPct)
    val totalRequired = totalAdjusted + climateBuffer

    CostBreakdown(
      totalBaseCost = totalBase,
      totalAdjustedCost = totalAdjusted,
      categoryTotals = categoryMap,
      climateRiskBuffer = climateBuffer,
      totalRequiredCapital = totalRequired
    )
  }

  // ==========================================================================
  // [KONSEP FP 3, 5, 6]: FIRST-CLASS FUNCTION, HOF, & FUNCTION COMPOSITION
  // ==========================================================================

  /**
   * [KONSEP FP 5]: HIGHER-ORDER FUNCTION (HOF RANCANGAN SENDIRI)
   * Fungsi tingkat tinggi yang menerima fungsi transformasi `modifier: BudgetItem => BudgetItem`
   * sebagai argumen dan menerapkannya pada seluruh item anggaran.
   */
  def transformBudgetItems(items: List[BudgetItem])(modifier: BudgetItem => BudgetItem): List[BudgetItem] = {
    items.map(modifier)
  }

  /**
   * [KONSEP FP 5 (Tambahan)]: HOF untuk memfilter item berdasarkan kriteria predikat
   * dan menghitung total akumulasi nilai numeriknya.
   */
  def aggregateByPredicate(items: List[BudgetItem])(predicate: BudgetItem => Boolean)(extractor: BudgetItem => Double): Double = {
    items.filter(predicate).map(extractor).sum
  }

  /**
   * [KONSEP FP 6 & 3]: FUNCTION COMPOSITION (andThen) & FIRST-CLASS FUNCTION
   * Menyesuaikan harga satuan produk dengan aturan inflasi pasar dan diskon khusus benih.
   * 
   * Sesuai Proposal Bab 3.1.2 & Bab 3.2.1:
   * - Sarana produksi mengalami inflasi harga pasar (dynamic pricing).
   * - Kategori 'Benih' mendapatkan diskon khusus berupa persentase.
   * 
   * Implementasi menggunakan:
   * 1. First-Class Function: `applyInflation` dan `applySeedDiscount` didefinisikan sebagai nilai (val).
   * 2. Function Composition: Menggabungkan `applyInflation.andThen(applySeedDiscount)`.
   */
  def applyDynamicPricing(item: BudgetItem, inflationPct: Double, seedDiscountPct: Double): BudgetItem = {
    // [KONSEP FP 3]: First-Class Functions
    val applyInflation: Double => Double = price => price * (1.0 + inflationPct / 100.0)
    val applySeedDiscount: Double => Double = price => price * (1.0 - seedDiscountPct / 100.0)

    // [KONSEP FP 6]: Function Composition menggunakan .andThen
    // Harga dasar dinaikkan oleh inflasi pasar, kemudian dipotong oleh diskon benih
    val composedSeedPricing: Double => Double = applyInflation.andThen(applySeedDiscount)

    val finalPrice = if (item.category.equalsIgnoreCase("Benih")) {
      composedSeedPricing(item.unitPrice)
    } else {
      applyInflation(item.unitPrice)
    }

    val roundedPrice = math.round(math.max(0.0, finalPrice) * 100.0) / 100.0

    // Mengembalikan instance BudgetItem baru (Immutable)
    item.copy(adjustedPrice = roundedPrice)
  }

  /**
   * Menerapkan dynamic pricing ke seluruh daftar item rencana tanam
   * menggunakan HOF `transformBudgetItems`.
   */
  def adjustAllItems(items: List[BudgetItem], inflationPct: Double, seedDiscountPct: Double): List[BudgetItem] = {
    transformBudgetItems(items)(item => applyDynamicPricing(item, inflationPct, seedDiscountPct))
  }

  // ==========================================================================
  // [KONSEP FP 4 & 7 & 8]: LAMBDA EXPRESSION, FUNCTION CHAINING & KOLEKSI
  // ==========================================================================

  /**
   * [KONSEP FP 7]: FUNCTION CHAINING (Minimal 3 operasi berurutan)
   * Contoh 1: Menghitung total pengeluaran untuk kategori tertentu.
   * Rantai: filter(...) -> map(...) -> sum
   */
  def getTotalByCategory(items: List[BudgetItem], targetCategory: String): Double = {
    items
      .filter(_.category.equalsIgnoreCase(targetCategory))   // 1. Operasi filter
      .map(_.adjustedSubtotal)                               // 2. Operasi map (Lambda _)
      .sum                                                   // 3. Operasi reduksi sum
  }

  /**
   * [KONSEP FP 7]: FUNCTION CHAINING Contoh 2:
   * Memfilter item aktif, menerapkan format deskripsi, dan mengurutkan berdasarkan nama.
   * Rantai: filter(...) -> map(...) -> sortBy(...)
   */
  def getActiveSummaryList(items: List[BudgetItem]): List[String] = {
    items
      .filter(item => item.quantity > 0.0)                                    // 1. filter
      .map(item => s"${item.productName} [${item.category}] - ${item.quantity} ${item.unit} @ Rp ${formatCurrency(item.adjustedPrice)}") // 2. map
      .sortBy(identity)                                                       // 3. sortBy
  }

  // ==========================================================================
  // [KONSEP FP 9]: REKURSI (TAIL-RECURSIVE CASH FLOW STAGED SIMULATION)
  // ==========================================================================

  /**
   * [KONSEP FP 9]: REKURSIF LOGIKA APLIKASI
   * 
   * Proposal Bab 1.1 & Bab 1.2:
   * "Mencegah krisis arus kas akibat cuaca dan ketimpangan antara pengeluaran kas
   * pada masa tanam dan penerimaan kas saat panen."
   * 
   * Fungsi ini secara rekursif mensimulasikan penyerapan kas petani melalui 4 tahapan tanam:
   * Tahap 1: Pra-Tanam & Pengolahan Tanah (Tenaga Kerja Olah Tanah)
   * Tahap 2: Pembibitan & Tanam (Benih Jagung + Pupuk Dasar)
   * Tahap 3: Pemeliharaan (Pupuk Susulan + Pestisida Pembasmi Gulma/Hama)
   * Tahap 4: Panen & Dana Cadangan Risiko Iklim (Tenaga Kerja Panen + Buffer Cuaca 15%)
   * 
   * Rekursi menghitung saldo kas yang tersisa di setiap akhir tahapan, serta
   * mendeteksi secara presisi apakah terjadi defisit kas di tengah-tengah masa tanam!
   */
  case class PhaseDefinition(phaseName: String, categoryNames: Set[String], extraBuffer: Double = 0.0)

  def simulateStagedCashFlow(
      initialCapital: Double,
      items: List[BudgetItem],
      climateRiskBuffer: Double
  ): List[CashFlowMilestone] = {

    // Menghitung biaya per kelompok tahapan
    val tanahCost = items.filter(i => i.category.equalsIgnoreCase("Tenaga Kerja") && i.productName.toLowerCase.contains("olah")).map(_.adjustedSubtotal).sum
    val benihCost = items.filter(_.category.equalsIgnoreCase("Benih")).map(_.adjustedSubtotal).sum
    val pupukDanHamaCost = items.filter(i => i.category.equalsIgnoreCase("Pupuk") || i.category.equalsIgnoreCase("Pestisida")).map(_.adjustedSubtotal).sum
    val sisaTenagaKerja = items.filter(i => i.category.equalsIgnoreCase("Tenaga Kerja") && !i.productName.toLowerCase.contains("olah")).map(_.adjustedSubtotal).sum
    val panenDanBufferCost = sisaTenagaKerja + climateRiskBuffer

    val phases: List[(String, String, Double)] = List(
      ("Tahap 1: Pengolahan Lahan (Pra-Tanam)", "Olah tanah, bajak traktor & perataan bedengan", tanahCost),
      ("Tahap 2: Pembibitan & Tanam Awal", "Penugalan benih jagung hibrida & penanaman awal", benihCost),
      ("Tahap 3: Pemeliharaan & Proteksi Tanaman", "Pemupukan susulan (Urea/NPK) & penyemprotan gulma/hama", pupukDanHamaCost),
      ("Tahap 4: Pemanenan & Cadangan Risiko Iklim", "Upah tenaga kerja panen & alokasi buffer risiko iklim 15%", panenDanBufferCost)
    )

    // Helper Tail-Recursive Function
    @tailrec
    def recursiveSchedule(
        currentBalance: Double,
        remainingPhases: List[(String, String, Double)],
        step: Int,
        accumulated: List[CashFlowMilestone]
    ): List[CashFlowMilestone] = {
      remainingPhases match {
        case Nil =>
          // Kondisi Berhenti (Base Case): Seluruh tahap selesai, balikkan akumulator
          accumulated.reverse

        case (name, desc, cost) :: tail =>
          // Langkah Rekursif: Kurangi saldo kas dengan biaya tahap ini
          val nextBalance = currentBalance - cost
          val milestone = CashFlowMilestone(
            phaseStep = step,
            phaseName = name,
            itemsDescription = desc,
            phaseCost = cost,
            remainingCash = nextBalance,
            isDeficit = nextBalance < 0.0
          )
          // Panggilan rekursif dengan accumulator baru
          recursiveSchedule(nextBalance, tail, step + 1, milestone :: accumulated)
      }
    }

    recursiveSchedule(initialCapital, phases, 1, Nil)
  }

  /**
   * Menghasilkan Laporan Simulasi Lengkap (Full Simulation Report)
   * yang menggabungkan seluruh komponen analisis fungsional.
   */
  def runFullSimulation(plan: ProductionPlan): FullSimulationReport = {
    // 1. Terapkan penyesuaian harga pasar & diskon benih
    val adjustedItems = adjustAllItems(plan.items, plan.inflationPct, plan.seedDiscountPct)
    val updatedPlan = plan.copy(items = adjustedItems)

    // 2. Kalkulasi rekapitulasi biaya
    val breakdown = calculateCostBreakdown(adjustedItems)

    // 3. Evaluasi kecukupan modal arus kas
    val cashFlow = evaluateCashFlow(plan.initialCapital, breakdown.totalRequiredCapital)

    // 4. Estimasi hasil panen & omset
    val harvest = estimateHarvestYield(plan.landAreaHa, plan.sellingPricePerKg, breakdown.totalRequiredCapital)

    // 5. Simulasi arus kas multi-tahap secara rekursif
    val milestones = simulateStagedCashFlow(plan.initialCapital, adjustedItems, breakdown.climateRiskBuffer)

    FullSimulationReport(
      plan = updatedPlan,
      breakdown = breakdown,
      cashFlow = cashFlow,
      harvest = harvest,
      milestones = milestones
    )
  }

  /**
   * Helper murni untuk format angka ke Rupiah dengan pemisah ribuan
   */
  def formatCurrency(amount: Double): String = {
    val rounded = math.round(amount)
    java.text.NumberFormat.getIntegerInstance(new java.util.Locale("id", "ID")).format(rounded)
  }
}
