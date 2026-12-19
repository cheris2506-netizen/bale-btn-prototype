package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.data.AppNotification
import com.example.data.BaleTab
import com.example.data.BaleUiState
import com.example.data.BillCategory
import com.example.data.BillStatus
import com.example.data.DashboardModuleType
import com.example.data.FinancialGoal
import com.example.data.GoalCategory
import com.example.data.GoalContribution
import com.example.data.GoalStatus
import com.example.data.HouseholdBill
import com.example.data.MembershipTier
import com.example.data.MockData
import com.example.data.OnboardingAnswers
import com.example.data.OverlayScreen
import com.example.data.PersonaId
import com.example.data.PersonaState
import com.example.data.QuickActionType
import com.example.data.RedemptionRecord
import com.example.data.RewardItem
import com.example.data.TransactionReceipt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class BaleViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(
    BaleUiState(
      activeTab = BaleTab.BERANDA,
      activePersonaId = PersonaId.LINDA,
      personas = MockData.initialPersonas(),
      overlayStack = emptyList(),
      hasCompletedOnboarding = true,
    )
  )
  val uiState: StateFlow<BaleUiState> = _uiState.asStateFlow()

  fun selectTab(tab: BaleTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun openOverlay(screen: OverlayScreen) {
    _uiState.update { state ->
      state.copy(overlayStack = state.overlayStack + screen)
    }
  }

  fun popOverlay() {
    _uiState.update { state ->
      if (state.overlayStack.isNotEmpty()) {
        state.copy(overlayStack = state.overlayStack.dropLast(1))
      } else {
        state
      }
    }
  }

  fun popToRoot(tab: BaleTab? = null) {
    _uiState.update { state ->
      state.copy(
        overlayStack = emptyList(),
        activeTab = tab ?: state.activeTab,
      )
    }
  }

  fun toggleBalanceVisibility() {
    _uiState.update { it.copy(hideBalance = !it.hideBalance) }
  }

  fun setPersonaSheetVisible(visible: Boolean) {
    _uiState.update { it.copy(showPersonaSheet = visible) }
  }

  fun switchPersona(personaId: PersonaId) {
    _uiState.update { state ->
      state.copy(
        activePersonaId = personaId,
        showPersonaSheet = false,
        overlayStack = emptyList(),
        activeTab = BaleTab.BERANDA,
        snackbarMessage = "Beralih ke tampilan demo ${personaId.displayName}",
      )
    }
  }

  fun startOnboarding() {
    _uiState.update { state ->
      state.copy(
        showPersonaSheet = false,
        onboardingStep = 0,
        overlayStack = listOf(OverlayScreen.Onboarding),
      )
    }
  }

  fun updateOnboardingStep(step: Int) {
    _uiState.update { it.copy(onboardingStep = step.coerceIn(0, 6)) }
  }

  fun updateOnboardingAnswers(transform: (OnboardingAnswers) -> OnboardingAnswers) {
    _uiState.update { state ->
      val updated = transform(state.onboardingAnswers)
      val recommended = recommendedModulesForAnswers(updated)
      state.copy(
        onboardingAnswers = if (state.onboardingStep < 5) {
          updated.copy(selectedModules = recommended)
        } else {
          updated
        }
      )
    }
  }

  fun completeOnboarding() {
    _uiState.update { state ->
      val answers = state.onboardingAnswers
      val mappedPersona = when {
        answers.housingSituation.contains("cicilan KPR", ignoreCase = true) ||
          answers.btnRelationship.contains("KPR BTN", ignoreCase = true) ||
          answers.btnRelationship.contains("Keduanya", ignoreCase = true) ||
          answers.priorities.any { it.contains("keluarga", ignoreCase = true) || it.contains("cicilan", ignoreCase = true) } ->
          PersonaId.ANTON_ANNA

        answers.priorities.any { it.contains("investasi", ignoreCase = true) } &&
          !answers.housingSituation.contains("rumah pertama", ignoreCase = true) ->
          PersonaId.SALMA

        answers.btnRelationship.contains("Belum memiliki", ignoreCase = true) ||
          answers.housingSituation.contains("Belum memiliki rencana", ignoreCase = true) ->
          PersonaId.SALMA

        else -> PersonaId.LINDA
      }

      val targetPersona = state.personas.getValue(mappedPersona)
      val chosenModules = answers.selectedModules.take(3).ifEmpty { targetPersona.recommendedModules }
      val updatedPersona = targetPersona.copy(enabledModules = chosenModules)

      state.copy(
        activePersonaId = mappedPersona,
        personas = state.personas + (mappedPersona to updatedPersona),
        hasCompletedOnboarding = true,
        onboardingStep = 0,
        activeTab = BaleTab.BERANDA,
        overlayStack = emptyList(),
        snackbarMessage = "Berandamu disiapkan berdasarkan profil ${mappedPersona.displayName}",
      )
    }
  }

  fun saveDashboardModules(modules: List<DashboardModuleType>) {
    updateCurrentPersona { persona ->
      persona.copy(enabledModules = modules.distinct().take(3))
    }
    popOverlay()
    showMessage("Susunan modul Beranda berhasil disimpan")
  }

  fun restoreRecommendedModules() {
    updateCurrentPersona { persona ->
      persona.copy(enabledModules = persona.recommendedModules)
    }
    showMessage("Modul dikembalikan ke rekomendasi awal")
  }

  fun payHouseholdBill(
    billId: String,
    customerNumber: String,
    amount: Long,
  ): TransactionReceipt? {
    val persona = _uiState.value.currentPersona
    val bill = persona.bills.firstOrNull { it.id == billId } ?: return null
    val primaryAcc = persona.accounts.firstOrNull { it.isPrimary } ?: persona.accounts.firstOrNull() ?: return null
    val safeAmount = amount.coerceAtLeast(0L)
    val receipt = TransactionReceipt(
      id = "rcp_${UUID.randomUUID().toString().take(8)}",
      title = "Pembayaran ${bill.name}",
      category = "Kebutuhan Rumah",
      amount = safeAmount,
      dateTime = "19 Des 2026 • Simulasi",
      destination = "$customerNumber (${bill.provider})",
      referenceNumber = "BAL-${System.currentTimeMillis().toString().takeLast(8)}",
    )
    val pointsEarned = 50
    updateCurrentPersona { p ->
      val updatedBills = p.bills.map {
        if (it.id == billId) {
          it.copy(
            customerNumber = customerNumber,
            amount = safeAmount,
            status = BillStatus.LUNAS,
            lastPaidDate = "19 Des 2026",
          )
        } else it
      }
      val updatedAccounts = p.accounts.map {
        if (it.id == primaryAcc.id) it.copy(balance = (it.balance - safeAmount).coerceAtLeast(0L))
        else it
      }
      val newPoints = p.balePoints + pointsEarned
      p.copy(
        bills = updatedBills,
        accounts = updatedAccounts,
        balePoints = newPoints,
        membershipTier = tierForPoints(newPoints, p.membershipTier),
        receipts = listOf(receipt) + p.receipts,
        monthlyExpense = p.monthlyExpense + safeAmount,
        notifications = listOf(
          AppNotification(
            id = "ntf_${UUID.randomUUID().toString().take(6)}",
            title = "Pembayaran Berhasil (Simulasi)",
            message = "${bill.name} sebesar ${com.example.data.formatRupiah(safeAmount)} tercatat lunas. +$pointsEarned balé Poin!",
            time = "Baru saja",
            isRead = false,
            tag = "Tagihan",
          )
        ) + p.notifications,
      )
    }
    return receipt
  }

  fun toggleBillReminder(billId: String) {
    updateCurrentPersona { p ->
      p.copy(
        bills = p.bills.map {
          if (it.id == billId) it.copy(reminderEnabled = !it.reminderEnabled) else it
        }
      )
    }
    showMessage("Pengingat tagihan diperbarui")
  }

  fun addRecurringBill(
    name: String,
    provider: String,
    category: BillCategory,
    customerNumber: String,
    amount: Long,
    dueDate: String,
  ) {
    val newBill = HouseholdBill(
      id = "bill_${UUID.randomUUID().toString().take(6)}",
      name = name.trim(),
      provider = provider.trim().ifEmpty { category.label },
      category = category,
      customerNumber = customerNumber.trim(),
      amount = amount,
      dueDate = dueDate.trim().ifEmpty { "25 Des 2026" },
      status = BillStatus.BELUM_DIBAYAR,
      reminderEnabled = true,
    )
    updateCurrentPersona { p ->
      p.copy(bills = listOf(newBill) + p.bills)
    }
    popOverlay()
    showMessage("Tagihan rutin \"${newBill.name}\" ditambahkan")
  }

  fun executeQuickAction(
    type: QuickActionType,
    destination: String,
    amount: Long,
    note: String,
  ): TransactionReceipt {
    val receipt = TransactionReceipt(
      id = "qa_${UUID.randomUUID().toString().take(8)}",
      title = "${type.title} — ${if (note.isNotBlank()) note else destination}",
      category = type.title,
      amount = amount,
      dateTime = "19 Des 2026 • Simulasi",
      destination = destination.ifBlank { type.title },
      referenceNumber = "BAL-${System.currentTimeMillis().toString().takeLast(8)}",
    )
    updateCurrentPersona { p ->
      val primary = p.accounts.firstOrNull { it.isPrimary }
      val updatedAccounts = p.accounts.map {
        if (it.id == primary?.id) it.copy(balance = (it.balance - amount).coerceAtLeast(0L))
        else it
      }
      val newPoints = p.balePoints + 30
      p.copy(
        accounts = updatedAccounts,
        balePoints = newPoints,
        membershipTier = tierForPoints(newPoints, p.membershipTier),
        receipts = listOf(receipt) + p.receipts,
      )
    }
    return receipt
  }

  fun createGoal(
    title: String,
    category: GoalCategory,
    targetAmount: Long,
    currentAmount: Long,
    targetDate: String,
    remainingMonths: Int,
    productId: String,
    productName: String,
    autoDebit: Boolean,
  ) {
    val newGoal = FinancialGoal(
      id = "goal_${UUID.randomUUID().toString().take(6)}",
      title = title.trim().ifEmpty { category.label },
      category = category,
      targetAmount = targetAmount.coerceAtLeast(100_000L),
      currentAmount = currentAmount.coerceIn(0L, targetAmount.coerceAtLeast(100_000L)),
      targetDate = targetDate,
      remainingMonths = remainingMonths.coerceAtLeast(1),
      linkedProductId = productId,
      linkedProductName = productName,
      autoDebitEnabled = autoDebit,
      status = if (currentAmount >= targetAmount) GoalStatus.SELESAI else GoalStatus.AKTIF,
      contributions = if (currentAmount > 0L) {
        listOf(GoalContribution("init_${System.currentTimeMillis()}", "19 Des 2026", currentAmount, "Saldo awal tercatat (simulasi)"))
      } else emptyList(),
    )
    updateCurrentPersona { p ->
      p.copy(
        goals = listOf(newGoal) + p.goals,
        balePoints = p.balePoints + 100,
        membershipTier = tierForPoints(p.balePoints + 100, p.membershipTier),
      )
    }
    popOverlay()
    showMessage("Target \"${newGoal.title}\" berhasil dibuat (+100 balé Poin simulasi)")
  }

  fun addGoalContribution(goalId: String, amount: Long, note: String) {
    val safeAmount = amount.coerceAtLeast(0L)
    if (safeAmount == 0L) return
    val contribution = GoalContribution(
      id = "cnt_${UUID.randomUUID().toString().take(6)}",
      date = "19 Des 2026",
      amount = safeAmount,
      note = note.ifBlank { "Setoran tambahan (simulasi)" },
    )
    updateCurrentPersona { p ->
      val updatedGoals = p.goals.map { g ->
        if (g.id == goalId) {
          val newAmt = (g.currentAmount + safeAmount)
          val newStatus = if (newAmt >= g.targetAmount) GoalStatus.SELESAI else g.status
          g.copy(
            currentAmount = newAmt,
            status = newStatus,
            contributions = listOf(contribution) + g.contributions,
          )
        } else g
      }
      val goalName = p.goals.firstOrNull { it.id == goalId }?.title ?: "Target"
      val receipt = TransactionReceipt(
        id = "rcp_${UUID.randomUUID().toString().take(8)}",
        title = "Setoran $goalName",
        category = "Tabungan Tujuan",
        amount = safeAmount,
        dateTime = "19 Des 2026 • Simulasi",
        destination = goalName,
        referenceNumber = "BAL-${System.currentTimeMillis().toString().takeLast(8)}",
      )
      val primary = p.accounts.firstOrNull { it.isPrimary }
      val updatedAccounts = p.accounts.map {
        if (it.id == primary?.id) it.copy(balance = (it.balance - safeAmount).coerceAtLeast(0L))
        else it
      }
      val newPoints = p.balePoints + 60
      p.copy(
        goals = updatedGoals,
        accounts = updatedAccounts,
        balePoints = newPoints,
        membershipTier = tierForPoints(newPoints, p.membershipTier),
        receipts = listOf(receipt) + p.receipts,
      )
    }
    showMessage("Setoran simulasi berhasil ditambahkan (+60 balé Poin)")
  }

  fun updateGoalStatus(goalId: String, status: GoalStatus) {
    updateCurrentPersona { p ->
      p.copy(
        goals = p.goals.map { if (it.id == goalId) it.copy(status = status) else it }
      )
    }
    showMessage("Status target diubah menjadi ${status.label}")
  }

  fun updateGoalTarget(goalId: String, newTitle: String, newTarget: Long, autoDebit: Boolean) {
    updateCurrentPersona { p ->
      p.copy(
        goals = p.goals.map {
          if (it.id == goalId) {
            it.copy(
              title = newTitle.trim().ifEmpty { it.title },
              targetAmount = newTarget.coerceAtLeast(100_000L),
              autoDebitEnabled = autoDebit,
            )
          } else it
        }
      )
    }
    showMessage("Perubahan target berhasil disimpan")
  }

  fun redeemReward(reward: RewardItem): Boolean {
    val p = _uiState.value.currentPersona
    val tierEligible = p.membershipTier.ordinal >= reward.minTier.ordinal
    if (!tierEligible) {
      showMessage("Reward ini khusus level ${reward.minTier.title} ke atas")
      return false
    }
    if (p.balePoints < reward.pointsCost) {
      showMessage("balé Poin belum mencukupi (simulasi)")
      return false
    }
    val record = RedemptionRecord(
      id = "rdm_${UUID.randomUUID().toString().take(6)}",
      rewardTitle = reward.title,
      pointsUsed = reward.pointsCost,
      date = "19 Des 2026",
      voucherCode = "BALE-${reward.category.take(3).uppercase()}-${(1000..9999).random()}",
    )
    updateCurrentPersona { persona ->
      persona.copy(
        balePoints = persona.balePoints - reward.pointsCost,
        redemptions = listOf(record) + persona.redemptions,
      )
    }
    showMessage("Voucher ${record.voucherCode} berhasil ditukar (simulasi)")
    return true
  }

  fun setDemoTierOverride(tier: MembershipTier) {
    val targetPoints = when (tier) {
      MembershipTier.BRONZE -> 920
      MembershipTier.SILVER -> 2480
      MembershipTier.GOLD -> 4850
    }
    updateCurrentPersona { p ->
      p.copy(membershipTier = tier, balePoints = targetPoints)
    }
    showMessage("Mode demo: Level membership diubah ke ${tier.title}")
  }

  fun markAllNotificationsRead() {
    updateCurrentPersona { p ->
      p.copy(notifications = p.notifications.map { it.copy(isRead = true) })
    }
  }

  fun simulateDownloadReceipt(label: String) {
    showMessage("Bukti simulasi \"$label\" siap disimpan (demo)")
  }

  fun showMessage(msg: String) {
    _uiState.update { it.copy(snackbarMessage = msg) }
  }

  fun consumeMessage() {
    _uiState.update { it.copy(snackbarMessage = null) }
  }

  private fun updateCurrentPersona(transform: (PersonaState) -> PersonaState) {
    _uiState.update { state ->
      val current = state.personas.getValue(state.activePersonaId)
      state.copy(personas = state.personas + (state.activePersonaId to transform(current)))
    }
  }

  private fun tierForPoints(points: Int, current: MembershipTier): MembershipTier {
    val calculated = when {
      points >= MembershipTier.GOLD.minPointsIllustrative -> MembershipTier.GOLD
      points >= MembershipTier.SILVER.minPointsIllustrative -> MembershipTier.SILVER
      else -> MembershipTier.BRONZE
    }
    return if (calculated.ordinal > current.ordinal) calculated else current
  }

  private fun recommendedModulesForAnswers(answers: OnboardingAnswers): List<DashboardModuleType> {
    return when {
      answers.housingSituation.contains("cicilan KPR", ignoreCase = true) ||
        answers.btnRelationship.contains("KPR", ignoreCase = true) ||
        answers.priorities.any { it.contains("keluarga", ignoreCase = true) || it.contains("cicilan", ignoreCase = true) } ->
        listOf(
          DashboardModuleType.KPR_SAYA,
          DashboardModuleType.PENGELUARAN_RUMAH_TANGGA,
          DashboardModuleType.TARGET_KEUANGAN_KELUARGA,
        )

      answers.priorities.any { it.contains("investasi", ignoreCase = true) } &&
        !answers.housingSituation.contains("rumah pertama", ignoreCase = true) ->
        listOf(
          DashboardModuleType.RINGKASAN_KEUANGAN,
          DashboardModuleType.TABUNGAN_DAN_INVESTASI,
          DashboardModuleType.BENEFIT_KHUSUS,
        )

      else ->
        listOf(
          DashboardModuleType.TARGET_DANA_RUMAH,
          DashboardModuleType.SIMULASI_KPR,
          DashboardModuleType.RENCANA_MENABUNG_OTOMATIS,
        )
    }
  }
}
