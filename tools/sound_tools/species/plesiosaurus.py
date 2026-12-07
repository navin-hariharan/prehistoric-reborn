# Plesiosaurus (no recordings of its own): a gentle, smaller voice from the Livyatan's tonal moans raised (a seal-like,
# lowing call) and the Kairuku's (penguin) calls lowered, with the Mosasaurus' and the Dunkleosteus' for the snap:
#  ambient - the Livyatan's living 1 raised (1.45), and the Kairuku's living 1 lowered (0.72): soft hoots
#  call    - the Loch Ness call: the Livyatan's calling raised (1.35) with a long echo over the water, the Kairuku's
#            calling lowered (0.75) with an echo
#  attack  - the neck strike's snap: the Mosasaurus' attack 2 high and cut (1.35), the Dunkleosteus' threat (1.3), cut
#  hurt / death - the Kairuku's lowered (0.8), the Livyatan's raised (1.4 / 1.35)
#  chirp   - a newborn: the Kairuku's living 2 raised (1.15), the Livyatan's living 2 pitched right up (2.2)
#  breath  - the blow: the Mosasaurus' and the Livyatan's living 2, a little lower, low-passed and short
_LV, _KA, _MO, _DK = 'livyatan', 'kairuku', 'mosasaurus', 'dunkleosteus'
VOICE.update({
    ('plesiosaurus', 'ambient1'): (dino(_LV, 'living_1'), 1.45, 'lowpass=f=4000'),
    ('plesiosaurus', 'ambient2'): (dino(_KA, 'living_1'), 0.72, 'lowpass=f=3000'),
    ('plesiosaurus', 'ambient3'): (dino(_LV, 'living_2'), 1.5, 'atrim=0:3.0,lowpass=f=4000'),
    ('plesiosaurus', 'call1'): (dino(_LV, 'calling'), 1.35, 'aecho=0.8:0.7:260|520:0.35|0.2'),
    ('plesiosaurus', 'call2'): (dino(_KA, 'calling'), 0.75, 'aecho=0.8:0.7:240|480:0.3|0.18'),
    ('plesiosaurus', 'attack1'): (dino(_MO, 'attack_2'), 1.35, 'atrim=0:0.6'),
    ('plesiosaurus', 'attack2'): (dino(_DK, 'threat'), 1.3, 'atrim=0:0.7'),
    ('plesiosaurus', 'hurt1'): (dino(_KA, 'injured'), 0.8, ''),
    ('plesiosaurus', 'hurt2'): (dino(_LV, 'injured'), 1.4, ''),
    ('plesiosaurus', 'death1'): (dino(_LV, 'death'), 1.35, ''),
    ('plesiosaurus', 'death2'): (dino(_KA, 'death'), 0.8, ''),
    ('plesiosaurus', 'chirp1'): (dino(_KA, 'living_2'), 1.15, 'highpass=f=250'),
    ('plesiosaurus', 'chirp2'): (dino(_LV, 'living_2'), 2.2, 'atrim=0:2.0,highpass=f=300'),
    ('plesiosaurus', 'breath1'): (dino(_MO, 'living_2'), 0.9, 'atrim=0:1.2,lowpass=f=900'),
    ('plesiosaurus', 'breath2'): (dino(_LV, 'living_2'), 0.95, 'atrim=0:1.2,lowpass=f=800'),
})
EVENTS.update({
    'entity.plesiosaurus.ambient': [f'plesiosaurus/ambient{i}' for i in range(1, 4)],
    'entity.plesiosaurus.call': ['plesiosaurus/call1', 'plesiosaurus/call2'],
    'entity.plesiosaurus.attack': ['plesiosaurus/attack1', 'plesiosaurus/attack2'],
    'entity.plesiosaurus.hurt': ['plesiosaurus/hurt1', 'plesiosaurus/hurt2'],
    'entity.plesiosaurus.death': ['plesiosaurus/death1', 'plesiosaurus/death2'],
    'entity.plesiosaurus.chirp': ['plesiosaurus/chirp1', 'plesiosaurus/chirp2'],
    'entity.plesiosaurus.breath': ['plesiosaurus/breath1', 'plesiosaurus/breath2'],
})
NEW_EVENTS.update({
    'entity.plesiosaurus.ambient': 32, 'entity.plesiosaurus.call': 96, 'entity.plesiosaurus.attack': 20,
    'entity.plesiosaurus.hurt': 24, 'entity.plesiosaurus.death': 40, 'entity.plesiosaurus.chirp': 12,
    'entity.plesiosaurus.breath': 32,
})
