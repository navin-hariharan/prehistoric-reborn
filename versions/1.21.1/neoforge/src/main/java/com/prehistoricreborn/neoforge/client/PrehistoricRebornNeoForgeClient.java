package com.prehistoricreborn.neoforge.client;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.client.CreativeTabSections;
import com.prehistoricreborn.client.DilophosaurusVenomOverlay;
import com.prehistoricreborn.client.PrehistoricClientConfig;
import com.prehistoricreborn.client.PrehistoricRebornClient;
import com.prehistoricreborn.client.SauropodThudShake;
import com.prehistoricreborn.client.lab.LabClientEvents;
import com.prehistoricreborn.client.platform.ClientRegistrars;
import com.prehistoricreborn.platform.event.CommonEvents;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
//#if MC < 12104
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
//#endif
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
//#if MC < 260100
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
//#endif
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.jetbrains.annotations.Nullable;

/** NeoForge client entry point (never loaded on dedicated servers): wires NeoForge's client events to the common client code. */
@Mod(value = PrehistoricReborn.MODID, dist = Dist.CLIENT)
public final class PrehistoricRebornNeoForgeClient {
    public PrehistoricRebornNeoForgeClient(IEventBus modBus, ModContainer container) {
        PrehistoricRebornClient.registerConfig();   // visual-only settings (the venom splat)
        PrehistoricRebornClient.init();
        CreativeTabSections.access = new ScreenAccess();

        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) -> PrehistoricRebornClient.registerLayers(e::registerLayerDefinition));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            ClientRegistrars.Renderers renderers = new ClientRegistrars.Renderers() {
                @Override
                public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                    e.registerEntityRenderer(type, provider);
                }

                @Override
                //#if MC >= 12109
                //$$ public <T extends BlockEntity, S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void registerBlockEntityRenderer(
                //$$         BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
                //#else
                public <T extends BlockEntity> void registerBlockEntityRenderer(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T> provider) {
                //#endif
                    e.registerBlockEntityRenderer(type, provider);
                }
            };
            PrehistoricRebornClient.registerRenderers(renderers);
            LabClientEvents.registerRenderers(renderers);
        });
        modBus.addListener((RegisterMenuScreensEvent e) -> LabClientEvents.registerScreens(new ClientRegistrars.MenuScreens() {
            @Override
            public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(MenuType<? extends M> type,
                                                                                                      ClientRegistrars.ScreenFactory<M, U> factory) {
                e.register(type, factory::create);
            }
        }));
        //#if MC >= 12104
        //$$ // 1.21.4: the machines' item model definitions name this special model type
        //$$ modBus.addListener((net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent e) -> e.register(
        //$$         com.prehistoricreborn.client.lab.LabMachineRenderer.ItemModel.ITEM_MODEL_ID,
        //$$         com.prehistoricreborn.client.lab.LabMachineRenderer.ItemModel.Unbaked.MAP_CODEC));
        //#else
        modBus.addListener((RegisterClientExtensionsEvent e) -> e.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return LabClientEvents.itemRenderer();
            }
        }, LabClientEvents.machineItems()));
        //#endif
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, DilophosaurusVenomOverlay.LAYER_ID,
                DilophosaurusVenomOverlay::render));

        IEventBus bus = NeoForge.EVENT_BUS;
        bus.addListener((ItemTooltipEvent e) -> CommonEvents.fireItemTooltip(e.getItemStack(), e.getContext(), e.getFlags(), e.getToolTip()));
        //#if MC >= 260100
        //$$ // (26.x: the screen events of every screen; after the background, and after a container screen's contents)
        //$$ bus.addListener((ScreenEvent.Render.Background e) -> {
        //$$     if (e.getScreen() instanceof AbstractContainerScreen<?> screen) CreativeTabSections.renderBackground(screen, e.getGuiGraphics());
        //$$ });
        //$$ bus.addListener((ScreenEvent.Render.Foreground e) -> {
        //$$     if (e.getScreen() instanceof AbstractContainerScreen<?> screen) {
        //$$         CreativeTabSections.renderForeground(screen, e.getGuiGraphics(), e.getMouseX(), e.getMouseY());
        //$$     }
        //$$ });
        //#else
        bus.addListener((ContainerScreenEvent.Render.Background e) -> CreativeTabSections.renderBackground(e.getContainerScreen(), e.getGuiGraphics()));
        bus.addListener((ContainerScreenEvent.Render.Foreground e) -> CreativeTabSections.renderForeground(e.getContainerScreen(), e.getGuiGraphics(),
                e.getMouseX(), e.getMouseY()));
        //#endif
        bus.addListener((RenderTooltipEvent.Pre e) -> {
            if (CreativeTabSections.hideTooltip(e.getItemStack())) e.setCanceled(true);
        });
        bus.addListener((ScreenEvent.MouseButtonPressed.Pre e) -> {
            if (CreativeTabSections.mouseClicked(e.getScreen(), e.getButton())) e.setCanceled(true);
        });
        bus.addListener((ScreenEvent.KeyPressed.Pre e) -> {
            //#if MC >= 12109
            //$$ if (CreativeTabSections.keyPressed(e.getScreen(), e.getKey(), e.getKeycode())) e.setCanceled(true);
            //#else
            if (CreativeTabSections.keyPressed(e.getScreen(), e.getKeyCode(), e.getScanCode())) e.setCanceled(true);
            //#endif
        });
        bus.addListener((ViewportEvent.ComputeCameraAngles e) -> {
            float[] angles = {e.getPitch(), e.getYaw(), e.getRoll()};
            if (SauropodThudShake.addShake((float) e.getPartialTick(), angles)) {
                e.setPitch(angles[0]);
                e.setYaw(angles[1]);
                e.setRoll(angles[2]);
            }
        });
    }

    /** NeoForge has getters for the container screen's position and hovered slot; the rest is reflection by Mojang name. */
    private static final class ScreenAccess extends CreativeTabSections.Reflective {
        @Override
        public int guiLeft(AbstractContainerScreen<?> screen) {
            //#if MC >= 260100
            //$$ return screen.leftPos;               // (26.x: no getters; opened by META-INF/accesstransformer.cfg)
            //#else
            return screen.getGuiLeft();
            //#endif
        }

        @Override
        public int guiTop(AbstractContainerScreen<?> screen) {
            //#if MC >= 260100
            //$$ return screen.topPos;
            //#else
            return screen.getGuiTop();
            //#endif
        }

        @Nullable
        @Override
        public Slot slotUnderMouse(AbstractContainerScreen<?> screen) {
            //#if MC >= 260100
            //$$ return screen.hoveredSlot;
            //#else
            return screen.getSlotUnderMouse();
            //#endif
        }
    }
}
