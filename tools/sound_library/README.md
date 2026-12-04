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
| achillobator | 16 | attack x2, bark x3, death, fight, hurt x3, living x5, mate_call | Achillobator (all of them; its roar, threat hiss, fight bouts, the hatchling's chirp and its breath made from them) |
| allosaurus | 15 | death, fight_female, hurt x3, living x5, mate_call, roar x3, threat | Allosaurus |
| alvarezsaurus | 12 | calling, death, hurt x3, living x5, mate_call, threat | Alvarezsaurus (all of them; calling and living_3 are the same file - the call is reworked lower and fuller; its alarm, snaps, cornered rattle, second death cry, the hatchling's cheeps and the digging snuffle made from its own calls, pitched, filtered or cut) |
| ankylodocus | 9 | death, hurt, living x7 | Ankylodocus (all of them; pitched / filtered / trimmed for its warning bellow, rumble, calf, club-swing grunt and sneeze) |
| ankylosaurus | 13 | attack, calling, death, hurt x3, living x4, mate_call, threat x2 | Ankylosaurus (all of them; pitched for its calf's bleats and a second club grunt) |
| apatosaurus | 11 | death, hurt x3, living x5, mate_call, threat | Apatosaurus (all of them; pitched / filtered for its rumble, mourning moan, calf and tail crack) |
| arsinoitherium | 11 | death, hurt x2, living x7, threat | Arsinoitherium (all of them; the threat is the same recording as living 6, and hurt 1-2 are byte-identical to the Elasmotherium's - played lower and darker here; the resonant territorial bellow, the warning, the butt, the courting call and the calf bleat made from its own calls, pitched, filtered, echoed or cut to the onset) |
| baryonyx | 15 | calling, death, hurt x3, living x6, mate_call, roar x2, threat | Baryonyx (all of them) |
| beelzebufo | 14 | croak x4, hurt, hurt_threat x2, long_distance_croak x4, threat x3 | Beelzebufo (all of them; its threat screams cut into 3 s pieces; its deeper answering call, the calls from the water (echo), death cries, the snap of the gulp, the tongue's smack, the gulp, the froglets' chirps and digging into the mud made from its own calls, pitched, filtered, cut to the onset or echoed) |
| brachiosaurus | 8 | death x2, hurt x2, living x4 | Brachiosaurus (all of them; pitched / filtered for its song, rumble, calf, tail swing and sneeze) |
| camarasaurus | 9 | death, hurt, living x7 | Camarasaurus (all of them; pitched / filtered for its contact calls, rumble, warning bellow, calf and tail grunt) |
| carcharodontosaurus | 10 | growl, hiss x3, hurt, living x2, roar x3 (only 6 different recordings: growl = hiss_3, hiss_1 = living_1 = living_2, hiss_2 = hurt) | Carcharodontosaurus (all 6; its death, bite, threat hiss, war cry and the hatchling's squeaks made from its own calls, pitched, filtered, echoed or trimmed) |
| carnotaurus | 15 | death, fight, hurt x3, living x5, mate_call, roar x3, threat | Carnotaurus |
| cearadactylus | 12 | calling, death x2, hurt x3, living x5, threat | Cearadactylus (all of them; its threat and a short call pitched up, high-passed and cut short as the snap of its jaws, two calls pitched up as the chicks' begging) |
| ceratosaurus | 16 | breathing, calling, death x2, hurt x2, living x3, mate_call, roar x4, threat x2 | Ceratosaurus |
| chasmosaurus | 10 | death, hurt x3, living x5, threat | Chasmosaurus (all of them; some pitched / filtered for the bellow, the warning snort, the strike, the courting croon and the calf bleat) |
| chilesaurus | 5 | death, hurt, living x3 | Chilesaurus (all of them; its contact call, alarm bark, bluff hiss-rattle, swipe grunts and the chick's cheeps made from its own calls, pitched, filtered or cut to the onset) |
| coelurus | 8 | death x2, hurt x2, living x3, threat | Coelurus (all of them; its contact call, alarm, snaps, cornered hiss-rattle and the hatchling's chirps made from its own calls, pitched, filtered or cut to the onset) |
| compsognathus | 12 | call x2, death, hurt x3, living x5, threat | Compsognathus (all of them) |
| corythosaurus | 10 | calling, death x2, hurt x2, living x4, threat | Corythosaurus (all of them; the calling recording and living_2 low-passed and pitched down for the boom and the display, the threat call as the alarm, the living calls pitched up for the calf) |
| deinosuchus | 7 | attack, call, death, death_roll, injured, living x2 | Deinosuchus (all of them; its bellow - the call and a grumble pitched low and doubled an octave down -, the open-mouthed hiss, a growl, the hatchlings' chirps and the jaw slap on the water made from its own recordings) |
| deinotherium | 26 | alarm_call, death, hurt x3, living x14, mate_call x3, threat x4 | Deinotherium (all of them; 12 are byte-identical to the mammoth folder, so every file is pitched down, slowed, darkened and the shared ones layered with a sub-octave copy - its trumpet, threat rumbles, strike, musth rumble and a calf squeal derived from its own calls) |
| dilophosaurus | 9 | death, hurt x2, living x5, spit | Dilophosaurus |
| dimetrodon | 2 | living, roar | Dimetrodon (both of them; pitched and filtered for its growl, roar, display hiss, bite, hurt and death cries, a hatchling's squeak, the basking rumble, and the eerie cave call with an echo) |
| dimorphodon | 7 | calling, death, hurt, living x3, threat | Dimorphodon (all of them; two calls pitched up and cut short as its snap, two pitched up as the chicks' cheeps) |
| diplodocus | 11 | death, hurt, living x9 | Diplodocus (all of them; pitched / filtered for its call, rumble, hatchling, tail swing and sneeze) |
| dodo | 7 | death x2, hurt x2, living x3 | not in the mod yet |
| dreadnoughtus | 13 | calling, death, hurt x3, living x6, mate_call, threat | Dreadnoughtus (all of them; pitched / filtered for its throat-sac boom, rumble, calf, tail grunt and sneeze) |
| dunkleosteus | 7 | death x2, hurt x2, living x2, threat | Dunkleosteus |
| edmontosaurus | 11 | calling, death x3, hurt x2, living x4, threat | Edmontosaurus (all of them; calling and threat low-passed and pitched down for the bellow, the threat call as the alarm, the living calls pitched up for the calf) |
| elasmotherium | 11 | death, hurt x2, living x7, threat | Elasmotherium (all but living 3 - the same audio as the threat; its hurt 1 / 2 are byte-identical to the arsinoitherium's, so always played lower, duller and bass-heavier; the bellow, the warning snort, the charge's bellow, the horn's blow and the calf's bleat derived from its own calls) |
| gallimimus | 6 | death x2, hurt x2, living x2 | Gallimimus (all of them; pitched for its alarm honk, the kick and the chicks' peeps) |
| giganotosaurus | 13 | death, hurt x3, living x5, roar x3, threat | Giganotosaurus |
| guanlong | 8 | death x2, hurt x2, living x4 | not in the mod yet |
| herrerasaurus | 14 | calling, death, hurt x3, living x5, roar x3, threat | Herrerasaurus |
| hyaenodon | 9 | calling, death x2, hurt x2, living x3, threat | Hyaenodon (all of them; its deeper and answering whoops, the pack's yips and giggles, the snap and crunch of the bite, the pups' squeals and its breath at rest made from its own calls, pitched, filtered, cut to the onset or trilled) |
| hypsilophodon | 7 | hurt x3, living x4 | Hypsilophodon (all of them; pitched for its alarm honk, the kick and the death cry) |
| indominus | 5 | breath, death, hurt, living, roar | Indominus rex |
| indoraptor | 20 | attack, breath x4, calling, death x3, hurt x3, living x5, mate_call, roar, threat | Indoraptor |
| kairuku | 5 | calling, death, injured, living x2 | Kairuku (all of them; the ecstatic display's bray from the calling recording whole and time-stretched with an echo, the contact call, the chick's peep, the threat call, the peck and the muffled underwater call made from its own calls, pitched, trimmed, filtered or trembled) |
| lambeosaurus | 15 | calling, death x3, hurt x4, living x5, threat x2 | Lambeosaurus (all of them; the calling recording as the crest's alarm note and, low-passed and pitched down, the contact call; the threat calls for mobbing a small hunter; the living calls pitched up for the calf) |
| leaellynasaura | 8 | death x2, hurt x2, living x4 | Leaellynasaura (all of them; its contact trill, alarm, the sentry's clicks, the hiss and the snaps made from its own calls, pitched, filtered, echoed or cut to the onset) |
| leptictidium | 8 | death x2, hurt x2, living x4 | Leptictidium (all of them; its happy chirp, alarm squeal, cornered hiss, nip, snuffling and the pup's squeaks made from its own calls, pitched, filtered, trimmed or fluttered) |
| livyatan | 5 | calling, death, injured, living x2 | Livyatan (all of them; its echolocation clicks are the brightest stretches of the idle moans high-passed and gated into click trains, the threat the call pitched down with a tremolo, the strikes the onsets of the injured and death cries, the calf whistles the moans pitched up, the blow two moans pitched far down and muffled) |
| ludodactylus | 9 | calling, death, hurt x2, living x3, threat x2 | Ludodactylus (all of them; its snap from the sharp onsets of the threat and hurt calls pitched up, the crest-display chatter from living 2 and the call with a tremolo, the leaf cough from short bursts of hurt 2 and threat 1 pitched up and thinned, a lower colony screech and a darker second death cry, the chicks' cheeps from its calls pitched up) |
| maiasaura | 11 | calling, death x3, hurt x2, living x4, threat | Maiasaura (all of them; its contact call, the honk on the run, the colony's mobbing honk, strikes, the calf's squeak, the nestling's begging cheep and the parent's low feeding grunt made from its own calls, pitched, filtered, trembled or cut to the onset) |
| majungasaurus | 9 | breathing, calling, death, hurt, living x3, roar, threat | Majungasaurus (all of them; its bites, the growl while it holds on and a second roar derived from them) |
| mamenchisaurus | 13 | calling, death x2, hurt x2, living x6, mate_call, threat | Mamenchisaurus (all of them; pitched / filtered for its alarm, rumble, hatchling, club swing and sneeze) |
| mammoth | 26 | alarm_call, death, hurt x3, living x14, mate_call x3, threat x4 | Woolly Mammoth (all of them; the 12 shared with the Deinotherium played a shade lower with a warm EQ so no file matches; its rumble, mourning rumble, alarm, calf squeal and trunk spray derived from its own calls) |
| megatherium | 10 | death, hurt x2, living x5, threat x2 | Megatherium (all of them; some pitched / filtered / cut for the bellow, the huffing warning, the claw-blow grunt, the snuffling sniff and the calf bleat) |
| metriacanthosaurus | 14 | calling, death x3, hurt x3, living x4, roar x2, threat | Metriacanthosaurus (all of them; pitched / filtered / trimmed for its ridge-display hiss, stalking growl, bite snarl and hatchling chirps) |
| microceratus | 10 | death x2, hurt x2, living x4, mate_call, threat | Microceratus (all of them; two chirps pitched up as its alarm) |
| microraptor | 11 | attack x2, death, hurt x3, living x5 | Microraptor (all of them) |
| moganopterus | 7 | calling, death, hurt, living x3, threat | Moganopterus (all of them; a deeper call from the air, a sped-up stretch of the roost chatter, the gape's tremolo rattle, the needle-tooth snaps, darker hurt and death cries and the hatchling's cheeps made from its own calls, pitched, filtered or cut) |
| mosasaurus | 17 | attack x5, death, hurt x3, living x5, mate_call, roar x2 | Mosasaurus |
| mussaurus | 9 | attack x2, death, hurt x2, living x3, mate_call | Mussaurus (all of them; its softer contact call, alarm bark, rearing bellow and the hatchlings' peeps made from its own calls, pitched, filtered, tremoloed or cut) |
| nigersaurus | 6 | attacking, death, hurt, living x3 | Nigersaurus (all of them; pitched / filtered for its rumble, warning bellow, calf and snort) |
| ornithomimus | 8 | death, hurt x3, living x4 | Ornithomimus (all of them; its contact / courtship call, alarm honk, cornered hiss, the peck-and-kick grunt and the chick's peeps made from its own calls, pitched, filtered or cut to the onset) |
| othnielia | 4 | death, hurt, living x2 | Othnielia (all of them; its contact call, the sentinel's alarm and warning trill, the cornered hiss, the kick squeak and the hatchling's chirps made from its own calls and hurt cry, pitched, filtered, echoed or cut to the onset) |
| oviraptor | 6 | calling, death, hurt, living x2, threat | Oviraptor |
| pachycephalosaurus | 8 | calling x2, death, hurt, living x2, threat x2 | Pachycephalosaurus (all of them; pitched for the ram's grunt and the calves' bleats) |
| paraceratherium | 8 | death, hurt x2, living x3, threat x2 | Paraceratherium (all of them; the contact bellow, the alarm blast, the strike grunt and the calf bleat are pitched / stretched / filtered from them) |
| parasaurolophus | 6 | call x2, death, hurt, living x2 | Parasaurolophus (all of them; the long call is its far-carrying alarm, pitched for the calf and the strike) |
| patagotitan | 13 | calling, death, hurt x3, living x6, mate_call, threat | Patagotitan (all of them; its far-carrying infrasound rumble an octave down and low-passed, a closer rumble, the tail-swipe / stomp grunt, the calf calls and distress cry and the snort made from its own calls, pitched, filtered or cut to the onset) |
| postosuchus | 5 | attack, call x2, death x2 | Postosuchus (all of them; only five recordings, so its growls, the booming answering roar, the dominance growl, the threat hiss and snarl, extra jaw snaps, the hurt cries, the hatchling chirps and its breathing are all derived from these five - pitched, filtered, trembled, echoed or cut to the onset) |
| proceratosaurus | 14 | attack x2, death, hurt x3, living x4, mate_call x2, threat x2 | not in the mod yet |
| protoceratops | 10 | death x2, hurt x2, living x4, threat x2 | Protoceratops (all of them; its threat calls pitched up for the alarm, its living sounds pitched up for the hatchlings) |
| pteranodon | 4 | call, death, hurt, living | Pteranodon |
| quetzalcoatlus | 4 | death, hurt, living, threat | Quetzalcoatlus (all of them; pitched or shortened for its warning, the snap and the hatchlings' calls) |
| raphusrex | 15 | breathing, death, hurt, living x6, roar x6 (the six roar files are byte-identical copies of the six living files) | Raphus rex (all of them; pitched / filtered / trimmed for its roar, booming call, display quaver, growl, beak snap and chick) |
| rugops | 9 | attack, death x2, hurt x2, living x4 | Rugops (all of them; pitched / filtered / trimmed for its roar, display hiss, carcass call, growl, snaps, sniff and hatchling) |
| segisaurus | 7 | death x2, hurt, living x3, threat | Segisaurus (all of them; its contact call, alarm, snaps, cornered hiss-rattle, a second hurt yelp, the hatchling's cheeps and the scout's "found it" chirp made from its own calls, pitched, filtered or cut) |
| sinoceratops | 10 | calling, death, hurt x2, living x4, mate_call, threat | Sinoceratops (all of them; some pitched for the ram grunt, the lick snuffle and the calf bleat) |
| smilodon | 11 | attack, breath, death, hurt x2, living x6 | Smilodon (all of them; pitched for its snarls, its roar and the cubs' mewls) |
| spinoraptor | 16 | bark x2, breathing x3, death, hurt x2, living x8 | Spinoraptor (all of them but living_4 - the same recording as bark_2; its roar, bite, threat hiss and the hatchling's chirps made from its own calls, slowed, pitched up or filtered) |
| spinosaurus | 15 | attack x2, breathing, calling, death, hurt x3, living x4, roar x2, threat | Spinosaurus |
| stegosaurus | 6 | death x2, hurt x2, living x2 | Stegosaurus (all of them; pitched for its bellow, alarm honk, tail-swing grunt, calf cry and sick breathing) |
| styracosaurus | 15 | calling, death x3, hurt x2, living x5, roar x2, threat x2 | Styracosaurus (all of them; some pitched for the gore grunt and the calf bleat) |
| suchomimus | 9 | death, hurt x2, living x4, mate_call, roar | Suchomimus |
| therizinosaurus | 7 | death, hurt, living x3, roar, threat | Therizinosaurus (all of them; pitched for the slash grunts and the calves' calls) |
| titanis | 10 | death, hurt x2, living x6, threat | Titanis (all of them; its whistling contact call, the display screech, the strike, the beak clack, a darker death cry and the chick's peeps made from its own calls, pitched, filtered, cut to the onset or echoed) |
| triceratops | 5 | death, hurt, living x3 | Triceratops (all of them; pitched for its bellow, snort, gore, calf and sick breathing) |
| troodon | 10 | calling, death, hurt x3, living x3, mate_call, threat | Troodon (all of them; its deeper call, alarm, rattling hiss, snaps, night clicks, a darker death cry and the hatchling's cheeps made from its own calls, pitched, filtered or cut to the onset) |
| tropeognathus | 8 | death, hurt x2, living x3, roar, threat | Tropeognathus (all of them; its second cry, lek display, snaps, crest clack, second death cry and the hatchling's cheeps made from them) |
| tyrannosaurus | 14 | breath, death x2, hurt x2, living x6, roar x3 | Tyrannosaurus rex (also the deeper V-Rex reworks) |
| vectipelta | 13 | attack, calling, death, hurt x3, living x4, mate_call, threat x2 | Vectipelta (all of them - but all 13 files are byte-for-byte the ankylosaurus recordings, so every one is varied: pitched up 1.18-1.4 with rubberband time-stretch, the sub-bass high-passed away, a presence peak and treble lift, the calls doubled with a formant-preserved copy, a trill / rattle on the mate call and threats, the calf peeps pitched to 2.0-2.1; a smaller, brighter animal than the Ankylosaurus) |
| velociraptor | 17 | attack x3, bark x3, breath, death, hurt x3, living x6 | Velociraptor (all of them) |
| zhenyuanopterus | 9 | death, hurt x2, living x4, roar, threat | Zhenyuanopterus (all of them; its call, the snap of the needle teeth, a darker roar and death cry, a rattling hiss, a third hurt cry and the hatchling's cheeps made from its own calls, pitched, filtered or cut) |

`footsteps/stomp_1..4.ogg`: the footsteps of every animal with its own steps (the big ones at their own pitch; the
Dilophosaurus, Indoraptor, Mutadon, Velociraptor, Herrerasaurus, Gallimimus, Smilodon and Dimetrodon as lighter walking and running
steps). The small pets, the pterosaurs and the swimmers use Minecraft's own step sounds.
