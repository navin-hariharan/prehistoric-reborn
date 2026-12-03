package com.prehistoricreborn.entity.locomotion;

import com.prehistoricreborn.IndominusConfig;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * A per-world budget of full path searches per tick, shared by every dinosaur: with a herd of thirty, the planning
 * is spread over a few ticks instead of all landing on one (an animal that has to wait keeps following its old path,
 * or steers straight at its goal, and plans next tick).
 */
public final class PathBudget {
    private PathBudget() {}

    private static final class Counter {
        long time = Long.MIN_VALUE;
        int used;
    }

    private static final Map<Level, Counter> COUNTERS = new WeakHashMap<>();

    /** Takes one search from this tick's budget; false if it's spent. */
    public static boolean take(Level level) {
        Counter c = COUNTERS.computeIfAbsent(level, l -> new Counter());
        long now = level.getGameTime();
        if (c.time != now) {
            c.time = now;
            c.used = 0;
        }
        if (c.used >= IndominusConfig.pathBudget()) return false;
        c.used++;
        return true;
    }
}
