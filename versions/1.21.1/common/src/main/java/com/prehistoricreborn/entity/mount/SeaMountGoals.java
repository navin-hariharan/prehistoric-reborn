package com.prehistoricreborn.entity.mount;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Livyatan;
import com.prehistoricreborn.entity.Mosasaurus;
import com.prehistoricreborn.entity.Dunkleosteus;
import com.prehistoricreborn.entity.marine.MarineAnimal;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * A tamed sea mount as a companion ({@link SeaTaming}): ridden, stay, swim after its owner, defend its owner - and, tame
 * or wild, flee from the big sea hunters (the Liopleurodon, the Mosasaurus, the Livyatan, the Dunkleosteus). Added by
 * the host after the swimmer's own goals (MarineAnimal#registerGoals): breathing (priority 1) still comes first.
 */
public final class SeaMountGoals {
    private SeaMountGoals() {}

    public static <T extends MarineAnimal & SeaMount> void addTo(T host, GoalSelector goals, GoalSelector targets) {
        goals.addGoal(-1, new Ridden<>(host));
        goals.addGoal(0, new FleeHunters<>(host));
        goals.addGoal(2, new Stay<>(host));
        goals.addGoal(3, new FollowOwner<>(host));
        targets.addGoal(0, new DefendOwner<>(host));
    }

    /** A big sea hunter close by that is after it - or any one very close. */
    @Nullable
    static LivingEntity hunterNear(MarineAnimal a) {
        List<IndominusRex> near = a.level().getEntitiesOfClass(IndominusRex.class, a.getBoundingBox().inflate(16.0D, 8.0D, 16.0D),
                e -> e != a && e.isAlive() && !e.isBaby() && e.isInWater() && isSeaHunter(e) && !(e instanceof OwnableEntity o && o.getOwnerUUID() != null));
        LivingEntity best = null;
        double bd = Double.MAX_VALUE;
        for (IndominusRex e : near) {
            double d = e.distanceToSqr(a);
            boolean after = e.getTarget() == a || e.getTarget() != null && e.getTarget() == a.getFirstPassenger();
            if ((after || d < 8.0D * 8.0D) && d < bd) {
                bd = d;
                best = e;
            }
        }
        return best;
    }

    static boolean isSeaHunter(IndominusRex e) {
        return e instanceof Mosasaurus || e instanceof Livyatan || e instanceof Dunkleosteus;
    }

    /** Ridden: the rider swims it - every other goal that moves, turns or attacks waits. */
    static final class Ridden<T extends MarineAnimal & SeaMount> extends Goal {
        private final T mount;

        Ridden(T mount) {
            this.mount = mount;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP, Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            return this.mount.seaTaming().controller() != null;
        }

        @Override
        public void start() {
            this.mount.getNavigation().stop();
            this.mount.setTarget(null);
            if (this.mount.getBehaviourState() != IndominusState.IDLE) this.mount.setBehaviourState(IndominusState.IDLE);
        }

        @Override
        public void tick() {
            this.mount.getNavigation().stop();
            if (this.mount.getTarget() != null) this.mount.setTarget(null);
        }
    }

    /** Away from a big sea hunter: it bolts through the water (unless ridden - its rider decides). */
    static final class FleeHunters<T extends MarineAnimal & SeaMount> extends Goal {
        private final T mount;
        @Nullable
        private LivingEntity hunter;
        @Nullable
        private Vec3 spot;
        private int ticks;
        private int check;

        FleeHunters(T mount) {
            this.mount = mount;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.mount.isVehicle() || !this.mount.isInWater() || --this.check > 0) return false;
            this.check = 10;
            this.hunter = hunterNear(this.mount);
            if (this.hunter == null) return false;
            this.spot = this.mount.fleePoint(this.hunter.position(), 20);
            return this.spot != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.hunter != null && this.hunter.isAlive() && this.spot != null && this.ticks < 120 && !this.mount.isVehicle()
                    && this.hunter.distanceToSqr(this.mount) < 28.0D * 28.0D;
        }

        @Override
        public void start() {
            this.ticks = 0;
            ModLog.debug("{} flees from {}", ModLog.who(this.mount), ModLog.who(this.hunter));
            if (this.mount.getTarget() == this.hunter) this.mount.setTarget(null);
        }

        @Override
        public void stop() {
            this.hunter = null;
            this.spot = null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.ticks++;
            if (this.spot == null || this.hunter == null) return;
            if (this.mount.position().distanceToSqr(this.spot) < 9.0D) {
                this.spot = this.mount.fleePoint(this.hunter.position(), 20);
                if (this.spot == null) return;
            }
            this.mount.getMoveControl().setWantedPosition(this.spot.x, this.spot.y, this.spot.z, IndominusRex.SPEED_RUN);
        }
    }

    /** Told to stay: it holds its place in the water (it still comes up to breathe - a higher goal). */
    static final class Stay<T extends MarineAnimal & SeaMount> extends Goal {
        private final T mount;
        @Nullable
        private Vec3 anchor;

        Stay(T mount) {
            this.mount = mount;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            SeaTaming t = this.mount.seaTaming();
            return t.isTame() && t.isSitting() && !this.mount.isVehicle() && this.mount.isInWater();
        }

        @Override
        public void start() {
            this.mount.getNavigation().stop();
            this.anchor = this.mount.position();
        }

        @Override
        public void stop() {
            this.anchor = null;
        }

        @Override
        public void tick() {
            this.mount.getNavigation().stop();
            if (this.anchor != null && this.mount.position().distanceToSqr(this.anchor) > 4.0D) {
                this.mount.getMoveControl().setWantedPosition(this.anchor.x, this.anchor.y, this.anchor.z, IndominusRex.SPEED_WALK);
            }
        }
    }

    /** It swims after its owner - in the water, in a boat, or along the shore (as close as the water lets it). */
    static final class FollowOwner<T extends MarineAnimal & SeaMount> extends Goal {
        private final T mount;
        @Nullable
        private Player owner;
        private int repath;

        FollowOwner(T mount) {
            this.mount = mount;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean free() {
            SeaTaming t = this.mount.seaTaming();
            return t.isTame() && !t.isSitting() && !this.mount.isVehicle() && this.mount.getTarget() == null && this.mount.isInWater();
        }

        @Override
        public boolean canUse() {
            if (!this.free()) return false;
            Player o = this.mount.seaTaming().owner();
            if (o == null || o.isSpectator() || o.level() != this.mount.level()) return false;
            double d = this.mount.distanceToSqr(o);
            if (d < 9.0D * 9.0D || d > 80.0D * 80.0D) return false;
            this.owner = o;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            Player o = this.owner;
            return o != null && o.isAlive() && o.level() == this.mount.level() && this.free()
                    && this.mount.distanceToSqr(o) > 4.5D * 4.5D && this.mount.distanceToSqr(o) < 96.0D * 96.0D;
        }

        @Override
        public void start() {
            this.repath = 0;
        }

        @Override
        public void stop() {
            this.owner = null;
            this.mount.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Player o = this.owner;
            if (o == null) return;
            this.mount.getLookControl().setLookAt(o, 10.0F, this.mount.getMaxHeadXRot());
            if (--this.repath > 0) return;
            this.repath = 10;
            Vec3 at = this.waterNear(o);
            if (at == null) return;
            double d = this.mount.distanceToSqr(o);
            double speed = d > 24.0D * 24.0D ? IndominusRex.SPEED_RUN : d > 12.0D * 12.0D ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_WALK;
            if (!this.mount.getNavigation().moveTo(at.x, at.y, at.z, speed)) {
                this.mount.getMoveControl().setWantedPosition(at.x, at.y, at.z, speed);   // open water: straight there
            }
        }

        /** The swimmable water closest to its owner: where they are (swimming, in a boat), or toward them from here. */
        @Nullable
        private Vec3 waterNear(Player o) {
            MarineAnimal a = this.mount;
            if (o.isInWater() || o.getVehicle() != null && o.getVehicle().isInWater()) {
                if (a.swimmableAt(o.getX(), o.getZ(), o.getY())) {
                    double top = a.surfaceY(o.getX(), o.getZ(), o.getY()) - a.getBbHeight() - 0.2D;
                    return new Vec3(o.getX(), Math.min(o.getY() - 0.5D, top), o.getZ());
                }
            }
            // along the line from its owner back to it: the first point deep enough to swim
            Vec3 from = o.position(), to = a.position();
            int steps = Mth.ceil(from.distanceTo(to));
            for (int i = 1; i <= steps; i++) {
                Vec3 p = from.lerp(to, (double) i / steps);
                BlockPos bp = BlockPos.containing(p);
                for (int dy = -3; dy <= 2; dy++) {
                    BlockPos q = bp.offset(0, dy, 0);
                    if (a.level().getFluidState(q).is(FluidTags.WATER) && a.swimmableAt(p.x, p.z, q.getY())) {
                        double top = a.surfaceY(p.x, p.z, q.getY()) - a.getBbHeight() - 0.2D;
                        return new Vec3(p.x, Math.min(q.getY(), top), p.z);
                    }
                }
            }
            return null;
        }
    }

    /** It goes for whatever hurts its owner and whatever its owner attacks (never their other animals, never a creeper). */
    static final class DefendOwner<T extends MarineAnimal & SeaMount> extends Goal {
        private final T mount;
        private int lastHurtByStamp;
        private int lastHurtStamp;

        DefendOwner(T mount) {
            this.mount = mount;
            this.setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            SeaTaming t = this.mount.seaTaming();
            if (!t.isTame() || this.mount.isBaby() || this.mount.isVehicle()) return false;
            Player owner = t.owner();
            if (owner == null || !owner.isAlive() || owner.level() != this.mount.level()) return false;
            LivingEntity by = owner.getLastHurtByMob();
            int byStamp = owner.getLastHurtByMobTimestamp();
            if (by != null && byStamp != this.lastHurtByStamp) {
                this.lastHurtByStamp = byStamp;
                if (this.valid(owner, by)) t.defend(by);
            }
            LivingEntity hit = owner.getLastHurtMob();
            int hitStamp = owner.getLastHurtMobTimestamp();
            if (hit != null && hitStamp != this.lastHurtStamp) {
                this.lastHurtStamp = hitStamp;
                if (this.valid(owner, hit)) t.defend(hit);
            }
            return false;                                                 // (it only hands the target over)
        }

        private boolean valid(LivingEntity owner, LivingEntity t) {
            if (t == owner || t == this.mount || !t.isAlive() || t instanceof Creeper || !t.isInWater()) return false;
            if (t instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
            if (t instanceof OwnableEntity pet && owner.getUUID().equals(pet.getOwnerUUID())) return false;
            if (t instanceof IndominusRex r && isSeaHunter(r)) return false;               // (it flees those instead)
            return this.mount.distanceToSqr(t) < 32.0D * 32.0D;
        }
    }
}
