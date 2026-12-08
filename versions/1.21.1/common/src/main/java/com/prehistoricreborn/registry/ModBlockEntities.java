package com.prehistoricreborn.registry;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.lab.LabMachineBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.prehistoricreborn.platform.registry.DeferredHolder;
import com.prehistoricreborn.platform.registry.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, PrehistoricReborn.MODID);

    /** Shared by every genetics-lab machine (the block's MachineKind decides what it does). */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LabMachineBlockEntity>> LAB_MACHINE = BLOCK_ENTITIES.register("lab_machine",
            //#if MC >= 12102
            //$$ () -> new BlockEntityType<>(LabMachineBlockEntity::new, java.util.Set.of(ModBlocks.labMachineBlocks())));
            //#else
            () -> BlockEntityType.Builder.of(LabMachineBlockEntity::new, ModBlocks.labMachineBlocks()).build(null));
            //#endif

    private ModBlockEntities() {}
}
