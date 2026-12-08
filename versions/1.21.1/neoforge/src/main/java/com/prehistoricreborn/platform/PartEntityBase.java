package com.prehistoricreborn.platform;

import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * NeoForge version of the per-loader PartEntityBase (the common copy in src/main/java is the API the common code
 * compiles against; the NeoForge build excludes it and compiles this one). Extends NeoForge's PartEntity, so NeoForge's
 * multipart support (hit detection, part ids, interaction packets) handles the mod's body parts.
 */
public abstract class PartEntityBase<T extends Entity> extends PartEntity<T> {
    protected PartEntityBase(T parent) {
        super(parent);
    }

    /** Reserves {@code count} consecutive entity ids and returns the first (parts follow their animal's id, MC-158205). */
    public static int reserveIds(net.minecraft.world.level.Level level, int count) {
        //#if MC >= 260200
        //$$ int first = level.getNextEntityId();                          // 26.2: the level hands out the ids (one at a time, in a row)
        //$$ for (int i = 1; i < count; i++) level.getNextEntityId();
        //$$ return first - 1;
        //#else
        return ENTITY_COUNTER.getAndAdd(count);
        //#endif
    }
}
