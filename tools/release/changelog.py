#!/usr/bin/env python3
"""Prepare CHANGELOG.md and the release notes for a version.

    python tools/release/changelog.py 1.5.1 --out build/release-notes.md [--plain-out F] [--repo owner/name]
                                      [--manifest build/release/manifest.json] [--date 2026-12-01]

Full release (1.5.1), in order:
 1. If CHANGELOG.md already has a section for the version (`## [1.5.1]`), that section is used. A missing date is
    filled in with today's date.
 2. Otherwise, if the `## [Unreleased]` section has entries, they become the version's section (dated today) and a
    fresh empty `## [Unreleased]` is left on top.
 3. Otherwise the section is written automatically from the git commits since the previous full release tag, grouped
    by their Conventional Commit type (feat -> Added, fix -> Fixed, ...). Commits without a type go under "Changed".
 With --repo, the link references at the bottom are rewritten so every version heading links to its GitHub diff.
 CHANGELOG.md is only rewritten when something changed; the release workflow then commits it.

Alpha / beta (1.5.1-alpha.2, 1.5.1-beta.3): CHANGELOG.md is NOT changed; [Unreleased] keeps collecting until the full
release. The notes are the [Unreleased] entries (or, when it is empty, the commits since the previous tag of any
channel), marked as a test build.

The release notes (the section plus the downloads table from --manifest, the requirements and a link to the full
diff) are written to --out, with the project banner on top; --plain-out writes the same notes without it, for
CurseForge and Modrinth.
"""
import argparse
import datetime as dt
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(Path(__file__).resolve().parent))
import version as versions  # noqa: E402  (tools/release/version.py)
import publish  # noqa: E402  (tools/release/publish.py)

CHANGELOG = ROOT / "CHANGELOG.md"
HEADER = """<div align="center">

<img src="docs/branding/banner.png" alt="Prehistoric Reborn" width="100%">

</div>

# Changelog

All notable changes to Prehistoric Reborn are listed here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses [Semantic Versioning](https://semver.org/).

Write upcoming changes under **[Unreleased]**. Alpha and beta builds (`1.5.1-beta.2`) take their release notes from
it and leave it in place; a full release (`1.5.1`) moves it into that version's section. If it is empty, the release
workflow writes the notes from the commit messages instead.

"""
SECTION = re.compile(r"^## \[(?P<name>[^\]]+)\](?P<rest>[^\n]*)\n", re.M)
GROUPS = [("feat", "Added"), ("fix", "Fixed"), ("perf", "Changed"), ("refactor", "Changed"), ("revert", "Changed"),
          ("docs", "Documentation"), ("build", "Build"), ("ci", "Build"), ("chore", "Build"), ("style", "Changed"),
          ("test", "Build")]
ORDER = ["Added", "Changed", "Fixed", "Documentation", "Build"]
CONVENTIONAL = re.compile(r"^(?P<type>[a-z]+)(?:\((?P<scope>[^)]*)\))?(?P<bang>!)?:\s*(?P<desc>.+)$")


def git(*args: str) -> str:
    return subprocess.run(["git", *args], cwd=ROOT, check=True, capture_output=True, text=True).stdout.strip()


def previous_tag(version: str) -> str | None:
    """The newest release tag reachable from HEAD that comes before this version.

    For a full release that is the previous full release (v1.5.0 for 1.5.1: the notes cover all its alphas / betas);
    for an alpha / beta it is the previous tag of any channel (v1.5.1-beta.2 for 1.5.1-beta.3)."""
    try:
        tags = git("tag", "--merged", "HEAD", "--list", "v*").splitlines()
    except subprocess.CalledProcessError:
        return None
    me = versions.sort_key(version)
    full = versions.parse_full(version)["channel"] == "release"
    older = [p for p in versions.release_tags(tags)
             if versions.sort_key(p["version"]) < me and (not full or p["channel"] == "release")]
    return older[-1]["tag"] if older else None


def commits_since(tag: str | None) -> list[str]:
    rng = f"{tag}..HEAD" if tag else "HEAD"
    try:
        out = git("log", rng, "--no-merges", "--format=%s")
    except subprocess.CalledProcessError:
        return []
    keep = []
    for s in out.splitlines():
        s = s.strip()
        if not s or "[skip ci]" in s or s.startswith("chore(release)"):
            continue
        keep.append(s)
    return keep


def section_from_commits(subjects: list[str]) -> str:
    groups: dict[str, list[str]] = {}
    for s in subjects:
        m = CONVENTIONAL.match(s)
        if m:
            title = dict(GROUPS).get(m.group("type"), "Changed")
            desc = m.group("desc")
            desc = desc[0].upper() + desc[1:]
            if m.group("scope"):
                desc = f"**{m.group('scope')}:** {desc}"
            if m.group("bang"):
                desc = f"**BREAKING:** {desc}"
        else:
            title, desc = "Changed", s[0].upper() + s[1:]
        groups.setdefault(title, []).append(f"- {desc}")
    if not groups:
        return "- Maintenance release.\n"
    parts = []
    for title in ORDER + sorted(set(groups) - set(ORDER)):
        if title in groups:
            parts.append(f"### {title}\n\n" + "\n".join(groups[title]) + "\n")
    return "\n".join(parts)


def split_sections(text: str):
    """-> (preamble, [(name, heading_line, body)])"""
    ms = list(SECTION.finditer(text))
    if not ms:
        return text, []
    pre = text[: ms[0].start()]
    out = []
    for i, m in enumerate(ms):
        end = ms[i + 1].start() if i + 1 < len(ms) else len(text)
        out.append((m.group("name"), m.group(0), text[m.end(): end]))
    return pre, out


def join_sections(pre: str, sections) -> str:
    return pre + "".join(h + (b if b.endswith("\n") else b + "\n") for _, h, b in sections)


def has_entries(body: str) -> bool:
    return any(l.strip().startswith(("-", "*")) for l in body.splitlines())


REF = re.compile(r"^\[[^\]]+\]: https?://\S+\n?", re.M)


def with_links(text: str, repo: str) -> str:
    """Rewrites the link references at the bottom ([0.5.0]: https://github.com/...) so every heading is a link."""
    text = REF.sub("", text).rstrip("\n") + "\n"
    names = [n for n, _, _ in split_sections(text)[1]]
    versions = [n for n in names if n != "Unreleased"]
    base = f"https://github.com/{repo}"
    refs = []
    if "Unreleased" in names:
        refs.append(f"[Unreleased]: {base}/compare/v{versions[0]}...HEAD" if versions else f"[Unreleased]: {base}/commits/main")
    for i, v in enumerate(versions):
        older = versions[i + 1] if i + 1 < len(versions) else None
        refs.append(f"[{v}]: {base}/compare/v{older}...v{v}" if older else f"[{v}]: {base}/releases/tag/v{v}")
    return text + "\n" + "\n".join(refs) + "\n"


def prerelease_body(version: str) -> str:
    """The notes of an alpha / beta: the [Unreleased] entries, else the commits since the previous tag."""
    text = CHANGELOG.read_text(encoding="utf-8") if CHANGELOG.exists() else ""
    sections = dict((n, b) for n, _, b in split_sections(text)[1])
    body = REF.sub("", sections.get("Unreleased", ""))
    if not has_entries(body):
        body = section_from_commits(commits_since(previous_tag(version)))
    return body.strip("\n") + "\n"


def prepare(version: str, date: str, repo: str | None = None) -> tuple[str, bool]:
    """Make sure CHANGELOG.md has a dated section for the version. -> (section body, changelog changed)
    Alpha / beta versions leave CHANGELOG.md alone."""
    if versions.parse_full(version)["channel"] != "release":
        return prerelease_body(version), False
    text = CHANGELOG.read_text(encoding="utf-8") if CHANGELOG.exists() else HEADER + "## [Unreleased]\n\n"
    original = text
    pre, sections = split_sections(text)
    names = [n for n, _, _ in sections]
    heading = f"## [{version}] - {date}\n"
    if version in names:
        i = names.index(version)
        name, h, body = sections[i]
        if not re.search(r"\d{4}-\d{2}-\d{2}", h):
            sections[i] = (name, heading, body)
    elif "Unreleased" in names and has_entries(sections[names.index("Unreleased")][2]):
        i = names.index("Unreleased")
        body = sections[i][2]
        sections[i] = (version, heading, "\n" + body.strip("\n") + "\n\n")
        sections.insert(i, ("Unreleased", "## [Unreleased]\n", "\n"))
    else:
        body = "\n" + section_from_commits(commits_since(previous_tag(version))) + "\n"
        at = names.index("Unreleased") + 1 if "Unreleased" in names else 0
        sections.insert(at, (version, heading, body))
    text = join_sections(pre, sections)
    if repo:
        text = with_links(text, repo)
    body = REF.sub("", dict((n, b) for n, _, b in split_sections(text)[1])[version])
    if text != original:
        CHANGELOG.write_text(text, encoding="utf-8")
    return body.strip("\n") + "\n", text != original


def read_prop(key: str) -> str:
    m = re.search(rf"^{key}=(.*)$", (ROOT / "mod.properties").read_text(encoding="utf-8"), re.M)
    return m.group(1).strip() if m else "?"


def notes(version: str, body: str, repo: str | None, banner: bool = False, manifest: str | None = None) -> str:
    prev = previous_tag(version)
    channel = versions.parse_full(version)["channel"]
    lines = []
    if banner and repo:
        lines += [f"![Prehistoric Reborn {version}](https://raw.githubusercontent.com/{repo}/main/docs/branding/banner.png)", ""]
    if channel == "alpha":
        lines += ["> **Alpha build** - an early test version: expect bugs and back up your worlds first.", ""]
    elif channel == "beta":
        lines += ["> **Beta build** - a test version of the next release: back up your worlds first.", ""]
    lines += [body.rstrip("\n"), "", "---", ""]
    entries = publish.load_manifest(manifest) if manifest and Path(manifest).exists() else None
    if entries:
        java = sorted({e["java"] for e in entries}, key=lambda j: int(j) if j.isdigit() else 0)
        lines += ["**Downloads:** pick the jar for your Minecraft version and mod loader and put it in your `mods` "
                  "folder.", "", publish.table(entries).rstrip("\n"), "",
                  f"**Java** {' / '.join(java)}. Optional: JEI and Jade (recipes in JEI, machine and creature info "
                  "in Jade)."]
    else:
        mc = read_prop("minecraft_version")
        lines += [f"**Minecraft** {mc} · **Java** 21",
                  "", "Install: put the jar for your mod loader in your `mods` folder."]
    if repo:
        if prev:
            lines += ["", f"**Full diff:** https://github.com/{repo}/compare/{prev}...v{version}"]
        else:
            lines += ["", f"**First release.** Everything in the repository at "
                          f"[v{version}](https://github.com/{repo}/tree/v{version})."]
    return "\n".join(lines) + "\n"


if __name__ == "__main__":
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("version")
    ap.add_argument("--out", required=True, help="where to write the release notes (GitHub: with the banner on top)")
    ap.add_argument("--plain-out", help="also write the notes without the banner (for Modrinth / CurseForge)")
    ap.add_argument("--repo", help="owner/name on GitHub, for the links")
    ap.add_argument("--manifest", help="build/release/manifest.json: adds the downloads table to the notes")
    ap.add_argument("--date", default=dt.date.today().isoformat())
    a = ap.parse_args()
    try:
        versions.parse_full(a.version)
    except ValueError as e:
        ap.error(str(e))
    body, changed = prepare(a.version, a.date, a.repo)
    out = Path(a.out)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(notes(a.version, body, a.repo, banner=True, manifest=a.manifest), encoding="utf-8")
    if a.plain_out:
        Path(a.plain_out).write_text(notes(a.version, body, a.repo, manifest=a.manifest), encoding="utf-8")
    print(f"release notes -> {out}" + (" (CHANGELOG.md updated)" if changed else ""))
