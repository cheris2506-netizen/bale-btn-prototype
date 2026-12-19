import React, { useState } from 'react';
import {
  CheckCircle2,
  Download,
  MapPin,
  PauseCircle,
  PlayCircle,
  Plus,
} from 'lucide-react';
import {
  BTN_PRODUCTS,
  GOAL_CATEGORIES,
  PROPERTY_LISTINGS,
  formatCompactRupiah,
  formatRupiah,
  getGoalMetrics,
} from '../data/mockData.js';
import { DetailRow, InfoPill, ProgressBar, SimulationBadge, Spinner, SubScreenTopBar } from '../components/Shared.jsx';

export function CreateGoalFlowScreen({ onCreate, onBack }) {
  const [step, setStep] = useState(0);
  const [category, setCategory] = useState('DP_RUMAH');
  const [title, setTitle] = useState('DP Rumah Impian');
  const [targetText, setTargetText] = useState('100000000');
  const [currentText, setCurrentText] = useState('15000000');
  const [monthsText, setMonthsText] = useState('24');
  const [targetDate, setTargetDate] = useState('Desember 2028');
  const [selectedProductId, setSelectedProductId] = useState('simuda_rumahku');
  const [autoDebit, setAutoDebit] = useState(true);
  const [isSaving, setIsSaving] = useState(false);

  const targetAmount = Math.max(100_000, parseInt(targetText || '100000000', 10) || 100_000_000);
  const currentAmount = Math.min(targetAmount, Math.max(0, parseInt(currentText || '0', 10) || 0));
  const remainingMonths = Math.min(240, Math.max(1, parseInt(monthsText || '24', 10) || 24));
  const remainingAmount = Math.max(0, targetAmount - currentAmount);
  const monthlyNeeded = Math.floor(remainingAmount / remainingMonths);
  const selectedProduct = BTN_PRODUCTS.find((p) => p.id === selectedProductId) || BTN_PRODUCTS[0];

  const handleNext = () => {
    if (step < 4) setStep(step + 1);
    else if (!isSaving) {
      setIsSaving(true);
      setTimeout(() => {
        setIsSaving(false);
        onCreate({
          title,
          category,
          targetAmount,
          currentAmount,
          targetDate,
          remainingMonths,
          linkedProductId: selectedProduct.id,
          linkedProductName: selectedProduct.name,
          autoDebitEnabled: autoDebit && selectedProduct.supportsAutoDebit,
        });
      }, 1200);
    }
  };

  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar
        title="Buat Target Baru"
        subtitle={`Langkah ${step + 1} dari 5`}
        onBack={() => (step > 0 ? setStep(step - 1) : onBack())}
      />
      <ProgressBar progress={(step + 1) / 5} height={4} />

      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-3 animate-fade-in">
        {step === 0 && (
          <>
            <h2 className="text-[19px] font-bold text-btn-navy">Pilih Jenis Tujuan Finansial</h2>
            {GOAL_CATEGORIES.map((cat) => {
              const active = cat.id === category;
              return (
                <button
                  key={cat.id}
                  type="button"
                  onClick={() => {
                    setCategory(cat.id);
                    setTitle(cat.label);
                    setSelectedProductId(cat.defaultProduct);
                  }}
                  className={`w-full rounded-[14px] px-4 py-3.5 border flex items-center justify-between text-left transition ${
                    active ? 'bg-btn-light border-btn-blue' : 'bg-white border-bale-border'
                  }`}
                >
                  <span className={`text-[14px] font-semibold ${active ? 'text-btn-navy' : 'text-bale-text'}`}>
                    {cat.label}
                  </span>
                  {active && <CheckCircle2 className="w-5 h-5 text-btn-blue" />}
                </button>
              );
            })}
          </>
        )}

        {step === 1 && (
          <div className="space-y-3">
            <h2 className="text-[19px] font-bold text-btn-navy">Atur Target & Jangka Waktu</h2>
            <InputBox label="Nama Target" value={title} onChange={setTitle} />
            <InputBox label="Nominal Target (Rp)" value={targetText} onChange={(v) => setTargetText(v.replace(/\D/g, ''))} numeric />
            <InputBox label="Saldo Tersedia Saat Ini (Rp)" value={currentText} onChange={(v) => setCurrentText(v.replace(/\D/g, ''))} numeric />
            <InputBox label="Durasi Nabung (bulan)" value={monthsText} onChange={(v) => setMonthsText(v.replace(/\D/g, ''))} numeric />
            <InputBox label="Perkiraan Tanggal Tercapai" value={targetDate} onChange={setTargetDate} />
          </div>
        )}

        {step === 2 && (
          <div className="space-y-3">
            <h2 className="text-[19px] font-bold text-btn-navy">Kalkulasi Rencana Tabungan</h2>
            <div className="rounded-[18px] bg-white border border-bale-border p-4 space-y-2.5">
              <DetailRow label="Target Dana" value={formatRupiah(targetAmount)} />
              <DetailRow label="Sudah Terkumpul" value={formatRupiah(currentAmount)} />
              <DetailRow label="Sisa Kekurangan" value={formatRupiah(remainingAmount)} />
              <DetailRow label="Jangka Waktu" value={`${remainingMonths} bulan`} />
              <hr className="border-bale-divider" />
              <div className="text-[12px] text-bale-muted">Estimasi Setoran Bulanan</div>
              <div className="text-[26px] font-bold text-btn-blue">{formatRupiah(monthlyNeeded)}</div>
            </div>
            <div className="rounded-xl bg-btn-light p-3 text-[12px] text-btn-navy">
              Penting: Perhitungan ini tidak memperhitungkan bunga, imbal hasil investasi, pajak, maupun biaya administrasi.
            </div>
          </div>
        )}

        {step === 3 && (
          <div className="space-y-2.5">
            <h2 className="text-[19px] font-bold text-btn-navy">Pilih Produk BTN Pendukung</h2>
            <p className="text-[12px] text-bale-muted">
              Perhatikan perbedaan likuiditas, syarat kelayakan, dan ketergantungan rekening sumber dana.
            </p>
            {BTN_PRODUCTS.map((p) => {
              const active = p.id === selectedProductId;
              return (
                <button
                  key={p.id}
                  type="button"
                  onClick={() => {
                    setSelectedProductId(p.id);
                    if (!p.supportsAutoDebit) setAutoDebit(false);
                  }}
                  className={`w-full rounded-[14px] p-3.5 border text-left space-y-1 transition ${
                    active ? 'bg-btn-light border-btn-blue' : 'bg-white border-bale-border'
                  }`}
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-[13.5px] font-bold text-btn-navy">{p.name}</span>
                    <InfoPill text={p.badge} color="#00529B" bg="#FFFFFF" className="!text-[10px]" />
                  </div>
                  <p className="text-[11.5px] text-bale-muted">{p.liquidity}</p>
                  <p className={`text-[11px] font-semibold ${p.supportsAutoDebit ? 'text-bale-success' : 'text-bale-warning'}`}>
                    {p.supportsAutoDebit ? 'Mendukung setoran terjadwal' : 'Tidak mendukung pendebetan otomatis rutin'}
                  </p>
                </button>
              );
            })}
            {selectedProduct.supportsAutoDebit && (
              <div className="pt-2 flex items-center justify-between gap-3">
                <div>
                  <div className="text-[13px] font-semibold text-bale-text">Aktifkan Rencana Setoran Otomatis</div>
                  <div className="text-[11px] text-bale-muted">Hanya aktif atas persetujuan nasabah (simulasi)</div>
                </div>
                <button
                  type="button"
                  onClick={() => setAutoDebit(!autoDebit)}
                  className={`w-12 h-7 rounded-full p-1 transition ${autoDebit ? 'bg-btn-blue' : 'bg-bale-border'}`}
                >
                  <div className={`w-5 h-5 rounded-full bg-white shadow transition-transform ${autoDebit ? 'translate-x-5' : ''}`} />
                </button>
              </div>
            )}
          </div>
        )}

        {step === 4 && (
          <div className="space-y-3">
            <h2 className="text-[19px] font-bold text-btn-navy">Tinjau & Simpan Target</h2>
            <div className="rounded-[18px] bg-white border border-bale-border p-4 space-y-2.5">
              <DetailRow label="Nama Target" value={title} />
              <DetailRow label="Kategori" value={GOAL_CATEGORIES.find((c) => c.id === category)?.label || category} />
              <DetailRow label="Target Dana" value={formatRupiah(targetAmount)} />
              <DetailRow label="Tanggal Target" value={targetDate} />
              <DetailRow label="Estimasi / Bulan" value={formatRupiah(monthlyNeeded)} />
              <DetailRow label="Produk Terkait" value={selectedProduct.name} />
              <DetailRow label="Setoran Otomatis" value={autoDebit && selectedProduct.supportsAutoDebit ? 'Aktif (Simulasi)' : 'Manual'} />
            </div>
            <div className="rounded-xl bg-bale-warningSoft p-3 text-[12px] text-btn-navy">
              Target finansial merupakan lapisan perencanaan & pemantauan di balé. Pembuatan target tidak otomatis membuka rekening bank baru atau menjamin tercapainya saldo target.
            </div>
          </div>
        )}
      </div>

      <div className="bg-white border-t border-bale-divider px-4 py-3 shrink-0">
        <button
          type="button"
          disabled={isSaving}
          onClick={handleNext}
          className="w-full h-[48px] rounded-[14px] bg-btn-blue hover:bg-btn-navy disabled:opacity-80 text-white text-[14px] font-bold flex items-center justify-center gap-2 transition"
        >
          {isSaving ? (
            <>
              <Spinner />
              Menyimpan Target...
            </>
          ) : step < 4 ? (
            'Lanjutkan'
          ) : (
            'Simpan Target (Simulasi)'
          )}
        </button>
      </div>
    </div>
  );
}

export function GoalDetailScreen({
  persona,
  goalId,
  onAddContribution,
  onUpdateStatus,
  onUpdateTarget,
  onOpenProduct,
  onBack,
}) {
  const goal = persona.goals.find((g) => g.id === goalId) || persona.goals[0];
  const [addAmountText, setAddAmountText] = useState('1000000');
  const [addNote, setAddNote] = useState('');
  const [showEdit, setShowEdit] = useState(false);
  const [editTitle, setEditTitle] = useState(goal?.title || '');
  const [editTarget, setEditTarget] = useState(String(goal?.targetAmount || 0));
  const [editAuto, setEditAuto] = useState(Boolean(goal?.autoDebitEnabled));

  if (!goal) return null;
  const { remainingAmount, progress, suggestedMonthly } = getGoalMetrics(goal);
  const addAmt = parseInt(addAmountText || '0', 10) || 0;

  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar title={goal.title} subtitle={GOAL_CATEGORIES.find((c) => c.id === goal.category)?.label} onBack={onBack} />
      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-3.5 animate-fade-in">
        <div className="rounded-[18px] bg-white border border-bale-border p-4 space-y-2.5">
          <div className="flex items-center justify-between">
            <InfoPill
              text={goal.status === 'DIJEDA' ? 'Dijeda' : goal.status === 'SELESAI' ? 'Tercapai' : 'Aktif'}
              color={goal.status === 'DIJEDA' ? '#E8A33E' : '#218B6D'}
              bg={goal.status === 'DIJEDA' ? '#FFF5E6' : '#E6F4EF'}
            />
            <span className="text-[13px] font-bold text-btn-blue">{Math.round(progress * 100)}% Tercapai</span>
          </div>
          <div className="text-[24px] font-bold text-btn-navy">{formatRupiah(goal.currentAmount)}</div>
          <div className="text-[12px] text-bale-muted">
            dari target {formatRupiah(goal.targetAmount)} • Sisa {formatRupiah(remainingAmount)}
          </div>
          <ProgressBar progress={progress} height={11} />
          <hr className="border-bale-divider" />
          <DetailRow label="Target Tanggal" value={goal.targetDate} />
          <DetailRow label="Estimasi Setoran / Bulan" value={formatRupiah(suggestedMonthly)} />
          <DetailRow label="Produk BTN Terkait" value={goal.linkedProductName} />
          <button
            type="button"
            onClick={() => onOpenProduct(goal.linkedProductId)}
            className="w-full h-[38px] rounded-xl border border-btn-blue/35 text-btn-blue text-[12px] font-bold hover:bg-btn-light transition"
          >
            Lihat Ketentuan {goal.linkedProductName}
          </button>
        </div>

        <div className="rounded-[18px] bg-white border border-bale-border p-4 space-y-2.5">
          <h3 className="text-[15px] font-bold text-btn-navy">Tambah Setoran (Simulasi)</h3>
          <InputBox label="Nominal Setoran (Rp)" value={addAmountText} onChange={(v) => setAddAmountText(v.replace(/\D/g, ''))} numeric />
          <InputBox label="Catatan (opsional)" value={addNote} onChange={setAddNote} />
          <button
            type="button"
            disabled={addAmt <= 0}
            onClick={() => {
              onAddContribution(goal.id, addAmt, addNote);
              setAddNote('');
            }}
            className="w-full h-[44px] rounded-xl bg-btn-blue hover:bg-btn-navy disabled:opacity-50 text-white text-[13px] font-bold flex items-center justify-center gap-1 transition"
          >
            <Plus className="w-4 h-4" />
            Catat Setoran (+60 Poin)
          </button>
        </div>

        <div className="grid grid-cols-2 gap-2.5">
          <button
            type="button"
            onClick={() => {
              setEditTitle(goal.title);
              setEditTarget(String(goal.targetAmount));
              setEditAuto(Boolean(goal.autoDebitEnabled));
              setShowEdit(true);
            }}
            className="h-[44px] rounded-xl border border-btn-blue/40 text-btn-blue text-[13px] font-bold hover:bg-btn-light transition"
          >
            Ubah Target
          </button>
          <button
            type="button"
            onClick={() => onUpdateStatus(goal.id, goal.status === 'DIJEDA' ? 'AKTIF' : 'DIJEDA')}
            className="h-[44px] rounded-xl border border-bale-border text-btn-navy text-[13px] font-semibold flex items-center justify-center gap-1 hover:bg-white transition"
          >
            {goal.status === 'DIJEDA' ? <PlayCircle className="w-4 h-4" /> : <PauseCircle className="w-4 h-4" />}
            {goal.status === 'DIJEDA' ? 'Lanjutkan' : 'Jeda'}
          </button>
        </div>

        <div className="rounded-[18px] bg-white border border-bale-border p-4 space-y-2">
          <h3 className="text-[13.5px] font-bold text-btn-navy">Riwayat Setoran</h3>
          {goal.contributions.length === 0 ? (
            <p className="text-[12px] text-bale-muted">Belum ada setoran tercatat.</p>
          ) : (
            <div className="divide-y divide-bale-divider">
              {goal.contributions.map((c) => (
                <div key={c.id} className="py-2 flex items-center justify-between gap-2">
                  <div>
                    <div className="text-[12.5px] font-semibold text-bale-text">{c.note}</div>
                    <div className="text-[11px] text-bale-muted">{c.date}</div>
                  </div>
                  <span className="text-[13px] font-bold text-bale-success">{formatRupiah(c.amount, true)}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {showEdit && (
        <div className="fixed inset-0 z-50 bg-black/40 flex items-center justify-center p-4">
          <div className="w-full max-w-[340px] rounded-2xl bg-white p-4 space-y-3 shadow-xl">
            <h3 className="text-[16px] font-bold text-btn-navy">Ubah Target Finansial</h3>
            <InputBox label="Nama Target" value={editTitle} onChange={setEditTitle} />
            <InputBox label="Nominal Target (Rp)" value={editTarget} onChange={(v) => setEditTarget(v.replace(/\D/g, ''))} numeric />
            <div className="flex items-center justify-between">
              <span className="text-[12.5px] text-bale-text">Setoran Otomatis (Simulasi)</span>
              <button
                type="button"
                onClick={() => setEditAuto(!editAuto)}
                className={`w-11 h-6 rounded-full p-0.5 transition ${editAuto ? 'bg-btn-blue' : 'bg-bale-border'}`}
              >
                <div className={`w-5 h-5 rounded-full bg-white shadow transition-transform ${editAuto ? 'translate-x-5' : ''}`} />
              </button>
            </div>
            <div className="flex justify-end gap-2 pt-1">
              <button type="button" onClick={() => setShowEdit(false)} className="px-3.5 py-2 text-[13px] text-bale-muted font-semibold">
                Batal
              </button>
              <button
                type="button"
                onClick={() => {
                  onUpdateTarget(goal.id, editTitle, parseInt(editTarget || '0', 10) || goal.targetAmount, editAuto);
                  setShowEdit(false);
                }}
                className="px-4 py-2 rounded-xl bg-btn-blue text-white text-[13px] font-bold"
              >
                Simpan
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export function KprSimulatorScreen({ onCreateDpGoal, onBack }) {
  const [priceJuta, setPriceJuta] = useState(780);
  const [dpPercent, setDpPercent] = useState(15);
  const [tenorYears, setTenorYears] = useState(15);
  const [ratePercent, setRatePercent] = useState(7.0);

  const propertyPrice = priceJuta * 1_000_000;
  const dpAmount = Math.round(propertyPrice * (dpPercent / 100));
  const loanPrincipal = Math.max(0, propertyPrice - dpAmount);
  const monthlyRate = ratePercent / 100 / 12;
  const totalMonths = Math.max(12, tenorYears * 12);
  const factor = Math.pow(1 + monthlyRate, totalMonths);
  const monthlyInstallment =
    monthlyRate > 0 ? Math.round((loanPrincipal * monthlyRate * factor) / (factor - 1)) : Math.round(loanPrincipal / totalMonths);
  const recommendedIncome = Math.round((monthlyInstallment * 100) / 35);

  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar title="Simulasi Kemampuan KPR" subtitle="Estimasi indikatif (bukan penawaran)" onBack={onBack} />
      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-3.5 animate-fade-in">
        <div className="rounded-[20px] bg-btn-blue text-white p-4 space-y-1.5 shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-[12px] text-white/80">Estimasi Cicilan / Bulan</span>
            <SimulationBadge label="Indikatif" onDark />
          </div>
          <div className="text-[26px] font-bold">{formatRupiah(monthlyInstallment)}</div>
          <div className="text-[12px] text-white/85">Plafon Pinjaman: {formatRupiah(loanPrincipal)}</div>
          <div className="pt-2 flex justify-between">
            <div>
              <div className="text-[10.5px] text-white/75">Estimasi DP ({dpPercent}%)</div>
              <div className="text-[13.5px] font-bold">{formatCompactRupiah(dpAmount)}</div>
            </div>
            <div className="text-right">
              <div className="text-[10.5px] text-white/75">Rekomendasi Penghasilan</div>
              <div className="text-[13.5px] font-bold">~{formatCompactRupiah(recommendedIncome)}/bln</div>
            </div>
          </div>
        </div>

        <div className="rounded-[18px] bg-white border border-bale-border p-4 space-y-3.5">
          <SliderField label="Harga Properti" valueText={formatRupiah(propertyPrice)} value={priceJuta} min={250} max={2000} step={10} onChange={setPriceJuta} />
          <SliderField label="Uang Muka (DP)" valueText={`${dpPercent}% (${formatCompactRupiah(dpAmount)})`} value={dpPercent} min={10} max={40} step={1} onChange={setDpPercent} />
          <SliderField label="Tenor Pinjaman" valueText={`${tenorYears} Tahun`} value={tenorYears} min={5} max={25} step={1} onChange={setTenorYears} />
          <SliderField label="Asumsi Suku Bunga*" valueText={`${ratePercent.toFixed(1)}% / tahun`} value={ratePercent} min={4} max={12} step={0.1} onChange={setRatePercent} />
          <p className="text-[11px] text-bale-muted">
            *Suku bunga hanya asumsi simulasi ilustratif dan dapat berbeda dari suku bunga KPR resmi BTN.
          </p>
        </div>

        <button
          type="button"
          onClick={onCreateDpGoal}
          className="w-full h-[48px] rounded-[14px] bg-btn-blue hover:bg-btn-navy text-white text-[14px] font-bold transition"
        >
          Buat Target Tabungan DP
        </button>
      </div>
    </div>
  );
}

export function InstallmentDetailScreen({ persona, installmentId, onDownloadReceipt, onBack }) {
  const kpr = persona.kprSummary;
  const inst = kpr?.installments.find((i) => i.id === installmentId) || kpr?.installments[0];
  if (!kpr || !inst) return null;
  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar title={`Angsuran #${inst.sequenceNumber}`} subtitle={inst.periodLabel} onBack={onBack} />
      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-3.5 animate-fade-in">
        <div className="rounded-[18px] bg-white border border-bale-border p-4 space-y-2.5">
          <div className="flex items-center justify-between gap-2">
            <span className="text-[13.5px] font-bold text-btn-navy">{kpr.propertyName}</span>
            <InfoPill
              text={inst.status}
              color={inst.status === 'Lunas' ? '#218B6D' : '#00529B'}
              bg={inst.status === 'Lunas' ? '#E6F4EF' : '#EEF5FC'}
            />
          </div>
          <div className="text-[24px] font-bold text-btn-blue">{formatRupiah(inst.amount)}</div>
          <hr className="border-bale-divider" />
          <DetailRow label="Porsi Pokok (Simulasi)" value={formatRupiah(inst.principalPart)} />
          <DetailRow label="Porsi Bunga (Simulasi)" value={formatRupiah(inst.interestPart)} />
          <DetailRow label="Tanggal Jatuh Tempo" value={inst.dueDate} />
          {inst.paidDate && <DetailRow label="Tanggal Bayar" value={inst.paidDate} />}
          <DetailRow label="No. Referensi" value={inst.referenceCode} />
        </div>
        <button
          type="button"
          onClick={() => onDownloadReceipt(inst.referenceCode)}
          className="w-full h-[46px] rounded-[14px] bg-btn-blue text-white text-[13.5px] font-bold flex items-center justify-center gap-1.5 hover:bg-btn-navy transition"
        >
          <Download className="w-4 h-4" />
          Unduh Bukti Pembayaran (Simulasi)
        </button>
      </div>
    </div>
  );
}

export function PropertyDetailScreen({ propertyId, onOpenSimulator, onCreateDpGoal, onBack }) {
  const prop = PROPERTY_LISTINGS.find((p) => p.id === propertyId) || PROPERTY_LISTINGS[0];
  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar title="balé Properti" subtitle={prop.categoryTag} onBack={onBack} />
      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-3.5 animate-fade-in">
        <img src="/assets/property_house_modern.png" alt={prop.name} className="w-full h-[200px] rounded-[18px] object-cover" />
        <div className="space-y-1.5">
          <InfoPill text={prop.developer} color="#00529B" bg="#EEF5FC" />
          <h2 className="text-[19px] font-bold text-btn-navy leading-snug">{prop.name}</h2>
          <div className="flex items-center gap-1 text-[12.5px] text-bale-muted">
            <MapPin className="w-4 h-4 text-btn-red" />
            {prop.location}
          </div>
          <p className="text-[13px] text-bale-text">{prop.highlight}</p>
        </div>
        <div className="rounded-2xl bg-white border border-bale-border p-4 space-y-2">
          <DetailRow label="Harga Indikatif" value={formatRupiah(prop.price)} />
          <DetailRow label="Estimasi DP (15%)" value={formatRupiah(prop.estimatedDp)} />
          <DetailRow label="Estimasi Cicilan / Bln" value={formatRupiah(prop.estimatedInstallment)} />
          <DetailRow label="Spesifikasi" value={prop.specs} />
        </div>
        <div className="grid grid-cols-2 gap-2.5">
          <button type="button" onClick={onOpenSimulator} className="h-[46px] rounded-xl border border-btn-blue text-btn-blue text-[13px] font-bold">
            Simulasi KPR
          </button>
          <button type="button" onClick={onCreateDpGoal} className="h-[46px] rounded-xl bg-btn-blue text-white text-[13px] font-bold">
            Buat Target DP
          </button>
        </div>
      </div>
    </div>
  );
}

export function ProductDetailScreen({ productId, onCreateGoal, onBack }) {
  const p = BTN_PRODUCTS.find((x) => x.id === productId) || BTN_PRODUCTS[0];
  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar title={p.name} subtitle={p.badge} onBack={onBack} />
      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-3.5 animate-fade-in">
        <div className="rounded-[18px] bg-btn-blue text-white p-4 space-y-1.5">
          <InfoPill text={p.badge} color="#00529B" bg="#FFFFFF" />
          <h2 className="text-[22px] font-bold">{p.name}</h2>
          <p className="text-[13px] text-white/90">{p.tagline}</p>
        </div>
        <div className="rounded-[18px] bg-white border border-bale-border p-4 space-y-3">
          {[
            ['Tujuan Produk', p.purpose],
            ['Syarat & Kelayakan', p.eligibility],
            ['Ketergantungan Rekening', p.accountDependency],
            ['Likuiditas & Pencairan', p.liquidity],
            ['Ketentuan & Biaya', p.termsNote],
          ].map(([k, v]) => (
            <div key={k}>
              <div className="text-[13px] font-bold text-btn-navy">{k}</div>
              <div className="text-[12px] text-bale-muted mt-0.5">{v}</div>
            </div>
          ))}
        </div>
        <button
          type="button"
          onClick={onCreateGoal}
          className="w-full h-[48px] rounded-[14px] bg-btn-blue hover:bg-btn-navy text-white text-[13.5px] font-bold transition"
        >
          Jadikan Produk Target (Simulasi)
        </button>
      </div>
    </div>
  );
}

export function InsightDetailScreen({ persona, onBack }) {
  const net = persona.monthlyIncome - persona.monthlyExpense;
  const ratio = Math.round((Math.max(0, net) / Math.max(1, persona.monthlyIncome)) * 100);
  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar title="Detail Insight Keuangan" subtitle="Data rekening BTN (simulasi)" onBack={onBack} />
      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-3.5 animate-fade-in">
        <div className="rounded-[18px] bg-white border border-bale-border p-4 space-y-2">
          <DetailRow label="Total Pemasukan" value={formatRupiah(persona.monthlyIncome)} />
          <DetailRow label="Total Pengeluaran" value={formatRupiah(persona.monthlyExpense)} />
          <hr className="border-bale-divider" />
          <DetailRow label="Selisih Bersih" value={formatRupiah(net, true)} />
          <DetailRow label="Rasio Tabungan (Ilustrasi)" value={`${ratio}%`} />
        </div>
        <div className="rounded-[18px] bg-white border border-bale-border p-4 space-y-3">
          <h3 className="text-[13.5px] font-bold text-btn-navy">Rincian Kategori Bulan Ini</h3>
          {persona.insights.map((cat) => (
            <div key={cat.id} className="space-y-1">
              <div className="flex justify-between text-[12px]">
                <span className="font-semibold text-bale-text">{cat.label}</span>
                <span className={cat.isIncome ? 'text-bale-success font-semibold' : 'text-btn-blue font-semibold'}>
                  {formatRupiah(cat.amount)} ({Math.round(cat.percentage * 100)}%)
                </span>
              </div>
              <ProgressBar progress={cat.percentage} height={6} color={cat.isIncome ? '#218B6D' : '#00529B'} />
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

function InputBox({ label, value, onChange, numeric = false }) {
  return (
    <label className="block">
      <span className="text-[11.5px] font-medium text-bale-muted">{label}</span>
      <input
        value={value}
        onChange={(e) => onChange(e.target.value)}
        inputMode={numeric ? 'numeric' : 'text'}
        className="mt-1 w-full rounded-xl border border-bale-border bg-white px-3 py-2.5 text-[13.5px] focus:outline-none focus:border-btn-blue"
      />
    </label>
  );
}

function SliderField({ label, valueText, value, min, max, step, onChange }) {
  return (
    <div>
      <div className="flex items-center justify-between text-[12.5px] mb-1">
        <span className="font-semibold text-bale-text">{label}</span>
        <span className="font-bold text-btn-blue">{valueText}</span>
      </div>
      <input
        type="range"
        min={min}
        max={max}
        step={step}
        value={value}
        onChange={(e) => onChange(parseFloat(e.target.value))}
        className="w-full accent-btn-blue cursor-pointer"
      />
    </div>
  );
}
