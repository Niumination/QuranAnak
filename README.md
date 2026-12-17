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

- Package: `id.niumination.qurananak` · Kotlin + Jetpack Compose · minSdk 24 · targetSdk 36
- v0.2.1 (code 3): tanpa iklan, tanpa akun, progres lokal (Room + SharedPreferences).
  Internet hanya untuk mengunduh audio qari bila `AUDIO_BASE_URL` diisi; tanpa itu
  aplikasi berjalan offline dengan TTS perangkat.
- Konten v0.2: 28 huruf, 10 kata, **Al-Fatihah + 10 surah Juz 30** (An-Nas → Al-Fil,
  48 ayat) — total 55 ayat, peta petualangan berurutan, dengar-tiru per potongan
  dengan repeat 3×/5×, rekam suara anak (lokal), hafalan sembunyi-kata, makna +
  amalan + kuis, lencana, setoran hafalan, dan batas waktu layar di modul orang tua.

## Kejujuran v0.2 (baca sebelum rilis)

1. **Audio qari belum tersedia di build ini.** Pemutar sudah siap (Media3 ExoPlayer,
   repeat 3×/5×, unduh on-demand), tetapi berkas rekaman + lisensi belum ada;
   aplikasi memakai **TTS perangkat** dan menampilkan label itu di layar.
   Syarat lengkap: [`docs/F1-AUDIO-QARI.md`](docs/F1-AUDIO-QARI.md).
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
cp app/build/outputs/apk/debug/app-debug.apk artifacts/QuranAnak-0.2.1-debug.apk
```

CI: `.github/workflows/android.yml` menjalankan unit test + `assembleDebug`
di GitHub Actions (JDK 17) dan mengunggah APK debug sebagai artifact.

## Struktur

```
app/src/main/java/id/niumination/qurananak/
  MainActivity.kt            entry Compose
  data/Content.kt            huruf, kata, Al-Fatihah, kuis, hiddenText
  data/ContentJuz30.kt       10 surah Juz 30 (An-Nas → Al-Fil) + SURAHS
  data/ProgressStore.kt      progres lokal (SharedPreferences) + Room (setoran, log harian, lencana)
  data/ProgressModels.kt     katalog lencana
  data/db/AppDatabase.kt     Room: SetoranEntity, DayLogEntity, BadgeEntity
  audio/TtsHelper.kt         text-to-speech Arab/Indonesia perangkat (fallback)
  audio/AudioRepository.kt   kontrak nama file + unduh audio qari on-demand
  audio/QariPlayer.kt        Media3 ExoPlayer: repeat 3×/5×, loop, callback
  audio/VoiceRecorder.kt     rekaman suara anak (lokal, AAC)
  ui/QuranAnakApp.kt         navigasi, beranda, peta petualangan, gerbang & dasbor orang tua
  ui/LearningScreens.kt      huruf, kata, dengar-tiru, hafalan, makna
docs/
  LANDASAN-DAN-ROADMAP.md    landasan mengikat + fase F1–F5
  CONTENT-JUZ30-STATUS.md    papan kerja status konten per surah
  F1-AUDIO-QARI.md           lisensi, penamaan, hosting audio qari
  CONTENT-REVIEW-CHECKLIST.md formulir tanda tangan review guru
  UX-WIREFRAMES.md           token desain + wireframe semua layar
  PLAY-STORE-LISTING.md      draf listing, kebijakan Families, privasi
```
