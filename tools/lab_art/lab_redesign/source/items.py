"""Where the machines' real items go, and the on-machine status displays - the geometry the mod's renderer
(client/lab/LabMachineRenderer) uses, mirrored here for the previews and the flaw checks (analyse.py).

Items (Minecraft's ItemDisplayContext.FIXED): a flat item is its sprite, s x s px, 1/16 of s thick, its front towards
-z; a block item (the dinosaur eggs) is its block model at bsize px. An anchor's frame (Minecraft axes, px) is
    T_part + R_part (anchor.pos) . R_y(-ry) . pose . R_z(-roll)
    pose 'up':    R_x(tilt) . translate(0, s/2, 0)                  (stands on the anchor, tipped back by tilt)
    pose 'flat':  translate(0, t/2, 0) . R_x(90 deg)                 (lies on its back, its top towards the back)
    block items:  translate(0, bsize/2, 0), the block model centred   (stands on the anchor)
Status display (per screen, w x h px, `lanes` bars; coordinates from the screen's lower-left corner seen from the
front): see display_rects()."""
import math
import numpy as np

EGG_BLOCK = (7 / 16, 11 / 16, 7 / 16)     # the dinosaur egg block model: [4.5,0,4.5]-[11.5,11,11.5] (3 cubes)


def rx(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])


def ry(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])


def rz(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


def anchor_frame(a, block=False, roll=True):
    """-> (R 3x3, T 3) of the item's own frame in its part's space (Minecraft axes, px): for a flat item the sprite is
    centred on the frame's origin in its x/y plane; for a block item the block model's centre."""
    x, y, z = a.pos
    T = np.array([-x, y, z], float)
    R = ry(-a.ry)
    if block or a.pose == 'block':
        return R.copy(), T + R @ np.array([0, a.bsize / 2, 0])
    s = a.size
    t = s / 16
    if a.pose == 'flat':
        R2 = R @ rx(math.pi / 2) @ rz(-a.roll if roll else 0.0)
        return R2, T + R @ np.array([0, t / 2, 0])
    R1 = R @ rx(a.tilt)
    return R1 @ rz(-a.roll if roll else 0.0), T + R1 @ np.array([0, s / 2, 0])


def item_box(a, block=False):
    """the item's box in its own frame: (lo, size) - the sprite slab, or the egg block"""
    if block or a.pose == 'block':
        b = a.bsize
        w, h, d = EGG_BLOCK
        return np.array([-w * b / 2, -b / 2, -d * b / 2]), np.array([w * b, h * b, d * b])
    s = a.size
    return np.array([-s / 2, -s / 2, -s / 32]), np.array([s, s, s / 16])


def is_diag(a):
    """a slim item (a tube, a syringe) drawn along its sprite's diagonal, bottom-left to top-right"""
    return a.vol is not None and a.vol[0] < 0.5 * a.size


def check_frame(a, block=False):
    """the frame of the item's check volume: a slim item's volume lies along its sprite's diagonal"""
    if is_diag(a) and not (block or a.pose == 'block'):
        R, T = anchor_frame(a, block, roll=False)
        return R @ rz(-(a.roll - math.pi / 4)), T
    return anchor_frame(a, block, roll=False)


def check_volume(a, block=False):
    """the space an item takes for the checks, in its own frame: its `vol` or the whole box (a slim item's volume
    is centred on the sprite, along the diagonal; any other stands on the sprite's bottom edge)"""
    if a.vol is not None and not (block or a.pose == 'block'):
        w, h, d = a.vol
        if is_diag(a):
            return np.array([-w / 2, -h / 2, -d / 2]), np.array([w, h, d], float)
        return np.array([-w / 2, -a.size / 2, -d / 2]), np.array([w, h, d], float)
    return item_box(a, block)


# ------------------------------------------------------------------------------------------------ status display

M, GAP, LAMP = 0.3, 0.3, 0.8


def display_rects(w, h, lanes):
    """the display's layout: bars (one per lane, stacked from the top) left, two lamps (state above, done below)
    right. -> {'bars': [(x, y, w, h)], 'state': (x, y, w, h), 'done': (x, y, w, h)} (px from the lower-left)"""
    lx = w - M - LAMP
    state = (lx, h - M - LAMP, LAMP, LAMP)
    done = (lx, M, LAMP, LAMP)
    bw = lx - GAP - M
    area = h - 2 * M
    if lanes > 3:
        # many lanes (the incubator's eggs): upright columns that fill from the bottom, left to right
        cw = min(1.0, (bw - (lanes - 1) * GAP) / lanes)
        bars = [(M + i * (cw + GAP), M, cw, area) for i in range(lanes)]
        return {'bars': bars, 'state': state, 'done': done, 'vertical': True}
    bh = min(1.0, (area - (lanes - 1) * GAP) / lanes)
    bars = [(M, h - M - (i + 1) * bh - i * GAP, bw, bh) for i in range(lanes)]
    return {'bars': bars, 'state': state, 'done': done, 'vertical': False}


COLORS = {'track': (22, 52, 60), 'fill': (61, 255, 224), 'full': (125, 255, 74), 'working': (125, 255, 74),
          'attention': (255, 176, 46), 'error': (255, 74, 58), 'done': (180, 255, 250), 'off': (10, 26, 34)}
