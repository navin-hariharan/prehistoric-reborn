"""Mutadon sounds: its voice is a blend of the Indoraptor and Dilophosaurus recordings (each call is one of each, layered
and matched in pitch and loudness), plus synthesised wingbeats and the rush of air of a dive.
usage: python3 mutadon_voice.py <sounds folder (with indoraptor/ and dilophosaurus/)> <output folder>"""
import subprocess, sys, wave
import numpy as np
from scipy.signal import butter, sosfilt

SR = 44100
SRC, OUT = sys.argv[1].rstrip('/') + '/', sys.argv[2].rstrip('/') + '/'


def load(name, pf=1.0):
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', SRC + name + '.ogg', '-af',
                    f'asetrate={int(SR * pf)},aresample={SR}', '-ac', '1', '/tmp/_mv.wav'], check=True)
    w = wave.open('/tmp/_mv.wav'); a = np.frombuffer(w.readframes(w.getnframes()), np.int16).astype(float) / 32768; w.close()
    idx = np.where(np.abs(a) > 0.01)[0]
    a = a[max(0, idx[0] - 100):idx[-1] + 100] if len(idx) else a
    return a / max(1e-6, np.sqrt(np.mean(a ** 2)))                    # matched loudness (RMS)


def blend(a_name, b_name, b_gain=0.7, a_pf=1.0, b_pf=1.0, offset=0.0):
    """One of each, layered: the first sets the length, the second sits under it (a little later if offset > 0)."""
    a, b = load(a_name, a_pf), load(b_name, b_pf)
    o = int(offset * SR)
    n = max(len(a), min(len(b) + o, int(len(a) * 1.25)))
    out = np.zeros(n)
    out[:len(a)] += a
    seg = b[:max(0, n - o)]
    out[o:o + len(seg)] += b_gain * seg
    return out


def save(a, name, fo=0.15, peak=-1.0):
    a = a.copy()
    fi = int(0.006 * SR); a[:fi] *= np.linspace(0, 1, fi)
    n = min(len(a) - 1, int(fo * SR)); a[-n:] *= np.linspace(1, 0, n) ** 1.5
    a *= 10 ** (peak / 20) / max(1e-6, np.abs(a).max())
    with wave.open('/tmp/_mvo.wav', 'w') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR); w.writeframes((a * 32767).astype(np.int16).tobytes())
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', '/tmp/_mvo.wav', '-c:a', 'libvorbis', '-q:a', '6', f'{OUT}{name}.ogg'], check=True)
    print(name, f'{len(a) / SR:.2f}s')


I, D = 'indoraptor/', 'dilophosaurus/'


def flap(seed, strength=1.0):
    """One wingbeat: the downstroke's soft thump of air and the rustle of the feathers."""
    r = np.random.default_rng(seed)
    n = int(0.36 * SR); t = np.arange(n) / SR
    noise = r.standard_normal(n)
    thump = sosfilt(butter(2, [60, 380], 'bandpass', fs=SR, output='sos'), noise) * np.exp(-((t - 0.07) / 0.05) ** 2) * 3.0
    rustle = sosfilt(butter(2, [1800, 7000], 'bandpass', fs=SR, output='sos'), noise) * np.exp(-((t - 0.1) / 0.07) ** 2)
    rustle *= 0.6 + 0.4 * np.sin(2 * np.pi * 37 * t + r.uniform(0, 6)) ** 2
    return (thump + 0.5 * rustle) * strength


def whoosh(seed, length=1.4):
    """The dive: rushing air rising to a peak and falling away."""
    r = np.random.default_rng(seed)
    n = int(length * SR); t = np.arange(n) / SR
    out = np.zeros(n)
    noise = r.standard_normal(n)
    for k in range(6):                                                # a sweeping band of air
        seg = slice(k * n // 6, (k + 1) * n // 6)
        lo = 300 + 900 * np.sin(np.pi * (k + 0.5) / 6)
        out[seg] = sosfilt(butter(2, [lo, lo * 4], 'bandpass', fs=SR, output='sos'), noise[seg])
    env = np.sin(np.pi * np.clip(t / length, 0, 1)) ** 1.5
    return out * env



save(blend(I + 'roar1', D + 'roar1', 0.7), 'screech1', 0.35)
save(blend(I + 'roar2', D + 'roar2', 0.6), 'screech2', 0.35)
save(blend(I + 'roar3', D + 'roar1', 0.5, 1.05, 1.12, 0.1), 'screech3', 0.3)
save(blend(D + 'call1', I + 'chirp1', 0.6), 'call1', 0.15)            # the pack's rallying cry
save(blend(D + 'call2', I + 'chirp2', 0.6, 1.0, 1.05), 'call2', 0.15)
save(blend(D + 'hiss1', I + 'snarl1', 0.6), 'hiss1', 0.2)
save(blend(D + 'hiss2', I + 'snarl2', 0.6), 'hiss2', 0.2)
for i in (1, 2, 3):
    save(blend(I + f'attack{i}', D + f'attack{i}', 0.7), f'attack{i}', 0.1)
    save(blend(I + f'hurt{i}', D + f'hurt{i}', 0.7), f'hurt{i}', 0.1)
    save(blend(D + f'ambient{i}', I + f'growl{i}', 0.45), f'ambient{i}', 0.2, -3.0)
save(blend(I + 'death1', D + 'death1', 0.7), 'death1', 0.8)
for i in (1, 2, 3, 4):
    save(flap(i, 1.0), f'flap{i}', 0.08, -2.0)
for i in (1, 2):
    save(whoosh(10 + i), f'dive{i}', 0.3, -3.0)
