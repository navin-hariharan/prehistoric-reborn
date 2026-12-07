package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/** [monolophosaurus] Monolophosaurus jiangi: the single-crested lizard (see entity/Monolophosaurus). */
public final class MonolophosaurusConfig {
    private static ConfigSpec.BooleanValue ATTACK_PLAYERS;
    private static ConfigSpec.BooleanValue ATTACK_VILLAGERS;
    private static ConfigSpec.BooleanValue NATURAL_BREEDING;
    private static ConfigSpec.BooleanValue CREST_DISPLAY;
    private static ConfigSpec.BooleanValue CREST_CALL;
    private static ConfigSpec.BooleanValue PAIR_HUNTING;
    private static ConfigSpec.BooleanValue FISHING;
    private static ConfigSpec.DoubleValue MAX_HEALTH;
    private static ConfigSpec.DoubleValue ATTACK_DAMAGE;
    private static ConfigSpec.DoubleValue ARMOR;

    public static void define(ConfigSpec.Builder b) {
        b.push("monolophosaurus");
        ATTACK_PLAYERS = b.comment("Whether the Monolophosaurus hunts players (it hunts animals only when hungry).").define("attackPlayers", true);
        ATTACK_VILLAGERS = b.comment("Whether it hunts villagers and wandering traders.").define("attackVillagers", true);
        NATURAL_BREEDING = b.comment("Whether a well-fed male and female breed on their own and lay eggs.").define("naturalBreeding", true);
        CREST_DISPLAY = b.comment("Whether it shows its crest (side-on, head high, a hiss) at rivals and at what it squares up to: small",
                "creatures scatter, and a smaller predator squaring up to it backs down.").define("crestDisplay", true);
        CREST_CALL = b.comment("Whether it gives the resonating crest call (the hollow crest booms): at dawn and dusk, and when it starts a",
                "hunt or is attacked - its mate hears it from far off and comes.").define("crestCall", true);
        PAIR_HUNTING = b.comment("Whether a bonded pair hunts together: when one goes after something, its mate joins in.").define("pairHunting", true);
        FISHING = b.comment("Whether it fishes in lakes and rivers when hungry (wading in, snapping fish out of the water).").define("fishing", true);
        MAX_HEALTH = b.comment("Max health of an adult (the Allosaurus has 110, the Dilophosaurus 40).").defineInRange("maxHealth", 70.0D, 10.0D, 2000.0D);
        ATTACK_DAMAGE = b.comment("Bite damage.").defineInRange("attackDamage", 9.0D, 1.0D, 300.0D);
        ARMOR = b.comment("Natural armor points.").defineInRange("armor", 3.0D, 0.0D, 30.0D);
        b.pop();
    }

    public static boolean attackPlayers() { return Cfg.get(ATTACK_PLAYERS, true); }
    public static boolean attackVillagers() { return Cfg.get(ATTACK_VILLAGERS, true); }
    public static boolean naturalBreeding() { return Cfg.get(NATURAL_BREEDING, true); }
    public static boolean crestDisplay() { return Cfg.get(CREST_DISPLAY, true); }
    public static boolean crestCall() { return Cfg.get(CREST_CALL, true); }
    public static boolean pairHunting() { return Cfg.get(PAIR_HUNTING, true); }
    public static boolean fishing() { return Cfg.get(FISHING, true); }
    public static double maxHealth() { return Cfg.getD(MAX_HEALTH, 70.0D); }
    public static double attackDamage() { return Cfg.getD(ATTACK_DAMAGE, 9.0D); }
    public static double armor() { return Cfg.getD(ARMOR, 3.0D); }

    private MonolophosaurusConfig() {}
}
