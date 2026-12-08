package com.prehistoricreborn.entity;

import com.prehistoricreborn.effect.ScorpiosVenom;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * A venomous quill flicked off the Scorpios rex's tail (spine strike). It flies like an arrow, sticks in what it hits
 * (you can see them stuck in you, like arrows) and injects one level of venom. Quills can't be picked up.
 */
public class ScorpiosQuill extends AbstractArrow {

    public ScorpiosQuill(EntityType<? extends ScorpiosQuill> type, Level level) {
        super(type, level);
    }

    public ScorpiosQuill(Level level, LivingEntity owner) {
        //#if MC >= 12100
        super(ModEntities.SCORPIOS_QUILL.get(), owner, level, new ItemStack(Items.ARROW), null);
        //#elseif MC >= 12005
        //$$ super(ModEntities.SCORPIOS_QUILL.get(), owner, level, new ItemStack(Items.ARROW));
        //#else
        //$$ super(ModEntities.SCORPIOS_QUILL.get(), owner, level);
        //#endif
        this.pickup = Pickup.DISALLOWED;
        this.setBaseDamage(2.5D);
    }

    @Override
    //#if MC >= 12005
    protected ItemStack getDefaultPickupItem() {
    //#else
    //$$ protected ItemStack getPickupItem() {
    //#endif
        return new ItemStack(Items.ARROW);                    // (never picked up: pickup is disallowed)
    }

    /** Never its own shooter (nor the shooter's hitbox parts). */
    @Override
    protected boolean canHitEntity(Entity target) {
        Entity owner = this.getOwner();
        if (owner != null && (target == owner || target instanceof IndominusPart part && part.getParent() == owner)) return false;
        return super.canHitEntity(target);
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        ScorpiosVenom.inject(target, this.getOwner(), 1);
    }
}
