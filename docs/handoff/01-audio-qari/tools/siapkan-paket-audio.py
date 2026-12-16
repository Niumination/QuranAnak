#!/usr/bin/env python3
"""siapkan-paket-audio.py — validasi folder audio QuranAnak + buat manifest.json.

Pemakaian:
    python3 siapkan-paket-audio.py --audio-dir ./audio-siap [--out ./audio-siap]
    python3 siapkan-paket-audio.py --audio-dir ./audio-siap --surah-start 1 --count 11   # mode lain

Tanpa dependensi eksternal (stdlib saja).
Kode keluar 0 = semua 55 file ada & valid. 1 = ada masalah (dicetak).
"""
import argparse
import hashlib
import json
import os
import sys

# Kontrak v0.2.0: Al-Fatihah + 10 surah Juz 30 (An-Nas → Al-Fil). Total 55 ayat.
# (nomor surah mushaf, nama, jumlah ayat)
SURAH = [
    (1, "Al-Fatihah", 7),
    (114, "An-Nas", 6),
    (113, "Al-Falaq", 5),
    (112, "Al-Ikhlas", 4),
    (111, "Al-Masad", 5),
    (110, "An-Nasr", 3),
    (109, "Al-Kafirun", 6),
    (108, "Al-Kawthar", 3),
    (107, "Al-Ma'un", 7),
    (106, "Quraisy", 4),
    (105, "Al-Fil", 5),
]

MIN_BYTES = 20_000          # < 20 KB hampir pasti bukan rekaman utuh
MAX_BYTES = 15_000_000      # > 15 MB per ayat: periksa (mungkin WAV tak dikompresi)


def expected_files():
    out = []
    for no, nama, ayat in SURAH:
        for a in range(1, ayat + 1):
            out.append((no, nama, a, f"s{no:03d}_a{a:03d}.mp3"))
    return out


def is_audio_bytes(path: str) -> str:
    """Deteksi kasar isi file: 'mp3' / 'id3' / 'wav' / 'unknown'."""
    with open(path, "rb") as f:
        head = f.read(12)
    if head[:3] == b"ID3":
        return "id3"
    if len(head) >= 2 and head[0] == 0xFF and (head[1] & 0xE0) == 0xE0:
        return "mp3"
    if head[:4] == b"RIFF" and head[8:12] == b"WAVE":
        return "wav"
    return "unknown"


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--audio-dir", required=True, help="folder berisi file mp3")
    ap.add_argument("--out", default=None, help="folder tujuan manifest.json (default = audio-dir)")
    args = ap.parse_args()

    audio_dir = os.path.abspath(args.audio_dir)
    out_dir = os.path.abspath(args.out) if args.out else audio_dir
    if not os.path.isdir(audio_dir):
        print(f"FATAL: folder tidak ada: {audio_dir}")
        return 1
    os.makedirs(out_dir, exist_ok=True)

    exp = expected_files()
    problems = []
    files_meta = []
    present = set(os.listdir(audio_dir))

    for no, nama, ayat, fname in exp:
        p = os.path.join(audio_dir, fname)
        if fname not in present or not os.path.isfile(p):
            problems.append(f"TIDAK ADA  {fname}  ({nama} {ayat})")
            continue
        size = os.path.getsize(p)
        kind = is_audio_bytes(p)
        if size < MIN_BYTES:
            problems.append(f"TERLALU KECIL  {fname}  {size} B")
        if size > MAX_BYTES:
            problems.append(f"TERLALU BESAR  {fname}  {size} B (kompres ke ~80 kbps?)")
        if kind == "unknown":
            problems.append(f"BUKAN AUDIO/HEADER TAK DIKENAL  {fname}")
        if kind == "wav":
            problems.append(f"WAV DI FOLDER .mp3  {fname} — konversi dulu ke mp3")
        h = hashlib.sha256()
        with open(p, "rb") as f:
            for chunk in iter(lambda: f.read(1 << 20), b""):
                h.update(chunk)
        files_meta.append({
            "surah": no, "surah_nama": nama, "ayah": ayat,
            "file": fname, "bytes": size, "sha256": h.hexdigest(),
        })

    expected_names = {f for *_ , f in exp}
    for extra in sorted(present):
        if extra.lower().endswith((".mp3", ".wav", ".m4a", ".ogg")) and extra not in expected_names:
            problems.append(f"FILE TAMBAHAN  {extra}  (tidak diharapkan di kontrak v0.2.0)")
        if extra != extra.strip() or " " in extra:
            problems.append(f"NAMA BERSPASI  {extra!r}")

    manifest = {
        "schema": "qurananak.audio-manifest/1",
        "kontrak": "s{surah:03d}_a{ayah:03d}[_c{n}].mp3",
        "total_ayat": len(exp),
        "total_file_terdeteksi": len(files_meta),
        "total_bytes": sum(f["bytes"] for f in files_meta),
        "surah": [
            {"surah": no, "nama": nama, "ayat": ayat,
             "file": [f["file"] for f in files_meta if f["surah"] == no]}
            for no, nama, ayat in SURAH
        ],
        "files": files_meta,
        "ok": not problems,
    }
    mpath = os.path.join(out_dir, "manifest.json")
    with open(mpath, "w", encoding="utf-8") as f:
        json.dump(manifest, f, ensure_ascii=False, indent=2)

    print(f"== QuranAnak paket audio ==")
    print(f"folder   : {audio_dir}")
    print(f"diharapkan: {len(exp)} file ({len(SURAH)} surah)")
    print(f"ditemukan : {len(files_meta)} file valid-terbaca, total {manifest['total_bytes']:,} B")
    print(f"manifest : {mpath}")
    if problems:
        print(f"\nMASALAH ({len(problems)}):")
        for p in problems:
            print("  - " + p)
        print("\nHASIL: GAGAL (perbaiki dulu, lalu jalankan ulang)")
        return 1
    print("\nHASIL: PASS — 55/55 file ada, terbaca sebagai audio, ukuran wajar.")
    print("Langkah berikut: unggah folder ini ke hosting, lalu jalankan cek-url-audio.py")
    return 0


if __name__ == "__main__":
    sys.exit(main())
