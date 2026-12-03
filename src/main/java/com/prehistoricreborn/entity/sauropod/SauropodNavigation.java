package com.prehistoricreborn.entity.sauropod;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.locomotion.DinoNavigation;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Ground navigation for a body far bigger than vanilla's pathfinder was made for (a 4-block-wide, 6-block-tall hitbox):
 * <ul>
 *   <li>a bigger node budget (a giant's detours round tree trunks and houses are long);</li>
 *   <li>no doors (it can't fit through one; it never tries);</li>
 *   <li><b>direct steering</b>: when no full path exists (a canopy too low for the hitbox, a gap too narrow, rough
 *       ground the node evaluator gives up on), it walks the partial path, then steers straight for the goal - the leaves
 *       and weak blocks in its way are pushed through (SauropodDinosaur clears the canopy ahead; mobGriefing permitting).
 *       If it makes no headway for a few seconds it gives up (the goal that asked picks another spot).</li>
 * </ul>
 * Used by every {@link SauropodDinosaur} (createNavigation); other huge animals can use it too. Built on
 * {@link DinoNavigation} (the dinosaurs' planner: paths for the real body, string-pulling, stuck recovery).
 */
public class SauropodNavigation extends DinoNavigation {
    /** How far a goal can be for direct steering (blocks). */
    private static final double DIRECT_RANGE = 40.0D;
    @Nullable
    private Vec3 direct;
    private double directSpeed;
    private int directTicks;
    private int noProgress;
    private Vec3 lastPos = Vec3.ZERO;

    public SauropodNavigation(IndominusRex mob, Level level) {
        super(mob, level);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        this.nodeEvaluator = new WalkNodeEvaluator();
        this.nodeEvaluator.setCanPassDoors(false);
        this.nodeEvaluator.setCanOpenDoors(false);
        this.nodeEvaluator.setCanFloat(true);
        return new PathFinder(this.nodeEvaluator, maxVisitedNodes * 2);
    }

    @Override
    public boolean moveTo(double x, double y, double z, double speed) {
        Path path = this.createPath(x, y, z, 1);
        boolean ok = path != null && this.moveTo(path, speed);
        this.planDirect(path, new Vec3(x, y, z), speed);
        return ok || this.direct != null;
    }

    @Override
    public boolean moveTo(Entity entity, double speed) {
        Path path = this.createPath(entity, 1);
        boolean ok = path != null && this.moveTo(path, speed);
        this.planDirect(path, entity.position(), speed);
        return ok || this.direct != null;
    }

    /** No complete path: remember the goal, to steer straight for it once the partial path (if any) runs out. */
    private void planDirect(@Nullable Path path, Vec3 goal, double speed) {
        this.direct = null;
        if (path != null && path.canReach()) return;
        if (this.mob.position().distanceToSqr(goal) > DIRECT_RANGE * DIRECT_RANGE) return;
        if (this.mob.position().distanceToSqr(goal) < 4.0D) return;
        this.direct = goal;
        this.directSpeed = speed;
        this.directTicks = 160;
        this.noProgress = 0;
        this.lastPos = this.mob.position();
        ModLog.debugThrottled(this.mob, "direct-nav", 100, "{} no full path to {} - steers straight for it", ModLog.who(this.mob), ModLog.pos(goal));
    }

    /** Steering straight for a goal the pathfinder couldn't reach. */
    public boolean isSteeringDirect() {
        return this.direct != null;
    }

    @Override
    public void tick() {
        if (this.direct != null && this.isDone()) {
            this.tickDirect();
            return;
        }
        super.tick();
    }

    private void tickDirect() {
        Vec3 goal = this.direct;
        if (goal == null) return;
        double reach = Math.max(1.5D, this.mob.getBbWidth() * 0.6D);
        double dx = goal.x - this.mob.getX();
        double dz = goal.z - this.mob.getZ();
        if (dx * dx + dz * dz < reach * reach || --this.directTicks <= 0) {
            this.direct = null;
            return;
        }
        if (this.directTicks % 20 == 0) {
            if (this.mob.position().distanceToSqr(this.lastPos) < 0.25D) {
                if (++this.noProgress >= 3) {                 // wedged against trunks or a wall: give up
                    ModLog.debugThrottled(this.mob, "direct-nav-stuck", 100, "{} can't get through - gives up", ModLog.who(this.mob));
                    this.direct = null;
                    return;
                }
            } else {
                this.noProgress = 0;
            }
            this.lastPos = this.mob.position();
        }
        this.mob.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, this.directSpeed);
    }

    @Override
    public void stop() {
        super.stop();
        this.direct = null;
    }
}
