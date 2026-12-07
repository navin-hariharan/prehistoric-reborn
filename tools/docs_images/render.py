"""Renders the documentation images in docs/images from the shipped textures and the real animation poses.

usage (from the repo root; run tools/anim_harness/run.sh first so the pose files exist):
    python tools/docs_images/render.py indominus_rex      # hero, side, front, head, variants/ (+ poses/ in build/docs_images/)
    python tools/docs_images/render.py tyrannosaurus_rex
    python tools/docs_images/render.py scorpios_rex
    python tools/docs_images/render.py distortus_rex
    python tools/docs_images/render.py vastatosaurus_rex
    python tools/docs_images/render.py indoraptor
    python tools/docs_images/render.py dilophosaurus
    python tools/docs_images/render.py Mutadon
    python tools/docs_images/render.py oviraptor          # the female variant is drawn with her smaller crest
    python tools/docs_images/render.py velociraptor
    python tools/docs_images/render.py spinoraptor        # the Lux skin's glow drawn as in the dark (variants/lux.png)
    python tools/docs_images/render.py achillobator       # the feathered giant raptor (AchillobatorHarness poses)
    python tools/docs_images/render.py utahraptor         # the biggest raptor (UtahraptorHarness poses: the pin); drawn without its saddle
    python tools/docs_images/render.py baryonyx
    python tools/docs_images/render.py giganotosaurus
    python tools/docs_images/render.py carcharodontosaurus   # the Giganotosaurus' frame made its own (CarchaHarness poses + the frenzy)
    python tools/docs_images/render.py raphus_rex         # the DodoRex (the T. rex rig + RaphusRexPoser: RaphusHarness poses)
    python tools/docs_images/render.py spinosaurus
    python tools/docs_images/render.py carnotaurus
    python tools/docs_images/render.py rugops             # (+ RugopsPoser: RugopsHarness poses)
    python tools/docs_images/render.py allosaurus
    python tools/docs_images/render.py metriacanthosaurus   # the Allosaurus' rig + the back ridge (MetriaHarness poses: MetriacanthosaurusPoser)
    python tools/docs_images/render.py ceratosaurus
    python tools/docs_images/render.py herrerasaurus
    python tools/docs_images/render.py proceratosaurus    # the small crested tyrannosauroid (ProceraHarness poses: the crest display)
    python tools/docs_images/render.py guanlong           # the crested early tyrannosaur (GuanlongHarness poses: the crest display)
    python tools/docs_images/render.py majungasaurus      # the Madagascan abelisaurid (biped rig + MajungasaurusPoser: MajungaHarness poses)
    python tools/docs_images/render.py suchomimus
    python tools/docs_images/render.py compsognathus
    python tools/docs_images/render.py othnielia          # the small pet herbivore of the Morrison (OthnieliaHarness poses)
    python tools/docs_images/render.py alvarezsaurus      # the tiny one-clawed insect digger (AlvarezsaurusHarness poses)
    python tools/docs_images/render.py tropeognathus      # the keel-jawed ocean soarer (the Pteranodon's recipe; TropeognathusHarness poses)
    python tools/docs_images/render.py coelurus           # the feathered skins drawn with their filament coat (CoelurusHarness poses)
    python tools/docs_images/render.py segisaurus         # the Navajo desert runner (SegisaurusHarness poses: the sand bath, digging, the heat)
    python tools/docs_images/render.py troodon            # the feathered skins with their coat, wing and tail fans (TroodonHarness poses)
    python tools/docs_images/render.py microceratus       # the tiny ceratopsian (biped rig, MicrocerHarness poses)
    python tools/docs_images/render.py microraptor        # the four-winged glider (MicroHarness poses: wings folded / spread)
    python tools/docs_images/render.py pteranodon         # drawn without its saddle
    python tools/docs_images/render.py quetzalcoatlus     # the giant azhdarchid (the Pteranodon's recipe; QuetzHarness poses)
    python tools/docs_images/render.py dimorphodon        # the little toothed pterosaur (the Pteranodon's rig; DimorphHarness poses)
    python tools/docs_images/render.py zhenyuanopterus    # the needle-toothed lake fisher (the Pteranodon's rig; ZhenyuanopterusHarness poses)
    python tools/docs_images/render.py moganopterus       # the big fishing pterosaur, the needle head (the Pteranodon's rig; MoganoHarness poses)
    python tools/docs_images/render.py ludodactylus       # the toothed, crested "toy finger" pterosaur (the Pteranodon's rig; LudoHarness poses; drawn without the leaf)
    python tools/docs_images/render.py cearadactylus      # the toothed fish-grabber (the Pteranodon's rig + CearadactylusPoser: CearaHarness poses)
    python tools/docs_images/render.py gallimimus         # the nemegt and ostrich skins drawn with their feathers
    python tools/docs_images/render.py ornithomimus       # feathered in every skin; the arm fans spread in the display (OrnithomimusHarness poses)
    python tools/docs_images/render.py hypsilophodon      # the small pet herbivore; the jurassic_world skin drawn with its feathers
    python tools/docs_images/render.py leaellynasaura     # the polar pet; the two winter skins drawn with their coat (LeaellynHarness poses: the tail-wrap)
    python tools/docs_images/render.py leptictidium       # the little hopping mammal of Messel, a pet (LeptictidiumHarness poses: the hop, on all fours, reared up)
    python tools/docs_images/render.py dodo               # the flightless pigeon of Mauritius, a pet (DodoHarness poses: the waddle, the wing-flap display, the stumble)
    python tools/docs_images/render.py kairuku            # the giant penguin (KairukuHarness poses: the waddle, flying under water, porpoising, the belly-slide, the bray)
    python tools/docs_images/render.py pachycephalosaurus # the dome-head (biped rig, PachyHarness poses)
    python tools/docs_images/render.py triceratops        # the first quadruped (QuadrupedModel / QuadHarness poses)
    python tools/docs_images/render.py styracosaurus      # the spiked ceratopsian (same rig)
    python tools/docs_images/render.py sinoceratops       # the crowned ceratopsian (same rig)
    python tools/docs_images/render.py chasmosaurus       # the long-frilled ceratopsian (same rig + ChasmosaurusPoser: ChasmoHarness poses - the frill display, the bluff charge)
    python tools/docs_images/render.py elasmotherium      # the "Siberian unicorn", a woolly rhino (same rig + ElasmotheriumPoser: ElasmoHarness poses - the charge, the gallop, the horn duel); drawn without its saddle
    python tools/docs_images/render.py arsinoitherium     # the two-horned embrithopod, a mammal (same rig + ArsinoitheriumPoser: ArsinoHarness poses - the horns, the bellow)
    python tools/docs_images/render.py megatherium        # the giant ground sloth (same rig + MegatheriumPoser: MegatheriumHarness poses - reared up on the tripod, the claws)
    python tools/docs_images/render.py protoceratops      # the small pet ceratopsian (same rig, ProtoHarness poses)
    python tools/docs_images/render.py smilodon           # the sabre-toothed cat (same rig + SmilodonPoser: SmiloHarness poses)
    python tools/docs_images/render.py hyaenodon          # the giant hyaenodont (same rig + HyaenodonPoser: HyaenoHarness poses)
    python tools/docs_images/render.py titanis            # the terror bird (the biped rig built as a bird + TitanisPoser: TitanisHarness poses)
    python tools/docs_images/render.py postosuchus        # the rauisuchian, pillar-erect (same rig + PostosuchusPoser: PostoHarness poses, rearing up)
    python tools/docs_images/render.py beelzebufo         # the devil frog (same rig + BeelzebufoPoser: BeelzebufoHarness poses; drawn posed, the tadpole tail away)
    python tools/docs_images/render.py mammoth            # the woolly mammoth (same rig + MammothPoser: MammothHarness poses); drawn without its saddle
    python tools/docs_images/render.py deinotherium       # the hoe-tusker, a proboscidean (same rig + DeinotheriumPoser: DeinoHarness poses)
    python tools/docs_images/render.py paraceratherium    # the giant hornless rhino, a mammal (same rig + the sauropod neck layer + ParaceratheriumPoser: ParacerHarness poses); drawn without its saddle
    python tools/docs_images/render.py stegosaurus        # the plated quadruped (same rig)
    python tools/docs_images/render.py ankylosaurus       # the armoured quadruped (same rig + AnkylosaurusPoser: AnkyHarness poses)
    python tools/docs_images/render.py ankylosaurus --poses   # (any animal: only its pose pictures, to check by eye)
    python tools/docs_images/render.py vectipelta         # the small spiky ankylosaur (same rig + VectipeltaPoser: VectiHarness poses)
    python tools/docs_images/render.py parasaurolophus    # the first hadrosaur (HadrosaurModel / HadrosaurHarness poses)
    python tools/docs_images/render.py corythosaurus      # the helmet-crested hadrosaur (same rig; CoryHarness poses)
    python tools/docs_images/render.py maiasaura          # the good mother (same rig + MaiasauraPoser: MaiaHarness poses - feeding the young, guarding the colony)
    python tools/docs_images/render.py edmontosaurus      # the big crestless hadrosaur (same rig; EdmontoHarness poses)
    python tools/docs_images/render.py lambeosaurus       # the hatchet-crested hadrosaur (same rig; LambeoHarness poses, standing sentinel)
    python tools/docs_images/render.py mosasaurus         # the swimmer rig (poses from MosaHarness)
    python tools/docs_images/render.py dunkleosteus       # the armoured fish on the swimmer rig (poses from DunkleHarness)
    python tools/docs_images/render.py livyatan           # the raptorial sperm whale on the swimmer rig (+ LivyatanPoser: LivyatanHarness poses)
    python tools/docs_images/render.py therizinosaurus    # every skin drawn with its feather coat
    python tools/docs_images/render.py chilesaurus        # the "platypus dinosaur": Aysen and Ashfall drawn with their filament fuzz (ChileHarness poses: the bluff)
    python tools/docs_images/render.py mussaurus          # the early sauropodomorph: the adult on two legs, the hatchling on all fours (MussaurusHarness poses)
    python tools/docs_images/render.py brachiosaurus      # the first sauropod (quadruped rig + sauropod layer: SauropodHarness poses)
    python tools/docs_images/render.py diplodocus         # the whip-tailed sauropod (same rig + layer: DiploHarness poses)
    python tools/docs_images/render.py ankylodocus        # the armoured lab-hybrid sauropod (same rig + layer + AnkylodocusPoser: AnkydocHarness poses)
    python tools/docs_images/render.py mamenchisaurus     # the longest neck (same rig + layer: MamenHarness poses)
    python tools/docs_images/render.py apatosaurus        # the whip-tailed sauropod (same rig + sauropod layer)
    python tools/docs_images/render.py camarasaurus       # the boxy, blunt-nosed sauropod (same rig + sauropod layer: CamaraHarness poses)
    python tools/docs_images/render.py nigersaurus        # the head-down ground mower (same rig + sauropod layer: NigerHarness poses)
    python tools/docs_images/render.py dreadnoughtus      # the titanosaur, the heaviest of them (same rig + sauropod layer: DreadHarness poses)
    python tools/docs_images/render.py patagotitan        # the biggest of them all, a titanosaur (same rig + sauropod layer + PatagotitanPoser: PatagoHarness poses)
    python tools/docs_images/render.py dimetrodon         # the sail-backed synapsid, sprawling (quadruped rig + DimetrodonPoser: DimetroHarness poses)
    python tools/docs_images/render.py deinosuchus        # the giant alligatoroid (quadruped rig + DeinosuchusPoser: DeinosuchusHarness poses)
    python tools/docs_images/render.py moros              # the small long-legged tyrant (the Guanlong's frame; MorosHarness poses); the filament coat only on the Feathered skin
    python tools/docs_images/render.py megalosaurus       # the Allosaurus' frame made heavier (MegalosaurusHarness poses: the bank lunge, the claw rake)
    python tools/docs_images/render.py abelisaurus        # the abelisaurid frame (AbelisaurusHarness poses: the head-slam combo)
    python tools/docs_images/render.py monolophosaurus    # the Allosaurus' frame, the single crest (MonolophosaurusHarness poses)
    python tools/docs_images/render.py becklespinax       # the Metriacanthosaurus' frame with the tall sail (BecklespinaxHarness poses)
    python tools/docs_images/render.py atrociraptor       # the Velociraptor's frame, the short deep skull (AtrociraptorHarness poses)
    python tools/docs_images/render.py pyroraptor         # the Velociraptor's frame feathered (+ PyroraptorPoser: PyroraptorHarness poses)
    python tools/docs_images/render.py elaphrosaurus      # the Gallimimus' frame; the Plumed skin drawn with its coat (ElaphrosaurusHarness poses)
    python tools/docs_images/render.py stenonychosaurus   # the Troodon's frame; every skin but the dinosauroid drawn feathered (StenonychosaurusHarness poses)
    python tools/docs_images/render.py heterodontosaurus  # the Hypsilophodon's frame; the bristled skins drawn with their bristles (HeteroHarness poses)
    python tools/docs_images/render.py lesothosaurus      # the Hypsilophodon's frame built light (LesothoHarness poses)
    python tools/docs_images/render.py plateosaurus       # the Mussaurus' frame (+ PlateosaurusPoser: PlateosaurusHarness poses)
    python tools/docs_images/render.py ouranosaurus       # the hadrosaur rig on the Iguanodon's frame, the sail (OuranosaurusHarness poses)
    python tools/docs_images/render.py torosaurus         # quadruped rig (+ TorosaurusPoser: ToroHarness poses - the great frill)
    python tools/docs_images/render.py nasutoceratops     # quadruped rig (NasutoHarness poses)
    python tools/docs_images/render.py pachyrhinosaurus   # quadruped rig (PachyRhinoHarness poses)
    python tools/docs_images/render.py aquilops           # quadruped rig, the raven-sized pet (AquilopsHarness poses)
    python tools/docs_images/render.py kentrosaurus       # quadruped rig (KentroHarness poses)
    python tools/docs_images/render.py lystrosaurus       # quadruped rig on the Dimetrodon's frame (+ LystrosaurusPoser: LystroHarness poses)
    python tools/docs_images/render.py nothosaurus        # quadruped rig on the crocodile frame (+ NothosaurusPoser: NothosaurusHarness poses)
    python tools/docs_images/render.py amargasaurus       # quadruped rig + sauropod layer (+ AmargasaurusPoser: AmargaHarness poses)
    python tools/docs_images/render.py shunosaurus        # quadruped rig + sauropod layer (+ ShunosaurusPoser: ShunoHarness poses - the club swing)
    python tools/docs_images/render.py alamosaurus        # quadruped rig + sauropod layer (+ AlamosaurusPoser: AlamoHarness poses)
    python tools/docs_images/render.py titanosaurus       # quadruped rig + sauropod layer (+ TitanosaurusPoser: TitanoHarness poses)
    python tools/docs_images/render.py pterodactylus      # the Dimorphodon's rig (+ PterodactylusPoser: PterodactylusHarness poses - the shoulder perch)
    python tools/docs_images/render.py plesiosaurus       # the swimmer rig (+ PlesiosaurusPoser: PlesiosaurusHarness poses); drawn without its saddle
    python tools/docs_images/render.py ichthyosaurus      # the swimmer rig (+ IchthyosaurusPoser: IchthyosaurusHarness poses); drawn without its saddle
    python tools/docs_images/render.py liopleurodon       # the swimmer rig: the Mosasaurus' animation on a pliosaur (LiopleurodonHarness poses)
    python tools/docs_images/render.py lineup             # docs/images/lineup.png, all of them at true relative size
"""
import os, sys, json
ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
SP = sys.argv[1]
ARGV = list(sys.argv)
ALL = {
 'indominus_rex':     dict(geom='geometry',           res='4', poses='poses.json',       variants=['classic_white','albino','black_edition','jurassic_camo','snow','desert','jungle','raven'],
                           hero='classic_white', feather=False,
                           acts=[('idle','Idle'),('run','Run'),('act_ROAR','Roar'),('act_BITE','Bite'),('act_CLAW_SWIPE','Claw swipe'),('swim','Swim'),('stalk','Stalk'),('sleep','Sleep')]),
 'tyrannosaurus_rex': dict(geom='geometry_trex',      res='4', poses='poses_trex.json',  variants=['classic','bite_marked','feathered','adult_male','adult_female','juvenile'],
                           hero='classic', feather=True,
                           acts=[('idle','Idle'),('run','Run'),('act_ROAR','Roar'),('act_BITE','Bite'),('act_STOMP','Stomp'),('swim','Swim'),('act_TAIL_WHIP','Tail whip'),('sleep','Sleep')]),
 'scorpios_rex':      dict(geom='geometry_scorpios',  res='4', poses='poses_scorp.json', variants=['e750','offspring'],
                           hero='e750', feather=False,
                           acts=[('idle','Idle'),('run','Run'),('act_ROAR','Roar'),('act_SPINE_STRIKE','Spine strike'),('act_POUNCE','Pounce'),('climb','Climb'),('act_CLAW_SWIPE','Claw swipe'),('sleep','Sleep')]),
 'vastatosaurus_rex': dict(geom='geometry_vrex',      res='4', poses='poses_vrex.json',  variants=['male','female','juvenile'],
                           hero='male', feather=False,
                           acts=[('idle','Idle'),('run','Run'),('act_ROAR','Roar'),('act_BITE','Bite'),('jaw_hold','Crushing prey in its jaws'),('stalk','Lying in wait'),('act_CLAW_SWIPE','Claw swipe'),('sleep','Sleep')]),
 'indoraptor':        dict(geom='geometry_indoraptor', res='4', poses='poses_indo.json',  variants=['prototype'],
                           hero='prototype', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('low_stalk','Low stalk'),('act_DOOR_OPEN','Opening a door'),('act_REACH','The slow reach'),('feign_still','Playing dead'),('act_POUNCE','Pounce'),('act_SMILE','Smile')]),
 'dilophosaurus':     dict(geom='geometry_dilophosaurus', res='4', poses='poses_dilo.json', variants=['wild'],
                           hero='wild', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('frill_out','Frill out'),('act_FRILL_DISPLAY','Frill display'),('spit_flared','Spit'),('act_BITE','Bite'),('stalk','Stalk'),('sleep','Sleep')]),
 'oviraptor':         dict(geom='geometry_oviraptor', res='4', poses='poses_ovi.json', variants=['male','female'],
                           hero='male', feather=None, variant_pose={'female': 'female_crest'},
                           acts=[('idle','Idle'),('run','Run'),('fan_out','Arms fanned'),('threat_display','Threat display'),('peck_fanned','Peck'),('act_EGG_NUDGE','Grabbing an egg'),('nest','Brooding'),('sleep','Sleep')]),
 'mutadon':        dict(geom='geometry_Mutadon', res='4', poses='poses_temp.json', variants=['storm'],
                           hero='storm', feather=None, hero_pose='glide', side_pose='idle',
                           acts=[('idle','Idle'),('run','Run'),('fly','Flying'),('glide','Gliding',-0.5,1.0),('dive','The dive'),('dive_strike','Strike from the air'),('stalk','Stalk'),('sleep','Sleep')]),
 'velociraptor':      dict(geom='geometry_velociraptor', res='4', poses='poses_raptor.json', variants=['slate', 'fern', 'dune', 'ember'],
                           hero='slate', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('act_ROAR','Barking to the pack'),('act_POUNCE','Pounce'),('act_DOOR_OPEN','Opening a door'),('act_BITE','Bite'),('stalk','Stalk'),('sleep','Sleep')]),
 'spinoraptor':       dict(geom='geometry_spinoraptor', res='4', poses='poses_spinoraptor.json', variants=['evolution', 'arid', 'lux', 'marsh'],
                           hero='evolution', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('sail_display','The sail display'),('pounce_leap','Pounce'),('act_ROAR','Barking to the pack'),('fish_hold','A fish in its jaws'),('swim','Swim'),('sleep','Sleep')]),
 'achillobator':      dict(geom='geometry_achillobator', res='4', poses='poses_achillobator.json', variants=['rebirth', 'gobi', 'eagle', 'goshawk'],
                           hero='rebirth', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('feather_display','The feather display'),('pounce_leap','Heavy pounce'),('talon_kick','Talon kick'),('fight_swipe','Dominance fight'),('act_ROAR','Barking to the pack'),('sleep','Sleep')]),
 'utahraptor':        dict(geom='geometry_utahraptor', res='4', poses='poses_utahraptor.json', variants=['cedar', 'moab', 'prikosis', 'ostrom', 'snowfield'],
                           hero='cedar', feather=None, exclude=['saddle'],
                           acts=[('idle','Idle'),('run','Run'),('feather_display','The crest display'),('pounce_leap','The pounce'),('pin_hold','The pin'),('talon_kick','Talon kick'),('act_ROAR','Barking to the family'),('sleep','Sleep')]),
 'baryonyx':          dict(geom='geometry_baryonyx', res='4', poses='poses_baryonyx.json', variants=['fallen_kingdom', 'riverine', 'sandbar', 'umber'],
                           hero='fallen_kingdom', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('act_ROAR','Calling the pack'),('act_CLAW_SWIPE','Hook-claw swipe'),('jaw_hold','A fish in its jaws'),('swim','Swim'),('act_BITE','Bite'),('sleep','Sleep')]),
 'giganotosaurus':    dict(geom='geometry_giga',      res='4', poses='poses_giga.json',  variants=['dominion', 'patagonia', 'ash', 'umber'],
                           hero='dominion', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('act_ROAR','Dominance roar'),('act_BITE','Slashing bite'),('act_HEADBUTT','Body slam'),('act_STOMP','Ground-shaking stomp'),('stalk','Stalk'),('sleep','Sleep')]),
 'raphus_rex':        dict(geom='geometry_raphusrex', res='4', poses='poses_raphus.json', variants=['ark', 'white_dodo', 'slate', 'nightfall'],
                           hero='ark', feather=None,
                           acts=[('idle','Idle'),('walk_c5','The strut (head-bob)'),('act_FRILL_DISPLAY_flared','The feather display'),('act_BITE','The crushing beak'),('charge','The clumsy charge'),('stumble','Overshooting: the stumble'),('act_ROAR','Roar'),('preen','Preening'),('dust_bath','The dust bath'),('head_cock','A bird\'s head-cock'),('feed','Feeding'),('swim','Swim'),('sleep','Sleep')]),
 'spinosaurus':       dict(geom='geometry_spinosaurus', res='4', poses='poses_spino.json', variants=['isla_sorna', 'kem_kem', 'nile', 'crimson'],
                           hero='isla_sorna', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('act_ROAR','Roar'),('swim','Swim'),('lurk_still','Lying in wait under the water'),('lurk_lunge','Bursting out of the water'),('act_CLAW_SWIPE','Claw swipe'),('sleep','Sleep')]),
 'carnotaurus':       dict(geom='geometry_carnotaurus', res='4', poses='poses_carno.json', variants=['toro', 'pampas', 'dusk', 'marsh'],
                           hero='toro', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('charge','The bull charge'),('act_HEADBUTT','Horn ram'),('act_ROAR','Roar'),('stalk','Stalk'),('act_BITE','Bite'),('sleep','Sleep')]),
 'rugops':            dict(geom='geometry_rugops',    res='4', poses='poses_rugops.json', variants=['echkar', 'vulture', 'sahara', 'tegama'],
                           hero='echkar', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('act_FRILL_DISPLAY_flared','The face display'),('sniff','Sniffing the wind'),('steal_dash_full','The kill thief: the dash'),('steal_run','Running off with the meat'),('size_up','Sizing up a strong quarry'),('act_HEADBUTT','The head-butting contest'),('act_BITE','Bite'),('feed','Feeding'),('sleep','Sleep')]),
 'allosaurus':        dict(geom='geometry_allosaurus', res='4', poses='poses_allo.json', variants=['fallen_kingdom', 'big_rock', 'morrison', 'fern'],
                           hero='fallen_kingdom', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('act_HISS','The gape'),('act_BITE','Hatchet bite'),('act_CLAW_SWIPE','Claw rake'),('act_ROAR','Roar'),('stalk','Stalk'),('sleep','Sleep')]),
 'ceratosaurus':      dict(geom='geometry_ceratosaurus', res='4', poses='poses_cerato.json', variants=['fallen_kingdom', 'camp_cretaceous', 'riverbank', 'lourinha'],
                           hero='fallen_kingdom', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('act_HEADBUTT','The horn display'),('act_BITE','Blade-tooth bite'),('act_ROAR','Roar'),('swim','Swim'),('stalk','Stalk'),('sleep','Sleep')]),
 'herrerasaurus':     dict(geom='geometry_herrerasaurus', res='4', poses='poses_herrera.json', variants=['telltale', 'ischigualasto', 'woodland', 'nightstalker'],
                           hero='telltale', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('crouch_wait','Lying in wait'),('act_POUNCE','The pounce'),('jaw_hold','The jaw grip'),('act_CLAW_SWIPE','Claw rake'),('act_ROAR','Roar'),('sleep','Sleep')]),
 'suchomimus':        dict(geom='geometry_suchomimus', res='4', poses='poses_suchomimus.json', variants=['chaos_theory', 'tenere', 'delta', 'slate'],
                           hero='chaos_theory', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('act_BITE','The crocodile snap'),('jaw_hold','Holding a fish'),('act_CLAW_SWIPE','Thumb-claw slash'),('act_ROAR','Roar'),('swim','Swim'),('sleep','Sleep')]),
 'microraptor':       dict(geom='geometry_microraptor', res='4', poses='poses_micro.json', variants=['dominion', 'jehol', 'barred', 'rufous'],
                           hero='dominion', feather=None, hero_pose='glide', side_pose='idle', hero_pitch=0.75,
                           acts=[('idle','Idle'),('run','Run'),('glide','Gliding on four wings'),('climb','Climbing a trunk'),('perch','On your shoulder'),('peer','Peering at you'),('act_POUNCE','The strike'),('sleep','Roosting')]),
 'compsognathus':     dict(geom='geometry_compsognathus', res='4', poses='poses_compy.json', variants=['lost_world', 'solnhofen', 'canjuers', 'russet'],
                           hero='lost_world', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('peer','Peering at you'),('act_POUNCE','Leaping at your legs'),('act_BITE','Nip'),('act_CHIRP','Calling the pack'),('rest','Sitting'),('sleep','Sleep')]),
 'microceratus':      dict(geom='geometry_microceratus', res='4', poses='poses_microcera.json', variants=['jurassic_world', 'gobi', 'fern', 'ember'],
                           hero='jurassic_world', feather=None,
                           acts=[('idle','Idle'),('run','Scampering'),('peer','Peering at you'),('act_STARTLE','Startled'),('act_CHIRP','The alarm call'),('feed','Cropping ferns'),('rest','Hiding in the undergrowth'),('sleep','Sleep')]),
 'pteranodon':        dict(geom='geometry_pteranodon', res='4', poses='poses_ptero.json', variants=['aviary', 'niobrara', 'tern', 'ember'],
                           hero='aviary', feather=None, hero_pose='glide', side_pose='idle', exclude=['saddle'], hero_pitch=0.85,
                           acts=[('idle','Standing on its folded wings'),('knuckle_walk','Walking on all fours'),('takeoff','Take-off'),('fly','Flying'),('glide','Gliding',-0.5,1.0),('dive','The dive'),('act_ROAR','Screech'),('sleep','Sleep')]),
 'quetzalcoatlus':    dict(geom='geometry_quetzalcoatlus', res='4', exclude=['saddle'], poses='poses_quetz.json', variants=['dominion', 'northropi', 'javelina', 'lawsoni'],
                           hero='dominion', feather=None, hero_pose='glide', side_pose='idle', hero_pitch=0.5,
                           acts=[('idle','Standing tall on its folded wings'),('knuckle_walk','Striding on all fours'),('stalk','Stalking prey on the ground'),('act_POUNCE','The quad launch'),('display','The crest display'),('glide','Soaring'),('dive','The dive at an aircraft'),('act_SWALLOW','Swallowing prey whole')]),
 'dimorphodon':       dict(geom='geometry_dimorphodon', res='4', poses='poses_dimorph.json', variants=['aviary', 'puffin', 'lias', 'canopy'],
                           hero='aviary', feather=None, hero_pose='glide', side_pose='idle', hero_pitch=0.85,
                           acts=[('idle','Standing on its folded wings'),('knuckle_walk','Scrambling on all fours'),('climb_hold','Clinging to a trunk'),('fly','Flying'),('dive','The dive'),('threat','Rearing up, jaws open'),('act_BITE','The snap'),('sleep','Sleep')]),
 'gallimimus':        dict(geom='geometry_gallimimus', res='4', poses='poses_galli.json', variants=['nublar', 'nemegt', 'ostrich', 'gobi'],
                           hero='nublar', feather=True, feathered=['nemegt', 'ostrich'],
                           acts=[('idle','Idle'),('run','Run'),('charge','The stampede'),('act_STARTLE','Startled'),('act_STOMP','The kick'),('feed','Grazing'),('act_CHIRP','The alarm call'),('sleep','Sleep')]),
 'hypsilophodon':     dict(geom='geometry_hypsilophodon', res='4', poses='poses_hypsi.json', variants=['jurassic_world', 'wessex', 'dappled', 'slate'],
                           hero='jurassic_world', feather=True, feathered=['jurassic_world'],
                           acts=[('idle','Idle'),('run','The zig-zag sprint'),('alert_listen','The lookout'),('peer','Peering at you'),('feed','Foraging'),('act_SCRATCH','Digging up roots'),('act_CHIRP','The alarm honk'),('sleep','Sleep')]),
 'pachycephalosaurus': dict(geom='geometry_pachycephalosaurus', res='4', poses='poses_pachy.json', variants=['lost_world', 'hell_creek', 'crimson_crown', 'badlands'],
                           hero='lost_world', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('charge','The ram (head down)'),('act_HEADBUTT','Dome strike'),('threat','Warning you off'),('feed','Browsing'),('act_ROAR','Bellow'),('sleep','Sleep'),
                                 ('ram_listen','Listening to a bell'),('ram_paw','Pawing the ground'),('ram_impact','Ramming a door'),('ram_dazed','Shaking it off'),('ram_toss','Through the door'),('ram_barge','Barging in')]),
 'therizinosaurus':   dict(geom='geometry_therizinosaurus', res='4', poses='poses_theri.json', variants=['dominion', 'nemegt', 'russet', 'pied'],
                           hero='dominion', feather=True, feathered=['dominion', 'nemegt', 'russet', 'pied'],
                           acts=[('idle','Idle'),('walk_c5','Walk'),('act_FRILL_DISPLAY','The warning: arms spread, claws out'),('act_CLAW_SWIPE','The claw slash'),('act_POUNCE','The impale'),('act_GRAB','Pulling a branch down'),('rest','Sitting on its haunches'),('sleep','Sleep')]),
 'triceratops':       dict(geom='geometry_triceratops', res='4', poses='poses_trike.json', variants=['nublar', 'hell_creek', 'prairie', 'slate'],
                           hero='nublar', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('charge','The horn charge'),('act_HEADBUTT','Gore'),('threat_flared','Frill display'),('feed','Grazing'),('act_ROAR','Bellow'),('rest','Lying down (the sick Triceratops)')]),
 'styracosaurus':     dict(geom='geometry_styracosaurus', res='4', poses='poses_styraco.json', variants=['nublar', 'alberta', 'badlands', 'ember'],
                           hero='nublar', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('charge','The nasal-horn charge'),('act_HEADBUTT','Gore'),('threat_flared','Spiked frill display'),('feed','Grazing'),('act_ROAR','Bellow'),('rest','Lying down')]),
 'ankylosaurus':      dict(geom='geometry_ankylosaurus', res='4', poses='poses_anky.json', variants=['nublar', 'rust', 'scollard', 'ash'],
                           hero='nublar', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('club_L_windup','Tail club: the wind-up',2.7,0.7),('club_L_strike','Tail club: the strike',2.7,0.7),('club_L_follow','Tail club: the follow-through',2.7,0.7),('club_hunker_R_strike','Hunkered down, swinging',-2.7,0.7),('hunkered','Hunkered down'),('act_HEADBUTT','Head butt'),('threat','Facing a predator'),('feed','Grazing low'),('act_ROAR','Calling'),('act_STAGGER','Struck'),('rest','Lying down'),('calf_wag_strike','A calf wagging its club',2.7,0.7)]),
 'sinoceratops':      dict(geom='geometry_sinoceratops', res='4', poses='poses_sino.json', variants=['nublar', 'wangshi', 'loess', 'dusk'],
                           hero='nublar', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('charge','The charge'),('act_HEADBUTT','The crown ram'),('threat_flared','Crown display'),('act_SNIFF','Curious sniff'),('act_NUZZLE','The lick'),('rest','Lying down')]),
 'smilodon':          dict(geom='geometry_smilodon', res='4', poses='poses_smilo.json', variants=['diego', 'la_brea', 'pampas', 'glacier'],
                           hero='diego', feather=None,
                           acts=[('idle','Idle'),('trot_c5','Trot'),('crouch_wait','Lying in wait'),('act_POUNCE','The pounce'),('pin','Pinning its prey: the sabre stab'),('act_ROAR','Roar'),('act_CLAW_SWIPE','Paw cuff'),('rest','Lying down')]),
 'protoceratops':     dict(geom='geometry_protoceratops', res='4', poses='poses_proto.json', variants=['flaming_cliffs', 'gobi', 'tugrik', 'saxaul'],
                           hero='flaming_cliffs', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('act_BITE','The parrot-beak bite'),('threat_flared','Frill display'),('charge','The guard charge'),('act_SCRATCH','Digging'),('feed','Cropping desert plants'),('rest','Lying down')]),
 'stegosaurus':       dict(geom='geometry_stegosaurus', res='4', poses='poses_stego.json', variants=['sorna', 'morrison', 'fern', 'dusk'],
                           hero='sorna', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('act_TAIL_WHIP','The thagomizer swing'),('act_STARTLE','Startled'),('threat_flared','Warning display'),('feed','Browsing'),('act_ROAR','Bellow'),('rest','Lying down')]),
 'dimetrodon':        dict(geom='geometry_dimetrodon', res='4', poses='poses_dimetro.json', variants=['dominion', 'red_beds', 'bromacker', 'ember'],
                           hero='dominion', feather=None,
                           acts=[('idle','Idle'),('walk_c5','The sprawling walk'),('run_c5','Running'),('sail_display','Sail display'),('act_BITE','The bite'),('bask','Basking in the sun'),('cold_walk','Cold and sluggish'),('sleep','Sleeping')]),
 'parasaurolophus':   dict(geom='geometry_parasaurolophus', res='4', poses='poses_para.json', variants=['isla_sorna', 'walkeri', 'tubicen', 'dusk'],
                           hero='isla_sorna', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk on all fours'),('run_c5','Running on two legs'),('act_ROAR','The crest call (alarm)'),('feed','Grazing'),('browse_high','Browsing high'),('act_STOMP','The rearing strike'),('rest','Lying down')]),
 'corythosaurus':     dict(geom='geometry_corythosaurus', res='4', poses='poses_cory.json', variants=['isla_sorna', 'casuarius', 'delta', 'red_deer'],
                           hero='isla_sorna', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk on all fours'),('run_c5','Running on two legs'),('act_FRILL_DISPLAY','The crest display'),('act_ROAR','The booming call'),('feed','Grazing'),('browse_high','Browsing high'),('rest','Lying down')]),
 'edmontosaurus':     dict(geom='geometry_edmontosaurus', res='4', poses='poses_edmonto.json', variants=['evolution', 'regalis', 'hell_creek', 'arctic'],
                           hero='evolution', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk on all fours'),('run_c5','Running on two legs'),('act_ROAR','The bellow'),('act_FRILL_DISPLAY','The comb display'),('feed','Grazing'),('browse_high','Browsing high'),('rest','Lying down')]),
 'lambeosaurus':      dict(geom='geometry_lambeosaurus', res='4', poses='poses_lambeo.json', variants=['isla_sorna', 'lambei', 'magnicristatus', 'estuary'],
                           hero='isla_sorna', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk on all fours'),('run_c5','Running on two legs'),('sentinel','Standing sentinel'),('act_ROAR','The crest call (alarm)'),('feed','Grazing'),('act_STOMP','The rearing strike'),('rest','Lying down')]),
 'mosasaurus':        dict(geom='geometry_mosasaurus', res='4', poses='poses_mosa.json', variants=['lagoon', 'maastricht', 'abyssal', 'tiger'],
                           hero='lagoon', feather=None, hero_pose='cruise', side_pose='cruise',
                           acts=[('swim','Swimming',-0.5,1.0),('chase','Full speed',-0.5,1.0),('glide','Gliding',-0.5,1.0),('turn_in_place','Turning on the spot (C-bend)',-0.5,1.0),('climb','Climbing',-1.5708,0.05),('breathe','The blow at the surface'),('stalk','Stalking deep',-0.5,1.0),('hunt_dive','The dive',-1.5708,0.05),('charge_gape','The charge from below',-1.5708,0.05),('strike_grab','The strike from below',-1.5708,0.05),('drag_roll','The drag under (death roll)',-0.5,1.0),('ram','Ramming a boat',-1.5708,0.05),('breach_strike','The breach'),('lunge_grab','The lunge onto the bank',-0.5,1.0),('slide_back','Sliding back in',-0.5,1.0),('act_BITE','Double-hinged bite'),('act_YAWN','The gape (palate teeth)'),('hold','Dragging prey under'),('act_HEADBUTT','The ram (head-butt)'),('stranded','Stranded on land')]),
 'dunkleosteus':      dict(geom='geometry_dunkleosteus', res='4', poses='poses_dunkle.json', variants=['monsters', 'cleveland', 'grouper', 'barred'],
                           hero='monsters', feather=None, hero_pose='cruise', side_pose='cruise',
                           acts=[('swim','Swimming',-0.5,1.0),('chase','Full speed',-0.5,1.0),('glide','Gliding',-0.5,1.0),('turn_in_place','Turning on the spot',-0.5,1.0),('dive','Diving',-1.5708,0.05),('charge_gape','The lunge',-1.5708,0.05),('act_BITE','The guillotine bite (the skull lifts)'),('act_ROAR','The threat gape'),('act_YAWN','The gape: the bony blades'),('act_SHAKE','Coughing up a bolus'),('rest','Lying in wait'),('stranded','Gasping on land')]),
 'brachiosaurus':     dict(geom='geometry_brachiosaurus', res='4', poses='poses_brachio.json', variants=['nublar', 'morrison', 'tendaguru', 'highland'],
                           hero='nublar', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('rear','Rearing up for the tree tops'),('feed_high','Browsing high'),('feed_ground','Grazing at the ground'),('sneeze','The sneeze'),('call','The herd song'),('act_TAIL_WHIP_sauropod','Tail swing')]),
 'diplodocus':        dict(geom='geometry_diplodocus', res='4', poses='poses_diplo.json', variants=['titans', 'morrison', 'fernwood', 'seismo'],
                           hero='titans', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('act_TAIL_WHIP_sauropod','The whip crack'),('rear','The tripod: reared up on its tail'),('feed_ground','Sweeping the ground for ferns'),('feed_high','Raking a branch'),('call','The herd call'),('rest','Lying down')]),
 'ankylodocus':       dict(geom='geometry_ankylodocus', res='4', poses='poses_ankydoc.json', variants=['wu', 'game', 'ironclad', 'rust'],
                           hero='wu', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('club_L_windup','The flail: the wind-up',2.6,0.75),('club_L_strike','The flail: the club comes round',2.6,0.75),('club_L_follow','The flail: the follow-through',2.6,0.75),('club_R_strike','Swinging to the other side',-2.6,0.75),('rear','Half-rearing for the stomp'),('feed_high','Browsing the tree tops'),('feed_ground','Cropping ferns'),('call','The herd call'),('rest','Lying down')]),
 'mamenchisaurus':    dict(geom='geometry_mamenchisaurus', res='4', poses='poses_mamen.json', variants=['sorna', 'sichuan', 'bamboo', 'monsoon'],
                           hero='sorna', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('act_TAIL_WHIP_sauropod','The tail-club swing'),('rear','Rearing up'),('feed_ground','Reaching down to feed'),('feed_high','Browsing high'),('call','The herd call'),('rest','Lying down')]),
 'apatosaurus':       dict(geom='geometry_apatosaurus', res='4', poses='poses_apato.json', variants=['jurassic_world', 'morrison', 'louisae', 'floodplain'],
                           hero='jurassic_world', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('act_TAIL_WHIP_sauropod','The whip crack'),('feed_ground','Grazing low'),('feed_high','Browsing'),('rear','Rearing up'),('call','The call'),('rest_neck_down','Lying down')]),
 'camarasaurus':      dict(geom='geometry_camarasaurus', res='4', poses='poses_camara.json', variants=['evolution', 'supremus', 'lentus', 'uplands'],
                           hero='evolution', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('act_TAIL_WHIP_sauropod','The tail sweep'),('rear','Rearing up for the stomp'),('feed_ground','Cropping the undergrowth'),('feed_high','Browsing at mid height'),('call','The trumpeting call'),('rest','Lying down')]),
 'nigersaurus':       dict(geom='geometry_nigersaurus', res='4', poses='poses_niger.json', variants=['evolution', 'elrhaz', 'gadoufaoua', 'tenere'],
                           hero='evolution', feather=None,
                           acts=[('idle','Idle (the head carried low)'),('walk_c5','Walk'),('feed_ground','Mowing the ground'),('drink_low','Drinking at the river'),('act_TAIL_WHIP_sauropod','The tail swing'),('act_HEADBUTT','The head shove'),('call','The call'),('rest','Lying down')]),
 'dreadnoughtus':     dict(geom='geometry_dreadnoughtus', res='4', poses='poses_dread.json', variants=['dominion', 'moss', 'patagonia', 'ashfall'],
                           hero='dominion', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('act_TAIL_WHIP_sauropod','The tail swipe'),('rear','Heaving up for the stomp'),('feed_ground','Stripping the ground bare'),('feed_high','Browsing'),('call','The call'),('rest','Lying down')]),
 'distortus_rex':     dict(geom='geometry_distortus', res='3', poses='poses_dist.json',  variants=['rebirth'],
                           hero='rebirth', feather=None,
                           acts=[('idle','Idle'),('knuckle_walk','Knuckle-walk'),('knuckle_run','Lumbering run'),('act_ROAR','Roar'),('act_GRAB','Grab'),('hold','Holding prey'),('act_BITE','Bite'),('sleep','Sleep')]),
}
SCALE = {'indominus_rex': 1.2, 'tyrannosaurus_rex': 1.1, 'scorpios_rex': 0.78, 'distortus_rex': 1.4, 'vastatosaurus_rex': 1.2, 'indoraptor': 0.55, 'dilophosaurus': 0.42, 'mutadon': 0.56, 'oviraptor': 0.28, 'velociraptor': 0.42, 'baryonyx': 0.82, 'giganotosaurus': 1.25, 'raphus_rex': 1.1, 'spinosaurus': 1.05, 'carnotaurus': 0.72, 'allosaurus': 0.78, 'ceratosaurus': 0.66, 'herrerasaurus': 0.48, 'suchomimus': 0.92, 'compsognathus': 0.11, 'microceratus': 0.07, 'microraptor': 0.065, 'pteranodon': 0.34, 'quetzalcoatlus': 0.6, 'dimorphodon': 0.075, 'gallimimus': 0.6, 'hypsilophodon': 0.19, 'pachycephalosaurus': 0.5, 'therizinosaurus': 0.9, 'triceratops': 0.95, 'styracosaurus': 0.65, 'sinoceratops': 0.78, 'protoceratops': 0.27, 'smilodon': 0.6, 'stegosaurus': 0.95, 'ankylosaurus': 0.8, 'parasaurolophus': 0.92, 'corythosaurus': 0.9, 'edmontosaurus': 1.08, 'lambeosaurus': 1.0, 'mosasaurus': 1.6, 'dunkleosteus': 1.2, 'brachiosaurus': 1.85, 'diplodocus': 1.7, 'ankylodocus': 1.7, 'mamenchisaurus': 1.7, 'apatosaurus': 1.85, 'camarasaurus': 1.85, 'nigersaurus': 1.0, 'dreadnoughtus': 1.8, 'dimetrodon': 0.5}   # in-game model scales
SCALE['spinoraptor'] = 0.52
ALL['metriacanthosaurus'] = dict(geom='geometry_metriacanthosaurus', res='4', poses='poses_metria.json',
                                 variants=['woodland', 'vivid', 'coastal', 'taiga'], hero='woodland', feather=None,
                                 acts=[('idle','Idle'),('run','Run'),('display','The ridge display (raised)'),('act_ridge_display','The ridge display'),
                                       ('contest_shove','Head-shoving contest'),('stalk','Stalking under the trees'),('act_POUNCE','The leap from cover'),
                                       ('act_BITE','Bite'),('act_ROAR','Roar'),('ridge_rest','Resting (the ridge settled)'),('sleep','Sleep')])
SCALE['metriacanthosaurus'] = 0.72
SCALE['proceratosaurus'] = 0.25
ALL['proceratosaurus'] = dict(geom='geometry_proceratosaurus', res='4', poses='poses_procera.json', variants=['cotswold', 'oolite', 'fernbrake', 'firecrest'],
                              hero='cotswold', feather=True, feathered=['cotswold', 'oolite', 'fernbrake', 'firecrest'],
                              acts=[('idle','Idle'),('run','Run'),('crest_bob','The crest display'),('leap','The leap'),('scissor_bite','The scissor bite'),('courtship','Courting'),('act_ROAR','Roar'),('sleep','Sleep')])
SCALE['rugops'] = 0.52
SCALE['carcharodontosaurus'] = 1.15
ALL['carcharodontosaurus'] = dict(geom='geometry_carcharodontosaurus', res='4', poses='poses_carcha.json', variants=['kem_kem', 'sirocco', 'tethys', 'bloodrage'],
                                  hero='kem_kem', feather=None,
                                  acts=[('idle','Idle'),('run','Run'),('act_ROAR','The challenge roar'),('act_BITE','The shredding bite'),('act_TAIL_WHIP','The tail sweep'),('frenzy_hold','The killing frenzy'),('frenzy_charge','Charging in its frenzy'),('shadowing','Following the blood trail'),('war_cry','The war cry'),('sleep','Sleep')])
SCALE['achillobator'] = 0.5
SCALE['utahraptor'] = 0.55
SCALE['stygimoloch'] = 0.34
SCALE['iguanodon'] = 0.9
ALL['iguanodon'] = dict(geom='geometry_iguanodon', res='4', poses='poses_iguano.json', variants=['evolution', 'bernissart', 'wealden', 'crystal_palace', 'isle_of_wight'],
                        hero='evolution', feather=None,
                        acts=[('idle','Idle'),('walk_c5','Walk on all fours'),('run_c5','Running on two legs'),('act_STOMP','The thumb-spike stab'),('act_ROAR','Standing together: the bellow'),('feed','Grazing'),('browse_high','Browsing high'),('rest','Lying down')])
SCALE['tarbosaurus'] = 0.92
ALL['tarbosaurus'] = dict(geom='geometry_tarbosaurus', res='4', poses='poses_tarbo.json', variants=['nemegt', 'speckles', 'gobi', 'crimson', 'dune', 'juvenile'],
                          hero='nemegt', feather=True, feathered=['gobi'],
                          acts=[('idle','Idle'),('run','Run'),('act_ROAR','Roar'),('grip_bite','The locking bite'),('grip_shake1','Shaking what it holds'),('act_STOMP','Stomp'),('swim','Swim'),('sleep','Sleep')])
SCALE['brontosaurus'] = 1.85
ALL['brontosaurus'] = dict(geom='geometry_brontosaurus', res='4', poses='poses_bronto.json', variants=['evolution', 'excelsus', 'thunderhead', 'parvus', 'peabody'],
                           hero='evolution', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('feed_ground','Grazing'),('feed_high','Browsing high'),('rear','Rearing for the thunder stomp'),('slam_right','The neck slam'),('slam_left_windup','Winding up a neck slam'),('act_TAIL_WHIP_sauropod','The whip crack'),('call','The call'),('rest_neck_down','Lying down')])
ALL['stygimoloch'] = dict(geom='geometry_stygimoloch', res='4', poses='poses_stygi.json', variants=['fallen_kingdom', 'styx', 'dracorex', 'prairie'],
                          hero='fallen_kingdom', feather=None,
                          acts=[('idle','Idle'),('run','Run'),('charge','The bowling charge'),('act_HEADBUTT','The spiked ram'),('crown_display','The crown display'),('threat','Warning you off'),('feed','Browsing'),('act_ROAR','Bellow'),('sleep','Sleep'),
                                ('ram_impact','Ramming its way out'),('ram_dazed','Shaking it off')])
SCALE['coelurus'] = 0.235
SCALE['othnielia'] = 0.167
ALL['othnielia'] = dict(geom='geometry_othnielia', res='4', poses='poses_othnielia.json',
                        variants=['time_of_the_titans', 'fern_savanna', 'gallery_forest', 'garden_park'], hero='time_of_the_titans', feather=None,
                        acts=[('idle','Idle'),('run','The dash'),('zigzag','The zig-zag escape'),('sentinel','The sentinel standing tall'),
                              ('act_STRETCH_NECK_sentinel','The sentinel stretching up to look'),('peer','Peering at you'),('feed','Gleaning'),
                              ('act_ALERT_SNAP','The alarm'),('sleep','Sleep')])
ALL['coelurus'] = dict(geom='geometry_coelurus', res='4', poses='poses_coelurus.json', variants=['dino_rivals', 'morrison', 'conifer', 'como_bluff'],
                       hero='dino_rivals', feather=True, feathered=['morrison', 'conifer', 'como_bluff'],
                       acts=[('idle','Idle'),('sprint','The sprint'),('zigzag','The zig-zag escape'),('act_POUNCE','The running snatch'),('act_SCRATCH_forage','Scratching for insects'),('jaw_hold','Carrying prey'),('threat','Threat'),('sleep','Sleep')])
SCALE['guanlong'] = 0.29
ALL['guanlong'] = dict(geom='geometry_guanlong', res='4', poses='poses_guanlong.json', variants=['wucaiwan', 'shishugou', 'crowned_dragon', 'steppe'],
                       hero='wucaiwan', feather=None,
                       acts=[('idle','Idle'),('run','Run'),('crest_display','The crest display (the head bob)'),('duel_bout1','A rival duel: crests side-on'),
                             ('leap','The leap'),('hand_clutch','Clutching with three-fingered hands'),('act_ROAR','Calling the family'),('cracked_idle','A cracked crest'),
                             ('baby_idle','A hatchling (its small crest)'),('sleep','Sleep')])
ALL['majungasaurus'] = dict(geom='geometry_majungasaurus', res='4', poses='poses_majunga.json', variants=['evolution', 'maevarano', 'tsingy', 'mahajanga'],
                            hero='evolution', feather=None,
                            acts=[('idle','Idle'),('run','Run'),('horn_display','The horn display'),('jaw_hold','Bite and hold'),('crouch_wait','Lying in wait'),('act_BITE','Bite'),('act_ROAR','Roar'),('sleep','Sleep')])
SCALE['majungasaurus'] = 0.60
SCALE['segisaurus'] = 0.125
ALL['segisaurus'] = dict(geom='geometry_segisaurus', res='4', poses='poses_segisaurus.json', variants=['navajo', 'tsegi', 'game_gear', 'ghost_dune'],
                         hero='navajo', feather=True, feathered=['navajo', 'tsegi', 'ghost_dune'],
                         acts=[('idle','Idle'),('sprint','The sprint'),('act_POUNCE_leap','The leap at small prey'),('sand_bath','The sand bath'),('dig','Digging up a find'),('carry_find','Bringing the find'),('gular_flutter','Panting in the heat'),('sleep','Sleep')])
SCALE['chilesaurus'] = 0.3
ALL['chilesaurus'] = dict(geom='geometry_chilesaurus', res='4', poses='poses_chilesaurus.json', variants=['toqui', 'aysen', 'ashfall', 'bluff'],
                          hero='bluff', feather=True, feathered=['aysen', 'ashfall'],
                          acts=[('idle','Idle'),('run','Run'),('bluff','The bluff: reared up, arms spread'),('act_HISS_bluff','The bluff: the hiss'),('act_CLAW_SWIPE_cornered','Cornered: the blunt-claw swipe'),('herd_bolt','The herd bolts'),('crop','Cropping ferns'),('act_CHEW_leaves','Chewing with its leaf-shaped teeth'),('sleep','Sleep')])

SCALE['maiasaura'] = 0.86
ALL['maiasaura'] = dict(geom='geometry_maiasaura', res='4', poses='poses_maia.json', variants=['evolution', 'egg_mountain', 'two_medicine', 'teton'],
                        hero='evolution', feather=None,
                        acts=[('idle','Idle'),('walk_c5','Walk on all fours'),('run_c5','Running on two legs'),('feed_young','Feeding a nestling'),
                              ('guard','Standing guard over the colony'),('act_ROAR','The alarm call'),('feed','Grazing'),('act_STOMP','The rearing strike'),
                              ('nest','Tending the nest'),('baby_idle','A nestling'),('rest','Lying down')])
SCALE['troodon'] = 0.27
ALL['troodon'] = dict(geom='geometry_troodon', res='4', poses='poses_troodon.json', variants=['evolution', 'dinosaur_park', 'prince_creek', 'dusk'],
                      hero='dinosaur_park', feather=True, feathered=['dinosaur_park', 'prince_creek', 'dusk'],
                      acts=[('idle','Idle (the wings folded)'),('night_stalk','The night stalk'),('act_POUNCE_leap','The leap'),('act_BITE_venom','The venomous bite'),('circle','Backing off while the venom works'),('mantle','The mantling threat'),('brood','Brooding the clutch'),('sprint','The sprint'),('sleep','Sleep')])
SCALE['ornithomimus'] = 0.45
ALL['ornithomimus'] = dict(geom='geometry_ornithomimus', res='4', poses='poses_ornithomimus.json', variants=['alberta', 'pied', 'dusk', 'badlands'],
                           hero='alberta', feather=None,
                           acts=[('idle','Idle'),('display_hold','The wing display', 0.35, 0.25),('sprint','The sprint'),('swerve','The swerving escape'),('cornered_kick','The cornered kick'),('act_BITE_peck','Pecking up prey'),('forage','Foraging'),('sleep','Sleep')])
SCALE['patagotitan'] = 2.0
ALL['patagotitan'] = dict(geom='geometry_patagotitan', res='4', poses='poses_patago.json', variants=['maximo', 'barcino', 'araucaria', 'flecha'],
                          hero='maximo', feather=None,
                          acts=[('idle','Idle'),('walk_c5','Walk'),('rumble','The infrasound call'),('act_TAIL_WHIP_sauropod','The tail swipe'),
                                ('rear','Heaving up for the titanic stomp'),('feed_ground','Grazing'),('feed_high','Browsing'),('call','The herd call'),('rest','Lying down')])
SCALE['alvarezsaurus'] = 0.143
ALL['alvarezsaurus'] = dict(geom='geometry_alvarezsaurus', res='4', poses='poses_alvarezsaurus.json', variants=['barn_owl', 'neuquen', 'nightjar', 'ochre'],
                            hero='barn_owl', feather=None,
                            acts=[('idle','Idle'),('sprint','Bolting'),('act_SCRATCH_dig','The one-claw dig'),('act_CHEW_insects','Eating what it dug up'),('jaw_hold','Carrying a silverfish'),('night_listen','Listening in the dark'),('cornered','Cornered'),('sleep','Sleep')])
SCALE['leaellynasaura'] = 0.14
ALL['leaellynasaura'] = dict(geom='geometry_leaellynasaura', res='4', poses='poses_leaellyn.json', variants=['ice_forest', 'dinosaur_cove', 'polar_night', 'hibernal'],
                             hero='ice_forest', feather=True, feathered=['polar_night', 'hibernal'],
                             acts=[('idle','Idle'),('run','Run'),('sentry','The sentry'),('dodge','The dodge'),('act_SCRATCH_snow','Pawing the snow aside'),('feed','Grazing'),('rest_wrap','Resting, the tail wrapped round'),('sleep_wrap','Asleep in its tail'),('act_CHIRP','The call')])
SCALE['leptictidium'] = 0.048
ALL['leptictidium'] = dict(geom='geometry_leptictidium', res='4', poses='poses_leptictidium.json', variants=['new_dawn', 'messel', 'checkered', 'agouti'],
                           hero='new_dawn', feather=None,
                           acts=[('idle','Idle'),('crawl','Pottering on all fours'),('hop_c10','The hop (in the air)'),('hop_fast','Bounding flat out'),
                                 ('upright_watch','The freeze: reared up, ears pricked'),('drum','Drumming its feet: the alarm'),('point_hold','The Snuffler pointing out a hidden danger'),
                                 ('snuffle','Snuffling in the leaf litter'),('act_POUNCE_bug','The hop onto a bug'),('baby_idle','A pup'),('sleep','Sleep')])
SCALE['dodo'] = 0.12
ALL['dodo'] = dict(geom='geometry_dodo', res='4', poses='poses_dodo.json', variants=['savery', 'mauritius', 'reunion', 'ice_age'],
                   hero='savery', feather=None,
                   acts=[('idle','Idle'),('walk_c5','The waddle (head-bob)'),('run','The scurry, wings out'),('display','The wing-flap display'),
                         ('stumble','The clumsy stumble'),('peer','Peering at you'),('feed','Pecking about'),('squabble','The melon squabble'),
                         ('baby_idle','A chick'),('sleep','Sleep (the bill tucked in)')])
SCALE['kairuku'] = 0.16
ALL['kairuku'] = dict(geom='geometry_kairuku', res='4', poses='poses_kairuku.json', variants=['otago', 'sooty', 'fledgling', 'waewaeroa'],
                      hero='otago', feather=True, feathered=['fledgling'],
                      acts=[('idle','Idle'),('walk_c6','The waddle'),('slide','Tobogganing on its belly'),('swim_surface','Swimming at the surface'),
                            ('fly_under','Flying under water'),('fly_hard_c4','Flat out after a fish'),('dive','Diving'),('leap_top','Porpoising: the leap'),
                            ('act_display','The ecstatic display: the bray'),('act_preen','Preening'),('act_allopreen','Mutual preening'),
                            ('huddle','The huddle'),('brood','Brooding: the egg on its feet'),('act_peck','The peck'),('sit','Resting on its tarsi'),
                            ('sleep_belly','Asleep on its belly'),('death_end','Dead'),('baby_idle','A chick')])
SCALE['zhenyuanopterus'] = 0.225
ALL['zhenyuanopterus'] = dict(geom='geometry_zhenyuanopterus', res='4', poses='poses_zhenyuanopterus.json', variants=['jehol', 'kingfisher', 'heron', 'ashfall'],
                              hero='jehol', feather=None, hero_pose='idle', side_pose='idle', hero_pitch=0.3,
                              acts=[('idle','Standing on its folded wings'),('wade','Wading, watching the water'),('sweep_rl','The sideways sweep'),
                                    ('sweep_rl_snap','The jaws snap shut'),('float','Sitting on the water'),('float_sweep','Fishing from the water'),
                                    ('water_launch','The quad launch off the water'),('glide','Gliding'),('carry_beak','Carrying a fish'),('sleep','Sleep')])

SCALE['moganopterus'] = 0.37
ALL['moganopterus'] = dict(geom='geometry_moganopterus', res='4', exclude=['saddle'], poses='poses_mogano.json', variants=['yixian', 'heron', 'gannet', 'ashfall'],
                           hero='yixian', feather=None, hero_pose='glide', side_pose='idle', hero_pitch=0.85,
                           acts=[('idle','Standing on its folded wings'),('knuckle_walk','Walking on all fours'),('fish_stance','The fishing stance in the shallows'),
                                 ('fish_strike','The strike'),('fish_hold','A fish in the needle teeth'),('skim','Skim-fishing'),('glide','Soaring'),
                                 ('act_POUNCE','The quad launch'),('gape','The gape'),('sleep','Sleep')])
SCALE['tropeognathus'] = 0.42
ALL['tropeognathus'] = dict(geom='geometry_tropeognathus', res='4', exclude=['saddle'], poses='poses_tropeo.json', variants=['giant_of_the_skies', 'gannet', 'sooty', 'santana'],
                            hero='giant_of_the_skies', feather=None, hero_pose='glide', side_pose='idle', hero_pitch=0.6,
                            acts=[('idle','Standing on its folded wings'),('knuckle_walk','Walking on all fours'),('act_POUNCE','The quad launch'),
                                  ('glide','Soaring over the sea'),('skim','Skim-fishing: the chin keel in the water'),('skim_catch','A catch'),
                                  ('display','The lek display'),('crest_slap','The crest duel: a slap'),('act_GROOM','Preening'),('sleep','Sleep')])

SCALE['ludodactylus'] = 0.2
ALL['ludodactylus'] = dict(geom='geometry_ludodactylus', res='4', poses='poses_ludo.json', variants=['crato', 'sibbick', 'toy', 'araripe'],
                           hero='crato', feather=None, hero_pose='glide', side_pose='idle', exclude=['leaf'], hero_pitch=0.85,
                           acts=[('idle','Standing on its folded wings'),('knuckle_walk','Walking on all fours'),('quad_launch_spring','The quad launch'),('glide','Soaring'),('dive','The fishing dive'),('display','The crest display'),('cough_shake','Coughing up a leaf'),('carry_beak','Carrying prey in its jaws')])
SCALE['cearadactylus'] = 0.24
ALL['cearadactylus'] = dict(geom='geometry_cearadactylus', res='4', poses='poses_ceara.json', variants=['aviary', 'santana', 'heron', 'tropicbird'],
                            hero='aviary', feather=None, hero_pose='glide', side_pose='idle', hero_pitch=0.85,
                            acts=[('idle','Standing on its folded wings'),('knuckle_walk','Walking on all fours'),('quad_launch','The quad launch'),('glide','Gliding'),
                                  ('skim','Skimming the water, jaws open'),('skim_snap','The snap on a fish'),('carry_beak','Carrying prey in its jaws'),('threat','Guarding the nest'),('act_ROAR','The colony call'),('sleep','Sleep')])

SCALE['mussaurus'] = 0.56
ALL['mussaurus'] = dict(geom='geometry_mussaurus', res='4', poses='poses_mussaurus.json', variants=['laguna_colorada', 'striped', 'ashbed', 'steppe'],
                        hero='laguna_colorada', feather=None, hero_pose='idle', hero_pitch=0.14,
                        acts=[('idle','Idle'),('walk','Walking on two legs'),('run','Running'),('hatchling_idle','A hatchling, on all fours'),('hatchling_walk_c6','The hatchling walking on all fours'),('hatchling_trot_c4','The hatchling trotting'),('grow_up_half','Growing up: rising onto two legs'),('juvenile_walk','The juvenile, on two legs'),('rear_display','The rearing display: thumb claws out'),('act_CLAW_SWIPE_thumb','The thumb-claw swipe'),('act_TAIL_WHIP_swipe','The tail swipe'),('rear_browse','Rearing up to browse'),('crop_ground','Cropping plants on the ground'),('hatchling_crop','A hatchling cropping'),('hatchling_sleep','A hatchling asleep'),('sleep','Sleep')])
SCALE['chasmosaurus'] = 0.6
ALL['chasmosaurus'] = dict(geom='geometry_chasmosaurus', res='4', poses='poses_chasmo.json', variants=['evolution', 'belli', 'russelli', 'red_deer'],
                           hero='evolution', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('frill_tilt','The frill display: tilted broadside'),('frill_wave','Waving the frill'),
                                 ('frill_flash','Flashing the frill'),('bluff_rush','The bluff charge'),('bluff_pullup','Pulling up short'),
                                 ('contest_shove','Locking horns'),('court','Courting'),('act_BITE','The beak bite'),('horns_long','Long brow horns'),
                                 ('feed','Grazing'),('rest','Lying down')])
SCALE['mammoth'] = 1.15
ALL['mammoth'] = dict(geom='geometry_mammoth', res='4', poses='poses_mammoth.json', variants=['woolly', 'manny', 'ginger', 'steppe'],
                      hero='woolly', feather=None, exclude=['saddle'],
                      acts=[('idle','Idle'),('walk_c5','Walk'),('trumpet','Trumpeting'),('sniff','Sniffing the air'),
                            ('touch','The trunk touch (mourning a herd member)'),('carry','Carrying an item to its owner'),
                            ('spray','Spraying from its trunk'),('snow_sweep','Sweeping snow off the grass with its tusks'),
                            ('tusk_swing','The tusk swing'),('threat_display','Threat display: ears out, trunk up'),
                            ('ridden_charge','The charge'),('feed_ground_bite','Grazing with the trunk tip'),('swim','Swimming'),
                            ('tusks_cow',"A cow's tusks"),('staying','Lying down (told to stay)'),('baby_idle','A calf')])
SCALE['deinotherium'] = 1.5
ALL['deinotherium'] = dict(geom='geometry_deinotherium', res='4', poses='poses_deino.json', variants=['savanna', 'red_dust', 'mud_caked', 'pale'],
                           hero='savanna', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('ear_spread','The warning: ears spread, head up'),('head_shake','The head-shake'),
                                 ('trumpet_warning','Trumpeting'),('tusk_strike','The tusk strike: raked down and back'),('tusk_charge','The charge'),
                                 ('feed_ground_bite','Feeding with the trunk at the ground'),('feed_high_bite','Browsing high with the trunk'),
                                 ('strip_bark','Stripping bark with the tusks'),('pull_branch','Pulling down a branch'),('mud_spray','The mud bath'),
                                 ('musth','A bull in musth'),('trunk_drink','Drinking with the trunk'),('rest','Lying down')])
SCALE['elasmotherium'] = 0.75
ALL['elasmotherium'] = dict(geom='geometry_elasmotherium', res='4', poses='poses_elasmo.json', variants=['woolly', 'grey_steppe', 'ginger', 'frosted'],
                            hero='woolly', feather=None, exclude=['saddle'],
                            acts=[('idle','Idle'),('walk_c5','Walk'),('gallop','The gallop'),('squareup','Squaring up: head down, pawing'),
                                  ('squareup_snort','The snort'),('charge_full','The horn charge'),('charge_gore','The gore'),
                                  ('snow_sweep','Sweeping snow aside to graze'),('duel','The horn duel'),('duel_shove','Horns crossed: the shove'),
                                  ('horn_bull',"A bull's horn"),('horn_cow',"A cow's horn"),('feed','Grazing'),('rest','Lying down')])
SCALE['arsinoitherium'] = 0.7
ALL['arsinoitherium'] = dict(geom='geometry_arsinoitherium', res='4', poses='poses_arsino.json', variants=['fayum', 'mangrove', 'saddle', 'red_clay'],
                             hero='fayum', feather=None,
                             acts=[('idle','Idle'),('walk_c5','Walk'),('horns_present','Presenting the horns'),('horn_toss','The horn toss'),
                                   ('rush','The short rush'),('butt_shove','The horn butt and the shove'),('clash','Clashing horns'),
                                   ('bellow_hold','The territorial bellow'),('foot_drum','The foot-drum alarm'),('wading','Wading'),
                                   ('wallow','Wallowing in the mud'),('act_SHAKE','Shaking off the water'),('horns_female','A female (smaller, upright horns)'),
                                   ('feed','Browsing'),('rest','Lying down')])
SCALE['paraceratherium'] = 1.65
ALL['paraceratherium'] = dict(geom='geometry_paraceratherium', res='4', poses='poses_paracer.json', variants=['land_of_giants', 'gobi', 'bugti', 'charcoal'],
                              hero='land_of_giants', feather=None, exclude=['saddle'],
                              acts=[('idle','Idle'),('walk_c5','Walk'),('reach_ground','The long neck down to the ground'),('reach_high','Stretched up into the tree tops'),
                                    ('feed_high_bite','Browsing high: the lip on the leaves'),('browse_lip','The prehensile lip at work'),('ears_heat','Fanning its ears in the heat'),
                                    ('neck_swing_L','Necking: the neck swing'),('rear_stomp','The rearing stomp'),('kick','The hind kick'),
                                    ('dust_bath','The dust bath'),('guard','A mother over her calf'),('act_ROAR','The contact bellow'),('rest','Lying down')])
SCALE['megatherium'] = 0.9
ALL['megatherium'] = dict(geom='geometry_megatherium', res='4', poses='poses_mega.json', variants=['pampas', 'sid', 'bradypus', 'tawny'],
                          hero='pampas', feather=None,
                          acts=[('idle','Idle'),('walk_c5','The knuckle walk'),('rear_display','Reared up on the tripod: the threat display'),
                                ('rear_bellow','The bellow, reared up'),('act_CLAW_SWIPE_rear','The claw swipe'),('act_POUNCE_stab','The stab: both claws'),
                                ('browse_high','Rearing up to browse'),('act_GRAB_branch','Hooking a branch down'),('act_CLAW_SWIPE_standing','A swipe from all fours'),
                                ('feed_ground_bite','Browsing low'),('rest','Lying down'),('sleep','Asleep')])
SCALE['vectipelta'] = 0.5
ALL['vectipelta'] = dict(geom='geometry_vectipelta', res='4', poses='poses_vecti.json', variants=['wessex', 'chilton', 'fernbrake', 'ashbed'],
                         hero='wessex', feather=None,
                         acts=[('idle','Idle'),('walk_c5','Walk'),('crouched','The defensive crouch: belly to the ground, spikes out'),
                               ('swing_L_coil','The flank swing: coiling away',0.0,0.5),('swing_L_strike','The flank swing: the blades thrown into it',0.0,0.5),
                               ('swing_crouch_R_strike','Crouched, swinging the flank',0.0,0.5),('act_TAIL_WHIP','The spiked tail swipe',2.7,0.7),
                               ('threat','Facing a predator'),('feed','Browsing low'),('act_ROAR','Calling'),('flipped','Flipped onto its back'),
                               ('rest','Lying down'),('calf','A hatchling (its spikes still nubs)')])
SCALE['livyatan'] = 1.6
ALL['livyatan'] = dict(geom='geometry_livyatan', res='4', poses='poses_livyatan.json', variants=['pisco', 'melville', 'beaumaris', 'bahia'],
                       hero='pisco', feather=None, hero_pose='cruise', side_pose='cruise',
                       acts=[('swim','Swimming: the tail beats up and down',-1.2,0.3),('chase_c6','Full speed',-1.2,0.3),('glide','Gliding',-1.2,0.3),
                             ('turn_in_place','Turning on the spot',-0.5,1.0),('climb','Climbing',-1.5708,0.05),('dive','Diving',-1.5708,0.05),
                             ('breathe','The blow at the surface'),('charge_gape','The charge from below',-1.5708,0.05),
                             ('strike_grab','The strike from below',-1.5708,0.05),('drag_roll','Dragging prey under',-0.5,1.0),
                             ('ram','The head-butt ram',-1.5708,0.05),('act_HEADBUTT','The head-butt'),('act_TAIL_WHIP','Lobtailing (the fluke slap)',-1.2,0.3),
                             ('breach_rise','Breaching'),('act_BITE','Grip and tear'),('act_YAWN','The gape: the biggest teeth of any animal'),
                             ('act_ROAR','The threat'),('rest','Resting at the surface'),('stranded','Stranded on land'),('death_end','Dead: belly up'),
                             ('baby_swim','A calf')])

SCALE['hyaenodon'] = 0.44
ALL['hyaenodon'] = dict(geom='geometry_hyaenodon', res='4', poses='poses_hyaeno.json', variants=['land_of_giants', 'white_river', 'brindle', 'tundra'],
                        hero='land_of_giants', feather=None,
                        acts=[('idle','Idle'),('trot_c5','Trot'),('run_c5','The chase'),('stalk','The stalk'),('crunch','The bone-crushing bite'),
                              ('lunge','The lunge'),('whoop','The whoop'),('snarl','Snarling at a rival over the kill'),
                              ('mob_display','Mobbing another hunter off its kill'),('submit','Cringing to a higher-ranked packmate'),
                              ('feeding','Feeding'),('tear_carcass','Tearing at a carcass'),('rest','Lying down'),('baby_idle','A pup')])

SCALE['titanis'] = 0.37
ALL['titanis'] = dict(geom='geometry_titanis', res='4', poses='poses_titanis.json', variants=['seriema', 'flecked', 'sabre_tooth', 'display'],
                      hero='seriema', feather=None,
                      acts=[('idle','Idle (the wings folded)'),('sprint','The sprint'),('act_BITE_hatchet1','The hatchet strike'),
                            ('circle','Circling between flurries (attack and retreat)'),('act_HEADBUTT_slam','Slamming its prey against the ground'),
                            ('act_POUNCE_kick','The talon kick'),('grass_lurk','Lying in wait in the long grass'),
                            ('display','The display: crest raised, wings spread'),('act_CHIRP_whistle','The whistling call'),
                            ('act_SHAKE_dust_bath','A dust bath'),('sleep','Sleep'),('baby_idle','A chick')])

SCALE['deinosuchus'] = 1.35
ALL['deinosuchus'] = dict(geom='geometry_deinosuchus', res='4', poses='poses_deinosuchus.json', variants=['olive', 'dark_swamp', 'muddy_brown', 'estuarine'],
                          hero='olive', feather=None,
                          acts=[('idle','Idle'),('walk_c5','The high walk'),('crawl_walk','The belly crawl'),('swim','Swimming'),
                                ('lurk','Lying in wait: only the eyes and nostrils out',-0.9,0.25),('bask','Basking, jaws agape'),
                                ('hiss','The hiss'),('jaw_hold','The jaw hold'),('death_roll','The death roll (the legs tucked; the body spins)'),
                                ('bellow','The bellow (the water dances on its back)'),('carry_walk','Carrying a hatchling'),('act_BITE','The bite'),
                                ('act_TAIL_WHIP','The tail swipe'),('sleep','Sleeping'),('baby_idle','A hatchling')])

SCALE['postosuchus'] = 0.5
ALL['postosuchus'] = dict(geom='geometry_postosuchus', res='4', poses='poses_posto.json', variants=['new_blood', 'chinle', 'shadow', 'savage_strike'],
                          hero='new_blood', feather=None,
                          acts=[('idle','Idle'),('walk_c5','The pillar-erect walk'),('run_c5','Running'),('rear_display','Rearing up: the threat display'),
                                ('rear_shove','Dominance fight: the shove, reared up'),('rear_roar','The roar, reared up'),('lurk_in_cover','Lying in wait in cover'),
                                ('ambush_burst','The ambush burst'),('grab_and_shake','Bite, grab and shake'),('scent_mark','Scent-marking its territory'),
                                ('panting','Panting in the drought heat'),('act_ROAR','The territorial roar'),('rest','Lying down'),('baby_idle','A hatchling')])

SCALE['beelzebufo'] = 0.5
ALL['beelzebufo'] = dict(geom='geometry_beelzebufo', res='4', poses='poses_beelzebufo.json', variants=['ceratophrys', 'dark_olive', 'pacman', 'muddy'],
                         hero='ceratophrys', feather=None, hero_pose='idle', side_pose='idle', hero_pitch=0.2, front_pitch=0.15, front_yaw=0.45,   # (posed: the tadpole's tail folded away)
                         acts=[('idle','Idle'),('walk_c10','The crawl'),('hop_c4','The hop: the kick-off'),('hop_c12','The hop: in the air'),
                               ('hop_c22','The hop: landing'),('buried','Buried in the mud, only its eyes showing'),('lure','The toe lure'),
                               ('ambush_bite','Striking from the mud'),('tongue','The sticky tongue'),('gulp_bite','The gulp'),
                               ('leap_strike','The leap strike'),('inflated','Puffed up'),('scream','The threat scream'),('call','The call (the throat balloons)'),
                               ('croak','A croak'),('frog_kick','The frog kick'),('rest','Resting, flat on its belly'),('tadpole_swim','A tadpole'),
                               ('metamorphosis','A froglet: legs out, the tail shrinking'),('baby_idle','A hatchling (tadpole) out of the water')])

# ------------------------------------------------------------------ 1.6.0 batch 2: the 28 animals from tools/new_species
SCALE['moros'] = 0.31
ALL['moros'] = dict(geom='geometry_moros', res='4', poses='poses_moros.json', variants=['dominion', 'evolution', 'feathered', 'harbinger', 'mussentuchit', 'juvenile'],
                    hero='dominion', feather=True, feathered=['feathered'],
                    acts=[('idle','Idle'),('run','Run'),('sprint','The sprint burst'),('hitrun_bite','Hit-and-run: the slash'),('act_ROAR','Calling the pack'),('stalk','Stalk'),('swim','Swim'),('sleep','Sleep')])
SCALE['alamosaurus'] = 1.8
ALL['alamosaurus'] = dict(geom='geometry_alamosaurus', res='4', poses='poses_alamo.json', variants=['evolution', 'ojo_alamo', 'javelina', 'north_horn', 'badlands'],
                          hero='evolution', feather=None,
                          acts=[('idle','Idle'),('walk_c5','Walk'),('rumble','The infrasound call'),('act_TAIL_WHIP_sauropod','The tail swipe'),
                                ('rear','Heaving up for the stomp'),('feed_ground','Grazing'),('feed_high','Browsing'),('call','The bellow'),('rest','Lying down')])
SCALE['megalosaurus'] = 0.68
ALL['megalosaurus'] = dict(geom='geometry_megalosaurus', res='4', poses='poses_megalo.json', variants=['stonesfield', 'crystal_palace', 'buckland', 'bathonian', 'wessex'],
                           hero='stonesfield', feather=False,
                           acts=[('idle','Idle'),('run','Run'),('stalk','Lying in wait at the water\'s edge'),('bank_lunge','The lunge from the bank'),('claw_rake','Raking claws'),
                                 ('scavenge_tear','The scavenger'),('act_ROAR','Roar'),('sleep','Sleep')])
SCALE['abelisaurus'] = 0.7
ALL['abelisaurus'] = dict(geom='geometry_abelisaurus', res='4', poses='poses_abeli.json', variants=['comahue', 'evolution', 'anacleto', 'ember', 'pampas'],
                          hero='comahue', feather=None,
                          acts=[('idle','Idle'),('run','Run'),('combo_slam','The head-slam'),('combo_bite','The bite that follows'),('act_ROAR','Roar'),('act_STOMP','Stomp'),('stalk','Stalk'),('sleep','Sleep')])
SCALE['monolophosaurus'] = 0.58
ALL['monolophosaurus'] = dict(geom='geometry_monolophosaurus', res='4', poses='poses_mono.json', variants=['evolution', 'tigerstripe', 'shishugou', 'junggar', 'lakeshore'],
                              hero='evolution', feather=None,
                              acts=[('idle','Idle'),('run','Run'),('crest_display','The crest display'),('act_ROAR','The crest call'),('fish_snap','Snapping a fish out of the lake'),
                                    ('act_BITE','Bite'),('stalk','Stalk'),('sleep','Sleep')])
SCALE['titanosaurus'] = 1.95
ALL['titanosaurus'] = dict(geom='geometry_titanosaurus', res='4', poses='poses_titano.json', variants=['ark_titan', 'lameta', 'deccan', 'narmada', 'monsoon'],
                           hero='ark_titan', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('rumble','The infrasound call'),('act_TAIL_WHIP_sauropod','The tail swipe'),
                                 ('rear','Heaving up for the stomp'),('feed_ground','Grazing'),('feed_high','Browsing'),('call','The herd call'),('rest','Lying down')])
SCALE['amargasaurus'] = 0.9
ALL['amargasaurus'] = dict(geom='geometry_amargasaurus', res='4', poses='poses_amarga.json', variants=['evolution', 'la_amarga', 'spinebacker', 'neuquen', 'alive'],
                           hero='evolution', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('rattle','The spine rattle'),('thrust','The spine thrust'),('act_TAIL_WHIP_sauropod','The whip crack'),
                                 ('rear','The tripod: reared up on its tail'),('feed_ground','Grazing low'),('call','The call'),('rest','Lying down')])
SCALE['shunosaurus'] = 0.95
ALL['shunosaurus'] = dict(geom='geometry_shunosaurus', res='4', poses='poses_shuno.json', variants=['evolution', 'dashanpu', 'bamboo', 'zigong'],
                          hero='evolution', feather=None,
                          acts=[('idle','Idle'),('walk_c5','Walk'),('club_left','The spiked club swing',2.6,0.75),('club_right','Swinging to the other side',-2.6,0.75),
                                ('rear','Rearing up for the stomp'),('feed_ground','Cropping the undergrowth'),('feed_high','Browsing'),('call','The call'),('rest','Lying down')])
SCALE['plateosaurus'] = 0.72
ALL['plateosaurus'] = dict(geom='geometry_plateosaurus', res='4', poses='poses_plateosaurus.json', variants=['new_blood', 'trossingen', 'frick', 'keuper', 'engelhardt'],
                           hero='new_blood', feather=None, hero_pose='idle', hero_pitch=0.14,
                           acts=[('idle','Idle'),('walk','Walking on two legs'),('run','Running'),('hatchling_idle','A chick on all fours'),('rear_browse','Rearing up to browse'),
                                 ('act_CLAW_SWIPE_thumb','The thumb-claw swipe'),('rear_display','The rearing display'),('crop_ground','Cropping plants on the ground'),
                                 ('act_ROAR_alarm','The alarm call'),('sleep','Sleep')])
SCALE['becklespinax'] = 0.7
ALL['becklespinax'] = dict(geom='geometry_becklespinax', res='4', poses='poses_beckle.json', variants=['wealden', 'altispinax', 'sunback', 'battle', 'weald_clay'],
                           hero='wealden', feather=None,
                           acts=[('idle','Idle'),('run','Run'),('display','The sail display'),('contest_display','The sail duel'),('contest_shove','The duel: the shove'),
                                 ('ridge_rest','Basking in the sun'),('act_BITE','Bite'),('act_ROAR','Roar'),('sleep','Sleep')])
SCALE['torosaurus'] = 1.0
ALL['torosaurus'] = dict(geom='geometry_torosaurus', res='4', poses='poses_toro.json', variants=['evolution', 'lance', 'javelina', 'elder', 'bison'],
                         hero='evolution', feather=None,
                         acts=[('idle','Idle'),('walk_c5','Walk'),('charge','The horn charge'),('frill_display','The great frill display'),('frill_flash','Flashing the frill'),
                               ('act_HEADBUTT','Gore'),('feed','Grazing'),('rest','Lying down')])
SCALE['atrociraptor'] = 0.46
ALL['atrociraptor'] = dict(geom='geometry_atrociraptor', res='4', poses='poses_atrociraptor.json', variants=['ghost', 'panthera', 'red', 'tiger', 'horseshoe'],
                           hero='ghost', feather=False,
                           acts=[('idle','Idle'),('run','Run'),('act_POUNCE','The rooftop leap'),('low_stalk','Lying in wait'),('act_ROAR','Barking to the pack'),
                                 ('act_DOOR_OPEN','Opening a door'),('act_BITE','Bite'),('sleep','Sleep')])
SCALE['ouranosaurus'] = 0.72
ALL['ouranosaurus'] = dict(geom='geometry_ouranosaurus', res='4', poses='poses_ourano.json', variants=['camp_cretaceous', 'gadoufaoua', 'elrhaz', 'tenere', 'rebirth'],
                           hero='camp_cretaceous', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk on all fours'),('run_c5','Running on two legs'),('threat_flared','The sail display'),('sentinel','Standing sentinel'),
                                 ('act_STOMP','The thumb-spike stab'),('feed','Grazing'),('browse_high','Browsing high'),('rest','Lying down')])
SCALE['pyroraptor'] = 0.44
ALL['pyroraptor'] = dict(geom='geometry_pyroraptor', res='4', poses='poses_pyroraptor.json', variants=['dominion', 'provence', 'frostfire', 'cormorant', 'olympus'],
                         hero='dominion', feather=None,
                         acts=[('idle','Idle'),('run','Run'),('feather_display','The feather display'),('pounce_leap','The pounce'),('swim','Swimming'),
                               ('pack_bark','Barking to the pack'),('talon_kick','Talon kick'),('sleep','Sleep')])
SCALE['pachyrhinosaurus'] = 0.75
ALL['pachyrhinosaurus'] = dict(geom='geometry_pachyrhinosaurus', res='4', poses='poses_pachyrhino.json', variants=['patchi', 'ice_worlds', 'evolution', 'pipestone', 'prince_creek'],
                               hero='patchi', feather=None,
                               acts=[('idle','Idle'),('walk_c5','Walk'),('charge','The boss ram'),('act_HEADBUTT','Boss to boss'),('threat_flared','Frill display'),
                                     ('act_SCRATCH','Scraping the snow away'),('feed','Grazing'),('act_ROAR','Bellow'),('rest','Lying down')])
SCALE['heterodontosaurus'] = 0.135
ALL['heterodontosaurus'] = dict(geom='geometry_heterodontosaurus', res='4', poses='poses_hetero.json', variants=['elliot', 'karoo', 'plumed', 'scaly'],
                                hero='elliot', feather=True, feathered=['elliot', 'karoo', 'plumed'],
                                acts=[('idle','Idle'),('run','The zig-zag sprint'),('act_HISS','The tusk display'),('act_BITE','The tusk bite'),('peer','Peering at you'),
                                      ('feed','Foraging'),('act_SCRATCH','Digging a burrow'),('sleep','Sleep')])
SCALE['lesothosaurus'] = 0.12
ALL['lesothosaurus'] = dict(geom='geometry_lesothosaurus', res='4', poses='poses_lesotho.json', variants=['lesotho', 'maloti', 'drought', 'fabrosaurus'],
                            hero='lesotho', feather=False,
                            acts=[('idle','Idle'),('run','The sprint'),('alert_listen','The sentinel'),('peer','Peering at you'),('feed','Grazing'),
                                  ('act_SCRATCH','Digging up roots'),('act_CHIRP','The alarm call'),('sleep','Sleep')])
SCALE['nasutoceratops'] = 0.6
ALL['nasutoceratops'] = dict(geom='geometry_nasutoceratops', res='4', poses='poses_nasuto.json', variants=['dominion', 'evolution', 'kaiparowits', 'longhorn', 'grand_staircase'],
                             hero='dominion', feather=None,
                             acts=[('idle','Idle'),('walk_c5','Walk'),('charge','The horn charge'),('act_HEADBUTT','The longhorn hook'),('act_SNIFF','The keen nose'),
                                   ('threat_flared','Frill display'),('feed','Grazing'),('act_ROAR','The alarm snort'),('rest','Lying down')])
SCALE['aquilops'] = 0.085
ALL['aquilops'] = dict(geom='geometry_aquilops', res='4', poses='poses_aquilops.json', variants=['evolution', 'cloverly', 'raven', 'fern', 'sagebrush'],
                       hero='evolution', feather=None,
                       acts=[('idle','Idle'),('walk_c5','Walk'),('act_BITE','The beak nip'),('threat_flared','Frill display'),('act_SCRATCH','Digging in'),
                             ('feed','Cropping low plants'),('act_CHIRP','The squawk'),('rest','Lying down')])
SCALE['stenonychosaurus'] = 0.3
ALL['stenonychosaurus'] = dict(geom='geometry_stenonychosaurus', res='4', poses='poses_stenonychosaurus.json', variants=['provincial', 'owl', 'badlands', 'raven', 'dinosauroid'],
                               hero='provincial', feather=True, feathered=['provincial', 'owl', 'badlands', 'raven'],
                               acts=[('idle','Idle (the wings folded)'),('night_stalk','The night stalk'),('act_POUNCE_leap','The leap'),('mantle','The mantling threat'),
                                     ('peer','Peering at you'),('brood','Brooding the clutch'),('sprint','The sprint'),('sleep','Sleep')])
SCALE['elaphrosaurus'] = 0.5
ALL['elaphrosaurus'] = dict(geom='geometry_elaphrosaurus', res='4', poses='poses_elaphrosaurus.json', variants=['tendaguru', 'cheetah', 'dune', 'plumed'],
                            hero='tendaguru', feather=True, feathered=['plumed'],
                            acts=[('idle','Idle'),('run','The sprint'),('peer','Peering at you'),('act_STARTLE','Startled'),('act_BITE','Snatching food'),
                                  ('feed','Foraging'),('act_CHIRP','The call'),('sleep','Sleep')])
SCALE['pterodactylus'] = 0.065
ALL['pterodactylus'] = dict(geom='geometry_pterodactylus', res='4', poses='poses_pterodactylus.json', variants=['solnhofen', 'crested', 'gull', 'tern', 'flapling'],
                            hero='solnhofen', feather=None, hero_pose='glide', side_pose='idle', hero_pitch=0.85,
                            acts=[('idle','Standing on its folded wings'),('knuckle_walk','Walking on all fours'),('perch','On your shoulder'),('fly','Flying'),
                                  ('glide','Gliding',-0.5,1.0),('dive','The fishing dive'),('carry_beak','Bringing you a fish'),('sleep','Sleep')])
SCALE['kentrosaurus'] = 0.5
ALL['kentrosaurus'] = dict(geom='geometry_kentrosaurus', res='4', poses='poses_kentro.json', variants=['evolution', 'ark', 'tendaguru', 'savanna', 'ember'],
                           hero='evolution', feather=None,
                           acts=[('idle','Idle'),('walk_c5','Walk'),('act_TAIL_WHIP','The tail lash'),('threat_flared','The warning display'),('act_STARTLE','Startled'),
                                 ('feed','Browsing'),('act_ROAR','Bellow'),('rest','Lying down')])
SCALE['lystrosaurus'] = 0.2
ALL['lystrosaurus'] = dict(geom='geometry_lystrosaurus', res='4', poses='poses_lystro.json', variants=['dominion', 'survivor', 'karoo', 'great_dying', 'triassic'],
                           hero='dominion', feather=None,
                           acts=[('idle','Idle'),('waddle','The waddle'),('dig','Digging its den'),('den_sleep','Asleep in its den'),('tusk_gape','The tusk gape'),
                                 ('act_BITE','The clinging bite'),('feed','Grazing'),('petted','Being groomed'),('rest','Lying down')])
SCALE['liopleurodon'] = 0.8
ALL['liopleurodon'] = dict(geom='geometry_liopleurodon', res='4', poses='poses_liopleurodon.json', variants=['sea_monsters', 'oxford_clay', 'orca', 'leopard', 'silt'],
                           hero='sea_monsters', feather=None, hero_pose='cruise', side_pose='cruise',
                           acts=[('swim','Swimming',-0.5,1.0),('chase','Full speed',-0.5,1.0),('turn_in_place','Turning on the spot',-0.5,1.0),
                                 ('charge_gape','The charge from the deep',-1.5708,0.05),('strike_grab','The strike from below',-1.5708,0.05),
                                 ('drag_roll','Twist-feeding: the drag under',-0.5,1.0),('lunge_grab','The beach lunge',-0.5,1.0),
                                 ('breach_strike','The leap'),('act_BITE','The bite'),('act_YAWN','The gape: the rosette of fangs'),('breathe','The blow at the surface'),
                                 ('stranded','Stranded on land')])
SCALE['plesiosaurus'] = 0.62
ALL['plesiosaurus'] = dict(geom='geometry_plesiosaurus', res='4', poses='poses_plesiosaurus.json', variants=['lyme_regis', 'nessie', 'blue_lias', 'dappled'],
                           hero='lyme_regis', feather=None, exclude=['saddle'], hero_pose='cruise', side_pose='cruise',
                           acts=[('swim','Flying under water',-0.5,1.0),('chase','Full speed',-0.5,1.0),('turn_in_place','Turning on the spot',-0.5,1.0),
                                 ('climb','Climbing',-1.5708,0.05),('act_BITE','The neck strike'),('breathe','Breathing at the surface'),
                                 ('rest','Resting at the surface'),('stranded','Stranded on land')])
SCALE['ichthyosaurus'] = 0.62
ALL['ichthyosaurus'] = dict(geom='geometry_ichthyosaurus', res='4', poses='poses_ichthyosaurus.json', variants=['jet', 'dolphin', 'spotted', 'blue_lias', 'sunset'],
                            hero='dolphin', feather=None, exclude=['saddle'], hero_pose='cruise', side_pose='cruise',
                            acts=[('swim','Swimming: the tuna stroke',-0.5,1.0),('chase','Full speed',-0.5,1.0),('breach_rise','The leap'),
                                  ('turn_in_place','Turning',-0.5,1.0),('dive','Diving deep',-1.5708,0.05),('act_BITE','The snap'),('breathe','At the surface'),
                                  ('stranded','Stranded on land')])
SCALE['nothosaurus'] = 0.42
ALL['nothosaurus'] = dict(geom='geometry_nothosaurus', res='4', poses='poses_nothosaurus.json', variants=['sea_monsters', 'muschelkalk', 'harbour_seal', 'tethys', 'juvenile'],
                          hero='sea_monsters', feather=None,
                          acts=[('idle','Idle'),('walk_c5','The sprawling walk'),('crawl_walk','The galumph'),('swim','Swimming'),
                                ('float','Floating with the neck up',-0.9,0.25),('bask','Hauled out to bask'),('bark','The bark'),
                                ('carry_walk','Bringing you a fish'),('jaw_hold','The needle-fang grip'),('hiss','The hiss'),('sleep','Sleeping'),('baby_idle','A youngster')])

if SP == 'lineup':
    import subprocess
    from PIL import Image
    import numpy as np
    order = ['microraptor', 'microceratus', 'dimorphodon', 'compsognathus', 'oviraptor', 'protoceratops', 'hypsilophodon', 'smilodon', 'dimetrodon', 'velociraptor', 'pteranodon', 'dilophosaurus', 'mutadon', 'indoraptor', 'scorpios_rex', 'herrerasaurus', 'pachycephalosaurus', 'gallimimus', 'styracosaurus', 'sinoceratops', 'carnotaurus', 'baryonyx', 'suchomimus', 'ceratosaurus', 'allosaurus', 'ankylosaurus', 'triceratops', 'stegosaurus', 'nigersaurus', 'corythosaurus', 'parasaurolophus', 'edmontosaurus', 'lambeosaurus', 'therizinosaurus', 'quetzalcoatlus', 'indominus_rex', 'tyrannosaurus_rex', 'raphus_rex', 'spinosaurus', 'vastatosaurus_rex', 'distortus_rex', 'giganotosaurus', 'mosasaurus', 'dunkleosteus', 'camarasaurus', 'diplodocus', 'ankylodocus', 'apatosaurus', 'mamenchisaurus', 'brachiosaurus', 'dreadnoughtus']
    order.insert(order.index('mutadon') + 1, 'spinoraptor')
    order.insert(order.index('allosaurus'), 'metriacanthosaurus')
    order.insert(order.index('smilodon'), 'proceratosaurus')
    order.insert(order.index('herrerasaurus') + 1, 'rugops')
    order.insert(order.index('giganotosaurus'), 'carcharodontosaurus')
    order.insert(order.index('mutadon'), 'achillobator')
    order.insert(order.index('mutadon'), 'utahraptor')
    order.insert(order.index('pachycephalosaurus'), 'stygimoloch')
    order.insert(order.index('edmontosaurus'), 'iguanodon')
    order.insert(order.index('tyrannosaurus_rex'), 'tarbosaurus')
    order.insert(order.index('apatosaurus') + 1, 'brontosaurus')
    order.insert(order.index('hypsilophodon') + 1, 'coelurus')
    order.insert(order.index('hypsilophodon') + 1, 'guanlong')
    order.insert(order.index('carnotaurus'), 'majungasaurus')
    order.insert(order.index('compsognathus') + 1, 'segisaurus')
    order.insert(order.index('herrerasaurus'), 'chilesaurus')
    order.insert(order.index('corythosaurus'), 'maiasaura')
    order.insert(order.index('coelurus') + 1, 'troodon')
    order.insert(order.index('hypsilophodon'), 'othnielia')
    order.insert(order.index('gallimimus'), 'ornithomimus')
    order.insert(order.index('compsognathus') + 1, 'alvarezsaurus')
    order.insert(order.index('hypsilophodon'), 'leaellynasaura')
    order.insert(order.index('smilodon'), 'kairuku')   # the giant penguin: 1.3 blocks tall, as tall as a small pet, narrow
    order.insert(order.index('microceratus'), 'leptictidium')   # the little Messel mammal: about the Microraptor's length, lower
    order.insert(order.index('oviraptor'), 'dodo')   # ~0.7 m tall, a round bird: just smaller than the Oviraptor
    order.insert(order.index('pteranodon'), 'zhenyuanopterus')
    order.insert(order.index('pteranodon') + 1, 'moganopterus')
    order.insert(order.index('quetzalcoatlus'), 'tropeognathus')
    order.insert(order.index('pteranodon'), 'ludodactylus')
    order.append('patagotitan')                       # the biggest: last of all, after the Dreadnoughtus
    order.insert(order.index('pteranodon'), 'cearadactylus')
    order.insert(order.index('ankylosaurus'), 'mussaurus')
    order.insert(order.index('styracosaurus'), 'chasmosaurus')
    order.insert(order.index('dunkleosteus') + 1, 'livyatan')
    order.insert(order.index('ankylosaurus'), 'megatherium')     # ~6 m, 4 t: between the Allosaurus and the Ankylosaurus
    order.insert(order.index('pachycephalosaurus'), 'vectipelta')
    order.insert(order.index('dimetrodon'), 'hyaenodon')
    order.insert(order.index('suchomimus'), 'deinosuchus')    # ~12.5 blocks long, but low: between the Baryonyx and the Suchomimus
    order.insert(order.index('herrerasaurus') + 1, 'postosuchus')   # ~4.6 blocks, hips ~1.15 up: a little past the Herrerasaurus
    order.insert(order.index('compsognathus'), 'beelzebufo')     # the devil frog: ~1.1 blocks long, ~0.5 tall - before the compy
    order.insert(order.index('stegosaurus') + 1, 'mammoth')
    order.insert(order.index('quetzalcoatlus'), 'deinotherium')   # ~4.6 blocks at the shoulder: a little taller than a Therizinosaurus' back
    order.insert(order.index('sinoceratops'), 'elasmotherium')
    order.insert(order.index('gallimimus'), 'arsinoitherium')
    order.insert(order.index('therizinosaurus') + 1, 'paraceratherium')
    order.insert(order.index('velociraptor') + 1, 'titanis')
    # 1.6.0 batch 2 (tools/new_species)
    order.insert(order.index('dilophosaurus'), 'moros')
    order.insert(order.index('allosaurus') + 1, 'megalosaurus')
    order.insert(order.index('carnotaurus') + 1, 'abelisaurus')
    order.insert(order.index('ceratosaurus'), 'monolophosaurus')
    order.insert(order.index('metriacanthosaurus') + 1, 'becklespinax')
    order.insert(order.index('velociraptor') + 1, 'atrociraptor')
    order.insert(order.index('velociraptor') + 1, 'pyroraptor')
    order.insert(order.index('gallimimus'), 'elaphrosaurus')
    order.insert(order.index('troodon') + 1, 'stenonychosaurus')
    order.insert(order.index('hypsilophodon'), 'heterodontosaurus')
    order.insert(order.index('hypsilophodon'), 'lesothosaurus')
    order.insert(order.index('microceratus') + 1, 'aquilops')
    order.insert(order.index('protoceratops'), 'lystrosaurus')
    order.insert(order.index('dimorphodon') + 1, 'pterodactylus')
    order.insert(order.index('stegosaurus'), 'kentrosaurus')
    order.insert(order.index('styracosaurus') + 1, 'nasutoceratops')
    order.insert(order.index('sinoceratops') + 1, 'pachyrhinosaurus')
    order.insert(order.index('triceratops') + 1, 'torosaurus')
    order.insert(order.index('iguanodon') + 1, 'ouranosaurus')
    order.insert(order.index('mussaurus') + 1, 'plateosaurus')
    order.insert(order.index('nigersaurus') + 1, 'amargasaurus')
    order.insert(order.index('camarasaurus'), 'shunosaurus')
    order.insert(order.index('dreadnoughtus'), 'alamosaurus')
    order.append('titanosaurus')                      # the heaviest build: after the Patagotitan
    order.insert(order.index('dunkleosteus'), 'nothosaurus')
    order.insert(order.index('dunkleosteus'), 'plesiosaurus')
    order.insert(order.index('dunkleosteus'), 'ichthyosaurus')
    order.insert(order.index('mosasaurus'), 'liopleurodon')
    for sp in order:
        subprocess.check_call([sys.executable, os.path.abspath(__file__), sp, '--lineup'])
    BGc = np.array((214, 216, 220)); crops = []; top = 10 ** 9
    for sp in order:
        a = np.asarray(Image.open(f'/tmp/lineup_{sp}.png').convert('RGB'))
        m = np.abs(a.astype(np.int16) - BGc).sum(2) > 0; ys, xs = np.where(m); top = min(top, ys.min())
        x0, x1 = xs.min(), xs.max()          # keep only the animal's columns (memory: dozens of 2400 px renders)
        crops.append((a[:, x0:x1 + 1].copy(), m[:, x0:x1 + 1].copy(), 0, x1 - x0 + 1, ys.max()))   # (the width: x1 - x0 + 1 columns)
    bottom = max(c[4] for c in crops) + 12; gap = 60
    # all at one scale, standing on a common ground line; wrapped into rows (smallest first) so that dozens of
    # animals still read at a useful size. Each row is only as tall as its tallest animal.
    total = sum(c[3] - c[2] + gap for c in crops)
    n_rows = 1 if len(crops) <= 14 else 4
    rows, row, acc = [], [], 0
    for c in crops:
        row.append(c); acc += c[3] - c[2] + gap
        if acc >= total / n_rows and len(rows) < n_rows - 1:
            rows.append(row); row, acc = [], 0
    if row: rows.append(row)
    W = max(sum(c[3] - c[2] for c in r) + gap * (len(r) + 1) for r in rows)
    strips = []
    for r in rows:
        rtop = max(0, min(int(np.where(c[1].any(1))[0].min()) for c in r) - 12)
        H = bottom - rtop
        out = np.zeros((H, W, 4), np.uint8); x = (W - (sum(c[3] - c[2] for c in r) + gap * (len(r) - 1))) // 2
        for a, m, x0, x1, _ in r:
            seg = a[rtop:bottom, x0:x1 + 1]; mm = m[rtop:bottom, x0:x1 + 1]
            out[:, x:x + seg.shape[1], :3][mm] = seg[mm]; out[:, x:x + seg.shape[1], 3][mm] = 255
            x += seg.shape[1] + gap
        strips.append(out)
    out = np.concatenate(strips, 0)
    im = Image.fromarray(out, 'RGBA'); im = im.resize((2400, round(im.height * 2400 / im.width)), Image.LANCZOS)
    im.save(os.path.join(ROOT, 'docs', 'images', 'lineup.png'), optimize=True)
    sys.exit(0)
CFG = ALL[SP]
LINEUP = '--lineup' in sys.argv
os.environ['PR_GEOM'] = CFG['geom']; os.environ['PR_RES'] = CFG['res']
HERE = os.path.join(ROOT, 'tools', 'model_generator')
TEX = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures', 'entity', SP)
OUTD = os.path.join(ROOT, 'docs', 'images', SP)
# the pose pictures are only for checking the animations by eye: they go to build/ (not committed, not in the docs)
POSED = os.path.join(ROOT, 'build', 'docs_images', SP, 'poses')
os.makedirs(OUTD + '/variants', exist_ok=True); os.makedirs(POSED, exist_ok=True)
sys.argv = ['x', os.path.join(os.environ.get('TMPDIR', '/tmp'), 'docs_tmp')]; sys.path.insert(0, HERE); __file__ = HERE + '/build.py'
import io, contextlib
with contextlib.redirect_stdout(io.StringIO()):
    exec(open(__file__).read().split('# ------------------------------------------------------------------ main')[0])
from PIL import Image
import numpy as np
BG = (214, 216, 220)
POSES = json.load(open(f'{HERE}/../anim_harness/{CFG["poses"]}'))

def only_for(variant):
    if CFG.get('exclude'):                       # parts never drawn in the pictures (the Pteranodon's saddle)
        return [p['name'] for p in G.PARTS if p['name'] not in CFG['exclude'] and p['parent'] not in CFG['exclude']]
    fe = CFG['feather']
    if fe is None or (fe and variant in CFG.get('feathered', ['feathered'])): return None
    return [p['name'] for p in G.PARTS if p.get('group') != 'feather']

def finish(path, pad=16):
    im = Image.open(path).convert('RGB'); a = np.asarray(im).astype(int)
    mask = np.abs(a - np.array(BG)).sum(2) > 0
    ys, xs = np.where(mask)
    y0, y1, x0, x1 = max(ys.min() - pad, 0), min(ys.max() + pad, a.shape[0]), max(xs.min() - pad, 0), min(xs.max() + pad, a.shape[1])
    rgba = np.dstack([a, np.where(mask, 255, 0)]).astype(np.uint8)[y0:y1, x0:x1]
    Image.fromarray(rgba, 'RGBA').save(path, optimize=True)

def tex(v):
    return Image.open(f'{TEX}/{v}.png'), Image.open(f'{TEX}/{v}_glow.png')

def mats_from(pose):
    Mx = {}
    for p in G.PARTS:
        v = pose.get(p['name'])
        x, y, z, rx, ry, rz, sx, sy, sz = v if v else (*p['pivot'], *p['rot'], 1, 1, 1)
        L = np.eye(4); L[:3, :3] = rot_zyx(rx, ry, rz) @ np.diag([sx, sy, sz]); L[:3, 3] = (x, y, z)
        Mx[p['name']] = (Mx[p['parent']] @ L) if p['parent'] else L
    return Mx

REST_MATS = world_mats
def posed(name):
    """Render the next pictures in a pose from the animation harness (None: the model's rest pose). An animal whose
    rest pose is never seen in game (the Mutadon's wings are modelled spread) names its own pose for the main
    pictures: hero_pose (three-quarter, front, variants) and side_pose (side view, lineup)."""
    if name is None:
        globals()['world_mats'] = REST_MATS
        return None
    Mx = mats_from(POSES[name]); globals()['world_mats'] = lambda pose=None, Mx=Mx: Mx
    return {'_': 0}

im, gl = tex(CFG['hero'])
if LINEUP:           # side view at this animal's true in-game size, ground at a fixed height
    PX = 5.0 * SCALE[SP]
    render(im, gl, f'/tmp/lineup_{SP}.png', yaw=-1.5708, pitch=0.0, size=2400, only=only_for(CFG['hero']), pose=posed(CFG.get('side_pose')),
           fit=(PX, np.array((1500.0, 900.0)) - np.array([0, 24.0 * PX])))
    sys.exit(0)
# --shot=<pose>,<yaw>,<pitch>,<size>,<variant>,<out.png> (repeatable): just these pictures, transparent, cropped (the
# marketplace gallery: tools/marketplace/make.py). Empty pose / variant: the animal's own hero pose / hero colours.
SHOTS = [a[len('--shot='):] for a in ARGV if a.startswith('--shot=')]
if SHOTS:
    for shot in SHOTS:
        pose, yaw, pitch, size, variant, out = shot.split(',')
        variant = variant or CFG['hero']
        im, gl = tex(variant)
        render(im, gl, out, yaw=float(yaw), pitch=float(pitch), size=int(size), only=only_for(variant),
               pose=posed(pose) if pose else posed(CFG.get('hero_pose')))
        finish(out)
    sys.exit(0)
POSES_ONLY = '--poses' in ARGV            # only the animation poses (after changing an animal's poses)
HP, SPOSE = posed(CFG.get('hero_pose')), CFG.get('hero_pose')
if not POSES_ONLY:
    render(im, gl, f'{OUTD}/hero.png', yaw=-0.6, pitch=CFG.get('hero_pitch', 0.14 if not SPOSE else 0.4), size=1400, only=only_for(CFG['hero']), pose=HP); finish(f'{OUTD}/hero.png')
    render(im, gl, f'{OUTD}/front.png', yaw=CFG.get('front_yaw', 0.5 if not SPOSE else 0.3), pitch=CFG.get('front_pitch', 0.1 if not SPOSE else -0.3), size=1000, only=only_for(CFG['hero']), pose=HP); finish(f'{OUTD}/front.png')
    render(im, gl, f'{OUTD}/side.png', yaw=-1.5708, pitch=0.02, size=1400, only=only_for(CFG['hero']), pose=posed(CFG.get('side_pose'))); finish(f'{OUTD}/side.png')
    _necks = sorted((int(p['name'][4:]) for p in G.PARTS if p['name'].startswith('neck') and p['name'][4:].isdigit()), reverse=True)
    _near = ('neck2', 'neck3') if len(_necks) <= 4 else tuple(f'neck{n}' for n in _necks[:2])   # a long sauropod neck: the segments by the head
    hp = [p['name'] for p in G.PARTS if p['region'] in ('head', 'tooth') or p['name'] in _near + ('throat', 'jaw', 'tongue')
          or (p['parent'] in ('head', 'crestL', 'crestR') and p['region'] == 'spike')]
    render(im, gl, f'{OUTD}/head.png', yaw=-0.85, pitch=0.08, size=1000, only=hp, pose=posed(None)); finish(f'{OUTD}/head.png')
    for v in CFG['variants']:
        im, gl = tex(v)
        VP = CFG.get('variant_pose', {}).get(v)        # (a variant drawn in its own pose: the Oviraptor female's smaller crest)
        HP = posed(VP) if VP else posed(CFG.get('hero_pose'))
        render(im, gl, f'{OUTD}/variants/{v}.png', yaw=-0.6, pitch=CFG.get('hero_pitch', 0.14 if not SPOSE else 0.4), size=700, only=only_for(v), pose=HP); finish(f'{OUTD}/variants/{v}.png')

im, gl = tex(CFG['hero'])
for act in CFG['acts']:              # (name, label[, yaw, pitch]): a pose may name its own camera (a tail swing from above)
    name = act[0]
    if name not in POSES: print('missing pose', name); continue
    Mx = mats_from(POSES[name]); globals()['world_mats'] = lambda pose=None, Mx=Mx: Mx
    fn = f"{POSED}/{name.replace('act_', '').lower()}.png"
    yaw, pitch = (act[2], act[3]) if len(act) > 3 else (-1.0, 0.1)
    render(im, gl, fn, yaw=yaw, pitch=pitch, size=600, pose={'_': 0}, only=only_for(CFG['hero'])); finish(fn)
print('done', SP)
