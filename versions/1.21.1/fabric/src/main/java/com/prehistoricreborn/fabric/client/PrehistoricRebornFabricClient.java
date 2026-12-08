package com.prehistoricreborn.fabric.client;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.client.CreativeTabSections;
import com.prehistoricreborn.client.PrehistoricClientConfig;
import com.prehistoricreborn.client.PrehistoricRebornClient;
import com.prehistoricreborn.client.lab.LabClientEvents;
import com.prehistoricreborn.client.platform.ClientRegistrars;
import com.prehistoricreborn.fabric.MultipartTracker;
import com.prehistoricreborn.fabric.mixin.client.AbstractContainerScreenAccessor;
import com.prehistoricreborn.fabric.mixin.client.CreativeModeInventoryScreenAccessor;
import com.prehistoricreborn.platform.event.CommonEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
//#if MC < 12104
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
//#endif
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

/** Fabric client entry point: wires Fabric API's client registries and events (and the client mixins) to the common client code. */
public final class PrehistoricRebornFabricClient implements ClientModInitializer {
    /** This frame's camera-shake roll (set by CameraMixin, applied by GameRendererMixin). */
    public static float cameraRoll;

    @Override
    public void onInitializeClient() {
        PrehistoricRebornClient.registerConfig();
        PrehistoricRebornClient.init();
        CreativeTabSections.access = new ScreenAccess();

        PrehistoricRebornClient.registerLayers((layer, supplier) -> EntityModelLayerRegistry.registerModelLayer(layer, supplier::get));
        ClientRegistrars.Renderers renderers = new ClientRegistrars.Renderers() {
            @Override
            public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                EntityRendererRegistry.register(type, provider);
            }

            @Override
            //#if MC >= 12109
            //$$ public <T extends BlockEntity, S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void registerBlockEntityRenderer(
            //$$         BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
            //#else
            public <T extends BlockEntity> void registerBlockEntityRenderer(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T> provider) {
            //#endif
                BlockEntityRenderers.register(type, provider);
            }
        };
        PrehistoricRebornClient.registerRenderers(renderers);
        LabClientEvents.registerRenderers(renderers);
        LabClientEvents.registerScreens(new ClientRegistrars.MenuScreens() {
            @Override
            public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(MenuType<? extends M> type,
                                                                                                      ClientRegistrars.ScreenFactory<M, U> factory) {
                MenuScreens.register(type, factory::create);
            }
        });
        //#if MC < 12104
        for (Item item : LabClientEvents.machineItems()) {
            BuiltinItemRendererRegistry.INSTANCE.register(item, (stack, context, pose, buffers, light, overlay) ->
                    LabClientEvents.itemRenderer().renderByItem(stack, context, pose, buffers, light, overlay));
        }
        //#else
        //$$ // 1.21.4: the machines' item model definitions name this special model type (before the models load)
        //$$ net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
        //$$         com.prehistoricreborn.client.lab.LabMachineRenderer.ItemModel.ITEM_MODEL_ID,
        //$$         com.prehistoricreborn.client.lab.LabMachineRenderer.ItemModel.Unbaked.MAP_CODEC);
        //#endif
        //#if MC >= 12005
        ItemTooltipCallback.EVENT.register(CommonEvents::fireItemTooltip);
        //#else
        //$$ ItemTooltipCallback.EVENT.register((stack, flag, lines) -> CommonEvents.fireItemTooltip(stack, net.minecraft.client.Minecraft.getInstance().level, flag, lines));
        //#endif
        ScreenEvents.BEFORE_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof CreativeModeInventoryScreen)) return;
            ScreenMouseEvents.allowMouseClick(screen).register((s, x, y, button) -> !CreativeTabSections.mouseClicked(s, button));
            ScreenKeyboardEvents.allowKeyPress(screen).register((s, key, scan, modifiers) -> !CreativeTabSections.keyPressed(s, key, scan));
        });
        ClientEntityEvents.ENTITY_LOAD.register(MultipartTracker::onLoad);
        ClientEntityEvents.ENTITY_UNLOAD.register(MultipartTracker::onUnload);
    }

    /** The creative screen's private state through accessor mixins (Fabric runs with other names than Mojang's). */
    private static final class ScreenAccess implements CreativeTabSections.ScreenAccess {
        @Override
        public int guiLeft(AbstractContainerScreen<?> screen) {
            return ((AbstractContainerScreenAccessor) screen).prehistoricreborn$getLeftPos();
        }

        @Override
        public int guiTop(AbstractContainerScreen<?> screen) {
            return ((AbstractContainerScreenAccessor) screen).prehistoricreborn$getTopPos();
        }

        @Nullable
        @Override
        public Slot slotUnderMouse(AbstractContainerScreen<?> screen) {
            return ((AbstractContainerScreenAccessor) screen).prehistoricreborn$getHoveredSlot();
        }

        @Nullable
        @Override
        public CreativeModeTab selectedTab() {
            return CreativeModeInventoryScreenAccessor.prehistoricreborn$getSelectedTab();
        }

        @Override
        public float getScroll(CreativeModeInventoryScreen screen) {
            return ((CreativeModeInventoryScreenAccessor) screen).prehistoricreborn$getScrollOffs();
        }

        @Override
        public void setScroll(CreativeModeInventoryScreen screen, float scroll) {
            ((CreativeModeInventoryScreenAccessor) screen).prehistoricreborn$setScrollOffs(scroll);
            screen.getMenu().scrollTo(scroll);
        }
    }
}
