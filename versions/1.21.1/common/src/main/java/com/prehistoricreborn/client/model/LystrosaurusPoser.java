package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Lystrosaurus' own layer over the shared quadruped rig (LystrosaurusModel is generated from QuadrupedModel.java.tpl;
 * this runs after its setupAnim - see LystrosaurusRenderer.Posed, and the anim harness LystroHarness). Built from the
 * DimetrodonPoser (its fellow synapsid's sprawl), for a stocky little digger:
 * <ul>
 *   <li><b>The sprawl</b>: the fore legs stand out sideways (the hind legs much less), so their stride swing is scaled up
 *       ({@link #SWING_GAIN_FORE}, {@link #SWING_GAIN_HIND}: calibrated with the harness' foot-slide test).</li>
 *   <li><b>The waddle</b>: the barrel of a body rolls and bends a little from side to side with every stride, the stubby
 *       tail wagging.</li>
 *   <li><b>Lying down</b> (rest, sleep): flat on its belly, the legs spread out to the sides.</li>
 *   <li><b>The den</b> (0..1 from the entity): it sinks down into the burrow it has scraped - only its back and the top of
 *       its head show above the ground, the head resting on its forefeet.</li>
 *   <li><b>Digging</b> (the shared SCRATCH action, and the entity's dig): the head down, the tusks raking the ground, the
 *       fore feet scrabbling in turn.</li>
 *   <li><b>The tusk gape</b> (the shared frill flare, the roar / frill-display / hiss actions): head down and tusks
 *       forward, the jaws agape, up on its legs - a little pig-sized animal making itself big.</li>
 *   <li><b>Petted</b> (0..1 from the entity: its owner scratching it): eyes half closed, the head tipped up into the hand,
 *       a slow tail wag.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class LystrosaurusPoser {
    /** Extra swing of the out-turned upper legs so the feet cover the ground the IK planned. */
    public static final float SWING_GAIN_HIND = 1.04F, SWING_GAIN_FORE = 1.15F;
    /** Strides per animation cycle (the geometry's RIG cadence). */
    private static final float CADENCE = 5.0F;
    private static final float PI = Mth.PI;
    /** How far the legs are spread out sideways when it lies flat (radians). */
    private static final float SPREAD = 0.45F;
    /** How deep it sinks into its den (model units). */
    private static final float DEN_DEPTH = 17.0F;

    private final LystrosaurusModel<?> m;
    private final ModelPart[] tail;
    private final float thighRestL, thighRestR, upperRestL, upperRestR;

    public LystrosaurusPoser(LystrosaurusModel<?> m) {
        this.m = m;
        this.tail = new ModelPart[]{m.tail1, m.tail2, m.tail3, m.tail4};
        // (built with the freshly baked model: its parts are still in their rest pose)
        this.thighRestL = m.leftThigh.xRot;
        this.thighRestR = m.rightThigh.xRot;
        this.upperRestL = m.leftUpperArm.xRot;
        this.upperRestR = m.rightUpperArm.xRot;
    }

    /**
     * @param a      the animal's animation state
     * @param pt     partial tick
     * @param age    ageInTicks
     * @param dying  0..1 how far into its death (the death collapse is the template's)
     * @param den    0..1 down in its den
     * @param dig    0..1 digging
     * @param petted 0..1 being petted
     */
    public void pose(IndominusAnimState a, float pt, float age, float dying, float den, float dig, float petted) {
        float life = 1.0F - IndominusAnimState.sstep(0.1F, 0.6F, dying);
        float down = Math.max(a.stateWeight(IndominusState.SLEEP, pt), Math.max(a.stateWeight(IndominusState.REST, pt),
                a.stateWeight(IndominusState.NEST, pt)));
        float swim = a.swim.get(pt);
        float step = Math.max(a.move.get(pt), a.turnStep.get(pt)) * life * (1.0F - down) * (1.0F - swim);
        this.sprawl(step);
        float flat = Math.max(down, Mth.clamp(den, 0.0F, 1.0F));
        if (flat > 0.0F) this.lieFlat(flat * life);
        this.waddle(a, pt, step);
        float sc = a.action(IndominusAction.SCRATCH, pt);
        float d = Math.max(Mth.clamp(dig, 0.0F, 1.0F), sc >= 0.0F ? Mth.sin(sc * PI) : 0.0F) * life * (1.0F - down);
        if (d > 0.0F) this.dig(d, age);
        this.display(a, pt, age, life * (1.0F - down) * (1.0F - d));
        if (petted > 0.0F) this.petted(IndominusAnimState.smooth(Mth.clamp(petted, 0.0F, 1.0F)) * life, age);
        if (den > 0.0F) this.den(IndominusAnimState.smooth(Mth.clamp(den, 0.0F, 1.0F)) * life);
    }

    /** The out-turned upper legs swing a little further than the IK planned (see SWING_GAIN). */
    private void sprawl(float step) {
        if (step <= 0.0F) return;
        float kh = (SWING_GAIN_HIND - 1.0F) * step, kf = (SWING_GAIN_FORE - 1.0F) * step;
        this.m.leftThigh.xRot += (this.m.leftThigh.xRot - this.thighRestL) * kh;
        this.m.rightThigh.xRot += (this.m.rightThigh.xRot - this.thighRestR) * kh;
        this.m.leftUpperArm.xRot += (this.m.leftUpperArm.xRot - this.upperRestL) * kf;
        this.m.rightUpperArm.xRot += (this.m.rightUpperArm.xRot - this.upperRestR) * kf;
    }

    /** Lying flat on its belly with its legs spread to the sides (the shared pose folds them under, as an upright animal). */
    private void lieFlat(float d) {
        LystrosaurusModel<?> m = this.m;
        m.leftThigh.xRot += 0.6F * d;
        m.rightThigh.xRot += 0.6F * d;
        m.leftShin.xRot -= 1.2F * d;
        m.rightShin.xRot -= 1.2F * d;
        m.leftMeta.xRot += 0.4F * d;
        m.rightMeta.xRot += 0.4F * d;
        m.leftUpperArm.xRot -= 0.5F * d;
        m.rightUpperArm.xRot -= 0.5F * d;
        m.leftForearm.xRot += 1.4F * d;
        m.rightForearm.xRot += 1.4F * d;
        m.leftHand.xRot -= 0.75F * d;
        m.rightHand.xRot -= 0.75F * d;
        m.leftThigh.zRot -= SPREAD * d;
        m.rightThigh.zRot += SPREAD * d;
        m.leftUpperArm.zRot -= SPREAD * d;
        m.rightUpperArm.zRot += SPREAD * d;
        m.leftForearm.zRot += SPREAD * 0.6F * d;
        m.rightForearm.zRot -= SPREAD * 0.6F * d;
    }

    /** The waddle: the barrel rolls and bends a little with each stride, the stubby tail wags. */
    private void waddle(IndominusAnimState a, float pt, float step) {
        float ph = a.phase(pt) * CADENCE;
        float trot = Math.max(a.trot.get(pt), a.run.get(pt));
        float amp = (0.05F + 0.04F * trot) * step;
        float s = Mth.sin(ph);
        this.m.hips.yRot += 0.4F * amp * s;
        this.m.body.yRot -= 0.8F * amp * s;
        this.m.neck1.yRot += 0.5F * amp * s;                  // the head stays pointed where it is going
        this.m.body.zRot += 0.5F * amp * Mth.cos(ph);         // the roll of a round little body
        for (int i = 0; i < this.tail.length; i++) {
            this.tail[i].yRot += 1.6F * amp * Mth.sin(ph - 0.6F * (i + 1));
        }
    }

    /** Digging: the head down, the tusks and beak raking the ground, the fore feet scrabbling in turn. */
    private void dig(float d, float age) {
        float s = Mth.sin(age * 0.9F);
        this.m.neck1.xRot += 0.28F * d;
        this.m.head.xRot += 0.22F * d + 0.06F * d * Mth.sin(age * 0.9F + 1.0F);
        this.m.leftUpperArm.xRot += 0.35F * d * s;
        this.m.rightUpperArm.xRot -= 0.35F * d * s;
        this.m.leftForearm.xRot -= 0.25F * d * Math.max(0.0F, s);
        this.m.rightForearm.xRot -= 0.25F * d * Math.max(0.0F, -s);
        this.m.hips.y -= 0.8F * d;                            // the rear up a little
        this.m.tail1.xRot -= 0.12F * d;
    }

    /** Down in its den: sunk into the ground, the head resting low, the eyes half closed. */
    private void den(float d) {
        this.m.hips.y += DEN_DEPTH * d;
        this.m.neck1.xRot += 0.12F * d;
        this.m.head.xRot -= 0.05F * d;
        this.m.shutEyes(0.45F * d);
    }

    /** The tusk gape: up on its legs, head down and tusks forward, the jaws agape. */
    private void display(IndominusAnimState a, float pt, float age, float k) {
        float d = IndominusAnimState.smooth(a.frillFlare.get(pt));
        float t;
        if ((t = a.action(IndominusAction.FRILL_DISPLAY, pt)) >= 0.0F) d = Math.max(d, Mth.sin(t * PI));
        if ((t = a.action(IndominusAction.ROAR, pt)) >= 0.0F) d = Math.max(d, 0.8F * Mth.sin(t * PI));
        if ((t = a.action(IndominusAction.HISS, pt)) >= 0.0F) d = Math.max(d, 0.7F * Mth.sin(t * PI));
        d *= k;
        if (d <= 0.0F) return;
        this.m.hips.y -= 2.0F * d;                            // up on straightened legs
        this.m.leftForearm.xRot += 0.08F * d;
        this.m.rightForearm.xRot += 0.08F * d;
        this.m.neck1.xRot += 0.14F * d;                       // head down, the tusks forward
        this.m.head.xRot += 0.1F * d;
        this.m.jaw.xRot += (0.4F + 0.05F * Mth.sin(age * 1.9F)) * d;
        this.m.tail1.xRot -= 0.15F * d;
        this.m.body.zRot += 0.03F * Mth.sin(age * 0.2F) * d;
    }

    /** Petted by its owner: the eyes half closed, the head tipped up into the hand, a slow wag. */
    private void petted(float p, float age) {
        this.m.neck1.xRot -= 0.12F * p;
        this.m.head.xRot -= 0.1F * p;
        this.m.head.zRot += 0.1F * p * Mth.sin(age * 0.15F);
        this.m.shutEyes(0.5F * p);
        this.m.tail1.yRot += 0.25F * p * Mth.sin(age * 0.25F);
    }
}
