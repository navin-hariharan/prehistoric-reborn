"""Writes every shared registration of the animals in tools/new_species/specs/*.json (one file per animal) into the
generated blocks of the shared files (the "// >>> new-species:<key>" ... "// <<< new-species:<key>" markers), and the
generated helper files. Deterministic and idempotent: the blocks are rebuilt from ALL the specs each run, so it is safe
to run after merging branches that each added animals.

usage (from the repository root):
    python3 tools/new_species/apply.py            write everything
    python3 tools/new_species/apply.py --list     print the files it writes (an animal's branch does NOT commit these:
                                                  they are rebuilt after the merge)
    python3 tools/new_species/apply.py --check    exit 1 if anything is out of date

A spec (see README.md for every field):
{
  "id": "torosaurus", "class": "Torosaurus", "const": "TOROSAURUS", "name": "Torosaurus",
  "doc": "One line for the registry javadoc.",
  "category": "CREATURE", "size": [2.4, 3.0], "eye_height": 2.5, "tracking": 10,
  "attributes": "createTorosaurusAttributes",
  "spawn": ["ON_GROUND", "MOTION_BLOCKING_NO_LEAVES", "checkTorosaurusSpawnRules"],
  "spawn_egg": ["0x6E5A3C", "0xB04A2A"],
  "egg_block": {"class": "TorosaurusEggBlock", "map_color": "TERRACOTTA_YELLOW", "sound": "METAL"},
  "tab": "herbivores",
  "handbook": {"section": "horned", "extra": ["net.minecraft.world.item.Items.WHEAT"]},
  "model": "TorosaurusModel", "renderer": "TorosaurusRenderer",
  "formula": {"tier": "STAGE_1", "parents": ["prehistoricreborn:triceratops", "minecraft:goat", "minecraft:cow"], "why": "..."},
  "reproduction": "SEXUAL",
  "sounds": {"prefix": "TORO", "events": ["ambient", "call", "attack", "hurt", "death", "chirp", "step"]},
  "config": "TorosaurusConfig",
  "tags": ["herbivores", "..."],
  "swim_case": "new Case(\"toro\", SwimStyle.QUADRUPED, false, plain, () -> new ...Model<>(...))",
  "food": "a(\"torosaurus\", \"herbivore\", \"shrubs, low leaves, ferns, grass, crops, berries\", \"\", GRAZE);",
  "order": 0
}"""
import glob
import json
import os
import re
import sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
SPECS = os.path.join(ROOT, 'tools', 'new_species', 'specs')
J = os.path.join(ROOT, 'versions/1.21.1/common/src/main/java/com/prehistoricreborn')
TAGS = os.path.join(ROOT, 'shared/resources/data/prehistoricreborn/tags/entity_type')
GEN_JAVA = {
    'config': os.path.join(J, 'config/species/SpeciesConfigs.java'),
    'swim': os.path.join(ROOT, 'tools/anim_harness/src/harness/GenSwimCases.java'),
    'food': os.path.join(ROOT, 'tools/foodchain_check/GenFood.java'),
}
REQUIRED = ['id', 'class', 'const', 'name', 'category', 'size', 'eye_height', 'attributes', 'spawn', 'spawn_egg',
            'egg_block', 'tab', 'handbook', 'model', 'renderer', 'formula', 'reproduction', 'sounds']


def load():
    specs = []
    for f in sorted(glob.glob(os.path.join(SPECS, '*.json'))):
        s = json.load(open(f))
        missing = [k for k in REQUIRED if k not in s]
        if missing:
            sys.exit(f'{os.path.basename(f)}: missing {missing}')
        if s['id'] != os.path.basename(f)[:-5]:
            sys.exit(f'{os.path.basename(f)}: id {s["id"]} does not match the file name')
        specs.append(s)
    # formula parents first (a lab animal's formula may need another new animal's DNA)
    ids = {s['id'] for s in specs}
    done, out = set(), []
    pending = sorted(specs, key=lambda s: (s.get('order', 0), s['id']))
    while pending:
        progress = False
        for s in list(pending):
            deps = {p.split(':')[1] for p in s['formula']['parents'] if p.startswith('prehistoricreborn:')} & ids
            if deps <= done:
                out.append(s); done.add(s['id']); pending.remove(s); progress = True
        if not progress:
            sys.exit('formula cycle among ' + ', '.join(s['id'] for s in pending))
    return out


def jf(x):
    return f'{float(x)!r}F'


def gen_entities(specs):
    out = []
    for s in specs:
        w, h = s['size']
        out.append(f'    /** {s.get("doc", s["name"])} */\n'
                   f'    public static final DeferredHolder<EntityType<?>, EntityType<com.prehistoricreborn.entity.{s["class"]}>> {s["const"]} =\n'
                   f'            ENTITY_TYPES.register("{s["id"]}", () -> EntityType.Builder.of(com.prehistoricreborn.entity.{s["class"]}::new, MobCategory.{s["category"]})\n'
                   f'                    .sized({jf(w)}, {jf(h)})\n'
                   f'                    .eyeHeight({jf(s["eye_height"])})\n'
                   f'                    .clientTrackingRange({s.get("tracking", 10)})\n'
                   f'                    .build("{s["id"]}"));\n')
    return out


def gen_items(specs):
    out = []
    for s in specs:
        a, b = s['spawn_egg']
        out.append(f'    public static final DeferredItem<SpawnEggItem> {s["const"]}_SPAWN_EGG = ITEMS.register("{s["id"]}_spawn_egg",\n'
                   f'            () -> Services.PLATFORM.createSpawnEgg(ModEntities.{s["const"]}, {a}, {b}, new Item.Properties()));\n'
                   f'    public static final DeferredItem<BlockItem> {s["const"]}_EGG = ITEMS.register("{s["id"]}_egg",\n'
                   f'            () -> new BlockItem(ModBlocks.{s["const"]}_EGG.get(), new Item.Properties()));\n')
    return out


def gen_blocks(specs):
    out = []
    for s in specs:
        e = s['egg_block']
        cls = f'com.prehistoricreborn.block.{e["class"]}'
        props = e.get('props') or (f'BlockBehaviour.Properties.of()\n'
                                   f'                    .mapColor(MapColor.{e.get("map_color", "TERRACOTTA_WHITE")})\n'
                                   f'                    .strength(0.5F)\n'
                                   f'                    .sound(SoundType.{e.get("sound", "METAL")})\n'
                                   f'                    .randomTicks()\n'
                                   f'                    .noOcclusion()')
        out.append(f'    public static final DeferredBlock<{cls}> {s["const"]}_EGG = BLOCKS.register("{s["id"]}_egg",\n'
                   f'            () -> new {cls}({props}));\n')
    return out


def gen_sounds(specs):
    out = []
    for s in specs:
        p = s['sounds']['prefix']
        out.append(''.join(f'    public static final DeferredHolder<SoundEvent, SoundEvent> {p}_{ev.upper()} = register("entity.{s["id"]}.{ev}");\n'
                           for ev in s['sounds']['events']))
    return out


def gen_tabs(specs):
    cases = {}
    for s in specs:
        cases.setdefault(s['tab'], []).append(f'ModItems.{s["const"]}_SPAWN_EGG.get()')
        cases.setdefault('eggs', []).append(f'ModItems.{s["const"]}_EGG.get()')
    body = ''.join(f'            case "{k}" -> List.of({", ".join(v)});\n' for k, v in sorted(cases.items()))
    return ['    /** The new animals\' spawn eggs and eggs, by creative-tab section. */\n'
            '    static List<ItemLike> newSpecies(String section) {\n'
            '        return switch (section) {\n' + body +
            '            default -> List.of();\n'
            '        };\n'
            '    }\n']


def gen_attributes(specs):
    return [f'        event.put(ModEntities.{s["const"]}.get(), com.prehistoricreborn.entity.{s["class"]}.{s["attributes"]}().build());\n'
            for s in specs]


def gen_spawns(specs):
    return [f'        event.register(ModEntities.{s["const"]}.get(), SpawnPlacementTypes.{s["spawn"][0]}, Heightmap.Types.{s["spawn"][1]},\n'
            f'                com.prehistoricreborn.entity.{s["class"]}::{s["spawn"][2]});\n' for s in specs]


def gen_creative(specs, what):
    return [f'            event.accept(ModItems.{s["const"]}{what}.get());\n' for s in specs]


def gen_layers(specs):
    return [f'        event.registerLayerDefinition(com.prehistoricreborn.client.model.{s["model"]}.LAYER_LOCATION,\n'
            f'                com.prehistoricreborn.client.model.{s["model"]}::createBodyLayer);\n' for s in specs]


def gen_renderers(specs):
    return [f'        event.registerEntityRenderer(ModEntities.{s["const"]}.get(), com.prehistoricreborn.client.renderer.{s["renderer"]}::new);\n'
            for s in specs]


def gen_handbook(specs, section):
    out = []
    for s in specs:
        h = s['handbook']
        if h['section'] != section:
            continue
        extra = ''.join(', ' + x for x in h.get('extra', []))
        out.append(f'        chapter("{s["id"]}", ModItems.{s["const"]}_SPAWN_EGG.get(), ModItems.{s["const"]}_EGG.get(){extra});\n')
    return out


def gen_formulas(specs):
    out = []
    for s in specs:
        f = s['formula']
        why = f'   // {f["why"]}' if f.get('why') else ''
        out.append(f'        add("{s["id"]}", Tier.{f["tier"]}, ' + ', '.join(f'"{p}"' for p in f['parents']) + f');{why}\n')
    return out


def gen_reproduction(specs):
    return [f'            Map.entry("{s["id"]}", {s["reproduction"]}),\n' for s in specs]


def replace_block(path, key, lines):
    s = open(path).read()
    m = re.search(r'([ \t]*)// >>> new-species:' + re.escape(key) + r' [^\n]*\n(.*?)([ \t]*)// <<< new-species:' + re.escape(key) + r'\n', s, re.S)
    if not m:
        sys.exit(f'{os.path.relpath(path, ROOT)}: no new-species:{key} block')
    return s[:m.start(2)] + ''.join(lines) + s[m.end(2):]


def java_files(specs):
    out = {}

    def put(rel, key, lines):
        p = os.path.join(J, rel)
        cur = out.get(p) or open(p).read()
        tmp = p + '.__tmp'
        open(tmp, 'w').write(cur)
        try:
            out[p] = replace_block(tmp, key, lines)
        finally:
            os.remove(tmp)

    put('registry/ModEntities.java', 'entities', gen_entities(specs))
    put('registry/ModItems.java', 'items', gen_items(specs))
    put('registry/ModBlocks.java', 'blocks', gen_blocks(specs))
    put('registry/ModSounds.java', 'sounds', gen_sounds(specs))
    put('registry/ModCreativeTabs.java', 'tabs', gen_tabs(specs))
    put('PrehistoricReborn.java', 'attributes', gen_attributes(specs))
    put('PrehistoricReborn.java', 'spawn_placements', gen_spawns(specs))
    put('PrehistoricReborn.java', 'creative_spawn_eggs', gen_creative(specs, '_SPAWN_EGG'))
    put('PrehistoricReborn.java', 'creative_eggs', gen_creative(specs, '_EGG'))
    put('client/PrehistoricRebornClient.java', 'layers', gen_layers(specs))
    put('client/PrehistoricRebornClient.java', 'renderers', gen_renderers(specs))
    hb = open(os.path.join(J, 'client/HandbookScreen.java')).read()
    sections = re.findall(r'// >>> new-species:handbook:(\w+) ', hb)
    for s in specs:
        if s['handbook']['section'] not in sections:
            sys.exit(f'{s["id"]}: handbook section {s["handbook"]["section"]} is not one of {sections}')
    for sec in sections:
        put('client/HandbookScreen.java', f'handbook:{sec}', gen_handbook(specs, sec))
    put('genetics/HybridFormulas.java', 'formulas', gen_formulas(specs))
    put('genetics/Reproduction.java', 'reproduction', gen_reproduction(specs))

    # the config sections: one class per animal (config/species/<Name>Config.java, written by hand), defined here
    calls = ''.join(f'        {s["config"]}.define(b);\n' for s in specs if s.get('config'))
    out[GEN_JAVA['config']] = ('package com.prehistoricreborn.config.species;\n\n'
                               'import com.prehistoricreborn.config.ConfigSpec;\n\n'
                               '/** Generated by tools/new_species/apply.py: the config sections of the animals in tools/new_species/specs. */\n'
                               'public final class SpeciesConfigs {\n'
                               '    public static void defineAll(ConfigSpec.Builder b) {\n' + calls +
                               '    }\n\n'
                               '    private SpeciesConfigs() {}\n'
                               '}\n')
    cases = ',\n'.join('                ' + s['swim_case'] for s in specs if s.get('swim_case'))
    out[GEN_JAVA['swim']] = ('package harness;\n\n'
                             'import com.prehistoricreborn.entity.IndominusRex;\n'
                             'import com.prehistoricreborn.entity.swim.SwimStyle;\n'
                             'import harness.SwimHarness.Case;\n'
                             'import java.util.List;\n'
                             'import java.util.function.Supplier;\n\n'
                             '/** Generated by tools/new_species/apply.py: the swim cases of the animals in tools/new_species/specs. */\n'
                             'final class GenSwimCases {\n'
                             '    static List<Case> cases(Supplier<IndominusRex> plain) {\n'
                             '        return List.of(' + ('\n' + cases + ')' if cases else ')') + ';\n'
                             '    }\n'
                             '}\n')
    dims = ''.join(f'        FoodChainCheck.d("{s["id"]}", {jf(s["size"][0])}, {jf(s["size"][1])});\n' for s in specs)
    food = ''.join('        ' + s['food'].strip() + '\n' for s in specs if s.get('food'))
    out[GEN_JAVA['food']] = ('/** Generated by tools/new_species/apply.py: the animals in tools/new_species/specs. */\n'
                             'final class GenFood extends FoodSources {\n'
                             f'    static final int COUNT = {len(specs)};\n\n'
                             '    static void dims() {\n' + dims + '    }\n\n'
                             '    static void food() {\n' + food + '    }\n'
                             '}\n')
    return out


def tag_files(specs):
    """Each spec's "tags" (entity type tag paths under data/prehistoricreborn/tags/entity_type, without .json)."""
    out = {}
    want = {}
    for s in specs:
        for t in s.get('tags', []):
            want.setdefault(t, []).append('prehistoricreborn:' + s['id'])
    ours = {'prehistoricreborn:' + s['id'] for s in specs}
    for path in sorted(glob.glob(os.path.join(TAGS, '**', '*.json'), recursive=True)):
        rel = os.path.relpath(path, TAGS)[:-5]
        if rel.startswith('advancement'):
            continue   # tools/advancements/gen.py writes those
        d = json.load(open(path))
        vals = d.get('values', [])
        keep = [v for v in vals if (v if isinstance(v, str) else v.get('id')) not in ours]
        new = keep + sorted(set(want.get(rel, [])))
        if new != vals:
            d['values'] = new
            out[path] = json.dumps(d, indent=2) + '\n'
    missing = set(want) - {os.path.relpath(p, TAGS)[:-5] for p in glob.glob(os.path.join(TAGS, '**', '*.json'), recursive=True)}
    if missing:
        sys.exit('no such entity type tags: ' + ', '.join(sorted(missing)))
    return out


def written_files():
    return sorted({os.path.join(J, p) for p in ['registry/ModEntities.java', 'registry/ModItems.java', 'registry/ModBlocks.java',
                   'registry/ModSounds.java', 'registry/ModCreativeTabs.java', 'PrehistoricReborn.java',
                   'client/PrehistoricRebornClient.java', 'client/HandbookScreen.java', 'genetics/HybridFormulas.java',
                   'genetics/Reproduction.java']} | set(GEN_JAVA.values()))


def main():
    if '--list' in sys.argv:
        for p in written_files():
            print(os.path.relpath(p, ROOT))
        print('shared/resources/data/prehistoricreborn/tags/entity_type/ (the tags named in the specs)')
        return
    specs = load()
    out = java_files(specs)
    out.update(tag_files(specs))
    stale = [p for p, t in out.items() if not os.path.exists(p) or open(p).read() != t]
    if '--check' in sys.argv:
        for p in stale:
            print('out of date:', os.path.relpath(p, ROOT))
        sys.exit(1 if stale else 0)
    for p in stale:
        os.makedirs(os.path.dirname(p), exist_ok=True)
        open(p, 'w').write(out[p])
        print('wrote', os.path.relpath(p, ROOT))
    print(f'{len(specs)} new animals registered')


if __name__ == '__main__':
    main()
