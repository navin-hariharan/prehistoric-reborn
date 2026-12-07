# Shunosaurus (no recordings of its own): a SMALL early sauropod (~10 m) - made from its cousin the Camarasaurus'
# recordings (living x7, hurt, death; the original Jurassic Park novel's trumpeting sauropod) and the Brachiosaurus' for
# the trumpet, played HIGHER (1.3-1.4) and brighter (a high-pass), with its own:
#  club    - the thwack of the tail club: the library's heavy footfall recordings played a little high (1.4-1.6), cut to the
#            impact, with a short crack of echo - a bony thump
#  contact - the soft contact call on the march: Camarasaurus living 3 / 5 high and low-passed (a hum)
#  threat  - the warning honk: Camarasaurus living 6 / 7 high with a tremolo
#  step    - the shared stomps much higher than its cousin's (1.0)
HEAVY_STEPS['shunosaurus'] = 1.0
_SC = 'camarasaurus'
_SB = 'brachiosaurus'
VOICE.update({
    **{('shunosaurus', f'ambient{i}'): (dino(_SC, f'living_{n}'), 1.34, 'highpass=f=110') for i, n in enumerate((1, 2, 4), 1)},
    ('shunosaurus', 'ambient4'): (dino(_SB, 'living_3'), 1.4, 'highpass=f=110'),
    ('shunosaurus', 'call1'): (dino(_SC, 'living_4'), 1.3, ''),
    ('shunosaurus', 'call2'): (dino(_SB, 'living_1'), 1.36, ''),
    ('shunosaurus', 'contact1'): (dino(_SC, 'living_3'), 1.25, 'lowpass=f=1200'),
    ('shunosaurus', 'contact2'): (dino(_SC, 'living_5'), 1.28, 'lowpass=f=1200'),
    ('shunosaurus', 'threat1'): (dino(_SC, 'living_6'), 1.36, 'tremolo=f=8:d=0.3'),
    ('shunosaurus', 'threat2'): (dino(_SC, 'living_7'), 1.38, 'tremolo=f=7:d=0.3'),
    ('shunosaurus', 'attack1'): (dino(_SC, 'hurt'), 1.3, 'atrim=0:0.9'),
    ('shunosaurus', 'attack2'): (dino(_SB, 'hurt_2'), 1.4, 'atrim=0:0.9'),
    ('shunosaurus', 'calf1'): (dino(_SC, 'living_2'), 2.1, 'highpass=f=320'),
    ('shunosaurus', 'calf2'): (dino(_SC, 'living_5'), 2.15, 'highpass=f=320'),
    ('shunosaurus', 'hurt1'): (dino(_SC, 'hurt'), 1.34, ''),
    ('shunosaurus', 'hurt2'): (dino(_SB, 'hurt_1'), 1.4, ''),
    ('shunosaurus', 'death1'): (dino(_SC, 'death'), 1.32, ''),
    ('shunosaurus', 'sneeze1'): (dino(_SC, 'hurt'), 1.8, 'highpass=f=450,atrim=0:0.35'),
    ('shunosaurus', 'club1'): (lib('footsteps/stomp_1.ogg'), 1.45, 'atrim=0:0.35,aecho=0.8:0.4:60:0.3'),
    ('shunosaurus', 'club2'): (lib('footsteps/stomp_3.ogg'), 1.6, 'atrim=0:0.3,aecho=0.8:0.4:50:0.3'),
})
EVENTS.update({
    'entity.shunosaurus.ambient': [f'shunosaurus/ambient{i}' for i in range(1, 5)],
    'entity.shunosaurus.call': ['shunosaurus/call1', 'shunosaurus/call2'],
    'entity.shunosaurus.contact': ['shunosaurus/contact1', 'shunosaurus/contact2'],
    'entity.shunosaurus.threat': ['shunosaurus/threat1', 'shunosaurus/threat2'],
    'entity.shunosaurus.attack': ['shunosaurus/attack1', 'shunosaurus/attack2'],
    'entity.shunosaurus.calf': ['shunosaurus/calf1', 'shunosaurus/calf2'],
    'entity.shunosaurus.hurt': ['shunosaurus/hurt1', 'shunosaurus/hurt2'],
    'entity.shunosaurus.death': ['shunosaurus/death1', ('shunosaurus/death1', 0.94)],
    'entity.shunosaurus.sneeze': ['shunosaurus/sneeze1'],
    'entity.shunosaurus.club': ['shunosaurus/club1', 'shunosaurus/club2'],
})
NEW_EVENTS.update({
    'entity.shunosaurus.ambient': 32, 'entity.shunosaurus.call': 72, 'entity.shunosaurus.contact': 40,
    'entity.shunosaurus.threat': 40, 'entity.shunosaurus.attack': 24, 'entity.shunosaurus.calf': 16,
    'entity.shunosaurus.hurt': 32, 'entity.shunosaurus.death': 48, 'entity.shunosaurus.sneeze': 16,
    'entity.shunosaurus.step': 24, 'entity.shunosaurus.club': 40,
})
