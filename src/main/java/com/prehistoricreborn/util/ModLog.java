package com.prehistoricreborn.util;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

/**
 * Central logger for Prehistoric Reborn (logger name "PrehistoricReborn", so you can grep for it).
 * <ul>
 *   <li><b>INFO</b> - important events (spawns, deaths, kills, hunts starting / ending, ambushes, fights, retreats,
 *       eggs, config) - written to <b>logs/latest.log</b> (and debug.log).</li>
 *   <li><b>DEBUG</b> - the detailed AI trace (every sound heard and the reaction, sightings and the detection meter,
 *       state changes, actions, attacks and whether they land, hunt phases, goals starting / stopping, ...) -
 *       written to <b>logs/debug.log</b>. Switched by the {@code verboseLogging} config option (default off).</li>
 *   <li>{@code debugToLatestLog = true} also writes the detailed trace to latest.log (logged at INFO).</li>
 * </ul>
 * Very frequent messages (footsteps, the detection meter, ...) are throttled per entity so the logs stay readable.
 */
public final class ModLog {
    public static final Logger LOG = LoggerFactory.getLogger("PrehistoricReborn");
    private static final Map<Entity, Map<String, Long>> THROTTLE = new WeakHashMap<>();

    private ModLog() {}

    // ------------------------------------------------------------------ levels

    public static void info(String message, Object... args) {
        LOG.info(message, args);
    }

    public static void warn(String message, Object... args) {
        LOG.warn(message, args);
    }

    public static void error(String message, Object... args) {
        LOG.error(message, args);
    }

    public static boolean verbose() {
        return IndominusConfig.verboseLogging();
    }

    /** Is the detailed trace going anywhere? Guard hot call sites with this so no strings are built for nothing. */
    public static boolean tracing() {
        return verbose() && (LOG.isDebugEnabled() || IndominusConfig.debugToLatestLog());
    }

    /** Detailed AI trace: debug.log (or latest.log too, if debugToLatestLog is on). */
    public static void debug(String message, Object... args) {
        if (!tracing()) return;
        if (IndominusConfig.debugToLatestLog()) {
            LOG.info("[debug] " + message, args);
        } else {
            LOG.debug(message, args);
        }
    }

    /** Like {@link #debug} but at most once per {@code intervalTicks} for this entity and key. */
    public static void debugThrottled(Entity entity, String key, int intervalTicks, String message, Object... args) {
        if (!tracing()) return;
        synchronized (THROTTLE) {
            Map<String, Long> last = THROTTLE.computeIfAbsent(entity, e -> new HashMap<>());
            long now = entity.level().getGameTime();
            Long prev = last.get(key);
            if (prev != null && now - prev < intervalTicks && now >= prev) return;
            last.put(key, now);
        }
        debug(message, args);
    }

    // ------------------------------------------------------------------ formatting
    // The helpers below hand the logger a placeholder that is only turned into text if the message is actually
    // written: with the detailed trace switched off, a debug line costs next to nothing.

    /** A log argument formatted on demand (by the logger, on this thread, only for a message that is written). */
    private record Lazy(Supplier<String> text) {
        @Override
        public String toString() {
            return this.text.get();
        }
    }

    /** A number with this many decimals, for a log message. */
    public static Object num(double value, int decimals) {
        return new Lazy(() -> String.format("%." + decimals + "f", value));
    }

    /** "Indominus#123[jungle adult clan:1a2b hp 120/150 IDLE] @ 10,64,-5 minecraft:overworld" */
    private static String describeRex(IndominusRex rex) {
        return String.format("%s#%d[%s %s clan:%s hp %.0f/%.0f %s] @ %s %s", rex.speciesLabel(), rex.getId(), rex.variantName(),
                rex.isBaby() ? "hatchling" : "adult", rex.getClan().toString().substring(0, 4), rex.getHealth(), rex.getMaxHealth(),
                rex.getBehaviourState(), pos(rex.position()), rex.level().dimension().location());
    }

    /** "Player 'Steve'#7 @ 12,64,3" / "minecraft:cow#55 @ ..." / "none" */
    public static Object who(@Nullable Entity e) {
        return e == null ? "none" : new Lazy(() -> describe(e));
    }

    private static String describe(Entity e) {
        if (e instanceof IndominusRex rex) return describeRex(rex);
        String name = e instanceof Player p ? "Player '" + p.getGameProfile().getName() + "'" : EntityType.getKey(e.getType()).toString();
        String hp = e instanceof LivingEntity le ? String.format(" hp %.1f", le.getHealth()) : "";
        return name + "#" + e.getId() + hp + " @ " + pos(e.position());
    }

    public static Object pos(@Nullable Vec3 v) {
        return v == null ? "-" : new Lazy(() -> String.format("%.1f,%.1f,%.1f", v.x, v.y, v.z));
    }
}
