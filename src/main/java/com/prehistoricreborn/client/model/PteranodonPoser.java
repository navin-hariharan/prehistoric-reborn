package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.flight.SnatchPose;
import net.minecraft.util.Mth;

/**
 * The Pteranodon's own touches, layered over the shared rig's animation (PteranodonModel is generated from the shared
 * template; this runs after its setupAnim - see PteranodonRenderer.Model, and the anim harness): the snatch
 * ({@link SnatchAnimator} with the Pteranodon's tuning - it is the reference the others are tuned against).
 * <ul>
 *   <li>Players and the bigger animals are taken in its <b>feet</b> (Jurassic Park III, Jurassic World): the dive with
 *       the feet thrown forward, the braking flare, the legs hanging down clutching the prey under its body in the
 *       laden flight; small prey goes in the long toothless <b>beak</b>, the neck hanging down.</li>
 *   <li>Laden, it keeps glancing down at what it carries, then ahead again.</li>
 *   <li>At a kill it braces on its folded wings and pulls strips away with the beak, tossing its head back to
 *       swallow - a pelican-like gulp.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class PteranodonPoser {
    private static final SnatchAnimator.Style STYLE =
            new SnatchAnimator.Style(1.0F, 1.0F, 1.0F, 1.0F, 0.0F, SnatchAnimator.Feeding.BRACE, 1.0F, 0.0F, 1.0F, 0.1F, -0.34F);

    private final PteranodonModel<?> m;
    private final SnatchAnimator snatch;

    public PteranodonPoser(PteranodonModel<?> m) {
        this.m = m;
        this.snatch = SnatchAnimator.of(STYLE, m.hips, m.body, m.neck1, m.neck2, m.neck3, m.head, m.jaw, m.throat,
                new net.minecraft.client.model.geom.ModelPart[]{m.tail1, m.tail2, m.tail3},
                m.leftThigh, m.leftShin, m.leftMeta, m.leftFoot, m.leftToe1a, m.rightThigh, m.rightShin, m.rightMeta, m.rightFoot, m.rightToe1a,
                m.leftUpperArm, m.leftForearm, m.leftHand, m.leftWingFinger1, m.rightUpperArm, m.rightForearm, m.rightHand, m.rightWingFinger1);
    }

    /**
     * @param a   the animal's animation state
     * @param pt  partial tick
     * @param sp  its snatch animation state (null: none)
     * @param age age in ticks
     */
    public void pose(IndominusAnimState a, float pt, SnatchPose sp, float age) {
        this.snatch.pose(a, sp, pt, age);
        if (sp == null) return;
        // laden: glances down at its catch, then ahead again (a slow look, out of step with the wingbeat)
        float carry = IndominusAnimState.smooth(Mth.clamp(sp.carry.get(pt), 0.0F, 1.0F)) * IndominusAnimState.smooth(Mth.clamp(a.fly.get(pt), 0.0F, 1.0F));
        if (carry > 0.0F) {
            float look = IndominusAnimState.sstep(-0.3F, 0.6F, Mth.sin(age * 0.045F));
            this.m.neck3.xRot += 0.08F * look * carry;
            this.m.head.xRot += 0.14F * look * carry;
            this.m.head.yRot += Mth.sin(age * 0.031F) * 0.12F * carry;
        }
    }
}
