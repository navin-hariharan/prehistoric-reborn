package com.prehistoricreborn.entity.mount;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * A rideable WALKING animal (the Woolly Mammoth first; meant for the Elasmotherium, the Paraceratherium and any later
 * one) - the ground counterpart of {@link FlyingMount}. The controls, the stamina, the sprint charge, the seats, the
 * saddle / sit / mount interaction and the bond with its friend all live in {@link RiddenWalk}; the animal keeps the
 * synced state (saddled, sitting, owner, stamina, the charge flag for the animation) and hands its vanilla riding hooks
 * to the RiddenWalk. Its numbers are one {@link WalkMountProfile} constant.
 *
 * <h2>Taming (the same for every ground mount)</h2>
 * A lab-hatched calf imprints on the player who hatches it (HerbivoreDinosaur#imprintOn: its FRIEND). The friend bonds
 * with it by hand-feeding its favourite food ({@link WalkMountProfile#tamingFood}, {@link WalkMountProfile#bondFeeds}
 * times or a few more) - then it is tamed: its OWNER. A tamed adult takes a saddle (right-click with it) and its owner
 * rides it (right-click); shears take the saddle off. Sneak + right-click: sit (stay) / follow. A second player may
 * climb on behind (the other seats) while the owner holds the reins.
 *
 * <h2>How a species plugs in (a few lines - see Mammoth for the whole of it)</h2>
 * <ol>
 *   <li>{@code implements GroundMount, PlayerRideableJumping} (and OwnableEntity for vanilla's pet code), with a
 *       {@code static final WalkMountProfile} and a field {@code final RiddenWalk ride = new RiddenWalk(this)}.</li>
 *   <li>Synced data: a flags byte (saddled, sitting, charging), the owner (OPTIONAL_UUID) and the stamina (FLOAT) - the
 *       getters / setters below. Save / load them, plus {@code ride.save(tag)} / {@code ride.load(tag)} (the bond).</li>
 *   <li>Vanilla hooks, one line each: {@code getControllingPassenger() -> ride.controller()},
 *       {@code canAddPassenger -> ride.canAddPassenger(p)}, {@code positionRider -> ride.positionRider(p, cb)},
 *       {@code tickRidden -> ride.steer(player)}, {@code getRiddenInput -> ride.input(player)},
 *       {@code getRiddenSpeed -> ride.speed(player)}, {@code canSprint() -> true},
 *       {@code getDismountLocationForPassenger -> ride.dismountSpot(p)} (off to its side, not from the top of its back), {@code travel -> ride.beforeTravel()
 *       then super}, {@code onPlayerJump / canJump / handleStartJump -> ride.jumpClient / canJump / jumpServer}.</li>
 *   <li>{@code tick()}: {@code ride.tick()} (both sides: the ridden step height, the client's buoyancy);
 *       {@code customServerAiStep()}: {@code ride.serverTick()} (stamina, the charge ploughing mobs aside, pushing
 *       through leaves and snow - only with mobGriefing - and the rider's stamina read-out).</li>
 *   <li>{@code mobInteract}: first {@code ride.interact(player, hand)} (null = not a riding matter: carry on with the
 *       species' own); a calf's food: {@code ride.feedToBond(player, stack, isFriend)}.</li>
 *   <li>Goals: {@code new RiddenWalk.RiddenGoal(this)} at priority 0 (the AI keeps still while it is steered),
 *       {@code new RiddenWalk.SitGoal(this)} and {@code new RiddenWalk.FollowOwnerGoal(this, speed)}; drop the target
 *       while ridden ({@code ride.blocksTarget()}).</li>
 *   <li>Lang (shared): message.prehistoricreborn.ride.* (tamed, bond, saddled, sit, follow, stamina, exhausted,
 *       not_owner, seat_taken, too_young).</li>
 * </ol>
 */
public interface GroundMount {
    WalkMountProfile walkProfile();

    RiddenWalk riddenWalk();

    boolean isSaddled();

    void setSaddled(boolean saddled);

    boolean isSitting();

    void setSitting(boolean sitting);

    /** Synced: tamed (has an owner). */
    boolean isTame();

    @Nullable
    UUID getOwnerUUID();

    /** Server: becomes this player's (the bond is made). */
    void tame(Player player);

    default boolean isOwnedBy(@Nullable Entity e) {
        UUID owner = this.getOwnerUUID();
        return e != null && owner != null && owner.equals(e.getUUID());
    }

    /** Synced riding stamina, 0..1. */
    float getRideStamina();

    /** Server only. */
    void setRideStamina(float stamina);

    /** Synced: charging with its rider (sprinting, ploughing through) - for the animation and sounds. */
    boolean isRiddenCharging();

    void setRiddenCharging(boolean charging);

    /** Seat offsets scale (its size now / the adult size the profile's seats are measured at). */
    default float seatScale() {
        return 1.0F;
    }

    /** Whether it may be ridden at all right now (a config switch, a calf...). */
    default boolean canBeRidden() {
        return true;
    }

    /** The jump key when the profile can't jump (server; power 0..100): the species' own move - a trumpet, a stomp. */
    default void onRiderAction(int power) {
    }

    /** It ploughed into this mob in its charge (server, after the knock aside): the species' own extra. */
    default void onChargeHit(LivingEntity victim) {
    }

    /** Stamina drains this much faster now (heat, a heavy load...). */
    default float staminaDrain() {
        return 1.0F;
    }

    /** Whether the charge may plough into this one (never its rider, its owner's side, its own kind...). */
    default boolean mayChargeInto(LivingEntity e) {
        return true;
    }
}
