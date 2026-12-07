# Lesothosaurus (no recordings of its own): made from its cousins' recordings - the Othnielia's (living x2, hurt,
# death) and the Leaellynasaura's (living x4, hurt x2) - played HIGH (1.2-1.35: the smallest of them, ~1 m), short and
# clipped, with its own:
#  alarm - the sentinel's call every plant-eater heeds: piping and repeated - the living calls far up (1.55-1.65),
#          high-passed, with a quick double echo (the alarm going round the flock)
#  chirp - the hatchlings' peeps: the Othnielia's living calls right up (1.8)
_LO, _LL = 'othnielia', 'leaellynasaura'
VOICE.update({
    ('lesothosaurus', 'ambient1'): (dino(_LO, 'living_1'), 1.25, 'highpass=f=300'),
    ('lesothosaurus', 'ambient2'): (dino(_LO, 'living_2'), 1.28, 'highpass=f=300'),
    ('lesothosaurus', 'ambient3'): (dino(_LL, 'living_3'), 1.22, 'highpass=f=300,atrim=0:0.8'),
    ('lesothosaurus', 'call1'): (dino(_LL, 'living_1'), 1.2, 'highpass=f=260'),
    ('lesothosaurus', 'call2'): (dino(_LO, 'living_2'), 1.15, 'highpass=f=260'),
    ('lesothosaurus', 'alarm1'): (dino(_LO, 'living_1'), 1.6, 'highpass=f=700,aecho=0.8:0.8:90|180:0.5|0.3'),
    ('lesothosaurus', 'alarm2'): (dino(_LL, 'living_2'), 1.55, 'highpass=f=700,aecho=0.8:0.8:90|180:0.5|0.3'),
    ('lesothosaurus', 'alarm3'): (dino(_LL, 'living_4'), 1.65, 'highpass=f=700,aecho=0.8:0.8:80|160:0.5|0.3'),
    ('lesothosaurus', 'attack1'): (dino(_LO, 'hurt_1'), 1.35, 'atrim=0:0.3'),
    ('lesothosaurus', 'attack2'): (dino(_LL, 'hurt_2'), 1.3, 'atrim=0:0.3'),
    ('lesothosaurus', 'hurt1'): (dino(_LO, 'hurt_1'), 1.28, ''),
    ('lesothosaurus', 'hurt2'): (dino(_LL, 'hurt_1'), 1.25, ''),
    ('lesothosaurus', 'death1'): (dino(_LO, 'death_1'), 1.22, ''),
    ('lesothosaurus', 'chirp1'): (dino(_LO, 'living_1'), 1.8, 'highpass=f=600'),
    ('lesothosaurus', 'chirp2'): (dino(_LO, 'living_2'), 1.85, 'highpass=f=600'),
})
EVENTS.update({
    'entity.lesothosaurus.ambient': [f'lesothosaurus/ambient{i}' for i in range(1, 4)],
    'entity.lesothosaurus.call': ['lesothosaurus/call1', 'lesothosaurus/call2'],
    'entity.lesothosaurus.alarm': [f'lesothosaurus/alarm{i}' for i in range(1, 4)],
    'entity.lesothosaurus.attack': ['lesothosaurus/attack1', 'lesothosaurus/attack2'],
    'entity.lesothosaurus.hurt': ['lesothosaurus/hurt1', 'lesothosaurus/hurt2'],
    'entity.lesothosaurus.death': ['lesothosaurus/death1', ('lesothosaurus/death1', 1.1)],
    'entity.lesothosaurus.chirp': ['lesothosaurus/chirp1', 'lesothosaurus/chirp2'],
})
NEW_EVENTS.update({
    'entity.lesothosaurus.ambient': 16, 'entity.lesothosaurus.call': 32, 'entity.lesothosaurus.alarm': 48,
    'entity.lesothosaurus.attack': 12, 'entity.lesothosaurus.hurt': 16, 'entity.lesothosaurus.death': 16,
    'entity.lesothosaurus.chirp': 12,
})
