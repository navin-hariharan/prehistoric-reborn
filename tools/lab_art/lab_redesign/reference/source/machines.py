import math
from dsl import Part
from kit import *

TAU = math.tau


def extractor():
    root = Part('base')
    top = plinth(root, 16, 14, 3, 'amber')
    # ---------------- control tower (back-left)
    tw = root.add('tower', pos=(-5.5, top, 1.5))
    tw.box(-2.6, 0, -3.5, 5.2, 9, 7, 'bone', None, 'column')
    tw.box(-2.3, 0.6, -3.9, 4.6, 8, 0.5, 'graphite', {'inlay': 'teal', 'inlay_y': 1}, 'face')
    tw.box(-3.0, 9, -3.9, 6.0, 1.2, 7.8, 'titanium', None, 'cap')
    tw.box(-2.0, 4.2, -4.3, 4.0, 4.0, 0.5, 'screen', {'color': 'teal'}, 'screen')
    for i, c in enumerate(('teal', 'amber', 'teal')):
        led(tw, -1.9 + i * 1.5, 2.8, -4.2, 1, 0.8, 0.4, c)
    # ---------------- specimen chamber (centre-right)
    ch = root.add('chamber', pos=(2.0, top, -0.5))
    ch.box(-4.2, 0, -4.4, 8.4, 0.8, 8.8, 'titanium', None, 'ring')
    ch.box(-3.6, 0.8, -3.8, 7.2, 6.2, 7.6, 'glass', {'alpha': 40, 'tint': '#ffd89a'}, 'dome')
    for sx in (-3.9, 3.0):
        for sz in (-4.1, 3.2):
            ch.box(sx, 0.8, sz, 0.9, 6.4, 0.9, 'graphite', {'panel': False}, 'post')
    plat = ch.add('platter', pos=(0, 0.8, 0))
    plat.spin(1, 2)
    plat.box(-3.2, 0, -3.2, 6.4, 0.9, 6.4, 'bone', None, 'disc')
    plat.box(-1.0, 0.9, -1.0, 2, 0.6, 2, 'titanium', None, 'hub')
    plat.box(-1.9, 1.5, -1.9, 3.8, 3.8, 3.8, 'amber', {'bug': True, 'alpha': 190}, 'nugget')
    core = plat.add('emb', pos=(0, 2.6, 0))
    core.box(-0.7, 0, -0.7, 1.4, 1.4, 1.4, 'ember', None, 'core')
    # hood lid with a slot, hinged at the back; teeth along the front lip
    lid = ch.add('lid', pos=(0, 7.0, 3.9))
    lid.pulse('rot', 0, -0.62, 0.55, 0.95, 1, 0.5)
    lid.box(-4.2, 0, -8.6, 8.4, 1.3, 3.2, 'bone', None, 'front')
    lid.box(-4.2, 0, -5.4, 2.9, 1.3, 2.4, 'bone', None, 'l')
    lid.box(1.3, 0, -5.4, 2.9, 1.3, 2.4, 'bone', None, 'r')
    lid.box(-4.2, 0, -3.0, 8.4, 1.3, 3.2, 'bone', None, 'back')
    for i in range(7):
        lid.box(-3.7 + i * 1.15, -1.3, -8.5, 0.8, 1.3, 0.8, 'bone', None, 'tooth')
    # ---------------- drill gantry on the right-back
    g = root.add('gantry', pos=(5.2, top, 4.0))
    g.box(-1.0, 0, -1.0, 2, 14, 2, 'titanium', None, 'mast')
    g.box(-1.1, 3, -1.1, 2.2, 0.5, 2.2, 'led', {'color': 'teal'}, 'band')
    boom = g.add('boom', pos=(0, 13.0, 0))
    boom.box(-1.2, 0, -1.2, 2.4, 2.2, 2.4, 'titanium', None, 'knuckle')
    boom.box(-4.1, 0.4, -0.9, 3.4, 1.4, 1.8, 'bone', None, 'beam')
    boom.box(-4.1, 0.4, -5.6, 1.8, 1.4, 5.0, 'bone', None, 'beam2')
    carriage = boom.add('carriage', pos=(-3.2, 0, -4.8))
    carriage.box(-1.3, -0.4, -1.4, 2.6, 2.6, 3.6, 'titanium', None, 'head')
    needle = carriage.add('needle', pos=(0, -0.4, -0.5))
    needle.pulse('mov', 1, -2.4, 0.08, 0.5, 1, 0.5)
    needle.box(-0.45, -4.6, -0.45, 0.9, 4.6, 0.9, 'steel', {'tip': True}, 'bit')
    needle.box(-0.7, -0.6, -0.7, 1.4, 0.9, 1.4, 'led', {'color': 'amber'}, 'collar')
    # ---------------- sample vial (front-left)
    vial(root, 'vial', -5.8, top, -4.4, 'teal', 5.2)
    return root


def sequencer():
    root = Part('base')
    top = plinth(root, 17, 11, 3, 'teal')
    # three helix chambers
    for i, x in enumerate((-5.2, 0.0, 5.2)):
        ch = root.add('chamber%d' % (i + 1), pos=(x, top, 1.6))
        ch.box(-2.6, 0, -2.6, 5.2, 1.0, 5.2, 'titanium', None, 'foot')
        ch.box(-2.0, 1.0, -2.0, 4.0, 10.0, 4.0, 'glass', {'alpha': 44, 'tint': '#bff7f0'}, 'tube')
        ch.box(-2.6, 11.0, -2.6, 5.2, 1.0, 5.2, 'titanium', None, 'cap')
        helix(ch, 'dna', 0, 1.2, 0, rungs=9, step=1.0, radius=1.35, revs=(1 if i % 2 == 0 else -1),
              c1='teal' if i != 1 else 'amber', c2='pink', phase=i * 0.33)
        scan = ch.add('scan', pos=(0, 1.2, 0))
        scan.anims.append(('mov', 1, lambda p, ph=i / 3.0: 4.5 + 4.5 * math.sin(2 * math.pi * (p + ph))))
        scan.box(-1.9, 0, -1.9, 3.8, 0.3, 3.8, 'led', {'color': 'teal'}, 'beam')
    # vertebral spine across the top back
    sp = root.add('spine', pos=(0, top + 13.2, 3.6))
    for i in range(9):
        x = -7.6 + i * 1.9
        sp.box(x - 0.8, 0, -1.0, 1.6, 2.0, 2.0, 'bone', None, 'vert')
        sp.box(x - 0.35, 2.0, -0.35, 0.7, 1.2, 0.7, 'bone', None, 'spike')
    for sx in (-8.2, 7.0):
        root.box(sx, top, 2.8, 1.2, 13.2, 1.6, 'titanium', None, 'post')
    # data ticker along the spine front
    for i in range(10):
        l = sp.add('tick%d' % i, pos=(-7.5 + i * 1.65, 0.7, -1.1))
        l.blink((i / 10.0) % 1.0, ((i + 3) / 10.0) % 1.0 if i < 7 else 1.0, 1)
        l.box(-0.4, 0, -0.1, 0.8, 0.6, 0.3, 'led', {'color': 'teal' if i % 3 else 'amber'}, 'tick')
    # front console with a leaning display
    root.box(-8.0, top, -5.0, 16.0, 1.4, 3.2, 'graphite', {'inlay': 'teal', 'inlay_y': 0}, 'console')
    scr = root.add('display', pos=(-6.2, top + 1.4, -3.4), rot=(0.55, 0, 0))
    scr.box(-0.2, 0, -0.5, 7.6, 4.6, 0.8, 'titanium', None, 'frame')
    scr.box(0.2, 0.4, -0.95, 6.8, 3.8, 0.5, 'screen', {'color': 'teal'}, 'screen')
    for i in range(6):
        k = root.add('key%d' % i, pos=(1.0 + i * 1.15, top + 1.4, -4.2))
        k.blink((i * 0.13) % 1, ((i * 0.13) % 1) + 0.45 if (i * 0.13) % 1 < 0.55 else 1.0, 1)
        k.box(0, 0, 0, 0.9, 0.5, 0.9, 'led', {'color': 'pink' if i % 2 else 'teal'}, 'key')
        root.box(1.0 + i * 1.15, top + 1.4, -4.2, 0.9, 0.3, 0.9, 'bone', None, 'keybase')
    return root


def _fusion(hybrid):
    root = Part('base')
    top = plinth(root, 16, 16, 3, 'amber' if not hybrid else 'pink')
    root.box(-4.5, top, -4.5, 9, 1.6, 9, 'graphite', {'inlay': 'teal', 'inlay_y': 0, 'inlay_faces': ('north', 'west', 'east', 'south')}, 'pedestal')
    y0 = top + 1.6
    root.box(-2.8, y0, -2.8, 5.6, 0.6, 5.6, 'titanium', None, 'seat')
    root.box(-2.5, y0 + 0.6, -2.5, 5.0, 7.4, 5.0, 'glass', {'alpha': 36, 'tint': '#ffd9a0'}, 'chamber')
    root.box(-2.9, y0 + 8.0, -2.9, 5.8, 0.9, 5.8, 'titanium', None, 'cap')
    cy = y0 + 4.2
    core = root.add('core', pos=(0, cy, 0), rot=(0.78, 0, 0.62))
    core.spin(1, 1)
    core.box(-1.5, -1.5, -1.5, 3, 3, 3, 'ember', None, 'crystal')
    halo = root.add('halo', pos=(0, cy, 0))
    halo.spin(1, -1)
    halo.box(-2.0, -2.0, -2.0, 4, 4, 4, 'amber', {'alpha': 90, 'glow': 1.4}, 'halo')

    def ring(name, ax, revs, r, col):
        rp = root.add(name, pos=(0, cy, 0), rot=(math.pi / 2 if ax == 0 else 0, 0, 0))
        rp.spin(1, revs) if ax != 0 else None
        inner = rp
        if ax == 0:
            inner = rp.add(name + 'i')
            inner.spin(1, revs)
        for sx, sz, w, d in ((-r, -r, 2 * r + 0.7, 0.7), (-r, r, 2 * r + 0.7, 0.7), (-r, -r, 0.7, 2 * r + 0.7), (r, -r, 0.7, 2 * r + 0.7)):
            inner.box(sx, -0.35, sz, w, 0.7, d, 'titanium', None, 'bar')
        for sx, sz in ((-r, -r), (r, -r), (-r, r), (r, r)):
            inner.box(sx - 0.2, -0.55, sz - 0.2, 1.1, 1.1, 1.1, 'led', {'color': col}, 'node')
        return rp
    ring('ring1', 1, 1, 3.7, 'teal')
    if hybrid:
        ring('ring2', 0, -1, 3.9, 'pink')
    # tanks + pipes with flowing packets
    cols = [('amber', -6.2, 0, -1), ('teal', 6.2, 0, 1)]
    if hybrid:
        cols.append(('pink', 0, 6.2, 0))
    for i, (c, x, z, dirn) in enumerate(cols):
        tank(root, 'tank%d' % i, x, top, z, 3.6, 9, 3.6, c, 1, i * 0.33)
        if dirn != 0:
            px = x - dirn * 1.9
            root.box(-4.2 if dirn < 0 else 2.5, top + 5.0, -0.6, 1.7, 1.2, 1.2, 'titanium', None, 'pipe')
            pk = root.add('packet%d' % i, pos=(-4.0 if dirn < 0 else 4.0, top + 5.2, -0.4))
            pk.sweep('mov', 0, 1.4 * (1 if dirn < 0 else -1), 0.05, 0.9, 2)
            pk.blink(0.05, 0.9, 2)
            pk.box(-0.4, 0, 0, 0.8, 0.8, 0.8, 'led', {'color': c}, 'packet')
        else:
            root.box(-0.6, top + 5.0, 2.5, 1.2, 1.2, 1.9, 'titanium', None, 'pipe')
            pk = root.add('packet%d' % i, pos=(-0.4, top + 5.2, 4.2))
            pk.sweep('mov', 2, -1.4, 0.05, 0.9, 2)
            pk.blink(0.05, 0.9, 2)
            pk.box(0, 0, 0, 0.8, 0.8, 0.8, 'led', {'color': c}, 'packet')
    # a leaning screen at the front
    scr = root.add('display', pos=(-3.5, top, -7.0), rot=(0.5, 0, 0))
    scr.box(-0.2, 0, -0.4, 7.4, 4.0, 1.0, 'titanium', None, 'frame')
    scr.box(0.2, 0.4, -0.85, 6.6, 3.2, 0.5, 'screen', {'color': 'pink' if hybrid else 'teal'}, 'screen')
    root.box(-4.0, top, -7.8, 8.0, 1.2, 1.4, 'bone', None, 'ledge')
    if hybrid:
        # a crown of claws on the cap
        for i, (cx, cz, ry) in enumerate(((-2.4, -2.4, 0.8), (2.4, -2.4, -0.8), (-2.4, 2.4, 2.4), (2.4, 2.4, -2.4))):
            c = claw(root, 'claw%d' % i, cx, y0 + 12.4, cz, ry, 1.0, -0.5)
            c.rot[0] = math.pi  # point up
    else:
        root.box(-1.2, y0 + 8.9, -1.2, 2.4, 1.5, 2.4, 'bone', None, 'knob')
    return root


def combinator():
    return _fusion(False)


def hybridizer():
    return _fusion(True)


def synthesizer():
    root = Part('base')
    top = plinth(root, 17, 14, 3, 'teal')
    vy = top
    root.box(-4.6, vy, -4.6, 9.2, 1.0, 9.2, 'titanium', None, 'vat_ring')
    root.box(-3.7, vy + 1.0, -3.7, 7.4, 10.0, 7.4, 'glass', {'alpha': 40, 'tint': '#c9ffb8'}, 'vat')
    liq = root.add('slurry', pos=(0, vy + 1.1, 0))
    liq.box(-3.1, 0, -3.1, 6.2, 8.6, 6.2, 'liquid', {'color': 'green', 'alpha': 150}, 'slurry')
    liq.anims.append(('scl', 1, lambda p: 0.82 + 0.1 * math.sin(2 * math.pi * p * 2)))
    pad = root.add('paddle', pos=(0, vy + 1.0, 0))
    pad.spin(1, 3)
    pad.box(-0.4, 0, -0.4, 0.8, 11.4, 0.8, 'titanium', None, 'axle')
    for j, yy in enumerate((2.0, 5.2, 8.2)):
        b = pad.add('blade%d' % j, pos=(0, yy, 0), rot=(0, j * 0.8, 0))
        b.box(-2.6, 0, -0.35, 5.2, 0.9, 0.7, 'bone', None, 'blade')
    # bubbles
    rng = [(-1.6, 0.8), (1.5, -1.2), (0.2, 1.9), (-0.9, -1.8), (1.9, 1.4), (-2.0, -0.2)]
    for i, (bx, bz) in enumerate(rng):
        b = root.add('bub%d' % i, pos=(bx, vy + 2.0, bz))
        ph = i / len(rng)
        b.anims.append(('mov', 1, lambda p, ph=ph: 7.0 * ((p * 2 + ph) % 1.0)))
        b.anims.append(('vis', 0, lambda p, ph=ph: 1.0 if 0.06 < (p * 2 + ph) % 1.0 < 0.94 else 0.0))
        b.box(-0.35, 0, -0.35, 0.7, 0.7, 0.7, 'led', {'color': 'white' if i % 2 else 'green'}, 'bubble')
    # lid with a crown of teeth
    lid = root.add('lid', pos=(0, vy + 11.0, 3.8))
    lid.pulse('rot', 0, -0.20, 0.1, 0.9, 1, 0.4)
    lid.box(-4.2, 0, -8.0, 8.4, 1.3, 8.4, 'bone', None, 'plate')
    lid.box(-1.0, 1.3, -4.7, 2.0, 1.6, 2.0, 'titanium', None, 'bearing')
    for i, (tx, tz) in enumerate(((-3.6, -7.4), (0, -7.6), (3.6, -7.4), (-3.9, -3.9), (3.9, -3.9), (-3.6, -0.6), (0, -0.4), (3.6, -0.6))):
        lid.box(tx - 0.5, 1.3, tz - 0.5, 1.0, 1.9, 1.0, 'bone', None, 'tooth')
    # four nucleotide canisters
    cfg = [('teal', -6.6, 3.6), ('pink', 6.6, 3.6), ('amber', -6.6, -3.6), ('green', 6.6, -3.6)]
    for i, (c, x, z) in enumerate(cfg):
        cp = root.add('can%d' % i, pos=(x, top, z))
        cp.box(-1.9, 0, -1.9, 3.8, 0.8, 3.8, 'titanium', None, 'foot')
        cp.box(-1.5, 0.8, -1.5, 3.0, 7.0, 3.0, 'glass', {'alpha': 48}, 'body')
        cp.box(-1.9, 7.8, -1.9, 3.8, 1.0, 3.8, 'titanium', None, 'cap')
        cp.box(-1.6, 6.2, -1.6, 3.2, 0.6, 3.2, 'led', {'color': c}, 'band')
        lq = cp.add('liq', pos=(0, 0.9, 0))
        lq.box(-1.1, 0, -1.1, 2.2, 6.6, 2.2, 'liquid', {'color': c}, 'liquid')
        lq.anims.append(('scl', 1, lambda p, ph=i / 4.0: 0.62 + 0.3 * math.sin(2 * math.pi * (p + ph))))
        sgn = -1 if x < 0 else 1
        px = x - sgn * 1.9
        root.box(-4.9 if sgn < 0 else 3.6, top + 5.4, z - 0.5, 1.3, 1.0, 1.0, 'titanium', None, 'pipe')
    return root


def _embryo(dish=False, tubes=False):
    root = Part('base')
    top = plinth(root, 16, 16, 3, 'teal')
    # turntable with the (optional) petri dish
    tt = root.add('turntable', pos=(0, top, -2.6))
    tt.box(-4.2, 0, -4.2, 8.4, 0.8, 8.4, 'titanium', None, 'plate')
    tt.box(-3.6, 0.8, -3.6, 7.2, 0.5, 7.2, 'graphite', {'inlay': 'teal', 'inlay_y': 0, 'inlay_faces': ('north', 'south', 'east', 'west')}, 'tray')
    tt.spin(1, 1)
    if dish:
        tt.box(-3.0, 1.3, -3.0, 6.0, 1.0, 6.0, 'glass', {'alpha': 70}, 'dish')
        tt.box(-2.6, 1.4, -2.6, 5.2, 0.6, 5.2, 'liquid', {'color': 'teal'}, 'gel')
        em = tt.add('embryo', pos=(0, 2.0, 0))
        em.box(-0.8, 0, -0.8, 1.6, 1.4, 1.6, 'ember', None, 'embryo')
        em.anims.append(('scl', 1, lambda p: 1.0 + 0.25 * math.sin(2 * math.pi * p * 2)))
    # the neck arm: a robotic long-neck
    mast = root.add('mast', pos=(0, top, 6.3))
    mast.box(-1.7, 0, -1.7, 3.4, 2.4, 3.4, 'basalt', {'inlay': 'amber', 'inlay_y': 1}, 'stand')
    nod = lambda p: math.sin(2 * math.pi * p)
    segs = [(4.5, -0.2, 0.0), (4.0, -0.5, 0.18), (3.4, -0.6, 0.30), (3.0, -0.9, 0.34)]
    parent, y = mast, 2.4
    total = 0
    for i, (L, rx, nodk) in enumerate(segs):
        s = parent.add('neck%d' % i, pos=(0, y, 0), rot=(rx, 0, 0))
        s.anims.append(('rot', 0, lambda p, k=nodk: -k * (0.5 + 0.5 * math.sin(2 * math.pi * (p - 0.25)))))
        w = 2.4 - 0.2 * i
        s.box(-w / 2, 0, -w / 2, w, L, w, 'bone', None, 'vert')
        s.box(-0.35, L * 0.2, -w / 2 - 0.5, 0.7, L * 0.6, 0.6, 'bone', None, 'spine')
        s.box(-w / 2 - 0.15, L - 0.5, -w / 2 - 0.15, w + 0.3, 0.7, w + 0.3, 'titanium', None, 'joint')
        parent, y = s, L
        total += rx
    head = parent
    # head with an eye + syringe that stays vertical
    head.box(-1.3, 0.2, -2.6, 2.6, 2.0, 2.6, 'bone', None, 'skull')
    head.box(0.95, 1.2, -2.7, 0.5, 0.5, 0.4, 'led', {'color': 'amber'}, 'eye1')
    head.box(-1.45, 1.2, -2.7, 0.5, 0.5, 0.4, 'led', {'color': 'amber'}, 'eye2')
    sy = head.add('syringe', pos=(0, 0.2, -1.5), rot=(-(math.pi - (0.2 + 0.5 + 0.6 + 0.9) - 0.0) * 0 + (math.pi - 2.2), 0, 0))
    sy.anims.append(('rot', 0, lambda p: 0.0))
    sy.box(-0.8, -3.6, -0.8, 1.6, 3.6, 1.6, 'glass', {'alpha': 80}, 'barrel')
    sy.box(-0.55, -3.4, -0.55, 1.1, 2.4, 1.1, 'liquid', {'color': 'teal'}, 'fluid')
    sy.box(-0.4, -0.2, -0.4, 0.8, 0.8, 0.8, 'titanium', None, 'plunger')
    sy.box(-0.25, -6.0, -0.25, 0.5, 2.4, 0.5, 'steel', {'tip': True}, 'needle')
    # control box + dial on the right
    root.box(3.8, top, -5.0, 4.4, 3.4, 3.6, 'graphite', {'inlay': 'amber', 'inlay_y': 1}, 'console')
    root.box(4.2, top + 3.4, -4.8, 3.6, 0.6, 3.0, 'bone', None, 'lid')
    dial = root.add('dial', pos=(6.0, top + 2.0, -5.3))
    dial.spin(2, 1)
    dial.box(-1.0, -1.0, -0.4, 2.0, 2.0, 0.6, 'titanium', None, 'knob')
    dial.box(-0.2, 0.1, -0.5, 0.4, 0.9, 0.3, 'led', {'color': 'amber'}, 'pointer')
    if tubes:
        rk = root.add('rack', pos=(-5.8, top, -2.0))
        rk.box(-1.6, 0, -4.2, 3.2, 0.9, 8.4, 'bone', None, 'base')
        rk.box(-1.6, 3.2, -4.2, 3.2, 0.5, 8.4, 'bone', None, 'bar')
        for i, c in enumerate(('teal', 'pink', 'amber', 'green')):
            tp = rk.add('t%d' % i, pos=(0, 0.9, -3.0 + i * 2.0))
            tp.box(-0.6, 0, -0.6, 1.2, 4.6, 1.2, 'glass', {'alpha': 60}, 'tube')
            lq = tp.add('lq', pos=(0, 0.1, 0))
            lq.box(-0.4, 0, -0.4, 0.8, 3.4, 0.8, 'liquid', {'color': c}, 'liq')
            lq.anims.append(('scl', 1, lambda p, ph=i / 4: 0.75 + 0.2 * math.sin(2 * math.pi * (p + ph))))
    return root


def embryonic():
    return _embryo(False, False)


def embryonic_petri():
    return _embryo(True, False)


def embryonic_tubes():
    return _embryo(False, True)


def embryonic_full():
    return _embryo(True, True)


def _calc(egg_in):
    root = Part('base')
    top = plinth(root, 16, 14, 3, 'amber')
    # glass case
    root.box(-7.2, top, -5.2, 14.4, 10.0, 10.4, 'glass', {'alpha': 34, 'tint': '#d7fff6'}, 'case')
    for sx in (-7.4, 6.2):
        for sz in (-5.4, 4.2):
            root.box(sx, top, sz, 1.2, 10.6, 1.2, 'titanium', None, 'pillar')
    for (rx, rz, rw, rd) in ((-7.6, -5.6, 15.2, 1.4), (-7.6, 4.2, 15.2, 1.4), (-7.6, -5.6, 1.4, 11.2), (6.2, -5.6, 1.4, 11.2)):
        root.box(rx, top + 10.0, rz, rw, 1.4, rd, 'bone', None, 'roof')
    for i in range(8):
        root.box(-6.6 + i * 1.8, top + 11.4, 4.6, 1.0, 1.4, 1.0, 'bone', None, 'ridge')
    root.box(-1.0, top + 10.0, -5.6, 2.0, 1.4, 1.4, 'led', {'color': 'amber'}, 'lamp')
    root.box(-3.2, top, -3.2, 6.4, 0.9, 6.4, 'bone', None, 'cradle')
    root.box(-2.6, top + 0.9, -2.6, 5.2, 0.4, 5.2, 'moss', None, 'nest')
    for i in range(3):
        a = i * 2.094 + 0.5
        tp = root.add('talon%d' % i, pos=(3.0 * math.sin(a), top + 1.3, 3.0 * math.cos(a)), rot=(0, a, 0))
        tp.box(-0.7, 0, -0.7, 1.4, 2.6, 1.4, 'bone', None, 't1')
        t2 = tp.add('t2', pos=(0, 2.6, 0), rot=(0.5, 0, 0))
        t2.box(-0.55, 0, -0.55, 1.1, 2.6, 1.1, 'bone', None, 't2')
        t3 = t2.add('t3', pos=(0, 2.6, 0), rot=(0.6, 0, 0))
        t3.box(-0.35, 0, -0.35, 0.7, 2.2, 0.7, 'bone', None, 't3')
    cp = root.add('cup', pos=(0, top + 1.3, 0))
    if egg_in:
        cp.spin(1, 1)
        egg(cp, 'egg', 0, 0, 0, 1.15)
        ring = cp.add('seam', pos=(0, 2.4, 0))
        ring.anims.append(('scl', 0, lambda p: 0.9 + 0.1 * math.sin(2 * math.pi * p * 2)))
        ring.anims.append(('scl', 2, lambda p: 0.9 + 0.1 * math.sin(2 * math.pi * p * 2)))
        ring.box(-1.95, 0, -1.95, 3.9, 0.35, 3.9, 'led', {'color': 'amber'}, 'seam')
    else:
        em = cp.add('orb', pos=(0, 1.5, 0))
        em.anims.append(('mov', 1, lambda p: 0.5 * math.sin(2 * math.pi * p * 2)))
        em.box(-0.9, 0, -0.9, 1.8, 1.8, 1.8, 'amber', {'alpha': 140, 'glow': 2.0}, 'orb')
        em.box(-0.4, 0.5, -0.4, 0.8, 0.8, 0.8, 'ember', None, 'seed')
    # syringe arm (left, hangs from the roof)
    a1 = root.add('arm_s', pos=(-5.4, top + 10.0, 0.0), rot=(0, 0, -0.1))
    a1.pulse('rot', 2, 0.22, 0.1, 0.7, 1, 0.4)
    a1.box(-0.9, -4.0, -0.9, 1.8, 4.0, 1.8, 'titanium', None, 'upper')
    a2 = a1.add('fore', pos=(0, -4.0, 0), rot=(0, 0, 0.9))
    a2.pulse('rot', 2, -0.1, 0.1, 0.7, 1, 0.4)
    a2.box(-0.7, -4.2, -0.7, 1.4, 4.2, 1.4, 'bone', None, 'fore')
    sy = a2.add('syr', pos=(0, -4.2, 0), rot=(0, 0, -0.78))
    sy.box(-0.7, -3.0, -0.7, 1.4, 3.0, 1.4, 'glass', {'alpha': 90}, 'barrel')
    sy.box(-0.45, -2.8, -0.45, 0.9, 1.8, 0.9, 'liquid', {'color': 'amber'}, 'fluid')
    sy.box(-0.2, -4.4, -0.2, 0.4, 1.4, 0.4, 'steel', {'tip': True}, 'needle')
    # calcium sprayer (right)
    a3 = root.add('arm_c', pos=(5.4, top + 10.0, 0.0), rot=(0, 0, 0.1))
    a3.pulse('rot', 2, -0.15, 0.2, 0.8, 1, 0.4)
    a3.box(-0.9, -3.6, -0.9, 1.8, 3.6, 1.8, 'titanium', None, 'upper')
    nz = a3.add('nozzle', pos=(0, -3.6, 0), rot=(0, 0, -0.75))
    nz.box(-1.1, -2.2, -1.1, 2.2, 2.2, 2.2, 'bone', None, 'nozzle')
    nz.box(-0.5, -2.8, -0.5, 1.0, 0.8, 1.0, 'led', {'color': 'white'}, 'tip')
    for i in range(9):
        d = root.add('dust%d' % i, pos=(3.0 - (i % 3) * 0.9, top + 6.6, -1.0 + (i // 3) * 1.1))
        ph = i / 9.0
        d.anims.append(('mov', 1, lambda p, ph=ph: -5.0 * ((p * 2 + ph) % 1.0)))
        d.anims.append(('mov', 0, lambda p, ph=ph: -1.8 * ((p * 2 + ph) % 1.0)))
        d.anims.append(('vis', 0, lambda p, ph=ph: 1.0 if 0.05 < (p * 2 + ph) % 1.0 < 0.9 else 0.0))
        d.box(-0.3, 0, -0.3, 0.6, 0.6, 0.6, 'led', {'color': 'white'}, 'dust')
    return root


def calcifier():
    return _calc(False)


def calcifier_egg():
    return _calc(True)


def incubator():
    root = Part('base')
    top = plinth(root, 18, 14, 3, 'amber')
    # rotating nest tray
    tray = root.add('tray', pos=(-1.5, top, 0))
    tray.spin(1, 1)
    tray.box(-5.4, 0, -5.4, 10.8, 0.9, 10.8, 'bone', None, 'disc')
    tray.box(-4.8, 0.9, -4.8, 9.6, 0.6, 9.6, 'moss', None, 'nest')
    spots = [(0, 0), (3.0, 0.4), (-3.0, -0.4), (0.4, 3.0), (-0.4, -3.0)]
    for i, (ex, ez) in enumerate(spots):
        egg(tray, 'egg%d' % i, ex, 1.5, ez, 0.92, ry=i * 1.3, tilt=0.08 * ((i % 2) * 2 - 1))
    # glass dome and bone rib cage
    root.box(-6.6, top, -5.6, 10.2, 12.6, 11.2, 'glass', {'alpha': 30, 'tint': '#ffe0a8'}, 'dome')
    R = 6.4
    for k in range(6):
        a = k * math.pi / 3
        rib(root, 'rib%d' % k, -1.5 + R * math.cos(a), top, R * math.sin(a), -a, R, 13.6, 1.0, 6)
    root.box(-4.0, top + 13.2, -2.5, 5.0, 1.0, 5.0, 'titanium', None, 'crown')
    # heat lamps
    for i, (lx, lz) in enumerate(((-2.8, -1.0), (-1.5, 1.0), (-0.3, -1.0))):
        l = root.add('lamp%d' % i, pos=(lx, top + 12.4, lz))
        l.anims.append(('scl', 0, lambda p, ph=i / 3: 0.8 + 0.2 * math.sin(2 * math.pi * (p * 2 + ph))))
        l.anims.append(('scl', 2, lambda p, ph=i / 3: 0.8 + 0.2 * math.sin(2 * math.pi * (p * 2 + ph))))
        l.box(-0.7, 0, -0.7, 1.4, 0.8, 1.4, 'ember', None, 'lamp')
    # thermostat tower (right)
    tw = root.add('tower', pos=(6.4, top, 0))
    tw.box(-2.2, 0, -3.0, 4.4, 14.0, 6.0, 'bone', None, 'housing')
    tw.box(-1.9, 0.6, -3.5, 3.8, 12.8, 0.6, 'graphite', {'inlay': 'amber', 'inlay_y': 1}, 'face')
    tw.box(-1.2, 8.0, -3.9, 2.4, 3.6, 0.5, 'screen', {'color': 'amber'}, 'screen')
    tw.box(-0.5, 1.6, -4.0, 1.0, 5.2, 1.0, 'glass', {'alpha': 70}, 'thermo')
    th = tw.add('mercury', pos=(0, 1.7, 0))
    th.anims.append(('scl', 1, lambda p: 0.6 + 0.35 * (0.5 + 0.5 * math.sin(2 * math.pi * p))))
    th.box(-0.25, 0, -3.8, 0.5, 4.8, 0.5, 'liquid', {'color': 'amber'}, 'merc')
    tw.box(-2.6, 14.0, -3.4, 5.2, 1.0, 6.8, 'titanium', None, 'cap')
    dial = tw.add('dial', pos=(0, 6.6, -3.9))
    dial.wave('rot', 2, 0.6, 1)
    dial.box(-0.9, -0.9, -0.3, 1.8, 1.8, 0.6, 'titanium', None, 'dial')
    dial.box(-0.15, 0, -0.4, 0.3, 0.9, 0.3, 'led', {'color': 'red'}, 'needle')
    return root
