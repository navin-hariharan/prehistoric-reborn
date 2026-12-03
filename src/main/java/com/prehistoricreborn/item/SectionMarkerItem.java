package com.prehistoricreborn.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Invisible layout marker for the Prehistoric Reborn creative tab: a row of section-header markers (drawn over as a
 * banner by the client) or a spacer that ends a section's last row. Never meant to be held: the client blocks taking
 * it, and if one ever ends up in an inventory it removes itself.
 */
public class SectionMarkerItem extends Item {
    public SectionMarkerItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (entity instanceof Player) stack.setCount(0);
    }
}
