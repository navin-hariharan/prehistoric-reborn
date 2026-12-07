package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Shunosaurus' config section ("shunosaurus"). What it has from its cousin the Camarasaurus (spoon teeth and a tough
 * diet, the migration in a column, the vocal herd, hatchlings hiding, the calf ring, the rear-up stomp) follows the
 * Camarasaurus' switches.
 */
public final class ShunosaurusConfig {
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue SPIKED_CLUB;
    private static ConfigSpec.BooleanValue CLUB_STANCE;
    private static ConfigSpec.BooleanValue WARNING_SWING;
    private static ConfigSpec.BooleanValue CLUB_CONTEST;

    public static void define(ConfigSpec.Builder b) {
        b.push("shunosaurus");
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Camarasaurus has 260): a small sauropod, ~11 blocks long.")
                .defineInRange("maxHealth", 130.0D, 10.0D, 2000.0D);
        ATTACK_DAMAGE = b.comment("Tail damage (the club hits for x1.9 of it; a hatchling x0.15).").defineInRange("attackDamage", 9.0D, 1.0D, 100.0D);
        ARMOR = b.comment("Natural armor points (the T. rex has 7).").defineInRange("armor", 5.0D, 0.0D, 30.0D);
        SPIKED_CLUB = b.comment("The spiked tail club: what the club at the end of its tail strikes is crushed and torn - x1.9 damage, a broken",
                "bone (each blow deepens it) and bleeding from the spikes; a big predator struck on the leg staggers. The thick of the",
                "tail only shoves.").define("spikedClub", true);
        CLUB_STANCE = b.comment("The club stance: an enemy that comes at it is met side-on, the tail swung round toward it, instead of",
                "head-on.").define("clubStance", true);
        WARNING_SWING = b.comment("The warning swing: a predator prowling round the herd sees the club swung through the air - an ordinary",
                "predator often thinks better of it (not a starving one, never a lab hybrid).").define("warningSwing", true);
        CLUB_CONTEST = b.comment("The club contest: now and then two adult males stand tail to tail and knock their clubs together in turn",
                "until one gives up (a shove, no real wounds).").define("clubContest", true);
        b.pop();
    }

    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 130.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 9.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 5.0D); }
    public static boolean spikedClub() { return Cfg.get(SPIKED_CLUB, true); }
    public static boolean clubStance() { return Cfg.get(CLUB_STANCE, true); }
    public static boolean warningSwing() { return Cfg.get(WARNING_SWING, true); }
    public static boolean clubContest() { return Cfg.get(CLUB_CONTEST, true); }

    private ShunosaurusConfig() {}
}
