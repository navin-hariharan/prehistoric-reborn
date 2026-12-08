package com.prehistoricreborn.platform;

import net.minecraft.world.entity.Entity;

/**
 * Base class of the mod's body-part hitboxes (see entity.IndominusPart): one hitbox of a multipart animal, like the
 * ender dragon's parts.
 *
 * <p><b>Per-loader class.</b> This copy is the one the common code compiles against; each loader module has its own
 * {@code com.prehistoricreborn.platform.PartEntityBase} with the same API, and the loader builds compile that one
 * instead of this file (see the {@code exclude} in the loader build scripts):
 * NeoForge / Forge extend their PartEntity (so the loader's multipart support - hit detection, ids, interaction -
 * handles the parts), Fabric extends Entity and adds that support with small mixins.
 */
public abstract class PartEntityBase<T extends Entity> extends Entity {
    private final T parent;

    protected PartEntityBase(T parent) {
        super(parent.getType(), parent.level());
        this.parent = parent;
    }

    public T getParent() {
        return this.parent;
    }

    /**
     * Reserves {@code count} entity ids in a row and returns the first: a multipart animal takes its id with its parts'
     * ids right after it (parts are id+1, id+2...), like the ender dragon (MC-158205). Same as Entity.ENTITY_COUNTER.getAndAdd.
     */
    public static int reserveIds(net.minecraft.world.level.Level level, int count) {
        throw new UnsupportedOperationException("common stub: the loader module provides PartEntityBase");
    }
}
