package com.prehistoricreborn.entity.swim;

/** One animal's swimming bookkeeping (server side; not saved - a reload just starts a fresh swim). */
public final class SwimState {
    /** Ticks swimming with nothing to do (no quarry, no route): a real swimmer leaves the water after its linger. */
    int idleTicks;
    /** Ticks left of a free dive (the Spinosaurus cruising under water); 0 = at the surface. */
    int diveTicks;
    /** Cooldown before the next free dive. */
    int diveCooldown = 200;
    /** Ticks left of a haul up the bank (it keeps rising for a moment once it has a foot on the edge). */
    int haulTicks;
    /** The top of the bank it is hauling itself onto (its feet go up to here), and the way it faces it (radians). */
    double haulTop;
    float haulYaw;
    /** Hauling itself up a bank right now (the debug log). */
    public boolean haulActive() {
        return this.haulTicks > 0;
    }

    /** The path-finding cost of water was set for this animal. */
    boolean malusSet;
}
