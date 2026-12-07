"""Rebuild the dinosaur sounds that were missing, borrowed, cut or damaged, from the recordings in tools/sound_library/.

Usage:  python3 tools/sound_tools/library_sounds.py          (needs ffmpeg with libvorbis, and numpy)
        python3 tools/sound_tools/library_sounds.py baryonyx (only that animal's files; sounds.json as usual)
        python3 tools/sound_tools/library_sounds.py spinosaurus   (only that animal's files and sound events)
        python3 tools/sound_tools/library_sounds.py mosasaurus
        python3 tools/sound_tools/library_sounds.py dunkleosteus
        python3 tools/sound_tools/library_sounds.py livyatan

What it does (sounds that were already good are left untouched, apart from the level fix below):
- Footsteps: every dinosaur with its own footsteps gets new ones made from the four stomp recordings
  (tools/sound_library/footsteps/). Big animals use them whole, at their own pitch; the Dilophosaurus, Indoraptor and
  Mutadon get lighter, shorter versions for walking and running. The old steps were crushed (flattened by limiting)
  or borrowed from another animal.
- Voices: sounds that were missing, borrowed from another call, cut off, or crushed are replaced by complete
  recordings from the library (see PLAN). Nothing is cut out of the middle of a recording: each one is used whole,
  only trimmed of silence at the ends and given short fades.
- Level fix: kept sounds whose waveform went over full scale (they clip in game) are scaled down to -1.5 dBFS.
- sounds.json is updated to match (events that don't exist yet are created, see NEW_EVENTS).

Only some animals:  python3 tools/sound_tools/library_sounds.py giganotosaurus [another ...]
(rebuilds just their files and leaves every other sound alone).
"""
import json
import os
import subprocess

import numpy as np

import sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ogg_settings  # noqa: E402

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
LIB = os.path.join(ROOT, 'tools', 'sound_library')
ASSETS = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn')
SOUNDS = os.path.join(ASSETS, 'sounds')
SR = 44100
NS = 'prehistoricreborn:'


def lib(path):
    return os.path.join(LIB, path)


def dino(species, name):
    return lib(f'dinosaurs/{species}/{species}_{name}.ogg')


STOMPS = [lib(f'footsteps/stomp_{i}.ogg') for i in range(1, 5)]


# ---------------------------------------------------------------------------------------------------------- audio

def decode(path, pitch=1.0, filters=''):
    """Mono float32 at 44.1 kHz. pitch > 1 raises pitch and shortens (tape-style), like Minecraft's own pitch."""
    chain = []
    if pitch != 1.0:
        # bring the file to SR first: asetrate works on the stream's own rate, so a 22.05 / 48 kHz source pitched
        # without this would play at p * (rate / SR) instead of p
        chain.append(f'aresample={SR},asetrate={int(SR * pitch)},aresample={SR}')
    if filters:
        chain.append(filters)
    cmd = ['ffmpeg', '-v', 'error', '-i', path, '-ac', '1', '-ar', str(SR)]
    if chain:
        cmd += ['-af', ','.join(chain)]
    raw = subprocess.run(cmd + ['-f', 'f32le', '-'], capture_output=True, check=True).stdout
    return np.frombuffer(raw, dtype=np.float32).astype(np.float64)


def trim(x, floor_db=-45.0, pre=0.01, post=0.05):
    """Drop silence at both ends (relative to the peak), keeping a little air."""
    a = np.abs(x)
    th = a.max() * 10 ** (floor_db / 20)
    idx = np.where(a > th)[0]
    if len(idx) == 0:
        return x
    s = max(0, idx[0] - int(pre * SR))
    e = min(len(x), idx[-1] + int(post * SR))
    return x[s:e]


def fade(x, fin=0.005, fout=0.06):
    x = x.copy()
    n = min(len(x), int(fin * SR))
    if n:
        x[:n] *= np.linspace(0, 1, n)
    n = min(len(x), int(fout * SR))
    if n:
        x[-n:] *= np.linspace(1, 0, n) ** 1.5
    return x


def shape(x, length, release):
    """A footstep: keep `length` seconds after the onset, the last `release` of it fading out smoothly."""
    x = x[:int(length * SR)]
    n = min(len(x), int(release * SR))
    x = x.copy()
    x[-n:] *= np.linspace(1, 0, n) ** 2
    return x


def level(x, peak_db=-1.5):
    m = np.abs(x).max()
    return x if m == 0 else x * (10 ** (peak_db / 20) / m)


def encode(x, out):
    """The mod's encoding (tools/sound_tools/ogg_settings.py): mono Vorbis q3 at 22.05 kHz, or 32 kHz for a sound with
    real content above 10 kHz; no tags; never clipping."""
    ogg_settings.encode(np.clip(x, -1, 1), SR, out)


def voice(src, out, pitch=1.0, filters='', peak=-1.5, fout=0.08):
    encode(level(fade(trim(decode(src, pitch, filters)), fout=fout), peak), out)


# ---------------------------------------------------------------------------------------------------------- plan

HEAVY_STEPS = {            # species: pitch of the stomp recordings (lower = bigger animal)
    'indominus_rex': 0.97,
    'tyrannosaurus_rex': 0.92,
    'vastatosaurus_rex': 0.80,
    'distortus_rex': 0.86,
    'scorpios_rex': 1.10,
    'baryonyx': 1.04,
    'giganotosaurus': 0.84,
    'spinosaurus': 0.90,
    'carnotaurus': 1.04,
    'allosaurus': 0.98,
    'ceratosaurus': 1.06,
    'triceratops': 0.95,
    'stegosaurus': 0.9,
    'styracosaurus': 1.02,     # two thirds of a Triceratops: a little lighter, quicker footfalls
    'sinoceratops': 0.98,      # between the Styracosaurus and the Triceratops
    'ankylosaurus': 0.94,
    'parasaurolophus': 1.02,
    'corythosaurus': 1.04,
    'edmontosaurus': 0.96,     # one of the biggest duck-bills: heavier, deeper footfalls
    'lambeosaurus': 1.0,       # the biggest of the crested duck-bills
    'therizinosaurus': 0.96,
    'brachiosaurus': 0.72,
    'diplodocus': 0.76,
    'ankylodocus': 0.7,        # a Diplodocus in osteoderm armour: heavier, deeper footfalls (its rear-up thud too)
    'mamenchisaurus': 0.74,
    'apatosaurus': 0.7,        # the heaviest for its length: deep, ground-shaking footfalls
    'camarasaurus': 0.74,      # shorter and boxier than the Apatosaurus, nearly as heavy
    'nigersaurus': 0.9,        # a small, light-boned sauropod (~4 t): lighter footfalls than the giants
    'dreadnoughtus': 0.62,     # the heaviest animal in the mod: the deepest, ground-shaking footfalls
    'suchomimus': 1.0,         # between the Baryonyx and the Spinosaurus
    'pachycephalosaurus': 1.22,   # a heavy-set biped of ~450 kg: lighter than the big ones, heavier than the runners     # the heaviest footfalls in the mod (also its landing thud, played lower still)
}
LIGHT_STEPS = {            # species: pitch for walking (running is a little higher, shorter and snappier)
    'dilophosaurus': 1.75,
    'indoraptor': 1.55,
    'mutadon': 1.90,
    'velociraptor': 1.70,
    'gallimimus': 1.40,
    'herrerasaurus': 1.48,     # a light, quick runner between the raptor and the big theropods
    'smilodon': 1.62,          # soft padded paws: light, muffled footfalls (and played very quietly)
    'dimetrodon': 1.3,         # a low, sprawling 250 kg synapsid: quick, padding steps, heavier than a raptor's
    'spinoraptor': 1.36,       # the raptor's quick feet under 800 kg: heavier than the Velociraptor's and the Indoraptor's
}

# (species folder, file name): (source, pitch, extra ffmpeg filters)
VOICE = {
    # Indominus rex: keeps Prehistoric Reborn's own voice; only its attack uses the library's Indominus recordings
    ('indominus_rex', 'attack1'): (dino('indominus', 'roar'), 1.25, ''),
    ('indominus_rex', 'attack2'): (dino('indominus', 'hurt_1'), 0.85, ''),
    # T. rex: crushed roars, growls and bites -> complete T. rex recordings
    ('tyrannosaurus_rex', 'roar1'): (dino('tyrannosaurus', 'roar_1'), 1.0, ''),
    ('tyrannosaurus_rex', 'roar4'): (dino('tyrannosaurus', 'roar_3'), 1.0, ''),
    ('tyrannosaurus_rex', 'growl1'): (dino('tyrannosaurus', 'living_1'), 1.0, ''),
    ('tyrannosaurus_rex', 'growl2'): (dino('tyrannosaurus', 'living_2'), 1.0, ''),
    ('tyrannosaurus_rex', 'growl3'): (dino('tyrannosaurus', 'living_3'), 1.0, ''),
    ('tyrannosaurus_rex', 'attack1'): (dino('tyrannosaurus', 'living_6'), 1.0, ''),
    ('tyrannosaurus_rex', 'attack3'): (dino('tyrannosaurus', 'living_5'), 1.0, ''),
    # Vastatosaurus rex: crushed reworks -> the T. rex recordings, deeper
    ('vastatosaurus_rex', 'growl1'): (dino('tyrannosaurus', 'living_4'), 0.82, ''),
    ('vastatosaurus_rex', 'growl2'): (dino('tyrannosaurus', 'roar_2'), 0.82, ''),
    ('vastatosaurus_rex', 'rumble1'): (dino('tyrannosaurus', 'breath_1'), 0.72, ''),
    ('vastatosaurus_rex', 'snarl1'): (dino('tyrannosaurus', 'hurt_2'), 0.85, ''),
    ('vastatosaurus_rex', 'attack1'): (dino('tyrannosaurus', 'living_6'), 0.84, ''),
    # Velociraptor: the library's recordings, whole
    **{('velociraptor', f'ambient{i}'): (dino('velociraptor', f'living_{i}'), 1.0, '') for i in range(1, 7)},
    **{('velociraptor', f'call{i}'): (dino('velociraptor', f'bark_{i}'), 1.0, '') for i in range(1, 4)},
    **{('velociraptor', f'attack{i}'): (dino('velociraptor', f'attack_{i}'), 1.0, '') for i in range(1, 4)},
    **{('velociraptor', f'hurt{i}'): (dino('velociraptor', f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    ('velociraptor', 'death1'): (dino('velociraptor', 'death_1'), 1.0, ''),
    ('velociraptor', 'hiss1'): (dino('velociraptor', 'breath_1'), 1.0, ''),
    ('velociraptor', 'roar1'): (dino('velociraptor', 'bark_2'), 0.86, ''),          # the alarm: a deeper, longer bark
    ('velociraptor', 'roar2'): (dino('velociraptor', 'attack_3'), 0.9, ''),
    # Baryonyx: the library's recordings, whole (it has no attack recording: its threat and a hurt cry, shorter and higher)
    **{('baryonyx', f'ambient{i}'): (dino('baryonyx', f'living_{i}'), 1.0, '') for i in range(1, 7)},
    ('baryonyx', 'roar1'): (dino('baryonyx', 'roar_1'), 1.0, ''),
    ('baryonyx', 'roar2'): (dino('baryonyx', 'roar_2'), 1.0, ''),
    ('baryonyx', 'call1'): (dino('baryonyx', 'calling'), 1.0, ''),
    ('baryonyx', 'call2'): (dino('baryonyx', 'mate_call'), 1.0, ''),
    ('baryonyx', 'threat1'): (dino('baryonyx', 'threat'), 1.0, ''),
    **{('baryonyx', f'hurt{i}'): (dino('baryonyx', f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    ('baryonyx', 'death1'): (dino('baryonyx', 'death'), 1.0, ''),
    ('baryonyx', 'attack1'): (dino('baryonyx', 'hurt_2'), 1.12, 'atrim=0:0.9'),
    ('baryonyx', 'attack2'): (dino('baryonyx', 'living_4'), 1.15, 'atrim=0:1.0'),
    ('baryonyx', 'attack3'): (dino('baryonyx', 'threat'), 1.25, 'atrim=0:1.1'),
    # Giganotosaurus: the library's recordings, whole (the snap of the slashing bite: its short growls, a little higher)
    **{('giganotosaurus', f'roar{i}'): (dino('giganotosaurus', f'roar_{i}'), 1.0, '') for i in range(1, 4)},
    **{('giganotosaurus', f'ambient{i}'): (dino('giganotosaurus', f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('giganotosaurus', 'threat1'): (dino('giganotosaurus', 'threat'), 1.0, ''),
    ('giganotosaurus', 'threat2'): (dino('giganotosaurus', 'threat'), 0.9, ''),
    ('giganotosaurus', 'rumble1'): (dino('giganotosaurus', 'living_4'), 0.8, 'lowpass=f=1800'),
    ('giganotosaurus', 'rumble2'): (dino('giganotosaurus', 'living_2'), 0.8, 'lowpass=f=1800'),
    ('giganotosaurus', 'attack1'): (dino('giganotosaurus', 'living_5'), 1.05, ''),
    ('giganotosaurus', 'attack2'): (dino('giganotosaurus', 'hurt_2'), 0.92, ''),
    ('giganotosaurus', 'attack3'): (dino('giganotosaurus', 'living_5'), 0.92, ''),
    **{('giganotosaurus', f'hurt{i}'): (dino('giganotosaurus', f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    ('giganotosaurus', 'death1'): (dino('giganotosaurus', 'death'), 1.0, ''),
    ('giganotosaurus', 'chirp1'): (dino('giganotosaurus', 'living_5'), 1.7, ''),     # a hatchling's squeak
    ('giganotosaurus', 'chirp2'): (dino('giganotosaurus', 'hurt_2'), 1.8, ''),
    # Spinosaurus: the library's recordings, whole; the hatchling's chirps are its idle calls, higher
    **{('spinosaurus', f'roar{i}'): (dino('spinosaurus', f'roar_{i}'), 1.0, '') for i in range(1, 3)},
    ('spinosaurus', 'call1'): (dino('spinosaurus', 'calling'), 1.0, ''),
    **{('spinosaurus', f'ambient{i}'): (dino('spinosaurus', f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('spinosaurus', 'threat1'): (dino('spinosaurus', 'threat'), 1.0, ''),
    ('spinosaurus', 'breath1'): (dino('spinosaurus', 'breathing'), 1.0, ''),
    **{('spinosaurus', f'attack{i}'): (dino('spinosaurus', f'attack_{i}'), 1.0, '') for i in range(1, 3)},
    **{('spinosaurus', f'hurt{i}'): (dino('spinosaurus', f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    ('spinosaurus', 'death1'): (dino('spinosaurus', 'death'), 1.0, ''),
    ('spinosaurus', 'chirp1'): (dino('spinosaurus', 'living_1'), 1.7, 'highpass=f=180'),
    ('spinosaurus', 'chirp2'): (dino('spinosaurus', 'living_3'), 1.8, 'highpass=f=180'),
    # Carnotaurus: the library's recordings, whole (the attacks are the separate snarls of its fight recording, below)
    **{('carnotaurus', f'ambient{i}'): (dino('carnotaurus', f'living_{i}'), 1.0, '') for i in range(1, 6)},
    **{('carnotaurus', f'roar{i}'): (dino('carnotaurus', f'roar_{i}'), 1.0, '') for i in range(1, 4)},
    **{('carnotaurus', f'hurt{i}'): (dino('carnotaurus', f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    ('carnotaurus', 'death1'): (dino('carnotaurus', 'death_1'), 1.0, ''),
    ('carnotaurus', 'call1'): (dino('carnotaurus', 'mate_call'), 1.0, ''),            # calls its hunting partner
    ('carnotaurus', 'snarl1'): (dino('carnotaurus', 'threat'), 1.0, ''),
    ('carnotaurus', 'breath1'): (dino('carnotaurus', 'living_3'), 0.8, 'lowpass=f=1600'),   # the breathing that gives it away
    # Allosaurus: the library's recordings, whole (the attacks are separate snarls of its fight recording, below)
    **{('allosaurus', f'ambient{i}'): (dino('allosaurus', f'living_{i}'), 1.0, '') for i in range(1, 6)},
    **{('allosaurus', f'roar{i}'): (dino('allosaurus', f'roar_{i}'), 1.0, '') for i in range(1, 4)},
    **{('allosaurus', f'hurt{i}'): (dino('allosaurus', f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    ('allosaurus', 'death1'): (dino('allosaurus', 'death'), 1.0, ''),
    ('allosaurus', 'call1'): (dino('allosaurus', 'mate_call'), 1.0, ''),             # rallies the others to a big kill
    ('allosaurus', 'threat1'): (dino('allosaurus', 'threat'), 1.0, ''),              # the gape before the hatchet bite
    # Ceratosaurus: the library's recordings, whole; it has no fight recording, so its snaps are the first moments of its
    # threat calls and a roar, a little higher
    **{('ceratosaurus', f'ambient{i}'): (dino('ceratosaurus', f'living_{i}'), 1.0, '') for i in range(1, 4)},
    **{('ceratosaurus', f'roar{i}'): (dino('ceratosaurus', f'roar_{i}'), 1.0, '') for i in range(1, 5)},
    **{('ceratosaurus', f'hurt{i}'): (dino('ceratosaurus', f'hurt_{i}'), 1.0, '') for i in range(1, 3)},
    **{('ceratosaurus', f'death{i}'): (dino('ceratosaurus', f'death_{i}'), 1.0, '') for i in range(1, 3)},
    **{('ceratosaurus', f'threat{i}'): (dino('ceratosaurus', f'threat_{i}'), 1.0, '') for i in range(1, 3)},
    ('ceratosaurus', 'call1'): (dino('ceratosaurus', 'calling'), 1.0, ''),             # its call across the river
    ('ceratosaurus', 'call2'): (dino('ceratosaurus', 'mate_call'), 1.0, ''),
    ('ceratosaurus', 'breath1'): (dino('ceratosaurus', 'breathing'), 1.0, ''),         # lurking in the shallows
    ('ceratosaurus', 'attack1'): (dino('ceratosaurus', 'threat_1'), 1.12, 'atrim=0:0.8'),
    ('ceratosaurus', 'attack2'): (dino('ceratosaurus', 'threat_2'), 1.15, 'atrim=0:0.75'),
    ('ceratosaurus', 'attack3'): (dino('ceratosaurus', 'roar_4'), 1.2, 'atrim=0:0.7'),
    # Herrerasaurus: the library's recordings, whole; it has no fight recording, so its snaps are the first moments of its
    # threat call and roars, a little higher
    **{('herrerasaurus', f'ambient{i}'): (dino('herrerasaurus', f'living_{i}'), 1.0, '') for i in range(1, 6)},
    **{('herrerasaurus', f'roar{i}'): (dino('herrerasaurus', f'roar_{i}'), 1.0, '') for i in range(1, 4)},
    **{('herrerasaurus', f'hurt{i}'): (dino('herrerasaurus', f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    ('herrerasaurus', 'death1'): (dino('herrerasaurus', 'death'), 1.0, ''),
    ('herrerasaurus', 'call1'): (dino('herrerasaurus', 'calling'), 1.0, ''),           # its call through the forest at night
    ('herrerasaurus', 'threat1'): (dino('herrerasaurus', 'threat'), 1.0, ''),          # the snarl at a rival or a thief
    ('herrerasaurus', 'attack1'): (dino('herrerasaurus', 'threat'), 1.15, 'atrim=0:0.55'),
    ('herrerasaurus', 'attack2'): (dino('herrerasaurus', 'roar_1'), 1.22, 'atrim=0:0.6'),
    ('herrerasaurus', 'attack3'): (dino('herrerasaurus', 'roar_3'), 1.18, 'atrim=0:0.6'),
    # Smilodon: the library's recordings, whole; its roars are its two longest calls (one deeper); the growl, the pride
    # call and the cub's mewl are its shorter calls at other pitches; the bites are its attack snarl (whole, and its
    # first moments); the rumble at rest is its breathing
    **{('smilodon', f'ambient{i}'): (dino('smilodon', f'living_{i}'), 1.0, '') for i in (3, 4, 5, 6)},
    ('smilodon', 'roar1'): (dino('smilodon', 'living_2'), 1.0, ''),
    ('smilodon', 'roar2'): (dino('smilodon', 'living_1'), 0.92, ''),
    ('smilodon', 'growl1'): (dino('smilodon', 'living_6'), 0.86, ''),
    ('smilodon', 'growl2'): (dino('smilodon', 'living_3'), 0.84, ''),
    ('smilodon', 'call1'): (dino('smilodon', 'living_5'), 0.95, ''),
    ('smilodon', 'attack1'): (dino('smilodon', 'attack_1'), 1.0, ''),
    ('smilodon', 'attack2'): (dino('smilodon', 'attack_1'), 1.08, 'atrim=0:0.8'),
    ('smilodon', 'attack3'): (dino('smilodon', 'hurt_2'), 0.9, 'atrim=0:0.7'),
    **{('smilodon', f'hurt{i}'): (dino('smilodon', f'hurt_{i}'), 1.0, '') for i in range(1, 3)},
    ('smilodon', 'death1'): (dino('smilodon', 'death_1'), 1.0, ''),
    ('smilodon', 'breath1'): (dino('smilodon', 'breath_1'), 1.0, ''),
    ('smilodon', 'cub1'): (dino('smilodon', 'living_4'), 1.55, 'highpass=f=260'),
    ('smilodon', 'cub2'): (dino('smilodon', 'living_5'), 1.6, 'highpass=f=260'),
    # Suchomimus: the library's recordings, whole; it has no threat or fight recording, so its growls are its lower living
    # sounds a little deeper, and its snaps are the first moments of its hurt cries and its roar, quicker
    **{('suchomimus', f'ambient{i}'): (dino('suchomimus', f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('suchomimus', 'roar1'): (dino('suchomimus', 'roar'), 1.0, ''),
    ('suchomimus', 'call1'): (dino('suchomimus', 'mate_call'), 1.0, ''),             # the mate call, to its mate and eggs
    ('suchomimus', 'threat1'): (dino('suchomimus', 'living_3'), 0.9, ''),
    ('suchomimus', 'threat2'): (dino('suchomimus', 'roar'), 1.06, 'atrim=0:1.6'),
    **{('suchomimus', f'hurt{i}'): (dino('suchomimus', f'hurt_{i}'), 1.0, '') for i in range(1, 3)},
    ('suchomimus', 'death1'): (dino('suchomimus', 'death'), 1.0, ''),
    ('suchomimus', 'attack1'): (dino('suchomimus', 'hurt_1'), 1.15, 'atrim=0:0.8'),
    ('suchomimus', 'attack2'): (dino('suchomimus', 'living_4'), 1.18, 'atrim=0:0.9'),
    ('suchomimus', 'attack3'): (dino('suchomimus', 'roar'), 1.28, 'atrim=0:0.9'),
    # Compsognathus: the library's recordings, whole; the alarm is its call, shriller; the nips are short snatches of its
    # threat call and calls, higher (it has no attack recording)
    **{('compsognathus', f'ambient{i}'): (dino('compsognathus', f'living_{i}'), 1.0, '') for i in range(1, 6)},
    **{('compsognathus', f'call{i}'): (dino('compsognathus', f'call_{i}'), 1.0, '') for i in range(1, 3)},
    ('compsognathus', 'alarm1'): (dino('compsognathus', 'call_1'), 1.25, ''),
    ('compsognathus', 'alarm2'): (dino('compsognathus', 'call_2'), 1.3, ''),
    ('compsognathus', 'threat1'): (dino('compsognathus', 'threat'), 1.0, ''),
    ('compsognathus', 'attack1'): (dino('compsognathus', 'threat'), 1.2, 'atrim=0:0.55'),
    ('compsognathus', 'attack2'): (dino('compsognathus', 'call_1'), 1.3, 'atrim=0:0.4'),
    ('compsognathus', 'attack3'): (dino('compsognathus', 'living_3'), 1.25, 'atrim=0:0.45'),
    **{('compsognathus', f'hurt{i}'): (dino('compsognathus', f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    ('compsognathus', 'death1'): (dino('compsognathus', 'death'), 1.0, ''),
    **{('microraptor', f'ambient{i}'): (dino('microraptor', f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('microraptor', 'call1'): (dino('microraptor', 'living_5'), 1.0, ''),
    ('microraptor', 'call2'): (dino('microraptor', 'living_2'), 0.92, ''),
    ('microraptor', 'alarm1'): (dino('microraptor', 'living_3'), 1.3, ''),
    ('microraptor', 'alarm2'): (dino('microraptor', 'living_1'), 1.35, ''),
    ('microraptor', 'threat1'): (dino('microraptor', 'attack_1'), 0.85, ''),
    ('microraptor', 'threat2'): (dino('microraptor', 'attack_2'), 0.8, ''),
    **{('microraptor', f'attack{i}'): (dino('microraptor', f'attack_{i}'), 1.0, '') for i in range(1, 3)},
    **{('microraptor', f'hurt{i}'): (dino('microraptor', f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    ('microraptor', 'death1'): (dino('microraptor', 'death'), 1.0, ''),
    # Protoceratops: the library's ten recordings, whole; the herd's contact call and the alarm are its living sounds and its
    # threat, the beak bite is a snatch of its threat and hurt cries, a little higher; the hatchlings' peeps are its
    # living sounds pitched well up
    **{('protoceratops', f'ambient{i}'): (dino('protoceratops', f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('protoceratops', 'call1'): (dino('protoceratops', 'living_2'), 0.95, ''),
    ('protoceratops', 'call2'): (dino('protoceratops', 'living_4'), 0.92, ''),
    ('protoceratops', 'alarm1'): (dino('protoceratops', 'threat_1'), 1.15, ''),
    ('protoceratops', 'alarm2'): (dino('protoceratops', 'threat_2'), 1.2, ''),
    **{('protoceratops', f'threat{i}'): (dino('protoceratops', f'threat_{i}'), 1.0, '') for i in range(1, 3)},
    ('protoceratops', 'attack1'): (dino('protoceratops', 'threat_2'), 1.12, 'atrim=0:0.6'),
    ('protoceratops', 'attack2'): (dino('protoceratops', 'hurt_1'), 1.15, 'atrim=0:0.5'),
    **{('protoceratops', f'hurt{i}'): (dino('protoceratops', f'hurt_{i}'), 1.0, '') for i in range(1, 3)},
    **{('protoceratops', f'death{i}'): (dino('protoceratops', f'death_{i}'), 1.0, '') for i in range(1, 3)},
    ('protoceratops', 'chick1'): (dino('protoceratops', 'living_1'), 1.6, 'highpass=f=220'),
    ('protoceratops', 'chick2'): (dino('protoceratops', 'living_3'), 1.65, 'highpass=f=220'),
    **{('hypsilophodon', f'ambient{i}'): (dino('hypsilophodon', f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('hypsilophodon', 'call1'): (dino('hypsilophodon', 'living_3'), 0.9, ''),      # the honking contact / mating call
    ('hypsilophodon', 'call2'): (dino('hypsilophodon', 'living_1'), 0.86, ''),
    ('hypsilophodon', 'alarm1'): (dino('hypsilophodon', 'living_2'), 1.25, ''),    # the herd's alarm: shriller
    ('hypsilophodon', 'alarm2'): (dino('hypsilophodon', 'living_4'), 1.3, ''),
    ('hypsilophodon', 'threat1'): (dino('hypsilophodon', 'living_3'), 0.78, ''),
    ('hypsilophodon', 'attack1'): (dino('hypsilophodon', 'hurt_2'), 1.2, 'atrim=0:0.4'),
    ('hypsilophodon', 'attack2'): (dino('hypsilophodon', 'living_4'), 1.12, 'atrim=0:0.3'),
    **{('hypsilophodon', f'hurt{i}'): (dino('hypsilophodon', f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    ('hypsilophodon', 'death1'): (dino('hypsilophodon', 'hurt_1'), 0.82, ''),      # (no death recording: its cry, deeper)
    # Microceratus: the library's recordings, whole; its alarm squeak is a living chirp pitched up, the herd's contact call is
    # its mate call, and its beak nips are the first moment of its threat call, higher (it has no attack recording)
    **{('microceratus', f'ambient{i}'): (dino('microceratus', f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('microceratus', 'call1'): (dino('microceratus', 'mate_call'), 1.0, ''),
    ('microceratus', 'call2'): (dino('microceratus', 'mate_call'), 1.08, ''),
    ('microceratus', 'alarm1'): (dino('microceratus', 'living_4'), 1.3, ''),
    ('microceratus', 'alarm2'): (dino('microceratus', 'living_3'), 1.35, ''),
    ('microceratus', 'threat1'): (dino('microceratus', 'threat'), 1.0, ''),
    ('microceratus', 'threat2'): (dino('microceratus', 'threat'), 1.12, ''),
    ('microceratus', 'attack1'): (dino('microceratus', 'threat'), 1.25, 'atrim=0:0.4'),
    **{('microceratus', f'hurt{i}'): (dino('microceratus', f'hurt_{i}'), 1.0, '') for i in range(1, 3)},
    **{('microceratus', f'death{i}'): (dino('microceratus', f'death_{i}'), 1.0, '') for i in range(1, 3)},
    # Pteranodon: the library's four Pteranodon recordings, whole; extra takes are the same calls at other pitches
    ('pteranodon', 'ambient1'): (dino('pteranodon', 'living_1'), 1.0, ''),
    ('pteranodon', 'ambient2'): (dino('pteranodon', 'living_1'), 1.12, ''),
    ('pteranodon', 'call1'): (dino('pteranodon', 'call_1'), 1.0, ''),                 # the screech (colony call, the dive)
    ('pteranodon', 'call2'): (dino('pteranodon', 'call_1'), 0.9, ''),
    ('pteranodon', 'attack1'): (dino('pteranodon', 'hurt_1'), 1.2, 'atrim=0:1.1'),             # a short squawk as it stabs
    ('pteranodon', 'attack2'): (dino('pteranodon', 'call_1'), 1.3, 'atrim=0:0.9'),
    ('pteranodon', 'hurt1'): (dino('pteranodon', 'hurt_1'), 1.0, ''),
    ('pteranodon', 'hurt2'): (dino('pteranodon', 'hurt_1'), 1.1, ''),
    ('pteranodon', 'death1'): (dino('pteranodon', 'death_1'), 1.0, ''),
    ('pteranodon', 'chick1'): (dino('pteranodon', 'living_1'), 1.6, ''),              # the chicks' begging cheeps
    ('pteranodon', 'chick2'): (dino('pteranodon', 'call_1'), 1.75, 'atrim=0:1.2'),
    # Quetzalcoatlus: the library's four Quetzalcoatlus recordings, whole; the far-carrying call, the attack, the chick and
    # the second takes are those same recordings at other pitches (it has no others)
    ('quetzalcoatlus', 'ambient1'): (dino('quetzalcoatlus', 'living_1'), 1.0, ''),       # the low croak on the ground
    ('quetzalcoatlus', 'ambient2'): (dino('quetzalcoatlus', 'living_1'), 0.92, ''),
    ('quetzalcoatlus', 'call1'): (dino('quetzalcoatlus', 'living_1'), 0.84, 'lowpass=f=2800'),  # the call from the air
    ('quetzalcoatlus', 'call2'): (dino('quetzalcoatlus', 'threat_1'), 0.86, 'lowpass=f=2800'),
    ('quetzalcoatlus', 'threat1'): (dino('quetzalcoatlus', 'threat_1'), 1.0, ''),       # the crest display / the warning
    ('quetzalcoatlus', 'threat2'): (dino('quetzalcoatlus', 'threat_1'), 0.93, ''),
    ('quetzalcoatlus', 'attack1'): (dino('quetzalcoatlus', 'hurt_1'), 0.82, ''),        # the grunt of the beak strike
    ('quetzalcoatlus', 'attack2'): (dino('quetzalcoatlus', 'threat_1'), 1.12, 'atrim=0:0.6'),
    ('quetzalcoatlus', 'hurt1'): (dino('quetzalcoatlus', 'hurt_1'), 1.0, ''),
    ('quetzalcoatlus', 'hurt2'): (dino('quetzalcoatlus', 'hurt_1'), 0.9, ''),
    ('quetzalcoatlus', 'death1'): (dino('quetzalcoatlus', 'death_1'), 1.0, ''),
    ('quetzalcoatlus', 'chick1'): (dino('quetzalcoatlus', 'living_1'), 1.65, 'highpass=f=250'),   # a hatchling's cheeps
    ('quetzalcoatlus', 'chick2'): (dino('quetzalcoatlus', 'hurt_1'), 1.7, 'highpass=f=250'),
    # Dimorphodon: the library's seven Dimorphodon recordings, whole; the snap and the chicks' cheeps are its own calls
    # pitched up and cut short, extra takes the same calls at other pitches
    **{('dimorphodon', f'ambient{i}'): (dino('dimorphodon', f'living_{i}'), 1.0, '') for i in range(1, 4)},
    ('dimorphodon', 'call1'): (dino('dimorphodon', 'calling'), 1.0, ''),             # the shrill warning cry (rallies the flock)
    ('dimorphodon', 'call2'): (dino('dimorphodon', 'calling'), 1.1, ''),
    ('dimorphodon', 'threat1'): (dino('dimorphodon', 'threat'), 1.0, ''),             # rearing up, jaws open
    ('dimorphodon', 'threat2'): (dino('dimorphodon', 'threat'), 0.92, ''),
    ('dimorphodon', 'attack1'): (dino('dimorphodon', 'threat'), 1.25, 'atrim=0:0.45'),  # the snap / the strike
    ('dimorphodon', 'attack2'): (dino('dimorphodon', 'living_2'), 1.3, 'atrim=0:0.4'),
    ('dimorphodon', 'hurt1'): (dino('dimorphodon', 'hurt'), 1.0, ''),
    ('dimorphodon', 'hurt2'): (dino('dimorphodon', 'hurt'), 1.12, ''),
    ('dimorphodon', 'death1'): (dino('dimorphodon', 'death'), 1.0, ''),
    ('dimorphodon', 'chick1'): (dino('dimorphodon', 'living_1'), 1.5, ''),           # the chicks' cheeps
    ('dimorphodon', 'chick2'): (dino('dimorphodon', 'living_2'), 1.55, ''),
    # Triceratops: the library's five recordings, whole; the bellow, the snort, the gore and the calf are those same
    # recordings at other pitches (it has no others)
    **{('triceratops', f'ambient{i}'): (dino('triceratops', f'living_{i}'), 1.0, '') for i in range(1, 4)},
    ('triceratops', 'bellow1'): (dino('triceratops', 'living_1'), 0.82, ''),          # the deep territorial bellow
    ('triceratops', 'bellow2'): (dino('triceratops', 'living_3'), 0.8, ''),
    ('triceratops', 'snort1'): (dino('triceratops', 'hurt_1'), 0.86, 'lowpass=f=2400'),   # the warning snort
    ('triceratops', 'snort2'): (dino('triceratops', 'living_2'), 1.1, 'lowpass=f=2400,atrim=0:0.9'),
    ('triceratops', 'attack1'): (dino('triceratops', 'hurt_1'), 1.08, ''),            # the grunt of the gore
    ('triceratops', 'attack2'): (dino('triceratops', 'living_2'), 1.18, 'atrim=0:1.0'),
    ('triceratops', 'hurt1'): (dino('triceratops', 'hurt_1'), 1.0, ''),
    ('triceratops', 'death1'): (dino('triceratops', 'death_1'), 1.0, ''),
    ('triceratops', 'calf1'): (dino('triceratops', 'living_1'), 1.7, 'highpass=f=200'),   # a calf's bleat
    ('triceratops', 'calf2'): (dino('triceratops', 'living_2'), 1.8, 'highpass=f=200'),
    # Parasaurolophus: the library's six recordings, whole. The crest calls are its two call recordings (the long one is the
    # far-carrying alarm / herd call); a calf's bleat and the grunt of a kick or tail blow are made from the same calls
    **{('parasaurolophus', f'ambient{i}'): (dino('parasaurolophus', f'living_{i}'), 1.0, '') for i in range(1, 3)},
    ('parasaurolophus', 'call1'): (dino('parasaurolophus', 'call_2'), 1.0, ''),             # the herd's contact call
    ('parasaurolophus', 'call2'): (dino('parasaurolophus', 'living_2'), 0.9, ''),
    ('parasaurolophus', 'alarm1'): (dino('parasaurolophus', 'call_1'), 1.0, ''),            # the long resonant alarm call
    ('parasaurolophus', 'alarm2'): (dino('parasaurolophus', 'call_2'), 0.92, 'lowpass=f=3000'),
    ('parasaurolophus', 'attack1'): (dino('parasaurolophus', 'hurt_1'), 1.1, ''),
    ('parasaurolophus', 'hurt1'): (dino('parasaurolophus', 'hurt_1'), 1.0, ''),
    ('parasaurolophus', 'death1'): (dino('parasaurolophus', 'death_1'), 1.0, ''),
    ('parasaurolophus', 'calf1'): (dino('parasaurolophus', 'living_1'), 1.7, 'highpass=f=200'),
    ('parasaurolophus', 'calf2'): (dino('parasaurolophus', 'call_2'), 1.75, 'highpass=f=200'),
    # Corythosaurus: the library's ten recordings, whole. The helmet's BOOMING contact call is its calling recording and a
    # living call taken down and low-passed (the resonating crest: deep, far-carrying); the alarm is its threat call; the
    # breeding display ends in the deepest boom; a calf's voice is the living calls pitched up (it deepens as it grows,
    # in game)
    **{('corythosaurus', f'ambient{i}'): (dino('corythosaurus', f'living_{i}'), 1.0, '') for i in (1, 3, 4)},
    ('corythosaurus', 'call1'): (dino('corythosaurus', 'calling'), 0.9, 'lowpass=f=2600'),      # the booming contact call
    ('corythosaurus', 'call2'): (dino('corythosaurus', 'living_2'), 0.84, 'lowpass=f=2400'),
    ('corythosaurus', 'alarm1'): (dino('corythosaurus', 'threat'), 1.0, ''),                    # the alarm
    ('corythosaurus', 'alarm2'): (dino('corythosaurus', 'calling'), 1.0, ''),
    ('corythosaurus', 'display1'): (dino('corythosaurus', 'calling'), 0.78, 'lowpass=f=1800'),  # the display's deep boom
    ('corythosaurus', 'display2'): (dino('corythosaurus', 'living_4'), 0.8, 'lowpass=f=2000'),
    ('corythosaurus', 'attack1'): (dino('corythosaurus', 'hurt_1'), 1.1, ''),
    ('corythosaurus', 'hurt1'): (dino('corythosaurus', 'hurt_1'), 1.0, ''),
    ('corythosaurus', 'hurt2'): (dino('corythosaurus', 'hurt_2'), 1.0, ''),
    ('corythosaurus', 'death1'): (dino('corythosaurus', 'death_1'), 1.0, ''),
    ('corythosaurus', 'death2'): (dino('corythosaurus', 'death_2'), 1.0, ''),
    ('corythosaurus', 'calf1'): (dino('corythosaurus', 'living_1'), 1.4, 'highpass=f=200'),
    ('corythosaurus', 'calf2'): (dino('corythosaurus', 'living_3'), 1.45, 'highpass=f=200'),
    # Edmontosaurus: the library's eleven recordings, whole. The contact call is its calling recording; the alarm its threat
    # call; the BELLOW through the nasal sacs (the stand-off, the comb display) the calling and a living call taken down
    # and low-passed (deep, booming); the calf's voice the living calls pitched up (it deepens as it grows, in game)
    **{('edmontosaurus', f'ambient{i}'): (dino('edmontosaurus', f'living_{i}'), 1.0, '') for i in (1, 2, 3, 4)},
    ('edmontosaurus', 'call1'): (dino('edmontosaurus', 'calling'), 1.0, ''),                      # the contact call
    ('edmontosaurus', 'call2'): (dino('edmontosaurus', 'living_2'), 0.92, ''),
    ('edmontosaurus', 'alarm1'): (dino('edmontosaurus', 'threat'), 1.0, ''),                      # the alarm
    ('edmontosaurus', 'bellow1'): (dino('edmontosaurus', 'calling'), 0.8, 'lowpass=f=1800'),     # the nasal-sac bellow
    ('edmontosaurus', 'bellow2'): (dino('edmontosaurus', 'threat'), 0.82, 'lowpass=f=2000'),
    ('edmontosaurus', 'attack1'): (dino('edmontosaurus', 'hurt_2'), 1.1, ''),
    ('edmontosaurus', 'hurt1'): (dino('edmontosaurus', 'hurt_1'), 1.0, ''),
    ('edmontosaurus', 'hurt2'): (dino('edmontosaurus', 'hurt_2'), 1.0, ''),
    **{('edmontosaurus', f'death{i}'): (dino('edmontosaurus', f'death_{i}'), 1.0, '') for i in (1, 2, 3)},
    ('edmontosaurus', 'calf1'): (dino('edmontosaurus', 'living_1'), 1.45, 'highpass=f=200'),
    ('edmontosaurus', 'calf2'): (dino('edmontosaurus', 'living_4'), 1.5, 'highpass=f=200'),
    # Lambeosaurus: the library's fifteen recordings, whole. Its two alarm calls: the long note of the hatchet crest (its
    # calling recording) when a big hunter comes - the herd runs - and the honking threat calls when it is a small one
    # the herd can see off; the contact call (the sentinel's change of watch) is the calling recording taken down and
    # low-passed; a calf's voice is the living calls pitched up
    **{('lambeosaurus', f'ambient{i}'): (dino('lambeosaurus', f'living_{i}'), 1.0, '') for i in (1, 2, 3, 4, 5)},
    ('lambeosaurus', 'call1'): (dino('lambeosaurus', 'calling'), 0.88, 'lowpass=f=2600'),      # the contact call
    ('lambeosaurus', 'call2'): (dino('lambeosaurus', 'living_2'), 0.86, 'lowpass=f=2400'),
    ('lambeosaurus', 'alarm1'): (dino('lambeosaurus', 'calling'), 1.0, ''),                     # the crest's alarm note
    ('lambeosaurus', 'threat1'): (dino('lambeosaurus', 'threat_1'), 1.0, ''),                   # mobbing a small hunter
    ('lambeosaurus', 'threat2'): (dino('lambeosaurus', 'threat_2'), 1.0, ''),
    ('lambeosaurus', 'attack1'): (dino('lambeosaurus', 'hurt_4'), 1.1, ''),
    **{('lambeosaurus', f'hurt{i}'): (dino('lambeosaurus', f'hurt_{i}'), 1.0, '') for i in (1, 2, 3, 4)},
    **{('lambeosaurus', f'death{i}'): (dino('lambeosaurus', f'death_{i}'), 1.0, '') for i in (1, 2, 3)},
    ('lambeosaurus', 'calf1'): (dino('lambeosaurus', 'living_3'), 1.45, 'highpass=f=200'),
    ('lambeosaurus', 'calf2'): (dino('lambeosaurus', 'living_5'), 1.5, 'highpass=f=200'),
    ('triceratops', 'sick1'): (dino('triceratops', 'living_3'), 0.72, 'lowpass=f=1200'),  # the sick animal's laboured breath
    # Gallimimus: the library's six recordings, whole; the alarm honk, the kick's grunt and the chicks' peeps are the same
    # recordings at other pitches (it has no others)
    # Therizinosaurus: the library's seven recordings, whole; the slash's grunt is its threat hiss / hurt cry, shorter and
    # higher; the calves' calls are its idle calls, higher
    **{('therizinosaurus', f'ambient{i}'): (dino('therizinosaurus', f'living_{i}'), 1.0, '') for i in range(1, 4)},
    ('therizinosaurus', 'roar1'): (dino('therizinosaurus', 'roar_1'), 1.0, ''),
    ('therizinosaurus', 'threat1'): (dino('therizinosaurus', 'threat_1'), 1.0, ''),             # the warning hiss
    ('therizinosaurus', 'threat2'): (dino('therizinosaurus', 'threat_1'), 0.9, ''),
    ('therizinosaurus', 'attack1'): (dino('therizinosaurus', 'threat_1'), 1.15, 'atrim=0:0.9'),  # the grunt of the slash
    ('therizinosaurus', 'attack2'): (dino('therizinosaurus', 'hurt_1'), 1.1, 'atrim=0:0.8'),
    ('therizinosaurus', 'hurt1'): (dino('therizinosaurus', 'hurt_1'), 1.0, ''),
    ('therizinosaurus', 'death1'): (dino('therizinosaurus', 'death_1'), 1.0, ''),
    ('therizinosaurus', 'calf1'): (dino('therizinosaurus', 'living_1'), 1.7, 'highpass=f=220'),  # a calf's call
    ('therizinosaurus', 'calf2'): (dino('therizinosaurus', 'living_3'), 1.8, 'highpass=f=220'),
    ('gallimimus', 'ambient1'): (dino('gallimimus', 'living_1'), 1.0, ''),
    ('gallimimus', 'ambient2'): (dino('gallimimus', 'living_2'), 1.0, ''),
    ('gallimimus', 'call1'): (dino('gallimimus', 'living_1'), 1.15, ''),               # the flock's alarm honk
    ('gallimimus', 'call2'): (dino('gallimimus', 'living_2'), 1.2, ''),
    ('gallimimus', 'attack1'): (dino('gallimimus', 'hurt_1'), 1.12, 'atrim=0:0.6'),    # the grunt of the kick
    ('gallimimus', 'hurt1'): (dino('gallimimus', 'hurt_1'), 1.0, ''),
    ('gallimimus', 'hurt2'): (dino('gallimimus', 'hurt_2'), 1.0, ''),
    ('gallimimus', 'death1'): (dino('gallimimus', 'death_1'), 1.0, ''),
    ('gallimimus', 'death2'): (dino('gallimimus', 'death_2'), 1.0, ''),
    ('gallimimus', 'chick1'): (dino('gallimimus', 'living_1'), 1.6, 'highpass=f=250'),  # a chick's peep
    ('gallimimus', 'chick2'): (dino('gallimimus', 'living_2'), 1.7, 'highpass=f=250'),
    # Pachycephalosaurus: the library's eight recordings, whole; the ram's grunt and the calf's bleat are the same recordings
    # at other pitches, and the crack of the dome striking is one of the library's stomps, pitched up and cut short
    **{('pachycephalosaurus', f'ambient{i}'): (dino('pachycephalosaurus', f'living_{i}'), 1.0, '') for i in range(1, 3)},
    **{('pachycephalosaurus', f'call{i}'): (dino('pachycephalosaurus', f'calling_{i}'), 1.0, '') for i in range(1, 3)},
    **{('pachycephalosaurus', f'threat{i}'): (dino('pachycephalosaurus', f'threat_{i}'), 1.0, '') for i in range(1, 3)},
    ('pachycephalosaurus', 'attack1'): (dino('pachycephalosaurus', 'threat_1'), 1.1, 'atrim=0:0.7'),   # the grunt of the ram
    ('pachycephalosaurus', 'attack2'): (dino('pachycephalosaurus', 'threat_2'), 1.15, 'atrim=0:0.7'),
    ('pachycephalosaurus', 'hurt1'): (dino('pachycephalosaurus', 'hurt_1'), 1.0, ''),
    ('pachycephalosaurus', 'death1'): (dino('pachycephalosaurus', 'death_1'), 1.0, ''),
    ('pachycephalosaurus', 'calf1'): (dino('pachycephalosaurus', 'living_1'), 1.6, 'highpass=f=220'),   # a calf's bleat
    ('pachycephalosaurus', 'calf2'): (dino('pachycephalosaurus', 'living_2'), 1.7, 'highpass=f=220'),
    ('pachycephalosaurus', 'ram1'): (lib('footsteps/stomp_1.ogg'), 1.7, 'highpass=f=180,atrim=0:0.5'),  # bone on bone
    ('pachycephalosaurus', 'ram2'): (lib('footsteps/stomp_3.ogg'), 1.85, 'highpass=f=200,atrim=0:0.45'),
    # Stegosaurus: the library's six recordings, whole; the bellow, the alarm, the swing grunt and the calf are those same
    # recordings at other pitches (it has no others)
    **{('stegosaurus', f'ambient{i}'): (dino('stegosaurus', f'living_{i}'), 1.0, '') for i in range(1, 3)},
    ('stegosaurus', 'bellow1'): (dino('stegosaurus', 'living_1'), 0.84, ''),          # the deep warning bellow
    ('stegosaurus', 'bellow2'): (dino('stegosaurus', 'living_2'), 0.82, ''),
    ('stegosaurus', 'alarm1'): (dino('stegosaurus', 'hurt_2'), 1.12, 'atrim=0:1.0'),  # startled: the alarm honk
    ('stegosaurus', 'alarm2'): (dino('stegosaurus', 'living_2'), 1.2, 'atrim=0:1.0'),
    ('stegosaurus', 'attack1'): (dino('stegosaurus', 'hurt_1'), 0.9, 'lowpass=f=2600'),   # the grunt of the tail swing
    ('stegosaurus', 'attack2'): (dino('stegosaurus', 'hurt_2'), 0.88, 'lowpass=f=2600'),
    ('stegosaurus', 'hurt1'): (dino('stegosaurus', 'hurt_1'), 1.0, ''),
    ('stegosaurus', 'hurt2'): (dino('stegosaurus', 'hurt_2'), 1.0, ''),
    ('stegosaurus', 'death1'): (dino('stegosaurus', 'death_1'), 1.0, ''),
    ('stegosaurus', 'death2'): (dino('stegosaurus', 'death_2'), 1.0, ''),
    ('stegosaurus', 'calf1'): (dino('stegosaurus', 'living_1'), 1.7, 'highpass=f=200'),   # a calf's cry (The Lost World)
    ('stegosaurus', 'calf2'): (dino('stegosaurus', 'hurt_2'), 1.75, 'highpass=f=200,atrim=0:1.0'),
    ('stegosaurus', 'sick1'): (dino('stegosaurus', 'living_2'), 0.72, 'lowpass=f=1200'),  # the sick animal's laboured breath
    # Styracosaurus: the library's fifteen recordings, whole; the gore grunt and the calf are some of them at other pitches
    **{('styracosaurus', f'ambient{i}'): (dino('styracosaurus', f'living_{i}'), 1.0, '') for i in range(1, 6)},
    ('styracosaurus', 'bellow1'): (dino('styracosaurus', 'roar_1'), 1.0, ''),          # the bellow (the herd's alarm)
    ('styracosaurus', 'bellow2'): (dino('styracosaurus', 'roar_2'), 1.0, ''),
    ('styracosaurus', 'bellow3'): (dino('styracosaurus', 'calling'), 1.0, ''),         # the herd call
    ('styracosaurus', 'threat1'): (dino('styracosaurus', 'threat_1'), 1.0, ''),        # the warning: the frill shaken
    ('styracosaurus', 'threat2'): (dino('styracosaurus', 'threat_2'), 1.0, ''),
    ('styracosaurus', 'attack1'): (dino('styracosaurus', 'threat_2'), 0.9, 'lowpass=f=2600'),  # the grunt of the gore
    ('styracosaurus', 'attack2'): (dino('styracosaurus', 'roar_1'), 1.1, 'atrim=0:0.9'),
    ('styracosaurus', 'hurt1'): (dino('styracosaurus', 'hurt_1'), 1.0, ''),
    ('styracosaurus', 'hurt2'): (dino('styracosaurus', 'hurt_2'), 1.0, ''),
    **{('styracosaurus', f'death{i}'): (dino('styracosaurus', f'death_{i}'), 1.0, '') for i in range(1, 4)},
    ('styracosaurus', 'calf1'): (dino('styracosaurus', 'living_3'), 1.7, 'highpass=f=200'),   # a calf's bleat
    ('styracosaurus', 'calf2'): (dino('styracosaurus', 'living_1'), 1.75, 'highpass=f=200'),
    # Sinoceratops: the library's ten recordings, whole; the gore grunt, the lick's snuffle and the calf are some of them at
    # other pitches
    **{('sinoceratops', f'ambient{i}'): (dino('sinoceratops', f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('sinoceratops', 'bellow1'): (dino('sinoceratops', 'calling'), 1.0, ''),             # the herd call / the alarm
    ('sinoceratops', 'bellow2'): (dino('sinoceratops', 'calling'), 0.92, ''),
    ('sinoceratops', 'mate1'): (dino('sinoceratops', 'mate_call'), 1.0, ''),            # the courting call
    ('sinoceratops', 'threat1'): (dino('sinoceratops', 'threat'), 1.0, ''),             # the warning: the crown shaken
    ('sinoceratops', 'attack1'): (dino('sinoceratops', 'threat'), 0.88, 'lowpass=f=2400'),   # the grunt of the ram
    ('sinoceratops', 'attack2'): (dino('sinoceratops', 'hurt_2'), 0.9, 'lowpass=f=2600'),
    ('sinoceratops', 'hurt1'): (dino('sinoceratops', 'hurt_1'), 1.0, ''),
    ('sinoceratops', 'hurt2'): (dino('sinoceratops', 'hurt_2'), 1.0, ''),
    ('sinoceratops', 'death1'): (dino('sinoceratops', 'death'), 1.0, ''),
    ('sinoceratops', 'calf1'): (dino('sinoceratops', 'living_2'), 1.7, 'highpass=f=200'),   # a calf's bleat
    ('sinoceratops', 'calf2'): (dino('sinoceratops', 'living_4'), 1.75, 'highpass=f=200'),
    ('sinoceratops', 'lick1'): (dino('sinoceratops', 'living_1'), 1.25, 'highpass=f=150'),  # the curious snuffle (the lick)
    ('sinoceratops', 'lick2'): (dino('sinoceratops', 'living_3'), 1.3, 'highpass=f=150'),
    # Ankylosaurus: the library's thirteen recordings, whole; the calf's bleats are the idle calls pitched up, the second
    # club grunt the attack call a little lower and darker
    **{('ankylosaurus', f'ambient{i}'): (dino('ankylosaurus', f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('ankylosaurus', 'call1'): (dino('ankylosaurus', 'calling'), 1.0, ''),               # the herd's far-carrying call
    ('ankylosaurus', 'call2'): (dino('ankylosaurus', 'mate_call'), 1.0, ''),
    ('ankylosaurus', 'threat1'): (dino('ankylosaurus', 'threat_1'), 1.0, ''),            # hunkered down, growling
    ('ankylosaurus', 'threat2'): (dino('ankylosaurus', 'threat_2'), 1.0, ''),
    ('ankylosaurus', 'attack1'): (dino('ankylosaurus', 'attack'), 1.0, ''),              # the grunt of the club swing
    ('ankylosaurus', 'attack2'): (dino('ankylosaurus', 'attack'), 0.9, 'lowpass=f=2400'),
    **{('ankylosaurus', f'hurt{i}'): (dino('ankylosaurus', f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    ('ankylosaurus', 'death1'): (dino('ankylosaurus', 'death_1'), 1.0, ''),
    ('ankylosaurus', 'calf1'): (dino('ankylosaurus', 'living_2'), 1.7, 'highpass=f=200'),  # Bumpy's bleats
    ('ankylosaurus', 'calf2'): (dino('ankylosaurus', 'living_4'), 1.75, 'highpass=f=200'),
    # Brachiosaurus: the library's eight recordings, whole. Its long calls are the herd song; the contented rumble, the
    # calf's call, the grunt of the tail swing and the sneeze are those same recordings at other pitches / filtered
    **{('brachiosaurus', f'ambient{i}'): (dino('brachiosaurus', f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('brachiosaurus', 'call1'): (dino('brachiosaurus', 'living_3'), 0.92, ''),           # the herd song
    ('brachiosaurus', 'call2'): (dino('brachiosaurus', 'living_4'), 0.88, ''),
    ('brachiosaurus', 'call3'): (dino('brachiosaurus', 'living_2'), 0.9, ''),
    ('brachiosaurus', 'rumble1'): (dino('brachiosaurus', 'living_1'), 0.7, 'lowpass=f=900'),   # a deep, contented rumble
    ('brachiosaurus', 'rumble2'): (dino('brachiosaurus', 'hurt_1'), 0.66, 'lowpass=f=900'),
    ('brachiosaurus', 'calf1'): (dino('brachiosaurus', 'living_1'), 1.75, 'highpass=f=220'),  # a calf's call
    ('brachiosaurus', 'calf2'): (dino('brachiosaurus', 'living_2'), 1.8, 'highpass=f=220,atrim=0:1.6'),
    ('brachiosaurus', 'attack1'): (dino('brachiosaurus', 'hurt_1'), 0.85, ''),          # the grunt of the tail swing
    ('brachiosaurus', 'attack2'): (dino('brachiosaurus', 'hurt_2'), 0.8, ''),
    ('brachiosaurus', 'hurt1'): (dino('brachiosaurus', 'hurt_1'), 1.0, ''),
    ('brachiosaurus', 'hurt2'): (dino('brachiosaurus', 'hurt_2'), 1.0, ''),
    ('brachiosaurus', 'death1'): (dino('brachiosaurus', 'death_1'), 1.0, ''),
    ('brachiosaurus', 'death2'): (dino('brachiosaurus', 'death_2'), 1.0, ''),
    ('brachiosaurus', 'sneeze1'): (dino('brachiosaurus', 'hurt_2'), 1.4, 'highpass=f=350'),   # the sneeze: a short, wet snort
    ('brachiosaurus', 'sneeze2'): (dino('brachiosaurus', 'death_2'), 1.55, 'highpass=f=350,atrim=0:0.45'),
    # Diplodocus: the library's eleven recordings, whole. The low hums are its ambient; the long calls the herd song; the
    # deepest ones (lowpassed) its rumble; a hatchling's call is the short calls pitched up; the grunt of the tail
    # swing; the sneeze a short, wet snort (the hurt cry pitched up and cut short). (The whip CRACK itself is the
    # game's own firework blast, played at the tip of the tail - see Diplodocus#crack.)
    **{('diplodocus', f'ambient{i}'): (dino('diplodocus', f'living_{n}'), 1.0, '') for i, n in enumerate((2, 5, 6, 7), 1)},
    ('diplodocus', 'call1'): (dino('diplodocus', 'living_1'), 0.95, ''),                 # the herd song
    ('diplodocus', 'call2'): (dino('diplodocus', 'living_3'), 0.92, ''),
    ('diplodocus', 'call3'): (dino('diplodocus', 'living_9'), 0.9, ''),
    ('diplodocus', 'rumble1'): (dino('diplodocus', 'living_6'), 0.75, 'lowpass=f=800'),    # a deep, contented rumble
    ('diplodocus', 'rumble2'): (dino('diplodocus', 'living_7'), 0.72, 'lowpass=f=800'),
    ('diplodocus', 'calf1'): (dino('diplodocus', 'living_4'), 1.8, 'highpass=f=240'),     # a hatchling's call
    ('diplodocus', 'calf2'): (dino('diplodocus', 'living_8'), 1.85, 'highpass=f=240'),
    ('diplodocus', 'attack1'): (dino('diplodocus', 'living_8'), 0.88, ''),               # the grunt of the tail swing
    ('diplodocus', 'attack2'): (dino('diplodocus', 'hurt'), 0.82, ''),
    ('diplodocus', 'hurt1'): (dino('diplodocus', 'hurt'), 1.0, ''),
    ('diplodocus', 'death1'): (dino('diplodocus', 'death'), 1.0, ''),
    ('diplodocus', 'sneeze1'): (dino('diplodocus', 'hurt'), 1.45, 'highpass=f=350,atrim=0:0.5'),
    ('diplodocus', 'sneeze2'): (dino('diplodocus', 'living_5'), 1.6, 'highpass=f=350,atrim=0:0.45'),
    # Ankylodocus: the library's nine recordings (living x7, hurt, death). The soft swelling hums (2, 4, 5) are its ambient;
    # the bright, sustained trumpet (1) and the long loud bellow (6) its call; the calls it lacks are DERIVED from these
    # recordings alone: the threat / warning bellow = the sharp-onset bellow (7) and the falling call (3), a little
    # lower; the deep rumble = the hums (2, 5) pitched down and low-passed; the calf = the hum 4 and the falling call 3
    # pitched up and high-passed; the club-swing grunt = the hurt cry pitched down and the first second of bellow 7;
    # the sneeze = the opening of the hurt cry and of hum 2, pitched up and high-passed.
    **{('ankylodocus', f'ambient{i}'): (dino('ankylodocus', f'living_{n}'), 1.0, '') for i, n in enumerate((2, 4, 5), 1)},
    ('ankylodocus', 'call1'): (dino('ankylodocus', 'living_1'), 0.95, ''),                 # the herd song: the trumpet
    ('ankylodocus', 'call2'): (dino('ankylodocus', 'living_6'), 0.92, ''),                 # the long bellow
    ('ankylodocus', 'threat1'): (dino('ankylodocus', 'living_7'), 0.9, ''),                # the warning bellow
    ('ankylodocus', 'threat2'): (dino('ankylodocus', 'living_3'), 0.86, 'lowpass=f=2500'),
    ('ankylodocus', 'rumble1'): (dino('ankylodocus', 'living_2'), 0.72, 'lowpass=f=700'),  # a deep, contented rumble
    ('ankylodocus', 'rumble2'): (dino('ankylodocus', 'living_5'), 0.7, 'lowpass=f=700'),
    ('ankylodocus', 'calf1'): (dino('ankylodocus', 'living_4'), 1.8, 'highpass=f=240'),    # a hatchling's call
    ('ankylodocus', 'calf2'): (dino('ankylodocus', 'living_3'), 1.85, 'highpass=f=240'),
    ('ankylodocus', 'attack1'): (dino('ankylodocus', 'hurt'), 0.8, ''),                   # the grunt of the club swing
    ('ankylodocus', 'attack2'): (dino('ankylodocus', 'living_7'), 0.85, 'atrim=0:1.0'),
    ('ankylodocus', 'hurt1'): (dino('ankylodocus', 'hurt'), 1.0, ''),
    ('ankylodocus', 'death1'): (dino('ankylodocus', 'death'), 1.0, ''),
    ('ankylodocus', 'sneeze1'): (dino('ankylodocus', 'hurt'), 1.45, 'highpass=f=350,atrim=0:0.5'),
    ('ankylodocus', 'sneeze2'): (dino('ankylodocus', 'living_2'), 1.6, 'highpass=f=350,atrim=0:0.45'),
    # Mamenchisaurus: the library's thirteen recordings, whole. The low hums are its ambient; the long call and the mate
    # call its herd song; the threat its alarm bellow (the sentinel's warning) and the grunt of the club swing; the
    # deepest hums (lowpassed) its rumble; a hatchling's call the short hums pitched up; the sneeze a short, wet snort.
    **{('mamenchisaurus', f'ambient{i}'): (dino('mamenchisaurus', f'living_{n}'), 1.0, '') for i, n in enumerate((1, 2, 4, 5), 1)},
    ('mamenchisaurus', 'call1'): (dino('mamenchisaurus', 'calling'), 1.0, ''),              # the herd song
    ('mamenchisaurus', 'call2'): (dino('mamenchisaurus', 'mate_call'), 1.0, ''),
    ('mamenchisaurus', 'call3'): (dino('mamenchisaurus', 'living_3'), 0.94, ''),
    ('mamenchisaurus', 'alarm1'): (dino('mamenchisaurus', 'threat'), 1.0, ''),              # the sentinel's alarm bellow
    ('mamenchisaurus', 'alarm2'): (dino('mamenchisaurus', 'threat'), 0.9, ''),
    ('mamenchisaurus', 'rumble1'): (dino('mamenchisaurus', 'living_6'), 0.78, 'lowpass=f=800'),   # a deep, contented rumble
    ('mamenchisaurus', 'rumble2'): (dino('mamenchisaurus', 'living_4'), 0.74, 'lowpass=f=800'),
    ('mamenchisaurus', 'calf1'): (dino('mamenchisaurus', 'living_3'), 1.8, 'highpass=f=240'),   # a hatchling's call
    ('mamenchisaurus', 'calf2'): (dino('mamenchisaurus', 'living_6'), 1.85, 'highpass=f=240'),
    ('mamenchisaurus', 'attack1'): (dino('mamenchisaurus', 'threat'), 0.85, 'atrim=0:1.6'),  # the grunt of the club swing
    ('mamenchisaurus', 'attack2'): (dino('mamenchisaurus', 'hurt_2'), 0.84, ''),
    ('mamenchisaurus', 'hurt1'): (dino('mamenchisaurus', 'hurt_1'), 1.0, ''),
    ('mamenchisaurus', 'hurt2'): (dino('mamenchisaurus', 'hurt_2'), 1.0, ''),
    ('mamenchisaurus', 'death1'): (dino('mamenchisaurus', 'death_1'), 1.0, ''),
    ('mamenchisaurus', 'death2'): (dino('mamenchisaurus', 'death_2'), 1.0, ''),
    ('mamenchisaurus', 'sneeze1'): (dino('mamenchisaurus', 'hurt_1'), 1.45, 'highpass=f=350,atrim=0:0.5'),
    ('mamenchisaurus', 'sneeze2'): (dino('mamenchisaurus', 'living_2'), 1.6, 'highpass=f=350,atrim=0:0.45'),
    # Apatosaurus: the library's eleven recordings, whole. The mating call is its long herd call; the low rumble, the
    # mourning moan over a dead herd member, the calf's call and the grunt of the tail crack are the same recordings at
    # other pitches / filtered
    **{('apatosaurus', f'ambient{i}'): (dino('apatosaurus', f'living_{i}'), 1.0, '') for i in range(1, 6)},
    ('apatosaurus', 'call1'): (dino('apatosaurus', 'mate_call'), 1.0, ''),              # the herd call
    ('apatosaurus', 'call2'): (dino('apatosaurus', 'mate_call'), 0.9, ''),
    ('apatosaurus', 'call3'): (dino('apatosaurus', 'living_2'), 0.88, ''),
    ('apatosaurus', 'rumble1'): (dino('apatosaurus', 'living_1'), 0.7, 'lowpass=f=900'),   # a deep, contented rumble
    ('apatosaurus', 'rumble2'): (dino('apatosaurus', 'living_4'), 0.68, 'lowpass=f=900'),
    ('apatosaurus', 'mourn1'): (dino('apatosaurus', 'living_3'), 0.62, 'lowpass=f=700'),   # the low, drawn-out moan
    ('apatosaurus', 'mourn2'): (dino('apatosaurus', 'mate_call'), 0.66, 'lowpass=f=700'),
    ('apatosaurus', 'threat1'): (dino('apatosaurus', 'threat'), 1.0, ''),               # the warning bellow
    ('apatosaurus', 'threat2'): (dino('apatosaurus', 'threat'), 0.9, 'lowpass=f=2400'),
    ('apatosaurus', 'attack1'): (dino('apatosaurus', 'hurt_1'), 0.85, ''),             # the grunt of the tail crack
    ('apatosaurus', 'attack2'): (dino('apatosaurus', 'threat'), 1.05, 'atrim=0:1.2'),
    **{('apatosaurus', f'hurt{i}'): (dino('apatosaurus', f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    ('apatosaurus', 'death1'): (dino('apatosaurus', 'death'), 1.0, ''),
    ('apatosaurus', 'calf1'): (dino('apatosaurus', 'living_1'), 1.75, 'highpass=f=220'),  # a calf's call
    ('apatosaurus', 'calf2'): (dino('apatosaurus', 'living_5'), 1.8, 'highpass=f=220'),
    # Camarasaurus: the library's nine recordings, whole. The two longest calls are its trumpeting herd call (the novel's
    # "like an elephant"); the soft contact calls of a herd on the move, the low rumble, the warning bellow, the calf
    # and the grunt of the tail sweep are the same recordings at other pitches / filtered
    **{('camarasaurus', f'ambient{i}'): (dino('camarasaurus', f'living_{i}'), 1.0, '') for i in range(1, 6)},
    ('camarasaurus', 'call1'): (dino('camarasaurus', 'living_6'), 1.0, ''),             # the trumpeting herd call
    ('camarasaurus', 'call2'): (dino('camarasaurus', 'living_7'), 1.0, ''),
    ('camarasaurus', 'call3'): (dino('camarasaurus', 'living_2'), 0.92, ''),
    ('camarasaurus', 'contact1'): (dino('camarasaurus', 'living_3'), 1.12, 'atrim=0:1.6'),   # short contact calls on the march
    ('camarasaurus', 'contact2'): (dino('camarasaurus', 'living_4'), 1.15, 'atrim=0:1.4'),
    ('camarasaurus', 'rumble1'): (dino('camarasaurus', 'living_1'), 0.7, 'lowpass=f=900'),   # a deep, contented rumble
    ('camarasaurus', 'rumble2'): (dino('camarasaurus', 'living_4'), 0.68, 'lowpass=f=900'),
    ('camarasaurus', 'threat1'): (dino('camarasaurus', 'living_7'), 0.84, 'lowpass=f=2600'),  # the warning bellow
    ('camarasaurus', 'threat2'): (dino('camarasaurus', 'hurt'), 0.8, 'lowpass=f=2200'),
    ('camarasaurus', 'attack1'): (dino('camarasaurus', 'hurt'), 0.88, ''),              # the grunt of the tail sweep / stomp
    ('camarasaurus', 'attack2'): (dino('camarasaurus', 'living_5'), 0.9, 'atrim=0:1.2'),
    ('camarasaurus', 'hurt1'): (dino('camarasaurus', 'hurt'), 1.0, ''),
    ('camarasaurus', 'death1'): (dino('camarasaurus', 'death'), 1.0, ''),
    ('camarasaurus', 'calf1'): (dino('camarasaurus', 'living_1'), 1.75, 'highpass=f=220'),  # a calf's call
    ('camarasaurus', 'calf2'): (dino('camarasaurus', 'living_5'), 1.8, 'highpass=f=220'),
    # Nigersaurus: the library's six recordings, whole. The longest idle call is its herd call; the low rumble, the warning
    # bellow, the calf's bleat and the snort (the dust blown out of its nostrils while it mows) are the same recordings
    # at other pitches / filtered
    **{('nigersaurus', f'ambient{i}'): (dino('nigersaurus', f'living_{i}'), 1.0, '') for i in range(1, 4)},
    ('nigersaurus', 'call1'): (dino('nigersaurus', 'living_2'), 1.0, ''),              # the herd call
    ('nigersaurus', 'call2'): (dino('nigersaurus', 'living_2'), 0.92, ''),
    ('nigersaurus', 'call3'): (dino('nigersaurus', 'living_3'), 0.94, ''),
    ('nigersaurus', 'rumble1'): (dino('nigersaurus', 'living_1'), 0.74, 'lowpass=f=900'),   # a contented rumble
    ('nigersaurus', 'rumble2'): (dino('nigersaurus', 'living_3'), 0.72, 'lowpass=f=900'),
    ('nigersaurus', 'threat1'): (dino('nigersaurus', 'living_2'), 0.86, 'lowpass=f=2600'),  # the warning bellow
    ('nigersaurus', 'threat2'): (dino('nigersaurus', 'attacking'), 0.9, 'lowpass=f=2400'),
    ('nigersaurus', 'attack1'): (dino('nigersaurus', 'attacking'), 1.0, ''),           # the grunt of the tail swing / head shove
    ('nigersaurus', 'attack2'): (dino('nigersaurus', 'attacking'), 1.08, ''),
    ('nigersaurus', 'hurt1'): (dino('nigersaurus', 'hurt'), 1.0, ''),
    ('nigersaurus', 'death1'): (dino('nigersaurus', 'death'), 1.0, ''),
    ('nigersaurus', 'calf1'): (dino('nigersaurus', 'living_1'), 1.75, 'highpass=f=220'),  # a calf's bleat
    ('nigersaurus', 'calf2'): (dino('nigersaurus', 'living_3'), 1.8, 'highpass=f=220'),
    ('nigersaurus', 'snort1'): (dino('nigersaurus', 'hurt'), 1.5, 'highpass=f=350,atrim=0:0.5'),   # the dust snorted out
    ('nigersaurus', 'snort2'): (dino('nigersaurus', 'living_1'), 1.6, 'highpass=f=350,atrim=0:0.45'),
    # Dreadnoughtus: the library's thirteen recordings, whole. The low hums are its ambient; the long call, the mating call
    # and a hum a little lower its herd call; the mating call slowed and muffled the BOOM of the male's throat-sac
    # display; the threat its warning bellow and (shorter, lower) the grunt of the tail swipe; the deepest hums its
    # rumble; a hatchling's call and the sneeze the short hums pitched up / filtered.
    **{('dreadnoughtus', f'ambient{i}'): (dino('dreadnoughtus', f'living_{n}'), 1.0, '') for i, n in enumerate((1, 2, 4, 5), 1)},
    ('dreadnoughtus', 'call1'): (dino('dreadnoughtus', 'calling'), 1.0, ''),              # the herd call
    ('dreadnoughtus', 'call2'): (dino('dreadnoughtus', 'mate_call'), 1.0, ''),
    ('dreadnoughtus', 'call3'): (dino('dreadnoughtus', 'living_3'), 0.92, ''),
    ('dreadnoughtus', 'display1'): (dino('dreadnoughtus', 'mate_call'), 0.72, 'lowpass=f=700'),   # the throat-sac boom
    ('dreadnoughtus', 'display2'): (dino('dreadnoughtus', 'calling'), 0.7, 'lowpass=f=650'),
    ('dreadnoughtus', 'threat1'): (dino('dreadnoughtus', 'threat'), 1.0, ''),             # the warning bellow
    ('dreadnoughtus', 'threat2'): (dino('dreadnoughtus', 'threat'), 0.9, ''),
    ('dreadnoughtus', 'rumble1'): (dino('dreadnoughtus', 'living_6'), 0.76, 'lowpass=f=800'),   # a deep, contented rumble
    ('dreadnoughtus', 'rumble2'): (dino('dreadnoughtus', 'living_4'), 0.72, 'lowpass=f=800'),
    ('dreadnoughtus', 'calf1'): (dino('dreadnoughtus', 'living_3'), 1.8, 'highpass=f=240'),   # a hatchling's call
    ('dreadnoughtus', 'calf2'): (dino('dreadnoughtus', 'living_6'), 1.85, 'highpass=f=240'),
    ('dreadnoughtus', 'attack1'): (dino('dreadnoughtus', 'threat'), 0.84, 'atrim=0:1.6'),  # the grunt of the tail swipe
    ('dreadnoughtus', 'attack2'): (dino('dreadnoughtus', 'hurt_2'), 0.84, ''),
    ('dreadnoughtus', 'hurt1'): (dino('dreadnoughtus', 'hurt_1'), 1.0, ''),
    ('dreadnoughtus', 'hurt2'): (dino('dreadnoughtus', 'hurt_2'), 1.0, ''),
    ('dreadnoughtus', 'hurt3'): (dino('dreadnoughtus', 'hurt_3'), 1.0, ''),
    ('dreadnoughtus', 'death1'): (dino('dreadnoughtus', 'death'), 1.0, ''),
    ('dreadnoughtus', 'sneeze1'): (dino('dreadnoughtus', 'hurt_1'), 1.45, 'highpass=f=350,atrim=0:0.5'),
    ('dreadnoughtus', 'sneeze2'): (dino('dreadnoughtus', 'living_2'), 1.6, 'highpass=f=350,atrim=0:0.45'),
    # Mosasaurus: the library's recordings, whole (no footsteps: it swims). The hatchling's chirps are its idle calls,
    # higher; the blow at the surface is a low exhale made from an idle call, slowed and muffled
    **{('mosasaurus', f'ambient{i}'): (dino('mosasaurus', f'living_{i}'), 1.0, '') for i in range(1, 6)},
    **{('mosasaurus', f'roar{i}'): (dino('mosasaurus', f'roar_{i}'), 1.0, '') for i in range(1, 3)},
    ('mosasaurus', 'call1'): (dino('mosasaurus', 'mate_call'), 1.0, ''),
    **{('mosasaurus', f'attack{i}'): (dino('mosasaurus', f'attack_{i}'), 1.0, '') for i in range(1, 6)},
    **{('mosasaurus', f'hurt{i}'): (dino('mosasaurus', f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    ('mosasaurus', 'death1'): (dino('mosasaurus', 'death'), 1.0, ''),
    ('mosasaurus', 'chirp1'): (dino('mosasaurus', 'living_3'), 1.8, 'highpass=f=180'),
    ('mosasaurus', 'chirp2'): (dino('mosasaurus', 'living_5'), 1.9, 'highpass=f=180'),
    ('mosasaurus', 'breath1'): (dino('mosasaurus', 'living_2'), 0.7, 'lowpass=f=700'),
    # Dunkleosteus: the library's recordings (no footsteps: it swims). The jaw snap is the start of the threat call and of
    # a hurt call, quicker; the fry squeak with its idle calls pitched up; the gulp (swallowing, coughing up a bolus) is
    # an idle call slowed and muffled
    **{('dunkleosteus', f'ambient{i}'): (dino('dunkleosteus', f'living_{i}'), 1.0, '') for i in range(1, 3)},
    ('dunkleosteus', 'threat1'): (dino('dunkleosteus', 'threat'), 1.0, ''),
    ('dunkleosteus', 'attack1'): (dino('dunkleosteus', 'threat'), 1.12, 'atrim=0:1.1'),
    ('dunkleosteus', 'attack2'): (dino('dunkleosteus', 'hurt_1'), 1.18, 'atrim=0:0.8'),
    **{('dunkleosteus', f'hurt{i}'): (dino('dunkleosteus', f'hurt_{i}'), 1.0, '') for i in range(1, 3)},
    **{('dunkleosteus', f'death{i}'): (dino('dunkleosteus', f'death_{i}'), 1.0, '') for i in range(1, 3)},
    ('dunkleosteus', 'chirp1'): (dino('dunkleosteus', 'living_1'), 1.9, 'highpass=f=200'),
    ('dunkleosteus', 'chirp2'): (dino('dunkleosteus', 'living_2'), 2.0, 'highpass=f=200'),
    ('dunkleosteus', 'gulp1'): (dino('dunkleosteus', 'living_2'), 0.72, 'lowpass=f=600'),
    # Indoraptor: growl2 was a slice cut out of another recording
    ('indoraptor', 'growl2'): (dino('indoraptor', 'living_2'), 1.0, ''),
    # Dilophosaurus: a real spit instead of the synthesised one
    ('dilophosaurus', 'spit1'): (dino('dilophosaurus', 'spit'), 1.0, ''),
    # Dimetrodon: the library's two recordings (its idle call and its roar), whole or their opening moments, at other
    # pitches or filtered for its other voices; the eerie call is the idle call with a cave echo (the Dominion amber
    # mine, where the miners heard calls that sounded almost human)
    ('dimetrodon', 'ambient1'): (dino('dimetrodon', 'living_1'), 1.0, ''),
    ('dimetrodon', 'ambient2'): (dino('dimetrodon', 'living_1'), 0.9, 'lowpass=f=3000'),
    ('dimetrodon', 'roar1'): (dino('dimetrodon', 'roar_1'), 1.0, ''),
    ('dimetrodon', 'roar2'): (dino('dimetrodon', 'roar_1'), 0.92, ''),
    ('dimetrodon', 'threat1'): (dino('dimetrodon', 'living_1'), 1.12, 'atrim=0:0.65,highpass=f=150'),   # the hiss at a rival
    ('dimetrodon', 'threat2'): (dino('dimetrodon', 'roar_1'), 1.06, 'atrim=0:1.3'),
    ('dimetrodon', 'attack1'): (dino('dimetrodon', 'roar_1'), 1.18, 'atrim=0:0.6'),
    ('dimetrodon', 'attack2'): (dino('dimetrodon', 'living_1'), 1.22, 'atrim=0:0.55'),
    ('dimetrodon', 'hurt1'): (dino('dimetrodon', 'roar_1'), 1.25, 'atrim=0:0.8'),
    ('dimetrodon', 'hurt2'): (dino('dimetrodon', 'living_1'), 1.32, 'atrim=0:0.7'),
    ('dimetrodon', 'death1'): (dino('dimetrodon', 'roar_1'), 0.84, 'lowpass=f=2400'),
    ('dimetrodon', 'call1'): (dino('dimetrodon', 'living_1'), 1.16, 'aecho=0.8:0.7:90|160:0.35|0.2'),
    ('dimetrodon', 'baby1'): (dino('dimetrodon', 'living_1'), 1.8, 'atrim=0:0.6,highpass=f=220'),
    ('dimetrodon', 'baby2'): (dino('dimetrodon', 'roar_1'), 1.9, 'atrim=0:0.5,highpass=f=220'),
    ('dimetrodon', 'bask1'): (dino('dimetrodon', 'living_1'), 0.78, 'lowpass=f=900'),                 # a slow, contented rumble
    # Spinoraptor: the library's Spinoraptor recordings (bark x2, breathing x3, death, hurt x2, living x8 - living_4 is the same
    # recording as bark_2, so it isn't used twice). It has no roar, bite, threat or hatchling recordings: the roar is its two
    # longest, loudest idle calls slowed down (and a bark slowed further, with a short echo), the bite its bark, a hurt cry
    # and an idle call cut short and pitched up, the sail display's hiss its long breath raised and high-passed (and two
    # idle calls slowed into growls), the hatchling's chirps two idle calls pitched well up
    **{('spinoraptor', f'ambient{i}'): (dino('spinoraptor', f'living_{n}'), 1.0, '') for i, n in enumerate((1, 2, 3, 5, 6, 7, 8), 1)},
    ('spinoraptor', 'call1'): (dino('spinoraptor', 'bark_1'), 1.0, ''),
    ('spinoraptor', 'call2'): (dino('spinoraptor', 'bark_2'), 1.0, ''),
    **{('spinoraptor', f'breath{i}'): (dino('spinoraptor', f'breathing_{i}'), 1.0, '') for i in range(1, 4)},
    ('spinoraptor', 'hurt1'): (dino('spinoraptor', 'hurt_1'), 1.0, ''),
    ('spinoraptor', 'hurt2'): (dino('spinoraptor', 'hurt_2'), 1.0, ''),
    ('spinoraptor', 'death1'): (dino('spinoraptor', 'death_1'), 1.0, ''),
    ('spinoraptor', 'roar1'): (dino('spinoraptor', 'living_3'), 0.84, 'lowpass=f=6000'),
    ('spinoraptor', 'roar2'): (dino('spinoraptor', 'living_5'), 0.86, 'lowpass=f=6000'),
    ('spinoraptor', 'roar3'): (dino('spinoraptor', 'bark_1'), 0.74, 'lowpass=f=5000,aecho=0.8:0.5:70:0.22'),
    ('spinoraptor', 'threat1'): (dino('spinoraptor', 'breathing_1'), 1.06, 'highpass=f=700'),     # the sail display's hiss
    ('spinoraptor', 'threat2'): (dino('spinoraptor', 'living_7'), 0.9, ''),
    ('spinoraptor', 'threat3'): (dino('spinoraptor', 'living_6'), 0.92, 'atrim=0:1.1'),
    ('spinoraptor', 'attack1'): (dino('spinoraptor', 'bark_1'), 1.12, 'atrim=0:0.55'),
    ('spinoraptor', 'attack2'): (dino('spinoraptor', 'hurt_2'), 1.15, ''),
    ('spinoraptor', 'attack3'): (dino('spinoraptor', 'living_8'), 1.18, 'atrim=0:0.7'),
    ('spinoraptor', 'chirp1'): (dino('spinoraptor', 'living_2'), 1.75, 'highpass=f=250'),
    ('spinoraptor', 'chirp2'): (dino('spinoraptor', 'living_6'), 1.8, 'highpass=f=250,atrim=0:0.6'),
    # Oviraptor: complete idle calls instead of the ones cut off at 4 seconds
    ('oviraptor', 'ambient3'): (dino('oviraptor', 'living_1'), 1.0, ''),
    ('oviraptor', 'ambient4'): (dino('oviraptor', 'living_2'), 1.0, ''),
}

# recordings holding several separate calls with silence between them: each call becomes its own file
# (species folder, file prefix): (source, pitch, calls to skip, how many to keep)
SPLIT = {
    ('carnotaurus', 'attack'): (dino('carnotaurus', 'fight_1'), 1.0, 1, 4),   # (the first snarl is its threat call)
    ('allosaurus', 'attack'): (dino('allosaurus', 'fight_female'), 1.0, 0, 7),   # (the short snarls; the long squabble after is left out)
}

# files no longer used (replaced by the above, or truncated without a replacement)
DELETE = [
    'indominus_rex/step5',
    'indominus_rex/roar', 'indominus_rex/living', 'indominus_rex/breath', 'indominus_rex/hurt', 'indominus_rex/death',
    'tyrannosaurus_rex/step5', 'scorpios_rex/step5', 'distortus_rex/step5', 'vastatosaurus_rex/step5',
    'dilophosaurus/spit2', 'dilophosaurus/spit3',
    'oviraptor/ambient5', 'oviraptor/ambient6', 'oviraptor/ambient8', 'oviraptor/ambient9', 'oviraptor/ambient11',
]

# sounds that started mid-sound (a click at the start): just a short fade-in, nothing else changes
FADE_IN = ['tyrannosaurus_rex/snarl1', 'scorpios_rex/roar4', 'distortus_rex/attack3', 'oviraptor/tamed1',
           'oviraptor/ambient14']

EVENTS = {   # sound event -> files (a file or (file, pitch)); only the events that change
    'entity.indominus_rex.attack': ['indominus_rex/attack1', 'indominus_rex/attack2'],
    'entity.dilophosaurus.spit': ['dilophosaurus/spit1'],
    'entity.velociraptor.ambient': [f'velociraptor/ambient{i}' for i in range(1, 7)],
    'entity.velociraptor.call': [f'velociraptor/call{i}' for i in range(1, 4)],
    'entity.velociraptor.roar': ['velociraptor/roar1', 'velociraptor/roar2'],
    'entity.velociraptor.attack': [f'velociraptor/attack{i}' for i in range(1, 4)],
    'entity.velociraptor.hurt': [f'velociraptor/hurt{i}' for i in range(1, 4)],
    'entity.velociraptor.death': ['velociraptor/death1'],
    'entity.velociraptor.hiss': [('velociraptor/hiss1', 1.0), ('velociraptor/hiss1', 1.15)],
    'entity.giganotosaurus.roar': [f'giganotosaurus/roar{i}' for i in range(1, 4)],
    'entity.giganotosaurus.ambient': [f'giganotosaurus/ambient{i}' for i in range(1, 5)],
    'entity.giganotosaurus.threat': ['giganotosaurus/threat1', 'giganotosaurus/threat2'],
    'entity.giganotosaurus.rumble': ['giganotosaurus/rumble1', 'giganotosaurus/rumble2'],
    'entity.giganotosaurus.attack': [f'giganotosaurus/attack{i}' for i in range(1, 4)],
    'entity.giganotosaurus.hurt': [f'giganotosaurus/hurt{i}' for i in range(1, 4)],
    'entity.giganotosaurus.death': ['giganotosaurus/death1'],
    'entity.giganotosaurus.chirp': ['giganotosaurus/chirp1', 'giganotosaurus/chirp2'],
    'entity.spinosaurus.roar': ['spinosaurus/roar1', 'spinosaurus/roar2'],
    'entity.spinosaurus.call': ['spinosaurus/call1'],
    'entity.spinosaurus.ambient': [f'spinosaurus/ambient{i}' for i in range(1, 5)],
    'entity.spinosaurus.threat': [('spinosaurus/threat1', 1.0), ('spinosaurus/threat1', 0.9)],
    'entity.spinosaurus.breath': ['spinosaurus/breath1'],
    'entity.spinosaurus.chirp': ['spinosaurus/chirp1', 'spinosaurus/chirp2'],
    'entity.spinosaurus.attack': ['spinosaurus/attack1', 'spinosaurus/attack2'],
    'entity.spinosaurus.hurt': [f'spinosaurus/hurt{i}' for i in range(1, 4)],
    'entity.spinosaurus.death': ['spinosaurus/death1'],
    'entity.mosasaurus.ambient': [f'mosasaurus/ambient{i}' for i in range(1, 6)],
    'entity.mosasaurus.roar': ['mosasaurus/roar1', 'mosasaurus/roar2'],
    'entity.mosasaurus.call': [('mosasaurus/call1', 1.0), ('mosasaurus/call1', 0.92)],
    'entity.mosasaurus.attack': [f'mosasaurus/attack{i}' for i in range(1, 6)],
    'entity.mosasaurus.hurt': [f'mosasaurus/hurt{i}' for i in range(1, 4)],
    'entity.mosasaurus.death': ['mosasaurus/death1'],
    'entity.mosasaurus.chirp': ['mosasaurus/chirp1', 'mosasaurus/chirp2'],
    'entity.mosasaurus.breath': [('mosasaurus/breath1', 1.0), ('mosasaurus/breath1', 0.9)],
    'entity.dunkleosteus.ambient': [('dunkleosteus/ambient1', 1.0), ('dunkleosteus/ambient2', 1.0), ('dunkleosteus/ambient1', 0.9)],
    'entity.dunkleosteus.threat': [('dunkleosteus/threat1', 1.0), ('dunkleosteus/threat1', 0.92)],
    'entity.dunkleosteus.attack': ['dunkleosteus/attack1', 'dunkleosteus/attack2'],
    'entity.dunkleosteus.hurt': ['dunkleosteus/hurt1', 'dunkleosteus/hurt2'],
    'entity.dunkleosteus.death': ['dunkleosteus/death1', 'dunkleosteus/death2'],
    'entity.dunkleosteus.chirp': ['dunkleosteus/chirp1', 'dunkleosteus/chirp2'],
    'entity.dunkleosteus.gulp': [('dunkleosteus/gulp1', 1.0), ('dunkleosteus/gulp1', 0.9)],
    'entity.oviraptor.ambient': [f'oviraptor/ambient{i}' for i in (1, 2, 3, 4, 7, 10, 12, 13, 14, 15, 16, 17, 18, 19)],
    'entity.baryonyx.ambient': [f'baryonyx/ambient{i}' for i in range(1, 7)],
    'entity.baryonyx.roar': ['baryonyx/roar1', 'baryonyx/roar2'],
    'entity.baryonyx.call': ['baryonyx/call1', 'baryonyx/call2'],
    'entity.baryonyx.threat': [('baryonyx/threat1', 1.0), ('baryonyx/threat1', 1.1)],
    'entity.baryonyx.attack': [f'baryonyx/attack{i}' for i in range(1, 4)],
    'entity.baryonyx.hurt': [f'baryonyx/hurt{i}' for i in range(1, 4)],
    'entity.baryonyx.death': ['baryonyx/death1'],
    'entity.carnotaurus.ambient': [f'carnotaurus/ambient{i}' for i in range(1, 6)],
    'entity.carnotaurus.roar': [f'carnotaurus/roar{i}' for i in range(1, 4)],
    'entity.carnotaurus.call': [('carnotaurus/call1', 1.0), ('carnotaurus/call1', 1.08)],
    'entity.carnotaurus.snarl': [('carnotaurus/snarl1', 1.0), ('carnotaurus/snarl1', 1.12)],
    'entity.carnotaurus.attack': [f'carnotaurus/attack{i}' for i in range(1, 5)],
    'entity.carnotaurus.hurt': [f'carnotaurus/hurt{i}' for i in range(1, 4)],
    'entity.carnotaurus.death': ['carnotaurus/death1'],
    'entity.carnotaurus.breath': [('carnotaurus/breath1', 1.0), ('carnotaurus/breath1', 0.9)],
    'entity.allosaurus.ambient': [f'allosaurus/ambient{i}' for i in range(1, 6)],
    'entity.allosaurus.roar': [f'allosaurus/roar{i}' for i in range(1, 4)],
    'entity.allosaurus.call': [('allosaurus/call1', 1.0), ('allosaurus/call1', 1.08)],
    'entity.allosaurus.threat': [('allosaurus/threat1', 1.0), ('allosaurus/threat1', 0.92)],
    'entity.allosaurus.attack': [f'allosaurus/attack{i}' for i in range(1, 8)],
    'entity.allosaurus.hurt': [f'allosaurus/hurt{i}' for i in range(1, 4)],
    'entity.allosaurus.death': ['allosaurus/death1'],
    'entity.ceratosaurus.ambient': [f'ceratosaurus/ambient{i}' for i in range(1, 4)],
    'entity.ceratosaurus.roar': [f'ceratosaurus/roar{i}' for i in range(1, 5)],
    'entity.ceratosaurus.call': ['ceratosaurus/call1', 'ceratosaurus/call2'],
    'entity.ceratosaurus.threat': ['ceratosaurus/threat1', 'ceratosaurus/threat2'],
    'entity.ceratosaurus.attack': [f'ceratosaurus/attack{i}' for i in range(1, 4)],
    'entity.ceratosaurus.hurt': [('ceratosaurus/hurt1', 1.0), ('ceratosaurus/hurt2', 1.0), ('ceratosaurus/hurt1', 1.08)],
    'entity.ceratosaurus.death': ['ceratosaurus/death1', 'ceratosaurus/death2'],
    'entity.ceratosaurus.breath': [('ceratosaurus/breath1', 1.0), ('ceratosaurus/breath1', 0.92)],
    'entity.herrerasaurus.ambient': [f'herrerasaurus/ambient{i}' for i in range(1, 6)],
    'entity.herrerasaurus.roar': [f'herrerasaurus/roar{i}' for i in range(1, 4)],
    'entity.herrerasaurus.call': [('herrerasaurus/call1', 1.0), ('herrerasaurus/call1', 0.94)],
    'entity.herrerasaurus.threat': [('herrerasaurus/threat1', 1.0), ('herrerasaurus/threat1', 1.08), ('herrerasaurus/threat1', 0.93)],
    'entity.herrerasaurus.attack': [f'herrerasaurus/attack{i}' for i in range(1, 4)],
    'entity.herrerasaurus.hurt': [f'herrerasaurus/hurt{i}' for i in range(1, 4)],
    'entity.herrerasaurus.death': [('herrerasaurus/death1', 1.0), ('herrerasaurus/death1', 0.94)],
    'entity.smilodon.ambient': [f'smilodon/ambient{i}' for i in (3, 4, 5, 6)],
    'entity.smilodon.roar': ['smilodon/roar1', 'smilodon/roar2', ('smilodon/roar1', 0.92)],
    'entity.smilodon.growl': ['smilodon/growl1', 'smilodon/growl2', ('smilodon/growl1', 1.06)],
    'entity.smilodon.call': [('smilodon/call1', 1.0), ('smilodon/call1', 0.94)],
    'entity.smilodon.attack': [f'smilodon/attack{i}' for i in range(1, 4)],
    'entity.smilodon.hurt': ['smilodon/hurt1', 'smilodon/hurt2', ('smilodon/hurt1', 1.06)],
    'entity.smilodon.death': [('smilodon/death1', 1.0), ('smilodon/death1', 0.94)],
    'entity.smilodon.breath': [('smilodon/breath1', 1.0), ('smilodon/breath1', 0.9)],
    'entity.smilodon.cub': ['smilodon/cub1', 'smilodon/cub2'],
    'entity.suchomimus.ambient': [f'suchomimus/ambient{i}' for i in range(1, 5)],
    'entity.suchomimus.roar': [('suchomimus/roar1', 1.0), ('suchomimus/roar1', 0.93)],
    'entity.suchomimus.call': [('suchomimus/call1', 1.0), ('suchomimus/call1', 0.95)],
    'entity.suchomimus.threat': ['suchomimus/threat1', 'suchomimus/threat2', ('suchomimus/threat1', 1.08)],
    'entity.suchomimus.attack': [f'suchomimus/attack{i}' for i in range(1, 4)],
    'entity.suchomimus.hurt': ['suchomimus/hurt1', 'suchomimus/hurt2', ('suchomimus/hurt1', 0.92)],
    'entity.suchomimus.death': [('suchomimus/death1', 1.0), ('suchomimus/death1', 0.94)],
    'entity.compsognathus.ambient': [f'compsognathus/ambient{i}' for i in range(1, 6)],
    'entity.compsognathus.call': ['compsognathus/call1', 'compsognathus/call2'],
    'entity.compsognathus.alarm': ['compsognathus/alarm1', 'compsognathus/alarm2'],
    'entity.compsognathus.threat': [('compsognathus/threat1', 1.0), ('compsognathus/threat1', 1.12)],
    'entity.compsognathus.attack': [f'compsognathus/attack{i}' for i in range(1, 4)],
    'entity.compsognathus.hurt': [f'compsognathus/hurt{i}' for i in range(1, 4)],
    'entity.compsognathus.death': ['compsognathus/death1'],
    'entity.microraptor.ambient': [f'microraptor/ambient{i}' for i in range(1, 5)],
    'entity.microraptor.call': ['microraptor/call1', 'microraptor/call2'],
    'entity.microraptor.alarm': ['microraptor/alarm1', 'microraptor/alarm2'],
    'entity.microraptor.threat': ['microraptor/threat1', 'microraptor/threat2'],
    'entity.microraptor.attack': [('microraptor/attack1', 1.0), ('microraptor/attack2', 1.0), ('microraptor/attack1', 1.1)],
    'entity.microraptor.hurt': [f'microraptor/hurt{i}' for i in range(1, 4)],
    'entity.microraptor.death': ['microraptor/death1'],
    'entity.protoceratops.ambient': [f'protoceratops/ambient{i}' for i in range(1, 5)],
    'entity.protoceratops.call': ['protoceratops/call1', 'protoceratops/call2'],
    'entity.protoceratops.alarm': ['protoceratops/alarm1', 'protoceratops/alarm2'],
    'entity.protoceratops.threat': ['protoceratops/threat1', 'protoceratops/threat2', ('protoceratops/threat1', 1.06)],
    'entity.protoceratops.attack': ['protoceratops/attack1', 'protoceratops/attack2'],
    'entity.protoceratops.hurt': ['protoceratops/hurt1', 'protoceratops/hurt2'],
    'entity.protoceratops.death': ['protoceratops/death1', 'protoceratops/death2'],
    'entity.protoceratops.chick': ['protoceratops/chick1', 'protoceratops/chick2'],
    'entity.hypsilophodon.ambient': [f'hypsilophodon/ambient{i}' for i in range(1, 5)],
    'entity.hypsilophodon.call': ['hypsilophodon/call1', 'hypsilophodon/call2'],
    'entity.hypsilophodon.alarm': ['hypsilophodon/alarm1', 'hypsilophodon/alarm2'],
    'entity.hypsilophodon.threat': ['hypsilophodon/threat1', ('hypsilophodon/threat1', 1.1)],
    'entity.hypsilophodon.attack': ['hypsilophodon/attack1', 'hypsilophodon/attack2'],
    'entity.hypsilophodon.hurt': [f'hypsilophodon/hurt{i}' for i in range(1, 4)],
    'entity.hypsilophodon.death': ['hypsilophodon/death1'],
    'entity.microceratus.ambient': [f'microceratus/ambient{i}' for i in range(1, 5)],
    'entity.microceratus.call': ['microceratus/call1', 'microceratus/call2'],
    'entity.microceratus.alarm': ['microceratus/alarm1', 'microceratus/alarm2'],
    'entity.microceratus.threat': ['microceratus/threat1', 'microceratus/threat2'],
    'entity.microceratus.attack': [('microceratus/attack1', 1.0), ('microceratus/attack1', 1.1)],
    'entity.microceratus.hurt': ['microceratus/hurt1', 'microceratus/hurt2'],
    'entity.microceratus.death': ['microceratus/death1', 'microceratus/death2'],
    'entity.pteranodon.ambient': ['pteranodon/ambient1', 'pteranodon/ambient2', ('pteranodon/ambient1', 0.94)],
    'entity.pteranodon.call': ['pteranodon/call1', 'pteranodon/call2'],
    'entity.pteranodon.attack': ['pteranodon/attack1', 'pteranodon/attack2'],
    'entity.pteranodon.hurt': ['pteranodon/hurt1', 'pteranodon/hurt2'],
    'entity.pteranodon.death': ['pteranodon/death1'],
    'entity.pteranodon.chick': ['pteranodon/chick1', 'pteranodon/chick2'],
    'entity.quetzalcoatlus.ambient': ['quetzalcoatlus/ambient1', 'quetzalcoatlus/ambient2'],
    'entity.quetzalcoatlus.call': ['quetzalcoatlus/call1', 'quetzalcoatlus/call2'],
    'entity.quetzalcoatlus.threat': ['quetzalcoatlus/threat1', 'quetzalcoatlus/threat2'],
    'entity.quetzalcoatlus.attack': ['quetzalcoatlus/attack1', 'quetzalcoatlus/attack2'],
    'entity.quetzalcoatlus.hurt': ['quetzalcoatlus/hurt1', 'quetzalcoatlus/hurt2'],
    'entity.quetzalcoatlus.death': ['quetzalcoatlus/death1', ('quetzalcoatlus/death1', 0.94)],
    'entity.quetzalcoatlus.chick': ['quetzalcoatlus/chick1', 'quetzalcoatlus/chick2'],
    'entity.dimorphodon.ambient': [f'dimorphodon/ambient{i}' for i in range(1, 4)],
    'entity.dimorphodon.call': ['dimorphodon/call1', 'dimorphodon/call2'],
    'entity.dimorphodon.threat': ['dimorphodon/threat1', 'dimorphodon/threat2'],
    'entity.dimorphodon.attack': ['dimorphodon/attack1', 'dimorphodon/attack2'],
    'entity.dimorphodon.hurt': ['dimorphodon/hurt1', 'dimorphodon/hurt2'],
    'entity.dimorphodon.death': ['dimorphodon/death1'],
    'entity.dimorphodon.chick': ['dimorphodon/chick1', 'dimorphodon/chick2'],
    'entity.triceratops.ambient': [f'triceratops/ambient{i}' for i in range(1, 4)],
    'entity.triceratops.bellow': ['triceratops/bellow1', 'triceratops/bellow2'],
    'entity.triceratops.snort': [('triceratops/snort1', 1.0), ('triceratops/snort2', 1.0), ('triceratops/snort1', 1.1)],
    'entity.triceratops.attack': ['triceratops/attack1', 'triceratops/attack2'],
    'entity.triceratops.hurt': [('triceratops/hurt1', 1.0), ('triceratops/hurt1', 0.9), ('triceratops/hurt1', 1.1)],
    'entity.triceratops.death': ['triceratops/death1'],
    'entity.triceratops.calf': ['triceratops/calf1', 'triceratops/calf2'],
    'entity.triceratops.sick': [('triceratops/sick1', 1.0), ('triceratops/sick1', 0.92)],
    'entity.therizinosaurus.ambient': [f'therizinosaurus/ambient{i}' for i in range(1, 4)],
    'entity.therizinosaurus.roar': [('therizinosaurus/roar1', 1.0), ('therizinosaurus/roar1', 0.94)],
    'entity.therizinosaurus.threat': ['therizinosaurus/threat1', 'therizinosaurus/threat2'],
    'entity.therizinosaurus.attack': ['therizinosaurus/attack1', 'therizinosaurus/attack2'],
    'entity.therizinosaurus.hurt': [('therizinosaurus/hurt1', 1.0), ('therizinosaurus/hurt1', 0.9), ('therizinosaurus/hurt1', 1.1)],
    'entity.therizinosaurus.death': ['therizinosaurus/death1'],
    'entity.therizinosaurus.calf': ['therizinosaurus/calf1', 'therizinosaurus/calf2'],
    'entity.gallimimus.ambient': [('gallimimus/ambient1', 1.0), ('gallimimus/ambient2', 1.0), ('gallimimus/ambient1', 0.92),
                                  ('gallimimus/ambient2', 1.08)],
    'entity.gallimimus.call': [('gallimimus/call1', 1.0), ('gallimimus/call2', 1.0), ('gallimimus/call1', 1.1)],
    'entity.gallimimus.attack': [('gallimimus/attack1', 1.0), ('gallimimus/attack1', 0.92)],
    'entity.gallimimus.hurt': ['gallimimus/hurt1', 'gallimimus/hurt2'],
    'entity.gallimimus.death': ['gallimimus/death1', 'gallimimus/death2'],
    'entity.gallimimus.chick': ['gallimimus/chick1', 'gallimimus/chick2'],
    'entity.pachycephalosaurus.ambient': ['pachycephalosaurus/ambient1', 'pachycephalosaurus/ambient2',
                                          ('pachycephalosaurus/ambient1', 0.94)],
    'entity.pachycephalosaurus.call': ['pachycephalosaurus/call1', 'pachycephalosaurus/call2'],
    'entity.pachycephalosaurus.threat': ['pachycephalosaurus/threat1', 'pachycephalosaurus/threat2', ('pachycephalosaurus/threat1', 0.92)],
    'entity.pachycephalosaurus.attack': ['pachycephalosaurus/attack1', 'pachycephalosaurus/attack2'],
    'entity.pachycephalosaurus.hurt': [('pachycephalosaurus/hurt1', 1.0), ('pachycephalosaurus/hurt1', 0.9), ('pachycephalosaurus/hurt1', 1.1)],
    'entity.pachycephalosaurus.death': ['pachycephalosaurus/death1'],
    'entity.pachycephalosaurus.calf': ['pachycephalosaurus/calf1', 'pachycephalosaurus/calf2'],
    'entity.pachycephalosaurus.ram': [('pachycephalosaurus/ram1', 1.0), ('pachycephalosaurus/ram2', 1.0), ('pachycephalosaurus/ram1', 1.12)],
    'entity.stegosaurus.ambient': ['stegosaurus/ambient1', 'stegosaurus/ambient2', ('stegosaurus/ambient1', 0.94)],
    'entity.stegosaurus.bellow': ['stegosaurus/bellow1', 'stegosaurus/bellow2'],
    'entity.stegosaurus.alarm': ['stegosaurus/alarm1', 'stegosaurus/alarm2'],
    'entity.stegosaurus.attack': ['stegosaurus/attack1', 'stegosaurus/attack2'],
    'entity.stegosaurus.hurt': ['stegosaurus/hurt1', 'stegosaurus/hurt2', ('stegosaurus/hurt1', 0.92)],
    'entity.stegosaurus.death': ['stegosaurus/death1', 'stegosaurus/death2'],
    'entity.stegosaurus.calf': ['stegosaurus/calf1', 'stegosaurus/calf2'],
    'entity.stegosaurus.sick': [('stegosaurus/sick1', 1.0), ('stegosaurus/sick1', 0.92)],
    'entity.styracosaurus.ambient': [f'styracosaurus/ambient{i}' for i in range(1, 6)],
    'entity.styracosaurus.bellow': ['styracosaurus/bellow1', 'styracosaurus/bellow2', 'styracosaurus/bellow3'],
    'entity.styracosaurus.threat': ['styracosaurus/threat1', 'styracosaurus/threat2', ('styracosaurus/threat1', 0.94)],
    'entity.styracosaurus.attack': ['styracosaurus/attack1', 'styracosaurus/attack2'],
    'entity.styracosaurus.hurt': ['styracosaurus/hurt1', 'styracosaurus/hurt2'],
    'entity.styracosaurus.death': [f'styracosaurus/death{i}' for i in range(1, 4)],
    'entity.styracosaurus.calf': ['styracosaurus/calf1', 'styracosaurus/calf2'],
    'entity.sinoceratops.ambient': [f'sinoceratops/ambient{i}' for i in range(1, 5)],
    'entity.sinoceratops.bellow': ['sinoceratops/bellow1', 'sinoceratops/bellow2'],
    'entity.sinoceratops.mate': ['sinoceratops/mate1', ('sinoceratops/mate1', 0.95)],
    'entity.sinoceratops.threat': ['sinoceratops/threat1', ('sinoceratops/threat1', 0.94), ('sinoceratops/threat1', 1.06)],
    'entity.sinoceratops.attack': ['sinoceratops/attack1', 'sinoceratops/attack2'],
    'entity.sinoceratops.hurt': ['sinoceratops/hurt1', 'sinoceratops/hurt2'],
    'entity.sinoceratops.death': ['sinoceratops/death1', ('sinoceratops/death1', 0.94)],
    'entity.sinoceratops.calf': ['sinoceratops/calf1', 'sinoceratops/calf2'],
    'entity.sinoceratops.lick': ['sinoceratops/lick1', 'sinoceratops/lick2'],
    'entity.ankylosaurus.ambient': [f'ankylosaurus/ambient{i}' for i in range(1, 5)],
    'entity.ankylosaurus.call': ['ankylosaurus/call1', 'ankylosaurus/call2'],
    'entity.ankylosaurus.threat': ['ankylosaurus/threat1', 'ankylosaurus/threat2'],
    'entity.ankylosaurus.attack': ['ankylosaurus/attack1', 'ankylosaurus/attack2'],
    'entity.ankylosaurus.hurt': [f'ankylosaurus/hurt{i}' for i in range(1, 4)],
    'entity.ankylosaurus.death': ['ankylosaurus/death1', ('ankylosaurus/death1', 0.92)],
    'entity.ankylosaurus.calf': ['ankylosaurus/calf1', 'ankylosaurus/calf2'],
    'entity.parasaurolophus.ambient': ['parasaurolophus/ambient1', 'parasaurolophus/ambient2', ('parasaurolophus/ambient1', 0.94)],
    'entity.parasaurolophus.call': ['parasaurolophus/call1', 'parasaurolophus/call2', ('parasaurolophus/call1', 1.06)],
    'entity.parasaurolophus.alarm': ['parasaurolophus/alarm1', ('parasaurolophus/alarm1', 0.95), 'parasaurolophus/alarm2'],
    'entity.parasaurolophus.attack': [('parasaurolophus/attack1', 1.0), ('parasaurolophus/attack1', 1.1)],
    'entity.parasaurolophus.hurt': [('parasaurolophus/hurt1', 1.0), ('parasaurolophus/hurt1', 0.9), ('parasaurolophus/hurt1', 1.1)],
    'entity.parasaurolophus.death': ['parasaurolophus/death1'],
    'entity.parasaurolophus.calf': ['parasaurolophus/calf1', 'parasaurolophus/calf2'],
    'entity.corythosaurus.ambient': ['corythosaurus/ambient1', 'corythosaurus/ambient3', 'corythosaurus/ambient4', ('corythosaurus/ambient1', 0.94)],
    'entity.corythosaurus.call': ['corythosaurus/call1', 'corythosaurus/call2', ('corythosaurus/call1', 0.95)],
    'entity.corythosaurus.alarm': ['corythosaurus/alarm1', ('corythosaurus/alarm1', 0.95), 'corythosaurus/alarm2'],
    'entity.corythosaurus.display': ['corythosaurus/display1', 'corythosaurus/display2'],
    'entity.corythosaurus.attack': [('corythosaurus/attack1', 1.0), ('corythosaurus/attack1', 1.1)],
    'entity.corythosaurus.hurt': ['corythosaurus/hurt1', 'corythosaurus/hurt2', ('corythosaurus/hurt1', 0.9)],
    'entity.corythosaurus.death': ['corythosaurus/death1', 'corythosaurus/death2'],
    'entity.corythosaurus.calf': ['corythosaurus/calf1', 'corythosaurus/calf2'],
    'entity.edmontosaurus.ambient': [f'edmontosaurus/ambient{i}' for i in range(1, 5)],
    'entity.edmontosaurus.call': ['edmontosaurus/call1', 'edmontosaurus/call2', ('edmontosaurus/call1', 0.94)],
    'entity.edmontosaurus.alarm': ['edmontosaurus/alarm1', ('edmontosaurus/alarm1', 0.94), ('edmontosaurus/alarm1', 1.06)],
    'entity.edmontosaurus.bellow': ['edmontosaurus/bellow1', 'edmontosaurus/bellow2', ('edmontosaurus/bellow1', 0.94)],
    'entity.edmontosaurus.attack': [('edmontosaurus/attack1', 1.0), ('edmontosaurus/attack1', 1.1)],
    'entity.edmontosaurus.hurt': ['edmontosaurus/hurt1', 'edmontosaurus/hurt2', ('edmontosaurus/hurt1', 0.9)],
    'entity.edmontosaurus.death': ['edmontosaurus/death1', 'edmontosaurus/death2', 'edmontosaurus/death3'],
    'entity.edmontosaurus.calf': ['edmontosaurus/calf1', 'edmontosaurus/calf2'],
    'entity.lambeosaurus.ambient': [f'lambeosaurus/ambient{i}' for i in range(1, 6)],
    'entity.lambeosaurus.call': ['lambeosaurus/call1', 'lambeosaurus/call2', ('lambeosaurus/call1', 0.95)],
    'entity.lambeosaurus.alarm': ['lambeosaurus/alarm1', ('lambeosaurus/alarm1', 0.95)],
    'entity.lambeosaurus.threat': ['lambeosaurus/threat1', 'lambeosaurus/threat2', ('lambeosaurus/threat1', 1.06)],
    'entity.lambeosaurus.attack': [('lambeosaurus/attack1', 1.0), ('lambeosaurus/attack1', 1.1)],
    'entity.lambeosaurus.hurt': [f'lambeosaurus/hurt{i}' for i in range(1, 5)],
    'entity.lambeosaurus.death': ['lambeosaurus/death1', 'lambeosaurus/death2', 'lambeosaurus/death3'],
    'entity.lambeosaurus.calf': ['lambeosaurus/calf1', 'lambeosaurus/calf2'],
    'entity.brachiosaurus.ambient': [f'brachiosaurus/ambient{i}' for i in range(1, 5)],
    'entity.brachiosaurus.call': ['brachiosaurus/call1', 'brachiosaurus/call2', 'brachiosaurus/call3'],
    'entity.brachiosaurus.rumble': ['brachiosaurus/rumble1', 'brachiosaurus/rumble2'],
    'entity.brachiosaurus.calf': ['brachiosaurus/calf1', 'brachiosaurus/calf2'],
    'entity.brachiosaurus.attack': ['brachiosaurus/attack1', 'brachiosaurus/attack2'],
    'entity.brachiosaurus.hurt': ['brachiosaurus/hurt1', 'brachiosaurus/hurt2', ('brachiosaurus/hurt1', 0.9)],
    'entity.brachiosaurus.death': ['brachiosaurus/death1', 'brachiosaurus/death2'],
    'entity.brachiosaurus.sneeze': ['brachiosaurus/sneeze1', 'brachiosaurus/sneeze2'],
    'entity.diplodocus.ambient': [f'diplodocus/ambient{i}' for i in range(1, 5)],
    'entity.diplodocus.call': ['diplodocus/call1', 'diplodocus/call2', 'diplodocus/call3'],
    'entity.diplodocus.rumble': ['diplodocus/rumble1', 'diplodocus/rumble2'],
    'entity.diplodocus.calf': ['diplodocus/calf1', 'diplodocus/calf2'],
    'entity.diplodocus.attack': ['diplodocus/attack1', 'diplodocus/attack2'],
    'entity.diplodocus.hurt': ['diplodocus/hurt1', ('diplodocus/hurt1', 0.9), ('diplodocus/hurt1', 1.08)],
    'entity.diplodocus.death': ['diplodocus/death1', ('diplodocus/death1', 0.92)],
    'entity.diplodocus.sneeze': ['diplodocus/sneeze1', 'diplodocus/sneeze2'],
    'entity.ankylodocus.ambient': [f'ankylodocus/ambient{i}' for i in range(1, 4)],
    'entity.ankylodocus.call': ['ankylodocus/call1', 'ankylodocus/call2', ('ankylodocus/call1', 0.92)],
    'entity.ankylodocus.threat': ['ankylodocus/threat1', 'ankylodocus/threat2'],
    'entity.ankylodocus.rumble': ['ankylodocus/rumble1', 'ankylodocus/rumble2'],
    'entity.ankylodocus.calf': ['ankylodocus/calf1', 'ankylodocus/calf2'],
    'entity.ankylodocus.attack': ['ankylodocus/attack1', 'ankylodocus/attack2'],
    'entity.ankylodocus.hurt': ['ankylodocus/hurt1', ('ankylodocus/hurt1', 0.9), ('ankylodocus/hurt1', 1.08)],
    'entity.ankylodocus.death': ['ankylodocus/death1', ('ankylodocus/death1', 0.92)],
    'entity.ankylodocus.sneeze': ['ankylodocus/sneeze1', 'ankylodocus/sneeze2'],
    'entity.mamenchisaurus.ambient': [f'mamenchisaurus/ambient{i}' for i in range(1, 5)],
    'entity.mamenchisaurus.call': ['mamenchisaurus/call1', 'mamenchisaurus/call2', 'mamenchisaurus/call3'],
    'entity.mamenchisaurus.alarm': ['mamenchisaurus/alarm1', 'mamenchisaurus/alarm2'],
    'entity.mamenchisaurus.rumble': ['mamenchisaurus/rumble1', 'mamenchisaurus/rumble2'],
    'entity.mamenchisaurus.calf': ['mamenchisaurus/calf1', 'mamenchisaurus/calf2'],
    'entity.mamenchisaurus.attack': ['mamenchisaurus/attack1', 'mamenchisaurus/attack2'],
    'entity.mamenchisaurus.hurt': ['mamenchisaurus/hurt1', 'mamenchisaurus/hurt2', ('mamenchisaurus/hurt1', 0.9)],
    'entity.mamenchisaurus.death': ['mamenchisaurus/death1', 'mamenchisaurus/death2'],
    'entity.mamenchisaurus.sneeze': ['mamenchisaurus/sneeze1', 'mamenchisaurus/sneeze2'],
    'entity.apatosaurus.ambient': [f'apatosaurus/ambient{i}' for i in range(1, 6)],
    'entity.apatosaurus.call': ['apatosaurus/call1', 'apatosaurus/call2', 'apatosaurus/call3'],
    'entity.apatosaurus.rumble': ['apatosaurus/rumble1', 'apatosaurus/rumble2'],
    'entity.apatosaurus.mourn': ['apatosaurus/mourn1', 'apatosaurus/mourn2'],
    'entity.apatosaurus.threat': ['apatosaurus/threat1', 'apatosaurus/threat2'],
    'entity.apatosaurus.attack': ['apatosaurus/attack1', 'apatosaurus/attack2'],
    'entity.apatosaurus.hurt': [f'apatosaurus/hurt{i}' for i in range(1, 4)],
    'entity.apatosaurus.death': ['apatosaurus/death1', ('apatosaurus/death1', 0.92)],
    'entity.apatosaurus.calf': ['apatosaurus/calf1', 'apatosaurus/calf2'],
    'entity.camarasaurus.ambient': [f'camarasaurus/ambient{i}' for i in range(1, 6)],
    'entity.camarasaurus.call': ['camarasaurus/call1', 'camarasaurus/call2', 'camarasaurus/call3'],
    'entity.camarasaurus.contact': ['camarasaurus/contact1', 'camarasaurus/contact2', ('camarasaurus/contact1', 0.92)],
    'entity.camarasaurus.rumble': ['camarasaurus/rumble1', 'camarasaurus/rumble2'],
    'entity.camarasaurus.threat': ['camarasaurus/threat1', 'camarasaurus/threat2'],
    'entity.camarasaurus.attack': ['camarasaurus/attack1', 'camarasaurus/attack2'],
    'entity.camarasaurus.hurt': ['camarasaurus/hurt1', ('camarasaurus/hurt1', 0.9), ('camarasaurus/hurt1', 1.08)],
    'entity.camarasaurus.death': ['camarasaurus/death1', ('camarasaurus/death1', 0.92)],
    'entity.camarasaurus.calf': ['camarasaurus/calf1', 'camarasaurus/calf2'],
    'entity.nigersaurus.ambient': [f'nigersaurus/ambient{i}' for i in range(1, 4)],
    'entity.nigersaurus.call': ['nigersaurus/call1', 'nigersaurus/call2', 'nigersaurus/call3'],
    'entity.nigersaurus.rumble': ['nigersaurus/rumble1', 'nigersaurus/rumble2'],
    'entity.nigersaurus.threat': ['nigersaurus/threat1', 'nigersaurus/threat2'],
    'entity.nigersaurus.attack': ['nigersaurus/attack1', 'nigersaurus/attack2'],
    'entity.nigersaurus.hurt': ['nigersaurus/hurt1', ('nigersaurus/hurt1', 0.9), ('nigersaurus/hurt1', 1.08)],
    'entity.nigersaurus.death': ['nigersaurus/death1', ('nigersaurus/death1', 0.92)],
    'entity.nigersaurus.calf': ['nigersaurus/calf1', 'nigersaurus/calf2'],
    'entity.nigersaurus.snort': ['nigersaurus/snort1', 'nigersaurus/snort2'],
    'entity.dreadnoughtus.ambient': [f'dreadnoughtus/ambient{i}' for i in range(1, 5)],
    'entity.dreadnoughtus.call': ['dreadnoughtus/call1', 'dreadnoughtus/call2', 'dreadnoughtus/call3'],
    'entity.dreadnoughtus.display': ['dreadnoughtus/display1', 'dreadnoughtus/display2'],
    'entity.dreadnoughtus.threat': ['dreadnoughtus/threat1', 'dreadnoughtus/threat2'],
    'entity.dreadnoughtus.rumble': ['dreadnoughtus/rumble1', 'dreadnoughtus/rumble2'],
    'entity.dreadnoughtus.calf': ['dreadnoughtus/calf1', 'dreadnoughtus/calf2'],
    'entity.dreadnoughtus.attack': ['dreadnoughtus/attack1', 'dreadnoughtus/attack2'],
    'entity.dreadnoughtus.hurt': ['dreadnoughtus/hurt1', 'dreadnoughtus/hurt2', 'dreadnoughtus/hurt3'],
    'entity.dreadnoughtus.death': ['dreadnoughtus/death1', ('dreadnoughtus/death1', 0.92)],
    'entity.dreadnoughtus.sneeze': ['dreadnoughtus/sneeze1', 'dreadnoughtus/sneeze2'],
    'entity.dimetrodon.ambient': ['dimetrodon/ambient1', 'dimetrodon/ambient2', ('dimetrodon/ambient1', 0.95)],
    'entity.dimetrodon.roar': ['dimetrodon/roar1', 'dimetrodon/roar2'],
    'entity.dimetrodon.threat': ['dimetrodon/threat1', 'dimetrodon/threat2', ('dimetrodon/threat1', 0.94)],
    'entity.dimetrodon.attack': ['dimetrodon/attack1', 'dimetrodon/attack2'],
    'entity.dimetrodon.hurt': ['dimetrodon/hurt1', 'dimetrodon/hurt2'],
    'entity.dimetrodon.death': ['dimetrodon/death1', ('dimetrodon/death1', 0.94)],
    'entity.dimetrodon.call': [('dimetrodon/call1', 1.0), ('dimetrodon/call1', 0.9)],
    'entity.dimetrodon.baby': ['dimetrodon/baby1', 'dimetrodon/baby2'],
    'entity.dimetrodon.bask': [('dimetrodon/bask1', 1.0), ('dimetrodon/bask1', 0.94)],
    'entity.spinoraptor.ambient': [f'spinoraptor/ambient{i}' for i in range(1, 8)],
    'entity.spinoraptor.call': ['spinoraptor/call1', 'spinoraptor/call2', ('spinoraptor/call1', 1.08)],
    'entity.spinoraptor.roar': ['spinoraptor/roar1', 'spinoraptor/roar2', 'spinoraptor/roar3'],
    'entity.spinoraptor.threat': ['spinoraptor/threat1', 'spinoraptor/threat2', 'spinoraptor/threat3'],
    'entity.spinoraptor.attack': ['spinoraptor/attack1', 'spinoraptor/attack2', 'spinoraptor/attack3'],
    'entity.spinoraptor.hurt': ['spinoraptor/hurt1', 'spinoraptor/hurt2', ('spinoraptor/hurt1', 1.08)],
    'entity.spinoraptor.death': ['spinoraptor/death1', ('spinoraptor/death1', 0.94)],
    'entity.spinoraptor.breath': [f'spinoraptor/breath{i}' for i in range(1, 4)],
    'entity.spinoraptor.chirp': ['spinoraptor/chirp1', 'spinoraptor/chirp2'],
}
# events this script adds to sounds.json when they are not there yet: event -> attenuation distance
NEW_EVENTS = {
    'entity.baryonyx.ambient': 32, 'entity.baryonyx.roar': 64, 'entity.baryonyx.call': 64, 'entity.baryonyx.threat': 32,
    'entity.baryonyx.attack': 32, 'entity.baryonyx.hurt': 32, 'entity.baryonyx.death': 48, 'entity.baryonyx.step': 32,
}
NEW_EVENTS.update({
    'entity.carnotaurus.ambient': 40, 'entity.carnotaurus.roar': 96, 'entity.carnotaurus.call': 80,
    'entity.carnotaurus.snarl': 40, 'entity.carnotaurus.attack': 40, 'entity.carnotaurus.hurt': 40,
    'entity.carnotaurus.death': 56, 'entity.carnotaurus.breath': 10, 'entity.carnotaurus.step': 32,
})
NEW_EVENTS.update({
    'entity.allosaurus.ambient': 40, 'entity.allosaurus.roar': 96, 'entity.allosaurus.call': 96,
    'entity.allosaurus.threat': 40, 'entity.allosaurus.attack': 40, 'entity.allosaurus.hurt': 40,
    'entity.allosaurus.death': 56, 'entity.allosaurus.step': 32,
})
NEW_EVENTS.update({
    'entity.ceratosaurus.ambient': 40, 'entity.ceratosaurus.roar': 96, 'entity.ceratosaurus.call': 80,
    'entity.ceratosaurus.threat': 40, 'entity.ceratosaurus.attack': 40, 'entity.ceratosaurus.hurt': 40,
    'entity.ceratosaurus.death': 56, 'entity.ceratosaurus.breath': 12, 'entity.ceratosaurus.step': 32,
})
NEW_EVENTS.update({
    'entity.smilodon.ambient': 24, 'entity.smilodon.roar': 96, 'entity.smilodon.growl': 24, 'entity.smilodon.call': 64,
    'entity.smilodon.attack': 24, 'entity.smilodon.hurt': 32, 'entity.smilodon.death': 40, 'entity.smilodon.breath': 12,
    'entity.smilodon.cub': 16, 'entity.smilodon.step': 12, 'entity.smilodon.step_run': 16,
})
NEW_EVENTS.update({
    'entity.herrerasaurus.ambient': 32, 'entity.herrerasaurus.roar': 80, 'entity.herrerasaurus.call': 96,
    'entity.herrerasaurus.threat': 32, 'entity.herrerasaurus.attack': 32, 'entity.herrerasaurus.hurt': 32,
    'entity.herrerasaurus.death': 48, 'entity.herrerasaurus.step': 16, 'entity.herrerasaurus.step_run': 24,
})
NEW_EVENTS.update({
    'entity.suchomimus.ambient': 32, 'entity.suchomimus.roar': 80, 'entity.suchomimus.call': 64,
    'entity.suchomimus.threat': 32, 'entity.suchomimus.attack': 32, 'entity.suchomimus.hurt': 40,
    'entity.suchomimus.death': 56, 'entity.suchomimus.step': 32,
})
NEW_EVENTS.update({
    'entity.quetzalcoatlus.ambient': 40, 'entity.quetzalcoatlus.call': 128, 'entity.quetzalcoatlus.threat': 64,
    'entity.quetzalcoatlus.attack': 32, 'entity.quetzalcoatlus.hurt': 40, 'entity.quetzalcoatlus.death': 64,
    'entity.quetzalcoatlus.chick': 16,
})
NEW_EVENTS.update({
    'entity.pteranodon.ambient': 32, 'entity.pteranodon.call': 80, 'entity.pteranodon.attack': 24,
    'entity.pteranodon.hurt': 32, 'entity.pteranodon.death': 48, 'entity.pteranodon.chick': 16,
})
# events that are new in sounds.json: how far they carry (attenuation distance) - the subtitle is
# subtitles.prehistoricreborn.<species>.<name> (written to the lang file by tools/lab_art/data.py)
NEW_EVENTS.update({
    'entity.therizinosaurus.ambient': 32, 'entity.therizinosaurus.roar': 96, 'entity.therizinosaurus.threat': 48,
    'entity.therizinosaurus.attack': 32, 'entity.therizinosaurus.hurt': 40, 'entity.therizinosaurus.death': 56,
    'entity.therizinosaurus.calf': 16, 'entity.therizinosaurus.step': 32,
})
NEW_EVENTS.update({
    'entity.gallimimus.ambient': 24, 'entity.gallimimus.call': 64, 'entity.gallimimus.attack': 16,
    'entity.gallimimus.hurt': 32, 'entity.gallimimus.death': 40, 'entity.gallimimus.chick': 16,
    'entity.gallimimus.step': 16, 'entity.gallimimus.step_run': 24,
})
NEW_EVENTS.update({
    'entity.triceratops.ambient': 32, 'entity.triceratops.bellow': 96, 'entity.triceratops.snort': 32,
    'entity.triceratops.attack': 32, 'entity.triceratops.hurt': 40, 'entity.triceratops.death': 56,
    'entity.triceratops.calf': 16, 'entity.triceratops.sick': 16, 'entity.triceratops.step': 32,
})

NEW_EVENTS.update({
    'entity.brachiosaurus.ambient': 64, 'entity.brachiosaurus.call': 160, 'entity.brachiosaurus.rumble': 32,
    'entity.brachiosaurus.calf': 16, 'entity.brachiosaurus.attack': 40, 'entity.brachiosaurus.hurt': 48,
    'entity.brachiosaurus.death': 80, 'entity.brachiosaurus.sneeze': 24, 'entity.brachiosaurus.step': 48,
})
NEW_EVENTS.update({
    'entity.mamenchisaurus.ambient': 56, 'entity.mamenchisaurus.call': 144, 'entity.mamenchisaurus.alarm': 112,
    'entity.mamenchisaurus.rumble': 32, 'entity.mamenchisaurus.calf': 16, 'entity.mamenchisaurus.attack': 40,
    'entity.mamenchisaurus.hurt': 48, 'entity.mamenchisaurus.death': 72, 'entity.mamenchisaurus.sneeze': 24,
    'entity.mamenchisaurus.step': 40,
})
NEW_EVENTS.update({
    'entity.ankylodocus.ambient': 56, 'entity.ankylodocus.call': 144, 'entity.ankylodocus.threat': 64,
    'entity.ankylodocus.rumble': 32, 'entity.ankylodocus.calf': 16, 'entity.ankylodocus.attack': 48,
    'entity.ankylodocus.hurt': 48, 'entity.ankylodocus.death': 72, 'entity.ankylodocus.sneeze': 24,
    'entity.ankylodocus.step': 48,
})
NEW_EVENTS.update({
    'entity.diplodocus.ambient': 56, 'entity.diplodocus.call': 144, 'entity.diplodocus.rumble': 32,
    'entity.diplodocus.calf': 16, 'entity.diplodocus.attack': 40, 'entity.diplodocus.hurt': 48,
    'entity.diplodocus.death': 72, 'entity.diplodocus.sneeze': 24, 'entity.diplodocus.step': 40,
})
NEW_EVENTS.update({
    'entity.pachycephalosaurus.ambient': 24, 'entity.pachycephalosaurus.call': 64, 'entity.pachycephalosaurus.threat': 32,
    'entity.pachycephalosaurus.attack': 24, 'entity.pachycephalosaurus.hurt': 32, 'entity.pachycephalosaurus.death': 48,
    'entity.pachycephalosaurus.calf': 16, 'entity.pachycephalosaurus.ram': 48, 'entity.pachycephalosaurus.step': 24,
})
NEW_EVENTS.update({
    'entity.stegosaurus.ambient': 32, 'entity.stegosaurus.bellow': 96, 'entity.stegosaurus.alarm': 48,
    'entity.stegosaurus.attack': 32, 'entity.stegosaurus.hurt': 40, 'entity.stegosaurus.death': 56,
    'entity.stegosaurus.calf': 16, 'entity.stegosaurus.sick': 16, 'entity.stegosaurus.step': 32,
})
NEW_EVENTS.update({
    'entity.sinoceratops.ambient': 32, 'entity.sinoceratops.bellow': 96, 'entity.sinoceratops.mate': 64,
    'entity.sinoceratops.threat': 40, 'entity.sinoceratops.attack': 32, 'entity.sinoceratops.hurt': 40,
    'entity.sinoceratops.death': 56, 'entity.sinoceratops.calf': 16, 'entity.sinoceratops.lick': 12,
    'entity.sinoceratops.step': 32,
})
NEW_EVENTS.update({
    'entity.styracosaurus.ambient': 32, 'entity.styracosaurus.bellow': 96, 'entity.styracosaurus.threat': 40,
    'entity.styracosaurus.attack': 32, 'entity.styracosaurus.hurt': 40, 'entity.styracosaurus.death': 56,
    'entity.styracosaurus.calf': 16, 'entity.styracosaurus.step': 32,
})
NEW_EVENTS.update({
    'entity.ankylosaurus.ambient': 32, 'entity.ankylosaurus.call': 96, 'entity.ankylosaurus.threat': 40,
    'entity.ankylosaurus.attack': 32, 'entity.ankylosaurus.hurt': 40, 'entity.ankylosaurus.death': 56,
    'entity.ankylosaurus.calf': 16, 'entity.ankylosaurus.step': 32,
})
NEW_EVENTS.update({
    'entity.parasaurolophus.ambient': 32, 'entity.parasaurolophus.call': 96, 'entity.parasaurolophus.alarm': 192,
    'entity.parasaurolophus.attack': 32, 'entity.parasaurolophus.hurt': 40, 'entity.parasaurolophus.death': 56,
    'entity.parasaurolophus.calf': 16, 'entity.parasaurolophus.step': 32,
})
NEW_EVENTS.update({
    'entity.corythosaurus.ambient': 32, 'entity.corythosaurus.call': 128, 'entity.corythosaurus.alarm': 192,
    'entity.corythosaurus.display': 96, 'entity.corythosaurus.attack': 32, 'entity.corythosaurus.hurt': 40,
    'entity.corythosaurus.death': 56, 'entity.corythosaurus.calf': 16, 'entity.corythosaurus.step': 32,
})
NEW_EVENTS.update({
    'entity.edmontosaurus.ambient': 32, 'entity.edmontosaurus.call': 128, 'entity.edmontosaurus.alarm': 192,
    'entity.edmontosaurus.bellow': 128, 'entity.edmontosaurus.attack': 32, 'entity.edmontosaurus.hurt': 40,
    'entity.edmontosaurus.death': 56, 'entity.edmontosaurus.calf': 16, 'entity.edmontosaurus.step': 32,
})
NEW_EVENTS.update({
    'entity.lambeosaurus.ambient': 32, 'entity.lambeosaurus.call': 128, 'entity.lambeosaurus.alarm': 192,
    'entity.lambeosaurus.threat': 64, 'entity.lambeosaurus.attack': 32, 'entity.lambeosaurus.hurt': 40,
    'entity.lambeosaurus.death': 56, 'entity.lambeosaurus.calf': 16, 'entity.lambeosaurus.step': 32,
})
NEW_EVENTS.update({
    'entity.giganotosaurus.roar': 128, 'entity.giganotosaurus.ambient': 48, 'entity.giganotosaurus.threat': 64,
    'entity.giganotosaurus.rumble': 40, 'entity.giganotosaurus.attack': 32, 'entity.giganotosaurus.hurt': 48,
    'entity.giganotosaurus.death': 80, 'entity.giganotosaurus.chirp': 16, 'entity.giganotosaurus.step': 40,
})

NEW_EVENTS.update({
    'entity.apatosaurus.ambient': 64, 'entity.apatosaurus.call': 160, 'entity.apatosaurus.rumble': 32,
    'entity.apatosaurus.mourn': 64, 'entity.apatosaurus.threat': 64, 'entity.apatosaurus.attack': 40,
    'entity.apatosaurus.hurt': 48, 'entity.apatosaurus.death': 80, 'entity.apatosaurus.calf': 16,
    'entity.apatosaurus.step': 48,
})

NEW_EVENTS.update({
    'entity.dreadnoughtus.ambient': 64, 'entity.dreadnoughtus.call': 176, 'entity.dreadnoughtus.display': 128,
    'entity.dreadnoughtus.threat': 96, 'entity.dreadnoughtus.rumble': 40, 'entity.dreadnoughtus.calf': 16,
    'entity.dreadnoughtus.attack': 48, 'entity.dreadnoughtus.hurt': 56, 'entity.dreadnoughtus.death': 96,
    'entity.dreadnoughtus.sneeze': 24, 'entity.dreadnoughtus.step': 64,
})

NEW_EVENTS.update({
    'entity.camarasaurus.ambient': 64, 'entity.camarasaurus.call': 160, 'entity.camarasaurus.contact': 96,
    'entity.camarasaurus.rumble': 32, 'entity.camarasaurus.threat': 64, 'entity.camarasaurus.attack': 40,
    'entity.camarasaurus.hurt': 48, 'entity.camarasaurus.death': 80, 'entity.camarasaurus.calf': 16,
    'entity.camarasaurus.step': 48,
})

NEW_EVENTS.update({
    'entity.nigersaurus.ambient': 40, 'entity.nigersaurus.call': 112, 'entity.nigersaurus.rumble': 24,
    'entity.nigersaurus.threat': 48, 'entity.nigersaurus.attack': 32, 'entity.nigersaurus.hurt': 40,
    'entity.nigersaurus.death': 64, 'entity.nigersaurus.calf': 16, 'entity.nigersaurus.snort': 20,
    'entity.nigersaurus.step': 32,
})

NEW_EVENTS.update({
    'entity.compsognathus.ambient': 16, 'entity.compsognathus.call': 32, 'entity.compsognathus.alarm': 32,
    'entity.compsognathus.threat': 16, 'entity.compsognathus.attack': 16, 'entity.compsognathus.hurt': 16,
    'entity.compsognathus.death': 16,
})

NEW_EVENTS.update({
    'entity.hypsilophodon.ambient': 16, 'entity.hypsilophodon.call': 32, 'entity.hypsilophodon.alarm': 32,
    'entity.hypsilophodon.threat': 16, 'entity.hypsilophodon.attack': 16, 'entity.hypsilophodon.hurt': 16,
    'entity.hypsilophodon.death': 16,
})

NEW_EVENTS.update({
    'entity.microraptor.ambient': 16, 'entity.microraptor.call': 32, 'entity.microraptor.alarm': 32,
    'entity.microraptor.threat': 16, 'entity.microraptor.attack': 16, 'entity.microraptor.hurt': 16,
    'entity.microraptor.death': 16,
})

NEW_EVENTS.update({
    'entity.protoceratops.ambient': 16, 'entity.protoceratops.call': 32, 'entity.protoceratops.alarm': 32,
    'entity.protoceratops.threat': 24, 'entity.protoceratops.attack': 16, 'entity.protoceratops.hurt': 16,
    'entity.protoceratops.death': 24, 'entity.protoceratops.chick': 12,
})

NEW_EVENTS.update({
    'entity.microceratus.ambient': 16, 'entity.microceratus.call': 24, 'entity.microceratus.alarm': 32,
    'entity.microceratus.threat': 16, 'entity.microceratus.attack': 16, 'entity.microceratus.hurt': 16,
    'entity.microceratus.death': 16,
})

NEW_EVENTS.update({
    'entity.dimorphodon.ambient': 16, 'entity.dimorphodon.call': 48, 'entity.dimorphodon.threat': 24,
    'entity.dimorphodon.attack': 16, 'entity.dimorphodon.hurt': 16, 'entity.dimorphodon.death': 24,
    'entity.dimorphodon.chick': 12,
})

NEW_EVENTS.update({
    'entity.mosasaurus.ambient': 48, 'entity.mosasaurus.roar': 128, 'entity.mosasaurus.call': 128,
    'entity.mosasaurus.attack': 40, 'entity.mosasaurus.hurt': 48, 'entity.mosasaurus.death': 80,
    'entity.mosasaurus.chirp': 16, 'entity.mosasaurus.breath': 48,
})

NEW_EVENTS.update({
    'entity.dunkleosteus.ambient': 32, 'entity.dunkleosteus.threat': 64, 'entity.dunkleosteus.attack': 32,
    'entity.dunkleosteus.hurt': 32, 'entity.dunkleosteus.death': 48, 'entity.dunkleosteus.chirp': 12,
    'entity.dunkleosteus.gulp': 24,
})

NEW_EVENTS.update({
    'entity.dimetrodon.ambient': 24, 'entity.dimetrodon.roar': 64, 'entity.dimetrodon.threat': 32,
    'entity.dimetrodon.attack': 24, 'entity.dimetrodon.hurt': 32, 'entity.dimetrodon.death': 40,
    'entity.dimetrodon.call': 80, 'entity.dimetrodon.baby': 16, 'entity.dimetrodon.bask': 12,
    'entity.dimetrodon.step': 16, 'entity.dimetrodon.step_run': 20,
})

NEW_EVENTS.update({
    'entity.spinoraptor.ambient': 32, 'entity.spinoraptor.call': 72, 'entity.spinoraptor.roar': 96,
    'entity.spinoraptor.threat': 40, 'entity.spinoraptor.attack': 32, 'entity.spinoraptor.hurt': 40,
    'entity.spinoraptor.death': 48, 'entity.spinoraptor.breath': 12, 'entity.spinoraptor.chirp': 16,
    'entity.spinoraptor.step': 20, 'entity.spinoraptor.step_run': 24,
})

# Raphus rex (the DodoRex): the library's raphusrex folder has breathing, death, hurt and six calls ("living" 1-6; its six
# "roar" files are byte-identical copies of the six calls). Everything else is derived from those recordings only:
#  roar   - the three fullest calls (living 5, 1, 3) played lower (0.86-0.9): a deeper, bigger roar
#  call   - the territorial boom: calls 1 and 5 played much lower (0.7) through a low-pass (900 Hz)
#  threat - the feather display: calls 6 and 4 with a fast tremolo, the quaver of a rattling, puffed-up coat
#  growl  - calls 2 and 3 lower (0.72-0.75) and low-passed (1.5 kHz): a throaty rumble
#  attack - the beak snap: the sharp onset (the first ~half second) of call 4, the hurt cry and call 6, played higher
#  hurt   - the hurt cry (+ the same higher, in sounds.json) and the death cry's first second, higher, as a pained shriek
#  chirp  - a hatchling: call 4 and the hurt cry played much higher (1.75-1.8)
#  breath - the breathing recording (also played lower in sounds.json)
HEAVY_STEPS['raphus_rex'] = 0.9          # the T. rex's frame: deep, heavy footfalls (the shared stomp recordings)
_RX = 'raphusrex'
VOICE.update({
    ('raphus_rex', 'roar1'): (dino(_RX, 'living_5'), 0.86, ''),
    ('raphus_rex', 'roar2'): (dino(_RX, 'living_1'), 0.88, ''),
    ('raphus_rex', 'roar3'): (dino(_RX, 'living_3'), 0.9, ''),
    **{('raphus_rex', f'ambient{i}'): (dino(_RX, f'living_{n}'), 1.0, '') for i, n in enumerate((2, 4, 6, 1), 1)},
    ('raphus_rex', 'call1'): (dino(_RX, 'living_1'), 0.7, 'lowpass=f=900'),
    ('raphus_rex', 'call2'): (dino(_RX, 'living_5'), 0.7, 'lowpass=f=900'),
    ('raphus_rex', 'threat1'): (dino(_RX, 'living_6'), 0.95, 'tremolo=f=13:d=0.55'),
    ('raphus_rex', 'threat2'): (dino(_RX, 'living_4'), 1.0, 'tremolo=f=15:d=0.5'),
    ('raphus_rex', 'growl1'): (dino(_RX, 'living_2'), 0.72, 'lowpass=f=1500'),
    ('raphus_rex', 'growl2'): (dino(_RX, 'living_3'), 0.75, 'lowpass=f=1500'),
    ('raphus_rex', 'attack1'): (dino(_RX, 'living_4'), 1.25, 'atrim=0:0.55'),
    ('raphus_rex', 'attack2'): (dino(_RX, 'hurt_1'), 1.15, 'atrim=0:0.5'),
    ('raphus_rex', 'attack3'): (dino(_RX, 'living_6'), 1.3, 'atrim=0:0.45'),
    ('raphus_rex', 'hurt1'): (dino(_RX, 'hurt_1'), 1.0, ''),
    ('raphus_rex', 'hurt2'): (dino(_RX, 'death_1'), 1.25, 'atrim=0:0.9'),
    ('raphus_rex', 'death1'): (dino(_RX, 'death_1'), 1.0, ''),
    ('raphus_rex', 'chirp1'): (dino(_RX, 'living_4'), 1.75, ''),
    ('raphus_rex', 'chirp2'): (dino(_RX, 'hurt_1'), 1.8, ''),
    ('raphus_rex', 'breath1'): (dino(_RX, 'breathing_1'), 1.0, ''),
})
EVENTS.update({
    'entity.raphus_rex.roar': [f'raphus_rex/roar{i}' for i in range(1, 4)],
    'entity.raphus_rex.ambient': [f'raphus_rex/ambient{i}' for i in range(1, 5)],
    'entity.raphus_rex.call': ['raphus_rex/call1', 'raphus_rex/call2'],
    'entity.raphus_rex.threat': ['raphus_rex/threat1', 'raphus_rex/threat2'],
    'entity.raphus_rex.growl': ['raphus_rex/growl1', 'raphus_rex/growl2'],
    'entity.raphus_rex.attack': [f'raphus_rex/attack{i}' for i in range(1, 4)],
    'entity.raphus_rex.hurt': ['raphus_rex/hurt1', ('raphus_rex/hurt1', 1.1), 'raphus_rex/hurt2'],
    'entity.raphus_rex.death': ['raphus_rex/death1'],
    'entity.raphus_rex.chirp': ['raphus_rex/chirp1', 'raphus_rex/chirp2'],
    'entity.raphus_rex.breath': ['raphus_rex/breath1', ('raphus_rex/breath1', 0.88)],
})
NEW_EVENTS.update({
    'entity.raphus_rex.roar': 128, 'entity.raphus_rex.ambient': 48, 'entity.raphus_rex.call': 160,
    'entity.raphus_rex.threat': 64, 'entity.raphus_rex.growl': 40, 'entity.raphus_rex.attack': 32,
    'entity.raphus_rex.hurt': 48, 'entity.raphus_rex.death': 80, 'entity.raphus_rex.chirp': 16,
    'entity.raphus_rex.breath': 12, 'entity.raphus_rex.step': 40,
})

# Metriacanthosaurus: the library's metriacanthosaurus folder has a call ("calling"), three death cries, three hurt
# cries, four calls ("living" 1-4), two roars and a threat - none shared with another animal. Used whole: the roars, the
# calls (ambient), the territorial call, the threat, the hurt and death cries. Derived from those recordings only:
#  threat2 - call 3 played a little lower (0.92) with a slow tremolo: the rattling hiss of the ridge display
#  growl   - calls 2 and 1 played lower (0.8 / 0.84) and low-passed (1.2 kHz): the low growl of a stalker / a rival
#  attack  - the bite snarl: the sharp onset (~half a second) of roar 1, the threat and call 4, played higher
#  chirp   - a hatchling: call 4 and hurt cry 3 played much higher (1.7 / 1.75)
HEAVY_STEPS['metriacanthosaurus'] = 1.0     # between the Allosaurus (0.98) and the Ceratosaurus: the shared stomps
_MT = 'metriacanthosaurus'
VOICE.update({
    ('metriacanthosaurus', 'roar1'): (dino(_MT, 'roar_1'), 1.0, ''),
    ('metriacanthosaurus', 'roar2'): (dino(_MT, 'roar_2'), 1.0, ''),
    **{('metriacanthosaurus', f'ambient{i}'): (dino(_MT, f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('metriacanthosaurus', 'call1'): (dino(_MT, 'calling'), 1.0, ''),
    ('metriacanthosaurus', 'threat1'): (dino(_MT, 'threat'), 1.0, ''),
    ('metriacanthosaurus', 'threat2'): (dino(_MT, 'living_3'), 0.92, 'tremolo=f=9:d=0.45'),
    ('metriacanthosaurus', 'growl1'): (dino(_MT, 'living_2'), 0.8, 'lowpass=f=1200'),
    ('metriacanthosaurus', 'growl2'): (dino(_MT, 'living_1'), 0.84, 'lowpass=f=1200'),
    ('metriacanthosaurus', 'attack1'): (dino(_MT, 'roar_1'), 1.2, 'atrim=0:0.5'),
    ('metriacanthosaurus', 'attack2'): (dino(_MT, 'threat'), 1.15, 'atrim=0:0.45'),
    ('metriacanthosaurus', 'attack3'): (dino(_MT, 'living_4'), 1.1, 'atrim=0:0.5'),
    **{('metriacanthosaurus', f'hurt{i}'): (dino(_MT, f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    **{('metriacanthosaurus', f'death{i}'): (dino(_MT, f'death_{i}'), 1.0, '') for i in range(1, 4)},
    ('metriacanthosaurus', 'chirp1'): (dino(_MT, 'living_4'), 1.7, ''),
    ('metriacanthosaurus', 'chirp2'): (dino(_MT, 'hurt_3'), 1.75, ''),
})
EVENTS.update({
    'entity.metriacanthosaurus.roar': ['metriacanthosaurus/roar1', 'metriacanthosaurus/roar2', ('metriacanthosaurus/roar1', 0.94)],
    'entity.metriacanthosaurus.ambient': [f'metriacanthosaurus/ambient{i}' for i in range(1, 5)],
    'entity.metriacanthosaurus.call': ['metriacanthosaurus/call1', ('metriacanthosaurus/call1', 0.92)],
    'entity.metriacanthosaurus.threat': ['metriacanthosaurus/threat1', 'metriacanthosaurus/threat2'],
    'entity.metriacanthosaurus.growl': ['metriacanthosaurus/growl1', 'metriacanthosaurus/growl2'],
    'entity.metriacanthosaurus.attack': [f'metriacanthosaurus/attack{i}' for i in range(1, 4)],
    'entity.metriacanthosaurus.hurt': [f'metriacanthosaurus/hurt{i}' for i in range(1, 4)],
    'entity.metriacanthosaurus.death': [f'metriacanthosaurus/death{i}' for i in range(1, 4)],
    'entity.metriacanthosaurus.chirp': ['metriacanthosaurus/chirp1', 'metriacanthosaurus/chirp2'],
})
NEW_EVENTS.update({
    'entity.metriacanthosaurus.roar': 96, 'entity.metriacanthosaurus.ambient': 40, 'entity.metriacanthosaurus.call': 112,
    'entity.metriacanthosaurus.threat': 48, 'entity.metriacanthosaurus.growl': 32, 'entity.metriacanthosaurus.attack': 32,
    'entity.metriacanthosaurus.hurt': 40, 'entity.metriacanthosaurus.death': 56, 'entity.metriacanthosaurus.chirp': 16,
    'entity.metriacanthosaurus.step': 32,
})

# Proceratosaurus: the library's recordings (attack x2, death, hurt x3, living x4, mate_call x2, threat x2), whole. It has
# no roar recording: its roar is derived from its own threat calls (played lower, 0.86-0.9, and low-passed at 4 kHz for a
# fuller, deeper cry); a third snap (the scissor bite's quick second snap) is attack_2 played higher (1.12).
#  call   - the mate calls (the courtship display, the group's contact call at dusk and dawn, the hunting call)
#  threat - the crest display's hiss and the alarm at a big predator
LIGHT_STEPS['proceratosaurus'] = 1.85      # a ~30 kg runner: light, quick footfalls (lighter than the raptor's)
_PC = 'proceratosaurus'
VOICE.update({
    **{(_PC, f'ambient{i}'): (dino(_PC, f'living_{i}'), 1.0, '') for i in range(1, 5)},
    (_PC, 'roar1'): (dino(_PC, 'threat_1'), 0.88, 'lowpass=f=4000'),
    (_PC, 'roar2'): (dino(_PC, 'threat_2'), 0.86, 'lowpass=f=4000'),
    (_PC, 'call1'): (dino(_PC, 'mate_call_1'), 1.0, ''),
    (_PC, 'call2'): (dino(_PC, 'mate_call_2'), 1.0, ''),
    (_PC, 'threat1'): (dino(_PC, 'threat_1'), 1.0, ''),
    (_PC, 'threat2'): (dino(_PC, 'threat_2'), 1.0, ''),
    (_PC, 'attack1'): (dino(_PC, 'attack_1'), 1.0, ''),
    (_PC, 'attack2'): (dino(_PC, 'attack_2'), 1.0, ''),
    (_PC, 'attack3'): (dino(_PC, 'attack_2'), 1.12, ''),
    **{(_PC, f'hurt{i}'): (dino(_PC, f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    (_PC, 'death1'): (dino(_PC, 'death'), 1.0, ''),
})
EVENTS.update({
    'entity.proceratosaurus.ambient': [f'proceratosaurus/ambient{i}' for i in range(1, 5)],
    'entity.proceratosaurus.roar': ['proceratosaurus/roar1', 'proceratosaurus/roar2'],
    'entity.proceratosaurus.call': ['proceratosaurus/call1', 'proceratosaurus/call2'],
    'entity.proceratosaurus.threat': ['proceratosaurus/threat1', 'proceratosaurus/threat2', ('proceratosaurus/threat1', 1.08)],
    'entity.proceratosaurus.attack': [f'proceratosaurus/attack{i}' for i in range(1, 4)],
    'entity.proceratosaurus.hurt': [f'proceratosaurus/hurt{i}' for i in range(1, 4)],
    'entity.proceratosaurus.death': [('proceratosaurus/death1', 1.0), ('proceratosaurus/death1', 0.94)],
})
NEW_EVENTS.update({
    'entity.proceratosaurus.ambient': 24, 'entity.proceratosaurus.roar': 64, 'entity.proceratosaurus.call': 80,
    'entity.proceratosaurus.threat': 32, 'entity.proceratosaurus.attack': 24, 'entity.proceratosaurus.hurt': 24,
    'entity.proceratosaurus.death': 40, 'entity.proceratosaurus.step': 12, 'entity.proceratosaurus.step_run': 16,
})

# Rugops: the library's rugops folder has one attack call, two death cries, two hurt cries and four calls ("living" 1-4)
# - no roar, threat, growl or hatchling call. Everything else is derived from those nine recordings only:
#  roar   - the longest call (living 1) and call 3 played lower (0.84-0.88), and the attack call lower (0.9): fuller roars
#  threat - the face display: calls 2 and 4 with a fast tremolo (the hiss quavering through the swollen crest), call 2
#           a little higher-passed (a rasp)
#  call   - the scent call over a carcass: call 1 played much lower (0.74) through a low-pass (1.1 kHz)
#  growl  - guarding its food / sizing up: calls 3 and 2 lower (0.72-0.76) and low-passed (1.4 kHz): a throaty rumble
#  attack - the attack call whole, and its sharp onset (first ~0.6 s) higher; the onset of call 4 played higher (a snap)
#  hurt / death - the hurt and death cries as recorded (and pitch-shifted copies in sounds.json)
#  chirp  - a hatchling: call 2 and the first hurt cry played much higher (1.7-1.8)
#  sniff  - the scavenger's nose: the two hurt cries' first ~0.3 s, much higher and high-passed - a quick snuffle
HEAVY_STEPS['rugops'] = 1.12              # a mid-sized abelisaurid: lighter than the Carnotaurus (1.04)
VOICE.update({
    ('rugops', 'roar1'): (dino('rugops', 'living_1'), 0.84, ''),
    ('rugops', 'roar2'): (dino('rugops', 'living_3'), 0.88, ''),
    ('rugops', 'roar3'): (dino('rugops', 'attack_1'), 0.9, ''),
    **{('rugops', f'ambient{i}'): (dino('rugops', f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('rugops', 'threat1'): (dino('rugops', 'living_2'), 0.97, 'highpass=f=180,tremolo=f=14:d=0.55'),
    ('rugops', 'threat2'): (dino('rugops', 'living_4'), 1.0, 'tremolo=f=16:d=0.5'),
    ('rugops', 'call1'): (dino('rugops', 'living_1'), 0.74, 'lowpass=f=1100'),
    ('rugops', 'growl1'): (dino('rugops', 'living_3'), 0.72, 'lowpass=f=1400'),
    ('rugops', 'growl2'): (dino('rugops', 'living_2'), 0.76, 'lowpass=f=1400'),
    ('rugops', 'attack1'): (dino('rugops', 'attack_1'), 1.0, ''),
    ('rugops', 'attack2'): (dino('rugops', 'attack_1'), 1.15, 'atrim=0:0.6'),
    ('rugops', 'attack3'): (dino('rugops', 'living_4'), 1.25, 'atrim=0:0.5'),
    ('rugops', 'hurt1'): (dino('rugops', 'hurt_1'), 1.0, ''),
    ('rugops', 'hurt2'): (dino('rugops', 'hurt_2'), 1.0, ''),
    ('rugops', 'death1'): (dino('rugops', 'death_1'), 1.0, ''),
    ('rugops', 'death2'): (dino('rugops', 'death_2'), 1.0, ''),
    ('rugops', 'chirp1'): (dino('rugops', 'living_2'), 1.7, ''),
    ('rugops', 'chirp2'): (dino('rugops', 'hurt_1'), 1.8, ''),
    ('rugops', 'sniff1'): (dino('rugops', 'hurt_1'), 1.6, 'atrim=0:0.32,highpass=f=1600'),
    ('rugops', 'sniff2'): (dino('rugops', 'hurt_2'), 1.7, 'atrim=0:0.3,highpass=f=1800'),
})
EVENTS.update({
    'entity.rugops.roar': [f'rugops/roar{i}' for i in range(1, 4)],
    'entity.rugops.ambient': [f'rugops/ambient{i}' for i in range(1, 5)],
    'entity.rugops.threat': ['rugops/threat1', 'rugops/threat2'],
    'entity.rugops.call': ['rugops/call1', ('rugops/call1', 0.92)],
    'entity.rugops.growl': ['rugops/growl1', 'rugops/growl2'],
    'entity.rugops.attack': [f'rugops/attack{i}' for i in range(1, 4)],
    'entity.rugops.hurt': ['rugops/hurt1', 'rugops/hurt2', ('rugops/hurt1', 1.1)],
    'entity.rugops.death': ['rugops/death1', 'rugops/death2'],
    'entity.rugops.chirp': ['rugops/chirp1', 'rugops/chirp2'],
    'entity.rugops.sniff': ['rugops/sniff1', 'rugops/sniff2', ('rugops/sniff1', 1.12)],
})
NEW_EVENTS.update({
    'entity.rugops.roar': 96, 'entity.rugops.ambient': 40, 'entity.rugops.threat': 48, 'entity.rugops.call': 96,
    'entity.rugops.growl': 32, 'entity.rugops.attack': 32, 'entity.rugops.hurt': 40, 'entity.rugops.death': 56,
    'entity.rugops.chirp': 16, 'entity.rugops.sniff': 12, 'entity.rugops.step': 28,
})

# Carcharodontosaurus: the library has 10 files but only 6 different recordings - growl = hiss_3, hiss_1 = living_1 =
# living_2, hiss_2 = hurt (the same audio under several names) - and no death, attack, threat or chick call. So:
#  roar    - the three roars as they are (roar, roar_1, roar_2)
#  warcry  - the rallying roar of its Bloodrage (ARK): roar_1 and roar_2 lower, with a long echo
#  ambient - the living call; the same lower and darker; the growl lower and low-passed (a deep idle rumble)
#  growl   - the growl as it is and lower (the rumble before a fight, over a kill)
#  threat  - the growl and the hurt cry's first second, higher and high-passed with a fast tremolo (a rasping hiss -
#            the "hiss" files are not hisses), and the living call's start played faster
#  attack  - the bite: the sharp first half-second of the roars and the growl, played higher (a snap)
#  hurt    - the hurt cry: its first 1.3 s, and the same higher; the living call's onset higher
#  death   - the hurt cry whole, lower and darker, its tail stretched (the dying moan); roar_1 slowed right down, dark,
#            with a long echo
#  chirp   - a hatchling: the living call and the growl played much higher
# (living_1 and hurt are 22.05 kHz files: decode() used to put asetrate on the input stream at its own rate, so on them a pitch
#  of p used to play at 2p; decode() now resamples to SR first, so _p22() is kept only as a no-op for these entries)
HEAVY_STEPS['carcharodontosaurus'] = 0.87     # ~6-7 t: between the T. rex and the Giganotosaurus
_CC = 'carcharodontosaurus'


def _p22(p):
    return p   # decode() resamples every source to SR before pitching (see there)


VOICE.update({
    ('carcharodontosaurus', 'roar1'): (dino(_CC, 'roar'), 1.0, ''),
    ('carcharodontosaurus', 'roar2'): (dino(_CC, 'roar_1'), 1.0, ''),
    ('carcharodontosaurus', 'roar3'): (dino(_CC, 'roar_2'), 1.0, ''),
    ('carcharodontosaurus', 'warcry1'): (dino(_CC, 'roar_1'), 0.9, 'aecho=0.8:0.6:110|190:0.32|0.2'),
    ('carcharodontosaurus', 'warcry2'): (dino(_CC, 'roar_2'), 0.88, 'aecho=0.8:0.6:110|190:0.32|0.2'),
    ('carcharodontosaurus', 'ambient1'): (dino(_CC, 'living_1'), 1.0, ''),
    ('carcharodontosaurus', 'ambient2'): (dino(_CC, 'living_1'), _p22(0.9), 'lowpass=f=2600'),
    ('carcharodontosaurus', 'ambient3'): (dino(_CC, 'growl'), 0.84, 'lowpass=f=1600'),
    ('carcharodontosaurus', 'growl1'): (dino(_CC, 'growl'), 1.0, ''),
    ('carcharodontosaurus', 'growl2'): (dino(_CC, 'growl'), 0.8, 'lowpass=f=1500'),
    ('carcharodontosaurus', 'threat1'): (dino(_CC, 'growl'), 1.08, 'highpass=f=700,tremolo=f=17:d=0.45'),
    ('carcharodontosaurus', 'threat2'): (dino(_CC, 'hurt'), _p22(1.12), 'atrim=0:1.1,highpass=f=800,tremolo=f=15:d=0.4'),
    ('carcharodontosaurus', 'threat3'): (dino(_CC, 'living_1'), _p22(1.15), 'atrim=0:1.6,highpass=f=500'),
    ('carcharodontosaurus', 'attack1'): (dino(_CC, 'roar'), 1.18, 'atrim=0:0.55'),
    ('carcharodontosaurus', 'attack2'): (dino(_CC, 'roar_2'), 1.22, 'atrim=0:0.5'),
    ('carcharodontosaurus', 'attack3'): (dino(_CC, 'growl'), 1.28, 'atrim=0:0.45'),
    ('carcharodontosaurus', 'hurt1'): (dino(_CC, 'hurt'), 1.0, 'atrim=0:1.3'),
    ('carcharodontosaurus', 'hurt2'): (dino(_CC, 'hurt'), _p22(1.12), 'atrim=0:1.1'),
    ('carcharodontosaurus', 'hurt3'): (dino(_CC, 'living_1'), _p22(1.2), 'atrim=0.4:1.6'),
    ('carcharodontosaurus', 'death1'): (dino(_CC, 'hurt'), _p22(0.82), 'lowpass=f=2200,aecho=0.8:0.5:90:0.25'),
    ('carcharodontosaurus', 'death2'): (dino(_CC, 'roar_1'), 0.72, 'lowpass=f=1600,aecho=0.8:0.55:120:0.3'),
    ('carcharodontosaurus', 'chirp1'): (dino(_CC, 'living_1'), _p22(1.75), 'highpass=f=250'),
    ('carcharodontosaurus', 'chirp2'): (dino(_CC, 'growl'), 1.8, 'highpass=f=250,atrim=0:0.7'),
})
EVENTS.update({
    'entity.carcharodontosaurus.roar': [f'carcharodontosaurus/roar{i}' for i in range(1, 4)],
    'entity.carcharodontosaurus.warcry': ['carcharodontosaurus/warcry1', 'carcharodontosaurus/warcry2'],
    'entity.carcharodontosaurus.ambient': [f'carcharodontosaurus/ambient{i}' for i in range(1, 4)],
    'entity.carcharodontosaurus.growl': ['carcharodontosaurus/growl1', 'carcharodontosaurus/growl2'],
    'entity.carcharodontosaurus.threat': [f'carcharodontosaurus/threat{i}' for i in range(1, 4)],
    'entity.carcharodontosaurus.attack': [f'carcharodontosaurus/attack{i}' for i in range(1, 4)],
    'entity.carcharodontosaurus.hurt': [f'carcharodontosaurus/hurt{i}' for i in range(1, 4)],
    'entity.carcharodontosaurus.death': ['carcharodontosaurus/death1', 'carcharodontosaurus/death2'],
    'entity.carcharodontosaurus.chirp': ['carcharodontosaurus/chirp1', 'carcharodontosaurus/chirp2'],
})
NEW_EVENTS.update({
    'entity.carcharodontosaurus.roar': 128, 'entity.carcharodontosaurus.warcry': 160, 'entity.carcharodontosaurus.ambient': 48,
    'entity.carcharodontosaurus.growl': 40, 'entity.carcharodontosaurus.threat': 64, 'entity.carcharodontosaurus.attack': 32,
    'entity.carcharodontosaurus.hurt': 48, 'entity.carcharodontosaurus.death': 80, 'entity.carcharodontosaurus.chirp': 16,
    'entity.carcharodontosaurus.step': 40,
})


# Achillobator: the library's achillobator folder has attack x2, bark x3, death, fight (one 7.9 s scuffle), hurt x3,
# living x5 and mate_call. Used whole: ambient (living 1-5), call (barks 1-3), attack (attack 1-2), hurt, death,
# mate_call. Derived from its own recordings only:
#  roar   - the two attack screeches and living 2 played lower (0.82-0.86) through a low-pass: a deeper challenge
#  threat - the hiss: attack 2 and living 3 high-passed (900 Hz), a little lower, with a fast tremolo (a feather rattle)
#  fight  - the scuffle cut into three bouts (0-2.6 s, 2.6-5.3 s, 5.3-7.9 s) for the dominance fights
#  chirp  - a hatchling: living 4 and bark 3 played much higher (1.7-1.8)
#  breath - living 1 and 5 played low (0.62-0.66), low-passed at 700 Hz and softened: a rumbling breath
LIGHT_STEPS['achillobator'] = 1.3        # the raptor's quick feet under ~350 kg: heavier than the Spinoraptor's patter
_AC = 'achillobator'
VOICE.update({
    **{('achillobator', f'ambient{i}'): (dino(_AC, f'living_{i}'), 1.0, '') for i in range(1, 6)},
    **{('achillobator', f'call{i}'): (dino(_AC, f'bark_{i}'), 1.0, '') for i in range(1, 4)},
    ('achillobator', 'attack1'): (dino(_AC, 'attack_1'), 1.0, ''),
    ('achillobator', 'attack2'): (dino(_AC, 'attack_2'), 1.0, ''),
    **{('achillobator', f'hurt{i}'): (dino(_AC, f'hurt_{i}'), 1.0, '') for i in range(1, 4)},
    ('achillobator', 'death1'): (dino(_AC, 'death'), 1.0, ''),
    ('achillobator', 'mate_call1'): (dino(_AC, 'mate_call'), 1.0, ''),
    ('achillobator', 'roar1'): (dino(_AC, 'attack_1'), 0.82, 'lowpass=f=5000'),
    ('achillobator', 'roar2'): (dino(_AC, 'attack_2'), 0.84, 'lowpass=f=5000'),
    ('achillobator', 'roar3'): (dino(_AC, 'living_2'), 0.86, 'lowpass=f=5000,aecho=0.8:0.5:60:0.2'),
    ('achillobator', 'threat1'): (dino(_AC, 'attack_2'), 0.95, 'highpass=f=900,tremolo=f=14:d=0.45'),
    ('achillobator', 'threat2'): (dino(_AC, 'living_3'), 0.94, 'highpass=f=900,tremolo=f=16:d=0.4'),
    ('achillobator', 'fight1'): (dino(_AC, 'fight'), 1.0, 'atrim=0:2.6,asetpts=PTS-STARTPTS'),
    ('achillobator', 'fight2'): (dino(_AC, 'fight'), 1.0, 'atrim=2.6:5.3,asetpts=PTS-STARTPTS'),
    ('achillobator', 'fight3'): (dino(_AC, 'fight'), 1.0, 'atrim=5.3:8.0,asetpts=PTS-STARTPTS'),
    ('achillobator', 'chirp1'): (dino(_AC, 'living_4'), 1.75, 'highpass=f=250'),
    ('achillobator', 'chirp2'): (dino(_AC, 'bark_3'), 1.8, 'highpass=f=250'),
    ('achillobator', 'breath1'): (dino(_AC, 'living_1'), 0.62, 'lowpass=f=700,volume=0.6'),
    ('achillobator', 'breath2'): (dino(_AC, 'living_5'), 0.66, 'lowpass=f=700,volume=0.6'),
})
EVENTS.update({
    'entity.achillobator.ambient': [f'achillobator/ambient{i}' for i in range(1, 6)],
    'entity.achillobator.call': ['achillobator/call1', 'achillobator/call2', 'achillobator/call3'],
    'entity.achillobator.roar': ['achillobator/roar1', 'achillobator/roar2', 'achillobator/roar3'],
    'entity.achillobator.threat': ['achillobator/threat1', 'achillobator/threat2'],
    'entity.achillobator.attack': ['achillobator/attack1', 'achillobator/attack2', ('achillobator/attack1', 1.08)],
    'entity.achillobator.hurt': ['achillobator/hurt1', 'achillobator/hurt2', 'achillobator/hurt3'],
    'entity.achillobator.death': ['achillobator/death1', ('achillobator/death1', 0.94)],
    'entity.achillobator.fight': ['achillobator/fight1', 'achillobator/fight2', 'achillobator/fight3'],
    'entity.achillobator.mate_call': ['achillobator/mate_call1', ('achillobator/mate_call1', 0.96)],
    'entity.achillobator.chirp': ['achillobator/chirp1', 'achillobator/chirp2'],
    'entity.achillobator.breath': ['achillobator/breath1', 'achillobator/breath2'],
})
NEW_EVENTS.update({
    'entity.achillobator.ambient': 32, 'entity.achillobator.call': 72, 'entity.achillobator.roar': 96,
    'entity.achillobator.threat': 40, 'entity.achillobator.attack': 32, 'entity.achillobator.hurt': 40,
    'entity.achillobator.death': 48, 'entity.achillobator.fight': 48, 'entity.achillobator.mate_call': 96,
    'entity.achillobator.chirp': 16, 'entity.achillobator.breath': 12,
    'entity.achillobator.step': 20, 'entity.achillobator.step_run': 24,
})

# Utahraptor (no recordings of its own): its voice is made from its nearest relative's in the library - the
# Achillobator's - played lower and heavier for an animal half again its size, with the Velociraptor's barks pitched
# far down for the family's pack calls:
#  ambient   - Achillobator living 1-5 a little lower (0.88-0.92), a touch darker (low-pass 6 kHz)
#  call      - the pack bark: Velociraptor barks 1-3 pitched far down (0.72-0.76), fuller (low-pass, a short echo), and
#              Achillobator bark 2 lower
#  roar      - the Achillobator's two attack screeches and living 2 much lower (0.7-0.74), low-passed, a sub-octave layer
#  threat    - the hiss: attack 2 and living 3 lower (0.86) high-passed with a slower, heavier feather rattle (tremolo)
#  attack    - the attack screeches cut to their onset, a little lower (0.9)
#  pin       - tearing at pinned prey: the scuffle's first bout and attack 1 played low (0.78-0.8), growling (tremolo)
#  hurt, death, mate_call, fight - the Achillobator's, lower (0.84-0.9); the mate call with an echo (it carries)
#  chirp     - a hatchling: living 4 and bark 3 high (1.55-1.6), high-passed
#  breath    - living 1 and 5 very low (0.55-0.58), low-passed at 600 Hz and softened
LIGHT_STEPS['utahraptor'] = 1.15         # ~500 kg on short, thick feet: heavier than the Achillobator's
_UT = 'achillobator'
_VR = 'velociraptor'
VOICE.update({
    **{('utahraptor', f'ambient{i}'): (dino(_UT, f'living_{i}'), [0.9, 0.88, 0.92, 0.9, 0.89][i - 1], 'lowpass=f=6000')
       for i in range(1, 6)},
    ('utahraptor', 'call1'): (dino(_VR, 'bark_1'), 0.74, 'lowpass=f=4500,aecho=0.8:0.4:70:0.2'),
    ('utahraptor', 'call2'): (dino(_VR, 'bark_2'), 0.72, 'lowpass=f=4500,aecho=0.8:0.4:70:0.2'),
    ('utahraptor', 'call3'): (dino(_VR, 'bark_3'), 0.76, 'lowpass=f=4500,aecho=0.8:0.4:70:0.2'),
    ('utahraptor', 'call4'): (dino(_UT, 'bark_2'), 0.84, 'lowpass=f=5000'),
    ('utahraptor', 'roar1'): (dino(_UT, 'attack_1'), 0.72, 'lowpass=f=4200,aecho=0.8:0.5:50:0.25'),
    ('utahraptor', 'roar2'): (dino(_UT, 'attack_2'), 0.7, 'lowpass=f=4200,aecho=0.8:0.5:50:0.25'),
    ('utahraptor', 'roar3'): (dino(_UT, 'living_2'), 0.74, 'lowpass=f=4200,aecho=0.8:0.5:80:0.25'),
    ('utahraptor', 'threat1'): (dino(_UT, 'attack_2'), 0.86, 'highpass=f=700,tremolo=f=10:d=0.5'),
    ('utahraptor', 'threat2'): (dino(_UT, 'living_3'), 0.86, 'highpass=f=700,tremolo=f=11:d=0.45'),
    ('utahraptor', 'attack1'): (dino(_UT, 'attack_1'), 0.9, 'atrim=0:0.9'),
    ('utahraptor', 'attack2'): (dino(_UT, 'attack_2'), 0.9, 'atrim=0:0.9'),
    ('utahraptor', 'attack3'): (dino(_VR, 'attack_2'), 0.78, 'atrim=0:0.8,lowpass=f=5000'),
    ('utahraptor', 'pin1'): (dino(_UT, 'fight'), 0.8, 'atrim=0:2.2,asetpts=PTS-STARTPTS,tremolo=f=7:d=0.35'),
    ('utahraptor', 'pin2'): (dino(_UT, 'attack_1'), 0.78, 'tremolo=f=8:d=0.4,lowpass=f=4500'),
    **{('utahraptor', f'hurt{i}'): (dino(_UT, f'hurt_{i}'), 0.88, '') for i in range(1, 4)},
    ('utahraptor', 'death1'): (dino(_UT, 'death'), 0.86, ''),
    ('utahraptor', 'mate_call1'): (dino(_UT, 'mate_call'), 0.86, 'aecho=0.8:0.5:120:0.3'),
    ('utahraptor', 'fight1'): (dino(_UT, 'fight'), 0.88, 'atrim=0:2.6,asetpts=PTS-STARTPTS'),
    ('utahraptor', 'fight2'): (dino(_UT, 'fight'), 0.88, 'atrim=2.6:5.3,asetpts=PTS-STARTPTS'),
    ('utahraptor', 'fight3'): (dino(_UT, 'fight'), 0.88, 'atrim=5.3:8.0,asetpts=PTS-STARTPTS'),
    ('utahraptor', 'chirp1'): (dino(_UT, 'living_4'), 1.55, 'highpass=f=250'),
    ('utahraptor', 'chirp2'): (dino(_UT, 'bark_3'), 1.6, 'highpass=f=250'),
    ('utahraptor', 'breath1'): (dino(_UT, 'living_1'), 0.55, 'lowpass=f=600,volume=0.6'),
    ('utahraptor', 'breath2'): (dino(_UT, 'living_5'), 0.58, 'lowpass=f=600,volume=0.6'),
})
EVENTS.update({
    'entity.utahraptor.ambient': [f'utahraptor/ambient{i}' for i in range(1, 6)],
    'entity.utahraptor.call': [f'utahraptor/call{i}' for i in range(1, 5)],
    'entity.utahraptor.roar': ['utahraptor/roar1', 'utahraptor/roar2', 'utahraptor/roar3'],
    'entity.utahraptor.threat': ['utahraptor/threat1', 'utahraptor/threat2'],
    'entity.utahraptor.attack': ['utahraptor/attack1', 'utahraptor/attack2', 'utahraptor/attack3'],
    'entity.utahraptor.pin': ['utahraptor/pin1', 'utahraptor/pin2'],
    'entity.utahraptor.hurt': ['utahraptor/hurt1', 'utahraptor/hurt2', 'utahraptor/hurt3'],
    'entity.utahraptor.death': ['utahraptor/death1', ('utahraptor/death1', 0.94)],
    'entity.utahraptor.fight': ['utahraptor/fight1', 'utahraptor/fight2', 'utahraptor/fight3'],
    'entity.utahraptor.mate_call': ['utahraptor/mate_call1', ('utahraptor/mate_call1', 0.96)],
    'entity.utahraptor.chirp': ['utahraptor/chirp1', 'utahraptor/chirp2'],
    'entity.utahraptor.breath': ['utahraptor/breath1', 'utahraptor/breath2'],
})
NEW_EVENTS.update({
    'entity.utahraptor.ambient': 32, 'entity.utahraptor.call': 80, 'entity.utahraptor.roar': 112,
    'entity.utahraptor.threat': 40, 'entity.utahraptor.attack': 32, 'entity.utahraptor.pin': 32,
    'entity.utahraptor.hurt': 40, 'entity.utahraptor.death': 56, 'entity.utahraptor.fight': 48,
    'entity.utahraptor.mate_call': 112, 'entity.utahraptor.chirp': 16, 'entity.utahraptor.breath': 12,
    'entity.utahraptor.step': 24, 'entity.utahraptor.step_run': 28,
})

# Stygimoloch (no recordings of its own): made from its nearest relative's - the Pachycephalosaurus' (living x2, calling
# x2, threat x2, hurt, death) - played higher for an animal a third its weight, with its own display:
#  ambient - the two calls a little higher (1.12-1.18), one darkened;  call - the two contact calls higher, one with an echo
#  threat  - the two threat calls higher (1.12)
#  display - its crown display: the threat calls higher still (1.2-1.25) through a fast tremolo - a rattling snort
#  attack  - the threat calls' onsets, high (1.25-1.3): the grunt of the ram (the dome's crack: the Pachycephalosaurus' ram)
#  hurt, death - higher (1.12-1.25);  calf - a calf's bleat: the calls much higher (1.8-1.9), high-passed
LIGHT_STEPS['stygimoloch'] = 1.5          # ~80 kg on quick legs: light, quick footfalls
_SG = 'pachycephalosaurus'
VOICE.update({
    ('stygimoloch', 'ambient1'): (dino(_SG, 'living_1'), 1.15, ''),
    ('stygimoloch', 'ambient2'): (dino(_SG, 'living_2'), 1.18, ''),
    ('stygimoloch', 'ambient3'): (dino(_SG, 'living_1'), 1.12, 'lowpass=f=3500'),
    ('stygimoloch', 'call1'): (dino(_SG, 'calling_1'), 1.12, ''),
    ('stygimoloch', 'call2'): (dino(_SG, 'calling_2'), 1.14, ''),
    ('stygimoloch', 'call3'): (dino(_SG, 'calling_2'), 1.08, 'aecho=0.8:0.5:90:0.25'),
    ('stygimoloch', 'threat1'): (dino(_SG, 'threat_1'), 1.12, ''),
    ('stygimoloch', 'threat2'): (dino(_SG, 'threat_2'), 1.12, ''),
    ('stygimoloch', 'display1'): (dino(_SG, 'threat_1'), 1.2, 'tremolo=f=9:d=0.55'),
    ('stygimoloch', 'display2'): (dino(_SG, 'threat_2'), 1.25, 'tremolo=f=10:d=0.5'),
    ('stygimoloch', 'attack1'): (dino(_SG, 'threat_1'), 1.25, 'atrim=0:0.6'),
    ('stygimoloch', 'attack2'): (dino(_SG, 'threat_2'), 1.3, 'atrim=0:0.6'),
    ('stygimoloch', 'hurt1'): (dino(_SG, 'hurt_1'), 1.15, ''),
    ('stygimoloch', 'hurt2'): (dino(_SG, 'hurt_1'), 1.25, ''),
    ('stygimoloch', 'death1'): (dino(_SG, 'death_1'), 1.12, ''),
    ('stygimoloch', 'calf1'): (dino(_SG, 'living_1'), 1.8, 'highpass=f=240'),
    ('stygimoloch', 'calf2'): (dino(_SG, 'living_2'), 1.9, 'highpass=f=240'),
})
EVENTS.update({
    'entity.stygimoloch.ambient': ['stygimoloch/ambient1', 'stygimoloch/ambient2', 'stygimoloch/ambient3'],
    'entity.stygimoloch.call': ['stygimoloch/call1', 'stygimoloch/call2', 'stygimoloch/call3'],
    'entity.stygimoloch.threat': ['stygimoloch/threat1', 'stygimoloch/threat2', ('stygimoloch/threat1', 1.06)],
    'entity.stygimoloch.display': ['stygimoloch/display1', 'stygimoloch/display2'],
    'entity.stygimoloch.attack': ['stygimoloch/attack1', 'stygimoloch/attack2'],
    'entity.stygimoloch.hurt': ['stygimoloch/hurt1', 'stygimoloch/hurt2'],
    'entity.stygimoloch.death': ['stygimoloch/death1', ('stygimoloch/death1', 0.95)],
    'entity.stygimoloch.calf': ['stygimoloch/calf1', 'stygimoloch/calf2'],
})
NEW_EVENTS.update({
    'entity.stygimoloch.ambient': 24, 'entity.stygimoloch.call': 48, 'entity.stygimoloch.threat': 32,
    'entity.stygimoloch.display': 32, 'entity.stygimoloch.attack': 24, 'entity.stygimoloch.hurt': 32,
    'entity.stygimoloch.death': 40, 'entity.stygimoloch.calf': 16, 'entity.stygimoloch.step': 16,
    'entity.stygimoloch.step_run': 20,
})

# Brontosaurus (no recordings of its own): made from its closest cousin's - the Apatosaurus' (living x5, mate call, threat,
# hurt x3, death) - a little higher (the longer, slimmer neck: 1.04-1.1), with its own:
#  thunder - the "thunder lizard": the rear-up stomp's boom - the library's heaviest stomps far down (0.42-0.48) with an
#            echo rolling after them, like thunder;  infrasound - its long-range herd rumble: the calls far down (0.5), only
#            the lowest of it left (lowpass 300), a long echo;  spar - the neck slam's grunt: the threat call's onset, low
HEAVY_STEPS['brontosaurus'] = 0.72         # ~15 t: deep, ground-shaking footfalls (a little lighter than the Apatosaurus)
_BR = 'apatosaurus'
VOICE.update({
    **{('brontosaurus', f'ambient{i}'): (dino(_BR, f'living_{i}'), 1.06, '') for i in range(1, 6)},
    ('brontosaurus', 'call1'): (dino(_BR, 'mate_call'), 1.06, ''),
    ('brontosaurus', 'call2'): (dino(_BR, 'mate_call'), 0.98, 'aecho=0.8:0.6:220:0.3'),
    ('brontosaurus', 'call3'): (dino(_BR, 'living_2'), 0.94, ''),
    ('brontosaurus', 'rumble1'): (dino(_BR, 'living_1'), 0.74, 'lowpass=f=900'),
    ('brontosaurus', 'rumble2'): (dino(_BR, 'living_4'), 0.72, 'lowpass=f=900'),
    ('brontosaurus', 'mourn1'): (dino(_BR, 'living_3'), 0.66, 'lowpass=f=700'),
    ('brontosaurus', 'mourn2'): (dino(_BR, 'mate_call'), 0.7, 'lowpass=f=700'),
    ('brontosaurus', 'threat1'): (dino(_BR, 'threat'), 1.06, ''),
    ('brontosaurus', 'threat2'): (dino(_BR, 'threat'), 0.96, 'lowpass=f=2400'),
    ('brontosaurus', 'attack1'): (dino(_BR, 'hurt_1'), 0.9, ''),
    ('brontosaurus', 'attack2'): (dino(_BR, 'threat'), 1.1, 'atrim=0:1.2'),
    ('brontosaurus', 'spar1'): (dino(_BR, 'threat'), 0.82, 'atrim=0:0.9,lowpass=f=1800'),
    ('brontosaurus', 'spar2'): (dino(_BR, 'hurt_2'), 0.8, 'lowpass=f=1800'),
    **{('brontosaurus', f'hurt{i}'): (dino(_BR, f'hurt_{i}'), 1.06, '') for i in range(1, 4)},
    ('brontosaurus', 'death1'): (dino(_BR, 'death'), 1.05, ''),
    ('brontosaurus', 'calf1'): (dino(_BR, 'living_1'), 1.85, 'highpass=f=220'),
    ('brontosaurus', 'calf2'): (dino(_BR, 'living_5'), 1.9, 'highpass=f=220'),
    ('brontosaurus', 'thunder1'): (lib('footsteps/stomp_1.ogg'), 0.45, 'aecho=0.8:0.7:400|900:0.5|0.3,lowpass=f=1200'),
    ('brontosaurus', 'thunder2'): (lib('footsteps/stomp_3.ogg'), 0.42, 'aecho=0.8:0.7:350|800:0.5|0.3,lowpass=f=1100'),
    ('brontosaurus', 'infrasound1'): (dino(_BR, 'mate_call'), 0.5, 'lowpass=f=300,aecho=0.8:0.6:500:0.35'),
    ('brontosaurus', 'infrasound2'): (dino(_BR, 'living_2'), 0.48, 'lowpass=f=300,aecho=0.8:0.6:450:0.35'),
})
EVENTS.update({
    'entity.brontosaurus.ambient': [f'brontosaurus/ambient{i}' for i in range(1, 6)],
    'entity.brontosaurus.call': ['brontosaurus/call1', 'brontosaurus/call2', 'brontosaurus/call3'],
    'entity.brontosaurus.rumble': ['brontosaurus/rumble1', 'brontosaurus/rumble2'],
    'entity.brontosaurus.mourn': ['brontosaurus/mourn1', 'brontosaurus/mourn2'],
    'entity.brontosaurus.threat': ['brontosaurus/threat1', 'brontosaurus/threat2'],
    'entity.brontosaurus.attack': ['brontosaurus/attack1', 'brontosaurus/attack2'],
    'entity.brontosaurus.spar': ['brontosaurus/spar1', 'brontosaurus/spar2'],
    'entity.brontosaurus.hurt': [f'brontosaurus/hurt{i}' for i in range(1, 4)],
    'entity.brontosaurus.death': ['brontosaurus/death1', ('brontosaurus/death1', 0.94)],
    'entity.brontosaurus.calf': ['brontosaurus/calf1', 'brontosaurus/calf2'],
    'entity.brontosaurus.thunder': ['brontosaurus/thunder1', 'brontosaurus/thunder2'],
    'entity.brontosaurus.infrasound': ['brontosaurus/infrasound1', 'brontosaurus/infrasound2'],
})
NEW_EVENTS.update({
    'entity.brontosaurus.ambient': 64, 'entity.brontosaurus.call': 160, 'entity.brontosaurus.rumble': 32,
    'entity.brontosaurus.mourn': 64, 'entity.brontosaurus.threat': 64, 'entity.brontosaurus.attack': 40,
    'entity.brontosaurus.spar': 48, 'entity.brontosaurus.hurt': 48, 'entity.brontosaurus.death': 80,
    'entity.brontosaurus.calf': 16, 'entity.brontosaurus.step': 48, 'entity.brontosaurus.thunder': 128,
    'entity.brontosaurus.infrasound': 256,
})

# Tarbosaurus (no recordings of its own): made from its closest cousin's - the T. rex's (living x6, roar x3, breath, hurt
# x2, death x2) - a little higher and drier for an animal two-thirds the weight (1.06-1.14), with its own:
#  sniff - the scent tracker: the breath, high (1.35) and high-passed, in short snorts;  grip - the locked bite's
#  growl through clenched teeth: the attack growls low-passed, a little lower (0.95)
HEAVY_STEPS['tarbosaurus'] = 1.0           # ~5 t: heavy, a little lighter than the T. rex
_TB = 'tyrannosaurus'
VOICE.update({
    **{('tarbosaurus', f'ambient{i}'): (dino(_TB, f'living_{i}'), 1.1, '') for i in range(1, 4)},
    ('tarbosaurus', 'roar1'): (dino(_TB, 'roar_1'), 1.08, ''),
    ('tarbosaurus', 'roar2'): (dino(_TB, 'roar_2'), 1.1, ''),
    ('tarbosaurus', 'roar3'): (dino(_TB, 'roar_3'), 1.12, 'highpass=f=90'),
    ('tarbosaurus', 'attack1'): (dino(_TB, 'living_6'), 1.12, ''),
    ('tarbosaurus', 'attack2'): (dino(_TB, 'living_5'), 1.1, ''),
    ('tarbosaurus', 'snarl1'): (dino(_TB, 'hurt_2'), 1.14, ''),
    ('tarbosaurus', 'snarl2'): (dino(_TB, 'living_4'), 1.12, 'atrim=0:1.4'),
    ('tarbosaurus', 'rumble1'): (dino(_TB, 'breath_1'), 0.9, 'lowpass=f=900'),
    ('tarbosaurus', 'rumble2'): (dino(_TB, 'living_2'), 0.86, 'lowpass=f=900'),
    ('tarbosaurus', 'hurt1'): (dino(_TB, 'hurt_1'), 1.08, ''),
    ('tarbosaurus', 'hurt2'): (dino(_TB, 'hurt_2'), 1.1, ''),
    ('tarbosaurus', 'death1'): (dino(_TB, 'death_1'), 1.06, ''),
    ('tarbosaurus', 'death2'): (dino(_TB, 'death_2'), 1.08, ''),
    ('tarbosaurus', 'chirp1'): (dino(_TB, 'living_1'), 1.9, 'highpass=f=260'),
    ('tarbosaurus', 'chirp2'): (dino(_TB, 'living_3'), 2.0, 'highpass=f=260'),
    ('tarbosaurus', 'sniff1'): (dino(_TB, 'breath_1'), 1.35, 'highpass=f=500,atrim=0:0.7'),
    ('tarbosaurus', 'sniff2'): (dino(_TB, 'breath_1'), 1.5, 'highpass=f=600,atrim=0.2:0.8'),
    ('tarbosaurus', 'grip1'): (dino(_TB, 'living_6'), 0.95, 'lowpass=f=1400'),
    ('tarbosaurus', 'grip2'): (dino(_TB, 'living_5'), 0.92, 'lowpass=f=1400'),
})
EVENTS.update({
    'entity.tarbosaurus.ambient': [f'tarbosaurus/ambient{i}' for i in range(1, 4)],
    'entity.tarbosaurus.roar': ['tarbosaurus/roar1', 'tarbosaurus/roar2', 'tarbosaurus/roar3'],
    'entity.tarbosaurus.attack': ['tarbosaurus/attack1', 'tarbosaurus/attack2'],
    'entity.tarbosaurus.snarl': ['tarbosaurus/snarl1', 'tarbosaurus/snarl2'],
    'entity.tarbosaurus.rumble': ['tarbosaurus/rumble1', 'tarbosaurus/rumble2'],
    'entity.tarbosaurus.hurt': ['tarbosaurus/hurt1', 'tarbosaurus/hurt2'],
    'entity.tarbosaurus.death': ['tarbosaurus/death1', 'tarbosaurus/death2'],
    'entity.tarbosaurus.chirp': ['tarbosaurus/chirp1', 'tarbosaurus/chirp2'],
    'entity.tarbosaurus.sniff': ['tarbosaurus/sniff1', 'tarbosaurus/sniff2'],
    'entity.tarbosaurus.grip': ['tarbosaurus/grip1', 'tarbosaurus/grip2'],
})
NEW_EVENTS.update({
    'entity.tarbosaurus.ambient': 48, 'entity.tarbosaurus.roar': 128, 'entity.tarbosaurus.attack': 32,
    'entity.tarbosaurus.snarl': 40, 'entity.tarbosaurus.rumble': 32, 'entity.tarbosaurus.hurt': 40,
    'entity.tarbosaurus.death': 64, 'entity.tarbosaurus.chirp': 16, 'entity.tarbosaurus.sniff': 16,
    'entity.tarbosaurus.grip': 24, 'entity.tarbosaurus.step': 40,
})

# Iguanodon (no recordings of its own): a crestless iguanodont, so the crestless duck-bill's voice - the Edmontosaurus'
# recordings (living x4, calling, threat, hurt x2, death x3) - a little lower and drier (no resonating crest: low-passed),
# with the Maiasaura's for variety, and its own:
#  stand - the herd's "stand together" bellow: the threat calls low (0.86-0.9) with an echo, as a line of animals;
#  stab - the grunt of the thumb-spike stab: a hurt cry's onset, short and low
HEAVY_STEPS['iguanodon'] = 1.02            # ~3.5 t, on all fours or two legs
_IG, _IM = 'edmontosaurus', 'maiasaura'
VOICE.update({
    **{('iguanodon', f'ambient{i}'): (dino(_IG, f'living_{i}'), 0.94, 'lowpass=f=3200') for i in (1, 2, 3, 4)},
    ('iguanodon', 'ambient5'): (dino(_IM, 'living_2'), 0.9, 'lowpass=f=3000'),
    ('iguanodon', 'call1'): (dino(_IG, 'calling'), 0.93, 'lowpass=f=3000'),
    ('iguanodon', 'call2'): (dino(_IM, 'calling'), 0.9, 'lowpass=f=3000'),
    ('iguanodon', 'alarm1'): (dino(_IG, 'threat'), 0.95, ''),
    ('iguanodon', 'alarm2'): (dino(_IM, 'threat'), 0.92, ''),
    ('iguanodon', 'stand1'): (dino(_IG, 'threat'), 0.86, 'aecho=0.8:0.7:120|260:0.35|0.25'),
    ('iguanodon', 'stand2'): (dino(_IM, 'threat'), 0.9, 'aecho=0.8:0.7:140|300:0.35|0.25'),
    ('iguanodon', 'attack1'): (dino(_IG, 'hurt_1'), 0.9, 'atrim=0:0.8'),
    ('iguanodon', 'stab1'): (dino(_IM, 'hurt_1'), 0.85, 'atrim=0:0.6,lowpass=f=2400'),
    ('iguanodon', 'stab2'): (dino(_IG, 'hurt_2'), 0.88, 'atrim=0:0.6,lowpass=f=2400'),
    ('iguanodon', 'hurt1'): (dino(_IG, 'hurt_1'), 0.94, ''),
    ('iguanodon', 'hurt2'): (dino(_IG, 'hurt_2'), 0.95, ''),
    ('iguanodon', 'death1'): (dino(_IG, 'death_1'), 0.94, ''),
    ('iguanodon', 'death2'): (dino(_IG, 'death_2'), 0.94, ''),
    ('iguanodon', 'calf1'): (dino(_IG, 'living_1'), 1.7, 'highpass=f=240'),
    ('iguanodon', 'calf2'): (dino(_IM, 'living_3'), 1.75, 'highpass=f=240'),
})
EVENTS.update({
    'entity.iguanodon.ambient': [f'iguanodon/ambient{i}' for i in range(1, 6)],
    'entity.iguanodon.call': ['iguanodon/call1', 'iguanodon/call2'],
    'entity.iguanodon.alarm': ['iguanodon/alarm1', 'iguanodon/alarm2'],
    'entity.iguanodon.stand': ['iguanodon/stand1', 'iguanodon/stand2'],
    'entity.iguanodon.attack': ['iguanodon/attack1', ('iguanodon/attack1', 1.08)],
    'entity.iguanodon.stab': ['iguanodon/stab1', 'iguanodon/stab2'],
    'entity.iguanodon.hurt': ['iguanodon/hurt1', 'iguanodon/hurt2'],
    'entity.iguanodon.death': ['iguanodon/death1', 'iguanodon/death2'],
    'entity.iguanodon.calf': ['iguanodon/calf1', 'iguanodon/calf2'],
})
NEW_EVENTS.update({
    'entity.iguanodon.ambient': 32, 'entity.iguanodon.call': 96, 'entity.iguanodon.alarm': 128,
    'entity.iguanodon.stand': 64, 'entity.iguanodon.attack': 24, 'entity.iguanodon.stab': 24,
    'entity.iguanodon.hurt': 32, 'entity.iguanodon.death': 48, 'entity.iguanodon.calf': 16,
    'entity.iguanodon.step': 32,
})

# Coelurus: the library's coelurus folder has death x2, hurt x2, living x3 and a threat hiss (none of them shared with
# another animal). Everything else is derived from those recordings only:
#  ambient - the three calls (living 1-3), whole
#  call    - the contact call: living 2 and 1 played a little lower (0.88-0.9), fuller, carrying further
#  alarm   - the shrill alarm as it bolts: living 3 and the threat played higher (1.3 / 1.25) through a high-pass
#  threat  - the hiss, whole, and lower (0.9) with a fast tremolo: the rattle of a cornered animal
#  attack  - the snap: the sharp onsets (the first ~0.35-0.45 s) of the threat, living 1 and hurt 2, played higher
#  hurt    - the two hurt cries, whole;  death - the two death cries, whole
#  chirp   - a hatchling: living 1 and 3 played much higher (1.6-1.65)
#  step    - light, quick footfalls from the shared stomp recordings, played very high (a 15-20 kg runner)
LIGHT_STEPS['coelurus'] = 1.95
_CO = 'coelurus'
VOICE.update({
    **{('coelurus', f'ambient{i}'): (dino(_CO, f'living_{i}'), 1.0, '') for i in range(1, 4)},
    ('coelurus', 'call1'): (dino(_CO, 'living_2'), 0.88, ''),
    ('coelurus', 'call2'): (dino(_CO, 'living_1'), 0.9, ''),
    ('coelurus', 'alarm1'): (dino(_CO, 'living_3'), 1.3, 'highpass=f=500'),
    ('coelurus', 'alarm2'): (dino(_CO, 'threat_1'), 1.25, 'highpass=f=500'),
    ('coelurus', 'threat1'): (dino(_CO, 'threat_1'), 1.0, ''),
    ('coelurus', 'threat2'): (dino(_CO, 'threat_1'), 0.9, 'tremolo=f=14:d=0.5'),
    ('coelurus', 'attack1'): (dino(_CO, 'threat_1'), 1.2, 'atrim=0:0.45'),
    ('coelurus', 'attack2'): (dino(_CO, 'living_1'), 1.3, 'atrim=0:0.35'),
    ('coelurus', 'attack3'): (dino(_CO, 'hurt_2'), 1.15, 'atrim=0:0.4'),
    ('coelurus', 'hurt1'): (dino(_CO, 'hurt_1'), 1.0, ''),
    ('coelurus', 'hurt2'): (dino(_CO, 'hurt_2'), 1.0, ''),
    ('coelurus', 'death1'): (dino(_CO, 'death_1'), 1.0, ''),
    ('coelurus', 'death2'): (dino(_CO, 'death_2'), 1.0, ''),
    ('coelurus', 'chirp1'): (dino(_CO, 'living_1'), 1.6, ''),
    ('coelurus', 'chirp2'): (dino(_CO, 'living_3'), 1.65, ''),
})
EVENTS.update({
    'entity.coelurus.ambient': [f'coelurus/ambient{i}' for i in range(1, 4)],
    'entity.coelurus.call': ['coelurus/call1', 'coelurus/call2'],
    'entity.coelurus.alarm': ['coelurus/alarm1', 'coelurus/alarm2'],
    'entity.coelurus.threat': ['coelurus/threat1', 'coelurus/threat2', ('coelurus/threat1', 1.08)],
    'entity.coelurus.attack': [f'coelurus/attack{i}' for i in range(1, 4)],
    'entity.coelurus.hurt': ['coelurus/hurt1', 'coelurus/hurt2', ('coelurus/hurt1', 1.08)],
    'entity.coelurus.death': ['coelurus/death1', 'coelurus/death2'],
    'entity.coelurus.chirp': ['coelurus/chirp1', 'coelurus/chirp2'],
})
NEW_EVENTS.update({
    'entity.coelurus.ambient': 24, 'entity.coelurus.call': 48, 'entity.coelurus.alarm': 32, 'entity.coelurus.threat': 24,
    'entity.coelurus.attack': 16, 'entity.coelurus.hurt': 24, 'entity.coelurus.death': 32, 'entity.coelurus.chirp': 12,
    'entity.coelurus.step': 16, 'entity.coelurus.step_run': 16,
})

# Guanlong: its own recordings only (living 1-4, hurt 1-2, death 1-2); the missing calls are made from them:
#  call    - living 1 and 4 a little lower with a short echo: the contact call that carries to the family
#  roar    - living 2 and 3 lower (0.8) and low-passed: the call against an enemy
#  threat  - the second death cry, lower and slowed, with a fast tremolo (a rattling hiss); living 3 rattled the same way
#  display - living 4 and 2 pulsed at the head-bob's rate (~1.4 Hz): the crest display's rhythmic call
#  attack  - the sharp onsets (the first ~half second) of the hurt cry, living 2 and the death cry, played higher
#  chirp   - a hatchling: living 4 and the first hurt cry much higher (1.7-1.75)
LIGHT_STEPS['guanlong'] = 1.85            # ~125 kg on long, slim legs: light, quick footfalls
_GL = 'guanlong'
VOICE.update({
    **{('guanlong', f'ambient{i}'): (dino(_GL, f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('guanlong', 'call1'): (dino(_GL, 'living_1'), 0.9, 'aecho=0.8:0.5:110:0.25'),
    ('guanlong', 'call2'): (dino(_GL, 'living_4'), 0.92, 'aecho=0.8:0.5:130:0.22'),
    ('guanlong', 'roar1'): (dino(_GL, 'living_2'), 0.8, 'lowpass=f=3500'),
    ('guanlong', 'roar2'): (dino(_GL, 'living_3'), 0.82, 'lowpass=f=3500'),
    ('guanlong', 'threat1'): (dino(_GL, 'death_2'), 0.85, 'atempo=0.8,tremolo=f=14:d=0.6'),
    ('guanlong', 'threat2'): (dino(_GL, 'living_3'), 0.95, 'atrim=0:1.6,tremolo=f=16:d=0.55'),
    ('guanlong', 'display1'): (dino(_GL, 'living_4'), 1.05, 'tremolo=f=1.43:d=0.6'),
    ('guanlong', 'display2'): (dino(_GL, 'living_2'), 1.1, 'tremolo=f=1.43:d=0.6'),
    ('guanlong', 'attack1'): (dino(_GL, 'hurt_1'), 1.15, 'atrim=0:0.45'),
    ('guanlong', 'attack2'): (dino(_GL, 'living_2'), 1.25, 'atrim=0:0.5'),
    ('guanlong', 'attack3'): (dino(_GL, 'death_1'), 1.3, 'atrim=0:0.4'),
    ('guanlong', 'hurt1'): (dino(_GL, 'hurt_1'), 1.0, ''),
    ('guanlong', 'hurt2'): (dino(_GL, 'hurt_2'), 1.0, ''),
    ('guanlong', 'hurt3'): (dino(_GL, 'death_2'), 1.2, 'atrim=0:0.6'),
    ('guanlong', 'death1'): (dino(_GL, 'death_1'), 1.0, ''),
    ('guanlong', 'death2'): (dino(_GL, 'death_2'), 1.0, ''),
    ('guanlong', 'chirp1'): (dino(_GL, 'living_4'), 1.7, 'atrim=0:1.2'),
    ('guanlong', 'chirp2'): (dino(_GL, 'hurt_1'), 1.75, ''),
})
EVENTS.update({
    'entity.guanlong.ambient': [f'guanlong/ambient{i}' for i in range(1, 5)],
    'entity.guanlong.call': ['guanlong/call1', 'guanlong/call2'],
    'entity.guanlong.roar': ['guanlong/roar1', 'guanlong/roar2'],
    'entity.guanlong.threat': ['guanlong/threat1', 'guanlong/threat2'],
    'entity.guanlong.display': ['guanlong/display1', 'guanlong/display2'],
    'entity.guanlong.attack': [f'guanlong/attack{i}' for i in range(1, 4)],
    'entity.guanlong.hurt': ['guanlong/hurt1', 'guanlong/hurt2', 'guanlong/hurt3'],
    'entity.guanlong.death': ['guanlong/death1', 'guanlong/death2'],
    'entity.guanlong.chirp': ['guanlong/chirp1', 'guanlong/chirp2'],
})
NEW_EVENTS.update({
    'entity.guanlong.ambient': 24, 'entity.guanlong.call': 64, 'entity.guanlong.roar': 48, 'entity.guanlong.threat': 24,
    'entity.guanlong.display': 32, 'entity.guanlong.attack': 16, 'entity.guanlong.hurt': 24, 'entity.guanlong.death': 32,
    'entity.guanlong.chirp': 12, 'entity.guanlong.step': 10, 'entity.guanlong.step_run': 14,
})

# Majungasaurus: the library's nine recordings (breathing, calling, death, hurt, living x3, roar, threat), used whole; its
# own recordings only for everything it lacks: the bites are the opening snaps of its threat, roar and hurt cries cut short
# and pitched up; the growl through clenched jaws while it holds on (and the low rumble of the horn display) its idle calls
# slowed and muffled; a second roar is the roar a little lower. Steps: the shared stomp recordings, a stocky 1-tonne animal.
HEAVY_STEPS['majungasaurus'] = 1.08
_MJ = 'majungasaurus'
VOICE.update({
    **{(_MJ, f'ambient{i}'): (dino(_MJ, f'living_{i}'), 1.0, '') for i in range(1, 4)},
    (_MJ, 'roar1'): (dino(_MJ, 'roar'), 1.0, ''),
    (_MJ, 'roar2'): (dino(_MJ, 'roar'), 0.92, 'lowpass=f=5000'),
    (_MJ, 'call1'): (dino(_MJ, 'calling'), 1.0, ''),
    (_MJ, 'threat1'): (dino(_MJ, 'threat'), 1.0, ''),
    (_MJ, 'attack1'): (dino(_MJ, 'threat'), 1.15, 'atrim=0:0.6'),
    (_MJ, 'attack2'): (dino(_MJ, 'roar'), 1.2, 'atrim=0:0.55'),
    (_MJ, 'attack3'): (dino(_MJ, 'hurt'), 1.12, 'atrim=0:0.5'),
    (_MJ, 'growl1'): (dino(_MJ, 'living_3'), 0.8, 'lowpass=f=1500'),
    (_MJ, 'growl2'): (dino(_MJ, 'living_1'), 0.84, 'lowpass=f=1500'),
    (_MJ, 'hurt1'): (dino(_MJ, 'hurt'), 1.0, ''),
    (_MJ, 'death1'): (dino(_MJ, 'death'), 1.0, ''),
    (_MJ, 'breath1'): (dino(_MJ, 'breathing'), 1.0, ''),
})
EVENTS.update({
    'entity.majungasaurus.ambient': [f'majungasaurus/ambient{i}' for i in range(1, 4)],
    'entity.majungasaurus.roar': ['majungasaurus/roar1', 'majungasaurus/roar2'],
    'entity.majungasaurus.call': [('majungasaurus/call1', 1.0), ('majungasaurus/call1', 0.94)],
    'entity.majungasaurus.threat': [('majungasaurus/threat1', 1.0), ('majungasaurus/threat1', 1.07)],
    'entity.majungasaurus.attack': [f'majungasaurus/attack{i}' for i in range(1, 4)],
    'entity.majungasaurus.growl': ['majungasaurus/growl1', 'majungasaurus/growl2'],
    'entity.majungasaurus.hurt': [('majungasaurus/hurt1', 1.0), ('majungasaurus/hurt1', 0.93), ('majungasaurus/hurt1', 1.06)],
    'entity.majungasaurus.death': ['majungasaurus/death1'],
    'entity.majungasaurus.breath': [('majungasaurus/breath1', 1.0), ('majungasaurus/breath1', 0.92)],
})
NEW_EVENTS.update({
    'entity.majungasaurus.ambient': 40, 'entity.majungasaurus.roar': 96, 'entity.majungasaurus.call': 96,
    'entity.majungasaurus.threat': 48, 'entity.majungasaurus.attack': 32, 'entity.majungasaurus.growl': 24,
    'entity.majungasaurus.hurt': 40, 'entity.majungasaurus.death': 56, 'entity.majungasaurus.breath': 12,
    'entity.majungasaurus.step': 32,
})

# Segisaurus: the library's segisaurus folder has death x2, hurt x1, living x3 and a threat hiss (none of them shared
# with another animal; 48 kHz). Everything else is derived from those recordings only:
#  ambient - the three calls (living 1-3), whole
#  call    - the contact call: living 2 and 1 played a little lower (0.9 / 0.92), carrying further
#  alarm   - the shrill alarm: living 3 and the threat played higher (1.28 / 1.22) through a high-pass
#  threat  - the hiss, whole, and lower (0.88) with a fast tremolo: the rattle of a cornered animal
#  attack  - the snap: the sharp onsets of the threat (0-0.45 s), living 3 (0-0.4 s) and the hurt cry's peak
#            (0.25-0.65 s), played higher (1.2-1.3)
#  hurt    - the hurt cry whole, and higher (1.14) and band-limited: a second, sharper yelp (the library has one)
#  death   - the two death cries, whole
#  chirp   - a hatchling: living 1 and 3 played much higher (1.6-1.65)
#  find    - the dune scout's "found it" chirp: the start of living 2 (0.45-0.95 s, its rising note) played higher (1.25)
# Footsteps: the block's own step sounds (sand, mostly), very quiet - like the Compsognathus.
_SG = 'segisaurus'
VOICE.update({
    **{('segisaurus', f'ambient{i}'): (dino(_SG, f'living_{i}'), 1.0, '') for i in range(1, 4)},
    ('segisaurus', 'call1'): (dino(_SG, 'living_2'), 0.9, ''),
    ('segisaurus', 'call2'): (dino(_SG, 'living_1'), 0.92, ''),
    ('segisaurus', 'alarm1'): (dino(_SG, 'living_3'), 1.28, 'highpass=f=600'),
    ('segisaurus', 'alarm2'): (dino(_SG, 'threat_1'), 1.22, 'highpass=f=600'),
    ('segisaurus', 'threat1'): (dino(_SG, 'threat_1'), 1.0, ''),
    ('segisaurus', 'threat2'): (dino(_SG, 'threat_1'), 0.88, 'tremolo=f=16:d=0.5'),
    ('segisaurus', 'attack1'): (dino(_SG, 'threat_1'), 1.2, 'atrim=0:0.45'),
    ('segisaurus', 'attack2'): (dino(_SG, 'living_3'), 1.3, 'atrim=0:0.4'),
    ('segisaurus', 'attack3'): (dino(_SG, 'hurt_1'), 1.25, 'atrim=0.25:0.65,asetpts=PTS-STARTPTS'),
    ('segisaurus', 'hurt1'): (dino(_SG, 'hurt_1'), 1.0, ''),
    ('segisaurus', 'hurt2'): (dino(_SG, 'hurt_1'), 1.14, 'highpass=f=400,lowpass=f=9000'),
    ('segisaurus', 'death1'): (dino(_SG, 'death_1'), 1.0, ''),
    ('segisaurus', 'death2'): (dino(_SG, 'death_2'), 1.0, ''),
    ('segisaurus', 'chirp1'): (dino(_SG, 'living_1'), 1.6, ''),
    ('segisaurus', 'chirp2'): (dino(_SG, 'living_3'), 1.65, ''),
    ('segisaurus', 'find1'): (dino(_SG, 'living_2'), 1.25, 'atrim=0.45:0.95,asetpts=PTS-STARTPTS'),
})
EVENTS.update({
    'entity.segisaurus.ambient': [f'segisaurus/ambient{i}' for i in range(1, 4)],
    'entity.segisaurus.call': ['segisaurus/call1', 'segisaurus/call2'],
    'entity.segisaurus.alarm': ['segisaurus/alarm1', 'segisaurus/alarm2'],
    'entity.segisaurus.threat': ['segisaurus/threat1', 'segisaurus/threat2', ('segisaurus/threat1', 1.08)],
    'entity.segisaurus.attack': [f'segisaurus/attack{i}' for i in range(1, 4)],
    'entity.segisaurus.hurt': ['segisaurus/hurt1', 'segisaurus/hurt2', ('segisaurus/hurt1', 1.07)],
    'entity.segisaurus.death': ['segisaurus/death1', 'segisaurus/death2'],
    'entity.segisaurus.chirp': ['segisaurus/chirp1', 'segisaurus/chirp2'],
    'entity.segisaurus.find': ['segisaurus/find1', ('segisaurus/find1', 1.1)],
})
NEW_EVENTS.update({
    'entity.segisaurus.ambient': 16, 'entity.segisaurus.call': 32, 'entity.segisaurus.alarm': 32, 'entity.segisaurus.threat': 16,
    'entity.segisaurus.attack': 16, 'entity.segisaurus.hurt': 16, 'entity.segisaurus.death': 16, 'entity.segisaurus.chirp': 12,
    'entity.segisaurus.find': 16,
})

# Chilesaurus: the library's chilesaurus folder has only death, hurt and living x3 (none shared with another animal);
# its call, alarm, threat, swipe grunt and the chick's chirp are all derived from those five recordings:
#  ambient - the three calls (living 1-3), whole
#  call    - the herd's contact call: living 2 and 1 a little lower (0.88 / 0.92) and low-passed - fuller, carrying
#  alarm   - the bark as the herd bolts: the onsets of living 3 and the hurt cry played higher through a high-pass
#  threat  - the bluff's hiss: living 1 lower (0.8) with a fast tremolo (a rattle), and the death cry's first second
#            lower (0.85), high-passed and rattled - the "meat-eater" voice it puts on
#  attack  - the swipe grunt: the sharp onsets (~0.35-0.4 s) of the hurt cry and living 2
#  hurt    - the hurt cry, whole (and pitched up a little in sounds.json);  death - the death cry, whole
#  chirp   - a chick: living 1 and 3 played much higher (1.6 / 1.7)
#  step    - footfalls of a ~150 kg biped from the shared stomp recordings (between the Gallimimus and the Herrerasaurus)
LIGHT_STEPS['chilesaurus'] = 1.52
_CH = 'chilesaurus'
VOICE.update({
    **{('chilesaurus', f'ambient{i}'): (dino(_CH, f'living_{i}'), 1.0, '') for i in range(1, 4)},
    ('chilesaurus', 'call1'): (dino(_CH, 'living_2'), 0.88, 'lowpass=f=3200'),
    ('chilesaurus', 'call2'): (dino(_CH, 'living_1'), 0.92, 'lowpass=f=3200'),
    ('chilesaurus', 'alarm1'): (dino(_CH, 'living_3'), 1.25, 'highpass=f=450,atrim=0:0.9'),
    ('chilesaurus', 'alarm2'): (dino(_CH, 'hurt_1'), 1.2, 'highpass=f=450'),
    ('chilesaurus', 'threat1'): (dino(_CH, 'living_1'), 0.8, 'tremolo=f=13:d=0.5'),
    ('chilesaurus', 'threat2'): (dino(_CH, 'death_1'), 0.85, 'highpass=f=180,atrim=0:1.1,tremolo=f=11:d=0.45'),
    ('chilesaurus', 'attack1'): (dino(_CH, 'hurt_1'), 0.95, 'atrim=0:0.35'),
    ('chilesaurus', 'attack2'): (dino(_CH, 'living_2'), 1.1, 'atrim=0:0.4'),
    ('chilesaurus', 'hurt1'): (dino(_CH, 'hurt_1'), 1.0, ''),
    ('chilesaurus', 'death1'): (dino(_CH, 'death_1'), 1.0, ''),
    ('chilesaurus', 'chirp1'): (dino(_CH, 'living_1'), 1.6, ''),
    ('chilesaurus', 'chirp2'): (dino(_CH, 'living_3'), 1.7, ''),
})
EVENTS.update({
    'entity.chilesaurus.ambient': [f'chilesaurus/ambient{i}' for i in range(1, 4)],
    'entity.chilesaurus.call': ['chilesaurus/call1', 'chilesaurus/call2'],
    'entity.chilesaurus.alarm': ['chilesaurus/alarm1', 'chilesaurus/alarm2'],
    'entity.chilesaurus.threat': ['chilesaurus/threat1', 'chilesaurus/threat2', ('chilesaurus/threat1', 1.08)],
    'entity.chilesaurus.attack': ['chilesaurus/attack1', 'chilesaurus/attack2'],
    'entity.chilesaurus.hurt': ['chilesaurus/hurt1', ('chilesaurus/hurt1', 1.1), ('chilesaurus/hurt1', 0.92)],
    'entity.chilesaurus.death': ['chilesaurus/death1', ('chilesaurus/death1', 1.06)],
    'entity.chilesaurus.chirp': ['chilesaurus/chirp1', 'chilesaurus/chirp2'],
})
NEW_EVENTS.update({
    'entity.chilesaurus.ambient': 24, 'entity.chilesaurus.call': 48, 'entity.chilesaurus.alarm': 40, 'entity.chilesaurus.threat': 24,
    'entity.chilesaurus.attack': 16, 'entity.chilesaurus.hurt': 24, 'entity.chilesaurus.death': 32, 'entity.chilesaurus.chirp': 12,
    'entity.chilesaurus.step': 16, 'entity.chilesaurus.step_run': 16,
})

# Maiasaura: the library's maiasaura folder has calling, death x3, hurt x2, living x4 and a threat call (none of them
# shared with another animal). Everything else is derived from those recordings only:
#  ambient - the four calls (living 1-4), whole
#  call    - the herd's contact call: calling played a little lower (0.92) and living 2 lower still (0.88), softened
#            (low-pass): fuller, carrying further
#  alarm   - the far-carrying alarm: calling, whole; and a shorter honk on the run: calling played higher (1.1)
#  threat  - mobbing an egg thief: the threat call, whole, and lower (0.9) with a fast tremolo - the colony's honking
#  attack  - the strike: the sharp onsets (the first ~0.5-0.6 s) of hurt 2 and the threat, played higher
#  hurt    - the two hurt cries, whole, and hurt 1 a little higher;  death - the three death cries, whole
#  calf    - a calf's squeak: living 3 and 4 played much higher (1.5-1.55), thinned (high-pass)
#  beg     - a nestling begging to be fed: living 1 and 2 played higher still (1.7-1.75), with a quick tremolo (the
#            wavering cheep of a hungry chick)
#  feed    - an adult bringing food to the nest: living 4 and 2 played low (0.8 / 0.76) and muffled (low-pass) - the soft,
#            low grunt it gives as it lowers its head to the nestling
#  step    - the shared stomp recordings at a mid-sized duck-bill's pitch (1.05)
HEAVY_STEPS['maiasaura'] = 1.05
_MA = 'maiasaura'
VOICE.update({
    **{('maiasaura', f'ambient{i}'): (dino(_MA, f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('maiasaura', 'call1'): (dino(_MA, 'calling'), 0.92, 'lowpass=f=2600'),
    ('maiasaura', 'call2'): (dino(_MA, 'living_2'), 0.88, 'lowpass=f=2400'),
    ('maiasaura', 'alarm1'): (dino(_MA, 'calling'), 1.0, ''),
    ('maiasaura', 'alarm2'): (dino(_MA, 'calling'), 1.1, 'highpass=f=120'),
    ('maiasaura', 'threat1'): (dino(_MA, 'threat'), 1.0, ''),
    ('maiasaura', 'threat2'): (dino(_MA, 'threat'), 0.9, 'tremolo=f=11:d=0.45'),
    ('maiasaura', 'attack1'): (dino(_MA, 'hurt_2'), 1.12, 'atrim=0:0.6'),
    ('maiasaura', 'attack2'): (dino(_MA, 'threat'), 1.15, 'atrim=0:0.5'),
    ('maiasaura', 'hurt1'): (dino(_MA, 'hurt_1'), 1.0, ''),
    ('maiasaura', 'hurt2'): (dino(_MA, 'hurt_2'), 1.0, ''),
    ('maiasaura', 'hurt3'): (dino(_MA, 'hurt_1'), 1.08, ''),
    **{('maiasaura', f'death{i}'): (dino(_MA, f'death_{i}'), 1.0, '') for i in (1, 2, 3)},
    ('maiasaura', 'calf1'): (dino(_MA, 'living_3'), 1.5, 'highpass=f=200'),
    ('maiasaura', 'calf2'): (dino(_MA, 'living_4'), 1.55, 'highpass=f=200'),
    ('maiasaura', 'beg1'): (dino(_MA, 'living_1'), 1.7, 'highpass=f=260,tremolo=f=9:d=0.35'),
    ('maiasaura', 'beg2'): (dino(_MA, 'living_2'), 1.75, 'highpass=f=260,tremolo=f=8:d=0.35'),
    ('maiasaura', 'feed1'): (dino(_MA, 'living_4'), 0.8, 'lowpass=f=900'),
    ('maiasaura', 'feed2'): (dino(_MA, 'living_2'), 0.76, 'lowpass=f=800'),
})
EVENTS.update({
    'entity.maiasaura.ambient': [f'maiasaura/ambient{i}' for i in range(1, 5)],
    'entity.maiasaura.call': ['maiasaura/call1', 'maiasaura/call2', ('maiasaura/call1', 0.95)],
    'entity.maiasaura.alarm': ['maiasaura/alarm1', 'maiasaura/alarm2'],
    'entity.maiasaura.threat': ['maiasaura/threat1', 'maiasaura/threat2', ('maiasaura/threat1', 1.06)],
    'entity.maiasaura.attack': ['maiasaura/attack1', 'maiasaura/attack2'],
    'entity.maiasaura.hurt': [f'maiasaura/hurt{i}' for i in range(1, 4)],
    'entity.maiasaura.death': ['maiasaura/death1', 'maiasaura/death2', 'maiasaura/death3'],
    'entity.maiasaura.calf': ['maiasaura/calf1', 'maiasaura/calf2'],
    'entity.maiasaura.beg': ['maiasaura/beg1', 'maiasaura/beg2'],
    'entity.maiasaura.feed': ['maiasaura/feed1', 'maiasaura/feed2'],
})
NEW_EVENTS.update({
    'entity.maiasaura.ambient': 32, 'entity.maiasaura.call': 128, 'entity.maiasaura.alarm': 192, 'entity.maiasaura.threat': 64,
    'entity.maiasaura.attack': 32, 'entity.maiasaura.hurt': 40, 'entity.maiasaura.death': 56, 'entity.maiasaura.calf': 16,
    'entity.maiasaura.beg': 16, 'entity.maiasaura.feed': 16, 'entity.maiasaura.step': 32,
})

# Arsinoitherium: the library's arsinoitherium folder has death, hurt x2, living x7 and threat (48 kHz). threat_1 is the
# same recording as living_6 (re-encoded), so living 6 is not used again in the ambient set; hurt_1 and hurt_2 are
# byte-identical to the Elasmotherium's hurt_1 / hurt_2 - here they are played lower and darker (a low-pass and a boost
# round 180 Hz: a deeper, heavier body) so the two animals don't sound alike. Everything else is derived from its own
# recordings only:
#  ambient - living 1, 2, 3, 4, 5 and 7, whole
#  bellow  - the territorial bellow (ROAR): living 1, the threat and living 3 played much lower (0.78 / 0.8 / 0.76) with
#            a short, hollow double echo and a low-pass - the resonant, far-carrying call (the hollow horns as resonating
#            chambers is a speculation: Andrews 1906's open question, the BBC's "loud mating calls")
#  threat  - the warning: the threat, whole; lower (0.92) with a slow tremolo (the rumbling snort); living 4 lower (0.9)
#  attack  - the horn butt and the shove: the sharp onsets (~0.45-0.5 s) of living 4 and the threat, a little higher
#  mate    - the courting call: living 3 and living 7 a little lower (0.94 / 0.92) with a slow vibrato, softened
#  hurt    - hurt 1 and 2 lower and darker (see above), and hurt 1 lower still
#  death   - the death cry, whole
#  calf    - a calf's bleat: living 2 and living 5 played much higher (1.55 / 1.6), thinned (high-pass)
#  step    - the shared stomp recordings at a heavy, rhino-sized pitch (0.98)
HEAVY_STEPS['arsinoitherium'] = 0.98
_AR = 'arsinoitherium'
_AR_HURT = 'lowpass=f=3200,equalizer=f=180:t=q:w=1:g=5'
_AR_BELLOW = 'aecho=0.8:0.75:38|71:0.32|0.2,lowpass=f=1900'
VOICE.update({
    **{('arsinoitherium', f'ambient{i}'): (dino(_AR, f'living_{n}'), 1.0, '') for i, n in enumerate((1, 2, 3, 4, 5, 7), 1)},
    ('arsinoitherium', 'bellow1'): (dino(_AR, 'living_1'), 0.78, _AR_BELLOW),
    ('arsinoitherium', 'bellow2'): (dino(_AR, 'threat_1'), 0.8, _AR_BELLOW),
    ('arsinoitherium', 'bellow3'): (dino(_AR, 'living_3'), 0.76, _AR_BELLOW),
    ('arsinoitherium', 'threat1'): (dino(_AR, 'threat_1'), 1.0, ''),
    ('arsinoitherium', 'threat2'): (dino(_AR, 'threat_1'), 0.92, 'tremolo=f=6.5:d=0.35'),
    ('arsinoitherium', 'threat3'): (dino(_AR, 'living_4'), 0.9, ''),
    ('arsinoitherium', 'attack1'): (dino(_AR, 'living_4'), 1.08, 'atrim=0:0.45'),
    ('arsinoitherium', 'attack2'): (dino(_AR, 'threat_1'), 1.1, 'atrim=0:0.5'),
    ('arsinoitherium', 'mate1'): (dino(_AR, 'living_3'), 0.94, 'vibrato=f=5:d=0.25,lowpass=f=3000'),
    ('arsinoitherium', 'mate2'): (dino(_AR, 'living_7'), 0.92, 'vibrato=f=4.5:d=0.25,lowpass=f=2800'),
    ('arsinoitherium', 'hurt1'): (dino(_AR, 'hurt_1'), 0.9, _AR_HURT),
    ('arsinoitherium', 'hurt2'): (dino(_AR, 'hurt_2'), 0.88, _AR_HURT),
    ('arsinoitherium', 'hurt3'): (dino(_AR, 'hurt_1'), 0.82, _AR_HURT),
    ('arsinoitherium', 'death1'): (dino(_AR, 'death_1'), 1.0, ''),
    ('arsinoitherium', 'calf1'): (dino(_AR, 'living_2'), 1.55, 'highpass=f=200'),
    ('arsinoitherium', 'calf2'): (dino(_AR, 'living_5'), 1.6, 'highpass=f=200'),
})
EVENTS.update({
    'entity.arsinoitherium.ambient': [f'arsinoitherium/ambient{i}' for i in range(1, 7)],
    'entity.arsinoitherium.bellow': ['arsinoitherium/bellow1', 'arsinoitherium/bellow2', 'arsinoitherium/bellow3'],
    'entity.arsinoitherium.threat': ['arsinoitherium/threat1', 'arsinoitherium/threat2', 'arsinoitherium/threat3'],
    'entity.arsinoitherium.attack': ['arsinoitherium/attack1', 'arsinoitherium/attack2'],
    'entity.arsinoitherium.hurt': ['arsinoitherium/hurt1', 'arsinoitherium/hurt2', 'arsinoitherium/hurt3'],
    'entity.arsinoitherium.death': ['arsinoitherium/death1', ('arsinoitherium/death1', 0.94)],
    'entity.arsinoitherium.calf': ['arsinoitherium/calf1', 'arsinoitherium/calf2'],
    'entity.arsinoitherium.mate': ['arsinoitherium/mate1', 'arsinoitherium/mate2'],
})
NEW_EVENTS.update({
    'entity.arsinoitherium.ambient': 32, 'entity.arsinoitherium.bellow': 128, 'entity.arsinoitherium.threat': 40,
    'entity.arsinoitherium.attack': 32, 'entity.arsinoitherium.hurt': 40, 'entity.arsinoitherium.death': 56,
    'entity.arsinoitherium.calf': 16, 'entity.arsinoitherium.mate': 64, 'entity.arsinoitherium.step': 32,
})

# Chasmosaurus: the library's chasmosaurus folder has death, hurt x3, living x5 and threat (44.1 kHz; none of them
# shared with another animal). Everything else is derived from those recordings only:
#  ambient - the five living calls, whole
#  bellow  - the herd call / the alarm (ROAR): the threat played lower (0.88) and living 4 lower still (0.84), both
#            softened (low-pass): a fuller, far-carrying bellow
#  threat  - the frill display's warning: the threat, whole, and lower (0.94) with a slow tremolo - the rumbling snort
#  attack  - the horn thrust / the beak bite: the sharp onsets (~0.4-0.5 s) of hurt 2 and the threat, played higher
#  mate    - the courting male's call: living 3 and living 1 played a little lower (0.93 / 0.9) with a slow vibrato,
#            softened - a crooning, wavering moan
#  hurt    - the three hurt cries, whole;  death - the death cry, whole
#  calf    - a calf's bleat: living 2 and living 5 played much higher (1.6 / 1.65), thinned (high-pass)
#  step    - the shared stomp recordings at a mid-sized ceratopsian's pitch (1.04)
HEAVY_STEPS['chasmosaurus'] = 1.04
_CH = 'chasmosaurus'
VOICE.update({
    **{('chasmosaurus', f'ambient{i}'): (dino(_CH, f'living_{i}'), 1.0, '') for i in range(1, 6)},
    ('chasmosaurus', 'bellow1'): (dino(_CH, 'threat'), 0.88, 'lowpass=f=2600'),
    ('chasmosaurus', 'bellow2'): (dino(_CH, 'living_4'), 0.84, 'lowpass=f=2400'),
    ('chasmosaurus', 'threat1'): (dino(_CH, 'threat'), 1.0, ''),
    ('chasmosaurus', 'threat2'): (dino(_CH, 'threat'), 0.94, 'tremolo=f=7:d=0.35'),
    ('chasmosaurus', 'attack1'): (dino(_CH, 'hurt_2'), 1.12, 'atrim=0:0.45'),
    ('chasmosaurus', 'attack2'): (dino(_CH, 'threat'), 1.15, 'atrim=0:0.5'),
    ('chasmosaurus', 'mate1'): (dino(_CH, 'living_3'), 0.93, 'vibrato=f=5:d=0.25,lowpass=f=3000'),
    ('chasmosaurus', 'mate2'): (dino(_CH, 'living_1'), 0.9, 'vibrato=f=4.5:d=0.25,lowpass=f=2800'),
    **{('chasmosaurus', f'hurt{i}'): (dino(_CH, f'hurt_{i}'), 1.0, '') for i in (1, 2, 3)},
    ('chasmosaurus', 'death1'): (dino(_CH, 'death'), 1.0, ''),
    ('chasmosaurus', 'calf1'): (dino(_CH, 'living_2'), 1.6, 'highpass=f=200'),
    ('chasmosaurus', 'calf2'): (dino(_CH, 'living_5'), 1.65, 'highpass=f=200'),
})
EVENTS.update({
    'entity.chasmosaurus.ambient': [f'chasmosaurus/ambient{i}' for i in range(1, 6)],
    'entity.chasmosaurus.bellow': ['chasmosaurus/bellow1', 'chasmosaurus/bellow2'],
    'entity.chasmosaurus.threat': ['chasmosaurus/threat1', 'chasmosaurus/threat2', ('chasmosaurus/threat1', 1.06)],
    'entity.chasmosaurus.attack': ['chasmosaurus/attack1', 'chasmosaurus/attack2'],
    'entity.chasmosaurus.hurt': [f'chasmosaurus/hurt{i}' for i in range(1, 4)],
    'entity.chasmosaurus.death': ['chasmosaurus/death1', ('chasmosaurus/death1', 0.94)],
    'entity.chasmosaurus.calf': ['chasmosaurus/calf1', 'chasmosaurus/calf2'],
    'entity.chasmosaurus.mate': ['chasmosaurus/mate1', 'chasmosaurus/mate2'],
})
NEW_EVENTS.update({
    'entity.chasmosaurus.ambient': 32, 'entity.chasmosaurus.bellow': 96, 'entity.chasmosaurus.threat': 40,
    'entity.chasmosaurus.attack': 32, 'entity.chasmosaurus.hurt': 40, 'entity.chasmosaurus.death': 56, 'entity.chasmosaurus.calf': 16,
    'entity.chasmosaurus.mate': 64, 'entity.chasmosaurus.step': 32,
})

# Megatherium: the library's megatherium folder has death, hurt x2, living x5 and threat x2 (48 kHz; none of them shared
# with another animal). Everything else is derived from those recordings only:
#  ambient - the five living calls, whole
#  bellow  - the rearing roar (ROAR): threat 2 and threat 1 played lower (0.9 / 0.86), softened (low-pass) - a deep,
#            far-carrying bellow from up on the tripod
#  threat  - the warning (the display, facing a hunter): threat 1 whole, and threat 2 a little lower with a slow tremolo
#            - a huffing growl
#  attack  - the grunt of a claw blow: the sharp onsets (~0.5 s) of hurt 1 and threat 1, played higher
#  sniff   - nosing the air for a kill: living 4 and living 2 played higher (1.3 / 1.25), thinned (high-pass) and cut
#            short, the second with a fast flutter - a snuffling
#  hurt    - the two hurt cries, whole;  death - the death cry, whole
#  calf    - a calf's bleat: living 2, living 4 and living 3 played much higher (1.6 / 1.55 / 1.5), thinned (high-pass)
#  step    - the shared stomp recordings at a 4-tonne animal's pitch (0.86: heavy, between the Carcharodontosaurus and the
#            Allosaurus)
HEAVY_STEPS['megatherium'] = 0.86
_MG = 'megatherium'
VOICE.update({
    **{('megatherium', f'ambient{i}'): (dino(_MG, f'living_{i}'), 1.0, '') for i in range(1, 6)},
    ('megatherium', 'bellow1'): (dino(_MG, 'threat_2'), 0.9, 'lowpass=f=2400'),
    ('megatherium', 'bellow2'): (dino(_MG, 'threat_1'), 0.86, 'lowpass=f=2600'),
    ('megatherium', 'threat1'): (dino(_MG, 'threat_1'), 1.0, ''),
    ('megatherium', 'threat2'): (dino(_MG, 'threat_2'), 0.95, 'tremolo=f=6:d=0.3'),
    ('megatherium', 'attack1'): (dino(_MG, 'hurt_1'), 1.1, 'atrim=0:0.5'),
    ('megatherium', 'attack2'): (dino(_MG, 'threat_1'), 1.12, 'atrim=0:0.55'),
    ('megatherium', 'sniff1'): (dino(_MG, 'living_4'), 1.3, 'highpass=f=300,atrim=0:0.45'),
    ('megatherium', 'sniff2'): (dino(_MG, 'living_2'), 1.25, 'highpass=f=250,atrim=0:0.5,tremolo=f=12:d=0.5'),
    **{('megatherium', f'hurt{i}'): (dino(_MG, f'hurt_{i}'), 1.0, '') for i in (1, 2)},
    ('megatherium', 'death1'): (dino(_MG, 'death'), 1.0, ''),
    ('megatherium', 'calf1'): (dino(_MG, 'living_2'), 1.6, 'highpass=f=200'),
    ('megatherium', 'calf2'): (dino(_MG, 'living_4'), 1.55, 'highpass=f=200'),
    ('megatherium', 'calf3'): (dino(_MG, 'living_3'), 1.5, 'highpass=f=200'),
})
EVENTS.update({
    'entity.megatherium.ambient': [f'megatherium/ambient{i}' for i in range(1, 6)],
    'entity.megatherium.bellow': ['megatherium/bellow1', 'megatherium/bellow2'],
    'entity.megatherium.threat': ['megatherium/threat1', 'megatherium/threat2', ('megatherium/threat1', 0.94)],
    'entity.megatherium.attack': ['megatherium/attack1', 'megatherium/attack2'],
    'entity.megatherium.sniff': ['megatherium/sniff1', 'megatherium/sniff2'],
    'entity.megatherium.hurt': ['megatherium/hurt1', 'megatherium/hurt2', ('megatherium/hurt1', 0.92)],
    'entity.megatherium.death': ['megatherium/death1', ('megatherium/death1', 0.94)],
    'entity.megatherium.calf': ['megatherium/calf1', 'megatherium/calf2', 'megatherium/calf3'],
})
NEW_EVENTS.update({
    'entity.megatherium.ambient': 32, 'entity.megatherium.bellow': 96, 'entity.megatherium.threat': 48,
    'entity.megatherium.attack': 32, 'entity.megatherium.sniff': 16, 'entity.megatherium.hurt': 40, 'entity.megatherium.death': 56,
    'entity.megatherium.calf': 16, 'entity.megatherium.step': 32,
})

# Troodon: the library's troodon folder has calling, death, hurt x3, living x3, mate_call and threat (48 kHz; none of them
# shared with another animal). Everything else is derived from those recordings only:
#  ambient   - the three living calls, whole
#  call      - the calling recording, whole, and a little deeper (0.92)
#  mate_call - the mate call, whole (courtship, the clutch; a tamed one's first call to its new owner)
#  alarm     - the calling recording and living 3 played higher (1.3 / 1.25) through a high-pass: the shriek as it bolts
#  threat    - the threat hiss, whole, and lower (0.9) with a fast tremolo: the rattling hiss over the clutch / in the light
#  attack    - the snap: the sharp onsets (~0.3-0.4 s) of the threat, living 1 and hurt 1, played higher
#  click     - the night hunters' soft contact clicks (Jurassic Park: The Game's dolphin-like clicks): the first ~0.1 s of
#              living 2 and living 1, played much higher (1.8 / 1.9), band-passed
#  hurt      - the three hurt cries, whole;  death - the death cry, whole, and lower (0.9) through a low-pass
#  chirp     - a hatchling: living 1 and 2 played much higher (1.55 / 1.6)
#  step      - light footfalls from the shared stomp recordings (a 50 kg runner: heavier than the Coelurus')
LIGHT_STEPS['troodon'] = 1.75
_TR = 'troodon'
VOICE.update({
    **{('troodon', f'ambient{i}'): (dino(_TR, f'living_{i}'), 1.0, '') for i in range(1, 4)},
    ('troodon', 'call1'): (dino(_TR, 'calling'), 1.0, ''),
    ('troodon', 'call2'): (dino(_TR, 'calling'), 0.92, ''),
    ('troodon', 'mate_call1'): (dino(_TR, 'mate_call'), 1.0, ''),
    ('troodon', 'alarm1'): (dino(_TR, 'calling'), 1.3, 'highpass=f=600'),
    ('troodon', 'alarm2'): (dino(_TR, 'living_3'), 1.25, 'highpass=f=600,atrim=0:1.4'),
    ('troodon', 'threat1'): (dino(_TR, 'threat'), 1.0, ''),
    ('troodon', 'threat2'): (dino(_TR, 'threat'), 0.9, 'tremolo=f=14:d=0.5'),
    ('troodon', 'attack1'): (dino(_TR, 'threat'), 1.2, 'atrim=0:0.4'),
    ('troodon', 'attack2'): (dino(_TR, 'living_1'), 1.25, 'atrim=0:0.35'),
    ('troodon', 'attack3'): (dino(_TR, 'hurt_1'), 1.15, 'atrim=0:0.35'),
    ('troodon', 'click1'): (dino(_TR, 'living_2'), 1.8, 'atrim=0:0.11,bandpass=f=3500:width_type=o:w=1.2'),
    ('troodon', 'click2'): (dino(_TR, 'living_1'), 1.9, 'atrim=0:0.1,bandpass=f=3800:width_type=o:w=1.2'),
    ('troodon', 'hurt1'): (dino(_TR, 'hurt_1'), 1.0, ''),
    ('troodon', 'hurt2'): (dino(_TR, 'hurt_2'), 1.0, ''),
    ('troodon', 'hurt3'): (dino(_TR, 'hurt_3'), 1.0, ''),
    ('troodon', 'death1'): (dino(_TR, 'death'), 1.0, ''),
    ('troodon', 'death2'): (dino(_TR, 'death'), 0.9, 'lowpass=f=5000'),
    ('troodon', 'chirp1'): (dino(_TR, 'living_1'), 1.55, ''),
    ('troodon', 'chirp2'): (dino(_TR, 'living_2'), 1.6, ''),
})
EVENTS.update({
    'entity.troodon.ambient': [f'troodon/ambient{i}' for i in range(1, 4)],
    'entity.troodon.call': ['troodon/call1', 'troodon/call2'],
    'entity.troodon.mate_call': ['troodon/mate_call1', ('troodon/mate_call1', 0.94)],
    'entity.troodon.alarm': ['troodon/alarm1', 'troodon/alarm2'],
    'entity.troodon.threat': ['troodon/threat1', 'troodon/threat2', ('troodon/threat1', 1.08)],
    'entity.troodon.attack': [f'troodon/attack{i}' for i in range(1, 4)],
    'entity.troodon.click': ['troodon/click1', 'troodon/click2', ('troodon/click1', 1.1)],
    'entity.troodon.hurt': [f'troodon/hurt{i}' for i in range(1, 4)],
    'entity.troodon.death': ['troodon/death1', 'troodon/death2'],
    'entity.troodon.chirp': ['troodon/chirp1', 'troodon/chirp2'],
})
NEW_EVENTS.update({
    'entity.troodon.ambient': 24, 'entity.troodon.call': 48, 'entity.troodon.mate_call': 40, 'entity.troodon.alarm': 32,
    'entity.troodon.threat': 24, 'entity.troodon.attack': 16, 'entity.troodon.click': 12, 'entity.troodon.hurt': 24,
    'entity.troodon.death': 32, 'entity.troodon.chirp': 12, 'entity.troodon.step': 16, 'entity.troodon.step_run': 16,
})

# Othnielia: the library's othnielia folder has only death, hurt and living x2 (none of them shared with another
# animal). Everything else is derived from those four recordings only:
#  ambient - the two calls (living 1-2), whole, and each once more a little higher / lower
#  call    - the contact call: living 1 and 2 played lower (0.9 / 0.88), fuller, carrying further
#  alarm   - the sentinel's shrill alarm: living 2 and 1 played higher (1.3 / 1.25) through a high-pass, and the warning
#            trill - living 2 higher still with two quick repeats (aecho) so it chatters
#  threat  - the cornered hiss: the hurt cry lower (0.85) with a fast tremolo, and living 1 lower with a slower one
#  attack  - the kick's squeak: the sharp onsets (the first ~0.3-0.35 s) of the hurt cry and living 2, played higher
#  hurt    - the hurt cry, whole (and higher as a second file);  death - the death cry, whole, and a little lower
#  chirp   - a hatchling: living 1 and 2 played much higher (1.6 / 1.65)
#  (footsteps: the step sound of the block it runs on, like the Hypsilophodon's)
_OT = 'othnielia'
VOICE.update({
    ('othnielia', 'ambient1'): (dino(_OT, 'living_1'), 1.0, ''),
    ('othnielia', 'ambient2'): (dino(_OT, 'living_2'), 1.0, ''),
    ('othnielia', 'ambient3'): (dino(_OT, 'living_1'), 1.08, 'highpass=f=180'),
    ('othnielia', 'ambient4'): (dino(_OT, 'living_2'), 0.94, ''),
    ('othnielia', 'call1'): (dino(_OT, 'living_1'), 0.9, ''),
    ('othnielia', 'call2'): (dino(_OT, 'living_2'), 0.88, ''),
    ('othnielia', 'alarm1'): (dino(_OT, 'living_2'), 1.3, 'highpass=f=600'),
    ('othnielia', 'alarm2'): (dino(_OT, 'living_1'), 1.25, 'highpass=f=500'),
    ('othnielia', 'alarm3'): (dino(_OT, 'living_2'), 1.4, 'highpass=f=650,aecho=0.8:0.85:110|220:0.6|0.4'),
    ('othnielia', 'threat1'): (dino(_OT, 'hurt_1'), 0.85, 'tremolo=f=14:d=0.5'),
    ('othnielia', 'threat2'): (dino(_OT, 'living_1'), 0.8, 'tremolo=f=9:d=0.4'),
    ('othnielia', 'attack1'): (dino(_OT, 'hurt_1'), 1.2, 'atrim=0:0.35'),
    ('othnielia', 'attack2'): (dino(_OT, 'living_2'), 1.15, 'atrim=0:0.3'),
    ('othnielia', 'hurt1'): (dino(_OT, 'hurt_1'), 1.0, ''),
    ('othnielia', 'hurt2'): (dino(_OT, 'hurt_1'), 1.1, ''),
    ('othnielia', 'death1'): (dino(_OT, 'death_1'), 1.0, ''),
    ('othnielia', 'death2'): (dino(_OT, 'death_1'), 0.92, ''),
    ('othnielia', 'chirp1'): (dino(_OT, 'living_1'), 1.6, ''),
    ('othnielia', 'chirp2'): (dino(_OT, 'living_2'), 1.65, ''),
})
EVENTS.update({
    'entity.othnielia.ambient': [f'othnielia/ambient{i}' for i in range(1, 5)],
    'entity.othnielia.call': ['othnielia/call1', 'othnielia/call2'],
    'entity.othnielia.alarm': ['othnielia/alarm1', 'othnielia/alarm2', 'othnielia/alarm3'],
    'entity.othnielia.threat': ['othnielia/threat1', 'othnielia/threat2'],
    'entity.othnielia.attack': ['othnielia/attack1', 'othnielia/attack2'],
    'entity.othnielia.hurt': ['othnielia/hurt1', 'othnielia/hurt2', ('othnielia/hurt1', 1.06)],
    'entity.othnielia.death': ['othnielia/death1', 'othnielia/death2'],
    'entity.othnielia.chirp': ['othnielia/chirp1', 'othnielia/chirp2'],
})
NEW_EVENTS.update({
    'entity.othnielia.ambient': 16, 'entity.othnielia.call': 32, 'entity.othnielia.alarm': 48, 'entity.othnielia.threat': 16,
    'entity.othnielia.attack': 16, 'entity.othnielia.hurt': 16, 'entity.othnielia.death': 16, 'entity.othnielia.chirp': 12,
})

# Ornithomimus: the library's ornithomimus folder has death x1, hurt x3 and living x4 (none of them shared with another
# animal - checked by checksum). Everything else is derived from those recordings only:
#  ambient - the four calls (living 1-4), whole (living 1 is a run of clucks: the flock's chatter)
#  call    - the contact / courtship call: living 2 and 4 played a little lower (0.88-0.9), fuller, carrying further
#  alarm   - the shrill honk as the flock bolts: living 3 and 4 played higher (1.22 / 1.28) through a high-pass
#  threat  - the hiss of the wing display when cornered: hurt 3 lower (0.82) through a low-pass with a fast tremolo, and
#            living 2 lower (0.8) with a slower tremolo - a rattling hiss
#  attack  - the grunt of the peck and kick: the onsets (the first ~0.3 s) of hurt 1 and living 4, played higher
#  hurt    - the three hurt cries, whole;  death - the death cry whole, and a second one lower (0.9) and duller
#  chick   - a chick's peep: living 1 and 4 played much higher (1.55-1.6) through a high-pass
#  step    - light, quick footfalls from the shared stomp recordings, played high (a 170 kg runner)
LIGHT_STEPS['ornithomimus'] = 1.6
_OR = 'ornithomimus'
VOICE.update({
    **{('ornithomimus', f'ambient{i}'): (dino(_OR, f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('ornithomimus', 'call1'): (dino(_OR, 'living_2'), 0.88, ''),
    ('ornithomimus', 'call2'): (dino(_OR, 'living_4'), 0.9, ''),
    ('ornithomimus', 'alarm1'): (dino(_OR, 'living_3'), 1.22, 'highpass=f=450'),
    ('ornithomimus', 'alarm2'): (dino(_OR, 'living_4'), 1.28, 'highpass=f=450'),
    ('ornithomimus', 'threat1'): (dino(_OR, 'hurt_3'), 0.82, 'lowpass=f=3200,tremolo=f=13:d=0.5'),
    ('ornithomimus', 'threat2'): (dino(_OR, 'living_2'), 0.8, 'tremolo=f=9:d=0.45'),
    ('ornithomimus', 'attack1'): (dino(_OR, 'hurt_1'), 1.15, 'atrim=0:0.3'),
    ('ornithomimus', 'attack2'): (dino(_OR, 'living_4'), 1.2, 'atrim=0:0.3'),
    ('ornithomimus', 'hurt1'): (dino(_OR, 'hurt_1'), 1.0, ''),
    ('ornithomimus', 'hurt2'): (dino(_OR, 'hurt_2'), 1.0, ''),
    ('ornithomimus', 'hurt3'): (dino(_OR, 'hurt_3'), 1.0, ''),
    ('ornithomimus', 'death1'): (dino(_OR, 'death_1'), 1.0, ''),
    ('ornithomimus', 'death2'): (dino(_OR, 'death_1'), 0.9, 'lowpass=f=3500'),
    ('ornithomimus', 'chick1'): (dino(_OR, 'living_1'), 1.55, 'highpass=f=300'),
    ('ornithomimus', 'chick2'): (dino(_OR, 'living_4'), 1.6, 'highpass=f=300'),
})
EVENTS.update({
    'entity.ornithomimus.ambient': [f'ornithomimus/ambient{i}' for i in range(1, 5)],
    'entity.ornithomimus.call': ['ornithomimus/call1', 'ornithomimus/call2', ('ornithomimus/call1', 1.06)],
    'entity.ornithomimus.alarm': ['ornithomimus/alarm1', 'ornithomimus/alarm2'],
    'entity.ornithomimus.threat': ['ornithomimus/threat1', 'ornithomimus/threat2'],
    'entity.ornithomimus.attack': ['ornithomimus/attack1', 'ornithomimus/attack2'],
    'entity.ornithomimus.hurt': ['ornithomimus/hurt1', 'ornithomimus/hurt2', 'ornithomimus/hurt3'],
    'entity.ornithomimus.death': ['ornithomimus/death1', 'ornithomimus/death2'],
    'entity.ornithomimus.chick': ['ornithomimus/chick1', 'ornithomimus/chick2'],
})
NEW_EVENTS.update({
    'entity.ornithomimus.ambient': 24, 'entity.ornithomimus.call': 48, 'entity.ornithomimus.alarm': 48,
    'entity.ornithomimus.threat': 24, 'entity.ornithomimus.attack': 16, 'entity.ornithomimus.hurt': 24,
    'entity.ornithomimus.death': 32, 'entity.ornithomimus.chick': 12,
    'entity.ornithomimus.step': 16, 'entity.ornithomimus.step_run': 20,
})

# Alvarezsaurus: the library's alvarezsaurus folder has calling, death, hurt x3, living x5, mate_call and a threat call
# (none of them shared with another animal; but calling and living_3 are the same recording, byte for byte - so the
# ambient keeps living_3 as it is and the call is a reworked calling: lower, fuller and longer). Everything else is
# derived from these recordings only:
#  ambient - living 1-5, whole (high, bird-like peeps and trills)
#  call    - the flock's contact call: calling played lower (0.9) and fuller (low shelf up, highs down), and the
#            mate call whole (four rising notes: also its courtship)
#  alarm   - the flock alarm as it bolts: living 2 and the threat call played higher (1.3 / 1.22) through a high-pass
#  threat  - the threat call whole, and lower (0.9) with a fast tremolo: the rattle of a cornered animal
#  attack  - the snap / claw strike: the sharp onsets (first ~0.3-0.4 s) of the threat, hurt 3 and living 4, higher
#  hurt    - the three hurt cries, whole;  death - the death cry whole, and lower (0.92) and darker
#  chirp   - a hatchling: living 1 and 5 played much higher (1.6 / 1.55)
#  snuffle - while it digs: short, soft, low-passed grunts cut from living 5 and living 2, played lower (0.85 / 0.9)
#  step    - tiny, quick footfalls from the shared stomp recordings, played very high (a ~3 kg runner)
LIGHT_STEPS['alvarezsaurus'] = 2.15
_AL = 'alvarezsaurus'
VOICE.update({
    **{('alvarezsaurus', f'ambient{i}'): (dino(_AL, f'living_{i}'), 1.0, '') for i in range(1, 6)},
    ('alvarezsaurus', 'call1'): (dino(_AL, 'calling'), 0.9, 'bass=g=5:f=500,treble=g=-4:f=5000,apad=pad_dur=0.12'),
    ('alvarezsaurus', 'call2'): (dino(_AL, 'mate_call'), 1.0, ''),
    ('alvarezsaurus', 'alarm1'): (dino(_AL, 'living_2'), 1.3, 'highpass=f=600'),
    ('alvarezsaurus', 'alarm2'): (dino(_AL, 'threat'), 1.22, 'highpass=f=600'),
    ('alvarezsaurus', 'threat1'): (dino(_AL, 'threat'), 1.0, ''),
    ('alvarezsaurus', 'threat2'): (dino(_AL, 'threat'), 0.9, 'tremolo=f=16:d=0.5'),
    ('alvarezsaurus', 'attack1'): (dino(_AL, 'threat'), 1.2, 'atrim=0:0.4'),
    ('alvarezsaurus', 'attack2'): (dino(_AL, 'hurt_3'), 1.15, 'atrim=0:0.3'),
    ('alvarezsaurus', 'attack3'): (dino(_AL, 'living_4'), 1.3, 'atrim=0:0.35'),
    ('alvarezsaurus', 'hurt1'): (dino(_AL, 'hurt_1'), 1.0, ''),
    ('alvarezsaurus', 'hurt2'): (dino(_AL, 'hurt_2'), 1.0, ''),
    ('alvarezsaurus', 'hurt3'): (dino(_AL, 'hurt_3'), 1.0, ''),
    ('alvarezsaurus', 'death1'): (dino(_AL, 'death'), 1.0, ''),
    ('alvarezsaurus', 'death2'): (dino(_AL, 'death'), 0.92, 'lowpass=f=4500'),
    ('alvarezsaurus', 'chirp1'): (dino(_AL, 'living_1'), 1.6, ''),
    ('alvarezsaurus', 'chirp2'): (dino(_AL, 'living_5'), 1.55, ''),
    ('alvarezsaurus', 'snuffle1'): (dino(_AL, 'living_5'), 0.85, 'lowpass=f=2200,atrim=0:0.4'),
    ('alvarezsaurus', 'snuffle2'): (dino(_AL, 'living_2'), 0.9, 'lowpass=f=2200,atrim=0.12:0.47'),
})
EVENTS.update({
    'entity.alvarezsaurus.ambient': [f'alvarezsaurus/ambient{i}' for i in range(1, 6)],
    'entity.alvarezsaurus.call': ['alvarezsaurus/call1', 'alvarezsaurus/call2'],
    'entity.alvarezsaurus.alarm': ['alvarezsaurus/alarm1', 'alvarezsaurus/alarm2'],
    'entity.alvarezsaurus.threat': ['alvarezsaurus/threat1', 'alvarezsaurus/threat2'],
    'entity.alvarezsaurus.attack': [f'alvarezsaurus/attack{i}' for i in range(1, 4)],
    'entity.alvarezsaurus.hurt': [f'alvarezsaurus/hurt{i}' for i in range(1, 4)],
    'entity.alvarezsaurus.death': ['alvarezsaurus/death1', 'alvarezsaurus/death2'],
    'entity.alvarezsaurus.chirp': ['alvarezsaurus/chirp1', 'alvarezsaurus/chirp2'],
    'entity.alvarezsaurus.snuffle': ['alvarezsaurus/snuffle1', 'alvarezsaurus/snuffle2', ('alvarezsaurus/snuffle1', 1.1)],
})
NEW_EVENTS.update({
    'entity.alvarezsaurus.ambient': 20, 'entity.alvarezsaurus.call': 40, 'entity.alvarezsaurus.alarm': 32,
    'entity.alvarezsaurus.threat': 20, 'entity.alvarezsaurus.attack': 12, 'entity.alvarezsaurus.hurt': 20,
    'entity.alvarezsaurus.death': 24, 'entity.alvarezsaurus.chirp': 10, 'entity.alvarezsaurus.snuffle': 8,
    'entity.alvarezsaurus.step': 12, 'entity.alvarezsaurus.step_run': 12,
})

# Leaellynasaura: the library's leaellynasaura folder has death x2, hurt x2 and living x4 (short trills and chirrups;
# none shared with another animal). Everything else is derived from those recordings only:
#  ambient - the four living calls, whole
#  call    - the clan's contact trill: living 1 and 3 a little lower (0.9 / 0.92) with a short echo (calling through the
#            forest in the dark)
#  alarm   - the loud alarm: living 2 and 4 played higher (1.3 / 1.25) through a high-pass, doubled by a tight echo
#  chirp   - the sentry's soft "all clear" clicks: the first ~0.12-0.15 s of living 3 and 4, played higher (1.6-1.7),
#            high-passed - quick clicks
#  threat  - the hiss of a cornered one: hurt 2 high-passed (1.2 kHz) with a fast tremolo, and living 1 lower with one
#  attack  - the snap of the beak / kick: the onsets of hurt 1 and living 2, higher
#  hurt    - the two hurt cries, whole;  death - the two death cries, whole
#  (footsteps: the block it walks on - the crunch of snow - as the Hypsilophodon's)
_LE = 'leaellynasaura'
VOICE.update({
    **{('leaellynasaura', f'ambient{i}'): (dino(_LE, f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('leaellynasaura', 'call1'): (dino(_LE, 'living_1'), 0.9, 'aecho=0.8:0.5:70:0.25'),
    ('leaellynasaura', 'call2'): (dino(_LE, 'living_3'), 0.92, 'aecho=0.8:0.5:70:0.25'),
    ('leaellynasaura', 'alarm1'): (dino(_LE, 'living_2'), 1.3, 'highpass=f=500,aecho=0.9:0.7:45:0.45'),
    ('leaellynasaura', 'alarm2'): (dino(_LE, 'living_4'), 1.25, 'highpass=f=500,aecho=0.9:0.7:45:0.45'),
    ('leaellynasaura', 'chirp1'): (dino(_LE, 'living_3'), 1.65, 'atrim=0:0.13,highpass=f=800'),
    ('leaellynasaura', 'chirp2'): (dino(_LE, 'living_4'), 1.7, 'atrim=0:0.12,highpass=f=800'),
    ('leaellynasaura', 'threat1'): (dino(_LE, 'hurt_2'), 1.05, 'highpass=f=1200,tremolo=f=16:d=0.5'),
    ('leaellynasaura', 'threat2'): (dino(_LE, 'living_1'), 0.85, 'highpass=f=900,tremolo=f=14:d=0.5'),
    ('leaellynasaura', 'attack1'): (dino(_LE, 'hurt_1'), 1.2, 'atrim=0:0.35'),
    ('leaellynasaura', 'attack2'): (dino(_LE, 'living_2'), 1.15, 'atrim=0:0.3'),
    ('leaellynasaura', 'hurt1'): (dino(_LE, 'hurt_1'), 1.0, ''),
    ('leaellynasaura', 'hurt2'): (dino(_LE, 'hurt_2'), 1.0, ''),
    ('leaellynasaura', 'death1'): (dino(_LE, 'death_1'), 1.0, ''),
    ('leaellynasaura', 'death2'): (dino(_LE, 'death_2'), 1.0, ''),
})
EVENTS.update({
    'entity.leaellynasaura.ambient': [f'leaellynasaura/ambient{i}' for i in range(1, 5)],
    'entity.leaellynasaura.call': ['leaellynasaura/call1', 'leaellynasaura/call2'],
    'entity.leaellynasaura.alarm': ['leaellynasaura/alarm1', 'leaellynasaura/alarm2'],
    'entity.leaellynasaura.chirp': ['leaellynasaura/chirp1', 'leaellynasaura/chirp2', ('leaellynasaura/chirp1', 1.08)],
    'entity.leaellynasaura.threat': ['leaellynasaura/threat1', 'leaellynasaura/threat2'],
    'entity.leaellynasaura.attack': ['leaellynasaura/attack1', 'leaellynasaura/attack2'],
    'entity.leaellynasaura.hurt': ['leaellynasaura/hurt1', 'leaellynasaura/hurt2', ('leaellynasaura/hurt1', 1.08)],
    'entity.leaellynasaura.death': ['leaellynasaura/death1', 'leaellynasaura/death2'],
})
NEW_EVENTS.update({
    'entity.leaellynasaura.ambient': 16, 'entity.leaellynasaura.call': 32, 'entity.leaellynasaura.alarm': 32,
    'entity.leaellynasaura.chirp': 12, 'entity.leaellynasaura.threat': 16, 'entity.leaellynasaura.attack': 16,
    'entity.leaellynasaura.hurt': 16, 'entity.leaellynasaura.death': 16,
})

# Zhenyuanopterus: the library's zhenyuanopterus folder has death, hurt x2, living x4, roar and threat (48 kHz; none of
# them shared with another animal, none repeated). Everything else is derived from these recordings only:
#  ambient - living 1-4, whole (its chatter on the water and on a perch)
#  call    - the contact call in flight: the roar played a little higher (1.1) through a high-pass, and living 3 played
#            lower (0.88) and fuller (low shelf up), with a little air after it
#  roar    - the roar whole (its screech on the ground), and lower (0.9) and darker
#  threat  - the threat call whole (the gape and hiss at the nest), and lower (0.92) with a fast tremolo: a rattling hiss
#  attack  - the snap of the needle teeth (also the sweep's snap): the sharp onsets (first ~0.3-0.4 s after the leading
#            silence) of the threat,
#            hurt 2 and living 2, played higher
#  hurt    - the two hurt cries whole, and hurt 1 a little higher (1.1); death - the death cry whole, and lower and darker
#  chick   - a hatchling: living 1 and 4 played much higher (1.55 / 1.6)
_ZH = 'zhenyuanopterus'
VOICE.update({
    **{('zhenyuanopterus', f'ambient{i}'): (dino(_ZH, f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('zhenyuanopterus', 'call1'): (dino(_ZH, 'roar_1'), 1.1, 'highpass=f=350'),
    ('zhenyuanopterus', 'call2'): (dino(_ZH, 'living_3'), 0.88, 'bass=g=5:f=450,apad=pad_dur=0.15'),
    ('zhenyuanopterus', 'roar1'): (dino(_ZH, 'roar_1'), 1.0, ''),
    ('zhenyuanopterus', 'roar2'): (dino(_ZH, 'roar_1'), 0.9, 'lowpass=f=5000'),
    ('zhenyuanopterus', 'threat1'): (dino(_ZH, 'threat_1'), 1.0, ''),
    ('zhenyuanopterus', 'threat2'): (dino(_ZH, 'threat_1'), 0.92, 'tremolo=f=14:d=0.45'),
    ('zhenyuanopterus', 'attack1'): (dino(_ZH, 'threat_1'), 1.25, 'silenceremove=start_periods=1:start_threshold=-35dB,atrim=0:0.4'),
    ('zhenyuanopterus', 'attack2'): (dino(_ZH, 'hurt_2'), 1.3, 'silenceremove=start_periods=1:start_threshold=-35dB,atrim=0:0.32'),
    ('zhenyuanopterus', 'attack3'): (dino(_ZH, 'living_2'), 1.35, 'silenceremove=start_periods=1:start_threshold=-35dB,atrim=0:0.32'),
    ('zhenyuanopterus', 'hurt1'): (dino(_ZH, 'hurt_1'), 1.0, ''),
    ('zhenyuanopterus', 'hurt2'): (dino(_ZH, 'hurt_2'), 1.0, ''),
    ('zhenyuanopterus', 'hurt3'): (dino(_ZH, 'hurt_1'), 1.1, ''),
    ('zhenyuanopterus', 'death1'): (dino(_ZH, 'death_1'), 1.0, ''),
    ('zhenyuanopterus', 'death2'): (dino(_ZH, 'death_1'), 0.92, 'lowpass=f=4500'),
    ('zhenyuanopterus', 'chick1'): (dino(_ZH, 'living_1'), 1.55, ''),
    ('zhenyuanopterus', 'chick2'): (dino(_ZH, 'living_4'), 1.6, ''),
})
EVENTS.update({
    'entity.zhenyuanopterus.ambient': [f'zhenyuanopterus/ambient{i}' for i in range(1, 5)],
    'entity.zhenyuanopterus.call': ['zhenyuanopterus/call1', 'zhenyuanopterus/call2'],
    'entity.zhenyuanopterus.roar': ['zhenyuanopterus/roar1', 'zhenyuanopterus/roar2'],
    'entity.zhenyuanopterus.threat': ['zhenyuanopterus/threat1', 'zhenyuanopterus/threat2'],
    'entity.zhenyuanopterus.attack': [f'zhenyuanopterus/attack{i}' for i in range(1, 4)],
    'entity.zhenyuanopterus.hurt': [f'zhenyuanopterus/hurt{i}' for i in range(1, 4)],
    'entity.zhenyuanopterus.death': ['zhenyuanopterus/death1', 'zhenyuanopterus/death2'],
    'entity.zhenyuanopterus.chick': ['zhenyuanopterus/chick1', 'zhenyuanopterus/chick2'],
})
NEW_EVENTS.update({
    'entity.zhenyuanopterus.ambient': 20, 'entity.zhenyuanopterus.call': 48, 'entity.zhenyuanopterus.roar': 40,
    'entity.zhenyuanopterus.threat': 20, 'entity.zhenyuanopterus.attack': 12, 'entity.zhenyuanopterus.hurt': 20,
    'entity.zhenyuanopterus.death': 24, 'entity.zhenyuanopterus.chick': 12,
})

# Moganopterus: the library's moganopterus folder has calling, death, hurt, living x3 and a threat call (none of them
# shared with another animal, byte for byte or as audio). Everything else is derived from these recordings only:
#  ambient - living 1 and 2 whole (soft croaks), and living 1 a little lower (0.92)
#  call    - the contact call to its colony: calling whole, and lower (0.88) and darker (the call from the air carries)
#  colony  - the chatter of the roost: living 3 whole (a long run of calls), and a little higher (1.06) and shorter
#  threat  - the gape: the threat call whole, and lower (0.9) with a fast tremolo (the jaws rattling open)
#  attack  - the needle-tooth snap: the sharp onsets (first ~0.35-0.45 s) of the threat and the hurt cry, higher
#  hurt    - the hurt cry whole, and lower (0.92) and darker;  death - the death cry whole, and lower (0.9) and darker
#  chick   - a hatchling: living 1 and 2 played much higher (1.6 / 1.65) through a high-pass
_MG = 'moganopterus'
VOICE.update({
    ('moganopterus', 'ambient1'): (dino(_MG, 'living_1'), 1.0, ''),
    ('moganopterus', 'ambient2'): (dino(_MG, 'living_2'), 1.0, ''),
    ('moganopterus', 'ambient3'): (dino(_MG, 'living_1'), 0.92, 'lowpass=f=5000'),
    ('moganopterus', 'call1'): (dino(_MG, 'calling_1'), 1.0, ''),
    ('moganopterus', 'call2'): (dino(_MG, 'calling_1'), 0.88, 'lowpass=f=3000'),
    ('moganopterus', 'colony1'): (dino(_MG, 'living_3'), 1.0, ''),
    ('moganopterus', 'colony2'): (dino(_MG, 'living_3'), 1.06, 'atrim=0:2.6'),
    ('moganopterus', 'threat1'): (dino(_MG, 'threat_1'), 1.0, ''),
    ('moganopterus', 'threat2'): (dino(_MG, 'threat_1'), 0.9, 'tremolo=f=14:d=0.45'),
    ('moganopterus', 'attack1'): (dino(_MG, 'threat_1'), 1.18, 'atrim=0:0.45'),
    ('moganopterus', 'attack2'): (dino(_MG, 'hurt_1'), 1.12, 'atrim=0:0.35'),
    ('moganopterus', 'hurt1'): (dino(_MG, 'hurt_1'), 1.0, ''),
    ('moganopterus', 'hurt2'): (dino(_MG, 'hurt_1'), 0.92, 'lowpass=f=4000'),
    ('moganopterus', 'death1'): (dino(_MG, 'death_1'), 1.0, ''),
    ('moganopterus', 'death2'): (dino(_MG, 'death_1'), 0.9, 'lowpass=f=3500'),
    ('moganopterus', 'chick1'): (dino(_MG, 'living_1'), 1.6, 'highpass=f=300'),
    ('moganopterus', 'chick2'): (dino(_MG, 'living_2'), 1.65, 'highpass=f=300'),
})
EVENTS.update({
    'entity.moganopterus.ambient': ['moganopterus/ambient1', 'moganopterus/ambient2', 'moganopterus/ambient3'],
    'entity.moganopterus.call': ['moganopterus/call1', 'moganopterus/call2'],
    'entity.moganopterus.colony': ['moganopterus/colony1', 'moganopterus/colony2'],
    'entity.moganopterus.threat': ['moganopterus/threat1', 'moganopterus/threat2'],
    'entity.moganopterus.attack': ['moganopterus/attack1', 'moganopterus/attack2'],
    'entity.moganopterus.hurt': ['moganopterus/hurt1', 'moganopterus/hurt2'],
    'entity.moganopterus.death': ['moganopterus/death1', 'moganopterus/death2'],
    'entity.moganopterus.chick': ['moganopterus/chick1', 'moganopterus/chick2'],
})
NEW_EVENTS.update({
    'entity.moganopterus.ambient': 32, 'entity.moganopterus.call': 96, 'entity.moganopterus.colony': 48,
    'entity.moganopterus.threat': 32, 'entity.moganopterus.attack': 20, 'entity.moganopterus.hurt': 32,
    'entity.moganopterus.death': 48, 'entity.moganopterus.chick': 14,
})

# Tropeognathus: the library's tropeognathus folder has death, hurt x2, living x3, roar and threat (none of them shared
# with another animal, none the same as another). No footsteps of its own: it walks on the step sound of the ground, as
# the other big pterosaurs do. Everything else is derived from these recordings only:
#  ambient - living 1-3, whole (the croaking gull-like calls of the colony)
#  call    - the far-carrying cry over the sea: the roar whole, and the roar lower (0.92) through a low-pass with a faint
#            sea-cliff echo
#  display - the lek display: living 3 lower (0.9) with a fast tremolo (the chattering, pulsed call of a male in colour)
#            and the first 1.8 s of the roar a little higher (1.06) with a slower tremolo
#  threat  - the threat call whole, and lower (0.9) with the lows lifted
#  attack  - the snap of the jaws: the onsets of the threat, hurt 2 and living 3, higher (1.15-1.25) and cut short
#  clack   - the keels knocking together in a crest duel: tiny slices of the threat, hurt 2 and the roar played very
#            high (1.8-2.0), high-passed, a low thump added and cut off fast (a hollow crack; in game a wood knock is
#            layered under it)
#  hurt    - the two hurt cries, whole;  death - the death cry whole, and lower (0.92) and darker
#  chick   - a hatchling: living 1, living 3 and hurt 2 played much higher (1.7-1.8), high-passed
_TR = 'tropeognathus'
VOICE.update({
    **{(_TR, f'ambient{i}'): (dino(_TR, f'living_{i}'), 1.0, '') for i in range(1, 4)},
    (_TR, 'call1'): (dino(_TR, 'roar_1'), 1.0, ''),
    (_TR, 'call2'): (dino(_TR, 'roar_1'), 0.92, 'lowpass=f=3000,aecho=0.8:0.6:140:0.22'),
    (_TR, 'display1'): (dino(_TR, 'living_3'), 0.9, 'tremolo=f=9:d=0.45'),
    (_TR, 'display2'): (dino(_TR, 'roar_1'), 1.06, 'atrim=0:1.8,tremolo=f=6:d=0.35'),
    (_TR, 'threat1'): (dino(_TR, 'threat_1'), 1.0, ''),
    (_TR, 'threat2'): (dino(_TR, 'threat_1'), 0.9, 'bass=g=5:f=400'),
    (_TR, 'attack1'): (dino(_TR, 'threat_1'), 1.15, 'atrim=0.1:0.55'),
    (_TR, 'attack2'): (dino(_TR, 'hurt_2'), 1.2, 'atrim=0.15:0.6'),
    (_TR, 'attack3'): (dino(_TR, 'living_3'), 1.25, 'atrim=0.18:0.6'),
    (_TR, 'clack1'): (dino(_TR, 'threat_1'), 1.8, 'atrim=0.12:0.22,highpass=f=900,bass=g=8:f=250,afade=t=out:st=0.03:d=0.07'),
    (_TR, 'clack2'): (dino(_TR, 'hurt_2'), 2.0, 'atrim=0.15:0.25,highpass=f=1100,bass=g=8:f=220,afade=t=out:st=0.03:d=0.07'),
    (_TR, 'clack3'): (dino(_TR, 'roar_1'), 1.9, 'atrim=0.1:0.2,highpass=f=1000,bass=g=8:f=260,afade=t=out:st=0.03:d=0.07'),
    (_TR, 'hurt1'): (dino(_TR, 'hurt_1'), 1.0, ''),
    (_TR, 'hurt2'): (dino(_TR, 'hurt_2'), 1.0, ''),
    (_TR, 'death1'): (dino(_TR, 'death_1'), 1.0, ''),
    (_TR, 'death2'): (dino(_TR, 'death_1'), 0.92, 'lowpass=f=4000'),
    (_TR, 'chick1'): (dino(_TR, 'living_1'), 1.75, 'highpass=f=300'),
    (_TR, 'chick2'): (dino(_TR, 'living_3'), 1.8, 'highpass=f=300'),
    (_TR, 'chick3'): (dino(_TR, 'hurt_2'), 1.7, 'highpass=f=300'),
})
EVENTS.update({
    'entity.tropeognathus.ambient': [f'tropeognathus/ambient{i}' for i in range(1, 4)],
    'entity.tropeognathus.call': ['tropeognathus/call1', 'tropeognathus/call2'],
    'entity.tropeognathus.display': ['tropeognathus/display1', 'tropeognathus/display2'],
    'entity.tropeognathus.threat': ['tropeognathus/threat1', 'tropeognathus/threat2'],
    'entity.tropeognathus.attack': [f'tropeognathus/attack{i}' for i in range(1, 4)],
    'entity.tropeognathus.clack': [f'tropeognathus/clack{i}' for i in range(1, 4)],
    'entity.tropeognathus.hurt': ['tropeognathus/hurt1', 'tropeognathus/hurt2'],
    'entity.tropeognathus.death': ['tropeognathus/death1', 'tropeognathus/death2'],
    'entity.tropeognathus.chick': [f'tropeognathus/chick{i}' for i in range(1, 4)],
})
NEW_EVENTS.update({
    'entity.tropeognathus.ambient': 40, 'entity.tropeognathus.call': 128, 'entity.tropeognathus.display': 64,
    'entity.tropeognathus.threat': 48, 'entity.tropeognathus.attack': 24, 'entity.tropeognathus.clack': 40,
    'entity.tropeognathus.hurt': 40, 'entity.tropeognathus.death': 64, 'entity.tropeognathus.chick': 16,
})

# Ludodactylus: the library's ludodactylus folder has calling, death, hurt x2, living x3 and threat x2 (none of them
# shared with another animal, none identical to each other). Everything else is derived from these recordings only:
#  ambient - living 1-3, whole (the colony's croaks and chatter)
#  call    - the colony screech: calling whole, and calling lower (0.92) and fuller (low shelf up, highs down)
#  threat  - threat 1 and 2, whole (the hiss at a nest intruder)
#  attack  - the snap of the toothed jaws: the sharp onsets of threat 1, threat 2 and hurt 1, played higher (1.2-1.3)
#  hurt    - hurt 1 and 2, whole;  death - the death cry whole, and lower (0.92) and darker
#  chick   - a hatchling: living 1 and 3 played much higher (1.55 / 1.6)
#  display - the clockwork crest display: living 2 with a fast tremolo (a ratchety chatter) and calling played a
#            little higher (1.08) with a slower tremolo
#  cough   - the leaf cough: short hacking bursts cut from hurt 2 and threat 1, played higher (1.35 / 1.45), high-passed
#            (thin and throaty, no voice behind it)
# Wingbeats and dives: the shared flap / dive sounds (as every pterosaur); footsteps: the block it walks on.
_LU = 'ludodactylus'
VOICE.update({
    **{('ludodactylus', f'ambient{i}'): (dino(_LU, f'living_{i}'), 1.0, '') for i in range(1, 4)},
    ('ludodactylus', 'call1'): (dino(_LU, 'calling'), 1.0, ''),
    ('ludodactylus', 'call2'): (dino(_LU, 'calling'), 0.92, 'bass=g=4:f=450,treble=g=-3:f=5000'),
    ('ludodactylus', 'threat1'): (dino(_LU, 'threat_1'), 1.0, ''),
    ('ludodactylus', 'threat2'): (dino(_LU, 'threat_2'), 1.0, ''),
    ('ludodactylus', 'attack1'): (dino(_LU, 'threat_1'), 1.2, 'atrim=0:0.4'),
    ('ludodactylus', 'attack2'): (dino(_LU, 'threat_2'), 1.25, 'atrim=0:0.35'),
    ('ludodactylus', 'attack3'): (dino(_LU, 'hurt_1'), 1.3, 'atrim=0:0.3'),
    ('ludodactylus', 'hurt1'): (dino(_LU, 'hurt_1'), 1.0, ''),
    ('ludodactylus', 'hurt2'): (dino(_LU, 'hurt_2'), 1.0, ''),
    ('ludodactylus', 'death1'): (dino(_LU, 'death'), 1.0, ''),
    ('ludodactylus', 'death2'): (dino(_LU, 'death'), 0.92, 'lowpass=f=4500'),
    ('ludodactylus', 'chick1'): (dino(_LU, 'living_1'), 1.55, ''),
    ('ludodactylus', 'chick2'): (dino(_LU, 'living_3'), 1.6, ''),
    ('ludodactylus', 'display1'): (dino(_LU, 'living_2'), 1.0, 'tremolo=f=14:d=0.6'),
    ('ludodactylus', 'display2'): (dino(_LU, 'calling'), 1.08, 'tremolo=f=9:d=0.45'),
    ('ludodactylus', 'cough1'): (dino(_LU, 'hurt_2'), 1.35, 'atrim=0:0.22,highpass=f=500'),
    ('ludodactylus', 'cough2'): (dino(_LU, 'threat_1'), 1.45, 'atrim=0:0.25,highpass=f=700'),
})
EVENTS.update({
    'entity.ludodactylus.ambient': [f'ludodactylus/ambient{i}' for i in range(1, 4)],
    'entity.ludodactylus.call': ['ludodactylus/call1', 'ludodactylus/call2'],
    'entity.ludodactylus.threat': ['ludodactylus/threat1', 'ludodactylus/threat2'],
    'entity.ludodactylus.attack': [f'ludodactylus/attack{i}' for i in range(1, 4)],
    'entity.ludodactylus.hurt': ['ludodactylus/hurt1', 'ludodactylus/hurt2'],
    'entity.ludodactylus.death': ['ludodactylus/death1', 'ludodactylus/death2'],
    'entity.ludodactylus.chick': ['ludodactylus/chick1', 'ludodactylus/chick2'],
    'entity.ludodactylus.display': ['ludodactylus/display1', 'ludodactylus/display2'],
    'entity.ludodactylus.cough': ['ludodactylus/cough1', 'ludodactylus/cough2', ('ludodactylus/cough1', 1.12)],
})
NEW_EVENTS.update({
    'entity.ludodactylus.ambient': 20, 'entity.ludodactylus.call': 48, 'entity.ludodactylus.threat': 24,
    'entity.ludodactylus.attack': 16, 'entity.ludodactylus.hurt': 20, 'entity.ludodactylus.death': 24,
    'entity.ludodactylus.chick': 12, 'entity.ludodactylus.display': 24, 'entity.ludodactylus.cough': 12,
})

# Patagotitan: the library's patagotitan folder has calling, death, hurt x3, living x6, mate_call and threat (44.1 kHz;
# none of them shared with another animal - checked by content, not only by bytes). Everything else is derived from
# those recordings only:
#  ambient    - four of the living calls (1, 3, 4, 5), whole
#  call       - the herd call: calling and the mate call, whole, and the long living 2 a little deeper (0.95)
#  infrasound - the far-carrying, ground-felt rumble (speculative: the giant sauropods' infrasonic calls): calling, living 2
#               and living 6 played an octave down (0.5 / 0.48 - its first 9.5 s - / 0.5), low-passed and the bass lifted - a deep rumble
#               that carries a long way (attenuation 256)
#  rumble     - a contented / answering rumble up close: living 6 and living 4 played low (0.72 / 0.7), low-passed
#  threat     - the warning bellow: the threat, whole, and lower (0.88) with a slow tremolo
#  attack     - the grunt of the tail swipe and the stomp: the first 1.4 s of the threat played low (0.82), and hurt 2 low
#  calf       - a hatchling: living 3 and 5 played much higher (1.8 / 1.75) and thinned (high-pass); the mate call higher
#               still (1.7) - its distress cry, that brings the adults running
#  hurt       - the three hurt cries, whole;  death - the death cry, whole (and a little lower in sounds.json)
#  sneeze     - the snort when hand-fed: the onsets of hurt 1 and living 3 played high (1.45 / 1.6), high-passed, cut short
#  step       - the shared stomp recordings at the deepest pitch in the mod (0.58): the biggest animal of them all
HEAVY_STEPS['patagotitan'] = 0.58
_PG = 'patagotitan'
VOICE.update({
    **{('patagotitan', f'ambient{i}'): (dino(_PG, f'living_{n}'), 1.0, '') for i, n in enumerate((1, 3, 4, 5), 1)},
    ('patagotitan', 'call1'): (dino(_PG, 'calling'), 1.0, ''),
    ('patagotitan', 'call2'): (dino(_PG, 'mate_call'), 1.0, ''),
    ('patagotitan', 'call3'): (dino(_PG, 'living_2'), 0.95, ''),
    ('patagotitan', 'infrasound1'): (dino(_PG, 'calling'), 0.5, 'lowpass=f=320,bass=g=8:f=80'),
    ('patagotitan', 'infrasound2'): (dino(_PG, 'living_2'), 0.48, 'lowpass=f=300,bass=g=8:f=80,atrim=0:9.5'),
    ('patagotitan', 'infrasound3'): (dino(_PG, 'living_6'), 0.5, 'lowpass=f=320,bass=g=8:f=80'),
    ('patagotitan', 'rumble1'): (dino(_PG, 'living_6'), 0.72, 'lowpass=f=700'),
    ('patagotitan', 'rumble2'): (dino(_PG, 'living_4'), 0.7, 'lowpass=f=700'),
    ('patagotitan', 'threat1'): (dino(_PG, 'threat'), 1.0, ''),
    ('patagotitan', 'threat2'): (dino(_PG, 'threat'), 0.88, 'tremolo=f=5:d=0.3'),
    ('patagotitan', 'attack1'): (dino(_PG, 'threat'), 0.82, 'atrim=0:1.4'),
    ('patagotitan', 'attack2'): (dino(_PG, 'hurt_2'), 0.82, ''),
    ('patagotitan', 'calf1'): (dino(_PG, 'living_3'), 1.8, 'highpass=f=240'),
    ('patagotitan', 'calf2'): (dino(_PG, 'living_5'), 1.75, 'highpass=f=240'),
    ('patagotitan', 'calf3'): (dino(_PG, 'mate_call'), 1.7, 'highpass=f=260'),
    ('patagotitan', 'hurt1'): (dino(_PG, 'hurt_1'), 1.0, ''),
    ('patagotitan', 'hurt2'): (dino(_PG, 'hurt_2'), 1.0, ''),
    ('patagotitan', 'hurt3'): (dino(_PG, 'hurt_3'), 1.0, ''),
    ('patagotitan', 'death1'): (dino(_PG, 'death'), 1.0, ''),
    ('patagotitan', 'sneeze1'): (dino(_PG, 'hurt_1'), 1.45, 'highpass=f=350,atrim=0:0.5'),
    ('patagotitan', 'sneeze2'): (dino(_PG, 'living_3'), 1.6, 'highpass=f=350,atrim=0:0.45'),
})
EVENTS.update({
    'entity.patagotitan.ambient': [f'patagotitan/ambient{i}' for i in range(1, 5)],
    'entity.patagotitan.call': ['patagotitan/call1', 'patagotitan/call2', 'patagotitan/call3'],
    'entity.patagotitan.infrasound': ['patagotitan/infrasound1', 'patagotitan/infrasound2', 'patagotitan/infrasound3'],
    'entity.patagotitan.rumble': ['patagotitan/rumble1', 'patagotitan/rumble2'],
    'entity.patagotitan.threat': ['patagotitan/threat1', 'patagotitan/threat2'],
    'entity.patagotitan.attack': ['patagotitan/attack1', 'patagotitan/attack2'],
    'entity.patagotitan.calf': ['patagotitan/calf1', 'patagotitan/calf2', 'patagotitan/calf3'],
    'entity.patagotitan.hurt': [f'patagotitan/hurt{i}' for i in range(1, 4)],
    'entity.patagotitan.death': ['patagotitan/death1', ('patagotitan/death1', 0.92)],
    'entity.patagotitan.sneeze': ['patagotitan/sneeze1', 'patagotitan/sneeze2'],
})
NEW_EVENTS.update({
    'entity.patagotitan.ambient': 64, 'entity.patagotitan.call': 192, 'entity.patagotitan.infrasound': 256,
    'entity.patagotitan.rumble': 40, 'entity.patagotitan.threat': 112, 'entity.patagotitan.attack': 48,
    'entity.patagotitan.calf': 24, 'entity.patagotitan.hurt': 64, 'entity.patagotitan.death': 112,
    'entity.patagotitan.sneeze': 24, 'entity.patagotitan.step': 72,
})

# Cearadactylus: the library's twelve Cearadactylus recordings, whole; the snap of the jaws and the chicks' begging are
# derived from its own calls (pitched / trimmed / filtered - the library has none of those). Steps: the block's own sounds.
_CE = 'cearadactylus'
VOICE.update({
    **{(_CE, f'ambient{i}'): (dino(_CE, f'living_{i}'), 1.0, '') for i in range(1, 6)},
    (_CE, 'call1'): (dino(_CE, 'calling'), 1.0, ''),                                   # the colony call
    (_CE, 'call2'): (dino(_CE, 'calling'), 0.94, 'bass=g=3:f=400'),
    (_CE, 'threat1'): (dino(_CE, 'threat'), 1.0, ''),                                  # the warning screech at the nest
    (_CE, 'threat2'): (dino(_CE, 'threat'), 0.92, 'tremolo=f=14:d=0.35'),
    (_CE, 'attack1'): (dino(_CE, 'threat'), 1.25, 'highpass=f=300,atrim=0:0.38'),      # the snap of the jaws (derived)
    (_CE, 'attack2'): (dino(_CE, 'living_4'), 1.2, 'highpass=f=300,atrim=0:0.32'),
    (_CE, 'hurt1'): (dino(_CE, 'hurt_1'), 1.0, ''),
    (_CE, 'hurt2'): (dino(_CE, 'hurt_2'), 1.0, ''),
    (_CE, 'hurt3'): (dino(_CE, 'hurt_3'), 1.0, ''),
    (_CE, 'death1'): (dino(_CE, 'death_1'), 1.0, ''),
    (_CE, 'death2'): (dino(_CE, 'death_2'), 1.0, ''),
    (_CE, 'chick1'): (dino(_CE, 'living_3'), 1.6, 'highpass=f=500'),                  # the chicks' begging (derived)
    (_CE, 'chick2'): (dino(_CE, 'living_5'), 1.65, 'highpass=f=500'),
})
EVENTS.update({
    'entity.cearadactylus.ambient': [f'cearadactylus/ambient{i}' for i in range(1, 6)],
    'entity.cearadactylus.call': ['cearadactylus/call1', 'cearadactylus/call2'],
    'entity.cearadactylus.threat': ['cearadactylus/threat1', 'cearadactylus/threat2'],
    'entity.cearadactylus.attack': ['cearadactylus/attack1', 'cearadactylus/attack2'],
    'entity.cearadactylus.hurt': [f'cearadactylus/hurt{i}' for i in range(1, 4)],
    'entity.cearadactylus.death': ['cearadactylus/death1', 'cearadactylus/death2'],
    'entity.cearadactylus.chick': ['cearadactylus/chick1', 'cearadactylus/chick2'],
})
NEW_EVENTS.update({
    'entity.cearadactylus.ambient': 24, 'entity.cearadactylus.call': 64, 'entity.cearadactylus.threat': 32,
    'entity.cearadactylus.attack': 16, 'entity.cearadactylus.hurt': 20, 'entity.cearadactylus.death': 32,
    'entity.cearadactylus.chick': 12,
})

# Mussaurus: the library's mussaurus folder has attack x2, death, hurt x2, living x3 and mate_call (none of them shared
# with another animal). Everything else is derived from those recordings only:
#  ambient - the three living calls, whole
#  call    - the herd's / the cohort's contact call: the mate call a little lower (0.92) and softened (low-pass), living 1
#            lower still (0.88): fuller, carrying; and the mate call whole
#  alarm   - the bark as the young scatter: living 2 played higher (1.2) through a high-pass, cut to its first 0.9 s, and
#            hurt 2 higher (1.15), high-passed
#  threat  - the rearing display's bellow: the mate call lower (0.82) with a slow tremolo, and the first 1.2 s of the death
#            cry lower (0.86), high-passed
#  attack  - the two attack recordings, whole (the thumb-claw and tail swipes)
#  hurt    - the two hurt cries, whole;  death - the death cry, whole
#  chirp   - a hatchling's peep: living 2 and 3 played much higher (1.7 / 1.75), thinned (high-pass)
#  step    - the shared stomp recordings at a one-ton biped's pitch (1.15: lighter than the Maiasaura's 1.05)
HEAVY_STEPS['mussaurus'] = 1.15
_MU = 'mussaurus'
VOICE.update({
    **{('mussaurus', f'ambient{i}'): (dino(_MU, f'living_{i}'), 1.0, '') for i in range(1, 4)},
    ('mussaurus', 'call1'): (dino(_MU, 'mate_call'), 0.92, 'lowpass=f=2600'),
    ('mussaurus', 'call2'): (dino(_MU, 'living_1'), 0.88, 'lowpass=f=2400'),
    ('mussaurus', 'call3'): (dino(_MU, 'mate_call'), 1.0, ''),
    ('mussaurus', 'alarm1'): (dino(_MU, 'living_2'), 1.2, 'highpass=f=300,atrim=0:0.9'),
    ('mussaurus', 'alarm2'): (dino(_MU, 'hurt_2'), 1.15, 'highpass=f=300'),
    ('mussaurus', 'threat1'): (dino(_MU, 'mate_call'), 0.82, 'tremolo=f=7:d=0.35'),
    ('mussaurus', 'threat2'): (dino(_MU, 'death'), 0.86, 'highpass=f=150,atrim=0:1.2'),
    ('mussaurus', 'attack1'): (dino(_MU, 'attack_1'), 1.0, ''),
    ('mussaurus', 'attack2'): (dino(_MU, 'attack_2'), 1.0, ''),
    ('mussaurus', 'hurt1'): (dino(_MU, 'hurt_1'), 1.0, ''),
    ('mussaurus', 'hurt2'): (dino(_MU, 'hurt_2'), 1.0, ''),
    ('mussaurus', 'death1'): (dino(_MU, 'death'), 1.0, ''),
    ('mussaurus', 'chirp1'): (dino(_MU, 'living_2'), 1.7, 'highpass=f=250'),
    ('mussaurus', 'chirp2'): (dino(_MU, 'living_3'), 1.75, 'highpass=f=250'),
})
EVENTS.update({
    'entity.mussaurus.ambient': [f'mussaurus/ambient{i}' for i in range(1, 4)],
    'entity.mussaurus.call': ['mussaurus/call1', 'mussaurus/call2', 'mussaurus/call3'],
    'entity.mussaurus.alarm': ['mussaurus/alarm1', 'mussaurus/alarm2'],
    'entity.mussaurus.threat': ['mussaurus/threat1', 'mussaurus/threat2', ('mussaurus/threat1', 1.06)],
    'entity.mussaurus.attack': ['mussaurus/attack1', 'mussaurus/attack2', ('mussaurus/attack1', 0.92)],
    'entity.mussaurus.hurt': ['mussaurus/hurt1', 'mussaurus/hurt2', ('mussaurus/hurt1', 1.08)],
    'entity.mussaurus.death': ['mussaurus/death1', ('mussaurus/death1', 0.94)],
    'entity.mussaurus.chirp': ['mussaurus/chirp1', 'mussaurus/chirp2'],
})
NEW_EVENTS.update({
    'entity.mussaurus.ambient': 32, 'entity.mussaurus.call': 96, 'entity.mussaurus.alarm': 64, 'entity.mussaurus.threat': 48,
    'entity.mussaurus.attack': 24, 'entity.mussaurus.hurt': 32, 'entity.mussaurus.death': 48, 'entity.mussaurus.chirp': 16,
    'entity.mussaurus.step': 24,
})

# Vectipelta: the library's vectipelta folder (attack, calling, death, hurt x3, living x4, mate_call, threat x2) is
# byte-for-byte the same thirteen recordings as the ankylosaurus folder - so, used as they are, the two would sound
# identical. Every Vectipelta file is therefore VARIED from them (and only from them - its own folder) so that it reads
# as a different, smaller animal (~4 m against the Ankylosaurus' ~7 m), higher and brighter:
#  - tape-style pitch up (1.18-1.4: the formants rise with it - a smaller head and throat), with a rubberband time
#    stretch (tempo < 1) on the longer calls so they are not just "the Ankylosaurus sped up"
#  - EQ: a high-pass that strips the Ankylosaurus' sub-bass rumble, a low-shelf cut, a presence peak (~2-3 kHz) and a
#    treble lift - a dry, reedy, nasal timbre instead of the big animal's boomy one
#  - layering: the calls are doubled with a second copy of the same recording pitched up again with its formants
#    preserved (rubberband), mixed in under it - a two-voiced, honking call; the threats get a fast vibrato / tremolo
#    (a rattling hiss-growl)
#  ambient - living 1-4, each pitched up (1.22-1.3), high-passed, presence-lifted
#  call    - calling: pitched 1.2 and doubled (a +2-semitone formant-preserved copy under it); the mate call pitched
#            1.28 with a slow vibrato (a trilling courtship call)
#  threat  - threat 1 at 1.3 with a fast tremolo (a rattle); threat 2 at 1.22 with a fast vibrato, high-passed
#  attack  - the attack grunt pitched 1.35 and cut to its onset; hurt 2's sharp onset pitched 1.4
#  hurt    - hurt 1-3 pitched 1.25-1.32, brightened;  death - the death cry pitched 1.18, and pitched 1.1 + stretched
#            longer (tempo 0.85) and darker
#  calf    - living 2 and 4 pitched right up (2.0 / 2.1) and thinned: a hatchling's peep (the Ankylosaurus calf's are 1.7)
#  step    - the shared stomp recordings, higher than the Ankylosaurus' (1.15 against 0.94): a lighter animal
HEAVY_STEPS['vectipelta'] = 1.15
_VP = 'vectipelta'
_VP_EQ = 'highpass=f=170,lowshelf=f=300:g=-5,equalizer=f=2600:t=q:w=1.1:g=4,treble=g=3:f=5000'
VOICE.update({
    ('vectipelta', 'ambient1'): (dino(_VP, 'living_1'), 1.25, 'rubberband=tempo=0.92,' + _VP_EQ),
    ('vectipelta', 'ambient2'): (dino(_VP, 'living_2'), 1.3, _VP_EQ),
    ('vectipelta', 'ambient3'): (dino(_VP, 'living_3'), 1.22, 'rubberband=tempo=0.9,' + _VP_EQ),
    ('vectipelta', 'ambient4'): (dino(_VP, 'living_4'), 1.28, _VP_EQ),
    ('vectipelta', 'call1'): (dino(_VP, 'calling'), 1.2, 'rubberband=tempo=0.9,asplit[a][b];[b]rubberband=pitch=1.12:formant=preserved,'
                              'volume=0.55[c];[a][c]amix=inputs=2:normalize=0,' + _VP_EQ),
    ('vectipelta', 'call2'): (dino(_VP, 'mate_call'), 1.28, 'vibrato=f=6:d=0.18,' + _VP_EQ),
    ('vectipelta', 'threat1'): (dino(_VP, 'threat_1'), 1.3, 'tremolo=f=14:d=0.45,' + _VP_EQ),
    ('vectipelta', 'threat2'): (dino(_VP, 'threat_2'), 1.22, 'vibrato=f=11:d=0.3,highpass=f=220,' + _VP_EQ),
    ('vectipelta', 'attack1'): (dino(_VP, 'attack'), 1.35, 'atrim=0:0.55,' + _VP_EQ),
    ('vectipelta', 'attack2'): (dino(_VP, 'hurt_2'), 1.4, 'atrim=0:0.45,' + _VP_EQ),
    ('vectipelta', 'hurt1'): (dino(_VP, 'hurt_1'), 1.25, _VP_EQ),
    ('vectipelta', 'hurt2'): (dino(_VP, 'hurt_2'), 1.32, _VP_EQ),
    ('vectipelta', 'hurt3'): (dino(_VP, 'hurt_3'), 1.28, _VP_EQ),
    ('vectipelta', 'death1'): (dino(_VP, 'death_1'), 1.18, _VP_EQ),
    ('vectipelta', 'death2'): (dino(_VP, 'death_1'), 1.1, 'rubberband=tempo=0.85,highpass=f=140,lowpass=f=5200,equalizer=f=2200:t=q:w=1.2:g=3'),
    ('vectipelta', 'calf1'): (dino(_VP, 'living_2'), 2.0, 'highpass=f=320,equalizer=f=3200:t=q:w=1.0:g=3'),
    ('vectipelta', 'calf2'): (dino(_VP, 'living_4'), 2.1, 'highpass=f=320,equalizer=f=3200:t=q:w=1.0:g=3'),
})
EVENTS.update({
    'entity.vectipelta.ambient': [f'vectipelta/ambient{i}' for i in range(1, 5)],
    'entity.vectipelta.call': ['vectipelta/call1', 'vectipelta/call2'],
    'entity.vectipelta.threat': ['vectipelta/threat1', 'vectipelta/threat2'],
    'entity.vectipelta.attack': ['vectipelta/attack1', 'vectipelta/attack2'],
    'entity.vectipelta.hurt': [f'vectipelta/hurt{i}' for i in range(1, 4)],
    'entity.vectipelta.death': ['vectipelta/death1', 'vectipelta/death2'],
    'entity.vectipelta.calf': ['vectipelta/calf1', 'vectipelta/calf2'],
})
NEW_EVENTS.update({
    'entity.vectipelta.ambient': 24, 'entity.vectipelta.call': 64, 'entity.vectipelta.threat': 40,
    'entity.vectipelta.attack': 24, 'entity.vectipelta.hurt': 32, 'entity.vectipelta.death': 40,
    'entity.vectipelta.calf': 16, 'entity.vectipelta.step': 24,
})

# Livyatan: the library's livyatan folder has only five recordings (calling, death, injured, living x2) - all deep,
# tonal whale moans. Everything else is derived from them alone (no other animal's recordings):
#  ambient - living 1-2 as they are, and living 2 a little lower and shorter
#  call    - calling as it is; and lower with a long echo (aecho: the call rolling through the sea)
#  click   - the ECHOLOCATION clicks: the bright, whistling start of living 1 and the high stretch of living 2 (~2-3 kHz)
#            high-passed to their top and chopped into a click train by a square-wave gate (apulsator): a slow train
#            (11 clicks a second) and a fast "creak" (20 a second, the sperm whale's homing-in buzz)
#  threat  - calling pitched down (0.8) with a slow tremolo, and living 2 pitched down with a vibrato
#  attack  - the onset of the injured cry and of the death moan, pitched and cut short (the bite / the ram)
#  hurt    - injured as it is and a little higher;  death - death as it is and a little lower
#  calf    - living 1 and 2 pitched right up (1.8 / 1.9) and thinned: a calf's whistling cry
#  blow    - the exhale at the surface: living 2 and death pitched far down (0.6) and low-passed to a deep, breathy roar
#            (the game plays it with the vanilla fire-extinguish hiss for the spray: Livyatan#onBlow)
_LV = 'livyatan'
VOICE.update({
    ('livyatan', 'ambient1'): (dino(_LV, 'living_1'), 1.0, ''),
    ('livyatan', 'ambient2'): (dino(_LV, 'living_2'), 1.0, ''),
    ('livyatan', 'ambient3'): (dino(_LV, 'living_2'), 0.92, 'atrim=0:3.2'),
    ('livyatan', 'call1'): (dino(_LV, 'calling'), 1.0, ''),
    ('livyatan', 'call2'): (dino(_LV, 'calling'), 0.86, 'aecho=0.8:0.75:220|430:0.35|0.2'),
    ('livyatan', 'click1'): (dino(_LV, 'living_1'), 1.0, 'atrim=0.2:0.75,highpass=f=1800,highpass=f=1800,'
                              'apulsator=mode=square:hz=11:amount=1:width=0.18,volume=2.0'),
    ('livyatan', 'click2'): (dino(_LV, 'living_2'), 1.0, 'atrim=1.6:2.15,highpass=f=1600,highpass=f=1600,'
                              'apulsator=mode=square:hz=20:amount=1:width=0.2,volume=2.0'),
    ('livyatan', 'click3'): (dino(_LV, 'living_2'), 1.15, 'atrim=3.5:4.05,highpass=f=1700,highpass=f=1700,'
                              'apulsator=mode=square:hz=8:amount=1:width=0.15,volume=2.0'),
    ('livyatan', 'threat1'): (dino(_LV, 'calling'), 0.8, 'tremolo=f=9:d=0.4,lowpass=f=3200'),
    ('livyatan', 'threat2'): (dino(_LV, 'living_2'), 0.85, 'atrim=0:2.4,vibrato=f=7:d=0.3'),
    ('livyatan', 'attack1'): (dino(_LV, 'injured'), 0.9, 'atrim=0.1:0.8'),
    ('livyatan', 'attack2'): (dino(_LV, 'death'), 1.05, 'atrim=0:0.95'),
    ('livyatan', 'hurt1'): (dino(_LV, 'injured'), 1.0, ''),
    ('livyatan', 'hurt2'): (dino(_LV, 'injured'), 1.1, ''),
    ('livyatan', 'death1'): (dino(_LV, 'death'), 1.0, ''),
    ('livyatan', 'death2'): (dino(_LV, 'death'), 0.92, ''),
    ('livyatan', 'calf1'): (dino(_LV, 'living_1'), 1.8, 'highpass=f=250'),
    ('livyatan', 'calf2'): (dino(_LV, 'living_2'), 1.9, 'atrim=0:2.2,highpass=f=250'),
    ('livyatan', 'blow1'): (dino(_LV, 'living_2'), 0.6, 'atrim=0:1.8,lowpass=f=900,lowpass=f=900'),
    ('livyatan', 'blow2'): (dino(_LV, 'death'), 0.62, 'atrim=0:1.6,lowpass=f=800,lowpass=f=800'),
})
EVENTS.update({
    'entity.livyatan.ambient': [f'livyatan/ambient{i}' for i in range(1, 4)],
    'entity.livyatan.call': ['livyatan/call1', 'livyatan/call2'],
    'entity.livyatan.click': ['livyatan/click1', 'livyatan/click2', 'livyatan/click3'],
    'entity.livyatan.threat': ['livyatan/threat1', 'livyatan/threat2'],
    'entity.livyatan.attack': ['livyatan/attack1', 'livyatan/attack2'],
    'entity.livyatan.hurt': ['livyatan/hurt1', 'livyatan/hurt2'],
    'entity.livyatan.death': ['livyatan/death1', 'livyatan/death2'],
    'entity.livyatan.calf': ['livyatan/calf1', 'livyatan/calf2'],
    'entity.livyatan.blow': ['livyatan/blow1', 'livyatan/blow2'],
})
NEW_EVENTS.update({
    'entity.livyatan.ambient': 64, 'entity.livyatan.call': 160, 'entity.livyatan.click': 64, 'entity.livyatan.threat': 80,
    'entity.livyatan.attack': 40, 'entity.livyatan.hurt': 48, 'entity.livyatan.death': 96, 'entity.livyatan.calf': 32,
    'entity.livyatan.blow': 64,
})

# Woolly mammoth: the library's mammoth folder has alarm_call, death, hurt x3, living x14, mate_call x3 and threat x4.
# Twelve of them (living 4, 5, 6, 8, 9, 13, mate_call 1-3, threat 2-4) are byte-identical to the Deinotherium's: the
# mammoth keeps them as its own true voice, but every one of those is played through _MM_SHARED (pitch 0.97, a warm
# mid-range lift, the top softened) so that no mammoth file matches a Deinotherium one. Everything else is derived from
# the mammoth's own recordings only:
#  ambient - the snorts and short calls: living 1, 7, 10, 11 whole, living 9 (shared)
#  trumpet - the trumpet (ROAR: the herd's alarm and its challenge): living 2 and 14 whole, living 5 / 6 and threat 2 (shared)
#  threat  - the threat trumpets of the display: threat 1 whole, threat 3 / 4 (shared)
#  alarm   - the alarm call whole, and lower (0.92) and darker - the call that carries over the steppe
#  rumble  - the low contact rumble: living 3 whole, living 4 / 13 (shared), and living 3 much lower (0.85) through a
#            low-pass - the rumble felt more than heard
#  mate    - the bull's musth rumble / the cow's answer: mate_call 1-3 (shared)
#  mourn   - the mourning rumble over a dead herd member: living 3 very low (0.78), dark, with a slow tremble; mate_call 1
#            low (0.82, shared) through a low-pass
#  attack  - the tusk swing / the stomp: the sharp onsets of threat 1 and hurt 3, a little higher
#  hurt    - the three hurt cries whole;  death - the death cry whole, and lower (0.9) and darker
#  calf    - a calf's squeal: living 12 and 2 played higher (1.35 / 1.45), living 8 (shared, 1.3) - thinned
#  spray   - the trunk's blast of water / snow: living 1 (a breathy snort) higher and high-passed
#  step    - the shared stomp recordings, deep (0.78): ~6 t on pillar legs
HEAVY_STEPS['mammoth'] = 0.78
_MM = 'mammoth'
_MM_SHARED = 'equalizer=f=750:t=q:w=1.0:g=2.5,lowpass=f=8500'
VOICE.update({
    ('mammoth', 'ambient1'): (dino(_MM, 'living_1'), 1.0, ''),
    ('mammoth', 'ambient2'): (dino(_MM, 'living_7'), 1.0, ''),
    ('mammoth', 'ambient3'): (dino(_MM, 'living_9'), 0.97, _MM_SHARED),
    ('mammoth', 'ambient4'): (dino(_MM, 'living_10'), 1.0, ''),
    ('mammoth', 'ambient5'): (dino(_MM, 'living_11'), 1.0, ''),
    ('mammoth', 'trumpet1'): (dino(_MM, 'living_2'), 1.0, ''),
    ('mammoth', 'trumpet2'): (dino(_MM, 'living_14'), 1.0, ''),
    ('mammoth', 'trumpet3'): (dino(_MM, 'living_6'), 0.97, _MM_SHARED),
    ('mammoth', 'trumpet4'): (dino(_MM, 'living_5'), 0.97, _MM_SHARED),
    ('mammoth', 'trumpet5'): (dino(_MM, 'threat_2'), 0.96, _MM_SHARED),
    ('mammoth', 'threat1'): (dino(_MM, 'threat_1'), 1.0, ''),
    ('mammoth', 'threat2'): (dino(_MM, 'threat_3'), 0.97, _MM_SHARED),
    ('mammoth', 'threat3'): (dino(_MM, 'threat_4'), 0.97, _MM_SHARED),
    ('mammoth', 'alarm1'): (dino(_MM, 'alarm_call'), 1.0, ''),
    ('mammoth', 'alarm2'): (dino(_MM, 'alarm_call'), 0.92, 'lowpass=f=4000'),
    ('mammoth', 'rumble1'): (dino(_MM, 'living_3'), 1.0, ''),
    ('mammoth', 'rumble2'): (dino(_MM, 'living_4'), 0.97, _MM_SHARED),
    ('mammoth', 'rumble3'): (dino(_MM, 'living_13'), 0.97, _MM_SHARED),
    ('mammoth', 'rumble4'): (dino(_MM, 'living_3'), 0.85, 'lowpass=f=1200'),
    ('mammoth', 'mate1'): (dino(_MM, 'mate_call_1'), 0.97, _MM_SHARED),
    ('mammoth', 'mate2'): (dino(_MM, 'mate_call_2'), 0.97, _MM_SHARED),
    ('mammoth', 'mate3'): (dino(_MM, 'mate_call_3'), 0.97, _MM_SHARED),
    ('mammoth', 'mourn1'): (dino(_MM, 'living_3'), 0.78, 'lowpass=f=900,tremolo=f=3:d=0.3'),
    ('mammoth', 'mourn2'): (dino(_MM, 'mate_call_1'), 0.82, _MM_SHARED + ',lowpass=f=1000'),
    ('mammoth', 'attack1'): (dino(_MM, 'threat_1'), 1.08, 'atrim=0:0.5'),
    ('mammoth', 'attack2'): (dino(_MM, 'hurt_3'), 1.1, 'atrim=0:0.4'),
    **{('mammoth', f'hurt{i}'): (dino(_MM, f'hurt_{i}'), 1.0, '') for i in (1, 2, 3)},
    ('mammoth', 'death1'): (dino(_MM, 'death'), 1.0, ''),
    ('mammoth', 'death2'): (dino(_MM, 'death'), 0.9, 'lowpass=f=3200'),
    ('mammoth', 'calf1'): (dino(_MM, 'living_12'), 1.35, 'highpass=f=300'),
    ('mammoth', 'calf2'): (dino(_MM, 'living_8'), 1.3, _MM_SHARED + ',highpass=f=300'),
    ('mammoth', 'calf3'): (dino(_MM, 'living_2'), 1.45, 'highpass=f=300'),
    ('mammoth', 'spray1'): (dino(_MM, 'living_1'), 1.25, 'highpass=f=1500'),
    ('mammoth', 'spray2'): (dino(_MM, 'living_1'), 1.12, 'highpass=f=1000,atrim=0:0.9'),
})
EVENTS.update({
    'entity.mammoth.ambient': [f'mammoth/ambient{i}' for i in range(1, 6)],
    'entity.mammoth.trumpet': [f'mammoth/trumpet{i}' for i in range(1, 6)],
    'entity.mammoth.threat': [f'mammoth/threat{i}' for i in range(1, 4)],
    'entity.mammoth.alarm': ['mammoth/alarm1', 'mammoth/alarm2'],
    'entity.mammoth.rumble': [f'mammoth/rumble{i}' for i in range(1, 5)],
    'entity.mammoth.mate': [f'mammoth/mate{i}' for i in range(1, 4)],
    'entity.mammoth.mourn': ['mammoth/mourn1', 'mammoth/mourn2'],
    'entity.mammoth.attack': ['mammoth/attack1', 'mammoth/attack2'],
    'entity.mammoth.hurt': [f'mammoth/hurt{i}' for i in range(1, 4)],
    'entity.mammoth.death': ['mammoth/death1', 'mammoth/death2'],
    'entity.mammoth.calf': [f'mammoth/calf{i}' for i in range(1, 4)],
    'entity.mammoth.spray': ['mammoth/spray1', 'mammoth/spray2'],
})
NEW_EVENTS.update({
    'entity.mammoth.ambient': 32, 'entity.mammoth.trumpet': 96, 'entity.mammoth.threat': 48, 'entity.mammoth.alarm': 96,
    'entity.mammoth.rumble': 128, 'entity.mammoth.mate': 96, 'entity.mammoth.mourn': 48, 'entity.mammoth.attack': 32,
    'entity.mammoth.hurt': 40, 'entity.mammoth.death': 64, 'entity.mammoth.calf': 24, 'entity.mammoth.spray': 16,
    'entity.mammoth.step': 40,
})

# Deinotherium: the library's deinotherium folder (alarm_call, death, hurt x3, living x14, mate_call x3, threat x4) - and
# TWELVE of those recordings (living 4, 5, 6, 8, 9, 13, mate_call 1-3, threat 2-4) are byte-for-byte the Mammoth's own.
# The two must not sound alike, so EVERY Deinotherium file is varied from its source (and only from its own folder):
# the bigger animal - 10-12 t against a mammoth's 6-8 t, a longer body, a lower skull, a shorter trunk - sounds DEEPER,
# DARKER and SLOWER:
#  - tape-style pitch down (0.76-0.9: the formants fall with it - a bigger head and chest), with a rubberband time
#    stretch (tempo < 1) on the longer calls: slower, heavier calls, not just the mammoth's slowed down
#  - EQ (_DN_EQ): a low-shelf boost (the chest's boom), a cut in the presence band (~2.5 kHz) and a low-pass from
#    ~3.6 kHz - a muffled, rumbling timbre in place of the mammoth's brighter, brassier one
#  - layering (_DN_SUB, on the twelve shared recordings): the call doubled with a copy pitched down an octave with its
#    formants kept (rubberband) and low-passed, mixed in under it - a sub-harmonic rumble that the mammoth's lack;
#    the threats get a slow tremolo (a throbbing growl-rumble)
#  ambient - living 1-7 and 10-14 (the unique ones deepened, the shared ones deepened and layered)
#  trumpet - the alarm call and threat 1 (unique) pitched down a little and layered: a hoarse, low trumpet
#  threat  - threats 2-4 (shared) pitched well down, layered, with a slow tremolo; mate - the three mate calls (shared)
#            pitched down, stretched and layered (also the musth rumble)
#  attack  - the onsets of hurt 1 and threat 1, low and short;  hurt - hurt 1-3 deepened;  death - the death cry
#            deepened, and again lower and stretched
#  calf    - living 3 and 10 (unique - not the short shared ones) pitched up: a calf's squeal
#  step    - the shared stomp recordings, lower than any other animal's (0.8): ten tonnes
HEAVY_STEPS['deinotherium'] = 0.8
_DN = 'deinotherium'
_DN_EQ = 'lowshelf=f=180:g=5,equalizer=f=2500:t=q:w=1.0:g=-6,lowpass=f=3600'
_DN_SUB = 'asplit[a][b];[b]rubberband=pitch=0.5:formant=preserved,lowpass=f=900,volume=0.55[c];[a][c]amix=inputs=2:normalize=0,'
_DN_SHARED = {4, 5, 6, 8, 9, 13}
VOICE.update({
    **{(_DN, f'ambient{k}'): (dino(_DN, f'living_{i}'), 0.82 if i in _DN_SHARED else 0.88,
                              ('rubberband=tempo=0.9,' + _DN_SUB if i in _DN_SHARED else '') + _DN_EQ)
       for k, i in enumerate((1, 2, 3, 4, 5, 6, 7, 10, 11, 12, 13, 14), 1)},
    (_DN, 'trumpet1'): (dino(_DN, 'alarm_call'), 0.9, 'rubberband=tempo=0.92,' + _DN_SUB + 'lowshelf=f=200:g=4,lowpass=f=4800'),
    (_DN, 'trumpet2'): (dino(_DN, 'threat_1'), 0.86, _DN_SUB + 'lowshelf=f=200:g=4,lowpass=f=4500'),
    (_DN, 'threat1'): (dino(_DN, 'threat_2'), 0.8, _DN_SUB + 'tremolo=f=5:d=0.35,' + _DN_EQ),
    (_DN, 'threat2'): (dino(_DN, 'threat_3'), 0.78, 'rubberband=tempo=0.9,' + _DN_SUB + 'tremolo=f=4:d=0.3,' + _DN_EQ),
    (_DN, 'threat3'): (dino(_DN, 'threat_4'), 0.8, _DN_SUB + 'tremolo=f=6:d=0.3,' + _DN_EQ),
    (_DN, 'attack1'): (dino(_DN, 'hurt_1'), 0.85, 'atrim=0:0.6,' + _DN_EQ),
    (_DN, 'attack2'): (dino(_DN, 'threat_1'), 0.82, 'atrim=0:0.7,' + _DN_EQ),
    **{(_DN, f'hurt{i}'): (dino(_DN, f'hurt_{i}'), 0.88 - 0.02 * i, _DN_EQ) for i in (1, 2, 3)},
    (_DN, 'death1'): (dino(_DN, 'death'), 0.88, _DN_EQ),
    (_DN, 'death2'): (dino(_DN, 'death'), 0.8, 'rubberband=tempo=0.85,' + _DN_SUB + _DN_EQ),
    **{(_DN, f'mate{i}'): (dino(_DN, f'mate_call_{i}'), 0.78, 'rubberband=tempo=0.88,' + _DN_SUB + _DN_EQ) for i in (1, 2, 3)},
    (_DN, 'calf1'): (dino(_DN, 'living_3'), 1.45, 'highpass=f=180,lowpass=f=6000'),
    (_DN, 'calf2'): (dino(_DN, 'living_10'), 1.5, 'highpass=f=180,lowpass=f=6000'),
})
EVENTS.update({
    'entity.deinotherium.ambient': [f'deinotherium/ambient{i}' for i in range(1, 13)],
    'entity.deinotherium.trumpet': ['deinotherium/trumpet1', 'deinotherium/trumpet2', ('deinotherium/trumpet1', 0.94)],
    'entity.deinotherium.threat': ['deinotherium/threat1', 'deinotherium/threat2', 'deinotherium/threat3'],
    'entity.deinotherium.attack': ['deinotherium/attack1', 'deinotherium/attack2'],
    'entity.deinotherium.hurt': [f'deinotherium/hurt{i}' for i in range(1, 4)],
    'entity.deinotherium.death': ['deinotherium/death1', 'deinotherium/death2'],
    'entity.deinotherium.calf': ['deinotherium/calf1', 'deinotherium/calf2'],
    'entity.deinotherium.mate': ['deinotherium/mate1', 'deinotherium/mate2', 'deinotherium/mate3'],
})
NEW_EVENTS.update({
    'entity.deinotherium.ambient': 40, 'entity.deinotherium.trumpet': 128, 'entity.deinotherium.threat': 56,
    'entity.deinotherium.attack': 32, 'entity.deinotherium.hurt': 48, 'entity.deinotherium.death': 64,
    'entity.deinotherium.calf': 24, 'entity.deinotherium.mate': 96, 'entity.deinotherium.step': 40,
})

# Elasmotherium: the library's elasmotherium folder has death, hurt x2, living x7 and threat (48 kHz). Its hurt_1 and
# hurt_2 are BYTE-IDENTICAL to the arsinoitherium folder's hurt_1 / hurt_2 - so here they are always played lower (0.86
# / 0.9) with the highs rolled off and a bass shelf (a bigger, deeper, woollier animal), never as they are. Everything
# else is derived from its own recordings only:
#  ambient - the living calls (living 7, the long one, a little lower) - not living 3: it is the same recording as the
#            threat (decoded sample for sample), kept for the warning only
#  bellow  - the herd's alarm / the duel's victory (ROAR): living 7 and the threat played lower (0.86 / 0.84), low-passed
#            and bass-shelved - a deep, far-carrying bellow
#  threat  - the warning snort and grunt (SNARL, the wind-up): the threat whole, and lower (0.93) with a rough tremolo
#  charge  - the bellow as it launches into the charge: the threat's first second, lower (0.9), with a bass shelf
#  attack  - the horn's blow: the onsets (~0.35-0.45 s) of the threat and living 4 played higher (1.18 / 1.22) - a grunt
#  hurt    - hurt 1 and hurt 2 varied as above (+ hurt 1 a little higher still: a third cry)
#  death   - the death cry, whole
#  calf    - a calf's bleat: living 2 and living 5 played much higher (1.55 / 1.62), thinned (high-pass)
#  step    - the shared stomp recordings, deep (0.88): a 3.5 t rhino
HEAVY_STEPS['elasmotherium'] = 0.88
_EL = 'elasmotherium'
_EL_HURT = 'lowpass=f=3200,bass=g=4:f=140'          # (the shared hurt cries: deeper and duller than the arsinoitherium's)
VOICE.update({
    **{('elasmotherium', f'ambient{i}'): (dino(_EL, f'living_{n}'), 1.0, '') for i, n in enumerate((1, 2, 4, 5, 6), 1)},
    ('elasmotherium', 'ambient6'): (dino(_EL, 'living_7'), 0.95, ''),
    ('elasmotherium', 'bellow1'): (dino(_EL, 'living_7'), 0.86, 'lowpass=f=2400,bass=g=5:f=120'),
    ('elasmotherium', 'bellow2'): (dino(_EL, 'threat_1'), 0.84, 'lowpass=f=2400,bass=g=5:f=120'),
    ('elasmotherium', 'threat1'): (dino(_EL, 'threat_1'), 1.0, ''),
    ('elasmotherium', 'threat2'): (dino(_EL, 'threat_1'), 0.93, 'tremolo=f=9:d=0.4'),
    ('elasmotherium', 'charge1'): (dino(_EL, 'threat_1'), 0.9, 'atrim=0:1.0,bass=g=5:f=130'),
    ('elasmotherium', 'attack1'): (dino(_EL, 'threat_1'), 1.18, 'atrim=0:0.45'),
    ('elasmotherium', 'attack2'): (dino(_EL, 'living_4'), 1.22, 'atrim=0:0.38'),
    ('elasmotherium', 'hurt1'): (dino(_EL, 'hurt_1'), 0.86, _EL_HURT),
    ('elasmotherium', 'hurt2'): (dino(_EL, 'hurt_2'), 0.9, _EL_HURT),
    ('elasmotherium', 'hurt3'): (dino(_EL, 'hurt_1'), 0.95, 'lowpass=f=3600,bass=g=3:f=160'),
    ('elasmotherium', 'death1'): (dino(_EL, 'death_1'), 1.0, ''),
    ('elasmotherium', 'calf1'): (dino(_EL, 'living_2'), 1.55, 'highpass=f=220'),
    ('elasmotherium', 'calf2'): (dino(_EL, 'living_5'), 1.62, 'highpass=f=220'),
})
EVENTS.update({
    'entity.elasmotherium.ambient': [f'elasmotherium/ambient{i}' for i in range(1, 7)],
    'entity.elasmotherium.bellow': ['elasmotherium/bellow1', 'elasmotherium/bellow2'],
    'entity.elasmotherium.threat': ['elasmotherium/threat1', 'elasmotherium/threat2', ('elasmotherium/threat1', 0.95)],
    'entity.elasmotherium.charge': ['elasmotherium/charge1', ('elasmotherium/charge1', 0.94)],
    'entity.elasmotherium.attack': ['elasmotherium/attack1', 'elasmotherium/attack2'],
    'entity.elasmotherium.hurt': [f'elasmotherium/hurt{i}' for i in range(1, 4)],
    'entity.elasmotherium.death': ['elasmotherium/death1', ('elasmotherium/death1', 0.93)],
    'entity.elasmotherium.calf': ['elasmotherium/calf1', 'elasmotherium/calf2'],
})
NEW_EVENTS.update({
    'entity.elasmotherium.ambient': 32, 'entity.elasmotherium.bellow': 96, 'entity.elasmotherium.threat': 40,
    'entity.elasmotherium.charge': 64, 'entity.elasmotherium.attack': 32, 'entity.elasmotherium.hurt': 40,
    'entity.elasmotherium.death': 56, 'entity.elasmotherium.calf': 16, 'entity.elasmotherium.step': 40,
})

# Paraceratherium: the library's paraceratherium folder has only death, hurt x2, living x3 and threat x2 (44.1 kHz,
# stereo; none of them shared with another animal). The rest is derived from those eight recordings only:
#  ambient - the three living calls, whole, and living 2 a little lower (0.93): the grumbling, nasal browse-talk
#  call    - the contact BELLOW (ROAR: mother and calf, the herd, far off): living 2 and living 3 played much lower
#            (0.8 / 0.84), stretched (rubberband tempo 0.85) and softened (low-pass ~1.6 kHz) - a deep, far-carrying moan
#  alarm   - the sharp warning blast to the herd (a predator spotted): the first blast of threat 2 and the loud onset of
#            living 1, played a little higher (1.06 / 1.1), cut short, with a presence lift (EQ 1.8 kHz)
#  threat  - the warning-off snort-roar (a predator / a player too near the calf): threat 1 and 2 whole, and threat 2
#            lower (0.92) with a slow tremolo - the rumbling snort
#  attack  - the grunt of the stomp, the kick and the neck swing: the onsets (~0.6 s) of threat 1 and hurt 1, lower (0.9)
#  hurt    - the two hurt cries whole, and hurt 2 a little higher (1.08);  death - the death cry, whole and lower (0.94)
#  calf    - a calf's bleat: living 1 and living 3 played much higher (1.55 / 1.6), thinned (high-pass), and hurt 1
#            higher still (1.7), cut short - its distress squeal
#  step    - the shared stomp recordings, deep (0.66): the heaviest mammal ever, ~15 t on pillar legs
HEAVY_STEPS['paraceratherium'] = 0.66
_PC = 'paraceratherium'
VOICE.update({
    ('paraceratherium', 'ambient1'): (dino(_PC, 'living_01'), 1.0, ''),
    ('paraceratherium', 'ambient2'): (dino(_PC, 'living_02'), 1.0, ''),
    ('paraceratherium', 'ambient3'): (dino(_PC, 'living_03'), 1.0, ''),
    ('paraceratherium', 'ambient4'): (dino(_PC, 'living_02'), 0.93, 'lowpass=f=3200'),
    ('paraceratherium', 'call1'): (dino(_PC, 'living_02'), 0.8, 'rubberband=tempo=0.85,lowpass=f=1600'),
    ('paraceratherium', 'call2'): (dino(_PC, 'living_03'), 0.84, 'rubberband=tempo=0.85,lowpass=f=1800'),
    ('paraceratherium', 'alarm1'): (dino(_PC, 'threat_02'), 1.06, 'atrim=1.55:2.45,highpass=f=90,equalizer=f=1800:t=q:w=1.0:g=4'),
    ('paraceratherium', 'alarm2'): (dino(_PC, 'living_01'), 1.1, 'atrim=0.55:1.45,highpass=f=90,equalizer=f=1800:t=q:w=1.0:g=4'),
    ('paraceratherium', 'threat1'): (dino(_PC, 'threat_01'), 1.0, ''),
    ('paraceratherium', 'threat2'): (dino(_PC, 'threat_02'), 1.0, ''),
    ('paraceratherium', 'threat3'): (dino(_PC, 'threat_02'), 0.92, 'tremolo=f=6:d=0.35'),
    ('paraceratherium', 'attack1'): (dino(_PC, 'threat_01'), 0.9, 'atrim=1.75:2.45'),
    ('paraceratherium', 'attack2'): (dino(_PC, 'hurt_01'), 0.9, 'atrim=0.4:1.05'),
    ('paraceratherium', 'hurt1'): (dino(_PC, 'hurt_01'), 1.0, ''),
    ('paraceratherium', 'hurt2'): (dino(_PC, 'hurt_02'), 1.0, ''),
    ('paraceratherium', 'hurt3'): (dino(_PC, 'hurt_02'), 1.08, ''),
    ('paraceratherium', 'death1'): (dino(_PC, 'death'), 1.0, ''),
    ('paraceratherium', 'death2'): (dino(_PC, 'death'), 0.94, ''),
    ('paraceratherium', 'calf1'): (dino(_PC, 'living_01'), 1.55, 'highpass=f=220'),
    ('paraceratherium', 'calf2'): (dino(_PC, 'living_03'), 1.6, 'highpass=f=220'),
    ('paraceratherium', 'calf3'): (dino(_PC, 'hurt_01'), 1.7, 'atrim=0.3:1.2,highpass=f=260'),
})
EVENTS.update({
    'entity.paraceratherium.ambient': [f'paraceratherium/ambient{i}' for i in range(1, 5)],
    'entity.paraceratherium.call': ['paraceratherium/call1', 'paraceratherium/call2'],
    'entity.paraceratherium.alarm': ['paraceratherium/alarm1', 'paraceratherium/alarm2'],
    'entity.paraceratherium.threat': [f'paraceratherium/threat{i}' for i in range(1, 4)],
    'entity.paraceratherium.attack': ['paraceratherium/attack1', 'paraceratherium/attack2'],
    'entity.paraceratherium.hurt': [f'paraceratherium/hurt{i}' for i in range(1, 4)],
    'entity.paraceratherium.death': ['paraceratherium/death1', 'paraceratherium/death2'],
    'entity.paraceratherium.calf': [f'paraceratherium/calf{i}' for i in range(1, 4)],
})
NEW_EVENTS.update({
    'entity.paraceratherium.ambient': 32, 'entity.paraceratherium.call': 128, 'entity.paraceratherium.alarm': 64,
    'entity.paraceratherium.threat': 48, 'entity.paraceratherium.attack': 32, 'entity.paraceratherium.hurt': 40,
    'entity.paraceratherium.death': 64, 'entity.paraceratherium.calf': 24, 'entity.paraceratherium.step': 40,
})

# Leptictidium: the library's leptictidium folder has death x2, hurt x2 and living x4 (44.1 kHz; none of them shared with
# another animal - checked byte for byte). Its alarm squeak, the happy chirp for its owner, the threat hiss, the nip,
# the snuffling and the pup's squeaks are all derived from those eight recordings only:
#  ambient - the four calls (living 1-4), whole
#  chirp   - the happy chirp (tamed, greeting its owner, calling its young): living 4 and the start of living 2
#            (0-0.7 s) played higher (1.25 / 1.3) with a light presence lift - bright, short, friendly
#  alarm   - the alarm squeak: living 1's first call (0-0.6 s) and hurt 2's onset (0-0.45 s), sharply higher (1.45 /
#            1.38) through a high-pass - a piercing peep
#  threat  - the cornered hiss: living 3 lower (0.85) through a high-pass with a fast tremolo (a breathy rattle), and
#            hurt 1 at 0.9 the same way
#  attack  - the nip: the sharp onsets of living 4 (0-0.3 s) and hurt 1 (0-0.3 s), played higher (1.3 / 1.35)
#  sniff   - snuffling in the litter / at a hidden danger: living 2 and 3 high-passed hard (only the breath and
#            clicks left), sped up (1.6 / 1.5) and fluttered (tremolo 22 Hz) - the snout's rapid sniffs
#  hurt    - the two hurt cries, whole;  death - the two death cries, whole
#  pup     - a pup's squeaks: living 4 and 1 played much higher (1.7 / 1.75)
# Footsteps: the block's own step sounds (leaf litter, grass), barely audible - like the other small pets.
_LP = 'leptictidium'
VOICE.update({
    **{('leptictidium', f'ambient{i}'): (dino(_LP, f'living_{i}'), 1.0, '') for i in range(1, 5)},
    ('leptictidium', 'chirp1'): (dino(_LP, 'living_4'), 1.25, 'equalizer=f=3000:t=q:w=1.0:g=3'),
    ('leptictidium', 'chirp2'): (dino(_LP, 'living_2'), 1.3, 'atrim=0:0.7,asetpts=PTS-STARTPTS,equalizer=f=3000:t=q:w=1.0:g=3'),
    ('leptictidium', 'alarm1'): (dino(_LP, 'living_1'), 1.45, 'atrim=0:0.6,asetpts=PTS-STARTPTS,highpass=f=700'),
    ('leptictidium', 'alarm2'): (dino(_LP, 'hurt_2'), 1.38, 'atrim=0:0.45,asetpts=PTS-STARTPTS,highpass=f=700'),
    ('leptictidium', 'threat1'): (dino(_LP, 'living_3'), 0.85, 'atrim=0:1.3,highpass=f=900,tremolo=f=18:d=0.55'),
    ('leptictidium', 'threat2'): (dino(_LP, 'hurt_1'), 0.9, 'highpass=f=900,tremolo=f=18:d=0.55'),
    ('leptictidium', 'attack1'): (dino(_LP, 'living_4'), 1.3, 'atrim=0:0.3'),
    ('leptictidium', 'attack2'): (dino(_LP, 'hurt_1'), 1.35, 'atrim=0:0.3'),
    ('leptictidium', 'sniff1'): (dino(_LP, 'living_2'), 1.6, 'highpass=f=2500,tremolo=f=22:d=0.8,atrim=0:0.7'),
    ('leptictidium', 'sniff2'): (dino(_LP, 'living_3'), 1.5, 'highpass=f=2500,tremolo=f=22:d=0.8,atrim=0:0.8'),
    ('leptictidium', 'hurt1'): (dino(_LP, 'hurt_1'), 1.0, ''),
    ('leptictidium', 'hurt2'): (dino(_LP, 'hurt_2'), 1.0, ''),
    ('leptictidium', 'death1'): (dino(_LP, 'death_1'), 1.0, ''),
    ('leptictidium', 'death2'): (dino(_LP, 'death_2'), 1.0, ''),
    ('leptictidium', 'pup1'): (dino(_LP, 'living_4'), 1.7, ''),
    ('leptictidium', 'pup2'): (dino(_LP, 'living_1'), 1.75, 'atrim=0:0.9'),
})
EVENTS.update({
    'entity.leptictidium.ambient': [f'leptictidium/ambient{i}' for i in range(1, 5)],
    'entity.leptictidium.chirp': ['leptictidium/chirp1', 'leptictidium/chirp2', ('leptictidium/chirp1', 1.08)],
    'entity.leptictidium.alarm': ['leptictidium/alarm1', 'leptictidium/alarm2'],
    'entity.leptictidium.threat': ['leptictidium/threat1', 'leptictidium/threat2'],
    'entity.leptictidium.attack': ['leptictidium/attack1', 'leptictidium/attack2'],
    'entity.leptictidium.sniff': ['leptictidium/sniff1', 'leptictidium/sniff2', ('leptictidium/sniff1', 1.12)],
    'entity.leptictidium.hurt': ['leptictidium/hurt1', 'leptictidium/hurt2'],
    'entity.leptictidium.death': ['leptictidium/death1', 'leptictidium/death2'],
    'entity.leptictidium.pup': ['leptictidium/pup1', 'leptictidium/pup2'],
})
NEW_EVENTS.update({
    'entity.leptictidium.ambient': 12, 'entity.leptictidium.chirp': 16, 'entity.leptictidium.alarm': 24,
    'entity.leptictidium.threat': 12, 'entity.leptictidium.attack': 10, 'entity.leptictidium.sniff': 8,
    'entity.leptictidium.hurt': 12, 'entity.leptictidium.death': 12, 'entity.leptictidium.pup': 10,
})

# Dodo: the library's dodo folder has death x2, hurt x2 and living x3 (none of them shared with another animal; the
# Raphus rex has its own raphusrex recordings, not used here). Everything else is derived from these seven only:
#  ambient - the three calls (living 1-3), whole, and living 2 once more a little lower
#  call    - the happy, honking contact call (greeting, the wing-flap display): living 1 and 3 a little higher and brighter
#  alarm   - the squawk: the hurt cries higher through a high-pass, and living 2's onset higher still, doubled (aecho)
#  threat  - the bluffing honk-hiss: living 3 lower with a fast tremolo, the hurt cry lower with a slower one
#  attack  - the peck's grunt: the sharp onsets of living 1 and hurt 2, cut short, a little higher
#  hurt    - the two hurt cries, whole;  death - the two death cries, whole, the second lower and drawn out with an echo
#  chick   - a chick's peeps: living 2 and 3 played much higher (1.7 / 1.75)
#  (footsteps: the step sound of the block it walks on)
_DO = 'dodo'
VOICE.update({
    ('dodo', 'ambient1'): (dino(_DO, 'living_1'), 1.0, ''),
    ('dodo', 'ambient2'): (dino(_DO, 'living_2'), 1.0, ''),
    ('dodo', 'ambient3'): (dino(_DO, 'living_3'), 1.0, ''),
    ('dodo', 'ambient4'): (dino(_DO, 'living_2'), 0.92, ''),
    ('dodo', 'call1'): (dino(_DO, 'living_1'), 1.12, 'highpass=f=150,treble=g=3'),
    ('dodo', 'call2'): (dino(_DO, 'living_3'), 1.1, 'highpass=f=150,treble=g=3'),
    ('dodo', 'alarm1'): (dino(_DO, 'hurt_1'), 1.25, 'highpass=f=500'),
    ('dodo', 'alarm2'): (dino(_DO, 'hurt_2'), 1.3, 'highpass=f=500'),
    ('dodo', 'alarm3'): (dino(_DO, 'living_2'), 1.35, 'highpass=f=600,atrim=0:0.6,aecho=0.8:0.85:90|180:0.6|0.4'),
    ('dodo', 'threat1'): (dino(_DO, 'living_3'), 0.85, 'tremolo=f=13:d=0.5'),
    ('dodo', 'threat2'): (dino(_DO, 'hurt_1'), 0.8, 'tremolo=f=9:d=0.4'),
    ('dodo', 'attack1'): (dino(_DO, 'living_1'), 1.15, 'atrim=0:0.3'),
    ('dodo', 'attack2'): (dino(_DO, 'hurt_2'), 1.2, 'atrim=0:0.2'),
    ('dodo', 'hurt1'): (dino(_DO, 'hurt_1'), 1.0, ''),
    ('dodo', 'hurt2'): (dino(_DO, 'hurt_2'), 1.0, ''),
    ('dodo', 'death1'): (dino(_DO, 'death_1'), 1.0, ''),
    ('dodo', 'death2'): (dino(_DO, 'death_2'), 0.88, 'aecho=0.8:0.7:120:0.35'),
    ('dodo', 'chick1'): (dino(_DO, 'living_2'), 1.7, ''),
    ('dodo', 'chick2'): (dino(_DO, 'living_3'), 1.75, ''),
})
EVENTS.update({
    'entity.dodo.ambient': [f'dodo/ambient{i}' for i in range(1, 5)],
    'entity.dodo.call': ['dodo/call1', 'dodo/call2'],
    'entity.dodo.alarm': ['dodo/alarm1', 'dodo/alarm2', 'dodo/alarm3'],
    'entity.dodo.threat': ['dodo/threat1', 'dodo/threat2'],
    'entity.dodo.attack': ['dodo/attack1', 'dodo/attack2'],
    'entity.dodo.hurt': ['dodo/hurt1', 'dodo/hurt2', ('dodo/hurt1', 1.08)],
    'entity.dodo.death': ['dodo/death1', 'dodo/death2'],
    'entity.dodo.chick': ['dodo/chick1', 'dodo/chick2'],
})
NEW_EVENTS.update({
    'entity.dodo.ambient': 16, 'entity.dodo.call': 24, 'entity.dodo.alarm': 32, 'entity.dodo.threat': 16,
    'entity.dodo.attack': 12, 'entity.dodo.hurt': 16, 'entity.dodo.death': 16, 'entity.dodo.chick': 10,
})

# Kairuku (the giant penguin): the library's kairuku folder has calling, death, injured and living x2 (44.1 kHz stereo;
# none of them shared with another animal - checked byte for byte). The ecstatic display's bray, the contact call, the
# chick's peep, the threat call, the peck and the muffled underwater call are derived from those five recordings only:
#  ambient - the two living calls, whole (and living 1 a shade lower)
#  call    - the contact / alarm call: the first 1.3 s of the calling recording, and injured's onset (0-0.5 s) a little
#            higher (1.08) - short and sharp
#  bray    - the ecstatic display: the whole calling recording; and a longer, fuller bray - the calling recording
#            stretched in time (atempo 0.85: the same pitch, slower) a little lower (0.95) with a short echo (two birds
#            braying together: the colony chorus)
#  chick   - the chick's peep: living 1 and 2 played much higher (1.6 / 1.7) and the call's first half-second higher (1.55)
#  threat  - the threat call: injured lower (0.82) with a slow tremolo (a throaty rattle), and living 2 lower (0.8),
#            low-passed - a growling honk
#  attack  - the peck: the sharp onsets of injured (0-0.35 s) and living 1 (0-0.2 s), higher (1.2 / 1.25)
#  swim    - its call under water: living 1 and 2 low-passed hard (700 Hz) with a fast tremolo (a bubbling burble), a
#            little lower (0.9)
#  hurt    - the injured cry, whole (and a shade higher);  death - the death cry, whole (and a shade lower)
# Footsteps: the block's own step sounds (the slap of webbed feet), quiet.
_KA = 'kairuku'
VOICE.update({
    ('kairuku', 'ambient1'): (dino(_KA, 'living_1'), 1.0, ''),
    ('kairuku', 'ambient2'): (dino(_KA, 'living_2'), 1.0, ''),
    ('kairuku', 'call1'): (dino(_KA, 'calling'), 1.0, 'atrim=0:1.3,asetpts=PTS-STARTPTS'),
    ('kairuku', 'call2'): (dino(_KA, 'injured'), 1.08, 'atrim=0:0.5,asetpts=PTS-STARTPTS'),
    ('kairuku', 'bray1'): (dino(_KA, 'calling'), 1.0, ''),
    ('kairuku', 'bray2'): (dino(_KA, 'calling'), 0.95, 'atempo=0.85,aecho=0.8:0.6:90:0.35'),
    ('kairuku', 'chick1'): (dino(_KA, 'living_1'), 1.6, ''),
    ('kairuku', 'chick2'): (dino(_KA, 'living_2'), 1.7, ''),
    ('kairuku', 'chick3'): (dino(_KA, 'calling'), 1.55, 'atrim=0:0.5,asetpts=PTS-STARTPTS'),
    ('kairuku', 'threat1'): (dino(_KA, 'injured'), 0.82, 'tremolo=f=9:d=0.5'),
    ('kairuku', 'threat2'): (dino(_KA, 'living_2'), 0.8, 'lowpass=f=1800'),
    ('kairuku', 'attack1'): (dino(_KA, 'injured'), 1.2, 'atrim=0:0.35'),
    ('kairuku', 'attack2'): (dino(_KA, 'living_1'), 1.25, 'atrim=0:0.2'),
    ('kairuku', 'swim1'): (dino(_KA, 'living_1'), 0.9, 'lowpass=f=700,tremolo=f=16:d=0.6'),
    ('kairuku', 'swim2'): (dino(_KA, 'living_2'), 0.9, 'lowpass=f=700,tremolo=f=16:d=0.6'),
    ('kairuku', 'hurt1'): (dino(_KA, 'injured'), 1.0, ''),
    ('kairuku', 'death1'): (dino(_KA, 'death'), 1.0, ''),
})
EVENTS.update({
    'entity.kairuku.ambient': ['kairuku/ambient1', 'kairuku/ambient2', ('kairuku/ambient1', 0.94)],
    'entity.kairuku.call': ['kairuku/call1', 'kairuku/call2'],
    'entity.kairuku.bray': ['kairuku/bray1', 'kairuku/bray2'],
    'entity.kairuku.chick': ['kairuku/chick1', 'kairuku/chick2', 'kairuku/chick3'],
    'entity.kairuku.threat': ['kairuku/threat1', 'kairuku/threat2'],
    'entity.kairuku.attack': ['kairuku/attack1', 'kairuku/attack2'],
    'entity.kairuku.swim': ['kairuku/swim1', 'kairuku/swim2'],
    'entity.kairuku.hurt': ['kairuku/hurt1', ('kairuku/hurt1', 1.1)],
    'entity.kairuku.death': ['kairuku/death1', ('kairuku/death1', 0.92)],
})
NEW_EVENTS.update({
    'entity.kairuku.ambient': 16, 'entity.kairuku.call': 24, 'entity.kairuku.bray': 40, 'entity.kairuku.chick': 12,
    'entity.kairuku.threat': 16, 'entity.kairuku.attack': 10, 'entity.kairuku.swim': 12, 'entity.kairuku.hurt': 16,
    'entity.kairuku.death': 16,
})

for sp in HEAVY_STEPS:
    EVENTS[f'entity.{sp}.step'] = [f'{sp}/step{i}' for i in range(1, 9)]   # (8 since 1.6: tools/sound_tools/footsteps.py)
for sp in LIGHT_STEPS:
    EVENTS[f'entity.{sp}.step'] = [f'{sp}/step{i}' for i in range(1, 9)]
    EVENTS[f'entity.{sp}.step_run'] = [f'{sp}/run{i}' for i in range(1, 9)]


# ---------------------------------------------------------------------------------------------------------- build

# Hyaenodon: the library's hyaenodon folder has calling, death x2, hurt x2, living x3 and threat (none of them shared
# with another animal). Used whole: ambient (living 1 and 3, and living 2 - a 7.6 s run of calls - cut into its two
# halves), call (the calling whoop), threat, hurt, death. Derived from its own recordings only:
#  call   - the whoop played lower (0.9) through a low-pass: a deeper answer; the last calls of living 2 a little lower
#  yip    - the pack's excited giggling (mobbing, squabbling, calling to a kill): the short calls at the end of the
#           calling recording and the start of living 2 played higher (1.22-1.3), and living 1 with a fast tremolo
#  attack - the snap and crunch: the sharp onsets (~0.35-0.5 s) of the threat, hurt 1 and living 1, played higher, the
#           last one low-passed (the crack of the bite)
#  pup    - a pup's squeals: living 1 and 3 played much higher (1.6-1.65)
#  breath - living 3 and 1 played low (0.62-0.66), low-passed at 700 Hz and softened: a rumbling breath at rest
LIGHT_STEPS['hyaenodon'] = 1.5          # ~200 kg on padded, flat-footed paws: between the Smilodon's and a raptor's
_HY = 'hyaenodon'
VOICE.update({
    ('hyaenodon', 'ambient1'): (dino(_HY, 'living_1'), 1.0, ''),
    ('hyaenodon', 'ambient2'): (dino(_HY, 'living_3'), 1.0, ''),
    ('hyaenodon', 'ambient3'): (dino(_HY, 'living_2'), 1.0, 'atrim=0:3.8,asetpts=PTS-STARTPTS'),
    ('hyaenodon', 'ambient4'): (dino(_HY, 'living_2'), 1.0, 'atrim=3.8:7.6,asetpts=PTS-STARTPTS'),
    ('hyaenodon', 'call1'): (dino(_HY, 'calling'), 1.0, ''),
    ('hyaenodon', 'call2'): (dino(_HY, 'calling'), 0.9, 'lowpass=f=4500'),
    ('hyaenodon', 'call3'): (dino(_HY, 'living_2'), 0.95, 'atrim=4.6:7.2,asetpts=PTS-STARTPTS'),
    ('hyaenodon', 'yip1'): (dino(_HY, 'calling'), 1.22, 'atrim=2.0:3.4,asetpts=PTS-STARTPTS,highpass=f=300'),
    ('hyaenodon', 'yip2'): (dino(_HY, 'living_2'), 1.3, 'atrim=0:1.5,asetpts=PTS-STARTPTS,highpass=f=300'),
    ('hyaenodon', 'yip3'): (dino(_HY, 'living_1'), 1.25, 'tremolo=f=11:d=0.55'),
    ('hyaenodon', 'threat1'): (dino(_HY, 'threat'), 1.0, ''),
    ('hyaenodon', 'threat2'): (dino(_HY, 'threat'), 0.9, 'lowpass=f=3500,tremolo=f=18:d=0.35'),
    ('hyaenodon', 'attack1'): (dino(_HY, 'threat'), 1.15, 'atrim=0.08:0.6,asetpts=PTS-STARTPTS'),
    ('hyaenodon', 'attack2'): (dino(_HY, 'hurt_1'), 1.2, 'atrim=0.05:0.42,asetpts=PTS-STARTPTS'),
    ('hyaenodon', 'attack3'): (dino(_HY, 'living_1'), 1.1, 'atrim=0:0.4,asetpts=PTS-STARTPTS,lowpass=f=2500'),
    ('hyaenodon', 'hurt1'): (dino(_HY, 'hurt_1'), 1.0, ''),
    ('hyaenodon', 'hurt2'): (dino(_HY, 'hurt_2'), 1.0, ''),
    ('hyaenodon', 'death1'): (dino(_HY, 'death_1'), 1.0, ''),
    ('hyaenodon', 'death2'): (dino(_HY, 'death_2'), 1.0, ''),
    ('hyaenodon', 'pup1'): (dino(_HY, 'living_1'), 1.6, 'highpass=f=260'),
    ('hyaenodon', 'pup2'): (dino(_HY, 'living_3'), 1.65, 'highpass=f=260'),
    ('hyaenodon', 'breath1'): (dino(_HY, 'living_3'), 0.66, 'lowpass=f=700,volume=0.6'),
    ('hyaenodon', 'breath2'): (dino(_HY, 'living_1'), 0.62, 'lowpass=f=700,volume=0.6'),
})
EVENTS.update({
    'entity.hyaenodon.ambient': [f'hyaenodon/ambient{i}' for i in range(1, 5)],
    'entity.hyaenodon.call': ['hyaenodon/call1', 'hyaenodon/call2', 'hyaenodon/call3'],
    'entity.hyaenodon.yip': ['hyaenodon/yip1', 'hyaenodon/yip2', 'hyaenodon/yip3', ('hyaenodon/yip1', 1.08)],
    'entity.hyaenodon.threat': ['hyaenodon/threat1', 'hyaenodon/threat2'],
    'entity.hyaenodon.attack': [f'hyaenodon/attack{i}' for i in range(1, 4)],
    'entity.hyaenodon.hurt': ['hyaenodon/hurt1', 'hyaenodon/hurt2', ('hyaenodon/hurt1', 1.08)],
    'entity.hyaenodon.death': ['hyaenodon/death1', 'hyaenodon/death2'],
    'entity.hyaenodon.pup': ['hyaenodon/pup1', 'hyaenodon/pup2'],
    'entity.hyaenodon.breath': ['hyaenodon/breath1', 'hyaenodon/breath2'],
    'entity.hyaenodon.step': [f'hyaenodon/step{i}' for i in range(1, 9)],
    'entity.hyaenodon.step_run': [f'hyaenodon/run{i}' for i in range(1, 9)],
})
NEW_EVENTS.update({
    'entity.hyaenodon.ambient': 24, 'entity.hyaenodon.call': 80, 'entity.hyaenodon.yip': 40, 'entity.hyaenodon.threat': 24,
    'entity.hyaenodon.attack': 24, 'entity.hyaenodon.hurt': 32, 'entity.hyaenodon.death': 40, 'entity.hyaenodon.pup': 16,
    'entity.hyaenodon.breath': 12, 'entity.hyaenodon.step': 12, 'entity.hyaenodon.step_run': 16,
})

# Titanis: the library's titanis folder has death, hurt x2, living x6 and threat (none of them shared with another
# animal). Used whole: ambient (the six living calls), threat, hurt, death. Derived from its own recordings only:
#  call    - the shrill, whistling contact call of a hunting pair (one flushes, the other answers): living 2, 6 and 3
#            played higher (1.28-1.38) through a high-pass, with a short ringing echo (a call that carries)
#  display - the screech of the crest-and-wing display: living 4 (its longest call) played lower with a fast rattle,
#            and the middle of the threat a little higher, rattled too
#  attack  - the strike: the sharp onsets (~0.4 s) of hurt 2, living 4 and the threat, played higher (a harsh shriek)
#  clack   - the beak clack (the warning, and the hatchet blows landing): a ~35 ms slice of the sharpest onset (hurt 2,
#            the threat) played very high (2.1-2.4) through a steep high-pass, doubled by a 60-75 ms echo (clack-clack)
#  chick   - a chick's peeps: living 1, 5 and 6 played much higher (1.7-1.8)
#  death   - also a darker one: the death cry lower (0.9) through a low-pass
#  step    - quick, springy footfalls from the shared stomp recordings (~150 kg on long bird's legs)
LIGHT_STEPS['titanis'] = 1.45
_TI = 'titanis'
_CUT = 'asetpts=PTS-STARTPTS'
VOICE.update({
    **{('titanis', f'ambient{i}'): (dino(_TI, f'living_{i}'), 1.0, '') for i in range(1, 7)},
    ('titanis', 'call1'): (dino(_TI, 'living_2'), 1.32, 'highpass=f=700,aecho=0.8:0.6:90:0.25'),
    ('titanis', 'call2'): (dino(_TI, 'living_6'), 1.38, 'highpass=f=700,aecho=0.8:0.6:110:0.25'),
    ('titanis', 'call3'): (dino(_TI, 'living_3'), 1.28, 'highpass=f=650,aecho=0.8:0.6:100:0.2'),
    ('titanis', 'threat1'): (dino(_TI, 'threat_1'), 1.0, ''),
    ('titanis', 'threat2'): (dino(_TI, 'threat_1'), 0.9, f'atrim=0:2.4,{_CUT},lowpass=f=4000'),
    ('titanis', 'display1'): (dino(_TI, 'living_4'), 0.92, 'tremolo=f=15:d=0.45'),
    ('titanis', 'display2'): (dino(_TI, 'threat_1'), 1.08, f'atrim=0.3:1.9,{_CUT},tremolo=f=13:d=0.4'),
    ('titanis', 'attack1'): (dino(_TI, 'hurt_2'), 1.15, f'atrim=0.12:0.55,{_CUT}'),
    ('titanis', 'attack2'): (dino(_TI, 'living_4'), 1.2, f'atrim=0.25:0.65,{_CUT},highpass=f=250'),
    ('titanis', 'attack3'): (dino(_TI, 'threat_1'), 1.18, f'atrim=0.3:0.72,{_CUT}'),
    ('titanis', 'clack1'): (dino(_TI, 'hurt_2'), 2.2, f'atrim=0.08:0.115,{_CUT},highpass=f=1600,apad=pad_dur=0.12,aecho=0.6:0.6:65:0.55'),
    ('titanis', 'clack2'): (dino(_TI, 'threat_1'), 2.4, f'atrim=0.14:0.175,{_CUT},highpass=f=1800,apad=pad_dur=0.12,aecho=0.6:0.6:75:0.5'),
    ('titanis', 'clack3'): (dino(_TI, 'hurt_1'), 2.1, f'atrim=0.12:0.155,{_CUT},highpass=f=1500,apad=pad_dur=0.12,aecho=0.6:0.6:60:0.5'),
    ('titanis', 'hurt1'): (dino(_TI, 'hurt_1'), 1.0, ''),
    ('titanis', 'hurt2'): (dino(_TI, 'hurt_2'), 1.0, ''),
    ('titanis', 'death1'): (dino(_TI, 'death_1'), 1.0, ''),
    ('titanis', 'death2'): (dino(_TI, 'death_1'), 0.9, 'lowpass=f=3500'),
    ('titanis', 'chick1'): (dino(_TI, 'living_1'), 1.75, 'highpass=f=300'),
    ('titanis', 'chick2'): (dino(_TI, 'living_5'), 1.7, 'highpass=f=300'),
    ('titanis', 'chick3'): (dino(_TI, 'living_6'), 1.8, 'highpass=f=300'),
})
EVENTS.update({
    'entity.titanis.ambient': [f'titanis/ambient{i}' for i in range(1, 7)],
    'entity.titanis.call': ['titanis/call1', 'titanis/call2', 'titanis/call3'],
    'entity.titanis.threat': ['titanis/threat1', 'titanis/threat2'],
    'entity.titanis.display': ['titanis/display1', 'titanis/display2'],
    'entity.titanis.attack': ['titanis/attack1', 'titanis/attack2', 'titanis/attack3'],
    'entity.titanis.clack': ['titanis/clack1', 'titanis/clack2', 'titanis/clack3', ('titanis/clack1', 0.9)],
    'entity.titanis.hurt': ['titanis/hurt1', 'titanis/hurt2', ('titanis/hurt1', 1.08)],
    'entity.titanis.death': ['titanis/death1', 'titanis/death2'],
    'entity.titanis.chick': ['titanis/chick1', 'titanis/chick2', 'titanis/chick3'],
    'entity.titanis.step': [f'titanis/step{i}' for i in range(1, 9)],
    'entity.titanis.step_run': [f'titanis/run{i}' for i in range(1, 9)],
})
NEW_EVENTS.update({
    'entity.titanis.ambient': 32, 'entity.titanis.call': 96, 'entity.titanis.threat': 40, 'entity.titanis.display': 48,
    'entity.titanis.attack': 32, 'entity.titanis.clack': 24, 'entity.titanis.hurt': 40, 'entity.titanis.death': 48,
    'entity.titanis.chick': 16, 'entity.titanis.step': 16, 'entity.titanis.step_run': 20,
})

# Deinosuchus: the library's deinosuchus folder has attack, call, death, death_roll, injured and living x2 (none of them
# shared with another animal). Used whole: ambient (living 1 and 2), attack, the death roll, hurt (injured), death, and
# the call as its roar. Derived from its own recordings only (nothing from another animal):
#  bellow    - the territorial BELLOW (the infrasound that makes the water "dance" on its back): the call and living 1
#              played low (0.65-0.72), doubled with a copy an octave down (rubberband, formants kept) under a low-pass
#  hiss      - the open-mouthed hiss: the attack and living 2 high-passed (only the breath noise left), the attack slowed
#  threat    - a low growl: living 2 lower with a fast tremolo, the injured cry low and dull
#  hatchling - the hatchlings' chirps ("umph-umph", calling the mother from the nest): living 1 and 2 and the injured cry
#              played an octave and more up (2.0-2.2), cut to their first half second
#  headslap  - the jaw slap on the water that goes with the bellow: the attack's and the death roll's sharp onsets
#              played low through a low-pass (a deep smack)
#  and variants of the call, the attack, the death roll, the hurt and death cries (pitch, low-pass)
HEAVY_STEPS['deinosuchus'] = 1.06       # ~5 t on four short legs: heavy, but low and shuffling, not a theropod's thud
_DS = 'deinosuchus'
_DS_SUB = 'asplit[a][b];[b]rubberband=pitch=0.5:formant=preserved,lowpass=f=700,volume=0.6[c];[a][c]amix=inputs=2:normalize=0,'
VOICE.update({
    ('deinosuchus', 'ambient1'): (dino(_DS, 'living_1'), 1.0, ''),
    ('deinosuchus', 'ambient2'): (dino(_DS, 'living_2'), 1.0, ''),
    ('deinosuchus', 'ambient3'): (dino(_DS, 'living_1'), 0.9, 'lowpass=f=2500'),
    ('deinosuchus', 'ambient4'): (dino(_DS, 'living_2'), 0.92, 'lowpass=f=3000'),
    ('deinosuchus', 'call1'): (dino(_DS, 'call'), 1.0, ''),
    ('deinosuchus', 'call2'): (dino(_DS, 'call'), 0.9, 'lowpass=f=4000'),
    ('deinosuchus', 'bellow1'): (dino(_DS, 'call'), 0.72, _DS_SUB + 'lowpass=f=1800'),
    ('deinosuchus', 'bellow2'): (dino(_DS, 'call'), 0.65, _DS_SUB + 'lowpass=f=1500'),
    ('deinosuchus', 'bellow3'): (dino(_DS, 'living_1'), 0.68, _DS_SUB + 'lowpass=f=1600'),
    ('deinosuchus', 'hiss1'): (dino(_DS, 'attack'), 1.0, 'atempo=0.8,highpass=f=1800'),
    ('deinosuchus', 'hiss2'): (dino(_DS, 'living_2'), 1.05, 'highpass=f=2400,volume=2.0'),
    ('deinosuchus', 'threat1'): (dino(_DS, 'living_2'), 0.85, 'tremolo=f=16:d=0.45'),
    ('deinosuchus', 'threat2'): (dino(_DS, 'injured'), 0.8, 'lowpass=f=2500'),
    ('deinosuchus', 'attack1'): (dino(_DS, 'attack'), 1.0, ''),
    ('deinosuchus', 'attack2'): (dino(_DS, 'attack'), 0.9, 'lowpass=f=6000'),
    ('deinosuchus', 'attack3'): (dino(_DS, 'call'), 1.1, 'atrim=0.3:0.95,asetpts=PTS-STARTPTS'),
    ('deinosuchus', 'death_roll1'): (dino(_DS, 'death_roll'), 1.0, ''),
    ('deinosuchus', 'death_roll2'): (dino(_DS, 'death_roll'), 0.92, 'lowpass=f=3500'),
    ('deinosuchus', 'hurt1'): (dino(_DS, 'injured'), 1.0, ''),
    ('deinosuchus', 'hurt2'): (dino(_DS, 'injured'), 0.9, 'lowpass=f=3500'),
    ('deinosuchus', 'death1'): (dino(_DS, 'death'), 1.0, ''),
    ('deinosuchus', 'death2'): (dino(_DS, 'death'), 0.88, 'lowpass=f=3000'),
    ('deinosuchus', 'hatchling1'): (dino(_DS, 'living_1'), 2.2, 'atrim=0:0.6,asetpts=PTS-STARTPTS,highpass=f=400'),
    ('deinosuchus', 'hatchling2'): (dino(_DS, 'living_2'), 2.1, 'atrim=0:0.55,asetpts=PTS-STARTPTS,highpass=f=400'),
    ('deinosuchus', 'hatchling3'): (dino(_DS, 'injured'), 2.0, 'atrim=0:0.5,asetpts=PTS-STARTPTS,highpass=f=400'),
    ('deinosuchus', 'headslap1'): (dino(_DS, 'attack'), 0.7, 'atrim=0:0.4,asetpts=PTS-STARTPTS,lowpass=f=1200'),
    ('deinosuchus', 'headslap2'): (dino(_DS, 'death_roll'), 0.75, 'atrim=0:0.45,asetpts=PTS-STARTPTS,lowpass=f=1400'),
})
EVENTS.update({
    'entity.deinosuchus.ambient': [f'deinosuchus/ambient{i}' for i in range(1, 5)],
    'entity.deinosuchus.call': ['deinosuchus/call1', 'deinosuchus/call2'],
    'entity.deinosuchus.bellow': ['deinosuchus/bellow1', 'deinosuchus/bellow2', 'deinosuchus/bellow3'],
    'entity.deinosuchus.hiss': ['deinosuchus/hiss1', 'deinosuchus/hiss2', ('deinosuchus/hiss1', 0.92)],
    'entity.deinosuchus.threat': ['deinosuchus/threat1', 'deinosuchus/threat2'],
    'entity.deinosuchus.attack': [f'deinosuchus/attack{i}' for i in range(1, 4)],
    'entity.deinosuchus.death_roll': ['deinosuchus/death_roll1', 'deinosuchus/death_roll2'],
    'entity.deinosuchus.hurt': ['deinosuchus/hurt1', 'deinosuchus/hurt2', ('deinosuchus/hurt1', 1.08)],
    'entity.deinosuchus.death': ['deinosuchus/death1', 'deinosuchus/death2'],
    'entity.deinosuchus.hatchling': [f'deinosuchus/hatchling{i}' for i in range(1, 4)],
    'entity.deinosuchus.headslap': ['deinosuchus/headslap1', 'deinosuchus/headslap2'],
    'entity.deinosuchus.step': [f'deinosuchus/step{i}' for i in range(1, 5)],
})
NEW_EVENTS.update({
    'entity.deinosuchus.ambient': 24, 'entity.deinosuchus.call': 64, 'entity.deinosuchus.bellow': 96,
    'entity.deinosuchus.hiss': 20, 'entity.deinosuchus.threat': 24, 'entity.deinosuchus.attack': 32,
    'entity.deinosuchus.death_roll': 40, 'entity.deinosuchus.hurt': 32, 'entity.deinosuchus.death': 48,
    'entity.deinosuchus.hatchling': 16, 'entity.deinosuchus.headslap': 48, 'entity.deinosuchus.step': 16,
})

# Postosuchus: the library's postosuchus folder has ONLY attack, call x2 and death x2 (none of them shared with another
# animal). Used whole: call (call 1 and 2: the territorial roar), attack, death. Everything else is DERIVED from these five
# recordings alone (no other animal's):
#  ambient - calls 1 and 2 played lower (0.8-0.82) through a low-pass: a low, rumbling growl; and the middle stretches of
#            death 1 and 2 (the drawn-out grumbling) a little lower
#  call    - (3) call 1 a little lower with a short echo: a booming answer across the plain
#  growl   - the dominance growl (fights, holding prey): call 2 and the start of death 2 played low (0.7), low-passed and
#            trembled
#  threat  - the hiss of the threat display: call 2 a little higher, high-passed (a breathy hiss) and fluttered; the attack
#            lower and high-passed (a snarl)
#  attack  - (2, 3) the attack's first snap played higher; the onset of call 1 higher and low-passed (the clamp of the jaws)
#  hurt    - the onsets of death 2 and death 1 and of call 2, played higher (1.12-1.22)
#  young   - a hatchling's chirps: calls 1 and 2 and the attack's snap played much higher (1.7-1.8)
#  breath  - the fading ends of death 1 and death 2 played low (0.66-0.7), low-passed and softened: breathing at rest,
#            in cover and panting in the drought
# Footsteps: the shared stomp recordings (tools/sound_library/footsteps/), as for every animal, at a mid pitch (~500 kg).
LIGHT_STEPS['postosuchus'] = 1.2          # ~500 kg on long, pillar-erect legs: heavier than the Achillobator's (1.3)
_PO = 'postosuchus'
VOICE.update({
    ('postosuchus', 'ambient1'): (dino(_PO, 'call_1'), 0.82, 'lowpass=f=2500'),
    ('postosuchus', 'ambient2'): (dino(_PO, 'call_2'), 0.8, 'lowpass=f=2500'),
    ('postosuchus', 'ambient3'): (dino(_PO, 'death_1'), 0.9, 'atrim=1.2:3.6,asetpts=PTS-STARTPTS,lowpass=f=3000'),
    ('postosuchus', 'ambient4'): (dino(_PO, 'death_2'), 0.86, 'atrim=1.0:3.0,asetpts=PTS-STARTPTS,lowpass=f=3000'),
    ('postosuchus', 'call1'): (dino(_PO, 'call_1'), 1.0, ''),
    ('postosuchus', 'call2'): (dino(_PO, 'call_2'), 1.0, ''),
    ('postosuchus', 'call3'): (dino(_PO, 'call_1'), 0.9, 'aecho=0.8:0.6:70:0.3'),
    ('postosuchus', 'growl1'): (dino(_PO, 'call_2'), 0.7, 'lowpass=f=1200,tremolo=f=14:d=0.4'),
    ('postosuchus', 'growl2'): (dino(_PO, 'death_2'), 0.72, 'atrim=0.3:1.8,asetpts=PTS-STARTPTS,lowpass=f=1400,tremolo=f=12:d=0.35'),
    ('postosuchus', 'threat1'): (dino(_PO, 'call_2'), 1.05, 'highpass=f=1200,tremolo=f=25:d=0.5'),
    ('postosuchus', 'threat2'): (dino(_PO, 'attack'), 0.92, 'highpass=f=600'),
    ('postosuchus', 'attack1'): (dino(_PO, 'attack'), 1.0, ''),
    ('postosuchus', 'attack2'): (dino(_PO, 'attack'), 1.12, 'atrim=0:0.6,asetpts=PTS-STARTPTS'),
    ('postosuchus', 'attack3'): (dino(_PO, 'call_1'), 1.2, 'atrim=0.1:0.55,asetpts=PTS-STARTPTS,lowpass=f=3000'),
    ('postosuchus', 'hurt1'): (dino(_PO, 'death_2'), 1.12, 'atrim=0:0.8,asetpts=PTS-STARTPTS'),
    ('postosuchus', 'hurt2'): (dino(_PO, 'death_1'), 1.15, 'atrim=0:0.9,asetpts=PTS-STARTPTS'),
    ('postosuchus', 'hurt3'): (dino(_PO, 'call_2'), 1.22, 'atrim=0:0.7,asetpts=PTS-STARTPTS'),
    ('postosuchus', 'death1'): (dino(_PO, 'death_1'), 1.0, ''),
    ('postosuchus', 'death2'): (dino(_PO, 'death_2'), 1.0, ''),
    ('postosuchus', 'young1'): (dino(_PO, 'call_1'), 1.75, 'highpass=f=300'),
    ('postosuchus', 'young2'): (dino(_PO, 'call_2'), 1.8, 'highpass=f=300'),
    ('postosuchus', 'young3'): (dino(_PO, 'attack'), 1.7, 'atrim=0:0.5,asetpts=PTS-STARTPTS,highpass=f=400'),
    ('postosuchus', 'breath1'): (dino(_PO, 'death_1'), 0.7, 'atrim=3.6:6.0,asetpts=PTS-STARTPTS,lowpass=f=650,volume=0.6'),
    ('postosuchus', 'breath2'): (dino(_PO, 'death_2'), 0.66, 'atrim=2.2:3.9,asetpts=PTS-STARTPTS,lowpass=f=650,volume=0.6'),
})
EVENTS.update({
    'entity.postosuchus.ambient': [f'postosuchus/ambient{i}' for i in range(1, 5)],
    'entity.postosuchus.call': ['postosuchus/call1', 'postosuchus/call2', 'postosuchus/call3'],
    'entity.postosuchus.growl': ['postosuchus/growl1', 'postosuchus/growl2', ('postosuchus/growl1', 1.08)],
    'entity.postosuchus.threat': ['postosuchus/threat1', 'postosuchus/threat2'],
    'entity.postosuchus.attack': [f'postosuchus/attack{i}' for i in range(1, 4)],
    'entity.postosuchus.hurt': [f'postosuchus/hurt{i}' for i in range(1, 4)],
    'entity.postosuchus.death': ['postosuchus/death1', 'postosuchus/death2'],
    'entity.postosuchus.young': [f'postosuchus/young{i}' for i in range(1, 4)],
    'entity.postosuchus.breath': ['postosuchus/breath1', 'postosuchus/breath2'],
    'entity.postosuchus.step': [f'postosuchus/step{i}' for i in range(1, 9)],
    'entity.postosuchus.step_run': [f'postosuchus/run{i}' for i in range(1, 9)],
})
NEW_EVENTS.update({
    'entity.postosuchus.ambient': 24, 'entity.postosuchus.call': 96, 'entity.postosuchus.growl': 24, 'entity.postosuchus.threat': 24,
    'entity.postosuchus.attack': 24, 'entity.postosuchus.hurt': 32, 'entity.postosuchus.death': 48, 'entity.postosuchus.young': 16,
    'entity.postosuchus.breath': 12, 'entity.postosuchus.step': 16, 'entity.postosuchus.step_run': 20,
})

# Beelzebufo: the library's beelzebufo folder has croak x4, hurt, hurt_threat x2, long_distance_croak x4 and threat x3 (none
# of them shared with another animal; the threats are long, continuous 7-12 s screams). Used whole: the croaks (ambient),
# the long-distance croaks (the chorus call), hurt, hurt_threat; the threats cut into 3 s screams. Derived from its own
# recordings only:
#  call5      - a long-distance croak played lower (0.9) through a low-pass: a bigger male's deeper answer
#  water_call - a croak and a long-distance croak, low-passed with a short slap-back echo: calling from the water
#  death      - the hurt-threat screams played low (0.78 / 0.72), low-passed, the last with a slow tremolo (the dying gurgle)
#  snap       - the gulp bite / the leap: the sharp onsets (~0.1-0.15 s) of a croak, the hurt and a hurt-threat played
#               low and low-passed (a deep, wet chomp)
#  tongue     - the tongue's smack: the first ~0.08 s of two croaks played high (1.8-2.0) through a high-pass
#  gulp       - swallowing: the start of two croaks played very low (0.55-0.6) under a 600-700 Hz low-pass
#  froglet    - a froglet's chirps: two croaks and the hurt played high (1.9-2.2), high-passed
#  dig        - digging into the mud: a low, breathy stretch of the second and third threats played low (0.55-0.6),
#               low-passed with a squelching tremolo
LIGHT_STEPS['beelzebufo'] = 1.9         # ~4.5 kg on soft, wet feet: a light patter (the shared footfall recordings)
_BZ = 'beelzebufo'
VOICE.update({
    ('beelzebufo', 'croak1'): (dino(_BZ, 'croak_1'), 1.0, ''),
    ('beelzebufo', 'croak2'): (dino(_BZ, 'croak_2'), 1.0, ''),
    ('beelzebufo', 'croak3'): (dino(_BZ, 'croak_3'), 1.0, ''),
    ('beelzebufo', 'croak4'): (dino(_BZ, 'croak_4'), 1.0, ''),
    ('beelzebufo', 'call1'): (dino(_BZ, 'long_distance_croak_1'), 1.0, ''),
    ('beelzebufo', 'call2'): (dino(_BZ, 'long_distance_croak_2'), 1.0, ''),
    ('beelzebufo', 'call3'): (dino(_BZ, 'long_distance_croak_3'), 1.0, ''),
    ('beelzebufo', 'call4'): (dino(_BZ, 'long_distance_croak_4'), 1.0, ''),
    ('beelzebufo', 'call5'): (dino(_BZ, 'long_distance_croak_2'), 0.9, 'lowpass=f=3000'),
    ('beelzebufo', 'water_call1'): (dino(_BZ, 'croak_2'), 0.96, 'lowpass=f=2200,aecho=0.8:0.6:45|80:0.35|0.22'),
    ('beelzebufo', 'water_call2'): (dino(_BZ, 'long_distance_croak_3'), 0.92, 'lowpass=f=2000,aecho=0.8:0.6:50|90:0.35|0.2'),
    ('beelzebufo', 'threat1'): (dino(_BZ, 'threat_1'), 1.0, 'atrim=0:3.0,asetpts=PTS-STARTPTS'),
    ('beelzebufo', 'threat2'): (dino(_BZ, 'threat_1'), 1.0, 'atrim=3.4:6.6,asetpts=PTS-STARTPTS'),
    ('beelzebufo', 'threat3'): (dino(_BZ, 'threat_2'), 1.0, 'atrim=0:3.2,asetpts=PTS-STARTPTS'),
    ('beelzebufo', 'threat4'): (dino(_BZ, 'threat_3'), 1.0, 'atrim=0:3.5,asetpts=PTS-STARTPTS'),
    ('beelzebufo', 'threat5'): (dino(_BZ, 'threat_3'), 1.0, 'atrim=5.0:8.5,asetpts=PTS-STARTPTS'),
    ('beelzebufo', 'hurt1'): (dino(_BZ, 'hurt'), 1.0, ''),
    ('beelzebufo', 'hurt2'): (dino(_BZ, 'hurt'), 1.1, ''),
    ('beelzebufo', 'hurt_threat1'): (dino(_BZ, 'hurt_threat_1'), 1.0, ''),
    ('beelzebufo', 'hurt_threat2'): (dino(_BZ, 'hurt_threat_2'), 1.0, ''),
    ('beelzebufo', 'death1'): (dino(_BZ, 'hurt_threat_1'), 0.78, 'lowpass=f=2500'),
    ('beelzebufo', 'death2'): (dino(_BZ, 'hurt_threat_2'), 0.72, 'lowpass=f=2000,tremolo=f=5:d=0.45'),
    ('beelzebufo', 'snap1'): (dino(_BZ, 'croak_1'), 0.7, 'atrim=0:0.15,asetpts=PTS-STARTPTS,lowpass=f=1300'),
    ('beelzebufo', 'snap2'): (dino(_BZ, 'hurt'), 0.8, 'atrim=0:0.12,asetpts=PTS-STARTPTS,lowpass=f=1600'),
    ('beelzebufo', 'snap3'): (dino(_BZ, 'hurt_threat_2'), 0.75, 'atrim=0:0.16,asetpts=PTS-STARTPTS,lowpass=f=1400'),
    ('beelzebufo', 'tongue1'): (dino(_BZ, 'croak_3'), 1.8, 'atrim=0:0.08,asetpts=PTS-STARTPTS,highpass=f=1500'),
    ('beelzebufo', 'tongue2'): (dino(_BZ, 'croak_2'), 2.0, 'atrim=0.04:0.12,asetpts=PTS-STARTPTS,highpass=f=2000'),
    ('beelzebufo', 'gulp1'): (dino(_BZ, 'croak_4'), 0.55, 'atrim=0:0.25,asetpts=PTS-STARTPTS,lowpass=f=600'),
    ('beelzebufo', 'gulp2'): (dino(_BZ, 'croak_1'), 0.6, 'atrim=0.1:0.35,asetpts=PTS-STARTPTS,lowpass=f=700'),
    ('beelzebufo', 'froglet1'): (dino(_BZ, 'croak_1'), 2.0, 'highpass=f=400'),
    ('beelzebufo', 'froglet2'): (dino(_BZ, 'croak_3'), 2.2, 'highpass=f=400'),
    ('beelzebufo', 'froglet3'): (dino(_BZ, 'hurt'), 1.9, 'highpass=f=400'),
    ('beelzebufo', 'dig1'): (dino(_BZ, 'threat_2'), 0.55, 'atrim=1.0:1.9,asetpts=PTS-STARTPTS,lowpass=f=700,tremolo=f=9:d=0.6'),
    ('beelzebufo', 'dig2'): (dino(_BZ, 'threat_3'), 0.6, 'atrim=2.0:2.8,asetpts=PTS-STARTPTS,lowpass=f=800,tremolo=f=11:d=0.6'),
})
EVENTS.update({
    'entity.beelzebufo.croak': [f'beelzebufo/croak{i}' for i in range(1, 5)],
    'entity.beelzebufo.call': [f'beelzebufo/call{i}' for i in range(1, 6)],
    'entity.beelzebufo.water_call': ['beelzebufo/water_call1', 'beelzebufo/water_call2'],
    'entity.beelzebufo.threat': [f'beelzebufo/threat{i}' for i in range(1, 6)],
    'entity.beelzebufo.hurt': ['beelzebufo/hurt1', 'beelzebufo/hurt2'],
    'entity.beelzebufo.hurt_threat': ['beelzebufo/hurt_threat1', 'beelzebufo/hurt_threat2'],
    'entity.beelzebufo.death': ['beelzebufo/death1', 'beelzebufo/death2'],
    'entity.beelzebufo.snap': [f'beelzebufo/snap{i}' for i in range(1, 4)],
    'entity.beelzebufo.tongue': ['beelzebufo/tongue1', 'beelzebufo/tongue2'],
    'entity.beelzebufo.gulp': ['beelzebufo/gulp1', 'beelzebufo/gulp2'],
    'entity.beelzebufo.froglet': [f'beelzebufo/froglet{i}' for i in range(1, 4)],
    'entity.beelzebufo.dig': ['beelzebufo/dig1', 'beelzebufo/dig2'],
    'entity.beelzebufo.step': [f'beelzebufo/step{i}' for i in range(1, 9)],
    'entity.beelzebufo.step_run': [f'beelzebufo/run{i}' for i in range(1, 9)],
})
NEW_EVENTS.update({
    'entity.beelzebufo.croak': 24, 'entity.beelzebufo.call': 64, 'entity.beelzebufo.water_call': 40, 'entity.beelzebufo.threat': 24,
    'entity.beelzebufo.hurt': 16, 'entity.beelzebufo.hurt_threat': 20, 'entity.beelzebufo.death': 24, 'entity.beelzebufo.snap': 16,
    'entity.beelzebufo.tongue': 12, 'entity.beelzebufo.gulp': 12, 'entity.beelzebufo.froglet': 12, 'entity.beelzebufo.dig': 10,
    'entity.beelzebufo.step': 8, 'entity.beelzebufo.step_run': 10,
})

ONLY = set()   # species folders to build (command line); empty = all

# ---- the animals added from tools/new_species: one file per animal in species/ (exec'd here, in this module)
import glob as _glob
for _f in sorted(_glob.glob(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'species', '*.py'))):
    exec(compile(open(_f).read(), _f, 'exec'), globals())



def wanted(species):
    return not ONLY or species in ONLY


def steps(only=None):
    heavy = [sp for sp in HEAVY_STEPS if wanted(sp) and (not only or sp == only)]
    if heavy:
        import footsteps                     # the heavy footfalls (8 + the far layer): tools/sound_tools/footsteps.py
        footsteps.sounds_json(*footsteps.build(set(heavy)))
    for sp, p in LIGHT_STEPS.items():
        if not wanted(sp):
            continue
        if only and sp != only:
            continue
        n = 1
        for detune in (1.0, 1.07):
            for src in STOMPS:
                x = trim(decode(src, p * detune, 'highpass=f=110'), pre=0.0)
                encode(level(fade(shape(x, 0.42, 0.24), fin=0.002, fout=0.02)), os.path.join(SOUNDS, sp, f'step{n}.ogg'))
                x = trim(decode(src, p * detune * 1.15, 'highpass=f=150'), pre=0.0)
                encode(level(fade(shape(x, 0.24, 0.15), fin=0.002, fout=0.02)), os.path.join(SOUNDS, sp, f'run{n}.ogg'))
                n += 1


def voices(only=None):
    for (sp, name), (src, p, flt) in VOICE.items():
        if not wanted(sp):
            continue
        if only and sp != only:
            continue
        voice(src, os.path.join(SOUNDS, sp, name + '.ogg'), p, flt)


def calls(x, gap=0.2, floor_db=-36.0):
    """The separate calls in a recording: stretches above the floor, split wherever it stays quiet for `gap` s."""
    a = np.abs(x)
    th = a.max() * 10 ** (floor_db / 20)
    win = int(0.02 * SR)
    loud = np.array([a[i:i + win].max() > th for i in range(0, len(a), win)])
    out, start, quiet = [], None, 0
    for k, on in enumerate(loud):
        if on:
            if start is None:
                start = k
            quiet = 0
        elif start is not None:
            quiet += 1
            if quiet * win >= gap * SR:
                out.append(x[start * win:(k - quiet + 1) * win + int(0.05 * SR)])
                start, quiet = None, 0
    if start is not None:
        out.append(x[start * win:])
    return out


def split_voices():
    for (sp, prefix), (src, p, skip, keep) in SPLIT.items():
        if not wanted(sp):
            continue
        parts = calls(decode(src, p))[skip:skip + keep]
        for i, x in enumerate(parts, 1):
            encode(level(fade(trim(x), fin=0.01, fout=0.08)), os.path.join(SOUNDS, sp, f'{prefix}{i}.ogg'))


def fixes():
    """Fade-in for clipped starts, then bring every dinosaur sound that peaks over full scale down to -1.5 dBFS."""
    for rel in FADE_IN:
        if not wanted(rel.split('/')[0]):
            continue
        path = os.path.join(SOUNDS, rel + '.ogg')
        x = decode(path)
        encode(level(fade(x, fin=0.02, fout=0.0)), path)
    for sp in sorted(os.listdir(SOUNDS)):
        if sp == 'lab' or not wanted(sp):
            continue
        for f in sorted(os.listdir(os.path.join(SOUNDS, sp))):
            path = os.path.join(SOUNDS, sp, f)
            x = decode(path)
            if np.abs(x).max() > 1.0:
                encode(level(x, -1.5), path)
                print('levelled', sp + '/' + f)


def delete():
    for rel in DELETE:
        if not wanted(rel.split('/')[0]):
            continue
        path = os.path.join(SOUNDS, rel + '.ogg')
        if os.path.exists(path):
            os.remove(path)


def sounds_json(only=None):
    path = os.path.join(ASSETS, 'sounds.json')
    with open(path) as fh:
        data = json.load(fh)
    for event, dist in NEW_EVENTS.items():
        if event not in data:
            sp, kind = event.split('.')[1:3]
            data[event] = {'subtitle': f'subtitles.prehistoricreborn.{sp}.{kind}',
                           'sounds': [{'name': NS + 'x', 'volume': 1.0, 'attenuation_distance': dist}]}
    for event, files in EVENTS.items():
        if only and f'.{only}.' not in event:
            continue
        entry = data[event]          # (the event itself, its subtitle and range: tools/lab_art/data.py)
        old = entry['sounds']
        template = {k: v for k, v in old[0].items() if k != 'name'} if old and isinstance(old[0], dict) else {}
        entry['sounds'] = []
        for f in files:
            name, pitch = f if isinstance(f, tuple) else (f, None)
            e = dict({'name': NS + name}, **template)
            if pitch is not None:
                e['pitch'] = pitch
            entry['sounds'].append(e)
    # every file still referenced must exist
    for event, entry in data.items():
        for s in entry['sounds']:
            name = (s if isinstance(s, str) else s['name']).split(':', 1)[1]
            assert os.path.exists(os.path.join(SOUNDS, name + '.ogg')), (event, name)
    with open(path, 'w') as fh:
        json.dump(data, fh, indent=2)
        fh.write('\n')


def main():
    global ONLY
    import sys
    ONLY = set(sys.argv[1:])
    steps()
    voices()
    split_voices()
    delete()
    fixes()
    sounds_json()
    print('dinosaur sounds rebuilt from', LIB)


def only(species):
    """Just one animal (a newly added one): its footsteps and voices, and its sound events."""
    steps(species)
    voices(species)
    sounds_json(species)
    print(species, 'sounds made from', LIB)


if __name__ == '__main__':
    main()          # library_sounds.py [species ...]: only those animals' files (all of them with no argument)
