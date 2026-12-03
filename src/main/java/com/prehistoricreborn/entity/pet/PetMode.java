package com.prehistoricreborn.entity.pet;

/**
 * What a tamed small dinosaur does when it isn't fighting: its owner switches it with a right-click (sit / stand up)
 * or a sneak + right-click (follow / wander).
 */
public enum PetMode {
    /** Keeps up with its owner (PetFollowOwnerGoal), and uses its companion ability around them. */
    FOLLOW,
    /** Stays put, settled down, until told to get up (or something hurts it). */
    SIT,
    /** Free to potter about near the spot where it was told to stay (PetWanderGoal keeps it within its range). */
    WANDER;

    public String key() {
        return this.name().toLowerCase(java.util.Locale.ROOT);
    }

    public static PetMode byId(int id) {
        PetMode[] v = values();
        return id >= 0 && id < v.length ? v[id] : FOLLOW;
    }
}
