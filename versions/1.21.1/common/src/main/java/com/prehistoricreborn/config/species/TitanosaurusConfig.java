package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Titanosaurus' config section ("titanosaurus"). What it has from its cousin the Patagotitan (the infrasound call,
 * the trek, the titanic stomp, the earth-shaking steps, walking through forests, the hidden calves, the guardians, the
 * tail swipe, slow healing) follows the Patagotitan's switches.
 */
public final class TitanosaurusConfig {
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue WALKING_BASE;
    private static ConfigSpec.IntValue MAX_RIDERS;
    private static ConfigSpec.BooleanValue CRUSHING_TREAD;
    private static ConfigSpec.DoubleValue TREAD_DAMAGE;
    private static ConfigSpec.BooleanValue TOO_BIG_TO_BOTHER;

    public static void define(ConfigSpec.Builder b) {
        b.push("titanosaurus");
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Patagotitan has 520): the heaviest-built titanosaur in the mod.")
                .defineInRange("maxHealth", 560.0D, 10.0D, 4000.0D);
        ATTACK_DAMAGE = b.comment("Tail swipe damage (the stomp up to x1.4 at its centre; a hatchling x0.15).")
                .defineInRange("attackDamage", 22.0D, 1.0D, 200.0D);
        ARMOR = b.comment("Natural armor points (the T. rex has 7, the Patagotitan 10).").defineInRange("armor", 11.0D, 0.0D, 30.0D);
        WALKING_BASE = b.comment("The walking base (ARK: Survival Evolved's Titanosaur): a grown one lets the players who have hand-fed it climb",
                "onto its back (sneak and use it with an empty hand) - several at once, seated along the back. It goes where it",
                "pleases: it takes no orders. Sneak to climb down.").define("walkingBase", true);
        MAX_RIDERS = b.comment("How many players can sit on its back at once.").defineInRange("maxRiders", 4, 1, 4);
        CRUSHING_TREAD = b.comment("The crushing tread (ARK's titan crushes what it walks over): small creatures under its feet as it walks are",
                "trampled (hurt and thrown aside), and with mobGriefing the flowers, grass, saplings, crops and snow it treads on",
                "are flattened.").define("crushingTread", true);
        TREAD_DAMAGE = b.comment("Damage of the crushing tread.").defineInRange("treadDamage", 8.0D, 0.0D, 100.0D);
        TOO_BIG_TO_BOTHER = b.comment("Too big to bother: small animals that peck at it (anything smaller than a wolf; not players) are not worth",
                "turning round for - it walks on (and maybe over them).").define("tooBigToBother", true);
        b.pop();
    }

    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 560.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 22.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 11.0D); }
    public static boolean walkingBase() { return Cfg.get(WALKING_BASE, true); }
    public static int maxRiders() { return Cfg.getI(MAX_RIDERS, 4); }
    public static boolean crushingTread() { return Cfg.get(CRUSHING_TREAD, true); }
    public static double treadDamage() { return Cfg.getD(TREAD_DAMAGE, 8.0D); }
    public static boolean tooBigToBother() { return Cfg.get(TOO_BIG_TO_BOTHER, true); }

    private TitanosaurusConfig() {}
}
