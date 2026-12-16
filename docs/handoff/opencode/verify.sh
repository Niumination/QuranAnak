#!/usr/bin/env bash
# verify.sh — cek keadaan repo QuranAnak terhadap syarat rilis v0.2.0.
# Pemakaian:  cd <root-repo-QuranAnak> && bash /path/ke/opencode/verify.sh
# Keluaran: daftar PASS / WARN / FAIL + ringkasan. Exit 0 bila tidak ada FAIL.
# Tidak mengubah apa pun (read-only).
set -u

PASS=0; WARN=0; FAIL=0
ok()   { PASS=$((PASS+1)); printf '  \033[32mPASS\033[0m  %s\n' "$*"; }
warn() { WARN=$((WARN+1)); printf '  \033[33mWARN\033[0m  %s\n' "$*"; }
bad()  { FAIL=$((FAIL+1)); printf '  \033[31mFAIL\033[0m  %s\n' "$*"; }
sec()  { printf '\n\033[1;36m%s\033[0m\n' "$*"; }

# ---- 0. root repo? ----
if [ ! -f settings.gradle ] && [ ! -f settings.gradle.kts ]; then
  echo "FATAL: jalankan dari root repo QuranAnak (settings.gradle[.kts] tidak ditemukan)."; exit 2
fi
GRADLE=$(ls app/build.gradle.kts app/build.gradle 2>/dev/null | head -1)
[ -n "$GRADLE" ] || GRADLE="app/build.gradle"

sec "0. Repo"
if command -v git >/dev/null && git rev-parse --git-dir >/dev/null 2>&1; then
  echo "  branch   : $(git rev-parse --abbrev-ref HEAD 2>/dev/null)"
  echo "  commit   : $(git log -1 --format='%h %s' 2>/dev/null | cut -c1-90)"
  echo "  remote   : $(git remote get-url origin 2>/dev/null || echo '(tidak ada)')"
  if [ -n "$(git status --porcelain 2>/dev/null)" ]; then warn "working tree kotor (ada perubahan belum di-commit)"; else ok "working tree bersih"; fi
  git log -1 --format=%B 2>/dev/null | grep -qi "01bec66" && ok "menyebut 01bec66" || true
else
  warn "bukan repo git — cek versi/commit dilewati"
fi

sec "1. Konfigurasi SDK & versi ($GRADLE)"
grep -nE 'compileSdk|targetSdk|minSdk|versionCode|versionName|applicationId|namespace' "$GRADLE" 2>/dev/null | sed 's/^/  /' || echo "  (tidak ada baris cocok)"

tsdk=$(grep -oE 'targetSdk[[:space:]]*=?[[:space:]]*[0-9]+' "$GRADLE" 2>/dev/null | grep -oE '[0-9]+' | sort -n | tail -1)
[ -n "${tsdk:-}" ] || tsdk=$(grep -rhoE 'targetSdk[^0-9]*[0-9]+' app/build.gradle* gradle/libs.versions.toml build.gradle* 2>/dev/null | grep -oE '[0-9]+' | sort -n | tail -1)
if [ -n "${tsdk:-}" ] && [ "$tsdk" -ge 36 ]; then ok "targetSdk = $tsdk (memenuhi syarat Play ≥ 36)"
elif [ -n "${tsdk:-}" ]; then bad "targetSdk = $tsdk — Play menolak upload (wajib ≥ 36 sejak 31 Agu 2026). Lihat 04-rilis-play/02-cek-sebelum-upload.md §2"
else warn "targetSdk tidak terbaca otomatis — cek manual di $GRADLE"; fi

csdk=$(grep -oE 'compileSdk[[:space:]]*=?[[:space:]]*[0-9]+' "$GRADLE" 2>/dev/null | grep -oE '[0-9]+' | sort -n | tail -1)
[ -n "${csdk:-}" ] && { [ "$csdk" -ge 36 ] && ok "compileSdk = $csdk" || warn "compileSdk = $csdk (< 36, boleh tapi disarankan 36)"; }

vn=$(grep -oE 'versionName[[:space:]]*=?[[:space:]]*"[^"]+"' "$GRADLE" 2>/dev/null | head -1 | sed -E 's/.*"([^"]+)"/\1/')
vc=$(grep -oE 'versionCode[[:space:]]*=?[[:space:]]*[0-9]+' "$GRADLE" 2>/dev/null | grep -oE '[0-9]+' | head -1)
[ "${vn:-}" = "0.2.0" ] && ok "versionName = 0.2.0" || warn "versionName = '${vn:-?}' (harapkan 0.2.0 untuk rilis ini)"
[ "${vc:-}" = "2" ] && ok "versionCode = 2" || warn "versionCode = '${vc:-?}' (harapkan 2 untuk 0.2.0)"
grep -qE 'applicationId[^\n]*id\.niumination\.qurananak' "$GRADLE" 2>/dev/null && ok "applicationId id.niumination.qurananak" || warn "applicationId tidak cocok — cek manual (harus id.niumination.qurananak untuk rilis; .debug hanya untuk varian debug)"
grep -qE 'applicationIdSuffix[^\n]*"\.debug"' "$GRADLE" 2>/dev/null && ok "ada applicationIdSuffix .debug (varian debug)" || warn "applicationIdSuffix .debug tidak terlihat — pastikan suffix hanya di buildType debug"

sec "2. Toolchain (AGP • Gradle • JDK)"
agp=$(grep -rhoE '(com\.android\.application|com\.android\.tools\.build:gradle)[^0-9]{0,40}[0-9]+\.[0-9]+\.[0-9]+' build.gradle* gradle/libs.versions.toml settings.gradle* 2>/dev/null | grep -oE '[0-9]+\.[0-9]+\.[0-9]+' | sort -V | tail -1)
[ -n "${agp:-}" ] || agp=$(grep -hoE '^agp[[:space:]]*=[[:space:]]*"[^"]+"' gradle/libs.versions.toml 2>/dev/null | sed -E 's/.*"([^"]+)"/\1/')
if [ -n "${agp:-}" ]; then
  if [ "$(printf '%s\n%s\n' "8.9.1" "$agp" | sort -V | head -1)" = "8.9.1" ]; then ok "AGP = $agp (≥ 8.9.1)"; else bad "AGP = $agp (< 8.9.1 — belum bisa compileSdk 36)"; fi
else warn "versi AGP tidak terdeteksi otomatis"; fi

gw=$(grep -hoE 'gradle-[0-9]+\.[0-9]+(\.[0-9]+)?-(bin|all)\.zip' gradle/wrapper/gradle-wrapper.properties 2>/dev/null | grep -oE '[0-9]+\.[0-9]+(\.[0-9]+)?' | head -1)
if [ -n "${gw:-}" ]; then
  if [ "$(printf '%s\n%s\n' "8.11.1" "$gw" | sort -V | head -1)" = "8.11.1" ]; then ok "Gradle wrapper = $gw (≥ 8.11.1)"; else bad "Gradle wrapper = $gw (< 8.11.1 — syarat AGP 8.9.x)"; fi
else warn "versi Gradle wrapper tidak terdeteksi"; fi

if command -v java >/dev/null; then
  jv=$(java -version 2>&1 | head -1); echo "  java: $jv"
  case "$jv" in *\"17.*|*\"21.*|*\"23.*|*\"25.*) ok "JDK ≥ 17" ;; *) warn "JDK mungkin < 17 — AGP 8.x butuh JDK 17+" ;; esac
else fail_jdk=1; bad "java tidak ditemukan di PATH (butuh JDK 17+)"; fi

sec "3. Konten & test"
CONTENT=$(find app/src -name 'Content.kt' 2>/dev/null | head -1)
[ -n "${CONTENT:-}" ] && ok "Content.kt ditemukan: $CONTENT" || bad "Content.kt tidak ditemukan di app/src"
[ -n "${CONTENT:-}" ] && echo "  baris: $(wc -l < "$CONTENT")"
TEST=$(find app/src -name 'ContentTest.kt' 2>/dev/null | head -1)
[ -n "${TEST:-}" ] && ok "ContentTest.kt ditemukan: $TEST" || warn "ContentTest.kt tidak ditemukan (nama lain?)"
for f in LANDASAN-DAN-ROADMAP.md CONTENT-JUZ30-STATUS.md F1-AUDIO-QARI.md UX-WIREFRAMES.md PLAY-STORE-LISTING.md CONTENT-REVIEW-CHECKLIST.md BUILD-STATUS.md; do
  found=$(find . -maxdepth 3 -name "$f" -not -path './.git/*' 2>/dev/null | head -1)
  [ -n "$found" ] && ok "dokumen: $found" || warn "dokumen tidak ditemukan: $f"
done
if [ -f .github/workflows/*.yml ] 2>/dev/null || ls .github/workflows/*.y*ml >/dev/null 2>&1; then ok "workflow CI ada: $(ls .github/workflows | tr '\n' ' ')"; else warn "tidak ada .github/workflows"; fi

sec "4. Keamanan signing"
if [ -f key.properties ]; then ok "key.properties ada"; else warn "key.properties belum ada (normal sebelum FASE 2)"; fi
if [ -f .gitignore ] && grep -qE '^\s*key\.properties|key\.properties' .gitignore; then ok ".gitignore memuat key.properties"; else bad ".gitignore TIDAK memuat key.properties — tambahkan sebelum membuatnya"; fi
if [ -f .gitignore ] && grep -qE '\*\.keystore|\*\.jks' .gitignore; then ok ".gitignore memuat *.keystore/*.jks"; else warn ".gitignore belum memuat *.keystore/*.jks"; fi
if command -v git >/dev/null && git ls-files 2>/dev/null | grep -qiE '\.(keystore|jks)$|key\.properties$'; then bad "ADA keystore/key.properties yang TER-TRACK git — keluarkan dari repo SEKARANG (git rm --cached)!"; else ok "tidak ada keystore/key.properties yang ter-track git"; fi

sec "5. Artefak"
[ -d artifacts ] && ok "folder artifacts/ ada: $(ls artifacts | wc -l) file" || warn "folder artifacts/ belum ada"
ls artifacts/*.aab >/dev/null 2>&1 && ok "AAB rilis ada: $(ls artifacts/*.aab | tr '\n' ' ')" || warn "belum ada AAB rilis di artifacts/ (jalankan release-v0.2.0.sh)"
[ -f artifacts/SHA256SUMS-0.2.0.txt ] && ok "SHA256SUMS-0.2.0.txt ada" || warn "belum ada SHA256SUMS-0.2.0.txt"

printf '\n\033[1m== RINGKASAN: %d PASS · %d WARN · %d FAIL ==\033[0m\n' "$PASS" "$WARN" "$FAIL"
if [ "$FAIL" -gt 0 ]; then echo "Ada FAIL — selesaikan dulu (lihat baris merah)."; exit 1; fi
echo "Tidak ada FAIL. Lanjut: 04-rilis-play/release-v0.2.0.sh → Play Console (03-upload-internal-testing.md)."
exit 0
