package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Dimetrodon's own layer over the shared quadruped rig (DimetrodonModel is generated from QuadrupedModel.java.tpl;
 * this runs after its setupAnim - see DimetrodonRenderer.Posed, and the anim harness DimetroHarness). A SPRAWLING gait:
 * <ul>
 *   <li><b>The sprawl</b>: its upper arms and thighs stand out sideways from the body (the geometry), so swinging them
 *       moves the feet less far than the template's leg IK expects for an upright leg: their stride swing is scaled up
 *       by {@link #SWING_GAIN} (calibrated with the harness' foot-slide test) so the planted feet stay put.</li>
 *   <li><b>The swinging spine</b>: a lizard-like walk - the trunk bends from side to side with every stride, the hips
 *       and the shoulders swinging against each other, the head held steady, a travelling wave down the tail.</li>
 *   <li><b>Warmth</b> (0 cold .. 1 warm, from the entity): a cold animal is sluggish - head low, slow small strides, the
 *       tail dragging; a warm one carries its head and tail up.</li>
 *   <li><b>Basking</b> (in the shared REST pose, flat on its belly): the head raised to the sun, the eyes half closed.</li>
 *   <li><b>The sail display</b> (the shared frill flare, and the roar / frill-display actions): it rises tall on straight
 *       legs, arches its back and tail and gapes, side-on to its rival - the whole sail shown.</li>
 *   <li><b>The stalk</b>: head, neck and tail held low while it creeps up on a quarry that hasn't seen it.</li>
 *   <li><b>A hatchling's sail</b> is low: its spines grow long as it grows up.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class DimetrodonPoser {
    /** Extra swing of the out-turned upper legs (fore and hind) so the feet cover the ground the IK planned. */
    public static final float SWING_GAIN_HIND = 1.15F, SWING_GAIN_FORE = 1.15F;
    /** Strides per animation cycle (the geometry's RIG cadence). */
    private static final float CADENCE = 5.2F;
    private static final float PI = Mth.PI;
    /** How far the legs are spread out sideways when it lies flat (radians). */
    private static final float SPREAD = 0.5F;

    private final DimetrodonModel<?> m;
    private final ModelPart[] tail;
    private final float thighRestL, thighRestR, upperRestL, upperRestR;

    public DimetrodonPoser(DimetrodonModel<?> m) {
        this.m = m;
        this.tail = new ModelPart[]{m.tail1, m.tail2, m.tail3, m.tail4, m.tail5, m.tail6, m.tail7, m.tail8, m.tail9};
        // (built with the freshly baked model: its parts are still in their rest pose)
        this.thighRestL = m.leftThigh.xRot;
        this.thighRestR = m.rightThigh.xRot;
        this.upperRestL = m.leftUpperArm.xRot;
        this.upperRestR = m.rightUpperArm.xRot;
    }

    /**
     * @param a       the animal's animation state
     * @param pt      partial tick
     * @param age     ageInTicks
     * @param baby    a hatchling (a low sail)
     * @param dying   0..1 how far into its death (the death collapse is the template's)
     * @param warmth  0 cold and sluggish .. 1 warmed up
     * @param bask    0..1 basking in the sun
     */
    public void pose(IndominusAnimState a, float pt, float age, boolean baby, float dying, float warmth, float bask) {
        float life = 1.0F - IndominusAnimState.sstep(0.1F, 0.6F, dying);
        float down = Math.max(a.stateWeight(IndominusState.SLEEP, pt), Math.max(a.stateWeight(IndominusState.REST, pt),
                a.stateWeight(IndominusState.NEST, pt)));
        float swim = a.swim.get(pt);
        float step = Math.max(a.move.get(pt), a.turnStep.get(pt)) * life * (1.0F - down) * (1.0F - swim);
        this.sprawl(step);
        if (down > 0.0F) this.lieFlat(down * life);
        this.spine(a, pt, step);
        this.warmth(Mth.clamp(warmth, 0.0F, 1.0F), life * (1.0F - down));
        float stalk = IndominusAnimState.smooth(Mth.clamp(a.stalk.get(pt), 0.0F, 1.0F)) * life * (1.0F - down);
        if (stalk > 0.0F) this.stalk(stalk);
        if (bask > 0.0F) this.bask(IndominusAnimState.smooth(Mth.clamp(bask, 0.0F, 1.0F)) * life, age);
        this.display(a, pt, age, life * (1.0F - down));
        if (baby) {                                           // a hatchling's spines are short
            this.m.sailFront.yScale *= 0.42F;
            this.m.sailRear.yScale *= 0.42F;
        }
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

    /**
     * Lying down (rest, sleep, the nest, basking): the shared pose folds the legs up under the belly, as an upright
     * animal does; a sprawler instead lies flat with its legs spread out to the sides - most of the fold is undone and
     * the upper bones are lifted out level with the belly, the shins and forearms reaching down to the ground beside it.
     */
    private void lieFlat(float d) {
        DimetrodonModel<?> m = this.m;
        m.leftThigh.xRot += 0.7F * d;
        m.rightThigh.xRot += 0.7F * d;
        m.leftShin.xRot -= 1.45F * d;
        m.rightShin.xRot -= 1.45F * d;
        m.leftMeta.xRot += 0.45F * d;
        m.rightMeta.xRot += 0.45F * d;
        m.leftFoot.xRot += 0.3F * d;
        m.rightFoot.xRot += 0.3F * d;
        m.leftUpperArm.xRot -= 0.55F * d;
        m.rightUpperArm.xRot -= 0.55F * d;
        m.leftForearm.xRot += 1.6F * d;
        m.rightForearm.xRot += 1.6F * d;
        m.leftHand.xRot -= 0.85F * d;
        m.rightHand.xRot -= 0.85F * d;
        // spread out: the thighs and upper arms raised out to the sides, the shins and forearms angled back down
        m.leftThigh.zRot -= SPREAD * d;
        m.rightThigh.zRot += SPREAD * d;
        m.leftShin.zRot += SPREAD * 0.6F * d;
        m.rightShin.zRot -= SPREAD * 0.6F * d;
        m.leftUpperArm.zRot -= SPREAD * d;
        m.rightUpperArm.zRot += SPREAD * d;
        m.leftForearm.zRot += SPREAD * 0.6F * d;
        m.rightForearm.zRot -= SPREAD * 0.6F * d;
    }

    /** The lizard's walk: the trunk bends from side to side, the head held steady, a wave down the tail. */
    private void spine(IndominusAnimState a, float pt, float step) {
        float ph = a.phase(pt) * CADENCE;
        float trot = Math.max(a.trot.get(pt), a.run.get(pt));
        float amp = (0.07F + 0.05F * trot) * step;
        float s = Mth.sin(ph);
        this.m.hips.yRot += 0.45F * amp * s;
        this.m.body.yRot -= amp * s;
        this.m.neck1.yRot += 0.6F * amp * s;                  // the head stays pointed where it is going
        this.m.head.yRot += 0.25F * amp * s;
        this.m.body.zRot += 0.15F * amp * Mth.cos(ph);
        // a travelling wave down the tail (swimming, the crocodile's sweep of the whole body: SwimAnimator.Quad)
        float w = amp * 1.1F;
        for (int i = 0; i < this.tail.length; i++) {
            this.tail[i].yRot += w * Mth.sin(ph - 0.55F * (i + 1)) * (0.5F + 0.5F * i / this.tail.length);
        }
    }

    /** Cold: head and tail low, a dull, slow animal; warm: carried higher, alert. */
    private void warmth(float warmth, float k) {
        float cold = (1.0F - warmth) * k;
        this.m.neck1.xRot += 0.10F * cold;
        this.m.head.xRot += 0.06F * cold;
        this.m.tail1.xRot += 0.06F * cold;
        this.m.hips.y += 0.8F * cold;
        float warm = warmth * k;
        this.m.neck1.xRot -= 0.04F * warm;
        this.m.tail1.xRot -= 0.03F * warm;
    }

    /**
     * Stalking (the shared hunt's stalk; it fades in and out with the anim state, so breaking into the chase is a blend):
     * the head and neck held low and level along the ground, the eyes on the quarry, the tail low - a lizard creeping up.
     * Only the neck, head and tail: the legs keep their gait (shortened strides: IndominusAnimState#thighAmp), feet planted.
     */
    private void stalk(float k) {
        this.m.neck1.xRot += 0.16F * k;
        this.m.head.xRot -= 0.10F * k;                        // the snout kept level, looking ahead
        this.m.tail1.xRot += 0.07F * k;
        this.m.tail2.xRot -= 0.03F * k;
    }

    /** Basking (lying on its belly - the shared REST pose - side-on to the sun): the head raised to the light, the eyes
     *  half closed, the tail laid out straight. */
    private void bask(float b, float age) {
        this.m.neck1.xRot -= 0.16F * b;
        this.m.head.xRot -= 0.12F * b + Mth.sin(age * 0.02F) * 0.02F * b;
        this.m.eyelidL.y += 1.1F * b;
        this.m.eyelidR.y += 1.1F * b;
        this.m.tail1.xRot -= 0.1F * b;
    }

    /** The sail display: tall on straight legs, back and tail arched, jaws agape - the whole sail shown side-on. */
    private void display(IndominusAnimState a, float pt, float age, float k) {
        float d = IndominusAnimState.smooth(a.frillFlare.get(pt));
        float t;
        if ((t = a.action(IndominusAction.FRILL_DISPLAY, pt)) >= 0.0F) d = Math.max(d, Mth.sin(t * PI));
        if ((t = a.action(IndominusAction.ROAR, pt)) >= 0.0F) d = Math.max(d, 0.8F * Mth.sin(t * PI));
        d *= k;
        if (d <= 0.0F) return;
        this.m.hips.y -= 2.5F * d;                            // up on straightened legs
        this.m.leftShin.xRot -= 0.12F * d;
        this.m.rightShin.xRot -= 0.12F * d;
        this.m.leftForearm.xRot += 0.1F * d;
        this.m.rightForearm.xRot += 0.1F * d;
        this.m.body.xRot -= 0.05F * d;                        // the back arched, the shoulders high
        this.m.neck1.xRot += 0.1F * d;
        this.m.head.xRot += 0.08F * d;
        this.m.jaw.xRot += (0.35F + 0.05F * Mth.sin(age * 1.7F)) * d;   // the gape: the fangs shown
        this.m.tail1.xRot -= 0.1F * d;                        // the tail lifted and arched
        this.m.tail2.xRot += 0.05F * d;
        this.m.body.zRot += 0.04F * Mth.sin(age * 0.15F) * d; // swaying, the sail rocking toward the rival
    }
}
