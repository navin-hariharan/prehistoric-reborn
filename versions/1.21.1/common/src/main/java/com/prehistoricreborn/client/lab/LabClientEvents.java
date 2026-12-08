package com.prehistoricreborn.client.lab;

import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import com.prehistoricreborn.platform.event.CommonEvents;
import com.prehistoricreborn.client.platform.ClientRegistrars;
import com.prehistoricreborn.genetics.DinoDNA;
import com.prehistoricreborn.lab.MachineKind;
import com.prehistoricreborn.registry.ModBlockEntities;
import com.prehistoricreborn.registry.ModMenus;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Client wiring of the genetics lab: screens, the moving-part renderer and its models, genetic tooltips. */
public final class LabClientEvents {
    public static void init() {
        com.prehistoricreborn.item.lab.LabItem.shiftDown = net.minecraft.client.gui.screens.Screen::hasShiftDown;
        CommonEvents.ITEM_TOOLTIP.register(LabClientEvents::onTooltip);
    }

    public static void registerScreens(ClientRegistrars.MenuScreens event) {
        event.register(ModMenus.LAB_MACHINE.get(), LabMachineScreen::new);
    }

    public static void registerRenderers(ClientRegistrars.Renderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.LAB_MACHINE.get(), LabMachineRenderer::new);
    }

    /** The machines' items are drawn with the same models: the loaders hook this renderer to these items. */
    public static net.minecraft.world.item.Item[] machineItems() {
        return java.util.Arrays.stream(MachineKind.values()).map(com.prehistoricreborn.registry.ModItems::machine).toArray(net.minecraft.world.item.Item[]::new);
    }

    //#if MC < 12104
    private static LabMachineRenderer.ItemRenderer itemRenderer;

    /** The machines' item renderer, made on first use (the game's renderers exist by then). */
    public static net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer itemRenderer() {
        if (itemRenderer == null) itemRenderer = new LabMachineRenderer.ItemRenderer();
        return itemRenderer;
    }
    //#endif

    /** The DNA of anything carrying it (samples, discs, DNA, syringes, eggs, hatched eggs): the DNA tooltip. */
    private static void onTooltip(ItemStack stack, Item.TooltipContext context, TooltipFlag flag, List<Component> tooltip) {
        DinoDNA dna = DinoDNA.of(stack);
        if (dna == null) return;
        List<Component> lines = new java.util.ArrayList<>();
        dna.addTooltip(lines);
        tooltip.addAll(Math.min(1, tooltip.size()), lines);
    }

    private LabClientEvents() {}
}
