package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.AnkylosaurusClub;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Ankylosaurus' own poses, layered over the shared QUADRUPED rig's animation (AnkylosaurusModel is generated from
 * QuadrupedModel.java.tpl; this runs after its setupAnim - see AnkylosaurusRenderer.Posed and the anim harness's
 * AnkyHarness). Pure ModelPart arithmetic (no Minecraft client classes), so the harness tests it on the real model.
 * <ul>
 *   <li><b>The tail-club swing</b> ({@link AnkylosaurusClub}: the same timeline the server strikes with): wind-up with
 *       the weight shifting onto the far legs, the hips swinging away and the tail curling round to the far side, the
 *       club cocked and lifted, the head turned to watch the target over its shoulder; a held beat; then the strike -
 *       hips first, then the flexible tail base, then the stiff handle, the club sweeping low and flat to the target's
 *       side - the body twisting against it on braced, flexed legs, the head tucked and jolted by the impact; the
 *       overshoot, and the heavy tail swinging back to rest. Left and right; flatter and shorter when hunkered.</li>
 *   <li><b>Hunkered down</b>: the body sinks low over the belly on folded, splayed legs, the head tucked in.</li>
 *   <li><b>Flipped</b>: on its back, legs paddling in the air, head and tail straining to lever it over.</li>
 *   <li><b>A calf's wag</b>: its little club wagged from side to side, the rump wiggling with it.</li>
 * </ul>
 * Every pose that moves the body keeps the feet where the shared animation put them: each leg is re-solved with
 * two-bone IK (thigh + shin to the ankle, upper arm + forearm to the wrist) so the planted feet never skate.
 */
public final class AnkylosaurusPoser {
    private final AnkylosaurusModel<?> m;
    private final ModelPart[] tail;
    /** The four legs: {upper, lower, end}; 0/1 hind left/right, 2/3 fore left/right. */
    private final ModelPart[][] legs;
    /** Where each planted point (ankle / wrist) was before these poses moved the body (model units). */
    private final float[][] plant = new float[4][3];
    /** Largest distance (model units) between a planted point and where it should be, in the last frame (harness). */
    public float plantError;

    public AnkylosaurusPoser(AnkylosaurusModel<?> m) {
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
     * @param hunker 0..1 crouched over its belly (eased)
     * @param flip   0..1 rolled onto its back (eased)
     * @param club   progress 0..1 of a tail-club swing, or -1
     * @param side   +1 the club sweeps to its left, -1 to its right
     * @param wag    the swing is a calf's playful wag
     */
    public void pose(IndominusAnimState a, float pt, float age, float life, float hunker, float flip, float club, int side, boolean wag) {
        this.plantError = 0.0F;
        if (life <= 0.0F) return;
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        float down = Math.max(a.stateWeight(IndominusState.REST, pt), Math.max(a.stateWeight(IndominusState.SLEEP, pt),
                a.stateWeight(IndominusState.NEST, pt)));
        float upright = life * (1.0F - flip);
        float h = IndominusAnimState.smooth(Mth.clamp(hunker, 0.0F, 1.0F)) * upright * (1.0F - swim) * (1.0F - down);
        float k = upright * (1.0F - swim) * (1.0F - down);           // how firmly the feet stay planted
        for (int i = 0; i < 4; i++) this.anchor(i, this.plant[i]);
        float splay = 0.0F;
        if (h > 0.0F) {
            this.hunker(h);
            splay += 1.5F * h;
        }
        if (club >= 0.0F && upright > 0.0F) {
            if (wag) {
                this.wag(club, upright);
            } else {
                // the tail is all business now: no idle flick of the shared rig (QuadrupedModel: 0.12 x tailFlick on
                // the middle joint) - so the club is exactly where the server strikes with it
                this.tail[this.tail.length / 2].yRot -= 0.12F * a.tailFlick(pt) * life * upright;
                splay += this.swing(club, side >= 0 ? 1 : -1, h, upright);
            }
        }
        if (k > 0.0F && (h > 0.0F || club >= 0.0F)) {
            for (int i = 0; i < 4; i++) {
                float[] want = this.plant[i];
                want[0] += (i % 2 == 0 ? splay : -splay);         // a wider stance (left legs +x, right legs -x)
                this.solve(i, want, k);
            }
        }
        float butt = a.action(com.prehistoricreborn.entity.IndominusAction.HEADBUTT, pt);
        if (butt >= 0.0F) this.butt(butt, a.actionSide(com.prehistoricreborn.entity.IndominusAction.HEADBUTT), upright);
        if (flip > 0.0F) this.flail(flip * life, age);
    }

    /**
     * The butt of the armoured head, the ankylosaur way: the shared rig's ceratopsian gore ends in an upward hook of
     * the horns - an ankylosaur has none to hook with, so the head stays low and the blow is a short shove with a
     * sideways swipe of the broad, horn-cornered skull.
     */
    private void butt(float t, int side, float k) {
        float hook = bell(t, 0.5F, 0.18F) * k;
        float load = bell(t, 0.25F, 0.22F) * k;
        this.m.head.xRot += 0.38F * hook;                    // (cancels most of the template's upward hook)
        this.m.neck1.xRot += 0.04F * load;
        this.m.head.yRot += side * (0.28F * hook - 0.12F * load);
        this.m.neck1.yRot += side * (0.12F * hook - 0.06F * load);
        this.m.head.zRot -= side * 0.1F * hook;
        this.m.body.zRot += side * 0.02F * hook;
    }

    // --------------------------------------------------------------------------------------------- hunkered down

    /** Crouched low over the belly: the body sinks (the legs fold under it: the IK), the head tucked in. */
    private void hunker(float h) {
        this.m.hips.y += AnkylosaurusClub.HUNKER_DROP * h;
        this.m.body.xRot -= 0.03F * h;
        this.m.neck1.xRot += 0.07F * h;                      // (the body is low already: the beak just clears the ground)
        this.m.head.xRot += 0.12F * h;
        this.m.tail1.xRot += AnkylosaurusClub.HUNKER_TAIL_PITCH * h;
        this.m.eyelidL.y += 0.6F * h;                        // eyes narrowed under the armoured lids
        this.m.eyelidR.y += 0.6F * h;
    }

    // --------------------------------------------------------------------------------------------- the club

    /**
     * The tail-club swing at progress t toward side s (see AnkylosaurusClub for the timeline). Returns how far the
     * feet are set apart for it (model units).
     */
    private float swing(float t, int s, float h, float k) {
        float brace = AnkylosaurusClub.brace(t) * k;
        float look = AnkylosaurusClub.look(t) * k;
        float hit = AnkylosaurusClub.impact(t) * k;
        float p = AnkylosaurusClub.swing(t);
        // the hips: the weight shifts across, the hindquarters swing round (they lead the strike), the body sinks and
        // leans into it; the shoulders twist back against the hips, so the chest stays square to the ground
        float hipYaw = s * AnkylosaurusClub.jointYaw(0, t, h) * k;
        this.m.hips.x += s * AnkylosaurusClub.hipShift(t, h) * k;
        this.m.hips.y += AnkylosaurusClub.hipDrop(t, h) * k;
        this.m.hips.yRot += hipYaw;
        this.m.hips.zRot += s * AnkylosaurusClub.hipRoll(t, h) * k;
        this.m.body.yRot -= hipYaw * 0.8F;
        this.m.body.zRot -= s * 0.02F * p * k;
        this.m.body.xRot += 0.025F * brace;                  // the shoulders dip: the fore legs take the weight
        // the tail: every joint follows the shared curves (proximal leads, distal lags); the handle stays stiff
        for (int j = 0; j < 8; j++) {
            this.tail[j].yRot += s * AnkylosaurusClub.jointYaw(j + 1, t, h) * k;
            this.tail[j].xRot += AnkylosaurusClub.jointPitch(j + 1, t, h) * k;
        }
        // the club rolls a little with the sweep, its heavy knob leading
        this.m.tail8.zRot -= s * 0.12F * Mth.clamp(p, -1.0F, 1.0F) * k;
        // the head: turned to watch the target over its shoulder, tucked low behind the armour, jolted by the impact
        float tuck = 1.0F - 0.7F * h;                        // (hunkered, the head is down already)
        this.m.neck1.yRot += s * (0.2F * look - 0.06F * hit) * (1.0F - 0.5F * h);
        this.m.head.yRot += s * (0.16F * look - 0.1F * hit) * (1.0F - 0.4F * h);
        this.m.neck1.xRot += 0.1F * brace * tuck;
        this.m.head.xRot += 0.06F * brace + 0.05F * hit;
        this.m.head.zRot -= s * 0.06F * look;
        // the grunt as it winds up; the jaws clamp on the impact, the eyes squeeze shut
        float grunt = bell(t, 0.16F, 0.14F) * k;
        this.m.jaw.xRot += 0.3F * grunt * (1.0F - 0.5F * h) - 0.08F * hit;
        this.m.eyelidL.y += 1.6F * hit;
        this.m.eyelidR.y += 1.6F * hit;
        this.m.ribcage.yScale += 0.04F * grunt;
        return 1.2F * brace;
    }

    /** A calf wagging its little club: the tail swings from side to side, the rump wiggling with it, the head up. */
    private void wag(float t, float k) {
        float hip = AnkylosaurusClub.wagYaw(0, t) * k;
        this.m.hips.yRot += hip;
        this.m.body.yRot -= hip * 0.7F;
        this.m.hips.x += hip * 4.0F;
        for (int j = 0; j < 8; j++) this.tail[j].yRot += AnkylosaurusClub.wagYaw(j + 1, t) * k;
        float env = AnkylosaurusClub.smoothstep(0.0F, 0.15F, t) * (1.0F - AnkylosaurusClub.smoothstep(0.75F, 1.0F, t)) * k;
        this.m.tail1.xRot += 0.1F * env;                     // the tail up: a happy calf
        this.m.neck1.xRot -= 0.08F * env;
        this.m.head.yRot -= hip * 0.6F;
    }

    // --------------------------------------------------------------------------------------------- on its back

    /** On its back: the legs paddle in the air, the head and tail strain to lever it over. */
    private void flail(float f, float age) {
        float a = Mth.sin(age * 0.55F) * 0.45F * f;
        float b = Mth.sin(age * 0.55F + 1.7F) * 0.45F * f;
        this.m.leftThigh.xRot += a;
        this.m.rightThigh.xRot -= a;
        this.m.leftUpperArm.xRot -= b;
        this.m.rightUpperArm.xRot += b;
        this.m.leftShin.xRot += 0.3F * f;
        this.m.rightShin.xRot += 0.3F * f;
        this.m.leftForearm.xRot -= 0.3F * f;
        this.m.rightForearm.xRot -= 0.3F * f;
        this.m.neck1.xRot -= (0.25F + Mth.sin(age * 0.2F) * 0.1F) * f;
        this.m.head.zRot += Mth.sin(age * 0.3F) * 0.15F * f;
        this.m.tail1.yRot += Mth.sin(age * 0.25F) * 0.2F * f;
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
        for (int pass = 0; pass < 3; pass++) {
            this.chain(this.frameOf(leg), rp, pp);
            this.anchor(leg, cur);
            float[] pu = add(pp, apply(rp, up.x, up.y, up.z));
            float ex = (want[0] - cur[0]) * k, ey = (want[1] - cur[1]) * k, ez = (want[2] - cur[2]) * k;
            // sideways: roll the whole leg about the parent's z axis (x error = -roll * the leg's drop)
            float[] e = applyT(rp, ex, ey, ez);
            float[] v = applyT(rp, cur[0] - pu[0], cur[1] - pu[1], cur[2] - pu[2]);
            if (v[1] > 1.0F) {
                float roll = Mth.clamp(-e[0] / v[1], -0.25F, 0.25F);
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
