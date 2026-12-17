# Push / PR v0.2.1 — TTS + UI Jejak Petualangan

Varian **02** sudah dipilih dan diterapkan ke Jetpack Compose. Patch berisi 2 commit berurutan: TTS v0.2.1 (`867c36a`) lalu UI (`769de65`). Keduanya baru ada di clone Arena; remote GitHub belum berubah. Arena tidak memiliki kredensial tulis.

## Terapkan di clone `main @ 2e19b9b`

```bash
PAKET=/path/ke/paket-lanjutan-qurananak
cd /path/ke/QuranAnak
git fetch origin && git checkout main && git pull --ff-only
git log --oneline -1   # pastikan basis = 2e19b9b; jika main maju, jangan paksa patch

git checkout -b v0.2.1-ui-jejak
git am "$PAKET/06-rencana-pengembangan/patch-v0.2.1/0001-fix-tts-v0.2.1-queries-TTS_SERVICE-TtsHelper-v2-stat.patch"
git am "$PAKET/06-rencana-pengembangan/patch-v0.2.1-ui-jejak/0001-feat-ui-apply-selected-Jejak-Petualangan-design.patch"

./gradlew testDebugUnitTest assembleDebug
git log --oneline -2
```

Expected: 2 commit baru di atas `2e19b9b`; 16/16 unit test lulus; APK debug v0.2.1 dibangun. Bila sudah memakai clone Arena pada branch `v0.2.1-ui-jejak @ 769de65`, **jangan terapkan patch ulang**.

## Push dan PR

```bash
git push -u origin v0.2.1-ui-jejak
gh pr create --title "v0.2.1 — TTS + UI Jejak Petualangan" --body-file - <<'EOF'
## Ringkasan
Audit G0 menemukan D1 (missing TTS_SERVICE query) dan D13 (fallback diam-diam ke locale non-Arab). Patch TTS memperbaiki deteksi voice dan penanganan status TTS. UI mengikuti pilihan user: varian 02 — Jejak Petualangan.

## Perubahan UI
- Palet hutan/sage/pasir; beranda dengan progres, misi kecil, jejak Dengar → Tiru → Pahami, kartu belajar ringkas.
- Peta surah dengan progress/status terbuka-terkunci; alur dan gerbang Area Orang Tua tetap ada.
- Layar Dengar & Tiru mendapat kartu langkah; perilaku TTS/rekaman tidak diubah.

## Verifikasi sandbox
- `testDebugUnitTest`: 16/16 (ContentTest 7 + TtsVoicePolicyTest 9).
- `testDebugUnitTest` + `assembleDebug`: BUILD SUCCESSFUL; APK debug UI jejak 11.008.643 B, SHA-256 `49577bbb37b32a53ec6e5325b82460149cd13a92ca5e458f1b14e990e21f017c`.
- `aapt2`: `versionCode 3`, `versionName 0.2.1-debug`, `targetSdk 36`, `<queries> TTS_SERVICE` ada, `allowBackup=false`.
- Kartu Dengar & Tiru memakai nama surah aktif; tidak lagi menampilkan “Al-Fatihah” untuk surah lain.
- Tidak termasuk APK release unsigned. Uji perangkat nyata G2 masih BELUM; audio qari dan telaah guru/ustaz masih menunggu.

## Setelah merge
Build AAB/APK release bertanda tangan di VPS yang menyimpan keystore. APK sandbox unsigned tidak untuk Play. Jalankan checklist G2 sebelum menandai runtime lulus.
EOF
```

GitHub Actions berjalan otomatis pada Pull Request: `testDebugUnitTest` → `assembleDebug` → upload artifact `qurananak-debug-apk`. Tunggu CI hijau.

## Setelah PR/merge

1. Pada VPS yang memiliki `key.properties`/keystore: `VERSION_NAME=0.2.1 VERSION_CODE=3 bash scripts/release-v0.2.0.sh`.
2. Catat AAB/APK dan SHA-256 di `docs/BUILD-STATUS.md`.
3. Uji APK terbaru di HP nyata: `03-uji-perangkat/01-checklist-runtime.md` + laporan `03-uji-perangkat/02-template-bukti-laporan-v0.2.1.md`.
4. Play Console upload belum terkonfirmasi. Lisensi terjemahan juga masih perlu keputusan.

Bukti komit, hasil build, dan XML test lokal: `06-rencana-pengembangan/patch-v0.2.1-ui-jejak/`.
