package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Stenonychosaurus' own touches (the Troodon's poser, for its model), layered over the shared rig's animation (StenonychosaurusModel is generated from the shared
 * template; this runs after its setupAnim - see StenonychosaurusRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The folded wings</b>: at rest its long arms fold back against its flanks like a bird's - the forearm and the
 *       hand tucked up, the wing feathers lying along the body.</li>
 *   <li><b>The sprint</b>: the neck reaches forward, the arms fold in tight, the tail stiffens out behind.</li>
 *   <li><b>The night stalk</b>: low and level, the neck stretched out and the head held still and forward - the big
 *       eyes fixed on the quarry - the arms tucked in.</li>
 *   <li><b>The threat</b> (the shared threat state and the display): it crouches, draws its head back, gapes and mantles
 *       - the arms swung out with the wing feathers spread, the toe-II sickle claws raised.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class StenonychosaurusPoser {
    private final StenonychosaurusModel<?> m;

    public StenonychosaurusPoser(StenonychosaurusModel<?> m) {
        this.m = m;
    }

    /**
     * @param run     0..1, the run blend (IndominusAnimState#run)
     * @param turn    degrees per tick the body is turning (IndominusAnimState#turn)
     * @param threat  0..1, the threat state's weight / the display (frillFlare)
     * @param stalk   0..1, the stalk blend (IndominusAnimState#stalk)
     * @param age     ticks (the hiss's tremble)
     */
    public void pose(float run, float turn, float threat, float stalk, float age) {
        float r = IndominusAnimState.smooth(Mth.clamp(run, 0.0F, 1.0F));
        float th = IndominusAnimState.smooth(Mth.clamp(threat, 0.0F, 1.0F));
        float st = IndominusAnimState.smooth(Mth.clamp(stalk, 0.0F, 1.0F)) * (1.0F - th);
        // the folded wings (less while it mantles)
        float fold = 1.0F - th;
        this.m.leftUpperArm.xRot += 0.18F * fold;
        this.m.rightUpperArm.xRot += 0.18F * fold;
        this.m.leftForearm.xRot -= 0.22F * fold;
        this.m.rightForearm.xRot -= 0.22F * fold;
        this.m.leftHand.xRot += 0.12F * fold;
        this.m.rightHand.xRot += 0.12F * fold;
        if (r > 0.0F) {
            this.m.neck1.xRot += 0.14F * r;                                  // the neck reaches forward
            this.m.neck3.xRot -= 0.05F * r;
            this.m.head.xRot -= 0.05F * r;
            this.m.leftUpperArm.xRot -= 0.2F * r;                            // the arms fold in tight
            this.m.rightUpperArm.xRot -= 0.2F * r;
            this.m.leftForearm.xRot -= 0.15F * r;
            this.m.rightForearm.xRot -= 0.15F * r;
            this.m.tail1.xRot -= 0.03F * r;
        }
        // the tail swings out against a hard turn
        float swing = Mth.clamp(-turn * 0.015F, -0.18F, 0.18F) * Math.max(r, 0.3F);
        if (swing != 0.0F) {
            this.m.tail3.yRot += swing * 0.6F;
            this.m.tail5.yRot += swing * 0.8F;
            this.m.tail7.yRot += swing * 0.6F;
            this.m.body.zRot += swing * 0.2F;
        }
        if (st > 0.0F) {                                                     // the night stalk: low, level, eyes fixed
            this.m.neck1.xRot += 0.20F * st;
            this.m.neck2.xRot += 0.04F * st;
            this.m.neck3.xRot -= 0.12F * st;
            this.m.head.xRot -= 0.10F * st;
            this.m.leftForearm.xRot -= 0.1F * st;
            this.m.rightForearm.xRot -= 0.1F * st;
        }
        if (th <= 0.0F) return;
        float tremble = Mth.sin(age * 1.9F) * 0.025F * th;
        this.m.neck1.xRot -= 0.08F * th;                                     // the head drawn back
        this.m.neck3.xRot += 0.12F * th;
        this.m.jaw.xRot += 0.32F * th + tremble;                             // the gape
        this.m.leftUpperArm.zRot -= 0.55F * th;                              // mantling: the wings swung out and spread
        this.m.rightUpperArm.zRot += 0.55F * th;
        this.m.leftUpperArm.xRot -= 0.35F * th;
        this.m.rightUpperArm.xRot -= 0.35F * th;
        this.m.leftForearm.xRot += 0.25F * th;
        this.m.rightForearm.xRot += 0.25F * th;
        this.m.tail1.xRot += 0.05F * th;
    }
}
