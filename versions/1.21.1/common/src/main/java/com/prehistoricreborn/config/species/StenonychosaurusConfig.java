package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Stenonychosaurus' config section ("stenonychosaurus"). What it has from the Troodon (night hunting, the pack's
 * clicks, the memory of who hurt it, light-shyness, the brooding male, the night watcher as a pet, taming by trust)
 * follows the Troodon's switches; the venom is its own switch (off: the Troodon's venom is the games').
 */
public final class StenonychosaurusConfig {
    private static ConfigSpec.BooleanValue TAMING;
    private static ConfigSpec.BooleanValue ATTACK_PLAYERS;
    private static ConfigSpec.BooleanValue ATTACK_VILLAGERS;
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue VENOM;
    private static ConfigSpec.BooleanValue CLEVER_HANDS;
    private static ConfigSpec.BooleanValue LEVERS;
    private static ConfigSpec.BooleanValue CLOSES_BEHIND;
    private static ConfigSpec.BooleanValue MIMICRY;
    private static ConfigSpec.BooleanValue LURE;
    private static ConfigSpec.BooleanValue SEES_INVISIBLE;

    public static void define(ConfigSpec.Builder b) {
        b.push("stenonychosaurus");
        TAMING = b.comment("Whether it can be tamed (like the Troodon: hand-fed, every meal from the same hand winning more trust).")
                .define("taming", true);
        ATTACK_PLAYERS = b.comment("Whether wild ones hunt players (under the small hunters' rules, as the Troodon).").define("attackPlayers", true);
        ATTACK_VILLAGERS = b.comment("Whether it hunts villagers.").define("attackVillagers", false);
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Troodon has 16).").defineInRange("maxHealth", 18.0D, 2.0D, 1000.0D);
        ATTACK_DAMAGE = b.comment("Bite / claw damage (the Troodon has 3).").defineInRange("attackDamage", 3.5D, 0.5D, 100.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        VENOM = b.comment("Whether its bite is venomous like the games' Troodon (off: the real animal had no venom).").define("venom", false);
        CLEVER_HANDS = b.comment("Clever hands: it opens fence gates, trapdoors and wooden doors in its way (wild ones get into pens; a pet",
                "follows you through).").define("cleverHands", true);
        LEVERS = b.comment("Whether it also works out a lever or a button beside an iron door or iron trapdoor in its way (off by default:", "on a server it would let them through players' iron doors).").define("levers", false);
        CLOSES_BEHIND = b.comment("Whether it shuts the gates and trapdoors it opened behind it once it is through.").define("closesBehind", true);
        MIMICRY = b.comment("Mimicry: it remembers the calls of animals (and villagers) it meets and repeats them.").define("mimicry", true);
        LURE = b.comment("The lure: a hungry wild one calls with its prey's own voice - the animals it imitates come to investigate.")
                .define("lure", true);
        SEES_INVISIBLE = b.comment("Its huge eyes: at night nothing invisible hides from it - it hunts invisible prey, and as a pet it marks",
                "invisible creatures round its owner (they glow).").define("seesInvisible", true);
        b.pop();
    }

    public static boolean taming() { return Cfg.get(TAMING, true); }
    public static boolean attackPlayers() { return Cfg.get(ATTACK_PLAYERS, true); }
    public static boolean attackVillagers() { return Cfg.get(ATTACK_VILLAGERS, false); }
    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 18.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 3.5D); }
    public static double armor() { return Cfg.getD(ARMOR, 0.0D); }
    public static boolean venom() { return Cfg.get(VENOM, false); }
    public static boolean cleverHands() { return Cfg.get(CLEVER_HANDS, true); }
    public static boolean levers() { return Cfg.get(LEVERS, false); }
    public static boolean closesBehind() { return Cfg.get(CLOSES_BEHIND, true); }
    public static boolean mimicry() { return Cfg.get(MIMICRY, true); }
    public static boolean lure() { return Cfg.get(LURE, true); }
    public static boolean seesInvisible() { return Cfg.get(SEES_INVISIBLE, true); }

    private StenonychosaurusConfig() {}
}
