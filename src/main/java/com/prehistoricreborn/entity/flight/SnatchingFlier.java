package com.prehistoricreborn.entity.flight;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A flying hunter that can snatch prey: dive on it, grab it in its feet or beak, carry it up and drop it from a height,
 * then come down to feed on the kill. The whole routine lives in {@link FlightSnatch} (one per animal, run by
 * {@link FlightSnatchGoal}); the animal supplies its own flight (the methods it already has: take off, land, steer
 * toward a fly target...), its {@link SnatchProfile} and the synced {@link SnatchPhase} for the animation.
 *
 * <h2>How a species plugs in</h2>
 * <ol>
 *   <li>Implement this interface (an {@code IndominusRex} subclass with its own flight: Pteranodon, Quetzalcoatlus,
 *       Mutadon, Dimorphodon). Keep the {@link FlightSnatch} in a field WITHOUT an initializer and create it lazily in
 *       {@link #snatch()} (goals are registered inside the Mob constructor, before field initializers run).</li>
 *   <li>Define a synced byte for the phase ({@link #getSnatchPhase} / {@link #setSnatchPhase}).</li>
 *   <li>{@code registerGoals}: {@code addGoal(0, new FlightSnatchGoal(this))}.</li>
 *   <li>Riding hooks (the prey rides the flier, so both sides move it smoothly every tick): in {@code positionRider}
 *       call {@link FlightSnatch#positionVictim} for the carried prey; {@code getDismountLocationForPassenger} ->
 *       {@link FlightSnatch#dismountSpot}; {@code getControllingPassenger} must never return the prey;
 *       {@code shouldRiderSit} false while carrying (it hangs, it doesn't sit); {@code canRiderInteract} true while
 *       carrying (so a player in its grip can hit it).</li>
 *   <li>{@code hurt}: {@link FlightSnatch#onHurt}; {@code die}: {@link FlightSnatch#onDeath}; client {@code tick}:
 *       {@link FlightSnatch#clientTick}; its steering: slow down and climb less by {@link #getFlightLoad()}.</li>
 *   <li>The model: the species' Poser runs {@code SnatchAnimator} with {@link FlightSnatch#pose()}.</li>
 * </ol>
 * Players who are dropped (or break free, or are let go when it is killed) never die of the fall: {@link SnatchEvents}.
 */
public interface SnatchingFlier {

    /** Its snatch routine (lazily created: see the class comment). */
    FlightSnatch snatch();

    /** How it snatches: what it can lift, how it holds it, how it dives and feeds. */
    SnatchProfile snatchProfile();

    /** Config: whether it snatches at all. */
    boolean snatchEnabled();

    /** Config (and species): whether it snatches players. */
    boolean snatchesPlayers();

    /** Not tamed, not ridden, not sitting... (the species' own conditions). */
    boolean canSnatchNow();

    /** Whether it would rather snatch this than deal with it its own way (the Quetzalcoatlus swallows small prey
     *  whole on the ground instead). */
    default boolean prefersToSnatch(LivingEntity e) {
        return true;
    }

    // ---- its own flight (the species already has these)

    boolean isFlying();

    void takeOff();

    void land();

    void setFlyTarget(Vec3 target, double speed);

    void setDiving(boolean diving);

    /** Top of the ground (or water surface, or treetops) under a point. */
    int groundBelow(double x, double z);

    /** 0..1 */
    float getFlightStamina();

    /** How heavy its load is now, 0..1 (its steering flies slower and climbs less, and it flaps harder). */
    float getFlightLoad();

    void setFlightLoad(float load);

    // ---- what it holds, and the synced phase

    /** The prey it holds (riding it), or null. */
    @Nullable
    LivingEntity getCarried();

    SnatchPhase getSnatchPhase();

    void setSnatchPhase(SnatchPhase phase);

    // ---- the species' touches

    /** Its talons / beak going in (the IndominusRex hurtOne: damage = attack damage x mul). */
    void snatchHurt(LivingEntity target, float damageMul);

    /** Its cry as it strikes / grabs. */
    void playSnatchCry();
}
