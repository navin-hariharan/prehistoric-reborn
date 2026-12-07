# Elaphrosaurus (no recordings of its own): a slender ceratosaur of the Gallimimus' build - made from the Gallimimus'
# recordings and the Ornithomimus', with a ceratosaur's growl (the Ceratosaurus' living calls far up) under them:
#  ambient - the Ornithomimus' living calls a little lower (0.92-0.95) and the Gallimimus' living 2 higher (1.1), with a
#            quick stutter (tremolo) - a chattering, goose-like burble
#  call    - the flock's alarm: the Gallimimus' living calls higher (1.25-1.3), clipped short, and the Ceratosaurus'
#            living 1 pitched up (1.6) - a sharp, barking honk
#  attack  - the kick's grunt: the Gallimimus' hurt 1 onset, higher (1.2)
#  hurt, death - the Ornithomimus' and the Gallimimus', higher (1.08-1.12)
#  chick   - the chicks: the Ornithomimus' living calls very high (1.7), high-passed
#  step    - quick, light footfalls (a 200 kg sprinter: lighter than the Gallimimus')
LIGHT_STEPS['elaphrosaurus'] = 1.55
_EG = 'gallimimus'
_EO = 'ornithomimus'
_EC = 'ceratosaurus'
VOICE.update({
    ('elaphrosaurus', 'ambient1'): (dino(_EO, 'living_1'), 0.94, 'tremolo=f=12:d=0.3'),
    ('elaphrosaurus', 'ambient2'): (dino(_EO, 'living_3'), 0.92, 'tremolo=f=12:d=0.3'),
    ('elaphrosaurus', 'ambient3'): (dino(_EG, 'living_2'), 1.1, 'tremolo=f=10:d=0.25'),
    ('elaphrosaurus', 'call1'): (dino(_EG, 'living_1'), 1.28, 'atrim=0:0.8'),
    ('elaphrosaurus', 'call2'): (dino(_EG, 'living_2'), 1.25, 'atrim=0:0.8'),
    ('elaphrosaurus', 'call3'): (dino(_EC, 'living_1'), 1.6, 'atrim=0:0.7,highpass=f=300'),
    ('elaphrosaurus', 'attack1'): (dino(_EG, 'hurt_1'), 1.2, 'atrim=0:0.5'),
    ('elaphrosaurus', 'attack2'): (dino(_EO, 'hurt_2'), 1.15, 'atrim=0:0.5'),
    ('elaphrosaurus', 'hurt1'): (dino(_EO, 'hurt_1'), 1.08, ''),
    ('elaphrosaurus', 'hurt2'): (dino(_EG, 'hurt_2'), 1.12, ''),
    ('elaphrosaurus', 'death1'): (dino(_EO, 'death_1'), 1.08, ''),
    ('elaphrosaurus', 'death2'): (dino(_EG, 'death_1'), 1.12, 'lowpass=f=6000'),
    ('elaphrosaurus', 'chick1'): (dino(_EO, 'living_2'), 1.7, 'highpass=f=300'),
    ('elaphrosaurus', 'chick2'): (dino(_EO, 'living_4'), 1.72, 'highpass=f=300'),
})
EVENTS.update({
    'entity.elaphrosaurus.ambient': [f'elaphrosaurus/ambient{i}' for i in range(1, 4)],
    'entity.elaphrosaurus.call': [f'elaphrosaurus/call{i}' for i in range(1, 4)],
    'entity.elaphrosaurus.attack': ['elaphrosaurus/attack1', 'elaphrosaurus/attack2'],
    'entity.elaphrosaurus.hurt': ['elaphrosaurus/hurt1', 'elaphrosaurus/hurt2'],
    'entity.elaphrosaurus.death': ['elaphrosaurus/death1', 'elaphrosaurus/death2'],
    'entity.elaphrosaurus.chick': ['elaphrosaurus/chick1', 'elaphrosaurus/chick2'],
    'entity.elaphrosaurus.step': [f'elaphrosaurus/step{i}' for i in range(1, 9)],
    'entity.elaphrosaurus.step_run': [f'elaphrosaurus/run{i}' for i in range(1, 9)],
})
NEW_EVENTS.update({
    'entity.elaphrosaurus.ambient': 24, 'entity.elaphrosaurus.call': 64, 'entity.elaphrosaurus.attack': 16,
    'entity.elaphrosaurus.hurt': 24, 'entity.elaphrosaurus.death': 32, 'entity.elaphrosaurus.chick': 12,
    'entity.elaphrosaurus.step': 16, 'entity.elaphrosaurus.step_run': 20,
})
