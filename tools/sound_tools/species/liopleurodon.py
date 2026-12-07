# Liopleurodon (no recordings of its own): the Mosasaurus' voice made deeper, darker and wetter (a short, massive
# pliosaur; the sea's other apex), with the Deinosuchus' and the Livyatan's for the call and the breath. Its own:
#  ambient - the Mosasaurus' living 1 / 3 / 4 lower (0.86-0.9), low-passed, with a short underwater echo
#  roar    - the Mosasaurus' roars lower (0.84 / 0.88) with a longer echo: the threat rolling through the water
#  call    - the Mosasaurus' mate call far down (0.8), and the Deinosuchus' bellow low (0.78): the mating rumble
#  attack  - the Mosasaurus' attacks 1 / 3 / 5 a little lower (0.9-0.94), the Deinosuchus' attack low (0.88)
#  hurt / death - the Mosasaurus' lower (0.9 / 0.88), the Deinosuchus' death low (0.84)
#  chirp   - a newborn: the Mosasaurus' living 2 / 5 pitched right up (1.7 / 1.8), high-passed
#  breath  - the blow at the surface: living 2 of the Mosasaurus and living 1 of the Livyatan far down, low-passed
#  sniff   - the directional smell: the Deinosuchus' and the Mosasaurus' breath-sounds raised (1.4 / 1.5), high-passed, cut
#            to short snorts
_MO, _DS, _LV = 'mosasaurus', 'deinosuchus', 'livyatan'
_UW = 'lowpass=f=2600,aecho=0.8:0.5:45:0.25'
VOICE.update({
    ('liopleurodon', 'ambient1'): (dino(_MO, 'living_1'), 0.88, _UW),
    ('liopleurodon', 'ambient2'): (dino(_MO, 'living_3'), 0.86, _UW),
    ('liopleurodon', 'ambient3'): (dino(_MO, 'living_4'), 0.9, _UW),
    ('liopleurodon', 'roar1'): (dino(_MO, 'roar_1'), 0.84, 'aecho=0.8:0.6:70|140:0.3|0.18'),
    ('liopleurodon', 'roar2'): (dino(_MO, 'roar_2'), 0.88, 'aecho=0.8:0.6:70|140:0.3|0.18'),
    ('liopleurodon', 'call1'): (dino(_MO, 'mate_call'), 0.8, 'lowpass=f=2000'),
    ('liopleurodon', 'call2'): (dino(_DS, 'call'), 0.78, 'lowpass=f=1800,aecho=0.8:0.6:90:0.3'),
    ('liopleurodon', 'attack1'): (dino(_MO, 'attack_1'), 0.92, ''),
    ('liopleurodon', 'attack2'): (dino(_MO, 'attack_3'), 0.9, ''),
    ('liopleurodon', 'attack3'): (dino(_MO, 'attack_5'), 0.94, ''),
    ('liopleurodon', 'attack4'): (dino(_DS, 'attack'), 0.88, 'lowpass=f=3000'),
    ('liopleurodon', 'hurt1'): (dino(_MO, 'hurt_1'), 0.9, ''),
    ('liopleurodon', 'hurt2'): (dino(_MO, 'hurt_3'), 0.88, ''),
    ('liopleurodon', 'death1'): (dino(_MO, 'death'), 0.88, ''),
    ('liopleurodon', 'death2'): (dino(_DS, 'death'), 0.84, 'lowpass=f=2400'),
    ('liopleurodon', 'chirp1'): (dino(_MO, 'living_2'), 1.7, 'highpass=f=200'),
    ('liopleurodon', 'chirp2'): (dino(_MO, 'living_5'), 1.8, 'highpass=f=200'),
    ('liopleurodon', 'breath1'): (dino(_MO, 'living_2'), 0.62, 'lowpass=f=650'),
    ('liopleurodon', 'breath2'): (dino(_LV, 'living_1'), 0.7, 'atrim=0:1.6,lowpass=f=700'),
    ('liopleurodon', 'sniff1'): (dino(_DS, 'living_1'), 1.4, 'highpass=f=500,atrim=0:0.6'),
    ('liopleurodon', 'sniff2'): (dino(_MO, 'living_4'), 1.5, 'highpass=f=600,atrim=0:0.5'),
})
EVENTS.update({
    'entity.liopleurodon.ambient': [f'liopleurodon/ambient{i}' for i in range(1, 4)],
    'entity.liopleurodon.roar': ['liopleurodon/roar1', 'liopleurodon/roar2'],
    'entity.liopleurodon.call': ['liopleurodon/call1', 'liopleurodon/call2'],
    'entity.liopleurodon.attack': [f'liopleurodon/attack{i}' for i in range(1, 5)],
    'entity.liopleurodon.hurt': ['liopleurodon/hurt1', 'liopleurodon/hurt2'],
    'entity.liopleurodon.death': ['liopleurodon/death1', 'liopleurodon/death2'],
    'entity.liopleurodon.chirp': ['liopleurodon/chirp1', 'liopleurodon/chirp2'],
    'entity.liopleurodon.breath': ['liopleurodon/breath1', 'liopleurodon/breath2'],
    'entity.liopleurodon.sniff': ['liopleurodon/sniff1', 'liopleurodon/sniff2'],
})
NEW_EVENTS.update({
    'entity.liopleurodon.ambient': 48, 'entity.liopleurodon.roar': 112, 'entity.liopleurodon.call': 128,
    'entity.liopleurodon.attack': 32, 'entity.liopleurodon.hurt': 40, 'entity.liopleurodon.death': 64,
    'entity.liopleurodon.chirp': 16, 'entity.liopleurodon.breath': 40, 'entity.liopleurodon.sniff': 20,
})
