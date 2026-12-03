package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.Gallimimus;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * The Gallimimus stampede (Jurassic Park: "They're flocking this way!"): instead of each animal running its own way,
 * the flock runs the way its leader runs - and when the leader wheels (every second or two, left then right: see
 * Gallimimus#steerFlock), every one of them swerves with it, like a flock of birds evading a predator. Each keeps its
 * own place in the spread of the flock ({@link Gallimimus#flockOffset}), flat out (the fastest runner in the mod;
 * a chick or a tired adult a little slower). On the way it bowls over what stands in front of it and leaps what it
 * can clear (Gallimimus#tickRun).
 */
public class GallimimusStampedeGoal extends Goal {
    private final Gallimimus galli;
    private int repath;

    public GallimimusStampedeGoal(Gallimimus galli) {
        this.galli = galli;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.galli.isStampeding() && this.galli.getBehaviourState() != IndominusState.SLEEP && !this.galli.isLethargic();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.repath = 0;
        IndominusState s = this.galli.getBehaviourState();
        if (s != IndominusState.IDLE && s != IndominusState.SLEEP && s != IndominusState.SUBMIT) {
            this.galli.setBehaviourState(IndominusState.IDLE);
        }
        this.galli.setRunning(true);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        Vec3 dir = this.galli.flockHeading();
        if (dir == null) return;
        if (--this.repath > 0 && !this.galli.getNavigation().isDone()) return;
        this.repath = 6;
        Vec3 side = new Vec3(-dir.z, 0.0D, dir.x).scale(this.galli.flockOffset());
        Vec3 to = this.galli.position().add(dir.scale(14.0D)).add(side);
        int x = net.minecraft.util.Mth.floor(to.x);
        int z = net.minecraft.util.Mth.floor(to.z);
        double y = this.galli.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        double speed = this.galli.isBaby() || this.galli.isExhausted() ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_CHARGE;
        if (!this.galli.getNavigation().moveTo(x + 0.5D, y, z + 0.5D, speed)) {
            Vec3 threat = this.galli.threatPos();
            Vec3 alt = threat == null ? null : this.galli.fleePoint(threat, 16);
            if (alt != null) this.galli.getNavigation().moveTo(alt.x, alt.y, alt.z, speed);
        }
        this.galli.getLookControl().setLookAt(to.x, this.galli.getEyeY(), to.z);
    }

    @Override
    public void stop() {
        this.galli.setRunning(false);
        this.galli.getNavigation().stop();
    }
}
