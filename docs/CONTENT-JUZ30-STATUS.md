# Status Konten Juz 30 — papan kerja F1a

Dokumen kerja untuk Fase 1 (Konten & Validasi). Satu baris = satu surah.
**Tidak ada surah yang boleh ditandai siap rilis sebelum keempat kolom validasi terisi.**

Legenda status: `—` belum mulai · `draft` ada teks/naskah tetapi belum diperiksa ·
`review` sedang diperiksa reviewer · `OK` lulus dengan nama & tanggal reviewer.

## Gelombang 1 — 10 surah terpendek (ada di kode v0.2)

| # | Surah | Ayat | Teks mushaf | Audio qari + lisensi | Makna (tafsir mu'tabar) | Reviewer | Status |
|---|---|---|---|---|---|---|---|
| 1 | Al-Fatihah | 7 | draft | — | draft | — | belum |
| 114 | An-Nas | 6 | draft | — | draft | — | belum |
| 113 | Al-Falaq | 5 | draft | — | draft | — | belum |
| 112 | Al-Ikhlas | 4 | draft | — | draft | — | belum |
| 111 | Al-Masad | 5 | draft | — | draft | — | belum |
| 110 | An-Nasr | 3 | draft | — | draft | — | belum |
| 109 | Al-Kafirun | 6 | draft | — | draft | — | belum |
| 108 | Al-Kawthar | 3 | draft | — | draft | — | belum |
| 107 | Al-Ma'un | 7 | draft | — | draft | — | belum |
| 106 | Quraisy | 4 | draft | — | draft | — | belum |
| 105 | Al-Fil | 5 | draft | — | draft | — | belum |
| | **Total** | **55** | | | | | |

## Gelombang 2 — sisa Juz 30 (belum ada di kode)

Target roadmap: Juz 30 lengkap untuk MVP. Gelombang 2 (104 -> 95, 90 ayat)
sudah ADA DI KODE sebagai draft v0.2.2 (ContentJuz30B1-B4.kt), dengan teks Arab
diverifikasi byte-per-byte terhadap sumber mushaf digital. Belum ditelaah guru
dan belum diproofread terhadap mushaf cetak; formulir telaah tersedia untuk
kedua gelombang (gelombang 1: 04-formulir-telaah-terisi.xlsx, gelombang 2:
04-formulir-telaah-gelombang2.xlsx di docs/handoff/02-telaah-guru/).

| # | Surah | Ayat | Teks | Audio | Makna | Status |
|---|---|---|---|---|---|---|
| 104 | Al-Humazah | 9 | draft | — | draft | belum review |
| 103 | Al-'Asr | 3 | draft | — | draft | belum review |
| 102 | At-Takasur | 8 | draft | — | draft | belum review |
| 101 | Al-Qari'ah | 11 | draft | — | draft | belum review |
| 100 | Al-'Adiyat | 11 | draft | — | draft | belum review |
| 99 | Az-Zalzalah | 8 | draft | — | draft | belum review |
| 98 | Al-Bayyinah | 8 | draft | — | draft | belum review |
| 97 | Al-Qadr | 5 | draft | — | draft | belum review |
| 96 | Al-'Alaq | 19 | draft | — | draft | belum review |
| 95 | At-Tin | 8 | draft | — | draft | belum review |

## Aturan pengisian

1. **Teks mushaf** — bandingkan huruf demi huruf dengan mushaf cetak standar
   (Rasm Utsmani Madinah atau Mushaf Standar Indonesia Kemenag). Tulis nama
   pemeriksa dan tanggal di kolom Teks. Harakat, mad, dan tanda waqaf ikut diperiksa.
2. **Audio qari** — hanya rekaman qari yang diakui dan bertajwid. Simpan bukti
   lisensi tertulis (nama qari, penerbit, tanggal izin, cakupan penggunaan
   termasuk aplikasi komersial). Tanpa itu kolom tetap `—`.
3. **Makna** — disusun dari tafsir mu'tabar (Ibnu Katsir, As-Sa'di, ringkasan
   Kemenag), bukan penalaran bebas. Naskah anak 4–9 tahun boleh disederhanakan,
   tetapi tidak boleh menambah klaim yang tidak ada di ayat/tafsir.
4. **Reviewer** — satu nama guru/ustaz per surah, plus tanggal. Reviewer yang sama
   boleh menandatangani banyak surah; reviewer anonim tidak dihitung.
5. Setelah keempat kolom `OK`, ubah Status menjadi `siap` dan baru boleh masuk
   build rilis.

## Berkas terkait

- `docs/CONTENT-REVIEW-CHECKLIST.md` — formulir tanda tangan per surah.
- `docs/LANDASAN-DAN-ROADMAP.md` — aturan konten yang mengikat (Bagian 2) dan Fase 1.
- `app/src/main/java/id/niumination/qurananak/data/Content.kt` dan
  `ContentJuz30.kt` — data yang dipakai aplikasi (sumber draft).
