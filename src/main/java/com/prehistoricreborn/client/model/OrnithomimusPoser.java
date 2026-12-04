package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Ornithomimus' own touches, layered over the shared rig's animation (OrnithomimusModel is generated from the shared
 * template, whose arm fan swings the arms up and out for the display; this runs after its setupAnim - see
 * OrnithomimusRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The wing display</b> (the shared flare value: its courtship and threat display): the vaned feathers of the
 *       arms' "wings" (the pennibrachia of the adult fossils) fan open into two wide, fluttering wings, the tail lifts
 *       and its plumes spread, the neck arches and the beak opens a little.</li>
 *   <li><b>The sprint</b>: at a full run the neck reaches forward, the arms fold tight with the wing feathers swept back
 *       against them, the tail held out straight.</li>
 *   <li><b>The swerve</b>: in a hard turn (the jinks of its escape) the tail swings out against the turn and the
 *       half-folded wings lift a little for balance, as an ostrich's do.</li>
 *   <li>The chicks have no arm fans (the juvenile fossil has only down): {@link #showWings} hides them.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class OrnithomimusPoser {
    public static final int SECONDARIES = 5, PRIMARIES = 3;
    private final OrnithomimusModel<?> m;
    private final ModelPart[] leftVanes = new ModelPart[SECONDARIES + PRIMARIES];
    private final ModelPart[] rightVanes = new ModelPart[SECONDARIES + PRIMARIES];

    public OrnithomimusPoser(OrnithomimusModel<?> m) {
        this.m = m;
        for (int k = 0; k < SECONDARIES; k++) {
            this.leftVanes[k] = m.leftForearm.getChild("leftSecondary" + k);
            this.rightVanes[k] = m.rightForearm.getChild("rightSecondary" + k);
        }
        for (int k = 0; k < PRIMARIES; k++) {
            this.leftVanes[SECONDARIES + k] = m.leftHand.getChild("leftPrimary" + k);
            this.rightVanes[SECONDARIES + k] = m.rightHand.getChild("rightPrimary" + k);
        }
    }

    /** The adults' arm fans; a chick has none. */
    public void showWings(boolean show) {
        for (ModelPart p : this.leftVanes) p.visible = show;
        for (ModelPart p : this.rightVanes) p.visible = show;
    }

    /**
     * @param run    0..1, the run blend (IndominusAnimState#run)
     * @param turn   degrees per tick the body is turning (IndominusAnimState#turn; + = left)
     * @param flare  0..1, the wing display (IndominusAnimState#frillFlare)
     * @param age    ticks (the flutter of the display)
     */
    public void pose(float run, float turn, float flare, float age) {
        float r = IndominusAnimState.smooth(Mth.clamp(run, 0.0F, 1.0F));
        float f = IndominusAnimState.smooth(Mth.clamp(flare, 0.0F, 1.0F));
        r *= 1.0F - f;
        if (r > 0.0F) {
            this.m.neck1.xRot += 0.14F * r;                               // the neck reaches forward
            this.m.neck3.xRot -= 0.05F * r;
            this.m.head.xRot -= 0.05F * r;
            this.m.leftUpperArm.xRot -= 0.22F * r;                        // the arms folded tight
            this.m.rightUpperArm.xRot -= 0.22F * r;
            this.m.leftForearm.xRot -= 0.18F * r;
            this.m.rightForearm.xRot -= 0.18F * r;
            for (int i = 0; i < this.leftVanes.length; i++) {             // the wing feathers swept back along them
                this.leftVanes[i].xRot -= 0.25F * r;
                this.rightVanes[i].xRot -= 0.25F * r;
            }
            this.m.tail1.xRot -= 0.03F * r;
        }
        // the swerve: the tail swings out against the turn, the wings lift a little for balance
        float swing = Mth.clamp(-turn * 0.016F, -0.2F, 0.2F) * Math.max(r, 0.3F);
        if (swing != 0.0F) {
            this.m.tail3.yRot += swing * 0.6F;
            this.m.tail5.yRot += swing * 0.8F;
            this.m.tail7.yRot += swing * 0.6F;
            this.m.body.zRot += swing * 0.25F;
            float lift = Math.abs(swing) * 1.2F;
            this.m.leftUpperArm.zRot -= lift;
            this.m.rightUpperArm.zRot += lift;
        }
        if (f <= 0.0F) return;
        float flutter = Mth.sin(age * 2.2F) * 0.06F * f;
        for (int i = 0; i < this.leftVanes.length; i++) {
            // fanned open: each feather turned flat to the front and hanging down from the outstretched arm - a wide
            // curtain of a wing either side, the forearm's feathers toward the elbow, the hand's splayed toward the
            // fingertips; they flutter, and open out to their full length
            float tx = i < SECONDARIES ? -0.08F * i : -0.5F - 0.15F * (i - SECONDARIES);
            float flap = flutter * (0.6F + 0.1F * i);
            ModelPart lv = this.leftVanes[i], rv = this.rightVanes[i];
            lv.xRot += (tx - lv.xRot) * f + flap;
            rv.xRot += (tx - rv.xRot) * f + flap;
            lv.yRot += (-1.4F - lv.yRot) * f;
            rv.yRot += (1.4F - rv.yRot) * f;
            lv.zScale = 1.0F + 0.2F * f;
            rv.zScale = 1.0F + 0.2F * f;
        }
        this.m.neck1.xRot -= 0.10F * f;                                   // the neck arched, head up
        this.m.neck3.xRot += 0.06F * f;
        this.m.jaw.xRot += 0.18F * f;                                     // the beak a little open (its call)
        this.m.tail1.xRot += 0.14F * f;                                   // the plumed tail lifted (+ = up on this rig)
        this.m.tail2.xRot += 0.05F * f;
        this.m.tail6.yRot += Mth.sin(age * 0.5F) * 0.08F * f;            // and swished
    }
}
