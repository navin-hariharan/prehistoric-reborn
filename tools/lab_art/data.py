"""Data of the genetics lab (the egg chain): crafting recipes, loot tables, the pickaxe tag, sound definitions
and English text.

usage (from the repository root):  python tools/lab_art/data.py
(merges into lang/en_us.json and sounds.json, keeping every other entry)

The chain:  syringe a creature (Empty Test Tube in the inventory) -> Blood Sample -> DNA Extractor (+ Storage Disc:
a 50-99 % disc) -> DNA Hybridizer (the discs of a formula, any quality; see genetics/HybridFormulas.java) -> DNA
Synthesizer -> Embryonic Machine -> Embryo Calcification Machine -> Incubator -> Hatched Egg. Optional: the DNA
Sequencer and the DNA Combinator raise a disc's quality.
"""
import json
import os
import re

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
RES = os.path.join(ROOT, 'shared/resources')
DATA = os.path.join(RES, 'data/prehistoricreborn')
ASSETS = os.path.join(RES, 'assets/prehistoricreborn')
NS = 'prehistoricreborn'


def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write('\n')


def mc(x):
    return x if ':' in x else 'minecraft:' + x


def pr(x):
    return NS + ':' + x


# ================================================================================================ crafting

def shaped(name, pattern, key, count=1, category='misc'):
    w(os.path.join(DATA, 'recipe', name + '.json'), {
        'type': 'minecraft:crafting_shaped', 'category': category, 'pattern': [r.replace('.', ' ') for r in pattern],
        'key': {k: {'item': v} for k, v in key.items()}, 'result': {'id': pr(name), 'count': count}})


def shapeless(name, items, count=1, category='misc'):
    w(os.path.join(DATA, 'recipe', name + '.json'), {
        'type': 'minecraft:crafting_shapeless', 'category': category,
        'ingredients': [{'item': i} for i in items], 'result': {'id': pr(name), 'count': count}})


I, C, G, GP, R, N = mc('iron_ingot'), mc('copper_ingot'), mc('glass'), mc('glass_pane'), mc('redstone'), mc('iron_nugget')
O, P, K, T = mc('observer'), mc('piston'), mc('comparator'), pr('empty_test_tube')

# The original recipes, with vanilla parts where they used computer parts (circuits, screens, disc readers, keyboards)
RECIPES = [
    ('empty_test_tube', 'shaped', ['G', 'G'], {'G': G}, 8),
    ('petri_dish', 'shaped', ['G.G', 'GGG'], {'G': GP}, 4),
    ('empty_syringe', 'shaped', ['.N.', '.T.', 'NNN'], {'N': N, 'T': T}, 1),
    ('dna_extraction_syringe', 'shapeless', [pr('empty_syringe'), C, N], None, 1),
    ('storage_disc', 'shaped', ['.P.', 'PCP', '.P.'], {'P': mc('paper'), 'C': C}, 2),
    ('dna_nucleotides', 'shapeless', [mc('sugar'), mc('bone_meal'), R], None, 4),
    ('peat_moss', 'shapeless', [mc('moss_block'), mc('dirt')], None, 2),
    ('raptor_clicker', 'shaped', ['.N.', 'IBI', '.I.'], {'N': N, 'I': I, 'B': mc('stone_button')}, 1),
    ('dna_extractor', 'shaped', ['IGI', 'CPC', 'IRI'], {'I': I, 'G': G, 'C': C, 'P': P, 'R': R}, 1),
    ('dna_sequencer', 'shaped', ['IGI', 'COC', 'IRI'], {'I': I, 'G': G, 'C': C, 'O': O, 'R': R}, 1),
    ('dna_combinator_hybridizer', 'shaped', ['CGC', 'OSO', 'IRI'], {'C': C, 'G': G, 'O': O, 'S': mc('sticky_piston'), 'I': I, 'R': R}, 1),
    ('dna_synthesizer', 'shaped', ['IGI', 'CBC', 'IRI'], {'I': I, 'G': G, 'C': C, 'B': mc('brewing_stand'), 'R': R}, 1),
    ('embryonic_machine', 'shaped', ['IPI', 'GAG', 'IRI'], {'I': I, 'P': P, 'G': G, 'A': mc('amethyst_shard'), 'R': R}, 1),
    ('embryo_calcification_machine', 'shaped', ['IBI', 'CRC', 'IKI'], {'I': I, 'B': mc('bowl'), 'C': C, 'R': R, 'K': mc('iron_block')}, 1),
    ('incubator', 'shaped', ['GIG', 'KKK', 'IRI'], {'G': G, 'I': I, 'K': K, 'R': R}, 1),
    ('paleontologists_handbook', 'shapeless', [mc('book'), mc('egg'), mc('bone')], None, 1),
]


def crafting():
    for name, kind, a, b, count in RECIPES:
        if kind == 'shaped':
            shaped(name, a, b, count, 'equipment' if name.endswith('syringe') else 'misc')
        else:
            shapeless(name, a, count)


MACHINES = ['dna_extractor', 'dna_sequencer', 'dna_combinator_hybridizer', 'dna_synthesizer', 'embryonic_machine',
            'embryo_calcification_machine', 'incubator']


def tags_and_loot():
    w(os.path.join(RES, 'data/minecraft/tags/block/mineable/pickaxe.json'), {'replace': False, 'values': [pr(m) for m in MACHINES]})
    for m in MACHINES:
        w(os.path.join(DATA, 'loot_table/blocks', m + '.json'), {
            'type': 'minecraft:block', 'random_sequence': pr('blocks/' + m),
            'pools': [{'rolls': 1, 'bonus_rolls': 0, 'entries': [{'type': 'minecraft:item', 'name': pr(m)}],
                       'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})


# ================================================================================================ sounds

SOUNDS = {
    'block.lab.vial_click': ('vial_click', 'Glass vial clicks'), 'block.lab.gears': ('gears', 'Gears ratchet'),
    'block.lab.piston': ('piston', 'Press thumps'), 'block.lab.fluid': ('fluid', 'Fluid bubbles'),
    'block.lab.incubator_hum': ('incubator_hum', 'Incubator hums'), 'block.lab.done': ('done', 'Lab bell rings'),
    'block.lab.fail': ('fail', 'Machine clunks'), 'item.lab.syringe': ('syringe', 'Syringe draws blood'),
}


# Spinosaurus (the sound library's recordings, made by tools/sound_tools/library_sounds.py): event -> (files, range, subtitle)
SPINO_SOUNDS = {
    'roar': (['roar1', 'roar2'], 112, 'Spinosaurus roars'),
    'call': (['call1'], 112, 'Spinosaurus bellows a challenge'),
    'ambient': ([f'ambient{i}' for i in range(1, 5)], 40, 'Spinosaurus rumbles'),
    'threat': (['threat1'], 48, 'Spinosaurus snarls'),
    'breath': (['breath1'], 16, 'Spinosaurus breathes'),
    'chirp': (['chirp1', 'chirp2'], 20, 'Baby Spinosaurus chirps'),
    'attack': (['attack1', 'attack2'], 40, 'Spinosaurus snaps'),
    'hurt': ([f'hurt{i}' for i in range(1, 4)], 48, 'Spinosaurus bellows in pain'),
    'death': (['death1'], 64, 'Spinosaurus dies'),
    'step': ([f'step{i}' for i in range(1, 9)], 32, 'Heavy footsteps'),
}


def sounds():
    path = os.path.join(ASSETS, 'sounds.json')
    with open(path) as f:
        data = json.load(f)
    for k in [k for k in data if k.startswith('block.lab.') or k.startswith('item.lab.')]:
        del data[k]
    for event, (file, _) in SOUNDS.items():
        data[event] = {'subtitle': 'subtitles.prehistoricreborn.' + event,
                       'sounds': [{'name': pr('lab/' + file), 'volume': 1.0, 'attenuation_distance': 12}]}
    data['item.raptor_clicker.click'] = {'subtitle': 'subtitles.prehistoricreborn.item.raptor_clicker.click',
                                         'sounds': [{'name': pr(f'item/raptor_clicker{i}'), 'volume': 1.0, 'attenuation_distance': 32}
                                                    for i in range(1, 4)]}
    for event, (files, dist, _) in SPINO_SOUNDS.items():
        pitches = {'threat': [1.0, 0.9]}.get(event)
        entries = []
        for i, f in enumerate(files * (len(pitches) if pitches else 1)):
            e = {'name': pr('spinosaurus/' + f), 'attenuation_distance': dist}
            if pitches:
                e['pitch'] = pitches[i]
            entries.append(e)
        data['entity.spinosaurus.' + event] = {'subtitle': 'subtitles.prehistoricreborn.spinosaurus.' + event, 'sounds': entries}
    w(path, data)


# ================================================================================================ text

NAMES = {
    'block': {'dna_extractor': 'DNA Extractor', 'dna_sequencer': 'DNA Sequencer', 'dna_combinator_hybridizer': 'DNA Combinator / Hybridizer',
              'dna_synthesizer': 'DNA Synthesizer', 'embryonic_machine': 'Embryonic Machine',
              'embryo_calcification_machine': 'Embryo Calcification Machine', 'incubator': 'Incubator'},
    'item': {'dna_extraction_syringe': 'DNA Extraction Syringe', 'empty_test_tube': 'Empty Test Tube', 'blood_sample': 'Blood Sample',
             'storage_disc': 'Storage Disc', 'dna_nucleotides': 'DNA Nucleotides', 'dna': 'DNA', 'petri_dish': 'Petri Dish',
             'empty_syringe': 'Empty Syringe', 'embryo_syringe': 'Embryo Syringe', 'peat_moss': 'Peat Moss', 'hatched_egg': 'Hatched Egg'},
}

# item / machine -> lines (the first is the tooltip, the second its second line; all of them make the JEI information page)
INFO = {
    'dna_extraction_syringe': ['Use on a living creature with an Empty Test Tube in your inventory: a Blood Sample.',
                               'Start with Minecraft animals; later, the dinosaurs you hatch. 64 uses.'],
    'empty_test_tube': ['For the syringe\'s Blood Sample and the DNA Synthesizer\'s DNA.'],
    'blood_sample': ['DNA Extractor (with a Storage Disc): a DNA disc.', 'DNA Sequencer (with a disc of the same creature): a better disc.'],
    'storage_disc': ['Holds DNA. Mix discs in the Hybridizer to make a dinosaur\'s DNA.',
                     'Better quality makes a bigger, stronger, faster animal.'],
    'dna_nucleotides': ['The DNA Synthesizer needs one per DNA.'],
    'dna': ['Embryonic Machine, with a Petri Dish and an Empty Syringe.'],
    'petri_dish': ['For the Embryonic Machine.'],
    'empty_syringe': ['For the Embryonic Machine.'],
    'embryo_syringe': ['Embryo Calcification Machine, with an Egg: a dinosaur egg.'],
    'peat_moss': ['The Incubator\'s nest: one per egg hatched.'],
    'hatched_egg': ['Use it on the ground to let the baby out.',
                    'Every hatchling is wild: the hunters will attack you!'],
    'dna_extractor': ['Blood Sample + empty Storage Disc -> DNA disc (50-99 %).'],
    'dna_sequencer': ['Blood Sample + a disc of the same creature -> the disc, 10-25 % better.',
                      'With an empty disc: a new disc of 2-50 %.'],
    'dna_combinator_hybridizer': ['Hybridizer: mix the discs of a formula -> the dinosaur\'s DNA.',
                                  'Combinator (<-> button): two discs of one creature -> qualities added.'],
    'dna_synthesizer': ['Dinosaur DNA disc + Empty Test Tube + DNA Nucleotides -> DNA. The disc is kept.',
                        'Animal discs must be mixed in the Hybridizer first.'],
    'embryonic_machine': ['DNA + Petri Dish + Empty Syringe -> Embryo Syringe. Dinosaur DNA only.'],
    'embryo_calcification_machine': ['Embryo Syringe + Egg -> the dinosaur\'s egg.'],
    'incubator': ['Up to five eggs on Peat Moss -> Hatched Eggs.',
                  'Drag the slider under an egg: warm (above 50) hatches a male, cool a female.'],
    'paleontologists_handbook': ['Everything you need to know: making dinosaurs, formulas, taming, breeding, the animals.',
                                 'Every player gets one on first join. Craft another: Book + Egg + Bone.'],
    'raptor_clicker': ['Click: your Velociraptors come to you and calm down.',
                       'Sneak and click at a creature: they go after it.',
                       'Only raptors that imprinted on you when they hatched listen.'],
    'targeting_laser': ['Hold use to aim: every Indoraptor within 64 blocks watches the red dot.',
                        'Keep the dot on a target for a second and they attack it.'],
}

DINOS = {   # id: (name, formula, tameable / owned, a short line)
    'oviraptor': ('Oviraptor', 'Chicken + Parrot', 'Tameable: feed a wild one eggs (about 1 in 3).', 'Peaceful egg thief; a pet brings you eggs.'),
    'dilophosaurus': ('Dilophosaurus', 'Frog + Llama + Chicken', 'Cannot be tamed: lab-grown ones are wild too.', 'Pack hunter; spits blinding venom (block it with a shield).'),
    'tyrannosaurus_rex': ('Tyrannosaurus rex', 'Dilophosaurus + Ravager + Chicken', 'Cannot be tamed: lab-grown ones are wild too.', 'Attacks players on sight; T. rex team up.'),
    'tarbosaurus': ('Tarbosaurus', 'T. rex + Wolf + Sniffer', 'Cannot be tamed: lab-grown ones are wild too.', 'The T. rex\'s Asian cousin: a LOCKING BITE that holds you in its jaws and breaks bone, a nose that smells you out in the dark or invisible and follows blood trails, a feud with the T. rex, and it feeds its young. Five colour schemes.'),
    'vastatosaurus_rex': ('Vastatosaurus rex', 'T. rex + Ravager + Hoglin', 'Cannot be tamed: lab-grown ones are wild too.', 'Lives in families, lies in wait, crushes prey in its jaws.'),
    'giganotosaurus': ('Giganotosaurus', 'T. rex + Ravager + Polar Bear', 'Cannot be tamed: lab-grown ones are wild too.', 'The biggest land carnivore: a slashing bite that bleeds, hunts the T. rex. Four colour schemes.'),
    'spinosaurus': ('Spinosaurus', 'Baryonyx + Ravager + Axolotl', 'Cannot be tamed: lab-grown ones are wild too.', 'River hunter: lies in wait under the water, catches fish, fights every T. rex. Four colour schemes.'),
    'indominus_rex': ('Indominus rex', 'T. rex + Oviraptor + Squid + Frog', 'Cannot be tamed: lab-grown ones are wild too.', 'Camouflage and ambushes; attacks anything.'),
    'indoraptor': ('Indoraptor', 'Indominus rex + Dilophosaurus + Wolf', 'Cannot be tamed: lab-grown ones are wild too.', 'Night hunter; opens doors; follows the Targeting Laser.'),
    'scorpios_rex': ('Scorpios rex', 'T. rex + Spider + Cave Spider', 'Cannot be tamed: lab-grown ones are wild too.', 'Feral; venom quills (milk cures them).'),
    'distortus_rex': ('Distortus rex', 'T. rex + Spider + Ravager', 'Cannot be tamed: lab-grown ones are wild too.', 'Grabs its prey; drawn to light (drop a torch to escape).'),
    'velociraptor': ('Velociraptor', 'Chicken + Wolf + Fox', 'Partly tameable: be close when it hatches and it imprints on you; train it with a Raptor Clicker.', 'Pack hunter: flanks its prey, pounces, opens doors. Four colour schemes.'),
    'rugops': ('Rugops', 'Carnotaurus + Fox + Armadillo', 'Cannot be tamed: lab-grown ones are wild too.', 'The "wrinkle face": a scavenger that smells blood from afar, steals kills from bigger predators, flushes its face crest to intimidate, and goes for the wounded - but sizes up a strong foe first. Four colour schemes.'),
    'achillobator': ('Achillobator', 'Velociraptor + Polar Bear + Parrot', 'Cannot be tamed: lab-grown ones are wild too.', 'The giant Mongolian raptor: a heavy pounce that knocks down prey twice its size, a talon kick, sickle claws that bleed; hunts in packs and leads the Velociraptors; feather displays, mate calls and ritual dominance fights. Four colour schemes.'),
    'utahraptor': ('Utahraptor', 'Velociraptor + Horse + Wolf', 'Tameable and rideable: be close when it hatches and it imprints on you; hand-feed it raw beef until it bonds, then saddle it.', 'The biggest raptor: a family pack hunter whose pounce PINS prey under its giant sickle claws; drawn to trapped animals (the Utah megablock). Tamed, it guards you; saddled, you ride it and pounce on command. Five colour schemes.'),
    'carnotaurus': ('Carnotaurus', 'Chicken + Goat + Wolf', 'Cannot be tamed: lab-grown ones are wild too.', 'The horned bull: charges and rams, chameleon skin by night, hunts in pairs. Four colour schemes.'),
    'allosaurus': ('Allosaurus', 'Chicken + Wolf + Hoglin', 'Cannot be tamed: lab-grown ones are wild too.', 'Jurassic apex hunter: hatchet bite that bleeds, hunts giants in loose groups, raids camps at night. Four colour schemes.'),
    'metriacanthosaurus': ('Metriacanthosaurus', 'Allosaurus + Fox + Goat', 'Cannot be tamed: lab-grown ones are wild too.', 'The "moderately-spined lizard" of Jurassic England (Jurassic World Evolution): a low ridge of spines along its back that it raises and flushes in display, territorial - alone or in pairs, rivals settled in head-shoving contests -, leaps from forest cover onto its prey, hunts from dusk through the night. Four colour schemes.'),
    'herrerasaurus': ('Herrerasaurus', 'Chicken + Fox + Cat', 'Cannot be tamed: lab-grown ones are wild too.', 'One of the first dinosaurs: a lone Triassic ambusher - waits in cover or the dark, pounces, grips its prey in its flexible jaws and grasping hands. Four colour schemes.'),
    'guanlong': ('Guanlong', 'Chicken + Parrot + Wolf', 'Cannot be tamed: lab-grown ones are wild too.', 'The "crowned dragon", an early tyrannosaur: a small, long-legged family hunter with a tall, thin, fragile crest - males duel and court by crest display, never by head-butting; leaps at its prey. Four colour schemes.'),
    'smilodon': ('Smilodon', 'Ocelot + Wolf + Polar Bear', 'Cannot be tamed: lab-grown ones are wild too (one named Diego leaves players alone).', 'The sabre-toothed cat (a mammal, grown in an embryo pod): stalks and ambushes from cover, pounces, pins its prey and stabs with its sabres, hunts big game with its pride, cares for its wounded. Four coats.'),
    'suchomimus': ('Suchomimus', 'Baryonyx + Cod + Frog', 'Cannot be tamed: lab-grown ones are wild too.', 'The "crocodile mimic": stands in the shallows like a heron, snaps fish out of the river and drags whatever comes to the water\'s edge in; sickle thumb claws that bleed; rival of the Baryonyx, gives way to the Spinosaurus. Four colour schemes.'),
    'ceratosaurus': ('Ceratosaurus', 'Chicken + Fox + Hoglin', 'Cannot be tamed: lab-grown ones are wild too.', 'Horned river hunter: lurks in the water and lunges, catches fish, blade teeth that bleed, rival of the Allosaurus, fears the Spinosaurus and lava. Four colour schemes.'),
    'compsognathus': ('Compsognathus', 'Chicken + Rabbit + Silverfish', 'Tameable: hand-feed it raw chicken or rabbit (about 1 in 3; other meat less often).', 'The "compy": timid alone, bold in a pack; a pet fetches items, warns you of monsters, and a pack of them harasses your foes. Four colour schemes.'),
    'microceratus': ('Microceratus', 'Chicken + Rabbit + Cat', 'Tameable: hand-feed it sweet or glow berries (about 1 in 3; other plant food less often). Sneak up on it.', 'The tiniest ceratopsian: skittish herds that scatter every which way and hide in the undergrowth; a pet forages berries and mushrooms for you, warns you of danger from afar and runs rings round your attackers. Four colour schemes.'),
    'microraptor': ('Microraptor', 'Chicken + Parrot + Bat', 'Tameable: hand-feed it raw cod or salmon (about 1 in 3; other small prey less often).', 'The four-winged glider: climbs trees and glides down, steals shiny things, drawn to lanterns; a pet rides on your shoulder, slows your fall and spots hidden monsters. Four colour schemes.'),
    'protoceratops': ('Protoceratops', 'Chicken + Armadillo + Rabbit', 'Tameable: hand-feed it a dead bush, cactus or beetroot (about 1 in 3; grass, ferns, berries and wheat less often).', 'The sheep-sized ceratopsian of the Fighting Dinosaurs: fierce against raptors - it clamps its parrot beak on one and holds on (broken bone); nesting colonies, frill display; a pet guards you, digs up finds in sand and gravel and excavates suspicious blocks. Four colour schemes.'),
    'hypsilophodon': ('Hypsilophodon', 'Chicken + Rabbit + Goat', 'Tameable: hand-feed it sweet berries or carrots (about 1 in 3; other plant food less often).', 'The little gazelle of the fern brakes: herds with a lookout, zig-zag sprints that make blows miss; a pet speeds you up when you run together, digs up roots for you and leads you home when shown a compass. Four colour schemes.'),
    'quetzalcoatlus': ('Quetzalcoatlus', 'Pteranodon + Phantom + Camel', 'Tame it by hand-feeding a wild one raw meat until it trusts you (a youngster takes one meal); saddle it to ride and fly it.', 'The largest animal ever to fly (~10.5 blocks of wingspan, giraffe-tall on the ground): stalks the ground on all fours and swallows small prey whole, vaults into the air off its arms, rides the thermals for miles - and knocks elytra fliers and Pteranodon riders out of its sky (Jurassic World Dominion); males spar with crest displays. Four colour schemes.'),
    'pteranodon': ('Pteranodon', 'Parrot + Phantom + Salmon', 'Tameable: a hatchling bonds with you; win an adult over with fish. Saddle it to fly it.', 'The crested pterosaur: fishing dives, snatches prey and carries it off; a flying mount. Four colour schemes.'),
    'dimorphodon': ('Dimorphodon', 'Parrot + Bat + Cod', 'Cannot be tamed: lab-grown ones are wild too.', 'The little toothed pterosaur: climbs and clings to trunks and cliffs, short frantic flights, snaps up insects, frogs and fish; its flock swarms whatever threatens it or its nest. Four colour schemes.'),
    'gallimimus': ('Gallimimus', 'Chicken + Horse + Rabbit', 'Cannot be tamed, but a chick imprints on whoever hatches or feeds it.', 'The ostrich dinosaur: the fastest runner; flocks that wheel together and stampede, leaping logs and bowling you over; races riders. Four colour schemes.'),
    'triceratops': ('Triceratops', 'Chicken + Cow + Goat', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.', 'Peaceful three-horned grazer: lives in herds, defends its calves, warns you off - then charges. Four colour schemes.'),
    'ankylosaurus': ('Ankylosaurus', 'Chicken + Armadillo + Turtle', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.', 'The living tank: osteoderm armour (its belly is the weak spot), a bone-breaking tail club, hunkers down when threatened, can be flipped onto its back. Four colour schemes.'),
    'stegosaurus': ('Stegosaurus', 'Chicken + Pig + Armadillo', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.', 'Peaceful plated browser: easily startled, plates flush red when alarmed, swings its spiked tail (the thagomizer) at anything near its calves. Four colour schemes.'),
    'styracosaurus': ('Styracosaurus', 'Triceratops + Goat + Armadillo', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.', 'Peaceful spiked ceratopsian: a goring nasal-horn charge, a spiked frill that hurts whatever bites it, herds that ring their calves facing outward; warns you off, then charges. Four colour schemes.'),
    'sinoceratops': ('Sinoceratops', 'Triceratops + Mooshroom + Goat', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.', 'Gentle crowned ceratopsian (Fallen Kingdom): curious - it sniffs and licks players lying down; territorial but calmed by food; rams free of a predator that bites it; stampedes from lab hybrids. Four colour schemes.'),
    'pachycephalosaurus': ('Pachycephalosaurus', 'Chicken + Goat + Sheep', 'Cannot be tamed, but a calf imprints on whoever hatches or feeds it.', 'The dome-head: territorial - warns you off, then rams; the dome throws you, knocks you out of boats and minecarts and dents them, smashes through weak walls; rival males hold head-butting contests. Taunt it (hit it, throw or shoot anything at it, ignore its warning, ring a bell or blow a horn near it) and it holds a grudge: hide behind a door or a fence and it backs off and rams it down. Four colour schemes.'),
    'stygimoloch': ('Stygimoloch', 'Pachycephalosaurus + Goat + Rabbit', 'Cannot be tamed, but a calf imprints on whoever hatches or feeds it.', 'The little "horned devil" of Fallen Kingdom: a dome-head with a crown of horns - everything of the Pachycephalosaurus (the ram, the grudge, ramming down doors), smaller and quicker, and its horns rake what it rams (bleeding). Its charge bowls over everything in its way; shut in a small pen it gets restless and rams the walls until a weak one gives; it warns you off with a crown display. Four colour schemes.'),
    'parasaurolophus': ('Parasaurolophus', 'Chicken + Cow + Horse', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.', 'Peaceful crested duck-bill: herds, a far-carrying alarm call that sets every plant-eater running, stampedes on two legs. Four colour schemes.'),
    'iguanodon': ('Iguanodon', 'Parasaurolophus + Horse + Armadillo', 'Cannot be tamed, but a calf imprints on whoever hatches or feeds it.', 'The thumb-spiked herd animal: corner it and it stabs with its thumb spikes (bleeding, shields knocked aside); a herd of three or more STANDS TOGETHER against a predator instead of running; the herd treks to new nesting grounds. Five colour schemes.'),
    'brachiosaurus': ('Brachiosaurus', 'Chicken + Camel + Sniffer', 'Cannot be tamed (far too big), but a calf imprints on whoever hatches or feeds it.', 'The gentle giant: ~13 blocks tall, browses the tree tops (rearing up for the highest leaves), eats from your hand - and sneezes. Four colour schemes.'),
    'diplodocus': ('Diplodocus', 'Brachiosaurus + Llama + Sniffer', 'Cannot be tamed (far too big), but a calf imprints on whoever hatches or feeds it.', 'One of the longest dinosaurs (~26 blocks): a whip tail whose lash cracks like a gunshot, rears up in a tripod on its tail, sweeps its long neck across the ground, rakes branches bare; hatchlings hide in the forest. Four colour schemes.'),
    'mamenchisaurus': ('Mamenchisaurus', 'Diplodocus + Llama + Camel', 'Cannot be tamed (far too big), but a calf imprints on whoever hatches or feeds it.', 'The longest neck of any animal (half of its ~26 blocks): feeds over a huge area from one spot - across rivers and ravines - loves bamboo, keeps the lookout for every plant-eater, swings a tail club; riders racing through the herd set it stampeding (The Lost World). Four colour schemes.'),
    'apatosaurus': ('Apatosaurus', 'Brachiosaurus + Cow + Sniffer', 'Cannot be tamed (far too big), but a calf imprints on whoever hatches or feeds it.', 'The whip-tailed giant of the Gyrosphere valley: a supersonic tail crack, herds that keep their calves in the middle, mourn their dead and stampede from fire; ground-shaking steps. Four colour schemes.'),
    'brontosaurus': ('Brontosaurus', 'Apatosaurus + Camel + Goat', 'Cannot be tamed (far too big), but a calf imprints on whoever hatches or feeds it.', 'The "thunder lizard", the Apatosaurus\' cousin with a longer, higher neck: everything of the Apatosaurus (the whip crack, the mourning herd, the stampede), plus a THUNDER STOMP whose shockwave throws everything back, a NECK SLAM into whatever is beside it, neck-sparring males and a far-carrying infrasound rumble. Five colour schemes.'),
    'camarasaurus': ('Camarasaurus', 'Brachiosaurus + Camel + Goat', 'Cannot be tamed (far too big), but a calf imprints on whoever hatches or feeds it.', 'The commonest sauropod of the Morrison: boxy and blunt-nosed; spoon teeth that crop the tough plants others leave (it chews twigs), herds that migrate in a column, trumpeting calls, calves that hide; a crushing rear-up stomp. Four colour schemes.'),
    'nigersaurus': ('Nigersaurus', 'Diplodocus + Sheep + Rabbit', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.', 'The "Mesozoic cow": a small sauropod with a vacuum-cleaner head - a wide, flat muzzle with 500 teeth carried at the ground - it mows grass, ferns and flowers in wide sweeps, cutting paths through the vegetation, and sheds worn teeth as it goes; herds by rivers, escapes into deep water, swings its tail. Big hunters can take an adult. Four colour schemes.'),
    'dreadnoughtus': ('Dreadnoughtus', 'Brachiosaurus + Ravager + Camel', 'Cannot be tamed (far too big), but a calf imprints on whoever hatches or feeds it.', 'The titanosaur that "fears nothing", the heaviest animal in the mod (~26 blocks): osteoderm-armoured hide, unshakeable, a tail swipe that sends attackers flying, earth-shaking steps; it shoulders through forests, strips the plants bare, males boom with a blown-up throat sac, eggs buried in warm ground. Four colour schemes.'),
    'therizinosaurus': ('Therizinosaurus', 'Gallimimus + Panda + Polar Bear', 'Cannot be tamed (too big and too dangerous), but a calf imprints on whoever hatches or feeds it.', 'The scythe-clawed giant: a peaceful browser that slashes with metre-long claws (they bleed) and impales big predators; territorial; near-blind - keep still and it loses you. Four colour schemes.'),
    'corythosaurus': ('Corythosaurus', 'Parasaurolophus + Parrot + Sheep', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.', 'The helmet-crested duck-bill: a booming call that carries far and gathers its herd, males show off their crests in bright breeding colours, takes to the water to escape hunters, stampedes with the Parasaurolophus. Four colour schemes.'),
    'edmontosaurus': ('Edmontosaurus', 'Parasaurolophus + Cow + Turtle', 'Cannot be tamed (far too big), but a calf imprints on whoever hatches or feeds it.', 'The big crestless duck-bill, favourite prey of the T. rex: enormous herds that migrate, stand off against hunters until one breaks ranks, males flush their fleshy combs and bellow through their nasal sacs; it survives bites to its tail and wears the scars. Four colour schemes.'),
    'lambeosaurus': ('Lambeosaurus', 'Parasaurolophus + Goat + Llama', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.', 'The hatchet-crested duck-bill, the biggest of them: its herd posts sentinels that stand watch on their hind legs and take turns, two alarm calls - the herd runs from big hunters and mobs small ones - takes to the water, loves berries and flowers. Four colour schemes.'),
    'dimetrodon': ('Dimetrodon', 'Frog + Armadillo + Hoglin', 'Cannot be tamed: lab-grown ones are wild too.', 'The sail-backed synapsid (not a dinosaur): basks side-on to the morning sun, its sail flushing warm - sluggish when cold, fast and fierce when warm; lies in wait at the water\'s edge and in the dark; two kinds of teeth that grip and slice; warns you off with a sail display. Four colour schemes.'),
    'mutadon': ('Mutadon', 'Oviraptor + Phantom + Bat', 'Cannot be tamed: lab-grown ones are wild too.', 'Flying raptor that dives from the sky and carries its prey off.'),
    'spinoraptor': ('Spinoraptor', 'Spinosaurus + Velociraptor', 'Cannot be tamed: lab-grown ones are wild too.', 'Dr. Wu\'s Spinosaurus x Velociraptor hybrid (Jurassic World Evolution): pack hunter that pounces and pins with its sickle claws, swims and fishes, raises its sail before it attacks, shrugs off slowness, poison and venom; agitated when kept alone. Four colour schemes, one bioluminescent.'),
    'ankylodocus': ('Ankylodocus', 'Ankylosaurus + Diplodocus', 'Cannot be tamed (far too big), but a calf imprints on whoever hatches or feeds it.', 'The largest lab hybrid (~27 blocks): a Diplodocus in Ankylosaurus armour - a bone-breaking tail club on the end of a whip tail, chainmail osteoderms that turn arrows, spikes that hurt whatever bites it, a warning swing that sends predators off; a gentle plant-eater otherwise. Four colour schemes.'),
    'raphus_rex': ('Raphus rex', 'T. rex + Dodo', 'Cannot be tamed: lab-grown ones are wild too.', 'The DodoRex (ARK): a feathered T. rex with a dodo\'s hooked beak - it crushes shields and armour, hooks and flings you, puffs up in a feather display, and can\'t resist dropped fruit. Four colour schemes.'),
    'mosasaurus': ('Mosasaurus', 'Dolphin + Guardian + Turtle', 'Cannot be tamed: lab-grown ones are wild too.', 'The giant of the Jurassic World lagoon: never leaves the water, leaps out at prey, drags you under, capsizes boats. Four colour schemes.'),
    'dunkleosteus': ('Dunkleosteus', 'Cod + Guardian + Pufferfish', 'Cannot be tamed: lab-grown ones are wild too.', 'The armoured "bone-head" fish of the Devonian seas: bony blades that cut through armour and smash shields, jaws so fast they suck prey in, an armoured front and a soft rear; lies in wait and lunges, bites through boats, coughs up bones. Suffocates on land. Four colour schemes.'),
    'baryonyx': ('Baryonyx', 'Chicken + Salmon + Turtle', 'Cannot be tamed: lab-grown ones are wild too.', 'Fish-eater: hooks fish out of the water, swims, fears no fire; siblings avenge each other.'),
}
DINOS['proceratosaurus'] = ('Proceratosaurus', 'Chicken + Fox + Parrot', 'Cannot be tamed: lab-grown ones are wild too.', 'An early tyrannosaur with a nasal crest: fast scissor bites, leaps, hunts in small groups, flushes its crest in display - and runs from the big predators. Four colour schemes.')
DINOS['carcharodontosaurus'] = ('Carcharodonto- saurus', 'Allosaurus + Ravager + Wolf', 'Cannot be tamed: lab-grown ones are wild too.', 'The "shark-toothed lizard" of the Kem Kem (~16 blocks): serrated blade teeth whose bites bleed and won\'t close, Bloodrage and a killing frenzy after every kill, a war cry that rallies its mate, a tail sweep; follows the blood trail, challenges the Spinosaurus. Four colour schemes.')
DINOS['segisaurus'] = ('Segisaurus', 'Dilophosaurus + Rabbit + Camel', 'Tameable: hand-feed it raw rabbit or chicken (about 1 in 3; spider eyes and other meat less often).',
                       'A goose-sized desert runner of the Early Jurassic dunes: hunts small prey and insects, shelters from the '
                       'midday heat, sand-bathes; a pet is a Dune Scout - it excavates suspicious sand, digs up finds and warns '
                       'you of unseen mobs. Four colour schemes.')
DINOS['othnielia'] = ('Othnielia', 'Hypsilophodon + Rabbit + Parrot', 'Tameable: hand-feed it ferns or wheat seeds (about 1 in 3; other seeds, wheat and carrots less often).',
                      'The little runner of the Morrison that lives in the giants\' shadow: keeps to the sauropods, gleans round their feet, '
                      'hops out from under them, and its sentinel\'s alarm warns the whole herd - the giants too; zig-zag dashes. '
                      'A pet that warns you of danger, rallies your giants and keeps watch while you sleep. Four colour schemes.')
DINOS['ornithomimus'] = ('Ornithomimus', 'Gallimimus + Parrot + Fox', 'Cannot be tamed, but a chick imprints on whoever hatches or feeds it.',
                         'The "bird mimic": a smaller, faster, feathered cousin of the Gallimimus - small skittish flocks, a '
                         'swerving escape, a wing display of its feathered arms, a kick when cornered; an omnivore that pecks up '
                         'chickens, rabbits, eggs and berries. Four colour schemes.')
DINOS['coelurus'] = ('Coelurus', 'Compsognathus + Rabbit + Fox', 'Cannot be tamed: lab-grown ones are wild too.',
                     'The "hollow tail" of the Morrison Formation: a light, long-legged sprinter that runs small prey down and '
                     'snatches it on the run, picks insects out of the grass and waits at the edge of the big hunters\' kills; '
                     'it darts away from anything big in a zig-zag and only takes on a player in a group. Four colour schemes.')
DINOS['majungasaurus'] = ('Majungasaurus', 'Carnotaurus + Goat + Hoglin', 'Cannot be tamed: lab-grown ones are wild too.', 'The cannibal of Madagascar: a stocky abelisaurid with a horn on its forehead - lies in wait in cover, bites and holds on, hunts young sauropods, shows its horn to rivals, and eats its own kind. Four colour schemes.')
DINOS['chilesaurus'] = ('Chilesaurus', 'Gallimimus + Fox + Goat', 'Cannot be tamed, but a chick imprints on whoever hatches or feeds it.',
                        'The "platypus dinosaur" of Jurassic Chile: a plant-eater on a meat-eater\'s frame. It crops ferns and '
                        'low leaves with a beaked snout and leaf-shaped teeth, lives in big herds - and bluffs small hunters, '
                        'rearing up with its arms spread like a theropod; cornered, it swipes with its blunt claws. Four colour schemes.')
DINOS['maiasaura'] = ('Maiasaura', 'Parasaurolophus + Chicken + Turtle', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.',
                      'The "good mother lizard" of Egg Mountain: nests in colonies - mounds of earth heaped with plants -, its hatchlings '
                      'stay in the nest and are fed by the adults, who stand guard and mob egg thieves (Oviraptor, Troodon, foxes, '
                      'you breaking an egg); huge herds that migrate. Four colour schemes.')
DINOS['troodon'] = ('Troodon', 'Velociraptor + Fox + Cave Spider', 'Tame it by hand-feeding it raw rabbit, chicken or cod.',
                    'The big-brained, big-eyed night hunter of the Late Cretaceous: it sleeps by day and hunts in packs at '
                    'night, eyes shining; its venomous bite slows, then paralyses - it bites and backs off while the venom '
                    'works. The male broods the clutch. Tamed, a night watcher: Night Vision in the dark near it, and the '
                    'monsters it spots in the dark glow. Four colour schemes.')
DINOS['alvarezsaurus'] = ('Alvarezsaurus', 'Compsognathus + Armadillo + Silverfish', 'Cannot be tamed: lab-grown ones are wild too.',
                          'A tiny, long-legged alvarezsaurid with one great thumb claw: it digs into the ground after insects, '
                          'hears silverfish in infested stone and claws them out, forages by night with big eyes and owl-like ears, '
                          'and bolts at its flock\'s alarm call. Players: only a flock, or a lone one at a hurt or sleeping player. Four colour schemes.')
DINOS['leaellynasaura'] = ('Leaellynasaura', 'Hypsilophodon + Fox + Polar Bear',
                           'Tameable: hand-feed it ferns, sweet berries or glow berries (about 1 in 3; other plant food less often).',
                           'The polar dinosaur of Dinosaur Cove: huge night eyes, a tail three times its length wrapped round it '
                           'at rest; never freezes, grazes under the snow; clans follow a matriarch with a sentry on watch; a pet '
                           'keeps you warm and spots monsters in the dark. Four colour schemes.')
DINOS['zhenyuanopterus'] = ('Zhenyuanopterus', 'Pteranodon + Salmon + Frog', 'Cannot be tamed: lab-grown ones are wild too.',
                            'The boreopterid lake fisher of the Yixian: a long, low snout lined with needle teeth - a fish trap. It '
                            'wades into the shallows or sits on the water like a duck and sweeps its open jaws sideways to trap '
                            'fish; launches off land or water, perches on cliffs and treetops. Never hunts players. Four colour schemes.')
DINOS['moganopterus'] = ('Moganopterus', 'Pteranodon + Salmon + Axolotl', 'Tame it by hand-feeding a wild one fish until it trusts you (a youngster takes one meal); saddle it to ride and fly it.',
                         'The big fishing pterosaur with the needle head (a ~95 cm skull, ~7 blocks of wingspan): wades into the '
                         'shallows and snaps fish out with its comb of long needle teeth, skims low over lakes with its lower jaw '
                         'in the water, rides the thermals, roosts and nests in colonies - and defends its nest with the gape. '
                         'Never hunts players. Four colour schemes.')
DINOS['tropeognathus'] = ('Tropeognathus', 'Pteranodon + Dolphin + Phantom', 'Tame it by hand-feeding a wild one fish until it trusts you (a youngster takes one meal); saddle it to ride and fly it.',
                          'The great toothed sea pterosaur of Brazil (~8.3 blocks of wingspan; Walking with Dinosaurs\' "Ornithocheirus"): '
                          'soars over the sea like an albatross with hardly a wingbeat, skims the water for fish with the keel under its '
                          'chin, sets out on long voyages and comes home to its colony, where the males flush their keel crests red, '
                          'display and slap their crests together for the females. Never hunts players. Four colour schemes.')
DINOS['ludodactylus'] = ('Ludodactylus', 'Pteranodon + Axolotl + Cod', 'Cannot be tamed: lab-grown ones are wild too.',
                         'The "toy finger" pterosaur of Cretaceous Brazil - a Pteranodon-like crest on a toothed snout: fishing '
                         'dives, the quad launch, cliff-top perches by the water, nesting colonies that mob intruders, a clockwork '
                         'crest display - and now and then a leaf caught in its jaws to cough up. Four colour schemes.')
DINOS['cearadactylus'] = ('Cearadactylus', 'Dimorphodon + Salmon + Parrot', 'Cannot be tamed: lab-grown ones are wild too.',
                          'The toothed fish-grabber of the Santana lagoons: long jaws ending in a rosette of interlocking fangs; it '
                          'skims open water for fish, perches on cliffs and treetops, vaults into the air off all fours and snatches '
                          'small prey in its jaws. Never hunts people - but its colony dives at anyone near its nest. Four colour schemes.')
DINOS['mussaurus'] = ('Mussaurus', 'Brachiosaurus + Rabbit + Turtle', 'Cannot be tamed, but a chick imprints on whoever hatches or feeds it.',
                      'The "mouse lizard" of Patagonia, an early cousin of the sauropods: its tiny hatchlings walk on all four '
                      'legs and rise onto two as they grow. Hatchlings keep to a creche at the nesting ground, juveniles roam '
                      'in their own cohort, adults alone or in small herds; it rears up to browse, and fights with its big '
                      'thumb claw and its tail. Four colour schemes.')
DINOS['chasmosaurus'] = ('Chasmosaurus', 'Triceratops + Sheep + Parrot', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.',
                         'The long-frilled "opening lizard" of Late Cretaceous Alberta: its huge, open frill is a display, not armour - it '
                         'flushes with colour and is tilted and waved at rivals, mates and enemies. Short horns: it bluffs first (a mock '
                         'charge that pulls up short), bites with its sharp beak up close, rings its calves. Four colour schemes.')
DINOS['vectipelta'] = ('Vectipelta', 'Ankylosaurus + Pufferfish + Rabbit', 'Cannot be tamed, but a calf imprints on whoever hatches or feeds it.',
                       'A small, spiky armoured dinosaur from the Isle of Wight (named in 2023): blade-like spikes that cut whatever '
                       'bites or claws at it, a sacral shield over its hips, no tail club - it swipes its spiked tail and throws its '
                       'spiked flank sideways into attackers. It crouches belly-down when threatened (it can\'t be flipped then). '
                       'Alone or in small groups. Four colour schemes.')
DINOS['livyatan'] = ('Livyatan', 'Mosasaurus + Dolphin + Squid', 'Cannot be tamed: lab-grown ones are wild too.',
                     'The raptorial sperm whale of the Miocene seas (~16 blocks), with the largest teeth of any animal in both '
                     'jaws: an air-breather that surfaces to blow, echolocates its prey through murky water, stuns it with a '
                     'click, rams boats and giants with its great forehead, grips and tears, drags you under; hunts with its '
                     'pod, fights the Mosasaurus. Four colour schemes.')
DINOS['mammoth'] = ('Woolly Mammoth', 'Sniffer + Polar Bear + Llama', 'Tamed by bonding: a calf imprints on whoever hatches it; that friend feeds it apples to tame it, then saddles and rides it.',
                    'The woolly mammoth of the Ice Age steppe (a mammal, grown in an embryo pod): long spiralling tusks, a trunk that '
                    'trumpets, fetches and sprays, a shaggy coat that never freezes. Matriarchal herds ring their calves; it mourns its dead. '
                    'A MOUNT with two seats: a charge that throws small mobs aside, a trumpet and a stomp. Four coats.')
DINOS['deinotherium'] = ('Deinotherium', 'Mammoth + Panda + Mooshroom', 'Cannot be tamed or ridden, but a calf imprints on whoever hatches or feeds it.',
                         'The hoe-tusker, a giant proboscidean mammal (grown in an embryo pod): long legs, a short trunk and two '
                         'great tusks on its lower jaw curving down and back. It browses trees with its trunk, strips bark and pulls '
                         'down branches, hooks and shoves with its tusks, charges what threatens its herd, wallows in mud - and a bull '
                         'in musth is best left alone. Four hides.')
DINOS['elasmotherium'] = ('Elasmotherium', 'Goat + Horse + Polar Bear', 'Tameable: the player a calf imprinted on wins its trust by hand-feeding it (a few meals); tamed, it follows, stays when told and defends them - saddled, a grown one is ridden: a fast gallop, the jump key its horn charge.',
                          'The "Siberian unicorn" (a mammal, grown in an embryo pod): a giant woolly rhinoceros with one huge horn. It '
                          'paws, snorts and CHARGES in a long straight gallop - the faster, the harder the gore. Bulls duel with '
                          'their horns, mothers charge without warning; it sweeps snow aside to graze. Four woolly coats.')
DINOS['arsinoitherium'] = ('Arsinoitherium', 'Elasmotherium + Goat + Turtle', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.',
                           'The great two-horned embrithopod of the Eocene mangroves (a mammal, grown in an embryo pod): a rhino-sized browser '
                           'with a huge pair of hollow horns over the nose. It fights up close - a horn butt that shoves you back - holds horn '
                           'contests, bellows over its territory, drums the ground in alarm, wades, wallows and swims. Four colourings.')
DINOS['paraceratherium'] = ('Paraceratherium', 'Horse + Camel + Llama', 'Tamed by hand-feeding: a calf imprints on whoever hatches or first feeds it, and when they have fed it enough it is theirs - saddled, a grown one is the biggest mount (two seats; the jump key stomps, kicks or swings its neck).',
                            'The largest land mammal ever - a giant hornless rhino (grown in an embryo pod), ~4.8 blocks at the '
                            'withers, its head 7 up: it browses the tree tops with its prehensile lip, takes dust baths, drinks '
                            'rarely; a calf shelters under its mother, who guards it fiercely; males fight by necking; it stomps, '
                            'kicks and swings its neck. Four coats.')
DINOS['leptictidium'] = ('Leptictidium', 'Rabbit + Fox + Armadillo',
                         'Tameable: hand-feed it spider eyes (about 1 in 3; raw rabbit, chicken or fish, then berries, less often).',
                         'A tiny hopping insect-eater of the Messel rainforest (a mammal, grown in an embryo pod): a long twitching '
                         'snout, big ears, long hind legs and a very long tail. Skittish prey for everything bigger - it freezes, '
                         'rears up to look, then bolts in zig-zag hops; always hungry, it snuffles the leaf litter for grubs. A pet '
                         'is the Snuffler: it sniffs out hidden dangers (infested stone, tripwires, TNT, sculk, spawners) and hunts '
                         'silverfish. Four colour schemes.')
DINOS['megatherium'] = ('Megatherium', 'Panda + Polar Bear + Armadillo', 'Cannot be tamed (too big), but a calf imprints on whoever brings it out of its pod or feeds it.',
                        'The giant ground sloth (a mammal, grown in an embryo pod): 6 m and 4 tonnes, it walks on its knuckles and rears '
                        'up on its hind legs and tail to browse the tree tops and to threaten. Huge claws that make wounds bleed; a hide '
                        'studded with bony ossicles; it stands its ground against any hunter, steals their kills and hates insects. Four coats.')
DINOS['patagotitan'] = ('Patagotitan', 'Dreadnoughtus + Sniffer + Panda', 'Cannot be tamed (far too big), but a calf imprints on whoever hatches or feeds it.',
                        'The giant of Patagonia, the BIGGEST animal in the mod (~34 blocks): a titanosaur whose infrasound call '
                        'carries far - its herd gathers, other sauropods answer -, herds trekking side by side, earth-shaking '
                        'steps that scatter small animals, a titanic stomp that knocks everything round it off its feet, a '
                        'sweeping tail; it walks through forests, guards its calves fiercely, and the calves hide under the '
                        'trees. Four colour schemes.')
DINOS['hyaenodon'] = ('Hyaenodon', 'Wolf + Fox + Hoglin', 'Cannot be tamed: lab-grown ones are wild too.',
                      'The giant hyaenodont (a mammal, grown in an embryo pod): a pack hunter with a huge, long skull - a '
                      'bone-crushing bite that goes through armour and cracks shields, a lunge; the pack flanks, whoops, '
                      'mobs other hunters off their kills and squabbles over the carcass by rank. Four coats.')
# Titanis (wave 5: the terror bird)
DINOS['titanis'] = ('Titanis', 'Chicken + Wolf + Ravager', 'Cannot be tamed: lab-grown ones are wild too.',
                    'The terror bird: a 2 m flightless predatory bird with a huge hooked beak - flurries of hatchet strikes '
                    '(attack and retreat), small prey seized and slammed against the ground, a talon kick; one of the fastest '
                    'runners; pairs hunt together (one flushes, one waits in ambush), ambushes from long grass, whistling '
                    'calls, a crest-and-wing display, steals kills from smaller hunters. Four colour schemes.')
DINOS['kairuku'] = ('Kairuku', 'Chicken + Dolphin + Salmon', 'Cannot be tamed, but a chick imprints on whoever hatches or feeds it (raw fish).',
                    'The giant penguin of Oligocene New Zealand (~1.3 blocks tall, a long spear of a bill, the longest flippers of '
                    'any penguin): it flies under water after fish and squid, porpoises out of the water when it flees a sea '
                    'predator, waddles on land and toboggans on its belly over snow and ice. Colonies on the coast: the braying '
                    'ecstatic display, mutual preening, a single egg brooded on its feet, chicks in a creche, the huddle that '
                    'keeps you warm. Harmless: it only pecks back. Four plumages.')
for d, (n, f, tame, line) in DINOS.items():
    INFO[d + '_spawn_egg'] = [line, f'DNA formula: {f}.', tame]
    INFO[d + '_egg'] = [f'Incubate it (Incubator, Peat Moss), or place it and let it hatch.', f'DNA formula: {f}.']
INFO['mosasaurus_egg'] = ['Incubate it, or place it in water (it can lie on the bottom) and let it hatch: the young one swims off.',
                          'DNA formula: Dolphin + Guardian + Turtle.']
INFO['dunkleosteus_egg'] = ['A clutch of fish eggs: place it in water (it lies on the bottom) and let it hatch, or incubate it - the fry need water.',
                            'DNA formula: Cod + Guardian + Pufferfish.']
INFO['livyatan_egg'] = ['An embryo pod (a whale is a mammal: the lab grows its calf in an artificial womb): place it in water (it can lie on the bottom) and let it hatch, or incubate it - the calf needs water.',
                        'DNA formula: Mosasaurus + Dolphin + Squid (needs a hatched Mosasaurus\'s DNA).']

LANG = {
    'tooltip.prehistoricreborn.dna.species': 'Species: %s',
    'tooltip.prehistoricreborn.dna.quality': 'DNA quality: %s%%',
    'tooltip.prehistoricreborn.dna.male': 'Male',
    'tooltip.prehistoricreborn.dna.female': 'Female',
    'tooltip.prehistoricreborn.dna.code': 'Genetic code: %s',
    'tooltip.prehistoricreborn.dna.reproduction.sexual': 'Male and female',
    'tooltip.prehistoricreborn.dna.reproduction.sex_changing': 'Male and female (can change sex)',
    'tooltip.prehistoricreborn.dna.reproduction.asexual': 'No sex: lays eggs alone',
    'tooltip.prehistoricreborn.hold_shift': 'Hold Shift for instructions',
    'message.prehistoricreborn.syringe.no_tube': 'You need an Empty Test Tube.',
    'message.prehistoricreborn.syringe.sampled': 'Blood sample taken: %s',
    'gui.prehistoricreborn.lab.screen.working': 'Working... %s left',
    'gui.prehistoricreborn.lab.screen.idle.dna_extractor': 'Add blood + an empty disc',
    'gui.prehistoricreborn.lab.screen.idle.dna_sequencer': 'Add blood + a disc',
    'gui.prehistoricreborn.lab.screen.idle.dna_combinator': 'Add 2 discs of a creature',
    'gui.prehistoricreborn.lab.screen.idle.dna_hybridizer': 'Add the discs of a formula',
    'gui.prehistoricreborn.lab.screen.idle.dna_synthesizer': 'Add a dinosaur DNA disc',
    'gui.prehistoricreborn.lab.screen.idle.embryonic_machine': 'DNA + petri dish + syringe',
    'gui.prehistoricreborn.lab.screen.idle.embryo_calcification_machine': 'Embryo syringe + an egg',
    'gui.prehistoricreborn.lab.screen.idle.incubator': 'Add eggs and peat moss',
    'gui.prehistoricreborn.lab.mode.combinator': 'DNA Combinator',
    'gui.prehistoricreborn.lab.mode.hybridizer': 'DNA Hybridizer',
    'gui.prehistoricreborn.lab.mode.to_combinator': 'Switch to the DNA Combinator',
    'gui.prehistoricreborn.lab.mode.to_hybridizer': 'Switch to the DNA Hybridizer',
    'gui.prehistoricreborn.lab.temperature.male': '%s°: hatches a male',
    'gui.prehistoricreborn.lab.temperature.female': '%s°: hatches a female',
    'gui.prehistoricreborn.lab.status.idle': 'Idle',
    'gui.prehistoricreborn.lab.status.working': 'Working',
    'gui.prehistoricreborn.lab.status.paused': 'Paused by a redstone signal',
    'gui.prehistoricreborn.lab.status.output_full': 'Output full: take items out',
    'gui.prehistoricreborn.lab.status.no_formula': 'Not a known formula',
    'gui.prehistoricreborn.lab.status.different_species': 'Discs of different creatures',
    'gui.prehistoricreborn.lab.status.already_complete': 'This disc is already complete',
    'gui.prehistoricreborn.lab.status.needs_peat_moss': 'Needs peat moss',
    'gui.prehistoricreborn.lab.status.not_a_dinosaur': 'Needs dinosaur DNA',
    'jei.prehistoricreborn.category.extraction': 'DNA Extraction',
    'jei.prehistoricreborn.category.sequencing': 'DNA Sequencing',
    'jei.prehistoricreborn.category.combining': 'DNA Combining',
    'jei.prehistoricreborn.category.hybridizing': 'DNA Hybridizing',
    'jei.prehistoricreborn.category.synthesis': 'DNA Synthesis',
    'jei.prehistoricreborn.category.embryo': 'Embryo',
    'jei.prehistoricreborn.category.calcification': 'Embryo Calcification',
    'jei.prehistoricreborn.category.incubation': 'Incubation',
    'jei.prehistoricreborn.note.extraction': '%s · quality 50-99 %%',
    'jei.prehistoricreborn.note.sequencing': '%s · +10-25 %% quality',
    'jei.prehistoricreborn.note.combining': '%s · qualities add up',
    'jei.prehistoricreborn.note.hybridizing.stage_1': '%s · from Minecraft animals',
    'jei.prehistoricreborn.note.hybridizing.stage_2': '%s · needs a hatched dinosaur',
    'jei.prehistoricreborn.note.hybridizing.hybrid': '%s · hybrid',
    'jei.prehistoricreborn.note.synthesis': '%s · the disc is kept',
    'jei.prehistoricreborn.note.embryo': '%s',
    'jei.prehistoricreborn.note.calcification': '%s',
    'jei.prehistoricreborn.note.incubation': '%s · temperature sets the sex',
    'config.jade.plugin_prehistoricreborn.dinosaur': 'Prehistoric Reborn: dinosaurs (compact; Shift for details)',
    'config.jade.plugin_prehistoricreborn.egg': 'Prehistoric Reborn: dinosaur eggs (hatching)',
    'config.jade.plugin_prehistoricreborn.machine': 'Prehistoric Reborn: lab machines',
    'jade.prehistoricreborn.sex.male': 'Male',
    'jade.prehistoricreborn.sex.female': 'Female',
    'jade.prehistoricreborn.sex.none': 'No sex',
    'jade.prehistoricreborn.sex.can_change': 'Can change sex',
    'jade.prehistoricreborn.age.baby': 'Baby',
    'jade.prehistoricreborn.age.baby_grows': 'Baby ⌛%s',
    'jade.prehistoricreborn.age.adult': 'Adult',
    'jade.prehistoricreborn.genes': 'Genes: size %s, atk %s, HP %s, spd %s',
    'jade.prehistoricreborn.egg.stage': 'Cracked %s/%s',
    'jade.prehistoricreborn.egg.time': 'hatches in ~%s min',
    'jade.prehistoricreborn.egg.sex_random': 'Hatches male or female',
    'jade.prehistoricreborn.incubator.ready': 'Hatched: take it out',
    'jade.prehistoricreborn.time_left': ', %s left',
    'jade.prehistoricreborn.more': 'Shift: +%s',
    'jade.prehistoricreborn.order.staying': 'Staying',
    'jade.prehistoricreborn.machine.lane': 'Lane %s:',
    'jade.prehistoricreborn.machine.progress': '%s%% · ⌛%s',
    'jade.prehistoricreborn.machine.inputs': 'In:',
    'jade.prehistoricreborn.machine.outputs': 'Out:',
    'entity.prehistoricreborn.velociraptor': 'Velociraptor',
    'item.prehistoricreborn.raptor_clicker': 'Raptor Clicker',
    'tooltip.prehistoricreborn.raptor_clicker.3': 'Never turn your back on them!',
    'subtitles.prehistoricreborn.item.raptor_clicker.click': 'Clicker clicks',
    'variant.prehistoricreborn.velociraptor.slate': 'Slate',
    'variant.prehistoricreborn.velociraptor.fern': 'Fern',
    'variant.prehistoricreborn.velociraptor.dune': 'Dune',
    'variant.prehistoricreborn.velociraptor.ember': 'Ember',
    'message.prehistoricreborn.raptor.imprinted': 'The baby Velociraptor (%s) imprints on you: use a Raptor Clicker to train it',
    'message.prehistoricreborn.clicker.called': '%s raptor(s) turn to the click',
    'message.prehistoricreborn.clicker.sent': '%s raptor(s) go after %s',
    'message.prehistoricreborn.clicker.none': 'None of your raptors answers',
    'message.prehistoricreborn.clicker.no_target': 'Sneak and point the clicker at a creature to send your raptors',
    'jade.prehistoricreborn.raptor.imprinted': 'Imprinted on %s',
    'jade.prehistoricreborn.raptor.turned': 'It has turned on you!',
    'jade.prehistoricreborn.raptor.restless': 'Restless: watch it',
    'jade.prehistoricreborn.raptor.colours': 'Colours: %s',
    'item.prehistoricreborn.velociraptor_spawn_egg': 'Velociraptor Spawn Egg',
    'block.prehistoricreborn.velociraptor_egg': 'Velociraptor Egg',
    'subtitles.prehistoricreborn.velociraptor.roar': 'Velociraptor shrieks',
    'subtitles.prehistoricreborn.velociraptor.call': 'Velociraptor barks to the pack',
    'subtitles.prehistoricreborn.velociraptor.ambient': 'Velociraptor chirps',
    'subtitles.prehistoricreborn.velociraptor.hiss': 'Velociraptor hisses',
    'subtitles.prehistoricreborn.velociraptor.attack': 'Velociraptor snaps',
    'subtitles.prehistoricreborn.velociraptor.hurt': 'Velociraptor squeals',
    'subtitles.prehistoricreborn.velociraptor.death': 'Velociraptor dies',
    'subtitles.prehistoricreborn.velociraptor.step': 'Light footsteps',
    'subtitles.prehistoricreborn.velociraptor.step_run': 'Light footsteps',
    'entity.prehistoricreborn.baryonyx': 'Baryonyx',
    'item.prehistoricreborn.baryonyx_spawn_egg': 'Baryonyx Spawn Egg',
    'block.prehistoricreborn.baryonyx_egg': 'Baryonyx Egg',
    'variant.prehistoricreborn.baryonyx.fallen_kingdom': 'Fallen Kingdom',
    'variant.prehistoricreborn.baryonyx.riverine': 'Riverine',
    'variant.prehistoricreborn.baryonyx.sandbar': 'Sandbar',
    'variant.prehistoricreborn.baryonyx.umber': 'Umber',
    'jade.prehistoricreborn.baryonyx.colours': 'Colours: %s',
    'jade.prehistoricreborn.baryonyx.fishing': 'Fishing',
    'jade.prehistoricreborn.baryonyx.avenging': 'Avenging: %s',
    'subtitles.prehistoricreborn.baryonyx.roar': 'Baryonyx roars',
    'subtitles.prehistoricreborn.baryonyx.call': 'Baryonyx calls its pack',
    'subtitles.prehistoricreborn.baryonyx.ambient': 'Baryonyx rumbles',
    'subtitles.prehistoricreborn.baryonyx.threat': 'Baryonyx growls',
    'subtitles.prehistoricreborn.baryonyx.attack': 'Baryonyx snaps',
    'subtitles.prehistoricreborn.baryonyx.hurt': 'Baryonyx bellows',
    'subtitles.prehistoricreborn.baryonyx.death': 'Baryonyx dies',
    'subtitles.prehistoricreborn.baryonyx.step': 'Heavy footsteps',
    'entity.prehistoricreborn.giganotosaurus': 'Giganotosaurus',
    'item.prehistoricreborn.giganotosaurus_spawn_egg': 'Giganotosaurus Spawn Egg',
    'block.prehistoricreborn.giganotosaurus_egg': 'Giganotosaurus Egg',
    'variant.prehistoricreborn.giganotosaurus.dominion': 'Dominion',
    'variant.prehistoricreborn.giganotosaurus.patagonia': 'Patagonia',
    'variant.prehistoricreborn.giganotosaurus.ash': 'Ash',
    'variant.prehistoricreborn.giganotosaurus.umber': 'Umber',
    'jade.prehistoricreborn.giganotosaurus.colours': 'Colours: %s',
    'effect.prehistoricreborn.laceration': 'Laceration',
    'effect.prehistoricreborn.broken_bone': 'Broken Bone',
    'subtitles.prehistoricreborn.giganotosaurus.roar': 'Giganotosaurus roars',
    'subtitles.prehistoricreborn.giganotosaurus.ambient': 'Giganotosaurus growls',
    'subtitles.prehistoricreborn.giganotosaurus.threat': 'Giganotosaurus snarls',
    'subtitles.prehistoricreborn.giganotosaurus.rumble': 'Giganotosaurus rumbles',
    'subtitles.prehistoricreborn.giganotosaurus.attack': 'Giganotosaurus snaps',
    'subtitles.prehistoricreborn.giganotosaurus.hurt': 'Giganotosaurus bellows in pain',
    'subtitles.prehistoricreborn.giganotosaurus.death': 'Giganotosaurus dies',
    'subtitles.prehistoricreborn.giganotosaurus.chirp': 'Baby Giganotosaurus squeaks',
    'subtitles.prehistoricreborn.giganotosaurus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.raphus_rex': 'Raphus Rex',
    'item.prehistoricreborn.raphus_rex_spawn_egg': 'Raphus Rex Spawn Egg',
    'block.prehistoricreborn.raphus_rex_egg': 'Raphus Rex Egg',
    'variant.prehistoricreborn.raphus_rex.ark': 'ARK (the DodoRex)',
    'variant.prehistoricreborn.raphus_rex.white_dodo': 'White Dodo',
    'variant.prehistoricreborn.raphus_rex.slate': 'Slate',
    'variant.prehistoricreborn.raphus_rex.nightfall': 'Nightfall',
    'jade.prehistoricreborn.raphus_rex.colours': 'Colours: %s',
    'jade.prehistoricreborn.raphus_rex.display': 'Feather display',
    'subtitles.prehistoricreborn.raphus_rex.roar': 'Raphus rex roars',
    'subtitles.prehistoricreborn.raphus_rex.ambient': 'Raphus rex calls',
    'subtitles.prehistoricreborn.raphus_rex.call': 'Raphus rex booms',
    'subtitles.prehistoricreborn.raphus_rex.threat': 'Raphus rex rattles its feathers',
    'subtitles.prehistoricreborn.raphus_rex.growl': 'Raphus rex growls',
    'subtitles.prehistoricreborn.raphus_rex.breath': 'Raphus rex breathes',
    'subtitles.prehistoricreborn.raphus_rex.attack': 'Beak snaps',
    'subtitles.prehistoricreborn.raphus_rex.hurt': 'Raphus rex shrieks',
    'subtitles.prehistoricreborn.raphus_rex.death': 'Raphus rex dies',
    'subtitles.prehistoricreborn.raphus_rex.chirp': 'Raphus rex chick peeps',
    'subtitles.prehistoricreborn.raphus_rex.step': 'Heavy footsteps',
    'entity.prehistoricreborn.spinosaurus': 'Spinosaurus',
    'item.prehistoricreborn.spinosaurus_spawn_egg': 'Spinosaurus Spawn Egg',
    'block.prehistoricreborn.spinosaurus_egg': 'Spinosaurus Egg',
    'variant.prehistoricreborn.spinosaurus.isla_sorna': 'Isla Sorna (the film)',
    'variant.prehistoricreborn.spinosaurus.kem_kem': 'Kem Kem',
    'variant.prehistoricreborn.spinosaurus.nile': 'Nile',
    'variant.prehistoricreborn.spinosaurus.crimson': 'Crimson',
    'jade.prehistoricreborn.spinosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.spinosaurus.lurking': 'Lying in wait under the water',
    **{f'subtitles.prehistoricreborn.spinosaurus.{e}': sub for e, (_, _, sub) in SPINO_SOUNDS.items()},
    'entity.prehistoricreborn.carnotaurus': 'Carnotaurus',
    'item.prehistoricreborn.carnotaurus_spawn_egg': 'Carnotaurus Spawn Egg',
    'block.prehistoricreborn.carnotaurus_egg': 'Carnotaurus Egg',
    'entity.prehistoricreborn.pteranodon': 'Pteranodon',
    'item.prehistoricreborn.pteranodon_spawn_egg': 'Pteranodon Spawn Egg',
    'block.prehistoricreborn.pteranodon_egg': 'Pteranodon Egg',
    'variant.prehistoricreborn.pteranodon.aviary': 'Aviary',
    'variant.prehistoricreborn.pteranodon.niobrara': 'Niobrara',
    'variant.prehistoricreborn.pteranodon.tern': 'Tern',
    'variant.prehistoricreborn.pteranodon.ember': 'Ember',
    'jade.prehistoricreborn.pteranodon.colours': 'Colours: %s',
    'jade.prehistoricreborn.pteranodon.tamed': 'Tamed by %s',
    'jade.prehistoricreborn.pteranodon.tamed_unknown': 'Tamed',
    'jade.prehistoricreborn.pteranodon.sitting': 'Sitting',
    'jade.prehistoricreborn.pteranodon.saddled': 'Saddled',
    'jade.prehistoricreborn.pteranodon.stamina': 'Flight stamina: %s%%',
    'jade.prehistoricreborn.flier.carrying': 'Carrying off %s',
    'jade.prehistoricreborn.flier.feeding': 'Feeding on its kill',
    'message.prehistoricreborn.pteranodon.imprinted': 'The baby Pteranodon bonds with you: it is yours',
    'message.prehistoricreborn.snatch.grabbed_feet': 'A %s has you in its talons! Hit it, or press sneak again and again, to struggle free',
    'message.prehistoricreborn.snatch.grabbed_beak': 'A %s has you in its beak! Hit it, or press sneak again and again, to struggle free',
    'message.prehistoricreborn.snatch.struggle': 'Struggling... %s%%',
    'message.prehistoricreborn.snatch.escaped': 'You wrench yourself free!',
    'message.prehistoricreborn.pteranodon.sit': 'Your Pteranodon settles down and stays',
    'message.prehistoricreborn.pteranodon.follow': 'Your Pteranodon follows you',
    'message.prehistoricreborn.flight.stamina': 'Stamina %s',
    'message.prehistoricreborn.flight.exhausted': 'Your mount is exhausted - land and let it rest',
    'message.prehistoricreborn.flight.water': 'It will not carry you into the water - it shakes you off',
    'subtitles.prehistoricreborn.pteranodon.ambient': 'Pteranodon croaks',
    'subtitles.prehistoricreborn.pteranodon.call': 'Pteranodon screeches',
    'subtitles.prehistoricreborn.pteranodon.attack': 'Pteranodon stabs',
    'subtitles.prehistoricreborn.pteranodon.hurt': 'Pteranodon hurts',
    'subtitles.prehistoricreborn.pteranodon.death': 'Pteranodon dies',
    'subtitles.prehistoricreborn.pteranodon.chick': 'Pteranodon chick begs',
    'entity.prehistoricreborn.quetzalcoatlus': 'Quetzalcoatlus',
    'item.prehistoricreborn.quetzalcoatlus_spawn_egg': 'Quetzalcoatlus Spawn Egg',
    'block.prehistoricreborn.quetzalcoatlus_egg': 'Quetzalcoatlus Egg',
    'variant.prehistoricreborn.quetzalcoatlus.dominion': 'Dominion',
    'variant.prehistoricreborn.quetzalcoatlus.northropi': 'Northropi',
    'variant.prehistoricreborn.quetzalcoatlus.javelina': 'Javelina',
    'variant.prehistoricreborn.quetzalcoatlus.lawsoni': 'Lawsoni',
    'jade.prehistoricreborn.quetzalcoatlus.colours': 'Colours: %s',
    'jade.prehistoricreborn.quetzalcoatlus.stalking': 'Stalking prey on the ground',
    'jade.prehistoricreborn.hunt.stalking': 'Stalking %s',
    'jade.prehistoricreborn.hunt.spotted': 'Chasing %s',
    'jade.prehistoricreborn.hunt.tactic': 'Tactic: %s',
    'jade.prehistoricreborn.hunt.searching': 'Seeking %s',
    'jade.prehistoricreborn.tactic.chasing': 'chasing',
    'jade.prehistoricreborn.tactic.tracking': 'tracking',
    'jade.prehistoricreborn.tactic.intercepting': 'cutting it off',
    'jade.prehistoricreborn.tactic.lunging': 'lunging',
    'jade.prehistoricreborn.tactic.pivoting': 'pivoting',
    'jade.prehistoricreborn.tactic.counter_circling': 'going round the other way',
    'jade.prehistoricreborn.tactic.cornering': 'cornering',
    'jade.prehistoricreborn.tactic.driving': 'driving',
    'jade.prehistoricreborn.tactic.feinting': 'feinting',
    'jade.prehistoricreborn.tactic.flanking_left': 'flanking left',
    'jade.prehistoricreborn.tactic.flanking_right': 'flanking right',
    'jade.prehistoricreborn.tactic.cutting_off': 'waiting ahead',
    'jade.prehistoricreborn.tactic.closing_in': 'closing in',
    'jade.prehistoricreborn.tactic.flanking_shield': 'flanking the shield',
    'jade.prehistoricreborn.tactic.waiting_at_bank': 'waiting at the bank',
    'jade.prehistoricreborn.tactic.swimming_after': 'swimming after it',
    'jade.prehistoricreborn.tactic.besieging': 'waiting for it to come down',
    'jade.prehistoricreborn.quetzalcoatlus.swallowing': 'Swallowing its prey whole',
    'jade.prehistoricreborn.quetzalcoatlus.display': 'Crest display',
    'jade.prehistoricreborn.quetzalcoatlus.thermal': 'Riding a thermal',
    'jade.prehistoricreborn.quetzalcoatlus.soaring': 'Soaring',
    'jade.prehistoricreborn.quetzalcoatlus.flying': 'Flying',
    'jade.prehistoricreborn.quetzalcoatlus.diving': 'Diving to strike',
    'message.prehistoricreborn.quetzalcoatlus.knocked_down': 'A Quetzalcoatlus knocks you out of the sky!',
    'subtitles.prehistoricreborn.quetzalcoatlus.ambient': 'Quetzalcoatlus croaks',
    'subtitles.prehistoricreborn.quetzalcoatlus.call': 'Quetzalcoatlus calls from the sky',
    'subtitles.prehistoricreborn.quetzalcoatlus.threat': 'Quetzalcoatlus hisses a warning',
    'subtitles.prehistoricreborn.quetzalcoatlus.attack': 'Quetzalcoatlus strikes',
    'subtitles.prehistoricreborn.quetzalcoatlus.hurt': 'Quetzalcoatlus hurts',
    'subtitles.prehistoricreborn.quetzalcoatlus.death': 'Quetzalcoatlus dies',
    'subtitles.prehistoricreborn.quetzalcoatlus.chick': 'Quetzalcoatlus hatchling cheeps',
    'entity.prehistoricreborn.dimorphodon': 'Dimorphodon',
    'item.prehistoricreborn.dimorphodon_spawn_egg': 'Dimorphodon Spawn Egg',
    'block.prehistoricreborn.dimorphodon_egg': 'Dimorphodon Eggs',
    'variant.prehistoricreborn.dimorphodon.aviary': 'Aviary (the film)',
    'variant.prehistoricreborn.dimorphodon.puffin': 'Puffin',
    'variant.prehistoricreborn.dimorphodon.lias': 'Lias',
    'variant.prehistoricreborn.dimorphodon.canopy': 'Canopy',
    'jade.prehistoricreborn.dimorphodon.colours': 'Colours: %s',
    'jade.prehistoricreborn.dimorphodon.stamina': 'Flight stamina: %s%%',
    'jade.prehistoricreborn.dimorphodon.clinging': 'Clinging to its perch',
    'jade.prehistoricreborn.dimorphodon.stunned': 'Stunned (knocked down)',
    'jade.prehistoricreborn.dimorphodon.mobbing': 'Mobbing %s',
    'subtitles.prehistoricreborn.dimorphodon.ambient': 'Dimorphodon chatters',
    'subtitles.prehistoricreborn.dimorphodon.call': 'Dimorphodon shrieks',
    'subtitles.prehistoricreborn.dimorphodon.threat': 'Dimorphodon hisses',
    'subtitles.prehistoricreborn.dimorphodon.attack': 'Dimorphodon snaps',
    'subtitles.prehistoricreborn.dimorphodon.hurt': 'Dimorphodon squeals',
    'subtitles.prehistoricreborn.dimorphodon.death': 'Dimorphodon dies',
    'subtitles.prehistoricreborn.dimorphodon.chick': 'Dimorphodon chick cheeps',
    'variant.prehistoricreborn.carnotaurus.toro': 'Toro',
    'variant.prehistoricreborn.carnotaurus.pampas': 'Pampas',
    'variant.prehistoricreborn.carnotaurus.dusk': 'Dusk',
    'variant.prehistoricreborn.carnotaurus.marsh': 'Marsh',
    'jade.prehistoricreborn.carnotaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.carnotaurus.paired': 'Has a hunting partner',
    'jade.prehistoricreborn.carnotaurus.camouflaged': 'Camouflaged',
    'entity.prehistoricreborn.rugops': 'Rugops',
    'item.prehistoricreborn.rugops_spawn_egg': 'Rugops Spawn Egg',
    'block.prehistoricreborn.rugops_egg': 'Rugops Egg',
    'variant.prehistoricreborn.rugops.echkar': 'Echkar',
    'variant.prehistoricreborn.rugops.vulture': 'Vulture',
    'variant.prehistoricreborn.rugops.sahara': 'Sahara',
    'variant.prehistoricreborn.rugops.tegama': 'Tegama',
    'jade.prehistoricreborn.rugops.colours': 'Colours: %s',
    'jade.prehistoricreborn.rugops.display': 'Face display (crest swollen)',
    'jade.prehistoricreborn.rugops.stealing': 'Stealing a kill',
    'jade.prehistoricreborn.rugops.sizing_up': 'Sizing up its quarry',
    'subtitles.prehistoricreborn.rugops.roar': 'Rugops roars',
    'subtitles.prehistoricreborn.rugops.ambient': 'Rugops calls',
    'subtitles.prehistoricreborn.rugops.call': 'Rugops calls over a carcass',
    'subtitles.prehistoricreborn.rugops.threat': 'Rugops hisses',
    'subtitles.prehistoricreborn.rugops.growl': 'Rugops growls',
    'subtitles.prehistoricreborn.rugops.attack': 'Rugops bites',
    'subtitles.prehistoricreborn.rugops.hurt': 'Rugops hurts',
    'subtitles.prehistoricreborn.rugops.death': 'Rugops dies',
    'subtitles.prehistoricreborn.rugops.chirp': 'Baby Rugops squeaks',
    'subtitles.prehistoricreborn.rugops.sniff': 'Rugops sniffs',
    'subtitles.prehistoricreborn.rugops.step': 'Footsteps',
    'subtitles.prehistoricreborn.carnotaurus.ambient': 'Carnotaurus grunts',
    'subtitles.prehistoricreborn.carnotaurus.roar': 'Carnotaurus bellows',
    'subtitles.prehistoricreborn.carnotaurus.call': 'Carnotaurus calls its partner',
    'subtitles.prehistoricreborn.carnotaurus.snarl': 'Carnotaurus snorts',
    'subtitles.prehistoricreborn.carnotaurus.attack': 'Carnotaurus snaps',
    'subtitles.prehistoricreborn.carnotaurus.hurt': 'Carnotaurus roars in pain',
    'subtitles.prehistoricreborn.carnotaurus.death': 'Carnotaurus dies',
    'subtitles.prehistoricreborn.carnotaurus.breath': 'Something breathes in the dark',
    'subtitles.prehistoricreborn.carnotaurus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.allosaurus': 'Allosaurus',
    'item.prehistoricreborn.allosaurus_spawn_egg': 'Allosaurus Spawn Egg',
    'block.prehistoricreborn.allosaurus_egg': 'Allosaurus Egg',
    'variant.prehistoricreborn.allosaurus.fallen_kingdom': 'Fallen Kingdom',
    'variant.prehistoricreborn.allosaurus.big_rock': 'Big Rock',
    'variant.prehistoricreborn.allosaurus.morrison': 'Morrison',
    'variant.prehistoricreborn.allosaurus.fern': 'Fern',
    'jade.prehistoricreborn.allosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.allosaurus.group': 'Hunting with %s other(s)',
    'jade.prehistoricreborn.allosaurus.waiting': 'Waiting for its quarry to bleed',
    'jade.prehistoricreborn.allosaurus.limping': 'Limping',
    'subtitles.prehistoricreborn.allosaurus.ambient': 'Allosaurus growls',
    'subtitles.prehistoricreborn.allosaurus.roar': 'Allosaurus roars',
    'subtitles.prehistoricreborn.allosaurus.call': 'Allosaurus calls the others',
    'subtitles.prehistoricreborn.allosaurus.threat': 'Allosaurus hisses',
    'subtitles.prehistoricreborn.allosaurus.attack': 'Allosaurus snaps',
    'subtitles.prehistoricreborn.allosaurus.hurt': 'Allosaurus roars in pain',
    'subtitles.prehistoricreborn.allosaurus.death': 'Allosaurus dies',
    'subtitles.prehistoricreborn.allosaurus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.metriacanthosaurus': 'Metriacanthosaurus',
    'item.prehistoricreborn.metriacanthosaurus_spawn_egg': 'Metriacanthosaurus Spawn Egg',
    'block.prehistoricreborn.metriacanthosaurus_egg': 'Metriacanthosaurus Egg',
    'variant.prehistoricreborn.metriacanthosaurus.woodland': 'Woodland',
    'variant.prehistoricreborn.metriacanthosaurus.vivid': 'Vivid',
    'variant.prehistoricreborn.metriacanthosaurus.coastal': 'Coastal',
    'variant.prehistoricreborn.metriacanthosaurus.taiga': 'Taiga',
    'jade.prehistoricreborn.metriacanthosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.metriacanthosaurus.display': 'Ridge raised: a warning',
    'jade.prehistoricreborn.metriacanthosaurus.contest': 'Head-shoving a rival',
    'jade.prehistoricreborn.metriacanthosaurus.territory': 'Holds a territory',
    'subtitles.prehistoricreborn.metriacanthosaurus.ambient': 'Metriacanthosaurus grunts',
    'subtitles.prehistoricreborn.metriacanthosaurus.roar': 'Metriacanthosaurus roars',
    'subtitles.prehistoricreborn.metriacanthosaurus.call': 'Metriacanthosaurus calls from its territory',
    'subtitles.prehistoricreborn.metriacanthosaurus.threat': 'Metriacanthosaurus hisses',
    'subtitles.prehistoricreborn.metriacanthosaurus.growl': 'Metriacanthosaurus growls low',
    'subtitles.prehistoricreborn.metriacanthosaurus.attack': 'Metriacanthosaurus snaps',
    'subtitles.prehistoricreborn.metriacanthosaurus.hurt': 'Metriacanthosaurus roars in pain',
    'subtitles.prehistoricreborn.metriacanthosaurus.death': 'Metriacanthosaurus dies',
    'subtitles.prehistoricreborn.metriacanthosaurus.chirp': 'Baby Metriacanthosaurus squeaks',
    'subtitles.prehistoricreborn.metriacanthosaurus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.ceratosaurus': 'Ceratosaurus',
    'item.prehistoricreborn.ceratosaurus_spawn_egg': 'Ceratosaurus Spawn Egg',
    'block.prehistoricreborn.ceratosaurus_egg': 'Ceratosaurus Egg',
    'variant.prehistoricreborn.ceratosaurus.fallen_kingdom': 'Fallen Kingdom',
    'variant.prehistoricreborn.ceratosaurus.camp_cretaceous': 'Camp Cretaceous',
    'variant.prehistoricreborn.ceratosaurus.riverbank': 'Riverbank',
    'variant.prehistoricreborn.ceratosaurus.lourinha': 'Lourinha',
    'jade.prehistoricreborn.ceratosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.ceratosaurus.lurking': 'Lying in wait in the water',
    'jade.prehistoricreborn.ceratosaurus.fishing': 'Fishing',
    'jade.prehistoricreborn.ceratosaurus.stampeding': 'Stampeding',
    'subtitles.prehistoricreborn.ceratosaurus.ambient': 'Ceratosaurus growls',
    'subtitles.prehistoricreborn.ceratosaurus.roar': 'Ceratosaurus roars',
    'subtitles.prehistoricreborn.ceratosaurus.call': 'Ceratosaurus calls',
    'subtitles.prehistoricreborn.ceratosaurus.threat': 'Ceratosaurus snarls',
    'subtitles.prehistoricreborn.ceratosaurus.attack': 'Ceratosaurus snaps',
    'subtitles.prehistoricreborn.ceratosaurus.hurt': 'Ceratosaurus roars in pain',
    'subtitles.prehistoricreborn.ceratosaurus.death': 'Ceratosaurus dies',
    'subtitles.prehistoricreborn.ceratosaurus.breath': 'Something breathes in the water',
    'subtitles.prehistoricreborn.ceratosaurus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.herrerasaurus': 'Herrerasaurus',
    'item.prehistoricreborn.herrerasaurus_spawn_egg': 'Herrerasaurus Spawn Egg',
    'block.prehistoricreborn.herrerasaurus_egg': 'Herrerasaurus Egg',
    'variant.prehistoricreborn.herrerasaurus.telltale': 'Telltale (the game)',
    'variant.prehistoricreborn.herrerasaurus.ischigualasto': 'Ischigualasto',
    'variant.prehistoricreborn.herrerasaurus.woodland': 'Woodland',
    'variant.prehistoricreborn.herrerasaurus.nightstalker': 'Nightstalker',
    'jade.prehistoricreborn.herrerasaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.herrerasaurus.lurking': 'Lying in wait in cover',
    'jade.prehistoricreborn.herrerasaurus.gripping': 'Gripping prey: hit it!',
    'subtitles.prehistoricreborn.herrerasaurus.ambient': 'Herrerasaurus growls',
    'subtitles.prehistoricreborn.herrerasaurus.roar': 'Herrerasaurus roars',
    'subtitles.prehistoricreborn.herrerasaurus.call': 'Herrerasaurus calls',
    'subtitles.prehistoricreborn.herrerasaurus.threat': 'Herrerasaurus snarls',
    'subtitles.prehistoricreborn.herrerasaurus.attack': 'Herrerasaurus snaps',
    'subtitles.prehistoricreborn.herrerasaurus.hurt': 'Herrerasaurus shrieks in pain',
    'subtitles.prehistoricreborn.herrerasaurus.death': 'Herrerasaurus dies',
    'subtitles.prehistoricreborn.herrerasaurus.step': 'Quick footsteps',
    'subtitles.prehistoricreborn.herrerasaurus.step_run': 'Running footsteps',
    'entity.prehistoricreborn.guanlong': 'Guanlong',
    'item.prehistoricreborn.guanlong_spawn_egg': 'Guanlong Spawn Egg',
    'block.prehistoricreborn.guanlong_egg': 'Guanlong Egg',
    'variant.prehistoricreborn.guanlong.wucaiwan': 'Wucaiwan',
    'variant.prehistoricreborn.guanlong.shishugou': 'Shishugou',
    'variant.prehistoricreborn.guanlong.crowned_dragon': 'Crowned Dragon',
    'variant.prehistoricreborn.guanlong.steppe': 'Steppe',
    'jade.prehistoricreborn.guanlong.colours': 'Colours: %s',
    'jade.prehistoricreborn.guanlong.display': 'Crest display',
    'jade.prehistoricreborn.guanlong.cracked': 'Cracked crest (heals)',
    'jade.prehistoricreborn.guanlong.family': 'Family: %s grown close by',
    'subtitles.prehistoricreborn.guanlong.ambient': 'Guanlong chitters',
    'subtitles.prehistoricreborn.guanlong.call': 'Guanlong calls its family',
    'subtitles.prehistoricreborn.guanlong.roar': 'Guanlong screeches',
    'subtitles.prehistoricreborn.guanlong.threat': 'Guanlong hisses',
    'subtitles.prehistoricreborn.guanlong.display': 'Guanlong shows off its crest',
    'subtitles.prehistoricreborn.guanlong.attack': 'Guanlong snaps',
    'subtitles.prehistoricreborn.guanlong.hurt': 'Guanlong yelps',
    'subtitles.prehistoricreborn.guanlong.death': 'Guanlong dies',
    'subtitles.prehistoricreborn.guanlong.chirp': 'Baby Guanlong peeps',
    'subtitles.prehistoricreborn.guanlong.step': 'Light footsteps',
    'subtitles.prehistoricreborn.guanlong.step_run': 'Running footsteps',
    'entity.prehistoricreborn.majungasaurus': 'Majungasaurus',
    'item.prehistoricreborn.majungasaurus_spawn_egg': 'Majungasaurus Spawn Egg',
    'block.prehistoricreborn.majungasaurus_egg': 'Majungasaurus Egg',
    'variant.prehistoricreborn.majungasaurus.evolution': 'Evolution (the games)',
    'variant.prehistoricreborn.majungasaurus.maevarano': 'Maevarano',
    'variant.prehistoricreborn.majungasaurus.tsingy': 'Tsingy',
    'variant.prehistoricreborn.majungasaurus.mahajanga': 'Mahajanga',
    'jade.prehistoricreborn.majungasaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.majungasaurus.lurking': 'Lying in wait in cover',
    'jade.prehistoricreborn.majungasaurus.pinning': 'Holding prey: hit it to free it',
    'jade.prehistoricreborn.majungasaurus.latched': 'Latched on to its prey',
    'jade.prehistoricreborn.majungasaurus.display': 'Horn display',
    'jade.prehistoricreborn.majungasaurus.cannibal': 'Hunting its own kind',
    'subtitles.prehistoricreborn.majungasaurus.ambient': 'Majungasaurus rumbles',
    'subtitles.prehistoricreborn.majungasaurus.roar': 'Majungasaurus roars',
    'subtitles.prehistoricreborn.majungasaurus.call': 'Majungasaurus calls',
    'subtitles.prehistoricreborn.majungasaurus.threat': 'Majungasaurus snarls',
    'subtitles.prehistoricreborn.majungasaurus.attack': 'Majungasaurus snaps',
    'subtitles.prehistoricreborn.majungasaurus.growl': 'Majungasaurus growls through clenched jaws',
    'subtitles.prehistoricreborn.majungasaurus.hurt': 'Majungasaurus bellows in pain',
    'subtitles.prehistoricreborn.majungasaurus.death': 'Majungasaurus dies',
    'subtitles.prehistoricreborn.majungasaurus.breath': 'Majungasaurus breathes',
    'subtitles.prehistoricreborn.majungasaurus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.smilodon': 'Smilodon',
    'item.prehistoricreborn.smilodon_spawn_egg': 'Smilodon Spawn Egg',
    'block.prehistoricreborn.smilodon_egg': 'Smilodon Embryo Pod',
    'variant.prehistoricreborn.smilodon.diego': 'Diego (Ice Age)',
    'variant.prehistoricreborn.smilodon.la_brea': 'La Brea',
    'variant.prehistoricreborn.smilodon.pampas': 'Pampas',
    'variant.prehistoricreborn.smilodon.glacier': 'Glacier (winter coat)',
    'jade.prehistoricreborn.smilodon.coat': 'Coat: %s',
    'jade.prehistoricreborn.smilodon.pride': 'Pride of %s',
    'jade.prehistoricreborn.smilodon.half_tooth': 'Half Tooth (snapped sabre)',
    'jade.prehistoricreborn.smilodon.lurking': 'Lying in wait in cover',
    'jade.prehistoricreborn.smilodon.pinning': 'Pinning prey: hit it hard!',
    'subtitles.prehistoricreborn.smilodon.ambient': 'Smilodon growls',
    'subtitles.prehistoricreborn.smilodon.roar': 'Smilodon roars',
    'subtitles.prehistoricreborn.smilodon.growl': 'Smilodon snarls',
    'subtitles.prehistoricreborn.smilodon.call': 'Smilodon calls its pride',
    'subtitles.prehistoricreborn.smilodon.attack': 'Smilodon bites',
    'subtitles.prehistoricreborn.smilodon.hurt': 'Smilodon yowls in pain',
    'subtitles.prehistoricreborn.smilodon.death': 'Smilodon dies',
    'subtitles.prehistoricreborn.smilodon.breath': 'Smilodon rumbles',
    'subtitles.prehistoricreborn.smilodon.cub': 'Smilodon cub mewls',
    'subtitles.prehistoricreborn.smilodon.step': 'Soft paw steps',
    'subtitles.prehistoricreborn.smilodon.step_run': 'Running paws',
    'entity.prehistoricreborn.suchomimus': 'Suchomimus',
    'item.prehistoricreborn.suchomimus_spawn_egg': 'Suchomimus Spawn Egg',
    'block.prehistoricreborn.suchomimus_egg': 'Suchomimus Egg',
    'variant.prehistoricreborn.suchomimus.chaos_theory': 'Chaos Theory (the series)',
    'variant.prehistoricreborn.suchomimus.tenere': 'Tenere',
    'variant.prehistoricreborn.suchomimus.delta': 'Delta',
    'variant.prehistoricreborn.suchomimus.slate': 'Slate',
    'jade.prehistoricreborn.suchomimus.colours': 'Colours: %s',
    'jade.prehistoricreborn.suchomimus.fishing': 'Fishing',
    'jade.prehistoricreborn.suchomimus.wading': 'Watching from the shallows',
    'subtitles.prehistoricreborn.suchomimus.ambient': 'Suchomimus rumbles',
    'subtitles.prehistoricreborn.suchomimus.roar': 'Suchomimus roars',
    'subtitles.prehistoricreborn.suchomimus.call': 'Suchomimus calls',
    'subtitles.prehistoricreborn.suchomimus.threat': 'Suchomimus growls',
    'subtitles.prehistoricreborn.suchomimus.attack': 'Suchomimus snaps',
    'subtitles.prehistoricreborn.suchomimus.hurt': 'Suchomimus bellows in pain',
    'subtitles.prehistoricreborn.suchomimus.death': 'Suchomimus dies',
    'subtitles.prehistoricreborn.suchomimus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.compsognathus': 'Compsognathus',
    'item.prehistoricreborn.compsognathus_spawn_egg': 'Compsognathus Spawn Egg',
    'block.prehistoricreborn.compsognathus_egg': 'Compsognathus Eggs',
    'variant.prehistoricreborn.compsognathus.lost_world': 'Lost World (the film)',
    'variant.prehistoricreborn.compsognathus.solnhofen': 'Solnhofen',
    'variant.prehistoricreborn.compsognathus.canjuers': 'Canjuers',
    'variant.prehistoricreborn.compsognathus.russet': 'Russet',
    'jade.prehistoricreborn.compsognathus.colours': 'Colours: %s',
    'jade.prehistoricreborn.compsognathus.pack_bold': 'Pack of %s: bold',
    'jade.prehistoricreborn.compsognathus.pack_timid': 'Pack of %s: timid',
    'message.prehistoricreborn.compsognathus.warning': '%s chirps a warning: %s!',
    'subtitles.prehistoricreborn.compsognathus.ambient': 'Compsognathus chirps',
    'subtitles.prehistoricreborn.compsognathus.call': 'Compsognathus calls its pack',
    'subtitles.prehistoricreborn.compsognathus.alarm': 'Compsognathus shrieks an alarm',
    'subtitles.prehistoricreborn.compsognathus.threat': 'Compsognathus hisses',
    'subtitles.prehistoricreborn.compsognathus.attack': 'Compsognathus nips',
    'subtitles.prehistoricreborn.compsognathus.hurt': 'Compsognathus squeals',
    'subtitles.prehistoricreborn.compsognathus.death': 'Compsognathus dies',
    'entity.prehistoricreborn.protoceratops': 'Protoceratops',
    'item.prehistoricreborn.protoceratops_spawn_egg': 'Protoceratops Spawn Egg',
    'block.prehistoricreborn.protoceratops_egg': 'Protoceratops Eggs',
    'variant.prehistoricreborn.protoceratops.flaming_cliffs': 'Flaming Cliffs',
    'variant.prehistoricreborn.protoceratops.gobi': 'Gobi',
    'variant.prehistoricreborn.protoceratops.tugrik': 'Tugrik',
    'variant.prehistoricreborn.protoceratops.saxaul': 'Saxaul',
    'jade.prehistoricreborn.protoceratops.colours': 'Colours: %s',
    'jade.prehistoricreborn.protoceratops.male': 'Male (big frill)',
    'jade.prehistoricreborn.protoceratops.female': 'Female (smaller frill)',
    'jade.prehistoricreborn.protoceratops.locked': 'Beak locked on a raptor!',
    'jade.prehistoricreborn.protoceratops.digging': 'Digging',
    'jade.prehistoricreborn.protoceratops.repelled': 'Raptors driven off: %s',
    'message.prehistoricreborn.protoceratops.locked': '%s clamps its beak on %s and holds on!',
    'message.prehistoricreborn.protoceratops.repelled': '%s drives off %s',
    'message.prehistoricreborn.protoceratops.treasure': '%s digs up something special: %s!',
    'subtitles.prehistoricreborn.protoceratops.ambient': 'Protoceratops grunts',
    'subtitles.prehistoricreborn.protoceratops.call': 'Protoceratops calls',
    'subtitles.prehistoricreborn.protoceratops.alarm': 'Protoceratops honks an alarm',
    'subtitles.prehistoricreborn.protoceratops.threat': 'Protoceratops hisses',
    'subtitles.prehistoricreborn.protoceratops.attack': 'Protoceratops bites',
    'subtitles.prehistoricreborn.protoceratops.hurt': 'Protoceratops hurts',
    'subtitles.prehistoricreborn.protoceratops.death': 'Protoceratops dies',
    'subtitles.prehistoricreborn.protoceratops.chick': 'Protoceratops hatchling peeps',
    'entity.prehistoricreborn.microraptor': 'Microraptor',
    'item.prehistoricreborn.microraptor_spawn_egg': 'Microraptor Spawn Egg',
    'block.prehistoricreborn.microraptor_egg': 'Microraptor Eggs',
    'variant.prehistoricreborn.microraptor.dominion': 'Dominion (the film)',
    'variant.prehistoricreborn.microraptor.jehol': 'Jehol',
    'variant.prehistoricreborn.microraptor.barred': 'Barred',
    'variant.prehistoricreborn.microraptor.rufous': 'Rufous',
    'jade.prehistoricreborn.microraptor.colours': 'Colours: %s',
    'jade.prehistoricreborn.microraptor.shoulder': 'On your shoulder',
    'jade.prehistoricreborn.microraptor.gliding': 'Gliding',
    'jade.prehistoricreborn.microraptor.climbing': 'Climbing',
    'jade.prehistoricreborn.microraptor.roosting': 'Roosting in the trees',
    'message.prehistoricreborn.microraptor.scout': '%s spots something you can\'t see: %s!',
    'subtitles.prehistoricreborn.microraptor.ambient': 'Microraptor chirrups',
    'subtitles.prehistoricreborn.microraptor.call': 'Microraptor calls',
    'subtitles.prehistoricreborn.microraptor.alarm': 'Microraptor shrieks an alarm',
    'subtitles.prehistoricreborn.microraptor.threat': 'Microraptor hisses',
    'subtitles.prehistoricreborn.microraptor.attack': 'Microraptor snaps',
    'subtitles.prehistoricreborn.microraptor.hurt': 'Microraptor squawks',
    'subtitles.prehistoricreborn.microraptor.death': 'Microraptor dies',
    'entity.prehistoricreborn.hypsilophodon': 'Hypsilophodon',
    'item.prehistoricreborn.hypsilophodon_spawn_egg': 'Hypsilophodon Spawn Egg',
    'block.prehistoricreborn.hypsilophodon_egg': 'Hypsilophodon Eggs',
    'variant.prehistoricreborn.hypsilophodon.jurassic_world': 'Jurassic World',
    'variant.prehistoricreborn.hypsilophodon.wessex': 'Wessex',
    'variant.prehistoricreborn.hypsilophodon.dappled': 'Dappled',
    'variant.prehistoricreborn.hypsilophodon.slate': 'Slate',
    'jade.prehistoricreborn.hypsilophodon.colours': 'Colours: %s',
    'jade.prehistoricreborn.hypsilophodon.herd': 'Herd of %s',
    'jade.prehistoricreborn.hypsilophodon.lookout': 'Keeping watch for the herd',
    'jade.prehistoricreborn.hypsilophodon.guiding': 'Leading the way',
    'message.prehistoricreborn.hypsilophodon.alarm': '%s honks an alarm: %s!',
    'message.prehistoricreborn.hypsilophodon.guide.bed': '%s sets off to lead you home to your bed (%s blocks)',
    'message.prehistoricreborn.hypsilophodon.guide.spawn': '%s sets off to lead you to the world spawn (%s blocks)',
    'message.prehistoricreborn.hypsilophodon.guide.lodestone': '%s sets off to lead you to your lodestone (%s blocks)',
    'message.prehistoricreborn.hypsilophodon.guide.death': '%s sets off to lead you to where you died (%s blocks)',
    'message.prehistoricreborn.hypsilophodon.guide.distance': '%s leads the way: %s blocks to go',
    'message.prehistoricreborn.hypsilophodon.guide.arrived': '%s has led you there!',
    'message.prehistoricreborn.hypsilophodon.guide.lost': '%s lost you and stops leading the way',
    'message.prehistoricreborn.hypsilophodon.guide.stop': '%s stops leading the way',
    'message.prehistoricreborn.hypsilophodon.guide.tired': '%s is tired and stops leading the way',
    'message.prehistoricreborn.hypsilophodon.guide.elsewhere': '%s can\'t lead you there: it is in another dimension',
    'message.prehistoricreborn.hypsilophodon.guide.unknown': '%s doesn\'t know where to go',
    'message.prehistoricreborn.hypsilophodon.guide.too_young': '%s is too young to lead the way',
    'subtitles.prehistoricreborn.hypsilophodon.ambient': 'Hypsilophodon chirrups',
    'subtitles.prehistoricreborn.hypsilophodon.call': 'Hypsilophodon honks',
    'subtitles.prehistoricreborn.hypsilophodon.alarm': 'Hypsilophodon honks an alarm',
    'subtitles.prehistoricreborn.hypsilophodon.threat': 'Hypsilophodon hisses',
    'subtitles.prehistoricreborn.hypsilophodon.attack': 'Hypsilophodon kicks',
    'subtitles.prehistoricreborn.hypsilophodon.hurt': 'Hypsilophodon squeals',
    'subtitles.prehistoricreborn.hypsilophodon.death': 'Hypsilophodon dies',
    'entity.prehistoricreborn.microceratus': 'Microceratus',
    'item.prehistoricreborn.microceratus_spawn_egg': 'Microceratus Spawn Egg',
    'block.prehistoricreborn.microceratus_egg': 'Microceratus Eggs',
    'variant.prehistoricreborn.microceratus.jurassic_world': 'Jurassic World (the film)',
    'variant.prehistoricreborn.microceratus.gobi': 'Gobi',
    'variant.prehistoricreborn.microceratus.fern': 'Fern',
    'variant.prehistoricreborn.microceratus.ember': 'Ember (the film\'s other look)',
    'jade.prehistoricreborn.microceratus.colours': 'Colours: %s',
    'jade.prehistoricreborn.microceratus.herd': 'Herd of %s',
    'jade.prehistoricreborn.microceratus.hiding': 'Hiding in the undergrowth',
    'jade.prehistoricreborn.microceratus.decoy': 'Running rings round a foe',
    'message.prehistoricreborn.microceratus.warning': '%s squeaks an alarm: %s to the %s, %s blocks off!',
    'message.prehistoricreborn.microceratus.dir.north': 'north',
    'message.prehistoricreborn.microceratus.dir.northeast': 'north-east',
    'message.prehistoricreborn.microceratus.dir.east': 'east',
    'message.prehistoricreborn.microceratus.dir.southeast': 'south-east',
    'message.prehistoricreborn.microceratus.dir.south': 'south',
    'message.prehistoricreborn.microceratus.dir.southwest': 'south-west',
    'message.prehistoricreborn.microceratus.dir.west': 'west',
    'message.prehistoricreborn.microceratus.dir.northwest': 'north-west',
    'subtitles.prehistoricreborn.microceratus.ambient': 'Microceratus chirps',
    'subtitles.prehistoricreborn.microceratus.call': 'Microceratus calls to its herd',
    'subtitles.prehistoricreborn.microceratus.alarm': 'Microceratus squeaks an alarm',
    'subtitles.prehistoricreborn.microceratus.threat': 'Microceratus hisses',
    'subtitles.prehistoricreborn.microceratus.attack': 'Microceratus nips',
    'subtitles.prehistoricreborn.microceratus.hurt': 'Microceratus squeals',
    'subtitles.prehistoricreborn.microceratus.death': 'Microceratus dies',
    # the small-pet framework (entity/pet): every tameable small dinosaur
    'message.prehistoricreborn.pet.follow': '%s follows you',
    'message.prehistoricreborn.pet.sit': '%s sits',
    'message.prehistoricreborn.pet.wander': '%s wanders about here',
    'jade.prehistoricreborn.pet.tamed_by': 'Tamed by %s',
    'jade.prehistoricreborn.pet.mode.follow': 'Following',
    'jade.prehistoricreborn.pet.mode.sit': 'Sitting',
    'jade.prehistoricreborn.pet.mode.wander': 'Wandering',
    'jade.prehistoricreborn.pet.carrying': 'Carrying %s',
    'jade.prehistoricreborn.pet.wild_likes': 'Likes: %s',
    'entity.prehistoricreborn.triceratops': 'Triceratops',
    'item.prehistoricreborn.triceratops_spawn_egg': 'Triceratops Spawn Egg',
    'block.prehistoricreborn.triceratops_egg': 'Triceratops Egg',
    'variant.prehistoricreborn.triceratops.nublar': 'Nublar',
    'variant.prehistoricreborn.triceratops.hell_creek': 'Hell Creek',
    'variant.prehistoricreborn.triceratops.prairie': 'Prairie',
    'variant.prehistoricreborn.triceratops.slate': 'Slate',
    'jade.prehistoricreborn.triceratops.colours': 'Colours: %s',
    'jade.prehistoricreborn.triceratops.sick': 'Sick (lilac): give it milk',
    'jade.prehistoricreborn.herbivore.friend': 'Imprinted on %s',
    'jade.prehistoricreborn.herbivore.leader': 'Leads its herd',
    'message.prehistoricreborn.herbivore.imprinted': 'The %s calf imprinted on you: it will follow you about.',
    'message.prehistoricreborn.triceratops.cured': 'The Triceratops is cured.',
    'subtitles.prehistoricreborn.triceratops.ambient': 'Triceratops grunts',
    'subtitles.prehistoricreborn.triceratops.bellow': 'Triceratops bellows',
    'subtitles.prehistoricreborn.triceratops.snort': 'Triceratops snorts',
    'subtitles.prehistoricreborn.triceratops.attack': 'Triceratops gores',
    'subtitles.prehistoricreborn.triceratops.hurt': 'Triceratops hurts',
    'subtitles.prehistoricreborn.triceratops.death': 'Triceratops dies',
    'subtitles.prehistoricreborn.triceratops.calf': 'Triceratops calf bleats',
    'subtitles.prehistoricreborn.triceratops.sick': 'Laboured breathing',
    'subtitles.prehistoricreborn.triceratops.step': 'Heavy footsteps',
    'entity.prehistoricreborn.gallimimus': 'Gallimimus',
    'item.prehistoricreborn.gallimimus_spawn_egg': 'Gallimimus Spawn Egg',
    'block.prehistoricreborn.gallimimus_egg': 'Gallimimus Egg',
    'variant.prehistoricreborn.gallimimus.nublar': 'Nublar (the films)',
    'variant.prehistoricreborn.gallimimus.nemegt': 'Nemegt (feathered)',
    'variant.prehistoricreborn.gallimimus.ostrich': 'Ostrich (feathered)',
    'variant.prehistoricreborn.gallimimus.gobi': 'Gobi',
    'jade.prehistoricreborn.gallimimus.colours': 'Colours: %s',
    'jade.prehistoricreborn.gallimimus.stampede': 'Stampeding!',
    'subtitles.prehistoricreborn.gallimimus.ambient': 'Gallimimus honks softly',
    'subtitles.prehistoricreborn.gallimimus.call': 'Gallimimus honks an alarm',
    'subtitles.prehistoricreborn.gallimimus.attack': 'Gallimimus kicks',
    'subtitles.prehistoricreborn.gallimimus.hurt': 'Gallimimus squawks',
    'subtitles.prehistoricreborn.gallimimus.death': 'Gallimimus dies',
    'subtitles.prehistoricreborn.gallimimus.chick': 'Gallimimus chick peeps',
    'subtitles.prehistoricreborn.gallimimus.step': 'Running footsteps',
    'subtitles.prehistoricreborn.gallimimus.step_run': 'Running footsteps',
    'entity.prehistoricreborn.stegosaurus': 'Stegosaurus',
    'item.prehistoricreborn.stegosaurus_spawn_egg': 'Stegosaurus Spawn Egg',
    'block.prehistoricreborn.stegosaurus_egg': 'Stegosaurus Egg',
    'variant.prehistoricreborn.stegosaurus.sorna': 'Sorna',
    'variant.prehistoricreborn.stegosaurus.morrison': 'Morrison',
    'variant.prehistoricreborn.stegosaurus.fern': 'Fern',
    'variant.prehistoricreborn.stegosaurus.dusk': 'Dusk',
    'jade.prehistoricreborn.stegosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.stegosaurus.flushed': 'Plates flushed - alarmed',
    'jade.prehistoricreborn.stegosaurus.sick': 'Sick (lilac): give it milk',
    'message.prehistoricreborn.stegosaurus.cured': 'The Stegosaurus is cured.',
    'message.prehistoricreborn.stegosaurus.calf_cries': 'The calf cries out - its parents are coming!',
    'subtitles.prehistoricreborn.stegosaurus.ambient': 'Stegosaurus grunts',
    'subtitles.prehistoricreborn.stegosaurus.bellow': 'Stegosaurus bellows',
    'subtitles.prehistoricreborn.stegosaurus.alarm': 'Stegosaurus honks in alarm',
    'subtitles.prehistoricreborn.stegosaurus.attack': 'Stegosaurus swings its tail',
    'subtitles.prehistoricreborn.stegosaurus.hurt': 'Stegosaurus hurts',
    'subtitles.prehistoricreborn.stegosaurus.death': 'Stegosaurus dies',
    'subtitles.prehistoricreborn.stegosaurus.calf': 'Stegosaurus calf cries',
    'subtitles.prehistoricreborn.stegosaurus.sick': 'Laboured breathing',
    'subtitles.prehistoricreborn.stegosaurus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.styracosaurus': 'Styracosaurus',
    'item.prehistoricreborn.styracosaurus_spawn_egg': 'Styracosaurus Spawn Egg',
    'block.prehistoricreborn.styracosaurus_egg': 'Styracosaurus Egg',
    'variant.prehistoricreborn.styracosaurus.nublar': 'Nublar',
    'variant.prehistoricreborn.styracosaurus.alberta': 'Alberta',
    'variant.prehistoricreborn.styracosaurus.badlands': 'Badlands',
    'variant.prehistoricreborn.styracosaurus.ember': 'Ember',
    'jade.prehistoricreborn.styracosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.styracosaurus.ring': 'Guarding the calves in a ring',
    'jade.prehistoricreborn.styracosaurus.ring_calf': 'Sheltering inside the ring',
    'jade.prehistoricreborn.styracosaurus.mixed_herd': 'Living in a mixed herd',
    'subtitles.prehistoricreborn.styracosaurus.ambient': 'Styracosaurus grunts',
    'subtitles.prehistoricreborn.styracosaurus.bellow': 'Styracosaurus bellows',
    'subtitles.prehistoricreborn.styracosaurus.threat': 'Styracosaurus snorts a warning',
    'subtitles.prehistoricreborn.styracosaurus.attack': 'Styracosaurus gores',
    'subtitles.prehistoricreborn.styracosaurus.hurt': 'Styracosaurus hurts',
    'subtitles.prehistoricreborn.styracosaurus.death': 'Styracosaurus dies',
    'subtitles.prehistoricreborn.styracosaurus.calf': 'Styracosaurus calf bleats',
    'entity.prehistoricreborn.sinoceratops': 'Sinoceratops',
    'item.prehistoricreborn.sinoceratops_spawn_egg': 'Sinoceratops Spawn Egg',
    'block.prehistoricreborn.sinoceratops_egg': 'Sinoceratops Egg',
    'variant.prehistoricreborn.sinoceratops.nublar': 'Nublar',
    'variant.prehistoricreborn.sinoceratops.wangshi': 'Wangshi',
    'variant.prehistoricreborn.sinoceratops.loess': 'Loess',
    'variant.prehistoricreborn.sinoceratops.dusk': 'Dusk',
    'jade.prehistoricreborn.sinoceratops.colours': 'Colours: %s',
    'jade.prehistoricreborn.sinoceratops.stampede': 'Stampeding!',
    'jade.prehistoricreborn.sinoceratops.ring': 'Guarding the calves in a ring',
    'jade.prehistoricreborn.sinoceratops.ring_calf': 'Sheltering inside the ring',
    'jade.prehistoricreborn.sinoceratops.curious': 'Curious about someone',
    'jade.prehistoricreborn.sinoceratops.trusts': 'Trusts you',
    'jade.prehistoricreborn.sinoceratops.mixed_herd': 'Living in a mixed herd',
    'message.prehistoricreborn.sinoceratops.licked': '%s sniffs you and licks your face',
    'message.prehistoricreborn.sinoceratops.calmed': '%s calms down',
    'subtitles.prehistoricreborn.sinoceratops.ambient': 'Sinoceratops grunts',
    'subtitles.prehistoricreborn.sinoceratops.bellow': 'Sinoceratops bellows',
    'subtitles.prehistoricreborn.sinoceratops.mate': 'Sinoceratops calls to its mate',
    'subtitles.prehistoricreborn.sinoceratops.threat': 'Sinoceratops snorts a warning',
    'subtitles.prehistoricreborn.sinoceratops.attack': 'Sinoceratops rams',
    'subtitles.prehistoricreborn.sinoceratops.hurt': 'Sinoceratops hurts',
    'subtitles.prehistoricreborn.sinoceratops.death': 'Sinoceratops dies',
    'subtitles.prehistoricreborn.sinoceratops.calf': 'Sinoceratops calf bleats',
    'subtitles.prehistoricreborn.sinoceratops.lick': 'Sinoceratops snuffles',
    'subtitles.prehistoricreborn.sinoceratops.step': 'Heavy footsteps',
    'subtitles.prehistoricreborn.styracosaurus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.pachycephalosaurus': 'Pachycephalosaurus',
    'item.prehistoricreborn.pachycephalosaurus_spawn_egg': 'Pachycephalosaurus Spawn Egg',
    'block.prehistoricreborn.pachycephalosaurus_egg': 'Pachycephalosaurus Egg',
    'variant.prehistoricreborn.pachycephalosaurus.lost_world': 'Lost World (the films)',
    'variant.prehistoricreborn.pachycephalosaurus.hell_creek': 'Hell Creek',
    'variant.prehistoricreborn.pachycephalosaurus.crimson_crown': 'Crimson Crown',
    'variant.prehistoricreborn.pachycephalosaurus.badlands': 'Badlands',
    'jade.prehistoricreborn.pachycephalosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.pachycephalosaurus.ramming': 'Ramming!',
    'jade.prehistoricreborn.pachycephalosaurus.contest': 'In a head-butting contest',
    'jade.prehistoricreborn.pachycephalosaurus.ramming_door': 'Battering its way through!',
    'jade.prehistoricreborn.pachycephalosaurus.opening_door': 'Pushing a door open',
    'jade.prehistoricreborn.pachycephalosaurus.listening': 'Listening...',
    'jade.prehistoricreborn.pachycephalosaurus.grudge': 'Grudge: %s',
    'subtitles.prehistoricreborn.pachycephalosaurus.ambient': 'Pachycephalosaurus grunts',
    'subtitles.prehistoricreborn.pachycephalosaurus.call': 'Pachycephalosaurus bellows',
    'subtitles.prehistoricreborn.pachycephalosaurus.threat': 'Pachycephalosaurus snorts a warning',
    'subtitles.prehistoricreborn.pachycephalosaurus.attack': 'Pachycephalosaurus butts',
    'subtitles.prehistoricreborn.pachycephalosaurus.hurt': 'Pachycephalosaurus hurts',
    'subtitles.prehistoricreborn.pachycephalosaurus.death': 'Pachycephalosaurus dies',
    'subtitles.prehistoricreborn.pachycephalosaurus.calf': 'Pachycephalosaurus calf bleats',
    'subtitles.prehistoricreborn.pachycephalosaurus.ram': 'Dome cracks',
    'subtitles.prehistoricreborn.pachycephalosaurus.step': 'Footsteps',
    'entity.prehistoricreborn.ankylosaurus': 'Ankylosaurus',
    'item.prehistoricreborn.ankylosaurus_spawn_egg': 'Ankylosaurus Spawn Egg',
    'block.prehistoricreborn.ankylosaurus_egg': 'Ankylosaurus Egg',
    'variant.prehistoricreborn.ankylosaurus.nublar': 'Nublar',
    'variant.prehistoricreborn.ankylosaurus.rust': 'Rust',
    'variant.prehistoricreborn.ankylosaurus.scollard': 'Scollard',
    'variant.prehistoricreborn.ankylosaurus.ash': 'Ash',
    'jade.prehistoricreborn.ankylosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.ankylosaurus.hunkered': 'Hunkered down',
    'jade.prehistoricreborn.ankylosaurus.flipped': 'On its back - belly exposed!',
    'jade.prehistoricreborn.ankylosaurus.stampede': 'Stampeding',
    'jade.prehistoricreborn.ankylosaurus.contest': 'Club contest with a rival',
    'subtitles.prehistoricreborn.ankylosaurus.ambient': 'Ankylosaurus grunts',
    'subtitles.prehistoricreborn.ankylosaurus.call': 'Ankylosaurus calls',
    'subtitles.prehistoricreborn.ankylosaurus.threat': 'Ankylosaurus growls',
    'subtitles.prehistoricreborn.ankylosaurus.attack': 'Ankylosaurus swings its club',
    'subtitles.prehistoricreborn.ankylosaurus.hurt': 'Ankylosaurus hurts',
    'subtitles.prehistoricreborn.ankylosaurus.death': 'Ankylosaurus dies',
    'subtitles.prehistoricreborn.ankylosaurus.calf': 'Ankylosaurus calf bleats',
    'subtitles.prehistoricreborn.ankylosaurus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.parasaurolophus': 'Parasaurolophus',
    'item.prehistoricreborn.parasaurolophus_spawn_egg': 'Parasaurolophus Spawn Egg',
    'block.prehistoricreborn.parasaurolophus_egg': 'Parasaurolophus Egg',
    'variant.prehistoricreborn.parasaurolophus.isla_sorna': 'Isla Sorna',
    'variant.prehistoricreborn.parasaurolophus.walkeri': 'Walkeri',
    'variant.prehistoricreborn.parasaurolophus.tubicen': 'Tubicen',
    'variant.prehistoricreborn.parasaurolophus.dusk': 'Dusk',
    'jade.prehistoricreborn.parasaurolophus.colours': 'Colours: %s',
    'jade.prehistoricreborn.hadrosaur.stampede': 'Stampeding!',
    'jade.prehistoricreborn.hadrosaur.winded': 'Winded (it can only trot)',
    'jade.prehistoricreborn.hadrosaur.mixed_herd': 'In a mixed herd',
    'message.prehistoricreborn.hadrosaur.alarm': 'You hear a %s sound the alarm to the %s!',
    'direction.prehistoricreborn.n': 'north',
    'direction.prehistoricreborn.ne': 'north-east',
    'direction.prehistoricreborn.e': 'east',
    'direction.prehistoricreborn.se': 'south-east',
    'direction.prehistoricreborn.s': 'south',
    'direction.prehistoricreborn.sw': 'south-west',
    'direction.prehistoricreborn.w': 'west',
    'direction.prehistoricreborn.nw': 'north-west',
    'subtitles.prehistoricreborn.parasaurolophus.ambient': 'Parasaurolophus grunts',
    'subtitles.prehistoricreborn.parasaurolophus.call': 'Parasaurolophus calls',
    'subtitles.prehistoricreborn.parasaurolophus.alarm': 'Parasaurolophus sounds the alarm',
    'subtitles.prehistoricreborn.parasaurolophus.attack': 'Parasaurolophus strikes',
    'subtitles.prehistoricreborn.parasaurolophus.hurt': 'Parasaurolophus hurts',
    'subtitles.prehistoricreborn.parasaurolophus.death': 'Parasaurolophus dies',
    'subtitles.prehistoricreborn.parasaurolophus.calf': 'Parasaurolophus calf bleats',
    'subtitles.prehistoricreborn.parasaurolophus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.brachiosaurus': 'Brachiosaurus',
    'item.prehistoricreborn.brachiosaurus_spawn_egg': 'Brachiosaurus Spawn Egg',
    'block.prehistoricreborn.brachiosaurus_egg': 'Brachiosaurus Egg',
    'variant.prehistoricreborn.brachiosaurus.nublar': 'Nublar (Jurassic Park)',
    'variant.prehistoricreborn.brachiosaurus.morrison': 'Morrison',
    'variant.prehistoricreborn.brachiosaurus.tendaguru': 'Tendaguru',
    'variant.prehistoricreborn.brachiosaurus.highland': 'Highland',
    'jade.prehistoricreborn.brachiosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.sauropod.reared': 'Reared up on its hind legs',
    'message.prehistoricreborn.sauropod.sneeze': 'The %s sneezed all over you. Bless you!',
    'subtitles.prehistoricreborn.brachiosaurus.ambient': 'Brachiosaurus hums',
    'subtitles.prehistoricreborn.brachiosaurus.call': 'Brachiosaurus sings',
    'subtitles.prehistoricreborn.brachiosaurus.rumble': 'Brachiosaurus rumbles',
    'subtitles.prehistoricreborn.brachiosaurus.calf': 'Brachiosaurus calf calls',
    'subtitles.prehistoricreborn.brachiosaurus.attack': 'Brachiosaurus swings its tail',
    'subtitles.prehistoricreborn.brachiosaurus.hurt': 'Brachiosaurus hurts',
    'subtitles.prehistoricreborn.brachiosaurus.death': 'Brachiosaurus dies',
    'subtitles.prehistoricreborn.brachiosaurus.sneeze': 'Brachiosaurus sneezes',
    'subtitles.prehistoricreborn.brachiosaurus.step': 'Ground-shaking footsteps',
    'entity.prehistoricreborn.diplodocus': 'Diplodocus',
    'item.prehistoricreborn.diplodocus_spawn_egg': 'Diplodocus Spawn Egg',
    'block.prehistoricreborn.diplodocus_egg': 'Diplodocus Egg',
    'variant.prehistoricreborn.diplodocus.titans': 'Titans (Walking with Dinosaurs)',
    'variant.prehistoricreborn.diplodocus.morrison': 'Morrison',
    'variant.prehistoricreborn.diplodocus.fernwood': 'Fernwood',
    'variant.prehistoricreborn.diplodocus.seismo': 'Seismo',
    'jade.prehistoricreborn.diplodocus.colours': 'Colours: %s',
    'jade.prehistoricreborn.diplodocus.hiding': 'Hiding in the forest',
    'subtitles.prehistoricreborn.diplodocus.ambient': 'Diplodocus hums',
    'subtitles.prehistoricreborn.diplodocus.call': 'Diplodocus calls',
    'subtitles.prehistoricreborn.diplodocus.rumble': 'Diplodocus rumbles',
    'subtitles.prehistoricreborn.diplodocus.calf': 'Diplodocus hatchling calls',
    'subtitles.prehistoricreborn.diplodocus.attack': 'Diplodocus swings its tail',
    'subtitles.prehistoricreborn.diplodocus.hurt': 'Diplodocus hurts',
    'subtitles.prehistoricreborn.diplodocus.death': 'Diplodocus dies',
    'subtitles.prehistoricreborn.diplodocus.sneeze': 'Diplodocus sneezes',
    'subtitles.prehistoricreborn.diplodocus.step': 'Ground-shaking footsteps',
    'entity.prehistoricreborn.ankylodocus': 'Ankylodocus',
    'item.prehistoricreborn.ankylodocus_spawn_egg': 'Ankylodocus Spawn Egg',
    'block.prehistoricreborn.ankylodocus_egg': 'Ankylodocus Egg',
    'variant.prehistoricreborn.ankylodocus.wu': 'Wu (Jurassic World Evolution)',
    'variant.prehistoricreborn.ankylodocus.game': 'Game (Jurassic World: The Game)',
    'variant.prehistoricreborn.ankylodocus.ironclad': 'Ironclad',
    'variant.prehistoricreborn.ankylodocus.rust': 'Rust',
    'jade.prehistoricreborn.ankylodocus.colours': 'Colours: %s',
    'jade.prehistoricreborn.ankylodocus.stance': 'Side-on: its club is ready',
    'jade.prehistoricreborn.ankylodocus.swinging': 'Swinging its tail club',
    'subtitles.prehistoricreborn.ankylodocus.ambient': 'Ankylodocus hums',
    'subtitles.prehistoricreborn.ankylodocus.call': 'Ankylodocus calls',
    'subtitles.prehistoricreborn.ankylodocus.threat': 'Ankylodocus bellows a warning',
    'subtitles.prehistoricreborn.ankylodocus.rumble': 'Ankylodocus rumbles',
    'subtitles.prehistoricreborn.ankylodocus.calf': 'Ankylodocus hatchling calls',
    'subtitles.prehistoricreborn.ankylodocus.attack': 'Ankylodocus swings its tail club',
    'subtitles.prehistoricreborn.ankylodocus.hurt': 'Ankylodocus hurts',
    'subtitles.prehistoricreborn.ankylodocus.death': 'Ankylodocus dies',
    'subtitles.prehistoricreborn.ankylodocus.sneeze': 'Ankylodocus sneezes',
    'subtitles.prehistoricreborn.ankylodocus.step': 'Ground-shaking footsteps',
    'entity.prehistoricreborn.mamenchisaurus': 'Mamenchisaurus',
    'item.prehistoricreborn.mamenchisaurus_spawn_egg': 'Mamenchisaurus Spawn Egg',
    'block.prehistoricreborn.mamenchisaurus_egg': 'Mamenchisaurus Egg',
    'variant.prehistoricreborn.mamenchisaurus.sorna': 'Sorna (The Lost World)',
    'variant.prehistoricreborn.mamenchisaurus.sichuan': 'Sichuan',
    'variant.prehistoricreborn.mamenchisaurus.bamboo': 'Bamboo',
    'variant.prehistoricreborn.mamenchisaurus.monsoon': 'Monsoon',
    'jade.prehistoricreborn.mamenchisaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.mamenchisaurus.stampede': 'Stampeding!',
    'jade.prehistoricreborn.mamenchisaurus.sheltered': 'Sheltering under the herd',
    'subtitles.prehistoricreborn.mamenchisaurus.ambient': 'Mamenchisaurus hums',
    'subtitles.prehistoricreborn.mamenchisaurus.call': 'Mamenchisaurus calls',
    'subtitles.prehistoricreborn.mamenchisaurus.alarm': 'Mamenchisaurus bellows an alarm',
    'subtitles.prehistoricreborn.mamenchisaurus.rumble': 'Mamenchisaurus rumbles',
    'subtitles.prehistoricreborn.mamenchisaurus.calf': 'Mamenchisaurus hatchling calls',
    'subtitles.prehistoricreborn.mamenchisaurus.attack': 'Mamenchisaurus swings its tail club',
    'subtitles.prehistoricreborn.mamenchisaurus.hurt': 'Mamenchisaurus hurts',
    'subtitles.prehistoricreborn.mamenchisaurus.death': 'Mamenchisaurus dies',
    'subtitles.prehistoricreborn.mamenchisaurus.sneeze': 'Mamenchisaurus sneezes',
    'subtitles.prehistoricreborn.mamenchisaurus.step': 'Ground-shaking footsteps',
    'entity.prehistoricreborn.apatosaurus': 'Apatosaurus',
    'item.prehistoricreborn.apatosaurus_spawn_egg': 'Apatosaurus Spawn Egg',
    'block.prehistoricreborn.apatosaurus_egg': 'Apatosaurus Egg',
    'variant.prehistoricreborn.apatosaurus.jurassic_world': 'Jurassic World',
    'variant.prehistoricreborn.apatosaurus.morrison': 'Morrison',
    'variant.prehistoricreborn.apatosaurus.louisae': 'Louisae',
    'variant.prehistoricreborn.apatosaurus.floodplain': 'Floodplain',
    'jade.prehistoricreborn.apatosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.apatosaurus.stampede': 'Stampeding!',
    'jade.prehistoricreborn.apatosaurus.mourning': 'Mourning a fallen herd member',
    'jade.prehistoricreborn.apatosaurus.wounded': 'Badly wounded: stroke it to calm it',
    'message.prehistoricreborn.apatosaurus.comforted': 'The %s calms under your hand.',
    'subtitles.prehistoricreborn.apatosaurus.ambient': 'Apatosaurus hums',
    'subtitles.prehistoricreborn.apatosaurus.call': 'Apatosaurus calls',
    'subtitles.prehistoricreborn.apatosaurus.rumble': 'Apatosaurus rumbles',
    'subtitles.prehistoricreborn.apatosaurus.mourn': 'Apatosaurus moans over its dead',
    'subtitles.prehistoricreborn.apatosaurus.threat': 'Apatosaurus bellows a warning',
    'subtitles.prehistoricreborn.apatosaurus.calf': 'Apatosaurus calf calls',
    'subtitles.prehistoricreborn.apatosaurus.attack': 'Apatosaurus lashes its tail',
    'subtitles.prehistoricreborn.apatosaurus.hurt': 'Apatosaurus hurts',
    'subtitles.prehistoricreborn.apatosaurus.death': 'Apatosaurus dies',
    'subtitles.prehistoricreborn.apatosaurus.step': 'Ground-shaking footsteps',
    'entity.prehistoricreborn.camarasaurus': 'Camarasaurus',
    'item.prehistoricreborn.camarasaurus_spawn_egg': 'Camarasaurus Spawn Egg',
    'block.prehistoricreborn.camarasaurus_egg': 'Camarasaurus Egg',
    'variant.prehistoricreborn.camarasaurus.evolution': 'Evolution',
    'variant.prehistoricreborn.camarasaurus.supremus': 'Supremus',
    'variant.prehistoricreborn.camarasaurus.lentus': 'Lentus',
    'variant.prehistoricreborn.camarasaurus.uplands': 'Uplands',
    'jade.prehistoricreborn.camarasaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.camarasaurus.migrating': 'Migrating with its herd',
    'jade.prehistoricreborn.camarasaurus.hiding': 'Hiding in the undergrowth',
    'subtitles.prehistoricreborn.camarasaurus.ambient': 'Camarasaurus hums',
    'subtitles.prehistoricreborn.camarasaurus.call': 'Camarasaurus trumpets',
    'subtitles.prehistoricreborn.camarasaurus.contact': 'Camarasaurus calls to the herd',
    'subtitles.prehistoricreborn.camarasaurus.rumble': 'Camarasaurus rumbles',
    'subtitles.prehistoricreborn.camarasaurus.threat': 'Camarasaurus bellows a warning',
    'subtitles.prehistoricreborn.camarasaurus.calf': 'Camarasaurus calf bleats',
    'subtitles.prehistoricreborn.camarasaurus.attack': 'Camarasaurus swings its tail',
    'subtitles.prehistoricreborn.camarasaurus.hurt': 'Camarasaurus hurts',
    'subtitles.prehistoricreborn.camarasaurus.death': 'Camarasaurus dies',
    'subtitles.prehistoricreborn.camarasaurus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.nigersaurus': 'Nigersaurus',
    'item.prehistoricreborn.nigersaurus_spawn_egg': 'Nigersaurus Spawn Egg',
    'block.prehistoricreborn.nigersaurus_egg': 'Nigersaurus Egg',
    'variant.prehistoricreborn.nigersaurus.evolution': 'Evolution',
    'variant.prehistoricreborn.nigersaurus.elrhaz': 'Elrhaz',
    'variant.prehistoricreborn.nigersaurus.gadoufaoua': 'Gadoufaoua',
    'variant.prehistoricreborn.nigersaurus.tenere': 'Tenere',
    'jade.prehistoricreborn.nigersaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.nigersaurus.mowing': 'Mowing the ground',
    'jade.prehistoricreborn.nigersaurus.teeth': 'Rows of teeth shed: %s',
    'subtitles.prehistoricreborn.nigersaurus.ambient': 'Nigersaurus grunts',
    'subtitles.prehistoricreborn.nigersaurus.call': 'Nigersaurus calls to the herd',
    'subtitles.prehistoricreborn.nigersaurus.rumble': 'Nigersaurus rumbles',
    'subtitles.prehistoricreborn.nigersaurus.threat': 'Nigersaurus bellows a warning',
    'subtitles.prehistoricreborn.nigersaurus.calf': 'Nigersaurus calf bleats',
    'subtitles.prehistoricreborn.nigersaurus.attack': 'Nigersaurus swings its tail',
    'subtitles.prehistoricreborn.nigersaurus.hurt': 'Nigersaurus hurts',
    'subtitles.prehistoricreborn.nigersaurus.death': 'Nigersaurus dies',
    'subtitles.prehistoricreborn.nigersaurus.snort': 'Nigersaurus snorts',
    'subtitles.prehistoricreborn.nigersaurus.step': 'Footsteps',
    'entity.prehistoricreborn.dreadnoughtus': 'Dreadnoughtus',
    'item.prehistoricreborn.dreadnoughtus_spawn_egg': 'Dreadnoughtus Spawn Egg',
    'block.prehistoricreborn.dreadnoughtus_egg': 'Dreadnoughtus Egg',
    'variant.prehistoricreborn.dreadnoughtus.dominion': 'Dominion',
    'variant.prehistoricreborn.dreadnoughtus.moss': 'Moss',
    'variant.prehistoricreborn.dreadnoughtus.patagonia': 'Patagonia',
    'variant.prehistoricreborn.dreadnoughtus.ashfall': 'Ashfall',
    'jade.prehistoricreborn.dreadnoughtus.colours': 'Colours: %s',
    'jade.prehistoricreborn.dreadnoughtus.fears_nothing': 'Fears nothing',
    'jade.prehistoricreborn.dreadnoughtus.feeding': 'In a feeding bout',
    'jade.prehistoricreborn.dreadnoughtus.display': 'Throat sac display',
    'subtitles.prehistoricreborn.dreadnoughtus.ambient': 'Dreadnoughtus hums',
    'subtitles.prehistoricreborn.dreadnoughtus.call': 'Dreadnoughtus calls',
    'subtitles.prehistoricreborn.dreadnoughtus.display': 'Dreadnoughtus booms',
    'subtitles.prehistoricreborn.dreadnoughtus.threat': 'Dreadnoughtus bellows a warning',
    'subtitles.prehistoricreborn.dreadnoughtus.rumble': 'Dreadnoughtus rumbles',
    'subtitles.prehistoricreborn.dreadnoughtus.calf': 'Dreadnoughtus calf calls',
    'subtitles.prehistoricreborn.dreadnoughtus.attack': 'Dreadnoughtus swipes its tail',
    'subtitles.prehistoricreborn.dreadnoughtus.hurt': 'Dreadnoughtus hurts',
    'subtitles.prehistoricreborn.dreadnoughtus.death': 'Dreadnoughtus dies',
    'subtitles.prehistoricreborn.dreadnoughtus.sneeze': 'Dreadnoughtus sneezes',
    'subtitles.prehistoricreborn.dreadnoughtus.step': 'Earth-shaking footsteps',
    'entity.prehistoricreborn.dimetrodon': 'Dimetrodon',
    'item.prehistoricreborn.dimetrodon_spawn_egg': 'Dimetrodon Spawn Egg',
    'block.prehistoricreborn.dimetrodon_egg': 'Dimetrodon Egg',
    'variant.prehistoricreborn.dimetrodon.dominion': 'Dominion (Jurassic World Dominion)',
    'variant.prehistoricreborn.dimetrodon.red_beds': 'Red Beds',
    'variant.prehistoricreborn.dimetrodon.bromacker': 'Bromacker',
    'variant.prehistoricreborn.dimetrodon.ember': 'Ember',
    'jade.prehistoricreborn.dimetrodon.colours': 'Colours: %s',
    'jade.prehistoricreborn.dimetrodon.synapsid': 'A synapsid - not a dinosaur',
    'jade.prehistoricreborn.dimetrodon.cold': 'Cold and sluggish (%s%%)',
    'jade.prehistoricreborn.dimetrodon.warm': 'Warm (%s%%)',
    'jade.prehistoricreborn.dimetrodon.hot': 'Hot: fast and fierce (%s%%)',
    'jade.prehistoricreborn.dimetrodon.basking': 'Basking in the sun',
    'jade.prehistoricreborn.dimetrodon.huddling': 'Huddling with its kind',
    'jade.prehistoricreborn.dimetrodon.lurking': 'Lying in wait by the water',
    'jade.prehistoricreborn.dimetrodon.lurking_dark': 'Lying in wait in the dark',
    'jade.prehistoricreborn.dimetrodon.display': 'Sail display - back off!',
    'subtitles.prehistoricreborn.dimetrodon.ambient': 'Dimetrodon growls',
    'subtitles.prehistoricreborn.dimetrodon.roar': 'Dimetrodon roars',
    'subtitles.prehistoricreborn.dimetrodon.threat': 'Dimetrodon hisses',
    'subtitles.prehistoricreborn.dimetrodon.attack': 'Dimetrodon bites',
    'subtitles.prehistoricreborn.dimetrodon.hurt': 'Dimetrodon hurts',
    'subtitles.prehistoricreborn.dimetrodon.death': 'Dimetrodon dies',
    'subtitles.prehistoricreborn.dimetrodon.call': 'An eerie, almost human call',
    'subtitles.prehistoricreborn.dimetrodon.baby': 'Baby Dimetrodon squeaks',
    'subtitles.prehistoricreborn.dimetrodon.bask': 'Dimetrodon rumbles contentedly',
    'subtitles.prehistoricreborn.dimetrodon.step': 'Footsteps',
    'subtitles.prehistoricreborn.dimetrodon.step_run': 'Footsteps run',
    'entity.prehistoricreborn.spinoraptor': 'Spinoraptor',
    'item.prehistoricreborn.spinoraptor_spawn_egg': 'Spinoraptor Spawn Egg',
    'block.prehistoricreborn.spinoraptor_egg': 'Spinoraptor Egg',
    'variant.prehistoricreborn.spinoraptor.evolution': 'Evolution (Secrets of Dr. Wu)',
    'variant.prehistoricreborn.spinoraptor.arid': 'Arid',
    'variant.prehistoricreborn.spinoraptor.lux': 'Lux (bioluminescent)',
    'variant.prehistoricreborn.spinoraptor.marsh': 'Marsh',
    'jade.prehistoricreborn.spinoraptor.colours': 'Colours: %s',
    'jade.prehistoricreborn.spinoraptor.hybrid': 'Spinosaurus x Velociraptor',
    'jade.prehistoricreborn.spinoraptor.display': 'Sail display: attacking!',
    'jade.prehistoricreborn.spinoraptor.fishing': 'Fishing',
    'jade.prehistoricreborn.spinoraptor.content': 'Content: %s of its kind near',
    'jade.prehistoricreborn.spinoraptor.alone': 'Alone (it needs its kind)',
    'jade.prehistoricreborn.spinoraptor.agitated': 'Agitated: alone for %s min',
    'subtitles.prehistoricreborn.spinoraptor.ambient': 'Spinoraptor chuffs',
    'subtitles.prehistoricreborn.spinoraptor.call': 'Spinoraptor barks to its pack',
    'subtitles.prehistoricreborn.spinoraptor.roar': 'Spinoraptor roars',
    'subtitles.prehistoricreborn.spinoraptor.threat': 'Spinoraptor hisses',
    'subtitles.prehistoricreborn.spinoraptor.attack': 'Spinoraptor snaps',
    'subtitles.prehistoricreborn.spinoraptor.hurt': 'Spinoraptor hurts',
    'subtitles.prehistoricreborn.spinoraptor.death': 'Spinoraptor dies',
    'subtitles.prehistoricreborn.spinoraptor.breath': 'Spinoraptor breathes',
    'subtitles.prehistoricreborn.spinoraptor.chirp': 'Baby Spinoraptor chirps',
    'subtitles.prehistoricreborn.spinoraptor.step': 'Footsteps',
    'subtitles.prehistoricreborn.spinoraptor.step_run': 'Footsteps run',
    'entity.prehistoricreborn.corythosaurus': 'Corythosaurus',
    'item.prehistoricreborn.corythosaurus_spawn_egg': 'Corythosaurus Spawn Egg',
    'block.prehistoricreborn.corythosaurus_egg': 'Corythosaurus Egg',
    'variant.prehistoricreborn.corythosaurus.isla_sorna': 'Isla Sorna (Jurassic Park III)',
    'variant.prehistoricreborn.corythosaurus.casuarius': 'Casuarius',
    'variant.prehistoricreborn.corythosaurus.delta': 'Delta',
    'variant.prehistoricreborn.corythosaurus.red_deer': 'Red Deer',
    'jade.prehistoricreborn.corythosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.corythosaurus.breeding': 'In breeding colours',
    'subtitles.prehistoricreborn.corythosaurus.ambient': 'Corythosaurus grunts',
    'subtitles.prehistoricreborn.corythosaurus.call': 'Corythosaurus booms',
    'subtitles.prehistoricreborn.corythosaurus.alarm': 'Corythosaurus sounds the alarm',
    'subtitles.prehistoricreborn.corythosaurus.display': 'Corythosaurus shows off its crest',
    'subtitles.prehistoricreborn.corythosaurus.attack': 'Corythosaurus strikes',
    'subtitles.prehistoricreborn.corythosaurus.hurt': 'Corythosaurus hurts',
    'subtitles.prehistoricreborn.corythosaurus.death': 'Corythosaurus dies',
    'subtitles.prehistoricreborn.corythosaurus.calf': 'Corythosaurus calf squeaks',
    'subtitles.prehistoricreborn.corythosaurus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.edmontosaurus': 'Edmontosaurus',
    'item.prehistoricreborn.edmontosaurus_spawn_egg': 'Edmontosaurus Spawn Egg',
    'block.prehistoricreborn.edmontosaurus_egg': 'Edmontosaurus Egg',
    'variant.prehistoricreborn.edmontosaurus.evolution': 'Evolution (Jurassic World Evolution)',
    'variant.prehistoricreborn.edmontosaurus.regalis': 'Regalis',
    'variant.prehistoricreborn.edmontosaurus.hell_creek': 'Hell Creek',
    'variant.prehistoricreborn.edmontosaurus.arctic': 'Arctic',
    'jade.prehistoricreborn.edmontosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.edmontosaurus.comb': 'Comb flushed',
    'jade.prehistoricreborn.edmontosaurus.standoff': 'Standing off a predator',
    'jade.prehistoricreborn.edmontosaurus.migrating': 'Migrating with its herd',
    'jade.prehistoricreborn.edmontosaurus.scars': 'Tail bites survived: %s',
    'subtitles.prehistoricreborn.edmontosaurus.ambient': 'Edmontosaurus grunts',
    'subtitles.prehistoricreborn.edmontosaurus.call': 'Edmontosaurus calls',
    'subtitles.prehistoricreborn.edmontosaurus.alarm': 'Edmontosaurus sounds the alarm',
    'subtitles.prehistoricreborn.edmontosaurus.bellow': 'Edmontosaurus bellows',
    'subtitles.prehistoricreborn.edmontosaurus.attack': 'Edmontosaurus strikes',
    'subtitles.prehistoricreborn.edmontosaurus.hurt': 'Edmontosaurus hurts',
    'subtitles.prehistoricreborn.edmontosaurus.death': 'Edmontosaurus dies',
    'subtitles.prehistoricreborn.edmontosaurus.calf': 'Edmontosaurus calf squeaks',
    'subtitles.prehistoricreborn.edmontosaurus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.lambeosaurus': 'Lambeosaurus',
    'item.prehistoricreborn.lambeosaurus_spawn_egg': 'Lambeosaurus Spawn Egg',
    'block.prehistoricreborn.lambeosaurus_egg': 'Lambeosaurus Egg',
    'variant.prehistoricreborn.lambeosaurus.isla_sorna': 'Isla Sorna',
    'variant.prehistoricreborn.lambeosaurus.lambei': 'Lambei',
    'variant.prehistoricreborn.lambeosaurus.magnicristatus': 'Magnicristatus',
    'variant.prehistoricreborn.lambeosaurus.estuary': 'Estuary',
    'jade.prehistoricreborn.lambeosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.lambeosaurus.sentinel': 'Standing sentinel for its herd',
    'subtitles.prehistoricreborn.lambeosaurus.ambient': 'Lambeosaurus grunts',
    'subtitles.prehistoricreborn.lambeosaurus.call': 'Lambeosaurus calls',
    'subtitles.prehistoricreborn.lambeosaurus.alarm': 'Lambeosaurus sounds the alarm',
    'subtitles.prehistoricreborn.lambeosaurus.threat': 'Lambeosaurus honks a threat',
    'subtitles.prehistoricreborn.lambeosaurus.attack': 'Lambeosaurus strikes',
    'subtitles.prehistoricreborn.lambeosaurus.hurt': 'Lambeosaurus hurts',
    'subtitles.prehistoricreborn.lambeosaurus.death': 'Lambeosaurus dies',
    'subtitles.prehistoricreborn.lambeosaurus.calf': 'Lambeosaurus calf squeaks',
    'subtitles.prehistoricreborn.lambeosaurus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.therizinosaurus': 'Therizinosaurus',
    'item.prehistoricreborn.therizinosaurus_spawn_egg': 'Therizinosaurus Spawn Egg',
    'block.prehistoricreborn.therizinosaurus_egg': 'Therizinosaurus Egg',
    'variant.prehistoricreborn.therizinosaurus.dominion': 'Dominion (Jurassic World Dominion)',
    'variant.prehistoricreborn.therizinosaurus.nemegt': 'Nemegt',
    'variant.prehistoricreborn.therizinosaurus.russet': 'Russet',
    'variant.prehistoricreborn.therizinosaurus.pied': 'Pied',
    'jade.prehistoricreborn.therizinosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.therizinosaurus.lost': 'Has lost you - keep still!',
    'jade.prehistoricreborn.therizinosaurus.fighting': 'Claws out!',
    'subtitles.prehistoricreborn.therizinosaurus.ambient': 'Therizinosaurus grumbles',
    'subtitles.prehistoricreborn.therizinosaurus.roar': 'Therizinosaurus bellows',
    'subtitles.prehistoricreborn.therizinosaurus.threat': 'Therizinosaurus hisses a warning',
    'subtitles.prehistoricreborn.therizinosaurus.attack': 'Therizinosaurus slashes',
    'subtitles.prehistoricreborn.therizinosaurus.hurt': 'Therizinosaurus hurts',
    'subtitles.prehistoricreborn.therizinosaurus.death': 'Therizinosaurus dies',
    'subtitles.prehistoricreborn.therizinosaurus.calf': 'Therizinosaurus calf calls',
    'subtitles.prehistoricreborn.therizinosaurus.step': 'Heavy footsteps',
    'entity.prehistoricreborn.mosasaurus': 'Mosasaurus',
    'item.prehistoricreborn.mosasaurus_spawn_egg': 'Mosasaurus Spawn Egg',
    'block.prehistoricreborn.mosasaurus_egg': 'Mosasaurus Egg',
    'variant.prehistoricreborn.mosasaurus.lagoon': 'Lagoon (Jurassic World)',
    'variant.prehistoricreborn.mosasaurus.maastricht': 'Maastricht',
    'variant.prehistoricreborn.mosasaurus.abyssal': 'Abyssal',
    'variant.prehistoricreborn.mosasaurus.tiger': 'Tiger',
    'jade.prehistoricreborn.mosasaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.marine.holding': 'In its jaws: %s',
    'entity.prehistoricreborn.dunkleosteus': 'Dunkleosteus',
    'item.prehistoricreborn.dunkleosteus_spawn_egg': 'Dunkleosteus Spawn Egg',
    'block.prehistoricreborn.dunkleosteus_egg': 'Dunkleosteus Eggs',
    'variant.prehistoricreborn.dunkleosteus.monsters': 'Monsters (Walking with Monsters)',
    'variant.prehistoricreborn.dunkleosteus.cleveland': 'Cleveland',
    'variant.prehistoricreborn.dunkleosteus.grouper': 'Grouper',
    'variant.prehistoricreborn.dunkleosteus.barred': 'Barred',
    'jade.prehistoricreborn.dunkleosteus.colours': 'Colours: %s',
    'jade.prehistoricreborn.dunkleosteus.lurking': 'Lying in wait',
    'jade.prehistoricreborn.dunkleosteus.digesting': 'Digesting a meal',
    'subtitles.prehistoricreborn.dunkleosteus.ambient': 'Dunkleosteus grunts',
    'subtitles.prehistoricreborn.dunkleosteus.threat': 'Dunkleosteus threatens',
    'subtitles.prehistoricreborn.dunkleosteus.attack': 'Dunkleosteus jaws snap',
    'subtitles.prehistoricreborn.dunkleosteus.hurt': 'Dunkleosteus hurts',
    'subtitles.prehistoricreborn.dunkleosteus.death': 'Dunkleosteus dies',
    'subtitles.prehistoricreborn.dunkleosteus.chirp': 'Dunkleosteus fry squeaks',
    'subtitles.prehistoricreborn.dunkleosteus.gulp': 'Dunkleosteus gulps',
    'jade.prehistoricreborn.marine.stranded': 'Stranded out of the water!',
    'jade.prehistoricreborn.marine.breath': 'Breath: %s',
    'subtitles.prehistoricreborn.mosasaurus.ambient': 'Mosasaurus rumbles',
    'subtitles.prehistoricreborn.mosasaurus.roar': 'Mosasaurus roars',
    'subtitles.prehistoricreborn.mosasaurus.call': 'Mosasaurus calls across the water',
    'subtitles.prehistoricreborn.mosasaurus.attack': 'Mosasaurus snaps',
    'subtitles.prehistoricreborn.mosasaurus.hurt': 'Mosasaurus bellows in pain',
    'subtitles.prehistoricreborn.mosasaurus.death': 'Mosasaurus dies',
    'subtitles.prehistoricreborn.mosasaurus.chirp': 'Baby Mosasaurus squeaks',
    'subtitles.prehistoricreborn.mosasaurus.breath': 'Mosasaurus blows',
    'commands.prehistoricreborn.dna': 'Gave a %s DNA disc (%s%%)',
    'commands.prehistoricreborn.formula': 'Gave the %s formula (%s discs): mix them in the Hybridizer',
    'commands.prehistoricreborn.unknown': 'No such creature',
    'commands.prehistoricreborn.no_formula': 'That is not a dinosaur with a formula',
    'item.prehistoricreborn.paleontologists_handbook': "Paleontologist's Handbook",
    'tooltip.prehistoricreborn.paleontologists_handbook': 'Right-click to read: everything you need to know.',
    'message.prehistoricreborn.handbook.given': "You found a Paleontologist's Handbook: right-click it to learn how to bring dinosaurs back.",
    'handbook.prehistoricreborn.contents': 'Contents',
    'handbook.prehistoricreborn.back_to_contents': 'Back to the contents',
    'handbook.prehistoricreborn.section.guide': 'The Guide',
    'handbook.prehistoricreborn.section.small': 'Small Animals',
    'handbook.prehistoricreborn.section.hunters': 'The Hunters',
    'handbook.prehistoricreborn.section.hybrids': 'Lab Hybrids',
    'handbook.prehistoricreborn.section.fliers': 'The Fliers',
    'handbook.prehistoricreborn.section.horned': 'Plant-eaters',
    'handbook.prehistoricreborn.section.duckbills': 'Duck-bills',
    'handbook.prehistoricreborn.section.sauropods': 'Sauropods',
    'handbook.prehistoricreborn.section.sea': 'The Seas',
}
LANG.update({
    'entity.prehistoricreborn.segisaurus': 'Segisaurus',
    'item.prehistoricreborn.segisaurus_spawn_egg': 'Segisaurus Spawn Egg',
    'block.prehistoricreborn.segisaurus_egg': 'Segisaurus Eggs',
    'variant.prehistoricreborn.segisaurus.navajo': 'Navajo',
    'variant.prehistoricreborn.segisaurus.tsegi': 'Tsegi Canyon',
    'variant.prehistoricreborn.segisaurus.game_gear': 'Game Gear (The Lost World)',
    'variant.prehistoricreborn.segisaurus.ghost_dune': 'Ghost Dune',
    'jade.prehistoricreborn.segisaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.segisaurus.flock': 'Flock of %s',
    'jade.prehistoricreborn.segisaurus.bathing': 'Taking a sand bath',
    'jade.prehistoricreborn.segisaurus.digging': 'Digging',
    'jade.prehistoricreborn.segisaurus.sheltering': 'Sheltering from the heat',
    'jade.prehistoricreborn.segisaurus.panting': 'Panting in the heat',
    'message.prehistoricreborn.segisaurus.warning': '%s hears a %s to the %s, %s blocks away!',
    'message.prehistoricreborn.segisaurus.dir.north': 'north',
    'message.prehistoricreborn.segisaurus.dir.north_east': 'north-east',
    'message.prehistoricreborn.segisaurus.dir.east': 'east',
    'message.prehistoricreborn.segisaurus.dir.south_east': 'south-east',
    'message.prehistoricreborn.segisaurus.dir.south': 'south',
    'message.prehistoricreborn.segisaurus.dir.south_west': 'south-west',
    'message.prehistoricreborn.segisaurus.dir.west': 'west',
    'message.prehistoricreborn.segisaurus.dir.north_west': 'north-west',
    'subtitles.prehistoricreborn.segisaurus.ambient': 'Segisaurus chirrups',
    'subtitles.prehistoricreborn.segisaurus.call': 'Segisaurus calls',
    'subtitles.prehistoricreborn.segisaurus.alarm': 'Segisaurus shrieks an alarm',
    'subtitles.prehistoricreborn.segisaurus.threat': 'Segisaurus hisses',
    'subtitles.prehistoricreborn.segisaurus.attack': 'Segisaurus snaps',
    'subtitles.prehistoricreborn.segisaurus.hurt': 'Segisaurus yelps',
    'subtitles.prehistoricreborn.segisaurus.death': 'Segisaurus dies',
    'subtitles.prehistoricreborn.segisaurus.chirp': 'Segisaurus chick cheeps',
    'subtitles.prehistoricreborn.segisaurus.find': 'Segisaurus chirps over a find',
})

LANG.update({
    'entity.prehistoricreborn.troodon': 'Troodon',
    'item.prehistoricreborn.troodon_spawn_egg': 'Troodon Spawn Egg',
    'block.prehistoricreborn.troodon_egg': 'Troodon Eggs',
    'variant.prehistoricreborn.troodon.evolution': 'Evolution (Jurassic World)',
    'variant.prehistoricreborn.troodon.dinosaur_park': 'Dinosaur Park',
    'variant.prehistoricreborn.troodon.prince_creek': 'Prince Creek',
    'variant.prehistoricreborn.troodon.dusk': 'Dusk',
    'jade.prehistoricreborn.troodon.colours': 'Colours: %s',
    'jade.prehistoricreborn.troodon.nocturnal': 'Asleep (a night hunter)',
    'jade.prehistoricreborn.troodon.brooding': 'Brooding its clutch',
    'jade.prehistoricreborn.troodon.backing_off': 'Backing off (venom working)',
    'jade.prehistoricreborn.troodon.pack': 'Pack of %s',
    'message.prehistoricreborn.troodon.watch': '%s clicks softly - it sees %s in the dark (%s in all)',
    'subtitles.prehistoricreborn.troodon.ambient': 'Troodon trills',
    'subtitles.prehistoricreborn.troodon.call': 'Troodon calls',
    'subtitles.prehistoricreborn.troodon.mate_call': 'Troodon croons',
    'subtitles.prehistoricreborn.troodon.alarm': 'Troodon shrieks in alarm',
    'subtitles.prehistoricreborn.troodon.threat': 'Troodon hisses',
    'subtitles.prehistoricreborn.troodon.attack': 'Troodon snaps',
    'subtitles.prehistoricreborn.troodon.click': 'Troodon clicks',
    'subtitles.prehistoricreborn.troodon.hurt': 'Troodon squeals',
    'subtitles.prehistoricreborn.troodon.death': 'Troodon dies',
    'subtitles.prehistoricreborn.troodon.chirp': 'Troodon chick cheeps',
    'subtitles.prehistoricreborn.troodon.step': 'Light footsteps',
    'subtitles.prehistoricreborn.troodon.step_run': 'Light footsteps patter',
})
LANG.update({
    'entity.prehistoricreborn.coelurus': 'Coelurus',
    'item.prehistoricreborn.coelurus_spawn_egg': 'Coelurus Spawn Egg',
    'block.prehistoricreborn.coelurus_egg': 'Coelurus Eggs',
    'variant.prehistoricreborn.coelurus.dino_rivals': 'Dino Rivals (Jurassic World)',
    'variant.prehistoricreborn.coelurus.morrison': 'Morrison',
    'variant.prehistoricreborn.coelurus.conifer': 'Conifer',
    'variant.prehistoricreborn.coelurus.como_bluff': 'Como Bluff',
    'jade.prehistoricreborn.coelurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.coelurus.darting': 'Darting away - zig-zagging',
    'jade.prehistoricreborn.coelurus.waiting': 'Waiting at the edge of a kill',
    'jade.prehistoricreborn.coelurus.group': 'With %s of its kind',
    'subtitles.prehistoricreborn.coelurus.ambient': 'Coelurus chirrups',
    'subtitles.prehistoricreborn.coelurus.call': 'Coelurus calls',
    'subtitles.prehistoricreborn.coelurus.alarm': 'Coelurus shrieks in alarm',
    'subtitles.prehistoricreborn.coelurus.threat': 'Coelurus hisses',
    'subtitles.prehistoricreborn.coelurus.attack': 'Coelurus snaps',
    'subtitles.prehistoricreborn.coelurus.hurt': 'Coelurus squeals',
    'subtitles.prehistoricreborn.coelurus.death': 'Coelurus dies',
    'subtitles.prehistoricreborn.coelurus.chirp': 'Coelurus chick cheeps',
    'subtitles.prehistoricreborn.coelurus.step': 'Light footsteps',
    'subtitles.prehistoricreborn.coelurus.step_run': 'Light footsteps patter',
})

LANG.update({
    'entity.prehistoricreborn.othnielia': 'Othnielia',
    'item.prehistoricreborn.othnielia_spawn_egg': 'Othnielia Spawn Egg',
    'block.prehistoricreborn.othnielia_egg': 'Othnielia Eggs',
    'variant.prehistoricreborn.othnielia.time_of_the_titans': 'Time of the Titans (Walking with Dinosaurs)',
    'variant.prehistoricreborn.othnielia.fern_savanna': 'Fern Savanna',
    'variant.prehistoricreborn.othnielia.gallery_forest': 'Gallery Forest',
    'variant.prehistoricreborn.othnielia.garden_park': 'Garden Park',
    'jade.prehistoricreborn.othnielia.colours': 'Colours: %s',
    'jade.prehistoricreborn.othnielia.herd': 'Herd of %s',
    'jade.prehistoricreborn.othnielia.giants': 'Keeping near the giants',
    'jade.prehistoricreborn.othnielia.sentinel': 'Standing sentinel for the herd',
    'jade.prehistoricreborn.othnielia.night_watch': 'Keeping watch while you sleep',
    'message.prehistoricreborn.othnielia.lookout': '%s shrieks a warning: %s is coming!',
    'message.prehistoricreborn.othnielia.rally': '%s shrieks a warning: %s is coming! %s of your giants answer',
    'message.prehistoricreborn.othnielia.wake': '%s wakes you: %s is coming!',
    'subtitles.prehistoricreborn.othnielia.ambient': 'Othnielia chirrups',
    'subtitles.prehistoricreborn.othnielia.call': 'Othnielia calls',
    'subtitles.prehistoricreborn.othnielia.alarm': 'Othnielia shrieks an alarm',
    'subtitles.prehistoricreborn.othnielia.threat': 'Othnielia hisses',
    'subtitles.prehistoricreborn.othnielia.attack': 'Othnielia kicks',
    'subtitles.prehistoricreborn.othnielia.hurt': 'Othnielia squeals',
    'subtitles.prehistoricreborn.othnielia.death': 'Othnielia dies',
    'subtitles.prehistoricreborn.othnielia.chirp': 'Othnielia chick cheeps',
})

LANG.update({
    'entity.prehistoricreborn.ornithomimus': 'Ornithomimus',
    'item.prehistoricreborn.ornithomimus_spawn_egg': 'Ornithomimus Spawn Egg',
    'block.prehistoricreborn.ornithomimus_egg': 'Ornithomimus Eggs',
    'variant.prehistoricreborn.ornithomimus.alberta': 'Alberta',
    'variant.prehistoricreborn.ornithomimus.pied': 'Pied',
    'variant.prehistoricreborn.ornithomimus.dusk': 'Dusk',
    'variant.prehistoricreborn.ornithomimus.badlands': 'Badlands',
    'jade.prehistoricreborn.ornithomimus.colours': 'Colours: %s',
    'jade.prehistoricreborn.ornithomimus.display': 'Spreading its wings (display)',
    'jade.prehistoricreborn.ornithomimus.fleeing': 'Fleeing - swerving!',
    'subtitles.prehistoricreborn.ornithomimus.ambient': 'Ornithomimus clucks',
    'subtitles.prehistoricreborn.ornithomimus.call': 'Ornithomimus calls',
    'subtitles.prehistoricreborn.ornithomimus.alarm': 'Ornithomimus honks an alarm',
    'subtitles.prehistoricreborn.ornithomimus.threat': 'Ornithomimus hisses',
    'subtitles.prehistoricreborn.ornithomimus.attack': 'Ornithomimus kicks',
    'subtitles.prehistoricreborn.ornithomimus.hurt': 'Ornithomimus squawks',
    'subtitles.prehistoricreborn.ornithomimus.death': 'Ornithomimus dies',
    'subtitles.prehistoricreborn.ornithomimus.chick': 'Ornithomimus chick peeps',
    'subtitles.prehistoricreborn.ornithomimus.step': 'Light footsteps',
    'subtitles.prehistoricreborn.ornithomimus.step_run': 'Running footsteps',
})

LANG.update({
    'entity.prehistoricreborn.tropeognathus': 'Tropeognathus',
    'item.prehistoricreborn.tropeognathus_spawn_egg': 'Tropeognathus Spawn Egg',
    'block.prehistoricreborn.tropeognathus_egg': 'Tropeognathus Egg',
    'variant.prehistoricreborn.tropeognathus.giant_of_the_skies': 'Giant of the Skies (Walking with Dinosaurs)',
    'variant.prehistoricreborn.tropeognathus.gannet': 'Gannet',
    'variant.prehistoricreborn.tropeognathus.sooty': 'Sooty',
    'variant.prehistoricreborn.tropeognathus.santana': 'Santana',
    'jade.prehistoricreborn.tropeognathus.colours': 'Colours: %s',
    'jade.prehistoricreborn.tropeognathus.in_colour': 'In breeding colour',
    'jade.prehistoricreborn.tropeognathus.duel': 'Crest duel at the lek',
    'jade.prehistoricreborn.tropeognathus.display': 'Lek display',
    'jade.prehistoricreborn.tropeognathus.skimming': 'Skim-fishing',
    'jade.prehistoricreborn.tropeognathus.storm': 'Sitting out the storm',
    'jade.prehistoricreborn.tropeognathus.floating': 'Resting on the water',
    'jade.prehistoricreborn.tropeognathus.voyage': 'Voyaging over the sea',
    'jade.prehistoricreborn.tropeognathus.soaring': 'Soaring over the sea',
    'jade.prehistoricreborn.tropeognathus.gliding': 'Gliding',
    'jade.prehistoricreborn.tropeognathus.flying': 'Flying',
    'subtitles.prehistoricreborn.tropeognathus.ambient': 'Tropeognathus croaks',
    'subtitles.prehistoricreborn.tropeognathus.call': 'Tropeognathus cries over the sea',
    'subtitles.prehistoricreborn.tropeognathus.display': 'Tropeognathus chatters its display',
    'subtitles.prehistoricreborn.tropeognathus.threat': 'Tropeognathus hisses',
    'subtitles.prehistoricreborn.tropeognathus.attack': 'Tropeognathus snaps',
    'subtitles.prehistoricreborn.tropeognathus.clack': 'Crests clack together',
    'subtitles.prehistoricreborn.tropeognathus.hurt': 'Tropeognathus hurts',
    'subtitles.prehistoricreborn.tropeognathus.death': 'Tropeognathus dies',
    'subtitles.prehistoricreborn.tropeognathus.chick': 'Tropeognathus hatchling cheeps',
})

LANG.update({
    'entity.prehistoricreborn.alvarezsaurus': 'Alvarezsaurus',
    'item.prehistoricreborn.alvarezsaurus_spawn_egg': 'Alvarezsaurus Spawn Egg',
    'block.prehistoricreborn.alvarezsaurus_egg': 'Alvarezsaurus Eggs',
    'variant.prehistoricreborn.alvarezsaurus.barn_owl': 'Barn Owl (Prehistoric Planet)',
    'variant.prehistoricreborn.alvarezsaurus.neuquen': 'Neuquen',
    'variant.prehistoricreborn.alvarezsaurus.nightjar': 'Nightjar',
    'variant.prehistoricreborn.alvarezsaurus.ochre': 'Ochre',
    'jade.prehistoricreborn.alvarezsaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.alvarezsaurus.bolting': 'Bolting (flock alarm)',
    'jade.prehistoricreborn.alvarezsaurus.digging': 'Digging for insects',
    'jade.prehistoricreborn.alvarezsaurus.group': 'In a flock of %s',
    'subtitles.prehistoricreborn.alvarezsaurus.ambient': 'Alvarezsaurus peeps',
    'subtitles.prehistoricreborn.alvarezsaurus.call': 'Alvarezsaurus trills',
    'subtitles.prehistoricreborn.alvarezsaurus.alarm': 'Alvarezsaurus shrieks an alarm',
    'subtitles.prehistoricreborn.alvarezsaurus.threat': 'Alvarezsaurus hisses',
    'subtitles.prehistoricreborn.alvarezsaurus.attack': 'Alvarezsaurus snaps',
    'subtitles.prehistoricreborn.alvarezsaurus.hurt': 'Alvarezsaurus squeals',
    'subtitles.prehistoricreborn.alvarezsaurus.death': 'Alvarezsaurus dies',
    'subtitles.prehistoricreborn.alvarezsaurus.chirp': 'Alvarezsaurus chick cheeps',
    'subtitles.prehistoricreborn.alvarezsaurus.snuffle': 'Alvarezsaurus snuffles and digs',
    'subtitles.prehistoricreborn.alvarezsaurus.step': 'Tiny footsteps',
    'subtitles.prehistoricreborn.alvarezsaurus.step_run': 'Tiny footsteps patter',
})

LANG.update({
    'entity.prehistoricreborn.moganopterus': 'Moganopterus',
    'item.prehistoricreborn.moganopterus_spawn_egg': 'Moganopterus Spawn Egg',
    'block.prehistoricreborn.moganopterus_egg': 'Moganopterus Egg',
    'variant.prehistoricreborn.moganopterus.yixian': 'Yixian',
    'variant.prehistoricreborn.moganopterus.heron': 'Heron',
    'variant.prehistoricreborn.moganopterus.gannet': 'Gannet',
    'variant.prehistoricreborn.moganopterus.ashfall': 'Ashfall',
    'jade.prehistoricreborn.moganopterus.colours': 'Colours: %s',
    'jade.prehistoricreborn.moganopterus.gaping': 'Gaping: keep off its nest',
    'jade.prehistoricreborn.moganopterus.skimming': 'Skim-fishing',
    'jade.prehistoricreborn.moganopterus.fishing': 'Fishing in the shallows',
    'jade.prehistoricreborn.moganopterus.thermal': 'Riding a thermal',
    'jade.prehistoricreborn.moganopterus.soaring': 'Soaring',
    'jade.prehistoricreborn.moganopterus.flying': 'Flying',
    'jade.prehistoricreborn.moganopterus.diving': 'Diving',
    'subtitles.prehistoricreborn.moganopterus.ambient': 'Moganopterus croaks',
    'subtitles.prehistoricreborn.moganopterus.call': 'Moganopterus calls to its colony',
    'subtitles.prehistoricreborn.moganopterus.colony': 'Moganopterus colony chatters',
    'subtitles.prehistoricreborn.moganopterus.threat': 'Moganopterus gapes and hisses',
    'subtitles.prehistoricreborn.moganopterus.attack': 'Moganopterus snaps',
    'subtitles.prehistoricreborn.moganopterus.hurt': 'Moganopterus hurts',
    'subtitles.prehistoricreborn.moganopterus.death': 'Moganopterus dies',
    'subtitles.prehistoricreborn.moganopterus.chick': 'Moganopterus hatchling cheeps',
})

LANG.update({
    'entity.prehistoricreborn.proceratosaurus': 'Proceratosaurus',
    'item.prehistoricreborn.proceratosaurus_spawn_egg': 'Proceratosaurus Spawn Egg',
    'block.prehistoricreborn.proceratosaurus_egg': 'Proceratosaurus Egg',
    'variant.prehistoricreborn.proceratosaurus.cotswold': 'Cotswold',
    'variant.prehistoricreborn.proceratosaurus.oolite': 'Oolite',
    'variant.prehistoricreborn.proceratosaurus.fernbrake': 'Fernbrake',
    'variant.prehistoricreborn.proceratosaurus.firecrest': 'Firecrest',
    'jade.prehistoricreborn.proceratosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.proceratosaurus.group': 'Its group: %s together',
    'jade.prehistoricreborn.proceratosaurus.display': 'Crest display (flushed red)',
    'subtitles.prehistoricreborn.proceratosaurus.ambient': 'Proceratosaurus chirrups',
    'subtitles.prehistoricreborn.proceratosaurus.roar': 'Proceratosaurus shrieks',
    'subtitles.prehistoricreborn.proceratosaurus.call': 'Proceratosaurus calls',
    'subtitles.prehistoricreborn.proceratosaurus.threat': 'Proceratosaurus hisses',
    'subtitles.prehistoricreborn.proceratosaurus.attack': 'Proceratosaurus snaps',
    'subtitles.prehistoricreborn.proceratosaurus.hurt': 'Proceratosaurus squeals',
    'subtitles.prehistoricreborn.proceratosaurus.death': 'Proceratosaurus dies',
    'subtitles.prehistoricreborn.proceratosaurus.step': 'Light footsteps',
    'subtitles.prehistoricreborn.proceratosaurus.step_run': 'Running footsteps',
})


LANG.update({
    'entity.prehistoricreborn.carcharodontosaurus': 'Carcharodontosaurus',
    'item.prehistoricreborn.carcharodontosaurus_spawn_egg': 'Carcharodontosaurus Spawn Egg',
    'block.prehistoricreborn.carcharodontosaurus_egg': 'Carcharodontosaurus Egg',
    'variant.prehistoricreborn.carcharodontosaurus.kem_kem': 'Kem Kem',
    'variant.prehistoricreborn.carcharodontosaurus.sirocco': 'Sirocco',
    'variant.prehistoricreborn.carcharodontosaurus.tethys': 'Tethys',
    'variant.prehistoricreborn.carcharodontosaurus.bloodrage': 'Bloodrage',
    'jade.prehistoricreborn.carcharodontosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.carcharodontosaurus.bloodrage': 'Bloodrage: %s / %s',
    'jade.prehistoricreborn.carcharodontosaurus.frenzy': 'Killing frenzy!',
    'jade.prehistoricreborn.carcharodontosaurus.following': 'On a blood trail',
    'subtitles.prehistoricreborn.carcharodontosaurus.roar': 'Carcharodontosaurus roars',
    'subtitles.prehistoricreborn.carcharodontosaurus.warcry': 'Carcharodontosaurus bellows a war cry',
    'subtitles.prehistoricreborn.carcharodontosaurus.ambient': 'Carcharodontosaurus rumbles',
    'subtitles.prehistoricreborn.carcharodontosaurus.growl': 'Carcharodontosaurus growls',
    'subtitles.prehistoricreborn.carcharodontosaurus.threat': 'Carcharodontosaurus hisses',
    'subtitles.prehistoricreborn.carcharodontosaurus.attack': 'Carcharodontosaurus snaps',
    'subtitles.prehistoricreborn.carcharodontosaurus.hurt': 'Carcharodontosaurus bellows in pain',
    'subtitles.prehistoricreborn.carcharodontosaurus.death': 'Carcharodontosaurus dies',
    'subtitles.prehistoricreborn.carcharodontosaurus.chirp': 'Baby Carcharodontosaurus squeaks',
    'subtitles.prehistoricreborn.carcharodontosaurus.step': 'Heavy footsteps',
})


LANG.update({
    'entity.prehistoricreborn.achillobator': 'Achillobator',
    'item.prehistoricreborn.achillobator_spawn_egg': 'Achillobator Spawn Egg',
    'block.prehistoricreborn.achillobator_egg': 'Achillobator Egg',
    'variant.prehistoricreborn.achillobator.rebirth': 'Rebirth',
    'variant.prehistoricreborn.achillobator.gobi': 'Gobi',
    'variant.prehistoricreborn.achillobator.eagle': 'Eagle',
    'variant.prehistoricreborn.achillobator.goshawk': 'Goshawk',
    'jade.prehistoricreborn.achillobator.colours': 'Colours: %s',
    'jade.prehistoricreborn.achillobator.leader': 'Pack leader',
    'jade.prehistoricreborn.achillobator.fighting': 'Dominance fight',
    'jade.prehistoricreborn.achillobator.display': 'Feather display',
    'subtitles.prehistoricreborn.achillobator.ambient': 'Achillobator chirrs',
    'subtitles.prehistoricreborn.achillobator.call': 'Achillobator barks to its pack',
    'subtitles.prehistoricreborn.achillobator.roar': 'Achillobator screeches',
    'subtitles.prehistoricreborn.achillobator.threat': 'Achillobator hisses',
    'subtitles.prehistoricreborn.achillobator.attack': 'Achillobator snaps',
    'subtitles.prehistoricreborn.achillobator.hurt': 'Achillobator hurts',
    'subtitles.prehistoricreborn.achillobator.death': 'Achillobator dies',
    'subtitles.prehistoricreborn.achillobator.fight': 'Achillobators fight',
    'subtitles.prehistoricreborn.achillobator.mate_call': 'Achillobator mate call',
    'subtitles.prehistoricreborn.achillobator.breath': 'Achillobator breathes',
    'subtitles.prehistoricreborn.achillobator.chirp': 'Baby Achillobator chirps',
    'subtitles.prehistoricreborn.achillobator.step': 'Footsteps',
    'subtitles.prehistoricreborn.achillobator.step_run': 'Footsteps run',
})

def formula_lines():
    """Every formula, grouped by stage in HybridFormulas' order (the order they can be made in)."""
    src = open(os.path.join(ROOT, 'versions/1.21.1/common/src/main/java/com/prehistoricreborn/genetics/HybridFormulas.java')).read()
    tiers = re.findall(r'add\("([a-z_]+)", Tier\.([A-Z_0-9]+),', src)
    out = []
    for tier, title in (('STAGE_1', 'Stage 1 - Minecraft animals only:'), ('STAGE_2', 'Stage 2 - adds an animal you hatched:'),
                        ('HYBRID', 'Hybrids - lab animals mixed:')):
        ids = [d for d, t in tiers if t == tier]
        out.append(title + '\n' + '\n'.join(f'- {DINOS[d][0]} = {DINOS[d][1]}' for d in ids))
    return '\n\n'.join(out)


# the handbook (client/HandbookScreen lists the chapters in this order)
HANDBOOK = {
    'welcome': ('Welcome',
                "This book tells you how to bring dinosaurs back, how to keep them, and how to survive the wild ones.\n\n"
                "Click a chapter on the contents page; turn pages with the arrows, the mouse wheel or the arrow keys. "
                "Click a page number (or press Backspace) to come back to the contents.\n\n"
                "Lost it? Craft another: Book + Egg + Bone."),
    'dna': ('Getting DNA',
            "1. Craft Empty Test Tubes (glass) and a DNA Extraction Syringe.\n\n"
            "2. Use the syringe on a living creature with a test tube in your inventory: a Blood Sample.\n\n"
            "3. DNA Extractor: Blood Sample + empty Storage Disc = a DNA disc (50-99 %).\n\n"
            "4. Optional: DNA Sequencer, a Blood Sample + a disc of the same creature = a better disc. The Combinator "
            "(<-> button on the Hybridizer) adds two discs of one creature together.\n\n"
            "Better DNA makes a bigger, stronger, faster animal."),
    'making': ('Making a Dinosaur',
               "1. DNA Hybridizer: put in the discs of a formula (see Formulas): the dinosaur's DNA disc.\n\n"
               "2. DNA Synthesizer: the dinosaur's disc + Empty Test Tube + DNA Nucleotides = DNA (the disc is kept). It only "
               "takes dinosaur DNA: mix animal discs in the Hybridizer first.\n\n"
               "3. Embryonic Machine: DNA + Petri Dish + Empty Syringe = Embryo Syringe.\n\n"
               "4. Embryo Calcification Machine: Embryo Syringe + Egg = the dinosaur's egg.\n\n"
               "5. Incubator: eggs on Peat Moss. Drag each egg's slider: warm hatches a male, cool a female.\n\n"
               "6. Use the Hatched Egg on the ground to let the baby out. Careful: every hatchling is wild, lab-grown "
               "or not, and the hunters will attack you. Hatch them inside a strong pen."),
    'formulas': ('Formulas',
                 "Mix these discs in the Hybridizer. Minecraft animals first; later formulas need a dinosaur you hatched.\n\n"
                 "{formulas}"),   # filled in by lang(), once every animal's DINOS entry is in
    'taming': ('Taming',
               "- Twelve small animals can be pets: the Oviraptor, the Compsognathus, the Segisaurus, the Microraptor, the "
               "Troodon, the Protoceratops, the Microceratus, the Hypsilophodon, the Othnielia, the Leaellynasaura, the "
               "Dodo (a bird) and the Leptictidium (a mammal). Hand-feed a "
               "wild one its favourite food (Jade shows what it likes): each bite may win it over - hearts when it works, "
               "smoke when it doesn't; a hatchling twice as easily. Oviraptor: eggs (about 1 in 3). Compsognathus: raw "
               "chicken or rabbit (1 in 3), other raw meat and fish less often. Segisaurus: raw rabbit or chicken (1 in 3), "
               "spider eyes and other meat less often. Microraptor: raw cod or salmon (1 in 3), "
               "other small prey less often. Protoceratops: a dead bush, cactus or beetroot (1 in 3), grass, ferns, "
               "berries and wheat less often. Hypsilophodon: sweet berries or carrots (1 in 3), other plant food less "
               "often - it runs from you, so sneak up on it, or hold the food out (it stays to look). Othnielia: ferns or "
               "wheat seeds (1 in 3), other seeds, wheat and carrots less often. Leaellynasaura: ferns, sweet or glow "
               "berries (1 in 3), other plant food less often. Microceratus: sweet or glow berries (1 in 3), other plant food less often - "
               "sneak up on it, or the herd scatters. Troodon: raw rabbit, chicken or cod (1 in 4 - likelier with every "
               "meal from the same hand), other meat, fish and eggs less often; feed it at dusk, before it sleeps. Dodo "
               "(easily): a melon slice (1 in 2), apples and berries 1 in 4, seeds and roots less often. Leptictidium: "
               "spider eyes (1 in 3), raw rabbit, chicken or fish, then berries, less often.\n\n"
               "- A pet: right-click it to make it sit or stand up; sneak and right-click to let it wander about where "
               "it is (or follow you again). It defends you, never hurts you, heals when you feed it, and two pets of "
               "yours fed their favourite food breed - the chicks are yours too. Name tags and leads work.\n\n"
               "- A pet never sees you as a threat: it never warns you off, hisses at you, startles at your noise or "
               "runs from you - nor from your mount, your other pets, your team or what you throw. It greets you when "
               "you come back to it, and a brooding Oviraptor lets you take the eggs from its nest.\n\n"
               "- Each has its own use: an Oviraptor brings you eggs; a Compsognathus fetches dropped items, warns you "
               "of monsters coming for you (they glow), and a pack of them harasses whatever you fight; a Microraptor "
               "rides on your shoulder (sneak to put it down), slows your fall to a gentle glide and spots monsters "
               "hidden from you; a Protoceratops guards you (raptors back off from it), digs up finds where the ground "
               "is sand or gravel and digs out suspicious sand and gravel for you; a Hypsilophodon running at your side speeds you up, digs up roots for you and, shown a "
               "compass, leads you home; a Microceratus forages berries and mushrooms for you, warns you of danger from far "
               "off (which way, and a burst of speed) and runs rings round your attackers to draw them off you; a Troodon is "
               "a night watcher - in the dark near it you see with its eyes (Night Vision), and the monsters it spots in "
               "the dark round you glow - and its bite is venomous; a Segisaurus is a dune scout - it digs out suspicious sand, "
               "digs up finds in the desert and warns you of mobs you can't see; an Othnielia warns you of danger, rallies "
               "your giants and keeps watch while you sleep; a Leaellynasaura keeps you warm and spots monsters in the "
               "dark; a Dodo plants the seeds and saplings lying about near you, and they sprout at once (a tamed hen lays "
               "eggs); a Leptictidium sniffs out hidden dangers - infested stone, tripwires, TNT, sculk, spawners - and "
               "hunts the silverfish.\n\n"
               "- Velociraptor: partly. One that hatches near you imprints on you; the Raptor Clicker calls and "
               "commands it - but never turn your back on it (see Velociraptor).\n\n"
               "- Pteranodon: a flying mount. A hatchling bonds with the player who hatches it; a grown one is won "
               "over with fish fed by hand (it won't attack you while you hold one out). Put a saddle on a tamed adult "
               "to ride and fly it (see Pteranodon).\n\n"
               "- The big pterosaurs - the Quetzalcoatlus (raw meat), the Tropeognathus and the Moganopterus (fish): "
               "hand-feed a wild one again and again until it trusts you (a youngster takes one meal). A tamed one sits "
               "or follows, flies after you when you get far ahead and defends you; saddle an adult to ride and fly it "
               "with the Pteranodon's controls.\n\n"
               "- Ground mounts: the Woolly Mammoth, the Elasmotherium and the Paraceratherium. A calf bonds with the "
               "player it imprinted on, who tames it by hand-feeding it (apples for the Mammoth); a tamed adult takes a "
               "saddle and is ridden - the Mammoth and the Paraceratherium carry two (see each one).\n\n"
               "- Plant-eaters' calves and chicks (Gallimimus, Triceratops, Ankylosaurus, Stegosaurus, Styracosaurus, Sinoceratops, Pachycephalosaurus, Parasaurolophus, Brachiosaurus, Diplodocus, Mamenchisaurus, Apatosaurus, Camarasaurus, Nigersaurus, Dreadnoughtus, Therizinosaurus, Corythosaurus, Edmontosaurus, Lambeosaurus, Ankylodocus, Ornithomimus, Chilesaurus, Maiasaura, Mussaurus, Chasmosaurus, Vectipelta, Deinotherium, Arsinoitherium, Megatherium, Patagotitan, Kairuku): not tameable, but a calf imprints on the player who hatches or first "
               "feeds it - it follows them about, loves being petted, never warns them off when grown and defends them.\n\n"
               "- Every other dinosaur hatches wild, even one grown in your lab: a T. rex or an Indominus rex from your "
               "lab will hunt you like any other. Hatch them inside a strong pen and keep your distance."),
    'breeding': ('Breeding and Genes',
                 "Well-fed adults pair up and lay eggs in a nest (one male and one female).\n\n"
                 "- Male and female: every species but the six below. Most lay eggs in a nest; the Dunkleosteus (a fish) "
                 "lays its eggs on the bottom, under water; the Mosasaurus and the Livyatan (a whale) give birth to live "
                 "young in the water; the mammals - Smilodon, Hyaenodon, Woolly Mammoth, Elasmotherium, Paraceratherium, "
                 "Arsinoitherium, Deinotherium, Megatherium, Leptictidium and Livyatan - have no eggs: the lab grows each "
                 "one in an embryo pod, an artificial womb that hatches like an egg, and a breeding pair leaves a pod.\n\n"
                 "- Can change sex when a group has no partner: Dilophosaurus, Velociraptor, Indominus rex, Indoraptor.\n\n"
                 "- No sex: Scorpios rex and Distortus rex lay an egg alone now and then.\n\n"
                 "Babies take after their parents: size, strength, health and speed somewhere between theirs, sometimes "
                 "different. Eggs placed on the ground hatch by themselves; nest eggs can go in the Incubator too."),
    'survival': ('Staying Alive',
                 "- They hunt what they see: break line of sight and move away quietly.\n\n"
                 "- Every wild meat-eater attacks you on sight - the T. rex and the other big hunters, the raptors, the "
                 "Smilodon, the Dimetrodon (after a moment's sail display), the fliers, the swimmers in their water. The "
                 "little ones (Compsognathus, Microraptor, Dimorphodon) only in threes or more - or once you are hurt "
                 "(half your health) or asleep. Plant-eaters only defend themselves; tamed animals never turn on you.\n\n"
                 "- Watch your back: a hunter you have NOT seen sneaks up - crouched, silent, working round behind you - "
                 "and springs from close range. One you HAVE seen (or that you hit, or that roared at you) gives up the "
                 "sneaking and comes at a full run. It forgets that you saw it after about 30 seconds out of your sight - "
                 "then it may stalk you again. Prey animals keep grazing until they see or hear the hunter, then bolt.\n\n"
                 "- Loud noises (TNT, creepers, fights) draw the hunters in from far away.\n\n"
                 "- Prey is the other way round: it never comes to look at a noise. The small and mid-sized plant-eaters "
                 "(Gallimimus, Hypsilophodon, the duck-bills, Protoceratops, Microceratus) and wild Oviraptors and "
                 "Compsognathus run from it - your footsteps close by, a door, a bell, a block broken, an arrow landing, "
                 "a blast - with their herd, then stop at a safe distance and watch until all is quiet. The big "
                 "plant-eaters turn to face it and gather their calves. To get close, sneak (it is silent) or hold out "
                 "their food. A pet by your side only glances round.\n\n"
                 "- A ditch won't stop a raptor: the small, light hunters (raptors, the Smilodon, the Compsognathus...) "
                 "leap gaps of up to 4 blocks and hop up 2-block ledges like foxes. A T. rex or a Giganotosaurus can't - it "
                 "steps over a 1-block trench and climbs a block and a half, so a 2-block wall or a wide ravine holds it. Big "
                 "ones crash straight through hedges, bushes and leaves when they are after you - but "
                 "never through logs, fences or walls, and a gap between trees too narrow for their body stops them.\n\n"
                 "- Milk cures Scorpios venom and washes Dilophosaurus venom from your eyes. A shield blocks the spit.\n\n"
                 "- Drop a torch or fire a firework to lure a Distortus rex away. A firework distracts a Giganotosaurus too.\n\n"
                 "- A Giganotosaurus or a Carcha bite keeps bleeding (Laceration): drink milk.\n\n"
                 "- Velociraptors hunt as a pack: when one comes straight at you, watch your sides. The pack splits up: one "
                 "drives you, others run wide to cut you off - the first from the side you are NOT looking at - and they "
                 "all go in at once. One that charges and veers off is a feint: look the other way.\n\n"
                 "- They are no fools in a chase: a hunter runs to where you are going, not where you are, so running in "
                 "a straight line only helps if you are faster. Dodging round a tree trunk works once - then it comes "
                 "round the other way. A shield only covers your front: they work round to your side. Out of sight it "
                 "keeps on the way you were running, then searches the cover there; stay hidden and it gives up with a "
                 "roar.\n\n"
                 "- Don't run into a dead end (a pen, a corner, a cliff edge): hunters drive you toward one. Open ground "
                 "with room to turn is safer.\n\n"
                 "- Climbing out of reach (a pillar, a tree) doesn't send it away at once: it hides nearby, out of your "
                 "sight, and waits for you to come down. Swimming away? Every land animal swims after you now - slowly - "
                 "and a slow swimmer may rather run along the bank to where you will come out.\n\n"
                 "- No house is safe from an Indoraptor or a Velociraptor: they open wooden doors. Use iron ones.\n\n"
                 "- Water is no escape from a hunter that swims: the Spinosaurus, the Baryonyx, the Suchomimus and the "
                 "Ceratosaurus are as quick in a river as on land, and a T. rex, a Smilodon or a Dimetrodon swims "
                 "after you too. Fire doesn't stop a Baryonyx either - and never kill one of a pack: the others will "
                 "track you down.\n\n"
                 "- Where a Spinosaurus lives, stay back from deep water: a sail above the surface means it is waiting.\n\n"
                 "- A Gallimimus flock that bolts runs over whatever is in its way: get behind a log or a wall (it "
                 "leaps over), never stand in front of it.\n\n"
                 "- A Triceratops that turns to face you and paws the ground is warning you: back off (sneak) or it "
                 "charges. Never come between it and its calf.\n\n"
                 "- A Sinoceratops that warns you off calms down if you hold out its food (berries, wheat, ferns).\n\n"
                 "- Raptors keep away from a Protoceratops: one following you is a good guard against them.\n\n"
                 "- Don't punch a Styracosaurus in the face: its frill spikes hurt whatever strikes its head. A herd "
                 "standing in a ring has calves in the middle - keep well back.\n\n"
                 "- A Pachycephalosaurus that lowers its dome at you and paws the ground is warning you: back off. "
                 "Its ram throws you far and knocks you out of a boat or a minecart, and a shield is battered aside. "
                 "Don't taunt one (a blow, anything thrown at it, a bell, a goat horn or a note block) and then hide: "
                 "it holds a grudge, walks up to the door, gate or fence between you and rams it until it breaks - a "
                 "glass pane takes one ram, a fence or gate two, a wooden door three, a wall four, an iron door six. "
                 "Only stone walls stop it.\n\n"
                 "- Don't stand behind or beside an angry Ankylosaurus: the tail club swings at your legs and breaks "
                 "bones (Broken Bone: you limp). Arrows glance off its armour - hit it from below, where it isn't armoured.\n\n"
                 "- Never walk up behind a Stegosaurus or startle it: the spiked tail swings first. And leave its calves "
                 "alone - a calf's cry brings the whole herd.\n\n"
                 "- A Therizinosaurus barely sees: it tracks what moves and what it hears. If it comes for you, FREEZE - "
                 "stand still, make no sound - and it loses you, even with its beak inches away. Never let it get its "
                 "claws on you: they cut deep (drink milk for the bleeding) and rip a raised shield aside.\n\n"
                 "- A Brachiosaurus is gentle, but don't stand in front of an angry one: it rears up and comes down on "
                 "you. Behind it, mind the tail. And don't stand under its feet.\n\n"
                 "- Never stand behind an angry Diplodocus - not even far behind: its tail is 13 blocks long and the lash "
                 "at its end cracks like a gunshot (double damage, and you reel). Stay in front of it, out of reach of the "
                 "thumb claws when it rears.\n\n"
                 "- Don't race a horse, a boat or a minecart through a Mamenchisaurus herd, and never ride under one: the "
                 "herd stampedes (The Lost World's roundup). Behind an angry one, keep clear of the club on the end of its "
                 "tail - it breaks bones.\n\n"
                 "- Keep out of an Apatosaurus' tail sweep: the whip cracks like a gunshot, throws you back and leaves "
                 "your head spinning. If the herd bolts from a fire or a blast, get out of its way - it tramples what it "
                 "meets.\n\n"
                 "- Don't stand in front of an angry Camarasaurus: it rears up and comes down on you with its whole "
                 "weight - broken bones. Don't block a migrating herd's column, either.\n\n"
                 "- A Nigersaurus herd is no threat - unless you hurt one of them: the adults swing their tails and shove "
                 "with their broad heads. Don't lie down in the grass in front of one that is mowing.\n\n"
                 "- Don't pick a fight with a Dreadnoughtus: arrows glance off its osteoderms, no blow does it much harm, "
                 "and its tail swipe sends you flying. Don't stand in the way of one walking through a forest either - "
                 "it doesn't go round the trees.\n\n"
                 "- A charging Carnotaurus can't turn: step aside at the last moment. At night carry a torch and look "
                 "around: a hidden one's skin flickers in the light and it slinks off.\n\n"
                 "- Don't camp by a fire at night where Allosaurus live. If one comes, hit it hard - a bolt in the "
                 "face, or a real beating - and it gives up.\n\n"
                 "- By a river where a Ceratosaurus lives, watch the water: a horn and two eyes at the surface mean "
                 "it is waiting for you to come to the bank. Lava (or a Spinosaurus nearby) keeps it away.\n\n"
                 "- A Dimetrodon turned side-on to you with its sail up and its jaws open is about to attack: get away. "
                 "Lying flat on a river bank or in a dark cave it is waiting for something to come close. Meet it at "
                 "dawn, or in the cold, and it is slow; in the afternoon sun it is quick.\n\n"
                 "- Where a Herrerasaurus lives, don't walk past thick undergrowth at night: it waits in cover and "
                 "pounces. Caught in its jaws, hit it hard to break free.\n\n"
                 "- Where a Smilodon pride lives, watch the tall grass (and the snow, against a pale coat): it waits "
                 "flat in cover and pounces. Pinned under one, hit it hard - fast - before the sabres go in.\n\n"
                 "- A Suchomimus standing still in the shallows is watching the bank: don't go down to the water near "
                 "it. Its snap reaches several blocks and drags you in - hit it to make it let go, and get away from "
                 "the water. Its thumb claws leave you bleeding (drink milk).\n\n"
                 "- Compys trailing you are waiting for you to weaken: keep your health up, don't sleep near them, and "
                 "never feed one with the pack watching.\n\n"
                 "- A Pteranodon, a Quetzalcoatlus or a Mutadon that stoops on you out in the open can snatch you up, "
                 "carry you high and drop you. The fall never kills you (it leaves you half a heart at worst) - but it "
                 "hurts. Hit it, or press sneak again and again, to struggle free while you are still low; and stay "
                 "under trees or a roof where they hunt: they only take what they can reach from the open sky.\n\n"
                 "- Don't fly where a Quetzalcoatlus lives: an elytra glider or a Pteranodon rider in its sky is chased "
                 "down and rammed - the elytra stops (and is torn), a rider is thrown off - so fly low over water or "
                 "land, and keep your feather falling boots on. On the ground it stalks you like a stork.\n\n"
                 "- Keep away from Dimorphodon eggs and chicks: one screech is your warning, then the whole flock comes "
                 "for you. Fight them under cover or with your back to a wall, knock them out of the air with arrows or "
                 "snowballs, or let a big animal step in - they back off from it.\n\n"
                 "- Where a Mosasaurus lives, keep back from the edge of deep water and off docks: it leaps out at whatever "
                 "is above the surface, and lunges up onto the bank at prey by the water. A boat won't save you - it rams "
                 "it from below, then takes the swimmers. Caught in its jaws, hit it hard to break free (a few hits do "
                 "it), then get onto dry land, well back from the edge.\n\n"
                 "- Never meet a Dunkleosteus head-on: its bony shield shrugs off blows and arrows, and its bite goes "
                 "through armour and shields. Strike it from behind, at the soft tail - or get out of the water.\n\n"
                 "- No house is safe from a Pachycephalosaurus you have taunted either (see above): build with stone."),
    'foodchain': ('The Food Chain',
                  "Every animal in the world has its place, Minecraft's own included.\n\n"
                  "- Hunted by size: hungry predators take vanilla animals their size allows. A Compsognathus or a "
                  "Microraptor: silverfish, endermites, chicks, tadpoles and fish. A Velociraptor or a Dilophosaurus: "
                  "chickens, rabbits, foxes, cats, pigs, sheep, goats, wolves, turtles. A Herrerasaurus, a Smilodon or a "
                  "Dimetrodon: cows too. The big hunters (Ceratosaurus, Carnotaurus, Majungasaurus, Allosaurus, Baryonyx, Suchomimus, "
                  "Spinosaurus, Carcha, T. rex, Giganotosaurus, Postosuchus, Deinosuchus): horses, llamas, camels, pandas, polar bears, sniffers, hoglins. "
                  "The fishers take fish and squid at the water's edge. Calves, foals and piglets are small prey for anyone "
                  "big enough.\n\n"
                  "- Fought, never eaten: zombies, skeletons, spiders, illagers, witches, slimes, blazes... A predator "
                  "takes on a monster that comes close or goes for it, its young or its owner - if it is big enough: a "
                  "raptor fights a zombie, a Compsognathus only a silverfish. Only the big ones take on an iron golem, a "
                  "ravager or a hoglin. Plant-eaters: the big ones stand and fight monsters that come at the herd, the "
                  "small ones and the calves run.\n\n"
                  "- Left alone: creepers (everyone runs from a fizzing one), endermen and piglins unless they attack, "
                  "allays, snow golems. Wild animals never pick a fight with the warden, the wither or the dragon - they "
                  "run. The lab hybrids (Indominus, Indoraptor, Scorpios, Distortus, V-Rex, Mutadon, Spinoraptor, Raphus rex) attack everything.\n\n"
                  "- The other way round: cows, sheep, pigs, horses, chickens, rabbits, goats, camels, fish and traders "
                  "run from a predator that could eat them, and villagers panic and flee. Wild wolves, foxes, cats and "
                  "ocelots hunt the smallest animals under half their size (Compsognathus, Microraptor, Microceratus, Dimorphodon, Leptictidium...) and "
                  "hatchlings (never yours) - and the grown-ups of a hatchling's kind come to its defence; polar bears take the "
                  "small plant-eaters too. Iron golems go for a predator attacking a villager. "
                  "Your tamed wolves defend you against dinosaurs, as against anything.\n\n"
                  "- Pets and tamed animals: a tamed dinosaur never attacks your other pets or villagers, and goes for a "
                  "monster that goes for you - if it is big enough to take it on.\n\n"
                  "- Carried off: a flier only ever lifts something smaller than itself. The Pteranodon: you, chickens, "
                  "pigs, sheep, goats, wolves, turtles, small dinosaurs. The Mutadon: a cow too. The Quetzalcoatlus: "
                  "cows and llamas. Monsters they are fighting (a zombie, a skeleton) are carried up and dropped - "
                  "never eaten. The Dimorphodon only takes chicks, kits, silverfish and the tiniest dinosaurs.\n\n"
                  "- Something to eat for everyone: the plant-eaters graze grass, ferns, flowers, crops, berries and "
                  "leaves - even the turf under a thin snow - so any grassy spot feeds them. The insect-eaters dig "
                  "their food out of the ground, and the fish-eaters take raw fish lying about too. A hunter's "
                  "hatchlings can't hunt: they come to feed at their parents' kill and eat the meat its prey drops. "
                  "Hunger never kills - a starving animal just stops healing."),
}
for d, (n, f, tame, line) in DINOS.items():
    HANDBOOK[d] = (n, f"{line}\n\nFormula: {f}.\n\n{tame}")
HANDBOOK['tyrannosaurus_rex'] = ('Tyrannosaurus rex',
    "The tyrant lizard king: it attacks players on sight, and T. rex team up to hunt.\n\n"
    "Formula: Dilophosaurus + Ravager + Chicken.\n\n"
    "- A swimmer: a river slows it down, but it doesn't stop it - it swims after you.\n\n"
    "- Rivals: a Giganotosaurus goes looking for one to fight, a Spinosaurus fights every T. rex it meets, and a "
    "Carnotaurus always takes it on.\n\n"
    "- Favourite prey: the Edmontosaurus and the other big plant-eaters; a hungry one snatches a Gallimimus from "
    "the flock.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")
HANDBOOK['velociraptor'] = ('Velociraptor',
    "A pack hunter: one barks, the others come; they flank (watch your sides), pounce with their sickle claws and "
    "open wooden doors. Four colour schemes: Slate, Fern, Dune and Ember.\n\n"
    "Formula: Chicken + Wolf + Fox.\n\n"
    "Raising one, as in the films:\n\n"
    "- Be within 8 blocks when it hatches (or let it out of a Hatched Egg yourself): it imprints on you.\n\n"
    "- Raptor Clicker (iron, a nugget, a stone button): click and your raptors come to you and calm down. "
    "Sneak and click at a creature: they go after it.\n\n"
    "- They go for whatever hurts you and whatever you attack.\n\n"
    "- They are never truly tame: turn your back on one close by for a few seconds and it may attack you. Face it "
    "and click to calm it.")

HANDBOOK['spinoraptor'] = ('Spinoraptor',
    "Dr. Henry Wu's hybrid of the Spinosaurus and the Velociraptor (Jurassic World Evolution: Secrets of Dr. Wu; back in "
    "Evolution 2's Secret Species Pack): \"the cunning and ferociousness of its parent species\". A Velociraptor built "
    "heavier, with a Spinosaurus head and neck and a low sail - about 7 blocks long and 2.5 tall. Four colour schemes: "
    "Evolution (slate grey, an orange band, a rust sail), Arid, Lux (Evolution 2's bioluminescent skin: its band, sail "
    "spots and brow dots glow in the dark) and Marsh; a hatchling takes a parent's.\n\n"
    "Formula: Spinosaurus + Velociraptor (a hybrid: hatch both first).\n\n"
    "- A lab-made killer: it attacks everything it sees - you, villagers, animals, other dinosaurs - except its own kind "
    "and, mostly, the Velociraptor (in Evolution 2 it likes them).\n\n"
    "- A pack hunter: one barks, the others within 48 blocks bark back and come; they share what they see and flank "
    "you. It pounces from up to 9 blocks, pins you under its weight and its sickle claws leave a bleeding wound (milk "
    "stops it); its big hooked thumb claw drags you in.\n\n"
    "- The sail display: before it goes for a player or a big animal it turns side-on, raises its sail and flushes it "
    "red (the Lux skin: cyan) - the attack comes next.\n\n"
    "- The Spinosaurus in it: it swims well, wades in and snaps fish out of rivers and lakes (feed it raw fish), and "
    "bursts out of the water at prey on the bank. Water won't save you.\n\n"
    "- A toughened hide (the first one, on Isla Tacano, could not be subdued): nothing slows, weakens, poisons, blinds "
    "or drugs it - not even Dilophosaurus or Scorpios venom - and arrows do less.\n\n"
    "- A social animal (Evolution: it needs a group of 2-4): with its kind close by it is content and heals faster. "
    "Kept alone for a few minutes it grows agitated: it calls, paces and roams to find its kind - and breaks through "
    "fences, gates and glass to get out. Keep two or more, behind stone.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['achillobator'] = ('Achillobator',
    "Achillobator giganticus, the giant raptor of the Late Cretaceous Gobi (Mongolia's Bayan Shireh Formation, about 95 "
    "million years ago): 5-6 metres long and twice the length of a Velociraptor, unusually heavy-set for a raptor - a "
    "deep, robust skull, massive thighs, built for power rather than long chases. Feathered, like its relatives. In Path "
    "of Titans it is the biggest raptor, leading the smaller ones. About 5.5 blocks long. Four colour schemes: Rebirth "
    "(Jurassic World: Rebirth's rust orange with a black mantle and tangerine tail plumes), Gobi, Eagle and Goshawk; a "
    "hatchling takes a parent's.\n\n"
    "Formula: Velociraptor + Polar Bear + Parrot (hatch a Velociraptor first).\n\n"
    "- A wild carnivore: it attacks you on sight, and hunts animals and smaller dinosaurs when hungry. It leaves "
    "Velociraptors alone unless one goes for it.\n\n"
    "- A pack hunter: one barks, the others within 48 blocks bark back and come, and they flank you. As the raptors' "
    "leader its bark brings the Velociraptors close by into the hunt too.\n\n"
    "- The heavy pounce: from 4 to 10 blocks it leaps, sickle claws first; its weight knocks down and pins prey up to "
    "twice its size. Close in it hops and kicks with both sickle claws. Both leave a bleeding wound (milk stops it).\n\n"
    "- An ambusher, not a runner: it stalks close and pounces rather than running you down.\n\n"
    "- The display: before it goes for you (or something bigger than itself) it spreads its feathered arms and tail and "
    "hisses. One ready to breed displays the same way with its far-carrying mate call - and others ready to breed come.\n\n"
    "- Dominance fights: now and then two adults square off - hisses, claw swipes and shoves, no real wounds. The loser "
    "submits; the winner leads the pack, and the others keep near it.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['utahraptor'] = ('Utahraptor',
    "Utahraptor ostrommaysi, the biggest raptor of all, from the Early Cretaceous of Utah (the Cedar Mountain Formation, "
    "about 130 million years ago): 6-7 metres long and up to half a tonne, with a sickle claw on each foot as long as your "
    "forearm. A block of sandstone from Utah - the \"megablock\" - holds a whole family of them, adults, youngsters and "
    "hatchlings, mired in quicksand with the plant-eater they came for. In the survival games it is THE raptor you tame "
    "and ride. About 7 blocks long. Five colour schemes: Cedar, Moab, Prikosis, Ostrom and Snowfield (a pale winter coat, "
    "mostly in the cold); a hatchling takes a parent's.\n\n"
    "Formula: Velociraptor + Horse + Wolf (hatch a Velociraptor first).\n\n"
    "- A wild carnivore: it attacks you on sight, and hunts animals and smaller dinosaurs when hungry.\n\n"
    "- A family pack: one barks, the others within 48 blocks bark back and come - the half-grown young too.\n\n"
    "- The PIN: from 4 to 10 blocks it leaps, sickle claws first. Anything no bigger than itself is pinned under its feet "
    "for a few seconds while it tears at it, its feathered arms beating for balance (that is how scientists think raptors "
    "held their prey). Pinned, hit it twice to break free. Bigger prey it knocks down. Close in it hops and kicks with both "
    "sickle claws. Every strike of the claws leaves a bleeding wound (milk stops it).\n\n"
    "- The trap: wild ones are drawn from 64 blocks to an animal that is stuck - in cobwebs or powder snow, on honey, "
    "slowed to a crawl - and the whole family gathers on it. Stuck yourself? Expect company.\n\n"
    "- The display: before it goes for you it raises its crest, spreads its feathered arms and tail and hisses; ready to "
    "breed it does the same with its mate call. Now and then two adults hold a ritual dominance fight; the winner leads.\n\n"
    "- Taming: be close when an egg hatches and the chick IMPRINTS on you. Hand-feed it raw beef (six or so) and it bonds: "
    "it is yours. A tamed one follows you (sneak + right-click: stay / follow), goes for whatever hurts you and whatever "
    "you attack, and never attacks players, villagers or your other pets. Feed it meat to heal it; a chick fed grows "
    "faster.\n\n"
    "- Riding: put a saddle on a tamed adult and right-click to ride. It is quick and nimble, and sprints while its "
    "stamina lasts. The jump key makes it POUNCE at the creature you are looking at (and pin it if it is small enough) - "
    "or, with nothing there, leap ahead over a gap. Shears take the saddle off.")

HANDBOOK['baryonyx'] = ('Baryonyx',
    "The fish-eating spinosaurid: a long crocodile snout and a huge hooked thumb claw. Smaller than a T. rex, but at home "
    "in the water. Four colour schemes: Fallen Kingdom (the film's grey, flecked with turquoise), Riverine, Sandbar and "
    "Umber.\n\n"
    "Formula: Chicken + Salmon + Turtle.\n\n"
    "- Fishing: hungry, it wades into a river or lake, gaffs a fish out with its claw, holds it up in its jaws and "
    "swallows it. Feed it raw fish by hand. (A pufferfish makes it sick.)\n\n"
    "- It swims nearly as fast as it walks and holds its breath a long time: it hunts what swims, you included.\n\n"
    "- Its claw swipe reaches far and hooks you in.\n\n"
    "- Fire, lava and sparks barely hurt it and never scare it, and it sees well in the dark (Fallen Kingdom).\n\n"
    "- Hatchlings raised together are a pack for life: they call each other into a fight, and if one is killed the "
    "others track its killer down to avenge it (Camp Cretaceous).\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['giganotosaurus'] = ('Giganotosaurus',
    "The apex predator of Jurassic World Dominion and the biggest land carnivore here (about 18 blocks long). Four colour "
    "schemes: Dominion (the film's grey-green, with its battle scars), Patagonia, Ash and Umber.\n\n"
    "Formula: T. rex + Ravager + Polar Bear.\n\n"
    "- Not a mindless killer, but the most aggressive hunter: it attacks you on sight, and every big dinosaur - and any "
    "big creature that comes within 24 blocks of it - hungry or not. Small animals only when it is hungry.\n\n"
    "- Arch-rival of the T. rex: it goes looking for one and roars a challenge; the T. rex answers and they fight.\n\n"
    "- Its blade-like teeth slice: every bite leaves a bleeding wound (Laceration) that gets worse with each bite. "
    "Drink milk to stop it.\n\n"
    "- It slams into its rivals, and its stomp shakes the ground and knocks you off your feet.\n\n"
    "- It tracks by smell, from twice as far if you are bleeding or carry raw meat, and steals other predators' kills.\n\n"
    "- A firework (a flare) draws it away; a hard hit in the face makes it rear back.\n\n"
    "- Two of them fight for dominance, not to the death: the loser gives up.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['carcharodontosaurus'] = ('Carcharodonto- saurus',
    "Carcharodontosaurus saharicus (\"Carcha\" for short), the \"shark-toothed lizard\": the giant hunter of the Kem Kem in Cretaceous North "
    "Africa, about 16 blocks long - nearly a match for its cousin the Giganotosaurus - and the land-bound rival of the "
    "Spinosaurus. A very long, low skull with a rough ridge along the snout and teeth like steak knives, among the "
    "largest of any meat-eater (Planet Dinosaur, ARK, Jurassic World Evolution). Four colour schemes: Kem Kem, Sirocco, "
    "Tethys and Bloodrage.\n\n"
    "Formula: Allosaurus + Ravager + Wolf (hatch an Allosaurus first).\n\n"
    "- A natural hunter, not a mindless killer: it attacks you and villagers on sight, every big meat-eater, and "
    "animals when it is hungry.\n\n"
    "- The shredding bite: every bite leaves a bleeding wound (Laceration) that gets worse with each bite, and strips "
    "Regeneration - the wound won't close. Drink milk.\n\n"
    "- Bloodrage (ARK): every kill feeds its blood-lust - up to 20 stacks, each making its bite harder and its wounds "
    "heal faster; it ebbs away slowly. Each kill also throws it into a 10-second killing frenzy: faster, its eyes "
    "blazing, and nothing staggers, knocks back or slows it. Jade shows its Bloodrage: the more, the more dangerous.\n\n"
    "- The war cry: with 6+ stacks and its mate or young about, it spends them all on a roar that makes them faster "
    "and stronger.\n\n"
    "- Its tail sweeps whatever stands at its flanks or behind it off its feet.\n\n"
    "- On prey bigger than itself it bites, backs off and follows while it bleeds, then goes in for the kill. It "
    "follows a bleeding creature's blood trail from up to 48 blocks away, out of sight - rain washes it out.\n\n"
    "- Its eyes are made for movement: keep still and it is slow to pick you out; run and it sees you at once.\n\n"
    "- It roars a challenge at a Spinosaurus, a Giganotosaurus or a T. rex before it fights, and hungry it comes to "
    "take another hunter's kill. Fights with its own kind (or a Giganotosaurus) end when the loser backs down.\n\n"
    "- A bonded pair hunt together and share what they see.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['segisaurus'] = ('Segisaurus',
    "Segisaurus halli - \"Tsegi lizard\" - a goose-sized coelophysoid of the Early Jurassic of Arizona, about 190 million "
    "years old: about a metre long, 4-7 kg, light and fast on long, powerful legs, with long arms and hollow bones. Max "
    "Littlesalt found its skeleton in Tsegi Canyon in 1933, crouched like a sitting hen in the sandstone of an ancient "
    "dune sea (the Navajo Sandstone); its \"clavicles\" turned out to be a furcula - a wishbone, like a bird's. InGen "
    "worked on its genome for Jurassic Park, and it ran through The Lost World on the Game Gear and Jurassic World "
    "Evolution 2. Four colour schemes: Navajo, Tsegi Canyon, Game Gear (blue with a yellow belly, scaly) and Ghost Dune.\n\n"
    "Formula: Dilophosaurus + Rabbit + Camel.\n\n"
    "Wild:\n\n"
    "- A desert sprinter: quick and nimble, it jinks and leaps; small flocks keep together. A big predator close by "
    "sends the flock off with an alarm call.\n\n"
    "- It hunts small things: rabbits, chicks, frogs, tadpoles, silverfish and endermites, taken with a little leap. "
    "Hungry, it snaps up insects or scratches beetles out of the sand.\n\n"
    "- With you: a lone one keeps its distance and runs if you rush it; a flock - or a lone one when you are badly "
    "hurt or asleep - dares to attack.\n\n"
    "- The midday heat: in a desert, badlands or savanna it gets out of the noon sun - into the shade of an overhang "
    "or a tree - or scrapes a hollow in the sand and hunkers down in it until the heat passes. Out in the sun it "
    "pants, its throat fluttering.\n\n"
    "- The sand bath: on sand, gravel or dry dirt it rolls and flicks sand through its coat, then shakes it off - it "
    "clears whatever ails it (poison, slowness...) and soothes a scratch.\n\n"
    "As a pet (tame it with raw rabbit or chicken) - the Dune Scout:\n\n"
    "- It sniffs out suspicious sand and gravel near you and excavates it with its claws: the find pops out as if "
    "brushed.\n\n"
    "- On desert sand it now and then digs up a find - bones, string, rabbit hide, flint, nuggets, now and then a "
    "pottery sherd - and brings it to you.\n\n"
    "- Its ears: a monster coming for you that you can't see - over a dune, round a corner - gets an alarm call and a "
    "warning on your screen saying which way and how far. A creeper also glows.\n\n"
    "- It defends you, sits, follows or wanders at your word, and two of yours fed raw rabbit breed.")

LANG.update({
    'entity.prehistoricreborn.maiasaura': 'Maiasaura',
    'item.prehistoricreborn.maiasaura_spawn_egg': 'Maiasaura Spawn Egg',
    'block.prehistoricreborn.maiasaura_egg': 'Maiasaura Eggs',
    'variant.prehistoricreborn.maiasaura.evolution': 'Evolution (Jurassic World Evolution)',
    'variant.prehistoricreborn.maiasaura.egg_mountain': 'Egg Mountain',
    'variant.prehistoricreborn.maiasaura.two_medicine': 'Two Medicine',
    'variant.prehistoricreborn.maiasaura.teton': 'Teton',
    'jade.prehistoricreborn.maiasaura.colours': 'Colours: %s',
    'jade.prehistoricreborn.maiasaura.nestling': 'Nestling (fed in the nest)',
    'jade.prehistoricreborn.maiasaura.guarding': "Guarding the colony's nests",
    'jade.prehistoricreborn.maiasaura.carrying': 'Carrying food to its young',
    'jade.prehistoricreborn.maiasaura.feeding': 'Feeding a nestling',
    'jade.prehistoricreborn.maiasaura.mobbing': 'Mobbing an egg thief',
    'jade.prehistoricreborn.maiasaura.migrating': 'Migrating with its herd',
    'subtitles.prehistoricreborn.maiasaura.ambient': 'Maiasaura grunts',
    'subtitles.prehistoricreborn.maiasaura.call': 'Maiasaura calls',
    'subtitles.prehistoricreborn.maiasaura.alarm': 'Maiasaura sounds the alarm',
    'subtitles.prehistoricreborn.maiasaura.threat': 'Maiasaura honks a threat',
    'subtitles.prehistoricreborn.maiasaura.attack': 'Maiasaura strikes',
    'subtitles.prehistoricreborn.maiasaura.hurt': 'Maiasaura hurts',
    'subtitles.prehistoricreborn.maiasaura.death': 'Maiasaura dies',
    'subtitles.prehistoricreborn.maiasaura.calf': 'Maiasaura calf squeaks',
    'subtitles.prehistoricreborn.maiasaura.beg': 'Maiasaura nestling begs',
    'subtitles.prehistoricreborn.maiasaura.feed': 'Maiasaura feeds its young',
    'subtitles.prehistoricreborn.maiasaura.step': 'Heavy footsteps',
})

HANDBOOK['maiasaura'] = ('Maiasaura',
    "The \"good mother lizard\" (Horner and Makela, 1979) of the Two Medicine Formation of Montana - about 10 blocks "
    "long, a heavily built duck-bill with a broad bill and a short, solid crest between the eyes. Its nesting "
    "grounds at Egg Mountain were the first proof that dinosaurs cared for their young. It walks and grazes on all "
    "fours and runs on two legs. Four colour schemes: Evolution (Jurassic World Evolution's brown, white-striped, "
    "white-headed animal), Egg Mountain, Two Medicine and Teton; a calf takes a parent's.\n\n"
    "Formula: Parasaurolophus + Chicken + Turtle (a Stage 2 formula: sequence a Parasaurolophus first).\n\n"
    "- Nesting colonies: a female lays her clutch a few blocks from the other Maiasaura nests nearby, about an "
    "adult's length apart, and builds the nest - a mound of earth under the eggs, heaped round with plants (moss). "
    "The rotting plants keep the eggs warm: eggs with moss or leaves beside them hatch faster. Two or three "
    "hatchlings come out of each clutch.\n\n"
    "- Nestlings: the hatchlings can't walk far yet and stay in the nest for the first few minutes, begging when an "
    "adult comes near. An orphan that gets really hungry finds food itself.\n\n"
    "- Fed in the nest: a grown one with nests to tend carries mouthfuls back from grazing and brings them to a "
    "begging nestling - head down, the food dropped in front of it. The nestling eats, heals and grows a little.\n\n"
    "- Standing guard: adults with eggs or nestlings stay by the colony, rear up on their hind legs to watch when "
    "something comes near and stand their ground instead of running: a hunter coming for the nests is fought.\n\n"
    "- The colony mobs egg thieves: an Oviraptor, a Troodon, a fox or a small hunter among the nests - or a player "
    "who breaks an egg or hurts a nestling - and the colony honks its threat call and every grown Maiasaura near goes "
    "for it.\n\n"
    "- Huge herds (bonebeds of thousands): with no nests to tend, a herd of three or more migrates a long way across "
    "country every few days. The alarm call and the stampede of the duck-bills; males shove each other with their "
    "crests in the breeding season.\n\n"
    "- A favourite prey of the big hunters. A calf imprints on whoever hatches it or first feeds it.\n\n"
    "Cannot be tamed: it is far too big.")

HANDBOOK['troodon'] = ('Troodon',
    "Troodon formosus (Stenonychosaurus) - \"wounding tooth\", for its many small, coarsely serrated teeth - a small "
    "feathered theropod of the Late Cretaceous of North America (Alberta, Montana, and the Arctic of Alaska): about 2.4 m "
    "long and 50 kg, on long, slender legs. For its size it had one of the largest brains of any dinosaur, and huge "
    "eyes that faced partly forward - depth vision, for hunting in low light. Toe II carried a big sickle claw, held up "
    "off the ground. Its clutches of paired eggs lie in dish-shaped nests, and the adults found on them were most "
    "likely the males. Jurassic Park: The Game made it a venomous night hunter with glowing eyes; Jurassic World "
    "Evolution gives it the Nocturnal trait. Four colour schemes: Evolution (the Jurassic World games' scaly grey with "
    "a rust-red belly) and three feathered - Dinosaur Park, Prince Creek (the Arctic snow coat) and Dusk.\n\n"
    "Formula: Velociraptor + Fox + Cave Spider.\n\n"
    "Wild:\n\n"
    "- A night animal: it sleeps through the day and hunts from dusk to dawn. Its eyes catch the light - a faint gleam "
    "by day, a bright eye-shine in the dark - and the dark hides little from them.\n\n"
    "- The venomous bite: each bite slows you more; the third in a row paralyses you for a moment and leaves you "
    "dizzy (then you are immune for a while). A wild one bites and backs off, circling out of reach while the venom "
    "works - then comes back in.\n\n"
    "- A pack hunter: it creeps up low in the dark, clicking softly to its pack. A pack takes on a healthy player; a "
    "lone one only a hurt or sleeping one. It hunts small prey - rabbits, chickens, frogs, silverfish.\n\n"
    "- Clever: hurt one and it - and its pack - remembers you: alone it won't take you on again and keeps well out of "
    "reach. Carry a torch or a lantern toward it in the dark and it shies away, hissing.\n\n"
    "- The brooding male: the male (or a lone female) sits on the clutch all day and for spells at night, hissing at "
    "whatever comes near - too near, and it bites. Brooded eggs hatch sooner; a pair of chicks hatches.\n\n"
    "- It runs from the big predators with an alarm shriek.\n\n"
    "As a pet (tame it with raw rabbit, chicken or cod - every meal from the same hand makes the next likelier to win "
    "it over):\n\n"
    "- The night watcher: in the dark near it you see with its eyes (Night Vision), and the monsters it spots in the "
    "dark round you are marked - a soft click and they glow.\n\n"
    "- It defends you with its venomous bite, sits, follows or wanders at your word, and two of yours fed their "
    "favourite food breed - the chicks are yours too.")

HANDBOOK['ornithomimus'] = ('Ornithomimus',
    "Ornithomimus edmontonicus - the \"bird mimic\" of the Late Cretaceous of Alberta and Colorado (named by Marsh in "
    "1890): about 3.8 m long and 170 kg, a smaller, lighter cousin of the Gallimimus, its hips 1.3 m up on very long "
    "legs - one of the fastest dinosaurs. A small, pointed, toothless beak, very big eyes, a long neck and long arms "
    "with long hands. Its fossils keep the feathers: a shaggy coat at every age, ostrich-like plumes on the tail, bare "
    "legs from mid-thigh down - and on the adults only, wing-like fans of long feathers on the forearms, most likely for "
    "display. Four colour schemes, all feathered: Alberta, Pied (like a cock ostrich), Dusk and Badlands.\n\n"
    "Formula: Gallimimus + Parrot + Fox.\n\n"
    "- Skittish flocks of up to 7. Its huge eyes see a hunter coming from further off than any other plant-eater, and "
    "the whole flock bolts and turns together, like the Gallimimus' - leaping logs and fences, bowling over what is in "
    "the way. Explosions, a predator's roar, fire and lava set it running too.\n\n"
    "- The swerving escape: faster still than the Gallimimus. Its flock wheels twice as often and harder, and with a "
    "hunter close behind each one jinks aside with a sideways hop.\n\n"
    "- The wing display: a male courts a female by spreading and fluttering his feathered arms and calling. The chicks "
    "have only down - no wings yet.\n\n"
    "- Cornered - run down with nowhere left to go - it flings its wings open at the hunter and kicks, hard, then bolts "
    "again. Otherwise it never picks a fight; hit it up close and it may kick before it runs.\n\n"
    "- An omnivore: it grazes and eats seeds like the Gallimimus, and hungry it runs down and pecks up chickens, "
    "rabbits, frogs, silverfish and endermites, snaps up dropped eggs, raids turtle nests and pecks the ripe berries "
    "off sweet-berry bushes. Feed it berries, seeds, eggs or raw chicken by hand.\n\n"
    "- Prey: every big hunter takes it when hungry.\n\n"
    "- Chicks imprint on whoever hatches or first feeds them and follow them about.\n\n"
    "Cannot be tamed.")

LANG.update({
    'entity.prehistoricreborn.chasmosaurus': 'Chasmosaurus',
    'item.prehistoricreborn.chasmosaurus_spawn_egg': 'Chasmosaurus Spawn Egg',
    'block.prehistoricreborn.chasmosaurus_egg': 'Chasmosaurus Egg',
    'variant.prehistoricreborn.chasmosaurus.evolution': 'Evolution (Jurassic World Evolution)',
    'variant.prehistoricreborn.chasmosaurus.belli': 'Belli',
    'variant.prehistoricreborn.chasmosaurus.russelli': 'Russelli',
    'variant.prehistoricreborn.chasmosaurus.red_deer': 'Red Deer',
    'jade.prehistoricreborn.chasmosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.chasmosaurus.horns_short': 'Short brow horns',
    'jade.prehistoricreborn.chasmosaurus.horns_medium': 'Medium brow horns',
    'jade.prehistoricreborn.chasmosaurus.horns_long': 'Long brow horns',
    'jade.prehistoricreborn.chasmosaurus.display': 'Displaying - frill flushed',
    'jade.prehistoricreborn.chasmosaurus.bluff': 'Bluff-charging!',
    'jade.prehistoricreborn.chasmosaurus.contest': 'In a frill contest with a rival',
    'jade.prehistoricreborn.chasmosaurus.locked': 'Locking horns with a rival',
    'jade.prehistoricreborn.chasmosaurus.courting': 'Courting - frill flushed',
    'jade.prehistoricreborn.chasmosaurus.ring': 'Guarding the calves in a ring',
    'jade.prehistoricreborn.chasmosaurus.ring_calf': 'Sheltering inside the ring',
    'jade.prehistoricreborn.chasmosaurus.mixed_herd': 'Living in a mixed herd',
    'subtitles.prehistoricreborn.chasmosaurus.ambient': 'Chasmosaurus grunts',
    'subtitles.prehistoricreborn.chasmosaurus.bellow': 'Chasmosaurus bellows',
    'subtitles.prehistoricreborn.chasmosaurus.threat': 'Chasmosaurus snorts a warning',
    'subtitles.prehistoricreborn.chasmosaurus.attack': 'Chasmosaurus strikes',
    'subtitles.prehistoricreborn.chasmosaurus.hurt': 'Chasmosaurus hurts',
    'subtitles.prehistoricreborn.chasmosaurus.death': 'Chasmosaurus dies',
    'subtitles.prehistoricreborn.chasmosaurus.calf': 'Chasmosaurus calf bleats',
    'subtitles.prehistoricreborn.chasmosaurus.mate': 'Chasmosaurus croons to its mate',
    'subtitles.prehistoricreborn.chasmosaurus.step': 'Heavy footsteps',
})

HANDBOOK['chasmosaurus'] = ('Chasmosaurus',
    "The \"opening lizard\" (Lambe, 1914) of the Late Cretaceous Dinosaur Park Formation of Alberta: a chasmosaurine "
    "ceratopsian 4.5-5 m long - about 7 blocks, a little smaller than a Styracosaurus - named for the two huge openings "
    "in its very long frill. A long, low head with a short nose horn and short brow horns (some have stubs, a few "
    "long horns: look at their brow horns), and a frill longer than the skull, broader at the back, sweeping low over "
    "the shoulders. In Jurassic World Evolution 1 and 2. Four colour schemes: Evolution (Jurassic World Evolution's "
    "reddish brown, the frill faded blue streaked red), Belli, Russelli and Red Deer; a calf takes a parent's.\n\n"
    "Formula: Triceratops + Sheep + Parrot (needs a hatched Triceratops's DNA).\n\n"
    "- Peaceful: it grazes and browses low - grass, ferns, flowers, bushes and leaves up to 2 blocks up. Big herds "
    "(the bonebeds), led by the oldest adult.\n\n"
    "- The frill is a billboard, not a shield: when it displays - warning you off, facing a hunter, courting, against "
    "a rival - the frill FLUSHES with colour and is tilted broadside and waved at whoever it is meant for.\n\n"
    "- It bluffs before it fights: its horns are short. A hunter that isn't starving is often bluffed off by the "
    "flushed frills (the bigger the displaying herd, the bigger the hunter). The first time it has to drive you off "
    "it makes a BLUFF CHARGE - a head-down rush that pulls up a few blocks short, the frill flashed in your face. Come "
    "back within a minute, or hit it, and the next charge is real.\n\n"
    "- Weak horns, a sharp beak: its gore does little, but up close it often bites with its shearing beak - a cut "
    "that bleeds.\n\n"
    "- Frill contests: rival males duel with their frills, side-on, flushed and waved; the smaller show backs down. "
    "Only an even match comes to locking horns. A male in love flushes and waves his frill at the female.\n\n"
    "- With calves about, the herd rings them against predators, facing outward; a lone adult joins a Triceratops, "
    "Styracosaurus or Sinoceratops herd and defends their calves. It turns to face a loud sound instead of running.\n\n"
    "- Calves imprint on whoever hatches or first feeds them.\n\n"
    "Cannot be tamed: it is too big.")

LANG.update({
    'entity.prehistoricreborn.mammoth': 'Woolly Mammoth',
    'item.prehistoricreborn.mammoth_spawn_egg': 'Woolly Mammoth Spawn Egg',
    'block.prehistoricreborn.mammoth_egg': 'Woolly Mammoth Embryo Pod',
    'variant.prehistoricreborn.mammoth.woolly': 'Woolly (classic chestnut)',
    'variant.prehistoricreborn.mammoth.manny': 'Manny (Ice Age)',
    'variant.prehistoricreborn.mammoth.ginger': 'Ginger (the frozen Siberian mammoths)',
    'variant.prehistoricreborn.mammoth.steppe': 'Steppe (pale winter coat)',
    'jade.prehistoricreborn.mammoth.coat': 'Coat: %s',
    'jade.prehistoricreborn.mammoth.bull': 'Bull',
    'jade.prehistoricreborn.mammoth.cow': 'Cow',
    'jade.prehistoricreborn.mammoth.tusks_small': 'Small, slender tusks',
    'jade.prehistoricreborn.mammoth.tusks_long': 'Long curved tusks',
    'jade.prehistoricreborn.mammoth.tusks_huge': 'Huge spiralling tusks',
    'jade.prehistoricreborn.mammoth.matriarch': 'The herd\'s matriarch',
    'jade.prehistoricreborn.mammoth.owner': 'Tamed by %s',
    'jade.prehistoricreborn.mammoth.friend': 'Imprinted on %s',
    'jade.prehistoricreborn.mammoth.saddled': 'Saddled',
    'jade.prehistoricreborn.mammoth.staying': 'Staying',
    'jade.prehistoricreborn.mammoth.carrying': 'Carrying something in its trunk',
    'jade.prehistoricreborn.mammoth.mourning': 'Mourning one of its herd',
    'jade.prehistoricreborn.mammoth.sweeping': 'Sweeping snow off the grass',
    'jade.prehistoricreborn.mammoth.hot': 'Suffering in the heat',
    'jade.prehistoricreborn.mammoth.ring': 'Guarding the calves in a ring',
    'jade.prehistoricreborn.mammoth.ring_calf': 'Sheltering inside the ring',
    'subtitles.prehistoricreborn.mammoth.ambient': 'Mammoth snorts',
    'subtitles.prehistoricreborn.mammoth.trumpet': 'Mammoth trumpets',
    'subtitles.prehistoricreborn.mammoth.threat': 'Mammoth trumpets a warning',
    'subtitles.prehistoricreborn.mammoth.alarm': 'Mammoth sounds the alarm',
    'subtitles.prehistoricreborn.mammoth.rumble': 'Mammoth rumbles',
    'subtitles.prehistoricreborn.mammoth.mate': 'Mammoth calls to its mate',
    'subtitles.prehistoricreborn.mammoth.mourn': 'Mammoth mourns',
    'subtitles.prehistoricreborn.mammoth.attack': 'Mammoth swings its tusks',
    'subtitles.prehistoricreborn.mammoth.hurt': 'Mammoth hurts',
    'subtitles.prehistoricreborn.mammoth.death': 'Mammoth dies',
    'subtitles.prehistoricreborn.mammoth.calf': 'Mammoth calf squeals',
    'subtitles.prehistoricreborn.mammoth.spray': 'Mammoth sprays from its trunk',
    'subtitles.prehistoricreborn.mammoth.step': 'Heavy footsteps',
    'message.prehistoricreborn.ride.tamed': '%s has bonded with you - it is yours! Put a saddle on it to ride it.',
    'message.prehistoricreborn.ride.bond': '%s trusts you more (%s / %s)',
    'message.prehistoricreborn.ride.not_friend': '%s only takes that from the one it imprinted on',
    'message.prehistoricreborn.ride.saddled': 'Saddled: right-click to ride, sneak + right-click to make it stay',
    'message.prehistoricreborn.ride.sit': '%s stays here',
    'message.prehistoricreborn.ride.follow': '%s follows you',
    'message.prehistoricreborn.ride.stamina': 'Stamina %s',
    'message.prehistoricreborn.ride.exhausted': 'It is out of breath - it can only walk now',
    'message.prehistoricreborn.ride.seat_taken': 'There is no room left on its back',
    'message.prehistoricreborn.ride.too_young': 'It is too young to carry a saddle',
})

HANDBOOK['mammoth'] = ('Woolly Mammoth',
    "Mammuthus primigenius, the woolly mammoth of the Pleistocene mammoth steppe - not a dinosaur but a MAMMAL, the "
    "elephant of the Ice Age (Siberia, Beringia, Europe; the frozen calves Lyuba and Yuka). A bull stands about 3.3 m "
    "at the shoulder hump (over 3 blocks) and weighs about 6 tonnes; a cow about 2.7 m. A high domed head, small hairy "
    "ears, a trunk whose tip has two 'fingers', long curved tusks that spiral out and back in (a bull's 2.5 m and more, "
    "a cow's short and slender), a fat hump over the shoulders, a short tail and a shaggy coat of long guard hairs over "
    "thick underwool. Ice Age's Manny, Walking with Beasts' Mammoth Journey, ARK, Far Cry Primal. Four coats: Woolly, "
    "Manny (Ice Age), Ginger (the red-orange of the frozen carcasses' fur) and Steppe (a pale winter coat).\n\n"
    "Formula: Sniffer + Polar Bear + Llama.\n\n"
    "- Born in the lab: a mammal lays no eggs, so the lab grows the calf in an EMBRYO POD that develops and hatches "
    "like an egg. The calf IMPRINTS on whoever is there when it climbs out - its friend.\n\n"
    "- Taming: only its friend can win it - hand-feed it APPLES (its favourite) until it bonds (a few, the count shows); "
    "then it is yours. It follows you; sneak + right-click to make it stay (it lies down) or follow again.\n\n"
    "- A MOUNT: a tamed adult takes a saddle; right-click to ride (shears take the saddle off). A second player can "
    "climb on behind you. It walks steadily and turns slowly; SPRINT to charge - much faster, and small mobs in its "
    "way are thrown aside - until its stamina runs out. The jump key: a tap TRUMPETS (small monsters nearby are cowed, "
    "weakened and slowed); hold it for the rearing STOMP that tramples what is in front. It steps up over 1.5 blocks, "
    "pushes through leaves and tramples snow aside and swims "
    "with you, keeping your head above water.\n\n"
    "- The tusks: the TUSK SWING sweeps everything in front aside; up close the STOMP tramples what is at its feet. "
    "Hungry in the snow, it SWEEPS the snow off the grass with its tusks to graze (the polished wear on real tusks).\n\n"
    "- The trunk: raised in an S to TRUMPET; a tamed one PICKS UP items lying near its owner and brings them over (not "
    "ones its owner dropped); near water or snow it SPRAYS itself, its rider and its owner to put out fire - and itself "
    "to cool off in the heat.\n\n"
    "- The coat: it never freezes and walks on powder snow; but in a hot biome (deserts, badlands, savannas, the "
    "Nether) it slows down and tires twice as fast.\n\n"
    "- The herd is MATRIARCHAL: the oldest cow leads; bulls roam alone and come to the herd to breed (and test each "
    "other in tusk-shoving contests). When hunters come, the adults form a RING round the calves, tusks outward. Herd "
    "members keep in touch with low CONTACT RUMBLES; a calf that strays squeals until an adult comes for it. When one "
    "of the herd dies, the others gather at the spot, touching it with their trunks and rumbling, before moving on.\n\n"
    "- It is peaceful, but a herd with calves warns off players who come too close (ears out, trunk up) and charges if "
    "they keep coming - never its friend or owner. It eats grass, hay, crops, berries, leaves and bushes.")

LANG.update({
    'entity.prehistoricreborn.elasmotherium': 'Elasmotherium',
    'item.prehistoricreborn.elasmotherium_spawn_egg': 'Elasmotherium Spawn Egg',
    'block.prehistoricreborn.elasmotherium_egg': 'Elasmotherium Embryo Pod',
    'variant.prehistoricreborn.elasmotherium.woolly': 'Woolly (dark brown)',
    'variant.prehistoricreborn.elasmotherium.grey_steppe': 'Grey Steppe',
    'variant.prehistoricreborn.elasmotherium.ginger': 'Ginger',
    'variant.prehistoricreborn.elasmotherium.frosted': 'Frosted',
    'jade.prehistoricreborn.elasmotherium.coat': 'Coat: %s',
    'jade.prehistoricreborn.elasmotherium.horn_long': "Long horn (a bull's)",
    'jade.prehistoricreborn.elasmotherium.horn_short': "Short horn (a cow's)",
    'jade.prehistoricreborn.elasmotherium.winding_up': 'Pawing: about to charge!',
    'jade.prehistoricreborn.elasmotherium.charging': 'CHARGING!',
    'jade.prehistoricreborn.elasmotherium.duel': 'In a horn duel with a rival bull',
    'jade.prehistoricreborn.elasmotherium.digging': 'Sweeping snow to graze',
    'jade.prehistoricreborn.elasmotherium.overheated': 'Overheating in its woolly coat',
    'jade.prehistoricreborn.elasmotherium.tamed': 'Tamed by %s',
    'jade.prehistoricreborn.elasmotherium.tamed_staying': 'Tamed by %s · Staying',
    'jade.prehistoricreborn.elasmotherium.trust': 'Trusts %s %s/%s',
    'jade.prehistoricreborn.elasmotherium.saddled': 'Saddled',
    'message.prehistoricreborn.elasmotherium.trust': '%s trusts you a little more (%s / %s)',
    'message.prehistoricreborn.elasmotherium.tamed': '%s is tamed! It follows you now (sneak + empty hand: stay / follow)',
    'message.prehistoricreborn.elasmotherium.stranger': '%s eats, but only the player it imprinted on can win its trust',
    'message.prehistoricreborn.elasmotherium.stay': '%s stays here',
    'message.prehistoricreborn.elasmotherium.follow': '%s follows you',
    'subtitles.prehistoricreborn.elasmotherium.ambient': 'Elasmotherium grunts',
    'subtitles.prehistoricreborn.elasmotherium.bellow': 'Elasmotherium bellows',
    'subtitles.prehistoricreborn.elasmotherium.threat': 'Elasmotherium snorts',
    'subtitles.prehistoricreborn.elasmotherium.charge': 'Elasmotherium charges',
    'subtitles.prehistoricreborn.elasmotherium.attack': 'Elasmotherium gores',
    'subtitles.prehistoricreborn.elasmotherium.hurt': 'Elasmotherium hurts',
    'subtitles.prehistoricreborn.elasmotherium.death': 'Elasmotherium dies',
    'subtitles.prehistoricreborn.elasmotherium.calf': 'Elasmotherium calf bleats',
    'subtitles.prehistoricreborn.elasmotherium.step': 'Heavy hoofbeats',
})

HANDBOOK['elasmotherium'] = ('Elasmotherium',
    "Elasmotherium sibiricum, the \"Siberian unicorn\" - not a dinosaur but a MAMMAL, a giant rhinoceros of the "
    "Pleistocene steppes of Eurasia, from the Black Sea to western Siberia, that lived until at least 39,000 years ago: "
    "about 4.5 m long and over 2 m at the shoulder (~3.5 t) - about 6 blocks long and nearly 3 tall - with a long, low "
    "head, a great dome on its forehead carrying ONE huge horn, a hump of neck muscle over the shoulders, long legs for "
    "a rhino and a shaggy woolly coat. In Prehistoric Park, which brought one back. Four coats: Woolly (dark brown), "
    "Grey Steppe, Ginger and Frosted; a calf takes a parent's.\n\n"
    "Formula: Goat + Horse + Polar Bear.\n\n"
    "- Born in the lab: a mammal lays no eggs, so the lab grows the calf in an EMBRYO POD that develops and hatches like "
    "an egg; a breeding pair leaves one the same way.\n\n"
    "- A grazer: it crops grass and low plants at the ground, its head carried low. In the snow it sweeps the snow "
    "aside with its head (pawing at it first) to get at the grass beneath. Small herds led by the oldest.\n\n"
    "- The horn CHARGE: it squares up - head down, pawing the ground twice, a snort - then thunders at you in a long, "
    "straight gallop. The faster it is going the harder the horn hits (a charge that has built up speed can throw "
    "you a long way) and the less it can turn: sidestep at the last moment and it thunders past and skids. Running "
    "into a wall it staggers; leaves, glass and ice in its way are smashed. Small creatures are tossed aside.\n\n"
    "- Bulls are territorial: come too close and a bull warns you off (the snort, the pawing) and charges if you keep "
    "coming. A bull's horn is far longer than a cow's. Rival bulls hold ritual HORN DUELS - squaring up, then horns "
    "crossed and fenced, shoving - until one backs off.\n\n"
    "- A cow with a calf at foot gives no warning: come near and she charges.\n\n"
    "- It gallops - fast for its size on open ground. Cold-adapted: it never freezes; but in a hot desert or "
    "savanna its coat makes it overheat - running and charging tire it twice as fast.\n\n"
    "- It turns to face a loud noise instead of running.\n\n"
    "Taming: a calf imprints on whoever hatches or first feeds it. Only that player can win its trust - hand-feed it "
    "(wheat, hay, apples, carrots...) a few times and it is TAMED: it follows you, stays when you sneak-click it with "
    "an empty hand, never warns or charges you and defends you.\n\n"
    "- A MOUNT: a tamed adult takes a saddle (right-click with it; shears take it off); right-click to ride - one "
    "seat. It walks briskly and turns quickly for its size; SPRINT to GALLOP - fast, and small mobs in the way are "
    "bowled aside - until its stamina runs out (twice as fast in the heat). The jump key is its HORN CHARGE: it snorts, "
    "then rushes where you look, gathering speed - it can hardly turn once it is going - and gores and throws the first "
    "big thing it meets (never you, your animals or a mount with a rider). A wall at full tilt stops it; it costs a "
    "fifth of its stamina. It steps up 1.5 blocks and swims with you.")

LANG.update({
    'entity.prehistoricreborn.arsinoitherium': 'Arsinoitherium',
    'item.prehistoricreborn.arsinoitherium_spawn_egg': 'Arsinoitherium Spawn Egg',
    'block.prehistoricreborn.arsinoitherium_egg': 'Arsinoitherium Embryo Pod',
    'variant.prehistoricreborn.arsinoitherium.fayum': 'Fayum',
    'variant.prehistoricreborn.arsinoitherium.mangrove': 'Mangrove',
    'variant.prehistoricreborn.arsinoitherium.saddle': 'Saddle',
    'variant.prehistoricreborn.arsinoitherium.red_clay': 'Red Clay',
    'jade.prehistoricreborn.arsinoitherium.colours': 'Colours: %s',
    'jade.prehistoricreborn.arsinoitherium.horns_big': 'Great horns (a big male)',
    'jade.prehistoricreborn.arsinoitherium.horns_male': 'Great horns (a male)',
    'jade.prehistoricreborn.arsinoitherium.horns_female': 'Smaller horns (a female)',
    'jade.prehistoricreborn.arsinoitherium.contest': 'In a horn contest with a rival',
    'jade.prehistoricreborn.arsinoitherium.clash': 'Clashing horns with a rival!',
    'jade.prehistoricreborn.arsinoitherium.bellow': 'Bellowing over its territory',
    'jade.prehistoricreborn.arsinoitherium.wading': 'Wading',
    'jade.prehistoricreborn.arsinoitherium.wallowing': 'Wallowing in the mud',
    'subtitles.prehistoricreborn.arsinoitherium.ambient': 'Arsinoitherium grunts',
    'subtitles.prehistoricreborn.arsinoitherium.bellow': 'Arsinoitherium bellows',
    'subtitles.prehistoricreborn.arsinoitherium.threat': 'Arsinoitherium snorts a warning',
    'subtitles.prehistoricreborn.arsinoitherium.attack': 'Arsinoitherium butts',
    'subtitles.prehistoricreborn.arsinoitherium.hurt': 'Arsinoitherium hurts',
    'subtitles.prehistoricreborn.arsinoitherium.death': 'Arsinoitherium dies',
    'subtitles.prehistoricreborn.arsinoitherium.calf': 'Arsinoitherium calf bleats',
    'subtitles.prehistoricreborn.arsinoitherium.mate': 'Arsinoitherium calls to its mate',
    'subtitles.prehistoricreborn.arsinoitherium.step': 'Heavy footsteps',
})

HANDBOOK['arsinoitherium'] = ('Arsinoitherium',
    "Arsinoitherium zitteli (Beadnell, 1902), the great two-horned embrithopod of the Late Eocene and Early Oligocene "
    "of the Fayum, Egypt (and Arabia; a bigger cousin in Ethiopia), 36-27 million years ago: a MAMMAL - a distant "
    "relative of the elephants, hyraxes and sea cows - about 1.75 m at the shoulder and 3 m long (some 2.5 blocks "
    "tall, 4.3 long: true scale), built like a heavy rhinoceros on pillar legs. A huge pair of horns joined at their "
    "roots over the nose sweeps up and forward; they were HOLLOW (the sinuses run up into them) and probably sheathed "
    "in keratin; a small pair of knobs sits behind them. Thick, hairless skin like an elephant's. It lived in the wet "
    "lowland forests, the coastal swamps and at the edges of the mangroves - the Eocene shores of Walking with Beasts' "
    "\"Whale Killer\" - and is in the BBC's \"Sea Monsters\" (2003), a \"gentle giant of Eocene mangrove swamps\". "
    "A mammal lays no eggs: the lab grows it in an embryo pod. Four colourings: Fayum, Mangrove, Saddle and Red Clay; "
    "a calf takes a parent's.\n\n"
    "Formula: Elasmotherium + Goat + Turtle (needs a hatched Elasmotherium's DNA).\n\n"
    "- A choosy browser: leaves, shoots and fruit up to 3 blocks up - mangrove leaves and propagules above all, then "
    "lily pads and the water plants. Small herds behind the oldest adult.\n\n"
    "- The horn butt and the SHOVE: its legs were built for pushing through swamp, not for a fast charge, so it "
    "fights up close - it drives its horns into an enemy and shoves it several blocks back; a smaller creature is "
    "bowled over. Come too close and it turns its horns on you, snorting and pawing.\n\n"
    "- Horn contests: rival males show their horns side-on and toss them, bellowing; the smaller show backs down. An "
    "even match CLASHES horns - head to head, shoving and twisting until one gives way.\n\n"
    "- The territorial bellow: now and then a bull gives a deep, resonant bellow that carries far (that the hollow "
    "horns worked as resonators is only a guess). Other herds answer, a rival bull comes to contest it, and a hunter "
    "that isn't starving and isn't bigger than it is warned off.\n\n"
    "- The foot-drum alarm: the one that spots a predator drums the ground with its fore feet; its ears were tuned to "
    "low sounds, like an elephant's, and herd mates far out of sight turn to watch.\n\n"
    "- Water: on a warm day it wades in shallow water or wallows in mud and comes out wet and muddy (the hide dries "
    "slowly); it swims well and takes to deep water to escape land predators.\n\n"
    "- A female's horns are smaller and more upright. Calves imprint on whoever hatches or first feeds them.\n\n"
    "Cannot be tamed: it is too big.")

LANG.update({
    'entity.prehistoricreborn.paraceratherium': 'Paraceratherium',
    'item.prehistoricreborn.paraceratherium_spawn_egg': 'Paraceratherium Spawn Egg',
    'block.prehistoricreborn.paraceratherium_egg': 'Paraceratherium Embryo Pod',
    'variant.prehistoricreborn.paraceratherium.land_of_giants': 'Land of Giants (Walking with Beasts)',
    'variant.prehistoricreborn.paraceratherium.gobi': 'Gobi',
    'variant.prehistoricreborn.paraceratherium.bugti': 'Bugti',
    'variant.prehistoricreborn.paraceratherium.charcoal': 'Charcoal',
    'jade.prehistoricreborn.paraceratherium.coat': 'Coat: %s',
    'jade.prehistoricreborn.paraceratherium.tamed': 'Tamed',
    'jade.prehistoricreborn.paraceratherium.tamed_by': 'Tamed by %s',
    'jade.prehistoricreborn.paraceratherium.following': 'Following',
    'jade.prehistoricreborn.paraceratherium.staying': 'Staying',
    'jade.prehistoricreborn.paraceratherium.wandering': 'Wandering',
    'jade.prehistoricreborn.paraceratherium.bond': 'Bond: fed %s/%s times',
    'jade.prehistoricreborn.paraceratherium.saddled': 'Saddled',
    'jade.prehistoricreborn.paraceratherium.necking': 'Necking with a rival',
    'jade.prehistoricreborn.paraceratherium.dust_bath': 'Taking a dust bath',
    'jade.prehistoricreborn.paraceratherium.guarding': 'Standing over her calf',
    'jade.prehistoricreborn.paraceratherium.sheltering': 'Sheltering under its mother',
    'jade.prehistoricreborn.paraceratherium.fury': 'Fury: her calf was attacked',
    'message.prehistoricreborn.paraceratherium.tamed': '%s is yours now: it will follow you (sneak + empty hand: follow / stay / wander).',
    'message.prehistoricreborn.paraceratherium.follow': '%s follows you',
    'message.prehistoricreborn.paraceratherium.stay': '%s stays here',
    'message.prehistoricreborn.paraceratherium.wander': '%s wanders freely',
    'subtitles.prehistoricreborn.paraceratherium.ambient': 'Paraceratherium grumbles',
    'subtitles.prehistoricreborn.paraceratherium.call': 'Paraceratherium bellows',
    'subtitles.prehistoricreborn.paraceratherium.alarm': 'Paraceratherium blasts an alarm',
    'subtitles.prehistoricreborn.paraceratherium.threat': 'Paraceratherium snorts a warning',
    'subtitles.prehistoricreborn.paraceratherium.attack': 'Paraceratherium strikes',
    'subtitles.prehistoricreborn.paraceratherium.hurt': 'Paraceratherium groans',
    'subtitles.prehistoricreborn.paraceratherium.death': 'Paraceratherium dies',
    'subtitles.prehistoricreborn.paraceratherium.calf': 'Paraceratherium calf bleats',
    'subtitles.prehistoricreborn.paraceratherium.step': 'Ground-shaking footsteps',
})

HANDBOOK['paraceratherium'] = ('Paraceratherium',
    "Paraceratherium (also \"Indricotherium\" and \"Baluchitherium\") - not a dinosaur but a MAMMAL, and the largest "
    "land mammal that ever lived: a giant hornless rhinoceros of the Oligocene of Asia, some 34-23 million years ago. "
    "About 4.8 m at the shoulder and 7.4 m long (about 5 blocks to the withers, its head carried 7 blocks up on its long "
    "neck), 11-20 tonnes. Long pillar legs with three-toed feet, a long, low head with no horn, a mobile, prehensile "
    "upper lip, conical tusk-like incisors (each animal's its own size) and big ears; thick, folded grey skin. Walking "
    "with Beasts' \"Land of Giants\"; ARK's Paracer. Four coats: Land of Giants (Walking with Beasts' grey), Gobi "
    "(sandy desert), Bugti (reddish brown, caked in red dust) and Charcoal (a dark bull); a calf takes a parent's.\n\n"
    "Formula: Horse + Camel + Llama.\n\n"
    "- Born in the lab: a mammal lays no eggs - the lab grows the calf in an EMBRYO POD, which develops and hatches "
    "like an egg; a breeding pair leaves one the same way.\n\n"
    "- The tree-top browser: it feeds HIGH - leaves up to about 8 blocks up that nothing else reaches - plucking them "
    "with its prehensile lip; it bends its long neck right down for grass and water too.\n\n"
    "- Built for heat and drought: it drinks half as often as other animals, browses cactus and dead bushes when it "
    "must, fans its big ears in the heat and takes DUST BATHS on sand, red sand or the badlands' dust (they shake off "
    "harmful effects).\n\n"
    "- Mother and calf: a calf keeps close to its mother, and when danger comes it runs in UNDER her, between her long "
    "legs. She stands over it facing the hunter, warns off anyone who comes too close and goes for whatever hurts it "
    "- harder and further than for herself. Calves grow slowly (two and a half days).\n\n"
    "- A docile giant, deadly when attacked: the REARING STOMP on whatever is in front of it (crushing to anything "
    "small), the hind-leg KICK at whatever gets behind it, the swing of its long neck and heavy head. Rival males fight "
    "by NECKING, like giraffes, until one gives way.\n\n"
    "- Taming: a calf imprints on whoever hatches or first feeds it; when that player has hand-fed it enough (8 "
    "times, at least 5 seconds apart - leaves, apples, wheat, cactus...) it is theirs. Sneak and use an empty hand to "
    "tell it to follow, stay or wander.\n\n"
    "- The biggest MOUNT in the mod: a grown, tamed one takes a saddle (right-click with it; shears take it off); "
    "right-click to climb up - five blocks above the ground - and a second player can climb on behind you. It walks "
    "slowly and turns ponderously, but steps straight up 2 blocks; SPRINT for a heavy TROT that shoulders small mobs "
    "aside, until its stamina runs out. The jump key: a TAP rears it up for the STOMP on whatever is in front; HOLD it "
    "(the bar over half) and it KICKS at whatever is behind it - or, with nothing there, swings its NECK at what is in "
    "front. Its blows never touch its riders or its owner. It wades and swims with you.")

LANG.update({
    'entity.prehistoricreborn.megatherium': 'Megatherium',
    'item.prehistoricreborn.megatherium_spawn_egg': 'Megatherium Spawn Egg',
    'block.prehistoricreborn.megatherium_egg': 'Megatherium Embryo Pod',
    'variant.prehistoricreborn.megatherium.pampas': 'Pampas (Walking with Beasts)',
    'variant.prehistoricreborn.megatherium.sid': 'Sid (Ice Age)',
    'variant.prehistoricreborn.megatherium.bradypus': 'Bradypus (three-toed sloth)',
    'variant.prehistoricreborn.megatherium.tawny': 'Tawny (two-toed sloth)',
    'jade.prehistoricreborn.megatherium.coat': 'Coat: %s',
    'jade.prehistoricreborn.megatherium.rearing': 'Reared up: a warning',
    'jade.prehistoricreborn.megatherium.fighting': 'Reared up to fight - claws out',
    'jade.prehistoricreborn.megatherium.claiming': 'Reared up, claiming a carcass',
    'jade.prehistoricreborn.megatherium.stealing': 'Robbing %s',
    'jade.prehistoricreborn.megatherium.scavenging': 'Scavenging',
    'jade.prehistoricreborn.megatherium.rage': 'Insect rage (stronger)',
    'subtitles.prehistoricreborn.megatherium.ambient': 'Megatherium grunts',
    'subtitles.prehistoricreborn.megatherium.bellow': 'Megatherium bellows',
    'subtitles.prehistoricreborn.megatherium.threat': 'Megatherium growls a warning',
    'subtitles.prehistoricreborn.megatherium.attack': 'Megatherium claws',
    'subtitles.prehistoricreborn.megatherium.sniff': 'Megatherium sniffs the air',
    'subtitles.prehistoricreborn.megatherium.hurt': 'Megatherium hurts',
    'subtitles.prehistoricreborn.megatherium.death': 'Megatherium dies',
    'subtitles.prehistoricreborn.megatherium.calf': 'Megatherium calf bleats',
    'subtitles.prehistoricreborn.megatherium.step': 'Heavy footsteps',
})

HANDBOOK['megatherium'] = ('Megatherium',
    "The giant ground sloth - not a dinosaur but a MAMMAL, a xenarthran (kin of the living sloths, anteaters and "
    "armadillos) of the Pleistocene pampas of South America: Megatherium americanum, about 6 m from nose to tail and "
    "some 4 tonnes - as big as an elephant, about 6 blocks long and over 4 blocks tall when it rears up. A huge pelvis, "
    "a thick tail, a long narrow head with a grasping upper lip, a shaggy coat over a hide studded with small bony "
    "ossicles - and three great claws on each hand. Walking with Beasts' \"Sabre Tooth\", Sid's giant relatives in "
    "Ice Age, ARK's Megatherium. Four coats: Pampas (Walking with Beasts' reddish brown), Sid (Ice Age), Bradypus and "
    "Tawny (after its living cousins, the three- and two-toed sloths); a calf takes a parent's.\n\n"
    "Formula: Panda + Polar Bear + Armadillo.\n\n"
    "- Born in the lab: a mammal lays no eggs, so the lab grows the calf in an EMBRYO POD, as it does the Smilodon's. "
    "It develops and hatches like an egg; a breeding pair leaves a pod at its den the same way.\n\n"
    "- It walks on its knuckles: its claws are too big to put down flat, so it plods along on its knuckles and the "
    "outer sides of its feet, the claws folded in. Slow - but you will not push it around.\n\n"
    "- Rears up on a tripod: up on its hind legs and its thick tail, the claws unfolded - to reach leaves up to about "
    "3.5 blocks up (it hooks the branch down with a claw and strips it with its lip; a stick or an apple may drop), and "
    "to threaten. Leaves, fruit, berries, cactus and above all MELONS by hand - it breeds on them too.\n\n"
    "- It never runs: a hunter that comes close - a Smilodon, a raptor pack, even an Allosaurus - finds it reared up, "
    "claws spread, bellowing, and backs off unless it is starving, a lab hybrid or a giant. Come too close yourself and "
    "it warns you the same way - then comes for you.\n\n"
    "- The claws: a sweeping SWIPE of one arm cuts deep - a bleeding wound that deepens with every blow - and knocks a "
    "raised shield aside; against a big enemy, the STAB: both claws brought down together, huge damage, the enemy "
    "staggered. In Walking with Beasts one kills a Smilodon with a single blow.\n\n"
    "- A thick hide: the shaggy fur and the bony ossicles under it take the edge off blows, bites and claws, and even "
    "more off arrows.\n\n"
    "- The kill thief: mostly a plant-eater, but an opportunist (it may have scavenged). It smells a predator's fresh "
    "kill from far off, lumbers over, rears up and drives the predator off its carcass - a starving one it fights for "
    "it - and feeds on it. It eats raw meat it finds lying about too.\n\n"
    "- It hates insects (as in ARK): spiders, cave spiders, silverfish, endermites and angry bees are attacked on "
    "sight and clawed for extra damage; killing one sends it into a two-minute RAGE (stronger, harder to hurt).\n\n"
    "- Solitary: a mother keeps only her calf with her. Calves imprint on whoever brings them out of the pod or "
    "first feeds them.\n\n"
    "Cannot be tamed: it is too big.")

HANDBOOK['coelurus'] = ('Coelurus',
    "Coelurus fragilis - \"hollow tail\", for its thin-walled, hollow vertebrae - a small coelurosaur of the Late "
    "Jurassic Morrison Formation (Como Bluff, Wyoming; named by Marsh in 1879): about 2.4 m long, most of it a long thin "
    "tail, 15-20 kg, its hips 0.7 m up on long, slender legs with a very long metatarsus - built to run, faster than "
    "its neighbour Ornitholestes. Long arms with long, slender fingers and hooked claws. It shared its world with the "
    "Allosaurus, the Ceratosaurus and the big sauropods, and ate what it could catch. Four colour schemes: Dino Rivals "
    "(Jurassic World's white, blue-striped, red-headed Coelurus, scaly) and three in a coat of fine feathers - "
    "Morrison, Conifer and Como Bluff.\n\n"
    "Formula: Compsognathus + Rabbit + Fox.\n\n"
    "- A sprinter: one of the fastest animals in the mod. It leaps gaps, drops off ledges unhurt - and, light-boned, "
    "goes flying when you hit it.\n\n"
    "- Small prey: rabbits, chickens, frogs, silverfish, the smallest dinosaurs and hatchlings. It runs them down and "
    "takes them with a darting lunge on the run; small ones are gulped down whole.\n\n"
    "- Hungry with nothing to hunt, it scratches through the grass and the leaf litter, snapping up insects.\n\n"
    "- The kill-skulker: it shadows the big hunters. It waits at the edge of their kill, on the far side, watching - "
    "and darts in to scavenge once the big one has gone.\n\n"
    "- Flighty: anything much bigger that comes for it, or comes too close, sends it off in a darting zig-zag. With "
    "the hunter on its tail it jinks aside with a sideways hop. Rush it and it runs.\n\n"
    "- With you: a lone one keeps its distance unless you are badly hurt or asleep; a group of them dares to attack.\n\n"
    "- It gets on with its own kind (no rivals); a male and a female lay a clutch of elongated eggs, in pairs.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

LANG.update({
    'entity.prehistoricreborn.chilesaurus': 'Chilesaurus',
    'item.prehistoricreborn.chilesaurus_spawn_egg': 'Chilesaurus Spawn Egg',
    'block.prehistoricreborn.chilesaurus_egg': 'Chilesaurus Eggs',
    'variant.prehistoricreborn.chilesaurus.toqui': 'Toqui',
    'variant.prehistoricreborn.chilesaurus.aysen': 'Aysen',
    'variant.prehistoricreborn.chilesaurus.ashfall': 'Ashfall',
    'variant.prehistoricreborn.chilesaurus.bluff': 'Bluff',
    'jade.prehistoricreborn.chilesaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.chilesaurus.bluffing': 'Bluffing like a hunter',
    'jade.prehistoricreborn.chilesaurus.herd': 'Herd of %s',
    'subtitles.prehistoricreborn.chilesaurus.ambient': 'Chilesaurus grunts',
    'subtitles.prehistoricreborn.chilesaurus.call': 'Chilesaurus calls to its herd',
    'subtitles.prehistoricreborn.chilesaurus.alarm': 'Chilesaurus barks an alarm',
    'subtitles.prehistoricreborn.chilesaurus.threat': 'Chilesaurus hisses',
    'subtitles.prehistoricreborn.chilesaurus.attack': 'Chilesaurus swipes',
    'subtitles.prehistoricreborn.chilesaurus.hurt': 'Chilesaurus squeals',
    'subtitles.prehistoricreborn.chilesaurus.death': 'Chilesaurus dies',
    'subtitles.prehistoricreborn.chilesaurus.chirp': 'Chilesaurus chick cheeps',
    'subtitles.prehistoricreborn.chilesaurus.step': 'Footsteps',
    'subtitles.prehistoricreborn.chilesaurus.step_run': 'Running footsteps',
})
HANDBOOK['chilesaurus'] = ('Chilesaurus',
    "Chilesaurus diegosuarezi - named for Chile and for Diego Suarez, who found its bones at seven years old - from "
    "the latest Jurassic Toqui Formation of Aysen, southern Chile: about 3.2 m long, its hips 0.9 m up. The \"platypus "
    "dinosaur\": a meat-eater's body built from a plant-eater's parts - a small head with a short beak at the tip and "
    "leaf-shaped, forward-leaning teeth, stout arms with two blunt-clawed fingers, a pubis turned backward like a "
    "bird-hipped dinosaur's and broad, four-toed feet. Whether it was an odd theropod or an early ornithischian is "
    "still argued. It was the commonest dinosaur of its place and time. Four colour schemes: Toqui, Aysen and Ashfall "
    "(the last two with a fuzz of fine filaments) and Bluff.\n\n"
    "Formula: Gallimimus + Fox + Goat.\n\n"
    "- A plant-eater: it crops ferns, grass and the leaves of bushes and low branches with its beak, and chews them "
    "with its leaf-shaped teeth. Feed it ferns, leaves, berries or greens by hand.\n\n"
    "- Big herds: up to twenty keep together. The one that spots a big hunter barks the alarm and the herd runs.\n\n"
    "- The bluff: the herbivore that looks like a predator. A small hunter - a Compsognathus, a Coelurus, a raptor, a "
    "wolf, a fox - is met with a display: it rears up tall, spreads its arms wide, claws out, and hisses, and the "
    "herd's adults nearby join in. Often the hunter takes them for meat-eaters, backs off and leaves the herd alone "
    "for a while; the more of them that rear up, the likelier - a hungry hunter is harder to fool. A big hunter is "
    "never fooled.\n\n"
    "- Cornered - pinned against something, badly hurt, or with its bluff called - it swipes with the big blunt claw "
    "of its first finger: a bruising shove that knocks you back and slows you. Then it runs.\n\n"
    "- Prey for every big hunter; no danger to you unless you corner it.\n\n"
    "Cannot be tamed, but a chick imprints on whoever hatches or feeds it.")

LANG.update({
    'entity.prehistoricreborn.mussaurus': 'Mussaurus',
    'item.prehistoricreborn.mussaurus_spawn_egg': 'Mussaurus Spawn Egg',
    'block.prehistoricreborn.mussaurus_egg': 'Mussaurus Eggs',
    'variant.prehistoricreborn.mussaurus.laguna_colorada': 'Laguna Colorada',
    'variant.prehistoricreborn.mussaurus.striped': 'Striped',
    'variant.prehistoricreborn.mussaurus.ashbed': 'Ashbed',
    'variant.prehistoricreborn.mussaurus.steppe': 'Steppe',
    'jade.prehistoricreborn.mussaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.mussaurus.hatchling': 'Hatchling - walks on all fours',
    'jade.prehistoricreborn.mussaurus.juvenile': 'Juvenile - up on two legs',
    'jade.prehistoricreborn.mussaurus.adult': 'Adult',
    'jade.prehistoricreborn.mussaurus.creche': 'Creche of %s hatchlings',
    'jade.prehistoricreborn.mussaurus.cohort': 'Cohort of %s juveniles',
    'jade.prehistoricreborn.mussaurus.herd': 'Herd of %s',
    'jade.prehistoricreborn.mussaurus.rearing': 'Rearing up - thumb claws out',
    'subtitles.prehistoricreborn.mussaurus.ambient': 'Mussaurus grunts',
    'subtitles.prehistoricreborn.mussaurus.call': 'Mussaurus calls',
    'subtitles.prehistoricreborn.mussaurus.alarm': 'Mussaurus barks an alarm',
    'subtitles.prehistoricreborn.mussaurus.threat': 'Mussaurus bellows',
    'subtitles.prehistoricreborn.mussaurus.attack': 'Mussaurus swipes',
    'subtitles.prehistoricreborn.mussaurus.hurt': 'Mussaurus groans',
    'subtitles.prehistoricreborn.mussaurus.death': 'Mussaurus dies',
    'subtitles.prehistoricreborn.mussaurus.chirp': 'Mussaurus hatchling peeps',
    'subtitles.prehistoricreborn.mussaurus.step': 'Footsteps',
})
HANDBOOK['mussaurus'] = ('Mussaurus',
    "Mussaurus patagonicus, the \"mouse lizard\" - named in 1979 from hatchlings only about 20 cm long - from the Laguna "
    "Colorada Formation of Santa Cruz, Patagonia, about 193 million years ago: an early sauropodomorph, a cousin of the "
    "ancestors of the giant sauropods. An adult was about 6 m long and a ton or more, its hips 1.6 m up: a small head "
    "with leaf-shaped teeth, a long neck, a deep barrel of a body, strong arms with a huge thumb claw, and a long tail. "
    "Four colour schemes: Laguna Colorada, Striped, Ashbed and Steppe.\n\n"
    "Formula: Brachiosaurus + Rabbit + Turtle.\n\n"
    "- From four legs onto two: CT scans of its growth series (2019) showed a hatchling's weight lay so far forward - "
    "the big head, the long neck - that it could only walk on all fours. As it grew, the weight moved back over the "
    "hips, and by about a year old it walked on its hind legs. A hatchling here is small and slow and walks on all "
    "fours; as it grows into a juvenile it rises onto two legs for good.\n\n"
    "- Herds by age: a fossil site with over 80 skeletons and 100 eggs (2021) is the oldest evidence of dinosaurs "
    "living in herds - and the herd was divided by age: eggs and hatchlings in one place, juveniles together in another, "
    "adults alone or in pairs. Here the hatchlings stay together in a creche at the nesting ground they hatched at; "
    "juveniles leave it and roam as their own cohort, following the oldest; adults keep alone, in pairs or small "
    "herds.\n\n"
    "- Communal nesting grounds: a female lays among the other Mussaurus nests near by, or back where she hatched. "
    "Adults near the nests and the creche guard the young: hurt a hatchling and they come for you.\n\n"
    "- A browser: leaves, ferns and grass; for leaves high up it rears up on its hind legs, the tail as a prop. Feed it "
    "leaves, ferns, berries, apples or greens by hand.\n\n"
    "- The thumb claw: an adult stands its ground. It rears up first - arms raised, thumb claws out, bellowing - then "
    "rakes with the claw (a bleeding gash) and swings its tail at anything behind it. The young run from danger.\n\n"
    "Cannot be tamed, but a chick imprints on whoever hatches or feeds it.")

HANDBOOK['alvarezsaurus'] = ('Alvarezsaurus',
    "Alvarezsaurus calvoi - named by Jose Bonaparte in 1991 after the historian Don Gregorio Alvarez - a small "
    "alvarezsaurid of the Late Cretaceous of Patagonia (the Bajo de la Carpa Formation, Neuquen, 86-83 million years "
    "ago): 1-1.4 m long, half of it tail, about 3 kg, on long runner's legs. Its family had tiny, powerful arms with one "
    "great thumb claw - for tearing into termite and ant nests, like an anteater - a small, bird-like head with tiny "
    "teeth, big eyes and a barn owl's hearing (its relative Shuvuuia hunted at night). Four colour schemes, all feathered "
    "with an owl-like facial disc: Barn Owl (Prehistoric Planet's alvarezsaurid), Neuquen, Nightjar and Ochre.\n\n"
    "Formula: Compsognathus + Armadillo + Silverfish.\n\n"
    "- The insect digger: it scratches and claws into dirt, coarse dirt, podzol, rooted dirt, mud and grass, snuffling "
    "into the hole, and eats the termites and grubs it finds. The ground is left as it was.\n\n"
    "- The silverfish hunter: it hears silverfish inside infested stone, claws the block open (it turns back into "
    "plain stone) and snaps up the silverfish. It eats silverfish, endermites and tadpoles - nothing "
    "bigger.\n\n"
    "- A night forager: it sleeps by day and comes out at night; it sees almost as well in the dark and hears faint "
    "sounds from half again as far as the others.\n\n"
    "- Skittish: anything big that comes for it, or too close, sends it bolting - with a sideways hop when the hunter "
    "is on its tail - and its alarm call sends the whole flock running.\n\n"
    "- With you: the small hunters' rule - a flock of three takes on a healthy player, a lone one only a hurt or "
    "sleeping one; otherwise it bolts. Corner a badly hurt one and it bites and claws back.\n\n"
    "- It lives in small flocks; a male and a female lay a small clutch of eggs.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

LANG.update({
    'entity.prehistoricreborn.leaellynasaura': 'Leaellynasaura',
    'item.prehistoricreborn.leaellynasaura_spawn_egg': 'Leaellynasaura Spawn Egg',
    'block.prehistoricreborn.leaellynasaura_egg': 'Leaellynasaura Eggs',
    'variant.prehistoricreborn.leaellynasaura.ice_forest': 'Ice Forest (Walking with Dinosaurs)',
    'variant.prehistoricreborn.leaellynasaura.dinosaur_cove': 'Dinosaur Cove (summer coat)',
    'variant.prehistoricreborn.leaellynasaura.polar_night': 'Polar Night (winter coat)',
    'variant.prehistoricreborn.leaellynasaura.hibernal': 'Hibernal (snow-white winter coat)',
    'jade.prehistoricreborn.leaellynasaura.colours': 'Colours: %s',
    'jade.prehistoricreborn.leaellynasaura.clan': 'Clan of %s',
    'jade.prehistoricreborn.leaellynasaura.matriarch': 'Clan matriarch',
    'jade.prehistoricreborn.leaellynasaura.sentry': 'Keeping watch for the clan',
    'message.prehistoricreborn.leaellynasaura.alarm': '%s calls the alarm: %s!',
    'message.prehistoricreborn.leaellynasaura.night_watch': '%s sees %s in the dark (%s blocks away) - it glows for you',
    'subtitles.prehistoricreborn.leaellynasaura.ambient': 'Leaellynasaura trills',
    'subtitles.prehistoricreborn.leaellynasaura.call': 'Leaellynasaura calls',
    'subtitles.prehistoricreborn.leaellynasaura.alarm': 'Leaellynasaura calls the alarm',
    'subtitles.prehistoricreborn.leaellynasaura.chirp': 'Leaellynasaura clicks',
    'subtitles.prehistoricreborn.leaellynasaura.threat': 'Leaellynasaura hisses',
    'subtitles.prehistoricreborn.leaellynasaura.attack': 'Leaellynasaura kicks',
    'subtitles.prehistoricreborn.leaellynasaura.hurt': 'Leaellynasaura squeals',
    'subtitles.prehistoricreborn.leaellynasaura.death': 'Leaellynasaura dies',
})
HANDBOOK['leaellynasaura'] = ('Leaellynasaura',
    "Leaellynasaura amicagraphica - \"Leaellyn's lizard\", named in 1989 by Tom Rich and Patricia Vickers-Rich for "
    "their daughter - a small plant-eater of the Early Cretaceous (about 115 million years ago) from Dinosaur Cove, "
    "Victoria, when southern Australia lay inside the Antarctic circle: months of winter darkness, frost and snow. "
    "About 2 blocks long, three quarters of it tail (more tail bones than almost any other plant-eating dinosaur), the "
    "hips at your shin, and a small head with enormous eyes - its braincase shows big optic lobes, for seeing in the "
    "long polar twilight. Walking with Dinosaurs (\"Spirits of the Ice Forest\") showed a clan of them wintering in the "
    "dark forest. Four colour schemes: Ice Forest (after the series), Dinosaur Cove (the summer coat) and two winter "
    "coats of fuzz - Polar Night and the snow-white Hibernal.\n\n"
    "Formula: Hypsilophodon + Fox + Polar Bear (stage 2: hatch a Hypsilophodon first).\n\n"
    "Wild:\n\n"
    "- The polar dinosaur: it never freezes - powder snow does nothing to it and it runs over the top of it - and it "
    "grazes in the snow, pawing a thin snow layer aside to crop the grass under it. Ferns are its favourite; grass, "
    "moss, flowers and ripe sweet berries too.\n\n"
    "- Night eyes: it sees as well by night as by day. It is up and about all night; it rests at midday (and through a "
    "snowstorm), and it spots a monster creeping up in the dark at full range.\n\n"
    "- The clan: a wild herd follows its matriarch, the eldest (a little bigger than the rest). One of the others "
    "keeps watch in turn, clicking softly now and then while all is clear; whoever spots a predator, a monster or a "
    "player running at them calls the alarm - and the whole clan runs.\n\n"
    "- The tail-wrap and the huddle: resting, it lies down with its long tail wrapped right round its body; a clan "
    "lies down in a heap round its matriarch, and in the cold the huddle keeps them warm (they heal).\n\n"
    "- The dodge: an alert or fleeing one springs aside from a blow - it may miss altogether.\n\n"
    "- Shy: walk up to it and it runs. Sneak, or hold out a fern or berries, and it stays to peer at you.\n\n"
    "- Prey for every hunter; it only kicks back when cornered alone.\n\n"
    "As a pet - the Winter Warden (tame it with ferns, sweet berries or glow berries):\n\n"
    "- Warmth: near it you never freeze - powder snow's frost wears off as fast as it creeps in.\n\n"
    "- The night watch: in the dark (at night, in a cave) its night eyes find the monsters near you that you can't "
    "see. It calls the alarm and they glow - you can see them through the dark and through walls - and it tells you "
    "what it saw and how far off.\n\n"
    "- It calls an alarm when a big predator comes near you.\n\n"
    "- It sits, follows or wanders at your word, and two of yours fed ferns or berries breed (small, pale, speckled "
    "eggs).")

HANDBOOK['moganopterus'] = ('Moganopterus',
    "Moganopterus zhuiana - named by Lu Junchang and colleagues in 2012 after the legendary swords Mo Ye and Gan Jiang - "
    "a big fishing pterosaur of the Early Cretaceous lakes of the Yixian Formation (Liaoning, China, about 125 million "
    "years ago). Its skull is about 95 cm long - the largest of any toothed pterosaur - with extremely long, thin, "
    "straight jaws (11.5 times longer than tall), lined from the tip back to the long nasoantorbital opening with "
    "about 62 long, slender, slightly recurved teeth that interlock when it shuts them: a fish trap. A tiny low crest "
    "sits on the snout, a long low crest sweeps back from the skull, and its neck vertebrae are long and slender. Its "
    "wingspan was first put at about 7 m (as here, ~7 blocks); later studies think it was smaller. Not a dinosaur: a "
    "flying reptile. Four colour schemes: Yixian, Heron, Gannet and Ashfall.\n\n"
    "Formula: Pteranodon + Salmon + Axolotl.\n\n"
    "- The heron's way: hungry - or now and then just peckish - it walks into the shallows, draws its long neck down "
    "over the water, the head pointing straight down, stands motionless over a fish... and strikes, flicking it out "
    "crosswise in its needle teeth before swallowing it. A pufferfish makes it sick.\n\n"
    "- Skim-fishing: it flies out low over a lake or river, drops its long lower jaw into the water and skims along "
    "the surface, sweeping up the fish it meets, then climbs away for another run.\n\n"
    "- A fish specialist: besides fish it snaps up only the smallest animals - frogs, tadpoles, chickens, rabbits, "
    "the young of others - and it may stoop on one out in the open and carry it off in the tips of its jaws. Never "
    "anything near its own size, never a player.\n\n"
    "- Flight: it vaults into the air off all four limbs, rides the thermals over the warm shores by day with its wings "
    "held still, and glides off across its lakes. A hatchling glides down from heights.\n\n"
    "- The colony: it roosts and nests with others of its kind on high places by the water, comes back to its colony "
    "from its flights, and the colony answers one another's calls.\n\n"
    "- With you: it never hunts players. Come close to its eggs or its young and you get the gape - the needle-toothed "
    "jaws thrown wide and a hiss - and then the teeth if you stay. Hurt it and it bites back; anything big that goes "
    "for it, it flees into the air.\n\n"
    "- A male and a female lay a single leathery egg in the colony.\n\n"
    "Taming: hand-feed a wild one fish again and again until it trusts you (a youngster takes one meal); then right-click to make it sit or follow - it flies after you when you get far ahead. Put a saddle on an adult to ride it: jump to take off, look where to fly, forward to beat the wings, sprint in a dive (the Pteranodon's controls).")

HANDBOOK['tropeognathus'] = ('Tropeognathus',
    "Tropeognathus mesembrinus - \"keel jaw\" - named by Peter Wellnhofer in 1987, a great ornithocheirid pterosaur "
    "of the Early Cretaceous of Brazil (the Romualdo Formation of the Araripe Basin, about 110 million years ago): with "
    "about 8.2 m of wing the largest flier of its time south of the equator - a flying reptile, not a dinosaur. Here: "
    "about eight blocks of wing, more than the Pteranodon, less than the Quetzalcoatlus. A long, low skull with a slender "
    "snout spreading into a spoon at the tip, big curved teeth splayed out at the front to grip slippery fish, and two "
    "rounded, blade-thin keel crests - a tall one on top of the snout tip and a smaller one under the chin (tall on "
    "males, low on females). Walking with Dinosaurs' \"Giant of the Skies\" was this animal (called Ornithocheirus "
    "there). Four colour schemes: Giant of the Skies (the series' look), Gannet, Sooty and Santana.\n\n"
    "Formula: Pteranodon + Dolphin + Phantom.\n\n"
    "- The ocean soarer: over the sea it flies like an albatross - a long swoop down to the waves, a wheel up into the "
    "wind, again and again - with hardly a wingbeat, and gets its breath back on the wing. Over land it has to flap and "
    "tires. Out at sea with no land in reach it settles on the water to rest, and launches off it again.\n\n"
    "- Skim-fishing: hungry, it flies out over open water, drops to the surface and skims along it with its jaws open, "
    "the keel under its chin cutting the water, and snaps up the fish it meets - cod, salmon, tropical fish and squid "
    "near the surface. It pulls up, wheels round and makes another pass until it has eaten.\n\n"
    "- The quad launch: it crouches on its folded wings, vaults off its arms and is up in one wingbeat - off the "
    "ground or the water.\n\n"
    "- The long voyage (the migration of Walking with Dinosaurs): now and then a healthy adult sets out over the sea "
    "for a distant fishing ground, a couple of hundred blocks away, fishes there and flies home to its colony. Its "
    "colony is the nest it hatched from.\n\n"
    "- The lek: at their colony with others of their kind about, the grown males come into breeding colour - the keels "
    "flush red - and display: drawn up on their folded wings, heads tossing, jaws clapping, wings mantled, calling. Two "
    "males in colour square up and slap their keel crests together with a crack of bone, turn and turn about, until "
    "one gives way (no wounds - it is all show). The winner takes the centre of the lek, and a female that watched "
    "may come to him: then an egg follows.\n\n"
    "- The snatch: hungry, it stoops on small animals out in the open - a chicken, a rabbit, a frog, a hatchling - "
    "and carries them off in its teeth. Nothing near its own size, and never you.\n\n"
    "- With you: a fish-eater - it never hunts people. Hit one and it bites back. It sits out thunderstorms on the "
    "ground (as in the series), preens its fuzz, and takes to the air to escape a big predator.\n\n"
    "Taming: hand-feed a wild one fish again and again until it trusts you (a youngster takes one meal); then right-click to make it sit or follow - it flies after you when you get far ahead. Put a saddle on an adult to ride it: jump to take off, look where to fly, forward to beat the wings, sprint in a dive (the Pteranodon's controls).")

LANG.update({
    'entity.prehistoricreborn.ludodactylus': 'Ludodactylus',
    'item.prehistoricreborn.ludodactylus_spawn_egg': 'Ludodactylus Spawn Egg',
    'block.prehistoricreborn.ludodactylus_egg': 'Ludodactylus Eggs',
    'variant.prehistoricreborn.ludodactylus.crato': 'Crato',
    'variant.prehistoricreborn.ludodactylus.sibbick': 'Sibbick',
    'variant.prehistoricreborn.ludodactylus.toy': 'Toy',
    'variant.prehistoricreborn.ludodactylus.araripe': 'Araripe',
    'jade.prehistoricreborn.ludodactylus.colours': 'Colours: %s',
    'jade.prehistoricreborn.ludodactylus.stamina': 'Flight stamina: %s%%',
    'jade.prehistoricreborn.ludodactylus.coughing': 'Coughing up a leaf',
    'jade.prehistoricreborn.ludodactylus.display': 'Showing off its crest',
    'jade.prehistoricreborn.ludodactylus.diving': 'Diving',
    'jade.prehistoricreborn.ludodactylus.flying': 'Flying',
    'jade.prehistoricreborn.ludodactylus.soaring': 'Soaring',
    'jade.prehistoricreborn.ludodactylus.perched': 'Perched on its lookout',
    'jade.prehistoricreborn.ludodactylus.mobbing': 'Mobbing %s',
    'subtitles.prehistoricreborn.ludodactylus.ambient': 'Ludodactylus croaks',
    'subtitles.prehistoricreborn.ludodactylus.call': 'Ludodactylus screeches',
    'subtitles.prehistoricreborn.ludodactylus.threat': 'Ludodactylus hisses',
    'subtitles.prehistoricreborn.ludodactylus.attack': 'Ludodactylus snaps',
    'subtitles.prehistoricreborn.ludodactylus.hurt': 'Ludodactylus squawks',
    'subtitles.prehistoricreborn.ludodactylus.death': 'Ludodactylus dies',
    'subtitles.prehistoricreborn.ludodactylus.chick': 'Ludodactylus chick cheeps',
    'subtitles.prehistoricreborn.ludodactylus.display': 'Ludodactylus chatters, showing off',
    'subtitles.prehistoricreborn.ludodactylus.cough': 'Ludodactylus coughs',
})

HANDBOOK['ludodactylus'] = ('Ludodactylus',
    "Ludodactylus sibbicki - the \"toy finger\" - an anhanguerian pterosaur of the Early Cretaceous Crato Formation of "
    "Brazil (about 115 million years ago), named in 2003 by Frey, Martill and Buchy (and for the palaeo-artist John "
    "Sibbick) because its skull looked just like the old toy Pteranodons that were given teeth: a long, low snout full "
    "of sharp, conical teeth - longer and closer together toward the tip - and a crest swept back from the back of "
    "the skull like a Pteranodon's. About 4 blocks of wingspan - a little over half a Pteranodon. The one skull ever "
    "found has a leaf stuck in its lower jaw; the animal may have choked on it. Four colour schemes: Crato, Sibbick, "
    "Toy (the plastic toy it is named after) and Araripe.\n\n"
    "Formula: Pteranodon + Axolotl + Cod.\n\n"
    "- A fisher: its interlocking teeth were a trap for slippery fish. Hungry, it flies out over the water, plunges "
    "at the surface and seizes a fish - and dives on fish it spots near the surface from the air.\n\n"
    "- The quad launch: it gets airborne the way real pterosaurs did - a crouch on all fours, a spring off its folded "
    "wings, a hard downstroke. It soars on its long, narrow wings and flaps only to climb; on the ground it walks on "
    "all fours on its folded wings.\n\n"
    "- Cliffs and coasts: between flights it perches high up, on open places - a cliff top or a crag by the water "
    "first of all - and its colony comes back to the same roost.\n\n"
    "- The crest display: a male shows off at the colony - drawn up tall, the head tipped back to show off the crest, "
    "the toothy jaws agape and a jerky, clockwork head-bob, like a wind-up toy - to a female, or at a rival male who "
    "answers in kind. It never comes to blows: one of them gives way and walks off.\n\n"
    "- The leaf: now and then one snaps up a leaf by mistake (more often near trees and bushes) and has a fit of "
    "hacking coughs and head-shaking until the leaf flies out.\n\n"
    "- The colony: wild ones never fight each other. Attack one and it screeches - the whole colony mobs you from the "
    "air, diving and raking with their teeth. Come near their eggs or chicks and they put on the crest display at you "
    "and screech; stay, and they come for you. Otherwise it leaves players alone.\n\n"
    "- The snatch, mid-sized: it can only lift what is smaller than itself - a chicken, a rabbit, a frog, a cat, a "
    "fox, a hatchling or one of the smallest dinosaurs. Hungry, it swoops on one out in the open, carries it off in "
    "its toothed jaws and drops it from a height, then lands to feed. Never players, never anyone's pet.\n\n"
    "- It is prey itself: the big hunters on the ground take it if they catch it.\n\n"
    "Cannot be tamed, and it is no mount (the flying mounts: the Pteranodon and the big pterosaurs): lab-grown ones are wild too.")

HANDBOOK['raphus_rex'] = ('Raphus rex',
    "The DodoRex of ARK: Survival Evolved - a lab-made hybrid of the T. rex and the dodo: from a distance a T. rex, "
    "with a dodo's head and a huge hooked beak, and a coat of feathers over its back, neck and thighs (the face, the "
    "throat, the belly, the shins and the tail stay bare). Four colour schemes: ARK (brown, rusted gold in places), "
    "White Dodo, Slate (the real dodo's blue-grey) and Nightfall.\n\n"
    "Formula: T. rex + Dodo (hatch both first).\n\n"
    "- A lab-made killer: it attacks you and everything else it sees.\n\n"
    "- The crushing beak: a raised shield is wrenched aside (5 seconds before you can raise it again) and every bite "
    "grinds your armour down.\n\n"
    "- It hooks smaller prey - you included - on its beak and flings it over its shoulder.\n\n"
    "- The feather display: it puffs up its whole coat, spreads its stubby wings and rattles - small creatures run, and "
    "you know it is coming.\n\n"
    "- Its charge is clumsy: dodge it and it overshoots and stumbles - your moment.\n\n"
    "- A greedy dodo: drop an apple, a melon slice or berries and it may break off the chase to gobble them (it gets "
    "wise to the trick if you do it too often). It eats fruit and seeds as well as meat.\n\n"
    "- It swims like a T. rex, sees best straight ahead, struts and bobs its head like a pigeon, preens and dust-bathes.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['spinosaurus'] = ('Spinosaurus',
    "The great sail-backed river hunter of Jurassic Park III: longer than a T. rex, a little lighter, with crocodile "
    "jaws and big hooked thumb claws. Four colour schemes: Isla Sorna (the film), Kem Kem, Nile and Crimson.\n\n"
    "Formula: Baryonyx + Ravager + Axolotl.\n\n"
    "- A strong swimmer: it holds its breath for minutes and is in no hurry to leave the water. By day it walks to "
    "rivers and lakes and stalks along the banks.\n\n"
    "- The ambush: it sinks low in deep water, only its sail showing, and waits. Come to the bank and it creeps "
    "closer under the water, then bursts out at you.\n\n"
    "- Hungry, it catches fish and squid and swallows them on the spot.\n\n"
    "- It goes after every T. rex it hears or sees nearby and fights it to the end - a beaten rex gets a "
    "neck-snapping bite, as in the film. Bring a T. rex near one only if you want to watch.\n\n"
    "- Its claws pin smaller prey. It leaves most animals alone unless it is hungry or attacked.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['pteranodon'] = ('Pteranodon',
    "The great crested pterosaur of the Cretaceous seas - not a dinosaur, a flying reptile: a long toothless beak, a "
    "crest swept back from the skull (long on a male, short on a female) and about seven blocks of wing. Four colour "
    "schemes: Aviary (the films' look), Niobrara, Tern and Ember.\n\n"
    "Formula: Parrot + Phantom + Salmon.\n\n"
    "- It soars over its range, perches on cliffs, treetops and roofs, and on the ground walks on all fours on its "
    "folded wings. Wild ones live in colonies and never fight each other: attack one and the colony mobs you.\n\n"
    "- Fishing dives: hungry, it flies out over water and plunges to snatch fish from the surface.\n\n"
    "- The snatch (Jurassic Park III, Jurassic World): wild adults dive at your head - and, now and then, stoop on you "
    "out in the open, take you in their feet, carry you up in wide circles and drop you from a height. The fall never "
    "kills you (half a heart at worst), but it hurts; afterwards it leaves you alone for a while. Hit it, or press "
    "sneak again and again, to struggle free. Hungry, it does the same to farm animals: pigs, sheep, goats and calves "
    "in its feet, chickens and rabbits in its beak - carried up, dropped, and if the fall kills them it lands at the "
    "carcass and feeds, tearing and gulping (it eats the meat, it leaves the wool and the feathers).\n\n"
    "- Taming: a hatchling bonds with the player who hatches it. Win a grown one over with fish fed by hand (it "
    "leaves you alone while you hold a fish). A tamed one follows you - flying after you when you get far ahead - "
    "sits when you right-click it, defends you, and near water now and then fishes and brings you the catch. Fish "
    "heals it.\n\n"
    "- Riding: right-click a tamed adult with a saddle, then right-click it to climb on (sneak-right-click: sit). "
    "Jump to leap into the air (hold to charge the leap); in the air jump beats the wings. Look where to fly: up to "
    "climb, down to dive. Forward: wingbeats; let go to glide. Back: brake. Sprint while diving: a fast stoop. "
    "Sneak: come down (it lands before you get off). Its stamina (shown while you fly) runs down in the air, faster "
    "when climbing; out of breath it can only glide down. It recovers on the ground. It will never carry you into "
    "the water. Shears take the saddle off.")

HANDBOOK['quetzalcoatlus'] = ('Quetzalcoatlus',
    "The giant azhdarchid pterosaur of the very end of the Cretaceous (Texas, 68-66 million years ago) - the largest "
    "animal ever to fly, a flying reptile and not a dinosaur: about ten and a half blocks of wing, and on the ground as "
    "tall as a giraffe, with a dagger of a beak longer than a man and a long, stiff neck. Four colour schemes: Dominion "
    "(the film look: pale grey fuzz, black wings flushed orange, a blue crest), Northropi, Javelina and Lawsoni.\n\n"
    "Formula: Pteranodon + Phantom + Camel.\n\n"
    "- A stalker on the ground (as in Prehistoric Planet): it strides about on all four limbs on its folded wings "
    "like a giant stork, head down, picking off small animals - chickens, rabbits, foxes, cats, hatchlings and the "
    "smallest dinosaurs. One stab of the beak and it swallows them whole. It stalks players too.\n\n"
    "- The quad launch: it needs no run-up - it crouches, vaults off its arms and is airborne in one wingbeat.\n\n"
    "- Riding the thermals: on fine days over dry, warm ground it circles up a thermal with its wings held still, "
    "then glides off across country, often for well over a hundred blocks, before it comes down to hunt. Its range "
    "is centred on where it hatched.\n\n"
    "- Its airspace (Jurassic World Dominion, Chaos Theory): it treats fliers as rivals. Fly past it with an elytra "
    "or on a Pteranodon and it climbs after you, leads you and rams you - the elytra glide breaks off (the elytra is "
    "torn), a rider is thrown off the mount - and comes round for more until you are down. It snatches phantoms out "
    "of the night sky and swallows them.\n\n"
    "- Males meeting a rival put on the crest display: drawn up tall, beaks to the sky, wings mantled, then a sparring "
    "match of beak jabs until one walks away. A male shows his crest off to a female the same way. They never fight "
    "to the death.\n\n"
    "- The snatch: hungry, it stoops on a sheep, a pig, a goat, a calf - even a cow - out in the open, takes it in its "
    "enormous beak, carries it up in slow, heavy circles and drops it from a height, then lands at the carcass and "
    "feeds, stabbing, pulling and gulping with its beak raised like a stork. A player it is hunting gets the same: the "
    "fall never kills you (half a heart at worst). Hit it or press sneak again and again to struggle free.\n\n"
    "- It would rather fly than fight a big predator: bitten by one, it takes off and gets away.\n\n"
    "- Hatchlings can glide down from heights almost as soon as they hatch, as real pterosaurs could.\n\n"
    "Taming: hand-feed a wild one raw meat again and again until it trusts you (a youngster takes one meal); then right-click to make it sit or follow - it flies after you when you get far ahead. Put a saddle on an adult to ride it: jump to take off, look where to fly, forward to beat the wings, sprint in a dive (the Pteranodon's controls). Hatch it where there is room - "
    "it will not stay in a pen.")

LANG.update({
    'entity.prehistoricreborn.zhenyuanopterus': 'Zhenyuanopterus',
    'item.prehistoricreborn.zhenyuanopterus_spawn_egg': 'Zhenyuanopterus Spawn Egg',
    'block.prehistoricreborn.zhenyuanopterus_egg': 'Zhenyuanopterus Eggs',
    'variant.prehistoricreborn.zhenyuanopterus.jehol': 'Jehol',
    'variant.prehistoricreborn.zhenyuanopterus.kingfisher': 'Kingfisher',
    'variant.prehistoricreborn.zhenyuanopterus.heron': 'Heron',
    'variant.prehistoricreborn.zhenyuanopterus.ashfall': 'Ashfall',
    'jade.prehistoricreborn.zhenyuanopterus.colours': 'Colours: %s',
    'jade.prehistoricreborn.zhenyuanopterus.stamina': 'Flight stamina: %s%%',
    'jade.prehistoricreborn.zhenyuanopterus.fishing': 'Fishing (sweeping its jaws)',
    'jade.prehistoricreborn.zhenyuanopterus.floating': 'Sitting on the water',
    'jade.prehistoricreborn.zhenyuanopterus.perched': 'On its perch',
    'subtitles.prehistoricreborn.zhenyuanopterus.ambient': 'Zhenyuanopterus chatters',
    'subtitles.prehistoricreborn.zhenyuanopterus.call': 'Zhenyuanopterus calls',
    'subtitles.prehistoricreborn.zhenyuanopterus.roar': 'Zhenyuanopterus screeches',
    'subtitles.prehistoricreborn.zhenyuanopterus.threat': 'Zhenyuanopterus hisses',
    'subtitles.prehistoricreborn.zhenyuanopterus.attack': 'Zhenyuanopterus snaps its jaws',
    'subtitles.prehistoricreborn.zhenyuanopterus.hurt': 'Zhenyuanopterus squeals',
    'subtitles.prehistoricreborn.zhenyuanopterus.death': 'Zhenyuanopterus dies',
    'subtitles.prehistoricreborn.zhenyuanopterus.chick': 'Zhenyuanopterus chick cheeps',
})

HANDBOOK['zhenyuanopterus'] = ('Zhenyuanopterus',
    "Zhenyuanopterus longirostris (\"long-snouted\") - a boreopterid pterosaur of the Early Cretaceous lakes of "
    "Liaoning, China (the Yixian Formation, about 125 million years ago; named by Lu Junchang in 2010): a flying "
    "reptile with 3.5-4 metres of wing (about four blocks here), a 54 cm skull with a long, very low snout and some 170 "
    "long, close-set needle teeth - longest at the front, ten times the length of the smallest - that splay out past "
    "the jaws and interlock when they shut: a fish trap. A low rectangular crest rises halfway along the snout (taller "
    "on a male), a small one at the back of the skull; strong wings, weak legs, tiny feet. Four colour schemes: Jehol, "
    "Kingfisher, Heron and Ashfall.\n\n"
    "Formula: Pteranodon + Salmon + Frog.\n\n"
    "- The lake fisher: hungry, it goes to the nearest lake or river, wades into the shallows (or settles on the "
    "water), lowers its head until its open jaws are just under the surface and waits, still as a heron. Then the "
    "sweep: it swings its open jaws sideways through the water - the way a river dolphin feeds - and snaps the needle "
    "teeth shut. More often than not there is a fish or a tadpole in the trap; a real fish in reach is caught first. "
    "It swallows it with a toss of the head, then tries again, the next sweep the other way. Far from water, it flies "
    "off to find some.\n\n"
    "- At home on the water: it sits on the surface like a duck, wings folded along its sides, paddling with its "
    "little feet, and fishes from there.\n\n"
    "- The quad launch: it takes off from the ground or straight off the water with a spring off its folded wings and "
    "one big downstroke - in a burst of spray from the water. From a cliff top or a treetop it simply drops off and "
    "glides.\n\n"
    "- Strong wings, weak legs: it is clumsy on the ground and spends its time in the air, on the water and on "
    "perches. Toward evening it flies up to a cliff top or a treetop to roost and watch the water.\n\n"
    "- The snatch, for what it eats: a fish flapping on the bank, a frog or a tadpole out of the water - nothing "
    "bigger, never anyone's pet, never players.\n\n"
    "- With you: it never hunts players. Hit it and it takes to the air (a small attacker sometimes gets a nip of the "
    "needle teeth first); a big predator, a blast or a roar close by flushes it into the air. Come near its eggs and it "
    "gapes its fish trap of a mouth at you and hisses.\n\n"
    "Cannot be tamed and it is no mount: lab-grown ones are wild too.")

HANDBOOK['dimorphodon'] = ('Dimorphodon',
    "The little pterosaur of the Early Jurassic Dorset coast - not a dinosaur, a flying reptile (Mary Anning dug the "
    "first one out of the cliffs at Lyme Regis in 1828): a huge, deep \"puffin\" head, two kinds of teeth - long fangs "
    "at the front of its jaws, a row of small ones behind (its name means \"two-form tooth\") -, big hooked claws on "
    "hands and feet, a long stiff tail with a diamond-shaped vane, about a block and a half of wing. Four colour "
    "schemes: Aviary (the Jurassic World look), Puffin, Lias and Canopy.\n\n"
    "Formula: Parrot + Bat + Cod.\n\n"
    "- A climber: it goes up tree trunks, cliffs and walls and clings to them - on the side of a trunk, the face of a "
    "rock - watching the ground below. It roosts hanging on like that. On the ground it scrambles about on all fours "
    "on its folded wings.\n\n"
    "- Short, frantic flights: its wings are made for bursts, perch to perch, not for soaring. Flapping wears it out "
    "fast; it lands or clings to a perch to get its breath back. It launches best from height, and it rides in the "
    "wake of a flying Pteranodon, which costs it hardly anything.\n\n"
    "- A snap-feeder: bees, silverfish, endermites, frogs, tadpoles, rabbits, chicks and other little animals - and "
    "fish, snatched at the surface in a short dip from the bank or a perch over the water.\n\n"
    "- Three or more together go for you on sight - and any of them once you are hurt (half your health) or asleep; "
    "one or two on their own keep away from a healthy player.\n\n"
    "- The flock (Jurassic World's Main Street): attack one and its shrill cry brings every Dimorphodon around. The "
    "swarm dives at you again and again - bites and raking claws, feet-first tackles that knock you off balance, and "
    "now and then one lifts you clean off your feet before dropping you. They join in when a Pteranodon colony is "
    "mobbing something.\n\n"
    "- Nesting colonies (Camp Cretaceous): come near their eggs or chicks and they rear up and screech; stay, and the "
    "flock is on you. A parent backs off when a big animal steps in between.\n\n"
    "- The snatch, in miniature: it can only lift what is smaller than itself - a chick, a young rabbit, a kitten or "
    "a fox kit, a silverfish or an endermite, a stranded tadpole, a Microraptor, a Microceratus or a hatchling. Hungry, "
    "it swoops on one out in the open, carries it off - the smallest in its jaws, the heavier ones in its feet, "
    "flapping hard - and drops it from a height, then lands on the kill and worries at it. A grown chicken, rabbit, "
    "frog, cat or fox is too big for it: those it only pecks at on the ground. Never players, never anyone's pet.\n\n"
    "- Fragile: a hit while it is in the air - an arrow, a snowball - knocks it out of the sky, stunned for a moment "
    "(and it lets go of what it carries).\n\n"
    "- Most active at dawn and dusk; it rests through the middle of the day and the dead of the night.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['carnotaurus'] = ('Carnotaurus',
    "The horned \"meat-eating bull\" of ancient Patagonia: smaller than a T. rex, but one of the fastest of the big "
    "hunters. Four colour schemes: Toro (the film look), Pampas, Dusk and Marsh.\n\n"
    "Formula: Chicken + Goat + Wolf.\n\n"
    "- The charge: it squares up, snorts and paws the ground, then charges head-down in a straight line, smashing "
    "glass, fences and doors. The horns throw you and leave you dazed. It can't turn at speed: step aside at the "
    "last moment and it thunders past, skids and has to swing round. Run it into a stone wall and it staggers.\n\n"
    "- The chameleon skin (as in the novel): it blends into its surroundings while it stalks or lies in wait, and at "
    "night it vanishes where it stands. Listen for its breathing. Shine a light on it (a torch or lantern in your "
    "hand, looking at it) and its skin flickers wildly: its cover blown, it slinks away.\n\n"
    "- Hunting pairs: a male and a female pair up for life; when one finds prey or is attacked, the other comes.\n\n"
    "- Rivals of its own kind fight with their horns until one gives in. It always fights a T. rex.\n\n"
    "- It hunts at dusk and by night, sees well in the dark and sleeps through the middle of the day. Close behind "
    "you it follows your scent.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['rugops'] = ('Rugops',
    "The \"wrinkle face\" of Late Cretaceous Niger (about 95 million years ago): a small abelisaurid, about 5 m "
    "long, with a short, tall, deeply wrinkled face, rough armour-like skin over the snout and a row of seven pits down "
    "each side of its nose - perhaps the roots of a crest or of display skin. Its bite was weak; its discoverer, Paul "
    "Sereno, thought it may have been mostly a scavenger (Planet Dinosaur shows one living off a Spinosaurus' "
    "leftovers). Four colour schemes: Echkar, Vulture, Sahara and Tegama.\n\n"
    "Formula: Carnotaurus + Fox + Armadillo (hatch a Carnotaurus first).\n\n"
    "- A scavenger's nose: when anything dies within about 64 blocks, a hungry Rugops smells the blood and comes. It "
    "smells meat on the ground from 48 blocks and a wounded creature from 40 - and it can follow you by your blood.\n\n"
    "- The kill thief: a bigger predator feeding on its kill draws it in. It hangs back, shows its face, then dashes "
    "in, snatches a mouthful and runs off with it - the owner may chase it. A smaller predator it simply drives off "
    "the carcass.\n\n"
    "- The face display: the crest along its nose swells and its face and crest flush bright red (crimson, orange or "
    "blue, by colour scheme); it turns its head to show them and hisses. Small creatures scatter.\n\n"
    "- An opportunist: it attacks you on sight like the other carnivores - at once if you are hurt or unarmed and "
    "unarmoured, and it bites the wounded harder. If you are well armoured or armed and healthy it sizes you up: it "
    "keeps its distance, circles and growls, and comes in when you are hurt, turn your back, or another Rugops joins "
    "it. Hurt it badly while it hesitates and it gives up. It also takes injured animals even when it is not hungry.\n\n"
    "- Its bite is weak and its arms tiny; rivals of its own kind shove with their rough snouts until one gives in. It "
    "runs from the giant predators (to them it is prey).\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['allosaurus'] = ('Allosaurus',
    "The apex hunter of the Late Jurassic: smaller and leaner than a T. rex, with a rust-red horn in front of each "
    "eye and long arms armed with three big hooked claws. Four colour schemes: Fallen Kingdom (the film look), Big "
    "Rock (the short film's scarred animal), Morrison and Fern.\n\n"
    "Formula: Chicken + Wolf + Hoglin.\n\n"
    "- The hatchet bite: it stops, gapes its jaws impossibly wide, then slams the upper jaw down like an axe. The "
    "wound keeps bleeding (Laceration, worse with every bite); milk cures it. When it gapes, get out of the way.\n\n"
    "- Bleed and wait: after a hatchet bite on something bigger than itself it backs off and shadows its wounded "
    "quarry, following the blood trail, until the bleeding has worn it down - then it goes in again.\n\n"
    "- Loose groups: Allosaurus never fight their own kind on sight. When one starts a hunt or a fight, others nearby "
    "may join (a hungry one comes for a big meal, a fed one often doesn't). Together they take on sauropods, "
    "stegosaurs and other big plant-eaters that one alone leaves be; any hungry one goes for their young. They "
    "squabble over a kill, and the weaker one backs off.\n\n"
    "- The camp raid (Battle at Big Rock): hungry at night, it smells a lit campfire with people round it from far "
    "off and comes crashing in.\n\n"
    "- It knows when to give up: an arrow or bolt in the face, or a real beating (a parent defending its young), and "
    "it slinks back into the forest.\n\n"
    "- The stampede (Fallen Kingdom): burnt or caught in an explosion it bolts, and the others near it stampede too.\n\n"
    "- Badly hurt, it limps until it has healed (\"Big Al\"). It fights the Carnotaurus, the Ceratosaurus and the "
    "other big carnivores.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['metriacanthosaurus'] = ('Metriacanthosaurus',
    "The \"moderately-spined lizard\" of Late Jurassic England (the Oxford Clay of Dorset, ~160 million years ago): an "
    "8-metre cousin of the Allosaurus and of China's Yangchuanosaurus, with a deep, blunt skull, a knobbly crest up "
    "its snout and a boss over each eye, and spines on its back about one and a half times as tall as its vertebrae - a "
    "low ridge, a hump, from the shoulders down the root of the tail. Jurassic Park kept its embryo in cold storage, "
    "Jurassic World exhibited it, and Jurassic World Evolution made it a park favourite. Four colour schemes: Woodland, "
    "Vivid, Coastal and Taiga.\n\n"
    "Formula: Allosaurus + Fox + Goat.\n\n"
    "- Highly aggressive: it comes for you as soon as it sees you.\n\n"
    "- The ridge display: it turns side-on, raises the ridge along its back - flushed red - and hisses. Small creatures "
    "scatter, and a smaller predator squaring up to it backs down. It is a warning: the attack follows.\n\n"
    "- Territorial, alone or in pairs: it settles a home range and shares it only with a mate. Another adult of its "
    "kind that comes in is met with the display and a head-shoving contest - skull to skull, shove after shove, until "
    "one gives way and is driven out (a contest, not a fight to the death). At dusk it calls from its range.\n\n"
    "- The forest ambush: under the trees it creeps up on prey that hasn't seen it and leaps on it from cover - a "
    "heavy blow that bowls the quarry over. Out in the open it is far easier to see coming.\n\n"
    "- A night hunter: it hunts from dusk through the night, sees well in the dark, and rests through the middle of "
    "the day - that is the time to walk past its forest.\n\n"
    "- It fights the other big carnivores.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['ceratosaurus'] = ('Ceratosaurus',
    "The horned hunter of the Late Jurassic rivers, smaller than the Allosaurus it lived beside: a tall, blade-like "
    "horn on its snout, a hornlet over each eye, enormous blade teeth, stubby four-fingered arms, a row of bony plates "
    "down its back and a deep, crocodile-like tail. Four colour schemes: Fallen Kingdom (the film look), Camp "
    "Cretaceous (the series' red head and yellow, black-barred body), Riverbank and Lourinha.\n\n"
    "Formula: Chicken + Fox + Hoglin.\n\n"
    "- The water ambush (it hunted fish and crocodiles in real life): hungry, it slips into a river or lake and lies "
    "low, only its eyes and horn above the water. Whatever comes to the bank or into the water near it gets an "
    "explosive lunge, and its first bite out of the water strikes harder.\n\n"
    "- A strong swimmer: it swims nearly as fast as it walks, holds its breath a long time, catches fish and squid, "
    "and follows you into the water. Hand-feed it raw fish.\n\n"
    "- The blade teeth: its bites often leave a bleeding wound (Laceration); milk cures it.\n\n"
    "- The bony plates down its back take the edge off blows from behind and from above.\n\n"
    "- The Allosaurus is its great rival: it tosses its horn before a fight, and a hungry one challenges a feeding "
    "Allosaurus for its kill - but backs down from a stronger one.\n\n"
    "- Jurassic Park III: it is afraid of the Spinosaurus. One seen or smelled nearby and it quietly leaves (the "
    "Scorpios rex scares it off too).\n\n"
    "- Fallen Kingdom: it never goes near lava, and gives up a quarry standing by it. Burnt or caught in a blast, it "
    "stampedes, and the others of its kind with it.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['herrerasaurus'] = ('Herrerasaurus',
    "One of the very first dinosaurs, from the Late Triassic of Argentina (about 231 million years ago): a lean, "
    "agile hunter bigger than a raptor but smaller than an Allosaurus, with a long, low skull, a flexible lower jaw, "
    "long grasping arms with three hooked claws and long runner's legs. Four colour schemes: Telltale (the red, "
    "striped animal of Jurassic Park: The Game), Ischigualasto, Woodland and Nightstalker.\n\n"
    "Formula: Chicken + Fox + Cat.\n\n"
    "- The ambush: hungry, it slips into thick cover - a forest, tall undergrowth - or, at night, any dark place, "
    "crouches low and waits. Whatever wanders past gets a burst out of hiding and a pounce; that first bite strikes "
    "harder.\n\n"
    "- The pounce: it leaps at its quarry across open ground, and up onto the ledge you climbed to.\n\n"
    "- The jaw grip: a joint half way along its lower jaw let it flex round struggling prey. A bite or a pounce that "
    "lands on something its size or smaller clamps on: the prey is pinned and bitten again and again. Hit it hard "
    "to break free.\n\n"
    "- The hooked hand claws often leave a bleeding wound (Laceration); milk cures it.\n\n"
    "- A night hunter: its big eyes see well in the dark, so darkness hides you much less from it. It rests through "
    "the middle of the day and hunts from dusk to dawn - silently.\n\n"
    "- Tough on prey of all kinds: animals, the small dinosaurs, and plant-eaters up to its own size, like a "
    "Gallimimus.\n\n"
    "- A loner: it hunts alone and never shares. Two strangers fight until one gives in and slinks off (a fossil "
    "Herrerasaurus skull carries the bite marks of another). The big predators hunt it, and it runs from them.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['proceratosaurus'] = ('Proceratosaurus',
    "One of the oldest tyrannosaurs - a distant cousin of the T. rex - from the Middle Jurassic of England (about 166 "
    "million years ago; known from a single skull found at Minchinhampton, Gloucestershire). Small and light: about 3 "
    "metres long and no heavier than a big dog, with a long, low skull, very large nostrils under a crest on its nose, "
    "stout D-shaped front teeth and a light coat of filament fuzz. Four colour schemes: Cotswold, Oolite, Fernbrake and "
    "Firecrest.\n\n"
    "Formula: Chicken + Fox + Parrot.\n\n"
    "- The scissor bite (Jurassic World: The Game): its long, slender jaws snap twice - a bite that lands is followed at "
    "once by a second, quick snap.\n\n"
    "- A glass cannon: it bites hard for its size, but it is frail.\n\n"
    "- Agile: it leaps across gaps and up ledges, and leaps at its quarry.\n\n"
    "- Small groups: they never fight each other. One that finds prey calls, and up to three others join the hunt. "
    "Alone it leaves a healthy player be - a group of three does not; and if you are hurt or "
    "asleep, even one will come for you.\n\n"
    "- The crest display: before it takes on a player or a bigger animal it stops, holds its head high and bobs it, "
    "hissing, while its nasal crest flushes red - and its group shows off with it. A pair courts the same way, with "
    "their mate calls.\n\n"
    "- Wary: it keeps watch for the big predators even while it hunts. One that comes close makes it break off, "
    "give the alarm and run - the whole group with it.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['guanlong'] = ('Guanlong',
    "Guanlong wucaii, the \"crowned dragon\" (\"multicoloured\", after the badlands of Wucaiwan in Xinjiang, China, where it "
    "was found): one of the earliest tyrannosaurs, from the Late Jurassic, about 160 million years ago - some 90 million "
    "years before T. rex. A small, light hunter about 3 m long (here ~3.3 blocks, the hips under a block up) with long "
    "legs, long arms with three fingers (later tyrannosaurs lost one), a coat of simple filament feathers - and a tall, "
    "thin crest along its snout, as fragile as paper and full of air spaces: for show. Four colour schemes: Wucaiwan "
    "(rust and cream, a scarlet crest), Shishugou (drab woodland grey-brown, a blue crest), Crowned Dragon (near black "
    "flecked with gold, a crimson crest) and Steppe (pale buff with dark rosettes, an orange crest); a hatchling takes "
    "a parent's - and has only a small crest, like the young one found with the adult.\n\n"
    "Formula: Chicken + Parrot + Wolf.\n\n"
    "- The crest display: it shows its crest side-on, bobbing its head, and the crest flushes bright with blood. It "
    "flares it at you, or at a big animal, before it attacks.\n\n"
    "- Rivals and courtship: two grown males from different families settle it by display - two or three bouts, "
    "side by side - and the lesser crest (a smaller or weaker animal, or a cracked crest) gives way and walks off. "
    "Between near equals it can come to blows: bites only, until one gives in. A male courts a grown female the "
    "same way; if she likes his crest they pair up and start a family.\n\n"
    "- The fragile crest: it never head-butts. A heavy blow can crack the crest - it sits askew and loses every duel "
    "until it heals, a few days later.\n\n"
    "- Families: the pair and their young keep together (the adult and the young Guanlong were found together). One "
    "that finds prey calls, and its grown family within 32 blocks joins the hunt; hurt one - or its young - and the "
    "whole family comes for you.\n\n"
    "- An agile small hunter: fast, it leaps at its quarry from up to 8 blocks (onto ledges too), clutching with its "
    "long three-fingered hands, and leaps gaps. It hunts chickens, rabbits and the smallest dinosaurs. It attacks a "
    "player only as a family (or when you are badly hurt or asleep) - alone, it fights only if you hit it.\n\n"
    "- Wary of sauropods: it keeps out from under the feet of a walking sauropod (in the Shishugou 'death pits', "
    "small dinosaurs - Guanlong among them - drowned in the mud of giant footprints).\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['majungasaurus'] = ('Majungasaurus',
    "The top predator of Late Cretaceous Madagascar (about 70 million years ago): a stocky abelisaurid 6-7 metres "
    "long, a cousin of the Carnotaurus but built quite differently - a short, tall, broad skull with rough, fused "
    "nasal bones and a single rounded horn on its forehead, small eyes under a heavy brow, a thick neck, a long, "
    "deep body on short, stout legs, and arms so tiny their fingers could not even move. Four colour schemes: "
    "Evolution (the grey-brown, white-scuted animal of the Jurassic World Evolution games), Maevarano (with a red "
    "flush on its face and horn), Tsingy and Mahajanga.\n\n"
    "Formula: Carnotaurus + Goat + Hoglin.\n\n"
    "- Bite and hold: its short, broad skull and strong neck killed the way a big cat does. A bite clamps on and it "
    "does not let go: something your size is pinned in its jaws and worried, again and again; something bigger - a "
    "young sauropod, a duck-bill - is held on to at the flank, slowed and bleeding. Hit it hard to break free.\n\n"
    "- The ambush: built for strength, not speed, it lies in wait in thick cover and bursts out at whatever passes. "
    "That first bite strikes harder - and holds. It gives up a long chase.\n\n"
    "- A cannibal: it is the only dinosaur with direct proof - its own tooth marks on the bones of its kind. A hungry "
    "one hunts the young and the wounded of other families, and when it is starving any stranger of its kind. It "
    "comes to eat the dead of its kind. Parents defend their young, and the young keep away from strange adults.\n\n"
    "- The horn display: it lowers its head, shows the horn on its forehead and nods it at a rival, then shoves with "
    "it - the horn was hollow, for show and shoving, not goring. Two that are not hungry settle it this way: the "
    "weaker gives way. A hungry one fights to the death.\n\n"
    "- A sauropod hunter: hungry, it takes on young and small sauropods (its bite marks are on Rapetosaurus bones).\n\n"
    "- A meat-eater: it hunts you on sight. Keep out of thick cover where one lives.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['smilodon'] = ('Smilodon',
    "The sabre-toothed cat - not a dinosaur but a MAMMAL, the big cat of the Ice Age Americas (Smilodon fatalis of "
    "the Rancho La Brea tar pits, S. populator of the South American pampas): about a metre at the shoulder, built like "
    "a bear-cat, with huge flattened sabre canines, massive fore limbs and a short bobbed tail. Ice Age's Diego, Walking "
    "with Beasts' Half Tooth. Four coats: Diego (Ice Age), La Brea, Pampas and Glacier (a pale winter coat).\n\n"
    "Formula: Ocelot + Wolf + Polar Bear.\n\n"
    "- Born in the lab: a mammal lays no eggs, so the lab grows the cub as an embryo in an EMBRYO POD - an artificial "
    "womb of warm amber fluid in an egg-shaped shell. It develops and hatches like an egg (the pod splits and the cub "
    "climbs out); a breeding pair leaves a pod at its den the same way.\n\n"
    "- The ambush: hungry, it slips into tall grass, bushes or the forest edge - the dark at night, or a snowfield in "
    "its pale coat - lies flat and waits. Whatever passes gets a burst from cover and a pounce; that first bite strikes "
    "harder. It hunts from a low stalk, belly to the ground.\n\n"
    "- Pin, then stab: it wrestles prey up to about twice its size to the ground with its fore limbs and holds it "
    "there; then the sabres go in - a huge killing bite to the throat and a deep bleeding wound (milk cures it). Hit "
    "it hard to break free first.\n\n"
    "- Fragile sabres: a stab into armour (heavy armour, an Ankylosaurus) can snap one - a Half Tooth stabs weaker and "
    "gives in to rivals sooner.\n\n"
    "- Prides: pridemates join each other's hunts and take on big game together - a horse, a camel, an adult "
    "plant-eater bigger than any one of them. They share the kill, defend a wounded pridemate and guard it while it "
    "heals (the healed injuries in the La Brea fossils say real ones did), and roar together at dusk. Strange adult "
    "males are rivals: they fight until one gives in.\n\n"
    "- A big-game hunter: horses, cows, camels, llamas, goats, the calves of the plant-eaters.\n\n"
    "- Cold-adapted: it heals as it rests in the cold and never freezes; a hot desert or savanna day wears it out.\n\n"
    "- Ice Age: name one Diego (a name tag) and it never hunts players.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['suchomimus'] = ('Suchomimus',
    "The \"crocodile mimic\": a big fish-eating spinosaurid from the Early Cretaceous river deltas of Niger (about 120 "
    "million years ago) - longer than a Baryonyx, smaller than a Spinosaurus, with a very long, low crocodile snout full "
    "of about a hundred hooked teeth, powerful arms with a huge sickle-shaped thumb claw and a low ridge along its back. "
    "Four colour schemes: Chaos Theory (the series' orange, leopard-spotted animal with its lime-green belly), Tenere, "
    "Delta and Slate.\n\n"
    "Formula: Baryonyx + Cod + Frog.\n\n"
    "- Fishing: it wades in, stands motionless over the water like a heron, then snaps the fish out sideways with its "
    "long jaws, holds it up and swallows it. Feed it raw fish by hand. (A pufferfish makes it sick.)\n\n"
    "- The water's edge: by day it stands in the shallows at the bank and watches. Whatever comes down to the water - an "
    "animal on the bank, you wading in - gets the crocodile snap: a sudden surge and a bite from several blocks away that "
    "grips and drags its victim toward the water, or under it.\n\n"
    "- A swimmer: it swims nearly as fast as it walks and holds its breath a long time - water is no escape.\n\n"
    "- Its sickle thumb claws leave a bleeding wound (Laceration); milk cures it.\n\n"
    "- Fish first; animals and the smaller dinosaurs when it is hungry.\n\n"
    "- The other big predators are its rivals - the Baryonyx above all: they fish the same rivers. But it gives way to "
    "a Spinosaurus: head low, it backs off and leaves the river to it, and only fights one when it is cornered. The "
    "Ceratosaurus keeps away from it.\n\n"
    "- Never fights its own kind: they share the river.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['oviraptor'] = ('Oviraptor',
    "A small, feathered, bird-like omnivore: peaceful unless provoked, and an egg thief. Males carry a big red casque "
    "and a bright blue face; females a smaller, duller crest.\n\n"
    "Formula: Chicken + Parrot.\n\n"
    "Wild:\n\n"
    "- It never picks a fight, but pecks and claws back at whatever hurts it; the flock mobs the attacker together. "
    "A big predator in sight gets the alarm call and the whole flock runs.\n\n"
    "- It snaps up dropped eggs, pesters chickens until one drops an egg, and raids turtle nests and other "
    "dinosaurs' eggs.\n\n"
    "- A pair lays a clutch in a twig nest and broods it (mostly at night). Come within 6 blocks and you get the threat "
    "display - arms and feathers fanned, a hiss. Keep coming and a wild one pecks you; creatures "
    "that keep coming are attacked.\n\n"
    "As a pet (tame it with eggs, about 1 in 3):\n\n"
    "- It follows you, sits or wanders at your word, defends you and never turns on you. It brings you the eggs it "
    "finds, and now and then drops a feather.\n\n"
    "- You are never a threat to it: it never warns you off, hisses at you or runs from you - nor from your mount, "
    "your other pets, your team or the eggs you throw. It greets you with a chirp when you come back to it.\n\n"
    "- A tamed pair broods only with you close by. You can walk up to the nest and take the eggs: it chirps at you "
    "instead of the display. Other players still get the warning, but never its beak. The chicks are yours.")

HANDBOOK['compsognathus'] = ('Compsognathus',
    "The \"compy\" of The Lost World: a chicken-sized hunter about a metre long, most of it neck and tail - one of the "
    "smallest dinosaurs. Four colour schemes: Lost World (the film's green and yellow), Solnhofen, Canjuers and Russet.\n\n"
    "Formula: Chicken + Rabbit + Silverfish.\n\n"
    "Wild:\n\n"
    "- Alone or in a pair it is timid: it runs if you come close, and watches you from a distance with its head cocked.\n\n"
    "- Three or more are bold: they swarm you. Once you are hurt (half your health), asleep or stuck, even a lone one "
    "goes for you. Hurt one and the whole pack comes for you.\n\n"
    "- Feed one from your hand and it calls the rest to beg. Keep holding food out with four of them round your feet "
    "and they start to nip.\n\n"
    "- Quick nips and hops back, little leaps at your legs; each compy biting you makes the others bolder. The bite "
    "carries a mild venom: you are slowed, then weak and dizzy.\n\n"
    "- A scavenger: it eats meat and rotten flesh lying around and picks at a big predator's kill; it snaps up insects "
    "in the grass and hunts silverfish, endermites, rabbits and chicks. It steals shiny things - nuggets, ingots, gems, "
    "compasses, clocks - and runs off with them. A big predator close by sends the pack running.\n\n"
    "As a pet (tame it with raw chicken or rabbit):\n\n"
    "- Fetching: it picks up items lying about (loot from a fight, anything you left) and brings them to your feet.\n\n"
    "- Sentinel: a monster - or a hunting dinosaur - coming for you gets an alarm chirp, a warning on your screen, and "
    "glows for a few seconds.\n\n"
    "- A pack of tamed compys all go for whatever attacks you or whatever you attack.\n\n"
    "- It sits, follows or wanders at your word, eats meat and rotten flesh, and two of yours fed raw chicken breed.")

HANDBOOK['microraptor'] = ('Microraptor',
    "The four-winged dinosaur of the Early Cretaceous forests of Liaoning, China: a crow-sized dromaeosaur about 80 cm "
    "long, most of it tail, with long flight feathers on its arms AND its legs and a frond of feathers at the tail tip. "
    "Its fossil feathers keep their colour: glossy, iridescent black, like a crow's or a starling's. Four colour "
    "schemes: Dominion (the film's: jet black with a blue-violet sheen), Jehol (the fossil colour: black with a "
    "starling's green-purple sheen), Barred and Rufous.\n\n"
    "Formula: Chicken + Parrot + Bat.\n\n"
    "Wild:\n\n"
    "- A glider, not a flier: it can't take off from the ground, but it never just falls. Off a branch or a ledge it "
    "spreads all four wings and glides down, slow and shallow, steering where it wants to go - and no fall ever "
    "hurts it. From up high it launches itself at its prey and strikes it as it lands, harder than a bite.\n\n"
    "- A climber: it runs straight up tree trunks, cliffs and walls, and scrambles up through the leaves. At night "
    "it climbs the nearest tree and roosts on top.\n\n"
    "- It hunts small prey: fish in the shallows (its front teeth point forward, for grabbing them), frogs, rabbits, "
    "chicks, bats, silverfish and endermites; it eats fish and meat lying about.\n\n"
    "- A magpie, drawn to light (Jurassic World Dominion): it steals shiny things lying about, and at night it goes to "
    "lanterns, torches and campfires to peer and peck at them. It can knock a lantern down - and what the lantern "
    "falls on may catch fire. Keep lanterns away from wood near them.\n\n"
    "- Wary: one or two keep their distance from you (hold out a fish and one comes to look), and run - up a tree if "
    "they can - from big predators. Three or more together - or any of them once you are hurt or asleep - come for "
    "you.\n\n"
    "As a pet (tame it with raw cod or salmon):\n\n"
    "- On your shoulder: following you, it hops up onto your shoulder like a parrot. Sneak to put it down (it waits a "
    "while before hopping back up); it gets down by itself when you swim, sleep, ride or fight.\n\n"
    "- The parachute: if you fall with it on your shoulder, it spreads its wings and you glide gently down (Slow "
    "Falling) - no fall damage.\n\n"
    "- The scout: from your shoulder (or perched up high near you) it spots monsters hidden from you - behind walls, "
    "round corners, in the dark - chirps a warning and marks them (they glow).\n\n"
    "- It brings you the fish it catches, feathers and shiny things it finds, and glides down after you when you jump "
    "off something.\n\n"
    "- It sits, follows or wanders at your word, and two of yours fed raw fish breed.")

HANDBOOK['protoceratops'] = ('Protoceratops',
    "The small ceratopsian of the Late Cretaceous Gobi Desert (the Flaming Cliffs of Mongolia): about 2 blocks long "
    "and the size of a sheep, with a big head, a hooked parrot beak, bony flares on its cheeks and a broad frill - "
    "bigger and more upright in males (Jade shows the sex). It is known from hundreds of skeletons, hatchlings to old "
    "adults, and from the most famous fossil of all: the Fighting Dinosaurs, a Protoceratops and a Velociraptor "
    "buried locked in combat, the raptor's arm still clamped in its beak. Four colour schemes: Flaming Cliffs (red "
    "ochre, eye-spots on the frill), Gobi (pale dune sand), Tugrik (dusky, a crimson-flushed frill) and Saxaul "
    "(olive).\n\n"
    "Formula: Chicken + Armadillo + Rabbit.\n\n"
    "Wild:\n\n"
    "- Peaceful: it crops tough, dry plants - dead bushes and the tops of cacti first, then berry bushes, ripe crops, "
    "ferns and grass - and eats plant food lying about.\n\n"
    "- Nesting colonies: wild ones keep together; a pair buries a clutch of soft, leathery eggs in a mound of sand "
    "(eggs on sand hatch sooner), and the colony's adults gang up on whatever hurts one of them or their young. From "
    "a big predator they honk the alarm and run.\n\n"
    "- Fierce against raptors: it does not run from a Velociraptor (or a Microraptor). A raptor coming for it, its "
    "colony or its young gets the frill display - head down, frill turned to face it, a hiss - and most back off; "
    "the rest are charged.\n\n"
    "- The beak lock (the Fighting Dinosaurs): a raptor that fights it may get its arm caught in that beak. It clamps "
    "on and holds - the raptor pinned and slowed, bitten again every second - until it tears free with a broken bone "
    "and limps off. Its bite is strong against raptors.\n\n"
    "As a pet (tame it with a dead bush, cactus or beetroot):\n\n"
    "- The guard: a sturdy little bodyguard. Monsters and raptors that come for you get squared up to and charged; "
    "raptors often back off from it altogether.\n\n"
    "- The digger: following you over sand, red sand or gravel, now and then it stops and digs with its shovel-clawed "
    "hands and brings you what it turned up - old bones, flint, clay, gold nuggets (more in red sand), now and then "
    "a pottery sherd, an emerald, gold, a diamond... the Gobi's griffin legend may have begun with its skulls, found "
    "by gold miners.\n\n"
    "- The excavator: it sniffs out suspicious sand and gravel near you, digs it out as a brush would, and brings you "
    "the find.\n\n"
    "- It sits, follows or wanders at your word, and two of yours fed their favourite plants breed.")

HANDBOOK['hypsilophodon'] = ('Hypsilophodon',
    "A small, fast plant-eater of the Early Cretaceous Isle of Wight (the Wessex Formation): about 2 blocks long, most "
    "of it a stiff tail held straight out, the hips at your knee, long runner's legs. A short horny beak with little "
    "peg teeth behind it, cheeks over its tooth rows (it chewed its food, which few reptiles do) and a big eye. Four "
    "colour schemes: Jurassic World (dark red and amber, with a shaggy feather coat), Wessex, Dappled and Slate.\n\n"
    "Formula: Chicken + Rabbit + Goat.\n\n"
    "Wild:\n\n"
    "- A herbivore: it never hunts. It crops ferns (its favourite), grass and flowers, grubs up roots and eats berries "
    "and fallen fruit - and chews every mouthful a long time. Hungry ones raid farms: ripe carrots, potatoes, beetroots "
    "and berry bushes.\n\n"
    "- The herd keeps watch: one of a herd always stands tall on lookout while the others feed (the duty goes round; "
    "the lookout stays awake at night), and it sees much further than they do. Whoever spots a predator, a monster or "
    "a player running at them honks the alarm - and the whole herd bolts.\n\n"
    "- The zig-zag sprint: running for its life it cuts sharply left and right, bounding like a hare - a blow aimed at "
    "it in the middle of a cut may miss altogether. It is very fast and turns on the spot.\n\n"
    "- Timid: it runs from anyone walking up to it. Sneak up slowly, or hold out sweet berries or carrots - then it "
    "stays and peers at you.\n\n"
    "- Prey for every hunter; it only kicks back when cornered alone.\n\n"
    "As a pet (tame it with sweet berries or carrots):\n\n"
    "- The running mate: sprint with it at your side and its pace is catching - you get Speed.\n\n"
    "- The forager: now and then it scratches in the soil and brings you a root it dug up: a carrot, a potato or a "
    "beetroot.\n\n"
    "- The pathfinder: show it a compass and it leads you home to your bed (or the world spawn); a lodestone compass, "
    "to its lodestone; a recovery compass, to where you died. It runs ahead, waits and calls for you to catch up, and "
    "tells you how far there is to go. Show it the compass again to stop it.\n\n"
    "- It honks an alarm when a big predator comes near you.\n\n"
    "- It sits, follows or wanders at your word, and two of yours fed sweet berries or carrots breed.")

HANDBOOK['othnielia'] = ('Othnielia',
    "Othnielia rex - today often Othnielosaurus consors (O. C. Marsh's \"Nanosaurus rex\" of 1877; the name honours "
    "Marsh) - a small, swift plant-eater of the Late Jurassic Morrison Formation, 155-148 million years ago: about 2 "
    "blocks long, most of it a long, thin tail, the hips at your knee, 20-30 kg. A small head with a horny beak and "
    "leaf-shaped cheek teeth, short arms with short, broad hands, long runner's legs. In Walking with Dinosaurs (Time "
    "of the Titans) little herds dodge round the Diplodocus' feet - \"a warning system for the sauropods\"; in The "
    "Ballad of Big Al they follow a Stegosaurus and pick up the plants it leaves. Four colour schemes: Time of the "
    "Titans, Fern Savanna, Gallery Forest and Garden Park.\n\n"
    "Formula: Hypsilophodon + Rabbit + Parrot.\n\n"
    "Wild:\n\n"
    "- The giants' shadow: a herd keeps near the sauropods (and the Stegosaurus), feeding round their feet on ferns, "
    "grass and the seeds and leaves the giants knock loose as they trample and push through the trees.\n\n"
    "- Never trodden on: a giant walking over it and it hops aside.\n\n"
    "- The sentinel: one of the herd always stands tall and watches while the others feed (the duty goes round; it "
    "stays awake at night). Whoever spots a hunter shrieks the alarm - the herd bolts, and the giants nearby hear it "
    "too: the sauropods turn to face the hunter, the timid plant-eaters run.\n\n"
    "- Running for its life it zig-zags - a blow in the middle of a cut may miss - and makes for the giants' legs.\n\n"
    "- Shy: it runs from anyone walking up to it. Sneak up, or hold out ferns or wheat seeds.\n\n"
    "As a pet (tame it with ferns or wheat seeds):\n\n"
    "- The lookout: a monster or hunting dinosaur coming within 24 blocks of you gets its alarm, a warning on your "
    "screen and a glow.\n\n"
    "- The giants' warning system: the plant-eaters imprinted on you, within 32 blocks, answer its alarm - the big "
    "ones turn on the threat, the timid ones run.\n\n"
    "- The night watch: while you sleep near it, it stands awake by your bed, and wakes you if a monster comes.\n\n"
    "- It sits, follows or wanders at your word, and two of yours fed ferns or wheat seeds breed.")

HANDBOOK['microceratus'] = ('Microceratus',
    "The smallest of the horned dinosaurs: a ceratopsian about 60 cm long from the Late Cretaceous of the Gobi, running "
    "on two long legs, with a hooked parrot's beak, cheek bosses and a little frill. Found in 1953 as Microceratops - but "
    "a wasp already had that name, so in 2008 it became Microceratus. In Jurassic World herds of them scampered through "
    "the jungle and the Gyrosphere valley; they ate from visitors' hands on the Cretaceous Cruise, and took their litter "
    "for food. Four colour schemes: Jurassic World (the film's slate blue with a yellow belly, dark spots and a mustard "
    "frill), Ember (the film's other look: a red-and-yellow head fading into a green body), Gobi and Fern.\n\n"
    "Formula: Chicken + Rabbit + Cat.\n\n"
    "Wild:\n\n"
    "- Skittish herds that call to each other all the time. Walk or run at them and the whole herd scatters - every one "
    "its own way, squeaking - and they dive into tall grass, ferns, bushes and flowers and keep still. Hidden like that, "
    "a hunting predator can't pick them out until it is almost on top of them. Sneak up slowly and they let you come "
    "close.\n\n"
    "- Very fast and nimble: it darts, jinks and turns on the spot.\n\n"
    "- A plant-eater: it crops ferns, grass and flowers with its beak and strips ripe berry bushes; it snaps up food you "
    "leave lying about - bread, cookies, apples, berries.\n\n"
    "- Prey for every hunter here. It only stands up to something its own size; anything bigger, it runs from.\n\n"
    "As a pet (sneak up and hand-feed it sweet or glow berries):\n\n"
    "- Forager: following you, it stops to sniff the air, then trots off to a ripe berry bush, glow berries, a mushroom "
    "- or now and then a wild flower - nearby, picks it and brings it to your feet.\n\n"
    "- Early warning: it hears and smells monsters and hunting dinosaurs long before you see them (28 blocks): an alarm "
    "squeak, which way and how far the danger is on your screen, and a burst of speed for you to get away.\n\n"
    "- The decoy: it won't fight what attacks you - it runs rings round it, chirping and dodging most of its blows, and "
    "the monster soon turns on the little pest instead of you. Two or more of them nearly always draw it off.\n\n"
    "- It sits, follows or wanders at your word, eats plant food, and two of yours fed berries breed.")

HANDBOOK['gallimimus'] = ('Gallimimus',
    "The ostrich dinosaur of the Late Cretaceous: about 6 blocks long, a small toothless beak, big eyes on the sides of "
    "its head and very long legs - the fastest runner here, far faster than a sprinting player. Four colour schemes: "
    "Nublar (the films), Nemegt and Ostrich (feathered, like the real animal) and Gobi.\n\n"
    "Formula: Chicken + Horse + Rabbit.\n\n"
    "- Peaceful: it grazes and browses low leaves, eats seeds, berries, crops and eggs lying about, and snaps up "
    "silverfish and endermites. Feed it seeds, wheat or berries by hand.\n\n"
    "- Flocks: up to 16 keep together behind the oldest adult. The first to spot a hunter honks the alarm and the "
    "whole flock bolts - and turns together, like a flock of birds: when the leader swerves, they all swerve "
    "(\"They're flocking this way!\").\n\n"
    "- The stampede: a running flock bowls over whatever stands in its way and leaps logs, fences and walls up to "
    "two blocks high - hide behind one. Explosions, a predator's roar, fire and lava set it running too.\n\n"
    "- Prey: every big hunter takes Gallimimus when it is hungry; a T. rex snatches one from the flock and shakes "
    "it.\n\n"
    "- Ride a horse, a minecart or a boat past a flock - or sprint - and it races alongside you for a while (Jurassic "
    "World's Gyrosphere valley).\n\n"
    "- Hit one up close and it may kick before it runs.\n\n"
    "- Chicks imprint on whoever hatches or first feeds them and follow them about.\n\n"
    "Cannot be tamed.")

HANDBOOK['triceratops'] = ('Triceratops',
    "The three-horned face of the Late Cretaceous and the first plant-eater here: about 10 blocks long and very hard "
    "to bring down. Four colour schemes: Nublar (the films), Hell Creek, Prairie and Slate.\n\n"
    "Formula: Chicken + Cow + Goat.\n\n"
    "- Peaceful: it grazes grass, ferns, flowers and berry bushes - and your ripe crops and hay bales. Feed it wheat, "
    "hay or berries by hand.\n\n"
    "- Herds: the oldest adult leads and the others keep with it; calves follow their mother.\n\n"
    "- Territorial: come within about 12 blocks (more with calves about) and it turns to face you, frill up, "
    "bellowing and pawing the ground. Back off slowly - sneaking helps. Keep coming and it charges: a head-down "
    "rush that smashes fences and glass, and horns that throw you. Step aside: it can't turn mid-charge.\n\n"
    "- It fights back, and defends its calves and its herd ferociously. A predator gets the horns if it comes "
    "close; calves run in among the adults. A hungry T. rex takes a calf, or a lone or weak adult.\n\n"
    "- Rival males flare their frills and lock horns until one gives way.\n\n"
    "- Lilac poisons it (as in Jurassic Park): it lies down, breathing hard, for a few minutes. A bucket of milk "
    "cures it.\n\n"
    "- Calves: a calf imprints on whoever hatches it or first feeds it - it follows them about and loves being "
    "petted (empty hand). Grown up, it never charges them and comes to their defence.\n\n"
    "Cannot be tamed: it is far too big.")

HANDBOOK['sinoceratops'] = ('Sinoceratops',
    "The Chinese horned face of the Late Cretaceous (Shandong): the only centrosaurine known from Asia, between a "
    "Styracosaurus and a Triceratops in size - about 8 blocks long. A short, stout nasal horn, and a frill pierced by "
    "two openings and crowned with ten short hornlets curling forward over it. In Fallen Kingdom it licks the paralysed "
    "Owen, fights free of a Carnotaurus and flees the eruption; in Camp Cretaceous a herd stampedes from the Scorpios "
    "rex. Four colour schemes: Nublar (Fallen Kingdom: forest green, the frill ringed orange and white), Wangshi, "
    "Loess and Dusk; a calf takes a parent's.\n\n"
    "Formula: Triceratops + Mooshroom + Goat (needs a hatched Triceratops's DNA).\n\n"
    "- Peaceful: it grazes and browses low - grass, ferns, flowers, bushes and leaves up to 2 blocks up. Feed it "
    "berries, wheat or ferns by hand. Herds of up to 10, led by the oldest adult.\n\n"
    "- Gentle and curious: lie down near one - asleep in a bed, crawling, or knocked down and badly hurt - and it comes "
    "over, sniffs you and licks your face. It trusts you for a while afterwards.\n\n"
    "- Territorial, but easily calmed: come within about 8 blocks (more with calves about) and it turns to face you, "
    "shaking its crowned frill and pawing the ground. Hold out its food and it stops warning you and comes to sniff "
    "it instead; feed an angry one by hand - or hold food out to one you haven't hurt - and it forgives you. Fed, it "
    "tolerates you for a few minutes. Hit it, and the trust is gone.\n\n"
    "- The ram: its charge ends in a crushing blow of the head that knocks you flying and dazes you.\n\n"
    "- Breaking free: a big predator that bites an adult gets its crowned head rammed into it - thrown back, hurt and "
    "staggering. A badly hurt Sinoceratops then bolts.\n\n"
    "- The crown: the frill and its hornlets turn blows aimed at its face (a quarter less damage from the front). "
    "Attack it from the side.\n\n"
    "- Stampede: a lab hybrid (Indominus, Scorpios...) sends the whole herd running - it knocks aside whatever is in "
    "its path, boats and minecarts too, and may run headlong into a wall.\n\n"
    "- It backs away from fire and lava. With calves about, the herd rings them against predators (like the "
    "Styracosaurus); a lone adult joins a Triceratops or Styracosaurus herd (Dominion's mixed herds).\n\n"
    "- Rival males shove frill to frill until one gives way. Calves imprint on whoever hatches or first feeds them.\n\n"
    "Cannot be tamed: it is too big.")

HANDBOOK['styracosaurus'] = ('Styracosaurus',
    "The spiked lizard of the Late Cretaceous (Alberta): a ceratopsian two thirds the size of a Triceratops, about "
    "7 blocks long, with ONE long nasal horn and six long spikes crowning its frill. On the tour of the Jurassic Park "
    "novel and on Isla Nublar's roster in Fallen Kingdom. Four colour schemes: Nublar (the franchise look), Alberta, "
    "Badlands and Ember; a calf takes a parent's.\n\n"
    "Formula: Triceratops + Goat + Armadillo (needs a hatched Triceratops's DNA).\n\n"
    "- Peaceful: it grazes and browses low - grass, ferns, flowers, bushes and leaves up to 2 blocks up. Feed it "
    "ferns, wheat or berries by hand. Big herds (the bonebeds), led by the oldest adult.\n\n"
    "- Territorial: come within about 10 blocks (more with calves about) and it turns to face you, shaking its "
    "spiked frill, snorting and pawing the ground. Back off (sneak). Keep coming and it charges: the long nasal horn "
    "gores deep - you are tossed, dazed and left bleeding (Laceration; drink milk).\n\n"
    "- The spiked frill: whatever bites or hits its head, neck or frill gets a mouthful of spikes (like Thorns). "
    "Attack it from the side or behind.\n\n"
    "- The calf ring: when a predator comes and there are calves about, the adults form a ring round them, facing "
    "outward, horns and spikes to the front; the calves huddle in the middle. Only the adults nearest a hunter that "
    "comes right up to the ring charge out.\n\n"
    "- The frill display bluffs off a predator that isn't starving - the more of the herd display together, the "
    "bigger the hunter they face down. A starving T. rex is not fooled: it takes a calf, or a lone or weak adult.\n\n"
    "- Mixed herds: a lone adult joins a herd of Triceratops or Stegosaurus and helps defend their calves.\n\n"
    "- Rival males shove frill to frill until one gives way. Calves imprint on whoever hatches or first feeds them "
    "and grow their spikes as they grow up.\n\n"
    "Cannot be tamed: it is too big.")

HANDBOOK['pachycephalosaurus'] = ('Pachycephalosaurus',
    "The dome-head of the very end of the Cretaceous (Hell Creek): about 5 blocks long and 2 tall, a stocky biped "
    "whose skull roof is a dome of solid bone up to 25 cm thick, ringed with bony knobs. Four colour schemes: Lost "
    "World (the film's brown with slate-blue bands), Hell Creek, Crimson Crown (a display dome flushed red) and "
    "Badlands; a calf takes a parent's.\n\n"
    "Formula: Chicken + Goat + Sheep.\n\n"
    "- Peaceful, but touchy: it crops low plants and leaves and loves fruit and seeds. Feed it berries, apples, melon "
    "or seeds by hand. Small herds; calves follow their mother.\n\n"
    "- Territorial: come within about 10 blocks (more with calves about) and it lowers its dome at you, snorting and "
    "pawing the ground. Back off - sneaking helps. Keep coming and it rams you.\n\n"
    "- The ram (The Lost World, where it rammed the hunters' vehicles): head down, it charges; the dome hits with a "
    "crack of bone, throws you off your feet and leaves you dazed. It knocks riders out of boats, minecarts and "
    "saddles and dents the vehicle (a few rams wreck it), and batters a raised shield aside. Up close it butts.\n\n"
    "- Through the wall (Fallen Kingdom's Stiggy): charging in the open, it smashes through weak walls - planks, "
    "glass, doors, fences, mud brick, iron bars. Stone stops it, and it reels from the blow.\n\n"
    "- The grudge: hit it, throw or shoot anything at it (even a snowball), ignore its warning, or ring a bell, blow "
    "a goat horn or play a note block near it, and it holds a grudge for two minutes (Jade shows it). Hide in a house "
    "or behind a fence and it comes through: it walks up to the door, gate, fence or pane, paws the ground, backs off "
    "and rams it until it breaks - a glass pane takes one ram, a fence or gate two, a wooden door three, a wall four, "
    "an iron door six - then barges in after you, room to room. Only stone walls stop it.\n\n"
    "- A bell rung over and over still draws it, but its angry call comes at most every 15 seconds.\n\n"
    "- The thick skull: blows and arrows from the front glance off the dome - hit it from the side.\n\n"
    "- Contests: now and then two males square up, back off and run at each other - domes meeting with a crack you "
    "hear far off - or butt at each other's flanks, until one gives way.\n\n"
    "- A hungry big hunter takes a calf, or a lone or weak adult - and gets rammed for it.\n\n"
    "- Calves: a calf imprints on whoever hatches it or first feeds it - it follows them about, loves being petted "
    "and, grown up, never rams them.\n\n"
    "Cannot be tamed.")

HANDBOOK['stegosaurus'] = ('Stegosaurus',
    "The plated dinosaur of the Late Jurassic: about 10 blocks from beak to tail spikes, its tallest plates 4 to 5 "
    "blocks up. Four colour schemes: Sorna (the films), Morrison, Fern and Dusk; a calf takes a parent's.\n\n"
    "Formula: Chicken + Pig + Armadillo.\n\n"
    "- Peaceful and slow: it browses low - ferns, grass, flowers, bushes, berries and leaves up to about 3 blocks "
    "up. Feed it ferns, berries, apples or wheat by hand. Small herds; calves follow their mother.\n\n"
    "- The thagomizer: it doesn't charge. It turns side-on and swings its tail sideways - four long spikes that hit "
    "hard, throw you aside and leave a bleeding wound (Laceration; drink milk). The danger is round its hind "
    "quarters and flanks, not in front of its little head.\n\n"
    "- The plates flush red: when it is alarmed - startled, threatened, fighting or fleeing - blood floods its plates "
    "and they turn crimson, then fade when it calms down. Red plates mean keep away.\n\n"
    "- A small brain: loud noises close by (explosions, a lit fuse, a slammed door, something thrown next to it) and "
    "blows from behind startle it - it jumps, honks, and the tail lashes at whatever is behind it.\n\n"
    "- Parents (The Lost World): it ignores you while you keep your distance, but come near its calves and it warns "
    "you off, then swings. Grab at a calf that doesn't know you and it cries out: every adult nearby comes for you.\n\n"
    "- Lilac poisons it (the sick Stegosaurus of the Jurassic Park novel): it lies down, breathing hard, for a few "
    "minutes. A bucket of milk cures it.\n\n"
    "- Calves: a calf imprints on whoever hatches it or first feeds it - it follows them about and loves being petted. "
    "A big hunter (an Allosaurus pack, a T. rex) takes a calf or a lone adult.\n\n"
    "Cannot be tamed: it is far too big.")

HANDBOOK['ankylosaurus'] = ('Ankylosaurus',
    "The armoured 'living tank' of the latest Cretaceous: about 7.5 blocks from beak to club, low and very wide. Four "
    "colour schemes: Nublar (the films), Rust, Scollard and Ash; a calf takes a parent's.\n\n"
    "Formula: Chicken + Armadillo + Turtle.\n\n"
    "- Peaceful: a slow, low grazer - grass, ferns, flowers, berry bushes. Feed it berries, apples, melon or wheat by "
    "hand. Small herds. It ignores you if you leave it alone.\n\n"
    "- Armour: bony plates over its head, back, flanks and tail. Blows from above and the sides do little, and arrows "
    "glance off. Its belly is bare: strike it from below and it hurts much more.\n\n"
    "- It hunkers down: with a predator close or a fight on, it crouches low over its belly - slower, even harder to "
    "hurt, and impossible to flip.\n\n"
    "- The tail club: it turns side-on and swings the club low at your legs - heavy damage, a big knockback and a "
    "Broken Bone (you limp; each blow makes it worse). A big predator struck on the leg staggers.\n\n"
    "- Flipped (Jurassic World): a big predator can roll a standing Ankylosaurus onto its back. It is helpless for a "
    "few seconds, legs in the air, its belly taking double damage - until it heaves itself over.\n\n"
    "- Stampede (Fallen Kingdom): explosions, fire and lava send the herd stampeding away, bowling over whatever "
    "smaller is in the way.\n\n"
    "- Rival males hold club contests, swinging at each other's flanks until one gives way.\n\n"
    "- Calves (Bumpy, Camp Cretaceous): a calf imprints on whoever hatches it or first feeds it - it follows them, "
    "comes to play, loves fruit, and butts away small creatures that hurt its friend. A calf's club is tiny. Hunters "
    "take calves; an adult only when it is badly hurt - or on its back.\n\n"
    "Cannot be tamed: it is far too big.")

LANG.update({
    'entity.prehistoricreborn.vectipelta': 'Vectipelta',
    'item.prehistoricreborn.vectipelta_spawn_egg': 'Vectipelta Spawn Egg',
    'block.prehistoricreborn.vectipelta_egg': 'Vectipelta Egg',
    'variant.prehistoricreborn.vectipelta.wessex': 'Wessex',
    'variant.prehistoricreborn.vectipelta.chilton': 'Chilton Chine',
    'variant.prehistoricreborn.vectipelta.fernbrake': 'Fernbrake',
    'variant.prehistoricreborn.vectipelta.ashbed': 'Ashbed',
    'jade.prehistoricreborn.vectipelta.colours': 'Colours: %s',
    'jade.prehistoricreborn.vectipelta.crouched': 'Crouched, spikes out',
    'jade.prehistoricreborn.vectipelta.flipped': 'On its back - belly exposed!',
    'jade.prehistoricreborn.vectipelta.swing': 'Throwing its spiked flank',
    'subtitles.prehistoricreborn.vectipelta.ambient': 'Vectipelta grunts',
    'subtitles.prehistoricreborn.vectipelta.call': 'Vectipelta honks',
    'subtitles.prehistoricreborn.vectipelta.threat': 'Vectipelta rattles a threat',
    'subtitles.prehistoricreborn.vectipelta.attack': 'Vectipelta lashes out',
    'subtitles.prehistoricreborn.vectipelta.hurt': 'Vectipelta hurts',
    'subtitles.prehistoricreborn.vectipelta.death': 'Vectipelta dies',
    'subtitles.prehistoricreborn.vectipelta.calf': 'Vectipelta hatchling peeps',
    'subtitles.prehistoricreborn.vectipelta.step': 'Footsteps',
})

HANDBOOK['vectipelta'] = ('Vectipelta',
    "Vectipelta barretti - \"Wight shield\", for Paul Barrett - a small armoured dinosaur from the Wessex Formation of "
    "the Isle of Wight (Early Cretaceous, about 125 million years ago; named by Pond and others in 2023). About 4 "
    "blocks long, half an Ankylosaurus: long hind legs, the back sloping down to the shoulders, tall blade-like spikes "
    "over the shoulders and down the flanks, a shield of fused armour over the hips and a long spiked tail - with no "
    "club. Four colour schemes from its world: Wessex, Chilton Chine (the cliff it was found in), Fernbrake and Ashbed "
    "(the floodplain's wildfires); a calf takes a parent's.\n\n"
    "Formula: Ankylosaurus + Pufferfish + Rabbit (a Stage 2 formula: sequence an Ankylosaurus first).\n\n"
    "- Blade spikes: its spikes are more blade-like and swept back than any other Isle of Wight ankylosaur's. "
    "Whatever bites or claws at it gets cut on them - hurt, and an animal bleeds; more so when it is crouched.\n\n"
    "- Armour and the sacral shield: blows to its hips from behind or above do least, arrows glance off; its belly "
    "is bare - strike it from below.\n\n"
    "- The defensive crouch: with a predator close, a fight on or a blast nearby, it presses its belly to the "
    "ground, spikes out - slow, hard to hurt, nothing to get under, impossible to flip. Standing, a predator twice "
    "its size can roll it onto its back: helpless for a few seconds, belly up.\n\n"
    "- No club: it swipes its spiked tail at what is behind it (a bleeding cut), and something beside it gets the "
    "flank swing - the whole body thrown sideways, the shoulder spikes driven in.\n\n"
    "- A low browser of ferns, shrubs and low leaves. Alone or in small groups of up to three. It faces a noise and "
    "stands its ground. It ignores you if you leave it alone. A calf imprints on whoever hatches or first feeds it; "
    "hunters take calves.\n\n"
    "Cannot be tamed or ridden.")

LANG.update({
    'entity.prehistoricreborn.deinotherium': 'Deinotherium',
    'item.prehistoricreborn.deinotherium_spawn_egg': 'Deinotherium Spawn Egg',
    'block.prehistoricreborn.deinotherium_egg': 'Deinotherium Embryo Pod',
    'variant.prehistoricreborn.deinotherium.savanna': 'Savanna',
    'variant.prehistoricreborn.deinotherium.red_dust': 'Red Dust',
    'variant.prehistoricreborn.deinotherium.mud_caked': 'Mud-caked',
    'variant.prehistoricreborn.deinotherium.pale': 'Pale',
    'jade.prehistoricreborn.deinotherium.hide': 'Hide: %s',
    'jade.prehistoricreborn.deinotherium.musth': 'In musth - keep well away!',
    'jade.prehistoricreborn.deinotherium.mud_coat': 'Mud-coated (resists heat)',
    'jade.prehistoricreborn.deinotherium.dust_coat': 'Dust-coated (resists heat)',
    'jade.prehistoricreborn.deinotherium.strip': 'Stripping bark with its tusks',
    'jade.prehistoricreborn.deinotherium.pull': 'Pulling down a branch',
    'jade.prehistoricreborn.deinotherium.bathe': 'Bathing',
    'jade.prehistoricreborn.deinotherium.warning': 'Ears spread - a warning',
    'jade.prehistoricreborn.deinotherium.ring': 'Guarding the calves in a ring',
    'jade.prehistoricreborn.deinotherium.ring_calf': 'Sheltering inside the ring',
    'subtitles.prehistoricreborn.deinotherium.ambient': 'Deinotherium rumbles',
    'subtitles.prehistoricreborn.deinotherium.trumpet': 'Deinotherium trumpets',
    'subtitles.prehistoricreborn.deinotherium.threat': 'Deinotherium growls a warning',
    'subtitles.prehistoricreborn.deinotherium.attack': 'Deinotherium strikes with its tusks',
    'subtitles.prehistoricreborn.deinotherium.hurt': 'Deinotherium bellows in pain',
    'subtitles.prehistoricreborn.deinotherium.death': 'Deinotherium dies',
    'subtitles.prehistoricreborn.deinotherium.calf': 'Deinotherium calf squeals',
    'subtitles.prehistoricreborn.deinotherium.mate': 'Deinotherium rumbles deeply',
    'subtitles.prehistoricreborn.deinotherium.step': 'Ground-shaking footsteps',
})

HANDBOOK['deinotherium'] = ('Deinotherium',
    "Deinotherium giganteum - the \"terrible beast\" (Kaup, 1829), the hoe-tusker - not a dinosaur but a MAMMAL: a "
    "proboscidean of the Miocene to the Early Pleistocene of Europe, Asia and Africa (13 to 1 million years ago) and one "
    "of the largest land mammals that ever lived - bulls stood 3.6-4 m at the shoulder and weighed 9-12 tonnes. About "
    "4.6 blocks at the shoulder, taller than a Triceratops. Not an elephant or a mammoth: long, slender legs for walking "
    "far across open woodland, a low flat head, a SHORT thick trunk, no upper tusks - and two great TUSKS on its "
    "downturned LOWER jaw, curving down and back like hooks. In Walking with Beasts (\"Next of Kin\", the bully of "
    "the waterhole) and ARK. Four hides: Savanna, Red Dust, Mud-caked and Pale; a calf takes a parent's.\n\n"
    "Formula: Mammoth + Panda + Mooshroom (a Stage 2 formula: sequence a Mammoth first). A mammal: it is grown in an "
    "embryo pod that is incubated like an egg.\n\n"
    "- A browser of the trees: it eats with its TRUNK, from the ground up into the leaves; it STRIPS BARK from tree "
    "trunks with its tusks (the log is left stripped) and PULLS DOWN BRANCHES too high for it to reach (the leaves "
    "fall - with saplings, sticks and apples). Feed it leaves, apples, melons, cane or "
    "bamboo by hand.\n\n"
    "- The tusks: up close it rakes them down and back through its enemy - something smaller is HOOKED, pulled in and "
    "down and slowed (a raised shield is wrenched aside); something its size is SHOVED off its feet. Its CHARGE is "
    "devastating.\n\n"
    "- The warning: ears spread wide, the head raised and shaken, a trumpet. Come within 12 blocks and it warns you "
    "off; keep coming and it charges. It faces predators and charges them; the herd rings its calves.\n\n"
    "- The rallying trumpet: when it takes on an enemy its trumpet calls the herd in - for a while they hit harder "
    "and take less damage.\n\n"
    "- Herds: cows and calves keep together behind the oldest cow; grown bulls wander alone and spar with each other.\n\n"
    "- MUSTH: now and then a grown bull comes into musth for about a day - dark streaks run down from its temples, it "
    "carries its head high and rumbles, warns you from much further off, charges sooner and bullies everything near "
    "it. Keep away.\n\n"
    "- The waterhole bully: while it drinks it drives smaller animals from the water - and charges a player who "
    "crowds it.\n\n"
    "- Mud and dust baths: in the heat it wallows in mud or shallow water, or throws dust over its back with its "
    "trunk; the coat halves fire and heat damage for a few minutes.\n\n"
    "- Calves imprint on whoever hatches or first feeds them.\n\n"
    "Cannot be tamed or ridden.")

HANDBOOK['parasaurolophus'] = ('Parasaurolophus',
    "The crested duck-bill of the Late Cretaceous: about 11 blocks long, with a hollow crest sweeping back from its "
    "head - a resonating tube for its calls. It walks and grazes on all fours and runs on two legs. Four colour "
    "schemes: Isla Sorna (the films), Walkeri, Tubicen and Dusk; a calf takes a parent's.\n\n"
    "Formula: Chicken + Cow + Horse.\n\n"
    "- Peaceful: it grazes grass, ferns, flowers, berry bushes and your ripe crops, and rears up on its hind legs to "
    "browse leaves. Feed it wheat, ferns, berries or apples by hand. It drinks at rivers and swims well.\n\n"
    "- Herds: the oldest adult leads; the herd keeps in touch with low contact calls, and one that strays calls and "
    "is answered. Without a herd of its own it joins other plant-eaters - a Triceratops herd, say - as in Jurassic "
    "World's Gyrosphere valley.\n\n"
    "- The alarm call: the first to see a predator rears up and sounds its crest. The note carries a long way: every "
    "plant-eater within about 48 blocks runs (the big ones that stand their ground turn to face the danger), animals "
    "scatter - and you are told from which direction it came. When you hear it, something is hunting nearby.\n\n"
    "- The stampede: the herd runs as one, up on two legs, and bowls over whatever is in the way - get out of it! "
    "It knocks people and smaller animals aside and tramples flowers, crops, saplings and fences. A long chase tires "
    "it out: winded, it can only trot.\n\n"
    "- It runs from big predators, but a small attacker - a raptor, a wolf, you - gets the tail swung into it, a kick, "
    "or the rearing strike: up on its hind legs and down on you with its fore feet.\n\n"
    "- It is the favourite prey of the big hunters: a hungry Allosaurus or T. rex takes an adult, raptors a lone or "
    "weak one, and anything bigger a calf.\n\n"
    "- Calves have only a small bump of a crest. A calf imprints on whoever hatches it or first feeds it, follows them "
    "about and loves being petted (empty hand).\n\n"
    "Cannot be tamed: it is far too big.")

HANDBOOK['corythosaurus'] = ('Corythosaurus',
    "The \"helmet lizard\": a duck-bill of the Late Cretaceous river deltas, about 10 blocks long, with a tall, "
    "rounded crest like a Corinthian helmet (or a cassowary's casque - hence casuarius). The crest is hollow: the "
    "looping passages inside make its voice a deep boom. It walks and grazes on all fours and runs on two legs. Four "
    "colour schemes: Isla Sorna (Jurassic Park III's herds), Casuarius, Delta and Red Deer; a calf takes a parent's.\n\n"
    "Formula: Parasaurolophus + Parrot + Sheep (a Stage 2 formula: sequence a Parasaurolophus first).\n\n"
    "- Peaceful: it grazes grass, ferns, flowers and crops and rears up to browse leaves. Feed it wheat, ferns, "
    "berries, apples - or spruce, glow berries and seeds (a fossil Corythosaurus had conifer needles, fruit and seeds "
    "in its gut).\n\n"
    "- The booming call: its herd keeps in touch with a deep call that carries about 72 blocks - herd mates that "
    "have wandered off head back to the caller. Every animal has its own voice; a calf's is high and deepens as it "
    "grows.\n\n"
    "- The alarm call: like the Parasaurolophus, the first to see a predator rears up and sounds the alarm - every "
    "plant-eater around runs, and you are told from which direction it came.\n\n"
    "- The breeding display: in the breeding season - the three days around each full moon - or when in love, a "
    "grown male's crest flushes in bright breeding colours. He shows it off side-on to the females, half up on his "
    "hind legs, nodding his head, and ends with a boom; a well-fed female may be won over and the pair breed. A "
    "rival male in colours answers with his own display, and the weaker one backs down and walks off.\n\n"
    "- A river animal: it swims fast, and running from a land predator with deep water nearby it takes to the water "
    "and swims out - most hunters can't follow it there. (Not from the swimmers: Baryonyx, Suchomimus, Spinosaurus, "
    "Ceratosaurus, Mosasaurus, Dunkleosteus.)\n\n"
    "- The stampede (Jurassic Park III): the herd runs as one, on two legs, and bowls over whatever is in the way. "
    "Alone, it joins another duck-bill's herd first - Corythosaurus and Parasaurolophus run together.\n\n"
    "- It runs from big predators, but a small attacker gets the tail, a kick or the rearing strike. A favourite prey "
    "of the big hunters.\n\n"
    "- Calves have only a small bump of a crest. A calf imprints on whoever hatches it or first feeds it.\n\n"
    "Cannot be tamed: it is far too big.")

HANDBOOK['edmontosaurus'] = ('Edmontosaurus',
    "The big crestless duck-bill of the very end of the Cretaceous, one of the largest hadrosaurs: about 14 blocks "
    "from its broad, flat bill to the tip of its tail. A long, low head with no bony crest, a big hollow round each "
    "nostril, hundreds of grinding teeth; the grown males wear a soft, fleshy comb on the head (E. regalis' \"rooster "
    "comb\"). It walks and grazes on all fours and runs on two legs. The favourite prey of the T. rex (Walking with "
    "Dinosaurs, Prehistoric Planet). Four colour schemes: Evolution (Jurassic World Evolution), Regalis, Hell Creek "
    "and Arctic; a calf takes a parent's.\n\n"
    "Formula: Parasaurolophus + Cow + Turtle (a Stage 2 formula: sequence a Parasaurolophus first).\n\n"
    "- Peaceful: it grazes and rears up to browse leaves. Its dental batteries grind tough food: conifer needles, "
    "twigs and dry scrub do it more good than soft plants. Feed it wheat, ferns, berries - or spruce, sticks and dead "
    "bushes.\n\n"
    "- Enormous herds (up to 30) that MIGRATE: every few days the leader takes the herd about 160 blocks across "
    "country, waiting for the stragglers, and the next time back the other way.\n\n"
    "- The stand-off (Walking with Dinosaurs): a healthy herd of three or more doesn't bolt the moment a big hunter "
    "shows itself - the adults face it, the males bellow with their combs flushed, the females rear and flail. "
    "If the hunter comes on or attacks - or their nerve breaks - one breaks ranks and the whole herd stampedes.\n\n"
    "- The bellow: the sacs of skin round its nostrils swell as it calls.\n\n"
    "- The tail that survived a T. rex: a big hunter's bite from behind often lands on its thick tail - it takes "
    "half the damage, tears free and runs, and carries the healed scars from then on (fossil Edmontosaurus tails "
    "show healed T. rex bites).\n\n"
    "- The comb: in the breeding season (the three days around each full moon) or when in love, a grown male's comb "
    "flushes bright; he shows it off to the females and bellows, and a well-fed one may be won over.\n\n"
    "- It swims, and takes to deep water to escape land predators. Like the other duck-bills it sounds the alarm, "
    "stampedes on two legs, and a small attacker gets the tail, a kick or the rearing strike.\n\n"
    "- Calves have no comb. A calf imprints on whoever hatches it or first feeds it.\n\n"
    "Cannot be tamed: it is far too big.")

HANDBOOK['lambeosaurus'] = ('Lambeosaurus',
    "\"Lambe's lizard\": the biggest of the crested duck-bills, about 11 blocks long, from the coasts and river deltas "
    "of the Late Cretaceous. Its crest is a hatchet - a tall, hollow blade over the snout with a solid spur running "
    "back from it - and the passages inside give it a voice of its own. It walks and grazes on all fours and runs (and "
    "keeps watch) on two legs. Four colour schemes: Isla Sorna (the films' islands), Lambei, Magnicristatus and "
    "Estuary; a calf takes a parent's.\n\n"
    "Formula: Parasaurolophus + Goat + Llama (a Stage 2 formula: sequence a Parasaurolophus first).\n\n"
    "- Peaceful: it grazes and rears up to browse leaves, but it picks out berry bushes and flowers first. Feed it "
    "wheat, ferns, apples - or berries and flowers, its favourites.\n\n"
    "- Sentinels: a herd of three or more posts a sentinel. One animal (two in a herd of eight or more) stands up on "
    "its hind legs, head held high, scanning the country while the others feed. A sentinel spots a predator up to "
    "64 blocks off and gives the alarm long before the hunter is close. They take turns: after a while, or when it "
    "gets hungry, the sentinel calls and the herd mate that has gone longest without a turn takes over. At night the "
    "herd sleeps and the sentinel stays awake, waking the next one at the change of watch.\n\n"
    "- Two alarm calls: for a big hunter, the crest's long note - the herd and every plant-eater around runs (you are "
    "told from which direction it came). For a small hunter - a lone raptor, a wolf, a Dilophosaurus - a honking "
    "threat call: the grown animals turn on it together with kicks, tail swings and rearing strikes, and the calves "
    "run. A pack still sends the herd running.\n\n"
    "- Coasts and rivers: it swims well, and running from a land predator with deep water nearby it takes to the "
    "water. (Not from the swimmers: Baryonyx, Suchomimus, Spinosaurus, Ceratosaurus, Mosasaurus, Dunkleosteus.)\n\n"
    "- The stampede: the herd runs as one, on two legs, and bowls over whatever is in the way. Alone, it joins "
    "another duck-bill's herd first - the Parasaurolophus and Corythosaurus.\n\n"
    "- A favourite prey of the big hunters. Calves have only a small bump of a crest. A calf imprints on whoever "
    "hatches it or first feeds it.\n\n"
    "Cannot be tamed: it is far too big.")

HANDBOOK['brachiosaurus'] = ('Brachiosaurus',
    "Jurassic Park's first dinosaur, and the first of the long-necked giants (sauropods): at its true size about 13 "
    "blocks to the top of its head and 22 blocks from nose to tail - the tallest of the classic Jurassic Park giants. Its fore legs are "
    "longer than its hind legs and it carries its neck high, like a giraffe. Four colour schemes: Nublar (the films), "
    "Morrison, Tendaguru (giraffe patches) and Highland; a calf takes a parent's.\n\n"
    "Formula: Chicken + Camel + Sniffer. Give it room: a hatchling is goose-sized, an adult needs a big, open pen "
    "with tall trees.\n\n"
    "- It browses the tree tops: leaves are its favourite food, eaten right off the trees. The highest ones it "
    "reaches by rearing up on its hind legs - and it comes down with a thud that shakes the ground.\n\n"
    "- It grazes too (grass, ferns, crops), lowering its long neck to the ground, and drinks at the water's edge.\n\n"
    "- Hand-feeding: stand on a tree, a tower or a wall and hold out leaves, wheat or an apple - it brings its head "
    "to you. Right-click its head to feed it. Up close it may sneeze all over you, as it did on Lex.\n\n"
    "- The herd song: now and then, at dawn and dusk most of all, one calls and the herd answers in turn. Blow a goat "
    "horn near one and it calls back and comes over to see you.\n\n"
    "- Huge but gentle: it never warns you off or attacks unprovoked. Hurt it, its calf or its herd and it fights: a "
    "tail swing that sweeps you away, and, up close in front, it rears up and stomps down. Its feet crush flowers, "
    "grass and saplings as it walks, and it pushes its way through the leaves of the forest.\n\n"
    "- Nothing hunts a healthy adult except the biggest lab hybrids; its calves are prey, and the herd defends them.\n\n"
    "- A calf imprints on whoever hatches or first feeds it. Grown up, if you sail away it follows you to the shore, "
    "rears up and calls after you (the Fallen Kingdom dock).\n\n"
    "Cannot be tamed: it is far too big.")

HANDBOOK['diplodocus'] = ('Diplodocus',
    "One of the longest dinosaurs that ever lived (Late Jurassic, North America): at its true size about 26 blocks "
    "from the nose to the tip of the tail, but slender and lightly built - the back highest over the hips, the long "
    "neck carried out level, and over half its length is tail, ending in a thin whiplash. A long, low head with the "
    "nostrils on top and peg teeth at the front of the jaws; a row of keratin spines down its back. Four colour "
    "schemes: Titans (Walking with Dinosaurs), Morrison, Fernwood and Seismo; a calf takes a parent's.\n\n"
    "Formula: Brachiosaurus + Llama + Sniffer (stage 2: hatch a Brachiosaurus first and take its DNA).\n\n"
    "- The whip crack: it fights back by turning and swinging its tail. The thick of the tail shoves you aside; the "
    "lash at its end - up to 13 blocks behind it - strikes with a CRACK like a gunshot: double damage, thrown far, "
    "left reeling.\n\n"
    "- The warning crack: a predator prowling round the herd hears a crack of the tail in the air - most think "
    "better of it and give up their quarry (a starving one, or a lab hybrid, does not). One straight in front of it "
    "sees it rear up instead.\n\n"
    "- The tripod: it rears right up on its hind legs with the tail on the ground behind as the third leg - to reach "
    "the leaves, to tower over a predator, and to come down on an enemy with its thumb claws (they leave it "
    "bleeding).\n\n"
    "- Feeding: it grazes ferns, grass and flowers by sweeping its long, level neck across a wide arc from one "
    "spot, and its peg teeth rake a branch bare - one bite strips the leaves round it too (a stick or a sapling may "
    "fall). Hand-feed it leaves or ferns; up close it may sneeze on you.\n\n"
    "- Herds of up to 12. A pair lays a clutch of eggs at the edge of a forest - and leaves it: the parents never "
    "tend the nest (Walking with Dinosaurs). The hatchlings live hidden in the forest: one in danger, or with no "
    "adults about, runs for the cover of the trees, and keeping still under the canopy it is not spotted by a "
    "hunter until it comes close.\n\n"
    "- Predators: a healthy adult is safe from all but the biggest lab hybrids; the hatchlings are prey.\n\n"
    "Cannot be tamed: it is far too big. A calf imprints on whoever hatches or first feeds it.")

HANDBOOK['ankylodocus'] = ('Ankylodocus',
    "A lab hybrid of Ankylosaurus and Diplodocus (Jurassic World: The Game; Jurassic World Evolution's Secrets of Dr. "
    "Wu) - the largest bioengineered animal: at its true size about 27 blocks from the nose to the tail club, ~5.5 "
    "blocks to the tips of its back spikes. The long, level neck, the long body and the whip tail of a Diplodocus, "
    "clad in an Ankylosaurus' armour: bony half-rings down the neck, a pavement of keeled plates over the back, a row "
    "of sharp spikes along it and down the flanks and tail, an armoured, horned face - and at the end of the tail a "
    "bony club. Four colour schemes: Wu (Evolution), Game (JW: The Game's green), Ironclad and Rust; a calf takes a "
    "parent's.\n\n"
    "Formula: Ankylosaurus + Diplodocus (a hybrid: hatch both first and take their DNA).\n\n"
    "- The flail: it doesn't charge. It plants itself, turns its flank and back to you and swings - the long tail "
    "curls round, a wave runs down it and the club at the end of 12 blocks of tail comes round last and fastest, low "
    "across behind it. The club breaks bones (slower, weaker jumps - each blow worse) and makes a big predator "
    "stagger; the thick of the tail it sweeps past knocks you aside. The safe place is right beside its shoulder - or "
    "far away. Straight in front of it, it rears up and comes down on you.\n\n"
    "- Chainmail armour: arrows glance off the plates and blows are blunted - but its belly is bare: strike up at it "
    "from underneath.\n\n"
    "- Spikes: bite or claw at it up close and you get a mouthful of spikes (a predator bleeds).\n\n"
    "- The warning swing: a predator prowling round it sees the club swung through the air with a bellow - most "
    "leave. A starving one or a lab hybrid does not.\n\n"
    "- Unrivalled defence: nothing hunts a healthy adult; only a starving lab hybrid that finds one alone and badly "
    "hurt. It never runs - not even from the hybrids. Its calves are prey like any others.\n\n"
    "- A gentle giant otherwise: a plant-eater that never attacks unprovoked. It browses the tree tops (tree ferns, "
    "conifers - any leaves) and crops ferns, half-rears for the highest leaves, eats from your hand (and may sneeze "
    "on you). Alone or in twos and threes. Its footfalls shake the ground.\n\n"
    "Cannot be tamed: it is far too big. A calf imprints on whoever hatches or first feeds it.")

HANDBOOK['mamenchisaurus'] = ('Mamenchisaurus',
    "The longest neck of any animal that ever lived (Late Jurassic, Sichuan, China): at its true size about 26 blocks "
    "long - and half of that is neck. Nineteen neck vertebrae (no other animal has more), hollowed out with air sacs "
    "to keep them light and braced by long overlapping neck ribs, carry its head ~10 blocks up and ~13 blocks in front "
    "of it. A compact body, pillar legs, a boxy head with spoon-shaped teeth, and a fairly short tail ending in a small "
    "bony club (like its Sichuan relatives Omeisaurus and Shunosaurus). Four colour schemes: Sorna (The Lost World), "
    "Sichuan, Bamboo and Monsoon; a calf takes a parent's.\n\n"
    "Formula: Diplodocus + Llama + Camel (stage 2: hatch a Diplodocus first and take its DNA).\n\n"
    "- The long reach: it feeds over a huge area without taking a step - the neck swings out to plants up to ~14 "
    "blocks away, in front and to the sides. It reaches across what it can't walk over: standing on a river bank it "
    "feeds on the far side, and it reaches over ravines, fences and walls (it likes what grows over there best).\n\n"
    "- Bamboo is its favourite: it crops the tops of bamboo stalks and eats bamboo from your hand, and bamboo does it "
    "more good than anything else. Pairs nest among the bamboo when there is a grove nearby. It also eats leaves, "
    "ferns, grass, sugar cane and berries.\n\n"
    "- The lookout: from up there it sees predators a long way off (56 blocks), and its alarm bellow warns every "
    "plant-eater round about - not only its own herd.\n\n"
    "- The roundup (The Lost World): riders and vehicles racing through the herd - or under its belly - panic it: it "
    "rears up bellowing and the whole herd stampedes, trampling whatever small is in the way. Fire and explosions "
    "do the same. It runs rather than fights while it stampedes.\n\n"
    "- The tail club: it fights back by swinging its tail. The thick of the tail shoves you aside; the club at the "
    "end breaks bones (and makes a big hunter stagger). Up close in front of it, it rears up and stamps down.\n\n"
    "- Calves: a hatchling in danger runs to the nearest adult and keeps under its belly, where hunters can't get at "
    "it. Herds of up to 10.\n\n"
    "- Predators: a healthy adult is safe from all but the biggest lab hybrids; the calves are prey.\n\n"
    "Cannot be tamed: it is far too big. A calf imprints on whoever hatches or first feeds it.")

HANDBOOK['apatosaurus'] = ('Apatosaurus',
    "The \"deceptive lizard\" of the Late Jurassic Morrison Formation - the gentle giant of Jurassic World's Gyrosphere "
    "valley. At its true size about 23 blocks from nose to the tip of its tail, its hips 4.5 blocks up and its head "
    "carried about 7 blocks up on a massive, broad neck held out in front of it. Its hind legs are longer than its "
    "fore legs, so its back is highest over the hips; its tail thins out into a long whip. Four colour schemes: "
    "Jurassic World (grey with thin pale stripes and blue eyes, as in the films), Morrison, Louisae and Floodplain; a "
    "calf takes a parent's.\n\n"
    "Formula: Brachiosaurus + Cow + Sniffer (Stage 2: make a Brachiosaurus first). Give it room: a hatchling is "
    "goose-sized, an adult needs a big, open pen.\n\n"
    "- It grazes low to mid height: grass, ferns, crops and bushes, and the lower leaves of trees - it can't reach the "
    "tree tops like a Brachiosaurus. Hand-feed it leaves, wheat or apples.\n\n"
    "- The whip crack: its tail swing ends in a supersonic CRACK - a bang and a shockwave that throws everything in the "
    "sweep back and leaves you dazed. It cracks it as a warning at predators that come near the herd, too: the smaller "
    "hunters back off.\n\n"
    "- Its footsteps shake the ground: stand close when an adult walks past and you feel every step.\n\n"
    "- The herd keeps its calves in the middle, and when a predator comes, the adults ring the calves.\n\n"
    "- The herd mourns its dead: when one dies, the others gather round where it fell, lower their heads to it and "
    "moan over it for a while (the Gyrosphere valley, Jurassic World).\n\n"
    "- A badly wounded adult can be comforted: stroke it with an empty hand and it calms, rumbles and slowly gets "
    "its strength back (Owen and Claire with the dying Apatosaurus).\n\n"
    "- Stampede: fire, lava and explosions panic the herd - it runs together away from it and tramples whatever "
    "smaller is in its way (the eruption of Mount Sibo, Fallen Kingdom).\n\n"
    "- Peaceful, fights back: it never warns you off, but hurt it, its calf or its herd and it fights - the tail "
    "crack, and up close in front it rears up and stomps down. Nothing hunts a healthy adult except the biggest lab "
    "hybrids; its calves are prey. A calf imprints on whoever hatches or first feeds it.\n\n"
    "Cannot be tamed: it is far too big.")

HANDBOOK['camarasaurus'] = ('Camarasaurus',
    "The \"chambered lizard\" - the commonest sauropod of the Late Jurassic Morrison Formation (Jurassic World "
    "Evolution; the lagoon sauropod of the first Jurassic Park novel, trumpeting like an elephant). Shorter, boxier "
    "and more compact than the whip-tailed sauropods: at its true size about 18 blocks from nose to tail tip, its hips "
    "4 blocks up and its head carried about 9 blocks up on a short, thick neck held up at 45 degrees. The head is a "
    "short, deep box with a high, domed snout over its huge nostril openings, and big spoon-shaped teeth. Four colour "
    "schemes: Evolution (the game's dusty tan with brown bands), Supremus, Lentus and Uplands; a calf takes a "
    "parent's.\n\n"
    "Formula: Brachiosaurus + Camel + Goat (Stage 2: make a Brachiosaurus first). Give it room: a hatchling is "
    "goose-sized, an adult needs a big, open pen.\n\n"
    "- Spoon teeth, a tough diet: besides grass, ferns and leaves it crops what the other plant-eaters leave - dead "
    "bushes, cacti, bamboo, sugar cane, vines, azaleas and saplings - and it chews twigs: hand-feed it sticks. Tough "
    "food does it good (it heals a little more).\n\n"
    "- A mid-height browser: it reaches the middle of the trees standing (higher than a Diplodocus, lower than a "
    "Brachiosaurus) and doesn't rear up to browse.\n\n"
    "- The migration: every day or two the herd leader trumpets and sets off on a long trek of a hundred blocks or "
    "more, and the herd follows in a column - single file, each behind the one in front, the calves in the middle - "
    "calling to keep in touch. The leader waits for stragglers (the isotopes in real Camarasaurus teeth show the "
    "herds trekked to the uplands and back every year). Give a lab herd a big range, or it soon gives up and "
    "settles.\n\n"
    "- A vocal herd: one trumpets and the rest answer; a calf left alone bleats until an adult answers and comes for "
    "it.\n\n"
    "- Calves hide: a calf in danger with no adults near runs into the undergrowth - tall grass, ferns, bushes - and "
    "freezes there; a hunter's eyes slide right over it until it comes very close. With the herd round it, the adults "
    "ring it instead.\n\n"
    "- Peaceful, fights back: hurt it, its calf or its herd and it fights - the sweeping tail, and up close in front "
    "the heavy rear-up stomp: its fore feet come down with crushing force and leave broken bones. Packs of Allosaurus "
    "hunt it (its bones bear their bite marks); a lone or weak adult can fall to the big hunters, and its calves are "
    "prey. A calf imprints on whoever hatches or first feeds it.\n\n"
    "Cannot be tamed: it is far too big.")

HANDBOOK['nigersaurus'] = ('Nigersaurus',
    "The \"Mesozoic cow\" - a small rebbachisaurid sauropod of the Early Cretaceous river plains of Niger (the Elrhaz "
    "Formation of the Gadoufaoua fossil field; Jurassic World Evolution). Small for a sauropod: at its true size about 9 "
    "blocks from muzzle to tail tip, its hips 2 blocks up, with a short neck that slopes down to a head carried at the "
    "ground. Its head is a \"vacuum cleaner\": a straight, flat muzzle wider than the skull behind it, lined with more "
    "than 500 slender teeth, each replaced about every two weeks. Its bones are light and full of air. Four colour "
    "schemes: Evolution (the game's warm brown with a buff belly), Elrhaz, Gadoufaoua and Tenere; a calf takes a "
    "parent's.\n\n"
    "Formula: Diplodocus + Sheep + Rabbit (Stage 2: make a Diplodocus first). A hatchling is the size of a rabbit.\n\n"
    "- The ground mower: it eats at the ground and only at the ground - grass, ferns, flowers, moss, seagrass - and "
    "can't reach up into the trees at all. Once it finds a good patch it MOWS: it walks slowly on with its head down, "
    "sweeping its wide muzzle from side to side, cropping a whole swath with every bite and leaving a mown path through "
    "the vegetation behind it. Its wide mouth also hoovers up any food lying on the ground in "
    "front of it: seeds, wheat, grass.\n\n"
    "- 500 teeth: its teeth wear out fast and are replaced as fast - while it mows it now and then sheds a worn row "
    "(you find them as bone meal). Jade counts how many rows it has shed.\n\n"
    "- Head down: with its head in the grass it keeps a poor watch, so a hunter can creep much closer before the herd "
    "notices; it snorts the dust out of its nostrils.\n\n"
    "- Light, air-filled bones: quick on its feet and a good swimmer. It lives by rivers, nests near water, and runs into "
    "deep water to escape a land hunter.\n\n"
    "- Herds of up to 10. Peaceful, fights back: hurt it, its calf or its herd and the adults swing their tails and "
    "shove with their broad heads. A lone or badly hurt one runs instead, and so does every calf.\n\n"
    "- Prey: it is a small sauropod - a big hungry hunter (a Spinosaurus, a Suchomimus, a T. rex...) can take an adult, "
    "smaller ones a lone or wounded adult, and its calves are anyone's. A calf imprints on whoever hatches or first "
    "feeds it.\n\n"
    "Cannot be tamed: it is too big.")

HANDBOOK['dreadnoughtus'] = ('Dreadnoughtus',
    "Dreadnoughtus schrani - \"fears nothing\" - a giant titanosaur of Late Cretaceous Patagonia, the heaviest land "
    "animal whose weight can be worked out from a fairly complete skeleton (and the one found was still growing). The "
    "second-biggest animal in the mod (after the Patagotitan): at its true size about 26 blocks from nose to tail tip, its hips nearly 5 blocks up "
    "and its body over 4 blocks wide, the thick neck held out nearly level, the tail deep and heavy, bony osteoderms "
    "set in its hide. Four colour schemes: Dominion (Jurassic World Dominion / Evolution 2), Moss (Evolution), "
    "Patagonia and Ashfall; a calf takes a parent's.\n\n"
    "Formula: Brachiosaurus + Ravager + Camel (Stage 2: make a Brachiosaurus first). A hatchling is tiny - a titanosaur "
    "egg is the size of a grapefruit - but the adult needs a huge, open pen.\n\n"
    "- Fears nothing: a grown one never runs and never retreats - it turns on whatever threatens it. No natural "
    "predator even tries it; only the lab hybrids, when they are hungry. Its calves are prey like any sauropod's.\n\n"
    "- An armoured hide: arrows and thrown things often glance off its osteoderms (and barely dent it when they don't), "
    "small attackers hardly hurt it, no single blow does much, it can't be knocked back, and something small biting "
    "at its legs gets shrugged off.\n\n"
    "- The tail swipe: what attacks it from behind or the side is swept away by the tail and sent flying; a big "
    "predator staggers. Up close in front it heaves its fore quarters up and stamps down.\n\n"
    "- Earth-shaking footsteps: every footfall of an adult raises dust and shakes the view of anyone close by.\n\n"
    "- It walks through forests: leaves are torn out of its way and small trees pushed over (big trees it walks "
    "round).\n\n"
    "- A giant's appetite: it feeds in long bouts, mouthful after mouthful, stripping the plants round about bare - "
    "leaves, bushes, grass down to the soil in places.\n\n"
    "- The throat sac (Prehistoric Planet's titanosaurs): a male blows up the loose skin under his neck into a big "
    "flushed sac and booms - to the females in the breeding season, and at a predator.\n\n"
    "- Warm nests: it buries its eggs in soft ground, the warmest it can find - near lava, magma or a fire, or in a "
    "hot, dry land (titanosaur nesting grounds in geothermally heated soil). A warmed egg hatches about twice as "
    "fast, and sometimes two hatch from one egg.\n\n"
    "- Small herds: alone, in pairs or threes. Peaceful, fights back: it never warns you off, but hurt it, its calf "
    "or its herd and it fights. A calf imprints on whoever hatches or first feeds it.\n\n"
    "Cannot be tamed: it is far too big.")

LANG.update({
    'entity.prehistoricreborn.patagotitan': 'Patagotitan',
    'item.prehistoricreborn.patagotitan_spawn_egg': 'Patagotitan Spawn Egg',
    'block.prehistoricreborn.patagotitan_egg': 'Patagotitan Egg',
    'variant.prehistoricreborn.patagotitan.maximo': 'Maximo',
    'variant.prehistoricreborn.patagotitan.barcino': 'Barcino',
    'variant.prehistoricreborn.patagotitan.araucaria': 'Araucaria',
    'variant.prehistoricreborn.patagotitan.flecha': 'Flecha',
    'jade.prehistoricreborn.patagotitan.colours': 'Colours: %s',
    'jade.prehistoricreborn.patagotitan.biggest': 'The biggest animal of all',
    'jade.prehistoricreborn.patagotitan.trek': 'On a trek with its herd',
    'jade.prehistoricreborn.patagotitan.hidden': 'Hiding under the trees',
    'jade.prehistoricreborn.patagotitan.rumble': 'Giving its infrasound call',
    'subtitles.prehistoricreborn.patagotitan.ambient': 'Patagotitan hums',
    'subtitles.prehistoricreborn.patagotitan.call': 'Patagotitan calls',
    'subtitles.prehistoricreborn.patagotitan.infrasound': 'A deep rumble through the ground',
    'subtitles.prehistoricreborn.patagotitan.rumble': 'Patagotitan rumbles',
    'subtitles.prehistoricreborn.patagotitan.threat': 'Patagotitan bellows a warning',
    'subtitles.prehistoricreborn.patagotitan.attack': 'Patagotitan strikes',
    'subtitles.prehistoricreborn.patagotitan.calf': 'Patagotitan calf cries',
    'subtitles.prehistoricreborn.patagotitan.hurt': 'Patagotitan hurts',
    'subtitles.prehistoricreborn.patagotitan.death': 'Patagotitan dies',
    'subtitles.prehistoricreborn.patagotitan.sneeze': 'Patagotitan snorts',
    'subtitles.prehistoricreborn.patagotitan.step': 'Earth-shaking footsteps',
})

HANDBOOK['patagotitan'] = ('Patagotitan',
    "Patagotitan mayorum - \"giant of Patagonia\" - a titanosaur of the Early Cretaceous of Chubut, Argentina (about "
    "101.6 million years ago), one of the largest land animals that ever lived: about 31 to 37 m long and 50 to 57 "
    "tonnes. Six young adults were dug up together at La Flecha ranch, in what was a floodplain forest of tall "
    "conifers. THE BIGGEST ANIMAL IN THE MOD: at its true size about 34 blocks from nose to tail tip, its back 8 blocks "
    "up, the long neck carried out low ahead (the head about 9 blocks up), the body long and deep on wide-set pillar "
    "legs, the tail long and muscular. Jurassic World Evolution 3 knows it as long-lived, slow to breed and protective of "
    "its young. Four colour schemes: Maximo (after the cast in Chicago's Field Museum), Barcino (brindled), Araucaria "
    "and Flecha; a calf takes a parent's.\n\n"
    "Formula: Dreadnoughtus + Sniffer + Panda (Stage 2: make a Dreadnoughtus first). A hatchling is tiny; the adult "
    "needs a vast, open pen - and its egg is slow to hatch.\n\n"
    "- The infrasound call: now and then - most at dawn and dusk - it lowers its neck, shuts its mouth and gives a deep "
    "rumble you feel through the ground, heard a very long way off. Its herd answers one by one and walks to it from "
    "far away; every other sauropod that hears it looks up toward the sound and calls back.\n\n"
    "- Herds on the move: herds of up to six. Every day or two the leader rumbles and leads the herd off on a long "
    "trek - side by side in a broad front, the calves in the middle behind; it waits for stragglers and rumbles to "
    "gather them.\n\n"
    "- Earth-shaking footsteps: every footfall of an adult raises dust and shakes the view of anyone close by, and "
    "small animals scatter out of its way.\n\n"
    "- It walks through forests: leaves are torn out of its way and trees of up to ten logs pushed over (bigger or "
    "thicker trees it walks round).\n\n"
    "- The titanic stomp: far too heavy to rear up high, it heaves its fore quarters up and slams them down - every "
    "creature on the ground round about is knocked off its feet, thrown back and slowed, hurt the more the closer it "
    "stood; a big predator staggers. It stomps at what is in front of it, and when several attackers crowd round it.\n\n"
    "- The tail swipe: what attacks it from behind or the side is swept away by the long, muscular tail.\n\n"
    "- Guardians of the young: a calf's cry brings every grown Patagotitan within 64 blocks to fight what hurt it, the "
    "first with an alarm rumble. A predator near the calves gets the alarm rumble too.\n\n"
    "- The calves keep to the forest: a calf wanders in under the trees, and in danger runs for the thickest cover and "
    "freezes there - very hard for a hunter to see until it is almost on top of it.\n\n"
    "- A long-lived giant: a grown one slowly heals when it is not fighting.\n\n"
    "- Peaceful, stands its ground: it never warns you off, but hurt it, its calf or its herd and it fights. Nothing "
    "but the biggest hunters tries a grown one, and only when it is alone or hurt. A calf imprints on whoever hatches "
    "or first feeds it.\n\n"
    "Cannot be tamed: it is far too big.")

HANDBOOK['therizinosaurus'] = ('Therizinosaurus',
    "The \"scythe lizard\" of Late Cretaceous Mongolia: a huge, pot-bellied, feathered plant-eater - about 8.5 blocks "
    "long and 5.5 blocks tall with its neck raised - with the longest claws of any animal ever: up to a metre long. "
    "Four colour schemes, all shaggy-feathered: Dominion (Jurassic World Dominion), Nemegt, Russet and Pied (black and "
    "white, after the panda of its formula); a calf takes a parent's.\n\n"
    "Formula: Gallimimus + Panda + Polar Bear (stage 2: hatch a Gallimimus first and take its DNA).\n\n"
    "- A browser: it pulls branches down to its toothless beak with its long arms and strips them (a stick or an "
    "apple may fall), up to 7 blocks up; it grazes ferns and bushes too. Feed it leaves, fruit, berries or bamboo by "
    "hand. It never hunts.\n\n"
    "- Territorial: come within about 14 blocks and it rears up, flings its arms wide with the claws out and hisses. "
    "Back off - sneaking helps - or it charges.\n\n"
    "- Near-blind (Dominion): its eyes only pick up movement. Keep still and quiet and it loses you, even close up: it "
    "goes to where it last saw you, leans in and sniffs about, then gives up. Move, make a noise or touch it and it "
    "is on you again. It hears very well.\n\n"
    "- The claws: a sweeping slash that hits everything in front of it, cuts deep (a bleeding wound that deepens "
    "with every slash - milk cures it), rips a raised shield aside and shears through leaves, vines, cobwebs and "
    "glass panes. Against a big animal it drives both arms in together - the impale that killed the "
    "Giganotosaurus: huge damage, and the victim is pinned and bleeding. A healthy adult is a match for a T. rex.\n\n"
    "- Predators leave it alone: they only take its calves, or an old adult that is badly wounded and alone.\n\n"
    "- It rests sitting on its haunches like a giant bird. Mostly solitary: two or three at most keep together.\n\n"
    "- A calf imprints on whoever hatches or first feeds it: it follows them about and, grown up, never warns them "
    "off.\n\n"
    "Cannot be tamed.")

HANDBOOK['dimetrodon'] = ('Dimetrodon',
    "Not a dinosaur: a sail-backed synapsid of the Early Permian, 40 million years before the first dinosaurs - closer "
    "to mammals than to any reptile, and the top predator of its world. About 3.3 blocks long and low to the ground, it "
    "walks with its legs sprawled out to the sides, its body swinging from side to side; the tall, rounded sail of long "
    "spines on its back stands up to 1.6 blocks high. Four colour schemes: Dominion (the film look - greenish brown, "
    "a red-orange sail barred grey), Red Beds, Bromacker and Ember; a hatchling's sail is still low.\n\n"
    "Formula: Frog + Armadillo + Hoglin.\n\n"
    "- The sail warms it: its warmth (Jade shows it) rises in the sun and falls at night, in the rain, in the water and "
    "in cold biomes; hot biomes keep it warm, caves middling. Cold, it is sluggish - slow and weak, it starts no hunts and "
    "lies up; warmed up, it is fast and bites harder. In the morning it BASKS: it lies down in the open, side-on to the "
    "sun, and its sail flushes a glowing orange-red as it warms. Huddled together at night, they keep each other warm.\n\n"
    "- Two kinds of teeth (its name means 'two-measure teeth'): the big fangs grip - a bite slows you - and the serrated "
    "cheek teeth slice: a bleeding wound (milk cures it).\n\n"
    "- An ambush hunter: hungry, it lies flat on a river bank, still as a log, and lunges at whatever comes down to "
    "the water - or waits in a dark cave, like the Dimetrodon of the amber mine in Jurassic World Dominion, with an "
    "eerie, almost human call. It catches fish in the shallows and takes frogs and small animals. Hand-feed it raw fish "
    "or meat.\n\n"
    "- Territorial: warm, it turns side-on to a player who comes close and shows the whole sail, gaping and hissing - "
    "a brief warning, then it attacks (a player outside its territory it simply hunts). Two that meet hold a sail-display contest; the smaller sail gives way.\n\n"
    "- Walking with Monsters: hungry adults eat hatchlings that aren't their own, and the young run from them.\n\n"
    "- The big hunters (T. rex, Allosaurus...) take a Dimetrodon when they are hungry.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['mosasaurus'] = ('Mosasaurus',
    "The giant marine reptile of the Jurassic World lagoon - about 19 blocks from snout to tail fin, the biggest "
    "animal in the mod. It lives in the water and never leaves it (beyond a lunge onto the bank). Four colour schemes: Lagoon (the film), Maastricht, "
    "Abyssal and Tiger; the young take a parent's.\n\n"
    "Formula: Dolphin + Guardian + Turtle. Hatch it in water: place the egg in a lake or the sea (it can lie on the "
    "bottom), or let it out of a Hatched Egg next to deep water. It needs a big pool - a lagoon, a lake, the ocean.\n\n"
    "- The breach (the lagoon show): it leaps out of the water at prey above the surface - something hanging over the "
    "water on a lead, someone at the water's edge or on a dock, a bird or a Pteranodon flying low - and drags what it "
    "catches under. Throw it fish or meat and it snaps them out of the air.\n\n"
    "- Dragged under: in the water it seizes anything it can carry and takes it down, shaking it, until it drowns. "
    "Small prey is swallowed whole by its double-hinged jaws. A player is let go after a few seconds, or sooner after "
    "a few good hits, and no single blow takes more than about half your health.\n\n"
    "- Boats: it rams a boat from below and capsizes it, and a breach coming down beside boats swamps them "
    "(Dominion, Rebirth, Camp Cretaceous).\n\n"
    "- The dive-charge (the surfers in Fallen Kingdom): it sinks out of sight, comes round below its prey and charges "
    "straight up - a harder strike that throws the victim up, then the seize and the drag under; now and then it "
    "carries on right out of the water in a full leap. One that you have seen coming charges you head-on instead. It "
    "smells blood in the water from far away.\n\n"
    "- The lunge: prey at the water's edge isn't safe either - it surges up onto the bank, grabs it and slides back "
    "in.\n\n"
    "- It eats anything that swims: fish, squid, dolphins, turtles, drowned, guardians... and dinosaurs that go into "
    "the water. A lab-made killer at the water's edge is not safe from it.\n\n"
    "- It breathes air: every few minutes it comes up and blows. Stranded on land it can't move, only flop back toward "
    "the water, and it dries out.\n\n"
    "- Real mosasaurs bore live young: a well-fed pair gives birth in the water. The young stay near the surface, and "
    "the adults defend them.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

LANG.update({
    'entity.prehistoricreborn.livyatan': 'Livyatan',
    'item.prehistoricreborn.livyatan_spawn_egg': 'Livyatan Spawn Egg',
    'block.prehistoricreborn.livyatan_egg': 'Livyatan Embryo Pod',
    'variant.prehistoricreborn.livyatan.pisco': 'Pisco',
    'variant.prehistoricreborn.livyatan.melville': 'Melville (the white whale)',
    'variant.prehistoricreborn.livyatan.beaumaris': 'Beaumaris',
    'variant.prehistoricreborn.livyatan.bahia': 'Bahia',
    'jade.prehistoricreborn.livyatan.colours': 'Colours: %s',
    'jade.prehistoricreborn.livyatan.echolocating': 'Echolocating (clicking)',
    'jade.prehistoricreborn.livyatan.located': 'Its clicks have located you!',
    'subtitles.prehistoricreborn.livyatan.ambient': 'Livyatan moans',
    'subtitles.prehistoricreborn.livyatan.call': 'Livyatan calls through the sea',
    'subtitles.prehistoricreborn.livyatan.click': 'Livyatan clicks',
    'subtitles.prehistoricreborn.livyatan.threat': 'Livyatan rumbles a threat',
    'subtitles.prehistoricreborn.livyatan.attack': 'Livyatan strikes',
    'subtitles.prehistoricreborn.livyatan.hurt': 'Livyatan cries in pain',
    'subtitles.prehistoricreborn.livyatan.death': 'Livyatan dies',
    'subtitles.prehistoricreborn.livyatan.calf': 'Livyatan calf whistles',
    'subtitles.prehistoricreborn.livyatan.blow': 'Livyatan blows',
})

HANDBOOK['livyatan'] = ('Livyatan',
    "Livyatan melvillei - \"Melville's Leviathan\", named in 2010 for the sea monster of the Bible and for Herman "
    "Melville, who wrote Moby-Dick - the raptorial sperm whale of the Miocene seas off Peru (the Pisco Formation, about "
    "9-10 million years ago; its teeth turn up in Chile, Australia, South Africa and California too). About 16 blocks "
    "long (13.5-17.5 m), a head of 3 m, and the largest biting teeth of any animal ever found - up to 36 cm - in BOTH "
    "jaws (today's sperm whale has none above). Mosasaurus in this mod is longer (film-sized) but far slimmer. Four "
    "colour schemes: Pisco, Melville (the white whale), Beaumaris and Bahia; a calf takes a parent's.\n\n"
    "Formula: Mosasaurus + Dolphin + Squid (needs a hatched Mosasaurus's DNA). A whale is a mammal: the lab grows the "
    "calf in an embryo pod - place it in water and the calf swims out.\n\n"
    "- It breathes air: it holds its breath for about five minutes, then comes up and BLOWS - a bushy spout thrown "
    "forward and to the left from its one blowhole - and fills its lungs in a few breaths.\n\n"
    "- Echolocation: the spermaceti organ in its head focused sound. While it hunts or is hungry it sends out trains "
    "of clicks (you hear them): everything swimming within 48 blocks is LOCATED - through murky water, darkness and "
    "round corners - and its prey glows for a moment. You can't hide from it in deep, dark water.\n\n"
    "- The stunning click (speculative - an old idea for sperm whales): close to its quarry it fires one huge click "
    "that stuns small fish and squid in front of it, and dazes you.\n\n"
    "- The battering ram: at a boat, a rival or anything big it charges with its jaws clamped and drives its great "
    "forehead into it (sperm whales have rammed and sunk ships - the Essex, 1820, the story behind Moby-Dick). The "
    "blow hurls you aside; a boat is smashed and you are thrown into the water.\n\n"
    "- Grip and tear: its teeth interlocked and sheared past each other. Its bites bleed; a big animal loses a chunk "
    "with each one. Anything up to your size it seizes and drags under; small prey is swallowed whole.\n\n"
    "- The apex hunter of its seas: it hunted whales of 7-10 m, seals, sharks and dolphins. It goes for dolphins, "
    "squid, turtles, fish, drowned, guardians, the Dunkleosteus, dinosaurs in the water - and you, in the water or "
    "in a boat, on sight. It fights the Mosasaurus: the two giants of the sea.\n\n"
    "- A pod (speculative: today's sperm whales live in pods): Livyatans tolerate each other, join each other's hunts "
    "and defend each other's calves.\n\n"
    "- Come up behind it and it slaps you away with its flukes. Now and then at the surface it breaches - the whole "
    "whale out of the water - and the crash swamps boats nearby.\n\n"
    "- A calf is born in the water, about 4 blocks long, and follows its mother. Stranded on land a whale can only "
    "flop back toward the water, and it dries out.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

HANDBOOK['dunkleosteus'] = ('Dunkleosteus',
    "The armoured giant of the Late Devonian seas, 370 million years ago - a placoderm, a fish with a head and chest "
    "of bone, about 7.5 blocks long (the classic 6-9 m; the latest studies make it nearer 4 m). The apex predator of "
    "Walking with Monsters and Sea Monsters. It is a fish: it breathes water and never leaves it. Four colour "
    "schemes: Monsters (Walking with Monsters), Cleveland, Grouper and Barred; the young take a parent's.\n\n"
    "Formula: Cod + Guardian + Pufferfish. Place its eggs in water (they lie on the bottom) and the fry swim off.\n\n"
    "- No teeth: bony blades. The edges of its jaw plates sharpen themselves as they grind together and shear like "
    "guillotines - one of the strongest bites of any fish. Its bite cuts through armour (it ignores half of it and "
    "wears it down fast), smashes a raised shield aside, and leaves bleeding wounds.\n\n"
    "- The fastest jaws: a linkage of bones throws its mouth open in a fiftieth of a second - the whole skull lifts "
    "as the lower jaw drops - and the water rushing in sucks small fish straight in, and pulls you toward the "
    "blades.\n\n"
    "- A slow cruiser and an ambusher: when hungry it lies in wait low in the water; come in front of it and it "
    "lunges with a burst of speed and a harder bite.\n\n"
    "- Armoured front, soft rear: blows and arrows from the front glance off its bony shield; its unarmoured back half "
    "and tail take extra damage. Get behind it.\n\n"
    "- It eats anything that swims: fish (small ones swallowed whole), squid, turtles - it crunches right through "
    "their shells - drowned, dolphins, swimmers, and dinosaurs that go into the water. It bites through boats.\n\n"
    "- It could not digest bones: some time after a big meal it coughs up a ball of them (bones and bone meal), like "
    "the boluses found with its fossils.\n\n"
    "- A cannibal: strange adults fight to the death, and a hungry adult eats the young of others (fossil Dunkleosteus "
    "carry bite wounds from their own kind). The fry keep to the shallows and snap up tiny fish.\n\n"
    "- Out of the water it can only flop back toward it - and it suffocates.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")



def shows_tooltip(item, line):
    """Is tooltip.<item> (line 1) / tooltip.<item>.2 (line 2) shown in game? The lab items and machines show both
    (item/lab/LabItem), the Raptor Clicker both, the Handbook only its summary; the spawn eggs, the egg blocks and the
    Targeting Laser show neither (their INFO lines are only the JEI information pages)."""
    if item.endswith('_spawn_egg') or (item.endswith('_egg') and item != 'hatched_egg') or item == 'targeting_laser':
        return False
    return not (item == 'paleontologists_handbook' and line == 2)


def lang():
    path = os.path.join(ASSETS, 'lang/en_us.json')
    with open(path) as f:
        data = json.load(f)
    # clear what earlier versions wrote, then write it all again
    stale = [k for k in data if k.startswith(f'jei.{NS}.info.') or k.startswith(f'handbook.{NS}.') or k.startswith(f'guidebook.{NS}.')
             or '.details.' in k or 'soft_tissue' in k
             or k in (f'creative.{NS}.section.genetics', f'creative.{NS}.section.laboratory')
             or (k.startswith(f'tooltip.{NS}.') and k not in LANG)
             or (k.startswith(f'gui.{NS}.lab.') and k not in LANG)
             or (k.startswith(f'jei.{NS}.') and k not in LANG)]
    for k in stale:
        del data[k]
    for kind, names in NAMES.items():
        for k, v in names.items():
            data[f'{kind}.{NS}.{k}'] = v
    for k, lines in INFO.items():
        if shows_tooltip(k, 1):
            data[f'tooltip.{NS}.{k}'] = lines[0]
        for i, line in enumerate(lines, 1):
            data[f'jei.{NS}.info.{k}.{i}'] = line
        if len(lines) > 1 and shows_tooltip(k, 2):
            data[f'tooltip.{NS}.{k}.2'] = lines[1]
    for event, (_, sub) in SOUNDS.items():
        data['subtitles.prehistoricreborn.' + event] = sub
    data.update(LANG)
    title, body = HANDBOOK['formulas']
    HANDBOOK['formulas'] = (title, body.replace('{formulas}', formula_lines()))
    for ch, (title, body) in HANDBOOK.items():
        data[f'handbook.{NS}.{ch}.title'] = title
        data[f'handbook.{NS}.{ch}.body'] = body
    w(path, data)


# (the Othnielia, the Segisaurus and the Leaellynasaura are in the shared taming and breeding chapters above)


# the Leptictidium (a mammal: the Snuffler pet) - its words, its chapter, and its place in the shared taming chapter
LANG.update({'subtitles.prehistoricreborn.footsteps_far': 'Heavy footsteps, far off'})
# the advancements' titles and descriptions (tools/advancements/gen.py)
import importlib.util as _ilu, os as _os
_spec = _ilu.spec_from_file_location('adv_gen', _os.path.join(_os.path.dirname(_os.path.abspath(__file__)), '..', 'advancements', 'gen.py'))
_adv = _ilu.module_from_spec(_spec); _spec.loader.exec_module(_adv)
LANG.update(_adv.LANG)
LANG.update({
    'message.prehistoricreborn.flier.sit': '%s settles down and stays',
    'message.prehistoricreborn.flier.imprinted': 'The %s hatchling has bonded with you',
    'message.prehistoricreborn.flier.follow': '%s follows you',
    'message.prehistoricreborn.flier.tamed': '%s trusts you now - it is yours',
    'message.prehistoricreborn.flier.trust': '%s takes it from your hand (trust %s / %s)',
})

# the Iguanodon (batch 1 of the 1.6 animals): its words
LANG.update({
    'entity.prehistoricreborn.iguanodon': 'Iguanodon',
    'item.prehistoricreborn.iguanodon_spawn_egg': 'Iguanodon Spawn Egg',
    'block.prehistoricreborn.iguanodon_egg': 'Iguanodon Egg',
    'variant.prehistoricreborn.iguanodon.evolution': 'Evolution (the park games)',
    'variant.prehistoricreborn.iguanodon.bernissart': 'Bernissart',
    'variant.prehistoricreborn.iguanodon.wealden': 'Wealden',
    'variant.prehistoricreborn.iguanodon.crystal_palace': 'Crystal Palace',
    'variant.prehistoricreborn.iguanodon.isle_of_wight': 'Isle of Wight',
    'jade.prehistoricreborn.iguanodon.colours': 'Colours: %s',
    'jade.prehistoricreborn.iguanodon.standing': 'Standing with its herd',
    'subtitles.prehistoricreborn.iguanodon.ambient': 'Iguanodon grunts',
    'subtitles.prehistoricreborn.iguanodon.call': 'Iguanodon calls',
    'subtitles.prehistoricreborn.iguanodon.alarm': 'Iguanodon sounds the alarm',
    'subtitles.prehistoricreborn.iguanodon.stand': 'Iguanodon herd bellows together',
    'subtitles.prehistoricreborn.iguanodon.attack': 'Iguanodon strikes',
    'subtitles.prehistoricreborn.iguanodon.stab': 'Iguanodon stabs with its thumb spike',
    'subtitles.prehistoricreborn.iguanodon.hurt': 'Iguanodon hurts',
    'subtitles.prehistoricreborn.iguanodon.death': 'Iguanodon dies',
    'subtitles.prehistoricreborn.iguanodon.calf': 'Iguanodon calf calls',
    'subtitles.prehistoricreborn.iguanodon.step': 'Footsteps',
})

HANDBOOK['iguanodon'] = ('Iguanodon',
    "The second dinosaur ever named (Gideon Mantell, 1825, from teeth like a giant iguana's) - a big plant-eater of "
    "the Early Cretaceous of Europe, about 10 metres long, on all fours or on two legs. Dozens of them were found "
    "together in a Belgian coal mine. Its famous thumb spike was first put on its nose! About 11 blocks long. Five "
    "colour schemes: Evolution (as in the park games), Bernissart, Wealden, Crystal Palace (after the old London "
    "statues) and Isle of Wight; a calf takes a parent's.\n\n"
    "Formula: Parasaurolophus + Horse + Armadillo (hatch a Parasaurolophus first).\n\n"
    "- A herd animal like the duck-bills: it grazes and browses, keeps watch, sounds the alarm, and runs on two legs. "
    "It eats fruit and berries too (its little finger could grasp them) - hand-feed it sweet berries or apples.\n\n"
    "- The THUMB SPIKES: corner one and it rears up and stabs down with them - a deep, bleeding wound (milk stops it) "
    "that knocks your shield aside.\n\n"
    "- Stand together: a herd of three or more healthy adults doesn't run from a predator - they stand shoulder to "
    "shoulder, face it, bellow and stab. A calf or a lone one still runs, and when the herd thins out, so do the rest.\n\n"
    "- The trek: every few days the herd sets off together across country to new nesting grounds, waiting for "
    "stragglers - and next time back the other way.\n\n"
    "Cannot be tamed, but a calf imprints on whoever hatches or feeds it.")


# the Tarbosaurus (batch 1 of the 1.6 animals): its words
LANG.update({
    'entity.prehistoricreborn.tarbosaurus': 'Tarbosaurus',
    'item.prehistoricreborn.tarbosaurus_spawn_egg': 'Tarbosaurus Spawn Egg',
    'block.prehistoricreborn.tarbosaurus_egg': 'Tarbosaurus Egg',
    'variant.prehistoricreborn.tarbosaurus.nemegt': 'Nemegt',
    'variant.prehistoricreborn.tarbosaurus.speckles': 'Speckles (the film)',
    'variant.prehistoricreborn.tarbosaurus.gobi': 'Gobi (feathered)',
    'variant.prehistoricreborn.tarbosaurus.crimson': 'Crimson (male)',
    'variant.prehistoricreborn.tarbosaurus.dune': 'Dune (female)',
    'jade.prehistoricreborn.tarbosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.tarbosaurus.gripping': 'Jaws locked!',
    'jade.prehistoricreborn.tarbosaurus.trail': 'Following a blood trail',
    'subtitles.prehistoricreborn.tarbosaurus.ambient': 'Tarbosaurus growls',
    'subtitles.prehistoricreborn.tarbosaurus.roar': 'Tarbosaurus roars',
    'subtitles.prehistoricreborn.tarbosaurus.attack': 'Tarbosaurus bites',
    'subtitles.prehistoricreborn.tarbosaurus.snarl': 'Tarbosaurus snarls',
    'subtitles.prehistoricreborn.tarbosaurus.rumble': 'Tarbosaurus rumbles',
    'subtitles.prehistoricreborn.tarbosaurus.hurt': 'Tarbosaurus hurts',
    'subtitles.prehistoricreborn.tarbosaurus.death': 'Tarbosaurus dies',
    'subtitles.prehistoricreborn.tarbosaurus.chirp': 'Baby Tarbosaurus chirps',
    'subtitles.prehistoricreborn.tarbosaurus.sniff': 'Tarbosaurus sniffs the air',
    'subtitles.prehistoricreborn.tarbosaurus.grip': 'Tarbosaurus growls through clenched jaws',
    'subtitles.prehistoricreborn.tarbosaurus.step': 'Heavy footsteps',
})

HANDBOOK['tarbosaurus'] = ('Tarbosaurus',
    "Tarbosaurus bataar, the \"alarming lizard\" - the T. rex's closest cousin, from the Nemegt Formation of the Gobi "
    "desert, Mongolia (about 70 million years ago): 10-12 metres and 5 tonnes, the top predator of its world (the "
    "Korean film \"Speckles\" is about one). Built like a slimmer T. rex, with a narrow skull and the smallest arms of "
    "any tyrannosaur. About 11 blocks long. Coats: Nemegt, Speckles (the film's), Gobi (a feathered coat), Crimson "
    "(males only) and Dune (females only); every hatchling has a spotted juvenile coat.\n\n"
    "Formula: T. rex + Wolf + Sniffer (hatch a T. rex first).\n\n"
    "- Like the T. rex: it attacks players and villagers on sight, hunts animals when hungry, and Tarbosaurus team up - "
    "one in a fight brings the others.\n\n"
    "- The LOCKING BITE: its lower jaw locked stiff - a bite on anything up to your size locks on. You are held in its "
    "jaws and shaken, every shake breaking bone (slower, weaker jumps). Hit it three times to break free, or it flings you "
    "aside when it lets go.\n\n"
    "- The NOSE: its eyes are a little worse than the T. rex's, but within 16 blocks it smells you out in the dark and "
    "through an invisibility potion (sneaking helps a bit). It follows the blood trail of anything badly wounded up to 64 "
    "blocks off - hurt and out in the open, expect it.\n\n"
    "- The tyrants' feud: a Tarbosaurus and a T. rex always fight when they meet.\n\n"
    "- Feeding the young: when it kills, the hatchlings of its family close by share the kill - fed, healed and growing "
    "faster.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")


# the Brontosaurus (batch 1 of the 1.6 animals): its words
LANG.update({
    'entity.prehistoricreborn.brontosaurus': 'Brontosaurus',
    'item.prehistoricreborn.brontosaurus_spawn_egg': 'Brontosaurus Spawn Egg',
    'block.prehistoricreborn.brontosaurus_egg': 'Brontosaurus Egg',
    'variant.prehistoricreborn.brontosaurus.evolution': 'Evolution (the park games)',
    'variant.prehistoricreborn.brontosaurus.excelsus': 'Excelsus',
    'variant.prehistoricreborn.brontosaurus.thunderhead': 'Thunderhead',
    'variant.prehistoricreborn.brontosaurus.parvus': 'Parvus',
    'variant.prehistoricreborn.brontosaurus.peabody': 'Peabody (the classic restoration)',
    'jade.prehistoricreborn.brontosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.brontosaurus.sparring': 'Neck sparring',
    'subtitles.prehistoricreborn.brontosaurus.ambient': 'Brontosaurus rumbles',
    'subtitles.prehistoricreborn.brontosaurus.call': 'Brontosaurus calls',
    'subtitles.prehistoricreborn.brontosaurus.rumble': 'Brontosaurus rumbles contentedly',
    'subtitles.prehistoricreborn.brontosaurus.mourn': 'Brontosaurus moans',
    'subtitles.prehistoricreborn.brontosaurus.threat': 'Brontosaurus bellows',
    'subtitles.prehistoricreborn.brontosaurus.attack': 'Brontosaurus strikes',
    'subtitles.prehistoricreborn.brontosaurus.spar': 'Brontosaurus swings its neck',
    'subtitles.prehistoricreborn.brontosaurus.hurt': 'Brontosaurus hurts',
    'subtitles.prehistoricreborn.brontosaurus.death': 'Brontosaurus dies',
    'subtitles.prehistoricreborn.brontosaurus.calf': 'Brontosaurus calf calls',
    'subtitles.prehistoricreborn.brontosaurus.step': 'Ground-shaking footsteps',
    'subtitles.prehistoricreborn.brontosaurus.thunder': 'Thunder stomp',
    'subtitles.prehistoricreborn.brontosaurus.infrasound': 'A deep rumble, far off',
})

HANDBOOK['brontosaurus'] = ('Brontosaurus',
    "The \"thunder lizard\" of the Late Jurassic Morrison Formation - the most famous dinosaur name of all. For a "
    "century it was called a mistake (an Apatosaurus by another name), until a 2015 study showed it really is a genus "
    "of its own. The Apatosaurus' closest cousin: a longer, higher, slimmer neck, taller shoulders and a slimmer body. "
    "At its true size about 22 blocks from nose to whip tip, its head carried about 9 blocks up. Five colour schemes: "
    "Evolution (as in the park games), Excelsus, Thunderhead, Parvus and Peabody (the classic museum restoration); a "
    "calf takes a parent's.\n\n"
    "Formula: Apatosaurus + Camel + Goat (make an Apatosaurus first). Give it room: an adult needs a big, open pen.\n\n"
    "- Everything in the Apatosaurus chapter goes for it too: the supersonic whip crack, the ground-shaking steps, the "
    "calves kept in the middle and ringed, the herd that mourns its dead, comforting the wounded, the stampede from "
    "fire. It browses a little higher.\n\n"
    "- The THUNDER STOMP: when it rears up and comes down, it lands like thunder - a boom heard far off and a shockwave "
    "that throws everything around it back, hurts it and slows it. Don't stand in front of a reared-up Brontosaurus.\n\n"
    "- The NECK SLAM: stand beside it in a fight and it swings its long neck sideways into you - you are knocked far "
    "aside (scientists think the necks of these sauropods were weapons).\n\n"
    "- Neck sparring: now and then two adult males stand side by side and slam their necks together in turn until one "
    "gives up and walks off. No real wounds.\n\n"
    "- The infrasound rumble: it keeps in touch with its herd by a deep rumble heard far off. A lone one walks to the "
    "call; when one spots a predator its alarm rumble puts every Brontosaurus nearby on guard.\n\n"
    "- Peaceful, fights back. It never pairs with an Apatosaurus.\n\n"
    "Cannot be tamed: it is far too big.")


# the Stygimoloch (batch 1 of the 1.6 animals): its words
LANG.update({
    'entity.prehistoricreborn.stygimoloch': 'Stygimoloch',
    'item.prehistoricreborn.stygimoloch_spawn_egg': 'Stygimoloch Spawn Egg',
    'block.prehistoricreborn.stygimoloch_egg': 'Stygimoloch Egg',
    'variant.prehistoricreborn.stygimoloch.fallen_kingdom': 'Fallen Kingdom (the film)',
    'variant.prehistoricreborn.stygimoloch.styx': 'Styx',
    'variant.prehistoricreborn.stygimoloch.dracorex': 'Dracorex',
    'variant.prehistoricreborn.stygimoloch.prairie': 'Prairie',
    'jade.prehistoricreborn.stygimoloch.colours': 'Colours: %s',
    'jade.prehistoricreborn.stygimoloch.restless': 'Restless: ramming its pen',
    'jade.prehistoricreborn.stygimoloch.display': 'Crown display',
    'subtitles.prehistoricreborn.stygimoloch.ambient': 'Stygimoloch grunts',
    'subtitles.prehistoricreborn.stygimoloch.call': 'Stygimoloch bellows',
    'subtitles.prehistoricreborn.stygimoloch.threat': 'Stygimoloch snorts a warning',
    'subtitles.prehistoricreborn.stygimoloch.display': 'Stygimoloch rattles its crown',
    'subtitles.prehistoricreborn.stygimoloch.attack': 'Stygimoloch butts',
    'subtitles.prehistoricreborn.stygimoloch.hurt': 'Stygimoloch hurts',
    'subtitles.prehistoricreborn.stygimoloch.death': 'Stygimoloch dies',
    'subtitles.prehistoricreborn.stygimoloch.calf': 'Stygimoloch calf bleats',
    'subtitles.prehistoricreborn.stygimoloch.step': 'Footsteps',
    'subtitles.prehistoricreborn.stygimoloch.step_run': 'Quick footsteps',
})

HANDBOOK['stygimoloch'] = ('Stygimoloch',
    "Stygimoloch spinifer, the \"horned devil from the river Styx\" (named after Hell Creek, Montana, at the very end of "
    "the Cretaceous): a dome-head about 3 metres long and 80 kg, its tall, narrow dome ringed by a crown of long horns. "
    "Some scientists think it is really a half-grown Pachycephalosaurus. In Jurassic World: Fallen Kingdom \"Stiggy\" "
    "rams its way out of its cell and bowls over the guards. About 3 blocks long. Four colour schemes: Fallen Kingdom (the "
    "film's), Styx, Dracorex and Prairie; a calf takes a parent's.\n\n"
    "Formula: Pachycephalosaurus + Goat + Rabbit (hatch a Pachycephalosaurus first).\n\n"
    "- A dome-head through and through: everything in the Pachycephalosaurus chapter goes for it too - it warns you off, "
    "then rams; it holds a grudge against whoever taunts it (hit it, throw or shoot at it, ring a bell or blow a horn "
    "near it) and rams down the door you hide behind; blows from the front glance off its skull. Smaller and quicker.\n\n"
    "- The spiked ram: its horns rake whatever it rams - a bleeding wound, deeper with each ram (milk stops it).\n\n"
    "- The bowling charge: a charge bowls over everything smaller in its way, not just what it is after - knocked aside "
    "and off its feet.\n\n"
    "- The restless captive: shut it in a small pen and before long it gets restless and rams the walls. Planks, fences, "
    "bars, hay and mud bricks give way after a few rams; stone holds it. Build its pen big - or of "
    "stone.\n\n"
    "- The crown display: before it charges it lowers its head and swings it slowly from side to side to show off its "
    "horns, with a rattling snort. Rival males do it to each other too.\n\n"
    "- Males and females breed like the Pachycephalosaurus (they never pair with one).\n\n"
    "Cannot be tamed, but a calf imprints on whoever hatches or feeds it.")


# the Utahraptor (batch 1 of the 1.6 animals): its words
LANG.update({
    'entity.prehistoricreborn.utahraptor': 'Utahraptor',
    'item.prehistoricreborn.utahraptor_spawn_egg': 'Utahraptor Spawn Egg',
    'block.prehistoricreborn.utahraptor_egg': 'Utahraptor Egg',
    'variant.prehistoricreborn.utahraptor.cedar': 'Cedar',
    'variant.prehistoricreborn.utahraptor.moab': 'Moab',
    'variant.prehistoricreborn.utahraptor.prikosis': 'Prikosis',
    'variant.prehistoricreborn.utahraptor.ostrom': 'Ostrom',
    'variant.prehistoricreborn.utahraptor.snowfield': 'Snowfield',
    'jade.prehistoricreborn.utahraptor.colours': 'Colours: %s',
    'jade.prehistoricreborn.utahraptor.owner': 'Tamed by %s',
    'jade.prehistoricreborn.utahraptor.friend': 'Imprinted on %s',
    'jade.prehistoricreborn.utahraptor.saddled': 'Saddled',
    'jade.prehistoricreborn.utahraptor.staying': 'Staying',
    'jade.prehistoricreborn.utahraptor.leader': 'Pack leader',
    'jade.prehistoricreborn.utahraptor.pinning': 'Pinning its prey',
    'jade.prehistoricreborn.utahraptor.fighting': 'Dominance fight',
    'jade.prehistoricreborn.utahraptor.display': 'Crest display',
    'message.prehistoricreborn.utahraptor.imprinted': 'The baby Utahraptor (%s) imprints on you: hand-feed it raw beef to bond with it',
    'subtitles.prehistoricreborn.utahraptor.ambient': 'Utahraptor chirrs',
    'subtitles.prehistoricreborn.utahraptor.call': 'Utahraptor barks to its family',
    'subtitles.prehistoricreborn.utahraptor.roar': 'Utahraptor screeches',
    'subtitles.prehistoricreborn.utahraptor.threat': 'Utahraptor hisses',
    'subtitles.prehistoricreborn.utahraptor.attack': 'Utahraptor snaps',
    'subtitles.prehistoricreborn.utahraptor.pin': 'Utahraptor tears at its prey',
    'subtitles.prehistoricreborn.utahraptor.hurt': 'Utahraptor hurts',
    'subtitles.prehistoricreborn.utahraptor.death': 'Utahraptor dies',
    'subtitles.prehistoricreborn.utahraptor.fight': 'Utahraptors fight',
    'subtitles.prehistoricreborn.utahraptor.mate_call': 'Utahraptor mate call',
    'subtitles.prehistoricreborn.utahraptor.breath': 'Utahraptor breathes',
    'subtitles.prehistoricreborn.utahraptor.chirp': 'Baby Utahraptor chirps',
    'subtitles.prehistoricreborn.utahraptor.step': 'Heavy footsteps',
    'subtitles.prehistoricreborn.utahraptor.step_run': 'Heavy footsteps run',
})


LANG.update({
    'entity.prehistoricreborn.leptictidium': 'Leptictidium',
    'item.prehistoricreborn.leptictidium_spawn_egg': 'Leptictidium Spawn Egg',
    'block.prehistoricreborn.leptictidium_egg': 'Leptictidium Embryo Pods',
    'variant.prehistoricreborn.leptictidium.new_dawn': 'New Dawn (Walking with Beasts)',
    'variant.prehistoricreborn.leptictidium.messel': 'Messel (russet)',
    'variant.prehistoricreborn.leptictidium.checkered': 'Checkered',
    'variant.prehistoricreborn.leptictidium.agouti': 'Agouti',
    'jade.prehistoricreborn.leptictidium.colours': 'Colours: %s',
    'jade.prehistoricreborn.leptictidium.upright': 'Up on its hind legs, watching',
    'jade.prehistoricreborn.leptictidium.pointing': 'Pointing out a smell',
    'jade.prehistoricreborn.leptictidium.snuffling': 'Snuffling in the litter',
    'message.prehistoricreborn.leptictidium.sniffed': '%s sniffs out %s to the %s, %s blocks away',
    'message.prehistoricreborn.leptictidium.danger.infested': 'silverfish hiding in the stone',
    'message.prehistoricreborn.leptictidium.danger.tripwire': 'a tripwire',
    'message.prehistoricreborn.leptictidium.danger.tnt': 'TNT',
    'message.prehistoricreborn.leptictidium.danger.shrieker': 'a sculk shrieker',
    'message.prehistoricreborn.leptictidium.danger.sensor': 'a sculk sensor',
    'message.prehistoricreborn.leptictidium.danger.spawner': 'a monster spawner',
    'message.prehistoricreborn.leptictidium.dir.north': 'north',
    'message.prehistoricreborn.leptictidium.dir.north_east': 'north-east',
    'message.prehistoricreborn.leptictidium.dir.east': 'east',
    'message.prehistoricreborn.leptictidium.dir.south_east': 'south-east',
    'message.prehistoricreborn.leptictidium.dir.south': 'south',
    'message.prehistoricreborn.leptictidium.dir.south_west': 'south-west',
    'message.prehistoricreborn.leptictidium.dir.west': 'west',
    'message.prehistoricreborn.leptictidium.dir.north_west': 'north-west',
    'subtitles.prehistoricreborn.leptictidium.ambient': 'Leptictidium squeaks',
    'subtitles.prehistoricreborn.leptictidium.chirp': 'Leptictidium chirps happily',
    'subtitles.prehistoricreborn.leptictidium.alarm': 'Leptictidium squeals an alarm',
    'subtitles.prehistoricreborn.leptictidium.threat': 'Leptictidium hisses',
    'subtitles.prehistoricreborn.leptictidium.attack': 'Leptictidium nips',
    'subtitles.prehistoricreborn.leptictidium.sniff': 'Leptictidium sniffs',
    'subtitles.prehistoricreborn.leptictidium.hurt': 'Leptictidium squeals',
    'subtitles.prehistoricreborn.leptictidium.death': 'Leptictidium dies',
    'subtitles.prehistoricreborn.leptictidium.pup': 'Leptictidium pup squeaks',
})
HANDBOOK['leptictidium'] = ('Leptictidium',
    "Leptictidium - a little insect-eating MAMMAL (not a dinosaur) of the Middle Eocene rainforest, about 47 million "
    "years ago, known from the oil shales of the Messel pit near Darmstadt, Germany, where whole skeletons were found "
    "with the outline of their fur and their last meals still in their stomachs: insects, lizards, small mammals - and "
    "leaves and sand. Three species there: L. auderiense (~60 cm), L. nasutum (~75 cm, \"the nosed one\") and "
    "L. tobieni (~90 cm). Most of that is tail: very long and thin, with 42-43 vertebrae - more than almost any other "
    "mammal. A long, narrow skull with a long, mobile snout like an elephant shrew's, big ears, short arms with small, "
    "almost human five-fingered hands, and long, powerful hind legs: it went about on two legs, either hopping like a "
    "little kangaroo or bounding like a sengi - scientists still argue which. It left no living relatives. Walking with "
    "Beasts (\"New Dawn\") followed a mother and her young through the forest: always nervous, always hungry, quick "
    "as a whip, prey for the Gastornis - and one of the few that lived through the volcanic gas. About 0.8 blocks "
    "long; its hips come up to your ankle. A mammal lays no eggs: the lab grows its pups in embryo pods. Four colour "
    "schemes: New Dawn (after the series: warm brown, a pale belly, pale lines along the flanks), Messel (a russet "
    "sengi's grizzled coat), Checkered (chequers down the back, a dark rump) and Agouti (grizzled grey-brown, a white "
    "eye-ring, a dark tail tip).\n\n"
    "Formula: Rabbit + Fox + Armadillo.\n\n"
    "Wild:\n\n"
    "- The hop: running, it bounds on its two long hind legs, both feet together, its tail out behind as a "
    "counterweight. Pottering about slowly it goes on all fours, nose to the ground, its little hands touching down.\n\n"
    "- Skittish: anything bigger that comes near - a hunting dinosaur, a monster, a fox, a cat, a wolf, a player "
    "walking up - and it freezes, rears up on its hind legs with its ears pricked and its snout twitching, and "
    "watches. If it comes closer, or comes for it, it bolts: an alarm squeal, a drum of its hind feet, then zig-zag "
    "hops - and the others near it run too. A blow aimed at an alert or fleeing one may miss as it hops aside. Sneak "
    "up, or hold out a spider eye, and it lets you come close.\n\n"
    "- Always hungry: a minute after a meal it is snuffling through the leaf litter again - grass, dirt, podzol, moss, "
    "leaves, mud - its long snout working from side to side, and turning up beetles and grubs. It hunts silverfish, "
    "endermites and tadpoles (its nip kills them fast) and snaps up spider eyes and seeds lying about.\n\n"
    "- Prey for every hunter bigger than itself. It never hunts players; cornered, it nips.\n\n"
    "As a pet - the Snuffler (tame it with spider eyes, about 1 in 3; raw rabbit, chicken or fish, then berries, less "
    "often):\n\n"
    "- Hidden dangers: near you, its twitching nose finds what you can't see - silverfish hiding in infested stone, a "
    "tripwire or a block of TNT, a sculk sensor or shrieker, a monster spawner behind a wall (within 10 blocks of you; "
    "5 up and down). It squeaks, stands up on its hind legs and points its snout at it, the spot sparkles for a few "
    "seconds, and you are told what it smelled, which way and how far. Each spot only once every few minutes.\n\n"
    "- Pest control: it hunts the silverfish and endermites near you.\n\n"
    "- It greets you with a happy chirp, never sees you as a threat, sits, follows or wanders at your word, and two of "
    "yours fed spider eyes breed (a clutch of embryo pods; the pups are yours).")
# (its place in the shared taming chapter is in the chapter itself, above)

# the Dodo (a bird: the gardener pet) - its card, its words, its chapter, and its place in the shared taming and breeding chapters
DINOS['dodo'] = ('Dodo', 'Chicken + Parrot + Pig',
                 'Tameable (easily): hand-feed it a melon slice (about 1 in 2; apples and berries 1 in 4, seeds and roots less often).',
                 'The flightless giant pigeon of Mauritius: a plump grey bird with a huge hooked beak, stubby wings and a curly '
                 'tail tuft. Fearless of people (that is how it died out), clumsy when it runs, mad about melons; a flock '
                 'squabbles over every slice. A tamed female lays eggs; a pet is the dodo-tree gardener - it picks up seeds '
                 'and saplings and plants them, and they sprout at once. Four colour schemes.')
LANG.update({
    'entity.prehistoricreborn.dodo': 'Dodo',
    'item.prehistoricreborn.dodo_spawn_egg': 'Dodo Spawn Egg',
    'block.prehistoricreborn.dodo_egg': 'Dodo Egg',
    'variant.prehistoricreborn.dodo.savery': 'Savery (the classic blue-grey)',
    'variant.prehistoricreborn.dodo.mauritius': 'Mauritius (brown-grey)',
    'variant.prehistoricreborn.dodo.reunion': 'Reunion (the white dodo)',
    'variant.prehistoricreborn.dodo.ice_age': 'Ice Age',
    'jade.prehistoricreborn.dodo.colours': 'Colours: %s',
    'jade.prehistoricreborn.dodo.flock': 'Flock of %s',
    'jade.prehistoricreborn.dodo.display': 'Flapping its wings',
    'jade.prehistoricreborn.dodo.planting': 'Carrying something to plant',
    'jade.prehistoricreborn.dodo.planted': 'Has planted %s',
    'jade.prehistoricreborn.dodo.laying': 'Well fed: laying eggs',
    'subtitles.prehistoricreborn.dodo.ambient': 'Dodo coos',
    'subtitles.prehistoricreborn.dodo.call': 'Dodo honks happily',
    'subtitles.prehistoricreborn.dodo.alarm': 'Dodo squawks',
    'subtitles.prehistoricreborn.dodo.threat': 'Dodo honks and hisses',
    'subtitles.prehistoricreborn.dodo.attack': 'Dodo pecks',
    'subtitles.prehistoricreborn.dodo.hurt': 'Dodo squawks in pain',
    'subtitles.prehistoricreborn.dodo.death': 'Dodo dies',
    'subtitles.prehistoricreborn.dodo.chick': 'Dodo chick peeps',
})
HANDBOOK['dodo'] = ('Dodo',
    "The dodo, Raphus cucullatus - a flightless giant pigeon (its closest living relative is the Nicobar pigeon) from the "
    "island of Mauritius in the Indian Ocean. Dutch sailors found it in 1598; the last widely accepted sighting was in "
    "1662, and it was gone by about 1700 - hunted, and its nests raided by the pigs, rats and monkeys the ships brought. "
    "About 62-75 cm tall and 10-18 kg: a plump body of soft grey or brownish plumage, a bare grey face, a huge hooked "
    "beak (the upper bill nearly twice as long as the skull), stubby wings with pale quills, a tuft of curly feathers on "
    "its rump and stout yellow legs with black claws. It ate fallen fruit, seeds, nuts and roots, and swallowed stones "
    "to grind them in its gizzard. With no predators on its island it was entirely fearless of people. It laid one white "
    "egg in a nest on the ground. In this mod it stands about 0.7 blocks tall. In Ice Age (2002) a flock of comic "
    "dodos guard \"the last three melons\"; in ARK it is the easiest animal to tame and the tamed females lay eggs. Four "
    "colour schemes: Savery (Roelant Savery's \"Edwards's Dodo\" of 1626, the classic blue-grey), Mauritius "
    "(brown-grey), Reunion (the legendary white dodo of Reunion island - in truth a mistake or an albino) and Ice Age "
    "(lavender-grey).\n\n"
    "Formula: Chicken + Parrot + Pig.\n\n"
    "Wild:\n\n"
    "- Fearless: it never runs from you. It waddles up to look at you, cocks its head, and flaps and honks if you hold "
    "out food; hit it and it squawks, flaps its wings and pecks back.\n\n"
    "- It does run from real hunters - the hunting dinosaurs, monsters, wolves, foxes and cats - with an alarm squawk "
    "the whole flock follows; but it is clumsy, and now and then trips over its own feet as it runs.\n\n"
    "- Mad about melons: a melon slice lying about within 20 blocks and the flock rushes it, flapping and honking, and "
    "squabbles over it; a wild one pecks a melon block to pieces and the flock fights for the "
    "slices. A tamed one never touches your melon blocks.\n\n"
    "- Always pecking about: fruit, berries and seeds lying on the ground, the berries on a sweet berry bush, the seeds "
    "in the grass. A flock keeps together and roosts at night.\n\n"
    "As a pet (tame it with melon slices, about 1 in 2 - apples and berries, seeds and roots less often):\n\n"
    "- The dodo-tree gardener: near you it picks up the seeds, saplings, carrots and potatoes lying about and plants "
    "them - crops in empty farmland, saplings on open ground - and what it plants sprouts at once (\"gizzard-sown\": the "
    "old story that the dodo tree, the tambalacoque, could only grow from seeds that had passed through a dodo).\n\n"
    "- Eggs: a tamed female you have fed by hand lays an egg every few minutes while she is well fed.\n\n"
    "- It greets you with a wing-flapping honk, sits, follows or wanders at your word, and two of yours fed melon slices "
    "breed (one big white egg; the chick is yours).")
# (its place in the shared taming and breeding chapters is in the chapters themselves, above)


# the Kairuku (the giant penguin) - its words and its chapter
LANG.update({
    'entity.prehistoricreborn.kairuku': 'Kairuku',
    'item.prehistoricreborn.kairuku_spawn_egg': 'Kairuku Spawn Egg',
    'block.prehistoricreborn.kairuku_egg': 'Kairuku Egg',
    'variant.prehistoricreborn.kairuku.otago': 'Otago (the museum reconstruction)',
    'variant.prehistoricreborn.kairuku.sooty': 'Sooty',
    'variant.prehistoricreborn.kairuku.fledgling': 'Fledgling (moulting its down)',
    'variant.prehistoricreborn.kairuku.waewaeroa': 'Waewaeroa (speckled, long-legged)',
    'jade.prehistoricreborn.kairuku.plumage': 'Plumage: %s',
    'jade.prehistoricreborn.kairuku.brooding': 'Brooding its egg on its feet',
    'jade.prehistoricreborn.kairuku.huddling': 'Huddling with the colony',
    'jade.prehistoricreborn.kairuku.sliding': 'Tobogganing on its belly',
    'subtitles.prehistoricreborn.kairuku.ambient': 'Kairuku grunts',
    'subtitles.prehistoricreborn.kairuku.call': 'Kairuku calls',
    'subtitles.prehistoricreborn.kairuku.bray': 'Kairuku brays its display',
    'subtitles.prehistoricreborn.kairuku.chick': 'Kairuku chick peeps',
    'subtitles.prehistoricreborn.kairuku.threat': 'Kairuku honks a threat',
    'subtitles.prehistoricreborn.kairuku.attack': 'Kairuku pecks',
    'subtitles.prehistoricreborn.kairuku.swim': 'Kairuku calls under water',
    'subtitles.prehistoricreborn.kairuku.hurt': 'Kairuku cries out',
    'subtitles.prehistoricreborn.kairuku.death': 'Kairuku dies',
})
INFO['kairuku_egg'] = ['A single big penguin egg in a ring of pebbles: incubate it (Incubator, Peat Moss), or place it and let it '
                       'hatch - an adult Kairuku stands over it with the egg on its feet, and brooded it hatches sooner.',
                       'DNA formula: Chicken + Dolphin + Salmon.']
HANDBOOK['kairuku'] = ('Kairuku',
    "Kairuku - a giant PENGUIN (a bird, not a dinosaur) of the Late Oligocene seas of New Zealand, about 27-25 million "
    "years ago, when much of the country was a scatter of low islands. K. grebneffi and K. waitaki come from the Kokoamu "
    "Greensand of North Otago and South Canterbury (Ksepka, Fordyce and colleagues reconstructed the skeleton in 2012, with "
    "the king penguin as their guide); K. waewaeroa - \"long legs\" - from Kawhia Harbour, found by schoolchildren on a "
    "field trip and named in 2021. About 1.3 m tall standing (waewaeroa up to 1.38 m) and ~60 kg, half as heavy again as an "
    "emperor penguin: the longest flippers of any penguin, living or fossil, and a long, slender, straight bill - a spear "
    "for fish and squid. Its name is Maori: kai, food + ruku, to dive. It probably dived deeper and swam farther than "
    "living penguins, bred on rocky outcrops, and was hunted by sharks and squalodont dolphins. In ARK it is a docile "
    "colony bird that waddles clumsily, swims superbly and keeps survivors warm. About 1.3 blocks tall - a little taller "
    "than a player's waist and chest; its bill is a third of a block long. Four plumages: Otago (the museum "
    "reconstruction: grey-black back and flippers, a white front, a pale stripe on the lower bill), Sooty (smoky brown-black, "
    "a grey front), Fledgling (a brownish juvenile moulting out of its down) and Waewaeroa (speckled, a dark breast band, an "
    "orange bill stripe, pink feet); a chick takes a parent's, and wears its down.\n\n"
    "Formula: Chicken + Dolphin + Salmon.\n\n"
    "- Flies under water: in deep water it tips forward and beats its long flippers like wings - three times as fast as "
    "it walks, faster still after a fish - steering straight to its prey in three dimensions, diving to it and stabbing it "
    "with its bill. It holds its breath for two minutes and comes up for air.\n\n"
    "- Porpoising: fleeing a sea predator - the Mosasaurus, the Livyatan, the Dunkleosteus - it races away just under "
    "the surface, leaping clear of the water in arcs to breathe without slowing, and makes for the shore.\n\n"
    "- On land it waddles slowly, rocking from foot to foot, its flippers held out - but on snow and ice (and down "
    "slopes when it flees) it drops onto its belly and TOBOGGANS, pushing with its feet and rowing with its flippers, "
    "more than twice as fast. Out of the water it shakes itself dry.\n\n"
    "- A colony on the coast: it keeps near the water (wandered far inland it heads back to the shore). Now and then an "
    "adult gives the ECSTATIC DISPLAY - head and bill thrown straight up to the sky, the chest swelled, the flippers "
    "spread, the long braying call - to its mate (they display facing each other) or to the colony, and it is catching: "
    "a braying chorus rolls through the colony. Pairs PREEN each other (and it preens itself).\n\n"
    "- The egg on its feet: a pair lays a single egg in a ring of pebbles; the parents take turns standing over it, the "
    "egg on their feet and the belly fold let down over it - brooded, it hatches sooner. The brooding bird honks at "
    "anything that comes close but stays on the egg. An adult that has just eaten feeds a begging chick.\n\n"
    "- The huddle: at night, in the cold, in snow or a storm, the colony huddles close together, flippers tight, heads "
    "drawn in; the chicks keep together in a creche. Stand among a huddle of three or more and you don't freeze (powder "
    "snow). A Kairuku never freezes.\n\n"
    "- Fish-eater: hungry, it goes fishing - cod, salmon, tropical fish and squid (never a pufferfish) - and snaps up raw "
    "fish lying about. Hand-feed it raw cod, salmon or tropical fish: a pair fed fish breeds, a chick fed fish imprints "
    "on you.\n\n"
    "- Harmless: it never hunts anything but fish. Hit it up close and it pecks back with its bill, then runs; a parent "
    "pecks at whatever goes for its chick. A big predator it simply flees, and every big hunter takes it.\n\n"
    "Cannot be tamed, but a chick imprints on whoever hatches or feeds it.")


LANG.update({
    'entity.prehistoricreborn.cearadactylus': 'Cearadactylus',
    'item.prehistoricreborn.cearadactylus_spawn_egg': 'Cearadactylus Spawn Egg',
    'block.prehistoricreborn.cearadactylus_egg': 'Cearadactylus Eggs',
    'variant.prehistoricreborn.cearadactylus.aviary': 'Aviary (the park look)',
    'variant.prehistoricreborn.cearadactylus.santana': 'Santana',
    'variant.prehistoricreborn.cearadactylus.heron': 'Heron',
    'variant.prehistoricreborn.cearadactylus.tropicbird': 'Tropicbird',
    'jade.prehistoricreborn.cearadactylus.colours': 'Colours: %s',
    'jade.prehistoricreborn.cearadactylus.stamina': 'Flight stamina: %s%%',
    'jade.prehistoricreborn.cearadactylus.skimming': 'Skimming the water for fish',
    'jade.prehistoricreborn.cearadactylus.perched': 'Perched, watching',
    'jade.prehistoricreborn.cearadactylus.mobbing': 'Mobbing %s',
    'subtitles.prehistoricreborn.cearadactylus.ambient': 'Cearadactylus croaks',
    'subtitles.prehistoricreborn.cearadactylus.call': 'Cearadactylus calls its colony',
    'subtitles.prehistoricreborn.cearadactylus.threat': 'Cearadactylus screeches a warning',
    'subtitles.prehistoricreborn.cearadactylus.attack': 'Cearadactylus snaps its jaws',
    'subtitles.prehistoricreborn.cearadactylus.hurt': 'Cearadactylus squawks',
    'subtitles.prehistoricreborn.cearadactylus.death': 'Cearadactylus dies',
    'subtitles.prehistoricreborn.cearadactylus.chick': 'Cearadactylus chick begs',
})
HANDBOOK['cearadactylus'] = ('Cearadactylus',
    "A toothed pterosaur of the Early Cretaceous lagoons of Ceara, Brazil (the Santana and Romualdo rocks, about 110 "
    "million years ago) - not a dinosaur, a flying reptile: about four and a half blocks of wing, some 15 kg, a long, "
    "low skull with no crest and jaws that widen at the tip into a \"rosette\" of huge curved fangs that interlock when "
    "they close - a trap for slippery fish. Its name means \"the cruel finger from Ceara\". Four colour schemes: "
    "Aviary (the park look), Santana, Heron and Tropicbird.\n\n"
    "Formula: Dimorphodon + Salmon + Parrot.\n\n"
    "- The skim: hungry, it flies out over open water, lines up a long, straight run and drops to the surface - "
    "wings held out stiff, neck reaching down, jaws open, the toothed tip slicing the water - and snaps up any fish "
    "it meets. A catch, and it climbs away to a perch to swallow it; nothing, and it comes round for another pass.\n\n"
    "- Perches high: between flights it settles on a cliff top or a treetop and comes back to its roost. On the "
    "ground it walks on all fours on its folded wings, and it takes off with the quad launch - a crouch and a vault "
    "off its arms into one deep wingbeat. It soars more than it flaps, so it can stay up for a long time.\n\n"
    "- The snatch, strictly small: a chick, a young rabbit, a frog, a tadpole, a fish flapping on the bank, the "
    "tiniest hatchlings - taken in the rosette of its jaws (never in its weak feet) and carried off to a perch. Never "
    "players, never anyone's pet.\n\n"
    "- It does not hunt people. But in Crichton's Jurassic Park the aviary's Cearadactylus was \"extremely "
    "aggressive\": come near its eggs or chicks and it screeches a warning; stay, and it climbs and DIVES at you again "
    "and again, and its colony call brings every adult around to join in. Hit one and the colony mobs you as well.\n\n"
    "- Wary of the big hunters: a large meat-eater coming close, or one biting it, and it launches into the air and "
    "gets away. Big eyes: it sees far, further still from on high.\n\n"
    "- Active by day; it rests at night.\n\n"
    "Cannot be tamed, and it is no mount (the flying mounts: the Pteranodon and the big pterosaurs).")
for _k in HANDBOOK:
    _t, _x = HANDBOOK[_k]
    if 'snowballs, or let a big animal step in - they back off from it.' in _x:
        _x = _x.replace('snowballs, or let a big animal step in - they back off from it.',
                        'snowballs, or let a big animal step in - they back off from it. Cearadactylus colonies are the '
                        'same: a warning screech, then dives from the air.', 1)
    if 'The Dimorphodon only takes chicks, kits, silverfish and the tiniest dinosaurs.' in _x:
        _x = _x.replace('The Dimorphodon only takes chicks, kits, silverfish and the tiniest dinosaurs.',
                        'The Dimorphodon only takes chicks, kits, silverfish and the tiniest dinosaurs; the Cearadactylus '
                        'only fish, frogs, chicks and young rabbits, in its jaws.', 1)
    HANDBOOK[_k] = (_t, _x)


# Hyaenodon (wave 4: the Cenozoic mammals)
LANG.update({
    'entity.prehistoricreborn.hyaenodon': 'Hyaenodon',
    'item.prehistoricreborn.hyaenodon_spawn_egg': 'Hyaenodon Spawn Egg',
    'block.prehistoricreborn.hyaenodon_egg': 'Hyaenodon Embryo Pod',
    'variant.prehistoricreborn.hyaenodon.land_of_giants': 'Land of Giants (Walking with Beasts)',
    'variant.prehistoricreborn.hyaenodon.white_river': 'White River',
    'variant.prehistoricreborn.hyaenodon.brindle': 'Brindle',
    'variant.prehistoricreborn.hyaenodon.tundra': 'Tundra',
    'jade.prehistoricreborn.hyaenodon.coat': 'Coat: %s',
    'jade.prehistoricreborn.hyaenodon.pack': 'Pack of %s, rank %s',
    'jade.prehistoricreborn.hyaenodon.mobbing': 'Mobbing a %s',
    'subtitles.prehistoricreborn.hyaenodon.ambient': 'Hyaenodon growls',
    'subtitles.prehistoricreborn.hyaenodon.call': 'Hyaenodon whoops',
    'subtitles.prehistoricreborn.hyaenodon.yip': 'Hyaenodons yip',
    'subtitles.prehistoricreborn.hyaenodon.threat': 'Hyaenodon snarls',
    'subtitles.prehistoricreborn.hyaenodon.attack': 'Hyaenodon jaws crunch',
    'subtitles.prehistoricreborn.hyaenodon.hurt': 'Hyaenodon yelps',
    'subtitles.prehistoricreborn.hyaenodon.death': 'Hyaenodon dies',
    'subtitles.prehistoricreborn.hyaenodon.pup': 'Hyaenodon pup squeals',
    'subtitles.prehistoricreborn.hyaenodon.breath': 'Hyaenodon breathes',
    'subtitles.prehistoricreborn.hyaenodon.step': 'Padded footsteps',
    'subtitles.prehistoricreborn.hyaenodon.step_run': 'Running paws',
})
HANDBOOK['hyaenodon'] = ('Hyaenodon',
    "Hyaenodon gigas - not a dinosaur, not a dog, cat or hyena, but a MAMMAL of an extinct order of its own, the "
    "hyaenodonts (the old \"creodonts\"): a giant hypercarnivore of the late Eocene and Oligocene of Asia, about a "
    "metre at the shoulder and over two metres long with a long tail, heavier than a lion. Its skull was HUGE - about "
    "half a metre long, low and narrow with a tall crest for the jaw muscles - and its mouth was lined with long "
    "canines and three pairs of blade-like shearing teeth; it walked on short, sturdy legs, half flat-footed. Walking "
    "with Beasts (\"Land of Giants\") shows them circling a newborn Indricotherium calf; in ARK they are cowards alone "
    "and bold in a pack. Four coats: Land of Giants (Walking with Beasts' grizzled grey-brown), White River (spotted, "
    "like the badlands' H. horridus), Brindle (striped) and Tundra (pale).\n\n"
    "Formula: Wolf + Fox + Hoglin.\n\n"
    "- Born in the lab: a mammal lays no eggs - the lab grows the pup in an EMBRYO POD (as for the Smilodon) that "
    "hatches like an egg; a breeding pair leaves a pod at its den.\n\n"
    "- Packs: one that starts a hunt whoops and the others join in - one drives the quarry, the others run wide to its "
    "flanks and cut it off. A PACK (two or more) hunts you on sight; a lone one only when you are hurt or asleep - and "
    "keeps its distance otherwise. With the pack it takes big game: horses, cows, plant-eaters up to three times its "
    "size.\n\n"
    "- The bone-crushing bite: its jaws crack bone. A bite goes partly THROUGH your armour, wears the armour down, and "
    "a raised shield is cracked aside (down for five seconds). Its shearing teeth now and then leave a bleeding gash "
    "(milk cures it). It lunges the last few blocks, jaws first.\n\n"
    "- A thief: hungry, it smells a kill from 48 blocks away. A carcass left unguarded it just eats; a predator still "
    "on its kill the pack MOBS - yipping, circling, darting in to bite - until it gives up and leaves the carcass to "
    "them. It only takes on a predator the pack outweighs, never a giant like a T. rex.\n\n"
    "- The pecking order: each has a rank. At a kill the top one feeds first and snaps the lower ones off the carcass - "
    "they cringe and wait their turn. Two of nearly the same rank squabble over it, and the winner moves up. Pups feed "
    "with the adults and are never driven off.\n\n"
    "- It eats bones: drop one and it cracks it and swallows it (a way to keep a hungry pack busy).\n\n"
    "- The pack whoops together at dusk, and calls the hungry ones to a kill.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")


# Titanis (wave 5: the terror bird): its words and its chapter (its DINOS line is with the others, above)
LANG.update({
    'entity.prehistoricreborn.titanis': 'Titanis',
    'item.prehistoricreborn.titanis_spawn_egg': 'Titanis Spawn Egg',
    'block.prehistoricreborn.titanis_egg': 'Titanis Egg',
    'variant.prehistoricreborn.titanis.seriema': 'Seriema',
    'variant.prehistoricreborn.titanis.flecked': 'Flecked',
    'variant.prehistoricreborn.titanis.sabre_tooth': 'Sabre Tooth (Walking with Beasts)',
    'variant.prehistoricreborn.titanis.display': 'Display morph',
    'jade.prehistoricreborn.titanis.colours': 'Colours: %s',
    'jade.prehistoricreborn.titanis.paired': 'Hunts with a partner',
    'jade.prehistoricreborn.titanis.flushing': 'Flushing quarry to its partner',
    'jade.prehistoricreborn.titanis.ambushing': 'In ambush for its partner',
    'jade.prehistoricreborn.titanis.lurking': 'Lying in wait in the long grass',
    'jade.prehistoricreborn.titanis.display': 'Crest raised, wings spread',
    'jade.prehistoricreborn.titanis.slamming': 'Slamming its prey',
    'jade.prehistoricreborn.titanis.backing_off': 'Skipping back between flurries',
    'subtitles.prehistoricreborn.titanis.ambient': 'Titanis trills',
    'subtitles.prehistoricreborn.titanis.call': 'Titanis whistles',
    'subtitles.prehistoricreborn.titanis.threat': 'Titanis screeches',
    'subtitles.prehistoricreborn.titanis.display': 'Titanis screeches and rattles',
    'subtitles.prehistoricreborn.titanis.attack': 'Titanis strikes',
    'subtitles.prehistoricreborn.titanis.clack': 'Titanis clacks its beak',
    'subtitles.prehistoricreborn.titanis.hurt': 'Titanis shrieks',
    'subtitles.prehistoricreborn.titanis.death': 'Titanis dies',
    'subtitles.prehistoricreborn.titanis.chick': 'Titanis chick peeps',
    'subtitles.prehistoricreborn.titanis.step': 'Quick footsteps',
    'subtitles.prehistoricreborn.titanis.step_run': 'Running footsteps',
})
HANDBOOK['titanis'] = ('Titanis',
    "Titanis walleri, the terror bird of North America (Florida and Texas, 5 to 1.8 million years ago): a flightless "
    "predatory BIRD about 2 metres tall and 150 kg, one of the phorusrhacids - the 'terror birds' that ruled South "
    "America - and the only one known to have crossed into the north. Its skull was one of the biggest of any bird, tall "
    "and narrow with a huge hooked beak; it ran on long, slender legs, and its small wings were stoutly built with a "
    "clawed digit. Walking with Beasts shows its South American cousins; ARK's Terror Bird is a fast, aggressive pack "
    "runner. Four colour schemes: Seriema (grey-brown, like its living relatives, red beak and legs), Flecked (sooty "
    "black spangled white), Sabre Tooth (Walking with Beasts: slate black with an ash-grey head) and the Display morph "
    "(rufous, a barred neck, a crimson crest, a blue face); a chick takes a parent's.\n\n"
    "Formula: Chicken + Wolf + Ravager.\n\n"
    "- A wild carnivore: it attacks you on sight, and hunts animals and smaller dinosaurs when hungry.\n\n"
    "- The hatchet: in reach it chops down with its beak two to four times in a row, each blow harder than the last - "
    "a blow on a raised shield knocks it aside, as an axe does. Then it often skips back out of reach and circles before "
    "it comes in again (attack and retreat): watch for the next flurry.\n\n"
    "- Small prey - a chicken, a rabbit, a fox, a hatchling - it seizes in its beak and slams against the ground, then "
    "swallows whole. Close in it also kicks with its hooked toe claws.\n\n"
    "- One of the fastest runners: you will not outrun it on open ground.\n\n"
    "- Hungry, it hides in long grass or ferns, crouched low, and bursts out at whatever passes close - the first strike "
    "harder. Watch the tall grass.\n\n"
    "- Pairs: one that goes for a quarry whistles; its partner answers and runs wide round to the far side of the quarry "
    "and lies low there while the first drives the quarry toward it. Hurt one, and its partner comes.\n\n"
    "- The display: before it attacks you (or anything bigger) it raises its crest, spreads its small clawed wings, fans "
    "its tail and clacks its beak. It marches up to smaller hunters on their kills the same way - and takes the kill.\n\n"
    "- It takes dust baths on sand and dirt.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")


# Deinosuchus (wave 5: the crocodilian)
DINOS['deinosuchus'] = ('Deinosuchus', 'Turtle + Hoglin + Cod', 'Cannot be tamed: lab-grown ones are wild too.',
                        'The "terror crocodile" (~12.5 blocks): lies in wait in the water with only its eyes out, lunges at what '
                        'comes to drink, seizes it, drags it under and death-rolls; crushes shells and armour; basks agape, '
                        'bellows (the water dances), guards its nest mound and carries its hatchlings. Four hides.')
LANG.update({
    'entity.prehistoricreborn.deinosuchus': 'Deinosuchus',
    'item.prehistoricreborn.deinosuchus_spawn_egg': 'Deinosuchus Spawn Egg',
    'block.prehistoricreborn.deinosuchus_egg': 'Deinosuchus Egg',
    'variant.prehistoricreborn.deinosuchus.olive': 'Olive',
    'variant.prehistoricreborn.deinosuchus.dark_swamp': 'Dark Swamp',
    'variant.prehistoricreborn.deinosuchus.muddy_brown': 'Muddy Brown',
    'variant.prehistoricreborn.deinosuchus.estuarine': 'Estuarine',
    'jade.prehistoricreborn.deinosuchus.hide': 'Hide: %s',
    'jade.prehistoricreborn.deinosuchus.crocodilian': 'Alligatoroid, not a dinosaur',
    'jade.prehistoricreborn.deinosuchus.death_roll': 'DEATH ROLL!',
    'jade.prehistoricreborn.deinosuchus.holding': 'In its jaws: %s',
    'jade.prehistoricreborn.deinosuchus.lurking': 'Lying in wait, eyes up',
    'jade.prehistoricreborn.deinosuchus.basking': 'Basking, jaws agape',
    'jade.prehistoricreborn.deinosuchus.bellowing': 'Bellowing (water dances)',
    'jade.prehistoricreborn.deinosuchus.carrying': 'Carrying a hatchling',
    'jade.prehistoricreborn.deinosuchus.nest': 'Guarding her nest mound',
    'subtitles.prehistoricreborn.deinosuchus.ambient': 'Deinosuchus grumbles',
    'subtitles.prehistoricreborn.deinosuchus.call': 'Deinosuchus roars',
    'subtitles.prehistoricreborn.deinosuchus.bellow': 'Deinosuchus bellows',
    'subtitles.prehistoricreborn.deinosuchus.hiss': 'Deinosuchus hisses',
    'subtitles.prehistoricreborn.deinosuchus.threat': 'Deinosuchus growls',
    'subtitles.prehistoricreborn.deinosuchus.attack': 'Deinosuchus jaws snap',
    'subtitles.prehistoricreborn.deinosuchus.death_roll': 'Deinosuchus death-rolls',
    'subtitles.prehistoricreborn.deinosuchus.hurt': 'Deinosuchus hurts',
    'subtitles.prehistoricreborn.deinosuchus.death': 'Deinosuchus dies',
    'subtitles.prehistoricreborn.deinosuchus.hatchling': 'Deinosuchus hatchling chirps',
    'subtitles.prehistoricreborn.deinosuchus.headslap': 'Jaws slap the water',
    'subtitles.prehistoricreborn.deinosuchus.step': 'Heavy, shuffling footsteps',
})
HANDBOOK['deinosuchus'] = ('Deinosuchus',
    "Deinosuchus, the \"terror crocodile\" - not a dinosaur but a giant ALLIGATOROID (a relative of the alligators) of "
    "the Late Cretaceous coasts and estuaries on both sides of the Western Interior Seaway, 82-73 million years ago: "
    "about 10.5 m and 5 tonnes, bigger than any crocodile alive - here ~12.5 blocks from snout to tail, low and broad. "
    "A broad snout swollen at the tip (a bulbous nose no living crocodile has), thick teeth - long ones in front, short "
    "blunt crushers at the back - and a back armoured with big, deeply pitted, half-round osteoderms. Its bite marks "
    "are on hadrosaur and tyrannosaur bones and on turtle shells. Four hides: Olive, Dark Swamp, Muddy Brown and "
    "Estuarine.\n\n"
    "Formula: Turtle + Hoglin + Cod.\n\n"
    "- A big carnivore: it attacks you on sight. On land it is slow - you can outwalk it; in the water it is twice as "
    "fast as on land, faster than you can swim.\n\n"
    "- The ambush from the water: hungry, it slips into the water off a bank and lies still with only its EYES AND "
    "NOSTRILS above the surface - you will hardly see it until you are close and looking straight at it. Whatever comes "
    "down to the water's edge to drink, or swims, gets the LUNGE out of the water, jaws first.\n\n"
    "- The death roll: it seizes what it can hold (you, villagers, animals up to a horse, small and young dinosaurs) "
    "and drags it to the water. In deep water it takes you UNDER - you lose your breath fast - and spins in death rolls "
    "that tear at you and leave you dizzy. Hit it hard to make it let go.\n\n"
    "- The shell crusher: its blunt rear teeth crack shells. Its bite goes partly through armour and wears it down, "
    "cracks a raised shield aside, crushes turtles (their scutes left behind) and bites hard into armoured dinosaurs.\n\n"
    "- Basking: fed, on a sunny day, it lies on a bank by the water with its jaws AGAPE (to cool off), healing a "
    "little. In the morning, and when another of its kind is about, it BELLOWS in the shallows - back arched, head "
    "and tail up - and the infrasound makes the water dance in a spray on its back; others answer.\n\n"
    "- The nest: a pair lays near the water, and the female heaps a mound of plants round the eggs (moss and ferns "
    "beside them) and guards it - she hisses at anything that comes near, then attacks. Hatchlings are tiny (about "
    "three quarters of a block long) and chirp; a hurt "
    "one's cries bring the adults of its family, and the mother carries hatchlings down to the water in her jaws.\n\n"
    "- It snaps fish out of the water and takes turtles, fish and whatever drinks. Hand-feed it raw fish or meat.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")
_t, _x = HANDBOOK['survival']
assert "Smilodon, the Dimetrodon (after a moment's sail display), the fliers, the swimmers in their water." in _x
_x = _x.replace("Smilodon, the Dimetrodon (after a moment's sail display), the fliers, the swimmers in their water.",
                "Smilodon, the Dimetrodon (after a moment's sail display), the Deinosuchus, the fliers, the swimmers in their water.", 1)
assert "a T. rex, a Smilodon or a Dimetrodon swims after you too." in _x
_x = _x.replace("a T. rex, a Smilodon or a Dimetrodon swims after you too.",
                "a T. rex, a Smilodon or a Dimetrodon swims after you too. The Deinosuchus is twice as fast in the water as on "
                "land - and a still river bank may hide one: watch for two eyes just above the surface.", 1)
HANDBOOK['survival'] = (_t, _x)



# Postosuchus (wave 5: the Triassic croc-line archosaur)
DINOS['postosuchus'] = ('Postosuchus', 'Deinosuchus + Wolf + Horse', 'Cannot be tamed: lab-grown ones are wild too.',
                        'The Late Triassic\'s top predator - a rauisuchian, a croc-line archosaur (~4.6 blocks): lies in wait in '
                        'cover, bites, grabs and shakes; rears up on its hind legs to threaten and to fight; scent-marks its '
                        'territory and fights rivals for dominance; scatters small hunter packs; picks the straggler of a herd; '
                        'parched in a drought it searches for water - or dies of thirst. Four skins.')
LANG.update({
    'entity.prehistoricreborn.postosuchus': 'Postosuchus',
    'item.prehistoricreborn.postosuchus_spawn_egg': 'Postosuchus Spawn Egg',
    'block.prehistoricreborn.postosuchus_egg': 'Postosuchus Egg',
    'variant.prehistoricreborn.postosuchus.new_blood': 'New Blood (Walking with Dinosaurs)',
    'variant.prehistoricreborn.postosuchus.chinle': 'Chinle',
    'variant.prehistoricreborn.postosuchus.shadow': 'Shadow',
    'variant.prehistoricreborn.postosuchus.savage_strike': 'Savage Strike (Jurassic World)',
    'jade.prehistoricreborn.postosuchus.skin': 'Skin: %s',
    'jade.prehistoricreborn.postosuchus.archosaur': 'Croc-line, not a dinosaur',
    'jade.prehistoricreborn.postosuchus.marks': 'Territory: %s scent marks',
    'jade.prehistoricreborn.postosuchus.rearing': 'Reared up on its hind legs',
    'jade.prehistoricreborn.postosuchus.fighting': 'Fighting a %s for dominance',
    'jade.prehistoricreborn.postosuchus.gripping': 'Shaking its prey in its jaws',
    'jade.prehistoricreborn.postosuchus.lurking': 'Lying in wait in cover',
    'jade.prehistoricreborn.postosuchus.parched': 'Parched: looking for water',
    'jade.prehistoricreborn.postosuchus.dying': 'Dying of thirst and heat',
    'subtitles.prehistoricreborn.postosuchus.ambient': 'Postosuchus growls',
    'subtitles.prehistoricreborn.postosuchus.call': 'Postosuchus roars',
    'subtitles.prehistoricreborn.postosuchus.growl': 'Postosuchus rumbles',
    'subtitles.prehistoricreborn.postosuchus.threat': 'Postosuchus hisses',
    'subtitles.prehistoricreborn.postosuchus.attack': 'Postosuchus jaws snap',
    'subtitles.prehistoricreborn.postosuchus.hurt': 'Postosuchus hurts',
    'subtitles.prehistoricreborn.postosuchus.death': 'Postosuchus dies',
    'subtitles.prehistoricreborn.postosuchus.young': 'Postosuchus hatchling chirps',
    'subtitles.prehistoricreborn.postosuchus.breath': 'Postosuchus breathes',
    'subtitles.prehistoricreborn.postosuchus.step': 'Heavy footsteps',
    'subtitles.prehistoricreborn.postosuchus.step_run': 'Heavy running footsteps',
})
HANDBOOK['postosuchus'] = ('Postosuchus',
    "Postosuchus kirkpatricki - not a dinosaur but a RAUISUCHIAN, a \"croc-line\" archosaur, closer to crocodiles than "
    "to any dinosaur: the top predator of the Late Triassic of Texas and Arizona, about 4.5 to 5 metres long and half a "
    "tonne. Its skull was big and deep (about 55 cm long) and lined with dagger-like, serrated teeth, some of them hooked "
    "fangs; two rows of bony plates (osteoderms) ran down its neck and back. Its legs stood straight under its body like "
    "pillars, the front ones much shorter than the hind - it could rise up and walk on its hind legs. One fossil still "
    "held its last meals: an armoured aetosaur, a dicynodont and a cynodont. Walking with Dinosaurs (\"New Blood\") shows "
    "a female hunting a Placerias herd, driving off a pack of Coelophysis and dying in the dry season. Four skins: New "
    "Blood (Walking with Dinosaurs' tan and brown), Chinle (the red of the Triassic red beds), Shadow (dark) and Savage "
    "Strike (Jurassic World's deep blue).\n\n"
    "Formula: Deinosuchus + Wolf + Horse (a stage-2 animal: the Deinosuchus must be hatched first).\n\n"
    "- It hunts you on sight. In its territory it first REARS UP on its hind legs in a threat display - jaws agape, the "
    "plates on its back raised, a hiss - then charges.\n\n"
    "- An ambush hunter: hungry, it slips into thick cover (or the dark), sinks low and waits. Whatever passes gets the "
    "burst - a driving lunge, the first bite half again as hard.\n\n"
    "- Bite, grab and shake: its serrated teeth leave bleeding wounds (milk cures them). Prey up to its own size is seized "
    "in its jaws, worried and shaken, and flung aside; you are seized, shaken and thrown.\n\n"
    "- Hunting a herd it picks out the straggler - the one furthest from the others, or the weakest.\n\n"
    "- It drives off packs of small hunters - Compsognathus, Coelurus, Segisaurus, wolves, foxes - that come near it or "
    "its kill: a roar, a rush, and they scatter.\n\n"
    "- Territory: now and then it scent-marks a tree, a log or a rock in its range. A stranger of its kind that smells the "
    "marks either keeps out or marks over them - and the owner comes to fight it.\n\n"
    "- Dominance fights: two adults of different families that meet roar, rear up, shove and bite until one gives way and "
    "leaves - never to the death. Mates don't fight.\n\n"
    "- The drought: thirsty in the open sun of a hot, dry land (desert, badlands, savanna) it pants and searches far and "
    "wide for water. If it finds none it weakens - and in the end it dies of thirst and heat. Keep water near its pen.\n\n"
    "- Hearing a noise it may rear up to look over the cover. It swims like its crocodile cousins.\n\n"
    "- It lays eggs.\n\n"
    "Cannot be tamed: lab-grown ones are wild too, and it is no mount.")


# Beelzebufo (wave 5: the crocodilians, amphibians and birds)
DINOS['beelzebufo'] = ('Beelzebufo', 'Frog + Slime + Turtle', 'Cannot be tamed: lab-grown ones are wild too.',
                       'The devil frog (an amphibian): the biggest frog that ever lived, a round ambush hunter with an armoured '
                       'head and a huge mouth - it buries itself in the mud, lures with its toes, gulps small animals whole, '
                       'flicks its sticky tongue at insects (cementing paste!), leaps, puffs itself up and calls in a chorus at '
                       'night. Lays spawn in the water: tadpoles. Four skins.')
LANG.update({
    'entity.prehistoricreborn.beelzebufo': 'Beelzebufo',
    'item.prehistoricreborn.beelzebufo_spawn_egg': 'Beelzebufo Spawn Egg',
    'block.prehistoricreborn.beelzebufo_egg': 'Beelzebufo Spawn',
    'variant.prehistoricreborn.beelzebufo.ceratophrys': 'Ceratophrys (horned frog)',
    'variant.prehistoricreborn.beelzebufo.dark_olive': 'Dark Olive',
    'variant.prehistoricreborn.beelzebufo.pacman': 'Pac-Man (orange morph)',
    'variant.prehistoricreborn.beelzebufo.muddy': 'Muddy',
    'jade.prehistoricreborn.beelzebufo.skin': 'Skin: %s',
    'jade.prehistoricreborn.beelzebufo.amphibian': 'A giant frog, not a dinosaur',
    'jade.prehistoricreborn.beelzebufo.tadpole': 'Tadpole (%s%% grown)',
    'jade.prehistoricreborn.beelzebufo.froglet': 'Froglet (%s%% grown)',
    'jade.prehistoricreborn.beelzebufo.buried': 'Buried in the mud, resting',
    'jade.prehistoricreborn.beelzebufo.luring': 'Buried, luring with its toes',
    'jade.prehistoricreborn.beelzebufo.inflated': 'Puffed up - ready to bite',
    'jade.prehistoricreborn.beelzebufo.group': '%s together: bold',
    'subtitles.prehistoricreborn.beelzebufo.croak': 'Beelzebufo croaks',
    'subtitles.prehistoricreborn.beelzebufo.call': 'Beelzebufo calls',
    'subtitles.prehistoricreborn.beelzebufo.water_call': 'Beelzebufo calls from the water',
    'subtitles.prehistoricreborn.beelzebufo.threat': 'Beelzebufo screams',
    'subtitles.prehistoricreborn.beelzebufo.hurt': 'Beelzebufo hurts',
    'subtitles.prehistoricreborn.beelzebufo.hurt_threat': 'Beelzebufo shrieks',
    'subtitles.prehistoricreborn.beelzebufo.death': 'Beelzebufo dies',
    'subtitles.prehistoricreborn.beelzebufo.snap': 'Beelzebufo jaws snap',
    'subtitles.prehistoricreborn.beelzebufo.tongue': 'Sticky tongue flicks',
    'subtitles.prehistoricreborn.beelzebufo.gulp': 'Beelzebufo gulps',
    'subtitles.prehistoricreborn.beelzebufo.froglet': 'Froglet chirps',
    'subtitles.prehistoricreborn.beelzebufo.dig': 'Something digs into the mud',
    'subtitles.prehistoricreborn.beelzebufo.step': 'Wet footsteps',
    'subtitles.prehistoricreborn.beelzebufo.step_run': 'Frog hops',
})
HANDBOOK['beelzebufo'] = ('Beelzebufo',
    "Beelzebufo ampinga, the \"devil frog\" - not a dinosaur but an AMPHIBIAN: the biggest frog known, from the Late "
    "Cretaceous of Madagascar (the Maevarano Formation, ~70 million years ago), where it lived beside Majungasaurus and "
    "Rapetosaurus. About 40 cm long and 4.5 kg - \"a slightly squashed beach-ball\" - with a HUGE head and mouth, its skull "
    "roof armoured with rough bone. It looks like the South American horned frogs (Ceratophrys, the \"Pac-Man frogs\") and "
    "probably hunted like them, sitting in wait; its bite (500-2200 newtons) was strong enough for lizards, small "
    "crocodiles and baby dinosaurs. In Prehistoric Planet one leaps out of a puddle and swallows a Masiakasaurus "
    "hatchling whole; in ARK it eats insects and leaves cementing paste. Four skins: Ceratophrys (the horned frog's green "
    "and brown), Dark Olive, Pac-Man (the orange pet morph) and Muddy.\n\n"
    "Formula: Frog + Slime + Turtle.\n\n"
    "- The ambush: hungry, it digs itself backwards into mud, soft earth or the shallows of a pond until only its eyes "
    "show - and waits. Hungry, it raises a hind foot and WRIGGLES ITS TOES like a worm, and small animals come to look. "
    "Whatever comes within reach it strikes at from the mud. Step on one and it erupts and bites.\n\n"
    "- The gulp: its huge mouth swallows small animals WHOLE - chickens, rabbits, frogs, insects, the hatchlings of "
    "other animals (even its own kind's froglets). Anything bigger it bites - and HANGS ON, slowing you while it chews.\n\n"
    "- The tongue: it flicks its sticky tongue at insects (silverfish, endermites, bees, cave spiders) and small slimes up "
    "to four blocks away. An insect leaves cementing paste (a slime ball); a small magma cube, magma cream.\n\n"
    "- It hops when it hurries, leaps at its prey and across gaps, and lands unhurt from a height. In the water it kicks "
    "along faster than it moves on land.\n\n"
    "- The armoured head: hit it from the front and the blow lands on its bony shield.\n\n"
    "- Too big to eat? It PUFFS ITSELF UP, rises tall, gapes and screams - and is harder to hurt like that. Come closer "
    "and it bites. Pick one up (use an empty hand) and it bites your hand.\n\n"
    "- Small hunter: one alone only goes for a player who is hurt or asleep; two or more together are bold.\n\n"
    "- The chorus: at night and in the rain the males call by the water - a long, deep call heard far off - and the "
    "others answer; the females come to the caller. A loud noise silences them.\n\n"
    "- Spawn and tadpoles: a pair lays a clutch of SPAWN in the water. Two to four TADPOLES hatch - legless swimmers that "
    "must stay in the water (out of it they dry out). They grow legs, lose their tails and climb out as froglets. Spawn "
    "placed on dry land hatches straight into froglets. Feed tadpoles and froglets slime balls to make them grow.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

# ---- the animals added from tools/new_species: one file per animal in species/ (exec'd here, in this module)
import glob as _glob
for _f in sorted(_glob.glob(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'species', '*.py'))):
    exec(compile(open(_f).read(), _f, 'exec'), globals())


# the guidebook's words (tools/guidebook/text.py: its labels and every animal's page), after every animal is in DINOS
_gspec = _ilu.spec_from_file_location('guidebook_text', os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'guidebook', 'text.py'))
_gtext = _ilu.module_from_spec(_gspec); _gspec.loader.exec_module(_gtext)
LANG.update(_gtext.lang(DINOS, INFO))


def main():
    crafting()
    tags_and_loot()
    sounds()
    lang()
    print('lab data written')


if __name__ == '__main__':
    main()
