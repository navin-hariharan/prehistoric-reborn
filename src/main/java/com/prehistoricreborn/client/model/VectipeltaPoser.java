package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.VectipeltaSwing;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Vectipelta's own poses, layered over the shared QUADRUPED rig's animation (VectipeltaModel is generated from
 * QuadrupedModel.java.tpl; this runs after its setupAnim - see VectipeltaRenderer.Posed and the anim harness's
 * VectiHarness). Pure ModelPart arithmetic (no Minecraft client classes), so the harness tests it on the real model.
 * <ul>
 *   <li><b>The defensive crouch</b>: the body sinks right down until the belly is just off the ground, the legs folded
 *       and splayed under it (the feet stay planted), the head drawn in and down behind the neck spikes, the tail laid
 *       low, the eyes narrowed - nothing to get under, every spike turned out.</li>
 *   <li><b>The flank swing</b> ({@link VectipeltaSwing}: the same timeline the server strikes with): the weight shifts
 *       onto the far legs and the body coils away, then it is thrown across toward the target - hips and shoulders
 *       swinging in, the body rolling so the tall shoulder blades rake up and out through it - and settles back; the
 *       head turned away from the blow, watching. Left and right; shorter and lower when crouched.</li>
 *   <li><b>Flipped</b>: on its back, legs paddling in the air, head and tail straining to lever it over.</li>
 *   <li><b>The head shove</b>: no horns to hook with - the shared gore's upward hook is cancelled into a low shove.</li>
 * </ul>
 * Every pose that moves the body keeps the feet where the shared animation put them: each leg is re-solved with
 * two-bone IK (thigh + shin to the ankle, upper arm + forearm to the wrist) so the planted feet never skate.
 */
public final class VectipeltaPoser {
    private final VectipeltaModel<?> m;
    private final ModelPart[] tail;
    /** The four legs: {upper, lower, end}; 0/1 hind left/right, 2/3 fore left/right. */
    private final ModelPart[][] legs;
    /** Where each planted point (ankle / wrist) was before these poses moved the body (model units). */
    private final float[][] plant = new float[4][3];
    /** Largest distance (model units) between a planted point and where it should be, in the last frame (harness). */
    public float plantError;

    public VectipeltaPoser(VectipeltaModel<?> m) {
        this.m = m;
        this.tail = new ModelPart[] {m.tail1, m.tail2, m.tail3, m.tail4, m.tail5, m.tail6, m.tail7, m.tail8};
        this.legs = new ModelPart[][] {{m.leftThigh, m.leftShin, m.leftMeta}, {m.rightThigh, m.rightShin, m.rightMeta},
                {m.leftUpperArm, m.leftForearm, m.leftHand}, {m.rightUpperArm, m.rightForearm, m.rightHand}};
    }

    /**
     * @param a      the animal's animation state
     * @param pt     partial tick
     * @param age    ageInTicks
     * @param life   1 alive .. 0 dead (the death collapse owns the body)
     * @param crouch 0..1 pressed down over its belly (eased)
     * @param flip   0..1 rolled onto its back (eased)
     * @param swing  progress 0..1 of a flank swing, or -1
     * @param side   +1 the swing goes to its left, -1 to its right
     */
    public void pose(IndominusAnimState a, float pt, float age, float life, float crouch, float flip, float swing, int side) {
        this.plantError = 0.0F;
        if (life <= 0.0F) return;
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        float down = Math.max(a.stateWeight(IndominusState.REST, pt), Math.max(a.stateWeight(IndominusState.SLEEP, pt),
                a.stateWeight(IndominusState.NEST, pt)));
        float upright = life * (1.0F - flip);
        float h = IndominusAnimState.smooth(Mth.clamp(crouch, 0.0F, 1.0F)) * upright * (1.0F - swim) * (1.0F - down);
        float k = upright * (1.0F - swim) * (1.0F - down);           // how firmly the feet stay planted
        for (int i = 0; i < 4; i++) this.anchor(i, this.plant[i]);
        float splay = 0.0F;
        if (h > 0.0F) {
            this.crouch(h);
            splay += 1.75F * h;
        }
        float shift = 0.0F;
        if (swing >= 0.0F && upright > 0.0F) {
            int s = side >= 0 ? 1 : -1;
            float[] r = this.swing(swing, s, h, upright * (1.0F - swim));
            splay += r[0];
            shift = r[1];
        }
        if (k > 0.0F && (h > 0.0F || swing >= 0.0F)) {
            for (int i = 0; i < 4; i++) {
                float[] want = this.plant[i];
                want[0] += (i % 2 == 0 ? splay : -splay) + shift;   // a wider stance (left legs +x, right legs -x)
                this.solve(i, want, k);
            }
        }
        float butt = a.action(IndominusAction.HEADBUTT, pt);
        if (butt >= 0.0F) this.shove(butt, a.actionSide(IndominusAction.HEADBUTT), upright);
        if (flip > 0.0F) this.flail(flip * life, age);
    }

    // --------------------------------------------------------------------------------------------- the crouch

    /** Pressed down over the belly: the body sinks (the legs fold under it: the IK), the head drawn in, the tail laid low. */
    private void crouch(float h) {
        this.m.hips.y += VectipeltaSwing.CROUCH_DROP * h;
        this.m.body.xRot += 0.05F * h;                        // the shoulders down as far as the hips
        this.m.neck1.xRot -= 0.16F * h;                       // the head drawn in, low behind the neck spikes (the body is
        this.m.head.xRot += 0.06F * h;                        // down already: the neck lifts so the beak clears the ground)
        this.m.tail1.xRot += VectipeltaSwing.CROUCH_TAIL_PITCH * h;
        this.m.tail2.xRot -= 0.05F * h;                        // (the rest of the tail lies out level, off the ground)
        this.m.tail3.xRot -= 0.03F * h;
        this.m.eyelidL.y += 0.5F * h;                          // eyes narrowed under the brow armour
        this.m.eyelidR.y += 0.5F * h;
        this.m.ribcage.yScale -= 0.04F * h;                    // the belly drawn up
    }

    // --------------------------------------------------------------------------------------------- the flank swing

    /**
     * The flank swing at progress t toward side s. Returns {how far the feet are set apart, how far all the feet are
     * shifted sideways to stay planted under the moving body - always 0: the IK keeps them where they were}.
     */
    private float[] swing(float t, int s, float h, float k) {
        float lean = VectipeltaSwing.lean(t) * k;
        float brace = VectipeltaSwing.brace(t) * k;
        float hit = VectipeltaSwing.impact(t) * k;
        float low = 1.0F - 0.3F * h;                          // crouched, the throw is shorter
        // the body: thrown sideways toward the target, rolling so the spiked top swings into it; the rear swings in too
        this.m.hips.x += s * 1.4F * lean * low;
        this.m.hips.y += (0.6F * brace + 0.4F * hit + 1.6F * Math.abs(lean)) * (1.0F - h);   // sinking into it (slack for the legs)
        this.m.hips.zRot += s * 0.1F * lean * low;
        this.m.hips.yRot += s * 0.1F * lean * low;
        this.m.body.yRot -= s * 0.16F * lean * low;            // the shoulders lead: the chest swings in ahead of the hips
        this.m.body.zRot += s * 0.16F * lean * low;
        // the tail swings out the other way (the counterweight), then lashes through behind the body
        for (int j = 0; j < this.tail.length; j++) {
            float w = 0.06F + 0.015F * j;
            this.tail[j].yRot -= s * w * lean * low;
        }
        // the head: turned away from the blow, watching the target out of the corner of its eye; jolted by the impact
        this.m.neck1.yRot -= s * 0.2F * lean;
        this.m.head.yRot -= s * 0.12F * lean;
        this.m.neck1.xRot += 0.08F * brace * (1.0F - h) - 0.12F * brace * h;   // (crouched: the head lifts clear)
        this.m.head.xRot += 0.04F * hit;
        this.m.head.zRot += s * 0.05F * hit;
        // the grunt as it coils, the eyes shut on the impact
        float grunt = bell(t, 0.25F, 0.14F) * k;
        this.m.jaw.xRot += 0.25F * grunt - 0.05F * hit;
        this.m.eyelidL.y += 1.2F * hit;
        this.m.eyelidR.y += 1.2F * hit;
        this.m.ribcage.yScale += 0.04F * grunt;
        return new float[] {1.0F * brace, 0.0F};
    }

    // --------------------------------------------------------------------------------------------- the head shove

    /** The shared gore ends in an upward hook of the horns: it has none, so the head stays low - a short shove. */
    private void shove(float t, int side, float k) {
        float hook = bell(t, 0.5F, 0.18F) * k;
        this.m.head.xRot += 0.36F * hook;
        this.m.head.yRot += side * 0.2F * hook;
        this.m.neck1.yRot += side * 0.08F * hook;
    }

    // --------------------------------------------------------------------------------------------- on its back

    /** On its back: the legs paddle in the air, the head and tail strain to lever it over. */
    private void flail(float f, float age) {
        float a = Mth.sin(age * 0.6F) * 0.45F * f;
        float b = Mth.sin(age * 0.6F + 1.7F) * 0.45F * f;
        this.m.leftThigh.xRot += a;
        this.m.rightThigh.xRot -= a;
        this.m.leftUpperArm.xRot -= b;
        this.m.rightUpperArm.xRot += b;
        this.m.leftShin.xRot += 0.3F * f;
        this.m.rightShin.xRot += 0.3F * f;
        this.m.leftForearm.xRot -= 0.3F * f;
        this.m.rightForearm.xRot -= 0.3F * f;
        this.m.neck1.xRot -= (0.25F + Mth.sin(age * 0.22F) * 0.1F) * f;
        this.m.head.zRot += Mth.sin(age * 0.3F) * 0.15F * f;
        this.m.tail1.yRot += Mth.sin(age * 0.27F) * 0.2F * f;
        this.m.jaw.xRot += 0.3F * f;
    }

    // --------------------------------------------------------------------------------------------- planted feet

    /** The frame a leg hangs from: the hips (hind legs), the hips and then the body (fore legs). */
    private ModelPart[] frameOf(int leg) {
        return leg < 2 ? new ModelPart[] {this.m.hips} : new ModelPart[] {this.m.hips, this.m.body};
    }

    /** Where the leg's planted point (the ankle / wrist: the end bone's pivot) is now, in model units. */
    private void anchor(int leg, float[] out) {
        float[] r = new float[9];
        float[] p = new float[3];
        this.chain(this.frameOf(leg), r, p);
        ModelPart[] l = this.legs[leg];
        for (int i = 0; i < 3; i++) step(l[i], r, p, i < 2);
        out[0] = p[0];
        out[1] = p[1];
        out[2] = p[2];
    }

    /**
     * Re-solves one leg so its planted point comes (blend k) to `want`: the upper bone rolls out / in for the sideways
     * error, then thigh + shin (upper arm + forearm) are solved in the leg's plane - the knee forward, the elbow back,
     * as the shared rig bends them - and the end bone keeps its angle so the sole stays flat. Three passes.
     */
    private void solve(int leg, float[] want, float k) {
        ModelPart[] l = this.legs[leg];
        ModelPart up = l[0], lo = l[1], end = l[2];
        boolean hind = leg < 2;
        float[] rp = new float[9];
        float[] pp = new float[3];
        float[] cur = new float[3];
        for (int pass = 0; pass < 4; pass++) {
            this.chain(this.frameOf(leg), rp, pp);
            this.anchor(leg, cur);
            float[] pu = add(pp, apply(rp, up.x, up.y, up.z));
            float ex = (want[0] - cur[0]) * k, ey = (want[1] - cur[1]) * k, ez = (want[2] - cur[2]) * k;
            // sideways: roll the whole leg about the parent's z axis (x error = -roll * the leg's drop)
            float[] e = applyT(rp, ex, ey, ez);
            float[] v = applyT(rp, cur[0] - pu[0], cur[1] - pu[1], cur[2] - pu[2]);
            if (v[1] > 1.0F) {
                float roll = Mth.clamp(-e[0] / v[1], -0.35F, 0.35F);
                up.zRot += roll;
                end.zRot -= roll;
            }
            // in the leg's plane (the frame after the upper bone's roll and yaw): two-bone IK
            this.chain(this.frameOf(leg), rp, pp);
            this.anchor(leg, cur);
            float[] f = mul(rp, mul(rotZ(up.zRot), rotY(up.yRot)));
            float[] q = applyT(f, cur[0] - pu[0], cur[1] - pu[1], cur[2] - pu[2]);
            float[] eq = applyT(f, (want[0] - cur[0]) * k, (want[1] - cur[1]) * k, (want[2] - cur[2]) * k);
            float ty = q[1] + eq[1], tz = q[2] + eq[2];
            float l1 = (float) Math.hypot(lo.y, lo.z), l2 = (float) Math.hypot(end.y, end.z);
            float phi1 = (float) Math.atan2(lo.z, lo.y), phi2 = (float) Math.atan2(end.z, end.y);
            float d = Mth.clamp((float) Math.sqrt(ty * ty + tz * tz), Math.abs(l1 - l2) + 0.05F, (l1 + l2) * 0.999F);
            float psi = (float) Math.atan2(tz, ty);
            float alpha = (float) Math.acos(Mth.clamp((l1 * l1 + d * d - l2 * l2) / (2.0F * l1 * d), -1.0F, 1.0F));
            float t1 = hind ? psi - alpha : psi + alpha;
            float ky = l1 * Mth.cos(t1), kz = l1 * Mth.sin(t1);
            float t2 = (float) Math.atan2(tz - kz, ty - ky);
            float newUp = t1 - phi1;
            float newLo = t2 - phi2 - newUp;
            float turn = (newUp - up.xRot) + (newLo - lo.xRot);
            up.xRot = newUp;
            lo.xRot = newLo;
            end.xRot -= turn;                                  // the foot keeps its angle: the sole stays flat
        }
        this.anchor(leg, cur);
        float err = (float) Math.sqrt(sq(want[0] - cur[0]) + sq(want[1] - cur[1]) + sq(want[2] - cur[2])) * k;
        this.plantError = Math.max(this.plantError, err);
    }

    /** Model-space rotation and pivot of the last of these parts (each the child of the one before). */
    private void chain(ModelPart[] parts, float[] r, float[] p) {
        r[0] = r[4] = r[8] = 1.0F;
        r[1] = r[2] = r[3] = r[5] = r[6] = r[7] = 0.0F;
        p[0] = p[1] = p[2] = 0.0F;
        for (ModelPart part : parts) step(part, r, p, true);
    }

    /** One step down the hierarchy: move to the part's pivot and (if asked) turn by its rotation. */
    private static void step(ModelPart part, float[] r, float[] p, boolean rotate) {
        float[] o = apply(r, part.x, part.y, part.z);
        p[0] += o[0];
        p[1] += o[1];
        p[2] += o[2];
        if (rotate) {
            float[] n = mul(r, mul(rotZ(part.zRot), mul(rotY(part.yRot), rotX(part.xRot))));
            System.arraycopy(n, 0, r, 0, 9);
        }
    }

    // --------------------------------------------------------------------------------------------- maths

    private static float bell(float t, float c, float hw) {
        float d = (t - c) / hw;
        if (d <= -1.0F || d >= 1.0F) return 0.0F;
        float q = 1.0F - d * d;
        return q * q;
    }

    private static float sq(float v) {
        return v * v;
    }

    private static float[] add(float[] a, float[] b) {
        return new float[] {a[0] + b[0], a[1] + b[1], a[2] + b[2]};
    }

    private static float[] apply(float[] r, float x, float y, float z) {
        return new float[] {r[0] * x + r[1] * y + r[2] * z, r[3] * x + r[4] * y + r[5] * z, r[6] * x + r[7] * y + r[8] * z};
    }

    /** The transpose (inverse) rotation. */
    private static float[] applyT(float[] r, float x, float y, float z) {
        return new float[] {r[0] * x + r[3] * y + r[6] * z, r[1] * x + r[4] * y + r[7] * z, r[2] * x + r[5] * y + r[8] * z};
    }

    private static float[] rotX(float a) {
        float c = Mth.cos(a), s = Mth.sin(a);
        return new float[] {1, 0, 0, 0, c, -s, 0, s, c};
    }

    private static float[] rotY(float a) {
        float c = Mth.cos(a), s = Mth.sin(a);
        return new float[] {c, 0, s, 0, 1, 0, -s, 0, c};
    }

    private static float[] rotZ(float a) {
        float c = Mth.cos(a), s = Mth.sin(a);
        return new float[] {c, -s, 0, s, c, 0, 0, 0, 1};
    }

    private static float[] mul(float[] a, float[] b) {
        float[] r = new float[9];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                r[i * 3 + j] = a[i * 3] * b[j] + a[i * 3 + 1] * b[3 + j] + a[i * 3 + 2] * b[6 + j];
            }
        }
        return r;
    }
}
