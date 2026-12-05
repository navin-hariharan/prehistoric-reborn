#!/usr/bin/env python3
"""Gathers the jars of every Minecraft version's build into one release folder.

Each version's build (versions/<mc>/, `./gradlew build`) writes versions/<mc>/build/release/ with its jars and a
manifest.json. This copies all of them to build/release/ at the top of the repository and writes one manifest.json
listing every jar (newest Minecraft first), with paths relative to the repository - what publish.py and the release
workflow read.

    python tools/release/collect.py [1.21.1 26.3 ...]      (default: every versions/<mc>/ that has a release folder)
"""
import json
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]


def mc_key(mc: str) -> tuple:
    """Sorts Minecraft versions: 1.21.1 < 1.21.11 < 26.1 < 26.3."""
    return tuple(int(p) if p.isdigit() else 0 for p in mc.replace("-", ".").split("."))


def collect(mcs: list[str], out: Path = ROOT / "build" / "release") -> list[dict]:
    if out.exists():
        shutil.rmtree(out)
    out.mkdir(parents=True)
    entries = []
    for mc in mcs:
        vdir = ROOT / "versions" / mc
        manifest = vdir / "build" / "release" / "manifest.json"
        if not manifest.exists():
            sys.exit(f"{manifest.relative_to(ROOT)}: missing - did versions/{mc} build? (`./gradlew build` there writes it)")
        for e in json.loads(manifest.read_text(encoding="utf-8")):
            src = Path(e["file"])
            src = src if src.is_absolute() else vdir / src
            if not src.exists():
                sys.exit(f"{src}: listed in {manifest.relative_to(ROOT)} but not there")
            shutil.copy2(src, out / src.name)
            e = dict(e)
            e["file"] = (out / src.name).relative_to(ROOT).as_posix()
            entries.append(e)
    entries.sort(key=lambda e: e["loader"])
    entries.sort(key=lambda e: mc_key(e["mc"]), reverse=True)                 # newest Minecraft first, loaders A-Z
    (out / "manifest.json").write_text(json.dumps(entries, indent=2) + "\n", encoding="utf-8")
    return entries


def main(argv: list[str]) -> None:
    mcs = argv or sorted((p.name for p in (ROOT / "versions").iterdir() if (p / "build" / "release" / "manifest.json").exists()),
                         key=mc_key)
    if not mcs:
        sys.exit("No Minecraft version has been built (versions/<mc>/build/release/manifest.json).")
    entries = collect(mcs)
    print(f"build/release: {len(entries)} jar(s) for Minecraft {', '.join(mcs)}")
    for e in entries:
        print(f"  {Path(e['file']).name}")


if __name__ == "__main__":
    main(sys.argv[1:])
