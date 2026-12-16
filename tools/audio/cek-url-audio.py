#!/usr/bin/env python3
"""cek-url-audio.py — verifikasi 55 URL audio di hosting sebelum dirilis.

Pemakaian:
    python3 cek-url-audio.py --base-url https://qurananak-audio.vercel.app/
    python3 cek-url-audio.py --base-url https://host/audio/ --timeout 15 --json hasil.json

Yang dicek per URL (HEAD, fallback GET 1 byte):
  - status HTTP 200
  - Content-Type audio/*
  - Accept-Ranges: bytes  (wajib untuk seek ExoPlayer)
  - Content-Length >= 20000 B

Kode keluar 0 = 55/55 OK. 1 = ada yang gagal.
Python 3.8+, stdlib saja.
"""
import argparse
import concurrent.futures as cf
import json
import sys
import urllib.error
import urllib.request

SURAH = [
    (1, "Al-Fatihah", 7), (114, "An-Nas", 6), (113, "Al-Falaq", 5),
    (112, "Al-Ikhlas", 4), (111, "Al-Masad", 5), (110, "An-Nasr", 3),
    (109, "Al-Kafirun", 6), (108, "Al-Kawthar", 3), (107, "Al-Ma'un", 7),
    (106, "Quraisy", 4), (105, "Al-Fil", 5),
]
MIN_BYTES = 20_000


def files():
    for no, nama, ayat in SURAH:
        for a in range(1, ayat + 1):
            yield f"s{no:03d}_a{a:03d}.mp3", f"{nama} {a}"


def check_one(base: str, fname: str, label: str, timeout: int):
    url = base.rstrip("/") + "/" + fname
    req = urllib.request.Request(url, method="HEAD",
                                 headers={"User-Agent": "QuranAnak-audio-check/1.0"})
    try:
        with urllib.request.urlopen(req, timeout=timeout) as r:
            status = r.status
            headers = dict((k.lower(), v) for k, v in r.headers.items())
    except urllib.error.HTTPError as e:
        # beberapa server menolak HEAD → coba GET Range 0-0
        if e.code in (403, 405, 501):
            try:
                req = urllib.request.Request(url, headers={
                    "User-Agent": "QuranAnak-audio-check/1.0", "Range": "bytes=0-0"})
                with urllib.request.urlopen(req, timeout=timeout) as r:
                    status = 206 if r.status == 206 else r.status
                    headers = dict((k.lower(), v) for k, v in r.headers.items())
            except Exception as e2:
                return {"file": fname, "label": label, "url": url, "ok": False,
                        "error": f"HTTP {e.code}; retry: {e2}"}
        else:
            return {"file": fname, "label": label, "url": url, "ok": False,
                    "error": f"HTTP {e.code}"}
    except Exception as e:
        return {"file": fname, "label": label, "url": url, "ok": False, "error": str(e)}

    ctype = headers.get("content-type", "")
    ranges = headers.get("accept-ranges", "")
    try:
        size = int(headers.get("content-length", "0"))
    except ValueError:
        size = 0
    problems = []
    if status not in (200, 206):
        problems.append(f"status {status}")
    if not ctype.lower().startswith("audio/"):
        problems.append(f"content-type '{ctype}' bukan audio/*")
    if ranges.lower() != "bytes":
        problems.append(f"accept-ranges '{ranges}' (harus 'bytes')")
    if size < MIN_BYTES:
        problems.append(f"content-length {size} < {MIN_BYTES}")
    return {"file": fname, "label": label, "url": url, "ok": not problems,
            "status": status, "content_type": ctype, "accept_ranges": ranges,
            "bytes": size, "problems": problems}


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--base-url", required=True)
    ap.add_argument("--timeout", type=int, default=15)
    ap.add_argument("--workers", type=int, default=8)
    ap.add_argument("--json", default=None, help="simpan hasil ke file JSON")
    args = ap.parse_args()

    todo = list(files())
    print(f"Memeriksa {len(todo)} URL di bawah {args.base_url} …")
    results = []
    with cf.ThreadPoolExecutor(max_workers=args.workers) as ex:
        futs = [ex.submit(check_one, args.base_url, f, lbl, args.timeout) for f, lbl in todo]
        for fut in cf.as_completed(futs):
            r = fut.result()
            results.append(r)
            mark = "OK  " if r["ok"] else "GAGAL"
            detail = "" if r["ok"] else " — " + "; ".join(r.get("problems", [r.get("error", "")]))
            print(f"[{mark}] {r['file']}  ({r['label']}){detail}")

    results.sort(key=lambda r: r["file"])
    ok = sum(1 for r in results if r["ok"])
    print(f"\nHASIL: {ok}/{len(results)} OK")
    if args.json:
        with open(args.json, "w", encoding="utf-8") as f:
            json.dump({"base_url": args.base_url, "ok": ok, "total": len(results),
                       "results": results}, f, ensure_ascii=False, indent=2)
        print(f"Detail tersimpan: {args.json}")
    return 0 if ok == len(results) else 1


if __name__ == "__main__":
    sys.exit(main())
