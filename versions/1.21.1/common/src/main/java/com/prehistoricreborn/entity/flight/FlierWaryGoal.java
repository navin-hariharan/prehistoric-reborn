package com.prehistoricreborn.entity.flight;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * A wild flier on the ground that a player walks up to takes to the air (AirborneHabits#approacher):
 * <ul>
 *   <li><b>A bold hunter</b> (it would go for that player anyway - {@link IndominusRex#isHuntable}) climbs away in a
 *       wide, banking curve, turns, and comes back down at them out of the sky: a stoop, the strike (beak or feet) as
 *       it sweeps past, a pull-up, round again - two or three passes (a big one may snatch them instead:
 *       FlightSnatch). Then the hunt carries on its own way.</li>
 *   <li><b>Anything else</b> bursts up and flies off, climbing, curving away to a safe distance, and circles there high
 *       up before it goes back to its own flying.</li>
 * </ul>
 */
public class FlierWaryGoal<T extends IndominusRex & SnatchingFlier> extends Goal {
    private enum Phase { CLIMB, STOOP, PULL_UP, FLEE }

    private final T mob;
    private final double range;
    @Nullable
    private Player player;
    private Phase phase = Phase.FLEE;
    private int ticks, phaseTicks, passes;
    private float circle;
    private boolean struck;
    @Nullable
    private Vec3 point;
    private int cooldown;

    /** @param range how close a player may come before it goes (blocks) */
    public FlierWaryGoal(T mob, double range) {
        this.mob = mob;
        this.range = range;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        T m = this.mob;
        if (m.isFlying() || m.isBaby() || m.isSleeping() || m.isActionLocked() || m.isPassenger() || m.isVehicle()
                || m.getFlightStamina() < 0.25F || m.getCarried() != null || m.isInWater()) return false;
        Player p = AirborneHabits.approacher(m, this.range + m.getBbWidth());
        if (p == null) return false;
        this.player = p;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        Player p = this.player;
        if (p == null || !this.mob.isAlive() || !this.mob.isFlying() && this.ticks > 30 || this.ticks > 900) return false;
        if (this.mob.getCarried() != null) return false;                     // (it snatched them: FlightSnatch's now)
        return this.phase == Phase.FLEE || p.isAlive() && p.level() == this.mob.level() && !p.isCreative() && !p.isSpectator();
    }

    @Override
    public void start() {
        T m = this.mob;
        Player p = this.player;
        this.ticks = 0;
        this.passes = 0;
        this.point = null;
        boolean bold = p != null && m.isHuntable(p);
        this.setPhase(bold ? Phase.CLIMB : Phase.FLEE);
        this.circle = (float) Mth.atan2(m.getZ() - p.getZ(), m.getX() - p.getX());
        ModLog.info("{} takes off as {} comes up to it - {}", ModLog.who(m), ModLog.who(p), bold ? "to come at them from the sky" : "and flies off");
        if (bold) m.setTarget(p);
        m.getNavigation().stop();
        m.takeOff();
        if (!m.isActionLocked()) m.playAction(bold ? IndominusAction.ROAR : IndominusAction.CHIRP);
    }

    @Override
    public void stop() {
        this.mob.setDiving(false);
        this.player = null;
        this.cooldown = 200 + this.mob.getRandom().nextInt(200);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private void setPhase(Phase p) {
        this.phase = p;
        this.phaseTicks = 0;
        this.struck = false;
        if (p != Phase.STOOP) this.mob.setDiving(false);
    }

    @Override
    public void tick() {
        T m = this.mob;
        Player p = this.player;
        if (p == null) return;
        this.ticks++;
        this.phaseTicks++;
        switch (this.phase) {
            case FLEE -> {
                if (this.point == null) {
                    Vec3 away = m.position().subtract(p.position()).multiply(1.0D, 0.0D, 1.0D);
                    away = away.lengthSqr() > 1.0E-4D ? away.normalize() : m.getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize();
                    away = away.yRot((m.getRandom().nextFloat() - 0.5F) * 1.2F);
                    Vec3 at = m.position().add(away.scale(36.0D + m.getRandom().nextDouble() * 20.0D));
                    this.point = new Vec3(at.x, m.groundBelow(at.x, at.z) + 16.0D + m.getRandom().nextDouble() * 10.0D, at.z);
                }
                if (m.position().distanceTo(this.point) > 12.0D && this.phaseTicks < 400) {
                    m.setFlyTarget(this.point, 1.0D);
                } else {
                    // safe: circle high up for a while (then its own flying takes over)
                    this.circle += 0.04F;
                    m.setFlyTarget(this.point.add(Mth.cos(this.circle) * 12.0D, 0.0D, Mth.sin(this.circle) * 12.0D), 0.7D);
                    if (this.phaseTicks > 520) this.player = null;
                }
            }
            case CLIMB -> {                                                  // up and round in a wide banking curve
                this.circle += 0.05F;
                double r = 18.0D;
                double alt = Math.max(p.getY() + 14.0D, m.groundBelow(p.getX(), p.getZ()) + 12.0D);
                m.setFlyTarget(new Vec3(p.getX() + Mth.cos(this.circle) * r, alt, p.getZ() + Mth.sin(this.circle) * r), 0.9D);
                m.getLookControl().setLookAt(p, 30.0F, 30.0F);
                if (this.phaseTicks > 50 && m.getY() > p.getY() + 9.0D || this.phaseTicks > 160) {
                    this.setPhase(Phase.STOOP);
                    m.playSnatchCry();
                }
            }
            case STOOP -> {                                                  // the dive: wings swept back, straight at them
                m.setDiving(true);
                Vec3 at = p.position().add(p.getDeltaMovement().scale(6.0D)).add(0.0D, p.getBbHeight() * 0.5D, 0.0D);
                m.setFlyTarget(at, 1.6D);
                m.getLookControl().setLookAt(p, 40.0F, 40.0F);
                double reach = 1.2D + m.getBbWidth() * 0.6D + p.getBbWidth() * 0.5D;
                if (!this.struck && m.distanceTo(p) < reach) {
                    this.struck = true;
                    m.snatchHurt(p, 0.9F);
                    Vec3 push = p.position().subtract(m.position()).multiply(1.0D, 0.0D, 1.0D);
                    if (push.lengthSqr() > 1.0E-4D) p.knockback(0.6D, -push.x, -push.z);
                    ModLog.info("{} strikes {} from the sky", ModLog.who(m), ModLog.who(p));
                }
                if (this.struck || this.phaseTicks > 80 || m.getY() < p.getY() + 0.5D) {
                    this.passes++;
                    this.setPhase(Phase.PULL_UP);
                }
            }
            case PULL_UP -> {                                                // sweep past and climb out of it
                Vec3 ahead = m.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D);
                ahead = ahead.lengthSqr() > 1.0E-4D ? ahead.normalize() : m.getLookAngle();
                m.setFlyTarget(m.position().add(ahead.scale(10.0D)).add(0.0D, 6.0D, 0.0D), 1.0D);
                if (this.phaseTicks > 30) {
                    if (this.passes >= 2 + m.getRandom().nextInt(2) || !m.isHuntable(p) || m.getFlightStamina() < 0.2F) {
                        this.player = null;                                  // enough: the hunt goes on its own way
                    } else {
                        this.circle = (float) Mth.atan2(m.getZ() - p.getZ(), m.getX() - p.getX());
                        this.setPhase(Phase.CLIMB);
                    }
                }
            }
        }
    }
}
