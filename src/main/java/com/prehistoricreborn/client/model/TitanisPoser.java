package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Titanis' own touches, layered over the shared rig's animation (TitanisModel is generated from the shared
 * template; this runs after its setupAnim - see TitanisRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The folded wings</b>: at rest the small wings lie folded against the flanks, the clawed digit out at the wrist.</li>
 *   <li><b>The hatchet strike</b> (each BITE): the neck drawn up and back, the head raised - then brought down hard, the beak
 *       chopping down like an axe - and back up for the next blow.</li>
 *   <li><b>The sprint</b>: the neck stretched forward, the wings held a little out from the body for balance (ARK), the
 *       tail plumes streaming back.</li>
 *   <li><b>Low in the grass</b> (the stalk blend: lying in wait, stalking): the neck held low and level, the crest
 *       flattened.</li>
 *   <li><b>The display</b> (the shared flare value: its threat display): drawn up tall, the nuchal crest raised and fanned,
 *       the tail plumes lifted and fanned, the beak agape and clacking (the shared arm fan spreads the wings).</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class TitanisPoser {
    private final TitanisModel<?> m;

    public TitanisPoser(TitanisModel<?> m) {
        this.m = m;
    }

    /**
     * @param run    0..1, the run blend (IndominusAnimState#run)
     * @param turn   degrees per tick the body is turning (IndominusAnimState#turn)
     * @param flare  0..1, the display (IndominusAnimState#frillFlare) / the threat state
     * @param stalk  0..1, the stalk blend (IndominusAnimState#stalk: low in the grass)
     * @param strike 0..1 progress of a hatchet strike (the BITE keyframe), or -1
     * @param asleep 0..1, asleep
     * @param age    ticks (the clack's tremble, the plumes' sway)
     */
    public void pose(float run, float turn, float flare, float stalk, float strike, float asleep, float age) {
        float r = IndominusAnimState.smooth(Mth.clamp(run, 0.0F, 1.0F));
        float f = IndominusAnimState.smooth(Mth.clamp(flare, 0.0F, 1.0F));
        float st = IndominusAnimState.smooth(Mth.clamp(stalk, 0.0F, 1.0F)) * (1.0F - f);
        float sl = Mth.clamp(asleep, 0.0F, 1.0F);
        // the folded wings (less while it runs or displays: then they come out)
        float fold = (1.0F - f) * (1.0F - 0.6F * r);
        this.m.leftUpperArm.xRot += 0.15F * fold;
        this.m.rightUpperArm.xRot += 0.15F * fold;
        this.m.leftForearm.xRot -= 0.18F * fold;
        this.m.rightForearm.xRot -= 0.18F * fold;
        if (r > 0.0F) {
            this.m.neck1.xRot += 0.18F * r;                                   // the neck stretched forward
            this.m.neck3.xRot -= 0.08F * r;
            this.m.head.xRot -= 0.06F * r;
            this.m.leftUpperArm.zRot -= 0.35F * r;                            // the wings out for balance
            this.m.rightUpperArm.zRot += 0.35F * r;
            this.m.tail1.xRot += 0.10F * r;                                   // the plumes streaming back
        }
        float swing = Mth.clamp(-turn * 0.015F, -0.18F, 0.18F) * Math.max(r, 0.3F);
        if (swing != 0.0F) {
            this.m.tail2.yRot += swing * 0.8F;
            this.m.body.zRot += swing * 0.15F;
        }
        if (st > 0.0F) {                                                      // low in the grass: neck low and level
            this.m.neck1.xRot += 0.30F * st;
            this.m.neck2.xRot += 0.10F * st;
            this.m.neck3.xRot -= 0.22F * st;
            this.m.head.xRot -= 0.12F * st;
            this.m.crestL.xRot += 0.45F * st;                                 // the crest laid flat
            this.m.crestR.xRot += 0.45F * st;
        }
        if (strike >= 0.0F && sl <= 0.0F) {
            float p = Mth.clamp(strike, 0.0F, 1.0F);
            float up = smoothBump(p, 0.0F, 0.32F, 0.42F);                     // drawn up and back
            float chop = smoothBump(p, 0.32F, 0.5F, 0.8F);                    // brought down hard
            this.m.neck1.xRot += -0.30F * up + 0.55F * chop;
            this.m.neck2.xRot += -0.10F * up + 0.15F * chop;
            this.m.neck3.xRot += 0.10F * up + 0.10F * chop;
            this.m.head.xRot += -0.25F * up + 0.55F * chop;                   // the beak points down as it falls
            this.m.jaw.xRot += 0.30F * up * (1.0F - chop);
            this.m.body.xRot += 0.06F * chop;
        }
        if (f <= 0.0F) return;
        float tremble = Mth.sin(age * 2.4F) * 0.05F * f;
        float sway = Mth.sin(age * 0.4F) * 0.08F * f;
        this.m.body.xRot -= 0.10F * f;                                        // drawn up tall
        this.m.neck1.xRot -= 0.12F * f;
        this.m.neck3.xRot += 0.10F * f;
        this.m.jaw.xRot += 0.22F * f + Math.abs(tremble);                     // agape, clacking
        this.m.crestL.xRot -= 0.55F * f;                                      // the crest raised and fanned
        this.m.crestR.xRot -= 0.55F * f;
        this.m.crestL.zRot += 0.25F * f;
        this.m.crestR.zRot -= 0.25F * f;
        this.m.tail1.xRot += 0.45F * f;                                       // the tail plumes lifted and fanned
        this.m.tail2.yRot += sway;
        this.m.tail3.yRot -= sway * 0.6F;
    }

    /** 0 before a, rising to 1 at b, back to 0 at c (smooth). */
    static float smoothBump(float p, float a, float b, float c) {
        if (p <= a || p >= c) return 0.0F;
        if (p < b) return IndominusAnimState.smooth((p - a) / (b - a));
        return IndominusAnimState.smooth(1.0F - (p - b) / (c - b));
    }
}
