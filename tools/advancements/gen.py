"""Writes the advancements (data/prehistoricreborn/advancement/**.json), the entity-type tags they test
(data/prehistoricreborn/tags/entity_type/advancement/*.json) and their English text (LANG, which
tools/lab_art/data.py adds to en_us.json).

    python3 tools/advancements/gen.py         # then: cd tools/lab_art && python3 -c "import data; data.lang()"

Five tabs' worth of chains in one tab ("Prehistoric Reborn"), from the root:
  genetics  - the lab chain, from the first blood sample to hatching every species
  lab       - crafting each machine, in the order of the chain
  taming    - imprinting, taming, riding
  flight    - the flying mounts, the sky
  wild      - meeting (and surviving) the animals
Criteria vanilla can't see use minecraft:impossible and are granted from the code
(com.prehistoricreborn.advancement.ModAdvancements); the rest use vanilla triggers.
"""
import json
import os
import re
import shutil

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
DATA = os.path.join(ROOT, 'shared', 'resources', 'data', 'prehistoricreborn')
ADV = os.path.join(DATA, 'advancement')
TAGS = os.path.join(DATA, 'tags', 'entity_type', 'advancement')
JAVA = os.path.join(ROOT, 'versions', '1.21.1', 'common', 'src', 'main', 'java', 'com', 'prehistoricreborn')
NS = 'prehistoricreborn'

# ---------------------------------------------------------------- the species, from the lab's formula table
_src = open(os.path.join(JAVA, 'genetics', 'HybridFormulas.java'), encoding='utf-8').read()
FORMULAS = re.findall(r'add\("(\w+)", Tier\.(\w+)', _src)
SPECIES = [s for s, _ in FORMULAS]
HYBRIDS = [s for s, t in FORMULAS if t == 'HYBRID']

SMALL_PETS = ['oviraptor', 'compsognathus', 'microraptor', 'microceratus', 'dodo', 'othnielia', 'protoceratops', 'troodon',
              'leaellynasaura', 'hypsilophodon', 'leptictidium', 'segisaurus']
GROUND_MOUNTS = ['mammoth', 'elasmotherium', 'paraceratherium', 'utahraptor']
FLYING_MOUNTS = ['pteranodon', 'quetzalcoatlus', 'tropeognathus', 'moganopterus']
TAMEABLE = SMALL_PETS + GROUND_MOUNTS + FLYING_MOUNTS
SEA_MOUNTS = []          # the rideable sea animals (filled from the tools/new_species specs: "sea_mounts")
APEX = ['tyrannosaurus_rex', 'spinosaurus', 'giganotosaurus', 'carcharodontosaurus', 'indominus_rex', 'mosasaurus']
SEA_MONSTERS = ['mosasaurus', 'livyatan', 'dunkleosteus', 'deinosuchus']
RAPTORS = ['velociraptor', 'utahraptor', 'achillobator', 'indoraptor', 'spinoraptor']
SAUROPODS = ['brachiosaurus', 'diplodocus', 'apatosaurus', 'brontosaurus', 'camarasaurus', 'mamenchisaurus', 'dreadnoughtus',
             'patagotitan', 'ankylodocus', 'nigersaurus']
TAGS_OUT = {'tameable': TAMEABLE, 'small_pets': SMALL_PETS, 'ground_mounts': GROUND_MOUNTS, 'flying_mounts': FLYING_MOUNTS,
            'lab_animals': SPECIES, 'sea_monsters': SEA_MONSTERS, 'sea_mounts': SEA_MOUNTS, 'raptors': RAPTORS, 'sauropods': SAUROPODS}

LANG = {}


def nm(s):
    """'tyrannosaurus_rex' -> 'Tyrannosaurus rex' (for the per-species criteria shown in the advancement screen? no:
    vanilla shows none - only for the descriptions here)."""
    return s.replace('_', ' ').capitalize()


def ent(x):
    return {'type': f'#{NS}:advancement/{x}'} if x in TAGS_OUT else {'type': x if ':' in x else f'{NS}:{x}'}


def inv(item):
    return {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': item if ':' in item else f'{NS}:{item}'}]}}


def impossible():
    return {'trigger': 'minecraft:impossible'}


def tame(x):
    return {'trigger': 'minecraft:tame_animal', 'conditions': {'entity': ent(x)}}


def ride(x):
    return {'trigger': 'minecraft:started_riding', 'conditions': {'player': {'vehicle': ent(x)}}}


def fly(x, min_y=None):
    p = {'vehicle': dict(ent(x), flags={'is_on_ground': False})}
    if min_y is not None:
        p['location'] = {'position': {'y': {'min': min_y}}}
    return {'trigger': 'minecraft:location', 'conditions': {'player': p}}


def kill(x):
    return {'trigger': 'minecraft:player_killed_entity', 'conditions': {'entity': ent(x)}}


def hurt_by(x, player=None):
    c = {'damage': {'source_entity': ent(x)}}
    if player:
        c['player'] = player
    return {'trigger': 'minecraft:entity_hurt_player', 'conditions': c}


def bred(x):
    return {'trigger': 'minecraft:bred_animals', 'conditions': {'child': ent(x)}}


def using(item):
    return {'trigger': 'minecraft:using_item', 'conditions': {'item': {'items': f'{NS}:{item}'}}}


# the animals added from tools/new_species: each spec's "advancement_groups" (small_pets, ground_mounts, flying_mounts,
# apex, sea_monsters, raptors, sauropods) puts it in those lists
import glob as _glob, json as _json
for _f in sorted(_glob.glob(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'new_species', 'specs', '*.json'))):
    _sp = _json.load(open(_f))
    for _g in _sp.get('advancement_groups', []):
        _lst = globals()[_g.upper()]
        if _sp['id'] not in _lst:
            _lst.append(_sp['id'])

ALL = []


def adv(path, parent, icon, title, desc, criteria, frame='task', hidden=False, xp=0, any_of=False, toast=True, background=None):
    """criteria: a dict name -> criterion; all of them needed (or any one, any_of)."""
    LANG[f'advancements.{NS}.{path.replace("/", ".")}.title'] = title
    LANG[f'advancements.{NS}.{path.replace("/", ".")}.description'] = desc
    d = {}
    if parent:
        d['parent'] = f'{NS}:{parent}'
    disp = {'icon': {'id': icon if ':' in icon else f'{NS}:{icon}'},
            'title': {'translate': f'advancements.{NS}.{path.replace("/", ".")}.title'},
            'description': {'translate': f'advancements.{NS}.{path.replace("/", ".")}.description'},
            'frame': frame, 'show_toast': toast, 'announce_to_chat': toast, 'hidden': hidden}
    if background:
        disp['background'] = background
    d['display'] = disp
    d['criteria'] = criteria
    d['requirements'] = [list(criteria)] if any_of else [[k] for k in criteria]
    if xp:
        d['rewards'] = {'experience': xp}
    ALL.append((path, d))


one = lambda c: {'done': c}

# =============================================================================== the tabs (one root each, always open)
TABS = {'genetics': ('dna', 'Prehistoric Reborn: Genetics', 'Find the genes of the past and bring them back to life',
                     'minecraft:textures/block/mossy_cobblestone.png'),
        'lab': ('dna_extractor', 'Prehistoric Reborn: The Lab', 'Build a genetics lab, one machine at a time',
                'minecraft:textures/block/polished_basalt_side.png'),
        'taming': ('oviraptor_egg', 'Prehistoric Reborn: Taming', 'Raise them, tame them, ride them',
                   'minecraft:textures/block/moss_block.png'),
        'flight': ('pteranodon_egg', 'Prehistoric Reborn: Flight', 'Take to the skies on the back of a pterosaur',
                   'minecraft:textures/block/light_blue_concrete_powder.png'),
        'wild': ('tyrannosaurus_rex_egg', 'Prehistoric Reborn: The Wild', 'Meet the animals - and survive them',
                 'minecraft:textures/block/rooted_dirt.png')}
for tab, (icon, title, desc, bg) in TABS.items():
    adv(f'{tab}/root', None, icon, title, desc, one({'trigger': 'minecraft:tick'}), toast=False, background=bg)

# =============================================================================== 1. genetics: finding genes
adv('genetics/handbook', 'genetics/root', 'paleontologists_handbook', 'Required Reading',
    "Make a Paleontologist's Handbook: everything about every animal, and how to bring it back", one(inv('paleontologists_handbook')))
adv('genetics/syringe', 'genetics/root', 'dna_extraction_syringe', 'Field Kit',
    'Make a DNA Extraction Syringe', one(inv('dna_extraction_syringe')))
adv('genetics/blood', 'genetics/syringe', 'blood_sample', 'Blood Work',
    'Take a Blood Sample from a creature (an Empty Test Tube in your inventory catches it)', one(inv('blood_sample')))
adv('genetics/extract', 'genetics/blood', 'storage_disc', 'Ancient Code',
    'Take a DNA disc out of the DNA Extractor', one(impossible()))
adv('genetics/sequence', 'genetics/extract', 'storage_disc', 'Proofreading',
    'Raise a disc\'s DNA quality in the DNA Sequencer', one(impossible()))
adv('genetics/combine', 'genetics/sequence', 'storage_disc', 'Double Helix',
    'Add two discs of one creature together in the DNA Combinator', one(impossible()))
adv('genetics/perfect', 'genetics/combine', 'dna', 'Perfect Specimen',
    'Hold a DNA disc of 100 % quality', one(impossible()), frame='goal', xp=50)
adv('genetics/splice', 'genetics/extract', 'dna_nucleotides', 'Spliced',
    "Make a dinosaur's DNA from its formula in the DNA Hybridizer", one(impossible()), frame='goal')
adv('genetics/synthesize', 'genetics/splice', 'dna', 'Synthesis',
    'Turn a DNA disc into DNA in the DNA Synthesizer', one(inv('dna')))
adv('genetics/embryo', 'genetics/synthesize', 'embryo_syringe', 'Embryology',
    'Grow an embryo in the Embryonic Machine', one(inv('embryo_syringe')))
adv('genetics/calcify', 'genetics/embryo', 'velociraptor_egg', 'Shell Game',
    'Turn an embryo into an egg in the Embryo Calcification Machine', one(impossible()))
adv('genetics/incubate', 'genetics/calcify', 'hatched_egg', 'Keep It Warm',
    'Incubate an egg until it hatches', one(inv('hatched_egg')))
adv('genetics/hatch', 'genetics/incubate', 'tyrannosaurus_rex_egg', 'Life Finds a Way',
    'Let a hatchling out of a Hatched Egg', one(impossible()), frame='goal', xp=50)
adv('genetics/second_generation', 'genetics/hatch', 'leaellynasaura_egg', 'Building on the Past',
    "Hatch an animal whose formula needs a lab animal's DNA", one(impossible()))
adv('genetics/playing_god', 'genetics/second_generation', 'indominus_rex_egg', 'Playing God',
    'Hatch a hybrid - one of the monsters of the films', one(impossible()), frame='goal', xp=100)
adv('genetics/hybrid_all', 'genetics/playing_god', 'scorpios_rex_egg', 'Monster Maker',
    'Hatch every hybrid (' + ', '.join(nm(s) for s in HYBRIDS) + ')',
    {s: impossible() for s in HYBRIDS}, frame='challenge', xp=300)
adv('genetics/hatch_all', 'genetics/hybrid_all', 'brachiosaurus_egg', 'The Lost World',
    f'Hatch every one of the {len(SPECIES)} animals from the lab', {s: impossible() for s in SPECIES}, frame='challenge', xp=1000)

# =============================================================================== 2. the lab: crafting the machines
LAB = [('dna_extractor', 'Lab Equipment', 'Build a DNA Extractor: blood in, DNA out'),
       ('dna_sequencer', 'Sequencing', 'Build a DNA Sequencer, to raise the quality of your DNA'),
       ('dna_combinator_hybridizer', 'Mix and Match', 'Build a DNA Combinator / Hybridizer'),
       ('dna_synthesizer', 'Bioreactor', 'Build a DNA Synthesizer'),
       ('embryonic_machine', 'Under the Microscope', 'Build an Embryonic Machine'),
       ('embryo_calcification_machine', 'Eggshell Factory', 'Build an Embryo Calcification Machine'),
       ('incubator', 'Nursery', 'Build an Incubator')]
prev = 'lab/root'
for item, title, desc in LAB:
    adv(f'lab/{item}', prev, item, title, desc, one(inv(item)))
    prev = f'lab/{item}'
adv('lab/full_lab', prev, 'incubator', 'Genetics Lab',
    'Own every one of the seven lab machines', {item: inv(item) for item, _, _ in LAB}, frame='goal', xp=100)
adv('lab/targeting_laser', 'lab/dna_extractor', 'targeting_laser', 'Designate the Target',
    'Aim a Targeting Laser - an Indoraptor goes for whatever the red dot is on', one(using('targeting_laser')))
adv('lab/raptor_clicker', 'lab/dna_extractor', 'raptor_clicker', 'Click, Click',
    'Make a Raptor Clicker, to train your raptors', one(inv('raptor_clicker')))

# =============================================================================== 3. taming
adv('taming/imprint', 'taming/root', 'hypsilophodon_egg', 'Imprinting',
    'Be the first face a hatchling sees: it bonds with you', one(impossible()))
adv('taming/clever_girl', 'taming/imprint', 'velociraptor_egg', 'Clever Girl',
    'Raise a Velociraptor that imprinted on you (and never turn your back on it)', one(impossible()), frame='goal')
adv('taming/tame', 'taming/imprint', 'oviraptor_egg', 'A New Companion',
    'Tame a prehistoric animal', one(tame('tameable')))
adv('taming/small_pet', 'taming/tame', 'compsognathus_egg', 'Pocket Dinosaur',
    'Tame one of the small pets', one(tame('small_pets')))
adv('taming/dodo', 'taming/small_pet', 'dodo_egg', 'Not Extinct Anymore',
    'Tame a Dodo', one(tame('dodo')))
adv('taming/all_pets', 'taming/dodo', 'troodon_egg', 'Menagerie',
    'Tame every kind of small pet', {s: tame(s) for s in SMALL_PETS}, frame='challenge', xp=200)
adv('taming/saddle_up', 'taming/tame', 'minecraft:saddle', 'Saddle Up',
    'Ride a ground mount (Mammoth, Elasmotherium, Paraceratherium or Utahraptor)', one(ride('ground_mounts')))
adv('taming/biggest_mount', 'taming/saddle_up', 'paraceratherium_egg', 'The View from Up Here',
    'Ride a Paraceratherium, the biggest land mammal that ever lived', one(ride('paraceratherium')), frame='goal')
adv('taming/stable', 'taming/biggest_mount', 'mammoth_egg', 'Stable Master',
    'Ride every ground mount', {s: ride(s) for s in GROUND_MOUNTS}, frame='challenge', xp=200)
if SEA_MOUNTS:   # the sea mounts (tools/new_species): ride one through the water
    adv('taming/sea_mount', 'taming/saddle_up', SEA_MOUNTS[0] + '_egg', 'Ride the Waves',
        'Saddle and ride a sea mount through the water (' + ' or '.join(nm(s) for s in SEA_MOUNTS) + ')', one(ride('sea_mounts')))

# =============================================================================== 4. flight
adv('flight/sky_friend', 'flight/root', 'pteranodon_egg', 'Wings of the Past',
    'Tame a Pteranodon, a Quetzalcoatlus, a Tropeognathus or a Moganopterus', one(tame('flying_mounts')))
adv('flight/take_flight', 'flight/sky_friend', 'minecraft:feather', 'Take Flight',
    'Fly a pterosaur - saddle it, climb on and jump', one(fly('flying_mounts')), frame='goal')
adv('flight/sky_giant', 'flight/take_flight', 'quetzalcoatlus_egg', 'Riding the Giant',
    'Fly a Quetzalcoatlus, the largest animal that ever flew', one(fly('quetzalcoatlus')), frame='goal')
adv('flight/above_clouds', 'flight/take_flight', 'minecraft:phantom_membrane', 'Above the Clouds',
    'Fly a pterosaur higher than the clouds', one(fly('flying_mounts', 200)), frame='goal', xp=50)
adv('flight/air_fleet', 'flight/sky_giant', 'tropeognathus_egg', 'Air Fleet',
    'Fly every kind of flying mount', {s: fly(s) for s in FLYING_MOUNTS}, frame='challenge', xp=300)
adv('flight/snatched', 'flight/root', 'minecraft:phantom_membrane', 'Going Up?',
    'Get snatched up by a flier', one(impossible()), hidden=True)
adv('flight/not_in_my_sky', 'flight/snatched', 'quetzalcoatlus_egg', 'Not in My Sky',
    'Get knocked about by a Quetzalcoatlus while flying', one(hurt_by('quetzalcoatlus', {'flags': {'is_flying': True}})), hidden=True)

# =============================================================================== 5. the wild: meeting the animals
adv('wild/run', 'wild/root', 'tyrannosaurus_rex_egg', 'Must Go Faster',
    'Be bitten by a Tyrannosaurus rex - and live', one(hurt_by('tyrannosaurus_rex')))
adv('wild/raptor_kill', 'wild/run', 'velociraptor_egg', 'Clever, But Not Enough',
    'Defeat a raptor', one(kill('raptors')))
adv('wild/apex', 'wild/raptor_kill', 'tyrannosaurus_rex_egg', 'Apex Predator',
    'Defeat a Tyrannosaurus rex', one(kill('tyrannosaurus_rex')), frame='goal', xp=50)
adv('wild/indominus', 'wild/apex', 'indominus_rex_egg', 'Not So Indominus',
    'Defeat an Indominus rex', one(kill('indominus_rex')), frame='goal', xp=100)
adv('wild/food_chain', 'wild/indominus', 'giganotosaurus_egg', 'Top of the Food Chain',
    'Defeat every apex predator (' + ', '.join(nm(s) for s in APEX) + ')', {s: kill(s) for s in APEX}, frame='challenge', xp=500)
adv('wild/deep_water', 'wild/run', 'mosasaurus_egg', 'Something in the Water',
    'Be attacked by a sea monster', one(hurt_by('sea_monsters')))
adv('wild/breeding', 'wild/root', 'maiasaura_egg', 'Breeding Program',
    'Breed two lab animals', one(bred('lab_animals')))
adv('wild/sauropod_calf', 'wild/breeding', 'brachiosaurus_egg', 'Gentle Giants',
    'Breed two sauropods', one(bred('sauropods')), frame='goal')


def write():
    if os.path.isdir(ADV):
        shutil.rmtree(ADV)
    for path, d in ALL:
        f = os.path.join(ADV, path + '.json')
        os.makedirs(os.path.dirname(f), exist_ok=True)
        json.dump(d, open(f, 'w'), indent=2)
    os.makedirs(TAGS, exist_ok=True)
    for name, ids in TAGS_OUT.items():
        json.dump({'replace': False, 'values': [f'{NS}:{s}' for s in ids]}, open(os.path.join(TAGS, name + '.json'), 'w'), indent=2)
    print(f'{len(ALL)} advancements, {len(TAGS_OUT)} entity tags, {len(LANG)} lang lines')


if __name__ == '__main__':
    write()
