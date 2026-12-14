#!/bin/sh
# Compiles the mod's real animation code (including the bundled Citadel-derived helpers) against minimal
# Minecraft stand-ins, runs every behaviour, keyframed action and leg-IK case, the foot-slide test (planted feet
# must not skate at any gait speed), then the ambush exit-finder tests and the stealth tests (StealthTest: StealthRules' view
# cone, occlusion and awareness memory), the prey-and-sounds policy (PreyFrightTest) and the hunting simulator (HuntSimTest: intercept, pack roles, prey flight, the search,
# old vs new); then the same animation and foot-slide
# tests on the T. rex, Scorpios rex, Distortus rex, Vastatosaurus rex, Indoraptor, Dilophosaurus, Mutadon, Oviraptor, Velociraptor, Spinoraptor, Achillobator (+ AchillobatorPoser), Utahraptor (+ UtahraptorPoser), Baryonyx, Giganotosaurus, Carcharodontosaurus (+ CarcharodontosaurusPoser), Raphus rex (+ RaphusRexPoser), Spinosaurus, Carnotaurus, Rugops (+ RugopsPoser), Allosaurus, Metriacanthosaurus (+ MetriacanthosaurusPoser), Ceratosaurus, Herrerasaurus, Guanlong (+ GuanlongPoser), Majungasaurus (+ MajungasaurusPoser), Suchomimus, Compsognathus, Microraptor, Gallimimus, Hypsilophodon, Pachycephalosaurus, Stygimoloch (+ StygimolochPoser), Therizinosaurus, Chilesaurus (+ ChilesaurusPoser), Pteranodon and Quetzalcoatlus models (same rig, their own geometry);
# then the quadruped rig (QuadHarness: every gait, state and action + the four-foot slide test): the Triceratops, Stegosaurus, Styracosaurus, Sinoceratops and Protoceratops (and the Smilodon, a big cat, with its own poses on top: SmiloHarness; the Hyaenodon with HyaenodonPoser: HyaenoHarness; the Postosuchus with PostosuchusPoser: PostoHarness; the Ankylosaurus with AnkylosaurusPoser: AnkyHarness), and the sprawling Dimetrodon (+ DimetrodonPoser) and the Deinosuchus (+ DeinosuchusPoser: DeinosuchusHarness); the hadrosaur
# rig (HadrosaurHarness: the same plus running on two legs, the crest call, browsing high): the Parasaurolophus, Corythosaurus, Edmontosaurus, Lambeosaurus and Maiasaura (+ MaiasauraPoser: feeding the young); the
# sauropod layer on it (SauropodHarness: the neck's reach, rearing, the sneeze, the call): the Brachiosaurus, the Apatosaurus, the Brontosaurus (+ BrontosaurusPoser), the Mamenchisaurus, the Camarasaurus, the Dreadnoughtus and the Patagotitan (+ PatagotitanPoser); then the Mosasaurus model
# (the swimmer rig: MarineModel.java.tpl, driven by SwimAnim from simulated 3-D motion: SwimmerHarness) through every swim
# cycle (hover, cruise, sprint, glide, banked turns, the turn on the spot, climbing / diving, the blow), every action, and
# the whole hunt (stalk, dive, the charge from below, the seize and the drag under with the death roll, the boat ram, the
# leap, the lunge onto the bank and the slide back) with a pop check, and the Dunkleosteus model on the same rig with its
# DunkleosteusPoser (DunkleHarness), and the Livyatan model on it with its LivyatanPoser (a whale: the stroke up and down
# to horizontal flukes; LivyatanHarness).
# Then SWIMMING on every body plan (SwimHarness: client/model/SwimAnimator - wading in, treading water, cruising, turning,
# swimming hard, the Spinosaurus' and the fish-eaters' dives, hauling out up a bank; no part may pop between frames).
# The four fliers (Pteranodon, Quetzalcoatlus, Dimorphodon, Mutadon) also run the snatch through their posers (SnatchAnimator):
# the dive, the grab, laden flight in each grip, a struggle, the drop, the landing and feeding (SnatchSeq drives SnatchPose).
# Last, EYES OPEN on every animal (EyeTest, the eye cubes from eye_boxes.py): how much of each eye its upper lid covers, frame
# by frame, awake (only the blinks may shut it: <= 6 % of the time; the open lid <= 25 % of the eye) and asleep (shut).
cd "$(dirname "$0")"
M=../../versions/1.21.1/common/src/main/java/com/prehistoricreborn
EXTRA_SRC=$(cat species/*.src 2>/dev/null | sed "s#\$M#$M#g")   # the animals added from tools/new_species (one .src / .run per animal)
rm -rf out && javac -J-Xmx1g -d out $(find src -name "*.java") $EXTRA_SRC $M/entity/IndominusState.java $M/entity/IndominusAction.java \
  $M/entity/anim/IndominusAnimState.java $M/client/model/IndominusRexModel.java $M/client/model/TyrannosaurusRexModel.java $M/client/model/TarbosaurusModel.java $M/client/model/ScorpiosRexModel.java $M/client/model/DistortusRexModel.java $M/client/model/VastatosaurusRexModel.java $M/client/model/IndoraptorModel.java $M/client/model/DilophosaurusModel.java $M/client/model/MutadonModel.java $M/client/model/OviraptorModel.java $M/client/model/VelociraptorModel.java $M/client/model/SpinoraptorModel.java $M/client/model/SpinoraptorPoser.java $M/client/model/AchillobatorModel.java $M/client/model/AchillobatorPoser.java $M/client/model/UtahraptorModel.java $M/client/model/UtahraptorPoser.java $M/client/model/BaryonyxModel.java $M/client/model/GiganotosaurusModel.java $M/client/model/CarcharodontosaurusModel.java $M/client/model/CarcharodontosaurusPoser.java $M/client/model/RaphusRexModel.java $M/client/model/RaphusRexPoser.java $M/client/model/SpinosaurusModel.java $M/client/model/CarnotaurusModel.java $M/client/model/RugopsModel.java $M/client/model/RugopsPoser.java $M/client/model/AllosaurusModel.java $M/client/model/MetriacanthosaurusModel.java $M/client/model/MetriacanthosaurusPoser.java $M/client/model/CeratosaurusModel.java $M/client/model/HerrerasaurusModel.java $M/client/model/GuanlongModel.java $M/client/model/GuanlongPoser.java $M/client/model/SuchomimusModel.java $M/client/model/CompsognathusModel.java $M/client/model/MicroceratusModel.java $M/client/model/MicroraptorModel.java $M/client/model/MicroraptorPoser.java $M/client/model/GallimimusModel.java $M/client/model/HypsilophodonModel.java $M/client/model/PachycephalosaurusModel.java $M/client/model/PachycephalosaurusPoser.java $M/client/model/StygimolochModel.java $M/client/model/StygimolochPoser.java $M/entity/anim/PachyRamAnim.java $M/client/model/TherizinosaurusModel.java $M/client/model/PteranodonModel.java $M/client/model/PteranodonPoser.java $M/client/model/QuetzalcoatlusModel.java $M/client/model/QuetzalcoatlusPoser.java $M/client/model/DimorphodonModel.java $M/client/model/DimorphodonPoser.java $M/client/model/MutadonPoser.java $M/client/model/SnatchAnimator.java $M/entity/flight/SnatchPhase.java $M/entity/flight/SnatchPose.java $M/client/model/TriceratopsModel.java $M/client/model/StegosaurusModel.java $M/client/model/StyracosaurusModel.java $M/client/model/SinoceratopsModel.java $M/client/model/ProtoceratopsModel.java $M/client/model/SmilodonModel.java $M/client/model/SmilodonPoser.java $M/client/model/AnkylosaurusModel.java $M/client/model/AnkylosaurusPoser.java $M/entity/AnkylosaurusClub.java $M/client/model/ParasaurolophusModel.java $M/client/model/CorythosaurusModel.java $M/client/model/EdmontosaurusModel.java $M/client/model/IguanodonModel.java $M/client/model/LambeosaurusModel.java $M/client/model/MaiasauraModel.java $M/client/model/MaiasauraPoser.java $M/entity/herbivore/HadrosaurSentinel.java $M/client/model/MosasaurusModel.java $M/client/model/DunkleosteusModel.java $M/client/model/DunkleosteusPoser.java $M/entity/marine/SwimAnim.java $M/entity/marine/MarinePhase.java $M/client/model/BrachiosaurusModel.java $M/client/model/DiplodocusModel.java $M/client/model/AnkylodocusModel.java $M/client/model/AnkylodocusPoser.java $M/entity/AnkylodocusClub.java $M/client/model/ApatosaurusModel.java $M/client/model/MamenchisaurusModel.java $M/client/model/CamarasaurusModel.java $M/client/model/NigersaurusModel.java $M/client/model/DreadnoughtusModel.java $M/client/model/DimetrodonModel.java $M/client/model/DimetrodonPoser.java $M/client/model/SauropodAnimator.java $M/entity/sauropod/SauropodPose.java $M/client/model/SwimAnimator.java $M/entity/swim/SwimStyle.java $M/client/model/FeedingAnimator.java $M/client/model/BipedFeedPoser.java $M/entity/herbivore/FeedingPose.java $M/entity/herbivore/FeedingCycle.java $M/entity/ai/HidingSpotAnalyzer.java $M/entity/ai/StealthRules.java \
  $M/client/model/CoelurusModel.java $M/client/model/CoelurusPoser.java \
  $M/client/model/SegisaurusModel.java $M/client/model/SegisaurusPoser.java \
  $M/client/model/ChilesaurusModel.java $M/client/model/ChilesaurusPoser.java \
  $M/client/model/MussaurusModel.java $M/client/model/MussaurusPoser.java \
  $M/client/model/TroodonModel.java $M/client/model/TroodonPoser.java \
  $M/client/model/TitanisModel.java $M/client/model/TitanisPoser.java \
  $M/client/model/HyaenodonModel.java $M/client/model/HyaenodonPoser.java \
  $M/client/model/DeinosuchusModel.java $M/client/model/DeinosuchusPoser.java \
  $M/client/model/PostosuchusModel.java $M/client/model/PostosuchusPoser.java \
  $M/client/model/OthnieliaModel.java $M/client/model/OthnieliaPoser.java \
  $M/client/model/DodoModel.java $M/client/model/DodoPoser.java \
  $M/client/model/OrnithomimusModel.java $M/client/model/OrnithomimusPoser.java \
  $M/client/model/AlvarezsaurusModel.java $M/client/model/AlvarezsaurusPoser.java \
  $M/client/model/LeaellynasauraModel.java $M/client/model/LeaellynasauraPoser.java \
  $M/client/model/LeptictidiumModel.java $M/client/model/LeptictidiumPoser.java $M/entity/anim/LeptictidiumHop.java \
  $M/client/model/KairukuModel.java $M/client/model/KairukuPoser.java $M/client/model/KairukuDance.java \
  $M/client/model/ZhenyuanopterusModel.java $M/client/model/ZhenyuanopterusPoser.java \
  $M/client/model/MoganopterusModel.java $M/client/model/MoganopterusPoser.java \
  $M/client/model/TropeognathusModel.java $M/client/model/TropeognathusPoser.java \
  $M/client/model/LudodactylusModel.java $M/client/model/LudodactylusPoser.java \
  $M/client/model/PatagotitanModel.java $M/client/model/PatagotitanPoser.java $M/client/model/BrontosaurusModel.java $M/client/model/BrontosaurusPoser.java \
  $M/client/model/ChasmosaurusModel.java $M/client/model/ChasmosaurusPoser.java \
  $M/client/model/MammothModel.java $M/client/model/MammothPoser.java \
  $M/client/model/ElasmotheriumModel.java $M/client/model/ElasmotheriumPoser.java \
  $M/client/model/ArsinoitheriumModel.java $M/client/model/ArsinoitheriumPoser.java \
  $M/client/model/ParaceratheriumModel.java $M/client/model/ParaceratheriumPoser.java \
  $M/client/model/MegatheriumModel.java $M/client/model/MegatheriumPoser.java \
  $M/client/model/VectipeltaModel.java $M/client/model/VectipeltaPoser.java $M/entity/VectipeltaSwing.java \
  $M/client/model/DeinotheriumModel.java $M/client/model/DeinotheriumPoser.java \
  $M/entity/mount/SeatDrop.java \
  $M/entity/ai/PursuitPlanner.java $M/entity/ai/PackTactics.java $M/entity/ai/EscapePlanner.java $M/entity/ai/SearchPlanner.java \
  $M/client/model/ProceratosaurusModel.java $M/client/model/ProceratosaurusPoser.java \
  $M/entity/ai/BarrierPlanner.java $M/entity/sound/NoiseCallGate.java $M/entity/pet/PetTrust.java \
  $M/entity/sound/SoundKind.java $M/entity/sound/PreyFright.java $M/entity/sound/SoundResponse.java \
  $M/client/model/LeapAnimator.java $M/entity/locomotion/Terrain.java $M/entity/locomotion/Gait.java $M/entity/locomotion/LeapMath.java \
  $M/entity/locomotion/GroundPlanner.java $M/entity/locomotion/SteerMath.java $M/entity/locomotion/StuckMonitor.java \
  $M/lib/citadel/animation/Animation.java $M/lib/citadel/animation/IAnimatedEntity.java \
  $M/client/model/MajungasaurusModel.java $M/client/model/MajungasaurusPoser.java \
  $M/client/model/CearadactylusModel.java $M/client/model/CearadactylusPoser.java \
  $M/client/model/LivyatanModel.java $M/client/model/LivyatanPoser.java \
  $M/client/model/BeelzebufoModel.java $M/client/model/BeelzebufoPoser.java $M/entity/anim/BeelzebufoHop.java \
  $M/client/lab/LabModel.java $M/client/lab/LabMachineModels.java $M/client/lab/LabDisplay.java \
  $M/lib/citadel/client/model/*.java && java -cp out harness.AnimHarness && java -cp out harness.SlipTest && java -cp out harness.AmbushTest \
  && echo '--- Stealth: the view cone, occlusion, the awareness memory (StealthRules) ---' && java -cp out harness.StealthTest \
  && echo '--- Hunting tactics: the chase simulator (PursuitPlanner, PackTactics, EscapePlanner, SearchPlanner vs the old hunt) ---' && java -cp out harness.HuntSimTest \
  && echo '--- Pachycephalosaurus: getting into the house (BarrierPlanner) ---' && java -cp out harness.BarrierTest \
  && echo '--- Pachycephalosaurus: its calls at a bell rung over and over (NoiseCallGate) ---' && java -cp out harness.PachyNoiseCallTest \
  && echo '--- the small pets: never a threat from the owner (PetTrust) ---' && java -cp out harness.PetTrustTest \
  && echo '--- prey and sounds: run, stand or investigate; the way out; the herd; once per burst (SoundResponse, PreyFright) ---' && java -cp out harness.PreyFrightTest \
  && echo '--- T. rex model ---' && java -cp out harness.TrexHarness && java -cp out harness.TrexSlipTest \
  && echo '--- Tarbosaurus model (the T. rex rig: the narrow skull, the smallest arms; the locking bite) ---' && java -cp out harness.TarboHarness && java -cp out harness.TarboSlipTest \
  && echo '--- Scorpios rex model ---' && java -cp out harness.ScorpHarness && java -cp out harness.ScorpSlipTest \
  && echo '--- Distortus rex model ---' && java -cp out harness.DistHarness && java -cp out harness.DistSlipTest \
  && echo '--- Vastatosaurus rex model ---' && java -cp out harness.VRexHarness && java -cp out harness.VRexSlipTest \
  && echo '--- Indoraptor model ---' && java -cp out harness.IndoHarness && java -cp out harness.IndoSlipTest \
  && echo '--- Dilophosaurus model ---' && java -cp out harness.DiloHarness && java -cp out harness.DiloSlipTest \
  && echo '--- Mutadon model (+ MutadonPoser: the snatch) ---' && java -cp out harness.TempHarness && java -cp out harness.TempSlipTest \
  && echo '--- Oviraptor model ---' && java -cp out harness.OviHarness && java -cp out harness.OviSlipTest \
  && echo '--- Velociraptor model ---' && java -cp out harness.RaptorHarness && java -cp out harness.RaptorSlipTest \
  && echo '--- Spinoraptor model (+ SpinoraptorPoser: the sail display) ---' && java -cp out harness.SpinoraptorHarness && java -cp out harness.SpinoraptorSlipTest \
  && echo '--- Achillobator model (+ AchillobatorPoser: the feather display, the pounce, the talon kick, dominance fights) ---' && java -cp out harness.AchillobatorHarness && java -cp out harness.AchillobatorSlipTest \
  && echo '--- Utahraptor model (+ UtahraptorPoser: the crest display, the pin, the pounce, the talon kick) ---' && java -cp out harness.UtahraptorHarness && java -cp out harness.UtahraptorSlipTest \
  && echo '--- Baryonyx model ---' && java -cp out harness.BaryHarness && java -cp out harness.BarySlipTest \
  && echo '--- Giganotosaurus model ---' && java -cp out harness.GigaHarness && java -cp out harness.GigaSlipTest \
  && echo '--- Carcharodontosaurus model (+ CarcharodontosaurusPoser: the killing frenzy) ---' && java -cp out harness.CarchaHarness && java -cp out harness.CarchaSlipTest \
  && echo '--- Raphus rex model (the DodoRex; + RaphusRexPoser: the strut and head-bob, the feather display, the dust bath) ---' && java -cp out harness.RaphusHarness && java -cp out harness.RaphusSlipTest \
  && echo '--- Spinosaurus model ---' && java -cp out harness.SpinoHarness && java -cp out harness.SpinoSlipTest \
  && echo '--- Carnotaurus model ---' && java -cp out harness.CarnoHarness && java -cp out harness.CarnoSlipTest \
  && echo '--- Rugops model (+ RugopsPoser: the face display, sniffing the wind; the kill thief, sizing up) ---' && java -cp out harness.RugopsHarness && java -cp out harness.RugopsSlipTest \
  && echo '--- Allosaurus model ---' && java -cp out harness.AlloHarness && java -cp out harness.AlloSlipTest \
  && echo '--- Metriacanthosaurus model (+ MetriacanthosaurusPoser: the ridge raised in display) ---' && java -cp out harness.MetriaHarness && java -cp out harness.MetriaSlipTest \
  && echo '--- Ceratosaurus model ---' && java -cp out harness.CeratoHarness && java -cp out harness.CeratoSlipTest \
  && echo '--- Herrerasaurus model ---' && java -cp out harness.HerreraHarness && java -cp out harness.HerreraSlipTest \
  && echo '--- Proceratosaurus model (+ ProceratosaurusPoser: the crest display head-bob) ---' && java -cp out harness.ProceraHarness && java -cp out harness.ProceraSlipTest \
  && echo '--- Guanlong model (+ GuanlongPoser: the crest display / head bob, the small crest of a hatchling, a cracked crest) ---' && java -cp out harness.GuanlongHarness && java -cp out harness.GuanlongSlipTest \
  && echo '--- Majungasaurus model (+ MajungasaurusPoser: the horn display, bite and hold, the waggling arms) ---' && java -cp out harness.MajungaHarness && java -cp out harness.MajungaSlipTest \
  && echo '--- Suchomimus model ---' && java -cp out harness.SuchoHarness && java -cp out harness.SuchoSlipTest \
  && echo '--- Compsognathus model ---' && java -cp out harness.CompyHarness && java -cp out harness.CompySlipTest \
  && echo '--- Coelurus model (+ CoelurusPoser: the sprint, the tail as a balancing pole in the zig-zag, the threat) ---' && java -cp out harness.CoelurusHarness && java -cp out harness.CoelurusSlipTest \
  && echo '--- Segisaurus model (+ SegisaurusPoser: the sand bath, digging, the gular flutter) ---' && java -cp out harness.SegisaurusHarness && java -cp out harness.SegisaurusSlipTest \
  && echo '--- Troodon model (+ TroodonPoser: the folded wings, the sprint, the night stalk, the mantling threat) ---' && java -cp out harness.TroodonHarness && java -cp out harness.TroodonSlipTest \
  && echo '--- Titanis model (+ TitanisPoser: the folded wings, the hatchet strike, the sprint, low in the grass, the display) ---' && java -cp out harness.TitanisHarness && java -cp out harness.TitanisSlipTest \
  && echo '--- Alvarezsaurus model (+ AlvarezsaurusPoser: the one-claw dig, the sprint, the cornered threat) ---' && java -cp out harness.AlvarezsaurusHarness && java -cp out harness.AlvarezsaurusSlipTest \
  && echo '--- Microceratus model ---' && java -cp out harness.MicrocerHarness && java -cp out harness.MicrocerSlipTest \
  && echo '--- Microraptor model (+ MicroraptorPoser: folding / gliding wings) ---' && java -cp out harness.MicroHarness && java -cp out harness.MicroSlipTest \
  && echo '--- Gallimimus model ---' && java -cp out harness.GalliHarness && java -cp out harness.GalliSlipTest \
  && echo '--- Ornithomimus model (+ OrnithomimusPoser: the wing display, the sprint, the swerve; no arm fans on the chicks) ---' && java -cp out harness.OrnithomimusHarness && java -cp out harness.OrnithomimusSlipTest \
  && echo '--- Hypsilophodon model ---' && java -cp out harness.HypsiHarness && java -cp out harness.HypsiSlipTest \
  && echo '--- Othnielia model (+ OthnieliaPoser: the sentinel standing tall, the dash, the tail as a balancing pole) ---' && java -cp out harness.OthnieliaHarness && java -cp out harness.OthnieliaSlipTest \
  && echo '--- Dodo model (+ DodoPoser: the waddle, the wing-flap display, the clumsy stumble, the beak tucked in) ---' && java -cp out harness.DodoHarness && java -cp out harness.DodoSlipTest \
  && echo '--- Leaellynasaura model (+ LeaellynasauraPoser: the tail-wrap at rest, the big eyelids) ---' && java -cp out harness.LeaellynHarness && java -cp out harness.LeaellynSlipTest \
  && echo '--- Leptictidium model (+ LeptictidiumPoser: the hop, on all fours, the alert posture, snuffling, the foot drum; its real scale and speeds) ---' && java -cp out harness.LeptictidiumHarness && java -cp out harness.LeptictidiumSlipTest \
  && echo '--- Kairuku model (+ KairukuPoser: the waddle, the belly-slide, flying under water, the porpoising leap, the bray, preening, the huddle, brooding, the dance; its real scale and speeds) ---' && java -cp out harness.KairukuHarness && java -cp out harness.KairukuSlipTest \
  && echo '--- Kairuku jukebox dance against its reference video (KairukuDanceTest; KEYS fresh: anim_reference/kairuku_dance.py --check) ---' && python3 ../anim_reference/kairuku_dance.py --check && java -cp out harness.KairukuDanceTest \
  && echo '--- Pachycephalosaurus model ---' && java -cp out harness.PachyHarness && java -cp out harness.PachySlipTest \
  && echo '--- Stygimoloch model (+ StygimolochPoser: the dome-head ram sequence and the crown display) ---' && java -cp out harness.StygiHarness && java -cp out harness.StygiSlipTest \
  && echo '--- Therizinosaurus model ---' && java -cp out harness.TheriHarness && java -cp out harness.TheriSlipTest \
  && echo '--- Chilesaurus model (+ ChilesaurusPoser: the bluff - reared up, arms spread; the cornered swipe) ---' && java -cp out harness.ChileHarness && java -cp out harness.ChileSlipTest \
  && echo '--- Mussaurus model (+ MussaurusPoser: the hatchling on all fours, its hands stepping with the feet; growing up onto two legs; rearing to browse; the rearing display, the thumb-claw swipe and the tail swipe) ---' && java -cp out harness.MussaurusHarness && java -cp out harness.MussaurusSlipTest \
  && echo '--- the two-legged plant-eaters feeding (BipedFeedPoser: Gallimimus, Hypsilophodon, Pachycephalosaurus, Stygimoloch, Therizinosaurus, Microceratus, Chilesaurus) ---' && java -cp out harness.BipedFeedHarness \
  && echo '--- Pteranodon model (+ PteranodonPoser: the snatch) ---' && java -cp out harness.PteroHarness && java -cp out harness.PteroSlipTest \
  && echo '--- Quetzalcoatlus model (the Pteranodon recipe; + QuetzalcoatlusPoser: crest display, the snatch) ---' && java -cp out harness.QuetzHarness && java -cp out harness.QuetzSlipTest \
  && echo '--- Tropeognathus model (the Pteranodon recipe; + TropeognathusPoser: skim-fishing, the lek display, the crest slap, the snatch) ---' && java -cp out harness.TropeognathusHarness && java -cp out harness.TropeognathusSlipTest \
  && echo '--- Dimorphodon model (the Pteranodon rig; + clinging to a trunk; + DimorphodonPoser: the snatch) ---' && java -cp out harness.DimorphHarness && java -cp out harness.DimorphSlipTest \
  && echo '--- Zhenyuanopterus model (the Pteranodon rig; + ZhenyuanopterusPoser: the fishing stance, the sideways sweep of the jaws, floating on the water, the snatch) ---' && java -cp out harness.ZhenyuanopterusHarness && java -cp out harness.ZhenyuanopterusSlipTest \
  && echo '--- Moganopterus model (the Pteranodon rig; + MoganopterusPoser: skim-fishing, the fishing stance, the gape, the snatch) ---' && java -cp out harness.MoganoHarness && java -cp out harness.MoganoSlipTest \
  && echo '--- Ludodactylus model (the Pteranodon rig; + LudodactylusPoser: the crest display, the leaf cough, the quad launch, the snatch in its jaws) ---' && java -cp out harness.LudoHarness && java -cp out harness.LudoSlipTest \
  && echo '--- Cearadactylus model (the Pteranodon rig; + CearadactylusPoser: the skim, the quad launch, the snatch in its jaws) ---' && java -cp out harness.CearaHarness && java -cp out harness.CearaSlipTest \
  && echo '--- Triceratops model (quadruped rig) ---' && java -cp out harness.TrikeHarness \
  && echo '--- Stegosaurus model (quadruped rig) ---' && java -cp out harness.StegoHarness \
  && echo '--- Styracosaurus model (quadruped rig) ---' && java -cp out harness.StyracoHarness \
  && echo '--- Sinoceratops model (quadruped rig) ---' && java -cp out harness.SinoHarness \
  && echo '--- Chasmosaurus model (quadruped rig + ChasmosaurusPoser: the frill tilt and wave, the bluff charge, contest, courting; feet planted) ---' && java -cp out harness.ChasmoHarness \
  && echo '--- Deinotherium model (quadruped rig + DeinotheriumPoser: trunk, ears, the ear-spread warning and head-shake, the tusk strike, stripping bark, pulling a branch, the mud bath, musth; feet planted) ---' && java -cp out harness.DeinoHarness \
  && echo '--- Elasmotherium model (quadruped rig + ElasmotheriumPoser: the gallop, squaring up, the charge and skid, sweeping snow, the horn duel, the horn by sex, ridden: the gallop and the rider horn charge; feet planted, the seat under its rider) ---' && java -cp out harness.ElasmoHarness \
  && echo '--- Arsinoitherium model (quadruped rig + ArsinoitheriumPoser: presenting the horns, the toss, the shove, clashing horns, the bellow, wading and wallowing; feet planted) ---' && java -cp out harness.ArsinoHarness \
  && echo '--- Paraceratherium model (quadruped rig + ParaceratheriumPoser: the browsing lip, the ears, necking, the rearing stomp, the kick, the dust bath, ridden: the trot and the rider strikes; feet planted, the seat under its rider) ---' && java -cp out harness.ParacerHarness \
  && echo '--- Megatherium model (quadruped rig + MegatheriumPoser: rearing up on the tripod of hind legs and tail - display, swipe, stab, the high branches; the knuckle walk; feet planted) ---' && java -cp out harness.MegatheriumHarness \
  && echo '--- Protoceratops model (quadruped rig, small pet) ---' && java -cp out harness.ProtoHarness \
  && echo '--- Smilodon model (quadruped rig + SmilodonPoser: the crouch, the pounce, the pin) ---' && java -cp out harness.SmiloHarness \
  && echo '--- Hyaenodon model (quadruped rig + HyaenodonPoser: the stalk, the bone-crushing bite, the lunge, the whoop, the snarl, the mob display; feet planted, nothing in the ground) ---' && java -cp out harness.HyaenoHarness \
  && echo '--- Postosuchus model (quadruped rig, pillar-erect + PostosuchusPoser: rearing up on the hind legs - the threat display, the dominance fight; the stalk and lying in wait, the ambush burst, grab and shake, scent marking, panting; feet planted, nothing in the ground) ---' && java -cp out harness.PostoHarness \
  && echo '--- Beelzebufo model (quadruped rig + BeelzebufoPoser: the crawl, the hop - feet planted in every touch-down -, the frog kick, buried with the toe lure, puffed up, the tongue, the gulp bite, the leap strike, the call, lying flat, the tadpole and its metamorphosis) ---' && java -cp out harness.BeelzebufoHarness \
  && echo '--- Woolly Mammoth model (quadruped rig + MammothPoser: the trunk - trumpet, sniff, touch, carry, spray -, the tusk swing, the snow sweep, the ridden charge, the trunk-tip feeding; feet planted) ---' && java -cp out harness.MammothHarness \
  && echo '--- Ankylosaurus model (quadruped rig + AnkylosaurusPoser: hunker, the tail-club swing L/R, a calf wag; feet planted, club = server club) ---' && java -cp out harness.AnkyHarness \
  && echo '--- Vectipelta model (quadruped rig + VectipeltaPoser: the defensive crouch, the flank swing L/R, flipped; feet planted, the blow on the side the server strikes) ---' && java -cp out harness.VectiHarness \
  && echo '--- Parasaurolophus model (hadrosaur rig) ---' && java -cp out harness.ParaHarness \
  && echo '--- Corythosaurus model (hadrosaur rig) ---' && java -cp out harness.CoryHarness \
  && echo '--- Edmontosaurus model (hadrosaur rig) ---' && java -cp out harness.EdmontoHarness \
  && echo '--- Iguanodon model (hadrosaur rig: the thumb spikes) ---' && java -cp out harness.IguanoHarness \
  && echo '--- Lambeosaurus model (hadrosaur rig) ---' && java -cp out harness.LambeoHarness \
  && echo '--- Maiasaura model (hadrosaur rig + MaiasauraPoser: feeding the young; standing guard over the colony) ---' && java -cp out harness.MaiaHarness \
  && echo '--- Mosasaurus model (swimmer rig) ---' && java -cp out harness.MosaHarness \
  && echo '--- Dunkleosteus model (swimmer rig + DunkleosteusPoser) ---' && java -cp out harness.DunkleHarness \
  && echo '--- Livyatan model (swimmer rig + LivyatanPoser: the whale stroke up and down, horizontal flukes, the head-butt, lobtailing) ---' && java -cp out harness.LivyatanHarness \
  && echo '--- Brachiosaurus model (quadruped rig + sauropod layer) ---' && java -cp out harness.BrachioHarness \
  && echo '--- Diplodocus model (quadruped rig + sauropod layer) ---' && java -cp out harness.DiploHarness \
  && echo '--- Ankylodocus model (quadruped rig + sauropod layer + AnkylodocusPoser: the tail-club flail L/R; feet planted, club and tail = server) ---' && java -cp out harness.AnkydocHarness \
  && echo '--- Apatosaurus model (quadruped rig + sauropod layer) ---' && java -cp out harness.ApatoHarness \
  && echo '--- Brontosaurus model (quadruped rig + sauropod layer + BrontosaurusPoser: the neck slam; feet planted) ---' && java -cp out harness.BrontoHarness \
  && echo '--- Mamenchisaurus model (quadruped rig + sauropod layer) ---' && java -cp out harness.MamenHarness \
  && echo '--- Camarasaurus model (quadruped rig + sauropod layer) ---' && java -cp out harness.CamaraHarness \
  && echo '--- Nigersaurus model (quadruped rig + sauropod layer) ---' && java -cp out harness.NigerHarness \
  && echo '--- Dreadnoughtus model (quadruped rig + sauropod layer) ---' && java -cp out harness.DreadHarness \
  && echo '--- Patagotitan model (quadruped rig + sauropod layer + PatagotitanPoser: the infrasound rumble; feet planted) ---' && java -cp out harness.PatagoHarness \
  && echo '--- Dimetrodon model (quadruped rig, sprawling: + DimetrodonPoser) ---' && java -cp out harness.DimetroHarness \
  && echo '--- Deinosuchus model (quadruped rig, a crocodile: + DeinosuchusPoser - the high walk, the belly crawl with the feet on the ground, basking agape, lying in wait with only the eyes out, the bellow, the hiss, the jaw hold and the death roll, carrying a hatchling) ---' && java -cp out harness.DeinosuchusHarness \
  && for f in species/*.run; do [ -f "$f" ] || continue; sh "$f" || exit 1; done \
  && echo '--- SWIMMING on every body plan (SwimAnimator: wading in, treading, cruising, turning, diving, hauling out; no pops) ---' && java -cp out harness.SwimHarness \
  && echo '--- MOVEMENT: the dinosaurs path planner on voxel worlds (GroundPlanner: squeezing, leaps, strides, drops, plants, lava, water; every leap flown in the game physics) ---' && java -cp out harness.NavTest \
  && echo '--- MOVEMENT: steering round corners, smooth speed, getting unstuck (SteerMath, StuckMonitor) ---' && java -cp out harness.SteerTest \
  && echo '--- MOVEMENT: the leap pose on every leaping body plan (LeapAnimator: crouch, flight, landing; feet planted, no pops) ---' && java -cp out harness.LeapHarness \
  && echo '--- the genetics-lab machines (client/lab/LabModel + LabMachineModels: every motion played on the work clock - no NaN, no pops, the loop tiles at 4.8 s; writes out/lab_poses.txt for tools/lab_art/lab_redesign/verify.py) ---' && java -cp out harness.LabMachineTest \
  && echo '--- EYES OPEN: every animal awake (idle, walking, running, swimming, alert, a hatchling; 60 s each) - each eye shut by its lid only in its blinks (<= 6 % of the time), the open lid clear of the eye, the lids shut over the eyes asleep (eye_boxes.py: the eyes from the geometry; EyeTest) ---' \
  && python3 eye_boxes.py out/eyes.txt && java -cp out harness.EyeTest out/eyes.txt
