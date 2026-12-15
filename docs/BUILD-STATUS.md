# Build Status — QuranAnak

Terakhir diverifikasi: 2026-12-14 (VPS cloudbaik, JDK 21 lokal)

## Hasil build lokal

- Perintah: `./gradlew testDebugUnitTest assembleDebug` → **BUILD SUCCESSFUL** (3m 40s)
- Unit test: `ContentTest` **4/4 lulus** (28 huruf unik, jumlah ayat 7+4,
  setiap potongan ayat adalah substring ayatnya, logika sembunyi-kata)
- APK debug: `artifacts/QuranAnak-0.1.0-debug.apk`
  - Ukuran: 8.009.552 byte
  - SHA-256: `d09ae1d41616820642d4e3aac4b1ccd0f63303a9baa4a833af3de73420969b80`
  - Badging (aapt): package `id.niumination.qurananak.debug`, versionCode 1,
    versionName `0.1.0-debug`, minSdk 24, targetSdk 34, label `QuranAnak`
  - Permission: hanya permission internal otomatis AndroidX
    (`DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`) — **tanpa INTERNET, tanpa iklan**
- `artifacts/*.apk` di-gitignore; APK adalah artefak disk, bukan isi repo.

## CI

- `.github/workflows/android.yml`: unit test + `assembleDebug` + upload artifact
  (JDK 17). **Run GitHub pertama GAGAL** di langkah `android-actions/setup-android@v3`
  pada image runner `ubuntu-26.04` (`sdkmanager` exit 1, paket `tools` sudah tidak
  ada di SDK repo). Diperbaiki 2026-12-15: action pihak ketiga diganti instal SDK
  langsung dari SDK bawaan runner (`sdkmanager --licenses` + `platforms;android-34`
  + `build-tools;34.0.0` + `platform-tools`).
- **Run `49609362285` (commit `cad2c9a`) HIJAU**: Install Android SDK packages ✓,
  Unit tests ✓, Assemble debug APK ✓, Upload APK ✓.
- Anotasi non-fatal: Node.js 20 deprecated pada actions versi lama; `setup-java@v4`
  deprecated (sarankan v5). Tidak memblokir build.

## Runtime

- **Belum terverifikasi di perangkat/emulator.** Tidak ada klaim runtime di
  dokumen ini. Langkah verifikasi berikutnya: install APK debug di HP Android
  (atau emulator), dengarkan TTS Arab setiap modul, dan catat di file ini.
- Kualitas TTS Arab sangat bergantung mesin TTS perangkat. Contoh bacaan
  manusia (qari terkurasi) adalah fase berikutnya — lihat
  `IDE-QURAN-ANAK.md` dan spec fondasi.

## Yang wajib sebelum rilis publik

1. Pemeriksaan makna anak oleh guru/ustaz yang ahli.
2. Proofreading teks mushaf huruf demi huruf terhadap mushaf cetak.
3. Rekaman audio contoh manusia per ayat, atau label jujur yang setara.
4. Signing release + Play Billing (langganan pembelajaran) bila dimonetisasi.
