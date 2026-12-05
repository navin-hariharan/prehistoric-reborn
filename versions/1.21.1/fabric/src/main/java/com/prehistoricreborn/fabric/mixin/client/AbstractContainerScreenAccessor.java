package com.prehistoricreborn.fabric.mixin.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The container screen's position and hovered slot (NeoForge / Forge have getGuiLeft / getGuiTop / getSlotUnderMouse). */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("leftPos")
    int prehistoricreborn$getLeftPos();

    @Accessor("topPos")
    int prehistoricreborn$getTopPos();

    @Accessor("hoveredSlot")
    Slot prehistoricreborn$getHoveredSlot();
}
