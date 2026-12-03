"""Rebuild the dinosaur sounds that were missing, borrowed, cut or damaged, from the recordings in tools/sound_library/.

Usage:  python3 tools/sound_tools/library_sounds.py          (needs ffmpeg with libvorbis, and numpy)
        python3 tools/sound_tools/library_sounds.py baryonyx (only that animal's files; sounds.json as usual)
        python3 tools/sound_tools/library_sounds.py spinosaurus   (only that animal's files and sound events)
        python3 tools/sound_tools/library_sounds.py mosasaurus
        python3 tools/sound_tools/library_sounds.py dunkleosteus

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

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
LIB = os.path.join(ROOT, 'tools', 'sound_library')
ASSETS = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn')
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
        chain.append(f'asetrate={int(SR * pitch)},aresample={SR}')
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
    os.makedirs(os.path.dirname(out), exist_ok=True)
    pcm = np.clip(x, -1, 1).astype(np.float32).tobytes()
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 'f32le', '-ar', str(SR), '-ac', '1', '-i', '-',
                    '-c:a', 'libvorbis', '-q:a', '6', out], input=pcm, check=True)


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

for sp in HEAVY_STEPS:
    EVENTS[f'entity.{sp}.step'] = [f'{sp}/step{i}' for i in range(1, 5)]
for sp in LIGHT_STEPS:
    EVENTS[f'entity.{sp}.step'] = [f'{sp}/step{i}' for i in range(1, 9)]
    EVENTS[f'entity.{sp}.step_run'] = [f'{sp}/run{i}' for i in range(1, 9)]


# ---------------------------------------------------------------------------------------------------------- build

ONLY = set()   # species folders to build (command line); empty = all


def wanted(species):
    return not ONLY or species in ONLY


def steps(only=None):
    for sp, p in HEAVY_STEPS.items():
        if not wanted(sp):
            continue
        if only and sp != only:
            continue
        for i, src in enumerate(STOMPS, 1):
            x = trim(decode(src, p, 'highpass=f=30'), pre=0.0)
            x = shape(x, 0.95, 0.7) * np.exp(-np.arange(min(len(x), int(0.95 * SR))) / (0.35 * SR))
            encode(level(fade(x, fin=0.002, fout=0.02)), os.path.join(SOUNDS, sp, f'step{i}.ogg'))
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
