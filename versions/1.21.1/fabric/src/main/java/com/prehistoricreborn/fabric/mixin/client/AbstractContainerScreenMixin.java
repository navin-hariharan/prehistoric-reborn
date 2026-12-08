package com.prehistoricreborn.fabric.mixin.client;

import com.prehistoricreborn.client.CreativeTabSections;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No tooltip over the creative tab's section markers (NeoForge / Forge: RenderTooltipEvent.Pre cancelled). */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Shadow
    @Nullable
    protected Slot hoveredSlot;

    //#if MC >= 260100
    //$$ @Inject(method = "extractTooltip", at = @At("HEAD"), cancellable = true)
    //#else
    @Inject(method = "renderTooltip", at = @At("HEAD"), cancellable = true)
    //#endif
    private void prehistoricreborn$noMarkerTooltip(GuiGraphics graphics, int x, int y, CallbackInfo ci) {
        if (this.hoveredSlot != null && this.hoveredSlot.hasItem() && CreativeTabSections.hideTooltip(this.hoveredSlot.getItem())) ci.cancel();
    }
}
