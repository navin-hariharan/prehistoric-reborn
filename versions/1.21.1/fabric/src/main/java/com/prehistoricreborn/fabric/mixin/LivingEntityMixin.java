package com.prehistoricreborn.fabric.mixin;

import com.prehistoricreborn.platform.event.CommonEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Damage about to be taken can be lowered (CommonEvents.LIVING_DAMAGE). NeoForge / Forge: LivingDamageEvent (after
 * armour); here the amount is adjusted as actuallyHurt starts (before armour), which can only make the cap stricter.
 * Players have their own actuallyHurt: PlayerMixin.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), argsOnly = true)
    private float prehistoricreborn$damage(float amount, DamageSource source) {
        return CommonEvents.fireLivingDamage((LivingEntity) (Object) this, source, amount);
    }
}
