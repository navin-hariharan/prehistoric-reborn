"""The JEI recipe panel and the Paleontologist's Handbook page art.

usage (from the repository root):  python tools/lab_art/gui.py
writes assets/prehistoricreborn/textures/gui/lab/jei.png and textures/gui/handbook.png

The machine menus themselves are Dinopark's own textures (textures/gui/lab/<machine>.png), not generated here.
"""
import math
import os
import random
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pixel import BRASS, COPPER, IRON, PARCH, LIQUID, EMERALD

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUT = os.path.join(ROOT, 'src/main/resources/assets/prehistoricreborn/textures/gui/lab')


class G:
    def __init__(self, seed, size=256):
        self.size = size
        self.img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
        self.px = self.img.load()
        self.rng = random.Random(seed)

    def set(self, x, y, c):
        if 0 <= x < self.size and 0 <= y < self.size:
            self.px[x, y] = c if len(c) == 4 else c + (255,)

    def rect(self, x0, y0, x1, y1, c):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.set(x, y, c)

    def bevel(self, x0, y0, x1, y1, light, dark):
        for x in range(x0, x1 + 1):
            self.set(x, y0, light)
            self.set(x, y1, dark)
        for y in range(y0, y1 + 1):
            self.set(x0, y, light)
            self.set(x1, y, dark)

    def bracket(self, x, y, fx, fy):
        """A brass corner bracket (L shape, 7 px arms) with a rivet; fx / fy flip it for the other corners."""
        for i in range(7):
            for t in range(2):
                self.set(x + fx * i, y + fy * t, BRASS[4] if t == 0 else BRASS[2])
                self.set(x + fx * t, y + fy * i, BRASS[4] if t == 0 else BRASS[2])
        self.set(x + fx * 2, y + fy * 2, BRASS[5]); self.set(x + fx * 3, y + fy * 3, BRASS[1])

    def slot(self, x, y, big=False):
        """A slot for an item at (x, y): brass rim, deep recess with an inner shadow."""
        if big:
            x0, y0, x1, y1 = x - 5, y - 5, x + 20, y + 20
            self.rect(x0, y0, x1, y1, BRASS[2])
            self.bevel(x0, y0, x1, y1, BRASS[5], BRASS[0])
            self.bevel(x0 + 1, y0 + 1, x1 - 1, y1 - 1, BRASS[4], BRASS[1])
            for (cx, cy) in ((x0 + 2, y0 + 2), (x1 - 3, y0 + 2), (x0 + 2, y1 - 3), (x1 - 3, y1 - 3)):
                self.set(cx, cy, BRASS[5]); self.set(cx + 1, cy + 1, BRASS[0])
        x0, y0, x1, y1 = x - 1, y - 1, x + 16, y + 16
        self.rect(x0, y0, x1, y1, (34, 27, 20))
        self.bevel(x0, y0, x1, y1, (18, 13, 8), BRASS[3])
        for k in range(x0 + 1, x1):
            self.set(k, y0 + 1, (26, 20, 14))                          # inner shadow under the top lip
        if not big:
            self.bevel(x0 - 1, y0 - 1, x1 + 1, y1 + 1, BRASS[1], BRASS[4])

    def pipe(self, x, y, w, h):
        """The empty process pipe: copper, with a glass sight along its middle."""
        self.rect(x, y + 2, x + w - 1, y + h - 3, COPPER[2])
        for xx in range(x, x + w):
            self.set(xx, y + 2, COPPER[4]); self.set(xx, y + 3, COPPER[3])
            self.set(xx, y + h - 3, COPPER[1]); self.set(xx, y + h - 4, COPPER[1])
        self.rect(x + 1, y + 5, x + w - 2, y + h - 6, (36, 44, 46))           # sight glass
        self.bevel(x + 1, y + 5, x + w - 2, y + h - 6, (20, 24, 26), (110, 140, 140))
        for xx in (x, x + w - 1):                                           # flanges
            self.rect(xx, y, xx, y + h - 1, BRASS[3])
            self.set(xx, y, BRASS[5]); self.set(xx, y + h - 1, BRASS[1])
        tip = x + w                                                         # arrow head toward the output
        for k in range(4):
            self.rect(tip + k, y + 4 + k, tip + k, y + h - 5 - k, COPPER[3])

    def label(self, x0, y0, x1, y1):
        """A parchment label in a thin brass frame with tacks."""
        self.rect(x0, y0, x1, y1, PARCH[3])
        for y in range(y0, y1 + 1):                                     # gently aged towards the edges
            for x in range(x0, x1 + 1):
                e = min(x - x0, x1 - x, y - y0, y1 - y)
                if e == 1:
                    self.set(x, y, PARCH[2])
        self.bevel(x0, y0, x1, y1, BRASS[4], BRASS[1])
        for (x, y) in ((x0 + 2, y0 + 2), (x1 - 2, y0 + 2), (x0 + 2, y1 - 2), (x1 - 2, y1 - 2)):
            self.set(x, y, BRASS[3])

def jei_panel():
    """JEI category art: a parchment card with a brass rim (150 x 64), a slot (0,64), a big slot (18,64) and the
    filled process pipe (44,64)."""
    g = G(91)
    W2, H2 = 150, 64
    g.rect(0, 0, W2 - 1, H2 - 1, PARCH[3])
    g.bevel(0, 0, W2 - 1, H2 - 1, BRASS[4], BRASS[1])
    g.bevel(1, 1, W2 - 2, H2 - 2, PARCH[4], PARCH[1])
    g.rect(2, 44, W2 - 3, 44, PARCH[1])
    tmp = G(92)
    tmp.pipe(0, 0, 24, 16)
    for y in range(16):
        for x in range(28):
            g.set(80 + x, 19 + y, tmp.px[x, y]) if tmp.px[x, y][3] else None
    # slot sprites
    s1 = G(93); s1.slot(1, 1)
    for y in range(18):
        for x in range(18):
            g.set(x, 64 + y, s1.px[x, y])
    s2 = G(94); s2.slot(5, 5, big=True)
    for y in range(26):
        for x in range(26):
            g.set(18 + x, 64 + y, s2.px[x, y])
    w = widgets()
    for y in range(16):
        for x in range(24):
            g.set(44 + x, 64 + y, w.px[x, y])
    return g


def handbook_art():
    """The handbook: a leather-bound two-page spread (292 x 184) on a 512 x 512 sheet."""
    g = G(95, 512)
    Wb, Hb = 292, 184
    leather = [(52, 30, 20), (74, 42, 28), (96, 56, 36), (118, 70, 46)]
    g.rect(0, 0, Wb - 1, Hb - 1, leather[1])
    for y in range(Hb):
        for x in range(Wb):
            if g.rng.random() < 0.08:
                g.set(x, y, leather[2] if g.rng.random() < 0.5 else leather[0])
    g.bevel(0, 0, Wb - 1, Hb - 1, leather[3], leather[0])
    for (x0, x1) in ((8, 143), (148, 283)):                          # the two pages
        for y in range(6, Hb - 6):
            for x in range(x0, x1 + 1):
                edge = min(x - x0, x1 - x)
                shade = 3 if edge > 6 else 2 if edge > 2 else 1
                if (x0 == 8 and x > x1 - 5) or (x0 == 148 and x < x0 + 5):
                    shade = 1 if abs(x - 145.5) < 3 else 2           # the gutter
                g.set(x, y, PARCH[shade])
        g.bevel(x0, 6, x1, Hb - 7, PARCH[4], PARCH[0])
    for x in range(144, 148):                                        # spine
        for y in range(2, Hb - 2):
            g.set(x, y, leather[0] if x in (144, 147) else leather[1])
    for (x, y, fx, fy) in ((2, 2, 1, 1), (Wb - 3, 2, -1, 1), (2, Hb - 3, 1, -1), (Wb - 3, Hb - 3, -1, -1)):
        g.bracket(x, y, fx, fy)
    for (x0, x1) in ((20, 132), (160, 272)):                         # a ruled head line on each page
        for x in range(x0, x1):
            if x % 2 == 0:
                g.set(x, 13, PARCH[2])
    big = Image.new('RGBA', (512, 512), (0, 0, 0, 0))
    big.paste(g.img.crop((0, 0, Wb, Hb)), (0, 0))
    return big


def widgets():
    g = G(5)
    pw, ph = 48, 16
    # (0,32) the filled pipe: the sight glass full of moving fluid (the screen shows as much of it as is done)
    tmp = G(6)
    tmp.pipe(0, 0, pw, ph)
    for y in range(ph):
        for x in range(pw):
            g.set(x, 32 + y, tmp.px[x, y])
    for x in range(1, pw - 1):
        for y in range(5, ph - 5):
            c = LIQUID['amber'][2] if y == 5 else LIQUID['amber'][1] if (x + y) % 5 else LIQUID['amber'][2]
            g.set(x, 32 + y, c)
    # (0,16) unused (was the generator's fire)
    for y in range(14):
        for x in range(14):
            h = 13 - y
            wave = 3 + 2 * math.sin(x * 1.3) + (x % 3)
            if h < 10 - abs(x - 7) * 0.9 + (wave - 3) * 0.4:
                g.set(x, 16 + y, (230, 160, 60) if h < 3 else (200, 100, 30) if h < 6 else (150, 54, 20))
    # (24,0) the warming egg
    for py2 in range(16):
        for px2 in range(16):
            dx, dy = (px2 - 7.5) / 5.5, (py2 - 8.5) / 7.2
            if dy < 0:
                dx *= 1.15
            if dx * dx + dy * dy <= 1.0:
                g.set(24 + px2, py2, (236, 214, 170) if dx < -0.3 and dy < -0.2 else (216, 188, 140))
    # (40,0) status lamps: dark, amber, green, red
    lamps = [(IRON[1], IRON[2]), ((150, 96, 20), (230, 170, 60)), (EMERALD[0], EMERALD[2]), ((110, 20, 14), (220, 70, 50))]
    for i, (dark, light) in enumerate(lamps):
        x0 = 40 + i * 6
        g.rect(x0, 0, x0 + 5, 5, dark)
        g.rect(x0 + 1, 1, x0 + 3, 3, light)
        g.set(x0 + 1, 1, (255, 240, 210))
    return g


def main():
    """The JEI panel and the handbook's pages. (The machine menus are Dinopark's own textures.)"""
    os.makedirs(OUT, exist_ok=True)
    jei_panel().img.save(os.path.join(OUT, 'jei.png'))
    handbook_art().save(os.path.join(os.path.dirname(OUT), 'handbook.png'))
    print('JEI panel and handbook art written')


if __name__ == '__main__':
    main()
