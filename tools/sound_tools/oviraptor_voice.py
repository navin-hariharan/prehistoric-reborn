"""Oviraptor sounds. The voice comes from "JWD and Primal Carnage Oviraptor Sounds" by leekebumr34, a Left 4 Dead 2
Steam Workshop sound mod (https://steamcommunity.com/sharedfiles/filedetails/?id=3795371524; no reuse licence given - see LICENSE.md), as supplied by the mod author (wav clips
in the folders idle/, alert/, attack/, warn/, pain/, die/): each clip has its leading and trailing silence trimmed, long
idle clips are cut to 4 s, everything is faded and levelled and saved as ogg. The pack has nothing for being tamed,
so that is synthesised here: a happy rising trill. (Its footsteps are the vanilla step sound of the block it walks on.)
usage (from the repository root): python3 tools/sound_tools/oviraptor_voice.py "<folder of the oviraptor sounds pack>"
"""
import os, subprocess, sys, wave
import numpy as np
from scipy.signal import butter, sosfilt

SR = 44100
ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'sounds', 'oviraptor') + os.sep


def lp(x, f, order=2):
    return sosfilt(butter(order, f, 'lowpass', fs=SR, output='sos'), x)


def env(n, attack, release):
    e = np.ones(n)
    a = max(1, int(attack * SR)); r = max(1, int(release * SR))
    e[:a] = np.linspace(0, 1, a)
    e[-r:] *= np.linspace(1, 0, r) ** 1.6
    return e


def tone(dur, f0, f1, harm=(1.0, 0.35, 0.15), vib=0.0, vib_rate=30.0, curve=1.0, rough=0.0, seed=0):
    """A voiced note gliding f0 -> f1 with a few harmonics, optional vibrato and a little roughness."""
    r = np.random.default_rng(seed)
    n = int(dur * SR); t = np.arange(n) / SR
    glide = f0 + (f1 - f0) * (t / dur) ** curve
    f = glide * (1 + vib * np.sin(2 * np.pi * vib_rate * t))
    if rough:
        f *= 1 + rough * lp(r.standard_normal(n), 120) * 4
    ph = 2 * np.pi * np.cumsum(f) / SR
    out = sum(a * np.sin((k + 1) * ph) for k, a in enumerate(harm))
    return out


def silence(dur):
    return np.zeros(int(dur * SR))


def cat(*parts):
    return np.concatenate(parts)


def save(a, name, peak=-1.0):
    a = a.copy()
    a *= 10 ** (peak / 20) / max(1e-6, np.abs(a).max())
    with wave.open('/tmp/_ovi.wav', 'w') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR); w.writeframes((a * 32767).astype(np.int16).tobytes())
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', '/tmp/_ovi.wav', '-c:a', 'libvorbis', '-q:a', '6', OUT + name + '.ogg'],
                   check=True)
    print(name, f'{len(a) / SR:.2f}s')


def note(dur, f0, f1, a=0.01, r=0.05, **kw):
    x = tone(dur, f0, f1, **kw)
    return x * env(len(x), a, r)



# ---------------------------------------------------------------- the voice: the author's sound pack
PACK = sys.argv[1].rstrip('/\\') + os.sep


def load(rel):
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', PACK + rel, '-ac', '1', '-ar', str(SR), '/tmp/_ovi_in.wav'], check=True)
    w = wave.open('/tmp/_ovi_in.wav'); a = np.frombuffer(w.readframes(w.getnframes()), np.int16).astype(float) / 32768; w.close()
    idx = np.where(np.abs(a) > 0.01)[0]
    return a[max(0, idx[0] - 200):idx[-1] + 400] if len(idx) else a


def clip(rel, max_len=None, fade_out=0.12, peak=-1.0):
    a = load(rel)
    if max_len and len(a) > max_len * SR:
        a = a[:int(max_len * SR)]
        fade_out = max(fade_out, 0.6)
    a = a * env(len(a), 0.006, min(fade_out, len(a) / SR / 3))
    return a, peak


def put(name, rel, **kw):
    a, peak = clip(rel, **kw)
    save(a, name, peak)


LURK = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 14, 15, 16, 17, 18, 19, 20]     # (there is no lurk_13 in the pack)
for i, n in enumerate(LURK, 1):                                                # ambient: the idle murmurs
    put(f'ambient{i}', f'idle/spitter_lurk_{n:02d}.wav', max_len=4.0, fade_out=0.3, peak=-3.0)
for i in range(1, 7):                                                          # call: rallying the flock
    put(f'call{i}', f'idle/spitter_spotprey_{i:02d}.wav')
for i in (1, 2):                                                               # alarm: a predator is about
    put(f'alarm{i}', f'alert/spitter_alert_{i:02d}.wav', fade_out=0.25)
for i in (1, 2):                                                               # screech: squaring up to a fight
    put(f'screech{i}', f'warn/spitter_spit_{i:02d}.wav', fade_out=0.2)
for i in (1, 2, 3):                                                            # hiss: the threat display
    put(f'hiss{i}', f'warn/spitter_warn_{i:02d}.wav', fade_out=0.2)
for i in (1, 2):                                                               # peck: the attack
    put(f'peck{i}', f'attack/spitter_attack_{i:02d}.wav', fade_out=0.08)
for i, f in enumerate(['pain/spitter_pain_01.wav', 'pain/spitter_pain_02.wav', 'pain/spitter_pain_03.wav',
                       'pain/spitter_painshort_01.wav', 'pain/spitter_painshort_02.wav', 'pain/spitter_painshort_03.wav'], 1):
    put(f'hurt{i}', f, fade_out=0.08)                                          # hurt
for i in (1, 2):                                                               # death
    put(f'death{i}', f'die/spitter_death_{i:02d}.wav', fade_out=0.4)

# ---------------------------------------------------------------- tamed: a happy rising trill
parts = []
for k in range(8):
    f = 1400 + 110 * k
    parts += [note(0.06, f, f * 1.18, 0.004, 0.025, vib=0.02, vib_rate=50, seed=110 + k), silence(0.02)]
parts.append(note(0.3, 2300, 2600, 0.01, 0.18, harm=(1, 0.35, 0.1), vib=0.02, vib_rate=22, seed=120))
save(cat(*parts), 'tamed1', -1)
