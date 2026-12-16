# PROMPT SIAP TEMPEL untuk opencode

Salin blok di bawah ini ke opencode, dijalankan dari **root repo QuranAnak lokalmu**.
Ganti dua path di baris pertama sesuai mesinmu.

---

```
Kamu melanjutkan pekerjaan proyek QuranAnak v0.2.0. Paket handoff lengkap ada di:
  PAKET=/path/ke/paket-lanjutan        (berisi 00-MULAI-DI-SINI.md, 01-audio-qari/, 02-telaah-guru/, 03-uji-perangkat/, 04-rilis-play/, 05-registry/, opencode/)
  REPO=.                                (root repo QuranAnak lokal)
Dokumen koordinasimu: $PAKET/opencode/HANDOFF-OPENCODE.md — baca dulu seluruhnya, lalu $PAKET/00-MULAI-DI-SINI.md.

Kerjakan berurutan, satu fase selesai-verifikasi dulu sebelum lanjut:

FASE 1 (blocker Play): bump target API 34 → 36 sesuai $PAKET/04-rilis-play/02-cek-sebelum-upload.md §2
  - Gradle wrapper 8.11.1, AGP 8.9.1, compileSdk 36, targetSdk 36 (minSdk tetap 24), JDK 17
  - ./gradlew testDebugUnitTest assembleDebug harus hijau; perbaiki bila ada yang pecah
  - laporkan file yang diubah + diff ringkas

FASE 2 (signing): ikuti $PAKET/04-rilis-play/01-signing-release.md
  - keystore ke ~/keys/qurananak/ (JANGAN di dalam repo), key.properties di root repo + .gitignore
  - pasang signingConfigs.release + buildTypes.release (isMinifyEnabled = false)
  - verifikasi: keytool -printcert -jarfile app/build/outputs/bundle/release/app-release.aab

FASE 3 (formulir telaah): isi $PAKET/02-telaah-guru/04-formulir-telaah.xlsx dari Content.kt
  - kolom B = Teks Arab (verbatim), C = Terjemahan (verbatim), sheet KUNCI-KUIS dari kode kuis
  - jangan mengubah Content.kt; cek jumlah sel terisi = 55; cek juga nomor surah di kode cocok
    dengan nama file audio s{surah:03d}_a{ayah:03d}.mp3 di $PAKET/01-audio-qari/05-protokol-nama-file-dan-media.md
  - laporkan anomali bila ada (mis. nomor surah di kode bukan nomor mushaf)

FASE 4 (deploy privasi): $PAKET/04-rilis-play/privacy-site/ → Vercel proyek "qurananak-privasi"
  (sudah dibuat di akun; vercel link lalu vercel deploy --prod). Verifikasi URL /kebijakan-privasi/ hidup.

FASE 5 (verifikasi repo): jalankan bash $PAKET/opencode/verify.sh — semua harus PASS.
  Lalu jalankan bash $PAKET/04-rilis-play/release-v0.2.0.sh, tag v0.2.0.

LARANGAN:
  - jangan commit keystore / key.properties / password / folder Unselected
  - jangan nyalakan minify/R8 di rilis pertama
  - jangan upload ke Play dengan targetSdk < 36
  - jangan mengubah teks konten (ayat/terjemahan) tanpa temuan telaah bernomor
  - jangan mengarang isi ayat; semua perubahan konten harus verbatim dari repo/dokumen

Yang TIDAK bisa kamu kerjakan (butuh manusia — cukup laporkan status): telaah guru, rekaman qari,
uji fisik HP, Play Console (bayar/verifikasi), keputusan lisensi terjemahan.

Di akhir, tulis laporan ringkas: fase mana lulus, file apa berubah, apa yang tersisa untuk manusia.
```

---

## Perintah cepat (tanpa agent) — kalau hanya mau jalanin

```bash
# di root repo QuranAnak
bash "$PAKET/opencode/verify.sh"                 # cek keadaan repo
bash "$PAKET/04-rilis-play/release-v0.2.0.sh"   # build rilis + sha256 → artifacts/
cd "$PAKET/04-rilis-play/privacy-site" && vercel link --project qurananak-privasi && vercel deploy --prod
```
