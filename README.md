# QuranAnak — Belajar Quran Anak: Baca, Hafal, Paham

Aplikasi Android fondasi untuk anak belajar Al-Qur'an secara bertahap:
**kenal huruf hijaiyah → baca suku kata dan kata → dengar & tiru ayat pendek →
hafalan dengan pengulangan → pahami makna dengan contoh mudah → amalkan.**

**Landasan produk yang mengikat dan roadmap fase ada di
[`docs/LANDASAN-DAN-ROADMAP.md`](docs/LANDASAN-DAN-ROADMAP.md)** — batasan syariat,
konten, target konten Juz 30 (An-Nas → Al-Fil), dan fase F1–F5. Bila kode dan
dokumen berbeda, dokumen itu yang benar.

- Ide asal-usul produk: [`docs/IDE-QURAN-ANAK.md`](docs/IDE-QURAN-ANAK.md)
- Dokumen operator sumber (verbatim, 2026-12-15): [`docs/source/quran-app-2026-12-15.md`](docs/source/quran-app-2026-12-15.md)
- Keputusan fondasi v0.1: [`docs/superpowers/specs/2026-12-14-qurananak-fondasi-design.md`](docs/superpowers/specs/2026-12-14-qurananak-fondasi-design.md)
- Status build: [`docs/BUILD-STATUS.md`](docs/BUILD-STATUS.md)

- Package: `id.niumination.qurananak` · Kotlin + Jetpack Compose · minSdk 24 · targetSdk 34
- v0.1.0 (code 1): tanpa iklan, tanpa izin internet, tanpa akun; progres lokal di HP.
- Konten v0.1: 28 huruf, 10 kata, Surah Al-Fatihah (7 ayat) + Al-Ikhlas (4 ayat),
  mode dengar-tiru per potongan, hafalan sembunyi-kata, makna + amalan + kuis,
  dan modul orang tua di balik gerbang matematika.

## Kejujuran v0.1 (baca sebelum rilis)

1. **Suara adalah text-to-speech perangkat**, bukan bacaan qari. Kualitas sebutan
   Arab bergantung mesin TTS HP. Audio qari manusia terkurasi = blocker Fase 1
   di roadmap, bukan pelengkap.
2. **Makna ayat** disederhanakan untuk anak dari terjemahan Kemenag RI — wajib
   diperiksa guru/ustaz yang ahli sebelum rilis publik.
3. **Teks mushaf** memakai tulisan standar dan wajib proofreading huruf demi
   huruf terhadap mushaf cetak sebelum rilis publik.
4. Model bisnis yang benar: menjual pembelajaran/langganan pengajaran —
   bukan menjual "bacaan Quran" itu sendiri.

## Build

```sh
# VPS ini (JDK 21 + SDK di /opt/android-sdk, local.properties sudah menunjuk ke sana)
./gradlew testDebugUnitTest assembleDebug
cp app/build/outputs/apk/debug/app-debug.apk artifacts/QuranAnak-0.1.0-debug.apk
```

CI: `.github/workflows/android.yml` menjalankan unit test + `assembleDebug`
di GitHub Actions (JDK 17) dan mengunggah APK debug sebagai artifact.

## Struktur

```
app/src/main/java/id/niumination/qurananak/
  MainActivity.kt          entry Compose
  data/Content.kt          huruf, kata, Al-Fatihah & Al-Ikhlas, kuis
  data/ProgressStore.kt    progres lokal SharedPreferences
  audio/TtsHelper.kt       text-to-speech Arab/Indonesia perangkat
  ui/QuranAnakApp.kt       navigasi, beranda, gerbang & panduan orang tua
  ui/LearningScreens.kt    huruf, kata, dengar-tiru, hafalan, makna
```
