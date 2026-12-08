"""Spawn egg textures for Minecraft 1.21.5+, which dropped the tinted spawn egg template (every egg has its own art).
Drawn from the two egg colours each spawn egg registers in ModItems (the shell and its spots), the same for every
animal so the eggs read as one set: a 16x16 egg, lit from the top left, a dark rim, a few spots of the second colour
placed by a seed from the item id (deterministic: running it again writes the same files).
Older versions keep tinting the vanilla template (the item models there are unchanged); tools/multiversion/resources.py
points the 1.21.5+ item models at these.

usage (from the repository root): python tools/item_art/spawn_eggs.py [--check]"""
import os
import re
import sys
import zlib

import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
ITEMS = os.path.join(ROOT, 'versions', '1.21.1', 'common', 'src', 'main', 'java', 'com', 'prehistoricreborn', 'registry', 'ModItems.java')
OUT = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures', 'item', 'spawn_egg')
EGG = re.compile(r'register\("(\w+_spawn_egg)",\s*\(\)\s*->\s*Services\.PLATFORM\.createSpawnEgg\(\s*ModEntities\.\w+,\s*0x([0-9A-Fa-f]{6}),\s*0x([0-9A-Fa-f]{6})')


def eggs():
    """(item id, shell colour, spot colour) of every spawn egg, in ModItems' order."""
    text = open(ITEMS, encoding='utf-8').read()
    return [(m.group(1), int(m.group(2), 16), int(m.group(3), 16)) for m in EGG.finditer(text)]


def rgb(c):
    return np.array([(c >> 16) & 255, (c >> 8) & 255, c & 255], dtype=float)


# the egg's outline: half-widths of rows 1..14 (narrower at the top, like an egg)
HALF = [1.5, 2.5, 3.5, 4.0, 4.5, 5.0, 5.0, 5.5, 5.5, 5.5, 5.5, 5.0, 4.5, 3.5]


def mask():
    m = np.zeros((16, 16), bool)
    for i, hw in enumerate(HALF):
        y = i + 1
        for x in range(16):
            if abs(x + 0.5 - 8.0) <= hw:
                m[y, x] = True
    return m


def draw(item, shell, spots):
    m = mask()
    inside = m.copy()
    rim = np.zeros_like(m)
    for y in range(16):
        for x in range(16):
            if m[y, x] and any(not (0 <= y + dy < 16 and 0 <= x + dx < 16) or not m[y + dy, x + dx]
                               for dy, dx in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                rim[y, x] = True
    inside &= ~rim
    yy, xx = np.mgrid[0:16, 0:16]
    # lit from the top left: brighter there, darker toward the bottom right
    light = 1.18 - 0.045 * np.hypot(xx - 5.5, yy - 4.0)
    base = rgb(shell)
    img = np.zeros((16, 16, 4))
    img[..., :3] = base * light[..., None]
    # spots: 1-2 px blobs of the second colour, seeded by the item id
    rng = np.random.default_rng(zlib.crc32(item.encode('utf-8')))
    cells = [(y, x) for y in range(16) for x in range(16) if inside[y, x] and not (y <= 4 and x <= 6)]
    spot = rgb(spots)
    for k in rng.choice(len(cells), size=7, replace=False):
        y, x = cells[k]
        pts = [(y, x)]
        if rng.random() < 0.5:
            pts.append((y, x + 1) if rng.random() < 0.5 else (y + 1, x))
        for py, px in pts:
            if 0 <= py < 16 and 0 <= px < 16 and inside[py, px]:
                img[py, px, :3] = spot * (0.75 + 0.3 * light[py, px])
    # a highlight on the shell, the rim a darker shade of it
    for py, px in ((3, 6), (4, 5), (5, 5)):
        if inside[py, px]:
            img[py, px, :3] = base + (255.0 - base) * 0.55
    img[rim, :3] = base * 0.42
    img[..., 3] = np.where(m, 255, 0)
    img[~m, :3] = 0
    return Image.fromarray(np.clip(np.rint(img), 0, 255).astype(np.uint8), 'RGBA')


def main():
    check = '--check' in sys.argv
    found = eggs()
    if not found:
        sys.exit('no spawn eggs found in ModItems')
    os.makedirs(OUT, exist_ok=True)
    stale = []
    for item, shell, spots in found:
        path = os.path.join(OUT, item + '.png')
        img = draw(item, shell, spots)
        if check:
            # (within tools/qa/optimize_pngs.py's tolerance: the committed egg may be its 256-colour palette version - a mean
            # error <= 1, 99 % of the channels within 5, the alpha within 8 - which no eye can tell from the drawing)
            if not os.path.exists(path):
                stale.append(item)
                continue
            d = np.abs(np.asarray(Image.open(path).convert('RGBA')).astype(np.float64) - np.asarray(img).astype(np.float64))
            if d.shape != (16, 16, 4) or d[..., :3].mean() > 1.0 or np.percentile(d[..., :3], 99) > 5.0 or d[..., 3].max() > 8.0:
                stale.append(item)
        else:
            img.save(path, optimize=True)
    if check:
        print(f'spawn eggs: {len(found)} checked, {len(stale)} out of date' + (f': {", ".join(stale[:10])}' if stale else ''))
        sys.exit(1 if stale else 0)
    print(f'spawn eggs: {len(found)} textures written to {os.path.relpath(OUT, ROOT)}')


if __name__ == '__main__':
    main()
