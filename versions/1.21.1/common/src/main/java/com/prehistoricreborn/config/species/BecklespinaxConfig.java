package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/** [becklespinax] Becklespinax altispinax: the tall-spined allosauroid of the Wealden (see entity/Becklespinax). */
public final class BecklespinaxConfig {
    private static ConfigSpec.BooleanValue ATTACK_PLAYERS;
    private static ConfigSpec.BooleanValue ATTACK_VILLAGERS;
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.BooleanValue SAIL_DISPLAY;
    private static ConfigSpec.BooleanValue SUN_BASKING;
    private static ConfigSpec.BooleanValue SAIL_DUELS;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;

    public static void define(ConfigSpec.Builder b) {
        b.push("becklespinax");
        ATTACK_PLAYERS = b.comment("Whether the Becklespinax hunts players (it hunts animals only when hungry).").define("attackPlayers", true);
        ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        SAIL_DISPLAY = b.comment("Whether it raises its SAIL in display (side-on, flushed with blood, a hiss) at what it squares up to:",
                "small creatures scatter and a smaller predator squaring up to it backs down.").define("sailDisplay", true);
        SUN_BASKING = b.comment("Whether its sail warms it (thermoregulation): on a sunny day it basks side-on to the sun and, warmed, is",
                "faster and hits harder for a while; cold (at night, in rain, in snow) and not warmed, it is sluggish.").define("sunBasking", true);
        SAIL_DUELS = b.comment("Whether two strange adults of its kind settle it by SAIL DUEL (display against display; the lesser sail -",
                "smaller, weaker, colder - gives way and leaves) instead of fighting.").define("sailDuels", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Metriacanthosaurus has 95).").defineInRange("maxHealth", 90.0D, 10.0D, 2000.0D);
        ATTACK_DAMAGE = b.comment("Bite damage (warmed by the sun x1.2).").defineInRange("attackDamage", 10.0D, 1.0D, 300.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        b.pop();
    }

    public static boolean attackPlayers() { return Cfg.get(ATTACK_PLAYERS, true); }
    public static boolean attackVillagers() { return Cfg.get(ATTACK_VILLAGERS, true); }
    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static boolean sailDisplay() { return Cfg.get(SAIL_DISPLAY, true); }
    public static boolean sunBasking() { return Cfg.get(SUN_BASKING, true); }
    public static boolean sailDuels() { return Cfg.get(SAIL_DUELS, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 90.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 10.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 4.0D); }

    private BecklespinaxConfig() {}
}
