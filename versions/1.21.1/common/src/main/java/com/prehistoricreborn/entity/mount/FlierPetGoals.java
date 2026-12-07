package com.prehistoricreborn.entity.mount;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * A tamed big pterosaur as a companion ({@link FlierTaming}): ridden, sit, fly after its owner, defend its owner.
 * Added by the host at the top of its goals, so they take over from its wild flight.
 */
public final class FlierPetGoals {
    private FlierPetGoals() {}

    public static <T extends IndominusRex & TamedFlier> void addTo(T host, net.minecraft.world.entity.ai.goal.GoalSelector goals,
                                                                   net.minecraft.world.entity.ai.goal.GoalSelector targets) {
        goals.addGoal(0, new Ridden<>(host));
        goals.addGoal(0, new Sit<>(host));
        goals.addGoal(0, new FlyToOwner<>(host));
        goals.addGoal(4, new WalkAfterOwner<>(host));
        targets.addGoal(0, new DefendOwner<>(host));
    }

    /** Ridden: the rider flies it - every other goal that moves, turns or attacks waits. */
    static final class Ridden<T extends IndominusRex & TamedFlier> extends Goal {
        private final T bird;

        Ridden(T bird) {
            this.bird = bird;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP, Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            return this.bird.taming().controller() != null;
        }

        @Override
        public void start() {
            this.bird.getNavigation().stop();
            this.bird.setTarget(null);
            if (this.bird.getBehaviourState() != IndominusState.IDLE) this.bird.setBehaviourState(IndominusState.IDLE);
        }

        @Override
        public void tick() {
            this.bird.getNavigation().stop();
            if (this.bird.getTarget() != null) this.bird.setTarget(null);
        }
    }

    /** Told to sit: it stays put, settled, until its owner tells it to get up. (In the air it comes down first.) */
    static final class Sit<T extends IndominusRex & TamedFlier> extends Goal {
        private final T bird;

        Sit(T bird) {
            this.bird = bird;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            FlierTaming t = this.bird.taming();
            return t.isTame() && t.isSitting() && !this.bird.isInWater() && !this.bird.isVehicle();
        }

        @Override
        public void start() {
            this.bird.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.bird.isFlying()) {                                    // down it comes, right below
                if (this.bird.onGround()) {
                    this.bird.land();
                } else {
                    this.bird.setFlyTarget(new Vec3(this.bird.getX(), this.bird.groundBelow(this.bird.getX(), this.bird.getZ()) - 1.0D,
                            this.bird.getZ()), 0.5D);
                }
                return;
            }
            this.bird.getNavigation().stop();
            IndominusState s = this.bird.getBehaviourState();
            if (s != IndominusState.REST && s != IndominusState.SLEEP) this.bird.setBehaviourState(IndominusState.REST);
            this.bird.claimState();
        }

        @Override
        public void stop() {
            if (this.bird.getBehaviourState() == IndominusState.REST) {
                this.bird.setBehaviourState(IndominusState.IDLE);
                this.bird.playAction(IndominusAction.GET_UP);
            }
        }
    }

    /**
     * Its owner far ahead (or up in the air - on an elytra, on another mount): it takes off and flies after them,
     * circling over them until they stop, then comes down beside them.
     */
    static final class FlyToOwner<T extends IndominusRex & TamedFlier> extends Goal {
        private final T bird;
        private Player owner;
        private int ticks;
        private float circle;

        FlyToOwner(T bird) {
            this.bird = bird;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        private boolean free() {
            FlierTaming t = this.bird.taming();
            return t.isTame() && !t.isSitting() && !this.bird.isVehicle() && !this.bird.isBaby() && this.bird.getTarget() == null
                    && this.bird.getCarried() == null && this.bird.getFlightStamina() > 0.15F;
        }

        @Override
        public boolean canUse() {
            if (!this.free()) return false;
            Player o = this.bird.taming().owner();
            if (o == null || o.isSpectator() || o.level() != this.bird.level()) return false;
            double d = this.bird.distanceTo(o);
            boolean ownerAloft = !o.onGround() && (o.isFallFlying() || o.getVehicle() != null && !o.getVehicle().onGround());
            if (d < 22.0D && !(ownerAloft && d > 10.0D)) return false;
            this.owner = o;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            Player o = this.owner;
            if (o == null || !o.isAlive() || o.level() != this.bird.level() || !this.free()) return false;
            return this.bird.isFlying() || this.bird.distanceTo(o) > 6.0D;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.circle = this.bird.getRandom().nextFloat() * Mth.TWO_PI;
            ModLog.debug("{} flies after its owner", ModLog.who(this.bird));
            if (!this.bird.isFlying()) this.bird.takeOff();
        }

        @Override
        public void stop() {
            this.owner = null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Player o = this.owner;
            if (o == null) return;
            this.ticks++;
            if (!this.bird.isFlying()) {
                if (this.bird.distanceTo(o) > 6.0D && this.ticks % 20 == 0) this.bird.takeOff();
                return;
            }
            double d = this.bird.distanceTo(o);
            boolean settled = o.onGround() && o.getDeltaMovement().horizontalDistanceSqr() < 0.01D && o.getVehicle() == null;
            if (d > 16.0D || !settled) {
                // catch up, then circle over them
                this.circle += 0.045F;
                double r = d > 30.0D ? 0.0D : 9.0D;
                double alt = Math.max(o.getY() + 7.0D, this.bird.groundBelow(o.getX(), o.getZ()) + 6.0D);
                Vec3 at = new Vec3(o.getX() + Mth.cos(this.circle) * r, alt, o.getZ() + Mth.sin(this.circle) * r);
                this.bird.setFlyTarget(at, d > 30.0D ? 1.1D : 0.75D);
            } else {
                // they've stopped: it comes down beside them
                Vec3 side = o.position().add(o.getLookAngle().multiply(1.0D, 0.0D, 1.0D).yRot(1.4F).scale(4.0D));
                this.bird.setFlyTarget(new Vec3(side.x, this.bird.groundBelow(side.x, side.z) - 0.5D, side.z), 0.5D);
                if (this.bird.onGround() || this.bird.getY() - this.bird.groundBelow(this.bird.getX(), this.bird.getZ()) < 1.2D) {
                    this.bird.land();
                }
            }
        }
    }

    /** Close by on the ground: it walks after its owner. */
    static final class WalkAfterOwner<T extends IndominusRex & TamedFlier> extends Goal {
        private final T bird;
        private Player owner;
        private int repath;

        WalkAfterOwner(T bird) {
            this.bird = bird;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            FlierTaming t = this.bird.taming();
            if (!t.isTame() || t.isSitting() || this.bird.getTarget() != null || this.bird.isFlying() || this.bird.isVehicle()) return false;
            Player o = t.owner();
            if (o == null || o.isSpectator() || o.level() != this.bird.level() || this.bird.distanceToSqr(o) < 9.0D * 9.0D) return false;
            this.owner = o;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            Player o = this.owner;
            return o != null && o.isAlive() && o.level() == this.bird.level() && !this.bird.taming().isSitting()
                    && this.bird.getTarget() == null && !this.bird.isFlying() && this.bird.distanceToSqr(o) > 4.0D * 4.0D;
        }

        @Override
        public void stop() {
            this.owner = null;
            this.bird.getNavigation().stop();
        }

        @Override
        public void tick() {
            Player o = this.owner;
            if (o == null || o.level() != this.bird.level()) return;
            this.bird.getLookControl().setLookAt(o, 10.0F, this.bird.getMaxHeadXRot());
            if (--this.repath > 0) return;
            this.repath = 10;
            this.bird.getNavigation().moveTo(o, this.bird.distanceToSqr(o) > 14.0D * 14.0D ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_TROT);
        }
    }

    /** It goes for whatever hurts its owner and whatever its owner attacks (never their other animals, never a creeper). */
    static final class DefendOwner<T extends IndominusRex & TamedFlier> extends Goal {
        private final T bird;
        private int lastHurtByStamp;
        private int lastHurtStamp;

        DefendOwner(T bird) {
            this.bird = bird;
            this.setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            FlierTaming t = this.bird.taming();
            if (!t.isTame() || this.bird.isBaby() || this.bird.isVehicle()) return false;
            Player owner = t.owner();
            if (owner == null || !owner.isAlive() || owner.level() != this.bird.level()) return false;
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
            if (t == owner || t == this.bird || !t.isAlive() || t instanceof Creeper) return false;
            if (t instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
            if (t instanceof OwnableEntity pet && owner.getUUID().equals(pet.getOwnerUUID())) return false;
            return this.bird.distanceToSqr(t) < 32.0D * 32.0D;
        }
    }
}
