# Atrociraptor (no recordings of its own): made from its cousin the Velociraptor's recordings, played a little LOWER
# (0.86-0.92: a heavier head, a deeper chest) and ROUGHER (a growl - tremolo - under the barks; its short, deep snout
# gives a boxier, more nasal tone: band-limited), with the Achillobator's screeches for its own:
#  ambient - the Velociraptor's living calls, lower, a faint growl under them
#  call    - the pack's bark: the barks lower with a short slap-back echo (Dominion's street chase: barks off the walls)
#  roar    - the bark 2 / attack 3 deeper still, with the Achillobator's attack screech layered (pitched up) in
#  hiss    - the breath, lower and rattling (tremolo)
#  screech - it hears the laser: the Achillobator's attack screech and the Velociraptor's bark 3 pitched UP (1.18-1.25),
#            high-passed - a thin, piercing shriek, unlike any other raptor's
#  attack, hurt, death - the Velociraptor's, lower (0.88-0.92)
LIGHT_STEPS['atrociraptor'] = 1.6        # a little heavier on its feet than the Velociraptor (1.7)
_AV = 'velociraptor'
_AA = 'achillobator'
VOICE.update({
    **{('atrociraptor', f'ambient{i}'): (dino(_AV, f'living_{i}'), [0.9, 0.88, 0.91, 0.89, 0.9, 0.87][i - 1],
                                         'tremolo=f=22:d=0.18,highpass=f=140') for i in range(1, 7)},
    **{('atrociraptor', f'call{i}'): (dino(_AV, f'bark_{i}'), [0.88, 0.86, 0.9][i - 1], 'aecho=0.8:0.35:45:0.25,lowpass=f=7000')
       for i in range(1, 4)},
    ('atrociraptor', 'roar1'): (dino(_AV, 'bark_2'), 0.76, 'tremolo=f=14:d=0.3,lowpass=f=6000'),
    ('atrociraptor', 'roar2'): (dino(_AA, 'attack_1'), 1.05, 'aecho=0.8:0.4:60:0.25'),
    ('atrociraptor', 'roar3'): (dino(_AV, 'attack_3'), 0.8, 'tremolo=f=12:d=0.3'),
    ('atrociraptor', 'hiss1'): (dino(_AV, 'breath_1'), 0.86, 'tremolo=f=16:d=0.45'),
    ('atrociraptor', 'hiss2'): (dino(_AV, 'living_5'), 0.84, 'highpass=f=900,tremolo=f=18:d=0.5'),
    ('atrociraptor', 'screech1'): (dino(_AA, 'attack_2'), 1.22, 'highpass=f=600'),
    ('atrociraptor', 'screech2'): (dino(_AV, 'bark_3'), 1.18, 'highpass=f=700,aecho=0.8:0.3:30:0.2'),
    **{('atrociraptor', f'attack{i}'): (dino(_AV, f'attack_{i}'), [0.9, 0.88, 0.92][i - 1], 'atrim=0:1.0') for i in range(1, 4)},
    **{('atrociraptor', f'hurt{i}'): (dino(_AV, f'hurt_{i}'), [0.9, 0.92, 0.88][i - 1], '') for i in range(1, 4)},
    ('atrociraptor', 'death1'): (dino(_AV, 'death_1'), 0.86, 'aecho=0.8:0.4:90:0.2'),
})
EVENTS.update({
    'entity.atrociraptor.ambient': [f'atrociraptor/ambient{i}' for i in range(1, 7)],
    'entity.atrociraptor.call': [f'atrociraptor/call{i}' for i in range(1, 4)],
    'entity.atrociraptor.roar': ['atrociraptor/roar1', 'atrociraptor/roar2', 'atrociraptor/roar3'],
    'entity.atrociraptor.hiss': ['atrociraptor/hiss1', 'atrociraptor/hiss2'],
    'entity.atrociraptor.screech': ['atrociraptor/screech1', 'atrociraptor/screech2'],
    'entity.atrociraptor.attack': [f'atrociraptor/attack{i}' for i in range(1, 4)],
    'entity.atrociraptor.hurt': [f'atrociraptor/hurt{i}' for i in range(1, 4)],
    'entity.atrociraptor.death': ['atrociraptor/death1', ('atrociraptor/death1', 0.94)],
})
NEW_EVENTS.update({
    'entity.atrociraptor.ambient': 24, 'entity.atrociraptor.call': 64, 'entity.atrociraptor.roar': 64,
    'entity.atrociraptor.hiss': 20, 'entity.atrociraptor.screech': 64, 'entity.atrociraptor.attack': 24,
    'entity.atrociraptor.hurt': 32, 'entity.atrociraptor.death': 40, 'entity.atrociraptor.step': 16,
    'entity.atrociraptor.step_run': 20,
})
EVENTS['entity.atrociraptor.step'] = [f'atrociraptor/step{i}' for i in range(1, 9)]
EVENTS['entity.atrociraptor.step_run'] = [f'atrociraptor/run{i}' for i in range(1, 9)]
