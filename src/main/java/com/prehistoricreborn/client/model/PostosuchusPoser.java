package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.util.Mth;

/**
 * The Postosuchus' own poses, layered over the shared QUADRUPED rig's animation (PostosuchusModel is generated from
 * QuadrupedModel.java.tpl; see PostosuchusRenderer.Posed and the anim harness's PostoHarness):
 * <ul>
 *   <li><b>Rearing up on its hind legs</b> ({@link #rear}: a facultative biped - Peyer et al. 2008, Weinbaum 2013): the
 *       whole animal pitches up about its hip joints, the hind feet stay planted, the short fore legs come off the
 *       ground and hang in front of the chest, the heavy tail sweeps down to balance it, the neck and the head stay
 *       level. It rears in the threat display, in dominance fights and to look over cover. Baked into the model's REST
 *       pose BEFORE the model animates (as the Megatherium's tripod), so every layer of the template works from it.</li>
 *   <li><b>The threat display</b> (FRILL_DISPLAY, reared): the jaws gape wide, the head thrust up and forward, the
 *       osteoderms bristle, the tail lashes.</li>
 *   <li><b>The roar</b> (ROAR: the territorial / dominance roar): head up and out on the stretched neck, the jaws wide,
 *       the throat pulsing.</li>
 *   <li><b>Grab and shake</b> (GRAB): a lunge of the head, the jaws clamp - and the head and neck THRASH side to side
 *       (crocodilian-style), the body braced; SHAKE while holding prey adds the worrying.</li>
 *   <li><b>The bite</b> (BITE): the serrated teeth driven in - a deeper gape and a hard downward snap.</li>
 *   <li><b>The ambush burst</b> (POUNCE): out of cover - gathered low, then a driving lunge, jaws open.</li>
 *   <li><b>The dominance shove</b> (HEADBUTT, in the fight): the head swung into the rival's neck, jaws open.</li>
 *   <li><b>Scent marking</b> (SCRATCH: Walking with Dinosaurs' territory marking): the tail raised high, the rump
 *       lowered and rubbed side to side against a tree or a rock, the head turned back.</li>
 *   <li><b>The hiss</b> (HISS): head low, jaws open, the scutes up.</li>
 *   <li><b>Panting</b> in the drought heat (the parched flag): the jaws hang open and work, the throat flutters.</li>
 *   <li><b>The stalk / lying in wait</b> (IndominusAnimState#stalk): the body lowered on bent legs - the feet stay
 *       planted (two-bone IK on each leg) - head low and level, tail down.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes beyond the model parts), so the harness tests it against the
 * real model.
 */
public final class PostosuchusPoser {
    /** How far the hips pitch up about the hip joints at full rear (radians), and the chest on top of that. */
    public static final float HIPS_PITCH = 0.72F, BODY_PITCH = 0.2F;
    /** How far the body sinks in the full stalk (model units). */
    private static final float CROUCH_DROP = 5.0F;

    private final PostosuchusModel<?> m;
    private final ModelPart[] tracked;
    private final PartPose[] rest;
    /** The hip joint (the thighs' pivot) in the hips' frame {y, z}. */
    private final float jy, jz;
    /** Rest lengths of the leg segments (hip-knee / knee-ankle, shoulder-elbow / elbow-wrist). */
    private final float hind1, hind2, fore1, fore2;
    /** Last applied rear amount (for the harness). */
    public float lastRear;
    /** The osteoderms of the neck, the back and the tail (the scute parts on each segment, found by name). */
    private final ModelPart[] neckScutes, backScutes, tailScutes;

    public PostosuchusPoser(PostosuchusModel<?> m) {
        this.m = m;
        this.tracked = new ModelPart[] {m.hips, m.body, m.leftThigh, m.rightThigh, m.leftUpperArm, m.rightUpperArm, m.leftForearm,
                m.rightForearm, m.leftHand, m.rightHand, m.tail1, m.tail2, m.neck1, m.head};
        this.rest = new PartPose[this.tracked.length];
        for (int i = 0; i < this.tracked.length; i++) this.rest[i] = this.tracked[i].getInitialPose();
        PartPose thigh = m.leftThigh.getInitialPose();
        this.jy = thigh.y;
        this.jz = thigh.z;
        this.hind1 = (float) Math.hypot(m.leftShin.getInitialPose().y, m.leftShin.getInitialPose().z);
        this.hind2 = (float) Math.hypot(m.leftMeta.getInitialPose().y, m.leftMeta.getInitialPose().z);
        this.fore1 = (float) Math.hypot(m.leftForearm.getInitialPose().y, m.leftForearm.getInitialPose().z);
        this.fore2 = (float) Math.hypot(m.leftHand.getInitialPose().y, m.leftHand.getInitialPose().z);
        this.neckScutes = scutes(new ModelPart[] {m.neck1, m.neck2, m.neck3});
        this.backScutes = scutes(new ModelPart[] {m.body, m.hips});
        this.tailScutes = scutes(new ModelPart[] {m.tail1, m.tail2, m.tail3, m.tail4});
    }

    /** Every osteoderm part (named "scute...") hanging directly on these segments. */
    private static ModelPart[] scutes(ModelPart[] segments) {
        java.util.List<ModelPart> out = new java.util.ArrayList<>();
        String[] rows = {"scuteN1", "scuteN2", "scuteN3", "scuteB", "scuteH", "scuteT1", "scuteT2", "scuteT3", "scuteT4"};
        for (ModelPart seg : segments) {
            for (String row : rows) {
                for (String lr : new String[] {"L", "R"}) {
                    for (int k = 0; k < 12; k++) {
                        if (seg.hasChild(row + lr + k)) out.add(seg.getChild(row + lr + k));
                    }
                }
            }
        }
        return out.toArray(new ModelPart[0]);
    }

    /**
     * The rear amount to draw: the entity's eased rearing (threat, fight, looking over cover) - never while lying down,
     * swimming or dying.
     */
    public static float rearFor(IndominusAnimState a, float pt, float rear, float life) {
        float down = Math.max(Math.max(a.stateWeight(IndominusState.REST, pt), a.stateWeight(IndominusState.SLEEP, pt)),
                a.stateWeight(IndominusState.NEST, pt));
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        return Mth.clamp(rear, 0.0F, 1.0F) * life * (1.0F - down) * (1.0F - swim);
    }

    // --------------------------------------------------------------------------------------------- before: rearing up

    /**
     * BEFORE the model's own animation (its setupAnim): the rear (0..1) baked into the rest pose of the hips, the chest,
     * the legs, the tail, the neck and the head. Always call it (0 puts the rest pose back).
     */
    public void rear(float r) {
        float e = IndominusAnimState.smooth(Mth.clamp(r, 0.0F, 1.0F));
        this.lastRear = e;
        float a = -HIPS_PITCH * e;                                           // nose up (- x rotation)
        // pitch the hips about the hip joint, not their own pivot: the joint (and so the hind feet) stay put
        float c = Mth.cos(a), s = Mth.sin(a);
        float ry = c * this.jy - s * this.jz, rz = s * this.jy + c * this.jz;
        this.set(0, 0.0F, this.jy - ry, this.jz - rz, a);                     // hips
        this.set(1, 0.0F, 0.0F, 0.0F, -BODY_PITCH * e);                       // the chest lifted a little more
        this.set(2, 0.0F, 0.0F, 0.0F, HIPS_PITCH * e);                        // the hind legs stay planted
        this.set(3, 0.0F, 0.0F, 0.0F, HIPS_PITCH * e);
        // the short fore legs off the ground, hanging in front of the chest, the elbows bent
        float up = (HIPS_PITCH + BODY_PITCH) * e;
        this.set(4, 0.0F, 0.0F, 0.0F, 0.5F * up);
        this.set(5, 0.0F, 0.0F, 0.0F, 0.5F * up);
        this.set(6, 0.0F, 0.0F, 0.0F, -0.7F * e);
        this.set(7, 0.0F, 0.0F, 0.0F, -0.7F * e);
        this.set(8, 0.0F, 0.0F, 0.0F, 0.35F * e);
        this.set(9, 0.0F, 0.0F, 0.0F, 0.35F * e);
        // the heavy tail swept down and back to balance it (it never props on it), the neck and the head held level
        this.set(10, 0.0F, 0.0F, 0.0F, 0.42F * e);
        this.set(11, 0.0F, 0.0F, 0.0F, 0.12F * e);
        this.set(12, 0.0F, 0.0F, 0.0F, 0.55F * up);
        this.set(13, 0.0F, 0.0F, 0.0F, 0.22F * up);
    }

    private void set(int i, float dx, float dy, float dz, float dxRot) {
        PartPose p = this.rest[i];
        this.tracked[i].setInitialPose(PartPose.offsetAndRotation(p.x + dx, p.y + dy, p.z + dz, p.xRot + dxRot, p.yRot, p.zRot));
    }

    // --------------------------------------------------------------------------------------------- after: the actions

    /**
     * AFTER the model's own animation.
     *
     * @param a     the animal's animation state
     * @param pt    partial tick
     * @param age   ageInTicks (the roar's pulse, the panting)
     * @param life  1 alive .. 0 dead (the death collapse owns the body)
     * @param rear  the rear amount drawn this frame (as given to {@link #rear})
     * @param pant  0..1 panting in the drought heat
     */
    public void pose(IndominusAnimState a, float pt, float age, float life, float rear, float pant) {
        if (life <= 0.0F) return;
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        float crouch = IndominusAnimState.smooth(Mth.clamp(a.stalk.get(pt), 0.0F, 1.0F)) * life * (1.0F - swim) * (1.0F - rear);
        if (crouch > 0.0F) this.crouch(crouch);
        float t;
        if ((t = a.action(IndominusAction.FRILL_DISPLAY, pt)) >= 0.0F) this.display(t, age, life);
        if ((t = a.action(IndominusAction.ROAR, pt)) >= 0.0F) this.roar(t, age, life);
        if ((t = a.action(IndominusAction.GRAB, pt)) >= 0.0F) this.grabShake(t, life);
        if ((t = a.action(IndominusAction.SHAKE, pt)) >= 0.0F) this.worry(t, life * Mth.clamp(a.hold.get(pt), 0.0F, 1.0F));
        if ((t = a.action(IndominusAction.BITE, pt)) >= 0.0F) this.bite(t, life);
        if ((t = a.action(IndominusAction.POUNCE, pt)) >= 0.0F) this.burst(t, life);
        if ((t = a.action(IndominusAction.HEADBUTT, pt)) >= 0.0F) this.shove(t, life, a.actionSide(IndominusAction.HEADBUTT));
        if ((t = a.action(IndominusAction.SCRATCH, pt)) >= 0.0F) this.mark(t, life * (1.0F - rear));
        if ((t = a.action(IndominusAction.HISS, pt)) >= 0.0F) this.hiss(t, life);
        if (pant > 0.0F) this.pant(pant * life, age);
        this.m.jaw.xRot = Mth.clamp(this.m.jaw.xRot, -0.1F, 1.15F);
    }

    // --------------------------------------------------------------------------------------------- the stalk

    private void crouch(float c) {
        float d = CROUCH_DROP * c;
        this.m.hips.y += d;
        // (the drop is straight down in the model; each leg folds in its own parent's frame: the hips', and the chest's,
        //  which slopes down to the shoulders)
        float hp = this.m.hips.xRot, bp = this.m.hips.xRot + this.m.body.xRot;
        this.lower(this.m.leftThigh, this.m.leftShin, this.m.leftMeta, this.hind1, this.hind2, d, hp, true);
        this.lower(this.m.rightThigh, this.m.rightShin, this.m.rightMeta, this.hind1, this.hind2, d, hp, true);
        this.lower(this.m.leftUpperArm, this.m.leftForearm, this.m.leftHand, this.fore1, this.fore2, d, bp, false);
        this.lower(this.m.rightUpperArm, this.m.rightForearm, this.m.rightHand, this.fore1, this.fore2, d, bp, false);
        this.m.neck1.xRot += 0.22F * c;
        this.m.head.xRot -= 0.12F * c;
        this.m.tail1.xRot += 0.06F * c;
    }

    // --------------------------------------------------------------------------------------------- the threat display

    private void display(float t, float age, float life) {
        float h = env(t, 0.15F, 0.25F) * life;
        float lash = Mth.sin(age * 0.5F) * h;
        this.m.neck1.xRot -= 0.12F * h;
        this.m.head.xRot -= 0.08F * h;
        this.m.jaw.xRot += 0.85F * h;
        this.m.tail2.yRot += 0.18F * lash;
        this.m.tail4.yRot += 0.12F * lash;
        this.bristle(h);
    }

    /** The osteoderms raised a little off the back (the neck, back and tail rows). */
    private void bristle(float h) {
        for (ModelPart p : this.neckScutes) p.xRot -= 0.25F * h;
        for (ModelPart p : this.backScutes) p.xRot -= 0.2F * h;
        for (ModelPart p : this.tailScutes) p.xRot -= 0.15F * h;
    }

    // --------------------------------------------------------------------------------------------- the roar

    private void roar(float t, float age, float life) {
        float up = env(t, 0.2F, 0.25F) * life;
        float pulse = 0.5F + 0.5F * Mth.sin(age * 1.1F);
        this.m.neck1.xRot -= 0.1F * up;
        this.m.neck2.xRot -= 0.06F * up;
        this.m.head.xRot += 0.05F * up;
        this.m.jaw.xRot += (0.55F + 0.12F * pulse) * up;
        this.m.ribcage.yScale += 0.04F * pulse * up;
        this.m.tail1.xRot -= 0.08F * up;
    }

    // --------------------------------------------------------------------------------------------- grab and shake

    private void grabShake(float t, float life) {
        float open = bell(t, 0.18F, 0.18F) * life;          // the gape as the head lunges
        float clamp = env(Mth.clamp((t - 0.3F) / 0.7F, 0.0F, 1.0F), 0.1F, 0.2F) * (t > 0.3F ? 1.0F : 0.0F) * life;
        float lunge = bell(t, 0.3F, 0.2F) * life;
        float thrash = Mth.sin((t - 0.3F) * 34.0F) * clamp;
        this.m.jaw.xRot += 0.95F * open + 0.05F * clamp;
        this.m.neck1.xRot += 0.18F * lunge + 0.1F * clamp;
        this.m.head.xRot += 0.12F * lunge - 0.05F * open;
        this.m.neck1.yRot += 0.22F * thrash;
        this.m.neck2.yRot += 0.16F * thrash;
        this.m.head.yRot += 0.2F * thrash;
        this.m.head.zRot += 0.18F * thrash;
        this.m.body.zRot -= 0.03F * thrash;
        this.m.tail2.yRot -= 0.12F * thrash;
    }

    /** SHAKE while holding prey: the head worried from side to side on top of the template's shake. */
    private void worry(float t, float hold) {
        if (hold <= 0.0F) return;
        float e = env(t, 0.1F, 0.2F) * hold;
        float s = Mth.sin(t * 40.0F) * e;
        this.m.neck2.yRot += 0.15F * s;
        this.m.head.zRot += 0.2F * s;
        this.m.jaw.xRot += 0.05F * e;
    }

    // --------------------------------------------------------------------------------------------- the bite

    private void bite(float t, float life) {
        float open = bell(t, 0.3F, 0.25F) * life;
        float snap = bell(t, 0.6F, 0.16F) * life;
        this.m.jaw.xRot += 0.45F * open - 0.08F * snap;
        this.m.head.xRot += 0.2F * snap - 0.1F * open;
        this.m.neck1.xRot += 0.1F * snap;
    }

    // --------------------------------------------------------------------------------------------- the ambush burst

    private void burst(float t, float life) {
        float load = bell(t, 0.18F, 0.18F) * life;
        float drive = bell(t, 0.5F, 0.25F) * life;
        this.m.body.xRot += 0.05F * load - 0.06F * drive;
        for (ModelPart th : new ModelPart[] {this.m.leftThigh, this.m.rightThigh}) th.xRot += -0.2F * load + 0.45F * drive;
        for (ModelPart sh : new ModelPart[] {this.m.leftShin, this.m.rightShin}) sh.xRot += 0.3F * load - 0.25F * drive;
        for (ModelPart ua : new ModelPart[] {this.m.leftUpperArm, this.m.rightUpperArm}) ua.xRot -= 0.55F * drive;
        for (ModelPart fa : new ModelPart[] {this.m.leftForearm, this.m.rightForearm}) fa.xRot -= 0.2F * drive;
        this.m.neck1.xRot += 0.15F * load + 0.12F * drive;
        this.m.head.xRot -= 0.08F * drive;
        this.m.jaw.xRot += 0.8F * drive;
        this.m.tail1.xRot -= 0.1F * drive;
    }

    // --------------------------------------------------------------------------------------------- the dominance shove

    private void shove(float t, float life, int side) {
        float wind = bell(t, 0.25F, 0.2F) * life;
        float hit = bell(t, 0.5F, 0.15F) * life;
        float s = side == 0 ? 1.0F : side;
        this.m.neck1.yRot += s * (-0.2F * wind + 0.35F * hit);
        this.m.neck2.yRot += s * 0.15F * hit;
        this.m.head.zRot += s * 0.2F * hit;
        this.m.jaw.xRot += 0.5F * wind + 0.2F * hit;
        this.m.body.zRot += s * 0.05F * hit;
    }

    // --------------------------------------------------------------------------------------------- scent marking

    private void mark(float t, float life) {
        float h = env(t, 0.15F, 0.2F) * life;
        float rub = Mth.sin(t * 18.0F) * h;
        // the rump lowered on bent hind legs (the feet stay put: IK), the tail raised high
        float d = 3.0F * h;
        this.m.hips.y += d;
        float hp = this.m.hips.xRot, bp = this.m.hips.xRot + this.m.body.xRot;
        this.lower(this.m.leftThigh, this.m.leftShin, this.m.leftMeta, this.hind1, this.hind2, d, hp, true);
        this.lower(this.m.rightThigh, this.m.rightShin, this.m.rightMeta, this.hind1, this.hind2, d, hp, true);
        this.lower(this.m.leftUpperArm, this.m.leftForearm, this.m.leftHand, this.fore1, this.fore2, d, bp, false);
        this.lower(this.m.rightUpperArm, this.m.rightForearm, this.m.rightHand, this.fore1, this.fore2, d, bp, false);
        // (the rub is in the tail and the root of it: the hips stay square over the planted feet)
        this.m.tail1.xRot -= 0.45F * h;
        this.m.tail2.xRot -= 0.12F * h;
        this.m.tail1.yRot += 0.16F * rub;
        this.m.tail2.yRot += 0.1F * rub;
        // the head turned back over the shoulder, sniffing the mark
        this.m.neck1.yRot += 0.3F * h;
        this.m.neck2.yRot += 0.25F * h;
        this.m.head.xRot += 0.15F * h;
    }

    // --------------------------------------------------------------------------------------------- the hiss

    private void hiss(float t, float life) {
        float h = env(t, 0.2F, 0.3F) * life;
        this.m.neck1.xRot += 0.18F * h;
        this.m.head.xRot -= 0.15F * h;
        this.m.jaw.xRot += 0.5F * h;
        this.bristle(h * 0.7F);
    }

    // --------------------------------------------------------------------------------------------- panting in the heat

    private void pant(float p, float age) {
        float w = 0.5F + 0.5F * Mth.sin(age * 0.9F);
        this.m.jaw.xRot += (0.18F + 0.1F * w) * p;
        this.m.ribcage.yScale += 0.03F * w * p;
        this.m.head.xRot += 0.06F * p;
    }

    // --------------------------------------------------------------------------------------------- helpers

    /**
     * Folds a leg so its end joint (ankle / wrist) comes up by {@code d} toward the joint it hangs from - the body has
     * sunk by d (straight down in the model; {@code parentPitch} is the pitch of the part the leg hangs from) and the
     * foot stays on the ground - keeping the lowest segment's angle (the sole stays flat).
     */
    private void lower(ModelPart a, ModelPart b, ModelPart end, float l1, float l2, float d, float parentPitch, boolean kneeForward) {
        float ra = a.xRot, rb = b.xRot;
        // the model-space drop (0, d, 0) in the parent's frame (pitched by parentPitch)
        float dy = d * Mth.cos(parentPitch), dz = -d * Mth.sin(parentPitch);
        float y = l1 * Mth.cos(ra) + l2 * Mth.cos(ra + rb) - dy;
        float z = l1 * Mth.sin(ra) + l2 * Mth.sin(ra + rb) - dz;
        float dist = (float) Math.sqrt(y * y + z * z);
        dist = Mth.clamp(dist, Math.abs(l1 - l2) + 0.05F, (l1 + l2) * 0.999F);
        float phi = (float) Math.atan2(z, y);
        float cosA = Mth.clamp((l1 * l1 + dist * dist - l2 * l2) / (2.0F * l1 * dist), -1.0F, 1.0F);
        float alpha = (float) Math.acos(cosA);
        float t1 = kneeForward ? phi - alpha : phi + alpha;
        float ey = l1 * Mth.cos(t1), ez = l1 * Mth.sin(t1);
        float t2 = (float) Math.atan2(z - ez, y - ey) - t1;
        // (eased in over the first quarter of the drop: a sliver of crouch must not snap the leg over)
        float w = Math.min(1.0F, Math.abs(d) / (CROUCH_DROP * 0.25F));
        float n1 = ra + (t1 - ra) * w, n2 = rb + (t2 - rb) * w;
        a.xRot = n1;
        b.xRot = n2;
        end.xRot -= (n1 + n2) - (ra + rb);
    }

    private static float bell(float t, float c, float hw) {
        float d = (t - c) / hw;
        if (d <= -1.0F || d >= 1.0F) return 0.0F;
        float k = 1.0F - d * d;
        return k * k;
    }

    private static float env(float t, float in, float out) {
        return IndominusAnimState.smooth(t / in) * (1.0F - IndominusAnimState.smooth((t - (1.0F - out)) / out));
    }
}
