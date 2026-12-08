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

    // ---- fabric.MultipartTracker's quick test: how far the parts reach from the animal (worked out once a game tick)
    /** Game time the reach below was measured at. */
    public long partReachTime = Long.MIN_VALUE;
    /** Horizontal reach of the parts' boxes from the animal's position, and their vertical extent relative to its feet. */
    public double partReach, partBelow, partAbove;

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
