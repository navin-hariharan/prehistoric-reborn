#!/usr/bin/env python3
"""
The Kairuku's jukebox dance, from its reference video: measured frame by frame, fitted to the Kairuku's own flipper, and
written into KairukuDance.java as data (the KEYS block). Regenerate rather than hand-edit the numbers.

  python3 kairuku_dance.py --frames DIR    measure the reference frames (DIR/f01.png .. f18.png, the video's 18 frames:
                                           ffmpeg -i dance.mp4 DIR/f%02d.png) into kairuku_dance_keys.json, then fit
  python3 kairuku_dance.py                 fit from the saved kairuku_dance_keys.json (the reference frames aren't kept)
  python3 kairuku_dance.py --check         fail if KairukuDance.java's KEYS are not what the saved measurements give

The reference: one dance figure is 6 frames at 13 fps, repeated 3 times (18 frames, 1.385 s). Each flipper waves in
turn - the other half a figure later - as a wave running out along it: the shoulder leads, the tip follows through
(it is still hanging in when the shoulder is already up, and flicks out level after the shoulder has peaked). The
body leans a little away from the waving flipper and sinks slowly through the three figures, standing tall again at
the loop. The head, beak and feet don't move.

Per frame and flipper we measure, from the front: the angle from straight down of shoulder -> the flipper's middle
(ROOT) and middle -> tip (TIP); the body's lean; its height. Both flippers and all three repeats are averaged into 6
keys (the left flipper mirrored, half a figure on). The reference's round body holds its flippers 16 degrees further
out than the Kairuku's hanging pose, so the angles are taken relative to that (OFFSET); then, at SUB moments
per frame (between the frames, the same monotone cubic the game uses), the pose is solved for
the Kairuku's three flipper joints (upper flipper, forearm, hand: the bend shared between the two outer joints as a
real flipper curls, HAND_SHARE) with every point of the flipper kept clear of the Kairuku's body (its frontal
outline, from KairukuModel's boxes) - where the reference's tip curls in against its belly, the Kairuku's lies along
its own. A light smoothing takes the corners off the joints' speeds where the body starts or stops holding the
flipper off; the whole curve, between the keys too, is checked clear of the body.
"""
import argparse, json, math, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT_DIR = os.path.abspath(os.path.join(HERE, '..', '..'))
MODEL = os.path.join(ROOT_DIR, 'versions/1.21.1/common/src/main/java/com/prehistoricreborn/client/model/KairukuModel.java')
DANCE = os.path.join(ROOT_DIR, 'versions/1.21.1/common/src/main/java/com/prehistoricreborn/client/model/KairukuDance.java')
KEYS = os.path.join(HERE, 'kairuku_dance_keys.json')
EXPECT = os.path.join(HERE, 'kairuku_dance_expect.txt')

FPS = 90000 / 6923          # the video's frame rate
FIGURE = 6                  # frames per figure
OFFSET = 16.0               # degrees: the reference's resting flipper vs the Kairuku's
HAND_SHARE = 1.15           # the hand bends this much more than the forearm
CLEAR = 0.5                 # px kept between the flipper's inner face and the body
SUB = 8                     # keys per reference frame: the fit made at the frames and between them
SMOOTH = 3                  # passes of (1 2 1)/4 smoothing over the fitted joints
ROOT_WEIGHT = 25.0          # where both can't be met: the flipper's swing counts more than its curl


# ---------------------------------------------------------------------------------------------- measuring the video
def measure(frames):
    import numpy as np
    from PIL import Image
    from scipy import ndimage

    def masks(i):
        a = np.asarray(Image.open(os.path.join(frames, f'f{i:02d}.png')).convert('RGB')).astype(int)
        r, g, b = a[..., 0], a[..., 1], a[..., 2]
        blue = (b > 180) & (b - r > 50)                                       # the plumage
        cream = (r > 238) & (g > 238) & (b < 250) & (r - b > 5)               # the belly
        cream = ndimage.binary_opening(cream, iterations=2)
        lab, n = ndimage.label(cream)
        cream = ndimage.binary_fill_holes(lab == (np.argmax(ndimage.sum(cream, lab, range(1, n + 1))) + 1))
        fl = blue & ~ndimage.binary_dilation(cream, iterations=16)            # plumage outside the body's rim: flippers
        fl = ndimage.binary_opening(fl, iterations=2)
        lab, n = ndimage.label(fl)
        keep = np.zeros_like(fl)
        for k in range(1, n + 1):
            if ndimage.sum(fl, lab, k) > 150: keep |= lab == k
        return cream, keep

    rows = []
    for i in range(1, 3 * FIGURE + 1):
        cream, fl = masks(i)
        cy, cx = np.nonzero(cream)
        top, bot, ccx = cy.min(), cy.max(), cx.mean()
        # (not the cap of the head above the belly, nor the shadow under the feet)
        band_top, band_bot = top + int(0.30 * (bot - top)), bot - int(0.05 * (bot - top))
        fl[:band_top, :] = False; fl[band_bot:, :] = False
        q = (bot - top) // 4
        lean = math.degrees(math.atan2(cx[cy < top + q].mean() - cx[cy > bot - q].mean(), (bot - top) * 0.75))
        out = {'height': int(bot - top), 'lean': lean}
        for side, sx in (('L', -1), ('R', 1)):                                 # (as seen: L is the penguin's right)
            ys, xs = np.nonzero(fl)
            m = (xs < ccx) if sx < 0 else (xs > ccx)
            ys, xs = ys[m], xs[m]
            k = ys <= np.percentile(ys, 6)
            px, py = xs[k].mean(), ys[k].mean()                               # the shoulder: the flipper's top
            d = np.hypot(xs - px, ys - py); j = np.argmax(d); tx, ty, L = xs[j], ys[j], d[j]
            band = (d > 0.45 * L) & (d < 0.65 * L); mx, my = xs[band].mean(), ys[band].mean()
            out[side] = {'root': math.degrees(math.atan2(sx * (mx - px), my - py)),
                         'tip': math.degrees(math.atan2(sx * (tx - mx), ty - my))}
        rows.append(out)

    keys = {'root': [], 'tip': [], 'lean': [], 'spread': 0.0}
    for k in range(FIGURE):
        r, t, l = [], [], []
        for rep in range(3):
            a, b = rows[rep * FIGURE + k], rows[rep * FIGURE + (k + FIGURE // 2) % FIGURE]
            r += [a['L']['root'], b['R']['root']]; t += [a['L']['tip'], b['R']['tip']]; l += [a['lean'], -b['lean']]
        keys['root'].append(round(sum(r) / len(r), 2)); keys['tip'].append(round(sum(t) / len(t), 2))
        keys['lean'].append(round(sum(l) / len(l), 2))
        keys['spread'] = max(keys['spread'], float(np.std(r)), float(np.std(t)))
    h = np.array([r['height'] for r in rows], float); f = np.arange(len(h))
    c = np.polyfit(np.cos(2 * np.pi * f / len(h)), h, 1)                     # the slow squash: one cosine per loop
    keys['squash'] = round(float(2 * c[0] / c[1]), 4)
    keys['frames'] = [{'height': r['height'], 'lean': round(r['lean'], 2),
                       'L': {k: round(v, 2) for k, v in r['L'].items()}, 'R': {k: round(v, 2) for k, v in r['R'].items()}}
                      for r in rows]
    return keys


# ------------------------------------------------------------------------------- the Kairuku: its body and flipper
def body_outline():
    """Half-width of the body seen from the front at each height (hips space, y down, 0.25 px steps)."""
    src = open(MODEL).read()
    off = {'hips': (0.0, 0.0), 'body': (0.0, -6.0), 'ribcage': (0.0, -12.0)}
    out = {}
    for name, (ox, oy) in off.items():
        line = next(l for l in src.splitlines() if f'm.put("{name}"' in l)
        for x, y, z, w, h, d in (tuple(map(float, b)) for b in re.findall(
                r'addBox\(([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F\)', line)):
            for k in range(int(math.floor((oy + y) * 4)), int(math.ceil((oy + y + h) * 4)) + 1):
                out[k] = max(out.get(k, 0.0), abs(x), abs(x + w))
    # (made continuous - every step of the boxes ramped at 45 degrees, read between the samples linearly: a flipper
    #  sliding past a box's corner is held off it smoothly, not caught by it from one tiny move to the next)
    lo, hi = min(out) - 40, max(out) + 40
    ramp = {k: max(out.get(k + d, 0.0) - abs(d) * 0.25 for d in range(-40, 41)) for k in range(lo, hi + 1)}

    def half_width(yy):
        f = yy * 4; k = math.floor(f); t = f - k
        return (1 - t) * ramp.get(k, 0.0) + t * ramp.get(k + 1, 0.0)
    return half_width


def flipper():
    """The left flipper: its shoulder (hips space) and its three segments' lengths, from KairukuModel."""
    src = open(MODEL).read()
    pose = lambda n: tuple(map(float, re.search(rf'm.put\("{n}".*PartPose.offsetAndRotation\(([-\d.]+)F, ([-\d.]+)F', src).groups()))
    ux, uy = pose('leftUpperArm'); _, fy = pose('leftForearm'); _, hy = pose('leftHand')
    hand = max(float(b[1]) + float(b[4]) for b in re.findall(
        r'addBox\(([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F\)',
        next(l for l in src.splitlines() if 'm.put("leftHand"' in l)))
    _, by = pose('body')
    return (ux, by + uy), (fy, hy, hand)


def chain(t1, t2, t3, shoulder, segs, step=0.5):
    """Points along the flipper (x outward, y down) for joint angles in degrees (0 = straight down, + = outward)."""
    x, y = shoulder; pts = [(x, y, t1)]
    a = 0.0
    for ang, L in zip((t1, t1 + t2, t1 + t2 + t3), segs):
        r = math.radians(ang)
        n = max(1, int(L / step))
        for i in range(n):
            x += L / n * math.sin(r); y += L / n * math.cos(r); pts.append((x, y, ang))
    return pts


def chord_angles(t1, t2, t3, shoulder, segs):
    """ROOT and TIP as the video's measurement takes them: shoulder -> 55 % along, 55 % along -> tip."""
    pts = chain(t1, t2, t3, shoulder, segs, 0.25)
    total = sum(segs); acc = 0.0; mid = pts[-1]
    for p, q in zip(pts, pts[1:]):
        acc += math.hypot(q[0] - p[0], q[1] - p[1])
        if acc >= 0.55 * total: mid = q; break
    sx, sy = shoulder; tx, ty = pts[-1][0], pts[-1][1]
    return (math.degrees(math.atan2(mid[0] - sx, mid[1] - sy)), math.degrees(math.atan2(tx - mid[0], ty - mid[1])))


def clearance(t1, t2, t3, shoulder, segs, outline):
    """The least gap (px) between the flipper's inner face and the body, along the whole flipper."""
    worst = 1e9
    for x, y, ang in chain(t1, t2, t3, shoulder, segs)[1:]:
        inner = x - 1.0 * math.cos(math.radians(ang))                       # (its inner face: 1 px in from the bone)
        hw = outline(y)
        if hw > 0: worst = min(worst, inner - hw)
    return worst


def fit(keys):
    """Each key's joints: the closest match to the reference's two angles (the swing first) with the flipper clear of the body - a
    search over the two free joints, coarse to fine (the body's outline is boxes: a gradient method can't follow it)."""
    outline = body_outline(); shoulder, segs = flipper()
    out = {'UA': [], 'FA': [], 'HD': [], 'err': [], 'clear': []}

    def score(t1, t2, want):
        r, t = chord_angles(t1, t2, HAND_SHARE * t2, shoulder, segs)
        gap = clearance(t1, t2, HAND_SHARE * t2, shoulder, segs, outline)
        return ROOT_WEIGHT * (r - want[0]) ** 2 + (t - want[1]) ** 2 + (1e4 * (CLEAR - gap) ** 2 if gap < CLEAR else 0.0)

    n = FIGURE * SUB                                                     # (the reference's curves between its frames:
    roots = [hermite(keys['root'], i / n) for i in range(n)]              #  the same monotone cubic as the runtime's)
    tips = [hermite(keys['tip'], i / n) for i in range(n)]
    leans = [hermite(keys['lean'], i / n) for i in range(n)]
    out['lean'] = [round(v, 2) for v in leans]
    for root, tip, lean in zip(roots, tips, leans):
        want = (root - OFFSET - lean, tip - OFFSET - lean)            # (the lean turns the body - and the flipper - with it)
        best = min(((score(a, b, want), a, b) for a in range(-10, 71, 2) for b in range(-40, 81, 2)))
        for step in (0.5, 0.1, 0.02):
            _, a0, b0 = best
            best = min(((score(a0 + i * step, b0 + k * step, want), a0 + i * step, b0 + k * step)
                        for i in range(-5, 6) for k in range(-5, 6)))
        _, t1, t2 = best; t3 = HAND_SHARE * t2
        r, t = chord_angles(t1, t2, t3, shoulder, segs)
        out['UA'].append(round(t1, 2)); out['FA'].append(round(t2, 2)); out['HD'].append(round(t3, 2))
        out['err'].append((round(r - want[0], 2), round(t - want[1], 2)))
        out['clear'].append(round(clearance(t1, t2, t3, shoulder, segs, outline), 2))
    # eased: where the body starts or stops holding the flipper off, the joints' speeds would turn sharply - a light
    # smoothing round the loop takes the corner off (and the clearance is checked again below, on the eased curve)
    for _ in range(SMOOTH):
        for key in ('UA', 'FA', 'HD'):
            v = out[key]; n = len(v)
            out[key] = [round((v[i - 1] + 2 * v[i] + v[(i + 1) % n]) / 4, 2) for i in range(n)]
    out['clear'] = [round(clearance(a, b, c, shoulder, segs, outline), 2) for a, b, c in zip(out['UA'], out['FA'], out['HD'])]
    out['err'] = [tuple(round(x - (w - OFFSET - l), 2) for x, w in zip(chord_angles(a, b, c, shoulder, segs), (r, t)))
                  for a, b, c, r, t, l in zip(out['UA'], out['FA'], out['HD'], roots, tips, leans)]
    # between the keys: the same curve as KairukuDance#sample - kept clear of the body all the way round
    out['curve_clear'] = round(min(clearance(hermite(out['UA'], u), hermite(out['FA'], u), hermite(out['HD'], u), shoulder,
                                             segs, outline) for u in (i / 240 for i in range(240))), 2)
    out['expect'] = [[round(r + l, 2), round(t + l, 2)] for (r, t), l in zip(
        (chord_angles(a, b, c, shoulder, segs) for a, b, c in zip(out['UA'], out['FA'], out['HD'])), out['lean'])]
    return out


def tangents(k):
    n = len(k); m = []
    for i in range(n):
        b, a = k[i] - k[(i - 1) % n], k[(i + 1) % n] - k[i]
        m.append(0.0 if b * a <= 0 else 2 * b * a / (b + a))
    return m


def hermite(k, phase):
    """KairukuDance#sample: the periodic monotone cubic through keys k at phase."""
    n = len(k); m = tangents(k); x = (phase % 1.0) * n; i = min(int(x), n - 1); t = x - i; j = (i + 1) % n
    return ((2 * t ** 3 - 3 * t ** 2 + 1) * k[i] + (t ** 3 - 2 * t ** 2 + t) * m[i] + (-2 * t ** 3 + 3 * t ** 2) * k[j]
            + (t ** 3 - t ** 2) * m[j])


# ------------------------------------------------------------------------------------------------ writing the data
def block(keys, j):
    f = lambda a: ', '.join(f'{v:.2f}F' for v in a)
    return '\n'.join([
        '    // ---- KEYS (generated by tools/anim_reference/kairuku_dance.py from the reference video)',
        '    /** Ticks for one figure (both flippers): the video\'s six frames at 13 fps. */',
        f'    public static final float FIGURE_TICKS = {FIGURE / FPS * 20:.4f}F;',
        '    /** Figures per loop of the slow squash (the video\'s loop: 18 frames). */',
        '    public static final int LOOP = 3;',
        f'    /** The right flipper\'s joints at {FIGURE * SUB} even keys through the figure (degrees, + = out from the side): upper flipper, forearm, hand. */',
        f'    static final float[] UA = {{{f(j["UA"])}}};',
        f'    static final float[] FA = {{{f(j["FA"])}}};',
        f'    static final float[] HD = {{{f(j["HD"])}}};',
        '    /** The body\'s lean (degrees, + = the top away from the right flipper). */',
        f'    static final float[] LEAN = {{{f(j["lean"])}}};',
        '    /** Peak-to-peak height change of the slow squash (fraction of the body\'s height). */',
        f'    static final float SQUASH = {keys["squash"]:.4f}F;',
        '    // ---- end KEYS'])


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--frames'); ap.add_argument('--check', action='store_true')
    a = ap.parse_args()
    if a.frames:
        keys = measure(a.frames)
        json.dump(keys, open(KEYS, 'w'), indent=1)
        print(f'measured {len(keys["frames"])} frames: keys within {keys["spread"]:.1f} deg across the repeats and sides')
    keys = json.load(open(KEYS))
    j = fit(keys)
    for k in range(FIGURE):
        q = k * SUB
        print(f'frame {k}: reference root {keys["root"][k]:6.1f} tip {keys["tip"][k]:6.1f} -> joints {j["UA"][q]:6.1f} '
              f'{j["FA"][q]:6.1f} {j["HD"][q]:6.1f}  (off by {j["err"][q][0]:+.1f}/{j["err"][q][1]:+.1f}, clear {j["clear"][q]:.2f} px)')
    print(f'the whole curve keeps {j["curve_clear"]:.2f} px clear of the body')
    if j['curve_clear'] < 0.0: sys.exit('the flipper passes into the body between the keys')
    # what the posed model must show from the front at each key (degrees from straight down, the body's lean
    # included: the reference's angles less OFFSET, where the Kairuku's body allows): checked by KairukuDanceTest
    expect = '# key swing curl: the right flipper seen from the front (generated by kairuku_dance.py)\n' + ''.join(
        f'{k} {r} {t}\n' for k, (r, t) in enumerate(j['expect']))
    src = open(DANCE).read()
    new = re.sub(r'    // ---- KEYS.*?// ---- end KEYS', lambda m: block(keys, j), src, flags=re.S)
    if a.check:
        if new != src or not os.path.exists(EXPECT) or open(EXPECT).read() != expect:
            sys.exit('KairukuDance.java KEYS / kairuku_dance_expect.txt are stale: run tools/anim_reference/kairuku_dance.py')
        print('KairukuDance.java KEYS match the measurements'); return
    open(EXPECT, 'w').write(expect)
    open(DANCE, 'w').write(new)
    print('wrote', os.path.relpath(DANCE, ROOT_DIR))


if __name__ == '__main__':
    main()
