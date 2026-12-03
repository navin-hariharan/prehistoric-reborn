package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Pteranodon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/**
 * The Pteranodon as a companion (modelled on the Oviraptor's pet goals; kept with the species until the shared pet
 * framework takes them over): ridden, sit, follow the owner (it flies after them when they get far ahead -
 * PteranodonFlightGoal), defend the owner.
 */
public final class PteranodonPetGoals {
    private PteranodonPetGoals() {}

    /** Ridden: the rider flies it - every other goal that moves, turns or attacks waits. */
    public static class Ridden extends Goal {
        private final Pteranodon bird;

        public Ridden(Pteranodon bird) {
            this.bird = bird;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP, Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            return this.bird.getControllingPassenger() != null;
        }

        @Override
        public void start() {
            this.bird.getNavigation().stop();
            this.bird.setTarget(null);
            this.bird.setPerched(false);
            if (this.bird.getBehaviourState() != IndominusState.IDLE) this.bird.setBehaviourState(IndominusState.IDLE);
        }

        @Override
        public void tick() {
            this.bird.getNavigation().stop();
            if (this.bird.getTarget() != null) this.bird.setTarget(null);
        }
    }

    /** Told to sit: it stays put, settled down, until its owner tells it to get up or something hurts it. */
    public static class Sit extends Goal {
        private final Pteranodon bird;

        public Sit(Pteranodon bird) {
            this.bird = bird;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return this.bird.isTame() && this.bird.isSitting() && !this.bird.isInWater() && this.bird.onGround() && !this.bird.isVehicle();
        }

        @Override
        public boolean canContinueToUse() {
            return this.bird.isTame() && this.bird.isSitting() && !this.bird.isInWater() && !this.bird.isVehicle();
        }

        @Override
        public void start() {
            this.bird.getNavigation().stop();
            if (this.bird.getBehaviourState() != IndominusState.SLEEP) this.bird.setBehaviourState(IndominusState.REST);
        }

        @Override
        public void tick() {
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

    /** Not sitting: it keeps up with its owner on foot when they are close (farther off, or up high, it flies). */
    public static class FollowOwner extends Goal {
        private final Pteranodon bird;
        private LivingEntity owner;
        private int repath;

        public FollowOwner(Pteranodon bird) {
            this.bird = bird;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.bird.isTame() || this.bird.isSitting() || this.bird.getTarget() != null || this.bird.isFlying()
                    || this.bird.isVehicle() || this.bird.isRetreating()) return false;
            LivingEntity o = this.bird.getOwner();
            if (o == null || o.isSpectator() || o.level() != this.bird.level()) return false;
            if (this.bird.distanceToSqr(o) < 8.0D * 8.0D && !this.bird.hasFishForOwner()) return false;
            this.owner = o;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.owner != null && this.owner.isAlive() && !this.bird.isSitting() && this.bird.getTarget() == null
                    && !this.bird.isFlying() && this.owner.level() == this.bird.level()
                    && this.bird.distanceToSqr(this.owner) > 3.0D * 3.0D;
        }

        @Override
        public void stop() {
            this.owner = null;
            this.bird.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            this.bird.getLookControl().setLookAt(this.owner, 10.0F, this.bird.getMaxHeadXRot());
            if (--this.repath > 0) return;
            this.repath = 10;
            double d2 = this.bird.distanceToSqr(this.owner);
            if (d2 > 40.0D * 40.0D && this.bird.getFlightStamina() < 0.35F) {
                this.teleportToOwner();                                  // worn out and left far behind
                return;
            }
            this.bird.getNavigation().moveTo(this.owner, d2 > 14.0D * 14.0D ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_TROT);
        }

        private void teleportToOwner() {
            BlockPos o = this.owner.blockPosition();
            for (int i = 0; i < 12; i++) {
                int dx = this.bird.getRandom().nextIntBetweenInclusive(-3, 3);
                int dy = this.bird.getRandom().nextIntBetweenInclusive(-1, 1);
                int dz = this.bird.getRandom().nextIntBetweenInclusive(-3, 3);
                if (Math.abs(dx) < 2 && Math.abs(dz) < 2) continue;
                BlockPos p = o.offset(dx, dy, dz);
                if (!this.bird.level().getBlockState(p.below()).isFaceSturdy(this.bird.level(), p.below(), Direction.UP)) continue;
                if (!this.bird.level().getFluidState(p).isEmpty()) continue;
                if (!this.bird.level().noCollision(this.bird, this.bird.getBoundingBox().move(p.getX() + 0.5D - this.bird.getX(),
                        p.getY() - this.bird.getY(), p.getZ() + 0.5D - this.bird.getZ()))) continue;
                this.bird.moveTo(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, this.bird.getYRot(), this.bird.getXRot());
                this.bird.getNavigation().stop();
                return;
            }
        }
    }

    /** It goes for whatever hurts its owner and whatever its owner attacks (never the owner's other pets, never a creeper). */
    public static class DefendOwner extends Goal {
        private final Pteranodon bird;
        private int lastHurtByStamp;
        private int lastHurtStamp;

        public DefendOwner(Pteranodon bird) {
            this.bird = bird;
            this.setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            if (!this.bird.isTame() || this.bird.isBaby() || this.bird.isVehicle()) return false;
            LivingEntity owner = this.bird.getOwner();
            if (owner == null || !owner.isAlive() || owner.level() != this.bird.level()) return false;
            LivingEntity by = owner.getLastHurtByMob();
            int byStamp = owner.getLastHurtByMobTimestamp();
            if (by != null && byStamp != this.lastHurtByStamp) {
                this.lastHurtByStamp = byStamp;
                if (this.valid(owner, by)) this.bird.defend(by);
            }
            LivingEntity hit = owner.getLastHurtMob();
            int hitStamp = owner.getLastHurtMobTimestamp();
            if (hit != null && hitStamp != this.lastHurtStamp) {
                this.lastHurtStamp = hitStamp;
                if (this.valid(owner, hit)) this.bird.defend(hit);
            }
            return false;                                                 // (it only hands the target over)
        }

        private boolean valid(LivingEntity owner, LivingEntity t) {
            if (t == owner || t == this.bird || !t.isAlive() || t instanceof Creeper) return false;
            if (t instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
            if (t instanceof Pteranodon o && this.bird.sameSide(o)) return false;
            if (t instanceof OwnableEntity pet && owner.getUUID().equals(pet.getOwnerUUID())) return false;
            return this.bird.distanceToSqr(t) < 32.0D * 32.0D;
        }
    }
}
