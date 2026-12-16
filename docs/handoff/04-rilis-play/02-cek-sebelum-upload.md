# 02 — Cek sebelum upload (5 menit) + upgrade wajib target API 36

Jalankan berurutan di root repo. Tujuan: tidak ada kejutan di Play Console.

---

## §1. Identitas aplikasi — pastikan sekali, tidak bisa diubah setelah terbit

```bash
grep -rn "applicationId\|namespace" app/build.gradle app/build.gradle.kts 2>/dev/null
grep -rn "versionCode\|versionName" app/build.gradle app/build.gradle.kts 2>/dev/null
grep -rn "minSdk\|targetSdk\|compileSdk" app/build.gradle app/build.gradle.kts 2>/dev/null
```

Harapan untuk rilis:

| Field | Nilai benar | Catatan |
|---|---|---|
| `applicationId` (rilis) | `id.niumination.qurananak` | badging debug menunjukkan `....qurananak.debug` → itu dari `applicationIdSuffix ".debug"` di buildType debug. **Pastikan suffix itu tidak berlaku untuk release.** `applicationId` tidak bisa diganti setelah app terbit. |
| `versionName` rilis | `0.2.0` | tanpa `-debug` |
| `versionCode` | `2` | naikkan tiap upload |
| `minSdk` | `24` | boleh tetap |
| `targetSdk` | **36** | lihat §2 — saat ini 34, **wajib naik** |

Bukti dari hasil build (setelah `assembleRelease`):

```bash
# aapt ada di Android SDK build-tools
aapt dump badging app/build/outputs/apk/release/app-release.apk | head -3
adb shell dumpsys package id.niumination.qurananak | grep -E "versionName|versionCode"
```

## §2. ⚠️ WAJIB: upgrade target API 34 → 36 (syarat Play sejak 31 Agu 2026)

Google Play menolak upload aplikasi baru/update yang `targetSdk < 36` mulai **31 Agustus 2026**
(halaman resmi: *Target API level requirements for Google Play apps*). Opsi perpanjangan hanya
sampai 1 Nov 2026 — sudah lewat. Jadi **ini blocker, bukan saran**.

### 2.1 Versi pasangan yang teruji

| Komponen | Minimal untuk API 36 | Dipakai di sini |
|---|---|---|
| Android Gradle Plugin (AGP) | **8.9.1** | 8.9.1 |
| Gradle wrapper | **8.11.1** (syarat AGP 8.9.x) | 8.11.1 |
| JDK | 17 | 17 (atau 21) |
| Android SDK Platform | **36** (Android 16) | — |
| compileSdk / targetSdk | 36 | 36 |

### 2.2 Ubah

`gradle/wrapper/gradle-wrapper.properties`:
```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.11.1-bin.zip
```
(atau `./gradlew wrapper --gradle-version 8.11.1`)

Root `build.gradle(.kts)` — plugin AGP: `8.9.1` (di `plugins {}` dengan `apply false`, di
`settings.gradle.kts` `pluginManagement`/version catalog, atau `buildscript classpath` — sesuai
bentuk repo; edit di **satu** tempat yang dipakai).
Bila memakai version catalog `gradle/libs.versions.toml`:
```toml
agp = "8.9.1"
```

`app/build.gradle.kts`:
```kotlin
android {
    compileSdk = 36
    defaultConfig {
        targetSdk = 36      // minSdk tetap 24
    }
}
```

Android Studio: **SDK Manager → SDK Platforms → centang “Android 16 (API 36)”**.

### 2.3 CI (`.github/workflows/...`)

Runner `ubuntu-latest` sering sudah membawa SDK 36, tapi jangan bergantung — tambahkan bila perlu:
```yaml
- uses: actions/setup-java@v4
  with: { distribution: temurin, java-version: '17' }
- name: Pastikan SDK Platform 36
  run: yes | "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" "platforms;android-36" > /dev/null || true
```

### 2.4 Bangun ulang & uji

```bash
./gradlew --version        # pastikan Gradle 8.11.1
./gradlew testDebugUnitTest assembleDebug
```

### 2.5 Perubahan perilaku target 36 yang wajib diuji (bisa memecahkan UI)

| Perubahan | Yang perlu dicek | Kalau bermasalah |
|---|---|---|
| **Edge-to-edge dipaksa** (berlaku mulai target 35) | di Android 15/16: status bar & navigation bar — konten tidak tertutup/terpotong. Ini yang **paling mungkin** merusak tata letak. | tangani `WindowInsets` / `enableEdgeToEdge()` di Compose; atau `android:windowOptOutEdgeToEdgeEnforcement="true"` sebagai tambalan (hanya sampai target 36) |
| **Predictive back** — `onBackPressed()` tidak lagi dipanggil (target 36) | tekan Back di semua layar utama | pindah ke `OnBackPressedDispatcher`/`BackHandler` (Compose) |
| **16 KB page size** (syarat Play target 35+, berlaku mulai 1 Feb 2027 untuk update) | apakah ada library native (`.so`) | cek: `unzip -l app-release.apk \| grep lib/` — kosong = aman, tidak ada aksi |
| Orientasi/ukuran layar besar (abaikan `screenOrientation`, resizeable) | putar layar, tablet | sudah ada di checklist 03 §A5/J1 |

**Jangan** mengunggah ke Play sebelum `testDebugUnitTest` hijau + APK release terpasang di minimal
1 perangkat (checklist `03-uji-perangkat` — jalankan ulang bagian A–I cepat setelah bump target).

### 2.6 Kalau belum siap bump hari ini

Rilis tidak bisa ke Play dengan target 34. Dua jalan:
1. **Bump dulu** (biasanya 30–90 menit untuk repo kecil tanpa Compose eksotis) — jalur disarankan.
2. Tahan rilis v0.2.0 sebagai artefak + sideload dulu, kerjakan bump di v0.2.1 — Play menunggu.

## §3. Izin & manifest

```bash
aapt dump permissions app/build/outputs/apk/release/app-release.apk
```
Yang diharapkan **hanya**: `INTERNET`, `ACCESS_NETWORK_STATE`, `RECORD_AUDIO` (plus `...DYN` yang
ditambahkan otomatis oleh sistem untuk nama paket debug — bukan izin nyata).
Tidak boleh ada: lokasi, kontak, storage, iklan (`com.google.android.gms.permission.AD_ID`).

Pastikan juga manifest rilis hasil merge tidak memuat `android:debuggable="true"`.

## §4. Artefak store listing (Play menolak upload tanpa ini)

| Aset | Spesifikasi | Status |
|---|---|---|
| Ikon aplikasi | 512×512 PNG 32-bit | ✔ **SELESAI** — `assets/ikon-qurananak-512.png` |
| Feature graphic | 1024×500 PNG/JPG | ✔ **SELESAI** — `assets/feature-graphic-1024x500.png` (+ .jpg) |
| Tangkapan layar ponsel | min 2, PNG/JPG, 320–3840 px, rasio ≤2:1 | ☐ ambil dari sesi uji perangkat (satu-satunya aset yang tersisa) |
| Deskripsi singkat | ≤80 karakter | ✔ ada di `PLAY-STORE-LISTING.md` repo |
| Deskripsi lengkap | ≤4000 karakter | ✔ ada di `PLAY-STORE-LISTING.md` repo |

## §5. Hal lain

- [ ] `CHANGELOG` / catatan rilis Play siap: *"Rilis perdana 0.2.0 — Al-Fatihah + 10 surah Juz 30 (55 ayat)…"* (draf di `03-upload-internal-testing.md`).
- [ ] Tag git: `git tag -a v0.2.0 -m "QuranAnak v0.2.0" && git push origin v0.2.0`.
- [ ] Kebijakan privasi sudah dihost di URL publik → siap ditempel di Play Console.
- [ ] Keputusan lisensi terjemahan Indonesia tercatat (lihat `06-asesmen-policy-dan-rating.md`).
- [ ] `bash release-v0.2.0.sh` → semua langkah build+verifikasi jalan sekali jalan.

**Kalau semua kotak di atas dicentang → lanjut `03-upload-internal-testing.md`.**
