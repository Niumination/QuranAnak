# 04 — Data safety worksheet (jawaban siap salin ke Play Console)

Formulir **App content → Data safety** Play Console berisi ±15 pertanyaan. Di bawah ini jawaban
untuk QuranAnak v0.2.0 berdasarkan fakta teknik yang tercatat (tanpa iklan, tanpa pelacak,
rekaman & progres disimpan lokal, jaringan hanya untuk mengunduh audio qari bila diaktifkan).

> **Penting:** jawaban ini mengasumsikan faktanya seperti di ringkasan status. Cek sekali di
> `AndroidManifest.xml` (izin) & kode (tidak ada SDK analytics/iklan). Kalau ada yang berbeda,
> jawaban di bawah harus diubah — deklarasi Data Safety yang salah = penangguhan app.

## 1. Data collected / shared

| Pertanyaan | Jawaban | Dasar |
|---|---|---|
| Collects or shares any of the required user data types? | **Tidak** | Tidak ada akun, tidak ada analytics, tidak ada iklan, tidak ada server backend. |
| Apakah aplikasi mengirim data ke luar perangkat? | **Tidak secara rutin.** Satu-satunya koneksi keluar = unduhan audio qari dari `AUDIO_BASE_URL` (bila diisi) — ini unduhan **bukan** pengiriman data pengguna. | `AudioRepository` |
| Rekaman suara anak | **Tidak dikumpulkan/dibagikan** — disimpan lokal di `filesDir/recordings`, tanpa unggah. Tidak memenuhi definisi "collected" Play (data tidak meninggalkan perangkat). | `VoiceRecorder` |
| Progres/setoran/log menit | Lokal (Room/SharedPreferences) — tidak keluar perangkat | `AppDatabase`, `ProgressStore` |

Jawaban utama di formulir: **"No" untuk semua pertanyaan pengumpulan data.**

## 2. Bila formulir menanyakan "Data encrypted in transit"

- Aplikasi tidak mengirim data pengguna. Koneksi unduhan audio memakai HTTPS (bila hosting
  memakai HTTPS — syarat di `01-audio-qari/04-...`). Pilih **Ya** — data ditransfer lewat jalur aman.

## 3. Pertanyaan lain

| Pertanyaan | Jawaban |
|---|---|
| *Do you request any sensitive permissions?* | Kamu tidak perlu menjawab ini di Data safety; ini ditanyakan lewat izin manifest. `RECORD_AUDIO` adalah izin runtime yang diminta saat fitur rekam pertama kali dipakai — ini wajar untuk aplikasi yang merekam suara. |
| *Is your app a game? / Designed for children?* | **Designed for children — ya** (lihat `06-asesmen-policy-dan-rating.md`); ini memicu kewajiban Families Policy. |
| *Does your app allow users to create accounts?* | Tidak. |
| *Data deletion request URL* | Tidak berlaku (tidak ada akun). Isi bila formulir memaksa: URL kebijakan privasi. |
| *Data safety untuk Families* | Data yang dikumpulkan untuk anak: **tidak ada**. Rekaman suara anak tetap di perangkat, tidak dikirim ke mana pun. |

## 4. Draf teks untuk halaman kebijakan privasi (bagian Data safety)

> QuranAnak **tidak mengumpulkan, tidak mengirim, dan tidak membagikan** data pribadi Anak maupun
> Orang Tua. Nama, progres, setoran, dan rekaman suara Anak disimpan **hanya di perangkat** dan
> tidak pernah diunggah ke server kami. Kami tidak memakai iklan, tidak memakai pelacak, dan tidak
> meminta akun. Satu-satunya koneksi internet adalah unduhan berkas audio bacaan (bila fitur itu
> aktif) dari server yang kami sebutkan di aplikasi.

## 5. Checklist sebelum menekan "Save"

- [ ] Sudah grep manifest: tidak ada `AD_ID`, tidak ada izin lokasi/kontak/storage.
- [ ] Sudah grep kode: tidak ada URL pengiriman data (Firebase/Crashlytics/Sentry/analytics).
- [ ] `AUDIO_BASE_URL` (bila ada) memakai HTTPS.
- [ ] Ikuti "What's new" Play Console bila Google menambahkan pertanyaan baru setelah 2026 —
      jawab dengan semangat yang sama: **tidak ada data yang meninggalkan perangkat**.
