package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SupportAgent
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KprSummary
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
import com.example.ui.theme.BtnBlue
import com.example.ui.theme.BtnDeepNavy
import com.example.ui.theme.BtnLightBlue
import com.example.ui.theme.BtnRed
import com.example.ui.theme.BtnRedSoft

@Composable
fun RumahScreen(
  persona: PersonaState,
  onOpenInstallment: (String) -> Unit,
  onOpenSimulator: () -> Unit,
  onOpenProperty: (String) -> Unit,
  onOpenGoal: (String) -> Unit,
  onCreateGoal: () -> Unit,
  onSimulateDownload: (String) -> Unit,
  onContactSupport: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val kpr = persona.kprSummary
  if (persona.hasExistingKpr && kpr != null) {
    ExistingKprRumahView(
      kpr = kpr,
      onOpenInstallment = onOpenInstallment,
      onOpenSimulator = onOpenSimulator,
      onSimulateDownload = onSimulateDownload,
      onContactSupport = onContactSupport,
      modifier = modifier,
    )
  } else {
    AspiringHomeownerRumahView(
      persona = persona,
      onOpenSimulator = onOpenSimulator,
      onOpenProperty = onOpenProperty,
      onOpenGoal = onOpenGoal,
      onCreateGoal = onCreateGoal,
      modifier = modifier,
    )
  }
}

@Composable
private fun ExistingKprRumahView(
  kpr: KprSummary,
  onOpenInstallment: (String) -> Unit,
  onOpenSimulator: () -> Unit,
  onSimulateDownload: (String) -> Unit,
  onContactSupport: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Property & KPR Hero Card (BCA RumahSaya-inspired architecture with BTN identity)
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("kpr_overview_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BaleSurface),
        border = BorderStroke(1.dp, BaleBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      ) {
        Column {
          Box(modifier = Modifier.fillMaxWidth().height(175.dp)) {
            Image(
              painter = painterResource(id = R.drawable.property_house_modern),
              contentDescription = kpr.propertyName,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxWidth().height(175.dp),
            )
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .background(
                  Brush.verticalGradient(
                    colors = listOf(Color.Transparent, BtnDeepNavy.copy(alpha = 0.85f))
                  )
                ),
            )
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              InfoPill(text = kpr.paymentStatus, color = BaleSuccess, bgColor = BaleSuccessSoft)
              SimulationBadge(label = "Data Simulasi", onDark = true)
            }
            Column(
              modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp),
            ) {
              Text(
                text = kpr.propertyName,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
              )
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                  text = kpr.propertyAddress,
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.85f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }

          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text("Sisa Pokok Pinjaman", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
                Text(
                  text = formatRupiah(kpr.remainingBalance),
                  style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                  color = BtnDeepNavy,
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text("Plafon Awal", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
                Text(formatCompactRupiah(kpr.originalLoan), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BaleTextPrimary)
              }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Progres Pelunasan", style = MaterialTheme.typography.labelMedium, color = BaleTextSecondary)
              Text(
                text = "${String.format("%.1f", kpr.repaymentProgress * 100)}% (${formatCompactRupiah(kpr.paidAmount)})",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = BaleSuccess,
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            BaleProgressBar(progress = kpr.repaymentProgress, heightDp = 10, color = BaleSuccess, trackColor = BaleSuccessSoft)

            Spacer(modifier = Modifier.height(14.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(BtnLightBlue)
                .padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text("Angsuran / Bulan", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
                Text(formatRupiah(kpr.monthlyInstallment), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnBlue)
              }
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Jatuh Tempo", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
                Text(kpr.nextDueDate, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnRed)
              }
              Column(horizontalAlignment = Alignment.End) {
                Text("Sisa Tenor", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
                Text("${kpr.remainingTenorYears} Tahun", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
              }
            }
          }
        }
      }
    }

    // Repayment Tracker & History
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BaleSurface),
        border = BorderStroke(1.dp, BaleBorder),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          SectionHeader(title = "Jadwal & Riwayat Angsuran")
          Text(
            text = "Ketuk angsuran untuk melihat rincian pokok, bunga, dan bukti bayar simulasi.",
            style = MaterialTheme.typography.bodySmall,
            color = BaleTextSecondary,
          )
          Spacer(modifier = Modifier.height(10.dp))

          kpr.installments.forEachIndexed { idx, inst ->
            val isPaid = inst.status == "Lunas"
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onOpenInstallment(inst.id) }
                .padding(vertical = 9.dp, horizontal = 4.dp)
                .testTag("installment_row_${inst.id}"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                modifier = Modifier.size(38.dp),
                shape = CircleShape,
                color = if (isPaid) BaleSuccessSoft else BtnLightBlue,
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = if (isPaid) Icons.Rounded.CheckCircle else Icons.Rounded.ReceiptLong,
                    contentDescription = inst.status,
                    tint = if (isPaid) BaleSuccess else BtnBlue,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("Angsuran #${inst.sequenceNumber} • ${inst.periodLabel}", style = MaterialTheme.typography.titleSmall, color = BaleTextPrimary)
                Text("Jatuh tempo ${inst.dueDate}", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(formatCompactRupiah(inst.amount), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = BaleTextPrimary)
                InfoPill(
                  text = inst.status,
                  color = if (isPaid) BaleSuccess else BtnBlue,
                  bgColor = if (isPaid) BaleSuccessSoft else BtnLightBlue,
                )
              }
            }
            if (idx < kpr.installments.lastIndex) HorizontalDivider(color = BaleDivider)
          }
        }
      }
    }

    // Documents & Agreement Summary
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BaleSurface),
        border = BorderStroke(1.dp, BaleBorder),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SectionHeader(title = "Dokumen & Ringkasan KPR")
          Text("No. Kontrak: ${kpr.contractNumber} (Simulasi)", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
          Spacer(modifier = Modifier.height(2.dp))
          kpr.documents.forEach { doc ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(BtnLightBlue.copy(alpha = 0.55f))
                .clickable { onSimulateDownload(doc) }
                .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Rounded.Description, contentDescription = null, tint = BtnBlue, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(10.dp))
              Text(doc, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = BtnDeepNavy, modifier = Modifier.weight(1f))
              Icon(Icons.Rounded.Download, contentDescription = "Unduh simulasi", tint = BtnBlue, modifier = Modifier.size(18.dp))
            }
          }
        }
      }
    }

    // Quick Help & Tools
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onOpenSimulator,
          modifier = Modifier.weight(1f).height(46.dp),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, BtnBlue.copy(alpha = 0.35f)),
        ) {
          Icon(Icons.Rounded.Calculate, contentDescription = null, tint = BtnBlue, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Simulasi KPR", color = BtnBlue, style = MaterialTheme.typography.labelLarge)
        }
        Button(
          onClick = onContactSupport,
          modifier = Modifier.weight(1f).height(46.dp),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
        ) {
          Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Bantuan BTN", color = Color.White, style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
private fun AspiringHomeownerRumahView(
  persona: PersonaState,
  onOpenSimulator: () -> Unit,
  onOpenProperty: (String) -> Unit,
  onOpenGoal: (String) -> Unit,
  onCreateGoal: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dpGoal = persona.goals.firstOrNull { it.title.contains("DP", true) || it.title.contains("Rumah", true) }

  LazyColumn(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Home Readiness Hero Card
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("home_readiness_hero_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BaleSurface),
        border = BorderStroke(1.dp, BaleBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      ) {
        Column {
          Box(modifier = Modifier.fillMaxWidth().height(165.dp)) {
            Image(
              painter = painterResource(id = R.drawable.home_savings_hero),
              contentDescription = "Mulai persiapan rumah pertama",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxWidth().height(165.dp),
            )
            SimulationBadge(
              label = "#BangunRumahBangunMasaDepan",
              onDark = true,
              modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            )
          }
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "Wujudkan Rumah Pertamamu Secara Terencana",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = BtnDeepNavy,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Belum memiliki KPR BTN aktif? Hitung kemampuan cicilan, pantau tabungan DP, dan jelajahi hunian mitra balé Properti.",
              style = MaterialTheme.typography.bodyMedium,
              color = BaleTextSecondary,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
              onClick = onOpenSimulator,
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("start_home_readiness_button"),
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
            ) {
              Text("Mulai Persiapan Rumah", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
              Spacer(modifier = Modifier.width(6.dp))
              Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
          }
        }
      }
    }

    // Down-Payment Savings Tracker
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BaleSurface),
        border = BorderStroke(1.dp, BaleBorder),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Savings, contentDescription = null, tint = BtnBlue, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Kesiapan Dana DP Rumah", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
            }
            SimulationBadge(label = "Simulasi")
          }
          Spacer(modifier = Modifier.height(10.dp))
          if (dpGoal != null) {
            Text(formatRupiah(dpGoal.currentAmount), style = MaterialTheme.typography.headlineMedium, color = BtnBlue)
            Text("dari target ${formatRupiah(dpGoal.targetAmount)} (${dpGoal.linkedProductName})", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            BaleProgressBar(progress = dpGoal.progress, heightDp = 10)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
              onClick = { onOpenGoal(dpGoal.id) },
              modifier = Modifier.fillMaxWidth().height(42.dp),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, BtnBlue.copy(alpha = 0.4f)),
            ) {
              Text("Kelola Target Dana Rumah", color = BtnBlue, style = MaterialTheme.typography.labelLarge)
            }
          } else {
            Text("Mulai catat target uang muka rumah pertamamu agar lebih terarah.", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
              onClick = onCreateGoal,
              modifier = Modifier.fillMaxWidth().height(42.dp),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, BtnBlue.copy(alpha = 0.4f)),
            ) {
              Text("+ Buat Target Dana DP", color = BtnBlue, style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    }

    // KPR Journey Steps
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BtnLightBlue),
        border = BorderStroke(1.dp, BtnBlue.copy(alpha = 0.16f)),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Tahapan Proses KPR BTN", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
          val steps = listOf(
            "1. Siapkan tabungan DP & dana cadangan",
            "2. Hitung simulasi kemampuan angsuran",
            "3. Pilih hunian di balé Properti",
            "4. Pengajuan, verifikasi & akad kredit",
          )
          steps.forEach { s ->
            Text(s, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = BtnDeepNavy)
          }
        }
      }
    }

    // Property Listings (balé Properti)
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
          title = "Jelajahi balé Properti",
          actionLabel = "Simulasi KPR",
          onActionClick = onOpenSimulator,
        )
        MockData.propertyListings.forEach { prop ->
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onOpenProperty(prop.id) }
              .testTag("property_card_${prop.id}"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BaleSurface),
            border = BorderStroke(1.dp, BaleBorder),
          ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
              Image(
                painter = painterResource(id = R.drawable.property_house_modern),
                contentDescription = prop.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(84.dp)
                  .clip(RoundedCornerShape(12.dp)),
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                InfoPill(text = prop.categoryTag, color = BtnBlue, bgColor = BtnLightBlue)
                Spacer(modifier = Modifier.height(4.dp))
                Text(prop.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(prop.location, style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary, maxLines = 1)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "${formatCompactRupiah(prop.price)} • Cicilan ~${formatCompactRupiah(prop.estimatedInstallment)}/bln",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = BtnBlue,
                )
              }
              Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = BaleTextSecondary)
            }
          }
        }
      }
    }
  }
}
