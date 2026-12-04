"""Frame composition: stage, background, bloom, particles, caption."""
import math
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter
from scipy.ndimage import gaussian_filter
from dsl import Part, Model, LOOP
from render import Camera, render
from paint import build_atlas

FONT_B = '/usr/share/fonts/truetype/google-fonts/Poppins-Bold.ttf'
FONT_R = '/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'


def make_stage(radius=10.5):
    """a basalt dais with a glowing rim, ferns, and a few bones; returns a Part (not exported)."""
    st = Part('stage')
    st.box(-radius, -3, -radius, 2 * radius, 3, 2 * radius, 'basalt', {'moss': True}, 'dais')
    st.box(-radius + 1, -0.3, -radius + 1, 2 * radius - 2, 0.3, 2 * radius - 2, 'graphite', {'panel': False}, 'floor')
    # glowing rim strip
    st.box(-radius - 0.01, -1.4, -radius - 0.01, 2 * radius + 0.02, 0.5, 0.2, 'led', {'color': 'teal'}, 'rimf')
    st.box(-radius - 0.01, -1.4, radius - 0.19, 2 * radius + 0.02, 0.5, 0.2, 'led', {'color': 'teal'}, 'rimb')
    st.box(-radius - 0.01, -1.4, -radius, 0.2, 0.5, 2 * radius, 'led', {'color': 'teal'}, 'riml')
    st.box(radius - 0.19, -1.4, -radius, 0.2, 0.5, 2 * radius, 'led', {'color': 'teal'}, 'rimr')
    return st


def make_ferns(root, radius=10.5):
    """small fern fronds (crossed thin leaf slabs) in the corners of the dais"""
    rng = np.random.default_rng(7)
    spots = [(-radius + 2.2, -radius + 2.0), (radius - 2.4, -radius + 2.4), (-radius + 2.3, radius - 2.6), (radius - 2.2, radius - 2.2)]
    for i, (x, z) in enumerate(spots):
        base = Part('fern%d' % i, root, pos=(x, 0, z))
        for k in range(5):
            a = k * 2 * math.pi / 5 + i
            fr = base.add('fr%d' % k, pos=(0, 0.2, 0), rot=(0, a, 0))
            leaf = fr.add('lf', pos=(0, 0, 0.6), rot=(-0.55 - 0.1 * (k % 3), 0, 0))
            leaf.box(-0.5, 0, 0, 1, 0.3, 3.4 - 0.2 * (k % 2), 'leaf', None, 'leaf')
            tip = leaf.add('tip', pos=(0, 0.1, 3.2), rot=(0.7, 0, 0))
            tip.box(-0.4, 0, 0, 0.8, 0.25, 1.8, 'leaf', None, 'tip')
        sway = base
        sway.wave('rot', 2, 0.03, 1, i / 4)
    return root


class Scene:
    def __init__(self, machine_root, name, subtitle='', accent=(60, 255, 220), stage=True, size=420, ss=2,
                 target=(0, 8, 0), scale=13.0, pitch=math.radians(26), yaw0=math.radians(-32), sway=math.radians(30),
                 atlas_size=256):
        self.world = Part('world')
        self.world.children.append(machine_root)
        machine_root.parent = self.world
        if stage:
            self.stage = make_stage()
            self.world.children.append(self.stage)
            self.stage.parent = self.world
            make_ferns(self.stage)
        self.model = Model(name, self.world)
        self.atlas = build_atlas(self.model, atlas_size)
        self.name, self.subtitle, self.accent = name, subtitle, accent
        self.size, self.ss = size, ss
        self.target, self.scale, self.pitch, self.yaw0, self.sway = target, scale, pitch, yaw0, sway
        self.bg = self._background(size)
        rng = np.random.default_rng(3)
        self.motes = [(rng.random(), rng.random(), rng.random(), rng.integers(1, 3)) for _ in range(46)]

    def _background(self, S):
        yy, xx = np.mgrid[0:S, 0:S].astype(np.float32)
        cx, cy = S / 2, S * 0.56
        r = np.sqrt(((xx - cx) / (S * .62)) ** 2 + ((yy - cy) / (S * .62)) ** 2)
        a = np.array(self.accent, np.float32)
        base = np.array([7, 11, 16], np.float32)
        glow = np.clip(1 - r, 0, 1) ** 2.2
        img = base[None, None, :] + glow[..., None] * (a * 0.20 + np.array([18, 14, 6]))
        # subtle top-lit haze
        top = np.clip(1 - yy / (S * .7), 0, 1)[..., None] ** 2
        img += top * np.array([16, 20, 26])
        vig = np.clip(1.12 - r * 0.55, 0.35, 1)[..., None]
        return img * vig

    def frame(self, p, label=True):
        S = self.size
        SS = self.ss
        W = S * SS
        yaw = self.yaw0 + self.sway * math.sin(2 * math.pi * p)
        pitch = self.pitch + math.radians(2.5) * math.sin(2 * math.pi * p + 1.0)
        cam = Camera(yaw, pitch, self.scale * SS, W, W, self.target)
        boxes = self.model.world_boxes(p)
        col, emit, cov, depth = render(boxes, self.atlas, cam)
        # downsample (box filter)
        def ds(a):
            return a.reshape(S, SS, S, SS, -1).mean(axis=(1, 3)) if a.ndim == 3 else a.reshape(S, SS, S, SS).mean(axis=(1, 3))
        col, emit, cov = ds(col), ds(emit), ds(cov)
        # floor glow pool of the machine's emissive light
        bg = self.bg.copy()
        # bloom
        e = emit / 255.0
        b1 = np.stack([gaussian_filter(e[..., k], 3.0) for k in range(3)], -1)
        b2 = np.stack([gaussian_filter(e[..., k], 9.0) for k in range(3)], -1)
        bloom = (b1 * 0.5 + b2 * 1.05) * 255.0
        cv = cov[..., None]
        img = bg * (1 - cv) + col * cv
        # soft glow also lights the background (screen blend)
        img = img + bloom * 0.62
        img = self._motes(img, p)
        img = np.clip(img, 0, 255)
        # gentle contrast curve
        img = 255 * (img / 255.0) ** 0.97
        im = Image.fromarray(img.astype(np.uint8))
        if label:
            self._caption(im)
        return im

    def _motes(self, img, p):
        S = self.size
        out = img
        for (x, y, ph, sz) in self.motes:
            yy = (y - p * (0.5 + 0.5 * ph)) % 1.0
            xx = (x + 0.03 * math.sin(2 * math.pi * (p + ph))) % 1.0
            px, py = int(xx * S), int(yy * S)
            tw = 0.5 + 0.5 * math.sin(2 * math.pi * (p * 2 + ph))
            c = np.array(self.accent, np.float32) * (0.35 + 0.5 * tw)
            if 1 <= px < S - 1 and 1 <= py < S - 1:
                out[py, px] += c
                if sz > 1:
                    out[py, px + 1] += c * .4; out[py + 1, px] += c * .4
        return out

    def _caption(self, im):
        d = ImageDraw.Draw(im)
        S = self.size
        f1 = ImageFont.truetype(FONT_B, int(S * 0.045))
        f2 = ImageFont.truetype(FONT_R, int(S * 0.026))
        d.text((S * .04, S * .035), self.name.upper(), font=f1, fill=(236, 244, 240))
        if self.subtitle:
            d.text((S * .042, S * .035 + S * .062), self.subtitle, font=f2, fill=tuple(int(c * .85) for c in self.accent))
        d.rectangle((S * .04, S * .035 + S * .056, S * .04 + S * .08, S * .035 + S * .058), fill=self.accent)
