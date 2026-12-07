package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Amargasaurus' config section ("amargasaurus"). What it has from its diplodocoid cousin the Diplodocus (the whip
 * crack and the warning crack, the tripod, the neck sweep and raking branches, hatchlings hiding in the forest) follows
 * the Diplodocus' switches.
 */
public final class AmargasaurusConfig {
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue SPINE_RATTLE;
    private static ConfigSpec.BooleanValue SPINE_GUARD;
    private static ConfigSpec.DoubleValue SPINE_GUARD_DAMAGE;
    private static ConfigSpec.BooleanValue SPINE_THRUST;
    private static ConfigSpec.BooleanValue COURTSHIP_DISPLAY;

    public static void define(ConfigSpec.Builder b) {
        b.push("amargasaurus");
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Diplodocus has 220): a small sauropod, ~10 blocks long.")
                .defineInRange("maxHealth", 110.0D, 10.0D, 2000.0D);
        ATTACK_DAMAGE = b.comment("Tail and spine-thrust damage (a hatchling x0.15).").defineInRange("attackDamage", 9.0D, 1.0D, 100.0D);
        ARMOR = b.comment("Natural armor points (the T. rex has 7).").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        SPINE_RATTLE = b.comment("The spine rattle: a predator coming, it raises its two rows of neck spines and rattles them, side-on, with a",
                "dry clatter - an ordinary predator often thinks better of it (not a starving one, never a lab hybrid).").define("spineRattle", true);
        SPINE_GUARD = b.comment("The spine guard: whatever bites or strikes at its neck and head from the front is stabbed by the spines - hurt",
                "and bleeding (Laceration).").define("spineGuard", true);
        SPINE_GUARD_DAMAGE = b.comment("Damage the spines do to an attacker that strikes at its neck.").defineInRange("spineGuardDamage", 4.0D, 0.0D, 100.0D);
        SPINE_THRUST = b.comment("The spine thrust: an enemy close in front gets the neck ducked and the spines driven up and forward into it -",
                "hurt, bleeding, thrown up and back.").define("spineThrust", true);
        COURTSHIP_DISPLAY = b.comment("The courtship display: a male in the mood raises his spines and rattles them at a female of his kind.")
                .define("courtshipDisplay", true);
        b.pop();
    }

    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 110.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 9.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 4.0D); }
    public static boolean spineRattle() { return Cfg.get(SPINE_RATTLE, true); }
    public static boolean spineGuard() { return Cfg.get(SPINE_GUARD, true); }
    public static double spineGuardDamage() { return Cfg.getD(SPINE_GUARD_DAMAGE, 4.0D); }
    public static boolean spineThrust() { return Cfg.get(SPINE_THRUST, true); }
    public static boolean courtshipDisplay() { return Cfg.get(COURTSHIP_DISPLAY, true); }

    private AmargasaurusConfig() {}
}
