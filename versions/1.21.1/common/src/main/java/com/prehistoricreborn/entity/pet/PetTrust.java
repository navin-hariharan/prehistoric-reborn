package com.prehistoricreborn.entity.pet;

/**
 * Is this a threat to a small pet, and what does it do about it? The one decision every "warn / hiss / startle / flee /
 * threat display / guard the nest" path of the pets goes through ({@link SmallPetDinosaur#relationTo} sorts the
 * creature into a {@link Relation}; this class decides).
 * <ul>
 *   <li>A <b>tamed</b> pet never treats its <b>owner</b> as a threat - nor the owner's side: what the owner throws or
 *       shoots, the animal the owner rides (or that rides the owner), the owner's other tamed / imprinted animals and
 *       leashed ones, and the players on the owner's scoreboard team. No warning, no hiss, no startle, no running away,
 *       no threat display; at its nest it greets its owner (and lets them take the eggs).</li>
 *   <li>Other players get the tamed pet's warning at its nest, never its beak; a wild one pecks a player who keeps
 *       coming ({@code [aggression] carnivoresAttackPlayers}).</li>
 *   <li>Other creatures that keep coming at the nest are attacked, tamed or wild.</li>
 * </ul>
 * Pure Java (no Minecraft types) so the anim harness can test it (PetTrustTest).
 */
public final class PetTrust {
    private PetTrust() {}

    /** Who something is to the pet. */
    public enum Relation {
        /** Its owner (a tamed pet only). */
        OWNER,
        /** The owner's side: their projectiles, mount, other pets / imprinted animals, leashed animals, teammates. */
        OWNERS_SIDE,
        /** Any other player. */
        STRANGER,
        /** Any other creature. */
        CREATURE,
        /** Nothing / unknown (a sound with no maker). */
        NONE
    }

    /** What a brooding pet does about someone close to its nest. */
    public enum NestResponse {
        /** Not its business. */
        IGNORE,
        /** Its owner: a chirp and a look - the friendly reaction, never the display. */
        GREET,
        /** The threat display (arms and feathers fanned, a hiss). */
        WARN,
        /** The display, then it goes for them. */
        PECK
    }

    /** Distance (blocks) inside which an intruder that keeps coming is attacked. */
    public static final double NEST_PECK_DISTANCE = 2.5D;
    /** Distance (blocks) inside which a brooding pet greets its owner. */
    public static final double NEST_GREET_DISTANCE = 4.0D;
    /** A sound nobody is named for, this close to the owner (blocks), is taken to be the owner's. */
    public static final double OWNER_NOISE_RADIUS = 8.0D;

    /** The owner or the owner's side - for a tamed pet. */
    public static boolean trusted(boolean tame, Relation r) {
        return tame && (r == Relation.OWNER || r == Relation.OWNERS_SIDE);
    }

    /** May it treat this as a threat at all (warn, hiss, startle, flee, threat display, alarm call)? */
    public static boolean isThreat(boolean tame, Relation r) {
        return r != Relation.NONE && !trusted(tame, r);
    }

    /**
     * Does a sound from {@code source} startle / alarm it (the startle, the hiss, going over to look)? Not from its owner's
     * side, and not a sound with no known maker right beside its owner ({@code nearOwner}: within {@link #OWNER_NOISE_RADIUS}).
     * A pet told to sit stays put whatever it hears.
     */
    public static boolean startledBySound(boolean tame, boolean sitting, Relation source, boolean nearOwner) {
        if (tame && sitting) return false;
        if (trusted(tame, source)) return false;
        return !(tame && source == Relation.NONE && nearOwner);
    }

    /**
     * A brooding pet and someone {@code dist} blocks from it. {@code player}: a player in creative / spectator is ignored
     * ({@code exempt}); {@code attackPlayers}: [aggression] carnivoresAttackPlayers; {@code canAttack}: it may hit them at all
     * (not on Peaceful...).
     */
    public static NestResponse atNest(boolean tame, Relation r, boolean exempt, boolean attackPlayers, boolean canAttack, double dist) {
        if (r == Relation.NONE || exempt) return NestResponse.IGNORE;
        if (trusted(tame, r)) return r == Relation.OWNER && dist < NEST_GREET_DISTANCE ? NestResponse.GREET : NestResponse.IGNORE;
        boolean close = dist < NEST_PECK_DISTANCE;
        if (r == Relation.STRANGER) {
            // a tamed one only warns other players; a wild one pecks one who keeps coming (if the config lets it)
            return close && !tame && attackPlayers && canAttack ? NestResponse.PECK : NestResponse.WARN;
        }
        return close && canAttack ? NestResponse.PECK : NestResponse.WARN;
    }
}
