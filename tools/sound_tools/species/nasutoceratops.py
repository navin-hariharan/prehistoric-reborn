# Nasutoceratops (no recordings of its own): a centrosaurine a little smaller than a Styracosaurus with a huge nose -
# made from the Sinoceratops' recordings (a fellow centrosaurine: living, calling, threat, hurt, death) and the
# Triceratops' (living, hurt), played a little HIGHER than a Triceratops (1.0-1.12) and NASAL (a band-pass round the
# nose's resonance, a hollow chorus), with its own:
#  bellow - the territorial bellow: Sinoceratops calling, nasal, with a short echo
#  snort  - the alarm snort of the keen nose: Triceratops hurt cut short, high-passed and doubled (a sharp, wet blast)
#  calf   - a calf's bleat: Sinoceratops living 1 / 4 high (1.7)
#  step   - the shared stomps a little higher than the Styracosaurus' (1.1)
HEAVY_STEPS['nasutoceratops'] = 1.1
_NS = 'sinoceratops'
_NT = 'triceratops'
VOICE.update({
    ('nasutoceratops', 'ambient1'): (dino(_NS, 'living_1'), 1.04, 'bandpass=f=900:width_type=o:w=2.2'),
    ('nasutoceratops', 'ambient2'): (dino(_NS, 'living_3'), 1.06, 'bandpass=f=900:width_type=o:w=2.2'),
    ('nasutoceratops', 'ambient3'): (dino(_NT, 'living_2'), 1.1, 'bandpass=f=1000:width_type=o:w=2.2'),
    ('nasutoceratops', 'ambient4'): (dino(_NS, 'living_2'), 1.02, 'chorus=0.6:0.8:40:0.4:0.25:2,bandpass=f=900:width_type=o:w=2.5'),
    ('nasutoceratops', 'bellow1'): (dino(_NS, 'calling'), 1.0, 'chorus=0.6:0.8:45:0.4:0.25:2,aecho=0.8:0.5:70:0.25'),
    ('nasutoceratops', 'bellow2'): (dino(_NS, 'mate_call'), 0.98, 'chorus=0.6:0.8:45:0.4:0.25:2,aecho=0.8:0.5:80:0.25'),
    ('nasutoceratops', 'snort1'): (dino(_NT, 'hurt_1'), 1.12, 'highpass=f=500,atrim=0:0.5,aecho=0.6:0.5:25:0.5'),
    ('nasutoceratops', 'snort2'): (dino(_NS, 'threat'), 1.15, 'highpass=f=500,atrim=0:0.55,aecho=0.6:0.5:25:0.5'),
    ('nasutoceratops', 'attack1'): (dino(_NS, 'threat'), 1.05, 'atrim=0:1.0'),
    ('nasutoceratops', 'attack2'): (dino(_NT, 'hurt_1'), 1.06, 'atrim=0:0.9'),
    ('nasutoceratops', 'hurt1'): (dino(_NS, 'hurt_1'), 1.04, ''),
    ('nasutoceratops', 'hurt2'): (dino(_NS, 'hurt_2'), 1.06, ''),
    ('nasutoceratops', 'death1'): (dino(_NS, 'death'), 1.02, ''),
    ('nasutoceratops', 'calf1'): (dino(_NS, 'living_1'), 1.7, 'highpass=f=260'),
    ('nasutoceratops', 'calf2'): (dino(_NS, 'living_4'), 1.75, 'highpass=f=260'),
})
EVENTS.update({
    'entity.nasutoceratops.ambient': [f'nasutoceratops/ambient{i}' for i in range(1, 5)],
    'entity.nasutoceratops.bellow': ['nasutoceratops/bellow1', 'nasutoceratops/bellow2'],
    'entity.nasutoceratops.snort': ['nasutoceratops/snort1', 'nasutoceratops/snort2', ('nasutoceratops/snort1', 1.1)],
    'entity.nasutoceratops.attack': ['nasutoceratops/attack1', 'nasutoceratops/attack2'],
    'entity.nasutoceratops.hurt': ['nasutoceratops/hurt1', 'nasutoceratops/hurt2'],
    'entity.nasutoceratops.death': ['nasutoceratops/death1', ('nasutoceratops/death1', 1.06)],
    'entity.nasutoceratops.calf': ['nasutoceratops/calf1', 'nasutoceratops/calf2'],
})
NEW_EVENTS.update({
    'entity.nasutoceratops.ambient': 32, 'entity.nasutoceratops.bellow': 72, 'entity.nasutoceratops.snort': 40,
    'entity.nasutoceratops.attack': 24, 'entity.nasutoceratops.hurt': 32, 'entity.nasutoceratops.death': 48,
    'entity.nasutoceratops.calf': 16, 'entity.nasutoceratops.step': 24,
})
