package com.prehistoricreborn.fabric.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A creature carried in a flier's talons hangs instead of sitting (IndominusRex#shouldRiderSit). NeoForge / Forge ask
 * the vehicle's shouldRiderSit in this same spot.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Shadow
    protected EntityModel<?> model;

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;prepareMobModel(Lnet/minecraft/world/entity/Entity;FFF)V"))
    private void prehistoricreborn$riderPose(LivingEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                                             int light, CallbackInfo ci) {
        if (entity.getVehicle() instanceof IndominusRex vehicle && !vehicle.shouldRiderSit()) this.model.riding = false;
    }
}
