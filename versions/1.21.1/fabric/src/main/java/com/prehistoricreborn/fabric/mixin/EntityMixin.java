package com.prehistoricreborn.fabric.mixin;

import com.prehistoricreborn.platform.event.CommonEvents;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dismounting can be refused (CommonEvents.DISMOUNT: a flying mount's rider can't sneak off mid-air, a snatched player
 * struggles instead of dropping). NeoForge / Forge: their cancellable EntityMountEvent, fired at the same place.
 */
@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow
    @Nullable
    private Entity vehicle;

    @Inject(method = "removeVehicle", at = @At("HEAD"), cancellable = true)
    private void prehistoricreborn$allowDismount(CallbackInfo ci) {
        if (this.vehicle != null && !CommonEvents.fireDismount((Entity) (Object) this, this.vehicle)) ci.cancel();
    }
}
