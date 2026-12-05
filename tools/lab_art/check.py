"""Consistency checks of the genetics lab (run after the generators):

- every lab item and machine has a name, a tooltip, an item model, and (if players craft it) a recipe;
- every model's textures and parents exist; every sound in sounds.json has its file; every lang key the Java asks
  for literally exists;
- every hybrid formula can be reached in order: starting from Minecraft animals only, each formula's parents must all
  be available (vanilla, or made by an earlier formula).

usage: python tools/lab_art/check.py
"""
import glob
import json
import os
import re
import sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
A = os.path.join(ROOT, 'shared/resources/assets/prehistoricreborn')
D = os.path.join(ROOT, 'shared/resources/data/prehistoricreborn')
J = os.path.join(ROOT, 'versions/1.21.1/common/src/main/java/com/prehistoricreborn')
NS = 'prehistoricreborn'
errors = []


def bad(msg):
    errors.append(msg)


lang = json.load(open(os.path.join(A, 'lang/en_us.json')))
items_src = open(os.path.join(J, 'registry/ModItems.java')).read()
machines = re.findall(r'^\s+[A-Z_]+\("([a-z_]+)", \d+, \d+, ModSounds', open(os.path.join(J, 'lab/MachineKind.java')).read(), re.M)
lab_items = re.findall(r'lab\("([a-z_]+)"', items_src) + re.findall(r'ITEMS\.register\("([a-z_]+)",\s*\n?\s*\(\) -> new com\.prehistoricreborn\.item\.lab', items_src)
lab_items += ['dna_extraction_syringe', 'embryo_syringe', 'hatched_egg', 'paleontologists_handbook']
lab_items = sorted(set(lab_items))
MADE_BY_MACHINES = {'blood_sample', 'dna', 'embryo_syringe', 'hatched_egg'}

for m in machines:
    for key in (f'block.{NS}.{m}', f'tooltip.{NS}.{m}'):
        if key not in lang: bad(f'missing lang {key}')
    for p in (f'blockstates/{m}.json', f'models/item/{m}.json', f'models/block/lab/{m}.json'):
        if not os.path.exists(os.path.join(A, p)): bad(f'missing {p}')
    for p in (f'recipe/{m}.json', f'loot_table/blocks/{m}.json'):
        if not os.path.exists(os.path.join(D, p)): bad(f'missing {p}')
    guis = ['dna_combinator', 'dna_hybridizer'] if m == 'dna_combinator_hybridizer' else [m]
    for gname in guis:
        if not os.path.exists(os.path.join(A, f'textures/gui/lab/menu_{gname}.png')): bad(f'missing menu texture {gname}')
        if f'gui.{NS}.lab.screen.idle.{gname}' not in lang: bad(f'missing status-screen text for {gname}')
for i in lab_items:
    if f'item.{NS}.{i}' not in lang: bad(f'missing lang item.{NS}.{i}')
    if not os.path.exists(os.path.join(A, f'models/item/{i}.json')): bad(f'missing item model {i}')
    if i not in MADE_BY_MACHINES and not os.path.exists(os.path.join(D, f'recipe/{i}.json')): bad(f'no recipe for {i}')

for f in glob.glob(os.path.join(A, 'models/**/*.json'), recursive=True) + glob.glob(os.path.join(A, 'blockstates/*.json')):
    d = json.load(open(f))
    for v in (d.get('textures') or {}).values():
        if v.startswith(NS + ':') and not os.path.exists(os.path.join(A, 'textures', v.split(':')[1] + '.png')):
            bad(f'{os.path.relpath(f, A)}: missing texture {v}')
    par = d.get('parent', '')
    if par.startswith(NS + ':') and not os.path.exists(os.path.join(A, 'models', par.split(':')[1] + '.json')):
        bad(f'{os.path.relpath(f, A)}: missing parent {par}')
    for var in (d.get('variants') or {}).values():
        for e in (var if isinstance(var, list) else [var]):
            mdl = e.get('model', '')
            if mdl.startswith(NS + ':') and not os.path.exists(os.path.join(A, 'models', mdl.split(':')[1] + '.json')):
                bad(f'{os.path.relpath(f, A)}: missing model {mdl}')

sounds = json.load(open(os.path.join(A, 'sounds.json')))
for ev, e in sounds.items():
    for s in e['sounds']:
        n = (s if isinstance(s, str) else s['name']).split(':')[1]
        if not os.path.exists(os.path.join(A, 'sounds', n + '.ogg')): bad(f'sound {ev}: missing {n}.ogg')

for f in glob.glob(os.path.join(J, '**/*.java'), recursive=True):
    for key in re.findall(r'"((?:tooltip|gui|message|jei|handbook|creative)\.prehistoricreborn\.[a-z0-9_.]+[a-z0-9_])"', open(f).read()):
        if key not in lang: bad(f'{os.path.relpath(f, J)} asks for missing lang {key}')

formulas = re.findall(r'add\("([a-z_]+)", Tier\.([A-Z_0-9]+), ([^;]+)\);', open(os.path.join(J, 'genetics/HybridFormulas.java')).read())
have = set()
for result, tier, parents in formulas:
    for p in re.findall(r'"([a-z_:]+)"', parents):
        if p.startswith(NS + ':') and p.split(':')[1] not in have:
            bad(f'{result} ({tier}) needs {p} before it can be made')
    have.add(result)
    if not os.path.exists(os.path.join(A, f'models/item/{result}_egg.json')) and not glob.glob(os.path.join(A, f'**/{result}_egg*.json'), recursive=True):
        bad(f'{result} has no egg item')

for k in ('dna', 'making', 'formulas', 'taming', 'breeding'):
    if f'handbook.{NS}.{k}.body' not in lang: bad(f'missing handbook chapter {k}')

if errors:
    print('\n'.join(errors))
    sys.exit(1)
print(f'OK: {len(machines)} machines, {len(lab_items)} lab items, {len(formulas)} formulas reachable in order, '
      f'{len(sounds)} sound events')

# every handbook chapter the screen lists has its text
for ch in re.findall(r'chapter\("([a-z_]+)"', open(os.path.join(J, 'client/HandbookScreen.java')).read()):
    for part in ('title', 'body'):
        if f'handbook.{NS}.{ch}.{part}' not in lang: print(f'missing handbook text {ch}.{part}'); sys.exit(1)
# every model the renderer names exists in the generated models, with its texture and glow texture
rend = open(os.path.join(J, 'client/lab/LabMachineRenderer.java')).read()
gen = open(os.path.join(J, 'client/lab/LabMachineModels.java')).read()
for name, method in re.findall(r'spec\("([a-z_]+)", LabMachineModels::(\w+)\)', rend):
    for tex in (name, name + '_glow'):
        if not os.path.exists(os.path.join(A, f'textures/block/lab/{tex}.png')): print('missing texture', tex); sys.exit(1)
    if f'public static LabModel {method}()' not in gen: print('model not generated:', method); sys.exit(1)
    if f'java.util.Map.entry("{name}"' not in gen: print('no inventory size for', name); sys.exit(1)
if len(re.findall(r'spec\("', rend)) != 8: print('expected the 8 machine models'); sys.exit(1)
if not os.path.exists(os.path.join(A, 'textures/block/lab/display.png')): print('missing the status display texture'); sys.exit(1)
print('renderer models OK')
