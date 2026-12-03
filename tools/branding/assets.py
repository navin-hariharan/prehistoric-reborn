"""Builds every branding size from the project's artwork in docs/branding/source/ (the originals, kept unchanged):

    source/logo_art.png                 the main logo: the ring with the dinosaurs and PREHISTORIC REBORN
    source/banner_art.png               the banner
    source/dilophosaurus_emblem_art.png the Dilophosaurus emblem

    python tools/branding/assets.py
-> docs/branding/logo.png (transparent, 1254), icon.png (1024) + icon_512/256/128/64/32.png,
   banner.png (the banner as is), social_preview.png (1280x640), emblem.png (Dilophosaurus, transparent),
   and src/main/resources/prehistoricreborn_logo.png (512: the logo launchers and the game's mod list show)
The only change to the art is that the plain black around the round logos is made transparent.
"""
import os
import numpy as np
from PIL import Image, ImageFilter
from scipy import ndimage

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
BR = os.path.join(ROOT, 'docs', 'branding')
SRC = os.path.join(BR, 'source')


def cut_black(im, thresh=34):
    """Makes the black background around a round logo transparent: dark pixels connected to the image border."""
    a = np.asarray(im.convert('RGB')).astype(int)
    dark = a.max(2) < thresh
    lab, _ = ndimage.label(dark)
    border = set(np.unique(np.concatenate([lab[0], lab[-1], lab[:, 0], lab[:, -1]]))) - {0}
    bg = np.isin(lab, list(border))
    # drop specks of the background that weren't quite black: keep only the logo itself (big pieces)
    fg_lab, n = ndimage.label(~bg)
    if n > 1:
        sizes = ndimage.sum(np.ones_like(fg_lab), fg_lab, range(1, n + 1))
        keep = np.isin(fg_lab, [i + 1 for i, sz in enumerate(sizes) if sz >= 0.01 * sizes.max()])
        bg = ~keep
    alpha = (~bg).astype(float)
    # soften the cut edge by a pixel so it doesn't look jagged
    alpha = np.asarray(Image.fromarray((alpha * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(0.8)), float) / 255
    alpha = np.where(bg, alpha, 1.0)
    rgba = np.dstack([a, alpha * 255]).astype(np.uint8)
    return Image.fromarray(rgba, 'RGBA')


def square(im):
    bb = im.getbbox(); im = im.crop(bb)
    s = max(im.size)
    out = Image.new('RGBA', (s, s), (0, 0, 0, 0))
    out.alpha_composite(im, ((s - im.width) // 2, (s - im.height) // 2))
    return out


def main():
    logo = square(cut_black(Image.open(os.path.join(SRC, 'logo_art.png'))))
    logo.save(os.path.join(BR, 'logo.png'), optimize=True)
    logo.resize((1024, 1024), Image.LANCZOS).save(os.path.join(BR, 'icon.png'), optimize=True)
    for s in (512, 256, 128, 64, 32):
        logo.resize((s, s), Image.LANCZOS).save(os.path.join(BR, f'icon_{s}.png'), optimize=True)
    logo.resize((512, 512), Image.LANCZOS).save(os.path.join(ROOT, 'src', 'main', 'resources', 'prehistoricreborn_logo.png'), optimize=True)

    em = square(cut_black(Image.open(os.path.join(SRC, 'dilophosaurus_emblem_art.png'))))
    em.save(os.path.join(BR, 'emblem.png'), optimize=True)

    banner = Image.open(os.path.join(SRC, 'banner_art.png')).convert('RGB')
    banner.save(os.path.join(BR, 'banner.png'), optimize=True)
    # GitHub's social preview is 2:1: the whole banner, centred, over a blurred, darkened copy of itself
    W, H = 1280, 640
    bg = banner.resize((W, int(banner.height * W / banner.width)), Image.LANCZOS)
    bg = bg.crop((0, (bg.height - H) // 2, W, (bg.height - H) // 2 + H)).filter(ImageFilter.GaussianBlur(18))
    bg = Image.eval(bg, lambda v: int(v * 0.55))
    fg = banner.resize((int(banner.width * H / banner.height), H), Image.LANCZOS)
    bg.paste(fg, ((W - fg.width) // 2, 0))
    bg.save(os.path.join(BR, 'social_preview.png'), optimize=True)
    print('branding assets done')


if __name__ == '__main__':
    main()
