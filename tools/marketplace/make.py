"""The marketplace gallery (CurseForge / Modrinth media): 1920 x 1080 pictures made from the real models.

    python3 tools/marketplace/make.py            # every picture -> docs/marketplace/
    python3 tools/marketplace/make.py hero lab   # only these

The animals are rendered from the shipped models and textures in their real animation poses
(tools/docs_images/render.py --shot, cached in build/marketplace/renders/); the scenes around them - skies, voxel
landscapes, light, text - are painted here (paint.py).
"""
import os
import subprocess
import sys

import numpy as np
from PIL import Image, ImageFilter

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import paint as P  # noqa: E402
from paint import Canvas, light, load, shadow, text, W, H  # noqa: E402

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUT = os.path.join(ROOT, 'docs', 'marketplace')
CACHE = os.path.join(ROOT, 'build', 'marketplace', 'renders')
BRAND = os.path.join(ROOT, 'docs', 'branding')
os.makedirs(OUT, exist_ok=True)
os.makedirs(CACHE, exist_ok=True)


def shot(sp, pose='', yaw=-0.5, pitch=0.12, size=1800, variant=''):
    """A render of the real model (cached)."""
    name = f'{sp}_{pose or "hero"}_{variant or "def"}_{yaw:+.2f}_{pitch:+.2f}_{size}.png'.replace('+', 'p').replace('-', 'm')
    path = os.path.join(CACHE, name)
    if not os.path.exists(path):
        subprocess.run([sys.executable, os.path.join(ROOT, 'tools', 'docs_images', 'render.py'), sp,
                        f'--shot={pose},{yaw},{pitch},{size},{variant},{path}'], cwd=ROOT, check=True,
                       stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    return path


def brand(img, x=None, y=36, width=430):
    """The wordmark in a corner."""
    wm = Image.open(os.path.join(BRAND, 'wordmark.png')).convert('RGBA')
    wm = wm.crop(wm.getbbox())
    wm = wm.resize((width, round(wm.height * width / wm.width)), Image.LANCZOS)
    if x is None:
        x = W - width - 40
    img.paste(wm, (x, y), wm)
    return wm.size


def save(img, name):
    path = os.path.join(OUT, name + '.png')
    img.convert('RGB').save(path, optimize=True)
    small = img.convert('RGB').resize((960, 540), Image.LANCZOS)
    small.save(os.path.join(ROOT, 'build', 'marketplace', name + '_preview.png'))
    print('wrote', os.path.relpath(path, ROOT))


def headline(img, x, y, title, sub=None, size=118, color=(255, 244, 222), accent=(244, 170, 60), anchor='la', sub_size=34,
             kicker=None):
    """A big condensed headline (an accent bar above it), an optional kicker line and a sub-line."""
    if kicker:
        text(img, (x, y - 18), kicker, 'bold', 28, accent, anchor[0] + 's', spacing=5)
    text(img, (x, y), title, 'head', size, color, anchor)
    if sub:
        for i, line in enumerate(sub.split('\n')):
            text(img, (x, y + size * 1.18 + i * sub_size * 1.35), line, 'medium', sub_size, (236, 226, 210), anchor)


# =============================================================================== the pictures
def hero():
    SX, SY = 1330, 470
    c = Canvas().sky((20, 24, 50), (170, 84, 64), (255, 182, 104), 0.62)
    c.glow(SX, SY, 760, (255, 140, 60), 0.6, 1.5).glow(SX, SY, 300, (255, 226, 170), 0.7, 2.0).sun(SX, SY, 62)
    c.clouds(40, 470, (255, 150, 100), 0.6, seed=4, scale=320, cover=0.5)
    c.clouds(90, 380, (80, 50, 80), 0.5, seed=9, scale=210, cover=0.58)
    c.rays(SX, SY, (255, 196, 130), 0.1, count=26)
    # pterosaurs wheeling in the sky
    for x, y, h, fl in [(420, 250, 70, False), (560, 190, 46, True), (980, 140, 38, False), (1640, 150, 54, True)]:
        pt = P.silhouette(load(shot('pteranodon', 'glide', yaw=-1.2, pitch=0.9, size=900), height=h, flip=fl), (60, 34, 40), 0.85)
        c.paste(pt, x, y)
    g1 = c.ridge(640, 220, (128, 70, 70), seed=2, block=12, haze=(250, 170, 120), haze_amt=0.35)
    c.trees(g1, (128, 70, 70), seed=31, block=8, count=50, hmin=24, hmax=60, crown=(2, 4), haze=(250, 170, 120), haze_amt=0.35)
    # a Brachiosaurus browsing on the far ridge, blue with distance
    br = load(shot('brachiosaurus', 'idle', yaw=-1.25, pitch=0.05, size=1400), height=330)
    br = light(br, key=(150, 110, 110), key_gain=0.45, rim=(255, 180, 120), rim_px=3, rim_amt=0.6, haze=(214, 132, 104), haze_amt=0.62)
    c.paste(br, 470, int(g1[600]) - br.height + 40)
    c.fog(650, 80, (255, 186, 136), 0.42)
    g2 = c.ridge(790, 150, (64, 42, 42), seed=5, block=14, haze=(220, 130, 96), haze_amt=0.15)
    c.trees(g2, (64, 42, 42), seed=11, block=12, count=40, hmin=50, hmax=150, crown=(3, 6), haze=(220, 130, 96), haze_amt=0.15)
    c.fog(820, 50, (200, 110, 80), 0.3)
    c.ridge(960, 60, (20, 16, 14), seed=8, block=20, top_color=(50, 36, 26))
    trex = light(load(shot('tyrannosaurus_rex', 'act_ROAR', yaw=-0.55, pitch=0.12), height=930), key=(255, 200, 160), key_gain=0.85,
                 rim=(255, 210, 140), rim_side=1, rim_px=4, rim_amt=0.75)
    shadow(c, 1360, 1040, 420, 36, 0.65)
    c.paste(trex, 930, 1050 - trex.height + 14)
    c.gradient(900, 1080, (10, 7, 5), 0.0, 0.8)
    c.hgradient(0, 1000, (10, 8, 12), 0.7, 0.0)
    c.vignette(0.45).grain()
    img = c.image().convert('RGBA')
    brand(img, x=70, y=80, width=600)
    text(img, (78, 400), 'THE PAST HAS TEETH.', 'head', 92, (255, 236, 200), 'la', glow=(255, 110, 30))
    text(img, (82, 525), '125 prehistoric animals for Minecraft that see,', 'medium', 36, (240, 226, 206))
    text(img, (82, 572), 'hear, hunt - and react to you.', 'medium', 36, (240, 226, 206))
    P.pill(img, (80, 650, 600, 712), radius=31)
    text(img, (340, 681), 'NEOFORGE  ·  FABRIC  ·  FORGE  ·  1.21.1', 'bold', 23, (255, 214, 140), 'mm', shadow=False)
    save(img, '01_hero')


def landscape(c, far, mid, near, haze, seed=0, y=(640, 790, 960), fog=None, trees=True):
    """Three voxel ridges with blocky jungle trees, hazier with distance."""
    g1 = c.ridge(y[0], 200, far, seed=seed + 2, block=12, haze=haze, haze_amt=0.35)
    if trees:
        c.trees(g1, far, seed=seed + 31, block=8, count=50, hmin=24, hmax=60, crown=(2, 4), haze=haze, haze_amt=0.35)
    c.fog(y[0] + 10, 80, fog or haze, 0.42)
    g2 = c.ridge(y[1], 150, mid, seed=seed + 5, block=14, haze=haze, haze_amt=0.15)
    if trees:
        c.trees(g2, mid, seed=seed + 11, block=12, count=40, hmin=50, hmax=150, crown=(3, 6), haze=haze, haze_amt=0.15)
    c.fog(y[1] + 30, 50, fog or haze, 0.3)
    g3 = c.ridge(y[2], 60, near, seed=seed + 8, block=20)
    return g1, g2, g3


def lit(sp, pose='', yaw=-0.5, pitch=0.12, h=500, flip=False, size=1800, variant='', **kw):
    return light(load(shot(sp, pose, yaw, pitch, size, variant), height=h, flip=flip), **kw)


def place(c, im, cx, ground, shadow_w=None, sh=0.55):
    """Stands an animal with its feet on `ground` (y), centred on cx, with a contact shadow."""
    sw = shadow_w or im.width * 0.42
    shadow(c, cx, ground - 4, sw, max(10, sw * 0.09), sh)
    c.paste(im, int(cx - im.width / 2), int(ground - im.height + im.height * 0.015))


def caption_block(img, x, y, kicker, title, lines, size=104, accent=(244, 170, 60), anchor='l'):
    text(img, (x, y), kicker, 'bold', 26, accent, anchor + 's', spacing=4)
    text(img, (x, y + 14), title, 'head', size, (255, 244, 224), anchor + 'a')
    for i, line in enumerate(lines):
        text(img, (x, y + 30 + size * 1.08 + i * 46), line, 'medium', 33, (236, 226, 210), anchor + 'a')


# ----------------------------------------------------------------- 3. the genetics lab
def lab():
    c = Canvas().sky((8, 14, 20), (14, 30, 36), (18, 50, 52), 0.9)
    c.glow(960, 640, 900, (40, 200, 180), 0.25, 1.6).glow(1400, 300, 500, (255, 160, 60), 0.12, 2)
    # floor tiles
    yy = np.arange(1080)[:, None]
    c.gradient(760, 1080, (6, 10, 12), 0.0, 0.9)
    names = ['extractor', 'sequencer', 'hybridizer', 'synthesizer', 'embryonic', 'calcifier', 'incubator']
    xs = [150, 420, 690, 960, 1230, 1500, 1770]
    for i, (n, x) in enumerate(zip(names, xs)):
        m = load(os.path.join(CACHE, f'lab_{n}.png'), height=300 if i % 2 == 0 else 280)
        place(c, m, x, 930 if i % 2 == 0 else 880, sh=0.6)
    # the DNA flow line under the machines
    c.vignette(0.55).grain()
    img = c.image().convert('RGBA')
    caption_block(img, 960, 150, 'THE GENETICS LAB', 'CREATE LIFE FROM DNA', [], size=112, anchor='m')
    text(img, (960, 330), 'Take blood from Minecraft animals, extract and splice their DNA, grow an embryo,', 'medium', 33, (220, 236, 232), 'mm')
    text(img, (960, 376), 'calcify an egg, incubate it - and hatch a dinosaur. Seven working machines, 125 formulas.', 'medium', 33, (220, 236, 232), 'mm')
    steps = ['BLOOD', 'DNA', 'HYBRID', 'SYNTHESIS', 'EMBRYO', 'EGG', 'HATCH']
    for i, (sname, x) in enumerate(zip(steps, xs)):
        text(img, (x, 1010), sname, 'bold', 24, (120, 240, 220), 'mm', spacing=3)
        if i < len(steps) - 1:
            text(img, ((x + xs[i + 1]) / 2, 1010), '>', 'black', 26, (255, 170, 70), 'mm')
    brand(img, x=40, y=30, width=300)
    save(img, '02_genetics_lab')


# ----------------------------------------------------------------- 4. flight
def flight():
    c = Canvas().sky((40, 86, 160), (130, 178, 220), (250, 214, 170), 0.85)
    c.glow(1500, 820, 800, (255, 200, 140), 0.45, 1.4)
    c.clouds(380, 1000, (255, 244, 236), 0.85, seed=21, scale=380, cover=0.48)
    c.clouds(500, 1080, (238, 220, 214), 0.75, seed=23, scale=300, cover=0.5)
    c.clouds(820, 1080, (255, 250, 246), 0.9, seed=29, scale=260, cover=0.45)
    for x, y, h, fl, sp in [(230, 560, 130, True, 'pteranodon'), (820, 120, 90, False, 'pteranodon'), (480, 760, 100, True, 'tropeognathus')]:
        b = lit(sp, 'glide', yaw=0.6, pitch=0.8, h=h, flip=fl, size=1200, key=(255, 236, 210), rim=(255, 244, 220), rim_side=0,
                rim_px=3, haze=(190, 210, 236), haze_amt=0.25, shade_bottom=0.25)
        c.paste(b, x, y)
    q = lit('quetzalcoatlus', 'glide', yaw=0.6, pitch=0.8, h=760, size=2200, key=(255, 236, 214), key_gain=0.95,
            rim=(255, 246, 226), rim_side=0, rim_px=4, rim_amt=0.6, shade_bottom=0.3)
    c.paste(q, 1920 - q.width + 120, 180)
    c.gradient(0, 420, (16, 30, 70), 0.45, 0.0)
    c.vignette(0.3).grain(0.02)
    img = c.image().convert('RGBA')
    caption_block(img, 80, 150, 'TAME  ·  SADDLE  ·  FLY', 'TAKE TO THE SKIES', [
        'Ride the Pteranodon - or the Quetzalcoatlus, the', 'largest animal that ever flew. They bank, soar,',
        'flap and glide, and swoop down out of the sky.'], size=118, accent=(255, 214, 120))
    brand(img, x=80, y=1080 - 150, width=330)
    save(img, '03_flight')


# ----------------------------------------------------------------- 5. the raptor pack
def raptors():
    c = Canvas().sky((6, 10, 24), (20, 40, 66), (52, 86, 110), 0.7)
    c.glow(1450, 250, 380, (180, 210, 255), 0.35, 1.8).sun(1450, 250, 54, (236, 242, 255))
    c.clouds(100, 400, (70, 90, 130), 0.4, seed=33, scale=260, cover=0.56)
    landscape(c, (34, 50, 66), (16, 26, 34), (8, 12, 14), (60, 90, 112), seed=40)
    for sp, pose, cx, gy, h, fl, haze in [('velociraptor', 'stalk', 560, 820, 300, False, 0.35),
                                          ('velociraptor', 'threat', 1660, 840, 330, True, 0.3),
                                          ('velociraptor', 'act_POUNCE', 1130, 1010, 560, False, 0.0)]:
        r = lit(sp, pose, yaw=-0.45 if not fl else -0.6, pitch=0.12, h=h, flip=fl, key=(160, 190, 230), key_gain=0.7,
                rim=(200, 226, 255), rim_side=1 if not fl else -1, rim_px=4, rim_amt=0.8, haze=(40, 70, 96), haze_amt=haze)
        place(c, r, cx, gy, sh=0.5)
    c.gradient(860, 1080, (2, 4, 6), 0.0, 0.8)
    c.hgradient(0, 900, (2, 4, 8), 0.6, 0.0)
    c.vignette(0.55).grain()
    img = c.image().convert('RGBA')
    caption_block(img, 80, 190, 'THEY SEE YOU. THEY HEAR YOU.', 'THEY HUNT IN PACKS', [
        'Predators hunt by sight and sound. Break their', 'line of sight, mind your footsteps - and never', 'run into a dead end.'],
        size=112, accent=(150, 200, 255))
    brand(img, x=80, y=1080 - 150, width=330)
    save(img, '04_raptor_pack')


# ----------------------------------------------------------------- 6. the giants
def giants():
    c = Canvas().sky((70, 130, 200), (150, 196, 230), (236, 226, 200), 0.66)
    c.glow(300, 160, 700, (255, 246, 220), 0.35, 1.6)
    c.clouds(60, 450, (255, 255, 255), 0.8, seed=51, scale=320, cover=0.52)
    g1, g2, g3 = landscape(c, (110, 140, 150), (70, 100, 70), (40, 60, 34), (190, 210, 220), seed=50, y=(660, 820, 1000))
    for sp, pose, cx, gy, h, fl, hz in [('diplodocus', 'walk', 640, 770, 170, True, 0.5),
                                        ('patagotitan', 'walk', 1080, 800, 330, False, 0.32),
                                        ('brachiosaurus', 'walk', 1420, 960, 760, False, 0.0)]:
        r = lit(sp, pose, yaw=-0.7 if not fl else -0.5, pitch=0.08, h=h, flip=fl, size=2200, key=(255, 246, 228), key_gain=1.0,
                rim=(255, 250, 230), rim_side=-1, rim_px=3, rim_amt=0.5, haze=(190, 210, 220), haze_amt=hz, shade_bottom=0.3,
                ambient=(90, 110, 140))
        place(c, r, cx, gy, sh=0.45)
    c.gradient(940, 1080, (20, 26, 14), 0.0, 0.7)
    c.hgradient(0, 900, (10, 20, 34), 0.5, 0.0)
    c.vignette(0.3).grain(0.02)
    img = c.image().convert('RGBA')
    caption_block(img, 80, 170, 'SAUROPODS  ·  THE GROUND SHAKES', 'GENTLE GIANTS', [
        'Ten long-necked titans - and footsteps you hear', 'long before you see them: a deep, distant boom,',
        'the ground trembling under your feet.'], size=124, accent=(255, 226, 140))
    brand(img, x=80, y=1080 - 150, width=330)
    save(img, '05_gentle_giants')


# ----------------------------------------------------------------- 7. the sea
def ocean():
    c = Canvas().sky((2, 10, 26), (6, 40, 76), (30, 110, 150), 0.9)
    # light from the surface: shafts of light down through the water
    c.rays(1100, -300, (120, 210, 240), 0.45, count=22, seed=8)
    c.glow(1100, 0, 900, (90, 190, 220), 0.35, 1.5)
    n = P.noise2d(1080, 1920, 60, 3, 5)
    caust = np.clip((n - 0.55) * 4, 0, 1) * np.linspace(0.25, 0, 1080)[:, None]
    c.a += caust[..., None] * P.rgb((140, 230, 255))
    c.ridge(1080, 110, (6, 24, 34), seed=9, block=24, top_color=(14, 50, 60))
    lv = lit('livyatan', 'chase', yaw=-1.2, pitch=0.12, h=170, flip=True, size=1800, key=(120, 170, 200), key_gain=0.6,
             rim=(150, 220, 255), rim_side=0, rim_px=2, haze=(20, 80, 110), haze_amt=0.6)
    c.paste(lv, 560, 640)
    dk = lit('dunkleosteus', '', yaw=-0.9, pitch=0.12, h=110, size=1200, key=(120, 170, 200), key_gain=0.6,
             rim=(150, 220, 255), rim_side=0, rim_px=2, haze=(20, 80, 110), haze_amt=0.5)
    c.paste(dk, 300, 820)
    m = lit('mosasaurus', 'act_BITE', yaw=-0.4, pitch=0.15, h=440, size=2200, key=(170, 220, 240), key_gain=0.85,
            rim=(180, 240, 255), rim_side=0, rim_px=5, rim_amt=0.9, shade_bottom=0.4, ambient=(10, 50, 80))
    c.paste(m, 1920 - m.width - 30, 470)
    # bubbles
    r = np.random.default_rng(4)
    img = c.vignette(0.6, (0, 4, 10)).grain().image().convert('RGBA')
    from PIL import ImageDraw
    d = ImageDraw.Draw(img)
    for _ in range(60):
        x, y, rr = r.integers(900, 1900), r.integers(100, 1000), r.integers(2, 9)
        d.ellipse([x - rr, y - rr, x + rr, y + rr], outline=(170, 230, 255, 140), width=2)
    caption_block(img, 80, 190, 'MOSASAURUS  ·  LIVYATAN  ·  DUNKLEOSTEUS', 'THE DEEP HAS TEETH', [
        'Sea monsters that breach for their prey,', 'drag you under and ram your boat.', 'Water is no escape.'],
        size=118, accent=(120, 220, 255))
    brand(img, x=80, y=1080 - 150, width=330)
    save(img, '06_the_deep')


# ----------------------------------------------------------------- 8. the hybrids
def hybrids():
    c = Canvas().sky((10, 4, 6), (40, 8, 10), (90, 20, 16), 0.9)
    c.glow(960, 980, 1100, (255, 60, 30), 0.45, 1.4).glow(960, 300, 600, (255, 120, 60), 0.12, 2)
    # lab grid on the wall
    for x in range(0, 1920, 80):
        c.a[:, x:x + 2] = c.a[:, x:x + 2] * 0.8 + 0.03
    for y in range(0, 1080, 80):
        c.a[y:y + 2, :] = c.a[y:y + 2, :] * 0.8 + 0.03
    c.gradient(0, 600, (0, 0, 0), 0.6, 0.0)
    row = [('scorpios_rex', 'threat', 260, 960, 330, False), ('spinoraptor', 'threat', 600, 900, 300, False),
           ('distortus_rex', 'threat', 1640, 960, 400, True), ('indoraptor', 'threat', 1290, 920, 360, True),
           ('indominus_rex', 'act_ROAR', 930, 1060, 640, False)]
    for sp, pose, cx, gy, h, fl in row:
        r = lit(sp, pose, yaw=-0.45, pitch=0.14, h=h, flip=fl, key=(255, 180, 160), key_gain=0.8, rim=(255, 90, 50),
                rim_side=0, rim_px=5, rim_amt=1.1, shade_bottom=0.45, ambient=(60, 10, 10))
        place(c, r, cx, gy, sh=0.6)
    c.gradient(980, 1080, (0, 0, 0), 0.0, 0.85)
    c.vignette(0.6).grain()
    img = c.image().convert('RGBA')
    text(img, (960, 92), 'INDOMINUS  ·  INDORAPTOR  ·  SCORPIOS  ·  DISTORTUS  ·  SPINORAPTOR  ·  AND MORE', 'bold', 26,
         (255, 140, 100), 'mm', spacing=3)
    text(img, (960, 196), 'PLAY GOD', 'head', 150, (255, 236, 226), 'mm', glow=(255, 40, 10))
    text(img, (960, 300), 'Splice the DNA of lab animals into the film hybrids - and live with what you made.', 'medium', 34,
         (246, 222, 212), 'mm')
    brand(img, x=1920 - 330, y=1080 - 120, width=290)
    save(img, '07_play_god')


# ----------------------------------------------------------------- 9. companions and mounts
def companions():
    c = Canvas().sky((90, 150, 210), (170, 210, 236), (250, 236, 200), 0.62)
    c.glow(1600, 200, 600, (255, 246, 210), 0.45, 1.8)
    c.clouds(40, 400, (255, 255, 255), 0.8, seed=61, scale=300, cover=0.53)
    landscape(c, (120, 150, 140), (80, 120, 70), (60, 100, 40), (200, 220, 214), seed=60, y=(600, 760, 900))
    cast = [('mammoth', 'walk', 1480, 930, 600, False, -0.6), ('utahraptor', 'idle', 900, 950, 400, True, -0.55),
            ('dodo', 'idle', 560, 1010, 190, False, -0.4), ('oviraptor', 'idle', 330, 1020, 190, True, -0.5),
            ('compsognathus', 'idle', 1180, 1030, 110, False, -0.4), ('microceratus', 'idle', 740, 1040, 100, True, -0.5)]
    for sp, pose, cx, gy, h, fl, yaw in cast:
        r = lit(sp, pose, yaw=yaw, pitch=0.12, h=h, flip=fl, key=(255, 244, 222), key_gain=1.0, rim=(255, 250, 230),
                rim_side=1, rim_px=3, rim_amt=0.5, shade_bottom=0.25, ambient=(80, 110, 140))
        place(c, r, cx, gy, sh=0.45)
    c.gradient(0, 420, (20, 40, 80), 0.45, 0.0)
    c.vignette(0.3).grain(0.02)
    img = c.image().convert('RGBA')
    caption_block(img, 960, 140, 'PETS  ·  MOUNTS  ·  COMPANIONS', 'RAISE THEM. TAME THEM. RIDE THEM.', [], size=104, anchor='m',
                  accent=(255, 214, 120))
    text(img, (960, 310), 'Hatchlings imprint on you. Hand-feed a wild one to win it over, saddle it and ride it.', 'medium', 33,
         (255, 250, 240), 'mm')
    brand(img, x=1920 - 330, y=30, width=290)
    save(img, '08_raise_tame_ride')


# ----------------------------------------------------------------- 10. colour schemes
def variants():
    c = Canvas().sky((24, 20, 18), (36, 30, 26), (46, 38, 32), 0.9)
    c.glow(960, 540, 1000, (255, 170, 90), 0.18, 1.4)
    picks = ['tyrannosaurus_rex', 'velociraptor', 'triceratops', 'parasaurolophus', 'indominus_rex', 'stegosaurus']
    cols, cw, ch, top = 3, 560, 300, 330
    for i, sp in enumerate(picks):
        vd = os.path.join(ROOT, 'docs', 'images', sp, 'variants')
        vs = sorted(os.listdir(vd))[:4]
        x0 = 120 + (i % cols) * (cw + 50)
        y0 = top + (i // cols) * (ch + 50)
        P.pill_canvas = None
        for k, v in enumerate(vs):
            im = load(os.path.join(vd, v), height=150)
            if im.width > cw / 2 - 10:
                im = load(os.path.join(vd, v), width=int(cw / 2 - 10))
            x = x0 + (k % 2) * (cw // 2) + (cw // 2 - im.width) // 2
            y = y0 + 30 + (k // 2) * 140 + (140 - im.height)
            c.paste(light(im, key=(255, 240, 220), key_gain=0.95, rim=(255, 220, 170), rim_side=1, rim_px=2, rim_amt=0.4,
                          shade_bottom=0.15), x, y)
    c.vignette(0.5).grain()
    img = c.image().convert('RGBA')
    for i, sp in enumerate(picks):
        x0 = 120 + (i % cols) * (cw + 50)
        y0 = top + (i // cols) * (ch + 50)
        text(img, (x0, y0), sp.replace('_', ' ').upper(), 'bold', 24, (255, 190, 110), 'la', spacing=3)
    text(img, (960, 120), 'EVERY ANIMAL, MANY LOOKS - AND GENES THAT MAKE EACH ONE DIFFERENT', 'bold', 30, (255, 190, 110), 'mm', spacing=5)
    text(img, (960, 220), '380+ COLOUR SCHEMES', 'head', 120, (255, 246, 228), 'mm')
    brand(img, x=40, y=30, width=260)
    save(img, '09_colour_schemes')


SCENES = {'hero': hero, 'lab': lab, 'flight': flight, 'raptors': raptors, 'giants': giants, 'ocean': ocean,
          'hybrids': hybrids, 'companions': companions, 'variants': variants}


if __name__ == '__main__':
    want = sys.argv[1:] or list(SCENES)
    for k in want:
        SCENES[k]()
