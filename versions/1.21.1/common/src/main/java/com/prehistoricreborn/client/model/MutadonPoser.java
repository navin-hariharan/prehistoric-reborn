package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.flight.SnatchPose;
import net.minecraft.util.Mth;

/**
 * The Mutadon's own touches, layered over the shared rig's animation (MutadonModel is generated from the shared
 * template; this runs after its setupAnim - see MutadonRenderer.Model, and the anim harness): the snatch
 * ({@link SnatchAnimator}, tuned for the winged raptor).
 * <ul>
 *   <li>It always takes its prey in its <b>feet</b>: the stoop with the sickle-clawed feet thrown far forward, the flare,
 *       the prey clutched under the body, the long tail swinging to balance the weight on each wingbeat.</li>
 *   <li>Laden it snarls down at the struggling prey now and then.</li>
 *   <li>At a kill it feeds like a bird of prey: wings mantled - half spread and drawn forward over the carcass - one
 *       foot pinning it while the toothed jaws tear and the head jerks back; the tail held up for balance.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class MutadonPoser {
    private static final SnatchAnimator.Style STYLE =
            new SnatchAnimator.Style(1.15F, 0.85F, 1.0F, 0.9F, 1.0F, SnatchAnimator.Feeding.MANTLE, 1.0F, 0.0F, 1.0F, 2.8F, 0.0F);

    private final MutadonModel<?> m;
    private final SnatchAnimator snatch;

    public MutadonPoser(MutadonModel<?> m) {
        this.m = m;
        this.snatch = SnatchAnimator.of(STYLE, m.hips, m.body, m.neck1, m.neck2, m.neck3, m.head, m.jaw, m.throat,
                new net.minecraft.client.model.geom.ModelPart[]{m.tail1, m.tail2, m.tail3, m.tail4, m.tail5},
                m.leftThigh, m.leftShin, m.leftMeta, m.leftFoot, m.leftToe1a, m.rightThigh, m.rightShin, m.rightMeta, m.rightFoot, m.rightToe1a,
                m.leftUpperArm, m.leftForearm, m.leftHand, m.leftWingFinger1, m.rightUpperArm, m.rightForearm, m.rightHand, m.rightWingFinger1);
    }

    public void pose(IndominusAnimState a, float pt, SnatchPose sp, float age) {
        this.snatch.pose(a, sp, pt, age);
        if (sp == null) return;
        float fly = IndominusAnimState.smooth(Mth.clamp(a.fly.get(pt), 0.0F, 1.0F));
        float carry = IndominusAnimState.smooth(Mth.clamp(sp.carry.get(pt), 0.0F, 1.0F)) * fly;
        if (carry > 0.0F) {
            // a snarl down at the prey every few seconds (jaws parted, head cocked)
            float snarl = IndominusAnimState.sstep(0.55F, 0.9F, Mth.sin(age * 0.07F));
            this.m.jaw.xRot += 0.35F * snarl * carry;
            this.m.head.xRot += 0.12F * snarl * carry;
            this.m.head.zRot += 0.1F * snarl * carry;
        }
        float feed = IndominusAnimState.smooth(Mth.clamp(sp.feed.get(pt), 0.0F, 1.0F)) * (1.0F - fly);
        if (feed > 0.0F) {
            // the tail up and stiff, balancing the forward lean over the kill
            this.m.tail1.xRot += 0.12F * feed;                          // (+ = up, as the rig's own feeding pose)
            this.m.tail2.xRot += 0.05F * feed;
        }
    }
}
