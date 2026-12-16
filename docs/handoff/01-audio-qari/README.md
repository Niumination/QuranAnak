# 01 — Audio qari berlisensi

**Status:** semua kontrak teknis sudah ada di repo (`F1-AUDIO-QARI.md`). Yang belum: rekaman, izin
tertulis, hosting. Folder ini menyiapkan ketiganya.

**Definisi selesai (DoD):**

- [ ] Perjanjian lisensi (`02-template-perjanjian-lisensi.md`) ditandatangani pemilik rekaman.
- [ ] 55 file MP3 (atau 55+ bila ada canal/cut) ada di hosting, sesuai `05-protokol-nama-file-dan-media.md`.
- [ ] `python3 tools/siapkan-paket-audio.py --audio-dir <folder> --out <out>` → **PASS**.
- [ ] `python3 tools/cek-url-audio.py --base-url <URL>` → 55/55 OK (200 + `Accept-Ranges: bytes`).
- [ ] `AUDIO_BASE_URL` di-build ke aplikasi (v0.3.0) dan aplikasi memutar 1 ayat uji di perangkat nyata.
- [ ] `tools/log-unduhan-audio.csv` semua baris `SIAP`.

## Urutan kerja

1. **Pilih kandidat** (`01-daftar-kandidat.md`) → 3–5 nama, prioritas: qari lokal Aceh > qari
   nasional yang murah dihubungi > arsip rekaman berlisensi terbuka.
2. **Kirim surat** (`03-surat-permohonan-lisensi.md`, ada versi WhatsApp singkat).
3. **Negosiasi + tanda tangan** (`02-template-perjanjian-lisensi.md`). Isi dulu semua `[...]`.
4. **Terima file mentah** (WAV/MP3 ≥128 kbps, lihat `05-...`), jalankan `siapkan-paket-audio.py`, unggah.
5. **Cek URL** (`tools/cek-url-audio.py`), lalu build v0.3.0 dengan `AUDIO_BASE_URL`.

## Catatan hukum praktis (bukan nasihat hukum)

- Lisan Qur'an = **bukan objek hak cipta**; yang dilisensikan adalah **rekaman suara** (hak
  terkait penyanyi/pemilik) dan **gambar** bila ada wajah di sampul/kanal.
- Karena itu **jangan pernah** mengambil MP3 dari YouTube, SoundCloud, arsip "Islami gratis", dsb.
  tanpa izin tertulis. `Lisensi tidak ada ≠ boleh dipakai`.
- Ada jalur yang **tidak butuh negosiasi**: rekaman dengan lisensi terbuka yang jelas. Sebelum
  memakai, verifikasi ulang lisensi situs sumbernya di hari pemakaian (lihat `01-daftar-kandidat.md` §C).
- Perjanjian dibuat **non-eksklusif, gratis, untuk aplikasi ini saja** — qari tetap bebas memakai
  rekamannya di mana pun. Ini biasanya membuat izin mudah diberikan.

## File di folder ini

| File | Untuk apa |
|---|---|
| `01-daftar-kandidat.md` | Kriteria + tabel pelacakan kandidat |
| `02-template-perjanjian-lisensi.md` / `.docx` | Perjanjian lisensi non-eksklusif — **siap tanda tangan** |
| `03-surat-permohonan-lisensi.md` / `.docx` | Surat permohonan pertama + template WhatsApp |
| `04-panduan-hosting-audio.md` | Pilihan hosting, biaya nyata, batas bandwidth, konfigurasi |
| `05-protokol-nama-file-dan-media.md` | Format teknis rekaman + penamaan sesuai kontrak |
| `tools/siapkan-paket-audio.py` | Menghasilkan `manifest.json` 55 ayat + memvalidasi folder audio |
| `tools/cek-url-audio.py` | Cek 55 URL di hosting: status, tipe, ukuran, Range |
| `tools/log-unduhan-audio.csv` | Pelacak per ayat: status lisensi/file/URL |
