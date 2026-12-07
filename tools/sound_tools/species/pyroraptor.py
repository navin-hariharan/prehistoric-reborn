# Pyroraptor (no recordings of its own): a lightly built, feathered raptor - made from the Velociraptor's recordings
# and its feathered cousin the Microraptor's, played a little HIGHER than the Velociraptor (1.06-1.12) and BIRDLIER:
#  ambient - the Microraptor's living calls lower (0.78-0.82, a bigger animal) and the Velociraptor's living 2 / 4
#            higher, with a soft warble (a fast, shallow vibrato) - a chattering, bird-like murmur
#  call    - the pack's bark: the Velociraptor's barks higher (1.08-1.12), with a quick double-echo
#  roar    - bursting up through the ice: the Velociraptor's attack 3 and bark 2 with the Microraptor's attack 1 deep
#            down, an echo off the ice
#  hiss    - the breath high-passed, through a fast tremolo (the feathers rattled)
#  trill   - the feather display: the Microraptor's living 3 / 5 lower (0.72-0.76) through a fast tremolo - a rattling trill
#  attack, hurt, death - the Velociraptor's, higher (1.06-1.1); death with the Microraptor's death under it
#  step    - lighter than the Velociraptor's (1.78)
LIGHT_STEPS['pyroraptor'] = 1.78
_PV = 'velociraptor'
_PM = 'microraptor'
VOICE.update({
    ('pyroraptor', 'ambient1'): (dino(_PM, 'living_1'), 0.8, 'vibrato=f=11:d=0.25'),
    ('pyroraptor', 'ambient2'): (dino(_PM, 'living_2'), 0.78, 'vibrato=f=11:d=0.25'),
    ('pyroraptor', 'ambient3'): (dino(_PM, 'living_4'), 0.82, 'vibrato=f=12:d=0.2'),
    ('pyroraptor', 'ambient4'): (dino(_PV, 'living_2'), 1.08, 'vibrato=f=9:d=0.2'),
    ('pyroraptor', 'ambient5'): (dino(_PV, 'living_4'), 1.1, 'vibrato=f=9:d=0.2'),
    **{('pyroraptor', f'call{i}'): (dino(_PV, f'bark_{i}'), [1.1, 1.08, 1.12][i - 1], 'aecho=0.8:0.5:60|120:0.3|0.15')
       for i in range(1, 4)},
    ('pyroraptor', 'roar1'): (dino(_PV, 'attack_3'), 1.02, 'aecho=0.8:0.6:90:0.3'),
    ('pyroraptor', 'roar2'): (dino(_PV, 'bark_2'), 0.96, 'aecho=0.8:0.6:90:0.3'),
    ('pyroraptor', 'roar3'): (dino(_PM, 'attack_1'), 0.66, 'aecho=0.8:0.6:90:0.3,lowpass=f=6000'),
    ('pyroraptor', 'hiss1'): (dino(_PV, 'breath_1'), 1.1, 'highpass=f=1200,tremolo=f=24:d=0.5'),
    ('pyroraptor', 'hiss2'): (dino(_PM, 'hurt_2'), 0.74, 'highpass=f=900,tremolo=f=22:d=0.5'),
    ('pyroraptor', 'trill1'): (dino(_PM, 'living_3'), 0.74, 'tremolo=f=28:d=0.6'),
    ('pyroraptor', 'trill2'): (dino(_PM, 'living_5'), 0.72, 'tremolo=f=26:d=0.6'),
    **{('pyroraptor', f'attack{i}'): (dino(_PV, f'attack_{i}'), [1.08, 1.06, 1.1][i - 1], 'atrim=0:0.9') for i in range(1, 4)},
    **{('pyroraptor', f'hurt{i}'): (dino(_PV, f'hurt_{i}'), [1.08, 1.1, 1.06][i - 1], '') for i in range(1, 4)},
    ('pyroraptor', 'death1'): (dino(_PV, 'death_1'), 1.06, ''),
    ('pyroraptor', 'death2'): (dino(_PM, 'death'), 0.7, 'lowpass=f=5000'),
})
EVENTS.update({
    'entity.pyroraptor.ambient': [f'pyroraptor/ambient{i}' for i in range(1, 6)],
    'entity.pyroraptor.call': [f'pyroraptor/call{i}' for i in range(1, 4)],
    'entity.pyroraptor.roar': ['pyroraptor/roar1', 'pyroraptor/roar2', 'pyroraptor/roar3'],
    'entity.pyroraptor.hiss': ['pyroraptor/hiss1', 'pyroraptor/hiss2'],
    'entity.pyroraptor.trill': ['pyroraptor/trill1', 'pyroraptor/trill2'],
    'entity.pyroraptor.attack': [f'pyroraptor/attack{i}' for i in range(1, 4)],
    'entity.pyroraptor.hurt': [f'pyroraptor/hurt{i}' for i in range(1, 4)],
    'entity.pyroraptor.death': ['pyroraptor/death1', 'pyroraptor/death2'],
    'entity.pyroraptor.step': [f'pyroraptor/step{i}' for i in range(1, 9)],
    'entity.pyroraptor.step_run': [f'pyroraptor/run{i}' for i in range(1, 9)],
})
NEW_EVENTS.update({
    'entity.pyroraptor.ambient': 20, 'entity.pyroraptor.call': 64, 'entity.pyroraptor.roar': 64,
    'entity.pyroraptor.hiss': 20, 'entity.pyroraptor.trill': 32, 'entity.pyroraptor.attack': 24,
    'entity.pyroraptor.hurt': 32, 'entity.pyroraptor.death': 40, 'entity.pyroraptor.step': 14,
    'entity.pyroraptor.step_run': 18,
})
