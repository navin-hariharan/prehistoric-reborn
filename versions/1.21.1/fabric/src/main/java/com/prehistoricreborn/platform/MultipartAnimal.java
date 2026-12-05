package com.prehistoricreborn.platform;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;

/**
 * Fabric version of the per-loader MultipartAnimal: the same as the common copy - the Fabric multipart mixins ask
 * {@link #partEntities()} directly (fabric.MultipartTracker).
 */
public abstract class MultipartAnimal extends Animal {
    protected MultipartAnimal(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    /** The body parts (never null; empty: none). */
    public abstract PartEntityBase<?>[] partEntities();
}
