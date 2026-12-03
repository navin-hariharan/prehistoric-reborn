package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Indoraptor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * The Indoraptor and the Targeting Laser:
 * <ul>
 *   <li>while the laser is being aimed it stands still and watches the red dot (it roared when it first heard the
 *       signal - Indoraptor#hearLaser), waiting for the lock;</li>
 *   <li>locked onto something that isn't a creature (a boat, a minecart, an armour stand...), it charges over and
 *       smashes it. (A creature it hunts with the normal hunt, opening with a charge.)</li>
 * </ul>
 */
public class IndoraptorLaserGoal extends Goal {
    /** Ticks into the bite when the jaws close on the object. */
    private static final int BITE_HIT = 8;

    private final Indoraptor raptor;
    private int repath;
    private int biteAge = -1;

    public IndoraptorLaserGoal(Indoraptor raptor) {
        this.raptor = raptor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.raptor.isAlive() && !this.raptor.isFeigning() && !this.raptor.isBaby()
                && (this.raptor.isWatchingLaser() || this.raptor.getLaserObject() != null);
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
        this.repath = 0;
        this.biteAge = -1;
        this.raptor.setStalking(false);
        this.raptor.setCharging(false);
        if (this.raptor.isWatchingLaser()) this.raptor.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.raptor.setCharging(false);
        this.biteAge = -1;
    }

    @Override
    public void tick() {
        Indoraptor r = this.raptor;
        Entity object = r.getLaserObject();
        if (object == null) {
            // watching the dot: still, head turned to it, body squaring up
            Vec3 dot = r.getLaserDot();
            r.getNavigation().stop();
            r.setCharging(false);
            if (dot != null) {
                r.getLookControl().setLookAt(dot.x, dot.y, dot.z, 40.0F, 40.0F);
                if (!r.isFacing(dot.x, dot.z, 25.0F)) r.turnBodyToward(dot.x, dot.z, 10.0F);
            }
            return;
        }
        // charging at a marked object, then smashing it
        Vec3 c = object.getBoundingBox().getCenter();
        r.getLookControl().setLookAt(c.x, c.y, c.z, 30.0F, 30.0F);
        double reach = Math.sqrt(object.getBoundingBox().distanceToSqr(r.position().add(0.0D, 1.0D, 0.0D)));
        if (this.biteAge >= 0) {
            r.getNavigation().stop();
            if (++this.biteAge == BITE_HIT) r.smashLaserObject();
            if (this.biteAge >= IndominusAction.BITE.duration) this.biteAge = -1;
            return;
        }
        if (reach < 2.2D) {
            r.getNavigation().stop();
            r.setCharging(false);
            r.turnBodyToward(c.x, c.z, 30.0F);
            if (r.isFacing(c.x, c.z, 40.0F) && !r.isActionLocked()) {
                r.playAction(IndominusAction.BITE);
                this.biteAge = 0;
            }
            return;
        }
        r.setCharging(true);
        if (--this.repath <= 0) {
            this.repath = 5;
            if (!r.getNavigation().moveTo(c.x, object.getY(), c.z, IndominusRex.SPEED_CHARGE)) {
                r.getMoveControl().setWantedPosition(c.x, object.getY(), c.z, IndominusRex.SPEED_CHARGE);
            }
        }
    }
}
