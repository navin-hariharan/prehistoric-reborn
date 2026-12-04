package com.prehistoricreborn.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client-only settings (config/prehistoricreborn-client.toml): purely visual things that each player chooses for
 * themselves. Gameplay settings stay in the common config ({@link com.prehistoricreborn.IndominusConfig}).
 * Registered by {@link PrehistoricRebornClient}, so it never exists on a dedicated server.
 */
public final class PrehistoricClientConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue DILO_SCREEN_SPLAT;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("dilophosaurus");
        DILO_SCREEN_SPLAT = b.comment("Whether the Dilophosaurus' venom is drawn splattered and dripping down your screen when it hits you.")
                .define("screenSplat", true);
        b.pop();
        SPEC = b.build();
    }

    public static boolean diloScreenSplat() {
        try {
            return DILO_SCREEN_SPLAT.get();
        } catch (IllegalStateException e) {   // config not loaded yet
            return true;
        }
    }

    private PrehistoricClientConfig() {}
}
