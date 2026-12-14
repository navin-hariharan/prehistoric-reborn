#!/usr/bin/env python3
"""The water test (water_exit_test.py) on every jar of a build: every loader and Minecraft version, a few at a time.

    water_all.py --manifest build/release/manifest.json --jobs 3
    water_all.py --manifest build/release/manifest.json --loaders fabric --summary "$GITHUB_STEP_SUMMARY"

Each jar gets its own server folder (/tmp/water_exit-<group>-<loader>) and port. The servers come from the smoke test's
cache (run the smoke test first, or the first runs install them). Exit status 1 if any jar has an animal stuck in the
water (after water_exit_test.py's retry), 2 if a server did not start - the CI / release gate.
"""
from __future__ import annotations

import argparse
import json
import re
import subprocess
import sys
import time
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
NAME = re.compile(r".*\+mc(.+)-(neoforge|fabric|forge)\.jar$")


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--manifest", type=Path, default=ROOT / "build/release/manifest.json")
    ap.add_argument("--jobs", type=int, default=3, help="servers at a time")
    ap.add_argument("--loaders", default="", help="only these loaders (comma-separated)")
    ap.add_argument("--port", type=int, default=25700, help="the first server's port")
    ap.add_argument("--logs", type=Path, default=Path("."), help="where water-<group>-<loader>.log goes")
    ap.add_argument("--summary", type=Path, help="append a Markdown summary here (GitHub step summary)")
    ap.add_argument("extra", nargs="*", help="passed on to water_exit_test.py (after --)")
    a = ap.parse_args()

    runs = []
    for e in json.loads(a.manifest.read_text(encoding="utf-8")):
        jar = ROOT / e["file"]
        if not jar.exists():                                  # a group's own manifest (versions/<group>/build/release)
            jar = a.manifest.resolve().parents[2] / e["file"]
        m = NAME.match(jar.name)
        if not m:
            print(f"skipped (name): {jar.name}")
            continue
        group, loader = m.group(1), m.group(2)
        if a.loaders and loader not in a.loaders.split(","):
            continue
        runs.append((group, loader, jar))
    if not runs:
        print(f"no jars in {a.manifest}")
        return 2
    a.logs.mkdir(parents=True, exist_ok=True)

    pending = list(enumerate(runs))
    active: list[tuple[subprocess.Popen, str, Path, float]] = []
    results: dict[str, int] = {}
    while pending or active:
        while pending and len(active) < a.jobs:
            i, (group, loader, jar) = pending.pop(0)
            name = f"{group}-{loader}"
            log = a.logs / f"water-{name}.log"
            cmd = [sys.executable, str(HERE / "water_exit_test.py"), "--jar", str(jar), "--loader", loader,
                   "--group", group, "--port", str(a.port + i), "--work", f"/tmp/water_exit-{name}", *a.extra]
            print(f"start {name}", flush=True)
            active.append((subprocess.Popen(cmd, stdout=log.open("w"), stderr=subprocess.STDOUT), name, log, time.time()))
            time.sleep(5)                                      # (servers starting together slow each other down)
        for p, name, log, t0 in list(active):
            if p.poll() is not None:
                active.remove((p, name, log, t0))
                results[name] = p.returncode
                tail = [l for l in log.read_text(errors="replace").splitlines() if re.search(r"^out:|STUCK|on retry", l)]
                print(f"done  {name}: {'ok' if p.returncode == 0 else 'FAILED (%d)' % p.returncode} "
                      f"in {(time.time() - t0) / 60:.1f} min" + "".join(f"\n      {l.strip()}" for l in tail), flush=True)
        time.sleep(2)

    if a.summary:
        with a.summary.open("a") as f:
            f.write("### Water test (every land animal out of a pond, every jar)\n\n")
            for name in sorted(results):
                log = a.logs / f"water-{name}.log"
                lines = [l.strip() for l in log.read_text(errors="replace").splitlines()
                         if re.search(r"^out:|STUCK|on retry|stayed|slowest|did not start", l)]
                f.write(f"**{name}**: {'passed' if results[name] == 0 else 'FAILED'}\n\n")
                f.write("".join(f"    {l}\n" for l in lines) + "\n")
    failed = sorted(n for n, rc in results.items() if rc != 0)
    print(f"water test: {len(results) - len(failed)}/{len(results)} jars passed" + (f"; failed: {', '.join(failed)}" if failed else ""))
    if any(results[n] == 2 for n in failed):
        return 2
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
