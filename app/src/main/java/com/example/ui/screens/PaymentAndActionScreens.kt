package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReceiptLong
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.BaleTab
import com.example.data.BillCategory
import com.example.data.BillStatus
import com.example.data.PersonaState
import com.example.data.QuickActionType
import com.example.data.TransactionReceipt
import com.example.data.formatRupiah
import com.example.ui.components.InfoPill
import com.example.ui.components.SectionHeader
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
import com.example.ui.theme.BtnBlue
import com.example.ui.theme.BtnDeepNavy
import com.example.ui.theme.BtnLightBlue
import com.example.ui.theme.BtnRed

@Composable
fun BillPaymentFlowScreen(
  persona: PersonaState,
  billId: String,
  onPayBill: (String, String, Long) -> TransactionReceipt?,
  onToggleReminder: (String) -> Unit,
  onDownloadReceipt: (String) -> Unit,
  onBack: () -> Unit,
) {
  val bill = persona.bills.firstOrNull { it.id == billId } ?: persona.bills.firstOrNull()
  if (bill == null) {
    onBack(); return
  }
  // 0: Input/Details, 1: Review & Confirm, 2: Receipt Success
  var step by remember { mutableIntStateOf(0) }
  var customerNumber by remember(bill.id) { mutableStateOf(bill.customerNumber) }
  var amountText by remember(bill.id) { mutableStateOf(bill.amount.toString()) }
  var receipt by remember { mutableStateOf<TransactionReceipt?>(null) }
  var isProcessing by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()

  BackHandler {
    if (step == 1) step = 0 else onBack()
  }

  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(
      title = if (step == 2) "Bukti Pembayaran" else bill.name,
      subtitle = bill.provider,
      onBack = { if (step == 1) step = 0 else onBack() },
    )

    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      when (step) {
        0 -> {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = BaleSurface),
            border = BorderStroke(1.dp, BaleBorder),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("Detail Tagihan", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
                InfoPill(
                  text = bill.status.label,
                  color = if (bill.status == BillStatus.LUNAS) BaleSuccess else BtnBlue,
                  bgColor = if (bill.status == BillStatus.LUNAS) BaleSuccessSoft else BtnLightBlue,
                )
              }
              OutlinedTextField(
                value = customerNumber,
                onValueChange = { customerNumber = it },
                label = { Text("Nomor Pelanggan / ID Meter") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth().testTag("bill_customer_number_input"),
              )
              OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter(Char::isDigit) },
                label = { Text("Nominal Pembayaran (Rp)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth().testTag("bill_amount_input"),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("Pengingat Jatuh Tempo", style = MaterialTheme.typography.titleSmall, color = BaleTextPrimary)
                  Text("Aktif setiap sebelum ${bill.dueDate}", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
                }
                Switch(
                  checked = bill.reminderEnabled,
                  onCheckedChange = { onToggleReminder(bill.id) },
                  colors = SwitchDefaults.colors(checkedTrackColor = BtnBlue),
                )
              }
            }
          }
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = BtnLightBlue),
          ) {
            Text(
              text = "Semua pembayaran di prototipe ini bersifat simulasi dan tidak terhubung ke sistem perbankan atau penyedia tagihan sungguhan.",
              style = MaterialTheme.typography.bodySmall,
              color = BtnDeepNavy,
              modifier = Modifier.padding(12.dp),
            )
          }
          Button(
            onClick = { step = 1 },
            enabled = customerNumber.isNotBlank() && (amountText.toLongOrNull() ?: 0L) > 0L,
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("bill_review_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
          ) {
            Text("Lanjut Tinjau Pembayaran", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
          }
        }

        1 -> {
          val parsedAmount = amountText.toLongOrNull() ?: bill.amount
          val primaryAcc = persona.accounts.firstOrNull { it.isPrimary } ?: persona.accounts.first()
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = BaleSurface),
            border = BorderStroke(1.dp, BaleBorder),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("Konfirmasi Pembayaran (Simulasi)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
              HorizontalDivider(color = BaleDivider)
              DetailRow("Layanan", bill.name)
              DetailRow("Penyedia", bill.provider)
              DetailRow("No. Pelanggan", customerNumber)
              DetailRow("Sumber Dana", "${primaryAcc.productName} (${formatRupiah(primaryAcc.balance)})")
              DetailRow("Biaya Admin", "Rp0 (Simulasi)")
              HorizontalDivider(color = BaleDivider)
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total Pembayaran", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
                Text(formatRupiah(parsedAmount), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BtnBlue)
              }
            }
          }
          Button(
            onClick = {
              if (!isProcessing) {
                isProcessing = true
                scope.launch {
                  delay(1200L)
                  receipt = onPayBill(bill.id, customerNumber, parsedAmount)
                  isProcessing = false
                  step = 2
                }
              }
            },
            enabled = !isProcessing,
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("bill_confirm_pay_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
          ) {
            if (isProcessing) {
              CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Memproses Pembayaran...", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            } else {
              Text("Konfirmasi & Bayar (Simulasi)", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
          }
        }

        else -> {
          val r = receipt
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
              modifier = Modifier.size(72.dp).clip(CircleShape).background(BaleSuccessSoft),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = "Berhasil", tint = BaleSuccess, modifier = Modifier.size(42.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("Pembayaran Berhasil!", style = MaterialTheme.typography.headlineMedium, color = BtnDeepNavy)
            Text("Status simulasi • +50 balé Poin", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = BaleSuccess)
            Spacer(modifier = Modifier.height(16.dp))
            if (r != null) {
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = BaleSurface),
                border = BorderStroke(1.dp, BaleBorder),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  DetailRow("No. Referensi", r.referenceNumber)
                  DetailRow("Waktu", r.dateTime)
                  DetailRow("Tujuan", r.destination)
                  DetailRow("Total", formatRupiah(r.amount))
                  DetailRow("Status", r.status)
                }
              }
              Spacer(modifier = Modifier.height(14.dp))
              OutlinedButton(
                onClick = { onDownloadReceipt(r.referenceNumber) },
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BtnBlue.copy(alpha = 0.4f)),
              ) {
                Icon(Icons.Rounded.Download, contentDescription = null, tint = BtnBlue, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Unduh Bukti (Simulasi)", color = BtnBlue)
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
              onClick = onBack,
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("bill_done_button"),
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
            ) {
              Text("Kembali ke Beranda", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
          }
        }
      }
    }
  }
}

@Composable
fun AddRecurringBillScreen(
  onSave: (String, String, BillCategory, String, Long, String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  var name by remember { mutableStateOf("") }
  var provider by remember { mutableStateOf("") }
  var category by remember { mutableStateOf(BillCategory.PLN) }
  var customerNumber by remember { mutableStateOf("") }
  var amountText by remember { mutableStateOf("250000") }
  var dueDate by remember { mutableStateOf("25 Des 2026") }

  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(title = "Tambah Tagihan Rutin", onBack = onBack)
    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("Pilih Kategori", style = MaterialTheme.typography.titleSmall, color = BtnDeepNavy)
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        BillCategory.entries.forEach { cat ->
          val active = cat == category
          Surface(
            modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable { category = cat },
            shape = RoundedCornerShape(999.dp),
            color = if (active) BtnBlue else BaleSurface,
            border = BorderStroke(1.dp, if (active) BtnBlue else BaleBorder),
          ) {
            Text(
              cat.label,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = if (active) Color.White else BaleTextPrimary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
          }
        }
      }

      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Nama Tagihan (contoh: Iuran Air)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = provider,
        onValueChange = { provider = it },
        label = { Text("Penyedia Layanan") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = customerNumber,
        onValueChange = { customerNumber = it },
        label = { Text("Nomor Pelanggan") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = amountText,
        onValueChange = { amountText = it.filter(Char::isDigit) },
        label = { Text("Estimasi Nominal (Rp)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = dueDate,
        onValueChange = { dueDate = it },
        label = { Text("Tanggal Jatuh Tempo") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(modifier = Modifier.height(6.dp))
      Button(
        onClick = {
          onSave(
            name.ifBlank { category.label },
            provider,
            category,
            customerNumber.ifBlank { "1002003004" },
            amountText.toLongOrNull() ?: 250_000L,
            dueDate,
          )
        },
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_recurring_bill_button"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
      ) {
        Text("Simpan Pengingat Tagihan", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
      }
    }
  }
}

@Composable
fun QuickActionFlowScreen(
  persona: PersonaState,
  type: QuickActionType,
  onExecute: (QuickActionType, String, Long, String) -> TransactionReceipt,
  onOpenBill: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  var destination by remember {
    mutableStateOf(
      when (type) {
        QuickActionType.TRANSFER -> "BTN 00041 ••••• 2210"
        QuickActionType.QRIS -> "Merchant Mitra balé (Simulasi)"
        QuickActionType.TOP_UP -> "e-Wallet • 081288994411"
        QuickActionType.BAYAR -> ""
      }
    )
  }
  var amountText by remember { mutableStateOf("150000") }
  var note by remember { mutableStateOf("") }
  var receipt by remember { mutableStateOf<TransactionReceipt?>(null) }
  var isProcessing by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()

  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(title = type.title, subtitle = type.subtitle, onBack = onBack)

    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      if (type == QuickActionType.BAYAR && receipt == null) {
        Text("Pilih Tagihan Rumah Tangga", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
        persona.bills.forEach { bill ->
          Card(
            modifier = Modifier.fillMaxWidth().clickable { onOpenBill(bill.id) },
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = BaleSurface),
            border = BorderStroke(1.dp, BaleBorder),
          ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
              Column(modifier = Modifier.weight(1f)) {
                Text(bill.name, style = MaterialTheme.typography.titleSmall, color = BtnDeepNavy)
                Text("${bill.provider} • Jatuh tempo ${bill.dueDate}", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
              }
              Text(formatRupiah(bill.amount), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnBlue)
            }
          }
        }
      } else if (receipt == null) {
        if (type == QuickActionType.QRIS) {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = BaleSurface),
            border = BorderStroke(1.dp, BaleBorder),
          ) {
            Column(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
              Box(
                modifier = Modifier.size(150.dp).clip(RoundedCornerShape(16.dp)).background(BtnLightBlue),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.QrCode2, contentDescription = "QRIS Simulasi", tint = BtnDeepNavy, modifier = Modifier.size(100.dp))
              }
              Spacer(modifier = Modifier.height(10.dp))
              Text("Pemindaian QRIS Simulasi", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
              Text("Tidak mengaktifkan kamera pada mode demo ini.", style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary, textAlign = TextAlign.Center)
            }
          }
        }

        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = BaleSurface),
          border = BorderStroke(1.dp, BaleBorder),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
              value = destination,
              onValueChange = { destination = it },
              label = { Text(if (type == QuickActionType.TRANSFER) "Rekening Tujuan" else "Tujuan / Merchant") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
              value = amountText,
              onValueChange = { amountText = it.filter(Char::isDigit) },
              label = { Text("Nominal (Rp)") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(50_000L, 150_000L, 500_000L).forEach { quick ->
                Surface(
                  modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable { amountText = quick.toString() },
                  shape = RoundedCornerShape(10.dp),
                  color = BtnLightBlue,
                ) {
                  Text(
                    text = formatRupiah(quick),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = BtnBlue,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp),
                  )
                }
              }
            }
            OutlinedTextField(
              value = note,
              onValueChange = { note = it },
              label = { Text("Catatan (opsional)") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }

        Button(
          onClick = {
            val amt = amountText.toLongOrNull() ?: 0L
            if (amt > 0L && !isProcessing) {
              isProcessing = true
              scope.launch {
                delay(1200L)
                receipt = onExecute(type, destination, amt, note)
                isProcessing = false
              }
            }
          },
          enabled = (amountText.toLongOrNull() ?: 0L) > 0L && !isProcessing,
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("quick_action_submit_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
        ) {
          if (isProcessing) {
            CircularProgressIndicator(
              color = Color.White,
              strokeWidth = 2.dp,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Memproses ${type.title}...", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
          } else {
            Text("Proses ${type.title} (Simulasi)", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
          }
        }
      } else {
        val r = receipt!!
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
          Box(modifier = Modifier.size(68.dp).clip(CircleShape).background(BaleSuccessSoft), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BaleSuccess, modifier = Modifier.size(40.dp))
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text("${type.title} Berhasil (Simulasi)", style = MaterialTheme.typography.headlineMedium, color = BtnDeepNavy)
          Text("+30 balé Poin ditambahkan", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = BaleSuccess)
          Spacer(modifier = Modifier.height(14.dp))
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BaleSurface),
            border = BorderStroke(1.dp, BaleBorder),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              DetailRow("Referensi", r.referenceNumber)
              DetailRow("Tujuan", r.destination)
              DetailRow("Nominal", formatRupiah(r.amount))
              DetailRow("Status", r.status)
            }
          }
          Spacer(modifier = Modifier.height(14.dp))
          Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BtnBlue),
          ) {
            Text("Selesai", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
          }
        }
      }
    }
  }
}

@Composable
fun AccountDetailsScreen(
  persona: PersonaState,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(title = "Rekening Saya", subtitle = "${persona.accounts.size} rekening simulasi", onBack = onBack)
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      persona.accounts.forEach { acc ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = BaleSurface),
          border = BorderStroke(1.dp, if (acc.isPrimary) BtnBlue else BaleBorder),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = BtnBlue, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(acc.productName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
              }
              InfoPill(text = if (acc.isPrimary) "Utama" else acc.status, color = BtnBlue, bgColor = BtnLightBlue)
            }
            Text(acc.accountNumberFull, style = MaterialTheme.typography.bodyMedium, color = BaleTextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Saldo Tersedia (Simulasi)", style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
            Text(formatRupiah(acc.balance), style = MaterialTheme.typography.headlineMedium, color = BtnBlue)
            Text(acc.description, style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
          }
        }
      }
      Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = BtnLightBlue)) {
        Text(
          "balé by BTN hanya menampilkan data rekening BTN yang terhubung. Rekening di bank lain tidak diintegrasikan secara otomatis.",
          style = MaterialTheme.typography.bodySmall,
          color = BtnDeepNavy,
          modifier = Modifier.padding(12.dp),
        )
      }
    }
  }
}

@Composable
fun AllFeaturesScreen(
  onQuickAction: (QuickActionType) -> Unit,
  onOpenAccountDetails: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onOpenSimulator: () -> Unit,
  onOpenMembership: () -> Unit,
  onNavigateTab: (BaleTab) -> Unit,
  onShowDemoInfo: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  val sections: List<Pair<String, List<Pair<String, () -> Unit>>>> = listOf(
    "Perbankan & Transaksi" to listOf(
      "Informasi Rekening" to onOpenAccountDetails,
      "Transfer" to { onQuickAction(QuickActionType.TRANSFER) },
      "QRIS" to { onQuickAction(QuickActionType.QRIS) },
      "Bayar Tagihan" to { onQuickAction(QuickActionType.BAYAR) },
      "Top Up" to { onQuickAction(QuickActionType.TOP_UP) },
      "Transaksi Tanpa Kartu (Simulasi)" to { onShowDemoInfo("Fitur tarik tunai tanpa kartu akan tersedia pada layanan resmi BTN.") },
    ),
    "Tabungan & Pertumbuhan Finansial" to listOf(
      "BTN Batara" to { onOpenProduct("btn_batara") },
      "BTN Siap" to { onOpenProduct("btn_siap") },
      "BTN Investa" to { onOpenProduct("btn_investa") },
      "SiMuda RumahKu" to { onOpenProduct("simuda_rumahku") },
      "e-Deposito" to { onOpenProduct("e_deposito") },
      "Target Tabungan (Goals)" to { onNavigateTab(BaleTab.GOALS); onBack() },
    ),
    "Hunian & Properti" to listOf(
      "balé Properti" to { onNavigateTab(BaleTab.RUMAH); onBack() },
      "Informasi KPR" to { onNavigateTab(BaleTab.RUMAH); onBack() },
      "Simulasi Cicilan KPR" to onOpenSimulator,
    ),
    "Gaya Hidup & Ekosistem" to listOf(
      "balé Poin & Keanggotaan" to onOpenMembership,
      "Layanan Merchant (Konsep)" to { onShowDemoInfo("Katalog merchant mitra balé ditampilkan dalam bentuk simulasi.") },
      "balé 3S (Konsep)" to { onShowDemoInfo("Program edukasi dan ekosistem perumahan balé 3S (simulasi).") },
      "balé Community (Konsep)" to { onShowDemoInfo("Komunitas nasabah dan webinar finansial (konsep prototipe).") },
    ),
  )

  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(title = "Semua Fitur", subtitle = "Direktori layanan balé by BTN", onBack = onBack)
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      sections.forEach { (title, items) ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = BaleSurface),
          border = BorderStroke(1.dp, BaleBorder),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SectionHeader(title = title)
            Spacer(modifier = Modifier.height(4.dp))
            items.forEachIndexed { i, (label, action) ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .clickable(onClick = action)
                  .padding(vertical = 10.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(label, style = MaterialTheme.typography.bodyLarge, color = BaleTextPrimary)
                Text("Buka", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BtnBlue)
              }
              if (i < items.lastIndex) HorizontalDivider(color = BaleDivider)
            }
          }
        }
      }
    }
  }
}

@Composable
fun NotificationsScreen(
  persona: PersonaState,
  onMarkAllRead: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(
      title = "Notifikasi",
      subtitle = "Pengingat tagihan, KPR, dan tujuan",
      onBack = onBack,
      trailing = {
        Surface(
          modifier = Modifier.padding(end = 8.dp).clip(RoundedCornerShape(999.dp)).clickable(onClick = onMarkAllRead),
          shape = RoundedCornerShape(999.dp),
          color = BtnLightBlue,
        ) {
          Text("Tandai Dibaca", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BtnBlue, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
        }
      },
    )
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      persona.notifications.forEach { n ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = if (n.isRead) BaleSurface else BtnLightBlue.copy(alpha = 0.7f)),
          border = BorderStroke(1.dp, if (n.isRead) BaleBorder else BtnBlue.copy(alpha = 0.3f)),
        ) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = if (n.isRead) BaleTextSecondary else BtnBlue, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                InfoPill(text = n.tag, color = BtnBlue, bgColor = BaleSurface)
                Text(n.time, style = MaterialTheme.typography.labelSmall, color = BaleTextSecondary)
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(n.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
              Text(n.message, style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
            }
          }
        }
      }
    }
  }
}

@Composable
fun ReceiptsHistoryScreen(
  persona: PersonaState,
  onDownload: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  Column(modifier = Modifier.fillMaxSize().background(BaleBackground)) {
    SubScreenTopBar(title = "Bukti & Riwayat Transaksi", subtitle = "Catatan transaksi simulasi", onBack = onBack)
    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      persona.receipts.forEach { r ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = BaleSurface),
          border = BorderStroke(1.dp, BaleBorder),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = BtnBlue, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(r.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BtnDeepNavy)
              }
              InfoPill(text = r.category, color = BtnBlue, bgColor = BtnLightBlue)
            }
            DetailRow("Nominal", formatRupiah(r.amount))
            DetailRow("Tujuan", r.destination)
            DetailRow("Waktu", r.dateTime)
            DetailRow("Referensi", r.referenceNumber)
            OutlinedButton(
              onClick = { onDownload(r.referenceNumber) },
              modifier = Modifier.fillMaxWidth().height(38.dp),
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, BtnBlue.copy(alpha = 0.3f)),
              contentPadding = PaddingValues(vertical = 4.dp),
            ) {
              Icon(Icons.Rounded.Download, contentDescription = null, tint = BtnBlue, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Unduh Bukti (Simulasi)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BtnBlue)
            }
          }
        }
      }
    }
  }
}

@Composable
fun DetailRow(label: String, value: String) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(label, style = MaterialTheme.typography.bodySmall, color = BaleTextSecondary)
    Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = BaleTextPrimary, textAlign = TextAlign.End)
  }
}
