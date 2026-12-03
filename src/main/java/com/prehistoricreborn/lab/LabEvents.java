package com.prehistoricreborn.lab;

import com.prehistoricreborn.item.lab.EntityTool;
import com.prehistoricreborn.registry.ModBlockEntities;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.entity.PartEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Wiring of the genetics lab: item capabilities (mod bus), the syringe (game bus). */
public final class LabEvents {

    public static void register(IEventBus modBus) {
        modBus.addListener(LabEvents::registerCapabilities);
        NeoForge.EVENT_BUS.addListener(LabEvents::onEntityInteract);
    }

    /** Item access (hoppers, pipes) for every lab machine; see LabMachineBlockEntity.AutomationHandler for the rules. */
    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.LAB_MACHINE.get(), LabMachineBlockEntity::itemHandler);
    }

    /** The syringe acts before the creature's own interaction. */
    private static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof EntityTool tool)) return;
        Entity hit = event.getTarget();
        if (hit instanceof PartEntity<?> part) hit = part.getParent();          // big creatures are clicked on a body part
        if (!(hit instanceof LivingEntity target)) return;
        InteractionResult result = tool.useOnCreature(stack, event.getEntity(), target, event.getHand());
        if (result != InteractionResult.PASS) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    private LabEvents() {}
}
