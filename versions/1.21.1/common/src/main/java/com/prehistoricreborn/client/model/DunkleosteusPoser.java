package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Dunkleosteus' own touches, layered over the swimmer rig's animation (DunkleosteusModel is generated from the
 * shared MarineModel.java.tpl; this runs after its setupAnim - see DunkleosteusRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>A rigid armoured front</b>: the head shield sits on the chest shield at one joint, so the head barely turns
 *       or tilts on the body (a fish turns its whole body) - the rig's neck / head yaw and roll are damped, its pitch
 *       kept small.</li>
 *   <li><b>The four-bar jaw linkage</b>: as the lower jaw drops, the skull swings UP on the craniothoracic joint - the
 *       real animal's trick that threw its mouth open in a fiftieth of a second. Every gape of the rig (bite, threat,
 *       yawn, gasping) gets the skull lift with it.</li>
 *   <li><b>Swimming</b> (set on the model: SwimStyle.placoderm()): the thrust from the rear body and the tail fin
 *       alone, the armoured front steady; the bite a lightning gape-and-snap (the suction strike).</li>
 *   <li><b>Gill breathing</b>: the throat and the belly pump steadily (faster when it works hard or gasps out of the
 *       water), the jaws parting a crack with each pump.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class DunkleosteusPoser {
    /** How far the skull lifts per radian of jaw drop (the linkage). */
    private static final float SKULL_LIFT = 0.32F;

    private final DunkleosteusModel<?> m;

    public DunkleosteusPoser(DunkleosteusModel<?> m) {
        this.m = m;
        // a placoderm swims with its tail: the armoured front rigid, the wave in the rear body and tail fin, the bite a
        // lightning gape-and-snap
        m.style = DunkleosteusModel.SwimStyle.placoderm();
    }

    /**
     * @param a       the animal's animation state
     * @param pt      partial tick
     * @param age     age in ticks (+ partial tick)
     * @param inWater 0..1: in the water (out of it, it gasps)
     */
    public void pose(IndominusAnimState a, float pt, float age, float inWater) {
        ModelPart neck = this.m.neck, head = this.m.head, jaw = this.m.jaw;
        // the rigid front: the head turns with the body
        neck.yRot *= 0.3F;
        head.yRot *= 0.35F;
        neck.zRot *= 0.5F;
        head.zRot *= 0.5F;
        neck.xRot = Mth.clamp(neck.xRot, -0.1F, 0.1F);
        // gill breathing: a steady pump (quick and deep when gasping on land)
        float gasp = 1.0F - Mth.clamp(inWater, 0.0F, 1.0F);
        float rate = 0.22F + 0.25F * gasp;
        float pump = 0.5F + 0.5F * Mth.sin(age * rate);
        this.m.throat.yScale += (0.06F + 0.1F * gasp) * pump;
        this.m.ribcage.yScale += 0.02F * pump;
        jaw.xRot += (0.025F + 0.12F * gasp) * pump;
        // the four-bar linkage: the skull swings up as the lower jaw drops
        float gape = Mth.clamp(jaw.xRot, 0.0F, 1.15F);
        head.xRot -= gape * SKULL_LIFT;
    }
}
