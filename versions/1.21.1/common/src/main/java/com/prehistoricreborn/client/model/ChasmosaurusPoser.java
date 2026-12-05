package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Chasmosaurus' own poses, layered over the shared QUADRUPED rig's animation (ChasmosaurusModel is generated from
 * QuadrupedModel.java.tpl; this runs after its setupAnim - see ChasmosaurusRenderer.Posed and the anim harness's
 * ChasmoHarness). Pure ModelPart arithmetic (no Minecraft client classes), so the harness tests it on the real model.
 * Only the head, the neck and the frill move: the legs (and so the planted feet) are left exactly as the shared
 * animation put them.
 * <ul>
 *   <li><b>The frill tilt</b> (the display: warning, facing a hunter, the bluff charge, a frill contest): the head is
 *       nodded down and canted so the long frill stands up broadside to the one it is meant for, and it is slowly
 *       WAVED - rocked from side to side, the side bars (squamosals) fanned out flat, the frill quivering.</li>
 *   <li><b>The frill flashed</b> (the FRILL_DISPLAY action): a hard cant of the head to one side and back, the whole
 *       frill turned to face the target in one sweep.</li>
 *   <li><b>Courting</b>: the head held up and bobbed, the frill raised and swayed gently at the female.</li>
 *   <li><b>Brow horns</b>: each animal's own length (Chasmosaurus#browHornScale: stubs to long "kaiseni" horns).</li>
 * </ul>
 */
public final class ChasmosaurusPoser {
    private final ChasmosaurusModel<?> m;
    private final ModelPart wingL, wingR;

    public ChasmosaurusPoser(ChasmosaurusModel<?> m) {
        this.m = m;
        this.wingL = m.shield.getChild("frillWingL");
        this.wingR = m.shield.getChild("frillWingR");
    }

    /**
     * @param a         the animal's animation state
     * @param pt        partial tick
     * @param age       ageInTicks
     * @param life      1 alive .. 0 dead (the death collapse owns the body)
     * @param court     0..1 how much the display is the courting one (Chasmosaurus#courtAnim, eased on the client) - the
     *                  rest of it is the threat tilt
     * @param hornScale this animal's brow-horn length (x the model's)
     */
    public void pose(IndominusAnimState a, float pt, float age, float life, float court, float hornScale) {
        // the brow horns: this animal's own length (the template already shrank a hatchling's)
        float hs = Mth.clamp(hornScale, 0.4F, 2.0F);
        float thick = (float) Math.sqrt(hs);
        for (ModelPart h : new ModelPart[] {this.m.browHornL, this.m.browHornR}) {
            h.yScale *= hs;
            h.xScale *= thick;
            h.zScale *= thick;
        }
        if (life <= 0.0F) return;
        float down = Math.max(a.stateWeight(IndominusState.REST, pt), Math.max(a.stateWeight(IndominusState.SLEEP, pt),
                a.stateWeight(IndominusState.NEST, pt)));
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        float k = life * (1.0F - down) * (1.0F - swim);
        float flare = IndominusAnimState.smooth(Mth.clamp(a.frillFlare.get(pt), 0.0F, 1.0F)) * k;
        if (flare <= 0.0F) return;
        float c = IndominusAnimState.smooth(Mth.clamp(court, 0.0F, 1.0F));
        if (c > 0.0F) this.court(flare * c, age);
        if (c < 1.0F) this.tilt(flare * (1.0F - c), age, a.charge.get(pt));
        float t = a.action(IndominusAction.FRILL_DISPLAY, pt);
        if (t >= 0.0F) this.flash(t, k);
    }

    /** The display: nodded down and canted, the frill broadside to the enemy, slowly waved from side to side. */
    private void tilt(float f, float age, float charge) {
        float c = 1.0F - 0.7F * Mth.clamp(charge, 0.0F, 1.0F);     // (charging: the head is down, the frill held still)
        float wave = Mth.sin(age * 0.085F);
        this.m.head.xRot += 0.1F * f;
        this.m.head.zRot += 0.26F * wave * f * c;
        this.m.neck1.zRot += 0.05F * wave * f * c;
        this.m.neck1.yRot -= 0.06F * wave * f * c;
        this.m.shield.xRot += 0.12F * f;                         // stood up a little more (on top of the template's lift)
        float quiver = Mth.sin(age * 1.9F) * 0.015F * f;
        this.m.shield.zRot += quiver;
        this.wingL.yRot -= 0.1F * f;                             // the squamosal bars fanned out flat
        this.wingR.yRot += 0.1F * f;
    }

    /** Courting: head up and bobbing, the frill raised and swayed gently. */
    private void court(float f, float age) {
        float bob = Mth.sin(age * 0.3F);
        this.m.neck1.xRot -= 0.12F * f;
        this.m.head.xRot += (-0.1F + 0.09F * bob) * f;
        this.m.head.zRot += 0.1F * Mth.sin(age * 0.11F) * f;
        this.m.shield.xRot += 0.1F * f;
        this.wingL.yRot -= 0.08F * f;
        this.wingR.yRot += 0.08F * f;
    }

    /** FRILL_DISPLAY: one hard sweep - the head canted over to one side so the frill faces the target, then back. */
    private void flash(float t, float k) {
        float e = bell(t, 0.4F, 0.35F) * k;
        float side = Mth.sin(t * Mth.PI * 2.0F);
        this.m.head.zRot += 0.3F * side * e;
        this.m.head.xRot += 0.08F * e;
        this.m.shield.xRot += 0.1F * e;
        this.wingL.yRot -= 0.12F * e;
        this.wingR.yRot += 0.12F * e;
    }

    private static float bell(float t, float c, float hw) {
        float d = (t - c) / hw;
        if (d <= -1.0F || d >= 1.0F) return 0.0F;
        float q = 1.0F - d * d;
        return q * q;
    }
}
