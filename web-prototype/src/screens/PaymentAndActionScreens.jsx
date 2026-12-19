import React, { useState } from 'react';
import {
  BellRing,
  CheckCircle2,
  Download,
  Landmark,
  QrCode,
  ReceiptText,
} from 'lucide-react';
import { BILL_CATEGORIES, formatRupiah } from '../data/mockData.js';
import { DetailRow, InfoPill, SectionHeader, Spinner, SubScreenTopBar } from '../components/Shared.jsx';

export function BillPaymentFlowScreen({
  persona,
  billId,
  onPayBill,
  onToggleReminder,
  onDownloadReceipt,
  onBack,
}) {
  const bill = persona.bills.find((b) => b.id === billId) || persona.bills[0];
  const [step, setStep] = useState(0);
  const [customerNumber, setCustomerNumber] = useState(bill?.customerNumber || '');
  const [amountText, setAmountText] = useState(String(bill?.amount || 250000));
  const [receipt, setReceipt] = useState(null);
  const [isProcessing, setIsProcessing] = useState(false);

  if (!bill) return null;
  const parsedAmount = Math.max(0, parseInt(amountText || '0', 10) || 0);
  const primaryAcc = persona.accounts.find((a) => a.isPrimary) || persona.accounts[0];

  const confirmPay = () => {
    if (isProcessing) return;
    setIsProcessing(true);
    setTimeout(() => {
      const r = onPayBill(bill.id, customerNumber, parsedAmount);
      setReceipt(r);
      setIsProcessing(false);
      setStep(2);
    }, 1200);
  };

  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar
        title={step === 2 ? 'Bukti Pembayaran' : bill.name}
        subtitle={bill.provider}
        onBack={() => (step === 1 ? setStep(0) : onBack())}
      />
      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-3.5 animate-fade-in">
        {step === 0 && (
          <>
            <div className="rounded-[18px] bg-white border border-bale-border p-4 space-y-3">
              <div className="flex items-center justify-between">
                <h3 className="text-[15px] font-bold text-btn-navy">Detail Tagihan</h3>
                <InfoPill
                  text={bill.status === 'LUNAS' ? 'Lunas' : bill.status === 'SEGERA_JATUH_TEMPO' ? 'Segera Jatuh Tempo' : 'Belum Dibayar'}
                  color={bill.status === 'LUNAS' ? '#218B6D' : '#00529B'}
                  bg={bill.status === 'LUNAS' ? '#E6F4EF' : '#EEF5FC'}
                />
              </div>
              <label className="block">
                <span className="text-[11.5px] font-medium text-bale-muted">Nomor Pelanggan / ID Meter</span>
                <input
                  value={customerNumber}
                  onChange={(e) => setCustomerNumber(e.target.value)}
                  className="mt-1 w-full rounded-xl border border-bale-border px-3 py-2.5 text-[14px] focus:outline-none focus:border-btn-blue"
                />
              </label>
              <label className="block">
                <span className="text-[11.5px] font-medium text-bale-muted">Nominal Pembayaran (Rp)</span>
                <input
                  value={amountText}
                  onChange={(e) => setAmountText(e.target.value.replace(/\D/g, ''))}
                  inputMode="numeric"
                  className="mt-1 w-full rounded-xl border border-bale-border px-3 py-2.5 text-[14px] focus:outline-none focus:border-btn-blue"
                />
              </label>
              <div className="flex items-center justify-between gap-2 pt-1">
                <div>
                  <div className="text-[13px] font-semibold text-bale-text">Pengingat Jatuh Tempo</div>
                  <div className="text-[11.5px] text-bale-muted">Aktif sebelum {bill.dueDate}</div>
                </div>
                <button
                  type="button"
                  onClick={() => onToggleReminder(bill.id)}
                  className={`w-12 h-7 rounded-full p-1 transition ${bill.reminderEnabled ? 'bg-btn-blue' : 'bg-bale-border'}`}
                >
                  <div
                    className={`w-5 h-5 rounded-full bg-white shadow transition-transform ${
                      bill.reminderEnabled ? 'translate-x-5' : 'translate-x-0'
                    }`}
                  />
                </button>
              </div>
            </div>

            <div className="rounded-xl bg-btn-light p-3 text-[11.5px] text-btn-navy">
              Semua pembayaran di prototipe ini bersifat simulasi dan tidak terhubung ke sistem perbankan atau penyedia tagihan sungguhan.
            </div>

            <button
              type="button"
              disabled={!customerNumber.trim() || parsedAmount <= 0}
              onClick={() => setStep(1)}
              className="w-full h-[48px] rounded-[14px] bg-btn-blue hover:bg-btn-navy disabled:opacity-50 text-white text-[14px] font-bold transition"
            >
              Lanjut Tinjau Pembayaran
            </button>
          </>
        )}

        {step === 1 && (
          <>
            <div className="rounded-[18px] bg-white border border-bale-border p-4 space-y-2.5">
              <h3 className="text-[15px] font-bold text-btn-navy">Konfirmasi Pembayaran (Simulasi)</h3>
              <hr className="border-bale-divider" />
              <DetailRow label="Layanan" value={bill.name} />
              <DetailRow label="Penyedia" value={bill.provider} />
              <DetailRow label="No. Pelanggan" value={customerNumber} />
              <DetailRow label="Sumber Dana" value={`${primaryAcc.productName} (${formatRupiah(primaryAcc.balance)})`} />
              <DetailRow label="Biaya Admin" value="Rp0 (Simulasi)" />
              <hr className="border-bale-divider" />
              <div className="flex items-center justify-between text-[14px] font-bold">
                <span className="text-btn-navy">Total Pembayaran</span>
                <span className="text-btn-blue">{formatRupiah(parsedAmount)}</span>
              </div>
            </div>

            <button
              type="button"
              disabled={isProcessing}
              onClick={confirmPay}
              className="w-full h-[48px] rounded-[14px] bg-btn-blue hover:bg-btn-navy disabled:opacity-80 text-white text-[14px] font-bold flex items-center justify-center gap-2 transition"
            >
              {isProcessing ? (
                <>
                  <Spinner />
                  Memproses Pembayaran...
                </>
              ) : (
                'Konfirmasi & Bayar (Simulasi)'
              )}
            </button>
          </>
        )}

        {step === 2 && (
          <div className="flex flex-col items-center text-center pt-2 space-y-3">
            <div className="w-[70px] h-[70px] rounded-full bg-bale-successSoft flex items-center justify-center">
              <CheckCircle2 className="w-10 h-10 text-bale-success" />
            </div>
            <div>
              <h3 className="text-[19px] font-bold text-btn-navy">Pembayaran Berhasil!</h3>
              <p className="text-[12px] font-semibold text-bale-success">Status simulasi • +50 balé Poin</p>
            </div>
            {receipt && (
              <div className="w-full rounded-[18px] bg-white border border-bale-border p-4 space-y-2 text-left">
                <DetailRow label="No. Referensi" value={receipt.referenceNumber} />
                <DetailRow label="Waktu" value={receipt.dateTime} />
                <DetailRow label="Tujuan" value={receipt.destination} />
                <DetailRow label="Total" value={formatRupiah(receipt.amount)} />
                <DetailRow label="Status" value={receipt.status} />
              </div>
            )}
            {receipt && (
              <button
                type="button"
                onClick={() => onDownloadReceipt(receipt.referenceNumber)}
                className="w-full h-[44px] rounded-xl border border-btn-blue/40 text-btn-blue text-[13px] font-bold flex items-center justify-center gap-1.5 hover:bg-btn-light transition"
              >
                <Download className="w-4 h-4" />
                Unduh Bukti (Simulasi)
              </button>
            )}
            <button
              type="button"
              onClick={onBack}
              className="w-full h-[46px] rounded-[14px] bg-btn-blue text-white text-[13.5px] font-bold hover:bg-btn-navy transition"
            >
              Kembali ke Beranda
            </button>
          </div>
        )}
      </div>
    </div>
  );
}

export function AddRecurringBillScreen({ onSave, onBack }) {
  const [name, setName] = useState('');
  const [provider, setProvider] = useState('');
  const [category, setCategory] = useState('PLN');
  const [customerNumber, setCustomerNumber] = useState('');
  const [amountText, setAmountText] = useState('250000');
  const [dueDate, setDueDate] = useState('25 Des 2026');

  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar title="Tambah Tagihan Rutin" onBack={onBack} />
      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-3 animate-fade-in">
        <div className="text-[13px] font-bold text-btn-navy">Pilih Kategori</div>
        <div className="flex gap-2 overflow-x-auto no-scrollbar pb-1">
          {BILL_CATEGORIES.map((c) => {
            const active = c.id === category;
            return (
              <button
                key={c.id}
                type="button"
                onClick={() => setCategory(c.id)}
                className={`shrink-0 rounded-full px-3 py-1.5 text-[12px] font-semibold border transition ${
                  active ? 'bg-btn-blue border-btn-blue text-white' : 'bg-white border-bale-border text-bale-text'
                }`}
              >
                {c.label}
              </button>
            );
          })}
        </div>
        <Field label="Nama Tagihan (contoh: Iuran Air)" value={name} onChange={setName} />
        <Field label="Penyedia Layanan" value={provider} onChange={setProvider} />
        <Field label="Nomor Pelanggan" value={customerNumber} onChange={setCustomerNumber} numeric />
        <Field label="Estimasi Nominal (Rp)" value={amountText} onChange={(v) => setAmountText(v.replace(/\D/g, ''))} numeric />
        <Field label="Tanggal Jatuh Tempo" value={dueDate} onChange={setDueDate} />

        <button
          type="button"
          onClick={() =>
            onSave({
              name: name.trim() || BILL_CATEGORIES.find((c) => c.id === category)?.label || 'Tagihan Baru',
              provider: provider.trim() || category,
              category,
              customerNumber: customerNumber.trim() || '1002003004',
              amount: parseInt(amountText || '250000', 10) || 250000,
              dueDate: dueDate.trim() || '25 Des 2026',
            })
          }
          className="w-full h-[48px] rounded-[14px] bg-btn-blue hover:bg-btn-navy text-white text-[14px] font-bold transition"
        >
          Simpan Pengingat Tagihan
        </button>
      </div>
    </div>
  );
}

export function QuickActionFlowScreen({ persona, type, onExecute, onOpenBill, onBack }) {
  const titleMap = {
    TRANSFER: { title: 'Transfer', subtitle: 'Kirim ke rekening BTN atau bank lain', dest: 'BTN 00041 ••••• 2210' },
    QRIS: { title: 'QRIS', subtitle: 'Pindai kode QR untuk pembayaran cepat', dest: 'Merchant Mitra balé (Simulasi)' },
    BAYAR: { title: 'Bayar', subtitle: 'Tagihan listrik, air, internet, dan lainnya', dest: '' },
    TOP_UP: { title: 'Top Up', subtitle: 'Isi ulang e-wallet, pulsa, atau paket data', dest: 'e-Wallet • 081288994411' },
  };
  const meta = titleMap[type] || titleMap.TRANSFER;
  const [destination, setDestination] = useState(meta.dest);
  const [amountText, setAmountText] = useState('150000');
  const [note, setNote] = useState('');
  const [receipt, setReceipt] = useState(null);
  const [isProcessing, setIsProcessing] = useState(false);

  const amt = parseInt(amountText || '0', 10) || 0;

  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar title={meta.title} subtitle={meta.subtitle} onBack={onBack} />
      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-3.5 animate-fade-in">
        {type === 'BAYAR' && !receipt ? (
          <>
            <h3 className="text-[15px] font-bold text-btn-navy">Pilih Tagihan Rumah Tangga</h3>
            {persona.bills.map((bill) => (
              <button
                key={bill.id}
                type="button"
                onClick={() => onOpenBill(bill.id)}
                className="w-full rounded-2xl bg-white border border-bale-border p-3.5 flex items-center justify-between gap-2 text-left hover:border-btn-blue/40 transition"
              >
                <div>
                  <div className="text-[13.5px] font-semibold text-btn-navy">{bill.name}</div>
                  <div className="text-[11.5px] text-bale-muted">{bill.provider} • {bill.dueDate}</div>
                </div>
                <span className="text-[13px] font-bold text-btn-blue">{formatRupiah(bill.amount)}</span>
              </button>
            ))}
          </>
        ) : !receipt ? (
          <>
            {type === 'QRIS' && (
              <div className="rounded-[18px] bg-white border border-bale-border p-5 flex flex-col items-center text-center">
                <div className="w-[144px] h-[144px] rounded-2xl bg-btn-light flex items-center justify-center">
                  <QrCode className="w-24 h-24 text-btn-navy" />
                </div>
                <div className="mt-2.5 text-[13.5px] font-bold text-btn-navy">Pemindaian QRIS Simulasi</div>
                <div className="text-[11.5px] text-bale-muted">Tidak mengaktifkan kamera pada mode demo ini.</div>
              </div>
            )}

            <div className="rounded-[18px] bg-white border border-bale-border p-4 space-y-3">
              <Field label={type === 'TRANSFER' ? 'Rekening Tujuan' : 'Tujuan / Merchant'} value={destination} onChange={setDestination} />
              <Field label="Nominal (Rp)" value={amountText} onChange={(v) => setAmountText(v.replace(/\D/g, ''))} numeric />
              <div className="grid grid-cols-3 gap-2">
                {[50000, 150000, 500000].map((v) => (
                  <button
                    key={v}
                    type="button"
                    onClick={() => setAmountText(String(v))}
                    className="rounded-lg bg-btn-light py-2 text-[11px] font-bold text-btn-blue hover:bg-btn-ice transition"
                  >
                    {formatRupiah(v)}
                  </button>
                ))}
              </div>
              <Field label="Catatan (opsional)" value={note} onChange={setNote} />
            </div>

            <button
              type="button"
              disabled={amt <= 0 || isProcessing}
              onClick={() => {
                setIsProcessing(true);
                setTimeout(() => {
                  const r = onExecute(type, destination, amt, note);
                  setReceipt(r);
                  setIsProcessing(false);
                }, 1200);
              }}
              className="w-full h-[48px] rounded-[14px] bg-btn-blue hover:bg-btn-navy disabled:opacity-70 text-white text-[14px] font-bold flex items-center justify-center gap-2 transition"
            >
              {isProcessing ? (
                <>
                  <Spinner />
                  Memproses {meta.title}...
                </>
              ) : (
                `Proses ${meta.title} (Simulasi)`
              )}
            </button>
          </>
        ) : (
          <div className="flex flex-col items-center text-center pt-2 space-y-3">
            <div className="w-16 h-16 rounded-full bg-bale-successSoft flex items-center justify-center">
              <CheckCircle2 className="w-9 h-9 text-bale-success" />
            </div>
            <div>
              <h3 className="text-[19px] font-bold text-btn-navy">{meta.title} Berhasil (Simulasi)</h3>
              <p className="text-[12px] font-semibold text-bale-success">+30 balé Poin ditambahkan</p>
            </div>
            <div className="w-full rounded-2xl bg-white border border-bale-border p-4 space-y-2 text-left">
              <DetailRow label="Referensi" value={receipt.referenceNumber} />
              <DetailRow label="Tujuan" value={receipt.destination} />
              <DetailRow label="Nominal" value={formatRupiah(receipt.amount)} />
              <DetailRow label="Status" value={receipt.status} />
            </div>
            <button
              type="button"
              onClick={onBack}
              className="w-full h-[46px] rounded-[14px] bg-btn-blue text-white text-[13.5px] font-bold hover:bg-btn-navy transition"
            >
              Selesai
            </button>
          </div>
        )}
      </div>
    </div>
  );
}

export function AccountDetailsScreen({ persona, onBack }) {
  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar title="Rekening Saya" subtitle={`${persona.accounts.length} rekening simulasi`} onBack={onBack} />
      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-3 animate-fade-in">
        {persona.accounts.map((acc) => (
          <div
            key={acc.id}
            className={`rounded-[18px] bg-white p-4 border space-y-1.5 ${
              acc.isPrimary ? 'border-btn-blue' : 'border-bale-border'
            }`}
          >
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <Landmark className="w-5 h-5 text-btn-blue" />
                <span className="text-[15px] font-bold text-btn-navy">{acc.productName}</span>
              </div>
              <InfoPill text={acc.isPrimary ? 'Utama' : acc.status} color="#00529B" bg="#EEF5FC" />
            </div>
            <div className="text-[12.5px] text-bale-muted">{acc.accountNumberFull}</div>
            <div className="text-[11px] text-bale-muted pt-1">Saldo Tersedia (Simulasi)</div>
            <div className="text-[22px] font-bold text-btn-blue">{formatRupiah(acc.balance)}</div>
            <div className="text-[12px] text-bale-muted">{acc.description}</div>
          </div>
        ))}
        <div className="rounded-xl bg-btn-light p-3 text-[11.5px] text-btn-navy">
          balé by BTN hanya menampilkan data rekening BTN yang terhubung. Rekening di bank lain tidak diintegrasikan secara otomatis.
        </div>
      </div>
    </div>
  );
}

export function AllFeaturesScreen({
  onQuickAction,
  onOpenAccountDetails,
  onOpenProduct,
  onOpenSimulator,
  onOpenMembership,
  onNavigateTab,
  onToast,
  onBack,
}) {
  const sections = [
    {
      title: 'Perbankan & Transaksi',
      items: [
        ['Informasi Rekening', onOpenAccountDetails],
        ['Transfer', () => onQuickAction('TRANSFER')],
        ['QRIS', () => onQuickAction('QRIS')],
        ['Bayar Tagihan', () => onQuickAction('BAYAR')],
        ['Top Up', () => onQuickAction('TOP_UP')],
        ['Transaksi Tanpa Kartu (Simulasi)', () => onToast('Fitur tarik tunai tanpa kartu akan tersedia pada layanan resmi BTN.')],
      ],
    },
    {
      title: 'Tabungan & Pertumbuhan Finansial',
      items: [
        ['BTN Batara', () => onOpenProduct('btn_batara')],
        ['BTN Siap', () => onOpenProduct('btn_siap')],
        ['BTN Investa', () => onOpenProduct('btn_investa')],
        ['SiMuda RumahKu', () => onOpenProduct('simuda_rumahku')],
        ['e-Deposito', () => onOpenProduct('e_deposito')],
        ['Target Tabungan (Goals)', () => { onNavigateTab('GOALS'); onBack(); }],
      ],
    },
    {
      title: 'Hunian & Properti',
      items: [
        ['balé Properti', () => { onNavigateTab('RUMAH'); onBack(); }],
        ['Informasi KPR', () => { onNavigateTab('RUMAH'); onBack(); }],
        ['Simulasi Cicilan KPR', onOpenSimulator],
      ],
    },
    {
      title: 'Gaya Hidup & Ekosistem',
      items: [
        ['balé Poin & Keanggotaan', onOpenMembership],
        ['Layanan Merchant (Konsep)', () => onToast('Katalog merchant mitra balé ditampilkan dalam bentuk simulasi.')],
        ['balé 3S (Konsep)', () => onToast('Program edukasi dan ekosistem perumahan balé 3S (simulasi).')],
        ['balé Community (Konsep)', () => onToast('Komunitas nasabah dan webinar finansial (konsep prototipe).')],
      ],
    },
  ];
  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar title="Semua Fitur" subtitle="Direktori layanan balé by BTN" onBack={onBack} />
      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-3.5 animate-fade-in">
        {sections.map((sec) => (
          <div key={sec.title} className="rounded-2xl bg-white border border-bale-border p-3.5">
            <SectionHeader title={sec.title} />
            <div className="mt-2 divide-y divide-bale-divider">
              {sec.items.map(([label, action]) => (
                <button
                  key={label}
                  type="button"
                  onClick={action}
                  className="w-full py-2.5 flex items-center justify-between text-left hover:bg-bale-bg/60 rounded-lg px-1 -mx-1 transition"
                >
                  <span className="text-[13.5px] text-bale-text">{label}</span>
                  <span className="text-[11px] font-bold text-btn-blue">Buka</span>
                </button>
              ))}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

export function NotificationsScreen({ persona, onMarkAllRead, onBack }) {
  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar
        title="Notifikasi"
        subtitle="Pengingat tagihan, KPR, dan tujuan"
        onBack={onBack}
        trailing={
          <button
            type="button"
            onClick={onMarkAllRead}
            className="mr-2 rounded-full bg-btn-light px-2.5 py-1 text-[11px] font-bold text-btn-blue"
          >
            Tandai Dibaca
          </button>
        }
      />
      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-2.5 animate-fade-in">
        {persona.notifications.map((n) => (
          <div
            key={n.id}
            className={`rounded-2xl p-3.5 border flex gap-2.5 ${
              n.isRead ? 'bg-white border-bale-border' : 'bg-btn-light/70 border-btn-blue/30'
            }`}
          >
            <BellRing className={`w-5 h-5 shrink-0 mt-0.5 ${n.isRead ? 'text-bale-muted' : 'text-btn-blue'}`} />
            <div className="min-w-0 flex-1">
              <div className="flex items-center justify-between gap-2">
                <InfoPill text={n.tag} color="#00529B" bg="#FFFFFF" className="!text-[10px]" />
                <span className="text-[10.5px] text-bale-muted">{n.time}</span>
              </div>
              <div className="mt-1.5 text-[13.5px] font-bold text-btn-navy">{n.title}</div>
              <div className="text-[12px] text-bale-muted mt-0.5">{n.message}</div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

export function ReceiptsHistoryScreen({ persona, onDownload, onBack }) {
  return (
    <div className="flex flex-col h-full bg-bale-bg">
      <SubScreenTopBar title="Bukti & Riwayat Transaksi" subtitle="Catatan transaksi simulasi" onBack={onBack} />
      <div className="flex-1 overflow-y-auto phone-scroll p-4 space-y-3 animate-fade-in">
        {persona.receipts.map((r) => (
          <div key={r.id} className="rounded-2xl bg-white border border-bale-border p-3.5 space-y-1.5">
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-1.5 min-w-0">
                <ReceiptText className="w-4 h-4 text-btn-blue shrink-0" />
                <span className="text-[13.5px] font-bold text-btn-navy truncate">{r.title}</span>
              </div>
              <InfoPill text={r.category} color="#00529B" bg="#EEF5FC" className="!text-[10px]" />
            </div>
            <DetailRow label="Nominal" value={formatRupiah(r.amount)} />
            <DetailRow label="Tujuan" value={r.destination} />
            <DetailRow label="Waktu" value={r.dateTime} />
            <DetailRow label="Referensi" value={r.referenceNumber} />
            <button
              type="button"
              onClick={() => onDownload(r.referenceNumber)}
              className="mt-1 w-full h-[36px] rounded-xl border border-btn-blue/30 text-btn-blue text-[11.5px] font-bold flex items-center justify-center gap-1.5 hover:bg-btn-light transition"
            >
              <Download className="w-3.5 h-3.5" />
              Unduh Bukti (Simulasi)
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}

function Field({ label, value, onChange, numeric = false }) {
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
