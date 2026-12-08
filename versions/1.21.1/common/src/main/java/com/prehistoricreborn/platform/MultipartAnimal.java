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

    //#if MC >= 12106
    //$$ // Minecraft 1.21.6+ saves through ValueOutput / ValueInput: the mod's animals keep saving into a CompoundTag
    //$$ // (1.21.1's addAdditionalSaveData / readAdditionalSaveData below, which they override), stored flat (NbtCompat).
    //$$ @Override
    //$$ protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
    //$$     super.addAdditionalSaveData(output);
    //$$     net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
    //$$     this.addAdditionalSaveData(tag);
    //$$     com.prehistoricreborn.platform.version.NbtCompat.store(output, tag);
    //$$ }
    //$$
    //$$ @Override
    //$$ protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
    //$$     super.readAdditionalSaveData(input);
    //$$     this.readAdditionalSaveData(com.prehistoricreborn.platform.version.NbtCompat.read(input));
    //$$ }
    //$$
    //$$ public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {}
    //$$
    //$$ public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {}
    //#endif
}
