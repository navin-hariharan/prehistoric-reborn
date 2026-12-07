package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Plateosaurus' own poses - its cousin the Mussaurus' (MussaurusPoser), on its own model - layered over the shared biped rig's animation (PlateosaurusModel is generated from the shared
 * template; see PlateosaurusRenderer.Posed and the anim harness, which apply it the same way). In two passes around the
 * feeding layer (BipedFeedPoser):
 * <ul>
 *   <li><b>{@link #pre} - before the feeding layer</b>:
 *     <ul>
 *       <li><b>The hatchling on all fours</b> (Otero et al. 2019: a hatchling's centre of mass lay so far forward - the big
 *           head, the long neck, the small hips - that it could only walk on four legs; it rose onto two as it grew,
 *           by about a year old): the trunk tips forward over the shoulders, the neck lifts to keep the big head up and
 *           the arms are longer (a hatchling's forelimbs were proportionally longer). Blended by {@code quad} - 1 for a
 *           hatchling, fading to 0 as it grows into a two-legged juvenile (Mussaurus#quadrupedWeight).</li>
 *       <li><b>Rearing to browse</b>: an adult reaching for leaves above its head rises on its hind legs - the trunk swung
 *           up on the hips, the tail lowered as a prop - and the feeding layer then puts the mouth on the leaves.</li>
 *       <li><b>The rearing display</b> (its threat, {@code display}: the anim state's frillFlare): up tall on its hind
 *           legs, the arms raised and spread with the huge thumb claws turned out, the head high, the tail down as a
 *           prop - then it comes down swiping.</li>
 *     </ul></li>
 *   <li><b>{@link #post} - after it</b>: the hatchling's HANDS walk: each hand is put on the ground by a two-bone
 *       reach (shoulder - elbow - wrist, solved in the trunk's frame), and steps with the diagonally opposite foot - its
 *       forward travel and its lift copied from that foot, so a hand is planted exactly while that foot is planted (no
 *       skating: the anim harness checks it), the palm flat with the fingers forward and the thumb claw held up.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model. The legs
 * are never touched (the feet stay planted).
 */
public final class PlateosaurusPoser {
    /** How far the hatchling's trunk tips forward onto its hands (radians, + = nose down on this rig). */
    public static final float QUAD_PITCH = 0.55F;
    /** How much longer a hatchling's arms are (scale on the upper arm and everything below it). */
    public static final float QUAD_ARM_SCALE = 1.55F;
    /** A hand lifts this much of its foot's lift (the hind feet swing high; the short arms only clear the ground). */
    private static final float HAND_LIFT = 0.45F;
    /** The middle of the sole in the foot's frame (geometry_plateosaurus: the Mussaurus' frame): the point of the foot that stays on the ground. */
    private static final float SOLE_Y = 3.25F, SOLE_Z = -0.5F;
    /** The wrist's height above the ground when the hand is planted (model units, before the arm scale). */
    private static final float WRIST_UP = 4.85F;
    /** How far in front of the shoulder (model units) a hand is planted, standing. */
    private static final float HAND_AHEAD = 0.0F;
    /** The upper arm's and the forearm's lengths (pivot to pivot, geometry_plateosaurus: the Mussaurus' frame). */
    private static final float UPPER = 11.0F, FORE = 8.5F;
    /** The planted hand's angle in the model frame: pointing forward and down (fingers forward). */
    private static final float PALM = -1.45F;
    /** Rearing to browse: plants this high (model units above the feet) start it, this high take it all the way. */
    private static final float REAR_FROM = 52.0F, REAR_FULL = 92.0F;
    private static final float REAR_PITCH = 0.62F;

    private final PlateosaurusModel<?> m;
    private final ModelPart[] leftLeg, rightLeg, bodyPath;
    /** Rest (bind-pose) positions of the soles in the model frame: a foot's travel is measured from here. */
    private final float[] footRestL = new float[3], footRestR = new float[3];
    /** Where each hand is planted standing (model frame z), from the hatchling's tipped-forward rest pose. */
    private float handZ0L, handZ0R;
    private final float[] tmp = new float[3];
    private final float[] target = new float[3];
    /** The hands' last targets (model frame), for the harness. */
    public final float[] lastTargetL = new float[3], lastTargetR = new float[3];

    public PlateosaurusPoser(PlateosaurusModel<?> m) {
        this.m = m;
        ModelPart meshRoot = m.root();
        ModelPart root = meshRoot.getChild("root");
        this.bodyPath = new ModelPart[] {meshRoot, root, m.hips, m.body};
        this.leftLeg = new ModelPart[] {meshRoot, root, m.hips, m.leftThigh, m.leftShin, m.leftMeta, m.leftFoot};
        this.rightLeg = new ModelPart[] {meshRoot, root, m.hips, m.rightThigh, m.rightShin, m.rightMeta, m.rightFoot};
        // (the parts hold their bind pose now)
        point(this.leftLeg, 0, SOLE_Y, SOLE_Z, this.footRestL);
        point(this.rightLeg, 0, SOLE_Y, SOLE_Z, this.footRestR);
        float x0 = m.body.xRot;
        m.body.xRot += QUAD_PITCH;
        float[] mat = chain(this.bodyPath);
        apply(mat, m.leftUpperArm.x, m.leftUpperArm.y, m.leftUpperArm.z, this.tmp);
        this.handZ0L = this.tmp[2] - HAND_AHEAD;
        apply(mat, m.rightUpperArm.x, m.rightUpperArm.y, m.rightUpperArm.z, this.tmp);
        this.handZ0R = this.tmp[2] - HAND_AHEAD;
        m.body.xRot = x0;
    }

    /**
     * Before the feeding layer.
     *
     * @param quad    0..1, on all fours (the hatchling; 0 once it walks on two legs)
     * @param display 0..1, the rearing threat display (IndominusAnimState#frillFlare)
     * @param feedAim 0..1, how far it is aiming at a plant
     * @param plantY  the plant's height in the model frame (y down, ground 24), if feedAim > 0
     * @param age     ticks (the display's quiver)
     */
    public void pre(float quad, float display, float feedAim, float plantY, float age) {
        float q = Mth.clamp(quad, 0.0F, 1.0F);
        if (q > 0.0F) {
            this.m.body.xRot += QUAD_PITCH * q;                               // the trunk tipped forward onto the hands
            this.m.neck1.xRot -= 0.48F * q;                                   // the neck lifted: the big head held up
            this.m.neck2.xRot -= 0.04F * q;
            this.m.head.xRot += 0.14F * q;
            this.m.tail1.xRot += 0.04F * q;                                   // the tail carried a little higher
            float s = Mth.lerp(q, 1.0F, QUAD_ARM_SCALE);                      // a hatchling's longer arms
            scale(this.m.leftUpperArm, s);
            scale(this.m.rightUpperArm, s);
        }
        // rearing up on the hind legs to reach leaves high up (adults and juveniles; never on all fours)
        float rear = 0.0F;
        if (feedAim > 0.0F) {
            float h = 24.0F - plantY;
            rear = IndominusAnimState.smooth(Mth.clamp((h - REAR_FROM) / (REAR_FULL - REAR_FROM), 0.0F, 1.0F))
                    * Mth.clamp(feedAim, 0.0F, 1.0F) * (1.0F - q);
        }
        if (rear > 0.0F) {
            this.m.body.xRot -= REAR_PITCH * rear;                            // the trunk swung up on the hips
            this.m.neck1.xRot += 0.18F * rear;                                // (the neck reaches on up from there)
            this.m.tail1.xRot -= 0.20F * rear;                                // the tail lowered: a prop (- = down)
            this.m.tail2.xRot -= 0.08F * rear;
            this.m.leftUpperArm.xRot -= 0.55F * rear;                          // the hands up toward the branch
            this.m.rightUpperArm.xRot -= 0.55F * rear;
        }
        // the rearing display
        float d = IndominusAnimState.smooth(Mth.clamp(display, 0.0F, 1.0F)) * (1.0F - q);
        if (d > 0.0F) {
            float quiver = Mth.sin(age * 1.9F) * 0.02F * d;
            this.m.body.xRot -= 0.50F * d;                                    // up tall on the hind legs
            this.m.neck1.xRot -= 0.12F * d;                                   // the neck up
            this.m.neck3.xRot += 0.10F * d;
            this.m.head.xRot += 0.18F * d + quiver;                           // the head tipped down at the threat
            this.m.jaw.xRot += 0.30F * d + quiver;                            // the mouth open: the bellow
            this.m.tail1.xRot -= 0.22F * d;                                   // the tail down as a prop
            this.m.tail2.xRot -= 0.06F * d;
            this.m.leftUpperArm.xRot -= 0.95F * d;                            // the arms raised and spread...
            this.m.rightUpperArm.xRot -= 0.95F * d;
            this.m.leftUpperArm.zRot -= 0.30F * d;
            this.m.rightUpperArm.zRot += 0.30F * d;
            this.m.leftForearm.xRot += 0.35F * d;
            this.m.rightForearm.xRot += 0.35F * d;
            this.m.leftHand.zRot += 0.35F * d;                                // ...the hands turned out, the thumb claws showing
            this.m.rightHand.zRot -= 0.35F * d;
            this.m.leftFinger0a.zRot -= 0.25F * d;
            this.m.rightFinger0a.zRot += 0.25F * d;
        }
    }

    /**
     * After the feeding layer: the hatchling's hands on the ground, each stepping with the diagonally opposite foot (left
     * hand - right foot): its travel along the ground and its lift are that foot's, measured from where the foot stands
     * at rest, so a hand is planted exactly while its foot is - a lizard's diagonal walk.
     */
    public void post(float quad) {
        float q = Mth.clamp(quad, 0.0F, 1.0F);
        if (q <= 0.0F) return;
        float[] bodyMat = chain(this.bodyPath);
        float bodyPitch = (float) Math.atan2(bodyMat[7], bodyMat[4]);        // the trunk's local +y axis in the model frame
        point(this.rightLeg, 0, SOLE_Y, SOLE_Z, this.tmp);
        this.target[0] = 0.0F;
        this.target[1] = 24.0F - WRIST_UP * this.m.leftUpperArm.yScale + HAND_LIFT * Math.min(0.0F, this.tmp[1] - this.footRestR[1]);
        this.target[2] = this.handZ0L + (this.tmp[2] - this.footRestR[2]);
        System.arraycopy(this.target, 0, this.lastTargetL, 0, 3);
        this.reach(bodyMat, bodyPitch, this.m.leftUpperArm, this.m.leftForearm, this.m.leftHand, q);
        point(this.leftLeg, 0, SOLE_Y, SOLE_Z, this.tmp);
        this.target[0] = 0.0F;
        this.target[1] = 24.0F - WRIST_UP * this.m.rightUpperArm.yScale + HAND_LIFT * Math.min(0.0F, this.tmp[1] - this.footRestL[1]);
        this.target[2] = this.handZ0R + (this.tmp[2] - this.footRestL[2]);
        System.arraycopy(this.target, 0, this.lastTargetR, 0, 3);
        this.reach(bodyMat, bodyPitch, this.m.rightUpperArm, this.m.rightForearm, this.m.rightHand, q);
    }

    /** Two-bone reach in the trunk's side plane: the wrist onto {@link #target} (model frame), the elbow bent back. */
    private void reach(float[] bodyMat, float bodyPitch, ModelPart upper, ModelPart fore, ModelPart hand, float q) {
        // the target in the trunk's frame (its rotation is orthonormal: the transpose inverts it)
        float dx = this.target[0] - bodyMat[9], dy = this.target[1] - bodyMat[10], dz = this.target[2] - bodyMat[11];
        float ly = bodyMat[1] * dx + bodyMat[4] * dy + bodyMat[7] * dz;
        float lz = bodyMat[2] * dx + bodyMat[5] * dy + bodyMat[8] * dz;
        float s = upper.yScale;
        float l1 = UPPER * s, l2 = FORE * s;
        float vy = ly - upper.y, vz = lz - upper.z;
        // the ground well below the shoulder (lying down, the trunk on the ground, there is nothing to reach for: the
        // arms are left folded as the rig has them)
        apply(bodyMat, upper.x, upper.y, upper.z, this.tmp);
        q *= IndominusAnimState.sstep(0.15F * l1, 0.4F * l1, this.target[1] - this.tmp[1]);
        float dist = Mth.clamp((float) Math.sqrt(vy * vy + vz * vz), Math.abs(l1 - l2) + 0.01F, (l1 + l2) * 0.995F);
        float theta = (float) Math.atan2(vz, vy);                             // the target's direction (from +y toward +z)
        float cosA = (l1 * l1 + dist * dist - l2 * l2) / (2.0F * l1 * dist);
        float alpha = (float) Math.acos(Mth.clamp(cosA, -1.0F, 1.0F));
        float a1 = theta + alpha;                                             // the upper arm swung back: the elbow behind
        float ey = l1 * Mth.cos(a1), ez = l1 * Mth.sin(a1);
        float a2abs = (float) Math.atan2(dist * Mth.sin(theta) - ez, dist * Mth.cos(theta) - ey);
        // (each angle taken nearest to the pose underneath: no wrapping round through a full turn)
        a1 = near(a1, upper.xRot);
        float a2 = near(a2abs - a1, fore.xRot);
        float ah = near((PALM - bodyPitch) - a2abs, hand.xRot);              // the palm flat, fingers forward
        upper.xRot = Mth.lerp(q, upper.xRot, a1);
        fore.xRot = Mth.lerp(q, fore.xRot, a2);
        hand.xRot = Mth.lerp(q, hand.xRot, ah);
        upper.zRot *= 1.0F - 0.5F * q;                                        // (the arms under the shoulders)
    }

    /** The angle equal to {@code a} (mod a full turn) nearest to {@code ref}. */
    private static float near(float a, float ref) {
        float d = (a - ref) % (Mth.PI * 2.0F);
        if (d > Mth.PI) d -= Mth.PI * 2.0F;
        if (d < -Mth.PI) d += Mth.PI * 2.0F;
        return ref + d;
    }

    private static void scale(ModelPart p, float s) {
        p.xScale *= s;
        p.yScale *= s;
        p.zScale *= s;
    }

    // ---------------------------------------------------------------- forward kinematics (model units, as ModelPart
    // renders: translate by the pivot, rotate Z then Y then X, scale)

    /** The model-frame transform of the last part of a chain: {r00 r01 r02 r10 r11 r12 r20 r21 r22 tx ty tz}. */
    static float[] chain(ModelPart[] path) {
        float[] m = {1, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0};
        for (ModelPart p : path) m = mul(m, local(p));
        return m;
    }

    /** A point given in the last part's frame, in the model frame. */
    static void point(ModelPart[] path, float x, float y, float z, float[] out) {
        apply(chain(path), x, y, z, out);
    }

    static void apply(float[] m, float x, float y, float z, float[] out) {
        out[0] = m[0] * x + m[1] * y + m[2] * z + m[9];
        out[1] = m[3] * x + m[4] * y + m[5] * z + m[10];
        out[2] = m[6] * x + m[7] * y + m[8] * z + m[11];
    }

    private static float[] local(ModelPart p) {
        float cx = Mth.cos(p.xRot), sx = Mth.sin(p.xRot);
        float cy = Mth.cos(p.yRot), sy = Mth.sin(p.yRot);
        float cz = Mth.cos(p.zRot), sz = Mth.sin(p.zRot);
        // R = Rz * Ry * Rx
        float r00 = cz * cy, r01 = cz * sy * sx - sz * cx, r02 = cz * sy * cx + sz * sx;
        float r10 = sz * cy, r11 = sz * sy * sx + cz * cx, r12 = sz * sy * cx - cz * sx;
        float r20 = -sy, r21 = cy * sx, r22 = cy * cx;
        return new float[] {r00 * p.xScale, r01 * p.yScale, r02 * p.zScale, r10 * p.xScale, r11 * p.yScale, r12 * p.zScale,
                r20 * p.xScale, r21 * p.yScale, r22 * p.zScale, p.x, p.y, p.z};
    }

    private static float[] mul(float[] a, float[] b) {
        float[] o = new float[12];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                o[i * 3 + j] = a[i * 3] * b[j] + a[i * 3 + 1] * b[3 + j] + a[i * 3 + 2] * b[6 + j];
            }
            o[9 + i] = a[i * 3] * b[9] + a[i * 3 + 1] * b[10] + a[i * 3 + 2] * b[11] + a[9 + i];
        }
        return o;
    }

    /** The feeding layer's spec: the mouth {y, z} and chin {y, z} in the head's frame (geometry_plateosaurus: the Mussaurus' frame); it chews, and
     *  its hands come up toward a high branch as it rears (see pre). */
    /** The mouth at the tip of its longer snout (the arms stay as the Mussaurus' - reaching out with them while reared up jerks). */
    public static final BipedFeedPoser.Spec FEED_SPEC = new BipedFeedPoser.Spec(-0.75F, -15.0F, 2.0F, -15.0F, true, 0.0F);
}
