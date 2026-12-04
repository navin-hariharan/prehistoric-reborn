package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Elasmotherium's own poses, layered over the shared QUADRUPED rig's animation (ElasmotheriumModel is generated from
 * QuadrupedModel.java.tpl; this runs after its setupAnim - see ElasmotheriumRenderer.Posed and the anim harness's
 * ElasmoHarness). Pure ModelPart arithmetic (no Minecraft client classes), so the harness tests it on the real model.
 * Only the head, the neck, the horn, the ears and the tail move: the hips, the body and the legs (so the planted feet)
 * are left exactly as the shared animation put them.
 * <ul>
 *   <li><b>The horn</b>: each animal's own length (Elasmotherium#hornScale: a bull's long, a cow's short).</li>
 *   <li><b>The gallop</b> (running): the heavy head PUMPS up and down with the stride, the ears are laid back and the
 *       tail is carried up - the rhino's gallop.</li>
 *   <li><b>The charge</b>: the head held low and level so the horn points straight ahead, the ears pinned flat, the tail
 *       stiffly up.</li>
 *   <li><b>Squaring up</b> (the wind-up): head down, swung slowly from side to side, the horn levelled at the enemy, the
 *       nostrils flaring with each snort, ears back (the pawing is the shared STOMP action on the legs).</li>
 *   <li><b>Sweeping snow</b> (grazing in the snow): the head swept side to side low over the ground.</li>
 *   <li><b>The horn duel</b>: head down, the horn knocked from side to side and the head twisted - horns crossed and
 *       fenced.</li>
 * </ul>
 */
public final class ElasmotheriumPoser {
    private final ElasmotheriumModel<?> m;
    private final ModelPart earL, earR;

    public ElasmotheriumPoser(ElasmotheriumModel<?> m) {
        this.m = m;
        this.earL = m.head.getChild("earL");
        this.earR = m.head.getChild("earR");
    }

    /**
     * @param a         the animal's animation state
     * @param pt        partial tick
     * @param age       ageInTicks
     * @param life      1 alive .. 0 dead (the death collapse owns the body)
     * @param hornScale this animal's horn length (x the model's)
     * @param wind      0..1 squaring up for a charge (Elasmotherium#windAnim, eased on the client)
     * @param dig       0..1 sweeping snow aside (Elasmotherium#digAnim)
     * @param duel      0..1 in a horn duel (Elasmotherium#duelAnim)
     */
    public void pose(IndominusAnimState a, float pt, float age, float life, float hornScale, float wind, float dig, float duel) {
        // the horn: this animal's own length (the template already shrank a calf's)
        float hs = Mth.clamp(hornScale, 0.4F, 2.0F);
        float thick = (float) Math.sqrt(hs);
        this.m.horn.yScale *= hs;
        this.m.horn.xScale *= thick;
        this.m.horn.zScale *= thick;
        if (life <= 0.0F) return;
        float down = Math.max(a.stateWeight(IndominusState.REST, pt), Math.max(a.stateWeight(IndominusState.SLEEP, pt),
                a.stateWeight(IndominusState.NEST, pt)));
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        float k = life * (1.0F - down) * (1.0F - swim);
        if (k <= 0.0F) return;
        float charge = Mth.clamp(a.charge.get(pt), 0.0F, 1.0F) * k;
        float run = Mth.clamp(a.run.get(pt), 0.0F, 1.0F) * k * (1.0F - charge);
        this.gallop(a, pt, run);
        if (charge > 0.0F) this.charge(charge, age);
        float w = IndominusAnimState.smooth(Mth.clamp(wind, 0.0F, 1.0F)) * k;
        if (w > 0.0F) this.windUp(w, age);
        float d = IndominusAnimState.smooth(Mth.clamp(dig, 0.0F, 1.0F)) * k;
        if (d > 0.0F) this.sweep(d, age);
        float du = IndominusAnimState.smooth(Mth.clamp(duel, 0.0F, 1.0F)) * k;
        if (du > 0.0F) this.duel(du, age);
        // the ears: flicking now and then at rest
        float flick = Mth.sin(age * 0.07F) > 0.97F ? Mth.sin(age * 1.3F) * 0.25F : 0.0F;
        this.earL.zRot += flick * k;
    }

    /** The gallop: the head pumps with the stride, ears back, tail up. */
    private void gallop(IndominusAnimState a, float pt, float f) {
        if (f <= 0.0F) return;
        float ph = a.phase(pt) * 2.0F;                  // (the rig's CADENCE: two strides a cycle)
        float pump = Mth.sin(2.0F * ph);
        this.m.neck1.xRot += 0.07F * pump * f;
        this.m.head.xRot -= 0.035F * pump * f;
        this.m.neck1.xRot -= 0.05F * f;                 // (the head carried a little higher than at the trot)
        this.ears(0.55F * f);
        this.m.tail1.xRot -= 0.45F * f;
        this.m.tail2.xRot -= 0.15F * f;
    }

    /** The charge: head low and level, the horn straight ahead, ears pinned, tail stiffly up. */
    private void charge(float f, float age) {
        this.m.neck1.xRot += 0.08F * f;
        this.m.head.xRot += 0.06F * f;
        this.m.head.yRot += Mth.sin(age * 0.9F) * 0.02F * f;
        this.ears(0.85F * f);
        this.m.tail1.xRot -= 0.6F * f;
        this.m.tail2.xRot -= 0.2F * f;
    }

    /** Squaring up: head down and swung slowly side to side, nostrils flaring with each snort, ears back. */
    private void windUp(float f, float age) {
        float swing = Mth.sin(age * 0.22F);
        this.m.neck1.xRot += 0.12F * f;
        this.m.head.xRot += 0.1F * f;
        this.m.neck1.yRot += 0.06F * swing * f;
        this.m.head.yRot += 0.1F * swing * f;
        this.m.head.zRot += 0.05F * swing * f;
        float snort = Math.max(0.0F, Mth.sin(age * 0.5F));
        snort *= snort;
        float flare = 1.0F + 0.35F * snort * f;
        this.m.nostrilL.xScale *= flare;
        this.m.nostrilL.yScale *= flare;
        this.m.nostrilR.xScale *= flare;
        this.m.nostrilR.yScale *= flare;
        this.m.head.xRot -= 0.03F * snort * f;          // (the toss with each snort)
        this.ears(0.7F * f);
        this.m.tail1.xRot -= 0.3F * f;
    }

    /** Sweeping snow: the head swept from side to side, low over the snow. */
    private void sweep(float f, float age) {
        float s = Mth.sin(age * 0.32F);
        this.m.neck1.yRot += 0.12F * s * f;
        this.m.neck2.yRot += 0.08F * s * f;
        this.m.head.yRot += 0.16F * s * f;
        this.m.head.zRot -= 0.08F * s * f;
    }

    /** The horn duel: head down, the horn knocked side to side, the head twisted against the rival's. */
    private void duel(float f, float age) {
        float fence = Mth.sin(age * 0.26F);
        float knock = Mth.sin(age * 0.26F * 3.0F) * 0.3F;
        this.m.neck1.xRot += 0.1F * f;
        this.m.head.xRot += 0.08F * f;
        this.m.neck1.yRot += 0.05F * fence * f;
        this.m.head.yRot += (0.12F * fence + 0.04F * knock) * f;
        this.m.head.zRot += 0.14F * fence * f;
        this.ears(0.75F * f);
    }

    /** Ears laid back (0..1). */
    private void ears(float f) {
        this.earL.xRot += 0.7F * f;
        this.earR.xRot += 0.7F * f;
        this.earL.zRot -= 0.25F * f;
        this.earR.zRot += 0.25F * f;
    }
}
