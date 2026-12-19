package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BaleTab
import com.example.data.OverlayScreen
import com.example.ui.BaleViewModel
import com.example.ui.components.BaleHeader
import com.example.ui.components.BaleSegmentedTabs
import com.example.ui.screens.AccountDetailsScreen
import com.example.ui.screens.AddRecurringBillScreen
import com.example.ui.screens.AllFeaturesScreen
import com.example.ui.screens.BerandaScreen
import com.example.ui.screens.BillPaymentFlowScreen
import com.example.ui.screens.CreateGoalFlowScreen
import com.example.ui.screens.CustomizeDashboardScreen
import com.example.ui.screens.GoalDetailScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.InsightDetailScreen
import com.example.ui.screens.InstallmentDetailScreen
import com.example.ui.screens.KprSimulatorScreen
import com.example.ui.screens.MembershipScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PersonaSwitcherSheet
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.PropertyDetailScreen
import com.example.ui.screens.QuickActionFlowScreen
import com.example.ui.screens.ReceiptsHistoryScreen
import com.example.ui.screens.RumahScreen
import com.example.ui.theme.BaleBackground
import com.example.ui.theme.BaleTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb()),
      navigationBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb()),
    )
    setContent {
      BaleTheme {
        BaleApp()
      }
    }
  }
}

@Composable
fun BaleApp(
  vm: BaleViewModel = viewModel(),
) {
  val state by vm.uiState.collectAsStateWithLifecycle()
  val persona = state.currentPersona
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(state.snackbarMessage) {
    val msg = state.snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      vm.consumeMessage()
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = BaleBackground,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .background(BaleBackground),
      contentAlignment = Alignment.TopCenter,
    ) {
      // Responsive fluid container (mobile-first, capped gracefully on tablets)
      Box(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 560.dp),
      ) {
        val overlay = state.currentOverlay
        if (overlay != null) {
          when (overlay) {
            OverlayScreen.Onboarding -> OnboardingScreen(
              step = state.onboardingStep,
              answers = state.onboardingAnswers,
              onStepChange = vm::updateOnboardingStep,
              onAnswersChange = vm::updateOnboardingAnswers,
              onComplete = vm::completeOnboarding,
              onExit = vm::popOverlay,
            )

            OverlayScreen.CustomizeDashboard -> CustomizeDashboardScreen(
              persona = persona,
              onSave = vm::saveDashboardModules,
              onRestoreRecommended = vm::restoreRecommendedModules,
              onBack = vm::popOverlay,
            )

            OverlayScreen.AccountDetails -> AccountDetailsScreen(
              persona = persona,
              onBack = vm::popOverlay,
            )

            is OverlayScreen.QuickAction -> QuickActionFlowScreen(
              persona = persona,
              type = overlay.type,
              onExecute = vm::executeQuickAction,
              onOpenBill = { billId -> vm.openOverlay(OverlayScreen.BillPayment(billId)) },
              onBack = vm::popOverlay,
            )

            is OverlayScreen.BillPayment -> BillPaymentFlowScreen(
              persona = persona,
              billId = overlay.billId,
              onPayBill = vm::payHouseholdBill,
              onToggleReminder = vm::toggleBillReminder,
              onDownloadReceipt = vm::simulateDownloadReceipt,
              onBack = vm::popOverlay,
            )

            OverlayScreen.AddRecurringBill -> AddRecurringBillScreen(
              onSave = vm::addRecurringBill,
              onBack = vm::popOverlay,
            )

            OverlayScreen.AllFeatures -> AllFeaturesScreen(
              onQuickAction = { vm.openOverlay(OverlayScreen.QuickAction(it)) },
              onOpenAccountDetails = { vm.openOverlay(OverlayScreen.AccountDetails) },
              onOpenProduct = { vm.openOverlay(OverlayScreen.ProductDetail(it)) },
              onOpenSimulator = { vm.openOverlay(OverlayScreen.KprSimulator) },
              onOpenMembership = { vm.openOverlay(OverlayScreen.Membership) },
              onNavigateTab = vm::selectTab,
              onShowDemoInfo = vm::showMessage,
              onBack = vm::popOverlay,
            )

            OverlayScreen.CreateGoal -> CreateGoalFlowScreen(
              onCreate = vm::createGoal,
              onBack = vm::popOverlay,
            )

            is OverlayScreen.GoalDetail -> GoalDetailScreen(
              persona = persona,
              goalId = overlay.goalId,
              onAddContribution = vm::addGoalContribution,
              onUpdateStatus = vm::updateGoalStatus,
              onUpdateTarget = vm::updateGoalTarget,
              onOpenProduct = { vm.openOverlay(OverlayScreen.ProductDetail(it)) },
              onBack = vm::popOverlay,
            )

            OverlayScreen.KprSimulator -> KprSimulatorScreen(
              onCreateDpGoal = { vm.openOverlay(OverlayScreen.CreateGoal) },
              onBack = vm::popOverlay,
            )

            is OverlayScreen.InstallmentDetail -> InstallmentDetailScreen(
              persona = persona,
              installmentId = overlay.installmentId,
              onDownloadReceipt = vm::simulateDownloadReceipt,
              onBack = vm::popOverlay,
            )

            is OverlayScreen.PropertyDetail -> PropertyDetailScreen(
              propertyId = overlay.propertyId,
              onOpenSimulator = { vm.openOverlay(OverlayScreen.KprSimulator) },
              onCreateDpGoal = { vm.openOverlay(OverlayScreen.CreateGoal) },
              onBack = vm::popOverlay,
            )

            is OverlayScreen.ProductDetail -> ProductDetailScreen(
              productId = overlay.productId,
              onCreateGoal = { vm.openOverlay(OverlayScreen.CreateGoal) },
              onBack = vm::popOverlay,
            )

            OverlayScreen.Membership -> MembershipScreen(
              persona = persona,
              onRedeem = { reward -> vm.redeemReward(reward) },
              onDemoTierSelect = vm::setDemoTierOverride,
              onBack = vm::popOverlay,
            )

            OverlayScreen.Notifications -> NotificationsScreen(
              persona = persona,
              onMarkAllRead = vm::markAllNotificationsRead,
              onBack = vm::popOverlay,
            )

            OverlayScreen.ReceiptsHistory -> ReceiptsHistoryScreen(
              persona = persona,
              onDownload = vm::simulateDownloadReceipt,
              onBack = vm::popOverlay,
            )

            OverlayScreen.InsightDetail -> InsightDetailScreen(
              persona = persona,
              onBack = vm::popOverlay,
            )
          }
        } else {
          // Primary 3-tab integrated balé workspace
          Column(modifier = Modifier.fillMaxSize()) {
            BaleHeader(
              persona = persona,
              onPointsClick = { vm.openOverlay(OverlayScreen.Membership) },
              onPersonaSwitchClick = { vm.setPersonaSheetVisible(true) },
              onNotificationsClick = { vm.openOverlay(OverlayScreen.Notifications) },
              onReceiptsClick = { vm.openOverlay(OverlayScreen.ReceiptsHistory) },
            )
            Spacer(modifier = Modifier.height(6.dp))
            BaleSegmentedTabs(
              activeTab = state.activeTab,
              onTabSelected = vm::selectTab,
            )
            Spacer(modifier = Modifier.height(4.dp))

            AnimatedContent(
              targetState = state.activeTab,
              modifier = Modifier.weight(1f),
              transitionSpec = {
                fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(150))
              },
              label = "bale_tab_switch",
            ) { tab ->
              when (tab) {
                BaleTab.RUMAH -> RumahScreen(
                  persona = persona,
                  onOpenInstallment = { vm.openOverlay(OverlayScreen.InstallmentDetail(it)) },
                  onOpenSimulator = { vm.openOverlay(OverlayScreen.KprSimulator) },
                  onOpenProperty = { vm.openOverlay(OverlayScreen.PropertyDetail(it)) },
                  onOpenGoal = { vm.openOverlay(OverlayScreen.GoalDetail(it)) },
                  onCreateGoal = { vm.openOverlay(OverlayScreen.CreateGoal) },
                  onSimulateDownload = vm::simulateDownloadReceipt,
                  onContactSupport = {
                    vm.showMessage("Layanan Bantuan KPR BTN (simulasi): Call Center 150286.")
                  },
                )

                BaleTab.BERANDA -> BerandaScreen(
                  persona = persona,
                  hideBalance = state.hideBalance,
                  onToggleBalance = vm::toggleBalanceVisibility,
                  onAccountClick = { vm.openOverlay(OverlayScreen.AccountDetails) },
                  onQuickAction = { vm.openOverlay(OverlayScreen.QuickAction(it)) },
                  onBillClick = { vm.openOverlay(OverlayScreen.BillPayment(it)) },
                  onAddBillClick = { vm.openOverlay(OverlayScreen.AddRecurringBill) },
                  onReceiptsClick = { vm.openOverlay(OverlayScreen.ReceiptsHistory) },
                  onAllFeaturesClick = { vm.openOverlay(OverlayScreen.AllFeatures) },
                  onCustomizeModulesClick = { vm.openOverlay(OverlayScreen.CustomizeDashboard) },
                  onNavigateTab = vm::selectTab,
                  onOpenGoal = { vm.openOverlay(OverlayScreen.GoalDetail(it)) },
                  onOpenSimulator = { vm.openOverlay(OverlayScreen.KprSimulator) },
                  onOpenProduct = { vm.openOverlay(OverlayScreen.ProductDetail(it)) },
                  onOpenMembership = { vm.openOverlay(OverlayScreen.Membership) },
                  onOpenInsight = { vm.openOverlay(OverlayScreen.InsightDetail) },
                )

                BaleTab.GOALS -> GoalsScreen(
                  persona = persona,
                  onCreateGoal = { vm.openOverlay(OverlayScreen.CreateGoal) },
                  onOpenGoal = { vm.openOverlay(OverlayScreen.GoalDetail(it)) },
                  onOpenProduct = { vm.openOverlay(OverlayScreen.ProductDetail(it)) },
                  onOpenInsightDetail = { vm.openOverlay(OverlayScreen.InsightDetail) },
                )
              }
            }
          }
        }
      }
    }

    if (state.showPersonaSheet) {
      PersonaSwitcherSheet(
        activePersonaId = state.activePersonaId,
        personas = state.personas,
        onSelectPersona = vm::switchPersona,
        onStartOnboarding = vm::startOnboarding,
        onDismiss = { vm.setPersonaSheetVisible(false) },
      )
    }
  }
}
