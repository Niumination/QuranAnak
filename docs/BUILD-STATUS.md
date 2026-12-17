# Build Status — QuranAnak

Terakhir diverifikasi: 2026-12-17 (VPS cloudbaik, JDK 21 lokal) — v0.2.1, targetSdk 36

## Hasil build lokal v0.2.1 (final)

- Toolchain: Gradle **8.11.1**, AGP **8.9.1**, Kotlin 1.9.25, Compose compiler 1.5.15,
  compileSdk **36**, targetSdk **36**, minSdk 24, JDK 21 lokal (CI: JDK 17).
- Perintah: `./gradlew testDebugUnitTest assembleDebug assembleRelease bundleRelease`
  → **BUILD SUCCESSFUL** (8m 26s, 2026-12-17)
- Unit test: **17/17 lulus** — `ContentTest` 7 (11 surah, 55 ayat, urutan mushaf,
  chunk substring, kunci kuis, cakupan kuis) + `TtsVoicePolicyTest` 10
  (pemilihan voice ar-SA → ar-EG → ar-XA, offline diutamakan, edge `arq-DZ`/`ar`/`ar_EG`,
  semua voice online → tidak ada suara Arab).
- Artefak (di `artifacts/`, gitignored):

| Artefak | Ukuran | SHA-256 |
|---|---|---|
| `QuranAnak-0.2.1-debug.apk` | 10.776.790 B | `17afa696c9647f400627f000cda6001c4e1c60b2f78b855f57089bb2be826f34` |
| `QuranAnak-0.2.1-release.apk` | 8.059.231 B | `3eb9c44eb221d4c9f2ade750314c5b44e54ec4b9c50d73a22dea768f0ee622e0` |
| `QuranAnak-0.2.1-release.aab` | 7.765.518 B | `eb43c9b1846fe5b72942a0f4ea86daa4c2f464fe2381473304609a55c1176bbb` |

- Badging release (aapt 36.0.0): package `id.niumination.qurananak`, versionCode **3**,
  versionName **0.2.1**, minSdk 24, **targetSdk 36**, compileSdk 36.
  Permission: `RECORD_AUDIO`, `INTERNET`, `ACCESS_NETWORK_STATE`, permission internal
  AndroidX. Tanpa iklan, tanpa lokasi/kontak. `allowBackup=false`.

## Isi v0.2.1

- **TTS v2**: state machine (`INITIALIZING/READY_AR/READY_NO_ARABIC_VOICE/ERROR/SHUTDOWN`),
  antrean permintaan sebelum init, refresh voice saat aplikasi kembali ke depan
  (`ON_RESUME`), tanpa fallback diam-diam ke pelafalan non-Arab, error dilaporkan ke UI.
- `<queries>` TTS_SERVICE di manifest (wajib Android 11+ agar daftar mesin TTS terlihat).
- `TtsVoicePolicy` + 10 unit test.
- `allowBackup=false` (rekaman suara anak tidak ikut backup cloud).
- "Ulangi 3×/5×" benar-benar mengulang via TTS (`speakArabicRepeated`) saat audio qari
  belum ada; "Bandingkan" tetap memutar rekaman anak.
- **UI Jejak Petualangan** (desain terpilih Varian 02): beranda palet hutan/sage/pasir,
  kartu rute Dengar → Tiru → Pahami, peta surah dengan status terkunci/terbuka/selesai.

## Signing release

- Keystore: `/root/keys/qurananak/qurananak-release.keystore` (PKCS12, RSA 4096,
  alias `qurananak`, berlaku sampai 2054) — **di luar repo**.
- `key.properties` di root repo (gitignored) + salinan password di
  `/root/keys/qurananak/README.txt`. **Wajib dicadangkan** ke penyimpanan aman.
- Sertifikat AAB terverifikasi: SHA-256
  `5A:80:90:69:5D:C3:E1:4A:EC:7D:66:F4:7D:85:39:07:CC:E2:EA:D4:64:81:81:0B:0F:B1:0A:41:05:2E:54:92`.
- R8/minify sengaja mati pada rilis pertama.

## Distribusi uji

- **Taildrop**: APK release + debug v0.2.1 dikirim 2026-12-17 ke `infinix-gt-30-pro`
  via `tailscale file cp`. HP tidak membalas saat pengiriman (mungkin Tailscale
  tidak aktif di HP) — buka aplikasi Tailscale di HP untuk menerima berkas.
- Panduan pasang + checklist: `docs/TESTING-ON-DEVICE.md` dan
  `docs/handoff/03-uji-perangkat/01-checklist-runtime.md`.

## CI

- `.github/workflows/android.yml`: unit test + `assembleDebug` + upload artifact
  (JDK 17; memasang `platforms;android-36` + `build-tools;36.0.0`).
- Run `49609362285` (v0.1), `49613031365` (v0.2.0), `49736817457` (SDK 36) HIJAU.
- CI untuk commit v0.2.1: lihat riwayat run setelah push (diperbarui setelah teramati).

## Runtime

- **Belum terverifikasi di perangkat.** APK sudah dikirim lewat Taildrop tetapi
  laporan uji G2 belum ada. Checklist G2:
  `docs/handoff/03-uji-perangkat/01-checklist-runtime.md`; template laporan:
  `docs/handoff/03-uji-perangkat/02-template-bukti-laporan-v0.2.1.md`.
- Kualitas TTS Arab bergantung data suara Arab di HP; audio qari belum ada
  (`docs/F1-AUDIO-QARI.md`).

## Arsip

- v0.2.0 (2026-12-16): SDK 36, signing, AAB `43af5be1…3418aa`, Taildrop terkirim.
- v0.1.0 (2026-12-14): APK 8.009.552 B, SHA-256 `d09ae1d4…969b80`.

## Yang wajib sebelum rilis publik

1. Pemeriksaan makna anak oleh guru/ustaz (formulir terisi:
   `docs/handoff/02-telaah-guru/04-formulir-telaah-terisi.xlsx`).
2. Proofreading teks mushaf huruf demi huruf terhadap mushaf cetak.
3. Rekaman audio qari berlisensi per ayat (`docs/F1-AUDIO-QARI.md`).
4. Uji di perangkat nyata + usability test anak/orang tua (G2).
5. Keputusan lisensi 55 terjemahan Indonesia.
6. Play Console: akun, Data Safety, content rating, upload AAB (G3,
   `docs/handoff/04-rilis-play/`).
