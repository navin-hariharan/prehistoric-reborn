# Becklespinax (no recordings of its own; exec'd inside library_sounds.py): its tall-spined allosauroid cousin's voice -
# the Metriacanthosaurus' recordings, a touch HIGHER (1.06-1.1: a lighter, rangier animal) and with their own colour:
#  ambient - Metriacanthosaurus living calls, a little higher, high-passed (thinner, drier)
#  roar    - its roars at 1.06 with a short slap-back echo (the sound thrown off the broad sail)
#  threat  - the sail display: its threat with a fast, shivering tremolo (the sail quivering as it flushes)
#  growl   - the low, contented rumble while it basks: its calling slowed (0.8) and muffled
#  attack  - the Allosaurus' bites, a little higher;  hurt / death - Metriacanthosaurus;  chirp - the hatchling, high
HEAVY_STEPS['becklespinax'] = 1.03             # ~1 t: between the Metriacanthosaurus and the Allosaurus (the shared stomps)
_ME, _AL = 'metriacanthosaurus', 'allosaurus'
VOICE.update({
    ('becklespinax', 'ambient1'): (dino(_ME, 'living_1'), 1.08, 'highpass=f=140'),
    ('becklespinax', 'ambient2'): (dino(_ME, 'living_3'), 1.1, 'highpass=f=140'),
    ('becklespinax', 'ambient3'): (dino(_ME, 'living_4'), 1.06, 'highpass=f=140'),
    ('becklespinax', 'roar1'): (dino(_ME, 'roar_1'), 1.06, 'aecho=0.8:0.6:45:0.3'),
    ('becklespinax', 'roar2'): (dino(_ME, 'roar_2'), 1.08, 'aecho=0.8:0.6:50:0.3'),
    ('becklespinax', 'threat1'): (dino(_ME, 'threat'), 1.06, 'tremolo=f=14:d=0.5'),
    ('becklespinax', 'threat2'): (dino(_AL, 'threat'), 1.1, 'tremolo=f=15:d=0.45'),
    ('becklespinax', 'growl1'): (dino(_ME, 'calling'), 0.8, 'lowpass=f=1200'),
    ('becklespinax', 'growl2'): (dino(_ME, 'living_2'), 0.78, 'lowpass=f=1100'),
    ('becklespinax', 'attack1'): (dino(_AL, 'hurt_3'), 1.1, 'atrim=0:0.6'),
    ('becklespinax', 'attack2'): (dino(_ME, 'hurt_2'), 1.12, 'atrim=0:0.5'),
    ('becklespinax', 'hurt1'): (dino(_ME, 'hurt_1'), 1.06, ''),
    ('becklespinax', 'hurt2'): (dino(_ME, 'hurt_3'), 1.08, ''),
    ('becklespinax', 'death1'): (dino(_ME, 'death_1'), 1.05, ''),
    ('becklespinax', 'death2'): (dino(_ME, 'death_3'), 1.07, ''),
    ('becklespinax', 'chirp1'): (dino(_ME, 'living_1'), 1.9, 'highpass=f=260'),
    ('becklespinax', 'chirp2'): (dino(_ME, 'living_2'), 1.95, 'highpass=f=260'),
})
EVENTS.update({
    'entity.becklespinax.ambient': ['becklespinax/ambient1', 'becklespinax/ambient2', 'becklespinax/ambient3'],
    'entity.becklespinax.roar': ['becklespinax/roar1', 'becklespinax/roar2'],
    'entity.becklespinax.threat': ['becklespinax/threat1', 'becklespinax/threat2'],
    'entity.becklespinax.growl': ['becklespinax/growl1', 'becklespinax/growl2'],
    'entity.becklespinax.attack': ['becklespinax/attack1', 'becklespinax/attack2'],
    'entity.becklespinax.hurt': ['becklespinax/hurt1', 'becklespinax/hurt2'],
    'entity.becklespinax.death': ['becklespinax/death1', 'becklespinax/death2'],
    'entity.becklespinax.chirp': ['becklespinax/chirp1', 'becklespinax/chirp2'],
    'entity.becklespinax.step': [f'becklespinax/step{i}' for i in range(1, 9)],
})
NEW_EVENTS.update({
    'entity.becklespinax.ambient': 40, 'entity.becklespinax.roar': 112, 'entity.becklespinax.threat': 40,
    'entity.becklespinax.growl': 20, 'entity.becklespinax.attack': 32, 'entity.becklespinax.hurt': 40,
    'entity.becklespinax.death': 64, 'entity.becklespinax.chirp': 16, 'entity.becklespinax.step': 32,
})
