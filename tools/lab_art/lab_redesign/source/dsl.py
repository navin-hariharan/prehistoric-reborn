"""Tiny cube-model DSL (Minecraft ModelPart-compatible) for the redesigned lab machines.

Coordinates are written as seen from the FRONT of the machine: x = screen-right, y = up, z = depth (front = -z).
Internally everything is stored in Minecraft's axes (x east, y up, z south; the machine's front faces -z), which means
x and the y/z rotation signs are mirrored on the way in.  Rotation order is Minecraft's: Rz * Ry * Rx.
"""
import math
import numpy as np

LOOP = 4.8          # seconds: every animation tiles this
TAU = math.tau


def rot_matrix(rx, ry, rz):
    cx, sx = math.cos(rx), math.sin(rx)
    cy, sy = math.cos(ry), math.sin(ry)
    cz, sz = math.cos(rz), math.sin(rz)
    RX = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    RY = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    RZ = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return RZ @ RY @ RX


class Box:
    __slots__ = ('lo', 'size', 'mat', 'opts', 'glass', 'name', 'uv', 'key', 'infl')

    def __init__(self, x, y, z, w, h, d, mat, opts=None, name='', infl=0.0):
        # screen-space min corner -> minecraft
        self.lo = np.array([-(x + w), y, z], float)
        self.size = np.array([w, h, d], float)
        self.mat = mat
        self.opts = opts or {}
        self.name = name
        self.uv = None
        self.infl = infl
        self.key = None


class Anchor:
    """where a machine slot's real item is drawn: a point on a part (screen space, the item's bottom centre), the item's
    size in px (a flat item's sprite width; a block item's full-block size), its pose ('up': standing, facing the
    front, tipped back by tilt; 'flat': lying on its back, its top towards the back; 'block': a block item standing on
    the point), turned by ry about the vertical, its sprite rolled by roll (radians, counter-clockwise seen from the
    front: 45 degrees stands a diagonal tube sprite upright), and the slots it shows (the first that holds
    something). vol: the space the item takes for the checks (w, h, d px), if not the whole sprite."""
    __slots__ = ('part', 'name', 'pos', 'size', 'pose', 'slots', 'ry', 'tilt', 'roll', 'vol', 'bsize', 'held')

    def __init__(self, part, name, pos, size, pose, slots, ry=0.0, tilt=0.0, roll=0.0, vol=None, bsize=None, held=False):
        self.held = held            # gripped by its part (a clamp): it may sit inside the part's boxes
        self.part, self.name, self.pos, self.size, self.pose, self.slots = part, name, pos, size, pose, slots
        self.ry, self.tilt, self.roll, self.vol = ry, tilt, roll, vol
        # a block item (a dinosaur egg) shown here is drawn as a block of bsize px (its model: an egg 6 x 9 x 6 of 16)
        self.bsize = bsize if bsize is not None else (size if pose == 'block' else size * 1.5)


class Screen:
    """an on-machine status display: the drawing area on the FRONT face of a part's box (screen space: x0, y0 = its
    lower-left corner seen from the front, z = the face's depth), w x h px, with `lanes` progress bars."""
    __slots__ = ('part', 'x0', 'y0', 'z', 'w', 'h', 'lanes')

    def __init__(self, part, x0, y0, z, w, h, lanes):
        self.part, self.x0, self.y0, self.z, self.w, self.h, self.lanes = part, x0, y0, z, w, h, lanes


class Part:
    def __init__(self, name, parent=None, pos=(0, 0, 0), rot=(0, 0, 0), scale=(1, 1, 1)):
        self.anchors = []
        self.screens = []
        self.show_if = None          # a slot: the part only shows while that slot holds something
        self.fx = False              # an effect (light, bubble, spark): may float, may pass through things
        self.name = name
        self.parent = parent
        self.pos = np.array([-pos[0], pos[1], pos[2]], float)
        self.rot = np.array([rot[0], -rot[1], -rot[2]], float)
        self.scale = np.array(scale, float)
        self.boxes = []
        self.children = []
        self.anims = []
        self.visible = True
        if parent is not None:
            parent.children.append(self)

    def box(self, x, y, z, w, h, d, mat, opts=None, name='', infl=0.0):
        b = Box(x, y, z, w, h, d, mat, opts, name or self.name, infl)
        self.boxes.append(b)
        return b

    def add(self, name, pos=(0, 0, 0), rot=(0, 0, 0), scale=(1, 1, 1)):
        return Part(name, self, pos, rot, scale)

    def item(self, name, x, y, z, size, slots, pose='up', ry=0.0, tilt=0.0, roll=0.0, vol=None, bsize=None, held=False):
        self.anchors.append(Anchor(self, name, (x, y, z), size, pose, tuple(slots), ry, tilt, roll, vol, bsize, held))
        return self

    def screen(self, x0, y0, z, w, h, lanes=1):
        self.screens.append(Screen(self, x0, y0, z, w, h, lanes))
        return self

    # ---- animation: every motion is a function of the loop phase p in [0,1)
    def spin(self, axis, revs=1.0, phase=0.0):
        self.anims.append(('rot', axis, lambda p, r=revs, ph=phase: TAU * (r * p + ph)))
        return self

    def wave(self, kind, axis, amp, cycles=1, phase=0.0):
        self.anims.append((kind, axis, lambda p, a=amp, c=cycles, ph=phase: a * math.sin(TAU * (c * p + ph))))
        return self

    def pulse(self, kind, axis, amp, start=0.0, end=1.0, cycles=1, hold=0.25):
        """eases 0 -> amp -> hold -> 0 inside [start,end] of every cycle (a cycle = 1/cycles of the loop)."""
        def f(p, a=amp, s=start, e=end, c=cycles, h=hold):
            q = (p * c) % 1.0
            if q <= s or q >= e:
                return 0.0
            u = (q - s) / (e - s)
            up = (1 - h) / 2
            if u < up:
                x = u / up
            elif u < up + h:
                x = 1.0
            else:
                x = (1 - u) / up
            return a * (x * x * (3 - 2 * x))
        self.anims.append((kind, axis, f))
        return self

    def sweep(self, kind, axis, amp, start=0.0, end=1.0, cycles=1):
        """0 before start, eases 0 -> amp between start and end, holds, snaps back at the cycle wrap."""
        def f(p, a=amp, s=start, e=end, c=cycles):
            q = (p * c) % 1.0
            if q <= s:
                return 0.0
            if q >= e:
                return a
            u = (q - s) / (e - s)
            return a * (u * u * (3 - 2 * u))
        self.anims.append((kind, axis, f))
        return self

    def blink(self, start, end, cycles=1):
        """visible only in [start, end] of every cycle (scale snaps to 0 otherwise)."""
        def f(p, s=start, e=end, c=cycles):
            q = (p * c) % 1.0
            return 1.0 if s <= q <= e else 0.0
        self.anims.append(('vis', 0, f))
        return self

    # kinds: 'rot' (rad), 'mov' (px, screen axes), 'scl' (multiplier on axis), 'vis' (0/1)
    def pose(self, p):
        rot = self.rot.copy()
        pos = self.pos.copy()
        scale = self.scale.copy()
        vis = True
        for kind, axis, f in self.anims:
            v = f(p)
            if kind == 'rot':
                # screen-convention axis -> minecraft sign
                rot[axis] += v if axis == 0 else -v
            elif kind == 'mov':
                pos[axis] += -v if axis == 0 else v
            elif kind == 'scl':
                scale[axis] *= v
            elif kind == 'vis':
                if v < 0.5:
                    vis = False
        return pos, rot, scale, vis


class Model:
    def __init__(self, name, root):
        self.name = name
        self.root = root

    def parts(self, node=None):
        node = node or self.root
        yield node
        for c in node.children:
            yield from self.parts(c)

    def transforms(self, p, filled=None):
        """-> {id(part): (R 3x3, T (3,), scale (3,), shown)} at loop phase p; filled: the slots holding something (None:
        every conditional part shows)"""
        out = {}

        def walk(part, M, T, S, parent_vis):
            pos, rot, scale, vis = part.pose(p)
            vis = vis and parent_vis
            if part.show_if is not None and filled is not None and part.show_if not in filled:
                vis = False
            R = rot_matrix(*rot)
            T2 = T + M @ (pos * S)
            M2 = M @ R
            S2 = S * scale
            out[id(part)] = (M2, T2, S2, vis)
            for c in part.children:
                walk(c, M2, T2, S2, vis)

        walk(self.root, np.eye(3), np.zeros(3), np.ones(3), True)
        return out

    def world_boxes(self, p, filled=None):
        """-> list of (box, R (3x3), T (3,), scale(3,)) at loop phase p; hidden parts are skipped."""
        tr = self.transforms(p, filled)
        out = []
        for part in self.parts():
            M, T, S, vis = tr[id(part)]
            if vis:
                for b in part.boxes:
                    out.append((b, M, T, S))
        return out
