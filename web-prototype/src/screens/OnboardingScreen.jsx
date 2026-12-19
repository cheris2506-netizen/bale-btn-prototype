import React, { useState } from 'react';
import {
  ArrowDown,
  ArrowLeft,
  ArrowUp,
  Check,
  CheckCircle2,
  Home,
  SlidersHorizontal,
} from 'lucide-react';
import { MODULES_META } from '../data/mockData.js';
import { BaleWordmark, ProgressBar, SimulationBadge, Spinner } from '../components/Shared.jsx';

export default function OnboardingScreen({
  step,
  answers,
  onStepChange,
  onAnswersChange,
  onComplete,
  onExit,
}) {
  const [isFinalizing, setIsFinalizing] = useState(false);

  const handleFinish = () => {
    if (isFinalizing) return;
    setIsFinalizing(true);
    setTimeout(() => {
      setIsFinalizing(false);
      onComplete();
    }, 1200);
  };

  return (
    <div className="flex flex-col h-full bg-bale-bg">
      {/* Top Bar */}
      <div className="bg-white border-b border-bale-divider shadow-sm shrink-0">
        <div className="flex items-center justify-between px-2 py-2">
          <button
            type="button"
            onClick={() => (step > 0 ? onStepChange(step - 1) : onExit())}
            aria-label="Kembali"
            className="w-10 h-10 rounded-full flex items-center justify-center hover:bg-btn-light transition"
          >
            <ArrowLeft className="w-5 h-5 text-bale-text" />
          </button>
          <BaleWordmark />
          {step >= 1 && step <= 5 ? (
            <button
              type="button"
              onClick={() => onStepChange(step + 1)}
              className="px-3 py-1.5 text-[12.5px] font-semibold text-btn-blue hover:underline"
            >
              Lewati
            </button>
          ) : (
            <div className="w-14" />
          )}
        </div>
        <ProgressBar progress={(step + 1) / 7} height={4} />
      </div>

      {/* Content */}
      <div className="flex-1 overflow-y-auto phone-scroll px-5 py-5 animate-fade-in">
        {step === 0 && (
          <div className="flex flex-col items-center text-center">
            <SimulationBadge label="Karena Hidup Bukan Cuman Hari Ini" className="mt-2" />
            <img
              src="/assets/home_savings_hero.png"
              alt="Ilustrasi tabungan rumah"
              className="mt-4 w-full h-[200px] rounded-[22px] object-cover shadow-sm"
            />
            <h1 className="mt-5 text-[23px] font-bold text-btn-navy leading-tight">
              Kenali kebutuhan finansialmu.
            </h1>
            <p className="mt-2 text-[14px] text-bale-muted">
              balé akan membantu menyesuaikan pengalaman sesuai tujuan dan aktivitas finansialmu.
            </p>
            <div className="mt-5 rounded-2xl bg-btn-light border border-btn-blue/15 p-3.5 flex items-start gap-2.5 text-left">
              <Home className="w-5 h-5 text-btn-blue shrink-0 mt-0.5" />
              <p className="text-[12px] text-btn-navy">
                Relevant to Your Life. Reliable for Your Future. Kamu tetap dapat mengubah preferensi kapan saja.
              </p>
            </div>
          </div>
        )}

        {step === 1 && (
          <SingleChoice
            stepTag="Langkah 2 dari 7"
            title="Bagaimana status kepemilikan rumahmu saat ini?"
            subtitle="Jawabanmu membantu balé menyesuaikan ruang Rumah dan saran finansial."
            options={[
              'Sedang menabung untuk rumah pertama',
              'Sedang menjalani cicilan KPR',
              'Sudah memiliki rumah',
              'Belum memiliki rencana dalam waktu dekat',
            ]}
            selected={answers.housingSituation}
            onSelect={(val) => onAnswersChange((prev) => ({ ...prev, housingSituation: val }))}
          />
        )}

        {step === 2 && (
          <MultiChoice
            stepTag="Langkah 3 dari 7"
            title="Apa tujuan finansial yang paling ingin kamu capai?"
            subtitle="Pilih maksimal 3 prioritas utama."
            max={3}
            options={[
              'Membeli rumah pertama',
              'Mempersiapkan pendidikan anak',
              'Mengelola pengeluaran keluarga',
              'Menyiapkan dana darurat',
              'Mengembangkan tabungan dan investasi',
              'Mengelola cicilan rumah',
            ]}
            selected={answers.priorities}
            onToggle={(val) =>
              onAnswersChange((prev) => {
                const exists = prev.priorities.includes(val);
                if (exists) return { ...prev, priorities: prev.priorities.filter((x) => x !== val) };
                if (prev.priorities.length >= 3) return prev;
                return { ...prev, priorities: [...prev.priorities, val] };
              })
            }
          />
        )}

        {step === 3 && (
          <MultiChoice
            stepTag="Langkah 4 dari 7"
            title="Aktivitas finansial apa yang paling sering kamu lakukan?"
            subtitle="Pilih satu atau lebih aktivitas rutinmu."
            max={6}
            options={[
              'Membayar tagihan bulanan',
              'Transfer dan pembayaran digital',
              'Menabung secara rutin',
              'Membayar cicilan KPR',
              'Mengelola pengeluaran rumah tangga',
              'Mengelola tabungan dan investasi',
            ]}
            selected={answers.activities}
            onToggle={(val) =>
              onAnswersChange((prev) => {
                const exists = prev.activities.includes(val);
                if (exists && prev.activities.length > 1) {
                  return { ...prev, activities: prev.activities.filter((x) => x !== val) };
                }
                if (!exists) return { ...prev, activities: [...prev.activities, val] };
                return prev;
              })
            }
          />
        )}

        {step === 4 && (
          <SingleChoice
            stepTag="Langkah 5 dari 7"
            title="Apakah kamu sudah memiliki produk BTN?"
            subtitle="Tidak perlu meninggalkan bank utamamu—balé siap mendampingi kebutuhan masa depan."
            options={[
              'Rekening tabungan BTN',
              'KPR BTN',
              'Keduanya',
              'Belum memiliki produk BTN',
              'Pernah menjadi nasabah BTN',
            ]}
            selected={answers.btnRelationship}
            onSelect={(val) => onAnswersChange((prev) => ({ ...prev, btnRelationship: val }))}
          />
        )}

        {step === 5 && (
          <div className="space-y-3">
            <div className="flex items-center gap-1.5 text-[12px] font-semibold text-btn-blue">
              <SlidersHorizontal className="w-4 h-4" />
              Langkah 6 dari 7
            </div>
            <h2 className="text-[19px] font-bold text-btn-navy leading-snug">
              Konten apa yang ingin kamu lihat di Beranda?
            </h2>
            <p className="text-[12.5px] text-bale-muted">
              Pilih hingga 3 modul dan atur urutannya. Kami telah menandai rekomendasi awal.
            </p>

            {answers.selectedModules.length > 0 && (
              <div className="space-y-2 pt-1">
                <div className="text-[13px] font-bold text-btn-navy">
                  Urutan Terpilih ({answers.selectedModules.length}/3)
                </div>
                {answers.selectedModules.map((id, idx) => {
                  const m = MODULES_META[id];
                  return (
                    <div
                      key={id}
                      className="rounded-xl bg-btn-light border border-btn-blue px-3 py-2.5 flex items-center gap-2"
                    >
                      <span className="text-[13px] font-bold text-btn-blue w-4">{idx + 1}</span>
                      <div className="min-w-0 flex-1">
                        <div className="text-[13px] font-bold text-btn-navy truncate">{m.title}</div>
                        <div className="text-[11px] text-bale-muted truncate">{m.description}</div>
                      </div>
                      <button
                        type="button"
                        disabled={idx === 0}
                        onClick={() => {
                          const next = [...answers.selectedModules];
                          [next[idx - 1], next[idx]] = [next[idx], next[idx - 1]];
                          onAnswersChange((p) => ({ ...p, selectedModules: next }));
                        }}
                        className="p-1.5 disabled:opacity-30 text-btn-blue"
                      >
                        <ArrowUp className="w-4 h-4" />
                      </button>
                      <button
                        type="button"
                        disabled={idx === answers.selectedModules.length - 1}
                        onClick={() => {
                          const next = [...answers.selectedModules];
                          [next[idx + 1], next[idx]] = [next[idx], next[idx + 1]];
                          onAnswersChange((p) => ({ ...p, selectedModules: next }));
                        }}
                        className="p-1.5 disabled:opacity-30 text-btn-blue"
                      >
                        <ArrowDown className="w-4 h-4" />
                      </button>
                    </div>
                  );
                })}
              </div>
            )}

            <div className="pt-2 space-y-2">
              <div className="text-[13px] font-bold text-bale-text">Semua Modul Tersedia</div>
              {Object.values(MODULES_META).map((m) => {
                const active = answers.selectedModules.includes(m.id);
                return (
                  <button
                    key={m.id}
                    type="button"
                    onClick={() =>
                      onAnswersChange((p) => {
                        const list = [...p.selectedModules];
                        if (active) return { ...p, selectedModules: list.filter((x) => x !== m.id) };
                        if (list.length >= 3) return p;
                        return { ...p, selectedModules: [...list, m.id] };
                      })
                    }
                    className={`w-full rounded-xl bg-white border px-3.5 py-2.5 flex items-center justify-between gap-2 text-left transition ${
                      active ? 'border-btn-blue' : 'border-bale-border'
                    }`}
                  >
                    <div className="min-w-0">
                      <div className="text-[13px] font-semibold text-bale-text truncate">{m.title}</div>
                      <div className="text-[11px] text-bale-muted line-clamp-1">{m.description}</div>
                    </div>
                    <span className={`text-[11px] font-bold shrink-0 ${active ? 'text-bale-success' : 'text-btn-blue'}`}>
                      {active ? 'Dipilih' : answers.selectedModules.length < 3 ? '+ Tambah' : 'Maks 3'}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>
        )}

        {step === 6 && (
          <div className="flex flex-col items-center text-center pt-4">
            <div className="w-16 h-16 rounded-full bg-bale-successSoft flex items-center justify-center">
              <CheckCircle2 className="w-9 h-9 text-bale-success" />
            </div>
            <h2 className="mt-4 text-[22px] font-bold text-btn-navy">Berandamu sudah disiapkan!</h2>
            <p className="mt-2 text-[13px] text-bale-muted">
              Pengalaman personal #PartnerBalé siap membantu kebutuhan rumah tangga dan tujuan masa depanmu.
            </p>
            <div className="mt-5 w-full rounded-2xl bg-white border border-bale-border p-4 text-left space-y-3">
              <div>
                <div className="text-[11px] text-bale-muted">Status Rumah</div>
                <div className="text-[13px] font-semibold text-bale-text">{answers.housingSituation}</div>
              </div>
              <div>
                <div className="text-[11px] text-bale-muted">Prioritas Utama</div>
                <div className="text-[13px] font-semibold text-bale-text">
                  {answers.priorities.join(', ') || 'Tabungan & Rumah'}
                </div>
              </div>
              <div>
                <div className="text-[11px] text-bale-muted">Produk BTN</div>
                <div className="text-[13px] font-semibold text-bale-text">{answers.btnRelationship}</div>
              </div>
              <div>
                <div className="text-[11px] text-bale-muted">3 Modul Beranda</div>
                <div className="text-[13px] font-semibold text-bale-text space-y-0.5">
                  {answers.selectedModules.map((id, i) => (
                    <div key={id}>
                      {i + 1}. {MODULES_META[id]?.title}
                    </div>
                  ))}
                </div>
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Footer CTA */}
      <div className="bg-white border-t border-bale-divider px-5 py-3.5 shrink-0">
        {step === 6 ? (
          <button
            type="button"
            disabled={isFinalizing}
            onClick={handleFinish}
            className="w-full h-[48px] rounded-[14px] bg-btn-blue hover:bg-btn-navy disabled:opacity-80 text-white text-[14px] font-bold flex items-center justify-center gap-2 transition"
          >
            {isFinalizing ? (
              <>
                <Spinner />
                Menyiapkan Beranda...
              </>
            ) : (
              'Buka Beranda Saya'
            )}
          </button>
        ) : (
          <button
            type="button"
            onClick={() => onStepChange(step + 1)}
            className="w-full h-[48px] rounded-[14px] bg-btn-blue hover:bg-btn-navy text-white text-[14px] font-bold transition"
          >
            {step === 0 ? 'Mulai' : 'Lanjutkan'}
          </button>
        )}
      </div>
    </div>
  );
}

function SingleChoice({ stepTag, title, subtitle, options, selected, onSelect }) {
  return (
    <div className="space-y-3">
      <div className="text-[12px] font-semibold text-btn-blue">{stepTag}</div>
      <h2 className="text-[19px] font-bold text-btn-navy leading-snug">{title}</h2>
      <p className="text-[12.5px] text-bale-muted">{subtitle}</p>
      <div className="space-y-2.5 pt-1">
        {options.map((opt) => {
          const active = opt === selected;
          return (
            <button
              key={opt}
              type="button"
              onClick={() => onSelect(opt)}
              className={`w-full rounded-[14px] px-4 py-3.5 flex items-center justify-between gap-3 text-left border transition ${
                active ? 'bg-btn-light border-btn-blue' : 'bg-white border-bale-border'
              }`}
            >
              <span className={`text-[14px] ${active ? 'font-semibold text-btn-navy' : 'text-bale-text'}`}>{opt}</span>
              <span
                className={`w-5 h-5 rounded-full flex items-center justify-center shrink-0 ${
                  active ? 'bg-btn-blue text-white' : 'bg-bale-bg border border-bale-border'
                }`}
              >
                {active && <Check className="w-3.5 h-3.5" />}
              </span>
            </button>
          );
        })}
      </div>
    </div>
  );
}

function MultiChoice({ stepTag, title, subtitle, max, options, selected, onToggle }) {
  return (
    <div className="space-y-3">
      <div className="flex items-center justify-between text-[12px]">
        <span className="font-semibold text-btn-blue">{stepTag}</span>
        <span className="text-bale-muted">
          {selected.length}/{max} dipilih
        </span>
      </div>
      <h2 className="text-[19px] font-bold text-btn-navy leading-snug">{title}</h2>
      <p className="text-[12.5px] text-bale-muted">{subtitle}</p>
      <div className="space-y-2.5 pt-1">
        {options.map((opt) => {
          const active = selected.includes(opt);
          return (
            <button
              key={opt}
              type="button"
              onClick={() => onToggle(opt)}
              className={`w-full rounded-[14px] px-4 py-3.5 flex items-center justify-between gap-3 text-left border transition ${
                active ? 'bg-btn-light border-btn-blue' : 'bg-white border-bale-border'
              }`}
            >
              <span className={`text-[14px] ${active ? 'font-semibold text-btn-navy' : 'text-bale-text'}`}>{opt}</span>
              <CheckCircle2 className={`w-5 h-5 shrink-0 ${active ? 'text-btn-blue' : 'text-bale-border'}`} />
            </button>
          );
        })}
      </div>
    </div>
  );
}
