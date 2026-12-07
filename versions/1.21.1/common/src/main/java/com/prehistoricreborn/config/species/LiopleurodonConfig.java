package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/** [liopleurodon] - the pliosaur, the wild apex of the Jurassic seas (built on the Mosasaurus). */
public final class LiopleurodonConfig {
    private static ConfigSpec.BooleanValue ATTACK_PLAYERS, ATTACK_VILLAGERS, NATURAL_BREEDING, GIANT, SCENT, DIVE_CHARGE, EDGE_LUNGE,
            DRAG_UNDER, TWIST, HUNTS_MOUNTS, BOATS, BREAK_BOATS, BLOOD_SCENT, STRANDING, MAGICAL;
    private static ConfigSpec.DoubleValue MAX_HEALTH, ATTACK_DAMAGE, ARMOR, SCENT_RANGE, LEAP_CHANCE, AMBUSH_DAMAGE, PLAYER_HIT_CAP,
            DRAG_SECONDS, GIANT_SCALE;

    public static void define(ConfigSpec.Builder b) {
        b.push("liopleurodon");
        ATTACK_PLAYERS = b.comment("Whether the Liopleurodon hunts players in the water, in boats and at the water's edge.").define("attackPlayers", true);
        ATTACK_VILLAGERS = b.comment("Whether it hunts villagers that come within its reach.").define("attackVillagers", true);
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own (live young, born in the water).").define("naturalBreeding", true);
        MAX_HEALTH = b.comment("Max health of an adult at its real size (~7.5 blocks). The giant size multiplies it by 2.5.")
                .defineInRange("maxHealth", 90.0D, 10.0D, 2000.0D);
        ATTACK_DAMAGE = b.comment("Bite damage at its real size (the giant size x1.6; the grip x0.35 every second while it drags you under).")
                .defineInRange("attackDamage", 13.0D, 1.0D, 200.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 4.0D, 0.0D, 30.0D);
        GIANT = b.comment("The Walking with Dinosaurs size: the 1999 series made it a 25 m, 150 t giant (the real animal was ~6.4 m).",
                "false = its real size (~7.5 blocks long); true = the 'Sea Monsters' giant (giantScale times bigger, ~19 blocks at 2.6).")
                .define("walkingWithDinosaursGiant", false);
        GIANT_SCALE = b.comment("How much bigger the Walking with Dinosaurs giant is than the real animal.").defineInRange("giantScale", 2.6D, 1.0D, 4.0D);
        SCENT = b.comment("Directional smell (Cruickshank et al. 1991: water flowing through its nostrils): it scents living prey in the",
                "water out of sight - not only bleeding prey - and follows the scent to it.").define("scentTracking", true);
        SCENT_RANGE = b.comment("How far it scents prey in the water (blocks).").defineInRange("scentRange", 40.0D, 4.0D, 96.0D);
        DIVE_CHARGE = b.comment("Whether it hunts prey at the surface from the deep: it dives out of sight below and charges straight up.")
                .define("ambushFromTheDeep", true);
        LEAP_CHANCE = b.comment("Chance that a charge from below ends in a leap out of the water.").defineInRange("leapChance", 0.2D, 0.0D, 1.0D);
        EDGE_LUNGE = b.comment("Whether it surges out onto the beach to grab prey at the water's edge (Walking with Dinosaurs: the",
                "Eustreptospondylus on the shore) and slides back in with it.").define("beachLunge", true);
        DRAG_UNDER = b.comment("Whether it seizes what it can carry (players included) and drags it down.").define("dragUnder", true);
        TWIST = b.comment("Twist-feeding (pliosaurs, as crocodiles): it rolls with prey in its jaws, tearing - the grip hurts more and",
                "big prey loses chunks.").define("twistFeeding", true);
        HUNTS_MOUNTS = b.comment("Whether it hunts the Plesiosaurus and the Ichthyosaurus - tamed ones too (they flee from it).")
                .define("huntsPlesiosaursAndIchthyosaurs", true);
        BOATS = b.comment("Whether it rams boats from below and capsizes them.").define("capsizeBoats", true);
        BREAK_BOATS = b.comment("Whether a boat it rams breaks apart. Needs capsizeBoats.").define("breakBoats", false);
        BLOOD_SCENT = b.comment("Whether it smells blood in the water from far off (64 blocks) and comes.").define("bloodScent", true);
        STRANDING = b.comment("Whether it dries out and takes damage when stranded out of the water for long.").define("strandingDamage", true);
        AMBUSH_DAMAGE = b.comment("Damage multiplier of the strike from below / from the beach lunge.").defineInRange("ambushDamageMultiplier", 1.5D, 0.1D, 10.0D);
        PLAYER_HIT_CAP = b.comment("The most one of its blows can deal to a player, as a fraction of the player's max health. 1.0 = no cap.")
                .defineInRange("playerHitCap", 0.5D, 0.05D, 10.0D);
        DRAG_SECONDS = b.comment("How long it holds a player under before it lets go.").defineInRange("dragUnderSecondsPlayers", 3.5D, 0.5D, 30.0D);
        MAGICAL = b.comment("The 'Charlie the Unicorn' easter egg: a Liopleurodon named 'Magical Liopleurodon' with a name tag sparkles,",
                "never attacks players and now and then leaves a gift of sugar for the one it guides (to Candy Mountain).").define("magicalLiopleurodon", true);
        b.pop();
    }

    public static boolean attackPlayers() { return Cfg.get(ATTACK_PLAYERS, true); }
    public static boolean attackVillagers() { return Cfg.get(ATTACK_VILLAGERS, true); }
    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 90.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 13.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 4.0D); }
    public static boolean giant() { return Cfg.get(GIANT, false); }
    public static double giantScale() { return Cfg.getD(GIANT_SCALE, 2.6D); }
    public static boolean scentTracking() { return Cfg.get(SCENT, true); }
    public static double scentRange() { return Cfg.getD(SCENT_RANGE, 40.0D); }
    public static boolean diveCharge() { return Cfg.get(DIVE_CHARGE, true); }
    public static double leapChance() { return Cfg.getD(LEAP_CHANCE, 0.2D); }
    public static boolean edgeLunge() { return Cfg.get(EDGE_LUNGE, true); }
    public static boolean dragUnder() { return Cfg.get(DRAG_UNDER, true); }
    public static boolean twistFeeding() { return Cfg.get(TWIST, true); }
    public static boolean huntsMounts() { return Cfg.get(HUNTS_MOUNTS, true); }
    public static boolean boats() { return Cfg.get(BOATS, true); }
    public static boolean breakBoats() { return Cfg.get(BREAK_BOATS, false); }
    public static boolean bloodScent() { return Cfg.get(BLOOD_SCENT, true); }
    public static boolean stranding() { return Cfg.get(STRANDING, true); }
    public static double ambushDamage() { return Cfg.getD(AMBUSH_DAMAGE, 1.5D); }
    public static double playerHitCap() { return Cfg.getD(PLAYER_HIT_CAP, 0.5D); }
    public static double dragSeconds() { return Cfg.getD(DRAG_SECONDS, 3.5D); }
    public static boolean magical() { return Cfg.get(MAGICAL, true); }

    private LiopleurodonConfig() {}
}
