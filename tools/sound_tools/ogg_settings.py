"""The one place that says how the mod's sounds are encoded (library_sounds.py and compress_sounds.py use it).

Mono Ogg Vorbis at quality 3, at 22.05 kHz when the sound has next to nothing above 10 kHz (nearly every roar, call,
growl and stomp) and at 32 kHz when it has (hisses, chirps, skittering feet, clicks): Minecraft plays any rate, and
these are about half the size of the old 44.1 kHz q6 files. No metadata tags are written.
"""
import os
import subprocess
import tempfile

import numpy as np   # (and scipy, for the resampling)

QUALITY = 3            # libvorbis -q:a
RATE_LOW = 22050       # nothing worth keeping above ~10 kHz
RATE_HIGH = 32000      # audible content above 10 kHz (keeps up to ~15 kHz)
HF_CUT = 10000.0       # Hz
HF_MAX = 0.005         # share of the energy above HF_CUT allowed at RATE_LOW (-23 dB)
CEILING = 0.995        # a decoded peak above this counts as clipping: the input is turned down a little and re-encoded


def hf_share(x, sr):
    if len(x) < 64 or sr <= 2 * HF_CUT:
        return 0.0
    X = np.abs(np.fft.rfft(x)) ** 2
    f = np.fft.rfftfreq(len(x), 1.0 / sr)
    tot = X.sum()
    return float(X[f > HF_CUT].sum() / tot) if tot > 0 else 0.0


def pick_rate(x, sr):
    return RATE_HIGH if hf_share(x, sr) > HF_MAX else RATE_LOW


def granule(path):
    """The last Ogg page's granule position: the stream's true length in samples, the length Minecraft (stb_vorbis)
    plays. (ffmpeg's Vorbis decoder ignores it at the end and returns up to a block more or fewer samples.)"""
    import struct
    b = open(path, 'rb').read()
    i, g = 0, None
    while True:
        i = b.find(b'OggS', i)
        if i < 0:
            return g
        g = struct.unpack('<q', b[i + 6:i + 14])[0]
        i += 4


def native_rate(path):
    out = subprocess.run(['ffprobe', '-v', 'error', '-select_streams', 'a:0', '-show_entries', 'stream=sample_rate',
                          '-of', 'csv=p=0', path], capture_output=True, text=True, check=True).stdout
    return int(out.strip())


def decode(path, sr=None):
    """-> (mono float64 samples, rate): at the file's own rate unless sr is given; cut / zero-padded to the stream's
    true length (its final granule position)."""
    nat = native_rate(path)
    sr = sr or nat
    raw = subprocess.run(['ffmpeg', '-v', 'error', '-i', path, '-ac', '1', '-ar', str(sr), '-f', 'f32le', '-'],
                         capture_output=True, check=True).stdout
    x = np.frombuffer(raw, dtype=np.float32).astype(np.float64)
    g = granule(path) if path.endswith('.ogg') else None
    if g and g > 0:
        n = int(round(g * sr / nat))
        x = x[:n] if len(x) >= n else np.concatenate([x, np.zeros(n - len(x))])
    return x, sr


def resample(x, sr, rate):
    """Polyphase (Kaiser-windowed) resampling to exactly round(len * rate / sr) samples: no tail or delay is added, so
    the sound keeps its length to the sample."""
    if sr == rate:
        return x
    from math import gcd
    from scipy.signal import resample_poly
    g = gcd(int(sr), int(rate))
    return resample_poly(x, rate // g, sr // g, window=('kaiser', 8.0))


def _ffmpeg_encode(x, sr, rate, out):
    pcm = np.clip(resample(x, sr, rate), -1, 1).astype(np.float32).tobytes()
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 'f32le', '-ar', str(rate), '-ac', '1', '-i', '-',
                    '-c:a', 'libvorbis', '-q:a', str(QUALITY),
                    '-map_metadata', '-1', '-fflags', '+bitexact', '-flags:a', '+bitexact', out], input=pcm, check=True)


def encode(x, sr, out, rate=None):
    """Write samples x (mono, at sr) to `out` with the mod's settings; returns the rate used. The result is decoded
    once: if the encoder pushed a peak past full scale it is redone from a slightly quieter input."""
    rate = rate or pick_rate(x, sr)
    os.makedirs(os.path.dirname(os.path.abspath(out)), exist_ok=True)
    gain = 1.0
    for _ in range(10):
        fd, tmp = tempfile.mkstemp(suffix='.ogg', dir=os.path.dirname(os.path.abspath(out)))
        os.close(fd)
        try:
            _ffmpeg_encode(x * gain, sr, rate, tmp)
            y, _ = decode(tmp, 44100)            # (at 44.1 kHz: the peaks between the samples count too)
            peak = float(np.abs(y).max()) if len(y) else 0.0
            if peak <= CEILING or float(np.abs(x).max() * gain) < 0.5:
                os.replace(tmp, out)
                return rate
            gain *= CEILING / peak * 0.985
        finally:
            if os.path.exists(tmp):
                os.remove(tmp)
    raise RuntimeError(f'{out}: cannot encode without clipping')
