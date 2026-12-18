# Sumber Resmi Teks & Audio Al-Qur'an

Diperiksa: 2026-12-18 dari situs resmi masing-masing sumber. Dokumen ini adalah
rujukan pemilihan sumber data untuk QuranAnak; status lisensi bisa berubah, periksa
ulang tautan sebelum rilis.

## Ringkasan rekomendasi

| Kebutuhan | Sumber utama yang disarankan | Status lisensi untuk aplikasi (termasuk berbayar) |
|---|---|---|
| Teks mushaf standar Indonesia | **LPMQ Kemenag** (API/mushaf digital resmi) | Teks tidak berhak cipta (PMA 44/2016 Pasal 8 ayat 1) |
| Teks Uthmani umum + metadata | **Tanzil Project** | CC BY 3.0 — wajib atribusi + tautan, teks tidak boleh diubah |
| Teks + audio terintegrasi | **Quran Foundation** (quran.com API, QuranicAudio, EveryAyah) | Diizinkan termasuk freemium/komersial dengan kredit; tanpa rehost |
| Terjemahan Indonesia | **QuranEnc** `indonesian_affairs` (Kemenag) atau `indonesian_sabiq` | Syarat QuranEnc (7 ketentuan) jelas; terjemahan Kemenag langsung tanpa izin eksplisit |
| Audio surah/ayat | Quran Foundation atau **mp3quran.net** | Kredit wajib; hak tiap rekaman berbeda-beda |
| Font mushaf | **Amiri Quran** / **Noto Naskh Arabic** | SIL Open Font License 1.1 |

## 1. Teks Al-Qur'an

### 1.1 LPMQ Kemenag — Mushaf Standar Indonesia (resmi Indonesia)

- Situs: <https://web.lpmqkemenag.id/> · App/website resmi: <https://quran.kemenag.go.id/>
- API resmi: <https://quran-api.kemenag.go.id> (pendaftaran pengguna; diumumkan
  LPMQ 2025, >1.000 pengguna terdaftar).
- Dasar hukum: **PMA No. 44 Tahun 2016** tentang Penerbitan, Pentashihan, dan
  Peredaran Mushaf Al-Qur'an.
  - Pasal 8 ayat (1): **"Teks Mushaf Al-Qur'an tidak memiliki hak cipta."**
  - Pasal 8 ayat (2): khat/tulisan, tanda baca, tajwid, qira'at, dan ornamen
    mushaf yang diterbitkan adalah hak cipta penerbit masing-masing.
  - Setiap mushaf yang diedarkan di Indonesia wajib Surat Tanda Tashih LPMQ.
- Implikasi untuk aplikasi: teks polos boleh dipakai; **jangan** membundel font,
  layout, atau ornamen mushaf Kemenag tanpa izin. Untuk aplikasi yang diedarkan
  di Indonesia sebagai "mushaf digital", PMA 44/2016 (pentashihan) perlu
  dibaca ulang sebelum rilis.

### 1.2 Tanzil Project

- Situs: <https://tanzil.net/> · Lisensi teks: <https://tanzil.net/docs/text_license>
- Lisensi: **Creative Commons Attribution 3.0**.
- Syarat (kutipan resmi): boleh menyalin/menyebarkan salinan apa adanya,
  **tidak boleh mengubah teks**; boleh dipakai di situs/aplikasi apa pun asalkan
  sumber (Tanzil Project) disebut jelas dan ada tautan ke tanzil.net; notice
  hak cipta harus disertakan pada semua salinan.
- Halaman **terjemahan** Tanzil bersifat **non-komersial saja**; teks Arabnya
  tidak dibatasi non-komersial.
- Implikasi: teks Arab aman untuk aplikasi komersial dengan atribusi; jangan
  mengambil terjemahan dari Tanzil kecuali non-komersial.

### 1.3 Quran Foundation (quran.com)

- Situs developer: <https://quran.com/devs> · Ketentuan: <https://api-docs.quran.foundation/legal/developer-terms/>
  (versi 2026-11-20) · FAQ: <https://api-docs.quran.foundation/docs/tutorials/faq/>
- API gratis. Penggunaan komersial/freemium/langganan/iklan **diizinkan**
  dengan syarat: teks tidak diubah, konten tidak dijual/di-sublisensikan/
  didistribusikan ulang sebagai data, kredit "Quran data provided by Quran
  Foundation" di tempat yang wajar (mis. About/Sumber).
- Salinan offline teks harus lewat **Content Sync** dan disinkronkan minimal
  setiap 7 hari.
- Menaruh konten mentah API di repo publik = redistribusi (tidak diizinkan);
  aplikasi yang menampilkannya ke pengguna akhir = diizinkan.
- Implikasi: jalur resmi terbaik bila aplikasi ingin teks + audio dalam satu
  ekosistem dengan ketentuan tertulis.

### 1.4 alquran.cloud (dipakai gelombang 2 QuranAnak)

- Situs: <https://alquran.cloud/>
- Layanan agregator independen (bukan milik Kemenag/QF). Teks Uthmani-nya
  bersumber dari Tanzil.
- Karena QuranAnak mengambil teks melalui layanan ini, **notice Tanzil wajib**
  disertakan di aplikasi (lihat bagian 5). Ketentuan layanan alquran.cloud
  sendiri perlu diperiksa sebelum rilis.

### 1.5 Lain-lain

- **Quranpedia.net** (tafsir klasik + teks): lisensi data
  `2026-12-12` — gratis dipakai di aplikasi, atribusi dihargai, wajib menjaga
  versi tetap mutakhir bila didistribusikan ulang.
- **KFGQPC** (King Fahd Complex, Madinah): sumber mushaf cetak resmi; teks
  digitalnya tersedia lewat beberapa mirror (mis. Qur'anpedia) dengan syarat
  masing-masing.

## 2. Terjemahan Indonesia

| Sumber | Ketentuan | Catatan |
|---|---|---|
| Kemenag (terjemahan resmi, edisi penyempurnaan 2019) | Tidak ditemukan izin eksplisit untuk redistribusi | Teks Qur'an bebas, tetapi **terjemahan** adalah karya berhak cipta; minta izin tertulis atau ganti sumber |
| QuranEnc `indonesian_affairs` (Kemenag, dikembangkan di bawah pengawasan Rowwad) | 7 ketentuan QuranEnc | Tanpa modifikasi, sebut penerbit + sumber + versi, simpan info transkrip, beri tahu koreksi, perbarui versi, tanpa iklan tidak pantas |
| QuranEnc `indonesian_sabiq` (Sabiq Company) | 7 ketentuan yang sama | Alternatif bila izin Kemenag tidak didapat |
| Tanzil translations | Non-komersial | Tidak cocok untuk aplikasi berbayar |

Makna anak QuranAnak saat ini adalah parafrase dari terjemahan Kemenag →
**masih perlu keputusan lisensi** sebelum rilis (lihat `docs/PLAY-STORE-LISTING.md`).

## 3. Audio

### 3.1 Quran Foundation (EveryAyah & QuranicAudio)

- <https://everyayah.com/> · <https://quranicaudio.com/>
- Per FAQ Quran Foundation (2026): EveryAyah dan QuranicAudio **dioperasikan**
  Quran Foundation, tercakup Developer Terms.
- Streaming/unduh langsung dari host mereka: boleh dengan **kredit Quran
  Foundation + nama qari**; file unduhan untuk offline di perangkat pengguna
  boleh disimpan tanpa batas 1 minggu **hanya bila**: diminta pengguna,
  disimpan di storage privat aplikasi, tidak diekspor, diperbarui lewat
  Content Sync bila tersedia, dan dihapus bila sumbernya menariknya.
- **Jangan rehost** audio. Server sendiri hanya boleh menyimpan cache ≤ 1 minggu.
- Catatan: snapshot lama EveryAyah (2015) berlisensi **CC BY-NC 2.5 Canada**.
  Hak tiap rekaman tetap milik qari/penerbitnya; untuk penggunaan komersial yang
  pasti, minta izin tertulis kepada pemilik rekaman.

### 3.2 mp3quran.net

- <https://www.mp3quran.net/> · privacy/terms: <https://www.mp3quran.net/eng/privacy>
- Pernyataan hak cipta mereka: **"All rights are available to everyone, and we
  allow any visitor or developer to copy any material or use any link"**
  (dikutip QuraNor, diperiksa 2026).
- Atribusi: "Audio: mp3quran.net". Tetap hormati hak qari atas rekamannya.

### 3.3 Rekaman qari berlisensi (jalur utama QuranAnak)

Kontrak penamaan, potongan, dan hosting ada di `docs/F1-AUDIO-QARI.md`.
Untuk aplikasi komersial, sumber terbaik tetap perjanjian tertulis dengan
pemilik rekaman (template di `docs/handoff/01-audio-qari/`).

## 4. Font mushaf

- **Amiri Quran** — SIL OFL 1.1 (<https://github.com/google/fonts/tree/main/ofl/amiriquran>)
- **Noto Naskh Arabic** — SIL OFL 1.1 (<https://github.com/notofonts/arabic>)
- **LPMQ Isep Misbah** (font mushaf Kemenag): periksa izin sebelum dipakai.

## 5. Tindakan untuk QuranAnak

- [x] Teks gelombang 2 diambil dari alquran.cloud (Tanzil) dan diverifikasi
      byte-per-byte.
- [x] Notice sumber ditambahkan di aplikasi area orang tua (v0.2.3):
      Tanzil Project (CC BY 3.0) + tautan tanzil.net, Mushaf Standar Indonesia
      LPMQ Kemenag, terjemahan Kemenag, dan kredit audio bila tersedia.
- [ ] Putuskan sumber terjemahan Indonesia (izin Kemenag atau QuranEnc).
- [ ] Saat audio qari masuk: pakai host Quran Foundation/mp3quran dengan kredit
      qari, atau rekaman berlisensi tertulis; jangan rehost.
- [ ] Sebelum rilis di Indonesia: baca konsekuensi PMA 44/2016 untuk mushaf
      digital (Surat Tanda Tashih LPMQ) dan konsultasikan ke LPMQ.

## 6. Tautan rujukan

- LPMQ: <https://web.lpmqkemenag.id/> · Quran Kemenag: <https://quran.kemenag.go.id/> ·
  API: <https://quran-api.kemenag.go.id>
- PMA 44/2016: <https://jdih.kemenag.go.id/regulation-download/penerbitan-pentashihan-dan-peredaran-mushaf-al-qur%27an>
- Tanzil: <https://tanzil.net/docs/text_license>
- Quran Foundation: <https://api-docs.quran.foundation/legal/developer-terms/>
- QuranEnc: <https://quranenc.com/en/home/api>
- EveryAyah: <https://everyayah.com/> · QuranicAudio: <https://quranicaudio.com/>
- mp3quran: <https://www.mp3quran.net/eng/privacy>
- QuraNor (daftar sumber berlisensi yang diperiksa): <https://www.quranor.com/sources/>
