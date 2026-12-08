package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;
import java.util.EnumSet;

/**
 * Gets out of deep water. A swimming Indominus with nothing to fight heads for the nearest dry bank it can climb
 * out onto and swims there in a straight, steady line (no wandering in circles); with no bank in reach it keeps
 * swimming the way it is facing until one comes into range. Climbs the bank with a lunge if it bumps into it.
 *
 * Holds only MOVE: the vanilla FloatGoal keeps it at the surface at the same time (a real swimmer floats itself and
 * only heads for the bank once it has had nothing to do in the water for a while - SwimController#readyToLeave).
 */
public class IndominusLeaveWaterGoal extends Goal {
    private static final int SEARCH_RADIUS = 28;
    private static final int MAX_TICKS = 900;

    private final IndominusRex rex;
    @Nullable
    private Vec3 shore;
    private boolean pathed;
    private int ticks;
    private int repath;
    private int cooldown;
    private float heading;

    public IndominusLeaveWaterGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        // swimming for a while, or standing about in the shallows (a wading animal never counted as swimming: it stood in
        // the water by the bank for good)
        boolean wet = this.rex.swimTicks() >= 30 || this.rex.wadeIdleTicks() >= 60;
        return this.rex.isAlive() && wet && this.rex.getTarget() == null
                && !this.rex.isRetreating() && !this.rex.isActionLocked()
                && this.rex.readyToLeaveWater();      // (a real swimmer stays in while it has a reason to: SwimController)
    }

    @Override
    public boolean canContinueToUse() {
        return this.rex.isAlive() && this.rex.isInWater() && this.rex.getTarget() == null && !this.rex.isRetreating()
                && this.ticks < MAX_TICKS;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.heading = this.rex.getYRot();
        this.pickShore();
        ModLog.info("{} swimming for the bank {}", ModLog.who(this.rex),
                this.shore == null ? "(none in reach - keeps swimming ahead)" : ModLog.pos(this.shore));
    }

    private void pickShore() {
        this.shore = this.rex.findShore(SEARCH_RADIUS);
        this.repath = 60;
        this.pathed = false;
        if (this.shore != null) {
            Path path = this.rex.getNavigation().createPath(this.shore.x, this.shore.y, this.shore.z, 0);
            this.pathed = path != null && this.rex.getNavigation().moveTo(path, IndominusRex.SPEED_WALK * 1.15D);
        }
    }

    @Override
    public void tick() {
        this.ticks++;
        Vec3 goal = this.shore;
        if (goal == null) {                       // open water: hold a straight course until land comes into range
            float rad = this.heading * Mth.DEG_TO_RAD;
            goal = this.rex.position().add(-Mth.sin(rad) * 16.0D, 0.0D, Mth.cos(rad) * 16.0D);
        }
        // navigation can give up in water (or have no path at all): steer straight for the bank instead
        if (!this.pathed || this.rex.getNavigation().isDone()) {
            this.rex.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, IndominusRex.SPEED_WALK * 1.15D);
        }
        this.rex.getLookControl().setLookAt(goal.x, this.rex.getEyeY(), goal.z, 10.0F, 30.0F);
        // bumping the bank: lunge up onto it
        if (this.rex.horizontalCollision && this.rex.isInWater()) {
            this.rex.getJumpControl().jump();
        }
        if (--this.repath <= 0) this.pickShore();
    }

    @Override
    public void stop() {
        if (this.ticks >= MAX_TICKS) this.cooldown = 200;   // couldn't make it: try again later from wherever it is
        this.rex.getNavigation().stop();
        this.shore = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
