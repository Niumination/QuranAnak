# Daftar kandidat & kriteria qari / pemilik rekaman

Pilih **3–5 kandidat** dan hubungi paralel (surat di `03-surat-permohonan-lisensi.md`).
Target: satu tanda tangan dalam 1–3 minggu. Kalau kandidat A diam 7 hari, kandidat B sudah jalan.

## A. Kriteria wajib

| Kriteria | Kenapa |
|---|---|
| Murajaah / hafiz, bacaan sesuai **riwayat Hafs 'an 'Asim** (standar mushaf Indonesia) | Aplikasi mengikuti mushaf Indonesia; beda riwayat = beda teks/tajwid |
| Bersedia menandatangani lisensi tertulis non-eksklusif | Tanpa itu, tidak boleh dipakai (Play bisa men-takedown) |
| Rekaman bersih: tanpa musik, tanpa suara latar, tanpa pengumuman/iklan | Anak mendengar ayat murni; juga menghindari masalah hak atas musik latar |
| Setuju dipotong per ayat dengan jeda jelas antar-ayat | Kontrak file `s{surah}_a{ayah}.mp3` per ayat |
| Bisa menyediakan WAV/MP3 ≥128 kbps, mono, 44,1 kHz | Kualitas minimum; lihat `05-protokol-...` |

## B. Kriteria nilai tambah

- Qari **lokal Aceh** (Gayo/Aceh) — nilai kebanggaan daerah + gampang ditemui tatap muka; surat
  bisa diantar langsung bersama formulir cetak.
- Punya rekaman Juz 30 **per ayat** yang sudah rapi (bukan satu file panjang) — hemat waktu edit.
- Masjid/TPA/pondok tahfiz setempat yang sudah terlihat merekam santri — biasanya terbuka.
- Bersedia namanya dicantumkan di aplikasi ("Qari: …") — juga bukti atribusi untuk review.

## C. Jalur tanpa negosiasi: rekaman berlisensi terbuka

Beberapa arsip/kanal menyatakan rekaman mereka berlisensi terbuka. **Aturan keras:**

1. **Verifikasi sendiri di hari pemakaian** — buka halaman sumber, temukan pernyataan lisensi
   (CC-BY/CC-BY-SA/domain publik), simpan tangkapan layar + URL + tanggal ke
   `bukti-lisensi/` di folder ini, per file.
2. Lisensi CC-BY/CC-BY-SA **wajib atribusi** (nama, judul, lisensi, tautan) — tulis atribusinya
   di halaman "Tentang" aplikasi dan `PLAY-STORE-LISTING.md`.
3. Kalau ragu soal lisensi → **anggap tidak berlisensi** dan jangan dipakai.
4. Jangan mengandalkan ingatan/klaim orang lain soal "itu kan gratis" — harus tertulis.

> Catatan: saya tidak bisa memverifikasi lisensi situs mana pun dari sini. Jangan pakai nama
> qari/lembaga tertentu sebelum situs resminya kamu cek sendiri dan pernyataan lisensinya kamu simpan.

## D. Tabel pelacakan kandidat (salin & isi)

| # | Nama / lembaga | Kontak | Jalur | Tanggal hubungi | Balasan | Status | Catatan |
|---|---|---|---|---|---|---|---|
| 1 | | | lokal / nasional / arsip terbuka | | | belum dihubungi / menunggu / negosiasi / tanda tangan / ditolak | |
| 2 | | | | | | | |
| 3 | | | | | | | |
| 4 | | | | | | | |
| 5 | | | | | | | |

**Status yang mungkin:** `belum dihubungi` → `menunggu` → `negosiasi` → `menunggu tanda tangan`
→ `DITANDATANGANI` → `file diterima` → `terunggah` → `SIAP`.
Satu kandidat cukup untuk mulai; kandidat cadangan hanya dihubungi bila kandidat utama ditolak/diam >7 hari.

## E. Kalau semua jalur gagal

Aplikasi tetap rilis tanpa audio (sudah dirancang begitu: `AUDIO_BASE_URL` kosong = tanpa aksi).
Audio menjadi v0.3.0 kapan pun ada. Jangan pernah menurunkan standar lisensi demi mengejar rilis.
