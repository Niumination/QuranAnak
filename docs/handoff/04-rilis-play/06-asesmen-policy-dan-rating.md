# 06 — Asesmen policy Play + Content Rating (IARC) + Families

Jawaban untuk kuesioner Play Console, disiapkan dari fakta aplikasi. **Ini asesmen diri, bukan
jaminan hasil review Google** — review manusia di Google tetap bisa berbeda.

---

## A. Content rating (IARC) — jawaban per kelompok pertanyaan

Kuesioner IARC Play Console menanyakan kategori konten. Untuk aplikasi edukasi Al-Qur'an anak,
jawaban yang benar berdasarkan isi:

| Pertanyaan (ringkas) | Jawaban | Alasan |
|---|---|---|
| Violence (kekerasan) | **Tidak** | tidak ada adegan/gambar kekerasan |
| Sexuality / nudity | **Tidak** | — |
| Profanity / bahasa kasar | **Tidak** | — |
| Drugs / alkohol / rokok | **Tidak** | — |
| Horror / menakutkan | **Tidak** | — |
| Gambling (permainan berhadiah / kasino) | **Tidak** | kuis edukasi tanpa taruhan; tidak ada uang/virtual item |
| Simulasi judi / hadiah acak | **Tidak** | — |
| Konten buatan pengguna (UGC) | **Tidak ada UGC publik** — rekaman suara anak tersimpan **lokal** dan tidak ditampilkan ke pengguna lain | `VoiceRecorder` lokal |
| Berbagi lokasi dengan pengguna lain | **Tidak** | — |
| Membeli barang digital | **Tidak** | — |
| Iklan | **Tidak** | tidak ada SDK iklan |
| Link ke situs eksternal | **Tidak** (bila tidak ada tautan keluar di UI) | cek UI sekali |
| Interaksi pengguna / chat | **Tidak** | — |

**Hasil yang diharapkan:** *Everyone / Semua Umur* (setara rating PEGI 3 / ESRB E) dengan garis
"Edukasi". Bila kuesioner menyimpulkan selain itu, periksa lagi jawaban — jangan asal pilih agar
lolos; jawaban palsu = penangguhan.

## B. Target audience & Families Policy

- **Target audience:** **Anak** (usia prasekolah–SD, perkiraan 5–12) **+ dewasa (orang tua)**.
  Pilihan "includes children" mengaktifkan **Families Policy** — dan itu memang diri aplikasi ini.
- **Designed for Families:** pilih **Ya**, karena aplikasi dirancang untuk anak.
- Yang **wajib** dipenuhi Families (dan sudah cocok dengan desain v0.2.0):
  - ✅ **Tanpa iklan** (kategori: lebih aman dari syarat minimum "iklan sesuai kebijakan") — syarat Families: konten iklan harus sesuai rating anak.
  - ✅ **Tanpa pelacakan / AD_ID**.
  - ✅ **Tanpa login/akun** — tidak meminta data pribadi anak.
  - ✅ **Tanpa pembelian dalam aplikasi**.
  - ✅ **Tanpa tautan ke media sosial / situs luar yang tak sesuai**.
  - ✅ **Tanpa UGC publik** — rekaman anak tidak pernah dibagikan antar pengguna.
  - ✅ **Izin minimum** — hanya `RECORD_AUDIO` (dijelaskan saat dipakai), `INTERNET` + `ACCESS_NETWORK_STATE` untuk audio.
  - ⚠️ **Kebijakan privasi** harus menyebut data anak dengan jelas → `07-kebijakan-privasi.md`.
  - ⚠️ **Pernyataan Keluarga** di Play Console: pastikan jawaban "aplikasi tidak mengumpulkan data
    anak" konsisten dengan `04-data-safety-worksheet.md` (memang: tidak ada yang dikirim keluar).
- **Usia di listing:** Play menampilkan "Aplikasi ini untuk semua umur" (IARC), tetapi *target
  audience* Families wajib jujur: aplikasi anak. Pilih rentang umur yang paling banyak dipakai
  (mis. 5–12) — Play akan meminta meninjau ulang bila menambahkan usia di bawah 5.

## C. Content rights — **LISENSI KONTEN (baca ini sebelum rilis publik)**

Play Console bertanya: *"Does your app contain, show, or use copyrighted content owned by a third
party?"*. Ini 3 jenis konten di QuranAnak:

| Konten | Status hak | Tindakan |
|---|---|---|
| **Teks Arab Al-Qur'an (55 ayat)** | tidak berhak cipta | aman |
| **Terjemahan Indonesia 55 ayat** | ⚠️ **karya terjemahan bisa berhak cipta** (mis. terjemah Kemenag RI). Bergantung dari mana teks di `Content.kt` disalin | cek sumber; lihat langkah di bawah |
| **Audio qari** | **v0.2.0 tidak ada** (AUDIO_BASE_URL kosong) → tidak perlu deklarasi | bila v0.3.0: perjanjian tanda tangan wajib sebelum upload (folder 01) |
| **Gambar/ikon aplikasi** | buatan sendiri atau lisensi bebas | catat sumber kalau dari aset pihak ketiga (preferensi: buat sendiri / lisensi yang jelas) |
| **Kode** | milik sendiri / open source yang sesuai lisensi | — |

### Langkah penutupan risiko terjemahan (pilih satu, catat di `bukti/`)

1. **Cari sumbernya**: buka `Content.kt` → cari komentar/sumber terjemahan. Bila tertulis sumber
   tertentu, cek ketentuan pemakaian sumber itu.
2. **Bila tidak jelas**: ganti 55 terjemahan dengan **terjemahan ringkas versi sendiri untuk anak**
   (bahasa sendiri, makna sesuai), lalu masukkan ke telaah guru (temuan B → paraf). Ini paling aman
   & sekaligus menghasilkan gaya bahasa anak yang lebih baik.
3. **Bila memakai terjemah resmi**: minta izin tertulis/pastikan boleh dipakai (mis. ketentuan
   Lajnah/Kemenag, atau penerbit terjemah yang lain).
4. Di Play Console: bila semua sudah aman, jawab *content rights*: "tidak menggunakan konten
   berhak cipta pihak ketiga" **kecuali** ada audio qari berlisensi (yang lisensinya tertulis —
   itu sah dijawab "ya, dengan izin").

> Prinsipnya sederhana: untuk setiap konten yang bukan buatanmu, ada selembar bukti izin/lisensi di
> `bukti/`. Kalau tidak ada lembar itu, jangan rilis kontennya.

## D. Kebijakan lain yang relevan (dan posisi v0.2.0)

| Kebijakan Play | Posisi QuranAnak v0.2.0 |
|---|---|
| **Deceptive behavior** (klaim menyesatkan) | klaim listing harus sesuai: jangan "lengkap 30 juz", "bersanad", dsb. — sesuai isi nyata (11 surah / 55 ayat) |
| **User data** (privasi) | tidak ada pengumpulan data → patuh; kebijakan privasi tetap wajib untuk app beriklan/children — kita punya karena Families |
| **Permissions & APIs** | RECORD_AUDIO dengan tujuan jelas + permintaan runtime; tidak ada izin sensitif lain |
| **Malware / keamanan** | tidak ada pemuat kode dinamis, tidak ada sideload |
| **Impersonation** | bukan meniru aplikasi lain; nama & ikon orisinal |
| **Spam** | satu app, fungsi utama jelas (bukan duplikat) |
| **Families: ads** | tanpa iklan → otomatis lolos |
| **Families: data anak** | tidak ada data keluar perangkat → lolos (lihat 04) |
| **Konten religius** | tidak ada kebijakan khusus yang melarang; pastikan teks telaah guru (folder 02) sebagai bukti kualitas |

## E. Kesimpulan asesmen

- Rating yang diharapkan: **Semua Umur / Everyone + Edukasi**.
- Families: **memenuhi syarat desain v0.2.0** setelah kebijakan privasi dihost.
- Satu-satunya **risiko konten terbuka**: **asal terjemahan Indonesia** — harus ditutup sebelum
  produksi (bukan sebelum closed testing).
- Audio qari: kosong di v0.2.0 → tidak ada deklarasi content rights; jangan upload v0.3.0 berisi
  audio tanpa perjanjian tertanda tangan ada di tanganmu.
