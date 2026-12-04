# Lab machines v2 - design notes

The seven genetics-lab machines (eight models: the combinator and the hybridizer are one block with two modes) as
working pieces of lab equipment: the user's lab_redesign look kept - mossy basalt plinths, fossil bone, titanium,
teal / amber glow, glass - and refined so that every part is carried by something, nothing passes through anything
while it moves, the slots' real items sit inside the machines where they belong, and each machine has a live status
display.

The process, in this order (the user's): **research -> design -> analyse the flaws -> develop -> verify**. The tools:

| step | tool |
|---|---|
| design sketches, renders from any angle with the items and the display | `source/preview.py extractor --views front,34,side,top --phases 0,0.3` |
| flaw checks (floating, collisions, textures, physics, footprint, items) | `analyse.py [names] [--reference]` |
| the mod's Java, textures, outlines, block / item models | `export.py` |
| the Java as the mod plays it (anim harness), compared with the DSL, collisions re-run, renders | `bash tools/anim_harness/run.sh` then `verify.py [--sheet x.png] [--docs]` |

The user's original package (its sources and textures) stays in `reference/` for history; `analyse.py --reference`
runs the flaw checks on it.

## 1. Research

Real equipment and film props, and the Minecraft mods known for good machine models - what is worth borrowing.

- **Egg incubators.** Poultry incubators turn the eggs by *rocking the whole tray on an axle* (typically to about 45
  degrees each way, every hour or two) rather than spinning them - e.g. the 45-degree turner build on
  [Instructables](https://www.instructables.com/Egg-Turner-for-Incubator-45-Degree-Rotation/) and the egg-turning
  patents ([US 4512285](https://image-ppubs.uspto.gov/dirsearch-public/print/downloadPdf/4512285),
  [incubating tray US 6196160](https://image-ppubs.uspto.gov/dirsearch-public/print/downloadPdf/6196160)). The
  *Jurassic Park* hatchery incubator is an acrylic dome over a nest of bedding with a lamp spreading warmth over the
  nest ([RPF replica build](https://www.therpf.com/forums/threads/jurassic-park-laboratory-egg-incubator.156396),
  [Smithsonian: the film's egg prop](https://si.edu/object/prop-dinosaur-egg-jurassic-park%3Anmah_1165100)); the
  Jurassic Saga mod's incubator shows its state through idle / working animations
  ([wiki](https://moddedmc.wiki/en/project/jurassic-saga/latest/docs/content/machines/incubator.md)).
  -> the incubator's tray now *rocks* on a real axle (trunnions on a bar between two bearing posts), the eggs lie in a
  moss nest under two lamps, and five egg columns on the display show each egg's progress.
- **Micro-injection workstations** are an inverted microscope - stage on the pillar, condenser lamp above, objective
  below - with micromanipulators bringing the holding and injection pipettes in *from the sides at a shallow angle*
  ([Nikon microinjection](https://www.microscope.healthcare.nikon.com/solutions/life-sciences/microinjection),
  [Eppendorf TransferMan](https://www.news-medical.net/whitepaper/20160321/Eppendorf-TransferManc2ae-4r-e28093-All-Encompassing-Manipulator-for-Genetic-Engineering-Techniques.aspx),
  [WVU core facility](https://www.hsc.wvu.edu/tacf/equipment/microinjection/)). -> the embryonic machine became a
  microscope (pillar, condenser arm with lamp, stage on a bracket, objective under it) and the long bone neck - the
  machine's identity - is the manipulator: it reaches over from the side and holds the syringe needle-down over the
  dish, the stage jogging under it.
- **Amber / ancient-DNA sampling** drills a small core from the specimen with a micro-drill, the specimen held still
  ([copal inclusions, PMC7994385](https://www.ncbi.nlm.nih.gov/pmc/articles/PMC7994385/),
  [PLOS ONE 2020](https://www.doi.org/10.1371/journal.pone.0239521)). Lab drill presses move the spindle on a
  *lead-screw column*. -> the extractor's drill rides a carriage up and down a mast (a nut on a lead screw), the
  spindle turns the bit, which enters the hood through a port in its glass roof; the specimen turns on a stage in a
  clamp. (In this mod the extractor's input is a Blood Sample - that is the item drawn in the clamp.)
- **Sequencers** put state where you can read it at a glance: the MiSeq has a colour status bar under its screen -
  green ready, blue processing, orange needs attention
  ([Illumina](https://knowledge.illumina.com/instrumentation/miseq/instrumentation-miseq-faq-list/000006205),
  [MiSeq i100 UX design](https://www.illumina.com/company/news-center/feature-articles/MiSeq-i100-UX-Design.html)).
  -> every machine got the same small display: progress bars + a state lamp (green working, amber waiting or
  paused, red blinking blocked) + a done lamp.
- **Thermal cyclers** keep the sample block under a heated lid that is *hinged at an edge* and opens on its own
  ([Opentrons thermocycler](https://docs.opentrons.com/flex/modules/thermocycler/),
  [US 6197572 automatic lid](https://patents.google.com/patent/US6197572)). -> lids and arms in v2 turn on a hinge
  or a clevis at an edge; the checks demand material on the turning axis of both sides.
- **Bioreactors / fermenters**: a glass vessel under a stainless *head plate*; the motor sits on the head plate and
  drives the impeller shaft through a sealed port; probes and feed lines enter through the plate
  ([Sartorius benchtop](https://www.sartorius.com/en/products/fermentation-bioreactors/benchtop-bioreactors),
  [Eppendorf BioFlo 320 vessels](https://www.eppendorf.com/product-media/doc/en/156176/Fermentors-Bioreactors_Technical-Information_BioFlo-320_BioFlo-320-Vessels.pdf),
  [Thermo HyPerforma glass](https://assets.thermofisher.com/TFS-Assets/BPD/Datasheets/hyperforma-glass-bioreactor-data-sheet.pdf)).
  -> the synthesizer's lid is a bolted bone head plate with a port and a seal ring; the motor on it carries the
  status screen; the shaft and three blades turn inside the slurry; a dispensing arm fills the test tube.
- **Centrifuges** lock the lid while the rotor turns and keep the rotor inside a closed bowl
  ([lid lock US 9669415](https://image-ppubs.uspto.gov/dirsearch-public/print/downloadPdf/9669415)). -> fast
  rotating parts (the fusion core's rotor and gimbal, the helixes) stay inside their glass, with clearance checked
  over the whole turn (a square's corners sweep a circle: the gyro ring was shrunk to clear the panes).
- **3D bio-printers**: a gantry carries the print head over the bed
  ([UCSD bioprinter](https://sites.google.com/eng.ucsd.edu/mae156b-biomed-livebioprinting/final-design),
  [Enderstruder](https://www.biorxiv.org/content/10.1101/2023.08.15.553241.full.pdf)). -> the calcifier's arms hang
  from a gantry beam laid on the case frame, on clevis joints.
- **Minecraft mods.** Create's machines show their contents (the basin's items, the depot's item) and their moving
  parts are mounted on visible shafts and cogs
  ([Create on Modrinth](https://modrinth.com/project/faaT3yTj)); Mekanism and Immersive Engineering read as
  machines because they have panels, ports, cables and *housed* moving parts
  ([Mekanism side configuration](https://www.minecraft-guides.com/mod/mekanism/wiki/configurator/),
  [Immersive Engineering](https://modrinth.com/mod/immersiveengineering/changelog?page=1)); Thermal machines show
  their state on the front face ([Thermal texture work](https://www.curseforge.com/minecraft/texture-packs/thermal-ambition)).
  -> real items drawn in place, visible axles / bearings / forks, hoses and feed pipes, and a front-facing status
  display on every machine.

## 2. Design rules (all machines)

- **One block**: everything (at every phase of the loop) inside x, z in [-8, 8] px, at most 22.4 px (1.4 blocks)
  tall. Every machine stands on the 16 x 16 mossy basalt plinth (3 px, amber / teal / pink inlay, ammonite glyph)
  and its 1 px graphite deck.
- **Support**: every box touches its neighbours down to the plinth. Glass is a structure (a pane holds what stands
  on it) but a *thin shell*: things may be inside it, nothing may cross it. Liquids stay inside their glass.
  Effects (scan rings, bubbles, light packets, dust, drips) may float - they are light and droplets.
- **Mechanisms**: every turning part has material on its turning axis on both sides - an axle in a bearing, a
  *clevis* (a tongue between the parent's two cheeks, `kit.link`), a hinge barrel, a spindle on a bearing. Sliding
  parts ride a mast (a three-sided sleeve) or stay on their bracket. Square parts that turn are sized by their
  *corner* radius.
- **Items**: each slot's real item has an anchor on the part that holds it (so it moves with trays, stages and arms):
  standing (discs in readers, tubes in holders - a diagonal tube sprite is rolled 45 degrees to stand upright), lying
  (outputs in trays, the Petri dish on the stage), or as a block (the dinosaur eggs). Held items (a syringe in a
  clamp) may sit in their clamp.
- **Status display** (`kit.status_screen`): a titanium bezel and a dark screen; the renderer draws one bar per lane
  (rows; columns for the incubator's five eggs), the state lamp (green working, amber waiting for the rest of its
  inputs / paused by redstone / needs peat moss, red blinking blocked) and the done lamp (something to take out).
- **Textures**: the DSL's box-UV atlas, 1 texel per px on every face (fractional boxes show fractional texels),
  solid faces fully opaque, no two faces in one plane facing the same way (z-fighting), scale motions only on
  liquids and lights.

## 3. The machines

Each: function -> components -> mechanisms (support, range of motion) -> items (slot -> where) -> display ->
silhouette.

**DNA Extractor - amber specimen drill.** Bores the sample: Blood Sample + empty disc -> DNA disc + empty tube.
Back left: the bone control tower with the disc drive (the disc, slot 1, stands in its mouth), the status screen and
three LEDs. Front right: the specimen hood - a glass case with corner posts, a port in its roof with a grommet, fossil
teeth on its front frame; inside a stage on a hub turns (1 rev / loop) with two bone jaws clamping the sample (slot 0,
upright). Behind the hood: the drill column - foot, mast, lead screw behind it, motor on top; the carriage is a
three-sided sleeve round the mast with a nut on the screw and an arm out over the hood; it lowers 1.6 px and rises
(pulse), the spindle spins the bit (6 rev / loop) down through the port until it touches the sample's cap. A hose runs
from the tower to the column foot. Front left: the product tray (slots 2-5: the new disc and the empty tube lie in
it). Silhouette: a tower, a glass box, a tall drill column - readable at a distance as "drill over a specimen".

**DNA Sequencer - triple-helix read columns.** Three lanes (sample + disc -> better disc). Three glass columns on
titanium feet; in each a DNA helix turns on a spindle standing on a bearing (alternate directions), a scan ring
(light) sweeps up and down. The spine beam (graphite, vertebrae and spikes on top) stands on two posts and carries
the status screen with three bars, one per lane. The front console has per lane a disc reader (the input disc, or
the finished disc, slots 1/3/5 then 6-8, standing in it) and a sample holder (slots 0/2/4, upright), a lane LED and
a sample line (hose) to its column.

**DNA Combinator / Hybridizer - fusion core.** A glass chamber on a pedestal; inside, a spindle between two bearings
turns the rotor: the ember crystal and a square gyro ring on two spokes (sized so its corners clear the panes). The
hybridizer adds a gimbal: two frames on bushings round the spokes, turning about x (the bushings on the spokes are
the one designed contact). Tanks (amber, teal; the hybridizer's pink one behind) feed the chamber through short glass
pipes with light packets. Front left: the disc crate - the combinator's two discs (slots 8, 9) or the hybridizer's
eight (slots 0-7, two stepped rows of four between dividers); front right: the product tray (slot 11 / 10) under the
status screen on its foot. The hybridizer wears a crown of four claws on the chamber's frame, the combinator a knob.

**DNA Synthesizer - nucleotide brewing vat (a bioreactor).** Disc (kept) + empty tube + nucleotides -> DNA. The glass
vat holds the green slurry (its level breathes, bubbles rise); the bone head plate on the frame has a central port
and a seal ring; the motor on it drives the impeller (shaft + three blades, inside the slurry) and carries the status
screen. Four nucleotide canisters (teal, pink, amber, green; LED rings round their glass) feed the vat through glass
pipes. A dispensing arm comes off the head plate and down to a nozzle; drips fall into the test tube (slot 1) standing
in its holder. Front left: the intake basket with the flask of nucleotides (slot 2) and the disc reader (slot 0);
front right: the DNA rack (slots 3-6, four tubes standing).

**Embryonic Machine - long-neck micro-injector.** DNA + Petri dish + syringe -> embryo syringe. An inverted microscope
at the back: pillar, condenser arm with its lamp over the stage, objective under it, the stage on its bracket jogging
in x / z (as a stage does). The Petri dish (slot 1) lies on the stage, an embryo glows in it while the dish is there.
The neck: a stand on the right and four vertebrae on clevis joints bending over to the left, nodding together; the
head's clamp holds the syringe (slot 2) on a gimbal holder that keeps it needle-down whatever the bend, the needle
dipping into the dish. DNA rack at the back left (slot 0), output tray at the front left (slots 3-6), console at the
front right with a dial and the status screen.

**Calcification Machine - talon cradle (a bio-printer under glass).** Embryo syringe + egg -> the dinosaur's egg. A
glass case with a bone frame and an open top; the gantry beam (ridge teeth on it, a heat lamp under it) lies across
the frame. Inside, a bone pedestal with a moss nest and three talons; the egg (slot 1; then the dinosaur egg, slot 2,
as its block) turns in a titanium cup; a glowing seam rings it while an egg is in. From the beam hang, on clevis
joints, the injector arm (left: the embryo syringe, slot 0, in its clamp, the needle piercing the shell at the end of each stroke) and the
calcium sprayer (right: nozzle, white tip, calcium dust falling). The status screen lies back on a low console in
front, under the eye line into the case.

**Incubator - rib-cage hatchery with an egg turner.** Up to five eggs on peat moss -> hatched eggs. A glass case with
three bone ribs over it (back, left, right - the front stays open to the eggs) meeting at a titanium crown with a
glowing lamp. Inside, the egg turner: two bearing posts, an axle between them, the tray with its trunnions rocking
+-0.2 rad on the axle (an egg turner, as in a poultry incubator), a moss nest, the five eggs (slots 0-4) as their
blocks; two heat lamps under the roof. The thermostat tower at the right: the thermometer (mercury in glass), the dial,
the peat-moss drawer (slot 5 lies in it). The front display: five egg columns filling from the bottom (green when
hatched), the state and done lamps.

## 4. Flaw checks (`analyse.py`) and results

| | check |
|---|---|
| a floating | every box joined (gap <= 0.02 px) through other boxes to the plinth, at every phase (effects exempt) |
| b collisions | moving boxes and items: oriented-box separating-axis test of every pair whose relative pose changes, at every phase (> 0.03 px deep = a collision); glass is a shell (inside is fine, crossing is not - static boxes too); liquids may hold moving parts; designed contacts listed per machine (`machines.ALLOW`) |
| c textures | z-fighting (coplanar same-facing overlapping faces not covered by a third box), atlas slots inside 128 x 128 and not overlapping, solid faces fully opaque, no stretched textures (scale motions only on liquids / lights); 1 texel per px holds by construction (box-UV of the real size; the Java's UVs are compared with the DSL renderer's by `verify.py`) |
| d physics | liquids inside their glass at every phase; every turning part has material of its own and of its parent on its turning axis (axle / tongue / hinge / bearing) |
| e footprint | inside the block and under 22.4 px at every phase |
| f items | each slot's item (and, where a dinosaur egg can go, the egg block too) rests on something, passes into nothing, at every phase; displays have room for their bars and lamps |

**Before** - the original package (`analyse.py --reference`, 60 phases, the 12 looks): **557 findings** - a 26
floating (the extractor's drill bit and collar hang free of the drill head mid-stroke; the sequencer's spine beam,
vertebrae and ticker lights; the hybridizer's crown of claws), b 432 collisions (the extractor's hinged lid swings
into the hood posts and the drill mast; the synthesizer's paddle axle passes through the lid while it lifts; the
combinator's halo through the crystal and the gyro rings through the pipes, the cap and the pedestal; the incubator's
eggs, tray and lamps through the glass dome; the calcifier's arms through the glass case and its syringe through the
cradle and into the deck), c 26 texture problems (z-fighting, e.g. the hood ring and the drill mast), d 4
physics (rings turning about nothing, a lid with no hinge), e 69 outside the block (the 17-18 px plinths of the
sequencer, synthesizer and incubator, tanks and towers over the edge).

**First v2 draft**: 405 findings (most of them the embryonic neck swinging out of the block, square parts turning
into glass, items in each other's way, unhinged arm joints). Fixed by: clevis joints (`kit.link`) for every arm and
neck joint, turning parts sized by their corner radius, the bit's port centred on the spindle, the gimbal on bushings,
rebuilt arm geometry (shorter, clamps short of the egg, items held by their clamps), items moved off dividers and
lips, a gimbal holder for the syringe, ribs that hug the case instead of cutting its corner, the incubator display
moved in front of the case and the front rib dropped, seal rings and LED rings round shafts and glass.

**After**: **0 findings** on all eight models (120 phases), and 0 collisions when `verify.py` re-runs the test on the
Java's own poses. Remaining designed contacts (listed by `analyse.py`):

| machine | contact | why |
|---|---|---|
| extractor | bit x sample | the drill bit touches the sample's cap at the bottom of its stroke (up to 0.3 px) |
| extractor | nut x lead screw | the carriage's nut is threaded on the screw |
| hybridizer | spoke x hub | the gimbal frames' bushings turn on the ring's spokes (their pins) |
| embryonic | embryo x dish, embryo x syringe | the embryo lies in the dish; the needle reaches it |
| calcifier | syringe x egg | the needle pierces the shell at the end of the arm's stroke (up to 0.9 px) |
| incubator | axle x trunnion | the tray's trunnions turn on the axle |

## 5. In the mod

- `export.py` writes the models (`client/lab/LabMachineModels.java`: parts, boxes, motions, `item()` anchors,
  `screen()` displays, `showIf()` parts), the textures, the outlines (`lab/LabMachineShapes.java`: a full block, up to
  22 px) and the block / item models.
- `client/lab/LabMachineRenderer.java` plays the motions on the work clock (they ease in when a machine starts and
  settle when it stops), hides the conditional parts, draws the items with Minecraft's item renderer at the anchors
  (on the part chain, so they move with their trays and arms; lit by the block's light), the display (fullbright
  quads 0.03 px in front of the screen, `LabDisplay.layout`), then the glass with a render type that writes no depth
  - so the items (drawn by Minecraft after the block entities) and everything else always show behind the panes.
- `lab/LabMachineBlockEntity.java` sends the clients the slots' items, the status and each lane's progress (the
  update packet: at once when the items or the status change; when a lane passes a sixteenth of its job, at most
  every 10 ticks); the client runs the bars on between updates.
- Jade (`compat/jade/PrehistoricJadePlugin.java`): the state, each lane with its items and a progress bar (time left),
  the incubator's eggs with the sex their temperature gives, then the icons of the other inputs and the outputs; the
  generic Jade item list is switched off for the machines (the tooltip lists them itself).
