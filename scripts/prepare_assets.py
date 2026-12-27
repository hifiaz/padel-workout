#!/usr/bin/env python3
"""Unduh catalog.json TalktoFit + subset klip padel ke assets Android & iOS.

Pemakaian:
  python3 scripts/prepare_assets.py [--all]

Sumber: repo GitHub cihataykas/talktofit-3d-exercises (raw).
- data/catalog.json        : katalog lengkap 680 latihan (±1.3 MB)
- data/clips/<id>-<sex>.bin: klip 3D biner per latihan & kelamin

Default: hanya klip latihan inti 5 program padel (CURATED_IDS, ±52 latihan x 2
sex, ~20 MB). --all mengunduh semua ±246 latihan padel (~80 MB).
"""
import json
import os
import sys
import urllib.request

RAW = "https://raw.githubusercontent.com/cihataykas/talktofit-3d-exercises/main"
CATALOG = "data/catalog.json"

OUT_DIRS = [
    "androidApp/src/main/assets/data",
]

# Latihan inti yang dipakai 5 program padel (lihat PadelPrograms.kt)
CURATED_IDS = [
    "90-90-hip-switches", "adductor-groin-stretch", "band-external-rotation",
    "band-glute-bridge", "band-internal-rotation-endurance-test", "band-row",
    "band-wood-chopper", "bodyweight-alternating-lateral-lunge",
    "bodyweight-russian-twist", "bodyweight-squat-to-stand", "box-jump",
    "burpee", "cable-single-arm-neutral-grip-row", "cable-wood-chopper",
    "cossack-squat", "dumbbell-bulgarian-split-squat", "dumbbell-cossack-squat",
    "dumbbell-farmer-carry", "dumbbell-goblet-squat", "dumbbell-lateral-raise",
    "dumbbell-side-plank", "dumbbell-single-leg-calf-raise", "elbow-side-plank",
    "front-plank-on-elbows", "glute-bridge", "hip-circles", "hip-hinge-drill",
    "hollow-body-hold", "inverted-row", "jump-squats", "jumping-jack",
    "kettlebell-goblet-squat", "kettlebell-romanian-deadlift",
    "kettlebell-suitcase-carry", "kettlebell-swing", "leg-swings-front-to-back",
    "medicine-ball-throw", "open-book-rotation", "pallof-press", "pogo-hops",
    "push-up", "quadruped-thoracic-rotation", "rkc-plank",
    "single-leg-dumbbell-romanian-deadlift", "single-leg-hop",
    "single-leg-step-down", "spiderman-stretch",
    "standing-wall-shoulder-opening-stretch",
    "suspension-half-kneeling-hip-flexor-stretch", "suspension-row",
    "walking-lunge", "worlds-greatest-stretch",
]

PADEL_KEYWORDS = [
    "lateral", "rotation", "rotational", "core", "shoulder", "hip",
    "lunge", "split squat", "calf", "wrist", "forearm", "mobility",
    "sprint", "side plank", "push", "row", "squat", "hinge",
]


def is_padelish(ex: dict) -> bool:
    name = (ex.get("name") or "").lower()
    return any(k in name for k in PADEL_KEYWORDS)


def fetch(url: str) -> bytes:
    with urllib.request.urlopen(url, timeout=60) as r:
        return r.read()


def main() -> int:
    all_mode = "--all" in sys.argv
    for d in OUT_DIRS:
        os.makedirs(d, exist_ok=True)
    out = OUT_DIRS[0]

    print("Mengunduh catalog.json ...")
    blob = fetch(f"{RAW}/{CATALOG}")
    catalog = json.loads(blob)
    exercises = catalog if isinstance(catalog, list) else (catalog.get("exercises") or [])
    with open(os.path.join(out, "catalog.json"), "wb") as f:
        f.write(blob)
    print(f"  {len(exercises)} latihan -> {out}/catalog.json")

    # Subset klip biner untuk latihan padel (data/clips/<id>-<sex>.bin)
    if all_mode:
        padel = [e for e in exercises if is_padelish(e)]
    else:
        ids = set(CURATED_IDS)
        padel = [e for e in exercises if e.get("id") in ids]
    print(f"Subset padel: {len(padel)} latihan; mengunduh klip ...")
    ok = 0
    clips_dir = os.path.join(out, "clips")
    os.makedirs(clips_dir, exist_ok=True)  # AAR membaca data/clips/<id>-<sex>.bin
    for e in padel:
        eid = e.get("id")
        for sex in ("male", "female"):
            try:
                clip = fetch(f"{RAW}/data/clips/{eid}-{sex}.bin")
                with open(os.path.join(clips_dir, f"{eid}-{sex}.bin"), "wb") as f:
                    f.write(clip)
                ok += 1
            except Exception:
                pass  # klip tidak ada di repo: fallback web tetap jalan
    print(f"  {ok} klip terunduh (yang gagal → pemain web)")

    # Equipment: AAR membaca data/equipment/<prop>.bin + .json untuk setiap
    # nama di header klip (prop, pieces, rigid, stationary). Tanpa folder ini
    # ExerciseLibrary.files$player melempar FileNotFoundException dan pemain
    # jatuh ke fallback web.
    need = equipment_needed(clips_dir)
    print(f"Equipment dibutuhkan {len(need)} item (dari header klip) ...")
    eq_dir = os.path.join(out, "equipment")
    os.makedirs(eq_dir, exist_ok=True)
    eq_ok = 0
    for name in sorted(need):
        for suf in (".json", ".bin"):
            try:
                blob = fetch(f"{RAW}/data/equipment/{name}{suf}")
                with open(os.path.join(eq_dir, name + suf), "wb") as f:
                    f.write(blob)
                eq_ok += 1
            except Exception:
                pass
    print(f"  {eq_ok} file equipment terunduh ({len(need) * 2 - eq_ok} tidak ada di repo)")
    return 0


def equipment_needed(clips_dir: str) -> set:
    """Nama equipment (prop/pieces/rigid/stationary) yang disebut header klip."""
    import glob
    import struct

    dec = json.JSONDecoder()
    need = set()
    for f in sorted(glob.glob(os.path.join(clips_dir, "*.bin"))):
        b = open(f, "rb").read()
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


if __name__ == "__main__":
    sys.exit(main())
