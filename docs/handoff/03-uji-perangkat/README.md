# 03 — Uji runtime di perangkat nyata

**Status saat ini: BELUM TERVERIFIKASI.** Build hijau + unit test lulus ≠ aplikasi berjalan benar.
Blok ini menutup celah itu dengan checklist yang bisa dijalankan siapa pun dalam ±45–60 menit per
perangkat, tanpa perlu laptop (semua bisa dari HP), atau lebih cepat dengan adb.

**Definisi selesai (DoD):**

- [ ] APK v0.2.0 terpasang di ≥1 perangkat Android nyata (minSdk 24 → Android 7.0+).
- [ ] Bagian **A–J** checklist dikerjakan; semua butir **P0** lulus tanpa crash.
- [ ] Laporan diisi di `02-template-bukti-laporan.md` dengan verdict **LULUS / LULUS DENGAN
      CATATAN / GAGAL**.
- [ ] Setiap kegagalan punya bukti (tangkapan layar / logcat / langkah reproduksi) dan tiket perbaikan.
- [ ] Hasil dilaporkan balik ke `BUILD-STATUS.md` di repo (ganti "belum terverifikasi").

**Perangkat yang disarankan:**

| Prioritas | Perangkat | Kenapa |
|---|---|---|
| 1 | Android 14/15 (target 34) | target SDK; jalur perilaku terbaru |
| 2 | Android 7–8 (dekat minSdk 24) | menangkap API yang belum ada |
| 3 | Layar kecil / RAM 2–3 GB | performa & tata letak |
| 4 | Tablet / layar besar (opsional) | tata letak melar |

**File di folder ini:**

| File | Isi |
|---|---|
| `01-checklist-runtime.md` | Checklist A–J, ±60 butir: P0 wajib, P1 sebaiknya |
| `02-template-bukti-laporan.md` | Laporan hasil + verdict + template tiket |
| `03-perintah-adb-dan-logcat.md` | Perintah siap tempel untuk bukti & crash |
