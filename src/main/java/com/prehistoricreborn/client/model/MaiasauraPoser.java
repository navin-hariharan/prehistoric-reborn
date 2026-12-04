package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Maiasaura's own touch, layered over the shared hadrosaur rig's animation (MaiasauraModel is generated from
 * HadrosaurModel.java.tpl; this runs after its setupAnim - see MaiasauraRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>Feeding the young</b> (Maiasaura#feedYoung): standing over a nestling it lowers its neck and head right down
 *       to it, the bill open, and the throat and jaw work - heaving up the mouthful it carried back and dropping it in
 *       front of the hatchling (the worn teeth of the Egg Mountain nestlings: they were fed in the nest).</li>
 * </ul>
 * The legs are not touched (the feet stay planted). Pure ModelPart arithmetic (no Minecraft client classes), so the
 * harness can test it against the real model.
 */
public final class MaiasauraPoser {
    private final MaiasauraModel<?> m;

    public MaiasauraPoser(MaiasauraModel<?> m) {
        this.m = m;
    }

    /**
     * @param feed 0..1, the feeding-the-young blend (Maiasaura#feedYoung)
     * @param age  ticks (the heave of the throat and jaw)
     */
    public void pose(float feed, float age) {
        float f = IndominusAnimState.smooth(Mth.clamp(feed, 0.0F, 1.0F));
        if (f <= 0.0F) return;
        float heave = 0.5F + 0.5F * Mth.sin(age * 0.55F);
        this.m.neck1.xRot += 0.30F * f;                                      // the neck comes down (+ = down on this rig)
        this.m.neck2.xRot += 0.18F * f + 0.04F * heave * f;                  // the heave runs up the neck
        this.m.neck3.xRot += 0.12F * f - 0.03F * heave * f;
        this.m.head.xRot += 0.22F * f;                                       // the bill pointed down at the nestling
        this.m.jaw.xRot += (0.12F + 0.22F * heave) * f;                      // the bill opens - the mouthful dropped
    }
}
