package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/** The Lystrosaurus' config section ("lystrosaurus"): the survivor of the Great Dying, a tameable small pet. */
public final class LystrosaurusConfig {
    private static ConfigSpec.BooleanValue TAMING;
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue DEN;
    private static ConfigSpec.BooleanValue SURVIVOR;
    private static ConfigSpec.BooleanValue TUSK_DIGGING;
    private static ConfigSpec.BooleanValue FAST_LEARNER;
    private static ConfigSpec.DoubleValue FAST_LEARNER_BONUS;
    private static ConfigSpec.IntValue FAST_LEARNER_MINUTES;
    private static ConfigSpec.BooleanValue CLINGING_BITE;

    public static void define(ConfigSpec.Builder b) {
        b.push("lystrosaurus");
        TAMING = b.comment("Whether it can be tamed (hand-feed it - flowers, the rarer the better, and sweet berries).").define("taming", true);
        NATURAL_BREEDING = b.comment("Whether a well-fed pair breeds on its own and lays eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult.").defineInRange("maxHealth", 16.0D, 2.0D, 200.0D);
        ATTACK_DAMAGE = b.comment("Damage of its beak-and-tusk bite.").defineInRange("attackDamage", 2.0D, 0.5D, 50.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 2.0D, 0.0D, 30.0D);
        DEN = b.comment("The den: it scrapes a den in the ground and sleeps sunk in it (hard to hurt, unseen by hunters); chased, it",
                "runs back to its den and goes to ground.").define("den", true);
        SURVIVOR = b.comment("The survivor (it lived through the Great Dying): poison, wither and hunger don't touch it, it shrugs off",
                "heat (half damage from fire, none from magma), and once a day a blow that would kill it leaves it alive on",
                "a heart, and it bolts for its den.").define("survivor", true);
        TUSK_DIGGING = b.comment("Tusk digging: it grubs up roots with its tusks and beak when there is nothing green to crop - and a tamed",
                "one now and then digs something up for its owner (a root, sometimes a bone or flint).").define("tuskDigging", true);
        FAST_LEARNER = b.comment("The fast learner (its ARK: Survival Evolved nod): groom your tamed one with a brush and you and the players",
                "on your side near it learn faster - more experience from every orb you pick up.").define("fastLearner", true);
        FAST_LEARNER_BONUS = b.comment("The extra experience while it lasts (0.35 = +35 %).").defineInRange("fastLearnerBonus", 0.35D, 0.0D, 5.0D);
        FAST_LEARNER_MINUTES = b.comment("How long a grooming's boost lasts (real minutes).").defineInRange("fastLearnerMinutes", 5, 1, 120);
        CLINGING_BITE = b.comment("The clinging bite (Jurassic World Dominion: the one that bites Delacourt's arm and won't let go): its bite",
                "holds on - the bitten are slowed for a few seconds.").define("clingingBite", true);
        b.pop();
    }

    public static boolean taming() { return Cfg.get(TAMING, true); }
    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 16.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 2.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 2.0D); }
    public static boolean den() { return Cfg.get(DEN, true); }
    public static boolean survivor() { return Cfg.get(SURVIVOR, true); }
    public static boolean tuskDigging() { return Cfg.get(TUSK_DIGGING, true); }
    public static boolean fastLearner() { return Cfg.get(FAST_LEARNER, true); }
    public static double fastLearnerBonus() { return Cfg.getD(FAST_LEARNER_BONUS, 0.35D); }
    public static int fastLearnerMinutes() { return Cfg.getI(FAST_LEARNER_MINUTES, 5); }
    public static boolean clingingBite() { return Cfg.get(CLINGING_BITE, true); }

    private LystrosaurusConfig() {}
}
