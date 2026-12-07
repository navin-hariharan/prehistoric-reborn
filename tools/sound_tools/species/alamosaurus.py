# Alamosaurus (no recordings of its own): made from its titanosaur cousins' - the Patagotitan's (living x6, calling, mate
# call, threat, hurt x3, death) for the voice and the Dreadnoughtus' (threat, calling) for the bellow - pitched a little
# HIGHER than the Patagotitan's (a smaller, stockier giant: 1.06-1.12) and drier (a high-pass takes off the boom), with its
# own:
#  bellow     - the bellow at its old foe the T. rex: the Dreadnoughtus' threat a little higher (1.05),
#               with a short slap-back echo, rougher (a tremolo), and its calling cut short and lower behind it
#  armour     - the clack of the osteoderms when a blow glances off: the shared heavy footfall recordings played very
#               high (2.6-3.0), cut to the first 0.15 s and high-passed - a hard, bony knock
#  infrasound - its herd rumble: the Patagotitan's calling and living 2 an octave down (0.54-0.56; a little higher than
#               the Patagotitan's own 0.48-0.5), low-passed at 360 Hz, a short echo
#  step       - the shared stomps a little higher than the Patagotitan's (0.64)
HEAVY_STEPS['alamosaurus'] = 0.64
_AL = 'patagotitan'
_AD = 'dreadnoughtus'
VOICE.update({
    **{('alamosaurus', f'ambient{i}'): (dino(_AL, f'living_{n}'), 1.08, 'highpass=f=70') for i, n in enumerate((1, 3, 4, 5, 6), 1)},
    ('alamosaurus', 'call1'): (dino(_AL, 'calling'), 1.08, 'highpass=f=70'),
    ('alamosaurus', 'call2'): (dino(_AL, 'mate_call'), 1.1, 'highpass=f=70'),
    ('alamosaurus', 'call3'): (dino(_AD, 'calling'), 1.12, 'highpass=f=70'),
    ('alamosaurus', 'threat1'): (dino(_AL, 'threat'), 1.08, 'highpass=f=70'),
    ('alamosaurus', 'threat2'): (dino(_AD, 'threat'), 1.1, 'highpass=f=70'),
    ('alamosaurus', 'bellow1'): (dino(_AD, 'threat'), 1.05, 'tremolo=f=7:d=0.35,aecho=0.8:0.5:120:0.4'),
    ('alamosaurus', 'bellow2'): (dino(_AL, 'calling'), 0.96, 'atrim=0:2.6,tremolo=f=6:d=0.3,aecho=0.8:0.5:140:0.35'),
    ('alamosaurus', 'attack1'): (dino(_AL, 'threat'), 0.9, 'atrim=0:1.2'),
    ('alamosaurus', 'attack2'): (dino(_AD, 'hurt_2'), 0.92, 'atrim=0:1.0'),
    ('alamosaurus', 'calf1'): (dino(_AL, 'living_3'), 1.95, 'highpass=f=260'),
    ('alamosaurus', 'calf2'): (dino(_AL, 'living_5'), 1.9, 'highpass=f=260'),
    ('alamosaurus', 'hurt1'): (dino(_AL, 'hurt_1'), 1.08, ''),
    ('alamosaurus', 'hurt2'): (dino(_AL, 'hurt_3'), 1.1, ''),
    ('alamosaurus', 'hurt3'): (dino(_AD, 'hurt_1'), 1.1, ''),
    ('alamosaurus', 'death1'): (dino(_AL, 'death'), 1.08, 'aecho=0.8:0.6:300:0.25'),
    ('alamosaurus', 'sneeze1'): (dino(_AL, 'hurt_2'), 1.55, 'highpass=f=380,atrim=0:0.45'),
    ('alamosaurus', 'sneeze2'): (dino(_AL, 'living_4'), 1.7, 'highpass=f=380,atrim=0:0.4'),
    ('alamosaurus', 'infrasound1'): (dino(_AL, 'calling'), 0.56, 'lowpass=f=360,bass=g=6:f=90,aecho=0.8:0.5:300:0.3'),
    ('alamosaurus', 'infrasound2'): (dino(_AL, 'living_2'), 0.54, 'lowpass=f=360,bass=g=6:f=90,atrim=0:9'),
    ('alamosaurus', 'armour1'): (lib('footsteps/stomp_2.ogg'), 2.6, 'atrim=0:0.15,highpass=f=600'),
    ('alamosaurus', 'armour2'): (lib('footsteps/stomp_4.ogg'), 3.0, 'atrim=0:0.15,highpass=f=700'),
})
EVENTS.update({
    'entity.alamosaurus.ambient': [f'alamosaurus/ambient{i}' for i in range(1, 6)],
    'entity.alamosaurus.call': ['alamosaurus/call1', 'alamosaurus/call2', 'alamosaurus/call3'],
    'entity.alamosaurus.threat': ['alamosaurus/threat1', 'alamosaurus/threat2'],
    'entity.alamosaurus.bellow': ['alamosaurus/bellow1', 'alamosaurus/bellow2'],
    'entity.alamosaurus.attack': ['alamosaurus/attack1', 'alamosaurus/attack2'],
    'entity.alamosaurus.calf': ['alamosaurus/calf1', 'alamosaurus/calf2'],
    'entity.alamosaurus.hurt': [f'alamosaurus/hurt{i}' for i in range(1, 4)],
    'entity.alamosaurus.death': ['alamosaurus/death1', ('alamosaurus/death1', 0.94)],
    'entity.alamosaurus.sneeze': ['alamosaurus/sneeze1', 'alamosaurus/sneeze2'],
    'entity.alamosaurus.infrasound': ['alamosaurus/infrasound1', 'alamosaurus/infrasound2'],
    'entity.alamosaurus.armour': ['alamosaurus/armour1', 'alamosaurus/armour2'],
})
NEW_EVENTS.update({
    'entity.alamosaurus.ambient': 64, 'entity.alamosaurus.call': 176, 'entity.alamosaurus.threat': 96,
    'entity.alamosaurus.bellow': 128, 'entity.alamosaurus.attack': 48, 'entity.alamosaurus.calf': 24,
    'entity.alamosaurus.hurt': 64, 'entity.alamosaurus.death': 112, 'entity.alamosaurus.sneeze': 24,
    'entity.alamosaurus.step': 64, 'entity.alamosaurus.infrasound': 256, 'entity.alamosaurus.armour': 24,
})
