package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Indoraptor;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * The Indoraptor at an iron door it can't open by hand: it goes to the button or lever beside the door (on its own
 * side - see Indoraptor#tickSwitchPlan), reaches up and works it with its claws, and runs through while the door is
 * open (the hunt goal takes over again at once). It gives up after 10 seconds if it can't get to it.
 */
public class IndoraptorSwitchGoal extends Goal {
    private static final int MAX_TICKS = 200;
    /** Ticks into PRESS when the claws hit the switch. */
    private static final int PRESS_TICK = 7;

    private final Indoraptor raptor;
    private int ticks;
    private int repath;
    private int pressAge = -1;

    public IndoraptorSwitchGoal(Indoraptor raptor) {
        this.raptor = raptor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.raptor.getSwitchPos() != null && this.raptor.isAlive() && !this.raptor.isFeigning() && !this.raptor.isBaby();
    }

    @Override
    public boolean canContinueToUse() {
        return (this.raptor.getSwitchPos() != null || this.pressAge >= 0) && this.raptor.isAlive() && !this.raptor.isFeigning()
                && this.ticks < MAX_TICKS;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.repath = 0;
        this.pressAge = -1;
        this.raptor.setCharging(false);
    }

    @Override
    public void stop() {
        if (this.raptor.getSwitchPos() != null) {
            ModLog.debug("{} couldn't get to the switch - gives up on the iron door", ModLog.who(this.raptor));
            this.raptor.clearSwitchPlan(400);
        }
        this.pressAge = -1;
    }

    @Override
    public void tick() {
        Indoraptor r = this.raptor;
        this.ticks++;
        if (this.pressAge >= 0) {
            this.pressAge++;
            r.getNavigation().stop();
            if (this.pressAge >= PRESS_TICK) {
                r.pressSwitch();                                            // (clears the plan and runs for the door)
                this.pressAge = -1;                                          // the goal ends: the hunt takes over
            }
            return;
        }
        BlockPos sw = r.getSwitchPos();
        if (sw == null) return;
        if (!r.switchStillValid()) {
            r.clearSwitchPlan(60);
            return;
        }
        Vec3 c = Vec3.atCenterOf(sw);
        r.getLookControl().setLookAt(c.x, c.y, c.z, 30.0F, 30.0F);
        double reach = r.position().add(0.0D, 1.0D, 0.0D).distanceTo(c);
        if (reach < 2.2D) {
            r.getNavigation().stop();
            r.turnBodyToward(c.x, c.z, 30.0F);
            if (r.isFacing(c.x, c.z, 35.0F) && !r.isActionLocked()) {
                r.playAction(IndominusAction.PRESS);
                this.pressAge = 0;
            }
            return;
        }
        if (--this.repath <= 0) {
            this.repath = 10;
            r.getNavigation().moveTo(c.x, sw.getY(), c.z, IndominusRex.SPEED_TROT);
        }
    }
}
