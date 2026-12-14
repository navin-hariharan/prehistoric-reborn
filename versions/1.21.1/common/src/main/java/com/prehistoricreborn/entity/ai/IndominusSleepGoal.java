package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.util.ModLog;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/**
 * Sleeps at night (and takes rare day naps): yawn, lie down, slow breathing, dream twitches.
 * Woken by loud sounds (see IndominusRex#onHeard), by being hurt, or by morning.
 */
public class IndominusSleepGoal extends Goal {
    private final IndominusRex rex;
    private int ticks;
    private int maxTicks;
    private int cooldown = 200;

    public IndominusSleepGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.rex.getBehaviourState() == IndominusState.SLEEP && this.rex.getTarget() == null) return true;  // resumed (reload)
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (this.rex.getBehaviourState() != IndominusState.IDLE || this.rex.getTarget() != null || this.rex.isInLove()
                || this.rex.isAmbushing() || this.rex.isRetreating()
                || !this.rex.onGround() || this.rex.isInWater() || this.rex.isActionLocked() || this.rex.staysAwake()) {
            return false;
        }
        boolean night = this.rex.isRestTime();             // (night - or day, for the nocturnal Scorpios)
        if (this.rex.getRandom().nextInt(night ? 60 : 3000) != 0) return false;
        Player near = this.rex.level().getNearestPlayer(this.rex, 10.0D);
        return near == null || near.isCreative() || near.isSpectator();
    }

    @Override
    public void start() {
        ModLog.debug("{} goes to sleep", ModLog.who(this.rex));
        this.ticks = 0;
        this.maxTicks = this.rex.isRestTime() ? 12000 : 1200 + this.rex.getRandom().nextInt(1200);
        this.rex.getNavigation().stop();
        if (this.rex.getBehaviourState() != IndominusState.SLEEP) {        // fresh sleep (not resumed after a reload)
            this.rex.playAction(IndominusAction.YAWN);
            this.rex.setBehaviourState(IndominusState.SLEEP);
        }
        this.rex.claimState();
    }

    @Override
    public boolean canContinueToUse() {
        if (this.rex.getBehaviourState() != IndominusState.SLEEP || this.rex.getTarget() != null) return false;
        if (this.ticks > this.maxTicks) return false;
        return !(!this.rex.isRestTime() && this.ticks > 600 && this.rex.getRandom().nextInt(400) == 0);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        this.rex.claimState();
        this.rex.getNavigation().stop();
    }

    @Override
    public void stop() {
        boolean wasAsleep = this.rex.getBehaviourState() == IndominusState.SLEEP;
        if (wasAsleep) {
            this.rex.wakeUp();                       // -> IDLE + get-up animation (stretches follow via idle actions)
        }
        this.cooldown = 600 + this.rex.getRandom().nextInt(600);
    }
}
