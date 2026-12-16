# 02 — Telaah guru / ustaz atas teks dan makna

**Kenapa ini penting:** aplikasi mengajarkan anak membaca dan menghafal Al-Qur'an. Satu kesalahan
huruf harakat, satu terjemahan yang keliru maknanya, adalah cacat yang tidak boleh lolos. Telaah
manusia bukan formalitas — ia bagian dari produk.

**Definisi selesai (DoD):**

- [ ] ≥1 penelaah (idealnya 2: satu guru tahfiz/TPA, satu lagi pembaca kritis) menandatangani
      `03-formulir-telaah`.
- [ ] Semua temuan berstatus **B (koreksi wajib)** sudah diperbaiki di `Content.kt` dan diverifikasi
      ulang oleh penelaah (paraf pada baris koreksi).
- [ ] Temuan berstatus **C (saran)** diputuskan: diterima → masuk backlog; ditolak → alasan dicatat.
- [ ] Keputusan akhir ditandatangani ("LAYAK" / "LAYAK DENGAN PERBAIKAN" / "BELUM LAYAK").
- [ ] Bukti tersimpan: formulir terpindai + xlsx terisi di folder `bukti/` (buat sendiri).

## Berkas yang perlu dikirim ke penelaah (satu paket)

1. `01-surat-permohonan-telaah.docx` — surat pengantar (jelaskan: apa, kenapa, apa yang diminta).
2. `02-instruksi-penelaah.md` (atau cetak; bantu penelaah paham cakupan & waktu ±60–90 menit).
3. `03-formulir-telaah.docx` **2 salinan** (atau 1 per penelaah) + `04-formulir-telaah.xlsx`
   (kalau penelaah nyaman dengan komputer/HP — bisa dibuka di Google Sheets).
4. Alat bantu: mushaf cetak standar (milik penelaah sendiri) — **jangan** pakai aplikasi ini
   sebagai acuan; acuannya mushaf fisik/Kemenag (lihat `06-panduan-cek-sumber.md`).
5. Daftar 11 surah + 55 ayat (di lampiran surat; juga ada di xlsx).

**Jangan** mengirim formulir kosong tanpa surat pengantar — penelaah perlu tahu bahwa tanda
tangannya dipakai sebagai bukti kelayakan konten.

## Alur singkat

```
Hari 0  kirim paket (WA/email/cetak)
Hari 3  ingatkan sekali bila belum dibaca
Hari 5-7  telaah selesai (60–90 menit kerja) → formulir kembali
Hari 7  pindahkan temuan B ke kode → rebuild → minta paraf verifikasi → simpan bukti
```

## Cara memindahkan temuan ke kode (untuk kamu / sesi berikutnya)

Temuan B diterima → edit `Content.kt` di repo → **jalankan `./gradlew testDebugUnitTest assembleDebug`**
→ commit dengan pesan `konten: perbaikan temuan telaah #<nomor>` → minta penelaah memaraf baris
koreksi di formulir (foto WA cukup). Jangan menjalankan ulang telaah penuh untuk koreksi kecil.

## File di folder ini

| File | Isi |
|---|---|
| `01-surat-permohonan-telaah.md` / `.docx` | Surat pengantar ke penelaah |
| `02-instruksi-penelaah.md` | Instruksi + kriteria lulus + cakupan |
| `03-formulir-telaah.md` / `.docx` | Formulir tanda tangan (2 halaman) |
| `04-formulir-telaah.xlsx` | Lembar kerja per ayat (11 sheet surah + ringkasan + kunci kuis) |
| `05-checklist-reviu-konten.md` | Menggantikan/melengkapi `CONTENT-REVIEW-CHECKLIST.md` di repo |
| `06-panduan-cek-sumber.md` | Cara membandingkan dengan mushaf resmi & mencatat bukti |
