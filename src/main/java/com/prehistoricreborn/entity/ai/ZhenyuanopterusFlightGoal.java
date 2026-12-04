package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.Zhenyuanopterus;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The Zhenyuanopterus' flight (the Quetzalcoatlus' flight goal, reworked for a lake fisher). It takes off with the quad
 * launch (from the ground or the water; from a perch it just drops off - {@link Zhenyuanopterus#takeOff}) and:
 * <ul>
 *   <li><b>LAKE</b> - hungry with no water close by: it flies off to the nearest lake or river it can find, glides down
 *       and settles on the water (there it floats and fishes: {@link ZhenyuanopterusFishGoal});</li>
 *   <li><b>PERCH</b> - toward evening (or now and then by day): up to a cliff top or a treetop near by, to roost and to
 *       watch the water (Teng et al. 2014: strong arms, weak legs - more time in the air and on cliffs than walking);</li>
 *   <li><b>WANDER</b> - every few minutes, a flight over to other water within its range, low over the surface;</li>
 *   <li><b>ESCAPE</b> - something big went for it, or a blast flushed it: up and away;</li>
 *   <li><b>LAND</b> - worn out, or done: down onto water if there is some below, else open ground.</li>
 * </ul>
 * Gliding costs little stamina, flapping more; it gets its breath back on the ground, the water or a perch.
 */
public class ZhenyuanopterusFlightGoal extends net.minecraft.world.entity.ai.goal.Goal {
    private enum Mode { LAKE, PERCH, WANDER, ESCAPE, LAND }

    private static final int MAX_FLIGHT = 2400;

    private final Zhenyuanopterus z;
    private Mode mode = Mode.LAND;
    private int ticks;
    private int modeTicks;
    private int cooldown = 200;
    private int wanderIn = 1200;
    @Nullable
    private Vec3 point;
    @Nullable
    private BlockPos perchTop;

    public ZhenyuanopterusFlightGoal(Zhenyuanopterus z) {
        this.z = z;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
    }

    // =========================================================================== when it flies

    @Override
    public boolean canUse() {
        Zhenyuanopterus b = this.z;
        if (b.isFlying()) {                                             // (caught the air from a fall, or loaded in the air)
            this.mode = Mode.LAND;
            b.consumeCaughtAir();
            return true;
        }
        if (this.cooldown > 0) this.cooldown--;
        if (this.wanderIn > 0) this.wanderIn--;
        if (!IndominusConfig.zhenFlight() || b.isBaby() || b.isActionLocked() || b.isPassenger() || b.getFlightStamina() < 0.3F) return false;
        if (b.getEscapeTicks() > 0) return this.begin(Mode.ESCAPE, "escapes " + ModLog.who(b.getEscapeFrom()));
        if (b.isSleeping() || b.isSweeping() || b.getTarget() != null || this.cooldown > 0) return false;
        if (b.wantsToFish() && !b.isInWater() && this.nearWater(b.blockPosition(), 12) == null) {
            this.point = this.findWater(64);
            if (this.point != null) return this.begin(Mode.LAKE, "flies off to fish at " + ModLog.pos(this.point));
        }
        long t = b.level().getDayTime() % 24000L;
        boolean evening = t > 11500L && t < 13500L;
        if (b.getPerch() == null && !b.isInWater() && (evening && b.getRandom().nextInt(200) == 0 || b.getRandom().nextInt(3000) == 0)) {
            this.perchTop = this.findPerch(24);
            if (this.perchTop != null) return this.begin(Mode.PERCH, "flies up to a perch at " + this.perchTop.toShortString());
        }
        if (this.wanderIn <= 0 && !b.isRestTime() && b.getFlightStamina() > 0.8F) {
            this.wanderIn = 2400 + b.getRandom().nextInt(3600);
            this.point = this.findWater(64);
            if (this.point == null) {
                double a = b.getRandom().nextDouble() * Math.PI * 2.0D;
                Vec3 p = b.position().add(Math.cos(a) * 40.0D, 0.0D, Math.sin(a) * 40.0D);
                this.point = new Vec3(p.x, b.groundBelow(p.x, p.z), p.z);
            }
            return this.begin(Mode.WANDER, "flies off over the country");
        }
        return false;
    }

    private boolean begin(Mode mode, String why) {
        this.mode = mode;
        ModLog.info("{} takes to the air: {}", ModLog.who(this.z), why);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.z.isFlying() && this.z.isAlive();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.modeTicks = 0;
        if (!this.z.isFlying()) this.z.takeOff();
    }

    @Override
    public void stop() {
        this.cooldown = 120 + this.z.getRandom().nextInt(120);
        this.z.setDiving(false);
        this.point = null;
    }

    private void setMode(Mode m) {
        if (m != this.mode) ModLog.debug("{} flight: {} -> {}", ModLog.who(this.z), this.mode, m);
        this.mode = m;
        this.modeTicks = 0;
        if (m == Mode.LAND) this.point = null;
    }

    // =========================================================================== flying

    @Override
    public void tick() {
        Zhenyuanopterus b = this.z;
        this.ticks++;
        this.modeTicks++;
        boolean worn = b.getFlightStamina() < 0.08F || this.ticks > MAX_FLIGHT;
        if (worn && this.mode != Mode.LAND && this.mode != Mode.ESCAPE) this.setMode(Mode.LAND);
        switch (this.mode) {
            case LAKE, WANDER -> this.toWater();
            case PERCH -> this.toPerch();
            case ESCAPE -> this.escape();
            case LAND -> this.descend();
        }
        // settled on the water (it floats), or touched down on dry ground
        if (b.isFlying() && this.ticks > 15) {
            if (b.isInWater() && this.mode != Mode.ESCAPE) {
                b.land();
            } else if (b.onGround() && this.mode != Mode.PERCH) {
                b.land();
            }
        }
    }

    /** Out over the water, then a long glide down onto it (low over the surface for the last stretch). */
    private void toWater() {
        Zhenyuanopterus b = this.z;
        if (this.point == null) {
            this.setMode(Mode.LAND);
            return;
        }
        double flat = Math.sqrt(Mth.square(this.point.x - b.getX()) + Mth.square(this.point.z - b.getZ()));
        int ground = b.groundBelow(b.getX(), b.getZ());
        double cruise = Math.max(ground, this.point.y) + (this.mode == Mode.WANDER ? 12.0D : 10.0D);
        double alt = flat > 20.0D ? cruise : this.point.y + Math.max(0.0D, flat * 0.35D) - 0.3D;
        b.setFlyTarget(new Vec3(this.point.x, alt, this.point.z), flat > 20.0D ? 0.8D : 0.45D);
        if (this.modeTicks > 900) this.setMode(Mode.LAND);
    }

    /** Up to the perch, slowing as it comes in; it lands on its feet and folds its wings. */
    private void toPerch() {
        Zhenyuanopterus b = this.z;
        if (this.perchTop == null || !b.goodPerch(this.perchTop)) {
            this.setMode(Mode.LAND);
            return;
        }
        Vec3 spot = Vec3.atBottomCenterOf(this.perchTop.above());
        double flat = Math.sqrt(Mth.square(spot.x - b.getX()) + Mth.square(spot.z - b.getZ()));
        double alt = flat > 6.0D ? spot.y + 3.0D + flat * 0.1D : spot.y + 0.2D;
        b.setFlyTarget(new Vec3(spot.x, alt, spot.z), flat > 6.0D ? 0.6D : 0.25D);
        if (flat < 1.5D && b.getY() - spot.y < 1.2D && (b.onGround() || b.getY() - spot.y < 0.4D)) {
            b.land();
            b.setPerch(this.perchTop.above());
            b.getNavigation().stop();
            b.setDeltaMovement(Vec3.ZERO);
            ModLog.info("{} settles on its perch at {}", ModLog.who(b), this.perchTop.toShortString());
        } else if (this.modeTicks > 600) {
            this.setMode(Mode.LAND);
        }
    }

    private void escape() {
        Zhenyuanopterus b = this.z;
        LivingEntity from = b.getEscapeFrom();
        if (this.point == null) {
            Vec3 away = from != null ? b.position().subtract(from.position()).multiply(1.0D, 0.0D, 1.0D) : b.getLookAngle();
            away = away.lengthSqr() > 1.0E-4D ? away.normalize() : new Vec3(1.0D, 0.0D, 0.0D);
            Vec3 p = b.position().add(away.scale(36.0D));
            this.point = new Vec3(p.x, b.groundBelow(p.x, p.z) + 14.0D, p.z);
        }
        b.setFlyTarget(this.point, 0.9D);
        if (b.position().distanceTo(this.point) < 6.0D || this.modeTicks > 500) {
            b.endEscape();
            Vec3 water = this.findWater(48);
            this.point = water;
            this.setMode(water != null ? Mode.LAKE : Mode.LAND);
            if (water != null) this.point = water;
        }
    }

    private void descend() {
        Zhenyuanopterus b = this.z;
        if (this.point == null) {
            // down onto water if there is some below or close by, else open ground ahead
            Vec3 water = this.findWater(24);
            if (water != null) {
                this.point = water;
            } else {
                Vec3 ahead = b.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
                Vec3 p = b.position().add(ahead.scale(8.0D));
                this.point = new Vec3(p.x, b.groundBelow(p.x, p.z), p.z);
            }
        }
        double flat = Math.sqrt(Mth.square(this.point.x - b.getX()) + Mth.square(this.point.z - b.getZ()));
        b.setFlyTarget(new Vec3(this.point.x, this.point.y + Math.max(0.0D, flat * 0.3D) - 0.5D, this.point.z), 0.45D);
        if (this.modeTicks > 500) b.land();
    }

    // =========================================================================== finding water and perches

    /** Water within {@code r} blocks (horizontal) of {@code c}, at the surface, or null. */
    @Nullable
    private BlockPos nearWater(BlockPos c, int r) {
        Zhenyuanopterus b = this.z;
        for (int i = 0; i < 24; i++) {
            int x = c.getX() + b.getRandom().nextInt(2 * r + 1) - r;
            int zz = c.getZ() + b.getRandom().nextInt(2 * r + 1) - r;
            if (b.waterAt(x + 0.5D, zz + 0.5D)) return new BlockPos(x, b.groundBelow(x, zz) - 1, zz);
        }
        return null;
    }

    /** The water surface (a lake, a river: water at least 2x2 and not a puddle) nearest of a few looks round, or null. */
    @Nullable
    private Vec3 findWater(int r) {
        Zhenyuanopterus b = this.z;
        Vec3 best = null;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < 48; i++) {
            double a = b.getRandom().nextDouble() * Math.PI * 2.0D;
            double d = 4.0D + b.getRandom().nextDouble() * r;
            double x = b.getX() + Math.cos(a) * d, zz = b.getZ() + Math.sin(a) * d;
            if (!b.waterAt(x, zz) || !b.waterAt(x + 1.5D, zz) || !b.waterAt(x, zz + 1.5D) || !b.waterAt(x - 1.5D, zz - 1.5D)) continue;
            BlockPos surface = BlockPos.containing(x, b.groundBelow(x, zz) - 1, zz);
            if (!b.level().getFluidState(surface).is(FluidTags.WATER) || !b.level().canSeeSky(surface.above())) continue;
            if (d < bestD) {
                bestD = d;
                best = new Vec3(x, surface.getY() + 0.9D, zz);
            }
        }
        return best;
    }

    /** A cliff top or a treetop standing well above the ground round it, with room to land; nearer water is better. */
    @Nullable
    private BlockPos findPerch(int r) {
        Zhenyuanopterus b = this.z;
        BlockPos best = null;
        double bestScore = 0.0D;
        for (int i = 0; i < 40; i++) {
            int x = b.getBlockX() + b.getRandom().nextInt(2 * r + 1) - r;
            int zz = b.getBlockZ() + b.getRandom().nextInt(2 * r + 1) - r;
            int top = b.groundBelow(x, zz);
            int low = Integer.MAX_VALUE;
            for (int[] o : new int[][] {{4, 0}, {-4, 0}, {0, 4}, {0, -4}}) low = Math.min(low, b.groundBelow(x + o[0], zz + o[1]));
            int rise = top - low;
            if (rise < 5) continue;
            BlockPos stand = new BlockPos(x, top - 1, zz);
            if (!b.goodPerch(stand)) continue;
            double score = Math.min(rise, 16) + (this.nearWater(stand, 10) != null ? 4.0D : 0.0D) - 0.05D * Math.sqrt(stand.distSqr(b.blockPosition()));
            if (score > bestScore) {
                bestScore = score;
                best = stand;
            }
        }
        return best;
    }
}
