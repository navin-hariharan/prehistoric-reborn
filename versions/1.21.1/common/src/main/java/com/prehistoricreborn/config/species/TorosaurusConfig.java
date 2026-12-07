package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Torosaurus' config section ("torosaurus"). What it has from the Triceratops it is built on (the horn charge, the
 * horn-locking contests, the lilac sickness, gentle calves) follows the Triceratops' switches.
 */
public final class TorosaurusConfig {
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue TERRITORIAL;
    private static ConfigSpec.DoubleValue WARN_RADIUS;
    private static ConfigSpec.BooleanValue FRILL_DISPLAY;
    private static ConfigSpec.BooleanValue FRILL_SHIELD;
    private static ConfigSpec.BooleanValue HERD_RING;
    private static ConfigSpec.BooleanValue ELDER_OF_THE_HERD;

    public static void define(ConfigSpec.Builder b) {
        b.push("torosaurus");
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Triceratops has 130).").defineInRange("maxHealth", 140.0D, 10.0D, 1000.0D);
        ATTACK_DAMAGE = b.comment("Horn damage (the charge hits for x1.8 of it).").defineInRange("attackDamage", 12.0D, 1.0D, 100.0D);
        ARMOR = b.comment("Natural armor points (the T. rex has 7).").defineInRange("armor", 10.0D, 0.0D, 30.0D);
        TERRITORIAL = b.comment("Territorial like the Triceratops: come close and it turns to face you, frill up; keep coming and it",
                "charges.").define("territorial", true);
        WARN_RADIUS = b.comment("How close (blocks) a player may come before it warns them off.").defineInRange("warnRadius", 12.0D, 4.0D, 40.0D);
        FRILL_DISPLAY = b.comment("The great frill display: the biggest skull of any land animal, turned broadside and flushed with",
                "blood - a hunter SMALLER than the Torosaurus that sees it (raptors, Dilophosaurus, the mid-sized hunters) backs off",
                "and leaves it and its herd alone for a while; a big one is not impressed (nor a starving one, nor a lab hybrid).")
                .define("frillDisplay", true);
        FRILL_SHIELD = b.comment("The frill shield: the great frill turns what comes at its face - blows from the front do a quarter less",
                "damage and arrows and other missiles from the front glance off it (a fifth of the damage).").define("frillShield", true);
        HERD_RING = b.comment("The herd ring: when a predator comes and there are calves about, the adults ring them, horns out (as the",
                "Styracosaurus' herds do).").define("herdRing", true);
        ELDER_OF_THE_HERD = b.comment("The elder of the herd (the 'Toroceratops' idea: a Torosaurus is an old Triceratops): a lone adult walks",
                "with a Triceratops herd close by, and guards its calves as its own.").define("elderOfTheHerd", true);
        b.pop();
    }

    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 140.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 12.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 10.0D); }
    public static boolean territorial() { return Cfg.get(TERRITORIAL, true); }
    public static double warnRadius() { return Cfg.getD(WARN_RADIUS, 12.0D); }
    public static boolean frillDisplay() { return Cfg.get(FRILL_DISPLAY, true); }
    public static boolean frillShield() { return Cfg.get(FRILL_SHIELD, true); }
    public static boolean herdRing() { return Cfg.get(HERD_RING, true); }
    public static boolean elderOfTheHerd() { return Cfg.get(ELDER_OF_THE_HERD, true); }

    private TorosaurusConfig() {}
}
