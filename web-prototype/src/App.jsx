import React, { useCallback, useEffect, useState } from 'react';
import {
  TIER_META,
  createInitialPersonas,
  formatRupiah,
} from './data/mockData.js';
import { BaleHeader, BaleSegmentedTabs } from './components/Shared.jsx';
import BerandaScreen from './screens/BerandaScreen.jsx';
import RumahScreen from './screens/RumahScreen.jsx';
import GoalsScreen from './screens/GoalsScreen.jsx';
import OnboardingScreen from './screens/OnboardingScreen.jsx';
import {
  AccountDetailsScreen,
  AddRecurringBillScreen,
  AllFeaturesScreen,
  BillPaymentFlowScreen,
  NotificationsScreen,
  QuickActionFlowScreen,
  ReceiptsHistoryScreen,
} from './screens/PaymentAndActionScreens.jsx';
import {
  CreateGoalFlowScreen,
  GoalDetailScreen,
  InsightDetailScreen,
  InstallmentDetailScreen,
  KprSimulatorScreen,
  ProductDetailScreen,
  PropertyDetailScreen,
} from './screens/GoalAndKprScreens.jsx';
import {
  CustomizeDashboardScreen,
  MembershipScreen,
  PersonaSwitcherSheet,
} from './screens/MembershipAndCustomizeScreens.jsx';

function tierForPoints(points, current) {
  const order = { BRONZE: 0, SILVER: 1, GOLD: 2 };
  const calc = points >= 4000 ? 'GOLD' : points >= 1500 ? 'SILVER' : 'BRONZE';
  return order[calc] > order[current] ? calc : current;
}

function recommendedForAnswers(answers) {
  if (
    /cicilan KPR/i.test(answers.housingSituation) ||
    /KPR/i.test(answers.btnRelationship) ||
    answers.priorities.some((p) => /keluarga|cicilan/i.test(p))
  ) {
    return ['KPR_SAYA', 'PENGELUARAN_RUMAH_TANGGA', 'TARGET_KEUANGAN_KELUARGA'];
  }
  if (
    answers.priorities.some((p) => /investasi/i.test(p)) &&
    !/rumah pertama/i.test(answers.housingSituation)
  ) {
    return ['RINGKASAN_KEUANGAN', 'TABUNGAN_DAN_INVESTASI', 'BENEFIT_KHUSUS'];
  }
  return ['TARGET_DANA_RUMAH', 'SIMULASI_KPR', 'RENCANA_MENABUNG_OTOMATIS'];
}

export default function App() {
  const [activeTab, setActiveTab] = useState('BERANDA');
  const [activePersonaId, setActivePersonaId] = useState('LINDA');
  const [personas, setPersonas] = useState(() => createInitialPersonas());
  const [overlayStack, setOverlayStack] = useState([]);
  const [hideBalance, setHideBalance] = useState(false);
  const [showPersonaSheet, setShowPersonaSheet] = useState(false);
  const [onboardingStep, setOnboardingStep] = useState(0);
  const [onboardingAnswers, setOnboardingAnswers] = useState({
    housingSituation: 'Sedang menabung untuk rumah pertama',
    priorities: ['Membeli rumah pertama'],
    activities: ['Menabung secara rutin'],
    btnRelationship: 'Rekening tabungan BTN',
    selectedModules: ['TARGET_DANA_RUMAH', 'SIMULASI_KPR', 'RENCANA_MENABUNG_OTOMATIS'],
  });
  const [toast, setToast] = useState(null);

  const showToast = useCallback((msg) => setToast(msg), []);
  useEffect(() => {
    if (!toast) return;
    const t = setTimeout(() => setToast(null), 2800);
    return () => clearTimeout(t);
  }, [toast]);

  const persona = personas[activePersonaId];
  const overlay = overlayStack[overlayStack.length - 1] || null;

  const openOverlay = (screen) => setOverlayStack((prev) => [...prev, screen]);
  const popOverlay = () => setOverlayStack((prev) => prev.slice(0, -1));

  const updateCurrentPersona = (updater) => {
    setPersonas((prev) => ({
      ...prev,
      [activePersonaId]: updater(prev[activePersonaId]),
    }));
  };

  const handleSwitchPersona = (id) => {
    setActivePersonaId(id);
    setShowPersonaSheet(false);
    setOverlayStack([]);
    setActiveTab('BERANDA');
    showToast(`Beralih ke tampilan demo ${personas[id].userName}`);
  };

  const handleOnboardingComplete = () => {
    const a = onboardingAnswers;
    const mapped =
      /cicilan KPR/i.test(a.housingSituation) ||
      /KPR BTN|Keduanya/i.test(a.btnRelationship) ||
      a.priorities.some((p) => /keluarga|cicilan/i.test(p))
        ? 'ANTON_ANNA'
        : a.priorities.some((p) => /investasi/i.test(p)) && !/rumah pertama/i.test(a.housingSituation)
        ? 'SALMA'
        : /Belum memiliki/i.test(a.btnRelationship) || /Belum memiliki rencana/i.test(a.housingSituation)
        ? 'SALMA'
        : 'LINDA';

    setPersonas((prev) => {
      const target = prev[mapped];
      const chosen = a.selectedModules.length ? a.selectedModules.slice(0, 3) : target.recommendedModules;
      return { ...prev, [mapped]: { ...target, enabledModules: chosen } };
    });
    setActivePersonaId(mapped);
    setActiveTab('BERANDA');
    setOverlayStack([]);
    setOnboardingStep(0);
    showToast(`Berandamu disiapkan berdasarkan profil ${personas[mapped].userName}`);
  };

  const handlePayBill = (billId, customerNumber, amount) => {
    const bill = persona.bills.find((b) => b.id === billId);
    const primary = persona.accounts.find((a) => a.isPrimary) || persona.accounts[0];
    const receipt = {
      id: `rcp_${Date.now()}`,
      title: `Pembayaran ${bill.name}`,
      category: 'Kebutuhan Rumah',
      amount,
      dateTime: '19 Des 2026 • Simulasi',
      destination: `${customerNumber} (${bill.provider})`,
      referenceNumber: `BAL-${String(Date.now()).slice(-8)}`,
      status: 'Berhasil (Simulasi)',
    };
    updateCurrentPersona((p) => {
      const newPoints = p.balePoints + 50;
      return {
        ...p,
        bills: p.bills.map((b) =>
          b.id === billId
            ? { ...b, customerNumber, amount, status: 'LUNAS', lastPaidDate: '19 Des 2026' }
            : b
        ),
        accounts: p.accounts.map((a) =>
          a.id === primary.id ? { ...a, balance: Math.max(0, a.balance - amount) } : a
        ),
        balePoints: newPoints,
        membershipTier: tierForPoints(newPoints, p.membershipTier),
        monthlyExpense: p.monthlyExpense + amount,
        receipts: [receipt, ...p.receipts],
        notifications: [
          {
            id: `ntf_${Date.now()}`,
            title: 'Pembayaran Berhasil (Simulasi)',
            message: `${bill.name} sebesar ${formatRupiah(amount)} tercatat lunas. +50 balé Poin!`,
            time: 'Baru saja',
            isRead: false,
            tag: 'Tagihan',
          },
          ...p.notifications,
        ],
      };
    });
    return receipt;
  };

  const handleQuickActionExecute = (type, destination, amount, note) => {
    const receipt = {
      id: `qa_${Date.now()}`,
      title: `${type} — ${note || destination}`,
      category: type,
      amount,
      dateTime: '19 Des 2026 • Simulasi',
      destination: destination || type,
      referenceNumber: `BAL-${String(Date.now()).slice(-8)}`,
      status: 'Berhasil (Simulasi)',
    };
    updateCurrentPersona((p) => {
      const primary = p.accounts.find((a) => a.isPrimary) || p.accounts[0];
      const newPoints = p.balePoints + 30;
      return {
        ...p,
        accounts: p.accounts.map((a) =>
          a.id === primary.id ? { ...a, balance: Math.max(0, a.balance - amount) } : a
        ),
        balePoints: newPoints,
        membershipTier: tierForPoints(newPoints, p.membershipTier),
        receipts: [receipt, ...p.receipts],
      };
    });
    return receipt;
  };

  const handleCreateGoal = (g) => {
    const newGoal = {
      id: `goal_${Date.now()}`,
      ...g,
      status: g.currentAmount >= g.targetAmount ? 'SELESAI' : 'AKTIF',
      contributions:
        g.currentAmount > 0
          ? [{ id: `init_${Date.now()}`, date: '19 Des 2026', amount: g.currentAmount, note: 'Saldo awal tercatat (simulasi)' }]
          : [],
    };
    updateCurrentPersona((p) => {
      const newPoints = p.balePoints + 100;
      return {
        ...p,
        goals: [newGoal, ...p.goals],
        balePoints: newPoints,
        membershipTier: tierForPoints(newPoints, p.membershipTier),
      };
    });
    popOverlay();
    showToast(`Target "${newGoal.title}" berhasil dibuat (+100 balé Poin simulasi)`);
  };

  const handleAddContribution = (goalId, amount, note) => {
    updateCurrentPersona((p) => {
      const primary = p.accounts.find((a) => a.isPrimary) || p.accounts[0];
      const goal = p.goals.find((g) => g.id === goalId);
      const newPoints = p.balePoints + 60;
      return {
        ...p,
        goals: p.goals.map((g) => {
          if (g.id !== goalId) return g;
          const nextAmt = g.currentAmount + amount;
          return {
            ...g,
            currentAmount: nextAmt,
            status: nextAmt >= g.targetAmount ? 'SELESAI' : g.status,
            contributions: [
              { id: `cnt_${Date.now()}`, date: '19 Des 2026', amount, note: note || 'Setoran tambahan (simulasi)' },
              ...g.contributions,
            ],
          };
        }),
        accounts: p.accounts.map((a) =>
          a.id === primary.id ? { ...a, balance: Math.max(0, a.balance - amount) } : a
        ),
        balePoints: newPoints,
        membershipTier: tierForPoints(newPoints, p.membershipTier),
        receipts: [
          {
            id: `rcp_${Date.now()}`,
            title: `Setoran ${goal?.title || 'Target'}`,
            category: 'Tabungan Tujuan',
            amount,
            dateTime: '19 Des 2026 • Simulasi',
            destination: goal?.title || 'Target',
            referenceNumber: `BAL-${String(Date.now()).slice(-8)}`,
            status: 'Berhasil (Simulasi)',
          },
          ...p.receipts,
        ],
      };
    });
    showToast('Setoran simulasi berhasil ditambahkan (+60 balé Poin)');
  };

  const handleRedeem = (reward) => {
    const tierOrder = TIER_META[persona.membershipTier].order;
    const minOrder = TIER_META[reward.minTier].order;
    if (tierOrder < minOrder) return showToast(`Reward ini khusus level ${reward.minTier} ke atas`);
    if (persona.balePoints < reward.pointsCost) return showToast('balé Poin belum mencukupi (simulasi)');
    const code = `BALE-${reward.category.slice(0, 3).toUpperCase()}-${Math.floor(1000 + Math.random() * 9000)}`;
    updateCurrentPersona((p) => ({
      ...p,
      balePoints: p.balePoints - reward.pointsCost,
      redemptions: [
        { id: `rdm_${Date.now()}`, rewardTitle: reward.title, pointsUsed: reward.pointsCost, date: '19 Des 2026', voucherCode: code },
        ...p.redemptions,
      ],
    }));
    showToast(`Voucher ${code} berhasil ditukar (simulasi)`);
  };

  return (
    <div className="min-h-screen w-full flex flex-col items-center justify-center bg-gradient-to-br from-[#E4ECF6] via-[#EDF2F8] to-[#DCE7F4] sm:py-6">
      {/* Desktop Presentation Label */}
      <div className="hidden sm:flex items-center gap-3 mb-3 text-[12px] text-btn-navy/80 font-medium">
        <span className="font-bold text-btn-navy">balé by BTN</span>
        <span>•</span>
        <span>Prototipe Web Responsif (Zero API Key • Data Simulasi)</span>
        <span>•</span>
        <button
          type="button"
          onClick={() => setShowPersonaSheet(true)}
          className="text-btn-blue font-bold hover:underline"
        >
          Ganti Persona ({persona.userName})
        </button>
      </div>

      {/* Crisp Mobile Frame (full-bleed on phones, 390×844 bezel on desktop) */}
      <div className="relative w-full h-[100dvh] sm:w-[396px] sm:h-[844px] sm:rounded-[40px] bg-bale-bg sm:shadow-[0_28px_70px_-15px_rgba(11,47,89,0.32)] sm:border-[8px] sm:border-[#0E1E36] overflow-hidden flex flex-col">
        {/* Simulated status bar on desktop frame only */}
        <div className="hidden sm:flex items-center justify-between px-6 pt-2 pb-1 bg-bale-bg text-[11px] font-semibold text-bale-text shrink-0 select-none">
          <span>09:41</span>
          <div className="w-20 h-4 rounded-full bg-[#0E1E36]" />
          <span>5G • 100%</span>
        </div>

        {/* App Content */}
        <div className="flex-1 min-h-0 flex flex-col overflow-hidden">
          {overlay ? (
            <>
              {overlay.type === 'ONBOARDING' && (
                <OnboardingScreen
                  step={onboardingStep}
                  answers={onboardingAnswers}
                  onStepChange={setOnboardingStep}
                  onAnswersChange={(fn) =>
                    setOnboardingAnswers((prev) => {
                      const updated = fn(prev);
                      return onboardingStep < 5
                        ? { ...updated, selectedModules: recommendedForAnswers(updated) }
                        : updated;
                    })
                  }
                  onComplete={handleOnboardingComplete}
                  onExit={popOverlay}
                />
              )}
              {overlay.type === 'CUSTOMIZE' && (
                <CustomizeDashboardScreen
                  persona={persona}
                  onSave={(mods) => {
                    updateCurrentPersona((p) => ({ ...p, enabledModules: mods }));
                    popOverlay();
                    showToast('Susunan modul Beranda berhasil disimpan');
                  }}
                  onRestoreRecommended={() => {
                    updateCurrentPersona((p) => ({ ...p, enabledModules: p.recommendedModules }));
                    showToast('Modul dikembalikan ke rekomendasi awal');
                  }}
                  onBack={popOverlay}
                />
              )}
              {overlay.type === 'ACCOUNTS' && <AccountDetailsScreen persona={persona} onBack={popOverlay} />}
              {overlay.type === 'QUICK_ACTION' && (
                <QuickActionFlowScreen
                  persona={persona}
                  type={overlay.actionType}
                  onExecute={handleQuickActionExecute}
                  onOpenBill={(billId) => openOverlay({ type: 'BILL_PAYMENT', billId })}
                  onBack={popOverlay}
                />
              )}
              {overlay.type === 'BILL_PAYMENT' && (
                <BillPaymentFlowScreen
                  persona={persona}
                  billId={overlay.billId}
                  onPayBill={handlePayBill}
                  onToggleReminder={(billId) => {
                    updateCurrentPersona((p) => ({
                      ...p,
                      bills: p.bills.map((b) => (b.id === billId ? { ...b, reminderEnabled: !b.reminderEnabled } : b)),
                    }));
                    showToast('Pengingat tagihan diperbarui');
                  }}
                  onDownloadReceipt={(ref) => showToast(`Bukti simulasi "${ref}" siap disimpan (demo)`)}
                  onBack={popOverlay}
                />
              )}
              {overlay.type === 'ADD_BILL' && (
                <AddRecurringBillScreen
                  onSave={(bill) => {
                    updateCurrentPersona((p) => ({
                      ...p,
                      bills: [{ id: `bill_${Date.now()}`, ...bill, status: 'BELUM_DIBAYAR', reminderEnabled: true }, ...p.bills],
                    }));
                    popOverlay();
                    showToast(`Tagihan rutin "${bill.name}" ditambahkan`);
                  }}
                  onBack={popOverlay}
                />
              )}
              {overlay.type === 'ALL_FEATURES' && (
                <AllFeaturesScreen
                  onQuickAction={(actionType) => openOverlay({ type: 'QUICK_ACTION', actionType })}
                  onOpenAccountDetails={() => openOverlay({ type: 'ACCOUNTS' })}
                  onOpenProduct={(productId) => openOverlay({ type: 'PRODUCT_DETAIL', productId })}
                  onOpenSimulator={() => openOverlay({ type: 'KPR_SIMULATOR' })}
                  onOpenMembership={() => openOverlay({ type: 'MEMBERSHIP' })}
                  onNavigateTab={setActiveTab}
                  onToast={showToast}
                  onBack={popOverlay}
                />
              )}
              {overlay.type === 'CREATE_GOAL' && (
                <CreateGoalFlowScreen onCreate={handleCreateGoal} onBack={popOverlay} />
              )}
              {overlay.type === 'GOAL_DETAIL' && (
                <GoalDetailScreen
                  persona={persona}
                  goalId={overlay.goalId}
                  onAddContribution={handleAddContribution}
                  onUpdateStatus={(goalId, status) => {
                    updateCurrentPersona((p) => ({
                      ...p,
                      goals: p.goals.map((g) => (g.id === goalId ? { ...g, status } : g)),
                    }));
                    showToast(`Status target diubah menjadi ${status === 'DIJEDA' ? 'Dijeda' : 'Aktif'}`);
                  }}
                  onUpdateTarget={(goalId, newTitle, newTarget, autoDebit) => {
                    updateCurrentPersona((p) => ({
                      ...p,
                      goals: p.goals.map((g) =>
                        g.id === goalId
                          ? { ...g, title: newTitle.trim() || g.title, targetAmount: Math.max(100_000, newTarget), autoDebitEnabled: autoDebit }
                          : g
                      ),
                    }));
                    showToast('Perubahan target berhasil disimpan');
                  }}
                  onOpenProduct={(productId) => openOverlay({ type: 'PRODUCT_DETAIL', productId })}
                  onBack={popOverlay}
                />
              )}
              {overlay.type === 'KPR_SIMULATOR' && (
                <KprSimulatorScreen onCreateDpGoal={() => openOverlay({ type: 'CREATE_GOAL' })} onBack={popOverlay} />
              )}
              {overlay.type === 'INSTALLMENT_DETAIL' && (
                <InstallmentDetailScreen
                  persona={persona}
                  installmentId={overlay.installmentId}
                  onDownloadReceipt={(ref) => showToast(`Bukti simulasi "${ref}" siap disimpan (demo)`)}
                  onBack={popOverlay}
                />
              )}
              {overlay.type === 'PROPERTY_DETAIL' && (
                <PropertyDetailScreen
                  propertyId={overlay.propertyId}
                  onOpenSimulator={() => openOverlay({ type: 'KPR_SIMULATOR' })}
                  onCreateDpGoal={() => openOverlay({ type: 'CREATE_GOAL' })}
                  onBack={popOverlay}
                />
              )}
              {overlay.type === 'PRODUCT_DETAIL' && (
                <ProductDetailScreen
                  productId={overlay.productId}
                  onCreateGoal={() => openOverlay({ type: 'CREATE_GOAL' })}
                  onBack={popOverlay}
                />
              )}
              {overlay.type === 'MEMBERSHIP' && (
                <MembershipScreen
                  persona={persona}
                  onRedeem={handleRedeem}
                  onDemoTierSelect={(t) => {
                    const pts = t === 'GOLD' ? 4850 : t === 'SILVER' ? 2480 : 920;
                    updateCurrentPersona((p) => ({ ...p, membershipTier: t, balePoints: pts }));
                    showToast(`Mode demo: Level membership diubah ke ${TIER_META[t].title}`);
                  }}
                  onBack={popOverlay}
                />
              )}
              {overlay.type === 'NOTIFICATIONS' && (
                <NotificationsScreen
                  persona={persona}
                  onMarkAllRead={() =>
                    updateCurrentPersona((p) => ({ ...p, notifications: p.notifications.map((n) => ({ ...n, isRead: true })) }))
                  }
                  onBack={popOverlay}
                />
              )}
              {overlay.type === 'RECEIPTS' && (
                <ReceiptsHistoryScreen
                  persona={persona}
                  onDownload={(ref) => showToast(`Bukti simulasi "${ref}" siap disimpan (demo)`)}
                  onBack={popOverlay}
                />
              )}
              {overlay.type === 'INSIGHT_DETAIL' && (
                <InsightDetailScreen persona={persona} onBack={popOverlay} />
              )}
            </>
          ) : (
            <>
              <div className="shrink-0">
                <BaleHeader
                  persona={persona}
                  onPointsClick={() => openOverlay({ type: 'MEMBERSHIP' })}
                  onPersonaSwitchClick={() => setShowPersonaSheet(true)}
                  onNotificationsClick={() => openOverlay({ type: 'NOTIFICATIONS' })}
                  onReceiptsClick={() => openOverlay({ type: 'RECEIPTS' })}
                />
                <BaleSegmentedTabs activeTab={activeTab} onSelect={setActiveTab} />
              </div>

              <main className="flex-1 overflow-y-auto phone-scroll">
                {activeTab === 'RUMAH' && (
                  <RumahScreen
                    persona={persona}
                    onOpenInstallment={(installmentId) => openOverlay({ type: 'INSTALLMENT_DETAIL', installmentId })}
                    onOpenSimulator={() => openOverlay({ type: 'KPR_SIMULATOR' })}
                    onOpenProperty={(propertyId) => openOverlay({ type: 'PROPERTY_DETAIL', propertyId })}
                    onOpenGoal={(goalId) => openOverlay({ type: 'GOAL_DETAIL', goalId })}
                    onCreateGoal={() => openOverlay({ type: 'CREATE_GOAL' })}
                    onSimulateDownload={(doc) => showToast(`Bukti simulasi "${doc}" siap disimpan (demo)`)}
                    onContactSupport={() => showToast('Layanan Bantuan KPR BTN (simulasi): Call Center 150286.')}
                  />
                )}
                {activeTab === 'BERANDA' && (
                  <BerandaScreen
                    persona={persona}
                    hideBalance={hideBalance}
                    onToggleBalance={() => setHideBalance((v) => !v)}
                    onAccountClick={() => openOverlay({ type: 'ACCOUNTS' })}
                    onQuickAction={(actionType) => openOverlay({ type: 'QUICK_ACTION', actionType })}
                    onBillClick={(billId) => openOverlay({ type: 'BILL_PAYMENT', billId })}
                    onAddBillClick={() => openOverlay({ type: 'ADD_BILL' })}
                    onReceiptsClick={() => openOverlay({ type: 'RECEIPTS' })}
                    onAllFeaturesClick={() => openOverlay({ type: 'ALL_FEATURES' })}
                    onCustomizeClick={() => openOverlay({ type: 'CUSTOMIZE' })}
                    onNavigateTab={setActiveTab}
                    onOpenGoal={(goalId) => openOverlay({ type: 'GOAL_DETAIL', goalId })}
                    onOpenSimulator={() => openOverlay({ type: 'KPR_SIMULATOR' })}
                    onOpenProduct={(productId) => openOverlay({ type: 'PRODUCT_DETAIL', productId })}
                    onOpenMembership={() => openOverlay({ type: 'MEMBERSHIP' })}
                    onOpenInsight={() => openOverlay({ type: 'INSIGHT_DETAIL' })}
                  />
                )}
                {activeTab === 'GOALS' && (
                  <GoalsScreen
                    persona={persona}
                    onCreateGoal={() => openOverlay({ type: 'CREATE_GOAL' })}
                    onOpenGoal={(goalId) => openOverlay({ type: 'GOAL_DETAIL', goalId })}
                    onOpenProduct={(productId) => openOverlay({ type: 'PRODUCT_DETAIL', productId })}
                    onOpenInsightDetail={() => openOverlay({ type: 'INSIGHT_DETAIL' })}
                  />
                )}
              </main>
            </>
          )}
        </div>

        {/* Toast feedback inside phone frame */}
        {toast && (
          <div className="pointer-events-none absolute bottom-5 left-4 right-4 z-40 flex justify-center">
            <div className="rounded-xl bg-[#172B4D] text-white text-[12px] font-medium px-3.5 py-2.5 shadow-lg text-center">
              {toast}
            </div>
          </div>
        )}

        {/* Home indicator on desktop frame */}
        <div className="hidden sm:flex justify-center py-2 bg-bale-bg shrink-0">
          <div className="w-28 h-1 rounded-full bg-btn-navy/25" />
        </div>
      </div>

      {showPersonaSheet && (
        <PersonaSwitcherSheet
          activePersonaId={activePersonaId}
          personas={personas}
          onSelectPersona={handleSwitchPersona}
          onStartOnboarding={() => {
            setShowPersonaSheet(false);
            setOnboardingStep(0);
            setOverlayStack([{ type: 'ONBOARDING' }]);
          }}
          onDismiss={() => setShowPersonaSheet(false)}
        />
      )}
    </div>
  );
}
