package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.herbivore.FeedingPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.util.Mth;

/**
 * The giant ground sloth's own poses on the shared QUADRUPED rig (MegatheriumModel is generated from
 * QuadrupedModel.java.tpl; see MegatheriumRenderer.Posed and the anim harness's MegatheriumHarness):
 * <ul>
 *   <li><b>Rearing up on the tripod</b> ({@link #rear}): the whole animal pitches up about its hip joints onto its hind
 *       legs - the hind feet stay exactly where they stood - the chest lifted higher still, the thick tail brought down
 *       flat onto the ground behind as the third leg of the tripod, the neck and head held level, the fore limbs
 *       lifted off the ground in front of the chest. It rears to THREATEN (the entity's eased rear amount) and to BROWSE:
 *       a plant above the reach of its neck raises it as far as it needs (the plant's height, {@link #browseRear}); and
 *       every claw blow is struck from up there (it heaves itself up as the blow starts). The
 *       rearing is baked into the model's REST pose before the model animates, so every layer of the template works
 *       from the reared stance - the feeding layer puts the mouth on the high branch from up there.</li>
 *   <li><b>The claws</b> ({@link #pose}): walking, the three great fore claws are folded in, tucked under the raised
 *       inner side of the fist (it walks on its knuckles); reared up, displaying or striking they UNFOLD - swung
 *       forward and hooked down.</li>
 *   <li><b>The display</b> (the threat state, FRILL_DISPLAY): reared, the fore limbs spread wide and raised, claws out,
 *       the head up, the mouth open on the bellow.</li>
 *   <li><b>The swipe</b> (CLAW_SWIPE): one fore limb drawn back and out, then swung in across the front, the body
 *       twisting behind it; <b>the stab</b> (POUNCE): both arms raised high, then brought down together; <b>the branch
 *       pull</b> (GRAB): one arm reaching up, the claws hooking a branch and dragging it down to the lip.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes beyond the model parts), so the harness tests it against the
 * real model.
 */
public final class MegatheriumPoser {
    /** How far the hips pitch up about the hip joints at full rear (radians), and the chest on top of that. */
    public static final float HIPS_PITCH = 0.8F, BODY_PITCH = 0.36F;
    /** Rearing to browse: a plant this high (model units above the feet) starts it, this high takes it all the way. */
    public static final float REAR_FROM = 22.0F, REAR_FULL = 62.0F;

    private final MegatheriumModel<?> m;
    private final ModelPart[] tracked;
    private final PartPose[] rest;
    private final ModelPart[] claws;
    /** The rest yaw of each claw (folded in) - and the side it is on (+1 left). */
    private final float[] clawSide;
    /** The hip joint (the thighs' pivot) in the hips' frame {y, z}. */
    private final float jy, jz;
    /** Last applied rear amount (for the harness). */
    public float lastRear;

    public MegatheriumPoser(MegatheriumModel<?> m) {
        this.m = m;
        this.tracked = new ModelPart[] {m.hips, m.body, m.leftThigh, m.rightThigh, m.leftUpperArm, m.rightUpperArm, m.leftForearm,
                m.rightForearm, m.leftHand, m.rightHand, m.tail1, m.tail2, m.neck1, m.head};
        this.rest = new PartPose[this.tracked.length];
        for (int i = 0; i < this.tracked.length; i++) this.rest[i] = this.tracked[i].getInitialPose();
        this.claws = new ModelPart[] {m.leftFinger0, m.leftFinger1, m.leftFinger2, m.rightFinger0, m.rightFinger1, m.rightFinger2};
        this.clawSide = new float[] {1.0F, 1.0F, 1.0F, -1.0F, -1.0F, -1.0F};
        PartPose thigh = m.leftThigh.getInitialPose();
        this.jy = thigh.y;
        this.jz = thigh.z;
    }

    /**
     * How far it rears to reach a plant (0..1): from the plant's height in the model frame (y down, the ground at 24),
     * weighted by how far it is aiming at it.
     */
    public static float browseRear(float feedAim, float plantY) {
        float h = 24.0F - plantY;
        return IndominusAnimState.smooth(Mth.clamp((h - REAR_FROM) / (REAR_FULL - REAR_FROM), 0.0F, 1.0F)) * Mth.clamp(feedAim, 0.0F, 1.0F);
    }

    /**
     * The rear amount to draw: the larger of the display / fight rearing (the entity's eased value) and the browsing
     * rear for the plant it is aiming at - never while lying down, swimming or dying.
     */
    public static float rearFor(FeedingPose fp, IndominusAnimState a, float pt, float display, float life, float[] tmp) {
        float browse = fp.feedTarget(pt, tmp) ? browseRear(fp.feedAim(pt), tmp[1]) : 0.0F;
        // a claw blow always comes from up on the tripod: it heaves itself up as the blow starts, and settles after
        float t, blow = 0.0F;
        if ((t = a.action(IndominusAction.CLAW_SWIPE, pt)) >= 0.0F) blow = Math.max(blow, env(t, 0.3F, 0.25F));
        if ((t = a.action(IndominusAction.POUNCE, pt)) >= 0.0F) blow = Math.max(blow, env(t, 0.3F, 0.25F));
        if ((t = a.action(IndominusAction.GRAB, pt)) >= 0.0F) blow = Math.max(blow, 0.6F * env(t, 0.25F, 0.25F));
        display = Math.max(display, blow);
        float down = Math.max(Math.max(a.stateWeight(IndominusState.REST, pt), a.stateWeight(IndominusState.SLEEP, pt)),
                a.stateWeight(IndominusState.NEST, pt));
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        return Mth.clamp(Math.max(display, browse), 0.0F, 1.0F) * life * (1.0F - down) * (1.0F - swim);
    }

    // --------------------------------------------------------------------------------------------- before: the tripod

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
        this.set(1, 0.0F, 0.0F, 0.0F, -BODY_PITCH * e);                       // the chest lifted higher still
        this.set(2, 0.0F, 0.0F, 0.0F, HIPS_PITCH * e);                        // the hind legs stay planted
        this.set(3, 0.0F, 0.0F, 0.0F, HIPS_PITCH * e);
        // the fore limbs off the ground, hanging in front of the chest, the elbows bent
        float up = (HIPS_PITCH + BODY_PITCH) * e;
        this.set(4, 0.0F, 0.0F, 0.0F, 0.55F * up);
        this.set(5, 0.0F, 0.0F, 0.0F, 0.55F * up);
        this.set(6, 0.0F, 0.0F, 0.0F, -0.55F * e);
        this.set(7, 0.0F, 0.0F, 0.0F, -0.55F * e);
        this.set(8, 0.0F, 0.0F, 0.0F, -0.2F * e);
        this.set(9, 0.0F, 0.0F, 0.0F, -0.2F * e);
        // the tail down flat on the ground behind (+ lifts a tail that points back: the hips' pitch swung it down)
        this.set(10, 0.0F, 0.0F, 0.0F, 0.58F * e);
        this.set(11, 0.0F, 0.0F, 0.0F, 0.14F * e);
        // the neck and the head held level, looking ahead
        this.set(12, 0.0F, 0.0F, 0.0F, 0.62F * up);
        this.set(13, 0.0F, 0.0F, 0.0F, 0.28F * up);
    }

    private void set(int i, float dx, float dy, float dz, float dxRot) {
        PartPose p = this.rest[i];
        this.tracked[i].setInitialPose(PartPose.offsetAndRotation(p.x + dx, p.y + dy, p.z + dz, p.xRot + dxRot, p.yRot, p.zRot));
    }

    // --------------------------------------------------------------------------------------------- after: claws & actions

    /**
     * AFTER the model's own animation.
     *
     * @param a    the animal's animation state
     * @param pt   partial tick
     * @param age  ageInTicks
     * @param life 1 alive .. 0 dead
     * @param rear the rear amount drawn this frame (as given to {@link #rear})
     */
    public void pose(IndominusAnimState a, float pt, float age, float life, float rear) {
        if (life <= 0.0F) return;
        float e = IndominusAnimState.smooth(Mth.clamp(rear, 0.0F, 1.0F));
        float threat = a.stateWeight(IndominusState.THREAT, pt) * e;
        float t;
        float display = 0.0F, swipe = 0.0F, stab = 0.0F, grab = 0.0F;
        if ((t = a.action(IndominusAction.FRILL_DISPLAY, pt)) >= 0.0F) display = env(t, 0.2F, 0.25F) * life;
        display = Math.max(display, threat);
        // ---- the display: reared, arms spread wide and raised, claws out, head up, the mouth open
        if (display > 0.0F) {
            float d = display;
            float sway = Mth.sin(age * 0.18F) * 0.05F * d;
            this.m.leftUpperArm.xRot -= 0.75F * d;
            this.m.rightUpperArm.xRot -= 0.75F * d;
            this.m.leftUpperArm.zRot -= 0.55F * d + sway;
            this.m.rightUpperArm.zRot += 0.55F * d - sway;
            this.m.leftForearm.xRot -= 0.25F * d;
            this.m.rightForearm.xRot -= 0.25F * d;
            this.m.leftHand.zRot += 0.3F * d;
            this.m.rightHand.zRot -= 0.3F * d;
            this.m.head.xRot -= 0.2F * d;
            this.m.jaw.xRot += 0.35F * d * (0.85F + 0.15F * Mth.sin(age * 0.9F));
        }
        // ---- the swipe: one limb drawn back and out, then swung in across the front
        if ((t = a.action(IndominusAction.CLAW_SWIPE, pt)) >= 0.0F) {
            int side = a.actionSide(IndominusAction.CLAW_SWIPE);
            float wind = bell(t, 0.3F, 0.26F) * life;
            float strike = bell(t, 0.58F, 0.16F) * life;
            swipe = Math.max(wind, strike);
            float sd = side >= 0 ? 1.0F : -1.0F;
            ModelPart ua = side >= 0 ? this.m.leftUpperArm : this.m.rightUpperArm;
            ModelPart fa = side >= 0 ? this.m.leftForearm : this.m.rightForearm;
            ua.xRot -= 1.35F * wind + 1.0F * strike;
            ua.zRot -= sd * (0.75F * wind - 0.55F * strike);
            ua.yRot += sd * 0.45F * strike;
            fa.xRot -= 0.45F * wind - 0.25F * strike;
            this.m.body.yRot += sd * (0.1F * wind - 0.16F * strike);
            this.m.body.zRot += sd * 0.05F * wind;
            this.m.head.yRot -= sd * 0.15F * strike;
        }
        // ---- the stab: both arms raised high, then brought down together, the chest driven forward
        if ((t = a.action(IndominusAction.POUNCE, pt)) >= 0.0F) {
            float raise = bell(t, 0.3F, 0.25F) * life;
            float strike = bell(t, 0.6F, 0.14F) * life;
            stab = Math.max(raise, strike);
            for (ModelPart ua : new ModelPart[] {this.m.leftUpperArm, this.m.rightUpperArm}) ua.xRot -= 1.9F * raise + 0.5F * strike;
            for (ModelPart fa : new ModelPart[] {this.m.leftForearm, this.m.rightForearm}) fa.xRot -= 0.5F * raise - 0.35F * strike;
            this.m.leftUpperArm.zRot -= 0.18F * raise;
            this.m.rightUpperArm.zRot += 0.18F * raise;
            this.m.body.xRot += -0.1F * raise + 0.28F * strike;
            this.m.neck1.xRot += 0.1F * strike;
            this.m.jaw.xRot += 0.45F * Math.max(raise, strike);
        }
        // ---- the branch pull: one arm up, the claws hooking the branch, dragged down to the lip
        if ((t = a.action(IndominusAction.GRAB, pt)) >= 0.0F) {
            int side = a.actionSide(IndominusAction.GRAB);
            float reach = bell(t, 0.35F, 0.28F) * life;
            float pull = bell(t, 0.7F, 0.2F) * life;
            grab = Math.max(reach, pull);
            ModelPart ua = side >= 0 ? this.m.leftUpperArm : this.m.rightUpperArm;
            ModelPart fa = side >= 0 ? this.m.leftForearm : this.m.rightForearm;
            ua.xRot -= 2.0F * reach + 0.9F * pull;
            fa.xRot -= 0.2F * reach - 0.6F * pull;
            this.m.head.xRot -= 0.15F * reach;
            this.m.jaw.xRot += 0.25F * pull;
        }
        // ---- the claws: folded in walking; unfolded - swung forward and hooked down - reared up (every blow is struck
        // reared: rearFor), displaying, or reaching with them
        float out = Math.max(Math.max(e, display), 0.5F * Math.max(Math.max(swipe, stab), grab));
        out = IndominusAnimState.smooth(Mth.clamp(out, 0.0F, 1.0F)) * life;
        if (out > 0.0F) {
            for (int i = 0; i < this.claws.length; i++) {
                ModelPart c = this.claws[i];
                float sd = this.clawSide[i];
                float k = (i % 3) - 1.0F;                                    // -1, 0, 1 across the hand
                c.yRot = Mth.lerp(out, c.yRot, sd * (0.1F + 0.18F * k));
                c.xRot += 0.75F * out;
                c.zRot += sd * 0.1F * k * out;
            }
        }
        this.m.jaw.xRot = Mth.clamp(this.m.jaw.xRot, -0.1F, 0.95F);
    }

    // --------------------------------------------------------------------------------------------- helpers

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
