import React from 'react';
import {
  Award,
  Building2,
  Calculator,
  CalendarClock,
  ChevronRight,
  Droplets,
  HeartPulse,
  Home,
  Landmark,
  LayoutGrid,
  PiggyBank,
  Plus,
  ReceiptText,
  SlidersHorizontal,
  Smartphone,
  Sparkles,
  Star,
  TrendingUp,
  Users,
  Wifi,
  Zap,
} from 'lucide-react';
import {
  BTN_PRODUCTS,
  MODULES_META,
  TIER_META,
  formatCompactRupiah,
  formatRupiah,
  getGoalMetrics,
  getKprMetrics,
} from '../data/mockData.js';
import {
  AccountSummaryCard,
  InfoPill,
  ProgressBar,
  QuickActionsRow,
  SectionHeader,
  SimulationBadge,
} from '../components/Shared.jsx';

function getBillIcon(category) {
  switch (category) {
    case 'PLN': return { Icon: Zap, fg: '#E8A33E', bg: '#FFF5E6' };
    case 'PDAM': return { Icon: Droplets, fg: '#2877BD', bg: '#EEF5FC' };
    case 'INTERNET': return { Icon: Wifi, fg: '#00529B', bg: '#EEF5FC' };
    case 'BPJS': return { Icon: HeartPulse, fg: '#218B6D', bg: '#E6F4EF' };
    case 'PBB': return { Icon: Building2, fg: '#E53935', bg: '#FDECEC' };
    case 'PULSA': return { Icon: Smartphone, fg: '#00529B', bg: '#E1EEFA' };
    default: return { Icon: ReceiptText, fg: '#697586', bg: '#EEF5FC' };
  }
}

export default function BerandaScreen({
  persona,
  hideBalance,
  onToggleBalance,
  onAccountClick,
  onQuickAction,
  onBillClick,
  onAddBillClick,
  onReceiptsClick,
  onAllFeaturesClick,
  onCustomizeClick,
  onNavigateTab,
  onOpenGoal,
  onOpenSimulator,
  onOpenProduct,
  onOpenMembership,
  onOpenInsight,
}) {
  const primaryAccount = persona.accounts.find((a) => a.isPrimary) || persona.accounts[0];
  const unpaidBills = persona.bills.filter((b) => b.status !== 'LUNAS');
  const totalUnpaid = unpaidBills.reduce((s, b) => s + b.amount, 0);

  return (
    <div className="px-4 pt-2 pb-8 space-y-4 animate-fade-in">
      <AccountSummaryCard
        account={primaryAccount}
        hideBalance={hideBalance}
        onToggleHide={onToggleBalance}
        onViewAll={onAccountClick}
      />

      <QuickActionsRow onAction={onQuickAction} />

      {/* Kebutuhan Rumah */}
      <section className="rounded-[18px] bg-white border border-bale-border p-4 shadow-sm">
        <div className="flex items-start justify-between gap-2">
          <div>
            <h2 className="text-[15px] font-bold text-btn-navy">Kebutuhan Rumah</h2>
            <p className={`text-[12px] ${unpaidBills.length ? 'text-btn-red' : 'text-bale-success'}`}>
              {unpaidBills.length
                ? `${unpaidBills.length} tagihan • ${formatRupiah(totalUnpaid)}`
                : 'Semua tagihan bulan ini lunas'}
            </p>
          </div>
          <SimulationBadge label="Simulasi" />
        </div>

        <div className="mt-3 divide-y divide-bale-divider">
          {persona.bills.slice(0, 4).map((bill) => {
            const { Icon, fg, bg } = getBillIcon(bill.category);
            const statusMeta =
              bill.status === 'LUNAS'
                ? { label: 'Lunas', c: '#218B6D', b: '#E6F4EF' }
                : bill.status === 'SEGERA_JATUH_TEMPO'
                ? { label: 'Segera', c: '#D64545', b: '#FDECEC' }
                : { label: 'Belum Bayar', c: '#E8A33E', b: '#FFF5E6' };
            return (
              <button
                key={bill.id}
                type="button"
                onClick={() => onBillClick(bill.id)}
                className="w-full py-2.5 flex items-center gap-3 text-left hover:bg-bale-bg/60 rounded-xl px-1 -mx-1 transition"
              >
                <div
                  className="w-10 h-10 rounded-xl flex items-center justify-center shrink-0"
                  style={{ backgroundColor: bg }}
                >
                  <Icon className="w-5 h-5" style={{ color: fg }} />
                </div>
                <div className="min-w-0 flex-1">
                  <div className="text-[13.5px] font-semibold text-bale-text truncate">{bill.name}</div>
                  <div className="text-[11.5px] text-bale-muted">Jatuh tempo {bill.dueDate}</div>
                </div>
                <div className="text-right shrink-0">
                  <div className="text-[13px] font-bold text-bale-text">{formatRupiah(bill.amount)}</div>
                  <InfoPill text={statusMeta.label} color={statusMeta.c} bg={statusMeta.b} className="mt-0.5 !text-[10px] !px-2" />
                </div>
              </button>
            );
          })}
        </div>

        <div className="mt-3 grid grid-cols-2 gap-2">
          <button
            type="button"
            onClick={onAddBillClick}
            className="h-[40px] rounded-xl border border-btn-blue/40 text-btn-blue text-[12px] font-bold flex items-center justify-center gap-1 hover:bg-btn-light transition"
          >
            <Plus className="w-4 h-4" />
            Tambah Tagihan
          </button>
          <button
            type="button"
            onClick={onReceiptsClick}
            className="h-[40px] rounded-xl border border-bale-border text-bale-text text-[12px] font-bold flex items-center justify-center gap-1 hover:bg-bale-bg transition"
          >
            <ReceiptText className="w-4 h-4" />
            Riwayat Bayar
          </button>
        </div>
      </section>

      {/* Semua Fitur preview */}
      <section className="rounded-[18px] bg-white border border-bale-border p-4">
        <SectionHeader title="Semua Fitur" actionLabel="Lihat Semua" onAction={onAllFeaturesClick} />
        <div className="mt-3 grid grid-cols-3 gap-2">
          {[
            { label: 'balé Properti', Icon: Building2, onClick: () => onNavigateTab('RUMAH') },
            { label: 'Simulasi KPR', Icon: Calculator, onClick: onOpenSimulator },
            { label: 'Goals', Icon: PiggyBank, onClick: () => onNavigateTab('GOALS') },
            { label: 'balé Poin', Icon: Star, onClick: onOpenMembership },
            { label: 'Transfer', Icon: Landmark, onClick: () => onQuickAction('TRANSFER') },
            { label: 'Lihat Semua', Icon: LayoutGrid, onClick: onAllFeaturesClick },
          ].map(({ label, Icon, onClick }) => (
            <button
              key={label}
              type="button"
              onClick={onClick}
              className="rounded-xl bg-btn-light/70 hover:bg-btn-ice py-2.5 px-2 flex flex-col items-center gap-1 transition"
            >
              <Icon className="w-5 h-5 text-btn-blue" />
              <span className="text-[11px] font-semibold text-btn-navy truncate max-w-full">{label}</span>
            </button>
          ))}
        </div>
      </section>

      {/* 3 Personalized & Customizable Modules (#PartnerBalé) */}
      <section className="space-y-3">
        <div className="flex items-center justify-between gap-2">
          <div className="min-w-0">
            <div className="flex items-center gap-1.5 flex-wrap">
              <h2 className="text-[15px] font-bold text-bale-text">Pilihan untuk {persona.userName}</h2>
              <InfoPill text="#PartnerBalé" color="#00529B" bg="#EEF5FC" className="!text-[10px]" />
            </div>
            <p className="text-[11.5px] text-bale-muted">
              {persona.enabledModules.length} modul personal sesuai kebutuhanmu
            </p>
          </div>
          <button
            type="button"
            onClick={onCustomizeClick}
            className="shrink-0 inline-flex items-center gap-1 rounded-full bg-white border border-btn-blue/35 px-3 py-1.5 text-[11px] font-bold text-btn-blue hover:bg-btn-light transition"
          >
            <SlidersHorizontal className="w-3.5 h-3.5" />
            Atur Dashboard
          </button>
        </div>

        {persona.enabledModules.map((modId) => (
          <PersonalizedModuleCard
            key={modId}
            modId={modId}
            persona={persona}
            onOpenGoal={onOpenGoal}
            onOpenSimulator={onOpenSimulator}
            onOpenProduct={onOpenProduct}
            onOpenMembership={onOpenMembership}
            onOpenInsight={onOpenInsight}
            onNavigateTab={onNavigateTab}
            onOpenBills={() => persona.bills[0] && onBillClick(persona.bills[0].id)}
          />
        ))}
      </section>

      {/* Contextual Promo */}
      <section className="space-y-2.5">
        <SectionHeader title="Rekomendasi untukmu" />
        <div className="flex gap-3 overflow-x-auto no-scrollbar pb-1">
          {persona.promos.map((promo) => (
            <button
              key={promo.id}
              type="button"
              onClick={() => {
                if (promo.targetAction === 'OPEN_RUMAH') onNavigateTab('RUMAH');
                else if (promo.targetAction === 'OPEN_GOALS') onNavigateTab('GOALS');
                else if (promo.targetAction === 'OPEN_SIMULATOR') onOpenSimulator();
                else if (promo.targetAction === 'OPEN_MEMBERSHIP') onOpenMembership();
                else onAllFeaturesClick();
              }}
              className="w-[265px] shrink-0 text-left rounded-2xl bg-white border border-bale-border p-3.5 hover:border-btn-blue/40 transition shadow-sm"
            >
              <div className="flex items-center justify-between gap-2">
                <InfoPill text={promo.badge} color="#00529B" bg="#EEF5FC" className="!text-[10px]" />
                <span className="text-[10px] text-bale-muted">Simulasi</span>
              </div>
              <div className="mt-2 text-[13.5px] font-bold text-btn-navy truncate">{promo.title}</div>
              <div className="mt-1 text-[12px] text-bale-muted line-clamp-2">{promo.subtitle}</div>
            </button>
          ))}
        </div>
      </section>
    </div>
  );
}

function ModuleHeader({ Icon, fg, bg, title, tag }) {
  return (
    <div className="flex items-center justify-between gap-2">
      <div className="flex items-center gap-2.5 min-w-0">
        <div className="w-8 h-8 rounded-[10px] flex items-center justify-center shrink-0" style={{ backgroundColor: bg }}>
          <Icon className="w-[18px] h-[18px]" style={{ color: fg }} />
        </div>
        <h3 className="text-[14px] font-bold text-btn-navy truncate">{title}</h3>
      </div>
      <InfoPill text={tag} color={fg} bg={bg} className="!text-[10px]" />
    </div>
  );
}

function ModuleButton({ label, onClick }) {
  return (
    <button
      type="button"
      onClick={onClick}
      className="mt-3 w-full h-[42px] rounded-xl bg-btn-blue hover:bg-btn-navy text-white text-[13px] font-bold flex items-center justify-center gap-1 transition"
    >
      {label}
      <ChevronRight className="w-4 h-4" />
    </button>
  );
}

function PersonalizedModuleCard({
  modId,
  persona,
  onOpenGoal,
  onOpenSimulator,
  onOpenProduct,
  onOpenMembership,
  onOpenInsight,
  onNavigateTab,
  onOpenBills,
}) {
  const meta = MODULES_META[modId];
  if (!meta) return null;

  return (
    <div className="rounded-[18px] bg-white border border-bale-border p-4 shadow-sm">
      {modId === 'TARGET_DANA_RUMAH' && (() => {
        const dpGoal = persona.goals.find((g) => /dp|rumah/i.test(g.title)) || persona.goals[0];
        const m = dpGoal ? getGoalMetrics(dpGoal) : null;
        return (
          <>
            <ModuleHeader Icon={Home} fg="#00529B" bg="#EEF5FC" title={meta.title} tag="Prioritas Utama" />
            {dpGoal && m && (
              <div className="mt-3 space-y-2">
                <div className="flex items-end justify-between">
                  <div>
                    <div className="text-[11px] text-bale-muted">Terkumpul</div>
                    <div className="text-[18px] font-bold text-btn-navy">{formatRupiah(dpGoal.currentAmount)}</div>
                  </div>
                  <div className="text-right">
                    <div className="text-[11px] text-bale-muted">Target DP</div>
                    <div className="text-[13px] font-bold text-bale-text">{formatRupiah(dpGoal.targetAmount)}</div>
                  </div>
                </div>
                <ProgressBar progress={m.progress} height={10} />
                <div className="flex justify-between text-[11.5px]">
                  <span className="text-bale-muted">Sisa {formatRupiah(m.remainingAmount)}</span>
                  <span className="font-bold text-bale-success">
                    {Math.round(m.progress * 100)}% • {formatCompactRupiah(m.suggestedMonthly)}/bln
                  </span>
                </div>
              </div>
            )}
            <ModuleButton label={meta.ctaLabel} onClick={() => (dpGoal ? onOpenGoal(dpGoal.id) : onNavigateTab('GOALS'))} />
          </>
        );
      })()}

      {modId === 'SIMULASI_KPR' && (
        <>
          <ModuleHeader Icon={Calculator} fg="#E53935" bg="#FDECEC" title={meta.title} tag="Indikatif" />
          <div className="mt-3 grid grid-cols-3 gap-2 rounded-xl bg-btn-light/80 p-3">
            <div>
              <div className="text-[10.5px] text-bale-muted">Harga Properti</div>
              <div className="text-[13px] font-bold text-bale-text">Rp780 jt</div>
            </div>
            <div>
              <div className="text-[10.5px] text-bale-muted">DP (15%)</div>
              <div className="text-[13px] font-bold text-bale-text">Rp117 jt</div>
            </div>
            <div className="text-right">
              <div className="text-[10.5px] text-bale-muted">Cicilan / bln</div>
              <div className="text-[13px] font-bold text-btn-blue">Rp5,8 jt</div>
            </div>
          </div>
          <p className="mt-2 text-[11.5px] text-bale-muted">
            Estimasi awal tenor 15 tahun. Bukan penawaran kredit mengikat.
          </p>
          <ModuleButton label={meta.ctaLabel} onClick={onOpenSimulator} />
        </>
      )}

      {modId === 'RENCANA_MENABUNG_OTOMATIS' && (
        <>
          <ModuleHeader Icon={CalendarClock} fg="#218B6D" bg="#E6F4EF" title={meta.title} tag="SiMuda RumahKu" />
          <div className="mt-3 flex items-center justify-between gap-2">
            <div>
              <div className="text-[11px] text-bale-muted">Setoran Terjadwal Disarankan</div>
              <div className="text-[16px] font-bold text-bale-text">Rp3.000.000 / bulan</div>
              <div className="text-[11.5px] text-bale-muted">Setiap tanggal 1 • Dapat diubah kapan saja</div>
            </div>
            <InfoPill text="Aktif" color="#218B6D" bg="#E6F4EF" />
          </div>
          <ModuleButton label={meta.ctaLabel} onClick={() => onOpenProduct('simuda_rumahku')} />
        </>
      )}

      {modId === 'KPR_SAYA' && (() => {
        const kpr = persona.kprSummary;
        const km = kpr ? getKprMetrics(kpr) : null;
        return (
          <>
            <ModuleHeader Icon={Building2} fg="#00529B" bg="#EEF5FC" title={meta.title} tag={kpr ? kpr.paymentStatus : 'Rumah'} />
            {kpr && km ? (
              <div className="mt-3 space-y-2">
                <div className="flex items-end justify-between">
                  <div>
                    <div className="text-[11px] text-bale-muted">Cicilan Bulanan</div>
                    <div className="text-[18px] font-bold text-btn-navy">{formatRupiah(kpr.monthlyInstallment)}</div>
                  </div>
                  <div className="text-right">
                    <div className="text-[11px] text-bale-muted">Jatuh Tempo</div>
                    <div className="text-[13px] font-bold text-btn-red">{kpr.nextDueDate}</div>
                  </div>
                </div>
                <ProgressBar progress={km.repaymentProgress} height={8} color="#218B6D" trackColor="#E6F4EF" />
                <div className="flex justify-between text-[11.5px]">
                  <span className="text-bale-muted">Sisa Pokok {formatCompactRupiah(kpr.remainingBalance)}</span>
                  <span className="font-bold text-bale-success">
                    {(km.repaymentProgress * 100).toFixed(1)}% terbayar
                  </span>
                </div>
              </div>
            ) : (
              <p className="mt-3 text-[12.5px] text-bale-muted">
                Belum ada KPR BTN aktif. Mulai persiapan kepemilikan rumah atau simulasi cicilan.
              </p>
            )}
            <ModuleButton label={meta.ctaLabel} onClick={() => onNavigateTab('RUMAH')} />
          </>
        );
      })()}

      {modId === 'PENGELUARAN_RUMAH_TANGGA' && (() => {
        const unpaid = persona.bills.filter((b) => b.status !== 'LUNAS');
        const totalMonthly = persona.bills.reduce((s, b) => s + b.amount, 0);
        return (
          <>
            <ModuleHeader Icon={ReceiptText} fg="#E8A33E" bg="#FFF5E6" title={meta.title} tag={`${unpaid.length} Belum Lunas`} />
            <div className="mt-3 flex items-end justify-between">
              <div>
                <div className="text-[11px] text-bale-muted">Total Tagihan Rutin</div>
                <div className="text-[16px] font-bold text-bale-text">{formatRupiah(totalMonthly)}</div>
              </div>
              <div className="text-right">
                <div className="text-[11px] text-bale-muted">Pengingat Terdekat</div>
                <div className="text-[13px] font-bold text-btn-red">{unpaid[0]?.dueDate || 'Tidak ada'}</div>
              </div>
            </div>
            <p className="mt-2 text-[11.5px] text-bale-muted">
              Listrik, Air, Internet, BPJS, dan PBB tercatat rapi dalam satu tempat.
            </p>
            <ModuleButton label={meta.ctaLabel} onClick={onOpenBills} />
          </>
        );
      })()}

      {modId === 'TARGET_KEUANGAN_KELUARGA' && (
        <>
          <ModuleHeader Icon={Users} fg="#2877BD" bg="#EEF5FC" title={meta.title} tag={`${persona.goals.length} Target Aktif`} />
          <div className="mt-3 space-y-2.5">
            {persona.goals.slice(0, 3).map((g) => {
              const gm = getGoalMetrics(g);
              return (
                <div key={g.id}>
                  <div className="flex justify-between text-[12.5px] mb-1">
                    <span className="font-semibold text-bale-text">{g.title}</span>
                    <span className="font-bold text-btn-blue">{Math.round(gm.progress * 100)}%</span>
                  </div>
                  <ProgressBar progress={gm.progress} height={6} />
                </div>
              );
            })}
          </div>
          <ModuleButton label={meta.ctaLabel} onClick={() => onNavigateTab('GOALS')} />
        </>
      )}

      {modId === 'RINGKASAN_KEUANGAN' && (() => {
        const net = persona.monthlyIncome - persona.monthlyExpense;
        const maxVal = Math.max(persona.monthlyIncome, persona.monthlyExpense, 1);
        const incH = Math.max(18, Math.round((persona.monthlyIncome / maxVal) * 64));
        const expH = Math.max(18, Math.round((persona.monthlyExpense / maxVal) * 64));
        return (
          <>
            <ModuleHeader Icon={TrendingUp} fg="#00529B" bg="#EEF5FC" title={meta.title} tag="Rekening BTN" />
            <div className="mt-3 flex items-center justify-between gap-3">
              <div className="space-y-2">
                <div>
                  <div className="text-[11px] text-bale-muted">Pemasukan (BTN)</div>
                  <div className="text-[15px] font-bold text-bale-success">{formatCompactRupiah(persona.monthlyIncome)}</div>
                </div>
                <div>
                  <div className="text-[11px] text-bale-muted">Pengeluaran (BTN)</div>
                  <div className="text-[15px] font-bold text-btn-red">{formatCompactRupiah(persona.monthlyExpense)}</div>
                </div>
              </div>
              <div className="flex items-end gap-2.5 h-[72px] pr-2">
                <div className="w-8 rounded-t-lg bg-bale-success transition-all" style={{ height: `${incH}px` }} />
                <div className="w-8 rounded-t-lg bg-btn-red transition-all" style={{ height: `${expH}px` }} />
              </div>
            </div>
            <p className="mt-2 text-[11.5px] text-bale-muted">
              Selisih {formatRupiah(net, true)} • Hanya mencakup data rekening BTN (tidak terhubung bank lain).
            </p>
            <ModuleButton label={meta.ctaLabel} onClick={onOpenInsight} />
          </>
        );
      })()}

      {modId === 'TABUNGAN_DAN_INVESTASI' && (
        <>
          <ModuleHeader Icon={PiggyBank} fg="#218B6D" bg="#E6F4EF" title={meta.title} tag="Growth BTN" />
          <p className="mt-2.5 text-[12px] text-bale-muted">
            Tambahkan nilai lebih untuk dana di BTN tanpa perlu memindahkan bank utama.
          </p>
          <div className="mt-2.5 flex gap-2 overflow-x-auto no-scrollbar pb-1">
            {BTN_PRODUCTS.filter((p) => p.id !== 'btn_batara').map((product) => (
              <button
                key={product.id}
                type="button"
                onClick={() => onOpenProduct(product.id)}
                className="shrink-0 text-left rounded-xl bg-btn-light border border-btn-blue/20 px-3 py-2 hover:bg-btn-ice transition"
              >
                <div className="text-[12.5px] font-bold text-btn-navy">{product.name}</div>
                <div className="text-[10.5px] font-semibold text-btn-blue">{product.badge}</div>
              </button>
            ))}
          </div>
          <ModuleButton label={meta.ctaLabel} onClick={() => onNavigateTab('GOALS')} />
        </>
      )}

      {modId === 'BENEFIT_KHUSUS' && (() => {
        const tier = TIER_META[persona.membershipTier] || TIER_META.BRONZE;
        return (
          <>
            <ModuleHeader Icon={Award} fg={tier.fg} bg={tier.bg} title={meta.title} tag={tier.badgeLabel} />
            <div
              className="mt-3 rounded-xl p-3 flex items-center justify-between"
              style={{ backgroundColor: tier.bg }}
            >
              <div>
                <div className="text-[11px] font-medium" style={{ color: tier.fg }}>Saldo balé Poin</div>
                <div className="text-[19px] font-bold text-btn-navy">{persona.balePoints} Poin</div>
              </div>
              <Sparkles className="w-7 h-7 text-tier-gold" />
            </div>
            <p className="mt-2 text-[11.5px] text-bale-muted">
              Tukarkan poin dengan voucher rumah tangga, edukasi properti, dan mitra pilihan (simulasi).
            </p>
            <ModuleButton label={meta.ctaLabel} onClick={onOpenMembership} />
          </>
        );
      })()}
    </div>
  );
}
