"""Client / dedicated-server side safety check for Prehistoric Reborn (static; no game needed).

usage:
    python3 tools/qa/check_sides.py            # exit code 1 if there is any ERROR
    python3 tools/qa/check_sides.py -v         # also list the client-only classes and the server entry points

A dedicated server has no net.minecraft.client / com.mojang.blaze3d / NeoForge client classes. A class that the server
loads and that names one of them - in an import, a field or method signature, a lambda, an inner class, a
fully-qualified name in code - fails with NoClassDefFoundError (often only when that code first runs, e.g. when an
entity spawns). This script parses every .java file of the common code (versions/<mc>/common/src/main/java) and of each
loader module (versions/<mc>/neoforge|fabric|forge/src/main/java; comments and string literals removed). Each loader is checked as what ships
in its jar: the common code (minus the per-loader classes it replaces) + the module. It:

0. Multi-loader rules: the common code names no loader API (net.neoforged / net.minecraftforge / net.fabricmc / fuzs /
   mixin) - not even for its config (the mod's own config.ConfigSpec); a loader module names no other loader's API;
   META-INF/services name existing classes.

1. Splits the mod's classes into CLIENT-ONLY and COMMON:
   client-only = files under com/prehistoricreborn/client/, com/prehistoricreborn/lib/citadel/client/,
   com/prehistoricreborn/compat/jei/ (JEI only loads plugins on the client), the loader modules' .../client/ packages
   (and the Fabric client mixins, listed under "client" in the mixin config), and any class marked
   @Mod(dist = Dist.CLIENT), @EventBusSubscriber(value = Dist.CLIENT) or @OnlyIn(Dist.CLIENT) at class level.
   Everything else is common: it may load on a dedicated server.
2. ERROR for every common class that imports or names (fully qualified or by simple name through an import /
   the same package) a client-only vanilla/NeoForge package or one of the mod's client-only classes.
   Allowed: string literals, comments and {@link ...} javadoc (removed before parsing).
3. Transitive closure from the server entry points (@Mod without dist, @EventBusSubscriber without Dist.CLIENT,
   @WailaPlugin, the Fabric "main" / "jade" entrypoints and common mixins, the META-INF/services implementations, the
   common PrehistoricReborn): every mod class reachable through references; a client-only class reached is an ERROR
   with the chain that reaches it (this catches the same bugs as 2 but shows how the server gets there). A reference on
   a line guarded by "if (FMLEnvironment.dist == Dist.CLIENT)" (Forge's client bootstrap) is not followed: the JVM only
   loads that class when the guarded call runs.
4. Optional mods: snownee.jade.* may only be named under compat/jade/, mezz.jei.* only under compat/jei/, and no
   class outside compat/ may name a compat class (the plugins are found by Jade / JEI through their annotations,
   so nothing else needs to load them, and a missing optional mod can never break the base mod).
5. @EventBusSubscriber classes: one that names client classes must say value = Dist.CLIENT (covered by 1+2, but
   reported separately so the message says what to do); DistExecutor (removed in NeoForge 1.21) must not be used.
6. Vanilla members that exist only in the client jar of 1.21.1 (a short list of known ones: called from common
   code they throw NoSuchMethodError on a dedicated server) - WARN with file:line. With -v also INFO for client-only
   effects called from common code (Level#playLocalSound: legal, but only meaningful inside client-side code).
7. Metadata: neoforge/src/main/templates/META-INF/neoforge.mods.toml (every dependency has a valid type and side;
   jade / jei are type = "optional"), forge/.../META-INF/mods.toml (mandatory / side; jade / jei mandatory = false) and
   fabric/src/main/templates/fabric.mod.json (entrypoint and mixin classes exist; jade / jei never in "depends").
8. Data pack (shared/resources/data - loaded by the SERVER; one bad file fails a whole /reload or world load with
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
# the Minecraft version checked: versions/<MC>/ (its common/ and loader modules); env PR_MC (default 1.21.1)
MC = os.environ.get('PR_MC', '1.21.1')
# PR_VROOT: check another tree laid out like versions/<mc>/ (tools/multiversion/check_group.py: a version group's
# preprocessed sources)
VROOT = os.environ.get('PR_VROOT') or os.path.join(ROOT, 'versions', MC)
SRC = os.path.join(VROOT, 'common', 'src', 'main', 'java')
SHARED = os.path.join(ROOT, 'shared', 'resources')
MODS_TOML = os.path.join(VROOT, 'neoforge', 'src', 'main', 'templates', 'META-INF', 'neoforge.mods.toml')
FORGE_TOML = os.path.join(VROOT, 'forge', 'src', 'main', 'templates', 'META-INF', 'mods.toml')
FABRIC_JSON = os.path.join(VROOT, 'fabric', 'src', 'main', 'templates', 'fabric.mod.json')
LOADERS = ('neoforge', 'fabric', 'forge')
# classes every loader module has its own copy of (the common copy is only for compiling the common code)
PER_LOADER = ('com/prehistoricreborn/platform/PartEntityBase.java', 'com/prehistoricreborn/platform/MultipartAnimal.java')
# loader APIs (rule 0): what each module may name
LOADER_API = {'neoforge': ('net.neoforged.',), 'forge': ('net.minecraftforge.',),
              'fabric': ('net.fabricmc.', 'org.spongepowered.')}
COMMON_ALLOWED_API = ()
MOD_PKG = 'com.prehistoricreborn'

CLIENT_DIRS = ('com/prehistoricreborn/client/', 'com/prehistoricreborn/lib/citadel/client/',
               'com/prehistoricreborn/compat/jei/', 'com/prehistoricreborn/neoforge/client/',
               'com/prehistoricreborn/fabric/client/', 'com/prehistoricreborn/fabric/mixin/client/',
               'com/prehistoricreborn/forge/client/')
CLIENT_PACKAGES = ('net.minecraft.client.', 'com.mojang.blaze3d.', 'com.mojang.realmsclient.', 'net.minecraft.realms.',
                   'net.neoforged.neoforge.client.', 'net.minecraftforge.client.', 'net.fabricmc.fabric.api.client.')
# packages under a client package that are on the dedicated server too (Forge's item / block client-extension
# interfaces, which Forge's items name in initializeClient)
NOT_CLIENT_PACKAGES = ('net.minecraftforge.client.extensions.common.',)


def is_client_name(name):
    name = name if name.endswith('.') else name + '.'
    return any(name.startswith(p) for p in CLIENT_PACKAGES) and not any(name.startswith(p) for p in NOT_CLIENT_PACKAGES)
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
    def __init__(self, path, module='common', src=SRC):
        self.path = path
        self.module = module
        self.rel = os.path.relpath(path, src).replace(os.sep, '/')
        self.shown = os.path.relpath(path, ROOT).replace(os.sep, '/') if module != 'common' else self.rel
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


def load(module='common'):
    src = SRC if module == 'common' else os.path.join(VROOT, module, 'src', 'main', 'java')
    files = []
    for d, _, names in os.walk(src):
        for n in sorted(names):
            if n.endswith('.java'):
                files.append(JFile(os.path.join(d, n), module, src))
    files.sort(key=lambda f: f.rel)
    return files


DATA = os.path.join(SHARED, 'data')
JAVA = os.path.join(SRC, 'com', 'prehistoricreborn')


def vanilla_ids(artifacts):
    """(items, blocks, entities, {registry: tags}) of vanilla + NeoForge, or None if the jars are not found."""
    dirs = [artifacts] if artifacts else [os.path.join(VROOT, 'common', 'build', 'moddev', 'artifacts'),
                                          os.path.join(VROOT, 'neoforge', 'build', 'moddev', 'artifacts'),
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


def services(loader):
    """The META-INF/services implementations of a loader module (loaded by ServiceLoader on both sides)."""
    d = os.path.join(VROOT, loader, 'src', 'main', 'resources', 'META-INF', 'services')
    out = []
    for p in glob.glob(os.path.join(d, '*')):
        out += [l.strip() for l in open(p, encoding='utf-8') if l.strip() and not l.startswith('#')]
    return out


def fabric_entries(loader):
    """Fabric: the server-side entrypoints and the common (non-client) mixins."""
    if loader != 'fabric' or not os.path.exists(FABRIC_JSON):
        return []
    js = json.load(open(FABRIC_JSON, encoding='utf-8'))
    out = []
    for key, values in js.get('entrypoints', {}).items():
        if key not in ('client', 'jei_mod_plugin'):              # (JEI only loads its plugins on the client)
            out += [v if isinstance(v, str) else v.get('value', '') for v in values]
    for cfg in js.get('mixins', []):
        path = os.path.join(VROOT, 'fabric', 'src', 'main', 'resources', cfg if isinstance(cfg, str) else cfg.get('config', ''))
        if os.path.exists(path):
            mj = json.load(open(path, encoding='utf-8'))
            out += [mj['package'] + '.' + m for m in mj.get('mixins', [])]
    return out


def analyze(files, extra_entries, errors, warns, infos):
    """Rules 1-6 on one set of classes (the common code, or the common code + one loader module)."""

    by_fqn = {f.fqn: f for f in files}
    by_pkg = {}
    for f in files:
        by_pkg.setdefault(f.package, []).append(f)
    client = {f.fqn for f in files if f.client}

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
                if is_client_name(chk):
                    errors.append(f'{f.shown}:{line}: common class imports client-only {name}')
                for p, allowed in OPTIONAL.items():
                    if chk.startswith(p) and not f.rel.startswith(allowed):
                        errors.append(f'{f.shown}:{line}: optional-mod class {name} named outside {allowed}')
        # fully qualified names in code
        guarded = {f.line_of(g.start()) for g in re.finditer(r'if\s*\(\s*FMLEnvironment\.dist\s*==\s*Dist\.CLIENT\s*\)', f.body)}
        for mm in fq_re.finditer(f.body):
            name = mm.group(1)
            line = f.line_of(mm.start())
            if line in guarded:
                continue
            t = name
            while t not in by_fqn and t.count('.') > 2 and t.rsplit('.', 1)[0].rsplit('.', 1)[-1][:1].isupper():
                t = t.rsplit('.', 1)[0]
            if t in by_fqn:
                d.setdefault(t, line)
            if not f.client:
                # "// side-ok: <why>" on the line: a deliberate, explained exception (e.g. an INTERFACE as a return type:
                # the verifier treats interfaces as Object, so the server never loads it)
                raw_lines = f.raw.split('\n')                   # (f.body has the comments stripped)
                side_ok = '// side-ok:' in raw_lines[line - 1] if 0 < line <= len(raw_lines) else False
                if is_client_name(name + '.') and not side_ok:
                    errors.append(f'{f.shown}:{line}: common class names client-only {name}')
                for p, allowed in OPTIONAL.items():
                    if name.startswith(p) and not f.rel.startswith(allowed):
                        errors.append(f'{f.shown}:{line}: optional-mod class {name} named outside {allowed}')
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
                errors.append(f'{f.shown}:{line}: common class references client-only {dep}')
            if '.compat.' in dep and '.compat.' not in f.fqn:
                errors.append(f'{f.shown}:{line}: references compat class {dep} (load it only through Jade/JEI)')

    # 3. closure from server entry points
    entries = []
    for f in files:
        if f.client:
            continue
        if re.search(r'@Mod\s*\(', f.code) or re.search(r'@EventBusSubscriber\b', f.code) or re.search(r'@WailaPlugin\b', f.code):
            entries.append(f.fqn)
    entries += [e for e in extra_entries if e in by_fqn and e not in entries]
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
            errors.append(f'{f.shown}:{f.code.count(chr(10), 0, mm.start()) + 1}: DistExecutor (removed in NeoForge 1.21) - use a dist=CLIENT @Mod class or FMLEnvironment.dist')
        for mm in re.finditer(r'@EventBusSubscriber\b(\s*\([^)]*\))?', f.code):
            if 'Dist.CLIENT' not in (mm.group(1) or '') and f.rel.startswith(CLIENT_DIRS):
                errors.append(f'{f.shown}:{f.code.count(chr(10), 0, mm.start()) + 1}: client-package @EventBusSubscriber without value = Dist.CLIENT')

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
                warns.append(f'{f.shown}:{f.line_of(mm.start())}: calls {desc} from a common class - make sure it only runs on the client')

    for f in files:
        if f.client:
            continue
        for rx, desc in CLIENT_EFFECTS:
            for mm in re.finditer(rx, f.body):
                infos.append(f'{f.shown}:{f.line_of(mm.start())}: {desc}')
    return client, entries, seen, unreached


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('-v', '--verbose', action='store_true')
    ap.add_argument('--artifacts', help='folder with neoforge-*-sources.jar and neoforge-*-client-extra*.jar (vanilla ids)')
    args = ap.parse_args()
    errors, warns, infos = [], [], []
    common = load()
    # the common code alone: it may only name vanilla, NeoForge's config classes and the optional mods' APIs
    for f in common:
        for line, name, static, wild in f.imports:
            for loader, apis in LOADER_API.items():
                if name.startswith(apis) and not name.startswith(COMMON_ALLOWED_API):
                    errors.append(f'{f.rel}:{line}: the common code names {name} ({loader} API) - put it in the {loader} module')
        for mm in re.finditer(r'\b((?:net\.neoforged|net\.minecraftforge|net\.fabricmc|fuzs|org\.spongepowered)\.[\w.]+)', f.body):
            if not mm.group(1).startswith(COMMON_ALLOWED_API):
                errors.append(f'{f.rel}:{f.line_of(mm.start())}: the common code names {mm.group(1)} - loader APIs belong in the loader modules')
    client, entries, seen, unreached = analyze(common, ['com.prehistoricreborn.PrehistoricReborn'], errors, warns, infos)
    files = common
    loaders_checked = []
    loader_summary = []
    for loader in LOADERS:
        mod = load(loader)
        if not mod:
            warns.append(f'no {loader}/src/main/java')
            continue
        loaders_checked.append(loader)
        for f in mod:
            for line, name, static, wild in f.imports:
                for other, apis in LOADER_API.items():
                    if other != loader and name.startswith(apis) and not name.startswith(COMMON_ALLOWED_API):
                        errors.append(f'{f.shown}:{line}: the {loader} module names {name} ({other} API)')
        shipped = [f for f in common if f.rel not in PER_LOADER] + mod
        missing = [p for p in PER_LOADER if p not in {f.rel for f in mod}]
        for p in missing:
            errors.append(f'{loader}: no {loader} copy of the per-loader class {p}')
        extra = ['com.prehistoricreborn.PrehistoricReborn'] + services(loader) + fabric_entries(loader)
        lc, le, ls, lu = analyze(shipped, extra, errors, warns, infos)
        loader_summary.append(f'{loader}: {len(shipped)} classes ({len(lc)} client-only); {len(le)} server entry points reach '
                              f'{sum(1 for c in ls if c not in lc)} common classes')
    for loader in loaders_checked:
        for impl in services(loader):
            if not os.path.exists(os.path.join(VROOT, loader, 'src', 'main', 'java', *impl.split('.')) + '.java'):
                errors.append(f'{loader}: META-INF/services names {impl}, which does not exist')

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
        warns.append('no neoforge/src/main/templates/META-INF/neoforge.mods.toml')
    if os.path.exists(FORGE_TOML):
        toml = open(FORGE_TOML, encoding='utf-8').read()
        for block in re.split(r'\n(?=\[\[)', toml):
            if not block.startswith('[[dependencies'):
                continue
            mid = re.search(r'modId\s*=\s*"([^"]+)"', block)
            mand = re.search(r'mandatory\s*=\s*(true|false)', block)
            side = re.search(r'side\s*=\s*"([^"]+)"', block)
            mid = mid.group(1) if mid else '?'
            if not mand:
                errors.append(f'forge mods.toml: dependency {mid}: missing mandatory = true|false')
            if not side or side.group(1) not in ('BOTH', 'CLIENT', 'SERVER'):
                errors.append(f'forge mods.toml: dependency {mid}: missing/invalid side')
            if mid in ('jade', 'jei') and mand and mand.group(1) != 'false':
                errors.append(f'forge mods.toml: {mid} must be mandatory = false')
    elif 'forge' in loaders_checked:
        warns.append('no forge/src/main/templates/META-INF/mods.toml')
    # every jar needs pack.mcmeta at its root: without it Forge loads none of the mod's assets or data
    mcmeta = [os.path.join(d, 'pack.mcmeta') for d in (os.path.join(VROOT, 'common', 'src', 'main', 'resources'), SHARED)]
    found = [m for m in mcmeta if os.path.exists(m)]
    if not found:
        errors.append(f'no pack.mcmeta (versions/{MC}/common/src/main/resources or shared/resources): Forge would load no assets / data')
    else:
        try:
            pack = json.load(open(found[0], encoding='utf-8'))['pack']
            if 'min_format' in pack:              # 1.21.9+: min_format / max_format ([major, minor] or a number)
                if not all(isinstance(pack.get(k), (int, list)) for k in ('min_format', 'max_format')):
                    errors.append(f'{os.path.relpath(found[0], ROOT)}: min_format / max_format must be numbers or [major, minor]')
            elif not isinstance(pack['pack_format'], int):
                errors.append(f'{os.path.relpath(found[0], ROOT)}: pack_format is not a number')
        except (ValueError, KeyError) as e:
            errors.append(f'{os.path.relpath(found[0], ROOT)}: not a valid pack.mcmeta ({e})')
    if os.path.exists(FABRIC_JSON):
        try:
            js = json.load(open(FABRIC_JSON, encoding='utf-8'))
        except ValueError as e:
            errors.append(f'fabric.mod.json: invalid JSON ({e})')
            js = {}
        for mid in ('jade', 'jei'):
            if mid in js.get('depends', {}):
                errors.append(f'fabric.mod.json: {mid} must not be in "depends" (optional: "suggests")')
        fab = os.path.join(VROOT, 'fabric', 'src', 'main', 'java')
        for key, values in js.get('entrypoints', {}).items():
            for v in values:
                cls = v if isinstance(v, str) else v.get('value', '')
                if not any(os.path.exists(os.path.join(d, *cls.split('.')) + '.java') for d in (fab, SRC)):
                    errors.append(f'fabric.mod.json: entrypoint {key} names {cls}, which does not exist')
        for cfg in js.get('mixins', []):
            path = os.path.join(VROOT, 'fabric', 'src', 'main', 'resources', cfg)
            if not os.path.exists(path):
                errors.append(f'fabric.mod.json: no mixin config {cfg}')
                continue
            mj = json.load(open(path, encoding='utf-8'))
            for side in ('mixins', 'client', 'server'):
                for m in mj.get(side, []):
                    if not os.path.exists(os.path.join(fab, *mj['package'].split('.'), *m.split('.')) + '.java'):
                        errors.append(f'{cfg}: mixin {m} does not exist')
        aw = js.get('accessWidener')
        if aw and not os.path.exists(os.path.join(VROOT, 'fabric', 'src', 'main', 'resources', aw)):
            errors.append(f'fabric.mod.json: no access widener {aw}')
    elif 'fabric' in loaders_checked:
        warns.append('no fabric/src/main/templates/fabric.mod.json')

    check_data(args.artifacts, errors, warns)

    n_common = sum(1 for f in files if not f.client)
    print(f'check_sides: {len(files)} classes ({len(client)} client-only, {n_common} common); '
          f'{len(entries)} server entry points reach {sum(1 for c in seen if c not in client)} common classes')
    for line in loader_summary:
        print('  ' + line)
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
