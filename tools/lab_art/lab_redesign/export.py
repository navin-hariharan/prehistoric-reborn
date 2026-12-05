"""Exports the lab machines (v2: the cube DSL in source/, see DESIGN.md) to the mod.

    python3 tools/lab_art/lab_redesign/export.py

writes
  versions/1.21.1/common/src/main/java/com/prehistoricreborn/client/lab/LabMachineModels.java   the 12 models as data for client/lab/LabModel
  versions/1.21.1/common/src/main/java/com/prehistoricreborn/lab/LabMachineShapes.java          each machine's outline (its models' envelope)
  shared/resources/assets/prehistoricreborn/textures/block/lab/<model>.png / <model>_glow.png

Geometry, pivots, rotations (Minecraft order Rz*Ry*Rx), the box-UV packing, every motion, the item anchors (where each
slot's real item is drawn), the status screens and the parts shown only while a slot holds something are taken from
the DSL as they are: the converter walks each source/machines.py model, numbers its parts depth-first and writes one part / box /
motion call per DSL element. Motions become data the renderer plays (LabModel.curve):
  SPIN   (revs, phase)                         TAU * (revs * p + phase)                    Part.spin
  SINE   (offset, amp, cycles, phase)          offset + amp * sin(TAU * (cycles * p + phase))   Part.wave + the custom sine lambdas
  PULSE  (amp, start, end, cycles, hold)       Part.pulse (smoothstep up, hold, down)
  SWEEP  (amp, start, end, cycles)             Part.sweep (smoothstep up, hold, snap back at the wrap)
  SAW    (amp, cycles, phase)                  amp * frac(cycles * p + phase)            the rising bubbles / falling dust
  WINDOW (cycles, phase, lo, hi, strict)       visible while frac(cycles * p + phase) is in [lo, hi] (wraps if lo > hi;
                                               strict: the open interval)
  CONST  (value)
on the channels ROT (radians), MOV (px), SCL (a factor on the part's xScale / yScale / zScale) and VIS. The custom
lambdas of machines.py / kit.py are identified by fitting these forms and every motion is checked against the DSL at
4000 phases (max error printed; the export fails above 1e-9).

Textures: the DSL's own atlas (paint.build_atlas at 128 x 128). (The user's original package - its sources and
textures - stays in reference/ for history; the v2 designs differ from it, so the exporter no longer compares.) The glow
layer is converted for the mod's emissive pass (RenderType.eyes, drawn additively over the lit skin) so that skin + glow
gives what the package's shader gives (render.shade: lit * (1 - k) + glow * (0.92 k + 0.06), k = max(glow) / 140):
the skin's colour is scaled by (1 - k) where it glows, the glow by (0.92 k + 0.06) and, on see-through texels, by the
texel's alpha (the package blends the glowing colour with the texel's alpha).
"""
import math
import os
import sys

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, 'source'))
import machines  # noqa: E402
import paint  # noqa: E402
from dsl import Model, LOOP  # noqa: E402

ROOT = os.path.abspath(os.path.join(HERE, '..', '..', '..'))
ASSETS = os.path.join(ROOT, 'shared/resources/assets/prehistoricreborn')
TEX_OUT = os.path.join(ASSETS, 'textures/block/lab')
JAVA_OUT = os.path.join(ROOT, 'versions/1.21.1/common/src/main/java/com/prehistoricreborn/client/lab/LabMachineModels.java')
SHAPES_OUT = os.path.join(ROOT, 'versions/1.21.1/common/src/main/java/com/prehistoricreborn/lab/LabMachineShapes.java')
REF_TEX = os.path.join(HERE, 'reference', 'textures')

# DSL model -> (the mod's model name, Java method, machine kind, what it is)
VARIANTS = [
    ('extractor', 'dna_extractor', 'dnaExtractor', 'DNA_EXTRACTOR', 'DNA Extractor - amber specimen drill'),
    ('sequencer', 'dna_sequencer', 'dnaSequencer', 'DNA_SEQUENCER', 'DNA Sequencer - triple-helix scanning array'),
    ('combinator', 'dna_combinator', 'dnaCombinator', 'DNA_COMBINATOR_HYBRIDIZER', 'DNA Combinator - twin-tank fusion core'),
    ('hybridizer', 'dna_hybridizer', 'dnaHybridizer', 'DNA_COMBINATOR_HYBRIDIZER', 'DNA Hybridizer - gimbal fusion core'),
    ('synthesizer', 'dna_synthesizer', 'dnaSynthesizer', 'DNA_SYNTHESIZER', 'DNA Synthesizer - nucleotide brewing vat'),
    ('embryonic', 'embryonic_machine', 'embryonicMachine', 'EMBRYONIC_MACHINE', 'Embryonic Machine - long-neck micro-injector'),
    ('calcifier', 'embryo_calcification_machine', 'embryoCalcificationMachine', 'EMBRYO_CALCIFICATION_MACHINE',
     'Calcification Machine - talon cradle'),
    ('incubator', 'incubator', 'incubator', 'INCUBATOR', 'Incubator - rib-cage hatchery with an egg turner'),
]
KINDS = ['DNA_EXTRACTOR', 'DNA_SEQUENCER', 'DNA_COMBINATOR_HYBRIDIZER', 'DNA_SYNTHESIZER', 'EMBRYONIC_MACHINE',
         'EMBRYO_CALCIFICATION_MACHINE', 'INCUBATOR']
ATLAS = 128
ITEM_PHASE = 0.25           # the inventory shows the machines in this pose
SOLID, TRANSLUCENT, GLASS, GLOW = 0, 1, 2, 4
ROT, MOV, SCL, VIS = 0, 1, 2, 3
SPIN, SINE, PULSE, SWEEP, SAW, WINDOW, CONST = range(7)
CURVE_NAMES = ['SPIN', 'SINE', 'PULSE', 'SWEEP', 'SAW', 'WINDOW', 'CONST']
KIND_NAMES = ['ROT', 'MOV', 'SCL', 'VIS']
KIND_OF = {'rot': ROT, 'mov': MOV, 'scl': SCL, 'vis': VIS}
TAU = math.tau


# --------------------------------------------------------------------------------------------- curves

def frac(x):
    return x - math.floor(x)


def smooth(x):
    return x * x * (3 - 2 * x)


def curve_value(curve, P, p):
    """the value of a curve at loop phase p in [0, 1) - exactly what LabModel.curve computes"""
    if curve == SPIN:
        return TAU * (P[0] * p + P[1])
    if curve == SINE:
        return P[0] + P[1] * math.sin(TAU * (P[2] * p + P[3]))
    if curve == PULSE:
        a, s, e, c, h = P
        q = frac(p * c)
        if q <= s or q >= e:
            return 0.0
        u = (q - s) / (e - s)
        up = (1 - h) / 2
        x = u / up if u < up else 1.0 if u < up + h else (1 - u) / up
        return a * smooth(x)
    if curve == SWEEP:
        a, s, e, c = P[:4]
        q = frac(p * c)
        if q <= s:
            return 0.0
        if q >= e:
            return a
        return a * smooth((q - s) / (e - s))
    if curve == SAW:
        return P[0] * frac(P[1] * p + P[2])
    if curve == WINDOW:
        q = frac(P[0] * p + P[1])
        lo, hi = P[2], P[3]
        if len(P) > 4 and P[4] > 0.5:          # strict: the open window
            inside = (lo < q < hi) if lo <= hi else (q > lo or q < hi)
        else:
            inside = (lo <= q <= hi) if lo <= hi else (q >= lo or q <= hi)
        return 1.0 if inside else 0.0
    return P[0]


def _edges(fn, n=4000):
    """phases in [0, 1) where a 0/1 function switches (found by bisection), with the value after each switch"""
    ps = [i / n for i in range(n + 1)]
    vs = [fn(p) >= 0.5 for p in ps]
    out = []
    for i in range(n):
        if vs[i] != vs[i + 1]:
            a, b = ps[i], ps[i + 1]
            for _ in range(60):
                m = (a + b) / 2
                if (fn(m) >= 0.5) == vs[i]:
                    a = m
                else:
                    b = m
            out.append((b, vs[i + 1]))
    return out


def fit(kind, fn):
    """-> (curve, params) reproducing the DSL motion fn (in the DSL's own screen convention)"""
    q = getattr(fn, '__qualname__', '')
    d = fn.__defaults__ or ()
    if q.startswith('Part.spin.'):
        return SPIN, [d[0], d[1]]
    if q.startswith('Part.wave.'):
        return SINE, [0.0, d[0], d[1], d[2]]
    if q.startswith('Part.pulse.'):
        return PULSE, list(d[:5])
    if q.startswith('Part.sweep.'):
        return SWEEP, list(d[:4])
    if q.startswith('Part.blink.'):
        return WINDOW, [d[2], 0.0, d[0], d[1], 0.0]
    # a custom lambda: identify its form
    ps = np.linspace(0, 1, 4001)[:-1] + 1.234e-4
    v = np.array([fn(p) for p in ps], float)
    if kind == 'vis':
        # a window frac(c p + ph) in (lo, hi): the DSL's own constants (the lambda's ph default, its literals), tried
        # strict and inclusive at the package's frame phases and dense samples; the edges found by bisection otherwise
        tests = [i / 80 for i in range(80)] + [i / 160 for i in range(160)] + list(ps)
        ph = d[0] if d else 0.0
        consts = [x for x in fn.__code__.co_consts if isinstance(x, float) and 0.0 < x < 1.0]
        ints = sorted({x for x in fn.__code__.co_consts if isinstance(x, int) and not isinstance(x, bool) and x >= 1} | {1})
        for c in ints:
            for lo in consts:
                for hi in consts:
                    for strict in (1.0, 0.0):
                        P = [c, ph, lo, hi, strict]
                        if all(curve_value(WINDOW, P, p) == float(fn(p) >= 0.5) for p in tests):
                            return WINDOW, P
        e = _edges(fn)
        rises = [p for p, up in e if up]
        falls = [p for p, up in e if not up]
        c = len(rises)
        if c == 0:
            return CONST, [1.0 if v[0] >= 0.5 else 0.0]
        return WINDOW, [c, 0.0, frac(c * rises[0]), frac(c * falls[0]), 0.0]
    if np.ptp(v) < 1e-12:
        return CONST, [float(v[0])]
    for c in (1, 2, 3, 4):
        A = np.stack([np.ones_like(ps), np.sin(TAU * c * ps), np.cos(TAU * c * ps)], 1)
        sol, *_ = np.linalg.lstsq(A, v, rcond=None)
        if np.abs(A @ sol - v).max() < 1e-9:
            off, a, b = sol
            return SINE, [off, math.hypot(a, b), c, math.atan2(b, a) / TAU]
    for p0 in (0.3141, 0.0713, 0.5577, 0.8123):
        slope = (fn(p0 + 1e-3) - fn(p0 - 1e-3)) / 2e-3       # exact on a straight stretch of the saw
        for c in (1, 2, 3, 4):
            amp = slope / c
            if abs(amp) < 1e-9:
                break
            ph = frac(fn(p0) / amp - c * p0)
            if min(ph, 1.0 - ph) < 1e-9:
                ph = 0.0                    # (float noise: the saw starts at the loop's start)
            near_wrap = [min(frac(c * p + ph), 1 - frac(c * p + ph)) < 1e-6 for p in ps]
            if all(w or abs(curve_value(SAW, [amp, c, ph], p) - fn(p)) < 1e-9 for p, w in zip(ps, near_wrap)):
                return SAW, [amp, c, ph]
    raise SystemExit('cannot identify the motion %s' % q)


def fold_sign(kind, axis, curve, P):
    """Part.pose() mirrors screen-convention rotations about y / z and moves along x: fold that into the params"""
    s = -1.0 if (kind == 'rot' and axis != 0) or (kind == 'mov' and axis == 0) else 1.0
    if s > 0 or curve == WINDOW:
        return P
    P = list(P)
    if curve == SPIN:
        P[0], P[1] = -P[0], -P[1]
    elif curve == SINE:
        P[0], P[1] = -P[0], -P[1]
    else:
        P[0] = -P[0]
    return P


# --------------------------------------------------------------------------------------------- export

def mat_pass(mat):
    return GLASS if mat == 'glass' else TRANSLUCENT if mat in ('amber', 'liquid') else SOLID


def ceil_dims(size):
    return tuple(int(math.ceil(x - 1e-6)) for x in size)


def convert_textures(at):
    col = at.color.astype(float)
    glow = at.glow.astype(float)
    k = np.clip(glow.max(-1, keepdims=True) / 140.0, 0, 1)
    skin = col.copy()
    skin[..., :3] = col[..., :3] * (1 - k)
    g = glow * (0.92 * k + 0.06) * (col[..., 3:4] / 255.0)
    g8 = np.clip(np.round(g), 0, 255).astype(np.uint8)
    a = (g8.max(-1) > 0).astype(np.uint8) * 255
    return (Image.fromarray(np.clip(np.round(skin), 0, 255).astype(np.uint8), 'RGBA'),
            Image.fromarray(np.dstack([g8 * (a[..., None] > 0), a]).astype(np.uint8), 'RGBA'), g8)


def jf(x):
    s = str(np.float32(x))
    if s in ('-0.0', '0.0'):
        return '0F'
    if s.endswith('.0'):
        s = s[:-2]
    return s + 'F'


def jd(x):
    """a double literal that Java reads back as exactly the same double"""
    x = float(x)
    if x == int(x) and abs(x) < 1e15:
        return str(int(x))
    return repr(x)


def build(variant):
    root = getattr(machines, variant)()
    model = Model(variant, root)
    at = paint.build_atlas(model, ATLAS)
    return model, at


POSES = {'up': 0, 'flat': 1, 'block': 2}


def export_variant(variant, name, method, desc, at, model):
    parts = list(model.parts())
    index = {id(p): i for i, p in enumerate(parts)}
    lines = []
    nb = na = 0
    worst = 0.0
    lines.append(f'    /** {desc} ({len(parts)} parts, {sum(len(p.boxes) for p in parts)} boxes). */')
    lines.append(f'    public static LabModel {method}() {{')
    lines.append(f'        LabModel.Builder m = new LabModel.Builder("{name}", {ATLAS}, {ATLAS});')
    for i, p in enumerate(parts):
        assert np.allclose(p.scale, 1.0), 'static part scale is not supported'
        par = -1 if p.parent is None else index[id(p.parent)]
        lines.append(f'        m.part({par}, "{p.name}", {jf(p.pos[0])}, {jf(p.pos[1])}, {jf(p.pos[2])}, '
                     f'{jf(p.rot[0])}, {jf(p.rot[1])}, {jf(p.rot[2])});   // {i}')
        for b in p.boxes:
            assert b.infl == 0
            ps = mat_pass(b.mat)
            dx, dy, dz = ceil_dims(b.size)
            u, v = b.uv
            region = at.glow[v:v + dy + dz, u:u + 2 * (dx + dz)]
            flag = ps | (GLOW if ps != GLASS and region.any() else 0)
            pname = ['SOLID', 'TRANSLUCENT', 'GLASS'][ps] + (' | GLOW' if flag & GLOW else '')
            lines.append(f'        m.box({i}, {jf(b.lo[0])}, {jf(b.lo[1])}, {jf(b.lo[2])}, {jf(b.size[0])}, {jf(b.size[1])}, '
                         f'{jf(b.size[2])}, {u}, {v}, {pname});   // {b.name} ({b.mat})')
            nb += 1
        for a in p.anchors:
            x, y, z = a.pos
            slots = ', '.join(str(k) for k in a.slots)
            lines.append(f'        m.item({i}, "{a.name}", {jf(-x)}, {jf(y)}, {jf(z)}, {jf(-a.ry)}, {jf(a.tilt)}, {jf(-a.roll)}, '
                         f'{jf(a.size)}, {jf(a.bsize)}, {POSES[a.pose]}, {slots});')
        for sc in p.screens:
            lines.append(f'        m.screen({i}, {jf(-sc.x0)}, {jf(sc.y0)}, {jf(sc.z)}, {jf(sc.w)}, {jf(sc.h)}, {sc.lanes});')
        if p.show_if is not None:
            lines.append(f'        m.showIf({i}, {p.show_if});')
        for kind, axis, fn in p.anims:
            curve, P = fit(kind, fn)
            # check the identified curve against the DSL motion
            for k in range(4000):
                ph = (k + 0.5) / 4000
                a, b = curve_value(curve, P, ph), fn(ph)
                if kind == 'vis':
                    a, b = float(a >= 0.5), float(b >= 0.5)
                worst = max(worst, abs(a - b))
            if worst > 1e-9:
                raise SystemExit(f'{variant}: motion of {p.name} differs from the DSL by {worst}')
            P = fold_sign(kind, axis, curve, P)
            if curve == CONST and kind != 'vis' and P[0] == (1.0 if kind == 'scl' else 0.0):
                continue                    # a motion that does nothing (the embryonic syringe's)
            args = ', '.join(jd(x) for x in (list(P) + [0.0] * 5)[:5])
            lines.append(f'        m.anim({i}, {KIND_NAMES[KIND_OF[kind]]}, {axis}, {CURVE_NAMES[curve]}, {args});')
            na += 1
    lines.append('        return m.build();')
    lines.append('    }')
    lines.append('')
    return lines, nb, na, worst


def world_corners(model, p):
    pts = []
    for b, M, T, S in model.world_boxes(p):
        lo, hi = b.lo, b.lo + b.size
        c = np.array([[x, y, z] for x in (lo[0], hi[0]) for y in (lo[1], hi[1]) for z in (lo[2], hi[2])])
        pts.append(T + (c * S) @ M.T)
    return np.concatenate(pts)


def main():
    os.makedirs(TEX_OUT, exist_ok=True)
    body = []
    fits = {}
    env = {}
    for variant, name, method, kind, desc in VARIANTS:
        model, at = build(variant)
        skin, glow, _ = convert_textures(at)
        skin.save(os.path.join(TEX_OUT, name + '.png'), optimize=True)
        glow.save(os.path.join(TEX_OUT, name + '_glow.png'), optimize=True)
        lines, nb, na, worst = export_variant(variant, name, method, desc, at, model)
        body += lines
        # size in the inventory: the item still's bounds
        pts = world_corners(model, ITEM_PHASE)
        w = max(np.ptp(pts[:, 0]), np.ptp(pts[:, 2])) / 16.0
        h = np.ptp(pts[:, 1]) / 16.0
        fits[name] = (min(1.0, 1.05 / max(w, h)), w, h)
        # the outline: every phase of the loop
        e = env.setdefault(kind, [0.0, 0.0])
        for k in range(80):
            pts = world_corners(model, k / 80)
            e[0] = max(e[0], np.abs(pts[:, 0]).max(), np.abs(pts[:, 2]).max())
            e[1] = max(e[1], pts[:, 1].max())
        print(f'{variant:16s} -> {name:40s} {nb:4d} boxes {na:3d} motions  max motion error {worst:.1e}  '
              f'{w:.2f} x {h:.2f} blocks')
    write_java(body, fits)
    write_shapes(env)
    write_block_models()
    print('wrote', os.path.relpath(JAVA_OUT, ROOT), 'and', os.path.relpath(SHAPES_OUT, ROOT))


def write_java(body, fits):
    out = ['package com.prehistoricreborn.client.lab;', '',
           'import static com.prehistoricreborn.client.lab.LabModel.*;', '',
           '/**',
           ' * GENERATED by tools/lab_art/lab_redesign/export.py from the lab machines\' cube DSL',
           ' * (tools/lab_art/lab_redesign/source/machines.py; design notes: tools/lab_art/lab_redesign/DESIGN.md) - do not edit.',
           ' *',
           ' * <p>One method per model. Coordinates are Minecraft\'s, in pixels, with y up and the machine\'s front towards -z;',
           ' * part rotations apply in Minecraft\'s order (z, y, x). Boxes carry their texture offset in the model\'s 128 x 128',
           ' * box-UV atlas (textures/block/lab/&lt;model&gt;.png, glow: &lt;model&gt;_glow.png) and their pass (SOLID, TRANSLUCENT,',
           ' * GLASS, + GLOW if part of it glows). The motions (LabModel.curve) are functions of the loop phase (one loop = LOOP',
           ' * seconds of work). item(): where a slot\'s real item is drawn; screen(): the live status display; showIf(): a part',
           ' * shown only while a slot holds something.',
           ' */',
           'public final class LabMachineModels {',
           '    /** Seconds per animation loop: every motion tiles it. */',
           f'    public static final float LOOP = {jf(LOOP)};',
           '    /** The loop phase the machines show in the inventory. */',
           f'    public static final float ITEM_PHASE = {jf(ITEM_PHASE)};',
           '']
    out.append('    /** Inventory size factor of each model: shrunk to fit a slot (1.05 / its largest size in blocks). */')
    out.append('    public static final java.util.Map<String, Float> FIT = java.util.Map.ofEntries(')
    items = list(fits.items())
    for i, (name, (f, w, h)) in enumerate(items):
        out.append(f'            java.util.Map.entry("{name}", {f:.3f}F){"," if i < len(items) - 1 else ""}   // {w:.2f} x {h:.2f} blocks')
    out.append('    );')
    out.append('')
    out += body
    out.append('    private LabMachineModels() {}')
    out.append('}')
    with open(JAVA_OUT, 'w') as f:
        f.write('\n'.join(out) + '\n')


MACHINES = ['dna_extractor', 'dna_sequencer', 'dna_combinator_hybridizer', 'dna_synthesizer', 'embryonic_machine',
            'embryo_calcification_machine', 'incubator']
ITEM_MODEL = {'dna_combinator_hybridizer': 'dna_hybridizer'}


def write_block_models():
    """the machines' block states, block models (only the particle texture: the renderer draws the machine) and item
    models (drawn by the same renderer, builtin/entity). The inventory view turns the machine so that its front shows
    on the left and its left side on the right, as in the package's stills."""
    import json
    for name in MACHINES:
        files = {
            f'models/block/lab/{name}.json': {'textures': {'particle': f'prehistoricreborn:block/lab/{ITEM_MODEL.get(name, name)}'}},
            f'blockstates/{name}.json': {'variants': {'': {'model': f'prehistoricreborn:block/lab/{name}'}}},
            f'models/item/{name}.json': {'parent': 'minecraft:builtin/entity', 'gui_light': 'side', 'display': {
                'gui': {'rotation': [30, 315, 0], 'translation': [0, 0, 0], 'scale': [0.625, 0.625, 0.625]},
                'ground': {'rotation': [0, 0, 0], 'translation': [0, 3, 0], 'scale': [0.25, 0.25, 0.25]},
                'fixed': {'rotation': [0, 0, 0], 'translation': [0, 0, 0], 'scale': [0.5, 0.5, 0.5]},
                'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.375, 0.375, 0.375]},
                'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 0, 0], 'scale': [0.4, 0.4, 0.4]},
                'firstperson_lefthand': {'rotation': [0, 225, 0], 'translation': [0, 0, 0], 'scale': [0.4, 0.4, 0.4]}}},
        }
        for rel, data in files.items():
            path = os.path.join(ASSETS, rel)
            os.makedirs(os.path.dirname(path), exist_ok=True)
            with open(path, 'w') as f:
                json.dump(data, f, indent=2)
                f.write('\n')


def write_shapes(env):
    out = ['package com.prehistoricreborn.lab;', '',
           'import net.minecraft.world.level.block.Block;',
           'import net.minecraft.world.phys.shapes.VoxelShape;', '',
           '/**',
           ' * GENERATED by tools/lab_art/lab_redesign/export.py - do not edit. Each machine\'s outline and collision box:',
           ' * the envelope of its models over the whole animation loop, square (so it holds whichever way the machine',
           ' * faces), at most one block wide and 1.5 blocks tall.',
           ' */',
           'public final class LabMachineShapes {', '']
    for k in KINDS:
        half, top = env[k]
        e = min(8.0, math.ceil(half * 2 - 1e-6) / 2)
        h = min(24.0, math.ceil(top - 1e-6))
        out.append(f'    /** {k}: {2 * half / 16:.2f} blocks wide, {top / 16:.2f} tall. */')
        out.append(f'    private static final VoxelShape {k} = Block.box({8 - e:.1f}D, 0.0D, {8 - e:.1f}D, {8 + e:.1f}D, {h:.1f}D, {8 + e:.1f}D);')
    out += ['', '    public static VoxelShape of(MachineKind kind) {', '        return switch (kind) {']
    for k in KINDS:
        out.append(f'            case {k} -> {k};')
    out += ['        };', '    }']
    out.append('')
    out.append('    private LabMachineShapes() {}')
    out.append('}')
    with open(SHAPES_OUT, 'w') as f:
        f.write('\n'.join(out) + '\n')


if __name__ == '__main__':
    main()
