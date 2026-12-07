# Nothosaurus (batch F: the marine reptiles) - the tameable shore pet
DINOS['nothosaurus'] = ('Nothosaurus', 'Plesiosaurus + Axolotl + Fox',
                        'Tamed by hand-feeding it raw fish (cod or salmon: 1 in 3); a pet that swims with you and brings you fish.',
                        'The seal-like "false lizard" of the Triassic shores (~3.4 blocks): a long neck, a long flat head full of needle '
                        'fangs, paddle limbs. A shore pet: it waddles on land and flies through the water, fishes and brings you '
                        'part of its catch, hauls out to bask on the beach, barks. Four colour schemes and a juvenile coat.')
INFO['nothosaurus_spawn_egg'] = [DINOS['nothosaurus'][3], 'DNA formula: Plesiosaurus + Axolotl + Fox.', DINOS['nothosaurus'][2]]
INFO['nothosaurus_egg'] = ['A clutch laid in the sand of the shore: incubate it (Incubator, Peat Moss), or place it and let it hatch - one or two young.',
                           'DNA formula: Plesiosaurus + Axolotl + Fox (needs a hatched Plesiosaurus\'s DNA).']
LANG.update({
    'entity.prehistoricreborn.nothosaurus': 'Nothosaurus',
    'item.prehistoricreborn.nothosaurus_spawn_egg': 'Nothosaurus Spawn Egg',
    'block.prehistoricreborn.nothosaurus_egg': 'Nothosaurus Egg',
    'variant.prehistoricreborn.nothosaurus.sea_monsters': 'Sea Monsters (Walking with Dinosaurs)',
    'variant.prehistoricreborn.nothosaurus.muschelkalk': 'Muschelkalk',
    'variant.prehistoricreborn.nothosaurus.harbour_seal': 'Harbour Seal',
    'variant.prehistoricreborn.nothosaurus.tethys': 'Tethys',
    'variant.prehistoricreborn.nothosaurus.juvenile': 'Juvenile',
    'jade.prehistoricreborn.nothosaurus.colours': 'Colours: %s',
    'jade.prehistoricreborn.nothosaurus.basking': 'Hauled out, basking in the sun',
    'jade.prehistoricreborn.nothosaurus.fishing': 'Fishing',
    'jade.prehistoricreborn.nothosaurus.bringing': 'Bringing you a fish',
    'subtitles.prehistoricreborn.nothosaurus.ambient': 'Nothosaurus grunts',
    'subtitles.prehistoricreborn.nothosaurus.call': 'Nothosaurus barks',
    'subtitles.prehistoricreborn.nothosaurus.attack': 'Nothosaurus snaps',
    'subtitles.prehistoricreborn.nothosaurus.hurt': 'Nothosaurus hurts',
    'subtitles.prehistoricreborn.nothosaurus.death': 'Nothosaurus dies',
    'subtitles.prehistoricreborn.nothosaurus.chirp': 'Young Nothosaurus squeaks',
    'subtitles.prehistoricreborn.nothosaurus.step': 'Nothosaurus waddles',
    'subtitles.prehistoricreborn.nothosaurus.step_run': 'Nothosaurus galumphs',
})
HANDBOOK['nothosaurus'] = ('Nothosaurus',
    "Nothosaurus - the \"false lizard\" - of the Middle Triassic shores of the Tethys sea, about 240-210 million years "
    "ago (the shell-limestone, the Muschelkalk, of Germany; the Alps; China). Not a dinosaur: a SAUROPTERYGIAN, a cousin "
    "of the plesiosaurs from before they went fully to sea - built like a seal crossed with a lizard: a long neck, a "
    "long, flat head with the eyes and nostrils set high, jaws bristling with long NEEDLE FANGS (the biggest at the front, "
    "splayed out, interlocking - a trap no fish slips out of), paddle-like limbs, webbed hind feet and a long swimming "
    "tail. It hunted fish in the shallows and hauled out on the shore. Most were about 3 m long (here ~3.4 blocks, low "
    "and slender); N. giganteus reached 7. It is the Triassic leg of Walking with Dinosaurs' \"Sea Monsters\" (2003), "
    "where a colony of them bask on a beach. Four colour schemes: Sea Monsters (Walking with Dinosaurs), Muschelkalk, "
    "Harbour Seal and Tethys; the young wear a dark coat with pale yellow bands (Juvenile).\n\n"
    "Formula: Plesiosaurus + Axolotl + Fox (the plesiosaurs' Triassic cousin; the axolotl at home in the water and on "
    "land; the fox that fetches and brings you things).\n\n"
    "- A shore pet: hand-feed a wild one raw cod or salmon (1 in 3 tames it), other fish less often; a hatchling twice as "
    "easily. Right-click: sit / stand up; sneak + right-click: follow / wander. It follows you along the shore and into "
    "the water, defends you and never hurts you.\n\n"
    "- Twice at home: on land it waddles and galumphs like a seal - slow; in the water it is quick and agile (far faster "
    "than it walks), it dives, and it holds its breath for two minutes. It swims alongside you.\n\n"
    "- The fish trap: it slips into the water after the fish swimming nearby and snaps them up in its needle fangs. A "
    "tamed one BRINGS some of its catch back to you and drops it at your feet - and it fetches the fish you drop.\n\n"
    "- Hauling out: on a sunny day, fed, it climbs out onto the shore by the water and basks like a seal - flat on its "
    "belly, head up, eyes half closed - healing a little. (Sit it down on the beach and it stays.)\n\n"
    "- The bark: it greets you with a bark, barks a warning at a threat, and the others nearby answer.\n\n"
    "- Prey for the big sea hunters - the Liopleurodon, the Mosasaurus - and the big land ones. It lays a clutch of eggs "
    "in the sand; a tamed pair's young are yours.\n\n"
    "Tamed by hand-feeding it raw fish.")
_t, _x = HANDBOOK['taming']
HANDBOOK['taming'] = (_t, _x + "\n\n- The Nothosaurus is a shore pet: hand-feed it raw cod or salmon (1 in 3); it swims with you, "
    "fishes, and brings some of its catch back to your feet.")
