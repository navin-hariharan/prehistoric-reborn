package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Guanlong's own touches, layered over the shared rig's animation (GuanlongModel is generated from the shared
 * template; this runs after its setupAnim - see GuanlongRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The crest display</b> (the shared flare value: its display, the duel, courtship and the threat display):
 *       the neck is drawn up, the head tipped a little to show the crest in profile and bobbed - a quick dip and lift,
 *       over and over, like a displaying bird - with the jaws parting on each dip; the tail lifts and the long arms
 *       spread a little. (The renderer flushes the crest at the same time.)</li>
 *   <li><b>The juvenile's crest</b>: a hatchling's crest is half the height (the juvenile fossil's was small); it grows in.</li>
 *   <li><b>A cracked crest</b> sits knocked askew until it heals.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class GuanlongPoser {
    /** A hatchling's crest height (x the adult's). */
    public static final float BABY_CREST = 0.5F;
    /** How far a cracked crest leans over (radians). */
    public static final float CRACK_LEAN = 0.14F;
    /** The bob's rate (radians of its cycle per tick): about one dip every 0.7 s. */
    public static final float BOB_RATE = 0.45F;

    private final GuanlongModel<?> m;

    public GuanlongPoser(GuanlongModel<?> m) {
        this.m = m;
    }

    /**
     * @param flare   0..1, the display (IndominusAnimState#frillFlare)
     * @param baby    a hatchling (its low crest)
     * @param cracked a cracked crest (knocked askew)
     * @param age     ticks (the bob)
     */
    public void pose(float flare, boolean baby, boolean cracked, float age) {
        this.m.crest.yScale = baby ? BABY_CREST : 1.0F;
        this.m.crest.zRot = cracked ? CRACK_LEAN : 0.0F;
        float f = IndominusAnimState.smooth(Mth.clamp(flare, 0.0F, 1.0F));
        if (f <= 0.0F) return;
        float bob = Mth.sin(age * BOB_RATE);
        float dip = Math.max(0.0F, bob);                                 // the dip (half the cycle), then the lift
        this.m.neck1.xRot -= 0.16F * f;                                  // the neck drawn up tall
        this.m.neck2.xRot -= 0.06F * f;
        this.m.neck3.xRot += (0.10F + 0.22F * dip) * f;                  // the bob: the head dips and lifts
        this.m.head.xRot += (0.06F + 0.16F * dip - 0.08F * (1.0F - dip)) * f;
        this.m.head.zRot += 0.18F * f;                                   // tipped to show the crest in profile
        this.m.jaw.xRot += 0.22F * dip * f;                              // the jaws part on each dip (the display call)
        this.m.tail1.xRot += 0.08F * f;                                  // the tail lifts (+ = up on this rig)
        this.m.tail2.xRot += 0.04F * f;
        this.m.leftUpperArm.zRot -= 0.22F * f;                           // the long arms held out a little
        this.m.rightUpperArm.zRot += 0.22F * f;
    }
}
