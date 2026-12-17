# Patch UI varian 02 — Jejak Petualangan

**Dipilih user:** varian 02 pada prototipe `07-prototipe-frontend/index.html`.  
**Basis:** commit TTS `867c36a` (`v0.2.1-tts`).  
**Commit lokal UI:** `769de65` (`feat(ui): apply selected Jejak Petualangan design`) di branch `v0.2.1-ui-jejak`; belum di-push.

## Perubahan Compose

- Tema aplikasi menjadi hutan/sage/pasir (forest green, sage, aksen emas lembut).
- Beranda menonjolkan progres, misi kecil dengar ayat, jejak Dengar → Tiru → Pahami, kartu belajar ringkas, peta surah, dan pintu Area Orang Tua.
- Peta surah memakai kartu bernomor dengan progress tiap surah dan status terbuka/terkunci/selesai; copy menghindari klaim “Al-Fatihah bagian Juz 30”.
- Layar Dengar & Tiru mendapat kartu langkah misi tanpa mengubah state/audio/rekam yang sudah ada. Nama surah di kartu sekarang mengambil surah yang aktif (tidak lagi hard-coded “Al-Fatihah” saat pengguna memilih surah lain).
- Label TTS, dialog kegagalan, gerbang orang tua, penyimpanan, dan flow belajar v0.2.1 dipertahankan. Tidak menambah akun, iklan, analytics, atau dependency.

## Bukti sandbox

- `testDebugUnitTest` + `assembleDebug` — **BUILD SUCCESSFUL in 2m 11s**; ContentTest 7/7 + TtsVoicePolicyTest 9/9 = **16/16 lulus**.
- APK: `artifacts/QuranAnak-0.2.1-ui-jejak-debug-sandbox.apk`, 11.008.643 B, SHA-256 `49577bbb37b32a53ec6e5325b82460149cd13a92ca5e458f1b14e990e21f017c`.
- `aapt2`: package `id.niumination.qurananak.debug`; versionCode 3; versionName `0.2.1-debug`; minSdk 24; targetSdk 36; `<queries> TTS_SERVICE` ada; `allowBackup=false`.
- Kedua patch `git am` berhasil diterapkan pada worktree segar berbasis `2e19b9b`; detail dan log build lengkap serta XML test terakhir ada di `bukti/`.
- Ini APK debug untuk G2, **bukan** bukti uji runtime perangkat. Belum menjalankan `bundleRelease`/signing untuk desain ini; AAB rilis harus dibangun di VPS.

## Menerapkan patch

Patch UI ditumpuk di atas patch TTS v0.2.1. Dari clone repo `main @ 2e19b9b`:

```bash
PAKET=/path/ke/paket-lanjutan-qurananak
git checkout main && git pull --ff-only
git checkout -b v0.2.1-tts
git am "$PAKET/06-rencana-pengembangan/patch-v0.2.1/0001-fix-tts-v0.2.1-queries-TTS_SERVICE-TtsHelper-v2-stat.patch"
# hasilnya harus commit 867c36a (atau commit am baru bila author berbeda)
git checkout -b v0.2.1-ui-jejak
git am "$PAKET/06-rencana-pengembangan/patch-v0.2.1-ui-jejak/0001-feat-ui-apply-selected-Jejak-Petualangan-design.patch"
./gradlew testDebugUnitTest assembleDebug
```

Bila memakai klon Arena yang sudah memuat `769de65`, jangan terapkan patch lagi. Setelah PR/merge ke repo utama, jalankan CI dan build AAB bertanda tangan di VPS; lalu uji APK di HP dengan checklist G2 dan formulir `03-uji-perangkat/02-template-bukti-laporan-v0.2.1.md`.
