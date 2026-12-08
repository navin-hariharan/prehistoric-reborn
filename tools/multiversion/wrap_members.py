#!/usr/bin/env python3
"""Porting codemod: wraps class members (a method with its annotations, or a field / statement up to its ';') whose
first line matches a regex in a //#if block, in the master sources. Then normalises the files for 1.21.1 (inactive
lines commented), so it also works for conditions that are false on the master.

    wrap_members.py --cond "MC >= 12003" --pattern "MapCodec<.*> codec\\(\\) \\{" FILE...
    wrap_members.py --cond "MC >= 12003" --pattern "= simpleCodec\\(" FILE...
    (--else-text 'TEXT' adds an //#else branch with TEXT (\\n for new lines, indented like the member; written
     commented out when inactive on the master))

A member already inside an //#if block is left alone.
"""
from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import preprocess  # noqa: E402


def _member_end(lines: list[str], start: int) -> int:
    """Index of the last line of the member starting at `start` (braces balanced, or the line ending in ';')."""
    depth = 0
    seen_brace = False
    for i in range(start, len(lines)):
        code = re.sub(r'"(?:\\.|[^"\\])*"', '""', lines[i])
        code = re.sub(r"'(?:\\.|[^'\\])*'", "''", code)
        code = code.split("//")[0]
        for ch in code:
            if ch == "{":
                depth += 1
                seen_brace = True
            elif ch == "}":
                depth -= 1
        if seen_brace and depth <= 0:
            return i
        if not seen_brace and code.rstrip().endswith(";") and depth == 0:
            return i
    raise ValueError(f"unterminated member at line {start + 1}")


def wrap(text: str, pattern: str, cond: str, else_text: str | None = None) -> tuple[str, int]:
    lines = text.split("\n")
    rx = re.compile(pattern)
    out: list[str] = []
    i = 0
    n = 0
    depth_if = 0
    while i < len(lines):
        s = lines[i].strip()
        if s.startswith("//#if"):
            depth_if += 1
        elif s.startswith("//#endif"):
            depth_if -= 1
        if depth_if == 0 and rx.search(lines[i]) and not s.startswith("//"):
            # take preceding annotation lines already written to out
            start_out = len(out)
            while start_out > 0 and out[start_out - 1].strip().startswith("@"):
                start_out -= 1
            end = _member_end(lines, i)
            indent = lines[i][: len(lines[i]) - len(lines[i].lstrip())]
            block = out[start_out:] + lines[i:end + 1]
            del out[start_out:]
            out.append(f"{indent}//#if {cond}")
            out.extend(block)
            if else_text is not None:
                out.append(f"{indent}//#else")
                out.extend(indent + l for l in else_text.split("\\n"))
            out.append(f"{indent}//#endif")
            n += 1
            i = end + 1
            continue
        out.append(lines[i])
        i += 1
    return "\n".join(out), n


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--cond", required=True)
    ap.add_argument("--pattern", required=True)
    ap.add_argument("--else-text")
    ap.add_argument("files", nargs="+", type=Path)
    a = ap.parse_args()
    total = 0
    for f in a.files:
        text = f.read_text(encoding="utf-8")
        new, n = wrap(text, a.pattern, a.cond, a.else_text)
        if n:
            loader = next((l for l in ("neoforge", "fabric", "forge") if f"/{l}/src/" in f.as_posix()), "common")
            new = preprocess.process_text(new, preprocess.make_env(preprocess.MASTER_MC, loader), str(f))
            f.write_text(new, encoding="utf-8")
            total += n
            print(f"{f}: {n}")
    print(f"wrapped {total} member(s)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
