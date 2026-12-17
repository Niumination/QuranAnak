#!/usr/bin/env bash
# release-v0.2.0.sh — build + verifikasi rilis QuranAnak (dipakai untuk versi apa pun)
# Versi TIDAK diatur di sini: versionName/versionCode dibaca dari app/build.gradle(.kts)
# (satu-satunya sumber kebenaran), jadi build dan nama artefak selalu sama dengan aplikasi.
# JALANKAN DI ROOT REPO QuranAnak (bukan di folder paket ini):
#    bash /path/ke/paket/04-rilis-play/release-v0.2.0.sh
# Prasyarat: JDK 17+, key.properties di root repo, SDK Platform 36 terpasang.
set -euo pipefail

say() { printf '\n\033[1;36m== %s ==\033[0m\n' "$*"; }
fail() { printf '\n\033[1;31mGAGAL: %s\033[0m\n' "$*"; exit 1; }

# Versi: satu sumber kebenaran = app/build.gradle(.kts).
GRADLE_FILE=""
[ -f app/build.gradle.kts ] && GRADLE_FILE="app/build.gradle.kts"
[ -f app/build.gradle ] && GRADLE_FILE="app/build.gradle"
[ -n "$GRADLE_FILE" ] || fail "app/build.gradle(.kts) tidak ditemukan. Jalankan dari root repo QuranAnak."
VERSION_NAME="$(sed -nE 's/^[[:space:]]*versionName[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/p; s/^[[:space:]]*versionName[[:space:]]+"([^"]+)".*/\1/p' "$GRADLE_FILE" | head -1)"
VERSION_CODE="$(sed -nE 's/^[[:space:]]*versionCode[[:space:]]*=[[:space:]]*([0-9]+).*/\1/p; s/^[[:space:]]*versionCode[[:space:]]+([0-9]+).*/\1/p' "$GRADLE_FILE" | head -1)"
[ -n "$VERSION_NAME" ] || fail "versionName tidak ditemukan di $GRADLE_FILE"
[ -n "$VERSION_CODE" ] || fail "versionCode tidak ditemukan di $GRADLE_FILE"

OUT_DIR="${OUT_DIR:-artifacts}"
STAMP="$(date +%Y%m%d-%H%M%S)"
LOG="$OUT_DIR/release-$VERSION_NAME-$STAMP.log"

mkdir -p "$OUT_DIR"
exec > >(tee "$LOG") 2>&1

say "0. Pre-flight"
[ -f settings.gradle ] || [ -f settings.gradle.kts ] || fail "Bukan root repo (settings.gradle tidak ada). Jalankan dari root repo QuranAnak."
[ -f key.properties ] || fail "key.properties tidak ada di root repo — lihat 01-signing-release.md §3."
grep -q 'key.properties' .gitignore 2>/dev/null || fail ".gitignore belum memuat key.properties — tambahkan dulu demi keamanan."
command -v java >/dev/null || fail "java tidak ditemukan (butuh JDK 17+)"
java -version 2>&1 | head -1
echo "versi aplikasi: $VERSION_NAME (versionCode $VERSION_CODE) dari $GRADLE_FILE"

say "1. Cek konfigurasi SDK"
grep -nE 'compileSdk|targetSdk|minSdk|versionCode|versionName|applicationId' "$GRADLE_FILE" || true
if ! grep -qE 'targetSdk[ =]+3[56]' "$GRADLE_FILE"; then
  echo "PERINGATAN: targetSdk belum 36 — Google Play akan MENOLAK upload (wajib API 36 sejak 31 Agu 2026)."
  echo "            Lihat 02-cek-sebelum-upload.md §2. Skrip ini tetap lanjut membangun."
fi

say "2. Unit test (harus hijau)"
./gradlew testDebugUnitTest --console=plain

say "3. Build rilis"
./gradlew assembleRelease bundleRelease --console=plain

AAB="app/build/outputs/bundle/release/app-release.aab"
APK="app/build/outputs/apk/release/app-release.apk"
[ -f "$AAB" ] || fail "AAB tidak ditemukan: $AAB"
[ -f "$APK" ] || fail "APK release tidak ditemukan: $APK"

say "4. Verifikasi tanda tangan"
keytool -printcert -jarfile "$AAB" | sed -n '1,12p'
command -v jarsigner >/dev/null && { jarsigner -verify "$AAB" | tail -1; }

say "5. Verifikasi identitas APK rilis"
if command -v aapt >/dev/null; then
  aapt dump badging "$APK" | head -2
  echo "--- izin:"; aapt dump permissions "$APK"
else
  echo "(aapt tidak ada di PATH — cek manual: aapt dump badging <apk> | head -2)"
fi

say "6. Salin ke $OUT_DIR"
cp -f "$AAB" "$OUT_DIR/QuranAnak-$VERSION_NAME-release.aab"
cp -f "$APK" "$OUT_DIR/QuranAnak-$VERSION_NAME-release.apk"
( cd "$OUT_DIR" && sha256sum "QuranAnak-$VERSION_NAME-release.aab" "QuranAnak-$VERSION_NAME-release.apk" | tee "SHA256SUMS-$VERSION_NAME.txt" )

say "7. Ringkasan"
cat <<EOF
  versionName : $VERSION_NAME   versionCode : $VERSION_CODE
  AAB         : $OUT_DIR/QuranAnak-$VERSION_NAME-release.aab
  APK         : $OUT_DIR/QuranAnak-$VERSION_NAME-release.apk
  checksum    : $OUT_DIR/SHA256SUMS-$VERSION_NAME.txt
  log         : $LOG

LANGKAH BERIKUT:
  1) Pastikan targetSdk=36 dan build ini sudah diuji di perangkat nyata (03-uji-perangkat).
  2) Play Console → Internal testing → upload AAB.
  3) Isi App content (04-data-safety-worksheet.md, 06-asesmen-policy-dan-rating.md).
  4) Closed testing 12 tester x 14 hari (bila akun personal) → Apply for production.
EOF

say "SELESAI — BUILD SUKSES"
