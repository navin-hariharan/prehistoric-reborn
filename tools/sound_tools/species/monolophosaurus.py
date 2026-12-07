# Monolophosaurus (no recordings of its own; exec'd inside library_sounds.py): a ~500 kg crested hunter - the
# Dilophosaurus' voice (the other crested Jurassic theropod) made bigger, and the Proceratosaurus' calls, with its own:
#  call    - the RESONATING CREST CALL: Proceratosaurus mate calls played low (0.72-0.75) through a long, hollow echo
#            (aecho) and a band-pass - the boom of air through the hollow crest
#  ambient - Dilophosaurus living calls at 0.8;  roar - Dilophosaurus living 3 / 5 at 0.72-0.75, low-passed
#  threat  - Proceratosaurus threats at 0.8 with a tremolo (the crest-display hiss);  growl - Dilophosaurus living, slow
#  attack  - Proceratosaurus attacks at 0.82;  hurt / death - Dilophosaurus, lower;  chirp - the hatchling, high
HEAVY_STEPS['monolophosaurus'] = 1.1           # ~500 kg: lighter than the Allosaurus (the shared stomps)
_DI, _PR = 'dilophosaurus', 'proceratosaurus'
VOICE.update({
    ('monolophosaurus', 'ambient1'): (dino(_DI, 'living_1'), 0.8, 'lowpass=f=3400'),
    ('monolophosaurus', 'ambient2'): (dino(_DI, 'living_2'), 0.82, 'lowpass=f=3400'),
    ('monolophosaurus', 'ambient3'): (dino(_PR, 'living_2'), 0.78, 'lowpass=f=3000'),
    ('monolophosaurus', 'roar1'): (dino(_DI, 'living_3'), 0.72, 'lowpass=f=3200'),
    ('monolophosaurus', 'roar2'): (dino(_DI, 'living_5'), 0.75, 'lowpass=f=3200'),
    ('monolophosaurus', 'call1'): (dino(_PR, 'mate_call_1'), 0.72, 'bandpass=f=500:width_type=o:w=2.5,aecho=0.8:0.7:90|180:0.45|0.3'),
    ('monolophosaurus', 'call2'): (dino(_PR, 'mate_call_2'), 0.75, 'bandpass=f=520:width_type=o:w=2.5,aecho=0.8:0.7:100|200:0.45|0.3'),
    ('monolophosaurus', 'threat1'): (dino(_PR, 'threat_1'), 0.8, 'tremolo=f=9:d=0.5'),
    ('monolophosaurus', 'threat2'): (dino(_PR, 'threat_2'), 0.82, 'tremolo=f=9:d=0.5'),
    ('monolophosaurus', 'growl1'): (dino(_DI, 'living_4'), 0.7, 'lowpass=f=1300'),
    ('monolophosaurus', 'growl2'): (dino(_DI, 'living_2'), 0.68, 'lowpass=f=1200'),
    ('monolophosaurus', 'attack1'): (dino(_PR, 'attack_1'), 0.82, ''),
    ('monolophosaurus', 'attack2'): (dino(_PR, 'attack_2'), 0.84, ''),
    ('monolophosaurus', 'hurt1'): (dino(_DI, 'hurt_1'), 0.8, ''),
    ('monolophosaurus', 'hurt2'): (dino(_DI, 'hurt_2'), 0.82, ''),
    ('monolophosaurus', 'death1'): (dino(_DI, 'death_1'), 0.78, 'lowpass=f=3200'),
    ('monolophosaurus', 'chirp1'): (dino(_PR, 'living_1'), 1.3, 'highpass=f=250'),
    ('monolophosaurus', 'chirp2'): (dino(_DI, 'living_1'), 1.4, 'highpass=f=250'),
})
EVENTS.update({
    'entity.monolophosaurus.ambient': ['monolophosaurus/ambient1', 'monolophosaurus/ambient2', 'monolophosaurus/ambient3'],
    'entity.monolophosaurus.roar': ['monolophosaurus/roar1', 'monolophosaurus/roar2'],
    'entity.monolophosaurus.call': ['monolophosaurus/call1', 'monolophosaurus/call2'],
    'entity.monolophosaurus.threat': ['monolophosaurus/threat1', 'monolophosaurus/threat2'],
    'entity.monolophosaurus.growl': ['monolophosaurus/growl1', 'monolophosaurus/growl2'],
    'entity.monolophosaurus.attack': ['monolophosaurus/attack1', 'monolophosaurus/attack2'],
    'entity.monolophosaurus.hurt': ['monolophosaurus/hurt1', 'monolophosaurus/hurt2'],
    'entity.monolophosaurus.death': ['monolophosaurus/death1', ('monolophosaurus/death1', 0.94)],
    'entity.monolophosaurus.chirp': ['monolophosaurus/chirp1', 'monolophosaurus/chirp2'],
    'entity.monolophosaurus.step': [f'monolophosaurus/step{i}' for i in range(1, 9)],
})
NEW_EVENTS.update({
    'entity.monolophosaurus.ambient': 32, 'entity.monolophosaurus.roar': 96, 'entity.monolophosaurus.call': 128,
    'entity.monolophosaurus.threat': 32, 'entity.monolophosaurus.growl': 20, 'entity.monolophosaurus.attack': 24,
    'entity.monolophosaurus.hurt': 32, 'entity.monolophosaurus.death': 48, 'entity.monolophosaurus.chirp': 16,
    'entity.monolophosaurus.step': 28,
})
