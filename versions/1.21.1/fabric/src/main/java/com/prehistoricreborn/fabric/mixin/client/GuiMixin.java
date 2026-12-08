package com.prehistoricreborn.fabric.mixin.client;

import com.prehistoricreborn.client.DilophosaurusVenomOverlay;
//#if MC >= 12100
import net.minecraft.client.DeltaTracker;
//#endif
//#if MC >= 260100
//$$ import net.minecraft.client.gui.Hud;
//#else
import net.minecraft.client.gui.Gui;
//#endif
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Dilophosaurus' venom splat on screen, drawn right after the camera overlays (pumpkin, powder snow, portal...) and
 * so under the crosshair and the hotbar - where NeoForge / Forge put its GUI layer (above CAMERA_OVERLAYS).
 */
//#if MC >= 260100
//$$ @Mixin(Hud.class)
//#else
@Mixin(Gui.class)
//#endif
public abstract class GuiMixin {
    //#if MC >= 260100
    //$$ // (26.x: the HUD moved from Gui to Hud and renders by extracting; exact version of the move unsure)
    //$$ @Inject(method = "extractCameraOverlays", at = @At("TAIL"))
    //$$ private void prehistoricreborn$venom(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
    //$$     DilophosaurusVenomOverlay.render(graphics, delta);
    //$$ }
    //#elseif MC >= 12100
    @Inject(method = "renderCameraOverlays", at = @At("TAIL"))
    private void prehistoricreborn$venom(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        DilophosaurusVenomOverlay.render(graphics, delta);
    }
    //#else
    //$$ // (no camera-overlay step before 1.21: drawn after the whole HUD)
    //$$ @Inject(method = "render", at = @At("TAIL"))
    //$$ private void prehistoricreborn$venom(GuiGraphics graphics, float partialTick, CallbackInfo ci) {
    //$$     DilophosaurusVenomOverlay.render(graphics, partialTick);
    //$$ }
    //#endif
}
