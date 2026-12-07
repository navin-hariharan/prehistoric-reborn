#!/usr/bin/env python3
"""
Runtime cost inventory for Prehistoric Reborn (static, heuristic).

Scans the common Java sources and, for every animal (entity class) and the shared base classes / goals it uses,
lists the work that runs on a timer - every tick or every few ticks - and estimates what it costs per animal per
second. It is a map for finding the expensive things first, not a profiler: costs are in rough "work units"
(1 unit ~ one chunk-section lookup of an entity query, one block-state read, one tenth of a raycast...).

What is counted (with the enclosing method and the cadence that gates it):
  * entity queries  - getEntitiesOfClass / getEntities / getNearestEntity / getNearbyEntities / getNearestPlayer,
                      weighted by the chunk sections their box spans (the inflate(...) radius when it is a literal)
  * block reads     - getBlockState / getFluidState, multiplied by literal loop bounds around them
  * raycasts        - clip(...) / hasLineOfSight / ClipContext
  * path planning   - createPath / moveTo(x,y,z) / GroundPlanner / findPath
  * synced data     - entityData.set(...) in per-tick code (each changed value is a packet to every watcher)
  * allocations     - new Vec3 / AABB / BlockPos / ArrayList / stream() in per-tick code
  * chunk loads     - far block reads with no isLoaded / hasChunkAt guard in the method
  * leaks           - static Map / Set fields keyed by Entity / UUID that are not Weak (grow forever)
  * log formatting  - String.format / string concatenation passed to ModLog.debug in per-tick code without a guard

Cadence: a method reached from tick / aiStep / customServerAiStep / baseTick runs 20x a second; a vanilla goal's
canUse / canContinueToUse / tick run every other tick (10x) unless requiresUpdateEveryTick() returns true (20x).
A `% N` / nextInt(N) / reducedTickDelay(N) / `++counter < N) return` test before the call in the same method divides
that by N, a cooldown test by 20, a nextFloat() < p chance multiplies it by p; methods named like one-off events
(onRoar, startMigration, endFight...) count at most 0.1x a second. Heuristic: read the call site before trusting a number.

Usage:  python3 tools/qa/perf_audit.py [--top N] [--class Name] [--json out.json] [--src DIR]
"""
from __future__ import annotations

import argparse
import json
import math
import os
import re
import sys
from collections import defaultdict
from dataclasses import dataclass, field

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
SRC = os.path.join(ROOT, "versions", "1.21.1", "common", "src", "main", "java", "com", "prehistoricreborn")

TICK_ROOTS = {"tick", "aiStep", "customServerAiStep", "baseTick", "serverTick", "clientTick", "tickPart", "tickParts"}
GOAL_ROOTS = {"canUse", "canContinueToUse", "tick", "start", "stop"}
# Methods named like one-off events (a roar, the end of a fight, a migration starting...): reached from the tick, but
# only when the event happens - counted at most this often (per second).
EVENT_LIKE = re.compile(r"^(on[A-Z]|start[A-Z]|end[A-Z]|begin|stop[A-Z]|finish|call[A-Z]|alarm|panic|engage|bellow|sing$|roar|"
                        r"display|share|wake|join|leave|lay|hatch|die|kill)")
EVENT_RATE = 0.1
CONTROL = {"if", "for", "while", "switch", "catch", "synchronized", "return", "new", "else", "try", "do", "case"}

ENTITY_Q = re.compile(r"\b(getEntitiesOfClass|getEntities|getNearestEntity|getNearbyEntities|getNearestPlayer|getNearbyPlayers)\s*\(")
BLOCK_Q = re.compile(r"\b(getBlockState|getFluidState)\s*\(")
RAY_Q = re.compile(r"\b(clip\s*\(|hasLineOfSight\s*\(|new ClipContext\b)")
PATH_Q = re.compile(r"\b(createPath\s*\(|getNavigation\(\)\.moveTo\s*\(|GroundPlanner\.plan\(|findPath\s*\()")
SYNC_Q = re.compile(r"entityData\.set\s*\(")
ALLOC_Q = re.compile(r"\bnew (Vec3|AABB|BlockPos|ArrayList|HashMap|HashSet)\b|\.stream\(\)")
NUM = r"([\w.]+?)D?"
INFLATE = re.compile(r"inflate\(\s*" + NUM + r"\s*(?:,\s*" + NUM + r"\s*,\s*" + NUM + r")?\s*\)")
CONST = re.compile(r"static\s+final\s+(?:double|float|int)\s+(\w+)\s*=\s*([0-9.]+)[DFdf]?\s*;")
CONSTANTS: dict[str, float] = {}
# measured cost of one full path search relative to the default weight, by planner implementation (harness.Bench:
# GroundPlanner.plan with the boxed HashMap<Long, N> node map vs the open-addressing NodeMap, mean of three body plans)
PATH_WEIGHT = 20.0
CADENCE = re.compile(r"%\s*(\d+)L?\b|nextInt\(\s*(\d+)\s*\)\s*[!=]=\s*0|reducedTickDelay\(\s*(\d+)\s*\)")
CHANCE = re.compile(r"next(?:Float|Double)\(\)\s*<\s*([0-9.]+)")
COUNTER = re.compile(r"\+\+\s*this\.\w+\s*<\s*(\d+)\s*\)\s*return|nextInt\([^()]*\?\s*(\d+)\s*:\s*(\d+)\s*\)\s*!=\s*0")
COOLDOWN = re.compile(r"[Cc]ooldown\w*\s*>\s*0\)\s*\{|(?:--\s*this\.\w+|this\.\w+--)\s*[<>]=?\s*0|\w*(?:[Cc]ooldown|Timer|Delay)\w*\s*>\s*0\)\s*return|\w*(?:[Cc]ooldown|Timer|Delay)\w*\s*(?:<=|==)\s*0|tickCount\s*-\s*this\.\w+\s*[<>]")
FOR_BOUND = re.compile(r"for\s*\(\s*int\s+\w+\s*=\s*-?\s*(\w+)\s*;\s*\w+\s*<=?\s*([\w.]+)")
LOADED_GUARD = re.compile(r"isLoaded\(|hasChunkAt\(|hasChunk\(|isAreaLoaded\(|ChunkSafe|loadedAt\(")
STATIC_MAP = re.compile(r"static\s+(?:final\s+)?(Map|Set|HashMap|HashSet|List)<\s*(UUID|Entity|\w*Rex|Integer|Mob|LivingEntity)\b[^;]*=\s*new\s+(\w+)")
LOG_FMT = re.compile(r"ModLog\.(debug|info)\([^;]*(String\.format|\"\s*\+)")


@dataclass
class Method:
    name: str
    cls: str
    start: int
    end: int
    body: list[str]
    calls: set[str] = field(default_factory=set)


@dataclass
class Site:
    kind: str
    file: str
    line: int
    method: str
    text: str
    weight: float
    per_sec: float

    @property
    def cost(self) -> float:
        return self.weight * self.per_sec


@dataclass
class ClassInfo:
    name: str
    file: str
    extends: str | None
    methods: dict[str, list[Method]]
    goals: set[str]
    every_tick_goal: bool
    is_goal: bool
    sites: list[Site] = field(default_factory=list)
    notes: list[str] = field(default_factory=list)


def strip_comments(text: str) -> str:
    text = re.sub(r"/\*.*?\*/", lambda m: "\n" * m.group(0).count("\n"), text, flags=re.S)
    text = re.sub(r"//[^\n]*", "", text)
    text = re.sub(r'"(?:\\.|[^"\\])*"', '""', text)
    return text


def parse_file(path: str) -> list[ClassInfo]:
    raw = open(path, encoding="utf-8").read()
    text = strip_comments(raw)
    lines = text.split("\n")
    classes: list[ClassInfo] = []
    stack: list[tuple[str, object]] = []   # ("class", ClassInfo) / ("method", Method) / ("block", None)
    header = ""
    for i, line in enumerate(lines):
        for ch_i, ch in enumerate(line):
            if ch == "{":
                h = (header + " " + line[:ch_i]).strip()
                cm = re.search(r"\b(class|record|enum|interface)\s+(\w+)(?:<[^{]*?>)?(?:\([^{]*\))?\s*(?:extends\s+([\w.]+))?", h)
                cur_class = next((o for k, o in reversed(stack) if k == "class"), None)
                in_method = any(k == "method" for k, _ in stack)
                if cm and not in_method:
                    ci = ClassInfo(cm.group(2), path, (cm.group(3) or "").split(".")[-1] or None, defaultdict(list), set(),
                                   False, bool(re.search(r"extends\s+\w*Goal\b|implements\s+[\w, ]*Goal", h)))
                    classes.append(ci)
                    stack.append(("class", ci))
                elif cur_class is not None and not in_method:
                    mm = re.search(r"(\w+)\s*\([^()]*(?:\([^()]*\)[^()]*)*\)\s*(?:throws[\w.,\s]+)?$", h)
                    if mm and mm.group(1) not in CONTROL and not re.search(r"=\s*$|\bnew\s+\w+\s*\(", h):
                        m = Method(mm.group(1), cur_class.name, i, i, [])
                        cur_class.methods[m.name].append(m)
                        stack.append(("method", m))
                    else:
                        stack.append(("block", None))
                else:
                    stack.append(("block", None))
                header = ""
            elif ch == "}":
                if stack:
                    k, o = stack.pop()
                    if k == "method":
                        o.end = i
                header = ""
            elif ch == ";":
                header = ""
        if not line.strip().endswith(("{", "}", ";")):
            header += " " + line
        for k, o in stack:
            if k == "method":
                o.body.append((i + 1, line))
                break
    for ci in classes:
        for ms in ci.methods.values():
            for m in ms:
                body = "\n".join(t for _, t in m.body)
                m.calls = set(re.findall(r"\b(\w+)\s*\(", body))
        req = ci.methods.get("requiresUpdateEveryTick")
        ci.every_tick_goal = bool(req and any("return true" in t for _, t in req[0].body))
        for ms in ci.methods.values():
            for m in ms:
                for _, t in m.body:
                    for g in re.findall(r"addGoal\(\s*[^,]+,\s*new\s+(?:[\w.]+\.)?(\w+?)(?:<[^>]*>)?\s*\(", t):
                        ci.goals.add(g)
    return classes


def num(tok: str | None) -> float | None:
    if tok is None:
        return None
    try:
        return float(tok)
    except ValueError:
        return CONSTANTS.get(tok.split(".")[-1])


def box_sections(line: str) -> float:
    m = INFLATE.search(line)
    rx = num(m.group(1)) if m else None
    if rx is None:
        return 9.0                     # unknown box: assume ~ a 3x1x3 section neighbourhood
    ry = num(m.group(2)) if m.group(2) else rx
    rz = num(m.group(3)) if m.group(3) else rx
    ry = rx if ry is None else ry
    rz = rx if rz is None else rz
    sx = math.ceil((2 * rx + 2) / 16.0) + 1
    sy = math.ceil((2 * ry + 3) / 16.0) + 1
    sz = math.ceil((2 * rz + 2) / 16.0) + 1
    # (IndominusRex#viewConeBounds cuts a vision box down to its view cone's bounds: about half of it)
    return float(sx * sy * sz) * (0.5 if "viewConeBounds(" in line else 1.0)


def cadence_before(m: Method, upto_line: int) -> float:
    """How often code at this line runs relative to the method being entered (1 = every time)."""
    f = 1.0
    for ln, t in m.body:
        if ln > upto_line:
            break
        for g in CADENCE.findall(t):
            n = next((int(x) for x in g if x), 1)
            if 1 < n <= 200000:
                f = min(f, 1.0 / n)
        for g in COUNTER.findall(t):
            ns = [int(x) for x in g if x]
            if ns and min(ns) > 1:
                f = min(f, 1.0 / min(ns))
        for p in CHANCE.findall(t):
            try:
                f = min(f, max(float(p), 1e-4))
            except ValueError:
                pass
        if COOLDOWN.search(t):
            f = min(f, 1.0 / 20.0)
    return f


def loop_mult(m: Method, line_no: int) -> float:
    """Literal-bounded for loops enclosing this line (by indentation)."""
    target = next((t for ln, t in m.body if ln == line_no), "")
    indent = len(target) - len(target.lstrip())
    mult = 1.0
    for ln, t in reversed([x for x in m.body if x[0] < line_no]):
        ind = len(t) - len(t.lstrip())
        if ind < indent and t.strip().startswith("for"):
            indent = ind
            fb = FOR_BOUND.search(t)
            if fb:
                lo, hi = fb.group(1), fb.group(2)
                try:
                    n = int(hi) + (int(lo) if lo.isdigit() else 0) + 1
                except ValueError:
                    n = 6
                mult *= max(1, min(n, 64))
            elif "betweenClosed" in t:
                mult *= 27
            else:
                mult *= 4
    return mult


def reachable(ci: ClassInfo, roots: set[str]) -> dict[str, float]:
    """Methods of this class reached from the roots -> calls per second, through the call sites' cadence gates."""
    rate: dict[str, float] = {}
    for r in roots:
        if r in ci.methods:
            if ci.is_goal:
                base = 20.0 if (ci.every_tick_goal and r == "tick") else 10.0
                if r in ("start", "stop"):
                    base = 0.2
            else:
                base = 20.0
            rate[r] = base
    for _ in range(12):
        changed = False
        for n, r in list(rate.items()):
            for m in ci.methods[n]:
                for ln, t in m.body:
                    for c in re.findall(r"\b(\w+)\s*\(", t):
                        if c in ci.methods and c not in roots:
                            v = r * cadence_before(m, ln)
                            if EVENT_LIKE.match(c):
                                v = min(v, EVENT_RATE)
                            if v > rate.get(c, 0.0) * 1.0001:
                                rate[c] = v
                                changed = True
        if not changed:
            break
    return rate


def scan(src: str):
    global PATH_WEIGHT
    classes: dict[str, ClassInfo] = {}
    leaks = []
    for dp, _, fs in os.walk(src):
        for f in fs:
            if f.endswith(".java"):
                text = open(os.path.join(dp, f), encoding="utf-8").read()
                for name, value in CONST.findall(text):
                    CONSTANTS.setdefault(name, float(value))
                if f == "GroundPlanner.java":
                    PATH_WEIGHT = 20.0 if "HashMap<Long, N>" in text else 20.0 / 1.45
    for dp, _, fs in os.walk(src):
        for f in fs:
            if not f.endswith(".java"):
                continue
            p = os.path.join(dp, f)
            for ci in parse_file(p):
                classes.setdefault(ci.name, ci)
            raw = strip_comments(open(p, encoding="utf-8").read())
            for i, line in enumerate(raw.split("\n"), 1):
                sm = STATIC_MAP.search(line)
                if sm and "Weak" not in sm.group(3) and "Concurrent" not in sm.group(3):
                    leaks.append((os.path.relpath(p, src), i, line.strip()))
    for ci in classes.values():
        roots = GOAL_ROOTS if ci.is_goal else TICK_ROOTS
        rates = reachable(ci, roots)
        client_only = "/client/" in ci.file
        for name, per_sec in rates.items():
            for m in ci.methods[name]:
                guard = any(LOADED_GUARD.search(t) for _, t in m.body)
                body = m.body
                for idx, (ln, t) in enumerate(body):
                    ps = per_sec * cadence_before(m, ln)
                    ahead = " ".join(x for _, x in body[idx: idx + 3])      # (a call's box is often on the next line)
                    rel = os.path.relpath(ci.file, src)
                    if ENTITY_Q.search(t):
                        ci.sites.append(Site("entity-query", rel, ln, name, t.strip(), box_sections(ahead), ps))
                    if BLOCK_Q.search(t):
                        mult = loop_mult(m, ln)
                        ci.sites.append(Site("block-read", rel, ln, name, t.strip(), 0.05 * mult, ps))
                        if mult >= 27 and not guard and not client_only:
                            ci.notes.append(f"{rel}:{ln} {name}: block loop x{mult:.0f} without a loaded-chunk guard")
                    if RAY_Q.search(t):
                        ci.sites.append(Site("raycast", rel, ln, name, t.strip(), 3.0, ps))
                    if PATH_Q.search(t):
                        ci.sites.append(Site("path", rel, ln, name, t.strip(), PATH_WEIGHT, ps))
                    if SYNC_Q.search(t):
                        ci.sites.append(Site("synced-data", rel, ln, name, t.strip(), 0.2, ps))
                    if ALLOC_Q.search(t):
                        ci.sites.append(Site("alloc", rel, ln, name, t.strip(), 0.02, ps))
                    if LOG_FMT.search(t):
                        ci.sites.append(Site("log-format", rel, ln, name, t.strip(), 0.5, ps))
    return classes, leaks


def lineage(classes, name):
    seen = []
    while name and name in classes and name not in seen:
        seen.append(name)
        name = classes[name].extends
    return seen


def animal_costs(classes):
    """Per animal: own + base classes + the goals it (or a base) registers."""
    reg = os.path.join(SRC, "registry", "ModEntities.java")
    animals = []
    if os.path.exists(reg):
        animals = sorted(set(re.findall(r"Builder\.(?:<[\w.]+>)?of\(\s*(?:[\w]+\.)*(\w+)::new,\s*MobCategory\.(?!MISC)", open(reg).read())))
    if not animals:
        animals = sorted(n for n in classes if "IndominusRex" in lineage(classes, n))
    out = []
    for a in animals:
        if a not in classes:
            continue
        chain = lineage(classes, a)
        goals = set()
        sites = []
        for c in chain:
            goals |= classes[c].goals
            sites += classes[c].sites
        for g in sorted(goals):
            for gc in lineage(classes, g):
                sites += classes[gc].sites
        out.append((a, chain, sorted(goals), sites))
    return out


def summarize(sites):
    by = defaultdict(float)
    for s in sites:
        by[s.kind] += s.cost
    return by


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--top", type=int, default=25)
    ap.add_argument("--class", dest="cls")
    ap.add_argument("--json")
    ap.add_argument("--src", default=SRC)
    ap.add_argument("--sites", type=int, default=40, help="hottest individual call sites to list")
    ap.add_argument("--compare", help="a --json file from an earlier run (e.g. of the sources before a change): before / after")
    a = ap.parse_args()
    classes, leaks = scan(a.src)
    rows = []
    for name, chain, goals, sites in animal_costs(classes):
        by = summarize(sites)
        rows.append((sum(by.values()), name, chain, by, sites))
    rows.sort(key=lambda r: -r[0])
    if a.cls:
        rows = [r for r in rows if r[1] == a.cls]
    kinds = ["entity-query", "block-read", "raycast", "path", "synced-data", "alloc", "log-format"]
    print(f"{'animal':28} {'total':>8} " + " ".join(f"{k[:11]:>11}" for k in kinds))
    for total, name, chain, by, _ in rows[: a.top]:
        print(f"{name:28} {total:8.1f} " + " ".join(f"{by.get(k, 0.0):11.1f}" for k in kinds))
    if a.compare:
        before = json.load(open(a.compare))
        print(f"\n{'animal':28} {'before':>9} {'after':>9} {'change':>8}")
        for total, name, *_ in rows[: a.top]:
            b = before.get(name, {}).get("total")
            if b is None:
                continue
            print(f"{name:28} {b:9.1f} {total:9.1f} {100.0 * (total - b) / b if b else 0.0:7.1f}%")
    if rows:
        tot = [r[0] for r in rows]
        print(f"\n{len(rows)} animals; median {sorted(tot)[len(tot) // 2]:.1f}, mean {sum(tot) / len(tot):.1f} units/animal/s")
    # hottest call sites: per animal that runs them, and times the number of animal kinds that have them
    users = defaultdict(int)
    for _, _, _, _, sites in rows:
        for k in {(s.file, s.line, s.kind) for s in sites}:
            users[k] += 1
    seen = {}
    for c in classes.values():
        for s in c.sites:
            seen[(s.file, s.line, s.kind)] = s
    hot = sorted(seen.values(), key=lambda s: -s.cost * max(1, users[(s.file, s.line, s.kind)]))[: a.sites]
    print(f"\nHottest call sites (units/s per animal that runs them; kinds = animal species that inherit / use it):")
    for s in hot:
        u = users[(s.file, s.line, s.kind)]
        print(f"  {s.cost:8.1f} x{u:<3} {s.kind:12} {s.file}:{s.line} [{s.method} {s.per_sec:.2f}/s x{s.weight:.1f}]  {s.text[:100]}")
    notes = sorted({n for c in classes.values() for n in c.notes})
    if notes:
        print("\nBlock loops in server code with no loaded-chunk guard (check the radius):")
        for n in notes:
            print("  " + n)
    if leaks:
        print("\nStatic maps / sets keyed by entity or id that are not weak (check that entries are removed):")
        for f, ln, t in leaks:
            print(f"  {f}:{ln}  {t[:120]}")
    if a.json:
        with open(a.json, "w") as fh:
            json.dump({r[1]: {"total": r[0], **r[3]} for r in rows}, fh, indent=1, sort_keys=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())
