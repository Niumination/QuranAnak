# Kebijakan Privasi — QuranAnak

**Terakhir diperbarui: 16 Desember 2026**
**Berlaku untuk: aplikasi Android QuranAnak (paket `id.niumination.qurananak`), versi 0.2.x**

> **STATUS 16 Des 2026:** versi HTML final ada di `privacy-site/` (kontak sudah diisi:
> **Afrizal Munthe (Niumination) — archk4li@gmail.com**; ganti di
> `privacy-site/kebijakan-privasi/index.html` bila perlu). Proyek Vercel **`qurananak-privasi`**
> (`prj_VU7A5c29Kzye4ZcQWxlgkjsEsLMM`) sudah dibuat di akunmu — **belum ada deployment** karena
> konektor Arena gagal mengirim payload. Deploy dari mesin lokal:
> `cd privacy-site && vercel link --project qurananak-privasi && vercel deploy --prod`
> → URL `https://qurananak-privasi.vercel.app/kebijakan-privasi/` → tempel ke Play Console.
> Teks di bawah ini = sumber; situs statis di `privacy-site/` = versi yang dihosting.
>
> **Cara pakai (untuk pengembang):** isi `[nama pengembang/lembaga]`, `[email kontak]`,
> `[tanggal]`; ganti URL kebijakan ini di Play Console. Host sebagai halaman publik — beberapa
> pilihan gratis:
> - **Vercel** (sudah tersambung): taruh `index.html` berisi dokumen ini di proyek statis
>   → `https://<nama>.vercel.app/kebijakan-privasi`; atau
> - **GitHub Pages** di repo `qurananak-privasi` → `https://<user>.github.io/qurananak-privasi/`.
> Simpan URL final di `bukti/url-kebijakan-privasi.txt`.
> Dokumen ini disusun untuk aplikasi anak (Families Policy) — **jangan** ditambah klausul iklan/
> analytics selama aplikasi belum memakainya, dan jangan menghapus bagian anak.

---

## 1. Ringkasan singkat

QuranAnak adalah aplikasi belajar membaca dan menghafal surah-surah pendek Al-Qur'an untuk anak.

**Kami tidak mengumpulkan data pribadi Anak maupun Orang Tua. Tidak ada iklan. Tidak ada
pelacakan. Tidak ada akun.**

## 2. Data apa yang ada di perangkat Anak

Aplikasi menyimpan hal berikut **hanya di dalam perangkat** — tidak pernah dikirim ke server kami:

| Data | Disimpan di | Untuk apa |
|---|---|---|
| Progres belajar (surah/ayat yang selesai) | penyimpanan internal aplikasi (database lokal) | melanjutkan peta petualangan |
| Setoran hafalan & validasi orang tua | database lokal | menunjukkan riwayat setoran |
| Log menit pemakaian harian | database lokal | menghitung batas waktu layar |
| Lencana | database lokal | motivasi |
| Rekaman suara Anak | folder internal aplikasi (`filesDir/recordings`) | memutar ulang & membandingkan suara |
| Pengaturan batas waktu layar | penyimpanan lokal | mengingat pilihan orang tua |

Data ini **tidak pernah diunggah**, **tidak dibagikan** ke siapa pun, dan **tidak dipakai untuk
iklan atau analitik**. Orang Tua dapat menghapus semuanya kapan pun dengan:
**Pengaturan Android → Aplikasi → QuranAnak → Penyimpanan → Hapus data** (atau *Clear storage*),
atau dengan menghapus aplikasi.

## 3. Izin yang dipakai

| Izin | Kapan diminta | Kenapa |
|---|---|---|
| Mikrofon (`RECORD_AUDIO`) | **hanya saat Anak pertama kali menekan tombol rekam** | merekam suara Anak untuk dibandingkan dengan bacaan qari |
| Internet (`INTERNET`) & status jaringan (`ACCESS_NETWORK_STATE`) | otomatis, tanpa dialog | mengunduh berkas audio bacaan qari — **bila** fitur audio diaktifkan |

Aplikasi **tidak meminta** akses lokasi, kontak, kamera, penyimpanan bersama, maupun iklan.
Menolak izin mikrofon tidak menghentikan aplikasi: fitur lain tetap berjalan.

## 4. Koneksi internet

Aplikasi hanya terhubung ke internet untuk **mengunduh berkas audio bacaan Al-Qur'an** dari alamat
server yang ditetapkan pengembang (`[AUDIO_BASE_URL — isi bila diaktifkan; kosong = tidak ada koneksi]`).
Permintaan unduhan itu tidak mengirim data pribadi Anak — hanya nama berkas audio.

Kami tidak memakai layanan pihak ketiga untuk analitik, iklan, atau pelacakan (tidak ada Google
Analytics, Firebase, Crashlytics, AdMob, dsb).

## 5. Data anak (COPPA / GDPR-K / Families Policy)

Kami tidak mengetahui, mengumpulkan, meminta, atau menyimpan data pribadi anak yang dapat
diidentifikasi. Rekaman suara Anak tetap **di dalam perangkat** dan tidak pernah dikirim ke kami
atau pihak lain. Bila Orang Tua/Anak ingin menghapus rekaman tersebut, gunakan langkah di bagian 2.

## 6. Pembagian data dengan pihak ketiga

**Tidak ada.** Kami tidak menjual, menyewakan, atau membagikan data ke pihak ketiga mana pun.

## 7. Keamanan

Data lokal disimpan dalam area penyimpanan internal aplikasi yang tidak dapat dibaca aplikasi
lain pada perangkat yang tidak di-root. Unduhan audio memakai HTTPS.

## 8. Perubahan kebijakan

Bila kebijakan ini berubah, versi baru akan diterbitkan di halaman ini dengan tanggal
"Terakhir diperbarui" yang baru. Perubahan yang berdampak pada data Anak akan diumumkan di
catatan rilis aplikasi.

## 9. Kontak

Pertanyaan tentang kebijakan ini:
**`[nama pengembang/lembaga]`** — **`[email kontak]`**

---

*QuranAnak — aplikasi pendidikan Al-Qur'an untuk anak. Dibuat untuk keluarga; tanpa iklan,
tanpa pelacakan.*
