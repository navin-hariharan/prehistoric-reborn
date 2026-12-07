# Kentrosaurus (no recordings of its own): a stegosaur half the size of its cousin the Stegosaurus - made from the
# Stegosaurus' recordings (living 1-2, hurt 1-2, death 1-2), played HIGHER and quicker (1.25-1.4: a smaller animal),
# rougher (a little grit: a fast tremolo) - with the Chasmosaurus' living 4 for a second honk, and its own:
#  alarm  - the alarm honk of the easily startled: Stegosaurus living 2 high and short, doubled
#  lash   - its fast tail landing: the stomp recordings high and short with a sharp crack (a high-passed echo) - the
#           spikes' hit
#  rattle - the warning rattle: a stomp very high with a fast tremolo and short echoes - the spikes swished and clacking
#  calf   - a calf's bleat: Stegosaurus living 1 / 2 very high (1.9)
#  step   - the shared stomps higher than the Stegosaurus' (1.2)
HEAVY_STEPS['kentrosaurus'] = 1.2
_KS = 'stegosaurus'
VOICE.update({
    ('kentrosaurus', 'ambient1'): (dino(_KS, 'living_1'), 1.3, 'tremolo=f=22:d=0.12'),
    ('kentrosaurus', 'ambient2'): (dino(_KS, 'living_2'), 1.32, 'tremolo=f=22:d=0.12'),
    ('kentrosaurus', 'ambient3'): (dino(_KS, 'living_1'), 1.42, 'lowpass=f=3200'),
    ('kentrosaurus', 'ambient4'): (dino('chasmosaurus', 'living_4'), 1.2, 'lowpass=f=3200'),
    ('kentrosaurus', 'bellow1'): (dino(_KS, 'living_2'), 1.18, 'aecho=0.8:0.5:60:0.25'),
    ('kentrosaurus', 'bellow2'): (dino(_KS, 'living_1'), 1.16, 'aecho=0.8:0.5:70:0.25'),
    ('kentrosaurus', 'alarm1'): (dino(_KS, 'living_2'), 1.45, 'atrim=0:0.7,aecho=0.6:0.5:35:0.45'),
    ('kentrosaurus', 'alarm2'): (dino(_KS, 'hurt_1'), 1.5, 'atrim=0:0.6,aecho=0.6:0.5:35:0.45'),
    ('kentrosaurus', 'attack1'): (dino(_KS, 'hurt_2'), 1.35, 'atrim=0:0.8'),
    ('kentrosaurus', 'attack2'): (dino(_KS, 'hurt_1'), 1.4, 'atrim=0:0.7'),
    ('kentrosaurus', 'hurt1'): (dino(_KS, 'hurt_1'), 1.3, ''),
    ('kentrosaurus', 'hurt2'): (dino(_KS, 'hurt_2'), 1.32, ''),
    ('kentrosaurus', 'death1'): (dino(_KS, 'death_1'), 1.25, ''),
    ('kentrosaurus', 'death2'): (dino(_KS, 'death_2'), 1.28, ''),
    ('kentrosaurus', 'calf1'): (dino(_KS, 'living_1'), 1.9, 'highpass=f=260'),
    ('kentrosaurus', 'calf2'): (dino(_KS, 'living_2'), 1.95, 'highpass=f=260'),
    ('kentrosaurus', 'lash1'): (lib('footsteps/stomp_2.ogg'), 1.9, 'atrim=0:0.22,aecho=0.7:0.5:18:0.5,highpass=f=180'),
    ('kentrosaurus', 'lash2'): (lib('footsteps/stomp_3.ogg'), 2.05, 'atrim=0:0.2,aecho=0.7:0.5:16:0.5,highpass=f=180'),
    ('kentrosaurus', 'rattle1'): (lib('footsteps/stomp_1.ogg'), 2.8, 'tremolo=f=28:d=0.8,aecho=0.6:0.4:40|80:0.4|0.25,highpass=f=600'),
    ('kentrosaurus', 'rattle2'): (lib('footsteps/stomp_4.ogg'), 3.0, 'tremolo=f=30:d=0.8,aecho=0.6:0.4:40|80:0.4|0.25,highpass=f=600'),
})
EVENTS.update({
    'entity.kentrosaurus.ambient': [f'kentrosaurus/ambient{i}' for i in range(1, 5)],
    'entity.kentrosaurus.bellow': ['kentrosaurus/bellow1', 'kentrosaurus/bellow2'],
    'entity.kentrosaurus.alarm': ['kentrosaurus/alarm1', 'kentrosaurus/alarm2'],
    'entity.kentrosaurus.attack': ['kentrosaurus/attack1', 'kentrosaurus/attack2'],
    'entity.kentrosaurus.hurt': ['kentrosaurus/hurt1', 'kentrosaurus/hurt2'],
    'entity.kentrosaurus.death': ['kentrosaurus/death1', 'kentrosaurus/death2'],
    'entity.kentrosaurus.calf': ['kentrosaurus/calf1', 'kentrosaurus/calf2'],
    'entity.kentrosaurus.lash': ['kentrosaurus/lash1', 'kentrosaurus/lash2'],
    'entity.kentrosaurus.rattle': ['kentrosaurus/rattle1', 'kentrosaurus/rattle2'],
})
NEW_EVENTS.update({
    'entity.kentrosaurus.ambient': 24, 'entity.kentrosaurus.bellow': 56, 'entity.kentrosaurus.alarm': 40,
    'entity.kentrosaurus.attack': 20, 'entity.kentrosaurus.hurt': 24, 'entity.kentrosaurus.death': 40,
    'entity.kentrosaurus.calf': 16, 'entity.kentrosaurus.lash': 32, 'entity.kentrosaurus.rattle': 32,
    'entity.kentrosaurus.step': 20,
})
