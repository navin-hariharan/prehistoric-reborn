"""The lab machines, v2 (see ../DESIGN.md): the user's lab_redesign look (basalt plinths with moss, fossil bone,
titanium, teal / amber glow) refined into working machines - one block (16 x 16 px), at most 1.4 blocks tall, every
moving part carried by an axle, a hinge, a rail or a sleeve, the slots' real items shown where they belong
(Part.item), and a live status display on each (kit.status_screen).

Screen space: x right, y up, z depth (the front is -z). Slots are the block entity's (lab/LabLayouts)."""
import math
from dsl import Part
from kit import *

TAU = math.tau

# designed contacts: (box or item name, box or item name) pairs that may touch or overlap while parts move
# (checked by analyse.py; everything else must keep clear)
ALLOW = {
    'extractor': [('bit', 'sample'), ('nut', 'leadscrew')],
    'sequencer': [],
    'combinator': [],
    'hybridizer': [('spoke', 'hub')],
    'synthesizer': [],
    'embryonic': [('embryo', 'dish'), ('embryo', 'syringe'), ('dish', 'syringe')],
    'calcifier': [('syringe', 'egg')],
    'incubator': [('axle', 'trunnion')],
}

# what each machine's preview shows in its slots (item names of textures/item, 'egg' = minecraft:egg,
# '*_egg' = a dinosaur egg block)
SAMPLE_SLOTS = {
    'extractor': {0: 'blood_sample', 1: 'storage_disc', 2: 'storage_disc', 3: 'empty_test_tube'},
    'sequencer': {0: 'blood_sample', 1: 'storage_disc', 2: 'blood_sample', 3: 'storage_disc', 8: 'storage_disc', 4: 'blood_sample'},
    'combinator': {8: 'storage_disc', 9: 'storage_disc', 11: 'storage_disc'},
    'hybridizer': {0: 'storage_disc', 1: 'storage_disc', 2: 'storage_disc', 4: 'storage_disc', 5: 'storage_disc', 10: 'storage_disc'},
    'synthesizer': {0: 'storage_disc', 1: 'empty_test_tube', 2: 'dna_nucleotides', 3: 'dna', 4: 'dna'},
    'embryonic': {0: 'dna', 1: 'petri_dish', 2: 'empty_syringe', 3: 'embryo_syringe'},
    'calcifier': {0: 'embryo_syringe', 1: 'egg'},
    'incubator': {0: 'velociraptor_egg', 1: 'triceratops_egg', 2: 'velociraptor_egg', 4: 'stegosaurus_egg', 5: 'peat_moss'},
}


# ================================================================================================ DNA extractor

def extractor():
    """Amber specimen drill: a micro-drill on a lead-screw column bores a core from the specimen turning in a
    glass hood; the disc waits in the drive on the control tower; the products drop into the tray."""
    root = Part('base')
    top = plinth(root, 'amber')
    # ---------------- control tower (back left): drive slot with the disc, status screen
    tw = root.add('tower', pos=(-5.0, top, 3.0))
    tw.box(-2.5, 0, -2.5, 5, 11, 5, 'bone', None, 'column')
    tw.box(-2.2, 0.5, -2.9, 4.4, 10, 0.4, 'graphite', {'inlay': 'teal', 'inlay_y': 1}, 'face')
    tw.box(-2.8, 11, -2.8, 5.6, 1, 5.6, 'titanium', None, 'cap')
    tw.box(-1.8, 1.8, -3.5, 3.6, 0.9, 0.6, 'graphite', {'panel': False}, 'drive')
    tw.item('disc', 0, 2.7, -3.4, 3.2, (1,), 'up', tilt=0.06, vol=(2.8, 2.8, 0.2))
    status_screen(tw, 'display', 0, 7.0, -2.9, 3.6, 2.6, 1)
    for i, c in enumerate(('teal', 'amber', 'teal')):
        led(tw, -1.5 + i * 1.1, 10.2, -3.2, 0.7, 0.4, 0.3, c)
    # ---------------- specimen hood (front right): the sample turns on a stage in a clamp
    ch = glass_case(root, 'hood', 2.5, top, -1.5, 8, 6.4, 8, tint='#ffd89a', alpha=42, port=(0, 0, 1.6))
    stage = ch.add('stage', pos=(0, 0.8, 0))
    stage.spin(1, 1)
    stage.box(-0.9, 0, -0.9, 1.8, 0.5, 1.8, 'titanium', None, 'hub')
    stage.box(-2.2, 0.5, -2.2, 4.4, 0.6, 4.4, 'bone', None, 'platter')
    stage.box(-1.9, 1.1, -0.6, 0.8, 2.2, 1.2, 'bone', None, 'jaw')
    stage.box(1.1, 1.1, -0.6, 0.8, 2.2, 1.2, 'bone', None, 'jaw')
    stage.item('sample', 0, 1.1, 0, 3.6, (0,), 'up', roll=math.pi / 4, vol=(1.2, 3.6, 1.2))
    # fossil teeth along the hood's front frame (outside the glass)
    for i in range(5):
        ch.box(-2.75 + i * 1.2, 6.2, -4.35, 0.7, 1.0, 0.5, 'bone', None, 'tooth')
    # ---------------- drill column (behind the hood): mast, lead screw, motor; the carriage rides the mast
    col = root.add('column', pos=(2.5, top, 5.0))
    col.box(-1.6, 0, -1.6, 3.2, 1, 3.2, 'titanium', None, 'foot')
    col.box(-0.8, 1, -0.8, 1.6, 14, 1.6, 'titanium', None, 'mast')
    col.box(-0.3, 1, 0.8, 0.6, 14, 0.6, 'steel', None, 'leadscrew')
    col.box(-1.3, 15, -1.3, 2.6, 2.4, 2.9, 'titanium', None, 'motor')
    col.box(-1.0, 15.6, -1.4, 2.0, 0.6, 0.1, 'led', {'color': 'amber'}, 'motor_led')
    car = col.add('carriage', pos=(0, 10.6, 0))
    car.pulse('mov', 1, -1.6, 0.06, 0.62, 1, 0.35)
    car.box(-1.2, 0, -1.2, 2.4, 2.0, 0.4, 'titanium', None, 'sleeve')
    car.box(-1.2, 0, -0.8, 0.4, 2.0, 1.6, 'titanium', None, 'sleeve')
    car.box(0.8, 0, -0.8, 0.4, 2.0, 1.6, 'titanium', None, 'sleeve')
    car.box(-0.5, 0.4, 0.8, 1.0, 1.2, 0.8, 'titanium', None, 'nut')
    car.box(-0.6, 0.4, -7.1, 1.2, 1.2, 5.9, 'bone', None, 'arm')
    car.box(-1.0, -0.2, -7.4, 2.0, 2.0, 1.8, 'titanium', None, 'spindle_head')
    sp = car.add('spindle', pos=(0, -0.2, -6.5))
    sp.spin(1, 6)
    sp.box(-0.5, -0.8, -0.5, 1.0, 0.8, 1.0, 'titanium', None, 'chuck')
    sp.box(-0.25, -3.6, -0.25, 0.5, 2.8, 0.5, 'steel', {'tip': True}, 'bit')
    # a hose from the tower to the column foot
    root.box(-2.5, top + 4.0, 4.6, 3.9, 0.7, 0.7, 'rubber', None, 'hose')
    # ---------------- product tray (front left): the new disc and the empty tube drop in here
    tr = root.add('tray', pos=(-4.6, top, -5.0))
    tr.box(-2.8, 0, -2.2, 5.6, 0.5, 4.4, 'bone', None, 'tray')
    tr.box(-2.8, 0.5, -2.2, 5.6, 0.6, 0.4, 'bone', None, 'lip')
    tr.box(-2.8, 0.5, 1.8, 5.6, 0.6, 0.4, 'bone', None, 'lip')
    tr.item('out_a', -1.35, 0.5, 0, 2.6, (2, 4), 'flat')
    tr.item('out_b', 1.35, 0.5, 0, 2.6, (3, 5), 'flat')
    return root


# ================================================================================================ DNA sequencer

def sequencer():
    """Triple-helix scanning array: three glass read columns (a helix spins on a bearing in each, a scan ring
    sweeps it), samples and discs at the front console, the status screen on the spine beam (one bar per lane)."""
    root = Part('base')
    top = plinth(root, 'teal')
    lanes = (-4.6, 0.0, 4.6)
    for i, x in enumerate(lanes):
        ch = root.add('lane%d' % i, pos=(x, top, 3.5))
        ch.box(-2.1, 0, -2.1, 4.2, 0.8, 4.2, 'titanium', None, 'foot')
        ch.box(-0.6, 0.8, -0.6, 1.2, 0.5, 1.2, 'titanium', None, 'bearing')
        ch.box(-1.8, 0.8, -1.8, 3.6, 9.5, 3.6, 'glass', {'alpha': 44, 'tint': '#bff7f0'}, 'tube')
        ch.box(-2.1, 10.3, -2.1, 4.2, 0.8, 4.2, 'titanium', None, 'cap')
        helix(ch, 'dna', 0, 1.3, 0, rungs=9, step=0.95, radius=1.3, revs=(1 if i % 2 == 0 else -1),
              c1='teal' if i != 1 else 'amber', c2='pink', phase=i * 0.33)
        scan = ch.add('scan', pos=(0, 1.4, 0))
        scan.fx = True
        scan.anims.append(('mov', 1, lambda p, ph=i / 3.0: 4.0 + 3.8 * math.sin(2 * math.pi * (p + ph))))
        for (bx, bz, bw, bd) in ((-1.7, -1.7, 3.4, 0.25), (-1.7, 1.45, 3.4, 0.25), (-1.7, -1.45, 0.25, 2.9), (1.45, -1.45, 0.25, 2.9)):
            scan.box(bx, 0, bz, bw, 0.25, bd, 'led', {'color': 'teal'}, 'beam')
    # the spine beam on two posts, the vertebrae on top, the status screen on its front
    for sx in (-7.6, 6.7):
        root.box(sx, top, 5.6, 0.9, 11.6, 1.6, 'titanium', None, 'post')
    root.box(-7.6, top + 11.6, 5.4, 15.2, 3.8, 1.8, 'graphite', {'inlay': 'teal', 'inlay_y': 0}, 'beam')
    for i in range(8):
        x = -6.65 + i * 1.9
        root.box(x - 0.75, top + 15.4, 5.6, 1.5, 1.2, 1.4, 'bone', None, 'vert')
        root.box(x - 0.3, top + 16.6, 6.0, 0.6, 0.9, 0.6, 'bone', None, 'spike')
    status_screen(root, 'display', 0, top + 12.0, 5.4, 9.0, 3.0, 3)
    # front console: per lane a disc reader and a sample holder
    root.box(-7.5, top, -7.5, 15, 1.2, 4.6, 'graphite', {'inlay': 'teal', 'inlay_y': 0}, 'console')
    for i, x in enumerate(lanes):
        cs = root.add('station%d' % i, pos=(x, top + 1.2, -5.2))
        cs.box(-1.6, 0, -1.6, 3.2, 0.6, 1.0, 'graphite', {'panel': False}, 'reader')
        cs.item('disc', 0, 0.6, -1.1, 3.0, (1 + 2 * i, 6 + i), 'up', tilt=0.2, vol=(2.6, 2.6, 0.3))
        cs.box(-0.8, 0, 1.0, 1.6, 0.5, 1.6, 'titanium', None, 'holder')
        cs.item('sample', 0, 0.5, 1.8, 3.2, (2 * i,), 'up', roll=math.pi / 4, vol=(1.0, 3.2, 1.0))
        led(cs, -1.2, -0.9, -1.7, 0.6, 0.5, 0.2, 'teal' if i != 1 else 'amber', 'lane_led')
        # the sample line from the holder to the column foot
        root.box(x - 0.3, top, -2.9, 0.6, 0.5, 4.3, 'rubber', None, 'line')
    return root


# ================================================================================================ combinator / hybridizer

def _fusion(hybrid):
    """the fusion core: a crystal turning on a spindle in a glass chamber, a gyro ring on the spindle (and, in the
    hybridizer, a second ring on gimbal pins in the first); the DNA tanks feed it through glass pipes with light
    packets; the discs stand in a crate at the front, the product lies in the tray under the status screen."""
    root = Part('base')
    top = plinth(root, 'pink' if hybrid else 'amber')
    cz = 1.0
    root.box(-3.8, top, cz - 3.8, 7.6, 1.0, 7.6, 'graphite', {'inlay': 'pink' if hybrid else 'teal', 'inlay_y': 0,
                                                              'inlay_faces': ('north', 'west', 'east', 'south')}, 'pedestal')
    y0 = top + 1.0
    ch = glass_case(root, 'chamber', 0, y0, cz, 7.2, 8.4, 7.2, tint='#ffd9a0', alpha=36)
    ch.box(-0.6, 0.8, -0.6, 1.2, 0.4, 1.2, 'titanium', None, 'bearing')
    ch.box(-0.6, 8.8, -0.6, 1.2, 0.4, 1.2, 'titanium', None, 'bearing')    # under the top pane (8.8 + 0.4 = 9.2)
    rot = ch.add('rotor', pos=(0, 1.2, 0))
    rot.spin(1, 1)
    rot.box(-0.3, 0, -0.3, 0.6, 7.6, 0.6, 'titanium', None, 'spindle')
    cy = 3.8
    core = rot.add('core', pos=(0, cy, 0), rot=(0.62, 0, 0.62))
    core.box(-0.6, -0.6, -0.6, 1.2, 1.2, 1.2, 'ember', None, 'crystal')
    r1 = rot.add('ring1', pos=(0, cy, 0))
    for sx, sz, w, d in ((-2.05, -2.05, 4.1, 0.4), (-2.05, 1.65, 4.1, 0.4), (-2.05, -1.65, 0.4, 3.3), (1.65, -1.65, 0.4, 3.3)):
        r1.box(sx, -0.2, sz, w, 0.4, d, 'titanium', None, 'ring')
    for sx, sz in ((-2.05, -2.05), (1.55, -2.05), (-2.05, 1.55), (1.55, 1.55)):
        r1.box(sx - 0.05, -0.3, sz - 0.05, 0.6, 0.6, 0.6, 'led', {'color': 'teal'}, 'node')
    r1.box(0.3, -0.15, -0.15, 1.35, 0.3, 0.3, 'titanium', None, 'spoke')
    r1.box(-1.65, -0.15, -0.15, 1.35, 0.3, 0.3, 'titanium', None, 'spoke')
    if hybrid:
        # the gimbal: two frames (y-z squares at x = +-1.3) turn about x on bushings round the spokes
        g = r1.add('ring2', pos=(0, 0, 0))
        g.spin(0, -2)
        for sx in (-1, 1):
            x0 = 1.15 if sx > 0 else -1.45
            g.box(x0, -1.15, -1.15, 0.3, 0.3, 2.3, 'titanium', None, 'gimbal')
            g.box(x0, 0.85, -1.15, 0.3, 0.3, 2.3, 'titanium', None, 'gimbal')
            g.box(x0, -0.85, -1.15, 0.3, 1.7, 0.3, 'titanium', None, 'gimbal')
            g.box(x0, -0.85, 0.85, 0.3, 1.7, 0.3, 'titanium', None, 'gimbal')
            g.box(x0, -0.85, -0.15, 0.3, 0.6, 0.3, 'titanium', None, 'gimbal_arm')
            g.box(x0, 0.25, -0.15, 0.3, 0.6, 0.3, 'titanium', None, 'gimbal_arm')
            g.box(x0, -0.25, -0.15, 0.3, 0.1, 0.3, 'titanium', None, 'hub')
            g.box(x0, 0.15, -0.15, 0.3, 0.1, 0.3, 'titanium', None, 'hub')
            g.box(x0 + 0.05, -0.85, -0.85, 0.2, 0.3, 0.3, 'led', {'color': 'pink'}, 'gimbal_led')
            g.box(x0 + 0.05, 0.55, 0.55, 0.2, 0.3, 0.3, 'led', {'color': 'pink'}, 'gimbal_led')
    # tanks and glass feed pipes with light packets
    feeds = [('amber', -5.7, cz, 1), ('teal', 5.7, cz, -1)]
    if hybrid:
        feeds.append(('pink', 0.0, 6.4, 0))
    for i, (c, x, z, dirn) in enumerate(feeds):
        tw = 2.6
        tank(root, 'tank%d' % i, x, top, z, tw, 8.0, tw, c, 1, i * 0.33)
        if dirn != 0:
            x0 = x + dirn * (tw / 2)          # the tank's inner glass face
            x1 = -3.6 if dirn > 0 else 3.6         # the chamber's ring
            lo, hi = min(x0, x1), max(x0, x1)
            root.box(lo, top + 5.6, z - 0.5, hi - lo, 1.0, 1.0, 'glass', {'alpha': 70}, 'pipe')
            pk = root.add('packet%d' % i, pos=(x0 + dirn * 0.1, top + 5.8, z))
            pk.fx = True
            pk.sweep('mov', 0, (hi - lo - 0.6) * (1 if dirn > 0 else -1), 0.05, 0.9, 2)
            pk.blink(0.05, 0.9, 2)
            pk.box(-0.3, 0, -0.3, 0.6, 0.6, 0.6, 'led', {'color': c}, 'packet')
        else:
            z0, z1 = cz + 3.6, z - tw / 2
            root.box(-0.5, top + 5.6, z0, 1.0, 1.0, z1 - z0, 'glass', {'alpha': 70}, 'pipe')
            pk = root.add('packet%d' % i, pos=(0, top + 5.8, z1 - 0.4))
            pk.fx = True
            pk.sweep('mov', 2, -(z1 - z0 - 0.8), 0.05, 0.9, 2)
            pk.blink(0.05, 0.9, 2)
            pk.box(-0.3, 0, -0.3, 0.6, 0.6, 0.6, 'led', {'color': c}, 'packet')
    # the disc crate (front left): two stepped rows of four
    cr = root.add('crate', pos=(-3.4, top, -5.6))
    cr.box(-3.9, 0, -2.2, 7.8, 0.8, 4.4, 'bone', None, 'crate')
    cr.box(-3.9, 0.8, 0.0, 7.8, 0.8, 2.2, 'bone', None, 'step')
    for k in range(5):
        if hybrid or k in (0, 2, 4):
            cr.box(-3.9 + k * 1.85, 0.8, -2.2, 0.4, 0.9, 2.2, 'bone', None, 'divider')
    if hybrid:
        for k in range(4):
            cr.item('disc_f%d' % k, -2.775 + k * 1.85, 0.86, -1.1, 1.7, (k,), 'up', tilt=0.3, vol=(1.3, 1.3, 0.2))
            cr.item('disc_b%d' % k, -2.775 + k * 1.85, 1.66, 1.1, 1.7, (4 + k,), 'up', tilt=0.3, vol=(1.3, 1.3, 0.2))
    else:
        cr.item('disc_a', -1.85, 0.86, -1.1, 3.0, (8,), 'up', tilt=0.3, vol=(2.6, 2.6, 0.2))
        cr.item('disc_b', 1.85, 0.86, -1.1, 3.0, (9,), 'up', tilt=0.3, vol=(2.6, 2.6, 0.2))
    # product tray and status screen (front right)
    pt = root.add('outtray', pos=(4.3, top, -6.2))
    pt.box(-2.9, 0, -1.6, 5.8, 0.5, 3.2, 'bone', None, 'tray')
    pt.item('product', 0, 0.5, 0, 2.8, (10,) if hybrid else (11,), 'flat')
    root.box(1.7, top, -4.6, 5.2, 0.8, 1.4, 'titanium', None, 'screen_foot')
    status_screen(root, 'display', 4.3, top + 0.8, -3.5, 4.6, 2.6, 1, depth=0.6, tilt=0.35, color='pink' if hybrid else 'teal')
    if hybrid:
        # a crown of claws on the chamber's top frame
        for i, (x, z) in enumerate(((-3.2, -3.2), (3.2, -3.2), (-3.2, 3.2), (3.2, 3.2))):
            claw(ch, 'claw%d' % i, x, 8.4 + 0.8 + 0.5, z, ry=math.atan2(-x, -z), size=0.9, curl=-0.45, up=True)
    else:
        ch.box(-1.0, 9.6, -1.0, 2.0, 1.2, 2.0, 'bone', None, 'knob')
    return root


def combinator():
    return _fusion(False)


def hybridizer():
    return _fusion(True)


# ================================================================================================ DNA synthesizer

def synthesizer():
    """Nucleotide brewing vat (a bioreactor): a motor on the head plate drives the impeller through a sealed port;
    four nucleotide canisters feed the vat; the dispensing arm fills the test tube under it; DNA tubes stand in the
    rack; the disc sits in its reader; the flask of nucleotides in the intake."""
    root = Part('base')
    top = plinth(root, 'teal')
    vz = 1.6
    vat = glass_case(root, 'vat', 0, top, vz, 8, 9.0, 8, tint='#c9ffb8', alpha=40, port=(0, 0, 1.4))
    liq = vat.add('slurry', pos=(0, 0.8, 0))
    liq.box(-2.9, 0, -2.9, 5.8, 8.2, 5.8, 'liquid', {'color': 'green', 'alpha': 150}, 'slurry')
    liq.anims.append(('scl', 1, lambda p: 0.86 + 0.06 * math.sin(2 * math.pi * p * 2)))
    for i, (bx, bz) in enumerate([(-1.6, 0.8), (1.5, -1.2), (0.2, 1.9), (-0.9, -1.8), (1.9, 1.4), (-2.0, -0.2)]):
        b = vat.add('bub%d' % i, pos=(bx, 1.4, bz))
        b.fx = True
        ph = i / 6
        b.anims.append(('mov', 1, lambda p, ph=ph: 5.8 * ((p * 2 + ph) % 1.0)))
        b.anims.append(('vis', 0, lambda p, ph=ph: 1.0 if 0.06 < (p * 2 + ph) % 1.0 < 0.94 else 0.0))
        b.box(-0.3, 0, -0.3, 0.6, 0.6, 0.6, 'led', {'color': 'white' if i % 2 else 'green'}, 'bubble')
    # the head plate (bone, a crown of teeth on its rim) with the motor; the shaft passes the port
    hp = vat.add('head', pos=(0, 0.8 + 9.0 + 0.5, 0))
    for (x, z, w, d) in ((-3.6, -3.6, 7.2, 2.8), (-3.6, 0.8, 7.2, 2.8), (-3.6, -0.8, 2.8, 1.6), (0.8, -0.8, 2.8, 1.6)):
        hp.box(x, 0, z, w, 1.0, d, 'bone', None, 'headplate')
    for (tx, tz) in ((-3.0, -3.0), (0, -3.1), (3.0, -3.0), (-3.1, 0), (3.1, 0), (-3.0, 3.0), (0, 3.1), (3.0, 3.0)):
        hp.box(tx - 0.45, 1.0, tz - 0.45, 0.9, 1.4, 0.9, 'bone', None, 'tooth')
    for (x, z, w, d) in ((-0.9, -0.9, 1.8, 0.3), (-0.9, 0.6, 1.8, 0.3), (-0.9, -0.6, 0.3, 1.2), (0.6, -0.6, 0.3, 1.2)):
        hp.box(x, 1.0, z, w, 0.6, d, 'titanium', None, 'seal')
    hp.box(-1.9, 1.6, -1.9, 3.8, 3.2, 3.8, 'titanium', None, 'motor')
    status_screen(hp, 'display', 0, 2.0, -1.9, 3.0, 2.6, 1, depth=0.4, color='teal')
    imp = hp.add('impeller', pos=(0, 1.6, 0))
    imp.spin(1, 3)
    imp.box(-0.4, -10.4, -0.4, 0.8, 10.4, 0.8, 'titanium', None, 'shaft')
    for j, yy in enumerate((-9.6, -7.0, -4.4)):
        b = imp.add('blade%d' % j, pos=(0, yy, 0), rot=(0, j * 0.8, 0))
        b.box(-2.5, 0, -0.35, 5.0, 0.8, 0.7, 'bone', None, 'blade')
    # four nucleotide canisters (A, T, G, C) on the sides, glass feed pipes into the vat
    cfg = [('teal', -6.0, 4.0), ('pink', 6.0, 4.0), ('amber', -6.0, 0.2), ('green', 6.0, 0.2)]
    for i, (c, x, z) in enumerate(cfg):
        cp = root.add('can%d' % i, pos=(x, top, z))
        cp.box(-1.4, 0, -1.4, 2.8, 0.8, 2.8, 'titanium', None, 'foot')
        cp.box(-1.1, 0.8, -1.1, 2.2, 6.4, 2.2, 'glass', {'alpha': 48}, 'body')
        cp.box(-1.4, 7.2, -1.4, 2.8, 0.8, 2.8, 'titanium', None, 'cap')
        for (bx, bz, bw, bd) in ((-1.3, -1.3, 2.6, 0.2), (-1.3, 1.1, 2.6, 0.2), (-1.3, -1.1, 0.2, 2.2), (1.1, -1.1, 0.2, 2.2)):
            cp.box(bx, 5.6, bz, bw, 0.5, bd, 'led', {'color': c}, 'band')
        lq = cp.add('liq', pos=(0, 0.8, 0))
        lq.box(-0.8, 0, -0.8, 1.6, 4.6, 1.6, 'liquid', {'color': c}, 'liquid')
        lq.anims.append(('scl', 1, lambda p, ph=i / 4.0: 0.7 + 0.25 * math.sin(2 * math.pi * (p + ph))))
        sgn = -1 if x < 0 else 1
        x0, x1 = x - sgn * 1.1, sgn * 3.8
        lo, hi = min(x0, x1), max(x0, x1)
        root.box(lo, top + 3.4, z - 0.4, hi - lo, 0.8, 0.8, 'glass', {'alpha': 70}, 'pipe')
    # dispensing arm: from the head plate front down to the nozzle over the test tube
    root.box(1.1, top + 10.0, vz - 4.0 - 1.2, 0.8, 0.8, 1.2, 'titanium', None, 'arm')
    root.box(1.1, top + 7.2, vz - 4.0 - 2.0, 0.8, 3.6, 0.8, 'titanium', None, 'arm_down')
    root.box(0.9, top + 6.6, vz - 4.0 - 2.2, 1.2, 0.6, 1.2, 'led', {'color': 'green'}, 'nozzle')
    drop = root.add('drop', pos=(1.5, top + 6.2, vz - 5.6))
    drop.fx = True
    drop.anims.append(('mov', 1, lambda p: -1.4 * ((p * 4) % 1.0)))
    drop.anims.append(('vis', 0, lambda p: 1.0 if (p * 4) % 1.0 < 0.78 else 0.0))
    drop.box(-0.2, -0.4, -0.2, 0.4, 0.4, 0.4, 'liquid', {'color': 'green'}, 'droplet')
    th = root.add('tubeholder', pos=(1.5, top, vz - 5.6))
    th.box(-1.0, 0, -1.0, 2.0, 0.6, 2.0, 'titanium', None, 'holder')
    th.item('tube', 0, 0.6, 0, 3.2, (1,), 'up', roll=math.pi / 4, vol=(1.0, 3.2, 1.0))
    # intake (front left): the flask of nucleotides in a bone basket; the disc reader beside it
    ik = root.add('intake', pos=(-5.6, top, -5.4))
    ik.box(-1.8, 0, -1.8, 3.6, 0.6, 3.6, 'bone', None, 'basket')
    ik.box(-1.8, 0.6, -1.8, 3.6, 0.8, 0.4, 'bone', None, 'rim')
    ik.item('flask', 0, 0.6, 0.2, 3.2, (2,), 'up', vol=(2.4, 3.0, 2.4))
    rd = root.add('reader', pos=(-2.2, top, -6.0))
    rd.box(-1.4, 0, -1.0, 2.8, 1.0, 2.0, 'graphite', {'panel': False}, 'reader')
    rd.item('disc', 0, 1.0, 0, 2.6, (0,), 'up', tilt=0.15, vol=(2.2, 2.2, 0.3))
    # DNA rack (front right): the products
    rk = root.add('rack', pos=(5.2, top, -5.6))
    rk.box(-2.4, 0, -1.0, 4.8, 0.6, 2.0, 'bone', None, 'rack')
    rk.box(-2.4, 2.0, 0.6, 4.8, 0.4, 0.4, 'bone', None, 'rail')
    rk.box(-2.4, 0.6, 0.6, 0.4, 1.4, 0.4, 'bone', None, 'rack_post')
    rk.box(2.0, 0.6, 0.6, 0.4, 1.4, 0.4, 'bone', None, 'rack_post')
    for k in range(4):
        rk.item('dna%d' % k, -1.5 + k * 1.0, 0.6, -0.2, 2.4, (3 + k,), 'up', roll=math.pi / 4, vol=(0.7, 2.4, 0.7))
    return root


# ================================================================================================ embryonic machine

def embryonic():
    """Micro-injection workstation: an inverted microscope (stage on a bracket, condenser lamp above, objective
    below) holds the Petri dish; the long bone neck - the injector - reaches over from the right and dips the syringe
    to the dish, as a micromanipulator brings its needle in from the side; the DNA waits in the rack, the embryo
    syringes come out on the tray; the console carries the dial and the status screen."""
    root = Part('base')
    top = plinth(root, 'teal')
    # microscope (back centre): pillar, condenser arm with the lamp over the stage, objective under it
    sx, sz = -0.8, -1.0
    mc = root.add('scope', pos=(sx, top, 3.6))
    mc.box(-1.8, 0, -1.8, 3.6, 0.8, 3.6, 'basalt', {'inlay': 'amber', 'inlay_y': 0}, 'base')
    mc.box(-1.0, 0.8, -1.0, 2.0, 12.8, 2.0, 'bone', None, 'pillar')
    mc.box(-0.8, 12.4, -5.6, 1.6, 1.2, 4.6, 'bone', None, 'condenser_arm')
    mc.box(-1.0, 11.2, -5.6, 2.0, 1.2, 2.0, 'titanium', None, 'condenser')
    mc.box(-0.6, 11.0, -5.2, 1.2, 0.2, 1.2, 'led', {'color': 'white'}, 'lamp')
    mc.box(-0.7, 0.8, -3.0, 1.4, 0.8, 2.0, 'titanium', None, 'nose_arm')
    mc.box(-0.5, 1.6, -4.8, 1.0, 1.0, 1.8, 'titanium', None, 'objective')
    mc.box(-0.9, 3.2, -2.4, 1.8, 0.6, 1.4, 'titanium', None, 'stage_bracket')
    st = mc.add('stage', pos=(0, 3.8, sz - 3.6))
    st.wave('mov', 0, 0.4, 1)
    st.wave('mov', 2, 0.3, 2, 0.25)
    st.box(-2.7, 0, -2.5, 5.4, 0.5, 5.0, 'titanium', None, 'stage')
    st.box(-2.4, 0.5, -2.2, 4.8, 0.1, 4.4, 'graphite', {'panel': False}, 'stage_top')
    st.item('dish', 0, 0.6, 0, 4.4, (1,), 'flat')
    em = st.add('embryo', pos=(0, 0.6, 0))
    em.show_if = 1
    em.anims.append(('scl', 1, lambda p: 1.0 + 0.2 * math.sin(2 * math.pi * p * 2)))
    em.box(-0.4, 0, -0.4, 0.8, 0.8, 0.8, 'ember', None, 'embryo')
    # the neck (right): four vertebrae on clevis joints bending over to the left; the head's clamp holds the syringe
    mast = root.add('mast', pos=(6.0, top, -0.6), rot=(0, math.pi / 2, 0))
    mast.box(-1.5, 0, -1.5, 3.0, 2.0, 3.0, 'basalt', {'inlay': 'amber', 'inlay_y': 1}, 'stand')
    for k in (-1, 1):
        mast.box(0.3 if k > 0 else -0.6, 2.0, -0.3, 0.3, 0.9, 0.6, 'titanium', None, 'cheek')
    segs = [(2.6, -0.08, 0.01), (2.3, -0.30, 0.02), (2.0, -0.40, 0.025), (1.7, -0.42, 0.03)]
    parent, y = mast, 2.6
    bend = 0.0
    for i, (L, rx, nodk) in enumerate(segs):
        sgm = link(parent, 'neck%d' % i, (0, y, 0), (rx, 0, 0), L, 1.5 - 0.15 * i)
        sgm.anims.append(('rot', 0, lambda p, k=nodk: -k * (0.5 - 0.5 * math.cos(2 * math.pi * p))))
        sgm.box(-0.25, L * 0.3, 0.75 - 0.07 * i, 0.5, L * 0.35, 0.4, 'bone', None, 'spine')
        parent, y = sgm, L
        bend += rx
    head = link(parent, 'head', (0, y, 0), (-0.35, 0, 0), 1.0, 0.9, stem=0.5, fork=False)
    bend += -0.35
    head.box(-0.9, 1.0, -1.2, 1.8, 1.3, 2.2, 'bone', None, 'skull')
    head.box(0.5, 1.7, -1.3, 0.4, 0.4, 0.1, 'led', {'color': 'amber'}, 'eye')
    head.box(-0.9, 1.7, -1.3, 0.4, 0.4, 0.1, 'led', {'color': 'amber'}, 'eye')
    head.box(-0.5, 1.2, -1.9, 1.0, 0.8, 0.7, 'titanium', None, 'clamp')
    # the syringe hangs from the clamp, its needle down and to the left whatever the neck's bend (a gimbal holder)
    h1 = head.add('holder', pos=(0, 1.6, -1.55), rot=(-bend, 0, 0))
    h2 = h1.add('holder2', rot=(0, -math.pi / 2, 0))
    h2.item('syringe', 0.35, -1.1 - 1.6 + 0.15, 0, 3.2, (2,), 'up', vol=(0.9, 3.4, 0.9), held=True)
    # DNA rack (back left) and the output tray (front left)
    rk = root.add('rack', pos=(-5.8, top, 2.6))
    rk.box(-1.6, 0, -1.6, 3.2, 0.6, 3.2, 'bone', None, 'rack')
    rk.box(-1.6, 2.4, 1.2, 3.2, 0.4, 0.4, 'bone', None, 'rail')
    rk.box(-1.6, 0.6, 1.2, 0.4, 1.8, 0.4, 'bone', None, 'rack_post')
    rk.box(1.2, 0.6, 1.2, 0.4, 1.8, 0.4, 'bone', None, 'rack_post')
    rk.item('dna', 0, 0.6, -0.2, 3.4, (0,), 'up', roll=math.pi / 4, vol=(1.0, 3.4, 1.0))
    ot = root.add('outtray', pos=(-4.9, top, -5.4))
    ot.box(-2.6, 0, -2.0, 5.2, 0.5, 4.0, 'bone', None, 'tray')
    ot.item('out_a', -1.25, 0.5, 0, 2.4, (3, 5), 'flat')
    ot.item('out_b', 1.25, 0.5, 0, 2.4, (4, 6), 'flat')
    # console (front right): dial on its face, the status screen on top
    cn = root.add('console', pos=(4.8, top, -5.6))
    cn.box(-2.6, 0, -1.8, 5.2, 2.0, 3.6, 'graphite', {'inlay': 'amber', 'inlay_y': 1}, 'console')
    dial = cn.add('dial', pos=(-1.4, 1.1, -1.8))
    dial.wave('rot', 2, 0.8, 1)
    dial.box(-0.6, -0.6, -0.5, 1.2, 1.2, 0.5, 'titanium', None, 'knob')
    dial.box(-0.15, 0.1, -0.6, 0.3, 0.5, 0.1, 'led', {'color': 'amber'}, 'pointer')
    status_screen(cn, 'display', 0.6, 2.0, 0.6, 3.6, 2.6, 1, depth=0.5, tilt=0.45)
    return root


# ================================================================================================ calcification machine

def calcifier():
    """Talon cradle (a bio-printer under glass): the egg turns in a moss cup on a pedestal between three bone
    talons; from the gantry beam on the roof hang the injector arm (the embryo syringe in its clamp) and the
    calcium sprayer; the status screen lies on the front console, low enough to look over."""
    root = Part('base')
    top = plinth(root, 'amber')
    cs = glass_case(root, 'case', 0, top, 1.0, 14, 8.6, 11, tint='#d7fff6', alpha=30, frame='bone', top=False)
    yb = 0.8 + 8.6 + 0.5           # top of the frame
    gb = cs.add('gantry', pos=(0, yb, 0))
    gb.box(-7.0, 0, -1.3, 14.0, 1.2, 1.8, 'bone', None, 'beam')
    for i in range(7):
        gb.box(-5.4 + i * 1.8, 1.2, -0.4, 0.8, 0.9, 0.8, 'bone', None, 'ridge')
    gb.box(-0.8, -0.3, -0.8, 1.6, 0.3, 1.6, 'led', {'color': 'amber'}, 'heat_lamp')
    # pedestal, cradle with three talons, the turning cup
    cr = cs.add('cradle', pos=(0, 0.8, 0))
    cr.box(-2.0, 0, -2.0, 4.0, 1.6, 4.0, 'bone', None, 'pedestal')
    cr.box(-1.7, 1.6, -1.7, 3.4, 0.3, 3.4, 'moss', None, 'nest')
    for i in range(3):
        a = i * TAU / 3 + math.pi / 3
        tp = cr.add('talon%d' % i, pos=(2.7 * math.sin(a), 0, 2.7 * math.cos(a)), rot=(0, a, 0))
        tp.box(-0.5, 0, -0.5, 1.0, 1.8, 1.0, 'bone', None, 't1')
        t2 = tp.add('t2', pos=(0, 1.8, 0), rot=(-0.12, 0, 0))
        t2.box(-0.4, 0, -0.4, 0.8, 1.8, 0.8, 'bone', None, 't2')
        t3 = t2.add('t3', pos=(0, 1.8, 0), rot=(-0.35, 0, 0))
        t3.box(-0.25, 0, -0.25, 0.5, 1.3, 0.5, 'bone', None, 't3')
    cup = cr.add('cup', pos=(0, 1.9, 0))
    cup.spin(1, 1)
    cup.box(-1.1, 0, -1.1, 2.2, 0.4, 2.2, 'titanium', None, 'cup')
    cup.item('egg', 0, 0.4, 0, 4.4, (1, 2), 'up', vol=(2.2, 3.6, 2.2), bsize=5.2)
    seam = cup.add('seam', pos=(0, 0.4, 0))
    seam.show_if = 1
    seam.fx = True
    seam.anims.append(('scl', 0, lambda p: 1.0 + 0.08 * math.sin(2 * math.pi * p * 2)))
    seam.anims.append(('scl', 2, lambda p: 1.0 + 0.08 * math.sin(2 * math.pi * p * 2)))
    seam.box(-1.4, 0, -1.4, 2.8, 0.15, 2.8, 'led', {'color': 'amber'}, 'seam')
    # injector arm (left) and calcium sprayer (right), each on a clevis under the beam
    for side, (ax, name) in enumerate(((-4.2, 'arm_s'), (4.2, 'arm_c'))):
        sgn = 1 if side == 0 else -1
        sh = gb.add(name, pos=(ax, 0, -0.5))
        sh.box(-0.9, -0.5, -0.6, 1.8, 0.5, 1.2, 'titanium', None, 'shoulder')
        for k in (-1, 1):
            sh.box(-0.3, -1.2, 0.3 if k > 0 else -0.6, 0.6, 0.7, 0.3, 'titanium', None, 'cheek')
        up = link(sh, 'upper', (0, -0.9, 0), (0, 0, math.pi + sgn * 0.12), 2.2, 0.9, 'titanium', axis='z')
        up.pulse('rot', 2, sgn * (0.08 if side == 0 else 0.05), 0.1, 0.7, 1, 0.4)
        fo = link(up, 'fore', (0, 2.2, 0), (0, 0, sgn * (0.5 if side == 0 else 0.42)), 1.3, 0.8, 'bone', stem=0.7, fork=False, axis='z')
        fo.pulse('rot', 2, sgn * 0.10, 0.1, 0.7, 1, 0.4)
        if side == 0:
            fo.box(-0.6, 1.3, -0.6, 1.2, 0.6, 1.2, 'titanium', None, 'clamp')
            fo.item('syringe', 0, 1.6, 0, 2.6, (0,), 'up', roll=-3 * math.pi / 4, vol=(0.8, 2.6, 0.8), held=True)
        else:
            fo.box(-0.8, 1.3, -0.8, 1.6, 1.0, 1.6, 'bone', None, 'nozzle')
            fo.box(-0.4, 2.3, -0.4, 0.8, 0.3, 0.8, 'led', {'color': 'white'}, 'tip')
    for i in range(6):
        d = cs.add('dust%d' % i, pos=(1.8 - (i % 3) * 0.4, 6.2, -0.5 + (i // 3) * 1.0))
        d.fx = True
        ph = i / 6.0
        d.anims.append(('mov', 1, lambda p, ph=ph: -1.6 * ((p * 2 + ph) % 1.0)))
        d.anims.append(('mov', 0, lambda p, ph=ph: -0.7 * ((p * 2 + ph) % 1.0)))
        d.anims.append(('vis', 0, lambda p, ph=ph: 1.0 if 0.05 < (p * 2 + ph) % 1.0 < 0.9 else 0.0))
        d.box(-0.2, 0, -0.2, 0.4, 0.4, 0.4, 'led', {'color': 'white'}, 'dust')
    # front console with the status screen lying back
    root.box(-2.9, top, -7.6, 5.8, 0.6, 1.8, 'bone', None, 'console')
    status_screen(root, 'display', 0, top + 0.6, -6.6, 4.6, 2.4, 1, depth=0.5, tilt=0.4, color='amber')
    return root


# ================================================================================================ incubator

def incubator():
    """Rib-cage hatchery: the eggs lie in a moss nest on a tray that rocks on its axle (an egg turner, as in a
    poultry incubator) inside a glass case wrapped in bone ribs and warmed by two lamps; the thermostat tower holds
    the thermometer, the dial and the peat-moss drawer; five egg columns on the front display."""
    root = Part('base')
    top = plinth(root, 'amber')
    cx = -1.8
    W = 9.8
    cs = glass_case(root, 'case', cx, top, 0, W, 8.6, W, tint='#ffe0a8', alpha=30)
    # the egg turner: bearing posts, the axle, the rocking tray (its trunnions turn on the axle)
    for x in (-4.0, 3.6):
        cs.box(x, 0.8, -0.4, 0.4, 1.8, 0.8, 'titanium', None, 'bearing_post')
    cs.box(-3.6, 2.15, -0.3, 7.2, 0.6, 0.6, 'titanium', None, 'axle')
    tray = cs.add('tray', pos=(0, 2.45, 0))
    tray.wave('rot', 0, 0.2, 1)
    for x in (-3.4, 2.8):
        tray.box(x, -0.3, -0.3, 0.6, 0.75, 0.6, 'titanium', None, 'trunnion')
    tray.box(-3.5, 0.45, -3.5, 7.0, 0.6, 7.0, 'bone', None, 'tray')
    tray.box(-3.2, 1.05, -3.2, 6.4, 0.3, 6.4, 'moss', None, 'nest')
    for i, (ex, ez) in enumerate(((0, 0), (-2.2, 0), (2.2, 0), (0, -2.2), (0, 2.2))):
        tray.item('egg%d' % i, ex, 1.35, ez, 4.8, (i,), 'block', bsize=4.8)
    # heat lamps under the top pane
    for i, lx in enumerate((-2.3, 2.3)):
        l = cs.add('lamp%d' % i, pos=(lx, 0.8 + 8.6, 2.6))
        l.box(-0.8, -0.8, -0.8, 1.6, 0.8, 1.6, 'titanium', None, 'lamp_housing')
        l.box(-0.6, -1.1, -0.6, 1.2, 0.3, 1.2, 'ember', None, 'lamp')
    # bone ribs over the case (back, left, right: the front stays open to the eggs), meeting at the crown
    h = 0.8 + 8.6 + 0.5
    R = W / 2
    for k, a in enumerate((math.pi / 2, math.pi, 3 * math.pi / 2)):
        rb = cs.add('rib%d' % k, pos=(0, 0, 0), rot=(0, a, 0))
        rb.box(-0.6, 0, -R - 1.0, 1.2, h + 0.9, 1.0, 'bone', None, 'rib_v')
        kn = rb.add('knuckle', pos=(0, h + 0.45, -R - 0.5), rot=(math.pi / 4, 0, 0))
        kn.box(-0.65, -0.4, -0.4, 1.3, 0.8, 0.8, 'bone', None, 'rib_knuckle')
        rb.box(-0.5, h, -R, 1.0, 0.9, R - 1.7, 'bone', None, 'rib_h')
    cs.box(-1.7, h, -1.7, 3.4, 1.2, 3.4, 'titanium', None, 'crown')
    cs.box(-0.9, h + 1.2, -0.9, 1.8, 0.8, 1.8, 'ember', None, 'crown_lamp')
    # thermostat tower (right): thermometer, dial, the peat-moss drawer
    tw = root.add('tower', pos=(6.3, top, 1.0))
    tw.box(-1.6, 0, -2.6, 3.2, 12.4, 5.2, 'bone', None, 'housing')
    tw.box(-1.3, 1.6, -3.0, 2.6, 10.2, 0.4, 'graphite', {'inlay': 'amber', 'inlay_y': 1}, 'face')
    tw.box(-1.6, 12.4, -2.8, 3.2, 0.8, 5.6, 'titanium', None, 'cap')
    tw.box(-0.5, 5.6, -3.6, 1.0, 5.6, 0.6, 'glass', {'alpha': 70}, 'thermo')
    th = tw.add('mercury', pos=(0, 5.7, 0))
    th.anims.append(('scl', 1, lambda p: 0.55 + 0.3 * (0.5 + 0.5 * math.sin(2 * math.pi * p))))
    th.box(-0.25, 0, -3.45, 0.5, 5.3, 0.3, 'liquid', {'color': 'amber'}, 'merc')
    dial = tw.add('dial', pos=(0, 3.6, -3.0))
    dial.wave('rot', 2, 0.6, 1)
    dial.box(-0.8, -0.8, -0.5, 1.6, 1.6, 0.5, 'titanium', None, 'dial')
    dial.box(-0.15, 0, -0.6, 0.3, 0.7, 0.1, 'led', {'color': 'red'}, 'needle')
    dr = tw.add('drawer', pos=(0, 0, -2.6))
    dr.box(-1.6, 0, -3.2, 3.2, 1.2, 3.2, 'bone', None, 'drawer')
    dr.box(-1.3, 1.2, -2.9, 2.6, 0.2, 2.6, 'moss', None, 'peat_bed')
    dr.item('peat', 0, 1.4, -1.6, 2.4, (5,), 'flat')
    # the front display: five egg columns
    root.box(cx - 3.9, top, -7.4, 7.8, 0.4, 1.4, 'titanium', None, 'display_foot')
    status_screen(root, 'display', cx, top + 0.4, -6.4, 7.6, 2.4, 5, depth=0.5, tilt=0.3, color='amber')
    return root


MODELS = ['extractor', 'sequencer', 'combinator', 'hybridizer', 'synthesizer', 'embryonic', 'calcifier', 'incubator']
