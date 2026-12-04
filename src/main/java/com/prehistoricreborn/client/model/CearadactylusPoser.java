package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.flight.SnatchPose;
import net.minecraft.util.Mth;

/**
 * The Cearadactylus' own touches, layered over the shared rig's animation (CearadactylusModel is generated from the
 * shared template; this runs after its setupAnim - see CearadactylusRenderer.Model, and the anim harness):
 * <ul>
 *   <li><b>The skim</b> (its way of fishing): flying low and level over the water, wings held out stiff, the long neck
 *       reaching forward and down and the jaws parted, so the toothed rosette at the tip of the lower jaw slices
 *       through the surface; a quick snap shut and a toss of the head when it catches something.</li>
 *   <li><b>The snatch</b> ({@link SnatchAnimator}, tuned for a fish-grabber): everything it takes - a fish, a frog, a
 *       chick, a rabbit - goes in the rosette of interlocking fangs at the tip of its <b>jaws</b>, never in its feet
 *       (its feet are small and weak); the neck carries it hanging down, straining at each wingbeat.</li>
 *   <li>At a kill it braces on its folded wings and pulls with the fangs at the jaw tip, gulping back each piece.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class CearadactylusPoser {
    private static final SnatchAnimator.Style STYLE =
            new SnatchAnimator.Style(0.6F, 1.05F, 0.95F, 0.9F, 0.0F, SnatchAnimator.Feeding.BRACE, 0.9F, 0.05F, 1.2F, 0.1F, -0.3F);

    private final CearadactylusModel<?> m;
    private final SnatchAnimator snatch;

    public CearadactylusPoser(CearadactylusModel<?> m) {
        this.m = m;
        this.snatch = SnatchAnimator.of(STYLE, m.hips, m.body, m.neck1, m.neck2, m.neck3, m.head, m.jaw, m.throat,
                new net.minecraft.client.model.geom.ModelPart[]{m.tail1, m.tail2, m.tail3},
                m.leftThigh, m.leftShin, m.leftMeta, m.leftFoot, m.leftToe1a, m.rightThigh, m.rightShin, m.rightMeta, m.rightFoot, m.rightToe1a,
                m.leftUpperArm, m.leftForearm, m.leftHand, m.leftWingFinger1, m.rightUpperArm, m.rightForearm, m.rightHand, m.rightWingFinger1);
    }

    /**
     * @param a     the animal's animation state
     * @param pt    partial tick
     * @param sp    its snatch animation state (null: none)
     * @param age   age in ticks
     * @param skim  0..1: how far into the skimming pose it is (smoothed by the entity; only shown in flight)
     * @param snap  0..1: the snap of the jaws on a catch while skimming (1 = just caught, falling back to 0)
     */
    public void pose(IndominusAnimState a, float pt, SnatchPose sp, float age, float skim, float snap) {
        this.snatch.pose(a, sp, pt, age);
        float fly = IndominusAnimState.smooth(Mth.clamp(a.fly.get(pt), 0.0F, 1.0F));
        float k = IndominusAnimState.smooth(Mth.clamp(skim, 0.0F, 1.0F)) * fly;
        if (k > 0.0F) {
            // level and low: the body flattens out, the neck reaches forward and down, the jaws part; the head rides a
            // little up and down with the water's resistance on the lower jaw
            float drag = Mth.sin(age * 0.9F) * 0.035F;
            float s = IndominusAnimState.smooth(Mth.clamp(snap, 0.0F, 1.0F));
            this.m.body.xRot += 0.05F * k;
            this.m.neck1.xRot += 0.08F * k;
            this.m.neck2.xRot += 0.04F * k;
            this.m.head.xRot += (-0.18F + drag) * k - 0.35F * s * k;         // the catch: the head tossed up
            this.m.jaw.xRot += (0.36F - drag) * k * (1.0F - s);               // the jaws open... and snap shut
            // (the wings stay in the rig's glide: held out stiff, no strokes) - the legs trail back
            this.m.leftThigh.xRot += 0.35F * k;
            this.m.rightThigh.xRot += 0.35F * k;
        }
        if (sp == null) return;
        // laden: the neck hangs, straining with the load at each wingbeat; it glances down at the catch now and then
        float carry = IndominusAnimState.smooth(Mth.clamp(sp.carry.get(pt), 0.0F, 1.0F)) * fly;
        if (carry > 0.0F) {
            float look = IndominusAnimState.sstep(-0.3F, 0.6F, Mth.sin(age * 0.05F));
            this.m.neck3.xRot += 0.06F * look * carry;
            this.m.head.xRot += 0.1F * look * carry;
            this.m.head.yRot += Mth.sin(age * 0.037F) * 0.1F * carry;
        }
    }
}
