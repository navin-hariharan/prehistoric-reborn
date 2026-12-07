package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/** [moros] Moros intrepidus: the small, long-legged early tyrannosaur (see entity/Moros). */
public final class MorosConfig {
    private static ConfigSpec.BooleanValue ATTACK_PLAYERS;
    private static ConfigSpec.BooleanValue ATTACK_VILLAGERS;
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.BooleanValue SPRINT_BURSTS;
    private static ConfigSpec.BooleanValue HARRIER;
    private static ConfigSpec.BooleanValue HIT_AND_RUN;
    private static ConfigSpec.BooleanValue STOWAWAY;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;

    public static void define(ConfigSpec.Builder b) {
        b.push("moros");
        ATTACK_PLAYERS = b.comment("Whether the Moros hunts players (by the small hunters' rule: a pack of them, or a hurt or sleeping player;",
                "always when provoked).").define("attackPlayers", true);
        ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        SPRINT_BURSTS = b.comment("Whether it runs its quarry down in SPRINT BURSTS (the fastest of the tyrants: long legs built for speed) -",
                "a few seconds far faster than a sprinting player, then a breather.").define("sprintBursts", true);
        HARRIER = b.comment("Whether a long chase WEARS ITS QUARRY DOWN (the harrier): the longer it (and its pack) keeps after something,",
                "the slower and hungrier the quarry gets.").define("harrier", true);
        HIT_AND_RUN = b.comment("Whether it fights big things hit-and-run: a slashing bite, then a dart back out of reach before the next.")
                .define("hitAndRun", true);
        STOWAWAY = b.comment("Whether it climbs into empty boats and minecarts and hides there (the Jurassic World Dominion stowaway):",
                "it rides along wherever the vehicle goes and bursts out at whatever comes close.").define("stowaway", true);
        MAX_HEALTH = b.comment("Max health of an adult (the T. rex has 140; the Guanlong 24).").defineInRange("maxHealth", 26.0D, 4.0D, 500.0D);
        ATTACK_DAMAGE = b.comment("Bite damage (a stowaway's surprise bite x1.5).").defineInRange("attackDamage", 5.0D, 1.0D, 100.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 1.0D, 0.0D, 30.0D);
        b.pop();
    }

    public static boolean attackPlayers() { return Cfg.get(ATTACK_PLAYERS, true); }
    public static boolean attackVillagers() { return Cfg.get(ATTACK_VILLAGERS, true); }
    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static boolean sprintBursts() { return Cfg.get(SPRINT_BURSTS, true); }
    public static boolean harrier() { return Cfg.get(HARRIER, true); }
    public static boolean hitAndRun() { return Cfg.get(HIT_AND_RUN, true); }
    public static boolean stowaway() { return Cfg.get(STOWAWAY, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 26.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 5.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 1.0D); }

    private MorosConfig() {}
}
