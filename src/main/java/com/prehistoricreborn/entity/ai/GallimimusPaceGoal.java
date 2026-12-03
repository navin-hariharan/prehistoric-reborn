package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.Gallimimus;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Running alongside (Jurassic World's Gyrosphere valley, where the Gallimimus herds race the gyrospheres): a player
 * going fast past the flock - riding a horse, a minecart, a boat or anything else, or sprinting - sets it racing
 * alongside, a few blocks off to the side and level with them, for up to ten seconds. It is a game, not a chase:
 * it never comes at the player (a player it has reason to fear sends it running instead).
 */
public class GallimimusPaceGoal extends Goal {
    private static final double RANGE = 24.0D;
    private final Gallimimus galli;
    @Nullable
    private Player rider;
    private int ticks;
    private int slowTicks;
    private int cooldown = 100;
    private double side;

    public GallimimusPaceGoal(Gallimimus galli) {
        this.galli = galli;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    /** The thing actually moving: the player's mount / vehicle, or the player. */
    private static Entity mover(Player p) {
        return p.getRootVehicle();
    }

    private static Vec3 velocity(Player p) {
        Entity m = mover(p);
        Vec3 v = new Vec3(m.getX() - m.xo, 0.0D, m.getZ() - m.zo);
        if (v.lengthSqr() < 1.0E-4D) v = new Vec3(m.getDeltaMovement().x, 0.0D, m.getDeltaMovement().z);
        if (v.lengthSqr() < 1.0E-4D && p.isSprinting()) v = Vec3.directionFromRotation(0.0F, p.getYRot()).scale(0.28D);
        return v;
    }

    private static boolean fast(Player p) {
        return p.isSprinting() || p.getVehicle() != null && velocity(p).horizontalDistance() > 0.15D;
    }

    @Override
    public boolean canUse() {
        if (--this.cooldown > 0 || !IndominusConfig.galliPaceRiders()) return false;
        this.cooldown = 10;
        if (this.galli.isBaby() || this.galli.isStampeding() || this.galli.getTarget() != null || this.galli.isActionLocked()
                || this.galli.isExhausted()) return false;
        IndominusState s = this.galli.getBehaviourState();
        if (s != IndominusState.IDLE && s != IndominusState.ALERT && s != IndominusState.FEED) return false;
        Player best = null;
        double bestD = RANGE * RANGE;
        for (Player p : this.galli.level().players()) {
            if (p.isSpectator() || !p.isAlive() || this.galli.isEnemy(p) || !fast(p)) continue;
            double d = this.galli.distanceToSqr(p);
            if (d < bestD && this.galli.hasLineOfSight(p)) {
                bestD = d;
                best = p;
            }
        }
        this.rider = best;
        return best != null;
    }

    @Override
    public void start() {
        this.ticks = 160 + this.galli.getRandom().nextInt(80);
        this.slowTicks = 0;
        this.galli.setBehaviourState(IndominusState.IDLE);
        this.galli.setRunning(true);
        Player p = this.rider;
        if (p != null) {
            Vec3 v = velocity(p);
            Vec3 to = this.galli.position().subtract(p.position());
            double cross = v.x * to.z - v.z * to.x;
            this.side = (cross >= 0.0D ? 1.0D : -1.0D) * (5.0D + Math.abs(this.galli.flockOffset()));
            ModLog.info("{} races alongside {}", com.prehistoricreborn.util.ModLog.who(this.galli), p.getName().getString());
        }
    }

    @Override
    public boolean canContinueToUse() {
        Player p = this.rider;
        return p != null && p.isAlive() && this.ticks > 0 && this.slowTicks < 40 && !this.galli.isStampeding()
                && this.galli.getTarget() == null && !this.galli.isEnemy(p) && !this.galli.isExhausted()
                && this.galli.distanceToSqr(p) < 40.0D * 40.0D;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        Player p = this.rider;
        if (p == null) return;
        this.ticks--;
        Vec3 v = velocity(p);
        if (!fast(p)) this.slowTicks++;
        else this.slowTicks = 0;
        Vec3 dir = v.lengthSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, p.getYRot()) : v.normalize();
        Vec3 perp = new Vec3(-dir.z, 0.0D, dir.x);
        Vec3 to = mover(p).position().add(dir.scale(6.0D)).add(perp.scale(this.side));
        double behind = dir.dot(p.position().subtract(this.galli.position()));
        double speed = behind > 4.0D ? IndominusRex.SPEED_CHARGE : behind > -2.0D ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_TROT;
        if (this.ticks % 5 == 0 || this.galli.getNavigation().isDone()) {
            this.galli.getNavigation().moveTo(to.x, to.y, to.z, speed);
        }
        this.galli.getLookControl().setLookAt(p, 20.0F, 20.0F);
        this.galli.useStamina(0.15F);
    }

    @Override
    public void stop() {
        this.rider = null;
        this.galli.setRunning(false);
        this.galli.getNavigation().stop();
        this.cooldown = 400 + this.galli.getRandom().nextInt(200);
    }
}
