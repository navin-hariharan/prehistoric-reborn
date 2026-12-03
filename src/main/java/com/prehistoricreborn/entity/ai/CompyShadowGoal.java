package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.Compsognathus;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * A bold wild pack trails a player (The Lost World): the scout - the one nearest - comes up to a few blocks, cocks its
 * head and chirps; the others keep 5-8 blocks back. A pack begging for food crowds right round the player's feet.
 * The attack itself is the hunt goal's: this only decides where it stands while it makes up its mind.
 */
public class CompyShadowGoal extends Goal {
    private final Compsognathus compy;
    private Player player;
    private int repath;
    private int chirp;

    public CompyShadowGoal(Compsognathus compy) {
        this.compy = compy;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    private boolean ok() {
        IndominusState s = this.compy.getBehaviourState();
        return !this.compy.isTame() && !this.compy.isBaby() && this.compy.getTarget() == null && this.compy.getFleeFrom() == null
                && !this.compy.isRetreating() && (s == IndominusState.IDLE || s == IndominusState.ALERT);
    }

    @Override
    public boolean canUse() {
        Player p = this.compy.getShadowing();
        if (p == null || !this.ok() || this.compy.distanceToSqr(p) > 24.0D * 24.0D) return false;
        this.player = p;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.player != null && this.player == this.compy.getShadowing() && this.ok()
                && this.compy.distanceToSqr(this.player) < 24.0D * 24.0D;
    }

    @Override
    public void start() {
        this.repath = 0;
        this.chirp = 40 + this.compy.getRandom().nextInt(60);
        if (this.compy.getBehaviourState() == IndominusState.ALERT) this.compy.setBehaviourState(IndominusState.IDLE);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.compy.getLookControl().setLookAt(this.player, 30.0F, 40.0F);
        boolean scout = this.compy.isScout();
        double min = this.compy.isBegging() ? 1.2D : scout ? 2.5D : 4.5D;
        double max = this.compy.isBegging() ? 2.6D : scout ? 4.5D : 8.0D;
        double d = this.compy.distanceTo(this.player);
        if (--this.chirp <= 0) {
            this.chirp = 50 + this.compy.getRandom().nextInt(90);
            if (!this.compy.isActionLocked()) {
                this.compy.playAction(this.compy.isBegging() || this.compy.getRandom().nextBoolean() ? IndominusAction.CHIRP : IndominusAction.SNIFF);
            }
        }
        if (--this.repath > 0) return;
        this.repath = 8;
        if (d > max) {
            this.compy.getNavigation().moveTo(this.player, d > max + 5.0D ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_WALK);
        } else if (d < min) {
            Vec3 away = this.compy.position().subtract(this.player.position());
            away = away.horizontalDistanceSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(away.x, 0.0D, away.z).normalize();
            Vec3 to = this.player.position().add(away.scale((min + max) * 0.5D));
            this.compy.getNavigation().moveTo(to.x, to.y, to.z, IndominusRex.SPEED_WALK);
        } else {
            this.compy.getNavigation().stop();
            if (scout && !this.compy.isPeering() && this.compy.getRandom().nextInt(6) == 0) this.compy.peerAt(this.player, 30 + this.compy.getRandom().nextInt(30));
        }
    }

    @Override
    public void stop() {
        this.player = null;
        this.compy.getNavigation().stop();
    }
}
