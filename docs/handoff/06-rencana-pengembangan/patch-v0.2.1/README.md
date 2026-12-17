# Patch v0.2.1 — perbaikan TTS (G1) atas `2e19b9b`

**Dibuat dari clone nyata repo publik** (`Niumination/QuranAnak` @ `2e19b9b`), bukan dari dugaan.
Semua perubahan sudah diterapkan di clone `/home/user/qa-upstream` (working tree, belum commit) —
diff: `apply-v0.2.1.patch`. Salinan file lengkap hasil akhir: `files/`.

## Isi patch (ringkas)

| File | Apa yang diubah | Item audit |
|---|---|---|
| `app/src/main/AndroidManifest.xml` | tambah `<queries><intent><action android:name="android.intent.action.TTS_SERVICE"/></intent></queries>`; `allowBackup="false"` + `fullBackupContent="false"` | **D1**, D2, X5 |
| `…/audio/TtsHelper.kt` | ditulis ulang — state machine (`INITIALIZING/READY_AR/READY_NO_ARABIC_VOICE/ERROR/SHUTDOWN`), antrean sebelum `onInit` SUCCESS, `UtteranceProgressListener` → main thread, `refresh()`, `shutdown()` selalu, urutan voice→rate, **tidak ada fallback diam-diam**, `networkOnly`, `openTtsSettings()`, `Status`/`Listener`/`currentStatus()`/`arabicNetworkOnly()`. API publik lama tetap: `speakArabic`, `speakIndonesian`, `speakLetter`, `stop`, `shutdown`, `arabicVoiceAvailable`, `arabicVoiceName`, `arabicMissingData` | **D3–D11, D13** |
| `…/audio/TtsVoicePolicy.kt` | **baru** — logika murni `policy()` (D5) + `pickIndex()` (D3); dipakai `TtsHelper.evaluateArabicVoice()` | D3, D5 |
| `…/ui/QuranAnakApp.kt` | `LifecycleEventObserver(ON_RESUME) → tts.refresh()`; listener → `progressVersion++`; dialog "Suara Arab belum siap" + tombol "Buka pengaturan TTS"; kartu status audio di dasbor orang tua memakai `currentStatus()`/`arabicNetworkOnly()` | D6, D8, D10, D13 |
| `…/ui/LearningScreens.kt` | peringatan Dengar & Tiru: pesan "hanya online" vs "belum terpasang"; tombol → `tts.openTtsSettings(context)` | D10, D13 |
| `app/build.gradle.kts` | `versionCode 2 → 3`, `versionName "0.2.0" → "0.2.1"` | K1 |
| `app/src/test/…/audio/TtsVoicePolicyTest.kt` | **baru** — 9 unit test JVM murni | — |
| `README.md` | `targetSdk 34 → 36` | X1 |
| `scripts/release-v0.2.0.sh` | disalin dari paket (env-overridable `VERSION_NAME`/`VERSION_CODE`) | X4 |
| `docs/handoff/04-rilis-play/privacy-site/kebijakan-privasi/index.html` | disamakan dengan versi LIVE (§4a TTS; sha `b4109495…12f78`) | X3 |
| `docs/TESTING-ON-DEVICE.md` | SHA debug disamakan dengan `BUILD-STATUS.md` (`ff0048…e353`) | X2 |

## Cara menerapkan di repo (mesin opencode / VPS)

**Opsi A — pakai git (disarankan, dari mana saja):**

```bash
cd /path/ke/QuranAnak
git checkout -b v0.2.1-tts
git apply --check /path/ke/patch-v0.2.1/apply-v0.2.1.patch   # uji dulu
git apply /path/ke/patch-v0.2.1/apply-v0.2.1.patch
git status
./gradlew testDebugUnitTest assembleRelease bundleRelease
```

Alternatif: `git am 0001-fix-tts-v0.2.1-*.patch` (patch sudah berbentuk commit `867c36a`,
author “Arena patch”; ubah author dengan `git commit --amend --reset-author` bila perlu).
Sudah diuji: `git apply --check` **OK pada clone segar `2e19b9b`**.

Atau **salin file saja** dari `files/` ke path yang sama di repo:
`AndroidManifest.xml` → `app/src/main/`, `audio/*` → `app/src/main/java/id/niumination/qurananak/audio/`,
`ui/*` → `…/ui/`, `test/*` → `app/src/test/java/id/niumination/qurananak/audio/`, `build.gradle.kts` → `app/`.

**Opsi B — tanya opencode** (prompt siap tempel, sudah memuat hasil audit): lihat
`opencode/PROMPT-OPENCODE-G0-G1.md` bagian **v0.2.1**.

## Status verifikasi patch (di sandbox Arena, 16 Des 2026)

- `:app:compileDebugKotlin` → **SUKSES** (2 warning deprecated `Locale(String,String)` = kode lama)
- `:app:testDebugUnitTest` → **BUILD SUCCESSFUL in 48s** · **16/16 test lulus**
  (ContentTest 7/7 lama + TtsVoicePolicyTest 9/9 baru)
- `assembleDebug` → **BUILD SUCCESSFUL in 27s** → APK debug **v0.2.1-debug** (versionCode 3)
  10.749.026 B, sha256 `f77464c69923b4c0f61a3f42a057813cf882d7ffd0337bd003f978bf5e86cb2f`;
  disalin ke `artifacts/QuranAnak-0.2.1-debug-sandbox.apk`
- `assembleRelease` → **BUILD SUCCESSFUL in 1m 09s** → APK release **UNSIGNED** (tanpa keystore)
  8.037.879 B, sha256 `1e86ecf85dd9dc73ee6974f3c8b8c0842c567c1f380adac77cdac94db8af90e8`;
  disalin ke `artifacts/QuranAnak-0.2.1-release-UNSIGNED-sandbox.apk`.
  `aapt2`: versionCode 3, versionName 0.2.1, targetSdk 36, minSdk 24, izin = RECORD_AUDIO + INTERNET + ACCESS_NETWORK_STATE,
  `<queries> TTS_SERVICE` **ADA**, `allowBackup=false`. **`apksigner verify` → DOES NOT VERIFY (unsigned)** —
  **jangan diunggah ke Play**; sign di VPS via `scripts/release-v0.2.0.sh`.
- `bundleRelease` (AAB) → **belum** di sandbox (sama: butuh keystore VPS)
- Uji perangkat → **belum** (G2, manusia) — template: `03-uji-perangkat/02-template-bukti-laporan-v0.2.1.md`
- Bukti mentah: `bukti/` (XML test, log Gradle run 3/5/7/8/9)

## Setelah patch masuk dan build hijau

```bash
VERSION_NAME=0.2.1 VERSION_CODE=3 bash scripts/release-v0.2.0.sh
# lalu kirim APK ke HP dan jalankan 03-uji-perangkat/01-checklist-runtime.md bagian K–N
```

**Yang belum boleh dianggap selesai sebelum uji HP:** patch ini *mengubah perilaku* — tanpa data suara
Arab, tombol "Dengar Ayat Lengkap" sekarang **tidak bersuara** dan menampilkan dialog. Itu memang
disengaja (lebih baik daripada pelafalan Indonesia yang salah), tetapi wajib dikonfirmasi di
infinix-gt-30-pro lewat checklist K.

## Catatan API

- `arabicMissingData()` **dipertahankan** demi kompatibilitas API, tetapi di v0.2.1 tidak lagi
  di-set (kini selalu `false`); fungsinya digantikan `currentStatus().state == READY_NO_ARABIC_VOICE`
  dan `arabicNetworkOnly()`. Tidak ada pemanggil di UI (dicek: grep = 0).
- Semua method publik lama tetap ada: `speakArabic`, `speakIndonesian`, `speakLetter`, `stop`,
  `shutdown`, `arabicVoiceAvailable`, `arabicVoiceName`.

## Kalau ada konflik

Patch ditulis persis di atas `2e19b9b`. Bila `main` sudah bergerak, pakai `files/` (salin langsung)
lebih aman daripada `git apply` — lihat juga `G0-AUDIT-TTS-HASIL.md` §5–§6.
