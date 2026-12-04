"""Shared building blocks of the redesigned lab: plinths, vials, helixes, rib arches, claws, tanks."""
import math
from dsl import Part


def plinth(root, w=16, d=14, h=3, inlay='amber', moss=True, deck=True):
    root.box(-w / 2, 0, -d / 2, w, h, d, 'basalt', {'moss': moss, 'inlay': inlay, 'inlay_y': 1, 'glyph': 'ammonite' if w >= 14 else None}, 'plinth')
    if deck:
        root.box(-w / 2 + 0.5, h, -d / 2 + 0.5, w - 1, 1, d - 1, 'graphite', {'panel': True, 'inlay': inlay, 'inlay_y': 0, 'inlay_faces': ('north',)}, 'deck')
    return h + (1 if deck else 0)


def led(parent, x, y, z, w=1, h=1, d=0.5, color='teal', name='led'):
    return parent.box(x, y, z, w, h, d, 'led', {'color': color}, name)


def vial(parent, name, x, y, z, color='teal', h=6, fill=True, cycles=1):
    """glass tube on a titanium foot with a liquid that fills and drains; returns the vial Part"""
    v = parent.add(name, pos=(x, y, z))
    v.box(-1.5, 0, -1.5, 3, 0.8, 3, 'titanium', None, 'foot')
    v.box(-1, 0.8, -1, 2, h, 2, 'glass', {'alpha': 52}, 'tube')
    v.box(-1.2, h + 0.8, -1.2, 2.4, 0.8, 2.4, 'titanium', None, 'cap')
    liq = v.add('liq', pos=(0, 0.9, 0))
    liq.box(-0.7, 0, -0.7, 1.4, h - 0.2, 1.4, 'liquid', {'color': color}, 'liquid')
    if fill:
        liq.anims.append(('scl', 1, lambda p, c=cycles: 0.18 + 0.82 * (0.5 - 0.5 * math.cos(2 * math.pi * p * c))))
    return v


def helix(parent, name, x, y, z, rungs=9, step=0.95, radius=1.5, revs=1.0, c1='teal', c2='pink', phase=0.0):
    """a spinning DNA double helix made of rungs; the group spins about y"""
    h = parent.add(name, pos=(x, y, z))
    h.spin(1, revs, phase)
    h.box(-0.3, 0, -0.3, 0.6, rungs * step + 0.4, 0.6, 'titanium', None, 'axle')
    for i in range(rungs):
        r = h.add('rung%d' % i, pos=(0, 0.4 + i * step, 0), rot=(0, i * 0.62, 0))
        r.box(-radius, 0, -0.25, 2 * radius, 0.5, 0.5, 'bone', None, 'rung')
        r.box(-radius - 0.2, -0.2, -0.45, 0.9, 0.9, 0.9, 'led', {'color': c1}, 'b1')
        r.box(radius - 0.7, -0.2, -0.45, 0.9, 0.9, 0.9, 'led', {'color': c2}, 'b2')
    return h


def rib(parent, name, x, y, z, ry, radius=6.0, height=7.0, thick=1.1, segs=5, mat='bone'):
    """one bone rib: a quarter-ellipse arc built from tilted segments. Rooted at (x,y,z); local -x points at the dome centre."""
    base = parent.add(name, pos=(x, y, z), rot=(0, ry, 0))
    pts = []
    for i in range(segs + 1):
        a = (math.pi / 2) * i / segs
        pts.append((-radius * (1 - math.cos(a)), height * math.sin(a)))
    for i in range(segs):
        (x0, y0), (x1, y1) = pts[i], pts[i + 1]
        L = math.hypot(x1 - x0, y1 - y0) + 0.5
        ang = math.atan2(y1 - y0, x1 - x0)
        s = base.add('s%d' % i, pos=(x0, y0, 0), rot=(0, 0, ang))
        t = thick * (1.0 - 0.06 * i)
        s.box(-0.25, -t / 2, -t / 2, L, t, t, mat, None, 'seg')
    return base


def claw(parent, name, x, y, z, ry=0, size=1.0, curl=0.5):
    """a raptor claw: three tapering bone blocks curling forward"""
    c = parent.add(name, pos=(x, y, z), rot=(0, ry, 0))
    c.box(-0.9 * size, -1.2 * size, -0.9 * size, 1.8 * size, 1.4 * size, 1.8 * size, 'bone', None, 'c1')
    c2 = c.add('c2', pos=(0, -1.2 * size, 0), rot=(curl, 0, 0))
    c2.box(-0.7 * size, -1.5 * size, -0.7 * size, 1.4 * size, 1.6 * size, 1.4 * size, 'bone', None, 'c2')
    c3 = c2.add('c3', pos=(0, -1.5 * size, 0), rot=(curl * 1.2, 0, 0))
    c3.box(-0.4 * size, -1.4 * size, -0.4 * size, 0.8 * size, 1.5 * size, 0.8 * size, 'bone', None, 'c3')
    return c


def tank(parent, name, x, y, z, w=4, h=9, d=4, color='teal', cycles=1, fill_phase=0.0):
    """a glass tank with titanium caps and a liquid column that breathes"""
    t = parent.add(name, pos=(x, y, z))
    t.box(-w / 2 - 0.3, 0, -d / 2 - 0.3, w + 0.6, 1, d + 0.6, 'titanium', None, 'foot')
    t.box(-w / 2, 1, -d / 2, w, h, d, 'glass', {'alpha': 50}, 'glass')
    t.box(-w / 2 - 0.3, h + 1, -d / 2 - 0.3, w + 0.6, 1, d + 0.6, 'titanium', None, 'cap')
    liq = t.add('liq', pos=(0, 1.2, 0))
    liq.box(-w / 2 + 0.5, 0, -d / 2 + 0.5, w - 1, h - 0.4, d - 1, 'liquid', {'color': color}, 'liquid')
    liq.anims.append(('scl', 1, lambda p, c=cycles, ph=fill_phase: 0.55 + 0.4 * math.sin(2 * math.pi * (p * c + ph))))
    return t


def egg(parent, name, x, y, z, size=1.0, ry=0.0, tilt=0.0):
    """an egg built from three stacked boxes"""
    e = parent.add(name, pos=(x, y, z), rot=(tilt, ry, 0))
    s = size
    e.box(-1.2 * s, 0, -1.2 * s, 2.4 * s, 0.8 * s, 2.4 * s, 'egg', None, 'e1')
    e.box(-1.6 * s, 0.8 * s, -1.6 * s, 3.2 * s, 2.4 * s, 3.2 * s, 'egg', None, 'e2')
    e.box(-1.2 * s, 3.2 * s, -1.2 * s, 2.4 * s, 1.0 * s, 2.4 * s, 'egg', None, 'e3')
    e.box(-0.7 * s, 4.2 * s, -0.7 * s, 1.4 * s, 0.5 * s, 1.4 * s, 'egg', None, 'e4')
    return e
