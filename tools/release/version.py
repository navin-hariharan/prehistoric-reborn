#!/usr/bin/env python3
"""Read, set or bump the mod version.

The version lives in one place: `mod_version` in gradle.properties. This script also keeps the version badge in
README.md and docs/marketplaces.md in step with it.

    python tools/release/version.py get              -> prints e.g. 0.5.0
    python tools/release/version.py set 0.6.0
    python tools/release/version.py bump patch       -> 0.5.0 -> 0.5.1   (minor -> 0.6.0, major -> 1.0.0)

Versions follow https://semver.org: MAJOR.MINOR.PATCH, optionally with a pre-release tag such as 0.6.0-beta.1.
"""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
PROPS = ROOT / "gradle.properties"
BADGE_FILES = [ROOT / "README.md", ROOT / "docs" / "marketplaces.md"]
SEMVER = re.compile(r"^(\d+)\.(\d+)\.(\d+)(?:-([0-9A-Za-z.-]+))?$")
LINE = re.compile(r"^mod_version=(.*)$", re.M)
# shields.io static badge: .../badge/version-0.5.0-<colour>  (a "-" in the version is written "--" for shields.io)
BADGE = re.compile(r"(img\.shields\.io/badge/version-)((?:[0-9A-Za-z.]|--)+)(-[0-9a-fA-F]{6})")


def get() -> str:
    m = LINE.search(PROPS.read_text(encoding="utf-8"))
    if not m:
        sys.exit("mod_version not found in gradle.properties")
    v = m.group(1).strip()
    if not SEMVER.match(v):
        sys.exit(f"mod_version '{v}' is not a MAJOR.MINOR.PATCH version")
    return v


def set_version(v: str) -> None:
    if not SEMVER.match(v):
        sys.exit(f"'{v}' is not a MAJOR.MINOR.PATCH version")
    text = PROPS.read_text(encoding="utf-8")
    PROPS.write_text(LINE.sub(f"mod_version={v}", text, count=1), encoding="utf-8")
    for f in BADGE_FILES:
        if f.exists():
            t = f.read_text(encoding="utf-8")
            f.write_text(BADGE.sub(lambda m: m.group(1) + v.replace("-", "--") + m.group(3), t), encoding="utf-8")


def bump(part: str) -> str:
    major, minor, patch, _pre = SEMVER.match(get()).groups()
    major, minor, patch = int(major), int(minor), int(patch)
    if part == "major":
        major, minor, patch = major + 1, 0, 0
    elif part == "minor":
        minor, patch = minor + 1, 0
    elif part == "patch":
        patch += 1
    else:
        sys.exit("bump what? patch, minor or major")
    v = f"{major}.{minor}.{patch}"
    set_version(v)
    return v


if __name__ == "__main__":
    args = sys.argv[1:]
    if not args or args[0] == "get":
        print(get())
    elif args[0] == "set" and len(args) == 2:
        set_version(args[1])
        print(get())
    elif args[0] == "bump" and len(args) == 2:
        print(bump(args[1]))
    else:
        sys.exit(__doc__)
