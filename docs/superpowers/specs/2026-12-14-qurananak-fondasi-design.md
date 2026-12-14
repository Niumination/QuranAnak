# QuranAnak — Desain Fondasi v0.1 (2026-12-14)

## Niat

Landasan aplikasi Android untuk anak belajar Al-Qur'an dengan alur:
**kenal huruf → suku kata/kata → dengar & tiru → hafalan berulang → paham makna → amalan**,
ditambah modul pendamping orang tua. Operator menyerahkan ide lengkap dan
meminta repo baru + aplikasi pertama dibangun sebagai fondasi; dokumen ini
mencatat keputusan tersebut.

## Batasan keras

- Tanpa iklan, tanpa izin internet, tanpa akun pada v0.1 (privasi anak).
- Suara contoh v0.1 memakai text-to-speech perangkat — bukan bacaan qari manusia.
  Label ini tampil jujur di UI; audio qari terkurasi adalah fase berikutnya.
- Makna ayat disederhanakan dari terjemahan Kemenag RI untuk anak — wajib
  verifikasi guru/ustaz sebelum rilis publik.
- Teks mushaf wajib proofreading huruf demi huruf sebelum rilis publik.
- Produk menjual pembelajaran/langganan, bukan menjual bacaan Al-Qur'an.

## Pendekatan yang dipilih

Native Kotlin + Jetpack Compose (reuse toolchain NativeDroid: AGP 8.5.2,
Kotlin 1.9.25, Compose BOM 2024.06.00) karena: satu bahasa, tanpa dependensi
navigasi/backend, APK kecil, dan fondasi yang bisa tumbuh ke Play Store.

Alternatif yang ditunda: Capacitor/web wrapper (lebih lambat untuk TTS dan
teks Arab), dan backend/cloud sejak hari pertama (biaya + data anak, tidak
perlu untuk fondasi).

## Cakupan v0.1

- 28 huruf hijaiyah + contoh kata bergambar emoji + TTS sebutan.
- 10 kartu kata dari Al-Fatihah & Al-Ikhlas dengan latin dan arti.
- Dengar & Tiru: Al-Fatihah (7 ayat) dan Al-Ikhlas (4 ayat), per potongan
  kecil, nilai diri "Aku Bisa".
- Hafalan: sembunyikan kata (2 level) + daftar ayat dikuasai.
- Paham Makna: makna anak per ayat + "Amalkan" + kuis per ayat.
- Progres lokal (SharedPreferences): bintang, huruf dikenal, ayat dikuasai,
  kuis selesai, hitungan sesi. Tanpa server.
- Gerbang orang tua (soal matematika) → panduan pendampingan, catatan
  kejujuran produk, privasi, dan atur ulang progres.

## Di luar cakupan (fase berikut)

Rekaman qari manusia per ayat, koreksi suara anak, jadwal spaced-repetition
nyata (notifikasi), surah Juz 'Amma lanjutan, mode membaca mushaf penuh,
langganan Play Billing, analitik privat, iOS.
