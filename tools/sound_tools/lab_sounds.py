"""Synthesises the genetics-lab sounds (original; no recordings used) and encodes them to Ogg Vorbis.

usage (from the repository root):  python tools/sound_tools/lab_sounds.py      (needs numpy and ffmpeg with libvorbis)
writes assets/prehistoricreborn/sounds/lab/<name>.ogg - mono, so Minecraft plays them positionally.

All are short and quiet by design: machines play them every few seconds while working (MachineKind.soundInterval),
never every tick.
"""
import os
import subprocess
import tempfile
import wave

import numpy as np

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUT = os.path.join(ROOT, 'src/main/resources/assets/prehistoricreborn/sounds/lab')
SR = 44100
rng = np.random.default_rng(7)


def t(sec):
    return np.arange(int(SR * sec)) / SR


def env(n, attack=0.005, release=0.2):
    e = np.ones(n)
    a, r = int(SR * attack), int(SR * release)
    if a:
        e[:a] = np.linspace(0, 1, a)
    if r:
        e[-r:] *= np.linspace(1, 0, r)
    return e


def decay(n, rate):
    return np.exp(-np.arange(n) / SR * rate)


def lowpass(x, cutoff):
    a = np.exp(-2 * np.pi * cutoff / SR)
    y = np.zeros_like(x)
    acc = 0.0
    for i, v in enumerate(x):
        acc = (1 - a) * v + a * acc
        y[i] = acc
    return y


def ping(freqs, length, rate, amps=None):
    tt = t(length)
    amps = amps or [1.0] * len(freqs)
    return sum(a * np.sin(2 * np.pi * f * tt) for f, a in zip(freqs, amps)) * decay(len(tt), rate)


def place(buf, clip, at):
    i = int(at * SR)
    end = min(len(buf), i + len(clip))
    buf[i:end] += clip[:end - i]


def vial_click():
    buf = np.zeros(int(SR * 0.35))
    place(buf, 0.5 * ping([3150, 4720, 6900], 0.25, 28, [1, 0.5, 0.25]), 0.0)                 # glass tink
    place(buf, 0.6 * rng.normal(0, 1, int(SR * 0.012)) * np.linspace(1, 0, int(SR * 0.012)), 0.06)   # latch click
    place(buf, 0.3 * ping([1900], 0.06, 80), 0.06)
    return buf


def centrifuge_hum():
    tt = t(2.2)
    f = 110 + 8 * np.sin(2 * np.pi * 0.7 * tt)
    phase = 2 * np.pi * np.cumsum(f) / SR
    hum = 0.35 * np.sin(phase) + 0.18 * np.sin(2 * phase) + 0.08 * np.sin(3 * phase)
    whir = lowpass(rng.normal(0, 1, len(tt)), 900) * (0.5 + 0.5 * np.sin(2 * np.pi * 9 * tt) ** 2)
    return (hum + 0.25 * whir) * env(len(tt), 0.25, 0.5)


def gears():
    buf = np.zeros(int(SR * 1.1))
    for k in range(9):
        at = 0.08 + k * 0.11 + rng.uniform(-0.01, 0.01)
        place(buf, 0.35 * ping([1400 + rng.uniform(-80, 80), 2650, 4100], 0.09, 60, [1, 0.5, 0.2]), at)
        place(buf, 0.25 * rng.normal(0, 1, int(SR * 0.006)), at)
    return lowpass(buf, 6000)


def piston():
    buf = np.zeros(int(SR * 0.9))
    tt = t(0.25)
    thunk = 0.8 * np.sin(2 * np.pi * (90 - 40 * tt / 0.25) * tt) * decay(len(tt), 18)
    place(buf, thunk, 0.0)
    place(buf, 0.3 * ping([620, 1320], 0.2, 30), 0.0)
    hiss = lowpass(rng.normal(0, 1, int(SR * 0.6)), 3500) * env(int(SR * 0.6), 0.05, 0.4)
    place(buf, 0.18 * hiss, 0.22)
    return buf


def fluid():
    buf = np.zeros(int(SR * 1.4))
    for _ in range(16):
        at = rng.uniform(0.0, 1.2)
        f0 = rng.uniform(380, 900)
        tt = t(0.07)
        bubble = np.sin(2 * np.pi * (f0 + 1600 * tt) * tt) * decay(len(tt), 45)
        place(buf, 0.22 * bubble, at)
    flow = lowpass(rng.normal(0, 1, len(buf)), 500) * env(len(buf), 0.2, 0.4)
    return buf + 0.2 * flow


def incubator_hum():
    tt = t(2.6)
    hum = 0.22 * np.sin(2 * np.pi * 60 * tt) + 0.1 * np.sin(2 * np.pi * 120 * tt)
    warm = lowpass(rng.normal(0, 1, len(tt)), 300) * 0.25
    buf = (hum + warm) * env(len(tt), 0.4, 0.6)
    place(buf, 0.2 * ping([2200, 3300], 0.05, 90), 1.3)                                 # thermostat tick
    return buf


def cryo():
    tt = t(2.4)
    hiss = lowpass(rng.normal(0, 1, len(tt)), 2400) - lowpass(rng.normal(0, 1, len(tt)), 400)
    rumble = 0.15 * np.sin(2 * np.pi * 48 * tt)
    return (0.35 * hiss * (0.6 + 0.4 * np.sin(2 * np.pi * 0.5 * tt)) + rumble) * env(len(tt), 0.5, 0.8)


def generator():
    tt = t(2.0)
    chug = 0.5 + 0.5 * np.sign(np.sin(2 * np.pi * 6 * tt))
    buzz = 0.2 * np.sin(2 * np.pi * 100 * tt) + 0.12 * np.sin(2 * np.pi * 200 * tt)
    whir = lowpass(rng.normal(0, 1, len(tt)), 1200) * 0.3
    return (buzz + whir * (0.6 + 0.4 * lowpass(chug, 30))) * env(len(tt), 0.2, 0.4)


def done():
    return 0.5 * ping([1180, 2950, 4300, 6100], 1.2, 4.5, [1, 0.45, 0.25, 0.1])          # a small brass bell


def fail():
    buf = np.zeros(int(SR * 0.6))
    for at, f in ((0.0, 160), (0.18, 120)):
        tt = t(0.2)
        place(buf, 0.6 * np.sin(2 * np.pi * f * tt) * decay(len(tt), 20), at)
        place(buf, 0.2 * ping([480], 0.15, 40), at)
    return buf


def syringe():
    tt = t(0.45)
    draw = np.sin(2 * np.pi * (700 + 900 * tt) * tt) * 0.15 * env(len(tt), 0.02, 0.15)
    rub = lowpass(rng.normal(0, 1, len(tt)), 2500) * 0.3 * env(len(tt), 0.05, 0.2)
    buf = draw + rub
    place(buf, 0.3 * ping([3800, 5200], 0.1, 50), 0.38)
    return buf


SOUNDS = {
    'vial_click': vial_click, 'centrifuge_hum': centrifuge_hum, 'gears': gears, 'piston': piston, 'fluid': fluid,
    'incubator_hum': incubator_hum, 'cryo': cryo, 'generator': generator, 'done': done, 'fail': fail, 'syringe': syringe,
}


def write_ogg(name, x):
    x = x / max(1e-6, np.max(np.abs(x))) * 0.8
    pcm = (x * 32767).astype(np.int16)
    with tempfile.NamedTemporaryFile(suffix='.wav', delete=False) as tmp:
        path = tmp.name
    with wave.open(path, 'wb') as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(pcm.tobytes())
    subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', path, '-c:a', 'libvorbis', '-q:a', '4',
                    os.path.join(OUT, name + '.ogg')], check=True)
    os.remove(path)


def main():
    os.makedirs(OUT, exist_ok=True)
    for name, fn in SOUNDS.items():
        write_ogg(name, fn())
    print('lab sounds written to', OUT)


if __name__ == '__main__':
    main()
