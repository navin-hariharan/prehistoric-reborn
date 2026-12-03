<div align="center">

<img src="branding/banner.png" alt="Prehistoric Reborn" width="100%">

</div>

# 📁 docs

Everything behind the project's documentation: the roadmap, the genetics lab guide and rendered pictures of every animal. The main [`README.md`](../README.md), the [`CHANGELOG.md`](../CHANGELOG.md) and the CurseForge / Modrinth page in [`marketplaces.md`](marketplaces.md) use these pictures.

| File / folder | What's in it |
|:--|:--|
| [`Dinosaurs-list.md`](Dinosaurs-list.md) | The roadmap: every planned animal, with the added ones crossed out. Generated automatically (see below) |
| [`images/lineup.png`](images/lineup.png) | All animals in the mod side by side, at their true in-game sizes (banner) |
| `images/<animal>/hero.png` | Three-quarter view (main picture) |
| `images/<animal>/card.png` | The hero picture on a fixed-size canvas, for the even picture grids in the README and the roadmap (made by `tools/roadmap/update_roadmap.py`) |
| `images/<animal>/side.png`, `front.png`, `head.png` | Side view, front view, head close-up |
| `images/<animal>/variants/` | One picture per skin / variant |
| `images/indominus_rex/camouflage.png` | The camouflage in three biomes |
| `images/indominus_rex/hunt_poses_sheet.png` | Hunting poses sheet |
| `images/velociraptor/variants.png`, `images/spinosaurus/variants.png` | All four colours side by side on one sheet |
| `images/<animal>/anim/` | Animated GIFs of the signature move and the run cycle (for the animals listed below), made by `tools/branding/animate.py` |
| [`images/lab/`](images/lab) | The genetics lab: the machines, their menus, the items and the machines mid-motion (rendered by `tools/lab_art/`; see [`GENETICS_LAB.md`](GENETICS_LAB.md)) |
| [`GENETICS_LAB.md`](GENETICS_LAB.md) | The genetics lab: the chain, every formula, genes, sexes, items and recipes |

All rendered pictures have transparent backgrounds, so they work on both light and dark GitHub themes.

## Animals and their pictures

All 52, grouped as in the main README and the creative tab.

| Animal | Folder | Skins / variants | Animation poses (drawn on demand, see below) | GIFs (`anim/`) |
|:--|:--|:--|:--|:--|
| **Lab-made hybrids** | | | | |
| Indominus rex | [`images/indominus_rex`](images/indominus_rex) | classic white, albino, black edition, jurassic camo, snow, desert, jungle, raven | idle, run, roar, bite, claw swipe, swim, stalk, sleep | roar, run |
| Scorpios rex | [`images/scorpios_rex`](images/scorpios_rex) | E750, offspring | idle, run, roar, spine strike, pounce, climb, claw swipe, sleep | run, spine strike |
| Distortus rex | [`images/distortus_rex`](images/distortus_rex) | rebirth | idle, knuckle-walk, lumbering run, roar, grab, holding prey, bite, sleep | grab, run |
| Vastatosaurus rex | [`images/vastatosaurus_rex`](images/vastatosaurus_rex) | male, female, juvenile | idle, run, roar, bite, crushing prey in its jaws, lying in wait, claw swipe, sleep | roar, run |
| Indoraptor | [`images/indoraptor`](images/indoraptor) | prototype | idle, run, low stalk, opening a door, the slow reach, playing dead, pounce, smile | roar, run |
| Mutadon | [`images/mutadon`](images/mutadon) | storm | idle, run, flying, gliding, the dive, strike from the air, stalk, sleep | - |
| Spinoraptor | [`images/spinoraptor`](images/spinoraptor) | evolution, arid, lux, marsh | idle, run, the sail display, pounce, barking to the pack, a fish in its jaws, swim, sleep | - |
| Ankylodocus | [`images/ankylodocus`](images/ankylodocus) | Wu (Jurassic World Evolution), Game (Jurassic World: The Game), Ironclad, Rust | idle, walk, the flail (wind-up, the club coming round, follow-through, to either side), half-rearing for the stomp, browsing the tree tops, cropping ferns, the herd call, lying down | - |
| Raphus rex | [`images/raphus_rex`](images/raphus_rex) | ARK (ARK: Survival Evolved), White Dodo, Slate, Nightfall | idle, the strut (head-bob), the feather display, the crushing beak, the clumsy charge, the stumble, roar, preening, the dust bath, the head-cock, feeding, swim, sleep | - |
| **Carnivores** | | | | |
| Tyrannosaurus rex | [`images/tyrannosaurus_rex`](images/tyrannosaurus_rex) | classic, bite-marked, feathered, adult male, adult female, juvenile | idle, run, roar, bite, stomp, swim, tail whip, sleep | roar, run |
| Giganotosaurus | [`images/giganotosaurus`](images/giganotosaurus) | Dominion, Patagonia, Ash, Umber | idle, run, dominance roar, slashing bite, body slam, ground-shaking stomp, stalk, sleep | - |
| Spinosaurus | [`images/spinosaurus`](images/spinosaurus) | Isla Sorna (the film), Kem Kem, Nile, Crimson | idle, run, roar, swim, lying in wait under the water, bursting out of the water, claw swipe, sleep | - |
| Baryonyx | [`images/baryonyx`](images/baryonyx) | Fallen Kingdom, Riverine, Sandbar, Umber | idle, run, calling the pack, hook-claw swipe, a fish in its jaws, swim, bite, sleep | - |
| Suchomimus | [`images/suchomimus`](images/suchomimus) | Chaos Theory (the series), Tenere, Delta, Slate | idle, run, the crocodile snap, holding a fish, claw slash, roar, swim, sleep | - |
| Allosaurus | [`images/allosaurus`](images/allosaurus) | Fallen Kingdom, Big Rock, Morrison, Fern | idle, run, the gape, hatchet bite, claw rake, roar, stalk, sleep | - |
| Carnotaurus | [`images/carnotaurus`](images/carnotaurus) | Toro, Pampas, Dusk, Marsh | idle, run, the bull charge, horn ram, roar, stalk, bite, sleep | - |
| Ceratosaurus | [`images/ceratosaurus`](images/ceratosaurus) | Fallen Kingdom, Camp Cretaceous, Riverbank, Lourinha | idle, run, the horn display, bite, roar, swim, stalk, sleep | - |
| Herrerasaurus | [`images/herrerasaurus`](images/herrerasaurus) | Telltale, Ischigualasto, Woodland, Nightstalker | idle, run, lying in wait, the pounce, the jaw grip, claw rake, roar, sleep | - |
| Dilophosaurus | [`images/dilophosaurus`](images/dilophosaurus) | wild | idle, run, frill out, frill display, spit, bite, stalk, sleep | frill and spit, run |
| Velociraptor | [`images/velociraptor`](images/velociraptor) | Slate, Fern, Dune, Ember | idle, run, barking to the pack, pounce, opening a door, bite, stalk, sleep | - |
| Compsognathus | [`images/compsognathus`](images/compsognathus) | Lost World (the film), Solnhofen, Canjuers, Russet | idle, run, peering at you, leaping at your legs, nip, calling the pack, sitting, sleep | - |
| Microraptor | [`images/microraptor`](images/microraptor) | Dominion (the film), Jehol, Barred, Rufous | idle, run, gliding on four wings, climbing a trunk, on your shoulder, peering at you, the strike, roosting | - |
| Smilodon | [`images/smilodon`](images/smilodon) | Diego (Ice Age), La Brea, Pampas, Glacier | idle, trot, lying in wait, the pounce, pinning its prey (the sabre stab), roar, paw cuff, lying down | - |
| **Omnivores** | | | | |
| Oviraptor | [`images/oviraptor`](images/oviraptor) | male, female (smaller crest) | idle, run, arms fanned, threat display, peck, grabbing an egg, brooding, sleep | run, threat display |
| Gallimimus | [`images/gallimimus`](images/gallimimus) | Nublar (the films), Nemegt, Ostrich, Gobi | idle, run, the stampede, startled, the kick, grazing, the alarm call, sleep | - |
| **Herbivores** | | | | |
| Triceratops | [`images/triceratops`](images/triceratops) | Nublar, Hell Creek, Prairie, Slate | idle, walk, the horn charge, gore, frill display, grazing, bellow, lying down | - |
| Styracosaurus | [`images/styracosaurus`](images/styracosaurus) | Nublar (the franchise look), Alberta, Badlands, Ember | idle, walk, the nasal-horn charge, gore, spiked frill display, grazing, bellow, lying down | - |
| Sinoceratops | [`images/sinoceratops`](images/sinoceratops) | Nublar (Fallen Kingdom), Wangshi, Loess, Dusk | idle, walk, the charge, the crown ram, crown display, curious sniff, the lick, lying down | - |
| Protoceratops | [`images/protoceratops`](images/protoceratops) | Flaming Cliffs, Gobi, Tugrik, Saxaul | idle, walk, the parrot-beak bite, frill display, the guard charge, digging, cropping desert plants, lying down | - |
| Microceratus | [`images/microceratus`](images/microceratus) | Jurassic World (the film), Gobi, Fern, Ember (the film's other look) | idle, scampering, peering at you, startled, the alarm call, cropping ferns, hiding in the undergrowth, sleep | - |
| Stegosaurus | [`images/stegosaurus`](images/stegosaurus) | Sorna (the films), Morrison, Fern, Dusk | idle, walk, the thagomizer swing, startled, warning display, browsing, bellow, lying down | - |
| Ankylosaurus | [`images/ankylosaurus`](images/ankylosaurus) | Nublar (the films), Rust, Scollard, Ash | idle, walk, the tail club, facing a predator, grazing, calling, struck, lying down | - |
| Pachycephalosaurus | [`images/pachycephalosaurus`](images/pachycephalosaurus) | Lost World (the film), Hell Creek, Crimson Crown, Badlands | idle, run, the ram (head down), dome strike, warning you off, browsing, bellow, sleep | - |
| Hypsilophodon | [`images/hypsilophodon`](images/hypsilophodon) | Jurassic World, Wessex, Dappled, Slate | idle, the zig-zag sprint, the lookout, peering at you, foraging, digging up roots, the alarm honk, sleep | - |
| Therizinosaurus | [`images/therizinosaurus`](images/therizinosaurus) | Dominion (the film), Nemegt, Russet, Pied | idle, walk, the warning (arms spread, claws out), the claw slash, the impale, pulling a branch down, sitting on its haunches, sleep | - |
| Parasaurolophus | [`images/parasaurolophus`](images/parasaurolophus) | Isla Sorna, Walkeri, Tubicen, Dusk | idle, walk, running on two legs, the crest call, grazing, browsing high, the rearing strike, lying down | - |
| Corythosaurus | [`images/corythosaurus`](images/corythosaurus) | Isla Sorna, Casuarius, Delta, Red Deer | idle, walk, running on two legs, the crest display, the booming call, grazing, browsing high, lying down | - |
| Edmontosaurus | [`images/edmontosaurus`](images/edmontosaurus) | Evolution, Regalis, Hell Creek, Arctic | idle, walk, running on two legs, the bellow, the comb display, grazing, browsing high, lying down | - |
| Lambeosaurus | [`images/lambeosaurus`](images/lambeosaurus) | Isla Sorna, Lambei, Magnicristatus, Estuary | idle, walk, running on two legs, standing sentinel, the crest call, grazing, the rearing strike, lying down | - |
| Brachiosaurus | [`images/brachiosaurus`](images/brachiosaurus) | Nublar (the films), Morrison, Tendaguru, Highland | idle, walk, rearing up, browsing high, grazing at the ground, the sneeze, the herd song, tail swing | - |
| Diplodocus | [`images/diplodocus`](images/diplodocus) | Titans (Walking with Dinosaurs), Morrison, Fernwood, Seismo | idle, walk, the whip crack, the tripod, sweeping the ground, raking a branch, the herd call, lying down | - |
| Apatosaurus | [`images/apatosaurus`](images/apatosaurus) | Jurassic World (the film), Morrison, Louisae, Floodplain | idle, walk, the whip crack, grazing low, browsing, rearing up, the call, lying down | - |
| Mamenchisaurus | [`images/mamenchisaurus`](images/mamenchisaurus) | Sorna (The Lost World), Sichuan, Bamboo, Monsoon | idle, walk, the tail-club swing, rearing up, grazing at the ground, browsing high, the herd call, lying down | - |
| Camarasaurus | [`images/camarasaurus`](images/camarasaurus) | Evolution (Jurassic World Evolution), Supremus, Lentus, Uplands | idle, walk, the tail sweep, rearing up for the stomp, cropping the undergrowth, browsing at mid height, the trumpeting call, lying down | - |
| Nigersaurus | [`images/nigersaurus`](images/nigersaurus) | Evolution (Jurassic World Evolution), Elrhaz, Gadoufaoua, Tenere | idle (the head carried low), walk, mowing the ground, drinking at the river, the tail swing, the head shove, the call, lying down | - |
| Dreadnoughtus | [`images/dreadnoughtus`](images/dreadnoughtus) | Dominion (Jurassic World Dominion / Evolution 2), Moss (Jurassic World Evolution), Patagonia, Ashfall | idle, walk, the tail swipe, heaving up for the stomp, stripping the ground bare, browsing, the call, lying down | - |
| **Prehistoric creatures (not dinosaurs)** | | | | |
| Pteranodon | [`images/pteranodon`](images/pteranodon) | Aviary (the films), Niobrara, Tern, Ember | standing on its folded wings, walking on all fours, take-off, flying, gliding, the dive, screech, sleep | - |
| Quetzalcoatlus | [`images/quetzalcoatlus`](images/quetzalcoatlus) | Dominion (the film), Northropi, Javelina, Lawsoni | standing tall on its folded wings, striding on all fours, stalking prey, the quad launch, the crest display, soaring, the dive at an aircraft, swallowing prey whole | - |
| Dimorphodon | [`images/dimorphodon`](images/dimorphodon) | Aviary (the film), Puffin, Lias, Canopy | standing on its folded wings, scrambling on all fours, clinging to a trunk, flying, the dive, rearing up jaws open, the snap, sleep | - |
| Mosasaurus | [`images/mosasaurus`](images/mosasaurus) | Lagoon (the film), Maastricht, Abyssal, Tiger | swimming, full speed, the breach, double-hinged bite, the gape (palate teeth), dragging prey under, ramming a boat, stranded on land | - |
| Dunkleosteus | [`images/dunkleosteus`](images/dunkleosteus) | Monsters (Walking with Monsters), Cleveland, Grouper, Barred | swimming, full speed, the guillotine bite (the skull lifts), the threat gape, the bony blades, coughing up a bolus, lying in wait, gasping on land | - |
| Dimetrodon | [`images/dimetrodon`](images/dimetrodon) | Dominion (the film), Red Beds, Bromacker, Ember | idle, the sprawling walk, running, sail display, the bite, basking in the sun, cold and sluggish, sleeping | - |

## Re-rendering the pictures

The pictures are rendered from the mod's own textures and the real animation code, so they always match the game. After changing a model, texture or animation, from the repository root:

```sh
sh tools/anim_harness/run.sh                         # runs the animation tests and writes the pose files
python tools/docs_images/render.py indominus_rex     # one animal by its id (below)
python tools/docs_images/render.py lineup            # the to-scale banner (renders every animal again)
```

The animation poses listed in the table above and the swimming poses are not kept in the repository: they're only for
checking an animation by eye. `python tools/docs_images/render.py <id> --poses` and
`python tools/docs_images/render_swim.py <id>` draw them into `build/docs_images/<id>/` (ignored by git).

The ids: `indominus_rex`, `scorpios_rex`, `distortus_rex`, `vastatosaurus_rex`, `indoraptor`, `mutadon`, `spinoraptor`, `ankylodocus`, `raphus_rex`, `tyrannosaurus_rex`, `giganotosaurus`, `spinosaurus`, `baryonyx`, `suchomimus`, `allosaurus`, `carnotaurus`, `ceratosaurus`, `herrerasaurus`, `dilophosaurus`, `velociraptor`, `compsognathus`, `microraptor`, `smilodon`, `oviraptor`, `gallimimus`, `triceratops`, `styracosaurus`, `sinoceratops`, `protoceratops`, `microceratus`, `stegosaurus`, `ankylosaurus`, `pachycephalosaurus`, `hypsilophodon`, `therizinosaurus`, `parasaurolophus`, `corythosaurus`, `edmontosaurus`, `lambeosaurus`, `brachiosaurus`, `diplodocus`, `apatosaurus`, `mamenchisaurus`, `camarasaurus`, `nigersaurus`, `dreadnoughtus`, `pteranodon`, `quetzalcoatlus`, `dimorphodon`, `mosasaurus`, `dunkleosteus`, `dimetrodon`.
To redo them all: `for a in indominus_rex scorpios_rex distortus_rex vastatosaurus_rex indoraptor mutadon spinoraptor ankylodocus raphus_rex tyrannosaurus_rex giganotosaurus spinosaurus baryonyx suchomimus allosaurus carnotaurus ceratosaurus herrerasaurus dilophosaurus velociraptor compsognathus microraptor smilodon oviraptor gallimimus triceratops styracosaurus sinoceratops protoceratops microceratus stegosaurus ankylosaurus pachycephalosaurus hypsilophodon therizinosaurus parasaurolophus corythosaurus edmontosaurus lambeosaurus brachiosaurus diplodocus apatosaurus mamenchisaurus camarasaurus nigersaurus dreadnoughtus pteranodon quetzalcoatlus dimorphodon mosasaurus dunkleosteus dimetrodon; do python tools/docs_images/render.py $a; done`.

For a new animal, add an entry (geometry module, texture resolution, variants, poses and in-game scale) at the top of `tools/docs_images/render.py`.

## Updating the roadmap

`Dinosaurs-list.md` is generated, so don't edit it by hand. An animal counts as added as soon as its entity is registered in `ModEntities.java`. Running the script then crosses it out, ticks it, recalculates the counts, progress bars and badges, and adds its picture card:

```sh
python tools/roadmap/update_roadmap.py
```

To add a new animal to the plan, or change a card's one-line highlights, edit the lists at the top of `tools/roadmap/update_roadmap.py`.

The project lives at https://github.com/navin-hariharan/prehistoric-reborn. Every picture here can also be linked from outside GitHub as
`https://raw.githubusercontent.com/navin-hariharan/prehistoric-reborn/main/docs/images/<file>`.

## Branding

The project's artwork is in [`branding/source/`](branding/source), kept exactly as made: the main logo (the ring
with the dinosaurs and PREHISTORIC REBORN), the banner and the Dilophosaurus emblem. `tools/branding/assets.py` builds
every size from it; the only change it makes is turning the plain black around the round logos transparent.

| File | Use |
|:--|:--|
| [`logo.png`](branding/logo.png) | The main logo, transparent, full size |
| [`icon.png`](branding/icon.png) (1024), `icon_512/256/128/64/32.png` | The main logo at every icon size: project icon for GitHub, CurseForge and Modrinth. The 512 px one is in the jar as `prehistoricreborn_logo.png` (launchers and the game's mod list show it); the 32 px one is the creative tab's icon |
| [`banner.png`](branding/banner.png) | The banner: the top of every .md page (README, changelog, roadmap, docs, marketplace page), the CurseForge and Modrinth descriptions, the issue forms and GitHub release notes |
| [`social_preview.png`](branding/social_preview.png) (1280×640) | The banner fitted to GitHub's link-preview size: upload it in the repository's **Settings → General → Social preview** |
| [`emblem.png`](branding/emblem.png) | The Dilophosaurus emblem, transparent: the README footer |
| [`wordmark.png`](branding/wordmark.png) | PREHISTORIC REBORN in the logo's style (cracked stone with claw marks, glowing amber-gold), transparent |
| [`title.png`](branding/title.png) | The wordmark with the fossil skull, crossed bones and the "A DINOSAUR MOD FOR MINECRAFT" plaque, transparent |

In the game:

| File (in `src/main/resources/`) | Use |
|:--|:--|
| `prehistoricreborn_logo.png` | The mod's logo in launchers and the in-game mod list |
| `assets/prehistoricreborn/textures/item/logo.png` (32×32) | The icon of the Prehistoric Reborn creative tab |
| `assets/prehistoricreborn/textures/gui/creative/frame.png` | The creative tab's title plate: the wordmark in one line of block letters with a pixel-art fossil skull |

The animated GIFs are in each animal's `anim/` folder (`docs/images/<animal>/anim/`), on a sunset backdrop in the
logo's colours. To make everything again:

```
python tools/branding/assets.py        # logo, every icon size, banner, social preview, emblem, the mod's logo in the jar
python tools/branding/wordmark.py      # wordmark and title
python tools/branding/ingame.py        # creative tab icon and title plate (after the two above)
sh tools/anim_harness/run.sh           # compiles the animation harness, then:
python tools/branding/animate.py       # the GIFs (re-runs the harness to record each move frame by frame)
```
