#!/usr/bin/env python3
"""Rehearse a release without GitHub, Gradle or CurseForge.

    python tools/release/dry_run.py [--channel beta] [--tags v1.5.0,v1.5.1-beta.1] [--manifest M] [--bump none]

Prints what the release workflow would do for that channel: the version (counted from the given tags, default: the
repository's tags), the git tag, the GitHub release title and its assets, the release notes, and one CurseForge /
Modrinth upload (mc-publish inputs) per jar. Without --manifest it makes fake jars for NeoForge, Fabric and Forge on
Minecraft 1.21.1 in a temporary folder, exactly as `./build.sh -Prelease_channel=... -Prelease_number=...` names
them. Nothing is written to the repository (CHANGELOG.md is read only).
"""
import argparse
import json
import shutil
import sys
import tempfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import changelog  # noqa: E402
import publish  # noqa: E402
import version as versions  # noqa: E402

FAKE = [("neoforge", "NeoForge"), ("fabric", "Fabric"), ("forge", "Forge")]


def fake_manifest(folder: Path, full: str, mc: str = "1.21.1") -> Path:
    entries = []
    for loader, display in FAKE:
        jar = folder / publish.expected_name(mc, full, loader)
        jar.write_bytes(b"PK\x05\x06" + b"\0" * 18)   # an empty zip
        entries.append({"file": str(jar), "loader": loader, "mc": mc, "java": "21", "game_versions": [mc],
                        "display_loader": display})
    m = folder / "manifest.json"
    m.write_text(json.dumps(entries, indent=2), encoding="utf-8")
    return m


def rehearse(channel: str, tags: list[str], mod_version: str, manifest: str | None = None, bump: str = "none",
             repo: str = "navin-hariharan/prehistoric-reborn", out=print) -> dict:
    nv = versions.next_version(mod_version, channel, tags, bump)
    full = nv["version"]
    tmp = Path(tempfile.mkdtemp(prefix="pr-dry-run-"))
    try:
        mpath = Path(manifest) if manifest else fake_manifest(tmp, full)
        entries = publish.load_manifest(mpath)
        problems = publish.check(entries, full)
        assets = [publish.jar_path(e).as_posix() for e in entries]
        mx = publish.matrix(entries, full, channel, "dist")
        if channel == "release":
            body = "(the [Unreleased] section of CHANGELOG.md, moved into ## [%s])" % full
        else:
            body = changelog.prerelease_body(full)
        notes = changelog.notes(full, body, repo, manifest=str(mpath))
        out(f"channel        {channel}   (mod_version {mod_version}, bump {bump})")
        out(f"version        {full}" + ("   (base moved on: " + nv["base"] + ")" if nv["base_changed"] else ""))
        out(f"git tag        {nv['tag']}" + ("   + commit 'chore(release): v%s [skip ci]'" % full
                                            if channel == "release" or bump != "none" else ""))
        out(f"GitHub release 'Prehistoric Reborn {full}'  prerelease={str(nv['prerelease']).lower()}")
        for a in assets:
            out(f"  asset        {Path(a).name}")
        out("jar check      " + ("OK" if not problems else "; ".join(problems)))
        for job in mx["include"]:
            out(f"upload         {job['name']}")
            out(f"  files={job['file']}  version-type={job['version_type']}  loaders={job['loaders']}  "
                f"game-versions={job['game_versions']!r}  java={job['java']}")
            out("  dependencies=" + " | ".join(job["dependencies"].splitlines()))
        out("--- release notes (CurseForge / Modrinth) ---")
        out(notes)
        return {"version": nv, "assets": assets, "matrix": mx, "notes": notes, "problems": problems}
    finally:
        shutil.rmtree(tmp, ignore_errors=True)


if __name__ == "__main__":
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--channel", default="beta", choices=versions.CHANNELS)
    ap.add_argument("--tags", help="comma-separated fake tags (default: the repository's git tags)")
    ap.add_argument("--mod-version", default=None)
    ap.add_argument("--manifest")
    ap.add_argument("--bump", default="none", choices=["none", "patch", "minor", "major"])
    a = ap.parse_args()
    tags = [t for t in a.tags.split(",") if t] if a.tags is not None else versions.git_tags()
    r = rehearse(a.channel, tags, a.mod_version or versions.get(), a.manifest, a.bump)
    sys.exit(1 if r["problems"] else 0)
