"""Tiny pixel-art toolkit for the genetics-lab art: a 16 x 16 (or any size) RGBA canvas with the lab's material
palettes (aged brass, copper, dark iron, dark oak, parchment, liquids) and a few drawing helpers (rectangles, lines,
raised frames). Everything is drawn pixel by pixel with fixed palettes, so the output is crisp, deterministic and
original (nothing is traced or copied from any other mod).
"""
import random
from PIL import Image

# ---------------------------------------------------------------------------------------------- palettes (dark -> light)
BRASS = [(58, 38, 14), (92, 64, 24), (128, 92, 36), (166, 124, 50), (200, 158, 72), (232, 200, 120)]
COPPER = [(60, 28, 18), (98, 46, 28), (140, 70, 40), (180, 98, 56), (212, 132, 84), (236, 172, 120)]
IRON = [(24, 24, 28), (38, 39, 45), (56, 58, 66), (78, 81, 90), (104, 107, 116), (138, 141, 150)]
OAK = [(40, 27, 15), (56, 38, 22), (74, 51, 30), (92, 65, 39), (112, 81, 50), (134, 99, 63)]
PARCH = [(120, 100, 66), (160, 140, 100), (196, 178, 134), (220, 204, 162), (236, 224, 190)]
CLEAR = (0, 0, 0, 0)

LIQUID = {
    'blood': [(70, 12, 14), (112, 22, 22), (150, 40, 34)],
    'amber': [(120, 70, 16), (176, 112, 30), (220, 160, 60)],
    'green': [(44, 70, 30), (74, 108, 44), (112, 150, 66)],
    'teal': [(26, 70, 72), (44, 108, 104), (78, 148, 138)],
    'violet': [(56, 30, 84), (92, 56, 132), (136, 96, 180)],
    'cream': [(170, 154, 120), (212, 198, 164), (238, 230, 206)],
    'red': [(110, 30, 16), (164, 54, 26), (210, 96, 46)],
    'gold': [(140, 104, 20), (196, 156, 40), (240, 210, 90)],
    'murk': [(76, 60, 30), (108, 88, 46), (140, 118, 66)],
    'ice': [(120, 170, 190), (170, 210, 224), (220, 240, 246)],
}
REDSTONE = [(90, 10, 8), (160, 24, 16), (220, 60, 40)]
AMETHYST = [(70, 40, 110), (120, 80, 170), (180, 140, 224)]
EMERALD = [(16, 80, 44), (34, 140, 76), (90, 210, 130)]
DIAMOND = [(40, 120, 130), (90, 200, 200), (190, 245, 240)]


def rgba(c, a=255):
    return c if len(c) == 4 else (c[0], c[1], c[2], a)


class Canvas:
    def __init__(self, w=16, h=16, seed=0, fill=CLEAR):
        self.w, self.h = w, h
        self.img = Image.new('RGBA', (w, h), rgba(fill))
        self.px = self.img.load()
        self.rng = random.Random(seed)

    # -------------------------------------------------------------------- primitives
    def set(self, x, y, c, a=255):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.px[x, y] = rgba(c, a)

    def rect(self, x0, y0, x1, y1, c):
        """Filled rectangle, inclusive corners."""
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.set(x, y, c)

    def hline(self, x0, x1, y, c):
        for x in range(x0, x1 + 1):
            self.set(x, y, c)

    def vline(self, x, y0, y1, c):
        for y in range(y0, y1 + 1):
            self.set(x, y, c)

    # -------------------------------------------------------------------- material panels
    def frame(self, x0, y0, x1, y1, pal, base=3):
        """A raised frame one pixel wide (light top/left, dark bottom/right)."""
        self.hline(x0, x1, y0, pal[min(len(pal) - 1, base + 1)])
        self.vline(x0, y0, y1, pal[base])
        self.hline(x0, x1, y1, pal[max(0, base - 2)])
        self.vline(x1, y0, y1, pal[max(0, base - 2)])

    def save(self, path):
        self.img.save(path)
