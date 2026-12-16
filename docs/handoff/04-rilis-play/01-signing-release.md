# 01 — Signing release (keystore, Gradle, Play App Signing)

Tujuan: menghasilkan **AAB rilis v0.2.0 bertanda tangan** yang bisa diunggah ke Play.
Semua perintah dijalankan di root repo `QuranAnak` di mesinmu. **JDK 17+** diperlukan.

## 1. Prasyarat

```bash
java -version        # harus 17 atau lebih
keytool -help | head -2   # ada? kalau tidak: pakai $JAVA_HOME/bin/keytool
```

## 2. Buat keystore rilis (sekali seumur aplikasi)

```bash
mkdir -p ~/keys/qurananak && cd ~/keys/qurananak

keytool -genkeypair -v \
  -keystore qurananak-release.keystore \
  -alias qurananak \
  -keyalg RSA -keysize 4096 -validity 10000 \
  -storetype PKCS12 \
  -dname "CN=Niumination, OU=QuranAnak, O=Niumination, L=Aceh Tengah, ST=Aceh, C=ID"
```

- `-validity 10000` ≈ 27 tahun (Google menyarankan ≥25 tahun).
- `-dname` bebas diisi identitasmu — tidak bisa diubah setelah jadi, tidak masalah untuk Play.
- Perintah akan meminta **store password** dan **key password**. Pakai password kuat (≥16 karakter,
  dari password manager). PKCS12 umumnya memakai satu password untuk keduanya.

### ⚠️ Aturan penyimpanan keystore (paling penting di seluruh folder ini)

| Aturan | Alasan |
|---|---|
| **JANGAN** taruh keystore atau password di repo/git | sekali bocor = siapa pun bisa menandatangani atas namamu |
| Simpan password di password manager | jangan andalkan ingatan |
| Backup: 1 salinan offline (USB/flash di tempat aman) + 1 salinan terenkripsi di cloud | keystore hilang = tanpa Play App Signing, aplikasi **tidak bisa di-update selamanya** |
| Catat: alias `qurananak`, lokasi file, tanggal dibuat | — |

> Dengan **Play App Signing** (default untuk semua app baru), yang kamu pegang adalah *upload key*.
> Kalau upload key hilang, masih bisa minta reset lewat Play Console. Tetap: jangan sampai hilang.

## 3. File `key.properties` (di root repo, TIDAK di-commit)

```properties
storePassword=<password keystore>
keyPassword=<password key>
keyAlias=qurananak
storeFile=/home/<user>/keys/qurananak/qurananak-release.keystore
```

Tambahkan ke `.gitignore` repo:

```
key.properties
*.keystore
*.jks
```

Cek sekali: `git check-ignore -v key.properties` harus menunjukkan aturan ignore.

## 4. Konfigurasi Gradle

Repo kemungkinan memakai `app/build.gradle.kts` (Kotlin DSL) — sesuaikan.

### 4a. Kotlin DSL (`app/build.gradle.kts`)

Tambahkan di atas file (setelah `plugins {}`):

```kotlin
import java.util.Properties

val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("key.properties")
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(keystorePropertiesFile.inputStream())
}
```

Di dalam blok `android { ... }`:

```kotlin
signingConfigs {
    create("release") {
        keyAlias = keystoreProperties.getProperty("keyAlias")
        keyPassword = keystoreProperties.getProperty("keyPassword")
        storeFile = file(keystoreProperties.getProperty("storeFile"))
        storePassword = keystoreProperties.getProperty("storePassword")
    }
}

buildTypes {
    debug {
        // pastikan suffix debug TIDAK ikut ke release
        applicationIdSuffix = ".debug"     // (bila belum ada — ini yang membuat id ...qurananak.debug)
        versionNameSuffix = "-debug"
    }
    release {
        signingConfig = signingConfigs.getByName("release")
        isMinifyEnabled = false            // rilis pertama: false (aman). Nyalakan di rilis berikutnya.
        isShrinkResources = false
        proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
}
```

> **Kenapa `isMinifyEnabled = false` dulu?** R8 bisa membuang kelas yang dipakai refleksi (Room
> entity, Gson/Moshi, dsb). Menyalakan minify untuk rilis pertama menambah risiko crash yang tidak
> terlihat di build debug. Nyalakan terpisah setelah ada uji R8 + rules.
> Bila konfigurasi lama sudah punya `signingConfigs`/`buildTypes` — **jangan duplikasi**; tambahkan
> yang kurang saja.

### 4b. Groovy (`app/build.gradle`) — bila repo memakai Groovy

```groovy
def keystoreProperties = new Properties()
def keystorePropertiesFile = rootProject.file('key.properties')
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(new FileInputStream(keystorePropertiesFile))
}
android {
    signingConfigs {
        release {
            keyAlias keystoreProperties['keyAlias']
            keyPassword keystoreProperties['keyPassword']
            storeFile file(keystoreProperties['storeFile'])
            storePassword keystoreProperties['storePassword']
        }
    }
    buildTypes {
        release {
            signingConfig signingConfigs.release
            minifyEnabled false
        }
    }
}
```

## 5. Build rilis

```bash
./gradlew testDebugUnitTest        # pastikan tetap hijau
./gradlew bundleRelease            # AAB untuk Play → app/build/outputs/bundle/release/app-release.aab
./gradlew assembleRelease          # APK untuk sideload/uji → app/build/outputs/apk/release/app-release.apk
```

**Jangan** menjalankan `bundleRelease` bila `key.properties` belum ada — build akan gagal di
`validateSigningRelease` dengan pesan jelas (`Keystore file not found`). Itu normal.

## 6. Verifikasi tanda tangan

```bash
AAB=app/build/outputs/bundle/release/app-release.aab
ls -l "$AAB"
keytool -printcert -jarfile "$AAB" | head -25
```

Yang harus terlihat: `CN=Niumination...`, algoritma `SHA256withRSA`, dan tanda tangan valid.
Alternatif lebih lengkap:

```bash
jarsigner -verify -verbose -certs "$AAB" | tail -5    # harus: "jar verified."
sha256sum "$AAB"
```

Bandingkan dialog yang muncul di Play Console saat upload pertama (Play menampilkan sidik jari
sertifikat — harus sama).

## 7. Play App Signing (saat upload pertama)

1. Di Play Console → *Create app* → **upload AAB pertama**.
2. Play menawarkan **Play App Signing** → pilih *Continue / Enroll* (default untuk app baru).
3. Play membuat *app signing key* miliknya; sertifikatmu menjadi *upload key*.
4. Simpan tangkapan layar halaman sertifikat (SHA-256) ke `bukti/`.

## 8. Galat umum

| Pesan | Sebab & solusi |
|---|---|
| `Keystore was tampered with, or password was incorrect` | password salah / file rusak — cek `key.properties` |
| `No key with alias 'qurananak' found` | alias beda — lihat `keytool -list -keystore <file>` |
| `bundleRelease` tetapi AAB tidak ada | pastikan modul benar (`app/`), lihat path di output Gradle |
| `SigningConfig "release" not found` | blok `signingConfigs` tidak masuk ke `android {}` |
| Gradle gagal setelah AGP dinaikkan | lihat `02-cek-sebelum-upload.md` §2.3 (versi pasangan) |

## 9. Aturan nomor versi

| Perubahan | versionName | versionCode |
|---|---|---|
| v0.2.0 (rilis ini) | `0.2.0` | `2` |
| perbaikan kecil | `0.2.1` | `3` |
| fitur berikutnya (mis. audio) | `0.3.0` | `4` |

`versionCode` harus **selalu naik** tiap upload ke Play; sekali terpakai tidak bisa dipakai lagi.
Pastikan `versionCode`/`versionName` berada di `defaultConfig` (bukan hanya di debug) dan
**tidak** ada suffix `-debug` di build release.
