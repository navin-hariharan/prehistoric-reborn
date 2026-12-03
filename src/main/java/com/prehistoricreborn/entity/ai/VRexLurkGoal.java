package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.VastatosaurusRex;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Lying in wait (King Kong: the V-Rex so well hidden among the trees that it nearly had Ann before she saw it). With
 * nothing to hunt it picks the densest foliage nearby - leaves, ferns, tall grass, bushes, vines - walks in, crouches
 * low and stays still and silent, its head slowly sweeping the way it faces. Whatever it spots passing by, it bursts
 * out at in a charge (VastatosaurusRex#opensWithPounce). After a few minutes with nothing coming it moves on.
 */
public class VRexLurkGoal extends Goal {
    private static final int APPROACH = 0, LURK = 1;
    /** Foliage blocks needed around a spot for it to hide in (counted in a 7 x 5 x 7 box). */
    private static final int MIN_COVER = 18;

    private final VastatosaurusRex rex;
    private int phase;
    private int ticks;
    private int waitTicks;
    private int cooldown = 800;
    @Nullable
    private Vec3 spot;

    public VRexLurkGoal(VastatosaurusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (!IndominusConfig.vrexLurking() || this.rex.isBaby() || this.rex.getTarget() != null || this.rex.isRetreating()
                || this.rex.getBehaviourState() != IndominusState.IDLE || !this.rex.onGround() || this.rex.isInWater()
                || this.rex.isActionLocked() || this.rex.isHoldingPrey() || this.rex.shouldInvestigate()
                || this.rex.getRandom().nextInt(this.rex.wantsFood() ? 300 : 1500) != 0) {
            return false;
        }
        this.spot = this.findCover();
        return this.spot != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.spot != null && this.rex.getTarget() == null && !this.rex.isRetreating() && this.rex.isAlive()
                && !this.rex.isHoldingPrey() && !this.rex.shouldInvestigate() && this.rex.getBehaviourState() != IndominusState.SLEEP
                && (this.phase == LURK ? this.ticks < this.waitTicks : this.ticks < 600);
    }

    @Override
    public void start() {
        this.phase = APPROACH;
        this.ticks = 0;
        this.waitTicks = 2400 + this.rex.getRandom().nextInt(3600);          // 2 - 5 minutes, then it moves on
        ModLog.debug("{} heads into cover at {} to lie in wait", ModLog.who(this.rex), ModLog.pos(this.spot));
        this.rex.getNavigation().moveTo(this.spot.x, this.spot.y, this.spot.z, IndominusRex.SPEED_WALK);
    }

    @Override
    public void tick() {
        this.ticks++;
        if (this.spot == null) return;
        if (this.phase == APPROACH) {
            double d = Math.sqrt(Mth.square(this.spot.x - this.rex.getX()) + Mth.square(this.spot.z - this.rex.getZ()));
            if (d < 2.5D) {
                this.phase = LURK;
                this.ticks = 0;
                this.rex.getNavigation().stop();
                this.rex.setLurking(true);
            } else if (this.rex.getNavigation().isDone()) {
                if (this.ticks > 200) {
                    this.spot = null;                                         // can't get in there
                } else {
                    this.rex.getNavigation().moveTo(this.spot.x, this.spot.y, this.spot.z, IndominusRex.SPEED_WALK);
                }
            }
            return;
        }
        // crouched low and still, the head slowly sweeping across the way it faces
        this.rex.getNavigation().stop();
        float sweep = Mth.sin(this.ticks * 0.02F) * 55.0F;
        float yaw = (this.rex.yBodyRot + sweep) * Mth.DEG_TO_RAD;
        this.rex.getLookControl().setLookAt(this.rex.getX() - Mth.sin(yaw) * 16.0D, this.rex.getEyeY() - 1.0D,
                this.rex.getZ() + Mth.cos(yaw) * 16.0D, 5.0F, 10.0F);
    }

    @Override
    public void stop() {
        if (this.rex.getTarget() != null && this.rex.isLurking()) {
            this.rex.burstFromCover();                                        // the hunt takes over: a charge from cover
        } else {
            this.rex.setLurking(false);
        }
        this.spot = null;
        this.cooldown = 1200 + this.rex.getRandom().nextInt(1800);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    /** The densest patch of foliage within 16 blocks that its body fits into (null: no real cover around). */
    @Nullable
    private Vec3 findCover() {
        BlockPos c = this.rex.blockPosition();
        Vec3 best = null;
        int bestScore = MIN_COVER - 1;
        for (int i = 0; i < 24; i++) {
            int x = c.getX() + this.rex.getRandom().nextInt(33) - 16;
            int z = c.getZ() + this.rex.getRandom().nextInt(33) - 16;
            int y = this.rex.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (Math.abs(y - this.rex.getY()) > 4.0D) continue;
            Vec3 stand = new Vec3(x + 0.5D, y, z + 0.5D);
            int score = this.cover(new BlockPos(x, y, z));
            if (score > bestScore && this.rex.bodyFits(stand)) {
                bestScore = score;
                best = stand;
            }
        }
        return best;
    }

    private int cover(BlockPos base) {
        int n = 0;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = 0; dy <= 4; dy++) {
                    p.set(base.getX() + dx, base.getY() + dy, base.getZ() + dz);
                    if (isFoliage(this.rex.level().getBlockState(p))) n++;
                }
            }
        }
        return n;
    }

    private static boolean isFoliage(BlockState s) {
        return s.is(BlockTags.LEAVES) || s.is(Blocks.TALL_GRASS) || s.is(Blocks.SHORT_GRASS) || s.is(Blocks.FERN) || s.is(Blocks.LARGE_FERN)
                || s.is(Blocks.SWEET_BERRY_BUSH) || s.is(Blocks.VINE) || s.is(Blocks.BAMBOO) || s.is(Blocks.SUGAR_CANE)
                || s.is(Blocks.MANGROVE_ROOTS) || s.is(BlockTags.FLOWERS);
    }
}
