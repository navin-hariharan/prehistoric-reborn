package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.AnkylodocusClub;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Ankylodocus' own pose, layered over the shared QUADRUPED rig's animation and its sauropod layer (AnkylodocusModel
 * is generated from QuadrupedModel.java.tpl; this runs after its setupAnim - see AnkylodocusRenderer.Posed and the anim
 * harness's AnkydocHarness). Pure ModelPart arithmetic (no Minecraft client classes), so the harness tests it on the
 * real model.
 * <p>
 * <b>The flail</b> ({@link AnkylodocusClub}: the same timeline the server strikes with): the weight shifts onto the far
 * legs and the long tail curls round to the far side, cocked and lifted, the head turning back to watch the target
 * along its flank; a held beat; then the strike - the hips lead, then a wave runs down the 15 joints of the tail, each
 * lagging the one before it, until the club at the end whips round low behind it to the target's side, the tail driven
 * down to leg height - the body braced against it on flexed legs, the jaws clamped on the jolt of the impact; the
 * overshoot, and the heavy tail swinging slowly back to rest. Left and right.
 * <p>
 * Through the swing the tail belongs to the swing alone (the shared rig's idle sway is eased out over the first ticks
 * and back in over the last - AnkylodocusClub#hold), so the club drawn is the club the server strikes with. Every pose
 * that moves the body keeps the feet where the shared animation put them: each leg is re-solved with two-bone IK
 * (thigh + shin to the ankle, upper arm + forearm to the wrist) so the planted feet never skate.
 */
public final class AnkylodocusPoser {
    private final AnkylodocusModel<?> m;
    private final ModelPart[] tail;
    private final ModelPart[] neck;
    /** The four legs: {upper, lower, end}; 0/1 hind left/right, 2/3 fore left/right. */
    private final ModelPart[][] legs;
    /** Where each planted point (ankle / wrist) was before these poses moved the body (model units). */
    private final float[][] plant = new float[4][3];
    /** Largest distance (model units) between a planted point and where it should be, in the last frame (harness). */
    public float plantError;

    public AnkylodocusPoser(AnkylodocusModel<?> m) {
        this.m = m;
        this.tail = new ModelPart[] {m.tail1, m.tail2, m.tail3, m.tail4, m.tail5, m.tail6, m.tail7, m.tail8, m.tail9, m.tail10,
                m.tail11, m.tail12, m.tail13, m.tail14, m.tail15};
        this.neck = new ModelPart[] {m.neck1, m.neck2, m.neck3, m.neck4, m.neck5, m.neck6, m.neck7, m.neck8, m.neck9};
        this.legs = new ModelPart[][] {{m.leftThigh, m.leftShin, m.leftMeta}, {m.rightThigh, m.rightShin, m.rightMeta},
                {m.leftUpperArm, m.leftForearm, m.leftHand}, {m.rightUpperArm, m.rightForearm, m.rightHand}};
    }

    /**
     * @param a    the animal's animation state
     * @param pt   partial tick
     * @param life 1 alive .. 0 dead (the death collapse owns the body)
     * @param club progress 0..1 of a tail-club swing, or -1
     * @param side +1 the club sweeps to its left, -1 to its right
     */
    public void pose(IndominusAnimState a, float pt, float life, float club, int side) {
        this.plantError = 0.0F;
        if (life <= 0.0F || club < 0.0F) return;
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        float down = Math.max(a.stateWeight(IndominusState.REST, pt), Math.max(a.stateWeight(IndominusState.SLEEP, pt),
                a.stateWeight(IndominusState.NEST, pt)));
        float k = life * (1.0F - swim) * (1.0F - down);           // how firmly the feet stay planted
        if (k <= 0.0F) return;
        for (int i = 0; i < 4; i++) this.anchor(i, this.plant[i]);
        float splay = this.swing(club, side >= 0 ? 1 : -1, k);
        for (int i = 0; i < 4; i++) {
            float[] want = this.plant[i];
            want[0] += (i % 2 == 0 ? splay : -splay);             // a wider stance (left legs +x, right legs -x)
            this.solve(i, want, k);
        }
    }

    /** The swing at progress t toward side s (see AnkylodocusClub for the timeline). Returns how far the feet spread. */
    private float swing(float t, int s, float k) {
        float brace = AnkylodocusClub.brace(t) * k;
        float look = AnkylodocusClub.look(t) * k;
        float hit = AnkylodocusClub.impact(t) * k;
        float p = AnkylodocusClub.swing(t);
        float own = AnkylodocusClub.hold(t) * k;                  // how much of the tail the swing owns
        // the hips: the weight shifts across and the hindquarters lead the strike; the shoulders twist back against them
        float hipYaw = s * AnkylodocusClub.jointYaw(0, t) * k;
        this.m.hips.x += s * AnkylodocusClub.hipShift(t) * k;
        this.m.hips.y += AnkylodocusClub.hipDrop(t) * k;
        this.m.hips.yRot += hipYaw;
        this.m.hips.zRot += s * AnkylodocusClub.hipRoll(t) * k;
        this.m.body.yRot -= hipYaw * 0.8F;
        this.m.body.zRot -= s * 0.012F * p * k;
        this.m.body.xRot += 0.015F * brace;                       // the shoulders dip a little: the fore legs take the weight
        // the tail: the swing's own curves (its rest pose + the swing), eased in over the shared rig's idle sway
        for (int j = 0; j < this.tail.length; j++) {
            ModelPart part = this.tail[j];
            float yaw = s * AnkylodocusClub.jointYaw(j + 1, t);
            float pitch = AnkylodocusClub.TAIL_REST_PITCH[j] + AnkylodocusClub.jointPitch(j + 1, t);
            part.yRot += (yaw - part.yRot) * own;
            part.xRot += (pitch - part.xRot) * own;
            part.zRot -= part.zRot * own;
        }
        // the club rolls a little with the sweep, its heavy knobs leading
        this.m.tail15.zRot -= s * 0.1F * Mth.clamp(p, -1.0F, 1.0F) * own;
        // the long neck: swung round to watch the target along its flank, lowered as it braces; jolted by the impact
        int n = this.neck.length;
        for (int i = 0; i < n; i++) {
            float w = (float) (n - i) / (n * (n + 1) / 2.0F);    // more at the base
            this.neck[i].yRot += s * (0.55F * look - 0.08F * hit) * w;
            this.neck[i].xRot += 0.06F * brace * w;
        }
        this.m.head.yRot += s * 0.18F * look;
        this.m.head.xRot += 0.06F * brace + 0.05F * hit;
        // the grunt as it winds up; the jaws clamp on the impact, the eyes squeeze shut
        float grunt = bell(t, 0.16F, 0.14F) * k;
        this.m.jaw.xRot += 0.28F * grunt - 0.06F * hit;
        this.m.eyelidL.y += 1.4F * hit;
        this.m.eyelidR.y += 1.4F * hit;
        this.m.ribcage.yScale += 0.04F * grunt;
        return 1.0F * brace;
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
            float[] e = applyT(rp, ex, ey, ez);
            float[] v = applyT(rp, cur[0] - pu[0], cur[1] - pu[1], cur[2] - pu[2]);
            if (v[1] > 1.0F) {
                float roll = Mth.clamp(-e[0] / v[1], -0.25F, 0.25F);
                up.zRot += roll;
                end.zRot -= roll;
            }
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
