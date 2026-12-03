package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Suchomimus;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The Suchomimus' river life, when it has nothing better to do (by day): it walks to the shallows at the bank of a
 * river or lake (water one or two blocks deep over a firm bottom, with dry land beside it), wades in and stands there,
 * still, watching the bank, for half a minute or more (longer when it is hungry). Fish that swim by are taken by its
 * fishing goal; whatever comes down to the water and is spotted gets the crocodile snap ({@link Suchomimus#specialAttack}).
 * Interrupted by a hunt, an alarm, a Spinosaurus, nightfall or a fish.
 */
public class SuchomimusShallowsGoal extends Goal {
    private static final int SEARCH = 20;
    private final Suchomimus sucho;
    @Nullable
    private BlockPos spot;
    private int ticks;
    private int waitFor;
    private boolean arrived;
    private int cooldown = 300;

    public SuchomimusShallowsGoal(Suchomimus sucho) {
        this.sucho = sucho;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    private boolean free() {
        Suchomimus s = this.sucho;
        return s.isAlive() && IndominusConfig.suchoWaterSnap() && !s.isBaby() && s.getTarget() == null && !s.isRetreating()
                && !s.isFleeing() && !s.isSleeping() && !s.isFishing() && s.getBehaviourState() == IndominusState.IDLE
                && !s.shouldInvestigate() && s.level().isDay();
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (!this.free() || this.sucho.isActionLocked()) return false;
        this.cooldown = 200;
        this.spot = this.findShallows();
        return this.spot != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.free() && this.spot != null && this.ticks < (this.arrived ? this.waitFor : 600);
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.arrived = false;
        boolean hungry = this.sucho.wantsFood() || this.sucho.needsHealing();
        this.waitFor = (hungry ? 1200 : 600) + this.sucho.getRandom().nextInt(600);
        BlockPos p = this.spot;
        if (p != null) {
            ModLog.info("{} heads for the shallows at {}", ModLog.who(this.sucho), ModLog.pos(Vec3.atBottomCenterOf(p)));
            this.sucho.getNavigation().moveTo(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, IndominusRex.SPEED_WALK);
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        BlockPos p = this.spot;
        if (p == null) return;
        this.ticks++;
        if (!this.arrived) {
            double dx = p.getX() + 0.5D - this.sucho.getX(), dz = p.getZ() + 0.5D - this.sucho.getZ();
            if (dx * dx + dz * dz < 2.5D * 2.5D || this.sucho.isInWater() && this.sucho.getNavigation().isDone()) {
                this.arrived = true;
                this.ticks = 0;
                this.sucho.getNavigation().stop();
                this.sucho.setWading(true);
                ModLog.info("{} stands in the shallows, watching the bank", ModLog.who(this.sucho));
            } else if (this.ticks % 40 == 0 && this.sucho.getNavigation().isDone()) {
                this.sucho.getNavigation().moveTo(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, IndominusRex.SPEED_WALK);
            }
            return;
        }
        // still as a log; now and then it turns its head to look along the bank
        this.sucho.getNavigation().stop();
        if (this.ticks % 70 == 1) {
            RandomSource r = this.sucho.getRandom();
            double a = r.nextDouble() * Math.PI * 2.0D;
            this.sucho.getLookControl().setLookAt(this.sucho.getX() + Math.cos(a) * 10.0D, this.sucho.getEyeY() - 1.0D,
                    this.sucho.getZ() + Math.sin(a) * 10.0D, 10.0F, 10.0F);
        }
    }

    @Override
    public void stop() {
        if (this.arrived) ModLog.debug("{} leaves the shallows", ModLog.who(this.sucho));
        this.sucho.setWading(false);
        this.sucho.getNavigation().stop();
        this.spot = null;
        this.cooldown = 600 + this.sucho.getRandom().nextInt(900);
    }

    /** A wading spot near it: water 1-2 deep over a firm bottom, open above, with dry land within two blocks. */
    @Nullable
    private BlockPos findShallows() {
        Level level = this.sucho.level();
        RandomSource r = this.sucho.getRandom();
        BlockPos origin = this.sucho.blockPosition();
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < 48; i++) {
            int x = origin.getX() + r.nextInt(SEARCH * 2 + 1) - SEARCH;
            int z = origin.getZ() + r.nextInt(SEARCH * 2 + 1) - SEARCH;
            for (int dy = 3; dy >= -4; dy--) {
                BlockPos p = new BlockPos(x, origin.getY() + dy, z);
                if (!level.getFluidState(p).is(FluidTags.WATER) || !level.getFluidState(p.above()).isEmpty()
                        || !level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()) {
                    continue;
                }
                int depth = 1;
                BlockPos bottom = p.below();
                if (level.getFluidState(bottom).is(FluidTags.WATER)) {
                    depth = 2;
                    bottom = bottom.below();
                }
                if (level.getFluidState(bottom).is(FluidTags.WATER) || !level.getBlockState(bottom).isFaceSturdy(level, bottom, Direction.UP)) {
                    break;
                }
                if (!this.landBeside(level, p)) break;
                BlockPos stand = depth == 2 ? p.below() : p;
                double d = origin.distSqr(stand);
                if (d < bestD) {
                    Path path = this.sucho.getNavigation().createPath(stand, 2);
                    if (path != null && path.canReach()) {
                        best = stand;
                        bestD = d;
                    }
                }
                break;
            }
            if (best != null && i > 16) break;
        }
        return best;
    }

    private boolean landBeside(Level level, BlockPos surface) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx == 0 && dz == 0) continue;
                for (int dy = -1; dy <= 0; dy++) {
                    BlockPos q = surface.offset(dx, dy, dz);
                    if (level.getFluidState(q).isEmpty() && level.getBlockState(q).isFaceSturdy(level, q, Direction.UP)
                            && level.getFluidState(q.above()).isEmpty()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
