package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.util.ModLog;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Adults walk to nearby eggs, crouch over the nest, nudge the eggs and rumble to them. */
public class IndominusTendNestGoal extends Goal {
    private final IndominusRex rex;
    private BlockPos egg;
    private int ticks;
    private int crouchTicks;
    private int cooldown = 300;

    public IndominusTendNestGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (this.rex.isBaby() || this.rex.getBehaviourState() != IndominusState.IDLE || this.rex.getTarget() != null
                || this.rex.isActionLocked() || this.rex.getRandom().nextInt(100) != 0) {
            return false;
        }
        this.egg = this.findEgg();
        if (this.egg == null) this.cooldown = 600 + this.rex.getRandom().nextInt(600);   // no eggs about: look again later
        return this.egg != null;
    }

    private BlockPos findEgg() {
        BlockPos known = this.rex.getNestPos();
        if (known != null && this.isEgg(known)) return known;
        BlockPos origin = this.rex.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-12, -3, -12), origin.offset(12, 3, 12))) {
            if (this.isEgg(p)) {
                BlockPos found = p.immutable();
                this.rex.setNestPos(found);
                return found;
            }
        }
        return null;
    }

    private boolean isEgg(BlockPos pos) {
        return this.rex.level().getBlockState(pos).getBlock() instanceof IndominusEggBlock;
    }

    @Override
    public void start() {
        ModLog.debug("{} tends its nest", ModLog.who(this.rex));
        this.ticks = 0;
        this.crouchTicks = 0;
        this.rex.getNavigation().moveTo(this.egg.getX() + 0.5D, this.egg.getY(), this.egg.getZ() + 0.5D, IndominusRex.SPEED_WALK);
    }

    @Override
    public boolean canContinueToUse() {
        if (this.egg == null || !this.isEgg(this.egg) || this.rex.getTarget() != null) return false;
        IndominusState s = this.rex.getBehaviourState();
        if (this.crouchTicks > 0) return s == IndominusState.NEST && this.crouchTicks < 220;
        return s == IndominusState.IDLE && this.ticks < 400;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        this.rex.claimState();
        Vec3 c = Vec3.atCenterOf(this.egg);
        this.rex.getLookControl().setLookAt(c.x, c.y, c.z, 20.0F, 30.0F);
        double reach = 5.0D * this.rex.sizeScale() / IndominusRex.MODEL_SCALE;
        if (this.crouchTicks == 0) {
            if (this.rex.distanceToSqr(c) < reach * reach) {
                this.rex.getNavigation().stop();
                if (!this.rex.isFacing(c.x, c.z, 25.0F)) {
                    this.rex.turnBodyToward(c.x, c.z, 5.0F);
                } else {
                    this.rex.setBehaviourState(IndominusState.NEST);
                    this.crouchTicks = 1;
                }
            } else if (this.ticks % 20 == 0) {
                this.rex.getNavigation().moveTo(c.x, c.y, c.z, IndominusRex.SPEED_WALK);
            }
        } else {
            this.crouchTicks++;
            this.rex.getNavigation().stop();
            if (this.crouchTicks % 55 == 30) this.rex.playAction(IndominusAction.EGG_NUDGE);
            if (this.crouchTicks % 90 == 60) this.rex.playAction(IndominusAction.RUMBLE);
        }
    }

    @Override
    public void stop() {
        if (this.rex.getBehaviourState() == IndominusState.NEST) this.rex.setBehaviourState(IndominusState.IDLE);
        this.rex.getNavigation().stop();
        this.cooldown = 600 + this.rex.getRandom().nextInt(600);
    }
}
