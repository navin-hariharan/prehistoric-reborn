package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Pyroraptor's own touches (the Achillobator's display, for its lighter frame), layered over the shared rig's animation (PyroraptorModel is generated from the
 * shared template, whose arm fan spreads the feathered arms and whose bristle raises the feather coat; this runs after
 * its setupAnim - see PyroraptorRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The display</b> (the shared flare value: its threat and courtship display, and the threat state): it draws
 *       itself up - the chest out, the neck arched and the head raised over the spread arms - and lifts and sways its
 *       feathered tail fan, the jaws parted in a hiss.</li>
 *   <li><b>Roused</b> (alert, hunting): the head carried a little lower and the tail a little higher - the raptor's
 *       ready stance.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class PyroraptorPoser {
    private final PyroraptorModel<?> m;

    public PyroraptorPoser(PyroraptorModel<?> m) {
        this.m = m;
    }

    /**
     * @param flare  0..1, the display (IndominusAnimState#frillFlare)
     * @param roused 0..1, alert / hunting
     * @param asleep 0..1, asleep
     * @param age    ticks (the tail's sway, the hiss's tremble)
     */
    public void pose(float flare, float roused, float asleep, float age) {
        float f = IndominusAnimState.smooth(Mth.clamp(flare, 0.0F, 1.0F));
        float r = Mth.clamp(roused, 0.0F, 1.0F) * (1.0F - f) * (1.0F - Mth.clamp(asleep, 0.0F, 1.0F));
        if (r > 0.0F) {
            this.m.neck1.xRot += 0.05F * r;                            // head carried lower, ready
            this.m.head.xRot -= 0.03F * r;
            this.m.tail1.xRot += 0.04F * r;                            // the tail a little higher (+ = up on this rig)
        }
        if (f <= 0.0F) return;
        float sway = Mth.sin(age * 0.45F) * 0.10F * f;
        float tremble = Mth.sin(age * 1.9F) * 0.025F * f;
        this.m.body.xRot -= 0.08F * f;                                 // drawn up, chest out
        this.m.neck1.xRot -= 0.10F * f;                                // the neck arched, the head raised
        this.m.neck3.xRot += 0.06F * f;
        this.m.head.xRot += 0.04F * f;
        this.m.jaw.xRot += 0.30F * f + tremble;                        // the hiss
        this.m.tail1.xRot += 0.16F * f;                                // the feathered tail lifted ...
        this.m.tail2.xRot += 0.06F * f;
        this.m.tail3.yRot += sway;                                     // ... and swayed side to side, its fan shown
        this.m.tail5.yRot += sway * 0.8F;
    }
}
