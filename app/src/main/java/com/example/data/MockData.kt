package com.example.data

import java.text.NumberFormat
import java.util.Locale

private val indonesiaLocale = Locale("id", "ID")

fun formatRupiah(amount: Long, showPlus: Boolean = false): String {
  val nf = NumberFormat.getNumberInstance(indonesiaLocale)
  val abs = kotlin.math.abs(amount)
  val formatted = nf.format(abs)
  return when {
    amount < 0 -> "-Rp$formatted"
    showPlus && amount > 0 -> "+Rp$formatted"
    else -> "Rp$formatted"
  }
}

fun formatCompactRupiah(amount: Long): String {
  val abs = kotlin.math.abs(amount)
  val prefix = if (amount < 0) "-Rp" else "Rp"
  return when {
    abs >= 1_000_000_000L -> String.format(indonesiaLocale, "%s%.1f M", prefix, abs / 1_000_000_000.0)
    abs >= 1_000_000L -> {
      val jt = abs / 1_000_000.0
      if (jt % 1.0 == 0.0) "${prefix}${jt.toLong()} jt"
      else String.format(indonesiaLocale, "%s%.1f jt", prefix, jt)
    }
    abs >= 1_000L -> "${prefix}${abs / 1_000L} rb"
    else -> "$prefix$abs"
  }
}

object MockData {

  val btnSavingsProducts: List<SavingsProduct> = listOf(
    SavingsProduct(
      id = "btn_batara",
      name = "BTN Batara",
      tagline = "Rekening utama transaksi dan kebutuhan rumah tangga harian.",
      badge = "Transaksi",
      purpose = "Menampung dana operasional, pembayaran tagihan rutin, transfer, dan pengelolaan arus kas bulanan.",
      eligibility = "WNI perorangan dengan identitas e-KTP aktif. Pembukaan dapat dilakukan melalui balé atau kantor cabang BTN.",
      accountDependency = "Rekening induk untuk transaksi pembayaran dan sumber dana fitur tabungan berencana.",
      liquidity = "Likuid tinggi — penarikan dan transfer dapat dilakukan kapan saja sesuai ketentuan rekening.",
      termsNote = "Biaya administrasi, setoran awal, dan tingkat bunga mengikuti ketentuan produk BTN yang berlaku.",
      supportsAutoDebit = true,
    ),
    SavingsProduct(
      id = "btn_siap",
      name = "BTN Siap",
      tagline = "Tabungan berencana rutin untuk target pendidikan, renovasi, atau dana masa depan.",
      badge = "Nabung Rutin",
      purpose = "Membantu membangun disiplin menabung bulanan dengan setoran terjadwal untuk tujuan jangka menengah hingga panjang.",
      eligibility = "Memiliki rekening tabungan BTN aktif (seperti BTN Batara) sebagai rekening sumber dana.",
      accountDependency = "Terhubung ke rekening sumber BTN untuk pendebetan otomatis sesuai jadwal yang disetujui.",
      liquidity = "Terbatas selama jangka waktu rencana — pencairan sebelum jatuh tempo dapat mengikuti syarat & ketentuan.",
      termsNote = "Persyaratan jangka waktu, setoran minimum, serta ketentuan biaya mengikuti kebijakan resmi BTN.",
      supportsAutoDebit = true,
    ),
    SavingsProduct(
      id = "simuda_rumahku",
      name = "SiMuda RumahKu",
      tagline = "Tabungan persiapan rumah pertama untuk generasi muda.",
      badge = "Fokus Rumah",
      purpose = "Mendukung nasabah muda mengumpulkan dana uang muka (DP) dan biaya persiapan kepemilikan hunian pertama.",
      eligibility = "Ditujukan bagi nasabah muda sesuai rentang usia dan kriteria program yang berlaku di BTN.",
      accountDependency = "Dapat dihubungkan dengan rekening tabungan BTN sebagai sumber setoran rutin.",
      liquidity = "Terkonsep untuk tujuan hunian — fleksibilitas penarikan mengikuti ketentuan spesifik program.",
      termsNote = "Informasi suku bunga, batas setoran, dan insentif KPR harus dikonfirmasi pada ketentuan resmi BTN.",
      supportsAutoDebit = true,
    ),
    SavingsProduct(
      id = "btn_investa",
      name = "BTN Investa",
      tagline = "Wadah penyimpanan dana bernilai lebih untuk pengembangan aset jangka panjang.",
      badge = "Pengembangan",
      purpose = "Mendukung pengelolaan likuiditas dan cadangan dana nasabah yang ingin mengoptimalkan alokasi simpanan.",
      eligibility = "Nasabah perorangan BTN yang memenuhi ketentuan saldo dan verifikasi rekening.",
      accountDependency = "Dapat berdiri berdampingan dengan BTN Batara sebagai rekening tujuan atau sumber dana.",
      liquidity = "Fleksibel dengan ketentuan saldo dan tiering yang berlaku pada produk simpanan.",
      termsNote = "Detail biaya layanan dan perhitungan imbal hasil mengacu pada lembar informasi produk resmi BTN.",
      supportsAutoDebit = false,
    ),
    SavingsProduct(
      id = "e_deposito",
      name = "e-Deposito",
      tagline = "Simpanan berjangka digital langsung dari aplikasi balé.",
      badge = "Berjangka",
      purpose = "Mengalokasikan dana menganggur atau cadangan darurat tertentu dalam jangka waktu tetap secara digital.",
      eligibility = "Nasabah BTN yang memiliki rekening sumber dana aktif dan akses balé by BTN.",
      accountDependency = "Wajib terhubung dengan rekening BTN aktif untuk penempatan dan pencairan saat jatuh tempo.",
      liquidity = "Rendah selama tenor — pencairan sebelum jatuh tempo dapat menimbulkan penyesuaian sesuai ketentuan.",
      termsNote = "Pilihan tenor, nominal penempatan, dan suku bunga mengikuti suku bunga berjalan serta penjaminan LPS.",
      supportsAutoDebit = false,
    ),
  )

  val propertyListings: List<PropertyListing> = listOf(
    PropertyListing(
      id = "prop_1",
      name = "Klaster Harmoni Serpong — Tipe 45/90",
      location = "Tangerang Selatan, Banten",
      developer = "Mitra Pengembang BTN (Simulasi)",
      price = 780_000_000L,
      estimatedDp = 117_000_000L,
      estimatedInstallment = 5_850_000L,
      specs = "2 KT • 1 KM • 1 Carport • LT 90 m² / LB 45 m²",
      categoryTag = "Rumah Pertama",
      highlight = "Dekat akses KRL dan tol, cocok untuk profesional muda maupun keluarga baru.",
    ),
    PropertyListing(
      id = "prop_2",
      name = "Graha Asri Cibubur — Tipe 60/105",
      location = "Depok, Jawa Barat",
      developer = "Mitra Pengembang BTN (Simulasi)",
      price = 950_000_000L,
      estimatedDp = 142_500_000L,
      estimatedInstallment = 7_150_000L,
      specs = "3 KT • 2 KM • 2 Carport • LT 105 m² / LB 60 m²",
      categoryTag = "Keluarga",
      highlight = "Kawasan hijau dengan fasilitas taman bermain dan dekat sekolah.",
    ),
    PropertyListing(
      id = "prop_3",
      name = "Apartemen Transit Bekasi — Studio+",
      location = "Bekasi Timur, Jawa Barat",
      developer = "Mitra Pengembang BTN (Simulasi)",
      price = 490_000_000L,
      estimatedDp = 73_500_000L,
      estimatedInstallment = 3_680_000L,
      specs = "1 KT • 1 KM • Semi Furnished • LB 32 m²",
      categoryTag = "Terjangkau",
      highlight = "Terintegrasi transportasi publik, praktis untuk komuter ibu kota.",
    ),
  )

  val rewardCatalog: List<RewardItem> = listOf(
    RewardItem(
      id = "rew_1",
      title = "Voucher Belanja Kebutuhan Rumah Rp25.000",
      partner = "Mitra Minimarket (Simulasi)",
      minTier = MembershipTier.BRONZE,
      pointsCost = 350,
      description = "Potongan belanja bulanan rumah tangga untuk member balé.",
      category = "Rumah Tangga",
    ),
    RewardItem(
      id = "rew_2",
      title = "Diskon Biaya Admin Tagihan PLN/PDAM",
      partner = "balé by BTN (Simulasi)",
      minTier = MembershipTier.BRONZE,
      pointsCost = 200,
      description = "Penghematan untuk transaksi pembayaran kebutuhan rumah rutin.",
      category = "Perbankan",
    ),
    RewardItem(
      id = "rew_3",
      title = "Voucher Perlengkapan Rumah Rp75.000",
      partner = "Mitra Furnitur (Simulasi)",
      minTier = MembershipTier.SILVER,
      pointsCost = 850,
      description = "Dukung penataan rumah pertama dan kebutuhan renovasi ringan.",
      category = "Properti",
    ),
    RewardItem(
      id = "rew_4",
      title = "Akses Webinar Perencanaan KPR & Keuangan",
      partner = "balé Community (Simulasi)",
      minTier = MembershipTier.SILVER,
      pointsCost = 300,
      description = "Sesi edukasi eksklusif bersama praktisi finansial dan properti.",
      category = "Edukasi",
    ),
    RewardItem(
      id = "rew_5",
      title = "Voucher Renovasi & Interior Rp250.000",
      partner = "Mitra Home Living (Simulasi)",
      minTier = MembershipTier.GOLD,
      pointsCost = 1600,
      description = "Privilege khusus member Gold untuk kebutuhan peningkatan kualitas hunian.",
      category = "Gold Exclusive",
    ),
    RewardItem(
      id = "rew_6",
      title = "Prioritas Konsultasi Properti & KPR",
      partner = "Layanan Mitra BTN (Simulasi)",
      minTier = MembershipTier.GOLD,
      pointsCost = 500,
      description = "Jadwal konsultasi cepat sesuai ketersediaan layanan di kantor cabang pilihan.",
      category = "Gold Exclusive",
    ),
  )

  fun initialPersonas(): Map<PersonaId, PersonaState> = mapOf(
    PersonaId.LINDA to buildLinda(),
    PersonaId.ANTON_ANNA to buildAntonAnna(),
    PersonaId.SALMA to buildSalma(),
  )

  private fun buildLinda(): PersonaState {
    val recommended = listOf(
      DashboardModuleType.TARGET_DANA_RUMAH,
      DashboardModuleType.SIMULASI_KPR,
      DashboardModuleType.RENCANA_MENABUNG_OTOMATIS,
    )
    return PersonaState(
      id = PersonaId.LINDA,
      userName = "Linda",
      email = "linda.pratama@contoh.id",
      hasExistingKpr = false,
      membershipTier = MembershipTier.BRONZE,
      balePoints = 920,
      accounts = listOf(
        BankAccount(
          id = "acc_linda_1",
          productName = "BTN Batara",
          accountNumberMasked = "•••• •••• 4821",
          accountNumberFull = "00014 01 50 04821 9",
          balance = 28_500_000L,
          isPrimary = true,
          status = "Aktif",
          description = "Rekening utama kebutuhan rutin & tabungan rumah",
        ),
        BankAccount(
          id = "acc_linda_2",
          productName = "SiMuda RumahKu",
          accountNumberMasked = "•••• •••• 7109",
          accountNumberFull = "00014 01 62 07109 3",
          balance = 28_000_000L,
          isPrimary = false,
          status = "Aktif",
          description = "Tabungan persiapan uang muka rumah pertama",
        ),
      ),
      bills = listOf(
        HouseholdBill(
          id = "bill_l_1",
          name = "Listrik / PLN (Token)",
          provider = "PLN Prabayar",
          category = BillCategory.PLN,
          customerNumber = "53871029384",
          amount = 350_000L,
          dueDate = "28 Des 2026",
          status = BillStatus.SEGERA_JATUH_TEMPO,
        ),
        HouseholdBill(
          id = "bill_l_2",
          name = "Internet Kos / Rumah",
          provider = "Biznet Home",
          category = BillCategory.INTERNET,
          customerNumber = "88001234912",
          amount = 325_000L,
          dueDate = "25 Des 2026",
          status = BillStatus.BELUM_DIBAYAR,
        ),
        HouseholdBill(
          id = "bill_l_3",
          name = "BPJS Kesehatan",
          provider = "BPJS Kelas 1",
          category = BillCategory.BPJS,
          customerNumber = "0001928374651",
          amount = 150_000L,
          dueDate = "10 Des 2026",
          status = BillStatus.LUNAS,
          lastPaidDate = "09 Des 2026",
        ),
        HouseholdBill(
          id = "bill_l_4",
          name = "Pulsa & Paket Data",
          provider = "Telkomsel Halo",
          category = BillCategory.PULSA,
          customerNumber = "081288994411",
          amount = 120_000L,
          dueDate = "02 Jan 2027",
          status = BillStatus.BELUM_DIBAYAR,
        ),
      ),
      goals = listOf(
        FinancialGoal(
          id = "goal_l_1",
          title = "DP Rumah Pertama",
          category = GoalCategory.DP_RUMAH,
          targetAmount = 100_000_000L,
          currentAmount = 28_000_000L,
          targetDate = "Desember 2028",
          remainingMonths = 24,
          linkedProductId = "simuda_rumahku",
          linkedProductName = "SiMuda RumahKu",
          autoDebitEnabled = true,
          contributions = listOf(
            GoalContribution("c1", "01 Des 2026", 3_000_000L, "Setoran rutin bulanan"),
            GoalContribution("c2", "01 Nov 2026", 3_000_000L, "Setoran rutin bulanan"),
            GoalContribution("c3", "15 Okt 2026", 2_000_000L, "Tambahan bonus proyek"),
          ),
        ),
        FinancialGoal(
          id = "goal_l_2",
          title = "Dana Darurat Awal",
          category = GoalCategory.DANA_DARURAT,
          targetAmount = 30_000_000L,
          currentAmount = 12_500_000L,
          targetDate = "Desember 2027",
          remainingMonths = 12,
          linkedProductId = "btn_batara",
          linkedProductName = "BTN Batara",
          autoDebitEnabled = false,
          contributions = listOf(
            GoalContribution("c4", "05 Des 2026", 1_500_000L, "Sisihan gaji Desember"),
          ),
        ),
      ),
      kprSummary = null,
      monthlyIncome = 11_500_000L,
      monthlyExpense = 7_650_000L,
      insights = listOf(
        InsightCategory("i1", "Gaji & Pendapatan BTN", 11_500_000L, 1.0f, true),
        InsightCategory("i2", "Setoran Tabungan DP", 3_000_000L, 0.39f, false),
        InsightCategory("i3", "Kebutuhan & Tagihan", 1_950_000L, 0.25f, false),
        InsightCategory("i4", "Transportasi & Harian", 1_650_000L, 0.22f, false),
        InsightCategory("i5", "Gaya Hidup", 1_050_000L, 0.14f, false),
      ),
      enabledModules = recommended,
      recommendedModules = recommended,
      notifications = listOf(
        AppNotification("n1", "Setoran DP Rumah Tercatat", "Setoran simulasi Rp3.000.000 ke DP Rumah Pertama berhasil ditambahkan.", "2 jam lalu", false, "Goals"),
        AppNotification("n2", "Pengingat Tagihan Internet", "Tagihan Internet Biznet Home jatuh tempo pada 25 Des 2026.", "1 hari lalu", false, "Tagihan"),
        AppNotification("n3", "Progres Menuju Silver Member", "Tinggal 580 balé Poin lagi untuk membuka benefit Silver Member (ilustrasi).", "3 hari lalu", true, "Loyalty"),
      ),
      receipts = listOf(
        TransactionReceipt("r1", "Setoran SiMuda RumahKu", "Tabungan Tujuan", 3_000_000L, "01 Des 2026 • 09:15", "DP Rumah Pertama", "BAL-20261201-8812"),
        TransactionReceipt("r2", "Pembayaran BPJS Kesehatan", "Tagihan Rumah", 150_000L, "09 Des 2026 • 14:22", "0001928374651", "BAL-20261209-4410"),
      ),
      redemptions = listOf(),
      promos = listOf(
        PromoOffer("p1", "Mulai Persiapan DP Lebih Ringan", "Pelajari skema SiMuda RumahKu dan simulasi KPR rumah pertamamu.", "Untukmu", "OPEN_RUMAH"),
        PromoOffer("p2", "Checklist Pembeli Rumah Pertama", "Panduan ringkas tahapan pengajuan KPR dari tabungan hingga akad.", "Edukasi", "OPEN_SIMULATOR"),
      ),
    )
  }

  private fun buildAntonAnna(): PersonaState {
    val recommended = listOf(
      DashboardModuleType.KPR_SAYA,
      DashboardModuleType.PENGELUARAN_RUMAH_TANGGA,
      DashboardModuleType.TARGET_KEUANGAN_KELUARGA,
    )
    return PersonaState(
      id = PersonaId.ANTON_ANNA,
      userName = "Anton & Anna",
      email = "keluarga.anton@contoh.id",
      hasExistingKpr = true,
      membershipTier = MembershipTier.SILVER,
      balePoints = 2480,
      accounts = listOf(
        BankAccount(
          id = "acc_aa_1",
          productName = "BTN Batara",
          accountNumberMasked = "•••• •••• 9134",
          accountNumberFull = "00028 01 50 09134 2",
          balance = 34_200_000L,
          isPrimary = true,
          status = "Aktif",
          description = "Rekening operasional rumah tangga & autodebet KPR",
        ),
        BankAccount(
          id = "acc_aa_2",
          productName = "BTN Siap",
          accountNumberMasked = "•••• •••• 3027",
          accountNumberFull = "00028 01 71 03027 8",
          balance = 48_000_000L,
          isPrimary = false,
          status = "Aktif",
          description = "Tabungan berencana pendidikan anak",
        ),
      ),
      bills = listOf(
        HouseholdBill(
          id = "bill_aa_1",
          name = "Listrik / PLN Rumah",
          provider = "PLN Pascabayar",
          category = BillCategory.PLN,
          customerNumber = "541120098765",
          amount = 750_000L,
          dueDate = "20 Des 2026",
          status = BillStatus.SEGERA_JATUH_TEMPO,
        ),
        HouseholdBill(
          id = "bill_aa_2",
          name = "Air / PDAM",
          provider = "PDAM Tirta Asri",
          category = BillCategory.PDAM,
          customerNumber = "1029384756",
          amount = 250_000L,
          dueDate = "22 Des 2026",
          status = BillStatus.BELUM_DIBAYAR,
        ),
        HouseholdBill(
          id = "bill_aa_3",
          name = "Internet Rumah",
          provider = "IndiHome Fiber",
          category = BillCategory.INTERNET,
          customerNumber = "122334455667",
          amount = 450_000L,
          dueDate = "20 Des 2026",
          status = BillStatus.BELUM_DIBAYAR,
        ),
        HouseholdBill(
          id = "bill_aa_4",
          name = "BPJS Keluarga",
          provider = "BPJS Kesehatan",
          category = BillCategory.BPJS,
          customerNumber = "0008811223344",
          amount = 300_000L,
          dueDate = "10 Des 2026",
          status = BillStatus.LUNAS,
          lastPaidDate = "08 Des 2026",
        ),
        HouseholdBill(
          id = "bill_aa_5",
          name = "Pajak / PBB Tahunan",
          provider = "Bapenda Kota",
          category = BillCategory.PBB,
          customerNumber = "3275010012004008",
          amount = 620_000L,
          dueDate = "31 Des 2026",
          status = BillStatus.BELUM_DIBAYAR,
        ),
      ),
      goals = listOf(
        FinancialGoal(
          id = "goal_aa_1",
          title = "Pendidikan Anak",
          category = GoalCategory.PENDIDIKAN,
          targetAmount = 150_000_000L,
          currentAmount = 48_000_000L,
          targetDate = "Desember 2031",
          remainingMonths = 60,
          linkedProductId = "btn_siap",
          linkedProductName = "BTN Siap",
          autoDebitEnabled = true,
          contributions = listOf(
            GoalContribution("ca1", "01 Des 2026", 2_125_000L, "Setoran rutin bulanan"),
            GoalContribution("ca2", "01 Nov 2026", 2_125_000L, "Setoran rutin bulanan"),
          ),
        ),
        FinancialGoal(
          id = "goal_aa_2",
          title = "Dana Darurat Keluarga",
          category = GoalCategory.DANA_DARURAT,
          targetAmount = 60_000_000L,
          currentAmount = 27_000_000L,
          targetDate = "Desember 2028",
          remainingMonths = 24,
          linkedProductId = "btn_investa",
          linkedProductName = "BTN Investa",
          autoDebitEnabled = false,
          contributions = listOf(
            GoalContribution("ca3", "10 Des 2026", 1_500_000L, "Alokasi surplus bulanan"),
          ),
        ),
        FinancialGoal(
          id = "goal_aa_3",
          title = "Renovasi Dapur & Atap",
          category = GoalCategory.RENOVASI,
          targetAmount = 45_000_000L,
          currentAmount = 14_000_000L,
          targetDate = "Juni 2028",
          remainingMonths = 18,
          linkedProductId = "btn_siap",
          linkedProductName = "BTN Siap",
          autoDebitEnabled = true,
          contributions = listOf(
            GoalContribution("ca4", "05 Des 2026", 1_700_000L, "Setoran rutin renovasi"),
          ),
        ),
      ),
      kprSummary = KprSummary(
        propertyName = "Rumah Keluarga — Type 45/90",
        propertyAddress = "Jl. Merpati Asri Blok C No. 12, Bekasi",
        contractNumber = "KPR-BTN-2023-004819",
        originalLoan = 850_000_000L,
        remainingBalance = 675_000_000L,
        monthlyInstallment = 7_500_000L,
        nextDueDate = "25 Des 2026",
        remainingTenorYears = 12,
        totalTenorYears = 15,
        paymentStatus = "Lancar • Aktif",
        installments = listOf(
          KprInstallment("ins_37", 37, "Desember 2026", "25 Des 2026", 7_500_000L, 4_120_000L, 3_380_000L, "Akan Datang", null, "KPR-202612-0037"),
          KprInstallment("ins_36", 36, "November 2026", "25 Nov 2026", 7_500_000L, 4_085_000L, 3_415_000L, "Lunas", "24 Nov 2026", "KPR-202611-0036"),
          KprInstallment("ins_35", 35, "Oktober 2026", "25 Okt 2026", 7_500_000L, 4_050_000L, 3_450_000L, "Lunas", "25 Okt 2026", "KPR-202610-0035"),
          KprInstallment("ins_34", 34, "September 2026", "25 Sep 2026", 7_500_000L, 4_015_000L, 3_485_000L, "Lunas", "24 Sep 2026", "KPR-202609-0034"),
          KprInstallment("ins_33", 33, "Agustus 2026", "25 Agu 2026", 7_500_000L, 3_980_000L, 3_520_000L, "Lunas", "25 Agu 2026", "KPR-202608-0033"),
        ),
        documents = listOf(
          "Ringkasan Perjanjian Kredit (PK) — Simulasi",
          "Jadwal Angsuran KPR Tahunan — Simulasi",
          "Informasi Polis Asuransi Jiwa & Kebakaran — Simulasi",
          "Bukti Pelunasan PBB Terakhir — Simulasi",
        ),
      ),
      monthlyIncome = 21_500_000L,
      monthlyExpense = 14_820_000L,
      insights = listOf(
        InsightCategory("ia1", "Pemasukan Rumah Tangga", 21_500_000L, 1.0f, true),
        InsightCategory("ia2", "Cicilan KPR BTN", 7_500_000L, 0.51f, false),
        InsightCategory("ia3", "Tabungan Keluarga", 3_825_000L, 0.26f, false),
        InsightCategory("ia4", "Tagihan Listrik, Air & Internet", 1_750_000L, 0.12f, false),
        InsightCategory("ia5", "Belanja & Lainnya", 1_745_000L, 0.11f, false),
      ),
      enabledModules = recommended,
      recommendedModules = recommended,
      notifications = listOf(
        AppNotification("na1", "Angsuran KPR #37 Mendekati Jatuh Tempo", "Jatuh tempo 25 Des 2026 sebesar Rp7.500.000. Pastikan saldo rekening mencukupi.", "3 jam lalu", false, "KPR"),
        AppNotification("na2", "Pengingat Listrik / PLN", "Estimasi tagihan PLN Rp750.000 jatuh tempo 20 Des 2026.", "5 jam lalu", false, "Tagihan"),
        AppNotification("na3", "Silver Member Aktif", "Nikmati penawaran mitra furnitur dan edukasi keluarga di menu balé Poin.", "2 hari lalu", true, "Loyalty"),
      ),
      receipts = listOf(
        TransactionReceipt("ra1", "Angsuran KPR BTN #36", "KPR", 7_500_000L, "24 Nov 2026 • 08:30", "KPR-BTN-2023-004819", "BAL-20261124-9036"),
        TransactionReceipt("ra2", "Pembayaran BPJS Keluarga", "Tagihan Rumah", 300_000L, "08 Des 2026 • 10:12", "0008811223344", "BAL-20261208-2219"),
      ),
      redemptions = listOf(
        RedemptionRecord("rd1", "Diskon Biaya Admin Tagihan PLN/PDAM", 200, "18 Nov 2026", "BALE-ADM-2026"),
      ),
      promos = listOf(
        PromoOffer("pa1", "Cashback Mitra Perlengkapan Rumah", "Khusus Silver Member untuk renovasi ringan dan perabot keluarga.", "Silver", "OPEN_MEMBERSHIP"),
        PromoOffer("pa2", "Pantau Detail Angsuran KPR", "Lihat rincian pokok, bunga, dan unduh bukti bayar simulasi.", "Rumah", "OPEN_RUMAH"),
      ),
    )
  }

  private fun buildSalma(): PersonaState {
    val recommended = listOf(
      DashboardModuleType.RINGKASAN_KEUANGAN,
      DashboardModuleType.TABUNGAN_DAN_INVESTASI,
      DashboardModuleType.BENEFIT_KHUSUS,
    )
    return PersonaState(
      id = PersonaId.SALMA,
      userName = "Salma",
      email = "salma.nadhira@contoh.id",
      hasExistingKpr = false,
      membershipTier = MembershipTier.GOLD,
      balePoints = 4850,
      accounts = listOf(
        BankAccount(
          id = "acc_s_1",
          productName = "BTN Batara",
          accountNumberMasked = "•••• •••• 6652",
          accountNumberFull = "00051 01 50 06652 4",
          balance = 18_500_000L,
          isPrimary = true,
          status = "Aktif",
          description = "Rekening BTN untuk kebutuhan terencana & multi-bank",
        ),
        BankAccount(
          id = "acc_s_2",
          productName = "e-Deposito",
          accountNumberMasked = "•••• •••• 9901",
          accountNumberFull = "DEP-BTN-009901",
          balance = 10_000_000L,
          isPrimary = false,
          status = "Berjalan • 3 Bulan",
          description = "Penempatan simpanan berjangka digital (indikatif)",
        ),
      ),
      bills = listOf(
        HouseholdBill(
          id = "bill_s_1",
          name = "Internet Apartemen",
          provider = "MyRepublic",
          category = BillCategory.INTERNET,
          customerNumber = "7766554433",
          amount = 385_000L,
          dueDate = "24 Des 2026",
          status = BillStatus.BELUM_DIBAYAR,
        ),
        HouseholdBill(
          id = "bill_s_2",
          name = "Listrik / PLN",
          provider = "PLN Pascabayar",
          category = BillCategory.PLN,
          customerNumber = "53009876123",
          amount = 420_000L,
          dueDate = "20 Des 2026",
          status = BillStatus.SEGERA_JATUH_TEMPO,
        ),
        HouseholdBill(
          id = "bill_s_3",
          name = "Pulsa & Paket Data",
          provider = "XL Prioritas",
          category = BillCategory.PULSA,
          customerNumber = "081800776655",
          amount = 165_000L,
          dueDate = "12 Des 2026",
          status = BillStatus.LUNAS,
          lastPaidDate = "11 Des 2026",
        ),
      ),
      goals = listOf(
        FinancialGoal(
          id = "goal_s_1",
          title = "Dana Darurat",
          category = GoalCategory.DANA_DARURAT,
          targetAmount = 50_000_000L,
          currentAmount = 22_000_000L,
          targetDate = "Desember 2027",
          remainingMonths = 12,
          linkedProductId = "btn_investa",
          linkedProductName = "BTN Investa",
          autoDebitEnabled = true,
          contributions = listOf(
            GoalContribution("cs1", "02 Des 2026", 2_500_000L, "Transfer otomatis dari BTN Batara"),
            GoalContribution("cs2", "02 Nov 2026", 2_500_000L, "Transfer otomatis dari BTN Batara"),
          ),
        ),
        FinancialGoal(
          id = "goal_s_2",
          title = "Investasi Jangka Panjang",
          category = GoalCategory.INVESTASI,
          targetAmount = 75_000_000L,
          currentAmount = 10_000_000L,
          targetDate = "Desember 2029",
          remainingMonths = 36,
          linkedProductId = "e_deposito",
          linkedProductName = "e-Deposito",
          autoDebitEnabled = false,
          contributions = listOf(
            GoalContribution("cs3", "15 Okt 2026", 10_000_000L, "Penempatan e-Deposito perdana (simulasi)"),
          ),
        ),
      ),
      kprSummary = null,
      monthlyIncome = 9_500_000L,
      monthlyExpense = 5_470_000L,
      insights = listOf(
        InsightCategory("is1", "Transfer Masuk ke BTN", 9_500_000L, 1.0f, true),
        InsightCategory("is2", "Alokasi Tabungan & Deposito", 2_500_000L, 0.46f, false),
        InsightCategory("is3", "Tagihan Rutin", 970_000L, 0.18f, false),
        InsightCategory("is4", "Top Up & E-Wallet", 1_150_000L, 0.21f, false),
        InsightCategory("is5", "Belanja & Gaya Hidup", 850_000L, 0.15f, false),
      ),
      enabledModules = recommended,
      recommendedModules = recommended,
      notifications = listOf(
        AppNotification("ns1", "Gold Member Privilege Tersedia", "Tukarkan balé Poin untuk voucher home living & konsultasi properti prioritas.", "1 jam lalu", false, "Loyalty"),
        AppNotification("ns2", "e-Deposito Berjalan", "Penempatan simulasi Rp10.000.000 jatuh tempo dalam 42 hari.", "1 hari lalu", true, "Growth"),
      ),
      receipts = listOf(
        TransactionReceipt("rs1", "Penempatan e-Deposito", "Simpanan Berjangka", 10_000_000L, "15 Okt 2026 • 11:04", "DEP-BTN-009901", "BAL-20261015-7701"),
        TransactionReceipt("rs2", "Pembayaran XL Prioritas", "Tagihan Rumah", 165_000L, "11 Des 2026 • 16:40", "081800776655", "BAL-20261211-3192"),
      ),
      redemptions = listOf(
        RedemptionRecord("rds1", "Voucher Belanja Kebutuhan Rumah Rp25.000", 350, "02 Des 2026", "BALE-HMR-8821"),
      ),
      promos = listOf(
        PromoOffer("ps1", "Privilege Gold Member", "Nikmati voucher mitra interior dan akses prioritas balé Poin.", "Gold", "OPEN_MEMBERSHIP"),
        PromoOffer("ps2", "Optimalkan Dana di e-Deposito", "Kelola penempatan berjangka digital langsung tanpa pindah bank utama.", "Growth", "OPEN_GOALS"),
      ),
    )
  }
}
