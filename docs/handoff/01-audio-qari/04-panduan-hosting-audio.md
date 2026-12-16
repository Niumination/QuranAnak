# Panduan hosting audio qari

Setelah rekaman diterima dan lolos `siapkan-paket-audio.py`, file harus bisa diunduh aplikasi.
Aplikasi memanggil `AUDIO_BASE_URL + s{surah}_a{ayah}[_c{n}].mp3` (lihat `F1-AUDIO-QARI.md`).

## Kebutuhan minimum hosting

| Syarat | Kenapa | Cara cek |
|---|---|---|
| HTTPS | Android 9+ memblokir HTTP polos secara default | buka URL di browser → gembok |
| `Accept-Ranges: bytes` (dukungan Range) | ExoPlayer memakai Range untuk seek/ulang | `curl -sI <url> \| grep -i accept-ranges` → `bytes` |
| `Content-Type: audio/mpeg` | pemutar & caching | `curl -sI <url> \| grep -i content-type` |
| Stabil / CDN | 55 file × ~200 KB–1 MB = 10–55 MB total; pemakaian kecil | `tools/cek-url-audio.py` |
| Boleh diakses publik (tanpa login) | aplikasi tidak punya auth | buka URL di jendela privat |

## Pilihan hosting (dari yang paling murah/cepat)

### 1. Vercel (akun sudah tersambung) — **rekomendasi untuk mulai**
- Taruh MP3 di repo/privat atau proyek statis `qurananak-audio`, deploy → `https://<proj>.vercel.app/<file>.mp3`.
- Biaya: Hobby gratis, **tapi** ada kuota bandwidth bulanan (cek batas terbaru di dasbor); kalau
  terlampaui, deployment bisa kena limit — cukup untuk uji internal, kurang cocok untuk produksi
  ramai.
- Kelebihan: HTTPS + Range otomatis; cepat disiapkan; tidak perlu akun baru.
- Kekurangan: setiap deploy baru membuat URL berubah bila tidak pakai alias produksi — pakai
  domain alias `/` (mis. `qurananak-audio.vercel.app`) sebagai `AUDIO_BASE_URL`.

### 2. GitHub Releases / raw (via jsDelivr)
- Unggah MP3 ke rilis repo → URL `https://cdn.jsdelivr.net/gh/<user>/<repo>@<tag>/<file>`.
- Biaya: gratis. Kelebihan: stabil, CDN. Kekurangan: jsDelivr punya batas ukuran per file &repo
  sebaiknya publik; untuk repo privat tidak jalan.

### 3. Cloudflare R2 + custom domain
- Biaya: gratis sampai 10 GB penyimpanan, **egress gratis** (R2 tidak menagih keluar data).
- Kelebihan terbaik jangka panjang: murah, cepat, Range penuh.
- Kekurangan: setup akun + domain (~30 menit pertama kali).

### 4. VPS yang sudah dimiliki (mis. LightVela, sesuai `ecosystem-config`)
- Taruh di `nginx`: `location /audio/ { root /srv/qurananak; add_header Accept-Ranges bytes; }`.
- Biaya: nol tambahan bila VPS sudah ada. Kekurangan: bandwidth VPS terbatas, perlu pantau.
- Cocok untuk tahap internal testing.

**Saran tahap ini:** Vercel (uji internal) → Cloudflare R2 + domain saat sudah di Play Store.

## Ukuran & format yang disarankan

- MP3 CBR **64–96 kbps mono, 44,1 kHz** — suara manusia tetap jernih untuk anak, hemat kuota
  (55 ayat ≈ **8–12 MB total**).
- Durasi total 55 ayat Al-Fatihah + Juz 30 pendek ≈ 12–18 menit → ~10 MB di 80 kbps.
- Jangan pakai WAV mentah di hosting; konversi dulu.
- Contoh konversi (butuh ffmpeg di mesinmu):
  ```
  ffmpeg -i input.wav -ac 1 -ar 44100 -codec:a libmp3lame -b:a 80k s001_a001.mp3
  ```
- Normalisasi volume: `ffmpeg -i in.mp3 -af loudnorm=I=-16:TP=-1.5:LRA=11 -b:a 80k out.mp3`
  (target kira-kira -16 LUFS agar seragam antar ayat).

## Langkah unggah (contoh Vercel)

```bash
# 1. Siapkan folder audio yang lolos validator
python3 tools/siapkan-paket-audio.py --audio-dir ./audio-siap --out ./audio-siap

# 2. Proyek statis minimal di folder deploy
mkdir qurananak-audio && cd qurananak-audio
cp -r ../audio-siap/*.mp3 .
cp ../audio-siap/manifest.json .
npx vercel deploy --prod        # atau: vercel --prod

# 3. Uji URL
python3 ../tools/cek-url-audio.py --base-url "https://qurananak-audio.vercel.app/"

# 4. Isi AUDIO_BASE_URL di build aplikasi (v0.3.0):
#    mis. di gradle.properties / BuildConfig: AUDIO_BASE_URL=https://qurananak-audio.vercel.app/
```
> Perhatikan **garis miring akhir** pada `AUDIO_BASE_URL`: aplikasi menggabungkannya langsung
> dengan nama file. Cek cara repo menyusun URL di `F1-AUDIO-QARI.md`/`AudioRepository` sebelum
> memastikan format akhir (`.../` vs `...`).

## Setelah hosting aktif

- Jalankan `tools/cek-url-audio.py` → harus 55/55.
- Uji **satu ayat** di perangkat nyata dengan mode pesawat OFF (lihat `03-uji-perangkat` §H).
- Perbarui `PLAY-STORE-LISTING.md`: tidak perlu menyebut hosting; cukup bahwa audio berlisensi.
- Update registry/katalog ke v0.3.0 dan `tools/log-unduhan-audio.csv` semua `SIAP`.
