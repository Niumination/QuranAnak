# Laporan uji runtime — QuranAnak v0.2.0

Salin file ini per perangkat → `bukti/laporan-<perangkat>-<tanggal>.md`. Lampirkan foto tangkapan
layar di `bukti/`.

---

## 1. Identitas

| Isian | Nilai |
|---|---|
| Kode build | v0.2.0 debug — `01bec66` |
| APK | `QuranAnak-0.2.0-debug.apk` · SHA-256 `20f278bf3e4644c260e72c1b648b0b51c99fc8dbaedda60b4c64cc3dd7889e01` |
| Perangkat | `[merek, tipe]` |
| Android | `[versi, API level]` |
| RAM / penyimpanan | `[mis. 3 GB / 64 GB]` |
| Layar | `[ukuran/ppi]` |
| Penguji | `[nama]` |
| Tanggal & jam | `[…. WIB]` |
| Cara pasang | `[adb install / salin APK manual]` |
| Ada audio qari? | `[tidak — AUDIO_BASE_URL kosong / ya — URL: …]` |

## 2. Hasil per bagian

| Bagian | P0 lulus | P0 gagal | P1 catatan | Bukti (nama file foto/log) |
|---|---|---|---|---|
| A Instalasi | __/4 | | | |
| B Peta | __/4 | | | |
| C Baca ayat | __/2 | | | |
| D Rekam | __/4 | | | |
| E Putar/bandingkan | __/2 | | | |
| F Setoran | __/2 | | | |
| G Kuis | __/2 | | | |
| H Audio | `[__/__ atau H0]` | | | |
| I Batas waktu | __/3 | | | |
| J Ketahanan (P1) | — | | | |

## 3. Daftar kegagalan (satu blok per kegagalan)

```
ID         : T-001
Butir      : [mis. D2]
Tingkat    : P0 / P1
Langkah reproduksi :
   1.
   2.
   3.
Hasil diharapkan : 
Hasil nyata      : 
Bukti            : [nama file foto / baris logcat]
Dugaan penyebab  : [isi bila ada]
Status           : TERBUKA / DIPERBAIKI (<commit>) / DIBATALKAN (alasan)
```

## 4. Verdict

- ☐ **LULUS** — semua P0 lulus; P1 hanya kosmetik.
- ☐ **LULUS DENGAN CATATAN** — P0 lulus; ada P1 yang dicatat ke backlog dan tidak menghalangi rilis.
- ☐ **GAGAL** — ada P0 gagal; rilis ditahan sampai diperbaiki & diuji ulang.

**Syarat yang dipenuhi untuk verdict ini:** `[mis. semua A–I P0 lulus, 0 ANR selama 30 menit uji]`

Tanda tangan penguji: `[nama + tanggal]`

## 5. Setelah lulus

- [ ] Salin ringkasan ini ke `BUILD-STATUS.md` (repo) — ganti status "belum terverifikasi".
- [ ] Tempel tautan bukti di registry/katalog bila pola ekosistem mengharuskan.
- [ ] Kegagalan P1 → tambah ke backlog (jangan hapus dari laporan).
- [ ] Bila ada perubahan kode pasca-uji → **build baru, uji ulang minimal bagian yang terdampak.**

---

## Lampiran — daftar bukti yang dikumpulkan

| No | File | Isi | Bagian checklist |
|---|---|---|---|
| 1 | `A3-layar-awal.png` | tangkapan layar peta pertama | A |
| 2 | `D2-tolak-izin.png` | pesan setelah menolak izin mic | D |
| 3 | `F3-setelah-restart.png` | setoran masih ada setelah buka ulang | F |
| … | | | |
