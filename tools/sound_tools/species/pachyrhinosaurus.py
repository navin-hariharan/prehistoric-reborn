# Pachyrhinosaurus (no recordings of its own): a centrosaurine bigger than its cousin the Styracosaurus - made from the
# Styracosaurus' recordings (living, roar, threat, hurt, death, calling) and the Sinoceratops' (a fellow centrosaurine:
# living, calling, threat), played LOWER (0.82-0.92: a bigger animal) and rounder, with its own:
#  bellow - the herd's lowing call (Walking with Dinosaurs' herds call across the plains): Styracosaurus calling and
#           Sinoceratops calling down, with a long echo across the open tundra
#  threat - the warning grunt: Styracosaurus threat 1 / 2 low and rough (a fast tremolo)
#  shove  - the boss ram: the heavy stomp recordings high and short, cracked by a bony knock (echo) - bone on bone
#  scrape - scraping the snow off the grass: a stomp played very high, high-passed and trimmed (a crunching scuff)
#  calf   - a calf's bleat: Sinoceratops living 2 / 4 high (1.55)
#  step   - the shared stomps a little lower than the Styracosaurus' (1.0)
HEAVY_STEPS['pachyrhinosaurus'] = 1.0
_PS = 'styracosaurus'
_PN = 'sinoceratops'
VOICE.update({
    ('pachyrhinosaurus', 'ambient1'): (dino(_PS, 'living_1'), 0.86, 'lowpass=f=2400'),
    ('pachyrhinosaurus', 'ambient2'): (dino(_PS, 'living_3'), 0.88, 'lowpass=f=2400'),
    ('pachyrhinosaurus', 'ambient3'): (dino(_PN, 'living_1'), 0.86, 'lowpass=f=2400'),
    ('pachyrhinosaurus', 'ambient4'): (dino(_PN, 'living_3'), 0.84, 'lowpass=f=2400'),
    ('pachyrhinosaurus', 'bellow1'): (dino(_PS, 'calling'), 0.84, 'aecho=0.8:0.6:180:0.3'),
    ('pachyrhinosaurus', 'bellow2'): (dino(_PN, 'calling'), 0.86, 'aecho=0.8:0.6:200:0.3'),
    ('pachyrhinosaurus', 'threat1'): (dino(_PS, 'threat_1'), 0.86, 'tremolo=f=12:d=0.25'),
    ('pachyrhinosaurus', 'threat2'): (dino(_PS, 'threat_2'), 0.84, 'tremolo=f=11:d=0.25'),
    ('pachyrhinosaurus', 'attack1'): (dino(_PS, 'roar_1'), 0.9, 'atrim=0:1.0'),
    ('pachyrhinosaurus', 'attack2'): (dino(_PN, 'threat'), 0.92, 'atrim=0:1.0'),
    ('pachyrhinosaurus', 'hurt1'): (dino(_PS, 'hurt_1'), 0.88, ''),
    ('pachyrhinosaurus', 'hurt2'): (dino(_PN, 'hurt_2'), 0.86, ''),
    ('pachyrhinosaurus', 'death1'): (dino(_PS, 'death_1'), 0.86, ''),
    ('pachyrhinosaurus', 'death2'): (dino(_PN, 'death'), 0.88, ''),
    ('pachyrhinosaurus', 'calf1'): (dino(_PN, 'living_2'), 1.55, 'highpass=f=240'),
    ('pachyrhinosaurus', 'calf2'): (dino(_PN, 'living_4'), 1.6, 'highpass=f=240'),
    ('pachyrhinosaurus', 'shove1'): (lib('footsteps/stomp_2.ogg'), 1.5, 'atrim=0:0.3,aecho=0.8:0.5:35:0.4'),
    ('pachyrhinosaurus', 'shove2'): (lib('footsteps/stomp_4.ogg'), 1.65, 'atrim=0:0.28,aecho=0.8:0.5:30:0.4'),
    ('pachyrhinosaurus', 'scrape1'): (lib('footsteps/stomp_1.ogg'), 2.6, 'highpass=f=900,atrim=0:0.25'),
    ('pachyrhinosaurus', 'scrape2'): (lib('footsteps/stomp_3.ogg'), 2.9, 'highpass=f=1000,atrim=0:0.22'),
})
EVENTS.update({
    'entity.pachyrhinosaurus.ambient': [f'pachyrhinosaurus/ambient{i}' for i in range(1, 5)],
    'entity.pachyrhinosaurus.bellow': ['pachyrhinosaurus/bellow1', 'pachyrhinosaurus/bellow2'],
    'entity.pachyrhinosaurus.threat': ['pachyrhinosaurus/threat1', 'pachyrhinosaurus/threat2'],
    'entity.pachyrhinosaurus.attack': ['pachyrhinosaurus/attack1', 'pachyrhinosaurus/attack2'],
    'entity.pachyrhinosaurus.hurt': ['pachyrhinosaurus/hurt1', 'pachyrhinosaurus/hurt2'],
    'entity.pachyrhinosaurus.death': ['pachyrhinosaurus/death1', 'pachyrhinosaurus/death2'],
    'entity.pachyrhinosaurus.calf': ['pachyrhinosaurus/calf1', 'pachyrhinosaurus/calf2'],
    'entity.pachyrhinosaurus.shove': ['pachyrhinosaurus/shove1', 'pachyrhinosaurus/shove2'],
    'entity.pachyrhinosaurus.scrape': ['pachyrhinosaurus/scrape1', 'pachyrhinosaurus/scrape2'],
})
NEW_EVENTS.update({
    'entity.pachyrhinosaurus.ambient': 32, 'entity.pachyrhinosaurus.bellow': 96, 'entity.pachyrhinosaurus.threat': 32,
    'entity.pachyrhinosaurus.attack': 24, 'entity.pachyrhinosaurus.hurt': 32, 'entity.pachyrhinosaurus.death': 48,
    'entity.pachyrhinosaurus.calf': 16, 'entity.pachyrhinosaurus.shove': 32, 'entity.pachyrhinosaurus.scrape': 12,
    'entity.pachyrhinosaurus.step': 24,
})
