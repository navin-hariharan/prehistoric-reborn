# Moros intrepidus (no recordings of its own; exec'd inside library_sounds.py): a ~78 kg tyrant - the T. rex's voice
# made small (played far higher, 1.5-1.8, and thinned with a high-pass: the big chest is gone) with the Guanlong's (the
# small early tyrannosauroid's) quick snaps and yelps:
#  ambient - the T. rex's idle growls, high and dry;  roar - its roars at 1.55-1.65, high-passed: a rasping scream
#  call    - the harrier's call to the pack (and its chitter to its own): Guanlong calls a little lower, with a fast
#            stutter (tremolo) - a "kek-kek-kek" between the runners
#  pant    - the sprinter catching its breath: the T. rex's breath at 2.1, cut into short huffs
#  attack  - the Guanlong's snaps, a touch lower; snarl - the T. rex's hurt cry, high;  hurt / death - Guanlong / T. rex
#  chirp   - the hatchling: the T. rex's living calls very high (2.2)
LIGHT_STEPS['moros'] = 1.95                # ~78 kg on long, slim legs: the lightest, quickest tyrant footfalls
_TR, _GN = 'tyrannosaurus', 'guanlong'
VOICE.update({
    ('moros', 'ambient1'): (dino(_TR, 'living_1'), 1.6, 'highpass=f=180'),
    ('moros', 'ambient2'): (dino(_TR, 'living_3'), 1.65, 'highpass=f=180'),
    ('moros', 'ambient3'): (dino(_GN, 'living_2'), 1.12, 'lowpass=f=5000'),
    ('moros', 'roar1'): (dino(_TR, 'roar_1'), 1.55, 'highpass=f=220'),
    ('moros', 'roar2'): (dino(_TR, 'roar_2'), 1.62, 'highpass=f=220'),
    ('moros', 'call1'): (dino(_GN, 'living_1'), 1.05, 'tremolo=f=11:d=0.65'),
    ('moros', 'call2'): (dino(_GN, 'living_4'), 1.0, 'tremolo=f=12:d=0.6,atrim=0:1.4'),
    ('moros', 'pant1'): (dino(_TR, 'breath_1'), 2.1, 'highpass=f=400,atrim=0:0.45'),
    ('moros', 'pant2'): (dino(_TR, 'breath_1'), 2.3, 'highpass=f=450,atrim=0.3:0.7'),
    ('moros', 'attack1'): (dino(_GN, 'hurt_1'), 1.05, 'atrim=0:0.4'),
    ('moros', 'attack2'): (dino(_TR, 'living_6'), 1.75, 'highpass=f=200,atrim=0:0.6'),
    ('moros', 'snarl1'): (dino(_TR, 'hurt_2'), 1.7, 'highpass=f=200'),
    ('moros', 'snarl2'): (dino(_GN, 'death_2'), 1.1, 'atrim=0:0.9,tremolo=f=18:d=0.4'),
    ('moros', 'hurt1'): (dino(_GN, 'hurt_1'), 1.12, ''),
    ('moros', 'hurt2'): (dino(_TR, 'hurt_1'), 1.7, 'highpass=f=200'),
    ('moros', 'death1'): (dino(_TR, 'death_1'), 1.62, 'highpass=f=160'),
    ('moros', 'death2'): (dino(_GN, 'death_1'), 1.1, ''),
    ('moros', 'chirp1'): (dino(_TR, 'living_1'), 2.2, 'highpass=f=300'),
    ('moros', 'chirp2'): (dino(_GN, 'living_4'), 1.85, 'atrim=0:1.0'),
})
EVENTS.update({
    'entity.moros.ambient': ['moros/ambient1', 'moros/ambient2', 'moros/ambient3'],
    'entity.moros.roar': ['moros/roar1', 'moros/roar2'],
    'entity.moros.call': ['moros/call1', 'moros/call2'],
    'entity.moros.pant': ['moros/pant1', 'moros/pant2'],
    'entity.moros.attack': ['moros/attack1', 'moros/attack2'],
    'entity.moros.snarl': ['moros/snarl1', 'moros/snarl2'],
    'entity.moros.hurt': ['moros/hurt1', 'moros/hurt2'],
    'entity.moros.death': ['moros/death1', 'moros/death2'],
    'entity.moros.chirp': ['moros/chirp1', 'moros/chirp2'],
    'entity.moros.step': [f'moros/step{i}' for i in range(1, 9)],
    'entity.moros.step_run': [f'moros/run{i}' for i in range(1, 9)],
})
NEW_EVENTS.update({
    'entity.moros.ambient': 24, 'entity.moros.roar': 48, 'entity.moros.call': 48, 'entity.moros.pant': 12,
    'entity.moros.attack': 16, 'entity.moros.snarl': 24, 'entity.moros.hurt': 24, 'entity.moros.death': 32,
    'entity.moros.chirp': 12, 'entity.moros.step': 10, 'entity.moros.step_run': 14,
})
