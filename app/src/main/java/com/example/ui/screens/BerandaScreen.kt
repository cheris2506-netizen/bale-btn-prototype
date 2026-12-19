package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BaleTab
import com.example.data.BillCategory
import com.example.data.BillStatus
import com.example.data.DashboardModuleType
import com.example.data.HouseholdBill
import com.example.data.MockData
import com.example.data.PersonaState
import com.example.data.QuickActionType
import com.example.data.formatCompactRupiah
import com.example.data.formatRupiah
import com.example.ui.components.AccountSummaryCard
import com.example.ui.components.BaleProgressBar
import com.example.ui.components.InfoPill
import com.example.ui.components.QuickActionsRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.SimulationBadge
import com.example.ui.components.tierColors
import com.example.ui.theme.BaleBorder
import com.example.ui.theme.BaleDanger
import com.example.ui.theme.BaleDangerSoft
import com.example.ui.theme.BaleDivider
import com.example.ui.theme.BaleSuccess
import com.example.ui.theme.BaleSuccessSoft
import com.example.ui.theme.BaleSurface
import com.example.ui.theme.BaleTextPrimary
import com.example.ui.theme.BaleTextSecondary
import com.example.ui.theme.BaleWarning
import com.example.ui.theme.BaleWarningSoft
import com.example.ui.theme.BtnBlue
import com.example.ui.theme.BtnDeepNavy
import com.example.ui.theme.BtnIceBlue
import com.example.ui.theme.BtnLightBlue
import com.example.ui.theme.BtnRed
import com.example.ui.theme.BtnRedSoft
import com.example.ui.theme.BtnSecondaryBlue
import com.example.ui.theme.TierGold

@Composable
fun BerandaScreen(
  persona: PersonaState,
  hideBalance: Boolean,
  onToggleBalance: () -> Unit,
  onAccountClick: () -> Unit,
  onQuickAction: (QuickActionType) -> Unit,
  onBillClick: (String) -> Unit,
  onAddBillClick: () -> Unit,
  onReceiptsClick: () -> Unit,
  onAllFeaturesClick: () -> Unit,
  onCustomizeModulesClick: () -> Unit,
  onNavigateTab: (BaleTab) -> Unit,
  onOpenGoal: (String) -> Unit,
  onOpenSimulator: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onOpenMembership: () -> Unit,
  onOpenInsight: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val primaryAccount = persona.accounts.firstOrNull { it.isPrimary } ?: persona.accounts.first()

  LazyColumn(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    // 1. Account Summary Card (BTN Batara)
    item {
      AccountSummaryCard(
        account = primaryAccount,
        hideBalance = hideBalance,
        onToggleHide = onToggleBalance,
        onCardClick = onAccountClick,
        onViewAllClick = onAccountClick,
      )
    }

    // 2. Quick Actions (Transfer, QRIS, Bayar, Top Up)
    item {
      QuickActionsRow(onActionClick = onQuickAction)
    }

    // 3. Dedicated Household Payments Hub ("Kebutuhan Rumah")
    item {
      HouseholdPaymentsCard(
        bills = persona.bills,
        onBillClick = onBillClick,
        onAddBillClick = onAddBillClick,
        onHistoryClick = onReceiptsClick,
      )
    }

    // 4. Complete Feature Directory Preview ("Semua Fitur")
    item {
      AllFeaturesPreviewCard(
        onAllFeaturesClick = onAllFeaturesClick,
        onQuickAction = onQuickAction,
        onOpenSimulator = onOpenSimulator,
        onOpenMembership = onOpenMembership,
        onNavigateTab = onNavigateTab,
      )
    }

    // 5. Three Personalized & Customizable Dashboard Modules (#PartnerBalé)
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "Pilihan untuk ${persona.userName}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = BaleTextPrimary,
              )
              Spacer(modifier = Modifier.width(6.dp))
              InfoPill(text = "#PartnerBalé", color = BtnBlue, bgColor = BtnLightBlue)
            }
            Text(
              text = "${persona.enabledModules.size} modul personal sesuai kebutuhanmu",
              style = MaterialTheme.typography.bodySmall,
              color = BaleTextSecondary,
            )
          }
          Surface(
            modifier = Modifier
              .clip(RoundedCornerShape(999.dp))
              .clickable(onClick = onCustomizeModulesClick)
              .testTag("customize_dashboard_button"),
            shape = RoundedCornerShape(999.dp),
            color = BaleSurface,
            border = BorderStroke(1.dp, BtnBlue.copy(alpha = 0.35f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = "Atur Dashboard",
                tint = BtnBlue,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = "Atur Dashboard",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = BtnBlue,
              )
            }
          }
        }

        persona.enabledModules.forEach { module ->
          PersonalizedModuleCard(
            module = module,
            persona = persona,
            onOpenGoal = onOpenGoal,
            onOpenSimulator = onOpenSimulator,
            onOpenProduct = onOpenProduct,
            onOpenMembership = onOpenMembership,
            onOpenInsight = onOpenInsight,
            onNavigateTab = onNavigateTab,
            onOpenBills = { persona.bills.firstOrNull()?.let { onBillClick(it.id) } },
          )
        }
      }
    }

    // 6. Unobtrusive Contextual Promo Section
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(title = "Rekomendasi untukmu")
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          persona.promos.forEach { promo ->
            Card(
              modifier = Modifier
                .width(275.dp)
                .clickable {
                  when (promo.targetAction) {
                    "OPEN_RUMAH" -> onNavigateTab(BaleTab.RUMAH)
                    "OPEN_GOALS" -> onNavigateTab(BaleTab.GOALS)
                    "OPEN_SIMULATOR" -> onOpenSimulator()
                    "OPEN_MEMBERSHIP" -> onOpenMembership()
                    else -> onAllFeaturesClick()
                  }
                },
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = BaleSurface),
              border = BorderStroke(1.dp, BaleBorder),
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  InfoPill(text = promo.badge, color = BtnBlue, bgColor = BtnLightBlue)
                  Text("Simulasi", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = promo.title,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = BtnDeepNavy,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = promo.subtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = BaleTextSecondary,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HouseholdPaymentsCard(
  bills: List<HouseholdBill>,
  onBillClick: (String) -> Unit,
  onAddBillClick: () -> Unit,
  onHistoryClick: () -> Unit,
) {
  val unpaidBills = bills.filter { it.status != BillStatus.LUNAS }
  val totalUnpaid = unpaidBills.sumOf { it.amount }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("kebutuhan_rumah_card"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = BaleSurface),
    border = BorderStroke(1.dp, BaleBorder),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Kebutuhan Rumah",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = BtnDeepNavy,
          )
          Text(
            text = if (unpaidBills.isNotEmpty()) "${unpaidBills.size} tagihan • ${formatRupiah(totalUnpaid)}"
            else "Semua tagihan bulan ini lunas",
            style = MaterialTheme.typography.bodySmall,
            color = if (unpaidBills.isNotEmpty()) BtnRed else BaleSuccess,
          )
        }
        SimulationBadge(label = "Simulasi")
      }

      Spacer(modifier = Modifier.height(12.dp))

      bills.take(4).forEachIndexed { idx, bill ->
        val (icon, iconColor, iconBg) = billIconStyle(bill.category)
        val (statusText, statusColor, statusBg) = when (bill.status) {
          BillStatus.LUNAS -> Triple("Lunas", BaleSuccess, BaleSuccessSoft)
          BillStatus.SEGERA_JATUH_TEMPO -> Triple("Segera", BaleDanger, BaleDangerSoft)
          BillStatus.BELUM_DIBAYAR -> Triple("Belum Bayar", BaleWarning, BaleWarningSoft)
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onBillClick(bill.id) }
            .padding(vertical = 8.dp, horizontal = 2.dp)
            .testTag("bill_item_${bill.id}"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(12.dp),
            color = iconBg,
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(imageVector = icon, contentDescription = bill.category.label, tint = iconColor, modifier = Modifier.size(20.dp))
            }
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(bill.name, style = MaterialTheme.typography.titleSmall, color = BaleTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("Jatuh tempo ${bill.dueDate}", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
          }
          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = formatRupiah(bill.amount),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = BaleTextPrimary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            InfoPill(text = statusText, color = statusColor, bgColor = statusBg)
          }
        }
        if (idx < bills.take(4).lastIndex) {
          HorizontalDivider(color = BaleDivider, thickness = 1.dp)
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onAddBillClick,
          modifier = Modifier
            .weight(1f)
            .height(42.dp)
            .testTag("add_recurring_bill_button"),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, BtnBlue.copy(alpha = 0.4f)),
          contentPadding = PaddingValues(horizontal = 8.dp),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, tint = BtnBlue, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Tambah Tagihan", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BtnBlue)
        }
        OutlinedButton(
          onClick = onHistoryClick,
          modifier = Modifier
            .weight(1f)
            .height(42.dp),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, BaleBorder),
          contentPadding = PaddingValues(horizontal = 8.dp),
        ) {
          Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = BaleTextPrimary, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Riwayat Bayar", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BaleTextPrimary)
        }
      }
    }
  }
}

fun billIconStyle(category: BillCategory): Triple<ImageVector, Color, Color> = when (category) {
  BillCategory.PLN -> Triple(Icons.Rounded.Bolt, BaleWarning, BaleWarningSoft)
  BillCategory.PDAM -> Triple(Icons.Rounded.WaterDrop, BtnSecondaryBlue, BtnLightBlue)
  BillCategory.INTERNET -> Triple(Icons.Rounded.Wifi, BtnBlue, BtnLightBlue)
  BillCategory.BPJS -> Triple(Icons.Rounded.HealthAndSafety, BaleSuccess, BaleSuccessSoft)
  BillCategory.PBB -> Triple(Icons.Rounded.HomeWork, BtnRed, BtnRedSoft)
  BillCategory.PULSA -> Triple(Icons.Rounded.PhoneAndroid, BtnBlue, BtnIceBlue)
  BillCategory.LAINNYA -> Triple(Icons.Rounded.ReceiptLong, BaleTextSecondary, BtnLightBlue)
}

@Composable
private fun AllFeaturesPreviewCard(
  onAllFeaturesClick: () -> Unit,
  onQuickAction: (QuickActionType) -> Unit,
  onOpenSimulator: () -> Unit,
  onOpenMembership: () -> Unit,
  onNavigateTab: (BaleTab) -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = BaleSurface),
    border = BorderStroke(1.dp, BaleBorder),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      SectionHeader(
        title = "Semua Fitur",
        actionLabel = "Lihat Semua",
        onActionClick = onAllFeaturesClick,
      )
      Spacer(modifier = Modifier.height(10.dp))
      val tiles = listOf(
        Triple("balé Properti", Icons.Rounded.HomeWork) { onNavigateTab(BaleTab.RUMAH) },
        Triple("Simulasi KPR", Icons.Rounded.Calculate) { onOpenSimulator() },
        Triple("Goals", Icons.Rounded.Savings) { onNavigateTab(BaleTab.GOALS) },
        Triple("balé Poin", Icons.Rounded.Stars) { onOpenMembership() },
        Triple("Transfer", Icons.Rounded.AccountBalance) { onQuickAction(QuickActionType.TRANSFER) },
        Triple("Lihat Semua", Icons.Rounded.GridView) { onAllFeaturesClick() },
      )
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        tiles.chunked(3).forEach { rowItems ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowItems.forEach { (label, icon, action) ->
              Surface(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable(onClick = action),
                shape = RoundedCornerShape(12.dp),
                color = BtnLightBlue.copy(alpha = 0.65f),
              ) {
                Column(
                  modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Icon(icon, contentDescription = label, tint = BtnBlue, modifier = Modifier.size(21.dp))
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = BtnDeepNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PersonalizedModuleCard(
  module: DashboardModuleType,
  persona: PersonaState,
  onOpenGoal: (String) -> Unit,
  onOpenSimulator: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onOpenMembership: () -> Unit,
  onOpenInsight: () -> Unit,
  onNavigateTab: (BaleTab) -> Unit,
  onOpenBills: () -> Unit,
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("module_card_${module.name.lowercase()}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = BaleSurface),
    border = BorderStroke(1.dp, BaleBorder),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      when (module) {
        // ==================== LINDA MODULES ====================
        DashboardModuleType.TARGET_DANA_RUMAH -> {
          val dpGoal = persona.goals.firstOrNull { it.title.contains("DP", true) || it.title.contains("Rumah", true) }
            ?: persona.goals.firstOrNull()
          ModuleHeader(
            icon = Icons.Rounded.Home,
            iconTint = BtnBlue,
            iconBg = BtnLightBlue,
            title = module.title,
            tag = "Prioritas Utama",
          )
          Spacer(modifier = Modifier.height(10.dp))
          if (dpGoal != null) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Column {
                Text("Terkumpul", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
                Text(formatRupiah(dpGoal.currentAmount), style = MaterialTheme.typography.titleLarge, color = BtnDeepNavy)
              }
              Column(horizontalAlignment = Alignment.End) {
                Text("Target DP", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
                Text(formatRupiah(dpGoal.targetAmount), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BaleTextPrimary)
              }
            }
            Spacer(modifier = Modifier.height(8.dp))
            BaleProgressBar(progress = dpGoal.progress, heightDp = 10, color = BtnBlue)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Sisa ${formatRupiah(dpGoal.remainingAmount)}", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
              Text("${(dpGoal.progress * 100).toInt()}% • ${formatCompactRupiah(dpGoal.suggestedMonthly)}/bln", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BaleSuccess)
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
          ModulePrimaryButton(module.ctaLabel) {
            if (dpGoal != null) onOpenGoal(dpGoal.id) else onNavigateTab(BaleTab.GOALS)
          }
        }

        DashboardModuleType.SIMULASI_KPR -> {
          ModuleHeader(
            icon = Icons.Rounded.Calculate,
            iconTint = BtnRed,
            iconBg = BtnRedSoft,
            title = module.title,
            tag = "Indikatif",
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(BtnLightBlue.copy(alpha = 0.7f))
              .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text("Harga Properti", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
              Text("Rp780 jt", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BaleTextPrimary)
            }
            Column {
              Text("Estimasi DP (15%)", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
              Text("Rp117 jt", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BaleTextPrimary)
            }
            Column(horizontalAlignment = Alignment.End) {
              Text("Cicilan / bln", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
              Text("Rp5,8 jt", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnBlue)
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Estimasi awal tenor 15 tahun. Bukan penawaran kredit mengikat.",
            style = MaterialTheme.typography.bodySmall,
            color = BaleTextSecondary,
          )
          Spacer(modifier = Modifier.height(12.dp))
          ModulePrimaryButton(module.ctaLabel, onClick = onOpenSimulator)
        }

        DashboardModuleType.RENCANA_MENABUNG_OTOMATIS -> {
          ModuleHeader(
            icon = Icons.Rounded.Schedule,
            iconTint = BaleSuccess,
            iconBg = BaleSuccessSoft,
            title = module.title,
            tag = "SiMuda RumahKu",
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Setoran Terjadwal Disarankan", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
              Text("Rp3.000.000 / bulan", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BaleTextPrimary)
              Text("Setiap tanggal 1 • Ditolak/ubah kapan saja", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
            }
            InfoPill(text = "Aktif", color = BaleSuccess, bgColor = BaleSuccessSoft)
          }
          Spacer(modifier = Modifier.height(12.dp))
          ModulePrimaryButton(module.ctaLabel) { onOpenProduct("simuda_rumahku") }
        }

        // ==================== ANTON & ANNA MODULES ====================
        DashboardModuleType.KPR_SAYA -> {
          val kpr = persona.kprSummary
          ModuleHeader(
            icon = Icons.Rounded.HomeWork,
            iconTint = BtnBlue,
            iconBg = BtnLightBlue,
            title = module.title,
            tag = kpr?.paymentStatus ?: "Rumah",
          )
          Spacer(modifier = Modifier.height(10.dp))
          if (kpr != null) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Column {
                Text("Cicilan Bulanan", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
                Text(formatRupiah(kpr.monthlyInstallment), style = MaterialTheme.typography.titleLarge, color = BtnDeepNavy)
              }
              Column(horizontalAlignment = Alignment.End) {
                Text("Jatuh Tempo", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
                Text(kpr.nextDueDate, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnRed)
              }
            }
            Spacer(modifier = Modifier.height(8.dp))
            BaleProgressBar(progress = kpr.repaymentProgress, heightDp = 8, color = BaleSuccess, trackColor = BaleSuccessSoft)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Sisa Pokok ${formatCompactRupiah(kpr.remainingBalance)}", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
              Text("${String.format("%.1f", kpr.repaymentProgress * 100)}% terbayar", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BaleSuccess)
            }
          } else {
            Text(
              text = "Belum ada KPR BTN aktif. Mulai persiapan kepemilikan rumah atau simulasi cicilan.",
              style = MaterialTheme.typography.bodyMedium,
              color = BaleTextSecondary,
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
          ModulePrimaryButton(module.ctaLabel) { onNavigateTab(BaleTab.RUMAH) }
        }

        DashboardModuleType.PENGELUARAN_RUMAH_TANGGA -> {
          val unpaid = persona.bills.filter { it.status != BillStatus.LUNAS }
          val totalMonthly = persona.bills.sumOf { it.amount }
          ModuleHeader(
            icon = Icons.Rounded.ReceiptLong,
            iconTint = BaleWarning,
            iconBg = BaleWarningSoft,
            title = module.title,
            tag = "${unpaid.size} Belum Lunas",
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
              Text("Total Tagihan Rutin", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
              Text(formatRupiah(totalMonthly), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BaleTextPrimary)
            }
            Column(horizontalAlignment = Alignment.End) {
              Text("Pengingat Terdekat", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
              Text(unpaid.firstOrNull()?.dueDate ?: "Tidak ada", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnRed)
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Listrik, Air, Internet, BPJS, dan PBB tercatat rapi dalam satu tempat.",
            style = MaterialTheme.typography.bodySmall,
            color = BaleTextSecondary,
          )
          Spacer(modifier = Modifier.height(12.dp))
          ModulePrimaryButton(module.ctaLabel, onClick = onOpenBills)
        }

        DashboardModuleType.TARGET_KEUANGAN_KELUARGA -> {
          ModuleHeader(
            icon = Icons.Rounded.FamilyRestroom,
            iconTint = BtnSecondaryBlue,
            iconBg = BtnLightBlue,
            title = module.title,
            tag = "${persona.goals.size} Target Aktif",
          )
          Spacer(modifier = Modifier.height(10.dp))
          persona.goals.take(3).forEach { goal ->
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(goal.title, style = MaterialTheme.typography.labelLarge, color = BaleTextPrimary)
                Text("${(goal.progress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BtnBlue)
              }
              Spacer(modifier = Modifier.height(3.dp))
              BaleProgressBar(progress = goal.progress, heightDp = 6)
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
          ModulePrimaryButton(module.ctaLabel) { onNavigateTab(BaleTab.GOALS) }
        }

        // ==================== SALMA MODULES ====================
        DashboardModuleType.RINGKASAN_KEUANGAN -> {
          val net = persona.monthlyIncome - persona.monthlyExpense
          ModuleHeader(
            icon = Icons.Rounded.TrendingUp,
            iconTint = BtnBlue,
            iconBg = BtnLightBlue,
            title = module.title,
            tag = "Rekening BTN",
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Pemasukan (BTN)", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
              Text(formatCompactRupiah(persona.monthlyIncome), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BaleSuccess)
              Spacer(modifier = Modifier.height(6.dp))
              Text("Pengeluaran (BTN)", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
              Text(formatCompactRupiah(persona.monthlyExpense), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BtnRed)
            }
            // Mini comparative bar chart
            val maxVal = maxOf(persona.monthlyIncome, persona.monthlyExpense, 1L).toFloat()
            val incRatio = (persona.monthlyIncome / maxVal).coerceIn(0.15f, 1f)
            val expRatio = (persona.monthlyExpense / maxVal).coerceIn(0.15f, 1f)
            Canvas(
              modifier = Modifier
                .width(96.dp)
                .height(68.dp),
            ) {
              val bw = size.width * 0.34f
              val incH = size.height * incRatio
              val expH = size.height * expRatio
              drawRoundRect(
                color = BaleSuccess,
                topLeft = Offset(size.width * 0.1f, size.height - incH),
                size = Size(bw, incH),
                cornerRadius = CornerRadius(10f, 10f),
              )
              drawRoundRect(
                color = BtnRed,
                topLeft = Offset(size.width * 0.56f, size.height - expH),
                size = Size(bw, expH),
                cornerRadius = CornerRadius(10f, 10f),
              )
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Selisih ${formatRupiah(net, showPlus = true)} • Hanya mencakup data rekening BTN (tidak terhubung bank lain).",
            style = MaterialTheme.typography.bodySmall,
            color = BaleTextSecondary,
          )
          Spacer(modifier = Modifier.height(12.dp))
          ModulePrimaryButton(module.ctaLabel, onClick = onOpenInsight)
        }

        DashboardModuleType.TABUNGAN_DAN_INVESTASI -> {
          ModuleHeader(
            icon = Icons.Rounded.Savings,
            iconTint = BaleSuccess,
            iconBg = BaleSuccessSoft,
            title = module.title,
            tag = "Growth BTN",
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Tambahkan nilai lebih untuk dana di BTN tanpa perlu memindahkan bank utama.",
            style = MaterialTheme.typography.bodySmall,
            color = BaleTextSecondary,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            MockData.btnSavingsProducts.filter { it.id != "btn_batara" }.forEach { product ->
              Surface(
                modifier = Modifier
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onOpenProduct(product.id) },
                shape = RoundedCornerShape(12.dp),
                color = BtnLightBlue,
                border = BorderStroke(1.dp, BtnBlue.copy(alpha = 0.2f)),
              ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                  Text(product.name, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
                  Text(product.badge, style = MaterialTheme.typography.labelSmall, color = BtnBlue)
                }
              }
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
          ModulePrimaryButton(module.ctaLabel) { onNavigateTab(BaleTab.GOALS) }
        }

        DashboardModuleType.BENEFIT_KHUSUS -> {
          val (fg, bg) = tierColors(persona.membershipTier)
          ModuleHeader(
            icon = Icons.Rounded.WorkspacePremium,
            iconTint = fg,
            iconBg = bg,
            title = module.title,
            tag = persona.membershipTier.badgeLabel,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(bg)
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text("Saldo balé Poin", style = MaterialTheme.typography.labelSmall, color = fg)
              Text("${persona.balePoints} Poin", style = MaterialTheme.typography.titleLarge, color = BtnDeepNavy)
            }
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = TierGold, modifier = Modifier.size(28.dp))
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Tukarkan poin dengan voucher rumah tangga, edukasi properti, dan mitra pilihan (simulasi).",
            style = MaterialTheme.typography.bodySmall,
            color = BaleTextSecondary,
          )
          Spacer(modifier = Modifier.height(12.dp))
          ModulePrimaryButton(module.ctaLabel, onClick = onOpenMembership)
        }
      }
    }
  }
}

@Composable
private fun ModuleHeader(
  icon: ImageVector,
  iconTint: Color,
  iconBg: Color,
  title: String,
  tag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      Surface(
        modifier = Modifier.size(34.dp),
        shape = RoundedCornerShape(10.dp),
        color = iconBg,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
        }
      }
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = BtnDeepNavy,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    InfoPill(text = tag, color = iconTint, bgColor = iconBg)
  }
}

@Composable
private fun ModulePrimaryButton(
  label: String,
  onClick: () -> Unit,
) {
  Button(
    onClick = onClick,
    modifier = Modifier
      .fillMaxWidth()
      .height(44.dp),
    shape = RoundedCornerShape(12.dp),
    colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
      color = Color.White,
    )
    Spacer(modifier = Modifier.width(4.dp))
    Icon(
      imageVector = Icons.Rounded.ChevronRight,
      contentDescription = null,
      tint = Color.White,
      modifier = Modifier.size(18.dp),
    )
  }
}
