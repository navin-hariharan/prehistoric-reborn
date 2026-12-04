package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Segisaurus' own touches, layered over the shared rig's animation (SegisaurusModel is generated from the shared
 * template; this runs after its setupAnim - see SegisaurusRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The sand bath</b> (while it lies in the shared rest crouch): it rolls its body from side to side, working
 *       the sand into its coat, flicks its long arms out and in, rubs its head along the ground and sweeps its tail -
 *       like a sparrow or a quail dust-bathing.</li>
 *   <li><b>Digging</b> (the dune scout at a buried find, a hollow scraped for the midday rest): the body tips forward,
 *       the neck reaches down and the snout noses and probes the sand while the arms scrape at it.</li>
 *   <li><b>Gular flutter</b> (panting in the midday heat, out of the shade): the jaws held a little open and the
 *       throat fluttering fast - how birds and lizards shed heat.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class SegisaurusPoser {
    private final SegisaurusModel<?> m;

    public SegisaurusPoser(SegisaurusModel<?> m) {
        this.m = m;
    }

    /**
     * @param bath  0..1, the sand bath's blend (Segisaurus#sandBath)
     * @param dig   0..1, digging (Segisaurus#digging)
     * @param pant  0..1, the gular flutter (Segisaurus#panting)
     * @param age   ticks (the rhythm of each)
     */
    public void pose(float bath, float dig, float pant, float age) {
        float b = IndominusAnimState.smooth(Mth.clamp(bath, 0.0F, 1.0F));
        float d = IndominusAnimState.smooth(Mth.clamp(dig, 0.0F, 1.0F));
        float p = IndominusAnimState.smooth(Mth.clamp(pant, 0.0F, 1.0F));
        if (b > 0.0F) {
            float roll = Mth.sin(age * 0.55F);
            float flick = Mth.sin(age * 1.1F);
            this.m.body.zRot += 0.24F * roll * b;                            // rolling side to side in the sand
            this.m.body.xRot += 0.06F * b;
            this.m.neck1.xRot += 0.22F * b;                                  // the head down to the ground...
            this.m.neck3.xRot += 0.10F * b;
            this.m.head.zRot += 0.30F * Mth.sin(age * 0.55F + 1.2F) * b;     // ...rubbing it along the sand
            this.m.leftUpperArm.zRot -= (0.45F + 0.25F * flick) * b;         // the arms flicked out and in
            this.m.rightUpperArm.zRot += (0.45F + 0.25F * flick) * b;
            this.m.leftForearm.xRot -= 0.25F * b;
            this.m.rightForearm.xRot -= 0.25F * b;
            this.m.tail2.yRot += 0.12F * roll * b;                           // the tail sweeping
            this.m.tail3.yRot += 0.16F * roll * b;
            this.m.tail4.yRot += 0.16F * roll * b;
            this.m.tail5.yRot += 0.12F * roll * b;
        }
        if (d > 0.0F) {
            float peck = Mth.sin(age * 1.3F);
            this.m.body.xRot += 0.10F * d;                                   // tipped forward over the spot
            this.m.neck1.xRot += 0.34F * d;
            this.m.neck2.xRot += 0.14F * d;
            this.m.head.xRot += (0.22F + 0.12F * peck) * d;                  // the snout probing the sand
            this.m.jaw.xRot += 0.08F * Math.max(0.0F, peck) * d;
            this.m.leftUpperArm.xRot -= (0.45F + 0.22F * peck) * d;          // the arms scraping, in turn
            this.m.rightUpperArm.xRot -= (0.45F - 0.22F * peck) * d;
            this.m.leftForearm.xRot -= 0.20F * d;
            this.m.rightForearm.xRot -= 0.20F * d;
            this.m.tail1.xRot += 0.05F * d;                                  // the tail up a little to balance (+ = up)
        }
        if (p > 0.0F) {
            this.m.jaw.xRot += 0.16F * p;                                    // the jaws a little open
            this.m.throat.xRot += 0.06F * Mth.sin(age * 2.6F) * p;           // the throat fluttering
            this.m.throat.y += 0.25F * Mth.sin(age * 2.6F) * p;
        }
    }
}
