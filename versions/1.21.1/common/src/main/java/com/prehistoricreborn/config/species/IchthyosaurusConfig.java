package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/** [ichthyosaurus] - the dolphin-shaped "fish lizard": a fast, tameable, rideable sea mount. */
public final class IchthyosaurusConfig {
    private static ConfigSpec.BooleanValue NATURAL_BREEDING, TAMING, RIDING, PORPOISING, BOW_RIDING, NIGHT_VISION, DEEP_DIVER, STRANDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH, ATTACK_DAMAGE, ARMOR, RIDE_SPEED;

    public static void define(ConfigSpec.Builder b) {
        b.push("ichthyosaurus");
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own (live young - born tail first, in the water).")
                .define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult.").defineInRange("maxHealth", 35.0D, 4.0D, 1000.0D);
        ATTACK_DAMAGE = b.comment("Bite damage.").defineInRange("attackDamage", 4.0D, 0.5D, 100.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 1.0D, 0.0D, 30.0D);
        TAMING = b.comment("Whether it can be tamed (hand-feed a wild one fish until it trusts you; a hatchling imprints on whoever hatches it).")
                .define("taming", true);
        RIDING = b.comment("Whether a tamed, saddled adult can be ridden through the water.").define("riding", true);
        RIDE_SPEED = b.comment("Its ridden cruising speed (blocks a tick; sprinting is ~1.6 times as fast): the fastest sea mount.")
                .defineInRange("rideSpeed", 0.38D, 0.05D, 2.0D);
        PORPOISING = b.comment("Porpoising: swimming fast near the surface it leaps clear of the water like a dolphin (and ridden, the jump",
                "key at the surface is a leap).").define("porpoising", true);
        BOW_RIDING = b.comment("Bow-riding: like dolphins, wild and tamed ones swim alongside a moving boat and leap beside it.").define("bowRiding", true);
        NIGHT_VISION = b.comment("Its huge eyes: its rider sees in the dark while it is under water (night vision).").define("riderNightVision", true);
        DEEP_DIVER = b.comment("A deep diver (the huge eyes, the long breath): it hunts deep and stays down for four minutes.").define("deepDiver", true);
        STRANDING = b.comment("Whether it dries out and takes damage when stranded out of the water for long.").define("strandingDamage", true);
        b.pop();
    }

    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 35.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 4.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 1.0D); }
    public static boolean taming() { return Cfg.get(TAMING, true); }
    public static boolean riding() { return Cfg.get(RIDING, true); }
    public static double rideSpeed() { return Cfg.getD(RIDE_SPEED, 0.38D); }
    public static boolean porpoising() { return Cfg.get(PORPOISING, true); }
    public static boolean bowRiding() { return Cfg.get(BOW_RIDING, true); }
    public static boolean nightVision() { return Cfg.get(NIGHT_VISION, true); }
    public static boolean deepDiver() { return Cfg.get(DEEP_DIVER, true); }
    public static boolean stranding() { return Cfg.get(STRANDING, true); }

    private IchthyosaurusConfig() {}
}
