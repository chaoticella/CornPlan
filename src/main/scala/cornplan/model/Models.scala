package cornplan.model

/**
 * ============================================================================
 * KUMPULAN MODEL DATA IMMUTABLE (CASE CLASS)
 * Sesuai Ketentuan RTM Pemrograman Fungsional:
 * "Minimal 3 model data menggunakan case class dengan data immutable"
 * ============================================================================
 */

/**
 * 1. Model Data Produk / Sarana Produksi Pertanian Jagung (Immutable)
 * Merepresentasikan barang sarana produksi (Benih, Pupuk, Pestisida, Tenaga Kerja)
 * yang dapat dibeli, ditambah, diubah, atau dihapus (CRUD).
 */
case class Product(
    id: Long,
    name: String,
    category: String,       // Benih | Pupuk | Pestisida | Tenaga Kerja
    unit: String,           // Kg, Zak 50Kg, Liter, HOK, dll.
    basePrice: Double,      // Harga satuan standar (Rp)
    stock: Double,          // Stok atau kapasitas yang tersedia
    description: String     // Keterangan spesifikasi
)

/**
 * 3. Model Data Item Anggaran Perencanaan Tanam (Immutable)
 * Merepresentasikan alokasi produk dalam sebuah rencana tanam lahan,
 * memuat harga sebelum dan setelah penyesuaian (dynamic pricing).
 */
case class BudgetItem(
    productId: Long,
    productName: String,
    category: String,
    unit: String,
    unitPrice: Double,      // Harga satuan asli (sebelum penyesuaian)
    quantity: Double,       // Jumlah kebutuhan
    adjustedPrice: Double   // Harga setelah inflasi & diskon benih
) {
  // Nilai subtotal asli sebelum dynamic pricing
  def baseSubtotal: Double = unitPrice * quantity

  // Nilai subtotal setelah dynamic pricing
  def adjustedSubtotal: Double = adjustedPrice * quantity

  // Selisih nilai akibat penyesuaian pasar
  def priceDiff: Double = adjustedSubtotal - baseSubtotal
}

/**
 * 4. Model Data Rencana Produksi Lahan (Immutable)
 * Menyimpan seluruh data parameter perencanaan pertanian jagung.
 */
case class ProductionPlan(
    id: Long,
    planName: String,
    landAreaHa: Double,
    initialCapital: Double,
    inflationPct: Double,
    seedDiscountPct: Double,
    sellingPricePerKg: Double,
    createdAt: String,
    items: List[BudgetItem]
)

/**
 * 5. Model Data Rekapitulasi Biaya (Cost Breakdown)
 */
case class CostBreakdown(
    totalBaseCost: Double,
    totalAdjustedCost: Double,
    categoryTotals: Map[String, Double],
    climateRiskBuffer: Double,          // Dana cadangan risiko iklim 15%
    totalRequiredCapital: Double        // Biaya Tanam + Risiko Iklim
)

/**
 * 6. Model Data Evaluasi Arus Kas & Ketahanan Modal (Cash Flow Status)
 */
case class CashFlowStatus(
    initialCapital: Double,
    totalRequiredCapital: Double,
    difference: Double,                 // initialCapital - totalRequiredCapital
    isSufficient: Boolean,              // true jika modal mencukupi
    statusLabel: String,
    adviceMessage: String
)

/**
 * 7. Model Data Estimasi Hasil Panen (Yield Estimation) & Omset
 */
case class HarvestEstimate(
    landAreaHa: Double,
    yieldPerHaTon: Double,              // Estimasi rata-rata panen per Ha (~6.5 Ton)
    totalYieldKg: Double,
    totalYieldTon: Double,
    sellingPricePerKg: Double,
    estimatedGrossRevenue: Double,      // Omset Penjualan Jagung
    netProfit: Double,                  // Omset - Total Biaya yang Dibutuhkan
    roiPercentage: Double               // Return on Investment (%)
)

/**
 * 8. Model Data Milestone Penyerapan Arus Kas Bertahap (Hasil Rekursi)
 */
case class CashFlowMilestone(
    phaseStep: Int,
    phaseName: String,
    itemsDescription: String,
    phaseCost: Double,
    remainingCash: Double,
    isDeficit: Boolean
)

/**
 * 9. Model Laporan Simulasi Lengkap (Agregat)
 */
case class FullSimulationReport(
    plan: ProductionPlan,
    breakdown: CostBreakdown,
    cashFlow: CashFlowStatus,
    harvest: HarvestEstimate,
    milestones: List[CashFlowMilestone]
)
