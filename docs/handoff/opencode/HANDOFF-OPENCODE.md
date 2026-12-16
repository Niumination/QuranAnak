# HANDOFF → opencode lokal

Dokumen ini untuk **opencode** (agent di mesinmu) — kelanjutan dari sesi Arena 16 Des 2026.
Semua yang bisa dikerjakan tanpa repo sudah selesai di paket ini; sisa pekerjaan butuh akses ke
repo `Niumination/QuranAnak` yang ada **di mesin lokalmu**.

- Ringkasan paket: `../00-MULAI-DI-SINI.md` (root paket)
- **Prompt siap tempel untuk opencode:** `PROMPT-OPENCODE.md`
- **Skrip verifikasi keadaan repo:** `verify.sh` (jalankan dari root repo)

---

## 0. Keadaan sekarang (jujur, per 16 Des 2026)

| Hal | Status | Bukti |
|---|---|---|
| Kode v0.2.0 (`01bec66`) | ada di repo lokalmu (di sesi Arena: repo 404 → tidak terverifikasi ulang) | ringkasan sesi 1 |
| Unit test | 7/7 lulus (klaim sesi 1) | — |
| CI run `49613031365` | hijau (klaim sesi 1) | — |
| Uji perangkat nyata | **BELUM** | `../03-uji-perangkat/` |
| Telaah guru | **BELUM** | `../02-telaah-guru/` |
| Audio qari | **BELUM** (v0.3.0) | `../01-audio-qari/` |
| Keystore / Play Console | **BELUM** | `../04-rilis-play/` |
| **targetSdk** | **34 → WAJIB 36** (Play sejak 31 Agu 2026) | `../04-rilis-play/02-cek-sebelum-upload.md` §2 |
| Aset Play: ikon 512, feature graphic 1024×500 | **SELESAI** | `../04-rilis-play/assets/` |
| Kebijakan privasi (HTML) | **SELESAI (file)**; proyek Vercel `qurananak-privasi` sudah dibuat | §5 di bawah |
| Lisensi 55 terjemahan Indonesia | **BELUM DIPUTUSKAN** | `../04-rilis-play/06-asesmen-policy-dan-rating.md` §C |

---

## 1. Peta file paket → tujuan di repo/eksternal

Salin `/home/user` (isi paket) ke mesinmu, misalnya ke `~/qurananak-handoff/`. Lalu:

| Dari paket | Ke mana |
|---|---|
| `02-telaah-guru/01-surat-permohonan-telaah.docx`, `03-formulir-telaah.docx`, `04-formulir-telaah.xlsx`, `02-instruksi-penelaah.md` | kirim ke guru/ustaz (isi kolom teks dulu — §4) |
| `02-telaah-guru/00-...` | — |
| `01-audio-qari/02-...docx`, `03-...docx` | kirim ke kandidat qari (§ `01-daftar-kandidat.md`) |
| `01-audio-qari/tools/*.py`, `log-unduhan-audio.csv` | taruh di repo `tools/audio/` (atau `docs/audio/`) |
| `03-uji-perangkat/*` | cetak/pakai saat uji HP |
| `04-rilis-play/assets/ikon-qurananak-512.png` | Play Console → Store listing → App icon |
| `04-rilis-play/assets/feature-graphic-1024x500.png` | Play Console → Store listing → Feature graphic |
| `04-rilis-play/assets/ikon-qurananak-master-1024.png` | sumber ikon adaptive Android (opsional, §6) |
| `04-rilis-play/privacy-site/` | deploy ke Vercel (§5) |
| `04-rilis-play/release-v0.2.0.sh` | `scripts/release-v0.2.0.sh` di repo |
| `opencode/verify.sh` | jalankan sekali, jangan perlu di-commit |
| `05-registry/ecosystem-entry.qurananak.json` | gabungkan ke registry (eksternal repo, sesuai tempat `ecosystem-vps.json` biasanya) |
| `00-…` `README.md` tiap folder | `docs/handoff/` di repo (arsip) |

> ⚠️ **Jangan commit**: keystore, `key.properties`, password, berkas identitas, atau folder `Unselected`.

---

## 2. FASE 1 — Bump target API 34 → 36 (BLOCKER Play, kerjakan pertama)

Rujukan lengkap: `../04-rilis-play/02-cek-sebelum-upload.md` §2. Ringkasnya:

1. `gradle/wrapper/gradle-wrapper.properties` → `gradle-8.11.1-bin.zip`
   (atau `./gradlew wrapper --gradle-version 8.11.1`)
2. AGP → **8.9.1** (di `libs.versions.toml` / `plugins { id("com.android.application") version "8.9.1" }` / classpath — satu tempat saja).
3. `app/build.gradle.kts`:
   ```kotlin
   android {
       compileSdk = 36
       defaultConfig { targetSdk = 36 }   // minSdk tetap 24
   }
   ```
4. SDK Platform 36 terpasang (Android Studio SDK Manager, atau `sdkmanager "platforms;android-36"`).
5. `./gradlew testDebugUnitTest assembleDebug` → **harus tetap hijau**.
6. Cek perubahan perilaku target 36 yang bisa memecah UI (detail di dokumen 02 §2.5):
   **edge-to-edge** (Android 15/16) dan **predictive back** (Back harus lewat `BackHandler`/
   `OnBackPressedDispatcher`). Uji di HP Android 14/15/16.
7. Perbarui workflow CI bila perlu (SDK 36 di runner, JDK 17).

Kriteria selesai: `grep targetSdk app/build.gradle.kts` → `36`; `./gradlew testDebugUnitTest` hijau;
APK release/debug terpasang di HP; checklist `03-uji-perangkat` bagian A–I diulang untuk build baru.

## 3. FASE 2 — Signing release

Rujukan: `../04-rilis-play/01-signing-release.md` (semua perintah ada di sana).

```bash
# di repo root (JDK 17+)
mkdir -p ~/keys/qurananak && cd ~/keys/qurananak
keytool -genkeypair -v -keystore qurananak-release.keystore -alias qurananak \
  -keyalg RSA -keysize 4096 -validity 10000 -storetype PKCS12 \
  -dname "CN=Niumination, OU=QuranAnak, O=Niumination, L=Aceh Tengah, ST=Aceh, C=ID"
```

- `key.properties` di root repo (jangan di-commit!), `.gitignore` memuat `key.properties`, `*.keystore`.
- Tambah `signingConfigs.release` + `buildTypes.release` di `app/build.gradle.kts` (snippet di dok 01 §4a).
- `isMinifyEnabled = false` untuk rilis pertama. **Jangan nyalakan R8 dulu.**

## 4. FASE 3 — Isi formulir telaah dari repo (untuk opencode)

Tugas: isi `../02-telaah-guru/04-formulir-telaah.xlsx`:

- Sheet `PETUNJUK` → abaikan. Sheet per surah (Al-Fatihah … Al-Fil): isi kolom **B** (`Teks Arab (sekarang)`)
  dan **C** (`Terjemahan (sekarang)`) dari `Content.kt` — **salin apa adanya (verbatim)**.
- Sheet `KUNCI-KUIS`: isi kolom Pertanyaan, Opsi A–D, Kunci per surah dari kode kuis.
- **Jangan mengubah** teks yang ada di kode. Hanya menyalin ke xlsx.
- Petunjuk: cari `Content.kt` (`find app/src -name Content.kt`); baca struktur data 11 surah / 55 ayat;
  cocokkan urutan: Al-Fatihah, An-Nas, Al-Falaq, Al-Ikhlas, Al-Masad, An-Nasr, Al-Kafirun,
  Al-Kawthar, Al-Ma'un, Quraisy, Al-Fil (7,6,5,4,5,3,6,3,7,4,5 = 55).
- Cek juga `surah` number per surah di kode vs `log-unduhan-audio.csv` (nomor mushaf 1,114,113,…,105):
  bila kode memakai nomor lain, catat dan sesuaikan nama file audio nanti.
- Setelah terisi: `python3 -c "from openpyxl import load_workbook; ..."` cek jumlah sel B/C terisi = 55.

## 5. FASE 4 — Kebijakan privasi → URL publik

Proyek Vercel **`qurananak-privasi`** sudah dibuat di akunmu (id `prj_VU7A5c29Kzye4ZcQWxlgkjsEsLMM`)
tetapi **belum ada deployment** (konektor Arena gagal kirim payload). Dari mesin lokal, salah satu:

```bash
cd /path/ke/paket/04-rilis-play/privacy-site
vercel login            # sekali
vercel link --project qurananak-privasi
vercel deploy --prod    # → https://qurananak-privasi.vercel.app/kebijakan-privasi/
```

atau lewat dashboard: vercel.com → project `qurananak-privasi` → drag folder `privacy-site`.
Verifikasi: buka `https://qurananak-privasi.vercel.app/` → harus redirect ke `/kebijakan-privasi/`;
halaman tanpa login; tidak ada cookie. Lalu tempel URL ke Play Console → App content → Privacy policy.
(Isi kebijakan memakai kontak `archk4li@gmail.com` — ganti di `kebijakan-privasi/index.html` bila perlu lalu deploy ulang.)

## 6. FASE 5 — (opsional) ikon adaptive Android

Aset Play sudah final (`ikon-qurananak-512.png`). Bila mau ikon launcher Android memakai desain yang
sama: `ikon-qurananak-master-1024.png` → potong jadi `ic_launcher_foreground` + background warna
`#0E2A33`, buat `mipmap-anydpi-v26/ic_launcher.xml`. Tidak wajib untuk rilis — hanya kosmetik.

## 7. FASE 6 — Build rilis + bukti

```bash
# di repo root
bash /path/ke/paket/opencode/verify.sh          # cek keadaan repo (laporan PASS/GAGAL)
bash /path/ke/paket/04-rilis-play/release-v0.2.0.sh   # test + AAB/APK + sha256 ke artifacts/
git tag -a v0.2.0 -m "QuranAnak v0.2.0" && git push origin v0.2.0
```

`release-v0.2.0.sh` mencetak sidik jari sertifikat + izin APK; simpan lognya ke `artifacts/`.
Uji APK release di HP sebelum upload (`03-uji-perangkat`).

## 8. FASE 7 — Play Console (manual, ikuti dokumen berurutan)

1. Daftar akun (US$25) — putuskan **organisasi vs personal**:
   `../04-rilis-play/05-timeline-dan-biaya.md` §2.
2. Create app → isi App content memakai:
   - `04-data-safety-worksheet.md` (jawaban siap salin)
   - `06-asesmen-policy-dan-rating.md` (content rating, Families, content rights)
   - URL kebijakan privasi dari FASE 4
3. Upload AAB → **Internal testing** → Pre-launch report.
4. (Personal) **Closed testing 12 tester × 14 hari** → *Apply for production*.
5. Production → staged rollout 20% → 100%.
   Langkah persis: `../04-rilis-play/03-upload-internal-testing.md`.

## 9. FASE 8 — Hal yang masih butuh manusia (tidak bisa di-agent)

| Hal | Siapa | Pakai |
|---|---|---|
| Telaah teks & makna | guru/ustaz | `02-telaah-guru/01-surat...docx` + formulir |
| Rekaman + izin qari | qari/pemilik rekaman | `01-audio-qari/03-surat...docx` + perjanjian |
| Uji di HP | kamu | `03-uji-perangkat/01-checklist-runtime.md` |
| Keputusan lisensi terjemahan | kamu | `04-rilis-play/06-...` §C: cari sumber atau tulis ulang terjemahan sendiri lalu telaah |
| Bayar US$25 + verifikasi identitas | kamu | Play Console |

## 10. Definisi selesai keseluruhan

- [ ] `verify.sh` → PASS (termasuk targetSdk 36).
- [ ] APK release terpasang & checklist 03 lulus → `BUILD-STATUS.md` diperbarui.
- [ ] AAB v0.2.0 + SHA-256 di `artifacts/`; tag `v0.2.0` ada di remote.
- [ ] URL kebijakan privasi hidup & terpasang di Play Console.
- [ ] v0.2.0 ada di Internal testing; closed testing berjalan (bila personal).
- [ ] ≥1 formulir telaah bertanda tangan; koreksi B diterapkan & diparaf.
- [ ] Registry (`ecosystem-vps.json` dst.) memuat status baru (gabungkan `05-registry/ecosystem-entry.qurananak.json`).
- [ ] (v0.3.0) audio: perjanjian tertanda tangan → `siapkan-paket-audio.py` PASS → hosting → `cek-url-audio.py` 55/55 → `AUDIO_BASE_URL` → build.
