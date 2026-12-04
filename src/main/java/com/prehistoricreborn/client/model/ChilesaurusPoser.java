package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Chilesaurus' own touch, layered over the shared rig's animation (ChilesaurusModel is generated from the shared
 * template; this runs after its setupAnim and the feeding layer - see ChilesaurusRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The bluff</b> (the display's weight: frillFlare, with the template's arm fan spreading the stout arms wide):
 *       it rears up as tall as it can - the chest lifted on the hips, the neck straightened up, the head held high and
 *       tipped down at the hunter with the jaws apart, hissing (a quiver), the tail swung down as a prop - looking for
 *       all the world like a meat-eater squaring up. The feet stay where they are (only the body above the hips moves).</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class ChilesaurusPoser {
    private final ChilesaurusModel<?> m;

    public ChilesaurusPoser(ChilesaurusModel<?> m) {
        this.m = m;
    }

    /**
     * @param bluff 0..1, the display's weight (IndominusAnimState#frillFlare)
     * @param age   ticks (the hiss's quiver)
     */
    public void pose(float bluff, float age) {
        float b = IndominusAnimState.smooth(Mth.clamp(bluff, 0.0F, 1.0F));
        if (b <= 0.0F) return;
        float quiver = Mth.sin(age * 2.1F) * 0.02F * b;
        this.m.body.xRot -= 0.32F * b;                                       // reared up: the chest lifted
        this.m.neck1.xRot -= 0.22F * b;                                      // the neck straight up
        this.m.neck2.xRot += 0.06F * b;
        this.m.neck3.xRot += 0.14F * b;
        this.m.head.xRot += 0.30F * b + quiver;                              // the head tipped down at the hunter
        this.m.jaw.xRot += 0.38F * b + quiver;                               // jaws apart: the hiss
        this.m.tail1.xRot -= 0.16F * b;                                      // the tail swung down, a prop (- = down here)
        this.m.tail2.xRot -= 0.05F * b;
        this.m.leftHand.xRot -= 0.25F * b;                                   // the hands turned out, the claws showing
        this.m.rightHand.xRot -= 0.25F * b;
    }
}
