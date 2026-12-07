package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/** [megalosaurus] Megalosaurus bucklandii: the first dinosaur ever named (see entity/Megalosaurus). */
public final class MegalosaurusConfig {
    private static ConfigSpec.BooleanValue ATTACK_PLAYERS;
    private static ConfigSpec.BooleanValue ATTACK_VILLAGERS;
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.BooleanValue RIVER_AMBUSH;
    private static ConfigSpec.BooleanValue RAKING_CLAWS;
    private static ConfigSpec.BooleanValue SCAVENGING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;

    public static void define(ConfigSpec.Builder b) {
        b.push("megalosaurus");
        ATTACK_PLAYERS = b.comment("Whether the Megalosaurus hunts players (it hunts animals only when hungry).").define("attackPlayers", true);
        ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        RIVER_AMBUSH = b.comment("Whether, hungry, it lies in wait at the water's edge (rivers, lakes) and lunges at whatever comes to drink -",
                "the lunge from the bank strikes harder.").define("riverAmbush", true);
        RAKING_CLAWS = b.comment("Whether its short, powerful arms rake with the huge thumb claws: a claw hit tears a bleeding wound",
                "(Laceration) and hooks you, slowing you.").define("rakingClaws", true);
        SCAVENGING = b.comment("Whether, hungry, it scavenges: it smells meat lying about (dropped raw or cooked meat, rotten flesh) and eats it.")
                .define("scavenging", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Allosaurus has 110).").defineInRange("maxHealth", 100.0D, 10.0D, 2000.0D);
        ATTACK_DAMAGE = b.comment("Bite damage (the claw rake x0.75, the lunge from the bank x1.6).").defineInRange("attackDamage", 11.0D, 1.0D, 300.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 5.0D, 0.0D, 30.0D);
        b.pop();
    }

    public static boolean attackPlayers() { return Cfg.get(ATTACK_PLAYERS, true); }
    public static boolean attackVillagers() { return Cfg.get(ATTACK_VILLAGERS, true); }
    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static boolean riverAmbush() { return Cfg.get(RIVER_AMBUSH, true); }
    public static boolean rakingClaws() { return Cfg.get(RAKING_CLAWS, true); }
    public static boolean scavenging() { return Cfg.get(SCAVENGING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 100.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 11.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 5.0D); }

    private MegalosaurusConfig() {}
}
