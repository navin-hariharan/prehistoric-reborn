package com.prehistoricreborn.fabric.mixin;

import com.prehistoricreborn.fabric.MultipartTracker;
import com.prehistoricreborn.platform.event.CommonEvents;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Server level hooks Fabric API has no event for:
 * <ul>
 *   <li>every sound the server plays (CommonEvents.PLAY_SOUND - the Indominus' hearing; NeoForge / Forge: PlayLevelSoundEvent);</li>
 *   <li>after each entity tick (CommonEvents.ENTITY_TICK - the food chain; NeoForge: EntityTickEvent.Post);</li>
 *   <li>body parts by id, so hitting / using a part reaches the animal (NeoForge / Forge: their PartEntity support).</li>
 * </ul>
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "playSeededSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V",
            at = @At("HEAD"))
    private void prehistoricreborn$soundAt(@Nullable Player player, double x, double y, double z, Holder<SoundEvent> sound, SoundSource source,
                                           float volume, float pitch, long seed, CallbackInfo ci) {
        CommonEvents.firePlaySound((ServerLevel) (Object) this, new Vec3(x, y, z), null, sound, source, volume);
    }

    @Inject(method = "playSeededSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V",
            at = @At("HEAD"))
    private void prehistoricreborn$soundFrom(@Nullable Player player, Entity entity, Holder<SoundEvent> sound, SoundSource source,
                                             float volume, float pitch, long seed, CallbackInfo ci) {
        CommonEvents.firePlaySound((ServerLevel) (Object) this, entity.position(), entity, sound, source, volume);
    }

    @Inject(method = "tickNonPassenger", at = @At("TAIL"))
    private void prehistoricreborn$ticked(Entity entity, CallbackInfo ci) {
        if (!entity.isRemoved()) CommonEvents.fireEntityTick(entity);
    }

    @Inject(method = "tickPassenger", at = @At("TAIL"))
    private void prehistoricreborn$passengerTicked(Entity vehicle, Entity passenger, CallbackInfo ci) {
        if (!passenger.isRemoved()) CommonEvents.fireEntityTick(passenger);
    }

    @Inject(method = "getEntityOrPart", at = @At("RETURN"), cancellable = true)
    private void prehistoricreborn$bodyPart(int id, CallbackInfoReturnable<Entity> cir) {
        if (cir.getReturnValue() == null) {
            Entity part = MultipartTracker.findPart((ServerLevel) (Object) this, id);
            if (part != null) cir.setReturnValue(part);
        }
    }
}
