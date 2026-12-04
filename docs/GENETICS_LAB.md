<div align="center">

<img src="branding/banner.png" alt="Prehistoric Reborn" width="100%">

</div>

# The Genetics Lab

The original genetics lab, rebuilt for Prehistoric Reborn: draw blood from living creatures, sequence their DNA, combine and
hybridize it into dinosaur DNA, grow an embryo, calcify it into an egg and incubate it. There is no world generation
(no fossils, amber or ores): every dinosaur starts from the DNA of Minecraft animals. The machines need no power; a
redstone signal pauses one.

<img src="images/lab/machines.png" alt="The seven lab machines" width="100%">

<sub>The lab machine models with their new textures, rendered by `tools/lab_art/tabula.py --preview` (not in-game
screenshots).</sub>

## The chain

| Step | Machine | In | Out | Time |
|---|---|---|---|---|
| 1 | DNA Extraction Syringe (used on a creature) | an Empty Test Tube in your inventory | Blood Sample | - |
| 2 | DNA Extractor | Blood Sample + empty Storage Disc | DNA disc, 50-99 % + the test tube back | 100 s |
| 3 | DNA Hybridizer (mode button `<->`) | the discs of a formula, any quality | the dinosaur's DNA disc (average quality; the discs are used up) | 50 s |
| 4 | DNA Synthesizer | DNA disc (kept) + Empty Test Tube + DNA Nucleotides | DNA | 50 s |
| 5 | Embryonic Machine | DNA + Petri Dish + Empty Syringe | Embryo Syringe (dinosaurs only) | 10 s |
| 6 | Embryo Calcification Machine | Embryo Syringe + Egg | the dinosaur's egg | 10 s |
| 7 | Incubator (5 eggs) | any dinosaur egg + Peat Moss | Hatched Egg (sex from the temperature) | 400 s |
| 8 | Hatched Egg (used on a block) | - | the hatchling, wild (nobody owns it) | - |

Optional, to raise quality (better DNA makes a bigger, stronger, healthier, faster animal):

| Machine | In | Out |
|---|---|---|
| DNA Sequencer (3 lanes) | Blood Sample + a disc of the same creature | the disc, +10-25 % (an empty disc gives a new 2-50 % disc) |
| DNA Combinator (same block, mode button) | two discs of one creature | one disc, qualities added (max 100 %) |

The times are the original ones. Extra copies of a formula's disc in the Hybridizer are allowed (they count towards the
average). Nest eggs from bred dinosaurs can go straight into the Incubator (their DNA counts as 100 %).

## Operator commands

Permission level 2 (server operators, or single player with cheats on):

- `/prehistoricreborn dna <creature> [quality]`: a Storage Disc with that creature's DNA (100 % by default).
- `/prehistoricreborn formula <dinosaur>`: one 100 % disc of every creature in the dinosaur's formula.

## Formulas

All 92 animals, in three tiers: **stage 1** (39) needs only Minecraft animals; **stage 2** (45) adds
the DNA of an animal you have hatched (so hatch that one first); the eight **hybrids**
(the film and game monsters) mix lab animals' DNA - the T. rex's, the Oviraptor's, the Indominus rex's - with Minecraft
animals', or two lab animals' (the Spinoraptor and the Ankylodocus).

| Stage | Creature | DNA (any quality) |
|---|---|---|
| 1 · Minecraft animals | Oviraptor | Chicken + Parrot |
| 1 | Dilophosaurus | Frog + Llama + Chicken |
| 1 | Velociraptor | Chicken + Wolf + Fox |
| 1 | Baryonyx | Chicken + Salmon + Turtle |
| 1 | Carnotaurus | Chicken + Goat + Wolf |
| 1 | Allosaurus | Chicken + Wolf + Hoglin |
| 1 | Ceratosaurus | Chicken + Fox + Hoglin |
| 1 | Herrerasaurus | Chicken + Fox + Cat |
| 1 | Proceratosaurus | Chicken + Fox + Parrot |
| 1 | Guanlong | Chicken + Parrot + Wolf |
| 1 | Compsognathus | Chicken + Rabbit + Silverfish |
| 1 | Hypsilophodon | Chicken + Rabbit + Goat |
| 1 | Microraptor | Chicken + Parrot + Bat |
| 1 | Megatherium | Panda + Polar Bear + Armadillo |
| 1 | Pteranodon | Parrot + Phantom + Salmon |
| 1 | Dimorphodon | Parrot + Bat + Cod |
| 1 | Triceratops | Chicken + Cow + Goat |
| 1 | Protoceratops | Chicken + Armadillo + Rabbit |
| 1 | Gallimimus | Chicken + Horse + Rabbit |
| 1 | Microceratus | Chicken + Rabbit + Cat |
| 1 | Ankylosaurus | Chicken + Armadillo + Turtle |
| 1 | Stegosaurus | Chicken + Pig + Armadillo |
| 1 | Pachycephalosaurus | Chicken + Goat + Sheep |
| 1 | Parasaurolophus | Chicken + Cow + Horse |
| 1 | Brachiosaurus | Chicken + Camel + Sniffer |
| 1 | Mosasaurus | Dolphin + Guardian + Turtle |
| 1 | Dunkleosteus | Cod + Guardian + Pufferfish |
| 1 | Smilodon | Ocelot + Wolf + Polar Bear |
| 1 | Hyaenodon | Wolf + Fox + Hoglin |
| 1 | Titanis | Chicken + Wolf + Ravager |
| 1 | Woolly Mammoth | Sniffer + Polar Bear + Llama |
| 1 | Elasmotherium | Goat + Horse + Polar Bear |
| 1 | Paraceratherium | Horse + Camel + Llama |
| 1 | Dimetrodon | Frog + Armadillo + Hoglin |
| 1 | Deinosuchus | Turtle + Hoglin + Cod |
| 1 | Beelzebufo | Frog + Slime + Turtle |
| 1 | Leptictidium | Rabbit + Fox + Armadillo |
| 1 | Dodo | Chicken + Parrot + Pig |
| 1 | Kairuku | Chicken + Dolphin + Salmon |
| 2 · + a hatched animal | Tyrannosaurus rex | Dilophosaurus + Ravager + Chicken |
| 2 | Vastatosaurus rex | T. rex + Ravager + Hoglin |
| 2 | Giganotosaurus | T. rex + Ravager + Polar Bear |
| 2 | Carcharodontosaurus | Allosaurus + Ravager + Wolf |
| 2 | Spinosaurus | Baryonyx + Ravager + Axolotl |
| 2 | Metriacanthosaurus | Allosaurus + Fox + Goat |
| 2 | Styracosaurus | Triceratops + Goat + Armadillo |
| 2 | Sinoceratops | Triceratops + Mooshroom + Goat |
| 2 | Diplodocus | Brachiosaurus + Llama + Sniffer |
| 2 | Therizinosaurus | Gallimimus + Panda + Polar Bear |
| 2 | Ornithomimus | Gallimimus + Parrot + Fox |
| 2 | Apatosaurus | Brachiosaurus + Cow + Sniffer |
| 2 | Camarasaurus | Brachiosaurus + Camel + Goat |
| 2 | Corythosaurus | Parasaurolophus + Parrot + Sheep |
| 2 | Edmontosaurus | Parasaurolophus + Cow + Turtle |
| 2 | Lambeosaurus | Parasaurolophus + Goat + Llama |
| 2 | Maiasaura | Parasaurolophus + Chicken + Turtle |
| 2 | Chasmosaurus | Triceratops + Sheep + Parrot |
| 2 | Deinotherium | Mammoth + Panda + Mooshroom |
| 2 | Arsinoitherium | Elasmotherium + Goat + Turtle |
| 2 | Postosuchus | Deinosuchus + Wolf + Horse |
| 2 | Suchomimus | Baryonyx + Cod + Frog |
| 2 | Coelurus | Compsognathus + Rabbit + Fox |
| 2 | Segisaurus | Dilophosaurus + Rabbit + Camel |
| 2 | Chilesaurus | Gallimimus + Fox + Goat |
| 2 | Troodon | Velociraptor + Fox + Cave Spider |
| 2 | Othnielia | Hypsilophodon + Rabbit + Parrot |
| 2 | Alvarezsaurus | Compsognathus + Armadillo + Silverfish |
| 2 | Leaellynasaura | Hypsilophodon + Fox + Polar Bear |
| 2 | Moganopterus | Pteranodon + Salmon + Axolotl |
| 2 | Tropeognathus | Pteranodon + Dolphin + Phantom |
| 2 | Ludodactylus | Pteranodon + Axolotl + Cod |
| 2 | Mussaurus | Brachiosaurus + Rabbit + Turtle |
| 2 | Vectipelta | Ankylosaurus + Pufferfish + Rabbit |
| 2 | Mamenchisaurus | Diplodocus + Llama + Camel |
| 2 | Nigersaurus | Diplodocus + Sheep + Rabbit |
| 2 | Dreadnoughtus | Brachiosaurus + Ravager + Camel |
| 2 | Patagotitan | Dreadnoughtus + Sniffer + Panda |
| 2 | Rugops | Carnotaurus + Fox + Armadillo |
| 2 | Majungasaurus | Carnotaurus + Goat + Hoglin |
| 2 | Quetzalcoatlus | Pteranodon + Phantom + Camel |
| 2 | Zhenyuanopterus | Pteranodon + Salmon + Frog |
| 2 | Cearadactylus | Dimorphodon + Salmon + Parrot |
| 2 | Achillobator | Velociraptor + Polar Bear + Parrot |
| 2 | Livyatan | Mosasaurus + Dolphin + Squid |
| Hybrid · the film monsters | Indominus rex | T. rex + Oviraptor + Squid + Frog |
| Hybrid | Indoraptor | Indominus rex + Dilophosaurus + Wolf |
| Hybrid | Scorpios rex | T. rex + Spider + Cave Spider |
| Hybrid | Distortus rex | T. rex + Spider + Ravager |
| Hybrid | Mutadon | Oviraptor + Phantom + Bat |
| Hybrid | Raphus rex | T. rex + Chicken |
| Hybrid · two lab animals | Spinoraptor | Spinosaurus + Velociraptor |
| Hybrid | Ankylodocus | Ankylosaurus + Diplodocus |

The discs in the Hybridizer must be the formula's creatures and no others (extra copies of one are fine). The table lives in
`src/main/java/com/prehistoricreborn/genetics/HybridFormulas.java`; `tools/lab_art/check.py` checks that every
formula can be reached in order.

## Genes

Every animal carries genes (`genetics/DinosaurGenes.java`):

- **Size, damage, health and speed** multipliers: size 0.8-1.2; damage and health 0.8-1.2 scaled with size; speed
  0.8-1.0, slower for big ones. Lab hatchlings roll them by DNA quality: the higher the quality, the closer to the top
  of each range. They act as attribute modifiers on top of the species' configurable values (size
  through Minecraft's scale attribute, so the hitbox follows).
- **Inheritance:** a hatchling of two parents gets each value between its parents', with a 1 in 3 chance of a fresh
  roll instead (mutation). Its 30-letter genetic code takes each letter from one parent or the other. The parents'
  genes are remembered at the nest until the egg hatches.
- **New animals** (lab hatchlings, spawn eggs, and wild spawns a datapack adds) roll fresh values. Animals from older saves get genes
  when they are next loaded.
- **Genetic code and DNA quality** go with the DNA from the blood sample to the hatchling (a sample of one of your
  dinosaurs carries its code). The DNA items' tooltips show species, quality, code and sex.
- **Wild:** every hatchling is wild, lab-grown or not, and nobody owns it: a hunter hunts like any other, its maker
  included. To own one, tame it: the twelve small pets (Oviraptor, Compsognathus, Segisaurus, Microraptor, Troodon,
  Protoceratops, Microceratus, Hypsilophodon, Othnielia, Leaellynasaura, Dodo and Leptictidium) by hand-feeding their
  favourite food, the ground mounts (Woolly Mammoth, Elasmotherium, Paraceratherium) by hand-feeding
  (see each one's section in the README), the Pteranodon by hatching it yourself or with
  fish. A Velociraptor imprints on the player beside it when it hatches (partly tame), and the plant-eaters' calves
  imprint on whoever hatches or first feeds them (they follow you, but nobody owns them).

Two bugs of the original are fixed: offspring codes copied one letter thirty times, and health mutations were capped at the
speed limit.

## Sexes

| Kind | Species | How it works |
|---|---|---|
| Male and female | every other species (86) | A breeding pair must be one male and one female. |
| Sex-changing | Dilophosaurus, Velociraptor, Indominus rex, Indoraptor | Male and female too, but (the frog DNA of Jurassic Park) a group with no animal of the other sex can see one of them change sex: checked once a Minecraft day, 1 in 3. Jade shows "can change sex". |
| Sex unconfirmed | Scorpios rex, Distortus rex | No sexes and no pairs. An adult lays an egg alone: never within 5 Minecraft days of the last one, then 1 in 7 each day (about every 12 days), and not while 4 or more of its kind live within 64 blocks. The hatchling clones its genes (with mutation). The Scorpios also lays when well fed. |

The Mosasaurus and the Livyatan (a whale) give birth to live young in the water. The ten mammals - the Smilodon,
Hyaenodon, Woolly Mammoth, Elasmotherium, Paraceratherium, Arsinoitherium, Deinotherium, Megatherium, Leptictidium and
Livyatan - are grown in an embryo pod instead of an egg (the Livyatan's is an aquatic one that can lie under water);
the lab makes an egg or a pod for every species.

In the Incubator each egg has a temperature slider (drag it): above 50 degrees hatches a male, otherwise a
female. Eggs of the asexual species hatch with no sex.

## Items and recipes

<img src="images/lab/items.png" alt="The lab items" width="100%">

| Item | Recipe |
|---|---|
| Empty Test Tube (8) | 2 glass, stacked |
| Petri Dish (4) | glass panes, `G G / GGG` |
| Empty Syringe | iron nuggets around an Empty Test Tube |
| DNA Extraction Syringe | Empty Syringe + copper ingot + iron nugget |
| Storage Disc (2) | 4 paper around a copper ingot |
| DNA Nucleotides (4) | sugar + bone meal + redstone |
| Peat Moss (2) | moss block + dirt |
| Paleontologist's Handbook | book + egg + bone |

The machines are crafted from iron, copper, glass and redstone around a characteristic part: a piston (Extractor),
an observer (Sequencer), observers and a sticky piston (Combinator / Hybridizer), a brewing stand (Synthesizer), a
piston and an amethyst shard (Embryonic Machine), a bowl and an iron block (Calcification Machine), and three
comparators (Incubator). JEI shows every recipe, every machine step and every formula.

<img src="images/lab/guis.png" alt="The machine menus" width="100%">

## Art, sound and tools

- **Machine models:** the original lab machine models (their Tabula files, kept in `tools/lab_art/lab_models/`), shape for shape.
  `tools/lab_art/tabula.py` turns them into Java model code (`client/lab/LabMachineModels.java`, so their free
  rotations survive) that `LabMachineRenderer` draws in the world and in the inventory. The incubator keeps the original's
  height (about 2.5 blocks) but takes up one block.
- **Machine textures:** new. Each cube is painted from scratch at its place in the original UV layout, in brass, copper,
  iron, oak, glass, parchment readouts and ivory keys (white parts became brass, grey iron, blue oak, orange copper);
  no pixel of the old textures is used.
- **Animations** (`tools/lab_art/machine_anim.py`): while a machine works, the extractor's glass lid lifts over its
  turning specimen table, the sequencer's three chambers spin up one after another, the synthesizer's rollers spin and
  its lid opens and shuts, the embryonic machine's syringe rises off the dish and comes back down to inject (its dials
  turning with it), the calcification machine's syringe arm leans in to the egg as its joysticks move, the
  hybridizer's monitor arm swivels, and the incubator's egg tray turns with the eggs on it. Parts that turn were given
  their real axles and hinges, motions ease in and out, everything settles square-on when the machine stops, and the
  glass is drawn after the solid parts so it never hides what is inside. `python tools/lab_art/tabula.py --frames
  out.png <model> <seconds...>` renders any machine mid-motion with the same maths.

<img src="images/lab/animations.png" alt="The machines mid-motion" width="100%">

- **Sounds:** the original machines had none, so the lab keeps its own synthesised ones (`tools/sound_tools/lab_sounds.py`).
- **Menus** (`tools/lab_art/menus.py`, laid out by `tools/lab_art/layout.py`): a jungle research station's - dark
  olive steel, a jungle-green title bar over hazard stripes, sunken slots (amber rims for outputs, straw rims for the
  incubator's eggs), amber progress arrows and a green status screen that shows the time left, what to put in, or
  what is wrong. Empty slots show a faint outline of what goes in. The Combinator / Hybridizer switches with the
  button in its title bar.
- **Item icons** (`tools/lab_art/icons.py`): 32 x 32 pixel art, shaded and outlined; the Petri Dish is the original texture.
- The JEI panel and the handbook art are the lab's own.

Regenerate with:

```
python tools/lab_art/layout.py      # menu layout -> LabLayouts.java
python tools/lab_art/menus.py       # menu art (after icons.py: the slot outlines come from the icons)
python tools/lab_art/icons.py       # lab item icons
python tools/lab_art/tabula.py      # lab machine models -> Java (with machine_anim.py's motions), textures, blockstates
python tools/lab_art/items3d.py     # the handbook's 3D model (textures: handbook_art.py; preview: render_model.py)
python tools/lab_art/handbook_preview.py --out DIR   # render + check every handbook page
python tools/lab_art/gui.py         # JEI panel, handbook art
python tools/lab_art/data.py        # recipes, loot, sounds.json, en_us.json
python tools/lab_art/check.py       # consistency checks
```
