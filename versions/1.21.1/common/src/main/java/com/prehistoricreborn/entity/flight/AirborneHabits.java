package com.prehistoricreborn.entity.flight;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * How the big fliers live in the air (shared by their flight code):
 * <ul>
 *   <li><b>On the wing most of the time</b> ({@link #launchDelay}): they take off again soon after landing - how soon
 *       is the config's [flying_mounts] airborneTime.</li>
 *   <li><b>Curving flight</b> ({@link #meander}): no ruler-straight lines - a slow weave across the line of flight
 *       (the turns are banked by the animation).</li>
 *   <li><b>Flap and glide</b> ({@link #flapBout}): even cruising level it gives a few strong beats every so often,
 *       then glides on.</li>
 *   <li><b>Someone walks up</b> ({@link #approacher}): it takes off - to come back down at them from the sky, or to get
 *       away ({@link FlierWaryGoal}).</li>
 * </ul>
 */
public final class AirborneHabits {
    private AirborneHabits() {}

    /** Ticks until it launches on a flight of its own again: base..base+spread, shorter the more airborne the config. */
    public static int launchDelay(RandomSource random, int base, int spread) {
        return Math.max(40, (int) ((base + random.nextInt(Math.max(1, spread))) / IndominusConfig.flymountAirborne()));
    }

    /** Whether it may launch on a flight right now at all (day or night - the soarers by day, when the air works). */
    public static double airborne() {
        return IndominusConfig.flymountAirborne();
    }

    /**
     * The flight direction it wants, bent into a slow weave across its line of flight (its own period and side, from
     * its id). None in a dive, nor close in to its target.
     */
    public static Vec3 meander(IndominusRex m, Vec3 want, double dist, boolean diving) {
        if (diving || dist < 10.0D || want.horizontalDistanceSqr() < 1.0E-4D) return want;
        float t = (m.tickCount + m.getId() * 37) * (0.018F + (m.getId() % 5) * 0.002F);
        double side = Mth.sin(t) * 0.35D + Mth.sin(t * 2.3F + 1.1F) * 0.12D;
        double k = Math.min(1.0D, (dist - 10.0D) / 20.0D);
        Vec3 flat = new Vec3(want.x, 0.0D, want.z);
        Vec3 across = new Vec3(-flat.z, 0.0D, flat.x);
        return want.add(across.scale(side * k));
    }

    /** In a bout of wingbeats (even cruising level): a few strong strokes every 5-8 seconds, then a long glide. */
    public static boolean flapBout(IndominusRex m) {
        int cycle = 110 + (m.getId() % 50);
        return (m.tickCount + m.getId() * 7) % cycle < 22;
    }

    /**
     * A player walking up to it (nearest, in sight, closer than range; half that for one creeping up sneaking).
     * Never for a tamed animal (its owner's people walk up to it all the time). Checked every 10 ticks.
     */
    @Nullable
    public static Player approacher(IndominusRex m, double range) {
        if (!IndominusConfig.flymountTakeOff() || (m.tickCount + m.getId()) % 10 != 0) return null;
        if (m instanceof OwnableEntity o && o.getOwnerUUID() != null) return null;
        Player best = null;
        double bestD = Double.MAX_VALUE;
        for (Player p : m.level().players()) {
            if (!p.isAlive() || p.isCreative() || p.isSpectator() || p.getVehicle() == m) continue;
            double r = p.isCrouching() ? range * 0.5D : range;
            double d = m.distanceToSqr(p);
            if (d < r * r && d < bestD && m.hasLineOfSight(p)) {
                best = p;
                bestD = d;
            }
        }
        return best;
    }
}
