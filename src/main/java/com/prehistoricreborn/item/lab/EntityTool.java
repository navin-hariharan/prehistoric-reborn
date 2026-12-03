package com.prehistoricreborn.item.lab;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * A lab item used on a creature. Called from {@code PlayerInteractEvent.EntityInteract} (LabEvents), i.e. before the
 * creature's own interaction, so tamed animals that answer every right-click (sit / follow) still get fed or scanned.
 * Return PASS to let the normal interaction happen.
 */
public interface EntityTool {
    InteractionResult useOnCreature(ItemStack stack, Player player, LivingEntity target, InteractionHand hand);
}
