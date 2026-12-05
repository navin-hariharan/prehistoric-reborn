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
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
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
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.Nullable;

/** Forge client setup (only called on the client): wires Forge's client events to the common client code. */
public final class PrehistoricRebornForgeClient {
    private PrehistoricRebornForgeClient() {}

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
        modBus.addListener((AddGuiOverlayLayersEvent e) -> e.getLayeredDraw().addAbove(ForgeLayeredDraw.PRE_SLEEP_STACK,
                DilophosaurusVenomOverlay.LAYER_ID, ForgeLayeredDraw.CAMERA_OVERLAY, DilophosaurusVenomOverlay::render));

        IEventBus bus = MinecraftForge.EVENT_BUS;
        bus.addListener((ItemTooltipEvent e) -> CommonEvents.fireItemTooltip(e.getItemStack(),
                Item.TooltipContext.of(net.minecraft.client.Minecraft.getInstance().level), e.getFlags(), e.getToolTip()));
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

    /** Forge has getters for the container screen's position and hovered slot; the rest is reflection by Mojang name. */
    private static final class ScreenAccess extends CreativeTabSections.Reflective {
        @Override
        public int guiLeft(AbstractContainerScreen<?> screen) {
            return screen.getGuiLeft();
        }

        @Override
        public int guiTop(AbstractContainerScreen<?> screen) {
            return screen.getGuiTop();
        }

        @Nullable
        @Override
        public Slot slotUnderMouse(AbstractContainerScreen<?> screen) {
            return screen.getSlotUnderMouse();
        }
    }
}
