package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Utahraptor's own touches, layered over the shared rig's animation (UtahraptorModel is generated from the shared
 * template, whose arm fan spreads the feathered arms and whose bristle raises the feather coat; this runs after its
 * setupAnim - see UtahraptorRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The display</b> (the shared flare value: its threat and courtship display, and the threat state): drawn up,
 *       chest out, the crest of plumes raised, the jaws parted in a hiss, the broad tail fan lifted and swayed.</li>
 *   <li><b>The pin</b> (it is standing on prey: the "raptor prey restraint" of Fowler et al. 2011): crouched low over
 *       the quarry, the head down and tearing, the feathered arms spread wide and beating for balance.</li>
 *   <li><b>Roused</b> (alert, hunting): the head a little lower, the tail a little higher - the raptor's ready stance.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class UtahraptorPoser {
    private final UtahraptorModel<?> m;

    public UtahraptorPoser(UtahraptorModel<?> m) {
        this.m = m;
    }

    /**
     * @param flare  0..1, the display (IndominusAnimState#frillFlare)
     * @param roused 0..1, alert / hunting
     * @param asleep 0..1, asleep
     * @param pin    0..1, standing on pinned prey
     * @param age    ticks (the tail's sway, the hiss's tremble, the wing beats)
     */
    public void pose(float flare, float roused, float asleep, float pin, float age) {
        float p = IndominusAnimState.smooth(Mth.clamp(pin, 0.0F, 1.0F));
        float f = IndominusAnimState.smooth(Mth.clamp(flare, 0.0F, 1.0F)) * (1.0F - p);
        float r = Mth.clamp(roused, 0.0F, 1.0F) * (1.0F - f) * (1.0F - p) * (1.0F - Mth.clamp(asleep, 0.0F, 1.0F));
        if (r > 0.0F) {
            this.m.neck1.xRot += 0.05F * r;                            // head carried lower, ready
            this.m.head.xRot -= 0.03F * r;
            this.m.tail1.xRot += 0.04F * r;                            // the tail a little higher (+ = up on this rig)
        }
        if (p > 0.0F) {
            float beat = Mth.sin(age * 1.1F);                          // the stability flapping
            float tear = Mth.sin(age * 0.7F);
            this.m.body.xRot += 0.16F * p;                             // crouched forward over the quarry
            this.m.neck1.xRot += 0.30F * p;                            // the head down to it ...
            this.m.neck3.xRot += 0.10F * p;
            this.m.head.xRot += 0.18F * p + 0.10F * p * tear;          // ... tearing
            this.m.jaw.xRot += (0.25F + 0.20F * Math.max(0.0F, tear)) * p;
            this.m.leftUpperArm.zRot -= (0.75F + 0.30F * beat) * p;    // the arms spread wide and beating
            this.m.rightUpperArm.zRot += (0.75F + 0.30F * beat) * p;
            this.m.leftUpperArm.xRot -= 0.35F * p;
            this.m.rightUpperArm.xRot -= 0.35F * p;
            this.m.leftForearm.xRot += 0.45F * p;                      // the forearms opened, the fans shown
            this.m.rightForearm.xRot += 0.45F * p;
            this.m.tail1.xRot += 0.12F * p;                            // the tail up as a counterweight
            this.m.tail3.yRot += Mth.sin(age * 0.55F) * 0.08F * p;
        }
        if (f <= 0.0F) return;
        float sway = Mth.sin(age * 0.45F) * 0.10F * f;
        float tremble = Mth.sin(age * 1.9F) * 0.025F * f;
        this.m.body.xRot -= 0.08F * f;                                 // drawn up, chest out
        this.m.neck1.xRot -= 0.10F * f;                                // the neck arched, the head raised
        this.m.neck3.xRot += 0.06F * f;
        this.m.head.xRot += 0.04F * f;
        this.m.crestL.xRot -= 0.35F * f;                               // the crest of plumes raised
        this.m.crestR.xRot -= 0.35F * f;
        this.m.jaw.xRot += 0.30F * f + tremble;                        // the hiss
        this.m.tail1.xRot += 0.16F * f;                                // the feathered tail lifted ...
        this.m.tail2.xRot += 0.06F * f;
        this.m.tail3.yRot += sway;                                     // ... and swayed side to side, its fan shown
        this.m.tail5.yRot += sway * 0.8F;
    }
}
