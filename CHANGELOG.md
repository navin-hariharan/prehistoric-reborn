<div align="center">

<img src="docs/branding/banner.png" alt="Prehistoric Reborn" width="100%">

</div>

# Changelog

All notable changes to Prehistoric Reborn are listed here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses [Semantic Versioning](https://semver.org/).

Write upcoming changes under **[Unreleased]**. When a release is made they move into that version's section. If the
section is empty, the release workflow writes it from the commit messages instead.

## [Unreleased]

### Changed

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

### Added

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

### Added

- **Smarter movement for every land animal** (config `[movement]`). Paths are planned for the animal's real body: big
  animals thread trees where they fit and never try a gap too narrow, prefer open ground, keep room for the head. Agile
  animals (raptors, the small bipeds, the Smilodon...) leap gaps of 2-4 blocks - holes, ravines, streams, lava (never
  into it) - hop up 2-block ledges like foxes and pounce; big theropods step up 1.5 blocks and stride over 1-block gaps;
  heavy animals walk round. Big animals chasing, fleeing or charging crash through leaves, bushes, flowers, tall grass,
  crops and vines (mobGriefing); never logs, walls or fences. They run in straight lines, slow before sharp corners
  instead of circling, accelerate and stop smoothly, turn by size, and get themselves unstuck (leap, sidestep, back up,
  re-plan round the obstacle) instead of pushing against a tree. Leap crouch, flight and landing poses on every leaping
  body plan. New handbook advice in Staying Alive.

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

### Changed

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

### Changed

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

### Added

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

### Changed

- **Pachycephalosaurus**: its hitbox is now 0.6 x 1.95 (was 1.2 x 2.0) - as narrow as its trunk (the head, neck and
  tail keep their own part boxes) and under 2 blocks, so it fits through doorways, past open doors and through gaps.
  Doors, gates and fences no longer vanish at a bump while it chases you (they are rammed down); a full charge in the
  open still bursts through a weak wall in its way (`ramWalls`).

### Added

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

### Changed

- The Pteranodon's old snatch (small victims dropped into water or taken to its chicks) is replaced by the shared
  snatch above; `[pteranodon]` `snatch` / `snatchPlayers` now switch that.

### Added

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

### Changed

- `QuadrupedModel.java.tpl` / `HadrosaurModel.java.tpl` carry the feeding layer (every quadruped, sauropod and
  hadrosaur model re-emitted); the pets' grazing goals and the Mamenchisaurus' reach feeding use the shared meal timing.

### Fixed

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

### Added

- `python3 tools/qa/check_assets.py --unused` lists sound files, sound events, block models, textures and lang keys
  that nothing uses; `python3 tools/qa/check_links.py` checks every link, picture and #anchor in the .md files.

### Removed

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

[Unreleased]: https://github.com/navin-hariharan/prehistoric-reborn/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/navin-hariharan/prehistoric-reborn/compare/v0.5.0...v1.0.0
[0.5.0]: https://github.com/navin-hariharan/prehistoric-reborn/releases/tag/v0.5.0
