package cornplan.model

case class Product(
    id: Long,
    name: String,
    category: String,
    unit: String,
    basePrice: Double,
    stock: Double,
    description: String
)

case class BudgetItem(
    productId: Long,
    productName: String,
    category: String,
    unit: String,
    unitPrice: Double,
    quantity: Double,
    adjustedPrice: Double
) {
  def baseSubtotal: Double = unitPrice * quantity

  def adjustedSubtotal: Double = adjustedPrice * quantity

  def priceDiff: Double = adjustedSubtotal - baseSubtotal
}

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

case class SimulationWizardState(
    planName: String,
    landAreaHa: Double,
    initialCapital: Double,
    inflationPct: Double,
    seedDiscountPct: Double,
    sellingPricePerKg: Double,
    quantities: Map[Long, Double]
)

object SimulationWizardState {
  val default: SimulationWizardState = SimulationWizardState(
    planName = "Rencana Tanam Musim Kemarau 1",
    landAreaHa = 2.0,
    initialCapital = 40000000.0,
    inflationPct = 5.0,
    seedDiscountPct = 10.0,
    sellingPricePerKg = 5500.0,
    quantities = Map.empty
  )
}

case class CostBreakdown(
    totalBaseCost: Double,
    totalAdjustedCost: Double,
    categoryTotals: Map[String, Double],
    climateRiskBuffer: Double,
    totalRequiredCapital: Double
)

case class CashFlowStatus(
    initialCapital: Double,
    totalRequiredCapital: Double,
    difference: Double,
    isSufficient: Boolean,
    statusLabel: String,
    adviceMessage: String
)

case class HarvestEstimate(
    landAreaHa: Double,
    yieldPerHaTon: Double,              
    totalYieldKg: Double,
    totalYieldTon: Double,
    sellingPricePerKg: Double,
    estimatedGrossRevenue: Double,
    netProfit: Double,
    roiPercentage: Double
)

case class CashFlowMilestone(
    phaseStep: Int,
    phaseName: String,
    itemsDescription: String,
    phaseCost: Double,
    remainingCash: Double,
    isDeficit: Boolean
)

case class FullSimulationReport(
    plan: ProductionPlan,
    breakdown: CostBreakdown,
    cashFlow: CashFlowStatus,
    harvest: HarvestEstimate,
    milestones: List[CashFlowMilestone]
)

case class Account(
    id: Long,
    username: String,
    fullName: String,
    role: String,
    createdAt: String
)
enum ModeOptimasi {
  case PenyelamatAnggaran
  case OptimasiSurplus
}

enum StrategiOptimasi {
  case ProteksiLapangan
  case EfisiensiEkonomis
  case SkalaProporsional
}

case class RekomendasiItem(
    nama: String,
    kategori: String,
    hargaSatuan: Double,
    jumlahAwal: Int,
    jumlahRekomendasi: Int,
    subtotalRekomendasi: Double,
    skorPrioritas: Int,
    productId: Long = 0L
) {

  def selisihJumlah: Int = jumlahRekomendasi - jumlahAwal

  def isDisesuaikan: Boolean = selisihJumlah != 0
}

case class HasilOptimasiAnggaran(
    mode: ModeOptimasi,
    items: List[RekomendasiItem],
    totalBiayaRekomendasi: Double,
    sisaKas: Double,
    catatanEfisiensi: String,
    cadanganRisikoIklim: Double = 0.0,
    strategi: StrategiOptimasi = StrategiOptimasi.EfisiensiEkonomis,
    judulStrategi: String = "Efisiensi Ekonomis",
    deskripsiStrategi: String = "Alokasi berdasarkan rasio skor prioritas / harga satuan."
) {

  def totalBiayaSaranaRekomendasi: Double =
    math.max(0.0, totalBiayaRekomendasi - cadanganRisikoIklim)
}
