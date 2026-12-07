package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Atrociraptor's config section ("atrociraptor"). What it has from its cousin the Velociraptor (the pack's bark and
 * the flank, the pounce, opening doors, imprinting and the Raptor Clicker) follows the Velociraptor's switches.
 */
public final class AtrociraptorConfig {
    private static ConfigSpec.BooleanValue ATTACK_PLAYERS;
    private static ConfigSpec.BooleanValue ATTACK_VILLAGERS;
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue LASER_TARGETING;
    private static ConfigSpec.BooleanValue WILD_ANSWER_LASER;
    private static ConfigSpec.IntValue LASER_HUNT_SECONDS;
    private static ConfigSpec.BooleanValue ROOFTOP_LEAP;
    private static ConfigSpec.BooleanValue RIDER_CHASE;
    private static ConfigSpec.BooleanValue AMBUSH;

    public static void define(ConfigSpec.Builder b) {
        b.push("atrociraptor");
        ATTACK_PLAYERS = b.comment("Whether a wild one hunts players.").define("attackPlayers", true);
        ATTACK_VILLAGERS = b.comment("Whether it hunts villagers.").define("attackVillagers", true);
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Velociraptor has 30).").defineInRange("maxHealth", 36.0D, 5.0D, 1000.0D);
        ATTACK_DAMAGE = b.comment("Bite / claw damage (the Velociraptor has 5).").defineInRange("attackDamage", 6.0D, 1.0D, 100.0D);
        ARMOR = b.comment("Natural armor points (the Velociraptor has 2).").defineInRange("armor", 2.0D, 0.0D, 30.0D);
        LASER_TARGETING = b.comment("The Targeting Laser (Jurassic World Dominion: Soyona Santos' attack raptors): an Atrociraptor imprinted on",
                "you watches the red dot while you aim, and hunts whatever the laser locks onto - relentlessly: it always knows where",
                "the mark is, ignores everything else, never breaks off hurt, until the mark is dead or the hunt times out.").define("laserTargeting", true);
        WILD_ANSWER_LASER = b.comment("Whether one imprinted on nobody also answers anyone's laser (as if trained by the smugglers).")
                .define("wildAnswerLaser", false);
        LASER_HUNT_SECONDS = b.comment("How long a laser-marked hunt lasts at most (seconds).").defineInRange("laserHuntSeconds", 300, 10, 3600);
        ROOFTOP_LEAP = b.comment("The rooftop chase (the Malta chase in Dominion): it leaps up to 5 blocks onto walls and roofs after its quarry",
                "and drops from them unhurt.").define("rooftopLeap", true);
        RIDER_CHASE = b.comment("Running down riders (the motorbike chase): it sprints after a quarry that rides anything, and its pounce can",
                "knock a rider out of the saddle.").define("riderChase", true);
        AMBUSH = b.comment("Lying in wait: a hungry wild one crouches still and silent in cover, then bursts out at prey that comes close.")
                .define("ambush", true);
        b.pop();
    }

    public static boolean attackPlayers() { return Cfg.get(ATTACK_PLAYERS, true); }
    public static boolean attackVillagers() { return Cfg.get(ATTACK_VILLAGERS, true); }
    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 36.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 6.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 2.0D); }
    public static boolean laserTargeting() { return Cfg.get(LASER_TARGETING, true); }
    public static boolean wildAnswerLaser() { return Cfg.get(WILD_ANSWER_LASER, false); }
    public static int laserHuntSeconds() { return Cfg.getI(LASER_HUNT_SECONDS, 300); }
    public static boolean rooftopLeap() { return Cfg.get(ROOFTOP_LEAP, true); }
    public static boolean riderChase() { return Cfg.get(RIDER_CHASE, true); }
    public static boolean ambush() { return Cfg.get(AMBUSH, true); }

    private AtrociraptorConfig() {}
}
