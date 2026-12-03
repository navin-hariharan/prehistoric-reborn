"""Dinopark's machine models with new textures.

The seven machines keep Dinopark's shapes exactly: its Tabula models (tools/lab_art/dinopark_models/<machine>.tbl)
are turned into Java model code (src/main/java/com/prehistoricreborn/client/lab/LabMachineModels.java, the same kind
of model the mod's animals use, so Tabula's free rotations survive), drawn in the world and in the inventory by
client.lab.LabMachineRenderer.

Only the textures are new: each cube's faces are painted from scratch in the lab's brass / copper / iron / oak /
glass style, at the UV places of Dinopark's layout. What a cube is made of comes from its name ("Screen", "Glass",
"Keyboard", "Syringe"...), otherwise from the colour family of the original texture at that place (white -> brass,
grey -> iron, blue -> oak, orange -> copper, see-through -> glass). No pixel of the original is copied.

usage: python tools/lab_art/tabula.py            (writes the Java, the textures and models/block/lab/<machine>.json)
       python tools/lab_art/tabula.py --preview out.png
"""
import colorsys
import json
import math
import os
import random
import sys
import zipfile

from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from pixel import BRASS, COPPER, IRON, OAK, PARCH  # noqa: E402
import machine_anim as A  # noqa: E402

ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
SRC = os.path.join(HERE, 'dinopark_models')
ASSETS = os.path.join(ROOT, 'src/main/resources/assets/prehistoricreborn')
TEX_OUT = os.path.join(ASSETS, 'textures/block/lab')
JAVA_OUT = os.path.join(ROOT, 'src/main/java/com/prehistoricreborn/client/lab/LabMachineModels.java')

MACHINES = ['dna_extractor', 'dna_sequencer', 'dna_combinator_hybridizer', 'dna_synthesizer', 'embryonic_machine',
            'embryo_calcification_machine', 'incubator']
# every Dinopark model, with the original texture its colours are read from; variants show what the machine holds
MODELS = {
    'dna_extractor': 'dna_extractor', 'dna_sequencer': 'dna_sequencer',
    'dna_combinator': 'dna_combinator', 'dna_hybridizer': 'dna_hybridizer',
    'dna_synthesizer': 'dna_synthesizer',
    'embryonic_machine': 'embryonic_machine', 'embryonic_machine_petri_dish': 'embryonic_machine',
    'embryonic_machine_test_tubes': 'embryonic_machine', 'embryonic_machine_petri_dish_test_tubes': 'embryonic_machine',
    'embryo_calcification_machine': 'embryo_calcification_machine', 'embryo_calcification_machine_egg': 'embryo_calcification_machine',
    'incubator': 'incubator',
}
# the model a machine's block (particles) and item show
ITEM_MODEL = {'dna_combinator_hybridizer': 'dna_hybridizer'}

IVORY = [(150, 140, 112), (196, 186, 156), (226, 218, 192), (244, 238, 218)]
STEEL = [(110, 116, 124), (150, 156, 166), (190, 196, 204), (230, 234, 240)]
EGG = [(170, 156, 124), (206, 192, 160), (232, 222, 196), (246, 240, 224)]


def load(name):
    with zipfile.ZipFile(os.path.join(SRC, name + '.tbl')) as z:
        model = json.loads(z.read('model.json'))
    cubes = []
    for g in model.get('cubeGroups', []):
        cubes += g.get('cubes', [])
    cubes += model.get('cubes', [])
    return model, A.apply_fixes(name, cubes)


def walk(cubes):
    for c in cubes:
        yield c
        yield from walk(c.get('children', []))


# ================================================================================================ materials

NAME_RULES = [   # (words in the cube name, material) - first match wins
    (('needle',), 'steel'),
    (('rack', 'petri dish'), 'glass'),
    (('glass', 'tube', 'tub', 'chamber', 'barrel', 'case', 'dome', 'cil'), 'glass'),
    (('arm', 'holder', 'dial', 'knob', 'clamp', 'slider', 'deco'), 'brass'),
    (('syringe',), 'glass'),
    (('screen', 'pantalla', 'monitor', 'display'), 'display'),
    (('keyboard', 'keys'), 'keys'),
    (('egg',), 'egg'),
    (('drive', 'hard'), 'iron'),
    (('mouse',), 'oak'),
]


def colour_class(pixels):
    """The material a patch of Dinopark's texture was painted as (by colour family only)."""
    n = len(pixels)
    if not n:
        return 'iron'
    if sum(1 for p in pixels if p[3] < 160) > n * 0.4:
        return 'glass'
    votes = {}
    for r, g, b, a in pixels:
        if a < 16:
            continue
        h, l, s = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
        if s > 0.35 and 0.5 < h < 0.72:
            k = 'oak'                     # blue body -> oak cabinet
        elif s > 0.35 and (h < 0.11 or h > 0.92):
            k = 'copper'                  # orange / red -> copper
        elif s > 0.35 and 0.11 <= h < 0.2:
            k = 'brass'
        elif s > 0.35 and 0.2 <= h <= 0.5:
            k = 'display'                 # green / cyan screens
        elif l > 0.62:
            k = 'brass'                   # white / light grey casing -> brass
        elif l > 0.3:
            k = 'iron'
        else:
            k = 'dark'
        votes[k] = votes.get(k, 0) + 1
    return max(votes, key=votes.get) if votes else 'iron'


def faces(c):
    """Box UV faces of a cube: name -> (u, v, w, h)."""
    u, v = c['txOffset']
    dx, dy, dz = (int(round(x)) for x in c['dimensions'])
    return {
        'up': (u + dz, v, dx, dz), 'down': (u + dz + dx, v, dx, dz),
        'west': (u, v + dz, dz, dy), 'north': (u + dz, v + dz, dx, dy),
        'east': (u + dz + dx, v + dz, dz, dy), 'south': (u + dz + dx + dz, v + dz, dx, dy),
    }


def material(cube, original, scale):
    name = cube['name'].lower()
    for words, mat in NAME_RULES:
        if any(w in name for w in words):
            return mat
    pixels = []
    for f, (u, v, w, h) in faces(cube).items():
        for y in range(v * scale, (v + h) * scale):
            for x in range(u * scale, (u + w) * scale):
                if 0 <= x < original.width and 0 <= y < original.height:
                    pixels.append(original.getpixel((x, y)))
    return colour_class(pixels)


# ================================================================================================ painting

SHADE = {'up': 1, 'north': 0, 'south': 0, 'east': -1, 'west': -1, 'down': -2}


def paint_face(img, rng, mat, face, u, v, w, h):
    if w <= 0 or h <= 0:
        return
    px = img.load()
    s = SHADE[face]

    def put(x, y, c, a=255):
        if 0 <= u + x < img.width and 0 <= v + y < img.height:
            px[u + x, v + y] = tuple(c[:3]) + (a,)

    def pal_at(pal, i):
        return pal[max(0, min(len(pal) - 1, i))]

    if mat == 'glass':
        for y in range(h):
            for x in range(w):
                edge = x in (0, w - 1) or y in (0, h - 1)
                c, a = ((206, 230, 228), 190) if edge else ((150, 190, 196), 96)
                put(x, y, c, a)
        if w > 2 and h > 2:                                    # a diagonal shine
            for i in range(min(w, h) - 2):
                put(1 + i, h - 2 - i, (244, 252, 250), 200 if s >= 0 else 140)
        return
    if mat == 'display':                                       # a brass-framed parchment readout with inked lines
        for y in range(h):
            for x in range(w):
                frame = x in (0, w - 1) or y in (0, h - 1)
                put(x, y, pal_at(BRASS, 3 + s) if frame else pal_at(PARCH, 3 + (s > 0)))
        for y in range(2, h - 2, 2):
            for x in range(2, w - 2):
                if rng.random() < 0.55:
                    put(x, y, PARCH[0])
        return
    if mat == 'keys':                                          # ivory keys on dark wood
        for y in range(h):
            for x in range(w):
                put(x, y, pal_at(OAK, 1 + s))
        for y in range(1, h - 1, 2):
            for x in range(1, w - 1, 2):
                put(x, y, pal_at(IVORY, 2 + (s > 0)))
        return
    pal = {'brass': BRASS, 'copper': COPPER, 'iron': IRON, 'dark': IRON, 'oak': OAK, 'steel': STEEL, 'egg': EGG}[mat]
    base = {'brass': 3, 'copper': 3, 'iron': 3, 'dark': 1, 'oak': 3, 'steel': 2, 'egg': 2}[mat] + s
    for y in range(h):
        for x in range(w):
            c = pal_at(pal, base)
            if mat == 'oak':                                   # planks with grain
                if (x if face in ('up', 'down') else y) % 4 == 3:
                    c = pal_at(pal, base - 1)
                elif rng.random() < 0.12:
                    c = pal_at(pal, base - 1 if rng.random() < 0.5 else base + 1)
            elif y == 0 and s >= 0 and h > 2:                  # a lit top band
                c = pal_at(pal, base + 1)
            put(x, y, c)
    if w >= 3 and h >= 3 and mat not in ('egg',):              # a darker edge so panels read as panels
        for x in range(w):
            put(x, h - 1, pal_at(pal, base - 1))
        for y in range(h):
            put(w - 1, y, pal_at(pal, base - 1))
    if w >= 6 and h >= 6 and mat in ('brass', 'iron', 'dark', 'copper'):     # rivets in the corners
        rp = BRASS if mat != 'brass' else BRASS
        for x, y in ((1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2)):
            put(x, y, rp[5])
            if x + 1 < w - 1:
                put(x + 1, y, rp[2])


def paint(name):
    model, cubes = load(name)
    tw, th = model['textureWidth'], model['textureHeight']
    original = Image.open(os.path.join(SRC, MODELS.get(name, name) + '_original.png')).convert('RGBA')
    scale = max(1, original.width // tw)
    img = Image.new('RGBA', (tw, th), (0, 0, 0, 0))
    rng = random.Random(sum(map(ord, name)))
    mats = {}
    for c in walk(cubes):
        mat = material(c, original, scale)
        mats[c['identifier']] = mat
        for f, (u, v, w, h) in faces(c).items():
            paint_face(img, rng, mat, f, u, v, w, h)
    return img, mats


# ================================================================================================ java

def tray_top():
    """Top of the incubator's first egg_holder1 cube, in blocks above the ground (Tabula: y down, ground at 24)."""
    model, cubes = load('incubator')
    sy = model.get('scale', [1.0, 1.0, 1.0])[1]
    best = [None]

    def emit(c, y0):
        y = y0 + c['position'][1]
        if c['name'] == 'egg_holder1' and best[0] is None:
            best[0] = y + c['offset'][1]               # the cube's top face (smallest y)
        for ch in c.get('children', []):
            emit(ch, y)

    for c in cubes:
        emit(c, 0.0)
    return (24.0 - best[0]) * sy / 16.0

def size(name):
    """(width, height) of the model in blocks, after all Tabula transforms and the model's scale."""
    model, cubes = load(name)
    sx, sy, sz = model.get('scale', [1.0, 1.0, 1.0])
    xs, ys, zs = [], [], []

    def rot(p, r):
        x, y, z = p
        return A._rot((x, y, z), r)

    def emit(c, stack):
        stack = stack + [(c['position'], tuple(math.radians(a) for a in c['rotation']))]
        ox, oy, oz = c['offset']
        dx, dy, dz = c['dimensions']
        for X in (ox, ox + dx):
            for Y in (oy, oy + dy):
                for Z in (oz, oz + dz):
                    p = (X, Y, Z)
                    for pos, r in reversed(stack):
                        p = rot(p, r)
                        p = (p[0] + pos[0], p[1] + pos[1], p[2] + pos[2])
                    xs.append(p[0] * sx)
                    ys.append((p[1] - 24) * sy + 24)
                    zs.append(p[2] * sz)
        for ch in c.get('children', []):
            emit(ch, stack)

    for c in cubes:
        emit(c, [])
    return max(max(xs) - min(xs), max(zs) - min(zs)) / 16.0, (max(ys) - min(ys)) / 16.0


def java():
    out = ['package com.prehistoricreborn.client.lab;', '',
           'import net.minecraft.client.model.geom.PartPose;',
           'import net.minecraft.client.model.geom.builders.CubeDeformation;',
           'import net.minecraft.client.model.geom.builders.CubeListBuilder;',
           'import net.minecraft.client.model.geom.builders.LayerDefinition;',
           'import net.minecraft.client.model.geom.builders.MeshDefinition;',
           'import net.minecraft.client.model.geom.builders.PartDefinition;', '',
           '/**',
           ' * GENERATED by tools/lab_art/tabula.py from Dinopark\'s machine models (tools/lab_art/dinopark_models/*.tbl) - do',
           ' * not edit. One method per machine; the cubes keep Dinopark\'s names in the comments. SCALE is the whole model\'s',
           ' * scale (x, y, z) from the Tabula file.',
           ' */',
           'public final class LabMachineModels {']
    paths = []
    glass = []
    for name in MODELS:
        model, cubes = load(name)
        sx, sy, sz = model.get('scale', [1.0, 1.0, 1.0])
        method = ''.join(p.capitalize() for p in name.split('_'))
        out.append(f'    public static final float[] SCALE_{name.upper()} = {{{sx}F, {sy}F, {sz}F}};')
        w, h = size(name)
        out.append(f'    /** Inventory size factor: the model shrunk to fit a slot ({w:.2f} x {h:.2f} blocks). */')
        out.append(f'    public static final float FIT_{name.upper()} = {min(1.0, 1.05 / max(w, h)):.3f}F;')
        out.append('')
        out.append(f'    public static LayerDefinition {method[0].lower() + method[1:]}() {{')
        out.append('        MeshDefinition mesh = new MeshDefinition();')
        out.append('        PartDefinition root = mesh.getRoot();')
        names = {id(c): pname for c, pname, _ in A.named(cubes)}
        counter = [0]

        def emit(parent, c, depth, path):
            counter[0] += 1
            var = f'p{counter[0]}'
            pname = names[id(c)]
            here = path + [pname]
            paths.append((name, pname, '/'.join(here)))
            ox, oy, oz = c['offset']
            dx, dy, dz = c['dimensions']
            px, py, pz = c['position']
            rx, ry, rz = (math.radians(a) for a in c['rotation'])
            u, v = c['txOffset']
            mirror = '.mirror()' if c['txMirror'] else ''
            infl = c.get('mcScale', 0.0)
            label = c['name'].replace('*/', '')
            out.append(f'        PartDefinition {var} = {parent}.addOrReplaceChild("{pname}", CubeListBuilder.create().texOffs({u}, {v}){mirror}'
                       f'.addBox({ox:.4f}F, {oy:.4f}F, {oz:.4f}F, {dx}F, {dy}F, {dz}F, new CubeDeformation({infl}F)),')
            out.append(f'                PartPose.offsetAndRotation({px:.4f}F, {py:.4f}F, {pz:.4f}F, {rx:.6f}F, {ry:.6f}F, {rz:.6f}F));   // {label}')
            for ch in c.get('children', []):
                emit(var, ch, depth + 1, here)

        for c in cubes:
            emit('root', c, 0, [])
        _, mats = paint(name)
        glass.append((name, [names[id(c)] for c in walk(cubes) if mats[c['identifier']] == 'glass']))
        out.append(f'        return LayerDefinition.create(mesh, {model["textureWidth"]}, {model["textureHeight"]});')
        out.append('    }')
        out.append('')
    out.append('    /** Every part by model and Dinopark\'s cube name ("model:part" -> its path from the root, "a/b/c"). */')
    out.append('    public static final java.util.Map<String, String> PATHS = java.util.Map.ofEntries(')
    out.append(',\n'.join(f'            java.util.Map.entry("{m}:{p}", "{path}")' for m, p, path in paths))
    out.append('    );')
    out.append('')
    out.append('    /** A part\'s motion while the machine works (tools/lab_art/machine_anim.py). */')
    out.append('    public record Motion(String part, int type, int axis, float amount, float period, float start, float end) {}')
    out.append('    public static final int SPIN = 0, TURN = 1, PULSE = 2, WAVE = 3;')
    out.append('')
    out.append('    /** Every model\'s motions. */')
    out.append('    public static final java.util.Map<String, Motion[]> MOTIONS = java.util.Map.ofEntries(')
    rows = []
    for name in MODELS:
        ms = A.MOTIONS.get(A.base(name), [])
        known = {pn for m, pn, _ in paths if m == name}
        for mo in ms:
            if mo[0] not in known: raise ValueError(f'{name}: no part {mo[0]} to animate')
        body = ', '.join(f'new Motion("{mo[0]}", {mo[1]}, {mo[2]}, {mo[3]:.5f}F, {float(mo[4]):.3f}F, {float(mo[5]):.3f}F, {float(mo[6]):.3f}F)' for mo in ms)
        rows.append(f'            java.util.Map.entry("{name}", new Motion[]{{{body}}})')
    out.append(',\n'.join(rows))
    out.append('    );')
    out.append('')
    out.append('    /** Every model\'s glass parts (drawn after the rest, see-through). */')
    out.append('    public static final java.util.Map<String, String[]> GLASS = java.util.Map.ofEntries(')
    out.append(',\n'.join(f'            java.util.Map.entry("{m}", new String[]{{{", ".join(chr(34) + g + chr(34) for g in gs)}}})' for m, gs in glass))
    out.append('    );')
    out.append('')
    out.append(f'    /** How fast the incubator\'s egg tray turns (radians per second of work). */')
    out.append(f'    public static final float INCUBATOR_TRAY_SPEED = {A.INCUBATOR_TRAY_SPEED}F;')
    out.append('')
    top = tray_top()
    out.append(f'    /** Height of the incubator\'s egg tray above the ground, in blocks (its eggs are drawn on it). */')
    out.append(f'    public static final float INCUBATOR_TRAY_TOP = {top:.4f}F;')
    out.append('')
    out += ['    private LabMachineModels() {}', '}', '']
    with open(JAVA_OUT, 'w') as f:
        f.write('\n'.join(out))


# ================================================================================================ preview

_PAINTED = {}


def render(name, t=0.0, w=1.0, cell=300, view=(-35.0, -28.0), frame=None, label=None):
    """A software render of a model at work time t (Minecraft's transforms and the animation table), textured.
    frame: (scale, x0, y0) to keep the camera still across frames; returns (image, frame)."""
    if name not in _PAINTED:
        _PAINTED[name] = paint(name)[0]
    img = _PAINTED[name]
    model, cubes = load(name)
    sx, sy, sz = model.get('scale', [1.0, 1.0, 1.0])
    names = {id(c): pname for c, pname, _ in A.named(cubes)}
    deltas = A.pose(name, t, w)
    polys = []

    def chain(p, stack):
        for pos, r in reversed(stack):
            p = A._rot(p, r)
            p = (p[0] + pos[0], p[1] + pos[1], p[2] + pos[2])
        return p

    def emit(c, stack):
        d = deltas.get(names[id(c)], (0.0,) * 6)
        pos = (c['position'][0] + d[0], c['position'][1] + d[1], c['position'][2] + d[2])
        rot = tuple(math.radians(a) + d[3 + i] for i, a in enumerate(c['rotation']))
        stack = stack + [(pos, rot)]
        ox, oy, oz = c['offset']
        dx, dy, dz = c['dimensions']
        f = faces(c)
        quads = {
            'north': ((ox + dx, oy, oz), (-1, 0, 0), (0, 1, 0)),
            'south': ((ox, oy, oz + dz), (1, 0, 0), (0, 1, 0)),
            'west': ((ox, oy, oz), (0, 0, 1), (0, 1, 0)),
            'east': ((ox + dx, oy, oz + dz), (0, 0, -1), (0, 1, 0)),
            'up': ((ox, oy, oz), (1, 0, 0), (0, 0, 1)),
            'down': ((ox, oy + dy, oz), (1, 0, 0), (0, 0, 1)),
        }
        for face, (o, au, av) in quads.items():
            u, v, fw, fh = f[face]
            for ty in range(fh):
                for tx in range(fw):
                    col = img.getpixel((u + tx, v + ty)) if 0 <= u + tx < img.width and 0 <= v + ty < img.height else (0, 0, 0, 0)
                    if col[3] < 10:
                        continue
                    pts = []
                    for (aa, bb) in ((tx, ty), (tx + 1, ty), (tx + 1, ty + 1), (tx, ty + 1)):
                        q = (o[0] + au[0] * aa + av[0] * bb, o[1] + au[1] * aa + av[1] * bb, o[2] + au[2] * aa + av[2] * bb)
                        pts.append(chain(q, stack))
                    polys.append((pts, col, face))
        for ch in c.get('children', []):
            emit(ch, stack)

    for c in cubes:
        emit(c, [])
    yaw, pitch = math.radians(view[0] + 180), math.radians(view[1])
    out = []
    for pts, col, face in polys:
        proj, depth = [], 0
        for x, y, z in pts:
            x, y, z = x * sx, (y - 24) * sy + 24, z * sz
            x2 = x * math.cos(yaw) + z * math.sin(yaw)
            z2 = -x * math.sin(yaw) + z * math.cos(yaw)
            y2 = y * math.cos(pitch) - z2 * math.sin(pitch)
            z3 = y * math.sin(pitch) + z2 * math.cos(pitch)
            proj.append((x2, y2))
            depth += z3
        shade = {'up': 1.0, 'north': 0.85, 'south': 0.85, 'east': 0.72, 'west': 0.72, 'down': 0.55}[face]
        out.append((depth, proj, tuple(int(ch * shade) for ch in col[:3]) + (col[3],)))
    out.sort(key=lambda q: q[0])
    if frame is None:
        xs = [x for _, proj, _ in out for x, _ in proj]
        ys = [y for _, proj, _ in out for _, y in proj]
        k = min((cell - 50) / (max(xs) - min(xs)), (cell - 50) / (max(ys) - min(ys)))
        frame = (k, cell / 2 - (max(xs) + min(xs)) / 2 * k, cell / 2 - 6 - (max(ys) + min(ys)) / 2 * k)
    k, x0, y0 = frame
    layer = Image.new('RGBA', (cell, cell), (52, 56, 60, 255))
    draw = ImageDraw.Draw(layer)
    for _, proj, col in out:
        pts = [(x0 + x * k, y0 + y * k) for x, y in proj]
        if col[3] < 255:
            over = Image.new('RGBA', (cell, cell), (0, 0, 0, 0))
            ImageDraw.Draw(over).polygon(pts, fill=col)
            layer.alpha_composite(over)
            draw = ImageDraw.Draw(layer)
        else:
            draw.polygon(pts, fill=col)
    ImageDraw.Draw(layer).text((6, cell - 14), label or name, fill=(235, 235, 235, 255))
    return layer, frame


SHOWN = ['dna_extractor', 'dna_sequencer', 'dna_hybridizer', 'dna_synthesizer', 'embryonic_machine_petri_dish_test_tubes',
         'embryo_calcification_machine_egg', 'incubator', 'dna_combinator']


def preview(path):
    """Every machine at rest."""
    cell = 300
    sheet = Image.new('RGBA', (cell * 4, cell * 2), (52, 56, 60, 255))
    for i, name in enumerate(SHOWN):
        layer, _ = render(name, cell=cell)
        sheet.paste(layer, ((i % 4) * cell, (i // 4) * cell))
    sheet.save(path)


def frames(path, name, times, cell=260, view=(-35.0, -28.0)):
    """One machine at several moments of its work (same camera), to check the motions."""
    _, frame = render(name, cell=cell, view=view)
    sheet = Image.new('RGBA', (cell * len(times), cell), (52, 56, 60, 255))
    for i, t in enumerate(times):
        layer, _ = render(name, t, 1.0, cell, view, frame, f't={t:.2f}s')
        sheet.paste(layer, (i * cell, 0))
    sheet.save(path)


def main():
    if '--preview' in sys.argv:
        preview(sys.argv[sys.argv.index('--preview') + 1])
        return
    if '--frames' in sys.argv:          # --frames out.png model t1 t2 ... [--view yaw pitch]
        k = sys.argv.index('--frames')
        args = sys.argv[k + 1:]
        view = (-35.0, -28.0)
        if '--view' in args:
            v = args.index('--view')
            view = (float(args[v + 1]), float(args[v + 2]))
            args = args[:v]
        frames(args[0], args[1], [float(t) for t in args[2:]], view=view)
        return
    os.makedirs(TEX_OUT, exist_ok=True)
    for name in MODELS:
        img, mats = paint(name)
        img.save(os.path.join(TEX_OUT, name + '.png'))
        counts = {}
        for m in mats.values():
            counts[m] = counts.get(m, 0) + 1
        print(name, img.size, counts)
    for name in MACHINES:
        # the block model: nothing but the particle texture (the renderer draws the machine)
        model_path = os.path.join(ASSETS, 'models/block/lab', name + '.json')
        os.makedirs(os.path.dirname(model_path), exist_ok=True)
        with open(model_path, 'w') as f:
            json.dump({'textures': {'particle': f'prehistoricreborn:block/lab/{ITEM_MODEL.get(name, name)}'}}, f, indent=2)
            f.write('\n')
        # every block state shows the same (empty) model: the renderer turns the machine to face its way
        with open(os.path.join(ASSETS, 'blockstates', name + '.json'), 'w') as f:
            json.dump({'variants': {'': {'model': f'prehistoricreborn:block/lab/{name}'}}}, f, indent=2)
            f.write('\n')
        # the item is drawn by the same renderer (builtin/entity), shown like a block
        with open(os.path.join(ASSETS, 'models/item', name + '.json'), 'w') as f:
            json.dump({'parent': 'minecraft:builtin/entity', 'gui_light': 'side', 'display': {
                'gui': {'rotation': [30, 225, 0], 'translation': [0, 0, 0], 'scale': [0.625, 0.625, 0.625]},
                'ground': {'rotation': [0, 0, 0], 'translation': [0, 3, 0], 'scale': [0.25, 0.25, 0.25]},
                'fixed': {'rotation': [0, 0, 0], 'translation': [0, 0, 0], 'scale': [0.5, 0.5, 0.5]},
                'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.375, 0.375, 0.375]},
                'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 0, 0], 'scale': [0.4, 0.4, 0.4]},
                'firstperson_lefthand': {'rotation': [0, 225, 0], 'translation': [0, 0, 0], 'scale': [0.4, 0.4, 0.4]}}}, f, indent=2)
            f.write('\n')
    java()
    print('wrote', JAVA_OUT)


if __name__ == '__main__':
    main()
