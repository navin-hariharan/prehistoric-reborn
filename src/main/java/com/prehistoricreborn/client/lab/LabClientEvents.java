package com.prehistoricreborn.client.lab;

import com.prehistoricreborn.genetics.DinoDNA;
import com.prehistoricreborn.lab.MachineKind;
import com.prehistoricreborn.registry.ModBlockEntities;
import com.prehistoricreborn.registry.ModMenus;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

/** Client wiring of the genetics lab: screens, the moving-part renderer and its models, genetic tooltips. */
public final class LabClientEvents {

    public static void register(IEventBus modBus) {
        com.prehistoricreborn.item.lab.LabItem.shiftDown = net.minecraft.client.gui.screens.Screen::hasShiftDown;
        modBus.addListener(LabClientEvents::registerScreens);
        modBus.addListener(LabClientEvents::registerRenderers);
        modBus.addListener(LabClientEvents::registerLayers);
        modBus.addListener(LabClientEvents::registerItemRenderers);
        NeoForge.EVENT_BUS.addListener(LabClientEvents::onTooltip);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.LAB_MACHINE.get(), LabMachineScreen::new);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.LAB_MACHINE.get(), LabMachineRenderer::new);
    }

    /** Dinopark's machine models (client.lab.LabMachineModels). */
    private static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        LabMachineRenderer.SPECS.values().forEach(spec -> event.registerLayerDefinition(spec.layer(), spec.definition()));
    }

    /** The machines' items are drawn with the same models. */
    private static void registerItemRenderers(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            private LabMachineRenderer.ItemRenderer renderer;          // made on first use (the game's renderers exist by then)

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) this.renderer = new LabMachineRenderer.ItemRenderer();
                return this.renderer;
            }
        }, java.util.Arrays.stream(MachineKind.values()).map(com.prehistoricreborn.registry.ModItems::machine).toArray(net.minecraft.world.item.Item[]::new));
    }

    /** The DNA of anything carrying it (samples, discs, DNA, syringes, eggs, hatched eggs): Dinopark's tooltip. */
    private static void onTooltip(ItemTooltipEvent event) {
        DinoDNA dna = DinoDNA.of(event.getItemStack());
        if (dna == null) return;
        List<Component> lines = new java.util.ArrayList<>();
        dna.addTooltip(lines);
        event.getToolTip().addAll(Math.min(1, event.getToolTip().size()), lines);
    }

    private LabClientEvents() {}
}
