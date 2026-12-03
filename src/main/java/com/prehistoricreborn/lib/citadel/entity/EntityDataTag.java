/*
 * Adapted from Citadel by Alexthe666 - https://github.com/AlexModGuy/Citadel
 *   original file: com/github/alexthe666/citadel/server/entity/CitadelEntityData.java   (Citadel 2.3.3, Minecraft 1.19.3 Forge)
 *   original author(s): Alexthe666
 * Licensed under the GNU Lesser General Public License v3.0 - see the "Appendix A: GNU Lesser General Public License v3.0" section of LICENSE.md in the mod jar / repository.
 *
 * Modifications for Prehistoric Reborn (also LGPL-3.0):
 *   - relocated to package com.prehistoricreborn.lib.citadel so it can never clash with an installed Citadel
 *     (no shared class names, mod id, network channel, mixins or registries); no dependency on Citadel
 *   - ported to Minecraft 1.21.1 / NeoForge 21.1
 *   - renamed to EntityDataTag; works with IEntityDataTagHolder; added typed float helpers
 */
package com.prehistoricreborn.lib.citadel.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/**
 * Static accessors for an entity's synced property tag ("entity properties").
 *
 * @author Alexthe666 (Citadel)
 */
public final class EntityDataTag {

    private EntityDataTag() {}

    public static CompoundTag getOrCreateTag(Entity entity) {
        CompoundTag tag = getTag(entity);
        return tag == null ? new CompoundTag() : tag;
    }

    public static CompoundTag getTag(Entity entity) {
        return entity instanceof IEntityDataTagHolder holder ? holder.getEntityDataTag() : new CompoundTag();
    }

    public static void setTag(Entity entity, CompoundTag tag) {
        if (entity instanceof IEntityDataTagHolder holder) {
            holder.setEntityDataTag(tag);
        }
    }

    /** Reads a float property, or {@code fallback} if absent. */
    public static float getFloat(Entity entity, String key, float fallback) {
        CompoundTag tag = getTag(entity);
        return tag.contains(key) ? tag.getFloat(key) : fallback;
    }

    /** Writes a float property (copy-on-write so the change is detected and synced). */
    public static void putFloat(Entity entity, String key, float value) {
        CompoundTag tag = getOrCreateTag(entity).copy();
        tag.putFloat(key, value);
        setTag(entity, tag);
    }
}
