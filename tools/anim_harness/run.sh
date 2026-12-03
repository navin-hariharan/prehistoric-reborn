#!/bin/sh
# Compiles the mod's real animation code (including the bundled Citadel-derived helpers) against minimal
# Minecraft stand-ins, runs every behaviour, keyframed action and leg-IK case, the foot-slide test (planted feet
# must not skate at any gait speed), then the ambush exit-finder tests and the stealth tests (StealthTest: StealthRules' view
# cone, occlusion and awareness memory), the prey-and-sounds policy (PreyFrightTest) and the hunting simulator (HuntSimTest: intercept, pack roles, prey flight, the search,
# old vs new); then the same animation and foot-slide
# tests on the T. rex, Scorpios rex, Distortus rex, Vastatosaurus rex, Indoraptor, Dilophosaurus, Mutadon, Oviraptor, Velociraptor, Spinoraptor, Baryonyx, Giganotosaurus, Raphus rex (+ RaphusRexPoser), Spinosaurus, Carnotaurus, Allosaurus, Ceratosaurus, Herrerasaurus, Suchomimus, Compsognathus, Microraptor, Gallimimus, Hypsilophodon, Pachycephalosaurus, Therizinosaurus, Pteranodon and Quetzalcoatlus models (same rig, their own geometry);
# then the quadruped rig (QuadHarness: every gait, state and action + the four-foot slide test): the Triceratops, Stegosaurus, Styracosaurus, Sinoceratops and Protoceratops (and the Smilodon, a big cat, with its own poses on top: SmiloHarness; the Ankylosaurus with AnkylosaurusPoser: AnkyHarness), and the sprawling Dimetrodon (+ DimetrodonPoser); the hadrosaur
# rig (HadrosaurHarness: the same plus running on two legs, the crest call, browsing high): the Parasaurolophus, Corythosaurus and Edmontosaurus; the
# sauropod layer on it (SauropodHarness: the neck's reach, rearing, the sneeze, the call): the Brachiosaurus, the Apatosaurus, the Mamenchisaurus, the Camarasaurus and the Dreadnoughtus; then the Mosasaurus model
# (the swimmer rig: MarineModel.java.tpl, driven by SwimAnim from simulated 3-D motion: SwimmerHarness) through every swim
# cycle (hover, cruise, sprint, glide, banked turns, the turn on the spot, climbing / diving, the blow), every action, and
# the whole hunt (stalk, dive, the charge from below, the seize and the drag under with the death roll, the boat ram, the
# leap, the lunge onto the bank and the slide back) with a pop check, and the Dunkleosteus model on the same rig with its
# DunkleosteusPoser (DunkleHarness).
# Then SWIMMING on every body plan (SwimHarness: client/model/SwimAnimator - wading in, treading water, cruising, turning,
# swimming hard, the Spinosaurus' and the fish-eaters' dives, hauling out up a bank; no part may pop between frames).
# The four fliers (Pteranodon, Quetzalcoatlus, Dimorphodon, Mutadon) also run the snatch through their posers (SnatchAnimator):
# the dive, the grab, laden flight in each grip, a struggle, the drop, the landing and feeding (SnatchSeq drives SnatchPose).
cd "$(dirname "$0")"
M=../../src/main/java/com/prehistoricreborn
rm -rf out && javac -J-Xmx1g -d out $(find src -name "*.java") $M/entity/IndominusState.java $M/entity/IndominusAction.java \
  $M/entity/anim/IndominusAnimState.java $M/client/model/IndominusRexModel.java $M/client/model/TyrannosaurusRexModel.java $M/client/model/ScorpiosRexModel.java $M/client/model/DistortusRexModel.java $M/client/model/VastatosaurusRexModel.java $M/client/model/IndoraptorModel.java $M/client/model/DilophosaurusModel.java $M/client/model/MutadonModel.java $M/client/model/OviraptorModel.java $M/client/model/VelociraptorModel.java $M/client/model/SpinoraptorModel.java $M/client/model/SpinoraptorPoser.java $M/client/model/BaryonyxModel.java $M/client/model/GiganotosaurusModel.java $M/client/model/RaphusRexModel.java $M/client/model/RaphusRexPoser.java $M/client/model/SpinosaurusModel.java $M/client/model/CarnotaurusModel.java $M/client/model/AllosaurusModel.java $M/client/model/CeratosaurusModel.java $M/client/model/HerrerasaurusModel.java $M/client/model/SuchomimusModel.java $M/client/model/CompsognathusModel.java $M/client/model/MicroceratusModel.java $M/client/model/MicroraptorModel.java $M/client/model/MicroraptorPoser.java $M/client/model/GallimimusModel.java $M/client/model/HypsilophodonModel.java $M/client/model/PachycephalosaurusModel.java $M/client/model/PachycephalosaurusPoser.java $M/entity/anim/PachyRamAnim.java $M/client/model/TherizinosaurusModel.java $M/client/model/PteranodonModel.java $M/client/model/PteranodonPoser.java $M/client/model/QuetzalcoatlusModel.java $M/client/model/QuetzalcoatlusPoser.java $M/client/model/DimorphodonModel.java $M/client/model/DimorphodonPoser.java $M/client/model/MutadonPoser.java $M/client/model/SnatchAnimator.java $M/entity/flight/SnatchPhase.java $M/entity/flight/SnatchPose.java $M/client/model/TriceratopsModel.java $M/client/model/StegosaurusModel.java $M/client/model/StyracosaurusModel.java $M/client/model/SinoceratopsModel.java $M/client/model/ProtoceratopsModel.java $M/client/model/SmilodonModel.java $M/client/model/SmilodonPoser.java $M/client/model/AnkylosaurusModel.java $M/client/model/AnkylosaurusPoser.java $M/entity/AnkylosaurusClub.java $M/client/model/ParasaurolophusModel.java $M/client/model/CorythosaurusModel.java $M/client/model/EdmontosaurusModel.java $M/client/model/LambeosaurusModel.java $M/entity/herbivore/HadrosaurSentinel.java $M/client/model/MosasaurusModel.java $M/client/model/DunkleosteusModel.java $M/client/model/DunkleosteusPoser.java $M/entity/marine/SwimAnim.java $M/entity/marine/MarinePhase.java $M/client/model/BrachiosaurusModel.java $M/client/model/DiplodocusModel.java $M/client/model/AnkylodocusModel.java $M/client/model/AnkylodocusPoser.java $M/entity/AnkylodocusClub.java $M/client/model/ApatosaurusModel.java $M/client/model/MamenchisaurusModel.java $M/client/model/CamarasaurusModel.java $M/client/model/NigersaurusModel.java $M/client/model/DreadnoughtusModel.java $M/client/model/DimetrodonModel.java $M/client/model/DimetrodonPoser.java $M/client/model/SauropodAnimator.java $M/entity/sauropod/SauropodPose.java $M/client/model/SwimAnimator.java $M/entity/swim/SwimStyle.java $M/client/model/FeedingAnimator.java $M/client/model/BipedFeedPoser.java $M/entity/herbivore/FeedingPose.java $M/entity/herbivore/FeedingCycle.java $M/entity/ai/HidingSpotAnalyzer.java $M/entity/ai/StealthRules.java \
  $M/entity/ai/PursuitPlanner.java $M/entity/ai/PackTactics.java $M/entity/ai/EscapePlanner.java $M/entity/ai/SearchPlanner.java \
  $M/entity/ai/BarrierPlanner.java $M/entity/sound/NoiseCallGate.java $M/entity/pet/PetTrust.java \
  $M/entity/sound/SoundKind.java $M/entity/sound/PreyFright.java $M/entity/sound/SoundResponse.java \
  $M/client/model/LeapAnimator.java $M/entity/locomotion/Terrain.java $M/entity/locomotion/Gait.java $M/entity/locomotion/LeapMath.java \
  $M/entity/locomotion/GroundPlanner.java $M/entity/locomotion/SteerMath.java $M/entity/locomotion/StuckMonitor.java \
  $M/lib/citadel/animation/Animation.java $M/lib/citadel/animation/IAnimatedEntity.java \
  $M/lib/citadel/client/model/*.java && java -cp out harness.AnimHarness && java -cp out harness.SlipTest && java -cp out harness.AmbushTest \
  && echo '--- Stealth: the view cone, occlusion, the awareness memory (StealthRules) ---' && java -cp out harness.StealthTest \
  && echo '--- Hunting tactics: the chase simulator (PursuitPlanner, PackTactics, EscapePlanner, SearchPlanner vs the old hunt) ---' && java -cp out harness.HuntSimTest \
  && echo '--- Pachycephalosaurus: getting into the house (BarrierPlanner) ---' && java -cp out harness.BarrierTest \
  && echo '--- Pachycephalosaurus: its calls at a bell rung over and over (NoiseCallGate) ---' && java -cp out harness.PachyNoiseCallTest \
  && echo '--- the small pets: never a threat from the owner (PetTrust) ---' && java -cp out harness.PetTrustTest \
  && echo '--- prey and sounds: run, stand or investigate; the way out; the herd; once per burst (SoundResponse, PreyFright) ---' && java -cp out harness.PreyFrightTest \
  && echo '--- T. rex model ---' && java -cp out harness.TrexHarness && java -cp out harness.TrexSlipTest \
  && echo '--- Scorpios rex model ---' && java -cp out harness.ScorpHarness && java -cp out harness.ScorpSlipTest \
  && echo '--- Distortus rex model ---' && java -cp out harness.DistHarness && java -cp out harness.DistSlipTest \
  && echo '--- Vastatosaurus rex model ---' && java -cp out harness.VRexHarness && java -cp out harness.VRexSlipTest \
  && echo '--- Indoraptor model ---' && java -cp out harness.IndoHarness && java -cp out harness.IndoSlipTest \
  && echo '--- Dilophosaurus model ---' && java -cp out harness.DiloHarness && java -cp out harness.DiloSlipTest \
  && echo '--- Mutadon model (+ MutadonPoser: the snatch) ---' && java -cp out harness.TempHarness && java -cp out harness.TempSlipTest \
  && echo '--- Oviraptor model ---' && java -cp out harness.OviHarness && java -cp out harness.OviSlipTest \
  && echo '--- Velociraptor model ---' && java -cp out harness.RaptorHarness && java -cp out harness.RaptorSlipTest \
  && echo '--- Spinoraptor model (+ SpinoraptorPoser: the sail display) ---' && java -cp out harness.SpinoraptorHarness && java -cp out harness.SpinoraptorSlipTest \
  && echo '--- Baryonyx model ---' && java -cp out harness.BaryHarness && java -cp out harness.BarySlipTest \
  && echo '--- Giganotosaurus model ---' && java -cp out harness.GigaHarness && java -cp out harness.GigaSlipTest \
  && echo '--- Raphus rex model (the DodoRex; + RaphusRexPoser: the strut and head-bob, the feather display, the dust bath) ---' && java -cp out harness.RaphusHarness && java -cp out harness.RaphusSlipTest \
  && echo '--- Spinosaurus model ---' && java -cp out harness.SpinoHarness && java -cp out harness.SpinoSlipTest \
  && echo '--- Carnotaurus model ---' && java -cp out harness.CarnoHarness && java -cp out harness.CarnoSlipTest \
  && echo '--- Allosaurus model ---' && java -cp out harness.AlloHarness && java -cp out harness.AlloSlipTest \
  && echo '--- Ceratosaurus model ---' && java -cp out harness.CeratoHarness && java -cp out harness.CeratoSlipTest \
  && echo '--- Herrerasaurus model ---' && java -cp out harness.HerreraHarness && java -cp out harness.HerreraSlipTest \
  && echo '--- Suchomimus model ---' && java -cp out harness.SuchoHarness && java -cp out harness.SuchoSlipTest \
  && echo '--- Compsognathus model ---' && java -cp out harness.CompyHarness && java -cp out harness.CompySlipTest \
  && echo '--- Microceratus model ---' && java -cp out harness.MicrocerHarness && java -cp out harness.MicrocerSlipTest \
  && echo '--- Microraptor model (+ MicroraptorPoser: folding / gliding wings) ---' && java -cp out harness.MicroHarness && java -cp out harness.MicroSlipTest \
  && echo '--- Gallimimus model ---' && java -cp out harness.GalliHarness && java -cp out harness.GalliSlipTest \
  && echo '--- Hypsilophodon model ---' && java -cp out harness.HypsiHarness && java -cp out harness.HypsiSlipTest \
  && echo '--- Pachycephalosaurus model ---' && java -cp out harness.PachyHarness && java -cp out harness.PachySlipTest \
  && echo '--- Therizinosaurus model ---' && java -cp out harness.TheriHarness && java -cp out harness.TheriSlipTest \
  && echo '--- the two-legged plant-eaters feeding (BipedFeedPoser: Gallimimus, Hypsilophodon, Pachycephalosaurus, Therizinosaurus, Microceratus) ---' && java -cp out harness.BipedFeedHarness \
  && echo '--- Pteranodon model (+ PteranodonPoser: the snatch) ---' && java -cp out harness.PteroHarness && java -cp out harness.PteroSlipTest \
  && echo '--- Quetzalcoatlus model (the Pteranodon recipe; + QuetzalcoatlusPoser: crest display, the snatch) ---' && java -cp out harness.QuetzHarness && java -cp out harness.QuetzSlipTest \
  && echo '--- Dimorphodon model (the Pteranodon rig; + clinging to a trunk; + DimorphodonPoser: the snatch) ---' && java -cp out harness.DimorphHarness && java -cp out harness.DimorphSlipTest \
  && echo '--- Triceratops model (quadruped rig) ---' && java -cp out harness.TrikeHarness \
  && echo '--- Stegosaurus model (quadruped rig) ---' && java -cp out harness.StegoHarness \
  && echo '--- Styracosaurus model (quadruped rig) ---' && java -cp out harness.StyracoHarness \
  && echo '--- Sinoceratops model (quadruped rig) ---' && java -cp out harness.SinoHarness \
  && echo '--- Protoceratops model (quadruped rig, small pet) ---' && java -cp out harness.ProtoHarness \
  && echo '--- Smilodon model (quadruped rig + SmilodonPoser: the crouch, the pounce, the pin) ---' && java -cp out harness.SmiloHarness \
  && echo '--- Ankylosaurus model (quadruped rig + AnkylosaurusPoser: hunker, the tail-club swing L/R, a calf wag; feet planted, club = server club) ---' && java -cp out harness.AnkyHarness \
  && echo '--- Parasaurolophus model (hadrosaur rig) ---' && java -cp out harness.ParaHarness \
  && echo '--- Corythosaurus model (hadrosaur rig) ---' && java -cp out harness.CoryHarness \
  && echo '--- Edmontosaurus model (hadrosaur rig) ---' && java -cp out harness.EdmontoHarness \
  && echo '--- Lambeosaurus model (hadrosaur rig) ---' && java -cp out harness.LambeoHarness \
  && echo '--- Mosasaurus model (swimmer rig) ---' && java -cp out harness.MosaHarness \
  && echo '--- Dunkleosteus model (swimmer rig + DunkleosteusPoser) ---' && java -cp out harness.DunkleHarness \
  && echo '--- Brachiosaurus model (quadruped rig + sauropod layer) ---' && java -cp out harness.BrachioHarness \
  && echo '--- Diplodocus model (quadruped rig + sauropod layer) ---' && java -cp out harness.DiploHarness \
  && echo '--- Ankylodocus model (quadruped rig + sauropod layer + AnkylodocusPoser: the tail-club flail L/R; feet planted, club and tail = server) ---' && java -cp out harness.AnkydocHarness \
  && echo '--- Apatosaurus model (quadruped rig + sauropod layer) ---' && java -cp out harness.ApatoHarness \
  && echo '--- Mamenchisaurus model (quadruped rig + sauropod layer) ---' && java -cp out harness.MamenHarness \
  && echo '--- Camarasaurus model (quadruped rig + sauropod layer) ---' && java -cp out harness.CamaraHarness \
  && echo '--- Nigersaurus model (quadruped rig + sauropod layer) ---' && java -cp out harness.NigerHarness \
  && echo '--- Dreadnoughtus model (quadruped rig + sauropod layer) ---' && java -cp out harness.DreadHarness \
  && echo '--- Dimetrodon model (quadruped rig, sprawling: + DimetrodonPoser) ---' && java -cp out harness.DimetroHarness \
  && echo '--- SWIMMING on every body plan (SwimAnimator: wading in, treading, cruising, turning, diving, hauling out; no pops) ---' && java -cp out harness.SwimHarness \
  && echo '--- MOVEMENT: the dinosaurs path planner on voxel worlds (GroundPlanner: squeezing, leaps, strides, drops, plants, lava, water; every leap flown in the game physics) ---' && java -cp out harness.NavTest \
  && echo '--- MOVEMENT: steering round corners, smooth speed, getting unstuck (SteerMath, StuckMonitor) ---' && java -cp out harness.SteerTest \
  && echo '--- MOVEMENT: the leap pose on every leaping body plan (LeapAnimator: crouch, flight, landing; feet planted, no pops) ---' && java -cp out harness.LeapHarness
