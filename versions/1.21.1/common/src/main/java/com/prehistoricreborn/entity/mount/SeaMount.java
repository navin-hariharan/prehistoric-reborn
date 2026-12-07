package com.prehistoricreborn.entity.mount;

/**
 * A tameable, rideable SEA animal on the swimmer framework (entity/marine/MarineAnimal): the Plesiosaurus and the
 * Ichthyosaurus - the sea counterpart of {@link TamedFlier} / {@link GroundMount}. Everything lives in one
 * {@link SeaTaming} the animal holds (taming, the saddle, sit / follow, defending its owner, the ridden swim and its
 * stamina, the rider's breath rule); the animal keeps three synced values (owner, flags, stamina) and hands its vanilla
 * hooks over.
 *
 * <h2>How a species plugs in (see Plesiosaurus for the whole of it)</h2>
 * <ol>
 *   <li>{@code extends MarineAnimal implements SeaMount, OwnableEntity, PlayerRideableJumping}; three synced values
 *       ({@link SeaTaming#define}): the owner (OPTIONAL_UUID), the flags (BYTE) and the ride stamina (FLOAT).</li>
 *   <li>{@code seaTaming()} made on first use (registerGoals runs inside the super constructor), with its
 *       {@link SeaTaming.Settings} and {@link SeaTaming.RideProfile}.</li>
 *   <li>Goals: {@code SeaMountGoals.addTo(this, goalSelector, targetSelector)} after {@code super.registerGoals()}.</li>
 *   <li>Vanilla hooks, one line each: {@code getControllingPassenger -> controller()}, {@code positionRider},
 *       {@code tickRidden -> steerRotation}, {@code getRiddenInput -> Vec3.ZERO}, {@code travel -> travel() || super},
 *       {@code onPlayerJump / canJump / handleStartJump}, {@code getDismountLocationForPassenger -> dismountSpot},
 *       {@code mobInteract -> interact() ?: super}, {@code handleEntityEvent}, {@code isAlliedTo -> spares},
 *       {@code tick -> tick()}, {@code customServerAiStep -> serverTick()}, save / load, {@code die -> dropSaddle}.</li>
 *   <li>Hatching: HatchedEggItem and the egg block's onHatched call {@link SeaTaming#imprintOn}.</li>
 * </ol>
 */
public interface SeaMount {
    SeaTaming seaTaming();

    /** Synced riding stamina, 0..1 (sprinting, the surge, the leap). */
    float getRideStamina();

    /** Server only. */
    void setRideStamina(float stamina);

    /** Server: its species' move on the jump key (the Ichthyosaurus' leap is built in: RideProfile#leap). */
    default void onRiderJump(int power) {
    }

    /** The extra vertical drift of its ridden swim (blocks a tick: the Plesiosaurus' swallowed stones sink it). */
    default double riddenBallast() {
        return 0.0D;
    }
}
