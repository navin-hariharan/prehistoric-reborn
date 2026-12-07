<div align="center">

<img src="branding/banner.png" alt="Prehistoric Reborn" width="100%">

</div>

# The Genetics Lab

The original genetics lab, rebuilt for Prehistoric Reborn: draw blood from living creatures, sequence their DNA, combine and
hybridize it into dinosaur DNA, grow an embryo, calcify it into an egg and incubate it. There is no world generation
(no fossils, amber or ores): every dinosaur starts from the DNA of Minecraft animals. The machines need no power; a
redstone signal pauses one.

<img src="images/lab/machines.png" alt="The seven lab machines" width="100%">

<sub>The lab machines at work with items in their slots, rendered from the mod's own model data by
`tools/lab_art/lab_redesign/verify.py --docs` with the design preview renderer (not in-game screenshots; the item
icons are the mod's, the vanilla egg is a stand-in).</sub>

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

All 125 animals, in three tiers: **stage 1** (39) needs only Minecraft animals; **stage 2** (78) adds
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
| 2 | Utahraptor | Velociraptor + Horse + Wolf |
| 2 | Stygimoloch | Pachycephalosaurus + Goat + Rabbit |
| 2 | Brontosaurus | Apatosaurus + Camel + Goat |
| 2 | Tarbosaurus | T. rex + Wolf + Sniffer |
| 2 | Iguanodon | Parasaurolophus + Horse + Armadillo |
| 2 | Moros intrepidus | T. rex + Horse + Fox |
| 2 | Megalosaurus | Allosaurus + Polar Bear + Salmon |
| 2 | Alamosaurus | Patagotitan + Armadillo + Camel |
| 2 | Abelisaurus | Majungasaurus + Goat + Armadillo |
| 2 | Monolophosaurus | Dilophosaurus + Parrot + Salmon |
| 2 | Titanosaurus | Patagotitan + Ravager + Sniffer |
| 2 | Amargasaurus | Diplodocus + Pufferfish + Goat |
| 2 | Shunosaurus | Camarasaurus + Armadillo + Panda |
| 2 | Plateosaurus | Mussaurus + Camel + Panda |
| 2 | Becklespinax | Metriacanthosaurus + Strider + Goat |
| 2 | Torosaurus | Triceratops + Goat + Turtle |
| 2 | Atrociraptor | Velociraptor + Wolf + Ocelot |
| 2 | Ouranosaurus | Iguanodon + Camel + Strider |
| 2 | Pyroraptor | Velociraptor + Polar Bear + Parrot |
| 2 | Pachyrhinosaurus | Styracosaurus + Goat + Polar Bear |
| 2 | Heterodontosaurus | Hypsilophodon + Fox + Armadillo |
| 2 | Lesothosaurus | Hypsilophodon + Rabbit + Parrot |
| 2 | Nasutoceratops | Triceratops + Cow + Sniffer |
| 2 | Aquilops | Protoceratops + Parrot + Rabbit |
| 2 | Stenonychosaurus | Troodon + Parrot + Fox |
| 2 | Elaphrosaurus | Gallimimus + Horse + Fox |
| 2 | Pterodactylus | Dimorphodon + Parrot + Dolphin |
| 2 | Kentrosaurus | Stegosaurus + Pufferfish + Fox |
| 2 | Lystrosaurus | Dimetrodon + Pig + Armadillo |
| 2 | Plesiosaurus | Mosasaurus + Turtle + Llama |
| 2 | Ichthyosaurus | Mosasaurus + Dolphin + Glow Squid |
| 2 | Liopleurodon | Plesiosaurus + Wolf + Polar Bear |
| 2 | Nothosaurus | Plesiosaurus + Axolotl + Fox |
| Hybrid · the film monsters | Indominus rex | T. rex + Oviraptor + Squid + Frog |
| Hybrid | Indoraptor | Indominus rex + Dilophosaurus + Wolf |
| Hybrid | Scorpios rex | T. rex + Spider + Cave Spider |
| Hybrid | Distortus rex | T. rex + Spider + Ravager |
| Hybrid | Mutadon | Oviraptor + Phantom + Bat |
| Hybrid | Raphus rex | T. rex + Dodo |
| Hybrid · two lab animals | Spinoraptor | Spinosaurus + Velociraptor |
| Hybrid | Ankylodocus | Ankylosaurus + Diplodocus |

The discs in the Hybridizer must be the formula's creatures and no others (extra copies of one are fine). The table lives in
`versions/1.21.1/common/src/main/java/com/prehistoricreborn/genetics/HybridFormulas.java`; `tools/lab_art/check.py` checks that every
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

- **Machine models** (`tools/lab_art/lab_redesign/`, design notes and research: its `DESIGN.md`): the lab_redesign look -
  fossil bone, mossy basalt plinths with glowing inlays, titanium, glass, amber and liquids - refined into working
  machines, each one block (16 x 16 px) and at most 1.4 blocks tall: the extractor's drill rides a lead-screw column
  and bores the sample turning in a clamp under a glass hood; the sequencer reads three helixes in glass columns;
  the combinator / hybridizer turns a crystal and a gyro ring (the hybridizer a gimbal too) on a spindle in a glass
  chamber fed by its tanks; the synthesizer is a bioreactor (motor on the head plate, impeller in the slurry, a
  dispensing arm filling the test tube); the embryonic machine is a microscope with a long bone neck as its
  micro-injector; the calcification machine turns the egg between three talons under a gantry with an injector arm
  and a calcium sprayer; the incubator rocks its eggs on a turning tray under a rib-caged glass case. Every moving
  part is carried by an axle, a bearing, a clevis joint, a hinge or a rail; `analyse.py` checks every model over its
  whole loop for floating parts, moving parts passing into anything (glass included), z-fighting and texture
  problems, unsupported turning parts, liquids outside their glass, anything outside the block, and room for the
  items (0 findings; the few designed contacts - a drill bit touching the sample, a needle at the egg - are listed).
  `source/` holds the cube DSL (`dsl.py`), the parts kit (`kit.py`), the machines (`machines.py`), where the items and
  displays go (`items.py`), the texture painter (`paint.py`) and the renderers (`render.py`, `preview.py`); the user's
  original package stays in `reference/`. `export.py` turns the DSL into data for the mod -
  `client/lab/LabMachineModels.java` (parts, boxes, motions, item anchors, status screens; played by
  `client/lab/LabModel.java`), the 128 x 128 textures and glow textures (`textures/block/lab/<model>.png`,
  `<model>_glow.png`), the outlines (`lab/LabMachineShapes.java`) and the block / item models.
- **What is inside:** each machine shows its slots' real items where they belong, moving with the part that holds
  them - the sample in the extractor's clamp and the disc in its drive, the sequencer's discs and samples at their
  lanes, the discs in the hybridizer's crate, the synthesizer's flask, disc, test tube and DNA rack, the Petri dish on
  the microscope stage and the syringe in the neck's clamp, the egg in the talon cradle (and then the dinosaur's egg)
  with the embryo syringe in the injector's clamp, the eggs on the incubator's tray and the peat moss in its drawer;
  products wait in trays and racks. Looking at a machine with Jade shows its state, each lane with its items and a
  progress bar, and the icons of everything in it and of what came out.
- **Status display:** every machine has a small screen with one bar per lane (the sequencer's three; the incubator's
  five egg columns), a state lamp - green working, amber waiting for the rest of its inputs (or paused by redstone,
  or out of peat moss), red blinking when something blocks it (output full, no formula...) - and a done lamp when
  something is ready to take out. The block entity sends the items, the status and the progress to the players
  around (on change; the progress every sixteenth of a job), and the bars run on smoothly in between.
- **Glow:** the glowing parts (LEDs, screens, inlays, liquids, embers, amber) are drawn fullbright on top of the
  lit model (Minecraft's emissive "eyes" layer); working machines glow fully, idle ones dim to a slow breathing glow.
  The glass is drawn last and writes no depth, so the items and parts behind it always show.
- **Animations:** every motion plays as data (`LabModel.curve`: spins, sine waves, eased pulses and sweeps,
  rising/falling particles, blinking windows) on rotations, positions, per-part scale (the liquids' levels, the
  embryo's heartbeat) and visibility, all tiling one 4.8 s loop. The machine's work clock eases the motions up to
  speed when it starts and down when it stops: turning parts come to rest square-on, everything else settles into the
  rest pose and the particles go out. `verify.py` checks the Java against the DSL (every box corner and part
  transform at 80 phases, every texture coordinate, the anchors and screens), re-runs the collision test on the Java's
  poses and renders them (`--sheet out.png`, `--docs`); the anim harness plays every model on the work clock (no
  NaN, no pops, the loop tiles; the display layout fits).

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
python tools/lab_art/lab_redesign/analyse.py  # lab machine flaw checks (floating, collisions, textures, physics, footprint, items)
python tools/lab_art/lab_redesign/export.py   # lab machine models -> Java, textures + glow, outlines, block/item models
python tools/lab_art/lab_redesign/verify.py   # after tools/anim_harness/run.sh: Java vs DSL, collisions, renders (--sheet, --docs)
python tools/lab_art/items3d.py     # the handbook's 3D model (textures: handbook_art.py; preview: render_model.py)
python tools/guidebook/gen.py && python tools/guidebook/preview.py --out DIR   # the handbook: data, pictures, offline render + check
python tools/lab_art/gui.py         # JEI panel, handbook art
python tools/lab_art/data.py        # recipes, loot, sounds.json, en_us.json
python tools/lab_art/check.py       # consistency checks
```
