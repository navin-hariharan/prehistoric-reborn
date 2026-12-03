package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.ScorpiosRex;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Ambush from above (Camp Cretaceous: it attacks from the trees). With nothing to hunt - mostly at night - it walks to
 * a tall tree, climbs the trunk, settles on top of the canopy and waits there, watching the ground (it picks things
 * out faster from up there). Anything it spots below it drops onto with a pounce (see ScorpiosRex#specialAttack).
 * After a while it climbs down - or just jumps - and moves on.
 */
public class ScorpiosPerchGoal extends Goal {
    private static final int APPROACH = 0, CLIMB = 1, SETTLE = 2, PERCHED = 3;

    private final ScorpiosRex rex;
    private int phase;
    private int ticks;
    private int phaseTicks;
    private int waitTicks;
    private int cooldown = 600;
    @Nullable
    private BlockPos trunk;
    private int perchY;
    private double lastY;
    private int stuck;

    public ScorpiosPerchGoal(ScorpiosRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (!IndominusConfig.scorpClimbing() || this.rex.isBaby() || this.rex.getTarget() != null || this.rex.isRetreating()
                || this.rex.getBehaviourState() != IndominusState.IDLE || !this.rex.onGround() || this.rex.isInWater()
                || this.rex.isActionLocked() || this.rex.getRandom().nextInt(this.rex.level().isNight() ? 200 : 1200) != 0) {
            return false;
        }
        return this.findTree();
    }

    @Override
    public boolean canContinueToUse() {
        return this.trunk != null && this.rex.getTarget() == null && !this.rex.isRetreating() && this.rex.isAlive()
                && this.rex.getBehaviourState() != IndominusState.SLEEP && (this.phase == PERCHED ? this.phaseTicks < this.waitTicks : this.ticks < 600);
    }

    @Override
    public void start() {
        this.phase = APPROACH;
        this.ticks = 0;
        this.phaseTicks = 0;
        this.stuck = 0;
        this.lastY = this.rex.getY();
        this.waitTicks = 1200 + this.rex.getRandom().nextInt(1800);
        ModLog.debug("{} heads for a tree at {} to climb (canopy top y {})", ModLog.who(this.rex), this.trunk.toShortString(), this.perchY);
        this.rex.getNavigation().moveTo(this.trunk.getX() + 0.5D, this.rex.getY(), this.trunk.getZ() + 0.5D, IndominusRex.SPEED_WALK);
    }

    @Override
    public void tick() {
        this.ticks++;
        this.phaseTicks++;
        if (this.trunk == null) return;
        Vec3 t = new Vec3(this.trunk.getX() + 0.5D, this.rex.getY(), this.trunk.getZ() + 0.5D);
        double h = Math.sqrt(Mth.square(t.x - this.rex.getX()) + Mth.square(t.z - this.rex.getZ()));
        switch (this.phase) {
            case APPROACH -> {
                if (h < 2.2D + this.rex.getBbWidth() * 0.5D) {
                    this.enter(CLIMB);
                } else if (this.rex.getNavigation().isDone()) {
                    this.rex.getMoveControl().setWantedPosition(t.x, t.y, t.z, IndominusRex.SPEED_WALK);
                }
            }
            case CLIMB -> {
                // press into the trunk: the collision makes it climb (ScorpiosRex#tick); the canopy carries it up too
                this.rex.getNavigation().stop();
                this.rex.getMoveControl().setWantedPosition(t.x, this.rex.getY() + 2.0D, t.z, IndominusRex.SPEED_WALK);
                if (this.rex.getY() >= this.perchY - 0.2D) this.enter(SETTLE);
                this.stuck = this.rex.getY() - this.lastY < 0.02D ? this.stuck + 1 : 0;
                this.lastY = this.rex.getY();
                if (this.stuck > 60) this.giveUp("can't get up the trunk");
            }
            case SETTLE -> {
                // step out onto the top of the canopy
                this.rex.getMoveControl().setWantedPosition(t.x, this.perchY, t.z, IndominusRex.SPEED_STALK);
                if (this.rex.onGround() && this.rex.getY() >= this.perchY - 1.5D || this.phaseTicks > 60) {
                    if (this.rex.getY() >= this.perchY - 2.5D) {
                        this.enter(PERCHED);
                        this.rex.setPerched(true);
                    } else {
                        this.giveUp("slipped off the canopy");
                    }
                }
            }
            case PERCHED -> {
                this.rex.getNavigation().stop();
                // crouched low on the canopy, head slowly sweeping the ground below
                float sweep = Mth.sin(this.phaseTicks * 0.025F) * 80.0F;
                float yaw = (this.rex.yBodyRot + sweep) * Mth.DEG_TO_RAD;
                this.rex.getLookControl().setLookAt(this.rex.getX() - Mth.sin(yaw) * 14.0D, this.rex.getY() - 6.0D,
                        this.rex.getZ() + Mth.cos(yaw) * 14.0D, 8.0F, 20.0F);
                if (!this.rex.onGround() && this.rex.getY() < this.perchY - 3.0D) this.giveUp("fell off its perch");
            }
            default -> { }
        }
    }

    private void enter(int phase) {
        this.phase = phase;
        this.phaseTicks = 0;
        this.stuck = 0;
        this.lastY = this.rex.getY();
    }

    private void giveUp(String why) {
        ModLog.debug("{} gives up climbing: {}", ModLog.who(this.rex), why);
        this.trunk = null;
    }

    @Override
    public void stop() {
        this.rex.setPerched(false);
        this.rex.getNavigation().stop();
        this.trunk = null;
        this.cooldown = 1200 + this.rex.getRandom().nextInt(1200);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    /** A real tree close by: a trunk at least 4 logs tall with a canopy whose top is 6-22 blocks above it. */
    private boolean findTree() {
        BlockPos c = this.rex.blockPosition();
        for (int i = 0; i < 30; i++) {
            int x = c.getX() + this.rex.getRandom().nextInt(25) - 12;
            int z = c.getZ() + this.rex.getRandom().nextInt(25) - 12;
            BlockPos base = null;
            for (int dy = -3; dy <= 3; dy++) {
                BlockPos p = new BlockPos(x, c.getY() + dy, z);
                if (this.rex.level().getBlockState(p).is(BlockTags.LOGS) && !this.rex.level().getBlockState(p.below()).is(BlockTags.LOGS)) {
                    base = p;
                    break;
                }
            }
            if (base == null) continue;
            int logs = 0;
            while (logs < 30 && this.rex.level().getBlockState(base.above(logs)).is(BlockTags.LOGS)) logs++;
            if (logs < 4) continue;
            int top = this.rex.level().getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            if (!this.rex.level().getBlockState(new BlockPos(x, top - 1, z)).is(BlockTags.LEAVES)) continue;
            if (top - this.rex.getY() < 6 || top - this.rex.getY() > 22) continue;
            this.trunk = base;
            this.perchY = top;
            return true;
        }
        return false;
    }
}
