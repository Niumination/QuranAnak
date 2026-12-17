# G0 — HASIL AUDIT TTS atas kode nyata `2e19b9b` (repo publik, 16 Des 2026)

**Status: TERISI — audit selesai dari kode yang di-clone langsung dari `github.com/Niumination/QuranAnak`**
(`main` @ `2e19b9b5ba796280864bbbd0571151973344a673`, tag `v0.2.0`, clone penuh 91 file di `/home/user/qa-upstream`).

> Dokumen ini adalah hasil pengisian `G0-AUDIT-TTS-template.md`. Semua status di bawah berbasis
> **kode yang ada di repo**, dengan bukti `file:baris`. Tidak ada kode yang diubah untuk audit ini
> (patch v0.2.1 ditulis terpisah — lihat §5).

---

## 1. Ringkasan keputusan

| Pertanyaan | Jawaban |
|---|---|
| Apakah dugaan utama (D1) benar? | **YA — terkonfirmasi BUG.** `AndroidManifest.xml` tidak punya `<queries>` / `TTS_SERVICE` sama sekali. Di Android 11+ (targetSdk 36) ini memblokir binding ke layanan TTS → `onInit` tidak terpanggil / suara Arab tidak terdeteksi. Ini penjelasan terkuat gejala "pelafalan Indonesia" di HP baru. |
| Berapa item BUG dari D1–D13? | **6 BUG penuh** (D1, D6, D7, D8, D9, D10, D13 — lihat tabel), **3 sebagian** (D3, D5, D11), **1 OK** (D4 sebagian besar OK karena `tts.voice = it` ada; D12 OK). |
| Apakah "pelafalan Indonesia" bisa terjadi tanpa bug manifest? | YA — **D13**: bila `arabicVoice == null`, `speakArabic()` tetap memanggil `tts.speak(...)` dengan locale terakhir (sering `id-ID` setelah `speakLetter`) → teks Arab dibaca dengan aturan Indonesia, tanpa peringatan. |
| Perbaikan tercepat | Pasang `<queries>` (D1) + jangan `speak` bila tidak ada voice Arab (D13) → dua perubahan kecil, dampak terbesar. Selebihnya hardening (D6–D10). |
| Apakah ada bug lain di luar TTS? | Ya, kecil: README `targetSdk 34` (basi), SHA debug di `TESTING-ON-DEVICE.md` ≠ `BUILD-STATUS.md`, salinan privacy-site di `docs/handoff` belum memuat §4a TTS, `allowBackup=true` untuk data anak. Semua dibereskan di patch v0.2.1. |
| Patch v0.2.1 siap? | **YA — sudah terkompilasi & lolos 16/16 unit test di sandbox.** Ada di clone `/home/user/qa-upstream` (working tree, belum commit) + `06-rencana-pengembangan/patch-v0.2.1/` (diff + file lengkap). Rincian: §5–§6. |

---

## 2. Tabel audit D1–D13 (terisi, bukti file:baris)

Semua path relatif terhadap root repo. `TH` = `app/src/main/java/id/niumination/qurananak/audio/TtsHelper.kt` (100 baris di `2e19b9b`). `MF` = `app/src/main/AndroidManifest.xml` (30 baris).
`LS` = `app/src/main/java/id/niumination/qurananak/ui/LearningScreens.kt`. `QA` = `app/src/main/java/id/niumination/qurananak/ui/QuranAnakApp.kt`.

| Item | Status | Bukti (file:baris) | Tindakan minimal (dilakukan di patch v0.2.1) |
|---|---|---|---|
| **D1** Manifest punya `<queries><intent><action …TTS_SERVICE/></intent></queries>`? | **BUG** | `MF:1-30` — grep `queries` = 0 hasil; tidak ada `TTS_SERVICE`. `<application>` langsung di `MF:13`. | Tambah blok `<queries>` sebagai anak `<manifest>` (lihat `referensi-g1/AndroidManifest-snippet.xml`). **Sudah dipasang** di patch. |
| **D2** `<queries>` tidak dibatasi ke package Google? | **N.A. → ikut D1** | Tidak ada `<queries>` sama sekali (jadi tidak ada pembatasan package). | Saat menambah, pakai `<intent>` (bukan `<package>`) → semua mesin TTS. **Sudah**. |
| **D3** Kandidat locale `ar-SA → ar-EG → ar-XA → Arab lain`? | **SEBAGIAN** | `TH:41-44`: filter `locale.language=="ar" && !isNetworkConnectionRequired`, lalu `ar-SA` → `ar-EG` → `firstOrNull()` (Arab lain). `ar-XA` tidak eksplisit tetapi tertampung oleh fallback "Arab lain" — **urutan ar-XA setelah ar-EG tidak dijamin** (kalau ada `ar-MA` & `ar-XA` kualitas sama, `firstOrNull()` mengikuti urutan `getVoices()`). | Eksplisitkan `ar-XA` di urutan ke-3 + urut kualitas. **Sudah** (`TtsVoicePolicy.CANDIDATE_TAGS`). |
| **D4** Pakai `getVoices()` + `setVoice()` (bukan hanya `setLanguage`)? | **OK (dengan catatan)** | `TH:40` `tts.voices`; `TH:45` `tts.voice = it`; `TH:68` `tts.voice = voice` tiap `speakArabic`; `TH:82` `tts.voice = it` tiap `speakLetter`. | Dipertahankan; ditambah `setLanguage(v.locale)` sebelum `setVoice` (D11). |
| **D5** Voice `isNetworkConnectionRequired` dihindari? | **SEBAGIAN** | `TH:41`: voice ber-jaringan **dibuang seluruhnya**. Akibat: perangkat yang hanya punya voice Arab online dianggap **tidak punya suara Arab** → tombol "Pasang Suara Arab" muncul padahal voice ada (online). | Kebijakan dibuat eksplisit: **hanya offline yang dipakai** (keputusan privasi — tidak kirim teks ke TTS online); bedakan pesan "hanya online" vs "tidak ada sama sekali". **Sudah** (`networkOnly`, `arabicNetworkOnly()`). |
| **D6** Ada refresh voice saat `onResume`? | **BUG** | `QA:118-133` hanya `repeatOnLifecycle` untuk batas waktu layar; grep `onResume`/`LifecycleEventObserver` di seluruh `app/src/main` = 0 hasil. `TtsHelper` tidak punya `refresh()`. → Setelah user memasang data suara Arab lalu kembali ke app, voice baru **tidak dikenali sampai app di-restart**. | Tambah `refresh()` di `TtsHelper` + `LifecycleEventObserver(ON_RESUME)` di `QuranAnakApp`. **Sudah**. |
| **D7** `speak()` menunggu `onInit(SUCCESS)` (ada antrean, tidak ada race)? | **BUG** | `TH:14` konstruktor memulai TTS; `TH:60,66,74,81` semua `speak*` hanya `if (!ready) return` → **permintaan di awal app (sebelum onInit) hilang diam-diam**. | Antrean `pendingArabic/pendingChunk/pendingIndonesian` dijalankan setelah `onInit` SUCCESS. **Sudah**. |
| **D8** `UtteranceProgressListener` dipasang; state tombol di-reset? | **BUG** | grep `UtteranceProgressListener` di `app/src/main` = 0 hasil. Tidak ada callback selesai/bicara → UI tak tahu kapan suara berhenti. | Listener + `onSpeakingChanged` (main thread) + `onError`. **Sudah** (dipasang di `onInit`). |
| **D9** `shutdown()` dipanggil di dispose? | **SEBAGIAN** | `QA:107-113` `DisposableEffect` → `tts.shutdown()` ✓. Tetapi `TH:95-98`: `if (ready) { tts.stop(); tts.shutdown() }` → bila `onInit` belum/tidak pernah SUCCESS, **`TextToSpeech` tidak pernah di-shutdown** (bocor). | `shutdown()` selalu memanggil `tts?.stop()/shutdown()` + `released=true`. **Sudah**. |
| **D10** `onInit != SUCCESS` → pesan error terlihat + tombol pengaturan? | **BUG** | `TH:26-28`: `ready = status == SUCCESS; if (!ready) return` → **diam total**. UI tidak tahu; tidak ada pesan. | State `ERROR` + pesan + `openTtsSettings()` (coba `ACTION_INSTALL_TTS_DATA` → `TTS_SETTINGS` → Aksesibilitas → Settings). **Sudah**. |
| **D11** `setLanguage`/`setVoice` SEBELUM `setSpeechRate`? | **SEBAGIAN** | `TH:29` `setSpeechRate(0.78)` di `onInit` (sebelum voice dipilih di `TH:31`); `TH:69` rate sebelum `speak` (urutan vs voice: `TH:68` voice dulu → rate → `speak` ✓). `TH:83-87` di `speakLetter`: rate 0.7 → `speak(glyph)` → rate 0.95 → `setLanguage(id_ID)` → `speak(name)` — **rate diubah sebelum language** untuk bagian nama. | Rapikan urutan: locale/voice → rate → speak (kedua bagian). **Sudah**. |
| **D12** (Bukan bug) teks ayat dikirim utuh tanpa modifikasi? | **OK** | `LS:268,272,455` memanggil `tts.speakArabic(ayah.text)` / `tts.speakArabic(chunk)` dengan **teks asli** dari `Content.kt`/`ContentJuz30.kt` (tidak ada penyisipan/dipotong). | Tidak ada perubahan. |
| **D13** Tidak ada fallback diam-diam ke locale default non-Arab? | **BUG** | `TH:65-71`: `speakArabic` hanya set voice **bila `voice != null`**; bila `arabicVoice == null` → `tts.speak(text, …)` tetap jalan dengan locale terakhir milik engine (sering `id-ID` setelah `speakLetter` di `TH:86`) → **teks Arab dilafalkan dengan aturan Indonesia, tanpa pesan apa pun**. Inilah jalur "pelafalan Indonesia". | Tanpa voice Arab → **jangan speak**; tampilkan pesan + dialog pengaturan. **Sudah**. |

**Hitungan akhir:** BUG penuh = **D1, D6, D7, D8, D10, D13** (6) · SEBAGIAN = **D3, D5, D9, D11** (4) · OK = **D4, D12** (2) · N.A. = **D2** (1).
*(D5 & D11 dihitung "sebagian" karena perilakunya ada tetapi tidak lengkap/ambigu.)*

### Kenapa D1 + D13 menjelaskan gejala dengan paling pas

1. **D1** — tanpa `<queries>`, di Android 11+ aplikasi tidak "melihat" layanan TTS. `TextToSpeech` bisa dibuat tetapi gagal `onInit`/tidak menemukan engine → `ready=false` → semua `speak*` return diam (D7/D10). Gejala: **tidak ada suara sama sekali**.
2. **D13** — bila engine ter-bind tetapi tidak ada voice Arab (umum di HP baru: data suara Arab belum diunduh), `arabicVoice=null` → `tts.speak(teksArab)` dengan locale `id-ID` → **terdengar seperti orang Indonesia membaca huruf Arab**. Ini persis gejala yang dilaporkan.
3. Keduanya bisa terjadi bersamaan di perangkat berbeda — patch menangani keduanya.

---

## 3. Yang sudah benar (tidak perlu diaudit ulang)

| Hal | Bukti |
|---|---|
| Kredensial/secret tidak ada di repo maupun riwayat (grep + `git log -p --all`) | `key.properties`, keystore tidak dilacak; hanya placeholder di dokumen |
| Build config | compileSdk 36, targetSdk 36, minSdk 24, AGP 8.9.1, Kotlin 1.9.25, Gradle 8.11.1, JDK 17 di CI |
| Signing release | `signingConfigs.release` membaca `rootProject.file("key.properties")` bila ada; minify off |
| CI hijau | GitHub Actions run `49742280177` (2e19b9b), `49736817457` (1a647d2), `49613031365`, `49610094457`, `49609362285` = success |
| Unit test bawaan | `ContentTest` 7/7 lulus (assert 11 surah / 10 Juz 30 / 55 ayat / urutan mushaf / chunk substring / kuis valid) |
| Konten 55 ayat | `Content.kt` (Al-Fatihah 7, Al-Ikhlas 4) + `ContentJuz30.kt` (9 surah 44 ayat) = 55; 51 kuis (93%) |
| Teks Arab bersih | tidak ada huruf Persia/Urdu (ک ی ہ ے ٹ ڈ ڑ ں ھ ۃ) di kedua file konten |
| Al-Fatihah | 7 ayat lengkap sesuai mushaf Indonesia; basmalah = ayat 1 |
| Nama file audio | `s%03d_a%03d.mp3` & `s%03d_a%03d_c%d.mp3` (3 digit), `localFile` menolak `/`, `\`, `..` |
| Label kejujuran UI | `LS:300` "🔈 Sumber suara: TTS perangkat — rekaman qari belum tersedia untuk ayat ini"; kartu kebijakan privasi di `QA` |
| Formulir telaah terisi | `docs/handoff/02-telaah-guru/04-formulir-telaah-terisi.xlsx` — 55/55 teks Arab + 55/55 terjemahan terisi |
| `verify.sh` | 23 PASS · 4 WARN · 0 FAIL (warn hanya: `key.properties` & `artifacts/` tak ada di clone — normal) |
| Tidak ada data anak ke jaringan | `INTERNET` hanya untuk unduh audio qari; `AUDIO_BASE_URL` = `""`; tidak ada analitik/akun/iklan |

---

## 4. Ketidakcocokan dokumen/di luar TTS yang ditemukan (dan dibereskan di patch)

| # | Temuan | Bukti | Perbaikan |
|---|---|---|---|
| X1 | `README.md` masih menyebut `targetSdk 34` (padahal build.gradle 36) | `README.md:17` | diubah ke 36 |
| X2 | `docs/TESTING-ON-DEVICE.md:6` mencatat SHA debug `20f278…9e01` (build pra-target36), sedangkan `BUILD-STATUS.md:18` (terbaru) `ff0048…e353` | kedua file | ganti SHA di TESTING-ON-DEVICE ke versi terbaru |
| X3 | Salinan `docs/handoff/04-rilis-play/privacy-site/kebijakan-privasi/index.html` di repo **tanpa §4a TTS** (sha `4c3325…`) — berbeda dari yang LIVE (`b4109495…12f78`) | `grep text-to-speech` = 0 | disalin dari workspace (sha identik dengan live) |
| X4 | `scripts/release-v0.2.0.sh` di repo = versi hardcoded 0.2.0/2 (sesi 4); versi env-overridable belum masuk | diff | disalin dari workspace (versi-agnostik) |
| X5 | `AndroidManifest` `allowBackup="true"` — rekaman suara anak di `filesDir/recordings` ikut auto-backup Google, bertentangan dengan janji privasi "data tetap di perangkat" | `MF:14`; `VoiceRecorder.kt:2,19` | `allowBackup="false"` + `fullBackupContent="false"` (opsional tapi disarankan) |
| X6 | `README`/dokumen menyebut terjemahan bersumber **"terjemahan Kemenag RI"** → keputusan lisensi terjemahan makin perlu ditutup | `README.md` §Kejujuran v0.2 butir 2 | dicatat — belum ada keputusan; tetap terbuka (lihat 04 rilis play) |

---

## 5. Patch v0.2.1 yang sudah ditulis (di clone, siap di-commit)

Perubahan terhadap `2e19b9b` (semua di working tree `/home/user/qa-upstream`, diff tersimpan juga di `patch-v0.2.1/`):

| File | Perubahan |
|---|---|
| `app/src/main/AndroidManifest.xml` | + `<queries><intent><action TTS_SERVICE/></intent></queries>` (D1/D2); `allowBackup="false"` + `fullBackupContent="false"` (X5) |
| `…/audio/TtsHelper.kt` | ditulis ulang: state machine (D10), antrean onInit (D7), `UtteranceProgressListener` (D8), `refresh()` (D6), `shutdown()` selalu (D9), urutan voice→rate (D11), **tanpa fallback diam-diam** (D13), `networkOnly` (D5), `openTtsSettings()` (D10), `Status`/`Listener`/`currentStatus()`/`arabicNetworkOnly()`; API publik lama dipertahankan (`speakArabic`, `speakIndonesian`, `speakLetter`, `stop`, `shutdown`, `arabicVoiceAvailable`, `arabicVoiceName`, `arabicMissingData`) |
| `…/audio/TtsVoicePolicy.kt` | **baru** — logika murni `policy()` + `pickIndex()` (D3/D5), bisa diuji tanpa `android.jar` |
| `…/ui/QuranAnakApp.kt` | `LifecycleEventObserver` ON_RESUME → `tts.refresh()` (D6); listener → status ekspos (`progressVersion++`, D8/D10); dialog "Suara Arab belum siap" (D13) dengan tombol "Buka pengaturan TTS"; kartu status audio di dasbor orang tua memakai `currentStatus()`/`arabicNetworkOnly()`; import `Intent`/`TextToSpeech` dihapus (tak terpakai) |
| `…/ui/LearningScreens.kt` | peringatan di Dengar & Tiru: bedakan pesan "hanya online" vs "belum terpasang", tombol → `tts.openTtsSettings(context)`; import `Intent`/`TextToSpeech` dihapus |
| `app/build.gradle.kts` | `versionCode = 3`, `versionName = "0.2.1"` |
| `app/src/test/…/audio/TtsVoicePolicyTest.kt` | **baru** — 9 unit test (urutan kandidat, offline menang, kualitas, locale lain, tanpa Arab → null, edge `arq-DZ`, `ar`, `ar_EG`, policy) |
| `README.md` | `targetSdk 34` → `36` |
| `scripts/release-v0.2.0.sh` | diganti versi env-overridable (X4) |
| `docs/handoff/04-rilis-play/privacy-site/kebijakan-privasi/index.html` | disamakan dengan LIVE (§4a TTS) (X3) |
| `docs/TESTING-ON-DEVICE.md` | SHA debug disamakan dengan BUILD-STATUS terbaru (X2) |

> **Catatan kompilasi:** `./gradlew testDebugUnitTest` di sandbox ini **BUILD SUCCESSFUL — 16/16 test lulus**
> (rincian §6). Yang masih harus dijalankan di VPS: `assembleRelease bundleRelease` (butuh keystore)
> lalu uji HP (G2).

---

## 6. Hasil kompilasi patch di sandbox (bukti)

Lingkungan: sandbox 2 GB RAM, tanpa akses root. Yang dicoba dan hasilnya:

1. Percobaan 1 & 2 (SDK di `/tmp`): **OOM-kill** oleh kernel (daemon Java ~685 MB). Ternyata `/tmp` = **tmpfs (RAM)** — SDK 596 MB ikut memakan RAM container.
2. **Perbaikan:** SDK dipindah ke `/var/tmp/android-sdk` (disk nyata), JDK 17 Temurin lengkap di `/var/tmp/jdk17` (JDK 21 sandbox hanya JRE → `javac` tidak ada), `GRADLE_USER_HOME=/var/tmp/gradle-home`, `--no-daemon -Xmx1100m -XX:MaxMetaspaceSize=384m`, `--max-workers=1`, Kotlin in-process.
3. **Hasil: `:app:compileDebugKotlin` SUKSES** — log `gradle-run2.log` mencatat
   `> Task :app:compileDebugKotlin` selesai **tanpa satu pun error**; hanya 2 warning
   `'constructor Locale(String!, String!)' is deprecated` (baris 194 & 219 = `Locale("id","ID")`,
   **sama dengan kode 2e19b9b yang sudah lulus CI** — bukan regresi).
   Kelas hasil: `app/build/tmp/kotlin-classes/debug/…/audio/TtsHelper.class`, `TtsHelper$State.class`,
   `TtsHelper$Status.class`, `TtsHelper$Listener.class`, `TtsVoicePolicy.class` (+ `Result`, `pickIndex$1..3`) — ada semua.
   → **semua perubahan Kotlin (TtsHelper, TtsVoicePolicy, QuranAnakApp, LearningScreens) valid secara tipe & API.**
4. Run ketiga (semua tugas sebelumnya UP-TO-DATE) **berhasil penuh**:
   `> Task :app:compileDebugJavaWithJavac` → `…compileDebugUnitTestKotlin` → `:app:testDebugUnitTest`
   → **`BUILD SUCCESSFUL in 48s`** (`gradle-run3.log`, `EXIT=0`).
5. **Hasil unit test (dari `app/build/test-results/testDebugUnitTest/*.xml`):**
   - `ContentTest` — **7/7 lulus** (laman lama, regresi nihil)
   - `TtsVoicePolicyTest` — **9/9 lulus** (baru)
   - **Total 16 test, 0 gagal, 0 error, 0 dilewati.**

6. **`assembleDebug` → `BUILD SUCCESSFUL in 27s`** (percobaan ke-2; percobaan ke-1 OOM di fase dex,
   lalu tugas yang sudah selesai dipakai ulang). APK: `app/build/outputs/apk/debug/app-debug.apk`
   — 10.749.026 B, sha256 `f77464c69923b4c0f61a3f42a057813cf882d7ffd0337bd003f978bf5e86cb2f`;
   disalin ke **`artifacts/QuranAnak-0.2.1-debug-sandbox.apk`** (siap di-Taildrop untuk G2).
7. **Verifikasi APK dengan `aapt2 dump badging/xmltree` (build-tools 36.0.0):**
   - `package: name='id.niumination.qurananak.debug' versionCode='3' versionName='0.2.1-debug' compileSdkVersion='36'`
   - `minSdkVersion:'24'`
   - **`<queries><intent><action android:name="android.intent.action.TTS_SERVICE"/>` ADA di APK** ✔ (D1 terbukti masuk)
   - **`android:allowBackup=false`** ✔
   - izin: `ACCESS_NETWORK_STATE` (merged dari AndroidX), `INTERNET`, `RECORD_AUDIO`, internal AndroidX

**Kesimpulan:** patch v0.2.1 **terkompilasi, lolos 16/16 unit test, dan APK debug + release (unsigned)
terbangun di sandbox** (Gradle 8.11.1, JDK 17 Temurin, AGP 8.9.1, SDK 36).
Varian **release**: `assembleRelease` → **BUILD SUCCESSFUL in 1m 09s** (percobaan ke-4; tiga percobaan
sebelumnya OOM-kill di tahap dex — RAM 2 GB, bukan error kode). Hasil:
`app-release-unsigned.apk` — 8.037.879 B, sha256 `1e86ecf85dd9dc73ee6974f3c8b8c0842c567c1f380adac77cdac94db8af90e8`;
disalin ke `artifacts/QuranAnak-0.2.1-release-UNSIGNED-sandbox.apk`.
`aapt2`: `package: name='id.niumination.qurananak' versionCode='3' versionName='0.2.1' compileSdkVersion='36'`,
`minSdkVersion:'24'`, **`targetSdkVersion:'36'`**, izin hanya `RECORD_AUDIO`, `INTERNET`,
`ACCESS_NETWORK_STATE` (+ internal AndroidX), **`<queries> TTS_SERVICE` ADA**, `allowBackup=false`.
`apksigner verify` → `DOES NOT VERIFY` (memang **unsigned** — build tanpa `key.properties`; wajib
di-sign ulang di VPS lewat `scripts/release-v0.2.0.sh`; **jangan diunggah ke Play apa adanya**).
Yang tersisa: `bundleRelease` (AAB) + signing di VPS, commit+push, dan uji perangkat nyata (G2).
Panduan push/PR: `opencode/LANGKAH-PUSH-v0.2.1.md`. Template laporan G2: `03-uji-perangkat/02-template-bukti-laporan-v0.2.1.md`.

---

## 7. Matriks uji TTS (diisi manusia di HP — tetap wajib, G2)

| Perangkat / Android | Status di UI (teks persisnya) | Voice terlihat? (nama/locale) | Data suara Arab | Hasil "Dengar Ayat Lengkap" | Tombol "Pasang Suara Arab" membuka? | Setelah pasang: langsung dikenali? |
|---|---|---|---|---|---|---|
| infinix-gt-30-pro / Android __ | _belum diuji_ | | ada / tidak | benar / pelafalan Indonesia / diam | ya / tidak | ya / tidak / perlu restart |
| HP 2 / Android __ | | | | | | |
| HP 3 / Android __ | | | | | | |

**Perkiraan setelah patch v0.2.1 terpasang di perangkat:**
- Tanpa data suara Arab → **tidak ada suara** + dialog "Suara Arab belum siap" + tombol "Buka pengaturan TTS" (BUKAN pelafalan Indonesia).
- Dengan data suara Arab → suara Arab dipakai (`ar-SA` → `ar-EG` → `ar-XA` → Arab lain, kualitas tertinggi), status "Suara Arab siap" di dasbor orang tua.
- Setelah memasang data suara lalu kembali ke app → dikenali tanpa restart (`refresh()` on RESUME).

---

## 8. Perintah verifikasi cepat di repo (setelah patch di-pull)

```bash
# D1: queries harus ada
grep -n -A3 "TTS_SERVICE" app/src/main/AndroidManifest.xml
# D13: tidak boleh ada speak Arabic tanpa cek voice
grep -n "arabicVoice == null" app/src/main/java/id/niumination/qurananak/audio/TtsHelper.kt
# test baru
./gradlew testDebugUnitTest --tests "id.niumination.qurananak.audio.TtsVoicePolicyTest"
# versi
grep -n "versionCode\|versionName" app/build.gradle.kts
```

Hasil yang diharapkan: 3 baris di manifest (`<queries>`, `<intent>`, `<action TTS_SERVICE>`), ≥2 hasil `arabicVoice == null`, 9 test lulus, `versionCode = 3` / `versionName = "0.2.1"`.
