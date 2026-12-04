package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Zhenyuanopterus;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * The Zhenyuanopterus' fishing (the boreopterid fish trap: Lü 2010; the river-dolphin comparison). Hungry, it walks to
 * the shallows close by (or, already floating on the water, fishes where it is), faces out over the water, lowers its
 * head until the open jaws are just under the surface (the WADE pose) and waits, still as a heron. Then the <b>sweep</b>:
 * the head swings sideways through the water, jaws agape, and the needle teeth snap shut - a fish or a tadpole is caught
 * in the basket of teeth more often than not ({@link Zhenyuanopterus#startSweep}). It turns toward a real fish it sees in
 * the water first. Between tries it shifts along the shore a little; it stops when it has eaten its fill, is
 * disturbed, or has tried long enough. (No water close by: the flight goal takes it to a lake.)
 */
public class ZhenyuanopterusFishGoal extends net.minecraft.world.entity.ai.goal.Goal {
    private final Zhenyuanopterus z;
    @Nullable
    private BlockPos spot;
    private int ticks;
    private int waitTicks;
    private int sweeps;
    private int repath;

    public ZhenyuanopterusFishGoal(Zhenyuanopterus z) {
        this.z = z;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        Zhenyuanopterus b = this.z;
        if (!b.wantsToFish() || b.isFlying() || b.isActionLocked() || b.isPassenger() || b.getBehaviourState() == IndominusState.SLEEP) return false;
        if (b.canFishHere()) {
            this.spot = null;
            return true;
        }
        if ((b.tickCount + b.getId()) % 20 != 0) return false;
        this.spot = this.findShallows(12);
        return this.spot != null;
    }

    @Override
    public boolean canContinueToUse() {
        Zhenyuanopterus b = this.z;
        return !b.isFlying() && b.getTarget() == null && b.getEscapeTicks() <= 0 && b.getBehaviourState() != IndominusState.SLEEP
                && this.ticks < 1200 && (b.fishCaught() < 2 || b.isSweeping()) && (b.wantsFood() || b.needsHealing() || b.isSweeping());
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.sweeps = 0;
        this.waitTicks = 30 + this.z.getRandom().nextInt(40);
        this.z.resetFishCaught();
        if (this.spot != null) {
            this.z.getNavigation().moveTo(this.spot.getX() + 0.5D, this.spot.getY(), this.spot.getZ() + 0.5D, 0.8D);
            ModLog.info("{} wades out to fish at {}", ModLog.who(this.z), this.spot.toShortString());
        } else {
            ModLog.info("{} fishes from the water where it is", ModLog.who(this.z));
        }
    }

    @Override
    public void stop() {
        Zhenyuanopterus b = this.z;
        b.setWading(false);
        b.setFishCooldown(b.fishCaught() > 0 ? 900 + b.getRandom().nextInt(600) : 300);
        ModLog.info("{} stops fishing ({} caught in {} sweeps)", ModLog.who(b), b.fishCaught(), this.sweeps);
        this.spot = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        Zhenyuanopterus b = this.z;
        this.ticks++;
        // ---- still on its way to the water's edge
        if (!b.canFishHere()) {
            b.setWading(false);
            if (this.spot == null || b.getNavigation().isDone() && --this.repath < 0) {
                this.repath = 40;
                this.spot = this.findShallows(12);
                if (this.spot == null) {
                    this.ticks = Integer.MAX_VALUE / 2;                   // (nowhere to fish: give up)
                    return;
                }
                b.getNavigation().moveTo(this.spot.getX() + 0.5D, this.spot.getY(), this.spot.getZ() + 0.5D, 0.8D);
            }
            return;
        }
        // ---- in the water: stand (or float) still, facing out over the water (toward a fish it can see)
        b.getNavigation().stop();
        b.setWading(true);
        LivingEntity fish = this.nearestFish();
        Vec3 face = fish != null ? fish.position() : this.openWater();
        if (face != null && !b.isSweeping()) {
            b.turnBodyToward(face.x, face.z, 8.0F);
            b.getLookControl().setLookAt(face.x, b.getY() - 0.3D, face.z, 10.0F, 30.0F);
        }
        if (b.isSweeping()) return;
        if (--this.waitTicks > 0) return;
        b.startSweep();
        this.sweeps++;
        this.waitTicks = (fish != null ? 25 : 50) + b.getRandom().nextInt(50);
        // after a few empty sweeps, shift a couple of blocks along the shore
        if (this.sweeps % 4 == 0 && b.fishCaught() == 0) {
            BlockPos next = this.findShallows(5);
            if (next != null) {
                this.spot = next;
                b.setWading(false);
                b.getNavigation().moveTo(next.getX() + 0.5D, next.getY(), next.getZ() + 0.5D, 0.6D);
            }
        }
    }

    /** A real fish or tadpole in the water in front of it, within a few blocks. */
    @Nullable
    private LivingEntity nearestFish() {
        Zhenyuanopterus b = this.z;
        List<LivingEntity> fish = b.level().getEntitiesOfClass(LivingEntity.class, new AABB(b.blockPosition()).inflate(5.0D, 2.0D, 5.0D),
                e -> e.isAlive() && e.isInWater() && (e instanceof AbstractFish || e instanceof Tadpole));
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : fish) {
            double d = b.distanceToSqr(e);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        return best;
    }

    /** The direction with the most water in front of it (out from the bank). */
    @Nullable
    private Vec3 openWater() {
        Zhenyuanopterus b = this.z;
        Vec3 best = null;
        int bestN = -1;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            int n = 0;
            for (int k = 1; k <= 3; k++) {
                BlockPos p = b.blockPosition().relative(d, k);
                if (b.level().getFluidState(p).is(FluidTags.WATER) || b.level().getFluidState(p.below()).is(FluidTags.WATER)) n++;
            }
            if (n > bestN) {
                bestN = n;
                best = Vec3.atCenterOf(b.blockPosition().relative(d, 3));
            }
        }
        return best;
    }

    /**
     * Shallows within {@code r}: a water block over a solid bottom (no deeper than a block - it wades there, its feet on
     * the bottom) with land or more water round it - the edge of a lake or a river. Null if none.
     */
    @Nullable
    private BlockPos findShallows(int r) {
        Zhenyuanopterus b = this.z;
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        BlockPos c = b.blockPosition();
        for (int i = 0; i < 40; i++) {
            int x = c.getX() + b.getRandom().nextInt(2 * r + 1) - r;
            int zz = c.getZ() + b.getRandom().nextInt(2 * r + 1) - r;
            int top = b.groundBelow(x, zz) - 1;
            BlockPos w = new BlockPos(x, top, zz);
            if (!b.level().getFluidState(w).is(FluidTags.WATER)) continue;
            BlockPos bottom = w.below();
            if (b.level().getBlockState(bottom).getCollisionShape(b.level(), bottom).isEmpty()) continue;   // too deep to wade
            int water = 0;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                if (b.level().getFluidState(w.relative(d, 2)).is(FluidTags.WATER)) water++;
            }
            if (water < 1) continue;
            double d = w.distSqr(c);
            if (d < bestD) {
                bestD = d;
                best = w;
            }
        }
        return best;
    }
}
