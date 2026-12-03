package com.prehistoricreborn.lab;

import com.prehistoricreborn.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/** The one menu of every lab machine: the machine's slots (laid out by {@link LabLayouts}) above the player inventory. */
public class LabMenu extends AbstractContainerMenu {
    public final MachineKind kind;
    public final BlockPos pos;
    private final ContainerData data;
    private final ContainerLevelAccess access;
    private final Block block;
    private final int machineSlots;
    private final Level level;

    /** Server side: backed by the block entity. */
    public LabMenu(int id, Inventory inventory, LabMachineBlockEntity be) {
        this(id, inventory, be.kind, be.getBlockPos(), be.items(), be.data);
    }

    /** Client side (registered as the menu type's factory): a mirror filled by the menu sync. */
    public static LabMenu client(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        MachineKind[] kinds = MachineKind.values();
        MachineKind kind = kinds[Math.max(0, Math.min(kinds.length - 1, buf.readVarInt()))];
        return new LabMenu(id, inventory, kind, pos, new ClientItems(kind, inventory.player.level()),
                new SimpleContainerData(LabMachineBlockEntity.DATA_COUNT));
    }

    private LabMenu(int id, Inventory inventory, MachineKind kind, BlockPos pos, IItemHandler handler, ContainerData data) {
        super(ModMenus.LAB_MACHINE.get(), id);
        this.kind = kind;
        this.pos = pos;
        this.data = data;
        this.level = inventory.player.level();
        this.access = ContainerLevelAccess.create(this.level, pos);
        this.block = this.level.getBlockState(pos).getBlock();
        this.machineSlots = kind.slotCount();
        for (int i = 0; i < this.machineSlots; i++) {
            this.addSlot(new MachineSlot(handler, i, kind.slotX(i), kind.slotY(i)));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, LabLayouts.INV_X + col * 18, LabLayouts.INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) this.addSlot(new Slot(inventory, col, LabLayouts.INV_X + col * 18, LabLayouts.HOTBAR_Y));
        this.addDataSlots(data);
    }

    public int progress(int lane) { return this.data.get(lane); }
    public int maxProgress() { return this.data.get(5); }
    public int temperature(int lane) { return this.data.get(6 + lane); }
    public int mode() { return this.data.get(11); }
    public int status() { return this.data.get(12); }

    /** The screen's buttons (sent by vanilla's menu-button packet): see LabMachineBlockEntity.button. */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        LabMachineBlockEntity be = this.blockEntity();
        return be != null && be.button(id);
    }

    @Nullable
    public LabMachineBlockEntity blockEntity() {
        return this.level.getBlockEntity(this.pos) instanceof LabMachineBlockEntity be ? be : null;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, this.block);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int playerStart = this.machineSlots;
        int playerEnd = playerStart + 36;
        if (index < this.machineSlots) {
            if (!this.moveItemStackTo(stack, playerStart, playerEnd, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, copy);
        } else {
            boolean moved = false;
            for (int i = 0; i < this.machineSlots && !stack.isEmpty(); i++) {
                if (this.slots.get(i).mayPlace(stack) && this.moveItemStackTo(stack, i, i + 1, false)) moved = true;
            }
            if (!moved) {
                if (index < playerStart + 27) {
                    if (!this.moveItemStackTo(stack, playerStart + 27, playerEnd, false)) return ItemStack.EMPTY;
                } else if (!this.moveItemStackTo(stack, playerStart, playerStart + 27, false)) {
                    return ItemStack.EMPTY;
                }
            }
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }

    /** A machine slot: outputs can't be placed into, everything else follows the machine's slot rules. */
    private class MachineSlot extends SlotItemHandler {
        private final int index;

        MachineSlot(IItemHandler handler, int index, int x, int y) {
            super(handler, index, x, y);
            this.index = index;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return this.isActive() && !LabMenu.this.kind.isOutput(this.index)
                    && LabMachineBlockEntity.accepts(LabMenu.this.kind, this.index, stack, LabMenu.this.level);
        }

        /** The Combinator's slots only show in Combinator mode, the Hybridizer's in Hybridizer mode (the original two screens). */
        @Override
        public boolean isActive() {
            int mode = LabMenu.this.kind.slotMode(this.index);
            return mode < 0 || mode == LabMenu.this.mode();
        }

        @Override
        public int getMaxStackSize() {
            return LabMenu.this.kind.slotRole(this.index) == LabLayouts.ROLE_LANE ? 1 : super.getMaxStackSize();
        }
    }

    /** The client's copy of the machine inventory (contents arrive through the menu sync). */
    private static class ClientItems extends ItemStackHandler {
        private final MachineKind kind;
        private final Level level;

        ClientItems(MachineKind kind, Level level) {
            super(kind.slotCount());
            this.kind = kind;
            this.level = level;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return this.kind.isOutput(slot) || LabMachineBlockEntity.accepts(this.kind, slot, stack, this.level);
        }
    }
}
