"""The PREHISTORIC REBORN title, in the style of the main logo: chunky block letters (our own 8x10 glyphs) with a
deep extruded side and a dark outline. PREHISTORIC is cracked pale stone with claw marks across the O and moss on
top; REBORN is glowing amber-gold. Under it sit a pixel-art fossil skull with crossed bones and a wooden plaque.

    python tools/branding/wordmark.py
-> docs/branding/wordmark.png (the two words), docs/branding/title.png (words + skull + plaque), both transparent
"""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
from scipy import ndimage

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))

GLYPHS = {
 'P': ["#######.", "########", "##....##", "##....##", "########", "#######.", "##......", "##......", "##......", "##......"],
 'R': ["#######.", "########", "##....##", "##....##", "########", "#######.", "##..##..", "##...##.", "##....##", "##....##"],
 'E': ["########", "########", "##......", "##......", "#######.", "#######.", "##......", "##......", "########", "########"],
 'H': ["##....##", "##....##", "##....##", "##....##", "########", "########", "##....##", "##....##", "##....##", "##....##"],
 'I': ["######", "######", "..##..", "..##..", "..##..", "..##..", "..##..", "..##..", "######", "######"],
 'S': [".#######", "########", "##......", "##......", "#######.", ".#######", "......##", "......##", "########", "#######."],
 'T': ["########", "########", "...##...", "...##...", "...##...", "...##...", "...##...", "...##...", "...##...", "...##..."],
 'O': [".######.", "########", "##....##", "##....##", "##....##", "##....##", "##....##", "##....##", "########", ".######."],
 'C': [".#######", "########", "##......", "##......", "##......", "##......", "##......", "##......", "########", ".#######"],
 'B': ["#######.", "########", "##....##", "##....##", "#######.", "#######.", "##....##", "##....##", "########", "#######."],
 'N': ["##....##", "###...##", "###...##", "####..##", "##.##.##", "##.##.##", "##..####", "##...###", "##...###", "##....##"],
}

# a small 5x7 pixel font for the plaque
SMALL = {
 'A': [".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"],
 'C': [".####", "#....", "#....", "#....", "#....", "#....", ".####"],
 'D': ["####.", "#...#", "#...#", "#...#", "#...#", "#...#", "####."],
 'E': ["#####", "#....", "#....", "####.", "#....", "#....", "#####"],
 'F': ["#####", "#....", "#....", "####.", "#....", "#....", "#...."],
 'I': ["#####", "..#..", "..#..", "..#..", "..#..", "..#..", "#####"],
 'M': ["#...#", "##.##", "#.#.#", "#.#.#", "#...#", "#...#", "#...#"],
 'N': ["#...#", "##..#", "#.#.#", "#..##", "#...#", "#...#", "#...#"],
 'O': [".###.", "#...#", "#...#", "#...#", "#...#", "#...#", ".###."],
 'R': ["####.", "#...#", "#...#", "####.", "#.#..", "#..#.", "#...#"],
 'S': [".####", "#....", "#....", ".###.", "....#", "....#", "####."],
 'T': ["#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#.."],
 'U': ["#...#", "#...#", "#...#", "#...#", "#...#", "#...#", ".###."],
 'K': ["#...#", "#..#.", "#.#..", "##...", "#.#..", "#..#.", "#...#"],
 'G': [".####", "#....", "#....", "#.###", "#...#", "#...#", ".###."],
 'L': ["#....", "#....", "#....", "#....", "#....", "#....", "#####"],
 'P': ["####.", "#...#", "#...#", "####.", "#....", "#....", "#...."],
 'W': ["#...#", "#...#", "#...#", "#.#.#", "#.#.#", "##.##", "#...#"],
 'H': ["#...#", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"],
 'V': ["#...#", "#...#", "#...#", "#...#", ".#.#.", ".#.#.", "..#.."],
 'B': ["####.", "#...#", "#...#", "####.", "#...#", "#...#", "####."],
 '1': ["..#..", ".##..", "..#..", "..#..", "..#..", "..#..", ".###."],
 '2': [".###.", "#...#", "....#", "...#.", "..#..", ".#...", "#####"],
 '.': [".....", ".....", ".....", ".....", ".....", ".....", "..#.."],
 '-': [".....", ".....", ".....", ".###.", ".....", ".....", "....."],
 ' ': [".....", ".....", ".....", ".....", ".....", ".....", "....."],
}

# the fossil skull (facing right, jaws open) and its colours
SKULL = [
    "....OOOOOO..................",
    "..OOBBBBBBOOOOOOO...........",
    ".OBBBBBBBBBBBBBBBOOOOO......",
    ".OBHHHBBBBHHHHBBBBBBBBOOO...",
    "OBBHHHHBBBHHHHHBBBBBBBBBBOO.",
    "OBbHHHHBBBBHHHBBBBBBBHBBBBBO",
    "ObbbHHbBBBBBBBBBBBBBBBBBBBdO",
    "ObbbbbbbbbbbbbbbbbbbbbbbbddO",
    "OddHHbbOOOOOOOOOOOOOOOOOOOO.",
    ".OdHHbO.T.T.T.T.T.T.T.T.....",
    ".OddbbO..T.T.T.T.T.T.T......",
    "..OdbbbOOOOOOOOOOOOOOOOO....",
    "...OdddbbbbbbbbbbbbbbbbdO...",
    "....OOOOOOOOOOOOOOOOOOOO....",
]
BONE = {'O': (52, 34, 20), 'B': (246, 230, 196), 'b': (222, 200, 158), 'd': (178, 150, 106), 'H': (40, 26, 18),
        'T': (252, 244, 222)}


def col(h):
    return np.array([int(h[i:i + 2], 16) for i in (1, 3, 5)], float) / 255


STONE = (col('#f4efe6'), col('#d6cbb8'), col('#9e9180'))
STONE_SIDE = (col('#5a4632'), col('#251a12'))
GOLD = (col('#ffe27a'), col('#f5a51c'), col('#b35a08'))
GOLD_SIDE = (col('#6e3a0c'), col('#2c1606'))
OUTLINE = col('#140c07')
MOSS = (col('#3f8f2a'), col('#5fbf38'), col('#2a5e1c'))


def ramp(stops, t):
    t = np.clip(t, 0, 1)[..., None]
    a, b, c = stops
    return np.where(t < 0.5, a * (1 - t * 2) + b * (t * 2), b * (1 - (t - 0.5) * 2) + c * ((t - 0.5) * 2))


def word_grid(word, gap=2):
    cols = []
    for i, ch in enumerate(word):
        g = np.array([[c == '#' for c in row] for row in GLYPHS[ch]])
        if i: cols.append(np.zeros((10, gap), bool))
        cols.append(g)
    return np.hstack(cols)


def letter_spans(word, gap=2):
    spans, x = [], 0
    for ch in word:
        w = len(GLYPHS[ch][0]); spans.append((x, x + w)); x += w + gap
    return spans


def cracks(mask, rng, n, cell):
    """Random hairline cracks inside the letter faces -> (dark crack mask, light edge mask)."""
    H, W = mask.shape
    dark = Image.new('L', (W, H), 0); dd = ImageDraw.Draw(dark)
    ys, xs = np.where(ndimage.binary_erosion(mask, iterations=max(2, cell // 5)))
    for _ in range(n):
        i = rng.integers(len(xs)); x, y = float(xs[i]), float(ys[i])
        ang = rng.uniform(0, 2 * np.pi); pts = [(x, y)]
        for _ in range(rng.integers(3, 7)):
            ang += rng.normal(0, 0.7); step = rng.uniform(0.25, 0.6) * cell
            x += np.cos(ang) * step; y += np.sin(ang) * step; pts.append((x, y))
            if rng.random() < 0.25:                                  # a short branch
                bx, by = x + np.cos(ang + 1.2) * cell * 0.4, y + np.sin(ang + 1.2) * cell * 0.4
                dd.line([(x, y), (bx, by)], fill=255, width=max(1, cell // 10))
        dd.line(pts, fill=255, width=max(2, cell // 7), joint='curve')
    d = (np.asarray(dark) > 0) & mask
    light = np.roll(np.roll(d, 1, 0), 1, 1) & mask & ~d
    return d, light


def letter_layer(word, cell, face, side, seed, depth_cells=1.25, tex=4, n_cracks=0, slash=None, moss=0.0):
    g = word_grid(word)
    h, w = g.shape
    depth = int(round(depth_cells * cell))
    pad = int(cell * 1.2) + depth
    H, W = h * cell + 2 * pad, w * cell + 2 * pad
    m = np.zeros((H, W), bool)
    m[pad:pad + h * cell, pad:pad + w * cell] = np.kron(g, np.ones((cell, cell), bool))
    yy = (np.arange(H)[:, None] - pad) / (h * cell) * np.ones((1, W))
    rng = np.random.default_rng(seed)
    t = yy * 0.95 + 0.02
    blocks = np.kron(rng.normal(0, 0.04, (h, w)), np.ones((cell, cell)))
    px = cell // tex
    texture = np.kron(rng.normal(0, 0.035, (h * tex, w * tex)), np.ones((px, px)))
    bt = np.zeros((H, W)); bt[pad:pad + h * cell, pad:pad + w * cell] = (blocks + texture)[:h * cell, :w * cell]
    rgb = ramp(face, t) * (1 + bt[..., None])
    # bevel
    e = max(2, cell // 6)
    inner = ndimage.binary_erosion(m, iterations=e)
    rim = m & ~inner
    up = m & ~np.roll(m, e, 0); lf = m & ~np.roll(m, e, 1)
    dn = m & ~np.roll(m, -e, 0); rt = m & ~np.roll(m, -e, 1)
    rgb = np.where((rim & (up | lf))[..., None], np.clip(rgb * 1.15 + 0.06, 0, 1), rgb)
    rgb = np.where((rim & (dn | rt) & ~(up | lf))[..., None], rgb * 0.7, rgb)
    if n_cracks:
        cd, cl = cracks(m, rng, n_cracks, cell)
        rgb = np.where(cd[..., None], rgb * 0.38, rgb)
        rgb = np.where(cl[..., None], np.clip(rgb * 1.12 + 0.04, 0, 1), rgb)
    if slash is not None:                                            # three claw marks raking across one letter
        x0, x1 = slash
        sl = Image.new('L', (W, H), 0); sd = ImageDraw.Draw(sl)
        cx = pad + (x0 + x1) / 2 * cell
        for k in (-1, 0, 1):
            ox = cx + k * cell * 1.5
            sd.line([(ox + cell * 2.2, pad + cell * 0.6), (ox - cell * 2.2, pad + h * cell - cell * 0.6)],
                    fill=255, width=int(cell * 0.75))
        sm = (np.asarray(sl) > 0) & m
        rgb = np.where(sm[..., None], col('#2a1a10') * 0.9, rgb)
        edge = np.roll(sm, -2, 1) & m & ~sm
        rgb = np.where(edge[..., None], np.clip(rgb * 1.2 + 0.08, 0, 1), rgb)
    # extruded side
    side_rgb = np.zeros((H, W, 3)); side_m = np.zeros((H, W), bool)
    for k in range(depth, 0, -1):
        sm2 = np.roll(np.roll(m, k, 0), k // 3, 1)
        tt = k / depth
        side_rgb[sm2] = side[0] * (1 - tt) + side[1] * tt; side_m |= sm2
    side_m &= ~m
    union = m | side_m
    out_m = ndimage.binary_dilation(union, iterations=max(3, cell // 3)) & ~union
    img = np.zeros((H, W, 4))
    img[out_m, :3] = OUTLINE; img[out_m, 3] = 1
    img[side_m, :3] = side_rgb[side_m]; img[side_m, 3] = 1
    img[m, :3] = np.clip(rgb[m], 0, 1); img[m, 3] = 1
    if moss:                                                         # clumps of blocky moss along the top edges
        top_cells = [(r, c) for r in range(h) for c in range(w) if g[r, c] and (r == 0 or not g[r - 1, c])]
        q = max(2, int(cell * 0.6))
        for r, c in top_cells:
            if rng.random() > moss: continue
            for _ in range(rng.integers(3, 7)):
                yy0 = pad + r * cell - q + rng.integers(-q // 2, q // 2 + 1)
                xx0 = pad + c * cell + rng.integers(0, cell)
                shade = MOSS[rng.integers(0, 3)]
                img[yy0:yy0 + q, xx0:xx0 + q, :3] = shade; img[yy0:yy0 + q, xx0:xx0 + q, 3] = 1
                img[yy0 + q:yy0 + q + 2, xx0:xx0 + q, :3] = MOSS[2] * 0.6; img[yy0 + q:yy0 + q + 2, xx0:xx0 + q, 3] = 1
    return img, m


def paste(canvas, layer, x, y):
    a = layer[..., 3:4]
    region = canvas[y:y + layer.shape[0], x:x + layer.shape[1]]
    region[..., :3] = region[..., :3] * (1 - a) + layer[..., :3] * a
    region[..., 3:] = region[..., 3:] * (1 - a) + a


def words(scale=2.0):
    c1, c2 = int(16 * scale), int(20 * scale)
    spans = letter_spans('PREHISTORIC')
    top, _ = letter_layer('PREHISTORIC', c1, STONE, STONE_SIDE, 3, n_cracks=60, slash=spans[7], moss=0.5)
    bot, bm = letter_layer('REBORN', c2, GOLD, GOLD_SIDE, 5, n_cracks=22)
    gap = int(-c1 * 0.95)
    W = max(top.shape[1], bot.shape[1]); H = top.shape[0] + bot.shape[0] + gap
    pad = int(30 * scale)
    canvas = np.zeros((H + 2 * pad, W + 2 * pad, 4))
    by = pad + top.shape[0] + gap; bx = pad + (W - bot.shape[1]) // 2
    glow = np.zeros(canvas.shape[:2]); glow[by:by + bot.shape[0], bx:bx + bot.shape[1]] = bm
    glow = np.asarray(Image.fromarray((glow * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(c2 * 1.2)), float) / 255
    canvas[..., :3] = col('#ff9a1e'); canvas[..., 3] = np.clip(glow * 1.3, 0, 0.7)
    paste(canvas, bot, bx, by)
    paste(canvas, top, pad + (W - top.shape[1]) // 2, pad)
    return Image.fromarray((np.clip(canvas, 0, 1) * 255).astype(np.uint8), 'RGBA')


def sprite(rows, pal, px):
    h, w = len(rows), len(rows[0])
    img = np.zeros((h, w, 4), np.uint8)
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.': img[y, x] = (*pal[ch], 255)
    return Image.fromarray(img, 'RGBA').resize((w * px, h * px), Image.NEAREST)


def bone(px, length=16, angle=30):
    """A blocky bone: a shaft with double knobs at both ends, drawn on a small grid then rotated in 15-degree steps."""
    L = length; grid = np.zeros((7, L + 4), int)
    grid[2:5, 2:L + 2] = 2                       # shaft
    for x0 in (0, L + 1):
        grid[0:3, x0:x0 + 3] = 2; grid[4:7, x0:x0 + 3] = 2
    rows = []
    for y in range(grid.shape[0]):
        rows.append(''.join('B' if v else '.' for v in grid[y]))
    # shading: lower half darker
    rows = [r.replace('B', 'b') if i >= 4 else r for i, r in enumerate(rows)]
    pal = dict(BONE)
    im = sprite(rows, pal, px)
    # outline
    a = np.asarray(im)[..., 3] > 0
    ring = ndimage.binary_dilation(a, iterations=max(2, px // 3)) & ~a
    out = np.asarray(im).copy(); out[ring] = (*BONE['O'], 255)
    pad = px * 2
    big = np.zeros((out.shape[0] + 2 * pad, out.shape[1] + 2 * pad, 4), np.uint8); big[pad:-pad, pad:-pad] = out
    return Image.fromarray(big, 'RGBA').rotate(angle, resample=Image.NEAREST, expand=True)


def plaque(text, px):
    """A dark wooden plaque with the text in a cream pixel font and brass rivets."""
    glyph_w = 6; tw = len(text) * glyph_w - 1
    pad_x, pad_y = 10, 4
    gw, gh = tw + 2 * pad_x, 7 + 2 * pad_y
    rng = np.random.default_rng(9)
    img = np.zeros((gh, gw, 4))
    wood = np.array([96, 60, 34]) / 255
    for y in range(gh):
        for x in range(gw):
            grain = 0.08 * np.sin(x * 0.35 + y * 1.7) + rng.normal(0, 0.03)
            img[y, x, :3] = wood * (1 + grain) * (1.12 if y < 2 else (0.75 if y > gh - 3 else 1))
            img[y, x, 3] = 1
    img[0, :, :3] = img[-1, :, :3] = img[:, 0, :3] = img[:, -1, :3] = OUTLINE
    for (yy, xx) in ((2, 3), (2, gw - 4), (gh - 3, 3), (gh - 3, gw - 4)):
        img[yy, xx, :3] = col('#ffd36a'); img[yy + 1, xx, :3] = col('#a8701c')
    x = pad_x
    for ch in text:
        for r, row in enumerate(SMALL.get(ch, SMALL[' '])):
            for c, v in enumerate(row):
                if v == '#':
                    img[pad_y + r + 1, x + c + 1, :3] = (0.12, 0.07, 0.04)     # shadow
                    img[pad_y + r, x + c, :3] = col('#ffe9b8')
        x += glyph_w
    return Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8), 'RGBA').resize((gw * px, gh * px), Image.NEAREST)


def emblem(px):
    """Fossil skull over crossed bones."""
    sk = sprite(SKULL, BONE, int(px * 1.25))
    left = bone(px, 14, -22)                                   # high on the outside, dipping towards the skull
    right = left.transpose(Image.FLIP_LEFT_RIGHT)
    gap = -px * 4
    W = left.width + sk.width + right.width + 2 * gap; H = max(sk.height, left.height) + px * 2
    im = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    im.alpha_composite(left, (0, (H - left.height) // 2))
    im.alpha_composite(right, (W - right.width, (H - right.height) // 2))
    im.alpha_composite(sk, ((W - sk.width) // 2, (H - sk.height) // 2 + px))
    return im


def title(scale=2.0, tagline='- A DINOSAUR MOD FOR MINECRAFT -'):
    wm = words(scale)
    em = emblem(int(9 * scale))
    pl = plaque(tagline, int(4 * scale))
    W = max(wm.width, pl.width + 40, em.width)
    ey = wm.height - int(em.height * 0.38)                     # the skull tucks under REBORN...
    py = ey + int(em.height * 0.9)                             # ...and sits on the plaque
    H = py + pl.height
    out = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    out.alpha_composite(wm, ((W - wm.width) // 2, 0))
    out.alpha_composite(pl, ((W - pl.width) // 2, py))
    out.alpha_composite(em, ((W - em.width) // 2, ey))
    return out.crop(out.getbbox())


if __name__ == '__main__':
    d = os.path.join(ROOT, 'docs', 'branding'); os.makedirs(d, exist_ok=True)
    w = words(2.0); w = w.crop(w.getbbox()); w.save(os.path.join(d, 'wordmark.png'), optimize=True)
    t = title(2.0); t.save(os.path.join(d, 'title.png'), optimize=True)
    print('wordmark', w.size, 'title', t.size)
