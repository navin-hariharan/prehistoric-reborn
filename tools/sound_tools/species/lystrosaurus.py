# Lystrosaurus (no recordings of its own): a stocky, pig-sized synapsid, so a snuffling, grunting voice - made from the
# Protoceratops' recordings (living x4, threat x2, hurt x2, death x2: a beaked plant-eater of about its size) played
# LOWER (0.82-0.9) and low-passed (a deep, snorting grunt), with its fellow synapsid the Dimetrodon's living call sped up
# for the contact call, and its own:
#  threat - the tusk gape: the Protoceratops' threats low with a rasping tremolo - a grunting huff
#  dig    - scraping out its den / grubbing for roots: the shared footfalls sped up (2.0-2.3), high-passed, scratching
#  chirp  - the hatchlings' squeaks: the Protoceratops' living calls far up (1.6)
#  step   - the shared stomps, light and quick (1.85)
HEAVY_STEPS['lystrosaurus'] = 1.85
_YP, _YD = 'protoceratops', 'dimetrodon'
VOICE.update({
    **{('lystrosaurus', f'ambient{i}'): (dino(_YP, f'living_{i}'), 0.86, 'lowpass=f=2400') for i in range(1, 5)},
    ('lystrosaurus', 'call1'): (dino(_YD, 'living_1'), 1.3, 'highpass=f=150,lowpass=f=3000'),
    ('lystrosaurus', 'call2'): (dino(_YP, 'living_2'), 0.8, 'lowpass=f=2200,aecho=0.8:0.5:60:0.2'),
    ('lystrosaurus', 'threat1'): (dino(_YP, 'threat_1'), 0.88, 'tremolo=f=12:d=0.45,lowpass=f=2600'),
    ('lystrosaurus', 'threat2'): (dino(_YP, 'threat_2'), 0.9, 'tremolo=f=12:d=0.45,lowpass=f=2600'),
    ('lystrosaurus', 'attack1'): (dino(_YP, 'hurt_1'), 0.95, 'atrim=0:0.4'),
    ('lystrosaurus', 'attack2'): (dino(_YD, 'roar_1'), 1.4, 'atrim=0:0.45,lowpass=f=2600'),
    ('lystrosaurus', 'hurt1'): (dino(_YP, 'hurt_1'), 0.88, ''),
    ('lystrosaurus', 'hurt2'): (dino(_YP, 'hurt_2'), 0.9, ''),
    ('lystrosaurus', 'death1'): (dino(_YP, 'death_1'), 0.85, ''),
    ('lystrosaurus', 'death2'): (dino(_YP, 'death_2'), 0.86, ''),
    ('lystrosaurus', 'chirp1'): (dino(_YP, 'living_1'), 1.6, 'highpass=f=400'),
    ('lystrosaurus', 'chirp2'): (dino(_YP, 'living_3'), 1.65, 'highpass=f=400'),
    ('lystrosaurus', 'dig1'): (lib('footsteps/stomp_1.ogg'), 2.0, 'highpass=f=700,tremolo=f=14:d=0.7'),
    ('lystrosaurus', 'dig2'): (lib('footsteps/stomp_3.ogg'), 2.3, 'highpass=f=700,tremolo=f=16:d=0.7'),
})
EVENTS.update({
    'entity.lystrosaurus.ambient': [f'lystrosaurus/ambient{i}' for i in range(1, 5)],
    'entity.lystrosaurus.call': ['lystrosaurus/call1', 'lystrosaurus/call2'],
    'entity.lystrosaurus.threat': ['lystrosaurus/threat1', 'lystrosaurus/threat2'],
    'entity.lystrosaurus.attack': ['lystrosaurus/attack1', 'lystrosaurus/attack2'],
    'entity.lystrosaurus.hurt': ['lystrosaurus/hurt1', 'lystrosaurus/hurt2'],
    'entity.lystrosaurus.death': ['lystrosaurus/death1', 'lystrosaurus/death2'],
    'entity.lystrosaurus.chirp': ['lystrosaurus/chirp1', 'lystrosaurus/chirp2'],
    'entity.lystrosaurus.dig': ['lystrosaurus/dig1', 'lystrosaurus/dig2'],
})
NEW_EVENTS.update({
    'entity.lystrosaurus.ambient': 16, 'entity.lystrosaurus.call': 32, 'entity.lystrosaurus.threat': 16,
    'entity.lystrosaurus.attack': 16, 'entity.lystrosaurus.hurt': 16, 'entity.lystrosaurus.death': 16,
    'entity.lystrosaurus.chirp': 12, 'entity.lystrosaurus.dig': 10, 'entity.lystrosaurus.step': 12,
})
