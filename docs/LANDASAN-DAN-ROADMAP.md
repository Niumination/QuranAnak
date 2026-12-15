# Landasan & Roadmap — QuranAnak

Dokumen ini adalah **landasan produk yang mengikat** dan **roadmap eksekusi** QuranAnak.
Sumber utama: dokumen operator `docs/source/quran-app-2026-12-15.md`
(SHA-256 `f63be5a5b12ffcade8f1769d8f62eb12d771c19946bc9e95e7ee83f8370453ae`,
disimpan verbatim). Dokumen ide asal tetap di `docs/IDE-QURAN-ANAK.md`.
Keputusan fondasi teknis v0.1 di `docs/superpowers/specs/2026-12-14-qurananak-fondasi-design.md`.
Status build di `docs/BUILD-STATUS.md`.

Bila dokumen ini dan kode berbeda, **dokumen ini yang benar** — kode menyesuaikan.

---

## 1. Konsep produk (mengikat)

- **Nama kerja:** QuranAnak — Belajar Al-Qur'an Anak Berbasis Dengar, Ulang, dan Pahami.
- **Target usia:** 4–9 tahun, didampingi orang tua/guru.
- **Tujuan:** anak melafalkan ayat dengan makhraj/tajwid yang benar, menghafal bertahap,
  dan memahami pesan pokok ayat dalam bahasa sederhana.
- **Urutan pengalaman belajar (tidak boleh diacak):**
  1. Kenal huruf → dengar sebutan, pilih huruf, latih sebutan.
  2. Baca suku kata dan kata → gabungkan huruf menjadi kata mudah.
  3. Bacaan pendek → Bismillah, Al-Fatihah, surah-surah pendek.
  4. Dengar dan tiru → satu ayat dipecah menjadi potongan kecil, anak mengulang.
  5. Paham makna → gambar/objek nyata, cerita pendek, soal mudah.
  6. Ulang dan ingat → ulangi ayat lama, ganjaran kecil, rekam kemajuan.
  7. Amalkan → satu amalan mudah per modul; tujuan belajar bukan sekadar membaca.
- **Prinsip desain:** jangan kejar kecepatan. Bacaan jelas, perlahan, dan berulang.
  Aplikasi bukan tontonan; anak harus mendengar, meniru, mengulang, lalu disoal dengan mudah.

## 2. Batasan syariat & konten (tidak boleh dilanggar)

1. **Alat, bukan ibadah baru.** Rakaman/audio/komputer untuk menghafal adalah alat;
   selama tujuannya sah, alatnya sah. Jangan menampilkannya sebagai ritual baru.
2. **Bacaan harus tepat.** Gunakan rakaman **qari yang diakui dan bertajwid**
   (makhraj, mad, waqaf benar). TTS perangkat hanya penambal sementara, bukan produk final.
3. **Jangan menggantikan guru sepenuhnya.** Orang tua/guru tetap mendengar bacaan anak
   dan membetulkannya; aplikasi adalah pendamping, bukan pengganti.
4. **Hindari karakter animasi makhluk bernyawa yang "mengajar Quran".**
   Fatwa Lajnah Daimah melarang gambar/patung makhluk bernyawa, lebih-lebih yang
   dibuat seolah membaca Al-Qur'an, salat, atau mengajar huruf. Ilustrasi yang dipakai
   hanya benda/alam/objek (pohon, bintang, hewan sebagai contoh makna) yang **statis**
   dan tidak meniru ibadah. Tidak ada avatar bernyawa yang berperan sebagai guru.
5. **Kawal layar dan waktu.** Penggunaan diutamakan untuk pendidikan, diawasi, dan
   dibatasi waktunya; bukan hiburan semata.
6. **Teks Al-Qur'an:** gunakan font/mushaf standar resmi — Rasm Utsmani Madinah atau
   Mushaf Standar Indonesia (Kemenag). Wajib proofreading huruf demi huruf.
7. **Makna ayat:** bersumber dari tafsir mu'tabar — Tafsir Ibnu Katsir, Tafsir As-Sa'di,
   atau ringkasan resmi Kemenag. Dilarang menafsir dengan akal/tebakan tanpa dalil.
   Wajib direview guru/ustaz sebelum rilis.
8. **Tanpa iklan pihak ketiga.** Monetisasi hanya freemium: pembelian modul/langganan
   oleh orang tua di balik parental gate. Jangan menjual "bacaan Quran"; yang dijual
   adalah pembelajaran/kursus/langganan pengajaran.

## 3. Status v0.1 vs landasan (gap yang harus ditutup)

| Komponen | v0.1 sekarang (2026-12-14) | Target landasan | Fase |
|---|---|---|---|
| Audio contoh | TTS perangkat (Arab/Indonesia) | Rakaman qari diakui, bertajwid, berlisensi | **F1 + F3** |
| Teks ayat | Tulisan standar, 2 surah | Font mushaf (LPMQ Isep Misbah / KFGQPC Uthman Taha Naskh) + proofread | F1 + F2 |
| Makna ayat | Disederhanakan dari Kemenag, belum direview | Tafsir mu'tabar, naskah direview guru/ustaz | **F1** |
| Cakupan konten | Al-Fatihah + Al-Ikhlas | Juz 30 (An-Nas → Al-Fil) untuk MVP | **F1** |
| Progres | SharedPreferences | Room Database (progres, skor, teks offline) | F3 |
| Pemutar audio | TTS speak() | ExoPlayer/Media3: repeat 3x/5x/loop, karaoke highlight per kata | **F3** |
| Aset audio | Tidak ada | Download on-demand per surah; APK < 30 MB | F3 |
| Rekaman suara anak | Belum ada | Rekam & bandingkan dengan audio qari | F4 |
| Gamifikasi | Bintang per capaian | Learning path pulau, lencana konsistensi, kuis bergambar | F4 |
| Dasbor ortu | Statistik + panduan + reset | + setoran hafalan (validasi ortu/guru) + batas waktu layar | F4 |
| Batas waktu layar | Belum ada | Pengingat istirahat 20–30 menit | F4 |
| Iklan | Tidak ada | Tetap tidak ada, selamanya | semua |
| Karakter | Emoji statis benda/alam | Tetap statis, tanpa karakter bernyawa beribadah | semua |

## 4. Roadmap fase

### Fase 0 — Fondasi v0.1 ✅ SELESAI (2026-12-14)
Repo, registrasi ekosistem, 28 huruf + TTS, 10 kata, Al-Fatihah + Al-Ikhlas,
dengar-tiru, hafalan sembunyi-kata, makna + amalan + kuis, gerbang & panduan orang tua,
unit test 4/4, APK debug terverifikasi build (`d09ae1d4…`, 8.009.552 B).

### Fase 1 — Konten & Validasi (BLOCKER untuk rilis)
**Tujuan:** konten yang benar dan berlisensi sebelum menambah fitur.
1. Kunci daftar surah MVP Juz 30: An-Nas → Al-Fil (20 surah), urut dari yang terpendek.
2. Siapkan teks ayat terverifikasi dari mushaf standar; proofreading huruf demi huruf.
3. Pilih qari (mis. qari anak/dewasa yang mutqin), **urus lisensi rekaman** secara tertulis.
4. Pecah audio per ayat dan per potongan kecil (kata/frasa) untuk mode dengar-tiru.
5. Susun naskah makna per ayat dari tafsir mu'tabar, bahasa anak 4–9 tahun.
6. Review guru/ustaz: teks, makna, dan potongan audio. Catat nama reviewer & tanggal.

**Definition of done:** tabel konten 20 surah lengkap (teks + audio berlisensi + makna
terreview) tersimpan di repo; tidak ada satu ayat pun yang belum direview.

### Fase 2 — Desain UI/UX Anak
1. Wireframe alur belajar 7 tahap di atas (Figma atau sketsa di docs).
2. Palet pastel/soft vibrant (hijau daun, biru langit, krem hangat) — sudah mendekati v0.1.
3. Aturan keras: font Arab ≥ 28–36 sp, line-height longgar, tap target ≥ 48×48 dp.
4. Feedback suara lembut (chime positif) dan konfirmasi suara saat tombol ditekan.
5. Desain karaoke highlight (kata aktif tersorot saat audio berjalan).

**Definition of done:** wireframe semua layar + design token (warna, font, ukuran)
terdokumentasi; tidak ada layar tanpa desain sebelum coding F3.

### Fase 3 — Pengembangan Inti
1. Ganti TTS → **Media3 ExoPlayer** dengan kontrol: putar, ulangi 3x/5x, loop tanpa batas,
   jeda otomatis untuk anak menirukan.
2. Karaoke highlight per kata menggunakan timestamp audio (atau estimasi per kata bila
   timestamp tidak tersedia dari lisensi audio).
3. **Room Database**: progres belajar, skor kuis, cache teks surah.
4. Download on-demand audio per surah; ukuran APK tetap < 30 MB.
5. Font mushaf: LPMQ Isep Misbah (lisensi Kemenag, cek ulang) atau KFGQPC Uthman Taha Naskh.
6. Migrasi progres SharedPreferences → Room dengan migrasi data lama.

**Definition of done:** satu surah penuh (mis. An-Nas) berjalan end-to-end dengan audio
qari, highlight per kata, repeat mode, progres tersimpan di Room, dan APK < 30 MB.

### Fase 4 — Gamifikasi, Evaluasi & Dasbor Orang Tua
1. Learning path pulau/jalan setapak: surah berikutnya terbuka setelah lulus sebelumnya.
2. Bintang & lencana konsistensi ("Hafal Al-Ikhlas", "Belajar 3 hari beruntun") —
   tanpa ranking, tanpa tekanan, tanpa timer kompetitif.
3. Kuis pemahaman: pilihan ganda bergambar + tarik-lepas kata.
4. Rekaman suara anak: rekam, putar ulang, bandingkan dengan audio qari (lokal saja).
5. Dasbor orang tua: waktu belajar, surah dihafal, rekaman anak, **setoran hafalan**
   (centang validasi ortu/guru), **batas waktu layar 20–30 menit** dengan pengingat istirahat.
6. Semua monetisasi di balik parental gate.

**Definition of done:** ortu bisa memvalidasi hafalan, melihat laporan, dan mengatur
batas waktu; anak mendapat lencana tanpa elemen kompetitif bertekanan.

### Fase 5 — Pengujian & Rilis Play Store
1. Uji konten oleh guru Al-Qur'an/asatizah: ketepatan teks dan bacaan.
2. Usability test dengan 3–5 anak + orang tua; catat kendala interaksi.
3. Uji perangkat nyata (minimal 2 HP Android berbeda), catat di `BUILD-STATUS.md`.
4. Signing release (keystore di luar repo), Play Console, kebijakan Families.
5. Freemium: beberapa surah gratis, paket Juz 30 berbayar/langganan di balik gate ortu.

**Definition of done:** build release ter-sign, listing Play Store lengkap (screenshot,
kebijakan privasi, rating Families), dan tidak ada item checklist Bagian 5 yang gagal.

## 5. Checklist konten per rilis (wajib, tanpa pengecualian)

- [ ] Teks ayat = mushaf standar resmi, proofread huruf demi huruf.
- [ ] Audio = qari diakui, bertajwid, lisensi tertulis tersimpan.
- [ ] Makna = tafsir mu'tabar, direview guru/ustaz, nama reviewer tercatat.
- [ ] Tidak ada karakter animasi makhluk bernyawa yang membaca/mengajar Al-Qur'an.
- [ ] Tidak ada iklan pihak ketiga di area anak.
- [ ] Semua pembelian & data di balik parental gate.
- [ ] Pengingat batas waktu layar aktif.
- [ ] TTS hanya fallback yang diberi label jujur, bukan audio utama.

## 6. Keputusan teknis terkunci

| Aspek | Keputusan | Alasan |
|---|---|---|
| Platform | Android native, Kotlin + Jetpack Compose | Sudah berjalan di v0.1; kontrol audio/memori terbaik |
| minSdk | 24 (Android 7.0) | Jangkauan perangkat luas (sesuai dokumen landasan) |
| Audio engine | Media3 ExoPlayer | Repeat per rentang, playback rate, caching |
| Database | Room | Progres, skor, teks offline; menggantikan SharedPreferences |
| Aset audio | Download on-demand per surah | APK < 30 MB |
| Font Arab | LPMQ Isep Misbah / KFGQPC Uthman Taha Naskh | Keterbacaan anak, standar mushaf |
| Monetisasi | Freemium via parental gate, tanpa iklan | Aman untuk anak & sesuai batasan syariat |
| Nama paket | `id.niumination.qurananak` | Terkunci sejak v0.1 |

## 7. Tindakan berikutnya (urutan kerja)

1. **F1a:** susun tabel 20 surah Juz 30 (An-Nas → Al-Fil) dengan status teks/audio/makna.
2. **F1b:** pilih qari & urus lisensi audio; mulai dari An-Nas, Al-Falah, Al-Ikhlas, Al-Fatihah.
3. **F1c:** naskah makna per ayat dari tafsir mu'tabar + jadwalkan review guru.
4. **F3a:** integrasi Media3 ExoPlayer + mode repeat (menggantikan TTS sebagai jalur utama).
5. **F3b:** Room + migrasi progres.
6. **F2:** wireframe karaoke highlight & learning path sebelum F4.
