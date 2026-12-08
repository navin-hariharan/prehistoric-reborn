#!/usr/bin/env python3
"""Line preprocessor for the multi-version build (ReplayMod-preprocessor style).

The master source (versions/1.21.1) is ordinary, valid Minecraft 1.21.1 Java. Where another Minecraft version needs
different code, the master holds both, in comments the Java compiler ignores:

    //#if MC >= 12102
    //$$ newApiCall();
    //#elseif MC >= 12005
    //$$ middleApiCall();
    //#else
    oldApiCall();
    //#endif

For a target version this tool writes a copy in which the active branch is plain code and every inactive line is
commented out with "//$$ " (after its indentation). Running it on its own output, or for 1.21.1 on the master, changes
nothing (idempotent) - `--check` verifies that the master is in its 1.21.1 state.

Conditions (Java-like):  MC >= 12005,  MC < 260100,  LOADER == "forge",  FABRIC,  !(A || B) && C
    MC       the target Minecraft version as an integer: major*10000 + minor*100 + patch
             1.20.1 = 12001, 1.21 = 12100, 1.21.1 = 12101, 1.21.11 = 12111, 26.1 = 260100, 26.3 = 260300
    LOADER   "neoforge", "fabric", "forge", or "common" (the loader-independent common code)
    NEOFORGE, FABRIC, FORGE   booleans (LOADER == ...)

Files whose comments start with '#' (.cfg, .accesswidener, .properties, .toml, .mcmeta-less configs) use "##if",
"##elseif", "##else", "##endif" and "#$$ " instead.

Whole-file overrides: a file at <overrides>/<same relative path> replaces the master's file (it is still
preprocessed); a file named <path>.remove there removes the master's file from the output.

Renames (tools/multiversion/renames.json): simple textual replacements applied to the ACTIVE code lines of .java files
for targets below a version - e.g. ResourceLocation.fromNamespaceAndPath( -> new ResourceLocation( before 1.21. Each
rule: {"below": 12100, "find": "...", "replace": "...", "regex": false, "files": "glob (optional)", "not_files": ...};
"exclude_files" (top level): globs no rule touches (the compat helpers, which call the real APIs).

    preprocess.py --mc 1.20.1 --loader forge SRC OUT [--overrides DIR] [--renames FILE]
    preprocess.py --check SRC [SRC...]          the master must be in its 1.21.1 state (and balanced)
"""
from __future__ import annotations

import argparse
import fnmatch
import json
import os
import re
import shutil
import sys
from pathlib import Path

MASTER_MC = "1.21.1"
SLASH_EXT = {".java", ".kt", ".groovy", ".gradle", ".json5", ".js"}
HASH_EXT = {".cfg", ".accesswidener", ".properties", ".toml", ".mcfunction"}
TEXT_EXT = SLASH_EXT | HASH_EXT | {".json", ".mcmeta", ".txt", ".md", ".lang", ".vsh", ".fsh", ".glsl"}


class PreprocessError(Exception):
    pass


def mc_int(version: str) -> int:
    """'1.20.1' -> 12001, '1.21' -> 12100, '26.3' -> 260300, '26.1.2' -> 260102."""
    parts = version.strip().split(".")
    if not 1 <= len(parts) <= 3 or not all(p.isdigit() for p in parts):
        raise ValueError(f"not a Minecraft release version: {version!r}")
    major, minor, patch = (int(p) for p in parts + ["0"] * (3 - len(parts)))
    if minor > 99 or patch > 99:
        raise ValueError(f"version part over 99: {version!r}")
    return major * 10000 + minor * 100 + patch


# ------------------------------------------------------------------------------------------------ expressions
_TOKEN = re.compile(r'\s*(?:(\d+)|("[^"]*")|([A-Za-z_][A-Za-z0-9_]*)|(==|!=|>=|<=|&&|\|\||[<>!()]))')


def evaluate(expr: str, env: dict) -> bool:
    """Evaluates a condition (see the module docstring) safely, without eval()."""
    tokens = []
    pos = 0
    expr = expr.strip()
    while pos < len(expr):
        m = _TOKEN.match(expr, pos)
        if not m or m.end() == pos:
            raise PreprocessError(f"bad condition {expr!r} at {expr[pos:]!r}")
        num, string, ident, op = m.groups()
        if num is not None:
            tokens.append(("v", int(num)))
        elif string is not None:
            tokens.append(("v", string[1:-1]))
        elif ident is not None:
            if ident in ("true", "false"):
                tokens.append(("v", ident == "true"))
            elif ident not in env:
                raise PreprocessError(f"unknown name {ident!r} in condition {expr!r} (known: {', '.join(sorted(env))})")
            else:
                tokens.append(("v", env[ident]))
        else:
            tokens.append(("op", op))
        pos = m.end()
    tokens.append(("end", None))
    i = 0

    def peek():
        return tokens[i]

    def take():
        nonlocal i
        t = tokens[i]
        i += 1
        return t

    def parse_or():
        v = parse_and()
        while peek() == ("op", "||"):
            take()
            r = parse_and()
            v = bool(v) or bool(r)
        return v

    def parse_and():
        v = parse_cmp()
        while peek() == ("op", "&&"):
            take()
            r = parse_cmp()
            v = bool(v) and bool(r)
        return v

    def parse_cmp():
        a = parse_unary()
        t = peek()
        if t[0] == "op" and t[1] in ("==", "!=", ">=", "<=", "<", ">"):
            take()
            b = parse_unary()
            if t[1] in ("==", "!="):
                return (a == b) == (t[1] == "==")
            if type(a) is not int or type(b) is not int:
                raise PreprocessError(f"ordering compares non-numbers in {expr!r}")
            return {">=": a >= b, "<=": a <= b, "<": a < b, ">": a > b}[t[1]]
        return a

    def parse_unary():
        t = take()
        if t == ("op", "!"):
            return not bool(parse_unary())
        if t == ("op", "("):
            v = parse_or()
            if take() != ("op", ")"):
                raise PreprocessError(f"missing ')' in {expr!r}")
            return v
        if t[0] == "v":
            return t[1]
        raise PreprocessError(f"unexpected {t[1]!r} in condition {expr!r}")

    result = parse_or()
    if peek()[0] != "end":
        raise PreprocessError(f"trailing {peek()[1]!r} in condition {expr!r}")
    return bool(result)


def make_env(mc: str, loader: str) -> dict:
    return {"MC": mc_int(mc), "LOADER": loader, "NEOFORGE": loader == "neoforge", "FABRIC": loader == "fabric",
            "FORGE": loader == "forge"}


# ------------------------------------------------------------------------------------------------ one file
def _styles(path: str):
    ext = os.path.splitext(path)[1].lower()
    if ext in HASH_EXT:
        return "##", "#$$ "
    return "//#", "//$$ "


def process_text(text: str, env: dict, path: str = "<text>", renames: list | None = None) -> str:
    """Preprocesses one file's text for the environment. Raises PreprocessError on unbalanced or bad blocks."""
    directive, disabled = _styles(path)
    disabled_bare = disabled.rstrip()
    # each open block: [any branch taken yet, this branch active, parent active, line number]
    stack: list[list] = []
    active = True
    out = []
    lines = text.split("\n")
    for n, line in enumerate(lines, 1):
        stripped = line.lstrip()
        indent = line[: len(line) - len(stripped)]
        word, _, rest = stripped[len(directive):].partition(" ") if stripped.startswith(directive) else ("", "", "")
        word = word.strip()
        if word in ("if", "elseif", "elif", "else", "endif"):
            try:
                if word == "if":
                    cond = evaluate(rest, env)
                    stack.append([cond, cond, active, n])
                    active = active and cond
                elif word in ("elseif", "elif"):
                    if not stack:
                        raise PreprocessError("#elseif without #if")
                    blk = stack[-1]
                    cond = (not blk[0]) and evaluate(rest, env)
                    blk[0] = blk[0] or cond
                    blk[1] = cond
                    active = blk[2] and cond
                elif word == "else":
                    if not stack:
                        raise PreprocessError("#else without #if")
                    blk = stack[-1]
                    cond = not blk[0]
                    blk[0] = True
                    blk[1] = cond
                    active = blk[2] and cond
                elif word == "endif":
                    if not stack:
                        raise PreprocessError("#endif without #if")
                    blk = stack.pop()
                    active = blk[2]
            except PreprocessError as e:
                raise PreprocessError(f"{path}:{n}: {e}") from None
            out.append(line)
            continue
        if active:
            if stripped.startswith(disabled):
                line = indent + stripped[len(disabled):]
            elif stripped == disabled_bare:
                line = indent
            if renames:
                line = apply_renames(line, renames)
            out.append(line)
        else:
            if stripped == "" or stripped.startswith(disabled) or stripped == disabled_bare:
                out.append(line)
            else:
                out.append(indent + disabled + stripped)
    if stack:
        raise PreprocessError(f"{path}:{stack[-1][3]}: #if without #endif")
    return "\n".join(out)


def apply_renames(line: str, renames: list) -> str:
    for r in renames:
        if r["_re"] is not None:
            line = r["_re"].sub(r["replace"], line)
        elif r["find"] in line:
            line = line.replace(r["find"], r["replace"])
    return line


def load_renames(path: Path | None, mc: str, loader: str) -> list:
    """The rename rules that apply to the target (below > target MC, loaders matching), compiled."""
    if path is None or not path.exists():
        return []
    target = mc_int(mc)
    rules = []
    data = json.loads(path.read_text(encoding="utf-8"))
    never = data.get("exclude_files", [])
    for r in data["rules"]:
        below = r.get("below")
        below = mc_int(below) if isinstance(below, str) else below
        if below is not None and target >= below:
            continue
        at_least = r.get("from")
        at_least = mc_int(at_least) if isinstance(at_least, str) else at_least
        if at_least is not None and target < at_least:
            continue
        if "loaders" in r and loader not in r["loaders"]:
            continue
        rule = dict(r)
        rule["_re"] = re.compile(r["find"]) if r.get("regex") else None
        rule["_never"] = never
        rules.append(rule)
    return rules


def _globs(v) -> list:
    return v if isinstance(v, list) else [v]


def _rules_for(rules: list, rel: str) -> list:
    return [r for r in rules
            if ("files" not in r or any(fnmatch.fnmatch(rel, g) for g in _globs(r["files"])))
            and not any(fnmatch.fnmatch(rel, g) for g in _globs(r.get("not_files", []))
                        + ([] if r.get("everywhere") else r.get("_never", [])))]


# ------------------------------------------------------------------------------------------------ trees
def process_tree(src: Path, out: Path, mc: str, loader: str, overrides: list[Path] | None = None,
                 renames_file: Path | None = None, exclude: list[str] | None = None) -> dict:
    """Writes the preprocessed copy of src (plus overrides) to out. Unchanged files keep their mtime (incremental
    builds); files no longer produced are deleted. Returns counts."""
    env = make_env(mc, loader)
    rules = load_renames(renames_file, mc, loader)
    files: dict[str, Path] = {}
    if src.exists():
        for p in src.rglob("*"):
            if p.is_file():
                files[p.relative_to(src).as_posix()] = p
    n_over = 0
    for od in overrides or []:
        if not od.exists():
            continue
        for p in od.rglob("*"):
            if not p.is_file():
                continue
            rel = p.relative_to(od).as_posix()
            if rel.endswith(".remove"):
                files.pop(rel[: -len(".remove")], None)
            else:
                files[rel] = p
                n_over += 1
    for pat in exclude or []:
        for rel in [r for r in files if fnmatch.fnmatch(r, pat)]:
            del files[rel]
    out.mkdir(parents=True, exist_ok=True)
    written = 0
    for rel, p in files.items():
        dest = out / rel
        ext = p.suffix.lower()
        if ext in SLASH_EXT or ext in HASH_EXT:
            text = p.read_text(encoding="utf-8")
            # renames: every rule on .java files; on other files only the rules that name them ("files")
            file_rules = _rules_for(rules, rel)
            if ext != ".java":
                file_rules = [r for r in file_rules if "files" in r] or None
            new = process_text(text, env, rel, file_rules)
            data = new.encode("utf-8")
        else:
            data = p.read_bytes()
        if dest.exists() and dest.read_bytes() == data:
            continue
        dest.parent.mkdir(parents=True, exist_ok=True)
        dest.write_bytes(data)
        written += 1
    # remove stale outputs
    keep = set(files)
    for p in sorted(out.rglob("*"), reverse=True):
        rel = p.relative_to(out).as_posix()
        if p.is_file() and rel not in keep:
            p.unlink()
        elif p.is_dir() and not any(p.iterdir()):
            p.rmdir()
    return {"files": len(files), "written": written, "overrides": n_over, "renames": len(rules)}


def check_master(paths: list[Path]) -> list[str]:
    """Problems: files of the master that are unbalanced or not in their 1.21.1 state. A file in a loader module
    (a path part neoforge / fabric / forge) is checked for that loader; any other file is common code, compiled as it
    is by every 1.21.1 loader, so it is checked with LOADER "common" (FORGE, FABRIC, NEOFORGE all false)."""
    problems = []
    for root in paths:
        for p in root.rglob("*"):
            if not p.is_file() or (p.suffix.lower() not in SLASH_EXT and p.suffix.lower() not in HASH_EXT):
                continue
            text = p.read_text(encoding="utf-8", errors="replace")
            if _styles(p.name)[0] + "if" not in text:
                continue
            rel_parts = p.relative_to(root).parts if p.is_relative_to(root) else p.parts
            loader = next((l for l in ("neoforge", "fabric", "forge") if l in rel_parts or l in root.parts), "common")
            try:
                if process_text(text, make_env(MASTER_MC, loader), str(p)) != text:
                    problems.append(f"{p}: not in its {MASTER_MC} ({loader}) state")
            except PreprocessError as e:
                problems.append(str(e))
    return sorted(set(problems))


def main(argv=None) -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--mc", help="target Minecraft version, e.g. 1.20.1")
    ap.add_argument("--loader", default="common", choices=["neoforge", "fabric", "forge", "common"])
    ap.add_argument("--overrides", action="append", type=Path, default=[], help="override tree(s), later ones win")
    ap.add_argument("--renames", type=Path, default=Path(__file__).with_name("renames.json"))
    ap.add_argument("--exclude", action="append", default=[], help="glob of relative paths to leave out")
    ap.add_argument("--check", action="store_true", help="check the master tree(s) given as SRC")
    ap.add_argument("src", type=Path, nargs="+")
    ap.add_argument("--out", type=Path)
    a = ap.parse_args(argv)
    if a.check:
        problems = check_master(a.src)
        for p in problems:
            print(p)
        print(f"preprocess --check: {len(problems)} problem(s)")
        return 1 if problems else 0
    if not a.mc or not a.out or len(a.src) != 1:
        ap.error("--mc, --out and one SRC are required")
    try:
        r = process_tree(a.src[0], a.out, a.mc, a.loader, a.overrides, a.renames, a.exclude)
    except PreprocessError as e:
        print(f"preprocess: {e}", file=sys.stderr)
        return 2
    print(f"preprocess {a.src[0]} -> {a.out} (MC {a.mc}, {a.loader}): {r['files']} files, {r['written']} written, "
          f"{r['overrides']} override(s), {r['renames']} rename rule(s)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
