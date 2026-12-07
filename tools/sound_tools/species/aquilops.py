# Aquilops (no recordings of its own): a raven-sized early ceratopsian - made from its cousin the Protoceratops'
# recordings (living 1-4, threat, hurt, death) and the Microceratus' (another tiny ceratopsian: living, threat, mate
# call), played HIGH (1.5-1.9: a far smaller animal) and bright, with its own:
#  alarm  - the warning squawk (it watches its owner's back): Protoceratops threat 1 / Microceratus threat very high,
#           short and doubled - a sharp, bird-like squawk
#  call   - its contact call: Microceratus mate call / Protoceratops living 2 high, a quick trill (tremolo)
#  chick  - a hatchling's peep: Protoceratops living 1 / 3 very high (2.3)
#  dig    - digging into its burrow: the stomp recordings very high, high-passed and cut short - a scrabbling scuff
#  (its footsteps: the step sound of whatever it walks on, very quiet - as the Protoceratops')
_AP = 'protoceratops'
_AM = 'microceratus'
VOICE.update({
    ('aquilops', 'ambient1'): (dino(_AP, 'living_1'), 1.6, 'highpass=f=200'),
    ('aquilops', 'ambient2'): (dino(_AP, 'living_3'), 1.65, 'highpass=f=200'),
    ('aquilops', 'ambient3'): (dino(_AM, 'living_2'), 1.15, 'highpass=f=200'),
    ('aquilops', 'ambient4'): (dino(_AM, 'living_4'), 1.12, 'highpass=f=200'),
    ('aquilops', 'call1'): (dino(_AM, 'mate_call'), 1.1, 'tremolo=f=14:d=0.35'),
    ('aquilops', 'call2'): (dino(_AP, 'living_2'), 1.7, 'tremolo=f=14:d=0.35,highpass=f=220'),
    ('aquilops', 'alarm1'): (dino(_AP, 'threat_1'), 1.85, 'highpass=f=400,atrim=0:0.45,aecho=0.6:0.4:30:0.4'),
    ('aquilops', 'alarm2'): (dino(_AM, 'threat'), 1.25, 'highpass=f=400,atrim=0:0.45,aecho=0.6:0.4:30:0.4'),
    ('aquilops', 'threat1'): (dino(_AP, 'threat_2'), 1.6, 'highpass=f=250'),
    ('aquilops', 'threat2'): (dino(_AM, 'threat'), 1.08, ''),
    ('aquilops', 'attack1'): (dino(_AP, 'threat_2'), 1.8, 'atrim=0:0.35'),
    ('aquilops', 'attack2'): (dino(_AP, 'hurt_1'), 1.75, 'atrim=0:0.3'),
    ('aquilops', 'hurt1'): (dino(_AP, 'hurt_1'), 1.6, ''),
    ('aquilops', 'hurt2'): (dino(_AM, 'hurt_2'), 1.12, ''),
    ('aquilops', 'death1'): (dino(_AP, 'death_1'), 1.55, ''),
    ('aquilops', 'death2'): (dino(_AM, 'death_1'), 1.1, ''),
    ('aquilops', 'chick1'): (dino(_AP, 'living_1'), 2.3, 'highpass=f=400'),
    ('aquilops', 'chick2'): (dino(_AP, 'living_3'), 2.35, 'highpass=f=400'),
    ('aquilops', 'dig1'): (lib('footsteps/stomp_1.ogg'), 3.2, 'highpass=f=1200,atrim=0:0.18'),
    ('aquilops', 'dig2'): (lib('footsteps/stomp_4.ogg'), 3.5, 'highpass=f=1300,atrim=0:0.16'),
})
EVENTS.update({
    'entity.aquilops.ambient': [f'aquilops/ambient{i}' for i in range(1, 5)],
    'entity.aquilops.call': ['aquilops/call1', 'aquilops/call2'],
    'entity.aquilops.alarm': ['aquilops/alarm1', 'aquilops/alarm2'],
    'entity.aquilops.threat': ['aquilops/threat1', 'aquilops/threat2'],
    'entity.aquilops.attack': ['aquilops/attack1', 'aquilops/attack2'],
    'entity.aquilops.hurt': ['aquilops/hurt1', 'aquilops/hurt2'],
    'entity.aquilops.death': ['aquilops/death1', 'aquilops/death2'],
    'entity.aquilops.chick': ['aquilops/chick1', 'aquilops/chick2'],
    'entity.aquilops.dig': ['aquilops/dig1', 'aquilops/dig2', ('aquilops/dig1', 1.1)],
})
NEW_EVENTS.update({
    'entity.aquilops.ambient': 12, 'entity.aquilops.call': 20, 'entity.aquilops.alarm': 24, 'entity.aquilops.threat': 12,
    'entity.aquilops.attack': 10, 'entity.aquilops.hurt': 12, 'entity.aquilops.death': 16, 'entity.aquilops.chick': 8,
    'entity.aquilops.dig': 8,
})
