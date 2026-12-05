package com.prehistoricreborn.lab;

import com.prehistoricreborn.item.lab.EntityTool;
import com.prehistoricreborn.platform.Services;
import com.prehistoricreborn.platform.event.CommonEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Wiring of the genetics lab: the syringe (game events). The machines' item access for pipes is registered by each
 * loader module (NeoForge / Forge item handler capability, see LabMachineBlockEntity#itemHandler); vanilla hoppers and
 * Fabric's transfer API use the block entity's WorldlyContainer side.
 */
public final class LabEvents {
    public static void register() {
        CommonEvents.ENTITY_INTERACT.register(LabEvents::onEntityInteract);
    }

    /** The syringe acts before the creature's own interaction. */
    private static InteractionResult onEntityInteract(Player player, Level level, InteractionHand hand, Entity target) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof EntityTool tool)) return InteractionResult.PASS;
        Entity hit = Services.PLATFORM.partOwner(target);                    // big creatures are clicked on a body part
        if (!(hit instanceof LivingEntity living)) return InteractionResult.PASS;
        return tool.useOnCreature(stack, player, living, hand);
    }

    private LabEvents() {}
}
