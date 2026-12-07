package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Heterodontosaurus' config section ("heterodontosaurus"). What it has from its cousin the Hypsilophodon (the herd's
 * alarm, the zig-zag sprint, its shyness, the running mate) follows the Hypsilophodon's switches.
 */
public final class HeterodontosaurusConfig {
    private static ConfigSpec.BooleanValue TAMING;
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue TUSK_DISPLAY;
    private static ConfigSpec.BooleanValue TUSK_BITE;
    private static ConfigSpec.BooleanValue OMNIVORE;
    private static ConfigSpec.BooleanValue BURROW;

    public static void define(ConfigSpec.Builder b) {
        b.push("heterodontosaurus");
        TAMING = b.comment("Whether it can be tamed (like the Hypsilophodon: sweet berries and carrots - it takes eggs too).").define("taming", true);
        NATURAL_BREEDING = b.comment("Whether a well-fed pair breeds on its own and lays eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Hypsilophodon has 10).").defineInRange("maxHealth", 8.0D, 2.0D, 200.0D);
        ATTACK_DAMAGE = b.comment("Damage of its tusk bite.").defineInRange("attackDamage", 2.5D, 0.5D, 50.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        TUSK_DISPLAY = b.comment("The tusk display: a small hunter (a fox, a cat, a wild wolf, a little meat-eating dinosaur) or a rival male",
                "that comes close is met with a gape that bares the tusks and a hiss - and backs off; a wild one stands its ground",
                "against small hunters instead of running.").define("tuskDisplay", true);
        TUSK_BITE = b.comment("The tusk bite: its bite slashes with the tusks - a bleeding wound (Laceration) that lasts a few seconds.").define("tuskBite", true);
        OMNIVORE = b.comment("The omnivore: it snaps up the bugs it finds (silverfish, endermites), eats eggs and spider eyes it comes",
                "across - and a tamed one keeps the pests away from its owner.").define("omnivore", true);
        BURROW = b.comment("The burrow: badly hurt and chased, it dives into a burrow it scrapes in soft ground and vanishes until the",
                "danger is gone; in hot, dry country it digs in through the heat of the day (the old aestivation idea).").define("burrow", true);
        b.pop();
    }

    public static boolean taming() { return Cfg.get(TAMING, true); }
    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 8.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 2.5D); }
    public static double armor() { return Cfg.getD(ARMOR, 0.0D); }
    public static boolean tuskDisplay() { return Cfg.get(TUSK_DISPLAY, true); }
    public static boolean tuskBite() { return Cfg.get(TUSK_BITE, true); }
    public static boolean omnivore() { return Cfg.get(OMNIVORE, true); }
    public static boolean burrow() { return Cfg.get(BURROW, true); }

    private HeterodontosaurusConfig() {}
}
