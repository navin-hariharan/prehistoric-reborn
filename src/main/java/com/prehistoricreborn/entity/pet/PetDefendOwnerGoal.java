package com.prehistoricreborn.entity.pet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/**
 * A tamed pet defends its owner: it goes for whatever hurts the owner, and for whatever the owner attacks (never the
 * owner's other pets, never one of its own pack, never a creeper). Each one goes through {@link SmallPetDinosaur#defend},
 * so a species can rally its pack there.
 */
public class PetDefendOwnerGoal extends Goal {
    private final SmallPetDinosaur pet;
    private int lastHurtByStamp;
    private int lastHurtStamp;

    public PetDefendOwnerGoal(SmallPetDinosaur pet) {
        this.pet = pet;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (!this.pet.isTame() || this.pet.isBaby()) return false;
        LivingEntity owner = this.pet.getOwner();
        if (owner == null || !owner.isAlive() || owner.level() != this.pet.level()) return false;
        LivingEntity by = owner.getLastHurtByMob();
        int byStamp = owner.getLastHurtByMobTimestamp();
        if (by != null && byStamp != this.lastHurtByStamp) {
            this.lastHurtByStamp = byStamp;
            if (this.valid(owner, by)) this.pet.defend(by);
        }
        LivingEntity hit = owner.getLastHurtMob();
        int hitStamp = owner.getLastHurtMobTimestamp();
        if (hit != null && hitStamp != this.lastHurtStamp) {
            this.lastHurtStamp = hitStamp;
            if (this.valid(owner, hit)) this.pet.defend(hit);
        }
        // the food chain: a monster going for its owner, that it is big enough to take on, before it strikes
        if (this.pet.getTarget() == null && (this.pet.tickCount + this.pet.getId()) % 10 == 0
                && com.prehistoricreborn.entity.ecology.FoodChain.fightHostileMobs()) {
            for (Mob m : owner.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(12.0D, 6.0D, 12.0D),
                    c -> c.isAlive() && c.getTarget() == owner && com.prehistoricreborn.entity.ecology.FoodChain.isHostileFoe(c))) {
                if (this.valid(owner, m)) {
                    this.pet.defend(m);
                    break;
                }
            }
        }
        return false;                                             // (it only hands the target over)
    }

    private boolean valid(LivingEntity owner, LivingEntity t) {
        if (t == owner || t == this.pet || !t.isAlive() || t instanceof Creeper) return false;
        if (t instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
        if (this.pet.isFriend(t)) return false;
        // never villagers, creepers, the warden or bosses - nor a monster far too big for it (FoodChain)
        if (!com.prehistoricreborn.entity.ecology.FoodChain.petMayDefendAgainst(this.pet, t)) return false;
        return this.pet.distanceToSqr(t) < 32.0D * 32.0D;
    }
}
