# Build Status — QuranAnak

Terakhir diverifikasi: 2026-12-18 (VPS cloudbaik, JDK 21 lokal) — v0.2.6, targetSdk 36

## Hasil build lokal v0.2.6 (final)

- Toolchain: Gradle **8.11.1**, AGP **8.9.1**, Kotlin 1.9.25, Compose compiler 1.5.15,
  compileSdk **36**, targetSdk **36**, minSdk 24, JDK 21 lokal (CI: JDK 17).
- Perintah: `./gradlew testDebugUnitTest assembleDebug assembleRelease bundleRelease`
  → **BUILD SUCCESSFUL** (2026-12-17)
- Unit test: **17/17 lulus** — `ContentTest` 7 (21 surah, 145 ayat, urutan mushaf
  1 + 114 → 95, chunk substring, kunci kuis, cakupan kuis) + `TtsVoicePolicyTest` 10.
- Artefak (di `artifacts/`, gitignored):

| Artefak | Ukuran | SHA-256 |
|---|---|---|
| `QuranAnak-0.2.6-debug.apk` | 10.949.458 B | `7bc92c69e1752519f17b6fa14ee6fc16b87bbaef6e53b5e1962ff157266cd67e` |
| `QuranAnak-0.2.6-release.apk` | 8.228.678 B | `7d200784bc821d63ab67aa3b45d4dc806a21262282a9a68da373b6b281d9cfc0` |
| `QuranAnak-0.2.6-release.aab` | 7.935.917 B | `e67eb41d939932e463e76d9602c5d38d37058b66203b627063de1c7c759fcfe8` |

- Badging release (aapt 36.0.0): package `id.niumination.qurananak`, versionCode **8**,
  versionName **0.2.6**, minSdk 24, **targetSdk 36**, compileSdk 36.
  Permission: `RECORD_AUDIO`, `INTERNET`, `ACCESS_NETWORK_STATE`, permission internal
  AndroidX. Tanpa iklan, tanpa lokasi/kontak. `allowBackup=false`.

## Isi v0.2.6

- **Juz 30 gelombang 2 selesai di kode**: Al-Humazah (104) → At-Tin (95), 10 surah,
  90 ayat. Total kurikulum sekarang **21 surah, 145 ayat** (Al-Fatihah + An-Nas → At-Tin).
- Teks Arab 90 ayat baru diambil dari sumber mushaf Uthmani digital dan **diverifikasi
  byte-per-byte** terhadap sumber JSON sebelum build (90/90 cocok).
- 85 dari 90 ayat baru punya kuis; makna anak disederhanakan dari terjemahan Kemenag.
- **Audio qari gratis via streaming** (EveryAyah.com / Quran Foundation, qari
  Muhammad Shiddiq Al-Minshawi murattal): ayat penuh diputar dari URL resmi tanpa
  rehost; bila gagal (tanpa internet) jatuh ke TTS; potongan kecil tetap TTS.
  Kredit qari tampil di area orang tua. Modul unduh lokal tetap tersedia.
- **UI ramah anak**: font UI Comic Neue (SIL OFL 1.1), palet cerah (biru belajar
  #2563EB, kuning bermain #F59E0B, latar #EFF6FF), teks & tombol lebih besar,
  kartu menu lebih besar (emoji 34sp, judul 17sp, tap target tinggi).
- **Font mushaf Amiri Quran dibundel** (`res/font/amiri_quran.ttf`, SIL OFL 1.1 +
  lisensi di `assets/licenses/`), dipakai untuk semua teks Arab.
- **Kredit & lisensi sumber data** di area orang tua (Tanzil CC BY 3.0 + tautan,
  LPMQ Kemenag, terjemahan Kemenag, audio Quran Foundation/mp3quran, font OFL) +
  `docs/SUMBER-RESMI-QURAN-AUDIO.md` (riset sumber resmi 2026-12-18).
- Sumber & skrip tetap di `docs/handoff/06-rencana-pengembangan/`; status konten di
  `docs/CONTENT-JUZ30-STATUS.md`.

## Signing release

- Keystore: `/root/keys/qurananak/qurananak-release.keystore` (PKCS12, RSA 4096,
  alias `qurananak`) — **di luar repo**.
- `key.properties` di root repo (gitignored) + salinan password di
  `/root/keys/qurananak/README.txt`. **Wajib dicadangkan** ke penyimpanan aman.
- Sertifikat: SHA-256
  `5A:80:90:69:5D:C3:E1:4A:EC:7D:66:F4:7D:85:39:07:CC:E2:EA:D4:64:81:81:0B:0F:B1:0A:41:05:2E:54:92`.

## Distribusi uji

- **Taildrop**: APK v0.2.6 belum terkirim — `infinix-gt-30-pro` offline saat build
  (2026-12-18). Kirim nanti: `tailscale file cp artifacts/QuranAnak-0.2.6-release.apk infinix-gt-30-pro:`.
  Sebelumnya APK v0.2.5 terkirim.
  Sebelumnya: APK v0.2.2 terkirim 2026-12-17; v0.2.3/v0.2.4 sempat gagal saat HP offline.
- Panduan pasang + checklist: `docs/TESTING-ON-DEVICE.md` dan
  `docs/handoff/03-uji-perangkat/01-checklist-runtime.md`.

## CI

- `.github/workflows/android.yml`: unit test + `assembleDebug` + upload artifact
  (JDK 17; `platforms;android-36` + `build-tools;36.0.0`).
- Run sebelumnya HIJAU: `49609362285`, `49613031365`, `49736817457`, `50122907474`.
- CI untuk commit v0.2.2: lihat riwayat run setelah push.

## Runtime

- **Belum terverifikasi di perangkat.** APK terkirim via Taildrop; laporan uji G2
  belum ada. Template: `docs/handoff/03-uji-perangkat/02-template-bukti-laporan-v0.2.1.md`.
- Kualitas TTS Arab bergantung data suara Arab di HP; audio qari belum ada
  (`docs/F1-AUDIO-QARI.md`).

## Arsip

- v0.2.3 (2026-12-18): sumber resmi Qur'an/audio + kredit lisensi; AAB `6b5cb75a…3fc419a`; tag `v0.2.3`.
- v0.2.2 (2026-12-17): Juz 30 lengkap 145 ayat; AAB `7eb1ce55…51d3ad`; tag `v0.2.2`.
- v0.2.1 (2026-12-17): TTS v2 + UI Jejak; AAB `eb43c9b1…1176bbb`; tag `v0.2.1`.
- v0.2.0 (2026-12-16): SDK 36, signing, AAB `43af5be1…3418aa`.
- v0.1.0 (2026-12-14): APK 8.009.552 B, SHA-256 `d09ae1d4…969b80`.

## Yang wajib sebelum rilis publik

1. Pemeriksaan makna anak oleh guru/ustaz (formulir gelombang 1 terisi:
   `docs/handoff/02-telaah-guru/04-formulir-telaah-terisi.xlsx`; gelombang 2 perlu
   formulir terpisah).
2. Proofreading teks mushaf huruf demi huruf terhadap mushaf cetak.
3. Rekaman audio qari berlisensi per ayat (`docs/F1-AUDIO-QARI.md`).
4. Uji di perangkat nyata + usability test anak/orang tua (G2).
5. Keputusan lisensi terjemahan Indonesia.
6. Play Console: akun, Data Safety, content rating, upload AAB (G3,
   `docs/handoff/04-rilis-play/`).
