package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.Dimorphodon;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The Dimorphodon as a climber (its big hooked hand and foot claws): out of breath, at its resting hours, or now and
 * then just to watch the ground, it scrambles to a tree trunk or a cliff / wall face, climbs it and CLINGS there - on
 * the side of the trunk, the face of the rock - looking down. It roosts like that through its resting hours, asleep
 * and hanging on. It also takes over when the flight goal lands it on a trunk. From the perch the flight goal launches
 * it (onto its quarry, out to fish, to another perch); after a long while with nowhere to fly it simply lets go and
 * glides down.
 */
public class DimorphodonClimbGoal extends Goal {
    private static final int APPROACH = 0, CLIMB = 1, CLING = 2;

    private final Dimorphodon bird;
    private int phase;
    private int ticks;
    private int phaseTicks;
    private int waitTicks;
    private int cooldown = 200;
    private int stuck;
    private double lastY;
    @Nullable
    private Dimorphodon.ClingSpot spot;

    public DimorphodonClimbGoal(Dimorphodon bird) {
        this.bird = bird;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        Dimorphodon b = this.bird;
        if (b.isClinging()) {                                          // landed on a trunk by the flight goal, or loaded clinging
            this.phase = CLING;
            this.spot = null;
            return true;
        }
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (!IndominusConfig.dimorphClimbing() || b.isBaby() || b.getTarget() != null || b.isFlying() || !b.onGround() || b.isInWater()
                || b.isActionLocked() || b.isStunned() || b.isFleeing() || b.isRetreating() || b.isInLove()) {
            return false;
        }
        IndominusState s = b.getBehaviourState();
        if (s != IndominusState.IDLE && s != IndominusState.SLEEP) return false;
        boolean want = b.isRestTime() ? b.getRandom().nextInt(40) == 0 : b.getFlightStamina() < 0.4F ? b.getRandom().nextInt(60) == 0
                : b.getRandom().nextInt(900) == 0;
        if (!want) return false;
        this.spot = b.findClingSpot(b.blockPosition(), 10);
        if (this.spot == null) {
            this.cooldown = 200;
            return false;
        }
        this.phase = APPROACH;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        Dimorphodon b = this.bird;
        if (!b.isAlive() || b.isFlying()) return false;
        if (this.phase == CLING) return b.isClinging();
        return this.spot != null && b.getTarget() == null && !b.isFleeing() && this.ticks < 500;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.phaseTicks = 0;
        this.stuck = 0;
        this.lastY = this.bird.getY();
        this.waitTicks = 1200 + this.bird.getRandom().nextInt(2400);
        if (this.phase == APPROACH && this.spot != null) {
            ModLog.debug("{} scrambles off to climb at {}", ModLog.who(this.bird), this.spot.block().toShortString());
            if (this.bird.getBehaviourState() == IndominusState.SLEEP) this.bird.wakeUp();
            Vec3 foot = this.foot();
            this.bird.getNavigation().moveTo(foot.x, foot.y, foot.z, IndominusRex.SPEED_TROT);
        }
    }

    /** The ground at the foot of the face, right in front of it. */
    private Vec3 foot() {
        Vec3 s = this.spot.pos();
        return new Vec3(s.x, this.bird.groundBelow(s.x, s.z), s.z);
    }

    @Override
    public void tick() {
        Dimorphodon b = this.bird;
        this.ticks++;
        this.phaseTicks++;
        switch (this.phase) {
            case APPROACH -> {
                if (this.spot == null) return;
                Vec3 foot = this.foot();
                double h = Math.sqrt(Mth.square(foot.x - b.getX()) + Mth.square(foot.z - b.getZ()));
                if (h < 0.8D) {
                    this.enter(CLIMB);
                } else if (b.getNavigation().isDone()) {
                    b.getMoveControl().setWantedPosition(foot.x, foot.y, foot.z, IndominusRex.SPEED_WALK);
                }
            }
            case CLIMB -> {
                if (this.spot == null) return;
                // press into the face: the collision makes it climb (Dimorphodon#tickClimb, like a spider)
                b.getNavigation().stop();
                Vec3 s = this.spot.pos();
                Vec3 into = Vec3.atLowerCornerOf(this.spot.face().getNormal());
                b.getMoveControl().setWantedPosition(s.x + into.x, b.getY() + 1.0D, s.z + into.z, IndominusRex.SPEED_WALK);
                if (this.phaseTicks % 10 == 0) b.climbParticles();
                if (b.getY() >= s.y - 0.1D) {
                    b.startCling(s, this.spot.face());
                    this.enter(CLING);
                    return;
                }
                this.stuck = b.getY() - this.lastY < 0.01D ? this.stuck + 1 : 0;
                this.lastY = b.getY();
                if (this.stuck > 60) {
                    ModLog.debug("{} can't get up the face", ModLog.who(b));
                    this.spot = null;
                }
            }
            case CLING -> {
                b.getNavigation().stop();
                if (b.isRestTime() && b.getTarget() == null) {
                    // roosting: asleep, hanging on
                    if (b.getBehaviourState() != IndominusState.SLEEP) {
                        b.playAction(IndominusAction.YAWN);
                        b.setBehaviourState(IndominusState.SLEEP);
                    }
                    b.claimState();
                    return;
                }
                if (b.getBehaviourState() == IndominusState.SLEEP) b.wakeUp();
                // watching the ground: the head sweeps slowly from side to side, looking down
                float sweep = Mth.sin(this.phaseTicks * 0.03F) * 70.0F;
                float yaw = (b.yBodyRot + 180.0F + sweep) * Mth.DEG_TO_RAD;
                b.getLookControl().setLookAt(b.getX() - Mth.sin(yaw) * 8.0D, b.getY() - 4.0D, b.getZ() + Mth.cos(yaw) * 8.0D, 10.0F, 20.0F);
                // a long while up here and nowhere to fly to (or no flying): it lets go and glides down
                boolean noFlight = !IndominusConfig.dimorphFlight();
                if (b.getClingTicks() > this.waitTicks || noFlight && b.getTarget() != null) {
                    ModLog.debug("{} lets go of its perch", ModLog.who(b));
                    b.stopCling();
                }
            }
            default -> { }
        }
    }

    private void enter(int phase) {
        this.phase = phase;
        this.phaseTicks = 0;
        this.stuck = 0;
        this.lastY = this.bird.getY();
    }

    @Override
    public void stop() {
        if (this.bird.getBehaviourState() == IndominusState.SLEEP && !this.bird.isClinging()) this.bird.wakeUp();
        this.bird.getNavigation().stop();
        this.spot = null;
        this.cooldown = 300 + this.bird.getRandom().nextInt(600);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
