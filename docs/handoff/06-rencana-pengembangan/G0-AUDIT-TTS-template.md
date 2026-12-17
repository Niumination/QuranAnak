# G0 — Template audit TTS untuk opencode (isi dan simpan sebagai `G0-AUDIT-TTS.md`)

**Cara pakai:** salin seluruh isi di bawah ini ke opencode (atau isi sendiri), jawab berbasis
**kode yang ada di repo**, sertakan bukti `file:baris`. Jangan mengubah kode pada tahap ini.

## Perintah pembuka (jalankan di root repo)

```bash
# 1. manifest: apakah <queries> TTS ada? (D1/D2)
grep -n -A3 -B1 "TTS_SERVICE" app/src/main/AndroidManifest.xml || echo "D1: TIDAK ADA TTS_SERVICE di manifest"
grep -n "<queries" app/src/main/AndroidManifest.xml || echo "tidak ada blok <queries>"

# 2. lokasi TtsHelper & pemakaiannya
grep -Rn "class TtsHelper\|TextToSpeech(" app/src/main --include=*.kt --include=*.java | head
grep -Rn "setLanguage\|setVoice\|getVoices\|setSpeechRate\|isNetworkConnectionRequired\|UtteranceProgressListener\|shutdown()" app/src/main --include=*.kt --include=*.java | head -30

# 3. siapa yang memanggil (UI) + lifecycle
grep -Rn "TtsHelper\|Dengar Ayat\|Pasang Suara\|TTS perangkat" app/src/main --include=*.kt | head -20
grep -Rn "onResume\|onDestroy" app/src/main --include=*.kt | head -20

# 4. versi yang sekarang
grep -nE "versionCode|versionName|targetSdk|compileSdk" app/build.gradle* | head
git log --oneline -10
```

## Tabel audit (wajib diisi)

| Item | Pertanyaan | Status (OK / BUG / N.A.) | Bukti (file:baris) | Tindakan minimal |
|---|---|---|---|---|
| D1 | Manifest punya `<queries><intent><action android:name="android.intent.action.TTS_SERVICE"/></intent></queries>`? | | | |
| D2 | `<queries>` tidak dibatasi hanya ke package Google? | | | |
| D3 | Daftar kandidat locale memuat urutan `ar-SA` → `ar-EG` → `ar-XA` → Arab lain? | | | |
| D4 | Pemilihan memakai `getVoices()` + `setVoice()` (bukan hanya `setLanguage`)? | | | |
| D5 | Voice `isNetworkConnectionRequired == true` dihindari bila ada offline? | | | |
| D6 | Ada refresh voice saat `onResume` (setelah kembali dari pengaturan TTS)? | | | |
| D7 | `speak()` menunggu `onInit(SUCCESS)` (ada antrean; tidak ada race)? | | | |
| D8 | `UtteranceProgressListener` dipasang; state tombol di-reset di main thread? | | | |
| D9 | `shutdown()` dipanggil di `onDestroy`/`DisposableEffect`? | | | |
| D10 | `onInit != SUCCESS` → pesan error yang terlihat + tombol pengaturan? | | | |
| D11 | `setLanguage`/`setVoice` dipanggil SEBELUM `setSpeechRate`? | | | |
| D12 | (Bukan bug) teks ayat dikirim utuh tanpa penyisipan jeda — konfirmasi tidak ada modifikasi teks | | | |
| D13 | Tidak ada fallback diam-diam ke locale default non-Arab saat tak ada voice Arab? | | | |

## Ringkasan artefak (isi penuh, jangan dipotong)

| Artefak | versionName / versionCode | Bytes | SHA-256 penuh | Catatan |
|---|---|---|---|---|
| `2e19b9b` release APK | | | `4cb19f71…` (lengkapi!) | dikirim via Taildrop ke infinix-gt-30-pro |
| `2e19b9b` debug APK | | | | |

**Keputusan versi yang diusulkan:** build `2e19b9b` → `versionName 0.2.1`, `versionCode 3`
(0.2.0 belum pernah ke Play). Setuju / tidak: ______

## Matriks uji TTS (diisi manusia di HP — boleh opencode cetak tabelnya)

| Perangkat / Android | Status di UI (teks persisnya) | Voice terlihat? (nama/locale) | Data suara Arab | Hasil "Dengar Ayat Lengkap" | Tombol "Pasang Suara Arab" membuka? | Setelah pasang: langsung dikenali? |
|---|---|---|---|---|---|---|
| infinix-gt-30-pro / Android __ | | | ada / tidak | benar / pelafalan Indonesia / diam | ya / tidak | ya / tidak / perlu restart |
| HP 2 / Android __ | | | | | | |
| HP 3 / Android __ | | | | | | |

## Lampiran bukti

- `verify-out.txt` (dari `opencode/verify.sh`)
- `release-out.txt` (dari `04-rilis-play/release-v0.2.0.sh` bila sudah dijalankan)
- `git log --oneline -10`
- tangkapan layar baris status suara di Dengar & Tiru (dari HP)
