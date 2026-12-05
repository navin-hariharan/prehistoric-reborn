package com.prehistoricreborn.fabric.mixin.client;

import com.prehistoricreborn.client.DilophosaurusVenomOverlay;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Dilophosaurus' venom splat on screen, drawn right after the camera overlays (pumpkin, powder snow, portal...) and
 * so under the crosshair and the hotbar - where NeoForge / Forge put its GUI layer (above CAMERA_OVERLAYS).
 */
@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "renderCameraOverlays", at = @At("TAIL"))
    private void prehistoricreborn$venom(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        DilophosaurusVenomOverlay.render(graphics, delta);
    }
}
