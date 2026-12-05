package com.prehistoricreborn.util.items;

import net.minecraft.world.item.ItemStack;

/**
 * Slot-based item access with simulated insert / extract (the shape of NeoForge's / Forge's IItemHandler, but the mod's
 * own type so it works on every loader). The loader modules adapt it to their automation APIs (NeoForge and Forge item
 * handler capabilities); vanilla hoppers and Fabric's transfer API use the block entity's WorldlyContainer side.
 */
public interface IItemHandler {
    int getSlots();

    ItemStack getStackInSlot(int slot);

    /** @return what is left over (EMPTY: all of it went in). With simulate, nothing changes. */
    ItemStack insertItem(int slot, ItemStack stack, boolean simulate);

    /** @return what came out (EMPTY: nothing). With simulate, nothing changes. */
    ItemStack extractItem(int slot, int amount, boolean simulate);

    int getSlotLimit(int slot);

    boolean isItemValid(int slot, ItemStack stack);
}
