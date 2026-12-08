package com.prehistoricreborn.fabric.mixin.client;

import com.prehistoricreborn.client.CreativeTabSections;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The creative tab's panel and section banners (client.CreativeTabSections): drawn after the screen's background and
 * after its labels (in the translated pose) - where NeoForge / Forge fire ContainerScreenEvent.Render.Background /
 * Foreground.
 */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin {
    //#if MC >= 260100
    //$$ @Inject(method = "extractBackground", at = @At("TAIL"))
    //$$ private void prehistoricreborn$panel(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
    //$$     CreativeTabSections.renderBackground((AbstractContainerScreen<?>) (Object) this, graphics);
    //$$ }
    //$$
    //$$ @Inject(method = "extractLabels", at = @At("TAIL"))
    //#else
    @Inject(method = "renderBg", at = @At("TAIL"))
    private void prehistoricreborn$panel(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        CreativeTabSections.renderBackground((AbstractContainerScreen<?>) (Object) this, graphics);
    }

    @Inject(method = "renderLabels", at = @At("TAIL"))
    //#endif
    private void prehistoricreborn$banners(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        CreativeTabSections.renderForeground((AbstractContainerScreen<?>) (Object) this, graphics, mouseX, mouseY);
    }
}
