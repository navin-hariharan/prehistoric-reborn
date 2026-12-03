package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.Indoraptor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * The Indoraptor playing dead (how it got out of its cage): it lies collapsed and still, eyes shut, silent, healing -
 * and springs on whoever comes within reach of its jaws, turns their back on it close by, or tries to finish it off
 * (see Indoraptor#hurtWhileFeigning). Healed enough with someone near, it goes for them; if nobody comes, it gets up
 * quietly and slinks off to heal.
 */
public class IndoraptorFeignGoal extends Goal {
    private final Indoraptor raptor;

    public IndoraptorFeignGoal(Indoraptor raptor) {
        this.raptor = raptor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return this.raptor.isFeigning() && this.raptor.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.raptor.getNavigation().stop();
    }

    @Override
    public void tick() {
        Indoraptor r = this.raptor;
        r.getNavigation().stop();
        r.getMoveControl().setWantedPosition(r.getX(), r.getY(), r.getZ(), 0.0D);
        Vec3 v = r.getDeltaMovement();
        r.setDeltaMovement(0.0D, v.y, 0.0D);
        r.tickFeign();
        int t = r.getFeignTicks();
        if (t < 15) return;                                   // (still going down)

        LivingEntity nearest = null;
        double nearestD = Double.MAX_VALUE;
        boolean anyoneNear = false;
        for (LivingEntity e : r.level().getEntitiesOfClass(LivingEntity.class, r.getBoundingBox().inflate(16.0D, 4.0D, 16.0D), r::feignPrey)) {
            double d = r.distanceTo(e);
            if (d < 16.0D) anyoneNear = true;
            double head = r.headCenter().distanceTo(e.position().add(0.0D, e.getBbHeight() * 0.5D, 0.0D));
            // the one that leans in over the "corpse" (to take a tooth, to loot it, to make sure)
            if (head < 2.8D || d < 2.3D) {
                r.spring(e, "it came too close");
                return;
            }
            // close by, and turning away from it
            if (t > 60 && d < 7.0D && e instanceof Player p && !r.isWatchedBy(p) && r.inSightOf(p) && r.getRandom().nextInt(25) == 0) {
                r.spring(e, "it turned its back");
                return;
            }
            if (d < nearestD) {
                nearestD = d;
                nearest = e;
            }
        }
        // strong enough again, with someone close who isn't watching: up and at them
        if (t > 200 && nearest != null && nearestD < 14.0D && r.getHealth() >= r.getMaxHealth() * 0.55F
                && !(nearest instanceof Player p && r.isWatchedBy(p))) {
            r.spring(nearest, "healed enough");
            return;
        }
        if (t > 700 && !anyoneNear || t > 1600) r.giveUpFeign();
    }
}
