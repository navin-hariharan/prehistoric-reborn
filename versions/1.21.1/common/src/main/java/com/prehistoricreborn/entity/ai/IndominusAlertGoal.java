package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.util.ModLog;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * ALERT state - what it does with EVERY sound it hears (and every half-glimpsed movement):
 * <ol>
 *   <li><b>freeze</b> and snap its head toward the noise; if it came from behind, the body swings round</li>
 *   <li><b>walk over</b> to the spot (briskly when it is searching for lost prey). If there is no path it heads
 *       straight for it as far as it can get</li>
 *   <li><b>sniff</b> the ground there, then <b>look around</b> - its head really sweeps left and right, so its view
 *       cone scans the area and can catch someone hiding nearby</li>
 *   <li>a <b>new sound</b> at any point sends it to the new spot instead - except while it is rushing to a
 *       <b>blast</b>: then it charges there (snarling, at full speed, smashing through weak blocks) and small sounds
 *       on the way are ignored</li>
 *   <li>SEARCH mode (after losing a chase): then checks a few more spots around where the quarry vanished</li>
 * </ol>
 * It relaxes (calm settle) when the alert timer in IndominusRex runs out.
 */
public class IndominusAlertGoal extends Goal {
    private static final int SNIFF_TICKS = 46;
    private static final int LOOK_TICKS = 80;

    private final IndominusRex rex;
    private int ticks;
    private boolean walking;
    private boolean direct;
    private int walkTicks;
    private int stuckTicks;
    private int maxWalk;
    private double legStartDist;
    private int inspectTicks;
    @Nullable
    private Vec3 heading;
    @Nullable
    private Vec3 inspected;

    public IndominusAlertGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.rex.getBehaviourState() == IndominusState.ALERT && this.rex.getTarget() == null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.walking = false;
        this.inspectTicks = 0;
        this.heading = null;
        this.inspected = null;
        this.rex.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        Vec3 p = this.rex.getSoundPos();
        if (p == null) return;
        float size = this.rex.sizeScale();
        boolean searching = this.rex.isSearching();
        double dist = Math.sqrt(this.rex.distanceToSqr(p));

        // ---- at the spot: sniff, then look around (head sweeps), listening. A new sound elsewhere cuts it short.
        if (this.inspectTicks > 0) {
            this.inspectTicks--;
            this.rex.getNavigation().stop();
            this.rex.extendAlert(40);
            if (this.inspected != null && this.inspected.distanceToSqr(p) > 4.0D) {
                this.inspectTicks = 0;                       // new sound: go there
                this.ticks = 6;
                return;
            }
            int elapsed = SNIFF_TICKS + LOOK_TICKS - this.inspectTicks;
            if (elapsed == SNIFF_TICKS) this.rex.playAction(IndominusAction.LOOK_AROUND);
            if (elapsed < SNIFF_TICKS) {
                this.rex.getLookControl().setLookAt(p.x, p.y, p.z, 30.0F, 60.0F);     // nose to the ground
            } else {
                // sweep the head left and right: the view cone really scans the surroundings
                float sweep = Mth.sin((elapsed - SNIFF_TICKS) * 0.09F) * 75.0F;
                float yaw = (this.rex.yBodyRot + sweep) * Mth.DEG_TO_RAD;
                this.rex.getLookControl().setLookAt(this.rex.getX() - Mth.sin(yaw) * 12.0D, this.rex.getEyeY(),
                        this.rex.getZ() + Mth.cos(yaw) * 12.0D, 20.0F, 20.0F);
            }
            if (this.inspectTicks == 0) this.afterInspect(searching);
            return;
        }

        // ---- a new sound while walking: re-route
        if (this.walking && this.heading != null && this.heading.distanceToSqr(p) > 4.0D) {
            this.walking = false;
            this.ticks = Math.max(this.ticks, 100);         // already on its feet: no long freeze
        }

        this.rex.getLookControl().setLookAt(p.x, p.y + 1.0D, p.z, 40.0F, 40.0F);

        if (!this.walking) {
            // freeze & listen, turning the body round if the sound came from behind
            this.rex.getNavigation().stop();
            if (!this.rex.isFacing(p.x, p.z, 60.0F)) this.rex.turnBodyToward(p.x, p.z, 6.0F);
            int listen = this.rex.isRushingToBlast() ? 3 : searching ? 6 : 12 + (int) (12.0F * (1.0F - this.rex.getCuriosity()));
            // shouldInvestigate: set by every new sound / glimpse, cleared once it has checked the spot
            if (this.rex.shouldInvestigate() && this.ticks > listen && !this.rex.isActionLocked()) {
                if (dist <= 5.0D * size) {
                    this.beginInspect();
                } else {
                    this.startWalk(p, searching);
                }
            }
        } else {
            this.walkTicks++;
            this.rex.extendAlert(60);
            if (this.direct) {
                // no path: push straight toward it until blocked
                this.rex.getMoveControl().setWantedPosition(p.x, p.y, p.z, this.speed(searching));
                this.stuckTicks = this.rex.getDeltaMovement().horizontalDistanceSqr() < 0.0004D ? this.stuckTicks + 1 : 0;
            }
            boolean arrived = dist < 5.0D * size;
            boolean done = this.direct ? this.stuckTicks > 30 : this.rex.getNavigation().isDone();
            if (done && !arrived && !this.direct && this.walkTicks < this.maxWalk && this.legStartDist - dist > 4.0D) {
                // long trip (e.g. an explosion 200 blocks away): paths only reach ~48 blocks, so walk it in legs
                this.legStartDist = dist;
                this.rex.getNavigation().moveTo(p.x, p.y, p.z, this.speed(searching));
                return;
            }
            // charging at a blast: slow to a trot for the last stretch so it doesn't overshoot the spot
            if (this.rex.isCharging() && dist < 12.0D * size) this.rex.setCharging(false);
            if (arrived || done || this.walkTicks > this.maxWalk) {
                this.walking = false;
                this.beginInspect();                         // sniff wherever it got to
            }
        }
    }

    /** Charge at a blast, trot while searching for lost prey, otherwise walk. */
    private double speed(boolean searching) {
        if (this.rex.isRushingToBlast()) return this.rex.isCharging() ? IndominusRex.SPEED_CHARGE : IndominusRex.SPEED_TROT;
        return searching ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_WALK;
    }

    private void startWalk(Vec3 p, boolean searching) {
        boolean blast = this.rex.isRushingToBlast();
        ModLog.debug("{} {} {} ({})", ModLog.who(this.rex), blast ? "CHARGES toward the blast at" : "walks over to investigate", ModLog.pos(p),
                blast ? "huge noise" : searching ? "searching" : "curious");
        if (blast && Math.sqrt(this.rex.distanceToSqr(p)) > 12.0D * this.rex.sizeScale()) {
            this.rex.setCharging(true);
            this.rex.playAction(IndominusAction.SNARL);
        }
        double speed = this.speed(searching);
        this.direct = !this.rex.getNavigation().moveTo(p.x, p.y, p.z, speed);
        if (this.direct) this.rex.getMoveControl().setWantedPosition(p.x, p.y, p.z, speed);
        this.walking = true;
        this.walkTicks = 0;
        this.stuckTicks = 0;
        this.legStartDist = Math.sqrt(this.rex.distanceToSqr(p));
        this.maxWalk = 300 + (int) (this.legStartDist * 12.0D);   // ~0.08 blocks/tick worst case
        this.heading = p;
        this.rex.extendAlert(searching ? 300 : 240);
    }

    private void beginInspect() {
        this.rex.setCharging(false);
        ModLog.debug("{} sniffs and looks around at {}", ModLog.who(this.rex), ModLog.pos(this.rex.getSoundPos()));
        this.rex.getNavigation().stop();
        this.rex.playAction(IndominusAction.SNIFF);
        this.inspectTicks = SNIFF_TICKS + LOOK_TICKS;
        this.inspected = this.rex.getSoundPos();
        this.rex.extendAlert(SNIFF_TICKS + LOOK_TICKS + 20);
    }

    private void afterInspect(boolean searching) {
        if (searching && this.rex.nextSearchPoint()) {
            // search the area around where the quarry vanished
            this.walking = false;
            this.ticks = 100;
            return;
        }
        this.rex.finishInvestigation();
    }

    @Override
    public void stop() {
        if (this.rex.getTarget() == null) this.rex.setCharging(false);    // (a hunt that took over sets its own pace)
        this.rex.getNavigation().stop();
        this.walking = false;
        this.inspectTicks = 0;
        this.heading = null;
        this.inspected = null;
    }
}
