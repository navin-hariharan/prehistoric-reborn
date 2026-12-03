#!/usr/bin/env python3
"""Prepare CHANGELOG.md and the release notes for a version.

    python tools/release/changelog.py 0.5.0 --out build/release-notes.md [--repo owner/name] [--date 2026-12-01]

What it does, in order:
 1. If CHANGELOG.md already has a section for the version (`## [0.5.0]`), that section is used. A missing date is
    filled in with today's date.
 2. Otherwise, if the `## [Unreleased]` section has entries, they become the version's section (dated today) and a
    fresh empty `## [Unreleased]` is left on top.
 3. Otherwise the section is written automatically from the git commits since the previous release tag, grouped by
    their Conventional Commit type (feat -> Added, fix -> Fixed, ...). Commits without a type go under "Changed".
With --repo, the link references at the bottom are rewritten so every version heading links to its GitHub diff.
The release notes (the version's section plus build info and a link to the full diff) are written to --out, with the
project banner on top; --plain-out writes the same notes without it, for the marketplaces.
CHANGELOG.md is only rewritten when something changed; the release workflow then commits it.
"""
import argparse
import datetime as dt
import re
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
CHANGELOG = ROOT / "CHANGELOG.md"
HEADER = """<div align="center">

<img src="docs/branding/banner.png" alt="Prehistoric Reborn" width="100%">

</div>

# Changelog

All notable changes to Prehistoric Reborn are listed here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses [Semantic Versioning](https://semver.org/).

Write upcoming changes under **[Unreleased]**. When a release is made they move into that version's section. If the
section is empty, the release workflow writes it from the commit messages instead.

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
    """The newest v* tag reachable from HEAD that isn't this version's own tag."""
    try:
        tags = git("tag", "--merged", "HEAD", "--list", "v*", "--sort=-v:refname").splitlines()
    except subprocess.CalledProcessError:
        return None
    for t in tags:
        if t != f"v{version}":
            return t
    return None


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


def prepare(version: str, date: str, repo: str | None = None) -> tuple[str, bool]:
    """Make sure CHANGELOG.md has a dated section for the version. -> (section body, changelog changed)"""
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
    m = re.search(rf"^{key}=(.*)$", (ROOT / "gradle.properties").read_text(encoding="utf-8"), re.M)
    return m.group(1).strip() if m else "?"


def notes(version: str, body: str, repo: str | None, banner: bool = False) -> str:
    prev = previous_tag(version)
    mc, neo = read_prop("minecraft_version"), read_prop("neo_version_range")
    neo_min = neo.strip("[(").split(",")[0] or "any"
    lines = []
    if banner and repo:
        lines += [f"![Prehistoric Reborn v{version}](https://raw.githubusercontent.com/{repo}/main/docs/branding/banner.png)", ""]
    lines += [body.rstrip("\n"), "", "---", "",
             f"**Minecraft** {mc} · **NeoForge** {neo_min} or newer · **Java** 21",
             "",
             f"Install: put `{read_prop('mod_id')}-{version}.jar` in your `mods` folder."]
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
    ap.add_argument("--date", default=dt.date.today().isoformat())
    a = ap.parse_args()
    body, changed = prepare(a.version, a.date, a.repo)
    out = Path(a.out)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(notes(a.version, body, a.repo, banner=True), encoding="utf-8")
    if a.plain_out:
        Path(a.plain_out).write_text(notes(a.version, body, a.repo), encoding="utf-8")
    print(f"release notes -> {out}" + (" (CHANGELOG.md updated)" if changed else ""))
