#!/usr/bin/env python3
"""Re-encode the mod's sounds with the settings of ogg_settings.py (mono Vorbis q3, 22.05 or 32 kHz, no tags), checking
every file before it is replaced. File names, folders and sounds.json are untouched.

    python3 tools/sound_tools/compress_sounds.py            # every sound under assets/prehistoricreborn/sounds/ but lab/
    python3 tools/sound_tools/compress_sounds.py --lab      # lab/ too
    python3 tools/sound_tools/compress_sounds.py --dry-run  # measure and check only
    python3 tools/sound_tools/compress_sounds.py baryonyx   # only these folders

A file already at 22.05 / 32 kHz is taken as done (running it again is harmless). A new file is kept only if
  * it is smaller,
  * it is as long as the old one (true lengths from the Ogg granule positions, within 2 ms): no truncated tail,
  * its peak is not over full scale, at most 1 dB lower and 1.5 dB higher than the old one: loud transients intact,
  * its spectrum (third-octave bands, up to 0.9 x its new Nyquist frequency, bands within 30 dB of the loudest) is
    within 3 dB of the old one, and the energy it loses above that is under 3% of the total (-15 dB),
  * its last 100 ms are as loud as before (within 3 dB, when audible): the tail decays as it did.
Otherwise the old file stays and the reason is printed. Run it after tools/sound_tools/*_voice.py (those one-off
voice scripts still write 44.1 kHz q6); library_sounds.py already writes these settings.
"""
import argparse
import os
import sys
import tempfile

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ogg_settings as S  # noqa: E402

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
SOUNDS = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'sounds')
REF_SR = 44100


def bands(x, sr, top):
    """third-octave band energies (dB) from 40 Hz to `top`"""
    X = np.abs(np.fft.rfft(x * np.hanning(len(x)))) ** 2 if len(x) > 32 else np.zeros(1)
    f = np.fft.rfftfreq(len(x), 1.0 / sr) if len(x) > 32 else np.zeros(1)
    edges = 40.0 * 2 ** (np.arange(0, 40) / 3.0)
    edges = edges[edges <= top]
    out = []
    for lo, hi in zip(edges[:-1], edges[1:]):
        out.append(10 * np.log10(X[(f >= lo) & (f < hi)].sum() + 1e-12))
    return np.array(out), X, f


def compare(old, new):
    """old, new: float samples at REF_SR -> None if fine, else the reason"""
    if abs(len(new) - len(old)) > 0.002 * REF_SR:
        return f'length {len(old) / REF_SR:.3f}s -> {len(new) / REF_SR:.3f}s'
    n = min(len(old), len(new))
    old, new = old[:n], new[:n]
    po, pn = np.abs(old).max(), np.abs(new).max()
    if pn > 1.0:
        return f'clips (peak {pn:.3f})'
    if po > 1e-4 and not -1.0 <= 20 * np.log10((pn + 1e-9) / po) <= 1.5:   # (the coarser coding adds a little)
        return f'peak {20 * np.log10(po):.1f} -> {20 * np.log10(pn + 1e-9):.1f} dBFS'
    return None


def spectral(old, new, rate):
    top = 0.9 * rate / 2
    bo, X, f = bands(old, REF_SR, top)
    bn, _, _ = bands(new, REF_SR, top)
    if X.sum() > 0:
        lost = X[f > top].sum() / X.sum()
        if lost > 0.03:
            return f'{lost:.1%} of the energy above {top / 1000:.1f} kHz'
    loud = bo > bo.max() - 30
    if loud.any():
        d = np.abs(bn - bo)[loud].max()
        if d > 3.0:
            return f'spectrum off by {d:.1f} dB'
    k = int(0.1 * REF_SR)
    if len(old) > 4 * k:
        ro, rn = np.sqrt(np.mean(old[-k:] ** 2)), np.sqrt(np.mean(new[-k:] ** 2))
        if ro > 10 ** (-60 / 20) * np.abs(old).max() and abs(20 * np.log10((rn + 1e-12) / ro)) > 3.0:
            return f'tail {20 * np.log10(ro):.1f} -> {20 * np.log10(rn + 1e-12):.1f} dB'
    return None


def process(path, dry):
    size = os.path.getsize(path)
    x, sr = S.decode(path)
    if sr in (S.RATE_LOW, S.RATE_HIGH):
        return size, size, 'done', sr
    old, _ = S.decode(path, REF_SR)
    fd, tmp = tempfile.mkstemp(suffix='.ogg', dir=os.path.dirname(path))
    os.close(fd)
    try:
        rate = S.encode(x, sr, tmp)
        new_size = os.path.getsize(tmp)
        new, _ = S.decode(tmp, REF_SR)
        why = compare(old, new)
        if why is None:
            why = spectral(old[:len(new)], new[:len(old)], rate)
        if why is None and new_size >= size:
            why = 'not smaller'
        if why is None:
            if not dry:
                os.replace(tmp, path)
            return size, new_size, 'ok', rate
        return size, size, why, rate
    finally:
        if os.path.exists(tmp):
            os.remove(tmp)


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument('folders', nargs='*')
    ap.add_argument('--lab', action='store_true')
    ap.add_argument('--dry-run', action='store_true')
    args = ap.parse_args()
    folders = args.folders or sorted(d for d in os.listdir(SOUNDS) if os.path.isdir(os.path.join(SOUNDS, d))
                                     and (args.lab or d != 'lab'))
    before = after = 0
    stats = {}
    for d in folders:
        for f in sorted(os.listdir(os.path.join(SOUNDS, d))):
            if not f.endswith('.ogg'):
                continue
            b, a, status, rate = process(os.path.join(SOUNDS, d, f), args.dry_run)
            before += b
            after += a
            key = status if status in ('ok', 'done') else 'kept'
            stats[(key, rate)] = stats.get((key, rate), 0) + 1
            if key == 'kept':
                print(f'kept {d}/{f}: {status}')
    print(', '.join(f'{k} @{r} Hz: {n}' for (k, r), n in sorted(stats.items())))
    print(f'{before / 1e6:.1f} MB -> {after / 1e6:.1f} MB ({100 * (1 - after / max(1, before)):.0f}% smaller)'
          f'{" (dry run)" if args.dry_run else ""}')


if __name__ == '__main__':
    main()
