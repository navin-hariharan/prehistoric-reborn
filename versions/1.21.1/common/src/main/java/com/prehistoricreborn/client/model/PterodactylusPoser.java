package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.flight.SnatchPose;
import net.minecraft.util.Mth;

/**
 * The Pterodactylus' own touches, layered over the shared rig's animation (PterodactylusModel is generated from the shared
 * template; this runs after its setupAnim - see PterodactylusRenderer.Model, and the anim harness): the snatch
 * ({@link SnatchAnimator}, the Dimorphodon's style - fish and small prey in its long jaws), and its perch on its owner's
 * shoulder: crouched low on its folded wings, the long neck drawn up in an S, the head turning to look about (the
 * scout), now and then a little shuffle of the wings.
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class PterodactylusPoser {
    private static final SnatchAnimator.Style STYLE =
            new SnatchAnimator.Style(1.0F, 1.1F, 1.2F, 1.0F, 1.6F, SnatchAnimator.Feeding.BRACE, 0.8F, 0.0F, 1.0F, 0.6F, -0.02F);

    private final PterodactylusModel<?> m;
    private final SnatchAnimator snatch;

    public PterodactylusPoser(PterodactylusModel<?> m) {
        this.m = m;
        this.snatch = SnatchAnimator.of(STYLE, m.hips, m.body, m.neck1, m.neck2, m.neck3, m.head, m.jaw, m.throat,
                new net.minecraft.client.model.geom.ModelPart[]{m.tail1, m.tail2, m.tail3, m.tail4, m.tail5, m.tail6},
                m.leftThigh, m.leftShin, m.leftMeta, m.leftFoot, m.leftToe1a, m.rightThigh, m.rightShin, m.rightMeta, m.rightFoot, m.rightToe1a,
                m.leftUpperArm, m.leftForearm, m.leftHand, m.leftWingFinger1, m.rightUpperArm, m.rightForearm, m.rightHand, m.rightWingFinger1);
    }

    /**
     * Perched on its owner's shoulder.
     *
     * @param perch 0..1 (eased in by the renderer)
     * @param look  -1..1, which way it is looking (the scout)
     * @param age   ticks
     */
    public void perch(float perch, float look, float age) {
        float k = IndominusAnimState.smooth(Mth.clamp(perch, 0.0F, 1.0F));
        if (k <= 0.0F) return;
        this.m.hips.y += 3.0F * k;                                     // crouched low, gripping
        this.m.body.xRot -= 0.12F * k;
        this.m.neck1.xRot -= 0.35F * k;                                // the neck drawn up in an S
        this.m.neck3.xRot += 0.25F * k;
        this.m.head.xRot += 0.12F * k;
        this.m.head.yRot += look * 0.6F * k;
        this.m.neck3.yRot += look * 0.25F * k;
        float shuffle = Mth.sin(age * 0.11F);
        if (shuffle > 0.97F) {                                         // now and then it resettles its wings
            float w = (shuffle - 0.97F) / 0.03F * 0.12F * k;
            this.m.leftUpperArm.zRot -= w;
            this.m.rightUpperArm.zRot += w;
        }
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
