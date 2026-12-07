package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Elaphrosaurus' config section ("elaphrosaurus"). What it has from the Gallimimus (the flock that turns together,
 * the stampede and its leaps, racing riders, the kick, snapping up bugs) follows the Gallimimus' switches.
 */
public final class ElaphrosaurusConfig {
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue SPRINTER;
    private static ConfigSpec.BooleanValue DODGE;
    private static ConfigSpec.DoubleValue DODGE_CHANCE;
    private static ConfigSpec.BooleanValue SCAVENGES_ITEMS;
    private static ConfigSpec.BooleanValue SNATCHES_FROM_HAND;

    public static void define(ConfigSpec.Builder b) {
        b.push("elaphrosaurus");
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Gallimimus has 30).").defineInRange("maxHealth", 24.0D, 2.0D, 1000.0D);
        ATTACK_DAMAGE = b.comment("Kick damage (the Gallimimus has 5).").defineInRange("attackDamage", 4.0D, 0.5D, 100.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        SPRINTER = b.comment("The fastest runner: running flat out (fleeing, or racing a rider) it sprints faster still - it outruns a",
                "horse, and races ahead of a rider and cuts across in front.").define("sprinter", true);
        DODGE = b.comment("The nimble dodge: awake and on its feet it may sidestep an arrow (or a lunge up close) with a quick hop.")
                .define("dodge", true);
        DODGE_CHANCE = b.comment("The chance it sidesteps an arrow or other projectile (a melee lunge: half of this).")
                .defineInRange("dodgeChance", 0.4D, 0.0D, 1.0D);
        SCAVENGES_ITEMS = b.comment("Opportunistic snatching: it runs over to food lying on the ground (meat, fish, berries, seeds, eggs,",
                "bread...) and gobbles it up.").define("scavengesItems", true);
        SNATCHES_FROM_HAND = b.comment("... and a wild one snatches food out of a player's hand when it gets the chance - then bolts.")
                .define("snatchesFromHand", true);
        b.pop();
    }

    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 24.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 4.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 0.0D); }
    public static boolean sprinter() { return Cfg.get(SPRINTER, true); }
    public static boolean dodge() { return Cfg.get(DODGE, true); }
    public static double dodgeChance() { return Cfg.getD(DODGE_CHANCE, 0.4D); }
    public static boolean scavengesItems() { return Cfg.get(SCAVENGES_ITEMS, true); }
    public static boolean snatchesFromHand() { return Cfg.get(SNATCHES_FROM_HAND, true); }

    private ElaphrosaurusConfig() {}
}
