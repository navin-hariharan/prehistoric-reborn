package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Aquilops' config section ("aquilops"). What it has from the Protoceratops it is built on (the pet, the colony, the
 * frill display, grazing tough plants, the alarm calls) follows the Protoceratops' switches - but not the fight with the
 * raptors (it is far too small: it runs from them) nor the digging for finds (it digs burrows instead).
 */
public final class AquilopsConfig {
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue TAMING;
    private static ConfigSpec.BooleanValue BURROW;
    private static ConfigSpec.BooleanValue BEAK_NIP;
    private static ConfigSpec.BooleanValue DANGER_SENSE;
    private static ConfigSpec.DoubleValue DANGER_RANGE;

    public static void define(ConfigSpec.Builder b) {
        b.push("aquilops");
        NATURAL_BREEDING = b.comment("Whether a well-fed tamed (or wild) pair breeds on its own and lays eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (raven-sized: the Protoceratops has 26).").defineInRange("maxHealth", 8.0D, 1.0D, 200.0D);
        ATTACK_DAMAGE = b.comment("Beak damage.").defineInRange("attackDamage", 2.0D, 0.5D, 50.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        TAMING = b.comment("Whether it can be tamed (with ferns or beetroot, about 1 in 3; grass, berries, wheat and carrots less often).")
                .define("taming", true);
        BURROW = b.comment("The burrow: with a big hunter close by - or to sleep the night - it digs itself into soft ground (dirt, grass,",
                "sand, gravel, mud...) until only its beak and frill show; burrowed, no hunter can pick it out. It digs out again",
                "when the danger has gone (a tamed one when its owner comes to it).").define("burrow", true);
        BEAK_NIP = b.comment("Beak nips: its hooked eagle's beak is sharp - a nip draws blood (a short bleed); a tamed one sees off the",
                "small pests that come at its owner (silverfish, endermites).").define("beakNip", true);
        DANGER_SENSE = b.comment("The danger sense (tamed): a monster or hunter creeping up on its owner from BEHIND, out of sight, gets a",
                "warning squawk - and it is shown to the owner, glowing through walls for a few seconds.").define("dangerSense", true);
        DANGER_RANGE = b.comment("How far (blocks) it watches its owner's back.").defineInRange("dangerRange", 16.0D, 4.0D, 48.0D);
        b.pop();
    }

    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 8.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 2.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 0.0D); }
    public static boolean taming() { return Cfg.get(TAMING, true); }
    public static boolean burrow() { return Cfg.get(BURROW, true); }
    public static boolean beakNip() { return Cfg.get(BEAK_NIP, true); }
    public static boolean dangerSense() { return Cfg.get(DANGER_SENSE, true); }
    public static double dangerRange() { return Cfg.getD(DANGER_RANGE, 16.0D); }

    private AquilopsConfig() {}
}
