# Perintah adb & logcat — untuk bukti uji yang lebih kuat

Opsional. Semua bisa dilakukan tanpa laptop; adb hanya membuat bukti lebih rapi.
Prasyarat: Platform Tools (`adb`) di laptop + **USB debugging** aktif di HP.

## Pasang & buka

```bash
# cek perangkat terdeteksi
adb devices

# pasang APK
adb install -r artifacts/QuranAnak-0.2.0-debug.apk

# buka aplikasi
adb shell monkey -p id.niumination.qurananak.debug -c android.intent.category.LAUNCHER 1

# info versi yang terpasang (cocokkan dengan 0.2.0 / 2)
adb shell dumpsys package id.niumination.qurananak.debug | grep -E "versionName|versionCode|firstInstallTime"
```

## Logcat: crash & bukti

```bash
# bersihkan log, lalu reproduksi masalah di HP
adb logcat -c

# tampilkan hanya baris aplikasi + crash (biarkan berjalan, tekan Ctrl+C untuk berhenti)
adb logcat | grep -iE "qurananak|AndroidRuntime|FATAL"

# simpan ke file bukti
adb logcat -d > bukti/logcat-sesi.txt

# crash spesifik:
adb logcat -d -b crash
```

Tanda **GAGAL** yang harus dicatat: ada `FATAL EXCEPTION` menyebut `id.niumination` atau kelas
aplikasi; ada `ANR in id.niumination`.

## Tangkapan layar & rekaman (opsional)

```bash
adb exec-out screencap -p > bukti/A3-layar-awal.png
adb shell screenrecord --time-limit 30 /sdcard/uji.mp4 && adb pull /sdcard/uji.mp4 bukti/
```

## Yang dikumpulkan sebagai bukti

| Bukti | Perintah |
|---|---|
| Versi terpasang | `dumpsys package ...` di atas |
| Daftar izin yang diminta | `adb shell dumpsys package id.niumination.qurananak.debug \| grep -A20 grantedPermissions` |
| File rekaman anak tersimpan lokal | `adb shell run-as id.niumination.qurananak.debug ls -la files/recordings` |
| Tidak ada crash selama sesi | `adb logcat -d \| grep -i "FATAL EXCEPTION"` → kosong |
| Tidak ada ANR | `adb logcat -d \| grep -i "ANR in"` → kosong |

> Catatan: `run-as` hanya berfungsi pada build **debug** (asli/`debuggable`). Itu memang build uji ini.

## Uji cepat "tidak ada jaringan" (untuk H0/H3)

```bash
# mode pesawat lewat adb (mengembalikan juga: 0)
adb shell cmd connectivity airplane-mode enable
# … jalankan aplikasi, cek tidak ada crash …
adb shell cmd connectivity airplane-mode disable
```

## Bila tidak ada adb

Cukup: (1) tangkapan layar tiap bagian penting, (2) catat langkah di laporan, (3) bila crash,
salin pesan "Aplikasi QuranAnak berhenti" + waktu kejadian. Itu sah untuk laporan.
