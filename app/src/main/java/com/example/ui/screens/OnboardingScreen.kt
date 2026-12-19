package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DashboardModuleType
import com.example.data.OnboardingAnswers
import com.example.ui.components.BaleProgressBar
import com.example.ui.components.BaleWordmark
import com.example.ui.components.SimulationBadge
import com.example.ui.theme.BaleBackground
import com.example.ui.theme.BaleBorder
import com.example.ui.theme.BaleSuccess
import com.example.ui.theme.BaleSuccessSoft
import com.example.ui.theme.BaleSurface
import com.example.ui.theme.BaleTextPrimary
import com.example.ui.theme.BaleTextSecondary
import com.example.ui.theme.BtnBlue
import com.example.ui.theme.BtnDeepNavy
import com.example.ui.theme.BtnLightBlue

@Composable
fun OnboardingScreen(
  step: Int,
  answers: OnboardingAnswers,
  onStepChange: (Int) -> Unit,
  onAnswersChange: ((OnboardingAnswers) -> OnboardingAnswers) -> Unit,
  onComplete: () -> Unit,
  onExit: () -> Unit,
) {
  BackHandler {
    if (step > 0) onStepChange(step - 1) else onExit()
  }
  var isFinalizing by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(BaleBackground),
  ) {
    // Top bar
    Surface(color = BaleSurface, shadowElevation = 1.dp) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          IconButton(onClick = { if (step > 0) onStepChange(step - 1) else onExit() }) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Kembali",
              tint = BaleTextPrimary,
            )
          }
          BaleWordmark()
          if (step in 1..5) {
            TextButton(onClick = { onStepChange(step + 1) }) {
              Text("Lewati", color = BtnBlue, fontWeight = FontWeight.SemiBold)
            }
          } else {
            Spacer(modifier = Modifier.width(64.dp))
          }
        }
        BaleProgressBar(
          progress = (step + 1) / 7f,
          heightDp = 4,
          color = BtnBlue,
          trackColor = BtnLightBlue,
        )
      }
    }

    AnimatedContent(
      targetState = step,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
      label = "onboarding_step",
    ) { currentStep ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 20.dp),
      ) {
        when (currentStep) {
          0 -> StepWelcome()
          1 -> StepSingleChoice(
            stepTag = "Langkah 2 dari 7",
            title = "Bagaimana status kepemilikan rumahmu saat ini?",
            subtitle = "Jawabanmu membantu balé menyesuaikan ruang Rumah dan saran finansial.",
            options = listOf(
              "Sedang menabung untuk rumah pertama",
              "Sedang menjalani cicilan KPR",
              "Sudah memiliki rumah",
              "Belum memiliki rencana dalam waktu dekat",
            ),
            selected = answers.housingSituation,
            onSelect = { choice ->
              onAnswersChange { it.copy(housingSituation = choice) }
            },
          )
          2 -> StepMultiChoice(
            stepTag = "Langkah 3 dari 7",
            title = "Apa tujuan finansial yang paling ingin kamu capai?",
            subtitle = "Pilih maksimal 3 prioritas utama.",
            maxSelection = 3,
            options = listOf(
              "Membeli rumah pertama",
              "Mempersiapkan pendidikan anak",
              "Mengelola pengeluaran keluarga",
              "Menyiapkan dana darurat",
              "Mengembangkan tabungan dan investasi",
              "Mengelola cicilan rumah",
            ),
            selected = answers.priorities,
            onToggle = { choice ->
              onAnswersChange { current ->
                val list = current.priorities.toMutableList()
                if (list.contains(choice)) list.remove(choice)
                else if (list.size < 3) list.add(choice)
                current.copy(priorities = list)
              }
            },
          )
          3 -> StepMultiChoice(
            stepTag = "Langkah 4 dari 7",
            title = "Aktivitas finansial apa yang paling sering kamu lakukan?",
            subtitle = "Pilih satu atau lebih aktivitas rutinmu.",
            maxSelection = 6,
            options = listOf(
              "Membayar tagihan bulanan",
              "Transfer dan pembayaran digital",
              "Menabung secara rutin",
              "Membayar cicilan KPR",
              "Mengelola pengeluaran rumah tangga",
              "Mengelola tabungan dan investasi",
            ),
            selected = answers.activities,
            onToggle = { choice ->
              onAnswersChange { current ->
                val list = current.activities.toMutableList()
                if (list.contains(choice)) {
                  if (list.size > 1) list.remove(choice)
                } else list.add(choice)
                current.copy(activities = list)
              }
            },
          )
          4 -> StepSingleChoice(
            stepTag = "Langkah 5 dari 7",
            title = "Apakah kamu sudah memiliki produk BTN?",
            subtitle = "Tidak perlu meninggalkan bank utamamu—balé siap mendampingi kebutuhan masa depan.",
            options = listOf(
              "Rekening tabungan BTN",
              "KPR BTN",
              "Keduanya",
              "Belum memiliki produk BTN",
              "Pernah menjadi nasabah BTN",
            ),
            selected = answers.btnRelationship,
            onSelect = { choice ->
              onAnswersChange { it.copy(btnRelationship = choice) }
            },
          )
          5 -> StepModuleCustomization(
            selected = answers.selectedModules,
            onChange = { mods ->
              onAnswersChange { it.copy(selectedModules = mods) }
            },
          )
          else -> StepReadySummary(answers = answers)
        }
      }
    }

    // Bottom primary button
    Surface(color = BaleSurface, shadowElevation = 4.dp) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 14.dp),
      ) {
        if (step == 6) {
          Button(
            onClick = {
              if (!isFinalizing) {
                isFinalizing = true
                scope.launch {
                  delay(1200L)
                  isFinalizing = false
                  onComplete()
                }
              }
            },
            enabled = !isFinalizing,
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("onboarding_finish_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
          ) {
            if (isFinalizing) {
              CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Menyiapkan Beranda...", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
            } else {
              Text("Buka Beranda Saya", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }
          }
        } else {
          Button(
            onClick = { onStepChange(step + 1) },
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("onboarding_next_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
          ) {
            Text(
              text = if (step == 0) "Mulai" else "Lanjutkan",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StepWelcome() {
  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Spacer(modifier = Modifier.height(10.dp))
    SimulationBadge(label = "Karena Hidup Bukan Cuman Hari Ini")
    Spacer(modifier = Modifier.height(18.dp))
    Image(
      painter = painterResource(id = R.drawable.home_savings_hero),
      contentDescription = "Ilustrasi persiapan tabungan rumah",
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .fillMaxWidth()
        .height(210.dp)
        .clip(RoundedCornerShape(22.dp)),
    )
    Spacer(modifier = Modifier.height(22.dp))
    Text(
      text = "Kenali kebutuhan finansialmu.",
      style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
      color = BtnDeepNavy,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = "balé akan membantu menyesuaikan pengalaman sesuai tujuan dan aktivitas finansialmu.",
      style = MaterialTheme.typography.bodyLarge,
      color = BaleTextSecondary,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(20.dp))
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = BtnLightBlue),
      border = BorderStroke(1.dp, BtnBlue.copy(alpha = 0.16f)),
    ) {
      Row(
        modifier = Modifier.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Home,
          contentDescription = null,
          tint = BtnBlue,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = "Relevant to Your Life. Reliable for Your Future. Kamu tetap dapat mengubah preferensi kapan saja.",
          style = MaterialTheme.typography.bodySmall,
          color = BtnDeepNavy,
        )
      }
    }
  }
}

@Composable
private fun StepSingleChoice(
  stepTag: String,
  title: String,
  subtitle: String,
  options: List<String>,
  selected: String,
  onSelect: (String) -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Text(stepTag, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = BtnBlue)
    Spacer(modifier = Modifier.height(6.dp))
    Text(title, style = MaterialTheme.typography.headlineMedium, color = BtnDeepNavy)
    Spacer(modifier = Modifier.height(6.dp))
    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = BaleTextSecondary)
    Spacer(modifier = Modifier.height(18.dp))
    options.forEach { option ->
      val isSelected = option == selected
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 5.dp)
          .clip(RoundedCornerShape(14.dp))
          .clickable { onSelect(option) },
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) BtnLightBlue else BaleSurface,
        border = BorderStroke(
          width = if (isSelected) 1.5.dp else 1.dp,
          color = if (isSelected) BtnBlue else BaleBorder,
        ),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = option,
            style = MaterialTheme.typography.bodyLarge.copy(
              fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (isSelected) BtnDeepNavy else BaleTextPrimary,
            modifier = Modifier.weight(1f),
          )
          Box(
            modifier = Modifier
              .size(22.dp)
              .clip(CircleShape)
              .background(if (isSelected) BtnBlue else Color.Transparent)
              .then(
                if (!isSelected) Modifier.background(BaleBackground) else Modifier
              ),
            contentAlignment = Alignment.Center,
          ) {
            if (isSelected) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Dipilih",
                tint = Color.White,
                modifier = Modifier.size(14.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StepMultiChoice(
  stepTag: String,
  title: String,
  subtitle: String,
  maxSelection: Int,
  options: List<String>,
  selected: List<String>,
  onToggle: (String) -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(stepTag, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = BtnBlue)
      Text("${selected.size}/$maxSelection dipilih", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(title, style = MaterialTheme.typography.headlineMedium, color = BtnDeepNavy)
    Spacer(modifier = Modifier.height(6.dp))
    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = BaleTextSecondary)
    Spacer(modifier = Modifier.height(16.dp))
    options.forEach { option ->
      val isSelected = selected.contains(option)
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 5.dp)
          .clip(RoundedCornerShape(14.dp))
          .clickable { onToggle(option) },
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) BtnLightBlue else BaleSurface,
        border = BorderStroke(
          width = if (isSelected) 1.5.dp else 1.dp,
          color = if (isSelected) BtnBlue else BaleBorder,
        ),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = option,
            style = MaterialTheme.typography.bodyLarge.copy(
              fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (isSelected) BtnDeepNavy else BaleTextPrimary,
            modifier = Modifier.weight(1f),
          )
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = if (isSelected) BtnBlue else BaleBorder,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun StepModuleCustomization(
  selected: List<DashboardModuleType>,
  onChange: (List<DashboardModuleType>) -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Rounded.Tune, contentDescription = null, tint = BtnBlue, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("Langkah 6 dari 7", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = BtnBlue)
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text("Konten apa yang ingin kamu lihat di Beranda?", style = MaterialTheme.typography.headlineMedium, color = BtnDeepNavy)
    Spacer(modifier = Modifier.height(6.dp))
    Text("Pilih hingga 3 modul dan atur urutannya. Kami telah menandai rekomendasi awal.", style = MaterialTheme.typography.bodyMedium, color = BaleTextSecondary)
    Spacer(modifier = Modifier.height(14.dp))

    if (selected.isNotEmpty()) {
      Text("Urutan Terpilih (${selected.size}/3)", style = MaterialTheme.typography.titleSmall, color = BtnDeepNavy)
      Spacer(modifier = Modifier.height(8.dp))
      selected.forEachIndexed { idx, mod ->
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
          shape = RoundedCornerShape(14.dp),
          color = BtnLightBlue,
          border = BorderStroke(1.2.dp, BtnBlue),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${idx + 1}",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = BtnBlue,
              modifier = Modifier.width(20.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(mod.title, style = MaterialTheme.typography.titleSmall, color = BtnDeepNavy)
              Text(mod.description, style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
            }
            IconButton(
              onClick = {
                if (idx > 0) {
                  val m = selected.toMutableList()
                  val tmp = m[idx - 1]; m[idx - 1] = m[idx]; m[idx] = tmp
                  onChange(m)
                }
              },
              enabled = idx > 0,
            ) {
              Icon(Icons.Rounded.ArrowUpward, contentDescription = "Naikkan", tint = if (idx > 0) BtnBlue else BaleBorder, modifier = Modifier.size(18.dp))
            }
            IconButton(
              onClick = {
                if (idx < selected.lastIndex) {
                  val m = selected.toMutableList()
                  val tmp = m[idx + 1]; m[idx + 1] = m[idx]; m[idx] = tmp
                  onChange(m)
                }
              },
              enabled = idx < selected.lastIndex,
            ) {
              Icon(Icons.Rounded.ArrowDownward, contentDescription = "Turunkan", tint = if (idx < selected.lastIndex) BtnBlue else BaleBorder, modifier = Modifier.size(18.dp))
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(14.dp))
    }

    Text("Semua Modul Tersedia", style = MaterialTheme.typography.titleSmall, color = BaleTextPrimary)
    Spacer(modifier = Modifier.height(6.dp))
    DashboardModuleType.entries.forEach { mod ->
      val active = selected.contains(mod)
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp)
          .clip(RoundedCornerShape(12.dp))
          .clickable {
            val next = selected.toMutableList()
            if (active) next.remove(mod)
            else if (next.size < 3) next.add(mod)
            onChange(next)
          },
        shape = RoundedCornerShape(12.dp),
        color = BaleSurface,
        border = BorderStroke(1.dp, if (active) BtnBlue else BaleBorder),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(mod.title, style = MaterialTheme.typography.titleSmall, color = BaleTextPrimary)
            Text(mod.description, style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (active) "Dipilih" else if (selected.size < 3) "+ Tambah" else "Maks 3",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (active) BaleSuccess else BtnBlue,
          )
        }
      }
    }
  }
}

@Composable
private fun StepReadySummary(answers: OnboardingAnswers) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Spacer(modifier = Modifier.height(16.dp))
    Box(
      modifier = Modifier
        .size(68.dp)
        .clip(CircleShape)
        .background(BaleSuccessSoft),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.CheckCircle,
        contentDescription = "Siap",
        tint = BaleSuccess,
        modifier = Modifier.size(38.dp),
      )
    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = "Berandamu sudah disiapkan!",
      style = MaterialTheme.typography.headlineLarge,
      color = BtnDeepNavy,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = "Pengalaman personal #PartnerBalé siap membantu kebutuhan rumah tangga dan tujuan masa depanmu.",
      style = MaterialTheme.typography.bodyMedium,
      color = BaleTextSecondary,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(20.dp))
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = BaleSurface),
      border = BorderStroke(1.dp, BaleBorder),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SummaryItem("Status Rumah", answers.housingSituation)
        SummaryItem("Prioritas Utama", answers.priorities.joinToString(", ").ifEmpty { "Tabungan & Rumah" })
        SummaryItem("Produk BTN", answers.btnRelationship)
        SummaryItem(
          "3 Modul Beranda",
          answers.selectedModules.mapIndexed { i, m -> "${i + 1}. ${m.title}" }.joinToString("\n"),
        )
      }
    }
  }
}

@Composable
private fun SummaryItem(label: String, value: String) {
  Column {
    Text(label, style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
    Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = BaleTextPrimary)
  }
}
