package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Spinoraptor's own touches, layered over the shared rig's animation (SpinoraptorModel is generated from the shared
 * template; this runs after its setupAnim - see SpinoraptorRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The sail display</b> (the shared flare value: its display, and the threat display): the sail is raised -
 *       its two parts stand up taller on their root line - the back arches a little to show it, the head drops level
 *       with the jaws parted in a hiss, the tail lifts and the arms spread with the thumb claws out. (The renderer
 *       flushes the sail at the same time.)</li>
 *   <li>The sail itself is never flat: it rides a little higher when it is roused (alert, hunting) and settles low
 *       when it sleeps.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class SpinoraptorPoser {
    /** How much taller the raised sail stands (x its height). */
    public static final float SAIL_RAISE = 0.32F;

    private final SpinoraptorModel<?> m;

    public SpinoraptorPoser(SpinoraptorModel<?> m) {
        this.m = m;
    }

    /**
     * @param flare   0..1, the display (IndominusAnimState#frillFlare)
     * @param roused  0..1, alert / hunting (the sail rides a little higher)
     * @param asleep  0..1, asleep (the sail settles)
     * @param age     ticks (the hiss's tremble)
     */
    public void pose(float flare, float roused, float asleep, float age) {
        float f = IndominusAnimState.smooth(Mth.clamp(flare, 0.0F, 1.0F));
        float r = Mth.clamp(roused, 0.0F, 1.0F);
        float sl = Mth.clamp(asleep, 0.0F, 1.0F);
        float raise = 1.0F + SAIL_RAISE * f + 0.06F * r * (1.0F - f) - 0.08F * sl;
        this.m.sailFront.yScale = raise;
        this.m.sailRear.yScale = raise;
        if (f <= 0.0F) return;
        float tremble = Mth.sin(age * 1.7F) * 0.03F * f;
        this.m.body.xRot -= 0.06F * f;                                   // the back arched, the sail shown
        this.m.neck1.xRot += 0.10F * f;                                  // the head dropped level, toward the foe
        this.m.neck3.xRot -= 0.06F * f;
        this.m.head.xRot += 0.08F * f;
        this.m.jaw.xRot += 0.38F * f + tremble;                          // jaws parted in the hiss
        this.m.tail1.xRot += 0.10F * f;                                  // the tail lifts (+ = up on this rig)
        this.m.tail2.xRot += 0.04F * f;
        this.m.leftUpperArm.zRot -= 0.30F * f;                           // arms spread, thumb claws out
        this.m.rightUpperArm.zRot += 0.30F * f;
        this.m.leftForearm.xRot -= 0.25F * f;
        this.m.rightForearm.xRot -= 0.25F * f;
    }
}
