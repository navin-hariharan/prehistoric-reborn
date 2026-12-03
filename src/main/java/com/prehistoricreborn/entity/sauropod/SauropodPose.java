package com.prehistoricreborn.entity.sauropod;

/**
 * What the SAUROPOD animation layer (client/model/SauropodAnimator, called from every QuadrupedModel) reads from a
 * long-necked giant, besides the shared IndominusAnimState. Implemented by {@link SauropodDinosaur} (client-smoothed
 * from its synced data); kept to plain numbers so the anim harness can drive it with a stand-in.
 */
public interface SauropodPose {

    /** 0 standing on all fours .. 1 reared right up on the hind legs (smoothed). */
    float rearAmount(float partialTick);

    /**
     * Where the neck carries the head: -1 down to the ground (grazing, drinking), 0 its normal high carriage, 1 stretched
     * up as high as it reaches standing (tree-top browsing, reaching for food held up to it). Smoothed.
     */
    float neckReach(float partialTick);

    /** Progress 0..1 of a sneeze (the Jurassic Park sneeze), or -1. */
    float sneezeProgress(float partialTick);

    /** Progress 0..1 of its call (the herd song: neck up, mouth open, the throat swelling), or -1. */
    float songProgress(float partialTick);

    /** How far it rears up at full height (radians, about the hip joint). */
    default float maxRearAngle() {
        return 0.62F;
    }

    /**
     * Total bend of the neck chain (radians) that takes the head from its normal carriage down to the ground: a neck
     * carried steeply up (the Brachiosaurus) needs a lot; one carried out level (the Diplodocus) much less.
     */
    default float neckDownBend() {
        return 2.2F;
    }
}
