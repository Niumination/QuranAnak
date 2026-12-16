# 05 — Timeline, biaya, dan keputusan akun (personal vs organisasi)

Angka dan aturan di sini dicek pada **16 Desember 2026** dari halaman resmi Google Play.
Aturan Google bisa berubah — kalau membaca ini beberapa bulan kemudian, cek ulang halaman yang
disebut di akhir dokumen.

## 1. Biaya (riil)

| Pos | Biaya | Catatan |
|---|---|---|
| Registrasi Play Console | **US$25 sekali bayar** | tidak menerima kartu prabayar; kartu kredit/debit atas nama pemilik akun |
| Hosting audio | Rp0–kecil | Vercel Hobby / GitHub+jsDelivr gratis di tahap awal; Cloudflare R2 gratis s.d. 10 GB dengan egress gratis |
| Domain (opsional) | ~Rp150–250 rb/tahun | tidak wajib; subdomain *.vercel.app cukup |
| Keystore | Rp0 | buatan sendiri dengan `keytool` |
| D-U-N-S (bila akun organisasi) | **gratis** via Dun & Bradstreet | bisa makan waktu hingga 30 hari; hati-hati penipu yang memungut biaya |
| Tester (12 orang) | Rp0 | teman/keluarga/komunitas |

## 2. Akun personal vs organisasi — putuskan sebelum bayar

| | **Personal** | **Organisasi** |
|---|---|---|
| Syarat | KTP + verifikasi identitas; **+ verifikasi perangkat lewat aplikasi Play Console mobile** | **D-U-N-S number** (gratis, 1–30 hari); data badan usaha |
| Closed testing 12 × 14 hari? | **Ya, wajib per aplikasi** | **Tidak** |
| Jalur ke produksi | internal (opsional) → closed 14 hari → apply → ±7 hari review | internal → production langsung |
| Nama developer tampil di Play | nama pribadi (harus nama asli) | nama organisasi |
| Cocok untuk | rilis cepat oleh perorangan | lembaga/Niumination sebagai badan usaha |

**Rekomendasi untuk kondisi ini:** kalau ada badan usaha/lembaga (mis. Niumination terdaftar,
Yayasan/TPA, atau CV) → **organisasi**: jalur ke produksi paling pendek (0 hari menunggu vs 14–21
hari). Bila harus personal → mulai closed testing **secepat mungkin** karena 14 hari itu tidak
bisa dipercepat; timer berjalan paralel dengan pekerjaan lain.

## 3. Kalender jalur kritis (asumsi mulai hari ini, Senin 16 Des 2026)

### Jalur personal (paling realistis bila belum ada badan usaha)

| Hari | Tanggal | Langkah |
|---|---|---|
| H+0 | 16 Des | Bayar US$25, verifikasi identitas; buat keystore; siapkan App content |
| H+0/1 | 16–17 Des | **Bump targetSdk 36** + build ulang + uji ulang; `release-v0.2.0.sh` |
| H+1/2 | 17–18 Des | Upload → Internal testing → baca Pre-launch report |
| H+2 | 18 Des | Mulai **Closed testing** — kumpulkan 12 opt-in |
| H+2 → H+16 | 18 Des → 1 Jan | 14 hari tester aktif (jalan terus; kerjakan telaah guru, audio, dll.) |
| H+16 | 1 Jan | *Apply for production* |
| H+16 → H+23 | 1 → 8 Jan | Review akses (±7 hari) |
| H+23/24 | ±8–9 Jan | Produksi → staged rollout → 100% |

**Perkiraan terbit: ± 3 minggu dari hari ini** — dengan catatan semua isian App content & bump
target 36 selesai di 2 hari pertama.

### Jalur organisasi

| Hari | Tanggal | Langkah |
|---|---|---|
| H+0 | 16 Des | Ajukan sesi/verifikasi organisasi (D-U-N-S bila belum) |
| H+1/2 | 17–18 Des | Bump target 36 + build + uji + upload internal |
| H+3 | 19 Des | Production (langsung) → staged rollout |

**Perkiraan: ± 2–4 hari** setelah akun beres (menunggu D-U-N-S bila belum ada).

## 4. Yang berjalan paralel (jangan menunggu Play)

- **02 telaah guru** — tidak perlu menunggu Play. Kalau ada koreksi konten → rebuild v0.2.0 (atau
  v0.2.1) sebelum upload produksi. Idealnya telaah selesai **sebelum** closed testing dimulai
  supaya 12 tester mengetes teks yang sudah ditelaah.
- **03 uji perangkat** — wajib sebelum upload (dan bagian dari "App access"/"Play review
  readiness"). Ringkasnya di `BUILD-STATUS.md`.
- **01 audio qari** — v0.3.0; tidak menghalangi v0.2.0.

## 5. Risiko jadwal

| Risiko | Dampak | Mitigasi |
|---|---|---|
| Target API 36 belum selesai | **tidak bisa upload sama sekali** | kerjakan hari ini (§2 `02-cek-sebelum-upload.md`) |
| Tester personal kurang semangat / opt-out | 14 hari reset untuk tester itu | pilih 14–16 orang (buffer 2–4), ingatkan grup |
| Review produksi minta tester lebih aktif | tambah beberapa hari | minta tester buka aplikasi tiap hari, catat feedback nyata |
| Nama `QuranAnak` sudah terpakai | ganti nama di listing | cek saat Create app; nama alternatif di `PLAY-STORE-LISTING.md` |
| Bump target 36 memecah tata letak (edge-to-edge) | 1–2 hari tambahan | sudah diuji di checklist 03 §A5/J1 |
| Identitas personal ditolak | mundur berhari-hari | KTP & kartu kredit harus atas nama yang sama dengan akun |

## 6. Sumber aturan (untuk dicek ulang)

- `support.google.com/googleplay/android-developer/answer/14151465` — syarat testing akun personal (12 tester × 14 hari)
- `support.google.com/googleplay/android-developer/answer/11926878` — target API level (≥36 sejak 31 Agu 2026; perpanjangan terakhir 1 Nov 2026)
- `developer.android.com/google/play/requirements/target-sdk` — tabel kebutuhan teknis API 36 (AGP 8.9.1+, Gradle 8.11.1+)
- `support.google.com/googleplay/android-developer/answer/6112435` — pendaftaran & biaya US$25
- `support.google.com/googleplay/android-developer/answer/13634885` — tipe akun organisasi + D-U-N-S
- `support.google.com/googleplay/android-developer/answer/13628312` — informasi yang wajib saat mendaftar
