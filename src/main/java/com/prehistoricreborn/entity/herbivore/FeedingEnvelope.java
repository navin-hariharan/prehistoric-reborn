package com.prehistoricreborn.entity.herbivore;

import java.util.HashMap;
import java.util.Map;

/**
 * Where a species' mouth can get to: its FEEDING ENVELOPE, measured from its real model by the anim harness
 * (tools/anim_harness FeedProbe: the feeding animation's head-aiming is asked to reach targets on a grid in front of the
 * animal - at the ground, at mid height, up high - and a target counts as reached when the mouth gets within a
 * fraction of a block of it, with everything the animal can do: neck, head, the trunk bent down or stretched up, a
 * hadrosaur up on its hind legs). Stored in model units (16 = a block at model scale 1) for the adult model: the
 * server scales it by the animal's size (a hatchling's envelope is a hatchling's).
 * <p>
 * For each height (model units above the ground, rising) the band of forward distances (from the animal's centre)
 * where the mouth reaches; NaN where it doesn't. The sauropods use their own body plan instead
 * (SauropodDinosaur.SauropodBody: the neck at the ground, carried, stretched up, and rearing).
 */
public record FeedingEnvelope(float[] heights, float[] near, float[] far) {

    private static final Map<String, FeedingEnvelope> BY_SPECIES = new HashMap<>();

    static {
        FeedingEnvelopeData.fill(BY_SPECIES);
    }

    /** The measured envelope of a species (its entity id path, e.g. "triceratops"), or null. */
    public static FeedingEnvelope of(String species) {
        return BY_SPECIES.get(species);
    }

    /**
     * Where an animal's mouth reaches a plant this high above its feet (blocks, at its present size): {near, far} distances
     * from its centre, or null (out of reach, or no envelope known for it). A herbivore answers itself
     * (HerbivoreDinosaur#feedReach: a sauropod from its body plan).
     */
    public static double[] reach(com.prehistoricreborn.entity.IndominusRex e, double height) {
        if (e instanceof HerbivoreDinosaur h) return h.feedReach(height);
        FeedingEnvelope env = of(net.minecraft.world.entity.EntityType.getKey(e.getType()).getPath());
        if (env == null) return null;
        float k = e.sizeScale() / 16.0F;
        float[] band = env.band((float) (height / k));
        return band == null ? null : new double[] {band[0] * k, band[1] * k};
    }

    /** The highest it reaches (model units above the ground). */
    public float top() {
        for (int i = this.heights.length - 1; i >= 0; i--) if (!Float.isNaN(this.near[i])) return this.heights[i];
        return 0.0F;
    }

    /**
     * The band of forward distances (model units) where its mouth reaches this height, interpolated between the measured
     * rows: {near, far}, or null if it can't reach this height.
     */
    public float[] band(float h) {
        float[] hs = this.heights;
        if (hs.length == 0 || h < hs[0] - 2.0F || h > hs[hs.length - 1] + 2.0F) return null;
        int i = 0;
        while (i < hs.length - 2 && h > hs[i + 1]) i++;
        float t = hs[i + 1] == hs[i] ? 0.0F : Math.max(0.0F, Math.min(1.0F, (h - hs[i]) / (hs[i + 1] - hs[i])));
        float n0 = this.near[i], n1 = this.near[i + 1], f0 = this.far[i], f1 = this.far[i + 1];
        if (Float.isNaN(n0) && Float.isNaN(n1)) return null;
        if (Float.isNaN(n0)) {
            if (t < 0.5F) return null;
            return new float[] {n1, f1};
        }
        if (Float.isNaN(n1)) {
            if (t > 0.5F) return null;
            return new float[] {n0, f0};
        }
        return new float[] {n0 + (n1 - n0) * t, f0 + (f1 - f0) * t};
    }
}
