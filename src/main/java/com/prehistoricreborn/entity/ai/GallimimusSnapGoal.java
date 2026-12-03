package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.Gallimimus;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Silverfish;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * The omnivore's snack: a hungry Gallimimus trots over to a "bug" scuttling about (a silverfish or an endermite) and
 * snaps it up with its beak - a peck, and it is gone. It never goes for anything bigger (no hunting).
 */
public class GallimimusSnapGoal extends Goal {
    private final Gallimimus galli;
    @Nullable
    private LivingEntity bug;
    private int ticks;
    private int cooldown = 100;

    public GallimimusSnapGoal(Gallimimus galli) {
        this.galli = galli;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (--this.cooldown > 0) return false;
        this.cooldown = 40;
        if (!this.galli.wantsFood() || this.galli.isStampeding() || this.galli.getTarget() != null || this.galli.isActionLocked()
                || this.galli.getBehaviourState() != IndominusState.IDLE) return false;
        List<LivingEntity> bugs = this.galli.level().getEntitiesOfClass(LivingEntity.class, this.galli.getBoundingBox().inflate(10.0D, 3.0D, 10.0D),
                e -> e.isAlive() && (e instanceof Silverfish || e instanceof Endermite));
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : bugs) {
            double d = this.galli.distanceToSqr(e);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        this.bug = best;
        return best != null;
    }

    @Override
    public void start() {
        this.ticks = 160;
    }

    @Override
    public boolean canContinueToUse() {
        return this.bug != null && this.bug.isAlive() && this.ticks > 0 && !this.galli.isStampeding() && this.galli.getTarget() == null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity b = this.bug;
        if (b == null) return;
        this.ticks--;
        this.galli.getLookControl().setLookAt(b, 30.0F, 30.0F);
        if (this.galli.distanceTo(b) < 1.6D + this.galli.getBbWidth() * 0.5D) {
            this.galli.getNavigation().stop();
            this.galli.playAction(IndominusAction.CHEW);
            b.hurt(this.galli.damageSources().mobAttack(this.galli), 40.0F);
            if (!b.isAlive()) {
                ModLog.info("{} snaps up {}", ModLog.who(this.galli), ModLog.who(b));
                this.galli.onAte();
            }
            this.bug = null;
            return;
        }
        if (this.ticks % 8 == 0 || this.galli.getNavigation().isDone()) {
            this.galli.getNavigation().moveTo(b, IndominusRex.SPEED_TROT);
        }
    }

    @Override
    public void stop() {
        this.bug = null;
        this.galli.getNavigation().stop();
        this.cooldown = 100;
    }
}
