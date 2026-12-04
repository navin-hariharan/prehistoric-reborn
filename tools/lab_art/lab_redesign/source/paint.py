"""Procedural pixel-art texturing: every box face is painted from its material; faces are packed into an atlas
(Minecraft box-UV layout) with a colour layer and a glow (fullbright) layer."""
import math
import hashlib
import numpy as np

FACES = ('west', 'north', 'east', 'south', 'up', 'down')


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))


def ramp(cols, t):
    """t in [0,1] array -> colour from a list of rgb stops"""
    cols = np.array(cols, float)
    n = len(cols) - 1
    x = np.clip(t, 0, 1) * n
    i = np.minimum(x.astype(int), n - 1)
    f = (x - i)[..., None]
    return cols[i] * (1 - f) + cols[i + 1] * f


def quant(c, levels=5):
    return c  # (kept for experimentation)


def vnoise(w, h, rng, scale=3):
    """smooth-ish value noise in [0,1], pixel-art blotchy"""
    gw, gh = max(2, w // scale + 2), max(2, h // scale + 2)
    g = rng.random((gh, gw))
    ys = np.linspace(0, gh - 1.001, h)
    xs = np.linspace(0, gw - 1.001, w)
    y0 = ys.astype(int)
    x0 = xs.astype(int)
    fy = (ys - y0)[:, None]
    fx = (xs - x0)[None, :]
    a = g[y0][:, x0]
    b = g[y0][:, x0 + 1]
    c = g[y0 + 1][:, x0]
    d = g[y0 + 1][:, x0 + 1]
    return a * (1 - fx) * (1 - fy) + b * fx * (1 - fy) + c * (1 - fx) * fy + d * fx * fy


def bevel(img, face, strength=0.18, size=1):
    """light from the top-left: lighter top/left rims, darker bottom/right rims"""
    h, w = img.shape[:2]
    if w < 3 or h < 3:
        return img
    m = np.ones((h, w))
    m[:size, :] += strength
    m[:, :size] += strength * 0.6
    m[-size:, :] -= strength * 1.1
    m[:, -size:] -= strength * 0.8
    img[..., :3] = np.clip(img[..., :3] * m[..., None], 0, 255)
    return img


# --------------------------------------------------------------------------------------------- materials
# every painter returns (rgba uint8 HxWx4, glow float HxWx3 0..255)

def _solid(w, h, c, a=255):
    img = np.zeros((h, w, 4), float)
    img[..., :3] = c
    img[..., 3] = a
    return img


def m_basalt(w, h, face, rng, o):
    t = vnoise(w, h, rng, 3) * 0.7 + rng.random((h, w)) * 0.3
    c = ramp([rgb('#1c1e24'), rgb('#2c2f38'), rgb('#40444f'), rgb('#59606d')], t)
    img = np.dstack([c, np.full((h, w), 255.0)])
    # quartz flecks
    for _ in range(max(1, w * h // 40)):
        x, y = rng.integers(0, w), rng.integers(0, h)
        img[y, x, :3] = rgb('#9aa6b8') if rng.random() < .6 else rgb('#c4cfdd')
    # fine cracks
    if rng.random() < .8:
        x, y = rng.integers(0, w), rng.integers(0, h)
        for _ in range(rng.integers(3, 8)):
            if 0 <= x < w and 0 <= y < h:
                img[y, x, :3] = rgb('#15161b')
            x += rng.integers(-1, 2)
            y += 1
    glow = np.zeros((h, w, 3))
    if o.get('moss') and face in ('up', 'north', 'south', 'east', 'west'):
        n = vnoise(w, h, rng, 2)
        edge = np.linspace(1, 0, h)[:, None] if face != 'up' else np.ones((h, 1)) * .6
        mask = (n * 0.6 + edge * 0.55) > 0.78 if face != 'up' else (n > 0.62)
        mc = ramp([rgb('#2b4a24'), rgb('#3f6b2e'), rgb('#5c9140')], rng.random((h, w)))
        img[..., :3] = np.where(mask[..., None], mc, img[..., :3])
    inl = o.get('inlay')
    if inl and face in o.get('inlay_faces', ('north',)) and h >= 3:
        col = {'amber': rgb('#ffb02e'), 'teal': rgb('#3dffe0'), 'pink': rgb('#ff4fb0')}[inl]
        y = o.get('inlay_y', h // 2)
        for x in range(1, w - 1):
            img[y, x, :3] = col
            glow[y, x] = col
    if o.get('glyph') == 'ammonite' and face == 'north' and w >= 8 and h >= 6:
        cx, cy = w * .5, h * .5
        r0 = min(w, h) * .42
        for a in np.linspace(0, 4.4 * math.pi, 120):
            r = r0 * (a / (4.4 * math.pi)) + .3
            x, y = int(cx + r * math.cos(a)), int(cy + r * math.sin(a))
            if 1 <= x < w - 1 and 1 <= y < h - 1:
                img[y, x, :3] = rgb('#8d97a6')
    return img, glow


def m_graphite(w, h, face, rng, o):
    yy, xx = np.mgrid[0:h, 0:w]
    weave = ((xx + yy) // 2 % 2).astype(float)
    t = 0.38 + weave * 0.12 + rng.random((h, w)) * 0.12
    c = ramp([rgb('#20242b'), rgb('#313740'), rgb('#444c58'), rgb('#5f6a79')], t)
    img = np.dstack([c, np.full((h, w), 255.0)])
    if w >= 6 and h >= 6 and o.get('panel', True):
        img[0, :, :3] *= .6
        img[:, 0, :3] *= .6
        for (x, y) in ((1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2)):
            img[y, x, :3] = rgb('#8d98a8')
    img = bevel(img, face, .22)
    glow = np.zeros((h, w, 3))
    inl = o.get('inlay')
    if inl and face in o.get('inlay_faces', ('north',)) and h >= 3:
        col = {'amber': rgb('#ffb02e'), 'teal': rgb('#3dffe0'), 'pink': rgb('#ff4fb0')}[inl]
        y = o.get('inlay_y', h // 2)
        x0, x1 = o.get('inlay_x', (1, w - 1))
        for x in range(x0, x1):
            img[y, x, :3] = col
            glow[y, x] = col
    return img, glow


def m_bone(w, h, face, rng, o):
    yy, xx = np.mgrid[0:h, 0:w]
    stri = vnoise(w, h, rng, 2) * 0.5 + (np.sin(xx * 1.3 + vnoise(w, h, rng, 4) * 6) * .5 + .5) * .35
    t = 0.45 + stri * 0.45 + rng.random((h, w)) * 0.1
    c = ramp([rgb('#8f7d5c'), rgb('#bba784'), rgb('#dccfa8'), rgb('#f2e9ca')], t)
    img = np.dstack([c, np.full((h, w), 255.0)])
    for _ in range(max(0, w * h // 60)):
        x, y = rng.integers(0, w), rng.integers(0, h)
        img[y, x, :3] = rgb('#8a7857')
    img = bevel(img, face, .16)
    return img, np.zeros((h, w, 3))


def m_titanium(w, h, face, rng, o):
    yy, xx = np.mgrid[0:h, 0:w]
    t = 0.5 + (rng.random((h, 1)) - .5) * 0.5 + rng.random((h, w)) * .12
    c = ramp([rgb('#5e6876'), rgb('#848f9f'), rgb('#aab4c3'), rgb('#d6dde8')], t)
    img = np.dstack([c, np.full((h, w), 255.0)])
    img = bevel(img, face, .2)
    return img, np.zeros((h, w, 3))


def m_obsidian(w, h, face, rng, o):
    yy, xx = np.mgrid[0:h, 0:w]
    sheen = np.clip(1 - np.abs(((xx + yy * 1.0) % 11) - 5) / 3, 0, 1) * .5
    t = 0.12 + sheen * .5 + rng.random((h, w)) * .08
    c = ramp([rgb('#07080b'), rgb('#12141d'), rgb('#232640'), rgb('#4a4478')], t)
    img = np.dstack([c, np.full((h, w), 255.0)])
    return bevel(img, face, .15), np.zeros((h, w, 3))


def m_moss(w, h, face, rng, o):
    t = vnoise(w, h, rng, 2) * .6 + rng.random((h, w)) * .4
    c = ramp([rgb('#1f3a1b'), rgb('#33592a'), rgb('#4f8a3a'), rgb('#78b857')], t)
    return np.dstack([c, np.full((h, w), 255.0)]), np.zeros((h, w, 3))


def m_amber(w, h, face, rng, o):
    """translucent resin with bright streaks; options: bug (a trapped insect on the north face)"""
    yy, xx = np.mgrid[0:h, 0:w]
    n = vnoise(w, h, rng, 3)
    streak = np.clip(1 - np.abs(((xx * 1.0 + yy * 1.6) % 9) - 4) / 2.2, 0, 1)
    t = 0.35 + n * .35 + streak * .3
    c = ramp([rgb('#b9561a'), rgb('#f08a1c'), rgb('#ffb92f'), rgb('#ffe27a')], t)
    a = np.full((h, w), float(o.get('alpha', 175.0)))
    a += streak * 40
    img = np.dstack([c, a])
    glow = np.dstack([c * .32]) * (o.get('glow', 1.0))
    if o.get('bug') and face in ('north', 'south', 'east', 'west') and w >= 4 and h >= 4:
        cx, cy = w // 2, h // 2
        bug = [(0, 0), (1, 0), (-1, 0), (0, 1), (0, -1), (2, -1), (-2, -1), (2, 1), (-2, 1)]
        for dx, dy in bug:
            x, y = cx + dx, cy + dy
            if 0 <= x < w and 0 <= y < h:
                img[y, x, :3] = rgb('#2a1608')
                img[y, x, 3] = 255
                glow[y, x] = 0
    return np.clip(img, 0, 255), glow


def m_glass(w, h, face, rng, o):
    yy, xx = np.mgrid[0:h, 0:w]
    tint = o.get('tint', '#aef2ec')
    base = np.array(rgb(tint), float)
    a = np.full((h, w), float(o.get('alpha', 46.0)))
    c = np.tile(base, (h, w, 1))
    refl = np.clip(1 - np.abs(((xx * 1.0 + yy * 1.0) % 12) - 3) / 1.5, 0, 1)
    a += refl * 90
    c = c * (1 - refl[..., None] * .3) + 255 * refl[..., None] * .3
    # rim
    a[0, :] = a[-1, :] = a[:, 0] = a[:, -1] = np.maximum(a[0, :1], 120)
    img = np.dstack([c, a])
    return np.clip(img, 0, 255), np.zeros((h, w, 3))


LIQ = {'teal': ('#0b8f86', '#1fd9c8', '#7dfff0'), 'amber': ('#c2650c', '#ff9d1e', '#ffd36a'),
       'pink': ('#a3124f', '#ff3a96', '#ff9ccc'), 'green': ('#2a9a1c', '#5ff03c', '#c2ff8c'),
       'violet': ('#5a2fb8', '#9a64ff', '#d3b5ff')}


def m_liquid(w, h, face, rng, o):
    k = o.get('color', 'teal')
    a0, a1, a2 = (rgb(x) for x in LIQ[k])
    n = vnoise(w, h, rng, 2)
    t = 0.12 + n * .42
    c = ramp([a0, a1, a2], t)
    img = np.dstack([c, np.full((h, w), float(o.get('alpha', 205.0)))])
    for _ in range(max(1, w * h // 14)):   # bubbles
        x, y = rng.integers(0, w), rng.integers(0, h)
        img[y, x, :3] = a2
        img[y, x, 3] = 255
    if face == 'up':
        img[..., :3] = ramp([a1, a2], .5 + n * .5)
    glow = img[..., :3] * o.get('glow', .62)
    return img, glow


def m_led(w, h, face, rng, o):
    k = o.get('color', 'teal')
    col = {'teal': rgb('#43ffe6'), 'amber': rgb('#ffb43a'), 'red': rgb('#ff4a3a'), 'white': rgb('#f4fffc'),
           'pink': rgb('#ff5cb8'), 'green': rgb('#7dff4a')}[k]
    img = _solid(w, h, col)
    if w > 2 and h > 2:
        img[0, :, :3] *= .8
        img[-1, :, :3] *= .8
    return img, img[..., :3].copy()


def m_screen(w, h, face, rng, o):
    img = _solid(w, h, rgb('#04101a'))
    glow = np.zeros((h, w, 3))
    if o.get('status'):
        # a live status display: the renderer draws the readout; the glass shows faint scanlines and a dim tint
        col = np.array({'teal': rgb('#3dffe0'), 'amber': rgb('#ffb02e'), 'pink': rgb('#ff4fb0')}[o.get('color', 'teal')], float)
        if face == 'north':
            for y in range(h):
                img[y, :, :3] = rgb('#061722') if y % 2 else rgb('#04101a')
            glow[...] = col * 0.10
        return img, glow
    if face == 'north' or o.get('all'):
        col = {'teal': rgb('#3dffe0'), 'amber': rgb('#ffb02e'), 'pink': rgb('#ff4fb0')}[o.get('color', 'teal')]
        col2 = {'teal': rgb('#ffb02e'), 'amber': rgb('#3dffe0'), 'pink': rgb('#3dffe0')}[o.get('color', 'teal')]

        def put(x, y, c):
            if 0 <= x < w and 0 <= y < h:
                img[y, x, :3] = c
                glow[y, x] = c
        # header rule
        for x in range(1, w - 1):
            if x % 5 != 4:
                put(x, 1, col)
        if h >= 5:
            # bar chart in the lower part
            for x in range(1, w - 1, 2):
                bh = int(rng.integers(1, max(2, h - 3)))
                for y in range(h - 2, h - 2 - bh, -1):
                    put(x, y, col if (x // 2) % 3 else col2)
            if w >= 8 and h >= 7:
                # waveform
                for x in range(1, w - 1):
                    put(x, 3 + int(round(math.sin(x * 0.9) * 0.9)), col2)
    return img, glow


def m_egg(w, h, face, rng, o):
    t = vnoise(w, h, rng, 2) * .5 + rng.random((h, w)) * .2 + .3
    c = ramp([rgb('#b8a77c'), rgb('#d8cba2'), rgb('#efe5c4'), rgb('#faf3dc')], t)
    img = np.dstack([c, np.full((h, w), 255.0)])
    for _ in range(max(2, w * h // 9)):
        x, y = rng.integers(0, w), rng.integers(0, h)
        img[y, x, :3] = rgb('#6c7a3a') if rng.random() < .5 else rgb('#8a6a44')
    return img, np.zeros((h, w, 3))


def m_steel(w, h, face, rng, o):
    img = _solid(w, h, rgb('#c9d2de'))
    img[..., :3] *= (0.8 + rng.random((h, w, 1)) * .25)
    glow = np.zeros((h, w, 3))
    if o.get('tip'):
        glow[-max(1, h // 4):, :] = rgb('#7dfff0')
    return img, glow


def m_ember(w, h, face, rng, o):
    t = vnoise(w, h, rng, 2) * .7 + rng.random((h, w)) * .3
    c = ramp([rgb('#7a1d05'), rgb('#e2510c'), rgb('#ffb02e'), rgb('#fff1a8')], t)
    img = np.dstack([c, np.full((h, w), 255.0)])
    return img, img[..., :3].copy() * .9


def m_rubber(w, h, face, rng, o):
    """black hose / cable with a faint ribbing"""
    yy, xx = np.mgrid[0:h, 0:w]
    t = 0.3 + ((xx + yy) % 2) * 0.12 + rng.random((h, w)) * 0.08
    c = ramp([rgb('#0d0f12'), rgb('#1b1f25'), rgb('#2c323b')], t)
    return np.dstack([c, np.full((h, w), 255.0)]), np.zeros((h, w, 3))


def m_leaf(w, h, face, rng, o):
    t = vnoise(w, h, rng, 2)
    c = ramp([rgb('#17380f'), rgb('#2c6b1d'), rgb('#4aa233'), rgb('#86d95b')], t)
    return np.dstack([c, np.full((h, w), 255.0)]), np.zeros((h, w, 3))


MATS = {k[2:]: v for k, v in globals().items() if k.startswith('m_')}


class Atlas:
    def __init__(self, size=128):
        self.size = size
        self.color = np.zeros((size, size, 4), np.uint8)
        self.glow = np.zeros((size, size, 3), np.uint8)
        self.rects = {}
        self.x = self.y = 0
        self.rowh = 0

    def alloc(self, w, h):
        if self.x + w > self.size:
            self.x = 0
            self.y += self.rowh
            self.rowh = 0
        if self.y + h > self.size:
            raise RuntimeError('atlas full %d' % self.size)
        u, v = self.x, self.y
        self.x += w
        self.rowh = max(self.rowh, h)
        return u, v


def seed_of(key):
    return int(hashlib.md5(repr(key).encode()).hexdigest()[:8], 16)


def build_atlas(model, size=128):
    """assigns box.uv = (u, v) for every box (sharing identical boxes) and paints the atlas"""
    at = Atlas(size)
    boxes = [b for p in model.parts() for b in p.boxes]
    shared = {}
    for b in boxes:
        d = tuple(int(math.ceil(x - 1e-6)) for x in b.size)
        b.key = (d, tuple(np.round(b.size, 3)), b.mat, tuple(sorted((k, str(v)) for k, v in b.opts.items())))
        shared.setdefault(b.key, []).append(b)
    order = sorted(shared, key=lambda k: -(k[0][1] + k[0][2]))
    for key in order:
        dx, dy, dz = key[0]
        W, H = 2 * (dx + dz), dy + dz
        u, v = at.alloc(W, H)
        rng = np.random.default_rng(seed_of(key))
        painter = MATS[key[2]]
        opts = shared[key][0].opts
        regions = {'west': (u, v + dz, dz, dy), 'north': (u + dz, v + dz, dx, dy), 'east': (u + dz + dx, v + dz, dz, dy),
                   'south': (u + dz + dx + dz, v + dz, dx, dy), 'up': (u + dz, v, dx, dz), 'down': (u + dz + dx, v, dx, dz)}
        for f, (fu, fv, fw, fh) in regions.items():
            if fw <= 0 or fh <= 0:
                continue
            img, glow = painter(fw, fh, f, rng, opts)
            at.color[fv:fv + fh, fu:fu + fw] = np.clip(img, 0, 255).astype(np.uint8)
            at.glow[fv:fv + fh, fu:fu + fw] = np.clip(glow, 0, 255).astype(np.uint8)
        for b in shared[key]:
            b.uv = (u, v)
    return at
