package com.prehistoricreborn.client.lab;

/**
 * The layout of a machine's live status display (plain Java: LabMachineRenderer draws it, the anim harness tests it;
 * the same layout as tools/lab_art/lab_redesign/source/items.py display_rects, which the design previews use).
 *
 * <p>On a screen of w x h px: the state lamp in the top-right corner, the done lamp in the bottom-right corner, and
 * left of them one bar per lane - rows stacked from the top (up to three lanes), or columns side by side that fill
 * from the bottom (more lanes: the incubator's five eggs).
 */
public final class LabDisplay {
    /** Margin, gap between bars, lamp size (px). */
    public static final float MARGIN = 0.3F, GAP = 0.3F, LAMP = 0.8F;

    /**
     * {x, y, w, h} px from the screen's lower-left corner seen from the front: the lanes' bars (index 0..lanes-1),
     * then the state lamp (lanes) and the done lamp (lanes + 1).
     */
    public static float[][] layout(float w, float h, int lanes) {
        float[][] out = new float[lanes + 2][];
        float lx = w - MARGIN - LAMP;
        out[lanes] = new float[]{lx, h - MARGIN - LAMP, LAMP, LAMP};
        out[lanes + 1] = new float[]{lx, MARGIN, LAMP, LAMP};
        float bw = lx - GAP - MARGIN, area = h - 2 * MARGIN;
        if (lanes > 3) {
            float cw = Math.min(1.0F, (bw - (lanes - 1) * GAP) / lanes);
            for (int i = 0; i < lanes; i++) out[i] = new float[]{MARGIN + i * (cw + GAP), MARGIN, cw, area};
        } else {
            float bh = Math.min(1.0F, (area - (lanes - 1) * GAP) / lanes);
            for (int i = 0; i < lanes; i++) out[i] = new float[]{MARGIN, h - MARGIN - (i + 1) * bh - i * GAP, bw, bh};
        }
        return out;
    }

    private LabDisplay() {}
}
