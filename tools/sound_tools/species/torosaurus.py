# Torosaurus (no recordings of its own): the Triceratops' great cousin with the biggest skull of any land animal - made
# from the Triceratops' recordings (living 1-3, hurt, death) and the Chasmosaurus' (a fellow chasmosaurine: living,
# threat), played LOWER (0.78-0.88: a bigger head, a deeper resonance) and darker (a low-pass), with its own:
#  bellow  - the territorial bellow: Triceratops living 1 / 3 well down (0.74) with a slow echo (the long frill's boom)
#  display - the frill display's huffing rumble: Chasmosaurus threat / living 4 down, a tremolo for the shaking frill
#  snort   - the warning snort: Triceratops hurt, low and short
#  calf    - a calf's bleat: Chasmosaurus living 2 / 5 high (1.6), brighter than a Triceratops calf
#  step    - the shared stomps a little lower than the Triceratops' (0.9)
HEAVY_STEPS['torosaurus'] = 0.9
_TT = 'triceratops'
_TC = 'chasmosaurus'
VOICE.update({
    ('torosaurus', 'ambient1'): (dino(_TT, 'living_1'), 0.86, 'lowpass=f=2600'),
    ('torosaurus', 'ambient2'): (dino(_TT, 'living_2'), 0.84, 'lowpass=f=2600'),
    ('torosaurus', 'ambient3'): (dino(_TC, 'living_1'), 0.82, 'lowpass=f=2400'),
    ('torosaurus', 'ambient4'): (dino(_TC, 'living_3'), 0.84, 'lowpass=f=2400'),
    ('torosaurus', 'bellow1'): (dino(_TT, 'living_1'), 0.74, 'aecho=0.8:0.5:90:0.25'),
    ('torosaurus', 'bellow2'): (dino(_TT, 'living_3'), 0.72, 'aecho=0.8:0.5:110:0.25'),
    ('torosaurus', 'display1'): (dino(_TC, 'threat'), 0.8, 'tremolo=f=9:d=0.35,lowpass=f=2200'),
    ('torosaurus', 'display2'): (dino(_TC, 'living_4'), 0.78, 'tremolo=f=8:d=0.35,lowpass=f=2200'),
    ('torosaurus', 'snort1'): (dino(_TT, 'hurt_1'), 0.78, 'lowpass=f=1800,atrim=0:0.8'),
    ('torosaurus', 'snort2'): (dino(_TC, 'hurt_2'), 0.82, 'lowpass=f=1800,atrim=0:0.7'),
    ('torosaurus', 'attack1'): (dino(_TT, 'hurt_1'), 0.94, ''),
    ('torosaurus', 'attack2'): (dino(_TC, 'hurt_1'), 0.9, 'atrim=0:1.0'),
    ('torosaurus', 'hurt1'): (dino(_TT, 'hurt_1'), 0.88, ''),
    ('torosaurus', 'hurt2'): (dino(_TC, 'hurt_3'), 0.86, ''),
    ('torosaurus', 'death1'): (dino(_TT, 'death_1'), 0.84, 'aecho=0.8:0.4:80:0.2'),
    ('torosaurus', 'calf1'): (dino(_TC, 'living_2'), 1.6, 'highpass=f=220'),
    ('torosaurus', 'calf2'): (dino(_TC, 'living_5'), 1.65, 'highpass=f=220'),
})
EVENTS.update({
    'entity.torosaurus.ambient': [f'torosaurus/ambient{i}' for i in range(1, 5)],
    'entity.torosaurus.bellow': ['torosaurus/bellow1', 'torosaurus/bellow2'],
    'entity.torosaurus.display': ['torosaurus/display1', 'torosaurus/display2'],
    'entity.torosaurus.snort': ['torosaurus/snort1', 'torosaurus/snort2', ('torosaurus/snort1', 1.08)],
    'entity.torosaurus.attack': ['torosaurus/attack1', 'torosaurus/attack2'],
    'entity.torosaurus.hurt': ['torosaurus/hurt1', 'torosaurus/hurt2'],
    'entity.torosaurus.death': ['torosaurus/death1', ('torosaurus/death1', 0.94)],
    'entity.torosaurus.calf': ['torosaurus/calf1', 'torosaurus/calf2'],
})
NEW_EVENTS.update({
    'entity.torosaurus.ambient': 32, 'entity.torosaurus.bellow': 80, 'entity.torosaurus.display': 48,
    'entity.torosaurus.snort': 24, 'entity.torosaurus.attack': 24, 'entity.torosaurus.hurt': 32,
    'entity.torosaurus.death': 48, 'entity.torosaurus.calf': 16, 'entity.torosaurus.step': 24,
})
