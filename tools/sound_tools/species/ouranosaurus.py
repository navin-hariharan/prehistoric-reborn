# Ouranosaurus (no recordings of its own): made from its iguanodont cousin the Iguanodon's sources - the crestless
# duck-bills' recordings (the Edmontosaurus' and the Maiasaura's) - but played a little HIGHER than the Iguanodon's
# (1.0-1.08 against 0.94: a lighter animal, ~7-8 m against ~10), drier and nasal (band-passed: the long, flat snout and
# its broad bill), with the Parasaurolophus' living grunts for the ambient, and its own:
#  display - the sail display's bellow: the threat calls slowed (0.84-0.9) with a slow tremolo and a short echo - a
#            hollow, booming call, as if the sail were a drum
#  stab    - the thumb-spike stab's grunt: a short hurt onset, higher and lighter than the Iguanodon's
#  calf    - the calves' bleat, a touch higher than an Iguanodon calf's
HEAVY_STEPS['ouranosaurus'] = 1.12           # ~2.2-4 t, lighter than the Iguanodon (1.02)
_OE, _OM, _OP = 'edmontosaurus', 'maiasaura', 'parasaurolophus'
VOICE.update({
    ('ouranosaurus', 'ambient1'): (dino(_OE, 'living_2'), 1.04, 'highpass=f=160,lowpass=f=3600'),
    ('ouranosaurus', 'ambient2'): (dino(_OE, 'living_4'), 1.06, 'highpass=f=160,lowpass=f=3600'),
    ('ouranosaurus', 'ambient3'): (dino(_OP, 'living_1'), 1.1, 'highpass=f=180,lowpass=f=3400'),
    ('ouranosaurus', 'ambient4'): (dino(_OM, 'living_1'), 1.05, 'highpass=f=160,lowpass=f=3600'),
    ('ouranosaurus', 'call1'): (dino(_OM, 'calling'), 1.02, 'bandpass=f=900:width_type=h:w=1400'),
    ('ouranosaurus', 'call2'): (dino(_OE, 'calling'), 1.05, 'bandpass=f=900:width_type=h:w=1400'),
    ('ouranosaurus', 'alarm1'): (dino(_OE, 'threat'), 1.08, 'highpass=f=220'),
    ('ouranosaurus', 'alarm2'): (dino(_OM, 'threat'), 1.06, 'highpass=f=220'),
    ('ouranosaurus', 'display1'): (dino(_OE, 'threat'), 0.86, 'tremolo=f=4:d=0.3,aecho=0.8:0.6:90:0.3'),
    ('ouranosaurus', 'display2'): (dino(_OM, 'threat'), 0.88, 'tremolo=f=4:d=0.3,aecho=0.8:0.6:110:0.3'),
    ('ouranosaurus', 'attack1'): (dino(_OE, 'hurt_1'), 1.04, 'atrim=0:0.7'),
    ('ouranosaurus', 'attack2'): (dino(_OM, 'hurt_2'), 1.02, 'atrim=0:0.7'),
    ('ouranosaurus', 'stab1'): (dino(_OM, 'hurt_1'), 1.0, 'atrim=0:0.5,lowpass=f=2800'),
    ('ouranosaurus', 'stab2'): (dino(_OE, 'hurt_2'), 1.02, 'atrim=0:0.5,lowpass=f=2800'),
    ('ouranosaurus', 'hurt1'): (dino(_OE, 'hurt_2'), 1.06, ''),
    ('ouranosaurus', 'hurt2'): (dino(_OM, 'hurt_1'), 1.04, ''),
    ('ouranosaurus', 'death1'): (dino(_OM, 'death_2'), 1.02, ''),
    ('ouranosaurus', 'death2'): (dino(_OE, 'death_3'), 1.0, ''),
    ('ouranosaurus', 'calf1'): (dino(_OM, 'living_2'), 1.8, 'highpass=f=260'),
    ('ouranosaurus', 'calf2'): (dino(_OE, 'living_3'), 1.85, 'highpass=f=260'),
})
EVENTS.update({
    'entity.ouranosaurus.ambient': [f'ouranosaurus/ambient{i}' for i in range(1, 5)],
    'entity.ouranosaurus.call': ['ouranosaurus/call1', 'ouranosaurus/call2'],
    'entity.ouranosaurus.alarm': ['ouranosaurus/alarm1', 'ouranosaurus/alarm2'],
    'entity.ouranosaurus.display': ['ouranosaurus/display1', 'ouranosaurus/display2'],
    'entity.ouranosaurus.attack': ['ouranosaurus/attack1', 'ouranosaurus/attack2'],
    'entity.ouranosaurus.stab': ['ouranosaurus/stab1', 'ouranosaurus/stab2'],
    'entity.ouranosaurus.hurt': ['ouranosaurus/hurt1', 'ouranosaurus/hurt2'],
    'entity.ouranosaurus.death': ['ouranosaurus/death1', 'ouranosaurus/death2'],
    'entity.ouranosaurus.calf': ['ouranosaurus/calf1', 'ouranosaurus/calf2'],
})
NEW_EVENTS.update({
    'entity.ouranosaurus.ambient': 32, 'entity.ouranosaurus.call': 96, 'entity.ouranosaurus.alarm': 96,
    'entity.ouranosaurus.display': 64, 'entity.ouranosaurus.attack': 24, 'entity.ouranosaurus.stab': 24,
    'entity.ouranosaurus.hurt': 32, 'entity.ouranosaurus.death': 48, 'entity.ouranosaurus.calf': 16,
    'entity.ouranosaurus.step': 32,
})
