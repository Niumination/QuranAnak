# Panduan cek sumber — cara membandingkan dengan mushaf resmi

Untuk menjaga kualitas dan menjaga bukti telaah. Singkat saja, untuk dipakai penelaah atau kamu
sendiri sebelum mengirim ke penelaah.

## Prinsip

1. **Satu acuan resmi**: tetapkan satu mushaf (disarankan Mushaf Al-Qur'an & Terjemah Kemenag RI
   yang diterbitkan Lajnah Pentashihan Mushaf Al-Qur'an) — dan tulis di formulir bagian A.
2. **Bandingkan langsung ayat per ayat**, bukan per surah sekilas.
3. **Catat bukti**: halaman mushaf + nomor ayat untuk setiap temuan.
4. Kalau ragu antara dua bacaan: tulis **C** dan jelaskan; jangan diam-diam mengganti.

## Langkah praktis (telaah mandiri sebelum ke guru)

1. Ambil teks Arab 55 ayat dari `Content.kt` (atau dari aplikasi berjalan).
2. Buka mushaf cetak pada surah yang sama.
3. Untuk tiap ayat: cek (a) jumlah kata, (b) huruf khusus (madd, sukun, tasydid), (c) titik & harakat.
4. Cek **chunk** (potongan kata yang ditampilkan untuk latihan memotong): pastikan potongan tidak
   memutus satu kata Arab di tengah. Lihat `ContentTest` — ada assertion "substring chunk".
5. Untuk terjemahan: cek makna kata kunci (mis. *rabb*, *din*, *sirāṭ*) cocok dengan terjemah
   standar; pastikan bahasa Indonesia baku & wajar untuk anak (bukan bahasa yang menakut-nakuti).
6. Untuk kuis: buka tiap pertanyaan di aplikasi/formulir, cek hanya satu opsi benar.

## Mencatat bukti

- Simpan foto halaman mushaf yang relevan di folder `bukti/` (jangan diunggah ke repo publik;
  boleh di Drive privat).
- Untuk tiap temuan, sebutkan: **surah:ayat**, **lapis (1–6)**, **teks sekarang**, **usulan**,
  **halaman mushaf**.
- Format ringkas ada contohnya di `05-checklist-reviu-konten.md`.

## Tentang hak cipta teks terjemahan (hati-hati)

- **Teks Arab Al-Qur'an**: tidak berhak cipta — bebas dipakai.
- **Terjemahan Indonesia**: terjemahan adalah karya berhak cipta (Kemenag RI, penerbit lain).
  Sebelum rilis publik, pastikan sumber 55 terjemahan di `Content.kt` **jelas status lisensinya**.
  Bila disalin dari mushaf terjemah Kemenag tanpa izin, ada dua jalan:
  (a) minta izin tertulis/cek ketentuan pemakaian penerbit, atau
  (b) tulis ulang terjemahan ringkas versi anak sendiri lalu **ditelaah ulang** sebagai bagian
  temuan B.
  Ini juga dicatat di `04-rilis-play/06-asesmen-policy-dan-rating.md`. Play bisa bertanya bila ada
  klaim pelanggaran — lebih aman beres sekarang.
- **Audio**: lihat `01-audio-qari/`.

## Yang tidak perlu dilakukan

- Menelaah tafsir panjang — aplikasi ini untuk anak; cukup makna ringkas.
- Menandai perbedaan qira'at lain selama acuan = Hafs 'an 'Asim (mushaf Indonesia). Jika ada
  perbedaan penulisan rasm yang tidak mengubah makna, beri **C** saja.
