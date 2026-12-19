package com.example.data

import androidx.compose.runtime.Immutable

enum class BaleTab(val label: String) {
  RUMAH("Rumah"),
  BERANDA("Beranda"),
  GOALS("Goals"),
}

enum class PersonaId(
  val displayName: String,
  val shortName: String,
  val roleTagline: String,
  val personaSummary: String,
) {
  LINDA(
    displayName = "Linda",
    shortName = "Linda",
    roleTagline = "Calon Pembeli Rumah Pertama",
    personaSummary = "Profesional muda yang sedang menyiapkan dana DP dan kesiapan KPR pertama.",
  ),
  ANTON_ANNA(
    displayName = "Anton & Anna",
    shortName = "Anton & Anna",
    roleTagline = "Pengelola Keuangan Keluarga",
    personaSummary = "Pasangan muda dengan cicilan KPR aktif serta kebutuhan tagihan rumah tangga rutin.",
  ),
  SALMA(
    displayName = "Salma",
    shortName = "Salma",
    roleTagline = "Nasabah Multi-Bank Digital",
    personaSummary = "Nasabah melek digital yang memanfaatkan balé untuk tujuan, e-Deposito, dan benefit ekstra.",
  ),
}

enum class MembershipTier(
  val title: String,
  val badgeLabel: String,
  val minPointsIllustrative: Int,
  val nextTierTarget: Int?,
  val nextTierName: String?,
  val summary: String,
) {
  BRONZE(
    title = "Bronze",
    badgeLabel = "Bronze Member",
    minPointsIllustrative = 0,
    nextTierTarget = 1500,
    nextTierName = "Silver",
    summary = "Tahap awal membangun kebiasaan menabung dan transaksi rutin di balé.",
  ),
  SILVER(
    title = "Silver",
    badgeLabel = "Silver Member",
    minPointsIllustrative = 1500,
    nextTierTarget = 4000,
    nextTierName = "Gold",
    summary = "Aktif mengelola kebutuhan rumah tangga dan konsisten menyisihkan tabungan tujuan.",
  ),
  GOLD(
    title = "Gold",
    badgeLabel = "Gold Member",
    minPointsIllustrative = 4000,
    nextTierTarget = null,
    nextTierName = null,
    summary = "Relasi jangka panjang dengan akses istimewa ke mitra properti dan gaya hidup BTN.",
  ),
}

enum class DashboardModuleType(
  val title: String,
  val description: String,
  val ctaLabel: String,
) {
  // Linda recommended
  TARGET_DANA_RUMAH(
    title = "Target Dana Rumah",
    description = "Pantau progres tabungan DP rumah pertama dan estimasi setoran bulanan.",
    ctaLabel = "Lihat Target",
  ),
  SIMULASI_KPR(
    title = "Simulasi Kemampuan KPR",
    description = "Hitung indikasi cicilan bulanan berdasarkan harga rumah dan uang muka.",
    ctaLabel = "Simulasikan KPR",
  ),
  RENCANA_MENABUNG_OTOMATIS(
    title = "Rencana Menabung Otomatis",
    description = "Atur jadwal setoran rutin untuk mempercepat tercapainya target finansial.",
    ctaLabel = "Atur Tabungan",
  ),

  // Anton & Anna recommended
  KPR_SAYA(
    title = "KPR Saya",
    description = "Ringkasan angsuran berjalan, sisa pokok pinjaman, dan jadwal jatuh tempo.",
    ctaLabel = "Lihat KPR",
  ),
  PENGELUARAN_RUMAH_TANGGA(
    title = "Pengeluaran Rumah Tangga",
    description = "Pantau total tagihan listrik, air, internet, dan pengingat jatuh tempo.",
    ctaLabel = "Kelola Pengeluaran",
  ),
  TARGET_KEUANGAN_KELUARGA(
    title = "Target Keuangan Keluarga",
    description = "Kelola dana pendidikan anak, dana darurat, dan rencana renovasi rumah.",
    ctaLabel = "Atur Target",
  ),

  // Salma recommended
  RINGKASAN_KEUANGAN(
    title = "Ringkasan Keuangan",
    description = "Ikhtisar pemasukan, pengeluaran, dan tren saldo rekening BTN-mu.",
    ctaLabel = "Lihat Insight",
  ),
  TABUNGAN_DAN_INVESTASI(
    title = "Tabungan & Investasi",
    description = "Jelajahi BTN Siap, SiMuda RumahKu, BTN Investa, dan e-Deposito.",
    ctaLabel = "Jelajahi Produk",
  ),
  BENEFIT_KHUSUS(
    title = "Benefit Khusus untukmu",
    description = "Cek saldo balé Poin, progres keanggotaan, dan penawaran mitra pilihan.",
    ctaLabel = "Lihat Benefit",
  ),
}

enum class BillCategory(val label: String) {
  PLN("Listrik / PLN"),
  PDAM("Air / PDAM"),
  INTERNET("Internet"),
  BPJS("BPJS"),
  PBB("Pajak / PBB"),
  PULSA("Pulsa & Data"),
  LAINNYA("Lainnya"),
}

enum class BillStatus(val label: String) {
  BELUM_DIBAYAR("Belum Dibayar"),
  SEGERA_JATUH_TEMPO("Segera Jatuh Tempo"),
  LUNAS("Lunas"),
}

enum class GoalCategory(val label: String) {
  DP_RUMAH("Dana DP Rumah"),
  PENDIDIKAN("Pendidikan Anak"),
  DANA_DARURAT("Dana Darurat"),
  RENOVASI("Renovasi Rumah"),
  INVESTASI("Investasi Jangka Panjang"),
  PENSIUN("Dana Pensiun"),
  KUSTOM("Tujuan Kustom"),
}

enum class GoalStatus(val label: String) {
  AKTIF("Aktif"),
  DIJEDA("Dijeda"),
  SELESAI("Tercapai"),
}

enum class QuickActionType(val title: String, val subtitle: String) {
  TRANSFER("Transfer", "Kirim ke rekening BTN atau bank lain"),
  QRIS("QRIS", "Pindai kode QR untuk pembayaran cepat"),
  BAYAR("Bayar", "Tagihan listrik, air, internet, dan lainnya"),
  TOP_UP("Top Up", "Isi ulang e-wallet, pulsa, atau paket data"),
}

@Immutable
data class BankAccount(
  val id: String,
  val productName: String,
  val accountNumberMasked: String,
  val accountNumberFull: String,
  val balance: Long,
  val isPrimary: Boolean,
  val status: String,
  val description: String,
)

@Immutable
data class HouseholdBill(
  val id: String,
  val name: String,
  val provider: String,
  val category: BillCategory,
  val customerNumber: String,
  val amount: Long,
  val dueDate: String,
  val status: BillStatus,
  val reminderEnabled: Boolean = true,
  val lastPaidDate: String? = null,
)

@Immutable
data class GoalContribution(
  val id: String,
  val date: String,
  val amount: Long,
  val note: String,
)

@Immutable
data class FinancialGoal(
  val id: String,
  val title: String,
  val category: GoalCategory,
  val targetAmount: Long,
  val currentAmount: Long,
  val targetDate: String,
  val remainingMonths: Int,
  val linkedProductId: String,
  val linkedProductName: String,
  val autoDebitEnabled: Boolean,
  val status: GoalStatus = GoalStatus.AKTIF,
  val contributions: List<GoalContribution> = emptyList(),
) {
  val remainingAmount: Long get() = (targetAmount - currentAmount).coerceAtLeast(0L)
  val progress: Float get() = if (targetAmount > 0L) (currentAmount.toFloat() / targetAmount.toFloat()).coerceIn(0f, 1f) else 0f
  val suggestedMonthly: Long get() = if (remainingMonths > 0) remainingAmount / remainingMonths else remainingAmount
}

@Immutable
data class SavingsProduct(
  val id: String,
  val name: String,
  val tagline: String,
  val badge: String,
  val purpose: String,
  val eligibility: String,
  val accountDependency: String,
  val liquidity: String,
  val termsNote: String,
  val supportsAutoDebit: Boolean,
)

@Immutable
data class KprInstallment(
  val id: String,
  val sequenceNumber: Int,
  val periodLabel: String,
  val dueDate: String,
  val amount: Long,
  val principalPart: Long,
  val interestPart: Long,
  val status: String,
  val paidDate: String? = null,
  val referenceCode: String,
)

@Immutable
data class KprSummary(
  val propertyName: String,
  val propertyAddress: String,
  val contractNumber: String,
  val originalLoan: Long,
  val remainingBalance: Long,
  val monthlyInstallment: Long,
  val nextDueDate: String,
  val remainingTenorYears: Int,
  val totalTenorYears: Int,
  val paymentStatus: String,
  val installments: List<KprInstallment>,
  val documents: List<String>,
) {
  val paidAmount: Long get() = (originalLoan - remainingBalance).coerceAtLeast(0L)
  val repaymentProgress: Float get() = if (originalLoan > 0L) (paidAmount.toFloat() / originalLoan.toFloat()).coerceIn(0f, 1f) else 0f
}

@Immutable
data class PropertyListing(
  val id: String,
  val name: String,
  val location: String,
  val developer: String,
  val price: Long,
  val estimatedDp: Long,
  val estimatedInstallment: Long,
  val specs: String,
  val categoryTag: String,
  val highlight: String,
)

@Immutable
data class InsightCategory(
  val id: String,
  val label: String,
  val amount: Long,
  val percentage: Float,
  val isIncome: Boolean,
)

@Immutable
data class RewardItem(
  val id: String,
  val title: String,
  val partner: String,
  val minTier: MembershipTier,
  val pointsCost: Int,
  val description: String,
  val category: String,
)

@Immutable
data class RedemptionRecord(
  val id: String,
  val rewardTitle: String,
  val pointsUsed: Int,
  val date: String,
  val voucherCode: String,
)

@Immutable
data class TransactionReceipt(
  val id: String,
  val title: String,
  val category: String,
  val amount: Long,
  val dateTime: String,
  val destination: String,
  val referenceNumber: String,
  val status: String = "Berhasil (Simulasi)",
)

@Immutable
data class AppNotification(
  val id: String,
  val title: String,
  val message: String,
  val time: String,
  val isRead: Boolean,
  val tag: String,
)

@Immutable
data class PromoOffer(
  val id: String,
  val title: String,
  val subtitle: String,
  val badge: String,
  val targetAction: String,
)

@Immutable
data class PersonaState(
  val id: PersonaId,
  val userName: String,
  val email: String,
  val hasExistingKpr: Boolean,
  val membershipTier: MembershipTier,
  val balePoints: Int,
  val accounts: List<BankAccount>,
  val bills: List<HouseholdBill>,
  val goals: List<FinancialGoal>,
  val kprSummary: KprSummary?,
  val monthlyIncome: Long,
  val monthlyExpense: Long,
  val insights: List<InsightCategory>,
  val enabledModules: List<DashboardModuleType>,
  val recommendedModules: List<DashboardModuleType>,
  val notifications: List<AppNotification>,
  val receipts: List<TransactionReceipt>,
  val redemptions: List<RedemptionRecord>,
  val promos: List<PromoOffer>,
)

@Immutable
data class OnboardingAnswers(
  val housingSituation: String = "Sedang menabung untuk rumah pertama",
  val priorities: List<String> = listOf("Membeli rumah pertama"),
  val activities: List<String> = listOf("Menabung secara rutin"),
  val btnRelationship: String = "Rekening tabungan BTN",
  val selectedModules: List<DashboardModuleType> = listOf(
    DashboardModuleType.TARGET_DANA_RUMAH,
    DashboardModuleType.SIMULASI_KPR,
    DashboardModuleType.RENCANA_MENABUNG_OTOMATIS,
  ),
)

sealed interface OverlayScreen {
  data object Onboarding : OverlayScreen
  data object CustomizeDashboard : OverlayScreen
  data object AccountDetails : OverlayScreen
  data class QuickAction(val type: QuickActionType) : OverlayScreen
  data class BillPayment(val billId: String) : OverlayScreen
  data object AddRecurringBill : OverlayScreen
  data object AllFeatures : OverlayScreen
  data object CreateGoal : OverlayScreen
  data class GoalDetail(val goalId: String) : OverlayScreen
  data object KprSimulator : OverlayScreen
  data class InstallmentDetail(val installmentId: String) : OverlayScreen
  data class PropertyDetail(val propertyId: String) : OverlayScreen
  data class ProductDetail(val productId: String) : OverlayScreen
  data object Membership : OverlayScreen
  data object Notifications : OverlayScreen
  data object ReceiptsHistory : OverlayScreen
  data object InsightDetail : OverlayScreen
}

@Immutable
data class BaleUiState(
  val activeTab: BaleTab = BaleTab.BERANDA,
  val activePersonaId: PersonaId = PersonaId.LINDA,
  val personas: Map<PersonaId, PersonaState> = emptyMap(),
  val overlayStack: List<OverlayScreen> = emptyList(),
  val hideBalance: Boolean = false,
  val showPersonaSheet: Boolean = false,
  val hasCompletedOnboarding: Boolean = true,
  val onboardingStep: Int = 0,
  val onboardingAnswers: OnboardingAnswers = OnboardingAnswers(),
  val snackbarMessage: String? = null,
) {
  val currentPersona: PersonaState
    get() = personas.getValue(activePersonaId)

  val currentOverlay: OverlayScreen?
    get() = overlayStack.lastOrNull()
}
