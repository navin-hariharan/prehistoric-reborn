package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/**
 * The Pachyrhinosaurus' config section ("pachyrhinosaurus"). What it has from the Styracosaurus it is built on (the calf
 * ring, the frill display that bluffs hunters, the spiked frill, territory, mixed herds) follows the Styracosaurus'
 * switches.
 */
public final class PachyrhinosaurusConfig {
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;
    private static ConfigSpec.BooleanValue BOSS_RAM;
    private static ConfigSpec.BooleanValue ICE_BREAKER;
    private static ConfigSpec.BooleanValue COLD_HARDY;
    private static ConfigSpec.BooleanValue SNOW_GRAZING;
    private static ConfigSpec.BooleanValue MIGRATION;
    private static ConfigSpec.DoubleValue MIGRATION_DAYS;
    private static ConfigSpec.DoubleValue MIGRATION_DISTANCE;
    private static ConfigSpec.BooleanValue LEADER_CONTESTS;

    public static void define(ConfigSpec.Builder b) {
        b.push("pachyrhinosaurus");
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Styracosaurus has 90).").defineInRange("maxHealth", 110.0D, 10.0D, 1000.0D);
        ATTACK_DAMAGE = b.comment("Ram damage (the charge hits for x1.6 of it).").defineInRange("attackDamage", 10.0D, 1.0D, 100.0D);
        ARMOR = b.comment("Natural armor points (the T. rex has 7).").defineInRange("armor", 9.0D, 0.0D, 30.0D);
        BOSS_RAM = b.comment("The boss ram: no horn on its nose but a huge flat boss of bone - its charge does not pierce (no bleeding) but",
                "hits like a battering ram: the target is hurled back much further and left dazed and weakened.").define("bossRam", true);
        ICE_BREAKER = b.comment("Breaking the ice (the herds crossing the frozen rivers of Alaska): charging, or walking into it, it smashes",
                "through ice with its boss.").define("iceBreaker", true);
        COLD_HARDY = b.comment("Cold-hardy (it lived through polar winters): it never freezes in powder snow and is not slowed by it.")
                .define("coldHardy", true);
        SNOW_GRAZING = b.comment("Snow grazing: in winter it scrapes the snow off the grass with its feet and boss to graze.").define("snowGrazing", true);
        MIGRATION = b.comment("The migration (Walking with Dinosaurs 3D, Prehistoric Planet's \"Ice Worlds\"): every few days the herd's leader",
                "sets off on a long trek and the herd follows, then the next time back the other way.").define("migration", true);
        MIGRATION_DAYS = b.comment("Minecraft days between migrations.").defineInRange("migrationDays", 3.0D, 1.0D, 30.0D);
        MIGRATION_DISTANCE = b.comment("How far one migration goes (blocks).").defineInRange("migrationDistance", 160.0D, 32.0D, 1000.0D);
        LEADER_CONTESTS = b.comment("Herd leader contests (Patchi and Scowler): two males shove boss to boss; the winner leads the herd (and",
                "its migrations) for the next few days.").define("leaderContests", true);
        b.pop();
    }

    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 110.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 10.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 9.0D); }
    public static boolean bossRam() { return Cfg.get(BOSS_RAM, true); }
    public static boolean iceBreaker() { return Cfg.get(ICE_BREAKER, true); }
    public static boolean coldHardy() { return Cfg.get(COLD_HARDY, true); }
    public static boolean snowGrazing() { return Cfg.get(SNOW_GRAZING, true); }
    public static boolean migration() { return Cfg.get(MIGRATION, true); }
    public static int migrationDays() { return (int) Math.round(Cfg.getD(MIGRATION_DAYS, 3.0D)); }
    public static int migrationDistance() { return (int) Math.round(Cfg.getD(MIGRATION_DISTANCE, 160.0D)); }
    public static boolean leaderContests() { return Cfg.get(LEADER_CONTESTS, true); }

    private PachyrhinosaurusConfig() {}
}
