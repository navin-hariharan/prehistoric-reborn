package com.prehistoricreborn.entity.herbivore;

/**
 * What the shared FEEDING animation layer (client/model/FeedingAnimator - applied by QuadrupedModel, HadrosaurModel,
 * the SauropodAnimator's models and, through BipedFeedPoser, the two-legged plant-eaters' renderers) reads from an
 * animal eating a plant: where the plant is and how far into the meal it is. Implemented by {@link HerbivoreDinosaur}
 * and the small pets (entity/pet/SmallPetDinosaur) through a {@link FeedTarget}, client-smoothed from synced data.
 * Kept to plain numbers so the anim harness can drive it with a stand-in.
 */
public interface FeedingPose {

    /** 0..1: how far it is aiming its mouth at a plant (eased in when a meal starts, out when it ends; 0 = no plant). */
    float feedAim(float partialTick);

    /**
     * The plant's bite point in the MODEL's own frame (model units, 16 = a block at model scale 1: x to the animal's
     * left, y down with the ground at y = 24, z backwards - the front is -z), at this partial tick. Returns false (and
     * leaves {@code out} alone) when there is no plant.
     */
    boolean feedTarget(float partialTick, float[] out);

    /** Ticks into the current meal ({@link FeedingCycle}), with the partial tick. */
    float mealTime(float partialTick);

    /** How it eats this plant: a {@link FeedingCycle.Style} ordinal. */
    int feedStyle();
}
