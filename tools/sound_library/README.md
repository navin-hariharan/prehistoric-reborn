# Sound library

The dinosaur recordings supplied for the mod (`sounds.rar`: the author's own recordings from an earlier mod), kept whole and unchanged: 913 files for
88 animals in `dinosaurs/<animal>/<animal>_<call>.ogg`, plus four heavy stomps in `footsteps/`.

This folder is **not packed into the mod jar** (it lives under `tools/`). The game uses the processed copies in
`src/main/resources/assets/prehistoricreborn/sounds/`, made by `tools/sound_tools/library_sounds.py`. When a new
animal is added, take its calls from here and add it to that script's plan.

Call names: `living` = idle / ambient, `calling` / `mate_call` = calls, `threat` = threat display, `roar`, `attack`,
`hurt`, `death`, `breath`, `spit`.

| Animal | Files | Calls | Used by |
|---|---|---|---|
| achillobator | 16 | attack x2, bark x3, death, fight, hurt x3, living x5, mate_call | not in the mod yet |
| allosaurus | 15 | death, fight_female, hurt x3, living x5, mate_call, roar x3, threat | Allosaurus |
| alvarezsaurus | 12 | calling, death, hurt x3, living x5, mate_call, threat | not in the mod yet |
| ankylodocus | 9 | death, hurt, living x7 | Ankylodocus (all of them; pitched / filtered / trimmed for its warning bellow, rumble, calf, club-swing grunt and sneeze) |
| ankylosaurus | 13 | attack, calling, death, hurt x3, living x4, mate_call, threat x2 | Ankylosaurus (all of them; pitched for its calf's bleats and a second club grunt) |
| apatosaurus | 11 | death, hurt x3, living x5, mate_call, threat | Apatosaurus (all of them; pitched / filtered for its rumble, mourning moan, calf and tail crack) |
| arsinoitherium | 11 | death, hurt x2, living x7, threat | not in the mod yet |
| baryonyx | 15 | calling, death, hurt x3, living x6, mate_call, roar x2, threat | Baryonyx (all of them) |
| beelzebufo | 14 | croak x4, hurt, hurt_threat x2, long_distance_croak x4, threat x3 | not in the mod yet |
| brachiosaurus | 8 | death x2, hurt x2, living x4 | Brachiosaurus (all of them; pitched / filtered for its song, rumble, calf, tail swing and sneeze) |
| camarasaurus | 9 | death, hurt, living x7 | Camarasaurus (all of them; pitched / filtered for its contact calls, rumble, warning bellow, calf and tail grunt) |
| carcharodontosaurus | 10 | growl, hiss x3, hurt, living x2, roar x3 | not in the mod yet |
| carnotaurus | 15 | death, fight, hurt x3, living x5, mate_call, roar x3, threat | Carnotaurus |
| cearadactylus | 12 | calling, death x2, hurt x3, living x5, threat | not in the mod yet |
| ceratosaurus | 16 | breathing, calling, death x2, hurt x2, living x3, mate_call, roar x4, threat x2 | Ceratosaurus |
| chasmosaurus | 10 | death, hurt x3, living x5, threat | not in the mod yet |
| chilesaurus | 5 | death, hurt, living x3 | not in the mod yet |
| coelurus | 8 | death x2, hurt x2, living x3, threat | not in the mod yet |
| compsognathus | 12 | call x2, death, hurt x3, living x5, threat | Compsognathus (all of them) |
| corythosaurus | 10 | calling, death x2, hurt x2, living x4, threat | Corythosaurus (all of them; the calling recording and living_2 low-passed and pitched down for the boom and the display, the threat call as the alarm, the living calls pitched up for the calf) |
| deinosuchus | 7 | attack, call, death, death_roll, injured, living x2 | not in the mod yet |
| deinotherium | 26 | alarm_call, death, hurt x3, living x14, mate_call x3, threat x4 | not in the mod yet |
| dilophosaurus | 9 | death, hurt x2, living x5, spit | Dilophosaurus |
| dimetrodon | 2 | living, roar | Dimetrodon (both of them; pitched and filtered for its growl, roar, display hiss, bite, hurt and death cries, a hatchling's squeak, the basking rumble, and the eerie cave call with an echo) |
| dimorphodon | 7 | calling, death, hurt, living x3, threat | Dimorphodon (all of them; two calls pitched up and cut short as its snap, two pitched up as the chicks' cheeps) |
| diplodocus | 11 | death, hurt, living x9 | Diplodocus (all of them; pitched / filtered for its call, rumble, hatchling, tail swing and sneeze) |
| dodo | 7 | death x2, hurt x2, living x3 | not in the mod yet |
| dreadnoughtus | 13 | calling, death, hurt x3, living x6, mate_call, threat | Dreadnoughtus (all of them; pitched / filtered for its throat-sac boom, rumble, calf, tail grunt and sneeze) |
| dunkleosteus | 7 | death x2, hurt x2, living x2, threat | Dunkleosteus |
| edmontosaurus | 11 | calling, death x3, hurt x2, living x4, threat | Edmontosaurus (all of them; calling and threat low-passed and pitched down for the bellow, the threat call as the alarm, the living calls pitched up for the calf) |
| elasmotherium | 11 | death, hurt x2, living x7, threat | not in the mod yet |
| gallimimus | 6 | death x2, hurt x2, living x2 | Gallimimus (all of them; pitched for its alarm honk, the kick and the chicks' peeps) |
| giganotosaurus | 13 | death, hurt x3, living x5, roar x3, threat | Giganotosaurus |
| guanlong | 8 | death x2, hurt x2, living x4 | not in the mod yet |
| herrerasaurus | 14 | calling, death, hurt x3, living x5, roar x3, threat | Herrerasaurus |
| hyaenodon | 9 | calling, death x2, hurt x2, living x3, threat | not in the mod yet |
| hypsilophodon | 7 | hurt x3, living x4 | Hypsilophodon (all of them; pitched for its alarm honk, the kick and the death cry) |
| indominus | 5 | breath, death, hurt, living, roar | Indominus rex |
| indoraptor | 20 | attack, breath x4, calling, death x3, hurt x3, living x5, mate_call, roar, threat | Indoraptor |
| kairuku | 5 | calling, death, injured, living x2 | not in the mod yet |
| lambeosaurus | 15 | calling, death x3, hurt x4, living x5, threat x2 | Lambeosaurus (all of them; the calling recording as the crest's alarm note and, low-passed and pitched down, the contact call; the threat calls for mobbing a small hunter; the living calls pitched up for the calf) |
| leaellynasaura | 8 | death x2, hurt x2, living x4 | not in the mod yet |
| leptictidium | 8 | death x2, hurt x2, living x4 | not in the mod yet |
| livyatan | 5 | calling, death, injured, living x2 | not in the mod yet |
| ludodactylus | 9 | calling, death, hurt x2, living x3, threat x2 | not in the mod yet |
| maiasaura | 11 | calling, death x3, hurt x2, living x4, threat | not in the mod yet |
| majungasaurus | 9 | breathing, calling, death, hurt, living x3, roar, threat | not in the mod yet |
| mamenchisaurus | 13 | calling, death x2, hurt x2, living x6, mate_call, threat | Mamenchisaurus (all of them; pitched / filtered for its alarm, rumble, hatchling, club swing and sneeze) |
| mammoth | 26 | alarm_call, death, hurt x3, living x14, mate_call x3, threat x4 | not in the mod yet |
| megatherium | 10 | death, hurt x2, living x5, threat x2 | not in the mod yet |
| metriacanthosaurus | 14 | calling, death x3, hurt x3, living x4, roar x2, threat | not in the mod yet |
| microceratus | 10 | death x2, hurt x2, living x4, mate_call, threat | Microceratus (all of them; two chirps pitched up as its alarm) |
| microraptor | 11 | attack x2, death, hurt x3, living x5 | Microraptor (all of them) |
| moganopterus | 7 | calling, death, hurt, living x3, threat | not in the mod yet |
| mosasaurus | 17 | attack x5, death, hurt x3, living x5, mate_call, roar x2 | Mosasaurus |
| mussaurus | 9 | attack x2, death, hurt x2, living x3, mate_call | not in the mod yet |
| nigersaurus | 6 | attacking, death, hurt, living x3 | Nigersaurus (all of them; pitched / filtered for its rumble, warning bellow, calf and snort) |
| ornithomimus | 8 | death, hurt x3, living x4 | not in the mod yet |
| othnielia | 4 | death, hurt, living x2 | not in the mod yet |
| oviraptor | 6 | calling, death, hurt, living x2, threat | Oviraptor |
| pachycephalosaurus | 8 | calling x2, death, hurt, living x2, threat x2 | Pachycephalosaurus (all of them; pitched for the ram's grunt and the calves' bleats) |
| paraceratherium | 8 | death, hurt x2, living x3, threat x2 | not in the mod yet |
| parasaurolophus | 6 | call x2, death, hurt, living x2 | Parasaurolophus (all of them; the long call is its far-carrying alarm, pitched for the calf and the strike) |
| patagotitan | 13 | calling, death, hurt x3, living x6, mate_call, threat | not in the mod yet |
| postosuchus | 5 | attack, call x2, death x2 | not in the mod yet |
| proceratosaurus | 14 | attack x2, death, hurt x3, living x4, mate_call x2, threat x2 | not in the mod yet |
| protoceratops | 10 | death x2, hurt x2, living x4, threat x2 | Protoceratops (all of them; its threat calls pitched up for the alarm, its living sounds pitched up for the hatchlings) |
| pteranodon | 4 | call, death, hurt, living | Pteranodon |
| quetzalcoatlus | 4 | death, hurt, living, threat | Quetzalcoatlus (all of them; pitched or shortened for its warning, the snap and the hatchlings' calls) |
| raphusrex | 15 | breathing, death, hurt, living x6, roar x6 (the six roar files are byte-identical copies of the six living files) | Raphus rex (all of them; pitched / filtered / trimmed for its roar, booming call, display quaver, growl, beak snap and chick) |
| rugops | 9 | attack, death x2, hurt x2, living x4 | not in the mod yet |
| segisaurus | 7 | death x2, hurt, living x3, threat | not in the mod yet |
| sinoceratops | 10 | calling, death, hurt x2, living x4, mate_call, threat | Sinoceratops (all of them; some pitched for the ram grunt, the lick snuffle and the calf bleat) |
| smilodon | 11 | attack, breath, death, hurt x2, living x6 | Smilodon (all of them; pitched for its snarls, its roar and the cubs' mewls) |
| spinoraptor | 16 | bark x2, breathing x3, death, hurt x2, living x8 | Spinoraptor (all of them but living_4 - the same recording as bark_2; its roar, bite, threat hiss and the hatchling's chirps made from its own calls, slowed, pitched up or filtered) |
| spinosaurus | 15 | attack x2, breathing, calling, death, hurt x3, living x4, roar x2, threat | Spinosaurus |
| stegosaurus | 6 | death x2, hurt x2, living x2 | Stegosaurus (all of them; pitched for its bellow, alarm honk, tail-swing grunt, calf cry and sick breathing) |
| styracosaurus | 15 | calling, death x3, hurt x2, living x5, roar x2, threat x2 | Styracosaurus (all of them; some pitched for the gore grunt and the calf bleat) |
| suchomimus | 9 | death, hurt x2, living x4, mate_call, roar | Suchomimus |
| therizinosaurus | 7 | death, hurt, living x3, roar, threat | Therizinosaurus (all of them; pitched for the slash grunts and the calves' calls) |
| titanis | 10 | death, hurt x2, living x6, threat | not in the mod yet |
| triceratops | 5 | death, hurt, living x3 | Triceratops (all of them; pitched for its bellow, snort, gore, calf and sick breathing) |
| troodon | 10 | calling, death, hurt x3, living x3, mate_call, threat | not in the mod yet |
| tropeognathus | 8 | death, hurt x2, living x3, roar, threat | not in the mod yet |
| tyrannosaurus | 14 | breath, death x2, hurt x2, living x6, roar x3 | Tyrannosaurus rex (also the deeper V-Rex reworks) |
| vectipelta | 13 | attack, calling, death, hurt x3, living x4, mate_call, threat x2 | not in the mod yet |
| velociraptor | 17 | attack x3, bark x3, breath, death, hurt x3, living x6 | Velociraptor (all of them) |
| zhenyuanopterus | 9 | death, hurt x2, living x4, roar, threat | not in the mod yet |

`footsteps/stomp_1..4.ogg`: the footsteps of every animal with its own steps (the big ones at their own pitch; the
Dilophosaurus, Indoraptor, Mutadon, Velociraptor, Herrerasaurus, Gallimimus, Smilodon and Dimetrodon as lighter walking and running
steps). The small pets, the pterosaurs and the swimmers use Minecraft's own step sounds.
