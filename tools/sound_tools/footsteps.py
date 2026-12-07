"""Footsteps, rebuilt (1.6): more variety, a deep impact for the giants and a far layer that carries.

For every animal with the shared heavy footfalls (library_sounds.HEAVY_STEPS) this makes, from the library's four stomp
recordings (tools/sound_library/footsteps):
  step1..8     the footfall up close - the four stomps at two pitches, the second set a little softer and darker, so
               consecutive steps never sound the same. The GIANTS (an adult hitbox w x w x h of 26 or more: the T. rex
               and the big theropods, the sauropods, the Paraceratherium...) get a deep sub-bass impact under it - the
               "Jurassic Park" thud you feel as much as hear.
  step_far1..4 the same footfall far off: only the low end left (high frequencies die out over distance), a longer,
               rolling tail (the echo off the land) - played with a long range so a giant is heard from 100+ blocks and
               a big animal from ~60. The client blends it in with distance (client/FootstepFX).
Light animals (LIGHT_STEPS) keep their 8 walking + 8 running steps (made by library_sounds.steps).

The sounds.json ranges (attenuation_distance, in blocks at volume 1):
  step: small 16, heavy 28, giant 48 - step_far: heavy 72, giant 160.

python3 tools/sound_tools/footsteps.py [species ...]   (all heavy-footed animals with no argument)
"""
import json
import os
import re
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import library_sounds as L  # noqa: E402

SR = L.SR
ENTITIES = os.path.join(L.ROOT, 'versions', '1.21.1', 'common', 'src', 'main', 'java', 'com', 'prehistoricreborn',
                        'registry', 'ModEntities.java')
GIANT = 26.0
HEAVY = 7.0


def weights():
    """Adult hitbox w x w x h per entity id (ModEntities): how heavy the footfalls are."""
    s = open(ENTITIES).read()
    return {n: float(w) * float(w) * float(h)
            for n, w, h in re.findall(r'register\("(\w+)",[^;]*?\.sized\(([\d.]+)F, ([\d.]+)F\)', s, re.S)}


def tier(species, w):
    x = w.get(species, 0.0)
    return 'giant' if x >= GIANT else 'heavy' if x >= HEAVY else 'small'


def sub_thump(length, f0=58.0, f1=30.0, decay=0.45):
    """A falling sine (58 -> 30 Hz) with a fast attack and a long decay: the ground taking the weight."""
    t = np.arange(int(length * SR)) / SR
    f = f1 + (f0 - f1) * np.exp(-t / 0.12)
    phase = 2 * np.pi * np.cumsum(f) / SR
    env = (1 - np.exp(-t / 0.006)) * np.exp(-t / decay)
    return np.sin(phase) * env


def mix(a, b, gain):
    n = max(len(a), len(b))
    out = np.zeros(n)
    out[:len(a)] += a
    out[:len(b)] += b * gain
    return out


def near(src, p, soft, giant):
    flt = 'highpass=f=30' + (',lowpass=f=4200' if soft else '')
    x = L.trim(L.decode(src, p, flt), pre=0.0)
    length = 1.35 if giant else 0.95
    x = L.shape(x, length, 0.7) * np.exp(-np.arange(min(len(x), int(length * SR))) / (0.35 * SR))
    if giant:
        x = x / (np.abs(x).max() or 1.0)
        x = mix(x, sub_thump(1.3, decay=0.5 if soft else 0.42), 0.85)
    return L.level(L.fade(x, fin=0.002, fout=0.03))


def far(src, p, giant):
    cut = 260 if giant else 420
    x = L.trim(L.decode(src, p * 0.92, f'highpass=f=25,lowpass=f={cut},aecho=0.8:0.55:140|330|620:0.35|0.22|0.12'), pre=0.0)
    length = 2.2 if giant else 1.5
    x = L.shape(x, length, 1.0)
    x = x / (np.abs(x).max() or 1.0)
    if giant:
        x = mix(x, sub_thump(1.8, f0=48.0, f1=26.0, decay=0.65), 0.9)
    return L.level(L.fade(x, fin=0.004, fout=0.2), -3.0)


def build(only=()):
    w = weights()
    made = {}
    for sp, p in L.HEAVY_STEPS.items():
        if only and sp not in only:
            continue
        t = tier(sp, w)
        giant = t == 'giant'
        out = os.path.join(L.SOUNDS, sp)
        os.makedirs(out, exist_ok=True)
        n = 1
        for soft, detune in ((False, 1.0), (True, 0.94)):
            for src in L.STOMPS:
                L.encode(near(src, p * detune, soft, giant), os.path.join(out, f'step{n}.ogg'))
                n += 1
        if t != 'small':
            for i, src in enumerate(L.STOMPS, 1):
                L.encode(far(src, p, giant), os.path.join(out, f'step_far{i}.ogg'))
        made[sp] = t
    return made, w


def sounds_json(made, w):
    path = os.path.join(L.ASSETS, 'sounds.json')
    data = json.load(open(path))
    near_range = {'small': 16, 'heavy': 28, 'giant': 48}
    far_range = {'heavy': 72, 'giant': 160}
    for sp, t in made.items():
        ev = f'entity.{sp}.step'
        data[ev] = {'subtitle': data.get(ev, {}).get('subtitle', f'subtitles.prehistoricreborn.{sp}.step'),
                    'sounds': [{'name': f'{L.NS}{sp}/step{i}', 'attenuation_distance': near_range[t]} for i in range(1, 9)]}
        fe = f'entity.{sp}.step_far'
        if t in far_range:
            data[fe] = {'subtitle': 'subtitles.prehistoricreborn.footsteps_far',
                        'sounds': [{'name': f'{L.NS}{sp}/step_far{i}', 'attenuation_distance': far_range[t]}
                                   for i in range(1, 5)]}
        else:
            data.pop(fe, None)
    for event, entry in data.items():
        for s in entry['sounds']:
            name = (s if isinstance(s, str) else s['name']).split(':', 1)[1]
            assert os.path.exists(os.path.join(L.SOUNDS, name + '.ogg')), (event, name)
    with open(path, 'w') as fh:
        json.dump(data, fh, indent=2)
        fh.write('\n')
    return {t: sum(1 for v in made.values() if v == t) for t in ('small', 'heavy', 'giant')}


if __name__ == '__main__':
    made, w = build(set(sys.argv[1:]))
    print('footsteps:', sounds_json(made, w))
