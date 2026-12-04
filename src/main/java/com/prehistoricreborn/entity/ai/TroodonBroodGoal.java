package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.block.TroodonEggBlock;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Troodon;
import com.prehistoricreborn.entity.pet.PetTrust;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * The brooding male (Varricchio et al. 2008: the adults found on Troodon clutches were most likely males): a male - or a
 * lone female - sits on its clutch of paired eggs, all day long (its sleeping time) and for spells at night, low over the
 * eggs. Anything that comes close gets a hiss; a creature that keeps coming (closer than 2.5 blocks) gets the venomous
 * bite - a player too, from a wild one ([aggression] carnivoresAttackPlayers). A tamed one broods only while its owner is
 * near, and never warns its owner's side (PetTrust). Brooded eggs hatch sooner (TroodonEggBlock).
 */
public class TroodonBroodGoal extends Goal {
    private final Troodon troo;
    private BlockPos nest;
    private int ticks;
    private int sitTicks;
    private int sitFor;
    private int hissCooldown;
    private int cooldown = 200;

    public TroodonBroodGoal(Troodon troo) {
        this.troo = troo;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (this.troo.isBaby() || this.troo.isSitting() || this.troo.getTarget() != null || this.troo.getFleeFrom() != null
                || this.troo.isRetreating() || this.troo.isActionLocked()) return false;
        IndominusState s = this.troo.getBehaviourState();
        if (s != IndominusState.IDLE && s != IndominusState.REST && s != IndominusState.SLEEP) return false;
        if (this.troo.getRandom().nextInt(10) != 0 || !this.troo.broods()) return false;     // (broods() looks round for a male: not every tick)
        this.nest = this.findNest();
        if (this.nest == null) this.cooldown = 400 + this.troo.getRandom().nextInt(400);
        return this.nest != null && this.ownerClose();
    }

    private BlockPos findNest() {
        BlockPos known = this.troo.getNestPos();
        if (known != null && this.isNest(known)) return known;
        BlockPos origin = this.troo.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-10, -2, -10), origin.offset(10, 2, 10))) {
            if (this.isNest(p)) {
                BlockPos found = p.immutable();
                this.troo.setNestPos(found);
                return found;
            }
        }
        return null;
    }

    private boolean isNest(BlockPos pos) {
        return this.troo.level().getBlockState(pos).getBlock() instanceof TroodonEggBlock;
    }

    private boolean ownerClose() {
        if (!this.troo.isTame()) return true;
        LivingEntity owner = this.troo.getOwner();
        return owner == null || owner.distanceToSqr(Vec3.atCenterOf(this.nest)) < 16.0D * 16.0D;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.sitTicks = 0;
        boolean day = !this.troo.level().isNight();
        this.sitFor = (day ? 2400 : 600) + this.troo.getRandom().nextInt(day ? 1200 : 600);
        if (this.troo.isSleeping()) this.troo.wakeUp();
        this.troo.setBrooding(true);
        ModLog.debug("{} goes to brood its clutch at {}", ModLog.who(this.troo), this.nest.toShortString());
        this.troo.getNavigation().moveTo(this.nest.getX() + 0.5D, this.nest.getY(), this.nest.getZ() + 0.5D, IndominusRex.SPEED_WALK);
    }

    @Override
    public boolean canContinueToUse() {
        if (this.nest == null || !this.isNest(this.nest) || this.troo.getTarget() != null || this.troo.isSitting()
                || this.troo.getFleeFrom() != null || !this.ownerClose()) return false;
        if (this.sitTicks > 0) return this.troo.getBehaviourState() == IndominusState.NEST && this.sitTicks < this.sitFor;
        return this.ticks < 400;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        if (this.hissCooldown > 0) this.hissCooldown--;
        this.troo.claimState();
        Vec3 c = Vec3.atBottomCenterOf(this.nest);
        if (this.sitTicks == 0) {
            double dx = this.troo.getX() - c.x, dz = this.troo.getZ() - c.z;
            if (dx * dx + dz * dz < 0.7D * 0.7D && Math.abs(this.troo.getY() - c.y) < 1.0D) {
                this.troo.getNavigation().stop();
                this.troo.setBehaviourState(IndominusState.NEST);
                this.sitTicks = 1;
                this.troo.playAction(IndominusAction.EGG_NUDGE);
            } else if (this.ticks % 20 == 0 || this.troo.getNavigation().isDone()) {
                this.troo.getNavigation().moveTo(c.x, c.y, c.z, IndominusRex.SPEED_WALK);
            }
            return;
        }
        this.sitTicks++;
        this.troo.getNavigation().stop();
        if (this.sitTicks % 10 == 0) this.guard();
        if (this.sitTicks % 200 == 100 && !this.troo.isActionLocked()) {
            this.troo.playAction(this.troo.getRandom().nextBoolean() ? IndominusAction.EGG_NUDGE : IndominusAction.RUMBLE);
        }
    }

    /** A hiss at anything close; the bite for a creature that won't stop. Its owner's side is never warned. */
    private void guard() {
        LivingEntity nearest = null;
        double best = 6.0D * 6.0D;
        for (LivingEntity e : this.troo.level().getEntitiesOfClass(LivingEntity.class, this.troo.getBoundingBox().inflate(6.0D, 3.0D, 6.0D),
                e -> e != this.troo && e.isAlive() && !(e instanceof Troodon t && t.sameSide(this.troo)))) {
            double d = this.troo.distanceToSqr(e);
            if (d < best) {
                best = d;
                nearest = e;
            }
        }
        if (nearest == null) return;
        PetTrust.NestResponse response = PetTrust.atNest(this.troo.isTame(), this.troo.relationTo(nearest), nearest.isSpectator(),
                com.prehistoricreborn.IndominusConfig.carnivoresAttackPlayers(), this.troo.canAttack(nearest), Math.sqrt(best));
        if (response == PetTrust.NestResponse.IGNORE) return;
        this.troo.getLookControl().setLookAt(nearest, 30.0F, 30.0F);
        if (response == PetTrust.NestResponse.GREET) {
            if (this.troo.canGreet()) this.troo.greetOwner(nearest);
            return;
        }
        if (this.hissCooldown <= 0 && !this.troo.isActionLocked()) {
            this.hissCooldown = 60;
            ModLog.debug("{} hisses at {} over its clutch", ModLog.who(this.troo), ModLog.who(nearest));
            this.troo.playAction(IndominusAction.HISS);
        }
        if (response == PetTrust.NestResponse.PECK) {
            ModLog.debug("{} bites {} - too close to its clutch", ModLog.who(this.troo), ModLog.who(nearest));
            this.troo.provoke(nearest);
        }
    }

    @Override
    public void stop() {
        if (this.troo.getBehaviourState() == IndominusState.NEST) this.troo.setBehaviourState(IndominusState.IDLE);
        this.troo.setBrooding(false);
        this.troo.getNavigation().stop();
        this.cooldown = 300 + this.troo.getRandom().nextInt(300);
    }
}
