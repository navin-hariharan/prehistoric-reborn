"""The lab items' inventory icons: 32 x 32 pixel art, lit from the top left, with a selective dark outline.

usage (from the repository root):  python tools/lab_art/icons.py [--preview out.png]
writes assets/prehistoricreborn/textures/item/<item>.png and models/item/<item>.json (item/generated).
The Petri Dish is Dinopark's own texture (tools/lab_art/dinopark_items/petri_dish.png), copied as it is.

Every icon is built from a few shapes painted pixel by pixel (no anti-aliasing): tubes and syringes lie on the
45-degree diagonal so their edges step cleanly, and each shape is shaded across its width (a cylinder) or by its
distance from the light (a sphere).
"""
import math
import os
import random
import shutil
import sys

from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
ASSETS = os.path.join(ROOT, 'src/main/resources/assets/prehistoricreborn')
HERE = os.path.dirname(os.path.abspath(__file__))
N = 32


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))


def mix(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def darker(c, f=0.45):
    return tuple(round(v * f) for v in c)


class Icon:
    def __init__(self):
        self.px = [[None] * N for _ in range(N)]      # colour per pixel, None = empty

    def put(self, x, y, c):
        if 0 <= x < N and 0 <= y < N and c is not None:
            self.px[y][x] = c

    def get(self, x, y):
        return self.px[y][x] if 0 <= x < N and 0 <= y < N else None

    # ---- shapes --------------------------------------------------------------------------------------------------
    def capsule(self, ax, ay, bx, by, radius, paint, round_a=True, round_b=True):
        """A cylinder from A to B. paint(t, s) -> colour, t along (0..1, <0 / >1 on rounded caps), s across (-1 = the
        lit side)."""
        dx, dy = bx - ax, by - ay
        length = math.hypot(dx, dy)
        ux, uy = dx / length, dy / length
        nx, ny = uy, -ux                                    # the perpendicular
        if nx + ny > 0:                                     # make s = -1 the top-left (lit) side
            nx, ny = -nx, -ny
        for y in range(N):
            for x in range(N):
                px, py = x + 0.5 - ax, y + 0.5 - ay
                along = px * ux + py * uy
                across = px * nx + py * ny
                t = along / length
                if t < 0:
                    if not round_a or math.hypot(px, py) > radius: continue
                elif t > 1:
                    if not round_b or math.hypot(x + 0.5 - bx, y + 0.5 - by) > radius: continue
                elif abs(across) > radius:
                    continue
                self.put(x, y, paint(t, across / radius))

    def disc(self, cx, cy, rx, ry, paint):
        """An ellipse; paint(dx, dy, r) with dx, dy in -1..1 and r the normalised radius."""
        for y in range(N):
            for x in range(N):
                dx, dy = (x + 0.5 - cx) / rx, (y + 0.5 - cy) / ry
                r = math.hypot(dx, dy)
                if r <= 1.0:
                    self.put(x, y, paint(dx, dy, r))

    # ---- finishing -----------------------------------------------------------------------------------------------
    def outline(self, base=None):
        """A selective outline: every empty pixel next to the icon takes a dark version of its neighbour."""
        out = []
        for y in range(N):
            for x in range(N):
                if self.px[y][x] is not None: continue
                nb = [self.get(x + dx, y + dy) for dx, dy in ((0, 1), (1, 0), (-1, 0), (0, -1))]
                nb = [c for c in nb if c is not None]
                if nb:
                    c = min(nb, key=lambda c: sum(c))
                    out.append((x, y, base or darker(c, 0.32)))
        for x, y, c in out:
            self.px[y][x] = c

    def image(self):
        img = Image.new('RGBA', (N, N), (0, 0, 0, 0))
        for y in range(N):
            for x in range(N):
                if self.px[y][x] is not None:
                    img.putpixel((x, y), self.px[y][x] + (255,))
        return img


# ------------------------------------------------------------------------------------------------------- materials

def ramp(s, colors, cuts):
    """colors[i] for the band of s (-1..1) below cuts[i]; the last colour above them all."""
    for c, cut in zip(colors, cuts):
        if s < cut: return c
    return colors[-1]


GLASS = [rgb('#e9f6fa'), rgb('#b9d9e3'), rgb('#9cc3d0'), rgb('#86afbd'), rgb('#5f8796')]
GLASS_CUTS = [-0.62, -0.2, 0.35, 0.7]
CORK = [rgb('#d9a46a'), rgb('#b77d45'), rgb('#9a6434'), rgb('#7a4a24')]
STEEL = [rgb('#f4f6f7'), rgb('#c6cdd1'), rgb('#9aa4aa'), rgb('#6a757c')]
AMBER = [rgb('#ffe08a'), rgb('#f4b934'), rgb('#d98e1c'), rgb('#9c5a10')]
BLACK = [rgb('#5a5d60'), rgb('#3a3c3f'), rgb('#2a2b2e'), rgb('#1b1c1e')]
CUTS4 = [-0.45, 0.15, 0.6]


def liquid(colors):
    """A liquid inside glass: a bright rim on the lit side, the liquid's own ramp, a dark far wall."""
    def paint(s):
        if s < -0.8: return GLASS[1]
        if s > 0.72: return mix(colors[3], GLASS[4], 0.35)
        return ramp(s, colors, [-0.45, 0.2, 0.5])
    return paint


BLOOD = [rgb('#e0545a'), rgb('#b4202c'), rgb('#8a141f'), rgb('#5c0b14')]
DNA_FLUID = [rgb('#3fb8d4'), rgb('#1a86a6'), rgb('#126a88'), rgb('#0a4a62')]
EMBRYO_FLUID = [rgb('#ffe2c4'), rgb('#f4b98a'), rgb('#dc9566'), rgb('#b06c45')]

# the diagonal every tube and syringe lies on: from the bottom left (A) to the top right (B)
DIAG_A, DIAG_B = (5.0, 27.0), (27.0, 5.0)


def at(t):
    return DIAG_A[0] + (DIAG_B[0] - DIAG_A[0]) * t, DIAG_A[1] + (DIAG_B[1] - DIAG_A[1]) * t


# ------------------------------------------------------------------------------------------------------- the icons

def test_tube(fill=None, fill_to=0.0, helix=False):
    """A corked test tube on the diagonal, rounded at the bottom left. fill: a liquid ramp up to fill_to (0..1)."""
    ic = Icon()
    a, b = at(0.04), at(0.80)
    paint_liquid = liquid(fill) if fill else None

    def tube(t, s):
        if fill and t < fill_to:
            if fill_to - 0.05 < t < fill_to and s < 0.5:   # the bright meniscus
                return mix(fill[0], rgb('#ffffff'), 0.35)
            return paint_liquid(s)
        return ramp(s, GLASS, GLASS_CUTS)

    ic.capsule(*a, *b, 4.2, tube, round_b=False)
    if helix:                                   # a double helix floating in the liquid, plotted pixel by pixel
        ax, ay = a
        ux, uy = (b[0] - ax) / math.hypot(b[0] - ax, b[1] - ay), (b[1] - ay) / math.hypot(b[0] - ax, b[1] - ay)
        nx, ny = -uy, ux
        length = math.hypot(b[0] - ax, b[1] - ay)
        steps = 200
        back, front, rungs = [], [], []
        for k in range(steps):
            d = 1.5 + (fill_to * length - 3.5) * k / steps
            ph = d * 0.62
            for strand, sign in ((0, 1), (1, -1)):
                off = sign * math.sin(ph) * 2.1
                x, y = ax + ux * d + nx * off, ay + uy * d + ny * off
                is_front = sign * math.cos(ph) > 0
                (front if is_front else back).append((int(x), int(y), strand))
            if abs(math.sin(ph)) > 0.8 and k % 7 == 0:
                for q in (-0.5, 0.0, 0.5):
                    off = math.sin(ph) * 2.1 * q
                    rungs.append((int(ax + ux * d + nx * off), int(ay + uy * d + ny * off)))
        for x, y in rungs: ic.put(x, y, rgb('#a6f3fb'))
        for x, y, st in back: ic.put(x, y, rgb('#7fd2e2') if st == 0 else rgb('#c49a3a'))
        for x, y, st in front: ic.put(x, y, rgb('#ffffff') if st == 0 else rgb('#ffd04a'))
    # the lip of the glass and the cork
    ic.capsule(*at(0.78), *at(0.83), 5.0, lambda t, s: ramp(s, GLASS, GLASS_CUTS), round_a=False, round_b=False)
    ic.capsule(*at(0.83), *at(0.97), 3.8, lambda t, s: ramp(s, CORK, CUTS4), round_a=False)
    # a glint on the glass
    for k in range(3):
        x, y = at(0.22 + 0.05 * k)
        ic.put(int(x - 2), int(y - 2), rgb('#ffffff'))
    ic.outline()
    return ic


def syringe(barrel_fill=None, fill_to=0.0, embryo=False, accent=STEEL, drop=False):
    """A syringe on the diagonal: thumb pad (bottom left), plunger, flange, glass barrel, hub and needle (top right)."""
    ic = Icon()
    paint_liquid = liquid(barrel_fill) if barrel_fill else None
    # needle and hub
    ic.capsule(*at(0.80), *at(1.02), 0.75, lambda t, s: STEEL[0] if s < 0 else STEEL[2], round_a=False)
    ic.capsule(*at(0.73), *at(0.81), 2.0, lambda t, s: ramp(s, accent, CUTS4), round_b=False, round_a=False)
    # the barrel: glass, with the plunger's rubber tip inside and maybe a liquid
    t0, t1 = 0.30, 0.74

    def barrel(t, s):
        u = t0 + (t1 - t0) * t
        if abs(s) > 0.78: return ramp(s, GLASS, [-0.9, -0.8, 0.85, 0.92])
        if u < 0.36: return ramp(s, BLACK, CUTS4)                       # the rubber plunger tip
        if barrel_fill and u < fill_to:
            if embryo:
                cx = (0.36 + fill_to) / 2
                if math.hypot((u - cx) * 9.0, s * 1.0) < 0.55: return rgb('#e8836a') if s < 0.1 else rgb('#b8503f')
            return paint_liquid(s)
        if 0.40 < u < 0.70 and abs(s) < 0.3 and int(u * 60) % 6 == 0:  # the scale marks
            return rgb('#6f8b96')
        return ramp(s, GLASS, GLASS_CUTS)

    ic.capsule(*at(t0), *at(t1), 3.6, barrel, round_a=False, round_b=False)
    # flange, plunger rod, thumb pad
    ic.capsule(*at(0.255), *at(0.315), 6.4, lambda t, s: ramp(s, accent, CUTS4), round_a=False, round_b=False)
    ic.capsule(*at(0.08), *at(0.27), 1.4, lambda t, s: STEEL[1] if s < 0 else STEEL[3], round_a=False, round_b=False)
    ic.capsule(*at(0.0), *at(0.085), 4.8, lambda t, s: ramp(s, accent, CUTS4), round_a=False, round_b=False)
    if drop:                                    # a drop of blood at the needle's tip
        x, y = at(1.02)
        for dx, dy, c in ((1, 0, BLOOD[1]), (1, 1, BLOOD[2]), (2, 1, BLOOD[3]), (2, 0, BLOOD[0])):
            ic.put(int(x) + dx, int(y) + dy, c)
    ic.outline()
    return ic


def storage_disc():
    """A data disc: silver with a rainbow sheen, an amber label ring and a dark hub."""
    ic = Icon()
    sheen = [rgb('#ffd6e6'), rgb('#d6f0ff'), rgb('#e6ffd6'), rgb('#fff2c4')]

    def paint(dx, dy, r):
        if r > 0.93: return rgb('#6f7880') if dx + dy > -0.3 else rgb('#b9c2c9')         # rim
        if r < 0.11: return None                                                            # the hole
        if r < 0.17: return rgb('#5d666d')
        if r < 0.27: return rgb('#8d969d') if dx + dy > 0 else rgb('#d8dee2')               # hub
        if r < 0.40: return mix(AMBER[1], AMBER[3], max(0.0, (dx + dy) * 0.6))              # label ring
        if r < 0.44: return rgb('#7c5a1e')
        base = mix(rgb('#e7ecef'), rgb('#9aa5ad'), (dx + dy + 1.4) / 2.8)
        angle = math.atan2(dy, dx)
        band = (math.sin(angle * 2 + 0.6) + 1) / 2                                         # two sheens across
        if band > 0.82:
            base = mix(base, sheen[int((r * 7) % 4)], 0.55)
        if -0.75 < dx - dy < -0.45 and dx < 0 and r > 0.55: base = rgb('#ffffff')          # the glint
        return base

    ic.disc(16, 16, 13.5, 13.5, paint)
    ic.outline()
    return ic


def nucleotides():
    """A round-bottomed, corked flask of A / T / G / C beads in four colours."""
    ic = Icon()
    beads = [rgb('#e8443a'), rgb('#3c7be8'), rgb('#3fbf5a'), rgb('#f2c230')]
    rnd = random.Random(7)
    grid = {}
    for y in range(N):
        for x in range(N):
            grid[(x, y)] = beads[rnd.randrange(4)]

    def body(dx, dy, r):
        if r > 0.86: return ramp(dx * 0.7 + dy * 0.7, GLASS, GLASS_CUTS)
        if dy > -0.25:                                                    # the beads fill the lower part
            x, y = int(16 + dx * 11.5), int(20 + dy * 10.5)
            if x % 3 == 2 or (y + (x // 3) % 2) % 3 == 2: return rgb('#5d7884') if dx + dy < 0.3 else rgb('#45606c')
            c = grid[(x // 3, (y + (x // 3) % 2) // 3)]
            first = x % 3 == 0 and (y + (x // 3) % 2) % 3 == 0
            c = mix(c, (255, 255, 255), 0.45) if first else c
            return mix(c, (0, 0, 0), max(0.0, (dx + dy) * 0.4))
        if dx < -0.35 and dy < -0.4: return GLASS[0]
        return ramp(dx * 0.6 + dy * 0.2, GLASS, GLASS_CUTS)

    ic.disc(16, 20, 11.5, 10.5, body)
    for y in range(5, 11):                                                # the neck
        for x in range(12, 21):
            s = (x - 16.5) / 4.5
            ic.put(x, y, ramp(s, GLASS, GLASS_CUTS))
    for y in range(2, 6):                                                 # the cork
        for x in range(11, 22):
            ic.put(x, y, ramp((x - 16.5) / 5.5, CORK, CUTS4))
    ic.put(13, 13, rgb('#ffffff')); ic.put(12, 14, rgb('#ffffff'))
    ic.outline()
    return ic


def peat_moss():
    """A clump of dark, fibrous peat topped with tufts of moss."""
    ic = Icon()
    rnd = random.Random(11)
    peat = [rgb('#7a5a3c'), rgb('#5e432b'), rgb('#47311f'), rgb('#33231a')]
    moss = [rgb('#b8e070'), rgb('#7fbf45'), rgb('#4f9530'), rgb('#336b22')]

    def lump(dx, dy, r):
        if dy < -0.15:
            return None
        n = rnd.random()
        c = ramp(dx * 0.5 + dy * 0.6 + (n - 0.5) * 0.5, peat, CUTS4)
        return mix(c, rgb('#2a1d14'), 0.5) if n < 0.08 else c

    ic.disc(16, 20, 13.0, 9.0, lump)
    # the moss: overlapping tufts along the top, lit from the top left
    for cx, cy, rr in ((8, 16, 5.0), (14, 13, 6.0), (21, 14, 5.5), (26, 18, 4.0), (11, 19, 4.0), (19, 18, 4.5)):
        for y in range(N):
            for x in range(N):
                d = math.hypot(x + 0.5 - cx, (y + 0.5 - cy) * 1.25)
                if d <= rr:
                    lx, ly = (x + 0.5 - cx) / rr, (y + 0.5 - cy) / rr
                    v = lx * 0.6 + ly * 0.8 + (rnd.random() - 0.5) * 0.45
                    ic.put(x, y, ramp(v, moss, [-0.5, 0.1, 0.55]))
    # a few blades sticking up
    for x, y0, h in ((10, 11, 3), (15, 7, 3), (22, 9, 3), (27, 14, 2)):
        for k in range(h):
            ic.put(x + (k == h - 1), y0 + k, moss[0] if k == 0 else moss[1])
    ic.outline()
    return ic


def hatched_egg():
    """The bottom half of a speckled egg with a jagged rim and a baby dinosaur peeking out."""
    ic = Icon()
    shell = [rgb('#fffaf0'), rgb('#efe3c8'), rgb('#d6c39c'), rgb('#a88f62')]
    rnd = random.Random(3)
    spots = {(rnd.randrange(N), rnd.randrange(N)) for _ in range(40)}

    def rim(x):                                   # the broken top edge: a zig-zag
        return 14 + (2 if (x // 3) % 2 else 0) + (1 if x % 3 == 1 else 0)

    def egg(dx, dy, r):
        return 'egg'

    ic.disc(16, 20, 11.5, 11.0, egg)
    # the baby's head and snout (behind the shell's rim, drawn first)
    baby = [rgb('#a7dc6a'), rgb('#76b845'), rgb('#4e8c2f'), rgb('#2f5e1d')]
    head = Icon()
    head.disc(15, 11, 6.5, 5.5, lambda dx, dy, r: ramp(dx * 0.6 + dy * 0.7, baby, CUTS4))
    head.disc(21, 13, 3.6, 2.6, lambda dx, dy, r: ramp(dx * 0.6 + dy * 0.7, baby, CUTS4))
    for y in range(N):
        for x in range(N):
            if head.px[y][x] is not None and y < rim(x) + 1:
                ic.px[y][x] = head.px[y][x]
    # the shell below the rim
    for y in range(N):
        for x in range(N):
            if ic.px[y][x] == 'egg':
                if y < rim(x):
                    ic.px[y][x] = None
                    continue
                dx, dy = (x + 0.5 - 16) / 11.5, (y + 0.5 - 20) / 11.0
                c = ramp(dx * 0.65 + dy * 0.55, shell, CUTS4)
                if y == rim(x): c = shell[0]                        # the broken edge catches the light
                if (x, y) in spots and y > rim(x) + 1: c = rgb('#9c7a4a') if dx + dy > 0 else rgb('#b89566')
                ic.px[y][x] = c
    # the eye, nostril and the dark inside of the shell at the rim's gaps
    ic.put(16, 9, rgb('#1a1a1a')); ic.put(17, 9, rgb('#1a1a1a')); ic.put(16, 8, rgb('#ffffff'))
    ic.put(23, 12, rgb('#2f5e1d'))
    for x in range(N):
        y = rim(x)
        if ic.get(x, y) is not None and ic.get(x, y - 1) is None and 6 < x < 26 and x % 3 == 2:
            ic.put(x, y + 1, rgb('#bfa77c'))
    ic.outline()
    return ic


def raptor_clicker():
    """A trainer's clicker: a rounded charcoal body held at an angle, the steel tongue on its face, an orange thumb
    button, and a steel ring for the lanyard at the top."""
    ic = Icon()
    body = [rgb('#6a6e74'), rgb('#44484e'), rgb('#2e3136'), rgb('#1c1e22')]
    a, b = (9.0, 24.0), (21.0, 11.0)
    ic.capsule(*a, *b, 6.2, lambda t, s: ramp(s, body, CUTS4))
    # the steel tongue: a raised plate along the face
    ic.capsule(*(10.5, 21.5), *(18.0, 13.5), 2.6, lambda t, s: ramp(s, STEEL, CUTS4), round_a=False, round_b=False)
    for k in range(3):                                         # its ribbed grip lines
        x, y = 12.0 + k * 2.2, 19.5 - k * 2.4
        ic.put(int(x), int(y), rgb('#6a757c'))
    # the orange thumb button near the base
    ic.disc(9.5, 23.5, 2.6, 2.6, lambda dx, dy, r: ramp(dx * 0.6 + dy * 0.7, AMBER, CUTS4))
    ic.put(8, 22, rgb('#fff3c0'))
    ic.outline()
    # the lanyard ring at the top
    for ang in range(0, 360, 12):
        x = 25.5 + 2.6 * math.cos(math.radians(ang))
        y = 5.5 + 2.6 * math.sin(math.radians(ang))
        ic.put(int(x), int(y), STEEL[0] if ang < 200 else STEEL[2])
    return ic


ICONS = {
    'empty_test_tube': lambda: test_tube(),
    'blood_sample': lambda: test_tube(BLOOD, 0.62),
    'dna': lambda: test_tube(DNA_FLUID, 0.70, helix=True),
    'empty_syringe': lambda: syringe(),
    'embryo_syringe': lambda: syringe(EMBRYO_FLUID, 0.72, embryo=True),
    'dna_extraction_syringe': lambda: syringe(accent=AMBER, drop=True),
    'storage_disc': storage_disc,
    'dna_nucleotides': nucleotides,
    'peat_moss': peat_moss,
    'hatched_egg': hatched_egg,
    'raptor_clicker': raptor_clicker,
}
DINOPARK = {'petri_dish': os.path.join(HERE, 'dinopark_items', 'petri_dish.png')}


def write():
    tex = os.path.join(ASSETS, 'textures/item')
    os.makedirs(tex, exist_ok=True)
    for name, make in ICONS.items():
        make().image().save(os.path.join(tex, name + '.png'))
    for name, src in DINOPARK.items():
        shutil.copyfile(src, os.path.join(tex, name + '.png'))
    for name in list(ICONS) + list(DINOPARK):
        with open(os.path.join(ASSETS, 'models/item', name + '.json'), 'w') as f:
            f.write('{\n  "parent": "minecraft:item/generated",\n  "textures": {\n    "layer0": "prehistoricreborn:item/%s"\n  }\n}\n' % name)
    print(len(ICONS) + len(DINOPARK), 'item icons written')


def preview(path):
    """Each icon at 8x (to check every pixel), 2x and 1x on a slot-coloured background."""
    names = list(ICONS) + list(DINOPARK)
    tex = os.path.join(ASSETS, 'textures/item')
    cell = 300
    sheet = Image.new('RGBA', (cell * 6, cell * ((len(names) + 5) // 6)), (139, 139, 139, 255))
    for i, n in enumerate(names):
        im = Image.open(os.path.join(tex, n + '.png')).convert('RGBA')
        x, y = (i % 6) * cell, (i // 6) * cell
        big = im.resize((im.width * (256 // im.width),) * 2, Image.NEAREST)
        sheet.alpha_composite(big, (x + 4, y + 4))
        for k, (bg, scale) in enumerate((((198, 198, 198), 2), ((55, 55, 55), 2))):
            tile = Image.new('RGBA', (36, 36), bg + (255,))
            small = im.resize((32, 32), Image.NEAREST) if im.width == 16 else im
            tile.alpha_composite(small.resize((32, 32), Image.NEAREST) if im.width != 32 else small, (2, 2))
            sheet.alpha_composite(tile, (x + 262, y + 4 + k * 40))
        # true size in a vanilla GUI at scale 2: 16 game pixels = 32 screen pixels -> the 32 px texture 1:1
        mini = im.resize((16, 16), Image.LANCZOS)
        tile = Image.new('RGBA', (18, 18), (139, 139, 139, 255))
        tile.alpha_composite(mini, (1, 1))
        sheet.alpha_composite(tile, (x + 262, y + 90))
    sheet.save(path)


if __name__ == '__main__':
    write()
    if '--preview' in sys.argv:
        preview(sys.argv[sys.argv.index('--preview') + 1])
