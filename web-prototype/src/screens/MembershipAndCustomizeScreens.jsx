import React, { useState } from 'react';
import {
  ArrowDown,
  ArrowUp,
  Award,
  CheckCircle2,
  EyeOff,
  RotateCcw,
  Star,
} from 'lucide-react';
import {
  MODULES_META,
  PERSONA_META,
  REWARD_CATALOG,
  TIER_META,
} from '../data/mockData.js';
import { InfoPill, ProgressBar, SimulationBadge, SubScreenTopBar } from '../components/Shared.jsx';

export function MembershipScreen({ persona, onRedeem, onDemoTierSelect, onBack }) {
  const tier = TIER_META[persona.membershipTier] || TIER_META.BRONZE;
  const progress = tier.nextTierTarget
    ? Math.min(1, Math.max(0, (persona.balePoints - tier.minPoints) / Math.max(1, tier.nextTierTarget - tier.minPoints)))
    : 1;

  const benefits =
    tier.id === 'GOLD'
      ? ['Privilege mitra properti & interior premium', 'Penawaran renovasi & perlengkapan rumah', 'Prioritas bantuan nasabah sesuai ketersediaan']
      : tier.id === 'SILVER'
      ? ['Benefit balé Poin lebih luas', 'Diskon terkait kebutuhan rumah tangga', 'Akses prioritas promo & webinar finansial']
      : ['Perolehan balé Poin dasar', 'Penawaran merchant pilihan', 'Pengingat target menabung & edukasi finansial'];

  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar title="balé Membership" subtitle="#BaleKeBalé Loyalty" onBack={onBack} />
      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-3.5 animate-fade-in">
        <div
          className="rounded-[20px] p-4 border space-y-2.5"
          style={{ backgroundColor: tier.bg, borderColor: `${tier.fg}66` }}
        >
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2">
              <Award className="w-7 h-7" style={{ color: tier.fg }} />
              <div>
                <div className="text-[17px] font-bold text-btn-navy">{tier.badgeLabel}</div>
                <div className="text-[13px] font-bold" style={{ color: tier.fg }}>
                  {persona.balePoints} balé Poin
                </div>
              </div>
            </div>
            <SimulationBadge label="Ilustrasi" />
          </div>
          <p className="text-[12px] text-btn-navy">{tier.summary}</p>
          <ProgressBar progress={progress} height={9} color={tier.fg} trackColor="rgba(255,255,255,0.7)" />
          <p className="text-[11px] font-semibold" style={{ color: tier.fg }}>
            {tier.nextTierTarget
              ? `${Math.max(0, tier.nextTierTarget - persona.balePoints)} poin lagi menuju ${tier.nextTierName} (ambang batas ilustratif).`
              : 'Kamu telah mencapai level tertinggi Gold Member!'}
          </p>
        </div>

        <div className="rounded-2xl bg-white border border-bale-border p-3.5 space-y-2">
          <div className="text-[13px] font-bold text-btn-navy">Uji Tampilan Level (Mode Demo)</div>
          <div className="grid grid-cols-3 gap-2">
            {Object.values(TIER_META).map((t) => {
              const active = t.id === persona.membershipTier;
              return (
                <button
                  key={t.id}
                  type="button"
                  onClick={() => onDemoTierSelect(t.id)}
                  className="rounded-xl py-2.5 text-[12.5px] font-bold border transition"
                  style={{
                    color: active ? t.fg : '#697586',
                    backgroundColor: active ? t.bg : '#F7F9FC',
                    borderColor: active ? t.fg : '#E2E8F0',
                  }}
                >
                  {t.title}
                </button>
              );
            })}
          </div>
          <p className="text-[10.5px] text-bale-muted">
            Ambang batas dan kriteria pada prototipe ini bersifat ilustratif, bukan aturan resmi BTN.
          </p>
        </div>

        <div className="rounded-2xl bg-white border border-bale-border p-4 space-y-2">
          <h3 className="text-[14.5px] font-bold text-btn-navy">Keuntungan Level {tier.title}</h3>
          {benefits.map((b) => (
            <div key={b} className="flex items-center gap-2 text-[12.5px] text-bale-text">
              <CheckCircle2 className="w-4 h-4 text-bale-success shrink-0" />
              {b}
            </div>
          ))}
        </div>

        <div className="space-y-2.5">
          <h3 className="text-[14.5px] font-bold text-btn-navy">Tukar balé Poin (Simulasi)</h3>
          {REWARD_CATALOG.map((reward) => {
            const minMeta = TIER_META[reward.minTier];
            const eligible = tier.order >= minMeta.order;
            const canAfford = persona.balePoints >= reward.pointsCost;
            return (
              <div key={reward.id} className="rounded-2xl bg-white border border-bale-border p-3.5 space-y-1.5">
                <div className="flex items-center justify-between gap-2">
                  <InfoPill text={`Min. ${minMeta.title}`} color={minMeta.fg} bg={minMeta.bg} className="!text-[10px]" />
                  <div className="flex items-center gap-1 text-[12.5px] font-bold text-btn-navy">
                    <Star className="w-3.5 h-3.5 text-tier-gold fill-tier-gold" />
                    {reward.pointsCost} Poin
                  </div>
                </div>
                <div className="text-[13.5px] font-bold text-btn-navy">{reward.title}</div>
                <div className="text-[11.5px] text-bale-muted">
                  {reward.partner} • {reward.description}
                </div>
                <button
                  type="button"
                  disabled={!eligible || !canAfford}
                  onClick={() => onRedeem(reward)}
                  className="mt-1 w-full h-[38px] rounded-xl bg-btn-blue hover:bg-btn-navy disabled:bg-bale-border disabled:text-bale-muted text-white text-[12px] font-bold transition"
                >
                  {!eligible ? `Khusus ${minMeta.title} ke atas` : !canAfford ? 'Poin Belum Cukup' : 'Tukar Sekarang'}
                </button>
              </div>
            );
          })}
        </div>

        {persona.redemptions.length > 0 && (
          <div className="rounded-2xl bg-white border border-bale-border p-4 space-y-2">
            <h3 className="text-[13.5px] font-bold text-btn-navy">Riwayat Penukaran</h3>
            <div className="divide-y divide-bale-divider">
              {persona.redemptions.map((rec) => (
                <div key={rec.id} className="py-2 flex items-center justify-between gap-2">
                  <div>
                    <div className="text-[12px] font-semibold text-bale-text">{rec.rewardTitle}</div>
                    <div className="text-[11px] text-bale-success">
                      {rec.date} • Kode: {rec.voucherCode}
                    </div>
                  </div>
                  <span className="text-[12px] font-bold text-btn-navy shrink-0">-{rec.pointsUsed} Poin</span>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

export function CustomizeDashboardScreen({ persona, onSave, onRestoreRecommended, onBack }) {
  const [selected, setSelected] = useState([...persona.enabledModules]);

  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar title="Atur Dashboard Beranda" subtitle="Pilih & urutkan 3 modul" onBack={onBack} />
      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-3 animate-fade-in">
        <div className="rounded-xl bg-btn-light p-3 text-[12px] text-btn-navy">
          Tampilkan, sembunyikan, atau ubah urutan 3 modul utama di Beranda untuk menyesuaikan prioritas finansialmu.
        </div>

        <div className="flex items-center justify-between">
          <h3 className="text-[14.5px] font-bold text-btn-navy">Modul Ditampilkan ({selected.length}/3)</h3>
          <button
            type="button"
            onClick={() => {
              setSelected([...persona.recommendedModules]);
              onRestoreRecommended();
            }}
            className="inline-flex items-center gap-1 rounded-full border border-btn-blue/40 px-2.5 py-1 text-[11px] font-bold text-btn-blue"
          >
            <RotateCcw className="w-3.5 h-3.5" />
            Reset
          </button>
        </div>

        {selected.length === 0 ? (
          <div className="rounded-xl bg-white border border-bale-border p-4 text-[12.5px] text-bale-muted">
            Pilih minimal 1 modul dari daftar di bawah.
          </div>
        ) : (
          selected.map((id, idx) => {
            const m = MODULES_META[id];
            return (
              <div
                key={id}
                className="rounded-[14px] bg-white border-[1.5px] border-btn-blue px-3 py-2.5 flex items-center gap-2"
              >
                <div className="w-7 h-7 rounded-full bg-btn-light text-btn-blue font-bold text-[12.5px] flex items-center justify-center shrink-0">
                  {idx + 1}
                </div>
                <div className="min-w-0 flex-1">
                  <div className="text-[13px] font-bold text-btn-navy truncate">{m.title}</div>
                  <div className="text-[11px] text-bale-muted truncate">{m.description}</div>
                </div>
                <button
                  type="button"
                  disabled={idx === 0}
                  onClick={() => {
                    const next = [...selected];
                    [next[idx - 1], next[idx]] = [next[idx], next[idx - 1]];
                    setSelected(next);
                  }}
                  aria-label="Naikkan"
                  className="p-1.5 text-btn-blue disabled:opacity-30"
                >
                  <ArrowUp className="w-4 h-4" />
                </button>
                <button
                  type="button"
                  disabled={idx === selected.length - 1}
                  onClick={() => {
                    const next = [...selected];
                    [next[idx + 1], next[idx]] = [next[idx], next[idx + 1]];
                    setSelected(next);
                  }}
                  aria-label="Turunkan"
                  className="p-1.5 text-btn-blue disabled:opacity-30"
                >
                  <ArrowDown className="w-4 h-4" />
                </button>
                <button
                  type="button"
                  onClick={() => setSelected(selected.filter((x) => x !== id))}
                  aria-label="Sembunyikan"
                  className="p-1.5 text-bale-muted hover:text-btn-red"
                >
                  <EyeOff className="w-4 h-4" />
                </button>
              </div>
            );
          })
        )}

        <h3 className="text-[13.5px] font-bold text-btn-navy pt-2">Modul Lainnya</h3>
        {Object.values(MODULES_META)
          .filter((m) => !selected.includes(m.id))
          .map((m) => (
            <button
              key={m.id}
              type="button"
              disabled={selected.length >= 3}
              onClick={() => setSelected([...selected, m.id])}
              className="w-full rounded-[14px] bg-white border border-bale-border p-3 flex items-center justify-between gap-2 text-left disabled:opacity-60 hover:border-btn-blue/40 transition"
            >
              <div className="min-w-0">
                <div className="text-[13px] font-semibold text-bale-text truncate">{m.title}</div>
                <div className="text-[11px] text-bale-muted line-clamp-1">{m.description}</div>
              </div>
              <InfoPill
                text={selected.length < 3 ? '+ Tampilkan' : 'Maks 3'}
                color={selected.length < 3 ? '#00529B' : '#697586'}
                bg={selected.length < 3 ? '#EEF5FC' : '#F7F9FC'}
                className="!text-[10px] shrink-0"
              />
            </button>
          ))}
      </div>

      <div className="bg-white border-t border-bale-divider px-4 py-3 shrink-0">
        <button
          type="button"
          disabled={selected.length === 0}
          onClick={() => onSave(selected)}
          className="w-full h-[48px] rounded-[14px] bg-btn-blue hover:bg-btn-navy disabled:opacity-50 text-white text-[14px] font-bold transition"
        >
          Simpan Susunan Beranda
        </button>
      </div>
    </div>
  );
}

export function PersonaSwitcherSheet({
  activePersonaId,
  personas,
  onSelectPersona,
  onStartOnboarding,
  onDismiss,
}) {
  return (
    <div
      className="fixed inset-0 z-50 bg-black/45 flex items-end sm:items-center justify-center p-0 sm:p-4"
      onClick={onDismiss}
    >
      <div
        className="w-full max-w-[410px] rounded-t-[24px] sm:rounded-[24px] bg-white p-5 space-y-3 shadow-2xl animate-fade-in"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between">
          <h2 className="text-[17px] font-bold text-btn-navy">Mode Demo — Pilih Persona</h2>
          <SimulationBadge label="Demo Only" />
        </div>
        <p className="text-[12px] text-bale-muted">
          Kontrol demonstrasi untuk menampilkan 3 variasi Beranda #PartnerBalé secara instan.
        </p>

        <div className="space-y-2">
          {Object.values(PERSONA_META).map((meta) => {
            const p = personas[meta.id];
            const active = meta.id === activePersonaId;
            const tier = TIER_META[p.membershipTier];
            return (
              <button
                key={meta.id}
                type="button"
                onClick={() => onSelectPersona(meta.id)}
                className={`w-full rounded-[14px] p-3 flex items-center gap-3 text-left border transition ${
                  active ? 'bg-btn-light border-btn-blue' : 'bg-bale-bg border-bale-border'
                }`}
              >
                <div
                  className={`w-10 h-10 rounded-full flex items-center justify-center font-bold shrink-0 ${
                    active ? 'bg-btn-blue text-white' : 'bg-btn-light text-btn-blue'
                  }`}
                >
                  {meta.displayName.slice(0, 1)}
                </div>
                <div className="min-w-0 flex-1">
                  <div className="flex items-center gap-1.5 flex-wrap">
                    <span className="text-[13.5px] font-bold text-btn-navy">{meta.displayName}</span>
                    <InfoPill text={tier.title} color={tier.fg} bg={tier.bg} className="!text-[10px]" />
                  </div>
                  <div className="text-[11px] font-semibold text-btn-blue">{meta.roleTagline}</div>
                  <div className="text-[11px] text-bale-muted line-clamp-2">{meta.summary}</div>
                </div>
                {active && <CheckCircle2 className="w-5 h-5 text-btn-blue shrink-0" />}
              </button>
            );
          })}
        </div>

        <button
          type="button"
          onClick={onStartOnboarding}
          className="w-full h-[44px] rounded-xl border border-btn-blue text-btn-blue text-[13px] font-bold hover:bg-btn-light transition"
        >
          Uji Alur Onboarding (7 Langkah)
        </button>
      </div>
    </div>
  );
}
