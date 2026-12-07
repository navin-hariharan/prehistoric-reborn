package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Nasutoceratops' config section ("nasutoceratops"). What it has from the Triceratops it is built on (the horn charge,
 * the herd that stands its ground, horn-locking contests, gentle calves) follows the Triceratops' switches.
 */
public final class NasutoceratopsConfig {
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue TERRITORIAL;
    private static ConfigSpec.DoubleValue WARN_RADIUS;
    private static ConfigSpec.BooleanValue LONGHORN_HOOK;
    private static ConfigSpec.BooleanValue KEEN_NOSE;
    private static ConfigSpec.DoubleValue NOSE_RANGE;
    private static ConfigSpec.BooleanValue SOUNDS_THE_ALARM;

    public static void define(ConfigSpec.Builder b) {
        b.push("nasutoceratops");
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Triceratops has 130).").defineInRange("maxHealth", 85.0D, 10.0D, 1000.0D);
        ATTACK_DAMAGE = b.comment("Horn damage (the charge hits for x1.8 of it).").defineInRange("attackDamage", 9.0D, 1.0D, 100.0D);
        ARMOR = b.comment("Natural armor points (the T. rex has 7).").defineInRange("armor", 7.0D, 0.0D, 30.0D);
        TERRITORIAL = b.comment("The bull's temper: more territorial than a Triceratops - come close and it turns to face you, tossing its",
                "horns; keep coming and it charges.").define("territorial", true);
        WARN_RADIUS = b.comment("How close (blocks) a player may come before it warns them off.").defineInRange("warnRadius", 14.0D, 4.0D, 40.0D);
        LONGHORN_HOOK = b.comment("The longhorn hook: its long brow horns, curving out and forward like a steer's, sweep a wide arc - up close",
                "it hooks everything in front of it at once and flings it aside, and its gore tears a bleeding wound.").define("longhornHook", true);
        KEEN_NOSE = b.comment("The keen nose (its huge nasal cavity): it SMELLS hunters long before it sees them - through walls and",
                "undergrowth, and even a stalker lying in wait - snorts the alarm and faces them.").define("keenNose", true);
        NOSE_RANGE = b.comment("How far (blocks) it smells a hunter.").defineInRange("noseRange", 32.0D, 8.0D, 64.0D);
        SOUNDS_THE_ALARM = b.comment("Its alarm snort warns the other plant-eaters round about too (any herd within 24 blocks turns to face",
                "the hunter).").define("soundsTheAlarm", true);
        b.pop();
    }

    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 85.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 9.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 7.0D); }
    public static boolean territorial() { return Cfg.get(TERRITORIAL, true); }
    public static double warnRadius() { return Cfg.getD(WARN_RADIUS, 14.0D); }
    public static boolean longhornHook() { return Cfg.get(LONGHORN_HOOK, true); }
    public static boolean keenNose() { return Cfg.get(KEEN_NOSE, true); }
    public static double noseRange() { return Cfg.getD(NOSE_RANGE, 32.0D); }
    public static boolean soundsTheAlarm() { return Cfg.get(SOUNDS_THE_ALARM, true); }

    private NasutoceratopsConfig() {}
}
