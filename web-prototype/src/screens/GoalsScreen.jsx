import React, { useState } from 'react';
import {
  ChevronRight,
  GraduationCap,
  Home,
  Landmark,
  PiggyBank,
  Plus,
  Shield,
  TrendingUp,
} from 'lucide-react';
import {
  BTN_PRODUCTS,
  formatCompactRupiah,
  formatRupiah,
  getGoalMetrics,
} from '../data/mockData.js';
import { InfoPill, ProgressBar, SectionHeader, SimulationBadge } from '../components/Shared.jsx';

function goalIcon(cat) {
  switch (cat) {
    case 'DP_RUMAH':
    case 'RENOVASI':
      return Home;
    case 'PENDIDIKAN':
      return GraduationCap;
    case 'DANA_DARURAT':
      return Shield;
    case 'INVESTASI':
      return TrendingUp;
    case 'PENSIUN':
      return Landmark;
    default:
      return PiggyBank;
  }
}

export default function GoalsScreen({
  persona,
  onCreateGoal,
  onOpenGoal,
  onOpenProduct,
  onOpenInsightDetail,
}) {
  const [showExpense, setShowExpense] = useState(true);
  const totalAllocated = persona.goals.reduce((s, g) => s + g.currentAmount, 0);
  const totalTarget = Math.max(1, persona.goals.reduce((s, g) => s + g.targetAmount, 0));
  const monthlyCommitment = persona.goals
    .filter((g) => g.status === 'AKTIF')
    .reduce((s, g) => s + getGoalMetrics(g).suggestedMonthly, 0);
  const overallProgress = Math.min(1, totalAllocated / totalTarget);
  const netCashFlow = persona.monthlyIncome - persona.monthlyExpense;
  const maxVal = Math.max(persona.monthlyIncome, persona.monthlyExpense, 1);
  const shownCats = persona.insights.filter((i) => (showExpense ? !i.isIncome : i.isIncome));

  return (
    <div className="px-4 pt-2 pb-8 space-y-4 animate-fade-in">
      {/* Goals Hero Overview */}
      <section className="rounded-[20px] p-4 bg-gradient-to-br from-btn-blue to-btn-navy text-white shadow-md">
        <div className="flex items-center justify-between gap-2">
          <h2 className="text-[15.5px] font-bold">Perjalanan Finansialmu</h2>
          <SimulationBadge label="Data Simulasi" onDark />
        </div>
        <div className="mt-2.5 text-[11.5px] text-white/80">Total Dana Dialokasikan ke Tujuan</div>
        <div className="text-[24px] font-bold tracking-tight">{formatRupiah(totalAllocated)}</div>
        <div className="mt-2.5">
          <ProgressBar progress={overallProgress} height={8} color="#FFFFFF" trackColor="rgba(255,255,255,0.24)" />
        </div>
        <div className="mt-3 grid grid-cols-3 gap-2">
          <div>
            <div className="text-[10.5px] text-white/75">Target Aktif</div>
            <div className="text-[13.5px] font-bold">{persona.goals.length} Goals</div>
          </div>
          <div className="text-center">
            <div className="text-[10.5px] text-white/75">Penyelesaian</div>
            <div className="text-[13.5px] font-bold">{Math.round(overallProgress * 100)}%</div>
          </div>
          <div className="text-right">
            <div className="text-[10.5px] text-white/75">Rekomendasi / Bln</div>
            <div className="text-[13.5px] font-bold">{formatCompactRupiah(monthlyCommitment)}</div>
          </div>
        </div>
        <button
          type="button"
          onClick={onCreateGoal}
          className="mt-3.5 w-full h-[44px] rounded-xl bg-white text-btn-blue text-[13px] font-bold flex items-center justify-center gap-1 hover:bg-btn-light transition"
        >
          <Plus className="w-4 h-4" />
          Buat Target Baru
        </button>
      </section>

      {/* Active Goals */}
      <section className="space-y-3">
        <SectionHeader title="Target Keuangan Aktif" />
        {persona.goals.map((goal) => {
          const Icon = goalIcon(goal.category);
          const { remainingAmount, progress, suggestedMonthly } = getGoalMetrics(goal);
          return (
            <button
              key={goal.id}
              type="button"
              onClick={() => onOpenGoal(goal.id)}
              className="w-full rounded-[18px] bg-white border border-bale-border p-4 text-left shadow-sm hover:border-btn-blue/40 transition"
            >
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 rounded-xl bg-btn-light flex items-center justify-center shrink-0">
                  <Icon className="w-5 h-5 text-btn-blue" />
                </div>
                <div className="min-w-0 flex-1">
                  <div className="text-[14px] font-bold text-btn-navy truncate">{goal.title}</div>
                  <div className="text-[11.5px] text-bale-muted truncate">
                    {goal.linkedProductName} • Target {goal.targetDate}
                  </div>
                </div>
                {goal.status === 'DIJEDA' ? (
                  <InfoPill text="Dijeda" color="#E8A33E" bg="#FFF5E6" />
                ) : (
                  <span className="text-[15px] font-bold text-btn-blue">{Math.round(progress * 100)}%</span>
                )}
              </div>
              <div className="mt-3">
                <ProgressBar progress={progress} height={9} color={progress >= 1 ? '#218B6D' : '#00529B'} />
              </div>
              <div className="mt-2 flex justify-between text-[12px]">
                <span className="font-semibold text-bale-text">Terkumpul {formatRupiah(goal.currentAmount)}</span>
                <span className="text-bale-muted">Sisa {formatCompactRupiah(remainingAmount)}</span>
              </div>
              <div className="mt-0.5 text-[11px] text-bale-muted">
                Estimasi setoran: {formatRupiah(suggestedMonthly)}/bulan (ilustrasi tanpa bunga/biaya)
              </div>
            </button>
          );
        })}
      </section>

      {/* Financial Insight Recap (wondr Insight reference) */}
      <section className="rounded-[18px] bg-white border border-bale-border p-4">
        <SectionHeader title="Rekap Keuanganmu" actionLabel="Selengkapnya" onAction={onOpenInsightDetail} />
        <p className="text-[11.5px] text-bale-muted mt-0.5">
          Periode 1 Des 2026 - 19 Des 2026 • Rekening BTN (Simulasi)
        </p>

        <div className="mt-3 grid grid-cols-2 divide-x divide-bale-divider text-center">
          <div className="pr-2">
            <div className="inline-flex items-center gap-1.5 text-[11px] text-bale-muted">
              <span className="w-2 h-2 rounded-full bg-bale-success" />
              Pemasukan
            </div>
            <div className="text-[14px] font-bold text-bale-text">{formatRupiah(persona.monthlyIncome)}</div>
          </div>
          <div className="pl-2">
            <div className="inline-flex items-center gap-1.5 text-[11px] text-bale-muted">
              <span className="w-2 h-2 rounded-full bg-btn-red" />
              Pengeluaran
            </div>
            <div className="text-[14px] font-bold text-bale-text">{formatRupiah(persona.monthlyExpense)}</div>
          </div>
        </div>

        <div className={`mt-2 text-center text-[12px] font-bold ${netCashFlow >= 0 ? 'text-bale-success' : 'text-btn-red'}`}>
          Selisih {formatRupiah(netCashFlow, true)}
        </div>

        {/* Comparative Bar Chart */}
        <div className="mt-3 flex items-end justify-center gap-10 h-[116px]">
          <div className="flex flex-col items-center gap-1">
            <div
              className="w-14 rounded-t-xl bg-bale-success transition-all duration-500"
              style={{ height: `${Math.max(20, Math.round((persona.monthlyIncome / maxVal) * 90))}px` }}
            />
            <span className="text-[11px] text-bale-muted">Pemasukan</span>
          </div>
          <div className="flex flex-col items-center gap-1">
            <div
              className="w-14 rounded-t-xl bg-btn-red transition-all duration-500"
              style={{ height: `${Math.max(20, Math.round((persona.monthlyExpense / maxVal) * 90))}px` }}
            />
            <span className="text-[11px] text-bale-muted">Pengeluaran</span>
          </div>
        </div>

        {/* Toggle Pills */}
        <div className="mt-3 grid grid-cols-2 gap-2">
          <button
            type="button"
            onClick={() => setShowExpense(false)}
            className={`h-[36px] rounded-full text-[12px] font-bold transition ${
              !showExpense ? 'bg-btn-blue text-white' : 'bg-btn-light text-btn-navy'
            }`}
          >
            Pemasukan
          </button>
          <button
            type="button"
            onClick={() => setShowExpense(true)}
            className={`h-[36px] rounded-full text-[12px] font-bold transition ${
              showExpense ? 'bg-btn-blue text-white' : 'bg-btn-light text-btn-navy'
            }`}
          >
            Pengeluaran
          </button>
        </div>

        <div className="mt-3 divide-y divide-bale-divider">
          {shownCats.map((cat) => (
            <div key={cat.id} className="py-2.5 flex items-center gap-3">
              <div
                className={`w-9 h-9 rounded-full flex items-center justify-center shrink-0 ${
                  cat.isIncome ? 'bg-bale-successSoft text-bale-success' : 'bg-btn-light text-btn-blue'
                }`}
              >
                {cat.isIncome ? <TrendingUp className="w-4 h-4" /> : <PiggyBank className="w-4 h-4" />}
              </div>
              <div className="min-w-0 flex-1">
                <div className="text-[13px] font-semibold text-bale-text truncate">{cat.label}</div>
                <div className="text-[12px] text-bale-muted">{formatRupiah(cat.amount)}</div>
              </div>
              <span className={`text-[13px] font-bold ${cat.isIncome ? 'text-bale-success' : 'text-btn-navy'}`}>
                {Math.round(cat.percentage * 100)}%
              </span>
            </div>
          ))}
        </div>

        <p className="mt-2 text-[11px] text-bale-muted">
          Catatan: Perhitungan hanya berdasarkan aktivitas simulasi rekening BTN. Angka bersifat ilustratif.
        </p>
      </section>

      {/* BTN Savings Products (Growth reference) */}
      <section className="space-y-2.5">
        <SectionHeader title="Produk Tabungan & Simpanan BTN" />
        {BTN_PRODUCTS.map((product) => (
          <button
            key={product.id}
            type="button"
            onClick={() => onOpenProduct(product.id)}
            className="w-full rounded-2xl bg-white border border-bale-border p-3.5 text-left hover:border-btn-blue/40 transition"
          >
            <div className="flex items-center justify-between gap-2">
              <InfoPill text={product.badge} color="#00529B" bg="#EEF5FC" className="!text-[10px]" />
              <InfoPill
                text={product.supportsAutoDebit ? 'Dukung Autodebet' : 'Cek Ketentuan'}
                color={product.supportsAutoDebit ? '#218B6D' : '#E8A33E'}
                bg={product.supportsAutoDebit ? '#E6F4EF' : '#FFF5E6'}
                className="!text-[10px]"
              />
            </div>
            <div className="mt-2 flex items-center gap-2">
              <div className="min-w-0 flex-1">
                <div className="text-[15px] font-bold text-btn-navy">{product.name}</div>
                <div className="text-[12px] text-bale-muted mt-0.5">{product.tagline}</div>
              </div>
              <ChevronRight className="w-4 h-4 text-btn-blue shrink-0" />
            </div>
          </button>
        ))}
      </section>
    </div>
  );
}
