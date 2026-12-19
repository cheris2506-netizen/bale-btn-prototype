import React from 'react';
import {
  ArrowLeft,
  ArrowLeftRight,
  Award,
  Bell,
  ChevronRight,
  Eye,
  EyeOff,
  QrCode,
  ReceiptText,
  Send,
  Star,
  Wallet,
  Receipt,
} from 'lucide-react';
import { TIER_META, formatRupiah } from '../data/mockData.js';

export function BaleWordmark() {
  return (
    <div className="flex items-center gap-1 select-none">
      <span className="text-[22px] font-bold tracking-[-0.04em] text-btn-navy leading-none">balé</span>
      <span className="text-[11px] font-medium text-bale-muted pt-1">by</span>
      <img src="/assets/btn_logo.png" alt="Logo Bank BTN" className="h-[16px] w-auto object-contain" />
    </div>
  );
}

export function SimulationBadge({ label = 'Data Simulasi', onDark = false, className = '' }) {
  return (
    <span
      className={`inline-flex items-center rounded-full px-2 py-0.5 text-[10px] font-semibold border whitespace-nowrap ${
        onDark
          ? 'bg-white/15 border-white/30 text-white'
          : 'bg-btn-light border-btn-secondary/20 text-btn-blue'
      } ${className}`}
    >
      {label}
    </span>
  );
}

export function InfoPill({ text, color = '#00529B', bg = '#EEF5FC', className = '' }) {
  return (
    <span
      className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-[11px] font-semibold whitespace-nowrap ${className}`}
      style={{ color, backgroundColor: bg }}
    >
      {text}
    </span>
  );
}

export function MembershipBadge({ tier }) {
  const meta = TIER_META[tier] || TIER_META.BRONZE;
  return (
    <span
      className="inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 text-[11px] font-bold border whitespace-nowrap"
      style={{ color: meta.fg, backgroundColor: meta.bg, borderColor: `${meta.fg}55` }}
    >
      <Award className="w-3.5 h-3.5" style={{ color: meta.fg }} />
      {meta.badgeLabel}
    </span>
  );
}

export function ProgressBar({ progress = 0, height = 8, color = '#00529B', trackColor = '#EEF5FC' }) {
  const pct = Math.max(0, Math.min(100, progress * 100));
  return (
    <div
      className="w-full rounded-full overflow-hidden"
      style={{ height: `${height}px`, backgroundColor: trackColor }}
    >
      <div
        className="h-full rounded-full transition-all duration-500 ease-out"
        style={{ width: `${pct}%`, backgroundColor: color }}
      />
    </div>
  );
}

export function BaleHeader({
  persona,
  onPointsClick,
  onPersonaSwitchClick,
  onNotificationsClick,
  onReceiptsClick,
}) {
  const unreadCount = persona.notifications.filter((n) => !n.isRead).length;
  return (
    <header className="px-4 pt-3 pb-2 bg-bale-bg">
      <div className="flex items-center justify-between gap-2">
        <BaleWordmark />
        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={onPointsClick}
            className="inline-flex items-center gap-1 rounded-full bg-white border border-bale-border px-2.5 py-1.5 text-[11px] font-bold text-bale-text shadow-sm hover:bg-btn-light transition"
          >
            <Star className="w-3.5 h-3.5 text-tier-gold fill-tier-gold" />
            {persona.balePoints} Poin
          </button>
          <button
            type="button"
            onClick={onPersonaSwitchClick}
            className="inline-flex items-center gap-1 rounded-full bg-btn-light border border-btn-blue/25 px-2.5 py-1.5 text-[11px] font-bold text-btn-blue hover:bg-btn-ice transition"
          >
            <ArrowLeftRight className="w-3.5 h-3.5" />
            Demo
          </button>
        </div>
      </div>

      <div className="mt-2.5 flex items-center justify-between gap-2">
        <button
          type="button"
          onClick={onPointsClick}
          className="flex items-center gap-2.5 text-left min-w-0 flex-1 rounded-xl py-0.5 hover:opacity-90 transition"
        >
          <div className="w-9 h-9 rounded-full bg-gradient-to-br from-btn-blue to-btn-logo text-white flex items-center justify-center font-bold text-base shrink-0">
            {persona.userName.slice(0, 1).toUpperCase()}
          </div>
          <div className="min-w-0">
            <div className="text-[15px] font-bold text-bale-text truncate leading-tight">
              Halo, {persona.userName}!
            </div>
            <div className="mt-0.5">
              <MembershipBadge tier={persona.membershipTier} />
            </div>
          </div>
        </button>

        <div className="flex items-center gap-1 shrink-0">
          <button
            type="button"
            onClick={onNotificationsClick}
            aria-label="Notifikasi"
            className="relative w-10 h-10 rounded-full flex items-center justify-center text-bale-text hover:bg-white transition"
          >
            <Bell className="w-5 h-5" />
            {unreadCount > 0 && (
              <span className="w-2 h-2 rounded-full bg-btn-red absolute top-2 right-2.5" />
            )}
          </button>
          <button
            type="button"
            onClick={onReceiptsClick}
            aria-label="Bukti Transaksi"
            className="w-10 h-10 rounded-full flex items-center justify-center text-bale-text hover:bg-white transition"
          >
            <ReceiptText className="w-5 h-5" />
          </button>
        </div>
      </div>
    </header>
  );
}

export function BaleSegmentedTabs({ activeTab, onSelect }) {
  const tabs = [
    { id: 'RUMAH', label: 'Rumah' },
    { id: 'BERANDA', label: 'Beranda' },
    { id: 'GOALS', label: 'Goals' },
  ];
  return (
    <div className="px-4 pb-2 bg-bale-bg">
      <div className="flex items-center gap-1 p-1 rounded-full bg-white border border-bale-border shadow-sm">
        {tabs.map((tab) => {
          const active = activeTab === tab.id;
          return (
            <button
              key={tab.id}
              type="button"
              onClick={() => onSelect(tab.id)}
              className={`flex-1 h-[40px] rounded-full text-[13px] transition-all duration-200 ${
                active
                  ? 'bg-btn-blue text-white font-bold shadow-sm'
                  : 'text-bale-muted font-medium hover:text-btn-navy hover:bg-btn-light/60'
              }`}
            >
              {tab.label}
            </button>
          );
        })}
      </div>
    </div>
  );
}

export function AccountSummaryCard({ account, hideBalance, onToggleHide, onViewAll }) {
  return (
    <div
      onClick={onViewAll}
      role="button"
      tabIndex={0}
      onKeyDown={(e) => e.key === 'Enter' && onViewAll()}
      className="w-full rounded-[20px] p-4 bg-gradient-to-br from-btn-blue to-btn-navy text-white shadow-md cursor-pointer transition hover:shadow-lg"
    >
      <div className="flex items-center justify-between gap-2">
        <div className="flex items-center gap-1.5 min-w-0">
          <span className="w-2.5 h-2.5 rounded-[3px] bg-btn-red shrink-0" />
          <span className="font-bold text-[15px] truncate">{account.productName}</span>
          <span className="rounded-full bg-white/15 px-2 py-0.5 text-[10px] font-semibold">
            {account.status}
          </span>
        </div>
        <SimulationBadge label="Simulasi" onDark />
      </div>

      <div className="mt-1 text-[12px] tracking-widest text-white/80">
        {account.accountNumberMasked}
      </div>

      <div className="mt-3.5 text-[12px] text-white/75">Saldo Tersedia</div>
      <div className="flex items-center gap-2 mt-0.5">
        <div className="text-[24px] font-bold tracking-tight leading-tight">
          {hideBalance ? 'Rp ••••••••' : formatRupiah(account.balance)}
        </div>
        <button
          type="button"
          onClick={(e) => {
            e.stopPropagation();
            onToggleHide();
          }}
          aria-label={hideBalance ? 'Tampilkan saldo' : 'Sembunyikan saldo'}
          className="w-9 h-9 rounded-full flex items-center justify-center hover:bg-white/15 transition"
        >
          {hideBalance ? <Eye className="w-4.5 h-4.5" /> : <EyeOff className="w-4.5 h-4.5" />}
        </button>
      </div>

      <div className="mt-3 rounded-xl bg-white/12 px-3 py-2 flex items-center justify-between text-[12px] font-semibold hover:bg-white/20 transition">
        <span>Lihat semua rekening & detail</span>
        <ChevronRight className="w-4 h-4" />
      </div>
    </div>
  );
}

export function QuickActionsRow({ onAction }) {
  const items = [
    { id: 'TRANSFER', label: 'Transfer', Icon: Send, fg: '#00529B', bg: '#EEF5FC' },
    { id: 'QRIS', label: 'QRIS', Icon: QrCode, fg: '#E53935', bg: '#FDECEC' },
    { id: 'BAYAR', label: 'Bayar', Icon: Receipt, fg: '#2877BD', bg: '#EEF5FC' },
    { id: 'TOP_UP', label: 'Top Up', Icon: Wallet, fg: '#218B6D', bg: '#E6F4EF' },
  ];
  return (
    <div className="grid grid-cols-4 gap-2">
      {items.map(({ id, label, Icon, fg, bg }) => (
        <button
          key={id}
          type="button"
          onClick={() => onAction(id)}
          className="flex flex-col items-center gap-1.5 py-2 rounded-2xl hover:bg-white/70 transition"
        >
          <div
            className="w-[52px] h-[52px] rounded-2xl flex items-center justify-center border"
            style={{ backgroundColor: bg, borderColor: `${fg}22` }}
          >
            <Icon className="w-6 h-6" style={{ color: fg }} />
          </div>
          <span className="text-[12px] font-semibold text-bale-text">{label}</span>
        </button>
      ))}
    </div>
  );
}

export function SectionHeader({ title, actionLabel, onAction }) {
  return (
    <div className="flex items-center justify-between gap-2">
      <h2 className="text-[15px] font-bold text-bale-text">{title}</h2>
      {actionLabel && onAction && (
        <button
          type="button"
          onClick={onAction}
          className="text-[12px] font-semibold text-btn-blue hover:underline py-1 px-1"
        >
          {actionLabel}
        </button>
      )}
    </div>
  );
}

export function SubScreenTopBar({ title, subtitle, onBack, trailing }) {
  return (
    <div className="sticky top-0 z-20 flex items-center gap-2 px-2 py-2.5 bg-white border-b border-bale-divider shadow-sm">
      <button
        type="button"
        onClick={onBack}
        aria-label="Kembali"
        className="w-10 h-10 rounded-full flex items-center justify-center text-bale-text hover:bg-btn-light transition shrink-0"
      >
        <ArrowLeft className="w-5 h-5" />
      </button>
      <div className="min-w-0 flex-1">
        <div className="text-[15px] font-bold text-bale-text truncate leading-tight">{title}</div>
        {subtitle && <div className="text-[11px] text-bale-muted truncate">{subtitle}</div>}
      </div>
      {trailing ? trailing : <SimulationBadge label="Simulasi" className="mr-2" />}
    </div>
  );
}

export function DetailRow({ label, value }) {
  return (
    <div className="flex items-start justify-between gap-3 text-[12.5px]">
      <span className="text-bale-muted shrink-0">{label}</span>
      <span className="font-semibold text-bale-text text-right">{value}</span>
    </div>
  );
}

export function Spinner() {
  return (
    <span className="inline-block w-4 h-4 rounded-full border-2 border-white/40 border-t-white animate-spin" />
  );
}
