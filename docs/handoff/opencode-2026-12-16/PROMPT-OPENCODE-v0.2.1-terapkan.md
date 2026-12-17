# PROMPT SIAP TEMPEL — terapkan patch v0.2.1 (TTS) + build rilis

**Untuk opencode di VPS/mesin lokal** (root repo `QuranAnak`, `main` @ `2e19b9b`).
Audit G0 **sudah selesai** di Arena (atas kode nyata yang di-clone dari repo publik);
patch v0.2.1 **sudah terkompilasi & 16/16 unit test lulus** di sandbox.

Ganti `PAKET=` sesuai lokasi paket handoff ini (folder yang memuat `06-rencana-pengembangan/`).

---

```
Kamu melanjutkan QuranAnak setelah commit 2e19b9b (main, repo publik). Paket rujukan: PAKET=/path/ke/paket-lanjutan-qurananak-v0.2.0

KONTEKS (sudah diverifikasi di Arena, jangan diaudit ulang):
- Audit G0 selesai: $PAKET/06-rencana-pengembangan/G0-AUDIT-TTS-HASIL.md
  * D1 BUG TERKONFIRMASI: app/src/main/AndroidManifest.xml (2e19b9b) TIDAK punya <queries>/TTS_SERVICE.
  * D13 BUG: tanpa voice Arab, speakArabic() tetap memanggil tts.speak(...) dengan locale terakhir (sering id-ID) → pelafalan Indonesia.
  * D6, D7, D8, D10 juga BUG; D3, D5, D9, D11 sebagian; D4, D12 OK.
- Patch v0.2.1 ada di $PAKET/06-rencana-pengembangan/patch-v0.2.1/:
  apply-v0.2.1.patch (11 file, +491/−79) + files/ (isi final) + bukti/ (XML test, log Gradle).
- Patch sudah diuji di sandbox: compileDebugKotlin OK, testDebugUnitTest 16/16 lulus (ContentTest 7 + TtsVoicePolicyTest 9), assembleDebug OK (APK debug v0.2.1-debug, sha256 f77464c6…6cb2f), aapt2: <queries> TTS_SERVICE ADA, allowBackup=false.

KERJAKAN (urut):
1. Pastikan bersih & di 2e19b9b:  git status --short ; git log --oneline -3
   (Kalau HEAD sudah maju: JANGAN git apply — salin file dari patch-v0.2.1/files/ ke path yang sama; lihat README patch.)
2. git checkout -b v0.2.1-tts
   git apply --check $PAKET/06-rencana-pengembangan/patch-v0.2.1/apply-v0.2.1.patch && git apply $PAKET/06-rencana-pengembangan/patch-v0.2.1/apply-v0.2.1.patch
3. ./gradlew testDebugUnitTest assembleDebug assembleRelease bundleRelease
   → harus hijau; test harus 16 (7 ContentTest + 9 TtsVoicePolicyTest).
   Kalau ada yang gagal: laporkan pesan error persisnya, jangan "memperbaiki" dengan menghapus test.
4. Verifikasi:
   - grep -n -A3 TTS_SERVICE app/src/main/AndroidManifest.xml
   - aapt dump badging app/build/outputs/apk/release/app-release.apk | head -2   → harus versionCode 3, versionName 0.2.1
   - aapt dump xmltree app/build/outputs/apk/release/app-release.apk --file AndroidManifest.xml | grep -A3 -i queries → TTS_SERVICE harus ada
5. VERSION_NAME=0.2.1 VERSION_CODE=3 bash scripts/release-v0.2.0.sh   → artifacts/QuranAnak-0.2.1-release.{apk,aab} + SHA256SUMS-0.2.1.txt
6. git add -A && git commit -m "fix(tts): v0.2.1 — <queries> TTS_SERVICE, TtsHelper v2, TtsVoicePolicy + 9 test, allowBackup=false" && git push -u origin v0.2.1-tts
   (atau langsung ke main bila kamu yang memutuskan; buat PR bila ingin CI memeriksa dulu)
7. Laporkan: git log --oneline -3, hasil test (angka), SHA-256 penuh AAB+APK dari SHA256SUMS-0.2.1.txt, dan status CI.

JANGAN (haram di tahap ini):
- Jangan ubah teks ayat/terjemahan; jangan isi AUDIO_BASE_URL (tetap "").
- Jangan tambah izin/dependensi/analytics/iklan; jangan nyalakan minify/R8.
- Jangan hapus/perlemah label "Sumber suara: TTS perangkat".
- Jangan commit keystore/key.properties; jangan hapus test agar build hijau.
- Jangan ubah angka versionCode (tetap 3) atau versionName (0.2.1) — 0.2.0 belum pernah ke Play.
```

---

## Setelah itu (manusia)

1. Kirim `artifacts/QuranAnak-0.2.1-release.apk` (atau debug) ke **infinix-gt-30-pro** via Taildrop →
   jalankan `03-uji-perangkat/01-checklist-runtime.md` **bagian K–N** (TTS, label sumber, audio qari, Android 11+).
2. Bila test tidak bisa dijalankan di perangkat dengan data suara Arab (HP belum punya), pasang dulu via
   Settings → Accessibility → Text-to-speech → data suara Arab, LALU buka app lagi (refresh otomatis — D6).
3. Play Console → Internal testing → upload `QuranAnak-0.2.1-release.aab` → isi App content (Data Safety,
   content rating, privacy policy `https://qurananak-privasi.vercel.app/kebijakan-privasi/`).
