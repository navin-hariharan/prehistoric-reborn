package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Coelurus' own touches, layered over the shared rig's animation (CoelurusModel is generated from the shared
 * template; this runs after its setupAnim - see CoelurusRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The sprint</b>: at a full run the long, light body stretches out - the neck reaches forward almost level,
 *       the long arms fold in against the chest, and the thin tail is held out straight and stiff behind.</li>
 *   <li><b>The balancing pole</b>: in a sharp turn at speed (the zig-zag, a jink) the stiff tail swings out wide
 *       against the turn, more toward the tip, and the body banks a little.</li>
 *   <li><b>The threat</b> (the shared threat state and the display): it crouches, draws its neck back into an S,
 *       parts its jaws and spreads its long arms with the hooked claws out (the feather coat bristles in the shared
 *       code).</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class CoelurusPoser {
    private final CoelurusModel<?> m;

    public CoelurusPoser(CoelurusModel<?> m) {
        this.m = m;
    }

    /**
     * @param run     0..1, the run blend (IndominusAnimState#run)
     * @param turn    degrees per tick the body is turning (IndominusAnimState#turn; + = left)
     * @param threat  0..1, the threat state's weight / the display (frillFlare)
     * @param age     ticks (the hiss's tremble)
     */
    public void pose(float run, float turn, float threat, float age) {
        float r = IndominusAnimState.smooth(Mth.clamp(run, 0.0F, 1.0F));
        float th = IndominusAnimState.smooth(Mth.clamp(threat, 0.0F, 1.0F));
        if (r > 0.0F) {
            this.m.neck1.xRot += 0.16F * r;                                  // the neck reaches forward, nearly level
            this.m.neck3.xRot -= 0.06F * r;
            this.m.head.xRot -= 0.05F * r;
            this.m.leftUpperArm.xRot -= 0.25F * r;                           // the arms fold in against the chest
            this.m.rightUpperArm.xRot -= 0.25F * r;
            this.m.leftForearm.xRot -= 0.20F * r;
            this.m.rightForearm.xRot -= 0.20F * r;
            this.m.tail1.xRot -= 0.03F * r;                                  // the tail held out straight
            this.m.tail2.xRot -= 0.02F * r;
        }
        // the balancing pole: the tail swings out against the turn, the tip most
        float swing = Mth.clamp(-turn * 0.018F, -0.22F, 0.22F) * Math.max(r, 0.35F);
        if (swing != 0.0F) {
            this.m.tail2.yRot += swing * 0.5F;
            this.m.tail3.yRot += swing * 0.7F;
            this.m.tail4.yRot += swing * 0.8F;
            this.m.tail5.yRot += swing * 0.8F;
            this.m.tail6.yRot += swing * 0.6F;
            this.m.tail7.yRot += swing * 0.4F;
            this.m.body.zRot += swing * 0.25F;                               // a little bank into the turn
        }
        if (th <= 0.0F) return;
        float tremble = Mth.sin(age * 1.9F) * 0.025F * th;
        this.m.neck1.xRot -= 0.10F * th;                                     // the neck drawn back into an S
        this.m.neck2.xRot += 0.12F * th;
        this.m.head.xRot += 0.10F * th;
        this.m.jaw.xRot += 0.30F * th + tremble;                             // jaws parted
        this.m.leftUpperArm.zRot -= 0.35F * th;                              // arms spread, the hooked claws out
        this.m.rightUpperArm.zRot += 0.35F * th;
        this.m.leftForearm.xRot -= 0.30F * th;
        this.m.rightForearm.xRot -= 0.30F * th;
        this.m.tail1.xRot += 0.06F * th;                                     // the tail lifts a little (+ = up on this rig)
    }
}
