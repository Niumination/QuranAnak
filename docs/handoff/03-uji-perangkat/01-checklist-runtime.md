# Checklist uji runtime — QuranAnak v0.2.0 (debug build)

**Cara pakai:** kerjakan di perangkat nyata. Tandai ☐ → ☑, tulis hasil di kolom. **P0** = wajib
lulus sebelum rilis; **P1** = catat bila bermasalah, tidak memblokir rilis.
APK: `artifacts/QuranAnak-0.2.0-debug.apk` (dari repo/rilis). Tanpa laptop pun bisa — cukup HP.
Ada adb/laptop? Lihat `03-perintah-adb-dan-logcat.md` untuk bukti yang lebih kuat.

**Identitas sesi uji:** Perangkat `____________` · Android `____` · RAM `____ GB` · Penguji `________` · Tanggal `________`

---

## A. Instalasi & pembukaan pertama (P0 semua)

- [ ] **A1** P0 — Salin APK ke HP, izinkan "instal dari sumber tak dikenal", pasang → berhasil.
- [ ] **A2** P0 — Nama aplikasi di launcher benar ("QuranAnak" atau nama yang disepakati); ikon tampil.
- [ ] **A3** P0 — Buka pertama kali → layar awal/peta petualangan muncul < 3 detik, tanpa crash.
- [ ] **A4** P0 — Tidak ada dialog izin beruntun di pembukaan pertama (izin diminta saat fitur dipakai).
- [ ] **A5** P1 — Orientasi layar: potret normal; putar ke lanskap → tidak crash (tata letak boleh menyesuaikan).
- [ ] **A6** P1 — Tekan Back di layar utama: aplikasi tidak keluar tak terduga; perilaku wajar.

## B. Peta petualangan & navigasi (P0)

- [ ] **B1** P0 — Peta menampilkan **11 surah** berurutan (Al-Fatihah dulu, lalu An-Nas → Al-Fil).
- [ ] **B2** P0 — Surah terkunci belum bisa dibuka sebelum yang sebelumnya selesai (atau aturan buka sesuai desain).
- [ ] **B3** P0 — Ketuk surah → layar surah terbuka; daftar ayat tampil lengkap sesuai jumlah (mis. Al-Fatihah 7).
- [ ] **B4** P0 — Kembali dari layar surah ke peta → posisi & status tetap.
- [ ] **B5** P1 — Setelah surah pertama selesai, surah kedua terbuka tanpa perlu restart.

## C. Membaca ayat & chunk (P0)

- [ ] **C1** P0 — Teks Arab tampil benar: tidak terpotong (tofu/□), arah kanan-ke-kiri benar, harakat terlihat.
- [ ] **C2** P0 — Potongan/chunk kata tampil sesuai urutan; tidak ada kata terputus di tengah.
- [ ] **C3** P1 — Ukuran teks nyaman di layar kecil; tidak tumpang tindih dengan tombol.
- [ ] **C4** P1 — Terjemahan tampil di bawah ayat dan terbaca.

## D. Izin mikrofon & rekam suara (P0)

- [ ] **D1** P0 — Pertama kali membuka fitur rekam → dialog izin `RECORD_AUDIO` muncul dengan alasan jelas.
- [ ] **D2** P0 — **Tolak izin** → aplikasi tetap berjalan, menampilkan pesan yang sopan, tidak crash; fitur lain tetap bisa dipakai.
- [ ] **D3** P0 — **Izinkan** → rekam ±5 detik → berhenti → file tersimpan; bisa diputar ulang.
- [ ] **D4** P0 — Rekaman tersimpan di penyimpanan internal aplikasi (`filesDir/recordings`) — tidak muncul di galeri/Penyimpanan bersama.
- [ ] **D5** P1 — Cabut izin di Pengaturan → kembali ke aplikasi → minta rekam lagi → aplikasi meminta izin ulang dengan benar (tidak crash).
- [ ] **D6** P1 — Nyalakan mode pesawat → rekam masih berfungsi penuh (rekaman memang lokal).
- [ ] **D7** P1 — Rekam 2 ayat berturut-turut → keduanya tersimpan (tidak saling menimpa).

## E. Putar & bandingkan suara (P0)

- [ ] **E1** P0 — Setelah merekam, tombol putar rekaman anak berfungsi.
- [ ] **E2** P0 — Putar rekaman anak lalu putar audio qari (bila sudah ada) atau bacaan contoh → bisa dibandingkan bergantian tanpa crash.
- [ ] **E3** P1 — Keluar dari layar saat sedang memutar → audio berhenti (tidak bocor di latar).

## F. Setoran & validasi orang tua (P0)

- [ ] **F1** P0 — Alur setoran: anak menandai setoran → tercatat; orang tua bisa memvalidasi (centang) → status berubah menjadi tervalidasi.
- [ ] **F2** P0 — Validasi tercatat dengan waktu; muncul di riwayat.
- [ ] **F3** P1 — Tutup paksa aplikasi (recent → swipe) lalu buka lagi → setoran & validasi masih tersimpan (Room/SharedPreferences persisten).
- [ ] **F4** P1 — Menolak/membatalkan setoran → status kembali wajar, tidak ada data hantu.

## G. Kuis (P0)

- [ ] **G1** P0 — Kuis muncul untuk surah yang sesuai; 4 pilihan jawaban bisa diketuk.
- [ ] **G2** P0 — Jawaban benar → umpan balik benar; jawaban salah → umpan balik salah; tidak bisa "menebak dua kali" untuk jawaban benar yang sama tanpa logika yang jelas.
- [ ] **G3** P1 — Kuis untuk semua 11 surah bisa dibuka tanpa crash (cek cepat).

## H. Audio qari (kondisional — hanya bila `AUDIO_BASE_URL` terisi)

- [ ] **H1** P0 (bila ada audio) — Tekan putar ayat → audio mulai dalam < 3 detik (jaringan wajar).
- [ ] **H2** P0 — Tombol ulang 3×, 5×, dan loop bekerja; berhenti di tengah lalu lanjut bekerja.
- [ ] **H3** P0 — Matikan jaringan → pemutaran menampilkan kegagalan yang halus (tidak crash), dan aplikasi tetap bisa dipakai.
- [ ] **H4** P1 — Pindah ayat saat audio berjalan → audio lama berhenti, audio ayat baru mulai.
- [ ] **H5** P1 — Layar mati / aplikasi ke belakang saat audio berjalan → perilaku sesuai desain (berhenti atau lanjut, tidak crash).

> Untuk v0.2.0 **tanpa** audio: centang **H0** — "AUDIO_BASE_URL kosong → tombol audio tidak menawarkan unduhan, tidak ada upaya jaringan, tidak crash."

- [ ] **H0** P0 (bila audio kosong) — Tidak ada upaya jaringan ke host audio; tombol yang tidak relevan dinonaktifkan atau tersembunyi.

## I. Batas waktu layar & pengingat istirahat (P0)

- [ ] **I1** P0 — Pengaturan batas waktu tersedia: 15 / 20 / 30 / mati.
- [ ] **I2** P0 — Pilih 15 menit → setelah 15 menit pemakaian aktif, pengingat istirahat muncul.
- [ ] **I3** P0 — Pengingat **hanya menghitung saat aplikasi di depan**: biarkan aplikasi di latar 5 menit → waktu tidak bertambah (atau sesuai desain yang tertulis).
- [ ] **I4** P1 — Batas "mati" → tidak ada pengingat.
- [ ] **I5** P1 — Ubah batas dari 20 → 15 → penghitung mengikuti dengan benar (tidak crash, tidak negatif).

## J. Ketahanan, rotasi, dan pembersihan (P1 semua)

- [ ] **J1** — Putar layar di tengah rekaman/kuis → tidak crash, data ketikan/setoran tidak hilang.
- [ ] **J2** — Bahasa sistem diganti (mis. English) → teks aplikasi tetap tampil (tidak crash karena locale).
- [ ] **J3** — Kosongkan cache / hapus data aplikasi → aplikasi kembali ke keadaan awal dengan benar.
- [ ] **J4** — Kembalikan tanggal perangkat mundur/maju drastis → log menit harian tidak membuat crash.
- [ ] **J5** — Uji 10 menit pemakaian campuran → tidak ada ANR, tidak ada pemanasan berlebih, baterai wajar.
- [ ] **J6** — Tidak ada LOG berisi data pribadi anak di logcat (nama, rekaman) → cek dengan perintah `adb logcat | grep -i qurananak` bila ada adb.

---

## Ringkasan eksekusi

| Bagian | Jumlah P0 | Lulus | Gagal | Catatan |
|---|---|---|---|---|
| A Instalasi | 4 | | | |
| B Peta | 4 | | | |
| C Baca ayat | 2 | | | |
| D Rekam | 4 | | | |
| E Putar/bandingkan | 2 | | | |
| F Setoran | 2 | | | |
| G Kuis | 2 | | | |
| H Audio | 1–3 | | | |
| I Batas waktu | 3 | | | |

**Verdict:** ☐ LULUS ☐ LULUS DENGAN CATATAN ☐ GAGAL — *isi rincian di `02-template-bukti-laporan.md`.*
