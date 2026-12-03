"""Regenerates docs/Dinosaurs-list.md (the roadmap) from the mod's source.

An animal counts as added as soon as its entity is registered in ModEntities.java: its name is crossed out, it is
ticked, the counts, progress bars and badges are recalculated, and it gets a picture card (docs/images/<id>/hero.png,
rendered with tools/docs_images/render.py). Nothing needs to be edited by hand.

usage (from the repository root):  python tools/roadmap/update_roadmap.py
"""
import os, re

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
ENTITIES = os.path.join(ROOT, 'src', 'main', 'java', 'com', 'prehistoricreborn', 'registry', 'ModEntities.java')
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
}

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
ENTITY_IDS = {'Raphusrex (DodoRex)': 'raphus_rex'}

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

if __name__ == '__main__':
    main()
