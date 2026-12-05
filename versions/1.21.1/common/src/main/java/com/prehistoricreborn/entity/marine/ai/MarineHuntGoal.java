package com.prehistoricreborn.entity.marine.ai;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.marine.MarineAnimal;
import com.prehistoricreborn.entity.marine.MarineMoveControl;
import com.prehistoricreborn.entity.marine.MarinePhase;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Hunting in the water (started, as for every animal in the mod, by its eyes: IndominusSpotGoal). It swims at its
 * quarry in three dimensions, mouth first, and bites whatever comes within reach of its jaws (a 3-D bite from the
 * real mouth position). The species adds its own moves through {@link MarineAnimal#specialAttack} (the breach, the
 * seize, ramming a boat...).
 * <ul>
 *   <li><b>From below</b> ({@link MarineAnimal#ambushesFromBelow()}): quarry at the surface - a swimmer, a boat, a
 *       surfer - is approached deep, out of sight under it, and struck from beneath at a sudden burst of speed.</li>
 *   <li><b>Out of reach</b>: quarry on land is followed only to the water's edge, where it patrols, watching; after a
 *       while it gives up on it (and ignores it for a while). It never leaves the water.</li>
 *   <li><b>Lost</b>: out of sight for 8 seconds, it goes to search where it last saw it (the shared search).</li>
 *   <li><b>Holding prey</b>: it drags it down, away from the surface, until the prey is dead or breaks free.</li>
 * </ul>
 * It steers straight through open water and follows a path round reefs and islands.
 */
public class MarineHuntGoal extends Goal {
    protected static final int LOSE_TRACK_TICKS = 160;
    protected static final int GIVE_UP_TICKS = 260;

    protected final MarineAnimal animal;
    @Nullable
    protected LivingEntity quarry;
    protected Vec3 lastSeen = Vec3.ZERO;
    protected int unseenTicks;
    protected int unreachableTicks;
    protected int attackCooldown;
    protected int repath;
    protected int totalTicks;
    protected boolean fromBelow;

    public MarineHuntGoal(MarineAnimal animal) {
        this.animal = animal;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    protected boolean valid(@Nullable LivingEntity t) {
        if (t == null || !t.isAlive() || t.isRemoved()) return false;
        if (t instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        return this.animal.canAttack(t);
    }

    @Override
    public boolean canUse() {
        MarineAnimal a = this.animal;
        IndominusState s = a.getBehaviourState();
        return this.valid(a.getTarget()) && (a.isInWater() || a.isBreaching() || a.isLunging()) && !a.isRetreating() && !a.isBaby()
                && s != IndominusState.SLEEP && s != IndominusState.SUBMIT;
    }

    @Override
    public boolean canContinueToUse() {
        MarineAnimal a = this.animal;
        return a.getTarget() == this.quarry && this.valid(this.quarry) && (a.isInWater() || a.isBreaching() || a.isLunging()) && !a.isRetreating()
                && this.totalTicks < 3000;
    }

    @Override
    public void start() {
        LivingEntity t = this.animal.getTarget();
        this.quarry = t;
        this.lastSeen = t == null ? this.animal.position() : t.position();
        this.unseenTicks = 0;
        this.unreachableTicks = 0;
        this.attackCooldown = 10;
        this.repath = 0;
        this.totalTicks = 0;
        // (only on a quarry that hasn't seen it - IndominusRex#quarryAware: one that has is charged straight at)
        this.fromBelow = t != null && this.animal.ambushesFromBelow() && this.atSurface(t) && !this.animal.quarryAware(t)
                && Math.sqrt(this.horizontalDistSqr(t)) > 8.0D * this.animal.sizeFactor();
        if (this.fromBelow) ModLog.info("{} dives to come at {} from below", ModLog.who(this.animal), ModLog.who(t));
    }

    @Override
    public void stop() {
        this.animal.setTargetVisible(false);
        this.animal.getNavigation().stop();
        this.quarry = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    /** At (or above) the surface: swimming at the top, in a boat, standing on the bank, hanging over the water. */
    protected boolean atSurface(LivingEntity t) {
        return !t.isUnderWater();
    }

    protected double horizontalDistSqr(LivingEntity t) {
        double dx = t.getX() - this.animal.getX();
        double dz = t.getZ() - this.animal.getZ();
        return dx * dx + dz * dz;
    }

    /**
     * The bookkeeping every hunt tick shares: sight (it searches where it last saw the quarry when it loses it), reach
     * (it gives up on quarry that stays out of reach). Returns whether it sees the quarry, or null when the hunt is off.
     */
    @Nullable
    protected Boolean track(LivingEntity t) {
        MarineAnimal a = this.animal;
        this.totalTicks++;
        if (this.attackCooldown > 0) this.attackCooldown--;
        boolean sees = a.canSee(t, true) || a.feels(t) || a.distanceToSqr(t) < 16.0D;
        a.setTargetVisible(sees);
        if (sees) {
            this.lastSeen = t.position();
            this.unseenTicks = 0;
            a.getLookControl().setLookAt(t, 30.0F, 30.0F);
        } else if (++this.unseenTicks > LOSE_TRACK_TICKS) {
            ModLog.info("{} lost {} in the water - searches", ModLog.who(a), ModLog.who(t));
            a.beginSearch(this.lastSeen, t);
            a.setTarget(null);
            return null;
        }
        if (!a.canReach(t)) {
            if (++this.unreachableTicks > GIVE_UP_TICKS) {
                ModLog.info("{} gives up on {}: out of the water, out of reach", ModLog.who(a), ModLog.who(t));
                a.ignoreTarget(t, 600);
                a.setTarget(null);
                return null;
            }
        } else {
            this.unreachableTicks = 0;
        }
        return sees;
    }

    @Override
    public void tick() {
        MarineAnimal a = this.animal;
        LivingEntity t = this.quarry;
        if (t == null) return;
        Boolean tracked = this.track(t);
        if (tracked == null) return;
        boolean sees = tracked;
        if (a.isBreaching() || a.isLunging()) return;                     // in the air / on the bank: the leap carries it
        if (a.getHeldPrey() != null) {
            this.dragUnder();
            return;
        }
        this.pursue(t, sees);
    }

    /** The straight chase: the species' special moves, the bite, and swimming at it (from below if it ambushes). */
    protected void pursue(LivingEntity t, boolean sees) {
        MarineAnimal a = this.animal;
        double dist = a.mouthPoint().distanceTo(t.getBoundingBox().getCenter());
        // the species' own moves: the breach, the seize, ramming a boat...
        if (!a.isActionLocked() && !a.isAttacking() && sees && a.specialAttack(t, true, dist)) {
            this.attackCooldown = 15;
            return;
        }
        if (this.attackCooldown <= 0 && !a.isActionLocked() && !a.isAttacking() && sees && a.canBiteMarine(t)) {
            a.startAttack(IndominusAction.BITE, t);
            this.attackCooldown = 16 + a.getRandom().nextInt(10);
        }
        this.swimAt(t, sees);
    }

    /** Where to go and how fast: at the quarry's middle, mouth first; under it first if it comes from below. */
    protected void swimAt(LivingEntity t, boolean sees) {
        MarineAnimal a = this.animal;
        float s = Math.max(0.3F, a.sizeFactor());
        Vec3 at = sees ? t.position() : this.lastSeen;
        double mouthUp = a.mouthPoint().y - a.getY();
        double y = at.y + t.getBbHeight() * 0.5D - mouthUp;
        double speed = IndominusRex.SPEED_RUN;
        double h = Math.sqrt(this.horizontalDistSqr(t));
        if (this.fromBelow) {
            if (h > 7.0D * s && sees && !a.quarryAware(t)) {
                // cruising in deep, under the quarry's level, quietly
                double surface = a.surfaceY(a.getX(), a.getZ(), a.getY());
                y = Math.min(y, surface - a.getBbHeight() - 5.0D * s);
                speed = IndominusRex.SPEED_TROT;
                a.setMarinePhase(a.getY() > y + 1.5D ? MarinePhase.DIVE : MarinePhase.STALK);
            } else {
                this.fromBelow = false;                                   // right under it: the rush up
                ModLog.info("{} rushes up at {} from below", ModLog.who(a), ModLog.who(t));
                a.playAction(IndominusAction.SNARL);
            }
        } else if (h < 10.0D * s && this.atSurface(t)) {
            speed = IndominusRex.SPEED_CHARGE;                              // the final burst
            if (a.ambushesFromBelow()) a.setMarinePhase(MarinePhase.CHARGE);
        }
        y = Math.min(y, a.maxFeetY() + 0.3D);
        Vec3 aim = new Vec3(at.x, y, at.z);
        // close in, it brings its JAWS to the quarry rather than its middle (the head is far out in front of the body:
        // aiming the body at it would carry the jaws right past) - blended in with the distance, so the aim never jumps
        double md = a.mouthPoint().distanceTo(at.add(0.0D, t.getBbHeight() * 0.5D, 0.0D));
        double k = Mth.clamp((16.0D * s - md) / (8.0D * s), 0.0D, 1.0D);
        if (k > 0.0D) {
            Vec3 j = this.jawsAim(at.add(0.0D, t.getBbHeight() * 0.5D, 0.0D));
            aim = new Vec3(Mth.lerp(k, aim.x, j.x), y, Mth.lerp(k, aim.z, j.z));
        }
        // winding up a bite: ease off so the jaws are still on it at the hit frame
        if (a.isAttacking()) speed = Math.min(speed, IndominusRex.SPEED_TROT);
        if (!a.swimmableAt(aim.x, aim.z, y)) aim = this.edgeToward(at, y);   // quarry on land: as near as the water goes
        this.steer(aim, speed);
    }

    /**
     * Where to send the body (its feet position) so that its jaws arrive on {@code point}: on the line from the middle of
     * its body to the point, the length of its head and neck short of it. The body heads straight at the point and its
     * jaws - far out in front - end up on it once it faces it, from whatever side it starts (aiming the jaws' current
     * offset instead would need it to swim backwards when the point is beside or behind its head).
     */
    protected Vec3 jawsAim(Vec3 point) {
        MarineAnimal a = this.animal;
        double half = a.getBbHeight() * 0.5D;
        Vec3 mid = a.position().add(0.0D, half, 0.0D);
        Vec3 dv = point.subtract(mid);
        double d = dv.length();
        if (d < 1.0E-3D) return a.position();
        double reach = a.mouthPoint().distanceTo(mid);
        Vec3 at = point.subtract(dv.scale(Math.min(reach, d * 0.6D) / d));
        return at.subtract(0.0D, half, 0.0D);
    }

    /** The last swimmable point on the line from the quarry back toward it (the water's edge nearest the quarry). */
    protected Vec3 edgeToward(Vec3 at, double y) {
        MarineAnimal a = this.animal;
        Vec3 from = new Vec3(at.x, y, at.z);
        Vec3 dir = a.position().subtract(from);
        double len = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
        if (len < 0.5D) return a.position();
        Vec3 step = new Vec3(dir.x / len, 0.0D, dir.z / len);
        for (int i = 1; i < (int) len + 1 && i < 32; i++) {
            Vec3 p = from.add(step.scale(i));
            if (a.swimmableAt(p.x, p.z, a.getY())) return new Vec3(p.x, Math.min(y, a.maxFeetY()), p.z);
        }
        return a.position();
    }

    protected void steer(Vec3 aim, double speed) {
        MarineAnimal a = this.animal;
        Vec3 eye = a.headCenter();
        boolean clear = a.level().clip(new ClipContext(eye, aim, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, a)).getType()
                == HitResult.Type.MISS;
        // straight there when nothing is in the way - unless it keeps running into something: then follow a path
        boolean blocked = a.getMoveControl() instanceof MarineMoveControl mc && mc.isBlocked();
        if (clear && !blocked) {
            a.getNavigation().stop();
            a.getMoveControl().setWantedPosition(aim.x, aim.y, aim.z, speed);
            return;
        }
        if (--this.repath <= 0) {
            this.repath = 15;
            if (!a.getNavigation().moveTo(aim.x, aim.y, aim.z, speed)) a.getNavigation().stop();
        }
        if (a.getNavigation().isDone()) a.getMoveControl().setWantedPosition(aim.x, aim.y, aim.z, speed);
    }

    /**
     * With prey in its jaws: down and away from the surface, thrashing and rolling it (MarineAnimal#tickHold does the
     * rest). It goes as deep as the water lets it, never into the floor.
     */
    protected void dragUnder() {
        MarineAnimal a = this.animal;
        a.getNavigation().stop();
        a.setMarinePhase(MarinePhase.DRAG);
        if (a.tickCount % 4 == 0 && a.isInWater() && a.level() instanceof ServerLevel sl) {
            Vec3 m = a.mouthPoint();
            float s = a.sizeFactor();
            sl.sendParticles(ParticleTypes.BUBBLE, m.x, m.y, m.z, 8, 0.6D * s, 0.5D * s, 0.6D * s, 0.08D);
        }
        Vec3 fwd = Vec3.directionFromRotation(0.0F, a.getYRot());
        double x = a.getX() + fwd.x * 4.0D;
        double z = a.getZ() + fwd.z * 4.0D;
        double y = a.getY() - 3.0D;
        if (!a.swimmableAt(x, z, y)) {
            x = a.getX();
            z = a.getZ();
        }
        a.getMoveControl().setWantedPosition(x, y, z, IndominusRex.SPEED_WALK);
    }
}
