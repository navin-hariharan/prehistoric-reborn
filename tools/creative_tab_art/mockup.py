"""Renders a preview of the Prehistoric Reborn creative tab as it is laid out in game, built from the real tab art (run
make_art.py first), to build/creative_tab_preview[_scrolled].png. Spawn eggs are drawn as simple two-colour eggs and the
dinosaur eggs from their block textures, so it is a close preview rather than a screenshot.

usage (from the repository root):  python tools/creative_tab_art/mockup.py
"""
import os
from PIL import Image, ImageDraw

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
ASSETS = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
ART = os.path.join(ASSETS, 'gui', 'creative')
OUT = os.path.join(ROOT, 'build', 'creative_tab_preview.png')
S = 4
GW, GH = 195, 136

SPAWN = {'indominus_rex': (0xDAD6CE, 0x3A3A3E), 'scorpios_rex': (0x2C2A2C, 0x8A5A38), 'distortus_rex': (0x7A7044, 0x2E2A1B),
         'vastatosaurus_rex': (0x56604F, 0xA6A58F), 'tyrannosaurus_rex': (0x84643F, 0x36261A), 'indoraptor': (0x1E1E23, 0xD49A34)}
# (banner key, text colour, items); matches ModCreativeTabs (sections with nothing in them are hidden)
SECTIONS = [
    ('lab', 0x3A264F, [('spawn', 'indominus_rex'), ('spawn', 'scorpios_rex'), ('spawn', 'distortus_rex'), ('spawn', 'vastatosaurus_rex'),
                       ('spawn', 'indoraptor')]),
    ('carnivores', 0x622321, [('spawn', 'tyrannosaurus_rex')]),
    ('herbivores', 0x3D5A31, []),
    ('omnivores', 0x755825, []),
    ('prehistoric', 0x1A3E5B, []),
    ('eggs', 0x554A32, [('egg', n) for n in ('indominus_rex', 'tyrannosaurus_rex', 'scorpios_rex', 'distortus_rex', 'vastatosaurus_rex',
                                             'indoraptor')]),
    ('tools', 0x2E3032, [('item', 'targeting_laser')]),
]

def rgb(v): return ((v >> 16) & 255, (v >> 8) & 255, v & 255)

EGG_MASK = ['......####......', '....########....', '...##########...', '..############..', '..############..',
            '.##############.', '.##############.', '.##############.', '.##############.', '.##############.',
            '.##############.', '..############..', '..############..', '...##########...', '....########....', '......####......']

def egg_icon(base, spots=None, tex=None):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(EGG_MASK):
        for x, ch in enumerate(row):
            if ch != '#':
                continue
            if tex is not None:
                c = tex.getpixel((x, y))[:3]
            else:
                c = base
            edge = x == 0 or y == 0 or row[x - 1] == '.' or (x + 1 < 16 and row[x + 1] == '.') or EGG_MASK[y - 1][x] == '.' or (y + 1 < 16 and EGG_MASK[y + 1][x] == '.')
            if edge:
                c = tuple(int(v * 0.55) for v in c)
            elif x < 6 and y < 6:
                c = tuple(min(255, int(v * 1.2) + 12) for v in c)
            px[x, y] = c + (255,)
    if spots:
        for (x, y) in ((5, 4), (9, 6), (6, 9), (10, 11), (4, 12), (11, 3), (8, 13)):
            px[x, y] = spots + (255,)
            px[x + 1, y] = spots + (255,)
    return img

def tint(img, col):
    c = Image.new('RGBA', img.size, col + (255,))
    c.putalpha(img.split()[3])
    return c

def render(first_row, scroll, out_path):
    pad = 14
    out = Image.new('RGBA', ((GW + pad * 2) * S, (GH + pad * 2 + 10) * S), (24, 24, 24, 255))
    ox, oy = pad * S, (pad + 10) * S
    d = ImageDraw.Draw(out)
    tx = ox + 4 * 27 * S                                                   # the selected top tab (vanilla look)
    d.rectangle([tx, oy - 28 * S, tx + 26 * S - 1, oy + 4 * S], fill=(198, 198, 198, 255), outline=(20, 20, 20, 255), width=S)
    icon = egg_icon(rgb(0xDAD6CE), rgb(0x3A3A3E)).resize((16 * S, 16 * S), Image.NEAREST)
    out.paste(icon, (tx + 5 * S, oy - 22 * S), icon)
    bg = Image.open(os.path.join(ART, 'tab_background.png')).crop((0, 0, GW, GH)).resize((GW * S, GH * S), Image.NEAREST)
    out.paste(bg, (ox, oy), bg)
    frame = Image.open(os.path.join(ART, 'frame.png'))
    out.paste(frame, (ox, oy), frame)
    d = ImageDraw.Draw(out)
    ky = int(18 + scroll * (112 - 15))
    d.rectangle([ox + 175 * S, oy + ky * S, ox + 187 * S - 1, oy + (ky + 15) * S - 1], fill=(198, 198, 198, 255), outline=(85, 85, 85, 255), width=S)
    glyphs = Image.open(os.path.join(ART, 'glyphs.png'))
    rows = []
    for key, col, items in SECTIONS:
        if not items:
            continue                                     # empty: hidden, as in the game
        rows.append(('banner', key, col, len(items)))
        for i in range(0, len(items), 9):
            rows.append(('items', items[i:i + 9]))
    for r, row in enumerate(rows[first_row:first_row + 5]):
        y = 17 + r * 18
        if row[0] == 'banner':
            _, key, col, n = row
            b = Image.open(os.path.join(ART, f'banner_{key}.png')).convert('RGBA')
            out.paste(b, (ox + 8 * S, oy + y * S), b)
            dark = rgb(col)
            right = 8 + 140
            for ch in reversed(str(n)):
                right -= 5
                g = tint(glyphs.crop((int(ch) * 6 * S, 0, (int(ch) + 1) * 6 * S, 8 * S)), dark)
                out.paste(g, (ox + (right - 0) * S, oy + (y + 6) * S), g)
            a = tint(glyphs.crop((60 * S, 0, 70 * S, 6 * S)), dark)
            out.paste(a, (ox + (8 + 148) * S, oy + (y + 7) * S), a)
        else:
            for c, (kind, name) in enumerate(row[1]):
                if kind == 'spawn':
                    base, spot = SPAWN[name]
                    icon = egg_icon(rgb(base), rgb(spot))
                elif kind == 'item':
                    icon = Image.open(os.path.join(ASSETS, 'item', f'{name}.png')).convert('RGBA')
                else:
                    tex = Image.open(os.path.join(ASSETS, 'block', f'{name}_egg.png')).convert('RGBA').resize((16, 16), Image.LANCZOS)
                    icon = egg_icon(None, tex=tex)
                icon = icon.resize((16 * S, 16 * S), Image.NEAREST)
                out.paste(icon, (ox + (9 + c * 18) * S, oy + (y + 1) * S), icon)
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    out.save(out_path)
    print('wrote', out_path)


def main():
    render(0, 0.0, OUT)
    render(6, 1.0, OUT.replace('.png', '_scrolled.png'))


if __name__ == '__main__':
    main()
