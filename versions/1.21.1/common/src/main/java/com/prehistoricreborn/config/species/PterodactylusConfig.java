package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Pterodactylus' config section ("pterodactylus"). What it has from the Dimorphodon (its flight, climbing and
 * clinging, snapping up small prey, the flock, the snatch) follows the Dimorphodon's switches - a wild one's only: a tamed
 * one is a pet.
 */
public final class PterodactylusConfig {
    private static ConfigSpec.BooleanValue TAMING;
    private static ConfigSpec.BooleanValue ATTACK_PLAYERS;
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue SHOULDER_PERCH;
    private static ConfigSpec.BooleanValue SCOUT;
    private static ConfigSpec.DoubleValue SCOUT_RANGE;
    private static ConfigSpec.BooleanValue FETCHES_FISH;
    private static ConfigSpec.IntValue FISHING_INTERVAL;

    public static void define(ConfigSpec.Builder b) {
        b.push("pterodactylus");
        TAMING = b.comment("Whether it can be tamed: a hatchling imprints on the player who hatches it; a youngster is won with a fish,",
                "a wild adult with several, one after another.").define("taming", true);
        ATTACK_PLAYERS = b.comment("Whether wild ones (a flock, or any of them at a hurt player) go for players.").define("attackPlayers", false);
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Dimorphodon has 8).").defineInRange("maxHealth", 10.0D, 1.0D, 1000.0D);
        ATTACK_DAMAGE = b.comment("Bite damage.").defineInRange("attackDamage", 2.5D, 0.5D, 100.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 0.0D, 0.0D, 30.0D);
        SHOULDER_PERCH = b.comment("The shoulder pet: sneak + right-click your tamed Pterodactylus (empty hand) and it perches on your",
                "shoulder; it hops off to fly when you hold sneak for two seconds, go into water, sleep, glide with an elytra - or",
                "when something hurts you (it goes for it).").define("shoulderPerch", true);
        SCOUT = b.comment("The scout: perched or flying near you, it spots monsters round you, cries a warning and marks them (they glow).")
                .define("scout", true);
        SCOUT_RANGE = b.comment("How far round its owner it spots monsters.").defineInRange("scoutRange", 24.0D, 4.0D, 64.0D);
        FETCHES_FISH = b.comment("Fishing: flying with you near water, now and then it goes fishing, snatches a fish from the surface and",
                "brings it back to you.").define("fetchesFish", true);
        FISHING_INTERVAL = b.comment("About how often it goes fishing (seconds).").defineInRange("fishingInterval", 90, 10, 3600);
        b.pop();
    }

    public static boolean taming() { return Cfg.get(TAMING, true); }
    public static boolean attackPlayers() { return Cfg.get(ATTACK_PLAYERS, false); }
    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 10.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 2.5D); }
    public static double armor() { return Cfg.getD(ARMOR, 0.0D); }
    public static boolean shoulderPerch() { return Cfg.get(SHOULDER_PERCH, true); }
    public static boolean scout() { return Cfg.get(SCOUT, true); }
    public static double scoutRange() { return Cfg.getD(SCOUT_RANGE, 24.0D); }
    public static boolean fetchesFish() { return Cfg.get(FETCHES_FISH, true); }
    public static int fishingInterval() { return Cfg.getI(FISHING_INTERVAL, 90); }

    private PterodactylusConfig() {}
}
