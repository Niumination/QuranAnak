# LANGKAH PUSH / PR v0.2.1 — dari patch yang sudah teruji

Patch TTS v0.2.1 sudah **terkompilasi, 16/16 unit test lulus, APK debug terbangun** di sandbox
Arena (lihat `06-rencana-pengembangan/G0-AUDIT-TTS-HASIL.md` §6). Belum di-push karena Arena tidak
punya kredensial GitHub. Dokumen ini langkahnya — dari mana saja (VPS, laptop, opencode).

## 0. Prasyarat

- Akses repo `github.com/Niumination/QuranAnak` (publik untuk baca; **tulis** butuh login
  pemilik/kontributor — `gh auth login` atau SSH key/`git credential`).
- Isi paket sudah ada di mesin: `06-rencana-pengembangan/patch-v0.2.1/` (mis. `PAKET=~/qurananak-handoff`).

## 1. Cara tercepat (branch + PR, disarankan)

```bash
cd /path/ke/QuranAnak
git fetch origin && git checkout main && git pull --ff-only
# harus di 2e19b9b (kalau main sudah maju, lihat §4)
git log --oneline -1

git checkout -b v0.2.1-tts
git apply --check "$PAKET/06-rencana-pengembangan/patch-v0.2.1/apply-v0.2.1.patch"   # harus diam = OK
git apply "$PAKET/06-rencana-pengembangan/patch-v0.2.1/apply-v0.2.1.patch"
git status --short          # 11 file (2 baru: TtsVoicePolicy.kt, TtsVoicePolicyTest.kt)

# Opsi commit identik dengan klon Arena (author "Arena patch", message lengkap):
#   git am "$PAKET/06-rencana-pengembangan/patch-v0.2.1/0001-fix-tts-v0.2.1-"*.patch
# …atau commit sendiri:
git add -A
git commit -m "fix(tts): v0.2.1 — <queries> TTS_SERVICE, TtsHelper v2, TtsVoicePolicy + 9 test, allowBackup=false (versionCode 3)"
git push -u origin v0.2.1-tts
gh pr create --title "v0.2.1 — perbaikan TTS (audit G0)" --body-file - <<'EOF'
Audit G0 (kode nyata 2e19b9b): D1 BUG — tidak ada <queries> TTS_SERVICE; D13 BUG — fallback diam-diam ke locale terakhir (id-ID); D6/D7/D8/D10 BUG; D3/D5/D9/D11 sebagian.
Patch: <queries>, TtsHelper v2 (state machine, antrean onInit, UtteranceProgressListener, refresh onResume, tanpa fallback, networkOnly, openTtsSettings), TtsVoicePolicy + TtsVoicePolicyTest (9), allowBackup=false, version 0.2.1/3.
Bukti sandbox: compileDebugKotlin/ReleaseKotlin OK; testDebugUnitTest 16/16 (7+9); assembleDebug OK — APK debug v0.2.1-debug sha256 f77464c6…6cb2f; aapt2: <queries> ADA, allowBackup=false.
Detail: docs/handoff/06-rencana-pengembangan/G0-AUDIT-TTS-HASIL.md (bila disalin) / paket 06-rencana-pengembangan/.
EOF
```

**Atau langsung ke main** (kalau kamu pemilik dan tidak mau PR — CI tetap jalan di push ke main):

```bash
git checkout main && git merge --ff-only v0.2.1-tts 2>/dev/null || git merge --no-ff v0.2.1-tts
git push origin main
```

## 2. CI otomatis (`.github/workflows/android.yml`)

- Trigger: `push` ke `main`, semua `pull_request`, `workflow_dispatch`.
- Yang dijalankan: `./gradlew testDebugUnitTest` (harus 16 test: 7 ContentTest + 9 TtsVoicePolicyTest),
  `./gradlew assembleDebug`, upload artifact `qurananak-debug-apk`.
- Cek: tab **Actions** → run baru → harus hijau. Ini verifikasi independen (runner GitHub, JDK 17 + SDK 36).

## 3. Build rilis v0.2.1 (di VPS yang ada keystore)

```bash
cd /path/ke/QuranAnak && git pull
VERSION_NAME=0.2.1 VERSION_CODE=3 bash scripts/release-v0.2.0.sh
# → artifacts/QuranAnak-0.2.1-release.aab + .apk + SHA256SUMS-0.2.1.txt
# catat SHA-256 PENUH ke docs/BUILD-STATUS.md (ganti bagian v0.2.0 → tambah seksi v0.2.1)
```

Lalu (bila suka): `git tag v0.2.1 && git push origin v0.2.1`.

## 4. Kalau `git apply` gagal

Artinya `main` sudah maju atau baris konteks berubah. Jangan paksa — salin file:
`patch-v0.2.1/files/` →
- `AndroidManifest.xml` → `app/src/main/AndroidManifest.xml`
- `audio/TtsHelper.kt`, `audio/TtsVoicePolicy.kt` → `app/src/main/java/id/niumination/qurananak/audio/`
- `ui/QuranAnakApp.kt`, `ui/LearningScreens.kt` → `app/src/main/java/id/niumination/qurananak/ui/`
- `test/TtsVoicePolicyTest.kt` → `app/src/test/java/id/niumination/qurananak/audio/`
- `build.gradle.kts` → `app/build.gradle.kts`

Lalu `./gradlew testDebugUnitTest assembleDebug` dan perbaiki setiap error yang muncul: kemungkinan
hanya di `QuranAnakApp.kt`/`LearningScreens.kt` (baris sekitar layar Dengar & Tiru + dasbor ortu).

## 5. Setelah push

1. CI hijau (Actions).
2. VPS: build rilis (§3) → `artifacts/`.
3. HP: Taildrop `QuranAnak-0.2.1-release.apk` (± debug) ke **infinix-gt-30-pro** →
   jalankan `03-uji-perangkat/01-checklist-runtime.md` bagian **K, L, N** → isi
   `03-uji-perangkat/02-template-bukti-laporan-v0.2.1.md` → salin verdict ke `docs/BUILD-STATUS.md`.
4. Play Console → Internal testing → upload AAB v0.2.1 → isi App content (privasi URL
   `https://qurananak-privasi.vercel.app/kebijakan-privasi/`, Data Safety, rating).
5. Pertanyaan yang masih menggantung: **lisensi 55 terjemahan** (README repo menyebut "terjemahan
   Kemenag RI") — putuskan sebelum produksi.
