# Abelisaurus (no recordings of its own; exec'd inside library_sounds.py): a big abelisaurid of ~2 t - its cousins'
# voices, the Carnotaurus' and the Majungasaurus', played LOWER and rougher:
#  ambient - Carnotaurus living calls at 0.9, Majungasaurus living at 0.88: a deep, grinding grumble
#  roar    - the Carnotaurus roars at 0.86 and the Majungasaurus' roar at 0.84, low-passed: heavier than either
#  threat  - the Carnotaurus threat with a coarse, slow tremolo (the rasp of the crusted head being swung)
#  growl   - Majungasaurus breathing slowed and muffled;  attack - Carnotaurus fight / Majungasaurus threat cut short
#  hurt / death - Carnotaurus, lower;  chirp - the hatchling: the Majungasaurus calling, very high
HEAVY_STEPS['abelisaurus'] = 1.0             # ~2 t on stocky legs: heavier than the Majungasaurus (1.08)
_CA, _MJ = 'carnotaurus', 'majungasaurus'
VOICE.update({
    ('abelisaurus', 'ambient1'): (dino(_CA, 'living_2'), 0.9, 'lowpass=f=2800'),
    ('abelisaurus', 'ambient2'): (dino(_MJ, 'living_2'), 0.88, 'lowpass=f=2800'),
    ('abelisaurus', 'ambient3'): (dino(_CA, 'living_4'), 0.9, 'lowpass=f=2600'),
    ('abelisaurus', 'roar1'): (dino(_CA, 'roar_2'), 0.86, 'lowpass=f=3000'),
    ('abelisaurus', 'roar2'): (dino(_MJ, 'roar'), 0.84, 'lowpass=f=3000'),
    ('abelisaurus', 'threat1'): (dino(_CA, 'threat'), 0.88, 'tremolo=f=5:d=0.45'),
    ('abelisaurus', 'threat2'): (dino(_MJ, 'threat'), 0.9, 'tremolo=f=5.5:d=0.4'),
    ('abelisaurus', 'growl1'): (dino(_MJ, 'breathing'), 0.78, 'lowpass=f=1100'),
    ('abelisaurus', 'growl2'): (dino(_CA, 'living_5'), 0.76, 'lowpass=f=1000'),
    ('abelisaurus', 'attack1'): (dino(_CA, 'fight_1'), 0.92, 'atrim=0:0.7'),
    ('abelisaurus', 'attack2'): (dino(_MJ, 'threat'), 0.95, 'atrim=0:0.6'),
    ('abelisaurus', 'hurt1'): (dino(_CA, 'hurt_1'), 0.88, ''),
    ('abelisaurus', 'hurt2'): (dino(_CA, 'hurt_3'), 0.9, ''),
    ('abelisaurus', 'death1'): (dino(_CA, 'death_1'), 0.86, 'lowpass=f=3000'),
    ('abelisaurus', 'chirp1'): (dino(_MJ, 'calling'), 1.8, 'highpass=f=250,atrim=0:1.2'),
    ('abelisaurus', 'chirp2'): (dino(_CA, 'living_1'), 1.85, 'highpass=f=250'),
})
EVENTS.update({
    'entity.abelisaurus.ambient': ['abelisaurus/ambient1', 'abelisaurus/ambient2', 'abelisaurus/ambient3'],
    'entity.abelisaurus.roar': ['abelisaurus/roar1', 'abelisaurus/roar2'],
    'entity.abelisaurus.threat': ['abelisaurus/threat1', 'abelisaurus/threat2'],
    'entity.abelisaurus.growl': ['abelisaurus/growl1', 'abelisaurus/growl2'],
    'entity.abelisaurus.attack': ['abelisaurus/attack1', 'abelisaurus/attack2'],
    'entity.abelisaurus.hurt': ['abelisaurus/hurt1', 'abelisaurus/hurt2'],
    'entity.abelisaurus.death': ['abelisaurus/death1', ('abelisaurus/death1', 0.93)],
    'entity.abelisaurus.chirp': ['abelisaurus/chirp1', 'abelisaurus/chirp2'],
    'entity.abelisaurus.step': [f'abelisaurus/step{i}' for i in range(1, 9)],
})
NEW_EVENTS.update({
    'entity.abelisaurus.ambient': 40, 'entity.abelisaurus.roar': 112, 'entity.abelisaurus.threat': 40,
    'entity.abelisaurus.growl': 24, 'entity.abelisaurus.attack': 32, 'entity.abelisaurus.hurt': 40,
    'entity.abelisaurus.death': 64, 'entity.abelisaurus.chirp': 16, 'entity.abelisaurus.step': 32,
})
