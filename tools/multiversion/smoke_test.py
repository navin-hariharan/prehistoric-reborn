#!/usr/bin/env python3
"""Dedicated-server smoke test of a built Prehistoric Reborn jar: installs the loader's server, starts it headless on a
flat world with the jar (and Fabric API on Fabric), then through the console:

  * places every block of the mod (eggs, lab machines - block entities tick) and drops every item of the mod,
  * summons every entity of the mod (the 125 animals, their projectiles) - in rows on land, the swimmers in a pool,
  * lets the world run, checks which animals are still there, kills them all (death code, loot tables),
  * /reload (every recipe, loot table, advancement and tag parsed again), saves and stops.
With Jade installed too (from Modrinth; --no-optional: without), so the mod's Jade plugin loads.

It fails if the server does not start or stop, if any of the mod's ids is unknown to the game, or if the log has
errors / exceptions (mixin failures, registry errors, data that failed to load...) - see ERROR_PATTERNS / IGNORED.

    smoke_test.py --jar build/release/prehistoricreborn-3.0.0-dev+mc1.20.1-forge.jar --loader forge --group 1.20.1
    smoke_test.py --jar ... --loader fabric --group 1.21.1 --keep          (keep the server folder for a look)
    smoke_test.py --manifest build/release/manifest.json                    (every jar ./build.sh made)

Loader versions come from versions/<group>/gradle.properties (forge_version, neo_version, fabric_loader_version,
fabric_api_version), the Minecraft version from minecraft_version there. Servers are cached in --cache
(default ~/.cache/prehistoricreborn-smoke); each run gets a fresh world. Needs a Java the server version runs on
(--java; default: the version's Java - java on the PATH if it is that one, else a Temurin JDK downloaded once).
"""
from __future__ import annotations

import argparse
import json
import os
import queue
import re
import shutil
import subprocess
import sys
import threading
import time
import urllib.request
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
MOD_ID = "prehistoricreborn"
UA = {"User-Agent": "prehistoricreborn-smoke-test/1.0"}

# a log line is a problem if it matches one of these ...
ERROR_PATTERNS = [
    r"/(ERROR|FATAL)\]",
    r"\bException\b",
    r"^\s+at [\w$.]+\(",
    r"Caused by:",
    r"Mixin apply (for|failed)|InvalidMixinException|MixinTransformerError|InjectionError",
    r"Failed to (load|parse|register)|Couldn't (load|parse)|Parsing error",
    r"Unknown (entity|block|item|registry)",
    r"Missing (registry|data pack registry)",
]
# ... unless it matches one of these (known, harmless, not the mod's) - keep this list short and explained
IGNORED = [
    r"Ambiguity between arguments",                              # vanilla command tree warning
    r"Failed to load (keystore|properties)",                     # vanilla / launcher noise
    r"(?i)telemetry",
    r"Can't keep up! Is the server overloaded",                  # a slow test machine
    r"Unable to resolve the ServiceLoader",                     # (no)
    r"Couldn't load server icon",
    r"Failed to load .*options\.txt",
    r"Disconnecting VANILLA connection",
    r"No data fixer registered for",                             # 1.20.1-: every modded entity type (EntityType.Builder#build)
    r"An exception occurred processing Appender DebugFile",      # NeoForge 26.3: log4j's debug.log appender trips over netty's kqueue probe (Linux)
    r"Failed to request yggdrasil public key|AuthenticationUnavailableException|UnknownHostException",  # offline test machine
]


# ------------------------------------------------------------------------------------------------ helpers
def props(group: str) -> dict:
    p = {}
    for line in (ROOT / "versions" / group / "gradle.properties").read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if line and not line.startswith("#") and "=" in line:
            k, v = line.split("=", 1)
            p[k.strip()] = v.strip()
    return p


def download(url: str, dest: Path) -> Path:
    if dest.exists() and dest.stat().st_size > 0:
        return dest
    dest.parent.mkdir(parents=True, exist_ok=True)
    print(f"  downloading {url}")
    req = urllib.request.Request(url, headers=UA)
    with urllib.request.urlopen(req, timeout=300) as r, open(str(dest) + ".part", "wb") as f:
        shutil.copyfileobj(r, f)
    os.replace(str(dest) + ".part", dest)
    return dest


def get_json(url: str):
    with urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=60) as r:
        return json.load(r)


def mod_ids(jar: Path) -> dict:
    """The mod's entity, block and item ids, read from the jar's resources (version-independent)."""
    with zipfile.ZipFile(jar) as z:
        names = z.namelist()
        lang = json.loads(z.read(f"assets/{MOD_ID}/lang/en_us.json").decode("utf-8"))
    entities = sorted({k.split(".")[2] for k in lang if k.startswith(f"entity.{MOD_ID}.") and k.count(".") == 2})
    blocks = sorted({Path(n).stem for n in names if n.startswith(f"assets/{MOD_ID}/blockstates/") and n.endswith(".json")})
    items = sorted({Path(n).stem for n in names if n.startswith(f"assets/{MOD_ID}/models/item/") and n.endswith(".json")})
    marine = set()
    return {"entities": entities, "blocks": blocks, "items": items, "marine": marine}


def java_major(java: str) -> int:
    out = subprocess.run([java, "-version"], capture_output=True, text=True).stderr
    m = re.search(r'version "(\d+)', out)
    return int(m.group(1)) if m else 0


def find_java(want: int, given: str | None, cache: Path, temurin: bool = False) -> str:
    """A Java <want> (what the Minecraft version ships with): --java, the PATH's java if it is that version, or a
    Temurin JDK downloaded into the cache (Adoptium API). temurin: always the downloaded one - Forge's installer
    checks the hashes of the jars it writes, and a JDK built with another zlib (some Linux distributions') writes
    other bytes ("Processor failed, invalid outputs")."""
    if given:
        return given
    for var in (f"JAVA_HOME_{want}_X64", f"JAVA_HOME_{want}_ARM64", f"JAVA_{want}_HOME"):   # (setup-java on a GitHub runner)
        home = os.environ.get(var)
        if home and Path(home, "bin", "java").exists():
            return str(Path(home, "bin", "java"))
    if not temurin and shutil.which("java") and java_major("java") == want:
        return "java"
    home = cache / f"jdk-{want}"
    exe = next(iter(home.glob("*/bin/java")), None) if home.exists() else None
    if exe is None:
        url = f"https://api.adoptium.net/v3/binary/latest/{want}/ga/linux/x64/jdk/hotspot/normal/eclipse"
        tgz = download(url, cache / f"jdk-{want}.tar.gz")
        home.mkdir(parents=True, exist_ok=True)
        subprocess.run(["tar", "-xzf", str(tgz), "-C", str(home)], check=True)
        exe = next(home.glob("*/bin/java"))
    return str(exe)


def optional_mods(loader: str, mc: str, cache: Path) -> list[Path]:
    """Jade (an optional integration of the mod) for the loader and Minecraft version, from Modrinth: its plugin's
    server-side data providers register on the server too. (JEI only runs its plugins on the client - and its newest
    builds need more mods - so it is left out.)"""
    out = []
    for project in ("jade",):
        url = (f"https://api.modrinth.com/v2/project/{project}/version?game_versions=%5B%22{mc}%22%5D"
               f"&loaders=%5B%22{loader}%22%5D")
        try:
            versions = get_json(url)
        except Exception as e:                                   # (network): the test goes on without them
            print(f"  ({project}: not available: {e})")
            continue
        if not versions:
            print(f"  ({project}: no version for {loader} {mc})")
            continue
        f = next((f for f in versions[0]["files"] if f.get("primary")), versions[0]["files"][0])
        out.append(download(f["url"], cache / "optional" / f["filename"]))
    return out


# The modpack test (--modpack): the mods most packs ship that work on the same game code as this mod - the entity
# lookups its multipart animals hook into, entity ticking, AI and pathfinding, collision, chunk and network code. Each
# one that exists for the loader and Minecraft version is installed with its required dependencies (from Modrinth).
MODPACK = ("lithium", "canary", "modernfix", "ferrite-core", "krypton")


def _modrinth_file(project: str, loader: str, mc: str, cache: Path) -> tuple[Path, dict] | None:
    url = (f"https://api.modrinth.com/v2/project/{project}/version?game_versions=%5B%22{mc}%22%5D"
           f"&loaders=%5B%22{loader}%22%5D")
    try:
        versions = get_json(url)
    except Exception as e:                                       # (network): the test goes on without it
        print(f"  ({project}: not available: {e})")
        return None
    if not versions:
        return None
    v = next((v for v in versions if v.get("version_type") == "release"), versions[0])
    f = next((f for f in v["files"] if f.get("primary")), v["files"][0])
    return download(f["url"], cache / "modpack" / f["filename"]), v


def modpack_mods(loader: str, mc: str, cache: Path) -> list[Path]:
    """MODPACK's mods for the loader and Minecraft version, and the mods they require (Fabric API is there anyway)."""
    out: dict[str, Path] = {}
    todo = list(MODPACK)
    seen = set()
    while todo:
        project = todo.pop(0)
        if project in seen or project in ("fabric-api", "P7dR8mSH"):
            continue
        seen.add(project)
        got = _modrinth_file(project, loader, mc, cache)
        if got is None:
            if project in MODPACK:
                print(f"  ({project}: no {loader} {mc} version)")
            continue
        path, v = got
        out[project] = path
        todo += [d["project_id"] for d in v.get("dependencies", []) if d.get("dependency_type") == "required" and d.get("project_id")]
    return list(out.values())


# ------------------------------------------------------------------------------------------------ servers
def install_server(loader: str, mc: str, p: dict, cache: Path, java: str) -> tuple[Path, list[str]]:
    """A clean installed server (cached) -> (its folder, the command that starts it)."""
    if loader == "fabric":
        lv = p["fabric_loader_version"]
        inst = get_json("https://meta.fabricmc.net/v2/versions/installer")[0]["version"]
        d = cache / f"fabric-{mc}-{lv}"
        d.mkdir(parents=True, exist_ok=True)
        download(f"https://meta.fabricmc.net/v2/versions/loader/{mc}/{lv}/{inst}/server/jar", d / "fabric-server-launch.jar")
        return d, [java, "-Xmx2G", "-jar", "fabric-server-launch.jar", "nogui"]
    if loader == "forge":
        fv = f"{mc}-{p['forge_version']}"
        d = cache / f"forge-{fv}"
        args = d / f"libraries/net/minecraftforge/forge/{fv}/unix_args.txt"
        if not args.exists():
            inst = download(f"https://maven.minecraftforge.net/net/minecraftforge/forge/{fv}/forge-{fv}-installer.jar",
                            cache / f"forge-{fv}-installer.jar")
            d.mkdir(parents=True, exist_ok=True)
            subprocess.run([java, "-jar", str(inst), "--installServer", str(d)], cwd=d, check=True,
                           stdout=subprocess.DEVNULL)
        return d, [java, "-Xmx2G", f"@libraries/net/minecraftforge/forge/{fv}/unix_args.txt", "nogui"]
    if loader == "neoforge":
        nv = p["neo_version"]
        d = cache / f"neoforge-{nv}"
        args = d / f"libraries/net/neoforged/neoforge/{nv}/unix_args.txt"
        if not args.exists():
            inst = download(f"https://maven.neoforged.net/releases/net/neoforged/neoforge/{nv}/neoforge-{nv}-installer.jar",
                            cache / f"neoforge-{nv}-installer.jar")
            d.mkdir(parents=True, exist_ok=True)
            subprocess.run([java, "-jar", str(inst), "--install-server", str(d)], cwd=d, check=True,
                           stdout=subprocess.DEVNULL)
        return d, [java, "-Xmx2G", f"@libraries/net/neoforged/neoforge/{nv}/unix_args.txt", "nogui"]
    raise SystemExit(f"unknown loader {loader}")


class ServerDied(Exception):
    pass


class Server:
    def __init__(self, cmd: list[str], cwd: Path, log: Path):
        self.log = open(log, "w", encoding="utf-8")
        self.lines: list[str] = []
        self.q: queue.Queue = queue.Queue()
        self.p = subprocess.Popen(cmd, cwd=cwd, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                                  text=True, encoding="utf-8", errors="replace", bufsize=1)
        threading.Thread(target=self._read, daemon=True).start()

    def _read(self):
        for line in self.p.stdout:
            line = line.rstrip("\n")
            self.lines.append(line)
            self.log.write(line + "\n")
            self.log.flush()
            self.q.put(line)
        self.q.put(None)

    def send(self, command: str):
        if self.p.poll() is not None:
            raise ServerDied()
        try:
            self.p.stdin.write(command + "\n")
            self.p.stdin.flush()
        except (BrokenPipeError, OSError):
            raise ServerDied() from None

    def wait_for(self, pattern: str, timeout: float) -> str | None:
        rx = re.compile(pattern)
        end = time.time() + timeout
        while time.time() < end:
            try:
                line = self.q.get(timeout=1)
            except queue.Empty:
                if self.p.poll() is not None:
                    return None
                continue
            if line is None:
                return None
            if rx.search(line):
                return line
        return None

    def run(self, command: str, answer: str = r".", timeout: float = 30) -> str | None:
        """Sends a command and waits for a line matching `answer`."""
        self.send(command)
        return self.wait_for(answer, timeout)

    def drain(self, seconds: float):
        end = time.time() + seconds
        while time.time() < end:
            try:
                if self.q.get(timeout=0.5) is None:
                    return
            except queue.Empty:
                pass


# ------------------------------------------------------------------------------------------------ the test
def smoke(jar: Path, loader: str, group: str, java: str, cache: Path, workdir: Path, keep: bool, settle: int,
          optional: bool = True, port: int = 25565, modpack: bool = False) -> int:
    p = props(group)
    mc = p["minecraft_version"]
    java = find_java(int(p.get("java_version", "21")), java, cache, temurin=loader == "forge")
    ids = mod_ids(jar)
    print(f"smoke test {jar.name}: Minecraft {mc} {loader}; {len(ids['entities'])} entities, {len(ids['blocks'])} blocks, "
          f"{len(ids['items'])} items")
    base, cmd = install_server(loader, mc, p, cache, java)
    if workdir.exists():
        shutil.rmtree(workdir)
    # the installed server's folders (libraries, the downloaded Minecraft server...) are linked, not copied: shared
    # by every run; its files are copied; the world, logs, mods and config are this run's own
    workdir.mkdir(parents=True)
    for entry in base.iterdir():
        if entry.name in ("world", "logs", "mods", "crash-reports", "config", "eula.txt", "server.properties"):
            continue
        if entry.is_dir():
            (workdir / entry.name).symlink_to(entry.resolve(), target_is_directory=True)
        else:
            shutil.copy2(entry, workdir / entry.name)
    if loader == "fabric":
        # the Fabric launcher downloads Minecraft and its libraries next to itself on the first run: into the cache
        for d in (".fabric", "libraries", "versions"):
            (base / d).mkdir(exist_ok=True)
            if not (workdir / d).exists():
                (workdir / d).symlink_to((base / d).resolve(), target_is_directory=True)
    (workdir / "mods").mkdir()
    shutil.copy2(jar, workdir / "mods" / jar.name)
    if loader == "fabric":
        fapi = p["fabric_api_version"]
        api = download(f"https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{fapi}/fabric-api-{fapi}.jar",
                       cache / f"fabric-api-{fapi}.jar")
        shutil.copy2(api, workdir / "mods" / api.name)
    if optional:
        for m in optional_mods(loader, mc, cache):
            shutil.copy2(m, workdir / "mods" / m.name)
            print(f"  with {m.name}")
    if modpack:
        mods = modpack_mods(loader, mc, cache)
        for m in mods:
            shutil.copy2(m, workdir / "mods" / m.name)
            print(f"  modpack: {m.name}")
        if not mods:
            print("  modpack: none of its mods exist for this loader and version")
    (workdir / "eula.txt").write_text("eula=true\n")
    (workdir / "server.properties").write_text("\n".join([
        "online-mode=false", f"server-port={port}", "pause-when-empty-seconds=0", "level-type=minecraft\\:flat", "spawn-protection=0", "max-tick-time=-1",
        "view-distance=4", "simulation-distance=4",   # (not spawn-animals=false: that discards every Animal)
        "generate-structures=false", "motd=Prehistoric Reborn smoke test", "level-seed=1",
        'generator-settings={"layers"\\:[{"block"\\:"minecraft\\:bedrock","height"\\:1},{"block"\\:"minecraft\\:dirt","height"\\:2},'
        '{"block"\\:"minecraft\\:grass_block","height"\\:1}],"biome"\\:"minecraft\\:plains"}', ""]))
    log_path = workdir / "smoke.log"
    started = time.time()
    srv = Server(cmd, workdir, log_path)
    problems: list[str] = []
    try:
        if srv.wait_for(r"Done \(\d", 900) is None:
            problems.append("the server did not start (no 'Done' line)")
            return report(srv, problems, workdir, keep, started, modpack)
        print(f"  started in {time.time() - started:.0f} s")
        # flat world: grass at y=-61, standing at -60. Everything happens in force-loaded chunks around 0,0.
        for x0, z0 in ((-48, -48), (80, -48), (-48, 80), (80, 80)):          # (at most 256 chunks per command)
            srv.run(f"forceload add {x0} {z0} {x0 + 127} {z0 + 127}", r"(?i)chunk|forceload|marked|too many", 60)
        if mc_int(mc) >= 12111:                                       # 1.21.11: snake_case game rules
            srv.run("gamerule spawn_mobs false")
            srv.run("gamerule advance_time false")
        else:
            srv.run("gamerule doMobLoot true")
            srv.run("gamerule doMobSpawning false")
            srv.run("gamerule doDaylightCycle false")
        # a pool for the swimmers (and anything else that lands in it)
        srv.run("fill -40 -63 -40 -9 -61 -9 water", r"(?i)filled|changed|could not", 30)
        # blocks: a row each, every second block
        unknown = []
        for i, b in enumerate(ids["blocks"]):
            x, z = 2 * (i % 32), 200 + 2 * (i // 32)
            line = srv.run(f"setblock {x} -60 {z} {MOD_ID}:{b}", r"(?i)changed the block|could not set|unknown|incorrect|expected|not loaded", 20)
            if line is None or re.search(r"(?i)unknown|incorrect|expected|not loaded", line):
                unknown.append(f"block {b}: {line}")
        # items: dropped as item entities (a summon per item)
        count_key = "count" if mc_int(mc) >= 12005 else "Count"
        for i, it in enumerate(ids["items"]):
            x, z = 2 * (i % 32), 220 + 2 * (i // 32)
            line = srv.run(f"summon item {x} -60 {z} {{Item:{{id:\"{MOD_ID}:{it}\",{count_key}:1}}}}",
                           r"(?i)summoned|unable|unknown|invalid|error|expected|not loaded", 20)
            if line is None or not re.search(r"(?i)summoned", line):
                unknown.append(f"item {it}: {line}")
        # entities: one each, 12 blocks apart
        numbers: dict[str, str] = {}               # id -> the entity number the mod logs it with ("T.rex#1934[...")
        for i, e in enumerate(ids["entities"]):
            x, z = 12 * (i % 14), 12 * (i // 14)
            before = len(srv.lines)
            line = srv.run(f"summon {MOD_ID}:{e} {x} -60 {z}", r"(?i)summoned|unable|unknown|invalid|error|not loaded", 30)
            if line is None or not re.search(r"(?i)summoned", line):
                unknown.append(f"entity {e}: {line}")
            for l in srv.lines[before:]:
                m = re.search(r"#(\d+)\[.*SPAWNED \(COMMAND\)", l)
                if m:
                    numbers[e] = m.group(1)
        problems += unknown
        print(f"  placed {len(ids['blocks'])} blocks, dropped {len(ids['items'])} items, summoned {len(ids['entities'])} entities; "
              f"running {settle} s")
        srv.drain(settle / 2)
        # what the animals hear and react to: an explosion (the mod's explosion hook) and a lightning strike
        srv.run("summon minecraft:tnt 84 -60 60 {Fuse:20s,fuse:20s}", r"(?i)summoned|unable|error", 20)
        srv.run("summon minecraft:lightning_bolt 36 -60 36", r"(?i)summoned|unable|error", 20)
        srv.drain(settle / 2)
        missing = []
        for e in ids["entities"]:
            line = srv.run(f"execute if entity @e[type={MOD_ID}:{e}]", r"(?i)test (passed|failed)", 20)
            if line is None or "failed" in line.lower():
                missing.append(e)
        if missing:
            # the animals hunt and fight each other: a death the mod logged ("<Name>#id[...] ... DIED: ...") is fine
            died = set()
            for line in srv.lines:
                m = re.search(r"\]: [^#\[]+#(\d+)\[[^\]]*\][^\[]*? DIED: ", line)
                if m:
                    died.add(m.group(1))
            unexplained = [e for e in missing if numbers.get(e) not in died]
            print(f"  after {settle} s: {len(missing) - len(unexplained)} killed (hunted, fights)"
                  + (f"; gone without a logged death: {', '.join(unexplained)}" if unexplained else ""))
        srv.run(f"kill @e[type=!player,type=!item]", r"(?i)killed|no entity", 60)
        srv.drain(10)
        line = srv.run("reload", r"(?i)reload|error|fail", 120)
        srv.drain(10)
        srv.run("save-all flush", r"(?i)saved the game|saving", 120)
        srv.send("stop")
        srv.p.wait(timeout=300)
    except subprocess.TimeoutExpired:
        problems.append("the server did not stop within 5 minutes")
        srv.p.kill()
    except ServerDied:
        problems.append("the server stopped by itself (crashed?) during the test")
    finally:
        if srv.p.poll() is None:
            srv.p.kill()
    return report(srv, problems, workdir, keep, started, modpack)


def mc_int(v: str) -> int:
    parts = [int(x) for x in v.split(".")] + [0, 0]
    return parts[0] * 10000 + parts[1] * 100 + parts[2]


def report(srv: Server, problems: list[str], workdir: Path, keep: bool, started: float, modpack: bool = False) -> int:
    time.sleep(1)
    err = [re.compile(x) for x in ERROR_PATTERNS]
    ign = [re.compile(x) for x in IGNORED]
    bad = []
    skipping = False                       # inside the stack trace of an ignored error
    for n, line in enumerate(srv.lines, 1):
        continuation = not line.startswith("[") and line.strip() != ""
        if not continuation:
            skipping = False
        if any(r.search(line) for r in ign):
            skipping = True
            continue
        if skipping and continuation:
            continue
        if any(r.search(line) for r in err):
            bad.append(f"log:{n}: {line}")
    if modpack:
        # with other mods, only what involves this mod counts: an error block (the line and its stack trace) that
        # names it; the other mods' own errors are theirs (a crash, a failed start or stop is still a problem)
        mine = re.compile(r"(?i)prehistoricreborn|prehistoric reborn")
        blocks, cur = [], []
        for n, line in enumerate(srv.lines, 1):
            if line.startswith("[") or line.strip() == "":
                if cur:
                    blocks.append(cur)
                cur = [(n, line)] if line.startswith("[") else []
            else:
                cur.append((n, line))
        if cur:
            blocks.append(cur)
        flagged = {f"log:{n}: {line}" for n, line in ((n, l) for b in blocks if any(mine.search(l) for _, l in b) for n, l in b)}
        bad = [b for b in bad if b in flagged]
    crash = list((workdir / "crash-reports").glob("*.txt")) if (workdir / "crash-reports").exists() else []
    for c in crash:
        problems.append(f"crash report {c.name}")
    print(f"  {len(srv.lines)} log lines, {time.time() - started:.0f} s")
    for p in problems:
        print(f"  PROBLEM: {p}")
    for b in bad[:200]:
        print(f"  {b}")
    if len(bad) > 200:
        print(f"  ... {len(bad) - 200} more")
    ok = not problems and not bad
    print(f"smoke test: {'PASSED' if ok else 'FAILED'} ({len(problems)} problem(s), {len(bad)} log error line(s)); log: {workdir / 'smoke.log'}")
    if ok and not keep:
        shutil.rmtree(workdir, ignore_errors=True)
    return 0 if ok else 1


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--jar", type=Path)
    ap.add_argument("--loader", choices=["neoforge", "fabric", "forge"])
    ap.add_argument("--group", help="versions/<group> (its gradle.properties: loader versions)")
    ap.add_argument("--manifest", type=Path, help="test every jar of a release manifest (build/release/manifest.json)")
    ap.add_argument("--java", help="the java to run the server with (default: one of the Minecraft version's Java)")
    ap.add_argument("--cache", type=Path, default=Path.home() / ".cache" / "prehistoricreborn-smoke")
    ap.add_argument("--workdir", type=Path)
    ap.add_argument("--settle", type=int, default=40, help="seconds the world runs with everything in it")
    ap.add_argument("--keep", action="store_true")
    ap.add_argument("--no-optional", action="store_true", help="without Jade")
    ap.add_argument("--modpack", action="store_true",
                    help="with the mods most packs ship (MODPACK: Lithium / Canary, ModernFix, FerriteCore, Krypton); "
                         "only errors that involve this mod count")
    ap.add_argument("--port", type=int, default=25565, help="the server's port")
    ap.add_argument("--jobs", type=int, default=1,
                    help="with --manifest: test this many jars at the same time (each its own server, port and log)")
    a = ap.parse_args()
    if a.manifest and a.jobs > 1:
        return parallel(a)
    if a.manifest:
        groups = json.loads((Path(__file__).with_name("groups.json")).read_text(encoding="utf-8"))["groups"]
        failed = []
        for e in json.loads(a.manifest.read_text(encoding="utf-8")):
            group = next((g["dir"] for g in groups if g["compile"] == e["mc"] or e["mc"] in g["mc"]), e["mc"])
            jar = Path(e["file"]) if Path(e["file"]).is_absolute() else ROOT / e["file"]
            if not jar.exists():                      # a group's own manifest (versions/<group>/build/release)
                jar = a.manifest.resolve().parents[2] / e["file"]
            workdir = Path("/tmp") / f"prehistoricreborn-{'modpack' if a.modpack else 'smoke'}-{group}-{e['loader']}"
            if smoke(jar.resolve(), e["loader"], group, a.java, a.cache, workdir, a.keep, a.settle, not a.no_optional,
                     modpack=a.modpack) != 0:
                failed.append(jar.name)
        print(f"smoke tests: {'all passed' if not failed else 'FAILED: ' + ', '.join(failed)}")
        return 1 if failed else 0
    if not (a.jar and a.loader and a.group):
        ap.error("--jar, --loader and --group (or --manifest)")
    workdir = a.workdir or Path("/tmp") / f"prehistoricreborn-{'modpack' if a.modpack else 'smoke'}-{a.group}-{a.loader}"
    return smoke(a.jar.resolve(), a.loader, a.group, a.java, a.cache, workdir, a.keep, a.settle, not a.no_optional, a.port,
                 a.modpack)


def manifest_jobs(manifest: Path) -> list[tuple[Path, str, str]]:
    """(jar, loader, group) for every jar of a release manifest."""
    groups = json.loads((Path(__file__).with_name("groups.json")).read_text(encoding="utf-8"))["groups"]
    out = []
    for e in json.loads(manifest.read_text(encoding="utf-8")):
        group = next((g["dir"] for g in groups if g["compile"] == e["mc"] or e["mc"] in g["mc"]), e["mc"])
        jar = Path(e["file"]) if Path(e["file"]).is_absolute() else ROOT / e["file"]
        if not jar.exists():
            jar = manifest.resolve().parents[2] / e["file"]
        out.append((jar.resolve(), e["loader"], group))
    return out


def parallel(a) -> int:
    """--manifest --jobs N: the servers (and Java, Jade) are installed one after another first - the downloads and
    installers share the cache - then N jars are tested at once, each in its own process on its own port; each one's
    output goes to <workdir>/../smoke-<group>-<loader>.out and its summary line is printed."""
    import concurrent.futures
    jobs = manifest_jobs(a.manifest)
    if not jobs:
        print(f"smoke tests: no jars in {a.manifest}")
        return 1
    for jar, loader, group in jobs:
        p = props(group)
        java = find_java(int(p.get("java_version", "21")), a.java, a.cache, temurin=loader == "forge")
        install_server(loader, p["minecraft_version"], p, a.cache, java)
        if not a.no_optional:
            optional_mods(loader, p["minecraft_version"], a.cache)
        if a.modpack:
            modpack_mods(loader, p["minecraft_version"], a.cache)

    def run(i: int, job) -> tuple[str, int, str]:
        jar, loader, group = job
        out = Path("/tmp") / f"{'modpack' if a.modpack else 'smoke'}-{group}-{loader}.out"
        cmd = [sys.executable, str(Path(__file__).resolve()), "--jar", str(jar), "--loader", loader, "--group", group,
               "--cache", str(a.cache), "--settle", str(a.settle), "--port", str(a.port + 1 + i)]
        if a.java:
            cmd += ["--java", a.java]
        if a.keep:
            cmd.append("--keep")
        if a.no_optional:
            cmd.append("--no-optional")
        if a.modpack:
            cmd.append("--modpack")
        with open(out, "w", encoding="utf-8") as f:
            rc = subprocess.run(cmd, stdout=f, stderr=subprocess.STDOUT).returncode
        last = [l for l in out.read_text(encoding="utf-8", errors="replace").splitlines() if l.startswith("smoke test:")]
        return jar.name, rc, (last[-1] if last else f"(no result - see {out})")

    failed = []
    with concurrent.futures.ThreadPoolExecutor(max_workers=a.jobs) as ex:
        for name, rc, line in ex.map(lambda ij: run(*ij), enumerate(jobs)):
            print(f"{name}: {line}", flush=True)
            if rc != 0:
                failed.append(name)
    print(f"smoke tests: {'all passed' if not failed else 'FAILED: ' + ', '.join(failed)}")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
