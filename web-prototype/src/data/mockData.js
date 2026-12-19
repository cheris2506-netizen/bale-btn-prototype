export function formatRupiah(amount, showPlus = false) {
  const abs = Math.abs(Math.round(amount || 0));
  const formatted = new Intl.NumberFormat('id-ID').format(abs);
  if (amount < 0) return `-Rp${formatted}`;
  if (showPlus && amount > 0) return `+Rp${formatted}`;
  return `Rp${formatted}`;
}

export function formatCompactRupiah(amount) {
  const abs = Math.abs(amount || 0);
  const prefix = amount < 0 ? '-Rp' : 'Rp';
  if (abs >= 1_000_000_000) {
    return `${prefix}${(abs / 1_000_000_000).toFixed(1).replace('.', ',')} M`;
  }
  if (abs >= 1_000_000) {
    const jt = abs / 1_000_000;
    return Number.isInteger(jt)
      ? `${prefix}${jt} jt`
      : `${prefix}${jt.toFixed(1).replace('.', ',')} jt`;
  }
  if (abs >= 1_000) return `${prefix}${Math.floor(abs / 1_000)} rb`;
  return `${prefix}${abs}`;
}

export const TIER_META = {
  BRONZE: {
    id: 'BRONZE',
    title: 'Bronze',
    badgeLabel: 'Bronze Member',
    minPoints: 0,
    nextTierTarget: 1500,
    nextTierName: 'Silver',
    summary: 'Tahap awal membangun kebiasaan menabung dan transaksi rutin di balé.',
    fg: '#A97142',
    bg: '#FDF3EA',
    order: 0,
  },
  SILVER: {
    id: 'SILVER',
    title: 'Silver',
    badgeLabel: 'Silver Member',
    minPoints: 1500,
    nextTierTarget: 4000,
    nextTierName: 'Gold',
    summary: 'Aktif mengelola kebutuhan rumah tangga dan konsisten menyisihkan tabungan tujuan.',
    fg: '#5A6B82',
    bg: '#EEF2F6',
    order: 1,
  },
  GOLD: {
    id: 'GOLD',
    title: 'Gold',
    badgeLabel: 'Gold Member',
    minPoints: 4000,
    nextTierTarget: null,
    nextTierName: null,
    summary: 'Relasi jangka panjang dengan akses istimewa ke mitra properti dan gaya hidup BTN.',
    fg: '#C29010',
    bg: '#FEF7E0',
    order: 2,
  },
};

export const MODULES_META = {
  TARGET_DANA_RUMAH: {
    id: 'TARGET_DANA_RUMAH',
    title: 'Target Dana Rumah',
    description: 'Pantau progres tabungan DP rumah pertama dan estimasi setoran bulanan.',
    ctaLabel: 'Lihat Target',
  },
  SIMULASI_KPR: {
    id: 'SIMULASI_KPR',
    title: 'Simulasi Kemampuan KPR',
    description: 'Hitung indikasi cicilan bulanan berdasarkan harga rumah dan uang muka.',
    ctaLabel: 'Simulasikan KPR',
  },
  RENCANA_MENABUNG_OTOMATIS: {
    id: 'RENCANA_MENABUNG_OTOMATIS',
    title: 'Rencana Menabung Otomatis',
    description: 'Atur jadwal setoran rutin untuk mempercepat tercapainya target finansial.',
    ctaLabel: 'Atur Tabungan',
  },
  KPR_SAYA: {
    id: 'KPR_SAYA',
    title: 'KPR Saya',
    description: 'Ringkasan angsuran berjalan, sisa pokok pinjaman, dan jadwal jatuh tempo.',
    ctaLabel: 'Lihat KPR',
  },
  PENGELUARAN_RUMAH_TANGGA: {
    id: 'PENGELUARAN_RUMAH_TANGGA',
    title: 'Pengeluaran Rumah Tangga',
    description: 'Pantau total tagihan listrik, air, internet, dan pengingat jatuh tempo.',
    ctaLabel: 'Kelola Pengeluaran',
  },
  TARGET_KEUANGAN_KELUARGA: {
    id: 'TARGET_KEUANGAN_KELUARGA',
    title: 'Target Keuangan Keluarga',
    description: 'Kelola dana pendidikan anak, dana darurat, dan rencana renovasi rumah.',
    ctaLabel: 'Atur Target',
  },
  RINGKASAN_KEUANGAN: {
    id: 'RINGKASAN_KEUANGAN',
    title: 'Ringkasan Keuangan',
    description: 'Ikhtisar pemasukan, pengeluaran, dan tren saldo rekening BTN-mu.',
    ctaLabel: 'Lihat Insight',
  },
  TABUNGAN_DAN_INVESTASI: {
    id: 'TABUNGAN_DAN_INVESTASI',
    title: 'Tabungan & Investasi',
    description: 'Jelajahi BTN Siap, SiMuda RumahKu, BTN Investa, dan e-Deposito.',
    ctaLabel: 'Jelajahi Produk',
  },
  BENEFIT_KHUSUS: {
    id: 'BENEFIT_KHUSUS',
    title: 'Benefit Khusus untukmu',
    description: 'Cek saldo balé Poin, progres keanggotaan, dan penawaran mitra pilihan.',
    ctaLabel: 'Lihat Benefit',
  },
};

export const BILL_CATEGORIES = [
  { id: 'PLN', label: 'Listrik / PLN' },
  { id: 'PDAM', label: 'Air / PDAM' },
  { id: 'INTERNET', label: 'Internet' },
  { id: 'BPJS', label: 'BPJS' },
  { id: 'PBB', label: 'Pajak / PBB' },
  { id: 'PULSA', label: 'Pulsa & Data' },
  { id: 'LAINNYA', label: 'Lainnya' },
];

export const GOAL_CATEGORIES = [
  { id: 'DP_RUMAH', label: 'Dana DP Rumah', defaultProduct: 'simuda_rumahku' },
  { id: 'PENDIDIKAN', label: 'Pendidikan Anak', defaultProduct: 'btn_siap' },
  { id: 'DANA_DARURAT', label: 'Dana Darurat', defaultProduct: 'btn_batara' },
  { id: 'RENOVASI', label: 'Renovasi Rumah', defaultProduct: 'btn_siap' },
  { id: 'INVESTASI', label: 'Investasi Jangka Panjang', defaultProduct: 'e_deposito' },
  { id: 'PENSIUN', label: 'Dana Pensiun', defaultProduct: 'e_deposito' },
  { id: 'KUSTOM', label: 'Tujuan Kustom', defaultProduct: 'btn_siap' },
];

export const BTN_PRODUCTS = [
  {
    id: 'btn_batara',
    name: 'BTN Batara',
    tagline: 'Rekening utama transaksi dan kebutuhan rumah tangga harian.',
    badge: 'Transaksi',
    purpose: 'Menampung dana operasional, pembayaran tagihan rutin, transfer, dan pengelolaan arus kas bulanan.',
    eligibility: 'WNI perorangan dengan identitas e-KTP aktif. Pembukaan dapat dilakukan melalui balé atau kantor cabang BTN.',
    accountDependency: 'Rekening induk untuk transaksi pembayaran dan sumber dana fitur tabungan berencana.',
    liquidity: 'Likuid tinggi — penarikan dan transfer dapat dilakukan kapan saja sesuai ketentuan rekening.',
    termsNote: 'Biaya administrasi, setoran awal, dan tingkat bunga mengikuti ketentuan produk BTN yang berlaku.',
    supportsAutoDebit: true,
  },
  {
    id: 'btn_siap',
    name: 'BTN Siap',
    tagline: 'Tabungan berencana rutin untuk target pendidikan, renovasi, atau dana masa depan.',
    badge: 'Nabung Rutin',
    purpose: 'Membantu membangun disiplin menabung bulanan dengan setoran terjadwal untuk tujuan jangka menengah hingga panjang.',
    eligibility: 'Memiliki rekening tabungan BTN aktif (seperti BTN Batara) sebagai rekening sumber dana.',
    accountDependency: 'Terhubung ke rekening sumber BTN untuk pendebetan otomatis sesuai jadwal yang disetujui.',
    liquidity: 'Terbatas selama jangka waktu rencana — pencairan sebelum jatuh tempo dapat mengikuti syarat & ketentuan.',
    termsNote: 'Persyaratan jangka waktu, setoran minimum, serta ketentuan biaya mengikuti kebijakan resmi BTN.',
    supportsAutoDebit: true,
  },
  {
    id: 'simuda_rumahku',
    name: 'SiMuda RumahKu',
    tagline: 'Tabungan persiapan rumah pertama untuk generasi muda.',
    badge: 'Fokus Rumah',
    purpose: 'Mendukung nasabah muda mengumpulkan dana uang muka (DP) dan biaya persiapan kepemilikan hunian pertama.',
    eligibility: 'Ditujukan bagi nasabah muda sesuai rentang usia dan kriteria program yang berlaku di BTN.',
    accountDependency: 'Dapat dihubungkan dengan rekening tabungan BTN sebagai sumber setoran rutin.',
    liquidity: 'Terkonsep untuk tujuan hunian — fleksibilitas penarikan mengikuti ketentuan spesifik program.',
    termsNote: 'Informasi suku bunga, batas setoran, dan insentif KPR harus dikonfirmasi pada ketentuan resmi BTN.',
    supportsAutoDebit: true,
  },
  {
    id: 'btn_investa',
    name: 'BTN Investa',
    tagline: 'Wadah penyimpanan dana bernilai lebih untuk pengembangan aset jangka panjang.',
    badge: 'Pengembangan',
    purpose: 'Mendukung pengelolaan likuiditas dan cadangan dana nasabah yang ingin mengoptimalkan alokasi simpanan.',
    eligibility: 'Nasabah perorangan BTN yang memenuhi ketentuan saldo dan verifikasi rekening.',
    accountDependency: 'Dapat berdiri berdampingan dengan BTN Batara sebagai rekening tujuan atau sumber dana.',
    liquidity: 'Fleksibel dengan ketentuan saldo dan tiering yang berlaku pada produk simpanan.',
    termsNote: 'Detail biaya layanan dan perhitungan imbal hasil mengacu pada lembar informasi produk resmi BTN.',
    supportsAutoDebit: false,
  },
  {
    id: 'e_deposito',
    name: 'e-Deposito',
    tagline: 'Simpanan berjangka digital langsung dari aplikasi balé.',
    badge: 'Berjangka',
    purpose: 'Mengalokasikan dana menganggur atau cadangan darurat tertentu dalam jangka waktu tetap secara digital.',
    eligibility: 'Nasabah BTN yang memiliki rekening sumber dana aktif dan akses balé by BTN.',
    accountDependency: 'Wajib terhubung dengan rekening BTN aktif untuk penempatan dan pencairan saat jatuh tempo.',
    liquidity: 'Rendah selama tenor — pencairan sebelum jatuh tempo dapat menimbulkan penyesuaian sesuai ketentuan.',
    termsNote: 'Pilihan tenor, nominal penempatan, dan suku bunga mengikuti suku bunga berjalan serta penjaminan LPS.',
    supportsAutoDebit: false,
  },
];

export const PROPERTY_LISTINGS = [
  {
    id: 'prop_1',
    name: 'Klaster Harmoni Serpong — Tipe 45/90',
    location: 'Tangerang Selatan, Banten',
    developer: 'Mitra Pengembang BTN (Simulasi)',
    price: 780_000_000,
    estimatedDp: 117_000_000,
    estimatedInstallment: 5_850_000,
    specs: '2 KT • 1 KM • 1 Carport • LT 90 m² / LB 45 m²',
    categoryTag: 'Rumah Pertama',
    highlight: 'Dekat akses KRL dan tol, cocok untuk profesional muda maupun keluarga baru.',
  },
  {
    id: 'prop_2',
    name: 'Graha Asri Cibubur — Tipe 60/105',
    location: 'Depok, Jawa Barat',
    developer: 'Mitra Pengembang BTN (Simulasi)',
    price: 950_000_000,
    estimatedDp: 142_500_000,
    estimatedInstallment: 7_150_000,
    specs: '3 KT • 2 KM • 2 Carport • LT 105 m² / LB 60 m²',
    categoryTag: 'Keluarga',
    highlight: 'Kawasan hijau dengan fasilitas taman bermain dan dekat sekolah.',
  },
  {
    id: 'prop_3',
    name: 'Apartemen Transit Bekasi — Studio+',
    location: 'Bekasi Timur, Jawa Barat',
    developer: 'Mitra Pengembang BTN (Simulasi)',
    price: 490_000_000,
    estimatedDp: 73_500_000,
    estimatedInstallment: 3_680_000,
    specs: '1 KT • 1 KM • Semi Furnished • LB 32 m²',
    categoryTag: 'Terjangkau',
    highlight: 'Terintegrasi transportasi publik, praktis untuk komuter ibu kota.',
  },
];

export const REWARD_CATALOG = [
  {
    id: 'rew_1',
    title: 'Voucher Belanja Kebutuhan Rumah Rp25.000',
    partner: 'Mitra Minimarket (Simulasi)',
    minTier: 'BRONZE',
    pointsCost: 350,
    description: 'Potongan belanja bulanan rumah tangga untuk member balé.',
    category: 'Rumah Tangga',
  },
  {
    id: 'rew_2',
    title: 'Diskon Biaya Admin Tagihan PLN/PDAM',
    partner: 'balé by BTN (Simulasi)',
    minTier: 'BRONZE',
    pointsCost: 200,
    description: 'Penghematan untuk transaksi pembayaran kebutuhan rumah rutin.',
    category: 'Perbankan',
  },
  {
    id: 'rew_3',
    title: 'Voucher Perlengkapan Rumah Rp75.000',
    partner: 'Mitra Furnitur (Simulasi)',
    minTier: 'SILVER',
    pointsCost: 850,
    description: 'Dukung penataan rumah pertama dan kebutuhan renovasi ringan.',
    category: 'Properti',
  },
  {
    id: 'rew_4',
    title: 'Akses Webinar Perencanaan KPR & Keuangan',
    partner: 'balé Community (Simulasi)',
    minTier: 'SILVER',
    pointsCost: 300,
    description: 'Sesi edukasi eksklusif bersama praktisi finansial dan properti.',
    category: 'Edukasi',
  },
  {
    id: 'rew_5',
    title: 'Voucher Renovasi & Interior Rp250.000',
    partner: 'Mitra Home Living (Simulasi)',
    minTier: 'GOLD',
    pointsCost: 1600,
    description: 'Privilege khusus member Gold untuk kebutuhan peningkatan kualitas hunian.',
    category: 'Gold Exclusive',
  },
  {
    id: 'rew_6',
    title: 'Prioritas Konsultasi Properti & KPR',
    partner: 'Layanan Mitra BTN (Simulasi)',
    minTier: 'GOLD',
    pointsCost: 500,
    description: 'Jadwal konsultasi cepat sesuai ketersediaan layanan di kantor cabang pilihan.',
    category: 'Gold Exclusive',
  },
];

export const PERSONA_META = {
  LINDA: {
    id: 'LINDA',
    displayName: 'Linda',
    roleTagline: 'Calon Pembeli Rumah Pertama',
    summary: 'Profesional muda yang sedang menyiapkan dana DP dan kesiapan KPR pertama.',
  },
  ANTON_ANNA: {
    id: 'ANTON_ANNA',
    displayName: 'Anton & Anna',
    roleTagline: 'Pengelola Keuangan Keluarga',
    summary: 'Pasangan muda dengan cicilan KPR aktif serta kebutuhan tagihan rumah tangga rutin.',
  },
  SALMA: {
    id: 'SALMA',
    displayName: 'Salma',
    roleTagline: 'Nasabah Multi-Bank Digital',
    summary: 'Nasabah melek digital yang memanfaatkan balé untuk tujuan, e-Deposito, dan benefit ekstra.',
  },
};

export function createInitialPersonas() {
  return {
    LINDA: {
      id: 'LINDA',
      userName: 'Linda',
      email: 'linda.pratama@contoh.id',
      hasExistingKpr: false,
      membershipTier: 'BRONZE',
      balePoints: 920,
      accounts: [
        {
          id: 'acc_linda_1',
          productName: 'BTN Batara',
          accountNumberMasked: '•••• •••• 4821',
          accountNumberFull: '00014 01 50 04821 9',
          balance: 28_500_000,
          isPrimary: true,
          status: 'Aktif',
          description: 'Rekening utama kebutuhan rutin & tabungan rumah',
        },
        {
          id: 'acc_linda_2',
          productName: 'SiMuda RumahKu',
          accountNumberMasked: '•••• •••• 7109',
          accountNumberFull: '00014 01 62 07109 3',
          balance: 28_000_000,
          isPrimary: false,
          status: 'Aktif',
          description: 'Tabungan persiapan uang muka rumah pertama',
        },
      ],
      bills: [
        {
          id: 'bill_l_1',
          name: 'Listrik / PLN (Token)',
          provider: 'PLN Prabayar',
          category: 'PLN',
          customerNumber: '53871029384',
          amount: 350_000,
          dueDate: '28 Des 2026',
          status: 'SEGERA_JATUH_TEMPO',
          reminderEnabled: true,
        },
        {
          id: 'bill_l_2',
          name: 'Internet Kos / Rumah',
          provider: 'Biznet Home',
          category: 'INTERNET',
          customerNumber: '88001234912',
          amount: 325_000,
          dueDate: '25 Des 2026',
          status: 'BELUM_DIBAYAR',
          reminderEnabled: true,
        },
        {
          id: 'bill_l_3',
          name: 'BPJS Kesehatan',
          provider: 'BPJS Kelas 1',
          category: 'BPJS',
          customerNumber: '0001928374651',
          amount: 150_000,
          dueDate: '10 Des 2026',
          status: 'LUNAS',
          reminderEnabled: true,
          lastPaidDate: '09 Des 2026',
        },
        {
          id: 'bill_l_4',
          name: 'Pulsa & Paket Data',
          provider: 'Telkomsel Halo',
          category: 'PULSA',
          customerNumber: '081288994411',
          amount: 120_000,
          dueDate: '02 Jan 2027',
          status: 'BELUM_DIBAYAR',
          reminderEnabled: true,
        },
      ],
      goals: [
        {
          id: 'goal_l_1',
          title: 'DP Rumah Pertama',
          category: 'DP_RUMAH',
          targetAmount: 100_000_000,
          currentAmount: 28_000_000,
          targetDate: 'Desember 2028',
          remainingMonths: 24,
          linkedProductId: 'simuda_rumahku',
          linkedProductName: 'SiMuda RumahKu',
          autoDebitEnabled: true,
          status: 'AKTIF',
          contributions: [
            { id: 'c1', date: '01 Des 2026', amount: 3_000_000, note: 'Setoran rutin bulanan' },
            { id: 'c2', date: '01 Nov 2026', amount: 3_000_000, note: 'Setoran rutin bulanan' },
            { id: 'c3', date: '15 Okt 2026', amount: 2_000_000, note: 'Tambahan bonus proyek' },
          ],
        },
        {
          id: 'goal_l_2',
          title: 'Dana Darurat Awal',
          category: 'DANA_DARURAT',
          targetAmount: 30_000_000,
          currentAmount: 12_500_000,
          targetDate: 'Desember 2027',
          remainingMonths: 12,
          linkedProductId: 'btn_batara',
          linkedProductName: 'BTN Batara',
          autoDebitEnabled: false,
          status: 'AKTIF',
          contributions: [
            { id: 'c4', date: '05 Des 2026', amount: 1_500_000, note: 'Sisihan gaji Desember' },
          ],
        },
      ],
      kprSummary: null,
      monthlyIncome: 11_500_000,
      monthlyExpense: 7_650_000,
      insights: [
        { id: 'i1', label: 'Gaji & Pendapatan BTN', amount: 11_500_000, percentage: 1.0, isIncome: true },
        { id: 'i2', label: 'Setoran Tabungan DP', amount: 3_000_000, percentage: 0.39, isIncome: false },
        { id: 'i3', label: 'Kebutuhan & Tagihan', amount: 1_950_000, percentage: 0.25, isIncome: false },
        { id: 'i4', label: 'Transportasi & Harian', amount: 1_650_000, percentage: 0.22, isIncome: false },
        { id: 'i5', label: 'Gaya Hidup', amount: 1_050_000, percentage: 0.14, isIncome: false },
      ],
      enabledModules: ['TARGET_DANA_RUMAH', 'SIMULASI_KPR', 'RENCANA_MENABUNG_OTOMATIS'],
      recommendedModules: ['TARGET_DANA_RUMAH', 'SIMULASI_KPR', 'RENCANA_MENABUNG_OTOMATIS'],
      notifications: [
        { id: 'n1', title: 'Setoran DP Rumah Tercatat', message: 'Setoran simulasi Rp3.000.000 ke DP Rumah Pertama berhasil ditambahkan.', time: '2 jam lalu', isRead: false, tag: 'Goals' },
        { id: 'n2', title: 'Pengingat Tagihan Internet', message: 'Tagihan Internet Biznet Home jatuh tempo pada 25 Des 2026.', time: '1 hari lalu', isRead: false, tag: 'Tagihan' },
        { id: 'n3', title: 'Progres Menuju Silver Member', message: 'Tinggal 580 balé Poin lagi untuk membuka benefit Silver Member (ilustrasi).', time: '3 hari lalu', isRead: true, tag: 'Loyalty' },
      ],
      receipts: [
        { id: 'r1', title: 'Setoran SiMuda RumahKu', category: 'Tabungan Tujuan', amount: 3_000_000, dateTime: '01 Des 2026 • 09:15', destination: 'DP Rumah Pertama', referenceNumber: 'BAL-20261201-8812', status: 'Berhasil (Simulasi)' },
        { id: 'r2', title: 'Pembayaran BPJS Kesehatan', category: 'Tagihan Rumah', amount: 150_000, dateTime: '09 Des 2026 • 14:22', destination: '0001928374651', referenceNumber: 'BAL-20261209-4410', status: 'Berhasil (Simulasi)' },
      ],
      redemptions: [],
      promos: [
        { id: 'p1', title: 'Mulai Persiapan DP Lebih Ringan', subtitle: 'Pelajari skema SiMuda RumahKu dan simulasi KPR rumah pertamamu.', badge: 'Untukmu', targetAction: 'OPEN_RUMAH' },
        { id: 'p2', title: 'Checklist Pembeli Rumah Pertama', subtitle: 'Panduan ringkas tahapan pengajuan KPR dari tabungan hingga akad.', badge: 'Edukasi', targetAction: 'OPEN_SIMULATOR' },
      ],
    },
    ANTON_ANNA: {
      id: 'ANTON_ANNA',
      userName: 'Anton & Anna',
      email: 'keluarga.anton@contoh.id',
      hasExistingKpr: true,
      membershipTier: 'SILVER',
      balePoints: 2480,
      accounts: [
        {
          id: 'acc_aa_1',
          productName: 'BTN Batara',
          accountNumberMasked: '•••• •••• 9134',
          accountNumberFull: '00028 01 50 09134 2',
          balance: 34_200_000,
          isPrimary: true,
          status: 'Aktif',
          description: 'Rekening operasional rumah tangga & autodebet KPR',
        },
        {
          id: 'acc_aa_2',
          productName: 'BTN Siap',
          accountNumberMasked: '•••• •••• 3027',
          accountNumberFull: '00028 01 71 03027 8',
          balance: 48_000_000,
          isPrimary: false,
          status: 'Aktif',
          description: 'Tabungan berencana pendidikan anak',
        },
      ],
      bills: [
        { id: 'bill_aa_1', name: 'Listrik / PLN Rumah', provider: 'PLN Pascabayar', category: 'PLN', customerNumber: '541120098765', amount: 750_000, dueDate: '20 Des 2026', status: 'SEGERA_JATUH_TEMPO', reminderEnabled: true },
        { id: 'bill_aa_2', name: 'Air / PDAM', provider: 'PDAM Tirta Asri', category: 'PDAM', customerNumber: '1029384756', amount: 250_000, dueDate: '22 Des 2026', status: 'BELUM_DIBAYAR', reminderEnabled: true },
        { id: 'bill_aa_3', name: 'Internet Rumah', provider: 'IndiHome Fiber', category: 'INTERNET', customerNumber: '122334455667', amount: 450_000, dueDate: '20 Des 2026', status: 'BELUM_DIBAYAR', reminderEnabled: true },
        { id: 'bill_aa_4', name: 'BPJS Keluarga', provider: 'BPJS Kesehatan', category: 'BPJS', customerNumber: '0008811223344', amount: 300_000, dueDate: '10 Des 2026', status: 'LUNAS', reminderEnabled: true, lastPaidDate: '08 Des 2026' },
        { id: 'bill_aa_5', name: 'Pajak / PBB Tahunan', provider: 'Bapenda Kota', category: 'PBB', customerNumber: '3275010012004008', amount: 620_000, dueDate: '31 Des 2026', status: 'BELUM_DIBAYAR', reminderEnabled: true },
      ],
      goals: [
        {
          id: 'goal_aa_1',
          title: 'Pendidikan Anak',
          category: 'PENDIDIKAN',
          targetAmount: 150_000_000,
          currentAmount: 48_000_000,
          targetDate: 'Desember 2031',
          remainingMonths: 60,
          linkedProductId: 'btn_siap',
          linkedProductName: 'BTN Siap',
          autoDebitEnabled: true,
          status: 'AKTIF',
          contributions: [
            { id: 'ca1', date: '01 Des 2026', amount: 2_125_000, note: 'Setoran rutin bulanan' },
            { id: 'ca2', date: '01 Nov 2026', amount: 2_125_000, note: 'Setoran rutin bulanan' },
          ],
        },
        {
          id: 'goal_aa_2',
          title: 'Dana Darurat Keluarga',
          category: 'DANA_DARURAT',
          targetAmount: 60_000_000,
          currentAmount: 27_000_000,
          targetDate: 'Desember 2028',
          remainingMonths: 24,
          linkedProductId: 'btn_investa',
          linkedProductName: 'BTN Investa',
          autoDebitEnabled: false,
          status: 'AKTIF',
          contributions: [
            { id: 'ca3', date: '10 Des 2026', amount: 1_500_000, note: 'Alokasi surplus bulanan' },
          ],
        },
        {
          id: 'goal_aa_3',
          title: 'Renovasi Dapur & Atap',
          category: 'RENOVASI',
          targetAmount: 45_000_000,
          currentAmount: 14_000_000,
          targetDate: 'Juni 2028',
          remainingMonths: 18,
          linkedProductId: 'btn_siap',
          linkedProductName: 'BTN Siap',
          autoDebitEnabled: true,
          status: 'AKTIF',
          contributions: [
            { id: 'ca4', date: '05 Des 2026', amount: 1_700_000, note: 'Setoran rutin renovasi' },
          ],
        },
      ],
      kprSummary: {
        propertyName: 'Rumah Keluarga — Type 45/90',
        propertyAddress: 'Jl. Merpati Asri Blok C No. 12, Bekasi',
        contractNumber: 'KPR-BTN-2023-004819',
        originalLoan: 850_000_000,
        remainingBalance: 675_000_000,
        monthlyInstallment: 7_500_000,
        nextDueDate: '25 Des 2026',
        remainingTenorYears: 12,
        totalTenorYears: 15,
        paymentStatus: 'Lancar • Aktif',
        installments: [
          { id: 'ins_37', sequenceNumber: 37, periodLabel: 'Desember 2026', dueDate: '25 Des 2026', amount: 7_500_000, principalPart: 4_120_000, interestPart: 3_380_000, status: 'Akan Datang', paidDate: null, referenceCode: 'KPR-202612-0037' },
          { id: 'ins_36', sequenceNumber: 36, periodLabel: 'November 2026', dueDate: '25 Nov 2026', amount: 7_500_000, principalPart: 4_085_000, interestPart: 3_415_000, status: 'Lunas', paidDate: '24 Nov 2026', referenceCode: 'KPR-202611-0036' },
          { id: 'ins_35', sequenceNumber: 35, periodLabel: 'Oktober 2026', dueDate: '25 Okt 2026', amount: 7_500_000, principalPart: 4_050_000, interestPart: 3_450_000, status: 'Lunas', paidDate: '25 Okt 2026', referenceCode: 'KPR-202610-0035' },
          { id: 'ins_34', sequenceNumber: 34, periodLabel: 'September 2026', dueDate: '25 Sep 2026', amount: 7_500_000, principalPart: 4_015_000, interestPart: 3_485_000, status: 'Lunas', paidDate: '24 Sep 2026', referenceCode: 'KPR-202609-0034' },
          { id: 'ins_33', sequenceNumber: 33, periodLabel: 'Agustus 2026', dueDate: '25 Agu 2026', amount: 7_500_000, principalPart: 3_980_000, interestPart: 3_520_000, status: 'Lunas', paidDate: '25 Agu 2026', referenceCode: 'KPR-202608-0033' },
        ],
        documents: [
          'Ringkasan Perjanjian Kredit (PK) — Simulasi',
          'Jadwal Angsuran KPR Tahunan — Simulasi',
          'Informasi Polis Asuransi Jiwa & Kebakaran — Simulasi',
          'Bukti Pelunasan PBB Terakhir — Simulasi',
        ],
      },
      monthlyIncome: 21_500_000,
      monthlyExpense: 14_820_000,
      insights: [
        { id: 'ia1', label: 'Pemasukan Rumah Tangga', amount: 21_500_000, percentage: 1.0, isIncome: true },
        { id: 'ia2', label: 'Cicilan KPR BTN', amount: 7_500_000, percentage: 0.51, isIncome: false },
        { id: 'ia3', label: 'Tabungan Keluarga', amount: 3_825_000, percentage: 0.26, isIncome: false },
        { id: 'ia4', label: 'Tagihan Listrik, Air & Internet', amount: 1_750_000, percentage: 0.12, isIncome: false },
        { id: 'ia5', label: 'Belanja & Lainnya', amount: 1_745_000, percentage: 0.11, isIncome: false },
      ],
      enabledModules: ['KPR_SAYA', 'PENGELUARAN_RUMAH_TANGGA', 'TARGET_KEUANGAN_KELUARGA'],
      recommendedModules: ['KPR_SAYA', 'PENGELUARAN_RUMAH_TANGGA', 'TARGET_KEUANGAN_KELUARGA'],
      notifications: [
        { id: 'na1', title: 'Angsuran KPR #37 Mendekati Jatuh Tempo', message: 'Jatuh tempo 25 Des 2026 sebesar Rp7.500.000. Pastikan saldo rekening mencukupi.', time: '3 jam lalu', isRead: false, tag: 'KPR' },
        { id: 'na2', title: 'Pengingat Listrik / PLN', message: 'Estimasi tagihan PLN Rp750.000 jatuh tempo 20 Des 2026.', time: '5 jam lalu', isRead: false, tag: 'Tagihan' },
        { id: 'na3', title: 'Silver Member Aktif', message: 'Nikmati penawaran mitra furnitur dan edukasi keluarga di menu balé Poin.', time: '2 hari lalu', isRead: true, tag: 'Loyalty' },
      ],
      receipts: [
        { id: 'ra1', title: 'Angsuran KPR BTN #36', category: 'KPR', amount: 7_500_000, dateTime: '24 Nov 2026 • 08:30', destination: 'KPR-BTN-2023-004819', referenceNumber: 'BAL-20261124-9036', status: 'Berhasil (Simulasi)' },
        { id: 'ra2', title: 'Pembayaran BPJS Keluarga', category: 'Tagihan Rumah', amount: 300_000, dateTime: '08 Des 2026 • 10:12', destination: '0008811223344', referenceNumber: 'BAL-20261208-2219', status: 'Berhasil (Simulasi)' },
      ],
      redemptions: [
        { id: 'rd1', rewardTitle: 'Diskon Biaya Admin Tagihan PLN/PDAM', pointsUsed: 200, date: '18 Nov 2026', voucherCode: 'BALE-ADM-2026' },
      ],
      promos: [
        { id: 'pa1', title: 'Cashback Mitra Perlengkapan Rumah', subtitle: 'Khusus Silver Member untuk renovasi ringan dan perabot keluarga.', badge: 'Silver', targetAction: 'OPEN_MEMBERSHIP' },
        { id: 'pa2', title: 'Pantau Detail Angsuran KPR', subtitle: 'Lihat rincian pokok, bunga, dan unduh bukti bayar simulasi.', badge: 'Rumah', targetAction: 'OPEN_RUMAH' },
      ],
    },
    SALMA: {
      id: 'SALMA',
      userName: 'Salma',
      email: 'salma.nadhira@contoh.id',
      hasExistingKpr: false,
      membershipTier: 'GOLD',
      balePoints: 4850,
      accounts: [
        {
          id: 'acc_s_1',
          productName: 'BTN Batara',
          accountNumberMasked: '•••• •••• 6652',
          accountNumberFull: '00051 01 50 06652 4',
          balance: 18_500_000,
          isPrimary: true,
          status: 'Aktif',
          description: 'Rekening BTN untuk kebutuhan terencana & multi-bank',
        },
        {
          id: 'acc_s_2',
          productName: 'e-Deposito',
          accountNumberMasked: '•••• •••• 9901',
          accountNumberFull: 'DEP-BTN-009901',
          balance: 10_000_000,
          isPrimary: false,
          status: 'Berjalan • 3 Bulan',
          description: 'Penempatan simpanan berjangka digital (indikatif)',
        },
      ],
      bills: [
        { id: 'bill_s_1', name: 'Internet Apartemen', provider: 'MyRepublic', category: 'INTERNET', customerNumber: '7766554433', amount: 385_000, dueDate: '24 Des 2026', status: 'BELUM_DIBAYAR', reminderEnabled: true },
        { id: 'bill_s_2', name: 'Listrik / PLN', provider: 'PLN Pascabayar', category: 'PLN', customerNumber: '53009876123', amount: 420_000, dueDate: '20 Des 2026', status: 'SEGERA_JATUH_TEMPO', reminderEnabled: true },
        { id: 'bill_s_3', name: 'Pulsa & Paket Data', provider: 'XL Prioritas', category: 'PULSA', customerNumber: '081800776655', amount: 165_000, dueDate: '12 Des 2026', status: 'LUNAS', reminderEnabled: true, lastPaidDate: '11 Des 2026' },
      ],
      goals: [
        {
          id: 'goal_s_1',
          title: 'Dana Darurat',
          category: 'DANA_DARURAT',
          targetAmount: 50_000_000,
          currentAmount: 22_000_000,
          targetDate: 'Desember 2027',
          remainingMonths: 12,
          linkedProductId: 'btn_investa',
          linkedProductName: 'BTN Investa',
          autoDebitEnabled: true,
          status: 'AKTIF',
          contributions: [
            { id: 'cs1', date: '02 Des 2026', amount: 2_500_000, note: 'Transfer otomatis dari BTN Batara' },
            { id: 'cs2', date: '02 Nov 2026', amount: 2_500_000, note: 'Transfer otomatis dari BTN Batara' },
          ],
        },
        {
          id: 'goal_s_2',
          title: 'Investasi Jangka Panjang',
          category: 'INVESTASI',
          targetAmount: 75_000_000,
          currentAmount: 10_000_000,
          targetDate: 'Desember 2029',
          remainingMonths: 36,
          linkedProductId: 'e_deposito',
          linkedProductName: 'e-Deposito',
          autoDebitEnabled: false,
          status: 'AKTIF',
          contributions: [
            { id: 'cs3', date: '15 Okt 2026', amount: 10_000_000, note: 'Penempatan e-Deposito perdana (simulasi)' },
          ],
        },
      ],
      kprSummary: null,
      monthlyIncome: 9_500_000,
      monthlyExpense: 5_470_000,
      insights: [
        { id: 'is1', label: 'Transfer Masuk ke BTN', amount: 9_500_000, percentage: 1.0, isIncome: true },
        { id: 'is2', label: 'Alokasi Tabungan & Deposito', amount: 2_500_000, percentage: 0.46, isIncome: false },
        { id: 'is3', label: 'Tagihan Rutin', amount: 970_000, percentage: 0.18, isIncome: false },
        { id: 'is4', label: 'Top Up & E-Wallet', amount: 1_150_000, percentage: 0.21, isIncome: false },
        { id: 'is5', label: 'Belanja & Gaya Hidup', amount: 850_000, percentage: 0.15, isIncome: false },
      ],
      enabledModules: ['RINGKASAN_KEUANGAN', 'TABUNGAN_DAN_INVESTASI', 'BENEFIT_KHUSUS'],
      recommendedModules: ['RINGKASAN_KEUANGAN', 'TABUNGAN_DAN_INVESTASI', 'BENEFIT_KHUSUS'],
      notifications: [
        { id: 'ns1', title: 'Gold Member Privilege Tersedia', message: 'Tukarkan balé Poin untuk voucher home living & konsultasi properti prioritas.', time: '1 jam lalu', isRead: false, tag: 'Loyalty' },
        { id: 'ns2', title: 'e-Deposito Berjalan', message: 'Penempatan simulasi Rp10.000.000 jatuh tempo dalam 42 hari.', time: '1 hari lalu', isRead: true, tag: 'Growth' },
      ],
      receipts: [
        { id: 'rs1', title: 'Penempatan e-Deposito', category: 'Simpanan Berjangka', amount: 10_000_000, dateTime: '15 Okt 2026 • 11:04', destination: 'DEP-BTN-009901', referenceNumber: 'BAL-20261015-7701', status: 'Berhasil (Simulasi)' },
        { id: 'rs2', title: 'Pembayaran XL Prioritas', category: 'Tagihan Rumah', amount: 165_000, dateTime: '11 Des 2026 • 16:40', destination: '081800776655', referenceNumber: 'BAL-20261211-3192', status: 'Berhasil (Simulasi)' },
      ],
      redemptions: [
        { id: 'rds1', rewardTitle: 'Voucher Belanja Kebutuhan Rumah Rp25.000', pointsUsed: 350, date: '02 Des 2026', voucherCode: 'BALE-HMR-8821' },
      ],
      promos: [
        { id: 'ps1', title: 'Privilege Gold Member', subtitle: 'Nikmati voucher mitra interior dan akses prioritas balé Poin.', badge: 'Gold', targetAction: 'OPEN_MEMBERSHIP' },
        { id: 'ps2', title: 'Optimalkan Dana di e-Deposito', subtitle: 'Kelola penempatan berjangka digital langsung tanpa pindah bank utama.', badge: 'Growth', targetAction: 'OPEN_GOALS' },
      ],
    },
  };
}

export function getGoalMetrics(goal) {
  const remainingAmount = Math.max(0, goal.targetAmount - goal.currentAmount);
  const progress = goal.targetAmount > 0 ? Math.min(1, Math.max(0, goal.currentAmount / goal.targetAmount)) : 0;
  const suggestedMonthly = goal.remainingMonths > 0 ? Math.floor(remainingAmount / goal.remainingMonths) : remainingAmount;
  return { remainingAmount, progress, suggestedMonthly };
}

export function getKprMetrics(kpr) {
  const paidAmount = Math.max(0, kpr.originalLoan - kpr.remainingBalance);
  const repaymentProgress = kpr.originalLoan > 0 ? Math.min(1, Math.max(0, paidAmount / kpr.originalLoan)) : 0;
  return { paidAmount, repaymentProgress };
}
