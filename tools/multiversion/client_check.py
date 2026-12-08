#!/usr/bin/env python3
"""Client check of a version group's loader build: starts the game in its dev run (Gradle runClient) on a virtual
display (Xvfb, Mesa software rendering), straight into a flat test world where every animal of the mod stands
(NoAI) in front of the player, then drives it with key presses: creative mode, a lab machine placed and opened,
the creative inventory on the mod's tab page - taking a screenshot at each step - and fails on errors in the log.

    client_check.py --group 1.20.1 --loader fabric [--world-from /tmp/prehistoricreborn-smoke-1.20.1-fabric/world]

The test world is a copy of a world the server smoke test left (`smoke_test.py --keep`), given a data pack whose
load function summons the animals, with cheats on. Screenshots: /tmp/prehistoricreborn-client-<group>-<loader>-*.png
(look at them: a missing texture or a model in pieces does not show in a log).

Needs: xvfb-run, ImageMagick's `import`, python-xlib (pip install python-xlib), nbtlib (pip install nbtlib); the
loader build must run its client with `-PquickPlay=<world>` (see versions/1.20.1/forge/build.gradle) or accept
`--args` (Fabric Loom).
"""
from __future__ import annotations

import argparse
import json
import os
import re
import shutil
import subprocess
import sys
import time
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
MOD_ID = "prehistoricreborn"
IGNORED = r"No data fixer|yggdrasil|Authentication|UnknownHost|SoundSystem|OpenAL|Missing sound for event|mip ?level|Sampler2|[Rr]ealms|telemetry|chat session|profile properties|game_rule\]: jade:|Appender DebugFile|kqueue|Only supported on OSX"
OPTIONS = """renderDistance:6
simulationDistance:5
maxFps:30
graphicsMode:0
renderClouds:"false"
onboardAccessibility:false
tutorialStep:none
skipMultiplayerWarning:true
pauseOnLostFocus:false
soundCategory_master:0.0
"""


def mc_int(v: str) -> int:
    p = [int(x) for x in v.split(".")] + [0, 0]
    return p[0] * 10000 + p[1] * 100 + p[2]


def make_world(src: Path, dest: Path, jar: Path | None, mc: str) -> None:
    import nbtlib
    if dest.exists():
        shutil.rmtree(dest)
    shutil.copytree(src, dest, ignore=shutil.ignore_patterns("session.lock", "playerdata"))
    lvl = nbtlib.load(dest / "level.dat")
    lvl["Data"]["allowCommands"] = nbtlib.Byte(1)
    lvl.save()
    ents = []
    if jar:
        lang = json.loads(zipfile.ZipFile(jar).read(f"assets/{MOD_ID}/lang/en_us.json"))
        ents = sorted({k.split(".")[2] for k in lang if k.startswith(f"entity.{MOD_ID}.") and k.count(".") == 2})
    folder = "function" if mc_int(mc) >= 12100 else "functions"
    dp = dest / "datapacks" / "client_check"
    (dp / "data" / "client_check" / folder).mkdir(parents=True)
    (dp / "data" / "minecraft" / "tags" / folder).mkdir(parents=True)
    if mc_int(mc) >= 12109:                                          # 1.21.9: min_format / max_format
        (dp / "pack.mcmeta").write_text('{"pack":{"min_format":82,"max_format":999,"description":"client check"}}')
    else:
        (dp / "pack.mcmeta").write_text('{"pack":{"pack_format":15,"supported_formats":[1,999],"description":"client check"}}')
    (dp / "data" / "minecraft" / "tags" / folder / "load.json").write_text('{"values":["client_check:load"]}')
    rules = ["gamerule spawn_mobs false", "gamerule advance_time false"] if mc_int(mc) >= 12111 else \
        ["gamerule doMobSpawning false", "gamerule doDaylightCycle false"]       # 1.21.11: snake_case game rules
    lines = rules + ["time set 6000", "kill @e[type=!player]"]
    for i, e in enumerate(ents):
        lines.append(f"summon {MOD_ID}:{e} {(i % 12 - 6) * 6} -60 {(i // 12 - 5) * 6 + 20} {{NoAI:1b}}")
    (dp / "data" / "client_check" / folder / "load.mcfunction").write_text("\n".join(lines) + "\n")


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--group", required=True)
    ap.add_argument("--loader", required=True, choices=["neoforge", "fabric", "forge"])
    ap.add_argument("--world-from", type=Path, help="a world folder (default: the server smoke test's kept world)")
    ap.add_argument("--display", default=":97")
    ap.add_argument("--timeout", type=int, default=1200)
    a = ap.parse_args()
    gdir = ROOT / "versions" / a.group
    props = dict(l.split("=", 1) for l in (gdir / "gradle.properties").read_text().splitlines() if "=" in l and not l.startswith("#"))
    mc = props["minecraft_version"].strip()
    src = a.world_from or Path(f"/tmp/prehistoricreborn-smoke-{a.group}-{a.loader}/world")
    if not (src / "level.dat").exists():
        sys.exit(f"{src}: no world (run smoke_test.py with --keep first, or give --world-from)")
    jars = (list((gdir / "build" / "release").glob(f"*-{a.loader}.jar")) or list((gdir / a.loader / "build" / "libs").glob(f"*-{a.loader}.jar"))
            or list((ROOT / "build" / "release").glob(f"*mc{mc}*-{a.loader}.jar")))
    if not jars:
        sys.exit(f"client_check: no {a.loader} jar of {a.group} (its entity ids come from the jar's language file): build it first")
    # the run folder of the loader's client run (the master's Fabric / Forge builds: runs/client)
    run = gdir / a.loader / ("runs/client" if "runs/client" in (gdir / a.loader / "build.gradle").read_text() else "run")
    make_world(src, run / "saves" / "client_check", jars[0] if jars else None, mc)
    (run / "options.txt").write_text(OPTIONS)
    log = Path(f"/tmp/prehistoricreborn-client-{a.group}-{a.loader}.log")
    # SDL_VIDEO_FORCE_EGL: 26.x opens its window with SDL 3 and asks for an sRGB-capable framebuffer, which Xvfb's GLX
    # visuals don't offer; Mesa's EGL configs do (older versions use GLFW and ignore it)
    env = dict(os.environ, LIBGL_ALWAYS_SOFTWARE="1", SDL_VIDEO_FORCE_EGL="1", XDG_RUNTIME_DIR="/tmp")
    gradle = str(gdir / "gradlew") if (gdir / "gradlew").exists() else "gradle"   # (26.x: the wrapper's Gradle 9)
    cmd = ["xvfb-run", "-a", "-n", a.display.lstrip(":"), "-s", "-screen 0 1280x720x24", gradle, f":{a.loader}:runClient",
           "-PquickPlay=client_check", f"-Penabled_loaders={a.loader}", "--args=--quickPlaySingleplayer client_check", "--no-daemon", "-Dorg.gradle.jvmargs=-Xmx1g"]
    if a.loader != "fabric":
        cmd.remove("--args=--quickPlaySingleplayer client_check")
    for stale in Path("/tmp").glob("xvfb-run.*"):                  # an earlier run's cookie would be picked below
        shutil.rmtree(stale, ignore_errors=True)
    proc = subprocess.Popen(cmd, cwd=gdir, env=env, stdout=open(log, "w"), stderr=subprocess.STDOUT)
    shots = []
    try:
        end = time.time() + a.timeout
        while time.time() < end and proc.poll() is None:
            if "joined the game" in log.read_text(errors="replace"):
                break
            time.sleep(5)
        else:
            print(f"client_check: the game did not get into the world (log: {log})")
            return 1
        time.sleep(30)                                               # chunks and models
        xauth = max(Path("/tmp").glob("xvfb-run.*/Xauthority"), key=lambda p: p.stat().st_mtime)
        os.environ["XAUTHORITY"] = str(xauth)
        from Xlib import X, XK, display
        from Xlib.ext import xtest
        d = display.Display(a.display)
        shift = d.keysym_to_keycode(XK.string_to_keysym("Shift_L"))
        special = {" ": ("space", 0), "/": ("slash", 0), "_": ("minus", 1), ":": ("semicolon", 1), ".": ("period", 0),
                   "-": ("minus", 0), "~": ("grave", 1), "@": ("2", 1), "[": ("bracketleft", 0),
                   "]": ("bracketright", 0), "=": ("equal", 0), "!": ("1", 1)}

        def key(name, sh=False):
            kc = d.keysym_to_keycode(XK.string_to_keysym(name))
            if sh:
                xtest.fake_input(d, X.KeyPress, shift)
            xtest.fake_input(d, X.KeyPress, kc)
            d.flush()
            time.sleep(0.05)
            xtest.fake_input(d, X.KeyRelease, kc)
            if sh:
                xtest.fake_input(d, X.KeyRelease, shift)
            d.flush()
            time.sleep(0.08)

        def command(text):
            key("t")
            time.sleep(1)
            for ch in text:
                name, sh = special.get(ch, (ch.lower(), ch.isupper()))
                key(name, bool(sh))
            key("Return")
            time.sleep(1.5)

        def shot(name):
            p = f"/tmp/prehistoricreborn-client-{a.group}-{a.loader}-{name}.png"
            subprocess.run(["import", "-window", "root", p], env=dict(os.environ, DISPLAY=a.display))
            shots.append(p)

        shot("1-world")
        command("/gamemode creative")
        command("/tp @s ~ ~ ~ 0 0")
        command(f"/setblock ~ ~1 ~2 {MOD_ID}:dna_extractor")
        xtest.fake_input(d, X.ButtonPress, 3)
        d.flush()
        time.sleep(0.1)
        xtest.fake_input(d, X.ButtonRelease, 3)
        d.flush()
        time.sleep(3)
        shot("2-lab-menu")
        key("Escape")
        time.sleep(1)
        key("e")
        time.sleep(3)
        shot("3-creative")
        # the mod's tab: the tab pages' "next" arrow (Fabric API: top right of the panel; NeoForge: above it - in the default
        # 854x480 window at GUI scale 2), then the first tab of that page
        def click(x, y):
            d.screen().root.warp_pointer(x, y)
            d.flush()
            time.sleep(0.3)
            xtest.fake_input(d, X.ButtonPress, 1)
            d.flush()
            time.sleep(0.1)
            xtest.fake_input(d, X.ButtonRelease, 1)
            d.flush()
            time.sleep(1.5)
        click(815, 243 if a.loader == "fabric" else 143)     # (NeoForge / Forge: the page arrows above the tabs)
        click(470, 200)
        shot("4-mod-tab")
        key("Escape")
        time.sleep(1)
        # the lab machine (block entity renderer) and the machines' items without the animals in the way
        command("/kill @e[type=!player]")
        command(f"/item replace entity @s hotbar.1 with {MOD_ID}:incubator")
        command(f"/item replace entity @s hotbar.2 with {MOD_ID}:dna_sequencer")
        key("2")
        time.sleep(3)
        shot("5-lab-block")
        # the guidebook: the handbook (hotbar slot 1, given on joining), used while looking at the sky
        key("1")
        command("/tp @s ~ ~ ~ 180 -60")
        xtest.fake_input(d, X.ButtonPress, 3)
        d.flush()
        time.sleep(0.1)
        xtest.fake_input(d, X.ButtonRelease, 3)
        d.flush()
        time.sleep(3)
        shot("6-guidebook")
        key("Escape")
    finally:
        for pat in ("KnotClient", "devlaunchinjector", "bootstraplauncher", "BootstrapLauncher", "cpw.mods"):
            subprocess.run(["pkill", "-f", pat])
        time.sleep(3)
        proc.terminate()
    text = log.read_text(errors="replace").splitlines()
    bad = [l for l in text if re.search(r"/(ERROR|FATAL)\]|\bException\b|Mixin apply|crash report", l) and not re.search(IGNORED, l)]
    for b in bad[:50]:
        print(f"  {b[:250]}")
    print(f"client_check {a.group} {a.loader}: {'PASSED' if not bad else 'FAILED'} ({len(bad)} log error line(s)); "
          f"screenshots: {', '.join(shots)}; log: {log}")
    return 0 if not bad else 1


if __name__ == "__main__":
    sys.exit(main())
