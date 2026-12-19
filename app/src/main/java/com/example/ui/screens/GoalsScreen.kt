package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FinancialGoal
import com.example.data.GoalCategory
import com.example.data.GoalStatus
import com.example.data.MockData
import com.example.data.PersonaState
import com.example.data.formatCompactRupiah
import com.example.data.formatRupiah
import com.example.ui.components.BaleProgressBar
import com.example.ui.components.InfoPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.SimulationBadge
import com.example.ui.theme.BaleBorder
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
import com.example.ui.theme.BtnLightBlue
import com.example.ui.theme.BtnRed
import com.example.ui.theme.BtnRedSoft

@Composable
fun GoalsScreen(
  persona: PersonaState,
  onCreateGoal: () -> Unit,
  onOpenGoal: (String) -> Unit,
  onOpenProduct: (String) -> Unit,
  onOpenInsightDetail: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val totalAllocated = persona.goals.sumOf { it.currentAmount }
  val totalTarget = persona.goals.sumOf { it.targetAmount }.coerceAtLeast(1L)
  val monthlyCommitment = persona.goals.filter { it.status == GoalStatus.AKTIF }.sumOf { it.suggestedMonthly }
  val overallProgress = (totalAllocated.toFloat() / totalTarget.toFloat()).coerceIn(0f, 1f)
  var showExpenseBreakdown by remember { mutableStateOf(true) }

  LazyColumn(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // A. Goals Overview Banner ("Perjalanan Finansialmu")
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(Brush.linearGradient(listOf(BtnBlue, BtnDeepNavy)))
            .padding(18.dp),
        ) {
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Perjalanan Finansialmu", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
              SimulationBadge(label = "Data Simulasi", onDark = true)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text("Total Dana Dialokasikan ke Tujuan", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
            Text(
              text = formatRupiah(totalAllocated),
              style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
            )
            Spacer(modifier = Modifier.height(10.dp))
            BaleProgressBar(
              progress = overallProgress,
              heightDp = 8,
              color = Color.White,
              trackColor = Color.White.copy(alpha = 0.24f),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Column {
                Text("Target Aktif", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                Text("${persona.goals.size} Goals", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
              }
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Penyelesaian", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                Text("${(overallProgress * 100).toInt()}%", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
              }
              Column(horizontalAlignment = Alignment.End) {
                Text("Rekomendasi / Bln", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                Text(formatCompactRupiah(monthlyCommitment), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
              }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
              onClick = onCreateGoal,
              modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .testTag("create_goal_button"),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            ) {
              Icon(Icons.Rounded.Add, contentDescription = null, tint = BtnBlue, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Buat Target Baru", color = BtnBlue, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
          }
        }
      }
    }

    // B. Active Financial Goal Cards
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(title = "Target Keuangan Aktif")
        persona.goals.forEach { goal ->
          GoalCardItem(goal = goal, onClick = { onOpenGoal(goal.id) })
        }
      }
    }

    // C. Financial Insight Recap (adapted structurally from wondr Insight tab)
    item {
      val netCashFlow = persona.monthlyIncome - persona.monthlyExpense
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("financial_insight_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BaleSurface),
        border = BorderStroke(1.dp, BaleBorder),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          SectionHeader(
            title = "Rekap Keuanganmu",
            actionLabel = "Selengkapnya",
            onActionClick = onOpenInsightDetail,
          )
          Text(
            text = "Periode 1 Des 2026 - 19 Des 2026 • Rekening BTN (Simulasi)",
            style = MaterialTheme.typography.bodySmall,
            color = BaleTextSecondary,
          )
          Spacer(modifier = Modifier.height(14.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(BaleSuccess))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Pemasukan", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
              }
              Text(formatRupiah(persona.monthlyIncome), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BaleTextPrimary)
            }
            Box(modifier = Modifier.width(1.dp).height(34.dp).background(BaleDivider))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(BtnRed))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Pengeluaran", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
              }
              Text(formatRupiah(persona.monthlyExpense), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BaleTextPrimary)
            }
          }

          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Selisih ${formatRupiah(netCashFlow, showPlus = true)}",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (netCashFlow >= 0) BaleSuccess else BtnRed,
            modifier = Modifier.align(Alignment.CenterHorizontally),
          )

          Spacer(modifier = Modifier.height(12.dp))
          val maxVal = maxOf(persona.monthlyIncome, persona.monthlyExpense, 1L).toFloat()
          val incRatio = (persona.monthlyIncome / maxVal).coerceIn(0.18f, 1f)
          val expRatio = (persona.monthlyExpense / maxVal).coerceIn(0.18f, 1f)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 36.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Canvas(modifier = Modifier.width(54.dp).height(100.dp)) {
                val h = size.height * incRatio
                drawRoundRect(
                  color = BaleSuccess,
                  topLeft = Offset(0f, size.height - h),
                  size = Size(size.width, h),
                  cornerRadius = CornerRadius(20f, 20f),
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text("Pemasukan", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Canvas(modifier = Modifier.width(54.dp).height(100.dp)) {
                val h = size.height * expRatio
                drawRoundRect(
                  color = BtnRed,
                  topLeft = Offset(0f, size.height - h),
                  size = Size(size.width, h),
                  cornerRadius = CornerRadius(20f, 20f),
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text("Pengeluaran", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
            }
          }

          Spacer(modifier = Modifier.height(14.dp))
          // Toggle pills (wondr Insight pattern adapted to BTN Blue)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            val incBg by animateColorAsState(if (!showExpenseBreakdown) BtnBlue else BtnLightBlue, label = "inc_bg")
            val expBg by animateColorAsState(if (showExpenseBreakdown) BtnBlue else BtnLightBlue, label = "exp_bg")
            Box(
              modifier = Modifier
                .weight(1f)
                .height(38.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(incBg)
                .clickable { showExpenseBreakdown = false },
              contentAlignment = Alignment.Center,
            ) {
              Text("Pemasukan", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = if (!showExpenseBreakdown) Color.White else BtnDeepNavy)
            }
            Box(
              modifier = Modifier
                .weight(1f)
                .height(38.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(expBg)
                .clickable { showExpenseBreakdown = true },
              contentAlignment = Alignment.Center,
            ) {
              Text("Pengeluaran", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = if (showExpenseBreakdown) Color.White else BtnDeepNavy)
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          val shownCats = persona.insights.filter { if (showExpenseBreakdown) !it.isIncome else it.isIncome }
          shownCats.forEachIndexed { idx, cat ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                modifier = Modifier.size(36.dp),
                shape = CircleShape,
                color = if (cat.isIncome) BaleSuccessSoft else BtnLightBlue,
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = if (cat.isIncome) Icons.Rounded.TrendingUp else Icons.Rounded.Savings,
                    contentDescription = null,
                    tint = if (cat.isIncome) BaleSuccess else BtnBlue,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(cat.label, style = MaterialTheme.typography.titleSmall, color = BaleTextPrimary)
                Text(formatRupiah(cat.amount), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = BaleTextSecondary)
              }
              Text(
                text = "${(cat.percentage * 100).toInt()}%",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (cat.isIncome) BaleSuccess else BtnDeepNavy,
              )
            }
            if (idx < shownCats.lastIndex) HorizontalDivider(color = BaleDivider)
          }

          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Catatan: Perhitungan hanya berdasarkan aktivitas simulasi rekening BTN. Angka bersifat ilustratif.",
            style = MaterialTheme.typography.labelSmall,
            color = BaleTextSecondary,
          )
        }
      }
    }

    // D. BTN Savings & Investment Products (inspired by wondr Growth cards)
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(title = "Produk Tabungan & Simpanan BTN")
        MockData.btnSavingsProducts.forEach { product ->
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onOpenProduct(product.id) }
              .testTag("product_card_${product.id}"),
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
                InfoPill(text = product.badge, color = BtnBlue, bgColor = BtnLightBlue)
                if (product.supportsAutoDebit) {
                  InfoPill(text = "Dukung Autodebet", color = BaleSuccess, bgColor = BaleSuccessSoft)
                } else {
                  InfoPill(text = "Cek Ketentuan", color = BaleWarning, bgColor = BaleWarningSoft)
                }
              }
              Spacer(modifier = Modifier.height(8.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(product.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(product.tagline, style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Lihat detail", tint = BtnBlue)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun GoalCardItem(
  goal: FinancialGoal,
  onClick: () -> Unit,
) {
  val icon: ImageVector = when (goal.category) {
    GoalCategory.DP_RUMAH -> Icons.Rounded.Home
    GoalCategory.PENDIDIKAN -> Icons.Rounded.School
    GoalCategory.DANA_DARURAT -> Icons.Rounded.Shield
    GoalCategory.RENOVASI -> Icons.Rounded.Home
    GoalCategory.INVESTASI -> Icons.Rounded.TrendingUp
    GoalCategory.PENSIUN -> Icons.Rounded.AccountBalance
    GoalCategory.KUSTOM -> Icons.Rounded.Savings
  }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("goal_card_${goal.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = BaleSurface),
    border = BorderStroke(1.dp, BaleBorder),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          modifier = Modifier.size(42.dp),
          shape = RoundedCornerShape(12.dp),
          color = BtnLightBlue,
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = BtnBlue, modifier = Modifier.size(21.dp))
          }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(goal.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
          Text("${goal.linkedProductName} • Target ${goal.targetDate}", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
        }
        if (goal.status == GoalStatus.DIJEDA) {
          InfoPill(text = "Dijeda", color = BaleWarning, bgColor = BaleWarningSoft)
        } else {
          Text("${(goal.progress * 100).toInt()}%", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BtnBlue)
        }
      }
      Spacer(modifier = Modifier.height(10.dp))
      BaleProgressBar(
        progress = goal.progress,
        heightDp = 9,
        color = if (goal.progress >= 1f) BaleSuccess else BtnBlue,
        trackColor = BtnLightBlue,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Terkumpul ${formatRupiah(goal.currentAmount)}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = BaleTextPrimary)
        Text("Sisa ${formatCompactRupiah(goal.remainingAmount)}", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = "Estimasi setoran: ${formatRupiah(goal.suggestedMonthly)}/bulan (ilustrasi tanpa bunga/biaya)",
        style = MaterialTheme.typography.labelSmall,
        color = BaleTextSecondary,
      )
    }
  }
}
