"""Note: the footsteps and the spit written here are replaced by library_sounds.py; run that afterwards.

Dilophosaurus sounds, cut from the user-supplied "dilophosaurus-sounds" pack (five unique clips; the two attack
files are the same recording) plus a synthesised wet spit and the Indoraptor's snow footsteps pitched up.
usage: python3 dilophosaurus_voice.py <folder with the pack's mp3s> <indoraptor sounds folder> <output folder>"""
import subprocess, sys, wave
import numpy as np

SR = 44100
SRC, INDO, OUT = sys.argv[1].rstrip('/') + '/', sys.argv[2].rstrip('/') + '/', sys.argv[3].rstrip('/') + '/'
CLIPS = {'attack': 'dilophosaur-attack.mp3', 'call': 'dilophosaur-call.mp3', 'p1': 'dilophosaur-playful-1_1fBZfBb.mp3',
         'p2': 'dilophosaur-playful-2_4XthdMw.mp3', 'p3': 'dilophosaurus-playful.mp3'}


def load(path, st=0.0, en=None, pf=1.0, flt=''):
    dur = ['-t', f'{en - st:.3f}'] if en else []
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-ss', str(st), *dur, '-i', path, '-af',
                    f'{flt}asetrate={int(SR * pf)},aresample={SR}', '-ac', '1', '/tmp/_dv.wav'], check=True)
    w = wave.open('/tmp/_dv.wav'); a = np.frombuffer(w.readframes(w.getnframes()), np.int16).astype(float) / 32768; w.close()
    idx = np.where(np.abs(a) > 0.01)[0]
    return a[max(0, idx[0] - 200):idx[-1] + 200] if len(idx) else a


def clip(k, *args, **kw):
    return load(SRC + CLIPS[k], *args, **kw)


def save(a, name, fo=0.15, peak=-1.0):
    a = a.copy()
    fi = int(0.008 * SR); a[:fi] *= np.linspace(0, 1, fi)
    n = min(len(a) - 1, int(fo * SR)); a[-n:] *= np.linspace(1, 0, n) ** 1.5
    a *= 10 ** (peak / 20) / max(1e-6, np.abs(a).max())
    with wave.open('/tmp/_dvo.wav', 'w') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR); w.writeframes((a * 32767).astype(np.int16).tobytes())
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', '/tmp/_dvo.wav', '-c:a', 'libvorbis', '-q:a', '6', f'{OUT}{name}.ogg'], check=True)
    print(name, f'{len(a) / SR:.2f}s')


def spit(seed, length=0.42):
    """A wet spit: a sharp burst of breath, a gurgle of fluid in it and a few droplets."""
    r = np.random.default_rng(seed)
    n = int(length * SR); t = np.arange(n) / SR
    noise = r.standard_normal(n)
    from scipy.signal import butter, sosfilt
    burst = sosfilt(butter(2, [900, 6500], 'bandpass', fs=SR, output='sos'), noise) * np.exp(-t / 0.07) * (1 - np.exp(-t / 0.004))
    gurgle = np.zeros(n)
    for k in range(9):
        t0 = r.uniform(0.0, 0.16); f0 = r.uniform(380, 900); dur = r.uniform(0.012, 0.03)
        m = (t >= t0) & (t < t0 + dur)
        tt = t[m] - t0
        gurgle[m] += np.sin(2 * np.pi * (f0 + 9000 * tt) * tt) * np.sin(np.pi * tt / dur) * r.uniform(0.3, 0.7)
    drops = np.zeros(n)
    for k in range(5):
        t0 = r.uniform(0.18, length - 0.05); m = (t >= t0) & (t < t0 + 0.02); tt = t[m] - t0
        drops[m] += np.sin(2 * np.pi * r.uniform(900, 1600) * tt * (1 + 6 * tt)) * np.exp(-tt / 0.006) * 0.35
    return burst * 1.2 + gurgle * 0.6 + drops


save(clip('attack', 0.0, 2.3), 'roar1', 0.35)
save(clip('attack', 2.6, 5.35), 'roar2', 0.4)
save(clip('attack', 0.35, 1.7, 1.06), 'hiss1', 0.3)                   # the frill display
save(clip('attack', 3.0, 4.3, 0.97), 'hiss2', 0.3)
save(clip('p3', 0.15, 0.75), 'attack1', 0.12)
save(clip('attack', 1.9, 2.45, 1.08), 'attack2', 0.12)
save(clip('p2', 0.05, 0.6, 1.05), 'attack3', 0.12)
save(clip('call'), 'call1', 0.1)                                      # calling the others to the hunt
save(clip('call', 0, None, 1.08), 'call2', 0.1)
save(clip('p1'), 'ambient1', 0.25, -3.0)
save(clip('p2'), 'ambient2', 0.25, -3.0)
save(clip('p3', 0.9, None, 0.96), 'ambient3', 0.25, -3.0)
save(clip('p3', 0.15, 0.6, 1.25), 'hurt1', 0.1)
save(clip('p1', 0.0, 0.5, 1.2), 'hurt2', 0.1)
save(clip('call', 0.0, 0.45, 1.15), 'hurt3', 0.1)
save(clip('attack', 3.4, 5.35, 0.82), 'death1', 0.9)
for i in (1, 2, 3):
    save(spit(i), f'spit{i}', 0.12, -2.0)
for i in range(1, 9):                                                  # light, quick steps
    save(load(INDO + f'step{i}.ogg', 0, None, 1.12), f'step{i}', 0.1, -2.0)
    save(load(INDO + f'run{i}.ogg', 0, None, 1.12), f'run{i}', 0.06, -2.0)
