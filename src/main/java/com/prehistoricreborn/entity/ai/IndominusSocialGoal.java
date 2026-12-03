package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.util.ModLog;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;
import java.util.List;

/**
 * Social behaviour between adults: either a dominance contest (threat display: puffed up, tail raised, hiss
 * and roar; the rival answers with a submission pose and backs off) or a friendly greeting (chirps & rumbles).
 * Adults also tend hatchlings: walk over and nuzzle them while the baby chirps back.
 */
public class IndominusSocialGoal extends Goal {
    private static final int DISPLAY = 0;
    private static final int GREET = 1;
    private static final int NURTURE = 2;

    private final IndominusRex rex;
    private IndominusRex other;
    private int mode;
    private int ticks;
    private int cooldown = 600;

    public IndominusSocialGoal(IndominusRex rex) {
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
                || this.rex.isActionLocked() || this.rex.getRandom().nextInt(200) != 0) {
            return false;
        }
        List<IndominusRex> near = this.rex.level().getEntitiesOfClass(IndominusRex.class, this.rex.getBoundingBox().inflate(18.0D),
                r -> r != this.rex && r.isAlive() && this.rex.isClanmate(r) && r.getTarget() == null
                        && r.getBehaviourState() == IndominusState.IDLE);
        if (near.isEmpty()) return false;
        this.other = near.get(this.rex.getRandom().nextInt(near.size()));
        if (this.other.isBaby()) {
            this.mode = NURTURE;
        } else {
            this.mode = this.rex.getRandom().nextInt(3) == 0 ? DISPLAY : GREET;
        }
        return true;
    }

    @Override
    public void start() {
        ModLog.debug("{} social behaviour", ModLog.who(this.rex));
        this.ticks = 0;
        if (this.mode == DISPLAY) {
            this.rex.setBehaviourState(IndominusState.THREAT);
            this.rex.playAction(IndominusAction.HISS);
            this.other.beginSubmit(this.rex, 90, false);
        } else if (this.mode == GREET) {
            this.rex.playAction(IndominusAction.CHIRP);
        }
    }

    @Override
    public boolean canContinueToUse() {
        if (this.other == null || !this.other.isAlive() || this.rex.getTarget() != null) return false;
        return switch (this.mode) {
            case DISPLAY -> this.ticks < 90 && this.rex.getBehaviourState() == IndominusState.THREAT;
            case GREET -> this.ticks < 70 && this.rex.getBehaviourState() == IndominusState.IDLE;
            default -> this.ticks < 160 && this.rex.getBehaviourState() == IndominusState.IDLE;
        };
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        if (this.mode == DISPLAY) this.rex.claimState();
        this.rex.getLookControl().setLookAt(this.other, 30.0F, 30.0F);
        switch (this.mode) {
            case DISPLAY -> {
                this.rex.getNavigation().stop();
                if (!this.rex.isFacing(this.other.getX(), this.other.getZ(), 25.0F)) {
                    this.rex.turnBodyToward(this.other.getX(), this.other.getZ(), 4.0F);
                }
                if (this.ticks == 30 && this.rex.getRandom().nextBoolean()) this.rex.playAction(IndominusAction.ROAR);
            }
            case GREET -> {
                this.rex.getNavigation().stop();
                if (this.ticks == 20) this.other.playAction(IndominusAction.CHIRP);
                if (this.ticks == 40) this.rex.playAction(IndominusAction.RUMBLE);
            }
            default -> {
                double dist = this.rex.distanceTo(this.other);
                if (dist > 6.0D) {
                    if (this.ticks % 10 == 1) this.rex.getNavigation().moveTo(this.other, IndominusRex.SPEED_WALK);
                } else {
                    this.rex.getNavigation().stop();
                    if (this.ticks % 50 == 0) {
                        this.rex.playAction(IndominusAction.NUZZLE);
                        this.other.playAction(IndominusAction.CHIRP);
                    }
                }
            }
        }
    }

    @Override
    public void stop() {
        if (this.rex.getBehaviourState() == IndominusState.THREAT) this.rex.setBehaviourState(IndominusState.IDLE);
        this.rex.getNavigation().stop();
        this.other = null;
        this.cooldown = 1200 + this.rex.getRandom().nextInt(1200);
    }
}
