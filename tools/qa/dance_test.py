#!/usr/bin/env python3
"""Does the Kairuku dance to a jukebox? A dedicated server (the smoke test's) with a built jar, on a flat world, with
the mod's verbose log on (its "dances to the jukebox" / "stops dancing" lines are what is checked):

  * a jukebox; Kairuku 3, 9 and 14 blocks from it and a chick 6 from it (all within hearing: 16 blocks), one 40 blocks
    away (out of hearing);
  * a disc goes in: every Kairuku within hearing walks over and dances; none hears it from further than 16 blocks
    (the far one may stroll over to its herd and join in once it is within hearing);
  * they keep dancing while the song plays: no "stops dancing" until it stops;
  * the music stops (--stop end: music_disc_11 plays to its end, 71 s; --stop break: the jukebox is broken after
    --play seconds): they all stop dancing within a few seconds.

    dance_test.py --jar versions/1.21.1/fabric/build/libs/prehistoricreborn-...-fabric.jar --loader fabric --group 1.21.1
    dance_test.py ... --stop break --play 20

Exit status 1 if anything failed, 2 if the server did not start.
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

GROUND = -60                  # the flat world's grass top
JX, JY, JZ = 0, GROUND + 1, 0  # the jukebox
NEAR = [(3, 0), (-9, 0), (0, 14)]   # adults in hearing (x, z offsets from the jukebox)
CHICK = (0, -6)
FAR = (40, 0)                 # out of hearing (16 blocks; far enough not to stroll into it during the test)
DANCES = re.compile(r"(?i)kairuku#(\d+).*dances to the jukebox")
STOPS = re.compile(r"(?i)kairuku#(\d+).*stops dancing")


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--jar", required=True, type=Path)
    ap.add_argument("--loader", required=True)
    ap.add_argument("--group", required=True)
    ap.add_argument("--stop", choices=("end", "break"), default="end",
                    help="end: music_disc_11 plays to its end; break: the jukebox is broken after --play seconds")
    ap.add_argument("--play", type=int, default=20, help="--stop break: seconds of music first")
    ap.add_argument("--scare", action="store_true",
                    help="startle them first (a door banging open near by): the music settles them and they come")
    ap.add_argument("--port", type=int, default=25790)
    ap.add_argument("--java")
    ap.add_argument("--cache", type=Path, default=Path.home() / ".cache/prehistoricreborn-smoke")
    ap.add_argument("--work", type=Path, default=None, help="the server folder (default /tmp/dance-<group>-<loader>)")
    a = ap.parse_args()

    p = st.props(a.group)
    mc = p["minecraft_version"]
    java = st.find_java(int(p.get("java_version", "21")), a.java, a.cache, temurin=a.loader == "forge")
    base, cmd = st.install_server(a.loader, mc, p, a.cache, java)
    w = a.work or Path(f"/tmp/dance-{a.group}-{a.loader}")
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
    (w / "config").mkdir()
    (w / "config" / f"{st.MOD_ID}-common.toml").write_text("[logging]\nverboseLogging = true\ndebugToLatestLog = true\n")
    (w / "eula.txt").write_text("eula=true\n")
    (w / "server.properties").write_text("\n".join([
        "online-mode=false", f"server-port={a.port}", "pause-when-empty-seconds=0", "level-type=minecraft\\:flat", "spawn-protection=0",
        "max-tick-time=-1", "view-distance=4", "simulation-distance=6", "generate-structures=false", "level-seed=1",
        'generator-settings={"layers"\\:[{"block"\\:"minecraft\\:bedrock","height"\\:1},{"block"\\:"minecraft\\:dirt","height"\\:2},'
        '{"block"\\:"minecraft\\:grass_block","height"\\:1}],"biome"\\:"minecraft\\:plains"}', ""]))
    srv = st.Server(cmd, w, w / "dance.log")
    problems: list[str] = []

    def pos(sel: str):
        line = srv.run(f"data get entity @e[{sel},limit=1] Pos", r"(?i)entity data|No entity|found", 10) or ""
        m = re.search(r"\[(-?[\d.]+)d, (-?[\d.]+)d, (-?[\d.]+)d\]", line)
        return tuple(float(v) for v in m.groups()) if m else None

    def events(rx: re.Pattern, since: int) -> set[str]:
        return {m.group(1) for line in srv.lines[since:] for m in [rx.search(line)] if m}

    try:
        if srv.wait_for(r"Done \(\d", 900) is None:
            print("server did not start")
            return 2
        srv.run("forceload add -64 -64 64 64", r"(?i)chunk|forceload|marked", 60)
        if st.mc_int(mc) >= 12111:
            srv.run("gamerule spawn_mobs false"); srv.run("gamerule advance_time false")
        else:
            srv.run("gamerule doMobSpawning false"); srv.run("gamerule doDaylightCycle false")
        srv.run("time set day")
        srv.run(f"setblock {JX} {JY} {JZ} jukebox", r"(?i)changed|could not", 20)
        for i, (dx, dz) in enumerate(NEAR):
            srv.run(f"summon {st.MOD_ID}:kairuku {JX + dx + 0.5} {GROUND + 1} {JZ + dz + 0.5} {{PersistenceRequired:1b,Tags:[\"near{i}\"]}}",
                    r"(?i)summoned|unable|unknown|error", 20)
        srv.run(f"summon {st.MOD_ID}:kairuku {JX + CHICK[0] + 0.5} {GROUND + 1} {JZ + CHICK[1] + 0.5} {{PersistenceRequired:1b,Age:-24000,Tags:[\"chick\"]}}",
                r"(?i)summoned|unable|unknown|error", 20)
        srv.run(f"summon {st.MOD_ID}:kairuku {JX + FAR[0] + 0.5} {GROUND + 1} {JZ + FAR[1] + 0.5} {{PersistenceRequired:1b,NoAI:0b,Tags:[\"far\"]}}",
                r"(?i)summoned|unable|unknown|error", 20)
        srv.drain(2)
        far0 = pos("tag=far")
        if a.scare:
            # a door banging open near by (a redstone block set beside it): those close run from it - then the music,
            # starting a moment later, settles them and draws them over (as it settles one startled by a spawn egg's
            # thump or a footstep)
            dxz = (JX + 6, JZ - 3)
            srv.run(f"setblock {dxz[0]} {GROUND + 1} {dxz[1]} oak_door[half=lower]", r"(?i)changed|could not", 20)
            srv.run(f"setblock {dxz[0]} {GROUND + 2} {dxz[1]} oak_door[half=upper]", r"(?i)changed|could not", 20)
            srv.drain(2)
            n0 = len([l for l in srv.lines if "is FRIGHTENED" in l])
            srv.run(f"setblock {dxz[0] + 1} {GROUND + 1} {dxz[1]} redstone_block", r"(?i)changed|could not", 20)
            srv.drain(1)
            scared = len([l for l in srv.lines if "is FRIGHTENED" in l]) - n0
            print(f"  scared: {scared} frightened by the door")
            if scared == 0:
                problems.append("the door frightened nobody (the scare didn't happen)")
        disc = "minecraft:music_disc_11" if a.stop == "end" else "minecraft:music_disc_cat"
        mark = len(srv.lines)
        out = srv.run(f"item replace block {JX} {JY} {JZ} container.0 with {disc}", r"(?i)replaced|could not|no container|error|unknown", 20)
        t0 = time.time()
        print(f"{mc} {a.loader}: disc in ({disc.split(':')[1]}): {(out or '').strip()[-80:]}")

        # ---- they come and dance (each within 20 s; the far one never)
        want = len(NEAR) + 1
        while time.time() - t0 < (40 if a.scare else 25) and len(events(DANCES, mark)) < want:
            srv.drain(1)
        dancers = events(DANCES, mark)
        print(f"  dancing after {time.time() - t0:.0f} s: {len(dancers)} of {want} in hearing")
        if len(dancers) < want:
            problems.append(f"only {len(dancers)} of the {want} Kairuku within hearing danced")
        if a.scare:
            calmed = len([l for l in srv.lines[mark:] if "is calmed by the music" in l])
            print(f"  calmed by the music: {calmed}")
            if calmed == 0:
                problems.append("no startled Kairuku was calmed by the music")
        for line in srv.lines[mark:]:
            if DANCES.search(line):
                print("   ", line.split("[debug] ")[-1].strip()[:150])
        for tag in [f"near{i}" for i in range(len(NEAR))] + ["chick"]:
            q = pos(f"tag={tag}")
            if q:
                d = ((q[0] - JX - 0.5) ** 2 + (q[2] - JZ - 0.5) ** 2) ** 0.5
                print(f"  {tag}: {d:.1f} blocks from the jukebox")
                if d > 7.0:
                    problems.append(f"{tag} danced {d:.1f} blocks away (it should come within ~5)")

        # ---- while the music plays: nobody stops; the far one never comes
        play = 71 if a.stop == "end" else a.play
        while time.time() - t0 < play - 3:
            srv.drain(2)
            early = events(STOPS, mark)
            if early:
                problems.append(f"stopped dancing while the song played ({len(early)}: after {time.time() - t0:.0f} s)")
                break
        far1 = pos("tag=far")
        # nobody hears it from further than 16 blocks (the far one may stroll into hearing - its herd is there - and
        # join in: that is right; where each stood when it heard the music is what counts)
        for line in srv.lines[mark:]:
            m = re.search(r"@ (-?[\d.]+),(-?[\d.]+),(-?[\d.]+) \S+ hears a jukebox", line)
            if m:
                hx, hy, hz = (float(v) for v in m.groups())
                d = ((hx - JX - 0.5) ** 2 + (hy - JY - 0.5) ** 2 + (hz - JZ - 0.5) ** 2) ** 0.5
                if d > 16.5:
                    problems.append(f"heard the jukebox {d:.1f} blocks away (hearing: 16)")
        if far0 and far1:
            print(f"  the far one: {far1[0] - JX - 0.5:.1f} blocks from the jukebox (from {far0[0] - JX - 0.5:.1f})")

        # ---- the music stops: they all stop within a few seconds
        if a.stop == "break":
            srv.run(f"setblock {JX} {JY} {JZ} air", r"(?i)changed|could not", 20)
            t1 = time.time()
        else:
            t1 = t0 + 71
        while time.time() - t1 < 12 and len(events(STOPS, mark)) < len(dancers):
            srv.drain(1)
        stopped = events(STOPS, mark)
        print(f"  music over ({a.stop}): {len(stopped)} of {len(dancers)} stopped dancing "
              f"{'within %.0f s' % max(0.0, time.time() - t1) if stopped else ''}")
        if len(stopped & dancers) < len(dancers):
            problems.append(f"{len(dancers - stopped)} kept dancing after the music stopped")
        crashes = [l for l in srv.lines if re.search(r"(?i)\bexception\b|caused by:|this crash report|error.*prehistoricreborn", l)
                   and "[debug]" not in l]
        for l in crashes[:5]:
            print("  log:", l.strip()[:160])
        problems += [f"log error: {l.strip()[:120]}" for l in crashes if re.search(r"(?i)prehistoricreborn|kairuku", l)]
        srv.run("stop", r"(?i)stopping", 30)
        srv.p.wait(timeout=120)
    finally:
        if srv.p.poll() is None:
            srv.p.kill()

    print(f"dance test {mc} {a.loader}: " + ("PASSED" if not problems else "FAILED"))
    for pr in problems:
        print("  -", pr)
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
