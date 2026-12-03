package com.prehistoricreborn.entity.marine;

/**
 * What a swimmer is doing in a hunt (or at the surface), synced to the client so the model can play it: the server's
 * goals set it ({@link MarineAnimal#setMarinePhase}), the client's {@link SwimAnim} blends between them.
 * Never reorder (it is synced as a byte).
 */
public enum MarinePhase {
    /** Just swimming (cruising, hovering, turning). */
    NONE,
    /** Shadowing quarry from deep water, quietly, out of sight under / behind it. */
    STALK,
    /** Going down steeply to get under the quarry (pitched down, the tail driving). */
    DIVE,
    /** The burst up from below at the quarry (flippers pinned, the wave at full power, the jaws opening). */
    CHARGE,
    /** Prey in its jaws: the thrash and roll as it drags it down. */
    DRAG,
    /** The surge out of the water onto the bank at prey at the water's edge. */
    LUNGE,
    /** Sliding / wriggling back off the bank into the water (with its catch). */
    SLIDE,
    /** Ramming a boat from below. */
    RAM,
    /** At the surface to breathe: nostrils out, the blow. */
    BREATHE;

    private static final MarinePhase[] VALUES = values();

    public static MarinePhase byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : NONE;
    }
}
