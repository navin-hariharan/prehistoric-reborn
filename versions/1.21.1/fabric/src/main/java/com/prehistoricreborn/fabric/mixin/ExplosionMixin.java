package com.prehistoricreborn.fabric.mixin;

import com.prehistoricreborn.platform.event.CommonEvents;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** An explosion going off (CommonEvents.EXPLOSION - the Indominus hears it). NeoForge / Forge: ExplosionEvent.Detonate. */
@Mixin(Explosion.class)
public abstract class ExplosionMixin {
    @Shadow
    @Final
    private Level level;

    @Inject(method = "explode", at = @At("HEAD"))
    private void prehistoricreborn$explode(CallbackInfo ci) {
        CommonEvents.fireExplosion(this.level, (Explosion) (Object) this);
    }
}
