package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Kentrosaurus' config section ("kentrosaurus"). What it has from the Stegosaurus it is built on (the tail swing, the
 * plates flushing when alarmed, the easily startled small brain, parents guarding their calves, the lilac sickness)
 * follows the Stegosaurus' switches.
 */
public final class KentrosaurusConfig {
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue FAST_TAIL;
    private static ConfigSpec.BooleanValue SPIKED_BODY;
    private static ConfigSpec.DoubleValue SPIKE_DAMAGE;
    private static ConfigSpec.BooleanValue WARNING_RATTLE;
    private static ConfigSpec.BooleanValue TAIL_STANCE;

    public static void define(ConfigSpec.Builder b) {
        b.push("kentrosaurus");
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Stegosaurus has 110: it is half its length).").defineInRange("maxHealth", 70.0D, 10.0D, 1000.0D);
        ATTACK_DAMAGE = b.comment("Tail damage.").defineInRange("attackDamage", 9.0D, 1.0D, 100.0D);
        ARMOR = b.comment("Natural armor points (the T. rex has 7).").defineInRange("armor", 7.0D, 0.0D, 30.0D);
        FAST_TAIL = b.comment("The fastest tail (studies of its tail: the spike tips could whip round at tens of metres a second): its",
                "swing hits a quarter harder, its spikes go through to the bone (a broken bone, deepening with each hit), and a",
                "hit is followed by a second lash the other way.").define("fastTail", true);
        SPIKED_BODY = b.comment("Bristling with spikes: whatever bites or strikes it from the side or from behind - its shoulder spikes,",
                "the spikes along its hips and tail - is stabbed in return and bleeds (only its head and front are safe to attack).")
                .define("spikedBody", true);
        SPIKE_DAMAGE = b.comment("Damage the spikes do back to an attacker.").defineInRange("spikeDamage", 3.0D, 0.0D, 50.0D);
        WARNING_RATTLE = b.comment("The warning rattle: a predator prowling round it sees the spiked tail swished and rattled at it - an",
                "ordinary one often thinks better of it (not a starving one, never a lab hybrid).").define("warningRattle", true);
        TAIL_STANCE = b.comment("The tail stance: an enemy that comes at it is met with its back end - it turns away, the spikes and the",
                "tail toward the enemy.").define("tailStance", true);
        b.pop();
    }

    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 70.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 9.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 7.0D); }
    public static boolean fastTail() { return Cfg.get(FAST_TAIL, true); }
    public static boolean spikedBody() { return Cfg.get(SPIKED_BODY, true); }
    public static double spikeDamage() { return Cfg.getD(SPIKE_DAMAGE, 3.0D); }
    public static boolean warningRattle() { return Cfg.get(WARNING_RATTLE, true); }
    public static boolean tailStance() { return Cfg.get(TAIL_STANCE, true); }

    private KentrosaurusConfig() {}
}
