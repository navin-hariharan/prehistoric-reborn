"""Shared building blocks of the lab machines (v2): plinths, status screens, glass enclosures, vials, tanks, helixes,
claws, ribs, eggs. Every helper builds parts that rest on something (see DESIGN.md: the support rules) and names its
boxes so that the flaw checks (analyse.py) can list designed contacts by name."""
import math
from dsl import Part

TOP = 4.0          # every plinth: 3 px of mossy basalt + a 1 px graphite deck


def plinth(root, inlay='amber', glyph=True):
    """the 16 x 16 basalt plinth (the lab's signature): moss creeping up the sides, a glowing inlay line on the front,
    an ammonite glyph; a graphite deck on top. Returns the deck height (TOP)."""
    root.box(-8, 0, -8, 16, 3, 16, 'basalt', {'moss': True, 'inlay': inlay, 'inlay_y': 1, 'glyph': 'ammonite' if glyph else None}, 'plinth')
    root.box(-7.5, 3, -7.5, 15, 1, 15, 'graphite', {'panel': True, 'inlay': inlay, 'inlay_y': 0, 'inlay_faces': ('north',)}, 'deck')
    return TOP


def led(parent, x, y, z, w=1, h=1, d=0.5, color='teal', name='led'):
    return parent.box(x, y, z, w, h, d, 'led', {'color': color}, name)


def status_screen(parent, name, x, y, z, w, h, lanes=1, depth=0.6, tilt=0.0, color='teal'):
    """an on-machine status display: a titanium bezel whose BACK is at (x, y, z) (bottom centre), standing out
    `depth` px towards the front, and a dark screen 0.2 px proud of it. The renderer draws the live readout on the
    screen's front face (one progress bar per lane, the state lamp and the done lamp: see LabMachineRenderer)."""
    s = parent.add(name, pos=(x, y, z), rot=(tilt, 0, 0))
    s.box(-w / 2 - 0.4, -0.4, -depth, w + 0.8, h + 0.8, depth, 'titanium', None, 'bezel')
    s.box(-w / 2, 0, -depth - 0.2, w, h, 0.2, 'screen', {'status': True, 'color': color}, 'screen')
    s.screen(-w / 2, 0, -depth - 0.2, w, h, lanes)
    return s


def glass_case(parent, name, x, y, z, w, h, d, tint='#bff7f0', alpha=40, frame='titanium', port=None, posts=True,
               top=True):
    """a glass enclosure of thin panes (0.4 px) between corner posts, on a base ring; `port`: (px, pz, size) a square
    hole in the top pane (for a drill bit or a shaft) with a grommet. Returns the part (origin: bottom centre)."""
    c = parent.add(name, pos=(x, y, z))
    t = 0.4
    gl = {'alpha': alpha, 'tint': tint}
    c.box(-w / 2, 0, -d / 2, w, 0.8, d, frame, None, 'ring')
    y0 = 0.8
    ph = h
    # panes (inset between the posts)
    c.box(-w / 2 + 0.8, y0, -d / 2 + 0.2, w - 1.6, ph, t, 'glass', gl, 'pane_f')
    c.box(-w / 2 + 0.8, y0, d / 2 - 0.2 - t, w - 1.6, ph, t, 'glass', gl, 'pane_b')
    c.box(-w / 2 + 0.2, y0, -d / 2 + 0.8, t, ph, d - 1.6, 'glass', gl, 'pane_l')
    c.box(w / 2 - 0.2 - t, y0, -d / 2 + 0.8, t, ph, d - 1.6, 'glass', gl, 'pane_r')
    if posts:
        for sx in (-w / 2, w / 2 - 0.8):
            for sz in (-d / 2, d / 2 - 0.8):
                c.box(sx, y0, sz, 0.8, h, 0.8, frame, None, 'post')
    if top:
        yt = y0 + h          # the top pane sits inside the top frame
        x0, x1, z0, z1 = -w / 2 + 0.8, w / 2 - 0.8, -d / 2 + 0.8, d / 2 - 0.8     # inside the top frame
        if port is None:
            c.box(x0, yt, z0, x1 - x0, t, z1 - z0, 'glass', gl, 'pane_top')
        else:
            px, pz, ps = port
            hx0, hx1, hz0, hz1 = px - ps / 2, px + ps / 2, pz - ps / 2, pz + ps / 2
            c.box(x0, yt, z0, x1 - x0, t, hz0 - z0, 'glass', gl, 'pane_top')
            c.box(x0, yt, hz1, x1 - x0, t, z1 - hz1, 'glass', gl, 'pane_top')
            c.box(x0, yt, hz0, hx0 - x0, t, ps, 'glass', gl, 'pane_top')
            c.box(hx1, yt, hz0, x1 - hx1, t, ps, 'glass', gl, 'pane_top')
            # the grommet around the port (sits on the pane)
            g = 0.35
            c.box(hx0 - g, yt + t, hz0 - g, ps + 2 * g, 0.3, g, frame, None, 'grommet')
            c.box(hx0 - g, yt + t, hz1, ps + 2 * g, 0.3, g, frame, None, 'grommet')
            c.box(hx0 - g, yt + t, hz0, g, 0.3, ps, frame, None, 'grommet')
            c.box(hx1, yt + t, hz0, g, 0.3, ps, frame, None, 'grommet')
    if posts:
        # the top frame on the posts
        c.box(-w / 2, y0 + h, -d / 2, w, 0.5, 0.8, frame, None, 'frame')
        c.box(-w / 2, y0 + h, d / 2 - 0.8, w, 0.5, 0.8, frame, None, 'frame')
        c.box(-w / 2, y0 + h, -d / 2 + 0.8, 0.8, 0.5, d - 1.6, frame, None, 'frame')
        c.box(w / 2 - 0.8, y0 + h, -d / 2 + 0.8, 0.8, 0.5, d - 1.6, frame, None, 'frame')
    return c


def fill_curve(lo=0.2, hi=1.0, cycles=1, phase=0.0):
    """a liquid level that rises and falls between lo and hi of the column (scale on y from the liquid's floor)"""
    return lambda p, c=cycles, ph=phase, a=lo, b=hi: a + (b - a) * (0.5 - 0.5 * math.cos(2 * math.pi * (p * c + ph)))


def vial(parent, name, x, y, z, color='teal', h=6, cycles=1, phase=0.0, lo=0.25, hi=0.95):
    """a glass tube on a titanium foot with a cap; the liquid inside fills and drains (never above the glass)"""
    v = parent.add(name, pos=(x, y, z))
    v.box(-1.5, 0, -1.5, 3, 0.8, 3, 'titanium', None, 'foot')
    v.box(-1, 0.8, -1, 2, h, 2, 'glass', {'alpha': 52}, 'tube')
    v.box(-1.2, h + 0.8, -1.2, 2.4, 0.8, 2.4, 'titanium', None, 'cap')
    liq = v.add('liq', pos=(0, 0.8, 0))
    liq.box(-0.7, 0, -0.7, 1.4, h - 0.3, 1.4, 'liquid', {'color': color}, 'liquid')
    liq.anims.append(('scl', 1, fill_curve(lo, hi, cycles, phase)))
    return v


def tank(parent, name, x, y, z, w=3.4, h=8, d=3.4, color='teal', cycles=1, phase=0.0):
    """a glass tank between titanium foot and cap plates; the liquid column breathes inside it"""
    t = parent.add(name, pos=(x, y, z))
    t.box(-w / 2 - 0.3, 0, -d / 2 - 0.3, w + 0.6, 0.8, d + 0.6, 'titanium', None, 'foot')
    t.box(-w / 2, 0.8, -d / 2, w, h, d, 'glass', {'alpha': 50}, 'glass')
    t.box(-w / 2 - 0.3, h + 0.8, -d / 2 - 0.3, w + 0.6, 0.8, d + 0.6, 'titanium', None, 'cap')
    liq = t.add('liq', pos=(0, 0.8, 0))
    liq.box(-w / 2 + 0.4, 0, -d / 2 + 0.4, w - 0.8, h - 0.3, d - 0.8, 'liquid', {'color': color}, 'liquid')
    liq.anims.append(('scl', 1, fill_curve(0.45, 0.92, cycles, phase)))
    return t


def helix(parent, name, x, y, z, rungs=9, step=0.95, radius=1.35, revs=1.0, c1='teal', c2='pink', phase=0.0):
    """a DNA double helix on a central spindle (the spindle stands on the part's origin: a bearing below it)"""
    h = parent.add(name, pos=(x, y, z))
    h.spin(1, revs, phase)
    h.box(-0.3, 0, -0.3, 0.6, rungs * step + 0.3, 0.6, 'titanium', None, 'spindle')
    for i in range(rungs):
        r = h.add('rung%d' % i, pos=(0, 0.5 + i * step, 0), rot=(0, i * 0.62, 0))
        r.box(-radius + 0.45, 0, -0.2, 2 * radius - 0.9, 0.4, 0.4, 'bone', None, 'rung')
        r.box(-radius, -0.2, -0.4, 0.8, 0.8, 0.8, 'led', {'color': c1}, 'base1')
        r.box(radius - 0.8, -0.2, -0.4, 0.8, 0.8, 0.8, 'led', {'color': c2}, 'base2')
    return h


def claw(parent, name, x, y, z, ry=0.0, size=1.0, curl=0.5, up=False):
    """a raptor claw of three tapering bone joints (rooted at the part's origin; up: it rises instead of hanging)"""
    c = parent.add(name, pos=(x, y, z), rot=(0, ry, 0))
    s = size
    if up:
        c.box(-0.8 * s, 0, -0.8 * s, 1.6 * s, 1.4 * s, 1.6 * s, 'bone', None, 'c1')
        c2 = c.add('c2', pos=(0, 1.4 * s, 0), rot=(-curl, 0, 0))
        c2.box(-0.6 * s, 0, -0.6 * s, 1.2 * s, 1.5 * s, 1.2 * s, 'bone', None, 'c2')
        c3 = c2.add('c3', pos=(0, 1.5 * s, 0), rot=(-curl * 1.2, 0, 0))
        c3.box(-0.35 * s, 0, -0.35 * s, 0.7 * s, 1.4 * s, 0.7 * s, 'bone', None, 'c3')
    else:
        c.box(-0.8 * s, -1.4 * s, -0.8 * s, 1.6 * s, 1.4 * s, 1.6 * s, 'bone', None, 'c1')
        c2 = c.add('c2', pos=(0, -1.4 * s, 0), rot=(curl, 0, 0))
        c2.box(-0.6 * s, -1.5 * s, -0.6 * s, 1.2 * s, 1.5 * s, 1.2 * s, 'bone', None, 'c2')
        c3 = c2.add('c3', pos=(0, -1.5 * s, 0), rot=(curl * 1.2, 0, 0))
        c3.box(-0.35 * s, -1.4 * s, -0.35 * s, 0.7 * s, 1.4 * s, 0.7 * s, 'bone', None, 'c3')
    return c


def hinge(parent, x, y, z, length, axis='x', name='hinge'):
    """a hinge barrel (titanium) centred on (x, y, z) along an axis"""
    r = 0.45
    if axis == 'x':
        return parent.box(x - length / 2, y - r, z - r, length, 2 * r, 2 * r, 'titanium', None, name)
    return parent.box(x - r, y - r, z - length / 2, 2 * r, 2 * r, length, 'titanium', None, name)


def link(parent, name, pos, rot, length, width, mat='bone', pin=0.6, stem=1.1, fork=True, axis='x'):
    """one jointed segment of a limb or a neck, pivoting on its parent's fork: a titanium tongue round the pivot
    (pin x pin, between the parent's cheeks), a slim stem, the body (width x width) up to the fork at its far end
    (two cheeks that take the next segment's tongue; axis: the joint's turning axis, x or z). The next segment's
    pivot: (0, length, 0)."""
    s = parent.add(name, pos=pos, rot=rot)
    k = pin / 2
    s.box(-k, -k, -k, pin, pin, pin, 'titanium', None, 'tongue')
    s.box(-k, k, -k, pin, stem - k, pin, mat, None, 'stem')
    top = length - 0.45 if fork else length
    s.box(-width / 2, stem, -width / 2, width, top - stem, width, mat, None, 'body')
    if fork:
        t = max(0.3, width / 2 + 0.1 - k)          # the cheeks stand out of the body (no shared face)
        for sx in (-1, 1):
            x0 = k if sx > 0 else -k - t
            if axis == 'x':
                s.box(x0, length - 0.75, -k, t, 0.75 + k, pin, 'titanium', None, 'cheek')
            else:                                    # a fork for a joint that turns about z
                s.box(-k, length - 0.75, x0, pin, 0.75 + k, t, 'titanium', None, 'cheek')
    return s
