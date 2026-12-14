package com.prehistoricreborn.fabric.mixin;

import com.prehistoricreborn.platform.event.CommonEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Players' actuallyHurt (it does not call LivingEntity's): same point as LivingEntityMixin (after armour). */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @ModifyVariable(method = "actuallyHurt", argsOnly = true, at = @At(value = "INVOKE_ASSIGN",
            target = "Lnet/minecraft/world/entity/player/Player;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float prehistoricreborn$damage(float amount, DamageSource source) {
        return CommonEvents.fireLivingDamage((Player) (Object) this, source, amount);
    }
}
