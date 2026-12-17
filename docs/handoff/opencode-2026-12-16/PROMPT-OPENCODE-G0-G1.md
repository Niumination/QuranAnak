# PROMPT SIAP TEMPEL — G0/G1 (audit & perbaikan TTS)

Untuk opencode di root repo lokal. Ganti `PAKET=` sesuai lokasi paket handoff.
Latar lengkap: `$PAKET/06-rencana-pengembangan/01-analisis-akar-masalah.md` dan `02-rencana-pengembangan.md`.

---

```
Kamu melanjutkan QuranAnak setelah commit 2e19b9b (TtsHelper: pilih voice Arab, rate 0.78 untuk anak;
status suara + tombol "Pasang Suara Arab" di Dengar & Tiru dan Dasbor Orang Tua; AUDIO_BASE_URL tetap kosong).
Paket rujukan: PAKET=/path/ke/paket-lanjutan

KERJAKAN G0 DULU — AUDIT, JANGAN MENGUBAH KODE:
1. Untuk 13 item D1..D13 di $PAKET/06-rencana-pengembangan/01-analisis-akar-masalah.md §2 D,
   buat tabel: item | status (OK/BUG/N.A.) | bukti (file:baris) | usulan tindakan minimal.
   Fokus pertama: D1 (manifest <queries> android.intent.action.TTS_SERVICE — wajib sejak API 30),
   D3 (kandidat locale harus mencakup ar-XA), D4/D5 (pakai getVoices() + setVoice(), hindari
   voice requiresNetwork bila ada offline), D6 (re-check voice saat onResume setelah kembali dari
   pengaturan TTS), D7 (jangan speak() sebelum onInit SUCCESS), D11 (setLanguage/setVoice SEBELUM
   setSpeechRate), D9 (shutdown di onDestroy).
2. Tulis hasil audit ke $PAKET/06-rencana-pengembangan/G0-AUDIT-TTS.md (buat file).
3. Catat SHA-256 PENUH semua artefak v0.2.0/2e19b9b yang ada + versionName/versionCode yang
   sekarang di app/build.gradle(.kts). Kalau build 2e19b9b belum pernah diunggah ke Play:
   usulkan naik ke versionName 0.2.1 / versionCode 3 (jangan ubah dulu — tunggu instruksi).
4. Jalankan: bash $PAKET/opencode/verify.sh > verify-out.txt 2>&1 || true ; git log --oneline -10

SETELAH AUDIT DISETUJUI, KERJAKAN G1 (v0.2.1):
- Perbaiki HANYA item D berstatus BUG, sesuai prioritas P0 lalu P1 di
  $PAKET/06-rencana-pengembangan/02-rencana-pengembangan.md §G1.
- Tambah unit test untuk logika pemilihan kandidat locale TTS (ar-SA → ar-EG → ar-XA → ar lain;
  tanpa bergantung engine nyata).
- ./gradlew testDebugUnitTest assembleDebug assembleRelease harus hijau.
- Jangan sentuh: teks ayat/terjemahan, AUDIO_BASE_URL (tetap kosong), izin manifest selain
  <queries> TTS, dependensi baru, label "Sumber suara: TTS perangkat" (pertahankan), minify/R8.
- Laporkan diff ringkas + item D yang terbukti BUKAN bug (jangan diubah).
```

---

## Yang tidak boleh dilakukan (ringkas, untuk opencode)

- Jangan mengubah teks ayat untuk memperbaiki TTS (mis. menyisipkan koma/jeda ke dalam ayat).
- Jangan memakai TTS non-Arab sebagai pengganti diam-diam — lebih baik pesan jelas.
- Jangan menambah izin, SDK, analytics, iklan.
- Jangan menurunkan/menghapus label "Sumber suara: TTS perangkat" selama audio qari belum ada.
- Jangan menyalakan minify/R8 di rilis ini; jangan commit keystore.
