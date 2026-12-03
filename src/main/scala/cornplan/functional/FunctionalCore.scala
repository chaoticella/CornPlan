package cornplan.functional

import cornplan.model.*
import scala.annotation.tailrec
object FunctionalCore {

  def calculateItemSubtotal(unitPrice: Double, quantity: Double): Double = {
    unitPrice * quantity
  }

  def calculateClimateRiskBuffer(adjustedProductionCost: Double, bufferPct: Double = 15.0): Double = {
    adjustedProductionCost * (bufferPct / 100.0)
  }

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

  def calculateCategoryTotals(items: List[BudgetItem]): Map[String, Double] = {
    items
      .groupBy(_.category)
      .view
      .mapValues(group => group.map(_.adjustedSubtotal).sum)
      .toMap
  }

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

  def transformBudgetItems(items: List[BudgetItem])(modifier: BudgetItem => BudgetItem): List[BudgetItem] = {
    items.map(modifier)
  }

  def aggregateByPredicate(items: List[BudgetItem])(predicate: BudgetItem => Boolean)(extractor: BudgetItem => Double): Double = {
    items.filter(predicate).map(extractor).sum
  }

  def applyDynamicPricing(item: BudgetItem, inflationPct: Double, seedDiscountPct: Double): BudgetItem = {
    val applyInflation: Double => Double = price => price * (1.0 + inflationPct / 100.0)
    val applySeedDiscount: Double => Double = price => price * (1.0 - seedDiscountPct / 100.0)
    val composedSeedPricing: Double => Double = applyInflation.andThen(applySeedDiscount)

    val finalPrice = if (item.category.equalsIgnoreCase("Benih")) {
      composedSeedPricing(item.unitPrice)
    } else {
      applyInflation(item.unitPrice)
    }

    val roundedPrice = math.round(math.max(0.0, finalPrice) * 100.0) / 100.0

    item.copy(adjustedPrice = roundedPrice)
  }

  def adjustAllItems(items: List[BudgetItem], inflationPct: Double, seedDiscountPct: Double): List[BudgetItem] = {
    transformBudgetItems(items)(item => applyDynamicPricing(item, inflationPct, seedDiscountPct))
  }

  def getTotalByCategory(items: List[BudgetItem], targetCategory: String): Double = {
    items
      .filter(_.category.equalsIgnoreCase(targetCategory))   
      .map(_.adjustedSubtotal)                               
      .sum                                                   
  }

  def getActiveSummaryList(items: List[BudgetItem]): List[String] = {
    items
      .filter(item => item.quantity > 0.0)                                    
      .map(item => s"${item.productName} [${item.category}] - ${item.quantity} ${item.unit} @ Rp ${formatCurrency(item.adjustedPrice)}") 
      .sortBy(identity)                                                       
  }

  case class PhaseDefinition(phaseName: String, categoryNames: Set[String], extraBuffer: Double = 0.0)

  def simulateStagedCashFlow(
      initialCapital: Double,
      items: List[BudgetItem],
      climateRiskBuffer: Double
  ): List[CashFlowMilestone] = {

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

    @tailrec
    def recursiveSchedule(
        currentBalance: Double,
        remainingPhases: List[(String, String, Double)],
        step: Int,
        accumulated: List[CashFlowMilestone]
    ): List[CashFlowMilestone] = {
      remainingPhases match {
        case Nil =>
          accumulated.reverse

        case (name, desc, cost) :: tail =>
          val nextBalance = currentBalance - cost
          val milestone = CashFlowMilestone(
            phaseStep = step,
            phaseName = name,
            itemsDescription = desc,
            phaseCost = cost,
            remainingCash = nextBalance,
            isDeficit = nextBalance < 0.0
          )
          recursiveSchedule(nextBalance, tail, step + 1, milestone :: accumulated)
      }
    }

    recursiveSchedule(initialCapital, phases, 1, Nil)
  }

  def runFullSimulation(plan: ProductionPlan): FullSimulationReport = {
    val adjustedItems = adjustAllItems(plan.items, plan.inflationPct, plan.seedDiscountPct)
    val updatedPlan = plan.copy(items = adjustedItems)

    val breakdown = calculateCostBreakdown(adjustedItems)

    val cashFlow = evaluateCashFlow(plan.initialCapital, breakdown.totalRequiredCapital)

    val harvest = estimateHarvestYield(plan.landAreaHa, plan.sellingPricePerKg, breakdown.totalRequiredCapital)

    val milestones = simulateStagedCashFlow(plan.initialCapital, adjustedItems, breakdown.climateRiskBuffer)

    FullSimulationReport(
      plan = updatedPlan,
      breakdown = breakdown,
      cashFlow = cashFlow,
      harvest = harvest,
      milestones = milestones
    )
  }

  def skorPrioritasKategori(kategori: String): Int = {
    Option(kategori).getOrElse("").trim match {
      case "Benih"        => 10
      case "Pupuk"        => 8
      case "Tenaga Kerja" => 7
      case "Pestisida"    => 5
      case _              => 3
    }
  }

  def hitungRasioEfisiensi(hargaSatuan: Double, skorPrioritas: Int): Double = {
    if (hargaSatuan <= 0.0) Double.MaxValue
    else skorPrioritas.toDouble / hargaSatuan
  }

  private def judulStrategiUntuk(strategi: StrategiOptimasi): String = strategi match {
    case StrategiOptimasi.ProteksiLapangan  => "Proteksi Lapangan"
    case StrategiOptimasi.EfisiensiEkonomis => "Efisiensi Ekonomis"
    case StrategiOptimasi.SkalaProporsional => "Skala Proporsional"
  }

  private def deskripsiStrategiUntuk(strategi: StrategiOptimasi): String = strategi match {
    case StrategiOptimasi.ProteksiLapangan =>
      "Mengutamakan Benih dan Tenaga Kerja; Pupuk dan Pestisida pendukung dipangkas lebih dulu bila modal terbatas."
    case StrategiOptimasi.EfisiensiEkonomis =>
      "Menambah atau memangkas berdasarkan rasio skor prioritas / harga satuan, sehingga setiap rupiah memberi manfaat prioritas tertinggi."
    case StrategiOptimasi.SkalaProporsional =>
      "Menyesuaikan kuantitas seluruh sarana secara merata mengikuti rasio modal yang tersedia, tanpa memihak kategori tertentu."
  }

  def generateRecommendationOptions(
      items: List[BudgetItem],
      modalAwal: Double,
      products: List[Product],
      climateBufferPct: Double = 15.0
  ): List[HasilOptimasiAnggaran] = {
    val itemAktif = items.filter(_.quantity > 0.0)
    val totalBiayaAwal = itemAktif.map(_.adjustedSubtotal).sum
    val persenBuffer = math.max(0.0, climateBufferPct)
    val faktorCadangan = 1.0 + persenBuffer / 100.0
    val cadanganAwal = totalBiayaAwal * persenBuffer / 100.0
    val totalKebutuhanAwal = totalBiayaAwal + cadanganAwal

    val mode =
      if (totalKebutuhanAwal > modalAwal) ModeOptimasi.PenyelamatAnggaran
      else ModeOptimasi.OptimasiSurplus

    val batasBelanjaSarana = math.max(0.0, modalAwal) / faktorCadangan
    val stokKatalog = products.map(product => product.id -> product.stock).toMap
    val faktorProporsional =
      if (totalBiayaAwal <= 0.0) 1.0
      else batasBelanjaSarana / totalBiayaAwal

    StrategiOptimasi.values.toList.map { strategi =>
      val rekomendasi = rekomendasiUntuk(
        strategi = strategi,
        mode = mode,
        itemAktif = itemAktif,
        batasBelanjaSarana = batasBelanjaSarana,
        totalBiayaAwal = totalBiayaAwal,
        faktorProporsional = faktorProporsional,
        stokKatalog = stokKatalog
      )

      bangunHasilOptimasi(
        strategi = strategi,
        mode = mode,
        rekomendasi = rekomendasi,
        modalAwal = modalAwal,
        persenBuffer = persenBuffer,
        totalBiayaAwal = totalBiayaAwal,
        cadanganAwal = cadanganAwal,
        totalKebutuhanAwal = totalKebutuhanAwal
      )
    }
  }

  private def rekomendasiUntuk(
      strategi: StrategiOptimasi,
      mode: ModeOptimasi,
      itemAktif: List[BudgetItem],
      batasBelanjaSarana: Double,
      totalBiayaAwal: Double,
      faktorProporsional: Double,
      stokKatalog: Map[Long, Double]
  ): List[RekomendasiItem] = (strategi, mode) match {
    case (StrategiOptimasi.EfisiensiEkonomis, ModeOptimasi.PenyelamatAnggaran) =>
      selesaikanPenyelamatAnggaran(
        urutkanEfisiensi(itemAktif),
        sisaAnggaran = batasBelanjaSarana,
        akumulasi = Nil
      )

    case (StrategiOptimasi.EfisiensiEkonomis, ModeOptimasi.OptimasiSurplus) =>
      selesaikanOptimasiSurplus(
        urutkanEfisiensi(itemAktif),
        sisaAnggaran = math.max(0.0, batasBelanjaSarana - totalBiayaAwal),
        stokKatalog = stokKatalog,
        bolehDitambah = (_, skor) => skor >= 8,
        akumulasi = Nil
      )

    case (StrategiOptimasi.ProteksiLapangan, ModeOptimasi.PenyelamatAnggaran) =>
      selesaikanPenyelamatAnggaran(
        urutkanProteksiLapangan(itemAktif),
        sisaAnggaran = batasBelanjaSarana,
        akumulasi = Nil
      )

    case (StrategiOptimasi.ProteksiLapangan, ModeOptimasi.OptimasiSurplus) =>
      selesaikanOptimasiSurplus(
        urutkanProteksiLapangan(itemAktif),
        sisaAnggaran = math.max(0.0, batasBelanjaSarana - totalBiayaAwal),
        stokKatalog = stokKatalog,
        bolehDitambah = (item, _) => dilindungiStrategiProteksi(item.category),
        akumulasi = Nil
      )

    case (StrategiOptimasi.SkalaProporsional, _) =>
      selesaikanSkalaProporsional(
        itemAktif,
        mode = mode,
        faktorProporsional = faktorProporsional,
        stokKatalog = stokKatalog,
        akumulasi = Nil
      )
  }

  private def urutkanEfisiensi(items: List[BudgetItem]): List[(BudgetItem, Int)] = {
    items
      .map(item => (item, skorPrioritasKategori(item.category)))
      .sortBy { case (item, skor) => -hitungRasioEfisiensi(item.adjustedPrice, skor) }
  }

  private def dilindungiStrategiProteksi(kategori: String): Boolean = {
    Option(kategori).getOrElse("").trim match {
      case "Benih" | "Tenaga Kerja" => true
      case _                        => false
    }
  }

  private def peringkatProteksiLapangan(kategori: String): Int = {
    Option(kategori).getOrElse("").trim match {
      case "Benih"        => 4
      case "Tenaga Kerja" => 3
      case "Pupuk"        => 2
      case "Pestisida"    => 1
      case _              => 1
    }
  }

  private def urutkanProteksiLapangan(items: List[BudgetItem]): List[(BudgetItem, Int)] = {
    items
      .map(item => (item, skorPrioritasKategori(item.category)))
      .sortBy { case (item, skor) =>
        (-peringkatProteksiLapangan(item.category), -hitungRasioEfisiensi(item.adjustedPrice, skor))
      }
  }

  private def bangunHasilOptimasi(
      strategi: StrategiOptimasi,
      mode: ModeOptimasi,
      rekomendasi: List[RekomendasiItem],
      modalAwal: Double,
      persenBuffer: Double,
      totalBiayaAwal: Double,
      cadanganAwal: Double,
      totalKebutuhanAwal: Double
  ): HasilOptimasiAnggaran = {
    val totalSaranaRekomendasi =
      bulatkanDuaDesimalKeBawah(rekomendasi.map(_.subtotalRekomendasi).sum)
    val cadanganRisikoIklim =
      bulatkanDuaDesimalKeBawah(totalSaranaRekomendasi * persenBuffer / 100.0)
    val totalMentah = bulatkanDuaDesimalKeBawah(totalSaranaRekomendasi + cadanganRisikoIklim)

    val totalRekomendasi =
      if (totalMentah > modalAwal) bulatkanDuaDesimalKeBawah(math.max(0.0, modalAwal))
      else totalMentah

    val sisaKas = bulatkanDuaDesimal(math.max(0.0, modalAwal - totalRekomendasi))
    val judul = judulStrategiUntuk(strategi)
    val labelPersenBuffer = f"$persenBuffer%.1f"

    val catatan = mode match {
      case ModeOptimasi.PenyelamatAnggaran =>
        val jumlahDisesuaikan = rekomendasi.count(r => r.jumlahRekomendasi < r.jumlahAwal)
        s"Strategi $judul: total kebutuhan awal (sarana Rp ${formatCurrency(totalBiayaAwal)} + cadangan risiko iklim $labelPersenBuffer% Rp ${formatCurrency(cadanganAwal)}) sebesar Rp ${formatCurrency(totalKebutuhanAwal)} melebihi modal awal Rp ${formatCurrency(modalAwal)}. Sebanyak $jumlahDisesuaikan jenis sarana disesuaikan. Total kebutuhan setelah optimasi Rp ${formatCurrency(totalRekomendasi)} (sarana Rp ${formatCurrency(totalSaranaRekomendasi)} + cadangan Rp ${formatCurrency(cadanganRisikoIklim)}), tetap di dalam modal. Sisa kas: Rp ${formatCurrency(sisaKas)}."

      case ModeOptimasi.OptimasiSurplus =>
        val jumlahDitambah = rekomendasi.count(r => r.jumlahRekomendasi > r.jumlahAwal)
        s"Strategi $judul: total kebutuhan awal (sarana Rp ${formatCurrency(totalBiayaAwal)} + cadangan risiko iklim $labelPersenBuffer% Rp ${formatCurrency(cadanganAwal)}) sebesar Rp ${formatCurrency(totalKebutuhanAwal)} masih di dalam modal awal Rp ${formatCurrency(modalAwal)}. Seluruh kebutuhan awal dipertahankan 100%, lalu $jumlahDitambah jenis sarana ditambah sesuai karakter strategi. Total kebutuhan setelah optimasi Rp ${formatCurrency(totalRekomendasi)} (sarana Rp ${formatCurrency(totalSaranaRekomendasi)} + cadangan Rp ${formatCurrency(cadanganRisikoIklim)}). Sisa kas akhir: Rp ${formatCurrency(sisaKas)}."
    }

    HasilOptimasiAnggaran(
      mode = mode,
      items = rekomendasi,
      totalBiayaRekomendasi = totalRekomendasi,
      sisaKas = sisaKas,
      catatanEfisiensi = catatan,
      cadanganRisikoIklim = cadanganRisikoIklim,
      strategi = strategi,
      judulStrategi = judul,
      deskripsiStrategi = deskripsiStrategiUntuk(strategi)
    )
  }

  def optimizeBudgetAllocation(
      items: List[BudgetItem],
      modalAwal: Double,
      products: List[Product],
      climateBufferPct: Double = 15.0
  ): HasilOptimasiAnggaran = {
    val options = generateRecommendationOptions(items, modalAwal, products, climateBufferPct)
    options.find(_.strategi == StrategiOptimasi.EfisiensiEkonomis).getOrElse(options.head)
  }

  def optimizeBudget(
      items: List[BudgetItem],
      modalAwal: Double,
      products: List[Product]
  ): HasilOptimasiAnggaran = {
    optimizeBudgetAllocation(items, modalAwal, products)
  }

  @tailrec
  private def selesaikanPenyelamatAnggaran(
      sisaItem: List[(BudgetItem, Int)],
      sisaAnggaran: Double,
      akumulasi: List[RekomendasiItem]
  ): List[RekomendasiItem] = {
    sisaItem match {
      case Nil =>
        akumulasi.reverse

      case (item, skor) :: tail =>
        val harga = math.max(0.0, item.adjustedPrice)
        val jumlahAwal = math.max(0, math.floor(item.quantity).toInt)
        val biayaPenuh = harga * jumlahAwal

        if (harga <= 0.0 || biayaPenuh <= sisaAnggaran) {
          selesaikanPenyelamatAnggaran(
            tail,
            sisaAnggaran = math.max(0.0, sisaAnggaran - biayaPenuh),
            akumulasi = buatRekomendasi(item, jumlahAwal, skor) :: akumulasi
          )
        } else {
          val kuantitasBulat = math.floor(sisaAnggaran / harga).toInt
          val kuantitasAman = math.max(0, math.min(jumlahAwal, kuantitasBulat))

          selesaikanPenyelamatAnggaran(
            tail,
            sisaAnggaran = 0.0,
            akumulasi = buatRekomendasi(item, kuantitasAman, skor) :: akumulasi
          )
        }
    }
  }

  @tailrec
  private def selesaikanOptimasiSurplus(
      sisaItem: List[(BudgetItem, Int)],
      sisaAnggaran: Double,
      stokKatalog: Map[Long, Double],
      bolehDitambah: (BudgetItem, Int) => Boolean,
      akumulasi: List[RekomendasiItem]
  ): List[RekomendasiItem] = {
    sisaItem match {
      case Nil =>
        akumulasi.reverse

      case (item, skor) :: tail =>
        val harga = math.max(0.0, item.adjustedPrice)
        val jumlahAwal = math.max(0, math.floor(item.quantity).toInt)
        val stokTersedia = math.floor(math.max(0.0, stokKatalog.getOrElse(item.productId, item.quantity.toDouble))).toInt
        val kapasitasStok = math.max(0, stokTersedia - jumlahAwal)

        val tambahanMentah =
          if (bolehDitambah(item, skor)) {
            if (harga <= 0.0) kapasitasStok.toDouble
            else math.min(kapasitasStok.toDouble, sisaAnggaran / harga)
          } else 0.0

        val tambahan = math.max(0, math.floor(tambahanMentah).toInt)
        val jumlahBaru = jumlahAwal + tambahan
        val biayaTambahan = harga * tambahan

        selesaikanOptimasiSurplus(
          tail,
          sisaAnggaran = math.max(0.0, sisaAnggaran - biayaTambahan),
          stokKatalog = stokKatalog,
          bolehDitambah = bolehDitambah,
          akumulasi = buatRekomendasi(item, jumlahBaru, skor) :: akumulasi
        )
    }
  }

  @tailrec
  private def selesaikanSkalaProporsional(
      sisaItem: List[BudgetItem],
      mode: ModeOptimasi,
      faktorProporsional: Double,
      stokKatalog: Map[Long, Double],
      akumulasi: List[RekomendasiItem]
  ): List[RekomendasiItem] = {
    sisaItem match {
      case Nil =>
        akumulasi.reverse

      case item :: tail =>
        val skor = skorPrioritasKategori(item.category)
        val jumlahAwal = math.max(0, math.floor(item.quantity).toInt)
        val targetMentah = math.floor(jumlahAwal.toDouble * math.max(0.0, faktorProporsional)).toInt
        val stokTersedia =
          math.floor(math.max(0.0, stokKatalog.getOrElse(item.productId, jumlahAwal.toDouble))).toInt

        val jumlahBaru = mode match {
          case ModeOptimasi.PenyelamatAnggaran =>
            math.max(0, math.min(jumlahAwal, targetMentah))
          case ModeOptimasi.OptimasiSurplus =>
            val batasAtas = math.max(jumlahAwal, stokTersedia)
            math.max(jumlahAwal, math.min(batasAtas, targetMentah))
        }

        selesaikanSkalaProporsional(
          tail,
          mode = mode,
          faktorProporsional = faktorProporsional,
          stokKatalog = stokKatalog,
          akumulasi = buatRekomendasi(item, jumlahBaru, skor) :: akumulasi
        )
    }
  }

  private def buatRekomendasi(item: BudgetItem, jumlahRekomendasi: Int, skor: Int): RekomendasiItem = {
    val hargaDasar = math.max(0.0, item.adjustedPrice)
    val harga = bulatkanDuaDesimal(hargaDasar)
    val jumlahAwal = math.max(0, math.floor(item.quantity).toInt)
    val jumlah = math.max(0, jumlahRekomendasi)

    RekomendasiItem(
      nama = item.productName,
      kategori = item.category,
      hargaSatuan = harga,
      jumlahAwal = jumlahAwal,
      jumlahRekomendasi = jumlah,
      subtotalRekomendasi = bulatkanDuaDesimalKeBawah(hargaDasar * jumlah),
      skorPrioritas = skor,
      productId = item.productId
    )
  }

  private def bulatkanDuaDesimal(nilai: Double): Double = {
    math.round(nilai * 100.0) / 100.0
  }

  private def bulatkanDuaDesimalKeBawah(nilai: Double): Double = {
    math.floor(nilai * 100.0) / 100.0
  }


  def formatCurrency(amount: Double): String = {
    val rounded = math.round(amount)
    java.text.NumberFormat.getIntegerInstance(new java.util.Locale("id", "ID")).format(rounded)
  }
}
