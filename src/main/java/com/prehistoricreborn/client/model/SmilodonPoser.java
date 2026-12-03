package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Smilodon's own poses, layered over the shared QUADRUPED rig's animation (SmilodonModel is generated from
 * QuadrupedModel.java.tpl, which was made for the plant-eaters; this runs after its setupAnim - see
 * SmilodonRenderer.Posed and the anim harness's SmiloHarness). A cat moves like no ceratopsian:
 * <ul>
 *   <li><b>The stalking crouch</b> (IndominusAnimState#stalk: stalking, or lying in wait in cover): the body sinks
 *       low on folded legs - the feet stay planted (two-bone IK on each leg) - the shoulder blades ride up, the head is
 *       held low and level, the ears go flat and the stubby tail is pressed down.</li>
 *   <li><b>The pounce</b> (POUNCE): it gathers itself, then launches - the hind legs drive back, the fore legs reach
 *       out with the paws spread, the jaws gape - and comes down fore paws first.</li>
 *   <li><b>The pin</b> (IndominusAnimState#hold: it has wrestled its prey down): the massive fore legs reach forward
 *       and clamp down on it, the body pressed low behind them, the hind legs braced, and the head drives down again
 *       and again with the jaws gaping - the sabre stab to the throat.</li>
 *   <li><b>The sabre gape</b>: the bite and the roar open the jaws much wider than the template lets a plant-eater's
 *       (a Smilodon's gaped about 110 degrees to clear its sabres), and the bite ends in a downward stab of the head
 *       and neck; the claw swipe is a real cuff of one fore paw, raised and swung in.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness tests it against the real model.
 */
public final class SmilodonPoser {
    /** How far the body sinks in the full crouch (model units), and in the pin. */
    private static final float CROUCH_DROP = 7.0F, PIN_DROP = 4.0F;

    private final SmilodonModel<?> m;
    /** Rest lengths of the leg segments (hip-knee / knee-ankle, shoulder-elbow / elbow-wrist). */
    private final float hind1, hind2, fore1, fore2;

    public SmilodonPoser(SmilodonModel<?> m) {
        this.m = m;
        this.hind1 = (float) Math.hypot(m.leftShin.y, m.leftShin.z);
        this.hind2 = (float) Math.hypot(m.leftMeta.y, m.leftMeta.z);
        this.fore1 = (float) Math.hypot(m.leftForearm.y, m.leftForearm.z);
        this.fore2 = (float) Math.hypot(m.leftHand.y, m.leftHand.z);
    }

    /**
     * @param a    the animal's animation state
     * @param pt   partial tick
     * @param age  ageInTicks (for the stabbing rhythm of the pin)
     * @param life 1 alive .. 0 dead (the death collapse owns the body)
     */
    public void pose(IndominusAnimState a, float pt, float age, float life) {
        if (life <= 0.0F) return;
        float crouch = IndominusAnimState.smooth(Mth.clamp(a.stalk.get(pt), 0.0F, 1.0F)) * life;
        float pin = IndominusAnimState.smooth(Mth.clamp(a.hold.get(pt), 0.0F, 1.0F)) * life;
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        crouch *= 1.0F - swim;
        pin *= 1.0F - swim;
        if (crouch > 0.0F) this.crouch(crouch);
        if (pin > 0.0F) this.pin(pin, age);
        float t;
        if ((t = a.action(IndominusAction.POUNCE, pt)) >= 0.0F) this.pounce(t, life);
        if ((t = a.action(IndominusAction.BITE, pt)) >= 0.0F) this.stab(t, life);
        if ((t = a.action(IndominusAction.ROAR, pt)) >= 0.0F) {
            float hold = env(t, 0.25F, 0.25F) * IndominusAnimState.sstep(0.12F, 0.22F, t) * life;
            this.m.jaw.xRot += 0.55F * hold;                 // the full sabre gape
            this.m.head.xRot -= 0.12F * hold;
        }
        if ((t = a.action(IndominusAction.CLAW_SWIPE, pt)) >= 0.0F) this.cuff(t, a.actionSide(IndominusAction.CLAW_SWIPE), life);
        this.m.jaw.xRot = Mth.clamp(this.m.jaw.xRot, -0.1F, 1.75F);
    }

    // --------------------------------------------------------------------------------------------- the crouch

    private void crouch(float c) {
        float d = CROUCH_DROP * c;
        this.m.hips.y += d;
        this.m.body.xRot += 0.02F * c;
        this.lower(this.m.leftThigh, this.m.leftShin, this.m.leftMeta, this.hind1, this.hind2, d, true);
        this.lower(this.m.rightThigh, this.m.rightShin, this.m.rightMeta, this.hind1, this.hind2, d, true);
        this.lower(this.m.leftUpperArm, this.m.leftForearm, this.m.leftHand, this.fore1, this.fore2, d, false);
        this.lower(this.m.rightUpperArm, this.m.rightForearm, this.m.rightHand, this.fore1, this.fore2, d, false);
        // the head held low and level, stretched toward the quarry; the tail pressed down
        this.m.neck1.xRot += 0.32F * c;
        this.m.neck2.xRot += 0.05F * c;
        this.m.head.xRot -= 0.2F * c;
        this.m.tail1.xRot -= 0.25F * c;
    }

    // --------------------------------------------------------------------------------------------- the pin

    private void pin(float h, float age) {
        float d = PIN_DROP * h;
        this.m.hips.y += d;
        this.lower(this.m.leftThigh, this.m.leftShin, this.m.leftMeta, this.hind1, this.hind2, d, true);
        this.lower(this.m.rightThigh, this.m.rightShin, this.m.rightMeta, this.hind1, this.hind2, d, true);
        this.m.body.xRot += 0.12F * h;
        // the fore legs reach out and clamp down on the prey
        for (ModelPart ua : new ModelPart[] {this.m.leftUpperArm, this.m.rightUpperArm}) ua.xRot -= 0.85F * h;
        for (ModelPart fa : new ModelPart[] {this.m.leftForearm, this.m.rightForearm}) fa.xRot += 0.15F * h;
        for (ModelPart hd : new ModelPart[] {this.m.leftHand, this.m.rightHand}) hd.xRot += 0.55F * h;
        this.m.leftUpperArm.zRot -= 0.12F * h;
        this.m.rightUpperArm.zRot += 0.12F * h;
        // the hind legs braced wide
        this.m.leftThigh.zRot -= 0.1F * h;
        this.m.rightThigh.zRot += 0.1F * h;
        // the stab: the head driven down at the throat again and again, the jaws gaping
        float beat = 0.5F + 0.5F * Mth.sin(age * 0.35F);
        float stab = beat * beat * beat;
        this.m.neck1.xRot += (0.3F + 0.18F * stab) * h;
        this.m.head.xRot += (0.35F + 0.2F * stab) * h;
        this.m.jaw.xRot += (0.9F - 0.5F * stab) * h;
        this.m.head.yRot += Mth.sin(age * 0.21F) * 0.08F * h;
        this.m.tail1.xRot -= 0.15F * h;
    }

    // --------------------------------------------------------------------------------------------- the pounce

    private void pounce(float t, float life) {
        float load = bell(t, 0.2F, 0.2F) * life;           // gathering itself
        float leap = bell(t, 0.5F, 0.22F) * life;          // in the air
        float land = bell(t, 0.78F, 0.2F) * life;          // coming down fore paws first
        this.m.hips.y += 3.0F * load;
        this.m.body.xRot += 0.08F * load - 0.22F * leap + 0.12F * land;
        for (ModelPart th : new ModelPart[] {this.m.leftThigh, this.m.rightThigh}) th.xRot += -0.35F * load + 0.85F * leap;
        for (ModelPart sh : new ModelPart[] {this.m.leftShin, this.m.rightShin}) sh.xRot += 0.5F * load - 0.45F * leap;
        for (ModelPart mt : new ModelPart[] {this.m.leftMeta, this.m.rightMeta}) mt.xRot += -0.2F * load + 0.5F * leap;
        for (ModelPart ua : new ModelPart[] {this.m.leftUpperArm, this.m.rightUpperArm}) ua.xRot += 0.2F * load - 1.25F * leap - 0.6F * land;
        for (ModelPart fa : new ModelPart[] {this.m.leftForearm, this.m.rightForearm}) fa.xRot += -0.4F * load - 0.2F * leap + 0.2F * land;
        for (ModelPart hd : new ModelPart[] {this.m.leftHand, this.m.rightHand}) hd.xRot += 0.6F * leap;
        this.m.leftUpperArm.zRot -= 0.15F * leap;
        this.m.rightUpperArm.zRot += 0.15F * leap;
        this.m.neck1.xRot += 0.15F * load - 0.1F * leap + 0.15F * land;
        this.m.head.xRot += 0.1F * leap;
        this.m.jaw.xRot += 1.1F * Math.max(leap, land);    // the jaws wide, the sabres bared
        this.m.tail1.xRot += 0.35F * leap;                 // the stubby tail up for balance
    }

    // --------------------------------------------------------------------------------------------- the bite / stab

    private void stab(float t, float life) {
        float open = bell(t, 0.3F, 0.25F) * life;
        float drive = bell(t, 0.55F, 0.15F) * life;
        this.m.jaw.xRot += 0.85F * open + 0.3F * drive;
        this.m.neck1.xRot += 0.2F * drive - 0.08F * open;
        this.m.head.xRot += 0.3F * drive - 0.15F * open;
        this.m.body.xRot += 0.04F * drive;
    }

    // --------------------------------------------------------------------------------------------- the cuff

    private void cuff(float t, int side, float life) {
        float raise = bell(t, 0.35F, 0.3F) * life;
        float swing = bell(t, 0.6F, 0.18F) * life;
        ModelPart ua = side >= 0 ? this.m.leftUpperArm : this.m.rightUpperArm;
        ModelPart fa = side >= 0 ? this.m.leftForearm : this.m.rightForearm;
        ModelPart hd = side >= 0 ? this.m.leftHand : this.m.rightHand;
        float s = side >= 0 ? 1.0F : -1.0F;
        ua.xRot -= 1.1F * raise + 0.4F * swing;
        fa.xRot -= 0.5F * raise - 0.3F * swing;
        hd.xRot += 0.6F * raise;
        ua.zRot -= s * (0.35F * raise - 0.55F * swing);
        this.m.body.zRot += s * 0.06F * raise;
        this.m.head.yRot += s * 0.12F * swing;
    }

    // --------------------------------------------------------------------------------------------- helpers

    /**
     * Folds a leg so its end joint (ankle / wrist) comes up by {@code d} toward the joint it hangs from - the body has
     * sunk by d and the foot stays on the ground - keeping the lowest segment's angle (the sole stays flat).
     */
    private void lower(ModelPart a, ModelPart b, ModelPart end, float l1, float l2, float d, boolean kneeForward) {
        float ra = a.xRot, rb = b.xRot;
        float y = l1 * Mth.cos(ra) + l2 * Mth.cos(ra + rb) - d;
        float z = l1 * Mth.sin(ra) + l2 * Mth.sin(ra + rb);
        float dist = (float) Math.sqrt(y * y + z * z);
        dist = Mth.clamp(dist, Math.abs(l1 - l2) + 0.05F, (l1 + l2) * 0.999F);
        float phi = (float) Math.atan2(z, y);
        float cosA = Mth.clamp((l1 * l1 + dist * dist - l2 * l2) / (2.0F * l1 * dist), -1.0F, 1.0F);
        float alpha = (float) Math.acos(cosA);
        float t1 = kneeForward ? phi - alpha : phi + alpha;
        float ey = l1 * Mth.cos(t1), ez = l1 * Mth.sin(t1);
        float t2 = (float) Math.atan2(z - ez, y - ey) - t1;
        // (eased in over the first quarter of the crouch: the solution may bend the knee the other way from the gallop's
        //  own pose, and a sliver of crouch - one fading out after a leap - must not snap the leg over to it)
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
