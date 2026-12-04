package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Arsinoitherium's own poses, layered over the shared QUADRUPED rig's animation (ArsinoitheriumModel is generated
 * from QuadrupedModel.java.tpl; this runs after its setupAnim - see ArsinoitheriumRenderer.Posed and the anim harness's
 * ArsinoHarness). Pure ModelPart arithmetic (no Minecraft client classes), so the harness tests it on the real model.
 * Only the head, the neck, the ears, the jaw and the tail move: the hips, the body and the legs (and so the planted
 * feet) are left exactly as the shared animation put them.
 * <ul>
 *   <li><b>Each animal's horns</b>: their size (Arsinoitherium#hornScale) - a female's smaller and stood up more (the
 *       specimens with smaller, more erect horns).</li>
 *   <li><b>Presenting the horns</b> (the threat, a contest, a warned intruder): the head lowered so the great horns
 *       point at the enemy, swung slowly from side to side to show them, the ears laid back.</li>
 *   <li><b>The horn toss</b> (the FRILL_DISPLAY action - its display): the head swept up and over to one side, the horns
 *       shown in profile, and down again.</li>
 *   <li><b>Clashing horns</b>: the head down hard, the horns locked, twisting from side to side, the neck shoving.</li>
 *   <li><b>The bellow</b>: the head raised, the horns tipped back, the jaw open, a tremble through the neck.</li>
 *   <li>The small ears flick at flies and turn to sounds; the tufted tail swishes.</li>
 * </ul>
 */
public final class ArsinoitheriumPoser {
    private final ArsinoitheriumModel<?> m;

    public ArsinoitheriumPoser(ArsinoitheriumModel<?> m) {
        this.m = m;
    }

    /**
     * @param a         the animal's animation state
     * @param pt        partial tick
     * @param age       ageInTicks
     * @param life      1 alive .. 0 dead (the death collapse owns the body)
     * @param clash     0..1 how far it is clashing horns (Arsinoitherium#clashAnim, eased on the client)
     * @param bellow    0..1 how far it is in the bellow pose (Arsinoitherium#bellowAnim)
     * @param hornScale this animal's horn size (Arsinoitherium#hornScale)
     * @param female    a female: her horns stand up more
     * @param seed      a per-animal number (its id) so the ear flicks of a herd don't keep time
     */
    public void pose(IndominusAnimState a, float pt, float age, float life, float clash, float bellow, float hornScale, boolean female,
                     int seed) {
        float hs = Mth.clamp(hornScale, 0.5F, 1.4F);
        for (ModelPart h : new ModelPart[] {this.m.hornL, this.m.hornR}) {
            h.xScale *= 0.85F + 0.15F * hs;
            h.yScale *= hs;
            h.zScale *= 0.85F + 0.15F * hs;
            if (female) h.xRot -= 0.16F;
        }
        if (life <= 0.0F) return;
        float down = Math.max(a.stateWeight(IndominusState.REST, pt), Math.max(a.stateWeight(IndominusState.SLEEP, pt),
                a.stateWeight(IndominusState.NEST, pt)));
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        float k = life * (1.0F - down) * (1.0F - 0.7F * swim);
        this.ears(a, pt, age, life, seed);
        this.tail(age, life * (1.0F - swim), seed);
        if (k <= 0.0F) return;
        float display = IndominusAnimState.smooth(Mth.clamp(a.frillFlare.get(pt), 0.0F, 1.0F)) * k;
        float c = IndominusAnimState.smooth(Mth.clamp(clash, 0.0F, 1.0F)) * k;
        float b = IndominusAnimState.smooth(Mth.clamp(bellow, 0.0F, 1.0F)) * k;
        float present = display * (1.0F - c) * (1.0F - b);
        if (present > 0.0F) this.present(present, age, a.charge.get(pt));
        if (c > 0.0F) this.clash(c, age);
        if (b > 0.0F) this.bellow(b, age);
        float t = a.action(IndominusAction.FRILL_DISPLAY, pt);
        if (t >= 0.0F) this.toss(t, k * (1.0F - c));
    }

    /** The threat: the head lowered so the horns point at the enemy, swung slowly to show them. */
    private void present(float f, float age, float charge) {
        float sway = Mth.sin(age * 0.09F) * (1.0F - 0.8F * Mth.clamp(charge, 0.0F, 1.0F));
        this.m.neck1.xRot += 0.08F * f;
        this.m.head.xRot += 0.18F * f;
        this.m.head.zRot += 0.16F * sway * f;
        this.m.neck1.yRot += 0.06F * sway * f;
        this.m.earL.xRot += 0.5F * f;                     // the ears laid back
        this.m.earR.xRot += 0.5F * f;
    }

    /** Clashing horns: the head down hard and twisting, the neck driving forward. */
    private void clash(float f, float age) {
        float twist = Mth.sin(age * 0.33F);
        float shove = 0.5F + 0.5F * Mth.sin(age * 0.21F);
        this.m.neck1.xRot += (0.18F + 0.06F * shove) * f;
        this.m.neck2.xRot += 0.08F * f;
        this.m.head.xRot += 0.3F * f;
        this.m.head.zRot += 0.28F * twist * f;
        this.m.neck2.zRot += 0.08F * twist * f;
        this.m.earL.xRot += 0.6F * f;
        this.m.earR.xRot += 0.6F * f;
    }

    /** The bellow: head up, the horns tipped back, the jaw open, a tremble through the neck. */
    private void bellow(float f, float age) {
        float tremble = Mth.sin(age * 2.3F) * 0.015F;
        this.m.neck1.xRot -= 0.22F * f;
        this.m.neck2.xRot -= 0.1F * f;
        this.m.head.xRot -= (0.32F + tremble) * f;
        this.m.jaw.xRot += 0.38F * f;
        this.m.earL.xRot += 0.35F * f;
        this.m.earR.xRot += 0.35F * f;
    }

    /** FRILL_DISPLAY - the horn toss: the head swept up and over to one side, the horns shown in profile, then down. */
    private void toss(float t, float k) {
        float e = bell(t, 0.4F, 0.36F) * k;
        float side = Mth.sin(t * Mth.PI * 2.0F);
        this.m.head.xRot -= 0.4F * e;
        this.m.neck1.xRot -= 0.12F * e;
        this.m.head.zRot += 0.32F * side * e;
        this.m.head.yRot += 0.2F * side * e;
    }

    /** The small ears: a flick now and then (flies), pricked toward a sound when alert. */
    private void ears(IndominusAnimState a, float pt, float age, float life, int seed) {
        float alert = Mth.clamp(a.alert.get(pt), 0.0F, 1.0F) * life;
        float ph = (seed & 255) * 0.37F;
        float fl = Mth.sin(age * 0.23F + ph);
        float flickL = (float) Math.pow(Math.max(0.0F, fl), 12.0F);
        float flickR = (float) Math.pow(Math.max(0.0F, Mth.sin(age * 0.19F + ph * 1.7F)), 12.0F);
        this.m.earL.zRot += 0.35F * flickL * life;
        this.m.earR.zRot -= 0.35F * flickR * life;
        this.m.earL.xRot -= 0.3F * alert;
        this.m.earR.xRot -= 0.3F * alert;
    }

    /** The tufted tail swishes at flies. */
    private void tail(float age, float k, int seed) {
        if (k <= 0.0F) return;
        float ph = (seed & 127) * 0.53F;
        float swish = Mth.sin(age * 0.17F + ph) * (0.5F + 0.5F * Mth.sin(age * 0.031F + ph));
        ModelPart[] tail = {this.m.tail1, this.m.tail2, this.m.tail3, this.m.tail4};
        for (int i = 0; i < tail.length; i++) tail[i].yRot += 0.12F * swish * k * (i + 1) * 0.6F;
    }

    private static float bell(float t, float c, float hw) {
        float d = (t - c) / hw;
        if (d <= -1.0F || d >= 1.0F) return 0.0F;
        float q = 1.0F - d * d;
        return q * q;
    }
}
