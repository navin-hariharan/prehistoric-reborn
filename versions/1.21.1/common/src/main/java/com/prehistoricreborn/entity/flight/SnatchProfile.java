package com.prehistoricreborn.entity.flight;

/**
 * How one species snatches (see {@link FlightSnatch}). Lengths in blocks unless noted; grip points in model pixels
 * (16 = one block at model scale 1), measured on the real model in its carrying pose (the anim harness poses), so the
 * prey hangs exactly from the talons / beak tip whatever the animal's size.
 *
 * @param capacity     the weight a grown adult can lift (width x width x height of the prey's hitbox: a player 0.65,
 *                     a pig 0.73, a sheep or a goat 1.05, a cow 1.13, a chicken 0.11, a rabbit 0.08, a cat or a fox 0.25)
 * @param refScale     the model scale that capacity is for (a bigger / smaller animal lifts more / less)
 * @param smallOnly    it takes only small animals (chickens, rabbits, cats, foxes, frogs, the young), never farm stock
 * @param beakMaxLoad  loads up to this (0..1 of its capacity) go in the beak, heavier ones in the feet (1 = always the
 *                     beak, -1 = always the feet)
 * @param feetFwd      the talons in the carrying pose: forward of the animal's origin (model px)
 * @param feetUp       ... and above it (model px)
 * @param beakFwd      the beak tip in the carrying pose: forward (model px)
 * @param beakUp       ... and above (model px)
 * @param reach        how close the grip point must come to the prey to grab it (blocks, at refScale)
 * @param stalkHeight  how high above its quarry it climbs before the dive
 * @param diveSpeed    fly-target speed in the dive
 * @param carrySpeed   fly-target speed laden
 * @param maxDrop      the highest it takes prey before letting go
 * @param grabDamage   the talons / beak going in (x attack damage; players are never hurt below one health by it)
 * @param gripStrength how much struggling it takes to break free (1 = a few hard blows or a dozen presses of sneak)
 * @param playerChance chance (per decision, every two seconds) that it goes for a snatch at a player it is hunting
 * @param feedCycles   pull-and-tear cycles it feeds for at a kill with no meat left lying about (more with meat)
 * @param feedReach    how far in front of it (blocks, at refScale) its jaws reach the ground when it feeds: where it
 *                     stands to the carcass
 */
public record SnatchProfile(float capacity, float refScale, boolean smallOnly, float beakMaxLoad,
                            float feetFwd, float feetUp, float beakFwd, float beakUp,
                            double reach, double stalkHeight, double diveSpeed, double carrySpeed, double maxDrop,
                            float grabDamage, float gripStrength, float playerChance, int feedCycles, double feedReach) {
}
