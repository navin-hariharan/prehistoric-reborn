#!/usr/bin/env python3
"""Do the land animals get out of the water? A dedicated server (the smoke test's) with a built jar, on a flat world:

  * one pool per species, its banks one block above the water (the edge of a river, a pond): 3 deep in the middle
    and a 1-deep shelf along the banks, so an animal meets the lip both swimming and wading;
  * each land animal goes in the middle of its own pool (``--mode idle``: nothing to do but get out), or hungry with
    a pig on the bank to go for (``--mode chase``: the carnivores; the others just get out);
  * an animal is STUCK when it makes no progress (moves less than PROGRESS blocks) for --stall seconds once --seconds
    have passed, or is still in the water after --seconds + --grace (a giant still on its way out after --seconds is
    given the grace while it keeps moving: SLOW, not stuck);
  * every stuck animal is tried once more (--retries): it fails only if it is stuck again (a one-off is reported).
    Exit status 1 if any animal failed - the CI gate.

    water_exit_test.py --jar versions/1.21.1/fabric/build/libs/prehistoricreborn-...-fabric.jar --loader fabric --group 1.21.1
    water_exit_test.py ... --only indoraptor,velociraptor --mode chase --seconds 90

Fliers, the sea animals and the river animals that live in the water (and may stay there) are skipped (SKIP / STAYS).
"""
from __future__ import annotations

import argparse
import re
import shutil
import sys
import time
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "multiversion"))
import smoke_test as st  # noqa: E402

# not land animals: projectiles, fliers, the sea
SKIP = {"venom_spit", "scorpios_quill", "dunkleosteus", "ichthyosaurus", "liopleurodon", "livyatan", "mosasaurus",
        "plesiosaurus", "kairuku", "cearadactylus", "dimorphodon", "ludodactylus", "moganopterus", "pteranodon",
        "pterodactylus", "quetzalcoatlus", "tropeognathus", "zhenyuanopterus"}
# at home in the water: they may stay in it (reported, not failed)
STAYS = {"deinosuchus", "nothosaurus", "beelzebufo", "spinosaurus"}

POOL = 12        # water, POOL x POOL; the bank all round
PROGRESS = 0.75  # blocks: moving this far from where it last made progress counts as progress
SPACING = 64
GROUND = -60     # the flat world's grass top is y=-60; the bank is raised to y=-59, the water's surface ~-60.1


def pools(n: int):
    """The pool slots: one row, far enough apart that the animals hardly hear one another."""
    for i in range(n):
        yield i, 40 + SPACING * i, 40


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--jar", required=True, type=Path)
    ap.add_argument("--loader", required=True)
    ap.add_argument("--group", required=True)
    ap.add_argument("--mode", choices=("idle", "chase"), default="idle")
    ap.add_argument("--only", default="")
    ap.add_argument("--seconds", type=int, default=60, help="the time every animal gets to leave the water")
    ap.add_argument("--grace", type=int, default=60, help="extra seconds for an animal still making progress (giants)")
    ap.add_argument("--stall", type=int, default=20, help="seconds without progress (after --seconds) = stuck")
    ap.add_argument("--retries", type=int, default=1, help="a stuck animal is tried again this many times")
    ap.add_argument("--batch", type=int, default=8, help="animals in the water at a time")
    ap.add_argument("--repeat", type=int, default=1, help="each animal this many times (in later batches)")
    ap.add_argument("--trace", action="store_true", help="print each animal's position, motion and state every 2 s")
    ap.add_argument("--config", type=Path, help="a prehistoricreborn-common.toml to start with (e.g. verbose logging on)")
    ap.add_argument("--port", type=int, default=25565)
    ap.add_argument("--java")
    ap.add_argument("--cache", type=Path, default=Path.home() / ".cache/prehistoricreborn-smoke")
    ap.add_argument("--work", type=Path, default=None, help="the server folder (default /tmp/water_exit-<group>)")
    a = ap.parse_args()

    p = st.props(a.group)
    mc = p["minecraft_version"]
    java = st.find_java(int(p.get("java_version", "21")), a.java, a.cache, temurin=a.loader == "forge")
    ids = st.mod_ids(a.jar)
    species = [e for e in ids["entities"] if e not in SKIP]
    if a.only:
        species = [e for e in species if e in a.only.split(",")]
    species = species * a.repeat
    base, cmd = st.install_server(a.loader, mc, p, a.cache, java)
    w = a.work or Path(f"/tmp/water_exit-{a.group}")
    if w.exists():
        shutil.rmtree(w)
    w.mkdir(parents=True)
    for entry in base.iterdir():
        if entry.name in ("world", "logs", "mods", "crash-reports", "config", "eula.txt", "server.properties"):
            continue
        (w / entry.name).symlink_to(entry.resolve(), target_is_directory=entry.is_dir()) if entry.is_dir() \
            else shutil.copy2(entry, w / entry.name)
    if a.loader == "fabric":
        for d in (".fabric", "libraries", "versions"):
            (base / d).mkdir(exist_ok=True)
            if not (w / d).exists():
                (w / d).symlink_to((base / d).resolve(), target_is_directory=True)
    (w / "mods").mkdir()
    shutil.copy2(a.jar, w / "mods" / a.jar.name)
    if a.loader == "fabric":
        fapi = p["fabric_api_version"]
        api = st.download(f"https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{fapi}/fabric-api-{fapi}.jar",
                          a.cache / f"fabric-api-{fapi}.jar")
        shutil.copy2(api, w / "mods" / api.name)
    if a.config:
        (w / "config").mkdir()
        shutil.copy2(a.config, w / "config" / a.config.name)
    (w / "eula.txt").write_text("eula=true\n")
    (w / "server.properties").write_text("\n".join([
        "online-mode=false", f"server-port={a.port}", "pause-when-empty-seconds=0", "level-type=minecraft\\:flat", "spawn-protection=0", "max-tick-time=-1",
        "view-distance=4", "simulation-distance=10", "generate-structures=false", "level-seed=1",
        'generator-settings={"layers"\\:[{"block"\\:"minecraft\\:bedrock","height"\\:1},{"block"\\:"minecraft\\:dirt","height"\\:2},'
        '{"block"\\:"minecraft\\:grass_block","height"\\:1}],"biome"\\:"minecraft\\:plains"}', ""]))
    srv = st.Server(cmd, w, w / "water.log")
    try:
        if srv.wait_for(r"Done \(\d", 900) is None:
            print("server did not start")
            return 2
        n = len(species)
        slots = min(a.batch, n)
        x1 = 40 + SPACING * slots
        for x0 in range(0, x1, 128):
            srv.run(f"forceload add {x0} 16 {min(x0 + 127, x1)} 64", r"(?i)chunk|forceload|marked", 60)
        if st.mc_int(mc) >= 12111:
            srv.run("gamerule spawn_mobs false"); srv.run("gamerule advance_time false")
        else:
            srv.run("gamerule doMobSpawning false"); srv.run("gamerule doDaylightCycle false")
        srv.run("time set day")
        h = POOL // 2
        for i, x, z in pools(slots):
            srv.run(f"fill {x - h - 4} {GROUND} {z - h - 4} {x + h + 4} {GROUND} {z + h + 4} grass_block", r"(?i)filled|changed|no blocks", 30)
            srv.run(f"fill {x - h} -63 {z - h} {x + h - 1} {GROUND} {z + h - 1} water", r"(?i)filled|changed|no blocks", 30)
            srv.run(f"fill {x - h} {GROUND} {z - h} {x + h - 1} {GROUND} {z + h - 1} air", r"(?i)filled|changed|no blocks", 30)
            # the 1-deep shelf along the banks (dirt bottom at -62, water at -61 only)
            for (ax, az, bx, bz) in ((x - h, z - h, x + h - 1, z - h + 1), (x - h, z + h - 2, x + h - 1, z + h - 1),
                                     (x - h, z - h, x - h + 1, z + h - 1), (x + h - 2, z - h, x + h - 1, z + h - 1)):
                srv.run(f"fill {ax} -63 {az} {bx} -62 {bz} dirt", r"(?i)filled|changed|no blocks", 30)
        srv.drain(3)

        def where(e, x, z):
            line = srv.run(f"data get entity @e[type={st.MOD_ID}:{e},limit=1,sort=nearest,x={x},y=-60,z={z}] Pos",
                           r"(?i)entity data|No entity was found|found no", 20)
            m = re.search(r"\[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]", line or "")
            return tuple(map(float, m.groups())) if m else None

        def run_batches(todo: list[str], tag: str):
            """Each animal in its own pool, a batch at a time: {key: seconds out | None (in the water at the end)},
            {key: last position}, {key: why it is stuck}."""
            first_out: dict[str, float] = {}
            last: dict[str, tuple] = {}
            stuck_why: dict[str, str] = {}
            for b0 in range(0, len(todo), slots):
                batch = todo[b0:b0 + slots]
                keys = [f"{e}#{tag}{b0 + i}" for i, e in enumerate(batch)]
                srv.run(f"kill @e[type=!player]", r".", 10)
                srv.drain(1)
                for i, x, z in pools(len(batch)):
                    nbt = "{Hunger:9000,PersistenceRequired:1b}" if a.mode == "chase" else "{PersistenceRequired:1b}"
                    srv.run(f"summon {st.MOD_ID}:{batch[i]} {x} -61.5 {z} {nbt}", r"(?i)summoned|unable|unknown|error", 20)
                    if a.mode == "chase":
                        srv.run(f"summon pig {x + h + 2.5} {GROUND + 1} {z} {{NoAI:1b,PersistenceRequired:1b}}", r"(?i)summoned|unable", 20)
                t0 = time.time()
                anchor: dict[str, tuple] = {}
                moved_at: dict[str, float] = {}
                while True:
                    now = time.time() - t0
                    for i, x, z in pools(len(batch)):
                        e, k = batch[i], keys[i]
                        if k in first_out or k in stuck_why:
                            continue
                        pos = where(e, x, z)
                        if pos is None:
                            continue
                        last[k] = pos
                        px, py, pz = pos
                        if not (abs(px - x) <= h + 0.3 and abs(pz - z) <= h + 0.3 and py < GROUND + 0.9):
                            first_out[k] = now
                            continue
                        if k not in anchor or max(abs(px - anchor[k][0]), abs(py - anchor[k][1]), abs(pz - anchor[k][2])) >= PROGRESS:
                            anchor[k] = pos
                            moved_at[k] = now
                        if now >= a.seconds and now - moved_at[k] >= a.stall:
                            stuck_why[k] = f"no progress for {now - moved_at[k]:.0f} s"
                        elif now >= a.seconds + a.grace:
                            stuck_why[k] = f"still in the water after {now:.0f} s"
                        if a.trace:
                            mo = srv.run(f"data get entity @e[type={st.MOD_ID}:{e},limit=1,sort=nearest,x={x},y=-60,z={z}] Motion",
                                         r"(?i)entity data|No entity", 10) or ""
                            print(f"  t={now:5.1f} {e:14s} {px:.2f} {py:.2f} {pz:.2f}  motion {mo.split('data: ')[-1]}")
                    if all(k in first_out or k in stuck_why or (k not in last and now > a.seconds) for k in keys):
                        break
                    if now > a.seconds + a.grace + 5:
                        break
                    srv.drain(2 if a.trace else 3)
                print(f"  {tag or 'batch '}{b0 // slots + 1}: " + ", ".join(
                    f"{e} {'%.0fs' % first_out[k] if k in first_out else 'stays' if e in STAYS else 'STUCK' if k in stuck_why else 'IN'}"
                    for e, k in zip(batch, keys)), flush=True)
            return first_out, last, stuck_why

        print(f"{n} animals, {slots} at a time ({a.mode}); {a.seconds} s each (+{a.grace} s while still moving, "
              f"stuck after {a.stall} s without progress), {a.retries} retry")
        first_out, last, stuck_why = run_batches(species, "")
        stuck, stayed, out, gone, retried = [], [], [], [], []
        again: list[str] = []
        for j, e in enumerate(species):
            k = f"{e}#{j}"
            if k in first_out:
                out.append(e)
            elif k not in last:
                gone.append(e)
            elif e in STAYS:
                px, py, pz = last[k]
                stayed.append(f"{e} ({px:.1f} {py:.2f} {pz:.1f})")
            else:
                again.append((e, k))
        for r in range(a.retries):
            if not again:
                break
            print(f"retry {r + 1}: " + ", ".join(e for e, _ in again))
            fo2, last2, why2 = run_batches([e for e, _ in again], f"r{r + 1}-")
            still = []
            for j, (e, k0) in enumerate(again):
                k = f"{e}#r{r + 1}-{j}"
                if k in fo2:
                    retried.append(f"{e} (first try: {stuck_why.get(k0, 'in the water')}; out in {fo2[k]:.0f} s on retry {r + 1})")
                    out.append(e)
                    first_out[k] = fo2[k]
                else:
                    if k in last2:
                        last[k] = last2[k]
                    stuck_why[k] = why2.get(k, stuck_why.get(k0, "in the water"))
                    still.append((e, k))
            again = still
        for e, k in again:
            px, py, pz = last.get(k, (0.0, 0.0, 0.0))
            stuck.append(f"{e} ({px:.1f} {py:.2f} {pz:.1f}): {stuck_why.get(k, 'in the water')}")
        print(f"out: {len(out)}  stuck: {len(stuck)}  stayed (water animals): {len(stayed)}  gone: {len(gone)}")
        slow = sorted(first_out.items(), key=lambda kv: -kv[1])[:8]
        print("  slowest out: " + ", ".join(f"{k.split('#')[0]} {v:.0f}s" for k, v in slow))
        for s_ in retried:
            print("  out on retry", s_)
        for s_ in stuck:
            print("  STUCK", s_)
        for s_ in stayed:
            print("  stayed", s_)
        for s_ in gone:
            print("  gone", s_)
        srv.run("stop", r"(?i)stopping", 30)
        srv.p.wait(timeout=120)
        return 1 if stuck else 0
    finally:
        if srv.p.poll() is None:
            srv.p.kill()


if __name__ == "__main__":
    sys.exit(main())
