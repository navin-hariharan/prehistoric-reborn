#!/usr/bin/env python3
"""Runs tools/qa/check_sides.py on a version group's PREPROCESSED sources (what its jars are compiled from): no
client-only class reachable from server code, no loader API in the common code, valid metadata - for that Minecraft
version's code, not the master's.

    check_group.py 1.20.1            (prepares the sources first: tools/multiversion/prepare.py for each loader)
    check_group.py                   (every group that has a build, except the master - checked as it is)

It lays the group's build/preprocessed/<loader>/ trees out like versions/<mc>/ in a temporary folder (links) and points
check_sides.py at it (env PR_VROOT). The common code is the first loader's (it is the same for every loader).
"""
import json
import os
import subprocess
import sys
import tempfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]


def main(argv):
    groups = json.loads((HERE / "groups.json").read_text())["groups"]
    if not argv:
        built = [g["dir"] for g in groups if not g.get("master") and (ROOT / "versions" / g["dir"] / "build.gradle").exists()]
        rc = 0
        for g in built:
            print(f"== {g}")
            rc |= check(g, groups)
        return rc
    return check(argv[0], groups)


def check(group, groups):
    info = next(g for g in groups if g["dir"] == group)
    pre = ROOT / "versions" / group / "build" / "preprocessed"
    for loader in info["loaders"]:
        subprocess.run([sys.executable, str(HERE / "prepare.py"), group, loader], check=True, stdout=subprocess.DEVNULL)
    with tempfile.TemporaryDirectory() as t:
        v = Path(t) / group
        common = v / "common" / "src" / "main"
        common.mkdir(parents=True)
        (common / "java").symlink_to(pre / info["loaders"][0] / "common-java", target_is_directory=True)
        (common / "resources").symlink_to(pre / info["loaders"][0] / "data-overlay", target_is_directory=True)
        for loader in info["loaders"]:
            m = v / loader / "src" / "main"
            m.mkdir(parents=True)
            for name, sub in (("java", "java"), ("resources", "resources"), ("templates", "templates")):
                (m / name).symlink_to(pre / loader / sub, target_is_directory=True)
        env = dict(os.environ, PR_VROOT=str(v), PR_MC=group)
        return subprocess.run([sys.executable, str(ROOT / "tools" / "qa" / "check_sides.py")], env=env).returncode


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
