package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * "Mesmerised by fire" (Camp Cretaceous: it stood staring at a lightning-struck tree until the fire died). When it
 * notices fire or a lit campfire nearby and has nothing to hunt, it walks over and stares at the flames - head
 * tilting, quite still - until they go out. Spotting prey still breaks the spell.
 */
public class ScorpiosFireGoal extends Goal {
    private static final int RANGE = 20;

    private final IndominusRex rex;
    @Nullable
    private BlockPos fire;
    private int scanCooldown;
    private int ticks;
    private int checkTicks;

    public ScorpiosFireGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    private boolean free() {
        IndominusState s = this.rex.getBehaviourState();
        return this.rex.getTarget() == null && !this.rex.isRetreating() && !this.rex.isBaby() && !this.rex.isActionLocked()
                && (s == IndominusState.IDLE || s == IndominusState.ALERT) && !this.rex.isRushingToBlast();
    }

    @Override
    public boolean canUse() {
        if (--this.scanCooldown > 0 || !this.free()) return false;
        this.scanCooldown = 80 + this.rex.getRandom().nextInt(40);
        this.fire = this.findFire();
        return this.fire != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.fire != null && this.rex.getTarget() == null && !this.rex.isRetreating() && this.ticks < 2400;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.checkTicks = 0;
        ModLog.info("{} is MESMERISED by fire at {}", ModLog.who(this.rex), this.fire.toShortString());
        if (this.rex.getBehaviourState() == IndominusState.ALERT) this.rex.setBehaviourState(IndominusState.IDLE);
    }

    @Override
    public void tick() {
        this.ticks++;
        if (this.fire == null) return;
        Vec3 f = Vec3.atCenterOf(this.fire);
        double dist = Math.sqrt(this.rex.distanceToSqr(f));
        this.rex.getLookControl().setLookAt(f.x, f.y, f.z, 10.0F, 30.0F);
        if (dist > 6.0D) {
            if (this.ticks % 20 == 1) this.rex.getNavigation().moveTo(f.x, f.y, f.z, IndominusRex.SPEED_WALK);
        } else {
            this.rex.getNavigation().stop();
        }
        if (++this.checkTicks >= 20) {
            this.checkTicks = 0;
            if (!isFire(this.rex.level().getBlockState(this.fire))) {
                BlockPos next = this.findFire();                 // the fire spread / moved: follow it, or the spell ends
                if (next == null) ModLog.info("{} - the fire has gone out; the spell is broken", ModLog.who(this.rex));
                this.fire = next;
            }
        }
    }

    @Override
    public void stop() {
        this.rex.getNavigation().stop();
        this.fire = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Nullable
    private BlockPos findFire() {
        BlockPos c = this.rex.blockPosition();
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-RANGE, -6, -RANGE), c.offset(RANGE, 10, RANGE))) {
            if (!isFire(this.rex.level().getBlockState(p))) continue;
            double d = p.distSqr(c);
            if (d < bestD) {
                bestD = d;
                best = p.immutable();
            }
        }
        return best;
    }

    private static boolean isFire(BlockState state) {
        return state.is(BlockTags.FIRE) || state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT);
    }
}
