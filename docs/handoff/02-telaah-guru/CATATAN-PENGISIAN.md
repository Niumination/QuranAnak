# Catatan Pengisian Formulir Telaah Guru

Dokumen: `04-formulir-telaah-terisi.xlsx` (hasil isi dari template `04-formulir-telaah.xlsx`).
Tanggal pengisian: 2026-12-16.

## Sumber data

- `app/src/main/java/id/niumination/qurananak/data/Content.kt` (SHA-256 `870a1230ec6b6186a53c490b1b7d91198367c446fd022ca90871bc29a9f66f41`)
- `app/src/main/java/id/niumination/qurananak/data/ContentJuz30.kt` (SHA-256 `1f3af9c7bf51942fdaf94089e79d6d5ce49d08a36e237a1f0f2c796c3db4e017`)

Tidak ada file Kotlin yang diubah. Nilai disalin secara program (bukan diketik ulang) dengan
membaca literal string Kotlin, lalu diverifikasi ulang dengan perbandingan string persis.

## Yang diisi

1. **11 sheet surah** (Al-Fatihah + Juz 30): kolom
   - **B = Teks Arab (sekarang)** → `Ayah.text`, verbatim.
   - **C = Terjemahan (sekarang)** → `Ayah.meaningKid`, verbatim.

   Kolom D (Kode), E (Catatan), F (Lapis), G (Status koreksi) sengaja dibiarkan kosong karena
   itu bagian penelaah. Template tidak meminta kolom latin, jadi tidak diisi.
2. **KUNCI-KUIS**: satu baris per kuis yang benar-benar ada di kode
   (Pertanyaan, Opsi A–C, Kunci huruf).

## Hitungan terverifikasi

- Total ayat: **55** (Al-Fatihah 7, An-Nas 6, Al-Falaq 5, Al-Ikhlas 4, Al-Masad 5,
  An-Nasr 3, Al-Kafirun 6, Al-Kawthar 3, Al-Ma'un 7, Quraisy 4, Al-Fil 5).
- Sel kolom B terisi dan identik dengan sumber: **55/55**.
- Sel kolom C terisi dan identik dengan sumber: **55/55**.
- Kuis: **50** (bukan 33) — Al-Fatihah 5, An-Nas 6, Al-Falaq 5, Al-Ikhlas 1, Al-Masad 5,
  An-Nasr 3, Al-Kafirun 6, Al-Kawthar 3, Al-Ma'un 7, Quraisy 4, Al-Fil 5.
- Setiap huruf kunci di KUNCI-KUIS dicocokkan ulang dengan `correctIndex` pada kode: **50/50 cocok**.

## Anomali temuan (tidak diperbaiki, hanya dilaporkan)

1. **Nama berkas audio berbeda antara kontrak dan kode.**
   `01-audio-qari/05-protokol-nama-file-dan-media.md` memakai nomor **3 digit dengan nol di depan**
   (`s{surah:03d}_a{ayah:03d}.mp3`, mis. `s001_a001.mp3`), sedangkan `AudioRepository.kt`
   (`fileName()`) menghasilkan **tanpa nol di depan**: `s${surah}_a${ayah}.mp3`
   (mis. `s1_a1.mp3`). Untuk surah 105–114 hasilnya kebetulan sama, tetapi Al-Fatihah
   (`s1_a1` vs `s001_a001`) dan ayat < 10 berbeda. Tidak ada yang diubah.
2. **Nama sheet berbeda ejaan untuk surah 110:** template menulis `Al-Nasr`, aplikasi
   `An-Nasr` (`nameLatin`). Pengisian dicocokkan lewat **nomor surah di judul sheet**, bukan nama.
3. **Rumus RINGKASAN merujuk kolom yang salah:** `COUNTA`/`COUNTIF` merujuk kolom **E**
   (Catatan / usulan), padahal kode telaah (✓/B/C) diisi di kolom **D** (Kode). Akibatnya
   angka "Diperiksa / Temuan B / Temuan C" tidak akan mencerminkan kode penelaah.
   Formula template dibiarkan apa adanya.
4. **KUNCI-KUIS template hanya menyediakan 3 baris per surah (33 baris), padahal kuis sebenarnya 50**
   dengan jumlah berbeda per surah (Al-Ikhlas hanya 1, Al-Ma'un 7, dst.). Baris ditambah/dikurangi
   sesuai instruksi template sendiri di baris catatan; catatan tersebut dipindah ke bawah tabel data.
5. **Semua kuis punya 3 opsi, bukan 4.** Kolom "Opsi D" dibiarkan kosong dan kunci hanya
   memakai huruf A/B/C, walaupun header template menyebut "4 opsi".
6. **Nomor surah tidak ada yang meleset:** ke-11 nomor di sheet template cocok dengan
   `Surah.number` di aplikasi (1, 114, 113, 112, 111, 110, 109, 108, 107, 106, 105).

## Verifikasi akhir

Berkas hasil: `docs/handoff/02-telaah-guru/04-formulir-telaah-terisi.xlsx`
(SHA-256 `efda8a7d62cae13b763fc7fc81a795957cdfa717531757055cd0a292df47f59f`).
Dibuka ulang dengan openpyxl: 11 sheet surah + KUNCI-KUIS terisi sesuai hitungan di atas.

## Tindak lanjut (16 Des 2026)

- **Nama berkas audio:** selisih `s{surah:03d}_a{ayah:03d}.mp3` (protokol) vs `s{surah}_a{ayah}.mp3`
  (kode) sedang diselesaikan di kode agar mengikuti protokol bernol di depan.
- **Ejaan An-Nasr / Al-Nasr:** perbedaan kosmetik saja — aplikasi memakai An-Nasr.
- **Bug rumus RINGKASAN:** ada di template, dicatat untuk pemilik formulir telaah guru.
- **Kuis:** hanya 3 opsi, jadi kunci yang dipakai hanya A/B/C.
