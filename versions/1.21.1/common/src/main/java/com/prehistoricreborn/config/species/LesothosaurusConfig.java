package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Lesothosaurus' config section ("lesothosaurus"). What it has from its cousin the Hypsilophodon (the flock's
 * lookout and alarm, the zig-zag sprint, the running mate and the forager) follows the Hypsilophodon's switches.
 */
public final class LesothosaurusConfig {
    private static ConfigSpec.BooleanValue TAMING;
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue SENTINEL;
    private static ConfigSpec.BooleanValue SPRINT;
    private static ConfigSpec.BooleanValue DROUGHT_SLEEP;

    public static void define(ConfigSpec.Builder b) {
        b.push("lesothosaurus");
        TAMING = b.comment("Whether it can be tamed (like the Hypsilophodon: sweet berries and carrots).").define("taming", true);
        NATURAL_BREEDING = b.comment("Whether a well-fed pair breeds on its own and lays eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Hypsilophodon has 10).").defineInRange("maxHealth", 6.0D, 2.0D, 200.0D);
        ATTACK_DAMAGE = b.comment("Damage of its kick.").defineInRange("attackDamage", 1.0D, 0.5D, 50.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        SENTINEL = b.comment("The sentinel: the flock's alarm call warns every plant-eater about - the other small plant-eaters and the",
                "grazing animals (cows, sheep, horses...) run, the big plant-eaters turn to face the danger.").define("sentinel", true);
        SPRINT = b.comment("The sprint: very fast and very skittish - it bolts from further off, and running for its life it puts on",
                "a burst of speed.").define("sprint", true);
        DROUGHT_SLEEP = b.comment("The drought sleep (two Lesothosaurus were found curled up together - perhaps sleeping out a drought): in",
                "hot, dry country the flock lies up through the heat of the day, huddled in pairs in scrapes, and is",
                "hard to hurt while it sleeps it out (Resistance).").define("droughtSleep", true);
        b.pop();
    }

    public static boolean taming() { return Cfg.get(TAMING, true); }
    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 6.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 1.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 0.0D); }
    public static boolean sentinel() { return Cfg.get(SENTINEL, true); }
    public static boolean sprint() { return Cfg.get(SPRINT, true); }
    public static boolean droughtSleep() { return Cfg.get(DROUGHT_SLEEP, true); }

    private LesothosaurusConfig() {}
}
