package com.prehistoricreborn.fabric.mixin;

import com.prehistoricreborn.platform.event.CommonEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Damage about to be taken can be lowered (CommonEvents.LIVING_DAMAGE): the amount after armour and enchantment
 * protection, before absorption hearts - where Forge fires LivingDamageEvent (NeoForge: LivingDamageEvent.Pre), so a
 * handler sees the same number on every loader. In actuallyHurt that is the amount stored back into the argument by
 * getDamageAfterMagicAbsorb (the same in 1.20.1, 1.21.x and 26.x). Players have their own actuallyHurt: PlayerMixin.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @ModifyVariable(method = "actuallyHurt", argsOnly = true, at = @At(value = "INVOKE_ASSIGN",
            target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float prehistoricreborn$damage(float amount, DamageSource source) {
        return CommonEvents.fireLivingDamage((LivingEntity) (Object) this, source, amount);
    }
}
