# F1b — Audio Qari: lisensi, penamaan, hosting

Dokumen kerja untuk menyiapkan audio qari berlisensi. Kode aplikasi sudah siap
menerima file ini; yang belum ada adalah **rekaman + lisensi + hosting**-nya.

## 1. Kontrak nama file (dipakai `AudioRepository`)

Semua file diletakkan datar di satu direktori (`filesDir/audio/` di perangkat,
dan direktori yang sama di hosting):

| Isi | Pola | Contoh |
|---|---|---|
| Satu ayat penuh | `s{surah:03d}_a{ayah:03d}.mp3` | `s114_a001.mp3` |
| Potongan ayat (chunk) | `s{surah:03d}_a{ayah:03d}_c{chunk}.mp3`, chunk mulai 1 | `s114_a001_c2.mp3` |

- `surah`/`ayah` tiga digit dengan nol depan (mushaf: 001, 105–114), sama dengan
  `AudioRepository.fileName()` dan `tools/audio/*.py`.
- Ekstensi `.mp3`. Format lain tidak dibaca pemutar saat ini.
- Urutan chunk **harus sama** dengan urutan `chunks` di data surah
  (`Content.kt` / `ContentJuz30.kt`). Bila data chunk diubah, audio chunk
  harus dipotong ulang.

## 2. Syarat rekaman

1. Qari diakui, mutqin, dan bertajwid; makhraj, mad, dan waqaf benar.
2. Satu file = satu ayat (atau satu potongan), tanpa musik, tanpa efek,
   tanpa suara pembuka yang menutupi bacaan.
3. Volume konsisten antar file; noise floor rendah; tanpa clipping.
4. Tempo wajar untuk anak — tidak dipercepat.
5. Setiap potongan diawali dan diakhiri tepat pada batas kata, tanpa
   memotong mad di tengah.

## 3. Berkas lisensi (wajib, disimpan di luar repo publik)

Catat per qari/sumber:

- Nama qari dan negara/lembaga asal.
- Judul rekaman/album dan penerbit.
- Jenis lisensi: tertulis, menyebut hak **reproduksi, distribusi digital, dan
  penggunaan dalam aplikasi (termasuk versi berbayar)**.
- Cakupan: seluruh surah yang dipakai, potongan ayat, dan hak memotong ulang.
- Tanggal mulai/berakhir (bila ada), dan kontak pemberi izin.
- Bukti: PDF/email izin, disimpan di tempat aman, **tidak di-commit** bila
  mengandung data pribadi. Di repo hanya dicatat: `sumber`, `tanggal`,
  `berkas_bukti: <nama file di penyimpanan aman>`.

Bila memakai rekaman dari situs gratis: periksa ulang syarat situs — banyak
situs "free download" hanya mengizinkan unduhan pribadi, bukan redistribusi
di aplikasi. Tanpa izin redistribusi, rekaman tidak boleh dipakai.

## 4. Hosting

- HTTPS, tanpa autentikasi, tanpa query string dinamis (agar bisa di-cache).
- Struktur: `https://<host>/qurananak/audio/` lalu semua file dari Bagian 1.
- Header `Content-Type: audio/mpeg`, cache panjang (`Cache-Control: public,
  max-age=31536000, immutable`) karena nama file stabil per ayat.
- Ukuran: target satu ayat < 150 KB; satu surah pendek < 1 MB. APK tetap
  < 30 MB karena audio diunduh on-demand.
- Isi `AUDIO_BASE_URL` di `app/build.gradle.kts` dengan URL direktori tersebut
  (akhiri `/`). Kosong = aplikasi memakai TTS perangkat dan tidak mengunduh apa pun.

## 5. Urutan pengerjaan

1. Pilih qari + amankan izin tertulis (Juz 30 gelombang 1: An-Nas → Al-Fil
   + Al-Fatihah).
2. Rekam per ayat, lalu potong per chunk sesuai data aplikasi.
3. Normalisasi volume, ekspor MP3, cek dengar satu per satu.
4. Unggah ke hosting, uji `curl -I` tiap file (200 + `audio/mpeg`).
5. Isi `AUDIO_BASE_URL`, build, uji unduh di perangkat nyata.
6. Catat hasil review audio di `docs/CONTENT-REVIEW-CHECKLIST.md`.

## 6. Status saat ini

- [ ] Qari dipilih
- [ ] Izin tertulis diperoleh
- [ ] Rekaman gelombang 1 selesai
- [ ] Potongan chunk sesuai data
- [ ] Hosting aktif dan diuji
- [ ] `AUDIO_BASE_URL` diisi
- [ ] Uji unduh di perangkat nyata

Selama kotak di atas belum dicentang, aplikasi **wajib** menampilkan label
"TTS perangkat — rekaman qari belum tersedia" seperti yang sekarang.
