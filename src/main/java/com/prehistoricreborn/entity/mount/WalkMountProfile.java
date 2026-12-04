package com.prehistoricreborn.entity.mount;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * How a {@link GroundMount} rides: speeds, the sprint charge, climbing, stamina, the seats, and how it is won over and
 * saddled. One immutable profile per species (a constant); {@link RiddenWalk} reads it every tick.
 *
 * @param walk          ridden walking speed (x the animal's MOVEMENT_SPEED attribute)
 * @param sprint        ridden sprinting speed (x MOVEMENT_SPEED) - the CHARGE while it has stamina
 * @param backward      speed backing up (x walk)
 * @param turnRate      most degrees a tick it turns toward where the rider looks (a heavy animal turns slowly)
 * @param jump          the jump's upward kick at full power (0 = it can't jump: the jump key is the species'
 *                      {@link GroundMount#onRiderAction rider action} instead - a trumpet, a stomp...)
 * @param stepHeight    blocks it walks straight up while ridden (STEP_HEIGHT while it carries a rider)
 * @param staminaTicks  ticks of sprinting on a full stamina bar (it recovers walking or standing)
 * @param chargeKnock   how hard the charge throws aside what it runs into (0 = it doesn't plough through mobs)
 * @param chargeDamage  damage dealt to each mob it ploughs aside
 * @param chargeMaxSize the biggest mob it ploughs aside, as a fraction of its own hitbox (width x height)
 * @param seats         the seats, front (the rider's, who steers) first: forward / up / side offsets in blocks for the
 *                      adult at full size ({@link GroundMount#seatScale} scales them)
 * @param swims         it carries its rider through deep water (swimming, the rider's head kept above it) - false: it
 *                      won't walk into water deeper than its legs
 * @param tamingFood    the favourite food that bonds an imprinted calf (or the adult it grew into) to its friend
 * @param bondFeeds     how many hand-fed {@code tamingFood} make the bond (at least; each animal adds up to 3 more)
 * @param saddle        the item that saddles it (and is dropped when shears take the saddle off / it dies)
 */
public record WalkMountProfile(double walk, double sprint, double backward, float turnRate, double jump, double stepHeight,
                               double staminaTicks, double chargeKnock, float chargeDamage, float chargeMaxSize,
                               List<Seat> seats, boolean swims, Item tamingFood, int bondFeeds, Item saddle) {

    /** A seat on its back: blocks forward of / above its feet / to its left, for the adult at full size. */
    public record Seat(double forward, double up, double side) {
    }

    /** Number of riders it carries (the first one steers). */
    public int seatCount() {
        return this.seats.size();
    }

    /** A plain one-seat riding animal with a vanilla saddle (for quick wiring; tune the rest as needed). */
    public static WalkMountProfile simple(double walk, double sprint, double stepHeight, Seat seat, Item tamingFood) {
        return new WalkMountProfile(walk, sprint, 0.35D, 8.0F, 0.0D, stepHeight, 600.0D, 0.6D, 2.0F, 0.35F, List.of(seat), false,
                tamingFood, 4, Items.SADDLE);
    }
}
