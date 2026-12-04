package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Proceratosaurus' own touches, layered over the shared rig's animation (ProceratosaurusModel is generated from the
 * shared template; this runs after its setupAnim - see ProceratosaurusRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The crest display</b> (the shared flare value: its display, and the threat display): the head is held high
 *       and turned a little side-on to show the crest (the renderer flushes it at the same time) and BOBS - quick,
 *       jerky nods of the head on the neck, like a displaying lizard or bird - jaws a little parted; the body dips
 *       with each nod and the tail lifts.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class ProceratosaurusPoser {
    /** Nods per tick of the head-bob (radians of phase per tick). */
    public static final float BOB_RATE = 0.55F;

    private final ProceratosaurusModel<?> m;

    public ProceratosaurusPoser(ProceratosaurusModel<?> m) {
        this.m = m;
    }

    /**
     * @param flare 0..1, the display (IndominusAnimState#frillFlare)
     * @param age   ticks (the bobbing)
     */
    public void pose(float flare, float age) {
        float f = IndominusAnimState.smooth(Mth.clamp(flare, 0.0F, 1.0F));
        if (f <= 0.0F) return;
        // a jerky nod: mostly held up, a quick dip and back (a sharpened sine, so it never snaps between frames)
        float s = Mth.sin(age * BOB_RATE);
        float nod = s * Math.abs(s);                                      // -1..1, lingers at the ends
        float side = Mth.sin(age * BOB_RATE * 0.25F);                    // slowly turns from one side to the other
        this.m.neck1.xRot -= (0.16F + 0.07F * nod) * f;                  // head up, nodding on the neck
        this.m.neck2.xRot -= 0.04F * nod * f;
        this.m.neck3.xRot += 0.09F * nod * f;
        this.m.head.xRot += (0.05F + 0.12F * nod) * f;
        this.m.head.zRot += 0.16F * side * f;                            // a tilt to show the crest off
        this.m.neck3.yRot += 0.10F * side * f;
        this.m.jaw.xRot += (0.14F + 0.05F * Math.max(0.0F, nod)) * f;    // jaws a little parted
        this.m.body.xRot += 0.015F * nod * f;                            // the body dips with each nod
        this.m.tail1.xRot += 0.08F * f;                                  // the tail lifts (+ = up on this rig)
    }
}
