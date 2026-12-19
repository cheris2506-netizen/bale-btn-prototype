import React from 'react';
import {
  Calculator,
  CheckCircle2,
  ChevronRight,
  Download,
  FileText,
  Headset,
  MapPin,
  PiggyBank,
  ReceiptText,
} from 'lucide-react';
import {
  PROPERTY_LISTINGS,
  formatCompactRupiah,
  formatRupiah,
  getGoalMetrics,
  getKprMetrics,
} from '../data/mockData.js';
import { InfoPill, ProgressBar, SectionHeader, SimulationBadge } from '../components/Shared.jsx';

export default function RumahScreen({
  persona,
  onOpenInstallment,
  onOpenSimulator,
  onOpenProperty,
  onOpenGoal,
  onCreateGoal,
  onSimulateDownload,
  onContactSupport,
}) {
  if (persona.hasExistingKpr && persona.kprSummary) {
    const kpr = persona.kprSummary;
    const { paidAmount, repaymentProgress } = getKprMetrics(kpr);

    return (
      <div className="px-4 pt-2 pb-8 space-y-4 animate-fade-in">
        {/* Existing KPR Hero Card (BCA RumahSaya-inspired) */}
        <section className="rounded-[20px] bg-white border border-bale-border overflow-hidden shadow-sm">
          <div className="relative h-[175px]">
            <img
              src="/assets/property_house_modern.png"
              alt={kpr.propertyName}
              className="w-full h-full object-cover"
            />
            <div className="absolute inset-0 bg-gradient-to-b from-transparent via-btn-navy/20 to-btn-navy/85" />
            <div className="absolute top-3 left-3 right-3 flex items-center justify-between">
              <InfoPill text={kpr.paymentStatus} color="#218B6D" bg="#E6F4EF" />
              <SimulationBadge label="Data Simulasi" onDark />
            </div>
            <div className="absolute bottom-3 left-3.5 right-3.5 text-white">
              <h2 className="text-[16px] font-bold leading-snug">{kpr.propertyName}</h2>
              <div className="mt-0.5 flex items-center gap-1 text-[11.5px] text-white/85">
                <MapPin className="w-3.5 h-3.5 shrink-0" />
                <span className="truncate">{kpr.propertyAddress}</span>
              </div>
            </div>
          </div>

          <div className="p-4 space-y-3">
            <div className="flex items-end justify-between gap-2">
              <div>
                <div className="text-[11px] text-bale-muted">Sisa Pokok Pinjaman</div>
                <div className="text-[20px] font-bold text-btn-navy">{formatRupiah(kpr.remainingBalance)}</div>
              </div>
              <div className="text-right">
                <div className="text-[11px] text-bale-muted">Plafon Awal</div>
                <div className="text-[13.5px] font-bold text-bale-text">{formatCompactRupiah(kpr.originalLoan)}</div>
              </div>
            </div>

            <div>
              <div className="flex justify-between text-[12px] mb-1.5">
                <span className="text-bale-muted">Progres Pelunasan</span>
                <span className="font-bold text-bale-success">
                  {(repaymentProgress * 100).toFixed(1)}% ({formatCompactRupiah(paidAmount)})
                </span>
              </div>
              <ProgressBar progress={repaymentProgress} height={10} color="#218B6D" trackColor="#E6F4EF" />
            </div>

            <div className="grid grid-cols-3 gap-2 rounded-xl bg-btn-light p-3">
              <div>
                <div className="text-[10.5px] text-bale-muted">Angsuran / Bln</div>
                <div className="text-[12.5px] font-bold text-btn-blue">{formatRupiah(kpr.monthlyInstallment)}</div>
              </div>
              <div className="text-center">
                <div className="text-[10.5px] text-bale-muted">Jatuh Tempo</div>
                <div className="text-[12.5px] font-bold text-btn-red">{kpr.nextDueDate}</div>
              </div>
              <div className="text-right">
                <div className="text-[10.5px] text-bale-muted">Sisa Tenor</div>
                <div className="text-[12.5px] font-bold text-btn-navy">{kpr.remainingTenorYears} Tahun</div>
              </div>
            </div>
          </div>
        </section>

        {/* Installment History */}
        <section className="rounded-[18px] bg-white border border-bale-border p-4">
          <SectionHeader title="Jadwal & Riwayat Angsuran" />
          <p className="text-[12px] text-bale-muted mt-0.5">
            Ketuk angsuran untuk melihat rincian pokok, bunga, dan bukti bayar simulasi.
          </p>
          <div className="mt-2.5 divide-y divide-bale-divider">
            {kpr.installments.map((inst) => {
              const paid = inst.status === 'Lunas';
              return (
                <button
                  key={inst.id}
                  type="button"
                  onClick={() => onOpenInstallment(inst.id)}
                  className="w-full py-2.5 flex items-center gap-3 text-left hover:bg-bale-bg/70 rounded-xl px-1 -mx-1 transition"
                >
                  <div
                    className={`w-9 h-9 rounded-full flex items-center justify-center shrink-0 ${
                      paid ? 'bg-bale-successSoft text-bale-success' : 'bg-btn-light text-btn-blue'
                    }`}
                  >
                    {paid ? <CheckCircle2 className="w-5 h-5" /> : <ReceiptText className="w-5 h-5" />}
                  </div>
                  <div className="min-w-0 flex-1">
                    <div className="text-[13.5px] font-semibold text-bale-text truncate">
                      Angsuran #{inst.sequenceNumber} • {inst.periodLabel}
                    </div>
                    <div className="text-[11.5px] text-bale-muted">Jatuh tempo {inst.dueDate}</div>
                  </div>
                  <div className="text-right shrink-0">
                    <div className="text-[13px] font-bold text-bale-text">{formatCompactRupiah(inst.amount)}</div>
                    <InfoPill
                      text={inst.status}
                      color={paid ? '#218B6D' : '#00529B'}
                      bg={paid ? '#E6F4EF' : '#EEF5FC'}
                      className="mt-0.5 !text-[10px] !px-2"
                    />
                  </div>
                </button>
              );
            })}
          </div>
        </section>

        {/* Documents */}
        <section className="rounded-[18px] bg-white border border-bale-border p-4 space-y-2">
          <SectionHeader title="Dokumen & Ringkasan KPR" />
          <p className="text-[11.5px] text-bale-muted">No. Kontrak: {kpr.contractNumber} (Simulasi)</p>
          {kpr.documents.map((doc) => (
            <button
              key={doc}
              type="button"
              onClick={() => onSimulateDownload(doc)}
              className="w-full flex items-center gap-2.5 rounded-xl bg-btn-light/60 hover:bg-btn-ice px-3 py-2.5 text-left transition"
            >
              <FileText className="w-4 h-4 text-btn-blue shrink-0" />
              <span className="text-[12px] font-medium text-btn-navy flex-1 truncate">{doc}</span>
              <Download className="w-4 h-4 text-btn-blue shrink-0" />
            </button>
          ))}
        </section>

        <div className="grid grid-cols-2 gap-2.5">
          <button
            type="button"
            onClick={onOpenSimulator}
            className="h-[44px] rounded-xl border border-btn-blue/40 text-btn-blue text-[13px] font-bold flex items-center justify-center gap-1.5 hover:bg-btn-light transition"
          >
            <Calculator className="w-4 h-4" />
            Simulasi KPR
          </button>
          <button
            type="button"
            onClick={onContactSupport}
            className="h-[44px] rounded-xl bg-btn-blue text-white text-[13px] font-bold flex items-center justify-center gap-1.5 hover:bg-btn-navy transition"
          >
            <Headset className="w-4 h-4" />
            Bantuan BTN
          </button>
        </div>
      </div>
    );
  }

  // Aspiring homeowner mode (Linda / Salma)
  const dpGoal = persona.goals.find((g) => /dp|rumah/i.test(g.title));
  const dpMetrics = dpGoal ? getGoalMetrics(dpGoal) : null;

  return (
    <div className="px-4 pt-2 pb-8 space-y-4 animate-fade-in">
      <section className="rounded-[20px] bg-white border border-bale-border overflow-hidden shadow-sm">
        <div className="relative h-[165px]">
          <img
            src="/assets/home_savings_hero.png"
            alt="Persiapan rumah pertama"
            className="w-full h-full object-cover"
          />
          <SimulationBadge label="#BangunRumahBangunMasaDepan" onDark className="absolute top-3 left-3" />
        </div>
        <div className="p-4">
          <h2 className="text-[17px] font-bold text-btn-navy leading-snug">
            Wujudkan Rumah Pertamamu Secara Terencana
          </h2>
          <p className="mt-1.5 text-[12.5px] text-bale-muted">
            Belum memiliki KPR BTN aktif? Hitung kemampuan cicilan, pantau tabungan DP, dan jelajahi hunian mitra balé Properti.
          </p>
          <button
            type="button"
            onClick={onOpenSimulator}
            className="mt-3.5 w-full h-[46px] rounded-[14px] bg-btn-blue hover:bg-btn-navy text-white text-[13.5px] font-bold flex items-center justify-center gap-1 transition"
          >
            Mulai Persiapan Rumah
            <ChevronRight className="w-4 h-4" />
          </button>
        </div>
      </section>

      <section className="rounded-[18px] bg-white border border-bale-border p-4">
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <PiggyBank className="w-5 h-5 text-btn-blue" />
            <h3 className="text-[14px] font-bold text-btn-navy">Kesiapan Dana DP Rumah</h3>
          </div>
          <SimulationBadge label="Simulasi" />
        </div>

        {dpGoal && dpMetrics ? (
          <div className="mt-3 space-y-2">
            <div className="text-[20px] font-bold text-btn-blue">{formatRupiah(dpGoal.currentAmount)}</div>
            <div className="text-[12px] text-bale-muted">
              dari target {formatRupiah(dpGoal.targetAmount)} ({dpGoal.linkedProductName})
            </div>
            <ProgressBar progress={dpMetrics.progress} height={10} />
            <button
              type="button"
              onClick={() => onOpenGoal(dpGoal.id)}
              className="mt-2 w-full h-[40px] rounded-xl border border-btn-blue/40 text-btn-blue text-[12.5px] font-bold hover:bg-btn-light transition"
            >
              Kelola Target Dana Rumah
            </button>
          </div>
        ) : (
          <div className="mt-2.5 space-y-2.5">
            <p className="text-[12px] text-bale-muted">
              Mulai catat target uang muka rumah pertamamu agar lebih terarah.
            </p>
            <button
              type="button"
              onClick={onCreateGoal}
              className="w-full h-[40px] rounded-xl border border-btn-blue/40 text-btn-blue text-[12.5px] font-bold hover:bg-btn-light transition"
            >
              + Buat Target Dana DP
            </button>
          </div>
        )}
      </section>

      <section className="rounded-[18px] bg-btn-light border border-btn-blue/15 p-4 space-y-1.5">
        <h3 className="text-[14px] font-bold text-btn-navy">Tahapan Proses KPR BTN</h3>
        {[
          '1. Siapkan tabungan DP & dana cadangan',
          '2. Hitung simulasi kemampuan angsuran',
          '3. Pilih hunian di balé Properti',
          '4. Pengajuan, verifikasi & akad kredit',
        ].map((step) => (
          <p key={step} className="text-[12px] font-medium text-btn-navy">{step}</p>
        ))}
      </section>

      <section className="space-y-2.5">
        <SectionHeader title="Jelajahi balé Properti" actionLabel="Simulasi KPR" onAction={onOpenSimulator} />
        {PROPERTY_LISTINGS.map((prop) => (
          <button
            key={prop.id}
            type="button"
            onClick={() => onOpenProperty(prop.id)}
            className="w-full rounded-2xl bg-white border border-bale-border p-3 flex items-center gap-3 text-left hover:border-btn-blue/40 transition"
          >
            <img
              src="/assets/property_house_modern.png"
              alt={prop.name}
              className="w-20 h-20 rounded-xl object-cover shrink-0"
            />
            <div className="min-w-0 flex-1">
              <InfoPill text={prop.categoryTag} color="#00529B" bg="#EEF5FC" className="!text-[10px]" />
              <div className="mt-1 text-[13.5px] font-bold text-btn-navy truncate">{prop.name}</div>
              <div className="text-[11.5px] text-bale-muted truncate">{prop.location}</div>
              <div className="mt-1 text-[11px] font-bold text-btn-blue">
                {formatCompactRupiah(prop.price)} • ~{formatCompactRupiah(prop.estimatedInstallment)}/bln
              </div>
            </div>
            <ChevronRight className="w-4 h-4 text-bale-muted shrink-0" />
          </button>
        ))}
      </section>
    </div>
  );
}
