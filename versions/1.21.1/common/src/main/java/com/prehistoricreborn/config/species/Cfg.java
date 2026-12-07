package com.prehistoricreborn.config.species;

import com.prehistoricreborn.config.ConfigSpec;

/** Reads a config value, or the default before the config is loaded (as IndominusConfig's own getters do). */
public final class Cfg {
    public static boolean get(ConfigSpec.BooleanValue value, boolean fallback) {
        if (value == null) return fallback;
        try {
            return value.get();
        } catch (IllegalStateException e) {
            return fallback;
        }
    }

    public static double getD(ConfigSpec.DoubleValue value, double fallback) {
        if (value == null) return fallback;
        try {
            return value.get();
        } catch (IllegalStateException e) {
            return fallback;
        }
    }

    public static int getI(ConfigSpec.IntValue value, int fallback) {
        if (value == null) return fallback;
        try {
            return value.get();
        } catch (IllegalStateException e) {
            return fallback;
        }
    }

    private Cfg() {}
}
