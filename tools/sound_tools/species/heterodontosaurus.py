# Heterodontosaurus (no recordings of its own): made from its cousin the Hypsilophodon's recordings (living x4, hurt x3)
# and the Leaellynasaura's, played HIGHER (1.15-1.3: a smaller animal, ~1.2 m against ~1.8), quicker and a little
# nasal, with its own:
#  threat - the tusk display's hiss: the Protoceratops' threat hisses pitched up (1.35-1.45), high-passed and rasped
#           (a fast tremolo) - a gape-mouthed, spitting hiss rather than a call
#  dig    - scraping out its burrow: the shared footfalls sped right up (2.4-2.7) and high-passed, with a scratching flutter
#  chirp  - the hatchlings' peeps: the Leaellynasaura's living calls far up (1.7)
_HH, _HL, _HP = 'hypsilophodon', 'leaellynasaura', 'protoceratops'
VOICE.update({
    ('heterodontosaurus', 'ambient1'): (dino(_HH, 'living_1'), 1.2, 'highpass=f=260'),
    ('heterodontosaurus', 'ambient2'): (dino(_HH, 'living_4'), 1.24, 'highpass=f=260'),
    ('heterodontosaurus', 'ambient3'): (dino(_HL, 'living_2'), 1.15, 'highpass=f=260'),
    ('heterodontosaurus', 'ambient4'): (dino(_HL, 'living_4'), 1.18, 'highpass=f=260'),
    ('heterodontosaurus', 'call1'): (dino(_HH, 'living_3'), 1.12, 'bandpass=f=1600:width_type=h:w=2400'),
    ('heterodontosaurus', 'call2'): (dino(_HL, 'living_1'), 1.1, 'bandpass=f=1600:width_type=h:w=2400'),
    ('heterodontosaurus', 'alarm1'): (dino(_HH, 'living_2'), 1.45, 'highpass=f=400'),
    ('heterodontosaurus', 'alarm2'): (dino(_HL, 'living_3'), 1.4, 'highpass=f=400'),
    ('heterodontosaurus', 'threat1'): (dino(_HP, 'threat_1'), 1.4, 'highpass=f=500,tremolo=f=22:d=0.5'),
    ('heterodontosaurus', 'threat2'): (dino(_HP, 'threat_2'), 1.45, 'highpass=f=500,tremolo=f=22:d=0.5'),
    ('heterodontosaurus', 'attack1'): (dino(_HH, 'hurt_2'), 1.35, 'atrim=0:0.35'),
    ('heterodontosaurus', 'attack2'): (dino(_HL, 'hurt_1'), 1.3, 'atrim=0:0.3'),
    ('heterodontosaurus', 'hurt1'): (dino(_HH, 'hurt_1'), 1.2, ''),
    ('heterodontosaurus', 'hurt2'): (dino(_HH, 'hurt_3'), 1.22, ''),
    ('heterodontosaurus', 'death1'): (dino(_HL, 'death_1'), 1.15, ''),
    ('heterodontosaurus', 'chirp1'): (dino(_HL, 'living_2'), 1.7, 'highpass=f=500'),
    ('heterodontosaurus', 'chirp2'): (dino(_HH, 'living_1'), 1.75, 'highpass=f=500'),
    ('heterodontosaurus', 'dig1'): (lib('footsteps/stomp_2.ogg'), 2.4, 'highpass=f=900,tremolo=f=18:d=0.7'),
    ('heterodontosaurus', 'dig2'): (lib('footsteps/stomp_4.ogg'), 2.7, 'highpass=f=900,tremolo=f=15:d=0.7'),
})
EVENTS.update({
    'entity.heterodontosaurus.ambient': [f'heterodontosaurus/ambient{i}' for i in range(1, 5)],
    'entity.heterodontosaurus.call': ['heterodontosaurus/call1', 'heterodontosaurus/call2'],
    'entity.heterodontosaurus.alarm': ['heterodontosaurus/alarm1', 'heterodontosaurus/alarm2'],
    'entity.heterodontosaurus.threat': ['heterodontosaurus/threat1', 'heterodontosaurus/threat2'],
    'entity.heterodontosaurus.attack': ['heterodontosaurus/attack1', 'heterodontosaurus/attack2'],
    'entity.heterodontosaurus.hurt': ['heterodontosaurus/hurt1', 'heterodontosaurus/hurt2'],
    'entity.heterodontosaurus.death': ['heterodontosaurus/death1', ('heterodontosaurus/death1', 1.08)],
    'entity.heterodontosaurus.chirp': ['heterodontosaurus/chirp1', 'heterodontosaurus/chirp2'],
    'entity.heterodontosaurus.dig': ['heterodontosaurus/dig1', 'heterodontosaurus/dig2'],
})
NEW_EVENTS.update({
    'entity.heterodontosaurus.ambient': 16, 'entity.heterodontosaurus.call': 32, 'entity.heterodontosaurus.alarm': 32,
    'entity.heterodontosaurus.threat': 16, 'entity.heterodontosaurus.attack': 16, 'entity.heterodontosaurus.hurt': 16,
    'entity.heterodontosaurus.death': 16, 'entity.heterodontosaurus.chirp': 12, 'entity.heterodontosaurus.dig': 10,
})
