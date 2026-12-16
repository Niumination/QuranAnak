# Lanjutan QuranAnak v0.2.0 — Mulai di sini

> ## ✅ DIPERBARUI — sesi 2 (16 Des 2026)
> Yang **sudah selesai** sejak paket pertama (tidak perlu dikerjakan lagi):
>
> | Hal | Hasil | Lokasi |
> |---|---|---|
> | Ikon Play 512×512 | **SELESAI** (dipilih dari 2 opsi desain, di-resize presisi) | `04-rilis-play/assets/ikon-qurananak-512.png` |
> | Feature graphic 1024×500 | **SELESAI** (wordmark "QuranAnak" + "Belajar Juz 30 untuk anak") | `04-rilis-play/assets/feature-graphic-1024x500.png` (+.jpg) |
> | Kebijakan privasi (situs statis) | **SELESAI** — HTML final, kontak terisi | `04-rilis-play/privacy-site/` |
> | Proyek Vercel `qurananak-privasi` | **DIBUAT** (`prj_VU7A5c29Kzye4ZcQWxlgkjsEsLMM`) — deployment belum (konektor gagal; 1 perintah `vercel deploy --prod`) | `opencode/HANDOFF-OPENCODE.md` §5 |
> | Kit handoff untuk opencode | **SELESAI** — prompt siap tempel + `verify.sh` (teruji 2 kondisi) | `opencode/PROMPT-OPENCODE.md`, `opencode/verify.sh` |
>
> **Yang tetap tidak bisa diselesaikan dari Arena (butuh repo di mesinmu / manusia):** repo
> `QuranAnak` masih 404 dari sini → build, bump target 36, keystore, takedown, upload Play, uji HP,
> telaah guru, rekaman qari, keputusan lisensi terjemahan. Semuanya sudah berbentuk langkah siap
> jalankan di `opencode/HANDOFF-OPENCODE.md`.
>
> Aset yang **masih tersisa** untuk Play: hanya **tangkapan layar ponsel (min 2)** — diambil dari HP
> saat menjalankan `03-uji-perangkat`.

**Tanggal paket:** 16 Desember 2026
**Titik henti pekerjaan:** kode `01bec66` (`Niumination/QuranAnak` → `main`), registry `524b6da`
**Isi paket:** semua pekerjaan yang tersisa dan butuh bahan luar — sudah disiapkan sampai tingkat
"tinggal isi / tinggal kirim / tinggal tempel", tidak ada yang menunggu saya lagi.

---

## ⚠️ Dua hal yang perlu kamu tahu lebih dulu

1. **Workspace sesi ini kosong.** Saya sudah periksa:
   - tidak ada salinan repo QuranAnak, APK, atau registry di workspace;
   - `github.com/Niumination/QuranAnak` → **404** (privat, terhapus, atau beda nama);
   - Google Drive → tidak ada file bernama QuranAnak;
   - Vercel → tidak ada proyek terkait qurananak.

   Konsekuensinya: saya **tidak bisa** mengambil teks ayat asli dari `Content.kt`, menghitung ulang
   SHA-256 APK, atau memperbarui registry. Semua dokumen di sini disusun dari ringkasan status
   (11 surah, 55 ayat, Al-Fatihah + An-Nas → Al-Fil) dan **sengaja tidak mengarang isi ayat**.
   Indeks surah/ayat di formulir memakai jumlah ayat kanonik (total 55, cocok dengan assertion
   `ContentTest`) — tetap verifikasi sekali terhadap `Content.kt`.

2. **Repo tidak terlihat publik.** Kalau memang privat, itu tidak masalah untuk 4 pekerjaan ini —
   tidak ada satu pun yang membutuhkannya publik. Kalau *mestinya* publik, cek ulang ejaan nama
   (`QuranAnak` vs `Quran-Anak` vs `qurananak`) dan visibilitasnya.

---

## Empat blok tersisa → folder

| # | Pekerjaan | Folder | Kamu perlu | Perkiraan |
|---|---|---|---|---|
| 1 | Audio qari berlisensi | `01-audio-qari/` | qari/pemilik rekaman | 1–3 minggu (menunggu jawaban) |
| 2 | Telaah guru/ustaz | `02-telaah-guru/` | 1–2 penelaah | 3–7 hari |
| 3 | Uji perangkat nyata | `03-uji-perangkat/` | 1–2 HP Android | 1–2 hari |
| 4 | Signing + Play Console | `04-rilis-play/` | keystore + akun Play | 1 hari + 14 hari closed test* |

\* Akun Play **personal** yang dibuat setelah 13 Nov 2023 wajib closed test **12 tester × 14 hari
berturut-turut** sebelum bisa minta akses produksi; review berikutnya biasanya ≤7 hari.
**Akun organisasi tidak kena aturan ini** — kalau ada entitas (mis. lembaga/Niumination sebagai
badan usaha), daftar sebagai organisasi dan jalur kritis hilang.

### Urutan yang saya sarankan

```
HARI INI   ─┬─ 04: buat keystore + daftar akun Play        (jalur kritis terpanjang)
            ├─ 02: kirim surat ke guru/ustaz                 (jalan paralel, tidak saling tunggu)
            ├─ 03: salin APK ke 1 HP, jalankan bagian A      (30 menit)
            └─ 01: kirim surat ke kandidat qari              (paling lama menunggu jawaban)

MINGGU INI ── 03 selesai di 2 perangkat → 04: rilis v0.2.0 ke Internal/Closed Testing
              → timer 14 hari mulai berjalan → isi Data Safety + Content Rating
              → 02: formulir telaah kembali terisi

MINGGU 2-3 ─ 02: koreksi konten bila ada → build ulang bila perlu
              01: jawaban qari masuk → paket audio → hosting → v0.3.0
              Hari ke-14: ajukan akses produksi
```

**Audio bukan penghalang rilis.** Aplikasi sudah dirancang diam bila `AUDIO_BASE_URL` kosong.
Rilis v0.2.0 tanpa audio itu sah; audio menyusul sebagai v0.3.0.

---

## 10 langkah pertama (hari ini)

- [ ] **1.** Baca `04-rilis-play/02-cek-sebelum-upload.md` (5 menit) — memastikan versi & build siap.
- [ ] **2.** Buat keystore rilis: perintah lengkap di `04-rilis-play/01-signing-release.md` §2.
      Simpan di password manager **dan** backup offline. Keystore hilang tanpa Play App Signing
      = aplikasi tidak bisa di-update selamanya.
- [ ] **3.** Daftar Play Console (US$25 sekali bayar) — putuskan akun **organisasi** vs **personal**
      (lihat `04-rilis-play/05-timeline-dan-biaya.md`).
- [ ] **4.** Kirim `02-telaah-guru/01-surat-permohonan-telaah.md` (+ `.docx`) ke 1–2 guru/ustaz.
- [ ] **5.** Salin APK debug ke 1 HP → jalankan `03-uji-perangkat/01-checklist-runtime.md` bagian A saja dulu.
- [ ] **6.** Kirim `01-audio-qari/03-surat-permohonan-lisensi.md` ke kandidat qari pertama.
- [ ] **7.** Isi `04-rilis-play/data-safety-worksheet.md` dan `04-rilis-play/06-asesmen-policy-dan-rating.md`
      (dua-duanya tinggal salin ke Play Console).
- [ ] **8.** Baca bagian **Risiko yang belum tertutup** di bawah — ada satu hal (lisensi terjemahan)
      yang bisa menggigit di review Play.
- [ ] **9.** Jalankan `03-uji-perangkat` bagian B–I di perangkat kedua.
- [ ] **10.** Isi laporan uji (`03-uji-perangkat/02-template-bukti-laporan.md`), lalu rilis v0.2.0
      dengan `04-rilis-play/release-v0.2.0.sh` (atau langkah manual di `03-upload-internal-testing.md`).

---

## Risiko yang belum tertutup (di luar 4 blok tadi)

| Risiko | Kenapa penting | Di mana ditangani |
|---|---|---|
| **Lisensi teks terjemahan Indonesia** | Teks Qur'an sendiri bebas, tetapi *terjemahan* Indonesia (mis. terbitan Kemenag/Lajnah Pentashihan Mushaf Al-Qur'an) berhak cipta. Kalau 55 terjemahan itu disalin dari suatu sumber, sumber itu harus boleh dipakai atau diganti. | `04-rilis-play/06-asesmen-policy-dan-rating.md` §Lisensi konten; `02-telaah-guru/02-instruksi-penelaah.md` §0 |
| Rekam suara anak = data pribadi anak | Play Families Policy sensitif soal data anak. Rekaman saat ini lokal (`filesDir/recordings`, tanpa jaringan) → aman selama tidak pernah diunggah. | `04-rilis-play/data-safety-worksheet.md` |
| Izin `RECORD_AUDIO` | Harus diminta *just-in-time* dengan penjelasan; penolakan tidak boleh membuat crash. | `03-uji-perangkat/01-checklist-runtime.md` §D |
| Klaim di listing ("lengkap", "bersanad", dll.) | Review Play + telaah guru sama-sama memeriksa klaim. | `02-telaah-guru/05-checklist-reviu-konten.md` |
| Nama paket rilis | Badging yang tercatat adalah `id.niumination.qurananak.debug`. Pastikan `applicationId` rilis = `id.niumination.qurananak` (tanpa `.debug`). | `04-rilis-play/02-cek-sebelum-upload.md` §1 |

---

## Peta folder

```
00-MULAI-DI-SINI.md            ← kamu di sini
01-audio-qari/
  README.md                     ringkasan + DoD
  01-daftar-kandidat.md         kriteria memilih qari/pemilik rekaman + tabel pelacakan
  02-template-perjanjian-lisensi.md / .docx   perjanjian lisensi non-eksklusif siap isi
  03-surat-permohonan-lisensi.md / .docx      surat pertama + versi WhatsApp
  04-panduan-hosting-audio.md   hosting, biaya, batas bandwidth, set AUDIO_BASE_URL
  05-protokol-nama-file-dan-media.md          format rekaman & penamaan s{surah}_a{ayah}[_c{n}].mp3
  tools/siapkan-paket-audio.py  generate manifes 55 ayat + verifikasi paket
  tools/cek-url-audio.py        cek URL audio hidup + dukungan Range
  tools/log-unduhan-audio.csv   pelacak status lisensi per ayat (55 baris)
02-telaah-guru/
  README.md
  01-surat-permohonan-telaah.md / .docx
  02-instruksi-penelaah.md      apa yang diperiksa, berapa lama, kriteria lulus
  03-formulir-telaah.md / .docx formulir tanda tangan
  04-formulir-telaah.xlsx       lembar kerja: 11 surah, 55 ayat, kunci kuis
  05-checklist-reviu-konten.md  penutup FORM CONTENT-REVIEW-CHECKLIST.md di repo
  06-panduan-cek-sumber.md      cara membandingkan dengan mushaf resmi
03-uji-perangkat/
  README.md
  01-checklist-runtime.md       A–J, ±60 butir, siap dicentang
  02-template-bukti-laporan.md  laporan uji + verdict
  03-perintah-adb-dan-logcat.md perintah siap tempel
04-rilis-play/
  README.md
  01-signing-release.md         keystore, Gradle, Play App Signing
  02-cek-sebelum-upload.md      pre-flight 5 menit
  03-upload-internal-testing.md langkah Play Console → internal → closed → produksi
  04-data-safety-worksheet.md   jawaban Data Safety siap salin
  05-timeline-dan-biaya.md      biaya, jalur kritis, akun organisasi vs personal
  06-asesmen-policy-dan-rating.md  content rating, Families Policy, lisensi konten
  07-kebijakan-privasi.md       draf kebijakan privasi siap host
  release-v0.2.0.sh             skrip build+verifikasi rilis (dijalankan di repo)
05-registry/
  README.md                     hasil pemeriksaan + cara mendaftarkan status
  ecosystem-entry.qurananak.json   usulan entri registry v0.2.0
artifacts/                      (kosong — APK debug tidak terbawa ke workspace ini)
```

Konvensi: `*.md` dibaca manusia; `*.docx` untuk ditandatangani; `*.xlsx` lembar kerja;
`tools/` skrip Python 3 **stdlib saja** (tanpa pip install). Semua nama file ASCII.

---

## Definisi "selesai" keseluruhan proyek

v0.2.0 boleh dianggap selesai bila:

- [ ] Ada ≥1 formulir telaah bertanda tangan (guru/ustaz) dan koreksinya sudah masuk.
- [ ] Ada laporan uji runtime di ≥1 perangkat nyata dengan verdict LULUS (idealnya 2).
- [ ] Keystore tersimpan aman; AAB rilis terbangun dan terverifikasi tanda tangannya.
- [ ] Rilis v0.2.0 ada di Play Console (internal/closed testing) — atau minimal AAB tersimpan di `artifacts/`.
- [ ] Data Safety + Content Rating + kebijakan privasi terisi.
- [ ] Registry (`ecosystem-vps.json` / katalog) memuat status baru ini.

Audio qari **tidak** termasuk syarat selesai v0.2.0 — ia pekerjaan v0.3.0.
