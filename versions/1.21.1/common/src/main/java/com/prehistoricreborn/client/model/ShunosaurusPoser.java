package com.prehistoricreborn.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Shunosaurus' own pose, layered over the shared QUADRUPED rig's animation and its sauropod layer
 * (ShunosaurusModel is generated from QuadrupedModel.java.tpl; this runs after its setupAnim - see
 * ShunosaurusRenderer.Posed and the anim harness's ShunoHarness). Pure ModelPart arithmetic (no Minecraft client
 * classes), so the harness tests it on the real model.
 * <p>
 * <b>The club swing</b> (the tail swing, TAIL_WHIP - in a fight, the warning swing and the club contest), after the
 * Ankylosaurus' club swing: the tail is cocked away to the far side and lifted, held a beat, then whipped across to the
 * strike side - each joint lagging the one before it, so the club at the end arrives last and fastest, swung down to leg
 * height - overshoots, and swings slowly back. Only the tail and its club move: the hips, the legs and the
 * trunk are left as the shared animation put them, so the planted feet cannot slide.
 */
public final class ShunosaurusPoser {
    // the master curve: 0 rest, -1 cocked to the far side, +1 the strike on the target's side
    private static final float[] SWING_T = {0.0F, 0.12F, 0.3F, 0.38F, 0.46F, 0.52F, 0.62F, 0.8F, 1.0F};
    private static final float[] SWING_P = {0.0F, -0.3F, -0.95F, -1.0F, 0.2F, 1.0F, 0.9F, 0.3F, 0.0F};
    private static final float[] LIFT_T = {0.0F, 0.3F, 0.4F, 0.48F, 0.56F, 0.8F, 1.0F};
    private static final float[] LIFT_V = {0.0F, 0.7F, 0.75F, 0.0F, -0.9F, -0.2F, 0.0F};
    /** The swing's angle shared out along the tail (more toward the base for the cocking, all along for the lash). */
    private static final float[] SHARE = {0.16F, 0.14F, 0.12F, 0.1F, 0.09F, 0.08F, 0.07F, 0.06F, 0.05F, 0.045F, 0.04F, 0.035F, 0.03F};
    private static final float LAG = 0.006F;

    private final ModelPart[] tail;

    public ShunosaurusPoser(ShunosaurusModel<?> m) {
        this.tail = new ModelPart[] {m.tail1, m.tail2, m.tail3, m.tail4, m.tail5, m.tail6, m.tail7, m.tail8, m.tail9, m.tail10,
                m.tail11, m.tail12, m.tail13};
    }

    /**
     * @param swing the club swing's progress (0..1) or -1
     * @param side  +1 / -1: the side it strikes to
     * @param life  1 alive .. 0 dead
     */
    public void pose(float swing, int side, float life) {
        if (swing < 0.0F || life <= 0.0F) return;
        float total = 1.9F * life;                               // radians across the whole tail at full swing
        for (int i = 0; i < this.tail.length; i++) {
            float t = Mth.clamp(swing - LAG * i, 0.0F, 1.0F);
            float p = curve(SWING_T, SWING_P, t);
            float lift = curve(LIFT_T, LIFT_V, t);
            this.tail[i].yRot += side * p * total * SHARE[i];
            this.tail[i].xRot -= lift * 0.05F * life * (i < 5 ? 1.0F : 0.3F);
        }
    }

    /** Piecewise smooth (smoothstep between the keys). */
    private static float curve(float[] ts, float[] vs, float t) {
        if (t <= ts[0]) return vs[0];
        for (int i = 1; i < ts.length; i++) {
            if (t <= ts[i]) {
                float u = (t - ts[i - 1]) / (ts[i] - ts[i - 1]);
                u = u * u * (3.0F - 2.0F * u);
                return vs[i - 1] + (vs[i] - vs[i - 1]) * u;
            }
        }
        return vs[vs.length - 1];
    }
}
