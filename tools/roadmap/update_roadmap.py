"""Regenerates docs/Dinosaurs-list.md (the roadmap) from the mod's source.

An animal counts as added as soon as its entity is registered in ModEntities.java: its name is crossed out, it is
ticked, the counts, progress bars and badges are recalculated, and it gets a picture card (docs/images/<id>/hero.png,
rendered with tools/docs_images/render.py). Nothing needs to be edited by hand.

usage (from the repository root):  python tools/roadmap/update_roadmap.py
"""
import os, re

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
ENTITIES = os.path.join(ROOT, 'versions', '1.21.1', 'common', 'src', 'main', 'java', 'com', 'prehistoricreborn', 'registry', 'ModEntities.java')
OUT = os.path.join(ROOT, 'docs', 'Dinosaurs-list.md')

# ------------------------------------------------------------------ the roadmap
LAB = [  # (name, first seen in)
    ('Distortus rex (D-Rex)', '*Jurassic World Rebirth* (2025)'),
    ('Indominus rex', '*Jurassic World* (2015)'),
    ('Indoraptor', '*Jurassic World: Fallen Kingdom* (2018)'),
    ('Mutadon', '*Jurassic World Rebirth* (2025)'),
    ('Scorpios rex', '*Jurassic World: Camp Cretaceous* (2020)'),
    ('Vastatosaurus rex (V-Rex)', '*King Kong* (2005)'),
    ('Ankylodocus', '*Jurassic World: The Game* (2015)'),
    ('Raphusrex (DodoRex)', '*ARK: Survival Evolved* (2015)'),
    ('Spinoraptor', '*Jurassic World Evolution* (2018)'),
]
HERBIVORES = ['Alamosaurus', 'Amargasaurus', 'Ankylosaurus', 'Apatosaurus', 'Aquilops', 'Brachiosaurus',
              'Brontosaurus', 'Camarasaurus', 'Chasmosaurus', 'Chilesaurus', 'Corythosaurus', 'Diplodocus',
              'Dreadnoughtus', 'Edmontosaurus', 'Heterodontosaurus', 'Hypsilophodon', 'Iguanodon', 'Kentrosaurus',
              'Lambeosaurus', 'Leaellynasaura', 'Lesothosaurus', 'Maiasaura', 'Mamenchisaurus', 'Microceratus',
              'Mussaurus', 'Nasutoceratops', 'Nigersaurus', 'Othnielia', 'Ouranosaurus', 'Pachycephalosaurus',
              'Pachyrhinosaurus', 'Parasaurolophus', 'Patagotitan', 'Plateosaurus', 'Protoceratops', 'Shunosaurus',
              'Sinoceratops', 'Stegosaurus', 'Stygimoloch', 'Styracosaurus', 'Therizinosaurus', 'Titanosaurus',
              'Torosaurus', 'Triceratops', 'Vectipelta']
# (added to the original lists at the user's request, as small pets: Microraptor (carnivore), Hypsilophodon (herbivore))
# (added from tools/sound_library at the user's request: every animal with sounds there that is not in the mod yet)
CARNIVORES = ['Abelisaurus', 'Achillobator', 'Allosaurus', 'Alvarezsaurus', 'Atrociraptor', 'Baryonyx',
              'Becklespinax', 'Carcharodontosaurus', 'Carnotaurus', 'Ceratosaurus', 'Coelurus', 'Compsognathus',
              'Dilophosaurus', 'Elaphrosaurus', 'Giganotosaurus', 'Guanlong', 'Herrerasaurus', 'Majungasaurus',
              'Megalosaurus', 'Metriacanthosaurus', 'Microraptor', 'Monolophosaurus', 'Moros intrepidus',
              'Proceratosaurus', 'Pyroraptor', 'Rugops', 'Segisaurus', 'Spinosaurus', 'Stenonychosaurus',
              'Suchomimus', 'Tarbosaurus', 'Troodon', 'Tyrannosaurus rex', 'Utahraptor', 'Velociraptor']
OMNIVORES = ['Gallimimus', 'Ornithomimus', 'Oviraptor']
OTHERS = [  # (name, group)
    ('Arsinoitherium', '🐾 Prehistoric mammal'), ('Beelzebufo', '🐸 Prehistoric amphibian'),
    ('Cearadactylus', '🪽 Flying reptile'), ('Deinosuchus', '🐊 Crocodile relative'),
    ('Deinotherium', '🐾 Prehistoric mammal'), ('Dimetrodon', '🦎 Synapsid'), ('Dimorphodon', '🪽 Flying reptile'),
    ('Dodo', '🪶 Prehistoric bird'), ('Dunkleosteus', '🐟 Prehistoric fish'),
    ('Elasmotherium', '🐾 Prehistoric mammal'), ('Hyaenodon', '🐾 Prehistoric mammal'),
    ('Ichthyosaurus', '🌊 Marine reptile'), ('Kairuku', '🪶 Prehistoric bird'),
    ('Leptictidium', '🐾 Prehistoric mammal'), ('Liopleurodon', '🌊 Marine reptile'),
    ('Livyatan', '🐋 Prehistoric whale'), ('Ludodactylus', '🪽 Flying reptile'), ('Lystrosaurus', '🦎 Synapsid'),
    ('Mammoth', '🐾 Prehistoric mammal'), ('Megatherium', '🐾 Prehistoric mammal'),
    ('Moganopterus', '🪽 Flying reptile'), ('Mosasaurus', '🌊 Marine reptile'), ('Nothosaurus', '🌊 Marine reptile'),
    ('Paraceratherium', '🐾 Prehistoric mammal'), ('Plesiosaurus', '🌊 Marine reptile'),
    ('Postosuchus', '🐊 Crocodile relative'), ('Pteranodon', '🪽 Flying reptile'),
    ('Pterodactylus', '🪽 Flying reptile'), ('Quetzalcoatlus', '🪽 Flying reptile'),
    ('Smilodon', '🐾 Prehistoric mammal'), ('Titanis', '🪶 Prehistoric bird'), ('Tropeognathus', '🪽 Flying reptile'),
    ('Zhenyuanopterus', '🪽 Flying reptile'),
]
# one-line highlights under each animal's picture card (an added animal without one gets a plain card)
HIGHLIGHTS = {
    'indominus_rex': '8 skins · active camouflage · fake-retreat ambush · thermal sight · claws',
    'tyrannosaurus_rex': '6 variants · hunts when hungry · rexes team up · arch-rival of the Indominus',
    'scorpios_rex': 'Venom spine strike · climbs walls and trees · night hunter · raised quills',
    'distortus_rex': 'Six limbs · grabs and holds prey · drawn to light · smashes through walls',
    'vastatosaurus_rex': 'Families of three · lies in wait in foliage · crushes prey · tracks by scent',
    'indoraptor': 'Opens doors · pretends not to look at you · plays dead · answers the laser',
    'mutadon': 'Flies · perches up high · dives claws-first · hunts in packs',
    'spinoraptor': 'Spinosaurus x Velociraptor · pack pounce and pin · sail display · swims and fishes · glows (Lux)',
    'achillobator': 'The giant raptor · heavy pounce knocks prey down · talon kick · leads the Velociraptors · dominance fights',
    'ankylodocus': 'Tail club on a whip tail · breaks bones · chainmail armour · spiked',
    'dilophosaurus': 'Spits blinding venom · fans its frill · calls the pack to hunt',
    'velociraptor': 'Pack hunter · flanks and pounces · opens doors · imprints · the Raptor Clicker',
    'giganotosaurus': 'Biggest land carnivore · bleeding bite · body slam · rival of the T. rex',
    'spinosaurus': 'The great sail · ambushes from the water · catches fish · hunts the T. rex',
    'baryonyx': "Hooks fish out of rivers · swims · fire won't stop it · siblings avenge each other",
    'suchomimus': 'Crocodile mimic · watches from the shallows · drags prey into the water',
    'carnotaurus': "Bull charge · can't turn at speed · chameleon skin at night · hunts in pairs",
    'allosaurus': 'Hatchet bite · bleeds its prey · loose hunting groups · drawn to campfires',
    'ceratosaurus': 'Horned river hunter · water ambush · blade teeth · rival of the Allosaurus',
    'herrerasaurus': 'Early dinosaur · ambush from cover · pounce · jaw grip · night hunter',
    'guanlong': 'Crested early tyrannosaur · crest display duels and courtship · fragile crest · family hunts · leaps',
    'compsognathus': 'Pet · packs that swarm the weak · scavenger · fetches items · warns of mobs',
    'microraptor': 'Pet · four wings · climbs and glides · rides your shoulder · slow falling',
    'gallimimus': 'Fastest runner · flock that turns as one · stampedes · races your horse',
    'oviraptor': 'Pet · tamed with eggs · egg thief · broods its clutch · flock alarm calls',
    'triceratops': 'Three horns · warns, then charges · locks horns · defends calves · the sick trike',
    'styracosaurus': 'Spiked frill that bites back · calf ring · bluffs hunters · territorial',
    'sinoceratops': 'Gentle and curious · licks sleeping players · calmed by food · breaks free',
    'protoceratops': 'Pet · beak-locks raptors · frill display · digs up treasure from sand',
    'microceratus': 'Pet · tiny and skittish · scatters and hides · forages berries · decoy',
    'stegosaurus': 'Thagomizer tail · plates flush red · easily startled · guards its calves',
    'ankylosaurus': 'Living tank · tail club breaks bones · hunkers down · can be flipped',
    'pachycephalosaurus': 'Dome ram · smashes walls and boats · head-butting contests · territorial',
    'therizinosaurus': 'Scythe claws · impales giants · sees only movement · very territorial',
    'hypsilophodon': 'Pet · zig-zag sprinter · herd lookout · digs up crops · leads you home',
    'parasaurolophus': 'Crest alarm call · runs on two legs · herd stampede · mixed herds',
    'corythosaurus': 'Booming helmet call · breeding display · escapes into deep water',
    'edmontosaurus': 'Huge migrating herds · stand-off against hunters · survives tail bites',
    'utahraptor': 'Tame and ride it · pins prey under its sickle claws · family pack · drawn to trapped animals',
    'stygimoloch': 'Spiked ram that bleeds · bowls everything over · rams its way out of pens · crown display',
    'brontosaurus': 'Thunder stomp shockwave · neck slam · neck-sparring males · far-carrying infrasound',
    'tarbosaurus': 'Locking bite holds and breaks bone · tracks blood trails by smell · feud with the T. rex',
    'iguanodon': 'Thumb-spike stab · the herd stands together · treks to new nesting grounds',
    'lambeosaurus': 'Hatchet crest · herd sentinels on watch · mobs small hunters',
    'brachiosaurus': 'True scale giant · rears up to browse · hand-feeding · the famous sneeze',
    'apatosaurus': 'Whip-crack tail · herd mourns its dead · stampedes · calves in the middle',
    'diplodocus': 'Supersonic tail whip · sweeping neck · rears on a tail tripod',
    'camarasaurus': "Eats what others won't · migrates in a column · hatchlings hide",
    'mamenchisaurus': 'Longest neck · feeds across rivers · tail club · loves bamboo',
    'nigersaurus': 'Vacuum-cleaner head · mows paths through plants · 500 teeth',
    'dreadnoughtus': 'Heaviest of all · fears nothing · earth-shaking steps · warm nests',
    'pteranodon': 'Flying mount · snatches prey · fishing dives · colonies',
    'quetzalcoatlus': 'Largest flier · knocks fliers out of the sky · stalks on the ground',
    'dimorphodon': 'Climbs trees and cliffs · short flights · swarms · guards its nest',
    'mosasaurus': 'Breaches for prey · drags you under · rams boats · never leaves the water',
    'dunkleosteus': 'Armoured fish · armour-cutting bite · breaks shields · suction ambush',
    'dimetrodon': 'Sail-backed synapsid · basks to warm up · slow when cold · bank ambush',
    'smilodon': 'Sabre-toothed cat · pounce, pin and stab · prides · born from a lab pod',
    'raphus_rex': 'Dodo beak that crushes shields · hooks and flings · feather display · lured by fruit',
    'metriacanthosaurus': 'Back ridge raised in display · territorial, alone or in pairs · head-shoving contests · leaps from forest cover',
    'rugops': 'Scavenger that smells blood · steals kills · flushing face crest · picks on the wounded',
}
HIGHLIGHTS['proceratosaurus'] = 'Early tyrannosaur · scissor bite · leaps · small hunting groups · crest display · wary of big predators'
HIGHLIGHTS['carcharodontosaurus'] = 'Shark-toothed bite that bleeds · Bloodrage and killing frenzy · war cry · follows the blood trail'

HIGHLIGHTS['othnielia'] = 'Pet · lives in the sauropods\' shadow · dodges their feet · sentinel alarm warns the giants · wakes you at night'

HIGHLIGHTS['coelurus'] = 'Long-legged sprinter · zig-zag escape · running snatch · waits at the big hunters\' kills'
HIGHLIGHTS['majungasaurus'] = 'Cannibal · bites and holds on · ambush from cover · horn display · hunts young sauropods'
HIGHLIGHTS['segisaurus'] = 'Pet · Dune Scout: excavates suspicious sand, digs up finds, hears unseen mobs · shelters from the midday heat · sand baths'
HIGHLIGHTS['chilesaurus'] = 'The "platypus dinosaur": a plant-eater on a hunter\'s frame · bluffs small hunters (rears up, arms spread) · big herds · blunt-claw swipe when cornered'
HIGHLIGHTS['mussaurus'] = 'The "mouse lizard": hatchlings walk on all fours, rise onto two legs as they grow · herds by age (creche, juvenile cohort, solitary adults) · communal nesting grounds · rears up to browse · thumb-claw and tail swipes'
HIGHLIGHTS['maiasaura'] = 'Good mother · nesting colonies · feeds its nestlings · mobs egg thieves · huge migrating herds'
HIGHLIGHTS['mammoth'] = 'The woolly mammoth · a MOUNT with two seats: the charge throws small mobs aside, trumpet and stomp · bond a calf with apples · spiralling tusks: tusk swing, stomp, sweeps snow to graze · the trunk trumpets, fetches items, sprays out fires · never freezes · matriarchal herds, calf ring, mourns its dead · 4 coats'
HIGHLIGHTS['deinotherium'] = 'The hoe-tusker (a mammal) · tusks on the lower jaw, curving down: hooks, rakes and shoves · feeds with its trunk, strips bark, pulls down branches · ear-spread warning and a devastating charge · musth bulls · mud baths · 4 hides'
HIGHLIGHTS['elasmotherium'] = 'The "Siberian unicorn": a giant woolly rhino (a mammal, born from a lab pod) · the horn CHARGE: paws, snorts, then a long straight gallop - the faster, the harder the gore · bulls\' horn duels · mothers charge without warning · sweeps snow aside to graze · tameable by its imprinted friend · 4 woolly coats'
HIGHLIGHTS['chasmosaurus'] = 'The long-frilled ceratopsian · the frill flushes with colour and is tilted and waved in its display · bluffs first: the mock charge that pulls up short · frill contests between rivals · courting display · a sharp beak · rings its calves · 4 colour schemes'
HIGHLIGHTS['arsinoitherium'] = 'Two-horned giant mammal of the Eocene mangroves · the horn butt that shoves you back · horn contests and clashes · the territorial bellow · foot-drum alarm · wades, wallows and swims · 4 colourings'
HIGHLIGHTS['megatherium'] = 'The giant ground sloth (a mammal) · walks on its knuckles · rears up on a tripod of hind legs and tail to browse the tree tops and to threaten · huge claws: bleeding swipes, the two-handed stab · stands its ground against any hunter · steals kills · hates insects · 4 coats'
HIGHLIGHTS['troodon'] = 'Nocturnal pack hunter · glowing eyes · paralysing venom, bite and back off · brooding male · pet: night watcher'
HIGHLIGHTS['ornithomimus'] = 'Feathered bird mimic · wing display · swerving escape · cornered kick · pecks up chickens, eggs and berries'

HIGHLIGHTS['ludodactylus'] = 'Toothed "toy" pterosaur · fishing dives · the quad launch · cliff colonies · clockwork crest display · coughs up leaves'
HIGHLIGHTS['vectipelta'] = 'Small spiky ankylosaur · blade spikes cut attackers · sacral shield · belly-down crouch · spiked tail and flank swing, no club'
HIGHLIGHTS['alvarezsaurus'] = 'One-claw insect digger · claws silverfish out of infested stone · night forager with owl-like ears · flock alarm'
HIGHLIGHTS['leptictidium'] = 'Pet (a mammal) · hops on its long hind legs · freezes, rears up, then bolts with an alarm squeak and a foot drum · always snuffling for grubs · pet: the Snuffler sniffs out infested stone, tripwires, TNT, sculk and spawners'
HIGHLIGHTS['dodo'] = 'Pet (a bird) · fearless of people · waddles and trips over its own feet · mad about melons, the flock squabbles · wing-flap display · pet: the gardener - plants your seeds and saplings, they sprout at once · hens lay eggs'
HIGHLIGHTS['kairuku'] = 'Giant penguin (a bird) · flies under water after fish and squid · porpoises away from sea predators · toboggans on its belly over snow and ice · braying ecstatic display · mutual preening · the egg on its feet · huddles keep you warm'
HIGHLIGHTS['leaellynasaura'] = 'Pet · polar: never freezes, grazes under snow · night eyes · tail-wrap huddle · clan with a matriarch · keeps you warm'
HIGHLIGHTS['zhenyuanopterus'] = 'Lake fisher · needle-tooth fish trap · sideways sweep of the jaws · floats on the water · quad launch from water · perches'
HIGHLIGHTS['moganopterus'] = 'The needle head: a comb of fish-trap teeth · wades and strikes like a heron · skim-fishing · thermals · colonies · defends its nest'
HIGHLIGHTS['tropeognathus'] = 'Ocean soarer · skim-fishes with its keel jaws · long voyages · crest-slapping duels at the lek · keels flush red'
HIGHLIGHTS['patagotitan'] = 'Biggest of all · infrasound call heard far away · herds trek side by side · titanic stomp · guards its calves · calves hide in the forest'
HIGHLIGHTS['livyatan'] = 'Raptorial sperm whale · the biggest teeth of any animal, in both jaws · surfaces to blow · echolocates you through murky water · stunning click · rams boats with its forehead · grip and tear, drags you under · pods · fights the Mosasaurus'
HIGHLIGHTS['paraceratherium'] = 'Largest land mammal ever · treetop browser with a prehensile lip · calf shelters under its mother, who guards it fiercely · necking duels · rearing stomp and hind kick · dust baths, drought-hardy · tamed by hand-feeding: the biggest mount · 4 coats'
HIGHLIGHTS['cearadactylus'] = 'Toothed fish-grabber · skims the water, jaws open · rosette of interlocking fangs · quad launch · colony dives on nest intruders'
HIGHLIGHTS['beelzebufo'] = 'The devil frog (an amphibian) · buries itself in the mud and lures with its toes · swallows small animals whole · sticky tongue: insects give cementing paste · leaps · armoured head · puffs up and screams · night chorus · spawn, tadpoles, froglets'
HIGHLIGHTS['hyaenodon'] = 'Giant hyaenodont (a mammal) · pack hunter that flanks and whoops · bone-crushing bite through armour, cracks shields · mobs other hunters off their kills · pecking order at the carcass'
HIGHLIGHTS['titanis'] = 'Terror bird · hatchet strikes with a hooked beak · grabs and slams small prey · one of the fastest runners · pairs hunt: one flushes, one ambushes · crest-and-wing display · steals kills'
HIGHLIGHTS['deinosuchus'] = 'The terror crocodile (a giant alligatoroid) · lies in wait with only its eyes out · lunge from the water · seize, drag under, DEATH ROLL · shell-crushing bite · basks agape · bellows, the water dancing · guards its nest mound · 4 hides'
HIGHLIGHTS['postosuchus'] = 'Triassic croc-line apex predator · ambush from cover · bite, grab and shake · rears up on its hind legs to threaten and fight · scent-marks its territory, dominance fights · scatters small hunter packs · dies of thirst in a drought'

# 1.6.0 batch 2 (tools/new_species)
HIGHLIGHTS['moros'] = 'Small, long-legged early tyrant · sprint bursts · the harrier runs its quarry into the ground · hit-and-run bites · stowaway in boats and minecarts'
HIGHLIGHTS['alamosaurus'] = 'Last North American titanosaur · osteoderm-armoured back turns bites and arrows · old foe of the T. rex · shield wall before the calves · a carcass that feeds the badlands'
HIGHLIGHTS['megalosaurus'] = 'The first dinosaur ever named · river ambush and the lunge from the bank · raking thumb claws that bleed · scavenger · the Crystal Palace statue skin'
HIGHLIGHTS['abelisaurus'] = 'Namesake of the abelisaurids · head-slam combo: the ram, then the bite · rending bites that bleed · armoured skull turns blows'
HIGHLIGHTS['monolophosaurus'] = 'Single crest · crest display · booming crest call brings its mate · hunts in pairs · lake fisher'
HIGHLIGHTS['titanosaurus'] = 'The namesake titanosaur · ARK\'s walking base: up to four players ride on its back · crushing tread · too big to bother'
HIGHLIGHTS['amargasaurus'] = 'Spiny neck · spine rattle warns hunters off · spine guard stabs back · spine thrust · courtship display'
HIGHLIGHTS['shunosaurus'] = 'Club-tailed sauropod · spiked tail club breaks bones · club stance · warning swing · club contests'
HIGHLIGHTS['plateosaurus'] = 'The best-known early dinosaur · herd treks to water · pulls branches down with its thumb claws · turns on the Postosuchus · mired in the mud'
HIGHLIGHTS['becklespinax'] = 'Tall-spined allosauroid · sail display backs smaller hunters down · basks to warm the sail, sluggish in the cold · sail duels'
HIGHLIGHTS['torosaurus'] = 'Biggest skull of any land animal · great frill display faces hunters down · frill shield · herd ring · elder of the Triceratops herds'
HIGHLIGHTS['atrociraptor'] = 'Jurassic World Dominion\'s attack raptor · hunts whatever your Targeting Laser marks · rooftop leaps · runs down riders · lies in wait'
HIGHLIGHTS['ouranosaurus'] = 'Sail-backed iguanodont · sail display · basks in the morning sun · built for the desert · territorial pairs'
HIGHLIGHTS['pyroraptor'] = 'Jurassic World Dominion\'s feathered diver · stalks from under the ice and bursts up through it · strike from below · feather display · cold-hardy'
HIGHLIGHTS['pachyrhinosaurus'] = 'Thick-nosed polar ceratopsian · boss ram hurls you back · breaks the ice · cold-hardy, grazes under snow · migrating herds · leader contests'
HIGHLIGHTS['heterodontosaurus'] = 'Pet · tusk display and bleeding tusk bite · eats bugs and eggs, keeps pests off you · dives into a burrow and vanishes'
HIGHLIGHTS['lesothosaurus'] = 'Pet · tiny flock runner · the sentinel warns every plant-eater · sprint bursts · sleeps out the drought'
HIGHLIGHTS['nasutoceratops'] = 'Big-nosed longhorn · longhorn hook flings everything in front of it · bull\'s temper · smells hunters through walls · sounds the alarm for every herd'
HIGHLIGHTS['aquilops'] = 'Pet · raven-sized "eagle face" · digs itself in when danger comes · beak nips that bleed · watches your back'
HIGHLIGHTS['stenonychosaurus'] = 'Big-brained troodontid · opens gates, doors and works levers · mimics calls and lures prey · sees the invisible at night · the dinosauroid'
HIGHLIGHTS['elaphrosaurus'] = 'The fastest runner: outruns a horse · the nimble dodge · snatches food off the ground and out of your hand'
HIGHLIGHTS['pterodactylus'] = 'Shoulder pet · the first pterosaur ever named · perches on your shoulder, flies alongside · scouts for monsters · brings you fish'
HIGHLIGHTS['kentrosaurus'] = 'Spiky stegosaur · the fastest tail breaks bones, lashes back · spikes stab attackers · tail stance · warning rattle'
HIGHLIGHTS['lystrosaurus'] = 'Pet (a synapsid) · survivor of the Great Dying: sleeps in its den, shrugs off poison and heat, survives a killing blow · clinging bite · groom it: +35 % XP'
HIGHLIGHTS['liopleurodon'] = 'Apex pliosaur · smells prey through the water · strike from the deep · beach lunge · twist-feeding · hunts the sea mounts · the Magical Liopleurodon'
HIGHLIGHTS['plesiosaurus'] = 'Gentle sea mount · tame it with fish, saddle and ride it · neck strike and fish for its rider · stomach-stone ballast · the Loch Ness pose'
HIGHLIGHTS['ichthyosaurus'] = 'The fastest sea mount · leaps and porpoises · bow-rides boats · huge eyes: night vision for its rider · live birth, tail first'
HIGHLIGHTS['nothosaurus'] = 'Pet · seal-like Triassic shore reptile · swims far faster than it waddles · fishes and brings you part of its catch · hauls out to bask · barks'

# ------------------------------------------------------------------ helpers

CARD_W, CARD_H, CARD_PAD = 1200, 640, 24


def make_card(eid):
    """docs/images/<id>/card.png: the hero picture fitted, centred, on a transparent canvas of one fixed size, so the
    picture cards in the roadmap and the README gallery line up in even rows whatever the animal's shape."""
    hero = os.path.join(ROOT, 'docs', 'images', eid, 'hero.png')
    card = os.path.join(ROOT, 'docs', 'images', eid, 'card.png')
    if not os.path.exists(hero) or (os.path.exists(card) and os.path.getmtime(card) >= os.path.getmtime(hero)):
        return
    from PIL import Image
    im = Image.open(hero).convert('RGBA')
    k = min((CARD_W - 2 * CARD_PAD) / im.width, (CARD_H - 2 * CARD_PAD) / im.height)
    im = im.resize((max(1, round(im.width * k)), max(1, round(im.height * k))), Image.LANCZOS)
    out = Image.new('RGBA', (CARD_W, CARD_H), (0, 0, 0, 0))
    out.paste(im, ((CARD_W - im.width) // 2, (CARD_H - im.height) // 2), im)
    out.save(card, optimize=True)

# roadmap names whose registry name isn't simply the name lower-cased (the mod's id for the animal)
ENTITY_IDS = {'Raphusrex (DodoRex)': 'raphus_rex', 'Moros intrepidus': 'moros'}

def entity_id(name):
    """'Distortus rex (D-Rex)' -> 'distortus_rex' (the registry name the mod uses)."""
    if name in ENTITY_IDS:
        return ENTITY_IDS[name]
    return re.sub(r'[^a-z0-9]+', '_', re.sub(r'\(.*?\)', '', name).strip().lower()).strip('_')

def registered():
    src = open(ENTITIES, encoding='utf-8').read()
    return set(re.findall(r'ENTITY_TYPES\.register\(\s*"([a-z0-9_]+)"', src))

def bar(done, total):
    if total == 0 or done == 0:
        return '░' * 10
    full = done * 10 // total
    if full == 0:
        return '▌' + '░' * 9
    return '█' * full + '░' * (10 - full)

def pct(done, total):
    return round(100 * done / total) if total else 0

def nm(name, added):
    return f'~~{name}~~' if added else name

def tick(added):
    return '✅' if added else '⬜'

def two_column(names, added):
    half = (len(names) + 1) // 2
    rows = ['| # | Animal | Status | | # | Animal | Status |', '|:--:|:--|:--:|:--:|:--:|:--|:--:|']
    for i in range(half):
        a = names[i]
        left = f'| {i + 1} | {nm(a, a in added)} | {tick(a in added)} |'
        if i + half < len(names):
            b = names[i + half]
            right = f' | {i + half + 1} | {nm(b, b in added)} | {tick(b in added)} |'
        else:
            right = ' | | | |'
        rows.append(left + right)
    return '\n'.join(rows)

# ------------------------------------------------------------------ build
def main():
    reg = registered()
    is_added = lambda n: entity_id(n) in reg
    lab_names = [n for n, _ in LAB]
    other_names = [n for n, _ in OTHERS]
    cats = [('🧬 Lab-made (hybrids / genetically engineered)', lab_names), ('🌿 Herbivores', HERBIVORES),
            ('🥩 Carnivores', CARNIVORES), ('🍖 Omnivores', OMNIVORES),
            ('🌊 Prehistoric creatures (not dinosaurs)', other_names)]
    added = {n for _, names in cats for n in names if is_added(n)}
    total = sum(len(names) for _, names in cats)
    done = len(added)

    progress = ['| Category | Added | Total | Progress |', '|:--|:--:|:--:|:--|']
    for label, names in cats:
        d = sum(1 for n in names if n in added)
        progress.append(f'| {label} | {d} | {len(names)} | `{bar(d, len(names))}` {pct(d, len(names))}% |')
    progress.append(f'| **Total** | **{done}** | **{total}** | `{bar(done, total)}` **{pct(done, total)}%** |')

    # picture cards, in roadmap order, two per row
    order = [n for _, names in cats for n in names if n in added]
    cells = []
    for n in order:
        eid = entity_id(n)
        img = f'images/{eid}/card.png'
        make_card(eid)
        # every piece in its own block element (not <br>): Markdown viewers that ignore line breaks inside table
        # cells would otherwise run the name and the line of features together on one line
        pic = (f'<p><img src="{img}" alt="{n}" width="100%"></p>\n'
               if os.path.exists(os.path.join(ROOT, 'docs', img)) else '')
        hl = HIGHLIGHTS.get(eid)
        cells.append(f'<td align="center" valign="top" width="50%">\n{pic}<p><b>{n}</b></p>' + (f'\n<p><sub>{hl}</sub></p>' if hl else '') + '\n</td>')
    card_rows = []
    for i in range(0, len(cells), 2):
        pair = cells[i:i + 2]
        if len(pair) == 1:
            pair.append('<td valign="top" width="50%"></td>')
        card_rows.append('<tr>\n' + '\n'.join(pair) + '\n</tr>')
    cards = '<table>\n' + '\n'.join(card_rows) + '\n</table>' if cells else '*None yet.*'

    lineup = os.path.exists(os.path.join(ROOT, 'docs', 'images', 'lineup.png'))
    lineup_names = ' · '.join(n.split(' (')[0] for n in sorted(order, key=lambda n: SCALE_ORDER.get(entity_id(n), 99)))
    lab_rows = ['| # | Animal | First seen in | Status |', '|:--:|:--|:--|:--:|'] + \
        [f'| {i + 1} | {nm(n, n in added)} | {src} | {tick(n in added)} |' for i, (n, src) in enumerate(LAB)]
    omni_rows = ['| # | Animal | Status |', '|:--:|:--|:--:|'] + \
        [f'| {i + 1} | {nm(n, n in added)} | {tick(n in added)} |' for i, n in enumerate(OMNIVORES)]
    other_rows = ['| # | Animal | Group | Status |', '|:--:|:--|:--|:--:|'] + \
        [f'| {i + 1} | {nm(n, n in added)} | {g} | {tick(n in added)} |' for i, (n, g) in enumerate(OTHERS)]

    md = f'''<!-- Generated by tools/roadmap/update_roadmap.py from the entities registered in the mod. Do not edit by hand. -->
<div align="center">

<img src="branding/banner.png" alt="Prehistoric Reborn" width="100%">

# 🦖 Prehistoric Reborn: Dinosaur Roadmap

**Every dinosaur and prehistoric animal planned for the mod, and how far along each one is.**

![Added](https://img.shields.io/badge/added-{done}%20of%20{total}-2ea44f?style=for-the-badge)
![Progress](https://img.shields.io/badge/progress-{pct(done, total)}%25-f0a500?style=for-the-badge)
![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62b47a?style=for-the-badge)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1-e04e14?style=for-the-badge)
![Fabric](https://img.shields.io/badge/Fabric-0.16+-dbd0b4?style=for-the-badge)
![Forge](https://img.shields.io/badge/Forge-52.1+-1e2d44?style=for-the-badge)
''' + (f'''
<img src="images/lineup.png" alt="The animals in the mod, side by side at their true in-game size" width="100%">

<sub>{lineup_names}, shown at their true in-game sizes</sub>
''' if lineup and order else '') + f'''
</div>

---

## 📊 Progress at a glance

{chr(10).join(progress)}

**Legend:** ✅ Added (crossed out in the lists below) · ⬜ Pending

---

## ✅ Already in the mod

{cards}

Animations, skins and close-ups for each animal are in [`images/`](images/).

---

## 🧬 Lab-Made (Hybrids / Genetically Engineered)

{chr(10).join(lab_rows)}

---

## 🦕 Natural Dinosaurs

### 🌿 Herbivores

{two_column(HERBIVORES, added)}

### 🥩 Carnivores

{two_column(CARNIVORES, added)}

### 🍖 Omnivores

{chr(10).join(omni_rows)}

---

## 🌊 Prehistoric Creatures (Not Technically Dinosaurs)

{chr(10).join(other_rows)}
'''
    open(OUT, 'w', encoding='utf-8').write(md)
    print(f'{OUT}: {done} of {total} added ({", ".join(order)})')

# left-to-right order of the lineup banner (smallest first): the same list as `order` in tools/docs_images/render.py
SCALE_ORDER = {sp: i for i, sp in enumerate(['microraptor', 'microceratus', 'dimorphodon', 'compsognathus', 'oviraptor', 'protoceratops', 'hypsilophodon', 'smilodon', 'dimetrodon', 'velociraptor', 'pteranodon', 'dilophosaurus', 'mutadon', 'spinoraptor', 'indoraptor', 'scorpios_rex', 'herrerasaurus', 'pachycephalosaurus', 'gallimimus', 'styracosaurus', 'sinoceratops', 'carnotaurus', 'baryonyx', 'suchomimus', 'ceratosaurus', 'allosaurus', 'ankylosaurus', 'triceratops', 'stegosaurus', 'nigersaurus', 'corythosaurus', 'parasaurolophus', 'edmontosaurus', 'lambeosaurus', 'therizinosaurus', 'quetzalcoatlus', 'indominus_rex', 'tyrannosaurus_rex', 'raphus_rex', 'spinosaurus', 'vastatosaurus_rex', 'distortus_rex', 'giganotosaurus', 'mosasaurus', 'dunkleosteus', 'camarasaurus', 'diplodocus', 'ankylodocus', 'apatosaurus', 'mamenchisaurus', 'brachiosaurus', 'dreadnoughtus'])}
_so = sorted(SCALE_ORDER, key=SCALE_ORDER.get); _so.insert(_so.index('herrerasaurus') + 1, 'rugops')
SCALE_ORDER = {sp: i for i, sp in enumerate(_so)}

SCALE_ORDER = {sp: i for i, sp in enumerate(sorted(SCALE_ORDER, key=SCALE_ORDER.get)[:SCALE_ORDER['allosaurus']] + ['metriacanthosaurus']
                                             + sorted(SCALE_ORDER, key=SCALE_ORDER.get)[SCALE_ORDER['allosaurus']:])}

SCALE_ORDER = {sp: i for i, sp in enumerate(sorted(SCALE_ORDER, key=SCALE_ORDER.get)[:SCALE_ORDER['smilodon']] + ['proceratosaurus']
                                             + sorted(SCALE_ORDER, key=SCALE_ORDER.get)[SCALE_ORDER['smilodon']:])}
SCALE_ORDER['carcharodontosaurus'] = SCALE_ORDER['giganotosaurus'] - 0.5     # just smaller than its cousin
_o = list(SCALE_ORDER); _o.insert(_o.index('mutadon'), 'achillobator')   # the Achillobator: between the Dilophosaurus and the Mutadon
SCALE_ORDER = {sp: i for i, sp in enumerate(_o)}

SCALE_ORDER['coelurus'] = SCALE_ORDER['hypsilophodon'] + 0.5
SCALE_ORDER = {sp: i for i, sp in enumerate(sorted(SCALE_ORDER, key=SCALE_ORDER.get)[:SCALE_ORDER['hypsilophodon'] + 1] + ['guanlong']
                                               + sorted(SCALE_ORDER, key=SCALE_ORDER.get)[SCALE_ORDER['hypsilophodon'] + 1:])}

SCALE_ORDER['majungasaurus'] = SCALE_ORDER['carnotaurus'] - 0.5      # (just before the Carnotaurus, as in render.py's order)
SCALE_ORDER['segisaurus'] = SCALE_ORDER['compsognathus'] + 0.5   # a little bigger than the compy
SCALE_ORDER['chilesaurus'] = SCALE_ORDER['herrerasaurus'] - 0.5      # ~3.2 m, hips 0.9 m: just smaller than the Herrerasaurus
SCALE_ORDER['mussaurus'] = SCALE_ORDER['ankylosaurus'] - 0.5      # ~6 m, hips 1.6 m: just before the Ankylosaurus (as in render.py's order)
SCALE_ORDER['maiasaura'] = SCALE_ORDER['corythosaurus'] - 0.5     # a little smaller than the Corythosaurus
SCALE_ORDER['mammoth'] = SCALE_ORDER['stegosaurus'] + 0.5   # a bull ~3.3 m at the hump, ~6 t: just bigger than the Stegosaurus
SCALE_ORDER['chasmosaurus'] = SCALE_ORDER['styracosaurus'] - 0.5   # 4.5-5 m: a little smaller than the Styracosaurus
SCALE_ORDER['deinotherium'] = SCALE_ORDER['quetzalcoatlus'] - 0.5   # ~4 m at the shoulder, 10-12 t: just before the Quetzalcoatlus (as in render.py's lineup)
SCALE_ORDER['elasmotherium'] = SCALE_ORDER['styracosaurus'] + 0.5   # 4.5 m, 2 m+ at the shoulder, ~3.5 t: just past the Styracosaurus
SCALE_ORDER['arsinoitherium'] = SCALE_ORDER['pachycephalosaurus'] + 0.5   # 3 m long but 1.75 m at the shoulder, 1-2 t: a heavy rhino
SCALE_ORDER['megatherium'] = SCALE_ORDER['ankylosaurus'] - 0.25   # ~6 m, 4 t, the rump ~2.6 m up: after the Mussaurus, before the Ankylosaurus
SCALE_ORDER['troodon'] = SCALE_ORDER['coelurus'] + 0.25
SCALE_ORDER['othnielia'] = SCALE_ORDER['hypsilophodon'] - 0.5
SCALE_ORDER['ornithomimus'] = SCALE_ORDER['gallimimus'] - 0.5
SCALE_ORDER['ludodactylus'] = SCALE_ORDER['pteranodon'] - 0.5
SCALE_ORDER['alvarezsaurus'] = SCALE_ORDER['compsognathus'] + 0.5
SCALE_ORDER['leaellynasaura'] = SCALE_ORDER['hypsilophodon'] - 0.5
SCALE_ORDER['zhenyuanopterus'] = SCALE_ORDER['pteranodon'] - 0.5     # ~4 blocks of wing (the Pteranodon has ~6.5)
SCALE_ORDER['moganopterus'] = SCALE_ORDER['pteranodon'] + 0.5
SCALE_ORDER['tropeognathus'] = SCALE_ORDER['quetzalcoatlus'] - 0.5   # (8.3 blocks of wing: between the Pteranodon and the Quetzalcoatlus; stands ~2.3 blocks)
SCALE_ORDER['patagotitan'] = SCALE_ORDER['dreadnoughtus'] + 0.5     # the biggest animal in the mod: last in the lineup
SCALE_ORDER['cearadactylus'] = SCALE_ORDER['pteranodon'] - 0.5     # ~4.5 m of wing, 15 kg: smaller than the Pteranodon
SCALE_ORDER['vectipelta'] = SCALE_ORDER['pachycephalosaurus'] - 0.5
SCALE_ORDER['hyaenodon'] = SCALE_ORDER['smilodon'] + 0.5     # ~1.05 m at the shoulder, longer and lower than the Smilodon
SCALE_ORDER['titanis'] = SCALE_ORDER['velociraptor'] + 0.5     # ~2 m tall, ~2 blocks long: a bird a head taller than a Velociraptor
SCALE_ORDER['deinosuchus'] = SCALE_ORDER['suchomimus'] - 0.5   # ~12.5 blocks long but low: between the Baryonyx and the Suchomimus (as in render.py's lineup)
SCALE_ORDER['postosuchus'] = SCALE_ORDER['herrerasaurus'] + 0.5   # ~4.6 m, hips ~1.15 m up (as in render.py's order)
SCALE_ORDER['livyatan'] = SCALE_ORDER['dunkleosteus'] + 0.5      # ~16 blocks, a 3.2-block-deep trunk: after the swimmers' fish, before the sauropods
SCALE_ORDER['paraceratherium'] = SCALE_ORDER['therizinosaurus'] + 0.5   # ~4.8 m at the withers, the head 7 m up: past the duck-bills, before the giant theropods
SCALE_ORDER['kairuku'] = SCALE_ORDER['smilodon'] - 0.25   # ~1.3 blocks tall, narrow (as in render.py's order)
SCALE_ORDER['leptictidium'] = SCALE_ORDER['microceratus'] - 0.5   # ~0.8 m, most of it tail, hips at ~14 cm (as in render.py's order)
SCALE_ORDER['dodo'] = SCALE_ORDER['oviraptor'] - 0.5   # ~0.7 m tall, ~0.7 blocks from beak to tail tuft (as in render.py's order)

SCALE_ORDER['beelzebufo'] = SCALE_ORDER['compsognathus'] - 0.5   # ~1.1 blocks long, ~0.5 tall: just before the Compsognathus (as in render.py's lineup)

# 1.6.0 (as in render.py's lineup order): batch 1, then batch 2 (tools/new_species)
SCALE_ORDER['utahraptor'] = SCALE_ORDER['mutadon'] - 0.3
SCALE_ORDER['stygimoloch'] = SCALE_ORDER['pachycephalosaurus'] - 0.6
SCALE_ORDER['iguanodon'] = SCALE_ORDER['edmontosaurus'] - 0.3
SCALE_ORDER['tarbosaurus'] = SCALE_ORDER['tyrannosaurus_rex'] - 0.3
SCALE_ORDER['brontosaurus'] = SCALE_ORDER['apatosaurus'] + 0.3
SCALE_ORDER['moros'] = SCALE_ORDER['dilophosaurus'] - 0.3
SCALE_ORDER['megalosaurus'] = SCALE_ORDER['allosaurus'] + 0.3
SCALE_ORDER['abelisaurus'] = SCALE_ORDER['carnotaurus'] + 0.3
SCALE_ORDER['monolophosaurus'] = SCALE_ORDER['ceratosaurus'] - 0.3
SCALE_ORDER['becklespinax'] = SCALE_ORDER['metriacanthosaurus'] + 0.3
SCALE_ORDER['pyroraptor'] = SCALE_ORDER['velociraptor'] + 0.2
SCALE_ORDER['atrociraptor'] = SCALE_ORDER['velociraptor'] + 0.3
SCALE_ORDER['elaphrosaurus'] = SCALE_ORDER['gallimimus'] - 0.2
SCALE_ORDER['stenonychosaurus'] = SCALE_ORDER['troodon'] + 0.1
SCALE_ORDER['heterodontosaurus'] = SCALE_ORDER['hypsilophodon'] - 0.3
SCALE_ORDER['lesothosaurus'] = SCALE_ORDER['hypsilophodon'] - 0.2
SCALE_ORDER['aquilops'] = SCALE_ORDER['microceratus'] + 0.3
SCALE_ORDER['lystrosaurus'] = SCALE_ORDER['protoceratops'] - 0.3
SCALE_ORDER['pterodactylus'] = SCALE_ORDER['dimorphodon'] + 0.3
SCALE_ORDER['kentrosaurus'] = SCALE_ORDER['stegosaurus'] - 0.3
SCALE_ORDER['nasutoceratops'] = SCALE_ORDER['styracosaurus'] + 0.3
SCALE_ORDER['pachyrhinosaurus'] = SCALE_ORDER['sinoceratops'] + 0.3
SCALE_ORDER['torosaurus'] = SCALE_ORDER['triceratops'] + 0.3
SCALE_ORDER['ouranosaurus'] = SCALE_ORDER['iguanodon'] + 0.1
SCALE_ORDER['plateosaurus'] = SCALE_ORDER['mussaurus'] + 0.1
SCALE_ORDER['amargasaurus'] = SCALE_ORDER['nigersaurus'] + 0.3
SCALE_ORDER['shunosaurus'] = SCALE_ORDER['camarasaurus'] - 0.3
SCALE_ORDER['alamosaurus'] = SCALE_ORDER['dreadnoughtus'] - 0.3
SCALE_ORDER['titanosaurus'] = SCALE_ORDER['patagotitan'] + 0.5   # the heaviest build: last of all
SCALE_ORDER['nothosaurus'] = SCALE_ORDER['dunkleosteus'] - 0.3
SCALE_ORDER['plesiosaurus'] = SCALE_ORDER['dunkleosteus'] - 0.2
SCALE_ORDER['ichthyosaurus'] = SCALE_ORDER['dunkleosteus'] - 0.1
SCALE_ORDER['liopleurodon'] = SCALE_ORDER['mosasaurus'] - 0.3

if __name__ == '__main__':
    main()
