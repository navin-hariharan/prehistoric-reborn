# Pterodactylus (no recordings of its own): a small, gentle-voiced pterosaur - made from the Dimorphodon's recordings
# played higher and softer (a smaller animal with a long, slender bill: thinner, reedier calls) and the Pteranodon's,
# far up, for its croak:
#  ambient - the Dimorphodon's living calls higher (1.2-1.3), low-passed and softened: a quiet, gull-like chatter
#  call    - the Pteranodon's call pitched up (1.5) and the Dimorphodon's calling (1.25) - its greeting, its "here!"
#  alert   - the scout's warning: the Dimorphodon's threat and calling high (1.35-1.45) with a quick stutter - a sharp,
#            repeated "kek-kek"
#  threat  - the Dimorphodon's threat a little higher (1.15), rattled
#  attack  - the Dimorphodon's living 3 onset, high (1.35): a snap of the bill
#  hurt, death - the Dimorphodon's, higher (1.2-1.25); the death with the Pteranodon's, far up
#  chick   - the flaplings: the Dimorphodon's living calls very high (1.7-1.8)
_PD = 'dimorphodon'
_PP = 'pteranodon'
VOICE.update({
    ('pterodactylus', 'ambient1'): (dino(_PD, 'living_1'), 1.25, 'lowpass=f=7000,volume=0.8'),
    ('pterodactylus', 'ambient2'): (dino(_PD, 'living_2'), 1.2, 'lowpass=f=7000,volume=0.8'),
    ('pterodactylus', 'ambient3'): (dino(_PD, 'living_3'), 1.3, 'lowpass=f=7000,volume=0.8'),
    ('pterodactylus', 'call1'): (dino(_PP, 'call_1'), 1.5, 'highpass=f=250'),
    ('pterodactylus', 'call2'): (dino(_PD, 'calling'), 1.25, ''),
    ('pterodactylus', 'alert1'): (dino(_PD, 'threat'), 1.4, 'tremolo=f=9:d=0.6,highpass=f=400'),
    ('pterodactylus', 'alert2'): (dino(_PD, 'calling'), 1.45, 'tremolo=f=8:d=0.6,highpass=f=400'),
    ('pterodactylus', 'threat1'): (dino(_PD, 'threat'), 1.15, 'tremolo=f=14:d=0.35'),
    ('pterodactylus', 'attack1'): (dino(_PD, 'living_3'), 1.35, 'atrim=0:0.35'),
    ('pterodactylus', 'attack2'): (dino(_PD, 'living_1'), 1.4, 'atrim=0:0.3'),
    ('pterodactylus', 'hurt1'): (dino(_PD, 'hurt'), 1.2, ''),
    ('pterodactylus', 'hurt2'): (dino(_PD, 'hurt'), 1.3, ''),
    ('pterodactylus', 'death1'): (dino(_PD, 'death'), 1.22, ''),
    ('pterodactylus', 'death2'): (dino(_PP, 'death_1'), 1.55, 'highpass=f=300'),
    ('pterodactylus', 'chick1'): (dino(_PD, 'living_1'), 1.75, 'highpass=f=300'),
    ('pterodactylus', 'chick2'): (dino(_PD, 'living_2'), 1.8, 'highpass=f=300'),
})
EVENTS.update({
    'entity.pterodactylus.ambient': [f'pterodactylus/ambient{i}' for i in range(1, 4)],
    'entity.pterodactylus.call': ['pterodactylus/call1', 'pterodactylus/call2'],
    'entity.pterodactylus.alert': ['pterodactylus/alert1', 'pterodactylus/alert2'],
    'entity.pterodactylus.threat': ['pterodactylus/threat1', ('pterodactylus/threat1', 1.08)],
    'entity.pterodactylus.attack': ['pterodactylus/attack1', 'pterodactylus/attack2'],
    'entity.pterodactylus.hurt': ['pterodactylus/hurt1', 'pterodactylus/hurt2'],
    'entity.pterodactylus.death': ['pterodactylus/death1', 'pterodactylus/death2'],
    'entity.pterodactylus.chick': ['pterodactylus/chick1', 'pterodactylus/chick2'],
})
NEW_EVENTS.update({
    'entity.pterodactylus.ambient': 16, 'entity.pterodactylus.call': 32, 'entity.pterodactylus.alert': 32,
    'entity.pterodactylus.threat': 20, 'entity.pterodactylus.attack': 12, 'entity.pterodactylus.hurt': 16,
    'entity.pterodactylus.death': 24, 'entity.pterodactylus.chick': 12,
})
