package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Hyaenodon's own poses, layered over the shared QUADRUPED rig's animation (HyaenodonModel is generated from
 * QuadrupedModel.java.tpl; this runs after its setupAnim - see HyaenodonRenderer.Posed and the anim harness's
 * HyaenoHarness):
 * <ul>
 *   <li><b>The bone-crushing bite</b> (BITE): the long jaws gape wide, slam shut and BITE DOWN - the head jerks down
 *       and twists in a short shake as the carnassials shear and the bone cracks.</li>
 *   <li><b>The lunge</b> (POUNCE): it gathers itself and springs low and flat - hind legs driving, fore legs reaching,
 *       jaws open - and lands fore feet first.</li>
 *   <li><b>The whoop</b> (ROAR: the pack call): the head thrown up on the stretched neck, the jaws open, the call
 *       pulsing through the throat; the tail lifted.</li>
 *   <li><b>The snarl</b> (SNARL: the squabbles of the pecking order): the head low and turned at the rival, the jaws
 *       half open, the body side-on and braced.</li>
 *   <li><b>The mob display</b> (HISS: going for another hunter's kill): head low, jaws open, the long tail cocked up
 *       like a hyena's - and the forequarters dipped.</li>
 *   <li><b>Tearing at a carcass</b> (TEAR): the jaws clamp and the whole body pulls back against its braced fore legs.</li>
 *   <li><b>The stalk</b> (IndominusAnimState#stalk): the body lowered a little on bent legs (the feet stay planted,
 *       two-bone IK on each leg), head low and level, tail down.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness tests it against the real model.
 */
public final class HyaenodonPoser {
    /** How far the body sinks in the full stalk (model units). */
    private static final float CROUCH_DROP = 3.5F;

    private final HyaenodonModel<?> m;
    /** Rest lengths of the leg segments (hip-knee / knee-ankle, shoulder-elbow / elbow-wrist). */
    private final float hind1, hind2, fore1, fore2;

    public HyaenodonPoser(HyaenodonModel<?> m) {
        this.m = m;
        this.hind1 = (float) Math.hypot(m.leftShin.y, m.leftShin.z);
        this.hind2 = (float) Math.hypot(m.leftMeta.y, m.leftMeta.z);
        this.fore1 = (float) Math.hypot(m.leftForearm.y, m.leftForearm.z);
        this.fore2 = (float) Math.hypot(m.leftHand.y, m.leftHand.z);
    }

    /**
     * @param a    the animal's animation state
     * @param pt   partial tick
     * @param age  ageInTicks (the whoop's pulse)
     * @param life 1 alive .. 0 dead (the death collapse owns the body)
     */
    public void pose(IndominusAnimState a, float pt, float age, float life) {
        if (life <= 0.0F) return;
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        float crouch = IndominusAnimState.smooth(Mth.clamp(a.stalk.get(pt), 0.0F, 1.0F)) * life * (1.0F - swim);
        if (crouch > 0.0F) this.crouch(crouch);
        float t;
        if ((t = a.action(IndominusAction.POUNCE, pt)) >= 0.0F) this.lunge(t, life);
        if ((t = a.action(IndominusAction.BITE, pt)) >= 0.0F) this.crunch(t, life);
        if ((t = a.action(IndominusAction.ROAR, pt)) >= 0.0F) this.whoop(t, age, life);
        if ((t = a.action(IndominusAction.SNARL, pt)) >= 0.0F) this.snarl(t, life);
        if ((t = a.action(IndominusAction.HISS, pt)) >= 0.0F) this.mobDisplay(t, life);
        if ((t = a.action(IndominusAction.TEAR, pt)) >= 0.0F) this.tear(t, life);
        this.m.jaw.xRot = Mth.clamp(this.m.jaw.xRot, -0.1F, 1.2F);
    }

    // --------------------------------------------------------------------------------------------- the stalk

    private void crouch(float c) {
        float d = CROUCH_DROP * c;
        this.m.hips.y += d;
        this.lower(this.m.leftThigh, this.m.leftShin, this.m.leftMeta, this.hind1, this.hind2, d, true);
        this.lower(this.m.rightThigh, this.m.rightShin, this.m.rightMeta, this.hind1, this.hind2, d, true);
        this.lower(this.m.leftUpperArm, this.m.leftForearm, this.m.leftHand, this.fore1, this.fore2, d, false);
        this.lower(this.m.rightUpperArm, this.m.rightForearm, this.m.rightHand, this.fore1, this.fore2, d, false);
        this.m.neck1.xRot += 0.18F * c;
        this.m.head.xRot -= 0.1F * c;
        this.m.tail1.xRot -= 0.15F * c;
    }

    // --------------------------------------------------------------------------------------------- the lunge

    private void lunge(float t, float life) {
        float load = bell(t, 0.18F, 0.18F) * life;          // gathering itself
        float leap = bell(t, 0.48F, 0.22F) * life;          // springing low and flat
        float land = bell(t, 0.78F, 0.2F) * life;           // fore feet first
        this.m.hips.y += 2.0F * load;
        this.m.body.xRot += 0.06F * load - 0.12F * leap + 0.08F * land;
        for (ModelPart th : new ModelPart[] {this.m.leftThigh, this.m.rightThigh}) th.xRot += -0.3F * load + 0.75F * leap;
        for (ModelPart sh : new ModelPart[] {this.m.leftShin, this.m.rightShin}) sh.xRot += 0.4F * load - 0.4F * leap;
        for (ModelPart mt : new ModelPart[] {this.m.leftMeta, this.m.rightMeta}) mt.xRot += -0.15F * load + 0.4F * leap;
        for (ModelPart ua : new ModelPart[] {this.m.leftUpperArm, this.m.rightUpperArm}) ua.xRot += 0.15F * load - 1.0F * leap - 0.45F * land;
        for (ModelPart fa : new ModelPart[] {this.m.leftForearm, this.m.rightForearm}) fa.xRot += -0.3F * load - 0.15F * leap + 0.15F * land;
        for (ModelPart hd : new ModelPart[] {this.m.leftHand, this.m.rightHand}) hd.xRot += 0.45F * leap;
        this.m.neck1.xRot += 0.1F * load + 0.12F * leap;
        this.m.head.xRot -= 0.12F * leap;
        this.m.jaw.xRot += 0.8F * Math.max(leap, land * 0.7F);   // jaws first
        this.m.tail1.xRot += 0.25F * leap;
    }

    // --------------------------------------------------------------------------------------------- the bone-crushing bite

    private void crunch(float t, float life) {
        float open = bell(t, 0.28F, 0.24F) * life;          // the wide gape
        float shut = bell(t, 0.55F, 0.16F) * life;          // slammed shut, biting down
        float shake = bell(t, 0.72F, 0.2F) * life;          // the crushing shake
        this.m.jaw.xRot += 0.85F * open - 0.08F * shut;
        this.m.neck1.xRot += 0.16F * shut - 0.06F * open;
        this.m.head.xRot += 0.22F * shut - 0.18F * open;
        this.m.head.zRot += 0.16F * shake * Mth.sin(t * 40.0F);
        this.m.neck2.yRot += 0.08F * shake * Mth.sin(t * 40.0F + 1.0F);
        this.m.body.xRot += 0.03F * shut;
    }

    // --------------------------------------------------------------------------------------------- the whoop

    private void whoop(float t, float age, float life) {
        float up = env(t, 0.2F, 0.25F) * life;
        float pulse = 0.5F + 0.5F * Mth.sin(age * 0.9F);
        // (the shared rig's bellow already lifts the head: this only adds the whoop's open, pulsing jaws and a
        //  little more lift - the head stays well short of vertical)
        this.m.neck1.xRot -= 0.06F * up;
        this.m.head.xRot += 0.12F * up;
        this.m.jaw.xRot += (0.2F + 0.15F * pulse) * up;
        this.m.tail1.xRot += 0.25F * up;
    }

    // --------------------------------------------------------------------------------------------- the snarl

    private void snarl(float t, float life) {
        float h = env(t, 0.15F, 0.3F) * life;
        float snap = bell(t, 0.45F, 0.12F) * life;
        this.m.neck1.xRot += 0.2F * h;
        this.m.neck1.yRot += 0.22F * h;
        this.m.head.xRot -= 0.1F * h;
        this.m.head.yRot += 0.18F * h;
        this.m.jaw.xRot += 0.35F * h + 0.4F * snap;
        this.m.body.zRot += 0.04F * h;
        this.m.tail1.xRot -= 0.12F * h;
    }

    // --------------------------------------------------------------------------------------------- the mob display

    private void mobDisplay(float t, float life) {
        float h = env(t, 0.2F, 0.3F) * life;
        this.m.neck1.xRot += 0.28F * h;
        this.m.head.xRot -= 0.12F * h;
        this.m.jaw.xRot += 0.45F * h;
        this.m.body.xRot += 0.05F * h;                       // the forequarters dipped
        this.m.tail1.xRot += 0.75F * h;                      // the tail cocked up
        this.m.tail2.xRot += 0.2F * h;
    }

    // --------------------------------------------------------------------------------------------- tearing at a carcass

    private void tear(float t, float life) {
        float pull = bell(t, 0.5F, 0.35F) * life;
        this.m.jaw.xRot -= 0.05F * pull;
        this.m.neck1.xRot -= 0.25F * pull;
        this.m.head.xRot -= 0.15F * pull;
        this.m.head.zRot += 0.1F * pull;
        this.m.body.xRot -= 0.04F * pull;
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
        // (eased in over the first quarter of the crouch: a sliver of crouch must not snap the leg over)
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
