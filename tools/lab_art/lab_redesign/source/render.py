"""Software ray-box renderer: orthographic camera, Minecraft box-UV texturing, glass compositing, glow + bloom."""
import math
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter

TRANSLUCENT = {'amber', 'glass', 'liquid'}
LIGHTS = [(np.array([-0.45, 0.85, -0.55]), 0.62), (np.array([0.65, 0.30, -0.35]), 0.22), (np.array([0.2, 0.3, 0.9]), 0.12)]
AMBIENT = 0.50


def norm(v):
    v = np.asarray(v, float)
    return v / np.linalg.norm(v)


class Camera:
    def __init__(self, yaw, pitch, scale, W, H, target=(0, 8, 0)):
        # yaw 0 = looking at the machine from its front (-z)
        c = np.array([math.sin(yaw) * math.cos(pitch), math.sin(pitch), -math.cos(yaw) * math.cos(pitch)])
        self.c = c
        self.d = -c
        self.r = norm(np.cross([0, 1, 0], c))
        self.u = np.cross(c, self.r)
        self.s = scale
        self.W, self.H = W, H
        self.t = np.array(target, float)

    def project(self, pts):
        q = pts - self.t
        return q @ self.r * self.s + self.W / 2, self.H / 2 - q @ self.u * self.s


FACE_N = {'west': (-1, 0, 0), 'east': (1, 0, 0), 'down': (0, -1, 0), 'up': (0, 1, 0), 'north': (0, 0, -1), 'south': (0, 0, 1)}


def face_of(axis, sign):
    return {(0, -1): 'west', (0, 1): 'east', (1, -1): 'down', (1, 1): 'up', (2, -1): 'north', (2, 1): 'south'}[(axis, sign)]


def sample_image(b, face, p_local, lo, hi):
    """item stand-ins: a sprite slab shows its image on every face (projected along z: the extruded look of a
    Minecraft item); an egg block maps the egg texture's 6 x 9 side region onto each face."""
    img = b.opts['img']
    H, W = img.shape[:2]
    px, py, pz = p_local[:, 0], p_local[:, 1], p_local[:, 2]
    size = hi - lo
    if b.mat == 'sprite' or face in ('north', 'south'):
        a = (hi[0] - px) / size[0]; bb = (hi[1] - py) / size[1]
    elif face in ('west', 'east'):
        a = (pz - lo[2]) / size[2]; bb = (hi[1] - py) / size[1]
    else:
        a = (hi[0] - px) / size[0]; bb = (pz - lo[2]) / size[2]
    if b.mat == 'sprite':
        tx = np.clip((np.clip(a, 0, 0.9999) * W).astype(int), 0, W - 1)
        ty = np.clip((np.clip(bb, 0, 0.9999) * H).astype(int), 0, H - 1)
    else:
        k = W / 16.0
        tx = np.clip((np.clip(a, 0, 0.9999) * 6 * k).astype(int), 0, W - 1)
        ty = np.clip((np.clip(bb, 0, 0.9999) * 9 * k).astype(int), 0, H - 1)
    rgba = img[ty, tx].astype(np.float32)
    return rgba, np.zeros((len(px), 3), np.float32)


def sample(atlas, b, face, p_local, lo, hi):
    """texel colour (rgba, glow) of the points p_local (n,3) on a face of box b (minecraft box-UV)."""
    if b.mat in ('sprite', 'eggblock', 'glowrect'):
        if b.mat == 'glowrect':
            c = np.array(b.opts['rgb'], np.float32)
            n = len(p_local)
            return np.concatenate([np.tile(c, (n, 1)), np.full((n, 1), 255, np.float32)], 1), np.tile(c, (n, 1))
        return sample_image(b, face, p_local, lo, hi)
    dx, dy, dz = b.size
    idx, idy, idz = (int(math.ceil(x - 1e-6)) for x in b.size)
    u0, v0 = b.uv
    px, py, pz = p_local[:, 0], p_local[:, 1], p_local[:, 2]
    if face == 'north':
        a = (hi[0] - px) / dx; bb = (hi[1] - py) / dy; fu, fv, fw, fh = u0 + idz, v0 + idz, dx, dy
    elif face == 'south':
        a = (px - lo[0]) / dx; bb = (hi[1] - py) / dy; fu, fv, fw, fh = u0 + idz + idx + idz, v0 + idz, dx, dy
    elif face == 'west':
        a = (pz - lo[2]) / dz; bb = (hi[1] - py) / dy; fu, fv, fw, fh = u0, v0 + idz, dz, dy
    elif face == 'east':
        a = (hi[2] - pz) / dz; bb = (hi[1] - py) / dy; fu, fv, fw, fh = u0 + idz + idx, v0 + idz, dz, dy
    elif face == 'up':
        a = (hi[0] - px) / dx; bb = (hi[2] - pz) / dz; fu, fv, fw, fh = u0 + idz, v0, dx, dz
    else:
        a = (hi[0] - px) / dx; bb = (pz - lo[2]) / dz; fu, fv, fw, fh = u0 + idz + idx, v0, dx, dz
    tx = np.clip((fu + np.clip(a, 0, 0.9999) * fw).astype(int), 0, atlas.size - 1)
    ty = np.clip((fv + np.clip(bb, 0, 0.9999) * fh).astype(int), 0, atlas.size - 1)
    return atlas.color[ty, tx].astype(np.float32), atlas.glow[ty, tx].astype(np.float32)


def shade(n_world, rgb, glow, tint=1.0):
    li = AMBIENT
    for ld, k in LIGHTS:
        li += k * max(0.0, float(np.dot(n_world, norm(ld))))
    li = min(li, 1.15)
    lit = rgb * li * tint
    gk = np.clip(glow.max(axis=-1, keepdims=True) / 140.0, 0, 1)
    return lit * (1 - gk) + glow * gk * 0.92 + glow * 0.06


def render(boxes, atlas, cam, bg=None):
    W, H = cam.W, cam.H
    col = np.zeros((H, W, 3), np.float32)
    emit = np.zeros((H, W, 3), np.float32)
    cov = np.zeros((H, W), np.float32)
    depth = np.full((H, W), 1e9, np.float32)
    D = 400.0
    trans = []
    opaque = []
    for b, M, T, S in boxes:
        (trans if b.mat in TRANSLUCENT else opaque).append((b, M, T, S))

    def setup(b, M, T, S):
        lo = b.lo - b.infl
        hi = b.lo + b.size + b.infl
        corners = np.array([[x, y, z] for x in (lo[0], hi[0]) for y in (lo[1], hi[1]) for z in (lo[2], hi[2])])
        world = T + (corners * S) @ M.T
        sx, sy = cam.project(world)
        x0, x1 = max(0, int(math.floor(sx.min()))), min(W, int(math.ceil(sx.max())) + 1)
        y0, y1 = max(0, int(math.floor(sy.min()))), min(H, int(math.ceil(sy.max())) + 1)
        if x0 >= x1 or y0 >= y1:
            return None
        ys, xs = np.mgrid[y0:y1, x0:x1]
        xs = xs.astype(np.float32) + 0.5
        ys = ys.astype(np.float32) + 0.5
        P = cam.t[None, None, :] + cam.r * ((xs - W / 2) / cam.s)[..., None] + cam.u * ((H / 2 - ys) / cam.s)[..., None]
        O = P + cam.c * D
        Ol = ((O - T) @ M) / S
        dl = (cam.d @ M) / S
        dl = np.where(np.abs(dl) < 1e-9, 1e-9, dl)
        t1 = (lo - Ol) / dl
        t2 = (hi - Ol) / dl
        tn = np.minimum(t1, t2)
        tf = np.maximum(t1, t2)
        tin = tn.max(axis=-1)
        tout = tf.min(axis=-1)
        ain = tn.argmax(axis=-1)
        aout = tf.argmin(axis=-1)
        hit = tout > tin
        return dict(x0=x0, x1=x1, y0=y0, y1=y1, Ol=Ol, dl=dl, tin=tin, tout=tout, ain=ain, aout=aout, hit=hit,
                    lo=lo, hi=hi, M=M, S=S)

    def face_pass(b, st, which, mask, tmap, amap):
        """gather rgba / glow / normal-lighting for pixels in mask using entry ('in') or exit ('out') faces"""
        lo, hi, M = st['lo'], st['hi'], st['M']
        out_rgba = np.zeros(mask.shape + (4,), np.float32)
        out_glow = np.zeros(mask.shape + (3,), np.float32)
        out_col = np.zeros(mask.shape + (3,), np.float32)
        for axis in range(3):
            for sign in (-1, 1):
                if which == 'in':
                    # entering through the face whose side faces the camera ray: dl[axis] sign opposite
                    sel = mask & (amap == axis) & (np.sign(st['dl'][axis]) == -sign)
                else:
                    sel = mask & (amap == axis) & (np.sign(st['dl'][axis]) == sign)
                if not sel.any():
                    continue
                f = face_of(axis, sign)
                pl = st['Ol'][sel] + st['dl'][None, :] * tmap[sel][:, None]
                rgba, glow = sample(atlas, b, f, pl, lo, hi)
                n = M @ np.array(FACE_N[f], float)
                if which == 'out':
                    n = -n * 0.7   # back faces seen from inside are dimmer
                out_rgba[sel] = rgba
                out_glow[sel] = glow
                out_col[sel] = shade(n, rgba[..., :3], glow)
        return out_rgba, out_glow, out_col

    for b, M, T, S in opaque:
        st = setup(b, M, T, S)
        if st is None:
            continue
        x0, x1, y0, y1 = st['x0'], st['x1'], st['y0'], st['y1']
        tcam = st['tin'] + 0.0
        dd = depth[y0:y1, x0:x1]
        mask = st['hit'] & (tcam < dd)
        if not mask.any():
            continue
        rgba, glow, c = face_pass(b, st, 'in', mask, st['tin'], st['ain'])
        # cutout
        mask2 = mask & (rgba[..., 3] > 100)
        sub = col[y0:y1, x0:x1]
        sub[mask2] = c[mask2]
        emit[y0:y1, x0:x1][mask2] = glow[mask2]
        cov[y0:y1, x0:x1][mask2] = 1
        dd[mask2] = tcam[mask2]

    # translucent boxes: far to near
    def center_depth(item):
        b, M, T, S = item
        c = T + (b.lo + b.size / 2) * S @ M.T
        return float(np.dot(c - cam.t, cam.c))
    for b, M, T, S in sorted(trans, key=center_depth):
        st = setup(b, M, T, S)
        if st is None:
            continue
        x0, x1, y0, y1 = st['x0'], st['x1'], st['y0'], st['y1']
        dd = depth[y0:y1, x0:x1]
        for which, tmap, amap in (('out', st['tout'], st['aout']), ('in', st['tin'], st['ain'])):
            mask = st['hit'] & (tmap < dd)
            if not mask.any():
                continue
            rgba, glow, c = face_pass(b, st, which, mask, tmap, amap)
            a = (rgba[..., 3] / 255.0)[..., None] * mask[..., None]
            sub = col[y0:y1, x0:x1]
            sub[:] = c * a + sub * (1 - a)
            em = emit[y0:y1, x0:x1]
            em[:] = em * (1 - a * 0.55) + glow * a
            cov[y0:y1, x0:x1] = np.maximum(cov[y0:y1, x0:x1], a[..., 0])
    return col, emit, cov, depth
