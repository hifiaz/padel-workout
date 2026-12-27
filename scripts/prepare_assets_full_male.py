#!/usr/bin/env python3
"""Unduh SEMUA klip 3D male (680 latihan) + equipment yang dirujuk.

Klip female tidak di-bundle (hemat ~110 MB); aplikasi mengunduhnya
on-demand saat user memilih model Wanita.

Pemakaian: python3 scripts/prepare_assets_full_male.py
"""
import concurrent.futures as cf
import glob
import json
import os
import struct
import sys
import urllib.request

RAW = "https://raw.githubusercontent.com/cihataykas/talktofit-3d-exercises/main"
OUT = "androidApp/src/main/assets/data"
CLIPS = os.path.join(OUT, "clips")
EQUIP = os.path.join(OUT, "equipment")


def fetch(url: str) -> bytes:
    with urllib.request.urlopen(url, timeout=90) as r:
        return r.read()


def get_clip(eid: str) -> bool:
    p = os.path.join(CLIPS, f"{eid}-male.bin")
    if os.path.exists(p) and os.path.getsize(p) > 1000:
        return True
    try:
        blob = fetch(f"{RAW}/data/clips/{eid}-male.bin")
    except Exception:
        return False
    with open(p, "wb") as f:
        f.write(blob)
    return True


def equipment_needed(clips_dir: str) -> set:
    dec = json.JSONDecoder()
    need = set()
    for f in sorted(glob.glob(os.path.join(clips_dir, "*.bin"))):
        b = open(f, "rb").read(200_000)
        if b[:4] != b"TTF1":
            continue
        ln = struct.unpack("<I", b[4:8])[0]
        h, _ = dec.raw_decode(b[8:8 + ln].decode("utf-8", "ignore").lstrip())
        for k in ("prop", "stationary"):
            if h.get(k):
                need.add(h[k])
        for k in ("pieces", "rigid"):
            for x in h.get(k) or []:
                # `rigid` = daftar nama string; `pieces` = [nama, x, y, z, qx, qy, qz, qw]
                # sehingga nama equipment ada di elemen pertama tiap array.
                if isinstance(x, str):
                    need.add(x)
                elif isinstance(x, list) and x and isinstance(x[0], str):
                    need.add(x[0])
    return need


def get_eq(name: str, suf: str) -> bool:
    p = os.path.join(EQUIP, name + suf)
    if os.path.exists(p):
        return True
    try:
        blob = fetch(f"{RAW}/data/equipment/{name}{suf}")
    except Exception:
        return False
    with open(p, "wb") as f:
        f.write(blob)
    return True


def main() -> int:
    os.makedirs(CLIPS, exist_ok=True)
    os.makedirs(EQUIP, exist_ok=True)
    cat = json.load(open(os.path.join(OUT, "catalog.json")))
    ex = cat if isinstance(cat, list) else cat.get("exercises", [])
    ids = [e["id"] for e in ex]
    print(f"klip male: {len(ids)} latihan")
    ok = 0
    with cf.ThreadPoolExecutor(max_workers=12) as pool:
        for r in pool.map(get_clip, ids):
            ok += bool(r)
    print(f"  {ok}/{len(ids)} klip male ada")

    need = equipment_needed(CLIPS)
    print(f"equipment dibutuhkan: {len(need)}")
    eq_ok = 0
    jobs = [(n, s) for n in sorted(need) for s in (".json", ".bin")]
    with cf.ThreadPoolExecutor(max_workers=12) as pool:
        for r in pool.map(lambda j: get_eq(*j), jobs):
            eq_ok += bool(r)
    print(f"  {eq_ok}/{len(jobs)} file equipment ada")
    total = sum(os.path.getsize(f) for f in glob.glob(CLIPS + "/*") + glob.glob(EQUIP + "/*"))
    print(f"Total: {total / 1e6:.1f} MB")
    return 0


if __name__ == "__main__":
    sys.exit(main())
