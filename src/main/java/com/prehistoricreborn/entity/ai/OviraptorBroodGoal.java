package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.block.OviraptorEggBlock;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Oviraptor;
import com.prehistoricreborn.entity.pet.PetTrust;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * An Oviraptor with a clutch sits on it - for longer at night - and guards it. Anything that comes within 6 blocks
 * gets the threat display (arms and feathers fanned, a hiss); a creature that keeps coming (closer than 2.5 blocks)
 * is attacked - a player too, by a wild one ([aggression] carnivoresAttackPlayers; else players are only warned). A tamed
 * one broods only while its owner is close by, never warns its owner's side (the owner, their mount, pets and team -
 * see PetTrust): the owner can walk up and take the eggs and is greeted with a chirp; other players only get the warning.
 */
public class OviraptorBroodGoal extends Goal {
    private final Oviraptor ovi;
    private BlockPos nest;
    private int ticks;
    private int sitTicks;
    private int sitFor;
    private int cooldown = 200;

    public OviraptorBroodGoal(Oviraptor ovi) {
        this.ovi = ovi;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (this.ovi.isBaby() || this.ovi.isSitting() || this.ovi.getTarget() != null || this.ovi.getFleeFrom() != null
                || this.ovi.isRetreating() || this.ovi.isCarrying() || this.ovi.isActionLocked()) return false;
        IndominusState s = this.ovi.getBehaviourState();
        if (s != IndominusState.IDLE && s != IndominusState.REST) return false;
        if (this.ovi.getRandom().nextInt(20) != 0) return false;
        this.nest = this.findNest();
        if (this.nest == null) this.cooldown = 400 + this.ovi.getRandom().nextInt(400);  // no clutch about: look again later
        return this.nest != null && this.ownerClose();
    }

    private BlockPos findNest() {
        BlockPos known = this.ovi.getNestPos();
        if (known != null && this.isNest(known)) return known;
        BlockPos origin = this.ovi.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-8, -2, -8), origin.offset(8, 2, 8))) {
            if (this.isNest(p)) {
                BlockPos found = p.immutable();
                this.ovi.setNestPos(found);
                return found;
            }
        }
        return null;
    }

    private boolean isNest(BlockPos pos) {
        return this.ovi.level().getBlockState(pos).getBlock() instanceof OviraptorEggBlock;
    }

    /** A pet doesn't leave its owner to brood. */
    private boolean ownerClose() {
        if (!this.ovi.isTame()) return true;
        LivingEntity owner = this.ovi.getOwner();
        return owner == null || owner.distanceToSqr(Vec3.atCenterOf(this.nest)) < 12.0D * 12.0D;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.sitTicks = 0;
        boolean night = this.ovi.level().isNight();
        this.sitFor = (night ? 1600 : 500) + this.ovi.getRandom().nextInt(night ? 1200 : 600);
        ModLog.debug("{} goes to brood its clutch at {}", ModLog.who(this.ovi), this.nest.toShortString());
        this.ovi.getNavigation().moveTo(this.nest.getX() + 0.5D, this.nest.getY(), this.nest.getZ() + 0.5D, IndominusRex.SPEED_WALK);
    }

    @Override
    public boolean canContinueToUse() {
        if (this.nest == null || !this.isNest(this.nest) || this.ovi.getTarget() != null || this.ovi.isSitting()
                || this.ovi.getFleeFrom() != null || !this.ownerClose()) return false;
        if (this.sitTicks > 0) return this.ovi.getBehaviourState() == IndominusState.NEST && this.sitTicks < this.sitFor;
        return this.ticks < 400;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        this.ovi.claimState();
        Vec3 c = Vec3.atBottomCenterOf(this.nest);
        if (this.sitTicks == 0) {
            double dx = this.ovi.getX() - c.x, dz = this.ovi.getZ() - c.z;
            if (dx * dx + dz * dz < 0.6D * 0.6D && Math.abs(this.ovi.getY() - c.y) < 1.0D) {
                this.ovi.getNavigation().stop();
                this.ovi.setBehaviourState(IndominusState.NEST);
                this.sitTicks = 1;
                this.ovi.playAction(IndominusAction.EGG_NUDGE);
            } else if (this.ticks % 20 == 0 || this.ovi.getNavigation().isDone()) {
                this.ovi.getNavigation().moveTo(c.x, c.y, c.z, IndominusRex.SPEED_WALK);
            }
            return;
        }
        this.sitTicks++;
        this.ovi.getNavigation().stop();
        if (this.sitTicks % 10 == 0) this.guard();
        if (this.sitTicks % 140 == 70 && !this.ovi.isActionLocked()) {
            this.ovi.playAction(this.ovi.getRandom().nextBoolean() ? IndominusAction.EGG_NUDGE : IndominusAction.CHIRP);
        }
    }

    /**
     * Warn anything that comes close; attack a creature that won't stop (PetTrust#atNest). Its owner's side never gets
     * the display: the owner walks up, takes the eggs, and is greeted with a chirp.
     */
    private void guard() {
        LivingEntity nearest = null;
        double best = 6.0D * 6.0D;
        for (LivingEntity e : this.ovi.level().getEntitiesOfClass(LivingEntity.class, this.ovi.getBoundingBox().inflate(6.0D, 3.0D, 6.0D),
                e -> e != this.ovi && e.isAlive() && this.isIntruder(e))) {
            double d = this.ovi.distanceToSqr(e);
            if (d < best) {
                best = d;
                nearest = e;
            }
        }
        if (nearest == null) {
            this.greetOwner();
            return;
        }
        PetTrust.NestResponse response = PetTrust.atNest(this.ovi.isTame(), this.ovi.relationTo(nearest), false,
                com.prehistoricreborn.IndominusConfig.carnivoresAttackPlayers(), this.ovi.canAttack(nearest), Math.sqrt(best));
        if (response == PetTrust.NestResponse.IGNORE || response == PetTrust.NestResponse.GREET) return;
        this.ovi.getLookControl().setLookAt(nearest, 30.0F, 30.0F);
        this.ovi.turnBodyToward(nearest.getX(), nearest.getZ(), 12.0F);
        if (this.ovi.canDisplay()) {
            ModLog.debug("{} gives {} the threat display over its nest", ModLog.who(this.ovi), ModLog.who(nearest));
            this.ovi.threatDisplay();
        }
        // a creature - or (a wild one, [aggression] carnivoresAttackPlayers) a player - who keeps coming after the warning
        if (response == PetTrust.NestResponse.PECK) {
            ModLog.debug("{} attacks {} - too close to its nest", ModLog.who(this.ovi), ModLog.who(nearest));
            this.ovi.provoke(nearest);
        }
    }

    /** A tamed one's owner at the nest: a look and a chirp now and then - the friendly reaction, never the display. */
    private void greetOwner() {
        LivingEntity owner = this.ovi.isTame() ? this.ovi.getOwner() : null;
        if (owner == null || owner.level() != this.ovi.level()) return;
        double d = Math.sqrt(this.ovi.distanceToSqr(owner));
        if (PetTrust.atNest(true, PetTrust.Relation.OWNER, owner.isSpectator(), false, false, d) != PetTrust.NestResponse.GREET) return;
        this.ovi.getLookControl().setLookAt(owner, 30.0F, 30.0F);
        if (this.ovi.canGreet()) this.ovi.greetOwner(owner);
    }

    /** Who it squares up to: nothing of its own flock, nothing on its owner's side, no player in creative / spectator. */
    private boolean isIntruder(LivingEntity e) {
        if (e instanceof Oviraptor o && this.ovi.sameSide(o)) return false;
        if (this.ovi.trusts(e)) return false;                                       // the owner, their mount, pets, team
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator();
        if (e instanceof IndominusRex rex && Oviraptor.isBigPredator(rex)) return false;   // no use squaring up to those
        return e instanceof Mob && e.getBbHeight() > 0.3F;
    }

    @Override
    public void stop() {
        if (this.ovi.getBehaviourState() == IndominusState.NEST) {
            this.ovi.setBehaviourState(IndominusState.IDLE);
            this.ovi.playAction(IndominusAction.GET_UP);
        }
        this.ovi.getNavigation().stop();
        this.cooldown = 300 + this.ovi.getRandom().nextInt(500);
    }
}
