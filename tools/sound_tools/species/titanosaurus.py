# Titanosaurus (no recordings of its own): the BIGGEST-FEELING voice of its family - made from its titanosaur cousin the
# Patagotitan's recordings (living x6, calling, mate call, threat, hurt x3, death) and the Brachiosaurus' (living x4,
# hurt, death), played DEEPER than either (0.82-0.9: the walking mountain of ARK) and slower, with a hall of echo:
#  ambient    - Patagotitan living 1/4/6 and Brachiosaurus living 2/3 played low (0.86-0.9), a long, soft echo
#  call       - the herd call: the Patagotitan's calling and the Brachiosaurus' living 1 low (0.84-0.88), echoing
#  rumble     - the contented / riders-aboard rumble: Patagotitan living 6 and living 4 very low (0.62-0.66), low-passed
#  threat     - the warning bellow: the Patagotitan's threat low (0.86), a slow tremolo; and layered over a stomp
#  attack     - the grunt of the tail swipe and stomp: the threat's first 1.4 s and hurt 2, low (0.78-0.8)
#  infrasound - its rumble: the Patagotitan's calling and living 2 lower still (0.44-0.46), the bass lifted, a long echo
#  calf       - a hatchling: Brachiosaurus living 4 and Patagotitan living 5 high (1.75-1.8), thinned
#  hurt / death / sneeze - the cousins' cries lower (0.88-0.92)
#  step       - the shared stomps a touch below the Patagotitan's (0.56): the heaviest-built of them all
HEAVY_STEPS['titanosaurus'] = 0.56
_TP = 'patagotitan'
_TB = 'brachiosaurus'
VOICE.update({
    ('titanosaurus', 'ambient1'): (dino(_TP, 'living_1'), 0.88, 'aecho=0.8:0.7:260:0.25'),
    ('titanosaurus', 'ambient2'): (dino(_TP, 'living_4'), 0.9, 'aecho=0.8:0.7:260:0.25'),
    ('titanosaurus', 'ambient3'): (dino(_TP, 'living_6'), 0.86, 'aecho=0.8:0.7:260:0.25'),
    ('titanosaurus', 'ambient4'): (dino(_TB, 'living_2'), 0.86, 'aecho=0.8:0.7:260:0.25'),
    ('titanosaurus', 'ambient5'): (dino(_TB, 'living_3'), 0.88, 'aecho=0.8:0.7:260:0.25'),
    ('titanosaurus', 'call1'): (dino(_TP, 'calling'), 0.86, 'aecho=0.8:0.6:420:0.35'),
    ('titanosaurus', 'call2'): (dino(_TP, 'mate_call'), 0.88, 'aecho=0.8:0.6:420:0.35'),
    ('titanosaurus', 'call3'): (dino(_TB, 'living_1'), 0.84, 'aecho=0.8:0.6:420:0.35'),
    ('titanosaurus', 'rumble1'): (dino(_TP, 'living_6'), 0.64, 'lowpass=f=650'),
    ('titanosaurus', 'rumble2'): (dino(_TP, 'living_4'), 0.62, 'lowpass=f=650'),
    ('titanosaurus', 'threat1'): (dino(_TP, 'threat'), 0.86, 'tremolo=f=4:d=0.3'),
    ('titanosaurus', 'threat2'): (dino(_TB, 'hurt_2'), 0.84, 'aecho=0.8:0.6:300:0.3'),
    ('titanosaurus', 'attack1'): (dino(_TP, 'threat'), 0.78, 'atrim=0:1.4'),
    ('titanosaurus', 'attack2'): (dino(_TP, 'hurt_2'), 0.8, ''),
    ('titanosaurus', 'calf1'): (dino(_TB, 'living_4'), 1.75, 'highpass=f=240'),
    ('titanosaurus', 'calf2'): (dino(_TP, 'living_5'), 1.8, 'highpass=f=240'),
    ('titanosaurus', 'hurt1'): (dino(_TP, 'hurt_1'), 0.9, ''),
    ('titanosaurus', 'hurt2'): (dino(_TP, 'hurt_3'), 0.88, ''),
    ('titanosaurus', 'hurt3'): (dino(_TB, 'hurt_1'), 0.9, ''),
    ('titanosaurus', 'death1'): (dino(_TP, 'death'), 0.88, 'aecho=0.8:0.7:500:0.35'),
    ('titanosaurus', 'death2'): (dino(_TB, 'death_1'), 0.86, 'aecho=0.8:0.7:500:0.35'),
    ('titanosaurus', 'sneeze1'): (dino(_TP, 'hurt_1'), 1.3, 'highpass=f=300,atrim=0:0.55'),
    ('titanosaurus', 'sneeze2'): (dino(_TB, 'living_4'), 1.35, 'highpass=f=300,atrim=0:0.5'),
    ('titanosaurus', 'infrasound1'): (dino(_TP, 'calling'), 0.46, 'lowpass=f=280,bass=g=9:f=70,aecho=0.8:0.6:600:0.35'),
    ('titanosaurus', 'infrasound2'): (dino(_TP, 'living_2'), 0.44, 'lowpass=f=280,bass=g=9:f=70,atrim=0:10'),
})
EVENTS.update({
    'entity.titanosaurus.ambient': [f'titanosaurus/ambient{i}' for i in range(1, 6)],
    'entity.titanosaurus.call': ['titanosaurus/call1', 'titanosaurus/call2', 'titanosaurus/call3'],
    'entity.titanosaurus.rumble': ['titanosaurus/rumble1', 'titanosaurus/rumble2'],
    'entity.titanosaurus.threat': ['titanosaurus/threat1', 'titanosaurus/threat2'],
    'entity.titanosaurus.attack': ['titanosaurus/attack1', 'titanosaurus/attack2'],
    'entity.titanosaurus.calf': ['titanosaurus/calf1', 'titanosaurus/calf2'],
    'entity.titanosaurus.hurt': [f'titanosaurus/hurt{i}' for i in range(1, 4)],
    'entity.titanosaurus.death': ['titanosaurus/death1', 'titanosaurus/death2'],
    'entity.titanosaurus.sneeze': ['titanosaurus/sneeze1', 'titanosaurus/sneeze2'],
    'entity.titanosaurus.infrasound': ['titanosaurus/infrasound1', 'titanosaurus/infrasound2'],
})
NEW_EVENTS.update({
    'entity.titanosaurus.ambient': 72, 'entity.titanosaurus.call': 208, 'entity.titanosaurus.rumble': 40,
    'entity.titanosaurus.threat': 112, 'entity.titanosaurus.attack': 56, 'entity.titanosaurus.calf': 24,
    'entity.titanosaurus.hurt': 72, 'entity.titanosaurus.death': 128, 'entity.titanosaurus.sneeze': 24,
    'entity.titanosaurus.step': 80, 'entity.titanosaurus.infrasound': 256,
})
