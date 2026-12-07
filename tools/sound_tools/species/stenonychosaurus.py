# Stenonychosaurus (no recordings of its own): made from the Troodon's recordings (the same animal, as many still say) -
# played a little LOWER (0.9-0.95: drawn a little bigger) and with an owl-like, hollow quality (a low-passed echo: the
# night hunter's hoot), plus the Ornithomimus' living calls for its chatter:
#  ambient - the Troodon's living calls lower and the Ornithomimus' living 2 / 4 higher, softly echoed - a cooing chatter
#  call    - the calling recording lower (0.9) with a hollow echo, and the mate call
#  alarm   - the calling recording higher (1.22), high-passed, and the Ornithomimus' hurt 1 high
#  click   - the Troodon's clicks, a little lower (1.6-1.7) and drier: its contact clicks (and the click of its claws on a
#            gate)
#  threat  - the threat hiss lower (0.86) with a slower rattle
#  attack, hurt, death - the Troodon's, lower (0.9-0.94);  chirp - its hatchlings: living calls high (1.5)
#  (its mimicry plays the vanilla animals' own calls - it repeats what it heard)
LIGHT_STEPS['stenonychosaurus'] = 1.7
_ST = 'troodon'
_SO = 'ornithomimus'
VOICE.update({
    **{('stenonychosaurus', f'ambient{i}'): (dino(_ST, f'living_{i}'), [0.93, 0.92, 0.95][i - 1], 'aecho=0.8:0.4:40:0.2') for i in range(1, 4)},
    ('stenonychosaurus', 'ambient4'): (dino(_SO, 'living_2'), 1.15, 'aecho=0.8:0.4:40:0.2,lowpass=f=6000'),
    ('stenonychosaurus', 'ambient5'): (dino(_SO, 'living_4'), 1.12, 'aecho=0.8:0.4:40:0.2,lowpass=f=6000'),
    ('stenonychosaurus', 'call1'): (dino(_ST, 'calling'), 0.9, 'aecho=0.8:0.6:110:0.35,lowpass=f=5000'),
    ('stenonychosaurus', 'call2'): (dino(_ST, 'mate_call'), 0.94, 'aecho=0.8:0.5:90:0.3'),
    ('stenonychosaurus', 'alarm1'): (dino(_ST, 'calling'), 1.22, 'highpass=f=650'),
    ('stenonychosaurus', 'alarm2'): (dino(_SO, 'hurt_1'), 1.25, 'highpass=f=650'),
    ('stenonychosaurus', 'click1'): (dino(_ST, 'living_2'), 1.65, 'atrim=0:0.1,bandpass=f=3000:width_type=o:w=1.0'),
    ('stenonychosaurus', 'click2'): (dino(_ST, 'living_3'), 1.7, 'atrim=0:0.09,bandpass=f=3200:width_type=o:w=1.0'),
    ('stenonychosaurus', 'threat1'): (dino(_ST, 'threat'), 0.86, 'tremolo=f=9:d=0.45'),
    ('stenonychosaurus', 'threat2'): (dino(_ST, 'threat'), 0.94, ''),
    ('stenonychosaurus', 'attack1'): (dino(_ST, 'threat'), 1.1, 'atrim=0:0.4'),
    ('stenonychosaurus', 'attack2'): (dino(_ST, 'hurt_2'), 1.08, 'atrim=0:0.35'),
    **{('stenonychosaurus', f'hurt{i}'): (dino(_ST, f'hurt_{i}'), [0.92, 0.94, 0.9][i - 1], '') for i in range(1, 4)},
    ('stenonychosaurus', 'death1'): (dino(_ST, 'death'), 0.92, 'aecho=0.8:0.4:100:0.25'),
    ('stenonychosaurus', 'chirp1'): (dino(_ST, 'living_3'), 1.5, ''),
    ('stenonychosaurus', 'chirp2'): (dino(_SO, 'living_1'), 1.6, 'highpass=f=300'),
})
EVENTS.update({
    'entity.stenonychosaurus.ambient': [f'stenonychosaurus/ambient{i}' for i in range(1, 6)],
    'entity.stenonychosaurus.call': ['stenonychosaurus/call1', 'stenonychosaurus/call2'],
    'entity.stenonychosaurus.alarm': ['stenonychosaurus/alarm1', 'stenonychosaurus/alarm2'],
    'entity.stenonychosaurus.click': ['stenonychosaurus/click1', 'stenonychosaurus/click2', ('stenonychosaurus/click1', 1.1)],
    'entity.stenonychosaurus.threat': ['stenonychosaurus/threat1', 'stenonychosaurus/threat2'],
    'entity.stenonychosaurus.attack': ['stenonychosaurus/attack1', 'stenonychosaurus/attack2'],
    'entity.stenonychosaurus.hurt': [f'stenonychosaurus/hurt{i}' for i in range(1, 4)],
    'entity.stenonychosaurus.death': ['stenonychosaurus/death1', ('stenonychosaurus/death1', 0.95)],
    'entity.stenonychosaurus.chirp': ['stenonychosaurus/chirp1', 'stenonychosaurus/chirp2'],
    'entity.stenonychosaurus.step': [f'stenonychosaurus/step{i}' for i in range(1, 9)],
    'entity.stenonychosaurus.step_run': [f'stenonychosaurus/run{i}' for i in range(1, 9)],
})
NEW_EVENTS.update({
    'entity.stenonychosaurus.ambient': 24, 'entity.stenonychosaurus.call': 48, 'entity.stenonychosaurus.alarm': 32,
    'entity.stenonychosaurus.click': 12, 'entity.stenonychosaurus.threat': 24, 'entity.stenonychosaurus.attack': 16,
    'entity.stenonychosaurus.hurt': 24, 'entity.stenonychosaurus.death': 32, 'entity.stenonychosaurus.chirp': 12,
    'entity.stenonychosaurus.step': 16, 'entity.stenonychosaurus.step_run': 16,
})
