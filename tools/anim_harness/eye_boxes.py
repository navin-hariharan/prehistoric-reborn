"""Writes eyes.txt for the eye check (harness.EyeTest): every animal's eye cubes (the cubes painted "eye" in its
tools/model_generator/geometry_*.py), one line each: <ModelClass> <geometry> <part> x y z w h d (the cube in its part's
frame). Each geometry is read in its own interpreter (the shared rigs keep module state), and the model it belongs to is
the one whose eyelidL sits where the geometry puts it and that holds the same eye cubes - so a stale or mismatched
model shows up here, not as a silently skipped animal.
usage: python3 eye_boxes.py [out]   (run.sh calls it before EyeTest)"""
import glob
import json
import os
import re
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
GEN = os.path.join(HERE, "..", "model_generator")
MODELS = os.path.join(HERE, "..", "..", "versions", "1.21.1", "common", "src", "main", "java", "com", "prehistoricreborn", "client", "model")
# the geometries whose names do not start like their model's
NAMED = {"geometry": "IndominusRexModel", "geometry_giga": "GiganotosaurusModel", "geometry_vrex": "VastatosaurusRexModel",
         "geometry_trex": "TyrannosaurusRexModel"}
DUMP = r'''
import sys, os, importlib, io, contextlib, json
sys.path.insert(0, sys.argv[1]); os.chdir(sys.argv[1])
with contextlib.redirect_stdout(io.StringIO()):
    G = importlib.import_module(sys.argv[2])
eyes = [dict(part=p["name"], box=[c[k] for k in "xyzwhd"]) for p in G.PARTS for c in p["cubes"] if c["mat"] == "eye"]
lid = [p for p in G.PARTS if p["name"] == "eyelidL"]
print(json.dumps(dict(eyes=eyes, lid=lid[0]["pivot"] if lid else None)))
'''


def f(v):
    return f"{float(v):.4f}F".replace("-0.0000F", "0.0000F")


def main():
    out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, "eyes.txt")
    javas = {os.path.basename(p)[:-5]: open(p).read() for p in glob.glob(os.path.join(MODELS, "*Model.java"))}
    lines, seen = [], set()
    for path in sorted(glob.glob(os.path.join(GEN, "geometry*.py"))):
        geom = os.path.basename(path)[:-3]
        d = json.loads(subprocess.check_output([sys.executable, "-c", DUMP, GEN, geom]).decode().strip().splitlines()[-1])
        if not d["eyes"] or d["lid"] is None:
            raise SystemExit(f"{geom}: no eye cubes / no eyelidL")
        piv = ", ".join(f(v) for v in d["lid"])
        cands = []
        for cls, src in javas.items():
            m = re.search(r'm\.put\("eyelidL".*', src)
            if m and piv in m.group(0) and all("addBox(" + ", ".join(f(v) for v in e["box"]) + ")" in src for e in d["eyes"]):
                cands.append(cls)
        key = geom.replace("geometry_", "").lower()
        pick = [NAMED[geom]] if geom in NAMED else [c for c in cands if c.lower().startswith(key[:6])] or cands
        if not pick or pick[0] not in cands or pick[0] in seen:
            raise SystemExit(f"{geom}: no generated model matches its eyes / eyelids (candidates {cands})")
        seen.add(pick[0])
        lines += [f"{pick[0]} {geom} {e['part']} " + " ".join(str(v) for v in e["box"]) for e in d["eyes"]]
    open(out, "w").write("# written by eye_boxes.py: model geometry part x y z w h d (the eye cubes)\n" + "\n".join(lines) + "\n")
    print(f"eye_boxes: {len(seen)} animals, {len(lines)} eye cubes -> {os.path.relpath(out)}")


if __name__ == "__main__":
    main()
