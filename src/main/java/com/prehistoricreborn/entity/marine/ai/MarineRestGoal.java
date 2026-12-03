package com.prehistoricreborn.entity.marine.ai;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.marine.MarineAnimal;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Sleep in the water (at night; now and then a short nap by day): an air-breather drifts up to lie just under the
 * surface, its back awash, and dozes there (it wakes to breathe - that goal comes first); a water-breather settles
 * near the bottom. Eyes shut, the slowest of tail beats. Woken by being hurt, by loud sounds (the shared hearing),
 * by morning, or when it gets hungry.
 */
public class MarineRestGoal extends Goal {
    private final MarineAnimal animal;
    private int ticks;
    private int maxTicks;
    private int cooldown = 300;
    private Vec3 spot = Vec3.ZERO;

    public MarineRestGoal(MarineAnimal animal) {
        this.animal = animal;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        MarineAnimal a = this.animal;
        if (a.getBehaviourState() == IndominusState.SLEEP && a.getTarget() == null && a.isInWater()) return true;   // (resumed)
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (a.getBehaviourState() != IndominusState.IDLE || a.getTarget() != null || a.isInLove() || a.isRetreating()
                || !a.isInWater() || a.isActionLocked() || a.getHeldPrey() != null || a.isHungry()) {
            return false;
        }
        if (a.getRandom().nextInt(a.isRestTime() ? 80 : 4000) != 0) return false;
        Player near = a.level().getNearestPlayer(a, 12.0D);
        return near == null || near.isCreative() || near.isSpectator();
    }

    @Override
    public void start() {
        MarineAnimal a = this.animal;
        this.ticks = 0;
        this.maxTicks = a.isRestTime() ? 9000 : 900 + a.getRandom().nextInt(900);
        a.getNavigation().stop();
        if (a.getBehaviourState() != IndominusState.SLEEP) {
            a.playAction(IndominusAction.YAWN);
            a.setBehaviourState(IndominusState.SLEEP);
        }
        a.claimState();
        double y = a.breathesAir() ? a.maxFeetY() - 0.3D : a.getY() - 3.0D;
        this.spot = new Vec3(a.getX(), y, a.getZ());
        ModLog.debug("{} goes to sleep in the water", ModLog.who(a));
    }

    @Override
    public boolean canContinueToUse() {
        MarineAnimal a = this.animal;
        if (a.getBehaviourState() != IndominusState.SLEEP || a.getTarget() != null || !a.isInWater() || a.needsAir()) return false;
        if (this.ticks > this.maxTicks || a.isHungry() && this.ticks > 1200) return false;
        return !(!a.isRestTime() && this.ticks > 600 && a.getRandom().nextInt(400) == 0);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        MarineAnimal a = this.animal;
        this.ticks++;
        a.claimState();
        a.getNavigation().stop();
        // drift to its resting depth, very slowly
        if (Math.abs(a.getY() - this.spot.y) > 0.6D) {
            a.getMoveControl().setWantedPosition(this.spot.x, this.spot.y, this.spot.z, IndominusRex.SPEED_STALK * 0.6D);
        }
    }

    @Override
    public void stop() {
        if (this.animal.getBehaviourState() == IndominusState.SLEEP) this.animal.wakeUp();
        this.cooldown = 600 + this.animal.getRandom().nextInt(600);
    }
}
