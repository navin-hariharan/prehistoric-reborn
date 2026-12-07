# Plateosaurus (no recordings of its own): made from its sauropodomorph cousin the Mussaurus' recordings (living x3, mate
# call, attack x2, hurt x2, death), played LOWER (0.8-0.88: a bigger animal, ~8 m against ~6, a longer neck - a deeper
# voice) and a little rougher, with the Camarasaurus' living calls deep down for the long call, and its own:
#  bellow - the distress bellow of one mired in the mud: the Mussaurus' mate call far down (0.7), a slow tremolo and a
#           low-pass - a hollow, honking cry
#  step   - the shared stomps a little lower than the Mussaurus' (1.08)
HEAVY_STEPS['plateosaurus'] = 1.08
_PM = 'mussaurus'
_PC = 'camarasaurus'
VOICE.update({
    **{('plateosaurus', f'ambient{i}'): (dino(_PM, f'living_{i}'), 0.86, '') for i in range(1, 4)},
    ('plateosaurus', 'call1'): (dino(_PM, 'mate_call'), 0.8, 'lowpass=f=2400'),
    ('plateosaurus', 'call2'): (dino(_PC, 'living_3'), 1.08, 'lowpass=f=2600'),
    ('plateosaurus', 'alarm1'): (dino(_PM, 'living_2'), 1.02, 'highpass=f=250,atrim=0:0.9'),
    ('plateosaurus', 'alarm2'): (dino(_PM, 'hurt_2'), 0.98, 'highpass=f=250'),
    ('plateosaurus', 'threat1'): (dino(_PM, 'mate_call'), 0.72, 'tremolo=f=6:d=0.35'),
    ('plateosaurus', 'threat2'): (dino(_PM, 'death'), 0.76, 'highpass=f=120,atrim=0:1.3'),
    ('plateosaurus', 'attack1'): (dino(_PM, 'attack_1'), 0.86, ''),
    ('plateosaurus', 'attack2'): (dino(_PM, 'attack_2'), 0.84, ''),
    ('plateosaurus', 'hurt1'): (dino(_PM, 'hurt_1'), 0.86, ''),
    ('plateosaurus', 'hurt2'): (dino(_PM, 'hurt_2'), 0.88, ''),
    ('plateosaurus', 'death1'): (dino(_PM, 'death'), 0.84, 'aecho=0.8:0.5:200:0.25'),
    ('plateosaurus', 'chirp1'): (dino(_PM, 'living_2'), 1.5, 'highpass=f=240'),
    ('plateosaurus', 'chirp2'): (dino(_PM, 'living_3'), 1.55, 'highpass=f=240'),
    ('plateosaurus', 'bellow1'): (dino(_PM, 'mate_call'), 0.7, 'tremolo=f=3:d=0.4,lowpass=f=1800'),
    ('plateosaurus', 'bellow2'): (dino(_PM, 'living_1'), 0.68, 'tremolo=f=3:d=0.4,lowpass=f=1800'),
})
EVENTS.update({
    'entity.plateosaurus.ambient': [f'plateosaurus/ambient{i}' for i in range(1, 4)],
    'entity.plateosaurus.call': ['plateosaurus/call1', 'plateosaurus/call2'],
    'entity.plateosaurus.alarm': ['plateosaurus/alarm1', 'plateosaurus/alarm2'],
    'entity.plateosaurus.threat': ['plateosaurus/threat1', 'plateosaurus/threat2'],
    'entity.plateosaurus.attack': ['plateosaurus/attack1', 'plateosaurus/attack2'],
    'entity.plateosaurus.hurt': ['plateosaurus/hurt1', 'plateosaurus/hurt2'],
    'entity.plateosaurus.death': ['plateosaurus/death1', ('plateosaurus/death1', 0.94)],
    'entity.plateosaurus.chirp': ['plateosaurus/chirp1', 'plateosaurus/chirp2'],
    'entity.plateosaurus.bellow': ['plateosaurus/bellow1', 'plateosaurus/bellow2'],
})
NEW_EVENTS.update({
    'entity.plateosaurus.ambient': 32, 'entity.plateosaurus.call': 96, 'entity.plateosaurus.alarm': 64,
    'entity.plateosaurus.threat': 48, 'entity.plateosaurus.attack': 24, 'entity.plateosaurus.hurt': 32,
    'entity.plateosaurus.death': 48, 'entity.plateosaurus.chirp': 16, 'entity.plateosaurus.step': 24,
    'entity.plateosaurus.bellow': 64,
})
