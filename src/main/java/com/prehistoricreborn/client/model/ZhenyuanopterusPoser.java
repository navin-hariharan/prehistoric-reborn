package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.flight.SnatchPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Zhenyuanopterus' own touches, layered over the shared rig's animation (ZhenyuanopterusModel is generated from the
 * shared template, as the Pteranodon's is; this runs after its setupAnim - see ZhenyuanopterusRenderer.Model, and the
 * anim harness).
 * <ul>
 *   <li><b>The fishing stance</b> (wading in the shallows, or floating): the stout neck lowered and stretched out over the
 *       water, the long snout held just under the surface, the jaws a crack open; quite still, but for the slow sway of a
 *       heron that is watching the water.</li>
 *   <li><b>The sweep</b>: the jaws gape, the head swings out to one side, then the whole neck sweeps the open fish trap
 *       sideways through the water to the other side (the river dolphin's side-swipe); the needle teeth snap shut, and
 *       the head comes back up to the middle. Alternate sweeps go the other way.</li>
 *   <li><b>On the water</b> it sits like a duck: the belly awash, the body levelled, the head carried up, the folded
 *       wings drawn in against its flanks.</li>
 *   <li><b>The snatch</b> ({@link SnatchAnimator}, tuned for a light fisher): a fish or a frog is held crosswise in the
 *       needle teeth, the neck stretched ahead; at the kill it braces and swallows it with a toss of the head.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class ZhenyuanopterusPoser {
    /** The fishing stance (radians, at full weight): the neck lowered and stretched out, the head level in the water. */
    private static final float WADE_NECK1 = 0.65F, WADE_NECK2 = 0.16F, WADE_NECK3 = 0.06F, WADE_HEAD = -0.42F, WADE_JAW = 0.0F;
    /** The sweep: how far the head swings out to each side (summed over the neck and head), and the gape. */
    private static final float SWEEP_YAW = 0.95F, SWEEP_GAPE = 0.55F;
    /** On the water: the body levelled, the folded wings drawn in against the flanks and back a little. */
    private static final float FLOAT_BODY = 0.12F, FLOAT_IN = 0.06F, FLOAT_BACK = 0.6F, FLOAT_FOLD = 0.7F, FLOAT_HAND = 0.4F;
    /** In flight the head comes a little more into line with the outstretched neck. */
    private static final float FLY_HEAD = -0.12F;

    private static final SnatchAnimator.Style STYLE =
            new SnatchAnimator.Style(0.8F, 0.9F, 0.95F, 0.9F, 0.4F, SnatchAnimator.Feeding.BRACE, 0.8F, -0.1F, 1.2F, 0.2F, -0.2F);

    private final ZhenyuanopterusModel<?> m;
    private final SnatchAnimator snatch;

    public ZhenyuanopterusPoser(ZhenyuanopterusModel<?> m) {
        this.m = m;
        this.snatch = SnatchAnimator.of(STYLE, m.hips, m.body, m.neck1, m.neck2, m.neck3, m.head, m.jaw, m.throat,
                new ModelPart[]{m.tail1, m.tail2, m.tail3, m.tail4},
                m.leftThigh, m.leftShin, m.leftMeta, m.leftFoot, m.leftToe1a, m.rightThigh, m.rightShin, m.rightMeta, m.rightFoot, m.rightToe1a,
                m.leftUpperArm, m.leftForearm, m.leftHand, m.leftWingFinger1, m.rightUpperArm, m.rightForearm, m.rightHand, m.rightWingFinger1);
    }

    /** The sweep's swing across (-1 .. 1 from the start side to the far side), its gape (0..1) and the head toss after the
     *  snap (0..1), at progress {@code s} (0..1 over Zhenyuanopterus.SWEEP_TICKS; the jaws snap at 18/26). */
    static float[] sweepCurve(float s) {
        float snap = 18.0F / 26.0F;
        float out = IndominusAnimState.smooth(Mth.clamp(s / 0.16F, 0.0F, 1.0F));                  // out to the start side
        float across = IndominusAnimState.smooth(Mth.clamp((s - 0.16F) / (snap - 0.16F), 0.0F, 1.0F));
        float back = IndominusAnimState.smooth(Mth.clamp((s - snap - 0.04F) / (1.0F - snap - 0.04F), 0.0F, 1.0F));
        float swing = (out - 2.0F * across) * (1.0F - back) + 0.0F;                                 // +1 .. -1, then home
        float gape = Mth.clamp(s / 0.12F, 0.0F, 1.0F) * (1.0F - IndominusAnimState.smooth(Mth.clamp((s - snap + 0.03F) / 0.07F, 0.0F, 1.0F)));
        float toss = Mth.sin(Mth.clamp((s - snap) / (1.0F - snap), 0.0F, 1.0F) * Mth.PI);
        return new float[]{swing, gape, toss};
    }

    /**
     * @param a      the animal's animation state
     * @param pt     partial tick
     * @param wade   0..1: the fishing stance
     * @param sweep  0..1: progress through a sweep (0: none)
     * @param left   the sweep goes from right to left (else left to right)
     * @param age    age in ticks (for the sway)
     * @param sp     its snatch animation state (null: none)
     */
    public void pose(IndominusAnimState a, float pt, float wade, float sweep, boolean left, float age, SnatchPose sp) {
        float fly = IndominusAnimState.smooth(Mth.clamp(a.fly.get(pt), 0.0F, 1.0F));
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F) * (1.0F - fly);
        if (fly > 0.0F) this.m.head.xRot += FLY_HEAD * fly;
        // ---- on the water: it rides with the belly awash (SwimProfile's waterline), the body levelled, the head carried
        // up and the folded wings drawn in against the flanks; the little feet paddle under the surface (the template)
        if (swim > 0.0F) {
            float f = IndominusAnimState.smooth(swim);
            this.m.body.xRot += FLOAT_BODY * f;
            this.m.neck1.xRot -= 0.12F * f;
            this.m.head.xRot += 0.08F * f;
            this.m.leftUpperArm.zRot += FLOAT_IN * f;
            this.m.rightUpperArm.zRot -= FLOAT_IN * f;
            this.m.leftUpperArm.xRot += FLOAT_BACK * f;
            this.m.rightUpperArm.xRot += FLOAT_BACK * f;
            this.m.leftForearm.xRot += FLOAT_FOLD * f;
            this.m.rightForearm.xRot += FLOAT_FOLD * f;
            this.m.leftHand.xRot -= FLOAT_HAND * f;
            this.m.rightHand.xRot -= FLOAT_HAND * f;
        }
        // ---- the fishing stance
        float w = IndominusAnimState.smooth(Mth.clamp(wade, 0.0F, 1.0F)) * (1.0F - fly);
        if (w > 0.0F) {
            float sway = Mth.sin(age * 0.05F) * 0.05F * w;
            this.m.neck1.xRot += WADE_NECK1 * w;
            this.m.neck2.xRot += WADE_NECK2 * w;
            this.m.neck3.xRot += WADE_NECK3 * w;
            this.m.head.xRot += WADE_HEAD * w;
            this.m.jaw.xRot += WADE_JAW * w;
            this.m.neck1.yRot += sway;
            this.m.head.yRot -= sway * 0.6F;
            this.m.body.xRot += 0.08F * w;                                  // leaning out over the water
        }
        // ---- the sweep
        if (sweep > 0.0F && sweep < 1.0F) {
            float[] c = sweepCurve(sweep);
            float side = (left ? 1.0F : -1.0F) * c[0] * SWEEP_YAW * Math.max(w, 0.5F);
            this.m.neck1.yRot += side * 0.3F;
            this.m.neck2.yRot += side * 0.3F;
            this.m.neck3.yRot += side * 0.2F;
            this.m.head.yRot += side * 0.2F;
            this.m.neck2.zRot -= side * 0.1F;                              // the neck rolls into the swing
            this.m.head.zRot -= side * 0.18F;                              // the snout planes through the water on its side
            this.m.jaw.xRot += SWEEP_GAPE * c[1];
            this.m.head.xRot -= 0.1F * c[1] + 0.28F * c[2];                // the head comes up with the catch
            this.m.neck3.xRot -= 0.12F * c[2];
            this.m.body.yRot += side * 0.06F;
        }
        this.snatch.pose(a, sp, pt, age);
    }
}
