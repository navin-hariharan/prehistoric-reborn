"""The lab machines' menus: a jungle-research-station look, drawn pixel by pixel from layout.py.

usage (from the repository root):  python tools/lab_art/menus.py [--preview out.png]
writes assets/prehistoricreborn/textures/gui/lab/menu_<screen>.png (one per screen, 176 x 194 on a 256 x 256 sheet)
and menu_sprites.png (progress fills, the incubator's bar and slider knob, the mode button, the slot hints).

The look: dark olive steel with a bevelled frame, a jungle-green title bar over yellow-and-black hazard stripes, a
recessed machine panel with corner rivets, sunken slots (amber rims for outputs, straw rims for the incubator's
eggs), amber progress arrows, and a green-on-black status screen. No logos or brand marks.
"""
import os
import random
import sys

from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import layout as L

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
ASSETS = os.path.join(ROOT, 'src/main/resources/assets/prehistoricreborn')
OUT = os.path.join(ASSETS, 'textures/gui/lab')


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def mix(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3)) + (255,)


# ------------------------------------------------------------------------------------------------------- palette
OUTLINE = rgb('#0a0d09')
BODY = rgb('#36402f')
BODY_HI = rgb('#5f6e54')
BODY_LO = rgb('#1e251a')
HEADER_TOP, HEADER_BOTTOM = rgb('#25472c'), rgb('#17301c')
HEADER_HI, HEADER_LO = rgb('#3a6a44'), rgb('#0d1c10')
STRIPE_Y, STRIPE_K = rgb('#e2b13c'), rgb('#211f19')
PANEL = rgb('#434e3b')
PANEL_HI, PANEL_LO = rgb('#66755b'), rgb('#232b1f')
RIVET_HI, RIVET_LO, RIVET = rgb('#a9b69a'), rgb('#1f251b'), rgb('#6c7a61')
SLOT = {'normal': (rgb('#161b13'), rgb('#71806a'), rgb('#262d22')),
        'output': (rgb('#4b3310'), rgb('#e6b247'), rgb('#2d2a1c')),
        'lane': (rgb('#3a2c18'), rgb('#c4a462'), rgb('#2b261b'))}
RECESS_IN = rgb('#1e241a')
AMBER_TOP, AMBER_BOTTOM, AMBER_HI = rgb('#ffd46a'), rgb('#d07a18'), rgb('#fff3c0')
SCREEN, SCREEN_LINE, SCREEN_GLARE = rgb('#06160c'), rgb('#0a2012'), rgb('#123a20')
HINT = rgb('#3a4434')


class Canvas:
    def __init__(self, w, h):
        self.img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
        self.p = self.img.load()

    def px(self, x, y, c):
        if 0 <= x < self.img.width and 0 <= y < self.img.height:
            self.p[x, y] = c

    def rect(self, x, y, w, h, c):
        for j in range(y, y + h):
            for i in range(x, x + w):
                self.px(i, j, c)

    def bevel(self, x, y, w, h, top_left, bottom_right, width=1):
        for k in range(width):
            for i in range(x + k, x + w - k):
                self.px(i, y + k, top_left)
                self.px(i, y + h - 1 - k, bottom_right)
            for j in range(y + k, y + h - k):
                self.px(x + k, j, top_left)
                self.px(x + w - 1 - k, j, bottom_right)
        # the two mixed corners
        mid = mix(top_left, bottom_right, 0.5)
        self.px(x + w - 1, y, mid)
        self.px(x, y + h - 1, mid)


# ------------------------------------------------------------------------------------------------------- pieces

def noise_fill(c, x, y, w, h, base, amount=5, seed=1):
    rnd = random.Random(seed)
    for j in range(y, y + h):
        for i in range(x, x + w):
            n = rnd.randint(-amount, amount) + (2 if (i * 7 + j * 3) % 11 == 0 else 0)
            c.px(i, j, tuple(max(0, min(255, v + n)) for v in base[:3]) + (255,))


def frame(c):
    """Minecraft's window shape (2 px rounded corners) in olive steel."""
    W, H = L.WIDTH, L.HEIGHT
    noise_fill(c, 3, 3, W - 6, H - 6, BODY, 4, seed=5)
    for i in range(2, W - 2):
        c.px(i, 0, OUTLINE); c.px(i, H - 1, OUTLINE)
    for j in range(2, H - 2):
        c.px(0, j, OUTLINE); c.px(W - 1, j, OUTLINE)
    for i, j in ((1, 1), (W - 2, 1), (1, H - 2), (W - 2, H - 2)):
        c.px(i, j, OUTLINE)
    for i in range(2, W - 3):                         # the light top / left and dark bottom / right bands
        c.px(i, 1, BODY_HI); c.px(i, 2, BODY_HI)
    for j in range(2, H - 3):
        c.px(1, j, BODY_HI); c.px(2, j, BODY_HI)
    for i in range(3, W - 2):
        c.px(i, H - 2, BODY_LO); c.px(i, H - 3, BODY_LO)
    for j in range(3, H - 2):
        c.px(W - 2, j, BODY_LO); c.px(W - 3, j, BODY_LO)
    c.px(2, 2, BODY_HI)
    c.px(W - 3, 2, BODY); c.px(2, H - 3, BODY)
    mid = mix(BODY_HI, BODY_LO, 0.5)
    c.px(W - 3, 1, mid); c.px(W - 2, 2, mid); c.px(1, H - 3, mid); c.px(2, H - 2, mid)


HELIX = ["..#.#..",
         "..##...",
         "...##..",
         "..#.#..",
         ".#...#.",
         ".#####.",
         ".#...#.",
         "..#.#..",
         "...##..",
         "..##..."]


WIDE_TITLES = {'embryo_calcification_machine'}


def header(c, screen):
    x, y, w, h = L.HEADER
    for j in range(h):
        col = mix(HEADER_TOP, HEADER_BOTTOM, j / (h - 1))
        for i in range(w):
            c.px(x + i, y + j, col)
    c.bevel(x, y, w, h, HEADER_LO, HEADER_HI)
    for i in range(x + 1, x + w - 1):
        c.px(i, y + 1, mix(HEADER_TOP, rgb('#ffffff'), 0.08))
    # an amber DNA glyph at the left, and at the right unless the mode button sits there
    glyphs = [x + 4] + ([] if screen in ('dna_combinator', 'dna_hybridizer') else [x + w - 11])
    if screen in WIDE_TITLES:                         # long titles need the whole bar
        glyphs = []
    for gx in glyphs:
        for j, row in enumerate(HELIX):
            for i, ch in enumerate(row):
                if ch == '#':
                    c.px(gx + i, y + 2 + j, AMBER_TOP if j % 3 else rgb('#f0a028'))
    # hazard stripes
    sx, sy, sw, sh = L.STRIPES
    for j in range(sh):
        for i in range(sw):
            c.px(sx + i, sy + j, STRIPE_Y if ((sx + i + sy + j) // 4) % 2 == 0 else STRIPE_K)
    for i in range(sw):
        c.px(sx + i, sy + sh - 1, mix(c.p[sx + i, sy + sh - 1], rgb('#000000'), 0.35))


def fern(c, x0, y0, length, direction, color):
    """A fern frond: a curving stem with leaflets that shrink towards its tip."""
    for k in range(length):
        t = k / length
        x = x0 + direction * k * 0.55
        y = y0 - k + t * t * length * 0.35
        c.px(int(x), int(y), color)
        leaf = int((1 - t) * 5) + 1
        if k % 2 == 0:
            for q in range(1, leaf):
                c.px(int(x - q), int(y + q * 0.35), color)
                c.px(int(x + q), int(y + q * 0.35), color)


def panel(c):
    x, y, w, h = L.PANEL
    noise_fill(c, x, y, w, h, PANEL, 4, seed=9)
    faint = mix(PANEL, rgb('#5b6b4f'), 0.7)
    fern(c, x + 9, y + h - 18, 30, 1, faint)
    fern(c, x + 5, y + h - 20, 22, 1, faint)
    fern(c, x + w - 9, y + h - 18, 30, -1, faint)
    fern(c, x + w - 5, y + h - 20, 22, -1, faint)
    c.bevel(x, y, w, h, PANEL_LO, PANEL_HI)
    for rx, ry in ((x + 2, y + 2), (x + w - 4, y + 2), (x + 2, y + h - 4), (x + w - 4, y + h - 4)):
        c.px(rx, ry, RIVET_HI); c.px(rx + 1, ry, RIVET); c.px(rx, ry + 1, RIVET); c.px(rx + 1, ry + 1, RIVET_LO)


def slot(c, x, y, style='normal'):
    dark, light, inside = SLOT[style]
    c.rect(x - 1, y - 1, 18, 18, inside)
    c.bevel(x - 1, y - 1, 18, 18, dark, light)
    for i in range(x, x + 16):                        # a soft inner shadow under the dark edge
        c.px(i, y, mix(inside, dark, 0.45))
    for j in range(y, y + 16):
        c.px(x, j, mix(inside, dark, 0.45))


def big_slot(c, x, y):
    dark, light, inside = SLOT['output']
    c.rect(x - 5, y - 5, 26, 26, inside)
    c.bevel(x - 5, y - 5, 26, 26, dark, light)
    c.bevel(x - 4, y - 4, 24, 24, mix(inside, dark, 0.6), mix(inside, light, 0.25))


def arrow_mask(kind):
    w, h = L.ARROW_SIZE[kind]
    m = set()
    if kind in (0, 1):
        cy = (h - 1) / 2
        shaft_end = 13 if kind == 0 else 10
        half_shaft = 2
        for x in range(w):
            for y in range(h):
                if x <= shaft_end:
                    if abs(y - cy) <= half_shaft: m.add((x, y))
                else:
                    reach = (cy + 0.5) * (1 - (x - shaft_end - 1) / (w - shaft_end - 1)) + 0.25
                    if abs(y - cy) <= reach: m.add((x, y))
    else:                                              # down
        cx = (w - 1) / 2
        shaft_end = 6
        for y in range(h):
            for x in range(w):
                if y <= shaft_end:
                    if abs(x - cx) <= 2: m.add((x, y))
                else:
                    reach = (cx + 0.5) * (1 - (y - shaft_end - 1) / (h - shaft_end - 1)) + 0.25
                    if abs(x - cx) <= reach: m.add((x, y))
    return m


def arrow_empty(c, x, y, kind):
    m = arrow_mask(kind)
    for (i, j) in m:
        c.px(x + i, y + j, RECESS_IN)
    for (i, j) in m:                                   # a sunken edge: dark above / left, light below / right
        for di, dj, col in ((0, -1, PANEL_LO), (-1, 0, PANEL_LO), (0, 1, PANEL_HI), (1, 0, PANEL_HI)):
            if (i + di, j + dj) not in m:
                c.px(x + i + di, y + j + dj, col)


def arrow_fill(c, x, y, kind):
    m = arrow_mask(kind)
    w, h = L.ARROW_SIZE[kind]
    for (i, j) in m:
        t = (j / (h - 1)) if kind in (0, 1) else (i / (w - 1))
        col = mix(AMBER_TOP, AMBER_BOTTOM, t)
        edge = (i, j - 1) not in m if kind in (0, 1) else (i - 1, j) not in m
        c.px(x + i, y + j, AMBER_HI if edge else col)


def monitor(c):
    x, y, w, h = L.MONITOR
    c.rect(x, y, w, h, SCREEN)
    for j in range(y + 1, y + h - 1, 2):
        for i in range(x + 1, x + w - 1):
            c.px(i, j, SCREEN_LINE)
    c.bevel(x - 1, y - 1, w + 2, h + 2, PANEL_LO, PANEL_HI)
    c.bevel(x, y, w, h, rgb('#020603'), rgb('#0f2a17'))
    for i in range(2, 9):                              # a glare on the glass
        c.px(x + i, y + 1, SCREEN_GLARE)
    c.px(x + 1, y + 2, SCREEN_GLARE)


def recess(c, x, y, w, h):
    c.rect(x, y, w, h, RECESS_IN)
    c.bevel(x, y, w, h, PANEL_LO, PANEL_HI)


def incubator_extras(c):
    for ex, ey in L.EGGS:
        bx, by, bw, bh = L.EGG_BAR
        recess(c, ex + bx, ey + by, bw, bh)
        sx, sy, sw, sh = L.EGG_SLIDER
        c.bevel(ex + sx - 1, ey + sy - 1, sw + 2, sh + 2, PANEL_LO, PANEL_HI)
        for i in range(sw):                            # cool (female) blue -> warm (male) red
            col = mix(rgb('#3a6fd0'), rgb('#d8473a'), i / (sw - 1))
            for j in range(sh):
                c.px(ex + sx + i, ey + sy + j, mix(col, rgb('#ffffff'), 0.25) if j == 0 else (mix(col, rgb('#000000'), 0.3) if j == sh - 1 else col))
        c.px(ex + sx + sw // 2, ey + sy + sh, PANEL_HI)    # the 50 degree tick


PLUS = ["..###..", "..#.#..", "###.###", "#.....#", "###.###", "..#.#..", "..###.."]


def combinator_extras(c):
    # a "+" between the two discs
    x0, y0 = 48, 50
    for j, row in enumerate(PLUS):
        for i, ch in enumerate(row):
            if ch == '#':
                c.px(x0 + i, y0 + j, rgb('#1a1f16'))
    for j in range(1, 6):
        for i in range(1, 6):
            if (i == 3 or j == 3):
                c.px(x0 + i, y0 + j, AMBER_TOP if (i, j) in ((3, 1), (1, 3)) or i + j < 6 else rgb('#e59a2a'))


def background(screen):
    c = Canvas(256, 256)
    frame(c)
    header(c, screen)
    panel(c)
    kind = L.screen_kind(screen)
    mode = L.screen_mode(screen)
    for idx, (x, y, role, smode, hint) in enumerate(L.slots(kind)):
        if smode != -1 and smode != mode: continue
        if L.BIG_OUTPUT.get(kind) == idx:
            big_slot(c, x, y)
        else:
            slot(c, x, y, 'output' if role == 'OUTPUT' else 'lane' if role == 'LANE' else 'normal')
    for ax, ay, kind_a, lane in L.ARROWS[screen]:
        arrow_empty(c, ax, ay, kind_a)
    if screen == 'incubator':
        incubator_extras(c)
    if screen == 'dna_combinator':
        combinator_extras(c)
    monitor(c)
    for r in range(3):                                 # the player inventory and hotbar
        for col in range(9):
            slot(c, L.INV_X + col * 18, L.INV_Y + r * 18)
    for col in range(9):
        slot(c, L.INV_X + col * 18, L.HOTBAR_Y)
    return c.img


# ------------------------------------------------------------------------------------------------------- sprites

def hint_mask(name):
    item = L.HINT_ITEMS[name]
    if item == 'minecraft:egg':
        m = set()
        for y in range(16):
            for x in range(16):
                if ((x + 0.5 - 8) / 5.2) ** 2 + ((y + 0.5 - 8.8) / 6.4) ** 2 <= 1: m.add((x, y))
        return m
    im = Image.open(os.path.join(ASSETS, 'textures/item', item + '.png')).convert('RGBA')
    s = im.width // 16
    m = set()
    for y in range(16):
        for x in range(16):
            on = sum(1 for dy in range(s) for dx in range(s) if im.getpixel((x * s + dx, y * s + dy))[3] > 100)
            if on * 2 >= s * s: m.add((x, y))
    return m


def sprites():
    c = Canvas(256, 256)
    arrow_fill(c, 0, 0, 0)
    arrow_fill(c, 0, 20, 1)
    arrow_fill(c, 30, 0, 2)
    for i in range(16):                                # the incubator's egg progress
        c.px(i, 40, AMBER_HI); c.px(i, 41, mix(AMBER_TOP, AMBER_BOTTOM, 0.6))
    knob = ["###", "#a#", "#b#", "#b#", "#b#", "#c#", "###"]
    for j, row in enumerate(knob):
        for i, ch in enumerate(row):
            c.px(20 + i, 40 + j, {'#': rgb('#101310'), 'a': rgb('#ffffff'), 'b': rgb('#d9dee0'), 'c': rgb('#8c969a')}[ch])
    # the mode button, normal and hovered: a steel key with two amber arrows
    for k, (fill_top, fill_bottom, rim) in enumerate(((rgb('#6b7a62'), rgb('#46533f'), rgb('#141812')),
                                                      (rgb('#87977c'), rgb('#56654d'), rgb('#e2b13c')))):
        ox = k * 20
        w, h = L.MODE_BUTTON[2], L.MODE_BUTTON[3]
        for j in range(h):
            for i in range(w):
                c.px(ox + i, 50 + j, mix(fill_top, fill_bottom, j / (h - 1)))
        c.bevel(ox, 50, w, h, rim, rim)
        c.bevel(ox + 1, 51, w - 2, h - 2, mix(fill_top, rgb('#ffffff'), 0.3), mix(fill_bottom, rgb('#000000'), 0.35))
        arrows = ["....#.....", "...##.....", "..#######.", "...##.....", "....#.....",
                  ".....#....", ".....##...", ".#######..", ".....##...", ".....#...."]
        # two arrows: right-pointing above, left-pointing below
        top = ["...#...", "#######", "...#..."]
        for j, row in enumerate(["....#..", "#######", "....#.."]):
            for i, ch in enumerate(row):
                if ch == '#': c.px(ox + 4 + i, 50 + 3 + j, AMBER_TOP)
        for j, row in enumerate(["..#....", "#######", "..#...."]):
            for i, ch in enumerate(row):
                if ch == '#': c.px(ox + 5 + i, 50 + 7 + j, rgb('#f0a028'))
    for k, name in enumerate(L.HINTS):
        for (x, y) in hint_mask(name):
            c.px(k * 16 + x, 64 + y, HINT)
    return c.img


def write():
    os.makedirs(OUT, exist_ok=True)
    for screen in L.SCREENS:
        background(screen).save(os.path.join(OUT, f'menu_{screen}.png'))
    sprites().save(os.path.join(OUT, 'menu_sprites.png'))
    print(len(L.SCREENS), 'menus and their sprites written')


# ------------------------------------------------------------------------------------------------------- preview

def preview(path, scale=3):
    """Every screen as the game would draw it mid-job: hints in the empty slots, a few items, half-filled arrows,
    title and status text (in a stand-in pixel font)."""
    spr = sprites()
    icons = os.path.join(ASSETS, 'textures/item')
    sheet = Image.new('RGBA', ((L.WIDTH + 8) * 4 * scale, (L.HEIGHT + 8) * 2 * scale), (40, 40, 40, 255))
    titles = {'dna_extractor': 'DNA Extractor', 'dna_sequencer': 'DNA Sequencer', 'dna_combinator': 'DNA Combinator',
              'dna_hybridizer': 'DNA Hybridizer', 'dna_synthesizer': 'DNA Synthesizer', 'embryonic_machine': 'Embryonic Machine',
              'embryo_calcification_machine': 'Embryo Calcification', 'incubator': 'Incubator'}
    for n, screen in enumerate(L.SCREENS):
        bg = background(screen).crop((0, 0, L.WIDTH, L.HEIGHT))
        kind, mode = L.screen_kind(screen), L.screen_mode(screen)
        for idx, (x, y, role, smode, hint) in enumerate(L.slots(kind)):
            if smode != -1 and smode != mode: continue
            if idx == 0 and hint and L.HINT_ITEMS[hint] != 'minecraft:egg':          # the first slot filled
                ic = Image.open(os.path.join(icons, L.HINT_ITEMS[hint] + '.png')).convert('RGBA').resize((16, 16), Image.LANCZOS)
                bg.alpha_composite(ic, (x, y))
            elif hint:
                k = L.HINTS.index(hint)
                bg.alpha_composite(spr.crop((k * 16, 64, k * 16 + 16, 80)), (x, y))
        for ax, ay, t, lane in L.ARROWS[screen]:
            w, h = L.ARROW_SIZE[t]
            u, v = {0: (0, 0), 1: (0, 20), 2: (30, 0)}[t]
            part = spr.crop((u, v, u + (w * 6 // 10 if t != 2 else w), v + (h if t != 2 else h * 6 // 10)))
            bg.alpha_composite(part, (ax, ay))
        if screen == 'incubator':
            for i, (ex, ey) in enumerate(L.EGGS):
                bx, by, _, _ = L.EGG_BAR
                bg.alpha_composite(spr.crop((0, 40, 4 + i * 3, 42)), (ex + bx + 1, ey + by + 1))
                sx, sy, sw, _ = L.EGG_SLIDER
                tx = ex + sx + (20 + i * 15) * (sw - 1) // 100 - 1
                bg.alpha_composite(spr.crop((20, 40, 23, 47)), (tx, ey + sy - 1))
        if mode != -1:
            bg.alpha_composite(spr.crop((0, 50, 16, 62)), (L.MODE_BUTTON[0], L.MODE_BUTTON[1]))
        d = ImageDraw.Draw(bg)
        t = titles[screen]
        d.text((L.WIDTH // 2 - len(t) * 3, L.TITLE_Y - 2), t, fill=(242, 193, 78, 255))
        d.text((8, L.LABEL_Y - 2), 'Inventory', fill=(205, 191, 142, 255))
        mx, my, mw, mh = L.MONITOR
        status = 'Working... 0:42'
        d.text((mx + mw // 2 - len(status) * 3, my + 1), status, fill=(124, 252, 140, 255))
        big = bg.resize((L.WIDTH * scale, L.HEIGHT * scale), Image.NEAREST)
        sheet.paste(big, ((n % 4) * (L.WIDTH + 8) * scale, (n // 4) * (L.HEIGHT + 8) * scale))
    sheet.save(path)


if __name__ == '__main__':
    write()
    if '--preview' in sys.argv:
        preview(sys.argv[sys.argv.index('--preview') + 1])
