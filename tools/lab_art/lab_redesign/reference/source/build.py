import sys, os, time
from PIL import Image
import machines
from compose import Scene

SPEC = {
    'extractor':        ('DNA Extractor',        'Amber specimen drill',           (255, 176, 46)),
    'sequencer':        ('DNA Sequencer',        'Triple-helix scanning array',    (61, 255, 224)),
    'combinator':       ('DNA Combinator',       'Twin-tank fusion core',          (255, 176, 46)),
    'hybridizer':       ('DNA Hybridizer',       'Tri-strand gyro reactor',        (255, 79, 176)),
    'synthesizer':      ('DNA Synthesizer',      'Nucleotide brewing vat',         (120, 255, 90)),
    'embryonic':        ('Embryonic Machine',    'Long-neck injector arm',         (61, 255, 224)),
    'embryonic_petri':  ('Embryonic Machine',    '+ Petri dish',                   (61, 255, 224)),
    'embryonic_tubes':  ('Embryonic Machine',    '+ Test-tube rack',               (61, 255, 224)),
    'embryonic_full':   ('Embryonic Machine',    '+ Petri dish & test tubes',      (61, 255, 224)),
    'calcifier':        ('Calcification Machine', 'Talon cradle (empty)',          (255, 176, 46)),
    'calcifier_egg':    ('Calcification Machine', 'Talon cradle with egg',         (255, 176, 46)),
    'incubator':        ('Incubator',            'Rib-cage nest, 5 eggs',          (255, 140, 40)),
}
N, MS = 80, 60
out = '/mnt/user-data/outputs/lab_redesign'
os.makedirs(out + '/gifs', exist_ok=True)
os.makedirs(out + '/stills', exist_ok=True)
for key in sys.argv[1:]:
    t0 = time.time()
    title, sub, acc = SPEC[key]
    sc = Scene(getattr(machines, key)(), title, sub, accent=acc, scale=13, size=480)
    frames = [sc.frame(i / N) for i in range(N)]
    frames[N // 4].save('%s/stills/%s.png' % (out, key))
    # one shared palette for the whole loop (no flicker)
    strip = Image.new('RGB', (480, 480 * 8))
    for j, f in enumerate(frames[::10]):
        strip.paste(f, (0, 480 * j))
    pal = strip.quantize(255, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)
    q = [f.quantize(palette=pal, dither=Image.Dither.NONE) for f in frames]
    q[0].save('%s/gifs/%s.gif' % (out, key), save_all=True, append_images=q[1:], duration=MS, loop=0, optimize=False, disposal=1)
    print(key, round(time.time() - t0), 's', os.path.getsize('%s/gifs/%s.gif' % (out, key)) // 1024, 'KB', flush=True)
