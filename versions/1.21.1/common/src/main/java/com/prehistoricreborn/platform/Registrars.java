package com.prehistoricreborn.platform;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Where the common code hands registrations that each loader takes in its own way (NeoForge / Forge events, Fabric
 * API registries). The method names match NeoForge's events, so the common registration code reads as before.
 */
public final class Registrars {
    private Registrars() {}

    /** Default attributes of the mod's entity types. */
    @FunctionalInterface
    public interface Attributes {
        void put(EntityType<? extends LivingEntity> type, AttributeSupplier attributes);
    }

    /** Spawn placement rules (where natural / spawner spawns may appear); they replace any earlier rule for the type. */
    public interface SpawnPlacementRules {
        <T extends Entity> void register(EntityType<T> type, SpawnPlacementType placement, Heightmap.Types heightmap,
                                         SpawnPlacements.SpawnPredicate<T> predicate);
    }
}
