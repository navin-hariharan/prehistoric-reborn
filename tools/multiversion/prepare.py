#!/usr/bin/env python3
"""Writes the sources of one version group's loader build: the master (versions/1.21.1) preprocessed for the group's
Minecraft version and the loader, plus the group's overrides, plus the converted resources.

    prepare.py <group dir> <loader>         e.g. prepare.py 1.20.1 forge

Output: versions/<group>/build/preprocessed/<loader>/
    common-java/   versions/1.21.1/common/src/main/java            (+ overrides/common/src/main/java)
    java/          versions/1.21.1/<loader>/src/main/java          (+ overrides/<loader>/src/main/java)
    resources/     versions/1.21.1/<loader>/src/main/resources     (+ overrides/<loader>/src/main/resources)
    templates/     versions/<group>/<loader>/src/main/templates if the group has its own, else the master's (+ overrides)
    data-overlay/  shared/resources + common/src/main/resources converted for the target by resources.py: the whole
                   data/ tree, pack.mcmeta and any asset file that differs (the build takes the rest of the assets
                   from the master unchanged)
The group's Gradle build runs this before compiling (task prepareSources); it only rewrites files that changed.
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
sys.path.insert(0, str(HERE))
import preprocess  # noqa: E402
import resources  # noqa: E402

MASTER = ROOT / "versions" / "1.21.1"
# the loader modules have their own copies of these (different superclasses); the common ones only let common/ compile
PER_LOADER_CLASSES = ["com/prehistoricreborn/platform/PartEntityBase.java", "com/prehistoricreborn/platform/MultipartAnimal.java"]


def group_info(group: str) -> dict:
    data = json.loads((HERE / "groups.json").read_text(encoding="utf-8"))
    for g in data["groups"]:
        if g["dir"] == group:
            return g
    sys.exit(f"prepare: no group {group!r} in tools/multiversion/groups.json")


def prepare(group: str, loader: str) -> None:
    info = group_info(group)
    if loader not in info["loaders"]:
        sys.exit(f"prepare: group {group} has no {loader} build (loaders: {', '.join(info['loaders'])})")
    mc = info["compile"]
    gdir = ROOT / "versions" / group
    ov = gdir / "overrides"
    out = gdir / "build" / "preprocessed" / loader
    renames = HERE / "renames.json"
    trees = [
        (MASTER / "common/src/main/java", out / "common-java", [ov / "common/src/main/java"], PER_LOADER_CLASSES),
        (MASTER / loader / "src/main/java", out / "java", [ov / loader / "src/main/java"], []),
        (MASTER / loader / "src/main/resources", out / "resources", [ov / loader / "src/main/resources"], []),
        (gdir / loader / "src/main/templates" if (gdir / loader / "src/main/templates").exists()
         else MASTER / loader / "src/main/templates", out / "templates", [ov / loader / "src/main/templates"], []),
    ]
    for src, dst, ovs, exclude in trees:
        r = preprocess.process_tree(src, dst, mc, loader, ovs, renames, exclude)
        print(f"  {dst.relative_to(gdir)}: {r['files']} files ({r['written']} written, {r['overrides']} overrides)")
    r = resources.convert(
        [ov / "shared/resources", ov / "common/src/main/resources", MASTER / "common/src/main/resources",
         ROOT / "shared/resources"],
        out / "data-overlay", mc, loader, info.get("pack_format"))
    print(f"  data-overlay: {r['files']} files ({r['written']} written, {r['converted']} converted)")


def main(argv: list[str]) -> int:
    if len(argv) != 2:
        print(__doc__)
        return 2
    try:
        print(f"prepare {argv[0]} {argv[1]}:")
        prepare(argv[0], argv[1])
    except preprocess.PreprocessError as e:
        print(f"preprocess: {e}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
