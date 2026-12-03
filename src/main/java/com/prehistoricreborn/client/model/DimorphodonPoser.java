package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.flight.SnatchPose;
import net.minecraft.util.Mth;

/**
 * The Dimorphodon's own touches, layered over the shared rig's animation (DimorphodonModel is generated from the shared
 * template; this runs after its setupAnim - see DimorphodonRenderer.Model, and the anim harness): the snatch
 * ({@link SnatchAnimator}, tuned for the little toothed pterosaur).
 * <ul>
 *   <li>Small prey - a frog, a rabbit, a chick - goes in its big toothed <b>jaws</b>; a cat or a fox, too heavy for
 *       the neck, in its hooked <b>feet</b>.</li>
 *   <li>Weak wings: laden, it beats them in a frantic flurry, the long tail swinging hard with each stroke to keep
 *       it level.</li>
 *   <li>At a kill it crouches and worries at it - quick, jerky bites and shakes of the big head.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class DimorphodonPoser {
    private static final SnatchAnimator.Style STYLE =
            new SnatchAnimator.Style(1.0F, 1.1F, 1.2F, 1.0F, 1.6F, SnatchAnimator.Feeding.BRACE, 0.8F, 0.0F, 1.0F, 0.6F, -0.02F);

    private final DimorphodonModel<?> m;
    private final SnatchAnimator snatch;

    public DimorphodonPoser(DimorphodonModel<?> m) {
        this.m = m;
        this.snatch = SnatchAnimator.of(STYLE, m.hips, m.body, m.neck1, m.neck2, m.neck3, m.head, m.jaw, m.throat,
                new net.minecraft.client.model.geom.ModelPart[]{m.tail1, m.tail2, m.tail3, m.tail4, m.tail5, m.tail6},
                m.leftThigh, m.leftShin, m.leftMeta, m.leftFoot, m.leftToe1a, m.rightThigh, m.rightShin, m.rightMeta, m.rightFoot, m.rightToe1a,
                m.leftUpperArm, m.leftForearm, m.leftHand, m.leftWingFinger1, m.rightUpperArm, m.rightForearm, m.rightHand, m.rightWingFinger1);
    }

    public void pose(IndominusAnimState a, float pt, SnatchPose sp, float age) {
        this.snatch.pose(a, sp, pt, age);
        if (sp == null) return;
        float fly = IndominusAnimState.smooth(Mth.clamp(a.fly.get(pt), 0.0F, 1.0F));
        float carry = IndominusAnimState.smooth(Mth.clamp(sp.carry.get(pt), 0.0F, 1.0F)) * fly;
        if (carry > 0.0F) {
            // the tail vane steering: a quick side-to-side as it fights to keep level
            float steer = Mth.sin(age * 0.6F) * 0.08F * carry;
            this.m.tail2.yRot += steer;
            this.m.tail4.yRot += steer * 1.3F;
        }
        float feed = IndominusAnimState.smooth(Mth.clamp(sp.feed.get(pt), 0.0F, 1.0F)) * (1.0F - fly);
        if (feed > 0.0F) {
            // crouched low over it, worrying at it: small quick jerks of the head between the big pulls
            float worry = Mth.sin(age * 1.3F) * 0.05F * feed;
            this.m.hips.y += 1.2F * feed;
            this.m.head.yRot += worry;
            this.m.neck2.xRot += worry * 0.5F;
        }
    }
}
