# Content Review Checklist — QuranAnak

Dokumen validasi konten sebelum rilis publik. **Tidak ada surah yang boleh
dirilis tanpa tanda tangan lengkap di tabel §2.**
Landasan: [`LANDASAN-DAN-ROADMAP.md`](LANDASAN-DAN-ROADMAP.md) §2 dan §5.
Listing: [`PLAY-STORE-LISTING.md`](PLAY-STORE-LISTING.md).

Cakupan sekarang: **21 surah / 145 ayat** — Al-Fatihah + Juz 30 lengkap
(An-Nas → At-Tin). Formulir telaah: gelombang 1
(`docs/handoff/02-telaah-guru/04-formulir-telaah-terisi.xlsx`, 11 surah) dan
gelombang 2 (`docs/handoff/02-telaah-guru/04-formulir-telaah-gelombang2.xlsx`,
10 surah, 90 ayat).

---

## 1. Cara mengisi (baca dulu, 2 menit)

1. **Satu baris = satu surah.** Jangan gabung dua surah dalam satu baris.
2. **Tiga kolom tanda tangan, tiga reviewer berbeda bila memungkinkan:**
   - *Teks proofread* — orang yang membandingkan huruf demi huruf dengan mushaf
     cetak (Rasm Utsmani Madinah atau Mushaf Standar Indonesia/Kemenag).
   - *Audio qari + lisensi* — orang yang memverifikasi rekaman sesuai teks,
     bertajwid, dan **menyimpan bukti lisensi tertulis**.
   - *Makna direview guru* — guru/ustaz yang memeriksa naskah makna terhadap
     tafsir mu'tabar (Ibnu Katsir, As-Sa'di, atau ringkasan resmi Kemenag).
3. **Format tanda tangan:** `Nama Lengkap — YYYY-MM-DD`. Nama harus nama orang
   yang benar-benar memeriksa, bukan nama tim atau inisial. Tanggal = tanggal
   pemeriksaan selesai.
4. **Status** hanya boleh `SIAP` bila ketiga kolom terisi dan §3 hijau.
   Selain itu: `BELUM`, `PROSES`, atau `REVISI`.
5. **Bukti disimpan:** salinan lisensi audio dan catatan koreksi disimpan di
   folder privat repo (`docs/reviews/`, tidak di-commit bila berisi data
   pribadi). Tabel ini hanya merangkum.
6. **Bila ada perubahan teks/audio setelah tanda tangan**, status otomatis
   turun ke `REVISI` dan kolom terkait harus ditandatangani ulang. Jangan
   menimpa tanda tangan lama — coret dan tulis yang baru.
7. **Jangan mengisi tabel untuk surah yang belum ada kontennya.** Baris kosong
   lebih jujur daripada tanda tangan kosong.

---

## 2. Tabel tanda tangan per surah

| No | Surah | Ayat | Teks proofread (nama/tanggal) | Audio qari + lisensi (nama/tanggal) | Makna direview guru (nama/tanggal) | Status |
|---:|---|---:|---|---|---|---|
| 1 | Al-Fatihah | 7 | — | — | — | BELUM |
| 2 | An-Nas | 6 | — | — | — | BELUM |
| 3 | Al-Falaq | 5 | — | — | — | BELUM |
| 4 | Al-Ikhlas | 4 | — | — | — | BELUM |
| 5 | Al-Masad | 5 | — | — | — | BELUM |
| 6 | An-Nasr | 3 | — | — | — | BELUM |
| 7 | Al-Kafirun | 6 | — | — | — | BELUM |
| 8 | Al-Kautsar | 3 | — | — | — | BELUM |
| 9 | Al-Ma'un | 7 | — | — | — | BELUM |
| 10 | Al-Quraisy | 4 | — | — | — | BELUM |
| 11 | Al-Fil | 5 | — | — | — | BELUM |
| 12 | Al-Humazah | 9 | — | — | — | BELUM |
| 13 | Al-'Asr | 3 | — | — | — | BELUM |
| 14 | At-Takasur | 8 | — | — | — | BELUM |
| 15 | Al-Qari'ah | 11 | — | — | — | BELUM |
| 16 | Al-'Adiyat | 11 | — | — | — | BELUM |
| 17 | Az-Zalzalah | 8 | — | — | — | BELUM |
| 18 | Al-Bayyinah | 8 | — | — | — | BELUM |
| 19 | Al-Qadr | 5 | — | — | — | BELUM |
| 20 | Al-'Alaq | 19 | — | — | — | BELUM |
| 21 | At-Tin | 8 | — | — | — | BELUM |

Catatan tabel:
- Urutan baris = urutan kurikulum di aplikasi (Al-Fatihah lalu Juz 30 menurun
  114 → 95). Jangan hapus riwayat tanda tangan; tambah baris baru bila konten
  bertambah lagi.
- Jumlah ayat mengikuti mushaf standar yang dipakai; cocokkan dengan
  `data/Content.kt` saat surah ditambahkan.
- Al-Fatihah selalu nomor 1 dan selalu terbuka di Peta Petualangan, jadi
  prioritas review tertinggi.

### Legenda status

| Status | Arti | Boleh dirilis? |
|---|---|---|
| `SIAP` | Ketiga kolom bertanda tangan + §3 hijau | Ya |
| `PROSES` | Minimal satu kolom sedang dikerjakan | Tidak |
| `REVISI` | Ada koreksi setelah tanda tangan; perlu tanda tangan ulang | Tidak |
| `BELUM` | Belum ada konten atau belum ada reviewer | Tidak |

---

## 3. Item global (berlaku untuk seluruh aplikasi, bukan per surah)

Centang hanya bila **terbukti di build**, bukan karena "seharusnya begitu".
Setiap item punya bukti yang bisa ditunjukkan ke reviewer Play atau guru.

| # | Item | Kriteria lolos | Bukti | Status |
|---:|---|---|---|---|
| G1 | **Font mushaf** | Memakai LPMQ Isep Misbah atau KFGQPC Uthman Taha Naskh (atau font mushaf resmi lain yang lisensinya jelas); tidak ada glyph yang terpotong; harakat tidak bertumpuk | Tangkapan layar ayat panjang (mis. Al-Fatihah 7) di 360 dp dan tablet; nama file font + lisensi di repo | BELUM |
| G2 | **Tidak ada karakter animasi makhluk bernyawa** | Tidak ada avatar, maskot, atau animasi hewan/manusia yang berperan mengajar, membaca Al-Qur'an, atau meniru ibadah. Emoji statis benda/alam/hewan sebagai contoh makna diperbolehkan | Audit aset `res/drawable`, `res/raw`, dan semua emoji; daftar aset final | BELUM |
| G3 | **Tanpa iklan pihak ketiga** | Tidak ada SDK iklan di `build.gradle`; manifest tanpa `INTERNET`; tidak ada WebView iklan | `./gradlew dependencies` tanpa ad SDK; `aapt dump permissions` hanya permission internal | BELUM |
| G4 | **Parental gate** | Area ortu, statistik, setelan, reset, dan semua pembelian di balik gerbang matematika; soal diacak tiap buka; tidak ada petunjuk jawaban di layar | Kode gerbang + uji 5 kali buka (soal berubah) + screenshot | BELUM |
| G5 | **Batas waktu layar** | Pilihan 15/20/30 menit/mati; default 20; saat tercapai audio berhenti dan layar istirahat muncul; anak tidak bisa melewati tanpa gate | Uji tiap pilihan; catat di BUILD-STATUS | BELUM |
| G6 | **Label kejujuran TTS** | Setiap layar ber-audio menampilkan sumber suara ("qari — lisensi tercatat" atau "TTS perangkat (sementara)"); tidak ada klaim qari saat masih TTS; label juga ada di listing Play | Screenshot tiap layar ber-audio + audit teks listing | BELUM |
| G7 | **Teks = mushaf standar** | Setiap ayat dibandingkan huruf demi huruf dengan mushaf cetak; tidak ada perbedaan harakat, mad, atau waqaf yang mengubah bacaan | Tabel §2 kolom proofread terisi untuk semua surah rilis | BELUM |
| G8 | **Audio = qari bertajwid + lisensi tertulis** | Rekaman manusia, sesuai teks, makhraj/mad/waqaf benar; bukti lisensi tersimpan; potongan audio cocok dengan teks potongannya | Surat/email lisensi + review audio per ayat | BELUM |
| G9 | **Makna dari tafsir mu'tabar** | Setiap makna dapat dilacak ke Ibnu Katsir / As-Sa'di / ringkasan Kemenag; bahasa sesuai usia 4–9; tidak ada tafsir tanpa dalil | Naskah makna dengan rujukan per ayat + tanda tangan guru | BELUM |
| G10 | **Privasi anak** | Tanpa akun, tanpa nama lengkap, tanpa analytics; rekaman suara hanya lokal dan bisa dihapus; kebijakan privasi publik tersedia | Audit manifest + kode penyimpanan + URL privasi hidup | BELUM |
| G11 | **Tanpa fitur sosial** | Tidak ada chat, komentar, berbagi, atau unggah; tidak ada tautan keluar di area anak | Audit setiap `Intent` dan `Activity` | BELUM |
| G12 | **Konten tidak menyesatkan** | Tidak ada klaim "mushaf lengkap", "qari terkenal", atau rating palsu di listing maupun dalam app | Audit teks listing + string resources | BELUM |
| G13 | **Amalan sesuai syariat** | Setiap "Amalkan:" adalah amalan sederhana yang sah, tidak mengajarkan ibadah baru atau tata cara yang tidak berdasar | Review guru pada naskah amalan | BELUM |
| G14 | **Tanpa timer kompetitif / ranking** | Tidak ada hitung mundur, skor waktu, papan peringkat, atau perbandingan antar anak | Audit kode + UX-WIREFRAMES §4.4 | BELUM |

Aturan: **G1–G14 harus `SIAP` sebelum build release pertama diunggah ke
production**, terlepas dari berapa surah yang dirilis. Bila hanya 2 surah yang
siap, rilis 2 surah — jangan tunda G4/G6/G10 karena "nanti".

---

## 4. Prosedur review audio (ringkas)

1. Pilih qari; minta izin tertulis untuk distribusi dalam aplikasi (termasuk
   offline download). Simpan surat/email.
2. Rekam/terima audio per ayat, lalu potong per frasa sesuai `chunks` di
   `Content.kt`. Nama file: `s{surah:03d}_a{ayah:03d}[_c{n}].mp3` (lihat `docs/F1-AUDIO-QARI.md`).
3. Guru mendengarkan setiap potongan sambil membaca teks; tandai selisih.
4. Bila ada potongan yang tidak cocok dengan teks, **potong ulang atau ganti
   ayat itu** — jangan memaksa teks mengikuti audio.
5. Catat nama guru + tanggal di kolom audio. Lampirkan lisensi.
6. Simpan timestamp per kata bila tersedia (untuk karaoke highlight);
   bila tidak, catat bahwa highlight memakai estimasi proporsional.

---

## 5. Prosedur review makna (ringkas)

1. Susun naskah `meaningKid` per ayat dari tafsir mu'tabar, satu paragraf
   maksimal 2 kalimat, bahasa untuk usia 4–9.
2. Sertakan rujukan (kitab + jilid/halaman atau tautan Kemenag) di dokumen
   kerja, bukan di layar anak.
3. Guru memeriksa: (a) tidak menyimpang dari tafsir, (b) tidak menakut-nakuti,
   (c) amalan yang disarankan sah dan sederhana.
4. Tanda tangan di kolom makna; bila ada revisi, ulangi dari langkah 1 untuk
   ayat itu saja.

---

## 6. Ringkasan kesiapan rilis

Isi saat hendak rilis. Angka di bawah harus konsisten dengan tabel §2 dan §3.

| Metrik | Target | Aktual |
|---|---|---|
| Surah berstatus `SIAP` | 21 | 0 |
| Surah dengan audio berlisensi | 21 | 0 |
| Surah dengan makna bertanda tangan guru | 21 | 0 |
| Item global `SIAP` | 14/14 | 0/14 |
| Ayat tanpa proofread | 0 | semua |

**Rilis tidak boleh terjadi bila salah satu baris di atas belum memenuhi
target.** Bila terpaksa merilis lebih awal (mis. beta tertutup), turunkan
jumlah surah — jangan turunkan standar.
