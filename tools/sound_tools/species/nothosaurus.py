# Nothosaurus (no recordings of its own): a seal-like voice - barks, grunts and moans - from the Deinosuchus' and the
# Kairuku's recordings, raised for a ~3 m animal, with the Mosasaurus' for the snap:
#  ambient - the Deinosuchus' living 1 / 2 raised (1.45 / 1.5): grumbling grunts; the Kairuku's living 1 a little lower
#            (0.85): a soft, seal-like moan
#  call    - the bark: the Kairuku's calling lowered (0.92) and cut to its first bark; the Deinosuchus' call raised (1.6)
#            and cut short, with a touch of echo off the shore
#  attack  - the snap of the needle fangs: the Deinosuchus' attack raised (1.5), the Mosasaurus' attack 1 high (1.8), cut
#  hurt / death - the Deinosuchus' raised (1.5 / 1.45), the Kairuku's injured lowered (0.95)
#  chirp   - a youngster: the Kairuku's living 2 high (1.5), the Deinosuchus' living 1 very high (2.1)
#  step    - light, slapping footfalls from the shared stomp recordings, high (a ~3 m, low-slung animal on wet sand)
_DS, _KA, _MO = 'deinosuchus', 'kairuku', 'mosasaurus'
LIGHT_STEPS['nothosaurus'] = 1.55
VOICE.update({
    ('nothosaurus', 'ambient1'): (dino(_DS, 'living_1'), 1.45, ''),
    ('nothosaurus', 'ambient2'): (dino(_DS, 'living_2'), 1.5, ''),
    ('nothosaurus', 'ambient3'): (dino(_KA, 'living_1'), 0.85, 'lowpass=f=3500'),
    ('nothosaurus', 'call1'): (dino(_KA, 'calling'), 0.92, 'atrim=0:1.0'),
    ('nothosaurus', 'call2'): (dino(_DS, 'call'), 1.6, 'atrim=0:1.2,aecho=0.8:0.5:60:0.2'),
    ('nothosaurus', 'attack1'): (dino(_DS, 'attack'), 1.5, ''),
    ('nothosaurus', 'attack2'): (dino(_MO, 'attack_1'), 1.8, 'atrim=0:0.4'),
    ('nothosaurus', 'hurt1'): (dino(_DS, 'injured'), 1.5, ''),
    ('nothosaurus', 'hurt2'): (dino(_KA, 'injured'), 0.95, ''),
    ('nothosaurus', 'death1'): (dino(_DS, 'death'), 1.45, ''),
    ('nothosaurus', 'chirp1'): (dino(_KA, 'living_2'), 1.5, 'highpass=f=250'),
    ('nothosaurus', 'chirp2'): (dino(_DS, 'living_1'), 2.1, 'highpass=f=300'),
})
EVENTS.update({
    'entity.nothosaurus.ambient': [f'nothosaurus/ambient{i}' for i in range(1, 4)],
    'entity.nothosaurus.call': ['nothosaurus/call1', 'nothosaurus/call2'],
    'entity.nothosaurus.attack': ['nothosaurus/attack1', 'nothosaurus/attack2'],
    'entity.nothosaurus.hurt': ['nothosaurus/hurt1', 'nothosaurus/hurt2'],
    'entity.nothosaurus.death': [('nothosaurus/death1', 1.0), ('nothosaurus/death1', 0.94)],
    'entity.nothosaurus.chirp': ['nothosaurus/chirp1', 'nothosaurus/chirp2'],
    'entity.nothosaurus.step': [f'nothosaurus/step{i}' for i in range(1, 9)],
    'entity.nothosaurus.step_run': [f'nothosaurus/run{i}' for i in range(1, 9)],
})
NEW_EVENTS.update({
    'entity.nothosaurus.ambient': 16, 'entity.nothosaurus.call': 32, 'entity.nothosaurus.attack': 12,
    'entity.nothosaurus.hurt': 16, 'entity.nothosaurus.death': 20, 'entity.nothosaurus.chirp': 10,
    'entity.nothosaurus.step': 10, 'entity.nothosaurus.step_run': 12,
})
