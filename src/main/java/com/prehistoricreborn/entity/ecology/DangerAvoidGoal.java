package com.prehistoricreborn.entity.ecology;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Keeps a dinosaur away from a fizzing creeper and from the warden, the wither, the dragon and other bosses
 * ({@link FoodChain#nearestDanger}). Added to every dinosaur when it joins a level (VanillaMobReactions), at a priority
 * above all of its own goals and holding MOVE and LOOK: while it runs, strolling, grazing, herding, hunting and the rest
 * can't take the legs back (the goal selector blocks them), so nothing fights over the navigation. Not the lab hybrids
 * (they go for these), the swimmers or anything in the air, riding or asleep ({@link FoodChain#avoidsDangers}).
 */
public class DangerAvoidGoal extends Goal {
    /** Below every goal the dinosaurs register (they start at 0). */
    public static final int PRIORITY = -1;

    private final IndominusRex rex;
    @Nullable
    private LivingEntity danger;
    private int scanIn;
    private int repath;

    public DangerAvoidGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (--this.scanIn > 0) return false;
        this.scanIn = 5;                                                    // (a box scan every 5 ticks, not every tick)
        if (!FoodChain.avoidsDangers(this.rex)) return false;
        this.danger = FoodChain.nearestDanger(this.rex);
        return this.danger != null;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity d = this.danger;
        if (d == null || !d.isAlive() || d.level() != this.rex.level() || !FoodChain.avoidsDangers(this.rex)) return false;
        double r = FoodChain.dangerRadius(this.rex, d) + 4.0D;              // a little further than it had to: no dithering at the edge
        return r > 4.0D && this.rex.distanceToSqr(d) < r * r;
    }

    @Override
    public void start() {
        ModLog.debug("{} keeps away from {}", ModLog.who(this.rex), ModLog.who(this.danger));
        if (this.rex.getTarget() == this.danger) this.rex.setTarget(null);
        this.repath = 0;
    }

    @Override
    public void tick() {
        LivingEntity d = this.danger;
        if (d == null) return;
        if (this.rex.getTarget() == d) this.rex.setTarget(null);
        if (--this.repath <= 0 || this.rex.getNavigation().isDone()) {
            this.repath = 10;
            Vec3 to = this.rex.fleePoint(d.position(), 14);
            if (to != null) this.rex.getNavigation().moveTo(to.x, to.y, to.z, IndominusRex.SPEED_RUN);
        }
        this.rex.getLookControl().setLookAt(d, 30.0F, 30.0F);
    }

    @Override
    public void stop() {
        this.danger = null;
        this.scanIn = 0;
        this.rex.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
