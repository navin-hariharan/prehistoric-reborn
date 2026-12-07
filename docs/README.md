<div align="center">

<img src="branding/banner.png" alt="Prehistoric Reborn" width="100%">

</div>

# 📁 docs

Everything behind the project's documentation: the roadmap, the genetics lab guide and rendered pictures of every animal. The main [`README.md`](../README.md), the [`CHANGELOG.md`](../CHANGELOG.md) and the CurseForge / Modrinth page in [`marketplaces.md`](marketplace/marketplaces.md) use these pictures.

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
| [`MULTILOADER.md`](MULTILOADER.md) | For developers: how one codebase builds for NeoForge, Fabric and Forge, and how to build it |

All rendered pictures have transparent backgrounds, so they work on both light and dark GitHub themes.

## Animals and their pictures

All 125, grouped as in the main README's overview.

| Animal | Folder | Skins / variants | Animation poses (drawn on demand, see below) | GIFs (`anim/`) |
|:--|:--|:--|:--|:--|
| **Lab-made hybrids (9)** | | | | |
| Indominus rex | [`images/indominus_rex`](images/indominus_rex) | classic white, albino, black edition, jurassic camo, snow, desert, jungle, raven | idle, run, roar, bite, claw swipe, swim, stalk, sleep | roar, run |
| Scorpios rex | [`images/scorpios_rex`](images/scorpios_rex) | E750, offspring | idle, run, roar, spine strike, pounce, climb, claw swipe, sleep | run, spine strike |
| Distortus rex | [`images/distortus_rex`](images/distortus_rex) | rebirth | idle, knuckle-walk, lumbering run, roar, grab, holding prey, bite, sleep | grab, run |
| Vastatosaurus rex | [`images/vastatosaurus_rex`](images/vastatosaurus_rex) | male, female, juvenile | idle, run, roar, bite, crushing prey in its jaws, lying in wait, claw swipe, sleep | roar, run |
| Indoraptor | [`images/indoraptor`](images/indoraptor) | prototype | idle, run, low stalk, opening a door, the slow reach, playing dead, pounce, smile | roar, run |
| Mutadon | [`images/mutadon`](images/mutadon) | storm | idle, run, flying, gliding, the dive, strike from the air, stalk, sleep | - |
| Spinoraptor | [`images/spinoraptor`](images/spinoraptor) | evolution, arid, lux, marsh | idle, run, the sail display, pounce, barking to the pack, a fish in its jaws, swim, sleep | - |
| Ankylodocus | [`images/ankylodocus`](images/ankylodocus) | Wu (Jurassic World Evolution), Game (Jurassic World: The Game), Ironclad, Rust | idle, walk, the flail (wind-up, the club coming round, follow-through, to either side), half-rearing for the stomp, browsing the tree tops, cropping ferns, the herd call, lying down | - |
| Raphus rex | [`images/raphus_rex`](images/raphus_rex) | ARK (ARK: Survival Evolved), White Dodo, Slate, Nightfall | idle, the strut (head-bob), the feather display, the crushing beak, the clumsy charge, the stumble, roar, preening, the dust bath, the head-cock, feeding, swim, sleep | - |
| **Carnivores (35)** | | | | |
| Tyrannosaurus rex | [`images/tyrannosaurus_rex`](images/tyrannosaurus_rex) | classic, bite-marked, feathered, adult male, adult female, juvenile | idle, run, roar, bite, stomp, swim, tail whip, sleep | roar, run |
| Tarbosaurus | [`images/tarbosaurus`](images/tarbosaurus) | Nemegt, Speckles (the film), Gobi (feathered), Crimson (male), Dune (female), juvenile | idle, run, roar, the locking bite, shaking what it holds, stomp, swim, sleep | - |
| Moros | [`images/moros`](images/moros) | Dominion (the film), Evolution (the game), Feathered, Harbinger (male), Mussentuchit (female), juvenile | idle, run, the sprint burst, hit-and-run: the slash, calling the pack, stalk, swim, sleep | - |
| Giganotosaurus | [`images/giganotosaurus`](images/giganotosaurus) | Dominion, Patagonia, Ash, Umber | idle, run, dominance roar, slashing bite, body slam, ground-shaking stomp, stalk, sleep | - |
| Carcharodontosaurus | [`images/carcharodontosaurus`](images/carcharodontosaurus) | Kem Kem, Sirocco, Tethys, Bloodrage | idle, run, the challenge roar, the shredding bite, the tail sweep, the killing frenzy, charging in its frenzy, following the blood trail, the war cry, sleep | - |
| Spinosaurus | [`images/spinosaurus`](images/spinosaurus) | Isla Sorna (the film), Kem Kem, Nile, Crimson | idle, run, roar, swim, lying in wait under the water, bursting out of the water, claw swipe, sleep | - |
| Baryonyx | [`images/baryonyx`](images/baryonyx) | Fallen Kingdom, Riverine, Sandbar, Umber | idle, run, calling the pack, hook-claw swipe, a fish in its jaws, swim, bite, sleep | - |
| Suchomimus | [`images/suchomimus`](images/suchomimus) | Chaos Theory (the series), Tenere, Delta, Slate | idle, run, the crocodile snap, holding a fish, claw slash, roar, swim, sleep | - |
| Megalosaurus | [`images/megalosaurus`](images/megalosaurus) | Stonesfield, Crystal Palace (the 1854 statue), Buckland, Bathonian, Wessex | idle, run, lying in wait at the water's edge, the lunge from the bank, raking claws, the scavenger, roar, sleep | - |
| Allosaurus | [`images/allosaurus`](images/allosaurus) | Fallen Kingdom, Big Rock, Morrison, Fern | idle, run, the gape, hatchet bite, claw rake, roar, stalk, sleep | - |
| Metriacanthosaurus | [`images/metriacanthosaurus`](images/metriacanthosaurus) | Woodland, Vivid, Coastal, Taiga | idle, run, the ridge display, head-shoving contest, stalk, the leap from cover, bite, roar, rest, sleep | - |
| Becklespinax | [`images/becklespinax`](images/becklespinax) | Wealden, Altispinax (the old books), Sunback, Battle, Weald Clay | idle, run, the sail display, the sail duel, the duel: the shove, basking in the sun, bite, roar, sleep | - |
| Monolophosaurus | [`images/monolophosaurus`](images/monolophosaurus) | Evolution (the game), Tigerstripe, Shishugou, Junggar, Lakeshore | idle, run, the crest display, the crest call, snapping a fish out of the lake, bite, stalk, sleep | - |
| Carnotaurus | [`images/carnotaurus`](images/carnotaurus) | Toro, Pampas, Dusk, Marsh | idle, run, the bull charge, horn ram, roar, stalk, bite, sleep | - |
| Abelisaurus | [`images/abelisaurus`](images/abelisaurus) | Comahue, Evolution (the games' abelisaurids), Anacleto, Ember, Pampas | idle, run, the head-slam, the bite that follows, roar, stomp, stalk, sleep | - |
| Ceratosaurus | [`images/ceratosaurus`](images/ceratosaurus) | Fallen Kingdom, Camp Cretaceous, Riverbank, Lourinha | idle, run, the horn display, bite, roar, swim, stalk, sleep | - |
| Elaphrosaurus | [`images/elaphrosaurus`](images/elaphrosaurus) | Tendaguru, Cheetah, Dune, Plumed | idle, the sprint, peering at you, startled, snatching food, foraging, the call, sleep | - |
| Majungasaurus | [`images/majungasaurus`](images/majungasaurus) | Evolution, Maevarano, Tsingy, Mahajanga | idle, run, the horn display, bite and hold, lying in wait, bite, roar, sleep | - |
| Rugops | [`images/rugops`](images/rugops) | Echkar, Vulture, Sahara, Tegama | idle, run, the face display, sniffing the wind, the kill thief: the dash, running off with the meat, sizing up a strong quarry, the head-butting contest, bite, feeding, sleep | - |
| Herrerasaurus | [`images/herrerasaurus`](images/herrerasaurus) | Telltale, Ischigualasto, Woodland, Nightstalker | idle, run, lying in wait, the pounce, the jaw grip, claw rake, roar, sleep | - |
| Dilophosaurus | [`images/dilophosaurus`](images/dilophosaurus) | wild | idle, run, frill out, frill display, spit, bite, stalk, sleep | frill and spit, run |
| Proceratosaurus | [`images/proceratosaurus`](images/proceratosaurus) | Cotswold, Oolite, Fernbrake, Firecrest | idle, run, the crest display, the leap, the scissor bite, courting, roar, sleep | - |
| Guanlong | [`images/guanlong`](images/guanlong) | Wucaiwan, Shishugou, Crowned Dragon, Steppe | idle, run, the crest display, a rival duel, the leap, clutching, calling the family, a cracked crest, a hatchling, sleep | - |
| Coelurus | [`images/coelurus`](images/coelurus) | Dino Rivals (Jurassic World), Morrison, Conifer, Como Bluff | idle, the sprint, the zig-zag escape, the running snatch, scratching for insects, carrying prey, threat, sleep | - |
| Alvarezsaurus | [`images/alvarezsaurus`](images/alvarezsaurus) | Barn Owl (Prehistoric Planet), Neuquén, Nightjar, Ochre | idle, bolting, the one-claw dig, eating what it dug up, carrying a silverfish, listening in the dark, cornered, sleep | - |
| Velociraptor | [`images/velociraptor`](images/velociraptor) | Slate, Fern, Dune, Ember | idle, run, barking to the pack, pounce, opening a door, bite, stalk, sleep | - |
| Atrociraptor | [`images/atrociraptor`](images/atrociraptor) | Ghost (Jurassic World Dominion), Panthera (Jurassic World Dominion), Red (Jurassic World Dominion), Tiger (Jurassic World Dominion), Horseshoe Canyon | idle, run, the rooftop leap, lying in wait, barking to the pack, opening a door, bite, sleep | - |
| Pyroraptor | [`images/pyroraptor`](images/pyroraptor) | Dominion (the film), Provence, Frostfire (winter plumage), Cormorant, Olympus | idle, run, the feather display, the pounce, swimming, barking to the pack, talon kick, sleep | - |
| Achillobator | [`images/achillobator`](images/achillobator) | rebirth, gobi, eagle, goshawk | idle, run, the feather display, heavy pounce, talon kick, dominance fight, barking to the pack, sleep | - |
| Utahraptor | [`images/utahraptor`](images/utahraptor) | Cedar, Moab, Prikosis, Ostrom, Snowfield | idle, run, the crest display, the pounce, pinning its prey, talon kick, sleep | the saddle |
| Compsognathus | [`images/compsognathus`](images/compsognathus) | Lost World (the film), Solnhofen, Canjuers, Russet | idle, run, peering at you, leaping at your legs, nip, calling the pack, sitting, sleep | - |
| Segisaurus | [`images/segisaurus`](images/segisaurus) | Navajo, Tsegi Canyon, Game Gear (The Lost World), Ghost Dune | idle, the sprint, the leap at small prey, the sand bath, digging up a find, bringing the find, panting in the heat, sleep | - |
| Microraptor | [`images/microraptor`](images/microraptor) | Dominion (the film), Jehol, Barred, Rufous | idle, run, gliding on four wings, climbing a trunk, on your shoulder, peering at you, the strike, roosting | - |
| Troodon | [`images/troodon`](images/troodon) | Evolution (Jurassic World), Dinosaur Park, Prince Creek, Dusk | idle (the wings folded), the night stalk, the leap, the venomous bite, backing off while the venom works, the mantling threat, brooding the clutch, the sprint, sleep | - |
| Stenonychosaurus | [`images/stenonychosaurus`](images/stenonychosaurus) | Dinosaur Park, Horned Owl, Badlands, Raven, Dinosauroid (Russell & Seguin, 1982) | idle (the wings folded), the night stalk, the leap, the mantling threat, peering at you, brooding the clutch, the sprint, sleep | - |
| **Omnivores (3)** | | | | |
| Oviraptor | [`images/oviraptor`](images/oviraptor) | male, female (smaller crest) | idle, run, arms fanned, threat display, peck, grabbing an egg, brooding, sleep | run, threat display |
| Gallimimus | [`images/gallimimus`](images/gallimimus) | Nublar (the films), Nemegt, Ostrich, Gobi | idle, run, the stampede, startled, the kick, grazing, the alarm call, sleep | - |
| Ornithomimus | [`images/ornithomimus`](images/ornithomimus) | Alberta, Pied, Dusk, Badlands | idle, the wing display, the sprint, the swerving escape, the cornered kick, pecking up prey, foraging, sleep | - |
| **Herbivores (45)** | | | | |
| Triceratops | [`images/triceratops`](images/triceratops) | Nublar, Hell Creek, Prairie, Slate | idle, walk, the horn charge, gore, frill display, grazing, bellow, lying down | - |
| Torosaurus | [`images/torosaurus`](images/torosaurus) | Evolution (the park game), Lance, Javelina, Elder (an old Triceratops?), Bison | idle, walk, the horn charge, the great frill display, flashing the frill, gore, grazing, lying down | - |
| Styracosaurus | [`images/styracosaurus`](images/styracosaurus) | Nublar (the franchise look), Alberta, Badlands, Ember | idle, walk, the nasal-horn charge, gore, spiked frill display, grazing, bellow, lying down | - |
| Nasutoceratops | [`images/nasutoceratops`](images/nasutoceratops) | Dominion (the film), Evolution (the park game), Kaiparowits, Longhorn, Grand Staircase | idle, walk, the horn charge, the longhorn hook, the keen nose, frill display, grazing, the alarm snort, lying down | - |
| Pachyrhinosaurus | [`images/pachyrhinosaurus`](images/pachyrhinosaurus) | Patchi (the film), Ice Worlds (the series), Evolution (the park game), Pipestone Creek, Prince Creek | idle, walk, the boss ram, boss to boss, frill display, scraping the snow away, grazing, bellow, lying down | - |
| Sinoceratops | [`images/sinoceratops`](images/sinoceratops) | Nublar (Fallen Kingdom), Wangshi, Loess, Dusk | idle, walk, the charge, the crown ram, crown display, curious sniff, the lick, lying down | - |
| Chasmosaurus | [`images/chasmosaurus`](images/chasmosaurus) | Evolution (Jurassic World Evolution), Belli, Russelli, Red Deer | idle, walk, the frill display (tilted broadside, waved, flashed), the bluff charge and pulling up short, locking horns, courting, the beak bite, long brow horns, grazing, lying down | - |
| Protoceratops | [`images/protoceratops`](images/protoceratops) | Flaming Cliffs, Gobi, Tugrik, Saxaul | idle, walk, the parrot-beak bite, frill display, the guard charge, digging, cropping desert plants, lying down | - |
| Microceratus | [`images/microceratus`](images/microceratus) | Jurassic World (the film), Gobi, Fern, Ember (the film's other look) | idle, scampering, peering at you, startled, the alarm call, cropping ferns, hiding in the undergrowth, sleep | - |
| Aquilops | [`images/aquilops`](images/aquilops) | Evolution (the park game), Cloverly, Raven, Fern, Sagebrush | idle, walk, the beak nip, frill display, digging in, cropping low plants, the squawk, lying down | - |
| Stegosaurus | [`images/stegosaurus`](images/stegosaurus) | Sorna (the films), Morrison, Fern, Dusk | idle, walk, the thagomizer swing, startled, warning display, browsing, bellow, lying down | - |
| Kentrosaurus | [`images/kentrosaurus`](images/kentrosaurus) | Evolution (the park game), ARK (the survival game), Tendaguru, Savanna, Ember | idle, walk, the tail lash, the warning display, startled, browsing, bellow, lying down | - |
| Ankylosaurus | [`images/ankylosaurus`](images/ankylosaurus) | Nublar (the films), Rust, Scollard, Ash | idle, walk, the tail club, facing a predator, grazing, calling, struck, lying down | - |
| Vectipelta | [`images/vectipelta`](images/vectipelta) | Wessex, Chilton Chine, Fernbrake, Ashbed | idle, walk, the defensive crouch, the flank swing, the spiked tail swipe, facing a predator, browsing, calling, flipped, lying down, a hatchling | - |
| Pachycephalosaurus | [`images/pachycephalosaurus`](images/pachycephalosaurus) | Lost World (the film), Hell Creek, Crimson Crown, Badlands | idle, run, the ram (head down), dome strike, warning you off, browsing, bellow, sleep | - |
| Stygimoloch | [`images/stygimoloch`](images/stygimoloch) | Fallen Kingdom (the film), Styx, Dracorex, Prairie | idle, run, the bowling charge, the spiked ram, the crown display, warning you off, browsing, bellow, sleep, ramming its way out | - |
| Hypsilophodon | [`images/hypsilophodon`](images/hypsilophodon) | Jurassic World, Wessex, Dappled, Slate | idle, the zig-zag sprint, the lookout, peering at you, foraging, digging up roots, the alarm honk, sleep | - |
| Othnielia | [`images/othnielia`](images/othnielia) | Time of the Titans (Walking with Dinosaurs), Fern Savanna, Gallery Forest, Garden Park | idle, the dash, the zig-zag escape, the sentinel standing tall, stretching up to look, peering at you, gleaning, the alarm, sleep | - |
| Leaellynasaura | [`images/leaellynasaura`](images/leaellynasaura) | Ice Forest (Walking with Dinosaurs), Dinosaur Cove, Polar Night, Hibernal | idle, run, the sentry, the dodge, pawing the snow aside, grazing, resting with the tail wrapped round, asleep in its tail, the call | - |
| Heterodontosaurus | [`images/heterodontosaurus`](images/heterodontosaurus) | Elliot, Karoo, Plumed (the documentaries' look), Scaly (the old museum look) | idle, the zig-zag sprint, the tusk display, the tusk bite, peering at you, foraging, digging a burrow, sleep | - |
| Lesothosaurus | [`images/lesothosaurus`](images/lesothosaurus) | Lesotho, Maloti, Drought, Fabrosaurus (the old name) | idle, the sprint, the sentinel, peering at you, grazing, digging up roots, the alarm call, sleep | - |
| Therizinosaurus | [`images/therizinosaurus`](images/therizinosaurus) | Dominion (the film), Nemegt, Russet, Pied | idle, walk, the warning (arms spread, claws out), the claw slash, the impale, pulling a branch down, sitting on its haunches, sleep | - |
| Chilesaurus | [`images/chilesaurus`](images/chilesaurus) | Toqui, Aysen, Ashfall, Bluff | idle, run, the bluff, the hiss, the cornered swipe, the herd bolts, cropping ferns, chewing, sleep | - |
| Mussaurus | [`images/mussaurus`](images/mussaurus) | Laguna Colorada, Striped (the Mattel Jurassic World figure), Ashbed, Steppe | idle, walking and running on two legs, the hatchling on all fours (standing, walking, trotting, cropping, asleep), growing onto two legs, the juvenile, the rearing display, the thumb-claw swipe, the tail swipe, rearing up to browse, cropping, sleep | - |
| Plateosaurus | [`images/plateosaurus`](images/plateosaurus) | New Blood (Walking with Dinosaurs), Trossingen, Frick, Keuper, Engelhardt (the classic restoration) | idle, walking on two legs, running, a chick on all fours, rearing up to browse, the thumb-claw swipe, the rearing display, cropping plants on the ground, the alarm call, sleep | - |
| Parasaurolophus | [`images/parasaurolophus`](images/parasaurolophus) | Isla Sorna, Walkeri, Tubicen, Dusk | idle, walk, running on two legs, the crest call, grazing, browsing high, the rearing strike, lying down | - |
| Corythosaurus | [`images/corythosaurus`](images/corythosaurus) | Isla Sorna, Casuarius, Delta, Red Deer | idle, walk, running on two legs, the crest display, the booming call, grazing, browsing high, lying down | - |
| Edmontosaurus | [`images/edmontosaurus`](images/edmontosaurus) | Evolution, Regalis, Hell Creek, Arctic | idle, walk, running on two legs, the bellow, the comb display, grazing, browsing high, lying down | - |
| Iguanodon | [`images/iguanodon`](images/iguanodon) | Evolution, Bernissart, Wealden, Crystal Palace, Isle of Wight | idle, walk on all fours, running on two legs, the thumb-spike stab, the bellow, grazing, browsing high, lying down | - |
| Ouranosaurus | [`images/ouranosaurus`](images/ouranosaurus) | Camp Cretaceous (the series), Gadoufaoua, Elrhaz, Tenere, Rebirth (the film) | idle, walk on all fours, running on two legs, the sail display, standing sentinel, the thumb-spike stab, grazing, browsing high, lying down | - |
| Lambeosaurus | [`images/lambeosaurus`](images/lambeosaurus) | Isla Sorna, Lambei, Magnicristatus, Estuary | idle, walk, running on two legs, standing sentinel, the crest call, grazing, the rearing strike, lying down | - |
| Maiasaura | [`images/maiasaura`](images/maiasaura) | Evolution (Jurassic World Evolution), Egg Mountain, Two Medicine, Teton | idle, walk, running on two legs, feeding a nestling, standing guard over the colony, the alarm call, grazing, the rearing strike, tending the nest, a nestling, lying down | - |
| Brachiosaurus | [`images/brachiosaurus`](images/brachiosaurus) | Nublar (the films), Morrison, Tendaguru, Highland | idle, walk, rearing up, browsing high, grazing at the ground, the sneeze, the herd song, tail swing | - |
| Diplodocus | [`images/diplodocus`](images/diplodocus) | Titans (Walking with Dinosaurs), Morrison, Fernwood, Seismo | idle, walk, the whip crack, the tripod, sweeping the ground, raking a branch, the herd call, lying down | - |
| Apatosaurus | [`images/apatosaurus`](images/apatosaurus) | Jurassic World (the film), Morrison, Louisae, Floodplain | idle, walk, the whip crack, grazing low, browsing, rearing up, the call, lying down | - |
| Brontosaurus | [`images/brontosaurus`](images/brontosaurus) | Evolution, Excelsus, Thunderhead, Parvus, Peabody | idle, walk, grazing, browsing high, rearing for the thunder stomp, the neck slam, the whip crack, the call, lying down | - |
| Amargasaurus | [`images/amargasaurus`](images/amargasaurus) | Evolution (the park game), La Amarga, Spinebacker, Neuquen, Alive (the mobile park game) | idle, walk, the spine rattle, the spine thrust, the whip crack, the tripod: reared up on its tail, grazing low, the call, lying down | - |
| Mamenchisaurus | [`images/mamenchisaurus`](images/mamenchisaurus) | Sorna (The Lost World), Sichuan, Bamboo, Monsoon | idle, walk, the tail-club swing, rearing up, grazing at the ground, browsing high, the herd call, lying down | - |
| Camarasaurus | [`images/camarasaurus`](images/camarasaurus) | Evolution (Jurassic World Evolution), Supremus, Lentus, Uplands | idle, walk, the tail sweep, rearing up for the stomp, cropping the undergrowth, browsing at mid height, the trumpeting call, lying down | - |
| Shunosaurus | [`images/shunosaurus`](images/shunosaurus) | Evolution (the park game), Dashanpu, Bamboo, Zigong (the lantern festival) | idle, walk, the spiked club swing, swinging to the other side, rearing up for the stomp, cropping the undergrowth, browsing, the call, lying down | - |
| Nigersaurus | [`images/nigersaurus`](images/nigersaurus) | Evolution (Jurassic World Evolution), Elrhaz, Gadoufaoua, Tenere | idle (the head carried low), walk, mowing the ground, drinking at the river, the tail swing, the head shove, the call, lying down | - |
| Dreadnoughtus | [`images/dreadnoughtus`](images/dreadnoughtus) | Dominion (Jurassic World Dominion / Evolution 2), Moss (Jurassic World Evolution), Patagonia, Ashfall | idle, walk, the tail swipe, heaving up for the stomp, stripping the ground bare, browsing, the call, lying down | - |
| Patagotitan | [`images/patagotitan`](images/patagotitan) | Maximo, Barcino, Araucaria, Flecha | idle, walk, the infrasound call, the tail swipe, heaving up for the titanic stomp, grazing, browsing, the herd call, lying down | - |
| Alamosaurus | [`images/alamosaurus`](images/alamosaurus) | Evolution (the park game), Ojo Alamo, Javelina, North Horn, Badlands (Prehistoric Planet) | idle, walk, the infrasound call, the tail swipe, heaving up for the stomp, grazing, browsing, the bellow, lying down | - |
| Titanosaurus | [`images/titanosaurus`](images/titanosaurus) | ARK Titan (the game), Lameta, Deccan, Narmada, Monsoon | idle, walk, the infrasound call, the tail swipe, heaving up for the stomp, grazing, browsing, the herd call, lying down | - |
| **Prehistoric birds (3)** | | | | |
| Titanis | [`images/titanis`](images/titanis) | Seriema, Flecked, Sabre Tooth (Walking with Beasts), Display morph | idle (the wings folded), the sprint, the hatchet strike, circling between flurries, slamming its prey, the talon kick, lying in wait in the long grass, the display, the whistling call, a dust bath, sleep, a chick | - |
| Dodo | [`images/dodo`](images/dodo) | Savery (the classic blue-grey), Mauritius (brown-grey), Reunion (the white dodo), Ice Age | idle, the waddle, the scurry, the wing-flap display, the clumsy stumble, peering at you, pecking about, the melon squabble, sleep (bill tucked in) | - |
| Kairuku | [`images/kairuku`](images/kairuku) | Otago, Sooty, Fledgling, Waewaeroa | idle, the waddle, tobogganing, swimming at the surface, flying under water, diving, porpoising, the ecstatic display, preening, mutual preening, the huddle, brooding, the peck, resting, asleep, dead, a chick | - |
| **Flying reptiles (pterosaurs) (9)** | | | | |
| Pteranodon | [`images/pteranodon`](images/pteranodon) | Aviary (the films), Niobrara, Tern, Ember | standing on its folded wings, walking on all fours, take-off, flying, gliding, the dive, screech, sleep | - |
| Quetzalcoatlus | [`images/quetzalcoatlus`](images/quetzalcoatlus) | Dominion (the film), Northropi, Javelina, Lawsoni | standing tall on its folded wings, striding on all fours, stalking prey, the quad launch, the crest display, soaring, the dive at an aircraft, swallowing prey whole | - |
| Dimorphodon | [`images/dimorphodon`](images/dimorphodon) | Aviary (the film), Puffin, Lias, Canopy | standing on its folded wings, scrambling on all fours, clinging to a trunk, flying, the dive, rearing up jaws open, the snap, sleep | - |
| Pterodactylus | [`images/pterodactylus`](images/pterodactylus) | Solnhofen, Crested (breeding display), Gull, Tern, Flapling (a chick) | standing on its folded wings, walking on all fours, on your shoulder, flying, gliding, the fishing dive, bringing you a fish, sleep | - |
| Zhenyuanopterus | [`images/zhenyuanopterus`](images/zhenyuanopterus) | Jehol, Kingfisher, Heron, Ashfall | standing on its folded wings, wading and watching the water, the sideways sweep, the jaws snapping shut, sitting on the water, fishing from the water, the quad launch off the water, gliding, carrying a fish, sleep | - |
| Moganopterus | [`images/moganopterus`](images/moganopterus) | Yixian, Heron, Gannet, Ashfall | standing on its folded wings, walking on all fours, the fishing stance in the shallows, the strike, a fish in the needle teeth, skim-fishing, soaring, the quad launch, the gape, sleep | - |
| Tropeognathus | [`images/tropeognathus`](images/tropeognathus) | Giant of the Skies (Walking with Dinosaurs), Gannet, Sooty, Santana | standing on its folded wings, walking on all fours, the quad launch, soaring over the sea, skim-fishing, a catch, the lek display, the crest duel, preening, sleep | - |
| Ludodactylus | [`images/ludodactylus`](images/ludodactylus) | Crato, Sibbick, Toy, Araripe | standing on its folded wings, walking on all fours, the quad launch, soaring, the fishing dive, the crest display, coughing up a leaf, carrying prey in its jaws | - |
| Cearadactylus | [`images/cearadactylus`](images/cearadactylus) | Aviary (the park look), Santana, Heron, Tropicbird | standing on its folded wings, walking on all fours, the quad launch, gliding, skimming the water jaws open, the snap on a fish, carrying prey in its jaws, guarding the nest, the colony call, sleep | - |
| **Sea creatures (7)** | | | | |
| Mosasaurus | [`images/mosasaurus`](images/mosasaurus) | Lagoon (the film), Maastricht, Abyssal, Tiger | swimming, full speed, the breach, double-hinged bite, the gape (palate teeth), dragging prey under, ramming a boat, stranded on land | - |
| Liopleurodon | [`images/liopleurodon`](images/liopleurodon) | Sea Monsters (Walking with Dinosaurs), Oxford Clay, Orca, Leopard, Silt | swimming, full speed, turning on the spot, the charge from the deep, the strike from below, twist-feeding: the drag under, the beach lunge, the leap, the bite, the gape: the rosette of fangs, the blow at the surface, stranded on land | - |
| Plesiosaurus | [`images/plesiosaurus`](images/plesiosaurus) | Lyme Regis, Nessie (the Loch Ness legend), Blue Lias, Dappled | flying under water, full speed, turning on the spot, climbing, the neck strike, breathing at the surface, resting at the surface, stranded on land | - |
| Ichthyosaurus | [`images/ichthyosaurus`](images/ichthyosaurus) | Jet (the fossil skin), Dolphin, Spotted, Blue Lias, Sunset | swimming: the tuna stroke, full speed, the leap, turning, diving deep, the snap, at the surface, stranded on land | - |
| Nothosaurus | [`images/nothosaurus`](images/nothosaurus) | Sea Monsters (Walking with Dinosaurs), Muschelkalk, Harbour Seal, Tethys, Juvenile | idle, the sprawling walk, the galumph, swimming, floating with the neck up, hauled out to bask, the bark, bringing you a fish, the needle-fang grip, the hiss, sleeping, a youngster | - |
| Dunkleosteus | [`images/dunkleosteus`](images/dunkleosteus) | Monsters (Walking with Monsters), Cleveland, Grouper, Barred | swimming, full speed, the guillotine bite (the skull lifts), the threat gape, the bony blades, coughing up a bolus, lying in wait, gasping on land | - |
| Livyatan | [`images/livyatan`](images/livyatan) | Pisco, Melville (the white whale), Beaumaris, Bahia | swimming (the tail beats up and down), full speed, the blow at the surface, the charge from below, dragging prey under, the head-butt ram, lobtailing, breaching, the gape (the biggest teeth of any animal), stranded on land, a calf | - |
| **Mammals (9)** | | | | |
| Smilodon | [`images/smilodon`](images/smilodon) | Diego (Ice Age), La Brea, Pampas, Glacier | idle, trot, lying in wait, the pounce, pinning its prey (the sabre stab), roar, paw cuff, lying down | - |
| Hyaenodon | [`images/hyaenodon`](images/hyaenodon) | Land of Giants (Walking with Beasts), White River, Brindle, Tundra | idle, trot, the chase, the stalk, the bone-crushing bite, the lunge, the whoop, snarling at a rival over the kill, mobbing another hunter off its kill, cringing to a higher-ranked packmate, feeding, tearing at a carcass, lying down, a pup | - |
| Woolly Mammoth | [`images/mammoth`](images/mammoth) | Woolly, Manny (Ice Age), Ginger, Steppe | idle, walk, trumpeting, sniffing, the trunk touch, carrying an item, the spray, sweeping snow, the tusk swing, the threat display, the charge, grazing with the trunk tip, swimming, a cow's tusks, lying down, a calf | - |
| Elasmotherium | [`images/elasmotherium`](images/elasmotherium) | Woolly, Grey Steppe, Ginger, Frosted | idle, walk, the gallop, squaring up (pawing, the snort), the horn charge, the gore, sweeping snow aside, the horn duel, a bull's and a cow's horn, grazing, lying down | - |
| Paraceratherium | [`images/paraceratherium`](images/paraceratherium) | Land of Giants (Walking with Beasts), Gobi, Bugti, Charcoal | idle, walk, the long neck down to the ground and up to the tree tops, browsing with the prehensile lip, the ears fanning in the heat, necking (the neck swing), the rearing stomp, the hind kick, the dust bath, a mother over her calf, lying down | - |
| Arsinoitherium | [`images/arsinoitherium`](images/arsinoitherium) | Fayum, Mangrove, Saddle, Red Clay | idle, walk, presenting the horns, the horn toss, the short rush, the horn butt and the shove, clashing horns, the territorial bellow, the foot-drum alarm, wading, wallowing, shaking off the water, a female's horns, browsing, lying down | - |
| Deinotherium | [`images/deinotherium`](images/deinotherium) | Savanna, Red Dust, Mud-caked, Pale | idle, walk, the ear-spread warning, the head-shake, trumpeting, the tusk strike, the charge, feeding with the trunk (ground and high), stripping bark, pulling down a branch, the mud bath, musth, drinking with the trunk, lying down | - |
| Megatherium | [`images/megatherium`](images/megatherium) | Pampas (Walking with Beasts), Sid (Ice Age), Bradypus, Tawny | idle, the knuckle walk, reared up on the tripod (the display, the bellow), the claw swipe, the two-handed stab, rearing up to browse, hooking a branch down, a swipe from all fours, browsing low, lying down, asleep | - |
| Leptictidium | [`images/leptictidium`](images/leptictidium) | New Dawn (Walking with Beasts), Messel, Checkered, Agouti | idle, pottering on all fours, the hop, bounding flat out, the freeze (reared up), drumming its feet, pointing out a hidden danger, snuffling in the leaf litter, the hop onto a bug, a pup, sleep | - |
| **Other reptiles and an amphibian (5)** | | | | |
| Dimetrodon | [`images/dimetrodon`](images/dimetrodon) | Dominion (the film), Red Beds, Bromacker, Ember | idle, the sprawling walk, running, sail display, the bite, basking in the sun, cold and sluggish, sleeping | - |
| Lystrosaurus | [`images/lystrosaurus`](images/lystrosaurus) | Dominion (the film), Survivor (ARK), Karoo, Great Dying, Triassic herds (Walking with Monsters) | idle, the waddle, digging its den, asleep in its den, the tusk gape, the clinging bite, grazing, being groomed, lying down | - |
| Deinosuchus | [`images/deinosuchus`](images/deinosuchus) | Olive, Dark Swamp, Muddy Brown, Estuarine | idle, the high walk, the belly crawl, swimming, lying in wait (only the eyes out), basking agape, the hiss, the jaw hold, the death roll, the bellow, carrying a hatchling, the bite, the tail swipe, sleeping, a hatchling | - |
| Postosuchus | [`images/postosuchus`](images/postosuchus) | New Blood (Walking with Dinosaurs), Chinle, Shadow, Savage Strike (Jurassic World) | idle, the pillar-erect walk, running, rearing up in the threat display, the dominance shove reared up, the roar reared up, lying in wait in cover, the ambush burst, bite, grab and shake, scent-marking its territory, panting in the drought heat, the territorial roar, lying down, a hatchling | - |
| Beelzebufo | [`images/beelzebufo`](images/beelzebufo) | Ceratophrys (horned frog), Dark Olive, Pac-Man, Muddy | idle, the crawl, the hop, buried in the mud, the toe lure, striking from the mud, the tongue, the gulp, the leap strike, puffed up, the threat scream, the call, the frog kick, resting, a tadpole, a froglet | the frog kick |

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

The ids: `indominus_rex`, `scorpios_rex`, `distortus_rex`, `vastatosaurus_rex`, `indoraptor`, `mutadon`, `spinoraptor`, `ankylodocus`, `raphus_rex`, `tyrannosaurus_rex`, `tarbosaurus`, `moros`, `giganotosaurus`, `carcharodontosaurus`, `spinosaurus`, `baryonyx`, `suchomimus`, `megalosaurus`, `allosaurus`, `metriacanthosaurus`, `becklespinax`, `monolophosaurus`, `carnotaurus`, `abelisaurus`, `ceratosaurus`, `elaphrosaurus`, `majungasaurus`, `rugops`, `herrerasaurus`, `dilophosaurus`, `proceratosaurus`, `guanlong`, `coelurus`, `alvarezsaurus`, `velociraptor`, `atrociraptor`, `pyroraptor`, `achillobator`, `utahraptor`, `compsognathus`, `segisaurus`, `microraptor`, `troodon`, `stenonychosaurus`, `oviraptor`, `gallimimus`, `ornithomimus`, `triceratops`, `torosaurus`, `styracosaurus`, `nasutoceratops`, `pachyrhinosaurus`, `sinoceratops`, `chasmosaurus`, `protoceratops`, `microceratus`, `aquilops`, `stegosaurus`, `kentrosaurus`, `ankylosaurus`, `vectipelta`, `pachycephalosaurus`, `stygimoloch`, `hypsilophodon`, `othnielia`, `leaellynasaura`, `heterodontosaurus`, `lesothosaurus`, `therizinosaurus`, `chilesaurus`, `mussaurus`, `plateosaurus`, `parasaurolophus`, `corythosaurus`, `edmontosaurus`, `iguanodon`, `ouranosaurus`, `lambeosaurus`, `maiasaura`, `brachiosaurus`, `diplodocus`, `apatosaurus`, `brontosaurus`, `amargasaurus`, `mamenchisaurus`, `camarasaurus`, `shunosaurus`, `nigersaurus`, `dreadnoughtus`, `patagotitan`, `alamosaurus`, `titanosaurus`, `titanis`, `dodo`, `kairuku`, `pteranodon`, `quetzalcoatlus`, `dimorphodon`, `pterodactylus`, `zhenyuanopterus`, `moganopterus`, `tropeognathus`, `ludodactylus`, `cearadactylus`, `mosasaurus`, `liopleurodon`, `plesiosaurus`, `ichthyosaurus`, `nothosaurus`, `dunkleosteus`, `livyatan`, `smilodon`, `hyaenodon`, `mammoth`, `elasmotherium`, `paraceratherium`, `arsinoitherium`, `deinotherium`, `megatherium`, `leptictidium`, `dimetrodon`, `lystrosaurus`, `deinosuchus`, `postosuchus`, `beelzebufo`.
To redo them all: `for a in indominus_rex scorpios_rex distortus_rex vastatosaurus_rex indoraptor mutadon spinoraptor ankylodocus raphus_rex tyrannosaurus_rex tarbosaurus moros giganotosaurus carcharodontosaurus spinosaurus baryonyx suchomimus megalosaurus allosaurus metriacanthosaurus becklespinax monolophosaurus carnotaurus abelisaurus ceratosaurus elaphrosaurus majungasaurus rugops herrerasaurus dilophosaurus proceratosaurus guanlong coelurus alvarezsaurus velociraptor atrociraptor pyroraptor achillobator utahraptor compsognathus segisaurus microraptor troodon stenonychosaurus oviraptor gallimimus ornithomimus triceratops torosaurus styracosaurus nasutoceratops pachyrhinosaurus sinoceratops chasmosaurus protoceratops microceratus aquilops stegosaurus kentrosaurus ankylosaurus vectipelta pachycephalosaurus stygimoloch hypsilophodon othnielia leaellynasaura heterodontosaurus lesothosaurus therizinosaurus chilesaurus mussaurus plateosaurus parasaurolophus corythosaurus edmontosaurus iguanodon ouranosaurus lambeosaurus maiasaura brachiosaurus diplodocus apatosaurus brontosaurus amargasaurus mamenchisaurus camarasaurus shunosaurus nigersaurus dreadnoughtus patagotitan alamosaurus titanosaurus titanis dodo kairuku pteranodon quetzalcoatlus dimorphodon pterodactylus zhenyuanopterus moganopterus tropeognathus ludodactylus cearadactylus mosasaurus liopleurodon plesiosaurus ichthyosaurus nothosaurus dunkleosteus livyatan smilodon hyaenodon mammoth elasmotherium paraceratherium arsinoitherium deinotherium megatherium leptictidium dimetrodon lystrosaurus deinosuchus postosuchus beelzebufo; do python tools/docs_images/render.py $a; done`.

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

| File (in `shared/resources/`) | Use |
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
