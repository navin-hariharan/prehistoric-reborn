package com.prehistoricreborn.fabric.mixin.client;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The open creative tab and the scroll position (NeoForge / Forge read them by reflection with Mojang's names). */
@Mixin(CreativeModeInventoryScreen.class)
public interface CreativeModeInventoryScreenAccessor {
    @Accessor("selectedTab")
    static CreativeModeTab prehistoricreborn$getSelectedTab() {
        throw new AssertionError();
    }

    @Accessor("scrollOffs")
    float prehistoricreborn$getScrollOffs();

    @Accessor("scrollOffs")
    void prehistoricreborn$setScrollOffs(float scroll);
}
