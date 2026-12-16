# Checklist reviu konten — pelengkap `CONTENT-REVIEW-CHECKLIST.md`

Dokumen `CONTENT-REVIEW-CHECKLIST.md` di repo sudah exist. File ini menambahkan **daftar
temuan yang harus dicatat ke kode** dan format keputusan. Gunakan bersama formulir.

## Untuk setiap ayat — 6 lapis pemeriksaan

| Lapis | Yang dicocokkan | Sumber acuan |
|---|---|---|
| 1. Huruf & harakat | teks Arab identik dengan mushaf | mushaf cetak |
| 2. Tanda baca/waqaf | boleh diabaikan untuk aplikasi anak; pastikan tidak mengubah makna | mushaf |
| 3. Pemotongan kata (chunk) | potongan `<substring>` tidak memutus kata / mengubah makna | mushaf + uji baca |
| 4. Terjemahan | makna sesuai, bahasa wajar untuk anak | penerjemah/mushaf terjemah |
| 5. Pesan/makna ringkas | tidak menyimpang, tidak menyingkat berlebihan | penelaah |
| 6. Kunci kuis | 1 jawaban benar; 3 pengecoh wajar; tidak ambigu | penelaah |

## Format catatan temuan (untuk dipindahkan ke kode)

```
#  <surah>:<ayah>  [B|C]  <lapis 1-6>
   sekarang : "<teks saat ini>"
   usulan   : "<teks yang benar>"
   alasan   : <1 kalimat>
   status   : TERBUKA | DIPERBAIKI (<commit>) | DIPARAF
```

Contoh:

```
#  Al-Fatihah:4  B  lapis-1
   sekarang : "maliki yaumid din"
   usulan   : "māliki yaumid-dīn"
   alasan   : kurang alif pada māliki (مَالِك)
   status   : TERBUKA
```

## Kriteria lulus rilis konten

- 0 temuan **B** terbuka.
- Semua temuan **B** yang sudah diperbaiki sudah **diparaf** penelaah.
- Kunci kuis: 100% pertanyaan punya tepat satu jawaban benar; cakupan kuis ≥60% ayat (assertion
  `ContentTest` tetap hijau setelah perubahan).
- 55 ayat, 11 surah, urutan mushaf tidak berubah tanpa sengaja.

## Yang tidak perlu ditelaah ulang bila konten tidak berubah

- Kode UI, audio, Room, dsb. — telaah konten hanya soal teks, terjemahan, makna, kuis.
- Bila ada perubahan konten di kemudian hari (mis. surah baru), **hanya ayat baru** yang perlu
  ditelaah + paraf — bukan seluruh 55.
