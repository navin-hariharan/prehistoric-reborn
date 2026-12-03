<div align="center">

<img src="docs/branding/banner.png" alt="Prehistoric Reborn" width="100%">

# Prehistoric Reborn

**Fifty-two prehistoric animals - nine film- and game-inspired lab hybrids, 36 dinosaurs, three flying reptiles, two giants of the sea, a sail-backed synapsid and a sabre-toothed cat - with real senses, smart AI and a full procedural animation system, for Minecraft 1.21.1 on NeoForge.**

<a href="https://github.com/navin-hariharan/prehistoric-reborn/releases/latest"><img src="https://img.shields.io/badge/version-1.0.0-2ea44f?style=for-the-badge" alt="Version"></a>
<img src="https://img.shields.io/badge/Minecraft-1.21.1-62b47a?style=for-the-badge" alt="Minecraft 1.21.1">
<img src="https://img.shields.io/badge/NeoForge-21.1.1%2B-e04e14?style=for-the-badge" alt="NeoForge 21.1.1+">
<img src="https://img.shields.io/badge/Java-21-b07219?style=for-the-badge" alt="Java 21">
<a href="LICENSE.md"><img src="https://img.shields.io/badge/licence-MIT-blue?style=for-the-badge" alt="Licence: MIT"></a>
<a href="docs/Dinosaurs-list.md"><img src="https://img.shields.io/badge/animals-52%20of%20125-f0a500?style=for-the-badge" alt="52 of 125 planned animals"></a>

<img src="docs/images/lineup.png" alt="All 52 animals side by side at their true in-game sizes" width="100%">

<sub>All 52 animals at their true in-game sizes, from the Microraptor to the Dreadnoughtus</sub>

**[⬇️ Download](https://github.com/navin-hariharan/prehistoric-reborn/releases/latest)** · **[📜 Changelog](CHANGELOG.md)** · **[🗺️ Roadmap](docs/Dinosaurs-list.md)** · **[🖼️ Pictures](docs/README.md)** · **[🧬 Genetics lab](docs/GENETICS_LAB.md)** · **[🐞 Report a bug](https://github.com/navin-hariharan/prehistoric-reborn/issues)** · **[🛒 CurseForge & Modrinth page](docs/marketplaces.md)**

</div>

---

Every animal has its own model, skins, sounds and behaviour, and they all share one brain: they hunt only what they
can **see**, hear footsteps, vibrations and noise like real animals, retreat to heal, guard territories, sleep, breed
and lay eggs. No other mods or libraries are needed (no GeckoLib): the animation system and the bundled parts of
Citadel are built in. [Jade](#jade-and-jei) and [JEI](#jade-and-jei) are supported if you have them.

**Every animal comes from the lab: none spawns in the world.** You draw blood from Minecraft animals, turn it into
dinosaur DNA in the [Genetics Lab](#genetics-lab) and hatch the egg.

| Group | | The animals |
|:--|:--:|:--|
| 🧬 Lab-made hybrids | 9 | [Indominus rex](#indominus-rex), [Scorpios rex](#scorpios-rex-e750), [Distortus rex](#distortus-rex-d-rex), [Vastatosaurus rex](#vastatosaurus-rex-v-rex), [Indoraptor](#indoraptor), [Mutadon](#mutadon), [Spinoraptor](#spinoraptor), [Ankylodocus](#ankylodocus) and [Raphus rex](#raphus-rex-dodorex) - the killers kill everything they see; the Ankylodocus is a plant-eater that only defends itself |
| 🥩 Carnivores | 14 | [Tyrannosaurus rex](#tyrannosaurus-rex), [Giganotosaurus](#giganotosaurus), [Spinosaurus](#spinosaurus), [Baryonyx](#baryonyx), [Suchomimus](#suchomimus), [Allosaurus](#allosaurus), [Carnotaurus](#carnotaurus), [Ceratosaurus](#ceratosaurus), [Herrerasaurus](#herrerasaurus), [Dilophosaurus](#dilophosaurus), [Velociraptor](#velociraptor), [Compsognathus](#compsognathus), [Microraptor](#microraptor) and [Smilodon](#smilodon) (a mammal) |
| 🍖 Omnivores | 2 | [Oviraptor](#oviraptor) and [Gallimimus](#gallimimus) |
| 🌿 Herbivores | 21 | [Triceratops](#triceratops), [Styracosaurus](#styracosaurus), [Sinoceratops](#sinoceratops), [Protoceratops](#protoceratops), [Microceratus](#microceratus), [Stegosaurus](#stegosaurus), [Ankylosaurus](#ankylosaurus), [Pachycephalosaurus](#pachycephalosaurus), [Hypsilophodon](#hypsilophodon), [Therizinosaurus](#therizinosaurus), [Parasaurolophus](#parasaurolophus), [Corythosaurus](#corythosaurus), [Edmontosaurus](#edmontosaurus), [Lambeosaurus](#lambeosaurus), [Brachiosaurus](#brachiosaurus), [Diplodocus](#diplodocus), [Apatosaurus](#apatosaurus), [Mamenchisaurus](#mamenchisaurus), [Camarasaurus](#camarasaurus), [Nigersaurus](#nigersaurus) and [Dreadnoughtus](#dreadnoughtus) |
| 🌊 Prehistoric creatures (not dinosaurs) | 6 | [Pteranodon](#pteranodon), [Quetzalcoatlus](#quetzalcoatlus), [Dimorphodon](#dimorphodon), [Mosasaurus](#mosasaurus), [Dunkleosteus](#dunkleosteus) and [Dimetrodon](#dimetrodon) |

- **Pets (6):** [Oviraptor](#oviraptor), [Compsognathus](#compsognathus), [Microraptor](#microraptor), [Protoceratops](#protoceratops), [Hypsilophodon](#hypsilophodon) and [Microceratus](#microceratus) - see [Small pets and companions](#small-pets-and-companions). The **Velociraptor** can be partly tamed by raising it, and herbivore calves imprint on whoever hatches them.
- **The one flying mount:** the [Pteranodon](#pteranodon) - see [The flying mount](#the-flying-mount).
- **Fliers:** the Pteranodon, Quetzalcoatlus, Dimorphodon and Mutadon fly; the Microraptor glides. **Swimmers:** the Mosasaurus (a marine reptile) and the Dunkleosteus (an armoured fish) never leave the water.
- **Not dinosaurs (7):** the three pterosaurs, the Mosasaurus, the Dunkleosteus, the Dimetrodon (a synapsid) and the Smilodon (a mammal).

## Contents

- [The animals](#the-animals) · [In motion](#in-motion) · [Install](#install-players)
- [Genetics lab](#genetics-lab) · [Paleontologist's Handbook](#paleontologists-handbook) · [Jade and JEI](#jade-and-jei) · [Creative tab](#creative-tab) · [Configuration](#configuration)
- [Shared systems](#shared-systems): [the shared brain](#the-shared-brain) · [animation](#animation-system) · [small pets](#small-pets-and-companions) · [the flying mount](#the-flying-mount) · [the food chain](#food-chain--vanilla-mobs) · [herbivores and the quadruped rig](#herbivore-brain-and-quadruped-rig) · [hadrosaurs](#hadrosaur-brain-and-rig) · [sauropods](#sauropod-body-and-animation-layer) · [swimmers](#swimmers) · [river fishing](#river-fishing) · [logging](#logging)
- [Lab-made hybrids](#lab-made-hybrids): [Indominus rex](#indominus-rex) · [Scorpios rex](#scorpios-rex-e750) · [Distortus rex](#distortus-rex-d-rex) · [Vastatosaurus rex](#vastatosaurus-rex-v-rex) · [Indoraptor](#indoraptor) · [Mutadon](#mutadon) · [Spinoraptor](#spinoraptor) · [Ankylodocus](#ankylodocus) · [Raphus rex](#raphus-rex-dodorex)
- [Carnivores](#carnivores): [Tyrannosaurus rex](#tyrannosaurus-rex) · [Giganotosaurus](#giganotosaurus) · [Spinosaurus](#spinosaurus) · [Baryonyx](#baryonyx) · [Suchomimus](#suchomimus) · [Allosaurus](#allosaurus) · [Carnotaurus](#carnotaurus) · [Ceratosaurus](#ceratosaurus) · [Herrerasaurus](#herrerasaurus) · [Dilophosaurus](#dilophosaurus) · [Velociraptor](#velociraptor) · [Compsognathus](#compsognathus) · [Microraptor](#microraptor) · [Smilodon](#smilodon)
- [Omnivores](#omnivores): [Oviraptor](#oviraptor) · [Gallimimus](#gallimimus)
- [Herbivores](#herbivores): [Triceratops](#triceratops) · [Styracosaurus](#styracosaurus) · [Sinoceratops](#sinoceratops) · [Protoceratops](#protoceratops) · [Microceratus](#microceratus) · [Stegosaurus](#stegosaurus) · [Ankylosaurus](#ankylosaurus) · [Pachycephalosaurus](#pachycephalosaurus) · [Hypsilophodon](#hypsilophodon) · [Therizinosaurus](#therizinosaurus) · [Parasaurolophus](#parasaurolophus) · [Corythosaurus](#corythosaurus) · [Edmontosaurus](#edmontosaurus) · [Lambeosaurus](#lambeosaurus) · [Brachiosaurus](#brachiosaurus) · [Diplodocus](#diplodocus) · [Apatosaurus](#apatosaurus) · [Mamenchisaurus](#mamenchisaurus) · [Camarasaurus](#camarasaurus) · [Nigersaurus](#nigersaurus) · [Dreadnoughtus](#dreadnoughtus)
- [Prehistoric creatures (not dinosaurs)](#prehistoric-creatures-not-dinosaurs): [Pteranodon](#pteranodon) · [Quetzalcoatlus](#quetzalcoatlus) · [Dimorphodon](#dimorphodon) · [Mosasaurus](#mosasaurus) · [Dunkleosteus](#dunkleosteus) · [Dimetrodon](#dimetrodon)
- [Releases and changelog](#releases-and-changelog-maintainers) · [Build](#build-developers) · [Tools](#tools-tools) · [Repository files](#repository-files) · [Credits and licences](#credits-and-licences)

## The animals

### Lab-made hybrids (9)

<table>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#indominus-rex"><img src="docs/images/indominus_rex/card.png" alt="Indominus rex" width="100%"></a></p>
<p><b><a href="#indominus-rex">Indominus rex</a></b></p>
<p><sub>8 colour variants · chameleon camouflage · fakes giving up, then ambushes</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#scorpios-rex-e750"><img src="docs/images/scorpios_rex/card.png" alt="Scorpios rex" width="100%"></a></p>
<p><b><a href="#scorpios-rex-e750">Scorpios rex (E750)</a></b></p>
<p><sub>feral · climbs · venom spines · pounces</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#distortus-rex-d-rex"><img src="docs/images/distortus_rex/card.png" alt="Distortus rex" width="100%"></a></p>
<p><b><a href="#distortus-rex-d-rex">Distortus rex (D-Rex)</a></b></p>
<p><sub>six limbs · knuckle-walks · grabs and holds its prey</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#vastatosaurus-rex-v-rex"><img src="docs/images/vastatosaurus_rex/card.png" alt="Vastatosaurus rex" width="100%"></a></p>
<p><b><a href="#vastatosaurus-rex-v-rex">Vastatosaurus rex (V-Rex)</a></b></p>
<p><sub>crushes prey in its jaws · lies in wait · males, females, juveniles</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#indoraptor"><img src="docs/images/indoraptor/card.png" alt="Indoraptor" width="100%"></a></p>
<p><b><a href="#indoraptor">Indoraptor</a></b></p>
<p><sub>opens doors · works buttons and levers · plays dead · follows the laser</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#mutadon"><img src="docs/images/mutadon/card.png" alt="Mutadon" width="100%"></a></p>
<p><b><a href="#mutadon">Mutadon</a></b></p>
<p><sub>flies and perches · dives on its prey · runs and pounces · hunts in packs</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#spinoraptor"><img src="docs/images/spinoraptor/card.png" alt="Spinoraptor" width="100%"></a></p>
<p><b><a href="#spinoraptor">Spinoraptor</a></b></p>
<p><sub>Spinosaurus x Velociraptor · pack pounce and pin · sail display · swims and fishes · glows (Lux)</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#ankylodocus"><img src="docs/images/ankylodocus/card.png" alt="Ankylodocus" width="100%"></a></p>
<p><b><a href="#ankylodocus">Ankylodocus</a></b></p>
<p><sub>tail club on a whip tail · breaks bones · chainmail armour · spikes that bite back</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#raphus-rex-dodorex"><img src="docs/images/raphus_rex/card.png" alt="Raphus rex" width="100%"></a></p>
<p><b><a href="#raphus-rex-dodorex">Raphus rex (DodoRex)</a></b></p>
<p><sub>dodo beak that crushes shields · hooks and flings · feather display · lured by fruit</sub></p>
</td>
<td align="center" valign="top" width="50%"></td>
</tr>
</table>

### Carnivores (14)

<table>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#tyrannosaurus-rex"><img src="docs/images/tyrannosaurus_rex/card.png" alt="Tyrannosaurus rex" width="100%"></a></p>
<p><b><a href="#tyrannosaurus-rex">Tyrannosaurus rex</a></b></p>
<p><sub>6 variants · males and females · T. rex team up against rivals</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#giganotosaurus"><img src="docs/images/giganotosaurus/card.png" alt="Giganotosaurus" width="100%"></a></p>
<p><b><a href="#giganotosaurus">Giganotosaurus</a></b></p>
<p><sub>biggest land carnivore · bleeding slashing bite · hunts down the T. rex · body slam · ground-shaking stomp · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#spinosaurus"><img src="docs/images/spinosaurus/card.png" alt="Spinosaurus" width="100%"></a></p>
<p><b><a href="#spinosaurus">Spinosaurus</a></b></p>
<p><sub>the great sail · lies in wait under the water · bursts out at the bank · catches fish · hunts down every T. rex · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#baryonyx"><img src="docs/images/baryonyx/card.png" alt="Baryonyx" width="100%"></a></p>
<p><b><a href="#baryonyx">Baryonyx</a></b></p>
<p><sub>hooks fish out of rivers · swims after you · fire doesn't stop it · siblings avenge each other · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#suchomimus"><img src="docs/images/suchomimus/card.png" alt="Suchomimus" width="100%"></a></p>
<p><b><a href="#suchomimus">Suchomimus</a></b></p>
<p><sub>the crocodile mimic · stands in the shallows like a heron · snaps fish out of the river · drags you into the water · gives way to the Spinosaurus · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#allosaurus"><img src="docs/images/allosaurus/card.png" alt="Allosaurus" width="100%"></a></p>
<p><b><a href="#allosaurus">Allosaurus</a></b></p>
<p><sub>gaping hatchet bite that bleeds · lets giants bleed out · hunts in loose groups · raids camps at night · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#carnotaurus"><img src="docs/images/carnotaurus/card.png" alt="Carnotaurus" width="100%"></a></p>
<p><b><a href="#carnotaurus">Carnotaurus</a></b></p>
<p><sub>bull charge and horn ram · can't turn at speed · chameleon skin by night · hunts in pairs · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#ceratosaurus"><img src="docs/images/ceratosaurus/card.png" alt="Ceratosaurus" width="100%"></a></p>
<p><b><a href="#ceratosaurus">Ceratosaurus</a></b></p>
<p><sub>lurks in the water and lunges · catches fish · blade teeth that bleed · rival of the Allosaurus · fears the Spinosaurus and lava · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#herrerasaurus"><img src="docs/images/herrerasaurus/card.png" alt="Herrerasaurus" width="100%"></a></p>
<p><b><a href="#herrerasaurus">Herrerasaurus</a></b></p>
<p><sub>one of the first dinosaurs · ambushes from cover and at night · pounces · grips its prey in its jaws · a loner · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#dilophosaurus"><img src="docs/images/dilophosaurus/card.png" alt="Dilophosaurus" width="100%"></a></p>
<p><b><a href="#dilophosaurus">Dilophosaurus</a></b></p>
<p><sub>frill display · blinding venom spit · calls its pack</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#velociraptor"><img src="docs/images/velociraptor/card.png" alt="Velociraptor" width="100%"></a></p>
<p><b><a href="#velociraptor">Velociraptor</a></b></p>
<p><sub>pack hunter · flanks · pounces · opens doors · imprints on you · the clicker · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#compsognathus"><img src="docs/images/compsognathus/card.png" alt="Compsognathus" width="100%"></a></p>
<p><b><a href="#compsognathus">Compsognathus</a></b></p>
<p><sub>timid alone, bold in a pack · swarms the weak · venomous nips · a pet that fetches, warns you of monsters and harasses your foes · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#microraptor"><img src="docs/images/microraptor/card.png" alt="Microraptor" width="100%"></a></p>
<p><b><a href="#microraptor">Microraptor</a></b></p>
<p><sub>the four-winged glider · climbs trees, glides down and strikes from above · drawn to lanterns · a pet that rides on your shoulder, slows your fall and spots hidden monsters · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#smilodon"><img src="docs/images/smilodon/card.png" alt="Smilodon" width="100%"></a></p>
<p><b><a href="#smilodon">Smilodon</a></b></p>
<p><sub>the sabre-toothed cat (a mammal) · stalks and pounces from cover · pins its prey, then the sabre stab · hunts big game with its pride · cares for its wounded · Ice Age's Diego · 4 coats</sub></p>
</td>
</tr>
</table>

### Omnivores (2)

<table>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#oviraptor"><img src="docs/images/oviraptor/card.png" alt="Oviraptor" width="100%"></a></p>
<p><b><a href="#oviraptor">Oviraptor</a></b></p>
<p><sub>tame it with eggs · a pet that sits, follows and defends you · egg thief · broods its nest · flocks</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#gallimimus"><img src="docs/images/gallimimus/card.png" alt="Gallimimus" width="100%"></a></p>
<p><b><a href="#gallimimus">Gallimimus</a></b></p>
<p><sub>the fastest runner · flocks that wheel together · stampedes that bowl you over and leap logs · races riders · prey for the T. rex · 4 colours</sub></p>
</td>
</tr>
</table>

### Herbivores (21)

<table>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#triceratops"><img src="docs/images/triceratops/card.png" alt="Triceratops" width="100%"></a></p>
<p><b><a href="#triceratops">Triceratops</a></b></p>
<p><sub>the three-horned face · grazes · herds · warns you off, then charges · defends its calves · locks horns · the sick trike · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#styracosaurus"><img src="docs/images/styracosaurus/card.png" alt="Styracosaurus" width="100%"></a></p>
<p><b><a href="#styracosaurus">Styracosaurus</a></b></p>
<p><sub>long nasal-horn charge that bleeds · spiked frill that bites back · rings its calves against predators · bluffs hunters off · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#sinoceratops"><img src="docs/images/sinoceratops/card.png" alt="Sinoceratops" width="100%"></a></p>
<p><b><a href="#sinoceratops">Sinoceratops</a></b></p>
<p><sub>gentle and curious: sniffs and licks you when you lie down · calmed by food · rams free of a biting predator · stampedes from lab hybrids · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#protoceratops"><img src="docs/images/protoceratops/card.png" alt="Protoceratops" width="100%"></a></p>
<p><b><a href="#protoceratops">Protoceratops</a></b></p>
<p><sub>the Fighting Dinosaurs' ceratopsian, sheep-sized · clamps its parrot beak on a raptor and holds on (broken bone) · raptors back off from its frill display · nesting colonies, eggs buried in sand · crops dead bushes and cacti · a pet that guards you, digs up finds in sand and gravel and excavates suspicious blocks · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#microceratus"><img src="docs/images/microceratus/card.png" alt="Microceratus" width="100%"></a></p>
<p><b><a href="#microceratus">Microceratus</a></b></p>
<p><sub>the tiniest ceratopsian · skittish herds that scatter every which way and hide in the undergrowth · eats ferns, flowers, berries - and your litter (Jurassic World) · a pet that forages berries and mushrooms for you, warns you of danger from afar and runs rings round your attackers · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#stegosaurus"><img src="docs/images/stegosaurus/card.png" alt="Stegosaurus" width="100%"></a></p>
<p><b><a href="#stegosaurus">Stegosaurus</a></b></p>
<p><sub>thagomizer swing that bleeds · plates flush red when alarmed · easily startled · guards its calves · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#ankylosaurus"><img src="docs/images/ankylosaurus/card.png" alt="Ankylosaurus" width="100%"></a></p>
<p><b><a href="#ankylosaurus">Ankylosaurus</a></b></p>
<p><sub>the living tank · arrows glance off its armour · bone-breaking tail club · hunkers down · can be flipped onto its back · stampedes · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#pachycephalosaurus"><img src="docs/images/pachycephalosaurus/card.png" alt="Pachycephalosaurus" width="100%"></a></p>
<p><b><a href="#pachycephalosaurus">Pachycephalosaurus</a></b></p>
<p><sub>the dome-head · warns you off, then rams · knocks you out of boats and minecarts · smashes through weak walls · head-butting contests · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#hypsilophodon"><img src="docs/images/hypsilophodon/card.png" alt="Hypsilophodon" width="100%"></a></p>
<p><b><a href="#hypsilophodon">Hypsilophodon</a></b></p>
<p><sub>the little gazelle of the fern brakes · herds with a lookout that raise the alarm · zig-zag escape sprint that makes blows miss · forages ferns, roots and berries, raids farms · a pet that speeds you up as you run together, digs up roots for you and leads you home with a compass · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#therizinosaurus"><img src="docs/images/therizinosaurus/card.png" alt="Therizinosaurus" width="100%"></a></p>
<p><b><a href="#therizinosaurus">Therizinosaurus</a></b></p>
<p><sub>metre-long scythe claws that bleed · impales giants · territorial · near-blind: keep still and it loses you · pulls branches down · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#parasaurolophus"><img src="docs/images/parasaurolophus/card.png" alt="Parasaurolophus" width="100%"></a></p>
<p><b><a href="#parasaurolophus">Parasaurolophus</a></b></p>
<p><sub>crest alarm call · runs on two legs · herd stampede · mixed herds · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#corythosaurus"><img src="docs/images/corythosaurus/card.png" alt="Corythosaurus" width="100%"></a></p>
<p><b><a href="#corythosaurus">Corythosaurus</a></b></p>
<p><sub>booming helmet call · breeding display · escapes into deep water · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#edmontosaurus"><img src="docs/images/edmontosaurus/card.png" alt="Edmontosaurus" width="100%"></a></p>
<p><b><a href="#edmontosaurus">Edmontosaurus</a></b></p>
<p><sub>huge migrating herds · stand-off against hunters · survives tail bites · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#lambeosaurus"><img src="docs/images/lambeosaurus/card.png" alt="Lambeosaurus" width="100%"></a></p>
<p><b><a href="#lambeosaurus">Lambeosaurus</a></b></p>
<p><sub>hatchet crest · herd sentinels on watch · mobs small hunters · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#brachiosaurus"><img src="docs/images/brachiosaurus/card.png" alt="Brachiosaurus" width="100%"></a></p>
<p><b><a href="#brachiosaurus">Brachiosaurus</a></b></p>
<p><sub>true scale, the tallest animal in the mod · browses the tree tops · rears up and lands with a thud · eats from your hand - and sneezes · the herd song · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#diplodocus"><img src="docs/images/diplodocus/card.png" alt="Diplodocus" width="100%"></a></p>
<p><b><a href="#diplodocus">Diplodocus</a></b></p>
<p><sub>one of the longest dinosaurs, true scale · the whip crack: the lash strikes 13 blocks behind · rears up in a tripod · sweeps its neck across the ground · hatchlings hide in the forest · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#apatosaurus"><img src="docs/images/apatosaurus/card.png" alt="Apatosaurus" width="100%"></a></p>
<p><b><a href="#apatosaurus">Apatosaurus</a></b></p>
<p><sub>whip-tailed sauropod, true scale · supersonic tail crack · the herd mourns its dead · stampedes from fire · calves in the middle · ground-shaking steps · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#mamenchisaurus"><img src="docs/images/mamenchisaurus/card.png" alt="Mamenchisaurus" width="100%"></a></p>
<p><b><a href="#mamenchisaurus">Mamenchisaurus</a></b></p>
<p><sub>the longest neck of any animal, true scale · feeds from one spot across rivers and ravines · loves bamboo · the lookout's alarm · stampedes in the roundup · tail club · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#camarasaurus"><img src="docs/images/camarasaurus/card.png" alt="Camarasaurus" width="100%"></a></p>
<p><b><a href="#camarasaurus">Camarasaurus</a></b></p>
<p><sub>the commonest Morrison sauropod, true scale · spoon teeth for tough plants · herds migrate in a column · trumpeting calls · calves hide · crushing stomp · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#nigersaurus"><img src="docs/images/nigersaurus/card.png" alt="Nigersaurus" width="100%"></a></p>
<p><b><a href="#nigersaurus">Nigersaurus</a></b></p>
<p><sub>the "Mesozoic cow" · a vacuum-cleaner head with 500 teeth · mows paths through the grass · sheds its teeth · swims to escape · prey for the big hunters · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#dreadnoughtus"><img src="docs/images/dreadnoughtus/card.png" alt="Dreadnoughtus" width="100%"></a></p>
<p><b><a href="#dreadnoughtus">Dreadnoughtus</a></b></p>
<p><sub>the titanosaur that fears nothing, the heaviest animal in the mod · osteoderm armour · a tail swipe that sends you flying · earth-shaking steps · walks through forests · throat-sac display · eggs in warm ground · 4 colours</sub></p>
</td>
<td valign="top" width="50%"></td>
</tr>
</table>

### Prehistoric creatures (not dinosaurs) (6)

<table>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#pteranodon"><img src="docs/images/pteranodon/card.png" alt="Pteranodon" width="100%"></a></p>
<p><b><a href="#pteranodon">Pteranodon</a></b></p>
<p><sub>the one flying mount · tame it with fish · fishing dives · snatches prey and drops it from a height · colonies · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#quetzalcoatlus"><img src="docs/images/quetzalcoatlus/card.png" alt="Quetzalcoatlus" width="100%"></a></p>
<p><b><a href="#quetzalcoatlus">Quetzalcoatlus</a></b></p>
<p><sub>the largest animal ever to fly, true scale · knocks elytra fliers and Pteranodon riders out of the sky · stalks the ground and swallows prey whole · the quad launch · rides the thermals · crest displays · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#dimorphodon"><img src="docs/images/dimorphodon/card.png" alt="Dimorphodon" width="100%"></a></p>
<p><b><a href="#dimorphodon">Dimorphodon</a></b></p>
<p><sub>the little toothed pterosaur · clings to trunks and cliffs · short frantic flights · snaps up insects and fish · the swarm mobs whatever threatens its nest · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#mosasaurus"><img src="docs/images/mosasaurus/card.png" alt="Mosasaurus" width="100%"></a></p>
<p><b><a href="#mosasaurus">Mosasaurus</a></b></p>
<p><sub>giant of the lagoon · never leaves the water · leaps out at prey · drags you under · capsizes boats · 4 colours</sub></p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><a href="#dunkleosteus"><img src="docs/images/dunkleosteus/card.png" alt="Dunkleosteus" width="100%"></a></p>
<p><b><a href="#dunkleosteus">Dunkleosteus</a></b></p>
<p><sub>armoured Devonian fish · bony blades cut through armour and shields · suction-fast jaws · lies in wait and lunges · soft rear · coughs up bones · 4 colours</sub></p>
</td>
<td align="center" valign="top" width="50%">
<p><a href="#dimetrodon"><img src="docs/images/dimetrodon/card.png" alt="Dimetrodon" width="100%"></a></p>
<p><b><a href="#dimetrodon">Dimetrodon</a></b></p>
<p><sub>the sail-backed synapsid - not a dinosaur · basks side-on to the morning sun, its sail flushing warm · sluggish when cold, fast and fierce when warm · sprawling, swinging walk · lies in wait at the water's edge and in the dark (the Dominion amber mine) · fangs that grip and teeth that slice · warns you off with a sail display · 4 colours</sub></p>
</td>
</tr>
</table>

More pictures of every animal (side, front, head and every skin) are in [`docs/`](docs/README.md). The full plan of 125 animals is in the [roadmap](docs/Dinosaurs-list.md).

## In motion

Rendered straight from the mod's own models, skins and animation code, one frame per game tick (`tools/branding/animate.py`).

<table>
<tr>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/indominus_rex/anim/roar.gif" alt="Indominus rex roaring" width="100%"></p>
<p><b>Indominus rex</b> · roar</p>
</td>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/tyrannosaurus_rex/anim/roar.gif" alt="Tyrannosaurus rex roaring" width="100%"></p>
<p><b>Tyrannosaurus rex</b> · roar</p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/scorpios_rex/anim/spine_strike.gif" alt="Scorpios rex striking with its venom spines" width="100%"></p>
<p><b>Scorpios rex</b> · spine strike</p>
</td>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/distortus_rex/anim/grab.gif" alt="Distortus rex grabbing" width="100%"></p>
<p><b>Distortus rex</b> · grab</p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/vastatosaurus_rex/anim/roar.gif" alt="Vastatosaurus rex roaring" width="100%"></p>
<p><b>Vastatosaurus rex</b> · roar</p>
</td>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/indoraptor/anim/roar.gif" alt="Indoraptor roaring" width="100%"></p>
<p><b>Indoraptor</b> · roar</p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/dilophosaurus/anim/frill_and_spit.gif" alt="Dilophosaurus fanning its frill and spitting" width="100%"></p>
<p><b>Dilophosaurus</b> · frill display and spit</p>
</td>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/indominus_rex/anim/run.gif" alt="Indominus rex running" width="100%"></p>
<p><b>Indominus rex</b> · run cycle (feet stay planted)</p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/oviraptor/anim/threat_display.gif" alt="Oviraptor fanning its arms in a threat display and pecking" width="100%"></p>
<p><b>Oviraptor</b> · threat display and peck</p>
</td>
<td valign="top" width="50%"></td>
</tr>
</table>

<details>
<summary><b>Run cycles</b></summary>

<table>
<tr>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/tyrannosaurus_rex/anim/run.gif" alt="Tyrannosaurus rex running" width="100%"></p>
<p>Tyrannosaurus rex</p>
</td>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/scorpios_rex/anim/run.gif" alt="Scorpios rex running" width="100%"></p>
<p>Scorpios rex</p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/distortus_rex/anim/run.gif" alt="Distortus rex running" width="100%"></p>
<p>Distortus rex</p>
</td>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/vastatosaurus_rex/anim/run.gif" alt="Vastatosaurus rex running" width="100%"></p>
<p>Vastatosaurus rex</p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/indoraptor/anim/run.gif" alt="Indoraptor running" width="100%"></p>
<p>Indoraptor</p>
</td>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/dilophosaurus/anim/run.gif" alt="Dilophosaurus running" width="100%"></p>
<p>Dilophosaurus</p>
</td>
</tr>
<tr>
<td align="center" valign="top" width="50%">
<p><img src="docs/images/oviraptor/anim/run.gif" alt="Oviraptor running" width="100%"></p>
<p>Oviraptor</p>
</td>
<td valign="top" width="50%"></td>
</tr>
</table>

</details>

## Install (players)

1. Install **NeoForge** for **Minecraft 1.21.1** (version 21.1.1 or newer).
2. Download `prehistoricreborn-<version>.jar` from the [latest release](https://github.com/navin-hariharan/prehistoric-reborn/releases/latest) (or from CurseForge / Modrinth).
3. Put it in your `mods` folder (on the client **and** the server) and start the game. Everything is in the **Prehistoric Reborn** creative tab.
4. Optional: [Jade](https://www.curseforge.com/minecraft/mc-mods/jade) and [JEI](https://www.curseforge.com/minecraft/mc-mods/jei) show the animals' details and the lab's recipes.

Found a bug or have an idea? Open an issue at https://github.com/navin-hariharan/prehistoric-reborn/issues/new/choose.

Settings are in `config/prehistoricreborn-common.toml`, with a section per animal (see [Configuration](#configuration)).

## Genetics lab

**No animal spawns in the world.** Every one of the 52 is grown in the lab from DNA (or placed with a spawn egg in
creative) and hatched from its egg; there is no world generation either. A modpack that wants wild animals can still
add them with an ordinary NeoForge `add_spawns` biome modifier in a datapack: the spawn rules (on the ground, under open
sky) are registered for every species.

The genetics lab: syringe Minecraft animals for their blood, then extract, sequence, combine and hybridize
the DNA into dinosaur DNA, grow an embryo, calcify it into an egg and incubate it (the temperature decides the sex).
Seven machines with the original lab machine models (newly textured and animated) and their own jungle-research-station menus, which
need no power. The formulas come in three tiers:

- **Stage 1** (26 species): Minecraft animals only - the Oviraptor is Chicken + Parrot, the Triceratops Chicken + Cow + Goat.
- **Stage 2** (18 species): adds the DNA of an animal you have hatched - the T. rex needs a Dilophosaurus, the
  Spinosaurus a Baryonyx, the sauropods a Brachiosaurus or a Diplodocus, the duck-bills a Parasaurolophus.
- **Hybrids** (8): the Indominus rex, Indoraptor, Scorpios rex, Distortus rex, Mutadon and Raphus rex, which mix a lab animal's
  DNA (the T. rex's, the Oviraptor's, the Indominus') with Minecraft animals', and the Spinoraptor and the Ankylodocus,
  which mix two lab animals' (Spinosaurus + Velociraptor, Ankylosaurus + Diplodocus).

Every animal has inherited genes (size, damage, health, speed and a genetic code); the species are male and female,
sex-changing (Dilophosaurus, Velociraptor, Indominus rex, Indoraptor) or asexual (Scorpios rex, Distortus rex). Every
hatchling is wild: nobody owns it until it is tamed. Every formula, the machines and the genes are in
[docs/GENETICS_LAB.md](docs/GENETICS_LAB.md).

<img src="docs/images/lab/machines.png" alt="The genetics lab machines" width="100%">

## Paleontologist's Handbook

Every player gets the **Paleontologist's Handbook** the first time they join a world (config `[handbook]`
`giveHandbookOnFirstJoin`); craft another from a Book, an Egg and a Bone. It is a 3D leather-bound book: right-click
it for a field guide: a clickable contents (grouped into the guide, small dinosaurs, hunters, lab hybrids, fliers,
plant-eaters, duck-bills, sauropods, the seas and the operator commands), then chapters on getting DNA, making a
dinosaur step by step, the formulas, taming, breeding and genes, staying alive, the food chain, and one chapter per
animal. Turn pages with the arrows, the mouse wheel or the arrow keys; click a page number (or press Backspace) to go
back to the contents. `tools/lab_art/handbook_preview.py` renders and checks every page offline. It sits in the
creative tab's Items section.

## Jade and JEI

Both are optional; the mod runs the same without them.

- **Jade:** looking at an animal shows its sex (and whether it can change sex), whether it is a baby and how long until
  it is grown, and its genes - and each species' own lines: its colours, who tamed it or what a wild pet likes to eat,
  its orders, the herd's lookout, a raptor's trainer, a Baryonyx's revenge, a Pteranodon's saddle and stamina, and
  so on (listed in each animal's section). A dinosaur egg shows how far it has cracked and about how long until it
  hatches; a lab machine what it is doing and the time left, and the Incubator each egg, male or female.
- **JEI:** every lab step has its own category (every formula in the Hybridizer's), each machine is its catalyst,
  clicking a machine's progress arrow opens them, and every item, egg and spawn egg has an information page (its
  formula and whether it can be tamed).

## Creative tab

Everything in the mod is in its own **Prehistoric Reborn** creative tab (next to Spawn Eggs). The tab has its own panel: a stone-and-wood frame with rivets, the **Prehistoric Reborn** title plaque, leaf-and-gear ornaments at the top corners and acorns at the bottom, and its own slot cells.

Items are grouped into **collapsible sections**. Each section starts on its own row with a full-width banner: an icon, the section's colour and name, a faded motif, the number of items it holds and an arrow. **Click a banner to collapse or expand that section** (the arrow turns sideways when it is collapsed). The scroll position is kept, and the sections stay as you left them until you restart the game.

| Section | Contents |
|:--|:--|
| Lab-Made Hybrids | Indominus rex, Scorpios rex, Distortus rex, Vastatosaurus rex, Indoraptor, Mutadon, Spinoraptor, Ankylodocus and Raphus rex spawn eggs |
| Natural · Carnivores | Tyrannosaurus rex, Dilophosaurus, Velociraptor, Baryonyx, Giganotosaurus, Spinosaurus, Carnotaurus, Allosaurus, Ceratosaurus, Herrerasaurus, Smilodon, Suchomimus, Compsognathus and Microraptor spawn eggs |
| Natural · Herbivores | Triceratops, Stegosaurus, Ankylosaurus, Parasaurolophus, Brachiosaurus, Diplodocus, Mamenchisaurus, Apatosaurus, Camarasaurus, Nigersaurus, Dreadnoughtus, Styracosaurus, Sinoceratops, Protoceratops, Pachycephalosaurus, Therizinosaurus, Corythosaurus, Edmontosaurus, Lambeosaurus, Hypsilophodon and Microceratus spawn eggs |
| Natural · Omnivores | Oviraptor and Gallimimus spawn eggs |
| Prehistoric Creatures | Pteranodon, Quetzalcoatlus, Dimorphodon, Mosasaurus, Dunkleosteus and Dimetrodon spawn eggs |
| Eggs | every animal's egg (some are clutches - the Oviraptor's in a twig nest - and the Smilodon's is an embryo pod) |
| Tools & Weapons | the Targeting Laser and the Raptor Clicker |
| Items | the Paleontologist's Handbook, the seven lab machines and the lab's items (syringes, test tubes, discs, DNA, petri dish, peat moss, Hatched Egg) |

The spawn eggs and eggs also stay in the vanilla Spawn Eggs and Natural Blocks tabs. To put something new in a section, add it to that section's list in `registry/ModCreativeTabs.java`.

The art is cut from the design image `tools/creative_tab_art/source/panel_design.png` by `tools/creative_tab_art/make_art.py`; `tools/creative_tab_art/mockup.py` renders a preview to `build/`.

## Configuration

Everything is in `config/prehistoricreborn-common.toml` (a common config: on a server, the server's file counts). It has
one section per animal (52 of them, named after the animal's id: `[indominus_rex]`, `[tyrannosaurus_rex]`,
`[velociraptor]`, ...), two shared sections and eight general ones:

- **Every animal's section** has `naturalBreeding` (well-fed adults pair up and breed on their own), `maxHealth`,
  `attackDamage` and `armor`. The hunters add `attackPlayers` and `attackVillagers`; the pets `taming`; and each animal
  has switches for its own abilities (the spit, the grab, the breach, the pet's companion ability...). Each animal's
  section is listed at the end of its part of this page.
- **`[hadrosaurs]`** (`alarmRadius`, `alarmMessages`, `trample`) is shared by the four duck-bills, **`[sauropods]`**
  (`rearing`, `sneeze`, `trample`) by the seven long-necks.
- **`[food_chain]`**: `enabled`, `huntVanillaAnimals`, `fightHostileMobs`, `vanillaMobsReact`, `villagersArePrey`,
  `fliersSnatchMonsters` (all default true) - see [Food chain & vanilla mobs](#food-chain--vanilla-mobs).
- **`[swimming]`**: `realSwimming` (default true), `diving` (default true) and water-speed multipliers
  `spinosaurusSpeed`, `fishEaterSpeed`, `hadrosaurSpeed`, `sauropodSpeed`, `otherSwimmerSpeed` (default 1) - see
  [Real swimmers](#real-swimmers).
- **`[aggression]`**: `carnivoresAttackPlayers` (default true), `smallCarnivorePackSize` (3),
  `smallCarnivoreHurtFraction` (0.5), `stealthForgetSeconds` (30) - see [Who attacks players](#who-attacks-players).
- **`[prey]`**: `fleeFromSounds`, `herdAlarm` (default true), `fleeDistanceMin` (12), `fleeDistanceMax` (24),
  `calmSeconds` (8), `alarmCallCooldownSeconds` (8) - see
  [Prey and sounds](#prey-and-sounds-run-stand-or-investigate).
- **`[hunting]`**: `packTactics`, `interception`, `cornering`, `smartPrey` (all default true), `searchSeconds` (45),
  `siegeSeconds` (60), `debugLog` (default false) - see [Hunting tactics](#hunting-tactics).
- **`[movement]`**: `smartPathfinding`, `leaping`, `crashThroughPlants` (default true), `pathSearchesPerTick` (6) and
  `pathSearchNodes` (1800) - see [Movement](#movement-paths-leaps-and-getting-unstuck).
- **`[handbook]`**: `giveHandbookOnFirstJoin` (default true).
- **`[logging]`**: `verboseLogging` (default false) and `debugToLatestLog` (default false) - see [Logging](#logging).

Health, damage and armour apply to animals already in the world the next time they load. Smashing blocks, trampling
crops and the like also need the `mobGriefing` game rule.

## Shared systems

### The shared brain

Every animal runs on the same base (`entity/IndominusRex`, first written for the Indominus rex; the plant-eaters, the pets and the swimmers extend it): **eyesight-only targeting** (an animal hunts only what it sees, so you can hide), **hearing** of sounds and vibrations, **touch**, the **hunting phases** (stalk, ambush, roar, chase, charge, search), **retreat to heal** and come back, territories and rivals, sleep, swimming, nests, eggs, babies that grow up, genes and sexes. Each is described once, for the Indominus: [hearing](#hearing-like-a-real-animal-no-visuals), [eyesight](#eyesight-it-only-hunts-what-it-sees-stealth-gameplay), [hunting](#hunting-movie-style), [fighting](#apex-predator-it-attacks-anything-it-sees-and-fights-to-win), [water](#water), [collision](#collision-no-attacks-through-walls), [territory](#territory-rivals-fight-to-the-death), [healing](#when-badly-hurt-shelter-and-food), [ambush](#ambush-it-pretends-to-give-up-like-the-film), [camouflage](#camouflage-cuttlefish-tree-frog-and-pit-viper-genes-as-in-the-film) and [behaviour](#behaviour). Each species then changes what it needs: who it hunts, its weapons, its senses, its habits.

**Predators and prey.** The lab-made hybrids (all but the plant-eating Ankylodocus) kill on sight; every other hunter hunts for food. A predator asks its quarry whether it is fair game (`isQuarryFor`): small dinosaurs and every baby are prey, big plant-eaters only when alone, weak or the hunter is starving, and plant-eaters are never a predator's rival. Once the hunter breaks cover its prey bolts, and the hunter runs it down.

### Movement: paths, leaps and getting unstuck

Every land animal moves with the movement layer in `entity/locomotion` (on the shared base; config `[movement]`):

- **Paths for the real body** (`GroundPlanner`, `DinoNavigation`): a big animal's footprint (its hitbox, in whole
  cells) is placed wherever it fits round each step, so it threads trees where its body really fits and never tries a
  gap it can't get through; trunks and walls hard against its flanks cost extra, so big animals prefer open ground. A
  theropod's path also leaves room for its head (which rides higher than its hitbox). Danger is walked round: fire,
  magma, cactus, powder snow, cobwebs (and berry bushes for small animals); never lava. Deep water costs what swimming
  costs that species.
- **Leaps, by size and build** (`GaitTable`): the agile animals - Velociraptor, Indoraptor, Smilodon, Gallimimus (gaps
  of 4), Compsognathus, Microraptor, Dilophosaurus, Herrerasaurus, Hypsilophodon, Oviraptor, Scorpios rex, Mutadon
  (3), Pachycephalosaurus and Microceratus (2) - leap holes, ravines, streams and lava channels (never INTO lava or the
  void) and hop up 2-block ledges like foxes (1.5 for the Gallimimus, Pachycephalosaurus and Microceratus), and drop
  down 4-6 blocks (the Microraptor glides down 10). The big theropods (T. rex, Indominus, Giganotosaurus, Spinosaurus,
  Allosaurus, Carnotaurus, Ceratosaurus, Baryonyx, Suchomimus, the Distortus and Vastatosaurus rexes, the
  Therizinosaurus) step up 1.5 blocks and stride over 1-block gaps; the duck-bills stride 1-block gaps; sauropods,
  ceratopsians, the Stegosaurus, Ankylosaurus and Dimetrodon never leave the ground and walk round. Every leap is
  solved in Minecraft's own air physics (`LeapMath`) so it lands on the cell it aimed for, checked block by block along
  its arc first; a hop onto a ledge springs up and only drives forward once its feet are above the edge. The animal
  turns to face the leap, crouches (the stalking crouch, feet planted), launches, tucks its legs in the air (arms
  thrown forward, tail out as a counterbalance; a cat's fore legs reach) and absorbs the landing (`LeapAnimator`).
- **Plants**: big animals moving with a purpose (chasing, fleeing, charging) crash straight through leaves, bushes,
  flowers, tall grass, ferns, crops and vines (block tag `#prehistoricreborn:dinosaur_crashable`), breaking and
  trampling them with particles and sound; ambling, they walk round if they reasonably can. Logs, walls and fences are
  always walked round. With `mobGriefing` (or `crashThroughPlants` / `breakLeaves`) off, plants are solid to them.
- **Running like an animal** (`IndominusMoveControl`, `SteerMath`): straight lines to the farthest point of the path its
  whole body can reach (no block-by-block zig-zag); it slows before a sharp corner just enough to make it at its turn
  rate, speeds up and slows down smoothly (a raptor is at a sprint in a few steps, a T. rex takes a second), eases in at
  the end, and turns by size (a raptor about 2.4 times as tight as the T. rex at the same gait).
- **Getting unstuck** (`StuckMonitor`): pushing against a trunk or wedged in a corner, it leaps clear (agile) or steps
  out to the open side, then backs up, then tries the other side - re-planning each time with the obstacle marked so
  the next path keeps its body and head off it - and only then gives up.
- **Moving targets**: a quarry that moved a little extends the path in a straight line; full re-plans are spread over
  ticks across all the animals (`pathSearchesPerTick`). Hunting goals that steer straight at close range get the gap
  leaps too.
- `smartPathfinding = false` brings back vanilla path-finding (leaps and smooth steering stay).
- For goals: `rex.locomotion()` - `canLeap()`, `canLeapTo(spot)`, `leapAt(spot, keepGoing)`, `pounce(target, spot)`,
  `isLeaping()`, `maxLeapDistance()`, `gait()`. The anim harness tests the planner on voxel worlds (NavTest), the
  steering and stuck recovery (SteerTest) and the leap pose on every leaping model (LeapHarness).

### Animation system

Animation runs on the client (`IndominusAnimState` and `IndominusRexModel#setupAnim`). Most of it is procedural; the six big attacks and displays are keyframed with the bundled Citadel `ModelAnimator` (see below). Every state blends in and out with per-state blend rates. Every value is interpolated with the partial tick, so motion is smooth at any frame rate.

#### Locomotion
- **Gaits:** walk, trot and run blend by real ground speed. The stride phase advances with the real distance travelled.
- **Cadence matched to speed:** the stride length is worked out from the leg's actual swing, so the planted foot really stays put on the ground at every speed. That gives about 1 step a second walking, 1.4 trotting, 1.8 running and 2.4 when charging. `tools/anim_harness` SlipTest checks this (planted foot drift stays within 5 % of ground speed).
- **Stance foot:** stays planted, with the hips lowered automatically as the leg swings.
- **Footsteps:** a heavy footfall sound plays on the exact tick each foot lands in the animation (see Sounds). It gets louder and deeper as the animal speeds up, and goes silent while stalking.
- **Backing up:** plays the gait in reverse.
- **Turning:** turning on the spot steps the legs, and the body leans into turns.
- **Reacting to the ground:**
  - each foot reads the terrain where it actually is in its stride, so it drops onto lower ground (Citadel leg solver, reach raised to 1.7 blocks)
  - the body pitches with slopes (nose down going downhill, up going uphill), while the legs stay vertical, the neck keeps the gaze level and the tail follows the ground a little
  - stepping up a block, the body rises onto it over a few ticks instead of popping up
  - on a hillside or a low wall it lifts its neck rather than getting its head stuck
- **Starting and stopping:** acceleration and deceleration drive follow-through springs on the neck and tail.
- **Swimming:** once the water is deeper than it can wade through (about hip-deep), it switches from walking to a swimming pose:
  - the hind legs paddle in long alternating strokes: they reach forward with the knee folded, then sweep back straight with the toes trailing
  - the tail sculls side to side in a travelling wave
  - the arms tuck to the chest and paddle lightly
  - the body rides level, rising a little on every stroke, and the neck lifts so the head stays above the surface
  - stroke rate rises with swimming speed
  - footsteps, leg IK and slope tilt switch off while swimming, and it blends smoothly back into walking as it climbs out

#### Secondary motion
All secondary motion is deliberately subtle and well damped. Springs settle after one soft overshoot instead of wobbling, so the body reads as heavy and stable.
- **Tail and neck lag:** both trail the body's rotation using a yaw history (each tail segment lags a little further). The tail tip swings out slightly on sharp turns.
- **Tail sway:** idle sway with counterbalance.
- **Head:** bobs in sync with the stride and counter-rotates to keep its gaze steady.
- **Breathing:** the ribcage and chest expand. It pants after running and breathes slowly when asleep.
- **Eyes:** blinking with occasional double blinks; the eyes widen when alert.
- **Nostrils:** flare with each breath, when sniffing and when alert.
- **Body:** idle weight shifts and foot shuffles.
- **Soft-body jiggle:** on footfalls, landings, stomps and heavy hits.

#### States and actions
- **Behaviour states:** idle, alert/listening, sleep, rest (sit/crouch), threat display, submission, feed, drink and nest.
- **33 one-shot actions:**
  - roar (body recoil and head throw-back), bite and snap, claw swipe, tail whip, stomp, headbutt, charge
  - flinch, stagger, recoil, startled jump, alert head-snap, calm settle
  - whole-body shake, sniff, scratch, groom, neck / leg / tail stretches, yawn, get up
  - chew, tear, swallow (throat bulge), lap
  - chirp, rumble, hiss, snarl (bares teeth)
  - nuzzle offspring, nudge eggs, look around, dream twitches
- **Death:** the legs buckle, it collapses onto its side, and the tail settles with a last flick.

#### Citadel-powered systems (bundled, no dependency)
- **Keyframed attacks:** roar, bite, claw swipe, tail whip, stomp and headbutt are authored as eased keyframes with `ModelAnimator`. They play on a synced animation channel (`IAnimatedEntity` / `AnimationHandler`), and the server deals damage on the exact animation tick where the blow lands. If another body animation interrupts the attack, no damage is dealt.
- **Leg IK:** `LegSolverBiped` probes the ground under each foot every tick, and `LegArticulator` lowers the hips, rolls the body and bends the leg standing on higher ground. The rex stands properly on steps, slopes and ledges.
- **Chain motion:** tail sway and the locomotion tail wave use Citadel's `chainSwing` / `chainWave`, and head tracking uses `faceTarget` spread across the three neck segments and the head.
- **Entity properties:** a synced property tag (`IEntityDataTagHolder`, saved as `IndominusData`) stores each animal's personality:
  - **Boldness:** timid animals startle at quieter sounds, give threat displays more often and have a jumpier crest.
  - **Curiosity:** curious animals investigate fainter sounds and tilt their heads more often.

  Each value is rolled once per animal and kept across saves. Set them with a command, for example `/summon prehistoricreborn:indominus_rex ~ ~ ~ {IndominusData:{Boldness:1.0f,Curiosity:0.2f}}`.

The other body plans have their own templates on the same engine: the quadruped, hadrosaur and swimmer rigs below.

### Small pets and companions

Six small dinosaurs can be pets: the **Oviraptor**, the **Compsognathus**, the **Microraptor**, the **Protoceratops**, the
**Hypsilophodon** and the **Microceratus** (they share one pet system, `entity/pet/`). The **Pteranodon** is the one [flying mount](#the-flying-mount), and a
**Velociraptor** can be partly tamed by raising it ([imprinting](#velociraptor)). Every small pet:

| | |
|---|---|
| Taming | **Hand-feed a wild one its food.** Each species has its own **feeding preferences**: favourite foods tame it best, others less often, some it eats but never takes as friendship (Jade shows what a wild one likes). Hearts when it works, smoke when it doesn't; a hatchling is twice as easy to win over; not while it is angry with you. |
| Orders | **Right-click** (with anything but its food): **sit** / stand up. **Sneak + right-click**: **wander** about here (it stays within 16 blocks) / follow you again. The order shows on your action bar. Name tags and leads work as on any animal. |
| Loyal | It **follows** you (and pops up beside you if it falls far behind), **defends you** (whatever hurts you, whatever you attack - never your other pets, never a creeper), **never hurts you** (your blows do nothing), **never sees you as a threat** (no warning, hiss, startle or running from you, your mount, your other pets, your team or what you throw; it greets you when you come back), and its foods **heal** it. Two of yours fed a favourite food **breed**; the chicks are yours too. You get its death message. |
| Its own use | Each has a **companion ability**: the Oviraptor brings you eggs; the Compsognathus fetches dropped items, keeps watch for monsters and hunts in a pack; the Microraptor rides on your shoulder, slows your fall to a glide and spots monsters hidden from you; the Protoceratops guards you (raptors back off from it), digs up finds in sand and gravel and digs out suspicious blocks for you; the Hypsilophodon is your running mate (Speed I while you sprint together), digs up roots for you and leads you home with a compass; the Microceratus forages berries and mushrooms for you, warns you of danger from far off and runs rings round your attackers. |
| Body language | An idle, curious one **cocks its head** at you or at something lying nearby, one side then the other, like a bird. |
| Jade | Who tamed it, its orders, what it carries - or, wild, what it likes to eat. |

### The flying mount

The **Pteranodon** is the one rideable animal: tame it, saddle it, and fly (see [Pteranodon](#pteranodon) for the controls). It is ridden through `entity/mount/`: `FlyingMount` (the interface a rideable flier implements),
`RiddenFlight` (controls, physics, stamina, the water rule, the stamina read-out) and `FlyingMountEvents` (no mid-air
dismount) - a later rideable flier plugs in the same way; see the doc comment of `FlyingMount`. (The Quetzalcoatlus is
no mount: it only reads `FlyingMount` to knock riders off their Pteranodons.)

### The snatch (flying hunters)

The **Pteranodon**, the **Quetzalcoatlus**, the **Mutadon** and the **Dimorphodon** share one snatch, `entity/flight/`:
they stoop on prey out in the open, grab it, carry it up, **drop it from a height** - and if the fall kills it, land
at the carcass and feed. Who takes what:

| | Players | Animals | Holds it in |
|---|---|---|---|
| Quetzalcoatlus | yes (one it is hunting) | sheep, pigs, goats, wolves, turtles, calves, cows, mooshrooms, llamas, small dinosaurs and hatchlings - the small stuff it still swallows whole on the ground | its beak |
| Pteranodon | yes (wild adults) | pigs, sheep, goats, wolves, turtles, armadillos, chickens, rabbits, frogs, cats, foxes, young animals, small dinosaurs and hatchlings | its feet - or its beak for the small ones |
| Mutadon | yes (one it is hunting) | sheep, pigs, goats, cows, wolves, chickens, rabbits, small dinosaurs and hatchlings | its feet |
| Dimorphodon | never | only what is smaller than itself: chicks, young rabbits, kittens, fox kits, silverfish, endermites, stranded tadpoles, Microraptors, Microceratus, the smallest hatchlings | its jaws - or its feet for the heavier ones |

**Only ever something smaller than itself.** Every flier compares the real, scaled hitboxes of both: the victim's body
volume (width x width x height) must be under 3/4 of the flier's own, and within what its wings lift (its `SnatchProfile`
capacity, scaled with its size). So the Dimorphodon (0.4 x 0.45, volume 0.07) can't take a chicken (0.11), a rabbit
(0.08), a frog, a cat, a fox (0.25) or a Compsognathus (0.06, too close to its own size) - only chicks, kits and the
tiniest; a baby flier carries nothing; no flier ever lifts a dinosaur its own size or bigger. What they may take by kind
is the `#prehistoricreborn:flier_snatchable` entity type tag (plus any young animal, this mod's small dinosaurs and
hatchlings, other mods' animals by size); `#prehistoricreborn:flier_unsnatchable` rules mobs out (golems, bosses,
ravagers, shulkers, creepers, endermen, horses, camels, anything that flies). The big three also snatch a **monster
they are fighting** - a zombie, a skeleton, a small slime, an illager - carry it up and drop it, never eating it
(`[food_chain]` `fliersSnatchMonsters`), and a villager they hunt (`villagersArePrey`). Never someone's pet, nothing
leashed, nothing in water or under a roof (it needs open sky). See [Food chain & vanilla mobs](#food-chain--vanilla-mobs).

| | |
|---|---|
| The stalk and the dive | Hungry (or hunting a player), it climbs into position above its quarry, circles, then **folds its wings and stoops**, leading it, its talons (or beak tip) aimed at its back: feet thrown forward, talons spread - or the neck lowered and the jaws open. A miss pulls up and comes round once more. |
| The grab | On contact the wings **flare forward and up to brake**, the body pitches up and the grip closes; a few hard wingbeats lift the prey off. The talons (or teeth) go in - never deep enough to kill a player. |
| Laden flight | The prey **hangs from the talons / the beak tip** (it rides the hunter, so it moves smoothly on every screen; an animal faces the way it flies, a player keeps their own view) and swings back with the speed. **The heavier it is, the slower it flies and climbs**, the harder and deeper it beats its wings (no gliding), the more breath it costs; it climbs in wide circles to the drop height, over dry ground (never over water). |
| The drop | For a **player**: a height that should cost about half your health, worked out from the real fall-damage rule (your safe fall distance and fall-damage multiplier) - and **it never kills you**: from the grab until you land, the fall (and the talons) can take you down to half a heart, no further, after armour, Feather Falling, Protection and Resistance have done their part (water, hay, slime and beds soften it as usual). For an **animal**: high enough to kill it. The grip springs open, a big upstroke, and it circles to watch the fall. |
| After the fall | A player: it flies off and **leaves you alone** for a few minutes. An animal that **died**: it comes down beside the carcass and **feeds** - grips, pulls and tears with a shake of the head, and every third mouthful swallows, head up, throat working - **eating the meat it dropped** (the wool, leather and feathers are left), then it is fed and healed. An animal that survived: it grabs it again for a higher drop, or lands and finishes it. |
| Struggling free | A player in its grip can **hit it** (each blow loosens the grip; a few hard ones and it lets go) or **press sneak again and again** (the dismount key: each press is a struggle - the action bar shows how close you are). It also lets go when it is hurt badly, comes down in the water, is knocked out of the sky (a Dimorphodon hit by an arrow) or runs out of breath - and you still never die of the fall. |
| Multiplayer | The grip is vanilla riding: no position packets of the mod's own, no desync. A victim who logs off, dies, teleports or changes dimension simply ends the snatch; logging back in in its grip, it carries on. Nothing is ever held inside a block: it climbs clear, or lets go onto free space. |
| Animations | Per species, layered by its poser over the shared rig (`SnatchAnimator` with the species' tuning; `PteranodonPoser`, `QuetzalcoatlusPoser`, `MutadonPoser`, `DimorphodonPoser`): the stoop (feet / beak reaching), the braking flare, laden flight (legs clutching the prey under the body or the neck hanging down holding it in the beak; heavier, deeper wingbeats and a heaving body; jolts when the prey struggles; a long tail swinging for balance), the release (grip open, upstroke, head down to watch), the landing at the kill and the feeding (dip and grip, pull and tear with a shake, the swallow). The Mutadon mantles its half-spread wings over its kill and pins it with a foot; the pterosaurs brace on their folded wings; the Quetzalcoatlus gulps with its beak raised like a stork. All in the anim harness (`SnatchSeq`). |
| Config | Per species: `[pteranodon]` `snatch`, `snatchPlayers`; `[quetzalcoatlus]` `snatch`, `snatchPlayers`; `[mutadon]` `snatch`, `snatchPlayers`; `[dimorphodon]` `snatch`. |

A new flier plugs in by implementing `SnatchingFlier` (its own flight: take off, land, steer to a fly target; its
`SnatchProfile` - what it lifts, the grip points measured on its model, dive and drop heights - and a synced phase
byte), registering `FlightSnatchGoal` and handing its riding hooks to `FlightSnatch`; see the doc comment of
`SnatchingFlier`. `SnatchEvents` (game bus) does the struggling and the never-fatal cap.

**Logs:** "goes to SNATCH …", "folds its wings and STOOPS on …", "SNATCHES … in its talons / beak", "DROPS … (lets it fall from N blocks / its prey struggled free / too badly hurt to hold on / …)", "'s prey … died in the fall - it comes down to feed", "FEEDS on its kill (N pieces of meat)", "fed on its kill (heals)", "… survives the fall with half a heart", "snatch over: …".

### Food chain & vanilla mobs

Every vanilla mob has its place in the food chain (`entity/ecology/`: `FoodChain`, `FoodChainRules`,
`VanillaMobReactions`). It is **data-driven**: entity type tags in `data/prehistoricreborn/tags/entity_type/` say what a
mob *is*, and size rules (the real, scaled hitboxes) say *which* predator takes it. A datapack or another mod adds its
own mobs to the tags; a mob in none of them falls back on its class and size (an `Animal` is prey by its size, an
`Enemy` that isn't neutral a foe - a heavy one a big foe).

| Tag | Vanilla mobs | What it means |
|---|---|---|
| `small_prey` | chicken, rabbit, frog, tadpole, axolotl, armadillo, cat, ocelot, fox, parrot, bat, silverfish, endermite | food for any hunter at least its size |
| `medium_prey` | pig, sheep, goat, wolf, turtle, strider | food for a hunter up to 1/4 smaller than it (a Velociraptor takes a sheep), not for the tiny ones |
| `large_prey` | cow, mooshroom, horse, donkey, mule, llama, trader llama, camel, panda, polar bear, sniffer, hoglin | food for a hunter a block wide or more, bigger than it (Herrerasaurus, Smilodon: cows; Carnotaurus and up: horses, camels...) |
| `fish_prey` / `marine_prey` | cod, salmon, tropical fish, pufferfish, squid, glow squid, tadpole / dolphin, turtle | food for the fishers at the water's edge; `marine_prey` for the marine reptiles |
| `inedible` | the undead, slimes, blazes, breezes, golems, ghasts, vexes, allays, illagers, witches, piglins, spiders, guardians, the warden, creepers, pufferfish | killed, never eaten (no feeding at the kill) |
| `hostile_foes` | zombies (all kinds), skeletons (all kinds), spiders, cave spiders, silverfish, endermites, pillagers, vindicators, evokers, illusioners, witches, vexes, slimes, magma cubes, blazes, breezes, phantoms, guardians, piglin brutes, ghasts | fought when they come close (~6 blocks + its width) or go for it, its family or its owner - if the monster is under 1.6x its size |
| `apex_foes` | iron golem, ravager, hoglin, zoglin | fought only by a predator clearly bigger (the foe under 70 % of its size; or 1.5x if the foe attacks it) |
| `neutral_mobs` | enderman, piglin, zombified piglin, bee, wolf, polar bear, llama, panda, dolphin, goat | only fought when they attack first (no staring contests with endermen) |
| `avoid` | creeper | never targeted (but by the lab hybrids); everyone runs from a fizzing one (7 blocks) or one right beside it (`DangerAvoidGoal`, added to every dinosaur above all its own goals, holding its legs and eyes so stroll / herd / hunt goals can't fight it) |
| `dangerous` | warden, wither, ender dragon, elder guardian, `#c:bosses` | wild animals never pick the fight and keep away (12 blocks + its size) |
| `never_target` | allay, snow golem, shulker, giant, armor stand | ignored by every natural animal |
| `dino_hunters` | wolf, fox, cat, ocelot, polar bear | wild ones hunt wild dinosaurs under half their size - Compsognathus, Microraptor, Microceratus, Dimorphodon, hatchlings (polar bears: also Oviraptor, Hypsilophodon, Protoceratops) |
| `flier_snatchable` / `flier_unsnatchable` | see [the snatch](#the-snatch-flying-hunters) | what the fliers may carry - always only smaller than themselves |

Players, villagers and wandering traders are handled in code (each hunter's `attackPlayers` / `attackVillagers`, plus
`villagersArePrey`).

**Who eats what** (adult, hungry; from `tools/foodchain_check`):

| Hunter | Vanilla prey its size allows |
|---|---|
| Compsognathus, Microraptor | silverfish, endermites, tadpoles, chicks (their own lists; packs of compys also go for weakened players) |
| Dimorphodon | fish at the surface, silverfish, endermites, tadpoles, frogs, rabbits, chicks (it pecks them on the ground) |
| Velociraptor, Dilophosaurus, Indoraptor | chickens, rabbits, frogs, foxes, cats, ocelots, armadillos, axolotls, pigs, sheep, goats, wolves, turtles, fish |
| Smilodon, Herrerasaurus, Dimetrodon | the above + cows and mooshrooms (Herrerasaurus, Dimetrodon: llamas, pandas; Herrerasaurus: polar bears, hoglins); Smilodon prides take more (its own rules) |
| Ceratosaurus, Carnotaurus, Allosaurus, Baryonyx, Suchomimus, Spinosaurus, T. rex, Giganotosaurus, V-Rex | everything up to horses, donkeys, mules, llamas, pandas, polar bears, sniffers, hoglins; from the Carnotaurus up, camels |
| Pteranodon | fish, and small animals on the ground (its own rule), and what it snatches (see above) |
| Quetzalcoatlus, Mutadon | on the ground like a big hunter (the Quetzalcoatlus up to horses, the Mutadon up to cows, llamas, pandas), and what they snatch |
| plant-eaters, Oviraptor | nothing (they eat plants / eggs) |

A young animal (calf, foal, piglet, cub) is small prey whatever its kind. Prey is still only taken when the hunter is
hungry or needs to heal, within its reach (nothing flying, nothing in deep water, nothing perched high), and the
predators' own rules come on top (the Allosaurus' group hunts, the Smilodon's pride, the Spinosaurus' fishing...).

**Monsters**: a natural predator (not hungry - it's a fight) takes on a monster that comes close or goes for it, its
young, its pack or its owner, if it's the right size: a Velociraptor fights zombies, skeletons, spiders and illagers; a
Compsognathus only silverfish, endermites and small slimes; only the big ones (Baryonyx, Allosaurus and up) go for an
iron golem that comes close, a Suchomimus, Spinosaurus, T. rex or Giganotosaurus for a ravager. Badly hurt (under 40 %)
it doesn't start fights. **Plant-eaters**: the big ones (ceratopsians, ankylosaurs, stegosaurs, sauropods, hadrosaurs)
stand their ground and fight monsters that come at the herd or a calf; the small ones and the calves run. **Pets**: a
tamed pet goes for a monster that goes for its owner, if it is big enough for it, and never for villagers, creepers or
bosses. A tamed / imprinted animal never attacks its owner's (or friend's) other pets and tamed animals, nor villagers.
The **lab hybrids** keep their rule: they attack everything they see (creepers and wardens included).

**The vanilla side** (`vanillaMobsReact`):

- **Prey runs**: cows, pigs, sheep, chickens, horses, rabbits, llamas, pandas, foxes, cats... (goal-driven mobs: an
  added `FleePredatorGoal`, an `AvoidEntityGoal`) keep away from a predator that could eat them - or any lab hybrid -
  sprinting when it is close; goats, camels, sniffers, armadillos, frogs and axolotls (brain-driven) are given a walk
  target away from it; fish flee a hunter in the water; wandering traders flee too. Not while ridden or leashed.
- **Villagers panic**: a wild meat-eater about their size or bigger within 10 blocks, in sight, is written into the
  villager brain's `NEAREST_HOSTILE` memory (exactly what its sensor writes for a zombie) by
  `VillagerFleePredatorBehavior`, a behaviour added to the villager's CORE activity at priority -10: the brain runs its
  sensors first, then its behaviours by priority, so every tick it restores the memory the vanilla hostiles sensor
  (which only knows vanilla monsters) just cleared, before the panic trigger and `VillagerCalmDown` look at it - a
  steady panic with no calm-down flicker, and they calm down once it's gone. Re-added if the villager's brain is
  rebuilt (profession change, growing up).
- **Hunters**: wild wolves, foxes, cats, ocelots and polar bears go for wild dinosaurs under half their size (above),
  never an owned or imprinted one, and tamed hunters never do; the grown-ups of a hatchling's kind nearby come to its
  defence (a pet pack mobs the hunter, a herd engages it, a predator parent goes for it). Tamed wolves already defend
  their owner against anything, dinosaurs included.
- **Iron golems** go for a wild meat-eater that is attacking a villager.

**Config** (`[food_chain]`): `enabled` (off: the old behaviour - vanilla animals as food by the old 60 % rule, monsters
only fought back, no vanilla reactions; the fliers' size rule stays), `huntVanillaAnimals`, `fightHostileMobs`,
`vanillaMobsReact`, `villagersArePrey`, `fliersSnatchMonsters`. A stalker that hasn't been seen scares nothing: vanilla
prey and the herds keep grazing until they see it (then they bolt).

#### Who attacks players

**Every wild meat-eater attacks players on sight**, within its sight (`[aggression]` `carnivoresAttackPlayers`, on by
default; each species' own `attackPlayers` still applies): the T. rex, Giganotosaurus, Spinosaurus, Baryonyx, Suchomimus,
Allosaurus, Carnotaurus, Ceratosaurus, Herrerasaurus, Dilophosaurus, Velociraptor, the Smilodon, the Dimetrodon (inside
its territory after a brief sail display - the warning, then the attack; outside it at once, warm enough to hunt), the
Pteranodon and the Quetzalcoatlus (on foot too, hungry or not), the Mosasaurus and the Dunkleosteus (in and at their
water), and the lab hybrids as always. **The small hunters** - Compsognathus, Microraptor, Dimorphodon - attack a player
only with `smallCarnivorePackSize` (3) or more of their kind about, or when the player is hurt to
`smallCarnivoreHurtFraction` (half) or less, or asleep; otherwise they skulk, peer and follow. The Oviraptor (an
omnivore egg-thief) never hunts you, but a player who keeps coming at its nest after its threat display is pecked.
**Never attacked:** creative / spectator players, anyone on Peaceful (vanilla's rule), a tamed / imprinted animal's
owner (a raptor's trainer, a Pteranodon's rider...), a Smilodon named Diego, a Pteranodon offered a fish, and anything
the plant-eaters don't feel threatened by. With `carnivoresAttackPlayers` off, the older rules: a fed Ceratosaurus
(`calmWhenFed`) or Quetzalcoatlus leaves you alone, the Dimetrodon only warns, a Microraptor never attacks, a Compsognathus
pack swarms only at 6 or when you are weak, a Dimorphodon only round its nest.

**Config** (`[aggression]`): `carnivoresAttackPlayers` (true), `smallCarnivorePackSize` (3), `smallCarnivoreHurtFraction`
(0.5), `stealthForgetSeconds` (30: how long a quarry that saw a hunter stays "aware" - chased, never stalked).
**Check:** `tools/anim_harness/run.sh` runs `StealthTest` (the view cone and its edges, occlusion, the awareness memory
and its timings, the small hunters' rule). **Check**: `tools/foodchain_check/run.sh` checks every
1.21.1 living entity type is classified, every tag id is real, no contradictions, and the size tables above.

**Logs:** "… keeps away from …" (debug, DangerAvoidGoal), "… sees … - runs" (debug, brain-driven animals and villagers), "dropped … - not something it eats" (fliers).

#### Prey and sounds: run, stand or investigate

Only the **hunters** walk over to a sound to see what made it (the Indominus' [hearing](#hearing-like-a-real-animal-no-visuals)).
Every other animal has its own **sound response** (`entity/sound/SoundResponse`, rules in `PreyFright`):

| Response | Who | What it does with a sound it can't place |
|---|---|---|
| **Run** (`PREY_FLEE`) | Hypsilophodon, Gallimimus, the duck-bills (Parasaurolophus, Corythosaurus, Edmontosaurus, Lambeosaurus), Protoceratops, Microceratus, and wild Oviraptors and Compsognathus | A **startle** and an **alarm call** (at most once per `alarmCallCooldownSeconds`, the herd taking turns), then it **runs straight away from where the sound came from** - not the way it was facing - bending round walls and drops but never back toward it, 12 to 24 blocks (further the closer and louder it was); up to 8 herd-mates within 16 blocks run too, a few ticks apart. Then it **stops, turns and watches** the spot until `calmSeconds` pass without another sound, and grazes again. Another frightening sound sends it off again; it never comes back to look. The Gallimimus flock **stampedes**, the Hypsilophodon **zig-zags**, the duck-bills **honk**, calves run to the adults. |
| **Stand** (`STAND_GROUND`) | Triceratops, Styracosaurus, Sinoceratops, Ankylosaurus, Stegosaurus, Therizinosaurus, Pachycephalosaurus and the sauropods | It **turns to face the sound**, head up, with an alert display (rate-limited like the call); the herd's **calves come in to the adults**, and against a creature the ring-forming species **ring up** round them. It does not walk toward it. A blast still sets the stampeding species off; the Pachycephalosaurus still goes for whoever rings a bell, blows a horn or plays a note block. |
| **Investigate** (`INVESTIGATE`) | Every hunter - the Microraptor and the Dimorphodon too (a blast or a lit fuse close by flushes the Dimorphodon into the air first) | Freeze, walk over, sniff and look round, as the Indominus does. |
| **Calm** (`CALM`) | A tamed pet within 16 blocks of its owner, or told to sit | A glance toward it - no startle, no flight, no going over. |

**What frightens prey:** a blast (within 64 blocks), a lit fuse, something being hurt, a hunter's roar or footfalls (heard
as if seen: the herd's alarm, then the flight from that hunter - a hunter stalking unseen is silent and goes unheard), and
close by: a player's footsteps (walking ~9 blocks, sprinting ~13; a player walking in plain sight is watched, not run from;
sneaking is silent), voices, blocks broken or placed, doors and other mechanisms (~14), bells (~20), an arrow or a
snowball landing. **Never** its own herd, its owner's side or imprinted friend, other animals' calls and steps, rain or
water - nor a player holding out its food. A heard hunter knows it was heard (it gives up stalking that quarry).

**Config** (`[prey]`): `fleeFromSounds` (true; off: prey only stands and faces it), `fleeDistanceMin` (12),
`fleeDistanceMax` (24), `calmSeconds` (8), `alarmCallCooldownSeconds` (8), `herdAlarm` (true).
**Check:** `tools/anim_harness/run.sh` runs `PreyFrightTest` (the policy table, what frightens, the flight distance, the
way out from a sound behind / beside / in front and round walls - 20000 random cases, never toward the sound - the
herd's staggered, bounded alarm, one flight per burst of noise, calls at most once per cooldown).
**Logs:** "is FRIGHTENED by a … at … - runs N blocks", "calms down after the noise at …" (debug).

### Hunting tactics

Every land hunter shares one hunt goal (`entity/ai/IndominusHuntGoal`); how it runs its quarry down is worked out by
pure-Java planners (`PursuitPlanner`, `PackTactics`, `EscapePlanner`, `SearchPlanner`) that the harness simulator
tests as they are. The stealth contract is unchanged: an unaware quarry is stalked, one that has seen it is chased.

- **Pursuit** (`interception`): it runs to where the quarry *will* be - the intercept point from the velocity it has
  *seen*, the lead fading out over the last few blocks - and re-plans its path only when that point has really
  moved (not every few ticks at a fixed rate). Over the last stretch of open ground it drops the path and steers
  straight in; just beyond its jaws, with the quarry pulling away, it **lunges** (`IndominusRex#tryPounce`). It brakes
  into a hairpin and, if it catches itself circling a dodging quarry, pivots and goes straight in. A quarry dodging
  round a **tree trunk** is met head-on from the other side. Out of sight it keeps on along the line the quarry took
  for a few seconds before falling back to the last spot.
- **Styles**: raptors, Dilophosaurus, Compsognathus, Allosaurus and the Indoraptor are persistence hunters (lead the
  quarry, tire slowly); the Carnotaurus sprints flat out on a straight line and tires fast; the Smilodon, Herrerasaurus
  and the spinosaurs rush and break off a chase they are losing; the big theropods turn slowly and lead the most.
- **Packs** (`packTactics`): hunters of one pack on the same quarry share a plan (`PackBlackboard`, 4 times a second):
  one **drives** it, two run wide to **flank** it - the first on the side a player is *not* looking - a fourth **waits
  ahead** on its escape line; a raptor watched by a player **feints** (charges and veers off) while the others close.
  Once the flankers are in place, or after 5 s, they all **close in** at once, each along its own spoke - no pile-ups.
- **Cornering** (`cornering`): next to a wall, a cliff or water, a hunter (or the pack's driver) comes from the open side
  and drives the quarry into the dead end.
- **Water**: a hunter that swims follows a quarry into deep water; one that doesn't runs along the bank to where the
  quarry (or a player's boat) is heading, and waits there.
- **Out of reach** (`siegeSeconds`): a quarry that has climbed a pillar, a tree or a roof close by is waited for - the
  hunter slinks off, crouched and silent, to a spot the quarry can't see and waits for it to come down (then stalks
  it if it has been forgotten, else charges). Then a frustrated roar and it leaves.
- **Shields**: a player blocking with a shield is flanked to the side it doesn't cover.
- **The search** (`searchSeconds`): after losing a quarry it checks the last spot, then further along the line the
  quarry was running, then the likely hiding places there (trunks, rocks, walls, leaves, overhangs, doorways), then a
  widening circle - sniffing and sweeping its head at each - and gives up with a frustrated roar.
- **Prey** (`smartPrey`): every flight (`IndominusRex#fleePoint`: the chase, sound fright, stampedes; vanilla prey
  animals too) runs where there is room to keep running (no pens, corners, cliff edges), somewhere it reaches before
  the hunters, toward its herd, into the water if it swims and they don't; small prey jink sideways with a hunter on
  their heels.

Jade shows what it is doing: "Hunting *X* (flanking left)", "(cutting it off)", "(going round the other way)",
"(waiting at the bank)", "(waiting for it to come down)", "Searching for *X*". `debugLog` writes every decision to
`logs/latest.log`, tagged `[hunting]`.

**Check:** `tools/anim_harness/run.sh` runs `HuntSimTest`: a block-grid world (open fields, forests, rocks, pens and
ponds) with Minecraft-like kinematics (the move control's turn rates, ground friction, A* paths) pits the new
tactics against the old hunt reproduced as it was. Typical numbers (40 runs each): a crossing quarry is caught in
6.0 s instead of 8.1; a player dodging round trees in 6.1 s (100%) instead of 7.6 s (97.5%), with circling
(orbits) down from 0.73 to 0.03 per chase; a pack of three on a smart animal in 15.8 s instead of 19.9 with
raptors stacked on each other 1.3% of the time instead of 11.2%; on a quarry as fast as they are, 75% caught instead
of 67.5%; a quarry gone to ground is found 90% of the time (mean 8.6 s) instead of 72% (18.9 s); and prey that
flees with the new planner survives twice as long among pens and walls (6.4 s instead of 3.2).

### Herbivore brain and quadruped rig

The herd plant-eaters (every herbivore but the three small pets, plus the omnivorous Gallimimus) share the herbivore brain, and every four-legged animal (the ceratopsians, the armoured dinosaurs, the sauropods, the Protoceratops, the Smilodon and the Dimetrodon) the quadruped rig; both were first made for the Triceratops:

- **`entity/herbivore/`** - `HerbivoreDinosaur` (extends the shared dinosaur base, so eyesight, hearing, touch, needs,
  nests, eggs, genes and the retreat-to-heal all carry over) with its goals: `HerbivoreGrazeGoal` (grass, ferns,
  flowers, crops, hay, leaves for browsers), `HerbivoreHerdGoal` (follow the herd leader), `HerbivoreFollowGoal` (calves
  follow their mother or the player they imprinted on), `HerbivoreFleeGoal` (calves and timid species run; calves to
  the adults), `HerbivoreDefendGoal` (fight back with the species' weapon: CHARGE, HEADBUTT or TAIL_SWING, and only
  chase the enemy off), `HerbivoreWarnGoal` (territorial warn-then-charge) and `HerbivoreSparGoal` (rival contests).
  A species overrides a few hooks: `defenceStyle`, `territorial`, `warnRadius`/`chargeRadius`, `grazeHeight` and
  `browseReach` (sauropods browse tree tops), `maxHerdSize`/`herdRadius`, `smallSpecies`/`fleesFromPredators`,
  `sparsWithRivals`, `onGrazed`. Predators decide what they may eat through `isQuarryFor` (calves always; a big adult
  only when it is alone or weak, or the hunter is starving and big enough).
- **The quadruped rig** - `tools/model_generator/quadruped_rig.py` (the part names and leg builders),
  `QuadrupedModel.java.tpl` (a lateral-sequence walk that becomes a diagonal trot, every foot on a two-bone IK stride
  path so the planted feet never slide, grazing, lying down, the charge, the gore, the tail swing, the bellow, the
  frill display, death) and `tools/anim_harness` `QuadHarness` (every gait, state and action plus a four-foot slide
  test; a new quadruped needs a two-line harness class).

### Feeding by height (every plant-eater)

Every plant-eater - the herd herbivores, the hadrosaurs, the sauropods, the two-legged browsers and the plant-eating
pets (Protoceratops, Microceratus, Hypsilophodon) - eats **what its mouth can really reach**, and the animation puts
the mouth **on the plant**:

- **What it eats, by height** (`entity/herbivore/PlantFood`): at the ground grass and ferns (tall grass is cropped down
  to short grass), flowers, ripe crops (cropped back to a seedling), berry bushes (picked), moss, hay bales, melons and
  pumpkins, the turf itself (now and then bitten down to dirt) and water plants (seagrass, kelp, lily pads); at mid
  height shrubs and bushes (a flowering azalea loses its flowers), cocoa pods and low leaves; up high the leaves of the
  trees (stripped - the block now and then eaten), bamboo and sugar cane (the top of the stem bitten off), vines and
  glow berries (picked). With `mobGriefing` off nothing changes: it still bites, chews, swallows and is fed.
- **Its feeding envelope** (`FeedingEnvelope`): where each species' mouth reaches - height by height, how far in
  front of it - **measured on its real model** by the anim harness (`FeedTest` asks the feeding animation to reach a
  grid of targets; `tools/anim_harness/make_envelopes.py` writes `FeedingEnvelopeData.java`); the sauropods use their
  body plan (`SauropodBody`: the neck at the ground, carried, stretched up, and rearing for those that rear). It scales
  with the animal (a hatchling's is a hatchling's).
- **Choosing** (`HerbivoreGrazeGoal`): only plants inside its envelope with an open side to bite from; a grazer
  (`grazeHeight` GROUND) prefers the ground, a browser the leaves, and a species' own fare comes first
  (`extraPlantAppeal`, or an `appeal` override like the Lambeosaurus' flowers). It walks to **the spot where its mouth
  reaches the plant at that height** (a Brachiosaurus well back from the tree, a Microceratus right by the fern), steers
  the last bit in, turns to face it and eats a **meal** (`FeedingCycle`, the same ticks on server and client): two
  bites, chewing in between, the swallow - then the plant is eaten, hunger reset, a little healing.
- **The animation** (`client/model/FeedingAnimator`, synced through `FeedTarget`): inverse kinematics on the model's
  real joints bring the mouth to the bite point - the neck bends (at its base or toward the head as the distance
  needs) and turns, a biped bows at the hips or straightens up, the head takes the angle a real animal feeds at
  (nose down in the grass, level into a bush, tipped up into the branches). A hadrosaur **rises onto its hind legs**
  for high leaves, a sauropod lowers its neck to the ground or stretches it up and **rears** for the tree tops. Then the
  meal: the head hovers, the jaws open, it darts in and **bites**; the **tug** - grass torn upward with a twist, leaves
  **stripped by dragging the head sideways** along the branch, a cane pulled down, a water plant lifted out; the head
  lifts part way to **chew** (the lower jaw grinding side to side - a sauropod or the toothless Gallimimus and
  Therizinosaurus gulp instead, the mouthful travelling down a sauropod's neck) and glances round for danger; down
  again for the second bite; the swallow. The **Therizinosaurus reaches up with its long arms** and drags the branch
  to its beak. Bits of the plant fly at each bite, with the plant's own sound. Drinking stays separate.
- **Plugging in**: the quadruped and hadrosaur templates apply the layer by themselves (the mouth point, `MOUTH`, comes
  from the model's jaw - `emit_java.py`); the two-legged herbivores' renderers apply it through `BipedFeedPoser` (a
  `Spec` per species); a feeding goal calls `feedTarget().set(...)` / `setPlant(pos)` when the meal starts, `clear()`
  when it ends, and plays its bites on `FeedingCycle.eventAt(tick)`. The species' own feeding is kept: the
  Mamenchisaurus' long reach (the shared layer takes over within its body plan's reach), the Nigersaurus' mowing, the
  Diplodocus' neck sweep and branch raking, the Camarasaurus' tough diet, the Brachiosaurus rearing, the
  Therizinosaurus' branch pulling.

### Hadrosaur brain and rig

The duck-bills (Parasaurolophus, Corythosaurus, Edmontosaurus and Lambeosaurus) share:

- **`entity/herbivore/HadrosaurDinosaur`** (extends `HerbivoreDinosaur`): the alarm call (`soundAlarm`: rears up and
  calls, every `HerbivoreDinosaur` within `alarmRadius()` flees or faces the danger, animals scatter, players are told
  the direction), the stampede (`HadrosaurStampedeGoal`: the herd runs together, stamina, trampling), fighting back
  only against small attackers (`standsAgainst`: tail swing behind, kick to the side, rearing STOMP in front),
  contact calls answered by the leader, mixed herds (`joinsMixedHerds`, through `getHerdLeader`; `mixedHerdWeight`:
  another duck-bill's herd is joined first), browsing high, and
  `isQuarryFor` as the staple prey of the big hunters. A species supplies its stats, variants and sounds -
  `alarmSound()`, `callSound()`, and in `soundFor(ROAR)` the alarm while `isSoundingAlarm()` - see `Parasaurolophus`.
- **The hadrosaur rig** - `tools/model_generator/hadrosaur_rig.py` (the quadruped rig's part names and leg builders
  plus `duck_bill` and `crest_chain`: crest1..N, any shape or none) and `HadrosaurModel.java.tpl` (QuadrupedModel's
  layers plus the **upright layer**: it rises onto its hind legs with the run, the crest call, browsing high and the
  rearing strike - the trunk tilts up by the geometry's `BIPED_PITCH`, the fore legs stop stepping and fold, the
  tail is held level; the crest call; the kick; the **crest display** - FRILL_DISPLAY: half up, the head turned
  side-on and nodding; a hatchling's crest is a small bump; each leg pair's stride is turned into its rest-frame
  pitch, `toFrame`, as in QuadrupedModel, so the fore feet stay planted too). `tools/anim_harness`
  `HadrosaurHarness` adds the two-legged run, the call, browsing and the strike to the quadruped sequences (hind feet
  slide-tested at every gait, fore feet at the walk and trot); a new hadrosaur needs a two-line harness class
  (see `ParaHarness`, `CoryHarness`, `LambeoHarness`).
- **`entity/herbivore/HadrosaurSentinel`** (the Lambeosaurus first): a duck-bill that implements it (`sentinelStand`,
  client-smoothed from synced data) is raised by the hadrosaur rig's upright layer to stand SENTINEL - up on its hind
  legs, drawn up taller than a run, the neck raised and the head held level; `HadrosaurHarness` drives it with a
  stand-in (the `sentinel` poses).
- **`entity/herbivore/HerbivoreMigrationGoal`** (any herd plant-eater; the Edmontosaurus first): every few days the
  herd's leader takes the herd a long way across country a leg at a time, waiting for stragglers, then back the other
  way the next time - implement its `Migrant` interface (destination, heading, interval, distance, cooldown; save
  them with the animal) and add the goal.
- **`entity/herbivore/HerbivoreWaterRefugeGoal`** (any semi-aquatic plant-eater; the Corythosaurus first): running
  from a land predator with deep water near, it takes to the water and swims out, keeping the water between them -
  never from a hunter that swims well (`swimsWell`: a high `WATER_MOVEMENT_EFFICIENCY`, or a marine animal).

### Sauropod body and animation layer

The long-necked giants (Apatosaurus, Diplodocus, Camarasaurus, Mamenchisaurus, Dreadnoughtus, Nigersaurus and the
lab hybrid Ankylodocus) reuse what was made with the Brachiosaurus:

- **`entity/sauropod/`** - `SauropodDinosaur` (extends `HerbivoreDinosaur`): a species gives its **body plan**
  (`SauropodBody`: neck base, head in its normal carriage / at the ground / stretched up, hip joint, tail, hitbox sizes,
  how far it rears - in blocks, measured from the model), its sounds (`callSound`, `sneezeSound`, `thudSound`) and its
  stats. It gets: extra `SauropodPart` hitboxes along the neck and tail, placed every tick along the neck curve for the
  current pose; **high browsing** with the neck's reach synced to the model, and **rearing** (`beginRear`: BROWSE /
  CALL / STRIKE) with the **thud**; the rear-up stomp as its close defence and the tail swing; trampling and canopy
  clearing; hand-feeding and the **sneeze**; the **herd song** and the goat-horn answer; *left behind*; a culling box
  for the whole animal; `SauropodNavigation` (bigger node budget, no doors, direct steering when no full path exists);
  calves as prey, adults only for the giant hybrids. `SauropodPose` is what the model reads.
- **The sauropod animation layer** - `client/model/SauropodAnimator`, applied by every QuadrupedModel when the entity
  is a `SauropodPose` (no template work for a new sauropod): the long neck's reach shared out along the chain (to the
  ground, up to the tree tops, lowered lying down, falling in death), rearing up about the hips with the hind feet
  planted, the fore legs folded and the tail as a prop, the sneeze and the call. `tools/anim_harness`
  `SauropodHarness` drives it (reach, rearing, sneeze, call, plus every quadruped test) and checks the head reaches the
  ground and the hind feet stay down; a new sauropod needs a two-line harness class (see `BrachioHarness`). The
  quadruped template lays each stride along the ground even when the trunk is pitched (a sauropod's high shoulders),
  so the feet stay planted.

### Swimmers

The Mosasaurus and the Dunkleosteus share `entity/marine/MarineAnimal` (3-D swimming
and its move control, staying in deep enough water, breathing air or water, stranding and drying out, a 3-D bite from
the real mouth position, seizing and dragging prey under, the breach, blood scent, live birth or eggs on the bottom,
food thrown into the water), its goals in `entity/marine/ai/` (hunt, swim about, breathe, rest, feed, stranded),
`block/AquaticEggBlock` (a waterloggable egg) and the swimmer rig: `tools/model_generator/MarineModel.java.tpl` (the
animation, per-species `SwimStyle`) with `geometry_mosasaurus.py` documenting the parts a swimmer's geometry provides.
The renderer pitches the model by the entity's x rotation (`MosasaurusRenderer#scale`); `MarineLookControl` turns only
the head (vanilla's look control resets the x rotation every tick) and the body yaw always follows the yaw. The model is
driven by `entity/marine/SwimAnim` (client: 3-D speed, beat frequency, glide, bank, C-bend, pitch rate, the blow) and
the synced hunting phase `MarinePhase` (stalk, dive, charge, drag, lunge, slide, ram, breathe).

### Real swimmers

The land animals that swim in life (or in the films) swim properly (`entity/swim`); the others keep the plain
keep-afloat (vanilla's float: slow in the water, out as soon as they can).

| Animal | How it swims | Water speed (vs. land) | Why |
|---|---|---|---|
| Spinosaurus | tail-propelled undulation, legs trailing; cruises submerged and dives after prey | 115 % | semi-aquatic, finned tail (Ibrahim et al. 2020); *JP III* |
| Baryonyx, Suchomimus | alternating hind-leg strokes, tail sculling; dive after prey | 90 % | fish-eating spinosaurids (fish in the Baryonyx' gut); *Camp Cretaceous* |
| Spinoraptor | the same | 95 % | the Spinosaurus in it: a deep finned tail; a piscivore in *Jurassic World Evolution* |
| Ceratosaurus | the same | 85 % | the deep, flat-sided tail (Bakker's semi-aquatic Ceratosaurus) |
| Tyrannosaurus rex | the same | 60 % | large-theropod swim tracks; Crichton's T. rex swims after the raft |
| Parasaurolophus, Corythosaurus, Edmontosaurus, Lambeosaurus | tail sculling, all four limbs paddling, neck high | 75 % | strong tails, river herds (*JP III*'s river) |
| the seven sauropods | floating high, fore-limb punting, neck up like a snorkel | 50 % | buoyant (air-filled bones), "manus-only" swim tracks |
| Dimetrodon | limbs folded back, body and tail sweeping like a crocodile | 75 % | a synapsid of swamps and deltas that ate fish |
| Smilodon | a big cat's dog-paddle, head high | 55 % | big cats swim well |

A real swimmer is brought to its own speed in the water (`SwimController#beforeTravel` adds just the thrust vanilla's
water physics lack, so a stroll, a chase or a herd crossing a river all swim in proportion to the animal), floats
smoothly at its own depth with the back awash and the head out (the float goal stands down; the hitbox floats just
high enough to keep its eyes - which breathe - out, and the model sinks the rest of the way), paths across rivers and
lakes instead of round them, hauls itself up a bank it swims into (up to ~1.6 blocks above the water), chases and bites
in the water, and only heads for the bank when it has had nothing to do in the water for a while (or is short of
breath). The Spinosaurus goes under now and then and every fish-eater dives after prey under the water; they surface
with a third of their breath left. The plant-eaters no longer flee into the water from a hunter that outswims them.

The animation is one shared layer per body plan, `client/model/SwimAnimator` (`Biped`, `Quad`, `Hadro`, used by the
three model templates): wading (head up, tail lifted clear), treading water, strokes that lengthen and quicken with
speed, banking into turns, the dive and surfacing pitch, the Spinosaurus' burst-and-glide under water and hauling out
up a bank - every input a smoothed weight, so it blends in and out without a pop. A splash and a paddling sound go with
each stroke at the surface, bubbles below. `tools/anim_harness` `SwimHarness` drives every body plan through the whole
sequence and fails on a pop; `tools/docs_images/render_swim.py <animal>` draws the swimming poses at the water line
(into `build/docs_images/<animal>/swim/`, to check by eye; not committed) and prints how high the back and the nostrils ride - what each species' `SwimProfile` waterline was chosen from.

### River fishing

Three hunters fish in rivers and lakes with one shared component (`entity/RiverFishing` + `ai/RiverFishingGoal`), each in its own style: the **Baryonyx** wades in and gaffs fish out with its thumb claw, the **Suchomimus** stands over the water like a heron and snaps them out sideways, the **Spinoraptor** holds still over the water and snaps them up in its crocodile snout, and the **Dimetrodon** catches them in the shallows. The Spinosaurus, Ceratosaurus, Pteranodon, Dimorphodon, Microraptor and the swimmers catch fish their own way.

### Logging

Everything the animals do is logged under the logger name **`PrehistoricReborn`**, so you can search the logs for it.

- **`logs/latest.log` (INFO), the important events:**
  - mod loading and config values (also on reload)
  - spawns (cause and biome), deaths (cause and killer), kills
  - spotting a target and changes of target, and feeling one ("FEELS Player ... (touching it / hit at point blank)")
  - hunts starting and ending, with the reason
  - searches
  - ambushes: set up (exits, hiding spot, distance, wait time), in position, camouflage on and off, "is SEEN by ... slowly reveals itself", strikes ("revealed itself - roars and charges" / "stalks" / "bursts out"), giving up
  - "hurt by ... while hunting ... - turns on the attacker"
  - retreats, reaching shelter (or lying low without cover), moving on when attacked there, being cornered, recovering, "healed - goes back after ... to finish the fight"
  - an ambush spot it can't reach and the new one it picks
  - getting out of deep water ("swimming for the bank ...")
  - courtship and bonded pairs
  - feeding on kills, eggs laid, cracking and hatching
- **`logs/debug.log` (DEBUG), the full AI trace:**
  - every sound heard (kind, volume, who made it, distance, intensity) and the reaction: investigate, glance, or hunting blind toward it
  - glimpses and the detection meter for each creature it sees
  - every state change and action
  - attacks, each hit frame and whether it landed, with damage
  - hunt phases (stalk, ambush, roar, threat, chase, charge, skid), giving up, holing up
  - the search route, shelter choice and ambush reasoning ("no ambush: not inside an enclosure", "waits to camouflage: player is looking its way", "ambush spot ... rejected: no path there")
  - "head wedged against a wall - backs up to turn"
  - every goal starting (sleep, rest, eat, drink, social, nest, idle actions)
  - explosions and their hearing radius
- **Each line names the animal,** for example `Indominus#412[jungle adult clan:3f9a hp 118/150 ALERT] @ 104.5,71.0,-33.2 minecraft:overworld`. Other creatures appear as `Player 'Steve'#7 hp 20.0 @ ...` or `minecraft:cow#55 ...`.
- **Throttling:** very frequent messages (footsteps, the detection meter, chewing) are limited per animal, so the trace stays readable.
- **Config (`[logging]`):**
  - `verboseLogging` (default false): turns the debug.log trace on. It is off by default because it writes all the time while animals are about; switch it on to report a bug.
  - `debugToLatestLog` (default false): also writes the trace into latest.log. Use this if your launcher doesn't keep debug.log. It is very chatty.
- **Cost when off:** with the trace off, no message text is built at all: the names, positions and numbers in a line are only formatted for a line that is actually written.

## Lab-made hybrids

The film monsters, made in the lab from other animals' DNA (the V-Rex of Skull Island too, bred back from the T. rex): they **attack everything they see**, hungry or not - players and villagers (configurable), animals, monsters and every other animal in the mod - sparing only their own pack and young.

### Indominus rex

The genetically engineered hybrid of *Jurassic World* (2015) and the animal the whole mod is built around: every other animal's senses, brain and animation system started as the Indominus'. The film's killer: it hunts by sight, hears every footstep, hides under chromatophore camouflage and pretends to give up the chase to ambush you. Lab formula: **T. rex + Oviraptor + Squid + Frog**.

| | |
|---|---|
| Size | about 6.5 blocks tall to the spike tips and about 16 blocks long. **Multipart hitboxes:** body 2.6 × 5.0, plus head, neck and three tail sections (see Collision) |
| Stats | 150 HP, 14 bite damage, 6 armour (+2 toughness), 80 % knockback resistance. Strong but not a boss; all configurable |
| Model | 477 parts / 1,317 cubes, every body block bevelled (see below) |
| Textures | 2048 × 1536 HD (4× density), with a separate emissive eye map |

Model details:
- **Spikes:** 260 banded dorsal spikes, plus eye-ring spikes, brow horns and a raisable head crest.
- **Head and jaw:** 48 tapered teeth, a tongue, eyelids and flaring nostrils.
- **Neck, tail and limbs:** a 3-part neck and a 10-part tail; 4-finger hands with long black talons that hook back toward the palm; 3 clawed toes plus a dew-claw on each foot.

#### Colour variants
There are 8 colours from the sheet and **one spawn egg**. The colour fits the biome where the Indominus hatches or is placed with the spawn egg (a lab egg takes the biome it hatches in). A bred egg inherits its parents' colour instead.

| Biome | Colours |
|---|---|
| Snowy biomes | Snow 85 %, Classic White 15 % |
| Desert / badlands | Desert 85 %, Classic White 15 % |
| Dark forest | Black Edition 50 %, Raven 50 % |
| Jungle | Jungle 60 %, Jurassic Camo 25 %, Classic White 15 % |
| Forest / taiga | Jurassic Camo 55 %, Classic White 30 %, Raven 15 % |
| Anywhere else | Classic White 60 %, Jurassic Camo 25 %, Black Edition 15 % |
| Everywhere | 3 % chance of an Albino instead |

The biome groups are datapack tags in `data/prehistoricreborn/tags/worldgen/biome/indominus_variant/`. Ids: 0 Classic White, 1 Albino, 2 Black Edition, 3 Jurassic Camo, 4 Snow, 5 Desert, 6 Jungle, 7 Raven. To force one: `/summon prehistoricreborn:indominus_rex ~ ~ ~ {Variant:7}`.

#### Sounds
- **Footsteps** (`entity.indominus_rex.step`, 4 variants made from the stomp recordings supplied for the mod, each a whole footfall with its natural decay):
  - **Timing:** each client plays one on the exact tick a foot lands in the animation, so the sound always matches the legs. It comes from the side of the foot that landed.
  - **Volume and pitch:** quieter and higher at a walk, louder and deeper running, and loudest charging. Audible up to about 60 blocks walking and over 100 when charging.
  - **Silent** while stalking or slinking to an ambush. Hatchlings get a light, high-pitched version.
  - The vanilla distance-based step sound is switched off. The STEP game event still fires, so hearing and sculk sensors still work.
- **Stomp attack:** the same footfall, loud and deep, with a ravager-stomp crunch under it.
- **Heartbeat** (`entity.indominus_rex.heartbeat`, a seamless 5-beat loop from the heartbeat recording supplied for the mod):
  - **When it plays:** a slow, heavy heartbeat comes from its chest only while it is **asleep**, or while it **lies down to heal** (wounded and resting, its health coming back). An animal standing about, taking an ordinary rest at full health, or slowly healing as it goes about its day is silent.
  - **Speed:** slowest asleep, a little quicker while healing, and faster after a hard run.
  - **Range and sound:** fades in and out, follows the animal, and is heard within about 16 to 28 blocks.
- **Death** (`entity.indominus_rex.death`): the death sound supplied for the mod (mono, levelled so it doesn't clip), audible from about 80 blocks.
- **Calls:** growls, roars, hisses and snarls come from the Indominus sound set; one roar, an idle growl, a breath and the hurt cry are complete Indominus recordings from the sound library. Every sound is levelled so it no longer clips.

#### Hearing (like a real animal, no visuals)
It hears in two ways, and neither produces particles or other visuals:
- **Sounds:** `IndominusSoundBus` listens to the sounds the server plays, plus every explosion.
- **What it listens to:**
  - **Players:** footsteps (never when sneaking), voices, eating, attacking, breaking and placing blocks, and anything they throw or shoot landing.
  - **Other Prehistoric Reborn dinosaurs.**
  - **Doors and redstone:** doors, trapdoors, gates, levers, buttons, pressure plates, pistons, dispensers, chests, bells and note blocks, whoever or whatever works them.
  - **Explosions from up to 250 blocks away:** TNT, creepers, beds, and other mods' bombs (`explosionHearingRange`). Both the Indominus and the T. rex **charge** to the blast: a snarl, then full speed, smashing through weak blocks, slowing for the last 12 blocks to sniff and look around. **Small sounds on the way can't distract it** (a cow mooing, a door, footsteps); only an equally big noise sends it elsewhere. An Indominus lying in ambush abandons it, and one that has lost its quarry goes to the blast. One that is fighting something it can see keeps fighting. The log line is "heard a BLAST at ... - CHARGES toward it".
  - **Lit fuses from 32 blocks:** a hissing creeper or primed TNT (or similar).
  - **Prey animal calls, only when it is hungry or hurt** (not flying animals like bees and parrots).
- **Villagers count as people:** it hears their voices and footsteps like a player's.
- **Ignored:** every other vanilla or modded mob's sounds (zombies, skeletons, and so on), and ambient or weather sounds.
- **Range:** a normal-volume sound carries `hearingRange` blocks (24 by default). Louder sounds carry further and quieter ones less far.
- **Vibrations:** `IndominusHearing` is a plain `GameEventListener` (not the Warden's particle-spawning `VibrationSystem`). It picks up noises that make no sound in vanilla, such as footsteps or a snowball or egg thudding into the ground, within about 16 blocks (a vanilla limit). Sneaking players' movement is ignored, as with sculk.

A noise that arrives both ways only counts once.

**It investigates every sound, every time** (the hunters do; prey and the plant-eaters never walk over to a sound - they
run from it or face it: [Prey and sounds](#prey-and-sounds-run-stand-or-investigate)):
1. **Freeze:** it stops and snaps its head toward the noise. If the noise came from behind, its body swings round.
2. **Walk over:** it goes to the spot, briskly if it is searching for lost prey. If there is no path, it heads straight for it as far as it can get.
3. **Sniff, then look around:** its head really sweeps left and right, so its eyes scan the area. If you are hiding nearby and in view, it can spot you.
4. **New sound:** a new sound at any point sends it to the new spot instead.

Other reactions:
- **Loud or alarming sounds** (explosions, fuses, something being hurt): it may give a startled jump, then hiss or snarl. Repeats from the same spot stop startling it, but it still goes to look.
- **Another Indominus:** it only glances over.
- **While asleep:** only the faintest noises let it sleep on.
- **Quieter sounds carry less far:** a button or pressure plate carries about 13 blocks, a door 24, an explosion 96.

#### Eyesight: it only hunts what it SEES (stealth gameplay)
- **Spotting:** the **only** way it picks a target is by seeing it with its eyes. That means being inside its view cone (about 130° wide, centred on where its head points), with a clear line of sight from its head. Blocks and leaves hide you.
- **Sight range:** 72 blocks in daylight, much less in the dark. Sneaking (about 0.5×) and invisibility shrink it further. While hunting it watches its quarry from up to 96 blocks, and it can plan paths up to 64 blocks.
- **Being close or being heard** never makes it a target. Neither does hitting it from range: it whirls round toward where the hit came from and looks, and only hunts you if it then actually sees you.
- **Touch is the one exception.** It **feels** you if you are touching it (under its belly, between its legs, against its flank or under its tail) or if you hit it from point blank (within about 8 blocks of its body or head: a sword, or arrows from right beside or under it). It then knows exactly where you are: it startles, whirls round and goes for you. It stomps whatever is under it and tail-whips whatever is behind it. Hiding under it no longer makes you safe.
- **Detection meter:** being in view fills a hidden meter. It fills faster when you're close, moving or sprinting, and slower when you're far, still or sneaking.
  - Half-full: it turns its head, goes alert and walks over to check. You can still slip away.
  - Full: the hunt starts.
  - Right in front of its face: you're spotted instantly.
  - Near its nest: three times as vigilant.
  - Out of view: the meter drains.
- **Stealth tips (A Quiet Place style):**
  - **Sneak.** Your footsteps, and even throwing or shooting while crouched, make no sound.
  - **Stay behind its head.** You can walk right up behind it, but don't touch it or walk under its tail.
  - **Distract it.** Throw a snowball, egg or arrow somewhere else. It hears the impact (not you), turns its back and walks over to sniff, and you slip past.
  - **Avoid noise.** Doors, levers, buttons, pressure plates, chests and bells near it will draw it to you.

#### Hunting (movie-style)
**Who hunts what:** the lab-made killers (Indominus rex, Indoraptor, Scorpios rex, Distortus rex, Mutadon, V-Rex) attack **everything they see**, hungry or not - players and villagers (configurable), animals, monsters and every other dinosaur, sparing only their own pack and young. Every other hunter (the carnivores, the Dimetrodon, the pterosaurs and the swimmers) is a natural predator: it hunts animals and smaller dinosaurs whenever it wants food, and fights back when attacked - and **every wild meat-eater attacks players on sight** (see [Who attacks players](#who-attacks-players)). The plant-eaters and the pets never start a hunt. Prey that has **seen** the hunter runs: animals bolt, small dinosaurs and babies flee, and the hunter runs them down; prey that hasn't keeps grazing.

**Stealth: it sneaks only when you haven't seen it.** For each quarry the hunter remembers when that quarry last **saw** it (`entity/ai/StealthRules`, checked every 4 ticks while it hunts). A player sees it when any of its head, body or back is inside their field of view (about 60 degrees around where they look), within a range that grows with the animal's size (16 blocks plus 16 per block of its height, at most 112) and shrinks in the dark (night vision helps), with a clear line from their eyes; a fully camouflaged Indominus / Carnotaurus is made out only looked at straight on from under 40 blocks, an invisible one not at all, and blindness or sleep sees nothing. A mob sees it the same way with its own eyes (prey animals almost all round, villagers about 60 degrees). Being attacked by it, hitting it, being charged at, hearing it roar or run up close, or having it right beside you count too. **Aware** = seen within the last `stealthForgetSeconds` (30 s): it never sneaks, it runs you down at full speed. **Unaware** (never seen, or not for 30 s): it stalks. Jade shows "Hunting *X* (stalking)" / "(spotted)".

1. **Stalk:** a quarry that hasn't seen it is crept up on low and slow, and completely silent: no footsteps and no calls. Coming up in front of the quarry, it works round to its side and back, out of its view.
2. **Ambush:** if it gets close (about 10 blocks, x its size) unseen, it bursts out with a snarl and charges.
3. **Spotted:** the moment you turn and see it (or hear it, or hit it), the stalk is over: it breaks into a **full-speed chase** - no roar first. The crouch blends out into the run.
4. **Roar / threat display:** it roars at rivals, out of an ambush you found it in, and now and then at a quarry that stands its ground (players within about 17 blocks are slowed for a moment). A timid one facing someone who stands still sometimes gives a brief threat display first (puffs up, bristles, backs up hissing, roars) - then it charges. A quarry that runs is never displayed at.
5. **Chase:** it runs you down slightly faster than a sprinting player. It can only sprint for 9 to 14 seconds (bolder animals last longer), then it drops to a panting trot until it gets its breath back. That is your chance.
6. **Charge:** a head-down sprint that commits to its line and ends in a headbutt that launches you. It turns slowly at that speed, so if you side-step it overshoots, skids, snarls and swings back round.
7. **Attacks** depend on where you are: in front it bites or claw-swipes, underfoot it stomps, and behind it tail-whips. Damage lands on each animation's hit frame. After a kill it roars in triumph.
8. **Smashing:** while charging or hunting it smashes through glass, panes, wooden fences, gates and doors (the `#prehistoricreborn:indominus_smashable` block tag, editable by datapack). This needs `mobGriefing` and the `smashBlocks` config. Use stone, iron bars or iron doors to contain one.
9. **Hunting by sight:** every attack needs you in view, or **felt** (touching it, or hitting it from point blank). A tail whip also hits someone it watched dodge behind it less than half a second earlier. It never attacks someone who crept up unseen and kept their distance.
10. **Distraction while hunting:** while it **sees** you, nothing distracts it. Once it loses sight of you, it goes for the **newest sound** it hears, whatever made it (except animal calls, see below). A snowball thrown the other way sends it running there to sniff and search, and it only re-engages if it sees you again.
    - Animal calls (a sheep bleating, a chicken clucking) don't distract it while it hunts a player or villager. They only count when the quarry is that animal.
    - An arrow or snowball hitting the Indominus itself isn't treated as a noise to investigate. It's a hit: it whirls toward the shooter.
    - **Shot at while hunting a meal:** it drops the sheep and turns on the shooter. If it can see you, the hunt switches to you at once; if not, it swings round and looks. Whatever hurt it in the last 20 seconds is also spotted 4× faster than anything else in view.
11. **Search:** after about 7 seconds without contact it loses you. It goes to the last known spot at a brisk trot, sniffs and looks around, then checks several spots nearby. It sometimes picks up your scent and drifts the right way, and it listens hard the whole time. Any sound draws it to that spot, but it only re-engages if it sees you.
12. **Unreachable:** if it can't path to you, it shoves straight at you. After about 12 seconds of getting nowhere it roars in frustration and gives up for a while.

Movement is calibrated to the animation's gaits: stalk about 1.4 m/s, walk 2.6, trot 4.4, run 6.6, charge 8.4. Turning is rate-limited, so the 16-block animal pivots and leans instead of snapping round.

#### Apex predator: it attacks anything it sees, and fights to win
**What it attacks:** every creature it **sees** and can reach. Being seen is still the only way to become its target (or touching it, or hitting it from point blank).
- **Players and villagers** (both can be switched off in the config)
- **Animals**, hungry or not
- **Monsters:** zombies, skeletons, spiders, creepers, endermen, witches, pillagers, ravagers
- **Iron golems, wolves and cats**, even tamed ones
- **Other mods' mobs**, and bosses that walk, such as the Warden

**Never attacked:**
- **Its family:** its bonded mate, its own young and its clanmates. Stranger Indominus are rivals and are fought to the death.
- **Creative and spectator players**, and armor stands
- **What it could never catch:** bees, parrots, bats, phantoms, ghasts, vexes, allays, the Ender Dragon and the Wither; fish, squid and dolphins in the water; anything perched far above its jaws or deep under water. If its target flies off or dives out of reach, the fight ends.

**How it fights to win:**
- **The display:** people, monsters and anything big (iron golems, ravagers...) get the full threat posture and roar before the charge. Small animals are simply run down.
- **Whoever hurts it becomes the fight.** If it is attacked while chasing something else, it turns on the attacker. Whatever hurt it in the last 20 seconds is spotted 4× faster.
- **It keeps searching** twice as long for an enemy that hurt it before giving up.
- **Creepers:** when a creeper starts to hiss, it backs off out of the blast, then goes back in once the creeper calms down.
- **Badly hurt (below 40 %):** it stops picking new fights and only takes food it needs. Below 30 % it retreats to shelter and heals (see below).
- **It comes back:** once healed it remembers what drove it off, for up to 10 minutes. It follows that creature's scent back to where it is, spots it 4× faster than anything else, and finishes the fight.

#### Water

- **Wading:** it wades through water up to about hip-deep (45 % of its height) on its feet. Vanilla mobs start floating at 0.4 blocks, which made it hop and bob in knee-deep streams.
- **Swimming:** deeper than that, it treads water at the surface.
- **Floating never interrupts it:** none of its goals holds the vanilla jump control, so bobbing at the surface runs alongside hunting, retreating and the rest (it never goes round in circles in the water).
- **Getting out:** with nothing to fight, after about 1.5 s of swimming it heads for the nearest dry bank it can climb (searching up to 28 blocks out) and swims there in a straight line, lunging up when it bumps into the bank. With no bank in range it holds a straight course until one comes into range. It doesn't leave the water while fighting something that is also in the water.
- **Dry ground only:** shelters and ambush spots must be on dry ground, never on open water.
- **The Spinosaurus is the exception:** a strong swimmer that stays in the water by choice, sinks to lie in wait and bursts out at the bank (see [Spinosaurus](#spinosaurus)).
- **The Mosasaurus lives in it:** it swims in three dimensions and never leaves the water (see [Mosasaurus](#mosasaurus)); so does the **Dunkleosteus**, a fish that suffocates out of it (see [Dunkleosteus](#dunkleosteus)).

#### People: players and villagers
It hunts **villagers and wandering traders exactly like players**: by sight, with stalking, roars, charges and a triumphant roar after a kill. It doesn't eat them. The `attackVillagers` config turns this off.

#### Collision: no attacks through walls
- **Multipart hitboxes** (like the Ender Dragon): the body has the normal 2.6 × 5 box, and the head, neck and three tail sections each have their own hitbox that follows the body. You can hit or shoot it anywhere along its 16-block length. The **head is a weak spot (×1.25 damage)** and the tail takes ×0.75.
- **The head is solid:** it can't be pushed into walls. A move that would put the head inside a block is cancelled, and so is a turn that would swing it into a wall. It doesn't poke its head through your house. If its nose is wedged in a corner so it can neither turn nor go forward, it backs up a step first. Leaves and (while hunting) weak smashable blocks in the head's way are broken instead, if those settings are on.
- **Every attack can actually land:** it only starts an attack whose hit test would pass at that moment, so you never see an attack animation that hits nothing.
  - **Low targets:** the jaws reach down to the target's height. Small prey like cats, chickens and rabbits get bitten off the ground, and players get bitten at body height.
  - **Right under its chest:** something too close for the jaws gets stomped.
  - **Arms:** they are short, so they only claw things that stand tall enough.
  - **Tail and stomp:** a tail whip or stomp only starts if the victim is inside the same space the hit frame checks. The tail sweeps from just below the feet to above the back, so it never whips at someone down a hole.
- **Every blow comes from a real body part and needs a clear path:** bites and headbutts from the snout (which must be within reach of you), claw swipes from the hands, the tail whip from the tail, and the stomp from the feet. Walls, floors, roofs, glass and closed doors stop every attack. You can't be killed through a wall.

#### Territory: rivals fight to the death
- **Strangers fight on sight:** two adult Indominus from different families are rivals. When one sees the other, it squares up, roars a challenge and attacks. Rivals are noticed three times faster than other targets. Neither retreats or gives up: the fight ends when one is dead.
- **Families share territory:** a **bonded breeding pair** never fights, and nor do their **young**. Hatchlings are never attacked, and an egg's hatchling joins the family guarding the nest. A stranger Indominus's calls are investigated rather than ignored.
- **Courtship:** when two unbonded adults first meet, there is a chance (about 1 in 3, decided by both animals) that they court and bond instead of fighting. Two adults that a player has fed into breeding mode also tolerate each other and bond by breeding.
- **Small dinosaurs are prey, not rivals:** the Oviraptor and the Dilophosaurus are food for any dinosaur well over their size (the hitbox under 60 % of the hunter's): a hungry or wounded predator hunts them and feeds on the kill, and otherwise leaves them alone. The Dilophosaurus takes Oviraptors the same way. The small ones don't pick fights with the big ones either, but any dinosaur fights back against one that attacks it.

#### When badly hurt: shelter and food
- **Retreat:** below 30 % health in a fight with anything except a rival, it breaks off with a hiss. It runs (or limps at a trot when out of breath) to **shelter**: the best-covered spot nearby, in dense foliage or under an overhang, away from whatever hurt it.
  - If it can't get there (no path, a cliff, or wedged), it tries up to 4 other places. If none works, it lies low where it is, but heals at the slow rate because that isn't real cover.
  - Damage with no attacker attached (harming potions, a tipped arrow's magic) counts as coming from whoever was just attacking it.
- **Rest:** in real cover it lies low and regenerates quickly. Out of a fight it always heals slowly, unless it is starving.
- **Attacked in its shelter:** it gets up and moves to another shelter, away from the attacker.
- **Cornered:** if it is still being hurt from point blank after that (3 hits during the retreat), it turns and fights to the death.
- **Recover:** once back above 50 % it leaves cover. Below 60 % it hunts **prey** and feeds on the kill to heal faster.
- **Return:** it heads straight back after whatever drove it off (players, golems, monsters...) and finishes the fight. It won't pick any fight again until it is above 40 % health.

#### Ambush: it pretends to give up (like the film)
It sets an ambush in two cases:
- **You're holed up:** it can see you inside a house, hut or cave, but nothing it does can reach you (door, wall, window). After a few seconds of trying and a frustrated snarl, it stops standing at the entrance.
- **You vanished inside:** it lost sight of you somewhere enclosed.

What happens next:
1. **Reads the hiding place:** it reads it from where it last actually *saw* you, not from the last noise (a door clicking, a decoy).
   It works out the ways out. Doors, gates and trapdoors count, because you can open them; holes in the roof and upper windows don't. For a building too big or with too many doors to work out, it watches the building itself.
2. **Walks away as if it had given up:** it turns its back and slinks off, crouched and completely silent, without looking back. It heads to a spot about 32 blocks (26–40) away that you **can't see from where you are**: behind blocks, terrain or foliage, and ideally out of view from the doorway too. From there it can still watch the way(s) out, peering through the leaves. It pushes through foliage on the way, but once in position it doesn't break a single leaf.
   - **It only picks a spot it can actually walk to:** each candidate is checked with a real path. If it still gets stuck on the way, it picks another spot (up to 3 times). After that it lies in wait where it is, if you can't see it from there. If you can, it abandons the ambush.
3. **Waits:** it faces the exit and goes completely still and silent.
4. **Camouflages when you're not looking:** it only switches its camouflage on while you aren't looking toward it, so you never see it change. Then the camouflage spreads over its skin over about 4 seconds (see **Camouflage** below). The body stays solid: it doesn't turn see-through, it takes on the look of the leaves around it, as in the film. The eyes fade to a faint glint, and the teeth still give it away.
5. **Watches:** seeing you inside through the doorway doesn't make it move; it waits for you to come out. Noises elsewhere only make it glance over with its head, which may be your chance to sneak away.
6. **Reveals itself, then attacks (like the film):** when you come out, it doesn't burst out at once.
   - **You look straight at it** (within about 20° of where it is, from closer than 40 blocks, or a glance its way if the camouflage hasn't finished spreading), or walk within 12 blocks of it: its own skin slowly comes back over about 3 seconds as the camouflage fades. Meanwhile it rises from its crouch, locks its eyes on you, turns to face you, growls low and then hisses. Then it **roars** and charges. Up close the reveal is quicker (under 2 seconds).
   - **You come out but never look its way:** it watches you, perfectly still, its head tracking you. After about 8 seconds, or once you are more than 44 blocks away, it drops the camouflage and **stalks** you like any hunt.
   - **It wasn't camouflaged yet** (you were looking at it the whole time): it bursts out with a snarl and charges.
   - Because it knows where to look, it spots you stepping out within 64 blocks even at night (32 if you sneak). If it hears you come out, its eyes go straight to you.
   - Hitting it at any point ends the ambush at once (the camouflage drops).
7. **Gives up:** if you stay inside long enough (a random 1.5–5 minutes), it really does give up and wanders off 40–60 blocks. It leaves you alone for a minute.

#### Camouflage (cuttlefish, tree frog and pit viper genes, as in the film)
- **Visual blending (cuttlefish chromatophores):**
  - **What it does:** the skin itself changes. A second skin (`camouflage.png`) of overlapping leaves, twigs and dappled light, painted over the animal's own scales, spreads over the body.
  - **Colour:** taken live from what surrounds the animal. About 48 points are probed around its body, from the ground to above its back: jungle and forest canopy (the game's own biome foliage colours, including birch and spruce), bark, grass, sand, snow, or a stone or brick wall. Foliage counts extra. As it moves, the colour drifts to the new surroundings over about a second.
  - **What still shows:** teeth, eyes, mouth and claws stay visible.
  - **How it's drawn:** the normal body is drawn first. Then the same model is drawn again with the camouflage texture, tinted with the sampled colour, with opacity equal to the camouflage amount. Because the body already filled the depth buffer, the second pass only covers the visible outer skin. Fading in takes about 4 seconds, the reveal about 3, and an attack drops it at once.
  - **Regenerating the texture:** `tools/model_generator/camo.py` paints it in model space, so the pattern runs across every cube like real skin, and renders previews.
- **When it uses it:**
  - lying in ambush outside your hiding place (see **Ambush**)
  - **stalking**: creeping up on a quarry that hasn't noticed it. It switches the camouflage on as soon as the quarry isn't looking its way, and the skin flashes back the moment it charges.
- **Hard to spot:** once the camouflage has fully spread, you only notice it by looking straight at it from within 20 blocks during a stalk, or 40 blocks for an ambush.
- **Thermal masking (tree frog):** while camouflaged it has no glowing outline. Spectral arrows and the Glowing effect don't reveal it.
- **Infrared vision (pit viper):** it sees body heat.
  - **Invisibility:** a potion of invisibility doesn't hide you from it. It still sees you at 60 % of its normal range.
  - **Darkness:** hides you less. At night it still sees about 55 % as far as by day.
  - **Sneaking and cover:** still work.

#### Behaviour
- **Daily life:**
  - Sleeps at night and takes rare day naps.
  - Rests in a sitting crouch.
  - Wanders at a walk or a trot.
  - Drinks at water edges when thirsty.
  - **Feeding:** it only **eats** vanilla animals and this mod's dinosaurs. It feeds when it is hungry or below 60 % health, going back to the carcass after a kill. That resets its hunger, and the meal heals it (about 40 % of its health). It also eats meat lying on the ground. Everything else it kills is left where it fell.
  - Shakes off water after swimming.
- **Social:**
  - Adults have dominance contests: one does a threat display and the rival answers with a submission pose and backs away.
  - Adults also greet each other with chirps and rumbles.
  - Hatchlings submit when an adult roars.
  - A badly hurt adult submits and retreats.
- **Family:**
  - Well-fed adults breed and lay an **Indominus Rex Egg**, which hatches after 3 crack stages (about 15 minutes).
  - Parents tend the nest (crouch and nudge the eggs) and attack players who come near it.
  - Hatchlings follow their parents and chirp, and adults nuzzle them. They have a hitbox matching their small model.
  - Feeding raw or cooked meat to two adults also breeds them.
- **Drops:** it steps down banks of up to 6 blocks without fall damage (vanilla mobs: 3). A small fall (under 2 hearts) doesn't make it flinch, alarm it, or break its stealth or camouflage.
- **Terrain:** it pushes through leaves (`breakLeaves`), and while hunting it also smashes the weak blocks listed above (`smashBlocks`). Both need the `mobGriefing` gamerule. It never breaks the ground it stands on.

**Pictures:** [`docs/images/indominus_rex/`](docs/images/indominus_rex) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[indominus_rex]`:** `attackPlayers`, `attackVillagers`, `breakLeaves`, `smashBlocks`, `naturalBreeding`, `hearingRange` (4-64, default 24: how far a normal-volume sound carries), `explosionHearingRange` (32-512, default 250), `maxHealth` (150), `attackDamage` (14), `armor` (6). These apply to existing Indominus too the next time they load.

### Scorpios rex (E750)

Dr. Wu's first hybrid, from *Jurassic World: Camp Cretaceous*, built on the same senses and body plan as the others: infrared eyesight, hearing, touch, the hunting phases, retreat-heal-return, swimming and the animation system. Everything the series shows is in:

| | |
|---|---|
| Temperament | **Feral.** It attacks anything it sees: players, villagers, animals, monsters, the Indominus and the T. rex (**enemy of both**; they fight it on sight too). Other adult Scorpios are enemies as well; even a mother and her grown offspring fight. Only its own hatchlings are spared. It kills more than it eats. |
| Venom quills | Venomous quills on the tail, the top of the neck and the forearms up to the elbows. **Spine strike:** the tail arches up over its back like a scorpion's and flicks a volley of 3–5 quills (more in a frenzy) at a target 6–24 blocks away. The quills stick in you like arrows. Its claw swipes and pounces can also drive the forearm spines in, and while its quills are raised (hunting, charging, threatening) anything pressed against it gets spiked. |
| Scorpios Venom | Every quill stacks one level: slower, weaker blows, a burning pain that ticks faster with each quill, nausea and waves of darkness. One or two quills can't kill (like poison); **three or more can** (in the series, Sammy nearly died from three). Heavy armour can turn quills aside, like the ankylosaurs' armour in the series. **Cure: drink a bucket of milk**, which clears the venom and all its effects. The Scorpios is immune to its own venom. |
| Climbing | It climbs walls, tree trunks, fences and gates like a spider (tree-frog DNA, semi-prehensile tail), with its own climbing animation. |
| Ambush from above | At night especially, it climbs a tall tree, settles on top of the canopy and waits, picking things out faster from up there. It **pounces** down onto whatever it spots below. It also pounces across open ground: a crouch, a spring with arms and claws thrown forward, and a landing that pins its prey (slowness). |
| Night hunter | Infrared eyes, so the dark doesn't hide you at all (bright daylight dazzles it a little). Its red slit-pupil eyes glow. It **sleeps by day and hunts by night**. |
| Unstable mind | It swings between long calm spells (slow to notice things) and **frenzies** (faster, sharper-eyed, quicker to strike). It is **easily distracted by noise**: another animal's call or a loud noise can pull it off a quarry it can see. It is **mesmerised by fire** (it stands and stares until the flames die) and **drawn to lightning strikes** from 160 blocks. |
| Stampedes | Its roar sends every animal within 32 blocks bolting. |
| Parthenogenesis | A well-fed Scorpios (or one fed by a player) **lays an egg on its own**. The chick grows up in half the time, and once grown it is its mother's rival. |
| Size and stats | About 3.1 blocks tall, lean and fast (faster than the T. rex). 110 HP, 12 damage (pounce ×1.4), 4 armour. Takes half fall damage. |
| Lab formula | **T. rex + Spider + Cave Spider** (a hybrid: hatch a T. rex first) |

**Model:** 497 parts on the shared rig (all the animations carry over), with three new ones: **spine strike**, **pounce** and **climbing**.
- **Head:** a flat, brachycephalic face with an overbite of jagged, uneven teeth, red eyes set high on the skull, and a messy crown and crest of quills.
- **Body and quills:** bony ribs, dense quills on the neck, rows down the back, and quills that grow longer toward the tail tip.
- **Arms:** long, with grasping three-fingered hands, an opposable thumb, big hooked claws and spined forearms.
- **Legs:** a raised sickle claw on each inner toe and a pair of spurs at the back of each ankle.
- **Tail:** long, and it curls up at the tip.
- **Hides:** **E750** (charcoal black with rust-banded quills) and **Offspring** (lighter and browner; every egg-born Scorpios).

**Sounds:**
- **Calls:** reworked Indominus recordings, as in the series: pitched up, raspier and screechier roars, growls, shrieks, snaps, snarls and hisses, plus hatchling squeals.
- **Synthesised:** its laboured, pug-like breathing, and the whip-crack of the spine strike.
- **Footsteps:** the stomp recordings, lighter and higher.

**Items:** the Scorpios egg and a spawn egg. Its quills can't be picked up.

**Pictures:** [`docs/images/scorpios_rex/`](docs/images/scorpios_rex) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[scorpios_rex]`:** `attackPlayers`, `attackVillagers`, `parthenogenesis`, `climbing`, `spineStrike`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "SPINE STRIKE at …", "POUNCES on …", "VENOM -> … (venom level 3 - LETHAL unless cured (milk))", "PERCHED in a tree", "is MESMERISED by fire", "is DISTRACTED from … by …", "goes into a FRENZY", "LAYS AN EGG ALONE (parthenogenesis)".

### Distortus rex (D-Rex)

The mutant from *Jurassic World Rebirth*: a failed InGen experiment, a huge, six-limbed, deformed T. rex. It runs on the same senses and AI as the others, plus everything the film shows:

| | |
|---|---|
| Body | **Six limbs.** Two massive, wrinkled legs, two enormous **gorilla-like arms** (thick forearms, huge clawed hands) it lumbers and **knuckle-walks** on (an ape-like gait; the arms walk with the legs), and a pair of **small T. rex arms** hanging from its chest. Its head is one **huge, smooth, bald dome** of a cranium that never finished forming: it sweeps up from the neck and bulges forward over the face like a giant forehead. **Small beady amber eyes** are sunk under a heavy brow on its sides, and below them a short, wide face with a **lipless grin**: 87 long, crooked, splayed teeth in double rows, with raw red gums bared along both jaws. Almost no neck: the head hangs low and forward from a massive **hunched shoulder hump**, with heavy folds of skin at the throat. **Olive-khaki, deeply wrinkled hide** with dark **tiger stripes** over the back and the long tapering tail, a low knobbly dorsal ridge and a paler belly (modelled on the film stills and reference sheet). The **biggest of the lab hybrids**: about 6 blocks tall, 3.2 wide, ~17 long. |
| Light | **Super sensitive to light** (in the film it went after Duncan's flare). |
| Flares | A **flare** (any firework rocket) or a **light thrown on the ground** (a dropped torch, lantern, glowstone, sea lantern, shroomlight…) within 96 blocks draws it off whatever it was hunting. It roars and **charges after the light**, following a flare as it flies. **Use this to escape**: drop a torch or fire a firework, then slip away in the dark. Only a quarry right in front of its jaws, or a rival dinosaur, keeps its attention. |
| Carried light | Anyone **carrying a light** (torch, lantern…) or on fire is seen from much further away and picked out 2.5× faster. |
| Darkness | Its **beady eyes see poorly in the dark**: with no light, its sight shrinks to a quarter at night. |
| Loud noise | A loud noise can drag it off even a quarry it can see, and blasts send it charging over (like the others). |
| Grab | **It grabs people in its huge hand**, lifts them up to its face, squeezes and then **bites**, and flings away what's left. It grabs players, villagers and animals up to horse size, never other dinosaurs. **Deal it 8 damage while it holds you, or land one heavy blow (20+), and it lets go.** |
| Appetite and jaws | **Perennially hungry**: it always eats what it kills and always hears prey. **The strongest bite** (18, grab-bite ×1.6). It **smashes through wooden walls, floors, doors, fences, gates, glass, iron bars and more** while hunting (`#prehistoricreborn:distortus_smashable`, needs mobGriefing). |
| Temperament | Extremely aggressive and unpredictable: it attacks anything it sees, including **the Indominus, the T. rex and the Scorpios**, and they fight it back. A strange D-Rex is a rival. |
| Stats | 220 HP, 10 armour (+4 toughness), 95 % knockback resistance, slow but unstoppable. |
| Lab formula | **T. rex + Spider + Ravager** (a hybrid: hatch a T. rex first) |

**Animations:** it has everything the others have (idle, walk, lumber, run, charge, roar, bite, attack, injured, death…), plus **knuckle-walking**, **GRAB** (the hand reaches out, closes and lifts) and a **holding pose** (the arm raised to its face, the fist closed and the head turned to look).

**Sounds:**
- **Roar:** the D-Rex roar supplied for the mod, in four takes.
- **Cut from the roar:** deep growls, bellows, snaps, snarls, the death cry and hatchling squeals, cut and pitched from that recording.
- **Synthesised:** wet, laboured breathing.
- **Footsteps:** massive and deeper than the others'.

**Pictures:** [`docs/images/distortus_rex/`](docs/images/distortus_rex) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[distortus_rex]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `lightAttraction`, `grab`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "is drawn to the FLARE / LIGHT … - CHARGES toward it", "abandons … - the LIGHT draws it away", "reaches for …", "GRABS … and lifts it up", "BITES … in its hand", "flings … away", "lets go of …".

### Vastatosaurus rex (V-Rex)

The tyrannosaur of Skull Island from *King Kong* (2005): the descendant of *Tyrannosaurus*, evolved in isolation into the biggest land predator on the island. It runs on the same senses and AI as the others, plus everything the film and *The World of Kong* show:

| | |
|---|---|
| Body | **Bigger and bulkier than the T. rex** (about 5.5 blocks to the top of the head, ~17 blocks long). A massive, rugged skull with **heavy bony brow ridges** (its scowl) and knobs along the skull and jaw, **big, asymmetric, peg-shaped teeth jutting from the gums** even with the mouth shut, **pebbly grey-green crocodilian skin** with **rows of bony scutes** down the neck, back, hips and tail, a pale belly and orange eyes. **Three-fingered arms**, longer than a T. rex's (it rakes with them and pins what it holds), and a **narrow waist** between ribcage and hips that makes it surprisingly agile (it climbs 1.8-block steps). |
| Family | **They live as a family** (the three V-Rexes that fought Kong): a family is an **adult male**, the **matriarch** (a female, the biggest) and usually their **juvenile son**. V-Rexes **never fight each other**: when one goes into a fight, the others within 48 blocks join it; when one is attacked, they come running. |
| Male, female, juvenile | Three coats: the **male** dark grey-green and **scarred** from old fights; the **matriarch** olive-grey and 6 % bigger; the **juvenile** greener, banded, smaller and 15 % faster, and **reckless** (it picks fights even when hurt). Hatchlings wear the juvenile's coat. A male and a female breed. |
| Lying in wait | With nothing to hunt it walks into the **densest foliage** nearby (leaves, ferns, tall grass, bushes, vines, bamboo), **crouches low and goes still and silent**, its head slowly sweeping the way it faces, like the V-Rex that nearly had Ann before she saw it. Whatever it spots passing, it **bursts out at in a charge**. |
| Jaw crush | It **seizes prey in its jaws**, as it did the Foetodon: players, villagers and animals up to horse size, never other dinosaurs. It lifts the prey, **shakes it side to side and crushes it** (bones crunching), then tosses it aside. **It holds on like it held Kong's foot**: the prey has to deal it 12 damage, or something has to land a single 22+ hit, to get free. |
| Scent | **It tracks by scent.** It keeps following a quarry it can no longer see (within 20 blocks, 40 if the quarry is **bleeding** below half health or **carrying raw meat**). It picks up such scents while idle and hungry, and smells meat lying on the ground from 48 blocks. Water breaks the trail and rain halves it. |
| Scavenger | An opportunist: **when anything dies within ~50 blocks, a hungry V-Rex smells the fresh kill and comes to feed on the carcass**. It hunts animals whenever it wants food at all, not only when starving. |
| Relentless | It **fights almost to the death**: it only retreats below 12 % health (the others at 30 %), and **falls barely hurt it** (12 blocks are safe, damage after that is ×0.4; they fought on after tumbling into the ravine). |
| Temperament | **Players and villagers on sight**; every other dinosaur in the mod is an enemy (it fights the Indominus, the T. rex, the Scorpios and the D-Rex). |
| Stats | 170 HP, 9 armour (+3.5 toughness), bite 17, 90 % knockback resistance, speed 0.31 (juvenile ×1.15). |
| Lab formula | **T. rex + Ravager + Hoglin** (stage 2: hatch a T. rex first) |

**Animations:** everything the others have, plus **lying in wait** (crouched low, head sweeping) and the **jaw crush** (head and neck raised with the prey clamped in the jaws, violent side-to-side shakes, the arms reaching forward to pin it).

**Sounds:** deeper, raspier reworks of the Pixabay T. rex recordings (roars and growls with a sub-octave layer underneath, rumbles, snarls, snaps, bellows, a death cry, hatchling chirps), deeper footsteps (the stomp recordings, pitched down), and a **synthesised bone crunch** for the jaw crush. Its idle growls, a rumble, a snarl and a bite are the sound library's T. rex recordings, pitched down.

**Pictures:** [`docs/images/vastatosaurus_rex/`](docs/images/vastatosaurus_rex) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[vastatosaurus_rex]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `lurking`, `jawGrab`, `scentTracking`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "spawned with its family" (wild spawns a datapack adds), "JOINS its family … against …", "LIES IN WAIT in the foliage", "BURSTS from cover at …", "SEIZES … in its jaws", "CRUSHES … in its jaws", "tosses … aside", "picks up the SCENT of …", "smells MEAT on the ground", "smells a fresh KILL … and comes to scavenge".

### Indoraptor

Dr. Henry Wu's prototype weapon from *Jurassic World: Fallen Kingdom* (2018): Indominus rex genes on a Velociraptor frame, built to be sold as a weapon - and impossible to control. It runs on the same senses and AI as the others, plus what the film shows:

| | |
|---|---|
| Body | **Lean, black and long-limbed** (hips about 1.6 blocks up, ~6.5 blocks from snout to tail tip): **glossy black scales** with a **broken golden stripe** from the jaw along the neck and flank onto the tail, **amber eyes** under a heavy bony brow, a long low skull full of sharp teeth, a **mane of long thin quills** on the back of the head and down the neck (they bristle when it is roused), a row of small osteoderms down the back, **long thin arms with long hooked claws**, raptor legs with the **raised sickle claw**, and a long whip of a tail. |
| Doors | **It opens doors with its claws** (the Lockwood Manor): it stops at the door, cocks its head, its claws hook round the edge and **draw it open** - then it **ducks into its deep crouch and slips through the doorway** after you, staying low until it is clear of it. It opens **wooden doors only**. An **iron door** it can't push - but if there is a **button or lever beside it on its side**, it walks up to it, **reaches up and works it with its claws**, and goes through while the door is open. (Pressure plates it simply steps on.) It **follows you into buildings**: a house is no refuge (the others give up and lie in wait outside). Windows and glass panes it crashes through when it is after you (`#prehistoricreborn:indoraptor_smashable`, needs mobGriefing). No fake door sounds: you hear only the door itself. |
| Indoors | Under a low ceiling or in a doorway it **ducks into a deep, low crouch** (head down to about 1.9 blocks), arms held out in front, and creeps along the corridors. It looks 2-3 blocks ahead, so it is already low when it reaches the doorway. Crouched low its body **slims to 0.6 blocks wide** (like a villager; 0.9 standing), so it fits past the panel of an open door and walks right into the house; it straightens up to full width only once there is room around it. |
| Voice | Its roars, snarls, growls, chirps, attack, hurt and death sounds come from the Indoraptor recordings supplied for the mod. |
| Footsteps | Light, soft footfalls (the shared stomp recordings, pitched up and cut short), much quieter than the big rexes' thuds. The faster it goes, the quicker and higher they get; running, it switches to short, snappy footfalls so the steps don't blur together. |
| Its game | **It plays with its prey.** As a hunt opens it often plays a game with you: **while you look at it, it pretends not to be looking at you** - it stops dead, stands at ease, turns its head away, sniffs the floor, looks round, grooms - and **every time you look away it creeps closer**, low and silent, eyes on you. It **taps its claws** behind you to make you turn round. Close, while you watch it, it may give you a slow, cold **smile**. Watch it too long and it **slinks off sideways** as if it had lost interest... and **circles round** to come at you from another side. When it is close behind your back, or right in your face, **it strikes**. Hurt it, sprint at it or wait too long, and the game is over: it means to kill. |
| Playing dead | How it got out of its cage and took Wheatley's arm: **badly hurt, it collapses as if dead** - a death cry, eyes shut, still and silent, quietly healing. **Lean in over it** (to loot it, to make sure) **and it springs up and bites** (×1.7). It also springs if you turn your back on it close by, if you hit it from close range, or once it has taken another 10 damage. Healed enough with someone near, it goes for them; if nobody comes, it gets up quietly and slinks off to heal. Rival dinosaurs aren't fooled (it only fakes it for people and other mobs). |
| The slow reach | Maisie's bedroom: a victim that is **asleep**, or close and **not looking at it**, gets the **long arm reaching slowly toward it, fingers spread** - a held breath - then the claws snap shut. |
| Beds | **You can't sleep with an Indoraptor hunting within 48 blocks at night** ("You may not rest now; there are monsters nearby") - and getting into bed is a sound it hears: it **comes for the bed**. |
| The laser | The **Targeting Laser** (Tools & Weapons) is the laser sight and acoustic signal it was trained to answer. **Hold use to aim**: every Indoraptor within 64 blocks hears the signal - it **roars**, then **stands still and watches the red dot** while you pick the target. Keep the dot on **any entity** - a creature, a player, another dinosaur, or even a boat, minecart or armour stand: the unit beeps faster as it locks on, and after a second the signal is sent - the Indoraptors **charge** it and attack (an object they run up to and smash). The beeps are not a noise it hunts: it **leaves the one holding the laser alone** while it is aiming, while they are on the job and for 5 more seconds - after that it is a hunter again. Aiming again calls them off their current target to wait for the new one. In the hand it is a **3D model** (emitter with a red lens, sight, grip, trigger, status light). |
| Attacks | Bite, claw swipe, tail whip, a **pounce** across open ground (claws and jaws first; pins its prey), the slow reach, the spring from playing dead. |
| Night hunter | It **hunts by night** (it rests by day) and **sees almost as well in the dark as in daylight**. Its amber eyes shine. |
| Temperament | Players and villagers on sight (it comes into their houses at night); it **kills for sport** - anything it can take; every other dinosaur in the mod is an enemy. |
| Stats | 90 HP, bite 12, 4 armour (+1 toughness), fast (speed 0.34, faster than a sprinting player), steps up 1.1 blocks. |
| Breeding | **Off by default** (the film's Indoraptor was a one-off prototype; `naturalBreeding` turns it on). Eggs hatch like the others. |
| Lab formula | **Indominus rex + Dilophosaurus + Wolf** (a hybrid: hatch an Indominus rex and a Dilophosaurus first) |

**Animations:** everything the others have, plus the **deep low stalk** (belly low, neck out level, the long arms held forward and down with the fingers spread), **opening a door** with the claws, **claw tapping**, the **slow reach**, the **smile**, **playing dead** (the death collapse, eyes shut) and **springing up** from it.

**Sounds:** shrill, raptor-like reworks of the Pixabay T. rex recordings (shrieks, snarls, snaps, screeches, a death cry, hatchling chirps), quick vocal **clicks**, lighter footsteps with a click of the claws, and synthesised **claw taps**, a **door creak** and the laser unit's **beep**.

**Pictures:** [`docs/images/indoraptor/`](docs/images/indoraptor) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[indoraptor]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding` (off), `opensDoors`, `tricks`, `feignDeath`, `laserTargeting`, `preventSleep`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "OPENS a door with its claws", "begins its GAME with … : it pretends not to look", "taps its claws behind …", "slinks off as if it lost interest", "STRIKES at …", "POUNCES on …", "REACHES slowly for …", "PLAYS DEAD", "SPRINGS UP (…) at …", "stops playing dead (nobody came)", "answers the LASER … - attacks …", "hears … getting into bed - comes for the bed".

### Mutadon

A flying raptor with leathery wings, modelled on its creator's own Blender render. A voxel **"digital camo" hide** of white, pale grey, slate and blue-black (paler underneath), a **blue-black head** full of teeth with short dark spines on the skull and down the neck, small amber eyes, and **pterosaur-style membrane wings**: three hooked claws at each wrist and one enormously long wing finger, with a **rust-orange membrane mottled with dark brown** stretched from the finger tip back to the flank and hips. It runs on the same senses and AI as the others, plus:

| | |
|---|---|
| Body | A raptor with wings: hips about 1.7 blocks up, ~7.5 blocks from snout to tail tip, **~9 blocks of wingspan**. A long, low head, a slender S-shaped neck, a deep chest and big wing muscles, heavy haunches, raptor legs with the raised **sickle claw**, a long whip-thin tail with a dark tip. On the ground the wing finger **folds back along the forearm** and lies along the flank (held level whatever the arms are doing) and the membranes gather up against the bones; in the air the finger swings out and the membranes stretch taut. |
| Flight | It **takes off** with a leap and a few hard wingbeats, **flaps** to climb, **glides** to cruise, banks round and **lands** again; the legs tuck up and the tail streams out behind. It flies to reach what it can't walk to (up on a roof or a cliff, across a ravine or water), to cover distance, and now and then just to **patrol** its range. After ~45 seconds on the wing it comes down to rest. **Falling** (off a cliff, a roof, a ledge, or knocked off something) it **spreads its wings and catches the air** after a few blocks, and glides down - or straight back after its quarry. No fall damage. |
| The aerial ambush | Hunting from the air, it **climbs high over its quarry and circles** - then folds its wings back and **dives**, sickle claws thrown forward, with a rush of air: the **strike from the air** hits hard (x1.6) and pins the victim (slowness), and it lands on top of it. A missed dive pulls up and comes round again (three tries). |
| The snatch | [The snatch](#the-snatch-flying-hunters): it stoops on a **player** it is hunting - or, hungry, on a **farm animal** out in the open - seizes it in its sickle-clawed **feet**, carries it up and **drops it from a height** (a player survives, on half a heart at worst). An animal the fall kills it lands on and feeds on like a bird of prey: **wings mantled** over the kill, one foot pinning it, tearing with its jaws. Hit it or press sneak again and again to struggle free. Config `snatch`, `snatchPlayers`. |
| Perching | It settles on **treetops, cliffs and roofs** and watches the ground below. Anything that walks by down there gets the dive. |
| On the ground | A raptor: it stalks, runs, **pounces** (a wing-assisted leap, claws first) and slashes with its claws. |
| The pack | Every Mutadon is pack. One that finds prey gives a **piercing cry**: every other Mutadon within 48 blocks joins the hunt. When one of them is already on the quarry on the ground, the others come at it **from the air**. Attacked, it calls for help too. |
| Habits | 70 health. Sleeps at night (never on the wing). Breeds and lays eggs. |
| Lab formula | **Oviraptor + Phantom + Bat** (a hybrid: hatch an Oviraptor first) |

**Sounds:** its voice is a **blend of the Indoraptor and Dilophosaurus recordings** - every screech, pack cry, hiss, snap, trill, shriek and the death cry is one of each layered together - plus synthesised **wingbeats** and the **rush of air** of the dive, and its own light footsteps.

**Pictures:** [`docs/images/mutadon/`](docs/images/mutadon) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[mutadon]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `flight` (off: it stays on the ground), `packCalls`, `snatch`, `snatchPlayers`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "takes to the air: …", "folds its wings and DIVES at …", "STRIKES … from the air", "misses the dive at … - pulls up", "settles on a perch at …", "POUNCES on …", "CALLS the pack against …", "answers the cry of …".

### Spinoraptor

Dr. Henry Wu's hybrid of the **Spinosaurus and the Velociraptor** from *Jurassic World Evolution* (the *Secrets of Dr. Wu*
expansion, 2018; back in *Evolution 2*'s Secret Species Pack, 2024): "the cunning and ferociousness of its parent
species" - Spinosaurus size and power with the Velociraptor's speed and intelligence. Evolution's look: **a Velociraptor
with a Spinosaurus head and neck and a greatly reduced sail**. It runs on the same senses and AI as the others, plus:

| | |
|---|---|
| Body | The raptor frame built heavier (Evolution: ~6.5 m, 2.8 m tall, 800 kg): hips about 1.5 blocks up, **~6.8 blocks** from snout to tail tip, the sail ~2.4 blocks up - bigger than a Velociraptor, far smaller than a Spinosaurus. The **long, low crocodile snout** with a rosette of big conical teeth at the tip, nostrils set far back and a small bony crest before the eyes; a thick neck with low scutes; a **low sail** of spines down the back (tallest over the middle of the back); long raptor arms with three clawed fingers and the spinosaurid's **big hooked thumb claw**; raptor legs with the raised **sickle claw** (Evolution: 20 cm claws); a long, deep tail with a low **fin** along the top and a keel below. 80 health, bite 11, armor 5, speed 0.35. |
| Skins | Four, a hatchling takes a parent's: **Evolution** (the *Secrets of Dr. Wu* look: slate grey with dark tiger bands, a burnt-orange band from the eye along the flank, a rust sail barred dark), **Arid** (Evolution's Arid Pattern: sand and ochre), **Lux** (Evolution 2's bioluminescent skin: a blue-black hide whose band, sail spots, fin edge and brow dots **glow cyan in the dark** - faintly by day, brighter the darker it is where it stands, breathing slowly) and **Marsh** (olive with black bands and an olive sail barred yellow). |
| A lab-made killer | Evolution: "a large, aggressive hybrid carnivore", "particularly notable for its aggression and tenacity". It attacks **everything it sees** - players, villagers, animals, monsters, other dinosaurs - hungry or not. Its own kind is its pack, and, as in Evolution 2 where it "likes" them, it leaves the **Velociraptor** alone unless one goes for it. |
| The pack | Evolution: it needs a group of two to four. Every Spinoraptor is pack: one that finds prey **barks**, every other Spinoraptor within 48 blocks barks back and joins in; they share what they see and hunt with the pack's plan ([Hunting tactics](#hunting-tactics): a driver, flankers on the side you aren't watching, a feint, all in at once). Attacked, it barks for help. |
| The pounce and the pin | From 3.5 to 9 blocks it **pounces**, sickle claws first; what it lands on is **pinned** (heavy slowness) and the sickle claws leave a **bleeding wound** (Laceration, deeper with each pounce; milk cures it). Its **thumb-claw swipe** hooks the victim and drags it in. It leaps gaps like a raptor (4 blocks; drops of 6). |
| The sail display | Before it goes for a player or a big animal it **turns half side-on, raises its sail** (the sail stands up a third taller), drops its head, hisses with its jaws apart and spreads its arms - and the sail **flushes red** (the Lux skin's flushes bright cyan, glowing). Then it attacks. The sail flushes in its threat display too, and rides a little higher whenever it is roused. |
| The Spinosaurus in it | A piscivore (Evolution): it **swims well** (95 % of its land speed, dives after prey, paths straight across rivers), **wades in and snaps fish** out of rivers and lakes in its crocodile snout ([River fishing](#river-fishing)), eats raw fish from your hand, and **bursts out of the water** at prey on the bank. It drinks as it swims. |
| A toughened hide | The first Spinoraptor, at the Tacaño Research Facility, had been **tampered with in the embryo** and could not be subdued; Evolution gives it dart and sedative resistance far above the other species. Nothing slows, weakens, poisons, blinds or drugs it: it is immune to **slowness, weakness, poison, nausea, blindness, darkness, mining fatigue** and to the Dilophosaurus' and Scorpios' **venom**; **arrows** and other missiles do 40 % less, and it is hard to knock back. |
| Social needs | Evolution 2: "as a social creature the Spinoraptor requires a small group to remain content". With another of its kind within 32 blocks it is **content** (it heals a little faster). Kept **alone** for 3 minutes (config) it grows **agitated**: it **calls** for its kind (now and then with its sail up), **paces and roams** to find them (straight to one it can scent within 96 blocks) and - mobGriefing on - **breaks out of its pen** through fences, fence gates and glass. Keep two or more, behind stone. Jade shows whether it is content, alone or agitated. |
| Habits | Hunts by day, sleeps at night (the Lux skin glows on as it sleeps; the sail settles low). Male and female; a well-fed pair lays slate-grey eggs speckled burnt orange. Never spawns in the world. |
| Lab formula | **Spinosaurus + Velociraptor** (a hybrid: hatch both first) |

**Sounds:** only the Spinoraptor recordings (`tools/sound_library/dinosaurs/spinoraptor/`: bark ×2, breathing ×3,
death, hurt ×2, living ×8; living_4 is the same recording as bark_2), with the shared stomp recordings for its
footsteps. It had no roar, bite, threat or hatchling recordings, so those are **made from its own calls**
(`tools/sound_tools/library_sounds.py`): the **roar** - its two longest, loudest idle calls (living_3, living_5) slowed
to 0.84-0.86 and softened, and a bark slowed to 0.74 with a short echo; the **bite** - its bark, a hurt cry and an idle
call cut short and pitched up (1.12-1.18); the **sail display's hiss** - its long breath (breathing_1) raised a little
and high-passed, plus two idle calls slowed into growls; the **hatchling's chirps** - two idle calls pitched up to
1.75-1.8. The pack **bark** is its two bark recordings, whole.

**Pictures:** [`docs/images/spinoraptor/`](docs/images/spinoraptor) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[spinoraptor]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `packCalls`, `fishing`, `sailDisplay`, `sickleClaws`, `toughHide`, `socialNeeds`, `lonelyMinutes`, `breakOut`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "raises its SAIL at …", "BARKS for the pack against …", "answers the bark of …", "POUNCES on …", "PINS … under its sickle claws", "HOOKS … with its thumb claw", "BURSTS OUT OF THE WATER at …", "goes FISHING for …", "SNAPS … out of the water", "has been alone for … s - AGITATED", "CALLS for its kind", "scents its kind … - CHARGES toward it", "roams, looking for its kind, at …", "BREAKS OUT of its pen at …", "found its kind again - calms down".

### Ankylodocus

A lab hybrid of **Ankylosaurus** and **Diplodocus** - *Jurassic World: The Game* (2015), *Jurassic World Evolution*'s
Secrets of Dr. Wu (2018), *Evolution 2*'s Secret Species Pack and *Evolution 3*: "the largest bioengineered species ...
sharp spikes on its back and a clubbed tail for defence; its defensive capabilities are unrivalled". At the **true
scale**: about **27 blocks** from the nose to the tail club, ~3.5 blocks at the hips and ~5.5 to the tips of its back
spikes. The Diplodocus' frame - the hind legs longer than the fore legs, the long neck carried **level**, the long,
low head, a long, flexible tail - clad in an Ankylosaurus' armour: an **armoured, horned face** (skull-roof plates,
heavy brows, short pyramid horns at the back corners and under the eyes: *JW: The Game*'s "Ankylosaurus-like face"),
bony **half-rings** of keeled plates down the whole neck, a pavement of keeled **osteoderms** over the back and hips with
a row of tall **spikes** along the middle, flat **spikes down each flank** and the tail, and at the end of the tail a
stiffened handle and the **tail club** (two great knobs and a small one: "about 8 feet long"). Unlike the other hybrids
it is a **plant-eater**: it never hunts and never attacks unprovoked - it was made a gentle giant (*JW: The Game*: "an
otherwise gentle giant") and only defends itself, its calves and its group. It is built on the shared sauropod body and
animation layer (see the Brachiosaurus), plus:

| | |
|---|---|
| Body | ~27 blocks long, the head ~5 blocks up; **320 health, armor 18** (toughness 6), can't be knocked back. The hitbox is the armoured body (3.8 wide, 5.0 high); the neck, head and tail have their own hitboxes. A hatchling is tiny, its club and horns little nubs. |
| The flail | The Ankylosaurus' tail club on the end of a Diplodocus' whip. It doesn't charge: it **plants itself and turns its flank and back to you** - pivoting on its feet, edging forward or backing up until you stand on the ring its club sweeps, ~10 blocks behind it - and **swings**: the tail curls round to the far side and lifts, a held beat, then the hips lead and **a wave runs down the 15 joints of the tail**, the club arriving last and fastest, low across behind it to your side (the whoosh as it passes), and the slow recovery. What the **club** actually passes through - checked against the swing the client draws, tick by tick (`AnkylodocusClub`) - takes **1.9x damage**, is hurled the way the club was travelling and gets a **Broken Bone** (each blow deepens it); a big predator struck on the leg **staggers**. The thick of the tail it sweeps past on the way knocks you aside (0.5x, the Diplodocus' sweep). Config `clubBreaksBones`. |
| Up close in front | Straight in front of it, it half-rears and comes down on you (the shared sauropod stomp, 1.6x). The safest place is beside its shoulder - or far away. |
| Chainmail armour | "Like chainmail for this otherwise gentle giant" (*JW: The Game*): blows from above and the sides are blunted (0.7x) and **arrows glance off the plates** (0.3x, the clink of a shield). Its **belly is bare**: something under it striking up hurts it far more (1.5x). |
| Spikes that bite back | Whatever bites or claws at it up close gets a **mouthful of spikes** (3 damage + 15 % of the blow, like Thorns); a predator is torn and **bleeds** (Laceration). Config `spikes`, `spikeDamage`. |
| The warning swing | A predator prowling round it (not yet attacking) sees the **club swung through the air** toward it with a warning bellow: an ordinary predator usually thinks better of it and **leaves** (a hungry one less often; a lab hybrid never). Config `warningSwing`. |
| Unrivalled defence | Nothing hunts a healthy adult - only a **starving lab hybrid** big enough to take on a sauropod, and only one that finds it **alone and badly hurt**. It **never flees** and stands its ground at any noise, the hybrids included. Its calves are prey like any calves, and the group defends them. |
| A heavy giant | Every footfall of an adult **shakes the ground** (dust, a camera tremble close by; config `groundShake`). Too heavy in its armour for the Diplodocus' tripod, it only **half-rears** (to reach the highest leaves, and for the stomp). It swims like the other sauropods, floating a little lower. |
| Feeding | Browses the **tree tops** - tree ferns and conifers, any leaves - and crops ferns and grass below (the shared sauropod feeding by height). Hand-feed it leaves, ferns or a spruce sapling - up close it may sneeze on you. |
| Groups | **Alone or in twos and threes** (*Evolution 2*: a social group of 1 - 3); the herd song. |
| Sexes | Male and female; a well-fed pair lays big, round, grey-olive eggs knobbed with little pale bony bumps. Lab formula: **Ankylosaurus + Diplodocus** (a hybrid of two lab animals: hatch both first and take their DNA). |
| Colours | **Wu** (*Evolution*'s Secrets of Dr. Wu: grey-olive with dark brown saddles, brown armour with pale keels), **Game** (*JW: The Game*'s green body: leaf green, olive armour, a cream belly), **Ironclad** (charcoal with bone-white keels, spikes and club) and **Rust** (a reddish back over a buff belly, after the nodosaur *Borealopelta*'s preserved colour). A calf takes a parent's. |

**Sounds:** the nine Ankylodocus recordings (`tools/sound_library/dinosaurs/ankylodocus/`: living x7, hurt,
death), used whole: three soft hums (its ambient), the bright trumpet and the long bellow (the herd call), its hurt and
death cries. The calls the library lacks are **made from these recordings only** (pitched / filtered / trimmed by
`tools/sound_tools/library_sounds.py`): the **warning bellow** (the sharp-onset bellow and the falling call, a little
lower), the deep **rumble** (two hums pitched down, low-passed), the **hatchling's call** (a hum and the falling call
pitched up, high-passed), the **club-swing grunt** (the hurt cry pitched down; the first second of the sharp bellow) and
the **sneeze** (the opening of the hurt cry and of a hum, pitched up, high-passed); heavy footsteps (the shared stomp
recordings, pitched down). The club's whoosh and impact are the game's own sweep and knockback sounds, pitched down.

**Pictures:** [`docs/images/ankylodocus/`](docs/images/ankylodocus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[ankylodocus]`:** `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`, `clubBreaksBones`, `spikes`, `spikeDamage`, `warningSwing`, `groundShake` (and the shared `[sauropods]`).

**Logs:** "swings its TAIL CLUB to the left / right at …", "… - a WARNING", "TAIL CLUB hits …", "… STAGGERS - its leg struck by the club", "TAIL SWEEP knocks … aside", "… gets a mouthful of SPIKES", "… is DETERRED by …'s club", "has driven off … - lets it go", "struck on the BELLY".

### Raphus rex (DodoRex)

The DodoRex of *ARK: Survival Evolved* (2015): a lab-made hybrid of the **T. rex and the dodo** - "from a distance a T. rex, with a dodo's head". Built here as a plain hybrid (ARK's Halloween-event powers - fire breath, regeneration, summoned Zomdodos - are left out). It runs on the same senses and AI as the others, plus:

| | |
|---|---|
| Body | The T. rex's frame (about 4.5 blocks to the back, ~15 blocks from the tip of its hook to the tail) with a **dodo's head**: a big, rounded skull with heavy brows, the eyes in a patch of **bare skin**, and the dodo's **huge hooked beak** - long, deep and laterally flattened, a swollen horny tip that curls down into a **hook** over the lower beak, slit nostrils near its base and a short row of sharp **tomial "fangs"** along the cutting edge (ARK's beak "lined with fangs"). A **feather crest** at the back of the head rises when it is alert. A **feather coat** over the back, flanks, the back of the neck and the thighs, **bare skin** on the face, the front of the neck, the belly and the tail (as in ARK), **scaly dodo legs** with bony scutes down the shins, a dodo's **curly tuft** at the root of the tail, and **stubby dodo wings** with a fan of barred quills in place of the T. rex's arms. |
| Temperament | A **lab-made killer**: it attacks everything it sees - players, villagers, animals, monsters and every other dinosaur - sparing only its own family. |
| The crushing beak | It **crushes rather than slices**: a raised **shield is wrenched aside** (disabled for 5 seconds and damaged) and every bite **grinds the armour** it closes on. |
| Hook and toss | It **hooks smaller creatures** (players, villagers, animals up to a sheep, small dinosaurs) on its beak and **flings them over its shoulder**. |
| The feather display | Squaring up to a quarry it **puffs up its whole coat, spreads its stubby wings, raises its crest** and rattles - small creatures nearby scatter, and its quarry knows it is coming. |
| The clumsy charge | It charges like a T. rex - but a **missed charge carries it on and it stumbles** before it can turn: a moment to get away, or to strike. |
| A greedy dodo | **Fruit** (an apple, a melon slice or a melon, berries, chorus fruit, a golden apple) dropped within 24 blocks catches its eye: unless its quarry is right at its beak it **breaks off the chase to gobble it** - every lure it fell for lately makes the next less likely to work. It eats **fruit and seeds** as well as meat. |
| Senses | The T. rex's **forward-facing eyes**: it picks out what is straight ahead of it faster (binocular vision). No camouflage. |
| Habits | The dodo's **strut**: a pigeon-like **head-bob** and a waddle at a walk. It **preens**, **dust-bathes** when it rests on sand, dirt or gravel by day, cocks its head to look with one eye, and calls with deep **booms**. It **swims** like a T. rex. 150 HP, 5 armour. Male and female; it lays eggs. |
| Skins | Four: **ARK** (brown and dark-brown feathers, rusted gold in places, grey bare skin, orange eyes), **White Dodo** (ivory, a pink face, yellow beak and legs), **Slate** (the real dodo's blue-grey with a white tail tuft) and **Nightfall** (near-black with a green-violet sheen, a dusky face, ember eyes). A hatchling takes a parent's. |
| Lab formula | **T. rex + Chicken** (Minecraft's stand-in for the dodo; a hybrid: hatch a T. rex first) |

**Animations:** everything the T. rex has, plus (`RaphusRexPoser` over the shared rig) the **strut and head-bob**, the **feather display** (the coat puffed, the wings spread, the crest raised, the chest swelling), the **dust bath** (a wriggle while it lies down), a bird's **head-cock** when alert; the coat lies flat at a run and in the water, and the long beak is kept off the ground when it feeds, drinks and sleeps.

**Sounds:** only the Raphus rex recordings (the folder has breathing, death, hurt and six calls; its six "roar" files are copies of the six calls). Roars, calls, the hurt and death cries and the breathing are used whole; the rest is made from them: a deeper **roar** (the fullest calls played lower), the **territorial boom** (calls played much lower through a low-pass), the **display rattle** (calls with a fast tremolo), a **growl** (calls lower, low-passed), the **beak snap** (the sharp onset of a call and of the hurt cry, higher), a pained **shriek** (the start of the death cry, higher) and a **chick's peep** (a call and the hurt cry played much higher). Its own heavy footsteps.

**Pictures:** [`docs/images/raphus_rex/`](docs/images/raphus_rex) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[raphus_rex]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `beakCrush`, `hookAndToss`, `featherDisplay`, `clumsyCharge`, `fruitLure`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "puts on its FEATHER DISPLAY at …", "lunges to HOOK …", "HOOKS … on its beak and FLINGS it", "wrenches the shield of … aside with its beak", "overshoots and STUMBLES", "spots FRUIT …", "abandons … - it can't resist the FRUIT", "ignores the fruit - it has fallen for that before", "GOBBLES the fruit", "DUST-BATHES".

## Carnivores

Natural predators: they hunt when they are hungry (about a minute after their last meal) or hurt, go for players and villagers on sight (configurable; the small ones only in a group or when you are hurt - [Who attacks players](#who-attacks-players)) and fight back when attacked. The Compsognathus and the Microraptor are also small pets; the Smilodon is a mammal, the sabre-toothed cat.

### Tyrannosaurus rex

The T. rex shares the Indominus' brain and body plan: the same eyesight-only targeting, hearing, touch, hunting phases, retreat-heal-return, swimming, nests, eggs, clans, heartbeat and the whole animation system (walk, trot, run, charge, roar, bite, tail whip, stomp, sleep, rest, drink, swim, shake, get up, death...). It runs on its own model and sounds. What is different:

| | |
|---|---|
| Temperament | **Not a killing machine.** It attacks **players and villagers on sight** (configurable), and hunts **animals and Oviraptors whenever it wants food** (about a minute after its last meal), or when it is hurt and needs to eat to heal; its prey bolts once it breaks cover. Monsters, golems and other mods' mobs are left alone unless they attack it, and then it fights back. |
| vs the Indominus | **Arch-rivals.** A T. rex and an Indominus always fight when they meet, to the death, even when the T. rex isn't hungry (the film's finale). Each notices the other 3× faster than other creatures. |
| Other T. rex | **They never fight each other: they team up**, like in the films. When one goes into a fight, every T. rex within 48 blocks that isn't busy joins it. When one is attacked, the others come running and it roars the call. Pack-mates share sight, so a T. rex running in from afar keeps tracking the enemy while any of the others can see it. A hunt for an animal is only joined by those that are hungry themselves. An unbonded male and female that meet sometimes court and pair up. |
| Camouflage | **None.** No chameleon skin and no "pretend to give up" ambush: it stalks in the open, and when it loses its quarry it searches for it. |
| Attacks | The strongest bite (16 damage), headbutt, stomp and tail swing. Its arms are too short for the Indominus' claw swipe. |
| Size | About 4.5 blocks tall (a bit smaller than the Indominus) and as broad; **females are 6 % bigger**. 140 HP, 7 armour (+3 toughness), slightly slower. All stats configurable. |
| Sexes | Every T. rex is **male or female**. A breeding pair (natural courtship or fed by a player) must be a male and a female. Eggs hatch chicks of random sex. |
| Lab formula | **Dilophosaurus + Ravager + Chicken** (stage 2: hatch a Dilophosaurus first) |

**Variants (from the reference sheet):**
- **Classic:** brown with dark stripes.
- **Bite Marked:** darker grey-brown with healed tooth-rake scars on the neck, flanks, snout, skull and tail.
- **Feathered:** rufous, with a shaggy proto-feather coat: a mane on the neck and shoulders, plumes down the back, a fringe along the tail and tufts on the arms. The feathers raise like hackles when it roars or threatens. Common in cold biomes (`#prehistoricreborn:tyrannosaurus_variant/feathered`), rare elsewhere.
- **Adult Male:** dark, with bold black stripes (males only).
- **Adult Female:** lighter and sandy (females only).
- **Juvenile:** every hatchling wears a spotted juvenile coat until it grows up into its variant.

**Model:** 614 parts, with the same rig as the Indominus, so every animation carries over:
- **Head:** a massive, deep, box-shaped skull that is broad at the back, with forward-set eyes, lacrimal horns, cheek bosses, nasal bumps and 38 thick teeth.
- **Body:** a short, thick S-shaped neck, a barrel chest, heavier legs and a thicker tail held straight.
- **Arms and back:** tiny two-fingered arms, and rows of low bony scutes instead of spikes.
- **Textures:** 2048 × 1792 HD, with a faint amber eye-shine instead of the Indominus' glowing eyes.

**Sounds:** complete T. rex recordings from the sound library (two roars, the three idle growls and two bites)
together with the T.Rex-Sounds pack (the other roars, hurt and death sounds, snarls, rumbles, hatchling squeaks):
- 4 roars, 3 growls (ambient), 3 hurt sounds and 1 death sound
- 3 bites, 2 snarls and 2 low rumbles
- 2 hatchling squeaks
- Its own heavy footsteps (the stomp recordings, a little deeper than the Indominus'); the heartbeat is the Indominus'.

**Pictures:** [`docs/images/tyrannosaurus_rex/`](docs/images/tyrannosaurus_rex) (three-quarter, side, front and head views, every skin in `variants/`).

**Config:** a `[tyrannosaurus_rex]` section in `prehistoricreborn-common.toml` sets `attackPlayers`, `attackVillagers`, `naturalBreeding`, `maxHealth`, `attackDamage` and `armor`.

**Logs:** T. rex lines read `T.rex#412[feathered F adult clan:3f9a ...]`, where F or M is the sex.

### Giganotosaurus

The apex predator of *Jurassic World Dominion* (2022) and the **biggest land carnivore in the mod**. A
carcharodontosaurid: longer than a T. rex but leaner, with a **long, low, narrow skull** (eyes on the sides), rough
bony bosses over the eyes, a squared-off chin, a mouthful of **thin, blade-like (ziphodont) teeth**, three-fingered
arms, a long tail and the film's "spiky things" - rows of **pointed bony spikes** down the neck, back, hips and tail.
It runs on the same senses and AI as the others (the T. rex rig, so every animation carries over), plus:

| | |
|---|---|
| Body | ~18 blocks from snout to tail tip, ~6 blocks to the top of the head, 165 health, armor 6, bite 15. A little faster than the T. rex (0.32); its bite is weaker than the T. rex's crushing one, but it bleeds. |
| Temperament | A **natural predator** (it does not kill everything it sees) but the **most aggressive** one. Players and villagers: on sight. **Every big dinosaur** it sees is a rival - hungry or not, it "kills for dominance". **Territorial**: any big creature (horse-sized or more: horses, camels, golems, ravagers...) within 24 blocks is driven off, hungry or not. Animals and small dinosaurs when it wants food; monsters and other mods' mobs only if they attack it. |
| Arch-rival of the T. rex | It **goes looking for any T. rex within 64 blocks** and opens the fight with a **dominance roar** - the T. rex **roars back** and takes up the challenge (Dominion's fights; the prologue's ancient kill). |
| Dominance | Two strange Giganotosaurus fight, but not to the death: the one that drops below 40 % **submits and slinks off**, and the winner roars and lets it go. |
| The slashing bite | Its blade-like teeth slice flesh instead of crushing bone: every bite leaves a **Laceration** (bleeding) that **deepens with each bite** (level I to III, bleeding faster each time, and it can kill). **Milk** stops it. |
| The body slam | It **shoulders into big rivals** (they stagger) and now and then **shoves people aside** (as it flattened Rexy in the Biosyn facility). |
| The stomp | Its stomp **shakes the ground**: everything standing close by is **jolted off its feet and slowed**, with a burst of dust. |
| Smell | It **tracks by scent** (big olfactory bulbs; in *Chaos Theory* it tracked the Nublar Six): it follows a quarry it can no longer see, and smells a **bleeding** quarry (or one carrying raw meat) from twice as far. Hungry, it smells a kill another predator is feeding on and comes to **steal** it (it took the Therizinosaurus' kill). |
| The flare | A **firework rocket** within 48 blocks draws it off its quarry (Kayla's flare). |
| Its weak spot | A hard hit on the **head** (the eyes, the snout - Claire's taser, Owen's knife) makes it **rear back**. |
| Stubborn | It only breaks off a fight to heal below 25 % health. |
| Sexes | Male and female; well-fed adults pair up and lay big off-white eggs blotched with grey-green and rust. Never tamed. Lab formula: **T. rex + Ravager + Polar Bear**. |
| Colours | **Dominion** (the film's grey-green with dark stripes, a pale belly, yellow eyes and the battle scars down its face, the "Joker" scar torn to the gum), **Patagonia** (rust-ochre with dark brown bands), **Ash** (pale ash-grey with charcoal blotches) and **Umber** (dark chocolate brown, amber eyes). A hatchling takes a parent's colours. |

**Sounds:** the Giganotosaurus recordings from the sound library (`tools/sound_library/dinosaurs/giganotosaurus/`):
its roars, the threat snarl, growls and rumbles, hurt and death cries, a hatchling's squeaks; heavy footsteps made from
the shared stomp recordings.

**Pictures:** [`docs/images/giganotosaurus/`](docs/images/giganotosaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[giganotosaurus]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `territorial`, `rivalry`, `laceration`, `scentTracking`, `stompShockwave`, `flareDistraction`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "ROARS a challenge at …", "ANSWERS the challenge of …", "goes looking for its rival …", "smells the kill of … and comes to STEAL it", "SLAMS into …", "LACERATES …", "SUBMITS to … - the dominance fight is over", "is hit in the FACE - rears back", "abandons … - the FLARE draws it away", "picks up the SCENT of …".

### Spinosaurus

The great sail-backed river hunter: the villain of *Jurassic Park III* (2001), which beat the T. rex and stalked the
survivors through the river, and the fish-eater of the Kem Kem beds of North Africa, whose fossils show a swimmer with
dense bones and a paddle-like tail. Its own model on the T. rex's rig (so every animation carries over): a **long, low
crocodile skull** with a rosette of big teeth at the tip and a notch behind it, nostrils set far back, a small bony
crest before the eyes and straight conical teeth; a long neck; the **sail** of neural spines (tallest over the middle
of the back, a membrane between bony rods that stand proud of it); **big, robust arms with a huge hooked thumb claw**;
a long, deep tail with a low fin of spines along the top and a keel underneath. It runs on the same senses and AI as
the others, plus:

| | |
|---|---|
| Body | **Longer than the T. rex, a little lighter**: ~16 blocks from snout to tail tip, ~5.7 blocks to the top of the sail; 150 health, 15 bite damage, 6 armour (+2 toughness), a little slower on land. All configurable. |
| Temperament | **A natural predator**, like the T. rex: players and villagers on sight (configurable), animals, small dinosaurs, **fish and squid** whenever it wants food; anything else only if it attacks it. Other big dinosaurs are left alone unless they start the fight. |
| The rivalry | **It hunts down every T. rex.** An adult T. rex within 48 blocks that it hears, scents or sees is sought out and fought - it squares up and bellows a challenge first (config `rexRivalry`). A beaten rex, down to a quarter of its health, gets the film's finisher: the jaws close on its neck and **snap** it. (Beware: the T. rex calls the others for help.) |
| A swimmer | It swims nearly as fast as it walks and **holds its breath about two minutes**; unlike the others it is in no hurry to leave the water. By day it walks to **rivers and lakes** within 24 blocks and **stalks along the banks**, wading and swimming from one stretch to the next. It drinks as it swims. |
| The ambush from the water | In deep water it **sinks low** - only the sail showing above the surface - and **lies in wait** for up to a minute (longer when hungry), turning its head slowly to watch the bank. Spot it? Back off. Whatever it sees there, it **creeps closer along the bottom**, then **bursts out of the water** in a lunge (3 to 11 blocks, a splash and a roar): x1.3 damage and a moment of slowness (config `waterAmbush`). |
| Fishing | Hungry, it **catches fish and squid** - in the water with them or from the bank - and swallows them on the spot (config `fishing`). |
| Claws | Unlike the T. rex it uses its arms: a **claw swipe** that **pins** smaller prey (slowness) as well as the bite, stomp and tail swing. |
| Sexes | Male and female. Well-fed adults pair up and lay big sandy-ochre, rust-blotched eggs; a stranger of its own kind is a territorial rival, as for the Indominus. Lab formula: **Baryonyx + Ravager + Axolotl** (stage 2: hatch a Baryonyx first). |
| Colours | **Isla Sorna** (the film: grey-brown with a rust-red, dark-barred sail), **Kem Kem** (sandy ochre, an ochre sail barred dark brown), **Nile** (dark olive like a Nile crocodile, an olive sail with pale yellow bars and spots) and **Crimson** (dark slate with a scarlet, black-rimmed display sail). A hatchling takes a parent's colours; Jade shows the colours and whether it is lying in wait. |

**Sounds:** the Spinosaurus recordings from the sound library (`tools/sound_library/dinosaurs/spinosaurus/`),
whole: two roars, the challenge call (for a T. rex), four idle rumbles, the threat snarl, a low breath (while it lies in
wait), two bites, three hurt cries and the death cry; the hatchling's chirps are its idle calls pitched up; heavy
footsteps from the shared stomp recordings, a little deeper than the T. rex's.

**Pictures:** [`docs/images/spinosaurus/`](docs/images/spinosaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[spinosaurus]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `rexRivalry`, `waterAmbush`, `fishing`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "CHALLENGES its rival …", "scents its rival … at … - CHARGES toward it", "goes for the NECK of …", "SNAPS THE NECK of …", "SINKS LOW in the water and lies in wait", "comes up out of its ambush", "BURSTS OUT OF THE WATER at … (N blocks, from its ambush)", "catches and swallows …".

### Baryonyx

The fish-eating spinosaurid ("heavy claw"), a natural predator about two thirds the length of the T. rex. A long, low
**crocodile snout** with a spoon-shaped rosette at the tip, the nostrils set far back and a small crest on the nose,
full of small conical teeth; a long, fairly straight neck; strong arms with a **huge hooked thumb claw**; and rows of
low keeled scutes down its back, like the films' armoured, crocodile-like Baryonyx. It runs on the same senses and AI
as the others (and the shared big-theropod rig, so every animation carries over), plus:

| | |
|---|---|
| Body | Hips about 2.4 blocks up, ~11 blocks from snout to tail tip, 90 health, 11 bite damage, armour 6. Quick on land (0.34). The long head, neck and tail have their own hitboxes. |
| Fishing | Real Baryonyx had fish scales in its stomach. Hungry (and now and then just peckish), it looks for fish within 20 blocks, **wades into the river or lake**, holds still over the water and **gaffs a fish out with its thumb claw**, holds it up in its jaws, shakes it and **swallows it** (a meal: it heals). A pufferfish makes it sick. Feed one **raw cod, salmon or tropical fish** by hand. (The fishing is a shared component, `entity/RiverFishing`, that the Suchomimus uses too, in its own style.) |
| In the water | It swims and wades nearly as fast as it walks and holds its breath a long time, and it **hunts what swims**: a player or a mob in the water is not out of its reach. |
| The hook claw | Its claw swipe reaches further and lower than other theropods' and **hooks its victim**: dragged in toward its jaws and slowed for a moment. |
| Fire doesn't stop it | As in *Fallen Kingdom*, where one stalked Claire and Franklin through the bunker with lava pouring in: **fire, lava, sparks and burning** do a quarter of the damage and never make it flinch or retreat, it walks through fire after its quarry (never into lava), a fire on its hide soon goes out, and it **sees well in the dark**. |
| The sibling pack | As in *Camp Cretaceous* (Limbo, Chaos and Grim): Baryonyx that **grow up together** - hatchlings raised side by side, and a pair with their young - are a pack for life. One that finds prey or is attacked **calls**, and its packmates within 48 blocks come and join the fight; the pack shares what each of them sees. |
| Revenge | Kill one of a pack and the others within 96 blocks **track the killer down by scent**, wherever it goes, for five minutes - until it is dead. Jade shows who they are hunting. |
| Temperament | A natural predator: it hunts animals and fish when it is hungry, fights back when attacked, and goes for people (config). It never fights another Baryonyx; strangers just don't hunt together. |
| Sexes | Male and female. Well-fed adults pair up and lay dull olive-grey, speckled eggs. |
| Colours | **Fallen Kingdom** (the film's look: drab grey, a greyish-black back flecked with turquoise, a cream belly and turquoise round the eyes), **Riverine** (olive green with dark bands and a rust-red patch round each eye), **Sandbar** (pale sand with grey-brown saddles and a dark band through the eye) and **Umber** (dark mud-brown with rusty bands). A hatchling takes a parent's colours. |
| Getting one | Lab formula: **Chicken + Salmon + Turtle**. |

**Sounds:** the Baryonyx recordings from the sound library (`tools/sound_library/dinosaurs/baryonyx/`), used
whole: its idle rumbles, roars, the pack call and the mate call, the threat growl, hurt and death cries (its snaps are
its threat and a hurt cry, shorter and higher); heavy footsteps made from the shared stomp recordings.

**Pictures:** [`docs/images/baryonyx/`](docs/images/baryonyx) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[baryonyx]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `fishing`, `siblingPack`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "goes FISHING for …", "HOOKS … out of the water with its thumb claw", "swallows its fish", "swallowed a PUFFERFISH", "HOOKS … with its thumb claw", "CALLS its pack against …", "answers the call of …", "swears REVENGE on … for its packmate", "its packmate is avenged", "grow up together: siblings (one pack)".

### Suchomimus

The "crocodile mimic" - a big fish-eating spinosaurid from the Elrhaz Formation of Niger (the river deltas of the Early
Cretaceous, about 120 million years ago), seen in *Jurassic World: Chaos Theory*, the *Jurassic World Evolution* games
and *Jurassic World: The Exhibition*. **Longer than the Baryonyx, smaller than the Spinosaurus**, with a **very long,
low crocodile snout** - the tip hooked down over the lower jaw in a spoon-shaped rosette - full of about **a hundred
hooked, backward-curving teeth**, the nostrils set far back, powerful arms with a **huge sickle-shaped thumb claw**,
and a **low ridge** of tall spines along its back, highest over the hips. It runs on the same senses and AI as the
others (and the shared T. rex rig, so every animation carries over), plus:

| | |
|---|---|
| Body | Hips about 2.7 blocks up, ~12 blocks from snout to tail tip (the Baryonyx ~11, the Spinosaurus ~16), 110 health, bite 12, armor 5, speed 0.32. Head, neck and tail have their own hitboxes. |
| Fishing | Hungry (and now and then just peckish), it looks for fish within 24 blocks, **wades in** and **stands motionless over the water like a heron** - then **snaps the fish out sideways with its long jaws**, holds it up, shakes it and swallows it (a pufferfish makes it sick). It uses the Baryonyx' fishing (`entity/RiverFishing` + `ai/RiverFishingGoal`, a shared component) in its own style. Feed it raw fish by hand. Config `fishing`. |
| The water's edge | By day, with nothing better to do, it walks to the **shallows at the bank** of a river or lake (water one or two blocks deep over a firm bottom, with land beside it), wades in and **stands still, watching the bank**, for half a minute to a minute and a half (longer when it is hungry). Config `waterSnap`. |
| The crocodile snap | Standing in the water (or at its edge), anything it hunts that **comes down to the water** - an animal on the bank, a player wading in - gets a **sudden surge and a sideways snap** of the jaws from 2.5 to 8 blocks away: a **harder bite (x1.35)** that **grips and drags** its victim toward the water - **under** it, if it is already in it - and holds it slowed for a moment. Config `waterSnap`. |
| A swimmer | It swims and wades nearly as fast as it walks, holds its breath a long time, **doesn't hurry out of the water** like the others, and reaches what swims - you included. |
| The thumb claws | Its claw swipes leave a **bleeding Laceration** that deepens with every slash (milk cures it). Config `thumbClaws`. |
| Food | Fish first; vanilla animals, the small dinosaurs and the calves of the big plant-eaters when it is hungry. |
| Rivals | The other big predators are its rivals - **the Baryonyx** above all: they fish the same rivers. But it **gives way to a Spinosaurus**: one coming within 14 blocks and it **lowers its head and backs off**, leaving the river to it (fishing put off for half a minute); bitten by one, it runs. It fights a Spinosaurus only when **cornered** - attacked and too hurt to get away. The **Ceratosaurus** keeps away from it in turn. Config `givesWayToSpinosaurus`. |
| Temperament | A natural predator: it hunts when it is hungry, fights back when attacked, and goes for people (config). It **never fights its own kind** - they share the river. |
| Sexes | Male and female. A well-fed pair lays sandy eggs blotched olive-brown, like river-bank pebbles. Lab formula: **Baryonyx + Cod + Frog**. Never tamed. |
| Colours | **Chaos Theory** (the series' animal: orange with dark leopard-like rosettes, a lime-green belly, glossy black feet and red-orange eyes), **Tenere** (sandy ochre with brown bands and a dark band through the eye, like a heron), **Delta** (olive green mottled darker, like the crocodiles of its rivers) and **Slate** (dark blue-grey barred with yellow). The back ridge takes each scheme's own colours. A hatchling takes a parent's colours. |

**Sounds:** the Suchomimus recordings from the sound library (`tools/sound_library/dinosaurs/suchomimus/`): its
rumbles, roar, mate call, hurt and death cries, used whole; its growls are its lower calls a little deeper and the start
of its roar; the snaps are the first moments of its hurt cry, a call and its roar, pitched up; heavy footsteps made
from the shared stomp recordings.

**Pictures:** [`docs/images/suchomimus/`](docs/images/suchomimus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[suchomimus]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `fishing`, `waterSnap`, `thumbClaws`, `givesWayToSpinosaurus`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "goes FISHING for …", "SNAPS … out of the water with its long jaws", "swallows its fish", "heads for the shallows at …", "stands in the shallows, watching the bank", "SNAPS from the water's edge at …", "DRAGS … toward the water" / "under the water", "GIVES WAY to … - backs off", "RUNS from …".

### Allosaurus

The apex hunter of the Late Jurassic (the Morrison Formation of North America) - the Allosaurus of *Jurassic World:
Fallen Kingdom* and the short film *Battle at Big Rock*, of *Walking with Dinosaurs*' "Big Al", and of
palaeontology. Leaner and lighter than a T. rex, with a long, fairly narrow skull carrying the Allosaurus' trademarks:
a **triangular, rust-red lacrimal horn** in front of each eye and a pair of low, rough **nasal ridges** down the snout;
a mouthful of thin, serrated, blade-like teeth; an S-curved muscular neck; **long arms with three big hooked claws**
(the hands held palms-in, as the real animal held them); long legs and a low row of small bony scutes down the neck,
back and tail. It runs on the same senses and AI as the others (and the T. rex rig, so every animation carries over),
plus:

| | |
|---|---|
| Body | Hips about 2.2 blocks up, ~11 blocks from snout to tail tip (a T. rex is 14.5), 110 health, bite 12, armor 5, speed 0.34. It rakes with its claws as well as biting, stomping and swinging its tail. |
| The hatchet bite | As palaeontologists think it killed (and as *Walking with Dinosaurs* shows): it **stops and gapes its jaws impossibly wide**, then **lunges and drives the upper jaw down like an axe** - 1.5x its bite, and the wound **keeps bleeding** (the Giganotosaurus' **Laceration**, deeper with every hatchet bite, up to III; milk cures it). Config `hatchetBite`. |
| Bleed and wait | After a hatchet bite on something bigger than itself it **backs off and shadows its wounded quarry** 11 to 20 blocks away, following the **blood trail** by scent (up to 40 blocks), until the bleeding has worn it down - then it **goes back in**. |
| Loose groups | Allosaurus **never fight their own kind on sight** (they only fight back). When one starts a hunt or a fight, **others nearby may join** - each for its own reasons: a big meal draws the hungry ones and most others, a fight about half of them, a small meal only the hungry ones - and those chasing the same quarry **share what they see**. They **squabble over a kill**: the weaker one backs off. Config `groupHunting`. |
| Hunting giants | **Big plant-eaters** (sauropods, stegosaurs, hadrosaurs, the big horned dinosaurs, any other mod's of the same names) and the biggest animals are prey **only for a group** - or for a lone one whose quarry is already bleeding or badly hurt. The **young** of any big plant-eater are always fair game when it is hungry (*Battle at Big Rock*'s Nasutoceratops calf). |
| The camp raid | *Battle at Big Rock*: hungry at night, it **smells a camp** - a lit campfire with people round it, up to 48 blocks away - and **comes crashing in** (it wakes for it). Config `campRaids`. |
| It knows when to give up | Also from the short film: **a bolt or arrow in the face**, or **a real beating** (a quarter of its health in a few seconds, from you or from a parent defending its young), and it **breaks off and slinks back into the forest**, leaving that one alone for two minutes. |
| The stampede | *Fallen Kingdom*: **burnt or caught in an explosion** it bolts in panic, and **every Allosaurus near it stampedes too**. Config `stampede`. |
| Big Al's limp | Badly hurt (below 30 %), it **limps** (a quarter slower) until it has healed past half its health. |
| Rivals | The Carnotaurus, the Ceratosaurus and Torvosaurus of its own world, and (as for every big predator) the other big carnivores. It hunts animals and smaller dinosaurs when it is hungry, players and villagers on sight (config), and fights back when attacked. |
| Sexes | Male and female. A well-fed pair lays big, chalky off-white eggs speckled brown. Lab formula: **Chicken + Wolf + Hoglin**. |
| Colours | **Fallen Kingdom** (the film look: dusky brown with dark tiger bands, a pale belly, rust-red horns), **Big Rock** (the short film's darker, scarred animal: charcoal-brown, blood-red horns and face), **Morrison** (ochre with brown rosettes) and **Fern** (olive green with slate bands). A hatchling takes a parent's colours. |

**Sounds:** the Allosaurus recordings from the sound library (`tools/sound_library/dinosaurs/allosaurus/`):
its growls, roars, the mate call (rallying the others), the threat hiss (the gape), the separate snarls of its fight
recording (attacks), hurt and death cries; heavy footsteps made from the shared stomp recordings.

**Pictures:** [`docs/images/allosaurus/`](docs/images/allosaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[allosaurus]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `hatchetBite`, `groupHunting`, `campRaids`, `stampede`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "GAPES its jaws for the hatchet bite at …", "HATCHET BITE on …", "backs off to let … BLEED", "goes back in on … (it has bled long enough)", "joins … against …", "squabbles over the kill with … - … backs off", "smells the camp at …", "GIVES UP on … (shot in the face / takes a beating) - slinks away", "STAMPEDES away from …", "is badly hurt - it LIMPS".

### Carnotaurus

The horned "meat-eating bull" of Late Cretaceous Patagonia - the charging hunter of *Jurassic World: Fallen Kingdom*
and *Camp Cretaceous* ("Toro"), with the chameleon skin of Michael Crichton's *The Lost World*. A short, deep
**bulldog skull** with two thick **bull horns** over the eyes, a long, strong neck, **absurdly tiny arms** (four little
nubs for fingers), long runner's legs and rows of big **conical feature scales** down its neck, flanks and tail, as in
the skin impressions of the real fossil. It runs on the same senses and AI as the others (and the T. rex rig, so every
animation carries over), plus:

| | |
|---|---|
| Body | Hips about 2 blocks up, ~10 blocks from snout to tail tip (a T. rex is 14.5), 90 health, bite 11, armor 5. One of the fastest big hunters (0.35), but it **turns badly at speed**: its turn rate drops to about two thirds at a run and half in a charge. No claw swipe (those arms!). |
| The bull charge | Squared up to its quarry 6 to 24 blocks away, it **snorts and paws the ground, then charges head-down in a straight line** at a sprinting player's speed, bending its line only a little. Weak blocks in its way (glass, fences, doors) are smashed. The **horns** strike for 1.8x its bite, **throw** what they hit and leave it **dazed** (slowness; nausea for a player); anything else in its path is knocked aside. **Sidestep at the last moment** and it thunders past, skids and has to swing round; charge it into a stone wall and it **slams into it and staggers**. In close it also rams with its horns (1.3x) and bites, stomps and swings its tail. |
| Chameleon skin | As in *The Lost World*: it **blends into its surroundings** (the Indominus' chromatophore skin, on its own model) while it stalks and while it lies in wait outside where you hid, and **at night it vanishes where it stands**. Only its **breathing** gives it away. The colour change lags: **shine a light on it** (a torch, lantern or any bright light in your hand, looking at it, in the dark) and the skin flickers wildly - its cover blown, **it breaks off and slinks away**. Config `camouflage`. |
| Hunting pairs | A male and a female that meet **pair up for life**. When one finds prey or is attacked, its **partner (and their grown young) come** and they share what each of them sees. Config `pairHunting`. |
| Horn contests | Rivals of its own kind **fight with head-butts**; the loser **yields** (it submits and accepts the winner's territory) instead of fighting to the death. |
| The T. rex | As in *Fallen Kingdom*, a Carnotaurus and a T. rex **always fight** when they meet. |
| Habits | Hunts at **dusk and by night** (it sees well in the dark) and sleeps through the middle of the day. **Relentless**: close behind its quarry (14 blocks) it follows the scent even out of sight. It hunts animals and smaller dinosaurs when it is hungry, players and villagers on sight (config), and fights back when attacked. |
| Sexes | Male and female. A well-fed pair lays big, rough, sandy-cream eggs blotched rust-brown. Lab formula: **Chicken + Goat + Wolf**. |
| Colours | **Toro** (the film look: rust red with near-black bands), **Pampas** (sandy ochre with brown rosettes), **Dusk** (slate grey, near-black bands, yellow-green eyes) and **Marsh** (olive green with dark bands). A hatchling takes a parent's colours. |

**Sounds:** the Carnotaurus recordings from the sound library (`tools/sound_library/dinosaurs/carnotaurus/`):
its grunts, roars, the mate call (calling its partner), the threat snort, the separate snarls of its fight recording
(attacks), hurt and death cries and the soft breathing that betrays it when it is hidden; heavy footsteps made from
the shared stomp recordings.

**Pictures:** [`docs/images/carnotaurus/`](docs/images/carnotaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[carnotaurus]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `camouflage`, `pairHunting`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "squares up to CHARGE …", "CHARGES …", "RAMS … with its horns", "charge MISSES … - thunders past and skids", "charges into a WALL - staggers, dazed", "caught in …'s light - the skin flickers, it breaks off and slinks away", "PAIRS UP with … - a hunting pair", "joins its partner … against …", "YIELDS the horn contest to …".

### Ceratosaurus

The horned hunter of the Late Jurassic rivers (the Morrison Formation of North America and Lourinha in Portugal) - the
Ceratosaurus that skulks along the riverbank in *Jurassic Park III*, runs in the *Fallen Kingdom* stampede, and
hunts and drinks at the watering hole in *Camp Cretaceous*. Smaller than the Allosaurus it lived beside, with a big,
deep skull carrying its trademarks: a **tall, blade-like nasal horn** on the snout and a **rounded hornlet over each
eye**; **enormous blade teeth** (the longest for its skull of any theropod - they reach down past the lower jaw when
the mouth is shut); stubby **four-fingered arms**; a single row of **bony osteoderms** down the neck, back and tail (the
only big theropod known to have them); and a deep, flat-sided, crocodile-like tail - it was a strong swimmer that
hunted fish and crocodiles. It runs on the same senses and AI as the others (and the T. rex rig, so every animation
carries over), plus:

| | |
|---|---|
| Body | Hips about 1.9 blocks up, ~9 blocks from snout to tail tip (an Allosaurus is 11), 85 health, bite 10, armor 6, speed 0.35. Swims nearly as fast as it walks and holds its breath a long time. |
| The water ambush | Hungry, it **slips into a river or lake two blocks deep and lies low**, only its eyes and horn above the water, silent but for its breathing. An animal, villager or player that comes **to the bank or into the water** within 11 blocks gets an **explosive lunge** in a burst of spray - and its **first bite out of the water strikes 1.5x**. Config `waterAmbush`. |
| Fishing | Hungry (or now and then just peckish), it swims after **fish and squid** and snaps them up (a pufferfish poisons it). Feed it raw fish by hand. It goes after players and mobs in the water. Config `fishing`. |
| The blade teeth | Its bites often leave a **bleeding Laceration** (up to II; milk cures it) - every ambush bite does. Config `bladeTeeth`. |
| The osteoderms | The bony plates down its back take **a quarter off blows from behind and from above** (arrows from a height too). Config `osteoderms`. |
| Rival of the Allosaurus | It **tosses its nasal horn** at a rival before a fight. The **Allosaurus** (and the Torvosaurus) are its rivals; a hungry Ceratosaurus **challenges a feeding Allosaurus for its kill** - but sizes it up and **backs down from a stronger one**. Config `rivalry`. Ceratosaurus never fight their own kind on sight. |
| Afraid of the Spinosaurus | *Jurassic Park III*: it smells the Spinosaurus on the riverbank and quietly leaves. A **Spinosaurus** (or the **Scorpios rex** that killed one in *Camp Cretaceous*) seen within 32 blocks or smelled within 16, and it **slinks away** and won't hunt for a while. Config `fearsSpinosaurus`. |
| Lava stops it | *Fallen Kingdom*: it comes for the paralysed Owen - and the lava drives it off. It **never goes near lava**: a quarry standing within 3 blocks of lava is left alone, and lava near it makes it back away. Config `fearsLava`. |
| The stampede | *Fallen Kingdom*: **burnt or caught in an explosion** it bolts, and **every Ceratosaurus near it stampedes too**. Config `stampede`. |
| Calm when fed | *Camp Cretaceous*: it ignored the campers and drank beside the herbivores. Only with `[aggression]` `carnivoresAttackPlayers` off: a **fed** Ceratosaurus **leaves players alone** unless they attack it, and a curious one **comes over to sniff at you**. Hungry, it hunts like any predator. Config `calmWhenFed`. |
| Sexes | Male and female. A well-fed pair lays pale grey-green eggs blotched with olive. Lab formula: **Chicken + Fox + Hoglin**. Never tamed. |
| Colours | **Fallen Kingdom** (the film look: charcoal grey with black bands, flame-orange horns, brow and osteoderms), **Camp Cretaceous** (the series' animal: a blood-red head, a mustard-yellow body barred black), **Riverbank** (olive brown with dark bands) and **Lourinha** (sandy ochre with dark rosettes). A hatchling takes a parent's colours. |

**Sounds:** the Ceratosaurus recordings from the sound library (`tools/sound_library/dinosaurs/ceratosaurus/`):
its growls, roars, calls, threat snarls (the horn display), its breathing (lying in wait in the water), hurt and death
cries; the snaps are the first moments of its threat calls and a roar, a little higher; heavy footsteps made from the
shared stomp recordings.

**Pictures:** [`docs/images/ceratosaurus/`](docs/images/ceratosaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[ceratosaurus]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `waterAmbush`, `fishing`, `bladeTeeth`, `osteoderms`, `rivalry`, `fearsSpinosaurus`, `fearsLava`, `stampede`, `calmWhenFed`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "slips into the water at … to lie in wait", "LUNGES out of the water at …", "AMBUSH BITE on …", "goes FISHING for …", "snaps up …", "tosses its horn at its rival …", "CHALLENGES … for its kill", "sizes up … at its kill - and backs down", "sees / smells … - it slinks away", "won't go near the lava by … - it gives up", "STAMPEDES away from …", "is curious about … - comes to sniff".

### Herrerasaurus

One of the very first dinosaurs - from the Ischigualasto Formation ("the Valley of the Moon") of Argentina, about 231
million years ago, in the Late Triassic - and one of InGen's animals: the red, striped pack hunters of *Jurassic Park:
The Game* and a carnivore of the *Jurassic World Evolution* games. A lean, agile hunter, **bigger than a raptor but
smaller than an Allosaurus**, with a **long, low, narrow skull** without horns or crests, a slender lower jaw with a
**flexible joint half way along it** (the intramandibular joint, which let the jaw flex round struggling prey), small
recurved serrated teeth, **long grasping arms** with a big hand and **three long fingers with hooked claws**, long
runner's legs and a long, stiff tail. It runs on the same senses and AI as the others (and the shared T. rex rig, so
every animation carries over), plus:

| | |
|---|---|
| Body | Hips about 1.4 blocks up, ~7 blocks from snout to tail tip (a Velociraptor is ~5, a Ceratosaurus 9), 50 health, bite 7, armor 3, speed 0.37 - a fast, light runner. It hops up onto ledges and drops from a height without harm. |
| The ambush from cover | Hungry, it **slips into thick cover** - a forest, tall undergrowth - or, **at night, any dark place**, **crouches low** and waits in silence (for one to two minutes). Whatever comes within 12 blocks gets a **burst out of hiding and a pounce**, and its **first bite strikes 1.5x**. Config `coverAmbush`. |
| The pounce | It **leaps at its quarry** from 3 to 9 blocks away across open ground - and **up onto the ledge** you climbed to (up to 3 blocks). It lands with its hands and jaws (1.3x) and bowls the quarry over. Config `pounce`. |
| The jaw grip | A bite or pounce that lands on something **its size or smaller** (a player, a villager, a sheep, a raptor...) **clamps on**: the prey is **pinned** in front of its jaws and **bitten again and again** for up to four seconds, then torn at. **Hit it hard (6 damage) to break free**; a heavy blow from anything else makes it let go too. Config `jawGrip`. |
| The hand claws | Its claw rakes often leave a **bleeding Laceration** (milk cures it). Config `handClaws`. |
| A night hunter | Big eyes for the dark: **darkness hides you much less** from it than from the other hunters. It **rests through the middle of the day** and hunts from dusk to dawn, **silently** - only its call carries through the forest at night. Config `nightHunter`. |
| Tough on prey | Hungry, it takes vanilla animals, the small dinosaurs (compys, Oviraptors, raptors) and **plant-eaters up to its own size** - a **Gallimimus**, the calves of the big ones. |
| A loner | It **hunts alone** and never shares a kill. Two strangers of its kind fight - **until one gives in** and slinks off (a famous Herrerasaurus skull carries the bite marks of another). The **big predators hunt it**, and one coming for it sends it running. Config `solitary`. |
| Sexes | Male and female. A well-fed pair lays creamy eggs freckled rust-brown. Lab formula: **Chicken + Fox + Cat**. Never tamed. |
| Colours | **Telltale** (the game's animal: bright red with dark red stripes, yellow patches and a white underbelly), **Ischigualasto** (dusty ochre with brown bands and a dark mask through the eye), **Woodland** (dark olive-green mottled black, for hunting from cover) and **Nightstalker** (charcoal slate, a pale grey belly and bright eye-shine). A hatchling takes a parent's colours. |

**Sounds:** the Herrerasaurus recordings from the sound library (`tools/sound_library/dinosaurs/herrerasaurus/`):
its growls, roars, its call, its threat snarl, hurt and death cries; the snaps are the first moments of its threat call
and roars, a little higher; light, quick footsteps (walking and running) made from the shared stomp recordings.

**Pictures:** [`docs/images/herrerasaurus/`](docs/images/herrerasaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[herrerasaurus]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `pounce`, `jawGrip`, `handClaws`, `coverAmbush`, `nightHunter`, `solitary`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "slips into cover at … to lie in wait", "BURSTS out of cover at …", "POUNCES on …", "AMBUSH BITE on …", "GRIPS … in its jaws", "tears at … and lets go", "loses its grip on …", "GIVES IN to … and slinks off", "runs from …".

### Dilophosaurus

A slender, light, crested pack hunter of the Early Jurassic, with the folding neck frill and the venom spit the films gave it. The look is this mod's own: a sandy-ochre hide with dark umber saddles over the back and tail, a cream throat and belly, the real animal's **two thin parallel crests** along the top of the head (bone-white with dark rims; they lift when it is roused), and a **neck frill** of teal-blue membrane on golden ribs with a row of pale eye-spots. It runs on the same senses and AI as the others, plus:

| | |
|---|---|
| Body | Hips about 1.2 blocks up, ~5 blocks from snout to tail tip: a long narrow head with the kinked snout of the real animal, many small sharp teeth, a long slender neck, short arms with three clawed fingers, bird-like three-toed feet and a long tapering tail. |
| The frill | **Folded** back along the neck most of the time. It **fans out round the head**, rattling, when it threatens something, when it is attacked, when it calls - and **every time it spits**. |
| Frill display | Squaring up to something at a distance, it rears up a little, head high and jaws open, **frill fanned and rattling**, with a hiss. |
| The spit | From **3 to 11 blocks** it draws its neck back, rears its head - then snaps forward and **spits a gob of black venom at the face** (it leads a moving target a little). The venom flies in a low arc trailing black droplets. A hit: **blindness, nausea, slowness and weakness** (and 1 heart of damage). A raised **shield** facing it catches the venom. Then it closes in to bite. It doesn't spit again at someone who still has venom in their eyes. |
| On your screen | Hit by the venom, you see it **splattered over your screen**: it lands with a splat, wobbles, the slimy runs **drip slowly down**, and it thins out and fades as it wears off (about 10 seconds). **Milk** washes it off. (`screenSplat` in the config turns the picture off; the effects stay.) |
| The pack | Every Dilophosaurus is pack: they never fight each other. One that finds prey gives its **call**; every other Dilophosaurus within **48 blocks** that isn't busy **calls back and joins the hunt** on the same quarry, and they share what each of them sees. Attacked, it calls for help too. |
| Habits | Curious, with hooting calls when calm; it hunts at dusk and dawn and rests through the heat of the day. Breeds and lays speckled sandy eggs. |
| Lab formula | **Frog + Llama + Chicken** (stage 1) |

**Sounds:** the voice comes from the Dilophosaurus recordings supplied for the mod (screeches, threat hisses, snaps, the pack call, hoots, yelps, a death cry), a real **spit** from the sound library, and light footsteps made from the stomp recordings.

**Pictures:** [`docs/images/dilophosaurus/`](docs/images/dilophosaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[dilophosaurus]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `spit`, `screenSplat`, `packCalls`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "FANS ITS FRILL at …", "rears back to SPIT at …", "… gets the venom in the eyes from …", "CALLS the pack against … (N answer)", "answers the call of … - joins the hunt on …".

### Velociraptor

The agile pack hunter. The design is this mod's own: **four colour schemes**, a band from behind the eye along the
neck and flank onto the tail, dark bands over the back and a pale belly, a long, narrow,
slightly upturned skull full of small backward-curved teeth, a low **crest** and **neck ruff of short quills**,
grasping three-fingered hands and the raised **sickle claw** on each foot. It runs on the same senses and AI as the
others (and the Indoraptor's raptor frame, so every animation carries over), plus:

| | |
|---|---|
| Body | Hips about 1.2 blocks up, ~4.5 blocks from snout to tail tip, 30 health. Fast (0.36), light, a long stiff tail held out straight. |
| The pack | One that finds prey **barks**; every other Velociraptor within 48 blocks **barks back and joins the hunt**, and the pack **shares what each of them sees**. Attacked, it barks for help. They never fight each other. |
| The flank | With two or more on the same quarry, **the first comes straight at it while the others run wide** to its left and right - then they all close in at once. When one comes at you head-on, watch your sides. |
| The pounce | From 3.5 to 8 blocks it **leaps, sickle claws first**, and pins what it lands on (slowness for a moment). |
| Doors | It **opens wooden doors with its claws** and follows you in (config `opensDoors`). Iron doors keep it out. |
| Sexes | Male and female, and (frog DNA) a group with no animal of the other sex can see one of them **change sex**. Well-fed adults pair up and lay pale grey-blue, brown-mottled eggs. |
| Habits | Active by day, it rests in the noon heat and sleeps at night. Lab formula: **Chicken + Wolf + Fox**. |
| Colours | **Slate** (grey with a blue band), **Fern** (olive green with black bands), **Dune** (sandy khaki with a dark slate band) and **Ember** (reddish-brown with a crimson band). A lab hatchling gets one at random; one bred from parents takes a parent's colours. |
| Imprinting | Like the raptor squad in the films, it can be **partly tamed** - and only by raising it. Be within 8 blocks when one **hatches** (or let it out of a **Hatched Egg** yourself): it **imprints** on you, its trainer. It never belongs to anyone: it is never fully tame and stays dangerous. Wild adults and feeding do nothing. |
| The Raptor Clicker | Crafted from iron, an iron nugget and a stone button. **Click**: every raptor imprinted on you within 32 blocks stops, comes to you and **watches you**, calm, and keeps near you for a while. **Sneak and click** while pointing at a creature (up to 48 blocks): they **go after it** - another dinosaur, a mob, anything. |
| Fighting for you | An imprinted raptor goes for **whatever hurts you** and **whatever you attack**. |
| Never turn your back | Close by (8 blocks) and **not watched**, it grows restless: look away for about six seconds and it may **test you - and attack**. Only a click **while you face it** calls it off; it gives up on its own after 20 seconds or if you get away. Clicking without looking does nothing to one that has turned. Jade shows who it imprinted on and when it is restless. |

**Sounds:** the Velociraptor recordings from the sound library (`tools/sound_library/dinosaurs/velociraptor/`):
its idle chirps, the pack **barks** (deeper for the alarm), hisses, snaps, hurt and death cries; light footsteps made
from the shared stomp recordings.

**Pictures:** [`docs/images/velociraptor/`](docs/images/velociraptor) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[velociraptor]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `packCalls`, `opensDoors`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "BARKS for the pack against …", "answers the bark of …", "runs WIDE to flank …", "POUNCES on …", "OPENS a door with its claws at …", "IMPRINTS on …", "goes after … for its trainer …", "TESTS its trainer … (looked away too long)", "is CALMED by the clicker", "ignores the clicker: its trainer isn't facing it".

### Compsognathus

The "compy" of *The Lost World: Jurassic Park* - one of the smallest dinosaurs, a chicken-sized hunter of the Late
Jurassic lagoon islands of Bavaria and southern France, about a metre long and most of it neck and tail. Its own model
on the shared rig, at its real size: a small, low, pointed skull with **big eyes** and small hooked teeth, a long thin
neck, a slim body, very long slender legs with three forward toes, short arms with **two big clawed fingers**, a tail
half its length, and a low row of small scales down its back. It runs on the same senses and AI as the others, plus:

| | |
|---|---|
| Body | Hips about 0.3 blocks up, ~1.2 blocks from snout to tail tip, 6 health, a 1.5 nip. Quick (0.36) and a good jumper. |
| Timid alone | A lone compy or a pair **runs from you** if you come close or rush at it, and watches you from a distance with its head cocked. |
| Bold in a pack | Three or more are bold (*The Lost World*): a **scout** - the nearest - comes up to a few blocks, chirps and **cocks its head** at you; the rest **trail you** 5-8 blocks back. Once you look like **easy prey** - **half health or less**, **asleep**, **stuck** in powder snow - or the pack is six or more, **they swarm you** (Dieter Stark). **Hurt one** and the whole pack comes for you; a lone one just bolts. |
| The beach | **Feed a wild one from your hand** (Cathy Bowman) and it **calls** - the rest of the pack comes running and **begs round your feet**. Keep holding food out with four of them there and they start **nipping**. |
| The swarm | **Quick nips** and **hops back** out of reach, **little leaps at your legs**; each other compy biting the same target makes it bolder (**+25% damage each**, up to double). |
| Venom | The **mildly venomous bite** of the novels' procompsognathids and *Camp Cretaceous*: a bitten creature is **slowed**; bitten again and again it is left **weak and dizzy** - easy prey for the pack. Config `venom`. |
| The scavenger | It eats **meat and rotten flesh** lying around, comes to **pick at a big predator's kill** once the big one has moved off it, **snaps up insects** in the grass (a little hop and a snap), and hunts **silverfish, endermites, rabbits and chicks**. |
| The magpie | Wild ones **steal shiny things** left lying around (*Dominion*, *Camp Cretaceous*) - nuggets, ingots, raw gold, gems, compasses, clocks, spyglasses... - and run off with them in their jaws. Kill it, or tame it, to get them back. Config `hoarding`. |
| Fear of the big ones | A big predator close by (or one hunting it) gets the **alarm shriek**, and the pack scatters (*Jurassic Park III*). Hungry big predators (and the Dilophosaurus) hunt it. |
| Taming and diet | **Raw chicken or rabbit** (whole small prey: its favourite, about **1 in 3**; a tamed pair fed it breeds), **other raw meat, fish and spider eyes** (about 1 in 7), **cooked meat** (rarely), **rotten flesh** (eaten gladly - it's a scavenger - but it never wins it over). |
| Fetching (pet) | Following you, it **picks up items lying around** (loot from a fight, anything left on the ground within 12 blocks) and **brings them to your feet** in its jaws; it leaves alone what lies right next to you. Hungry, it eats food instead. Config `fetch`. |
| Sentinel (pet) | A **monster** - or a dinosaur hunting you - coming for you gets an **alarm chirp**, a **warning on your screen** ("Compy chirps a warning: Zombie!") and **glows** for five seconds, so you see it through walls. Config `sentinel`. |
| The pack (pet) | Every tamed compy of yours nearby joins in whatever you fight - **a pack of them harasses your target** - and they come to each other's defence. |
| Sexes | Male and female; a pair lays a **clutch of small pale speckled eggs** in a scrape (two to four chicks). Lab formula: **Chicken + Rabbit + Silverfish**. |
| Colours | **Lost World** (the film: green with dark stripes over the back, flecked with rust, and a yellow belly), **Solnhofen** (sandy with brown rosettes), **Canjuers** (grey-brown, banded) and **Russet** (red-brown with a dark band through the eye). A hatchling takes a parent's colours. |

**Sounds:** the Compsognathus recordings (`tools/sound_library/dinosaurs/compsognathus/`): its chirps, pack
calls (and the same calls, shriller, as the alarm), the threat hiss, short snatches of its calls for the nips, hurt
squeals and the death cry. Its footsteps are the quiet step sound of whatever it scampers over.

**Pictures:** [`docs/images/compsognathus/`](docs/images/compsognathus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[compsognathus]`:** `attackPlayers`, `naturalBreeding`, `taming`, `venom`, `fetch`, `sentinel`, `hoarding`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "TAMED by …", "fed by … - calls, N more come to beg", "… and its pack mob … for the food", "(pack of N) sees … is easy prey - SWARM", "leaps at …", "warns … of …", "spots … - alarm, the pack runs", "goes to scavenge …'s kill", "snaps at an insect", "picks up …", "brings … …".

### Microraptor

The four-winged dinosaur: *Microraptor gui* of the Early Cretaceous Jehol forests of Liaoning, China (about 120 million
years ago) - a crow-sized dromaeosaur about 80 cm long, most of it tail, with **long flight feathers on its arms AND its
legs** and a frond of feathers at the tip of its stiff tail; its fossil feathers keep their colour: **glossy, iridescent
black**, like a crow's or a starling's (Li et al. 2012). One specimen has a bird in its belly, another a fish, another a
small mammal, another a lizard. Its own model on the shared rig, at its real size: a small raptor skull with **big eyes**
and the **front teeth angled forward** (a fish-grabber's), a little feather crest, a deep keeled bird-like chest, long
three-fingered arms with strongly curved climbing claws, raptor feet with the **sickle claw** held up, and a coat of
contour feathers. The flight feathers are posed in code (`client/model/MicroraptorPoser.java`): **folded** along the
flanks on the ground, **spread** in the glide - arms out, legs splayed out sideways as the **hind wings** (Xu et al.'s
four-winged glider) and the tail frond fanned into a diamond.

| | |
|---|---|
| Body | Hips about 0.19 blocks up, ~0.8 blocks from snout to tail tip, 6 health, a 1.5 bite. Quick (0.33), light: **no fall ever hurts it**. |
| The glider | It can't take off from the ground - but it never just falls: a drop of a couple of blocks and it **spreads all four wings and glides**, slow and shallow (about 2.5 blocks forward for every block down), steering where it wants to go (a few wingbeats as it launches). Mid-glide into a trunk, it **grabs on** and climbs. Config `gliding`. |
| The strike | From a tree, a ledge or a roof it **launches itself** into a glide at prey below and within reach (a hop off the branch, then a steep swoop over it) and **strikes as it lands** (x1.5 a bite). A tamed one glides down after you when you jump off something. |
| The climber | It runs **straight up tree trunks, cliffs and walls** it runs into (like a spider), and **scrambles up through the leaves** onto the canopy. At nightfall a wild one **climbs the nearest tree and roosts on top** for the night. Config `climbing`. |
| Small prey | **Fish** it snatches from the shallows (only near the surface), **frogs** (for its lizard meals), **rabbits**, **chicks**, **bats**, **silverfish** and **endermites**; it eats fish and meat lying about. |
| The magpie | Wild ones **steal shiny things** left lying around (ingots, nuggets, gems, a lantern...) and run off with them. Config `hoarding`. |
| Drawn to light | *Jurassic World Dominion*: at night a wild one goes to **lanterns, torches and lit campfires** within 10 blocks, peers and pecks at them - and now and then **knocks a lantern down**; landing on something that burns (wood, wool, leaves...), the lantern **starts a fire** (needs `mobGriefing`). Config `lanternMischief`. |
| Wary | Wild ones live in small **flocks** that keep together; one or two keep their distance from you (they run if you come close or rush at them; hold out a fish and one comes to look, head cocked) - **three or more come for you**, and any of them once you are hurt (half health) or asleep (`[aggression]`). A big predator close by gets the **alarm** and the flock scatters. Every hungry predator takes it. |
| Taming and diet | **Raw cod or salmon** (its favourite - a fossil has a fish in its belly: about **1 in 3**; a tamed pair fed it breeds), **chicken, rabbit, tropical fish and spider eyes** (about 1 in 7), **cooked** (rarely), an **egg** (a treat that never wins it over). |
| On your shoulder (pet) | Following you, it **hops up onto your shoulder** like a parrot when you stand still near it, and rides there wherever you go (one per owner). **Sneak** to put it down (it waits a while before hopping back up); it gets down by itself when you swim, sleep, ride, fly with an elytra (it lets go and glides down) or when there is a fight. Config `shoulderRiding`. |
| The parachute (pet) | **Fall with it on your shoulder** and it spreads its wings: you **glide gently down** (Slow Falling while you fall) and take **no fall damage**. Config `ownerGlide`. |
| The scout (pet) | From your shoulder (or perched up high near you) it **spots monsters you can't see** - behind walls, round corners, in the dark - within 20 blocks: a **warning chirp**, a message ("… spots something you can't see: Zombie!") and the monster **glows** for six seconds. Config `scout`. |
| Fetching (pet) | It brings you **fish** it catches (and feathers, rabbit hide) and the **shiny things** it finds. |
| Sexes | Male and female; a pair lays **two or three glossy blue-green eggs** in a little cup of twigs. Lab formula: **Chicken + Parrot + Bat**. |
| Colours | **Dominion** (the film look: jet black with a vivid **blue-violet iridescence**), **Jehol** (the colour of its fossil feathers: glossy black with a starling's **green-purple sheen** and pale spangles), **Barred** (grey-brown barred dark, like a cuckoo) and **Rufous** (chestnut with dark streaks, like a kestrel). The sheen shifts with the angle of each feather. A hatchling takes a parent's colours. |

**Sounds:** the Microraptor recordings (`tools/sound_library/dinosaurs/microraptor/`): its chirrups, calls (and
the same calls, shriller, as the alarm), the threat hiss (its attack calls, pitched down), snaps, hurt squawks and the
death cry. Its wing flutters are the Mutadon's wingbeats, pitched up and quiet; its footsteps are the step sound of
whatever it scampers over.

**Pictures:** [`docs/images/microraptor/`](docs/images/microraptor) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[microraptor]`:** `naturalBreeding`, `taming`, `gliding`, `climbing`, `shoulderRiding`, `ownerGlide`, `scout`, `hoarding`, `lanternMischief`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "TAMED by …", "spreads its wings and glides", "launches into a glide toward …", "strikes … out of its glide", "scrambles up through the leaves", "goes to roost in the tree at …", "hops up onto …'s shoulder", "hops off its owner's shoulder (…)", "spreads its wings on …'s shoulder - a gentle glide down", "spots … hidden from …", "is drawn to the light at …", "knocks down the lantern at …".

### Smilodon

The sabre-toothed cat - **not a dinosaur but a mammal**, the big cat of the Ice Age Americas: *Smilodon fatalis* of the
Rancho La Brea tar pits (thousands of them, mired with their prey) and the bigger *S. populator* of the South American
pampas; **Diego** of *Ice Age*, **Half Tooth** and his pride in *Walking with Beasts* ("Sabre Tooth"), the sabre-toothed
cats of *Prehistoric Planet: Ice Age*. Built like a bear-cat: **huge flattened sabre canines** that sit outside a bony
**flange on the chin**, a short broad skull, a jaw that gaped over 100 degrees to clear the sabres, a thick muscular
neck, **massive fore limbs** (heavier than any living cat's, to wrestle prey down), a deep chest, the back sloping down
to the hips, digitigrade legs with sheathed claws and a **short, bobbed tail**. Its own model on the shared quadruped
rig, with the cat's own poses laid on top (`SmilodonPoser`: the stalking crouch, the pounce, the pin and the sabre
stab, the wide gape, the paw cuff); it runs on the same senses and AI as the others, plus:

| | |
|---|---|
| Body | About 1.15 blocks at the shoulder, ~2.9 blocks from nose to tail tip (between a Velociraptor and a Herrerasaurus in bulk), 55 health, bite 8, armor 2, speed 0.36 - powerful rather than fast: an ambusher, not a long-distance chaser. Up onto ledges like a cat, and it lands on its feet. |
| Born in the lab | A mammal lays no eggs: the lab grows the cub as an embryo in an **embryo pod** - an artificial womb of warm amber fluid in a frosted, egg-shaped shell, the curled cub showing through. It goes through the same incubation as an egg and "hatches" (the pod splits, the cub climbs out). A breeding pair leaves a pod at its den the same way (the item is `smilodon_egg`, named "Smilodon Embryo Pod"). |
| The ambush from cover | Hungry, it **slips into cover** - tall grass, bushes, the forest edge; **a snowfield in its pale Glacier coat**; any dark place at night - **lies flat** and waits in silence. Whatever comes within 12 blocks gets a **burst from cover and a pounce**; the **first bite strikes 1.5x**. It hunts from a **low stalk**, belly to the ground. Config `coverAmbush`. |
| The pounce | It **leaps at its quarry** from 2.5 to 8 blocks away, across open ground or **up onto a ledge**, fore paws spread and jaws wide (1.2x), and bowls it over. Config `pounce`. |
| Pin, then stab | A pounce or bite on prey **up to about twice its size** (a player, a horse, a Gallimimus...) **wrestles it down and pins it** under the fore limbs (the claws dig in); after a couple of seconds comes **THE SABRE STAB** - a precise killing bite to the throat: **2.6x its bite and a deep, heavy bleeding wound** (Laceration II). **Hit it hard (8 damage) to break free first**; a heavy blow from anything else makes it let go too. Prey too heavy to drag is held where it stands. Config `pinAndStab`, `sabreBleeding`. |
| Broken sabres | The sabres were fragile - fossils show broken and worn ones. A stab into **armour (10+ armor points: a fully armoured player, an Ankylosaurus)** can **snap a sabre**: a **Half Tooth** (the stump shows on the model) stabs weaker (1.6x) and gives in to rivals sooner. Config `brokenSabres`. |
| The pride | The healed injuries in the La Brea fossils say they lived in groups that cared for their wounded. **Pridemates join each other's hunts** (a call brings them) and take on **big game together** - a horse, a camel, an **adult plant-eater up to ~3x its size**; they share what they see. They **share the kill** (the hungry and the wounded are called to it), **defend a hurt pridemate** and **guard it while it heals** (it heals as it rests near them; they groom it), and **roar together at dusk**. **Strange adult males are rivals**: they fight until one gives in and slinks off. Config `prides`, `prideHunting`, `prideCare`. |
| A big-game hunter | Hungry, it takes horses, donkeys, cows, camels, llamas, goats, sheep and pigs on its own, the **calves of the mod's plant-eaters**, the small dinosaurs, and - with its pride, or when the quarry is weak or bleeding - an adult plant-eater. The big predators hunt it in turn. |
| Cold-adapted | An Ice Age cat: in cold biomes it **heals as it rests** and its thick coat **never freezes**; the **heat of a desert, savanna or badlands day** tires it - running in the sun slows it, and it rests longer at midday. A cub born in the cold often gets the pale Glacier coat. Config `coldAdapted`. |
| Ice Age | Name one **Diego** with a name tag and it **never hunts players** (the sabre-tooth who joined the herd). |
| Sexes | Male and female (pairs breed with any adult of the other sex that is not a rival). Lab formula: **Ocelot + Wolf + Polar Bear**. Never tamed. |
| Coats | **Diego** (*Ice Age*: a warm orange-tan coat, dark brown stripes over the back, a cream muzzle, chest and belly, green eyes), **La Brea** (a plain tawny lion's coat), **Pampas** (*S. populator*, Half Tooth's pride: rich red-brown with faint dark spots and rosettes, a darker back) and **Glacier** (a thick, pale silver-cream winter coat with faint grey rosettes). A cub takes a parent's coat. Every coat has the dark backs of the ears with a pale spot, a dark tail tip, the tear lines and a cat's eye-shine at night. |

**Sounds:** the Smilodon recordings from the sound library (`tools/sound_library/dinosaurs/smilodon/`): its
growls and calls, its two longest calls for the roar (one a little deeper), the snarls (its shorter calls, lower), the
pride call, its attack snarl for the bites, hurt and death cries, its breathing for the rumbling purr at rest, and its
calls pitched up for the cubs' mewls; soft, muffled paw steps (walking and running) made from the shared stomp
recordings, played very quietly.

**Pictures:** [`docs/images/smilodon/`](docs/images/smilodon) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[smilodon]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `pounce`, `pinAndStab`, `sabreBleeding`, `brokenSabres`, `coverAmbush`, `prides`, `prideHunting`, `prideCare`, `coldAdapted`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "slips into cover at … to lie in wait", "BURSTS out of cover at …", "POUNCES on …", "AMBUSH BITE on …", "WRESTLES … down and pins it", "drives its sabres into …", "SNAPS A SABRE on … - a Half Tooth now", "loses its hold on …", "joins … against …", "defends its wounded pridemate … from …", "ROARS at dusk - its pride answers", "GIVES IN to … and slinks off".

## Omnivores

Neither is a danger to you: the Oviraptor only fights back (and is a pet), the Gallimimus runs.

### Oviraptor

A small, bird-like, feathered omnivore of the Late Cretaceous - one of the **small dinosaurs you can keep as a pet** (see [Small pets](#small-pets-and-companions)). The design is this mod's own: a coat of dark umber feathers with pale edges, barred flight feathers on the arms and a fan of feathers on the tail, a short **toothless hooked beak**, long three-fingered clawed hands and bird-like feet. **Males** carry the big **red casque** and a bright **blue face**; **females** have a smaller, duller crest. It runs on the same senses and AI as the others, plus:

| | |
|---|---|
| Body | Hips about 0.8 blocks up, ~3.5 blocks from beak to tail tip, 18 health. A deep, compact body, a long S-shaped neck, the casque on top of a short, deep head, arms folded like wings. |
| Peaceful | It **never starts a fight**. It **pecks and claws back** at whatever hurts it - a player included - for about 30 seconds, then calms down. Badly hurt, it runs and hides. |
| Taming | Right-click a wild one with an **egg** (a Minecraft egg). It eats it; each egg has about a **1 in 3** chance to tame it: **hearts** when it works, **smoke** when it doesn't. It won't take eggs from someone it is still angry with. |
| A pet | A tamed Oviraptor **follows** you (it runs to catch up, and if it falls more than 24 blocks behind it pops up beside you). **Right-click it** (with anything but an egg) to make it **sit** or **stand up**; **sneak + right-click** to let it **wander** about where it is (or follow you again). It **defends you**: it goes for whatever hurts you and whatever you attack (never your other pets, never a creeper). It **never turns on you**: your blows do nothing at all to it. It **never sees you as a threat** either: it never warns you off, hisses at you, startles at your noise or runs from you - nor from your mount, your other pets, the players on your team or the eggs you throw - and it **greets you** with a chirp and a cocked head when you come back to it. Feeding it eggs **heals** it; a tamed male and female fed eggs **breed**. Babies of a tamed pair belong to you too. If it dies, you get the death message. |
| The egg thief | It **snaps up dropped eggs**. It **pesters chickens** (no harm done: they panic) until one **drops an egg** in fright. Wild ones also **raid turtle nests** and **steal other dinosaurs' eggs** while the parents are away (never with a parent at home). |
| The egg fetcher | A tamed one **brings the eggs it finds to you** - carried in its beak - and drops them **at your feet**, with a chirp. A tamed adult also drops a **feather** now and then. |
| Nests and brooding | A pair lays a **clutch** of long blue-green eggs in a **twig nest**; it hatches **two or three chicks**. The parents **sit on it** (longer at night) and give the **threat display** - arms and feathers **fanned out wide**, tail fan raised, beak open, a hiss - to anything that comes within 6 blocks. A creature that keeps coming is attacked - a player too, by a wild one (`[aggression]` `carnivoresAttackPlayers`; off: players are only ever warned). A pet broods only while you are close by, and **you are never an intruder**: you can walk up and take the eggs, and it **chirps at you** instead of the display. Other players only ever get a pet's warning, never its beak. |
| Flocks and calls | Oviraptors that aren't pets keep together in **small flocks**. One that **sees a big predator** (any of the mod's big dinosaurs) gives the **alarm call** and **the whole flock runs**. One that is **attacked** calls, and **the flock mobs the attacker** - unless it's a big predator, then they all run. Any wild male and female breed on their own once well fed (a pet pair only with the same owner). Hungry big predators (and Dilophosaurus) hunt it. |
| Habits | Forages on the ground for seeds and insects when hungry, rests in the heat of the day, sleeps at night. |
| Lab formula | **Chicken + Parrot** (stage 1) |

**Sounds:** the voice comes from "JWD and Primal Carnage Oviraptor Sounds" by leekebumr34 (Steam Workshop, [link](https://steamcommunity.com/sharedfiles/filedetails/?id=3795371524); see [`LICENSE.md`](LICENSE.md#other-recordings-of-unknown-origin)) (idle murmurs - two of them complete calls from the sound library -, flock calls, the alarm, screeches, the threat hiss, pecks, hurt cries and death cries), plus a synthesised happy **trill** when it is tamed. Its **footsteps** are Minecraft's own: the step sound of whatever it walks on (grass, sand, stone, wood, snow...), as quiet as a vanilla mob's, in time with its feet.

**Pictures:** [`docs/images/oviraptor/`](docs/images/oviraptor) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[oviraptor]`:** `naturalBreeding`, `taming`, `raidNests`, `flockCalls`, `featherDrops`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "TAMED by …", "defends its owner against …", "hurt by … - calls the flock (N mob it / run)", "spots … - ALARM CALL", "calms down", "gives … the threat display over its nest", "attacks … - too close to its nest", "greets its owner …", "frightens … into dropping an egg", "raids a turtle nest at …", "STOLE a dinosaur egg (…) at …", "brings … an egg".

### Gallimimus

The "chicken mimic" of the Late Cretaceous Nemegt Formation (Mongolia), the biggest of the ostrich dinosaurs, and the
flock of *Jurassic Park*'s most famous field: Grant, Lex and Tim behind the log as the flock pours past - "They're
flocking this way!" - and the T. rex bursting out of the trees to snatch one; the herds of *Jurassic World*'s
Gyrosphere valley; the stampede from Mount Sibo's eruption in *Fallen Kingdom*. A **small, light head** with big eyes
on the sides and a long, flat, **toothless beak** with a blunt tip, a long S-curved neck carried high, a compact,
deep-chested body, **very long runner's legs** (a muscular thigh, long slim shins, three short-clawed toes, no hallux),
slender arms with three long fingers and a stiff tail held straight out. Built on the shared **herbivore brain** and
the shared biped rig (its own model, like the Compsognathus), plus:

| | |
|---|---|
| Body | Hips ~1.7 blocks up, the head ~3.3 blocks up, ~6.7 blocks from beak to tail tip (half a T. rex), **30 health**, armor 1, a 5-damage kick. Light and nimble: it turns far more tightly than any big theropod. |
| The fastest runner | Movement speed 0.40: walking it keeps pace with you, running it is well over a sprinting player's speed and its full stampede (~0.65 blocks a tick) outruns everything in the mod. |
| Omnivore | It never hunts. Hungry, it grazes and browses low leaves, crops, berries and hay, eats **seeds, berries and eggs** lying about and **snaps up "insects"** (silverfish and endermites) with its beak. Feed it seeds, wheat, berries, eggs or melon by hand (it heals; a well-fed pair breeds). |
| The flock | Up to **16** keep together behind the **oldest adult**. Big side-set eyes: it sees a hunter coming from 32 blocks. The first to spot one **honks the alarm** and the whole flock bolts. |
| Turning together | As in *Jurassic Park* ("uniform direction changes, just like a flock of birds evading a predator"): the flock runs the way its **leader** runs, each in its own place in a wide spread, and every second or two the leader **wheels** - left, then right - and **every one of them swerves with it**. |
| The stampede | Flat out, a running Gallimimus **bowls over** whatever stands in its way (knocked aside, 2 damage, slowed for a moment - not a T. rex) and **leaps** fallen logs, fences and walls up to **two blocks** high: hide behind a log, as Grant did. **Explosions, a lit fuse close by, a big predator's roar, fire and lava** (the eruption) set the whole flock running too. Config `stampede`, `trample`, `trampleDamage`. |
| Prey | Every big hunter (T. rex, Giganotosaurus, Spinosaurus, Allosaurus, Carnotaurus, Baryonyx, the hybrids) takes Gallimimus when it is hungry. A big predator's bite **snatches one from the flock** - it is lifted and **shaken** - and the rest stampede. |
| Racing riders | As in the Gyrosphere valley: ride a horse, a minecart or a boat past a flock - or sprint by - and it **races alongside you**, a few blocks off to the side, for up to ten seconds (then a rest). Config `raceRiders`. |
| The kick | Hit one up close and half the time it **kicks** with a long leg (knocked back) before it runs. |
| Chicks | A chick **imprints** on the player who hatches it or first feeds it and follows them about (the herbivores' imprinting). Never tameable. |
| Sexes | Male and female. A well-fed pair lays long, glossy cream-white eggs flecked with tan. Lab formula: **Chicken + Horse + Rabbit** (it is the parent of the Therizinosaurus formula). |
| Colours | **Nublar** (the films: scaly, a warm grey-tan with dark brown stripes over the back and tail, a cream belly, a dark horn beak), **Nemegt** (feathered, like the real animal: a shaggy sandy-brown coat, wing-like plumes on the forearms, a fringe along the tail, bare scaly shins), **Ostrich** (feathered: sooty black-brown plumage over a pale belly, pale bare legs, like a cock ostrich) and **Gobi** (scaly, sand-coloured with rust rosettes). A chick takes a parent's colours. |

**Sounds:** the six Gallimimus recordings (`tools/sound_library/dinosaurs/gallimimus/`): its soft honks, the
flock's alarm honk, the grunt of the kick and the chicks' peeps (the same recordings at other pitches), its hurt and
death cries; light running footsteps from the shared stomp recordings.

**Pictures:** [`docs/images/gallimimus/`](docs/images/gallimimus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[gallimimus]`:** `stampede`, `trample`, `trampleDamage`, `raceRiders`, `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "spots … - ALARM", "RUNS from …", "PANICS - the flock bolts", "LEAPS a N-block obstacle", "bowls over …", "is SNATCHED by …", "KICKS …", "races alongside …", "snaps up …", "IMPRINTS on …".

## Herbivores

Most are built on the shared [herbivore brain](#herbivore-brain-and-quadruped-rig): peaceful unless provoked, they graze, herd, warn and defend their calves; calves imprint on whoever hatches or first feeds them. The Protoceratops, Microceratus and Hypsilophodon are small pets; the hadrosaurs and the sauropods have their own shared rigs.

### Triceratops

The three-horned face of the Late Cretaceous (Hell Creek) and the **first plant-eater**: the sick Triceratops of
*Jurassic Park*, the camp-wrecking charger of *The Lost World*, the herds and petting-zoo calves of *Jurassic World*
and *Dominion*, and Camp Cretaceous' imprinted calves. A **huge head** - a hooked parrot-like beak, a short nasal horn,
two long brow horns sweeping forward over small, deep-set eyes, cheek points and the solid bony **frill** rimmed with
epoccipitals (its side wings fan out in the display) - a broad barrel of a body highest over the hips, pillar legs
with hoofed feet, shorter semi-sprawled fore legs, a short thick tail, and rows of big tubercles (the skin
impressions of the real fossils). It is the first animal on the shared **quadruped rig** and **herbivore brain**
(below), plus:

| | |
|---|---|
| Body | About 3.5 blocks to the top of the back and ~10.5 blocks from beak to tail tip (a T. rex is 14.5), **130 health, armor 10** (toughness 4) and it can't be knocked back: by far the hardest animal to bring down besides the giants. Horn thrust 12. |
| Grazing | It never hunts. Hungry, it crops grass, ferns, flowers, berry bushes - and **ripe crops and hay bales** (mobGriefing permitting: fence your farm) - and eats plant food lying about. Feed it wheat, hay, berries, apples, carrots or ferns by hand (it heals, and well-fed adults breed). |
| The herd | Adults keep together, following the **oldest adult** (the leader); calves keep to their mother. |
| Territory | Come within about **12 blocks** of an adult (18 with calves about, less if you sneak) and it **turns to face you**, frill up, **bellowing, snorting and pawing the ground**. Back off and it calms down; keep coming (or hang about) and it **charges**. It never warns the player it imprinted on. Config `territorial`, `warnRadius`. |
| The charge | As in *The Lost World*: it squares up and paws the ground, then **charges head-down in a straight line**, smashing glass, fences and doors; the brow horns **gore** for 1.8x its thrust, **throw** what they hit and leave it **dazed**. It barely turns mid-charge: **step aside** and it thunders past. Up close it hooks with its horns. It doesn't chase far: once you have been driven off it bellows and lets you go. |
| Predators | The herd keeps watch: the first to spot a hunter coming gives the **alarm**. Adults **stand their ground**, facing it in a threat display (head low, horns and frill to the front), and **go for it** if it comes close or goes for the herd; **calves run in among the adults**. It **defends its calves ferociously** and rallies the herd to any of them that is attacked. A hungry **T. rex** (or any hunter big enough) takes a **calf**, or a **lone or weak adult**; a healthy adult in a herd only when it is starving. |
| Contests | Rival males now and then **flare their frills, lock horns and shove** and butt until one gives way (it backs off; the winner bellows) - a contest, not a fight to the death (the healed horn wounds on real skulls). |
| The sick Triceratops | As in *Jurassic Park*: **lilac** (the film's West Indian lilac - grazed or hand-fed) **poisons** it. It lies down, breathing heavily, and won't eat or get up for five minutes or so. A **bucket of milk** cures it. Config `sickness`. |
| Calves | A calf **imprints** on the player who hatches it (or lets it out of a Hatched Egg) or first feeds it: it **follows them about** like Bumpy, nuzzles them and loves being **petted** (empty hand: hearts). Grown up, it never charges them and **comes to their defence**. Never tameable: it is far too big. |
| Sexes | Male and female. A well-fed pair lays big, chalky off-white eggs mottled grey-brown. Lab formula: **Chicken + Cow + Goat** (it is the parent of the Styracosaurus and Sinoceratops formulas). |
| Colours | **Nublar** (the films: grey-brown with a dark back, a tan-orange frill veined in brown), **Hell Creek** (olive with dark bands, two pale display spots on the frill), **Prairie** (sandy ochre, the frill banded rust and cream) and **Slate** (rhino grey, the frill flushed crimson). A calf takes a parent's colours. |

**Sounds:** the five Triceratops recordings (`tools/sound_library/dinosaurs/triceratops/`): its grunts, the
bellow and the warning snort, the grunt of the gore, a calf's bleat and the sick animal's laboured breathing (the same
recordings at other pitches), its hurt and death cries; heavy footsteps from the shared stomp recordings.

**Pictures:** [`docs/images/triceratops/`](docs/images/triceratops) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[triceratops]`:** `territorial`, `warnRadius`, `naturalBreeding`, `sickness`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "WARNS … off", "CHARGES the intruder … (ignored the warning)", "squares up to CHARGE …", "GORES …", "charge MISSES … - thunders past", "spots … - ALARM", "DEFENDS its calf … from …", "has driven off … - lets it go", "… and … square up - a CONTEST", "wins the contest - … backs off", "IMPRINTS on …", "ate lilac - it is SICK".

### Styracosaurus

The "spiked lizard" of the Late Cretaceous Dinosaur Park Formation (Alberta), a centrosaurine ceratopsian two thirds the
size of a Triceratops: on the park tour of the *Jurassic Park* novel, in the games (*Operation Genesis*, *Jurassic World
Evolution*) and on the Isla Nublar roster of *Fallen Kingdom*'s Dinosaur Protection Group, living among the Stegosaurus
and ceratopsian herds of the films. A deep, narrow snout with a hooked beak, **one long, straight nasal horn**, low
rounded bosses for brow horns, and a **short frill crowned with six long spikes** fanning up, back and out (and a small
hook either side of the midline); a broad body highest over the hips, pillar legs, a short tail and rows of rounded
tubercles. On the shared **quadruped rig** and **herbivore brain** (below), plus:

| | |
|---|---|
| Body | About 2.1 blocks to the top of the hips, 2.6 to the spike tips, ~6.8 blocks from beak to tail (a Triceratops is 10.5), **90 health, armor 8** (toughness 3), hard to knock back, a little quicker than a Triceratops (0.30). Horn thrust 10. |
| Grazing | It never hunts. A low browser: grass, ferns, flowers, berry bushes, crops and hay, and leaves up to **2 blocks** up. Feed it ferns, wheat, berries, apples or carrots by hand. Big herds (up to 12 - the centrosaur bonebeds) behind the oldest adult. |
| The nasal-horn charge | It squares up, paws the ground and snorts, then **charges head-down**; the long horn **gores** for **2x** its thrust, throws and dazes what it hits and leaves a **bleeding wound** (Laceration, deeper with every gore; milk cures it). Step aside: it can't turn mid-charge. Config `goreBleeds`. |
| The spiked frill | Whatever **bites or strikes its head, neck or frill** - a predator's bite at its face, a player's sword from the front - gets a **mouthful of spikes**: 3 damage back (plus a little of the blow), like Thorns; a predator's torn mouth bleeds. Attack it from the side or behind. Config `spikedFrill`, `spikeDamage`. |
| The frill display | More intimidating than a Triceratops': head down, the spikes shaken at the enemy. A predator that **isn't starving** and isn't too big is **bluffed off** (it backs down and leaves the herd alone for a while); the **more of the herd displaying together**, the bigger the hunter they face down - four or five can stare down a T. rex that has eaten. A starving hunter, and the lab hybrids, are not fooled. Config `intimidation`. |
| The calf ring | When a predator comes and there are **calves** about, the adults form a **ring round them, every one facing outward**, horns and spikes to the front, and the calves **huddle in the middle** (the musk-ox defence; the centrosaur bonebeds are herds). The ring holds while the hunter keeps its distance - each adult turns to face it as it circles; only the **two adults nearest** a hunter that comes right up to the ring **charge out**, the rest hold their places. Config `calfRing`. |
| Territory | Like the Triceratops: come within about **10 blocks** (15 with calves about, less if you sneak) and it turns to face you, shaking its spiked frill and pawing the ground; back off and it calms down, keep coming and it **charges**. Never the player it imprinted on. Config `territorial`, `warnRadius`. |
| Mixed herds | A lone adult **joins a herd of Triceratops or Stegosaurus** (the mixed herds of the films) and **defends their calves** too. Config `mixedHerds`. |
| Predators | The herd keeps watch and gives the alarm; a hungry **T. rex**, Giganotosaurus or an **Allosaurus** takes a calf, or a lone or weak adult. Rival males shove frill to frill until one gives way. |
| Calves | A calf **imprints** on the player who hatches it or first feeds it, follows them about and loves being petted; grown up it never warns them off and defends them. Hatchlings have stubby horns and spikes that grow with them. Never tameable: too big. |
| Sexes | Male and female. A well-fed pair lays round, chalky greenish-grey eggs speckled dark brown. Lab formula: **Triceratops + Goat + Armadillo** (stage 2: needs a hatched Triceratops' DNA). |
| Colours | **Nublar** (the franchise look: warm brown with dark stripes, a rust-orange frill veined dark), **Alberta** (olive-brown, blotched, two pale display spots on the frill), **Badlands** (sandy grey-tan, the frill banded rust and sand) and **Ember** (charcoal-brown, the frill flushed crimson toward the spikes). A calf takes a parent's colours. |

**Sounds:** the fifteen Styracosaurus recordings (`tools/sound_library/dinosaurs/styracosaurus/`): its grunts,
the bellow and the herd call, the warning snorts, the grunt of the gore and a calf's bleat (some of them at other
pitches), its hurt and death cries; heavy footsteps from the shared stomp recordings.

**Pictures:** [`docs/images/styracosaurus/`](docs/images/styracosaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[styracosaurus]`:** `territorial`, `warnRadius`, `naturalBreeding`, `calfRing`, `spikedFrill`, `spikeDamage`, `goreBleeds`, `intimidation`, `mixedHerds`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "RINGS UP round N calves against …", "breaks up the ring", "… gets a mouthful of SPIKES", "is BLUFFED off by the spiked frills of N Styracosaurus", "defends the Triceratops calf … from …", "WARNS … off", "squares up to CHARGE …", "GORES …", "spots … - ALARM", "IMPRINTS on …".

### Sinoceratops

The "Chinese horned face" of the Late Cretaceous Wangshi Group (Zhucheng, Shandong) - the only centrosaurine
ceratopsian known from Asia, about 7 m long, between a Styracosaurus and a Triceratops. In *Jurassic World: Fallen
Kingdom* the Sinoceratops of Isla Nublar flee the eruption: one **licks the paralysed Owen** before the lava drives it
off, another, seized by a **Carnotaurus** in the stampede, **fights free** and runs; captured ones escape from Lockwood
Manor into the wild. In *Camp Cretaceous* a herd **stampedes** from the Scorpios rex - one knocks a Gyrosphere aside,
another runs headlong into a rock. A deep snout with a hooked beak, a **short, stout nasal horn**, low bosses for brow
horns, and a frill (taller in the film animals) pierced by **two openings** and crowned with **ten short hornlets
curling forward** over it, with two thick knobs jutting back from its middle; a broad body highest over the hips,
pillar legs, a short tail and rows of rounded tubercles. On the shared **quadruped rig** and **herbivore brain**
(below), plus:

| | |
|---|---|
| Body | About 2.5 blocks to the top of the hips, 3.2 to the crown, ~8.2 blocks from beak to tail (a Styracosaurus is 6.8, a Triceratops 10.5), **110 health, armor 8** (toughness 3), hard to knock back (0.30 speed). Horn thrust / headbutt 11. |
| Grazing | It never hunts. A low browser: grass, ferns, flowers, berry bushes, crops and hay, and leaves up to **2 blocks** up. Feed it berries, wheat, ferns, apples or carrots by hand. Herds of up to 10 behind the oldest adult. |
| Gentle and curious | A player **lying down** - asleep in a bed, crawling, or knocked down and badly hurt (30 % health or less) - is a curiosity, not a threat: it walks over, **sniffs** them and **licks their face** (*Fallen Kingdom*, Owen paralysed on the ground), and **trusts** them for five minutes afterwards. Hold out its food and it comes over to sniff it, and waits to be fed. Config `curious`. |
| Easily calmed | Territorial like the Triceratops, in a smaller circle (**8 blocks**, 12 with calves about, less if you sneak): it turns to face you, shaking its crowned frill and pawing the ground, and charges if you keep coming. But **food settles it**: hold out its food and the warning stops; **feed an angry one by hand** - or hold food out to one you haven't hurt - and it forgives you. Fed (or after licking you), it tolerates you for **five minutes**; hit it and the trust is gone. Config `territorial`, `warnRadius`, `foodCalms`. |
| The ram | It squares up, paws and snorts, then **charges head-down**: the short horn and the massive head **ram** for **1.9x** its thrust, knocking the target flying (further than a Triceratops' gore) and dazing it. Step aside: it can't turn mid-charge. |
| Breaking free | A **big predator that bites an adult** gets its crowned head rammed into it: **1.4x** its thrust, the hunter **thrown back** and **staggering** (slowed for a moment). Below half health the Sinoceratops then **bolts** instead of fighting on (*Fallen Kingdom*'s Carnotaurus). Config `breakFree`. |
| The crown | The frill and its hornlets **turn blows aimed at its face**: a quarter less damage from anything in front of it or striking its head and neck. Attack it from the side or behind. Config `crownShield`. |
| Stampede | A **lab hybrid** (Indominus, Scorpios, Indoraptor...) doesn't get faced down: the **whole herd stampedes**, knocking aside whatever smaller stands in its path - players and animals thrown sideways, **boats and minecarts shoved aside** (the Gyrosphere) - and may **run headlong into a wall** (*Camp Cretaceous*). Config `stampede`. |
| Fire and lava | It **backs away** from fire and lava a few blocks off (*Fallen Kingdom*'s eruption). Config `fearsFire`. |
| The herd | With **calves** about, the adults **ring them against predators**, facing outward (the shared calf ring, like the Styracosaurus'); a lone adult **joins a Triceratops or Styracosaurus herd** (the mixed ceratopsian herds of *Dominion*'s Biosyn Valley). Config `calfRing`, `mixedHerds`. |
| Predators | The herd keeps watch and gives the alarm; a hungry T. rex, Giganotosaurus, Allosaurus or Carnotaurus takes a calf, or a lone or weak adult. Rival males shove frill to frill until one gives way. |
| Calves | A calf **imprints** on the player who hatches it or first feeds it, follows them about and loves being petted; grown up it never warns them off and defends them. Hatchlings have stubby horns and hornlets that grow with them. Never tameable: too big. |
| Sexes | Male and female. A well-fed pair lays round, chalky cream eggs mottled olive green. Lab formula: **Triceratops + Mooshroom + Goat** (stage 2: needs a hatched Triceratops' DNA). |
| Colours | **Nublar** (*Fallen Kingdom*: bright forest green with a white belly and face, the frill ringed orange and white round its openings, the horns white with black tips), **Wangshi** (warm grey-brown, a dark saddle, the frill russet veined dark), **Loess** (pale ochre with rust bands, the frill banded rust and cream) and **Dusk** (blue-grey slate, the frill flushed crimson toward the crown). A calf takes a parent's colours. |

**Sounds:** the ten Sinoceratops recordings (`tools/sound_library/dinosaurs/sinoceratops/`): its grunts, the
herd call and the courting call, the warning snort, the grunt of the ram, the curious snuffle of the lick and a calf's
bleat (some of them at other pitches), its hurt and death cries; heavy footsteps from the shared stomp recordings.

**Pictures:** [`docs/images/sinoceratops/`](docs/images/sinoceratops) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[sinoceratops]`:** `territorial`, `warnRadius`, `naturalBreeding`, `calfRing`, `foodCalms`, `curious`, `breakFree`, `crownShield`, `stampede`, `fearsFire`, `mixedHerds`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "is CURIOUS about …", "LICKS …", "CALMS down (…)", "is CALMED by …'s food", "BREAKS FREE of … with a headbutt", "- the herd STAMPEDES from …", "knocks … aside in the stampede", "runs headlong into a WALL", "backs away from the heat at …", "RINGS UP round N calves against …", "WARNS … off", "squares up to CHARGE …", "GORES …", "IMPRINTS on …".

### Protoceratops

*Protoceratops andrewsi*, the small ceratopsian of the Late Cretaceous Gobi Desert (the Djadokhta Formation: the
Flaming Cliffs of Bayanzag and Tugrikin Shireh, ~75 million years ago) - about 2 m long and the size of a sheep, known
from hundreds of skeletons, hatchlings to old adults, and from the most famous fossil of all: the **Fighting
Dinosaurs**, a Protoceratops and a Velociraptor buried together by a collapsing dune in mid-fight, the raptor's sickle
claw in its throat and the raptor's arm clamped in its beak. It is not in the films; this one follows the fossils. Its
own model at its real size on the shared **quadruped rig** (the Triceratops' rig, painted like the other ceratopsians):
a big head with a deep snout, a **hooked parrot beak**, a low nasal bump, big eyes, long **cheek flares** and a broad
**frill** swept up over the neck, pierced by two openings; a short neck, a compact body arched over the hips, longer
hind legs, broad **shovel-clawed** feet, and a deep, flat-sided tail with a low fin. A **small pet** on the shared pet
code (`entity/pet/`) - the first quadruped one: the pet framework only drives the shared animation state, which the
quadruped template animates like any other quadruped (see the `Protoceratops` class comment).

| | |
|---|---|
| Body | Hips about 0.6 blocks up, ~2 blocks from beak to tail tip, 26 health, 4 armour, a 4 bite (x1.75 against raptors), tough to knock back. |
| The beak lock | *The Fighting Dinosaurs*: a **Velociraptor** (or **Microraptor**) that fights it may get its arm caught in its beak (half its bites on a raptor, then a 20-second rest). It **clamps on and holds** for five seconds - the raptor **pinned** in front of it and slowed, **bitten again every second** while the Protoceratops wrenches its head side to side - until the raptor tears free with a **broken bone** (Broken Bone, 20 s) and **backs off**. Config `beakLock`. |
| Fierce against raptors | It **never runs from a raptor** (big predators it runs from, honking the alarm). A raptor coming for it, a colony-mate, a hatchling of its colony or its owner gets the **frill display** - head down, frill turned to face it, a hiss - and most **back off** (60 %); the rest get **charged**. Raptors don't hunt adult Protoceratops; its hatchlings are anyone's prey. |
| Nesting colonies | Wild ones keep together in a loose **colony**; whatever hurts one of them (or a hatchling) gets ganged up on by the colony's adults. A pair lays a **clutch of soft, leathery eggs** (two to four young) - the eggs **hatch sooner on sand**, buried like the Gobi nests. |
| The frill display | Squaring up to something, now and then it lowers its head and turns the frill to face it before it charges in; its **charge** is head down, frill up. A **male's frill is bigger** and more upright, a female's smaller (Jade shows the sex). |
| Tough desert plants | Hungry, it crops **dead bushes and the tops of cacti** first, then berry bushes, ripe crops, ferns and grass (needs `mobGriefing` to take them; config `grazing`), and eats plant food lying about. |
| Taming and diet | **A dead bush, cactus or beetroot** (its favourites: about **1 in 3**; a tamed pair fed them breeds), **grass, ferns, sweet berries, wheat and carrots** (about 1 in 7), **apples, melon, potatoes** (rarely), **seeds** (a snack that never wins it over). |
| The guard (pet) | A sturdy little bodyguard: **monsters and raptors coming for you** within 12 blocks get squared up to (the frill display) and **charged**; raptors often back off from it altogether ("… drives off Velociraptor"). It goes for whatever hurts you or whatever you attack, like every pet. Config `guard`. |
| The digger (pet) | Following you over **sand, red sand or gravel**, every few minutes it stops and **digs** with its shovel-clawed hands and its beak (sand flying) and **brings you what it turned up**: old **bones**, bone meal, **flint** (in gravel), clay, **gold nuggets** (more in red sand), iron nuggets, a **pottery sherd**, now and then **raw gold**, an **emerald**, a **gold ingot** (the griffin's gold - the legend of the griffin may have begun with Protoceratops skulls found by Scythian gold miners), a **diamond**, very rarely a heart of the sea or a golden apple. Config `digging`. |
| The excavator (pet) | It sniffs out **suspicious sand and gravel** within 8 blocks whose top is open, walks over and **digs it out** stroke by stroke as a brush would (the block's own archaeology loot, credited to you) and brings you the find. Config `excavating`. |
| Sexes | Male and female. Lab formula: **Chicken + Armadillo + Rabbit**. |
| Colours | **Flaming Cliffs** (red ochre with dark rust bands, the frill with two pale eye-spots), **Gobi** (pale dune sand, countershaded), **Tugrik** (dusky grey-brown, the frill flushed crimson toward its rim) and **Saxaul** (olive-khaki with dark bands, a veined frill). A hatchling takes a parent's colours. |

**Sounds:** the ten Protoceratops recordings (`tools/sound_library/dinosaurs/protoceratops/`): its grunts and
calls, the honking alarm (its threat calls, pitched up), the threat hiss, short snatches of its threat and hurt cries
for the bite, hurt cries, the death cry, and its living sounds pitched well up for the hatchlings' peeps. Its footsteps
are the quiet step sound of whatever it walks on.

**Pictures:** [`docs/images/protoceratops/`](docs/images/protoceratops) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[protoceratops]`:** `naturalBreeding`, `taming`, `beakLock`, `guard`, `digging`, `excavating`, `grazing`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "TAMED by …", "CLAMPS its beak on … - the Fighting Dinosaurs", "… tears free of the beak with a broken bone and backs off", "… backs off from the frill display", "guards … against …", "starts digging in the …", "digs up …", "digs out the suspicious block at …", "crops …", "hurt by … - N of its colony join in".

### Microceratus

*Microceratus gobiensis*, the smallest of the horned dinosaurs - a ceratopsian about 60 cm long from the Late Cretaceous
of the Gobi (found in 1953 as *Microceratops*; the name was a wasp's, so it became *Microceratus* in 2008). In *Jurassic
World* herds of them scamper through the jungle and the Gyrosphere valley, eat from visitors' hands on the Cretaceous
Cruise and take their litter for food. Its own model on the shared biped rig (`geometry_microceratus.py`), at its real
size: a **big, deep head** for so small an animal with a **hooked parrot's beak** over a scoop-shaped lower beak, flaring
**cheek bosses**, big eyes set high and a **little bony frill** swept back over the neck; a short thick neck, a compact,
deep-bellied body, long slender runner's legs, short arms with small blunt-clawed hands, a tapering tail and a faint row
of small scales down the back. It is a small pet (`entity/pet/SmallPetDinosaur`), plus:

| | |
|---|---|
| Body | Hips about 0.2 blocks up, ~0.6 blocks from beak to tail tip, 5 health (a rabbit has 3), a 1.0 beak nip. Very fast (0.38) and nimble: it darts, jinks and turns on the spot. |
| Skittish herds | Small herds that keep together and **call to each other** all the time (soft contact chirps, answered by the others - "very communicative", *Evolution 2*). **Walk or run at them** and the whole herd **scatters in every direction** - each one its own way - with an **alarm squeak**. **Sneak up slowly** and they let you come close (hold out berries and they come to peer at you). Config `scatter`. |
| Hiding | A scatter ends in **cover** - tall grass, ferns, bushes, flowers, low leaves - where it **crouches and keeps still** for 10-20 seconds; a hunting predator **can't pick it out** from more than four blocks away. Walk right up to it (or a hunter does) and it bolts again. |
| Prey | Every hunter here takes one; a big predator close by (or one hunting) sets off the alarm and the herd scatters. It only stands up to something **its own size** (a beak nip) and runs from anything bigger. |
| A plant-eater | It crops **ferns, grass and flowers** with its beak and **strips ripe berry bushes** (mobGriefing permitting), and - *Jurassic World* - a wild one snaps up the **litter** you leave lying about: bread, cookies, apples, melon, berries. Config `eatsLitter`. |
| Taming and diet | **Sweet or glow berries** (its favourite: about **1 in 3**; a tamed pair fed them breeds), **apples, melon, carrots, beetroot, wheat** (about 1 in 7), **ferns, flowers and leaves** (now and then), **bread, cookies, pie, baked potato** (eaten gladly - the visitors' litter - but they never win it over). |
| Forager (pet) | Following you, it stops to **sniff the air**, then trots off to a **ripe berry bush, glow berries, a mushroom** - or now and then a **wild flower** - within 10 blocks, picks it and **brings it to your feet** in its beak. Configs `foraging`, `pickFlowers` (mushrooms and flowers need mobGriefing). |
| Early warning (pet) | It hears and smells danger long before you see it: a **monster** or a **hungry or hunting dinosaur** within 28 blocks gets an **alarm squeak**, **which way and how far** on your screen ("Micro squeaks an alarm: Zombie to the north-east, 21 blocks off!") and a **burst of speed** (Speed I, 6 s) for you to get away. Config `earlyWarning`. |
| The decoy (pet) | It won't fight what attacks you (or what you attack): it **runs rings round it** at full tilt, chirping, and **dodges most of its blows** (60 %). The monster soon loses patience and **turns on the little pest** instead of you - with **two or more** of them circling it nearly always does. Badly hurt, it gives up and runs. Config `decoy`. |
| Sexes | Male and female; a pair lays a **clutch of small cream eggs speckled brown** in a sandy scrape (two to four chicks). Lab formula: **Chicken + Rabbit + Cat**. |
| Colours | **Jurassic World** (the film: slate blue with a yellow belly, dark spots and stripes and a mustard frill), **Ember** (the film's other look: a red-and-yellow head and frill fading into a green body), **Gobi** (sandy, speckled brown, the frill rimmed rust) and **Fern** (green banded darker, for the undergrowth it hides in). A hatchling takes a parent's colours. |

**Sounds:** the Microceratus recordings (`tools/sound_library/dinosaurs/microceratus/`): its chirps, its mate
call as the herd's contact call, two of its chirps pitched up as the alarm squeak, the threat hiss (and its first
moment, higher, as the nip), hurt squeals and death cries. Its footsteps are the faint step sound of whatever it
scampers over.

**Pictures:** [`docs/images/microceratus/`](docs/images/microceratus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[microceratus]`:** `naturalBreeding`, `taming`, `scatter`, `eatsLitter`, `foraging`, `pickFlowers`, `earlyWarning`, `decoy`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "TAMED by …", "(herd of N) startled by … - the herd scatters", "hides in the undergrowth", "crops …", "forages … for its owner", "brings … …", "warns … of …", "runs rings round … to draw it off its owner", "lures … off its owner (N decoys)", "dodges …".

### Stegosaurus

The plated dinosaur of the Late Jurassic Morrison Formation: the baby and its furious parents of *The Lost World*
(Sarah Harding and the hunters), the gentle giants of *Jurassic World*'s Gyrosphere valley and *Camp Cretaceous*, the
herds fleeing the eruption in *Fallen Kingdom*, and the sick Stegosaurus of the *Jurassic Park* novel. A **tiny head**
held low (the famous walnut-sized brain) with a keratin beak and small leaf-shaped cheek teeth, a short neck armoured
underneath with **bony ossicles**, a deep body arched high over the hips - **long pillar hind legs, fore legs half
their length** - two staggered rows of **17 broad diamond plates**, biggest over the hips, and a long tail ending in
the **thagomizer**: two pairs of long spikes pointing out sideways. On the shared **quadruped rig** and **herbivore
brain** (below), plus:

| | |
|---|---|
| Body | About 3.6 blocks to the top of the hips and 4.5 to the tips of the tallest plates, ~10 blocks from beak to spikes; **110 health, armor 8** (toughness 3), hard to knock back; slow (0.22). Tail spikes 11. |
| Browsing | It never hunts. A **low browser**: grass, ferns, flowers, berry bushes, crops and hay, and leaves up to about **3 blocks** up. Feed it ferns, berries, apples, wheat, moss or leaves by hand. Small herds (up to 6) following the oldest adult; calves keep to their mother. |
| The thagomizer | It doesn't charge: it turns **side-on** and **swings its tail sideways**. The four spikes rake everything round its hind quarters and flanks (about 6 blocks out) for **1.6x** its damage, throw it aside and leave a **bleeding wound** (Laceration, deeper with every hit; milk cures it) - the Allosaurus tail vertebra holed by a Stegosaurus spike. Up close in front it butts you away with its head. It doesn't chase far. Config `thagomizerBleeds`. |
| The plates flush | The plates' skin is laced with blood vessels: when it is **alarmed** - startled, threatened, fighting, fleeing or just hurt - blood floods them and they **flush crimson** (an overlay that fades in, pulses with its heartbeat and drains away when it calms down). Red plates: keep away. Config `plateFlush`. |
| Easily startled | A small brain: a **loud noise close by** (an explosion, a lit fuse, a door or a trapdoor slammed next to it, something thrown landing beside it) or a **blow from behind** makes it jump - an alarm honk, plates flushing - and the tail **lashes out at whatever is behind it** before it has looked. Config `startle`. |
| Parents | As in *The Lost World*: it is **not territorial** - it ignores players who keep their distance - but come near its **calves** and it turns to face you, honking and stamping (about 8 blocks, 12 with the calves close), then **swings at you** if you keep coming. **Grab at a calf** (empty hand) that hasn't imprinted on you and it **cries out**: every adult within 24 blocks is startled and comes for you. Config `guardsCalves`, `warnRadius`. |
| Predators | The herd keeps watch and gives the alarm; adults stand their ground and swing at hunters that come close or go for the herd; calves run to the adults. A hungry **T. rex**, Giganotosaurus or an **Allosaurus pack** takes a **calf**, or a **lone or weak adult**. |
| The sick Stegosaurus | As in the *Jurassic Park* novel: **lilac** poisons it - it lies down, breathing heavily, its plates pale, for five minutes or so. A **bucket of milk** cures it. Config `sickness`. |
| Calves | A calf **imprints** on the player who hatches it or first feeds it, follows them about (Bumpy's friends) and loves being petted; grown up, it never warns them off and defends them. Hatchlings have tiny plates and spikes. Never tameable: far too big. |
| Sexes | Male and female. A well-fed pair lays oval, leathery cream eggs speckled rust-brown. Lab formula: **Chicken + Pig + Armadillo**. |
| Colours | **Sorna** (the films: grey-brown with a dark back, the plates grey-olive veined and edged rust-red), **Morrison** (ochre with dark bands, cream plates banded brown), **Fern** (mossy green, olive plates rimmed black) and **Dusk** (slate blue-grey, fiery orange-to-red plates). A calf takes a parent's colours. |

**Sounds:** the six Stegosaurus recordings (`tools/sound_library/dinosaurs/stegosaurus/`): its grunts, the
bellow, the alarm honk, the grunt of the tail swing, a calf's cry and the sick animal's laboured breathing (the same
recordings at other pitches), its hurt and death cries; heavy footsteps from the shared stomp recordings.

**Pictures:** [`docs/images/stegosaurus/`](docs/images/stegosaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[stegosaurus]`:** `guardsCalves`, `warnRadius`, `naturalBreeding`, `startle`, `plateFlush`, `thagomizerBleeds`, `sickness`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "is STARTLED by …", "lashes out at … behind it", "THAGOMIZER hits …", "CRIES OUT - … grabbed at it", "WARNS … off", "DEFENDS its calf … from …", "spots … - ALARM", "IMPRINTS on …", "ate lilac - it is SICK".

### Ankylosaurus

The armoured "living tank" of the latest Cretaceous (Hell Creek, Lance and Scollard): the cameo by the lake in
*Jurassic Park III*, the herd in *Jurassic World*'s Gyrosphere valley that tucks in and swings its club when the
Indominus comes - and is flipped onto its back - the stampede from the eruption in *Fallen Kingdom*, and **Bumpy**,
Ben's calf in *Camp Cretaceous*. A short, broad, triangular head with a squared beak and four pyramid **horns** at its
corners, a short neck under two bony **half-rings**, a body as wide as it is long carried low on short, massive legs,
the back a pavement of keeled **osteoderms** with a fringe of spikes down each flank, and a stiff tail ending in the
**club** - two great bony knobs and a small one. On the shared **quadruped rig** and **herbivore brain** (above), plus:

| | |
|---|---|
| Body | About 1.8 blocks to the top of the back, 2.3 wide with its spikes, ~7.5 blocks from beak to club; **120 health, armor 16** (toughness 6), can't be knocked back; slow (0.19). Club 12 (x1.9 a blow). |
| Grazing | It never hunts. A **low grazer**: grass, ferns, flowers, berry bushes, crops and hay - nothing more than a block up. Feed it berries, apples, melon, wheat or moss by hand. Small herds (up to 6) following the oldest adult; calves keep to their mother. Not territorial: it ignores players who leave it alone. |
| The armour | Bony plates over the head, neck, back, flanks and tail: blows from **above and the sides** do a third less (on top of its armor points), and **arrows and thrown things glance off** (a quarter of the damage, with a clang). Its **belly is bare**: a blow from **underneath** - something small enough to get under it, or striking up at it from below - does **1.6x**. Calves' osteoderms aren't fused yet. |
| Hunkering down | With a **predator** close by, facing one, or fighting one, it **crouches low** over its belly with its head tucked in (*Jurassic World*): slower, harder still to hurt (blows do under half), and its belly is out of reach - it **can't be flipped**. It swings its club from there. Config `hunker`. |
| The tail club | It doesn't charge. It closes in, then **plants itself and turns its flank and back** to you - pivoting, edging forward or backing up until you stand where the club comes round - and **swings**: a wind-up (the weight shifts, the tail curls round to the far side, the head turns to watch you over its shoulder), the **strike** - the club sweeping low and flat across its back and out to your side, at **leg height**, about 3 blocks round the root of its tail (4 from its middle) - and the follow-through. **Left or right**, toward the side you are on (straight behind: back and forth); shorter and flatter when it is hunkered. **The club is the weapon**: whatever it actually sweeps through, on the tick you see it land, takes **1.9x** its damage, is **thrown the way the club was travelling** and gets a **Broken Bone** (slower, weaker jumps; each blow deepens it, to III) - big clubs could break bone. A big predator struck on the leg **staggers**. Get right up to its head and it **butts** you away with its armoured skull. Config `clubBreaksBones`. |
| Flipped | As in *Jurassic World*: a **big predator** (T. rex size and up) biting a standing Ankylosaurus - not a hunkered one - may **roll it onto its back** (more likely for the lab hybrids, which find the weak spot, and when it is tired or badly hurt; a big explosion can do it too). It is **helpless** for 5 to 7 seconds, legs flailing, its belly taking **double damage**, then heaves itself over. Predators that wouldn't take on an armoured adult will take one on its back. Config `canBeFlipped`. |
| The stampede | As in *Fallen Kingdom*: an **explosion** close by, a lit **fuse** next to it, **fire** or **lava** near it, or being set alight sends it - and the whole herd with it - **stampeding** away, bowling over whatever smaller is in the way. Config `stampede`. |
| Club contests | The fossil ankylosaur *Zuul* has flank spikes broken and healed again - blows from other ankylosaurs' clubs. Rival **males** now and then stand side by side and **swing at each other's flanks**: bruises, not wounds; after four blows one gives way and walks off. Config `clubContests`. |
| Predators | The herd keeps watch; adults stand their ground (hunkered) and club hunters that come close or go for the herd; calves run to the adults. Hunters take a **calf**, an adult that is **badly hurt** (under a third of its health), one **on its back**, or a lone one when the hunter is starving and at least twice its size. |
| Calves (Bumpy) | A calf **imprints** on the player who hatches it or first feeds it, follows them about and loves being petted; it **comes to play** now and then (hops, nuzzles, wags its little club), loves **fruit** (hearts), and **butts away small creatures** - compys, monsters - that hurt its friend, as Bumpy did. A hatchling's club and horns are tiny. Grown up, it never fights its friend and defends them. Never tameable: far too big. |
| Sexes | Male and female. A well-fed pair lays round, thick, pebbly grey-brown eggs flecked dark brown. Lab formula: **Chicken + Armadillo + Turtle**. |
| Colours | **Nublar** (the films: grey-brown, dark brown armour with pale worn keels, a tan belly), **Rust** (a reddish-brown back countershaded to buff below - the preserved colour of the nodosaur *Borealopelta*), **Scollard** (olive-green banded darker, straw keels) and **Ash** (charcoal with bone-white keels and club). A calf takes a parent's colours. |

**Sounds:** the thirteen Ankylosaurus recordings (`tools/sound_library/dinosaurs/ankylosaurus/`): its grunts,
the herd call and the mating call, the threat growls, the grunt of the club swing, its hurt and death cries, and a
calf's bleats (the idle calls pitched up); heavy footsteps from the shared stomp recordings.

**Pictures:** [`docs/images/ankylosaurus/`](docs/images/ankylosaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[ankylosaurus]`:** `naturalBreeding`, `hunker`, `canBeFlipped`, `clubBreaksBones`, `stampede`, `clubContests`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "HUNKERS DOWN over its belly", "TAIL CLUB hits …", "… STAGGERS - its leg struck by the club", "is FLIPPED onto its back by …", "heaves itself back onto its feet", "STAMPEDES away from …", "bowls over …", "… begin a CLUB CONTEST", "GIVES WAY to …", "comes to PLAY with …", "defends … from …".

### Pachycephalosaurus

The "thick-headed lizard" of the very end of the Cretaceous (the Hell Creek and Lance formations), the dome-head of
*The Lost World: Jurassic Park* - rounded up by the InGen hunters, it **rams their vehicles** and the men trying to
catch it - and the cousin of *Fallen Kingdom*'s Stiggy, who **rams through the wall of its cell** and bowls the guards
over. A stocky biped: a **huge dome of solid bone** (up to 25 cm thick) over the braincase, ringed at the back and
sides with blunt **bony knobs** (the biggest at the back), knobs on the cheeks, over the eyes and down the snout, a
short, narrow muzzle with a small beak, big eyes under the rim of the dome; a short, thick neck, a broad, deep barrel
of a body, strong legs, short arms and a long, stiff tail. Built on the shared **herbivore brain** (see Triceratops)
and the shared biped rig (its own model, like the Gallimimus), with the **headbutt** as its weapon, plus:

| | |
|---|---|
| Body | Hips ~1.4 blocks up, the top of the dome ~2.2 blocks up, ~4.8 blocks from beak to tail tip (a third of a T. rex's length; ~450 kg), **60 health**, armor 4, an 8-damage butt (a full ram x1.7). Movement speed 0.33. The body hitbox is as narrow as its trunk (0.6 x 1.95: it fits through a doorway); the head, neck and tail have their own. |
| A browser | It never hunts. Hungry, it crops low plants and leaves up to a few blocks up, crops, berries and hay. Feed it berries, apples, melon, seeds or wheat by hand (it heals; a well-fed pair breeds). Small herds of up to 6; calves follow their mother. |
| Territorial | Come within ~10 blocks of an adult (x1.5 with calves about, less when you sneak) and it turns to face you, **dome lowered**, snorting and **pawing the ground**. Back off and it calms down; keep coming (or hang about) and it **rams** you. It never warns off the player it imprinted on. Config `territorial`, `warnRadius`. |
| The ram | Head down, it charges in a straight line; the dome hits with a **crack of bone** (a sound you hear far off, and a puff of dust): a heavy blow and a **huge knockback** (config `ramKnockback`), slowed, and a player is **tossed off their feet** and dazed (nausea). Up close it butts with short, hard jabs (lighter). |
| Vehicles | As in *The Lost World*: a ram **knocks riders out of boats, minecarts and saddles** and **dents the vehicle** (damages it: a few rams wreck it); a charging Pachycephalosaurus also rams any boat or minecart in its path, throwing out whoever sits in it. Config `ramVehicles`. |
| Shields | A raised shield takes the blow but is **battered aside** (disabled for a few seconds, as by an axe), and only part of the knockback comes through. |
| Through the wall | As Stiggy did: at a full charge in the open it **smashes through weak walls** in its way - planks, wooden slabs, stairs, trapdoors, doors, fences and gates, glass and panes, wool, hay, mud brick, barrels, iron bars (`#prehistoricreborn:pachycephalosaurus_rammable`; needs `mobGriefing` and `smashBlocks`). Stone stops it: it **reels** from the impact. Config `ramWalls`. (Doors and fences no longer vanish at a mere bump while it chases you: it rams them down - next row. Charging after someone under a roof, it smashes nothing.) |
| Taunting it | **Hit it**, **throw or shoot anything at it** that hits (even a harmless snowball or egg, a splash potion, a fishing hook), **keep coming after its warning display**, or make a **loud noise** near it (ring a bell, blow a goat horn, play a note block - within 16 blocks) and it **holds a grudge** against you for 2 minutes (Jade shows it): it comes after you whenever it can get at you, within ~24 blocks. Creative players are never targeted. Config `grudgeSeconds`, `tauntByProjectiles`. |
| No hiding from it | Run into a house, or behind a fence, and it **comes through the door**: it finds the way in (the door, gate, trapdoor, fence, wall, glass pane or iron bars between you - `#prehistoricreborn:pachycephalosaurus_barriers`; a plank wall only if it is straight in the way and nothing better is near), walks up and lines up square in front of it, **sizes it up** (head down, dome to the front, a snort), **paws the ground** (two scrapes of a hind foot, dirt kicked up), **backs off** for a run-up and **charges**. The dome hits with a crack: the barrier **cracks a little further** (the block-breaking overlay, splinters, a door groans as when zombies batter it) and the animal **recoils**, **shakes its head**, backs off and charges again - **glass pane 1 ram, wooden fence or gate 2, wooden door 3, cobblestone wall 4, iron door 6** (config `barrierToughness`; iron doors config `ramIronDoors`). The last ram **smashes it** (it drops as an item - config `barrierDrops`): it lurches through, tosses its head with a bellow - whoever hid right behind it takes the full ram - then **barges in**: a lunge off the mark, then head low and dome first, straight in through the middle of the doorway (it is as narrow as its trunk, 0.6 blocks: a doorway, even past the panel of an open door, a gate or a gap in a fence). Inside, it **chases you room to room** and butts you with the dome; shut another door behind you and that one goes the same way. Back out in the open, the ordinary fight takes over. It finds its footing as you would: a door up a step or a stair, a slab threshold, a doormat or rugs, double doors. It never breaks anything but the barrier it rams - not the walls of your house, not even charging after you indoors. Stone walls stop it. A herd doesn't pile onto one door: one batters it, the others follow it in. Config `barrierRam`. |
| mobGriefing off | It never breaks a block: a **wooden door, fence gate or wooden trapdoor** it **pushes open with its dome** (head lowered to the door, a shove, then it peers through) and barges in after you. A fence, a wall, a pane or an **iron door** - nothing it can open - it **rams in vain** (a thud, no cracks; config `futileRams`, 2) and then gives up on it. (`smashBlocks` off works the same way.) |
| Loud noises | A **bell** rung, a **goat horn** blown, a **note block** played within 16 blocks (config `hearsNoises`, `noiseRange`): it stops, **draws itself up and listens** - head up, cocked one way then the other - turns toward it and goes to see; if the noise came from **the other side of a door or fence**, it rams through to it. Whoever made the noise earns a grudge. A bell rung **over and over** (a redstone clock, a villager, a player spamming it, several bells, note blocks on a clock) still draws it, but its **angry call** - the threat snort, the bellow, the head toss, the listening stance - comes **at most once every 15 seconds** per animal (config `noiseCallCooldownSeconds`), and a herd **takes turns** instead of all calling at once. Real blows aren't limited: hit it and it calls as ever. |
| Animations | All its own (PachycephalosaurusPoser, over the shared rig): the listening stance, the ramming stance (crouched, neck out level with the back, the head bowed so the dome leads, the tail held straight back), the pawing (weight on one leg, the other foot lifting, reaching, clawing back through the dirt and kicking it up), backing up and the head-down charge, the impact (the head snaps up, the neck buckles, the body is thrown back over its feet and rocks, a wave runs down the tail, eyes squeezed shut, heavier on iron or stone), the dazed head shake, the lurch through and the head toss, the nudge, and barging in (the lunge off the mark, then head ducked low under the lintel, shoulders driving, the tail held out straight behind). Both feet stay planted through all of it (leg IK). |
| The thick skull | Blows and shots **from the front glance off the dome**: 35 % of the damage is turned aside (config `domeProtection`) - hit it from the side. |
| Contests | Palaeontology (the healed lesions on real domes, and the old debate: head to head, or flank butting?): now and then two healthy adult males square up, head bobbing, then **back off and run at each other** - the domes meet with a crack, both reel back, and again - or one **butts the other's flank** and shoves it aside. After a few clashes one gives way (it backs off; the winner bellows). Nobody is killed. Config `contests`. |
| Prey | A hungry big hunter (T. rex, Giganotosaurus, Allosaurus...) takes a calf, or a lone or weak adult - and the herd rams it. |
| Calves | A calf **imprints** on the player who hatches it or first feeds it, follows them about and loves being petted (the herbivores' imprinting, as Camp Cretaceous' campers befriended their dinosaurs); grown up it never rams them and defends them. Never tameable. |
| Sexes | Male and female. A well-fed pair lays thick, chalky cream eggs mottled grey-brown. Lab formula: **Chicken + Goat + Sheep** (a ram's genes). |
| Colours | **Lost World** (the film: dark brown with slate-blue bands over the back, a tan belly, a pale dome flecked with brown), **Hell Creek** (olive-brown, faint bands, a cream belly, a sandy dome), **Crimson Crown** (the dome as a display: grey-brown with pale speckles and a crown flushed deep red) and **Badlands** (rusty ochre barred dark brown, a bone-white dome with dark knobs). A calf takes a parent's colours. |

**Sounds:** the eight Pachycephalosaurus recordings (`tools/sound_library/dinosaurs/pachycephalosaurus/`): its
grunts, calls, threat snorts, hurt and death cries, the grunt of the ram and the calves' bleats (the same recordings at
other pitches); the crack of the dome and its footsteps from the shared stomp recordings.

**Pictures:** [`docs/images/pachycephalosaurus/`](docs/images/pachycephalosaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[pachycephalosaurus]`:** `territorial`, `warnRadius`, `ramKnockback`, `ramVehicles`, `ramWalls`, `contests`, `domeProtection`, `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`, `barrierRam`, `grudgeSeconds`, `tauntByProjectiles`, `hearsNoises`, `noiseRange`, `noiseCallCooldownSeconds`, `ramIronDoors`, `barrierToughness`, `barrierDrops`, `futileRams`.

**Logs:** "WARNS … off", "CHARGES the intruder …", "squares up to CHARGE …", "RAMS …", "rams … out of …", "DENTS …", "charges into a WALL - staggers", "… and … square up - a HEAD-BUTTING CONTEST", "wins the contest - … backs off", "IMPRINTS on …", "holds a GRUDGE against …", "hears a bell / goat horn / note block at … - LISTENS", "goes for the … at … to get at …", "rams the … (n of m)", "SMASHES through the …", "bursts through onto …", "pushes the … open with its dome", "rams the … - in vain", "can't get through the … - gives up".

### Hypsilophodon

*Hypsilophodon foxii* ("high-ridged tooth") of the Early Cretaceous Wessex Formation, the Isle of Wight (about 125
million years ago): a small, fast plant-eater about 1.8-2 m long - most of it a stiff tail held straight out (ossified
tendons), the hips at your knee, about 20 kg - a gazelle of the fern brakes. Its own model on the shared biped rig (the
Gallimimus' frame, small), at its real size: a short, deep head with a **very big eye** under a bony brow, a short horny
**beak** with little peg teeth behind it, **fleshy cheeks** over its tooth rows (it chewed its food), a short neck,
a compact plant-eater's belly, **long runner's legs** (the shin longer than the thigh), short five-fingered arms and a
row of small scales down the back. The Jurassic World skin adds a shaggy feather coat. A tameable **small pet**, built
on the shared small-pet code (`entity/pet/SmallPetDinosaur`).

| | |
|---|---|
| Body | Hips about 0.53 blocks up, ~1.85 blocks from beak to tail tip, 10 health, a 1.5 kick. Fast (0.4), steps up a full block, turns on the spot. |
| A herbivore | It **never hunts**. It crops **ferns** (its favourite), grass and flowers, **grubs up roots** (rooted dirt, hanging roots, the roots under the turf - the grass turns to dirt) and eats berries and fruit lying about - and **chews every mouthful a long time** (the cheeks). Hungry wild ones **raid farms**: ripe carrots, potatoes, beetroots and berry bushes (`mobGriefing`). Config `cropRaiding`. |
| The lookout | A wild **herd** keeps together, and one of them always stands tall on **lookout** - head up, turning about, stretching its neck - while the others feed; the duty goes round every half minute, and the lookout **stays awake at night**. The lookout sees threats 28 blocks off, the others 16 - and only 9 with their heads down feeding. Jade shows who is on watch. Config `herdAlarm`. |
| The alarm | Whoever spots a **hunting dinosaur, a monster, a wolf, a fox** or a player **running at them** honks the **alarm** - and the whole herd bolts. A predator chasing one sets the whole herd running too. |
| The zig-zag sprint | Running for its life it **cuts sharply left and right** every few strides, bounding - and a blow aimed at it in the middle of a cut **misses 40 % of the time** (a predator's bite too). Config `zigzagEscape`. |
| Timid | It runs from anyone walking up to it. **Sneak** up slowly - or **hold out sweet berries or carrots** and it stays, head cocked, to look at you. Cornered alone it kicks back. |
| Prey | Every hunter takes it when hungry; its hatchlings are spared. |
| Taming and diet | **Sweet berries or carrots** (its favourites: about **1 in 3**; a tamed pair fed them breeds), **potatoes, beetroots, apples, glow berries, melon** (about 1 in 7), **wheat, kelp** (rarely), **ferns, grass, seeds, hanging roots** (treats that never win it over). |
| The running mate (pet) | **Sprint with it at your side** (within 8 blocks) and its pace is catching: you get **Speed I** while you run together. Config `runningMate`. |
| The forager (pet) | Every few minutes, on soil, it **scratches in the ground and digs up a root** - a carrot, a potato or a beetroot - and **brings it to your feet**. Config `foraging`. |
| The pathfinder (pet) | **Show it a compass** and it **leads you home** to your bed / respawn point (or the world spawn); a **lodestone compass**, to its lodestone; a **recovery compass**, to where you last died. It runs a stretch ahead (any distance, picking its way 14 blocks at a time and round obstacles), **stops, looks back and calls** until you catch up, and tells you how far there is to go. Show it the compass again to stop; it gives up if you leave it 72 blocks behind or after 10 minutes. Not to another dimension. Config `pathfinder`. |
| The sentinel (pet) | A **big predator** coming near you gets an **alarm honk** and a message ("… honks an alarm: Tyrannosaurus rex!"). |
| Sexes | Male and female; a pair lays **two to four elongated, pale eggs** standing upright in a ring in a scrape. Lab formula: **Chicken + Rabbit + Goat**. |
| Colours | **Jurassic World** (Mattel's figure: dark red with amber stripes and belly, a shaggy feather coat down the back, feathered thighs and tail - the only feathered skin), **Wessex** (olive green, dark-striped, countershaded pale below, like a forest antelope), **Dappled** (warm fawn with dark dapples, like a fawn in the undergrowth) and **Slate** (blue-grey barred dark, a pale throat). A hatchling takes a parent's colours. |

**Sounds:** the Hypsilophodon recordings (`tools/sound_library/dinosaurs/hypsilophodon/`): its chirrups, the
honking call (and the same calls, shriller, as the alarm), a lower threat call, kicks (the hurt cries, clipped), hurt
squeals and, deeper, the death cry. Its footsteps are the step sound of whatever it runs over.

**Pictures:** [`docs/images/hypsilophodon/`](docs/images/hypsilophodon) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[hypsilophodon]`:** `naturalBreeding`, `taming`, `zigzagEscape`, `herdAlarm`, `runningMate`, `foraging`, `pathfinder`, `cropRaiding`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "TAMED by …", "sounds the alarm at … - N more bolt", "jinks - …'s blow misses", "forages on …", "scratches for roots", "digs up …", "leads … to bed/spawn/lodestone/death …", "stops leading the way (…)".

### Therizinosaurus

The "scythe lizard" of the Late Cretaceous Nemegt Formation (Mongolia) - a huge, pot-bellied, feathered plant-eater
with the longest claws of any animal known, up to a metre long - and the shaggy giant of *Jurassic World Dominion*:
Claire in its forest, hiding in a pool as it leans over her, beak inches from her face, unable to see her because she
keeps still; and the final fight, where it drives its claws through the Giganotosaurus. A **small head** with a
toothless keratin beak and small eyes on a long, thick neck carried high; a **big, deep, pot-bellied body** carried
steeply upright on very broad hips; stout legs with a broad **four-toed** foot; **long, powerful arms** with three
huge, flattened, gently curved **scythe claws**; a short tail; a **shaggy coat of hair-like plumes** on every skin
(bare, scaly face, shins and feet). Built on the shared **herbivore brain** and the shared biped rig (the Gallimimus'
frame, its own model), plus:

| | |
|---|---|
| Body | Hips ~2.6 blocks up, the head ~5.4 blocks up, ~8.5 blocks from beak to tail tip, **150 health**, armor 7, a 14-damage claw slash. Slow and heavy (movement speed 0.25), hard to knock back. |
| The claw slash | It fights with its arms: a sweeping slash that hits **everything in the arc in front of it** (7.5 blocks' reach at full size), **cuts deep** - a bleeding **Laceration** that deepens with every slash (milk cures it) - **rips a raised shield aside** (like an axe) and **shears through** leaves, vines, cobwebs and glass panes in its way (needs mobGriefing). Its charge ends in a slash too. Config `clawsBleed`. |
| The impale | Against a **big** opponent (a T. rex, a Giganotosaurus, a ravager...) it rears up and drives **both arms in together** - the claws go right through: **x2.5 damage**, a deep wound, the victim **pinned** in place (it staggers), and a bellow over the fallen giant. Every 8-12 seconds; more often on a wounded foe. A healthy adult is a match for a T. rex or a Giganotosaurus. Config `impale`. |
| Territorial | As in *Dominion*: come within **14 blocks** and it rears up, **flings its arms wide with the claws out** and hisses; back off (sneaking shrinks the circle) or it **charges** (inside half of it, or if you hang about). Calves about make it touchier. Config `territorial`, `warnRadius`. |
| Near-blind | Its eyes only pick up **movement** (and see half as far as a hunter's). **Keep still - and quiet - and it loses you**, even close up: it goes to where it last saw you, leans in and sniffs about, and after ~7 seconds gives up. Move, make a noise (it **hears very well**: a sound locates you for a few seconds), hit it or touch it and it is on you again. It never notices a still player at all - warning or not. Config `movementVision`. |
| A browser | It never hunts. It feeds high - leaves up to 7 blocks up - **pulling the branch down to its beak with one long arm** and stripping it (a stick or an apple may drop); it grazes ferns, bushes and crops too. Hand-feed it **leaves**, fruit, berries or bamboo (it heals; a well-fed pair breeds). |
| Habits | It **sits on its haunches** to rest, like a giant bird. Mostly solitary: two or three at most keep together. Males size each other up with claw displays. |
| No easy prey | The big predators take a **calf**, or an adult that is **badly wounded (under 30 %) and alone** - never a healthy one. A predator that comes close is faced and fought. |
| Calves | A calf **imprints** on the player who hatches it or first feeds it, follows them about and, grown, never warns them off. Never tameable. |
| Sexes | Male and female. A well-fed pair lays big, rounded, thick-shelled cream eggs mottled grey-brown. Lab formula (stage 2): **Gallimimus + Panda + Polar Bear**. |
| Colours | **Dominion** (the film: dark chocolate-brown plumes, sooty at the tips, grey-brown face and legs, black claws), **Nemegt** (sandy ochre barred with brown), **Russet** (a rufous red-brown coat with a pale throat) and **Pied** (black and white, after the panda of its formula: white neck, body and tail, black shoulders, arms, thighs and tail tip). A calf takes a parent's colours. |

**Sounds:** the seven Therizinosaurus recordings (`tools/sound_library/dinosaurs/therizinosaurus/`): its idle
grumbles, the roar, the warning hiss, the grunts of the slash and the calves' calls (the same recordings at other
pitches), its hurt and death cries; heavy footsteps from the shared stomp recordings.

**Pictures:** [`docs/images/therizinosaurus/`](docs/images/therizinosaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[therizinosaurus]`:** `territorial`, `warnRadius`, `movementVision`, `clawsBleed`, `impale`, `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "WARNS … off", "CHARGES the intruder …", "rears up to IMPALE …", "IMPALES …", "charges home - SLASHES …", "LOSES … (it keeps still)", "finds … again", "gives up on … - it never saw it move again", "IMPRINTS on …".

### Parasaurolophus

The crested duck-bill of the Late Cretaceous (*P. walkeri* of Alberta; *P. tubicen* and *P. cyrtocristatus* of New
Mexico) and the **first hadrosaur**: the herds of *Jurassic Park III* (running with the raptors at their heels), the
animal the hunters round up in *The Lost World*, the Gyrosphere valley's mixed herds in *Jurassic World* and *Camp
Cretaceous*, the stampede from the eruption in *Fallen Kingdom*. A long head ending in a broad, flat **duck bill**, the
**long tube crest** sweeping back from the skull well past the head (a hollow resonating chamber: palaeontologists
think it made its calls carry), an S-curved neck, a deep body highest over the hips, long hind legs with three hoofed
toes, slender fore legs ending in a hoof-like "mitten", a long, deep tail held out straight, a low ridge along the
back, pebbly skin with rows of tubercles. It is the first animal on the shared **hadrosaur rig** and **hadrosaur brain**
(below), on top of the herbivore brain, plus:

| | |
|---|---|
| Body | About 2.65 blocks at the hip, the crest ~4 blocks up, ~11 blocks from bill to tail tip; **80 health, armor 4**. Tail swing / kick / rearing strike 7. It **walks and grazes on all fours and runs on two legs** - and rears up to call, to browse and to strike. |
| Grazing | It never hunts. It crops grass, ferns, flowers, berry bushes and **ripe crops**, and **rears up on its hind legs to browse leaves** up to 4 blocks high. Feed it wheat, ferns, berries or apples by hand. It drinks at rivers and swims. |
| The herd | Adults follow the oldest adult; they keep in touch with low **contact calls**, and one that strays calls and is **answered** by the leader. **Mixed herds**: one with no herd of its own joins whatever other plant-eaters are near (a Triceratops herd, say) and follows their leader - the Gyrosphere valley. |
| The alarm call | The herd keeps watch with keen eyes (32 blocks). The first to spot a predator **rears up and sounds its crest**: a long, low note that carries ~130 blocks. **Every plant-eater within 48 blocks** runs (the big ones that stand their ground, like the Triceratops, turn to face the danger), **vanilla animals scatter**, and players up to 96 blocks away are told "You hear a Parasaurolophus sound the alarm to the north-east!" - something is hunting there. A predator already close gets a short honk on the run. Config `alarmRadius`, `alarmMessages`. |
| The stampede | The herd runs **as one, up on two legs**, bending its line toward where the rest of the fleeing herd runs. It **bowls over** what is in its way - people and smaller animals knocked aside and hurt - and **tramples** flowers, crops, saplings, fences and gates (mobGriefing and `smashBlocks` permitting; config `trample`). A long chase **winds** it: exhausted, it can only trot until it has its breath back (how the hunters ran it down in *The Lost World*). |
| Fighting back | It runs from big hunters. Something **small** that attacks it - a raptor, a wolf, you - is fought while it is healthy: the **tail swung** into it from behind, a **kick** to the side, and in front the **rearing strike** (up on its hind legs and down on you with its fore feet). It doesn't chase far. |
| Prey | The **favourite prey of the big hunters**: a hungry Allosaurus, Carnotaurus, T. rex... takes an adult; raptors and other small hunters a lone or weak one; anything bigger a calf. |
| Calves | A calf has only a small bump of a crest (like the juvenile "Joe"); it runs to the adults when danger comes. It **imprints** on the player who hatches it or first feeds it, follows them about and loves being **petted**. Never tameable: it is far too big. |
| Sexes | Male and female. A well-fed pair lays oval sage-cream eggs speckled olive. Lab formula: **Chicken + Cow + Horse** (it is the parent of the Corythosaurus, Lambeosaurus and Edmontosaurus formulas). |
| Colours | **Isla Sorna** (the films: tan-brown with dark stripes over the back and tail, an orange-red crest banded dark), **Walkeri** (olive green dappled paler, a crimson crest with a pale tip), **Tubicen** (sandy ochre banded rust, a slate-blue crest striped white) and **Dusk** (slate grey with a dark back, a golden crest with a black band). A calf takes a parent's colours. |

**Sounds:** the six Parasaurolophus recordings (`tools/sound_library/dinosaurs/parasaurolophus/`): its two crest
calls (the long one is the far-carrying alarm), its grunts, a calf's bleat and the grunt of a strike (the same
recordings at other pitches), its hurt and death cries; heavy footsteps from the shared stomp recordings.

**Pictures:** [`docs/images/parasaurolophus/`](docs/images/parasaurolophus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[hadrosaurs]`:** `alarmRadius`, `alarmMessages`, `trample`. **`[parasaurolophus]`:** `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "sounds the ALARM CALL", "RUNS from …", "takes on …", "IMPRINTS on …"; bowling things over in a stampede is logged at debug level.

### Corythosaurus

The "helmet lizard" (*C. casuarius*) of Alberta's Dinosaur Park Formation, the **second hadrosaur**: part of the
duck-bill herds of *Jurassic Park III* (the stampede Alan Grant ran into to lose the raptors), the hadrosaur of the
*Jurassic World Evolution* games and the *Jurassic Park* Visitor Centre mural. A short head with a small, narrow
**duck bill** under a tall, rounded, plate-like **helmet crest** (a Corinthian helmet, or a cassowary's casque -
*casuarius*) - hollow, its looping nasal passages a resonating chamber for a deep, booming call; the crest was a
visual display too, bigger in males. A deep body made taller by long spines over the back and hips, long hind legs
and slender "mitten" fore legs, a very deep tail. Its own model on the shared **hadrosaur rig** and **hadrosaur brain**
(it does everything the Parasaurolophus does - the alarm call, the stampede, mixed herds, fighting back), plus:

| | |
|---|---|
| Body | About 2.6 blocks at the hip, the helmet ~3.9 blocks up, ~10 blocks from bill to tail tip; **85 health, armor 4**. Tail swing / kick / rearing strike 7. Walks and grazes on all fours, runs on two legs. |
| The booming call | Its herd's contact call is a deep **boom** that carries ~80 blocks: herd mates (and calves) within **72 blocks** that have strayed head back to the caller, and some answer. **Every animal has its own voice** (the crests differ); a **calf's voice is high and deepens as it grows**, a female's is a little higher than a male's. |
| The breeding display | In the **breeding season** - the three days around each full moon - or when in love, a grown, healthy **male's crest flushes in bright breeding colours** (an overlay fades in over the crest). He **shows it off** to the nearest female: half up on his hind legs, the head turned side-on and nodding, a boom at the end; she answers, and a well-fed pair may be **won over** (both fall in love and breed). A **rival male** in colours answers with his own display: the weaker (the more hurt, or the younger) backs down and walks off. No blood is spilt. |
| Rivers and coasts | It **swims well** (nearly its walking speed in water). Running from a **land predator** with deep water within ~22 blocks, it **takes to the water** and swims out, keeping the water between itself and the hunter until the danger has passed - not from the swimmers (Baryonyx, Spinosaurus, Ceratosaurus, Mosasaurus), and it gives up if the hunter follows it in and closes. |
| Herds | Big herds; alone, it joins **another duck-bill's herd first** (Corythosaurus and Parasaurolophus run together, as in *Jurassic Park III*), any plant-eaters' after. |
| Food | Grazes and browses like the Parasaurolophus; hand-feed it the usual plant food or **spruce, glow berries and seeds** (a fossil Corythosaurus had conifer needles, fruit and seeds in its gut). |
| Sexes | Male and female. A well-fed pair lays round stone-grey eggs blotched rusty brown. Lab formula (stage 2): **Parasaurolophus + Parrot + Sheep**. |
| Colours | **Isla Sorna** (*Jurassic Park III* / *Evolution*: olive green mottled dark yellow, a cream-tan belly lined dark grey, a rosy helmet streaked light grey), **Casuarius** (glossy brown-black, a blue casque edged scarlet, like the cassowary), **Delta** (olive-brown barred paler, an ochre helmet barred dark) and **Red Deer** (rust-tan mottled dark brown, a cream helmet rimmed crimson). Each has its breeding-colour overlay. A calf takes a parent's colours and has only a small bump of a crest. |

**Sounds:** the ten Corythosaurus recordings (`tools/sound_library/dinosaurs/corythosaurus/`), whole: its calling
recording and a living call taken down and low-passed for the deep boom (deepest for the display), its threat call as
the alarm, its grunts, hurt and death cries, a calf's voice (the living calls pitched up); heavy footsteps from the
shared stomp recordings.

**Pictures:** [`docs/images/corythosaurus/`](docs/images/corythosaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[corythosaurus]`:** `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`, `boomRadius`, `crestDisplay`,
`waterRefuge` (and the shared `[hadrosaurs]`).

**Logs:** "takes to the WATER to escape …", "shows his crest to …", "won … over with his display", "Display duel: …";
the boom gathering the herd is logged at debug level.

### Edmontosaurus

The big **crestless** duck-bill of the very end of the Cretaceous (*E. annectens* of Hell Creek, *E. regalis* of
Alberta), one of the largest hadrosaurs at ~12 m - and the **Tyrannosaurus' favourite prey**: the herds the T. rex
hunts in *Walking with Dinosaurs* and *Prehistoric Planet*, a herd animal of *Jurassic World Evolution* and *Dinosaur
King*. A long, low head with no bony crest ending in the broadest **duck bill** of them all, a big hollow round each
nostril (the circumnarial depression - perhaps an inflatable sac to bellow through), hundreds of grinding teeth in its
cheeks; a grown **male wears a soft, fleshy comb** on the head (the *E. regalis* "rooster comb" found in 2013). A long
thick neck, a deep body, a crenellated frill of skin along the back and tail (the "mummies"), a long, deep tail. Its
own model on the shared **hadrosaur rig** and **hadrosaur brain** (the alarm call, the stampede on two legs, mixed
herds, fighting back with tail, kick and rearing strike), plus:

| | |
|---|---|
| Body | About 3.2 blocks at the hip, the head ~4.5 blocks up, ~14 blocks from bill to tail tip - the biggest duck-bill; **120 health, armor 5**. Tail swing / kick / rearing strike 9. Walks and grazes on all fours, runs on two legs; swims. |
| The comb | Only **grown males** have it (females and calves are bare-headed). It **flushes bright** (an overlay fades in) in the **breeding season** - the three days around each full moon - when in love, and in a stand-off. A flushed male **shows it off** to the nearest female (half up, head side-on, a bellow) and a well-fed pair may be **won over** (both fall in love and breed). |
| The bellow | Its nasal sacs **swell** as it calls - the bellow, the contact call and the display. |
| The stand-off | *Walking with Dinosaurs*: a healthy herd of **three or more adults** doesn't bolt the moment a big hunter shows itself - the adults **bunch up and face it**, the **males bellow** with their combs flushed, the **females rear up and flail**. If the hunter **comes on** (~8 blocks), **goes for the herd**, **attacks** - or after a few seconds when their nerve breaks - **one breaks ranks and the whole herd stampedes** after it, calves and all. Config `standoff`. |
| The tail that survived a T. rex | Fossil Edmontosaurus tails carry **healed T. rex bites**. A big hunter's bite **from behind** often (60 %) lands on its thick, tendon-stiffened tail: **half damage**, it lurches forward out of the jaws and runs - and from then on carries the **healed scars** (tooth-row scars drawn over the tail; Jade counts the bites it has survived). Config `tailBiteChance`. |
| Migration | **Enormous herds** (up to 30; the bonebeds, *WWD*'s "Journey North", *Prehistoric Planet*'s Arctic herds). Every **3 days** the herd's leader takes the herd **~160 blocks** across country, a leg at a time, waiting for the stragglers; the next time it heads back the other way. Hunger, danger and night interrupt it; it resumes where it stopped. Config `migration`, `migrationDays`, `migrationDistance`. |
| The grinder | Hundreds of teeth in its dental batteries: it grazes and browses like the other duck-bills, and **tough food - conifer needles, leaves, dry scrub - does it more good** (extra healing). Hand-feed it the usual plant food or **spruce leaves and saplings, sticks, dead bushes**. |
| Water | It **swims** well, and running from a **land predator** with deep water near it **takes to the water** (not from the swimmers). Config `waterRefuge`. |
| Prey | The **T. rex' staple**: a T. rex takes an adult as soon as it is peckish; other big hunters when hungry, raptors a lone or weak one, anything bigger a calf. |
| Sexes | Male and female. A well-fed pair lays big round, pebbly olive-grey eggs speckled dark brown. Lab formula (stage 2): **Parasaurolophus + Cow + Turtle**. |
| Colours | **Evolution** (*Jurassic World Evolution*: olive-green banded dark brown, a cream belly, a red comb), **Regalis** (slate-grey back, buff flanks, a scarlet "rooster comb"), **Hell Creek** (warm brown dappled darker, a rusty-orange comb) and **Arctic** (*Prehistoric Planet*'s Alaskan herds: pale ash-grey mottled charcoal, a wine-red comb). Each has its comb-flush overlay. A calf takes a parent's colours. |

**Sounds:** the eleven Edmontosaurus recordings (`tools/sound_library/dinosaurs/edmontosaurus/`), whole: its
calling recording as the contact call, its threat call as the alarm, the bellow (calling and threat taken down and
low-passed), its grunts, hurt and death cries, a calf's voice (living calls pitched up); heavy footsteps from the
shared stomp recordings.

**Pictures:** [`docs/images/edmontosaurus/`](docs/images/edmontosaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[edmontosaurus]`:** `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`, `combDisplay`, `standoff`,
`tailBiteChance`, `migration`, `migrationDays`, `migrationDistance`, `waterRefuge` (and the shared `[hadrosaurs]`).

**Logs:** "… and its herd STAND OFF against …", "BREAKS RANKS (…) - the herd stampedes from …", "takes …'s bite on its
TAIL and tears free", "leads its herd … on a MIGRATION toward …", "herd has MIGRATED", "shows his comb to …", "won …
over with his comb"; grinding tough food is logged at debug level.

### Lambeosaurus

"Lambe's lizard" (*L. lambei*) of Alberta's Dinosaur Park Formation, the **third hadrosaur** and the biggest of the
crested ones (*L. magnicristatus* bigger still): one of the duck-bills InGen bred for the parks in the games (*Jurassic
Park III: Park Builder*, *Jurassic World Alive*), living on the coasts and river deltas of the Late Cretaceous. A long,
low head with a broad **duck bill** under the **hatchet crest** - a tall, hollow, squarish blade over the snout (the
axe head; its looping nasal passages a resonating chamber for a voice of its own) and a solid bony **spur** running
back and up from it (the handle). A deep, tall-spined body, long hind legs and slender "mitten" fore legs, a long
deep tail. Its own model on the shared **hadrosaur rig** and **hadrosaur brain** (it does everything the
Parasaurolophus does - the alarm call, the stampede, mixed herds, fighting back), plus:

| | |
|---|---|
| Body | About 2.9 blocks at the hip, the hatchet ~4.3 blocks up, ~11 blocks from bill to tail tip - the biggest duck-bill; **95 health, armor 4**. Tail swing / kick / rearing strike 8. Walks and grazes on all fours, runs - and keeps watch - on two legs. |
| Sentinels | A herd of **three or more** grown animals posts a **sentinel**: one (two in a herd of eight or more) **stands up on its hind legs**, head held high, turning to scan the country while the others feed. A sentinel spots **any predator it can see within 64 blocks** (the feeding herd only notices hunters close by or already coming for it) and sounds the alarm early. **They take turns**: after ~45 seconds, or once it is hungry, the sentinel calls and the herd mate that has gone **longest without a turn** takes over, and it goes to feed. **At night** the herd sleeps and the sentinel stays awake - at the change of watch it **wakes the next one**. Running, fighting or badly hurt, the watch is broken off. |
| Two alarm calls | For a **big hunter**, the crest's long note: the herd and every plant-eater around runs (the hadrosaur alarm - players far off are told the direction). For a **small hunter** (a lone raptor, a wolf, a Dilophosaurus, a Herrerasaurus), the **honking threat call**: the herd **mobs** it - the grown animals near it go for it with kicks, tail swings and rearing strikes, the rest face it in a threat display, the **calves run**. A **pack** (four or more), or a herd too small to stand together (fewer than three, or under twice the hunters), still runs. A small hunter far off is only watched. |
| Coasts and rivers | It **swims well**. Running from a **land predator** with deep water near, it **takes to the water** and swims out - not from the swimmers (Baryonyx, Spinosaurus, Ceratosaurus, Mosasaurus). Water is no obstacle to its pathfinding. |
| Food | Flowering plants and berries: grazing, it **picks out ripe berry bushes and flowers** (and flowering azalea) before grass, and browses leaves on its hind legs. Hand-feed it the usual plant food, **berries, glow berries or flowers**. |
| Herds | Big herds; alone, it joins **another duck-bill's herd first** (it runs with the Parasaurolophus and Corythosaurus), any plant-eaters' after. Prey of the big hunters (a hungry T. rex, Giganotosaurus, Spinosaurus...); raptors take only a lone or weak one. |
| Sexes | Male and female. A well-fed pair lays big round, pale buff eggs streaked dark brown. Lab formula (stage 2): **Parasaurolophus + Goat + Llama**. |
| Colours | **Isla Sorna** (the films' islands; *Jurassic World Alive*'s tan with dark brown markings, a cream belly, an orange hatchet), **Lambei** (sage green dappled olive, a mustard-yellow hatchet rimmed black), **Magnicristatus** (deep chestnut, an ivory hatchet barred crimson) and **Estuary** (slate blue-grey countershaded white, a teal hatchet streaked white). A calf takes a parent's colours and has only a small bump of a crest. |

**Sounds:** the fifteen Lambeosaurus recordings (`tools/sound_library/dinosaurs/lambeosaurus/`), whole: its
calling recording as the crest's alarm note and, taken down and low-passed, the contact call (the change of watch);
its two threat calls for mobbing a small hunter; its grunts, hurt and death cries; a calf's voice (the living calls
pitched up). Every animal has its own voice; a calf's deepens as it grows. Heavy footsteps from the shared stomp
recordings.

Its pictures in all four colours: [`docs/images/lambeosaurus/variants/`](docs/images/lambeosaurus/variants). The
standing-sentinel pose can be drawn with `python tools/docs_images/render.py lambeosaurus --poses` (into `build/docs_images/`).

**Pictures:** [`docs/images/lambeosaurus/`](docs/images/lambeosaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[lambeosaurus]`:** `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`, `sentinels`, `sentinelRange`,
`sentinelHerdSize`, `watchSeconds`, `mobbing`, `waterRefuge` (and the shared `[hadrosaurs]`).

**Logs:** "stands SENTINEL for its herd", "hands the watch over to …", "honks the THREAT call: the herd mobs …",
"takes to the WATER to escape …"; a sentinel spotting a hunter is logged at debug level.

### Brachiosaurus

*Jurassic Park*'s first dinosaur - the one that rears up to the tree tops as the jeeps stop - and the **first
sauropod**, at the **true scale**: about **13 blocks** to the top of its head and **22 blocks** from nose to tail, the
tallest animal in the mod (a T. rex comes up to its shoulder). The "arm lizard": fore legs much longer than the hind
legs, so the back slopes up to high withers and the long neck (eight segments) is carried steeply, like a giraffe's;
a small head with the high bony **nasal arch** (the nostrils on top of it, Giraffatitan-style as in the films),
chisel-like teeth, pillar legs with elephant feet (three claws behind, only a thumb claw in front), a fairly short
thick tail, and a low ridge of rounded scales down the back. It is built on the herbivore brain and the quadruped rig
with the shared **sauropod body** and **sauropod animation layer** (see [Shared systems](#sauropod-body-and-animation-layer)), plus:

| | |
|---|---|
| Body | ~13 blocks to the top of the head, ~22 long; **300 health, armor 8** (toughness 4), can't be knocked back. The hitbox is the body (4 wide, 6.5 to the withers); the head, the neck and the tail have their **own hitboxes that follow the neck** - hit, shoot or right-click its head 13 blocks up. A hatchling is goose-sized. |
| Browsing the tree tops | Leaves are its favourite food: it walks up to a tree and eats the leaves off it, the neck stretched up to them. Leaves out of reach it gets by **rearing up on its hind legs** (~17 blocks up) - and it comes down with a **ground-shaking thud**: dust, everything close jolted and slowed, the camera shaking. It also lowers its neck to graze grass, ferns and crops, and drinks at the water's edge. |
| Hand-feeding | Hold out leaves (or wheat, an apple, berries...) from a tree, a tower or a wall: it **brings its head to you**, the neck reaching to your height. Right-click its head to feed it. Up close, it may **sneeze all over you** (Lex in the tree, *Jurassic Park*). Config `sneeze`. |
| The herd song | Now and then - at dawn and dusk most of all - one **calls** and the herd **answers in turn** ("they're singing"). **Blow a goat horn** near one and it calls back and comes over to see you (Grant's imitation). |
| Left behind | A Brachiosaurus that imprinted on you as a calf follows you to the shore when you **sail (or ride) away**, rears up and **calls after you** - the dock in *Fallen Kingdom*. |
| Huge but gentle | It never warns you off or attacks first. Hurt it, its calf or its herd and it fights back: the **tail swing** sweeps whatever is behind or beside it, and up close in front it **rears up and stomps down** (1.6x, the thud). It doesn't chase far. |
| Feet and forests | Walking, its feet **crush flowers, grass, saplings and crops** and tread on chicken-sized animals that don't get out of the way (config `trample`, mobGriefing); it **pushes through the canopy**, breaking the leaves its body and neck walk into (breakLeaves). Navigation for a 4-block-wide body: when the pathfinder can't find a full path, it steers straight for the goal through the leaves, and gives up if it is really stuck. |
| Predators | Nothing hunts a healthy adult except the **biggest lab hybrids** (and only a weak or lone one); its **calves are prey** - they run to the adults, and the herd defends them. |
| Calves | A calf imprints on whoever hatches it or first feeds it, follows them about and loves being petted. Never tameable: it is far too big. |
| Sexes | Male and female; a well-fed pair lays big, round, cream eggs speckled ochre. Lab formula: **Chicken + Camel + Sniffer** (it is the parent of the Apatosaurus, Diplodocus, Camarasaurus and Dreadnoughtus formulas). |
| Colours | **Nublar** (the films: muted grey-green, darker bands down the neck, a cream throat), **Morrison** (*Brachiosaurus altithorax*'s Colorado: sandy ochre, rust bands over the back), **Tendaguru** (*Giraffatitan*'s Tanzania: chestnut patches on cream, like a giraffe) and **Highland** (elephant grey, the nasal arch flushed crimson). A calf takes a parent's. |

**Sounds:** the eight Brachiosaurus recordings (`tools/sound_library/dinosaurs/brachiosaurus/`): its hums and
long calls (the herd song), a deep rumble, a calf's call, the grunt of the tail swing and the sneeze (the same
recordings at other pitches / filtered), its hurt and death cries; the heaviest footsteps in the mod (the shared stomp
recordings, pitched down - lower still for the landing thud).

**Pictures:** [`docs/images/brachiosaurus/`](docs/images/brachiosaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[sauropods]`:** `rearing`, `sneeze`, `trample`. **`[brachiosaurus]`:** `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "REARS UP (BROWSE / STRIKE / CALL)", "comes down - THUD", "STOMPS …", "SNEEZES on …", "calls - the herd answers", "hears …'s horn - answers", "is LEFT BEHIND by … - calls after them", "no full path to … - steers straight for it".

### Diplodocus

One of the longest dinosaurs that ever lived - Late Jurassic, the Morrison Formation of North America - at the
**true scale**: about **26 blocks** from the nose to the tip of the tail, but only ~3.5 blocks at the hips and slender,
far lighter than an Apatosaurus of its length. Nothing like the Brachiosaurus: the **hind legs are longer**, so the back
is highest over the hips; the long neck (nine segments) is carried out **level**; the head is long, low and horse-like,
with the nostrils set far back on top of the skull and slender **peg teeth** only at the front of the jaws; a row of
pointed keratin **spines** runs down the neck, back and tail; each fore foot has a big **thumb claw**; and over half its
length is **tail** (eighteen segments) tapering to a thin **whiplash**. It is built on the shared sauropod body and
animation layer (see the Brachiosaurus), plus:

| | |
|---|---|
| Body | ~26 blocks long, ~3.5 at the hips, the head ~5 blocks up; **220 health, armor 5**, can't be knocked back. The hitbox is the slender body (3.2 wide, 4.4 high); the neck, head and tail have their own hitboxes that follow the neck. A hatchling is tiny. |
| The whip crack | It fights back by turning and swinging its tail - a swing that reaches **up to 13 blocks behind it**. The thick of the tail shoves you aside (0.9x); the **lash** at its end strikes with a **CRACK** like a gunshot (*supersonic sauropods*: Myhrvold & Currie) - **2x damage**, thrown far, a player left **reeling** (nausea). A wave runs down the tail and the lash snaps over at the crack. Config `whipCrack`. |
| The warning crack | A predator prowling round the herd (not yet attacking) is answered by a **crack of the tail in the air**: an ordinary predator usually thinks better of it and **gives up its quarry** (a hungry one less often; a lab hybrid never). One straight in front of it sees it **rear up** in the tripod instead, bellowing. Config `warningCrack`. |
| The tripod | It rears right up on its hind legs - much higher than a Brachiosaurus - with the **tail on the ground behind as the third leg**: for leaves out of reach (the head ~13 blocks up), to tower over a predator, and to come down on an enemy in front with its **thumb claws**: the stomp (1.6x, the thud) leaves it **bleeding** (Laceration). |
| Feeding | Its level neck **sweeps a wide arc** from one spot: grazing, it swings its head out to one side and across to the other, cropping ferns, grass and flowers all round it without a step (config `sweepFeeding`, mobGriefing). Its peg teeth **rake a branch**: one bite of leaves strips the leaves round it too (a stick or a sapling may fall). Hand-feed it leaves or ferns - up close it may sneeze on you. |
| Herds and nests (*Walking with Dinosaurs*) | Herds of up to 12, the herd song at dawn and dusk. A pair lays a **clutch of eggs at the edge of a forest** - and **leaves it**: the parents never tend the nest. |
| Hatchlings hide | The hatchlings live hidden in the forest: one in danger - or with no adults about - **runs for the cover of the trees**, and keeping still under the canopy it is **not spotted by a hunter until it comes within ~5 blocks** (Jade: "Hiding in the forest"). Config `hatchlingsHide`. |
| Predators | A healthy adult is safe from everything but the biggest lab hybrids; the hatchlings are prey (unless hidden), and the herd defends them. |
| Sexes | Male and female. Lab formula: **Brachiosaurus + Llama + Sniffer** (stage 2: hatch a Brachiosaurus first and take its DNA; it is the parent of the Mamenchisaurus and Nigersaurus formulas). |
| Colours | **Titans** (*Walking with Dinosaurs*' herds: grey-olive with darker saddles), **Morrison** (sandy tan, bold rust crossbands down the back and tail), **Fernwood** (moss green dappled with pale spots, a cream belly) and **Seismo** (*D. hallorum*, the old "Seismosaurus": rusty red-brown, dark bands). A calf takes a parent's. |

**Sounds:** the eleven Diplodocus recordings (`tools/sound_library/dinosaurs/diplodocus/`): low hums, long calls
(the herd song), a deep rumble, a hatchling's call, the grunt of the tail swing and the sneeze (the same recordings at
other pitches / filtered), its hurt and death cries; heavy footsteps (the shared stomp recordings, pitched down). The
whip crack itself is the game's own firework blast, high-pitched, played at the tip of the tail.

**Pictures:** [`docs/images/diplodocus/`](docs/images/diplodocus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[diplodocus]`:** `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`, `whipCrack`, `warningCrack`, `sweepFeeding`, `hatchlingsHide` (and the shared `[sauropods]`).

**Logs:** "WHIP CRACK hits … (… blocks behind)", "TAIL SWEEP hits …", "cracks its tail at … - a WARNING", "… is DETERRED by …'s whip crack", "rears up in the TRIPOD at …", "THUMB CLAWS …", "runs for the cover of the trees", "laid a clutch at the forest edge … - and the herd moves on".

### Apatosaurus

The whip-tailed giant of *Jurassic World*'s **Gyrosphere valley** - the herd the Indominus slaughtered, the dying one
Owen and Claire comforted, the herd that fled the eruption in *Fallen Kingdom* - at the **true scale**: about **23
blocks** from nose to the tip of its tail, the hips 4.5 blocks up, the head carried about **7 blocks** up. The second
sauropod, built on the shared **sauropod body** and animation layer, and nothing like the Brachiosaurus: its **hind legs
are longer** than its fore legs (the back is highest over the hips), the **massive, broad neck** - triangular in section,
the cervical ribs slung low along each side, a double row of low bumps on top (the split neural spines) - is held
**out in front** rather than up, the head is long, low and horse-like with the nostrils high between the eyes and peg
teeth only at the front, and the long tail thins out into a **whip**.

| | |
|---|---|
| Body | ~23 blocks long, ~7 to the top of the head; **280 health, armor 8** (toughness 4), can't be knocked back. Hitbox 4.2 wide, 5.4 tall; the head, neck and tail have their own hitboxes that follow the neck (the shared sauropod parts). A hatchling is goose-sized. |
| Grazing low to mid height | It crops grass, ferns, crops and bushes and the **lower leaves** of trees, lowering its neck to the ground - but it can't reach the tree tops and doesn't rear up to browse like a Brachiosaurus. Hand-feed it leaves, wheat or apples. |
| The whip crack | The thin end of a diplodocid tail could likely move faster than sound, like a bullwhip: its **tail swing ends in a supersonic CRACK** - a bang, a puff of shock at the whip's tip and a **shockwave** that throws everything in the sweep back and slows it; a player near the bang is left **dazed** (nausea). It also cracks its whip in the air as a **warning** at predators coming near the herd: the smaller hunters back off. Config `tailCrack`. |
| Ground-shaking footsteps | Stand near an adult as it walks past and your **camera trembles** with every footfall (the heaviest footsteps in the mod). |
| The herd mourns | When one dies, the others **gather round where it fell**, lower their heads to it and **moan** over it - a low, drawn-out call - for a minute or so (the herd killed by the Indominus). Config `mourning`. |
| Comforting the wounded | A **badly wounded** adult (under 30 % health) can be stroked with an empty hand: it calms, rumbles and its strength slowly comes back (regeneration) - Owen and Claire with the dying Apatosaurus. Jade tells you when. |
| Stampede | **Fire, lava and explosions** panic the herd (the eruption of Mount Sibo): it runs together, away from the danger, **trampling** whatever smaller stands in its way. Config `stampede`. |
| Calves in the middle | On the move a calf keeps to the **heart of the herd**, among the adults; when a predator comes, the adults **ring the calves** (`CalfRing`, config `calfRing`). |
| Peaceful, fights back | Never territorial. Hurt it, its calf or its herd and it fights: the **tail crack** behind and beside it, and up close in front the **rear-up stomp** (the shared sauropod defence). Nothing hunts a healthy adult except the biggest lab hybrids; its **calves are prey**. |
| Calves | A calf imprints on whoever hatches it or first feeds it, follows them about and loves being petted. Never tameable: it is far too big. |
| Sexes | Male and female; a well-fed pair lays big, round, grey-white eggs blotched with slate. Lab formula (Stage 2): **Brachiosaurus + Cow + Sniffer**. |
| Colours | **Jurassic World** (the films: a variable grey, darker over the back, thin pale stripes down the flanks and neck, a pale throat, blue eyes), **Morrison** (olive-brown with dark bands over the back), **Louisae** (warm russet with darker stripes, a cream belly) and **Floodplain** (dark mottled olive-green). The whip of the tail darkens to its tip. A calf takes a parent's. |

**Sounds:** the eleven Apatosaurus recordings (`tools/sound_library/dinosaurs/apatosaurus/`): its hums, the long
herd call (the mating call), the warning bellow, a deep rumble, the mourning moan, a calf's call and the grunt of the
tail crack (the same recordings at other pitches / filtered), its hurt and death cries; the shared stomp recordings for
its footsteps, pitched down. The crack itself is Minecraft's thunder crack and firework blast, pitched.

**Pictures:** [`docs/images/apatosaurus/`](docs/images/apatosaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[apatosaurus]`:** `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`, `tailCrack`, `mourning`, `stampede`, `calfRing` (and `[sauropods]`).

**Logs:** "CRACKS its whip tail at … / (a warning)", "backs off from the crack", "has died - … of the herd come to mourn", "is comforted by …", "STAMPEDES away from …", "tramples … in the stampede", "RINGS UP round … calves against …".

### Mamenchisaurus

The **longest neck of any animal that ever lived** - Late Jurassic Sichuan, China (the Shaximiao Formation; named after
the Mamenxi ferry where it was found) - at the **true scale**: about **26 blocks** long, and **half of that is neck**.
**Nineteen neck segments**, one per vertebra (no other animal has more), slender and light (the vertebrae were hollowed
out by air sacs) and braced by long overlapping neck ribs, carry the head **~10 blocks up and ~13 blocks in front** of
it. A short, deep body with the back nearly level, pillar legs with a thumb claw on each fore foot, a boxy head with
the nostrils high on a rounded snout and **spoon-shaped teeth** all along the jaws, a row of low rounded scales down the
back, and a fairly short tail ending in a small bony **club** (like its Sichuan relatives *Omeisaurus* and
*Shunosaurus*). The Lost World's roundup herd; Jurassic World Evolution. Built on the shared sauropod body and
animation layer (see the Brachiosaurus), plus:

| | |
|---|---|
| Body | ~26 blocks long, ~3.5 at the hips, the head ~10 blocks up and ~13.5 in front; **260 health, armor 6**, can't be knocked back. The hitbox is the compact body (3.4 wide, 4.6 high); the long neck, head and tail have their own hitboxes that follow the neck. A hatchling is tiny. |
| The long reach | It **feeds over a huge area from one spot**: hungry, it looks round for plants as far as its neck reaches (~14 blocks, in front and to the sides), turns, swings the neck out over them and crops them **without a step**. It reaches **across what it can't walk over** - standing on a river bank it feeds on the **far bank**, and it reaches over ravines, fences and walls (and likes what grows over there best). The neck swings out to the side in the animation. Config `reachFeeding` (mobGriefing to remove the plants). |
| Bamboo | Its favourite food: it crops the **tops of bamboo stalks**, eats bamboo (and sugar cane) from your hand, and bamboo does it more good than anything else; a pair nests **among the bamboo** when there is a grove close by. It also eats leaves, ferns, grass and berries; hand-fed up close it may sneeze on you. |
| The lookout | From up there it sees predators **56 blocks** off, and its **alarm bellow warns every plant-eater** round about - not only its own herd: the small ones run, the big ones turn to face the danger (Jurassic World Evolution's mixed paddocks). Config `sentinel`. |
| The roundup (*The Lost World*) | **Riders and vehicles racing through the herd** - a horse, a boat, a minecart, any mount - **or ridden under its belly** (the hunter's bike between its legs) panic it: it **rears up bellowing** and the whole herd **stampedes** away, trampling whatever smaller stands in the way; it runs rather than fights. **Fire and explosions** do the same. Its friend (the player it imprinted on) and slow riders don't. Config `roundupPanic`. |
| The tail club | It fights back by swinging its tail: the thick of the tail shoves (0.9x); the **club** at its end strikes hard - **1.8x**, a **broken bone** (Broken Bone), a player left dazed, a big predator **staggered**. The tail swings round with the club lagging and snapping over. Up close in front it rears up and stamps down (the shared sauropod defence). Config `tailClub`. |
| Calves under the herd | A hatchling in danger **runs to the nearest adult and keeps under its belly**, moving with it - a hunter can't get at it there unless it is right on it (Jade: "Sheltering under the herd"). Config `calvesShelter`. |
| Herds | Up to 10, the herd song at dawn and dusk; a calf imprints on whoever hatches or first feeds it. Never tameable: it is far too big. |
| Predators | A healthy adult is safe from everything but the biggest lab hybrids; the calves are prey (unless sheltered), and the herd defends them. |
| Sexes | Male and female; a well-fed pair lays round, sandy-cream eggs speckled rust. Lab formula: **Diplodocus + Llama + Camel** (stage 2: hatch a Diplodocus first and take its DNA). |
| Colours | **Sorna** (*The Lost World*: dusky grey-brown, a darker back, faint bands down the neck), **Sichuan** (the red beds: rusty orange-brown with dark crossbands), **Bamboo** (olive green with thin pale streaks, like light through the stems) and **Monsoon** (slate grey-blue dappled with pale spots). A calf takes a parent's. |

**Sounds:** the thirteen Mamenchisaurus recordings (`tools/sound_library/dinosaurs/mamenchisaurus/`): low hums,
the long call and the mating call (the herd song), the threat call (the lookout's alarm bellow and the grunt of the club
swing), a deep rumble, a hatchling's call and the sneeze (the same recordings at other pitches / filtered), its hurt and
death cries; heavy footsteps (the shared stomp recordings, pitched down). The club's crack is the game's own bone and
door-bash sounds.

**Pictures:** [`docs/images/mamenchisaurus/`](docs/images/mamenchisaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[mamenchisaurus]`:** `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`, `reachFeeding`, `tailClub`, `sentinel`, `roundupPanic`, `calvesShelter` (and the shared `[sauropods]`).

**Logs:** "reaches out … blocks for … - ACROSS the gap", "feeds ACROSS the gap, … blocks away, without a step", "crops bamboo", "keeps the LOOKOUT: bellows the alarm at …", "…'s alarm warns … other plant-eaters", "is PANICKED by … riding under its belly / through the herd", "STAMPEDES away from …", "tramples … in the stampede", "TAIL CLUB hits …", "STAGGERS - struck by the club", "runs for the shelter of …".

### Camarasaurus

The "chambered lizard" - the **commonest sauropod of the Morrison Formation**, the herds Allosaurus packs hunted
(*Jurassic World Evolution*; the lagoon sauropod of the first *Jurassic Park* novel, trumpeting "like an elephant") - at
the **true scale**: about **18 blocks** from nose to tail tip, the hips 4 blocks up, the head carried about **9 blocks**
up. The third sauropod on the shared **sauropod body** and animation layer, and built unlike the others: **shorter,
boxier and more compact** - a short, deep trunk on thick pillar legs, the fore legs nearly as long as the hind (the back
almost level), a **short, thick neck carried up at ~45 degrees**, a fairly short tail; the head a short, deep **box**
with a high **domed snout** over its huge nostril openings (the "chambers") and big **spoon-shaped teeth** along both
jaws.

| | |
|---|---|
| Body | ~18 blocks long, ~9.5 to the top of the head; **240 health, armor 7** (toughness 3), can't be knocked back. Hitbox 3.6 wide, 5.2 tall; the head, neck and tail have their own hitboxes that follow the neck (the shared sauropod parts). A hatchling is goose-sized. |
| Spoon teeth, a tough diet | Its broad teeth wore down fast and were replaced every couple of months: it **crops the coarse plants the others leave** - dead bushes, cacti, bamboo, sugar cane, vines, azaleas, saplings, thorny berry bushes - as well as grass, ferns and leaves, and **chews twigs** (hand-feed it sticks). Tough food does it good (a little extra healing). Config `toughDiet`. |
| A mid-height browser | It reaches the **middle of the trees** standing - higher than a Diplodocus, lower than a Brachiosaurus - and doesn't rear up to browse. |
| The migration | The isotopes in its teeth show Morrison herds trekked to the uplands and back each year: every day or two the herd leader **trumpets and sets off on a long trek** (100-200 blocks), and the herd follows in a **column** - single file, each a few blocks behind the tail of the one in front, the **calves in the middle** - with soft **contact calls** up and down the line. The leader **waits for stragglers**, turns aside when it is blocked and settles when it can't go on. Config `migration`. |
| A vocal herd | One trumpets and the herd answers (the shared herd song); a **calf left alone bleats** until the nearest adult answers with a contact call and comes for it. |
| Calves hide | A calf in danger with no adults near runs into the **undergrowth** (tall grass, ferns, bushes, leaves) and **freezes**: every hunter's eyes slide over it (it is almost invisible) until they come very close. With the herd round it, the adults ring it instead (`CalfRing`). Config `hatchlingsHide`, `calfRing`. |
| Peaceful, fights back | Never territorial. Hurt it, its calf or its herd and it fights: the **sweeping tail** behind and beside it, and up close in front the **heavy rear-up stomp** - its fore feet come down with crushing force and leave **broken bones** (config `stompBreaksBones`). **Allosaurus packs hunt it** (its bones bear their bite marks); a lone or badly hurt adult can fall to the big hunters; its **calves are prey**. |
| Calves | A calf imprints on whoever hatches it or first feeds it, follows them about and loves being petted. Never tameable: it is far too big. |
| Sexes | Male and female; a well-fed pair lays big, round, buff-white eggs speckled with brown. Lab formula (Stage 2): **Brachiosaurus + Camel + Goat**. |
| Colours | **Evolution** (inspired by *Jurassic World Evolution*'s blunt-nosed sauropod: dusty tan-grey, brown bands over the back, the dome flushed rust), **Supremus** (Cope's giant from Garden Park, Colorado: warm ochre-brown with dark saddles), **Lentus** (the young one of Dinosaur National Monument: sage green-grey dappled with pale spots) and **Uplands** (the migrants: slate blue-grey, the dome flushed red). A calf takes a parent's. |

**Sounds:** the nine Camarasaurus recordings (`tools/sound_library/dinosaurs/camarasaurus/`): its hums, the
trumpeting herd call, and - the same recordings at other pitches / filtered - the soft contact calls of the column, a
deep rumble, the warning bellow, a calf's bleat and the grunt of the tail sweep; its hurt and death cries; the shared
stomp recordings for its footsteps, pitched down.

**Pictures:** [`docs/images/camarasaurus/`](docs/images/camarasaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[camarasaurus]`:** `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`, `migration`, `toughDiet`, `hatchlingsHide`, `calfRing`, `stompBreaksBones` (and `[sauropods]`).

**Logs:** "trumpets and leads the herd off on a MIGRATION toward … - a column of …", "reaches the end of the migration", "can't go on - the migration ends here", "runs into the undergrowth to hide", "bleats for the herd - … answers and comes", "CRUSHES … under its fore feet - broken bones", "crops … with its spoon teeth".

### Nigersaurus

The "Mesozoic cow" - a **small rebbachisaurid sauropod** of the Early Cretaceous river plains of Niger (the Elrhaz
Formation of the Gadoufaoua fossil field, where it lived beside the Suchomimus; *Jurassic World Evolution*) - at the
**true scale**: about **9 blocks** from muzzle to tail tip, the hips 2 blocks up, a short neck sloping **down** to a head
carried at the ground. The fourth body on the shared **sauropod body** and animation layer, and the odd one out: its head
is a **"vacuum cleaner"** - a straight, flat, **square muzzle wider than the skull** behind it, lined with more than
**500 slender teeth** (each replaced about every two weeks, the fastest of any dinosaur), carried down at the grass.

| | |
|---|---|
| Body | ~9 blocks long; **90 health, armor 3**, light and quick (speed 0.29). Hitbox 2.0 wide, 2.6 tall; the neck and tail have their own hitboxes (the shared sauropod parts). Light, **air-filled bones**: it is knocked about more than the giants. A hatchling is rabbit-sized. |
| The ground mower | It eats at the ground and **only** at the ground - grass, ferns, flowers, moss, seagrass - and can't reach into the trees or rear up at all. On a good patch it starts to **MOW** (~12 s): it walks slowly on with its head down, the wide muzzle **sweeping from side to side**, cropping **a 3-block swath at every bite** and leaving a **mown path** through the vegetation behind it (mobGriefing; without it the plants are only nibbled). It stops when it is full, disturbed or the patch runs out. Config `mowing`. |
| The vacuum cleaner | Its wide mouth **hoovers up food lying on the ground** in front of it as it mows: seeds, wheat, grass. |
| 500 teeth | Its teeth wear out and are replaced as fast as it uses them: while it mows it now and then **sheds a worn row of teeth** (dropped as **bone meal**). Jade counts the rows it has shed. Config `shedsTeeth`. |
| Head down | With its head in the grass it **keeps a poor watch** (12 blocks instead of 26): a hunter can get much closer to a mowing herd before it notices. It **snorts** the dust out of its nostrils. |
| River-dweller | Light-boned and buoyant: a **good swimmer** (no water penalty in its pathfinding), it **escapes land hunters into deep water** (the shared `HerbivoreWaterRefugeGoal`; config `waterRefuge`) and lays its eggs in a **nest near water**. |
| Herds | Herds of up to 10. **Peaceful, fights back**: hurt it, its calf or its herd and the adults fight with a **tail swing** and a **shove of the broad head**; a lone or badly hurt one runs instead, and so does every calf. |
| Prey | A small sauropod: a **big hungry hunter** (Spinosaurus, Suchomimus, Baryonyx, Allosaurus, T. rex, Giganotosaurus...) can take an adult; a smaller one (Carnotaurus...) only a lone or wounded adult; its **calves are anyone's**. |
| Calves | A calf imprints on whoever hatches it or first feeds it, follows them about and loves being petted. Never tameable: it is too big. |
| Sexes | Male and female; a well-fed pair lays small, round, sandy-white eggs flecked with rust, near water. Lab formula (Stage 2): **Diplodocus + Sheep + Rabbit**. |
| Colours | **Evolution** (inspired by *Jurassic World Evolution*'s Nigersaurus: warm brown, darker over the back, a buff belly), **Elrhaz** (sandy ochre with bold rust crossbands), **Gadoufaoua** (pale dune grey-buff with a dark face) and **Tenere** (deep olive green dappled pale - the green delta the Tenere desert once was). The front edge of the muzzle is always dark (the horny sheath over the tooth row). A calf takes a parent's. |

**Sounds:** the six Nigersaurus recordings (`tools/sound_library/dinosaurs/nigersaurus/`): its grunts and herd
call, the grunt of its tail swing, its hurt and death cries, and - the same recordings at other pitches / filtered - a
contented rumble, the warning bellow, a calf's bleat and the snort; the shared stomp recordings for its footsteps,
pitched for a light sauropod.

**Pictures:** [`docs/images/nigersaurus/`](docs/images/nigersaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[nigersaurus]`:** `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`, `mowing`, `shedsTeeth`, `waterRefuge` (and `[sauropods]`).

**Logs:** "starts MOWING the ground", "stops mowing (…, … plants)", "sheds a worn row of teeth", "hoovers up …".

### Dreadnoughtus

*Dreadnoughtus schrani* - "**fears nothing**" - a giant **titanosaur** of Late Cretaceous Patagonia (the Cerro Fortaleza
Formation), the **heaviest land animal whose weight can be worked out from a fairly complete skeleton** (and the one
found was still growing) - and the titanosaur of *Jurassic World Dominion* and *Jurassic World Evolution 2*. The
**heaviest animal in the mod**, at the **true scale**: about **26 blocks** from nose to tail tip, the hips nearly 5
blocks up, a massive body over 4 blocks wide on thick pillar legs, the **thick neck held out nearly level** (the head
~8 blocks up at rest), a deep, heavy tail, and bony **osteoderms** set in the hide down its flanks. The fourth sauropod
on the shared **sauropod body** and animation layer.

| | |
|---|---|
| Body | ~26 blocks long; **420 health, armor 14** (toughness 8), can't be knocked back. Hitbox 4.4 wide, 6.2 tall; the head, neck and tail have their own hitboxes (the shared sauropod parts). A hatchling is tiny (a titanosaur egg is the size of a grapefruit). |
| Fears nothing | A grown one **never runs and never retreats**: what threatens it, it turns on. **No natural predator hunts it** - only the lab hybrids, and only when they are hungry (*Jurassic World Evolution*: "impervious to most predators"). Its **calves are prey** like any sauropod's. Config `fearsNothing`. |
| An armoured hide | The osteoderms: **arrows and thrown things often glance off** (a clang) and barely dent it when they don't; small attackers hardly hurt it; **no single blow from a creature takes more than ~8 %** of its health; something small biting at its legs or clinging to it gets **shrugged off** - shaken loose and shoved away. Damage that ignores armour is untouched. Config `osteoderms`. |
| The tail swipe | Whatever attacks it from behind or the side is swept by the deep tail (up to ~10 blocks behind it) and **sent flying**; a big predator **staggers**. Up close in front it heaves its fore quarters up and stamps down. Config `tailSwipe`. |
| Earth-shaking footsteps | Every footfall of an adult: dust kicked up round its feet and **the camera of anyone close by trembles**; the deepest footfalls in the mod. Config `groundShake`. |
| Walks through forests | It doesn't go round the trees: **leaves are torn out of its way** and **small trees pushed over** (a thin trunk up to 8 logs: the logs drop); big and thick trees it walks round. Needs `mobGriefing`. Config `forestTrampling`. |
| A giant's appetite | It feeds in **long bouts** - once it starts, several mouthfuls more - and **strips the plants round each mouthful bare**: leaves, bushes, grass grazed down to the soil in places (mobGriefing). Config `bigAppetite`. |
| The throat sac | (*Prehistoric Planet*'s titanosaurs - speculative.) A male **blows up the loose skin under his neck into a big, flushed sac and booms** - to the females in the breeding season (they turn to watch), and at a predator he spots. Config `throatDisplay`. |
| Warm nests | It **buries its eggs in soft ground** - the warmest it can find: near lava, magma or a fire, or in a hot, dry land (titanosaur nesting grounds in geothermally heated soil, *Prehistoric Planet* / Auca Mahuevo). **A warmed egg hatches about twice as fast**; now and then two hatch from one egg. Config `warmNests`. |
| Small herds | Alone, in pairs or threes. Peaceful, fights back: it never warns you off, but hurt it, its calf or its herd and it fights. |
| Calves | A calf imprints on whoever hatches it or first feeds it, follows them about and loves being petted. Never tameable: it is far too big. |
| Sexes | Male and female; a well-fed pair lays round, rough-shelled, grey-white eggs stained with soil. Lab formula (Stage 2): **Brachiosaurus + Ravager + Camel**. |
| Colours | **Dominion** (the titanosaur of *Jurassic World Dominion* / *Evolution 2*: dirty light brown-grey, a darker back), **Moss** (*Jurassic World Evolution*: dark moss green), **Patagonia** (the red beds it was found in: warm ochre with rust saddles) and **Ashfall** (charcoal dappled with pale ash, from the volcanic nesting grounds). The osteoderm plates and the male's throat sac are picked out in each. A calf takes a parent's. |

**Sounds:** the thirteen Dreadnoughtus recordings (`tools/sound_library/dinosaurs/dreadnoughtus/`): its low hums,
the herd call and mating call, the warning bellow, and - the same recordings at other pitches / filtered - the boom of
the throat-sac display, a deep rumble, a calf's call, the grunt of the tail swipe and the sneeze; its hurt and death
cries; the shared stomp recordings for its footsteps, pitched lowest of all.

**Pictures:** [`docs/images/dreadnoughtus/`](docs/images/dreadnoughtus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[dreadnoughtus]`:** `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`, `fearsNothing`, `osteoderms`, `tailSwipe`, `groundShake`, `forestTrampling`, `bigAppetite`, `throatDisplay`, `warmNests` (and `[sauropods]`).

**Logs:** "a projectile GLANCES OFF its osteoderms", "SHRUGS OFF …", "TAIL SWIPE sends … flying", "… STAGGERS - swept by the tail", "PUSHES OVER a tree (… logs)", "starts a feeding bout", "strips … plants bare round its mouthful", "DISPLAYS - the throat sac blown up, booming", "puffs up its THROAT SAC at …", "digs a nest pit at … - in WARM ground".

## Prehistoric creatures (not dinosaurs)

Prehistoric animals that aren't dinosaurs: three flying reptiles (the Pteranodon, the one flying mount; the giant Quetzalcoatlus; the little Dimorphodon), two swimmers (the Mosasaurus, a marine reptile, and the Dunkleosteus, an armoured fish) and the Dimetrodon, a sail-backed synapsid.

### Pteranodon

The great crested pterosaur of the Late Cretaceous seas - "winged and toothless" - and the airborne terror of the
aviary in *Jurassic Park III* and of Main Street in *Jurassic World*. Not a dinosaur but a flying reptile; it still
shares the mod's animal base (eggs, lab, genes, Jade). Its own model on the shared wing rig (the Mutadon's): a long,
straight, **toothless beak** with a throat pouch, the **crest swept far back** from the skull (a long blade on a male,
a short rounded one on a female - as in the fossils), a short deep body, a long neck held up in an S, slender legs,
and about **seven blocks of wing** carried on the enormous fourth finger. On the ground it **walks on all fours on its
folded wings**, the wing finger folded back up along the arm.

| | |
|---|---|
| Body | True scale: about a block high at the hips, ~7 blocks of wingspan for a male, ~6 for a female (85 %). 40 health, beak 6, armor 1. Slow and awkward on the ground (0.24), fast in the air. Never takes fall damage. |
| Flight | It takes off with a leap and hard wingbeats (from water too - it is a sea-bird), **soars and glides** whenever it can (gliding costs little stamina, flapping more), **perches on cliffs, treetops and roofs** - preferring a sheer drop - and comes back to its **roost**. Falling, it spreads its wings and catches the air. Worn out, it comes down to rest. |
| Fishing dives | As in life (fossils with fish in the throat): hungry, it flies out over water, climbs, then **plunges beak-first** to the surface and scoops up a fish - a real cod or salmon if one is there. It also spears fish it sees near the surface from the air. |
| The dive | Wild adults **dive at players' heads**: the beak stabs (1.5x) and it pulls up and comes round again. Config `attackPlayers`. |
| The snatch | *Jurassic Park III*, *Jurassic World* ([the snatch](#the-snatch-flying-hunters)): now and then it stoops on you out in the open, takes you **in its feet**, carries you up in wide circles and **drops you from a height** - painful, never fatal (half a heart at worst); then it leaves you alone a while. Hungry, it does the same to **farm animals** (pigs, sheep, goats, calves in its feet; chickens and rabbits in its **beak**) and, when the fall kills them, lands at the carcass and **feeds**. Hit it or press sneak again and again to struggle free. Config `snatch`, `snatchPlayers`. |
| Colonies | Wild ones never fight each other: one that is attacked **screeches and the colony mobs the attacker**. A nest's hatchlings make it the colony's roost. Natural predators take Pteranodons on the ground when they are hungry. |
| Taming | A **hatchling bonds with the player who hatches it** (the lab's Hatched Egg, or the nearest player within 8 blocks of an egg). A grown one is won over with **fish fed by hand** (cod, salmon, tropical fish, cooked or raw) - 3 to 6 of them, while it trusts you: it **leaves anyone holding a fish alone**, and hurting it ends the trust. Hearts when it is yours. Config `taming`. |
| Companion | It follows you on foot - and **flies after you** when you get far ahead, climb high or glide off with an elytra; right-click to make it sit or follow; it **defends you** (whatever hurts you, whatever you attack); your blows do nothing to it. Near water it now and then goes **fishing for you** and drops the catch at your feet (config `fishesForOwner`). Fish heals it; a tamed pair fed fish breeds, and their young are yours. |
| The flying mount | The one rideable animal of the mod. **Right-click a tamed adult with a saddle**, then right-click to climb on (sneak-right-click: sit / follow; shears take the saddle off). **Jump** to leap into the air (hold it to charge the leap); in the air, jump is a hard wingbeat. **Look** where you want to go: up to climb, down to dive - climbing bleeds speed, diving gathers it. **Forward**: wingbeats; let go and it **glides**, slowly sinking. **Back**: the wings flare (an air brake). **Sprint** in a dive: the wings fold back - a fast stoop. **Sneak**: it comes down and lands before you get off (no falling off by accident: config `safeDismount`). Fly into the ground gently and it lands and walks. **Stamina** (shown on your screen while you fly) runs down in the air - about two minutes of gliding, less when climbing; out of breath it can only glide down, and it recovers on the ground. It **won't carry you into the water**: it holds itself above the surface while it has the strength and shakes you off if it touches the water. Config `riding`, `flightStamina`. |
| Sexes | Male and female. A well-fed pair lays chalky, speckled eggs. Lab formula: **Parrot + Phantom + Salmon**. |
| Colours | **Aviary** (the films' look: grey-brown, dark leathery wings, a rust-red crest), **Niobrara** (a gull of the Western Interior Seaway: white, grey wings with black tips, a yellow crest), **Tern** (pale grey, black cap and crest, an orange-red beak) and **Ember** (ochre, rust wings barred dark, a gold-to-crimson crest). A hatchling takes a parent's colours. |

**Sounds:** the Pteranodon recordings from the sound library (`tools/sound_library/dinosaurs/pteranodon/`): its
croaks, the screech (colony call and dive), the squawk as it stabs, hurt and death cries, and the chicks' begging
(the same calls pitched up); wingbeats and the rush of the dive are the Mutadon's, footsteps the step sound of what it
walks on.

**Pictures:** [`docs/images/pteranodon/`](docs/images/pteranodon) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[pteranodon]`:** `attackPlayers`, `snatch`, `snatchPlayers`, `naturalBreeding`, `taming`, `riding`, `safeDismount`, `fishesForOwner`, `flightStamina`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "takes to the air: …", "folds its wings and DIVES at …", "STRIKES … from the air", the snatch's (see [the snatch](#the-snatch-flying-hunters)), "catches a fish", "SCREECHES - the colony mobs …", "TAMED by …", "TAKES OFF with its rider", "is in the water - shakes off its rider".

### Quetzalcoatlus

The giant azhdarchid pterosaur of the very end of the Cretaceous (the Javelina Formation of Texas, 68-66 million years
ago) - **the largest animal ever to fly**, and in *Jurassic World Dominion* the pterosaur that tears into the plane
carrying Owen, Claire and Kayla (and in *Chaos Theory* the one that goes for a helicopter and drags a car into the
sky). Not a dinosaur but a flying reptile, sharing the mod's animal base (eggs, lab, genes, Jade). Its own model on the
shared rig (the Pteranodon's pterosaur recipe: the same skeleton, so every animation carries over): an **enormous,
deep, straight dagger of a beak**, a long skull with a **low rounded crest** (tall and bright on a male, a low ridge on
a female), a tuft of dark fibres at the back of the head (Dominion's look), a **very long, stiff, giraffe-like neck**,
a small body in a coat of fine pycnofibres, and **about ten and a half blocks of wing**. On the ground it stands and
walks on all fours on its folded wings - as tall as a giraffe. Its own touches on top of the shared animation
(`QuetzalcoatlusPoser`): the head comes into line with the neck in flight, the crest display, and the snatch.

| | |
|---|---|
| Body | True scale: ~1.7 blocks at the hips, **~5.2 blocks to the top of the crest**, ~10.5 blocks of wingspan for a male; a female is 90 % of that. 80 health, beak 12, armor 2. The neck and the huge head have their own hitboxes. Never takes fall damage. Not tameable and not a mount (the Pteranodon is the one flying mount). |
| A stalker on the ground | As palaeontologists picture the azhdarchids (and *Prehistoric Planet* shows them): it **strides across open ground on all four limbs** like a giant stork, head down, and **stalks** small animals - chickens, rabbits, foxes, cats, hatchlings and the smallest dinosaurs (Compsognathus, Microceratus...). One stab of the beak and it **swallows them whole** - nothing left behind (config `swallowWhole`; never players or other players' pets). Anything bigger gets the dagger beak. It stalks players on foot too, hungry or not (config `attackPlayers`; with `[aggression]` `carnivoresAttackPlayers` off, only when hungry). |
| The quad launch | No run-up, no cliff needed: it crouches on all fours and **vaults off its arms** - one huge downstroke, a burst of dust, and it is airborne (the way the real giants took off). |
| Riding the thermals | On fine days over dry ground it launches and **circles up a thermal with its wings held still** (quicker over hot desert, badlands and savanna; none at night, in the rain or over water), up to 36-60 blocks above the ground, then **glides off across country** for 50-110 blocks - and may find the next thermal and go on - before it comes down to hunt. A thermal gives back its stamina; flapping costs. Its range is centred on its home ground (where it hatched; config `soaringRange`, 128 blocks). |
| Its airspace | *Jurassic World Dominion*: it treats fliers as rivals. **A player gliding on an elytra or riding a Pteranodon** that it sees is chased down: it climbs after you, leads you, comes in from above and **rams you** (x1.5) - the **elytra glide breaks off** (and the elytra loses durability: config `damagesElytra`), **a rider is thrown off the mount** (which is hurt too) - then it pulls away and comes round again, up to four passes, until you are down. Once you are on the ground it lets you go (unless it is hungry). It **snatches phantoms out of the night sky** and swallows them. Config `attackAircraft`. |
| Crest displays | Males meeting a rival **draw themselves up tall, beaks to the sky, the folded wings mantled**, call, and **spar with beak jabs** until the weaker gives way and walks off; a male shows off his crest to a grown female the same way. They never fight to the death. Config `crestDisplays`. |
| The snatch | [The snatch](#the-snatch-flying-hunters): hungry, it stoops on a **sheep, a pig, a goat, a calf - even a cow** - out in the open, takes it in its **enormous beak**, carries it up in slow, heavy circles, the long neck swinging with the weight, and **drops it from a height**; then it lands at the carcass and feeds - stab, pull, and gulp with the beak raised like a stork. A **player** it is hunting gets the same (painful, never fatal). Hit it or press sneak again and again to struggle free. Config `snatch`, `snatchPlayers`. |
| Fight or flight | It picks no fights with other animals. A big predator that bites it on the ground sees it **take off and get away**; hurt, it fights back with the beak. |
| Hatchlings | Real pterosaurs could fly almost from the egg: a hatchling **glides down** from heights instead of falling. |
| Sexes | Male and female. A well-fed pair lays big, leathery eggs. Lab formula: **Pteranodon + Phantom + Camel** (stage 2). |
| Colours | **Dominion** (the film look: pale grey fibres, black wings flushed light orange, a blue crest, a black head tuft), **Northropi** (a stork's colours: white, black wings, a scarlet crest), **Javelina** (sandy ochre, brown wings barred dark, an orange crest) and **Lawsoni** (smoky slate grey, charcoal wings, a yellow crest tipped orange). A hatchling takes a parent's colours. |

**Sounds:** the Quetzalcoatlus recordings from the sound library (`tools/sound_library/dinosaurs/quetzalcoatlus/`):
its croaks, the far-carrying call from the air and the warning hiss of the display, the grunt of the strike, hurt and
death cries, and the hatchlings' cheeps (the same calls pitched up); wingbeats and the rush of the dive are the
Mutadon's (deeper), the quad launch a dragon-wing whoosh, footsteps the step sound of what it walks on.

**Pictures:** [`docs/images/quetzalcoatlus/`](docs/images/quetzalcoatlus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[quetzalcoatlus]`:** `attackAircraft`, `damagesElytra`, `attackPlayers`, `swallowWhole`, `crestDisplays`, `snatch`, `snatchPlayers`, `naturalBreeding`, `soaringRange`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "takes to the air: …" (launches to ride the thermals / … is flying through its airspace / escapes …), "commits to the strike on …", "RAMS … out of the sky", "SWALLOWS … whole", "squares up to the rival male …", "displays his crest to …", "gives way to …", "takes to the air to escape …".

### Dimorphodon

The little pterosaur of the Early Jurassic Dorset coast - the first was dug out of the cliffs at Lyme Regis by Mary
Anning in 1828 - and the swarm that poured out of the aviary onto Main Street in *Jurassic World*. Not a dinosaur but a
flying reptile; it shares the mod's animal base (eggs, lab, genes, Jade). Its own model on the Pteranodon's pterosaur
rig (the same trunk, shoulders and legs, so the ground and flight poses carry over): a **huge, deep, narrow "puffin"
head** opened up by great windows in the skull and a big eye at the back, **two kinds of teeth** - a few long fangs at
the front of each jaw and a row of small lancet teeth behind them (its name means "two-form tooth") -, a ruff of
pycnofibres, **big hooked claws** on hands and feet, the long fifth toe, and a **long stiff tail ending in a diamond
vane**. On the ground it **scrambles on all fours on its folded wings**.

| | |
|---|---|
| Body | True scale: ~0.2 blocks at the hips, ~1.5 blocks of wingspan, ~1.1 blocks from snout to vane (head, neck and tail have their own hitboxes). 8 health, bite 3, no armor - fragile. Never takes fall damage. |
| A climber | Real life (the big hooked claws): it **climbs tree trunks, cliffs and walls** it runs into, and **clings to them** - on the side of a trunk, the face of a rock, 2-10 blocks up, watching the ground below with its head sweeping from side to side. It **roosts hanging on** like that, asleep, through its resting hours. Out of breath, or now and then just to watch, it scrambles off to the nearest trunk or rock face and climbs it. Config `climbing`. |
| Short, frantic flights | Its wings are made for bursts (Jurassic World's lore: too weak for long flights): it flies **perch to perch**, launching best from height (from a trunk it just lets go and opens its wings; from the ground it needs a leap and a flurry of wingbeats). **Flight stamina**: about 20 seconds of flapping from full breath, gliding much less; out of breath it makes for something to cling to or glides down, and gets its breath back on the ground or on its perch. Falling, it spreads its wings and catches the air. Config `flight`, `staminaCost`. |
| Riding the wake | A Pteranodon flying close by and it takes off after it and **rides in its wake**, gliding behind and below the big wings - which costs it almost nothing. |
| A snap-feeder | Real life (a fast-closing jaw for insects and small animals): hungry, it goes for **bees, silverfish, endermites, frogs, tadpoles, rabbits, chickens** and the young of other animals (and the mod's smallest hatchlings), with a short wing-assisted hop and snap on the ground or a dive from the air; small prey is **snapped up whole**. Over water it flutters out from the bank or a perch and **dips to snatch fish at the surface** (Jurassic World's lore: short dives for fish). Config `fishing`. |
| The swarm | Jurassic World's Main Street. Gregarious and loud: attack one and its **shrill warning cry brings every Dimorphodon within 32 blocks**, and the flock **mobs** you - each swoops in low, circles tight and **dives**, jaws and claws first, pulls up and comes round again, again and again while its breath lasts. The dive is a **feet-first tackle**: it knocks you off balance (slowed for a moment), and now and then **lifts a player clean off their feet** before dropping them. When a Pteranodon colony nearby is mobbing something, Dimorphodons **join the frenzy**. Config `flockMobbing`, `tackle`, `attackPlayers`. |
| Nesting colonies | Camp Cretaceous. Come near **its eggs or chicks** and it rears up and screeches at you - one warning; still there a few seconds later and **the whole flock is on you**. A parent **backs off when a big animal steps in between** (Bumpy shielding the campers). |
| The snatch, in miniature | [The snatch](#the-snatch-flying-hunters) at its size: hungry, it swoops on a **chick, a rabbit, a frog, a cat or a fox** out in the open (never anyone's pet, never players), carries it off - the small ones in its **jaws**, a cat or a fox in its **feet**, flapping in a frantic flurry with its long tail swinging to keep level - drops it from a height, then lands on the kill and worries at it. Config `snatch`. |
| Fragile | Knocked out of the sky by a simple dart in Camp Cretaceous: **any hit while it is in the air - an arrow, a snowball, a thrown trident - knocks it down**, stunned for a few seconds (and it lets go of what it carries). |
| Crepuscular | Busiest at **dawn and dusk**; it rests through the middle of the day and the dead of the night (roosting clinging to a trunk or a cliff, or asleep on the ground). |
| Not tameable | Only the small pets and the Pteranodon can be tamed: a Dimorphodon from your lab is as wild as any other. Natural predators take it when they are hungry. |
| Sexes | Male and female. A well-fed pair lays two **soft, leathery eggs** in a scrape of grit (pterosaur eggs were pliable, like a lizard's). Lab formula: **Parrot + Bat + Cod**. |
| Colours | **Aviary** (the Jurassic World look: slate grey with a blue cast, dark stripes down the back, a pink face, red skin round the yellow eyes, wings paler than the body), **Puffin** (the old Lyme Regis restorations: a black back and crown, white belly and cheeks, the deep snout banded grey-blue, yellow and orange-red like a puffin's bill, orange feet), **Lias** (the yellow beds of the Blue Lias cliffs: tawny, dark-spotted and saddled, russet wings) and **Canopy** (a forest climber: mossy olive with dark bars, a yellow face, green-brown wings barred dark). A hatchling takes a parent's colours. |

**Sounds:** the seven Dimorphodon recordings from the sound library (`tools/sound_library/dinosaurs/dimorphodon/`):
its chatter, the shrill warning cry that rallies the flock, the hiss as it rears up, the snap (a threat call pitched up
and cut short), hurt and death cries, and the chicks' cheeps (its calls pitched up); wingbeats and the rush of the dive
are the Mutadon's, footsteps the step sound of what it scrambles over.

**Pictures:** [`docs/images/dimorphodon/`](docs/images/dimorphodon) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[dimorphodon]`:** `attackPlayers`, `flockMobbing`, `tackle`, `flight`, `climbing`, `fishing`, `snatch`, `staminaCost`, `naturalBreeding`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "takes to the air: …", "clings to … at …", "scrambles off to climb at …", "lets go of its perch", "STRIKES … from the air", "lifts … off its feet", "snaps up a fish", "SHRIEKS - the flock mobs … (N join)", "warns … off its nest", "backs off from …: … stepped in", "joins …'s attack on …", "is knocked out of the sky", "is out of breath".

### Mosasaurus

The giant marine reptile of the *Jurassic World* lagoon (2015) - the animal that leapt out of the water for the hanging
shark at the feeding show, swallowed a Pteranodon and Zara with it and dragged the Indominus rex under; that snatched a
mercenary off a helicopter's ladder and stalked the surfers at the end of *Fallen Kingdom* (2018), capsized the crab
trawler in *Dominion* (2022), sank the campers' boat in *Camp Cretaceous* and chased the boat in *Rebirth* (2025). And
*Mosasaurus hoffmannii* of the Late Cretaceous seas of Maastricht: an air-breathing lizard of the open ocean with paddle
flippers, a fluked tail and a lower jaw hinged in the middle. The mod's first **swimmer**: its own model on the new
**swimmer rig** (no legs: a body wave down the trunk and tail, four flippers, a two-lobed tail fin, a twice-hinged jaw),
built on the swimmer framework (`entity/marine/`, which the Dunkleosteus reuses). A long conical skull with a blunt
overhanging snout, nostrils far back on top, big recurved teeth in both jaws and **a second double row on the palate**
(the pterygoid teeth that walk prey down the throat), a short thick neck, a deep barrel of a body with a ridge of
keeled scutes down the back, paddle flippers (the front pair bigger) and a long, deep tail bending down into a
crescent fluke.

| | |
|---|---|
| Body | **The biggest animal in the water**: ~19 blocks from snout to tail fin (the film's giant; the real animal reached ~13-17 m), a body 2.8 blocks wide and 2.4 deep (the head, neck and tail have their own hitboxes, which follow it as it dives and climbs). 220 health, bite 20, armour 6 (+3 toughness). All configurable. |
| It never leaves the water | It swims in three dimensions - **pitching its whole body** as it dives and climbs (steeply in a dive or a charge), banking and turning in wide arcs at speed and tightly when slow - at a cruise of ~0.2 blocks a tick and **~0.45 in a chase: faster than you can swim**. It keeps to water at least as deep as it is tall, never follows prey onto land and never swims up out of the surface (only its back and eyes come out). It follows paths round reefs and islands and steers straight through open water. Neutral buoyancy: no bobbing, no floating up. |
| Breathing | An air-breather: about **four minutes under**, then it comes up, lifts its nostrils out and **blows** - a plume of spray and a deep exhale - and fills its lungs in two seconds. Even in a fight: what it holds is dragged up with it (and let go when its breath runs out). |
| Stranded | Out of the water it **can't move**: it thrashes, gasps and **flops back toward the water** (where it came from), the young ones quickly, an adult barely. Out for long it **dries out** and starts to take damage (rain keeps it wet). Config `strandingDamage`. |
| The breach | The lagoon show: it **leaps out of the water at prey above the surface** - up to ~8 blocks high, jaws first - and drags what it catches back under. Something **hanging on a lead over the water** is the hanging shark of the feeding show: it always goes for it, hungry or not. **Someone at the water's edge or on a dock**, a villager on the bank, a low-flying parrot, bat, phantom or Pteranodon: all within its leap. Coming down it **swamps boats** near it and knocks swimmers about. Config `breach`. |
| Feeding | Fish and meat **thrown into the water** are snapped up; thrown high over the water, they are caught **in a leap**. Feed it by hand to breed it. |
| Dragged under | In the water it **seizes anything it can carry** - you included, villagers, animals up to a horse, small dinosaurs - and takes it **down into the deep, shaking it**, until it drowns (or breaks free: hit it hard enough). Config `dragUnder`. Small prey (a fish, a squid, a dolphin...) is **swallowed whole**, the double-hinged jaws walking it down. |
| Boats | *Dominion*, *Camp Cretaceous*, *Rebirth*: it comes up under a boat and **rams it from below**: the boat flips, everyone in it is thrown into the water - and it **breaks apart** (config `capsizeBoats`, `breakBoats`). |
| The dive-charge | *Fallen Kingdom*'s surfers: prey at the surface - a swimmer, something floating, a boat - is **stalked from deep water**: it sinks away out of sight, comes round **below and behind** it, lines up under it and then **charges straight up** at a burst of speed (bubbles trailing, the jaws coming open, a snarl as it starts - your warning). The **strike from beneath** hits x1.5 and **throws the victim up**; what it can carry is **seized and dragged under** (thrashing and rolling it); now and then (35 %) it carries on **right out of the water in a full leap** with its catch. A boat is **rammed from below** (see Boats) and then it turns on the swimmers. A miss: it peels off, goes deep again and comes round for another pass. Config `diveCharge`, `leapChance`, `ambushDamageMultiplier`. |
| The lunge at the edge | Prey **standing or drinking on a low bank** within a few blocks of the water: it comes to the water's edge, swings round to face it and **surges half out of the water onto the bank**, grabs it and **slides back in** with it. It never strands itself (the slide back is driven; if it still ends up on land it flops back to where it came from). Config `edgeLunge`. |
| Fair to players | One blow never takes more than **60 % of a player's max health** (before armour; config `playerHitCap`): it can't kill a healthy player outright. Held under, a player is gripped lightly (the drowning and the shaking do the rest), **let go after 4 s** (config `dragUnderSecondsPlayers`) and **breaks free with 6 damage** of hits. |
| Prey | **Anything that swims**: fish, squid, glow squid, dolphins, turtles, axolotls, drowned, guardians, frogs - and animals at the water's edge, low-flying animals over the water, and **dinosaurs that go into the water** smaller than itself, whenever it is hungry or hurt. Players and villagers in its reach whenever it sees them (config). A natural predator: anything else it leaves alone unless attacked - but **a lab-made killer (Indominus rex...) in the water or at its edge is taken**, as in the film. A strange Mosasaurus is a rival. |
| Blood in the water | It **smells anything wounded in the water from 48 blocks** and comes to it. Config `bloodScent`. |
| Young | Real mosasaurs bore **live young**: a well-fed male and female **give birth in the water** (no eggs). The young keep near the surface, follow a parent, and **the adults defend them** against whatever hurts them. The lab's egg (a soft, leathery blue-grey shell) can lie **under water** on the bottom; the hatchling swims off - hatched on a beach, it flops down to the water. Lab formula: **Dolphin + Guardian + Turtle** (stage 1). |
| Colours | **Lagoon** (the film: slate blue-grey, a darker mottled back flecked pale, a white belly, pale eyes), **Maastricht** (a near-black back over umber flanks and a cream belly - the fossil melanin of mosasaurs shows them dark above, pale below), **Abyssal** (a deep navy back, slate-blue flanks spotted pale) and **Tiger** (olive-bronze barred dark like a tiger shark). The young take a parent's colours. Jade shows the colours, what it holds in its jaws, whether it is stranded and its breath. |
| Keeping one | Give it a big pool: a lagoon, a lake, the sea. |

**Sounds:** the Mosasaurus recordings from the sound library (`tools/sound_library/dinosaurs/mosasaurus/`), whole:
five idle rumbles, two roars, the mate call (rolling through the water while it is in love), five bites, three hurt
cries and the death cry; the young one's squeaks are its idle calls pitched up, and the blow at the surface is an idle
call slowed and muffled. Out of the water it slaps the ground (vanilla flop).

**Pictures:** [`docs/images/mosasaurus/`](docs/images/mosasaurus) (three-quarter, side, front and head views, every skin in `variants/`).

**Animation:** the swimming is driven by its real movement in three dimensions: a body wave from the neck to the crescent fluke, swelling toward the tail, quicker and stronger the faster it swims (hover, cruise, sprint), dying away as it glides; the head held steady; the flippers scull slowly when it hangs in the water, stroke lightly when slow, angle for climbing and diving, sweep back at speed and are pinned in the charge; it banks into turns, curls into a C turning on the spot, lifts its nostrils and blows at the surface. The hunt has its own poses: stalking low, the dive, the charge straight up with the jaws opening, the ram, the drag under with the death roll, the lunge out onto the bank and the wriggle back in.

**Config `[mosasaurus]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `breach`, `dragUnder`, `capsizeBoats`, `breakBoats`, `bloodScent`, `strandingDamage`, `maxHealth`, `attackDamage`, `armor`, `diveCharge`, `edgeLunge`, `leapChance`, `ambushDamageMultiplier`, `playerHitCap`, `dragUnderSecondsPlayers`.

**Logs:** "sinks out of sight to come at … from below", "CHARGES up at … from below", "strikes … from ambush", "LUNGES out of the water at … (N blocks out)", "BREACHES at … (N up, N out)", "catches … in its breach", "SEIZES … and drags it under", "swallows … whole", "RAMS the boat of … from below", "CAPSIZES a boat (N thrown into the water) and smashes it", "dives to come at … from below", "rushes up at … from below", "smells blood and sees …", "gives up on …: out of the water, out of reach", "is STRANDED out of the water", "surfaces to breathe", "GAVE BIRTH to … (with …)", "defends its young against …".

### Dunkleosteus

The armoured giant of the Late Devonian seas (~372-359 million years ago): *Dunkleosteus terrelli* of the Cleveland
Shale of Ohio, the placoderm "bone-head" - a fish whose head and chest were cased in bone, with self-sharpening bony
blades instead of teeth and one of the strongest bites of any fish. The apex predator of *Walking with Monsters*
(2005), where it bites sharks in two and its own kind, and of *Sea Monsters* (2003), where it attacks Nigel Marven's
shark cage; a park fish in *Jurassic World Evolution 2/3* and *Jurassic World: The Game*. The mod's second
**swimmer** and its first **fish**: its own model on the swimmer rig (`MarineModel.java.tpl`) with its own touches
layered on (`DunkleosteusPoser`), on the swimmer framework (`entity/marine/`). A blunt, rounded head shield of fused
bony plates, a big eye in a ring of sclerotic plates, the gill slit at the joint behind the head, a fang-like pair of
upper blades at the snout tip and long blades along the jaw line, a lower jaw rising to an upturned "beak", a bony
chest shield with the spinal plates over the pectoral fins, and behind it a soft, scaleless, tuna-like rear half with a
tall shark-like dorsal fin and a heterocercal tail (the upper lobe the bigger one).

| | |
|---|---|
| Body | ~7.5 blocks from snout to tail fin (the classic 6-9 m; Engelman's 2023 study makes the real animal nearer 3.5-4 m), a body 1.8 blocks wide and 1.6 deep (the head and the tail have their own hitboxes). 120 health, bite 17, armour 10 (+4 toughness), hard to knock back. All configurable. |
| A fish | It **breathes water**: it never surfaces to breathe, and **out of the water it suffocates** (config `suffocatesOnLand`) - it can only flop back toward the water. It never leaves the water and never follows prey onto land. |
| Bony blades | No teeth: the edges of its jaw plates grind past each other and **sharpen themselves**. The bite **cuts through armour** - it ignores half of the victim's armour and **wears every worn piece down several times faster** than a normal blow - **smashes a raised shield aside** (disabled for 5 s and badly damaged, as an axe does) and leaves a **bleeding wound** (laceration). Config `armourCrushingBite`, `shieldBreakingBite`. |
| The fastest jaws | A four-bar linkage of bones threw its mouth open in about a fiftieth of a second: **the whole skull swings up as the lower jaw drops** (you see it on every gape). The water rushing in **sucks small fish straight into its mouth** (swallowed whole) and **pulls a swimming player toward the blades**. Config `suctionBite`. |
| A slow cruiser, an ambusher | It cruises slowly (it is built like a tank). Hungry, it **lies in wait** low in the water, barely moving; prey that comes in front of it meets a sudden **lunge** - a burst of speed, the jaws thrown open, a harder bite (x1.3). |
| Armoured front, soft rear | Blows from the front land on the bony head and chest shield: **halved, and arrows glance off** (x0.25, with a clank); the flanks of the shield take a little less; its **unarmoured back half and tail take +35 %**. Get behind it. Config `armouredHead`. |
| Prey | **Anything that swims and fits its jaws**: fish (small ones swallowed whole), squid, glow squid, **turtles** (it crunches through their shells), dolphins, axolotls, drowned, guardians, animals and dinosaurs in the water much smaller than itself - when hungry or hurt. Players and villagers in the water (or in boats) whenever it sees them (config). A natural predator: anything else it leaves alone unless attacked. It smells blood in the water from 24 blocks. |
| Boats | *Sea Monsters*' shark cage: it comes up under a boat and **bites through the hull** - the boat breaks and its riders fall into the water. Config `biteBoats`. |
| Boluses | It couldn't digest bones (the Cleveland Shale is full of its regurgitated boluses of fish bones): **some time after a meal it coughs up a ball of bones** - bones and bone meal drift out of its mouth. Config `regurgitateBoluses`. |
| Its own kind | *Walking with Monsters*, and the bite wounds on fossil Dunkleosteus: strange adults are **rivals that fight to the death**, and a hungry adult **eats the young of others** (config `cannibalism`). The **fry** keep to the shallows near the surface (as juveniles did) and snap up tiny fish. |
| Young | A fish: a well-fed male and female **lay a clutch of eggs on the bottom**, under water. The lab's eggs (amber jelly with dark yolks) are placed in water; the fry swim off - hatched on a beach, they flop down to the water. Lab formula: **Cod + Guardian + Pufferfish** (stage 1). |
| Colours | **Monsters** (*Walking with Monsters*: an olive-bronze, pitted bony shield over a dusky, mottled body and a pale belly), **Cleveland** (countershaded steel-blue and silver like a tuna), **Grouper** (an ambusher's mottled browns, spotted pale) and **Barred** (olive, barred dark like a barracuda). The armour is painted as bone: pitted, with sutures between the plates, worn paler on the snout. The young take a parent's colours. Jade shows the colours, whether it is lying in wait and whether it is digesting (it will cough up the bones), and whether it is stranded. |
| Keeping one | Give it a lake or the sea. |

**Sounds:** the Dunkleosteus recordings from the sound library (`tools/sound_library/dinosaurs/dunkleosteus/`):
two idle grunts, the threat call, two hurt and two death cries, whole; the jaw snap is the start of the threat call and
of a hurt call, quicker; the fry squeak with the idle calls pitched up, and the gulp (swallowing, coughing up a bolus)
is an idle call slowed and muffled. Out of the water it slaps the ground (vanilla flop).

**Pictures:** [`docs/images/dunkleosteus/`](docs/images/dunkleosteus) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[dunkleosteus]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `armourCrushingBite`, `shieldBreakingBite`, `suctionBite`, `armouredHead`, `biteBoats`, `regurgitateBoluses`, `cannibalism`, `suffocatesOnLand`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "LUNGES at … (N blocks)", "sucks in … and swallows it", "swallows … whole", "smashes the shield of … aside", "grinds the armour of …" (debug), "struck on the ARMOUR / soft rear (Nx)" (debug), "bites at the boat of …", "BITES THROUGH a boat (N into the water)", "coughs up a bolus of bones (N meals)", "(a fry) snaps up …", "is drying out on land".

### Dimetrodon

**Not a dinosaur**: a sail-backed **synapsid** of the Early Permian red beds of Texas and Oklahoma, 295-272 million
years ago - 40 million years before the first dinosaurs, and closer to mammals than to any reptile - the top predator
of its world. As the skeletons, *Walking with Monsters*, *Jurassic World Dominion* (the amber mine), *Jurassic World
Evolution 2* and *Prehistoric Kingdom* show it: a big, **deep, narrow skull** with **two kinds of teeth** (its name
means "two-measure teeth": sharp front teeth, a pair of huge **caniniform fangs**, then smaller serrated cheek teeth),
the eye high and far back, a short thick neck, a broad low barrel of a body slung between **sprawling legs** - upper
arms and thighs held out to the sides, elbows and knees bent - broad five-toed clawed feet, a long tail dragged low,
and the **sail**: a tall rounded fan of long neural spines from the shoulders to the hips with skin stretched between
them. On the shared **quadruped rig**, laid out sprawling, with its own layer on top (`DimetrodonPoser`: the out-turned
legs' swing calibrated by the foot-slide test, the trunk **swinging from side to side** like a lizard's, a wave down the
tail, cold and warm carriage, basking, the sail display, legs spread flat when it lies down, a hatchling's low sail):

| | |
|---|---|
| Body | Low and long: the hips ~0.45 blocks up, the top of the sail ~1.65, ~3.3 blocks from snout to tail tip (hitbox 1.3 x 1.5, head, neck and tail with their own); **55 health, armor 3**; speed 0.21 (slower than a walking player - it is an ambush hunter). Bite 9. The big hunters take it when they are hungry. |
| The sail warms it | Its body **warmth** (Jade shows it) rises in the **sun** and falls at **night**, in the **rain**, in the **water** and in **cold biomes** (snowy ones fastest); deserts, savannas and the Nether keep it warm, a cave holds an even, middling warmth. **Cold** it is **sluggish**: up to 45 % slower and 30 % weaker, it starts no hunts (it still fights back) and lies up through a cold spell, head and tail low. **Warmed up** it is up to 15 % **faster** and bites harder. Config `sunWarmth`. |
| Basking | In the daytime, cold, it walks to an open spot and **lies down side-on to the sun** (the sun crosses the sky east to west, so it lies north-south) so the whole sail takes the light - head raised, eyes half shut, a contented rumble - until it is warm. The **sail flushes** a glowing orange-red as the blood in it heats (an overlay that fades in with its warmth and pulses slowly; brightest basking and in its display). |
| Two kinds of teeth | The fangs **grip**: what it bites is slowed for a moment. The serrated cheek teeth **slice**: half its bites (every ambush bite) leave a **bleeding wound** (Laceration, deeper with every bite; milk cures it). Config `twoKindsOfTeeth`. |
| The ambush | Hungry and warm, it **lies flat on a river or lake bank**, still as a log, and **lunges** at whatever comes down to the water (its first bite harder). In a **dark place without sky** it waits the same way - the Dimetrodon of the **amber mine** in *Jurassic World Dominion*, coming out of the shadows like cave monsters - now and then giving an **eerie, almost human call**. Config `ambush`. |
| Food | Fish (it **snaps them out of the shallows**: the shared river fishing), frogs, axolotls and small animals up to about sheep size, a lone small dinosaur. Hand-feed it raw fish or meat. Config `fishing`. |
| Territory | Warm, it turns **side-on** to a player who comes within ~10 blocks and **shows the whole sail**: up tall on straight legs, back and tail arched, jaws agape, hissing - a **brief warning (2.5 s), then it attacks** (`[aggression]` `carnivoresAttackPlayers`; off: back off and it leaves you be, come back closer and it attacks). Two of its kind that meet hold a **sail-display contest**, broadside to broadside - the smaller, colder sail gives way and leaves. Config `sailDisplay`, `territoryRadius`. |
| *Walking with Monsters* | Hungry adults **eat hatchlings** of their kind that aren't their own - and hatchlings **run from** strange adults. Config `cannibalism`. |
| Huddling | At night it goes to **lie down beside** another of its kind (the snuggling Dimetrodon of *Jurassic World Evolution 2*), and huddled together they **cool half as fast**. Config `huddle`. |
| Sexes | Male and female. A well-fed pair lays leathery, rust-red eggs mottled dark brown. Lab formula: **Frog + Armadillo + Hoglin**. Never tameable. |
| Colours | **Dominion** (the film look: dull greenish brown, a paler underside, a red-orange sail barred dark grey), **Red Beds** (the rust-red of the Texas Permian, dark saddles, an ochre sail ringed brown), **Bromacker** (the German *Dimetrodon teutonis*: mottled olive-grey, a dark olive sail with rows of pale spots) and **Ember** (charcoal, a fiery orange-to-crimson display sail barred black). A hatchling takes a parent's colours, and its sail is still low. |

**Sounds:** the two Dimetrodon recordings (`tools/sound_library/dinosaurs/dimetrodon/`): its idle call and its
roar, whole or their opening moments at other pitches and filtered for the growl, the roar, the hiss of the display,
the bite, hurt and death cries, a hatchling's squeak and the basking rumble; the eerie amber-mine call is the idle call
with a cave echo; light padding footsteps from the shared stomp recordings.

**Pictures:** [`docs/images/dimetrodon/`](docs/images/dimetrodon) (three-quarter, side, front and head views, every skin in `variants/`).

**Config `[dimetrodon]`:** `attackPlayers`, `attackVillagers`, `naturalBreeding`, `sunWarmth`, `sailDisplay`, `territoryRadius`, `ambush`, `fishing`, `twoKindsOfTeeth`, `cannibalism`, `huddle`, `maxHealth`, `attackDamage`, `armor`.

**Logs:** "BASKS in the sun", "SAIL DISPLAY at … in its territory", "attacks … - it ignored the sail display", "hold a SAIL CONTEST - … gives way", "lies in wait by the water / in the dark", "LUNGES from …", "AMBUSH BITE on …", "goes FISHING for …".

## Releases and changelog (maintainers)

The version is `mod_version` in `gradle.properties` (currently **1.0.0**). Releases are automatic:

- **Push to `main` with a new version** and [`.github/workflows/release.yml`](.github/workflows/release.yml) builds the jar, finishes [`CHANGELOG.md`](CHANGELOG.md), tags the commit `v<version>` and publishes a GitHub release with the jar attached. Pushes that keep the same version don't release anything.
- **Or run it by hand:** Actions → Release → Run workflow, and pick `patch`, `minor` or `major`. It raises the version, commits it and releases.
- **Changelog:** write changes under `## [Unreleased]` in `CHANGELOG.md` and they become the release's notes. If that section is empty, the notes are written from the commit messages since the last release. [Conventional Commit](https://www.conventionalcommits.org/) prefixes (`feat:`, `fix:`, `docs:`…) sort them into Added / Fixed / Documentation.
- **Modrinth and CurseForge (optional):** in the repository's Settings → Secrets and variables → Actions, add the variables `MODRINTH_ID` / `CURSEFORGE_ID` (project IDs) and the secrets `MODRINTH_TOKEN` / `CURSEFORGE_TOKEN`. Each release is then uploaded there too. A platform without its variable is skipped. The project page text is in [`marketplaces.md`](docs/marketplaces.md).
- Pull requests and other branches are built by [`.github/workflows/build.yml`](.github/workflows/build.yml); the jar is kept on the run's page.
- To change the version locally: `python tools/release/version.py bump minor` (or `patch`, `major`, `set 1.1.0`). It also updates the version badges.
- Before a release (and after rebuilding skins with the model generator, which writes full-colour PNGs): `python tools/release/optimize_textures.py --docs`. It stores every texture with hard-edged transparency as a 256-colour indexed PNG (Minecraft loads it as RGBA, at the same resolution; it only keeps the result if the colours stay within a tiny error) and recompresses the rest losslessly, which keeps the mod jar small.

## Build (developers)

> **Working on Windows?** Run `git config core.fileMode false` once in your copy of the repository. Windows has no
> "executable" flag, so without it git keeps showing `gradlew` and `tools/anim_harness/run.sh` as changed (+0 −0).
> Fresh clones from GitHub on Windows already have this setting.
```
./gradlew build          (Windows: gradlew.bat build)      -> build/libs/prehistoricreborn-<version>.jar  (e.g. prehistoricreborn-1.0.0.jar)
./gradlew runClient      (dev client for testing)
```
You need JDK 21. The versions come from the official NeoForge 1.21.1 MDK: NeoForge 21.1.x and ModDevGradle 2.0.148.

**Supported NeoForge versions: 21.1.1 and every later 1.21.1 release** (`neo_version_range=[21.1.1,)` in `gradle.properties`).
- `neo_version` (currently 21.1.267) is only the version the mod is compiled against. It does not limit which NeoForge players can run.
- Every NeoForge API the mod uses (events, part entities, registries, config, spawn egg, renderer events, biome modifier) was checked against the NeoForge 21.1.1 source, so nothing newer is required.
- To change the range, edit `neo_version_range`. Don't raise `neo_version` to get it: that only changes what it builds against.

## Tools (`tools/`)

The tools are Python 3 scripts that need `numpy` and `pillow` (`pip install numpy pillow`); the animation harness needs JDK 21.

| Folder | What it does |
|:--|:--|
| `roadmap/update_roadmap.py` | Regenerates `docs/Dinosaurs-list.md` from the entities registered in the mod |
| `docs_images/` | `render.py` renders the pictures in `docs/images` from the shipped textures and the real animation poses (see [`docs/README.md`](docs/README.md)); its `--poses` pictures and `render_swim.py`'s swimming poses go to `build/docs_images/` (to check by eye, not committed) |
| `model_generator/` | Generates every animal's geometry, UVs and HD skins, and writes its Java model (below) |
| `anim_harness/` | Compiles the **real** model and animation code against stand-ins for the Minecraft classes and tests every animal (below) |
| `item_art/` | Egg, item and effect textures: `<animal>_items.py` for each animal's eggs (and nests or clutches), plus `targeting_laser_3d.py` (the Targeting Laser's 3D model and texture), `venom_overlay.py` (the venom splattered on the screen (`textures/gui/venom_splat.png`, `venom_drips.png`)); the Indoraptor's script also draws the Targeting Laser item, the Dilophosaurus' the venom effect icon, the Ankylosaurus' the Broken Bone icon |
| `lab_art/` | The genetics lab: machine models, textures and animations, menus, icons, JEI and handbook art, recipes and lang (see [`docs/GENETICS_LAB.md`](docs/GENETICS_LAB.md#art-sound-and-tools)) |
| `creative_tab_art/` | The creative tab's panel, banners and preview (see [Creative tab](#creative-tab)) |
| `branding/` | `assets.py` builds every logo, icon and banner size from `docs/branding/source/`; `wordmark.py` draws the wordmark and title; `ingame.py` the creative tab's icon and title plate; `animate.py` renders the animated GIFs (see [`docs/README.md`](docs/README.md#branding)) |
| `sound_tools/` | `library_sounds.py` cuts, levels and pitches the animals' voices and footsteps from the sound library; the other scripts make the Indoraptor, Dilophosaurus, Mutadon and Oviraptor voices, the lab machines' sounds and the Raptor Clicker's click |
| `sound_library/` | The supplied recordings the voices are made from (not packed into the jar; see [its README](tools/sound_library/README.md)) |
| `qa/` | `check_assets.py` checks the shipped models, textures, blockstates, item models, lang, sounds and renderers (`--unused` lists what nothing uses); `check_links.py` checks every link, picture and anchor in the .md files |
| `release/` | `version.py` reads, sets and bumps the version (and the badges); `changelog.py` finishes `CHANGELOG.md` and writes the release notes (both used by the release workflow); `optimize_textures.py` shrinks the textures and docs pictures without visible change |

### The model generator

`tools/model_generator/build.py` builds an animal from its geometry module (chosen with the `PR_GEOM` environment
variable), paints its skins and renders previews; `emit_java.py` writes the Java model from one of four templates:
`IndominusRexModel.java.tpl` (the shared biped rig: every theropod, the raptors, the pterosaurs and the small bipeds),
`QuadrupedModel.java.tpl` (the ceratopsians, the armoured dinosaurs, the Smilodon, the Dimetrodon and the sauropods),
`HadrosaurModel.java.tpl` (the duck-bills) and `MarineModel.java.tpl` (the swimmers). `part_lists.py` (run by
`emit_java.py`) writes into each model the parts its glow pass draws and its teeth (left out when the animal is far
off); `camo.py` paints the chromatophore camouflage skin (`camouflage.png`) of the Indominus and the Carnotaurus;
`quadruped_rig.py` and `hadrosaur_rig.py` hold the shared part names and leg builders.

| Animal | Geometry | Template / rig | Skins |
|:--|:--|:--|:--|
| Indominus rex | `geometry.py` | biped (the shared rig) | 8 + camouflage |
| Scorpios rex | `geometry_scorpios.py` | biped (the shared rig) | 2 |
| Distortus rex | `geometry_distortus.py` | biped (the shared rig) | 1 |
| Vastatosaurus rex | `geometry_vrex.py` | biped (the shared rig) | 3 |
| Indoraptor | `geometry_indoraptor.py` | biped (the shared rig) | 1 |
| Mutadon | `geometry_Mutadon.py` | biped (the shared rig) | 1 |
| Spinoraptor | `geometry_spinoraptor.py` | biped (the shared rig) + SpinoraptorPoser | 4 (+ sail flush, Lux glow) |
| Tyrannosaurus rex | `geometry_trex.py` | biped (the shared rig) | 6 |
| Giganotosaurus | `geometry_giga.py` | biped (the shared rig) | 4 |
| Spinosaurus | `geometry_spinosaurus.py` | biped (the shared rig) | 4 |
| Baryonyx | `geometry_baryonyx.py` | biped (the shared rig) | 4 |
| Suchomimus | `geometry_suchomimus.py` | biped (the shared rig) | 4 |
| Allosaurus | `geometry_allosaurus.py` | biped (the shared rig) | 4 |
| Carnotaurus | `geometry_carnotaurus.py` | biped (the shared rig) | 4 + camouflage |
| Ceratosaurus | `geometry_ceratosaurus.py` | biped (the shared rig) | 4 |
| Herrerasaurus | `geometry_herrerasaurus.py` | biped (the shared rig) | 4 |
| Dilophosaurus | `geometry_dilophosaurus.py` | biped (the shared rig) | 1 |
| Velociraptor | `geometry_velociraptor.py` | biped (the shared rig) | 4 |
| Compsognathus | `geometry_compsognathus.py` | biped (the shared rig) | 4 |
| Microraptor | `geometry_microraptor.py` | biped (the shared rig) + `MicroraptorPoser` | 4 |
| Smilodon | `geometry_smilodon.py` | quadruped + `SmilodonPoser` | 4 |
| Oviraptor | `geometry_oviraptor.py` | biped (the shared rig) | 2 |
| Gallimimus | `geometry_gallimimus.py` | biped (the shared rig) | 4 |
| Triceratops | `geometry_triceratops.py` | quadruped | 4 |
| Styracosaurus | `geometry_styracosaurus.py` | quadruped | 4 |
| Sinoceratops | `geometry_sinoceratops.py` | quadruped | 4 |
| Protoceratops | `geometry_protoceratops.py` | quadruped | 4 |
| Microceratus | `geometry_microceratus.py` | biped (the shared rig) | 4 |
| Stegosaurus | `geometry_stegosaurus.py` | quadruped | 4 + plate flush |
| Ankylosaurus | `geometry_ankylosaurus.py` | quadruped | 4 |
| Pachycephalosaurus | `geometry_pachycephalosaurus.py` | biped (the shared rig) | 4 |
| Hypsilophodon | `geometry_hypsilophodon.py` | biped (the shared rig) | 4 |
| Therizinosaurus | `geometry_therizinosaurus.py` | biped (the shared rig) | 4 |
| Parasaurolophus | `geometry_parasaurolophus.py` | hadrosaur | 4 |
| Corythosaurus | `geometry_corythosaurus.py` | hadrosaur | 4 + crest display |
| Edmontosaurus | `geometry_edmontosaurus.py` | hadrosaur | 4 + comb flush, tail scars |
| Lambeosaurus | `geometry_lambeosaurus.py` | hadrosaur | 4 |
| Brachiosaurus | `geometry_brachiosaurus.py` | quadruped + sauropod layer | 4 |
| Diplodocus | `geometry_diplodocus.py` | quadruped + sauropod layer | 4 |
| Ankylodocus | `geometry_ankylodocus.py` | quadruped + sauropod layer + `AnkylodocusPoser` | 4 |
| Apatosaurus | `geometry_apatosaurus.py` | quadruped + sauropod layer | 4 |
| Mamenchisaurus | `geometry_mamenchisaurus.py` | quadruped + sauropod layer | 4 |
| Camarasaurus | `geometry_camarasaurus.py` | quadruped + sauropod layer | 4 |
| Nigersaurus | `geometry_nigersaurus.py` | quadruped + sauropod layer | 4 |
| Dreadnoughtus | `geometry_dreadnoughtus.py` | quadruped + sauropod layer | 4 |
| Pteranodon | `geometry_pteranodon.py` | biped (the shared rig) | 4 |
| Quetzalcoatlus | `geometry_quetzalcoatlus.py` | biped (the shared rig) + `QuetzalcoatlusPoser` | 4 |
| Dimorphodon | `geometry_dimorphodon.py` | biped (the shared rig) | 4 |
| Mosasaurus | `geometry_mosasaurus.py` | swimmer | 4 |
| Dunkleosteus | `geometry_dunkleosteus.py` | swimmer + `DunkleosteusPoser` | 4 |
| Dimetrodon | `geometry_dimetrodon.py` | quadruped + `DimetrodonPoser` | 4 + sail flush |

To edit a model:
```
pip install numpy pillow
cd tools/model_generator
python build.py out                                  # skins + previews (about 1.5 minutes)
python emit_java.py out/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/IndominusRexModel.java IndominusRexModel.java.tpl

# T. rex: same template, its own geometry, class name and model layer
PR_GEOM=geometry_trex python build.py out_trex
python emit_java.py out_trex/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/TyrannosaurusRexModel.java IndominusRexModel.java.tpl TyrannosaurusRexModel tyrannosaurus_rex

# Scorpios rex
PR_GEOM=geometry_scorpios python build.py out_scorpios
python emit_java.py out_scorpios/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/ScorpiosRexModel.java IndominusRexModel.java.tpl ScorpiosRexModel scorpios_rex

# Distortus rex (built on a 1/3-unit grid and painted at 3 px per unit: PR_RES=3 keeps its big texture at 1536x2976)
PR_RES=3 PR_GEOM=geometry_distortus python build.py out_distortus
python emit_java.py out_distortus/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/DistortusRexModel.java IndominusRexModel.java.tpl DistortusRexModel distortus_rex
# Vastatosaurus rex
PR_GEOM=geometry_vrex python build.py out_vrex
python emit_java.py out_vrex/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/VastatosaurusRexModel.java IndominusRexModel.java.tpl VastatosaurusRexModel vastatosaurus_rex
# Indoraptor
PR_GEOM=geometry_indoraptor python build.py out_indo
python emit_java.py out_indo/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/IndoraptorModel.java IndominusRexModel.java.tpl IndoraptorModel indoraptor
# Dilophosaurus
PR_GEOM=geometry_dilophosaurus python build.py out_dilo
python emit_java.py out_dilo/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/DilophosaurusModel.java IndominusRexModel.java.tpl DilophosaurusModel dilophosaurus
# Mutadon
PR_GEOM=geometry_Mutadon python build.py out_temp
python emit_java.py out_temp/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/MutadonModel.java IndominusRexModel.java.tpl MutadonModel mutadon
# Oviraptor (writes male.png and female.png)
PR_GEOM=geometry_oviraptor PR_RES=4 python build.py out_ovi
python emit_java.py out_ovi/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/OviraptorModel.java IndominusRexModel.java.tpl OviraptorModel oviraptor
# Velociraptor (writes slate, fern, dune, ember: copy them and their _glow.png to textures/entity/velociraptor/ first)
PR_GEOM=geometry_velociraptor python build.py out_raptor
python emit_java.py out_raptor/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/VelociraptorModel.java IndominusRexModel.java.tpl VelociraptorModel velociraptor
# Spinoraptor (writes evolution, arid, lux and marsh + _glow.png and _flush.png: copy them to textures/entity/spinoraptor/ first)
PR_GEOM=geometry_spinoraptor python build.py out_spinor
python emit_java.py out_spinor/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/SpinoraptorModel.java IndominusRexModel.java.tpl SpinoraptorModel spinoraptor
# Baryonyx (writes fallen_kingdom, riverine, sandbar and umber: copy them and their _glow.png to textures/entity/baryonyx/ first)
PR_GEOM=geometry_baryonyx python build.py out_bary
python emit_java.py out_bary/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/BaryonyxModel.java IndominusRexModel.java.tpl BaryonyxModel baryonyx
# Giganotosaurus (copy out_giga/<variant>.png and <variant>_glow.png to textures/entity/giganotosaurus/ first)
PR_GEOM=geometry_giga python build.py out_giga
python emit_java.py out_giga/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/GiganotosaurusModel.java IndominusRexModel.java.tpl GiganotosaurusModel giganotosaurus
# Spinosaurus (copy out_spino/<variant>.png and <variant>_glow.png to textures/entity/spinosaurus/ first)
PR_GEOM=geometry_spinosaurus python build.py out_spino
python emit_java.py out_spino/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/SpinosaurusModel.java IndominusRexModel.java.tpl SpinosaurusModel spinosaurus
# Carnotaurus (writes toro, pampas, dusk, marsh; then its own camouflage skin on its UV layout)
PR_GEOM=geometry_carnotaurus python build.py out_carno
python emit_java.py out_carno/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/CarnotaurusModel.java IndominusRexModel.java.tpl CarnotaurusModel carnotaurus
PR_GEOM=geometry_carnotaurus PR_CAMO_BASE=out_carno/toro.png python camo.py out_carno
# Allosaurus (writes fallen_kingdom, big_rock, morrison, fern)
PR_GEOM=geometry_allosaurus python build.py out_allo
python emit_java.py out_allo/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/AllosaurusModel.java IndominusRexModel.java.tpl AllosaurusModel allosaurus
# Ceratosaurus (writes fallen_kingdom, camp_cretaceous, riverbank, lourinha: copy them and their _glow.png to textures/entity/ceratosaurus/ first)
PR_GEOM=geometry_ceratosaurus python build.py out_cerato
python emit_java.py out_cerato/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/CeratosaurusModel.java IndominusRexModel.java.tpl CeratosaurusModel ceratosaurus
# Herrerasaurus (writes telltale, ischigualasto, woodland, nightstalker: copy them and their _glow.png to textures/entity/herrerasaurus/ first)
PR_GEOM=geometry_herrerasaurus python build.py out_herrera
python emit_java.py out_herrera/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/HerrerasaurusModel.java IndominusRexModel.java.tpl HerrerasaurusModel herrerasaurus
# Smilodon (the quadruped rig; writes diego, la_brea, pampas, glacier: copy them and their _glow.png to textures/entity/smilodon/ first)
PR_GEOM=geometry_smilodon python build.py out_smilo
python emit_java.py out_smilo/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/SmilodonModel.java QuadrupedModel.java.tpl SmilodonModel smilodon
# Suchomimus (writes chaos_theory, tenere, delta, slate: copy them and their _glow.png to textures/entity/suchomimus/ first)
PR_GEOM=geometry_suchomimus python build.py out_sucho
python emit_java.py out_sucho/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/SuchomimusModel.java IndominusRexModel.java.tpl SuchomimusModel suchomimus
# Pteranodon (copy out_ptero/<variant>.png and <variant>_glow.png to textures/entity/pteranodon/ first)
PR_GEOM=geometry_pteranodon python build.py out_ptero
python emit_java.py out_ptero/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/PteranodonModel.java IndominusRexModel.java.tpl PteranodonModel pteranodon
# Quetzalcoatlus (writes dominion, northropi, javelina, lawsoni: copy them and their _glow.png to textures/entity/quetzalcoatlus/ first)
PR_GEOM=geometry_quetzalcoatlus python build.py out_quetz
python emit_java.py out_quetz/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/QuetzalcoatlusModel.java IndominusRexModel.java.tpl QuetzalcoatlusModel quetzalcoatlus
# Dimorphodon - the Pteranodon's pterosaur rig (writes aviary, puffin, lias, canopy: copy them and their _glow.png to
# textures/entity/dimorphodon/ first)
PR_GEOM=geometry_dimorphodon python build.py out_dimorph
python emit_java.py out_dimorph/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/DimorphodonModel.java IndominusRexModel.java.tpl DimorphodonModel dimorphodon
# Triceratops - the quadruped template (writes nublar, hell_creek, prairie, slate: copy them and their _glow.png to
# textures/entity/triceratops/ first; the rig's leg heights and cadence travel in parts.pkl)
PR_GEOM=geometry_triceratops python build.py out_trike
python emit_java.py out_trike/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/TriceratopsModel.java QuadrupedModel.java.tpl TriceratopsModel triceratops
# Styracosaurus - same template (writes nublar, alberta, badlands, ember: copy them and their _glow.png to
# textures/entity/styracosaurus/ first)
PR_GEOM=geometry_styracosaurus python build.py out_styraco
python emit_java.py out_styraco/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/StyracosaurusModel.java QuadrupedModel.java.tpl StyracosaurusModel styracosaurus
# Sinoceratops - same template (writes nublar, wangshi, loess, dusk: copy them and their _glow.png to
# textures/entity/sinoceratops/ first)
PR_GEOM=geometry_sinoceratops python build.py out_sino
python emit_java.py out_sino/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/SinoceratopsModel.java QuadrupedModel.java.tpl SinoceratopsModel sinoceratops
# Protoceratops - same template, small (writes flaming_cliffs, gobi, tugrik, saxaul: copy them and their _glow.png to
# textures/entity/protoceratops/ first)
PR_GEOM=geometry_protoceratops python build.py out_proto
python emit_java.py out_proto/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/ProtoceratopsModel.java QuadrupedModel.java.tpl ProtoceratopsModel protoceratops
# Gallimimus (writes nublar, nemegt, ostrich, gobi: copy them and their _glow.png to textures/entity/gallimimus/ first)
PR_GEOM=geometry_gallimimus python build.py out_galli
python emit_java.py out_galli/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/GallimimusModel.java IndominusRexModel.java.tpl GallimimusModel gallimimus
# Pachycephalosaurus (writes lost_world, hell_creek, crimson_crown, badlands: copy them and their _glow.png to textures/entity/pachycephalosaurus/ first)
PR_GEOM=geometry_pachycephalosaurus python build.py out_pachy
python emit_java.py out_pachy/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/PachycephalosaurusModel.java IndominusRexModel.java.tpl PachycephalosaurusModel pachycephalosaurus
# Therizinosaurus (writes dominion, nemegt, russet, pied: copy them and their _glow.png to textures/entity/therizinosaurus/ first)
PR_GEOM=geometry_therizinosaurus python build.py out_theri
python emit_java.py out_theri/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/TherizinosaurusModel.java IndominusRexModel.java.tpl TherizinosaurusModel therizinosaurus
# Compsognathus (writes lost_world, solnhofen, canjuers, russet: copy them and their _glow.png to textures/entity/compsognathus/ first)
PR_GEOM=geometry_compsognathus python build.py out_compy
python emit_java.py out_compy/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/CompsognathusModel.java IndominusRexModel.java.tpl CompsognathusModel compsognathus
# Microraptor (writes dominion, jehol, barred, rufous: copy them and their _glow.png to textures/entity/microraptor/ first;
# its flight feathers are posed by client/model/MicroraptorPoser.java on top of the generated model)
PR_GEOM=geometry_microraptor python build.py out_micro
python emit_java.py out_micro/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/MicroraptorModel.java IndominusRexModel.java.tpl MicroraptorModel microraptor
# Hypsilophodon (writes jurassic_world, wessex, dappled, slate: copy them and their _glow.png to textures/entity/hypsilophodon/ first)
PR_GEOM=geometry_hypsilophodon python build.py out_hypsi
python emit_java.py out_hypsi/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/HypsilophodonModel.java IndominusRexModel.java.tpl HypsilophodonModel hypsilophodon
# Microceratus (writes jurassic_world, gobi, fern, ember: copy them and their _glow.png to textures/entity/microceratus/ first)
PR_GEOM=geometry_microceratus python build.py out_microcera
python emit_java.py out_microcera/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/MicroceratusModel.java IndominusRexModel.java.tpl MicroceratusModel microceratus
# Stegosaurus - same template (writes sorna, morrison, fern, dusk with their _glow.png and _flush.png - the plates'
# alarm overlay: copy all three of each to textures/entity/stegosaurus/ first)
PR_GEOM=geometry_stegosaurus python build.py out_stego
python emit_java.py out_stego/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/StegosaurusModel.java QuadrupedModel.java.tpl StegosaurusModel stegosaurus
# Ankylosaurus - same template (copy out_anky/<variant>.png and <variant>_glow.png to textures/entity/ankylosaurus/ first;
# its hunkered and flipped poses are laid on top by AnkylosaurusRenderer.Posed)
PR_GEOM=geometry_ankylosaurus python build.py out_anky
python emit_java.py out_anky/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/AnkylosaurusModel.java QuadrupedModel.java.tpl AnkylosaurusModel ankylosaurus
# Dimetrodon - same template, laid out sprawling (DimetrodonPoser on top; writes dominion, red_beds, bromacker, ember with
# their _glow.png and _flush.png - the sail's warm flush: copy all three of each to textures/entity/dimetrodon/ first)
PR_GEOM=geometry_dimetrodon python build.py out_dimetro
python emit_java.py out_dimetro/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/DimetrodonModel.java QuadrupedModel.java.tpl DimetrodonModel dimetrodon
# Parasaurolophus - the HADROSAUR rig: hadrosaur_rig.py + its own template (writes isla_sorna, walkeri, tubicen, dusk:
# copy them and their _glow.png to textures/entity/parasaurolophus/ first; BIPED_PITCH travels in parts.pkl)
PR_GEOM=geometry_parasaurolophus python build.py out_para
python emit_java.py out_para/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/ParasaurolophusModel.java HadrosaurModel.java.tpl ParasaurolophusModel parasaurolophus
# Corythosaurus - the same rig (writes isla_sorna, casuarius, delta, red_deer with their _glow.png and _display.png -
# the breeding male's crest overlay: copy all three of each to textures/entity/corythosaurus/ first)
PR_GEOM=geometry_corythosaurus python build.py out_cory
python emit_java.py out_cory/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/CorythosaurusModel.java HadrosaurModel.java.tpl CorythosaurusModel corythosaurus
# Edmontosaurus - the same rig (writes evolution, regalis, hell_creek, arctic with their _glow.png and _display.png -
# the male's comb flush - and scars.png, the healed tail bites: copy them all to textures/entity/edmontosaurus/ first)
PR_GEOM=geometry_edmontosaurus python build.py out_edmonto
python emit_java.py out_edmonto/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/EdmontosaurusModel.java HadrosaurModel.java.tpl EdmontosaurusModel edmontosaurus
# Lambeosaurus - the same rig (writes isla_sorna, lambei, magnicristatus, estuary with their _glow.png: copy them to
# textures/entity/lambeosaurus/ first)
PR_GEOM=geometry_lambeosaurus python build.py out_lambeo
python emit_java.py out_lambeo/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/LambeosaurusModel.java HadrosaurModel.java.tpl LambeosaurusModel lambeosaurus
# Brachiosaurus - the quadruped template; the sauropod layer is client/model/SauropodAnimator (writes nublar,
# morrison, tendaguru, highland: copy them and their _glow.png to textures/entity/brachiosaurus/ first)
PR_GEOM=geometry_brachiosaurus python build.py out_brachio
python emit_java.py out_brachio/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/BrachiosaurusModel.java QuadrupedModel.java.tpl BrachiosaurusModel brachiosaurus
# Diplodocus - the same (writes titans, morrison, fernwood, seismo: copy them and their _glow.png to
# textures/entity/diplodocus/ first); its whip crack and neck sweep are laid on in DiplodocusRenderer.Posed
PR_GEOM=geometry_diplodocus python build.py out_diplo
python emit_java.py out_diplo/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/DiplodocusModel.java QuadrupedModel.java.tpl DiplodocusModel diplodocus
# Ankylodocus - the same (writes wu, game, ironclad, rust: copy them and their _glow.png to textures/entity/ankylodocus/
# first); its tail-club swing is laid on by AnkylodocusPoser (AnkylodocusRenderer.Posed). AnkylodocusClub holds the
# tail's rest geometry from geometry_ankylodocus.py (tail_rest()): update it if the tail changes
PR_GEOM=geometry_ankylodocus python build.py out_ankydoc
python emit_java.py out_ankydoc/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/AnkylodocusModel.java QuadrupedModel.java.tpl AnkylodocusModel ankylodocus
# Mamenchisaurus - the same (writes sorna, sichuan, bamboo, monsoon: copy them and their _glow.png to
# textures/entity/mamenchisaurus/ first); its long reach and club swing are laid on in MamenchisaurusRenderer.Posed
PR_GEOM=geometry_mamenchisaurus python build.py out_mamen
python emit_java.py out_mamen/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/MamenchisaurusModel.java QuadrupedModel.java.tpl MamenchisaurusModel mamenchisaurus
# Apatosaurus - same template + the sauropod layer (writes jurassic_world, morrison, louisae, floodplain: copy them and
# their _glow.png to textures/entity/apatosaurus/ first)
PR_GEOM=geometry_apatosaurus python build.py out_apato
python emit_java.py out_apato/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/ApatosaurusModel.java QuadrupedModel.java.tpl ApatosaurusModel apatosaurus
# Camarasaurus - same template + the sauropod layer (writes evolution, supremus, lentus, uplands: copy them and their
# _glow.png to textures/entity/camarasaurus/ first)
PR_GEOM=geometry_camarasaurus python build.py out_camara
python emit_java.py out_camara/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/CamarasaurusModel.java QuadrupedModel.java.tpl CamarasaurusModel camarasaurus
# Nigersaurus - same template + the sauropod layer (writes evolution, elrhaz, gadoufaoua, tenere: copy them and their
# _glow.png to textures/entity/nigersaurus/ first); its mowing sweep is laid on in NigersaurusRenderer.Posed
PR_GEOM=geometry_nigersaurus python build.py out_niger
python emit_java.py out_niger/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/NigersaurusModel.java QuadrupedModel.java.tpl NigersaurusModel nigersaurus
# Dreadnoughtus - same template + the sauropod layer (writes dominion, moss, patagonia, ashfall: copy them and their
# _glow.png to textures/entity/dreadnoughtus/ first); its throat-sac display is laid on in DreadnoughtusRenderer.Posed
PR_GEOM=geometry_dreadnoughtus python build.py out_dread
python emit_java.py out_dread/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/DreadnoughtusModel.java QuadrupedModel.java.tpl DreadnoughtusModel dreadnoughtus
# Mosasaurus - the SWIMMER rig: its own template (copy out_mosa/<variant>.png and <variant>_glow.png to textures/entity/mosasaurus/ first)
PR_GEOM=geometry_mosasaurus python build.py out_mosa
python emit_java.py out_mosa/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/MosasaurusModel.java MarineModel.java.tpl MosasaurusModel mosasaurus
# Dunkleosteus - the same swimmer template (copy out_dunk/<variant>.png and <variant>_glow.png to textures/entity/dunkleosteus/ first)
PR_GEOM=geometry_dunkleosteus python build.py out_dunk
python emit_java.py out_dunk/parts.pkl ../../src/main/java/com/prehistoricreborn/client/model/DunkleosteusModel.java MarineModel.java.tpl DunkleosteusModel dunkleosteus
```
An animation change in a template must be emitted again for every model made from it (the table above says which). Animals with a poser (`SmilodonPoser`, `MicroraptorPoser`, ...) or a `Renderer.Posed` layer get those extra poses on top of the generated model.
Changing the geometry changes the UV layout, so always regenerate the textures and the Java file together.

### The animation harness

`tools/anim_harness/` compiles the **real** model and animation-engine source against minimal stand-ins for the Minecraft classes. It then plays every gait, state and action and checks that every part transform is valid and every transition is smooth. That is about 11,300 frames, including the keyframed attacks, the stalk-ambush-skid-chase sequence, leg-IK step and ledge cases, slopes, stepping up blocks, and the camouflage fade-in and reveal.
  - `sh tools/anim_harness/run.sh` runs it on the Indominus, then on every other animal's model with its own harness class (`TrexHarness`, `RaptorHarness`, `QuadHarness`-based ones for the quadrupeds, `HadrosaurHarness`, `SauropodHarness`, `MosaHarness`...): each one's gaits, states and special actions, and the foot-slide test.
  - **SlipTest:** measures how far the planted foot slides over the ground at stalk, walk, trot, run and charge speeds, and fails above 25 %. Currently 0 to 5 %. It also unit-tests the ambush exit finder on houses with one, two or three doors, roof holes, windows, a forest canopy and caves.

## Repository files

| File | What it is |
|:--|:--|
| [`CHANGELOG.md`](CHANGELOG.md) | What changed in each version |
| [`docs/marketplaces.md`](docs/marketplaces.md) | Ready-to-paste project descriptions for CurseForge and Modrinth |
| [`docs/README.md`](docs/README.md) | The pictures of every animal and how to re-render them |
| [`docs/GENETICS_LAB.md`](docs/GENETICS_LAB.md) | The genetics lab: the machines, every formula, genes and sexes |
| [`tools/sound_library/README.md`](tools/sound_library/README.md) | The sound library the animals' voices are made from |
| [`docs/Dinosaurs-list.md`](docs/Dinosaurs-list.md) | The roadmap: all 125 planned animals (generated) |
| [`docs/branding/`](docs/branding) | The logo, every icon size, the banner, the Dilophosaurus emblem, the wordmark and the GitHub social preview (see [`docs/README.md`](docs/README.md#branding)) |
| [`LICENSE.md`](LICENSE.md) | Licence, third-party notices and the full LGPL-3.0 / GPL-3.0 texts |
| [`.github/workflows/`](.github/workflows) | The build check and the automatic release |
| [`.github/ISSUE_TEMPLATE/`](.github/ISSUE_TEMPLATE) | The bug report and idea forms |

Source code: **https://github.com/navin-hariharan/prehistoric-reborn** · Releases: **https://github.com/navin-hariharan/prehistoric-reborn/releases** · Issues and ideas: **https://github.com/navin-hariharan/prehistoric-reborn/issues**

## Credits and licences
- **The mod:** [MIT License](LICENSE.md#mit-license): anyone may use, copy, modify, share and sell it, as long as the licence notice stays with it. A few third-party parts keep their own licences (the Citadel-derived code, the Pixabay sounds, the Fira Sans lettering and the recordings that still need clearing); [`LICENSE.md`](LICENSE.md#exceptions-third-party-parts-under-their-own-licences) lists them.
- **Citadel** by Alexthe666 (https://github.com/AlexModGuy/Citadel), LGPL-3.0-only. Selected classes were copied and ported into `com.prehistoricreborn.lib.citadel`, and that package stays under the LGPL. Every file keeps its attribution header. [`LICENSE.md`](LICENSE.md#citadel-alexthe666--alexmodguy) has the file-by-file mapping and, in its appendices, the full LGPL-3.0 and GPL-3.0 texts. The build packs it into the jar as `META-INF/licenses/LICENSE.md`.
- **Standalone:** the mod has no dependency on Citadel and does not bundle its jar. If a player also runs Citadel for another mod, nothing clashes. The classes are relocated, and the copied code registers no mod id, network channel, mixin, registry or event listener.
- **Sounds:** most voices and footsteps are made from the sound library supplied for the mod (`tools/sound_library/`: the author's own recordings of 88 animals and four stomps, MIT like the rest of the mod); the heartbeat and some T. rex and V-Rex sounds from Pixabay recordings ("dinosaur-heart-beat-70443", and dffdv, Dragon Studio and gsmsea); the breathing, quill, crunch, claw-tap, laser, wingbeat, trill and clicker sounds are synthesised. Some Indominus, Scorpios, Distortus, Indoraptor, Dilophosaurus, Mutadon and Oviraptor sounds come from recordings of unknown origin (the Oviraptor's voice is from "JWD and Primal Carnage Oviraptor Sounds" by leekebumr34 on the Steam Workshop, https://steamcommunity.com/sharedfiles/filedetails/?id=3795371524, which gives no reuse licence). The [third-party notices in `LICENSE.md`](LICENSE.md#third-party-notices) list every file and its source, and which ones still need their origin and licence cleared.
- **Not affiliated** with Universal Pictures, Amblin Entertainment, Studio Wildcard or the *Jurassic World* / *King Kong* / *ARK: Survival Evolved* franchises. This is an unofficial fan-made mod.

---

<div align="center">

<img src="docs/branding/emblem.png" alt="Dilophosaurus emblem" width="120">

**Prehistoric Reborn** · [Download](https://github.com/navin-hariharan/prehistoric-reborn/releases/latest) · [Changelog](CHANGELOG.md) · [Roadmap](docs/Dinosaurs-list.md) · [Report a bug](https://github.com/navin-hariharan/prehistoric-reborn/issues/new/choose)
</div>
