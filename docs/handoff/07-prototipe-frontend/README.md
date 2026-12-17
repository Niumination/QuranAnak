# QuranAnak — prototipe UX/UI v0.2.1

`index.html` adalah prototipe frontend mandiri untuk tiga arah visual aplikasi Android QuranAnak. Pada **16 Des 2026**, pengguna memilih **Varian 02 — Jejak Petualangan**; halaman ini kini membukanya sebagai pilihan aktif.

## Varian

1. **Sahabat Qurani** — hangat, ramah anak, satu misi utama + kartu kegiatan.
2. **Jejak Petualangan — TERPILIH** — belajar sebagai rute langkah kecil; tanpa streak, papan peringkat, atau penalti.
3. **Ruang Tenang** — fokus ke teks, bacaan, makna, dan suasana pendampingan keluarga.

Pilih kartu lain untuk membandingkan. Tombol pratinjau menampilkan Beranda, Peta, Dengar & Tiru, dan Area Orang Tua. Dialog TTS disimulasikan; gerbang orang tua memakai `7 + 5 = 12`.

## Status implementasi pilihan

Arah visual Varian 02 sudah diterapkan pada Jetpack Compose di branch lokal `v0.2.1-ui-jejak` @ `769de65` (turunan `v0.2.1-tts` @ `867c36a`). Perubahan utama: palet hutan/sage/pasir, hero progres, misi kecil, jejak tiga langkah, kartu kegiatan ringkas, peta surah berstatus/progres, dan indikator urutan Dengar → Tiru. Label surah pada kartu latihan mengikuti pilihan surah aktif.

- `testDebugUnitTest`: **16/16 lulus** (ContentTest 7 + TtsVoicePolicyTest 9).
- `testDebugUnitTest` + `assembleDebug`: **BUILD SUCCESSFUL**; APK debug untuk G2: `artifacts/QuranAnak-0.2.1-ui-jejak-debug-sandbox.apk` (11.008.643 B, SHA-256 `49577bbb37b32a53ec6e5325b82460149cd13a92ca5e458f1b14e990e21f017c`).
- APK diverifikasi dengan `aapt2`: `versionName 0.2.1-debug`, `versionCode 3`, `targetSdk 36`, `<queries> TTS_SERVICE`, `allowBackup=false`.
- **Belum di-push** dan **belum diuji runtime pada HP nyata**. APK debug boleh dipakai G2; G2 tetap BELUM sampai ada laporan perangkat.
- Status branch/commit lokal terbaru dicatat di `00-MULAI-DI-SINI.md` dan registry. Jangan gunakan APK release unsigned lama untuk Play.

## Menjalankan prototipe web

Buka `index.html` di browser modern, atau jalankan server statis:

```bash
cd 07-prototipe-frontend
python3 -m http.server 4173 --bind 0.0.0.0
```

## Prinsip dan batas

- **Berangkat dari kode yang ada:** struktur mengikuti `HomeScreen`, `PathScreen`, `ListenRepeatScreen`, dan `ParentScreen`.
- **Anak sebagai pengguna utama, orang tua sebagai pendamping:** tindakan utama jelas, progres bukan nilai.
- **Jujur tentang suara:** TTS perangkat bukan qari; bila data suara Arab offline belum ada, tampilkan informasi, jangan menyamarkan fallback suara Indonesia.
- **Konten:** ayat/transliterasi/contoh makna berasal dari repo dan masih menunggu telaah guru/ustaz; audio qari berlisensi belum ada.
- **Contoh, bukan data nyata:** angka progres/bintang di HTML dummy; HTML tidak menyimpan atau mengirim data.
- **Aksesibilitas awal:** responsif, keyboard focus, label ARIA, state dialog, `prefers-reduced-motion`; tanpa CDN/font eksternal.
- Prototipe web tetap hanya eksplorasi frontend; APK Compose adalah build debug sandbox, bukan pengganti uji perangkat G2.
