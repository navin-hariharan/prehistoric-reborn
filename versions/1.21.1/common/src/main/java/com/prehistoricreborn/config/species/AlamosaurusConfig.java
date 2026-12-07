package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Alamosaurus' config section ("alamosaurus"). What it has from its cousin the Patagotitan (the infrasound call, the
 * trek, the titanic stomp, the earth-shaking steps, walking through forests, the hidden calves, the guardians, the tail
 * swipe, slow healing) follows the Patagotitan's switches.
 */
public final class AlamosaurusConfig {
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue OSTEODERM_ARMOUR;
    private static ConfigSpec.DoubleValue ARMOUR_REDUCTION;
    private static ConfigSpec.BooleanValue TYRANT_FOE;
    private static ConfigSpec.BooleanValue SHIELD_WALL;
    private static ConfigSpec.BooleanValue GIANTS_CARCASS;

    public static void define(ConfigSpec.Builder b) {
        b.push("alamosaurus");
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Patagotitan has 520, the Dreadnoughtus 420).")
                .defineInRange("maxHealth", 440.0D, 10.0D, 4000.0D);
        ATTACK_DAMAGE = b.comment("Tail swipe damage (the stomp up to x1.4 at its centre; a hatchling x0.15).")
                .defineInRange("attackDamage", 18.0D, 1.0D, 200.0D);
        ARMOR = b.comment("Natural armor points (the T. rex has 7, the Patagotitan 10): an osteoderm-studded hide.")
                .defineInRange("armor", 12.0D, 0.0D, 30.0D);
        OSTEODERM_ARMOUR = b.comment("The armoured back: hits on its back and flanks (from anything that reaches up over its belly line - a big",
                "predator's bite, a blow from above) and arrows and other thrown things are partly stopped by its osteoderms",
                "(armourReduction); small things that go for its legs and belly do full damage. A big predator that bites the",
                "armour jars its teeth (weakness, a moment's slowness).").define("osteodermArmour", true);
        ARMOUR_REDUCTION = b.comment("The share of the damage its osteoderms stop (0..0.9).").defineInRange("armourReduction", 0.4D, 0.0D, 0.9D);
        TYRANT_FOE = b.comment("The tyrant's old foe (it shared Texas and Utah with Tyrannosaurus rex): a T. rex (or Tarbosaurus) in sight is",
                "bellowed at - the herd turns to face it, and its tail and stomp hit a tyrannosaur half as hard again.").define("tyrantFoe", true);
        SHIELD_WALL = b.comment("The shield wall: when hunters come, the adults close up side by side between them and the calves, armoured",
                "flanks outward.").define("shieldWall", true);
        GIANTS_CARCASS = b.comment("The giant's carcass (Prehistoric Planet: North America): when a grown one dies it leaves a mountain of meat,",
                "and every hungry meat-eater within 96 blocks comes to the feast.").define("giantsCarcass", true);
        b.pop();
    }

    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 440.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 18.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 12.0D); }
    public static boolean osteodermArmour() { return Cfg.get(OSTEODERM_ARMOUR, true); }
    public static double armourReduction() { return Cfg.getD(ARMOUR_REDUCTION, 0.4D); }
    public static boolean tyrantFoe() { return Cfg.get(TYRANT_FOE, true); }
    public static boolean shieldWall() { return Cfg.get(SHIELD_WALL, true); }
    public static boolean giantsCarcass() { return Cfg.get(GIANTS_CARCASS, true); }

    private AlamosaurusConfig() {}
}
