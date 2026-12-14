<div align="center">

<img src="docs/branding/banner.png" alt="Prehistoric Reborn" width="100%">

</div>

# Changelog

All notable changes to Prehistoric Reborn are listed here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses [Semantic Versioning](https://semver.org/).

Write upcoming changes under **[Unreleased]**. Alpha and beta builds (`1.5.1-beta.2`) take their release notes from
it and leave it in place; a full release (`1.5.1`) moves it into that version's section. If it is empty, the release
workflow writes the notes from the commit messages instead.

## [Unreleased]

## [3.1.0] - 2026-12-14

### Added
- **The Kairuku dances to music.** Play a disc in a jukebox and every Kairuku within 16 blocks waddles over and dances
  until the song ends. The dance is taken frame by frame from a reference dance video and fitted to the Kairuku's own
  flippers (`tools/anim_reference/kairuku_dance.py`): each flipper in turn sends a wave out along itself - the shoulder
  rising, then dropping as the tip flicks out level, the tip swinging back to lie along the body - the other half a beat
  behind, the body leaning a little and sinking slowly through three beats; the head and feet hold still. Smooth at any
  frame rate, and checked against the reference by the animation tests (`KairukuDanceTest`). Chicks dance too, and the
  whole colony dances in step. A threat, a fight, sleep or the sea ends the dance; a brooding parent stays on its egg.
  Music settles a startled Kairuku (one that ran from a footstep, a door or the spawn egg it came out of) and it comes
  over; while the song plays, small noises don't send it running - a hunter or an explosion still does. It walks to
  open ground beside the jukebox, not into the block. (Every version; `tools/qa/dance_test.py` checks it on a server,
  `--scare` with a startle first.)
- **`/prehistoricreborn perf`** (operators): how many of the mod's animals are loaded and what their pathfinding costs
  since the last `/prehistoricreborn perf reset` - searches per second, searches that waited for the per-tick budget,
  nodes per search, goals not reached, planner time, the terrain cache's hit rate. For lag reports from big packs.

- **Minecraft 26.3** for NeoForge, Fabric and Forge: every animal, the genetics lab (machines, menus and their
  animated models, also in the inventory), eggs, items, advancements, the handbook and guidebook, the creative tab
  with its sections, the venom splat and the sauropods' camera shake - the same mod as on 1.21.1, from the same
  source. Known differences on 26.3: the spawn eggs have their own drawn textures (26.x has no tinted spawn egg
  template; made from each animal's two egg colours); Jade has no Forge build for 26.3 yet (Jade is optional); on NeoForge / Forge pipes reach the lab machines through the
  loaders' new item APIs with the same slot rules as hoppers.

- **Minecraft 1.20.1** (Forge 47.2+ and Fabric with Fabric API): every animal, the genetics lab, eggs, items,
  advancements, the handbook and guidebook, Jade and JEI support - the same mod as on 1.21.1, from the same source.
  On 1.20.1 a DNA item keeps its DNA in the item's NBT (1.20.5+: an item component), and mace / armadillo references
  fall back to their nearest 1.20.1 equivalents. More Minecraft versions follow, one jar per loader for each group of compatible versions.
- The jars are now named `prehistoricreborn-<version>+mc<Minecraft versions>-<loader>.jar`, e.g.
  `prehistoricreborn-3.0.0+mc1.20.1-forge.jar` or `...+mc1.21.2-1.21.3-neoforge.jar` for a jar that runs on both.

### Changed

- **Path planner: about 10 % faster and two-thirds less garbage per search** (every version) - measured on 1,200
  searches through a forest, across a river and over open ground: 1,188 MB -> 404 MB allocated, the same paths. The
  open set is now a heap that moves a node up in place when a cheaper way to it is found (before, a copy was queued
  and the node's key changed while it was still in the queue, out of order); the moves out of a node and the
  standing spots it looks at reuse their arrays / objects instead of one new object each.

- **A much smaller download.** The textures (most of the jar) are stored as 256-colour palettes where that is
  invisible (every colour within 1 step of 255 on average) and recompressed losslessly: 174 MB of textures became
  106 MB, so the jar shrinks by about 70 MB. The JSON files go into the jar without their indentation (4.1 -> 2.6 MB,
  same content). `tools/qa/optimize_pngs.py` does it (and `--check` lists any texture not shrunk yet).
- **Performance: lighter on servers with many animals, on every loader.** The animals behave, move and look exactly
  as before; the same work is just cheaper. Path searches run about 1.3-1.7x faster (the planner's node lookups no
  longer box and mis-hash their keys), and the herds in a world share one terrain cache per dimension instead of
  each animal keeping its own (up to a couple of megabytes of memory each). An animal's eyesight scan only searches
  the part of its surroundings its view cone covers - about half the area - and skips the food-chain checks for what
  it can't see anyway. On Fabric, every entity query in the world (vanilla's entity pushing alone makes one per mob
  per tick) no longer tests every body part of every loaded animal, only those of animals whose body can reach the
  searched area. On NeoForge and Forge the mod's per-entity tick and sound hooks now run on the server only, as on
  Fabric (the client ran them for every entity and every sound to no effect), and the vanilla mob reactions skip
  the mod's own animals before their per-tick lookups.

### Fixed

- **A newly spawned animal no longer bolts from its own spawn egg** (every version). The thump of the egg (and of the
  block it is set down on) counted as a frightening noise at point blank, so prey hatched from a spawn egg ran 20 blocks
  the moment it appeared and stayed wary for half a minute. Animals now hear nothing for their first second.
- **Modded fluids: the dinosaurs no longer walk into oil, acid or molten metal** (every version). The path planner only
  knew water and lava; any other fluid read as open air, so an animal could path straight into a pool of a modded
  fluid. Now a fluid it doesn't know is never entered (it walks round it), and modpacks can say otherwise with fluid
  tags: `prehistoricreborn:dinosaur_swimmable` (like water), `dinosaur_passable` (walked through) and
  `dinosaur_dangerous` (never entered, even if also tagged water).
- **Fabric: the damage hook sees the same number as on NeoForge / Forge** (every version). It ran before armour on
  Fabric, after armour on the other loaders; now all three see the damage after armour and enchantment protection,
  before absorption hearts (a snatched player's fall protection is the same on every loader).
- **Forge: the food chain's per-entity tick runs after the entity's tick**, as on NeoForge and Fabric (Forge has only
  a start-of-tick event for single entities: the entities are noted then and handled at the end of the level's tick).
- **Path planning after a block changes next to a fence, wall or pane**: the changed block's neighbours are re-read
  too (their collision shape can change with it); before, the planner could keep the old shape for up to 3 s.
- **Lab machines: a lane that has just started moves its bar at once.** A lane starting while another one worked, or
  starting its next job, sat at 0 for a sixteenth of the job (the server now tells the clients which lanes run).

- **Vanilla animals run from the dinosaurs properly** (every version; their own speed is untouched - they flee at their
  own walking speed with vanilla's panic multipliers). Before, a cow or a horse walked right up to a Velociraptor (it
  only feared what was big enough to eat it), a stalking hunter could creep up to the touch, and the rest of a herd
  grazed on while one of them was taken. Now an animal also moves out of the way of any wild meat-eater bigger than
  itself that comes within ~7 blocks; prey notices a stalker within ~5 blocks or the moment it charges, and flees a
  hunter from up to 16 blocks (was 12); and when one bolts, the others of its kind within 10 blocks run too, seen the
  hunter or not (goats, camels and the other brain-driven animals as well).
- **Animals no longer get stuck at the edge of a river or a pond.** Almost every land animal stopped where the water
  meets a bank a block above it - the usual river - swimming or standing in the shallows against it for good. Vanilla
  lifts a mob out of the water only over a lip about half a block above its feet, the mod's own "haul out onto the
  bank" was for the strong swimmers only, an animal standing in the shallows never counted as swimming (so it never
  set off for the bank), a floating animal can't even step onto the edge of the shallows, and nothing noticed one
  that had stalled in the water on its way somewhere. Now every animal swimming or wading into a bank it can climb
  (up to about 1.6 blocks above the water) heaves itself up it until it stands on top, a big one straight onto the
  bank behind a strip of shallows too narrow to stand on; one standing about in the shallows heads for the bank after
  three seconds; the path planner knows a wading animal can climb out too (and never plans a leap from the water);
  an animal stalled in the water is noticed and tries another way; and a tall animal standing on the bottom of deep
  water no longer circles on the spot (its route's first point, at the surface above it, never counted as reached). In a test pond with banks a block above the
  water, 107 - 108 of the 109 land animals are out within a minute, most in 5 - 15 seconds, on 1.20.1, 1.21.1 and 26.3 (the
  rest: giant sauropods in a pond barely bigger than they are, still on their way out); before, almost none.
- **The spawn eggs are only in Prehistoric Reborn's own creative tab** (its sections), no longer in vanilla's Spawn
  Eggs tab too - on every Minecraft version.
- **Minecraft 26.3: every animal's personality reaches the client again** - its boldness and curiosity (body
  language, head tilts, Jade) were server-side only on 26.x, so every animal looked equally bold.
- **Minecraft 26.3: Jade shows a lab machine's progress as a bar** again (it was text), as on 1.21.1.
- **Minecraft 1.20.1: the creative tab has its panel background** as on the newer versions.
- **Hunters no longer get stuck in water chasing their prey.** The path planner only let an animal climb out of deep
  water as high as its step height, so most of them (raptors, ceratopsians, the Smilodon...) found no way up a river
  bank standing a block above the water - the usual river - and swam about at the end of the path, still locked on to
  the prey, never giving up (bobbing on the water counted as moving). Now a swimmer plans its way out onto any bank it
  can haul itself up (about 1.6 blocks above the water), wide animals slide off a bank into deep water, a hunter whose
  path runs out in the water swims straight for its prey and climbs out, it gives the chase up after 10 seconds
  without gaining on it (and swims for the shore), and the shore it picks is one it can climb.

### Build

- **Modpack test** (CI, release and `pc-check.sh`): every jar is smoke-tested again with the performance mods most
  packs ship - Lithium (Canary on Forge 1.20.1), ModernFix, FerriteCore, Krypton, wherever they exist for the loader
  and version, with their dependencies (`smoke_test.py --modpack`). It fails on a crash, a failed start, or any error
  that involves this mod.
- **The water test blocks a build and a release**, on every jar (all loaders, `tools/qa/water_all.py`). An animal fails
  if it makes no progress for 20 s after the first minute, or is still in the water after two; it is tried once more
  before it counts (a giant still wading out is given the time while it keeps moving).

- **Every published jar is smoke-tested.** Publishing rebuilds the jars with the release version; those exact jars now
  start a dedicated server each (NeoForge's mod scan included) before anything is tagged or uploaded. Before, only
  the -dev build of the same commit was tested. The GitHub release also carries `SHA256SUMS.txt`, so a server owner
  can check a copied jar with `sha256sum -c SHA256SUMS.txt`.
- **`./pc-check.sh`: the whole check on your own PC with all its cores.** It builds every Minecraft version and loader
  (several versions at once when there is memory for it - `JOBS=n ./build.sh` does that too), smoke-tests every jar
  on its own dedicated server (several at once, `smoke_test.py --jobs n`), runs the water test on every version, and
  writes `build/pc-check/REPORT.md` with every log. Under WSL it works on WSL's own disk (Gradle on /mnt/c is several
  times slower) and copies the jars and the report back.
- GitHub workflows: the runners get ~20 GB of disk freed first; two Minecraft versions build at once; Java 17 is
  installed too (1.20.1's server) and every Java setup-java installs is used instead of being downloaded again
  (`JAVA_HOME_<n>_X64` in build.sh and the smoke test); the smoke test runs three servers at once; **Release no longer
  publishes anything that fails the smoke test**; Build also runs the water test (reported, not blocking). The
  download-retry wrapper reads the per-version logs of a parallel build.
- Minecraft 26.3 Fabric: the mixin config no longer names a refmap (26.x is not remapped: Fabric warned it could not be
  read).
- `build.sh` (and the per-loader scripts) picks the Java each Minecraft version's build needs (Java 25 for 26.x, 21
  for the others): `JAVA_HOME` / `java` if it matches, `JAVA_<n>_HOME`, an installed JDK, or a Temurin JDK it downloads
  once into `~/.cache/prehistoricreborn/jdks/` - 26.x built on Java 21 failed with "requires at least JVM runtime
  version 25". Running `./gradlew` in `versions/26.3` yourself works from any Java 17+ too: its
  `gradle/gradle-daemon-jvm.properties` has Gradle run the build on Java 25, downloading it if needed.

## [3.0.0] - 2026-12-07

### Changed

- Jade tooltips are compact and never run off the screen: under the name and health an animal shows its sex and
  age ("♀ Female · Baby ⌛4:20"), who owns it (with saddled / staying) and its one or two most pressing states (a
  hunt, a danger first). Hold Jade's detail key (Shift) for the rest: colours, genes, herd sizes, horns, the hunt's
  tactic and every other state - short facts packed on one row, every row wrapped at 180 px, at most 8 rows. The
  same layout for all 125 animals; the wording is shorter throughout. Eggs show one row ("Cracked 1/3 · hatches in
  ~9 min"); the incubator one row per egg (icon, sex, progress bar), egg names and a machine's inputs with Shift.
- **Version 2.0.0** (was 1.6.0 in development): everything since 1.5.0 - 33 new animals (125 in all), the new
  handbook, sea mounts, the shoulder-pet Pterodactylus, advancements, footsteps, flight and many fixes.
- The Paleontologist's Handbook is a new book: a hand-painted field journal (576 x 320, scaled to the window) with a
  tab for each group of animals and one for the genetics lab. Each group opens a photo index; each of the 125 animals
  has a profile spread (photo - click it for a big picture -, diet, era and place, health / attack / armour / speed,
  drops, facts, a sketch to scale beside a player, a line of field notes), an abilities page, its skins and how to
  tame it, its DNA formula (the parents' eggs, the tier, why those genes, what its DNA makes) and reproduction, and
  the full old chapter text. Ribbons at the foot: a stamp page (hatched / tamed, from your advancements) and a search.
  Art, pictures and data are generated by tools/guidebook (art.py, gen.py; preview.py renders and checks every page).
- The handbook is for players only: the "For Operators" tab and its commands chapter are gone (the commands are in
  docs/GENETICS_LAB.md), and the animal chapters no longer talk about config switches, the mobGriefing rule or
  datapack tags - they describe what you see in the world (those settings are explained in the config file's comments).
- **Quieter, more realistic animals.** Every animal is mostly quiet now: an idle call every ~25 s for small pets and
  plant-eaters, ~37 s for the bigger plant-eaters, ~47 s for hunters and ~54 s for sauropods (babies a little more
  often), at a modest volume for their size. Hunters and sauropods mostly breathe, growl or rumble low between calls;
  roars and loud calls come when they hunt, are threatened or hurt, raise the alarm or call the herd. In a herd the
  calls get rarer the more animals are near, and one that has just heard a herd-mate call keeps quiet. The sauropods'
  herd song comes every few minutes with a few voices answering (not the whole herd), hadrosaur and mammoth contact
  calls every minute or two, the frogs' night chorus with a few answers, a migrating Camarasaurus column one call
  at a time. tools/sound_tools/audit_chatter.py measures every animal's calls a minute (idle, grazing, resting, a
  herd of 10, asleep).

### Fixed

- Animals no longer call on every mouthful: eating, chewing, drinking, sniffing, yawning, nuzzling, nudging eggs and
  the other idle actions make no voice sound (the Lystrosaurus grunted ~85 times a minute while grazing; every animal
  rumbled when it nuzzled or nudged its eggs). A soft crunch or sniff is still heard, quietly.
- 56 animals dropped nothing when killed (most of the sauropods, ceratopsians, duckbills, big hunters, pterosaurs,
  Ice Age mammals and sea monsters): they now drop meat, bones and hide sized to the animal, like the others - a
  Mammoth some wool, an Ankylosaurus armadillo scutes, the sea monsters fish (tools/loot/entity_loot.py).
- A server crash when a tamed pet carrying an item lost its owner (logged out, changed dimension); a server crash (on
  every load) in a DNA Extractor whose output was nearly full; a crash in the Microraptor's roosting.
- Animals stuck for good: an Allosaurus whose hatchet bite was interrupted never attacked again; a flipped
  Ankylosaurus kept being hit could never right itself; contests, duels and bluffs with a partner that was gone
  (Elasmotherium, Arsinoitherium, Chasmosaurus, Paraceratherium, the sparring herbivores) blocked the next one; a
  Chilesaurus bluff that never ended; a Nigersaurus left "mowing"; pathfinding that started again after being stopped.
- Sweeping blows (tail whips, stomps, the Patagotitan's shockwave, sauropod trampling) no longer hit the animal's own
  owner or their pets.
- Follow-up bites that did nothing (the target was still in its hurt cooldown): the Coelurus' gulp, the ambush bites
  of the Deinosuchus, Dimetrodon and Herrerasaurus.
- Small animals could never reach water to drink; the Troodon's predator alarm never went off; the Kairuku always
  thought it had food for its chick; the Dilophosaurus' spit hit its own kind's body parts; the Pteranodon's colony
  never answered a call when it was hit; a Quetzalcoatlus kept attacking a flier it had given up on; a Carnotaurus
  forgot its partner whenever that partner was in an unloaded chunk; the Titanis' calls ran ten times too slow.
- The sauropods' landing shake could spin the camera after changing worlds; the incubator's temperature sliders
  stole item drags; laid eggs in water weren't waterlogged and a broken egg's genes were never cleared; a flier that
  killed a player ate the player's dropped meat; the targeting laser could stop locking on; a tamed mount followed
  its owner into another dimension; on Forge, pipes kept inserting into a broken lab machine.
- Missing pieces: the Stygimoloch's arms floated a fraction off its body; a few tiny faces (claw tips, the back of the
  pterosaurs' heads, the Tarbosaurus' nostril) were left unpainted black; the Utahraptor's glow pass drew hundreds of
  parts it didn't need to.
- With mobGriefing off, wild Oviraptors still broke turtle nests and other dinosaurs' egg blocks.
- A badly hurt tamed animal cornered by its own owner turned on them; with the food chain switched off, tamed
  animals could attack their owner's other pets.
- The lab advancements (Ancient Code, Proofreading, Double Helix, Spliced, Shell Game, Perfect Specimen) were not
  granted when the output was shift-clicked out of the machine.
- Advancements that could never be earned: Breeding Program and Gentle Giants (breeding lays an egg, so vanilla's
  breeding trigger never fired; the Animals Bred statistic didn't count either), and Menagerie (taming a Pterodactylus
  didn't count as taming).
- A stampeding hadrosaur herd no longer bowls over the player its members imprinted on, or that player's pets.

### Changed

- **Lab machines rebuilt as working equipment** (the lab_redesign look kept: mossy basalt, fossil bone, titanium,
  teal / amber glow). Each is one block (16 x 16, at most 1.4 blocks tall) and every moving part is carried by an
  axle, a bearing, a clevis joint, a hinge or a rail: the extractor's drill rides a lead-screw column into a glass
  hood, the sequencer reads three helixes, the combinator / hybridizer turns a crystal, a gyro ring and a gimbal on a
  spindle, the synthesizer is a bioreactor with an impeller and a dispensing arm, the embryonic machine a microscope
  with a long-neck micro-injector, the calcification machine a talon cradle under a gantry, the incubator rocks its
  eggs on an egg-turner tray. Eight models replace the twelve looks. Design notes and the research behind them:
  `tools/lab_art/lab_redesign/DESIGN.md`.

### Added

- **Every land animal swims.** Water is no longer a wall: a land animal wades in and swims across at a reduced speed
  (like Minecraft's mobs), its own swimming animation for its body plan (theropod, quadruped, hadrosaur, sauropod,
  cat...), floating at the hips; the giants wade where they can touch the bottom; none lingers in the water.
  Config `[swimming] landAnimalsSwim`, `landAnimalSpeed`.
- **Footsteps you can hear coming.** Every heavy-footed animal now has 8 footfall variants instead of 4, played at
  the foot that comes down (so the sound tells you where it is and which way it's moving) and layered by distance:
  the crisp step and the ground under it close by; from far off only a deep, dull boom (a new far layer, heard up to
  ~70 blocks for a big animal, ~160 for a giant). The giants (the T. rex and its kind, the sauropods...) hit with a
  sub-bass thud, and close by the ground trembles under you and still water ripples with each step.
- **Flight reworked.** The pterosaurs bank into their turns, pitch with their climb and descent, beat their wings
  with a fast downstroke and a slow recovery (big wings beat slowly), flex them as they glide, weave in curves rather
  than flying ruler-straight, and fly in flap-and-glide bouts. They spend most of their time on the wing (config
  `[flying_mounts] airborneTime`), and a wild one that a player walks up to takes off: a bold hunter climbs, circles
  and comes back down at them out of the sky in two or three stooping passes; the rest fly off (`takeOffWhenApproached`).
- **Advancements** - five tabs, 57 in all: **Genetics** (from the first blood sample through every lab step to the
  first hatchling, the hybrids, a perfect disc, and hatching all 125 animals), **The Lab** (building each machine in
  the order of the chain, the whole lab, the Targeting Laser and the Raptor Clicker), **Taming** (imprinting, the
  Velociraptor, every small pet, riding every ground mount), **Flight** (taming a flier, taking off, flying the
  Quetzalcoatlus, above the clouds, every flying mount - and being snatched up) and **The Wild** (surviving a T. rex,
  defeating the apex predators, sea monsters, breeding). Made by `tools/advancements/gen.py`.
- **Tame and ride the big pterosaurs.** The Quetzalcoatlus (meat), the Tropeognathus and the Moganopterus (fish) can
  be tamed like the Pteranodon - hand-feed a wild adult until it trusts you (a youngster takes one meal) - then sit /
  follow, and with a saddle (drawn on its back) ride and fly them with the Pteranodon's controls. A hatchling bonds
  with the player beside it when it hatches. A tamed one flies after you when you get far ahead and defends you;
  Jade shows who tamed it, its saddle and its flight stamina. Config `[flying_mounts]`.
- **Five new animals (1.6.0, batch 1)** - each with its own model, colour schemes, sounds (made from its closest
  relatives' recordings), egg, lab formula, handbook chapter, Jade info and config section:
  - **Utahraptor** (Velociraptor + Horse + Wolf; 5 skins + a saddle): the biggest raptor - a family pack whose pounce
    PINS prey under its sickle claws, drawn to trapped animals. Imprints on whoever hatches it; hand-feed it raw beef to
    tame it, then saddle and ride it (the jump key pounces at what you look at).
  - **Stygimoloch** (Pachycephalosaurus + Goat + Rabbit; 4 skins): the little dome-head with a crown of horns -
    everything of the Pachycephalosaurus, plus a ram that makes you bleed, a charge that bowls everything over, a
    restless streak that rams its way out of weak pens, and a crown display.
  - **Brontosaurus** (Apatosaurus + Camel + Goat; 5 skins): the "thunder lizard" - everything of the Apatosaurus, plus
    a THUNDER STOMP shockwave, a sideways neck slam, neck-sparring males and a far-carrying infrasound rumble.
  - **Tarbosaurus** (T. rex + Wolf + Sniffer; 5 coats + juvenile): the T. rex's Asian cousin - a LOCKING BITE that
    holds you in its jaws and breaks bone, a nose that smells you out in the dark or invisible and follows blood trails,
    a feud with the T. rex, and it feeds its young.
  - **Iguanodon** (Parasaurolophus + Horse + Armadillo; 5 skins): thumb-spike stabs that bleed and knock shields aside;
    a herd of three or more STANDS TOGETHER against a predator; the herd treks to new nesting grounds.
- Pachycephalosaurus, Apatosaurus and T. rex now only pair, team up and hold contests with their own species (so their
  new cousins don't mix in).
- **Twenty-eight new animals (1.6.0, batch 2): 125 in all** - each with its own model, colour schemes, sounds (made
  from its closest relatives' recordings), egg, lab formula, handbook chapter, Jade info and config section:
  - Hunters:
    - **Moros intrepidus** (T. rex + Horse + Fox; 5 coats + juvenile): the small, long-legged early tyrant - SPRINT
      BURSTS, a harrier whose pack runs its quarry into the ground, hit-and-run bites, and a STOWAWAY that lies low in
      empty boats and minecarts and bursts out at whoever climbs in.
    - **Megalosaurus** (Allosaurus + Polar Bear + Salmon; 5 skins, one of them the 1854 Crystal Palace statue's): the
      first dinosaur ever named - lies in wait at the water's edge and LUNGES FROM THE BANK, rakes with thumb claws that
      bleed, and scavenges meat lying about.
    - **Abelisaurus** (Majungasaurus + Goat + Armadillo; 5 skins): the HEAD-SLAM COMBO (a ram that leaves you reeling,
      the bite straight after), rending bites that bleed, an armoured skull that turns blows from the front.
    - **Monolophosaurus** (Dilophosaurus + Parrot + Salmon; 5 skins): the crest display, a booming crest call that
      brings its mate, hunting in pairs, fishing in lakes.
    - **Becklespinax** (Metriacanthosaurus + Strider + Goat; 5 skins): a SAIL DISPLAY that makes smaller hunters back
      down, a sun-warmed sail (it basks; sluggish in the cold), sail duels between rivals.
    - **Atrociraptor** (Velociraptor + Wolf + Ocelot; 5 colour schemes): Jurassic World Dominion's attack raptor -
      hunts whatever your TARGETING LASER marks (below), leaps up to 5 blocks onto roofs and walls after its quarry, runs
      down riders and can knock them off, lies in wait in cover.
    - **Pyroraptor** (Velociraptor + Polar Bear + Parrot; 5 colour schemes): Dominion's feathered diving raptor - swims
      as fast as it runs, hears footsteps on the ice above and BURSTS UP THROUGH IT, strikes from below, the feather
      display, cold-hardy.
    - **Elaphrosaurus** (Gallimimus + Horse + Fox; 4 skins): the fastest runner in the mod (it outruns a horse), the
      nimble dodge (arrows, lunges), snatches food off the ground and out of your hand.
    - **Stenonychosaurus** (Troodon + Parrot + Fox; 4 skins + the dinosauroid): the big-brained troodontid - CLEVER
      HANDS (fence gates, trapdoors, doors, the lever beside an iron door), mimics the calls it hears and lures its prey
      with them, sees the invisible at night; tameable like the Troodon.
  - Plant-eaters:
    - **Torosaurus** (Triceratops + Goat + Turtle; 5 skins): the biggest skull of any land animal - the GREAT FRILL
      DISPLAY faces smaller hunters down, the frill shields it from the front, the herd ring round the calves, and a
      lone one walks with the Triceratops herds as their elder.
    - **Nasutoceratops** (Triceratops + Cow + Sniffer; 5 skins): the LONGHORN HOOK flings everything in front of it, a
      bull's temper, a KEEN NOSE that smells hunters through walls (even one lying in wait) and snorts the alarm to every
      plant-eater round about.
    - **Pachyrhinosaurus** (Styracosaurus + Goat + Polar Bear; 5 skins): the BOSS RAM hurls you back dazed and smashes
      through ice; never freezes, scrapes the snow off the grass, migrates with its herd, and males shove boss to boss to
      lead it.
    - **Kentrosaurus** (Stegosaurus + Pufferfish + Fox; 5 skins): the fastest tail of any stegosaur - a lash that breaks
      bones and comes back the other way - spikes that stab whatever bites it from the side or behind, the tail stance
      and the warning rattle.
    - **Aquilops** (Protoceratops + Parrot + Rabbit; 5 skins), a pet: the raven-sized "eagle face" - digs itself into
      the ground when danger comes, beak nips that bleed, and a tamed one WATCHES YOUR BACK (a monster creeping up gets a
      squawk and glows).
    - **Heterodontosaurus** (Hypsilophodon + Fox + Armadillo; 4 skins), a pet: the tusked little omnivore - the tusk
      display and a bleeding tusk bite, snaps up silverfish and endermites and eats eggs, dives into a BURROW and
      vanishes.
    - **Lesothosaurus** (Hypsilophodon + Rabbit + Parrot; 4 skins), a pet: the tiny flock runner - its SENTINEL warns
      every plant-eater about, it bolts with a burst of speed, and the flock sleeps out the midday heat in hot country.
    - **Plateosaurus** (Mussaurus + Camel + Panda; 5 skins): the best-known early dinosaur - the herd TREKS TO WATER,
      pulls branches down with its thumb claws, turns on its old enemy the Postosuchus, and sometimes gets MIRED in mud.
    - **Ouranosaurus** (Iguanodon + Camel + Strider; 5 skins): the sail-backed iguanodont - the sail display, basking
      in the morning sun, built for the desert (needs little water), territorial pairs.
    - **Amargasaurus** (Diplodocus + Pufferfish + Goat; 5 skins): the SPINE RATTLE warns predators off, the spines stab
      whatever strikes at its neck and are driven up into an enemy in front (the spine thrust); males display them.
    - **Shunosaurus** (Camarasaurus + Armadillo + Panda; 4 skins): a SPIKED TAIL CLUB that breaks bones and bleeds, the
      club stance, the warning swing, club contests between males.
    - **Alamosaurus** (Patagotitan + Armadillo + Camel; 5 skins): the last North American titanosaur - an
      ARMOURED BACK that turns bites and arrows, the T. rex's old foe, the SHIELD WALL before the calves, and a carcass
      that brings every meat-eater for 96 blocks.
    - **Titanosaurus** (Patagotitan + Ravager + Sniffer; 5 skins): the namesake titanosaur and ARK's WALKING BASE
      (below); the crushing tread; too big to bother with small attackers.
  - In the sea:
    - **Plesiosaurus** (Mosasaurus + Turtle + Llama; 4 colour schemes): a gentle SEA MOUNT (below) - the neck strike
      catches fish and passes them to its rider, stomach stones for ballast (feed it gravel to dive deeper), and at dusk
      it raises its neck out of the water: the Loch Ness pose.
    - **Ichthyosaurus** (Mosasaurus + Dolphin + Glow Squid; 5 colour schemes): the fastest SEA MOUNT - it leaps clear of
      the water and porpoises, bow-rides beside boats, dives deep with its huge eyes (its rider sees in the dark under
      water) and gives birth tail first.
    - **Liopleurodon** (Plesiosaurus + Wolf + Polar Bear; 5 colour schemes): the wild apex pliosaur - smells prey
      through the water out of sight, strikes from the deep, LUNGES ONTO THE BEACH, drags its catch under and
      twist-feeds; it hunts the sea mounts. The Walking with Dinosaurs giant by a config switch; name one "Magical
      Liopleurodon".
    - **Nothosaurus** (Plesiosaurus + Axolotl + Fox; 4 colour schemes + a juvenile coat), a pet: the seal-like Triassic
      shore reptile - waddles on land, flies through the water, fishes and BRINGS YOU PART OF ITS CATCH, hauls out to
      bask, barks.
  - In the air: **Pterodactylus** (Dimorphodon + Parrot + Dolphin; 4 colour schemes + the flaplings' coat): the first
    pterosaur ever named, as a SHOULDER PET (below).
  - The other: **Lystrosaurus** (Dimetrodon + Pig + Armadillo; 5 skins), a pet synapsid: the survivor of the Great
    Dying - sleeps sunk in a den it digs, shrugs off poison, wither and heat and once a day survives a killing blow,
    eats almost anything green, a bite that holds on; groom a tamed one with a brush and you learn faster (+35 % XP).
- **Sea mounts** (the Plesiosaurus and the Ichthyosaurus): tame one by hand-feeding it raw fish or ink sacs until it
  trusts you (a youngster takes one meal; a hatchling imprints on whoever hatches it), then sit / follow it, and with a
  saddle ride it under water - look where to swim (down to dive, up to surface), sprint to swim hard (stamina), jump
  for a surge (the Ichthyosaurus leaps clear of the water), sneak to get off (near the shore it puts you on land). The
  action bar shows its stamina and breath; it carries you up to breathe. A new advancement, "Ride the Waves" (57 in
  all).
- **The shoulder-pet Pterodactylus**: a hatchling bonds with whoever hatches it (a youngster is won with a fish, a wild
  adult with several). Sneak + right-click puts it on your shoulder; it flies alongside you, circles overhead and lands
  beside you to rest, SCOUTS for monsters within 24 blocks (a warning cry, and they glow), now and then flies off to
  fish and brings you a cod or a salmon, and defends you.
- **The Titanosaurus walking base**: hand-feed a grown one and it trusts you; sneak with an empty hand to climb aboard -
  up to four players ride along on its back (it takes no orders). Small creatures under its feet are trampled.
- **The Atrociraptor laser hunt**: hold use with the Targeting Laser and every Atrociraptor imprinted on you within 64
  blocks stops, shrieks and watches the red dot; lock it on a creature and they hunt it relentlessly - always knowing
  where it is, ignoring everything else, never retreating - until it dies or the hunt times out (aim again, or use the
  Raptor Clicker, to call them off). Config: wild ones answer anyone's laser (off by default).
- The Velociraptor, Triceratops, Styracosaurus, Stegosaurus, Iguanodon, Mussaurus, Diplodocus, Camarasaurus,
  Patagotitan, Troodon, Dimorphodon and Mosasaurus now only pack, flock, herd, pair and defend calves with their own
  species (so their new cousins don't mix in).
- **For modders: `tools/new_species`.** One JSON spec per animal generates every shared registration (entities, items,
  egg blocks, sounds, creative tabs, attributes, spawn rules, layers and renderers, handbook chapters, formulas,
  reproduction, entity tags, the swim and food-chain harness lists); everything else is one file or folder per animal
  (its config section in `config/species`, its words in `tools/lab_art/species`, its sounds in
  `tools/sound_tools/species`, its harness in `tools/anim_harness/species`), so many animals can be added in parallel
  branches and merged without conflicts. The workflow is in `tools/new_species/README.md`.

- **Fabric and Forge versions.** Prehistoric Reborn now comes for **NeoForge** (21.1.1+), **Fabric** (Loader 0.16+,
  with Fabric API) and **Forge** (52.1+), one jar per loader for Minecraft 1.21.1:
  `prehistoricreborn-mc1.21.1-<version>-<loader>.jar`. Everything is the same on all three: the animals and their
  behaviour, the genetics lab, the creative tab with its collapsible sections, the HUD and camera effects, JEI and
  Jade support (optional) and hopper automation of the lab machines.
- **No extra mods needed.** The mod has its own config code, so NeoForge and Forge need nothing else and Fabric only
  Fabric API (no Forge Config API Port). The config files are the same on every loader,
  `config/prehistoricreborn-common.toml` and `-client.toml` (existing NeoForge files keep working), and are reloaded
  when you save them; a value out of range is reset and a broken file is kept as `.bak`.
- **See what is inside the lab machines.** Every machine shows its slots' real items where they belong (the sample in
  the extractor's clamp, discs in readers and crates, the Petri dish on the stage, the syringe in the injector's
  clamp, the egg in the cradle, the eggs on the incubator's tray...), moving with the part that holds them.
- **Status displays.** Each machine has a live screen: a progress bar per lane (five egg columns on the incubator)
  and lamps for working (green), waiting or blocked (amber / red) and done. The block entity syncs items, status and
  progress (on change; progress every sixteenth of a job, throttled) and the bars run on smoothly in between.
- **Jade shows what is in a lab machine:** each lane with its items and a progress bar with the time left, then the
  icons of the other inputs and of the outputs.
- `tools/lab_art/lab_redesign/analyse.py`: flaw checks of the machine models over their whole loop - floating parts,
  moving-part collisions (glass as a shell), z-fighting and texture problems, unsupported turning parts, liquids
  outside their glass, footprint, room for the items (0 findings; the original package had 557).

### Build

- Builds no longer fail when Maven Central rate-limits GitHub's runners ("429 Too Many Requests"): Google's mirror
  of Maven Central is tried first, Gradle retries downloads longer, and CI re-runs the build (up to 3 tries) when
  the failure was a download, not the code (`tools/release/build_with_retry.sh`).
- `neoforge-build.sh`, `fabric-build.sh`, `forge-build.sh`: build one loader (they run `build.sh
  -Penabled_loaders=<loader>`; any other arguments pass through).
- **One folder per Minecraft version.** The code is laid out for more Minecraft versions: `mod.properties` (the mod's
  id, name and version), `shared/resources` (textures, models, sounds and data, shared by every version) and
  `versions/<minecraft>/` with `common/` and one module per loader. `./build.sh` builds every version and loader into
  `build/release/`. See `docs/MULTILOADER.md`.
- GitHub Actions updated (checkout v7, setup-java v6, upload-artifact v7, download-artifact v8). Dependabot removed.
- **Releases for every loader, with a choice of channel.** Every push to `main` builds and checks all jars (one per
  Minecraft version and loader, named `prehistoricreborn-mc1.21.1-1.5.1-beta.3-neoforge.jar`). To publish, run the
  Release workflow on GitHub and pick `alpha`, `beta` or `release` from the dropdown (no approval gates, so no red
  crosses on the repository page). The chosen channel gets the next number from the git tags
  (`1.5.1-alpha.N`, `1.5.1-beta.N`, `1.5.1`), one tag, one GitHub release with all the jars and an upload of every
  jar to CurseForge (Modrinth optional). Other branches and pull requests build every jar as a download. Setup and
  details: `docs/RELEASING.md`; scripts: `tools/release/` (`version.py plan`, `publish.py`, `dry_run.py`, tests).

## [1.5.0] - 2026-12-04

### Added

- **Redesigned genetics lab.** All seven machines (12 looks) rebuilt from the lab redesign: the amber specimen drill, the triple-helix sequencer, the twin-tank combinator and tri-strand hybridizer, the nucleotide brewing vat, the long-neck embryonic injector (with petri dish / test tubes), the talon cradle calcifier and the rib-cage incubator with its five eggs. New models, textures, glow layers, block outlines and animations (4.8 s loops that run while a machine works and settle when it stops), generated by `tools/lab_art/lab_redesign/export.py`.
- `tools/qa/check_sides.py`: fails the build on client-only code reachable on a dedicated server, and on broken data-pack JSON.
- A client config file (`prehistoricreborn-client.toml`) for visual-only settings (the Dilophosaurus venom splat).
- **Something to eat for every animal.** All 92 animals have at least one vanilla food source (plants, prey, fish, insects), and the food-chain check now verifies it per animal (`tools/foodchain_check/FoodSources.java`). Hatchlings of hunters share their parents' kills; grass under thin snow counts as grazing; the Spinosaurus and the six fishing pterosaurs eat raw fish lying about or held out. README: "What every animal eats" table.
- **43 new animals - 92 in all.** By group:
  - Lab-made hybrids: Spinoraptor, Ankylodocus and Raphus rex.
  - Carnivores: Carcharodontosaurus, Metriacanthosaurus, Majungasaurus, Rugops, Proceratosaurus, Guanlong, Coelurus,
    Alvarezsaurus, Achillobator, Segisaurus and Troodon.
  - Omnivores: Ornithomimus.
  - Herbivores: Chasmosaurus, Vectipelta, Othnielia, Leaellynasaura, Chilesaurus, Mussaurus, Maiasaura and Patagotitan.
  - Prehistoric birds: Titanis, Dodo and Kairuku.
  - Flying reptiles (pterosaurs): Zhenyuanopterus, Moganopterus, Tropeognathus, Ludodactylus and Cearadactylus.
  - Sea creatures: Livyatan.
  - Mammals: Hyaenodon, Woolly Mammoth, Elasmotherium, Paraceratherium, Arsinoitherium, Deinotherium, Megatherium and
    Leptictidium.
  - Other reptiles and an amphibian: Deinosuchus, Postosuchus and Beelzebufo.
  Each has its own entry below. Three of them are ridden on the new **ground-mount framework** (`entity/mount`:
  `GroundMount`, `RiddenWalk`, `WalkMountProfile`, `SeatDrop`): the Woolly Mammoth, the Elasmotherium and the
  Paraceratherium; six are new pets (Segisaurus, Troodon, Othnielia, Leaellynasaura, Dodo, Leptictidium).
- **The Elasmotherium and the Paraceratherium are rideable** - ground mounts on the Mammoth's framework
  (`entity/mount`: `GroundMount`, `RiddenWalk`, `WalkMountProfile`), so there are now three. Each keeps its own taming
  (the imprinted friend's hand-feeding: trust / bond) and its own stay / follow orders; a tamed adult takes a vanilla
  saddle (shears take it off; it drops on death), shown on the model (a new `saddle` part, painted in all four skins;
  its UVs packed after the rest so no other part's UVs moved - `PACK_LAST` in build.py).
  - **Elasmotherium**: one seat; a brisk walk, the sprint key a fast GALLOP that bowls small mobs aside; the jump key
    launches its own HORN CHARGE (`ElasmotheriumCharge`) where the rider looks - the snort, the rush with momentum and
    little turning, the gore that never touches its rider, its owner or their animals.
  - **Paraceratherium**: two seats (a passenger climbs on behind), ~5 blocks up; a slow, powerful walk, steps up 2
    blocks, the sprint key a heavy trot that shoulders small mobs aside; the jump key - a tap: the rearing STOMP; held
    over half: the hind KICK at what is behind it, or the NECK SWING if nothing is. Its blows now never hit its
    riders or its owner.
  - The riders sink with the saddle as the gait carries the body lower (`entity/mount/SeatDrop`: per-species tables
    measured on the models), so they don't float above it at a gallop or trot. The Woolly Mammoth now has its own table
    too (MammothHarness checks its ridden walk and charge with `RideCheck`: before, its rider floated up to 0.5 blocks
    above the saddle in the charge).
  - Riders of all three now get off **beside** the animal onto the ground (`RiddenWalk#dismountSpot`, as a horse lets
    its rider down) instead of being dropped from the top of its 3-5 block tall back.
  - The Elasmotherium's charge (wild or ridden) no longer gores its owner's other tamed animals, as the Mammoth's and
    the Paraceratherium's blows already spared them.
  - Config `riding` and `chargeKnockAside` in `[elasmotherium]` and `[paraceratherium]`; Jade shows "Saddled"; the
    handbook chapters and README sections describe the riding; ridden states in ElasmoHarness and ParacerHarness, with a
    new check (`RideCheck`): the drawn seat stays within 0.15 blocks of where the rider is put in every ridden phase.

- **Titanis** (*Titanis walleri*, the North American terror bird of the Pliocene / early Pleistocene of Florida and
  Texas; Walking with Beasts' "Sabre Tooth" terror birds, ARK's Terror Bird, Carnivores: Ice Age): a flightless
  predatory bird ~2 m tall on the biped rig built as a bird (the crown ~1.95 blocks up, hips ~1.06) - one of the largest
  skulls of any bird with a huge hooked beak, a nuchal crest, a long S-curved neck, a short deep feathered body with a
  fan of tail plumes, small clawed wings, long scaly legs with a raised, hooked toe claw. A wild carnivore that attacks
  players on sight and one of the fastest runners (speed 0.40). The hatchet: flurries of 2-4 downward beak strikes, each
  15 % harder, a raised shield knocked aside, then attack and retreat (it skips back and circles); small prey seized in
  the beak, slammed against the ground twice and swallowed whole; a talon kick; ambush from long grass (the first strike
  x1.6); pairs hunt together - one whistles and flushes, its partner runs wide to the far side of the quarry and lies in
  ambush; whistling contact calls; a crest-and-wing display with beak clacking; it drives smaller predators off their
  kills and eats them; dust baths. Four colour schemes: Seriema, Flecked, Sabre Tooth (Walking with Beasts), Display
  morph. Formula Chicken + Wolf + Ravager (stage 1). Every sound from its own library recordings (the whistling call,
  the display screech, the strike, the beak clack and the chick's peeps derived from them). Config `[titanis]`;
  `TitanisPoser` (the folded wings, the hatchet strike, the sprint, low in the grass, the display); `TitanisPlanGoal`;
  `TitanisHarness` / `TitanisSlipTest` in the anim harness, also in the leap harness.

- **Deinosuchus** (the "terror crocodile", a giant alligatoroid of the Late Cretaceous Western Interior Seaway coasts;
  Jurassic World Evolution 3's lurker with the death roll, The Isle's grab-and-drown ambusher): not a dinosaur - ~12.5
  blocks (~10.5 m) from snout to tail on the quadruped rig laid out as a crocodile, with the bulbous snout tip, thick
  teeth (blunt crushers at the back) and big pitted hemispherical osteoderms. It attacks players on sight; slow on land,
  1.8x as fast in the water (a `SwimProfile`, free dives). Lies in wait in the water with only its eyes and nostrils out
  (nearly invisible: its own `isSeenBy`), lunges at what comes to the water's edge; seizes what it can hold, drags it to
  and under the water (the prey drowns) and DEATH-ROLLS (the renderer spins the body; nausea); a shell-crushing bite
  (through armour, armour worn, shields cracked, turtles and armoured dinosaurs crushed); basks agape on sunny banks;
  bellows in the morning and at rivals - the water dances on its back, a jaw slap, others answer; the female heaps a
  nest mound (moss and ferns, nothing replaced) and guards it, hatchlings chirp and their cries bring the family, the
  mother carries hatchlings to the water in her jaws; it fishes. Four hides: Olive, Dark Swamp, Muddy Brown,
  Estuarine. Formula Turtle + Hoglin + Cod. Every sound from its own seven library recordings (the bellow, hiss, growl,
  hatchling chirps and jaw slap derived from them). Config `[deinosuchus]`; `DeinosuchusPoser` (the high walk, the belly
  crawl, lying flat, the gape, lying in wait, the bellow, the hiss, the jaw hold, the death roll's tucked legs, carrying
  a hatchling); `DeinosuchusHarness` in the anim harness (feet planted, the crawl's soles on the ground, nothing in the
  ground). `SwimController#paused` also stands aside while it drags prey under.

- **Postosuchus** (*Postosuchus kirkpatricki*, the rauisuchian - a croc-line archosaur, not a dinosaur - that was the top
  predator of the Late Triassic of Texas and Arizona; Walking with Dinosaurs' "New Blood"): ~4.5 blocks long, ~1.15
  at the hips, on the quadruped rig laid out pillar-erect (the fore legs ~64 % of the hind, the back sloping down to the
  shoulders), with a big, deep skull lined with serrated dagger teeth and hooked fangs and two rows of keeled osteoderms
  down the neck, back and tail. It attacks players on sight (inside its scent-marked territory after a rearing threat
  display); REARS UP ON ITS HIND LEGS (threat display, dominance fights, looking over cover - the hind feet planted);
  ambushes from cover (the first bite x1.5); bites, grabs and SHAKES prey up to its own size and flings it aside
  (players are shaken and thrown); picks the straggler of a herd; drives off packs of small hunters (Compsognathus,
  Coelurus, Segisaurus, wolves, foxes) from itself and its kill; scent-marks trees, logs and rocks (strangers keep out
  or overmark, the owner comes to fight); dominance fights between rivals that never go to the death; and in a drought
  - thirsty in the open sun of a hot, dry land - it pants, searches 40 blocks for water and, finding none, weakens and
  dies of thirst and heat. Swims like a crocodile; lays eggs. Four skins: New Blood (Walking with Dinosaurs), Chinle,
  Shadow, Savage Strike (Jurassic World). Formula Deinosuchus + Wolf + Horse (stage 2). The library has only five
  Postosuchus recordings (attack, call x2, death x2): every other sound - growls, the dominance growl, the hiss, hurt
  cries, hatchling chirps, breathing - is derived from them. Config `[postosuchus]`; `PostosuchusPoser` (rearing baked
  into the rest pose, the threat display, the roar, grab and shake, the ambush burst, the dominance shove, scent
  marking, panting, the stalk); `PostoHarness` in the anim harness (feet planted, the hind feet fixed while reared,
  nothing in the ground) and a swim case.

- **Dodo** (*Raphus cucullatus*, the flightless giant pigeon of Mauritius; Savery's "Edwards's Dodo", Ice Age, ARK): a
  small pet bird on the shared pet code - ~0.7 blocks tall, a plump ball of plumage, a bare face and the huge hooked
  beak, stubby wings, the curly tail tuft, stout yellow legs; its own model on the biped rig (`geometry_dodo.py`,
  `build.py dodo_skin`) with `DodoPoser` (the waddle and head-bob, the wing-flap display, the clumsy stumble, the beak
  tucked in asleep). Fearless of players (it comes to look, pecks back if hit), runs clumsily from real hunters and
  trips over its own feet, mad about melons (the flock rushes and squabbles over every slice; a wild one pecks melon
  blocks to pieces), forages fruit, berries and seeds. Easily tamed with melon slices; a tamed, hand-fed hen lays
  eggs; the pet is the **dodo-tree gardener** - it picks up seeds, saplings, carrots and potatoes near you and plants
  them (crops in empty farmland, saplings on open ground), and they sprout at once. One big white egg in a grass nest.
  Lab formula Chicken + Parrot + Pig (stage 1). Four skins: Savery, Mauritius, Reunion (the white dodo), Ice Age. Voice
  only from its own recordings (happy honk, alarm squawk, honk-hiss, peck and chick derived). Config `[dodo]`.
- **Beelzebufo** (*Beelzebufo ampinga*, the "devil frog" of the Late Cretaceous of Madagascar - the biggest frog known;
  Prehistoric Planet's frog that swallows a Masiakasaurus hatchling, ARK's insect-eater): an amphibian (not a dinosaur),
  ~0.8 blocks across and ~1.1 long, a round horned frog with a huge Pac-Man mouth, a bony head shield and horned
  eyelids, on the quadruped rig with its own body plan on top. It crawls and HOPS (feet planted at every touch-down),
  leaps gaps and its prey, and swims with the frog kick (faster in the water). The ambush: it buries itself in mud,
  earth or a pond's shallows up to its eyes (unseen beyond 3 blocks), wriggles its toes to LURE small animals and
  strikes from the mud; stepping on it gets you bitten. It swallows small animals whole (hatchlings too), bites and
  hangs on to bigger ones, flicks its sticky tongue at insects and small slimes up to 4 blocks (an insect gives a slime
  ball: ARK's cementing paste), turns a quarter of a frontal blow on its head shield, PUFFS UP and screams at threats
  (a quarter less damage puffed), bites the hand that handles it, and calls in a night / rain chorus by the water
  (answered from 48 blocks; females come; a loud noise silences it). A small hunter: two together go for a healthy
  player, one alone only a hurt or sleeping one. Spawn laid in the water (`beelzebufo_egg`, waterlogged) hatches 2-4
  TADPOLES that live in the water (they dry out on land) and grow legs and lose their tails into froglets; spawn on dry
  land hatches froglets; slime balls make them grow. Four skins: Ceratophrys, Dark Olive, Pac-Man, Muddy. Formula
  Frog + Slime + Turtle. Every sound from its own library recordings (the water calls, death, snap, tongue smack, gulp,
  froglet chirps and digging derived from them). Config `[beelzebufo]`; `BeelzebufoPoser` + `BeelzebufoHop`;
  `BeelzebufoHarness` in the anim harness (the crawl and every hop touch-down planted, nothing in the ground but the
  buried frog, no pops); added to the leap and swim harnesses.

- **Hyaenodon** (*Hyaenodon gigas*, the giant hyaenodont of the late Eocene / Oligocene of Asia; Walking with Beasts'
  "Land of Giants", ARK's pack hunter): a mammal (not a dinosaur) grown in an embryo pod like the Smilodon - ~1.05 blocks
  at the shoulder, ~2.7 blocks long, with a huge, long skull (tall sagittal crest, long canines, shearing cheek teeth),
  short semi-plantigrade legs and a long tail, on the quadruped rig. Packs that whoop and flank (the shared pack tactics);
  a pack of 2+ hunts players on sight, a lone one only a hurt or sleeping player; the bone-crushing bite (half the
  armour's protection bitten through, armour worn down, a raised shield cracked aside for 5 s, now and then a bleeding
  gash); a low lunge; smells kills from 48 blocks, eats unguarded ones and MOBS a predator the pack outweighs off its
  kill until it gives up (never a giant); a pecking order at the carcass (the dominant snaps subordinates off, close
  ranks squabble and the winner moves up; pups are spared); dusk whoops; it eats bones. Four coats: Land of Giants,
  White River, Brindle, Tundra. Formula Wolf + Fox + Hoglin. Every sound from its own library recordings (the yips,
  snap / crunch, pup squeals and breath derived from them). Config `[hyaenodon]`; `HyaenodonPoser` (the crunch, the
  lunge, the whoop, the snarl, the mob display, tearing, the stalk); `HyaenoHarness` in the anim harness (feet planted,
  nothing in the ground). `IndominusRex#abandonKill` (a predator driven off its kill).

- **Livyatan** (*Livyatan melvillei*, the raptorial sperm whale of the Miocene Pisco Formation of Peru, named for
  Melville): a ~16-block toothed whale with the largest biting teeth of any animal in both jaws, its own model on the
  swimmer rig + LivyatanPoser (the tail beats up and down to horizontal flukes), four whale colourings (Pisco, Melville -
  the white whale, Beaumaris, Bahia), the five Livyatan recordings for its voice (the echolocation clicks, threat, bite,
  calf whistle and blow derived from them). An air-breather that surfaces to blow (a spout thrown forward and to the
  left); echolocation that locates prey and swimmers through murky water (they glow); a stunning click (speculative);
  the spermaceti head-butt ram that smashes boats and throws their riders out; a grip-and-tear bite that bleeds and
  drags you under; pods (speculative) that hunt together and defend calves; lobtailing and breaching; fights the
  Mosasaurus. Live birth; the lab grows it in an aquatic embryo pod. Formula: Mosasaurus + Dolphin + Squid (stage 2).
- **Paraceratherium** (*Paraceratherium transouralicum*, "Indricotherium" / "Baluchitherium", the Oligocene of Asia;
  *Walking with Beasts* "Land of Giants", *ARK*'s Paracer): the **largest land mammal ever** - a giant hornless rhino
  ~4.8 blocks at the withers with its head carried ~7 up, at the true scale. Its own model on the quadruped rig + the
  shared sauropod neck layer + ParaceratheriumPoser (long pillar legs, three-toed feet, the long neck, a long low head
  with the **prehensile upper lip**, tusk-like incisors and big ears; a folded, dusty rhino hide), the eight
  Paraceratherium recordings for its voice (the contact bellow, the alarm blast, the strike grunt and a calf's bleat
  derived from them).
  - **The treetop browser**: it feeds up to ~8 blocks high (its measured feeding envelope), the lip curling round the
    twigs; it bends its neck right down for grass and water. **Drought-hardy**: drinks half as often, browses cactus
    and dead bushes, fans its ears in the heat, takes **dust baths** that shake off harmful effects.
  - **Mother and calf** (Walking with Beasts): a calf keeps close and, in danger, runs in **under its mother** between
    her legs; she **stands over it**, warns off whoever comes near, and goes for whatever hurts it in a **fury**.
  - **A docile giant, deadly when attacked**: the **rearing stomp** (crushing to anything small), the **hind kick**, the
    **neck swing**; rival males fight by **necking**, like giraffes. Slow-growing calves (config).
  - **Taming**: a calf imprints on whoever hatches or feeds it; hand-fed enough by that player it is theirs
    (follow / stay / wander) - the riding hooks are ready for the ground-mount framework (the biggest mount).
  - Male and female, embryo pods (a mammal), no natural spawns (lab formula Horse + Camel + Llama, stage 1). Four
    coats: Land of Giants, Gobi, Bugti and Charcoal. Config `[paraceratherium]`, a handbook chapter, Jade lines,
    ParacerHarness.

- **Leptictidium** (the little hopping insect-eating **mammal** of the Messel pit, Middle Eocene Germany, ~47 million
  years ago; *Walking with Beasts* "New Dawn"): ~0.8 blocks from nose to tail tip, more than half of it a very long thin
  tail, at its true size, on the shared biped rig with a mammal's body (big haunches, long feet, the long mobile snout
  with whiskers, big ears, five-fingered hands; the fur painted by `build.py lepti_skin`) and `LeptictidiumPoser` on
  top. Its own gait (`entity/anim/LeptictidiumHop`): it **bounds on its two hind legs, both feet together** (a brief
  planted touch-down, then the body flies) and **potters on all fours** when slow. **Skittish prey**: anything bigger
  coming near and it **freezes, rears up on its hind legs** (the alert posture) and watches - then **bolts** with an
  alarm squeal and a **drum of its hind feet**, the others with it; blows may miss as it hops aside. **Always hungry**:
  it snuffles through the leaf litter for grubs, hunts silverfish, endermites and tadpoles. Never hunts players. A
  **small pet** (tame it with spider eyes): the **Snuffler** - it sniffs out **hidden dangers** near you (silverfish in
  infested stone, tripwires, TNT, sculk sensors and shriekers, monster spawners), points its snout at them, marks the
  spot and tells you where; and it hunts the silverfish and endermites near you. Like the Smilodon it is grown in
  **embryo pods**. Lab formula **Rabbit + Fox + Armadillo** (stage 1). Four coats: New Dawn, Messel, Checkered,
  Agouti. Sounds only from its own recordings (the chirp, alarm, hiss, nip, snuffle and pup squeaks derived from them).
  Config `[leptictidium]`; `LeptictidiumHarness` / `LeptictidiumSlipTest` in the anim harness (its real scale and
  speeds: the hop's touch-downs planted, the hands reaching the ground on all fours).
- **Kairuku** (the giant **penguin** of Late Oligocene New Zealand, ~27-25 million years ago - a bird; *K. grebneffi*,
  *K. waitaki*, and the long-legged *K. waewaeroa* found by schoolchildren in 2006): ~1.3 blocks tall standing, at its true
  size, on the shared biped rig with an upright penguin's body on it (the spindle-shaped trunk over the feet, the long,
  slender, straight bill, the longest flippers of any penguin, webbed feet; the plumage painted by `build.py
  kairuku_skin`) and `KairukuPoser` on top. **Flies under water**: in deep water it tips forward and beats its flippers
  like wings, steering straight to fish and squid in three dimensions (`Kairuku#travel`; a `SwimProfile`: three times
  its waddle, free dives, two minutes' breath), and **porpoises** - leaping clear of the water - as it races away from
  the Mosasaurus, the Livyatan or the Dunkleosteus. On land it **waddles** and **toboggans on its belly** over snow and
  ice (and down slopes when it flees). **Colonies on the coast**: the braying **ecstatic display** that rolls through
  the colony, **mutual preening**, a single egg **brooded on the parents' feet** in turns (it hatches sooner), adults
  feeding begging chicks, chicks in a **creche**, and the **huddle** at night and in the cold - a player among it
  doesn't freeze. Not a threat to players: it pecks back when hurt up close and parents defend their chick. Lab formula
  **Chicken + Dolphin + Salmon** (stage 1). Four plumages: Otago, Sooty, Fledgling (moulting its down), Waewaeroa
  (speckled). Sounds only from its own recordings (the bray, contact call, chick peep, threat honk, peck and underwater
  call derived from them). Config `[kairuku]`; `KairukuHarness` / `KairukuSlipTest` in the anim harness.
- **Megatherium** (*Megatherium americanum*, the giant ground sloth of the Pleistocene pampas - a mammal, grown in an
  embryo pod): 6 m and 4 tonnes, its own model on the quadruped rig + MegatheriumPoser (the huge pelvis, the long
  narrow head with the prehensile lip, the knuckle-walking fore feet with their three folded claws, the inturned hind
  feet, the thick tail, the shaggy coat). It rears up on a tripod of hind legs and tail - to browse leaves ~3.5 blocks
  up (the rear baked into the rest pose, so the feeding layer reaches from up there), to threaten and to fight; bleeding
  claw swipes and the two-handed stab; an ossicle-studded hide (blows x0.8, arrows x0.6); it stands its ground (hunters
  that aren't starving back off), steals predators' kills and eats meat lying about, and attacks insects on sight (a
  rage after killing one, as in ARK). Solitary; melons by hand. Four coats: Pampas (Walking with Beasts), Sid (Ice
  Age), Bradypus, Tawny. Lab formula Panda + Polar Bear + Armadillo (stage 1). The ten Megatherium recordings, missing
  calls derived from them. Config `[megatherium]`, a handbook chapter, Jade lines, MegatheriumHarness (the tripod:
  hind feet fixed, the tail on the ground).

- **Patagotitan** (*Patagotitan mayorum*, the "giant of Patagonia", Early Cretaceous Chubut; ~31-37 m, 50-57 t;
  *Attenborough and the Giant Dinosaur*, *Jurassic World Evolution 3*): the new **biggest animal in the mod** - ~34
  blocks at the true scale, bigger than the Dreadnoughtus. Its own titanosaur model on the quadruped rig + the sauropod
  layer + PatagotitanPoser (a long neck carried out low, a long, deep body on wide-set legs, a long muscular tail, no
  osteoderms). The **infrasound call** - a deep rumble felt through the ground and heard ~190 blocks off: its herd answers
  and gathers to it, every other sauropod within 160 blocks looks toward it and calls back; **herds trek side by side**
  in a broad front, the calves behind the middle; **earth-shaking footsteps** that scatter small animals; it **walks
  through forests** (leaves torn away, trees of up to ten logs pushed over); the **titanic stomp** (it rears only a little,
  too heavy) knocks every creature within ~10 blocks off its feet, also when attackers crowd it; the **tail swipe**;
  **guardians of the young** (a calf's cry brings every adult within 64 blocks); **calves keep to the forest** and hide
  in cover; a long-lived giant that slowly heals. STAND_GROUND; not tameable, not a mount (a calf imprints). Four skins
  (Maximo, Barcino, Araucaria, Flecha), a slow-hatching egg, lab formula Dreadnoughtus + Sniffer + Panda, config
  `[patagotitan]`, Jade lines, handbook chapter. Voice: the library's 13 Patagotitan recordings, its infrasound, rumble,
  attack, calf and snort derived from them (pitch / filter / trim); the shared stomps for its steps, the deepest in the
  mod.
- **Cearadactylus** (*Cearadactylus atrox*, Early Cretaceous Santana / Romualdo Formation of Brazil; the aviary
  pterosaur of Crichton's *Jurassic Park* novel; *Jurassic World Evolution*): a ~4.5 m-wingspan toothed pterosaur, its own
  model on the Pteranodon's rig (long crestless jaws widening into a rosette of interlocking fangs, a low keel under the
  jaw tip) + CearadactylusPoser. Skims open water for fish (long low passes, jaws open, the rosette in the water; the
  snap and the head toss on a catch), perches on cliff tops and treetops and keeps a roost, the quad launch, snatches
  only small prey and only in its jaws; never hunts people but warns, then dives on, anyone near its eggs or chicks,
  its colony call bringing the others; launches away from big predators. 4 skins (Aviary, Santana, Heron, Tropicbird),
  its own sounds from the sound library (snap and chick calls derived from its own recordings), eggs on a twig nest,
  lab formula Dimorphodon + Salmon + Parrot, handbook chapter, Jade lines, config `[cearadactylus]`, CearaHarness.
- **Woolly Mammoth** (*Mammuthus primigenius*, a mammal of the Ice Age mammoth steppe; *Ice Age*, *Walking with Beasts*,
  *ARK*, *Far Cry Primal*): a bull ~3.3 m at the hump, a cow ~2.7 m, its own model on the quadruped rig + MammothPoser
  (the domed head, the two-fingered trunk, the long spiralling tusks - a bull's long, a cow's slender, a calf's milk
  tusks -, the hump, the shaggy skirt of hair), grown in an embryo pod (lab formula Sniffer + Polar Bear + Llama).
  - **The first ground mount** and a reusable framework for walking mounts (`entity/mount`: `GroundMount`,
    `RiddenWalk`, `WalkMountProfile`): a calf imprints, its friend bonds with it by hand-feeding apples, a saddle,
    two seats, a steady walk, the sprint charge that throws small mobs aside, stamina, a trumpet / rearing stomp on the
    jump key, pushes through leaves and snow (mobGriefing only), swims with its riders; sit / follow.
  - The tusk swing and the stomp; sweeps snow off the grass with its tusks; the trunk trumpets, sniffs, fetches items
    for its owner and sprays out fires; never freezes, walks on powder snow, suffers in the heat.
  - Matriarchal herds, the calf ring, contact rumbles, a lost calf's squeal, mourning a dead herd member.
  - Four coats (Woolly, Manny, Ginger, Steppe), the 26 mammoth recordings (the twelve shared with the Deinotherium
    varied), config `[mammoth]`, a handbook chapter, Jade lines, MammothHarness.
- **Deinotherium** (*Deinotherium giganteum*, the "hoe-tusker" - a proboscidean MAMMAL of the Miocene-Pleistocene,
  3.6-4 m at the shoulder; *Walking with Beasts* "Next of Kin", *ARK: Survival Ascended*): its own model on the quadruped
  rig + DeinotheriumPoser - long pillar legs, a low flat head, a short thick trunk, ears, and two tusks on the downturned
  lower jaw curving down and back. The 26 Deinotherium recordings for its voice, every one deepened (12 are byte-identical
  to the Mammoth's: pitched down, slowed, darkened and layered with a sub-octave copy - centroid 41-71% lower).
  - **Feeds with its trunk** (the model's feeding point is the trunk tip: `RIG["MOUTH"]` in emit_java.py), **strips bark**
    (logs left stripped) and **pulls down branches** 4-7 blocks up (mobGriefing for the blocks).
  - The **tusk strike** hooks smaller targets (pulled in, slowed, shields wrenched aside) and shoves big ones; a
    devastating **charge**; the **ear-spread warning** and head-shake; a **rallying trumpet** (Strength + Resistance to
    the herd); matriarchal herds, **solitary bulls**, the calf ring; **musth** bulls (a `_musth` streak overlay, a wider
    warning circle, bullying); the **waterhole bully**; **mud and dust baths** (fire and heat damage halved).
  - Bull and cow, embryo pods, calves that imprint, no natural spawns (lab formula Mammoth + Panda + Mooshroom, stage 2).
    Four hides: Savanna, Red Dust, Mud-caked, Pale. Config `[deinotherium]`, a handbook chapter, Jade lines, DeinoHarness.
- **Elasmotherium** (*Elasmotherium sibiricum*, the "Siberian unicorn" - a mammal, a giant woolly rhinoceros of the
  Pleistocene Eurasian steppe; *Prehistoric Park*): ~4.5 m long, 2 m+ at the shoulder, one huge forehead horn on a frontal
  dome, a shoulder hump, long legs and a shaggy coat - its own model on the quadruped rig + ElasmotheriumPoser, its voice
  from the Elasmotherium recordings (bellow, snort, charge bellow, horn blow and calf bleat derived from them; the two
  hurt cries it shares byte-for-byte with the Arsinoitherium always played lower and duller).
  - **The horn charge** (`ElasmotheriumCharge`): it squares up (head down, pawing twice, a snort), then a long straight
    gallop that builds momentum - the faster, the harder the gore (*ARK*'s woolly rhino) and the less it can turn:
    sidestep and it overshoots and skids; a wall staggers it; leaves, glass and ice in its path are smashed; small
    creatures are tossed aside.
  - Territorial **bulls**, ritual **horn duels**, **mothers charge without warning**, it **sweeps snow aside** to graze,
    never freezes but **overheats** in hot biomes, stands its ground at sounds.
  - **Tameable**: the player a calf imprinted on wins its trust by hand-feeding it; tamed, it follows, stays on command
    and defends them (the hooks the ground-mount framework will use to saddle and ride it are in place).
  - Bull and cow, an embryo pod (a mammal), calves that imprint, no natural spawns (lab formula Goat + Horse + Polar
    Bear, stage 1). Four coats: Woolly, Grey Steppe, Ginger and Frosted. Config `[elasmotherium]`, a handbook chapter,
    Jade lines, ElasmoHarness.
- **Arsinoitherium** (*Arsinoitherium zitteli*, the great two-horned embrithopod of the Eocene Fayum - a **mammal**;
  the BBC's *Sea Monsters*, the Eocene mangrove shores of *Walking with Beasts*' "Whale Killer"): true scale (~1.75 m at
  the shoulder, 3 m long), its own model on the quadruped rig + ArsinoitheriumPoser - the huge paired horns over the
  nose and the small knobs behind them, pillar legs, a thick hairless wrinkled hide - and the eleven Arsinoitherium
  recordings for its voice (the resonant bellow, the warning, the butt, the courting call and a calf's bleat derived
  from them; its hurt calls, shared byte-for-byte with the Elasmotherium's, played lower and darker).
  - **The horn butt and the shove**: it fights up close and shoves its enemy several blocks back (a smaller one is
    bowled over); short rushes, no long charge. **Horn contests** between bulls (the horns shown and tossed; an even
    match clashes horns).
  - **The territorial bellow** carries 64 blocks (the hollow horns as resonators: a speculation): other herds answer,
    rival bulls come, small hunters are warned off. **The foot-drum alarm** alerts herd mates far out of sight.
  - **Wades and wallows** on warm days and comes out wet and muddy (a `_wet` overlay that dries); swims well and takes
    to deep water to escape. A choosy browser - mangrove leaves and propagules first. Small herds; a female's horns are
    smaller and upright.
  - Male and female, lab-grown in an **embryo pod** like the Smilodon, calves that imprint, no natural spawns (lab
    formula Elasmotherium + Goat + Turtle, stage 2). Four colourings: Fayum, Mangrove, Saddle and Red Clay. Config
    `[arsinoitherium]`, a handbook chapter, Jade lines, ArsinoHarness (+ the swim and feeding tests).
- **Chasmosaurus** (*Chasmosaurus belli* / "*russelli*", the long-frilled "opening lizard" of Late Cretaceous Alberta;
  *Jurassic World Evolution* 1-2, *Primal Ops*): a 4.5-5 m chasmosaurine with short horns and a very long, broad frill
  pierced by two huge fenestrae, its own model on the quadruped rig + ChasmosaurusPoser, the ten Chasmosaurus recordings
  for its voice (the bellow, the warning, the strike, the courting croon and a calf's bleat derived from them).
  - **The frill display**: a display frill, not armour - in its threat display, the bluff, a contest or courting the
    frill **flushes with colour** (a `_flush` overlay) and is **tilted broadside and waved** at its target.
  - **Bluffs before it fights**: the flushed frills bluff off hunters (bigger ones than a Styracosaurus' spikes do);
    the first time it has to drive something off it makes a **bluff charge** that pulls up short - only the second
    time is real. **Weak horns** (the gore 1.1x) but a **shearing beak** up close that bleeds.
  - **Frill contests** between rival males (most settled by display, an even match locks horns); a male **courts**
    with his flushed frill; the **calf ring**; mixed herds with Triceratops, Styracosaurus and Sinoceratops; stands
    its ground at sounds. Each animal's brow horns are its own length (stubs to the long "kaiseni" horns).
  - Male and female, eggs, calves that imprint, no natural spawns (lab formula Triceratops + Sheep + Parrot, stage 2).
    Four colour schemes: Evolution (*Jurassic World Evolution*), Belli, Russelli and Red Deer; a calf takes a
    parent's. Config `[chasmosaurus]`, a handbook chapter, Jade lines, ChasmoHarness.
- **Maiasaura** (*Maiasaura peeblesorum*, the "good mother lizard" of Egg Mountain, Montana; *Jurassic World
  Evolution* 1-3, *Jurassic World Alive*, *The Isle*, *Dinosaur King*): a ~9 m duck-bill with a short, solid brow crest,
  its own model on the hadrosaur rig + MaiasauraPoser (feeding the young). Nesting colonies (clutches laid a few blocks
  from the other nests, the nest built as a mound of earth heaped with plants whose warmth hatches the eggs faster;
  2-3 hatchlings a clutch); nestlings that stay in the nest and beg; adults that carry food back from grazing and feed
  them (they grow a little each meal); adults with nests to tend stay by the colony, rear up to watch and stand their
  ground (STAND_GROUND) instead of running; the colony mobs egg thieves (Oviraptor, Troodon, foxes, small hunters, a
  player breaking an egg or hurting a nestling); huge migrating herds when there are no nests to tend; shoving
  contests. Four colour schemes (Evolution, Egg Mountain, Two Medicine, Teton), its own recordings (contact call, run
  honk, mobbing honk, strikes, calf squeak, the nestling's begging cheep and the parent's feeding grunt derived from
  them), eggs, lab formula Parasaurolophus + Chicken + Turtle (stage 2), handbook chapter, Jade lines, config
  `[maiasaura]`, MaiaHarness.
- **Metriacanthosaurus** (*Jurassic Park*'s cold-storage embryo, the Jurassic World park, *Jurassic World Evolution* 1
  and 2), the ~8 m allosauroid of Late Jurassic England: the Allosaurus' frame with a deep, blunt skull, a knobbly nasal
  crest and lacrimal bosses, and a low ridge of tall spines along its back. The ridge display (side-on, the ridge raised
  and flushed red, a hiss; small creatures scatter, smaller predators back down); a territory held alone or with a mate,
  intruders of its kind met with a head-shoving contest (no deaths: the loser is driven out) and a dusk call; the leap
  from forest cover onto a quarry that hasn't seen it; a night hunter that rests through midday. Four colour schemes
  (Woodland, Vivid, Coastal, Taiga), the ridge's flush overlay, MetriacanthosaurusPoser, its own recordings (display
  hiss, growl, bite snarls and hatchling chirps derived from them), eggs, lab formula Allosaurus + Fox + Goat (stage 2),
  handbook chapter, Jade lines, config `[metriacanthosaurus]`, MetriaHarness + MetriaSlipTest.
- **Proceratosaurus** (*Proceratosaurus bradleyi*, an early tyrannosaur from the Middle Jurassic of England): a small
  (~3.6 blocks), crested, fuzz-coated hunter on the shared rig with its own model (the long, low skull, the nasal crest
  over the big nostrils, D-shaped front teeth, a filament coat that bristles) and ProceratosaurusPoser (the head-bob).
  The scissor bite (a second quick snap), the leap, small hunting groups (the small hunters' rule for players), the
  crest display (the crest flushes red; threat and courtship), wary of the big predators (breaks off and runs with its
  group). Four colour schemes (Cotswold, Oolite, Fernbrake, Firecrest), eggs, lab formula Chicken + Fox + Parrot,
  handbook chapter, Jade lines, config `[proceratosaurus]`, its sound-library recordings (its roar derived from its
  own threat calls), anim harness (ProceraHarness, ProceraSlipTest, the leap), docs pictures.
- **Carcharodontosaurus** (*C. saharicus*, the "shark-toothed lizard" of the Kem Kem): a natural apex predator built on
  the Giganotosaurus' frame but its own animal (a very long, low skull with a rough nasal ridge, a big antorbital
  opening, serrated blade teeth; a low row of scutes instead of spikes), ~16 blocks long, four colour schemes (Kem Kem,
  Sirocco, Tethys, Bloodrage). The shredding bite (Laceration that deepens and strips Regeneration), **Bloodrage** and
  the **killing frenzy** after every kill (ARK), the **war cry** that rallies its mate and young, the tail sweep, wound
  and follow the blood trail (Planet Dinosaur), eyes for movement, the challenge roar at a Spinosaurus, Giganotosaurus
  or T. rex, dominance fights that end with the loser backing down, pair hunting. Lab formula Allosaurus + Ravager +
  Wolf; its own sounds from the sound library (death, bite, threat, war cry and hatchling calls derived from its own
  recordings); config section `[carcharodontosaurus]`; handbook chapter, Jade lines, anim-harness coverage
  (CarchaHarness + CarchaSlipTest).

- **Achillobator** (*Achillobator giganticus*, the giant raptor of Mongolia's Late Cretaceous Bayan Shireh Formation;
  *Path of Titans*' biggest raptor, *Jurassic World: Rebirth*'s toy line): a robust, feathered dromaeosaur (~5.4 blocks
  long) with a deep skull, massive thighs, flight feathers on its arms and a tail fan. A wild carnivore that attacks
  players on sight; a pack (bark calls, shared sight, the pack's flank) whose bark also rallies the Velociraptors close
  by; a heavy pounce that knocks down and pins prey up to twice its size; a talon kick; sickle claws that bleed; an
  ambusher's hunt style; a feather display before it attacks and with its mate call; ritual dominance fights whose
  winner leads the pack. Four skins: Rebirth, Gobi, Eagle and Goshawk. Formula Velociraptor + Polar Bear + Parrot. Its
  voice is only its own Achillobator recordings from the sound library; the roar, threat hiss, fight bouts, the
  hatchling's chirp and the breath are made from them. Config `[achillobator]`; `AchillobatorHarness` /
  `AchillobatorSlipTest` in the anim harness, also in the leap harness.

- **Chilesaurus** (*Chilesaurus diegosuarezi*, the "platypus dinosaur" of the latest Jurassic Toqui Formation, southern
  Chile): a ~3.2 m herd plant-eater on a theropod's frame - a small beaked head with leaf-shaped teeth, stout arms with two
  blunt-clawed fingers, a backward pubis, broad four-toed feet. It bluffs small hunters: it rears up and spreads its arms
  like a meat-eater, the herd joins in, and the hunter may take them for theropods and back off (config `bluffChance`);
  big hunters send the herd running. Cornered, it swipes with its blunt claws (a bruising shove). Herds of up to 20; a
  ground and low browser that chews; prey (`PREY_FLEE`). Four skins: Toqui, Aysen, Ashfall (the last two with a filament
  fuzz), Bluff. Formula Gallimimus + Fox + Goat. Its voice is only its own five recordings from the sound library; the
  call, alarm, bluff hiss, swipe grunts and chick cheeps are made from them. Config `[chilesaurus]`; `ChilesaurusPoser`
  (the bluff); `ChileHarness` / `ChileSlipTest` in the anim harness, also in the leap and biped-feeding harnesses.

- **Troodon** (*Troodon formosus* / *Stenonychosaurus*, the big-brained, big-eyed troodontid of the Late Cretaceous of
  North America; *Jurassic Park: The Game*'s and *Jurassic World Evolution*'s venomous night hunter): a long-legged,
  feathered small pet (~2.4 blocks long, hips ~0.77 up) with huge forward-facing eyes and a raised sickle claw. Nocturnal
  (sleeps by day; the eye-shine glows brighter the darker it is); a venomous bite that slows, then paralyses on the third
  bite in a row (then a 10 s immunity); a wild one bites and backs off, circling while the venom works; a pack hunter that
  creeps up in the dark clicking softly (players only under the small hunters' rule); remembers - with its pack - a
  player who hurt it, shies from torchlight; the male broods the clutch of paired eggs (brooded eggs hatch sooner). Tamed
  with raw rabbit, chicken or cod (each meal from the same hand makes the next likelier to win it over): a night watcher
  - Night Vision in the dark near it, monsters it spots in the dark glow - that defends you with its venom. Four skins:
  Evolution (scaly) and three feathered (Dinosaur Park, Prince Creek, Dusk). Formula Velociraptor + Fox + Cave Spider.
  Its voice is only its own recordings from the sound library; the deeper call, alarm, rattling hiss, snaps, night clicks
  and the hatchling's cheeps are made from them. Config `[troodon]`; `TroodonPoser` (the folded wings, the sprint, the
  night stalk, the mantling threat); `TroodonHarness` / `TroodonSlipTest` in the anim harness, also in the leap harness.

- **Othnielia** (*Othnielia rex* / *Othnielosaurus consors*, the little runner of the Late Jurassic Morrison Formation;
  Walking with Dinosaurs' "warning system for the sauropods"): a small, light plant-eater (~2.1 blocks long, hips ~0.48
  up) on the Hypsilophodon's frame built lighter - a small head, a long thin tail. Wild herds keep to the sauropods and
  the Stegosaurus, glean the seeds and plants the giants knock loose round their feet, hop out from under a sauropod's
  feet, and one stands sentinel: its alarm sends the herd off in a zig-zag dash (to the giants' far side) and warns the
  giants too (the big ones turn to face the hunter). A **small pet** (ferns or wheat seeds): it warns you of monsters
  (alarm, glow, a message), rallies the plant-eaters imprinted on you against them, and keeps a night watch by your bed,
  waking you if a monster comes. Four skins: Time of the Titans (Walking with Dinosaurs), Fern Savanna, Gallery Forest,
  Garden Park. Formula Hypsilophodon + Rabbit + Parrot. Its voice is only its own four recordings; the call, the alarm
  and warning trill, the hiss, the kick squeak and the hatchling's chirps are made from them. Config `[othnielia]`;
  `OthnieliaPoser` (the sentinel's stance, the dash, the tail's balancing swing); `OthnieliaHarness` /
  `OthnieliaSlipTest` in the anim harness, also in the biped feeding and leap harnesses.

- **Ornithomimus** (*Ornithomimus edmontonicus* / *velox*, the "bird mimic" of the Late Cretaceous of Alberta and
  Colorado; *Jurassic World Alive*, *Jurassic World Evolution 3*): a smaller (~4.7 blocks, hips ~1.3 up), faster,
  feathered cousin of the Gallimimus, built on it (the flock that turns together, the stampede, the leaps, the alarm).
  Its own: small skittish flocks (up to 7) that spot a hunter from 36 blocks; the swerving escape (the flock wheels
  twice as often, each one jinks aside with a sideways hop); the wing display of its feathered arms (the adults'
  pennibrachia; the chicks have none) - males court females with it, and a cornered one flings its wings open and kicks
  before it bolts; an omnivore's beak - it runs down and pecks up chickens, rabbits, frogs, silverfish and endermites,
  snaps up dropped eggs, raids turtle nests and pecks the berries off sweet-berry bushes. No racing riders, not a pet or
  mount. Four feathered skins: Alberta, Pied, Dusk, Badlands. Formula Gallimimus + Parrot + Fox. Its voice is only its
  own recordings from the sound library; the call, alarm, cornered hiss, the kick's grunt and the chick's peeps are made
  from them. Config `[ornithomimus]`; `OrnithomimusPoser` (the wing display, the sprint, the swerve);
  `OrnithomimusHarness` / `OrnithomimusSlipTest` in the anim harness, also in the leap harness; the food-chain check
  covers what its beak takes. The Gallimimus gains three small hooks for its kin (`headingTicks`, `veerDegrees`,
  `onSwerve`) - its own behaviour is unchanged.

- **Zhenyuanopterus** (*Zhenyuanopterus longirostris*, Lü 2010, the Early Cretaceous Yixian lakes of Liaoning, China):
  a boreopterid pterosaur, ~4 blocks of wingspan, with a long, very low snout lined with splayed, interlocking needle
  teeth - a fish trap -, a low rectangular crest halfway along the snout (taller on a male), strong wings and weak legs.
  The lake fisher: it wades into the shallows or settles on the water, lowers its head and **sweeps its open jaws
  sideways through the water** (alternating sides), snapping the teeth shut on fish and tadpoles (real fish in reach
  first). It sits on the water like a duck (a real-swimmer profile), takes off from land or water with the quad launch,
  flies from lake to lake and roosts on cliff tops and treetops; snatches only stranded fish, frogs and tadpoles. Never
  hunts players: it flies from them (and from big predators and blasts), hisses at its nest. Four skins: Jehol,
  Kingfisher, Heron, Ashfall. Formula Pteranodon + Salmon + Frog (stage 2). Its voice is only its own recordings from
  the sound library; the call, the jaw snap, the darker roar and death cry, the rattling hiss and the hatchling's cheeps
  are made from them. Config `[zhenyuanopterus]`; `ZhenyuanopterusPoser` (the fishing stance, the sweep, floating, the
  snatch); `ZhenyuanopterusHarness` / `ZhenyuanopterusSlipTest` in the anim harness, also in the swim harness.

- **Moganopterus** (*Moganopterus zhuiana*, Lü et al. 2012, the Early Cretaceous Yixian Formation of Liaoning): the
  big fishing pterosaur with the needle head - a ~95 cm skull (the largest of any toothed pterosaur, ~1 block in game),
  extremely long thin jaws lined with a comb of long needle teeth that interlock into a fish trap, a long low parietal
  crest and a tiny snout crest, a long slender neck, ~7 blocks of wingspan. A fish specialist: it wades into the
  shallows and strikes like a heron (the shared `RiverFishing`, its own style: the neck drawn down over the water, the
  fish held crosswise in the teeth), skim-fishes over lakes with its lower jaw in the water, spots fish in the shallows
  from the air and lands on the bank by them; it takes only the smallest animals besides, and snatches small prey only
  (`FlightSnatch`, smallOnly - never players, never anything near its size). The quad launch, thermal soaring over its
  lakes, colonies that roost up high by the water and answer one another's calls; it defends its nest and young with
  the gape (the needle-toothed jaws thrown wide), then the teeth; it flees big predators into the air. Never hunts
  players; not tameable, not a mount. Four skins: Yixian, Heron, Gannet, Ashfall. Formula Pteranodon + Salmon +
  Axolotl. Its voice is only its own recordings from the sound library; the second call, the roost chatter, the gape's
  rattle, the snaps, the darker cries and the hatchling's cheeps are made from them. Config `[moganopterus]`;
  `MoganopterusPoser` (skim-fishing, the fishing stance, the gape, the snatch); `MoganoHarness` / `MoganoSlipTest` in
  the anim harness; the food-chain check covers what it may carry and eat.

- **Tropeognathus** (*Tropeognathus mesembrinus*, Wellnhofer 1987, the Early Cretaceous Romualdo Formation of Brazil;
  the "Ornithocheirus" of *Walking with Dinosaurs*' "Giant of the Skies"): a great toothed ornithocheirid pterosaur at
  true scale (~8.3 blocks of wingspan, between the Pteranodon and the Quetzalcoatlus) with its keel crests on the snout
  tip and under the chin and the splayed fish-grab teeth. An ocean soarer: over the sea it dynamic-soars like an
  albatross with hardly a wingbeat and gets its breath back on the wing; it skim-fishes with the chin keel in the water;
  rests on the sea and launches off it (and off the ground: the quad launch); now and then sets out on a long voyage to
  a far fishing ground and flies home. At its colony the males come into colour (the keels flush red), display, and
  fight crest-slapping duels; the winner takes the centre of the lek and a watching female. Snatches only small animals,
  never players; never hunts people (bites back if attacked); sits out thunderstorms; preens. Not tameable, not a mount.
  Four skins: Giant of the Skies, Gannet, Sooty, Santana (+ the keels' flush overlay). Formula Pteranodon + Dolphin +
  Phantom. Voice only its own library recordings; the second cry, the lek display, the snaps, the crest clack and the
  hatchling's cheeps are made from them. Config `[tropeognathus]`; `TropeognathusPoser` (skim-fishing, the lek
  display, the crest slap, the snatch); `TropeognathusHarness` / `TropeognathusSlipTest` in the anim harness.
- **Ludodactylus** (*Ludodactylus sibbicki*, Frey, Martill & Buchy 2003, the Early Cretaceous Crato Formation of
  Brazil): the "toy finger" pterosaur - a Pteranodon-like crest on a long toothed snout (~4 blocks of wingspan). A fisher
  (plunging dives to seize fish at the surface), the quad launch off its folded wings, soaring, perching on cliff tops
  and crags by the water and coming back to its colony's roost; a clockwork crest display (males to females and rival
  males, who answer in kind; never a fight); now and then it snaps up a leaf by mistake and coughs it back up (the
  holotype has a leaf stuck in its jaw). Nesting colonies: crest display and screech at anyone near the eggs or chicks,
  then the colony mobs them; attack one and the colony mobs you. The snatch at its size (only what is smaller than
  itself: chickens, rabbits, cats, foxes, hatchlings - in its jaws; never players). Not tameable, not a mount. Four
  skins: Crato, Sibbick, Toy, Araripe. Formula Pteranodon + Axolotl + Cod. Its voice is only its own recordings
  from the sound library; the snap, the display chatter, the cough and the chicks' cheeps are made from them. Config
  `[ludodactylus]`; `LudodactylusPoser` (crest display, leaf cough, the snatch in its jaws); `LudoHarness` /
  `LudoSlipTest` in the anim harness.
- **Vectipelta** (*Vectipelta barretti*, Pond et al. 2023, the Early Cretaceous Wessex Formation of the Isle of Wight):
  a small (~4.2 blocks long) polacanthid-looking ankylosaur on the quadruped rig - long hind legs, tall blade-like recurved
  spikes over the shoulders and down the flanks, a sacral shield over the hips, a long spiked tail with no club. Its
  blade spikes cut whatever bites or claws at it (thorns + Laceration, more when crouched); the sacral shield blunts blows
  to the hips from behind / above, arrows glance off, the belly is its weak spot; the defensive crouch (belly to the
  ground: slow, hard to hurt, can't be flipped) near predators, in a fight or after a blast; a predator twice its size can
  flip a standing one onto its back. Fights with the spiked tail swipe and the flank swing (`VectipeltaSwing`: the body
  thrown sideways, the shoulder blades raking the target). Low browser (measured feeding envelope), alone or in groups of
  up to 3, STAND_GROUND against sounds, not a pet or mount. Four skins: Wessex, Chilton Chine, Fernbrake, Ashbed. Formula
  Ankylosaurus + Pufferfish + Rabbit. Its library recordings are byte-identical to the Ankylosaurus', so every sound is
  varied from them (pitched up with time-stretch, EQ'd brighter, the calls layered / trilled / rattled). Config
  `[vectipelta]`; `VectipeltaPoser` (the crouch, the flank swing, flipped); `VectiHarness` in the anim harness (feet
  planted, nothing under the ground, the swing's spikes thrown toward the side the server strikes).

- **Alvarezsaurus** (*Alvarezsaurus calvoi*, Bonaparte 1991, the Late Cretaceous of Patagonia; *Prehistoric Planet*'s
  barn-owl-coloured alvarezsaurid): a tiny (~1.3 blocks long), long-legged runner with stubby arms and one great thumb
  claw. It digs into dirt, podzol, mud and grass after insects (the one-claw dig; cosmetic), hears silverfish in infested
  stone and claws them out (mobGriefing only: the block turns back into plain stone), eats only silverfish, endermites
  and tadpoles; a night forager (sleeps by day, sees in the dark, owl-like ears hear 1.5x as far); bolts from anything big
  with a sideways jink, and its alarm call sends the whole flock running. Players: the small hunters' rule (a flock, or a
  lone one at a hurt or sleeping player); a cornered one bites back.
  Small flocks; male and female. Four feathered skins with an owl-like facial disc: Barn Owl, Neuquén, Nightjar, Ochre.
  Formula Compsognathus + Armadillo + Silverfish. Its voice is only its own recordings from the sound library; the call,
  alarm, snaps, cornered rattle, the hatchling's cheeps and the digging snuffle are made from them. Config
  `[alvarezsaurus]`; `AlvarezsaurusPoser` (the one-claw dig, the sprint, the threat); `AlvarezsaurusHarness` /
  `AlvarezsaurusSlipTest` in the anim harness, also in the leap harness.

- **Leaellynasaura** (*Leaellynasaura amicagraphica*, the polar ornithopod of Dinosaur Cove, Victoria - Early
  Cretaceous, inside the Antarctic circle; *Walking with Dinosaurs*' "Spirits of the Ice Forest"): a small pet
  plant-eater (~2 blocks long, three quarters of it tail, hips ~0.4 up) with enormous eyes. It never freezes and walks
  over powder snow, paws thin snow aside to graze the grass under it, and with its night eyes is active all night (it
  rests at midday and through snowstorms) and spots monsters in the dark at full range. A wild clan follows its
  matriarch (the eldest, drawn a little bigger) while a sentry keeps watch with soft clicks and calls the alarm - the
  clan runs; resting, each lies with its tail wrapped right round its body and the clan huddles round the matriarch (the
  huddle heals them in the cold); an alert or fleeing one springs aside from blows. Tame it by hand with ferns, sweet
  berries or glow berries: the **Winter Warden** keeps you from freezing and, in the dark, spots the monsters near you,
  calls the alarm and makes them glow. Four skins: Ice Forest (after the series), Dinosaur Cove, and two winter coats of
  fuzz, Polar Night and Hibernal. Formula Hypsilophodon + Fox + Polar Bear (stage 2). Its voice is only its own
  recordings from the sound library; the contact call, alarm, the sentry's clicks, the hiss and the snaps are made from
  them. Config `[leaellynasaura]`; `LeaellynasauraPoser` (the tail-wrap, the big eyelids); `LeaellynHarness` /
  `LeaellynSlipTest` in the anim harness and the biped feeding harness.
- **Mussaurus** (*Mussaurus patagonicus*, the "mouse lizard" of the earliest Jurassic Laguna Colorada Formation,
  Patagonia): a 6 m, one-ton early sauropodomorph (~6.3 blocks long, hips ~1.6 up) with a long neck, a small head of
  leaf-shaped teeth and a huge thumb claw. Its hatchlings (~1 block) walk on all FOUR - the trunk tipped onto longer arms,
  the hands stepping with the opposite feet - and, growing continuously, rise onto TWO legs as juveniles (Otero et al.
  2019). Herds by age (Pol et al. 2021, the oldest evidence of herding): hatchlings keep to a creche at the nesting
  ground, juveniles roam as their own cohort behind the oldest, adults alone, in pairs or small herds; females lay at
  communal nesting grounds (among the other nests, or where they hatched). A browser that rears up on its hind legs for
  high leaves (reach ~4 blocks). Adults stand their ground: a rearing display (arms raised, thumb claws out), then the
  thumb-claw swipe (a bleeding gash) and the tail swipe; the young run. Male and female; chicks imprint. Four skins:
  Laguna Colorada, Striped, Ashbed, Steppe. Formula Brachiosaurus + Rabbit + Turtle. Its voice is only its own recordings
  from the sound library (attack x2, death, hurt x2, living x3, mate_call); the contact call, alarm, rearing bellow and
  the hatchlings' peeps are made from them. Config `[mussaurus]`; `MussaurusPoser` (the four-legged hatchling, rearing to
  browse, the rearing display); `MussaurusHarness` / `MussaurusSlipTest` (feet and hands) and the feeding harness.

- **Coelurus** (*Coelurus fragilis*, the "hollow tail" of the Late Jurassic Morrison Formation; Mattel's *Jurassic World*
  Dino Rivals figure): a light, long-legged coelurosaur (~2.4 blocks long, hips ~0.67 up) and the fastest small hunter.
  It runs small prey down (rabbits, chickens, frogs, silverfish, the smallest dinosaurs and hatchlings) and takes it with
  a darting lunge on the run, gulping small prey down; scratches the grass for insects; waits at the edge of a big
  predator's kill and darts in once it has gone; runs from anything big in a darting zig-zag, jinking aside with a
  sideways hop. Players only under the small hunters' rule (a group, or a hurt or sleeping player). Tolerant of its own
  kind; male and female, a clutch of elongated eggs. Four skins: Dino Rivals (scaly) and three feathered (Morrison,
  Conifer, Como Bluff). Formula Compsognathus + Rabbit + Fox. Its voice is only its own recordings from the sound library;
  the call, alarm, snaps, cornered hiss and the hatchling's cheeps are made from them. Config `[coelurus]`;
  `CoelurusPoser` (the sprint, the tail as a balancing pole, the threat); `CoelurusHarness` / `CoelurusSlipTest` in the
  anim harness, also in the leap harness.

- **Guanlong** (*Guanlong wucaii*, the "crowned dragon": Late Jurassic Xinjiang, one of the earliest tyrannosaurs), a
  small (~3.3 blocks), long-legged, three-fingered family hunter with a tall, thin crest pierced by real openings and a
  coat of filament tufts. The crest display (side-on, head bobbing, the crest flushing - a new `_flush` overlay): rival
  males from other families duel by display and the lesser crest gives way (near equals may come to blows - bites only,
  until one gives in); males court grown females the same way and bonded pairs raise families. The fragile crest: it
  never head-butts, and a heavy blow can crack it (askew, loses every duel, heals in three days). Family calls and
  shared sight on the hunt, the family defends its young; leaps at prey (3-8 blocks) and leaps gaps; players only by
  the small hunters' rule; keeps clear of walking sauropods' feet (the Shishugou "death pits"). Four colour schemes
  (Wucaiwan, Shishugou, Crowned Dragon, Steppe); hatchlings have a small crest. Lab formula Chicken + Parrot + Wolf.
  Voice from its own sound-library recordings only; the missing family call, roar, threat hiss, crest-display call,
  snaps and hatchling peep are made from them. Config `[guanlong]`, Jade lines, handbook chapter, JEI info, harness
  (GuanlongHarness + slip test, leap and swim cases).
- **Majungasaurus** (Late Cretaceous Madagascar; *Planet Dinosaur*, *Jurassic Fight Club*, the *Jurassic World
  Evolution* games), a natural carnivore from the lab (stage 2: Carnotaurus + Goat + Hoglin): a stocky abelisaurid
  (~8.5 blocks long, hips ~1.7 up) with a short, broad skull, rough nasals, a single rounded horn on its forehead and
  vestigial arms that waggle when it is roused. Bite and hold (prey its size is pinned and worried; bigger prey - young
  sauropods, duck-bills - is held on to at the flank, slowed and bleeding); cannibalism (it hunts the young and the
  wounded of other families of its kind, any stranger when starving, and eats the dead of its kind; parents defend their
  young, the young avoid strange adults); the horn display and horn shove (two that aren't hungry settle a contest, the
  weaker gives way); an ambush from cover with a short rush (it gives up long chases); a sauropod hunter. Hunts players
  on sight. Four skins (Evolution, Maevarano, Tsingy, Mahajanga), its own model, MajungasaurusPoser, eggs, handbook
  chapter, Jade lines, config `[majungasaurus]`, and voices from its own sound-library recordings (the bites, the
  growl while it holds on and a second roar derived from them).

- **Segisaurus** (*Segisaurus halli*, Early Jurassic Navajo Sandstone of Arizona; InGen's genome list, *The Lost World:
  Jurassic Park* on the Game Gear, *Jurassic World Evolution 2*): a goose-sized coelophysoid (~1.15 blocks long, hips
  ~0.36 up) with the kinked coelophysoid snout, long arms and powerful legs - a desert sprinter and a **pet**. Wild: small
  flocks hunt rabbits, chicks, frogs, tadpoles, silverfish and endermites with a little leap, snap up insects and
  scratch beetles out of the sand; players only under the small hunters' rule. In hot biomes it gets out of the midday
  sun (shade, or a hollow scraped in the sand where it hunkers down like a "sitting hen"), and pants with a fluttering
  throat when caught in the open; it takes **sand baths** (clearing harmful effects). Tamed by hand (raw rabbit or
  chicken): the **Dune Scout** - it excavates suspicious sand and gravel near its owner (the archaeology loot pops out as
  if brushed), digs finds out of desert sand (loot table `gameplay/segisaurus_dig`) and brings them over, and warns of
  hostile mobs its owner can't see, with the direction and distance. Four skins: Navajo, Tsegi Canyon, Game Gear (scaly)
  and Ghost Dune. Formula Dilophosaurus + Rabbit + Camel. Its voice is only its own recordings from the sound library;
  the call, alarm, snaps, second hurt cry, the hatchling's cheeps and the "find" chirp are made from them. Config
  `[segisaurus]`; `SegisaurusPoser` (the sand bath, digging, the gular flutter); `SegisaurusHarness` /
  `SegisaurusSlipTest` in the anim harness, also in the leap harness.

- **Spinoraptor** (*Jurassic World Evolution*: Secrets of Dr. Wu; Evolution 2's Secret Species Pack), the lab hybrid of the
  Spinosaurus and the Velociraptor: a raptor built heavier (~6.8 blocks long) with the Spinosaurus' crocodile snout and
  neck, a low sail, sickle claws and a big hooked thumb claw, a finned tail. A lab-made killer that leaves its kin the
  Velociraptor alone; a pack (bark calls, shared sight, the pack's flank); a pounce that pins and bleeds; the sail
  display before it attacks (the sail rises and flushes); swims, fishes and lunges out of the water; a toughened hide
  (immune to slowness, weakness, poison, blindness, nausea, darkness and dinosaur venom, missiles do 40 % less);
  content with its kind, agitated when kept alone (it calls, roams and breaks out of fences and glass). Four skins:
  Evolution, Arid, Lux (bioluminescent: it glows in the dark) and Marsh. Formula Spinosaurus + Velociraptor. Its voice
  is only its own Spinoraptor recordings from the sound library; the roar, bite, threat hiss and the hatchling's chirp are made from them.
  Config `[spinoraptor]`; `SpinoraptorHarness` / `SpinoraptorSlipTest` in the anim harness, also in the leap and swim
  harnesses.

- **Ankylodocus**, the eighth lab hybrid (Ankylosaurus + Diplodocus; *Jurassic World: The Game*, *Jurassic World
  Evolution*'s Secrets of Dr. Wu, *Evolution 2*, *Evolution 3*): a ~27-block Diplodocus clad in an Ankylosaurus'
  armour, on the shared sauropod body. **The flail** - it plants itself side-on and swings the club at the end of its
  whip tail: a wave runs down 15 tail joints and the club comes round last and fastest; what the club really passes
  through (the server follows the drawn swing, `AnkylodocusClub`) gets a crushing blow and a Broken Bone, a big
  predator staggers, and the thick of the tail sweeps things aside. Chainmail osteoderms (arrows glance off, the belly
  is bare), spikes that hurt whatever bites it, a warning swing that sends ordinary predators away, ground-shaking
  footfalls, a half-rear (too heavy for the tripod). A plant-eater that only defends itself - no lab hybrid's killing
  temper; nothing hunts a healthy adult. Alone or in groups of up to three. Four colour schemes (Wu, Game, Ironclad,
  Rust), its own model, egg, handbook chapter, Jade lines and config `[ankylodocus]`; its voice from the sound library's
  Ankylodocus recordings only (the warning bellow, rumble, calf, club grunt and sneeze derived from them). Anim harness:
  `AnkydocHarness` (every gait, state and action, the swing both ways: feet planted, the drawn club and tail = the
  server's).
- **Rugops**, the "wrinkle face" abelisaurid of Niger (DNA: Carnotaurus + Fox + Armadillo, stage 2). A short, tall,
  deeply wrinkled face with the two rows of nasal pits, a fleshy nasal crest and armour-like bumps on the snout. A
  **scavenger**: it smells deaths from ~64 blocks, meat and wounded creatures from afar, and **steals kills** from
  bigger predators (a dash in, a snatched mouthful, a run with the meat in its jaws) or drives smaller ones off theirs;
  a **face display** (the crest swells, the face flushes - a new flush overlay); an **opportunist** that goes for the
  wounded and bites them harder but **sizes up** a strong, well-armed player before it commits; head-butting contests
  with its own kind; prey for the giants. Four skins (Echkar, Vulture, Sahara, Tegama), eggs, handbook chapter, Jade,
  JEI, config `[rugops]`, `RugopsPoser` and its anim harness; its voice only from the library's Rugops recordings (roar,
  hiss, growl, call, sniff and hatchling derived from them).
- **Raphus rex (the DodoRex, ARK: Survival Evolved)**, a lab-made hybrid of the T. rex and the dodo (DNA: T. rex +
  Chicken). The T. rex's body with a dodo's head: a huge hooked beak lined with tomial "fangs", a feather crest, a
  feather coat over the back, neck and thighs with bare skin on the face, throat, belly and tail, scaly dodo legs, a
  curly tail tuft and stubby wings. A killer like the other hybrids: its **crushing beak** wrenches shields aside and
  grinds armour, it **hooks and flings** smaller prey, puts on a **feather display** (coat puffed, wings spread - small
  creatures scatter), its **charge is clumsy** (a miss and it stumbles) and it is a **greedy dodo** - dropped fruit can
  lure it off the chase (less each time). Binocular vision, swims like a T. rex, struts and head-bobs, preens,
  dust-bathes and booms. Four skins (ARK, White Dodo, Slate, Nightfall), eggs, handbook chapter, Jade, JEI, config
  `[raphus_rex]`, `RaphusRexPoser` and its anim harness; its voice is made only from the sound library's Raphus rex recordings.
- **Smarter hunting.** The hunters no longer just run at where their quarry is: they run to where it is going
  (intercept), re-plan only when that has really changed, steer straight in over open ground for the last stretch,
  lunge the last gap, brake into a hairpin instead of circling, meet a quarry dodging round a tree trunk head-on from
  the other side, and keep on along its line when it slips out of sight. Packs share a plan - a driver, flankers on
  the side you aren't watching, one waiting ahead, a raptor's feint, then all in at once from different sides with no
  pile-ups; hunters drive their quarry into walls, cliffs and water. A non-swimmer runs along the bank to where a
  swimming quarry will come out; a quarry up a pillar or a tree is waited for out of its sight; a raised shield is
  flanked. Each species hunts in its own style (persistence, sprint, ambush rush, the heavy brutes' interception).
  After losing you they search along the way you ran and the cover there, then give up with a frustrated roar. Prey
  runs smarter too: away into open space, toward its herd or the water, never into a dead end, and small prey jink.
  New `[hunting]` config section (`packTactics`, `interception`, `cornering`, `smartPrey`, `searchSeconds`,
  `siegeSeconds`, `debugLog`); Jade shows the tactic ("Hunting Steve (flanking left)"); new handbook tips. Tested
  by a new tactical simulator in the harness (`HuntSimTest`, old vs new numbers).
- **Smarter movement for every land animal** (config `[movement]`). Paths are planned for the animal's real body: big
  animals thread trees where they fit and never try a gap too narrow, prefer open ground, keep room for the head. Agile
  animals (raptors, the small bipeds, the Smilodon...) leap gaps of 2-4 blocks - holes, ravines, streams, lava (never
  into it) - hop up 2-block ledges like foxes and pounce; big theropods step up 1.5 blocks and stride over 1-block gaps;
  heavy animals walk round. Big animals chasing, fleeing or charging crash through leaves, bushes, flowers, tall grass,
  crops and vines (mobGriefing); never logs, walls or fences. They run in straight lines, slow before sharp corners
  instead of circling, accelerate and stop smoothly, turn by size, and get themselves unstuck (leap, sidestep, back up,
  re-plan round the obstacle) instead of pushing against a tree. Leap crouch, flight and landing poses on every leaping
  body plan. New handbook advice in Staying Alive.
- **The food chain with every vanilla mob.** Data-driven: new entity type tags (`#prehistoricreborn:small_prey`,
  `medium_prey`, `large_prey`, `fish_prey`, `marine_prey`, `inedible`, `hostile_foes`, `apex_foes`, `neutral_mobs`,
  `avoid`, `dangerous`, `never_target`, `dino_hunters`, `flier_snatchable`, `flier_unsnatchable`) classify every 1.21.1
  living entity; datapacks can add other mods' mobs, and unknown mobs fall back on their class and size. Predators hunt
  vanilla prey by their size class (a raptor takes sheep and pigs, a Carnotaurus horses and camels, a T. rex sniffers);
  the undead, slimes, golems and illagers are fought, never eaten. Natural predators now take on monsters that come
  close or go for them, their young, their pack or their owner - when they are big enough (only the big ones fight iron
  golems and ravagers); everyone keeps away from fizzing creepers, and wild animals never pick a fight with the warden,
  the wither or the dragon (the lab hybrids still attack everything). Vanilla mobs react: prey animals, fish and traders
  run from predators that could eat them, villagers panic (steadily: a brain behaviour keeps the predator in their
  hostile memory every tick), wild wolves / foxes / cats / ocelots / polar bears hunt the smallest dinosaurs and
  hatchlings (never owned ones; the hatchling's parents and pack defend it), iron golems defend villagers. Keeping away
  from creepers and bosses is a top-priority goal, so it never fights the stroll / herd / hunt goals. Tamed pets go for monsters that go for their owner;
  tamed animals never attack their owner's other pets or villagers. New config section `[food_chain]`: `enabled`,
  `huntVanillaAnimals`, `fightHostileMobs`, `vanillaMobsReact`, `villagersArePrey`, `fliersSnatchMonsters`. New
  handbook chapter "The Food Chain"; README "Food chain & vanilla mobs"; `tools/foodchain_check` (tags vs. the full
  1.21.1 mob list and the size tables).
- **Fliers carry only what is smaller than themselves.** Every flier compares both real, scaled hitboxes: the victim must
  be under 3/4 of its own body volume and within its lift. The Dimorphodon no longer picks up chickens, rabbits, frogs,
  cats or foxes (all bigger than it) - only chicks, kits, silverfish, endermites, stranded tadpoles, Microraptors,
  Microceratus and hatchlings; no flier lifts a dinosaur its own size. What they may carry is the `flier_snatchable` tag
  (turtles, wolves, armadillos, axolotls, cows for the Mutadon and Quetzalcoatlus, llamas for the Quetzalcoatlus...); the
  big three also snatch and drop monsters they are fighting (zombies, skeletons, small slimes), never eating them.

- **Real swimming for the animals that swim.** The Spinosaurus, Baryonyx, Suchomimus, Ceratosaurus, T. rex, the four
  duck-bills, the seven sauropods, the Dimetrodon and the Smilodon are faster in the water, in proportion to the
  animal (the Spinosaurus faster than it walks, a sauropod at half its pace), float smoothly at their own depth with the
  back awash and the head out, cross rivers and lakes on their way, chase and bite in the water, haul themselves up the
  bank instead of sticking at a one-block lip and only leave the water when they are done there. The Spinosaurus cruises
  submerged now and then; the fish-eaters dive after prey under the water; all come up for air. New `[swimming]` config
  section (on/off, diving, speed multipliers). The other animals keep the plain keep-afloat.
- **Swimming animations for every body plan**: a theropod's alternating hind-leg strokes (feet fanned on the power
  stroke, folded on the recovery) with the tail sculling and the arms tucked; the Spinosaurus' tail-propelled
  undulation with the legs trailing and the snout skimming, gliding under water; the duck-bills' tail and four-limb
  paddle with the crest held high; the sauropods' buoyant fore-limb punting with the neck up like a snorkel; a heavy
  dog-paddle for the horned and armoured dinosaurs, a big cat's for the Smilodon; the Dimetrodon's crocodile sweep.
  Treading water, turning, wading and hauling out, all blended without pops; a splash and a paddling sound with each
  stroke.

- **Pachycephalosaurus: no hiding from it.** Taunt one - hit it, throw or shoot anything at it (even a snowball or an
  egg), keep coming after its warning display, or ring a bell / blow a goat horn / play a note block near it - and it
  holds a grudge (2 minutes; Jade shows it). Hide in a house or behind a fence and it comes through: it walks up to the
  door, gate, trapdoor, fence, wall, glass pane or iron bars in the way (new block tag
  `#prehistoricreborn:pachycephalosaurus_barriers`), sizes it up, paws the ground, backs off and charges, ramming it
  until it breaks - each ram cracks it further (glass pane 1 ram, wooden fence / gate 2, wooden door 3, wall 4, iron
  door 6) - then bursts through (whoever hid right behind takes the full ram) and the chase goes on. A loud noise from
  the other side of a door or fence brings it through the same way. With `mobGriefing` off it never breaks a block: it
  pushes wooden doors, gates and trapdoors open with its dome, and rams a fence, wall or iron door only in vain before it
  gives up. New config (`[pachycephalosaurus]`): `barrierRam`, `grudgeSeconds`, `tauntByProjectiles`, `hearsNoises`,
  `noiseRange`, `ramIronDoors`, `barrierToughness`, `barrierDrops`, `futileRams`.
- **Pachycephalosaurus animations** for all of it (new `PachycephalosaurusPoser` over the shared rig, so the shared
  template is untouched): listening to a noise, the ramming stance, pawing the ground, backing up, the head-down charge,
  the impact and recoil, the dazed head shake, smashing through with a head toss, nudging a door open - with leg IK that
  keeps both feet planted (the anim harness checks it: planted feet held to 0.02 px).
- **The snatch** for the flying hunters - the **Pteranodon**, **Quetzalcoatlus**, **Mutadon** and **Dimorphodon** share
  one system (`entity/flight/`): they stoop on prey out in the open, grab it (in the feet or the beak, as suits the
  species and the prey), carry it up in laden, harder-flapping flight and drop it from a height. The three big ones
  take players they are hunting and farm animals they can lift (sheep, pigs, goats, calves - a cow for the biggest);
  the Dimorphodon only small animals (chicks, rabbits, frogs, cats, foxes, the young). For **players the drop is
  painful but never fatal**: from the grab until they land, the fall (and the talons) can take them down to half a
  heart, never further; afterwards the flier leaves them alone for a while. **Animals** are dropped from a killing
  height; if the fall kills one, the flier lands at the carcass and **feeds** - eating the meat it dropped (wool,
  leather and feathers are left) and healing; one that survives is grabbed again or finished on the ground. Struggle
  free by hitting it or pressing sneak again and again (the action bar shows how close you are); it also lets go when
  badly hurt, in water, knocked out of the sky or out of breath. Multiplayer-safe (the grip is vanilla riding; logging
  off, dying, teleporting or changing dimension just ends it; nothing is held inside blocks).
- **Snatch animations** for all four, per species (`SnatchAnimator` through `PteranodonPoser`, `QuetzalcoatlusPoser`,
  the new `MutadonPoser` and `DimorphodonPoser`): the stoop, the braking flare and grab, laden flight (clutching legs
  or a hanging neck, deeper wingbeats, a heaving body, struggle jolts), the release and upstroke, the landing at the
  kill, and feeding (dip and grip, pull and tear with a shake, the swallow) - the Mutadon mantles its wings over its
  kill, the Quetzalcoatlus gulps like a stork. All covered by the anim harness.
- Config: `[quetzalcoatlus]` and `[mutadon]` `snatch` / `snatchPlayers`, `[dimorphodon]` `snatch`; Jade shows what a
  flier is carrying off, or that it is feeding on its kill.
- **Feeding by height for every plant-eater**: herbivores, hadrosaurs, sauropods, the two-legged browsers and the
  plant-eating pets eat grass, ferns, flowers, crops, berries, moss and water plants at the ground, shrubs and low
  leaves, tree-top leaves, bamboo, sugar cane, vines, cocoa and glow berries - whatever lies inside their **feeding
  envelope**, measured on each species' real model (how high and how far in front its mouth reaches), chosen by diet
  (grazers low, browsers high) and height. They walk to where their mouth reaches the plant and eat a full meal: tall
  grass is cropped to short grass, crops reset, berries picked, flowering azaleas stripped of flowers, leaves stripped,
  stems bitten off at the top, the turf now and then grazed to dirt (nothing changes with mobGriefing off).
- **Detailed feeding animations**, synced to the plant's real position: inverse kinematics put the mouth on the plant
  (neck, head angle, a biped's bow or stretch, a hadrosaur rising onto its hind legs, a sauropod's neck down to the
  grass or up into the canopy and rearing), then the bite, the tug (grass torn upward, leaves stripped sideways, canes
  pulled down), chewing with the jaw grinding (sauropods gulp, the mouthful travelling down the neck), glances round
  between bites and the swallow; the Therizinosaurus pulls branches down with its claws.
- `python3 tools/qa/check_assets.py --unused` lists sound files, sound events, block models, textures and lang keys
  that nothing uses; `python3 tools/qa/check_links.py` checks every link, picture and #anchor in the .md files.

### Changed

- **Much smaller mod: the jar went from about 196 MB to about 79 MB.** Animal textures are shipped at 2 texels per model unit (still twice vanilla's density) and the sounds use a lighter Vorbis setting; no file, event or model changed.
- Multiplayer and single player: animals' sex and "roused" (aggressive) state are now synced, so every client sees the right look and Jade lines; an egg that hatches in the incubator updates for every player; thread-safety fixes where the client and the integrated server shared data.

- **Raphus rex formula: T. rex + Dodo.** Now that the Dodo is in the mod, the DodoRex is made from real dodo DNA instead of the chicken stand-in (hatch a T. rex and a Dodo first).

- **The mod is now MIT-licensed.** [`LICENSE.md`](LICENSE.md) puts the mod's own code, models, textures, animations,
  sounds (the sound library's recordings and everything made from them included), docs and images under the MIT
  License: anyone may use, change, share and sell it. Only third-party parts keep their own licences, listed as
  exceptions: the Citadel-derived `lib/citadel` package (LGPL-3.0-only, with the full LGPL / GPL texts kept), the
  Pixabay sounds, the Fira Sans lettering, and the Oviraptor voice and the other recordings of unknown origin (still to
  be cleared before a public release). `mod_license`, the mod metadata and the README follow; the trademark notice now
  names Studio Wildcard / *ARK* too (the Raphus rex is ARK's DodoRex).
- **Neutral names for the lab and sound sources.** The lab machine models now live in `tools/lab_art/lab_models/` and
  the Petri Dish texture in `tools/lab_art/lab_items_src/`, and the Indominus rex's attack sounds are
  `indominus_rex/attack1..2.ogg` (same recordings, same `entity.indominus_rex.attack` event); the code comments, tools
  and docs describe them neutrally.

- **Prey runs from sounds instead of going to look.** Every animal used to walk over to a sound it couldn't place, the
  plant-eaters included (the shared hearing sent each one to "investigate"; a plant-eater only cut it short when it
  was not curious - a curious one still went; a hunter's footsteps, a half-seen movement or a hit sent them over too;
  a healed one went looking for whatever had driven it off). Now each species has a sound response
  (`entity/sound/SoundResponse`): the small and mid-sized prey (Hypsilophodon, Gallimimus, the four duck-bills,
  Protoceratops, Microceratus, wild Oviraptors and Compsognathus) startle, call the alarm and **run away from where the
  sound came from** with their herd (12-24 blocks, round walls, never back toward it), then stop and watch it until all
  is quiet; the big plant-eaters (the horned and armoured ones, Therizinosaurus, Pachycephalosaurus, the sauropods)
  **turn to face it** and gather their calves (the calf ring against a creature); a hunter's roar or footfalls are met
  as if the hunter were seen; a tamed pet by its owner only glances round. Only the hunters still investigate (a blast
  flushes the Dimorphodon into the air first). Calls and displays are rate-limited, one flight per burst of noise. New
  config `[prey]` (`fleeFromSounds`, `fleeDistanceMin`, `fleeDistanceMax`, `calmSeconds`, `alarmCallCooldownSeconds`,
  `herdAlarm`); `PreyFrightTest` in the anim harness.
- **The handbook item is remodelled from its reference art** (`tools/lab_art/ref/handbook_reference.png`): a thick
  leather book with square boards over a deep cream page block, a rounded spine bulging past the boards with two
  raised orange bands wrapping onto the covers, orange corner pieces on the back board, a red forked ribbon hanging out
  of the tail by the spine and moss hanging over the tail; seen in the inventory from above its tail edge with the
  spine to the left, as in the reference. The cover (raised T. rex skeleton and footprint, orange border, moss, steel
  corner caps), spine, bands, board edges and page edges are unwarped straight out of the reference with a perspective
  transform, box-filtered and quantized (64 x 64, <= 48 colours, opaque) by `tools/lab_art/handbook_art.py`; model
  generated by `tools/lab_art/items3d.py`. The old `brass`, `cover_handbook`, `felt`, `leather_green` and `pages`
  materials are gone.
- New tools: `tools/lab_art/handbook_preview.py` renders every handbook page offline exactly as the screen lays it out
  (with Minecraft's real font, `tools/lab_art/mcfont.py`) and checks it (characters the font lacks, markup or raw lang
  keys, words broken mid-word, overfull pages, lone lines); `tools/lab_art/render_model.py` renders a block-model item
  in any display context with the game's GUI lighting.
- **Every wild meat-eater attacks players on sight.** Most big hunters already did; now the rest do too: the
  Ceratosaurus even when fed (Camp Cretaceous' `calmWhenFed` only with the new switch off), the Quetzalcoatlus on foot
  even when not hungry, the Dimetrodon after a brief sail display (2.5 s - the warning now leads to the attack; outside
  its territory it hunts at once), and the small hunters - Compsognathus, Microraptor (never before), Dimorphodon (only
  at its nest before) - in a group of 3+ or when you are hurt to half health or asleep (otherwise they skulk and
  follow). An Oviraptor pecks a player who keeps coming at its nest after the threat display. Tamed / imprinted animals
  never attack their owner; creative / spectator players and Peaceful are never attacked. New config section
  `[aggression]`: `carnivoresAttackPlayers` (true), `smallCarnivorePackSize` (3), `smallCarnivoreHurtFraction` (0.5).
- **Stealth only when unseen; a full-speed chase once spotted.** Each hunter remembers, per quarry, when it last SAW
  the hunter (a player: head / body / back inside their ~60 degree field of view, a range that grows with the animal's
  size and shrinks in the dark, a clear line of sight; mobs with their own eyes - prey animals almost all round; full
  camouflage only seen straight on under 40 blocks) - or was hit by it, roared at, charged, or heard it right beside it.
  For `stealthForgetSeconds` (30) after that the quarry is AWARE: no stalking, no opening roar - the hunter runs it down
  at full speed. An unaware quarry is stalked (crouched, silent, working round out of its view) and ambushed from close
  range; if it turns and sees the hunter, the stalk ends at once in the chase (the crouch blends out quickly into the
  run). Prey keeps grazing until it has seen the hunter (vanilla prey and the herds no longer sense an unseen stalker),
  then bolts. The fliers stoop at once on a quarry that has seen them; the Mosasaurus and the Dunkleosteus charge an
  aware swimmer directly instead of sinking away for the attack from below. Jade: "Hunting X (stalking)" /
  "(spotted)". The Dimetrodon gets a stalking pose (head, neck and tail low). `entity/ai/StealthRules` (pure Java) with
  `StealthTest` in the anim harness.

- **Swimmers (Mosasaurus, Dunkleosteus): smooth, believable swimming.** Fixed: vanilla's look control reset the body's
  pitch every tick (they could hardly climb or dive, and never showed it); the animation only saw horizontal speed (a
  swimmer climbing to breathe or charging upward looked as if it hovered); the client body yaw didn't follow a turn on
  the spot; the yaw and pitch now turn at eased rates (no jitter, no snapping), tighter when slow, and it slows inside
  its turning circle instead of orbiting a point; it levels out under the surface and above the floor; it detects being
  stuck on a wall or in the shallows and picks another way; the death no longer snaps the pitch level; the bite brings
  the jaws (far ahead of the body) to the prey instead of overshooting. New swimming animation driven by the real 3-D
  movement: a neck-to-fluke wave whose beat and size rise with speed (hover / cruise / sprint / glide), the head held
  steady, flippers sculling, stroking, angled for pitch, swept back and pinned, banking, the C-bend turn, the blow at
  the surface. The Dunkleosteus swims with its tail alone (armoured front rigid) and bites with a lightning gape-and-snap.
- **Mosasaurus hunts:** the dive-charge (it sinks out of sight, comes round below its prey and charges straight up: a
  harder strike that throws the victim up, the seize and drag under with a death roll, sometimes a full leap out of the
  water), the lunge onto the bank at prey at the water's edge (and the slide back in), boats rammed from below and the
  swimmers taken after. Each with its own animation. Fair to players: one blow can take at most 60 % of a player's
  health, a player is held under for 4 s and breaks free with a few hits. Config `[mosasaurus]` `diveCharge`,
  `edgeLunge`, `leapChance`, `ambushDamageMultiplier`, `playerHitCap`, `dragUnderSecondsPlayers`.

- **Ankylosaurus: the tail club is a real attack.** Attacked, defending its calves or facing a predator, it now plants
  itself, turns its flank and back to the enemy (pivoting, edging forward or backing up until the enemy is where the
  club comes round) and swings - left or right toward the side the enemy is on, back and forth when it is straight
  behind, flatter from the hunker. A new, detailed animation (wind-up with the weight shift and the tail curling round,
  a fast low strike driven from the hips through the stiff tail, the overshoot and the recovery; the body twisting on
  braced legs whose feet stay planted, the head tucked and watching the enemy over its shoulder) runs on one timeline
  shared by the server, so the club strikes exactly what it is seen to sweep through, when it is seen to land: heavy
  damage, thrown along the swing, a Broken Bone, predators stagger. The body holds still side-on while the head
  watches; the butt of the head is a low sideways swipe (no ceratopsian horn hook); a calf wags its little club;
  rival males' club contests no longer break off after the first blow.
- **Pachycephalosaurus**: its hitbox is now 0.6 x 1.95 (was 1.2 x 2.0) - as narrow as its trunk (the head, neck and
  tail keep their own part boxes) and under 2 blocks, so it fits through doorways, past open doors and through gaps.
  Doors, gates and fences no longer vanish at a bump while it chases you (they are rammed down); a full charge in the
  open still bursts through a weak wall in its way (`ramWalls`).
- The Pteranodon's old snatch (small victims dropped into water or taken to its chicks) is replaced by the shared
  snatch above; `[pteranodon]` `snatch` / `snatchPlayers` now switch that.
- `QuadrupedModel.java.tpl` / `HadrosaurModel.java.tpl` carry the feeding layer (every quadruped, sauropod and
  hadrosaur model re-emitted); the pets' grazing goals and the Mamenchisaurus' reach feeding use the shared meal timing.

### Fixed

- **"Stupid" movement**: big animals pathed as if their bodies were where vanilla's 1-block evaluator put them, zig-zagged
  cell to cell, got wedged on trunks they hadn't planned for (the head rides above the hitbox), overshot and orbited
  corners at speed (a raptor turned as slowly as a T. rex), stopped dead after 5 s of no progress, and re-planned from
  scratch every few ticks while chasing (jitter). See README, Movement.
- **The Paleontologist's Handbook's text.** The contents ran off the right-hand page (45 chapters in room for 15 - 30
  of them drawn below the book and unreachable) and cut long titles off ("Breeding and Gene", "Pachycephalosaur"); the
  page numbers were drawn under the arrow buttons on every page; a chapter whose title wrapped to two lines (5 of them)
  ran a line past the foot of its first page; the Taming chapter's last two icons were dropped; 34 pages began with a
  blank line, and paragraphs left 38 lone first lines at a page foot and 46 lone last lines at a page head; three
  config names were broken mid-word; "Pachycephalosaurus" broke mid-word as a bold title. Now: the contents run over as
  many pages as they need, grouped by section (The Guide, Small Dinosaurs, The Hunters, Lab Hybrids, The Fliers,
  Plant-eaters, Duck-bills, Sauropods, The Seas, For Operators), long titles wrap beside their page number; page numbers
  sit centred under each page and take you back to the contents when clicked (or Backspace / Home; End goes to the last
  page); the arrows hide at the first and last spread; chapters are paginated with the real font's measurements (titles
  and icon rows of any height, no lone lines, a sub-heading never ends a page); bullets and numbered steps have a
  hanging indent; one-line sub-headings ending in ":" ("Wild:", "As a pet ...:") are set in the title colour; the
  chapter icons show their tooltips.
- **Stale handbook text:** the Pachycephalosaurus' grudge and door ramming (pane 1 ram, fence / gate 2, wooden door 3,
  wall 4, iron door 6; mobGriefing off pushes doors open; the 15 s noise-call cooldown), the Mosasaurus' dive-charge,
  bank lunge and player limits (no longer "never comes out of the water"), the swimmers (T. rex, Smilodon, Dimetrodon
  swim after you; Suchomimus added to the hunters the duck-bills can't escape by water), the duck-bills added to the
  breeding list and to the calves that imprint, a fuller T. rex chapter, the Formulas list without a blank line between
  formulas, the Commands chapter rewritten and the food chain / Ceratosaurus config names replaced by plain words.
- **A tamed Oviraptor (and every small pet) no longer sees its owner as a threat.** The pets' checks only knew the owner
  as the player themself, so a tamed one still hissed, startled and went over to look at the owner's thrown eggs and
  snowballs, arrows and mount (the hearing only skipped sounds made by the owner's own body, or with no maker within 6
  blocks); gave the threat display - and pecked - at an imprinted dinosaur, a pig or a strider the owner rode, or an
  animal on the owner's lead, near its nest; gave the alarm call (Microceratus, Microraptor: ran; Hypsilophodon: warned
  the owner and ran) at the owner's own Pteranodon, imprinted raptor or herbivore friend; and the Microceratus' early
  warning flagged the owner's own hungry Pteranodon or raptor as danger. One decision now covers every warn / hiss /
  startle / flee / threat-display / nest-guard path (`entity/pet/PetTrust`, tested in the anim harness): the owner and
  the owner's side - what they throw or shoot, what they ride or lead, their other tamed / imprinted animals and their
  scoreboard team - are never a threat. A brooding Oviraptor lets its owner walk up and take the eggs and chirps at them
  instead of the display; every pet greets its owner (a chirp and a cocked head) when they come back to it. Other
  players still get a tamed Oviraptor's warning at its nest, never its beak; a wild one pecks a player who keeps coming
  (`carnivoresAttackPlayers`), as before. An animal of the owner's that turns on them (a raptor) is no friend.
- **Pachycephalosaurus: its angry call no longer spams when a bell keeps ringing.** Every ring (a redstone clock, a
  villager, a player spamming it, several bells, note blocks on a clock) set off the shared hearing's alert snap,
  startle and snarl - all its threat snort - every second or so, and restarted the listening stance (head cock and
  grunt) and the snorts at the door over and over. It still reacts to the noise (turns, goes for it, rams through to
  it, the grudge), but the angry call and the display that goes with it come at most once every 15 seconds per animal
  (new config `[pachycephalosaurus] noiseCallCooldownSeconds`), it only stops to listen again for a noise somewhere
  else, and a herd takes turns instead of all calling in the same tick. Real blows aren't limited; no ambient grunts
  in its listening stance.
- **Pachycephalosaurus: it now really gets into the house.** A taunted one used to stop outside and just roar: a door
  up a step or a stair, a slab threshold or a carpet in front of or behind the door hid the doorway from it (it
  measured its run-up only on ground exactly level with the door, with nothing at all underfoot), so it found no way
  in; and near a house its head box (2.2 blocks up, higher than a doorway) stopped it short of every doorway - an open
  door it could not walk through, and the chase gave up with a bellow. It now finds its footing as you would (steps up
  and down, slabs, carpets, path blocks), rams down the door, then **barges in** - a lunge and a head-low drive
  straight through the middle of the doorway (a new animation) - and **chases you room to room**, butting you with the
  dome and ramming (or, with `mobGriefing` off, pushing open) each door you shut behind you; back outside, the ordinary
  fight takes over. Charging after someone under a roof it no longer smashes the walls - only the barrier it rams is
  ever broken. A door someone opens while it is battering it counts as open (it goes straight in), an open door is
  never picked as a barrier, and a plank wall is rammed only if there is no door, gate or fence to go through.

### Removed

- **One licence file.** `LICENSE-LGPL-3.0.txt`, `LICENSE-GPL-3.0.txt` and `NOTICE.md` are merged into
  [`LICENSE.md`](LICENSE.md): the mod's licence and its exceptions, the trademark notice, every third-party notice
  (unchanged) and the full LGPL-3.0 and GPL-3.0 texts as appendices. The jar ships it as
  `META-INF/licenses/LICENSE.md`; the `lib/citadel` headers, the mod metadata and the docs point to it.
- **Pose and swim renders out of the repository.** The per-animal `docs/images/<animal>/poses/` and `swim/` pictures
  (682 files, about 12 MB) were only for checking animations by eye: `tools/docs_images/render.py --poses` and
  `render_swim.py` now write them to `build/docs_images/` instead. The docs list the poses as text.
- **Unused text.** 201 lang entries nothing shows: the spawn eggs', the eggs' and the Targeting Laser's hover-text
  lines and the Handbook's second line (their text stays on the JEI information pages), and two keys left over from
  older versions (`message.prehistoricreborn.pteranodon.snatched`, `jade.prehistoricreborn.pteranodon.carrying`).
- A duplicate download copy in the sound library (`carnotaurus_threat (1).ogg`).
- **Dead code.** About 50 unused methods (getters nothing called, two unused `FoodChain` checks, `LabItem.addUsageLines`,
  `MachineKind.byId`, ...), write-only fields, unused locals, parameters and imports in the mod; the never-called
  drawing helpers in `tools/lab_art` (`pixel.py`, `gui.py`, `items3d.py`) and unused imports in the generators; the
  superseded `tools/sound_tools/indoraptor_snow_steps.py`. No behaviour change: every generator writes the same files.

## [1.0.0] - 2026-12-02

The first full release: **41 new animals (49 in all)**, the genetics lab every animal now comes from, six small pets,
a flying mount, and the shared frameworks the new animals are built on. Minecraft 1.21.1, NeoForge 21.1.1 or newer,
Java 21; no other mods needed (Jade and JEI are supported).

### Added

- **41 new animals**, each with its own model, four colour schemes (unless noted), sounds from the sound library's recordings, a
  lab formula, a config section, Jade lines, JEI pages and a handbook chapter:
  - **Carnivores**
    - **Velociraptor** - pack hunter that barks the pack together, flanks and pounces sickle claws first, opens wooden
      doors; partly tamed by raising it: a hatchling imprints on you, the new **Raptor Clicker** calls it or sends it
      after a target, but turn your back on one and it may test you.
    - **Giganotosaurus** - the biggest land carnivore: a slashing bite that bleeds (new **Laceration** effect), body
      slam, ground-shaking stomp, scent tracking; seeks out and challenges the T. rex.
    - **Spinosaurus** - the sail-backed river hunter: lies in wait under the water and bursts out at the bank, catches
      fish, and hunts down every T. rex (the neck-snapping finisher).
    - **Baryonyx** - hooks fish out of rivers with its thumb claw, swims after you, ignores fire; siblings raised
      together form a pack and avenge each other.
    - **Suchomimus** - the crocodile mimic: stands in the shallows like a heron, snaps fish out sideways, drags you
      toward the water; gives way to the Spinosaurus.
    - **Allosaurus** - the hatchet bite that bleeds; lets big prey bleed out before going back in; hunts in loose
      groups; raids lit camps at night.
    - **Carnotaurus** - the bull charge and horn ram (it turns badly at speed), chameleon skin by night, hunting pairs.
    - **Ceratosaurus** - lurks in the water and lunges, blade teeth that bleed, osteoderm armour; rival of the
      Allosaurus, afraid of the Spinosaurus and of lava.
    - **Herrerasaurus** - one of the first dinosaurs: ambushes from cover and in the dark, pounces, grips its prey in
      its jaws; a loner.
    - **Compsognathus** - timid alone, bold in a pack: swarms the weak with venomous nips, scavenges, steals shiny
      things; a **small pet** that fetches, keeps watch for monsters and harasses your foes.
    - **Microraptor** - the four-winged glider: climbs trees and strikes from a glide, drawn to lanterns; a **small
      pet** that rides on your shoulder, breaks your fall and spots hidden monsters.
    - **Smilodon** - the sabre-toothed cat (a mammal, grown in an embryo pod): ambush, pounce, pin and sabre stab,
      prides that hunt big game together; four coats, Ice Age's Diego among them.
  - **Omnivores**
    - **Oviraptor** - the first pet: tame it with eggs; an egg thief that brings you the eggs it finds, broods its
      clutch in a twig nest with a wide-armed threat display, and lives in flocks that call the alarm (male and
      female skins).
    - **Gallimimus** - the fastest runner: flocks that wheel together, stampedes that leap logs and bowl you over,
      prey for every big hunter.
  - **Herbivores**
    - **Triceratops** - grazes, herds, warns you off then charges, defends its calves, locks horns; lilac makes it
      sick (milk cures it).
    - **Styracosaurus** - a nasal-horn charge that bleeds, a spiked frill that hurts whatever bites it, rings its
      calves against predators.
    - **Sinoceratops** - gentle and curious (sniffs and licks you when you lie down), calmed by food, rams free of a
      biting predator, stampedes from lab hybrids.
    - **Protoceratops** - clamps its beak on a raptor (new **Broken Bone** effect), nesting colonies; a **small pet**
      that guards you, digs up finds in sand and gravel and excavates suspicious blocks.
    - **Microceratus** - the tiniest ceratopsian: skittish herds that scatter and hide; a **small pet** that forages
      for you, warns you of danger from afar and decoys your attackers.
    - **Stegosaurus** - the thagomizer that bleeds, plates that flush red when alarmed, easily startled, guards its
      calves.
    - **Ankylosaurus** - armour that arrows glance off, a bone-breaking tail club, hunkers down; a big predator can
      flip it onto its back.
    - **Pachycephalosaurus** - the dome ram: knocks you out of boats and minecarts, smashes weak walls, head-butting
      contests between males.
    - **Hypsilophodon** - herds with a lookout and a zig-zag escape sprint, raids farms; a **small pet** that runs
      with you (Speed I), digs up roots and leads you home with a compass.
    - **Therizinosaurus** - metre-long scythe claws that bleed and impale giants; near-blind, so keep still and it
      loses you.
    - **Parasaurolophus** - the crest alarm call that sets every plant-eater running, stampedes on two legs, mixed
      herds.
    - **Corythosaurus** - a booming call that gathers the herd, the breeding crest display, escapes into deep water.
    - **Edmontosaurus** - huge migrating herds, the stand-off against a hunter, survives tail bites and wears the
      scars.
    - **Lambeosaurus** - sentinels that stand watch on their hind legs in turns, two alarm calls (runs from big
      hunters, mobs small ones).
    - **Brachiosaurus** - true scale (13 blocks tall): browses the tree tops, rears up and lands with a thud, eats from
      your hand - and sneezes; the herd song.
    - **Diplodocus** - ~26 blocks long: the whip crack that lashes 13 blocks behind, rears up in a tripod, sweeps its
      neck across the ground; hatchlings hide in the forest.
    - **Apatosaurus** - a supersonic tail crack, the herd mourns its dead, stampedes from fire and blasts.
    - **Mamenchisaurus** - the longest neck: feeds across rivers and ravines from one spot, loves bamboo, the
      lookout's alarm, a tail club; riders panic the herd into a stampede.
    - **Camarasaurus** - spoon teeth for the tough plants others leave, herds that migrate in a column, calves that
      hide, a crushing stomp.
    - **Nigersaurus** - the "Mesozoic cow": mows paths through the grass with its 500-tooth muzzle and sheds worn
      teeth; swims to escape.
    - **Dreadnoughtus** - the heaviest animal in the mod: fears nothing, osteoderm armour, a tail swipe that sends you
      flying, earth-shaking steps, walks through forests, eggs in warm ground.
  - **Prehistoric creatures (not dinosaurs)**
    - **Pteranodon** - the one **flying mount**: tame it with fish (or hatch it), saddle it and fly; fishing dives,
      snatches prey and carries it off, colonies.
    - **Quetzalcoatlus** - the largest animal ever to fly, true scale: knocks elytra fliers and Pteranodon riders out
      of the sky, stalks the ground and swallows prey whole, rides the thermals.
    - **Dimorphodon** - a little toothed pterosaur that clings to trunks and cliffs, makes short frantic flights and
      mobs whatever threatens its nest.
    - **Mosasaurus** - giant of the lagoon: never leaves the water, breaches at prey, drags you under, capsizes
      boats; live young.
    - **Dunkleosteus** - the armoured Devonian fish: bony blades that cut through armour and shields, suction-fast
      jaws, a soft rear; coughs up bones, suffocates on land.
    - **Dimetrodon** - the sail-backed synapsid: basks to warm up (sluggish when cold, fierce when warm), ambushes at
      the water's edge and in the dark, a territorial sail display.
- **Genetics lab** ([docs/GENETICS_LAB.md](docs/GENETICS_LAB.md)), ported from the original egg chain without its world
  generation: the DNA Extraction Syringe and seven machines (DNA Extractor, Sequencer, Combinator / Hybridizer,
  Synthesizer, Embryonic Machine, Embryo Calcification Machine, Incubator) with the original lab machine models, newly textured and
  animated, and new jungle-research-station menus; no power needed. 49 formulas in three tiers (stage 1: Minecraft
  animals; stage 2: plus a hatched animal; the five hybrids), Hatched Eggs, the lab items, and the operator commands
  `/prehistoricreborn dna` and `/prehistoricreborn formula`.
- **Genes and sexes**: inherited size, damage, health and speed and a 30-letter genetic code (the original one, with its two
  bugs fixed); males and females, sex-changing species (Dilophosaurus, Velociraptor, Indominus rex, Indoraptor) and
  asexual ones that lay an egg alone (Scorpios rex, Distortus rex); the Incubator's temperature sets the sex.
- **Paleontologist's Handbook**: an in-game field guide given on first join (craftable from Book + Egg + Bone), with a
  chapter for every animal.
- **Small pets** (`entity/pet/`): one shared pet system for the six small dinosaurs - taming by hand-feeding with each
  species' own food preferences, sit / follow / wander orders, defending the owner, fetching, a companion ability each.
- **Flying mount framework** (`entity/mount/`): riding controls, flight physics and stamina for the Pteranodon.
- **Shared herbivore brain and quadruped rig** (`entity/herbivore/`, `QuadrupedModel.java.tpl`): grazing, herds,
  territorial warnings, defence, rival contests, calves that imprint, the calf ring, migrations and taking to the
  water; IK-planted four-legged gaits.
- **Shared hadrosaur brain and rig** (`HadrosaurDinosaur`, `HadrosaurModel.java.tpl`): the alarm call, stampedes,
  mixed herds, sentinels, rising onto the hind legs to run.
- **Shared sauropod body and animation layer** (`entity/sauropod/`, `SauropodAnimator`): neck and tail hitboxes,
  browsing high, rearing and the thud, trampling, hand-feeding, the sneeze, the herd song.
- **Swimmer framework** (`entity/marine/`, `MarineModel.java.tpl`, waterloggable eggs): 3-D swimming, breathing air or
  water, stranding, the breach, dragging prey under.
- **Shared river fishing** (`RiverFishing`) for the Baryonyx, Suchomimus and Dimetrodon.
- **New effects**: Laceration (bleeding, deepens with each wound) and Broken Bone (slower, weaker jumps); milk cures
  both.
- **Jade support** (optional): sex, age, genes and each species' state on every animal; egg hatching progress; lab
  machine status.
- **JEI support** (optional): a category for every lab step and formula, machine catalysts, clickable progress arrows,
  and an information page for every item, egg and spawn egg.
- The mod's logo in launchers and the mod list, the new creative tab icon and block-letter title, new branding (logo,
  banner, emblem, wordmark, social preview) and animated GIFs of the original animals in the docs.
- A build check that fails if `gradlew` loses its executable bit.

### Changed

- **A much smaller mod**: the HD skins are now stored as 256-colour indexed PNGs (same resolution, no visible difference), cutting the textures - most of the jar - to about a fifth of their size (`tools/release/optimize_textures.py`).
- **No animal spawns in the world any more.** Every animal is grown in the Genetics Lab from DNA and hatched from its
  egg (or placed with a spawn egg in creative). A datapack can still add wild spawns with a NeoForge `add_spawns` biome
  modifier.
- **Predators and prey reworked.** The six lab-made hybrids attack everything they see, hungry or not, sparing only
  their own pack and young; every other hunter hunts for food (about a minute after its last meal) and fights back
  when attacked. Predators ask their quarry whether it is fair game, so small dinosaurs and babies are prey, big
  plant-eaters only when alone or weak, and plant-eaters are never rivals. Once a hunter breaks cover its prey bolts,
  and the hunter runs it down.
- **Sounds rebuilt from the sound library**: new footsteps for every animal with its own steps, complete recordings in
  place of missing, borrowed, cut-off or clipped ones, and every sound levelled so it no longer distorts.
- **Faster and lighter**: the glow pass draws only the glowing parts, teeth are skipped at a distance, posing a model
  allocates nothing, sight checks do the cheap tests first, the hearing system skips sounds nobody can hear, log text
  is built only when written (and `verboseLogging` is off by default), and every texture is losslessly recompressed.
- The creative tab has one banner per section, with every section filled.
- Small pets' stomps, tail swipes and headbutts are light single blows instead of the big predators' area attacks.
- The README, the roadmap, the pictures index, the marketplace pages and the third-party notices cover all 49 animals.

### Fixed

- The build: `MarineAnimal` no longer overrides `LivingEntity.canBreatheUnderwater()`, which is final in 1.21.1 (a
  fish's air is topped up each tick instead).
- Wild Dilophosaurus, Mutadon and Oviraptors never bred on their own.
- The big predators fought small dinosaurs to the death but never ate them; any dinosaur now fights back against
  another that attacks it.
- A pet Oviraptor could eat the eggs it had just brought its owner.
- The Dilophosaurus, Mutadon and Oviraptor dropped nothing.
- The Oviraptor clutch hatches two or three chicks, as its nest suggests.
- The planted fore feet of the quadruped and hadrosaur rigs no longer slide on a sloping trunk.
- `gradlew` and the animation harness script are executable again on Linux and Mac.

### Removed

- The biome spawn tags and biome modifiers (see the lab-only change above).
- The creative tab's "COMING SOON" banners.
- Dead code and files: unused methods and imports, an unused Citadel interface (`IScaleable`) and helpers, unused
  translation keys, and an old pose-render script superseded by `tools/docs_images/render.py`.

## [0.5.0] - 2026-11-30

The first public release, for **Minecraft 1.21.1** on **NeoForge 21.1.1 or newer** (Java 21). No other mods are needed.

### Added

- **Eight animals**, each with its own model, skins, sounds, AI and animations:
  - **Indominus rex:** 8 colour variants, chameleon-style camouflage and the "pretend to give up" ambush.
  - **Tyrannosaurus rex:** 6 variants, males and females, and T. rex packs that team up.
  - **Scorpios rex (E750):** climbs, uses its venom spines and pounces.
  - **Distortus rex (D-Rex):** six limbs, knuckle-walks and grabs and holds its prey.
  - **Vastatosaurus rex (V-Rex):** males, females and juveniles, crushes prey in its jaws and lies in wait.
  - **Indoraptor:** opens wooden doors, uses buttons and levers to open iron doors, crouches through doorways, plays dead and answers the Targeting Laser.
  - **Dilophosaurus:** frill display, a venom spit that blinds and slows, and pack calls.
  - **Mutadon:** a flying raptor with leathery wings. It perches up high, dive-attacks from the air, runs and pounces on the ground, catches itself when it falls and hunts in packs.
- **The same senses and brain for all of them:**
  - Eyesight-only targeting, so you can hide.
  - Realistic hearing of sounds and vibrations.
  - Hunting phases, retreat-heal-return, territories and rivalries.
  - Swimming, sleeping, nests, eggs and breeding.
- **A procedural animation system:**
  - Gaits with planted feet and leg IK.
  - Secondary motion, keyframed attacks, and smooth transitions between states.
- **Multipart hitboxes** (head, neck and tail sections), with no attacks through walls.
- **The Targeting Laser:** aim it at any creature to send the Indoraptor after it. It has a 3D model in the hand.
- **Status effects:**
  - Scorpios venom.
  - Dilophosaurus venom, which adds a black venom splatter on screen.
- **Eggs** for every animal, which hatch into babies that grow up.
- **Creative tab:**
  - The **Prehistoric Reborn** tab with its own panel art.
  - Collapsible sections: Lab-Made Hybrids, Carnivores, Herbivores, Omnivores, Prehistoric Creatures, Eggs, Tools & Weapons, Items.
- **Configuration:** a server config with a section per animal covering attacks on players and villagers, breeding, health, damage, armour and special abilities.
- **Spawn biomes as datapack tags** for every animal.

### Documentation

- README with a picture of every animal, the roadmap in `docs/Dinosaurs-list.md` (8 of 81 animals added), and rendered pictures in `docs/images`.
- `marketplaces.md`: ready-to-paste descriptions for CurseForge and Modrinth.

### Build

- Automatic GitHub releases:
  - Pushing to `main` with a new `mod_version` builds the jar, writes the changelog and publishes a GitHub release.
  - It can also upload to Modrinth and CurseForge once their IDs and tokens are set up.
- Build check on pull requests and other branches; Dependabot keeps the workflow actions up to date.
- `.gitignore` and `.gitattributes` for a clean repository.

[Unreleased]: https://github.com/navin-hariharan/prehistoric-reborn/compare/v3.1.0...HEAD
[3.1.0]: https://github.com/navin-hariharan/prehistoric-reborn/compare/v3.0.0...v3.1.0
[3.0.0]: https://github.com/navin-hariharan/prehistoric-reborn/compare/v1.5.0...v3.0.0
[1.5.0]: https://github.com/navin-hariharan/prehistoric-reborn/compare/v1.0.0...v1.5.0
[1.0.0]: https://github.com/navin-hariharan/prehistoric-reborn/compare/v0.5.0...v1.0.0
[0.5.0]: https://github.com/navin-hariharan/prehistoric-reborn/releases/tag/v0.5.0
