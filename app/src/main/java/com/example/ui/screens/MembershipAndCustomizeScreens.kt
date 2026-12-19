package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DashboardModuleType
import com.example.data.MembershipTier
import com.example.data.MockData
import com.example.data.PersonaId
import com.example.data.PersonaState
import com.example.data.RewardItem
import com.example.ui.components.BaleProgressBar
import com.example.ui.components.InfoPill
import com.example.ui.components.SimulationBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.tierColors
import com.example.ui.theme.BaleBackground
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
import com.example.ui.theme.TierGold

@Composable
fun MembershipScreen(
  persona: PersonaState,
  onRedeem: (RewardItem) -> Unit,
  onDemoTierSelect: (MembershipTier) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val (fg, bg) = tierColors(persona.membershipTier)
  val nextTarget = persona.membershipTier.nextTierTarget
  val progress = if (nextTarget != null) {
    val span = (nextTarget - persona.membershipTier.minPointsIllustrative).coerceAtLeast(1)
    ((persona.balePoints - persona.membershipTier.minPointsIllustrative).toFloat() / span).coerceIn(0f, 1f)
  } else 1f

  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(title = "balé Membership", subtitle = "#BaleKeBalé Loyalty", onBack = onBack)

    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Hero Tier Card
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        border = BorderStroke(1.5.dp, fg.copy(alpha = 0.45f)),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = fg, modifier = Modifier.size(28.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(persona.membershipTier.badgeLabel, style = MaterialTheme.typography.titleLarge, color = BtnDeepNavy)
                Text("${persona.balePoints} balé Poin", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = fg)
              }
            }
            SimulationBadge(label = "Ilustrasi")
          }
          Text(persona.membershipTier.summary, style = MaterialTheme.typography.bodySmall, color = BtnDeepNavy)
          BaleProgressBar(progress = progress, heightDp = 9, color = fg, trackColor = Color.White.copy(alpha = 0.7f))
          Text(
            text = if (nextTarget != null) {
              val remaining = (nextTarget - persona.balePoints).coerceAtLeast(0)
              "$remaining poin lagi menuju ${persona.membershipTier.nextTierName} (ambang batas ilustratif)."
            } else {
              "Kamu telah mencapai level tertinggi Gold Member!"
            },
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
          )
        }
      }

      // Demo Tier Previewer (for presentation)
      Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = BaleSurface), border = BorderStroke(1.dp, BaleBorder)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Uji Tampilan Level (Mode Demo)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MembershipTier.entries.forEach { t ->
              val (tfg, tbg) = tierColors(t)
              val active = t == persona.membershipTier
              Surface(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { onDemoTierSelect(t) }
                  .testTag("demo_tier_${t.name.lowercase()}"),
                shape = RoundedCornerShape(10.dp),
                color = if (active) tbg else BaleBackground,
                border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) tfg else BaleBorder),
              ) {
                Text(
                  t.title,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = if (active) tfg else BaleTextSecondary,
                  textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                  modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                )
              }
            }
          }
          Text("Ambang batas dan kriteria pada prototipe ini bersifat ilustratif, bukan aturan resmi BTN.", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
        }
      }

      // Tier Benefits Overview
      Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = BaleSurface), border = BorderStroke(1.dp, BaleBorder)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Keuntungan Level ${persona.membershipTier.title}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
          val benefits = when (persona.membershipTier) {
            MembershipTier.BRONZE -> listOf("Perolehan balé Poin dasar", "Penawaran merchant pilihan", "Pengingat target menabung & edukasi finansial")
            MembershipTier.SILVER -> listOf("Benefit balé Poin lebih luas", "Diskon terkait kebutuhan rumah tangga", "Akses prioritas promo & webinar finansial")
            MembershipTier.GOLD -> listOf("Privilege mitra properti & interior premium", "Penawaran renovasi & perlengkapan rumah", "Prioritas bantuan nasabah sesuai ketersediaan")
          }
          benefits.forEach { b ->
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BaleSuccess, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(b, style = MaterialTheme.typography.bodySmall, color = BaleTextPrimary)
            }
          }
        }
      }

      // Reward Redemption Catalog
      Text("Tukar balé Poin (Simulasi)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
      MockData.rewardCatalog.forEach { reward ->
        val eligible = persona.membershipTier.ordinal >= reward.minTier.ordinal
        val canAfford = persona.balePoints >= reward.pointsCost
        val (rfg, rbg) = tierColors(reward.minTier)
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = BaleSurface),
          border = BorderStroke(1.dp, BaleBorder),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              InfoPill(text = "Min. ${reward.minTier.title}", color = rfg, bgColor = rbg)
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Stars, contentDescription = null, tint = TierGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text("${reward.pointsCost} Poin", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
              }
            }
            Text(reward.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
            Text("${reward.partner} • ${reward.description}", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
            Button(
              onClick = { onRedeem(reward) },
              enabled = eligible && canAfford,
              modifier = Modifier.fillMaxWidth().height(40.dp).testTag("redeem_reward_${reward.id}"),
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
            ) {
              Text(
                text = when {
                  !eligible -> "Khusus ${reward.minTier.title} ke atas"
                  !canAfford -> "Poin Belum Cukup"
                  else -> "Tukar Sekarang"
                },
                color = Color.White,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              )
            }
          }
        }
      }

      // Redemption History
      if (persona.redemptions.isNotEmpty()) {
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = BaleSurface), border = BorderStroke(1.dp, BaleBorder)) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Riwayat Penukaran", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
            persona.redemptions.forEachIndexed { idx, rec ->
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(rec.rewardTitle, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = BaleTextPrimary)
                  Text("${rec.date} • Kode: ${rec.voucherCode}", style = MaterialTheme.typography.labelSmall, color = BaleSuccess)
                }
                Text("-${rec.pointsUsed} Poin", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
              }
              if (idx < persona.redemptions.lastIndex) HorizontalDivider(color = BaleDivider)
            }
          }
        }
      }
    }
  }
}

@Composable
fun CustomizeDashboardScreen(
  persona: PersonaState,
  onSave: (List<DashboardModuleType>) -> Unit,
  onRestoreRecommended: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val selected = remember(persona.id, persona.enabledModules) {
    mutableStateListOf<DashboardModuleType>().apply { addAll(persona.enabledModules) }
  }

  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(title = "Atur Dashboard Beranda", subtitle = "Pilih & urutkan 3 modul", onBack = onBack)

    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = BtnLightBlue)) {
        Text(
          "Tampilkan, sembunyikan, atau ubah urutan 3 modul utama di Beranda untuk menyesuaikan prioritas finansialmu.",
          style = MaterialTheme.typography.bodySmall,
          color = BtnDeepNavy,
          modifier = Modifier.padding(12.dp),
        )
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Modul Ditampilkan (${selected.size}/3)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
        OutlinedButton(
          onClick = {
            selected.clear()
            selected.addAll(persona.recommendedModules)
            onRestoreRecommended()
          },
          shape = RoundedCornerShape(999.dp),
          border = BorderStroke(1.dp, BtnBlue.copy(alpha = 0.4f)),
        ) {
          Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = BtnBlue, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Reset", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BtnBlue)
        }
      }

      if (selected.isEmpty()) {
        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = BaleSurface), border = BorderStroke(1.dp, BaleBorder)) {
          Text("Pilih minimal 1 modul dari daftar di bawah.", style = MaterialTheme.typography.bodyMedium, color = BaleTextSecondary, modifier = Modifier.padding(16.dp))
        }
      } else {
        selected.forEachIndexed { idx, mod ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = BaleSurface,
            border = BorderStroke(1.4.dp, BtnBlue),
          ) {
            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
              Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(BtnLightBlue), contentAlignment = Alignment.Center) {
                Text("${idx + 1}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = BtnBlue)
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(mod.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
                Text(mod.description, style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
              }
              IconButton(
                onClick = {
                  if (idx > 0) {
                    val tmp = selected[idx - 1]; selected[idx - 1] = selected[idx]; selected[idx] = tmp
                  }
                },
                enabled = idx > 0,
                modifier = Modifier.testTag("move_up_${mod.name.lowercase()}"),
              ) {
                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Naikkan", tint = if (idx > 0) BtnBlue else BaleBorder, modifier = Modifier.size(18.dp))
              }
              IconButton(
                onClick = {
                  if (idx < selected.lastIndex) {
                    val tmp = selected[idx + 1]; selected[idx + 1] = selected[idx]; selected[idx] = tmp
                  }
                },
                enabled = idx < selected.lastIndex,
                modifier = Modifier.testTag("move_down_${mod.name.lowercase()}"),
              ) {
                Icon(Icons.Rounded.ArrowDownward, contentDescription = "Turunkan", tint = if (idx < selected.lastIndex) BtnBlue else BaleBorder, modifier = Modifier.size(18.dp))
              }
              IconButton(
                onClick = { selected.remove(mod) },
                modifier = Modifier.testTag("hide_module_${mod.name.lowercase()}"),
              ) {
                Icon(Icons.Rounded.VisibilityOff, contentDescription = "Sembunyikan", tint = BaleTextSecondary, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      Text("Modul Lainnya", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
      DashboardModuleType.entries.filterNot { selected.contains(it) }.forEach { mod ->
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = selected.size < 3) { selected.add(mod) },
          shape = RoundedCornerShape(14.dp),
          color = BaleSurface,
          border = BorderStroke(1.dp, BaleBorder),
        ) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text(mod.title, style = MaterialTheme.typography.titleSmall, color = BaleTextPrimary)
              Text(mod.description, style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            InfoPill(
              text = if (selected.size < 3) "+ Tampilkan" else "Maks 3",
              color = if (selected.size < 3) BtnBlue else BaleTextSecondary,
              bgColor = if (selected.size < 3) BtnLightBlue else BaleBackground,
            )
          }
        }
      }
    }

    Surface(color = BaleSurface, shadowElevation = 4.dp) {
      Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Button(
          onClick = { onSave(selected.toList()) },
          enabled = selected.isNotEmpty(),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_dashboard_modules_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
        ) {
          Text("Simpan Susunan Beranda", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonaSwitcherSheet(
  activePersonaId: PersonaId,
  personas: Map<PersonaId, PersonaState>,
  onSelectPersona: (PersonaId) -> Unit,
  onStartOnboarding: () -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = BaleSurface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Mode Demo — Pilih Persona", style = MaterialTheme.typography.titleLarge, color = BtnDeepNavy)
        SimulationBadge(label = "Demo Only")
      }
      Text(
        "Kontrol demonstrasi untuk menampilkan 3 variasi Beranda #PartnerBalé secara instan (tidak tampil pada aplikasi produksi).",
        style = MaterialTheme.typography.bodySmall,
        color = BaleTextSecondary,
      )
      PersonaId.entries.forEach { pid ->
        val p = personas.getValue(pid)
        val active = pid == activePersonaId
        val (fg, bg) = tierColors(p.membershipTier)
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onSelectPersona(pid) }
            .testTag("switch_persona_${pid.name.lowercase()}"),
          shape = RoundedCornerShape(14.dp),
          color = if (active) BtnLightBlue else BaleBackground,
          border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) BtnBlue else BaleBorder),
        ) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier.size(42.dp).clip(CircleShape).background(if (active) BtnBlue else BtnLightBlue),
              contentAlignment = Alignment.Center,
            ) {
              Text(pid.displayName.take(1), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = if (active) Color.White else BtnBlue)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(pid.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
                InfoPill(text = p.membershipTier.title, color = fg, bgColor = bg)
              }
              Text(pid.roleTagline, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = BtnBlue)
              Text(pid.personaSummary, style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
            }
            if (active) Icon(Icons.Rounded.CheckCircle, contentDescription = "Aktif", tint = BtnBlue)
          }
        }
      }

      OutlinedButton(
        onClick = onStartOnboarding,
        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("launch_onboarding_button"),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BtnBlue),
      ) {
        Text("Uji Alur Onboarding (7 Langkah)", color = BtnBlue, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
      }
    }
  }
}
