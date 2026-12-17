# 06 — Rencana pengembangan pasca `2e19b9b`

Folder ini menjawab permintaan: *"telusuri semua akar masalah, lalu susun rencana pengembangan
langkah berikutnya"* — dipicu laporan opencode tentang suara TTS Arab.

| File | Isi |
|---|---|
| `01-analisis-akar-masalah.md` | Pohon akar masalah (5 akar), 13 item **[cek kode]** D1–D13, 9 masalah lain yang masih terbuka (M1–M9), daftar larangan |
| `02-rencana-pengembangan.md` | Rencana G0→G5 dengan kriteria lulus per gelombang, keputusan K1–K4, perintah ringkas |
| **`G0-AUDIT-TTS-HASIL.md`** | **HASIL AUDIT atas kode nyata `2e19b9b`** — tabel D1–D13 terisi dengan bukti file:baris, temuan dokumen (X1–X6), ringkasan patch, hasil kompilasi/test di sandbox, matriks uji HP |
| `G0-AUDIT-TTS-template.md` | Template audit siap isi (sudah terisi → lihat HASIL) |
| `patch-v0.2.1/` | **PATCH SIAP TERAPKAN** — `apply-v0.2.1.patch` (772 baris, 11 file), `files/` lengkap hasil akhir, `bukti/` (XML test + log Gradle), `README.md` cara pakai |
| `referensi-g1/*` | Referensi desain v0.2.1 sebelum kode terlihat (paket `…audio` nyata → lihat `patch-v0.2.1/files/audio/TtsHelper.kt` sebagai acuan final) |
| `../opencode/PROMPT-OPENCODE-G0-G1.md` | Prompt siap tempel untuk opencode (audit dulu, baru perbaiki) |

**Hasil sesi 6 (repo publik):** audit selesai — **D1 terkonfirmasi BUG**; patch v0.2.1 terkompilasi &
**16/16 unit test lulus** di sandbox, APK debug v0.2.1 ada di `../artifacts/QuranAnak-0.2.1-debug-sandbox.apk`.
Belum: commit/push, AAB rilis v0.2.1 (keystore VPS), uji HP.

**Perubahan lain yang menyertai sesi ini:**

- `03-uji-perangkat/01-checklist-runtime.md` — **bagian baru K–N** (suara TTS, label sumber,
  audio qari v0.3.0, Android 11+ `<queries>`), ringkasan eksekusi diperbarui.
- `04-rilis-play/privacy-site/kebijakan-privasi/index.html` + `07-kebijakan-privasi.md` — paragraf
  baru **4a. TTS perangkat** → **perlu redeploy** dari mesin lokal (`vercel deploy --prod` di
  `privacy-site/`) agar URL live ikut memuatnya.
- `05-registry/ecosystem-entry.qurananak.json` — diperbarui ke keadaan pasca-`2e19b9b`.

## TL;DR satu paragraf

Akar utamanya bukan kode: belum ada audio qari berlisensi, jadi semua suara adalah TTS perangkat.
Itu keadaan yang jujur dan sudah dilabeli dengan benar. Perbaikan `2e19b9b` (voice Arab berurutan,
rate 0.78, status + tombol pasang suara) menutup masalah *lingkungan HP*, tetapi ada 13 titik kode
yang harus diaudit — yang **paling mungkin** menjadi penyebab "pelafalan Indonesia" di HP baru:
tidak adanya `<queries>` untuk `TTS_SERVICE` (wajib sejak Android 11 → TTS gagal di-bind), kandidat
locale tanpa `ar-XA`, dan pemilihan voice yang belum lewat `getVoices()`. Langkah berikutnya:
**G0 audit → G1 v0.2.1 (perbaikan TTS) → G2 uji HP + screenshot → G3 rilis Play v0.2.1 →
G4 audio qari v0.3.0** — dengan G4 berjalan paralel sejak hari ini (surat ke qari).
