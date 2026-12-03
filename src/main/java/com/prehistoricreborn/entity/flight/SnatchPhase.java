package com.prehistoricreborn.entity.flight;

/**
 * The stages of a flier's snatch ({@link FlightSnatch}), in order. The current one is synced to clients (one byte,
 * the ordinal) so the model can play the matching animation ({@link SnatchPose}).
 * <p>
 * Pure Java: the animation harness compiles it.
 */
public enum SnatchPhase {
    /** Not snatching: the species' own behaviour runs. */
    NONE,
    /** On the wing, climbing into position above and behind the quarry. */
    STALK,
    /** Wings tucked, falling on the quarry; feet (or beak) thrown forward to grab. */
    DIVE,
    /** Contact: the wings flare to brake, the feet / beak close on it, hard wingbeats lift it off. */
    GRAB,
    /** Laden flight: climbing with the prey to the drop height (heavy, hard wingbeats; the prey dangles). */
    CARRY,
    /** The release: feet / jaws open, the wings sweep up as the weight falls away. */
    DROP,
    /** Circling above, watching the prey fall. */
    WATCH,
    /** Coming down to the carcass (or to the prey that survived the fall). */
    DESCEND,
    /** On the ground beside prey that survived the fall: finishing it with beak / jaws. */
    FINISH,
    /** On the ground at the carcass: pulling, tearing and swallowing. */
    FEED;

    private static final SnatchPhase[] VALUES = values();

    public static SnatchPhase byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : NONE;
    }

    /** It has the victim in its grip (the prey rides it). */
    public boolean holding() {
        return this == GRAB || this == CARRY;
    }

    /** In the air for this stage. */
    public boolean airborne() {
        return this == STALK || this == DIVE || this == GRAB || this == CARRY || this == DROP || this == WATCH || this == DESCEND;
    }
}
