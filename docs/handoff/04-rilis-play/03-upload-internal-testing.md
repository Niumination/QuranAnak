# 03 — Play Console: buat app → internal → closed → produksi

Semua langkah di UI Play Console (console.play.google.com). Perkiraan: 60–90 menit sekali duduk
untuk internal testing; closed testing 14 hari (personal account) atau langsung bila organisasi.

---

## Langkah 0 — Buat aplikasi (sekali)

1. Play Console → **Create app**.
2. Isi:
   - **App name:** `QuranAnak` (atau nama final dari `PLAY-STORE-LISTING.md`; ≤30 karakter).
   - **Default language:** Indonesian (Bahasa Indonesia).
   - **App or game:** App.
   - **Free or paid:** Free.
   - Centang deklarasi kebijakan & ekspor AS (aplikasi ini tidak memakai kriptografi ekspor khusus → jawab sesuai).
3. Simpan.

> Nama `QuranAnak` harus dicek ketersediaan di Play (nama aplikasi unik global). Kalau terpakai,
> gunakan nama dari `PLAY-STORE-LISTING.md`.

## Langkah 1 — App content (siapkan sebelum upload pertama)

Menu: **Policy → App content**. Progres akan terlihat sebagai daftar isian *(isi sesuai dokumen
di folder ini)*:

| Isian | Jawaban | Rujukan |
|---|---|---|
| Privacy policy | URL kebijakan privasi | `07-kebijakan-privasi.md` |
| Ads | **Tidak ada iklan** | sudah terbukti: tanpa AdMob/`AD_ID` |
| App access | **Semua fitur tersedia tanpa login** *(tidak ada login/kode)* | — |
| Content rating | Kuesioner IARC | `06-asesmen-policy-dan-rating.md` |
| Target audience | **Anak** (lihat usia di dokumen itu) + *Families* | `06-asesmen-policy-dan-rating.md` |
| Content declarations | Kategori aplikasi & konten grafis | `06-...` |
| Data safety | Formulir data | `04-data-safety-worksheet.md` |
| Government apps | Tidak (kecuali aplikasi ini atas nama instansi → lihat dokumen 06) |
| Financial features | Tidak ada | — |
| Health apps | Tidak | — |
| Advertising ID | Tidak ada | — |
| Photo/media (READ_MEDIA) | Tidak diperlukan | — |
| **Data deletion** | Tidak ada akun/data server → jelaskan di kolom yang tersedia bila diminta | `04-...` |

## Langkah 2 — Upload pertama → Internal testing

1. **Test and release → Testing → Internal testing → Create new release**.
2. Upload `app/build/outputs/bundle/release/app-release.aab` (dari `release-v0.2.0.sh`).
3. Terima **Play App Signing** (default) — catat SHA-256 sertifikat di `bukti/`.
4. **Release notes** (ID):
   > *Rilis perdana 0.2.0: Al-Fatihah + 10 surah Juz 30 (55 ayat), peta petualangan, kuis,
   > setoran hafalan dengan validasi orang tua, batas waktu layar, rekam & bandingkan suara.*
5. **Testers:** tambah emailmu sendiri/anak buahmu (maks 100). Salin tautan opt-in.
6. Simpan → **Review release** → *Start rollout to Internal testing*.

### Verifikasi internal testing (10 menit)

- [ ] Buka tautan opt-in di HP → terima → instal dari Play Store → buka → lolos bagian A checklist uji.
- [ ] Pastikan versi yang terpasang `0.2.0 (2)`.
- [ ] **Pre-launch report** (otomatis setelah beberapa jam): buka **Test and release → Testing →
      Pre-launch report** → lihat crash, ANR, tangkapan layar otomatis di beberapa perangkat Google.
      *Ini bonus uji perangkat nyata dari Google — baca ringkasannya.*

## Langkah 3 — Closed testing (wajib untuk akun personal baru)

Hanya untuk akun **personal** yang dibuat ≥13 Nov 2023; **organisasi** boleh langsung ke produksi.

1. **Testing → Closed testing → Create new release** → AAB yang sama (versionCode sama boleh,
   karena tiap track punya jalur rilis sendiri; Play akan minta versionCode baru hanya bila
   mengirim **update**).
2. **Testers:** buat daftar email **≥12 orang** (teman/keluarga/komunitas). Yang dihitung =
   **tester yang sudah *opt-in*** lewat tautan, **bukan** yang hanya dimasukkan emailnya.
3. Kumpulkan ≥12 opt-in → **mulai hitungan 14 hari berturut-turut**.
   - Satu tester opt-out → jamnya reset untuk orang itu. Bujuk jangan opt-out.
   - Ini per-aplikasi: app berikutnya butuh gelombang sendiri.
4. Selama 14 hari: minta tester benar-benar memakai (anak membuka surah, setoran, dsb) — Google
   menilai *engagement* saat review akses produksi.
5. Hari ke-14: **Dashboard → Apply for production** → jawab 3 pertanyaan (fitur dipakai tester,
   perilaku pemakaian, umpan balik & cara mengumpulkannya). Review biasanya ≤7 hari.

Templat jawaban (sesuaikan dengan fakta):
> *Testers (12 orang tua di komunitas TPA …, anak usia …) memakai semua fitur: membaca 11 surah,
> kuis, setoran + validasi ortu, rekam suara, batas waktu layar. Umpan balik dikumpulkan via
> WhatsApp group + 2 sesi tatap muka; ringkasannya: … (2–3 poin nyata).*

## Langkah 4 — Produksi

1. Track **Production → Create release** → AAB yang sama → catatan rilis.
2. **Staged rollout 20%** dulu → pantau Android vitals 24–48 jam → naikkan 100%.
3. Selesai: v0.2.0 terbit.

## Tabel pelacakan (salin ke `bukti/pelacakan-play.md`)

| Tahap | Tanggal | Status | Catatan/bukti |
|---|---|---|---|
| Akun Play terdaftar + identitas verified | | | |
| App dibuat | | | |
| App content lengkap (semua isian) | | | |
| Internal testing rilis 0.2.0 | | | |
| Pre-launch report dibaca (crash ___) | | | tautan |
| Closed testing mulai (hari ke-1) | | | ≥12 tester opt-in |
| Hari ke-14 tercapai | | | |
| Apply for production dikirim | | | |
| Produksi disetujui | | | |
| Staged rollout 20% → 100% | | | |

## Galat Play Console yang sering muncul

| Pesan | Arti |
|---|---|
| *"You need to declare the App bundle's target API level to at least 36"* | bab 2 belum dikerjakan → `02-cek-sebelum-upload.md` §2 |
| *"Some required information is missing"* | App content belum lengkap → ulangi Langkah 1 |
| *"This app bundle contains the same version code as an existing release"* | naikkan `versionCode` |
| *"Package name is already in use"* | `applicationId` sudah dipakai app lain — harus unik global |
| *"Your app has not been tested"* (personal) | rutin — internal testing belum jalan; tunggu beberapa jam/lakukan internal dulu |
| *"Production access is locked"* | selesaikan closed testing 12×14 (personal) |

## Kirim kabar ke tester (templat WA, untuk 12 tester closed testing)

> Assalamu'alaikum. Terima kasih sudah bersedia jadi tester aplikasi QuranAnak 🙏
> Caranya: buka tautan ini dari HP: `<link>` → pilih **ikuti tes** → instal dari Play Store →
> buka aplikasi → coba 11 surah, kuis, setoran, dan rekam suara ±10 menit/hari selama 14 hari.
> **Jangan pilih "keluar dari tes"** sampai 2 minggu selesai ya. Kalau ada crash/aneh, screenshot
> dan kirim ke sini. Jazakumullahu khairan!
