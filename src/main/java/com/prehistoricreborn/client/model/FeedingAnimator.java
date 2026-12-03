package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.herbivore.FeedingCycle;
import com.prehistoricreborn.entity.herbivore.FeedingPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The shared FEEDING animation layer of every plant-eater: it puts the MOUTH ON THE PLANT. Applied last (after the rig's
 * own layers, the sauropod layer included) by QuadrupedModel, HadrosaurModel and - through {@link BipedFeedPoser} - the
 * two-legged herbivores' renderers, whenever the animal is a {@link FeedingPose} with a plant to eat.
 * <ul>
 *   <li><b>Head aiming</b> (inverse kinematics): the neck chain bends (more at its base or more toward the head, as the
 *       distance needs), turns toward the side the plant is on, the trunk of a biped bows down or stretches up, and the
 *       head is turned to the angle a real animal feeds at that height - nose down into the grass, level into a bush,
 *       tilted up into the branches - so that the mouth (measured from each model's jaw) arrives exactly at the bite
 *       point, wherever the plant is (solved every frame from the model's real joints: a damped Gauss-Newton on the
 *       chain's forward kinematics, warm-started from the last frame).</li>
 *   <li><b>The meal</b> ({@link FeedingCycle}, the same ticks the server bites and swallows on): the head comes down /
 *       up / out to the plant and hovers; the jaws open, it darts in and they close on it; the TUG - grass torn upward
 *       with a twist, leaves stripped by dragging the head sideways along the branch (alternating sides), a cane pulled
 *       down, a water plant lifted out; then the head lifts part way while it CHEWS (the lower jaw grinding side to side
 *       - ornithischians chewed; a sauropod gulps instead, the mouthful travelling down its neck) and glances round
 *       for danger; down again for the second bite; the SWALLOW.</li>
 *   <li><b>Arms</b> (a {@link #armReach} species, the Therizinosaurus): the long arms reach up toward a branch above the
 *       shoulders, the claws hook it and drag it down to the beak on each tug.</li>
 * </ul>
 * Pure ModelPart arithmetic (no client classes), so the anim harness tests it against the real models (the mouth's
 * miss distance at every height, the feet staying planted).
 */
public final class FeedingAnimator {

    /** The kind of body: what besides the neck may move to reach (and how far the neck may bend). */
    public enum Body {
        /** A quadruped (ceratopsians, stegosaurs, ankylosaurs, the small pets on four legs): the neck and head only. */
        QUADRUPED(0.8F, -0.35F, 1.0F, -0.3F, 0.8F, 0.0F, 0.0F, 0.35F),
        /** A hadrosaur: the neck and head (it rises onto its hind legs for high leaves in its own rig). */
        HADROSAUR(0.9F, -0.6F, 2.2F, -0.5F, 1.2F, 0.0F, 0.0F, 0.8F),
        /** A sauropod: the residual on top of the sauropod layer's long reach and rearing. */
        SAUROPOD(0.7F, -0.4F, 0.4F, -0.4F, 0.4F, 0.0F, 0.0F, 0.8F),
        /** A biped: neck and head, and the trunk bows forward / straightens up at the hips. */
        BIPED(0.9F, -0.7F, 1.5F, -0.6F, 1.1F, -0.4F, 0.85F, 0.8F);

        final float yaw, baseMin, baseMax, distMin, distMax, trunkMin, trunkMax;
        /** How far it tips its snout up at most (radians above level): the low-browsing quadrupeds hardly at all. */
        final float pitchUp;
        /** How far the head may turn at its joint with the neck, up or down from its pose (radians). */
        final float headRange;

        Body(float yaw, float baseMin, float baseMax, float distMin, float distMax, float trunkMin, float trunkMax, float pitchUp) {
            this.pitchUp = pitchUp;
            this.headRange = pitchUp < 0.5F ? 0.9F : 1.3F;
            this.yaw = yaw;
            this.baseMin = baseMin;
            this.baseMax = baseMax;
            this.distMin = distMin;
            this.distMax = distMax;
            this.trunkMin = trunkMin;
            this.trunkMax = trunkMax;
        }
    }

    /** The solver's parameters: the neck's turn, its bend at the base, its bend toward the head, the trunk, the head's tilt. */
    private static final int NP = 5;
    /** A plant cropped at the ground is bitten this far above its bite point (model units): the chin clears the turf. */
    public static final float GROUND_CLEARANCE = 1.2F;
    /** How far back toward its normal carriage the head lifts while it chews (0..1). */
    private static final float LIFT = 0.55F;

    private final Body type;
    /** Forward-kinematics path from the model's top part down to the head's parent (the last neck segment). */
    private final ModelPart[] path;
    private final ModelPart[] neck;
    private final ModelPart head, jaw, trunk;
    private ModelPart throat;
    private ModelPart leftUpperArm, rightUpperArm, leftForearm, rightForearm;
    private ModelPart tailBase;
    /** Where the mouth is, in the head's frame (model units): the front of the jaw at the gape; the chin below it. */
    private final float mouthY, mouthZ, chinY, chinZ;
    private final float[] wBase, wDist, wYaw;
    private final float wYawHead;
    private boolean chews = true;
    private float armReach;
    /** Per animal (its animation state): the last frame's solution {yaw, base, distal, trunk, head tilt, age, head xRot}. */
    private final Map<IndominusAnimState, float[]> memory = new WeakHashMap<>();

    // scratch
    private final float[] m = new float[12];
    private final float[] mp = new float[12];
    private final float[] target = new float[3];
    private final float[] baseNeckX, baseNeckY;
    private float baseHeadX, baseHeadY, baseTrunkX;
    private float wantPitch;
    /** The head's solved xRot last frame (NaN: none) - the new one is taken on the same branch. */
    private float prevHead = Float.NaN;
    private final float[] hx = new float[3];
    private final float[] neckBase = new float[3];
    /** The horizontal heading (unit x, z) from the neck's base to the plant: the way the snout points. */
    private float headingX, headingZ = -1.0F;
    private final float[] eff = new float[3];
    private final float[] p = new float[NP];
    private final float[] lo = new float[NP], hi = new float[NP];
    private final float[] reg = {0.0006F, 0.0003F, 0.0006F, 0.008F, 0.003F};
    /** Which parameters the solver moves for this body. */
    private final int[] active;
    /** The last solve's miss distance (model units) - read by the harness. */
    public float lastMiss;
    /** The last frame's target point (model units) - read by the harness. */
    public final float[] lastTarget = new float[3];

    /**
     * @param path   the parts from the model's top part down to the last neck segment (root, hips, body, neck1..N)
     * @param neck   the neck chain (neck1..N, a suffix of path)
     * @param mouthY mouthZ  the mouth (the front of the jaw at the gape) in the head's frame
     * @param chinY  chinZ   the underside of the jaw's tip
     */
    public FeedingAnimator(Body type, ModelPart[] path, ModelPart[] neck, ModelPart head, ModelPart jaw, ModelPart trunk,
                           float mouthY, float mouthZ, float chinY, float chinZ) {
        this.type = type;
        this.path = path;
        this.neck = neck;
        this.head = head;
        this.jaw = jaw;
        this.trunk = trunk;
        this.mouthY = mouthY;
        this.mouthZ = mouthZ;
        this.chinY = chinY;
        this.chinZ = chinZ;
        int n = neck.length;
        this.wBase = new float[n];
        this.wDist = new float[n];
        this.wYaw = new float[n];
        float sb = 0.0F, sd = 0.0F, sy = 0.0F;
        for (int i = 0; i < n; i++) {
            this.wBase[i] = n - i;
            this.wDist[i] = n == 1 ? 0.0F : i + 1.0F;
            this.wYaw[i] = n - 0.5F * i;
            sb += this.wBase[i];
            sd += this.wDist[i];
            sy += this.wYaw[i];
        }
        for (int i = 0; i < n; i++) {
            this.wBase[i] /= sb;
            this.wDist[i] = sd > 0.0F ? this.wDist[i] / sd : 0.0F;
            this.wYaw[i] = this.wYaw[i] / sy * 0.75F;
        }
        this.wYawHead = 0.25F;
        this.baseNeckX = new float[n];
        this.baseNeckY = new float[n];
        this.lo[0] = -type.yaw;
        this.hi[0] = type.yaw;
        this.lo[1] = type.baseMin;
        this.hi[1] = type.baseMax;
        this.lo[2] = n == 1 ? 0.0F : type.distMin;
        this.hi[2] = n == 1 ? 0.0F : type.distMax;
        this.lo[3] = type.trunkMin;
        this.hi[3] = type.trunkMax;
        this.lo[4] = -0.9F;
        this.hi[4] = 0.9F;
        this.active = type == Body.BIPED ? new int[] {0, 1, 2, 3, 4} : new int[] {0, 1, 2, 4};
    }

    /** A throat part that swells as it swallows (the bipeds). */
    public FeedingAnimator throat(ModelPart throat) {
        this.throat = throat;
        return this;
    }

    /** The arms (a two-legged browser pulls branches down with them: see {@link #armReach}). */
    public FeedingAnimator arms(ModelPart leftUpper, ModelPart rightUpper, ModelPart leftFore, ModelPart rightFore) {
        this.leftUpperArm = leftUpper;
        this.rightUpperArm = rightUpper;
        this.leftForearm = leftFore;
        this.rightForearm = rightFore;
        return this;
    }

    /** The tail's base: lifted as a counterweight when a biped bows down to the ground. */
    public FeedingAnimator tail(ModelPart tailBase) {
        this.tailBase = tailBase;
        return this;
    }

    /** It chews (the ornithischians: the jaw grinds) - or gulps its food whole (sauropods, the toothless ornithomimids). */
    public FeedingAnimator chews(boolean chews) {
        this.chews = chews;
        return this;
    }

    /** 0..1: how much it reaches up with its arms to pull branches down (the Therizinosaurus 1). */
    public FeedingAnimator armReach(float reach) {
        this.armReach = reach;
        return this;
    }

    // =========================================================================================== apply

    /**
     * Applies the layer. {@code feed} is the rig's FEED state weight (informational), {@code life} fades it as the animal dies,
     * {@code headScale} the hatchling's bigger head (the rig scales the head after this layer).
     */
    public void apply(FeedingPose f, IndominusAnimState a, float pt, float age, float feed, float life, float headScale) {
        // (the aim eases in and out by itself with the meal - it is only ever on in the FEED state - so it doesn't wait
        // for the rig's slower FEED state weight)
        float aim = f.feedAim(pt) * life;
        float[] mem = this.memory.computeIfAbsent(a, k -> new float[NP + 2]);
        if (aim <= 0.001F || !f.feedTarget(pt, this.target)) {
            for (int i = 0; i < NP; i++) mem[i] = 0.0F;
            mem[NP] = -100.0F;
            return;
        }
        boolean cold = Math.abs(age - mem[NP]) > 10.0F;
        if (cold) for (int i = 0; i < NP; i++) mem[i] = 0.0F;                                      // (a fresh solve)
        // the chain moves at most this far a tick (no pops however the target jumps)
        float maxStep = cold ? 10.0F : 0.25F * Mth.clamp(age - mem[NP], 0.05F, 1.0F);
        this.prevHead = cold ? Float.NaN : mem[NP + 1];
        mem[NP] = age;
        FeedingCycle.Style style = FeedingCycle.Style.of(f.feedStyle());
        float t = f.mealTime(pt);

        // ---- the base pose (everything the rig did before this layer)
        for (int i = 0; i < this.neck.length; i++) {
            this.baseNeckX[i] = this.neck[i].xRot;
            this.baseNeckY[i] = this.neck[i].yRot;
        }
        this.baseHeadX = this.head.xRot;
        this.baseHeadY = this.head.yRot;
        this.baseTrunkX = this.trunk.xRot;

        // ---- the effector: the mouth, or for ground plants the chin (the jaw's underside meets the ground)
        boolean ground = style == FeedingCycle.Style.GRAZE || style == FeedingCycle.Style.DIP;
        float chinW = ground ? 1.0F : 0.0F;
        float ey = Mth.lerp(chinW, this.mouthY, this.chinY) * headScale;
        float ez = Mth.lerp(chinW, this.mouthZ, this.chinZ) * headScale;
        float headLen = Math.abs(this.mouthZ) * headScale;

        // where the mouth is in the rig's pose (its normal carriage this frame) and how it holds its head
        this.wantPitch = Float.NaN;
        this.effector(ey, ez, this.eff);
        float rx = this.eff[0], ry = this.eff[1], rz = this.eff[2];
        float restPitch = this.snoutPitch();
        this.measureNeckBase();
        float neckBaseUp = Math.max(4.0F, 24.0F - this.neckBase[1]);

        // ---- this frame's target: hover over the plant, dart in, tug it free, lift away to chew
        float tx = this.target[0], ty = this.target[1] - (ground ? GROUND_CLEARANCE : 0.0F), tz = this.target[2];
        float hdx = tx - this.neckBase[0], hdz = Math.min(tz - this.neckBase[2], -0.25F * Math.abs(tx - this.neckBase[0]) - 1.0F);
        float hdn = (float) Math.sqrt(hdx * hdx + hdz * hdz);
        this.headingX = hdx / hdn;
        this.headingZ = hdz / hdn;
        float dx = rx - tx, dy = ry - ty, dz = rz - tz;
        float dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float hover = Math.max(1.0F, 0.12F * headLen);
        float ux = dist > 1.0E-3F ? dx / dist : 0.0F, uy = dist > 1.0E-3F ? dy / dist : -1.0F, uz = dist > 1.0E-3F ? dz / dist : 0.0F;
        float hx0 = tx + ux * hover, hy0 = ty + uy * hover, hz0 = tz + uz * hover;
        float d = FeedingCycle.dart(t);
        float px = Mth.lerp(d, hx0, tx), py = Mth.lerp(d, hy0, ty), pz = Mth.lerp(d, hz0, tz);
        // the tug
        float g = FeedingCycle.tug(t);
        int side = FeedingCycle.biteIndex(t) == 0 ? 1 : -1;
        float tug = Mth.clamp(0.2F * headLen, 1.5F, 5.0F) * g;
        float hl = (float) Math.sqrt(dx * dx + dz * dz);
        float bx = hl > 1.0E-3F ? dx / hl : 0.0F, bz = hl > 1.0E-3F ? dz / hl : 1.0F;     // horizontal, back toward the body
        switch (style) {
            case GRAZE -> {
                py -= tug;
                px += bx * tug * 0.5F;
                pz += bz * tug * 0.5F;
            }
            case BROWSE -> {
                px += bx * tug;
                pz += bz * tug;
                py -= tug * 0.2F;
            }
            case STRIP -> {
                px += (-bz * side) * tug * 1.3F + bx * tug * 0.4F;
                pz += (bx * side) * tug * 1.3F + bz * tug * 0.4F;
            }
            case PULL -> {
                py += tug * 0.8F;
                px += bx * tug * 0.6F;
                pz += bz * tug * 0.6F;
            }
            case DIP -> py -= tug * 1.3F;
        }
        // coming in at the start of the meal, lifted away to chew
        float app = FeedingCycle.approach(t);
        float l = FeedingCycle.lift(t) * LIFT;
        // (the rig's own carriage is lower than the plant - a sauropod's neck brought down to the ground: lifting to chew
        // goes UP from the plant, never down into the ground)
        float liftY = ry > ty ? ty - 0.25F * neckBaseUp : ry;
        px = Mth.lerp(app, rx, Mth.lerp(l, px, rx));
        py = Mth.lerp(app, ry, Mth.lerp(l, py, liftY));
        pz = Mth.lerp(app, rz, Mth.lerp(l, pz, rz));
        this.lastTarget[0] = px;
        this.lastTarget[1] = py;
        this.lastTarget[2] = pz;

        // the head's angle: nose down at the ground, level at a bush, tilted up into the branches
        float pitchFood = foodPitch((24.0F - ty) / neckBaseUp, style);
        if (style == FeedingCycle.Style.GRAZE || style == FeedingCycle.Style.DIP) pitchFood += 0.3F * g;     // (the tug jerks the nose up)
        if (style == FeedingCycle.Style.PULL) pitchFood -= 0.2F * g;
        this.wantPitch = Mth.lerp(app, restPitch, Mth.lerp(l, pitchFood, restPitch));

        // ---- solve
        float[] sol = this.p;
        System.arraycopy(mem, 0, sol, 0, NP);
        this.solve(px, py, pz, ey, ez, cold ? 14 : 6);
        for (int k = 0; k < NP; k++) sol[k] = mem[k] + Mth.clamp(sol[k] - mem[k], -maxStep, maxStep);
        this.evaluate(sol, ey, ez, this.eff);
        float mx = this.eff[0] - px, my = this.eff[1] - py, mz = this.eff[2] - pz;
        this.lastMiss = (float) Math.sqrt(mx * mx + my * my + mz * mz);
        System.arraycopy(sol, 0, mem, 0, NP);

        // ---- apply, blended by the aim
        this.pose(sol, aim);
        float solvedHead = this.headPitchFor(this.snout(sol[4] * aim));
        this.head.xRot = Mth.lerp(aim, this.baseHeadX, solvedHead);
        mem[NP + 1] = solvedHead;
        if (this.type == Body.BIPED && this.tailBase != null) this.tailBase.xRot += 0.45F * Math.max(0.0F, sol[3]) * aim;
        if (this.type == Body.BIPED && this.leftUpperArm != null) {
            // bowing down, the arms are kept hanging (folded back a little) instead of swinging into the legs
            float bow = sol[3] * aim;
            this.leftUpperArm.xRot -= 1.1F * bow;
            this.rightUpperArm.xRot -= 1.1F * bow;
            this.leftForearm.xRot -= 0.4F * Math.max(0.0F, bow);
            this.rightForearm.xRot -= 0.4F * Math.max(0.0F, bow);
        }

        // ---- the meal's motions on top
        this.mealMotions(a, style, t, g, side, aim, age, l / LIFT);
        this.reachWithArms(t, g, aim);
    }

    /** Head angle (radians, + = nose up) for a plant at this height (in units of the neck base's height). */
    private static float foodPitch(float h, FeedingCycle.Style style) {
        float p;
        if (h <= 0.1F) p = -1.15F;
        else if (h <= 0.35F) p = Mth.lerp((h - 0.1F) / 0.25F, -1.15F, -0.85F);
        else if (h <= 0.7F) p = Mth.lerp((h - 0.35F) / 0.35F, -0.85F, -0.45F);
        else if (h <= 1.0F) p = Mth.lerp((h - 0.7F) / 0.3F, -0.45F, -0.2F);
        else if (h <= 1.4F) p = Mth.lerp((h - 1.0F) / 0.4F, -0.2F, 0.05F);
        else if (h <= 2.0F) p = Mth.lerp((h - 1.4F) / 0.6F, 0.05F, 0.3F);
        else p = Math.min(0.45F, 0.3F + (h - 2.0F) * 0.2F);
        if (style == FeedingCycle.Style.DIP) p -= 0.1F;
        if (style == FeedingCycle.Style.STRIP) p += 0.05F;
        return p;
    }

    // =========================================================================================== the solver

    /**
     * Damped Gauss-Newton on {yaw, base bend, distal bend, trunk, head tilt}: the effector to (px, py, pz). The head's
     * tilt is held near the angle wanted for the plant's height (a soft constraint: a big-headed, short-necked animal
     * tips its head further to get its beak down to the grass).
     */
    private void solve(float px, float py, float pz, float ey, float ez, int iterations) {
        int[] act = this.active;
        int np = act.length;
        float[] e0 = new float[3];
        float[] e1 = new float[3];
        float[][] jac = new float[3][np];
        float[][] aMat = new float[np][np + 1];
        float h = 0.004F;
        for (int it = 0; it < iterations; it++) {
            this.evaluate(this.p, ey, ez, e0);
            e0[0] -= px;
            e0[1] -= py;
            e0[2] -= pz;
            float miss = (float) Math.sqrt(e0[0] * e0[0] + e0[1] * e0[1] + e0[2] * e0[2]);
            if (miss < 0.15F) break;
            float scale = 0.0F;
            for (int j = 0; j < np; j++) {
                int k = act[j];
                float keep = this.p[k];
                this.p[k] = keep + h;
                this.evaluate(this.p, ey, ez, e1);
                this.p[k] = keep;
                for (int r = 0; r < 3; r++) {
                    jac[r][j] = (e1[r] - (e0[r] + (r == 0 ? px : r == 1 ? py : pz))) / h;
                    scale += jac[r][j] * jac[r][j];
                }
            }
            scale = Math.max(1.0F, scale / np);
            for (int i = 0; i < np; i++) {
                for (int j = 0; j < np; j++) {
                    float sum = 0.0F;
                    for (int r = 0; r < 3; r++) sum += jac[r][i] * jac[r][j];
                    aMat[i][j] = sum;
                }
                float b = 0.0F;
                for (int r = 0; r < 3; r++) b += jac[r][i] * e0[r];
                int k = act[i];
                aMat[i][i] += (this.reg[k] + 0.01F) * scale;
                aMat[i][np] = -(b + this.reg[k] * scale * this.p[k]);
            }
            float[] dp = gauss(aMat, np);
            if (dp == null) break;
            for (int j = 0; j < np; j++) {
                int k = act[j];
                this.p[k] = Mth.clamp(this.p[k] + Mth.clamp(dp[j], -0.35F, 0.35F), this.lo[k], this.hi[k]);
            }
        }
        this.evaluate(this.p, ey, ez, e0);
        float mx = e0[0] - px, my = e0[1] - py, mz = e0[2] - pz;
        this.lastMiss = (float) Math.sqrt(mx * mx + my * my + mz * mz);
    }

    /** The snout's angle for this tilt from the wanted one, within what the animal can do (nose down .. tipped up). */
    private float snout(float tilt) {
        return Mth.clamp(this.wantPitch + tilt, -1.45F, this.type.pitchUp);
    }

    /** Poses the chain for these parameters (fully) and gives the effector's position. */
    private void evaluate(float[] q, float ey, float ez, float[] out) {
        this.pose(q, 1.0F);
        this.head.xRot = this.headPitchFor(this.snout(q[4]));
        this.effector(ey, ez, out);
    }

    private static float[] gauss(float[][] a, int n) {
        for (int c = 0; c < n; c++) {
            int piv = c;
            for (int r = c + 1; r < n; r++) if (Math.abs(a[r][c]) > Math.abs(a[piv][c])) piv = r;
            if (Math.abs(a[piv][c]) < 1.0E-9F) return null;
            float[] tmp = a[c];
            a[c] = a[piv];
            a[piv] = tmp;
            for (int r = 0; r < n; r++) {
                if (r == c) continue;
                float f = a[r][c] / a[c][c];
                for (int k = c; k <= n; k++) a[r][k] -= f * a[c][k];
            }
        }
        float[] x = new float[n];
        for (int i = 0; i < n; i++) x[i] = a[i][n] / a[i][i];
        return x;
    }

    /** Sets the neck / head yaw / trunk from the parameters (k = blend toward them from the base pose). */
    private void pose(float[] q, float k) {
        for (int i = 0; i < this.neck.length; i++) {
            this.neck[i].yRot = this.baseNeckY[i] + k * q[0] * this.wYaw[i];
            this.neck[i].xRot = this.baseNeckX[i] + k * (q[1] * this.wBase[i] + q[2] * this.wDist[i]);
        }
        this.head.yRot = this.baseHeadY + k * q[0] * this.wYawHead;
        this.trunk.xRot = this.baseTrunkX + k * q[3];
    }

    // =========================================================================================== kinematics

    /** Forward kinematics down the path (into this.mp: the head's parent frame). */
    private void parentFrame() {
        float[] a = this.mp;
        a[0] = 1; a[1] = 0; a[2] = 0; a[3] = 0;
        a[4] = 0; a[5] = 1; a[6] = 0; a[7] = 0;
        a[8] = 0; a[9] = 0; a[10] = 1; a[11] = 0;
        for (ModelPart part : this.path) mulPart(a, part);
    }

    /** The effector (a point in the head's frame) in model space. */
    private void effector(float ey, float ez, float[] out) {
        this.parentFrame();
        System.arraycopy(this.mp, 0, this.m, 0, 12);
        mulPart(this.m, this.head);
        float[] a = this.m;
        out[0] = a[1] * ey + a[2] * ez + a[3];
        out[1] = a[5] * ey + a[6] * ez + a[7];
        out[2] = a[9] * ey + a[10] * ez + a[11];
    }

    /** The base of the neck in model space (into this.neckBase). */
    private void measureNeckBase() {
        float[] a = new float[] {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0};
        for (ModelPart part : this.path) {
            if (part == this.neck[0]) break;
            mulPart(a, part);
        }
        ModelPart n = this.neck[0];
        this.neckBase[0] = a[0] * n.x + a[1] * n.y + a[2] * n.z + a[3];
        this.neckBase[1] = a[4] * n.x + a[5] * n.y + a[6] * n.z + a[7];
        this.neckBase[2] = a[8] * n.x + a[9] * n.y + a[10] * n.z + a[11];
    }

    /** The snout's angle (+ = nose up) in model space: the line from the head's pivot to the mouth (after effector()). */
    private float snoutPitch() {
        float[] a = this.m;
        float vy = a[5] * this.mouthY + a[6] * this.mouthZ;
        float vz = a[9] * this.mouthY + a[10] * this.mouthZ;
        float vx = a[1] * this.mouthY + a[2] * this.mouthZ;
        return (float) Math.atan2(-vy, Math.sqrt(vx * vx + vz * vz));
    }

    /**
     * The head's xRot that holds the snout at this angle (+ = up) in model space, facing the way the head already turns
     * (its yaw and roll are kept). NaN = keep the base pitch.
     */
    private float headPitchFor(float pitch) {
        if (Float.isNaN(pitch)) return this.baseHeadX;
        this.parentFrame();
        float[] a = this.mp;
        ModelPart hd = this.head;
        float hxd = this.headingX, hzd = this.headingZ;                  // (from the neck's base: always forward-ish)
        float c = Mth.cos(pitch), s = Mth.sin(pitch);
        float dx = hxd * c, dy = -s, dz = hzd * c;                       // desired snout direction (model space, y down)
        // into the parent's frame (the transpose of its rotation; columns normalised against any scale)
        float[] l = this.hx;
        for (int col = 0; col < 3; col++) {
            float cx = a[col], cy = a[4 + col], cz = a[8 + col];
            float n = (float) Math.sqrt(cx * cx + cy * cy + cz * cz);
            l[col] = n > 1.0E-6F ? (cx * dx + cy * dy + cz * dz) / n : 0.0F;
        }
        // undo the head's roll then yaw: v = Ry^T Rz^T l
        float cz = Mth.cos(hd.zRot), sz = Mth.sin(hd.zRot);
        float x1 = cz * l[0] + sz * l[1], y1 = -sz * l[0] + cz * l[1], z1 = l[2];
        float cy = Mth.cos(hd.yRot), sy = Mth.sin(hd.yRot);
        float vy = y1;
        float vz = sy * x1 + cy * z1;
        float want = (float) (Math.atan2(this.mouthY, this.mouthZ) - Math.atan2(vy, vz));
        // nearest to last frame's (or the base) pitch: no flipping over
        float base = Float.isNaN(this.prevHead) ? this.baseHeadX : this.prevHead;
        while (want - base > Mth.PI) want -= 2.0F * Mth.PI;
        while (want - base < -Mth.PI) want += 2.0F * Mth.PI;
        return Mth.clamp(want, this.baseHeadX - this.type.headRange, this.baseHeadX + this.type.headRange);
    }

    /** Where a point in the head's frame is in model space, in the parts' current pose (path: down to the head's parent). */
    public static float[] pointThrough(ModelPart[] path, ModelPart head, float y, float z) {
        float[] a = new float[] {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0};
        for (ModelPart part : path) mulPart(a, part);
        mulPart(a, head);
        return new float[] {a[1] * y + a[2] * z + a[3], a[5] * y + a[6] * z + a[7], a[9] * y + a[10] * z + a[11]};
    }

    /** m = m * T(x, y, z) * Rz * Ry * Rx * S for a part. */
    private static void mulPart(float[] m, ModelPart p) {
        // translate
        m[3] += m[0] * p.x + m[1] * p.y + m[2] * p.z;
        m[7] += m[4] * p.x + m[5] * p.y + m[6] * p.z;
        m[11] += m[8] * p.x + m[9] * p.y + m[10] * p.z;
        if (p.xRot != 0.0F || p.yRot != 0.0F || p.zRot != 0.0F) {
            float cx = Mth.cos(p.xRot), sx = Mth.sin(p.xRot);
            float cy = Mth.cos(p.yRot), sy = Mth.sin(p.yRot);
            float cz = Mth.cos(p.zRot), sz = Mth.sin(p.zRot);
            float r00 = cz * cy, r01 = cz * sy * sx - sz * cx, r02 = cz * sy * cx + sz * sx;
            float r10 = sz * cy, r11 = sz * sy * sx + cz * cx, r12 = sz * sy * cx - cz * sx;
            float r20 = -sy, r21 = cy * sx, r22 = cy * cx;
            for (int row = 0; row < 3; row++) {
                int o = row * 4;
                float a0 = m[o], a1 = m[o + 1], a2 = m[o + 2];
                m[o] = a0 * r00 + a1 * r10 + a2 * r20;
                m[o + 1] = a0 * r01 + a1 * r11 + a2 * r21;
                m[o + 2] = a0 * r02 + a1 * r12 + a2 * r22;
            }
        }
        if (p.xScale != 1.0F || p.yScale != 1.0F || p.zScale != 1.0F) {
            for (int row = 0; row < 3; row++) {
                int o = row * 4;
                m[o] *= p.xScale;
                m[o + 1] *= p.yScale;
                m[o + 2] *= p.zScale;
            }
        }
    }

    // =========================================================================================== the meal

    private void mealMotions(IndominusAnimState a, FeedingCycle.Style style, float t, float g, int side, float aim, float age, float lifted) {
        // the jaws: open coming in, shut on the bite
        float gape = switch (style) {
            case GRAZE -> 0.16F;                                     // (nibbling at the turf: no wide gape into the ground)
            case DIP -> 0.2F;
            default -> 0.5F;
        };
        this.jaw.xRot += FeedingCycle.jawOpen(t) * gape * aim;
        // the tug's twist: the head wrenched to tear the mouthful free / dragged along the branch
        switch (style) {
            case STRIP -> {
                this.head.yRot += side * 0.28F * g * aim;
                this.head.zRot += side * 0.14F * g * aim;
            }
            case GRAZE, DIP -> this.head.zRot += side * 0.09F * g * aim;
            case PULL -> this.head.zRot -= side * 0.07F * g * aim;
            default -> this.head.yRot += side * 0.08F * g * aim;
        }
        // chewing: the lower jaw working - grinding side to side (it chews) or gulping it down whole
        float c = FeedingCycle.chewing(t) * aim;
        if (c > 0.0F) {
            float ph = t * 1.05F;
            if (this.chews) {
                this.jaw.xRot += (0.5F - 0.5F * Mth.cos(ph)) * 0.15F * c;
                this.jaw.yRot += Mth.sin(ph) * 0.05F * c;
                this.head.zRot += Mth.sin(ph) * 0.015F * c;              // (the whole skull rocks a little with it)
            } else {
                this.jaw.xRot += Math.max(0.0F, Mth.sin(ph * 0.5F)) * 0.07F * c;
            }
        }
        // lifted to chew: a glance round for danger now and then
        float look = lifted * aim * FeedingCycle.smooth((t - 28.0F) / 6.0F);
        if (look > 0.0F) {
            float seed = (System.identityHashCode(a) & 255) * 0.1F;
            float yaw = Mth.sin(age * 0.09F + seed) * 0.6F + Mth.sin(age * 0.23F + seed * 2.0F) * 0.25F;
            this.neck[0].yRot += 0.22F * yaw * look;
            this.head.yRot += 0.3F * yaw * look;
            this.head.xRot -= 0.06F * look;
        }
        // the swallow
        float sw = FeedingCycle.swallow(t) * aim;
        if (sw > 0.0F) {
            if (this.throat != null) {
                this.throat.yScale += 0.35F * sw;
                this.throat.zScale += 0.1F * sw;
            }
            this.head.xRot -= 0.05F * sw;
        }
        if (!this.chews && this.throat == null) {
            // a mouthful travelling down the long neck
            float b = FeedingCycle.bolus(t);
            int n = this.neck.length;
            if (b >= 0.0F && n > 1) {
                for (int i = 0; i < n; i++) {
                    float u = (float) (n - 1 - i) / (n - 1);              // 0 at the head end .. 1 at the chest
                    float k = FeedingCycle.bell(u, b, 0.22F) * aim;
                    this.neck[i].xScale += 0.1F * k;
                    this.neck[i].yScale += 0.12F * k;
                }
            }
        }
    }

    /** A two-legged browser's arms reach up for the branch above its shoulders and drag it down on each tug. */
    private void reachWithArms(float t, float g, float aim) {
        if (this.armReach <= 0.0F || this.leftUpperArm == null) return;
        float up = 24.0F - this.target[1];
        // the shoulder's height (model space): the arm's pivot through the trunk
        float[] a = new float[] {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0};
        for (ModelPart part : this.path) {
            mulPart(a, part);
            if (part == this.trunk) break;
        }
        ModelPart ua = this.leftUpperArm;
        float sy = a[4] * ua.x + a[5] * ua.y + a[6] * ua.z + a[7];
        float sz = a[8] * ua.x + a[9] * ua.y + a[10] * ua.z + a[11];
        float shoulderUp = 24.0F - sy;
        float high = FeedingCycle.smooth((up - shoulderUp + 6.0F) / 14.0F) * this.armReach * aim * FeedingCycle.approach(t);
        if (high <= 0.0F) return;
        // point the arms at the branch: the angle (+ = up) from the shoulder to the target, against straight down
        float want = (float) Math.atan2(-(this.target[1] - sy), -(this.target[2] - sz));
        float trunkPitch = (float) Math.atan2(a[6], a[10]);               // how far the trunk itself is pitched (+ = up)
        float raise = Mth.clamp(want + 0.5F * Mth.PI - trunkPitch, 0.0F, 2.6F);
        float pull = 0.55F * g;                                            // the claws hook it and drag it down
        float lift = FeedingCycle.lift(t);
        float k = high * (1.0F - 0.5F * lift);
        this.leftUpperArm.xRot -= (raise - pull) * k;
        this.rightUpperArm.xRot -= (raise - pull * 0.8F) * k;
        this.leftForearm.xRot -= 0.35F * k;                                // the elbows open out to reach
        this.rightForearm.xRot -= 0.35F * k;
        this.leftUpperArm.zRot += 0.12F * k;
        this.rightUpperArm.zRot -= 0.12F * k;
    }
}
