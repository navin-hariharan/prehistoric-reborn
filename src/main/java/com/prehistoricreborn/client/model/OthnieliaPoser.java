package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Othnielia's own touches, layered over the shared rig's animation (OthnieliaModel is generated from the shared
 * biped template; this runs after its setupAnim and the feeding layer - see OthnieliaRenderer.Posed, and the anim
 * harness):
 * <ul>
 *   <li><b>The sentinel stands tall</b> (its alert level: the herd's sentinel, the night watch): the chest lifts, the
 *       neck straightens up and the small head is held level and high, the arms tucked in, the long tail lowered a
 *       little as a prop - a meerkat's watch.</li>
 *   <li><b>The dash</b>: at a full run the neck reaches forward, nearly level, the short arms fold in.</li>
 *   <li><b>The balancing pole</b>: in a sharp turn at speed (the zig-zag, a hop out from under a giant's foot) the long,
 *       stiff tail swings out against the turn, more toward the tip, and the body banks a little.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model. The legs
 * are never touched (the feet stay planted).
 */
public final class OthnieliaPoser {
    private final OthnieliaModel<?> m;

    public OthnieliaPoser(OthnieliaModel<?> m) {
        this.m = m;
    }

    /**
     * @param run   0..1, the run blend (IndominusAnimState#run)
     * @param turn  degrees per tick the body is turning (IndominusAnimState#turn; + = left)
     * @param alert 0..1, the alert level (IndominusAnimState#alert): above ~0.3 it stands tall
     * @param feed  0..1, the FEED state's weight (no standing tall with its head down at a plant)
     */
    public void pose(float run, float turn, float alert, float feed) {
        float r = IndominusAnimState.smooth(Mth.clamp(run, 0.0F, 1.0F));
        float tall = IndominusAnimState.smooth(Mth.clamp((alert - 0.3F) / 0.35F, 0.0F, 1.0F)) * (1.0F - r)
                * (1.0F - Mth.clamp(feed, 0.0F, 1.0F));
        if (tall > 0.0F) {
            this.m.body.xRot -= 0.07F * tall;                                 // the chest lifts
            this.m.neck1.xRot -= 0.22F * tall;                                // the neck straightens up
            this.m.neck2.xRot -= 0.06F * tall;
            this.m.head.xRot += 0.24F * tall;                                 // the head held level, high
            this.m.leftUpperArm.xRot -= 0.25F * tall;                         // arms tucked in
            this.m.rightUpperArm.xRot -= 0.25F * tall;
            this.m.leftForearm.xRot -= 0.15F * tall;
            this.m.rightForearm.xRot -= 0.15F * tall;
            this.m.tail1.xRot -= 0.05F * tall;                                // the tail lowered a little (- = down on this rig)
            this.m.tail2.xRot -= 0.03F * tall;
        }
        if (r > 0.0F) {
            this.m.neck1.xRot += 0.14F * r;                                   // the neck reaches forward, nearly level
            this.m.neck3.xRot -= 0.05F * r;
            this.m.head.xRot -= 0.05F * r;
            this.m.leftUpperArm.xRot -= 0.22F * r;
            this.m.rightUpperArm.xRot -= 0.22F * r;
            this.m.tail1.xRot -= 0.02F * r;                                   // the tail held out straight
        }
        float swing = Mth.clamp(-turn * 0.018F, -0.24F, 0.24F) * Math.max(r, 0.35F);
        if (swing != 0.0F) {
            this.m.tail2.yRot += swing * 0.4F;
            this.m.tail3.yRot += swing * 0.6F;
            this.m.tail4.yRot += swing * 0.8F;
            this.m.tail5.yRot += swing * 0.8F;
            this.m.tail6.yRot += swing * 0.7F;
            this.m.tail7.yRot += swing * 0.5F;
            this.m.tail8.yRot += swing * 0.3F;
            this.m.body.zRot += swing * 0.25F;
        }
    }

    /** The feeding layer's spec: the mouth {y, z} and chin {y, z} in the head's frame (geometry_othnielia: 0.78x head). */
    public static final BipedFeedPoser.Spec FEED_SPEC = new BipedFeedPoser.Spec(-0.5F, -11.5F, 1.75F, -11.5F, true, 0.0F);
}
