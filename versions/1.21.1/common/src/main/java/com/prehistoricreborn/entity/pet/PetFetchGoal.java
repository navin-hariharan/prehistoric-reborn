package com.prehistoricreborn.entity.pet;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Fetching: a tamed pet that isn't sitting picks up the dropped items its species {@link SmallPetDinosaur#wantsToFetch
 * wants to fetch} (within {@code range} blocks of it) and carries them to its owner's feet; it leaves alone whatever
 * already lies next to its owner. A wild one picks up what it {@link SmallPetDinosaur#wildTakes takes}, and
 * {@link SmallPetDinosaur#onPickedUp} decides what then (eat it, hoard it...).
 */
public class PetFetchGoal extends Goal {
    private final SmallPetDinosaur pet;
    private final double range;
    private final int carry;
    @Nullable
    private ItemEntity item;
    private boolean delivering;
    private int ticks;
    private int scanCooldown = 40;

    /** @param carry how many items of a stack it can carry at once */
    public PetFetchGoal(SmallPetDinosaur pet, double range, int carry) {
        this.pet = pet;
        this.range = range;
        this.carry = carry;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    private boolean busy() {
        if (this.pet.isSitting() || this.pet.getTarget() != null || this.pet.getFleeFrom() != null || this.pet.isRetreating()) return true;
        IndominusState s = this.pet.getBehaviourState();
        return s != IndominusState.IDLE && s != IndominusState.ALERT;
    }

    @Override
    public boolean canUse() {
        if (this.busy()) return false;
        if (this.pet.isCarrying()) {
            if (!this.pet.isTame()) return false;
            LivingEntity owner = this.pet.getOwner();
            if (owner == null || owner.level() != this.pet.level() || this.pet.distanceToSqr(owner) > 64.0D * 64.0D) return false;
            this.delivering = true;
            return true;
        }
        if (--this.scanCooldown > 0) return false;
        this.scanCooldown = 20 + this.pet.getRandom().nextInt(20);
        LivingEntity owner = this.pet.isTame() ? this.pet.getOwner() : null;
        if (this.pet.isTame() && owner == null) return false;
        ItemEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (ItemEntity e : this.pet.level().getEntitiesOfClass(ItemEntity.class, this.pet.getBoundingBox().inflate(this.range, 4.0D, this.range),
                e -> e.isAlive() && !e.hasPickUpDelay())) {
            if (owner != null) {
                if (e.distanceToSqr(owner) < 5.0D * 5.0D || !this.pet.wantsToFetch(e)) continue;   // (it probably put that there)
            } else if (!this.pet.wildTakes(e)) {
                continue;
            }
            double d = this.pet.distanceToSqr(e);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        if (best == null) return false;
        this.item = best;
        this.delivering = false;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.busy() || this.ticks > 600) return false;
        if (this.delivering) {
            LivingEntity owner = this.pet.getOwner();
            return this.pet.isCarrying() && owner != null && owner.isAlive() && owner.level() == this.pet.level();
        }
        return this.item != null && this.item.isAlive() && !this.pet.isCarrying();
    }

    @Override
    public void start() {
        this.ticks = 0;
        if (this.pet.getBehaviourState() == IndominusState.ALERT) this.pet.setBehaviourState(IndominusState.IDLE);
        this.repath();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private Vec3 goal() {
        LivingEntity owner = this.pet.getOwner();
        return this.delivering && owner != null ? owner.position() : this.item.position();
    }

    private void repath() {
        Vec3 g = this.goal();
        double speed = this.pet.distanceToSqr(g) > 10.0D * 10.0D ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_WALK;
        this.pet.getNavigation().moveTo(g.x, g.y, g.z, speed);
    }

    @Override
    public void tick() {
        if (!this.canContinueToUse()) return;               // (a background tick can come after the end: no owner, no item)
        this.ticks++;
        Vec3 g = this.goal();
        this.pet.getLookControl().setLookAt(g.x, g.y + 0.3D, g.z, 30.0F, 30.0F);
        double reach = this.delivering ? 2.0D : 1.0D + this.pet.getBbWidth();
        if (this.pet.distanceToSqr(g) > reach * reach) {
            if (this.ticks % 15 == 0 || this.pet.getNavigation().isDone()) this.repath();
            return;
        }
        this.pet.getNavigation().stop();
        if (this.pet.isActionLocked()) return;
        if (this.delivering) {
            LivingEntity owner = this.pet.getOwner();
            if (owner != null) this.pet.deliverHeld(owner);
        } else if (this.item != null && this.item.isAlive()) {
            this.pet.pickUp(this.item, this.carry);
            this.pet.playAction(IndominusAction.TEAR);
            ModLog.debug("{} picks up {}", ModLog.who(this.pet), this.pet.getHeldItem());
        }
    }

    @Override
    public void stop() {
        this.pet.getNavigation().stop();
        this.item = null;
        this.delivering = false;
    }
}
