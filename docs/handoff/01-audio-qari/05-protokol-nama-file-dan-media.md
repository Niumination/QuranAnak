# Protokol nama file, format media, dan struktur paket audio

Kontrak teknis aplikasi (dari `F1-AUDIO-QARI.md` di repo):

```
s{surah}_a{ayah}[_c{n}].mp3
```

- `s{surah}` — nomor surah **3 digit**, nol di depan: `001`=Al-Fatihah, `114`=An-Nas, `113`=Al-Falaq…
- `a{ayah}` — nomor ayat **3 digit** dalam surah: `a001`…`a007`.
- `_c{n}` — **opsional**, canal/cut: potongan beberapa ayat bila satu ayat terlalu panjang; `n` mulai 1.
- Ekstensi: `.mp3` (huruf kecil). Huruf kecil semua, tanpa spasi, tanpa karakter selain `a-z 0-9 _ .`

## 55 nama file yang diharapkan (v0.2.0)

| Surah | Nomor | Ayat | Nama file |
|---|---|---|---|
| Al-Fatihah | 001 | 7 | `s001_a001.mp3` … `s001_a007.mp3` |
| An-Nas | 114 | 6 | `s114_a001.mp3` … `s114_a006.mp3` |
| Al-Falaq | 113 | 5 | `s113_a001.mp3` … `s113_a005.mp3` |
| Al-Ikhlas | 112 | 4 | `s112_a001.mp3` … `s112_a004.mp3` |
| Al-Masad / Al-Lahab | 111 | 5 | `s111_a001.mp3` … `s111_a005.mp3` |
| An-Nasr | 110 | 3 | `s110_a001.mp3` … `s110_a003.mp3` |
| Al-Kafirun | 109 | 6 | `s109_a001.mp3` … `s109_a006.mp3` |
| Al-Kawthar | 108 | 3 | `s108_a001.mp3` … `s108_a003.mp3` |
| Al-Ma'un | 107 | 7 | `s107_a001.mp3` … `s107_a007.mp3` |
| Quraisy | 106 | 4 | `s106_a001.mp3` … `s106_a004.mp3` |
| Al-Fil | 105 | 5 | `s105_a001.mp3` … `s105_a005.mp3` |

**Total: 7+6+5+4+5+3+6+3+7+4+5 = 55 file.** ✓ cocok dengan assertion "55 ayat" di `ContentTest`.

> ⚠️ Nomor surah di atas adalah nomor mushaf standar dan diasumsikan cocok dengan field `surah`
> yang dipakai `AudioRepository`/`Content`. **Cek sekali** terhadap `Content.kt` di repo — kalau kode
> memakai nomor internal 1–11 (bukan 105–114), sesuaikan nama file mengikuti kode, bukan tabel ini.

## Spesifikasi rekaman

| Parameter | Nilai yang diminta | Toleransi |
|---|---|---|
| Format penyerahan | WAV 16-bit atau MP3 ≥128 kbps | WAV lebih baik (hindari generasi ulang) |
| Kanal | Mono | Stereo diperbolehkan |
| Sample rate | 44,1 kHz | 32–48 kHz aman |
| Diam awal/akhir | 0,3–0,5 detik (bukan 0, bukan 3) | 0,2–1,0 detik |
| Antar-ayat (bila satu file) | jeda 1,5–2,5 detik yang jelas | — |
| Ekstra | tanpa musik, tanpa suara latar, tanpa pengumuman pembuka | — |
| Kebisingan | ruangan tenang, tanpa gema masjid yang tajam | — |

## Jika qari menyerahkan satu file panjang per surah

1. Dengarkan, temukan batas ayat (jeda). Potong dengan Audacity (`Ctrl+I` split) atau:
   ```
   ffmpeg -i s114_full.wav -ss <mulai> -to <selesai> -c copy s114_a001.mp3
   ```
2. Beri nama sesuai tabel. Jalankan validator — akan menangkap salah nama/salah jumlah.
3. Bila satu ayat terlalu panjang (>30–40 detik), boleh dipecah dengan `_c1`, `_c2` **hanya bila
   kode aplikasi mendukung `_c{n}`** (kontrak menyebutnya opsional — cek `AudioRepository`).

## Struktur folder paket siap unggah

```
audio-siap/
  s001_a001.mp3
  …
  s105_a005.mp3
  manifest.json        ← dihasilkan siapkan-paket-audio.py
```

`manifest.json` berisi: daftar surah → daftar ayat → nama file, ukuran byte, dan SHA-256 masing-masing.
Simpan juga salinan manifest di repo `docs/` agar kontrak bisa diverifikasi tanpa membuka hosting.

## Validasi otomatis

```bash
python3 tools/siapkan-paket-audio.py --audio-dir /path/ke/audio-siap --out /path/ke/audio-siap
```
Keluar dengan kode 0 hanya bila **tepat 55 file** bernama benar ada, berukuran wajar, dan bisa dibaca
sebagai audio (cek header ID3/MP3/WAV). Keluar 1 + daftar masalah bila tidak.

```bash
python3 tools/cek-url-audio.py --base-url https://hosting.example/
```
Cek 55 URL: status 200, `Content-Type: audio/*`, `Accept-Ranges: bytes`, ukuran > 20 KB.
