package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Alvarezsaurus' own touches, layered over the shared rig's animation (AlvarezsaurusModel is generated from the
 * shared template; this runs after its setupAnim - see AlvarezsaurusRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The one-claw dig</b> (the shared SCRATCH action, which it plays when it digs for insects): the body tips
 *       forward and the head goes down to the hole, and the stubby arms take turns to strike down and hook back with
 *       the big thumb claw - a quick, chopping stroke, like an anteater tearing into a termite mound.</li>
 *   <li><b>The sprint</b>: the small head carried low and forward, the stubby arms folded tight to the chest, the long
 *       tail held out straight.</li>
 *   <li><b>The threat</b> (a cornered animal): it rears up a little, draws its neck back, gapes and holds its thumb
 *       claws up and out in front of its chest.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class AlvarezsaurusPoser {
    private final AlvarezsaurusModel<?> m;

    public AlvarezsaurusPoser(AlvarezsaurusModel<?> m) {
        this.m = m;
    }

    /**
     * @param run    0..1, the run blend (IndominusAnimState#run)
     * @param threat 0..1, the threat state's weight
     * @param dig    the SCRATCH action's progress 0..1, or -1 when it isn't playing
     * @param age    ticks
     */
    public void pose(float run, float threat, float dig, float age) {
        float r = IndominusAnimState.smooth(Mth.clamp(run, 0.0F, 1.0F));
        float th = IndominusAnimState.smooth(Mth.clamp(threat, 0.0F, 1.0F));
        if (r > 0.0F) {
            this.m.neck1.xRot += 0.18F * r;                                  // head low and forward
            this.m.head.xRot -= 0.06F * r;
            this.m.leftUpperArm.xRot -= 0.35F * r;                           // the stubby arms folded tight
            this.m.rightUpperArm.xRot -= 0.35F * r;
            this.m.leftForearm.xRot -= 0.25F * r;
            this.m.rightForearm.xRot -= 0.25F * r;
            this.m.tail1.xRot -= 0.03F * r;
        }
        if (dig >= 0.0F) {
            // in and out smoothly over the action; three to four chopping strokes in between, the arms alternating
            float w = Mth.clamp(Math.min(dig / 0.15F, (1.0F - dig) / 0.15F), 0.0F, 1.0F);
            w = IndominusAnimState.smooth(w);
            float ph = dig * 3.5F * IndominusAnimState.TWO_PI;
            float sl = Math.max(0.0F, Mth.sin(ph));                        // the left arm's stroke
            float sr = Math.max(0.0F, Mth.sin(ph + (float) Math.PI));      // and the right's, half a beat later
            this.m.body.xRot += 0.22F * w;                                   // tipped forward over the hole
            this.m.neck1.xRot += 0.30F * w;
            this.m.neck3.xRot += 0.15F * w;
            this.m.head.xRot += 0.25F * w + 0.05F * w * Mth.sin(ph * 2.0F);  // nose down, snuffling
            this.m.leftUpperArm.xRot += w * (0.55F * sl - 0.35F);            // raised, then struck down
            this.m.rightUpperArm.xRot += w * (0.55F * sr - 0.35F);
            this.m.leftForearm.xRot += w * (0.60F * sl - 0.20F);
            this.m.rightForearm.xRot += w * (0.60F * sr - 0.20F);
            this.m.leftHand.xRot += w * 0.45F * sl;                          // the claw hooks back through the soil
            this.m.rightHand.xRot += w * 0.45F * sr;
            this.m.tail1.xRot += 0.08F * w;                                  // the tail lifts to balance the lean
        }
        if (th <= 0.0F) return;
        float tremble = Mth.sin(age * 2.1F) * 0.025F * th;
        this.m.body.xRot -= 0.10F * th;                                      // rears up a little
        this.m.neck1.xRot -= 0.12F * th;                                     // neck drawn back
        this.m.neck2.xRot += 0.10F * th;
        this.m.head.xRot += 0.08F * th;
        this.m.jaw.xRot += 0.28F * th + tremble;                             // gaping
        this.m.leftUpperArm.xRot -= 0.55F * th;                              // the thumb claws up and out in front
        this.m.rightUpperArm.xRot -= 0.55F * th;
        this.m.leftUpperArm.zRot -= 0.20F * th;
        this.m.rightUpperArm.zRot += 0.20F * th;
        this.m.leftForearm.xRot -= 0.35F * th;
        this.m.rightForearm.xRot -= 0.35F * th;
    }
}
