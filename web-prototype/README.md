# balé by BTN — Web Prototype (React + Vite + Tailwind CSS)

Prototipe web responsif **100% client-side** tanpa API key atau backend eksternal. Seluruh data menggunakan data simulasi Bahasa Indonesia dan dilengkapi tampilan bingkai ponsel (`390×844`) di desktop serta tampilan penuh di perangkat mobile.

## Menjalankan Secara Lokal

```bash
npm install
npm run dev
```

## Deploy ke Vercel

1. Push repositori ini ke GitHub.
2. Buka [vercel.com/new](https://vercel.com/new) dan pilih repositori Anda.
3. Pada **Root Directory**, pilih `web-prototype`.
4. Biarkan **Environment Variables** kosong (tidak ada API key yang diperlukan).
5. Klik **Deploy** — Vercel akan otomatis mendeteksi Vite, menjalankan `npm run build`, dan menerbitkan link publik.

## Fitur Utama Prototipe

- 3 ruang navigasi terpadu: **Rumah**, **Beranda**, dan **Goals**.
- Pergantian persona demo (**Linda**, **Anton & Anna**, **Salma**) lewat tombol **Demo** di header.
- 7 langkah **Onboarding** & kustomisasi susunan 3 modul Beranda (tampil/sembunyi, urutan, reset).
- Alur pembayaran **Kebutuhan Rumah** dan aksi cepat (**Transfer**, **QRIS**, **Bayar**, **Top Up**) dengan delay simulasi 1,2 detik.
- Pembuatan target finansial 5 langkah, edit/jeda target, kalkulator **Simulasi KPR**, serta sistem loyalty **Bronze / Silver / Gold** (`#BaleKeBalé`).
