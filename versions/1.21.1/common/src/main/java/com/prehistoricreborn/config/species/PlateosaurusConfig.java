package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Plateosaurus' config section ("plateosaurus"). What it has from its cousin the Mussaurus (growing from four legs
 * onto two, the herds by age - creche, cohort, adults - the communal nesting ground, rearing to browse, the rearing
 * display and the thumb claw) follows the Mussaurus' switches.
 */
public final class PlateosaurusConfig {
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue WATER_TREK;
    private static ConfigSpec.BooleanValue BRANCH_PULL;
    private static ConfigSpec.BooleanValue RAUISUCHIAN_FOE;
    private static ConfigSpec.BooleanValue MIRED_IN_MUD;

    public static void define(ConfigSpec.Builder b) {
        b.push("plateosaurus");
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Mussaurus has 60).").defineInRange("maxHealth", 90.0D, 10.0D, 1000.0D);
        ATTACK_DAMAGE = b.comment("Thumb-claw damage (a hatchling x0.15).").defineInRange("attackDamage", 9.0D, 1.0D, 100.0D);
        ARMOR = b.comment("Natural armor points (the T. rex has 7).").defineInRange("armor", 3.0D, 0.0D, 30.0D);
        WATER_TREK = b.comment("The trek to water (Walking with Dinosaurs, \"New Blood\": the herd crossing the Triassic desert): the herd's",
                "eldest leads the grown ones to the nearest water when they are thirsty, or now and then in dry country.").define("waterTrek", true);
        BRANCH_PULL = b.comment("Pulling branches down: browsing leaves it hooks the branch with its thumb claws and pulls it down - more",
                "leaves round the bite are stripped, and an apple or a stick may fall (needs mobGriefing).").define("branchPull", true);
        RAUISUCHIAN_FOE = b.comment("Its old enemy (Walking with Dinosaurs: the Postosuchus that stalks the herd): a Postosuchus that comes for",
                "the herd is turned on by every grown one near.").define("rauisuchianFoe", true);
        MIRED_IN_MUD = b.comment("Mired in the mud (the Trossingen and Frick bonebeds: Plateosaurus that sank in the mud): a grown one that",
                "walks onto mud now and then sinks in and is stuck for a few seconds, bellowing.").define("miredInMud", true);
        b.pop();
    }

    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 90.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 9.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 3.0D); }
    public static boolean waterTrek() { return Cfg.get(WATER_TREK, true); }
    public static boolean branchPull() { return Cfg.get(BRANCH_PULL, true); }
    public static boolean rauisuchianFoe() { return Cfg.get(RAUISUCHIAN_FOE, true); }
    public static boolean miredInMud() { return Cfg.get(MIRED_IN_MUD, true); }

    private PlateosaurusConfig() {}
}
