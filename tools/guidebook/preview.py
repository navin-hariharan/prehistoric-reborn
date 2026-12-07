"""Renders the guidebook offline, exactly as client/guidebook/GuideScreen lays it out (same layout.json, sprites.json,
animals.json, lang and Minecraft's real font via tools/lab_art/mcfont.py), and checks every page for text that
overflows its box. Keep it in step with the Java (client/guidebook/*.java).

    python3 tools/guidebook/preview.py                       # check every page of every animal, print problems
    python3 tools/guidebook/preview.py --out DIR             # also write a set of sample spreads as PNGs
    python3 tools/guidebook/preview.py --out DIR --all       # every animal's every spread

The picture is the 576 x 320 canvas at 3x (GUI scale 3, a 1728 x 960 window).
"""
import argparse
import json
import math
import os
import re
import sys

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
sys.path.insert(0, os.path.join(ROOT, 'tools/lab_art'))
import mcfont  # noqa: E402

A = os.path.join(ROOT, 'shared/resources/assets/prehistoricreborn')
TEX = os.path.join(A, 'textures/gui/guidebook')
L = json.load(open(os.path.join(A, 'guidebook/layout.json')))
SPR = json.load(open(os.path.join(A, 'guidebook/sprites.json')))['sprites']
BOOK = json.load(open(os.path.join(A, 'guidebook/animals.json')))
LANG = json.load(open(os.path.join(A, 'lang/en_us.json')))
S = 3
P = 'guidebook.prehistoricreborn.'
INK, MUTED, LIGHT, LINK, CREAM = 0x3B2A17, 0x6E5233, 0x9A7C55, 0x9A2A10, 0xFBF0D8
TABS = ['guide', 'small', 'hunters', 'hybrids', 'fliers', 'horned', 'duckbills', 'sauropods', 'sea', 'lab']
GROUP_DARK = {'guide': 0x6A3F10, 'small': 0x2F4A17, 'hunters': 0x4E120C, 'hybrids': 0x2A1446, 'fliers': 0x163650,
              'horned': 0x5A2A0C, 'duckbills': 0x0F3F3A, 'sauropods': 0x3A4210, 'sea': 0x0F2448,
              'lab': 0x0F3A2A, 'stamps': 0x5A3A08, 'search': 0x2A2048}
problems = []
TIER_INK = {'stage_1': 0x3F7A3A, 'stage_2': 0x2F6C9C, 'hybrid': 0x9A2A10}


def tr(key, *args):
    s = LANG.get(key, key)
    if args:
        s = s.replace('%%', '\0')
        for a in args:
            s = s.replace('%s', str(a), 1)
        s = s.replace('\0', '%')
    return s


def ui(k, *a):
    return tr(P + 'ui.' + k, *a)


def line_h(scale):
    return int(math.floor(10 * scale + 0.5))


EGG_COLOURS = {}


def spawn_egg(jar, item_id):
    """A spawn egg the way the game tints it: the template's base and spots in the egg's two colours."""
    import io
    if not EGG_COLOURS:
        src = open(os.path.join(ROOT, 'versions/1.21.1/common/src/main/java/com/prehistoricreborn/registry/ModItems.java')).read()
        for m in re.finditer(r'register\("(\w+_spawn_egg)",\s*\(\) -> [\w.]*createSpawnEgg\([\w.]+, (0x[0-9A-Fa-f]+), (0x[0-9A-Fa-f]+)', src):
            EGG_COLOURS['prehistoricreborn:' + m.group(1)] = (int(m.group(2), 16), int(m.group(3), 16))
    c1, c2 = EGG_COLOURS.get(item_id, (0xC8B08A, 0x6E5233))
    out = Image.new('RGBA', (16, 16))
    for part, col in (('spawn_egg', c1), ('spawn_egg_overlay', c2)):
        im = Image.open(io.BytesIO(jar.read(f'assets/minecraft/textures/item/{part}.png'))).convert('RGBA')
        px = im.load()
        for y in range(16):
            for x in range(16):
                r, g, b, a = px[x, y]
                if a:
                    px[x, y] = (r * ((col >> 16) & 255) // 255, g * ((col >> 8) & 255) // 255, b * (col & 255) // 255, a)
        out.alpha_composite(im)
    return out


class Canvas:
    def __init__(self, font, label=''):
        self.img = Image.new('RGBA', (576 * S, 320 * S), (22, 20, 18, 255))
        self.font = font
        self.cache = {}
        self.label = label
        self.hover = None

    # -------------------------------------------------------------------------------- images
    def tex(self, path):
        if path not in self.cache:
            self.cache[path] = Image.open(path).convert('RGBA')
        return self.cache[path]

    def blit(self, path, x, y, u=0, v=0, w=None, h=None, dw=None, dh=None):
        im = self.tex(path)
        w = im.width if w is None else w
        h = im.height if h is None else h
        part = im.crop((u, v, u + w, v + h))
        dw, dh = dw or w, dh or h
        part = part.resize((round(dw * S), round(dh * S)), Image.NEAREST)
        self.img.alpha_composite(part, (round(x * S), round(y * S)))

    def sprite(self, name, x, y):
        u, v, w, h = SPR[name]
        self.blit(os.path.join(TEX, 'sprites.png'), x, y, u, v, w, h)
        return w, h

    def sprite_hover(self, name, x, y, w, h):
        if self.over(x, y, w, h) and name + '_hover' in SPR:
            self.sprite(name + '_hover', x - 1, y - 1)
            return True
        return False

    def over(self, x, y, w, h):
        return self.hover is not None and x <= self.hover[0] < x + w and y <= self.hover[1] < y + h

    def item(self, item_id, x, y, scale=1.0):
        """A stand-in for GuiGraphics.renderItem: the item's own texture where there is one."""
        ns, name = item_id.split(':')
        path = None
        if ns == 'prehistoricreborn' and os.path.exists(os.path.join(A, 'textures/item', name + '.png')):
            path = os.path.join(A, 'textures/item', name + '.png')
        if path is None and ns == 'prehistoricreborn' and name.endswith('_egg') and not name.endswith('spawn_egg'):
            b = os.path.join(A, 'textures/block', name + '.png')
            if os.path.exists(b):
                im = self.tex(b).resize((16, 16), Image.NEAREST)
                egg = Image.new('RGBA', (16, 16))
                for yy in range(16):
                    for xx in range(16):
                        if ((xx - 7.5) / 5.5) ** 2 + ((yy - 9) / 7) ** 2 < 1:
                            egg.putpixel((xx, yy), im.getpixel((xx, yy)))
                self.cache['egg:' + name] = egg
                path = 'egg:' + name
        if path is None:
            jar = self.font.zip
            for kind in ('item', 'block'):
                p = f'assets/minecraft/textures/{kind}/{name}.png'
                if ns == 'minecraft' and p in jar.namelist():
                    import io
                    self.cache['mc:' + p] = Image.open(io.BytesIO(jar.read(p))).convert('RGBA').crop((0, 0, 16, 16))
                    path = 'mc:' + p
                    break
        if path is None and name.endswith('spawn_egg'):
            path = 'egg:' + item_id
            if path not in self.cache:
                self.cache[path] = spawn_egg(self.font.zip, item_id)
        if path is None:
            # (3D items - the machines, the book - are drawn by the game; the preview leaves a faint box)
            im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
            for k in range(16):
                for e in ((k, 1), (k, 14), (1, k), (14, k)):
                    if k % 3 != 2:
                        im.putpixel(e, (154, 124, 85, 200))
            self.cache['missing'] = im
            path = 'missing'
        im = self.cache[path] if path in self.cache else self.tex(path)
        im = im.crop((0, 0, 16, 16)).resize((round(16 * scale * S), round(16 * scale * S)), Image.NEAREST)
        self.img.alpha_composite(im, (round(x * S), round(y * S)))

    # -------------------------------------------------------------------------------- text
    def width(self, s, scale=1.0):
        return self.font.width(s) * scale

    def text(self, s, x, y, color=INK, scale=1.0, center=False, right=False, shadow=None):
        w = self.width(s, scale)
        if center:
            x -= w / 2
        if right:
            x -= w
        if shadow is not None:
            self._text(s, x + scale, y + scale, shadow, scale)
        self._text(s, x, y, color, scale)
        return w

    def _text(self, s, x, y, color, scale):
        rgb = ((color >> 16) & 255, (color >> 8) & 255, color & 255, 255)
        px = self.img.load()
        cx = x
        for ch in s:
            g = self.font.glyphs.get(ch)
            if g is None:
                problems.append(f'{self.label}: no glyph for {ch!r} in {s!r}')
                cx += 8 * scale
                continue
            adv, cell, top, gs = g
            if cell is not None:
                a = cell.getchannel('A').load()
                for yy in range(cell.height):
                    for xx in range(cell.width):
                        if a[xx, yy]:
                            X0 = (cx + xx * gs * scale) * S
                            Y0 = (y + (top + yy * gs) * scale) * S
                            n = gs * scale * S
                            for py in range(int(Y0), int(math.ceil(Y0 + n - 0.01))):
                                for pxx in range(int(X0), int(math.ceil(X0 + n - 0.01))):
                                    if 0 <= pxx < self.img.width and 0 <= py < self.img.height:
                                        px[pxx, py] = rgb
            cx += adv * scale

    def split(self, s, width, scale=1.0):
        return self.font.split(s, int(width / scale))

    def para(self, s, x, y, width, color=INK, scale=1.0, max_lines=None, what=''):
        lines = []
        for part in s.split('\n'):
            lines += self.split(part, width, scale) or ['']
        if max_lines is not None and len(lines) > max_lines:
            problems.append(f'{self.label}: {what} has {len(lines)} lines, room for {max_lines}: {s[:60]!r}')
            lines = lines[:max_lines]
        for i, ln in enumerate(lines):
            if self.width(ln, scale) > width + 0.5:
                problems.append(f'{self.label}: {what} line too wide: {ln!r}')
            self.text(ln, x, y + i * line_h(scale), color, scale)
        return len(lines) * line_h(scale)

    def fitted(self, s, x, y, max_w, color=INK, scale=1.0, center=False, shadow=None, min_scale=0.5, what=''):
        w = self.width(s)
        sc = min(scale, max_w / w) if w else scale
        if sc < min_scale:
            problems.append(f'{self.label}: {what} too long even at scale {min_scale}: {s!r}')
            sc = min_scale
        self.text(s, x, y + (8 * (scale - sc)) / 2, color, sc, center=center, shadow=shadow)
        return sc


# ====================================================================================================== the book

def anim(aid):
    return BOOK['animals'][aid]


def name(aid):
    return tr(f'entity.prehistoricreborn.{aid}')


def sheet(aid):
    return os.path.join(TEX, 'animals', aid + '.png')


def group_of(state):
    v = state['view']
    if v == 'animal':
        return anim(state['id'])['group']
    if v in ('group',):
        return state['id']
    if v == 'chapter':
        return 'guide'
    if v in ('lab', 'stamps', 'search'):
        return v
    return 'guide'


def frame(c, state, pages=None):
    """The book, the tab's flourishes, the tabs, ribbons, close button and page arrows."""
    g = group_of(state)
    c.blit(os.path.join(TEX, 'book.png'), 0, 0)
    c.blit(os.path.join(TEX, 'deco', g + '.png'), 0, 0)
    t = L['tabs']
    sel = g if g in TABS else None
    for i, tab in enumerate(TABS):
        y = t['y'] + i * t['step']
        on = tab == sel
        x = t['x_on'] if on else t['x']
        c.sprite(f'tab_{tab}_on' if on else f'tab_{tab}', x, y)
        if not on:
            c.sprite_hover(f'tab_{tab}', x, y, t['w'], t['h'])
        c.item(tab_icon(tab), x + t['icon_dx'], y + t['icon_dy'])
    b = L['bookmarks']
    for k in ('stamps', 'search'):
        x, y = b[k]
        on = state['view'] == k
        c.sprite(f'bookmark_{k}_on' if on else f'bookmark_{k}', x, y + (2 if on else 0))
        if not on:
            c.sprite_hover(f'bookmark_{k}', x, y, b['w'], b['h'])
        c.sprite('trophy' if k == 'stamps' else 'magnifier', x + b['icon_dx'], y + b['icon_dy'] + (2 if on else 0))
    x, y, w, h = L['close']
    c.sprite('close', x, y)
    c.sprite_hover('close', x, y, w, h)
    if pages:
        page, count = pages
        for k, ok in (('prev', page > 0), ('next', page < count - 1)):
            if ok:
                x, y, w, h = L['arrow_' + k]
                c.sprite('arrow_' + k, x, y)
                c.sprite_hover('arrow_' + k, x, y, w, h)


def tab_icon(tab):
    return {'guide': 'prehistoricreborn:paleontologists_handbook', 'small': 'prehistoricreborn:compsognathus_egg',
            'hunters': 'prehistoricreborn:tyrannosaurus_rex_egg', 'hybrids': 'prehistoricreborn:indominus_rex_egg',
            'fliers': 'prehistoricreborn:pteranodon_egg', 'horned': 'prehistoricreborn:triceratops_egg',
            'duckbills': 'prehistoricreborn:parasaurolophus_egg', 'sauropods': 'prehistoricreborn:brachiosaurus_egg',
            'sea': 'prehistoricreborn:mosasaurus_egg',
            'lab': 'prehistoricreborn:dna_extractor'}[tab]


def ribbon(c, kind, title, group):
    x, y, w, h = L['ribbon']
    c.sprite(f'ribbon_{group}', x, y)
    c.fitted(title, x + w / 2, y + 6, w - 30, CREAM, scale=1.5, center=True, shadow=GROUP_DARK[group], min_scale=0.9, what=kind)


def banner(c, side, title, group):
    x, y, w, h = L['banner_' + side]
    c.sprite(f'banner_{group}', x, y)
    c.fitted(title, x + w / 2, y + 4, w - 22, CREAM, center=True, shadow=GROUP_DARK[group], min_scale=0.6, what='banner')


# ---------------------------------------------------------------------------------------------- animal spreads

ANIMAL_PAGES = ['profile', 'abilities', 'genetics']


def left_tabs(c, state):
    t = L['left_tabs']
    aid = state['id']
    icons = [f'prehistoricreborn:{aid}_spawn_egg', None, 'prehistoricreborn:storage_disc', 'prehistoricreborn:paleontologists_handbook']
    sub = state.get('sub', 'profile')
    cur = 3 if sub.startswith('notes') else ANIMAL_PAGES.index(sub)
    for i in range(4):
        y = t['y'] + i * t['step']
        on = i == cur
        x = t['x_on'] if on else t['x']
        c.sprite('lefttab_on' if on else 'lefttab_off', x, y)
        if not on:
            c.sprite_hover('lefttab_off', x, y, t['w'], t['h'])
        if icons[i]:
            c.item(icons[i], x + t['icon_dx'], y + t['icon_dy'])
        else:
            c.sprite('ability_claw', x + t['icon_dx'] - 2, y + t['icon_dy'] - 2)


def profile(c, aid):
    a = anim(aid)
    p = L['profile']
    ribbon(c, 'name', name(aid), a['group'])
    x, y = p['diet']
    c.sprite('glyph_' + ('diet_carnivore' if a['diet'] == 'insectivore' else 'diet_' + a['diet']), x, y)
    c.text(ui('diet.' + a['diet']), x + 13, y + 1, INK)
    x, y = p['era_label']
    c.sprite('glyph_era', x, y)
    c.text(ui('label.era'), x + 13, y + 1, INK)
    # the photo
    x, y, w, h = p['polaroid']
    c.sprite('polaroid', x, y)
    c.sprite_hover('polaroid', x, y, w, h)
    px, py, pw, ph = p['photo']
    sx, sy, sw, sh = L['sheet']['photo']
    c.blit(sheet(aid), px, py, sx, sy, sw, sh)
    c.sprite('paperclip', *p['clip'])
    c.sprite('temper_' + a['temper'], *p['temper'])
    # era card
    x, y, w, h = p['era_card']
    c.sprite('era_card', x, y)
    c.sprite('era_' + a['scene'], *p['era_scene'][:2])
    ex, ey = p['era_name']
    c.fitted(tr(f'{P}{aid}.era'), ex, ey, w - 6, MUTED, scale=0.7, center=True, min_scale=0.45, what='era')
    ex, ey = p['era_when']
    c.fitted(tr(f'{P}{aid}.when'), ex, ey, w - 6, LIGHT, scale=0.6, center=True, min_scale=0.4, what='when')
    x, y, w = p['where']
    c.para(tr(f'{P}{aid}.where'), x + 1, y, w - 2, MUTED, 0.7, max_lines=2, what='where')
    # stats
    x, y = p['stats']
    rows = [('heart', a['gauges']['health'], f"{a['stats']['health'] / 2:g}"),
            ('sword', a['gauges']['attack'], f"{a['stats']['attack']:g}"),
            ('shield', a['gauges']['armor'], f"{a['stats']['armor']:g}"),
            ('boot', a['gauges']['speed'], speed_word(a['stats']['speed']))]
    for i, (icon, g, val) in enumerate(rows):
        yy = y + i * p['stat_step']
        for k in range(10):
            full = g >= (k + 1) * 2
            half = g == k * 2 + 1
            sp = icon if full else (icon + '_empty' if not half else ('heart_half' if icon == 'heart' else icon))
            c.sprite(sp, x + k * 9, yy)
        c.text(val, p['stat_value_x'], yy + 1, MUTED, 0.7)
    # drops
    x, y = p['drops_label']
    c.sprite('glyph_drops', x, y)
    c.text(ui('label.drops'), x + 13, y + 1, INK)
    x, y, w, h = p['drops_card']
    c.sprite('drops_card', x, y)
    drops = a['drops'][:6]
    if not drops:
        c.text(ui('label.nothing'), x + w / 2, y + h / 2 - 3, LIGHT, 0.8, center=True)
    for i, d in enumerate(drops):
        ix, iy = x + 5 + (i % 3) * 22, y + 2 + (i // 3) * 21
        c.item(d['item'], ix, iy)
        cnt = str(d['max']) if d['min'] == d['max'] else f"{d['min']}-{d['max']}"
        c.text(cnt, ix + 8, iy + 16, MUTED, 0.5, center=True)
    x, y = p['divider']
    c.sprite('divider', x, y)
    x, y, w, n = p['summary']
    c.para(tr(f'{P}{aid}.summary'), x, y, w, INK, 1.0, max_lines=n, what='summary')
    # right page: facts
    x, y, w = p['facts']
    facts = [tr(f'{P}{aid}.fact.{i}') for i in range(1, a['facts'] + 1)] + [ui('tame.' + a['tame'])]
    for f in facts:
        c.sprite('bullet', x, y + 2)
        y += c.para(f, x + 9, y, w - 9, INK, 1.0, max_lines=2, what='fact') + p['fact_gap']
    if y > p['sketch'][1] + 2:
        problems.append(f'{c.label}: facts run into the sketch ({y})')
    x, y, w, h = p['sketch']
    sx, sy, sw, sh = L['sheet']['sketch']
    c.blit(sheet(aid), x, y, sx, sy, sw, sh)
    x, y = p['size_caption']
    c.text(ui('size', fmt(a['size']['length']), fmt(a['size']['height'])), x, y, LIGHT, 0.7, center=True)
    x, y, w, n = p['flavour']
    c.para(tr(f'{P}{aid}.flavour'), x, y, w, MUTED, 1.0, max_lines=n, what='flavour')


def fmt(v):
    return f'{v:.0f}' if v >= 10 else f'{v:.1f}'.rstrip('0').rstrip('.')


def speed_word(sp):
    for lim, w in ((0.22, 'slow'), (0.27, 'steady'), (0.32, 'quick'), (0.37, 'fast')):
        if sp < lim:
            return ui('stat.speed.' + w)
    return ui('stat.speed.very_fast')


def abilities(c, aid):
    a = anim(aid)
    q = L['abilities']
    ribbon(c, 'abilities', ui('page.abilities'), a['group'])
    y = q['top']
    for i, icon in enumerate(a['abilities'], 1):
        c.sprite('ability_' + icon, q['icon_x'], y)
        c.fitted(tr(f'{P}{aid}.ability.{i}.name'), q['name_x'], y + 1, q['text_w'], INK, what='ability name')
        y += 11 + c.para(tr(f'{P}{aid}.ability.{i}.text'), q['name_x'], y + 11, q['text_w'], MUTED, q['text_scale'], max_lines=3,
                         what='ability text')
        y = max(y, y) + q['gap']
    if y - q['gap'] > q['bottom']:
        problems.append(f'{c.label}: abilities run off the page ({y})')
    # right page: skins and taming
    banner(c, 'right', ui('page.skins'), a['group'])
    k = L['skins']
    vs = a['variants']
    n = len(vs)
    per = k['per_row']
    fw, fh = k['frame']
    for i, v in enumerate(vs):
        row, col = divmod(i, per)
        in_row = min(per, n - row * per)
        x0 = 410 - (in_row * k['step_x'] - (k['step_x'] - fw)) / 2
        x = round(x0 + col * k['step_x'])
        y = k['top'] + row * k['step_y']
        c.sprite('variant_frame', x, y)
        sk = L['sheet']
        u = sk['skin0'][0] + (i % sk['skins_per_row']) * sk['skin_step'][0]
        vv = sk['skin0'][1] + (i // sk['skins_per_row']) * sk['skin_step'][1]
        c.blit(sheet(aid), x + 2, y + 2, u, vv, *k['image'])
        c.fitted(skin_caption(tr(v['name'])), x + fw / 2, y + fh + 3, fw + 2, MUTED, scale=0.6, center=True, min_scale=0.4, what='skin name')
    y = k['top'] + ((n + per - 1) // per) * k['step_y'] + L['taming']['gap'] - 4
    x0 = 350
    c.sprite('banner_' + a['group'], x0, y)
    c.fitted(ui('page.taming'), x0 + 60, y + 4, 98, CREAM, center=True, shadow=GROUP_DARK[a['group']], min_scale=0.6)
    y += 22
    icon = {'no': 'ability_bite', 'imprint': 'ability_baby', 'partly': 'ability_egg', 'yes': 'ability_tame', 'ride': 'ability_ride',
            'carry': 'ability_ride'}[a['tame']]
    c.sprite(icon, 304, y)
    c.para(ui('tame.' + a['tame']), 328, y + 6, 188, INK, 1.0, max_lines=2, what='tame kind')
    y += 26
    t = L['taming']
    used = c.para(tr(f'{P}{aid}.taming'), 306, y, t['text_w'] - 4, MUTED, t['text_scale'], max_lines=int((278 - y) / line_h(t['text_scale'])),
                  what='taming text')


def genetics(c, aid):
    a = anim(aid)
    q = L['genetics']
    ribbon(c, 'genetics', ui('page.formula'), a['group'])
    f = a['formula']
    tier = f['tier'].lower()
    x, y = q['tier']
    c.sprite('tier_' + tier, x, y)
    c.fitted(ui('tier.' + tier).upper(), x + 20, y + 16, 30, TIER_INK[tier],
             scale=0.7, center=True, min_scale=0.4)
    x, y, w = q['intro']
    c.para(ui('formula.discs'), x, y, w, MUTED, 0.75, max_lines=2, what='formula intro')
    x, y = q['rows']
    for i, par in enumerate(f['parents']):
        yy = y + i * q['row_step']
        c.sprite('formula_slot', x, yy)
        c.item(par + '_spawn_egg', x + 2, yy + 2)
        nm = tr(('entity.minecraft.' if par.startswith('minecraft:') else 'entity.prehistoricreborn.') + par.split(':')[1])
        if par.startswith('minecraft:'):
            nm = mc_name(par)
        col = LINK if par.startswith('prehistoricreborn:') else INK
        c.fitted(nm, x + 26, yy + 6, 120, col, what='parent')
        if i < len(f['parents']) - 1:
            c.sprite('plus', x + 8, yy + 20)
    yy = y + len(f['parents']) * q['row_step'] + 2
    c.sprite('formula_slot', x, yy + 6)
    c.item(f'prehistoricreborn:{aid}_egg', x + 2, yy + 8)
    c.fitted(tr(f'block.prehistoricreborn.{aid}_egg'), x + 26, yy + 12, 150, INK, what='egg name')
    c.sprite('divider', L['profile']['divider'][0], 196)
    x, y, w, sc = q['why']
    why = tr(f'{P}{aid}.why') if f['why'] else ui(f'tier.{tier}.text')
    if f['why']:
        c.text(ui('formula.why'), x, y, INK, 0.85)
        y += 10
    c.para(why, x, y, w, MUTED, sc, max_lines=int((278 - y) / line_h(sc)), what='why')
    # right page: reproduction, the egg, what it is used for
    banner(c, 'right', ui('page.reproduction'), a['group'])
    x, y, w, sc = q['repro']
    c.sprite('sex', x, y + 1)
    c.para(ui('repro.' + a['reproduction'].lower()), x + 14, y, w - 14, INK, sc, max_lines=4, what='repro')
    x, y = q['egg']
    c.sprite('formula_slot', x, y)
    c.item(f'prehistoricreborn:{aid}_egg', x + 2, y + 2)
    ex, ey, ew, esc = q['egg_text']
    c.para(tr(f'{P}{aid}.egg'), ex, ey, ew, MUTED, esc, max_lines=5, what='egg text')
    x, y = q['used_label']
    c.text(ui('used_in'), x, y, INK, 0.85)
    x, y, cw, rh = q['used']
    used = a['used_in']
    if not used:
        c.text(ui('used_in.none'), x, y + 2, LIGHT, 0.75)
    for i, r in enumerate(used[:14]):
        cx, cy = x + (i % 2) * cw, y + (i // 2) * rh
        c.item(f'prehistoricreborn:{r}_egg', cx, cy, 0.75)
        c.fitted(name(r), cx + 14, cy + 3, cw - 18, LINK, scale=0.75, min_scale=0.5, what='used in')


def skin_caption(s):
    """A skin's name under its picture: without the bracketed note (the tooltip shows it whole)."""
    i = s.find(' (')
    return s[:i] if i > 0 else s


def mc_name(rid):
    return ' '.join(w.capitalize() for w in rid.split(':')[1].split('_'))


# ---------------------------------------------------------------------------------------------- field notes

def note_lines(c, body, width):
    """The chapter text as lines: (text, indent, marker, colour); None for a paragraph gap."""
    out = []
    for para in body.split('\n\n'):
        heading = '\n' not in para and para.endswith(':') and not para.startswith('- ')
        if out:
            out.append(None)
        for row in para.split('\n'):
            marker, indent, txt = None, 0, row
            m = re.match(r'(\d{1,2}\.) ', row)
            if row.startswith('- '):
                marker, txt = '•', row[2:]
                indent = c.font.width('•') + 2
            elif m:
                marker, txt = m.group(1), row[len(m.group(0)):]
                indent = c.font.width(marker + ' ')
            for i, ln in enumerate(c.split(txt, width - indent)):
                out.append((ln, indent, marker if i == 0 else None, LINK if heading else INK))
    return out


def note_pages(c, chapter_id):
    body = tr(f'handbook.prehistoricreborn.{chapter_id}.body')
    q = L['notes']
    lines = note_lines(c, body, L['page_left'][2])
    pages, cur = [], []
    cap_first = (q['bottom'] - q['first_top']) // q['line']
    cap = (q['bottom'] - q['lines_top']) // q['line']
    limit = cap_first
    for ln in lines:
        if ln is None and not cur:
            continue
        if len(cur) >= limit:
            pages.append(cur)
            cur = []
            limit = cap
            if ln is None:
                continue
        cur.append(ln)
    if cur:
        pages.append(cur)
    return pages


def notes(c, chapter_id, spread, group, title, icons=None):
    pages = note_pages(c, chapter_id)
    q = L['notes']
    for side in (0, 1):
        idx = spread * 2 + side
        if idx >= len(pages):
            break
        x = L['page_left'][0] if side == 0 else L['page_right'][0]
        y = q['first_top'] if idx == 0 else q['lines_top']
        if idx == 0:
            ribbon(c, 'chapter', title, group)
        for ln in pages[idx]:
            if ln is not None:
                txt, indent, marker, col = ln
                if marker:
                    c.text(marker, x, y, col)
                c.text(txt, x + indent, y, col)
            y += q['line']
        c.text(str(idx + 1), (L['page_left'][0] + 108) if side == 0 else (L['page_right'][0] + 108), 282, LIGHT, 0.7, center=True)
    return (len(pages) + 1) // 2


# ---------------------------------------------------------------------------------------------- index, guide, lab

def index(c, group, page):
    ids = BOOK['groups'][group]
    q = L['index']
    per = 18
    count = max(1, (len(ids) + per - 1) // per)
    ribbon(c, 'group', tr(f'handbook.prehistoricreborn.section.{group}'), group)
    x, y = q['counter']
    c.text(ui('group.count', len(ids)) + ('  ' + ui('index.page', page + 1, count) if count > 1 else ''), x, y, LIGHT, 0.7, right=True)
    for i, aid in enumerate(ids[page * per:(page + 1) * per]):
        side, k = divmod(i, 9)
        row, col = divmod(k, 3)
        x = (q['cols'] if side == 0 else q['cols_right'])[col]
        y = q['rows'][row] + (2 if (row + col) % 2 else 0)
        fw, fh = q['frame']
        c.sprite('thumb_frame', x, y)
        c.sprite_hover('thumb_frame', x, y, fw, fh)
        ux, uy, uw, uh = L['sheet']['thumb']
        c.blit(sheet(aid), x + 3, y + 3, ux, uy, uw, uh)
        c.fitted(name(aid), x + fw / 2, y + q['caption_y'], fw - 4, INK, scale=0.7, center=True, min_scale=0.45, what='index name')
    return count


def guide(c):
    q = L['guide']
    ribbon(c, 'guide', tr('handbook.prehistoricreborn.section.guide'), 'guide')
    x, y, w, sc = q['intro']
    c.para(ui('guide.intro'), x, y, w, MUTED, sc, max_lines=4, what='guide intro')
    chapters = [g for g in BOOK['guide'] if g['section'] == 'guide']
    for i, ch in enumerate(chapters):
        cx = q['cards'][0] + (i % 2) * q['card_step'][0]
        cy = q['cards'][1] + (i // 2) * q['card_step'][1]
        cw, chh = q['card']
        c.sprite('note_card', cx, cy)
        c.sprite_hover('note_card', cx, cy, cw, chh)
        c.item(ch['icons'][0], cx + 4, cy + 5)
        lines = c.split(tr(f"handbook.prehistoricreborn.{ch['id']}.title"), cw - 26, 0.8)
        for k, ln in enumerate(lines[:2]):
            c.text(ln, cx + 23, cy + (9 if len(lines) == 1 else 5) + k * 8, INK, 0.8)
    banner(c, 'right', ui('nav.contents'), 'guide')
    x, y = q['contents']
    for i, tab in enumerate(TABS[1:]):
        yy = y + i * q['contents_step']
        c.item(tab_icon(tab), x, yy)
        nm = tr(f'handbook.prehistoricreborn.section.{tab}') if tab != 'lab' else ui('tab.lab')
        hover = c.over(x, yy, 210, 18)
        c.text(nm, x + 22, yy + 4, LINK if hover else INK)
        n = len(BOOK['groups'].get(tab, []))
        if n:
            c.text(ui('group.count', n), 516, yy + 5, LIGHT, 0.7, right=True)


LAB_ICONS = ['prehistoricreborn:dna_extraction_syringe', 'prehistoricreborn:dna_extractor', 'prehistoricreborn:dna_sequencer',
             'prehistoricreborn:dna_combinator_hybridizer', 'prehistoricreborn:dna_synthesizer', 'prehistoricreborn:embryonic_machine',
             'prehistoricreborn:embryo_calcification_machine', 'prehistoricreborn:incubator']


def formula_rows():
    rows = []
    for tier in ('STAGE_1', 'STAGE_2', 'HYBRID'):
        rows.append(('tier', tier))
        for aid, a in BOOK['animals'].items():
            if a['formula'] and a['formula']['tier'] == tier:
                rows.append(('animal', aid))
    return rows


def lab_pages():
    q = L['lab']
    rows = formula_rows()
    pages, cur, first = [], [], True
    cap_first = (278 - q['rows_top'][0]) // q['row_h']
    cap = (278 - q['rows_top'][1]) // q['row_h']
    for r in rows:
        lim = cap_first if not pages else cap
        if len(cur) >= lim or (r[0] == 'tier' and len(cur) >= lim - 1):
            pages.append(cur)
            cur = []
        cur.append(r)
    pages.append(cur)
    return pages


def lab(c, spread):
    q = L['lab']
    pages = lab_pages()
    count = 1 + (len(pages) + 1) // 2
    if spread == 0:
        ribbon(c, 'lab', ui('lab.title'), 'lab')
        x, y = q['steps']
        for i in range(8):
            yy = y + i * q['step_h']
            c.item(LAB_ICONS[i], x, yy + 2)
            c.para(ui(f'lab.step.{i + 1}'), q['text_x'], yy + 1, q['text_w'], INK, q['text_scale'], max_lines=3, what='lab step')
        banner(c, 'right', ui('lab.formulas'), 'lab')
        y = 42
        for t in ('stage_1', 'stage_2', 'hybrid'):
            c.sprite('tier_' + t, 304, y)
            c.fitted(ui('tier.' + t).upper(), 324, y + 16, 30, TIER_INK[t], scale=0.7, center=True, min_scale=0.4)
            c.text(ui('tier.' + t), 350, y + 6, INK)
            c.para(ui(f'tier.{t}.text'), 350, y + 17, 166, MUTED, 0.75, max_lines=3, what='tier text')
            y += 52
        c.para(ui('formula.lab'), 304, y + 4, 212, LIGHT, 0.7, max_lines=4, what='lab chain')
        return count
    for side in (0, 1):
        idx = (spread - 1) * 2 + side
        if idx >= len(pages):
            break
        x = L['page_left'][0] if side == 0 else L['page_right'][0]
        y = q['rows_top'][0] if idx == 0 else q['rows_top'][1]
        if idx == 0:
            ribbon(c, 'lab', ui('lab.formulas'), 'lab')
        for kind, v in pages[idx]:
            if kind == 'tier':
                c.text(ui('tier.' + v.lower()), x, y + 8, LINK)
            else:
                a = anim(v)
                c.item(f'prehistoricreborn:{v}_egg', x, y + 2)
                c.fitted(name(v), x + 19, y + 6, 92, INK, scale=0.85, min_scale=0.5, what='lab name')
                for k, par in enumerate(a['formula']['parents']):
                    c.item(par + '_spawn_egg', x + 116 + k * 25, y + 4, 0.75)
                    if k:
                        c.sprite('plus', x + 116 + k * 25 - 7, y + 8)
            y += q['row_h']
    return count


def stamps(c, spread):
    q = L['stamps']
    ids = [aid for g in BOOK['groups'].values() for aid in g]
    per_left = (278 - q['top'][0]) // q['row'] * 2
    per_right = (278 - q['top'][1]) // q['row'] * 2
    per = per_left + per_right
    count = (len(ids) + per - 1) // per
    ribbon(c, 'stamps', ui('stamps.title'), 'stamps')
    x, y, w = q['progress']
    tame_total = sum(1 for a in BOOK['animals'].values() if a['stamps']['tamed'])
    c.para(ui('stamps.progress', 0, len(ids), 0, tame_total), x, y, w, MUTED, 0.75, max_lines=1, what='progress')
    chunk = ids[spread * per:(spread + 1) * per]
    for i, aid in enumerate(chunk):
        side = 0 if i < per_left else 1
        k = i if side == 0 else i - per_left
        row, col = divmod(k, 2)
        cx = (q['cols'] if side == 0 else q['cols_right'])[col]
        cy = q['top'][side] + row * q['row']
        a = anim(aid)
        c.sprite('stamp_frame', cx, cy)
        ux, uy, uw, uh = L['sheet']['thumb']
        c.blit(sheet(aid), cx + 2, cy + 2, ux, uy, uw, uh, dw=32, dh=23.4)
        c.fitted(name(aid), cx + q['name_dx'], cy + 1, 64, INK, scale=0.7, min_scale=0.45, what='stamp name')
        hatched = (sum(map(ord, aid)) % 3) == 0          # (the preview fakes some progress)
        c.sprite('stamp_hatched' if hatched else 'stamp_hatched_blank', cx + q['name_dx'], cy + q['stamp_dy'])
        if a['stamps']['tamed']:
            c.sprite('stamp_tamed' if hatched and len(aid) % 2 else 'stamp_tamed_blank', cx + q['name_dx'] + 20, cy + q['stamp_dy'])
    return count


def search(c, query):
    q = L['search']
    ribbon(c, 'search', ui('search.title'), 'search')
    x, y, w, h = q['box']
    c.sprite('search_box', x, y)
    c.sprite('magnifier', x + 4, y + 4)
    if query:
        c.text(query + '_', x + 18, y + 5, INK)
    else:
        c.text(ui('search.hint'), x + 18, y + 5, LIGHT)
    res = [aid for g in BOOK['groups'].values() for aid in g if query and query.lower() in name(aid).lower()]
    c.text(ui('search.results', len(res)) if query else '', x + w + 4, y + 6, LIGHT, 0.7)
    per_left = (q['bottom'] - q['rows_top'][0]) // q['row']
    for i, aid in enumerate(res):
        side = 0 if i < per_left else 1
        k = i if side == 0 else i - per_left
        rx = L['page_left'][0] if side == 0 else L['page_right'][0]
        ry = q['rows_top'][side] + k * q['row']
        if ry + q['row'] > q['bottom'] + 4:
            break
        c.item(f'prehistoricreborn:{aid}_spawn_egg', rx, ry)
        c.text(name(aid), rx + 20, ry + 4, LINK if i == 0 else INK)
        c.text(tr(f"handbook.prehistoricreborn.section.{anim(aid)['group']}"), rx + 210, ry + 5, LIGHT, 0.6, right=True)
    if query and not res:
        c.text(ui('search.none'), L['page_left'][0], q['rows_top'][0] + 4, LIGHT)
    elif res:
        c.text(ui('search.enter'), x + 2, y + 20, LIGHT, 0.6)


def popup(c, aid):
    dim = Image.new('RGBA', c.img.size, (10, 8, 6, 150))
    c.img.alpha_composite(dim)
    c.blit(os.path.join(TEX, 'popup.png'), 0, 0)
    x, y, w, h = L['popup']['image']
    c.blit(os.path.join(TEX, 'animals', aid + '_popup.png'), x, y)
    cx, cy = L['popup']['caption']
    c.text(name(aid), cx, cy, INK, 1.5, center=True)


# ---------------------------------------------------------------------------------------------- driver

def render(font, state, label):
    c = Canvas(font, label)
    c.hover = state.get('hover')
    v = state['view']
    pages = None
    if v == 'animal':
        aid, sub = state['id'], state.get('sub', 'profile')
        frame(c, state, (0, 2))
        left_tabs(c, state)
        if sub == 'profile':
            profile(c, aid)
        elif sub == 'abilities':
            abilities(c, aid)
        elif sub == 'genetics':
            genetics(c, aid)
        else:
            notes(c, aid, int(sub[5:] or 0), anim(aid)['group'], ui('page.notes'))
        if state.get('popup'):
            popup(c, aid)
    elif v == 'group':
        frame(c, state, (state.get('page', 0), 3))
        index(c, state['id'], state.get('page', 0))
    elif v == 'guide':
        frame(c, state)
        guide(c)
    elif v == 'chapter':
        frame(c, state, (state.get('page', 0), 2))
        notes(c, state['id'], state.get('page', 0), group_of(state), tr(f"handbook.prehistoricreborn.{state['id']}.title"))
    elif v == 'lab':
        frame(c, state, (state.get('page', 0), 3))
        lab(c, state.get('page', 0))
    elif v == 'stamps':
        frame(c, state, (state.get('page', 0), 3))
        stamps(c, state.get('page', 0))
    elif v == 'search':
        frame(c, state)
        search(c, state.get('query', ''))
    return c.img


SAMPLES = [
    ('guide', {'view': 'guide', 'hover': (120, 100)}),
    ('index_hunters', {'view': 'group', 'id': 'hunters', 'hover': (150, 140)}),
    ('trex_profile', {'view': 'animal', 'id': 'tyrannosaurus_rex', 'sub': 'profile', 'hover': (100, 90)}),
    ('compy_profile', {'view': 'animal', 'id': 'compsognathus', 'sub': 'profile'}),
    ('patagotitan_profile', {'view': 'animal', 'id': 'patagotitan', 'sub': 'profile'}),
    ('pteranodon_profile', {'view': 'animal', 'id': 'pteranodon', 'sub': 'profile'}),
    ('mosasaurus_profile', {'view': 'animal', 'id': 'mosasaurus', 'sub': 'profile'}),
    ('indominus_profile', {'view': 'animal', 'id': 'indominus_rex', 'sub': 'profile'}),
    ('indominus_abilities', {'view': 'animal', 'id': 'indominus_rex', 'sub': 'abilities'}),
    ('trex_genetics', {'view': 'animal', 'id': 'tyrannosaurus_rex', 'sub': 'genetics'}),
    ('compy_notes', {'view': 'animal', 'id': 'compsognathus', 'sub': 'notes0'}),
    ('trex_popup', {'view': 'animal', 'id': 'tyrannosaurus_rex', 'sub': 'profile', 'popup': True}),
    ('lab', {'view': 'lab', 'page': 0}),
    ('lab_formulas', {'view': 'lab', 'page': 1}),
    ('stamps', {'view': 'stamps', 'page': 0}),
    ('search', {'view': 'search', 'query': 'saurus'}),
    ('chapter_dna', {'view': 'chapter', 'id': 'dna', 'page': 0}),
]


DOCS_SHOTS = [
    ('profile', {'view': 'animal', 'id': 'tyrannosaurus_rex', 'sub': 'profile', 'hover': (120, 100)}),
    ('index', {'view': 'group', 'id': 'hunters', 'hover': (150, 140)}),
    ('abilities', {'view': 'animal', 'id': 'indominus_rex', 'sub': 'abilities'}),
    ('genetics', {'view': 'animal', 'id': 'brachiosaurus', 'sub': 'genetics'}),
    ('stamps', {'view': 'stamps', 'page': 0}),
]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--out')
    ap.add_argument('--all', action='store_true')
    ap.add_argument('--only')
    ap.add_argument('--scale', type=int, default=3)
    ap.add_argument('--docs', action='store_true', help='write the README pictures to docs/guidebook/')
    args = ap.parse_args()
    global S
    S = args.scale
    if args.docs:
        out = os.path.join(ROOT, 'docs/guidebook')
        os.makedirs(out, exist_ok=True)
        for nm, st in DOCS_SHOTS:
            render(mcfont.Font(), st, nm).save(os.path.join(out, nm + '.png'), optimize=True)
        print('docs/guidebook written')
        return
    font = mcfont.Font()
    if args.out:
        os.makedirs(args.out, exist_ok=True)
        for nm, st in SAMPLES:
            if args.only and args.only not in nm:
                continue
            render(font, st, nm).save(os.path.join(args.out, nm + '.png'))
    # check every animal page
    for aid in BOOK['animals']:
        for sub in ('profile', 'abilities', 'genetics'):
            img = render(font, {'view': 'animal', 'id': aid, 'sub': sub}, f'{aid}/{sub}')
            if args.out and args.all:
                img.save(os.path.join(args.out, f'{aid}_{sub}.png'))
    for g in BOOK['groups']:
        if BOOK['groups'][g]:
            for p in range((len(BOOK['groups'][g]) + 17) // 18):
                render(font, {'view': 'group', 'id': g, 'page': p}, f'index {g} {p}')
    seen = set()
    for p in problems:
        if p not in seen:
            print(p)
            seen.add(p)
    print(f'{len(seen)} problems')
    sys.exit(1 if seen else 0)


if __name__ == '__main__':
    main()
