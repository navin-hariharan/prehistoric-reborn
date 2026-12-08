#!/usr/bin/env python3
"""Turn the build's release manifest into what the release workflow publishes.

`./build.sh` writes build/release/manifest.json: one entry per jar (every loader and Minecraft version), e.g.

    [{"file": "build/release/prehistoricreborn-1.5.0-beta.3+mc1.21.2-1.21.3-neoforge.jar", "loader": "neoforge",
      "mc": "1.21.3", "java": "21", "game_versions": ["1.21.2", "1.21.3"], "display_loader": "NeoForge"}, ...]

One jar per loader per Minecraft version GROUP (versions/<group>/, tools/multiversion/groups.json): "mc" is the version
it is compiled against, "game_versions" every version it runs on (lowest first) - all of them are uploaded as its game
versions on CurseForge and Modrinth.

    python tools/release/publish.py check   --manifest M --version 1.5.0-beta.3
        every jar exists and is named prehistoricreborn-<version>+mc<lowest>[-<highest>]-<loader>.jar
    python tools/release/publish.py assets  --manifest M
        the jars for the GitHub release, one path per line
    python tools/release/publish.py matrix  --manifest M --version 1.5.0-beta.3 --channel beta [--dir dist]
        the GitHub Actions matrix ({"include": [...]}) with one CurseForge / Modrinth upload per jar
    python tools/release/publish.py table   --manifest M
        a Markdown table of the downloads (used in the release notes)
    python tools/release/publish.py run-tag --run-id 123456789 [--tags-file F]
        the release tag this workflow run already pushed, if any (the tag message says "Workflow-Run: <id>")

File paths in the manifest may be absolute or relative to the repository; --dir replaces their folder (the upload
jobs download the jars into another folder).
"""
import argparse
import json
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(Path(__file__).resolve().parent))
import version as versions  # noqa: E402  (tools/release/version.py)

DEPS = Path(__file__).resolve().parent / "dependencies.json"
LOADERS = {"neoforge": "NeoForge", "fabric": "Fabric", "forge": "Forge", "quilt": "Quilt"}
MOD_ID = "prehistoricreborn"
RUN_LINE = re.compile(r"^Workflow-Run:\s*(\d+)\s*$", re.M)


def load_manifest(path: str | Path) -> list[dict]:
    p = Path(path)
    if not p.exists():
        sys.exit(f"{p}: no release manifest. `./build.sh` writes it (every versions/<mc>/ build, then tools/release/collect.py).")
    data = json.loads(p.read_text(encoding="utf-8"))
    if isinstance(data, dict):           # tolerate {"files": [...]} / {"entries": [...]}
        data = data.get("files") or data.get("entries") or []
    if not isinstance(data, list) or not data:
        sys.exit(f"{p}: the manifest lists no jars")
    out = []
    for i, e in enumerate(data):
        for key in ("file", "loader", "mc"):
            if not e.get(key):
                sys.exit(f"{p}: entry {i} has no '{key}': {e}")
        e = dict(e)
        e["loader"] = e["loader"].lower()
        e.setdefault("java", "21")
        e["java"] = str(e["java"])
        gv = e.get("game_versions") or [e["mc"]]
        e["game_versions"] = [gv] if isinstance(gv, str) else list(gv)
        e.setdefault("display_loader", LOADERS.get(e["loader"], e["loader"].capitalize()))
        out.append(e)
    # stable order: by Minecraft version (newest first), then loader name
    def mc_key(e):
        parts = re.findall(r"\d+", e["mc"])
        return tuple(-int(x) for x in parts)
    return sorted(out, key=lambda e: (mc_key(e), e["loader"]))


def jar_path(entry: dict, folder: str | None = None) -> Path:
    f = Path(entry["file"])
    if folder:
        return Path(folder) / f.name
    return f if f.is_absolute() else ROOT / f


def mc_label(game_versions: list[str]) -> str:
    """mc1.20.1 for one Minecraft version, mc1.21.2-1.21.3 for a group (lowest-highest)."""
    gv = list(game_versions)
    return f"mc{gv[0]}" if len(gv) == 1 else f"mc{gv[0]}-{gv[-1]}"


def mc_range(game_versions: list[str]) -> str:
    """1.20.1, or 1.21.2 - 1.21.3 (for tables)."""
    gv = list(game_versions)
    return gv[0] if len(gv) == 1 else f"{gv[0]} - {gv[-1]}"


def expected_name(entry: dict, version: str) -> str:
    return f"{MOD_ID}-{version}+{mc_label(entry['game_versions'])}-{entry['loader']}.jar"


def display_name(entry: dict, version: str) -> str:
    """The file's name on CurseForge / Modrinth: 1.5.0-beta.3+mc1.21.2-1.21.3-neoforge (unique per project)."""
    return f"{version}+{mc_label(entry['game_versions'])}-{entry['loader']}"


def check(entries: list[dict], version: str, folder: str | None = None) -> list[str]:
    problems = []
    seen = set()
    claimed: dict = {}
    for e in entries:
        p = jar_path(e, folder)
        want = expected_name(e, version)
        if p.name != want:
            problems.append(f"{p.name}: expected the name {want}")
        if not p.is_file():
            problems.append(f"{p}: missing")
        key = (mc_label(e["game_versions"]), e["loader"])
        if key in seen:
            problems.append(f"two jars for Minecraft {mc_range(e['game_versions'])} / {e['loader']}")
        seen.add(key)
        overlap = [v for (lab, lo), gvs in claimed.items() if lo == e["loader"] and lab != key[0]
                   for v in gvs if v in e["game_versions"]]
        if overlap:
            problems.append(f"{p.name}: Minecraft {', '.join(overlap)} also has another {e['loader']} jar")
        claimed[key] = e["game_versions"]
        if e["loader"] not in LOADERS:
            problems.append(f"{p.name}: unknown loader '{e['loader']}'")
    return problems


def dep_strings(loader: str, entry: dict | None = None, deps_file: Path = DEPS) -> list[str]:
    """mc-publish dependency strings: id(type){curseforge:slug}{modrinth:slug}"""
    if entry and entry.get("dependencies") is not None:
        return list(entry["dependencies"])
    table = json.loads(deps_file.read_text(encoding="utf-8")) if deps_file.exists() else {}
    out = []
    for d in table.get(loader, []):
        s = f"{d['id']}({d.get('type', 'required')})"
        for platform in ("curseforge", "modrinth"):
            if d.get(platform):
                s += f"{{{platform}:{d[platform]}}}"
        out.append(s)
    return out


def dep_names(loader: str, kind: str, deps_file: Path = DEPS) -> list[str]:
    table = json.loads(deps_file.read_text(encoding="utf-8")) if deps_file.exists() else {}
    return [d.get("name", d["id"]) for d in table.get(loader, []) if d.get("type", "required") == kind]


def matrix(entries: list[dict], version: str, channel: str, folder: str | None, deps_file: Path = DEPS) -> dict:
    if channel not in versions.CHANNELS:
        sys.exit(f"unknown channel '{channel}'")
    inc = []
    for e in entries:
        name = display_name(e, version)
        inc.append({
            "name": name,                                   # CurseForge display name
            "version": name,                                # Modrinth version number (must be unique per project)
            "file": jar_path(e, folder).as_posix() if folder else Path(e["file"]).as_posix(),
            "loader": e["loader"],
            "loaders": e["loader"],
            "mc": e["mc"],
            "game_versions": "\n".join(e["game_versions"]),
            "java": e["java"],
            "version_type": channel,
            "dependencies": "\n".join(dep_strings(e["loader"], e, deps_file)),
        })
    return {"include": inc}


def table(entries: list[dict], deps_file: Path = DEPS) -> str:
    lines = ["| Minecraft | Loader | Download | Also needs |", "|:--|:--|:--|:--|"]
    for e in entries:
        need = ", ".join(dep_names(e["loader"], "required", deps_file)) or "-"
        lines.append(f"| {mc_range(e['game_versions'])} | {e['display_loader']} | `{Path(e['file']).name}` | {need} |")
    return "\n".join(lines) + "\n"


def tags_with_messages() -> dict[str, str]:
    """{tag: full tag message} for every v* tag (lightweight tags have no message)."""
    try:
        out = subprocess.run(["git", "for-each-ref", "refs/tags/v*",
                              "--format=%(refname:strip=2)%1f%(contents)%1e"],
                             cwd=ROOT, check=True, capture_output=True, text=True).stdout
    except (subprocess.CalledProcessError, FileNotFoundError):
        return {}
    res = {}
    for rec in out.split("\x1e"):
        rec = rec.strip("\n")
        if "\x1f" in rec:
            name, msg = rec.split("\x1f", 1)
            res[name.strip()] = msg
    return res


def run_tag(run_id: str, tags: dict[str, str]) -> dict | None:
    """The release tag that this workflow run pushed (any channel), or None."""
    for name, msg in sorted(tags.items()):
        m = RUN_LINE.search(msg or "")
        if m and m.group(1) == str(run_id):
            p = versions.parse_tag(name)
            if p:
                return p
    return None


def main() -> None:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("command", choices=["check", "assets", "matrix", "table", "run-tag"])
    ap.add_argument("--manifest", default=str(ROOT / "build" / "release" / "manifest.json"))
    ap.add_argument("--version")
    ap.add_argument("--channel")
    ap.add_argument("--dir", help="folder the jars are in (replaces the folder in the manifest's paths)")
    ap.add_argument("--deps", default=str(DEPS))
    ap.add_argument("--run-id")
    ap.add_argument("--tags-file", help="run-tag: read 'tag<TAB>message' lines from this file instead of git")
    a = ap.parse_args()

    if a.command == "run-tag":
        if not a.run_id:
            sys.exit("run-tag needs --run-id")
        if a.tags_file:
            tags = {}
            for line in Path(a.tags_file).read_text(encoding="utf-8").splitlines():
                if line.strip():
                    name, _, msg = line.partition("\t")
                    tags[name.strip()] = msg.replace("\\n", "\n")
        else:
            tags = tags_with_messages()
        p = run_tag(a.run_id, tags)
        print(json.dumps(p) if p else "")
        return

    entries = load_manifest(a.manifest)
    if a.command == "check":
        if not a.version:
            sys.exit("check needs --version")
        problems = check(entries, a.version, a.dir)
        for e in entries:
            print(f"  {e['display_loader']:<9} {mc_label(e['game_versions']):<16} java {e['java']:<3} {jar_path(e, a.dir).name}")
        if problems:
            for p in problems:
                print(f"::error::{p}")
            sys.exit(1)
        print(f"{len(entries)} jar(s) OK for {a.version}")
    elif a.command == "assets":
        for e in entries:
            print(jar_path(e, a.dir).as_posix())
    elif a.command == "matrix":
        if not a.version or not a.channel:
            sys.exit("matrix needs --version and --channel")
        print(json.dumps(matrix(entries, a.version, a.channel, a.dir, Path(a.deps)), separators=(",", ":")))
    elif a.command == "table":
        print(table(entries, Path(a.deps)), end="")


if __name__ == "__main__":
    main()
