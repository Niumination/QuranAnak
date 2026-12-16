# Build Status — QuranAnak

Terakhir diverifikasi: 2026-12-16 (VPS cloudbaik, JDK 21 lokal) — v0.2.0, targetSdk 36

## Hasil build lokal v0.2.0 (final, SDK 36)

- Toolchain: Gradle **8.11.1**, AGP **8.9.1**, Kotlin 1.9.25, Compose compiler 1.5.15,
  compileSdk **36**, targetSdk **36**, minSdk 24, JDK 21 lokal (CI: JDK 17).
- Perintah: `./gradlew testDebugUnitTest assembleRelease bundleRelease assembleDebug`
  → **BUILD SUCCESSFUL**
- Unit test: `ContentTest` **7/7 lulus** (11 surah = Al-Fatihah + Juz 30, 55 ayat,
  urutan mushaf An-Nas → Al-Fil, Al-Ikhlas tidak diduplikasi, chunk substring,
  kunci kuis valid, cakupan kuis ≥ 60%, sembunyi-kata).
- Artefak (di `artifacts/`, gitignored):

| Artefak | Ukuran | SHA-256 |
|---|---|---|
| `QuranAnak-0.2.0-debug.apk` | 10.933.647 B | `ff004812a681b10fb51a5db4cec476288e6da7823668f6f6bd0bc4c16eb8e353` |
| `QuranAnak-0.2.0-release.apk` | 8.035.323 B | `4cb19f71ed6775195662912d3ad29717702c92d1b69fb7cc885b039b2b6ac182` |
| `QuranAnak-0.2.0-release.aab` | 7.739.714 B | `43af5be11822dd0d35f6c14679ebe9d0ded48f03ab496ca20d1579e3353418aa` |

- Badging release (aapt 36.0.0): package `id.niumination.qurananak`, versionCode 2,
  versionName `0.2.0`, minSdk 24, **targetSdk 36**, compileSdk 36.
  Permission: `RECORD_AUDIO`, `INTERNET`, `ACCESS_NETWORK_STATE`, permission internal AndroidX.
  Tanpa iklan, tanpa lokasi/kontak.
- Debug: package `id.niumination.qurananak.debug`, `0.2.0-debug`, targetSdk 36.

## Signing release

- Keystore: `/root/keys/qurananak/qurananak-release.keystore` (PKCS12, RSA 4096,
  alias `qurananak`, berlaku sampai 2054) — **di luar repo**.
- `key.properties` di root repo (gitignored) + salinan password di
  `/root/keys/qurananak/README.txt`. **Wajib dicadangkan** ke penyimpanan aman.
- Sertifikat AAB terverifikasi (`keytool -printcert -jarfile`):
  Owner `CN=Niumination, OU=QuranAnak, O=Niumination, L=Aceh Tengah, ST=Aceh, C=ID`,
  SHA-256 `5A:80:90:69:5D:C3:E1:4A:EC:7D:66:F4:7D:85:39:07:CC:E2:EA:D4:64:81:81:0B:0F:B1:0A:41:05:2E:54:92`.
- R8/minify sengaja mati pada rilis pertama.

## Distribusi uji

- **Taildrop**: `QuranAnak-0.2.0-release.apk` dan `QuranAnak-0.2.0-debug.apk`
  dikirim 2026-12-16 ke `infinix-gt-30-pro` (Android, aktif di tailnet) via
  `tailscale file cp`; dikirim ulang setelah perbaikan pemilihan suara TTS Arab
  (`TtsHelper`: pilih voice ar-SA/ar-EG, peringatan + tombol pasang data suara Arab).
- Panduan pasang + checklist: `docs/TESTING-ON-DEVICE.md` dan
  `docs/handoff/03-uji-perangkat/`.

## CI

- `.github/workflows/android.yml`: unit test + `assembleDebug` + upload artifact
  (JDK 17, sekarang memasang `platforms;android-36` + `build-tools;36.0.0`).
- Run `49609362285` (v0.1 toolchain) HIJAU; run `49613031365` (v0.2.0) HIJAU.
- CI untuk commit SDK 36: lihat riwayat run setelah push (diperbarui setelah teramati).

## Runtime

- **Belum terverifikasi di perangkat.** APK sudah terkirim ke HP (Taildrop) tetapi
  hasil uji belum dilaporkan. Perubahan targetSdk 36 mengaktifkan edge-to-edge dan
  predictive back paksa Android 16: sudah ditangani di kode
  (`enableEdgeToEdge()` + inset `safeDrawing`, `BackHandler`) tetapi WAJIB diuji
  di HP Android 14/15/16.
- Kualitas TTS Arab bergantung mesin TTS perangkat; audio qari belum ada
  (`docs/F1-AUDIO-QARI.md`).

## Hasil build lokal v0.1.0 (arsip)

- BUILD SUCCESSFUL (3m 40s); unit test 4/4; APK 8.009.552 B, SHA-256
  `d09ae1d41616820642d4e3aac4b1ccd0f63303a9baa4a833af3de73420969b80`;
  hanya permission internal AndroidX (tanpa INTERNET).

## Yang wajib sebelum rilis publik

1. Pemeriksaan makna anak oleh guru/ustaz (formulir terisi:
   `docs/handoff/02-telaah-guru/04-formulir-telaah-terisi.xlsx`).
2. Proofreading teks mushaf huruf demi huruf terhadap mushaf cetak.
3. Rekaman audio qari berlisensi per ayat (`docs/F1-AUDIO-QARI.md`).
4. Uji di perangkat nyata + usability test anak/orang tua.
5. Keputusan lisensi 55 terjemahan Indonesia.
6. Play Console: akun, Data Safety, content rating, upload AAB
   (`docs/handoff/04-rilis-play/`).
