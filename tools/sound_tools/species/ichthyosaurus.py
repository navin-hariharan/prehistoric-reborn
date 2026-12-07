# Ichthyosaurus (no recordings of its own): the dolphin's double, so a dolphin-like voice - whistles and clicks - from the
# Kairuku's calls raised and the Livyatan's moans pitched far up, with the Dunkleosteus' and Mosasaurus' for the snap:
#  ambient - the Kairuku's living 1 / 2 raised (1.2 / 1.25), and the Livyatan's living 1 pitched far up (1.9): whistles
#  call    - the pod's call: the Kairuku's calling raised (1.2), the Livyatan's calling far up (1.8), high-passed
#  click   - echo-like click trains: the bright starts of the Livyatan's living 1 / 2 raised (1.4 / 1.3), high-passed
#            and gated (14 and 24 clicks a second) - quicker and higher than the Livyatan's own
#  attack  - the quick snap: the Dunkleosteus' hurt 1 high and cut (1.5), the Mosasaurus' attack 4 high (1.6), cut
#  hurt / death - the Kairuku's raised (1.15), the Dunkleosteus' hurt high (1.5), the Livyatan's death far up (1.7)
#  chirp   - a newborn: the Kairuku's living 2 / 1 high (1.7 / 1.8)
#  breath  - the chuff at the surface: the Livyatan's living 2 raised (1.3), cut short, low-passed
_LV, _KA, _MO, _DK = 'livyatan', 'kairuku', 'mosasaurus', 'dunkleosteus'
_CLK = 'highpass=f=1800,highpass=f=1800,apulsator=mode=square:hz={hz}:amount=1:width=0.18,volume=2.0'
VOICE.update({
    ('ichthyosaurus', 'ambient1'): (dino(_KA, 'living_1'), 1.2, ''),
    ('ichthyosaurus', 'ambient2'): (dino(_KA, 'living_2'), 1.25, ''),
    ('ichthyosaurus', 'ambient3'): (dino(_LV, 'living_1'), 1.9, 'highpass=f=300'),
    ('ichthyosaurus', 'call1'): (dino(_KA, 'calling'), 1.2, 'aecho=0.8:0.6:120:0.25'),
    ('ichthyosaurus', 'call2'): (dino(_LV, 'calling'), 1.8, 'highpass=f=300'),
    ('ichthyosaurus', 'click1'): (dino(_LV, 'living_1'), 1.4, 'atrim=0.2:0.7,' + _CLK.format(hz=14)),
    ('ichthyosaurus', 'click2'): (dino(_LV, 'living_2'), 1.3, 'atrim=1.6:2.1,' + _CLK.format(hz=24)),
    ('ichthyosaurus', 'attack1'): (dino(_DK, 'hurt_1'), 1.5, 'atrim=0:0.5'),
    ('ichthyosaurus', 'attack2'): (dino(_MO, 'attack_4'), 1.6, 'atrim=0:0.5'),
    ('ichthyosaurus', 'hurt1'): (dino(_KA, 'injured'), 1.15, ''),
    ('ichthyosaurus', 'hurt2'): (dino(_DK, 'hurt_2'), 1.5, ''),
    ('ichthyosaurus', 'death1'): (dino(_KA, 'death'), 1.15, ''),
    ('ichthyosaurus', 'death2'): (dino(_LV, 'death'), 1.7, 'highpass=f=200'),
    ('ichthyosaurus', 'chirp1'): (dino(_KA, 'living_2'), 1.7, 'highpass=f=300'),
    ('ichthyosaurus', 'chirp2'): (dino(_KA, 'living_1'), 1.8, 'highpass=f=300'),
    ('ichthyosaurus', 'breath1'): (dino(_LV, 'living_2'), 1.3, 'atrim=0:0.9,lowpass=f=1500'),
})
EVENTS.update({
    'entity.ichthyosaurus.ambient': [f'ichthyosaurus/ambient{i}' for i in range(1, 4)],
    'entity.ichthyosaurus.call': ['ichthyosaurus/call1', 'ichthyosaurus/call2'],
    'entity.ichthyosaurus.click': ['ichthyosaurus/click1', 'ichthyosaurus/click2'],
    'entity.ichthyosaurus.attack': ['ichthyosaurus/attack1', 'ichthyosaurus/attack2'],
    'entity.ichthyosaurus.hurt': ['ichthyosaurus/hurt1', 'ichthyosaurus/hurt2'],
    'entity.ichthyosaurus.death': ['ichthyosaurus/death1', 'ichthyosaurus/death2'],
    'entity.ichthyosaurus.chirp': ['ichthyosaurus/chirp1', 'ichthyosaurus/chirp2'],
    'entity.ichthyosaurus.breath': [('ichthyosaurus/breath1', 1.0), ('ichthyosaurus/breath1', 0.9)],
})
NEW_EVENTS.update({
    'entity.ichthyosaurus.ambient': 24, 'entity.ichthyosaurus.call': 64, 'entity.ichthyosaurus.click': 24,
    'entity.ichthyosaurus.attack': 16, 'entity.ichthyosaurus.hurt': 20, 'entity.ichthyosaurus.death': 32,
    'entity.ichthyosaurus.chirp': 12, 'entity.ichthyosaurus.breath': 24,
})
