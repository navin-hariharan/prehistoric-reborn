package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Carcharodontosaurus' own touch, layered over the shared rig's animation (CarcharodontosaurusModel is generated
 * from the shared template; this runs after its setupAnim - see CarcharodontosaurusRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The killing frenzy</b> (its Bloodrage, after a kill): the head is carried low and level, thrust forward on
 *       the neck, the jaws hang open and pant with a tremble, the back tilts forward, the tail is held up stiff and the
 *       arms pull out from the body - a blood-drunk, hunched charge. (The renderer makes its eyes blaze at the same
 *       time.)</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class CarcharodontosaurusPoser {
    private final CarcharodontosaurusModel<?> m;

    public CarcharodontosaurusPoser(CarcharodontosaurusModel<?> m) {
        this.m = m;
    }

    /**
     * @param frenzy 0..1, the killing frenzy (eased in and out by the entity)
     * @param age    ticks (the panting)
     */
    public void pose(float frenzy, float age) {
        float f = IndominusAnimState.smooth(Mth.clamp(frenzy, 0.0F, 1.0F));
        if (f <= 0.0F) return;
        float pant = 0.5F + 0.5F * Mth.sin(age * 0.9F);
        float tremble = Mth.sin(age * 2.3F) * 0.015F;
        this.m.body.xRot += 0.04F * f;                                   // tilted forward, into the charge
        this.m.neck1.xRot += 0.10F * f;                                  // the head low...
        this.m.neck2.xRot -= 0.03F * f;
        this.m.neck3.xRot -= 0.04F * f;                                  // ...and thrust forward, level
        this.m.head.xRot -= 0.04F * f + tremble * f;
        this.m.jaw.xRot += (0.16F + 0.08F * pant) * f;                   // jaws hanging open, panting
        this.m.tail1.xRot += 0.07F * f;                                  // the tail held up, stiff (+ = up on this rig)
        this.m.tail2.xRot += 0.03F * f;
        this.m.leftUpperArm.zRot -= 0.14F * f;                           // arms out from the body
        this.m.rightUpperArm.zRot += 0.14F * f;
    }
}
