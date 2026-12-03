package com.prehistoricreborn.entity.herbivore;

/**
 * What the hadrosaur rig (HadrosaurModel, the upright layer) reads from a duck-bill that can stand SENTINEL for its herd:
 * up on its hind legs, the head held high, watching while the others feed (the Lambeosaurus first). Kept to plain
 * numbers so the anim harness can drive it with a stand-in; implement it on the entity (client-smoothed from synced
 * data) and the model rises by itself.
 */
public interface HadrosaurSentinel {

    /** 0 on all fours .. 1 standing tall on watch (smoothed between ticks). */
    float sentinelStand(float partialTick);
}
