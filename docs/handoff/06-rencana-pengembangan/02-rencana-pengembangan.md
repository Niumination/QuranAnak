# Rencana pengembangan berikutnya — QuranAnak

**Disusun:** 16 Des 2026 · **Dasar:** `01-analisis-akar-masalah.md`, laporan opencode `2e19b9b`
**Cara baca:** urut gelombang G0 → G4. Tiap gelombang punya **Kriteria Lulus** yang bisa diuji —
gelombang berikutnya tidak dimulai sebelum semuanya tercentang.

| Gelombang | Nama | Isi | Siapa | Perkiraan | Kriteria lulus |
|---|---|---|---|---|---|
| **G0** | Bukti & akar pasti | ekspor bukti repo, audit D1–D13, matriks uji TTS 3 perangkat | opencode + kamu | 1 hari | bukti terkirim; akar→item terpetakan; keputusan bump versi |
| **G1** | TTS defensif (v0.2.1) | perbaikan kode dari temuan G0 + tes + label | opencode | 1–2 hari | 13 item D berstatus PASS/N.A.; unit test baru hijau; APK v0.2.1 |
| **G2** | Uji perangkat & screenshot | jalankan `03-uji-perangkat` versi baru (A–J + K→N TTS); ambil ≥2 screenshot | kamu | 1–2 hari | formulir laporan terisi; lulus; screenshot ada |
| **G3** | Rilis Play v0.2.1 | keystore→AAB→internal→closed→produksi; Data Safety; privasi | opencode + kamu | 1 hari + 14 hari (bila akun personal) | v0.2.1 terbit / di closed testing |
| **G4** | Audio qari v0.3.0 | lisensi → rekaman → hosting → `AUDIO_BASE_URL` → build → uji | kamu + opencode | menunggu qari | 55/55 URL OK; 1 ayat diputar di 3 perangkat; label "sumber: qari" |
| **G5** | Pasca-rilis | analisis pemakaian (tanpa data pribadi), kualitas bacaan, konten tambahan | — | — | sesuai temuan |

---

> **STATUS per 16 Des 2026 (sesi 6–7, repo sudah publik):**
> - **G0 — SELESAI.** Audit atas kode nyata ada di `G0-AUDIT-TTS-HASIL.md` (D1 terkonfirmasi BUG).
> - **G1 — PATCH SELESAI & TERUJI DI SANDBOX**: `patch-v0.2.1/` — 16/16 unit test lulus,
>   `assembleDebug` + `assembleRelease` (unsigned) sukses. **Belum di-push** → `../opencode/LANGKAH-PUSH-v0.2.1.md`.
> - **Belum jalan:** push/CI, `bundleRelease` + signing di VPS, **G2** (uji HP; template
>   `../03-uji-perangkat/02-template-bukti-laporan-v0.2.1.md`), **G3** (Play), **G4** (audio qari).


## G0 — Bukti & akar pasti (mulai hari ini)

1. **Kirim bukti repo** (dari `opencode/STATUS-2026-12-16-sesi3.md` §3 A atau B):
   `verify-out.txt`, `release-out.txt`, `artifacts/SHA256SUMS-0.2.1.txt`, `git log --oneline -10`.
2. **Audit TTS** — jawab 13 item D di `01-analisis-akar-masalah.md` §2 D dalam satu tabel
   `item | status (OK/BUG/N.A.) | bukti (file:baris) | tindakan`. Boleh dikerjakan opencode.
3. **Matriks uji TTS** (kamu, 15 menit/HP) — 3 HP bila ada: Android baru + lama + satu tanpa
   data suara Arab:

   | Perangkat | Voice terpilih | Data suara Arab | Hasil "Dengar Ayat" | Catatan |
   |---|---|---|---|---|
   | infinix-gt-30-pro | [cek UI: tampil apa?] | ada/tidak | bunyi benar / pelafalan Indonesia / diam | |
   | HP 2 | | | | |
   | HP 3 | | | | |

   **Yang dicatat:** pesan status di Dengar & Tiru (nama voice? "TTS perangkat"?),
   apakah tombol **🔈 Pasang Suara Arab** membuka pengaturan yang benar, apakah setelah memasang
   data suara aplikasi langsung mengenali (tanpa restart).
4. **Keputusan versi:** build `2e19b9b` → `versionName 0.2.1`, `versionCode 3`
   (kecuali sudah ada AAB terunggah di Play → `versionCode` tetap wajib naik). Catat di `BUILD-STATUS.md`.
5. **Update test otomatis:** tambah unit test murni untuk logika pemilihan locale TTS
   (daftar kandidat berurutan: `ar-SA`, `ar-EG`, lalu Arab lain; `ar-XA` masuk kandidat) — tes
   tidak boleh bergantung pada engine nyata.

**Kriteria lulus G0:** tabel D terisi lengkap; matriks TTS 3 baris terisi; 1 keputusan versi tertulis;
`verify-out.txt` + `release-out.txt` diterima.

---

## G1 — TTS defensif → v0.2.1 (opencode, 1–2 hari)

Kerjakan **hanya** item D yang statusnya BUG/N.A. sesuai G0. Prioritas:

| Prio | Item | Perbaikan yang diminta |
|---|---|---|
| P0 | D1/D2 `<queries>` TTS | manifest: tambah `<queries><intent><action android:name="android.intent.action.TTS_SERVICE"/></intent></queries>`; **jangan** hardcode package Google saja |
| P0 | D3 kandidat locale | urutan `ar-SA` → `ar-EG` → `ar-XA` → Araba lain (`ar`, `ar-*`) yang tersedia di `getVoices()`; hanya pilih yang `!isNetworkConnectionRequired` bila ada offline-able |
| P0 | D7 race inisialisasi | semua `speak()` menunggu `onInit(SUCCESS)`; bila `onInit` gagal → state error dengan pesan + tombol pengaturan (bukan diam) |
| P0 | D6 re-check | `onResume` (setelah kembali dari pengaturan) → baca ulang voice; tampilkan voice baru tanpa restart |
| P1 | D4/D5 pilih `Voice` sungguhan | `getVoices()` + cocokkan locale + quality/network → `setVoice()` (bukan `setLanguage` saja) |
| P1 | D8 callback | `UtteranceProgressListener` → reset state tombol di main thread; `onError` → pesan |
| P1 | D10 pesan `onInit != SUCCESS` | "Mesin TTS tidak tersedia. Pasang/pilih mesin di pengaturan." + tombol |
| P1 | D11 urutan API | `setLanguage`/`setVoice` dulu, baru `setSpeechRate` |
| P2 | D9 `shutdown()` | panggil di `onDestroy` layar pemilik TTS |
| P2 | D13 | pastikan TIDAK ada fallback diam-diam ke locale default non-Arab untuk teks Arab |

**Deliverable G1:**
- Diff ringkas + catatan: item mana yang ternyata bukan bug (jangan diutak-atik).
- Test baru untuk pemilihan kandidat voice (unit, tanpa engine).
- `./gradlew testDebugUnitTest assembleDebug assembleRelease bundleRelease` hijau.
- APK v0.2.1 dikirim ke HP; **SHA-256 penuh** dicatat di `BUILD-STATUS.md` (jangan terpotong).
- Label UI tetap: sumber suara = TTS; tombol "Pasang Suara Arab"; nama voice (bila terbaca) di
  baris status — mis. "Suara Arab: Google TTS ar-SA".
- `AUDIO_BASE_URL` tetap kosong; **tidak ada** entri audio baru; tidak ada izin baru.

**Kriteria lulus G1:** semua item D berstatus PASS/N.A. dengan bukti; APK v0.2.1 terpasang di
infinix; "Dengar Ayat Lengkap" memakai voice Arab (dibuktikan 1 tangkapan layar status + rekaman
layar pendek opsional); unit test hijau; CI hijau.

---

## G2 — Uji perangkat & screenshot (kamu, 1–2 hari)

1. Jalankan `03-uji-perangkat/01-checklist-runtime.md` **versi diperbarui** (ada bagian K–N baru
   untuk TTS) di 2 perangkat → isi `02-template-bukti-laporan.md` → verdict.
2. Ambil **≥2 tangkapan layar ponsel** untuk Play (peta petualangan, layar surah/Dengar & Tiru,
   kuis, setoran) → simpan `04-rilis-play/assets/screenshots/`.
3. Tulis ringkasan hasil ke `BUILD-STATUS.md` (mengganti "belum terverifikasi").

**Kriteria lulus G2:** laporan terisi + verdict LULUS; 0 P0 gagal; ≥2 screenshot siap unggah.

---

## G3 — Rilis Play v0.2.1 (opencode + kamu)

Urut sesuai `04-rilis-play/`:

1. `02-cek-sebelum-upload.md` → `verify.sh` tanpa FAIL (targetSdk **36**, AGP ≥ 8.9.1, Gradle ≥ 8.11.1).
2. `01-signing-release.md` → keystore di `~/keys/qurananak/` (BUKAN repo), `key.properties` ter-ignore.
3. `release-v0.2.0.sh` (dipakai untuk 0.2.1 — ganti `VERSION_NAME/VERSION_CODE` di skrip atau env) →
   AAB + APK + `SHA256SUMS-0.2.1.txt` di `artifacts/`; **verifikasi tanda tangan cetak lengkap**.
4. Tag `v0.2.1`; push.
5. Play Console: isi App content (privasi URL live, Data Safety, rating, Families, content rights),
   upload **Internal testing** → Pre-launch report → **Closed testing** (bila akun personal) →
   produksi staged 20→100%.
6. **Privasi (G3-a):** tambahkan ke `privacy-site/kebijakan-privasi/index.html` paragraf:

   > **Layanan text-to-speech (TTS) perangkat.** Aplikasi memakai mesin TTS yang ada di perangkat
   > untuk membacakan ayat bila rekaman audio belum tersedia. Mesin TTS tersebut milik sistem/aplikasi
   > lain; sebagian mesin dapat memproses teks melalui layanannya. Teks yang dibacakan hanyalah teks
   > ayat Al-Qur'an — tidak ada data pribadi Anak yang dikirim.

   → redeploy `vercel deploy --prod` → cek HTTP 200. (Teks sudah saya tambahkan juga di
   `04-rilis-play/privacy-site/` workspace ini — lihat catatan di README folder.)

**Kriteria lulus G3:** AAB v0.2.1 bertanda tangan + SHA-256 tercatat; Play Console menerima upload
(targetSdk 36 terbukti); build ada di Internal testing; privasi memuat paragraf TTS; URL terpasang
di App content.

---

## G4 — Audio qari v0.3.0 (jalur paralel, bisa mulai kapan pun)

| Langkah | Siapa | Dokumen | Status |
|---|---|---|---|
| Kirim surat ke 3–5 kandidat qari | kamu | `01-audio-qari/03-surat-permohonan-lisensi.docx` | ☐ |
| Tanda tangan perjanjian non-eksklusif | kamu + qari | `01-audio-qari/02-template-perjanjian-lisensi.docx` | ☐ |
| Terima rekaman mentah, potong per ayat, konversi 80 kbps mono | opencode (boleh dibantu ffmpeg) | `01-audio-qari/05-protokol-nama-file-dan-media.md` | ☐ |
| Validasi paket: `siapkan-paket-audio.py` → PASS 55/55 | opencode | tools di `01-audio-qari/tools/` | ☐ |
| Hosting (Vercel project baru `qurananak-audio` / R2 / VPS) | opencode | `01-audio-qari/04-panduan-hosting-audio.md` | ☐ |
| Cek URL: `cek-url-audio.py` → 55/55 OK (200, audio/*, Accept-Ranges) | opencode | idem | ☐ |
| Isi `AUDIO_BASE_URL` → build **v0.3.0** (`versionCode` naik) | opencode | `docs/F1-AUDIO-QARI.md` repo | ☐ |
| Uji: 1 ayat diputar di 3 perangkat; mode pesawat → pesan halus; label "Sumber suara: qari" | kamu | `03-uji-perangkat` §H | ☐ |
| Upload v0.3.0 (update, tanpa closed testing ulang) | opencode + kamu | `04-rilis-play/03-...` | ☐ |

**Kriteria lulus G4:** 55/55 URL OK; aplikasi menampilkan "Sumber suara: qari"; 1 ayat terdengar
di perangkat nyata; label suara di Dengar & Tiru/Dasbor berganti otomatis dari TTS → qari.

---

## G5 — Pasca-rilis (belum dijadwalkan; ide yang dicatat)

- Kualitas: uji A/B voice TTS per HP, kumpulkan umpan balik ortu lewat WhatsApp group tester.
- Konten: surah tambahan **setelah** telaah guru (jangan lebih dulu).
- Lencana/strike mingguan: ide; jangan tambah permukaan baru sebelum v0.3.0 stabil.
- Analitik: **tidak** — keputusan desain "tanpa pelacakan" dipertahankan; umpan balik manual.

---

## Keputusan yang dibutuhkan sekarang (kamu)

| # | Keputusan | Pilihan | Saran |
|---|---|---|---|
| K1 | Versi untuk `2e19b9b` | `0.2.1` (code 3) vs tetap `0.2.0` | **0.2.1** — jejak jelas; 0.2.0 belum pernah ke Play |
| K2 | Kerjakan G1 sebelum G3? | ya / tidak | **ya** — murah, menutup hipotesis D1–D5 yang bisa menghantui review |
| K3 | Akun Play organisasi vs personal | — | organisasi bila ada badan usaha (hemat 14 hari) |
| K4 | Mulai G4 sekarang? | — | **ya, kirim surat hari ini** — waktu tunggu qari paling panjang |

## Ringkasan apa yang dijalankan opencode (urutan perintah)

```bash
# G0
bash opencode/verify.sh > verify-out.txt 2>&1 || true
git log --oneline -10 > log-10.txt
grep -n "TTS_SERVICE" app/src/main/AndroidManifest.xml

# G1 setelah audit: edit TtsHelper/manifest → 
./gradlew testDebugUnitTest assembleDebug assembleRelease

# G3
bash 04-rilis-play/release-v0.2.0.sh     # dengan VERSION_NAME=0.2.1 VERSION_CODE=3
cd 04-rilis-play/privacy-site && vercel deploy --prod
```
