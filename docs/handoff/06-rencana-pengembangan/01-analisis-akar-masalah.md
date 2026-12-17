# Analisis akar masalah — "suara Arab" QuranAnak (pasca `2e19b9b`)

**Konteks:** laporan opencode 16 Des 2026: suara contoh ayat jatuh ke TTS perangkat karena belum ada
audio qari; `TtsHelper` kini memilih voice Arab terbaik, ada label "Sumber suara: TTS perangkat",
peringatan + tombol "🔈 Pasang Suara Arab" di Dengar & Tiru + Dasbor Orang Tua; APK baru dikirim
via Taildrop ke `infinix-gt-30-pro` (release + debug), SHA-256 release `4cb19f71…6ac182`.

**Catatan keterbatasan:** repo masih privat (404 anonim) → analisis ini disusun dari laporan
opencode + desain yang terdokumentasi di paket ini. Setiap butir yang perlu dicek di kode ditandai
**[cek kode]**. Tidak ada klaim "sudah benar/salah" tanpa bukti.

---

## 1. Pohon akar masalah (5 akar, 1 gejala)

```
GEJALA: "suara contoh ayat terdengar seperti orang Indonesia membaca huruf Arab"
│
├─ AKAR A — ASET: belum ada satu pun rekaman qari berlisensi            [bukan bug kode]
│   AUDIO_BASE_URL kosong · tak ada file audio · belum ada izin tertulis
│   → aplikasi BY DESIGN jatuh ke TTS. Perbaikan = lisensi→rekaman→hosting→v0.3.0
│
├─ AKAR B — LINGKUNGAN HP: data suara Arab mungkin belum terpasang
│   mesin TTS (Google/bawaan OEM) sering tanpa paket suara ar →
│   TTS membaca huruf Arab dengan aturan pelafalan Indonesia
│   → perbaikan 2e19b9b: deteksi + tombol "Pasang Suara Arab". Sisa: lihat §2 B
│
├─ AKAR C — ENGINE: pelafalan TTS ≠ tajwid, kualitas beda per mesin
│   waqaf, madd, ghunnah, idgham tidak dimodelkan TTS → tidak bisa "diperbaiki" kode
│   → mitigasi: label jujur + rate + voice terbaik + (final) audio qari
│
├─ AKAR D — KODE: pemilihan & siklus hidup voice                [cek kode — §2 D]
│   kandidat bug: urutan fallback ar-SA → ar-EG → lain (ar-XA?), voice
│   requiresNetwork, re-init setelah user memasang voice, `queries` manifest
│   API 30+ (`TTS_SERVICE`), race speak() sebelum onInit, listener callback
│
└─ AKAR E — KEPERCAYAAN & KEBIJAKAN
    label "TTS perangkat" sudah benar; tapi: klaim di listing Play, kebijakan privasi
    (TTS online bisa mengirim teks ke penyedia mesin), dan "jangan mengunduh audio bajakan"
```

**Rumus masalah:** *kualitas suara contoh = kualitas aset audio. Selama aset = TTS, plafon
kualitas = plafon TTS perangkat. Tidak ada perbaikan kode yang menembus plafon itu.* Karena itu
rencana pengembangan memisahkan **merapikan TTS (gelombang 1)** dari **mendatangkan audio qari
(gelombang 2)**, dan menaruh **rilis Play (gelombang 3)** di antara keduanya.

---

## 2. Rincian per akar

### A. Aset audio (akar utama, non-kode)

| Fakta | Konsekuensi |
|---|---|
| `AUDIO_BASE_URL` kosong; tidak ada file audio di HP | Semua "Dengar Ayat Lengkap" → TTS |
| Belum ada perjanjian lisensi tertanda tangan | Tidak boleh ada MP3 dari mana pun (YouTube/arsip "gratis" dll.) |
| Kontrak file sudah tetap: `s{surah:03d}_a{ayah:03d}[_c{n}].mp3`, 55 ayat | Begitu rekaman ada → pipeline `siapkan-paket-audio.py` → hosting → `cek-url-audio.py` → isi `AUDIO_BASE_URL` → v0.3.0 |

**Status:** menunggu manusia (kirim surat ke qari). Tidak ada tindakan kode yang bisa mempercepat.
**Jangan:** menambal dengan TTS yang "disamarkan" seolah qari — pelanggaran kejujuran + risiko Play.

### B. Lingkungan HP (data suara Arab)

- Mesin TTS Google biasanya mendukung `ar` **setelah data suara diunduh**; perangkat OEM bisa
  tanpa sama sekali. `2e19b9b` sudah menambah deteksi + tombol pengaturan → **[cek: apakah tombol
  membuka `Settings.ACTION_ACCESSIBILITY_SETTINGS` atau intent TTS khusus? Intent khusus TTS
  `ACTION_TTS_SETTINGS` tidak terdokumentasi stabil di semua OEM → sediakan fallback.]**
- Setelah user memasang data suara **ketika aplikasi masih hidup**, apakah `TtsHelper` mendeteksi
  voice baru? `TextToSpeech` perlu `onInit` ulang / `getVoices()` dibaca ulang → **[cek kode]**.

### C. Engine (batas TTS sebagai teknologi)

- TTS membaca teks Arab Modern Standard — **bukan** bacaan tajwid Qur'an: panjang-pendek (madd),
  ghunnah, idgham, waqaf tidak dimodelkan. Bahkan voice `ar-SA` terbaik tetap "bacaan orang",
  bukan qari. Ini **plafon**, bukan bug — harus tertulis di UI/listing (sudah ada labelnya — pertahankan).
- Rate 0.78 untuk anak: wajar; **[cek: 0.78 terlalu pelan untuk mesin tertentu? sediakan batas
  bawah — sebagian engine memotong jadi artefak di bawah ~0.6]**.
- Variasi kualitas antar engine: user bisa mengganti engine; aplikasi hanya bisa menampilkan status.

### D. Kode — daftar item [cek kode] prioritas

| # | Dugaan akar | Kenapa penting | Cara cek |
|---|---|---|---|
| D1 | **`<queries>` untuk `android.intent.action.TTS_SERVICE`** tidak ada di manifest | **Sejak Android 11 (API 30), tanpa deklarasi `<queries>` ini TTS bisa gagal bind di perangkat baru** — gejala "tidak ada suara" di Android 11+ | `grep -n "TTS_SERVICE" app/src/main/AndroidManifest.xml` |
| D2 | Robot `Queries` = hanya package `com.google.android.tts` | di HP tanpa Google TTS (Infinix? umumnya ada) TTS mati | cek manifest `<queries>` |
| D3 | Fallback tidak memasukkan `ar-XA` (locale Arab generik Google TTS) | Google TTS klasik memakai `ar-XA` — tanpa itu `ar-SA`/`ar-EG` = `LANG_MISSING_DATA` walau data ada | cek daftar locale di `TtsHelper` |
| D4 | `getVoices()` tidak dipakai untuk memilih `Voice` (hanya `setLanguage`) | `setLanguage` memilih default engine, bisa bukan voice terbaik; `Voice.quality`/`requiresNetwork` terabaikan | cek `TtsHelper` |
| D5 | `requiresNetwork=true` ikut terpilih | di mode pesawat → gagal / tidak ada suara tanpa penjelasan | cek `Voice.isNetworkConnectionRequired` |
| D6 | Tidak ada re-check setelah kembali dari pengaturan TTS | user pasang data → kembali → masih belum dikenali sampai restart | cek `onResume`/lifecycle |
| D7 | `speak()` dipanggil sebelum `onInit(SUCCESS)` | pertama kali buka layar: "tidak ada suara", kadang crash/null | cek alur inisialisasi |
| D8 | `UtteranceProgressListener` tidak dipasang / callback di thread salah | tombol "Dengar" tak pernah reset; state UI nyangkut | cek kode |
| D9 | `shutdown()` tidak dipanggil di `onDestroy` | kebocoran engine/binder | cek kode |
| D10 | `onInit != SUCCESS` → tidak ada pesan | user buntu: tidak tahu TTS rusak | cek kode |
| D11 | `setSpeechRate` dipanggil sebelum `setVoice`/`setLanguage` | sebagian engine me-reset rate saat setLanguage | cek urutan |
| D12 | Teks yang dikirim `speak()` = ayat lengkap tanpa waqaf/pause | suara mengalir tanpa jeda wajar; boleh menandai jeda dengan `,`? — **jangan**, mengubah teks ibadah. Biarkan; ini bukan bug | — |
| D13 | Bahasa default `Locale.getDefault()` bila voice Arab tak ada → TTS membaca dengan aturan Indonesia | perilaku sekarang jujur (pesan). Pastikan **tidak** memakai default sebagai pengganti diam-diam | cek kode |

> **D1–D5 adalah hipotesis terkuat penyebab "TTS pelafalan Indonesia" pada HP baru** — pelafalan
> Indonesia biasanya justru tanda *locale default dipakai* karena voice `ar` tidak terselesaikan.
> Verifikasi urut: D1 → D3 → D4 → D5 → D6.

### E. Kepercayaan & kebijakan

1. **Privasi:** sebagian mesin TTS memproses teks secara online (mis. Google TTS "network
   synthesis"). Teks ayat BUKAN data pribadi anak → Data Safety tetap "tidak mengumpulkan data".
   Tapi kebijakan privasi sebaiknya jujur menyebut: "mesin TTS perangkat dapat memproses teks
   melalui layanannya". **Tindakan:** tambah 1 paragraf di `privacy-site/kebijakan-privasi/index.html`
   → redeploy. (Sudah disiapkan di sesi ini — lihat §Rencana G3.)
2. **Listing Play:** deskripsi tidak boleh menyiratkan audio qari hadir bila belum
   (`PLAY-STORE-LISTING.md`: cek frasa "dengan suara qari" dsb.; pakai "audio qari menyusul" atau
   tidak menyebut). **[cek listing]**
3. **Artefak rilis ganda:** laporan menyebut APK release + debug dikirim; SHA-256 hanya terpotong
   (`4cb19f71…6ac182`). Setiap build baru = artefak baru → catat penuh + versionCode. Bila v0.2.0
   belum terunggah ke Play: `versionName 0.2.1 / versionCode 3` untuk build `2e19b9b` (agar urutan
   jelas). Bila sudah terunggah: `versionCode` wajib naik — sama aturannya.

---

## 3. Masalah lain yang masih terbuka (bukan soal TTS)

| # | Masalah | Akar | Solusi | Pemilik |
|---|---|---|---|---|
| M1 | Repo tidak terverifikasi dari luar | privat 404 | bukti lewat `verify-out.txt` / `git archive` (STATUS sesi 3 §3) | opencode (kirim) |
| M2 | targetSdk 34→36 belum terbukti | belum ada bukti | `verify.sh` PASS `targetSdk = 36` | opencode |
| M3 | Belum ada keystore/AAB rilis Play | belum dikerjakan | `04-rilis-play/01-signing-release.md` + `release-v0.2.0.sh` | opencode + kamu |
| M4 | Uji perangkat nyata belum terdokumentasi | checklist belum diisi | `03-uji-perangkat` — sekarang **tambah bagian H-TTS** | kamu |
| M5 | Telaah guru belum | butuh manusia | surat + formulir; xlsx harus diisi dari `Content.kt` dulu | opencode (isi) → kamu (kirim) |
| M6 | Lisensi 55 terjemahan belum diputuskan | butuh keputusan | cari sumber / tulis ulang terjemahan anak → telaah | kamu |
| M7 | Audio qari belum ada | butuh qari | surat lisensi — kirim hari ini | kamu |
| M8 | Screenshot Play belum ada | butuh HP | ambil saat uji M4 | kamu |
| M9 | Kebijakan privasi belum menyebut TTS | teks belum diperbarui | sudah disiapkan (G3) → redeploy | opencode |

---

## 4. Yang TIDAK boleh dilakukan (agar tidak memperparah)

- Memakai TTS default non-Arab sebagai pengganti diam-diam ("yang penting ada suara") — melanggar
  kejujuran dan justru mengajarkan pelafalan salah ke anak.
- Mengunduh/menyisipkan MP3 qari tanpa izin tertulis (YouTube, arsip "islami gratis", dsb.).
- Menyebut "bacaan qari" pada UI/listing selama sumbernya TTS.
- Menambah izin atau SDK (analytics/iklan) demi "diagnostik" — merusak posisi Data Safety & Families.
- Mengubah teks ayat untuk membuat TTS berjeda (menyisipkan koma/harakat tambahan) — teks ibadah,
  tidak boleh diubah demi kenyamanan engine.
