"""3D item models of the genetics lab: every item is a real model built from elements (no flat sprites).

usage (from the repository root):  python tools/lab_art/items3d.py
writes assets/prehistoricreborn/models/item/<item>.json and the item material textures in
assets/prehistoricreborn/textures/item/model/<material>.png (the flat sprites in textures/item/ stay as particle
textures and for anything that wants an icon).

Round glassware is built from octagonal prisms (two axis-aligned slabs and two slabs turned 45 degrees: Minecraft
models can only turn elements in 22.5-degree steps around one axis). Glass is translucent, so the liquid inside
shows through. Each item picks a display preset (how it sits in the inventory, the hand, on the ground and in item
frames), chosen so it still reads at 16 x 16.
"""
import json
import re
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pixel import Canvas, BRASS, COPPER, IRON, OAK, PARCH, LIQUID, AMETHYST, EMERALD, DIAMOND, REDSTONE

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
ASSETS = os.path.join(ROOT, 'src/main/resources/assets/prehistoricreborn')
TEX = os.path.join(ASSETS, 'textures/item/model')
NS = 'prehistoricreborn'
EPS = 0.002


# ================================================================================================ materials

def flat(name, base, light=None, dark=None, noise=0.0, seed=1, alpha=255):
    """A material: a top-lit vertical gradient (light top rows, dark bottom rows) with a touch of grain."""
    c = Canvas(seed=seed)
    light = light or base
    dark = dark or base
    for y in range(16):
        t = y / 15.0
        col = tuple(int(light[i] * (1 - t) + dark[i] * t) if t < 0.5 else int(base[i] * (1 - (t - 0.5) * 2) + dark[i] * ((t - 0.5) * 2))
                    for i in range(3))
        if t < 0.5:
            col = tuple(int(light[i] * (1 - t * 2) + base[i] * t * 2) for i in range(3))
        for x in range(16):
            v = col
            if noise and c.rng.random() < noise:
                k = c.rng.choice([-1, 1]) * 10
                v = tuple(max(0, min(255, a + k)) for a in col)
            c.set(x, y, v, alpha)
    return c


def glass_mat():
    c = Canvas(seed=2)
    for y in range(16):
        for x in range(16):
            c.set(x, y, (196, 226, 228), 105)
    for x in range(16):
        c.set(x, 0, (236, 250, 250), 150)
        c.set(x, 15, (150, 186, 190), 120)
    for y in range(2, 14):                          # a vertical highlight streak
        c.set(4, y, (250, 255, 255), 170)
        c.set(5, y, (236, 250, 250), 110)
    return c


def liquid_mat(name):
    m, l, h = LIQUID[name]
    c = flat(name, l, h, m, noise=0.05, seed=sum(map(ord, name)))
    for x in range(16):
        c.set(x, 0, tuple(min(255, v + 30) for v in h))
    return c


def icon_gel():
    c = Canvas(seed=3)
    c.rect(0, 0, 15, 15, (170, 204, 196))
    for lane in range(4):
        x0 = 1 + lane * 4
        for band in range(5):
            y = 2 + band * 3 + (lane * 7 + band) % 2
            col = LIQUID['teal'][1] if (lane + band) % 3 else LIQUID['amber'][2]
            c.hline(x0, x0 + 2, y, col)
    return c


def icon_cover(color, emblem):
    c = Canvas(seed=5)
    c.rect(0, 0, 15, 15, color)
    dark = tuple(int(v * 0.7) for v in color)
    for x in range(16):
        c.set(x, 0, dark); c.set(x, 15, dark)
    for y in range(16):
        c.set(0, y, dark); c.set(15, y, dark)
    c.frame(2, 2, 13, 13, BRASS, 4)
    if emblem == 'helix':
        for y in range(4, 12):
            dx = round(math.sin((y - 4) / 8 * math.pi * 2) * 2.5)
            c.set(8 + dx, y, BRASS[5]); c.set(8 - dx - 1, y, BRASS[4])
    else:                                            # an egg with a fossil footprint
        for y in range(16):
            for x in range(16):
                dx, dy = (x - 7.5) / 3.2, (y - 8) / 4.3
                if dx * dx + dy * dy <= 1:
                    c.set(x, y, BRASS[4])
        c.set(7, 9, dark); c.set(8, 9, dark); c.set(6, 7, dark); c.set(9, 7, dark); c.set(7, 6, dark)
    for (x, y) in ((1, 1), (14, 1), (1, 14), (14, 14)):
        c.set(x, y, BRASS[5])
    return c


def icon_pages():
    c = Canvas(seed=6)
    for y in range(16):
        c.hline(0, 15, y, PARCH[3] if y % 2 == 0 else PARCH[2])
    return c


def icon_tape():
    c = Canvas(seed=7)
    c.rect(0, 0, 15, 15, PARCH[3])
    for x in range(1, 16, 3):
        for y in (3, 7, 11):
            if (x * 7 + y) % 5 > 1:
                c.set(x, y, (90, 70, 48))
    return c


def icon_label():
    c = Canvas(seed=8)
    c.rect(0, 0, 15, 15, PARCH[3])
    for y in (4, 7, 10):
        c.hline(2, 13 - (y % 3) * 2, y, (110, 86, 60))
    c.frame(0, 0, 15, 15, PARCH, 2)
    return c


def icon_mould():
    c = Canvas(seed=9)
    clay = (176, 120, 96)
    c.rect(0, 0, 15, 15, clay)
    for y in range(16):
        for x in range(16):
            dx, dy = (x - 7.5) / 4.0, (y - 7.5) / 5.6
            d = dx * dx + dy * dy
            if d <= 1:
                c.set(x, y, (140, 90, 70) if d > 0.55 else (120, 76, 60))
    return c


def icon_meat():
    c = Canvas(seed=10)
    c.rect(0, 0, 15, 15, (170, 58, 52))
    for _ in range(18):
        x, y = c.rng.randint(0, 14), c.rng.randint(0, 15)
        c.hline(x, x + 1, y, (220, 150, 140))
    c.frame(0, 0, 15, 15, [(120, 40, 36)] * 6, 3)
    return c


def icon_fish():
    c = Canvas(seed=11)
    for y in range(16):
        c.hline(0, 15, y, (120, 130, 140) if y < 7 else (186, 192, 196))
    for x in range(2, 15, 3):
        for y in range(1, 6, 2):
            c.set(x + (y % 2), y, (96, 104, 114))
    return c


def icon_leaf():
    c = Canvas(seed=12)
    for y in range(16):
        for x in range(16):
            vein = x == 7 or abs(x - 7) == (15 - y) // 3
            c.set(x, y, (70, 120, 46) if not vein else (110, 160, 70))
    return c


def materials():
    mats = {
        'glass': glass_mat(),
        'brass': flat('brass', BRASS[3], BRASS[5], BRASS[1], 0.06, 11),
        'brass_dark': flat('brass_dark', BRASS[2], BRASS[3], BRASS[0], 0.06, 12),
        'copper': flat('copper', COPPER[3], COPPER[5], COPPER[1], 0.06, 13),
        'iron': flat('iron', IRON[3], IRON[5], IRON[1], 0.05, 14),
        'steel': flat('steel', (190, 196, 204), (236, 240, 246), (130, 136, 146), 0.0, 15),
        'cork': flat('cork', (140, 100, 60), (170, 128, 82), (100, 70, 40), 0.25, 16),
        'clay': flat('clay', (176, 120, 96), (204, 152, 124), (130, 84, 66), 0.12, 17),
        'parchment': flat('parchment', PARCH[3], PARCH[4], PARCH[1], 0.08, 18),
        'oak': flat('oak', OAK[3], OAK[4], OAK[1], 0.2, 19),
        'leather': flat('leather', (110, 52, 34), (140, 70, 46), (76, 34, 22), 0.1, 20),
        'leather_green': flat('leather_green', (46, 84, 56), (64, 110, 72), (28, 56, 36), 0.1, 21),
        'felt': flat('felt', (120, 34, 30), (150, 50, 44), (84, 22, 20), 0.15, 22),
        'egg': flat('egg', (226, 214, 186), (244, 236, 214), (190, 176, 146), 0.1, 23),
        'embryo': flat('embryo', (206, 128, 116), (230, 160, 146), (160, 90, 80), 0.0, 24),
        'bone': flat('bone', (226, 218, 196), (244, 240, 226), (186, 176, 150), 0.05, 25),
        'crystal': flat('crystal', AMETHYST[1], AMETHYST[2], AMETHYST[0], 0.1, 26),
        'emerald': flat('emerald', EMERALD[1], EMERALD[2], EMERALD[0], 0.0, 27),
        'diamond': flat('diamond', DIAMOND[1], DIAMOND[2], DIAMOND[0], 0.0, 28),
        'carrot': flat('carrot', (220, 120, 40), (240, 160, 70), (170, 80, 20), 0.1, 29),
        'kelp': flat('kelp', (60, 104, 50), (90, 140, 70), (36, 70, 30), 0.15, 30),
        'twine': flat('twine', (190, 160, 110), (214, 190, 140), (150, 120, 76), 0.3, 31),
        'redstone': flat('redstone', REDSTONE[1], REDSTONE[2], REDSTONE[0], 0.0, 32),
        'peat': flat('peat', (74, 52, 34), (96, 70, 46), (50, 34, 22), 0.3, 34),
        'gel': icon_gel(), 'cover_book': icon_cover((96, 44, 30), 'helix'),
        'cover_handbook': icon_cover((44, 82, 54), 'egg'), 'pages': icon_pages(), 'tape': icon_tape(), 'label': icon_label(),
        'mould': icon_mould(), 'meat': icon_meat(), 'fish': icon_fish(), 'leaf': icon_leaf(),
    }
    import handbook_art
    mats.update(handbook_art.all_textures())
    for name in ('blood', 'murk', 'teal', 'green', 'gold', 'cream', 'red', 'violet', 'amber'):
        mats['liquid_' + name] = liquid_mat(name)
    clear = Canvas(seed=33)                         # see-through nutrient fluid (the embryo jar)
    for y in range(16):
        for x in range(16):
            clear.set(x, y, (214, 150, 60) if y else (240, 190, 100), 110 if y else 160)
    mats['liquid_clear_amber'] = clear
    return mats


ICONS = {'gel', 'cover_book', 'cover_handbook', 'tape', 'label', 'mould', 'meat', 'fish', 'leaf'}
TRANSLUCENT = {'glass', 'liquid_clear_amber'}


# ================================================================================================ shapes

class Model:
    def __init__(self):
        self.elements = []
        self.used = set()

    def box(self, f, t, mat, rot=None, faces=None, name=None):
        """mat: a material name for every face, or a dict face -> material ('rest' for the others)."""
        if isinstance(mat, str):
            mat = {'rest': mat}
        fd = {}
        for face in faces or ('north', 'south', 'east', 'west', 'up', 'down'):
            m = mat.get(face, mat.get('rest'))
            if m is None:
                continue
            uv = None
            if isinstance(m, tuple):                # (material, explicit uv)
                m, uv = m
            self.used.add(m)
            entry = {'texture': '#' + m}
            if uv:
                entry['uv'] = [round(v, 3) for v in uv]
            elif m in ICONS:
                entry['uv'] = [0, 0, 16, 16]
            fd[face] = entry
        e = {'from': [round(v, 3) for v in f], 'to': [round(v, 3) for v in t], 'faces': fd}
        if rot:
            axis, angle, origin = rot
            e['rotation'] = {'angle': angle, 'axis': axis, 'origin': [round(v, 3) for v in origin]}
        if name:
            e['name'] = name
        self.elements.append(e)

    def cyl(self, cx, cz, r, y0, y1, mat, top=None, bottom=None, name=None):
        """An octagonal prism (radius r to its flats) standing on y0: 2 straight + 2 diagonal slabs.
        Glass is built as a single-layer shell instead (see glass_cyl), so it stays see-through."""
        if mat in TRANSLUCENT:
            self.glass_cyl(cx, cz, r, y0, y1, name, mat)
            if mat != 'glass':
                f = r * 0.72
                self.box([cx - f, y1, cz - f], [cx + f, y1, cz + f], mat, faces=('up',))   # liquid surface
            return
        w = r * math.tan(math.radians(22.5))
        sides = {'rest': mat, 'up': top or mat, 'down': bottom or mat}
        k = len(self.elements)
        self.box([cx - r, y0, cz - w], [cx + r, y1, cz + w], sides, name=name)
        self.box([cx - w, y0 + EPS, cz - r], [cx + w, y1 - EPS, cz + r], sides)
        self.box([cx - r, y0 + 2 * EPS, cz - w], [cx + r, y1 - 2 * EPS, cz + w], sides, rot=('y', 45, (cx, y0, cz)))
        self.box([cx - w, y0 + 3 * EPS, cz - r], [cx + w, y1 - 3 * EPS, cz + r], sides, rot=('y', 45, (cx, y0, cz)))

    def glass_cyl(self, cx, cz, r, y0, y1, name=None, mat='glass'):
        """Eight outward-facing glass walls (four straight, four turned 45 degrees) and a floor: one layer of glass
        wherever you look, so liquids inside show through (overlapping translucent slabs would turn opaque)."""
        w = r * math.tan(math.radians(22.5))
        for rot in (None, ('y', 45, (cx, y0, cz))):
            self.box([cx - w, y0, cz - r], [cx + w, y1, cz - r], mat, rot=rot, faces=('north',), name=name)
            self.box([cx - w, y0, cz + r], [cx + w, y1, cz + r], mat, rot=rot, faces=('south',))
            self.box([cx - r, y0, cz - w], [cx - r, y1, cz + w], mat, rot=rot, faces=('west',))
            self.box([cx + r, y0, cz - w], [cx + r, y1, cz + w], mat, rot=rot, faces=('east',))
        f = r * 0.72
        self.box([cx - f, y0, cz - f], [cx + f, y0, cz + f], mat, faces=('down',))

    def json(self, display, translucent=None):
        textures = {m: f'{NS}:item/model/{m}' for m in sorted(self.used)}
        textures['particle'] = textures[sorted(self.used)[0]]
        m = {'parent': 'minecraft:block/block', 'gui_light': 'side',
             'textures': textures, 'elements': self.elements, 'display': DISPLAY[display]}
        if translucent if translucent is not None else (self.used & TRANSLUCENT):
            m['render_type'] = 'minecraft:translucent'
        else:
            m['render_type'] = 'minecraft:cutout'
        return m


# ------------------------------------------------------------------------------------------------ display presets
def disp(gui_rot, gui_scale, gui_tr=(0, 0, 0), hand=(0, 30, 0), hand_scale=0.45, hand_tr=(0, 2, 0)):
    return {
        'gui': {'rotation': list(gui_rot), 'translation': list(gui_tr), 'scale': [gui_scale] * 3},
        'ground': {'rotation': [0, 0, 0], 'translation': [0, 2, 0], 'scale': [0.4] * 3},
        'fixed': {'rotation': [0, 180, 0], 'translation': [0, 0, 0], 'scale': [0.7] * 3},
        'head': {'rotation': [0, 180, 0], 'translation': [0, 12, 0], 'scale': [0.8] * 3},
        'thirdperson_righthand': {'rotation': [75 + hand[0], 45 + hand[1], hand[2]], 'translation': [0, 2.5, 1], 'scale': [hand_scale * 0.85] * 3},
        'thirdperson_lefthand': {'rotation': [75 + hand[0], 45 + hand[1], hand[2]], 'translation': [0, 2.5, 1], 'scale': [hand_scale * 0.85] * 3},
        'firstperson_righthand': {'rotation': [hand[0], 45 + hand[1], hand[2]], 'translation': list(hand_tr), 'scale': [hand_scale] * 3},
        'firstperson_lefthand': {'rotation': [hand[0], 225 + hand[1], hand[2]], 'translation': list(hand_tr), 'scale': [hand_scale] * 3},
    }


DISPLAY = {
    # glassware standing upright, seen a little from above
    'upright': disp((22, 145, 0), 1.0, (0, 0, 0)),
    'upright_small': disp((22, 145, 0), 1.25, (0, 0, 0)),
    # tools modelled along Y, laid diagonally like vanilla tools
    'tool': disp((0, 25, -45), 1.05, (0, 0, 0), hand=(0, 0, -20), hand_scale=0.6, hand_tr=(1, 3, 1)),
    # flat things seen from a 3/4 view (books, dishes, plates, boxes)
    'flat': disp((30, 225, 0), 0.82, (0, 0, 0)),
    'flat_big': disp((30, 225, 0), 0.7, (0, 0, 0)),
    # the handbook: lying on its back, seen from above its tail edge with the spine to the left (as its reference art)
    'handbook': disp((58, 24, -20), 0.839, (0.94, 3.31, 0), hand=(0, 0, 0), hand_scale=0.5, hand_tr=(0, 3, 1)),
    'flat_plate': disp((40, 225, 0), 1.0, (0, 1.5, 0)),
    'dish_s': disp((35, 225, 0), 1.3, (0, 2.5, 0)),
    'dish_m': disp((35, 225, 0), 1.1, (0, 2.0, 0)),
    'dish_l': disp((35, 225, 0), 0.95, (0, 1.5, 0)),
    'dish_g': disp((35, 225, 0), 0.85, (0, 1.0, 0)),
}


# ================================================================================================ the items

def handbook(m):
    """The Paleontologist's Handbook, after the user's reference art (ref/handbook_reference.png, unwarped into its
    textures by handbook_art.py): a thick leather book lying cover up, its spine along -x and its tail edge toward
    +z. The square boards overhang a deep page block; the thick, rounded spine bulges past the boards (each step split
    at mid-height so the spine texture runs from the cover round to the middle of the spine, mirrored below), with two
    wide, raised orange bands wrapping over it onto the covers; orange corner pieces on the back board (the front
    board's steel caps, the border, the relief and the moss are in the cover texture); a red ribbon hanging out of the tail by the spine;
    moss hanging over the tail onto the pages."""
    X0, X1, Z0, Z1 = 3.0, 15.4, 1.8, 14.2             # the boards: 12.4 x 12.4, square like the reference's
    YP = 4.8                                          # top of the page block
    top = YP + 0.8
    E, L, G, T = 'handbook_edge', 'handbook_leather', 'handbook_gold', 'handbook_steel'
    m.box([X0, 0, Z0], [X1, 0.8, Z1], {'rest': E, 'down': E}, name='back board')
    m.box([3.2, 0.8, Z0 + 0.4], [X1 - 0.45, YP, Z1 - 0.4], {'rest': ('handbook_pages', [0, 0, 16, 16]), 'up': None,
                                                            'down': None}, name='page block')
    m.box([X0, YP, Z0], [X1, top, Z1], {'rest': E, 'up': ('handbook_cover', [0, 0, 16, 16]), 'down': None},
          name='front board')
    mid = top / 2
    za, zb = Z0 - 0.1, Z1 + 0.1

    def spine_step(x0, x1, inset, name=None):
        m.box([x0, inset - 0.3, za], [x1, mid, zb], {'rest': L, 'west': (L, [0, 16, 16, 0])}, name=name)
        m.box([x0, mid, za], [x1, top + 0.3 - inset, zb], {'rest': L, 'west': (L, [0, 0, 16, 16])})
    spine_step(2.5, 3.3, 0.0, 'spine')
    spine_step(2.0, 2.5, 0.45)
    spine_step(1.6, 2.0, 1.1)
    spine_step(1.4, 1.6, 1.9)
    # two wide, raised bands round the spine, wrapping over onto both covers (where the reference has them)
    for a, b in ((0.165, 0.29), (0.665, 0.815)):
        z0, z1 = za + (zb - za) * a, za + (zb - za) * b
        m.box([2.3, -0.5, z0], [3.5, top + 0.5, z1], G, name='spine band')
        m.box([1.8, -0.05, z0], [2.3, top + 0.05, z1], G)
        m.box([1.4, 0.65, z0], [1.8, top - 0.65, z1], G)
        m.box([1.2, 1.5, z0], [1.4, top - 1.5, z1], G)
        m.box([3.5, top, z0], [4.3, top + 0.25, z1], G, name='band over the cover')
        m.box([3.5, -0.25, z0], [4.3, 0.0, z1], G)
    # orange leather corner pieces on the back board's fore-edge corners, as in the reference (the front board's
    # steel caps are in the cover art)
    for head in (True, False):
        def zz(a, b):
            return (Z0 - 0.15 + a, Z0 - 0.15 + b) if head else (Z1 + 0.15 - b, Z1 + 0.15 - a)
        m.box([X1 - 2.0, -0.25, zz(0, 3.6)[0]], [X1 + 0.15, 0.95, zz(0, 3.6)[1]], G, name='corner piece')
        m.box([X1 - 3.8, -0.25, zz(0, 2.0)[0]], [X1 - 2.0, 0.95, zz(0, 2.0)[1]], G)
    # the ribbon, about an eighth of the book wide: out of the bottom of the pages by the spine, hanging straight down
    # past the back board (tilted on the model so it hangs plumb in the inventory view), its end forked
    R = 'handbook_ribbon'
    m.box([4.2, 0.8, Z1 - 0.5], [5.9, 1.0, Z1 + 0.15], R, name='ribbon')
    m.box([4.2, -3.4, Z1 + 0.15], [5.9, 1.0, Z1 + 0.3], {'rest': (R, [0, 11.0, 1.7, 16]), 'up': R, 'down': R},
          rot=('z', 22.5, (5.05, 1.0, Z1 + 0.2)))
    # moss hanging over the tail edge onto the pages, below the cover's moss by the spine
    HM = 'handbook_moss_hanging'
    m.box([5.6, 1.4, Z1 + 0.05], [8.6, top + 0.15, Z1 + 0.2], {'south': (HM, [0, 0, 16, 12]), 'north': (HM, [16, 0, 0, 12])},
          name='hanging moss')


def tube(m, liquid=None, level=8.0, label=False, r=2.2, cx=8, cz=8, base=1.0, top=12.0):
    m.cyl(cx, cz, r, base, top, 'glass', name='tube')
    if liquid:
        m.cyl(cx, cz, r - 0.55, base + 0.3, level, 'liquid_' + liquid, name='contents')
    if label:
        m.cyl(cx, cz, r + 0.12, 5.2, 8.0, 'parchment', top='parchment', name='label')
    m.cyl(cx, cz, r + 0.35, top - 0.9, top, 'brass', name='rim')
    m.cyl(cx, cz, r - 0.4, top, top + 2.6, 'cork', name='cork')


def bottle(m, liquid):
    m.cyl(8, 8, 3.2, 0.0, 8.6, 'glass', name='body')
    m.cyl(8, 8, 2.6, 0.3, 7.6, 'liquid_' + liquid)
    m.cyl(8, 8, 3.32, 2.2, 6.0, 'label', top='parchment', bottom='parchment', name='label')
    m.cyl(8, 8, 2.2, 8.6, 9.6, 'glass', name='shoulder')
    m.cyl(8, 8, 1.3, 9.6, 11.8, 'glass', name='neck')
    m.cyl(8, 8, 1.7, 11.0, 13.6, 'brass', top='brass_dark', name='cap')


def build():
    items = {}

    def add(name, display, fn, **kw):
        m = Model()
        fn(m)
        items[name] = (m, display, kw)

    # ---- sampling
    def syringe(liquid):
        def f(m):
            m.box([7.75, 0, 7.75], [8.25, 4.2, 8.25], 'steel', name='needle')
            m.cyl(8, 8, 1.0, 4.0, 5.4, 'brass', name='hub')
            m.cyl(8, 8, 1.8, 5.4, 12.0, 'glass', name='barrel')
            if liquid:
                m.cyl(8, 8, 1.25, 5.6, 9.4, 'liquid_' + liquid, name='contents')
            m.cyl(8, 8, 1.3, 9.4, 10.0, 'iron', name='plunger seal')
            m.box([4.2, 12.0, 7.2], [11.8, 12.8, 8.8], 'brass', name='finger flange')
            m.box([7.5, 12.8, 7.5], [8.5, 15.0, 8.5], 'steel', name='plunger rod')
            m.box([6.3, 15.0, 7.4], [9.7, 15.8, 8.6], 'brass', name='thumb ring bottom')
            m.box([6.3, 15.8, 7.4], [7.0, 17.4, 8.6], 'brass', name='thumb ring side')
            m.box([9.0, 15.8, 7.4], [9.7, 17.4, 8.6], 'brass', name='thumb ring side')
            m.box([6.3, 17.4, 7.4], [9.7, 18.0, 8.6], 'brass', name='thumb ring top')
        return f
    add('dna_extraction_syringe', 'tool', syringe('blood'))
    add('empty_test_tube', 'upright_small', lambda m: tube(m))
    add('blood_sample', 'upright_small', lambda m: tube(m, 'blood', 8.5))


    # ---- DNA
    def spool(m):
        m.cyl(8, 8, 5.4, 0.0, 0.8, 'brass', name='flange')
        m.cyl(8, 8, 4.5, 0.8, 4.4, 'tape', top='parchment', name='paper coil')
        m.cyl(8, 8, 5.4, 4.4, 5.2, 'brass', name='flange')
        m.cyl(8, 8, 1.3, 0.0, 5.8, 'iron', name='hub')
        m.box([12.0, 1.2, 7.4], [15.6, 4.0, 7.7], {'rest': 'tape'}, name='loose tape')
    add('storage_disc', 'flat', spool)
    add('dna_nucleotides', 'upright', lambda m: bottle(m, 'amber'))
    def purified(m):
        tube(m, 'teal', 9.5, base=2.0)
        m.box([3, 0, 5], [13, 1, 11], 'brass_dark', name='stand base')
        m.box([3.5, 1, 7.4], [4.7, 9, 8.6], 'brass', name='post')
        m.box([11.3, 1, 7.4], [12.5, 9, 8.6], 'brass', name='post')
        m.box([3.5, 8, 7.4], [12.5, 9, 8.6], 'brass', name='cross bar')
    add('dna', 'upright', purified)

    # ---- embryos and eggs
    def petri(m):
        m.cyl(8, 8, 6.0, 0.0, 0.6, 'glass', top='glass', name='dish base')
        m.cyl(8, 8, 5.4, 0.6, 1.2, 'liquid_cream', name='agar')
        m.glass_cyl(8, 8, 6.0, 0.6, 2.0, name='dish wall')
    add('petri_dish', 'flat_plate', petri)
    add('empty_syringe', 'tool', syringe(None))
    add('embryo_syringe', 'tool', syringe('teal'))

    def peat(m):
        m.box([3, 0, 3], [13, 4.0, 13], {'up': 'kelp', 'rest': 'peat'}, name='peat block')
        m.box([4, 4.0, 5], [9, 5.2, 10], 'kelp', name='moss tuft')
        m.box([9, 4.0, 8], [12, 4.8, 12], 'kelp', name='moss tuft')
    add('peat_moss', 'flat', peat)

    def hatched(m):
        # an egg profile in slices (round, not stepped), the top broken off with a jagged rim, the hatchling peeking out
        for k, (y0, y1, r) in enumerate(((0.0, 0.8, 2.6), (0.8, 2.0, 3.5), (2.0, 4.6, 4.0), (4.6, 6.4, 3.7), (6.4, 7.4, 3.2))):
            m.box([8 - r, y0, 8 - r], [8 + r, y1, 8 + r], 'egg', name='shell' if k == 0 else None)
        for x0, z0, h in ((4.8, 4.8, 8.4), (9.6, 4.8, 8.0), (4.8, 9.6, 7.9), (9.8, 9.8, 8.6), (7.4, 4.8, 7.8)):
            m.box([x0, 7.4, z0], [x0 + 1.6, h, z0 + 1.6], 'egg', name='jagged rim')
        m.box([6.6, 6.4, 6.6], [9.6, 9.6, 9.4], 'embryo', name='hatchling head')
        m.box([9.6, 7.6, 7.2], [11.2, 8.6, 8.8], 'embryo', name='snout')
        m.box([9.2, 8.6, 6.5], [9.7, 9.1, 7.0], 'iron', name='eye')
        m.box([2.0, 0.0, 10.0], [4.6, 1.6, 12.6], 'egg', rot=('y', 22.5, (3.3, 0.0, 11.3)), name='shell piece')
    add('hatched_egg', 'upright', hatched)

    add('paleontologists_handbook', 'handbook', handbook)

    return items


# the lab items are flat 32 x 32 icons now (tools/lab_art/icons.py); only the handbook keeps a 3D model here
FLAT_ICONS = {'dna_extraction_syringe', 'empty_test_tube', 'blood_sample', 'storage_disc', 'dna_nucleotides', 'dna',
              'petri_dish', 'empty_syringe', 'embryo_syringe', 'peat_moss', 'hatched_egg'}


def main():
    os.makedirs(TEX, exist_ok=True)
    items = {k: v for k, v in build().items() if k not in FLAT_ICONS}
    used = set()
    for m, display, kw in items.values():
        used |= set(re.findall(r'item/model/([a-z_]+)', json.dumps(m.json(display))))
    for f in os.listdir(TEX):                       # materials no model uses any more
        if f.endswith('.png') and f[:-4] not in used:
            os.remove(os.path.join(TEX, f))
    for name, c in materials().items():
        if name in used:
            c.save(os.path.join(TEX, name + '.png'))
    for name, (m, display, kw) in items.items():
        path = os.path.join(ASSETS, 'models/item', name + '.json')
        with open(path, 'w') as f:
            json.dump(m.json(display), f, indent=1)
            f.write('\n')
    print(len(items), '3D item models written')


if __name__ == '__main__':
    main()
