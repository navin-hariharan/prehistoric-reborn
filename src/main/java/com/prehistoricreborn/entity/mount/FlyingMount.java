package com.prehistoricreborn.entity.mount;

/**
 * A rideable flier (the Pteranodon - and any later one, e.g. a Quetzalcoatlus). The physics, stamina and controls live
 * in {@link RiddenFlight}; the animal keeps the synced state (flying / gliding / diving flags, stamina) and hands its
 * vanilla riding hooks to the RiddenFlight.
 *
 * <h2>How a species plugs in</h2>
 * <ol>
 *   <li>Implement this interface and vanilla's {@code PlayerRideableJumping} (the jump key is the take-off leap and,
 *       in the air, a hard wingbeat: {@code onPlayerJump} -> {@link RiddenFlight#onJumpClient},
 *       {@code handleStartJump} -> {@link RiddenFlight#onJumpServer}).</li>
 *   <li>Hold one {@code RiddenFlight} per entity, built with its {@link FlightProfile}.</li>
 *   <li>{@code getControllingPassenger()}: the saddled owner. {@code tickRidden}: {@link RiddenFlight#steerRotation}.
 *       {@code travel(Vec3)}: while ridden by the controlling player and {@link RiddenFlight#flyingNow} is true, call
 *       {@link RiddenFlight#travel} instead of walking.</li>
 *   <li>Every server tick: {@link RiddenFlight#serverTick} (stamina, landing, the gliding / diving flags for the
 *       animation, the water rule, the stamina read-out for the rider).</li>
 *   <li>Optionally cancel the mid-air dismount: {@link FlyingMountEvents} (sneaking in the air brings it down
 *       instead; you get off once it lands).</li>
 * </ol>
 */
public interface FlyingMount {
    /** Synced: in the air. */
    boolean isFlying();

    /** Server: take to the air (flying flag on, gravity off). */
    void startFlying();

    /** Server: back on the ground (flags off, gravity on). */
    void stopFlying();

    /** Server: the animation flags (synced). */
    void setGliding(boolean gliding);

    void setDiving(boolean diving);

    /** Synced flight stamina, 0..1. */
    float getFlightStamina();

    /** Server only. */
    void setFlightStamina(float stamina);

    FlightProfile flightProfile();

    /** Whether it would come down / let its rider be dropped here (true = it refuses to carry its rider into water). */
    default boolean refusesWater() {
        return true;
    }

    /** Wingbeat sound (server, played for everyone). */
    void playFlapSound();

    /** Set before a dismount this mount itself asks for (water, exhaustion, death): FlyingMountEvents lets it through. */
    void allowDismount(boolean allow);

    boolean dismountAllowed();

    /**
     * Flight characteristics. Speeds in blocks per tick.
     *
     * @param cruise        level flight with wingbeats (forward held)
     * @param maxSpeed      top speed in level flight / a shallow dive
     * @param diveSpeed     top speed in a steep dive with the wings folded (sprint)
     * @param climb         extra lift per tick while climbing on wingbeats
     * @param takeOff       upward kick of the take-off leap (at full jump power)
     * @param staminaTicks  ticks of level gliding on a full stamina bar (climbing costs extra)
     */
    record FlightProfile(double cruise, double maxSpeed, double diveSpeed, double climb, double takeOff, double staminaTicks) {
    }
}
