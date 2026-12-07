package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Ouranosaurus' config section ("ouranosaurus"). What it has from its cousin the Iguanodon (the thumb-spike stab,
 * standing together as a herd, the long treks) follows the Iguanodon's switches.
 */
public final class OuranosaurusConfig {
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue SAIL_DISPLAY;
    private static ConfigSpec.BooleanValue SUN_BASKING;
    private static ConfigSpec.BooleanValue HEAT_TOLERANT;
    private static ConfigSpec.BooleanValue TERRITORIAL_PAIRS;

    public static void define(ConfigSpec.Builder b) {
        b.push("ouranosaurus");
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Iguanodon has 90).").defineInRange("maxHealth", 70.0D, 4.0D, 2000.0D);
        ATTACK_DAMAGE = b.comment("Damage (the thumb-spike stab x1.4).").defineInRange("attackDamage", 7.0D, 1.0D, 200.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 3.0D, 0.0D, 30.0D);
        SAIL_DISPLAY = b.comment("The sail display: a predator coming, an intruder in its territory or a mate to court - it turns broadside,",
                "the sail flushed red, and bellows; a smaller hunter backs off and leaves it be, little animals scatter.").define("sailDisplay", true);
        SUN_BASKING = b.comment("The sun-warmed sail (the sail as a radiator): on a sunny morning it stands broadside to the sun a while, the",
                "sail flushing as it warms, and is quicker for the next two in-game hours.").define("sunBasking", true);
        HEAT_TOLERANT = b.comment("Built for the desert: in hot, dry country (deserts, badlands, savanna) the sail sheds its heat - it needs",
                "water only a third as often, and its treks happily cross the dunes.").define("heatTolerant", true);
        TERRITORIAL_PAIRS = b.comment("Territorial pairs (Jurassic World: Camp Cretaceous, \"Safe Harbor\"): a grown male and female keeping",
                "together warn off a player who comes close with the sail display, and charge one who keeps coming.").define("territorialPairs", true);
        b.pop();
    }

    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 70.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 7.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 3.0D); }
    public static boolean sailDisplay() { return Cfg.get(SAIL_DISPLAY, true); }
    public static boolean sunBasking() { return Cfg.get(SUN_BASKING, true); }
    public static boolean heatTolerant() { return Cfg.get(HEAT_TOLERANT, true); }
    public static boolean territorialPairs() { return Cfg.get(TERRITORIAL_PAIRS, true); }

    private OuranosaurusConfig() {}
}
