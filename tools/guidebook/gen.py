"""Generates the guidebook's data and pictures from the mod's own sources.

    python3 tools/guidebook/gen.py              # data + every animal's pictures
    python3 tools/guidebook/gen.py --data       # only the data (guidebook/animals.json, layout.json)
    python3 tools/guidebook/gen.py --check      # exit 1 if the data is out of date (no pictures)
    python3 tools/guidebook/gen.py tyrannosaurus_rex ...   # data + only these animals' pictures

Reads: the chapter list of client/HandbookScreen.java (sections, chapters, their icons), the entity attribute
methods (health, attack, armour, speed), the loot tables, genetics/HybridFormulas.java (tier, parents, the "why"
comments), genetics/Reproduction.java, the advancements (which animals have a hatched / tamed stamp),
tools/docs_images (the renders in docs/images/<id>/ and the skin order), sizes.json (true sizes, sizes.py),
curated.py (the words) and tools/lab_art/data.py (the taming lines).

Writes: assets/prehistoricreborn/guidebook/animals.json (per animal), layout.json (every position on the 576 x 320
page, read by the screen and by preview.py) and textures/gui/guidebook/animals/<id>.png (photo, thumbnail, to-scale
sketch, skins) + <id>_popup.png (the big picture). The lang keys come through tools/lab_art/data.py (text.py).
"""
import glob
import json
import math
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
sys.path.insert(0, HERE)
import curated  # noqa: E402
import text  # noqa: E402
from layout import LAYOUT  # noqa: E402

NS = 'prehistoricreborn'
J = os.path.join(ROOT, 'versions/1.21.1/common/src/main/java/com/prehistoricreborn')
ASSETS = os.path.join(ROOT, 'shared/resources/assets', NS)
DATA = os.path.join(ROOT, 'shared/resources/data', NS)
OUT_JSON = os.path.join(ASSETS, 'guidebook')
OUT_TEX = os.path.join(ASSETS, 'textures/gui/guidebook/animals')
DOCS = os.path.join(ROOT, 'docs/images')
GROUPS = ['guide', 'small', 'hunters', 'hybrids', 'fliers', 'horned', 'duckbills', 'sauropods', 'sea']


# ------------------------------------------------------------------------------------------------ sources

def chapters():
    """[(section, chapter id, [icon item ids])] in the book's order, from HandbookScreen's constructor."""
    src = open(os.path.join(J, 'client/HandbookScreen.java')).read()
    ctor = src[src.index('public HandbookScreen()'):src.index('private void section(')]
    out, section = [], ''
    for m in re.finditer(r'section\("(\w+)"\)|chapter\("(\w+)"(.*?)\);', ctor, re.S):
        if m.group(1):
            section = m.group(1)
            continue
        icons = []
        for tok in re.finditer(r'ModItems\.machine\([\w.]*MachineKind\.(\w+)\)|ModItems\.(\w+)\.get\(\)|Items\.(\w+)', m.group(3)):
            if tok.group(1):
                icons.append(f'{NS}:{tok.group(1).lower()}')
            elif tok.group(2):
                icons.append(f'{NS}:{tok.group(2).lower()}')
            else:
                icons.append(f'minecraft:{tok.group(3).lower()}')
        out.append((section, m.group(2), icons))
    return out


def lab_data():
    sys.path.insert(0, os.path.join(ROOT, 'tools/lab_art'))
    import io
    import contextlib
    with contextlib.redirect_stdout(io.StringIO()):
        import data
    return data


def attributes():
    """species id -> {health, attack, armor, speed, flying_speed} from the attribute methods the mod registers."""
    entities = open(os.path.join(J, 'registry/ModEntities.java')).read()
    const_to_id = dict(re.findall(r'(\w+) =\s*ENTITY_TYPES\.register\("(\w+)"', entities))
    methods = {}
    for f in glob.glob(os.path.join(J, 'entity/**/*.java'), recursive=True):
        src = open(f).read()
        cls = os.path.basename(f)[:-5]
        for m in re.finditer(r'static AttributeSupplier\.Builder (\w+)\(\)\s*\{(.*?)\n    \}', src, re.S):
            body = m.group(2)
            base = re.search(r'return\s+(?:[\w.]*\.)?(\w+)\.(\w+)\(\)', body)
            adds = re.findall(r'\.add\(Attributes\.(\w+),\s*([\d.]+)D?\)', body)
            methods[(cls, m.group(1))] = (base.groups() if base else None, adds)

    def resolve(cls, meth, depth=0):
        if depth > 6 or (cls, meth) not in methods:
            return {}
        base, adds = methods[(cls, meth)]
        out = resolve(*base, depth + 1) if base and base[0] != 'Mob' else {}
        for k, v in adds:
            out[k] = float(v)
        return out

    reg = open(os.path.join(J, 'PrehistoricReborn.java')).read()
    out = {}
    for const, cls, meth in re.findall(r'event\.put\(ModEntities\.(\w+)\.get\(\),\s*(?:[\w.]*\.)?(\w+)\.(\w+)\(\)\.build\(\)\)', reg):
        sid = const_to_id.get(const)
        if sid:
            out[sid] = resolve(cls, meth)
    return out


def loot(sid):
    p = os.path.join(DATA, 'loot_table/entities', sid + '.json')
    if not os.path.exists(p):
        return []
    d = json.load(open(p))
    out = []
    for pool in d.get('pools', []):
        for e in pool.get('entries', []):
            if e.get('type') != 'minecraft:item':
                continue
            lo = hi = 1
            for fn in e.get('functions', []):
                if fn.get('function') == 'minecraft:set_count':
                    c = fn['count']
                    if isinstance(c, dict):
                        lo, hi = int(c.get('min', 1)), int(c.get('max', 1))
                    else:
                        lo = hi = int(c)
            item = {'item': e['name'], 'min': lo, 'max': hi}
            if item not in out:
                out.append(item)
    return out


def formulas():
    src = open(os.path.join(J, 'genetics/HybridFormulas.java')).read()
    out = {}
    for m in re.finditer(r'add\("(\w+)", Tier\.(\w+), ([^;]+)\);([^\n]*)', src):
        why = m.group(4).strip()
        why = why[2:].strip() if why.startswith('//') else ''
        out[m.group(1)] = {'tier': m.group(2), 'parents': re.findall(r'"([a-z_:]+)"', m.group(3)), 'why': why}
    return out


def reproduction():
    src = open(os.path.join(J, 'genetics/Reproduction.java')).read()
    return dict(re.findall(r'Map\.entry\("(\w+)", (\w+)\)', src))


def stamps():
    adv = os.path.join(DATA, 'advancement')
    hatched = list(json.load(open(os.path.join(adv, 'genetics/hatch_all.json')))['criteria'])
    tamed = {}
    for rel in ('taming/all_pets', 'taming/stable', 'flight/air_fleet'):
        for c in json.load(open(os.path.join(adv, rel + '.json')))['criteria']:
            tamed.setdefault(c, f'{NS}:{rel}')
    return hatched, tamed


def render_config():
    src = open(os.path.join(ROOT, 'tools/docs_images/render.py')).read()
    ns = {'__name__': 'x', '__file__': os.path.join(ROOT, 'tools/docs_images/render.py')}
    argv = sys.argv
    sys.argv = ['render.py', 'none']
    try:
        exec(compile(src[:src.index('CFG = ALL[SP]')], 'render.py', 'exec'), ns)
    finally:
        sys.argv = argv
    return ns['ALL']


def era_scene(sid, era, group):
    if era == curated.LAB:
        return 'lab'
    e = era.lower()
    if group == 'sea' and any(k in e for k in ('jurassic', 'triassic', 'cretaceous')):
        return 'sea_mesozoic'
    if 'devonian' in e or 'permian' in e:
        return 'paleozoic'
    if 'pleistocene' in e or 'holocene' in e:
        return 'ice' if sid in ('mammoth', 'elasmotherium') else 'cenozoic'
    if any(k in e for k in ('eocene', 'oligocene', 'miocene', 'pliocene', 'paleocene')):
        return 'cenozoic'
    if 'triassic' in e:
        return 'triassic'
    if 'jurassic' in e:
        return 'jurassic'
    return 'cretaceous'


def gauge(v, top, k=0.5):
    """0..20 half-icons: v relative to top on a square-root scale (so small animals still show a few)."""
    if v <= 0:
        return 0
    return max(1, min(20, round(20 * (v / top) ** k)))


# ------------------------------------------------------------------------------------------------ the data

def build(lab):
    chs = chapters()
    attrs = attributes()
    forms = formulas()
    repro = reproduction()
    hatched, tamed = stamps()
    cfg = render_config()
    sizes = json.load(open(os.path.join(HERE, 'sizes.json')))
    lang = json.load(open(os.path.join(ASSETS, 'lang/en_us.json')))
    used_in = {}
    for res, f in forms.items():
        for p in f['parents']:
            if p.startswith(NS + ':'):
                used_in.setdefault(p.split(':')[1], []).append(res)
    top_hp = max(a.get('MAX_HEALTH', 0) for a in attrs.values())
    top_atk = max(a.get('ATTACK_DAMAGE', 0) for a in attrs.values())
    groups = {g: [] for g in GROUPS}
    guide = []
    animals = {}
    problems = []
    for section, cid, icons in chs:
        if cid not in curated.ANIMALS:
            guide.append({'id': cid, 'section': section, 'icons': icons})
            continue
        groups[section].append(cid)
        c = curated.ANIMALS[cid]
        a = attrs.get(cid, {})
        if not a:
            problems.append(f'{cid}: no attributes found')
        f = forms.get(cid)
        if not f:
            problems.append(f'{cid}: no formula')
        name, fstr, tame_line, short = lab.DINOS[cid]
        variants = []
        for v in cfg[cid]['variants']:
            key = f'variant.{NS}.{cid}.{v}'
            if key not in lang and f'{cid}.{v}' in text.VARIANT_NAMES:
                key = f'guidebook.{NS}.variant.{cid}.{v}'
            variants.append({'id': v, 'name': key})
        hp, atk, armor = a.get('MAX_HEALTH', 20), a.get('ATTACK_DAMAGE', 0), a.get('ARMOR', 0)
        speed, fly = a.get('MOVEMENT_SPEED', 0.25), a.get('FLYING_SPEED', 0)
        size = sizes.get(cid, {'length': 1, 'height': 1})
        tk = text.tame_kind(cid, tame_line)
        animals[cid] = {
            'group': section,
            'icons': icons,
            'diet': c['diet'], 'temper': c['temper'], 'scene': era_scene(cid, c['era'], section),
            'facts': len(c['facts']), 'abilities': [ab[0] for ab in c['abilities']],
            'stats': {'health': hp, 'attack': atk, 'armor': armor, 'speed': round(speed, 3), 'flying_speed': round(fly, 3)},
            'gauges': {'health': gauge(hp, top_hp), 'attack': gauge(atk, top_atk), 'armor': min(20, round(armor)),
                       'speed': gauge(max(speed - 0.1, 0.01), 0.35, 0.8)},
            'drops': loot(cid),
            'tame': tk,
            'variants': variants,
            'formula': {'tier': f['tier'], 'parents': f['parents'], 'why': bool(f['why'])} if f else None,
            'used_in': used_in.get(cid, []),
            'reproduction': repro.get(cid, 'SEXUAL'),
            'size': {'length': size['length'], 'height': size['height']},
            'stamps': {'hatched': cid in hatched, 'tamed': tamed.get(cid)},
        }
        for k in (f'entity.{NS}.{cid}',):
            if k not in lang:
                problems.append(f'{cid}: missing lang {k}')
    why = {cid: f['why'] for cid, f in forms.items() if f['why'] and cid in animals}
    return {'groups': groups, 'guide': guide, 'animals': animals}, why, problems


def write_json(path, obj):
    s = json.dumps(obj, indent=1, sort_keys=False) + '\n'
    if not os.path.exists(path) or open(path).read() != s:
        os.makedirs(os.path.dirname(path), exist_ok=True)
        open(path, 'w').write(s)
        return True
    return False


def main():
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    lab = lab_data()
    book, why, problems = build(lab)
    if problems:
        print('\n'.join(problems))
        sys.exit(1)
    if '--check' in sys.argv:
        stale = []
        for path, obj in ((os.path.join(OUT_JSON, 'animals.json'), book), (os.path.join(OUT_JSON, 'layout.json'), LAYOUT)):
            s = json.dumps(obj, indent=1, sort_keys=False) + '\n'
            if not os.path.exists(path) or open(path).read() != s:
                stale.append(path)
        lang = json.load(open(os.path.join(ASSETS, 'lang/en_us.json')))
        want = text.lang(lab.DINOS, lab.INFO)
        miss = [k for k, v in want.items() if lang.get(k) != v]
        for p in stale:
            print('out of date:', os.path.relpath(p, ROOT))
        if miss:
            print(f'{len(miss)} guidebook lang keys out of date (run tools/lab_art/data.py), e.g. {miss[0]}')
        for cid in book['animals']:
            for f in (f'{cid}.png', f'{cid}_popup.png'):
                if not os.path.exists(os.path.join(OUT_TEX, f)):
                    print('missing picture', f)
                    stale.append(f)
        sys.exit(1 if stale or miss else 0)
    write_json(os.path.join(OUT_JSON, 'animals.json'), book)
    write_json(os.path.join(OUT_JSON, 'layout.json'), LAYOUT)
    print(f'guidebook data: {len(book["animals"])} animals, {len(book["guide"])} guide chapters')
    if '--data' in sys.argv:
        return
    import pictures
    ids = args or list(book['animals'])
    pictures.make_all(ids, book['animals'])


if __name__ == '__main__':
    main()
