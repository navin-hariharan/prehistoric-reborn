package com.prehistoricreborn.platform;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;

/**
 * An animal with body-part hitboxes ({@link PartEntityBase}). The mod's base creature class extends it.
 *
 * <p><b>Per-loader class</b>, like {@link PartEntityBase}: NeoForge / Forge override their isMultipartEntity / getParts
 * with {@link #partEntities()}; on Fabric the multipart mixins ask {@link #partEntities()} directly.
 */
public abstract class MultipartAnimal extends Animal {
    protected MultipartAnimal(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    /** The body parts (never null; empty: none). */
    public abstract PartEntityBase<?>[] partEntities();
}
