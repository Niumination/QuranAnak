# 04 — Signing release + Play Console

Pekerjaan terpanjang (jalur kritis) — mulai **hari ini**. Isi folder ini membawa repo dari "APK
debug berjalan" ke "rilis v0.2.0 terpasang di Play (internal → closed → produksi)".

## ⚠️ Dua fakta Play terbaru yang mengubah rencana (dicek 16 Des 2026)

1. **Target API 36 wajib.** Sejak **31 Agustus 2026**, aplikasi baru & update di Google Play harus
   `targetSdk 36` (Android 16). Repo masih `target 34` → **upload akan ditolak** sebelum naik.
   Perbaikan: AGP ≥ 8.9.1, Gradle ≥ 8.11.1, JDK 17+, `compileSdk=36 targetSdk=36`, SDK Platform 36
   di lokal & CI. Langkah lengkap: `02-cek-sebelum-upload.md` §2.
2. **Akun personal baru = wajib closed test 12 tester × 14 hari berturut-turut** sebelum boleh
   minta akses produksi (review akses ±7 hari). Akun **organisasi** (butuh D-U-N-S, gratis, bisa
   sampai 30 hari) tidak kena aturan ini. Pilih di `05-timeline-dan-biaya.md`.

## Urutan file

| # | File | Kapan dipakai |
|---|---|---|
| 1 | `01-signing-release.md` | Hari ini: buat keystore, konfigurasi Gradle, verifikasi tanda tangan |
| 2 | `02-cek-sebelum-upload.md` | Sebelum upload: 5 menit pre-flight + **upgrade target 36** |
| 3 | `03-upload-internal-testing.md` | Di Play Console: buat app → internal → closed → produksi |
| 4 | `04-data-safety-worksheet.md` | Isi bagian *Data safety* — jawaban siap salin |
| 5 | `05-timeline-dan-biaya.md` | Keputusan akun personal vs organisasi, biaya, kalender |
| 6 | `06-asesmen-policy-dan-rating.md` | Content rating, Families Policy, content rights (lisensi terjemahan) |
| 7 | `07-kebijakan-privasi.md` | Teks kebijakan privasi (sumber) |
| — | `privacy-site/` | **Situs statis siap deploy** (Vercel project `qurananak-privasi` sudah dibuat 16 Des; tinggal `vercel deploy --prod`) |
| — | `assets/` | **Ikon 512×512 + feature graphic 1024×500 — SELESAI & siap unggah** |
| — | `release-v0.2.0.sh` | Skrip yang dijalankan **di repo**: build, uji, AAB, verifikasi, salin ke `artifacts/` |

## Definisi selesai (DoD)

- [ ] Keystore rilis dibuat + tersimpan di ≥2 tempat (password manager + backup offline). **Bukan di repo.**
- [ ] `targetSdk = 36` (dan `compileSdk = 36`, AGP ≥ 8.9.1, Gradle ≥ 8.11.1) — `./gradlew testDebugUnitTest assembleDebug` tetap hijau.
- [ ] `bash release-v0.2.0.sh` → BUILD SUCCESSFUL, AAB ditandatangani, SHA-256 tercetak, `artifacts/` terisi.
- [ ] Akun Play terdaftar + identitas terverifikasi (personal: + verifikasi perangkat via aplikasi Play Console).
- [ ] App dibuat di Play Console; *App content* lengkap (privasi, ads, akses, rating, audiens, data safety).
- [ ] v0.2.0 di **Internal testing** → lulus **Pre-launch report** tanpa crash (ini bonus uji perangkat nyata dari Google).
- [ ] (Personal) Closed testing dengan ≥12 tester, 14 hari penuh → *Apply for production* → disetujui.
- [ ] Produksi: staged rollout 20% → 100%.
- [ ] Registry diperbarui (lihat `05-registry/`).

## Yang perlu disiapkan dari repo (tidak ada di sesi ini)

- Akses tulis ke repo `Niumination/QuranAnak` (buat tag & commit perubahan).
- `app/build.gradle` / `build.gradle.kts` asli untuk dicek `applicationId`, `versionName`, `versionCode`.
- ~~Ikon 512×512, feature graphic 1024×500~~ → **SELESAI** di `assets/`.
- ~~Alamat email kontak + kebijakan privasi~~ → **SELESAI** di `privacy-site/` (kontak: archk4li@gmail.com; proyek Vercel `qurananak-privasi` sudah dibuat, tinggal `vercel deploy --prod`).
- **Tersisa:** deskripsi dari `PLAY-STORE-LISTING.md` repo (copy ke Play Console) dan **≥2 tangkapan
  layar ponsel** dari perangkat nyata (ambil dari sesi `03-uji-perangkat`).
