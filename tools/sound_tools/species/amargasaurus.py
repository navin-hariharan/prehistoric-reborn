# Amargasaurus (no recordings of its own): a SMALL sauropod (~10 m) - made from its diplodocoid cousin the Diplodocus'
# recordings (living x9, hurt, death) and the Camarasaurus' (living x7), played HIGHER (1.28-1.4: a quarter the size of a
# Diplodocus, a shorter, narrower throat) and drier, with its own:
#  rattle - the clatter of the neck spines: the library's heavy footfall recordings played very high (2.8-3.4), cut to a
#           knock and repeated in a rapid, fading echo train (a dry, bony rattle like a bundle of sticks shaken)
#  threat - the warning honk: the Diplodocus' living calls high and rough (a tremolo)
#  step   - the shared stomps much higher than a big sauropod's (1.05): a 2.6-tonne animal
HEAVY_STEPS['amargasaurus'] = 1.05
_AM = 'diplodocus'
_AC = 'camarasaurus'
_RT = 'aecho=0.9:0.9:45|90|135|180|225|270|315:0.85|0.75|0.65|0.55|0.45|0.35|0.25,highpass=f=500'
VOICE.update({
    **{('amargasaurus', f'ambient{i}'): (dino(_AM, f'living_{n}'), 1.32, 'highpass=f=120') for i, n in enumerate((1, 3, 5, 7), 1)},
    ('amargasaurus', 'ambient5'): (dino(_AC, 'living_2'), 1.3, 'highpass=f=120'),
    ('amargasaurus', 'call1'): (dino(_AM, 'living_2'), 1.28, ''),
    ('amargasaurus', 'call2'): (dino(_AC, 'living_4'), 1.3, ''),
    ('amargasaurus', 'threat1'): (dino(_AM, 'living_6'), 1.35, 'tremolo=f=9:d=0.35'),
    ('amargasaurus', 'threat2'): (dino(_AC, 'living_6'), 1.34, 'tremolo=f=8:d=0.3'),
    ('amargasaurus', 'attack1'): (dino(_AM, 'hurt'), 1.3, 'atrim=0:0.8'),
    ('amargasaurus', 'attack2'): (dino(_AC, 'hurt'), 1.32, 'atrim=0:0.8'),
    ('amargasaurus', 'calf1'): (dino(_AM, 'living_4'), 2.1, 'highpass=f=320'),
    ('amargasaurus', 'calf2'): (dino(_AC, 'living_1'), 2.05, 'highpass=f=320'),
    ('amargasaurus', 'hurt1'): (dino(_AM, 'hurt'), 1.32, ''),
    ('amargasaurus', 'hurt2'): (dino(_AC, 'hurt'), 1.36, ''),
    ('amargasaurus', 'death1'): (dino(_AM, 'death'), 1.3, ''),
    ('amargasaurus', 'sneeze1'): (dino(_AM, 'hurt'), 1.8, 'highpass=f=450,atrim=0:0.35'),
    ('amargasaurus', 'rattle1'): (lib('footsteps/stomp_2.ogg'), 3.0, 'atrim=0:0.09,' + _RT),
    ('amargasaurus', 'rattle2'): (lib('footsteps/stomp_3.ogg'), 3.4, 'atrim=0:0.08,' + _RT),
    ('amargasaurus', 'rattle3'): (lib('footsteps/stomp_4.ogg'), 2.8, 'atrim=0:0.1,' + _RT),
})
EVENTS.update({
    'entity.amargasaurus.ambient': [f'amargasaurus/ambient{i}' for i in range(1, 6)],
    'entity.amargasaurus.call': ['amargasaurus/call1', 'amargasaurus/call2'],
    'entity.amargasaurus.threat': ['amargasaurus/threat1', 'amargasaurus/threat2'],
    'entity.amargasaurus.attack': ['amargasaurus/attack1', 'amargasaurus/attack2'],
    'entity.amargasaurus.calf': ['amargasaurus/calf1', 'amargasaurus/calf2'],
    'entity.amargasaurus.hurt': ['amargasaurus/hurt1', 'amargasaurus/hurt2'],
    'entity.amargasaurus.death': ['amargasaurus/death1', ('amargasaurus/death1', 0.94)],
    'entity.amargasaurus.sneeze': ['amargasaurus/sneeze1'],
    'entity.amargasaurus.rattle': ['amargasaurus/rattle1', 'amargasaurus/rattle2', 'amargasaurus/rattle3'],
})
NEW_EVENTS.update({
    'entity.amargasaurus.ambient': 32, 'entity.amargasaurus.call': 64, 'entity.amargasaurus.threat': 40,
    'entity.amargasaurus.attack': 24, 'entity.amargasaurus.calf': 16, 'entity.amargasaurus.hurt': 32,
    'entity.amargasaurus.death': 48, 'entity.amargasaurus.sneeze': 16, 'entity.amargasaurus.step': 24,
    'entity.amargasaurus.rattle': 40,
})
