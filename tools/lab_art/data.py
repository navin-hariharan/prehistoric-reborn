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

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
RES = os.path.join(ROOT, 'src/main/resources')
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
    'step': ([f'step{i}' for i in range(1, 5)], 32, 'Heavy footsteps'),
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
    'vastatosaurus_rex': ('Vastatosaurus rex', 'T. rex + Ravager + Hoglin', 'Cannot be tamed: lab-grown ones are wild too.', 'Lives in families, lies in wait, crushes prey in its jaws.'),
    'giganotosaurus': ('Giganotosaurus', 'T. rex + Ravager + Polar Bear', 'Cannot be tamed: lab-grown ones are wild too.', 'The biggest land carnivore: a slashing bite that bleeds, hunts the T. rex. Four colour schemes.'),
    'spinosaurus': ('Spinosaurus', 'Baryonyx + Ravager + Axolotl', 'Cannot be tamed: lab-grown ones are wild too.', 'River hunter: lies in wait under the water, catches fish, fights every T. rex. Four colour schemes.'),
    'indominus_rex': ('Indominus rex', 'T. rex + Oviraptor + Squid + Frog', 'Cannot be tamed: lab-grown ones are wild too.', 'Camouflage and ambushes; attacks anything.'),
    'indoraptor': ('Indoraptor', 'Indominus rex + Dilophosaurus + Wolf', 'Cannot be tamed: lab-grown ones are wild too.', 'Night hunter; opens doors; follows the Targeting Laser.'),
    'scorpios_rex': ('Scorpios rex', 'T. rex + Spider + Cave Spider', 'Cannot be tamed: lab-grown ones are wild too.', 'Feral; venom quills (milk cures them).'),
    'distortus_rex': ('Distortus rex', 'T. rex + Spider + Ravager', 'Cannot be tamed: lab-grown ones are wild too.', 'Grabs its prey; drawn to light (drop a torch to escape).'),
    'velociraptor': ('Velociraptor', 'Chicken + Wolf + Fox', 'Partly tameable: be close when it hatches and it imprints on you; train it with a Raptor Clicker.', 'Pack hunter: flanks its prey, pounces, opens doors. Four colour schemes.'),
    'carnotaurus': ('Carnotaurus', 'Chicken + Goat + Wolf', 'Cannot be tamed: lab-grown ones are wild too.', 'The horned bull: charges and rams, chameleon skin by night, hunts in pairs. Four colour schemes.'),
    'allosaurus': ('Allosaurus', 'Chicken + Wolf + Hoglin', 'Cannot be tamed: lab-grown ones are wild too.', 'Jurassic apex hunter: hatchet bite that bleeds, hunts giants in loose groups, raids camps at night. Four colour schemes.'),
    'herrerasaurus': ('Herrerasaurus', 'Chicken + Fox + Cat', 'Cannot be tamed: lab-grown ones are wild too.', 'One of the first dinosaurs: a lone Triassic ambusher - waits in cover or the dark, pounces, grips its prey in its flexible jaws and grasping hands. Four colour schemes.'),
    'smilodon': ('Smilodon', 'Ocelot + Wolf + Polar Bear', 'Cannot be tamed: lab-grown ones are wild too (one named Diego leaves players alone).', 'The sabre-toothed cat (a mammal, grown in an embryo pod): stalks and ambushes from cover, pounces, pins its prey and stabs with its sabres, hunts big game with its pride, cares for its wounded. Four coats.'),
    'suchomimus': ('Suchomimus', 'Baryonyx + Cod + Frog', 'Cannot be tamed: lab-grown ones are wild too.', 'The "crocodile mimic": stands in the shallows like a heron, snaps fish out of the river and drags whatever comes to the water\'s edge in; sickle thumb claws that bleed; rival of the Baryonyx, gives way to the Spinosaurus. Four colour schemes.'),
    'ceratosaurus': ('Ceratosaurus', 'Chicken + Fox + Hoglin', 'Cannot be tamed: lab-grown ones are wild too.', 'Horned river hunter: lurks in the water and lunges, catches fish, blade teeth that bleed, rival of the Allosaurus, fears the Spinosaurus and lava. Four colour schemes.'),
    'compsognathus': ('Compsognathus', 'Chicken + Rabbit + Silverfish', 'Tameable: hand-feed it raw chicken or rabbit (about 1 in 3; other meat less often).', 'The "compy": timid alone, bold in a pack; a pet fetches items, warns you of monsters, and a pack of them harasses your foes. Four colour schemes.'),
    'microceratus': ('Microceratus', 'Chicken + Rabbit + Cat', 'Tameable: hand-feed it sweet or glow berries (about 1 in 3; other plant food less often). Sneak up on it.', 'The tiniest ceratopsian: skittish herds that scatter every which way and hide in the undergrowth; a pet forages berries and mushrooms for you, warns you of danger from afar and runs rings round your attackers. Four colour schemes.'),
    'microraptor': ('Microraptor', 'Chicken + Parrot + Bat', 'Tameable: hand-feed it raw cod or salmon (about 1 in 3; other small prey less often).', 'The four-winged glider: climbs trees and glides down, steals shiny things, drawn to lanterns; a pet rides on your shoulder, slows your fall and spots hidden monsters. Four colour schemes.'),
    'protoceratops': ('Protoceratops', 'Chicken + Armadillo + Rabbit', 'Tameable: hand-feed it a dead bush, cactus or beetroot (about 1 in 3; grass, ferns, berries and wheat less often).', 'The sheep-sized ceratopsian of the Fighting Dinosaurs: fierce against raptors - it clamps its parrot beak on one and holds on (broken bone); nesting colonies, frill display; a pet guards you, digs up finds in sand and gravel and excavates suspicious blocks. Four colour schemes.'),
    'hypsilophodon': ('Hypsilophodon', 'Chicken + Rabbit + Goat', 'Tameable: hand-feed it sweet berries or carrots (about 1 in 3; other plant food less often).', 'The little gazelle of the fern brakes: herds with a lookout, zig-zag sprints that make blows miss; a pet speeds you up when you run together, digs up roots for you and leads you home when shown a compass. Four colour schemes.'),
    'quetzalcoatlus': ('Quetzalcoatlus', 'Pteranodon + Phantom + Camel', 'Cannot be tamed (far too big and too wild) - and it is no mount: the Pteranodon is the one flying mount.', 'The largest animal ever to fly (~10.5 blocks of wingspan, giraffe-tall on the ground): stalks the ground on all fours and swallows small prey whole, vaults into the air off its arms, rides the thermals for miles - and knocks elytra fliers and Pteranodon riders out of its sky (Jurassic World Dominion); males spar with crest displays. Four colour schemes.'),
    'pteranodon': ('Pteranodon', 'Parrot + Phantom + Salmon', 'Tameable: a hatchling bonds with you; win an adult over with fish. Saddle it to fly it.', 'The crested pterosaur: fishing dives, snatches prey and carries it off; the one flying mount. Four colour schemes.'),
    'dimorphodon': ('Dimorphodon', 'Parrot + Bat + Cod', 'Cannot be tamed: lab-grown ones are wild too.', 'The little toothed pterosaur: climbs and clings to trunks and cliffs, short frantic flights, snaps up insects, frogs and fish; its flock swarms whatever threatens it or its nest. Four colour schemes.'),
    'gallimimus': ('Gallimimus', 'Chicken + Horse + Rabbit', 'Cannot be tamed, but a chick imprints on whoever hatches or feeds it.', 'The ostrich dinosaur: the fastest runner; flocks that wheel together and stampede, leaping logs and bowling you over; races riders. Four colour schemes.'),
    'triceratops': ('Triceratops', 'Chicken + Cow + Goat', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.', 'Peaceful three-horned grazer: lives in herds, defends its calves, warns you off - then charges. Four colour schemes.'),
    'ankylosaurus': ('Ankylosaurus', 'Chicken + Armadillo + Turtle', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.', 'The living tank: osteoderm armour (its belly is the weak spot), a bone-breaking tail club, hunkers down when threatened, can be flipped onto its back. Four colour schemes.'),
    'stegosaurus': ('Stegosaurus', 'Chicken + Pig + Armadillo', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.', 'Peaceful plated browser: easily startled, plates flush red when alarmed, swings its spiked tail (the thagomizer) at anything near its calves. Four colour schemes.'),
    'styracosaurus': ('Styracosaurus', 'Triceratops + Goat + Armadillo', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.', 'Peaceful spiked ceratopsian: a goring nasal-horn charge, a spiked frill that hurts whatever bites it, herds that ring their calves facing outward; warns you off, then charges. Four colour schemes.'),
    'sinoceratops': ('Sinoceratops', 'Triceratops + Mooshroom + Goat', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.', 'Gentle crowned ceratopsian (Fallen Kingdom): curious - it sniffs and licks players lying down; territorial but calmed by food; rams free of a predator that bites it; stampedes from lab hybrids. Four colour schemes.'),
    'pachycephalosaurus': ('Pachycephalosaurus', 'Chicken + Goat + Sheep', 'Cannot be tamed, but a calf imprints on whoever hatches or feeds it.', 'The dome-head: territorial - warns you off, then rams; the dome throws you, knocks you out of boats and minecarts and dents them, smashes through weak walls; rival males hold head-butting contests. Taunt it (hit it, throw or shoot anything at it, ignore its warning, ring a bell or blow a horn near it) and it holds a grudge: hide behind a door or a fence and it backs off and rams it down (mobGriefing off: it pushes doors and gates open). Four colour schemes.'),
    'parasaurolophus': ('Parasaurolophus', 'Chicken + Cow + Horse', 'Cannot be tamed (too big), but a calf imprints on whoever hatches or feeds it.', 'Peaceful crested duck-bill: herds, a far-carrying alarm call that sets every plant-eater running, stampedes on two legs. Four colour schemes.'),
    'brachiosaurus': ('Brachiosaurus', 'Chicken + Camel + Sniffer', 'Cannot be tamed (far too big), but a calf imprints on whoever hatches or feeds it.', 'The gentle giant: ~13 blocks tall, browses the tree tops (rearing up for the highest leaves), eats from your hand - and sneezes. Four colour schemes.'),
    'diplodocus': ('Diplodocus', 'Brachiosaurus + Llama + Sniffer', 'Cannot be tamed (far too big), but a calf imprints on whoever hatches or feeds it.', 'One of the longest dinosaurs (~26 blocks): a whip tail whose lash cracks like a gunshot, rears up in a tripod on its tail, sweeps its long neck across the ground, rakes branches bare; hatchlings hide in the forest. Four colour schemes.'),
    'mamenchisaurus': ('Mamenchisaurus', 'Diplodocus + Llama + Camel', 'Cannot be tamed (far too big), but a calf imprints on whoever hatches or feeds it.', 'The longest neck of any animal (half of its ~26 blocks): feeds over a huge area from one spot - across rivers and ravines - loves bamboo, keeps the lookout for every plant-eater, swings a tail club; riders racing through the herd set it stampeding (The Lost World). Four colour schemes.'),
    'apatosaurus': ('Apatosaurus', 'Brachiosaurus + Cow + Sniffer', 'Cannot be tamed (far too big), but a calf imprints on whoever hatches or feeds it.', 'The whip-tailed giant of the Gyrosphere valley: a supersonic tail crack, herds that keep their calves in the middle, mourn their dead and stampede from fire; ground-shaking steps. Four colour schemes.'),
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
    'raphus_rex': ('Raphus rex', 'T. rex + Chicken', 'Cannot be tamed: lab-grown ones are wild too.', 'The DodoRex (ARK): a feathered T. rex with a dodo\'s hooked beak - it crushes shields and armour, hooks and flings you, puffs up in a feather display, and can\'t resist dropped fruit. Four colour schemes.'),
    'mosasaurus': ('Mosasaurus', 'Dolphin + Guardian + Turtle', 'Cannot be tamed: lab-grown ones are wild too.', 'The giant of the Jurassic World lagoon: never leaves the water, leaps out at prey, drags you under, capsizes boats. Four colour schemes.'),
    'dunkleosteus': ('Dunkleosteus', 'Cod + Guardian + Pufferfish', 'Cannot be tamed: lab-grown ones are wild too.', 'The armoured "bone-head" fish of the Devonian seas: bony blades that cut through armour and smash shields, jaws so fast they suck prey in, an armoured front and a soft rear; lies in wait and lunges, bites through boats, coughs up bones. Suffocates on land. Four colour schemes.'),
    'baryonyx': ('Baryonyx', 'Chicken + Salmon + Turtle', 'Cannot be tamed: lab-grown ones are wild too.', 'Fish-eater: hooks fish out of the water, swims, fears no fire; siblings avenge each other.'),
}
for d, (n, f, tame, line) in DINOS.items():
    INFO[d + '_spawn_egg'] = [line, f'DNA formula: {f}.', tame]
    INFO[d + '_egg'] = [f'Incubate it (Incubator, Peat Moss), or place it and let it hatch.', f'DNA formula: {f}.']
INFO['mosasaurus_egg'] = ['Incubate it, or place it in water (it can lie on the bottom) and let it hatch: the young one swims off.',
                          'DNA formula: Dolphin + Guardian + Turtle.']
INFO['dunkleosteus_egg'] = ['A clutch of fish eggs: place it in water (it lies on the bottom) and let it hatch, or incubate it - the fry need water.',
                            'DNA formula: Cod + Guardian + Pufferfish.']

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
    'config.jade.plugin_prehistoricreborn.dinosaur': 'Prehistoric Reborn: dinosaurs (sex, age, genes)',
    'config.jade.plugin_prehistoricreborn.egg': 'Prehistoric Reborn: dinosaur eggs (hatching)',
    'config.jade.plugin_prehistoricreborn.machine': 'Prehistoric Reborn: lab machines',
    'jade.prehistoricreborn.sex.male': 'Male',
    'jade.prehistoricreborn.sex.female': 'Female',
    'jade.prehistoricreborn.sex.none': 'No sex (lays eggs alone)',
    'jade.prehistoricreborn.sex.can_change': ' (can change sex)',
    'jade.prehistoricreborn.age.baby': 'Baby',
    'jade.prehistoricreborn.age.baby_grows': 'Baby: grown up in %s',
    'jade.prehistoricreborn.age.adult': 'Adult',
    'jade.prehistoricreborn.genes': 'Size %s, strength %s, health %s, speed %s',
    'jade.prehistoricreborn.egg.stage': 'Cracked: %s of %s',
    'jade.prehistoricreborn.egg.time': 'Hatches in about %s min',
    'jade.prehistoricreborn.egg.sex_random': 'Hatches male or female',
    'jade.prehistoricreborn.incubator.ready': ' - hatched, take it out',
    'jade.prehistoricreborn.time_left': ', %s left',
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
    'jade.prehistoricreborn.baryonyx.avenging': 'Avenging its packmate: hunting %s',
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
    'jade.prehistoricreborn.raphus_rex.display': 'Feather display: puffed up, wings spread',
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
    'jade.prehistoricreborn.hunt.stalking': 'Hunting %s (stalking)',
    'jade.prehistoricreborn.hunt.spotted': 'Hunting %s (spotted)',
    'jade.prehistoricreborn.hunt.tactic': 'Hunting %s (%s)',
    'jade.prehistoricreborn.hunt.searching': 'Searching for %s',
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
    'jade.prehistoricreborn.dimorphodon.stunned': 'Knocked out of the sky (stunned)',
    'jade.prehistoricreborn.dimorphodon.mobbing': 'Mobbing %s with its flock',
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
    'jade.prehistoricreborn.herrerasaurus.gripping': 'Gripping its prey - hit it to break free',
    'subtitles.prehistoricreborn.herrerasaurus.ambient': 'Herrerasaurus growls',
    'subtitles.prehistoricreborn.herrerasaurus.roar': 'Herrerasaurus roars',
    'subtitles.prehistoricreborn.herrerasaurus.call': 'Herrerasaurus calls',
    'subtitles.prehistoricreborn.herrerasaurus.threat': 'Herrerasaurus snarls',
    'subtitles.prehistoricreborn.herrerasaurus.attack': 'Herrerasaurus snaps',
    'subtitles.prehistoricreborn.herrerasaurus.hurt': 'Herrerasaurus shrieks in pain',
    'subtitles.prehistoricreborn.herrerasaurus.death': 'Herrerasaurus dies',
    'subtitles.prehistoricreborn.herrerasaurus.step': 'Quick footsteps',
    'subtitles.prehistoricreborn.herrerasaurus.step_run': 'Running footsteps',
    'entity.prehistoricreborn.smilodon': 'Smilodon',
    'item.prehistoricreborn.smilodon_spawn_egg': 'Smilodon Spawn Egg',
    'block.prehistoricreborn.smilodon_egg': 'Smilodon Embryo Pod',
    'variant.prehistoricreborn.smilodon.diego': 'Diego (Ice Age)',
    'variant.prehistoricreborn.smilodon.la_brea': 'La Brea',
    'variant.prehistoricreborn.smilodon.pampas': 'Pampas',
    'variant.prehistoricreborn.smilodon.glacier': 'Glacier (winter coat)',
    'jade.prehistoricreborn.smilodon.coat': 'Coat: %s',
    'jade.prehistoricreborn.smilodon.pride': 'Pride of %s',
    'jade.prehistoricreborn.smilodon.half_tooth': 'Half Tooth: a sabre snapped off',
    'jade.prehistoricreborn.smilodon.lurking': 'Lying in wait in cover',
    'jade.prehistoricreborn.smilodon.pinning': 'Pinning its prey - hit it hard to break free',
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
    'jade.prehistoricreborn.microceratus.decoy': 'Running rings round an attacker',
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
    'jade.prehistoricreborn.pet.carrying': 'Carrying: %s',
    'jade.prehistoricreborn.pet.wild_likes': 'Wild - likes: %s',
    'entity.prehistoricreborn.triceratops': 'Triceratops',
    'item.prehistoricreborn.triceratops_spawn_egg': 'Triceratops Spawn Egg',
    'block.prehistoricreborn.triceratops_egg': 'Triceratops Egg',
    'variant.prehistoricreborn.triceratops.nublar': 'Nublar',
    'variant.prehistoricreborn.triceratops.hell_creek': 'Hell Creek',
    'variant.prehistoricreborn.triceratops.prairie': 'Prairie',
    'variant.prehistoricreborn.triceratops.slate': 'Slate',
    'jade.prehistoricreborn.triceratops.colours': 'Colours: %s',
    'jade.prehistoricreborn.triceratops.sick': 'Sick (lilac poisoning) - milk cures it',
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
    'jade.prehistoricreborn.stegosaurus.sick': 'Sick (lilac poisoning) - milk cures it',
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
    'jade.prehistoricreborn.pachycephalosaurus.grudge': 'Holds a grudge against %s',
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
    'jade.prehistoricreborn.ankylosaurus.hunkered': 'Hunkered down - guarding its belly',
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
    'jade.prehistoricreborn.hadrosaur.mixed_herd': "Runs with another species' herd",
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
    'jade.prehistoricreborn.apatosaurus.wounded': 'Badly wounded - stroke it (empty hand) to comfort it',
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
    'jade.prehistoricreborn.dreadnoughtus.display': 'Throat sac blown up (displaying)',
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
    'jade.prehistoricreborn.dimetrodon.cold': 'Cold and sluggish (warmth %s%%)',
    'jade.prehistoricreborn.dimetrodon.warm': 'Warm (warmth %s%%)',
    'jade.prehistoricreborn.dimetrodon.hot': 'Warmed up - fast and fierce (warmth %s%%)',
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
    'jade.prehistoricreborn.spinoraptor.hybrid': 'Hybrid: Spinosaurus x Velociraptor',
    'jade.prehistoricreborn.spinoraptor.display': 'Sail display - it is about to attack!',
    'jade.prehistoricreborn.spinoraptor.fishing': 'Fishing',
    'jade.prehistoricreborn.spinoraptor.content': 'Content: %s of its kind close by',
    'jade.prehistoricreborn.spinoraptor.alone': 'Alone (it needs its kind)',
    'jade.prehistoricreborn.spinoraptor.agitated': 'Agitated: alone for %s min - looking for its kind',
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
    'jade.prehistoricreborn.marine.holding': 'Holding %s in its jaws',
    'entity.prehistoricreborn.dunkleosteus': 'Dunkleosteus',
    'item.prehistoricreborn.dunkleosteus_spawn_egg': 'Dunkleosteus Spawn Egg',
    'block.prehistoricreborn.dunkleosteus_egg': 'Dunkleosteus Eggs',
    'variant.prehistoricreborn.dunkleosteus.monsters': 'Monsters (Walking with Monsters)',
    'variant.prehistoricreborn.dunkleosteus.cleveland': 'Cleveland',
    'variant.prehistoricreborn.dunkleosteus.grouper': 'Grouper',
    'variant.prehistoricreborn.dunkleosteus.barred': 'Barred',
    'jade.prehistoricreborn.dunkleosteus.colours': 'Colours: %s',
    'jade.prehistoricreborn.dunkleosteus.lurking': 'Lying in wait',
    'jade.prehistoricreborn.dunkleosteus.digesting': 'Digesting (it will cough up the bones)',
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
    'handbook.prehistoricreborn.section.small': 'Small Dinosaurs',
    'handbook.prehistoricreborn.section.hunters': 'The Hunters',
    'handbook.prehistoricreborn.section.hybrids': 'Lab Hybrids',
    'handbook.prehistoricreborn.section.fliers': 'The Fliers',
    'handbook.prehistoricreborn.section.horned': 'Plant-eaters',
    'handbook.prehistoricreborn.section.duckbills': 'Duck-bills',
    'handbook.prehistoricreborn.section.sauropods': 'Sauropods',
    'handbook.prehistoricreborn.section.sea': 'The Seas',
    'handbook.prehistoricreborn.section.operators': 'For Operators',
}

def formula_lines():
    return '\n'.join(f'- {n} = {f}' for d, (n, f, _, _) in DINOS.items())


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
                 + formula_lines()),
    'taming': ('Taming',
               "- Only the small dinosaurs can be pets: the Oviraptor, the Compsognathus, the Microraptor, the Protoceratops, the Hypsilophodon and the Microceratus. Hand-feed a "
               "wild one its favourite food (Jade shows what it likes): each bite may win it over - hearts when it works, "
               "smoke when it doesn't; a hatchling twice as easily. Oviraptor: eggs (about 1 in 3). Compsognathus: raw "
               "chicken or rabbit (1 in 3), other raw meat and fish less often. Microraptor: raw cod or salmon (1 in 3), "
               "other small prey less often. Protoceratops: a dead bush, cactus or beetroot (1 in 3), grass, ferns, "
               "berries and wheat less often. Hypsilophodon: sweet berries or carrots (1 in 3), other plant food less "
               "often - it runs from you, so sneak up on it, or hold the food out (it stays to look). Microceratus: sweet or glow berries (1 in 3), other plant food less often - "
               "sneak up on it, or the herd scatters.\n\n"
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
               "off (which way, and a burst of speed) and runs rings round your attackers to draw them off you.\n\n"
               "- Velociraptor: partly. One that hatches near you imprints on you; the Raptor Clicker calls and "
               "commands it - but never turn your back on it (see Velociraptor).\n\n"
               "- Pteranodon: the one flying mount. A hatchling bonds with the player who hatches it; a grown one is won "
               "over with fish fed by hand (it won't attack you while you hold one out). Put a saddle on a tamed adult "
               "to ride and fly it (see Pteranodon).\n\n"
               "- Herbivore calves (Triceratops, Styracosaurus, Sinoceratops, Gallimimus, Stegosaurus, Pachycephalosaurus, Ankylosaurus, Parasaurolophus, Corythosaurus, Edmontosaurus, Lambeosaurus, Brachiosaurus, Diplodocus, Mamenchisaurus, Apatosaurus, Camarasaurus, Nigersaurus, Dreadnoughtus, Therizinosaurus, Ankylodocus): not tameable, but a calf imprints on the player who hatches or first "
               "feeds it - it follows them about, loves being petted, never warns them off when grown and defends them.\n\n"
               "- Every other dinosaur hatches wild, even one grown in your lab: a T. rex or an Indominus rex from your "
               "lab will hunt you like any other. Hatch them inside a strong pen and keep your distance."),
    'breeding': ('Breeding and Genes',
                 "Well-fed adults pair up and lay eggs in a nest (one male and one female).\n\n"
                 "- Male and female: T. rex, V-Rex, Giganotosaurus, Spinosaurus, Oviraptor, Mutadon, Spinoraptor, Baryonyx, Carnotaurus, Allosaurus, Ceratosaurus, Herrerasaurus, Suchomimus, "
                 "Compsognathus, Microraptor, Protoceratops, Hypsilophodon, Microceratus, Pteranodon, Quetzalcoatlus, Dimorphodon, "
                 "Triceratops, Styracosaurus, Sinoceratops, Gallimimus, Stegosaurus, Pachycephalosaurus, Ankylosaurus, Brachiosaurus, Diplodocus, Mamenchisaurus, Apatosaurus, Camarasaurus, Nigersaurus, Dreadnoughtus, Therizinosaurus, Ankylodocus, Parasaurolophus, Corythosaurus, Edmontosaurus, Lambeosaurus, Dimetrodon, "
                 "Mosasaurus (no eggs: it gives birth to live young in the water, as real mosasaurs did), "
                 "Dunkleosteus (a fish: it lays its eggs on the bottom, under water), Smilodon (a mammal: no eggs - the lab grows its cub in an embryo pod, an artificial womb that hatches like an egg; a breeding pair leaves a pod at its den).\n\n"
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
                 "ones crash straight through hedges, bushes and leaves when they are after you (with mobGriefing on) - but "
                 "never through logs, fences or walls, and a gap between trees too narrow for their body stops them.\n\n"
                 "- Milk cures Scorpios venom and washes Dilophosaurus venom from your eyes. A shield blocks the spit.\n\n"
                 "- Drop a torch or fire a firework to lure a Distortus rex away. A firework distracts a Giganotosaurus too.\n\n"
                 "- A Giganotosaurus bite keeps bleeding (Laceration): drink milk.\n\n"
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
                 "sight, and waits for you to come down. Swimming away from one that can't swim? It runs along the bank "
                 "to where you will come out.\n\n"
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
                  "Dimetrodon: cows too. The big hunters (Ceratosaurus, Carnotaurus, Allosaurus, Baryonyx, Suchomimus, "
                  "Spinosaurus, T. rex, Giganotosaurus): horses, llamas, camels, pandas, polar bears, sniffers, hoglins. "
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
                  "ocelots hunt the smallest dinosaurs (Compsognathus, Microraptor, Microceratus, Dimorphodon) and "
                  "hatchlings (never yours) - and the grown-ups of a hatchling's kind come to its defence; polar bears take the "
                  "small plant-eaters too. Iron golems go for a predator attacking a villager. "
                  "Your tamed wolves defend you against dinosaurs, as against anything.\n\n"
                  "- Pets and tamed animals: a tamed dinosaur never attacks your other pets or villagers, and goes for a "
                  "monster that goes for you - if it is big enough to take it on.\n\n"
                  "- Carried off: a flier only ever lifts something smaller than itself. The Pteranodon: you, chickens, "
                  "pigs, sheep, goats, wolves, turtles, small dinosaurs. The Mutadon: a cow too. The Quetzalcoatlus: "
                  "cows and llamas. Monsters they are fighting (a zombie, a skeleton) are carried up and dropped - "
                  "never eaten. The Dimorphodon only takes chicks, kits, silverfish and the tiniest dinosaurs.\n\n"
                  "Server owners can switch each part of this off in the config (the food chain section). Datapacks "
                  "can give other mods' mobs their place in it with the mod's entity type tags (small prey, hostile "
                  "foes, dinosaur hunters, what fliers can snatch...)."),
    'commands': ('Commands',
                 "For operators (cheats on), to skip the hunt for DNA.\n\n"
                 "/prehistoricreborn dna <creature> [quality]\n"
                 "- gives a DNA disc of that creature (any quality from 1 to 100 %).\n\n"
                 "/prehistoricreborn formula <dinosaur>\n"
                 "- gives every disc of its formula at 100 %, ready for the Hybridizer."),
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
    "fences, gates and glass to get out (mobGriefing). Keep two or more, behind stone.\n\n"
    "Cannot be tamed: lab-grown ones are wild too.")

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

HANDBOOK['raphus_rex'] = ('Raphus rex',
    "The DodoRex of ARK: Survival Evolved - a lab-made hybrid of the T. rex and the dodo: from a distance a T. rex, "
    "with a dodo's head and a huge hooked beak, and a coat of feathers over its back, neck and thighs (the face, the "
    "throat, the belly, the shins and the tail stay bare). Four colour schemes: ARK (brown, rusted gold in places), "
    "White Dodo, Slate (the real dodo's blue-grey) and Nightfall.\n\n"
    "Formula: T. rex + Chicken (Minecraft's stand-in for the dodo).\n\n"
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
    "Cannot be tamed, and it is no mount (the Pteranodon is the one flying mount). Hatch it where there is room - "
    "it will not stay in a pen.")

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
    "- Camp Cretaceous (only when the server config stops carnivores attacking players): fed, it leaves you alone "
    "unless you attack it - a curious one may even come over to sniff at you. Otherwise it is as dangerous as any "
    "hunter.\n\n"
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
    "display - arms and feathers fanned, a hiss. Keep coming and a wild one pecks you (unless meat-eaters "
    "attacking players is switched off in the config); creatures that keep coming are attacked.\n\n"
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
    "an iron door six - then barges in after you, room to room. Only stone walls stop it. With mobGriefing off it "
    "pushes wooden doors and gates open instead, and gives up on the rest.\n\n"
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
    "blocks to the top of its head and 22 blocks from nose to tail - the biggest animal in the mod. Its fore legs are "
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
    "the vegetation behind it (only with mobGriefing on). Its wide mouth also hoovers up any food lying on the ground in "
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
    "heaviest animal in the mod: at its true size about 26 blocks from nose to tail tip, its hips nearly 5 blocks up "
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
    "round; mobGriefing).\n\n"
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
    stale = [k for k in data if k.startswith(f'jei.{NS}.info.') or k.startswith(f'handbook.{NS}.')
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
    for ch, (title, body) in HANDBOOK.items():
        data[f'handbook.{NS}.{ch}.title'] = title
        data[f'handbook.{NS}.{ch}.body'] = body
    w(path, data)


def main():
    crafting()
    tags_and_loot()
    sounds()
    lang()
    print('lab data written')


if __name__ == '__main__':
    main()
