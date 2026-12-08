package com.prehistoricreborn.forge.client;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.client.CreativeTabSections;
import com.prehistoricreborn.client.DilophosaurusVenomOverlay;
import com.prehistoricreborn.client.PrehistoricClientConfig;
import com.prehistoricreborn.client.PrehistoricRebornClient;
import com.prehistoricreborn.client.SauropodThudShake;
import com.prehistoricreborn.client.lab.LabClientEvents;
import com.prehistoricreborn.client.platform.ClientRegistrars;
import com.prehistoricreborn.forge.ForgePlatformHelper;
import com.prehistoricreborn.platform.event.CommonEvents;
import net.minecraft.client.gui.screens.MenuScreens;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
//#if MC >= 12100
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
//#endif
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
//#if MC >= 12100
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
//#endif
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
//#if MC >= 12106
//$$ import net.minecraftforge.eventbus.api.bus.BusGroup;
//#else
import net.minecraftforge.eventbus.api.IEventBus;
//#endif
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.Nullable;

/** Forge client setup (only called on the client): wires Forge's client events to the common client code. */
public final class PrehistoricRebornForgeClient {
    private PrehistoricRebornForgeClient() {}

    //#if MC >= 12106
    //$$ // EventBus 7 (see PrehistoricRebornForge): XEvent.BUS, mod events through the mod's BusGroup
    //$$ public static void init(BusGroup modBus) {
    //$$     PrehistoricRebornClient.registerConfig();
    //$$     PrehistoricRebornClient.init();
    //$$     CreativeTabSections.access = new ScreenAccess();
    //$$     // 1.21.4: the machines' item model definitions name this special model type (Forge has no event for it: vanilla's
    //$$     // id map, filled while the mod is constructed - before the models load)
    //$$     net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
    //$$             com.prehistoricreborn.client.lab.LabMachineRenderer.ItemModel.ITEM_MODEL_ID,
    //$$             com.prehistoricreborn.client.lab.LabMachineRenderer.ItemModel.Unbaked.MAP_CODEC);
    //$$
    //$$     EntityRenderersEvent.RegisterLayerDefinitions.BUS.addListener(e -> PrehistoricRebornClient.registerLayers(e::registerLayerDefinition));
    //$$     EntityRenderersEvent.RegisterRenderers.BUS.addListener(e -> {
    //$$         ClientRegistrars.Renderers renderers = new ClientRegistrars.Renderers() {
    //$$             @Override
    //$$             public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
    //$$                 e.registerEntityRenderer(type, provider);
    //$$             }
    //$$
    //$$             @Override
    //$$             public <T extends BlockEntity, S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void registerBlockEntityRenderer(
    //$$                     BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
    //$$                 e.registerBlockEntityRenderer(type, provider);
    //$$             }
    //$$         };
    //$$         PrehistoricRebornClient.registerRenderers(renderers);
    //$$         LabClientEvents.registerRenderers(renderers);
    //$$     });
    //$$     FMLClientSetupEvent.getBus(modBus).addListener(e -> e.enqueueWork(() -> LabClientEvents.registerScreens(new ClientRegistrars.MenuScreens() {
    //$$         @Override
    //$$         public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(MenuType<? extends M> type,
    //$$                                                                                                   ClientRegistrars.ScreenFactory<M, U> factory) {
    //$$             MenuScreens.register(type, factory::create);
    //$$         }
    //$$     })));
    //$$     AddGuiOverlayLayersEvent.BUS.addListener(e -> e.getLayeredDraw().addAbove(ForgeLayeredDraw.PRE_SLEEP_STACK,
    //$$             DilophosaurusVenomOverlay.LAYER_ID, ForgeLayeredDraw.CAMERA_OVERLAY, DilophosaurusVenomOverlay::render));
    //$$
    //$$     ItemTooltipEvent.BUS.addListener(e -> CommonEvents.fireItemTooltip(e.getItemStack(),
    //$$             Item.TooltipContext.of(net.minecraft.client.Minecraft.getInstance().level), e.getFlags(), e.getToolTip()));
    //$$     ContainerScreenEvent.Render.Background.BUS.addListener(e -> CreativeTabSections.renderBackground(e.getContainerScreen(), e.getGuiGraphics()));
    //$$     ContainerScreenEvent.Render.Foreground.BUS.addListener(e -> CreativeTabSections.renderForeground(e.getContainerScreen(), e.getGuiGraphics(),
    //$$             e.getMouseX(), e.getMouseY()));
    //$$     RenderTooltipEvent.Pre.BUS.addListener((RenderTooltipEvent.Pre e) -> CreativeTabSections.hideTooltip(e.getItemStack()));
    //$$     ScreenEvent.MouseButtonPressed.Pre.BUS.addListener((ScreenEvent.MouseButtonPressed.Pre e) -> CreativeTabSections.mouseClicked(e.getScreen(), e.getButton()));
    //$$     ScreenEvent.KeyPressed.Pre.BUS.addListener((ScreenEvent.KeyPressed.Pre e) ->
    //$$             CreativeTabSections.keyPressed(e.getScreen(), e.getKeyCode(), e.getInfo().keycode()));
    //$$     ViewportEvent.ComputeCameraAngles.BUS.addListener(e -> {
    //$$         float[] angles = {e.getPitch(), e.getYaw(), e.getRoll()};
    //$$         if (SauropodThudShake.addShake((float) e.getPartialTick(), angles)) {
    //$$             e.setPitch(angles[0]);
    //$$             e.setYaw(angles[1]);
    //$$             e.setRoll(angles[2]);
    //$$         }
    //$$     });
    //$$ }
    //#else
    public static void init(IEventBus modBus) {
        PrehistoricRebornClient.registerConfig();
        PrehistoricRebornClient.init();
        CreativeTabSections.access = new ScreenAccess();
        // the lab machines' items are drawn by the machines' renderer (Forge asks the item: ForgePlatformHelper)
        ForgePlatformHelper.labItemExtensions = () -> new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return LabClientEvents.itemRenderer();
            }
        };

        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) -> PrehistoricRebornClient.registerLayers(e::registerLayerDefinition));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            ClientRegistrars.Renderers renderers = new ClientRegistrars.Renderers() {
                @Override
                public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                    e.registerEntityRenderer(type, provider);
                }

                @Override
                public <T extends BlockEntity> void registerBlockEntityRenderer(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T> provider) {
                    e.registerBlockEntityRenderer(type, provider);
                }
            };
            PrehistoricRebornClient.registerRenderers(renderers);
            LabClientEvents.registerRenderers(renderers);
        });
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> LabClientEvents.registerScreens(new ClientRegistrars.MenuScreens() {
            @Override
            public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(MenuType<? extends M> type,
                                                                                                      ClientRegistrars.ScreenFactory<M, U> factory) {
                MenuScreens.register(type, factory::create);
            }
        })));
        //#if MC >= 12100
        modBus.addListener((AddGuiOverlayLayersEvent e) -> e.getLayeredDraw().addAbove(ForgeLayeredDraw.PRE_SLEEP_STACK,
                DilophosaurusVenomOverlay.LAYER_ID, ForgeLayeredDraw.CAMERA_OVERLAY, DilophosaurusVenomOverlay::render));
        //#else
        //$$ // (before the layered HUD: right above the portal overlay, the last of the camera overlays, under the hotbar)
        //$$ modBus.addListener((net.minecraftforge.client.event.RegisterGuiOverlaysEvent e) -> e.registerAbove(
        //$$         net.minecraftforge.client.gui.overlay.VanillaGuiOverlay.PORTAL.id(), DilophosaurusVenomOverlay.LAYER_ID.getPath(),
        //$$         (gui, graphics, partialTick, width, height) -> DilophosaurusVenomOverlay.render(graphics, partialTick)));
        //#endif

        IEventBus bus = MinecraftForge.EVENT_BUS;
        bus.addListener((ItemTooltipEvent e) -> CommonEvents.fireItemTooltip(e.getItemStack(),
                //#if MC >= 12005
                Item.TooltipContext.of(net.minecraft.client.Minecraft.getInstance().level),
                //#else
                //$$ net.minecraft.client.Minecraft.getInstance().level,
                //#endif
                e.getFlags(), e.getToolTip()));
        bus.addListener((ContainerScreenEvent.Render.Background e) -> CreativeTabSections.renderBackground(e.getContainerScreen(), e.getGuiGraphics()));
        bus.addListener((ContainerScreenEvent.Render.Foreground e) -> CreativeTabSections.renderForeground(e.getContainerScreen(), e.getGuiGraphics(),
                e.getMouseX(), e.getMouseY()));
        bus.addListener((RenderTooltipEvent.Pre e) -> {
            if (CreativeTabSections.hideTooltip(e.getItemStack())) e.setCanceled(true);
        });
        bus.addListener((ScreenEvent.MouseButtonPressed.Pre e) -> {
            if (CreativeTabSections.mouseClicked(e.getScreen(), e.getButton())) e.setCanceled(true);
        });
        bus.addListener((ScreenEvent.KeyPressed.Pre e) -> {
            if (CreativeTabSections.keyPressed(e.getScreen(), e.getKeyCode(), e.getScanCode())) e.setCanceled(true);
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
    //#endif

    /** Forge has getters for the container screen's position and hovered slot; the rest is reflection by Mojang name. */
    private static final class ScreenAccess extends CreativeTabSections.Reflective {
        @Override
        public int guiLeft(AbstractContainerScreen<?> screen) {
            //#if MC >= 260100
            //$$ return screen.leftPos;               // (Forge 6x: no getters; opened by META-INF/accesstransformer.cfg)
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
