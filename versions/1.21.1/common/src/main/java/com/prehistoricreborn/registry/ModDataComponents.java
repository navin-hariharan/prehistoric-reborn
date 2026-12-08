//#if MC >= 12005
package com.prehistoricreborn.registry;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.genetics.DinoDNA;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import com.prehistoricreborn.platform.registry.DeferredHolder;
import com.prehistoricreborn.platform.registry.DeferredRegister;

/** Item data components of the genetics lab (persistent and synced to clients). */
public final class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, PrehistoricReborn.MODID);

    /** The DNA an item carries: species, quality, genetic code (and a hatched egg's sex). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DinoDNA>> DNA = COMPONENTS.register("dna",
            () -> DataComponentType.<DinoDNA>builder().persistent(DinoDNA.CODEC).networkSynchronized(DinoDNA.STREAM_CODEC).build());

    private ModDataComponents() {}
}
//#endif
