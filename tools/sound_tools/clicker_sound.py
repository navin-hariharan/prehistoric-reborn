"""The Raptor Clicker's click: a sprung metal tongue snapping down and back (a sharp 'click-clack'), three takes.
usage (from the repository root):  python tools/sound_tools/clicker_sound.py
writes assets/prehistoricreborn/sounds/item/raptor_clicker1..3.ogg"""
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from library_sounds import SR, encode, level  # noqa: E402

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src', 'main', 'resources', 'assets',
                   'prehistoricreborn', 'sounds', 'item')


def snap(t, f0, decay, gain, rng):
    """One strike of the tongue: a burst of noise and a few metallic partials, ringing out fast."""
    env = np.exp(-t / decay)
    tone = sum(np.sin(2 * np.pi * f0 * k * t + rng.uniform(0, 6.28)) / (1 + k) for k in (1.0, 2.37, 3.91, 5.6))
    noise = rng.standard_normal(len(t)) * np.exp(-t / (decay * 0.35))
    return gain * env * (0.7 * tone + 0.6 * noise)


def click(seed):
    rng = np.random.default_rng(seed)
    n = int(0.16 * SR)
    t = np.arange(n) / SR
    x = np.zeros(n)
    down = snap(t, 3100 * rng.uniform(0.96, 1.04), 0.006, 1.0, rng)
    up = snap(t, 2500 * rng.uniform(0.96, 1.04), 0.005, 0.7, rng)
    gap = int(rng.uniform(0.055, 0.07) * SR)                  # the tongue springs back a moment later
    x += down
    x[gap:] += up[:n - gap]
    # a little hollow body resonance (the plastic shell)
    body = np.convolve(x, np.exp(-np.arange(int(0.004 * SR)) / (0.0012 * SR)) * np.sin(2 * np.pi * 900 * np.arange(int(0.004 * SR)) / SR), 'same')
    return x + 0.25 * body


os.makedirs(OUT, exist_ok=True)
for i in range(1, 4):
    encode(level(click(1000 + i), -3.0), os.path.join(OUT, f'raptor_clicker{i}.ogg'))
print('clicker sounds written')
