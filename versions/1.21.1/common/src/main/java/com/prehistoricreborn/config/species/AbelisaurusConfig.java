package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/** [abelisaurus] Abelisaurus comahuensis: the namesake of the abelisaurids (see entity/Abelisaurus). */
public final class AbelisaurusConfig {
    private static ConfigSpec.BooleanValue ATTACK_PLAYERS;
    private static ConfigSpec.BooleanValue ATTACK_VILLAGERS;
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.BooleanValue HEAD_SLAM;
    private static ConfigSpec.BooleanValue RENDING_BITE;
    private static ConfigSpec.BooleanValue ARMOURED_SKULL;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;

    public static void define(ConfigSpec.Builder b) {
        b.push("abelisaurus");
        ATTACK_PLAYERS = b.comment("Whether the Abelisaurus hunts players (it hunts animals only when hungry).").define("attackPlayers", true);
        ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        HEAD_SLAM = b.comment("Whether it fights with the HEAD-SLAM COMBO: a butt with its armoured head that staggers (slow, weakened),",
                "followed at once by a bite that strikes harder.").define("headSlam", true);
        RENDING_BITE = b.comment("Whether its bites tear: each one leaves a bleeding wound (Laceration), deeper with every bite.")
                .define("rendingBite", true);
        ARMOURED_SKULL = b.comment("Whether its rough, crusted skull shrugs off blows from the front (a third less damage from in front of it).")
                .define("armouredSkull", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Carnotaurus has 100, the Majungasaurus 90).").defineInRange("maxHealth", 120.0D, 10.0D, 2000.0D);
        ATTACK_DAMAGE = b.comment("Bite damage (the head-slam x1.2, the bite after it x1.3).").defineInRange("attackDamage", 12.0D, 1.0D, 300.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 7.0D, 0.0D, 30.0D);
        b.pop();
    }

    public static boolean attackPlayers() { return Cfg.get(ATTACK_PLAYERS, true); }
    public static boolean attackVillagers() { return Cfg.get(ATTACK_VILLAGERS, true); }
    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static boolean headSlam() { return Cfg.get(HEAD_SLAM, true); }
    public static boolean rendingBite() { return Cfg.get(RENDING_BITE, true); }
    public static boolean armouredSkull() { return Cfg.get(ARMOURED_SKULL, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 120.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 12.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 7.0D); }

    private AbelisaurusConfig() {}
}
