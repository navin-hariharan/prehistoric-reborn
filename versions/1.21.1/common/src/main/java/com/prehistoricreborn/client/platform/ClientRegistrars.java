package com.prehistoricreborn.client.platform;

import java.util.function.Supplier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Client registrations handed to each loader's API (NeoForge / Forge client events, Fabric API registries). Method
 * names match NeoForge's events, so the common client registration code reads as before.
 */
public final class ClientRegistrars {
    private ClientRegistrars() {}

    @FunctionalInterface
    public interface LayerDefinitions {
        void registerLayerDefinition(ModelLayerLocation layer, Supplier<LayerDefinition> supplier);
    }

    public interface Renderers {
        <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider);

        //#if MC >= 12109
        //$$ <T extends BlockEntity, S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void registerBlockEntityRenderer(
        //$$         BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider);
        //#else
        <T extends BlockEntity> void registerBlockEntityRenderer(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T> provider);
        //#endif
    }

    public interface MenuScreens {
        <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(MenuType<? extends M> type, ScreenFactory<M, U> factory);
    }

    /** Makes the screen of a menu (vanilla's MenuScreens.ScreenConstructor, which is not public on every loader). */
    @FunctionalInterface
    public interface ScreenFactory<M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> {
        U create(M menu, Inventory inventory, Component title);
    }
}
