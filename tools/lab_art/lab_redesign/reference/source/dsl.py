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


class Part:
    def __init__(self, name, parent=None, pos=(0, 0, 0), rot=(0, 0, 0), scale=(1, 1, 1)):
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

    def world_boxes(self, p):
        """-> list of (box, R (3x3), T (3,), scale(3,)) at loop phase p; hidden parts are skipped."""
        out = []

        def walk(part, M, T, S, parent_vis):
            pos, rot, scale, vis = part.pose(p)
            vis = vis and parent_vis
            R = rot_matrix(*rot)
            T2 = T + M @ (pos * S)
            M2 = M @ R
            S2 = S * scale
            if vis:
                for b in part.boxes:
                    out.append((b, M2, T2, S2))
            for c in part.children:
                walk(c, M2, T2, S2, vis)

        walk(self.root, np.eye(3), np.zeros(3), np.ones(3), True)
        return out
