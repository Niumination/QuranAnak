# 05 — Registry & status ekosistem

Catatan status yang bisa diverifikasi + usulan pembaruan registry. Registry asli
(`ecosystem-vps.json` / katalog, commit `524b6da`) **tidak ada di workspace sesi ini** dan repo
`Niumination/ecosystem-config` yang terlihat publik **tidak memuat** `ecosystem-vps.json` maupun
entri QuranAnak. Karena itu blok ini **tidak mengubah registry** — ia menyediakan entri yang siap
ditempelkan oleh kamu/sesi berikutnya.

## Hasil pemeriksaan (16 Des 2026)

| Yang diperiksa | Hasil |
|---|---|
| `github.com/Niumination/QuranAnak` | **404** (privat / terhapus / nama beda) |
| `github.com/Niumination/qurananak`, `Quran-Anak` | 404 |
| Pencarian repo publik `qurananak` | 0 hasil |
| `Niumination/ecosystem-config` (trees) — grep `quran\|anak\|ngaji` | tidak ada |
| 144 repo publik Niumination (2 halaman API) | tidak ada QuranAnak |
| Google Drive — cari `QuranAnak/qurananak/QURAN-ANAK` | 0 file |
| Vercel — proyek dengan `quran` | 0 proyek |

**Implikasi:** semua artefak dari sesi sebelumnya (`01bec66`, APK `artifacts/`, registry `524b6da`)
tidak bisa saya akses dari sini. Dokumen disusun dari ringkasan status; bila repo memang privat —
tidak ada blocker untuk 4 blok pekerjaan ini. Bila **mestinya publik** — cek nama & visibilitas repo.

## Usulan entri registry v0.2.0

Lihat `ecosystem-entry.qurananak.json` — satu objek JSON berisi field yang lazim di registry
ekosistem (nama, status, versi, commit, build, bukti, blocker). **Tambahkan/tempel** ke
`ecosystem-vps.json` atau katalog sesuai skema yang kamu pakai — sesuaikan nama field bila
skemamu berbeda. Jangan menimpa file registry tanpa memeriksa bentuk aslinya dulu.

## Status yang jujur untuk dicatat

| Fakta | Nilai | Sumber |
|---|---|---|
| Versi kode | v0.2.0, commit `01bec66` | ringkasan sesi sebelumnya (belum diverifikasi ulang) |
| Unit test | 7/7 `ContentTest` lulus | idem |
| APK debug | 10.738.063 B, SHA-256 `20f278…9e01` | idem |
| CI | run `49613031365` hijau | idem |
| Registry | commit `524b6da` | idem |
| **Uji perangkat nyata** | **BELUM** | ringkasan sesi sebelumnya |
| **Telaah guru** | **BELUM** | idem |
| **Audio qari** | belum ada (v0.3.0) | idem |
| **Keystore/Play** | belum ada | idem |
| **targetSdk** | 34 → **wajib 36 untuk Play** | isi repo (`BUILD-STATUS.md`); aturan Play per 31 Agu 2026 |

> Konvensi yang saya sarankan: setiap status yang tidak bisa dibuktikan dari artefak yang ada,
> tandai `"unverified": true` — lebih baik daripada registry yang mengklaim tanpa bukti.
