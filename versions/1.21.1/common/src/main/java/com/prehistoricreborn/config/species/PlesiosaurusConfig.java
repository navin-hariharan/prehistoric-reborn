package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/** [plesiosaurus] - the long-necked plesiosaur: a gentle, tameable, rideable sea mount. */
public final class PlesiosaurusConfig {
    private static ConfigSpec.BooleanValue NATURAL_BREEDING, TAMING, RIDING, NECK_FISHING, GASTROLITHS, LOCH_NESS, SURFACE_ASSIST, STRANDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH, ATTACK_DAMAGE, ARMOR, RIDE_SPEED;

    public static void define(ConfigSpec.Builder b) {
        b.push("plesiosaurus");
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own (live young, born in the water).").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult.").defineInRange("maxHealth", 45.0D, 4.0D, 1000.0D);
        ATTACK_DAMAGE = b.comment("Bite damage (a fish-eater's needle teeth).").defineInRange("attackDamage", 5.0D, 0.5D, 100.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 2.0D, 0.0D, 30.0D);
        TAMING = b.comment("Whether it can be tamed (hand-feed a wild one fish until it trusts you; a hatchling imprints on whoever hatches it).")
                .define("taming", true);
        RIDING = b.comment("Whether a tamed, saddled adult can be ridden through the water.").define("riding", true);
        RIDE_SPEED = b.comment("Its ridden cruising speed (blocks a tick; sprinting is half as fast again).").defineInRange("rideSpeed", 0.28D, 0.05D, 1.5D);
        SURFACE_ASSIST = b.comment("Gentle: it carries its rider up to breathe as soon as the rider runs short of breath.").define("surfaceForRider", true);
        NECK_FISHING = b.comment("The long neck darts at fish: wild ones snap up fish (and squid) with a long reach; ridden, it catches",
                "the fish swimming past its head and passes them to its rider.").define("neckFishing", true);
        GASTROLITHS = b.comment("Stomach stones (plesiosaurs swallowed stones as ballast): feed it gravel and for a few minutes it dives",
                "deeper and holds its depth - ridden, it sinks unless you swim up.").define("gastroliths", true);
        LOCH_NESS = b.comment("The Loch Ness pose: at the surface at dusk and at night it raises its long neck high out of the water and",
                "looks about (the 1934 'surgeon's photo').").define("lochNessPose", true);
        STRANDING = b.comment("Whether it dries out and takes damage when stranded out of the water for long.").define("strandingDamage", true);
        b.pop();
    }

    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 45.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 5.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 2.0D); }
    public static boolean taming() { return Cfg.get(TAMING, true); }
    public static boolean riding() { return Cfg.get(RIDING, true); }
    public static double rideSpeed() { return Cfg.getD(RIDE_SPEED, 0.28D); }
    public static boolean surfaceAssist() { return Cfg.get(SURFACE_ASSIST, true); }
    public static boolean neckFishing() { return Cfg.get(NECK_FISHING, true); }
    public static boolean gastroliths() { return Cfg.get(GASTROLITHS, true); }
    public static boolean lochNess() { return Cfg.get(LOCH_NESS, true); }
    public static boolean stranding() { return Cfg.get(STRANDING, true); }

    private PlesiosaurusConfig() {}
}
