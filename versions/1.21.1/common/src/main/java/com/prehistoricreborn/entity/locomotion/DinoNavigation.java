package com.prehistoricreborn.entity.locomotion;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

/**
 * Ground navigation for every land dinosaur, on {@link GroundPlanner} instead of vanilla's WalkNodeEvaluator. Every
 * call goals already make keeps working ({@code getNavigation().moveTo(...)}, {@code stop()}, {@code isDone()},
 * {@code getPath()}...); what changes is how well it moves:
 * <ul>
 *   <li><b>paths for its real body</b>: a big animal threads trees where it fits, prefers open ground, never tries a gap
 *       it can't get through; agile ones leap holes, ravines and streams and hop onto ledges; big theropods stride
 *       1-block gaps; plants are crashed through (mobGriefing) instead of blocking it;</li>
 *   <li><b>straight lines</b> (string-pulling): it runs for the farthest point of its path it can reach in a straight
 *       line with its whole body, not from cell to cell in zig-zags;</li>
 *   <li><b>corners</b>: it tells the move control how sharp the next turn is and how far off, so a big animal slows down
 *       before it instead of overshooting and circling;</li>
 *   <li><b>moving targets</b>: a quarry that moved a little extends the path (a straight extension); a full re-plan only
 *       when that won't do - and full plans are budgeted per tick across all the dinosaurs ({@link PathBudget});</li>
 *   <li><b>leaps</b> are handed to {@link Locomotion} (crouch, launch, flight, landing) and the path resumes on landing;</li>
 *   <li><b>getting stuck</b> is noticed and dealt with by {@link Locomotion} (leap, sidestep, back up, re-plan with the
 *       obstacle marked, give up) - vanilla's "stop after 5 s without progress" is replaced.</li>
 * </ul>
 * The config's {@code movement.smartPathfinding = false} falls back to vanilla path-finding.
 */
public class DinoNavigation extends GroundPathNavigation {
    protected final IndominusRex rex;
    private final McTerrain terrain;
    @Nullable
    private BlockPos dinoTarget;
    private int dinoReach = 1;
    private boolean pendingRepath;
    private boolean dinoStuck;
    private int patches;
    /** Corner ahead (degrees) and how far (blocks) - for the move control; the distance to the path's end. */
    private float cornerDeg;
    private double cornerDist = Double.MAX_VALUE, endDist = Double.MAX_VALUE;
    private boolean lastLeg;
    private int lastPull;

    public DinoNavigation(IndominusRex rex, Level level) {
        super(rex, level);
        this.rex = rex;
        this.terrain = new McTerrain(level);
    }

    private static boolean smart() {
        return IndominusConfig.smartPathfinding();
    }

    public McTerrain terrain() {
        return this.terrain;
    }

    /** Plants may be broken through on this path (mobGriefing, config, a big crasher, not a hatchling). */
    public boolean crashAllowed() {
        return this.rex.locomotion().crashAllowed();
    }

    // =========================================================================================== planning

    @Nullable
    @Override
    protected Path createPath(Set<BlockPos> targets, int regionOffset, boolean offsetUpward, int accuracy, float followRange) {
        if (!smart()) return super.createPath(targets, regionOffset, offsetUpward, accuracy, followRange);
        if (targets.isEmpty() || this.mob.getY() < this.level.getMinBuildHeight() || !this.canUpdatePath()) return null;
        BlockPos target = null;
        double best = Double.MAX_VALUE;
        for (BlockPos p : targets) {
            double d = p.distToCenterSqr(this.mob.position());
            if (d < best) {
                best = d;
                target = p;
            }
        }
        if (target == null) return null;
        // same goal, path still good: keep it (vanilla does the same)
        if (this.path instanceof DinoPath && !this.path.isDone() && target.equals(this.dinoTarget) && !this.pendingRepath) return this.path;
        Path patched = this.tryExtend(target, accuracy);
        if (patched != null) {
            if (!this.level.isClientSide()) PathStats.extensions++;
            return patched;
        }
        if (!PathBudget.take(this.level)) {
            // out of this tick's budget: keep going on the old path (or straight at it) and plan next tick
            if (!this.level.isClientSide()) PathStats.budgetWaits++;
            this.pendingRepath = true;
            this.dinoTarget = target;
            this.dinoReach = accuracy;
            if (this.path != null && !this.path.isDone()) return this.path;
            return this.straightPath(target);
        }
        return this.plan(target, accuracy, followRange);
    }

    @Nullable
    private DinoPath plan(BlockPos target, int accuracy, float followRange) {
        this.level.getProfiler().push("dino_pathfind");
        this.terrain.refresh();
        Gait g = this.rex.locomotion().gait();
        GroundPlanner.Options o = new GroundPlanner.Options();
        o.crash = this.crashAllowed();
        o.purposeful = this.rex.locomotion().purposeful();
        o.range = Mth.ceil(followRange) + 8;
        o.reach = Math.max(1, accuracy);
        o.maxNodes = IndominusConfig.pathNodes();
        o.avoidBerries = g.width < 1.2D;
        long t0 = System.nanoTime();
        GroundPlanner.Result r = GroundPlanner.plan(this.terrain, g, o, this.mob.getX(), this.mob.getY(), this.mob.getZ(),
                target.getX(), target.getY(), target.getZ());
        if (!this.level.isClientSide()) PathStats.search(r == null ? 0 : r.expanded, r != null && r.reached, System.nanoTime() - t0);
        this.level.getProfiler().pop();
        this.pendingRepath = false;
        this.patches = 0;
        this.dinoTarget = target;
        this.dinoReach = accuracy;
        if (r == null || r.steps.isEmpty()) return null;
        this.dinoStuck = false;
        ModLog.debugThrottled(this.mob, "dino-plan", 40, "{} plans to {}: {} steps, {} nodes, reached={}", ModLog.who(this.mob),
                target.toShortString(), r.steps.size(), r.expanded, r.reached);
        return DinoPath.of(r.steps, target, r.reached, g.window);
    }

    /** The quarry moved a little: extend the current path straight to it instead of planning a new one. */
    @Nullable
    private Path tryExtend(BlockPos target, int accuracy) {
        if (!(this.path instanceof DinoPath dp) || dp.isDone() || this.dinoTarget == null || this.pendingRepath) return null;
        if (this.patches >= 6) return null;
        int dx = target.getX() - this.dinoTarget.getX(), dz = target.getZ() - this.dinoTarget.getZ();
        if (dx * dx + dz * dz > 9 || Math.abs(target.getY() - this.dinoTarget.getY()) > 1) return null;
        int last = dp.getNodeCount() - 1;
        if (dp.isSpecial(last)) return null;
        boolean replace = this.patches > 0 && last > dp.getNextNodeIndex();
        int from = replace ? last - 1 : last;
        Gait g = this.rex.locomotion().gait();
        double floor = GroundPlanner.standFloor(this.terrain, g, target.getX(), target.getZ(), dp.floor(from), g.stepUp, g.stepUp);
        if (Double.isNaN(floor)) return null;
        double tx = target.getX() + 0.5D, tz = target.getZ() + 0.5D;
        if (!GroundPlanner.lineClear(this.terrain, g, this.crashAllowed(), dp.cx(from), dp.cz(from), tx, tz, dp.floor(from))) return null;
        this.patches++;
        this.dinoTarget = target;
        this.dinoReach = accuracy;
        return dp.extend(target.getX(), Mth.floor(floor + 1.0E-3D), target.getZ(), floor, target, replace);
    }

    /** No budget and no path: a two-node path straight at the goal, if the way is clear. */
    @Nullable
    private Path straightPath(BlockPos target) {
        Gait g = this.rex.locomotion().gait();
        this.terrain.refresh();
        double floor = GroundPlanner.standFloor(this.terrain, g, target.getX(), target.getZ(), this.mob.getY(), g.stepUp, g.safeDrop);
        if (Double.isNaN(floor)) return null;
        if (!GroundPlanner.lineClear(this.terrain, g, this.crashAllowed(), this.mob.getX(), this.mob.getZ(), target.getX() + 0.5D,
                target.getZ() + 0.5D, this.mob.getY())) return null;
        DinoPath p = DinoPath.of(List.of(), target, true, g.window);
        p = p.extend(Mth.floor(this.mob.getX()), Mth.floor(this.mob.getY() + 1.0E-3D), Mth.floor(this.mob.getZ()), this.mob.getY(), target, false);
        p = p.extend(target.getX(), Mth.floor(floor + 1.0E-3D), target.getZ(), floor, target, false);
        return p;
    }

    /** Plan afresh at the next chance (after a leap that went wrong, a sidestep, an obstacle marked). */
    public void forceRepath() {
        if (this.dinoTarget != null) this.pendingRepath = true;
    }

    @Override
    public void recomputePath() {
        if (!smart()) {
            super.recomputePath();
            return;
        }
        this.forceRepath();
    }

    @Override
    public boolean shouldRecomputePath(BlockPos pos) {
        this.terrain.invalidateAround(pos);
        if (!smart()) return super.shouldRecomputePath(pos);
        if (this.path == null || this.path.isDone() || this.pendingRepath) return false;
        // its own crashing through leaves doesn't make it re-plan; a new obstacle near its path does
        BlockState st = this.level.getBlockState(pos);
        if (st.getCollisionShape(this.level, pos).isEmpty() || st.is(McTerrain.CRASHABLE)) return false;
        for (int i = this.path.getNextNodeIndex(); i < this.path.getNodeCount(); i++) {
            BlockPos n = this.path.getNodePos(i);
            if (Math.abs(n.getX() - pos.getX()) <= 4 && Math.abs(n.getZ() - pos.getZ()) <= 4 && Math.abs(n.getY() - pos.getY()) <= 6) return true;
        }
        return false;
    }

    @Nullable
    @Override
    public BlockPos getTargetPos() {
        return smart() ? this.dinoTarget : super.getTargetPos();
    }

    @Override
    public boolean isStuck() {
        return smart() ? this.dinoStuck : super.isStuck();
    }

    /** Stopped: forget the goal too, or a pending re-plan would set it walking again on the next tick. */
    @Override
    public void stop() {
        super.stop();
        this.pendingRepath = false;
        this.dinoTarget = null;
    }

    /** Stuck recovery gave up on this path. */
    public void giveUp() {
        this.dinoStuck = true;
        this.pendingRepath = false;
        this.stop();
    }

    @Override
    public boolean moveTo(@Nullable Path path, double speed) {
        boolean ok = super.moveTo(path, speed);
        if (ok) this.dinoStuck = false;
        return ok;
    }

    // =========================================================================================== following

    @Override
    public void tick() {
        if (!smart()) {
            super.tick();
            return;
        }
        this.tick++;
        Locomotion loco = this.rex.locomotion();
        if (this.pendingRepath && this.dinoTarget != null && this.canUpdatePath() && !loco.isLeaping() && PathBudget.take(this.level)) {
            DinoPath p = this.plan(this.dinoTarget, this.dinoReach, (float) this.mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE));
            if (p != null) {
                this.path = p;
                this.trimPath();
            }
        }
        if (this.isDone()) return;
        if (loco.isLeaping() || loco.isManeuvering()) return;            // the body is busy: hold the path
        if (this.canUpdatePath()) this.followThePath();
        if (!this.isDone() && !loco.isLeaping()) {
            Vec3 v = this.path.getNextEntityPos(this.mob);
            double y = this.path instanceof DinoPath dp ? dp.floor(this.path.getNextNodeIndex()) : this.getGroundY(v);
            this.mob.getMoveControl().setWantedPosition(v.x, y, v.z, this.speedModifier);
        }
    }

    @Override
    protected void followThePath() {
        if (!(this.path instanceof DinoPath dp)) {
            super.followThePath();
            return;
        }
        this.terrain.refresh();
        Locomotion loco = this.rex.locomotion();
        Gait g = loco.gait();
        Vec3 pos = this.mob.position();
        double reach = Math.max(0.45D, Math.min(1.2D, this.mob.getBbWidth() * 0.45D));
        this.maxDistanceToWaypoint = (float) reach;
        int count = dp.getNodeCount();
        int i = dp.getNextNodeIndex();
        // ---- nodes reached (a node reached by a leap is never "walked to": the leap takes it there)
        while (i < count && !dp.isJump(i) && this.near(dp, i, pos, reach)) i++;
        if (i >= count) {
            dp.setNextNodeIndex(count);
            return;
        }
        // ---- a leap / stride next: walk to the take-off, then jump
        if (dp.isJump(i)) {
            int from = Math.max(0, i - 1);
            double tdx = dp.cx(from) - pos.x, tdz = dp.cz(from) - pos.z;
            double takeoff = Math.max(0.5D, reach + 0.25D);
            if (i == 0 || tdx * tdx + tdz * tdz <= takeoff * takeoff && this.mob.onGround()) {
                Vec3 landing = new Vec3(dp.cx(i), dp.floor(i), dp.cz(i));
                if (loco.startPathLeap(landing, dp.how(i) == GroundPlanner.STRIDE)) {
                    dp.setNextNodeIndex(i);
                    return;
                }
                // the leap can't be made after all (something moved into the way): plan again, the cell marked
                loco.markObstacleAhead();
                this.forceRepath();
                dp.setNextNodeIndex(i);
                return;
            }
            dp.setNextNodeIndex(from);
            i = from;
        } else {
            dp.setNextNodeIndex(i);
        }
        // ---- string-pulling: run straight for the farthest node in sight (checked with the whole body)
        if (this.tick - this.lastPull >= 3 || this.tick < this.lastPull) {
            this.lastPull = this.tick;
            int limit = Math.min(count - 1, i + 7);
            for (int j = i + 1; j <= limit; j++) {
                if (dp.isSpecial(j) || Math.abs(dp.floor(j) - dp.floor(i)) > g.stepUp + 0.01D) {
                    limit = j - 1;
                    break;
                }
            }
            boolean crash = this.crashAllowed();
            for (int k = limit; k > i; k--) {
                if (GroundPlanner.lineClear(this.terrain, g, crash, pos.x, pos.z, dp.cx(k), dp.cz(k), this.mob.getY())) {
                    dp.setNextNodeIndex(k);
                    i = k;
                    break;
                }
            }
        }
        // ---- the corner after the next node, for the move control
        this.cornerDeg = 0.0F;
        this.cornerDist = Double.MAX_VALUE;
        double nx = dp.cx(i) - pos.x, nz = dp.cz(i) - pos.z;
        double toNext = Math.sqrt(nx * nx + nz * nz);
        this.lastLeg = i >= count - 1;
        if (i + 1 < count && toNext > 1.0E-3D) {
            double ax = dp.cx(i + 1) - dp.cx(i), az = dp.cz(i + 1) - dp.cz(i);
            double al = Math.sqrt(ax * ax + az * az);
            if (al > 1.0E-3D) {
                double cos = (nx * ax + nz * az) / (toNext * al);
                this.cornerDeg = (float) Math.toDegrees(Math.acos(Mth.clamp(cos, -1.0D, 1.0D)));
                this.cornerDist = toNext;
            }
        }
        double end = toNext;
        for (int j = i; j + 1 < count && end < 40.0D; j++) end += Math.hypot(dp.cx(j + 1) - dp.cx(j), dp.cz(j + 1) - dp.cz(j));
        this.endDist = end;
    }

    private boolean near(DinoPath dp, int i, Vec3 pos, double reach) {
        double dx = dp.cx(i) - pos.x, dz = dp.cz(i) - pos.z;
        if (dx * dx + dz * dz > reach * reach) return false;
        double dy = dp.floor(i) - pos.y;
        // in the water, a node at the surface right above it is reached too: a tall animal standing on the bottom of deep
        // water (its feet 2 - 3 blocks under the swimming line) circled its first node for good
        return Math.abs(dy) < 1.6D || dy > 0.0D && this.mob.isInWater() && dy < this.mob.getBbHeight() + 1.0D;
    }

    /** Called by Locomotion when a path leap is over. */
    void onLanded(boolean onTarget) {
        if (!(this.path instanceof DinoPath dp) || dp.isDone()) return;
        int i = dp.getNextNodeIndex();
        if (onTarget && i < dp.getNodeCount() && dp.isJump(i)) {
            dp.setNextNodeIndex(i + 1);
        } else if (!onTarget) {
            this.forceRepath();
        }
    }

    @Override
    protected void doStuckDetection(Vec3 pos) {
        if (!smart()) super.doStuckDetection(pos);
        // (else: Locomotion's stuck monitor - it does something about it rather than just stopping)
    }

    /** How sharp the turn after the next waypoint is (degrees) and how far off it is - for the move control. */
    public float cornerDeg() {
        return this.isDone() ? 0.0F : this.cornerDeg;
    }

    public double cornerDist() {
        return this.cornerDist;
    }

    /** Distance left along the path (blocks; capped ~40). */
    public double remaining() {
        return this.isDone() ? 0.0D : this.endDist;
    }

    /** The next waypoint is the last one. */
    public boolean onLastLeg() {
        return !this.isDone() && this.lastLeg;
    }
}
