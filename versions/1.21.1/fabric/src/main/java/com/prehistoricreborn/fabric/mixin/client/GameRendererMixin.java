package com.prehistoricreborn.fabric.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.prehistoricreborn.fabric.client.PrehistoricRebornFabricClient;
import net.minecraft.client.renderer.GameRenderer;
//#if MC >= 260100
//$$ import net.minecraft.client.renderer.state.level.CameraRenderState;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The camera shake's roll, added to the view-bobbing pose (see CameraMixin). */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    //#if MC >= 260100
    //$$ // (the camera render state: exact version unsure)
    //$$ @Inject(method = "bobHurt", at = @At("TAIL"))
    //$$ private void prehistoricreborn$roll(CameraRenderState cameraState, PoseStack poseStack, CallbackInfo ci) {
    //#else
    @Inject(method = "bobHurt", at = @At("TAIL"))
    private void prehistoricreborn$roll(PoseStack poseStack, float partialTick, CallbackInfo ci) {
    //#endif
        float roll = PrehistoricRebornFabricClient.cameraRoll;
        if (roll != 0.0F) poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
    }
}
