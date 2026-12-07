# Megalosaurus (no recordings of its own; exec'd inside library_sounds.py): an Allosaurus cousin of ~1 t, heavier-set -
# the Allosaurus' recordings played a little LOWER (0.88-0.94) and darker (low-passed), with the Ceratosaurus' throaty
# calls for its growls:
#  ambient - Allosaurus living calls, lower;  roar - its roars at 0.88-0.9 under a low-pass: a deep, rolling bellow
#  threat  - the Allosaurus threat and the Ceratosaurus' threat, lower, with a slow tremolo (a rattling hiss)
#  growl   - the low rumble as it waits at the water / sniffs out carrion: Ceratosaurus breathing, slowed
#  attack  - Allosaurus fight / hurt cries cut short;  hurt / death - Allosaurus, lower;  chirp - the hatchling, high
HEAVY_STEPS['megalosaurus'] = 1.02           # ~1 t on strong legs: a little heavier than the Allosaurus' (the shared stomps)
_AL, _CE = 'allosaurus', 'ceratosaurus'
VOICE.update({
    ('megalosaurus', 'ambient1'): (dino(_AL, 'living_1'), 0.9, 'lowpass=f=3000'),
    ('megalosaurus', 'ambient2'): (dino(_AL, 'living_3'), 0.92, 'lowpass=f=3000'),
    ('megalosaurus', 'ambient3'): (dino(_CE, 'living_2'), 0.88, 'lowpass=f=2600'),
    ('megalosaurus', 'roar1'): (dino(_AL, 'roar_1'), 0.88, 'lowpass=f=3200'),
    ('megalosaurus', 'roar2'): (dino(_AL, 'roar_3'), 0.9, 'lowpass=f=3200'),
    ('megalosaurus', 'threat1'): (dino(_AL, 'threat'), 0.9, 'tremolo=f=7:d=0.4'),
    ('megalosaurus', 'threat2'): (dino(_CE, 'threat_1'), 0.86, 'tremolo=f=6:d=0.35'),
    ('megalosaurus', 'growl1'): (dino(_CE, 'breathing'), 0.8, 'lowpass=f=1200'),
    ('megalosaurus', 'growl2'): (dino(_AL, 'living_4'), 0.78, 'lowpass=f=1100'),
    ('megalosaurus', 'attack1'): (dino(_AL, 'fight_female'), 0.94, 'atrim=0:0.7'),
    ('megalosaurus', 'attack2'): (dino(_AL, 'hurt_3'), 0.92, 'atrim=0:0.6'),
    ('megalosaurus', 'hurt1'): (dino(_AL, 'hurt_1'), 0.9, ''),
    ('megalosaurus', 'hurt2'): (dino(_AL, 'hurt_2'), 0.92, ''),
    ('megalosaurus', 'death1'): (dino(_AL, 'death'), 0.88, 'lowpass=f=3000'),
    ('megalosaurus', 'chirp1'): (dino(_AL, 'living_2'), 1.75, 'highpass=f=250'),
    ('megalosaurus', 'chirp2'): (dino(_AL, 'mate_call'), 1.8, 'highpass=f=250,atrim=0:1.2'),
})
EVENTS.update({
    'entity.megalosaurus.ambient': ['megalosaurus/ambient1', 'megalosaurus/ambient2', 'megalosaurus/ambient3'],
    'entity.megalosaurus.roar': ['megalosaurus/roar1', 'megalosaurus/roar2'],
    'entity.megalosaurus.threat': ['megalosaurus/threat1', 'megalosaurus/threat2'],
    'entity.megalosaurus.growl': ['megalosaurus/growl1', 'megalosaurus/growl2'],
    'entity.megalosaurus.attack': ['megalosaurus/attack1', 'megalosaurus/attack2'],
    'entity.megalosaurus.hurt': ['megalosaurus/hurt1', 'megalosaurus/hurt2'],
    'entity.megalosaurus.death': ['megalosaurus/death1', ('megalosaurus/death1', 0.94)],
    'entity.megalosaurus.chirp': ['megalosaurus/chirp1', 'megalosaurus/chirp2'],
    'entity.megalosaurus.step': [f'megalosaurus/step{i}' for i in range(1, 9)],
})
NEW_EVENTS.update({
    'entity.megalosaurus.ambient': 40, 'entity.megalosaurus.roar': 112, 'entity.megalosaurus.threat': 40,
    'entity.megalosaurus.growl': 24, 'entity.megalosaurus.attack': 32, 'entity.megalosaurus.hurt': 40,
    'entity.megalosaurus.death': 64, 'entity.megalosaurus.chirp': 16, 'entity.megalosaurus.step': 32,
})
