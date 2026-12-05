package com.prehistoricreborn.platform;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.entity.PartEntity;

/** NeoForge version of the per-loader MultipartAnimal: tells NeoForge about the body parts. */
public abstract class MultipartAnimal extends Animal {
    protected MultipartAnimal(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    /** The body parts (never null; empty: none). */
    public abstract PartEntityBase<?>[] partEntities();

    @Override
    public boolean isMultipartEntity() {
        return this.partEntities().length > 0;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return this.partEntities();
    }
}
