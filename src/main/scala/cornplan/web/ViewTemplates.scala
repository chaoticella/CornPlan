package cornplan.web

import cornplan.model.*
import cornplan.web.templates.*

object ViewTemplates {

  def layout(
      title: String,
      activeTab: String,
      content: String,
      currentUser: Option[Account] = None
  ): String = {
    Layout.render(title, activeTab, content, currentUser)
  }

  def loginPage(
      errorOpt: Option[String] = None,
      username: String = "",
      noticeOpt: Option[String] = None
  ): String = {
    AuthPage.render(errorOpt, username, noticeOpt)
  }

  def dashboardPage(
      plans: List[ProductionPlan],
      products: List[Product],
      currentUser: Option[Account] = None
  ): String = {
    DashboardPage.render(plans, products, currentUser)
  }

  def simulationStep1Page(
      state: SimulationWizardState,
      currentUser: Option[Account] = None
  ): String = {
    SimulationPage.renderStep1(state, currentUser)
  }

  def simulationStep2Page(
      products: List[Product],
      state: SimulationWizardState,
      currentUser: Option[Account] = None,
      savedMessage: Option[String] = None
  ): String = {
    SimulationPage.renderStep2(products, state, currentUser, savedMessage)
  }

  def simulationReportPage(
      report: FullSimulationReport,
      optimizationOpt: Option[HasilOptimasiAnggaran] = None,
      currentUser: Option[Account] = None,
      savedMessage: Option[String] = None,
      optimizationOptions: List[HasilOptimasiAnggaran] = Nil
  ): String = {
    SimulationPage.renderReport(
      report,
      optimizationOpt,
      currentUser,
      savedMessage,
      optimizationOptions
    )
  }

  def productsPage(
      products: List[Product],
      messageOpt: Option[String] = None,
      currentUser: Option[Account] = None
  ): String = {
    ProductsPage.render(products, messageOpt, currentUser)
  }

  def plansHistoryPage(
      plans: List[ProductionPlan],
      messageOpt: Option[String] = None,
      currentUser: Option[Account] = None
  ): String = {
    PlansHistoryPage.render(plans, messageOpt, currentUser)
  }

  def planDetailPage(
      report: FullSimulationReport,
      optimizationOpt: Option[HasilOptimasiAnggaran] = None,
      currentUser: Option[Account] = None
  ): String = {
    PlanDetailPage.render(report, optimizationOpt, currentUser)
  }
}
