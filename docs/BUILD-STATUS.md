# Build Status — QuranAnak

Terakhir diverifikasi: 2026-12-15 (VPS cloudbaik, JDK 21 lokal) — v0.2.0

## Hasil build lokal v0.2.0

- Perintah: `./gradlew testDebugUnitTest assembleDebug` → **BUILD SUCCESSFUL**
- Unit test: `ContentTest` **7/7 lulus** (28 huruf unik, 11 surah = Al-Fatihah +
  Juz 30 (10 surah), total 55 ayat, urutan mushaf An-Nas → Al-Fil terjaga,
  Al-Ikhlas tidak diduplikasi, setiap potongan ayat substring ayatnya,
  kunci jawaban kuis valid, cakupan kuis ≥ 60%, logika sembunyi-kata)
- APK debug: `artifacts/QuranAnak-0.2.0-debug.apk`
  - Ukuran: 10.738.063 byte
  - SHA-256: `20f278bf3e4644c260e72c1b648b0b51c99fc8dbaedda60b4c64cc3dd7889e01`
  - Badging (aapt): package `id.niumination.qurananak.debug`, versionCode 2,
    versionName `0.2.0-debug`, minSdk 24, targetSdk 34, label `QuranAnak`
  - Permission: `RECORD_AUDIO` (rekaman suara anak, lokal, F4),
    `INTERNET` + `ACCESS_NETWORK_STATE` (unduh audio qari on-demand bila
    `AUDIO_BASE_URL` diisi; tanpa itu aplikasi offline), serta permission
    internal AndroidX. **Tanpa iklan, tanpa akses lokasi/kontak.**
- Dependensi baru v0.2: Media3 ExoPlayer 1.4.1 (pemutar qari + repeat),
  Room 2.6.1 + kapt (setoran, log menit harian, lencana),
  kotlinx-coroutines-android 1.8.1, lifecycle-runtime-ktx 2.8.2.
- `artifacts/*.apk` di-gitignore; APK adalah artefak disk, bukan isi repo.

## Hasil build lokal v0.1.0 (arsip)

- `./gradlew testDebugUnitTest assembleDebug` → BUILD SUCCESSFUL (3m 40s);
  unit test 4/4; APK 8.009.552 byte, SHA-256
  `d09ae1d41616820642d4e3aac4b1ccd0f63303a9baa4a833af3de73420969b80`;
  hanya permission internal AndroidX (tanpa INTERNET).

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
- CI untuk commit v0.2.0: lihat riwayat run setelah push (dokumen ini diperbarui
  setelah run hijau/merah teramati).

## Runtime

- **Belum terverifikasi di perangkat/emulator.** Tidak ada klaim runtime di
  dokumen ini. Langkah verifikasi berikutnya: install APK debug di HP Android
  (atau emulator), uji setiap modul (huruf, kata, dengar-tiru, hafalan, makna,
  gerbang & dasbor orang tua, batas waktu layar, rekam suara), dengarkan TTS
  Arab, dan catat di file ini.
- Kualitas TTS Arab sangat bergantung mesin TTS perangkat. Contoh bacaan
  manusia (qari terkurasi) belum ada di build ini — lihat
  `docs/F1-AUDIO-QARI.md` untuk syarat lengkapnya.

## Yang wajib sebelum rilis publik

1. Pemeriksaan makna anak oleh guru/ustaz yang ahli (lihat
   `docs/CONTENT-REVIEW-CHECKLIST.md`).
2. Proofreading teks mushaf huruf demi huruf terhadap mushaf cetak.
3. Rekaman audio qari berlisensi per ayat (lihat `docs/F1-AUDIO-QARI.md`),
   atau label jujur yang setara.
4. Uji di perangkat nyata + usability test anak/orang tua.
5. Signing release + Play Billing (langganan pembelajaran) bila dimonetisasi;
   semua pembelian di balik parental gate (lihat `docs/PLAY-STORE-LISTING.md`).
