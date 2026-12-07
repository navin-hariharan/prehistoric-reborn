package com.prehistoricreborn.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Titanosaurus' own pose (its cousin the Patagotitan's infrasound call, fitted to its thicker, higher-carried neck), layered over the shared QUADRUPED rig's animation and its sauropod layer
 * (TitanosaurusModel is generated from QuadrupedModel.java.tpl; this runs after its setupAnim - see
 * TitanosaurusRenderer.Posed and the anim harness's TitanoHarness). Pure ModelPart arithmetic (no Minecraft client
 * classes), so the harness tests it on the real model.
 * <p>
 * <b>The infrasound call</b> (Patagotitan#rumble, inherited): the long neck sinks and stretches out low and level ahead, the head
 * held level, the mouth shut (a closed-mouth call, like an emu's boom or an elephant's rumble), while the chest heaves
 * slowly with each pulse of the rumble and the nostrils flare. Only the neck, the head and the belly move: the legs, the
 * hips and the trunk are left as the shared animation put them, so the planted feet cannot slide.
 */
public final class TitanosaurusPoser {
    private final ModelPart[] neck;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart ribcage;
    private final ModelPart nostrilL;
    private final ModelPart nostrilR;

    public TitanosaurusPoser(TitanosaurusModel<?> m) {
        this.neck = new ModelPart[] {m.neck1, m.neck2, m.neck3, m.neck4, m.neck5, m.neck6, m.neck7, m.neck8, m.neck9, m.neck10, m.neck11};
        this.head = m.head;
        this.jaw = m.jaw;
        this.ribcage = m.ribcage;
        this.nostrilL = m.nostrilL;
        this.nostrilR = m.nostrilR;
    }

    /** How far into the call the pose is (0..1): eased in over the first 15 %, held, let go over the last 25 %. */
    public static float envelope(float p) {
        if (p < 0.0F || p > 1.0F) return 0.0F;
        float e = p < 0.15F ? p / 0.15F : p > 0.75F ? (1.0F - p) / 0.25F : 1.0F;
        return e * e * (3.0F - 2.0F * e);
    }

    /**
     * @param p    progress 0..1 through the call, or -1 for none
     * @param age  ageInTicks (the pulses of the rumble)
     * @param life 1 alive .. 0 dead (the death collapse owns the body)
     */
    public void pose(float p, float age, float life) {
        float e = envelope(p) * Mth.clamp(life, 0.0F, 1.0F);
        if (e <= 0.0F) return;
        // the neck sinks at its base and runs out low and level; each joint after the first lifts a little back
        float[] bend = {0.2F, 0.04F, 0.03F, 0.0F, -0.01F, -0.02F, -0.03F, -0.04F, -0.04F, -0.04F, -0.04F};   // (carried higher: more to sink)
        for (int i = 0; i < this.neck.length; i++) this.neck[i].xRot += bend[i] * e;
        // the head held level, the mouth shut; a faint tremble with the rumble
        float pulse = Mth.sin(age * 0.55F);
        this.head.xRot -= 0.06F * e;
        this.head.yRot += 0.012F * Mth.sin(age * 2.1F) * e;
        this.jaw.xRot = Mth.lerp(e, this.jaw.xRot, 0.0F);
        // the chest heaves with each pulse; the nostrils flare
        // (added onto the shared breathing and nostril flare)
        this.ribcage.yScale += (0.05F + 0.04F * pulse) * e;
        this.ribcage.xScale += 0.03F * (1.0F + pulse) * 0.5F * e;
        float flare = 0.2F * e * (0.6F + 0.4F * pulse);
        this.nostrilL.xScale += flare;
        this.nostrilL.zScale += flare;
        this.nostrilR.xScale += flare;
        this.nostrilR.zScale += flare;
    }
}
