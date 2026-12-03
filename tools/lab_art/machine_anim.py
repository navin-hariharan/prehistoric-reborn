"""The lab machines' animations: which parts move, how, and the model fixes that make them move cleanly.

Read by tools/lab_art/tabula.py, which applies the fixes to the original models, writes the motions into
LabMachineModels.java (played by client.lab.LabMachineRenderer) and renders preview frames with the same maths.

Model space is Tabula's: pixels, y down, the front towards -z. Angles are radians. Times are seconds of work: the
clock only runs while the machine works, easing up to speed when it starts and down when it stops.

Fixes (per original model, also applied to its variants):
  REPIVOT  - a part's rotation point moved to where it really turns (a hinge, an axle, its centre). The part and its
             children are not moved: only the point they turn about.
  REPARENT - a part moved up to one of its ancestors (it stays exactly where it was), so it no longer rides along
             with a parent that turns (the incubator's desk and thermostat were children of the turning egg tray).

Motions: (part, type, axis, amount, period, start, end)
  axis    0 / 1 / 2 = rotate about x / y / z;  3 / 4 / 5 = slide along x / y / z (pixels)
  SPIN    turns forever at `amount` radians per second
  TURN    once per `period`, between `start` and `end` (fractions of the period), turns by `amount`, easing in and out
  PULSE   once per `period`, between `start` and `end`: eases out to `amount`, holds, eases back (0 elsewhere)
  WAVE    a sine of `amount` with that period, `start` as its phase (0..1)
"""
import math

SPIN, TURN, PULSE, WAVE = 0, 1, 2, 3
RX, RY, RZ, TX, TY, TZ = 0, 1, 2, 3, 4, 5
TAU = math.tau

REPIVOT = {
    'dna_extractor': {'lid_body': (0.0, -5.0, 2.0)},                       # the lid's top back edge (its hinge)
    'dna_sequencer': {f'sequencing_chamber_{i}': (3.5, 0.0, 0.0) for i in (1, 2, 3)},   # each chamber's centre
    'dna_synthesizer': {'tapa': (0.0, -2.0, 4.5)},                         # the lid's top back edge
}
REPARENT = {   # part -> the ancestor it is moved to
    'incubator': {'thermostat': 'column3', 'desk': 'column3'},              # off the turning egg tray
}

INCUBATOR_TRAY_SPEED = 0.5

MOTIONS = {
    'dna_extractor': [
        ('specimen_table', SPIN, RY, 1.6, 0, 0, 0),                          # the specimen turns under the glass
        ('lid_body', PULSE, RX, -0.45, 6.0, 0.62, 0.98),                     # every 6 s the lid lifts to load the next one
    ],
    'dna_sequencer': [
        ('sequencing_chamber_1', TURN, RY, 2 * TAU, 4.5, 0.00, 0.40),        # the chambers spin up one after another
        ('sequencing_chamber_2', TURN, RY, -2 * TAU, 4.5, 0.30, 0.70),
        ('sequencing_chamber_3', TURN, RY, 2 * TAU, 4.5, 0.60, 1.00),
    ],
    'dna_combinator': [
        ('screen_attachment_seg1', WAVE, RY, 0.10, 8.0, 0.0, 0),             # the monitor arm swivels slowly
    ],
    'dna_hybridizer': [
        ('screen_attachment_seg1', WAVE, RY, 0.10, 8.0, 0.0, 0),
    ],
    'dna_synthesizer': [
        *[(f'cil{i}', SPIN, RZ, 7.0 + i, 0, 0, 0) for i in (1, 2, 3, 4)],    # the rollers
        ('tapa', PULSE, RX, -0.55, 5.0, 0.55, 0.95),                        # the lid lifts and shuts
        ('tap1', PULSE, TY, -0.8, 1.6, 0.00, 0.45),                         # the stoppers bob on the boiling flasks
        ('tap2', PULSE, TY, -0.8, 1.6, 0.50, 0.95),
    ],
    'embryonic_machine': [
        ('upper_clamp', PULSE, TY, -2.2, 3.2, 0.05, 0.80),                   # the syringe clamp slides up off the dish, then injects
        ('height_dial', PULSE, RZ, 3.0, 3.2, 0.05, 0.80),                    # its dial turns with it
        ('drawing_dial', TURN, RZ, TAU / 4, 3.2, 0.82, 0.98),                # the plunger dial clicks round while injecting
        ('basal_arm_dial', SPIN, RZ, 0.8, 0, 0, 0),
    ],
    'embryo_calcification_machine': [
        ('syringe_arm_base', PULSE, RZ, 0.16, 4.0, 0.10, 0.70),             # the syringe arm leans in to the egg
        ('syringe_arm_control_stick', PULSE, RX, 0.30, 4.0, 0.08, 0.68),    # ... its joystick pushed forward
        ('egg_holder_arm_base', PULSE, RZ, -0.07, 4.0, 0.00, 0.80),         # the egg arm lifts the egg to meet it
        ('egg_cup_arm_control_stick', PULSE, RX, 0.22, 4.0, 0.00, 0.78),
    ],
    'incubator': [
        ('egg_holder1', SPIN, RY, INCUBATOR_TRAY_SPEED, 0, 0, 0),            # the egg tray turns slowly
        ('egg_holder1_2', SPIN, RY, INCUBATOR_TRAY_SPEED, 0, 0, 0),
        ('vent', WAVE, RY, 0.12, 1.3, 0.0, 0),                               # the vent's flap flutters in the warm air
    ],
}


def ease(x):
    x = min(1.0, max(0.0, x))
    return x * x * x * (x * (6 * x - 15) + 10)


def pulse(f):
    """0 -> 1 (first 30 %), hold, 1 -> 0 (last 30 %)."""
    if f < 0.3: return ease(f / 0.3)
    if f > 0.7: return ease((1 - f) / 0.3)
    return 1.0


def settle(v, w):
    """Turning parts come to rest square-on: as the machine winds down (w -> 0) the angle is drawn to the nearest
    quarter turn (every turning part looks the same every quarter turn), smoothly."""
    q = math.pi / 2
    n = math.floor(v / q)
    f = v / q - n
    k = 1.0 + 16.0 * (1.0 - w)
    g = f ** k / (f ** k + (1.0 - f) ** k) if 0.0 < f < 1.0 else f
    return (n + g) * q


def value(motion, t, w):
    """A motion's angle or offset at work time t, with w (0..1) how far the machine is up to speed."""
    _, kind, axis, amount, period, a, b = motion
    if kind == SPIN:
        return settle(amount * t, w) if axis < 3 else amount * t
    if kind == WAVE:
        return amount * w * math.sin(TAU * (t / period + a))
    cycles = math.floor(t / period)
    f = t / period - cycles
    if kind == TURN:
        v = amount * (cycles + ease((f - a) / (b - a)))
        return settle(v, w) if axis < 3 else v
    if a <= f <= b:
        return amount * w * pulse((f - a) / (b - a))
    return 0.0


def base(model):
    """The original model whose motions and fixes a variant shares."""
    for b in ('embryonic_machine', 'embryo_calcification_machine'):
        if model.startswith(b): return b
    return model


# ------------------------------------------------------------------------------------------------- the model fixes

def _rot(p, r):
    """Minecraft's (and Tabula's) part rotation: x first, then y, then z (rotationZYX)."""
    x, y, z = p
    ax, ay, az = r
    c, s = math.cos(ax), math.sin(ax)
    y, z = y * c - z * s, y * s + z * c
    c, s = math.cos(ay), math.sin(ay)
    x, z = x * c + z * s, -x * s + z * c
    c, s = math.cos(az), math.sin(az)
    x, y = x * c - y * s, x * s + y * c
    return x, y, z


def apply_fixes(model_name, cubes):
    b = base(model_name)
    # reparent first (by original name), then repivot (by generated part name)
    for child_name, target in REPARENT.get(b, {}).items():
        def find(nodes, chain):
            for i, c in enumerate(nodes):
                if c['name'] == child_name:
                    return nodes, i, chain
                hit = find(c.get('children', []), chain + [c])
                if hit: return hit
            return None
        hit = find(cubes, [])
        if hit is None:
            raise ValueError(f'{model_name}: no {child_name} to reparent')
        nodes, i, chain = hit
        names_up = [c['name'] for c in chain]
        if target not in names_up:
            raise ValueError(f'{model_name}: {target} is not an ancestor of {child_name}')
        k = len(names_up) - 1 - names_up[::-1].index(target)
        c = nodes.pop(i)
        pos = list(c['position'])
        for anc in reversed(chain[k + 1:]):           # the parts between: add their offsets (they must not be rotated)
            if any(abs(a) > 1e-6 for a in anc['rotation']):
                raise ValueError('reparenting out of a rotated part is not supported: ' + anc['name'])
            pos = [pos[j] + anc['position'][j] for j in range(3)]
        c['position'] = pos
        chain[k]['children'].append(c)
    pivots = REPIVOT.get(b, {})
    if pivots:
        for c, pname, _ in named(cubes):
            if pname in pivots:
                lx, ly, lz = pivots[pname]
                r = tuple(math.radians(a) for a in c['rotation'])
                d = _rot((lx, ly, lz), r)
                c['position'] = [c['position'][0] + d[0], c['position'][1] + d[1], c['position'][2] + d[2]]
                c['offset'] = [c['offset'][0] - lx, c['offset'][1] - ly, c['offset'][2] - lz]
                for ch in c.get('children', []):
                    ch['position'] = [ch['position'][0] - lx, ch['position'][1] - ly, ch['position'][2] - lz]
    return cubes


def part_name(c):
    return ''.join(ch if ch.isalnum() else '_' for ch in c['name'].lower()).strip('_') or 'part'


def named(cubes):
    """(cube, generated part name, path) for every cube, in the generated code's order (names made unique)."""
    used = set()
    out = []

    def walk(c, path):
        base_name = part_name(c)
        pname, k = base_name, 2
        while pname in used:
            pname, k = f'{base_name}_{k}', k + 1
        used.add(pname)
        out.append((c, pname, path + [pname]))
        for ch in c.get('children', []):
            walk(ch, path + [pname])

    for c in cubes:
        walk(c, [])
    return out


def pose(model_name, t, w):
    """{part name: (dx, dy, dz, rx, ry, rz)} added to the parts' rest poses at work time t."""
    out = {}
    for m in MOTIONS.get(base(model_name), []):
        d = list(out.get(m[0], (0.0,) * 6))
        v = value(m, t, w)
        axis = m[2]
        if axis < 3: d[3 + axis] += v
        else: d[axis - 3] += v
        out[m[0]] = tuple(d)
    return out
