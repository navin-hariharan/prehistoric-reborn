package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Pyroraptor's config section ("pyroraptor"). What it has from its cousin the Velociraptor (the pack's bark and the
 * flank, the pounce, opening doors, imprinting and the Raptor Clicker) follows the Velociraptor's switches; how fast it
 * swims, the [swimming] section's fish-eaters multiplier.
 */
public final class PyroraptorConfig {
    private static ConfigSpec.BooleanValue ATTACK_PLAYERS;
    private static ConfigSpec.BooleanValue ATTACK_VILLAGERS;
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue ICE_AMBUSH;
    private static ConfigSpec.BooleanValue BREAKS_ICE;
    private static ConfigSpec.BooleanValue STRIKE_FROM_BELOW;
    private static ConfigSpec.BooleanValue FEATHER_DISPLAY;
    private static ConfigSpec.BooleanValue COLD_HARDY;

    public static void define(ConfigSpec.Builder b) {
        b.push("pyroraptor");
        ATTACK_PLAYERS = b.comment("Whether a wild one hunts players.").define("attackPlayers", true);
        ATTACK_VILLAGERS = b.comment("Whether it hunts villagers.").define("attackVillagers", true);
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Velociraptor has 30).").defineInRange("maxHealth", 30.0D, 5.0D, 1000.0D);
        ATTACK_DAMAGE = b.comment("Bite / claw damage (the Velociraptor has 5).").defineInRange("attackDamage", 5.0D, 1.0D, 100.0D);
        ARMOR = b.comment("Natural armor points (the Velociraptor has 2).").defineInRange("armor", 1.0D, 0.0D, 30.0D);
        ICE_AMBUSH = b.comment("Under the ice (Jurassic World Dominion: the frozen lake): in the water it hears footsteps on the ice above",
                "(16 blocks), swims under its quarry and bursts up through the ice at it.").define("iceAmbush", true);
        BREAKS_ICE = b.comment("Whether it breaks thin ice (plain and frosted ice; packed and blue ice hold) when it bursts up through it -",
                "the hole fills with water (needs mobGriefing).").define("breaksIce", true);
        STRIKE_FROM_BELOW = b.comment("The strike from below: in the water it dives and comes up under a swimming quarry, and its bite drags",
                "what it holds under for a moment; from the water it lunges at prey on the bank.").define("strikeFromBelow", true);
        FEATHER_DISPLAY = b.comment("The feather display: before it goes for a player or a bigger animal on land it spreads its feathered",
                "arms and tail fan and bristles its coat.").define("featherDisplay", true);
        COLD_HARDY = b.comment("Cold-hardy (its thick plumage): it never freezes in powder snow, and in snowy country it is quicker.")
                .define("coldHardy", true);
        b.pop();
    }

    public static boolean attackPlayers() { return Cfg.get(ATTACK_PLAYERS, true); }
    public static boolean attackVillagers() { return Cfg.get(ATTACK_VILLAGERS, true); }
    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 30.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 5.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 1.0D); }
    public static boolean iceAmbush() { return Cfg.get(ICE_AMBUSH, true); }
    public static boolean breaksIce() { return Cfg.get(BREAKS_ICE, true); }
    public static boolean strikeFromBelow() { return Cfg.get(STRIKE_FROM_BELOW, true); }
    public static boolean featherDisplay() { return Cfg.get(FEATHER_DISPLAY, true); }
    public static boolean coldHardy() { return Cfg.get(COLD_HARDY, true); }

    private PyroraptorConfig() {}
}
