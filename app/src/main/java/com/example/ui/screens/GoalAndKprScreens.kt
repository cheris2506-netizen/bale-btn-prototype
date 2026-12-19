package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GoalCategory
import com.example.data.GoalStatus
import com.example.data.MockData
import com.example.data.PersonaState
import com.example.data.formatCompactRupiah
import com.example.data.formatRupiah
import com.example.ui.components.BaleProgressBar
import com.example.ui.components.InfoPill
import com.example.ui.components.SimulationBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.BaleBackground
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
import kotlin.math.pow
import kotlin.math.roundToLong

@Composable
fun CreateGoalFlowScreen(
  onCreate: (String, GoalCategory, Long, Long, String, Int, String, String, Boolean) -> Unit,
  onBack: () -> Unit,
) {
  var step by remember { mutableIntStateOf(0) }
  var category by remember { mutableStateOf(GoalCategory.DP_RUMAH) }
  var title by remember { mutableStateOf("DP Rumah Impian") }
  var targetText by remember { mutableStateOf("100000000") }
  var currentText by remember { mutableStateOf("15000000") }
  var monthsText by remember { mutableStateOf("24") }
  var targetDate by remember { mutableStateOf("Desember 2028") }
  var selectedProductId by remember { mutableStateOf("simuda_rumahku") }
  var autoDebit by remember { mutableStateOf(true) }
  var isSaving by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()

  val targetAmount = targetText.toLongOrNull()?.coerceAtLeast(100_000L) ?: 100_000_000L
  val currentAmount = currentText.toLongOrNull()?.coerceIn(0L, targetAmount) ?: 0L
  val remainingMonths = monthsText.toIntOrNull()?.coerceIn(1, 240) ?: 24
  val remainingAmount = (targetAmount - currentAmount).coerceAtLeast(0L)
  val monthlyNeeded = remainingAmount / remainingMonths
  val selectedProduct = MockData.btnSavingsProducts.firstOrNull { it.id == selectedProductId }
    ?: MockData.btnSavingsProducts.first()

  BackHandler {
    if (step > 0) step-- else onBack()
  }

  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(
      title = "Buat Target Baru",
      subtitle = "Langkah ${step + 1} dari 5",
      onBack = { if (step > 0) step-- else onBack() },
    )
    BaleProgressBar(progress = (step + 1) / 5f, heightDp = 4)

    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      when (step) {
        0 -> {
          Text("Pilih Jenis Tujuan Finansial", style = MaterialTheme.typography.headlineMedium, color = BtnDeepNavy)
          GoalCategory.entries.forEach { cat ->
            val selected = cat == category
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                  category = cat
                  title = cat.label
                  selectedProductId = when (cat) {
                    GoalCategory.DP_RUMAH -> "simuda_rumahku"
                    GoalCategory.PENDIDIKAN, GoalCategory.RENOVASI -> "btn_siap"
                    GoalCategory.DANA_DARURAT -> "btn_batara"
                    GoalCategory.INVESTASI, GoalCategory.PENSIUN -> "e_deposito"
                    GoalCategory.KUSTOM -> "btn_siap"
                  }
                },
              shape = RoundedCornerShape(14.dp),
              color = if (selected) BtnLightBlue else BaleSurface,
              border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) BtnBlue else BaleBorder),
            ) {
              Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(cat.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = if (selected) BtnDeepNavy else BaleTextPrimary)
                if (selected) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BtnBlue)
              }
            }
          }
        }
        1 -> {
          Text("Atur Target & Jangka Waktu", style = MaterialTheme.typography.headlineMedium, color = BtnDeepNavy)
          OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nama Target") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("goal_title_input"))
          OutlinedTextField(value = targetText, onValueChange = { targetText = it.filter(Char::isDigit) }, label = { Text("Nominal Target (Rp)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth().testTag("goal_target_input"))
          OutlinedTextField(value = currentText, onValueChange = { currentText = it.filter(Char::isDigit) }, label = { Text("Saldo Tersedia Saat Ini (Rp)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = monthsText, onValueChange = { monthsText = it.filter(Char::isDigit) }, label = { Text("Durasi Nabung (bulan)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = targetDate, onValueChange = { targetDate = it }, label = { Text("Perkiraan Tanggal Tercapai") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        2 -> {
          Text("Kalkulasi Rencana Tabungan", style = MaterialTheme.typography.headlineMedium, color = BtnDeepNavy)
          Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = BaleSurface), border = BorderStroke(1.dp, BaleBorder)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              DetailRow("Target Dana", formatRupiah(targetAmount))
              DetailRow("Sudah Terkumpul", formatRupiah(currentAmount))
              DetailRow("Sisa Kekurangan", formatRupiah(remainingAmount))
              DetailRow("Jangka Waktu", "$remainingMonths bulan")
              HorizontalDivider(color = BaleDivider)
              Text("Estimasi Setoran Bulanan", style = MaterialTheme.typography.labelMedium, color = BaleTextSecondary)
              Text(formatRupiah(monthlyNeeded), style = MaterialTheme.typography.headlineLarge, color = BtnBlue)
            }
          }
          Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = BtnLightBlue)) {
            Text(
              "Penting: Perhitungan ini tidak memperhitungkan bunga, imbal hasil investasi, pajak, maupun biaya administrasi.",
              style = MaterialTheme.typography.bodySmall,
              color = BtnDeepNavy,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
        3 -> {
          Text("Pilih Produk BTN Pendukung", style = MaterialTheme.typography.headlineMedium, color = BtnDeepNavy)
          Text("Perhatikan perbedaan likuiditas, syarat kelayakan, dan ketergantungan rekening sumber dana.", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
          MockData.btnSavingsProducts.forEach { p ->
            val selected = p.id == selectedProductId
            Surface(
              modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable {
                selectedProductId = p.id
                if (!p.supportsAutoDebit) autoDebit = false
              },
              shape = RoundedCornerShape(14.dp),
              color = if (selected) BtnLightBlue else BaleSurface,
              border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) BtnBlue else BaleBorder),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Text(p.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
                  InfoPill(text = p.badge, color = BtnBlue, bgColor = BaleSurface)
                }
                Text(p.liquidity, style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
                Text(if (p.supportsAutoDebit) "Mendukung setoran terjadwal" else "Tidak mendukung pendebetan otomatis rutin", style = MaterialTheme.typography.labelSmall, color = if (p.supportsAutoDebit) BaleSuccess else BaleWarning)
              }
            }
          }
          if (selectedProduct.supportsAutoDebit) {
            Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Aktifkan Rencana Setoran Otomatis (Simulasi)", style = MaterialTheme.typography.titleSmall, color = BaleTextPrimary)
                Text("Hanya aktif atas persetujuan nasabah", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
              }
              Switch(checked = autoDebit, onCheckedChange = { autoDebit = it }, colors = SwitchDefaults.colors(checkedTrackColor = BtnBlue))
            }
          }
        }
        else -> {
          Text("Tinjau & Simpan Target", style = MaterialTheme.typography.headlineMedium, color = BtnDeepNavy)
          Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = BaleSurface), border = BorderStroke(1.dp, BaleBorder)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              DetailRow("Nama Target", title)
              DetailRow("Kategori", category.label)
              DetailRow("Target Dana", formatRupiah(targetAmount))
              DetailRow("Tanggal Target", targetDate)
              DetailRow("Estimasi / Bulan", formatRupiah(monthlyNeeded))
              DetailRow("Produk Terkait", selectedProduct.name)
              DetailRow("Setoran Otomatis", if (autoDebit && selectedProduct.supportsAutoDebit) "Aktif (Simulasi)" else "Manual")
            }
          }
          Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = BaleWarningSoft)) {
            Text(
              "Target finansial merupakan lapisan perencanaan & pemantauan di balé. Pembuatan target tidak otomatis membuka rekening bank baru atau menjamin tercapainya saldo target.",
              style = MaterialTheme.typography.bodySmall,
              color = BtnDeepNavy,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      }
    }

    Surface(color = BaleSurface, shadowElevation = 4.dp) {
      Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Button(
          onClick = {
            if (step < 4) {
              step++
            } else if (!isSaving) {
              isSaving = true
              scope.launch {
                delay(1200L)
                isSaving = false
                onCreate(title, category, targetAmount, currentAmount, targetDate, remainingMonths, selectedProduct.id, selectedProduct.name, autoDebit && selectedProduct.supportsAutoDebit)
              }
            }
          },
          enabled = !isSaving,
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("create_goal_next_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
        ) {
          if (isSaving) {
            CircularProgressIndicator(
              color = Color.White,
              strokeWidth = 2.dp,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Menyimpan Target...", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
          } else {
            Text(
              text = if (step < 4) "Lanjutkan" else "Simpan Target (Simulasi)",
              color = Color.White,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
      }
    }
  }
}

@Composable
fun GoalDetailScreen(
  persona: PersonaState,
  goalId: String,
  onAddContribution: (String, Long, String) -> Unit,
  onUpdateStatus: (String, GoalStatus) -> Unit,
  onUpdateTarget: (String, String, Long, Boolean) -> Unit,
  onOpenProduct: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val goal = persona.goals.firstOrNull { it.id == goalId } ?: persona.goals.firstOrNull()
  if (goal == null) { onBack(); return }

  var addAmountText by remember { mutableStateOf("1000000") }
  var addNote by remember { mutableStateOf("") }
  var showEditDialog by remember { mutableStateOf(false) }

  if (showEditDialog) {
    var editTitle by remember(goal.id) { mutableStateOf(goal.title) }
    var editTarget by remember(goal.id) { mutableStateOf(goal.targetAmount.toString()) }
    var editAutoDebit by remember(goal.id) { mutableStateOf(goal.autoDebitEnabled) }
    AlertDialog(
      onDismissRequest = { showEditDialog = false },
      containerColor = BaleSurface,
      title = { Text("Ubah Target Finansial", color = BtnDeepNavy, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = editTitle,
            onValueChange = { editTitle = it },
            label = { Text("Nama Target") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = editTarget,
            onValueChange = { editTarget = it.filter(Char::isDigit) },
            label = { Text("Nominal Target (Rp)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
          )
          Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Setoran Otomatis (Simulasi)", style = MaterialTheme.typography.bodySmall, color = BaleTextPrimary)
            Switch(checked = editAutoDebit, onCheckedChange = { editAutoDebit = it }, colors = SwitchDefaults.colors(checkedTrackColor = BtnBlue))
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onUpdateTarget(goal.id, editTitle, editTarget.toLongOrNull() ?: goal.targetAmount, editAutoDebit)
            showEditDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
        ) { Text("Simpan", color = Color.White) }
      },
      dismissButton = {
        TextButton(onClick = { showEditDialog = false }) { Text("Batal", color = BaleTextSecondary) }
      },
    )
  }

  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(title = goal.title, subtitle = goal.category.label, onBack = onBack)
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = BaleSurface), border = BorderStroke(1.dp, BaleBorder)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            InfoPill(
              text = goal.status.label,
              color = if (goal.status == GoalStatus.DIJEDA) BaleWarning else BaleSuccess,
              bgColor = if (goal.status == GoalStatus.DIJEDA) BaleWarningSoft else BaleSuccessSoft,
            )
            Text("${(goal.progress * 100).toInt()}% Tercapai", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnBlue)
          }
          Text(formatRupiah(goal.currentAmount), style = MaterialTheme.typography.headlineLarge, color = BtnDeepNavy)
          Text("dari target ${formatRupiah(goal.targetAmount)} • Sisa ${formatRupiah(goal.remainingAmount)}", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
          BaleProgressBar(progress = goal.progress, heightDp = 12)
          HorizontalDivider(color = BaleDivider)
          DetailRow("Target Tanggal", goal.targetDate)
          DetailRow("Estimasi Setoran / Bulan", formatRupiah(goal.suggestedMonthly))
          DetailRow("Produk BTN Terkait", goal.linkedProductName)
          OutlinedButton(
            onClick = { onOpenProduct(goal.linkedProductId) },
            modifier = Modifier.fillMaxWidth().height(40.dp),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, BtnBlue.copy(alpha = 0.35f)),
          ) {
            Text("Lihat Ketentuan ${goal.linkedProductName}", color = BtnBlue, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
          }
        }
      }

      // Add contribution card
      Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = BaleSurface), border = BorderStroke(1.dp, BaleBorder)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Tambah Setoran (Simulasi)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
          OutlinedTextField(
            value = addAmountText,
            onValueChange = { addAmountText = it.filter(Char::isDigit) },
            label = { Text("Nominal Setoran (Rp)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().testTag("goal_add_amount_input"),
          )
          OutlinedTextField(
            value = addNote,
            onValueChange = { addNote = it },
            label = { Text("Catatan (opsional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Button(
            onClick = {
              val amt = addAmountText.toLongOrNull() ?: 0L
              if (amt > 0L) {
                onAddContribution(goal.id, amt, addNote)
                addNote = ""
              }
            },
            enabled = (addAmountText.toLongOrNull() ?: 0L) > 0L,
            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("goal_add_contribution_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Catat Setoran (+60 Poin)", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
          }
        }
      }

      // Edit / Pause / Resume actions
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          onClick = { showEditDialog = true },
          modifier = Modifier.weight(1f).height(46.dp).testTag("edit_goal_button"),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, BtnBlue.copy(alpha = 0.4f)),
        ) {
          Text("Ubah Target", color = BtnBlue, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }
        OutlinedButton(
          onClick = {
            onUpdateStatus(goal.id, if (goal.status == GoalStatus.DIJEDA) GoalStatus.AKTIF else GoalStatus.DIJEDA)
          },
          modifier = Modifier.weight(1f).height(46.dp),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, BaleBorder),
        ) {
          Icon(
            imageVector = if (goal.status == GoalStatus.DIJEDA) Icons.Rounded.PlayCircle else Icons.Rounded.PauseCircle,
            contentDescription = null,
            tint = BtnDeepNavy,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = if (goal.status == GoalStatus.DIJEDA) "Lanjutkan" else "Jeda",
            color = BtnDeepNavy,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      // Contribution history
      Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = BaleSurface), border = BorderStroke(1.dp, BaleBorder)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Riwayat Setoran", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
          if (goal.contributions.isEmpty()) {
            Text("Belum ada setoran tercatat.", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
          } else {
            goal.contributions.forEachIndexed { i, c ->
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                  Text(c.note, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = BaleTextPrimary)
                  Text(c.date, style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
                }
                Text(formatRupiah(c.amount, showPlus = true), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = BaleSuccess)
              }
              if (i < goal.contributions.lastIndex) HorizontalDivider(color = BaleDivider)
            }
          }
        }
      }
    }
  }
}

@Composable
fun KprSimulatorScreen(
  onCreateDpGoal: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  var priceJuta by remember { mutableFloatStateOf(780f) }
  var dpPercent by remember { mutableFloatStateOf(15f) }
  var tenorYears by remember { mutableFloatStateOf(15f) }
  var ratePercent by remember { mutableFloatStateOf(7.0f) }

  val propertyPrice = (priceJuta * 1_000_000f).roundToLong()
  val dpAmount = (propertyPrice * (dpPercent / 100f)).roundToLong()
  val loanPrincipal = (propertyPrice - dpAmount).coerceAtLeast(0L)
  val monthlyRate = (ratePercent / 100.0) / 12.0
  val totalMonths = (tenorYears.toInt() * 12).coerceAtLeast(12)
  val monthlyInstallment = if (monthlyRate > 0) {
    val factor = (1.0 + monthlyRate).pow(totalMonths)
    (loanPrincipal * monthlyRate * factor / (factor - 1.0)).roundToLong()
  } else {
    loanPrincipal / totalMonths
  }
  val recommendedIncome = (monthlyInstallment * 100 / 35)

  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(title = "Simulasi Kemampuan KPR", subtitle = "Estimasi indikatif (bukan penawaran)", onBack = onBack)
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = BtnBlue)) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Estimasi Cicilan / Bulan", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
            SimulationBadge(label = "Indikatif", onDark = true)
          }
          Text(formatRupiah(monthlyInstallment), style = MaterialTheme.typography.displayLarge, color = Color.White)
          Text("Plafon Pinjaman: ${formatRupiah(loanPrincipal)}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
          Spacer(modifier = Modifier.height(4.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
              Text("Estimasi DP (${dpPercent.toInt()}%)", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
              Text(formatCompactRupiah(dpAmount), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }
            Column(horizontalAlignment = Alignment.End) {
              Text("Rekomendasi Penghasilan", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
              Text("~${formatCompactRupiah(recommendedIncome)}/bln", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }
          }
        }
      }

      Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = BaleSurface), border = BorderStroke(1.dp, BaleBorder)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          SliderRow("Harga Properti", formatRupiah(propertyPrice), priceJuta, 250f..2000f) { priceJuta = it }
          SliderRow("Uang Muka (DP)", "${dpPercent.toInt()}% (${formatCompactRupiah(dpAmount)})", dpPercent, 10f..40f) { dpPercent = it }
          SliderRow("Tenor Pinjaman", "${tenorYears.toInt()} Tahun", tenorYears, 5f..25f) { tenorYears = it }
          SliderRow("Asumsi Suku Bunga*", "${String.format("%.1f", ratePercent)}% / tahun", ratePercent, 4f..12f) { ratePercent = it }
          Text(
            "*Suku bunga hanya asumsi simulasi ilustratif dan dapat berbeda dari suku bunga KPR resmi BTN.",
            style = MaterialTheme.typography.labelSmall,
            color = BaleTextSecondary,
          )
        }
      }

      Button(
        onClick = onCreateDpGoal,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
      ) {
        Text("Buat Target Tabungan DP", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
      }
    }
  }
}

@Composable
private fun SliderRow(
  label: String,
  valueText: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
) {
  Column {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(label, style = MaterialTheme.typography.labelLarge, color = BaleTextPrimary)
      Text(valueText, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = BtnBlue)
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = range,
      colors = SliderDefaults.colors(thumbColor = BtnBlue, activeTrackColor = BtnBlue, inactiveTrackColor = BtnLightBlue),
    )
  }
}

@Composable
fun InstallmentDetailScreen(
  persona: PersonaState,
  installmentId: String,
  onDownloadReceipt: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val kpr = persona.kprSummary
  val inst = kpr?.installments?.firstOrNull { it.id == installmentId } ?: kpr?.installments?.firstOrNull()
  if (inst == null || kpr == null) { onBack(); return }

  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(title = "Angsuran #${inst.sequenceNumber}", subtitle = inst.periodLabel, onBack = onBack)
    Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = BaleSurface), border = BorderStroke(1.dp, BaleBorder)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(kpr.propertyName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
            InfoPill(
              text = inst.status,
              color = if (inst.status == "Lunas") BaleSuccess else BtnBlue,
              bgColor = if (inst.status == "Lunas") BaleSuccessSoft else BtnLightBlue,
            )
          }
          Text(formatRupiah(inst.amount), style = MaterialTheme.typography.headlineLarge, color = BtnBlue)
          HorizontalDivider(color = BaleDivider)
          DetailRow("Porsi Pokok (Simulasi)", formatRupiah(inst.principalPart))
          DetailRow("Porsi Bunga (Simulasi)", formatRupiah(inst.interestPart))
          DetailRow("Tanggal Jatuh Tempo", inst.dueDate)
          if (inst.paidDate != null) DetailRow("Tanggal Bayar", inst.paidDate)
          DetailRow("No. Referensi", inst.referenceCode)
        }
      }
      Button(
        onClick = { onDownloadReceipt(inst.referenceCode) },
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
      ) {
        Icon(Icons.Rounded.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Unduh Bukti Pembayaran (Simulasi)", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
      }
    }
  }
}

@Composable
fun PropertyDetailScreen(
  propertyId: String,
  onOpenSimulator: () -> Unit,
  onCreateDpGoal: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val prop = MockData.propertyListings.firstOrNull { it.id == propertyId } ?: MockData.propertyListings.first()

  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(title = "balé Properti", subtitle = prop.categoryTag, onBack = onBack)
    Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Image(
        painter = painterResource(id = R.drawable.property_house_modern),
        contentDescription = prop.name,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(18.dp)),
      )
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        InfoPill(text = prop.developer, color = BtnBlue, bgColor = BtnLightBlue)
        Text(prop.name, style = MaterialTheme.typography.headlineMedium, color = BtnDeepNavy)
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = BtnRed, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(prop.location, style = MaterialTheme.typography.bodyMedium, color = BaleTextSecondary)
        }
        Text(prop.highlight, style = MaterialTheme.typography.bodyMedium, color = BaleTextPrimary)
      }
      Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = BaleSurface), border = BorderStroke(1.dp, BaleBorder)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          DetailRow("Harga Indikatif", formatRupiah(prop.price))
          DetailRow("Estimasi DP (15%)", formatRupiah(prop.estimatedDp))
          DetailRow("Estimasi Cicilan / Bln", formatRupiah(prop.estimatedInstallment))
          DetailRow("Spesifikasi", prop.specs)
        }
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = onOpenSimulator, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, BtnBlue)) {
          Text("Simulasi KPR", color = BtnBlue, style = MaterialTheme.typography.labelLarge)
        }
        Button(onClick = onCreateDpGoal, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = BtnBlue)) {
          Text("Buat Target DP", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }
      }
    }
  }
}

@Composable
fun ProductDetailScreen(
  productId: String,
  onCreateGoal: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val product = MockData.btnSavingsProducts.firstOrNull { it.id == productId } ?: MockData.btnSavingsProducts.first()

  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(title = product.name, subtitle = product.badge, onBack = onBack)
    Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = BtnBlue)) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          InfoPill(text = product.badge, color = BtnBlue, bgColor = Color.White)
          Text(product.name, style = MaterialTheme.typography.headlineLarge, color = Color.White)
          Text(product.tagline, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.88f))
        }
      }
      Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = BaleSurface), border = BorderStroke(1.dp, BaleBorder)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          InfoBlock("Tujuan Produk", product.purpose)
          InfoBlock("Syarat & Kelayakan", product.eligibility)
          InfoBlock("Ketergantungan Rekening", product.accountDependency)
          InfoBlock("Likuiditas & Pencairan", product.liquidity)
          InfoBlock("Ketentuan & Biaya", product.termsNote)
        }
      }
      Button(
        onClick = onCreateGoal,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
      ) {
        Text("Jadikan Produk Target (Simulasi)", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
      }
    }
  }
}

@Composable
private fun InfoBlock(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
    Text(body, style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
  }
}

@Composable
fun InsightDetailScreen(
  persona: PersonaState,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val net = persona.monthlyIncome - persona.monthlyExpense
  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(title = "Detail Insight Keuangan", subtitle = "Data rekening BTN (simulasi)", onBack = onBack)
    Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = BaleSurface), border = BorderStroke(1.dp, BaleBorder)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          DetailRow("Total Pemasukan", formatRupiah(persona.monthlyIncome))
          DetailRow("Total Pengeluaran", formatRupiah(persona.monthlyExpense))
          HorizontalDivider(color = BaleDivider)
          DetailRow("Selisih Bersih", formatRupiah(net, showPlus = true))
          DetailRow("Rasio Tabungan (Ilustrasi)", "${((net.coerceAtLeast(0L).toFloat() / persona.monthlyIncome.coerceAtLeast(1L)) * 100).toInt()}%")
        }
      }
      Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = BaleSurface), border = BorderStroke(1.dp, BaleBorder)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Rincian Kategori Bulan Ini", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
          persona.insights.forEach { cat ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(cat.label, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = BaleTextPrimary)
                Text("${formatRupiah(cat.amount)} (${(cat.percentage * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall, color = if (cat.isIncome) BaleSuccess else BtnBlue)
              }
              BaleProgressBar(progress = cat.percentage, heightDp = 6, color = if (cat.isIncome) BaleSuccess else BtnBlue)
            }
          }
        }
      }
    }
  }
}
