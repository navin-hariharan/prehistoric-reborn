"""Simple vector motifs (pickaxe, bone, ...) used to draw the banners that the design image does not include."""

# ------------------------------------------------------------------ motifs (drawn into a box on a supersampled canvas)
def m_pick(d, x, y, w, h, col):
    lw = max(3, int(h * 0.12))
    d.line([(x + w * 0.2, y + h * 0.86), (x + w * 0.66, y + h * 0.3)], fill=col, width=lw)
    head = []
    for i in range(21):
        t = -1 + i / 10
        head.append((x + w * (0.6 + t * 0.34) + 0, y + h * (0.24 + t * t * 0.16 - 0.0) - h * 0.04 * (1 - t * t)))
    d.line(head, fill=col, width=int(lw * 1.2), joint='curve')

def m_bone(d, x, y, w, h, col):
    lw = max(3, int(h * 0.16))
    d.line([(x + w * 0.22, y + h * 0.78), (x + w * 0.78, y + h * 0.22)], fill=col, width=lw)
    for px, py in ((0.16, 0.72), (0.28, 0.84), (0.72, 0.16), (0.84, 0.28)):
        r = w * 0.1
        d.ellipse([x + w * px - r, y + h * py - r, x + w * px + r, y + h * py + r], fill=col)
