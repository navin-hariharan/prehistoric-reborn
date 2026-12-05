package com.prehistoricreborn.fabric.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.prehistoricreborn.fabric.client.PrehistoricRebornFabricClient;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The camera shake's roll, added to the view-bobbing pose (see CameraMixin). */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "bobHurt", at = @At("TAIL"))
    private void prehistoricreborn$roll(PoseStack poseStack, float partialTick, CallbackInfo ci) {
        float roll = PrehistoricRebornFabricClient.cameraRoll;
        if (roll != 0.0F) poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
    }
}
