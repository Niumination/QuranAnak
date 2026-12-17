# Rencana Pengembangan v0.2.1 — QuranAnak

Ringkasan padat dari paket `06-rencana-pengembangan/` (arsip lengkap: `docs/handoff/06-rencana-pengembangan/`).
Fokus: suara TTS Arab pada "Dengar Ayat" dan jalan menuju rilis Play v0.2.1.

## Akar masalah TTS (hasil audit G0 atas kode `2e19b9b`)

- **D1 (BUG, terkonfirmasi):** `AndroidManifest.xml` tidak punya `<queries>` untuk `android.intent.action.TTS_SERVICE` — sejak Android 11 aplikasi bisa gagal me-bind mesin TTS di HP baru.
- **D13 (BUG):** bila tidak ada voice Arab, teks Arab tetap di-`speak()` dengan locale terakhir (sering `id-ID`) → terdengar "pelafalan Indonesia" tanpa peringatan.
- **D7/D10 (BUG):** `speak()` dipanggil sebelum `onInit(SUCCESS)` dan permintaan hilang diam-diam; `onInit` gagal pun tidak ada pesan.
- **D6/D8/D9 (BUG/sebagian):** voice baru setelah memasang data suara tidak dikenali sampai restart; tidak ada `UtteranceProgressListener`; `shutdown()` bocor bila engine belum siap.
- **D3/D5/D11 (sebagian):** urutan kandidat locale belum eksplisit (`ar-XA`), voice hanya-online dibuang tanpa membedakan pesan, urutan voice→rate belum konsisten.
- **Akar non-kode:** belum ada rekaman qari berlisensi (semua suara = TTS perangkat) dan mesin TTS tidak bisa meniru tajwid — plafon kualitas tidak bisa ditembus lewat kode.

## Gerbang pengembangan G0–G3

| Gerbang | Tujuan | Status |
|---|---|---|
| **G0** | Audit 13 item D atas kode nyata + matriks uji TTS + keputusan versi | **Selesai** — `G0-AUDIT-TTS-HASIL.md`: 6 BUG penuh, 4 sebagian, 2 OK, 1 N.A. |
| **G1** | Patch TTS defensif v0.2.1: manifest `<queries>`, TtsHelper v2, TtsVoicePolicy, tes, label | **Patch selesai**, terkompilasi, 16/16 unit test lulus di sandbox; sudah diterapkan ke repo (lihat bawah) |
| **G2** | Uji di HP nyata (checklist A–J + K–N TTS), isi formulir laporan, ambil ≥2 screenshot Play | **Belum** — butuh perangkat fisik |
| **G3** | Rilis Play v0.2.1: keystore → AAB bertanda tangan → internal/closed testing → produksi; Data Safety; redeploy privasi | **Belum** — butuh akun Play Console |

## Yang SUDAH diterapkan ke repo ini

- Branch `v0.2.1-tts` dan `v0.2.1-ui-jejak` sudah di-merge ke `main` lokal:
  - `867c36a` — fix(tts) v0.2.1: `<queries>` TTS_SERVICE, **TtsHelper v2** (state machine, antrean onInit, `refresh()` onResume, tanpa fallback diam-diam, `UtteranceProgressListener`), **TtsVoicePolicy** + **9 unit test**, `allowBackup=false`, versi 0.2.1/3.
  - `e1f84f2` — feat(ui): desain **Jejak Petualangan** diterapkan (prototipe di `docs/handoff/07-prototipe-frontend/`).
- Paket arsip `06-rencana-pengembangan`, `07-prototipe-frontend` dan dokumen sesi `opencode-2026-12-16` tersimpan di `docs/handoff/`.

## Sisa pekerjaan — butuh manusia / akses luar

- **G2 uji HP:** pasang APK di perangkat (infinix-gt-30-pro dkk.), isi `03-uji-perangkat/02-template-bukti-laporan-v0.2.1.md`, ambil screenshot Play.
- **Telaah guru:** kirim surat + formulir telaah; isi xlsx dari `Content.kt` sebelum dikirim.
- **Audio qari (v0.3.0):** surat lisensi ke qari, rekaman, hosting, isi `AUDIO_BASE_URL`, uji putar.
- **Play Console:** keystore/AAB bertanda tangan di VPS, upload internal → closed → produksi, Data Safety, rating, Families.
- **Lisensi terjemahan:** 55 terjemahan (sumber Kemenag RI) belum diputuskan lisensinya.
- **Privasi:** redeploy situs privasi (`vercel deploy --prod`) agar paragraf §4a TTS live.
