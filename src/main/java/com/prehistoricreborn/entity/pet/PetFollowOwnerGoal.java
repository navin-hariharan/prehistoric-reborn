package com.prehistoricreborn.entity.pet;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * A tamed pet told to follow keeps up with its owner: it trots after the owner once they are more than
 * {@link SmallPetDinosaur#followStartDistance()} blocks away (runs past 1.6x that), stops
 * {@link SmallPetDinosaur#followStopDistance()} short, and if it falls more than 24 blocks behind it pops up next to them.
 */
public class PetFollowOwnerGoal extends Goal {
    private final SmallPetDinosaur pet;
    private LivingEntity owner;
    private int repath;

    public PetFollowOwnerGoal(SmallPetDinosaur pet) {
        this.pet = pet;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.pet.isFollowing() || this.pet.getTarget() != null || this.pet.isRetreating() || this.pet.getFleeFrom() != null) return false;
        LivingEntity o = this.pet.getOwner();
        if (o == null || o.isSpectator() || o.level() != this.pet.level()) return false;
        double start = this.pet.followStartDistance();
        double d2 = this.pet.distanceToSqr(o);
        if (d2 < start * start) return false;
        if (this.pet.isCarrying() && d2 < 20.0D * 20.0D) return false;   // (bringing something: the fetch goal walks it over)
        this.owner = o;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        double stop = this.pet.followStopDistance();
        return this.owner != null && this.owner.isAlive() && this.pet.isFollowing() && this.pet.getTarget() == null
                && this.pet.getFleeFrom() == null && this.owner.level() == this.pet.level()
                && this.pet.distanceToSqr(this.owner) > stop * stop;
    }

    @Override
    public void start() {
        this.repath = 0;
        IndominusState s = this.pet.getBehaviourState();
        if (s != IndominusState.IDLE && s != IndominusState.ALERT) this.pet.setBehaviourState(IndominusState.IDLE);
    }

    @Override
    public void stop() {
        this.owner = null;
        this.pet.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.pet.getLookControl().setLookAt(this.owner, 10.0F, this.pet.getMaxHeadXRot());
        if (--this.repath > 0) return;
        this.repath = 10;
        double d2 = this.pet.distanceToSqr(this.owner);
        if (d2 > 24.0D * 24.0D) {
            teleportNear(this.pet, this.owner.blockPosition());
            return;
        }
        double run = this.pet.followStartDistance() * 1.6D;
        this.pet.getNavigation().moveTo(this.owner, d2 > run * run ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_TROT);
    }

    /** Pops up on solid, dry, free ground 2-3 blocks from {@code o}. */
    static void teleportNear(SmallPetDinosaur pet, BlockPos o) {
        for (int i = 0; i < 12; i++) {
            int dx = pet.getRandom().nextIntBetweenInclusive(-3, 3);
            int dy = pet.getRandom().nextIntBetweenInclusive(-1, 1);
            int dz = pet.getRandom().nextIntBetweenInclusive(-3, 3);
            if (Math.abs(dx) < 2 && Math.abs(dz) < 2) continue;
            BlockPos p = o.offset(dx, dy, dz);
            if (!pet.level().getBlockState(p.below()).isFaceSturdy(pet.level(), p.below(), Direction.UP)) continue;
            if (!pet.level().getFluidState(p).isEmpty()) continue;
            if (!pet.level().noCollision(pet, pet.getBoundingBox().move(p.getX() + 0.5D - pet.getX(),
                    p.getY() - pet.getY(), p.getZ() + 0.5D - pet.getZ()))) continue;
            pet.moveTo(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, pet.getYRot(), pet.getXRot());
            pet.getNavigation().stop();
            return;
        }
    }
}
