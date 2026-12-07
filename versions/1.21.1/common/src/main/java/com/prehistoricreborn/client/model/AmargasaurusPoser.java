package com.prehistoricreborn.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Amargasaurus' own poses, layered over the shared QUADRUPED rig's animation and its sauropod layer
 * (AmargasaurusModel is generated from QuadrupedModel.java.tpl; this runs after its setupAnim - see
 * AmargasaurusRenderer.Posed and the anim harness's AmargaHarness). Pure ModelPart arithmetic (no Minecraft client
 * classes), so the harness tests it on the real model.
 * <ul>
 *   <li><b>The whip</b> and <b>the neck sweep</b>: its cousin the Diplodocus' (a wave down the 14-segment tail, the lash
 *       snapping over at the hit frame; the short neck swung out across an arc while it grazes).</li>
 *   <li><b>The spines raised</b> (the rattle, the courtship display, the thrust): the two rows of neck spines stand up
 *       from their resting backward sweep and fan apart; in the rattle each one shivers fast, the pairs out of step -
 *       the clatter you hear.</li>
 *   <li><b>The spine thrust</b>: the neck ducks at its base, the head tucks down and in, then the neck drives up and
 *       forward - the spines leading - and settles back.</li>
 * </ul>
 * Only the neck, the head, the spines and the tail move: the legs and the trunk are left as the shared animation put
 * them, so the planted feet cannot slide.
 */
public final class AmargasaurusPoser {
    private final ModelPart[] neck;
    private final ModelPart[] tail;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart[] spineL;
    private final ModelPart[] spineR;

    public AmargasaurusPoser(AmargasaurusModel<?> m) {
        this.neck = new ModelPart[] {m.neck1, m.neck2, m.neck3, m.neck4, m.neck5, m.neck6};
        this.tail = new ModelPart[] {m.tail1, m.tail2, m.tail3, m.tail4, m.tail5, m.tail6, m.tail7, m.tail8, m.tail9, m.tail10,
                m.tail11, m.tail12, m.tail13, m.tail14};
        this.head = m.head;
        this.body = m.body;
        this.spineL = new ModelPart[this.neck.length];
        this.spineR = new ModelPart[this.neck.length];
        for (int i = 0; i < this.neck.length; i++) {
            this.spineL[i] = this.neck[i].getChild("nspine" + (i + 1) + "L");
            this.spineR[i] = this.neck[i].getChild("nspine" + (i + 1) + "R");
        }
    }

    /**
     * @param whip     the tail swing's progress (0..1) or -1, and its side (+1 / -1)
     * @param sweep    the neck sweep (-1 .. 1)
     * @param raise    how far the spines are raised (0..1)
     * @param rattling whether they shiver (the rattle)
     * @param thrust   the spine thrust's progress (0..1) or -1
     * @param age      ageInTicks (the shiver, the lash's ripple)
     */
    public void pose(float whip, int side, float sweep, float raise, boolean rattling, float thrust, float age) {
        if (whip >= 0.0F) this.whip(whip, side);
        if (Math.abs(sweep) > 0.001F) this.sweep(sweep);
        int n = this.tail.length;
        for (int i = n / 2; i < n; i++) {                                // the lash never quite keeps still
            float u = (float) i / n;
            this.tail[i].yRot += Mth.sin(age * 0.11F - u * 6.0F) * 0.03F * u;
        }
        if (thrust >= 0.0F) this.thrust(thrust);
        if (raise > 0.001F) this.spines(raise, rattling, age);
    }

    /** The whip: a wave travels from the base of the tail to the tip; the lash snaps over at the hit frame (~0.46). */
    private void whip(float t, int side) {
        int n = this.tail.length;
        for (int i = 0; i < n; i++) {
            float u = (float) i / (n - 1);
            float c = 0.2F + 0.28F * u;
            float out = bell(t, c, 0.14F);
            float back = bell(t, c + 0.12F, 0.12F);
            float amp = 0.05F + 0.24F * u * u;
            this.tail[i].yRot += side * (out - 0.8F * back) * amp;
            this.tail[i].xRot -= out * 0.03F * u;
        }
    }

    /** The short neck swung out to one side (sweep -1 .. 1), more at the base; the head turns back toward the line. */
    private void sweep(float sweep) {
        int n = this.neck.length;
        for (int i = 0; i < n; i++) {
            float w = (float) (n - i) / (n * (n + 1) / 2.0F);
            this.neck[i].yRot += sweep * 0.85F * w;
        }
        this.head.yRot -= sweep * 0.15F;
        this.body.yRot += sweep * 0.04F;
    }

    /** The spines stand up and fan out; rattling, each shivers fast, the left and right rows out of step. */
    private void spines(float raise, boolean rattling, float age) {
        for (int i = 0; i < this.spineL.length; i++) {
            float shiver = rattling ? 0.09F * Mth.sin(age * 2.6F + i * 1.3F) : 0.0F;
            float shiverR = rattling ? 0.09F * Mth.sin(age * 2.6F + i * 1.3F + 1.7F) : 0.0F;
            this.spineL[i].xRot += (0.32F + shiver) * raise;
            this.spineR[i].xRot += (0.32F + shiverR) * raise;
            this.spineL[i].zRot += 0.12F * raise;
            this.spineR[i].zRot -= 0.12F * raise;
        }
    }

    /** The thrust: duck (0 .. 0.45), drive up and forward (0.45 .. 0.6), settle (0.6 .. 1). */
    private void thrust(float t) {
        float duck = t < 0.45F ? sstep(t / 0.45F) : t < 0.6F ? 1.0F - sstep((t - 0.45F) / 0.15F) : 0.0F;
        float drive = t < 0.45F ? 0.0F : t < 0.6F ? sstep((t - 0.45F) / 0.15F) : 1.0F - sstep((t - 0.6F) / 0.4F);
        float[] share = {0.4F, 0.25F, 0.15F, 0.1F, 0.06F, 0.04F};
        for (int i = 0; i < this.neck.length; i++) {
            this.neck[i].xRot += (0.5F * duck - 0.45F * drive) * share[i];
        }
        this.head.xRot += 0.35F * duck - 0.2F * drive;
    }

    private static float sstep(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    private static float bell(float t, float c, float hw) {
        float d = (t - c) / hw;
        if (d <= -1.0F || d >= 1.0F) return 0.0F;
        float k = 1.0F - d * d;
        return k * k;
    }
}
