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
    python tools/docs_images/render.py baryonyx
    python tools/docs_images/render.py giganotosaurus
    python tools/docs_images/render.py raphus_rex         # the DodoRex (the T. rex rig + RaphusRexPoser: RaphusHarness poses)
    python tools/docs_images/render.py spinosaurus
    python tools/docs_images/render.py carnotaurus
    python tools/docs_images/render.py allosaurus
    python tools/docs_images/render.py ceratosaurus
    python tools/docs_images/render.py herrerasaurus
    python tools/docs_images/render.py suchomimus
    python tools/docs_images/render.py compsognathus
    python tools/docs_images/render.py microceratus       # the tiny ceratopsian (biped rig, MicrocerHarness poses)
    python tools/docs_images/render.py microraptor        # the four-winged glider (MicroHarness poses: wings folded / spread)
    python tools/docs_images/render.py pteranodon         # drawn without its saddle
    python tools/docs_images/render.py quetzalcoatlus     # the giant azhdarchid (the Pteranodon's recipe; QuetzHarness poses)
    python tools/docs_images/render.py dimorphodon        # the little toothed pterosaur (the Pteranodon's rig; DimorphHarness poses)
    python tools/docs_images/render.py gallimimus         # the nemegt and ostrich skins drawn with their feathers
    python tools/docs_images/render.py hypsilophodon      # the small pet herbivore; the jurassic_world skin drawn with its feathers
    python tools/docs_images/render.py pachycephalosaurus # the dome-head (biped rig, PachyHarness poses)
    python tools/docs_images/render.py triceratops        # the first quadruped (QuadrupedModel / QuadHarness poses)
    python tools/docs_images/render.py styracosaurus      # the spiked ceratopsian (same rig)
    python tools/docs_images/render.py sinoceratops       # the crowned ceratopsian (same rig)
    python tools/docs_images/render.py protoceratops      # the small pet ceratopsian (same rig, ProtoHarness poses)
    python tools/docs_images/render.py smilodon           # the sabre-toothed cat (same rig + SmilodonPoser: SmiloHarness poses)
    python tools/docs_images/render.py stegosaurus        # the plated quadruped (same rig)
    python tools/docs_images/render.py ankylosaurus       # the armoured quadruped (same rig + AnkylosaurusPoser: AnkyHarness poses)
    python tools/docs_images/render.py ankylosaurus --poses   # (any animal: only its pose pictures, to check by eye)
    python tools/docs_images/render.py parasaurolophus    # the first hadrosaur (HadrosaurModel / HadrosaurHarness poses)
    python tools/docs_images/render.py corythosaurus      # the helmet-crested hadrosaur (same rig; CoryHarness poses)
    python tools/docs_images/render.py edmontosaurus      # the big crestless hadrosaur (same rig; EdmontoHarness poses)
    python tools/docs_images/render.py lambeosaurus       # the hatchet-crested hadrosaur (same rig; LambeoHarness poses, standing sentinel)
    python tools/docs_images/render.py mosasaurus         # the swimmer rig (poses from MosaHarness)
    python tools/docs_images/render.py dunkleosteus       # the armoured fish on the swimmer rig (poses from DunkleHarness)
    python tools/docs_images/render.py therizinosaurus    # every skin drawn with its feather coat
    python tools/docs_images/render.py brachiosaurus      # the first sauropod (quadruped rig + sauropod layer: SauropodHarness poses)
    python tools/docs_images/render.py diplodocus         # the whip-tailed sauropod (same rig + layer: DiploHarness poses)
    python tools/docs_images/render.py ankylodocus        # the armoured lab-hybrid sauropod (same rig + layer + AnkylodocusPoser: AnkydocHarness poses)
    python tools/docs_images/render.py mamenchisaurus     # the longest neck (same rig + layer: MamenHarness poses)
    python tools/docs_images/render.py apatosaurus        # the whip-tailed sauropod (same rig + sauropod layer)
    python tools/docs_images/render.py camarasaurus       # the boxy, blunt-nosed sauropod (same rig + sauropod layer: CamaraHarness poses)
    python tools/docs_images/render.py nigersaurus        # the head-down ground mower (same rig + sauropod layer: NigerHarness poses)
    python tools/docs_images/render.py dreadnoughtus      # the titanosaur, the heaviest of them (same rig + sauropod layer: DreadHarness poses)
    python tools/docs_images/render.py dimetrodon         # the sail-backed synapsid, sprawling (quadruped rig + DimetrodonPoser: DimetroHarness poses)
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
 'quetzalcoatlus':    dict(geom='geometry_quetzalcoatlus', res='4', poses='poses_quetz.json', variants=['dominion', 'northropi', 'javelina', 'lawsoni'],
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

if SP == 'lineup':
    import subprocess
    from PIL import Image
    import numpy as np
    order = ['microraptor', 'microceratus', 'dimorphodon', 'compsognathus', 'oviraptor', 'protoceratops', 'hypsilophodon', 'smilodon', 'dimetrodon', 'velociraptor', 'pteranodon', 'dilophosaurus', 'mutadon', 'indoraptor', 'scorpios_rex', 'herrerasaurus', 'pachycephalosaurus', 'gallimimus', 'styracosaurus', 'sinoceratops', 'carnotaurus', 'baryonyx', 'suchomimus', 'ceratosaurus', 'allosaurus', 'ankylosaurus', 'triceratops', 'stegosaurus', 'nigersaurus', 'corythosaurus', 'parasaurolophus', 'edmontosaurus', 'lambeosaurus', 'therizinosaurus', 'quetzalcoatlus', 'indominus_rex', 'tyrannosaurus_rex', 'raphus_rex', 'spinosaurus', 'vastatosaurus_rex', 'distortus_rex', 'giganotosaurus', 'mosasaurus', 'dunkleosteus', 'camarasaurus', 'diplodocus', 'ankylodocus', 'apatosaurus', 'mamenchisaurus', 'brachiosaurus', 'dreadnoughtus']
    order.insert(order.index('mutadon') + 1, 'spinoraptor')
    for sp in order:
        subprocess.check_call([sys.executable, os.path.abspath(__file__), sp, '--lineup'])
    BGc = np.array((214, 216, 220)); crops = []; top = 10 ** 9
    for sp in order:
        a = np.asarray(Image.open(f'/tmp/lineup_{sp}.png').convert('RGB'))
        m = np.abs(a.astype(np.int16) - BGc).sum(2) > 0; ys, xs = np.where(m); top = min(top, ys.min())
        x0, x1 = xs.min(), xs.max()          # keep only the animal's columns (memory: dozens of 2400 px renders)
        crops.append((a[:, x0:x1 + 1].copy(), m[:, x0:x1 + 1].copy(), 0, x1 - x0, ys.max()))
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
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures', 'entity', SP)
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
POSES_ONLY = '--poses' in ARGV            # only the animation poses (after changing an animal's poses)
HP, SPOSE = posed(CFG.get('hero_pose')), CFG.get('hero_pose')
if not POSES_ONLY:
    render(im, gl, f'{OUTD}/hero.png', yaw=-0.6, pitch=CFG.get('hero_pitch', 0.14 if not SPOSE else 0.4), size=1400, only=only_for(CFG['hero']), pose=HP); finish(f'{OUTD}/hero.png')
    render(im, gl, f'{OUTD}/front.png', yaw=0.5 if not SPOSE else 0.3, pitch=0.1 if not SPOSE else -0.3, size=1000, only=only_for(CFG['hero']), pose=HP); finish(f'{OUTD}/front.png')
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
