package com.prehistoricreborn.entity.ecology;

/**
 * The size arithmetic of the food chain, free of any Minecraft class so it can be unit-checked on its own
 * (tools/foodchain_check). Every size is a real, scaled hitbox: width and height in blocks, as
 * {@code getBbWidth() / getBbHeight()} report them (hatchlings, the SCALE attribute and the genes are already in them).
 * <ul>
 *   <li><b>area</b> = width x height: the side-on silhouette, what the predators compare (the mod's rule since the
 *       first hunters: "under 60 % of my area is prey").</li>
 *   <li><b>weight</b> = width x width x height: the body volume, what a flier has to lift (a player 0.65, a sheep 1.05,
 *       a cow 1.13, a chicken 0.11, a rabbit 0.08, a Dimorphodon 0.07).</li>
 * </ul>
 */
public final class FoodChainRules {
    private FoodChainRules() {}

    /** How a creature sits in the food chain as prey (from the entity type tags, or its size for unknown mobs). */
    public enum PreyTier { NONE, SMALL, MEDIUM, LARGE, FISH }

    /** A flier only ever carries something clearly smaller than itself: under this share of its own body volume. */
    public static final float CARRY_MAX_SHARE = 0.75F;
    /** Untagged modded animals: weight thresholds for the size fallback (a rabbit / fox / cat is small, a sheep medium). */
    public static final float SMALL_WEIGHT = 0.3F;
    public static final float MEDIUM_WEIGHT = 1.2F;
    /** A wolf, fox or cat only goes for a dinosaur under half its own size (a Compsognathus, a hatchling). */
    public static final float HUNTER_MAX_SHARE = 0.45F;

    public static float area(float w, float h) {
        return w * h;
    }

    public static float weight(float w, float h) {
        return w * w * h;
    }

    /** Size fallback for a mob in none of the prey tags. */
    public static PreyTier tierBySize(float w, float h) {
        float wt = weight(w, h);
        if (wt < SMALL_WEIGHT) return PreyTier.SMALL;
        if (wt < MEDIUM_WEIGHT) return PreyTier.MEDIUM;
        return PreyTier.LARGE;
    }

    /**
     * Is this prey the right size for this predator (hunger, reach and edibility are judged elsewhere)?
     * <ul>
     *   <li>SMALL (a chicken, a rabbit, a fox...): anything up to its own size;</li>
     *   <li>MEDIUM (a pig, a sheep, a goat, a wolf): up to a quarter bigger than itself - a Velociraptor takes a sheep -
     *       but not for the very small hunters (under 0.8 area: a Compsognathus, a Microraptor);</li>
     *   <li>LARGE (a cow, a horse, a camel, a polar bear, a sniffer): under 90 % of its size, and only for a hunter at least
     *       a block wide (a Carnotaurus takes a horse, a Dilophosaurus doesn't);</li>
     *   <li>FISH: up to its own size;</li>
     *   <li>NONE (untagged): the mod's original rule - under 60 % of its area and narrower than 2.5 blocks.</li>
     * </ul>
     */
    public static boolean preyFits(PreyTier tier, float predW, float predH, float preyW, float preyH) {
        float mine = area(predW, predH);
        float theirs = area(preyW, preyH);
        return switch (tier) {
            case SMALL, FISH -> theirs <= mine;
            case MEDIUM -> mine >= 0.8F && theirs <= mine * 1.25F;
            case LARGE -> predW >= 1.0F && theirs <= mine * 0.9F;
            case NONE -> preyW < 2.5F && theirs < mine * 0.6F;
        };
    }

    /**
     * Would this predator take on a hostile mob of this size? A monster up to 1.6x its area if it comes close or goes
     * for it (a Velociraptor fights a zombie, a Compsognathus only a silverfish); a big foe (an iron golem, a ravager, a
     * hoglin) only when it is clearly the bigger animal (the foe under 70 % of its area) - or, if the foe goes for it, up
     * to 1.5x its area.
     */
    public static boolean takesOnFoe(boolean apex, boolean comingForIt, boolean close, float predW, float predH, float foeW, float foeH) {
        float mine = area(predW, predH);
        float theirs = area(foeW, foeH);
        if (apex) return comingForIt && theirs <= mine * 1.5F || close && theirs <= mine * 0.7F;
        return (comingForIt || close) && theirs <= mine * 1.6F;
    }

    /** A wolf / fox / cat / polar bear going for a dinosaur: only one under half its own area (0.45). */
    public static boolean hunterTakes(float hunterW, float hunterH, float dinoW, float dinoH) {
        return area(dinoW, dinoH) <= area(hunterW, hunterH) * HUNTER_MAX_SHARE;
    }

    /**
     * The fliers' carry rule: the victim must be clearly smaller than the flier itself (under 3/4 of its body volume)
     * AND within what its wings can lift ({@code capacity}, already scaled to its size).
     */
    public static boolean flierCanCarry(float flierW, float flierH, float capacity, float victimW, float victimH) {
        float v = weight(victimW, victimH);
        return v < weight(flierW, flierH) * CARRY_MAX_SHARE && v <= capacity;
    }
}
