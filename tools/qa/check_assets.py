"""Asset and model QA for Prehistoric Reborn: missing / stale / broken textures and floating geometry.

usage:
    python3 tools/qa/check_assets.py                  # everything; exit code 1 if there is any ERROR
    python3 tools/qa/check_assets.py -s triceratops   # only these species' models (comma list of layer names)
    python3 tools/qa/check_assets.py --no-data        # skip the registry/json part
    python3 tools/qa/check_assets.py --no-models      # skip the model/texture part
    python3 tools/qa/check_assets.py -v               # also print INFO lines (planes, hidden parts, orphan files)
    python3 tools/qa/check_assets.py --unused         # only: sound files, events, models, textures, lang keys nothing uses

It reads the SHIPPED files (the generated client/model/*Model.java and the PNGs / JSON under shared/resources), so
it checks what the game will actually load, whatever generator produced it. Python 3 + numpy + Pillow.

1. Textures the Java asks for (every .java file): every "textures/..." path built by a ResourceLocation - literal,
   "<dir>/" + VARIANT_NAMES[i] + "_glow.png", String base = ... + base + "_flush.png" / "_display.png", enum
   constructor arguments (IndominusVariant, TyrannosaurusVariant, ...), private tex("name") helpers and their call
   sites - is resolved to file names, which must exist. Expressions it cannot resolve statically are listed (WARN).
   Effect icons (textures/mob_effect/<effect>.png) are checked in part 3.
2. Every generated model (client/model/*Model.java, parsed from createBodyLayer: parts, parents, pivots, rotations,
   cubes, texture size), with every texture of its layer folder that the Java requests:
   - size: the PNG must be (texW * k) x (texH * k) for one integer k (the model's declared texture size);
   - UV: every face rectangle of every cube must lie inside the texture;
   - holes: in a skin (not *_glow / *_flush / *_display / *_musth / *_wet / scars), every texel of every face must be opaque
     (alpha >= 26, the cutout threshold) - a transparent texel there is a hole in the animal;
   - stale layout: opaque texels of a skin or overlay OUTSIDE every face rectangle mean the PNG was painted for
     another UV layout (the model was re-emitted without rebuilding the textures, or the other way round);
   - untextured colours: faces that are mostly pure magenta (#FF00FF) or pure black (#000000);
   - glow: *_glow.png must only light parts the model's glow pass draws (its unlit(...) list, written by
     part_lists.py) - glow on other parts never shows, a listed part without glow is drawn for nothing (stale list);
     lit texels are reported per part, and big lit areas on non-eye cubes are flagged (glow lighting the wrong area);
   - overlays (*_flush, *_display, *_wet, scars) must not be empty.
3. FLOATING GEOMETRY at the rest pose (the PartPose offsets/rotations of createBodyLayer, composed down the part
   tree exactly like ModelPart: translate, then rotate Z*Y*X): every cube is an oriented box; two cubes touch when
   their boxes, grown by --tol (default 0.3 model px), overlap (separating-axis test). The largest connected set is
   the body; every other set is FLOATING (ERROR) with its parts and its gap to the body. Also: parts hung directly
   off the mesh root other than "root", degenerate cubes (two or three zero sizes: an invisible line or point - one
   zero size is a flat plane, normal for membranes/feathers: INFO), negative sizes, identical cubes inside a part
   and identical boxes in two parts (z-fighting), and small parts (eyes, teeth, claws, horns, spikes) buried
   completely inside another cube (WARN: never visible).
4. Data: every block id (ModBlocks) has a blockstate whose keys use real properties, whose models exist and whose
   textures (and the "#ref"s of their elements) exist; every element face UV of an egg block model samples opaque
   texels; every item id (ModItems: ITEMS.register / lab(...) / the machines) has an item model whose parent and
   textures exist; every block, item, entity type and effect has its lang name; every egg block has a loot table;
   every effect has its icon; every sound event registered in ModSounds is in sounds.json, every sounds.json file
   exists as an .ogg and every subtitle has a lang key; every entity type has a renderer and every generated model
   layer is registered (PrehistoricRebornClient).

Output: one line per finding, "ERROR|WARN|INFO <where>: <what>", then a summary. Fix the source (geometry_*.py,
build.py, item_art/*.py, the renderer or the JSON generator), regenerate, and re-run this until it reports 0 errors.
"""
import argparse
import glob
import json
import math
import os
import re
import sys

import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
NS = 'prehistoricreborn'
A = os.path.join(ROOT, 'shared/resources/assets', NS)
D = os.path.join(ROOT, 'shared/resources/data', NS)
J = os.path.join(ROOT, 'versions/1.21.1/common/src/main/java/com/prehistoricreborn')
TEX = os.path.join(A, 'textures')

findings = []   # (level, where, msg)
COUNTS = {}


def report(level, where, msg):
    findings.append((level, where, msg))


# =====================================================================================================================
# 1. texture paths requested by the Java
# =====================================================================================================================
STR = re.compile(r'"((?:[^"\\]|\\.)*)"')


def strip_comments(src):
    src = re.sub(r'/\*.*?\*/', lambda m: '\n' * m.group(0).count('\n'), src, flags=re.S)
    return re.sub(r'//[^\n]*', '', src)


def split_top(s, sep):
    """Split s at sep characters that are outside parentheses, brackets, braces and strings."""
    out, depth, cur, q = [], 0, '', False
    i = 0
    while i < len(s):
        ch = s[i]
        if q:
            cur += ch
            if ch == '\\':
                cur += s[i + 1]; i += 1
            elif ch == '"':
                q = False
        elif ch == '"':
            q = True; cur += ch
        elif ch in '([{':
            depth += 1; cur += ch
        elif ch in ')]}':
            depth -= 1; cur += ch
        elif ch == sep and depth == 0:
            out.append(cur); cur = ''
        else:
            cur += ch
        i += 1
    out.append(cur)
    return [x.strip() for x in out]


def call_args(src, start):
    """src[start] == '(' -> (argument list, index after the closing parenthesis)."""
    depth, i, q = 0, start, False
    while i < len(src):
        ch = src[i]
        if q:
            if ch == '\\': i += 1
            elif ch == '"': q = False
        elif ch == '"': q = True
        elif ch == '(': depth += 1
        elif ch == ')':
            depth -= 1
            if depth == 0:
                return split_top(src[start + 1:i], ','), i + 1
        i += 1
    return [], len(src)


class JavaFile:
    def __init__(self, path):
        self.path = path
        self.rel = os.path.relpath(path, ROOT)
        self.src = strip_comments(open(path, encoding='utf-8').read())
        self.cls = os.path.basename(path)[:-5]
        self.arrays = {}
        for m in re.finditer(r'(\w+)\s*=\s*(?:new\s+String\s*\[\s*\]\s*)?\{([^{}]*)\}', self.src):
            vals = STR.findall(m.group(2))
            if vals and len(vals) == len(split_top(m.group(2).strip().rstrip(','), ',')):
                self.arrays[m.group(1)] = vals
        self.locals = {}
        for m in re.finditer(r'String\s+(\w+)\s*=\s*([^;]+);', self.src):
            self.locals.setdefault(m.group(1), m.group(2))

    def enclosing_method(self, pos):
        """(name, [param names], body start) of the method / constructor around pos."""
        best = None
        for m in re.finditer(r'(?:^|\n)\s*(?:(?:public|private|protected|static|final|synchronized)\s+)*'
                             r'(?:[\w<>\[\], .?]+\s+)?(\w+)\s*\(([^()]*)\)\s*(?:throws [\w., ]+)?\{', self.src):
            if m.end() > pos:
                break
            if m.group(1) in ('if', 'for', 'while', 'switch', 'catch', 'return', 'new', 'else'):
                continue
            params = [p.split()[-1] for p in split_top(m.group(2), ',') if p.strip()]
            best = (m.group(1), params, m.end())
        return best


JAVA = {}


def java_files():
    if not JAVA:
        for p in glob.glob(os.path.join(J, '**', '*.java'), recursive=True):
            JAVA[p] = JavaFile(p)
    return JAVA.values()


def enum_constant_args(jf, name=None):
    """For an enum (the file's, or the nested enum `name`): [args of each constant] (before the first ';')."""
    m = re.search(r'\benum\s+' + (name or r'\w+') + r'\b[^{]*\{', jf.src)
    if not m:
        return []
    body = jf.src[m.end():]
    head = split_top(body, ';')[0]
    out = []
    for item in split_top(head, ','):
        mm = re.match(r'([A-Z][A-Z0-9_]*)\s*\(', item)
        if mm:
            out.append(call_args(item, mm.end() - 1)[0])
    return out


def resolve(jf, expr, pos, depth=0):
    """All string values expr can take (None if it cannot be resolved statically)."""
    if depth > 6:
        return None
    parts = split_top(expr.strip(), '+')
    vals = ['']
    for t in parts:
        t = t.strip()
        while t.startswith('(') and t.endswith(')') and call_args(t, 0)[1] == len(t):
            t = t[1:-1].strip()
        if re.fullmatch(r'"(?:[^"\\]|\\.)*"', t):
            opts = [t[1:-1]]
        elif re.fullmatch(r'(\w+)\s*\[\s*\w+\s*\]', t):
            arr = re.match(r'(\w+)', t).group(1)
            opts = jf.arrays.get(arr)
            if opts is None:
                for other in java_files():
                    if arr in other.arrays:
                        opts = other.arrays[arr]; break
            if opts is None:
                return None
        else:
            name = t[5:] if t.startswith('this.') else t
            if not re.fullmatch(r'\w+', name):
                return None
            opts = resolve_ident(jf, name, pos, depth)
            if opts is None:
                return None
        vals = [a + b for a in vals for b in opts]
    return vals


def resolve_ident(jf, name, pos, depth):
    meth = jf.enclosing_method(pos)
    if meth and name in meth[1]:
        k = meth[1].index(name)
        out = []
        if meth[0] == jf.cls or re.search(r'\benum\s+' + meth[0] + r'\b', jf.src):   # an enum constructor
            for args in enum_constant_args(jf, meth[0]):
                if k < len(args):
                    v = resolve(jf, args[k], 0, depth + 1)
                    if v is None: return None
                    out += v
            return out or None
        for m in re.finditer(r'(?<![\w.])' + re.escape(meth[0]) + r'\s*\(', jf.src):
            if jf.src[max(0, m.start() - 40):m.start()].rstrip().endswith(('ResourceLocation', 'void', 'String')):
                continue                             # the declaration itself
            args, _ = call_args(jf.src, m.end() - 1)
            if k < len(args) and args[k]:
                v = resolve(jf, args[k], m.start(), depth + 1)
                if v is None:
                    report('INFO', jf.rel, f'texture helper {meth[0]}({args[k]}) is built at run time - not checked here')
                    continue
                out += v
        return out or None
    if name in jf.locals:
        return resolve(jf, jf.locals[name], jf.src.find(jf.locals[name]), depth + 1)
    m = re.search(r'this\.' + name + r'\s*=\s*(\w+)\s*;', jf.src)      # a field set from a constructor parameter
    if m:
        return resolve_ident(jf, m.group(1), m.start(), depth + 1)
    return None


def requested_textures():
    """{texture path relative to textures/ : [java files]}"""
    req = {}
    for jf in java_files():
        for m in re.finditer(r'fromNamespaceAndPath\(\s*(?:PrehistoricReborn\.)?MODID\s*,', jf.src):
            args, _ = call_args(jf.src, m.end() - len(m.group(0)) + m.group(0).index('('))
            if len(args) < 2:
                continue
            expr = args[1]
            if 'textures/' not in expr and not re.fullmatch(r'base\s*\+.*', expr):
                continue
            vals = resolve(jf, expr, m.start())
            if vals is None:
                report('WARN', jf.rel, f'texture expression not resolvable statically: {expr}')
                continue
            for v in vals:
                if v.startswith('textures/'):
                    req.setdefault(v[len('textures/'):], []).append(jf.rel)
    return req


def check_requested(req):
    for path, who in sorted(req.items()):
        if not os.path.exists(os.path.join(TEX, path)):
            report('ERROR', who[0], f'missing texture textures/{path}')


# =====================================================================================================================
# 2./3. models
# =====================================================================================================================
PART_RE = re.compile(r'm\.put\("(\w+)", m\.get\("(\w+)"\)\.addOrReplaceChild\("(\w+)", CubeListBuilder\.create\(\)(.*?), '
                     r'PartPose\.offsetAndRotation\(([^)]*)\)\)\);')
CUBE_RE = re.compile(r'\.texOffs\((-?\d+), (-?\d+)\)(\.mirror\(\))?\.addBox\(([^)]*)\)')
FACES = ('top', 'bottom', 'west', 'north', 'east', 'south')
SMALL_RE = re.compile(r'eye|tooth|teeth|claw|horn|spike|quill|nostril|pupil|lid|scute|knob|osteo', re.I)
EYE_RE = re.compile(r'eye|pupil|iris|lid', re.I)


def fl(s):
    return float(s.strip().rstrip('F').rstrip('f'))


class Model:
    def __init__(self, path):
        self.path = path
        self.rel = os.path.relpath(path, ROOT)
        src = open(path, encoding='utf-8').read()
        self.src = src
        self.name = os.path.basename(path)[:-5]
        m = re.search(r'LayerDefinition\.create\(meshDefinition, (\d+), (\d+)\)', src)
        self.tw, self.th = int(m.group(1)), int(m.group(2))
        self.layer = re.search(r'fromNamespaceAndPath\(PrehistoricReborn\.MODID, "(\w+)"\), "main"', src).group(1)
        self.parts = []
        self.byname = {}
        for pm in PART_RE.finditer(src):
            name, parent, name2, cubes, pose = pm.groups()
            pv = [fl(x) for x in pose.split(',')]
            cl = []
            for cm in CUBE_RE.finditer(cubes):
                b = [fl(x) for x in cm.group(4).split(',')]
                cl.append(dict(u=int(cm.group(1)), v=int(cm.group(2)), mirror=bool(cm.group(3)),
                               x=b[0], y=b[1], z=b[2], w=b[3], h=b[4], d=b[5], part=name))
            p = dict(name=name, parent=None if parent == '__mesh__' else parent, cubes=cl, pivot=pv[:3], rot=pv[3:6])
            self.parts.append(p); self.byname[name] = p
            if name != name2:
                report('ERROR', self.rel, f'part put as "{name}" but created as "{name2}"')
        lm = re.search(r'this\.unlitParts = unlit\(this\.allParts((?:, [^;]*)?)\);', src)
        self.lit = None
        if lm is not None:
            self.lit = [re.findall(r'getChild\("(\w+)"\)', s)[-1] for s in split_top(lm.group(1).lstrip(','), ',') if s.strip()]
        self.cubes = [c for p in self.parts for c in p['cubes']]
        self.world()

    def world(self):
        M = {}
        for p in self.parts:
            rx, ry, rz = p['rot']
            cx, sx, cy, sy, cz, sz = math.cos(rx), math.sin(rx), math.cos(ry), math.sin(ry), math.cos(rz), math.sin(rz)
            Rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
            Ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
            Rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
            L = np.eye(4); L[:3, :3] = Rz @ Ry @ Rx; L[:3, 3] = p['pivot']
            if p['parent'] is not None and p['parent'] not in M:
                report('ERROR', self.rel, f'part {p["name"]} declared before its parent {p["parent"]}')
                M[p['name']] = L; continue
            M[p['name']] = (M[p['parent']] @ L) if p['parent'] else L
        self.M = M
        for c in self.cubes:
            Mw = M[c['part']]
            e = np.array([c['w'], c['h'], c['d']]) / 2.0
            local_c = np.array([c['x'], c['y'], c['z']]) + e
            c['R'] = Mw[:3, :3]
            c['c'] = Mw[:3, :3] @ local_c + Mw[:3, 3]
            c['e'] = np.abs(e)

    @staticmethod
    def faces(c):
        """MC's cube net: face -> (u0, v0, w, h) in texture units."""
        u, v, w, h, d = c['u'], c['v'], c['w'], c['h'], c['d']
        return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'west': (u, v + d, d, h),
                'north': (u + d, v + d, w, h), 'east': (u + d + w, v + d, d, h), 'south': (u + 2 * d + w, v + d, w, h)}


def sat_overlap(cA, RA, eA, cB, RB, eB, tol):
    """Vectorised OBB overlap test of P pairs (arrays (P,3), (P,3,3), (P,3)); boxes grown by tol/2 each."""
    eA = eA + tol / 2; eB = eB + tol / 2
    T = cB - cA
    axes = [RA[:, :, i] for i in range(3)] + [RB[:, :, i] for i in range(3)]
    for i in range(3):
        for j in range(3):
            ax = np.cross(RA[:, :, i], RB[:, :, j])
            n = np.linalg.norm(ax, axis=1, keepdims=True)
            axes.append(np.where(n > 1e-6, ax / np.maximum(n, 1e-12), 0))
    sep = np.zeros(len(T), bool)
    for L in axes:
        rA = (np.abs(np.einsum('pk,pki->pi', L, RA)) * eA).sum(1)
        rB = (np.abs(np.einsum('pk,pki->pi', L, RB)) * eB).sum(1)
        dist = np.abs((T * L).sum(1))
        nz = (np.abs(L).sum(1) > 0)
        sep |= nz & (dist > rA + rB)
    return ~sep


def surface_points(c, n=4):
    """Points on the surface of cube c (world), n x n per face plus the corners."""
    e = c['e']; pts = []
    g = np.linspace(-1, 1, n)
    for ax in range(3):
        o = [a for a in range(3) if a != ax]
        for s in (-1, 1):
            for a in g:
                for b in g:
                    p = np.zeros(3); p[ax] = s * e[ax]; p[o[0]] = a * e[o[0]]; p[o[1]] = b * e[o[1]]
                    pts.append(p)
    P = np.array(pts)
    return (c['R'] @ P.T).T + c['c']


def dist_to_cubes(P, cubes):
    """min distance from each point of P to the union of the boxes."""
    if not cubes:
        return np.full(len(P), np.inf)
    C = np.array([c['c'] for c in cubes]); R = np.array([c['R'] for c in cubes]); E = np.array([c['e'] for c in cubes])
    best = np.full(len(P), np.inf)
    for k in range(0, len(cubes), 256):
        d = P[:, None, :] - C[None, k:k + 256]                               # (P, C, 3)
        loc = np.einsum('pci,cij->pcj', d, R[k:k + 256])                    # into each box's frame
        out = np.maximum(np.abs(loc) - E[None, k:k + 256], 0)
        best = np.minimum(best, np.linalg.norm(out, axis=2).min(1))
    return best


def check_geometry(md, tol):
    rel = md.rel
    for p in md.parts:
        if p['parent'] is None and p['name'] != 'root':
            report('ERROR', rel, f'part {p["name"]} hangs off the mesh root (not under "root")')
        seen = {}
        for c in p['cubes']:
            dims = (c['w'], c['h'], c['d'])
            if min(dims) < 0:
                report('ERROR', rel, f'{p["name"]}: negative cube size {dims}')
            zeros = sum(1 for x in dims if abs(x) < 1e-6)
            if zeros >= 2:
                report('ERROR', rel, f'{p["name"]}: degenerate cube (a line/point, never visible) {dims}')
            elif zeros == 1:
                report('INFO', rel, f'{p["name"]}: flat plane cube {dims}')
            key = (c['x'], c['y'], c['z']) + dims
            if key in seen:
                report('ERROR', rel, f'{p["name"]}: duplicate cube {key} (z-fighting)')
            seen[key] = c
    cubes = [c for c in md.cubes if c['e'].max() > 1e-6]
    N = len(cubes)
    if N == 0:
        return
    # identical boxes in two different parts
    keyw = {}
    for c in cubes:
        k = tuple(np.round(np.concatenate([c['c'], np.sort(c['e'])]), 3))
        if k in keyw and keyw[k]['part'] != c['part'] and np.allclose(np.abs(keyw[k]['R']), np.abs(c['R']), atol=1e-4):
            report('WARN', rel, f'identical boxes in {keyw[k]["part"]} and {c["part"]} (z-fighting)')
        keyw.setdefault(k, c)
    C = np.array([c['c'] for c in cubes]); R = np.array([c['R'] for c in cubes]); E = np.array([c['e'] for c in cubes])
    ext = np.abs(R) @ E[:, :, None]
    ext = ext[:, :, 0]
    lo, hi = C - ext - tol, C + ext + tol
    cand = np.all((lo[:, None, :] <= hi[None, :, :]) & (lo[None, :, :] <= hi[:, None, :]), axis=2)
    ii, jj = np.nonzero(np.triu(cand, 1))
    parent = list(range(N))

    def find(a):
        while parent[a] != a:
            parent[a] = parent[parent[a]]; a = parent[a]
        return a
    for k in range(0, len(ii), 20000):
        a, b = ii[k:k + 20000], jj[k:k + 20000]
        ok = sat_overlap(C[a], R[a], E[a], C[b], R[b], E[b], tol)
        for x, y in zip(a[ok], b[ok]):
            rx, ry = find(x), find(y)
            if rx != ry:
                parent[rx] = ry
    comps = {}
    for i in range(N):
        comps.setdefault(find(i), []).append(i)
    groups = sorted(comps.values(), key=lambda g: -sum(np.prod(2 * E[i]) + 1e-3 for i in g))
    body = [cubes[i] for i in groups[0]]
    for g in groups[1:]:
        gc = [cubes[i] for i in g]
        P = np.concatenate([surface_points(c) for c in gc])
        dists = [dist_to_cubes(P, [b]).min() for b in body]
        gap = min(dists); near = body[int(np.argmin(dists))]['part']
        parts = sorted({c['part'] for c in gc}, key=lambda n: [q['name'] for q in md.parts].index(n))
        report('ERROR', rel, f'FLOATING: {len(gc)} cube(s) of {", ".join(parts[:8])}{" ..." if len(parts) > 8 else ""}'
                             f' {gap:.2f} px off the body (nearest: {near})' +
                             (' cube ' + ', '.join(str([c[k] for k in 'xyzwhd']) for c in gc) if len(gc) <= 2 else ''))
    # small detail parts buried inside a bigger cube of the part they move with
    buried = []
    for i, c in enumerate(cubes):
        if not SMALL_RE.search(c['part']):
            continue
        P = surface_points(c, 3)
        ancestors = {md.byname[c['part']]['parent']}   # buried in its parent, which it moves with: never seen
        for j, o in enumerate(cubes):
            if o is c or o['part'] not in ancestors or np.prod(o['e']) <= np.prod(c['e']):
                continue
            loc = (P - o['c']) @ o['R']
            if np.all(np.abs(loc) <= o['e'] - 0.02):
                buried.append(c['part'])
                break
    lids = sorted({b for b in buried if 'lid' in b})
    rest = sorted({b for b in buried if 'lid' not in b}, key=lambda n: [q['name'] for q in md.parts].index(n))
    if lids:
        report('INFO', rel, f'eyelids tucked inside the head at rest (the template slides them out to blink): {", ".join(lids)}')
    if rest:
        report('WARN', rel, f'{len(rest)} small part(s) completely buried in the part they move with (never visible, '
                            f'harmless but wasted): {", ".join(rest[:12])}{" ..." if len(rest) > 12 else ""}')


def texel_box(u0, v0, fw, fh, k):
    """The texels a face samples (MC maps the face onto [u0*k, (u0+fw)*k): a partly covered texel is sampled too)."""
    e = 1e-3
    return (int(math.floor(u0 * k + e)), int(math.floor(v0 * k + e)),
            int(math.ceil((u0 + fw) * k - e)), int(math.ceil((v0 + fh) * k - e)))


def is_overlay(fn):
    b = os.path.basename(fn)[:-4]
    return b.endswith(('_glow', '_flush', '_display', '_musth', '_wet')) or b in ('scars', 'camouflage')   # (_wet: the Arsinoitherium's wet hide)


def check_textures(md, req):
    tdir = os.path.join(TEX, 'entity', md.layer)
    rel_req = sorted(p for p in req if p.startswith(f'entity/{md.layer}/'))
    present = sorted(os.path.relpath(f, TEX) for f in glob.glob(os.path.join(tdir, '*.png')))
    if not rel_req:
        report('ERROR', md.rel, f'no texture of textures/entity/{md.layer}/ is requested by the Java')
    for f in present:
        if f not in req:
            report('INFO', md.rel, f'textures/{f} is never requested by the Java (orphan)')
    # face rectangles (texture units)
    rects = []
    for ci, c in enumerate(md.cubes):
        for fname, (u0, v0, fw, fh) in Model.faces(c).items():
            if fw <= 1e-6 or fh <= 1e-6:
                continue
            rects.append((ci, fname, u0, v0, fw, fh))
    glow_union = None
    lit_by_glow = set()
    for f in rel_req:
        path = os.path.join(TEX, f)
        if not os.path.exists(path):
            continue                                  # reported by check_requested
        im = np.asarray(Image.open(path).convert('RGBA'))
        H, W = im.shape[:2]
        kx, ky = W / md.tw, H / md.th
        if abs(kx - ky) > 1e-9 or abs(kx - round(kx)) > 1e-9 or kx < 1:
            report('ERROR', f, f'size {W}x{H} does not match the model texture {md.tw}x{md.th} ({md.name})')
            continue
        k = int(round(kx))
        alpha = im[..., 3]
        opaque = alpha >= 26
        covered = np.zeros((H, W), bool)
        overlay = is_overlay(f)
        holes, black, outside = [], [], []
        for ci, fname, u0, v0, fw, fh in rects:
            x0, y0, x1, y1 = texel_box(u0, v0, fw, fh, k)
            c = md.cubes[ci]
            if x0 < 0 or y0 < 0 or x1 > W or y1 > H:
                outside.append(f'{c["part"]}.{fname}')
                x0, y0, x1, y1 = max(0, x0), max(0, y0), min(W, x1), min(H, y1)
                if x1 <= x0 or y1 <= y0:
                    continue
            covered[y0:y1, x0:x1] = True
            if overlay:
                continue
            a = opaque[y0:y1, x0:x1]
            if not a.all():
                holes.append((c['part'], fname, 1 - a.mean()))
            rgb = im[y0:y1, x0:x1, :3].reshape(-1, 3).astype(int)
            mag = ((rgb[:, 0] > 240) & (rgb[:, 1] < 15) & (rgb[:, 2] > 240)).mean()
            blk = (rgb.sum(1) == 0).mean()
            if mag > 0.5 or blk > 0.5:
                black.append((c['part'], fname, 'magenta' if mag > 0.5 else 'black'))
        if outside:
            report('ERROR', f, f'{len(outside)} face(s) outside the texture: {", ".join(outside[:6])}')
        if holes:
            byp = {}
            for p, fn, fr in holes:
                byp.setdefault(p, []).append(f'{fn}:{fr:.0%}')
            report('ERROR', f, f'transparent texels (holes) on {len(holes)} face(s): ' +
                   '; '.join(f'{p} [{", ".join(v[:6])}]' for p, v in list(byp.items())[:10]) + (' ...' if len(byp) > 10 else ''))
        if black:
            report('ERROR', f, f'untextured ({black[0][2]}) faces: ' + ', '.join(f'{p}.{fn}' for p, fn, _ in black[:10]))
        stray = opaque & ~covered if not f.endswith('_glow.png') else (alpha > 0) & ~covered
        n = int(stray.sum())
        if n > 0:
            report('ERROR', f, f'{n} painted texels outside every face of {md.name}: painted for another UV layout (stale)')
        if overlay and not f.endswith('_glow.png') and not (alpha > 0).any():
            report('ERROR', f, 'overlay texture is empty')
        if f.endswith('_glow.png'):
            g = alpha > 0
            glow_union = g if glow_union is None else (glow_union | g if glow_union.shape == g.shape else glow_union)
            big, strong = [], False
            for ci, fname, u0, v0, fw, fh in rects:
                x0, y0, x1, y1 = texel_box(u0, v0, fw, fh, k)
                n = int(g[max(0, y0):y1, max(0, x0):x1].sum())
                if n:
                    c = md.cubes[ci]
                    lit_by_glow.add(c['part'])
                    if not EYE_RE.search(c['part']) and max(c['w'], c['h'], c['d']) > 3.01 and n > 6 * k * k:
                        big.append(f'{c["part"]}.{fname}({n}px)')
                        strong |= int(alpha[max(0, y0):y1, max(0, x0):x1].max()) > 100
            if big:
                report('WARN' if strong else 'INFO', f, ('glow' if strong else 'faint glow (markings?)') +
                       ' on big non-eye faces: ' + ', '.join(big[:8]))
    if md.lit is not None:
        lit = set(md.lit)
        for p in sorted(lit_by_glow - lit):
            report('ERROR', md.rel, f'part {p} has glow texels but is not in the glow pass list (stale: run part_lists.py)')
        for p in sorted(lit - lit_by_glow):
            report('WARN', md.rel, f'part {p} is in the glow pass list but has no glow texels (stale: run part_lists.py)')


# =====================================================================================================================
# 4. data: blockstates, models, items, lang, loot, sounds, effects, registration
# =====================================================================================================================
def load_json(path, where):
    try:
        return json.load(open(path, encoding='utf-8'))
    except Exception as ex:   # noqa
        report('ERROR', where, f'unreadable JSON {os.path.relpath(path, ROOT)}: {ex}')
        return None


def tex_exists(ref):
    if ref.startswith('#'):
        return True
    ns, _, p = ref.partition(':') if ':' in ref else ('minecraft', '', ref)
    if ns != NS:
        return True        # vanilla: assume present
    return os.path.exists(os.path.join(TEX, p + '.png'))


def model_chain(ref, where, seen=None):
    """-> merged (textures, elements) of a model and its parents; reports missing files."""
    seen = seen or set()
    ns, _, p = ref.partition(':') if ':' in ref else ('minecraft', '', ref)
    if ns != NS or ref in seen:
        return {}, None
    seen.add(ref)
    path = os.path.join(A, 'models', p + '.json')
    if not os.path.exists(path):
        report('ERROR', where, f'missing model {ref}')
        return {}, None
    d = load_json(path, where) or {}
    texs, els = {}, None
    if 'parent' in d:
        texs, els = model_chain(d['parent'], f'models/{p}.json', seen)
    texs.update(d.get('textures') or {})
    if 'elements' in d:
        els = d['elements']
    for k, v in (d.get('textures') or {}).items():
        if not tex_exists(v):
            report('ERROR', f'models/{p}.json', f'missing texture {v} (#{k})')
    return texs, els


def resolve_tex(texs, ref, depth=0):
    while ref.startswith('#') and depth < 10:
        ref = texs.get(ref[1:], ref); depth += 1
        if ref == texs.get(ref[1:]) and ref.startswith('#'):
            break
    return ref


def check_elements(ref, texs, els, where):
    for e in els or []:
        for fname, face in (e.get('faces') or {}).items():
            t = face.get('texture', '')
            r = resolve_tex(texs, t)
            if r.startswith('#'):
                report('ERROR', where, f'{ref}: face {fname} uses undefined texture {t}')
                continue
            ns, _, p = r.partition(':') if ':' in r else ('minecraft', '', r)
            if ns != NS:
                continue
            path = os.path.join(TEX, p + '.png')
            if not os.path.exists(path):
                continue
            uv = face.get('uv')
            if not uv:
                continue
            im = np.asarray(Image.open(path).convert('RGBA'))
            s = im.shape[1] / 16.0
            x0, x1 = sorted((uv[0], uv[2])); y0, y1 = sorted((uv[1], uv[3]))
            if min(x0, y0) < 0 or max(x1, y1) > 16:
                report('ERROR', where, f'{ref}: face {fname} uv {uv} outside 0..16')
                continue
            a = im[int(y0 * s):max(int(y0 * s) + 1, int(math.ceil(y1 * s))), int(x0 * s):max(int(x0 * s) + 1, int(math.ceil(x1 * s))), 3]
            if a.size and (a < 26).mean() > 0.5:
                report('ERROR', where, f'{ref}: face {fname} uv {uv} samples mostly transparent texels of {r}')


PROPS = {'hatch': {'0', '1', '2'}, 'variant': {str(i) for i in range(9)}, 'waterlogged': {'true', 'false'},
         'facing': {'north', 'south', 'east', 'west'}, 'active': {'true', 'false'}}


def check_data(req):
    lang = load_json(os.path.join(A, 'lang/en_us.json'), 'lang') or {}
    items_src = strip_comments(open(os.path.join(J, 'registry/ModItems.java')).read())
    blocks_src = strip_comments(open(os.path.join(J, 'registry/ModBlocks.java')).read())
    ents_src = strip_comments(open(os.path.join(J, 'registry/ModEntities.java')).read())
    eff_src = strip_comments(open(os.path.join(J, 'registry/ModEffects.java')).read())
    snd_src = strip_comments(open(os.path.join(J, 'registry/ModSounds.java')).read())
    client_src = strip_comments(open(os.path.join(J, 'client/PrehistoricRebornClient.java')).read())
    machines = re.findall(r'^\s+[A-Z_]+\("([a-z_]+)", \d+, \d+, ModSounds', open(os.path.join(J, 'lab/MachineKind.java')).read(), re.M)

    blocks = re.findall(r'BLOCKS\.register\("([a-z0-9_]+)"', blocks_src) + machines
    items = re.findall(r'ITEMS\.register\("([a-z0-9_]+)"', items_src) + re.findall(r'\blab\("([a-z0-9_]+)"', items_src) + machines
    block_items = set(machines) | set(re.findall(r'ITEMS\.register\("([a-z0-9_]+)",\s*\(\) -> new BlockItem', items_src))
    hidden = {'section_header', 'section_spacer'}
    entities = re.findall(r'ENTITY_TYPES\.register\("([a-z0-9_]+)"', ents_src)
    effects = re.findall(r'MOB_EFFECTS\.register\("([a-z0-9_]+)"', eff_src)
    sounds_reg = re.findall(r'\bregister\("([a-z0-9_.]+)"\)', snd_src)

    # blocks
    for b in blocks:
        where = f'block {b}'
        bs = os.path.join(A, 'blockstates', b + '.json')
        if not os.path.exists(bs):
            report('ERROR', where, 'missing blockstate'); continue
        d = load_json(bs, where) or {}
        refs = []
        if 'variants' in d:
            for key, v in d['variants'].items():
                for kv in filter(None, key.split(',')):
                    k, _, val = kv.partition('=')
                    if k not in PROPS or val not in PROPS[k]:
                        report('ERROR', where, f'blockstate key "{kv}" is not a property value of the block')
                for vv in (v if isinstance(v, list) else [v]):
                    refs.append(vv['model'])
        for part in d.get('multipart', []):
            for vv in (part['apply'] if isinstance(part['apply'], list) else [part['apply']]):
                refs.append(vv['model'])
        for r in sorted(set(refs)):
            texs, els = model_chain(r, where)
            if b.endswith('_egg'):
                check_elements(r, texs, els, where)
        if f'block.{NS}.{b}' not in lang:
            report('ERROR', where, f'missing lang block.{NS}.{b}')
        if not os.path.exists(os.path.join(D, 'loot_table/blocks', b + '.json')):
            report('ERROR' if b.endswith('_egg') else 'WARN', where, 'missing loot table')
        else:
            lt = load_json(os.path.join(D, 'loot_table/blocks', b + '.json'), where) or {}
            names = re.findall(r'"name":\s*"([^"]+)"', json.dumps(lt))
            for n in names:
                if n.startswith(NS + ':') and n.split(':')[1] not in items:
                    report('ERROR', where, f'loot table drops unknown item {n}')
    # items
    for i in items:
        if i in hidden:
            continue
        where = f'item {i}'
        path = os.path.join(A, 'models/item', i + '.json')
        if not os.path.exists(path):
            report('ERROR', where, 'missing item model'); continue
        texs, els = model_chain(f'{NS}:item/{i}', where)
        key = f'block.{NS}.{i}' if i in block_items else f'item.{NS}.{i}'
        if key not in lang:
            report('ERROR', where, f'missing lang {key}')
        for k, v in texs.items():
            if not v.startswith('#') and v.startswith(NS + ':item/'):
                im = Image.open(os.path.join(TEX, v.split(':')[1] + '.png')) if tex_exists(v) else None
                if im is not None and (im.size[0] % 16 or im.size[1] % im.size[0]):
                    report('WARN', where, f'item texture {v} is {im.size[0]}x{im.size[1]} (expected a square multiple of 16)')
                if im is not None and not (np.asarray(im.convert('RGBA'))[..., 3] > 0).any():
                    report('ERROR', where, f'item texture {v} is fully transparent')
    COUNTS.update(blocks=len(blocks), items=len(items), entities=len(entities), effects=len(effects), sound_events=len(sounds_reg))
    # every living entity type has its name
    for e in entities:
        if f'entity.{NS}.{e}' not in lang:
            report('ERROR', f'entity {e}', f'missing lang entity.{NS}.{e}')
    # entity renderers and model layers
    for m in re.finditer(r'ModEntities\.([A-Z_]+)', ents_src):
        pass
    ent_consts = re.findall(r'public static final DeferredHolder<EntityType<\??[^>]*>,\s*EntityType<[^>]*>>\s+([A-Z_0-9]+)', ents_src)
    COUNTS['renderers'] = len(ent_consts)
    for c in ent_consts:
        if not re.search(r'registerEntityRenderer\(\s*ModEntities\.' + c + r'\b', client_src):
            report('ERROR', 'PrehistoricRebornClient', f'no renderer registered for ModEntities.{c}')
    for mp in glob.glob(os.path.join(J, 'client/model/*Model.java')):
        cls = os.path.basename(mp)[:-5]
        if 'createBodyLayer' in open(mp).read() and f'{cls}.LAYER_LOCATION' not in client_src:
            report('ERROR', 'PrehistoricRebornClient', f'model layer {cls}.LAYER_LOCATION not registered')
    # effects
    for e in effects:
        if f'effect.{NS}.{e}' not in lang:
            report('ERROR', f'effect {e}', f'missing lang effect.{NS}.{e}')
        if not os.path.exists(os.path.join(TEX, 'mob_effect', e + '.png')):
            report('ERROR', f'effect {e}', f'missing icon textures/mob_effect/{e}.png')
    # sounds
    sounds = load_json(os.path.join(A, 'sounds.json'), 'sounds.json') or {}
    for s in sounds_reg:
        if s not in sounds:
            report('ERROR', 'ModSounds', f'sound event {s} has no sounds.json entry')
    for ev, d in sounds.items():
        if d.get('subtitle') and d['subtitle'] not in lang:
            report('ERROR', 'sounds.json', f'{ev}: missing subtitle lang {d["subtitle"]}')
        for s in d.get('sounds', []):
            nm = s if isinstance(s, str) else s.get('name')
            if isinstance(s, dict) and s.get('type') == 'event':
                continue
            ns, _, p = nm.partition(':') if ':' in nm else ('minecraft', '', nm)
            if ns == NS and not os.path.exists(os.path.join(A, 'sounds', p + '.ogg')):
                report('ERROR', 'sounds.json', f'{ev}: missing file sounds/{p}.ogg')
    # every PNG under textures/ that nothing references (info)
    referenced = set(req)
    for f in glob.glob(os.path.join(A, '**/*.json'), recursive=True):
        for v in re.findall(r'"' + NS + r':([a-z0-9_/]+)"', open(f).read()):
            referenced.add(v + '.png')
    for f in glob.glob(os.path.join(TEX, '**/*.png'), recursive=True):
        r = os.path.relpath(f, TEX)
        if r not in referenced and not r.startswith(('entity/', 'gui/', 'block/lab/', 'item/model/', 'mob_effect/')):
            report('INFO', 'textures', f'{r} is not referenced by any JSON or Java')


# =====================================================================================================================
# 5. --unused: shipped files and keys nothing uses (a clean-up report; never counted as errors or warnings)
# =====================================================================================================================
def check_unused():
    """Lines 'UNUSED <what>: <file or key>'. What counts as used: a sound file named by sounds.json; a sounds.json event
    registered in ModSounds; a ModSounds field read anywhere else; a block / item model or texture named by a
    blockstate, another model or the Java (item models by their item id; textures/entity/ is checked per model by
    part 2: its orphans are INFO lines with -v); a lang key that the Java or a JSON names whole, or that starts with a
    string literal of the Java ending in '.' or '_' (a key built at run time - "variant.prehistoricreborn." + id), or
    the name of a registered block / item / entity / effect (or Jade's config key of a plugin uid). So a stale key
    under a run-time prefix (a tooltip, a Jade line) is NOT caught, and a key built some other way is listed although
    used: check the code before deleting anything."""
    java = '\n'.join(strip_comments(open(f, encoding='utf-8').read()) for f in glob.glob(os.path.join(J, '**', '*.java'), recursive=True))
    jsons = {f: open(f, encoding='utf-8').read() for f in glob.glob(os.path.join(ROOT, 'shared/resources/**/*.json'), recursive=True)}
    lang_path = os.path.join(A, 'lang/en_us.json')
    hay = java + ''.join(v for k, v in jsons.items() if k != lang_path)
    out = []
    # sounds
    sounds = json.loads(jsons.get(os.path.join(A, 'sounds.json'), '{}'))
    named = set()
    for d in sounds.values():
        for x in d.get('sounds', []):
            if isinstance(x, dict) and x.get('type') == 'event':
                continue
            nm = x if isinstance(x, str) else x.get('name', '')
            if nm.startswith(NS + ':'):
                named.add(nm.split(':', 1)[1])
    for f in sorted(glob.glob(os.path.join(A, 'sounds/**/*.ogg'), recursive=True)):
        if os.path.relpath(f, os.path.join(A, 'sounds'))[:-4] not in named:
            out.append(('sound file not in sounds.json', os.path.relpath(f, ROOT)))
    snd_src = strip_comments(open(os.path.join(J, 'registry/ModSounds.java'), encoding='utf-8').read())
    registered = dict((ev, fld) for fld, ev in re.findall(r'(\w+)\s*=\s*register\("([a-z0-9_.]+)"\)', snd_src))
    for ev in sounds:
        if ev not in registered and not (ev.endswith('.step_far') and ev[:-4] in registered):   # (the far footfall layer:
            out.append(('sounds.json event not registered in ModSounds', ev))                    #  client/FootstepFX finds it)
    others = java.replace(snd_src, '')
    for ev, fld in registered.items():
        if not re.search(r'\b' + fld + r'\b', others) and len(re.findall(r'\b' + fld + r'\b', snd_src)) <= 1:
            out.append(('sound event never played', f'ModSounds.{fld} ({ev})'))
    # models and non-entity textures
    for f in sorted(glob.glob(os.path.join(A, 'models/block/**/*.json'), recursive=True)):
        rid = os.path.relpath(f, os.path.join(A, 'models'))[:-5]
        if f'{NS}:{rid}"' not in ''.join(v for k, v in jsons.items() if k != f) and f'"{rid}"' not in java and f'{NS}:{rid}' not in java:
            out.append(('block model nothing uses', os.path.relpath(f, ROOT)))
    for f in sorted(glob.glob(os.path.join(TEX, '**/*.png'), recursive=True)):
        rid = os.path.relpath(f, TEX)[:-4]
        if rid.startswith('entity/'):
            continue
        base = os.path.basename(rid)
        if f'{NS}:{rid}"' in hay or f'textures/{rid}.png' in hay or f'"{base}"' in java or f'{base}.png' in java:
            continue
        if re.search(r'[/"]' + base.split('_')[0] + r'_"\s*\+', java):
            continue                               # built at run time: ".../banner_" + key, tex("menu_" + id)
        out.append(('texture nothing uses', os.path.relpath(f, ROOT)))
    # lang keys
    lang = json.loads(jsons.get(lang_path, '{}'))
    lits = set(STR.findall(java))
    prefixes = [x for x in lits if len(x) > 3 and x.endswith(('.', '_'))]
    auto = set()
    for kind, f, pat in (('item', 'registry/ModItems.java', r'(?:register|\blab)\("([a-z0-9_]+)"'),
                         ('block', 'registry/ModBlocks.java', r'register\("([a-z0-9_]+)"'),
                         ('entity', 'registry/ModEntities.java', r'register\("([a-z0-9_]+)"'),
                         ('effect', 'registry/ModEffects.java', r'register\("([a-z0-9_]+)"')):
        auto |= {f'{kind}.{NS}.{x}' for x in re.findall(pat, open(os.path.join(J, f), encoding='utf-8').read())}
    auto |= {f'block.{NS}.{x}' for x in re.findall(r'^\s+[A-Z_]+\("([a-z_]+)", \d+, \d+, ModSounds',
                                                    open(os.path.join(J, 'lab/MachineKind.java'), encoding='utf-8').read(), re.M)}
    jade = f'config.jade.plugin_{NS}.'                # Jade's own key for each plugin uid: id("dinosaur") ...
    auto |= {jade + x for x in re.findall(r'\bid\("([a-z0-9_/]+)"\)', java)}
    for k in lang:
        if k in auto or k in hay or any(k.startswith(x) for x in prefixes):
            continue
        out.append(('lang key nothing names', k))
    for what, x in out:
        print(f'UNUSED {what}: {x}')
    print(f'{len(out)} unused')


# =====================================================================================================================
def main():
    ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
    ap.add_argument('-s', '--species', help='comma list of model layer names (e.g. triceratops,mosasaurus)')
    ap.add_argument('--tol', type=float, default=0.3, help='contact tolerance for floating parts (model px)')
    ap.add_argument('--no-models', action='store_true')
    ap.add_argument('--no-data', action='store_true')
    ap.add_argument('-v', '--verbose', action='store_true')
    ap.add_argument('--unused', action='store_true', help='only list shipped files and lang keys nothing uses')
    a = ap.parse_args()
    if a.unused:
        check_unused()
        return 0
    req = requested_textures()
    check_requested(req)
    nmodels = 0
    if not a.no_models:
        only = set(a.species.split(',')) if a.species else None
        for mp in sorted(glob.glob(os.path.join(J, 'client/model/*Model.java'))):
            if 'createBodyLayer' not in open(mp).read() or 'm.put(' not in open(mp).read():
                continue
            md = Model(mp)
            if only and md.layer not in only:
                continue
            nmodels += 1
            check_geometry(md, a.tol)
            check_textures(md, req)
    if not a.no_data:
        check_data(req)
    order = {'ERROR': 0, 'WARN': 1, 'INFO': 2}
    shown = [f for f in findings if a.verbose or f[0] != 'INFO']
    times = {}
    for f in shown:
        times[f] = times.get(f, 0) + 1
    for (lv, where, msg), k in sorted(times.items(), key=lambda f: (order[f[0][0]], f[0][1])):
        print(f'{lv:5} {where}: {msg}' + (f'  (x{k})' if k > 1 else ''))
    n = {k: sum(1 for f in findings if f[0] == k) for k in order}
    print(f'\nchecked: {nmodels} models, {len(req)} requested textures, ' + ', '.join(f'{v} {k}' for k, v in COUNTS.items()))
    print(f'{n["ERROR"]} errors, {n["WARN"]} warnings, {n["INFO"]} info')
    return 1 if n['ERROR'] else 0


if __name__ == '__main__':
    sys.exit(main())
