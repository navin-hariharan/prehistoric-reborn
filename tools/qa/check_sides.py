"""Client / dedicated-server side safety check for Prehistoric Reborn (static; no game needed).

usage:
    python3 tools/qa/check_sides.py            # exit code 1 if there is any ERROR
    python3 tools/qa/check_sides.py -v         # also list the client-only classes and the server entry points

A dedicated server has no net.minecraft.client / com.mojang.blaze3d / NeoForge client classes. A class that the server
loads and that names one of them - in an import, a field or method signature, a lambda, an inner class, a
fully-qualified name in code - fails with NoClassDefFoundError (often only when that code first runs, e.g. when an
entity spawns). This script parses every .java file under src/main/java (comments and string literals removed) and:

1. Splits the mod's classes into CLIENT-ONLY and COMMON:
   client-only = files under com/prehistoricreborn/client/, com/prehistoricreborn/lib/citadel/client/,
   com/prehistoricreborn/compat/jei/ (JEI only loads plugins on the client), and any class marked
   @Mod(dist = Dist.CLIENT), @EventBusSubscriber(value = Dist.CLIENT) or @OnlyIn(Dist.CLIENT) at class level.
   Everything else is common: it may load on a dedicated server.
2. ERROR for every common class that imports or names (fully qualified or by simple name through an import /
   the same package) a client-only vanilla/NeoForge package or one of the mod's client-only classes.
   Allowed: string literals, comments and {@link ...} javadoc (removed before parsing).
3. Transitive closure from the server entry points (@Mod without dist, @EventBusSubscriber without Dist.CLIENT,
   @WailaPlugin): every mod class reachable through references; a client-only class reached is an ERROR with the
   chain that reaches it (this catches the same bugs as 2 but shows how the server gets there).
4. Optional mods: snownee.jade.* may only be named under compat/jade/, mezz.jei.* only under compat/jei/, and no
   class outside compat/ may name a compat class (the plugins are found by Jade / JEI through their annotations,
   so nothing else needs to load them, and a missing optional mod can never break the base mod).
5. @EventBusSubscriber classes: one that names client classes must say value = Dist.CLIENT (covered by 1+2, but
   reported separately so the message says what to do); DistExecutor (removed in NeoForge 1.21) must not be used.
6. Vanilla members that exist only in the client jar of 1.21.1 (a short list of known ones: called from common
   code they throw NoSuchMethodError on a dedicated server) - WARN with file:line. With -v also INFO for client-only
   effects called from common code (Level#playLocalSound: legal, but only meaningful inside client-side code).
7. neoforge.mods.toml (src/main/templates/META-INF): every dependency has a valid type and side; jade / jei are
   type = "optional" (never required: the mod must run without them).
8. Data pack (src/main/resources/data - loaded by the SERVER; one bad file fails a whole /reload or world load with
   errors in the server log): every .json parses; recipes use the 1.21.1 format (result "id", shaped keys match the
   pattern, ingredients name an item or a tag); loot tables have a known type and their item entries name real items;
   tags name real ids (or "#tags"; optional entries may be anything); every block has a block loot table; ids are
   checked against the mod's registries and, when the NeoForge artifacts are found (build/moddev/artifacts, or
   --artifacts DIR), against vanilla's items / blocks / entity types / tags and NeoForge's c: tags.
"""
import argparse
import glob
import json
import os
import zipfile
import re
import sys
from collections import deque

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
SRC = os.path.join(ROOT, 'src', 'main', 'java')
MODS_TOML = os.path.join(ROOT, 'src', 'main', 'templates', 'META-INF', 'neoforge.mods.toml')
MOD_PKG = 'com.prehistoricreborn'

CLIENT_DIRS = ('com/prehistoricreborn/client/', 'com/prehistoricreborn/lib/citadel/client/',
               'com/prehistoricreborn/compat/jei/')
CLIENT_PACKAGES = ('net.minecraft.client.', 'com.mojang.blaze3d.', 'com.mojang.realmsclient.', 'net.minecraft.realms.',
                   'net.neoforged.neoforge.client.')
OPTIONAL = {'snownee.jade.': 'com/prehistoricreborn/compat/jade/', 'mezz.jei.': 'com/prehistoricreborn/compat/jei/'}

# Members of common vanilla classes that are only in the CLIENT jar (Mojang strips them from the server jar):
# (regex on the code, description). Calling them from code that runs on a dedicated server -> NoSuchMethodError.
CLIENT_ONLY_MEMBERS = [
    (r'\.shouldRenderAtSqrDistance\s*\(', 'Entity#shouldRenderAtSqrDistance'),
    (r'\.shouldRender\s*\(\s*[^)]*,[^)]*,[^)]*\)', 'Entity#shouldRender(x,y,z)'),
    (r'\.getViewScale\s*\(', 'Entity#getViewScale'),
    (r'\.setViewScale\s*\(', 'Entity#setViewScale'),
    (r'\.getBoundingBoxForCulling\s*\(', 'Entity#getBoundingBoxForCulling'),
    (r'\.isModelPartShown\s*\(', 'Player#isModelPartShown'),
]
# Client-side-only effects that are legal in common code (they do nothing on a server) - listed with -v, to review that
# each call sits in client-side code (a sound / particle the server never needed to send).
CLIENT_EFFECTS = [
    (r'\.playLocalSound\s*\(', 'Level#playLocalSound (no-op on a server: from server logic use playSound(null, ...))'),
]

KNOWN_ANNOT_CLIENT = re.compile(r'@Mod\s*\([^)]*dist\s*=\s*Dist\.CLIENT|@EventBusSubscriber\s*\([^)]*Dist\.CLIENT'
                                r'|@OnlyIn\s*\(\s*Dist\.CLIENT\s*\)\s*(?:public\s+|final\s+|abstract\s+)*(?:class|interface|enum|record)\b')


def strip_code(text, keep_strings=False):
    """Remove comments, string/char literals and text blocks (or only comments); keep line structure."""
    out = []
    i, n = 0, len(text)
    while i < n:
        c = text[i]
        if text.startswith('//', i):
            j = text.find('\n', i)
            i = n if j < 0 else j
        elif text.startswith('/*', i):
            j = text.find('*/', i + 2)
            j = n if j < 0 else j + 2
            out.append('\n' * text.count('\n', i, j))
            i = j
        elif text.startswith('"""', i):
            j = text.find('"""', i + 3)
            j = n if j < 0 else j + 3
            out.append('""' + '\n' * text.count('\n', i, j))
            i = j
        elif (c == '"' or c == "'") and keep_strings:
            j = i + 1
            while j < n and text[j] != c:
                if text[j] == '\\':
                    j += 1
                j += 1
            out.append(text[i:j + 1])
            i = j + 1
        elif c == '"' or c == "'":
            j = i + 1
            while j < n and text[j] != c:
                if text[j] == '\\':
                    j += 1
                if j < n and text[j] == '\n':
                    break
                j += 1
            out.append(c + c)
            i = j + 1
        else:
            out.append(c)
            i += 1
    return ''.join(out)


class JFile:
    def __init__(self, path):
        self.path = path
        self.rel = os.path.relpath(path, SRC).replace(os.sep, '/')
        with open(path, encoding='utf-8') as f:
            self.raw = f.read()
        self.code = strip_code(self.raw)
        m = re.search(r'^\s*package\s+([\w.]+)\s*;', self.code, re.M)
        self.package = m.group(1) if m else ''
        self.name = os.path.splitext(os.path.basename(path))[0]
        self.fqn = (self.package + '.' if self.package else '') + self.name
        self.imports = []          # (line, name, static, wildcard)
        for mm in re.finditer(r'^\s*import\s+(static\s+)?([\w.]+)(\.\*)?\s*;', self.code, re.M):
            line = self.code.count('\n', 0, mm.start()) + 1
            self.imports.append((line, mm.group(2), bool(mm.group(1)), bool(mm.group(3))))
        body_start = 0
        for mm in re.finditer(r'^\s*(import|package)\b.*;', self.code, re.M):
            body_start = mm.end()
        self.body = self.code[body_start:]
        self.body_offset_lines = self.code.count('\n', 0, body_start)
        self.client = self.rel.startswith(CLIENT_DIRS) or bool(KNOWN_ANNOT_CLIENT.search(self.code))

    def line_of(self, body_index):
        return self.body_offset_lines + self.body.count('\n', 0, body_index) + 1


def load():
    files = []
    for d, _, names in os.walk(SRC):
        for n in sorted(names):
            if n.endswith('.java'):
                files.append(JFile(os.path.join(d, n)))
    files.sort(key=lambda f: f.rel)
    return files


DATA = os.path.join(ROOT, 'src', 'main', 'resources', 'data')
JAVA = os.path.join(SRC, 'com', 'prehistoricreborn')


def vanilla_ids(artifacts):
    """(items, blocks, entities, {registry: tags}) of vanilla + NeoForge, or None if the jars are not found."""
    dirs = [artifacts] if artifacts else [os.path.join(ROOT, 'build', 'moddev', 'artifacts'),
                                          '/mnt/user-data/uploads/PrehistoricReborn/build/moddev/artifacts']
    for d in dirs:
        extra = sorted(glob.glob(os.path.join(d or '', 'neoforge-*-client-extra*.jar')))
        srcs = sorted(glob.glob(os.path.join(d or '', 'neoforge-*-sources.jar')))
        if extra and srcs:
            break
    else:
        return None
    items, blocks, ents, tags = set(), set(), set(), {}
    with zipfile.ZipFile(extra[-1]) as z:
        lang = json.loads(z.read('assets/minecraft/lang/en_us.json'))
        names = z.namelist()
    for k in lang:
        parts = k.split('.')
        if len(parts) == 3 and parts[1] == 'minecraft':
            if parts[0] == 'item':
                items.add('minecraft:' + parts[2])
            elif parts[0] == 'block':
                blocks.add('minecraft:' + parts[2])
            elif parts[0] == 'entity':
                ents.add('minecraft:' + parts[2])
    for n in names:
        if n.startswith('assets/minecraft/models/item/') and n.endswith('.json'):
            items.add('minecraft:' + n[len('assets/minecraft/models/item/'):-5])
        if n.startswith('assets/minecraft/blockstates/') and n.endswith('.json'):
            blocks.add('minecraft:' + n[len('assets/minecraft/blockstates/'):-5])
    with zipfile.ZipFile(srcs[-1]) as z:
        names += z.namelist()
    for n in names:
        m = re.match(r'data/([a-z0-9_.-]+)/tags/((?:worldgen/)?[a-z_]+)/(.+)\.json$', n)
        if m:
            tags.setdefault(m.group(2), set()).add(f'{m.group(1)}:{m.group(3)}')
    return items, blocks, ents, tags


def check_data(artifacts, errors, warns):
    def rel(path):
        return os.path.relpath(path, ROOT)

    def src(name):
        p = os.path.join(JAVA, 'registry', name)
        return strip_code(open(p, encoding='utf-8').read(), keep_strings=True) if os.path.exists(p) else ''

    if not os.path.isdir(DATA):
        return
    ns = 'prehistoricreborn'
    machines = re.findall(r'^\s+[A-Z_]+\("([a-z_]+)", \d+, \d+, ModSounds',
                          open(os.path.join(JAVA, 'lab', 'MachineKind.java'), encoding='utf-8').read(), re.M)
    blocks = set(re.findall(r'BLOCKS\.register\("([a-z0-9_]+)"', src('ModBlocks.java'))) | set(machines)
    items = set(re.findall(r'ITEMS\.register\("([a-z0-9_]+)"', src('ModItems.java'))) | \
        set(re.findall(r'\blab\("([a-z0-9_]+)"', src('ModItems.java'))) | set(machines)
    ents = set(re.findall(r'ENTITY_TYPES\.register\("([a-z0-9_]+)"', src('ModEntities.java')))
    mod = {'item': {f'{ns}:{x}' for x in items}, 'block': {f'{ns}:{x}' for x in blocks},
           'entity_type': {f'{ns}:{x}' for x in ents}}
    van = vanilla_ids(artifacts)
    if van is None:
        warns.append('vanilla ids not checked (no neoforge-*-sources.jar / client-extra jar found; pass --artifacts DIR)')
    known_tags = {}
    for path in glob.glob(os.path.join(DATA, '*', 'tags', '**', '*.json'), recursive=True):
        r = os.path.relpath(path, DATA).replace(os.sep, '/')
        m = re.match(r'([^/]+)/tags/((?:worldgen/)?[a-z_]+)/(.+)\.json$', r)
        if m:
            known_tags.setdefault(m.group(2), set()).add(f'{m.group(1)}:{m.group(3)}')
    if van:
        for k, v in van[3].items():
            known_tags.setdefault(k, set()).update(v)

    def known(kind, ident):
        if ':' not in ident:
            ident = 'minecraft:' + ident
        if ident.startswith(ns + ':'):
            return ident in mod.get(kind, ())
        if not ident.startswith('minecraft:'):
            return True                                   # another mod's id (optional entries only, see below)
        if van is None:
            return True
        return ident in {'item': van[0], 'block': van[1], 'entity_type': van[2]}.get(kind, {ident})

    def tag_known(kind, ident):
        ident = ident.lstrip('#')
        if ':' not in ident:
            ident = 'minecraft:' + ident
        if van is None and not ident.startswith(ns + ':'):
            return True
        return ident in known_tags.get(kind, ())

    n_json = 0
    for path in sorted(glob.glob(os.path.join(DATA, '**', '*.json'), recursive=True)):
        n_json += 1
        try:
            js = json.load(open(path, encoding='utf-8'))
        except ValueError as e:
            errors.append(f'{rel(path)}: invalid JSON ({e})')
            continue
        r = os.path.relpath(path, DATA).replace(os.sep, '/')
        # ---- tags
        m = re.match(r'([^/]+)/tags/((?:worldgen/)?[a-z_]+)/(.+)\.json$', r)
        if m:
            kind = m.group(2)
            for v in js.get('values', []):
                opt = isinstance(v, dict) and v.get('required') is False
                ident = v['id'] if isinstance(v, dict) else v
                if opt:
                    continue
                if ident.startswith('#'):
                    if not tag_known(kind, ident):
                        errors.append(f'{rel(path)}: required tag {ident} does not exist (mark it "required": false or fix it)')
                elif kind in ('item', 'block', 'entity_type') and not known(kind, ident):
                    errors.append(f'{rel(path)}: {ident} is not a registered {kind}')
                elif ':' in ident and not ident.startswith(('minecraft:', ns + ':')):
                    errors.append(f'{rel(path)}: {ident} is another mod\'s id - make the entry {{"id": ..., "required": false}}')
            continue
        # ---- recipes
        if '/recipe/' in '/' + r:
            t = js.get('type', '')
            res = js.get('result')
            if t in ('minecraft:crafting_shaped', 'minecraft:crafting_shapeless', 'minecraft:smelting', 'minecraft:blasting',
                     'minecraft:smoking', 'minecraft:campfire_cooking', 'minecraft:stonecutting'):
                if not isinstance(res, dict) or 'id' not in res or 'item' in res:
                    errors.append(f'{rel(path)}: result must be {{"id": ..., "count": n}} in 1.21.1 (not "item")')
                elif not known('item', res['id']):
                    errors.append(f'{rel(path)}: result {res["id"]} is not an item')
            else:
                warns.append(f'{rel(path)}: recipe type {t} not checked')
            ings = []
            if t == 'minecraft:crafting_shaped':
                pat = js.get('pattern', [])
                keys = js.get('key', {})
                used = set(''.join(pat)) - {' '}
                if used != set(keys):
                    errors.append(f'{rel(path)}: pattern symbols {sorted(used)} != key symbols {sorted(keys)}')
                if len({len(row) for row in pat}) > 1 or not pat or len(pat) > 3 or max(len(x) for x in pat) > 3:
                    errors.append(f'{rel(path)}: pattern rows must be 1-3 equally long strings')
                ings = list(keys.values())
            elif t == 'minecraft:crafting_shapeless':
                ings = js.get('ingredients', [])
                if not 1 <= len(ings) <= 9:
                    errors.append(f'{rel(path)}: shapeless recipe with {len(ings)} ingredients')
            elif 'ingredient' in js:
                ings = [js['ingredient']]
            for ing in ings:
                for alt in (ing if isinstance(ing, list) else [ing]):
                    if 'item' in alt:
                        if not known('item', alt['item']):
                            errors.append(f'{rel(path)}: ingredient {alt["item"]} is not an item')
                    elif 'tag' in alt:
                        if not tag_known('item', alt['tag']):
                            errors.append(f'{rel(path)}: ingredient tag #{alt["tag"]} does not exist')
                    elif alt.get('type', '').startswith('neoforge:'):
                        pass
                    else:
                        errors.append(f'{rel(path)}: ingredient {alt} names no item / tag')
            continue
        # ---- loot tables
        if '/loot_table/' in '/' + r:
            t = js.get('type', '')
            if t not in ('minecraft:block', 'minecraft:entity', 'minecraft:gift', 'minecraft:chest', 'minecraft:fishing',
                         'minecraft:archaeology', 'minecraft:equipment', 'minecraft:generic', 'minecraft:empty',
                         'minecraft:selector', 'minecraft:barter', 'minecraft:shearing', 'minecraft:vault'):
                errors.append(f'{rel(path)}: unknown loot table type {t!r}')

            def walk(o):
                if isinstance(o, dict):
                    if o.get('type') == 'minecraft:item' and 'name' in o and not known('item', o['name']):
                        errors.append(f'{rel(path)}: loot entry {o["name"]} is not an item')
                    if o.get('type') == 'minecraft:tag' and 'name' in o and not tag_known('item', o['name']):
                        errors.append(f'{rel(path)}: loot tag #{o["name"]} does not exist')
                    if o.get('type') == 'minecraft:loot_table' and isinstance(o.get('value'), str):
                        lt = o['value']
                        lns, lp = lt.split(':', 1) if ':' in lt else ('minecraft', lt)
                        if lns == ns and not os.path.exists(os.path.join(DATA, ns, 'loot_table', lp + '.json')):
                            errors.append(f'{rel(path)}: loot table {lt} does not exist')
                    for v in o.values():
                        walk(v)
                elif isinstance(o, list):
                    for v in o:
                        walk(v)
            walk(js)
            continue
    # every block drops something (or deliberately nothing: an empty block loot table)
    for b in sorted(blocks):
        if not os.path.exists(os.path.join(DATA, ns, 'loot_table', 'blocks', b + '.json')):
            errors.append(f'block {ns}:{b} has no loot table (data/{ns}/loot_table/blocks/{b}.json)')
    # loot tables nothing can use
    for path in glob.glob(os.path.join(DATA, ns, 'loot_table', 'blocks', '*.json')):
        b = os.path.splitext(os.path.basename(path))[0]
        if b not in blocks:
            warns.append(f'{rel(path)}: no block {ns}:{b}')
    for path in glob.glob(os.path.join(DATA, ns, 'loot_table', 'entities', '*.json')):
        e = os.path.splitext(os.path.basename(path))[0]
        if e not in ents:
            warns.append(f'{rel(path)}: no entity type {ns}:{e}')
    check_data.counts = (n_json, len(blocks), len(items), len(ents), van is not None)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('-v', '--verbose', action='store_true')
    ap.add_argument('--artifacts', help='folder with neoforge-*-sources.jar and neoforge-*-client-extra*.jar (vanilla ids)')
    args = ap.parse_args()

    files = load()
    by_fqn = {f.fqn: f for f in files}
    by_pkg = {}
    for f in files:
        by_pkg.setdefault(f.package, []).append(f)
    client = {f.fqn for f in files if f.client}
    errors, warns = [], []

    fq_re = re.compile(r'\b((?:net|com|snownee|mezz)\.[a-z_][\w]*(?:\.[a-z_][\w]*)*\.[A-Z]\w*)')

    deps = {}           # fqn -> {dep fqn: line}
    for f in files:
        d = {}
        # imports
        for line, name, static, wild in f.imports:
            target = name
            if static:                       # import static a.b.C.member -> a.b.C
                target = name.rsplit('.', 1)[0]
            if wild and not static:
                for g in by_pkg.get(name, []):
                    d.setdefault(g.fqn, line)
                ext = name + '.'
            else:
                ext = target
                # nested class import a.b.C.Inner -> a.b.C
                while target not in by_fqn and '.' in target and target.rsplit('.', 1)[1][:1].isupper() \
                        and target.rsplit('.', 1)[0].rsplit('.', 1)[-1][:1].isupper():
                    target = target.rsplit('.', 1)[0]
                if target in by_fqn:
                    d.setdefault(target, line)
            if not f.client:
                chk = ext if ext.endswith('.') else ext + '.'
                for p in CLIENT_PACKAGES:
                    if chk.startswith(p):
                        errors.append(f'{f.rel}:{line}: common class imports client-only {name}')
                for p, allowed in OPTIONAL.items():
                    if chk.startswith(p) and not f.rel.startswith(allowed):
                        errors.append(f'{f.rel}:{line}: optional-mod class {name} named outside {allowed}')
        # fully qualified names in code
        for mm in fq_re.finditer(f.body):
            name = mm.group(1)
            line = f.line_of(mm.start())
            t = name
            while t not in by_fqn and t.count('.') > 2 and t.rsplit('.', 1)[0].rsplit('.', 1)[-1][:1].isupper():
                t = t.rsplit('.', 1)[0]
            if t in by_fqn:
                d.setdefault(t, line)
            if not f.client:
                for p in CLIENT_PACKAGES:
                    if (name + '.').startswith(p):
                        errors.append(f'{f.rel}:{line}: common class names client-only {name}')
                for p, allowed in OPTIONAL.items():
                    if name.startswith(p) and not f.rel.startswith(allowed):
                        errors.append(f'{f.rel}:{line}: optional-mod class {name} named outside {allowed}')
        # same-package simple names
        tokens = set(re.findall(r'\b([A-Z]\w*)\b', f.body))
        for g in by_pkg.get(f.package, []):
            if g is not f and g.name in tokens:
                mm = re.search(r'\b%s\b' % re.escape(g.name), f.body)
                d.setdefault(g.fqn, f.line_of(mm.start()))
        d.pop(f.fqn, None)
        deps[f.fqn] = d

    # 2. direct references from common classes to mod client classes
    for f in files:
        if f.client:
            continue
        for dep, line in sorted(deps[f.fqn].items(), key=lambda kv: kv[1]):
            if dep in client:
                errors.append(f'{f.rel}:{line}: common class references client-only {dep}')
            if '.compat.' in dep and '.compat.' not in f.fqn:
                errors.append(f'{f.rel}:{line}: references compat class {dep} (load it only through Jade/JEI)')

    # 3. closure from server entry points
    entries = []
    for f in files:
        if f.client:
            continue
        if re.search(r'@Mod\s*\(', f.code) or re.search(r'@EventBusSubscriber\b', f.code) or re.search(r'@WailaPlugin\b', f.code):
            entries.append(f.fqn)
    seen = {e: None for e in entries}
    q = deque(entries)
    while q:
        c = q.popleft()
        for dep in deps.get(c, {}):
            if dep not in seen:
                seen[dep] = c
                q.append(dep)
    reached_client = [c for c in seen if c in client]
    for c in sorted(reached_client):
        chain = [c]
        while seen[chain[-1]] is not None:
            chain.append(seen[chain[-1]])
        errors.append('server can load client-only ' + c + ' via ' + ' <- '.join(reversed(chain)))
    unreached = sorted(f.fqn for f in files if not f.client and f.fqn not in seen)

    # 5. EventBusSubscriber / DistExecutor
    for f in files:
        for mm in re.finditer(r'\bDistExecutor\b', f.code):
            errors.append(f'{f.rel}:{f.code.count(chr(10), 0, mm.start()) + 1}: DistExecutor (removed in NeoForge 1.21) - use a dist=CLIENT @Mod class or FMLEnvironment.dist')
        for mm in re.finditer(r'@EventBusSubscriber\b(\s*\([^)]*\))?', f.code):
            if 'Dist.CLIENT' not in (mm.group(1) or '') and f.rel.startswith(CLIENT_DIRS):
                errors.append(f'{f.rel}:{f.code.count(chr(10), 0, mm.start()) + 1}: client-package @EventBusSubscriber without value = Dist.CLIENT')

    # 6. client-only vanilla members called from common code (skip overrides: "public ... name(" declarations)
    for f in files:
        if f.client:
            continue
        for rx, desc in CLIENT_ONLY_MEMBERS:
            for mm in re.finditer(rx, f.body):
                line_text = f.body[f.body.rfind('\n', 0, mm.start()) + 1: f.body.find('\n', mm.start())]
                if re.match(r'\s*(@\w+\s*)*(public|protected|private)\b', line_text):
                    continue
                if mm.group(0).startswith('.animateTick') and 'super.animateTick' in line_text:
                    continue
                warns.append(f'{f.rel}:{f.line_of(mm.start())}: calls {desc} from a common class - make sure it only runs on the client')

    infos = []
    for f in files:
        if f.client:
            continue
        for rx, desc in CLIENT_EFFECTS:
            for mm in re.finditer(rx, f.body):
                infos.append(f'{f.rel}:{f.line_of(mm.start())}: {desc}')

    # 7. mods.toml
    if os.path.exists(MODS_TOML):
        toml = open(MODS_TOML, encoding='utf-8').read()
        for block in re.split(r'\n(?=\[\[)', toml):
            if not block.startswith('[[dependencies'):
                continue
            mid = re.search(r'modId\s*=\s*"([^"]+)"', block)
            typ = re.search(r'type\s*=\s*"([^"]+)"', block)
            side = re.search(r'side\s*=\s*"([^"]+)"', block)
            mid = mid.group(1) if mid else '?'
            if not typ or typ.group(1) not in ('required', 'optional', 'incompatible', 'discouraged'):
                errors.append(f'neoforge.mods.toml: dependency {mid}: missing/invalid type')
            if not side or side.group(1) not in ('BOTH', 'CLIENT', 'SERVER'):
                errors.append(f'neoforge.mods.toml: dependency {mid}: missing/invalid side')
            if mid in ('jade', 'jei') and typ and typ.group(1) != 'optional':
                errors.append(f'neoforge.mods.toml: {mid} must be type = "optional"')
            if re.search(r'mandatory\s*=', block):
                errors.append(f'neoforge.mods.toml: dependency {mid}: "mandatory" is the old Forge key - use type')
        if re.search(r'^\s*\[\[mixins\]\]', toml, re.M):
            warns.append('neoforge.mods.toml declares mixins - check their client/server lists by hand')
    else:
        warns.append('no src/main/templates/META-INF/neoforge.mods.toml')

    check_data(args.artifacts, errors, warns)

    n_common = sum(1 for f in files if not f.client)
    print(f'check_sides: {len(files)} classes ({len(client)} client-only, {n_common} common); '
          f'{len(entries)} server entry points reach {sum(1 for c in seen if c not in client)} common classes')
    if args.verbose:
        print('server entry points:', ', '.join(sorted(entries)))
        print('common classes not reached from an entry point (still checked):', len(unreached))
        for u in unreached:
            print('   ', u)
    if args.verbose:
        for i in sorted(set(infos)):
            print('INFO ', i)
    for w in sorted(set(warns)):
        print('WARN ', w)
    for e in sorted(set(errors)):
        print('ERROR', e)
    c = getattr(check_data, 'counts', None)
    if c:
        print(f'data: {c[0]} json files; {c[1]} blocks, {c[2]} items, {c[3]} entity types; vanilla ids checked: {c[4]}')
    print(f'{len(set(errors))} errors, {len(set(warns))} warnings')
    return 1 if errors else 0


if __name__ == '__main__':
    sys.exit(main())
