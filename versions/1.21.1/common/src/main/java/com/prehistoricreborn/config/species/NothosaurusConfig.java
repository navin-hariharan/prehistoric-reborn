package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/** [nothosaurus] - the seal-like Triassic sauropterygian: a tameable shore pet. */
public final class NothosaurusConfig {
    private static ConfigSpec.BooleanValue NATURAL_BREEDING, TAMING, FISHING, BRINGS_FISH, BASKING, BARK;
    private static ConfigSpec.DoubleValue MAX_HEALTH, ATTACK_DAMAGE, ARMOR, SWIM_SPEED;

    public static void define(ConfigSpec.Builder b) {
        b.push("nothosaurus");
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own (a clutch laid in the sand of the shore).")
                .define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult.").defineInRange("maxHealth", 16.0D, 2.0D, 500.0D);
        ATTACK_DAMAGE = b.comment("Bite damage (the needle fangs).").defineInRange("attackDamage", 3.0D, 0.5D, 100.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        TAMING = b.comment("Whether it can be tamed by hand-feeding it raw fish (a pet: follows, sits, defends you, fetches).").define("taming", true);
        SWIM_SPEED = b.comment("How fast it swims, as a multiple of its walking speed (it waddles on land, flies through the water).")
                .defineInRange("swimSpeed", 1.7D, 0.3D, 4.0D);
        FISHING = b.comment("Whether it fishes: it slips into the water after the fish swimming nearby and snaps them up (the needle teeth).")
                .define("fishing", true);
        BRINGS_FISH = b.comment("Whether a tamed one brings some of the fish it catches back to its owner (it drops them at your feet).")
                .define("bringsFish", true);
        BASKING = b.comment("Whether it hauls out on the shore to bask in the sun, like a seal (it heals a little).").define("basking", true);
        BARK = b.comment("Whether it barks: greeting its owner, warning off a threat, and the colony answering.").define("barking", true);
        b.pop();
    }

    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 16.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 3.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 0.0D); }
    public static boolean taming() { return Cfg.get(TAMING, true); }
    public static double swimSpeed() { return Cfg.getD(SWIM_SPEED, 1.7D); }
    public static boolean fishing() { return Cfg.get(FISHING, true); }
    public static boolean bringsFish() { return Cfg.get(BRINGS_FISH, true); }
    public static boolean basking() { return Cfg.get(BASKING, true); }
    public static boolean bark() { return Cfg.get(BARK, true); }

    private NothosaurusConfig() {}
}
