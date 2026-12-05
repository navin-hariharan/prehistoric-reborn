package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Rugops' own touches, layered over the shared rig's animation (RugopsModel is generated from the shared template;
 * this runs after its setupAnim - see RugopsRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The face display</b> (the shared flare value): the fleshy crest along its nasals swells up - it stands up
 *       taller on its root line - the head is dropped and turned a little sideways so the wrinkled face and the crest
 *       face the rival full on, the jaws part in a hiss, the nostrils flare and the body leans in on stiff legs. (The
 *       renderer flushes the crest and the face at the same time.)</li>
 *   <li>The crest is never quite flat: it rides a little higher when the animal is roused (alert, hunting) and settles
 *       when it sleeps.</li>
 *   <li><b>Sniffing the wind</b> (a scavenger's nose): roused and still, the snout lifts and the nostrils flare in
 *       quick sniffs.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class RugopsPoser {
    /** How much taller the swollen crest stands in the display (x its height). */
    public static final float CREST_SWELL = 0.7F;

    private final RugopsModel<?> m;

    public RugopsPoser(RugopsModel<?> m) {
        this.m = m;
    }

    /**
     * @param flare  0..1, the face display (IndominusAnimState#frillFlare)
     * @param roused 0..1, alert / hunting (the crest rides a little higher)
     * @param sniff  0..1, standing roused and still: sniffing the air
     * @param asleep 0..1, asleep (the crest settles)
     * @param age    ticks (the hiss's tremble, the sniffs)
     */
    public void pose(float flare, float roused, float sniff, float asleep, float age) {
        float f = IndominusAnimState.smooth(Mth.clamp(flare, 0.0F, 1.0F));
        float r = Mth.clamp(roused, 0.0F, 1.0F);
        float sl = Mth.clamp(asleep, 0.0F, 1.0F);
        float sn = Mth.clamp(sniff, 0.0F, 1.0F) * (1.0F - f);
        float swell = 1.0F + CREST_SWELL * f + 0.12F * r * (1.0F - f) - 0.1F * sl;
        this.m.crestL.yScale = swell;
        this.m.crestR.yScale = swell;
        this.m.crestL.xScale = 1.0F + 0.25F * f;                       // (puffed up with blood)
        this.m.crestR.xScale = 1.0F + 0.25F * f;
        if (sn > 0.0F) {
            float puff = Math.max(0.0F, Mth.sin(age * 1.3F));           // quick sniffs
            this.m.neck3.xRot -= 0.10F * sn;                            // the snout raised into the wind
            this.m.head.xRot -= 0.14F * sn;
            this.m.nostrilL.xScale *= 1.0F + 0.35F * sn * puff;
            this.m.nostrilR.xScale *= 1.0F + 0.35F * sn * puff;
        }
        if (f <= 0.0F) return;
        float tremble = Mth.sin(age * 1.9F) * 0.025F * f;
        float sway = Mth.sin(age * 0.18F) * 0.12F * f;                   // it shows one side of the face, then the other
        this.m.body.xRot += 0.05F * f;                                   // leaning in on stiff legs
        this.m.neck1.xRot += 0.06F * f;                                  // the head dropped toward the rival...
        this.m.neck3.yRot += 0.10F * f + sway * 0.4F;
        this.m.head.xRot += 0.10F * f;
        this.m.head.yRot += 0.16F * f + sway;                            // ...and turned to show the face and the crest
        this.m.head.zRot += 0.10F * f + sway * 0.5F;
        this.m.jaw.xRot += 0.32F * f + tremble;                          // jaws parted in a hiss
        this.m.nostrilL.xScale *= 1.0F + 0.3F * f;
        this.m.nostrilR.xScale *= 1.0F + 0.3F * f;
        this.m.tail1.xRot += 0.08F * f;                                  // the tail lifts, stiff
        this.m.tail2.xRot += 0.04F * f;
    }
}
