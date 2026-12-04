package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.anim.LeptictidiumHop;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Leptictidium's own touches, layered over the shared rig's animation (LeptictidiumModel is generated from the
 * shared template; this runs after its setupAnim - see LeptictidiumRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The hop</b>: running, both hind legs move together (the right leg takes the left's stride) and the body
 *       flies between the touch-downs, the tail swinging up and down as a counterweight and the little arms tucked in -
 *       a kangaroo's bound (or a sengi's). While the feet are down they are planted exactly as in the walk (the shared
 *       gait); in the air there is no foot on the ground.</li>
 *   <li><b>On all fours</b>: walking slowly it potters along nose-down, the body tipped forward and the little hands
 *       reaching down to the ground in turn.</li>
 *   <li><b>The alert posture</b> (Leptictidium#isUpright: the freeze, or pointing out a hidden danger): reared up on its
 *       hind legs, the body upright over the hips, the tail propped on the ground, the hands held to its chest, the big
 *       ears pricked forward and the snout twitching.</li>
 *   <li><b>Snuffling</b>: nose down in the leaf litter, the long snout working from side to side, the hands scratching.</li>
 *   <li><b>Drumming</b>: an alarm thump of the hind feet, one after the other, fast.</li>
 *   <li>Always: the long, mobile snout twitches and swings (more when it is nervous), the ears flick now and then.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class LeptictidiumPoser {
    private final LeptictidiumModel<?> m;

    /** The rest pose (the model is freshly baked when the poser is made): the hop sets the legs and hips outright. */
    private final float hipsY0;
    private final float[] leg0;

    public LeptictidiumPoser(LeptictidiumModel<?> m) {
        this.m = m;
        this.hipsY0 = m.hips.y;
        this.leg0 = new float[] {m.leftThigh.xRot, m.leftShin.xRot, m.leftMeta.xRot, m.leftFoot.xRot, m.leftToe1a.xRot};
    }

    /** The hip-to-sole line at rest (model px; its angle from straight down, + = back): rotating the leg about the hip by
     *  d lifts the sole by LEG_R (cos LEG_A - cos (LEG_A + d)) - the hips drop by that in the stance. (Measured from
     *  geometry_leptictidium: the thigh pivot to the middle of the sole.) */
    private static final float LEG_R = 44.56F, LEG_A = -0.081F;

    /**
     * @param a       the animation state (the gait: move, trot, run, the stride phase)
     * @param pt      partial tick
     * @param upright 0..1, reared up on its hind legs (Leptictidium#uprightBlend)
     * @param snuffle 0..1, nose down in the litter (Leptictidium#snuffleBlend)
     * @param drum    0..1, drumming its hind feet (Leptictidium#drumBlend)
     * @param hopPhase the hop cycle (one per hop, counting up: Leptictidium#hopPhase - its own, over the ground it covers)
     * @param speed   its ground speed, blocks per tick, smoothed (Leptictidium#groundSpeed)
     * @param age     ticks (the rhythm of each)
     */
    public void pose(IndominusAnimState a, float pt, float upright, float snuffle, float drum, float hopPhase, float speed, float age) {
        float u = IndominusAnimState.smooth(Mth.clamp(upright, 0.0F, 1.0F));
        float s = IndominusAnimState.smooth(Mth.clamp(snuffle, 0.0F, 1.0F));
        float d = IndominusAnimState.smooth(Mth.clamp(drum, 0.0F, 1.0F));
        float move = Mth.clamp(a.move.get(pt), 0.0F, 1.0F) * (1.0F - a.swim.get(pt)) * (1.0F - a.climb.get(pt));
        // (a kilogram on legs a few centimetres long: the shared gait would pump them a dozen times a second - so it
        //  hops on its own, longer cycle - several of its lengths a bound, ~4-5 a second - and walks on all fours below that)
        float fast = LeptictidiumHop.weight(speed);
        float hop = move * IndominusAnimState.smooth(fast);
        float crawl = move * (1.0F - fast) * (1.0F - u) * (1.0F - s);
        float ph = a.phase(pt);
        // ---- the hop: both legs together; a short touch-down sweeping the feet back under it (planted), then the
        //      body flies, the legs tucking up and reaching forward for the next landing
        if (hop > 0.0F) {
            float c = LeptictidiumHop.contactShare(speed);
            float f = hopPhase - Mth.floor(hopPhase);
            float sweep = 0.31F;                                            // half the stance's leg swing (rad)
            float dT, dS = 0.0F, dM = 0.0F, lift;
            if (f < c) {                                                    // on the ground: the leg sweeps back, the hips
                float k = f / c;                                            // dip so the soles stay down
                dT = -sweep * (1.0F - 2.0F * k);                            // forward at the touch-down (- = forward)
                lift = -LEG_R * (Mth.cos(LEG_A) - Mth.cos(LEG_A + dT));
            } else {                                                        // in the air: up and over in an arc
                float x = (f - c) / (1.0F - c);
                dT = sweep - 2.0F * sweep * IndominusAnimState.smooth(x);   // the legs swing forward again...
                float tuck = Mth.sin(Mth.PI * x);
                dS = 0.65F * tuck;                                          // ...tucked up under the body
                dM = -0.45F * tuck;
                lift = LeptictidiumHop.height(speed) * 4.0F * x * (1.0F - x);
            }
            float dF = -(dT + dS + dM) * 0.9F;                              // the sole level
            ModelPart[] L = {this.m.leftThigh, this.m.leftShin, this.m.leftMeta, this.m.leftFoot, this.m.leftToe1a};
            ModelPart[] R = {this.m.rightThigh, this.m.rightShin, this.m.rightMeta, this.m.rightFoot, this.m.rightToe1a};
            float[] delta = {dT, dS, dM, dF, -0.25F * dS};
            for (int i = 0; i < 5; i++) {
                L[i].xRot = Mth.lerp(hop, L[i].xRot, this.leg0[i] + delta[i]);
                R[i].xRot = Mth.lerp(hop, R[i].xRot, this.leg0[i] + delta[i]);
            }
            this.m.hips.y = Mth.lerp(hop, this.m.hips.y, this.hipsY0 - lift);
            float arc = Mth.sin(2.0F * Mth.PI * f);
            this.m.body.xRot -= 0.05F * arc * hop;                          // the chest lifts off, dips onto the landing
            this.m.tail1.xRot += 0.10F * arc * hop;                         // the tail swings up and down to balance
            this.m.tail3.xRot -= 0.05F * Mth.sin(2.0F * Mth.PI * f - 0.8F) * hop;
            this.m.leftUpperArm.xRot -= 0.35F * hop;                        // the little arms tucked in
            this.m.rightUpperArm.xRot -= 0.35F * hop;
            this.m.leftForearm.xRot -= 0.4F * hop;
            this.m.rightForearm.xRot -= 0.4F * hop;
            this.m.crestL.xRot -= 0.25F * hop;                              // the ears laid back
            this.m.crestR.xRot -= 0.25F * hop;
        }
        // ---- on all fours, slowly, nose down: the hands reach the ground in turn (with the opposite foot)
        if (crawl > 0.0F) {
            this.m.body.xRot += 0.22F * crawl;
            this.m.neck1.xRot -= 0.12F * crawl;
            this.m.head.xRot -= 0.05F * crawl;
            float aL = ph + Mth.PI, aR = ph;
            this.m.leftUpperArm.xRot += (-0.36F - 0.20F * Mth.cos(aL)) * crawl;
            this.m.rightUpperArm.xRot += (-0.36F - 0.20F * Mth.cos(aR)) * crawl;
            this.m.leftForearm.xRot += (0.62F - 0.45F * Math.max(0.0F, -Mth.sin(aL))) * crawl;
            this.m.rightForearm.xRot += (0.62F - 0.45F * Math.max(0.0F, -Mth.sin(aR))) * crawl;
            this.m.leftHand.xRot += (0.25F + 0.2F * Mth.cos(aL)) * crawl;
            this.m.rightHand.xRot += (0.25F + 0.2F * Mth.cos(aR)) * crawl;
            this.m.tail1.xRot += 0.10F * crawl;
        }
        // ---- the alert posture: reared up on the hind legs, ears pricked, hands to the chest, the tail a prop
        if (u > 0.0F) {
            this.m.body.xRot -= 0.62F * u;
            this.m.neck1.xRot += 0.38F * u;
            this.m.neck2.xRot += 0.10F * u;
            this.m.head.xRot += 0.12F * u;
            this.m.leftUpperArm.xRot += 0.30F * u;
            this.m.rightUpperArm.xRot += 0.30F * u;
            this.m.leftForearm.xRot -= 0.55F * u;
            this.m.rightForearm.xRot -= 0.55F * u;
            this.m.leftHand.xRot += 0.2F * u;
            this.m.rightHand.xRot += 0.2F * u;
            this.m.crestL.xRot += 0.30F * u;
            this.m.crestR.xRot += 0.30F * u;
            this.m.tail1.xRot -= 0.22F * u;                                 // down to the ground behind
            this.m.tail2.xRot -= 0.06F * u;
            this.m.tail4.xRot += 0.05F * u;
            this.m.tail6.xRot += 0.05F * u;
        }
        // ---- snuffling in the litter: nose down, the snout working, the hands scratching
        if (s > 0.0F) {
            float w = Mth.sin(age * 1.7F);
            this.m.body.xRot += 0.28F * s;
            this.m.neck1.xRot += 0.30F * s;
            this.m.neck3.xRot += 0.10F * s;
            this.m.head.xRot += 0.30F * s;
            this.m.snout.xRot += (0.18F + 0.10F * Mth.sin(age * 2.9F)) * s;
            this.m.snout.yRot += 0.30F * w * s;
            this.m.head.yRot += 0.10F * w * s;
            this.m.leftUpperArm.xRot -= (0.45F + 0.25F * Mth.sin(age * 1.3F)) * s;
            this.m.rightUpperArm.xRot -= (0.45F - 0.25F * Mth.sin(age * 1.3F)) * s;
            this.m.leftForearm.xRot += 0.35F * s;
            this.m.rightForearm.xRot += 0.35F * s;
            this.m.tail1.xRot += 0.08F * s;
        }
        // ---- the drum: a fast thump of each hind foot in turn
        if (d > 0.0F) {
            float tl = Math.max(0.0F, Mth.sin(age * 2.6F)), tr = Math.max(0.0F, Mth.sin(age * 2.6F + Mth.PI));
            this.m.leftThigh.xRot -= 0.20F * tl * d;
            this.m.leftShin.xRot += 0.30F * tl * d;
            this.m.leftFoot.xRot -= 0.10F * tl * d;
            this.m.rightThigh.xRot -= 0.20F * tr * d;
            this.m.rightShin.xRot += 0.30F * tr * d;
            this.m.rightFoot.xRot -= 0.10F * tr * d;
        }
        // ---- always: the twitching snout (more when it is nervous), an ear flick now and then
        float nerves = 0.35F + 0.65F * Math.max(u, s);
        this.m.snout.yRot += (0.07F * Mth.sin(age * 0.9F) + 0.04F * Mth.sin(age * 2.3F + 1.0F)) * nerves;
        this.m.snout.xRot += 0.05F * Mth.sin(age * 1.4F + 0.5F) * nerves;
        this.m.nostrilL.y += 0.12F * Mth.sin(age * 3.1F) * nerves;
        this.m.nostrilR.y += 0.12F * Mth.sin(age * 3.1F) * nerves;
        float flick = Math.max(0.0F, Mth.sin(age * 0.21F) - 0.92F) * 6.0F;   // a quick flick every ~30 s
        this.m.crestL.zRot += 0.25F * flick;
        this.m.crestR.zRot -= 0.25F * Math.max(0.0F, Mth.sin(age * 0.21F + 2.0F) - 0.92F) * 6.0F;
    }
}
