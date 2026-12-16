# Uji di Perangkat Android

Panduan singkat memasang build debug QuranAnak v0.2.0 di HP Android sungguhan lalu menjalankan checklist uji runtime.

APK uji: `artifacts/QuranAnak-0.2.0-debug.apk` (build 2e19b9b, terbaru)
(SHA-256 `ff004812a681b10fb51a5db4cec476288e6da7823668f6f6bd0bc4c16eb8e353`, package `id.niumination.qurananak.debug`)

Perangkat di tailnet ini: **infinix-gt-30-pro** (Android).

## 1. Kirim APK ke HP

Dari VPS, lewat Taildrop:

```bash
tailscale file cp artifacts/QuranAnak-0.2.0-debug.apk infinix-gt-30-pro:
```

Di HP:

1. Buka aplikasi **Tailscale**.
2. Terima file yang masuk (Taildrop) → APK tersimpan, biasanya di folder Unduhan.
3. Ketuk APK untuk memasang.

Bila HP lain yang dipakai, ganti nama perangkat: cek dengan `tailscale status`.

## 2. Izinkan "instal dari sumber tak dikenal"

Android memblokir pemasangan APK di luar Play Store secara bawaan:

1. Ketuk APK → bila muncul peringatan, pilih **Setelan** / **Pengaturan**.
2. Aktifkan **Izinkan dari sumber ini** (instal aplikasi tak dikenal) untuk aplikasi yang membuka APK (Files / Tailscale / browser).
3. Kembali → **Pasang / Install**.

Alternatif bila tersambung USB ke VPS (USB debugging aktif di HP):

```bash
adb devices
adb install -r artifacts/QuranAnak-0.2.0-debug.apk
```

`-r` memasang ulang di atas versi lama tanpa menghapus data.

## 3. Jalankan checklist

Ikuti **`docs/handoff/03-uji-perangkat/01-checklist-runtime.md`** di HP: tandai tiap butir ☐ → ☑, prioritas **P0** wajib lulus sebelum rilis.

## 4. Bila ada adb / logcat

Panduan lengkap: **`docs/handoff/03-uji-perangkat/03-perintah-adb-dan-logcat.md`**. Yang paling sering dipakai:

```bash
adb devices
adb install -r artifacts/QuranAnak-0.2.0-debug.apk
adb shell monkey -p id.niumination.qurananak.debug -c android.intent.category.LAUNCHER 1
adb logcat -c                        # bersihkan log sebelum reproduksi
adb logcat | grep -iE "qurananak|AndroidRuntime|FATAL"
adb logcat -d > bukti/logcat-sesi.txt # simpan sebagai bukti
adb exec-out screencap -p > bukti/A3-layar-awal.png
```

Tanda GAGAL yang dicatat: `FATAL EXCEPTION` yang menyebut `id.niumination`, atau `ANR in id.niumination`.

## 5. Laporkan hasil

Salin **`docs/handoff/03-uji-perangkat/02-template-bukti-laporan.md`** per perangkat menjadi `bukti/laporan-<perangkat>-<tanggal>.md`, isi identitas perangkat, hasil per bagian, daftar kegagalan (satu blok per kegagalan), dan verdict (LULUS / LULUS DENGAN CATATAN / GAGAL). Lampirkan tangkapan layar dan logcat di folder `bukti/`.
