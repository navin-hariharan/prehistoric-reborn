package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Torosaurus' own poses, layered over the shared QUADRUPED rig's animation (TorosaurusModel is generated from
 * QuadrupedModel.java.tpl; this runs after its setupAnim - see TorosaurusRenderer.Posed and the anim harness's
 * ToroHarness). Pure ModelPart arithmetic (no Minecraft client classes), so the harness tests it on the real model. Only
 * the head, the neck and the frill move: the legs (and so the planted feet) stay exactly as the shared animation put them.
 * <ul>
 *   <li><b>The great frill display</b> (the threat display, the herd ring, facing a hunter): the head nodded down so the
 *       huge frill stands up behind the horns and is turned broadside, slowly swung from side to side, the squamosal
 *       side wings fanned out flat, the frill trembling.</li>
 *   <li><b>The frill flash</b> (the FRILL_DISPLAY action, when it first sees a hunter): the head swept down and canted over
 *       to one side and back - the whole frill turned on the hunter in one sweep.</li>
 * </ul>
 */
public final class TorosaurusPoser {
    private final TorosaurusModel<?> m;
    private final ModelPart wingL, wingR;

    public TorosaurusPoser(TorosaurusModel<?> m) {
        this.m = m;
        this.wingL = m.shield.getChild("frillWingL");
        this.wingR = m.shield.getChild("frillWingR");
    }

    /**
     * @param a    the animal's animation state
     * @param pt   partial tick
     * @param age  ageInTicks
     * @param life 1 alive .. 0 dead (the death collapse owns the body)
     */
    public void pose(IndominusAnimState a, float pt, float age, float life) {
        if (life <= 0.0F) return;
        float down = Math.max(a.stateWeight(IndominusState.REST, pt), Math.max(a.stateWeight(IndominusState.SLEEP, pt),
                a.stateWeight(IndominusState.NEST, pt)));
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        float k = life * (1.0F - down) * (1.0F - swim);
        if (k <= 0.0F) return;
        float flare = IndominusAnimState.smooth(Mth.clamp(a.frillFlare.get(pt), 0.0F, 1.0F)) * k;
        if (flare > 0.0F) this.display(flare, age, a.charge.get(pt));
        float t = a.action(IndominusAction.FRILL_DISPLAY, pt);
        if (t >= 0.0F) this.flash(t, k);
    }

    /** The display: nodded down, the frill stood up broadside, slowly swung from side to side. */
    private void display(float f, float age, float charge) {
        float c = 1.0F - 0.75F * Mth.clamp(charge, 0.0F, 1.0F);    // (charging: the head is down, the frill held still)
        float sway = Mth.sin(age * 0.07F);
        this.m.head.xRot += 0.14F * f;
        this.m.head.zRot += 0.2F * sway * f * c;
        this.m.neck1.zRot += 0.04F * sway * f * c;
        this.m.neck1.yRot -= 0.05F * sway * f * c;
        this.m.shield.xRot += 0.1F * f;                           // stood up a little more (on top of the template's lift)
        this.m.shield.zRot += Mth.sin(age * 1.7F) * 0.012F * f;   // the tremble
        this.wingL.yRot -= 0.12F * f;                             // the squamosal wings fanned out flat
        this.wingR.yRot += 0.12F * f;
    }

    /** FRILL_DISPLAY: one sweep - the head swept down and canted to one side so the frill faces the hunter, then back. */
    private void flash(float t, float k) {
        float e = bell(t, 0.42F, 0.36F) * k;
        float side = Mth.sin(t * Mth.PI * 2.0F);
        this.m.head.xRot += 0.18F * e;
        this.m.head.zRot += 0.28F * side * e;
        this.m.shield.xRot += 0.12F * e;
        this.wingL.yRot -= 0.14F * e;
        this.wingR.yRot += 0.14F * e;
    }

    private static float bell(float t, float c, float hw) {
        float d = (t - c) / hw;
        if (d <= -1.0F || d >= 1.0F) return 0.0F;
        float q = 1.0F - d * d;
        return q * q;
    }
}
