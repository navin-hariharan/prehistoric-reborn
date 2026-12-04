package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.flight.SnatchPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Tropeognathus' own touches, layered over the shared rig's animation (TropeognathusModel is generated from the
 * shared template, as the Pteranodon's is; this runs after its setupAnim - see TropeognathusRenderer.Model, and the anim
 * harness).
 * <ul>
 *   <li><b>Skim-fishing</b>: low over the water the neck reaches down and forward, the head pitches down and the jaws
 *       open wide, the lower jaw - its keel - trailing in the water; the head trembles with the drag, the wings held
 *       still and level.</li>
 *   <li><b>The lek display</b>: drawn up on its folded wings, the neck raised, the head tossed up and down with the
 *       jaws clapping, the wings mantled out from the body; a slow sway.</li>
 *   <li><b>The crest slap</b> (a duel at the lek): a hard sideways swing of the neck and head - the keels leading -
 *       and back.</li>
 *   <li><b>The snatch</b> ({@link SnatchAnimator}): small prey in the toothed jaws, the neck hanging down a little;
 *       at a kill it braces on its folded wings and gulps.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class TropeognathusPoser {
    /** Skimming: the neck down, the head pitched down, the jaw open (radians, at full skim). */
    private static final float SKIM_NECK1 = 0.1F, SKIM_NECK3 = 0.0F, SKIM_HEAD = -0.2F, SKIM_JAW = 0.3F;
    /** The display: the neck drawn up, the head raised, the arms lifted out sideways. */
    private static final float SHOW_NECK1 = -0.24F, SHOW_NECK3 = -0.08F, SHOW_HEAD = -0.42F, SHOW_ARM_OUT = 0.18F;

    private static final SnatchAnimator.Style STYLE =
            new SnatchAnimator.Style(0.9F, 0.9F, 1.0F, 0.95F, 0.0F, SnatchAnimator.Feeding.BRACE, 1.0F, -0.1F, 1.1F, 0.05F, -0.3F);

    private final TropeognathusModel<?> m;
    private final SnatchAnimator snatch;

    public TropeognathusPoser(TropeognathusModel<?> m) {
        this.m = m;
        this.snatch = SnatchAnimator.of(STYLE, m.hips, m.body, m.neck1, m.neck2, m.neck3, m.head, m.jaw, m.throat,
                new ModelPart[]{m.tail1, m.tail2, m.tail3},
                m.leftThigh, m.leftShin, m.leftMeta, m.leftFoot, m.leftToe1a, m.rightThigh, m.rightShin, m.rightMeta, m.rightFoot, m.rightToe1a,
                m.leftUpperArm, m.leftForearm, m.leftHand, m.leftWingFinger1, m.rightUpperArm, m.rightForearm, m.rightHand, m.rightWingFinger1);
    }

    /**
     * @param a       the animal's animation state
     * @param pt      partial tick
     * @param display 0..1: the lek display
     * @param slap    0..1: a crest slap (rises fast, falls back)
     * @param side    which way it swings its head in the slap (+1 / -1: fixed per animal, so the rivals' keels meet)
     * @param skim    0..1: skimming the water
     * @param age     age in ticks (for the sways and the clapping)
     * @param sp      its snatch animation state (null: none)
     */
    public void pose(IndominusAnimState a, float pt, float display, float slap, float side, float skim, float age, SnatchPose sp) {
        float fly = IndominusAnimState.smooth(Mth.clamp(a.fly.get(pt), 0.0F, 1.0F));
        float k = IndominusAnimState.smooth(Mth.clamp(skim, 0.0F, 1.0F)) * fly;
        if (k > 0.0F) {
            float drag = Mth.sin(age * 1.7F) * 0.025F * k;               // (the water tugging at the lower jaw)
            this.m.neck1.xRot += SKIM_NECK1 * k;
            this.m.neck3.xRot += SKIM_NECK3 * k;
            this.m.head.xRot += SKIM_HEAD * k + drag;
            this.m.jaw.xRot += SKIM_JAW * k - drag * 1.5F;
            this.m.head.zRot += Mth.sin(age * 0.9F) * 0.02F * k;
        }
        float d = IndominusAnimState.smooth(Mth.clamp(display, 0.0F, 1.0F)) * (1.0F - fly);
        float s = IndominusAnimState.smooth(Mth.clamp(slap, 0.0F, 1.0F)) * (1.0F - fly);
        if (d > 0.0F) {
            float sway = Mth.sin(age * 0.16F) * 0.07F * d;
            float toss = Mth.sin(age * 0.29F);                           // the head tossed up and down
            float clap = Math.max(0.0F, Mth.sin(age * 0.57F));           // the jaws clapping
            this.m.body.xRot -= 0.07F * d;                               // drawn up tall
            this.m.neck1.xRot += SHOW_NECK1 * d;
            this.m.neck3.xRot += SHOW_NECK3 * d;
            this.m.head.xRot += (SHOW_HEAD + 0.16F * toss) * d;
            this.m.jaw.xRot += (0.06F + 0.3F * clap * clap) * d * (1.0F - s);   // (shut for the blow of a slap)
            this.m.neck1.zRot += sway;
            this.m.head.zRot -= sway * 0.5F;
            this.m.leftUpperArm.zRot -= SHOW_ARM_OUT * d;
            this.m.rightUpperArm.zRot += SHOW_ARM_OUT * d;
        }
        if (s > 0.0F) {
            // the swing: neck and head sweep to one side, rolling the keels into the rival's (and the jaw braced shut)
            this.m.neck1.yRot += 0.22F * s * side;
            this.m.neck2.yRot += 0.2F * s * side;
            this.m.neck3.yRot += 0.16F * s * side;
            this.m.head.yRot += 0.24F * s * side;
            this.m.head.zRot += 0.32F * s * side;
            this.m.neck3.xRot += 0.12F * s;                             // (the head comes down level with the rival's)
            this.m.head.xRot += 0.36F * s;
        }
        this.snatch.pose(a, sp, pt, age);
    }
}
