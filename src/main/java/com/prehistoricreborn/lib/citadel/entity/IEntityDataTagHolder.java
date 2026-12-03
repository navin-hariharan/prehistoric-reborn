/*
 * Adapted from Citadel by Alexthe666 - https://github.com/AlexModGuy/Citadel
 *   original file: com/github/alexthe666/citadel/server/entity/ICitadelDataEntity.java   (Citadel 2.3.3, Minecraft 1.19.3 Forge)
 *   original author(s): Alexthe666
 * Licensed under the GNU Lesser General Public License v3.0 - see the "Appendix A: GNU Lesser General Public License v3.0" section of LICENSE.md in the mod jar / repository.
 *
 * Modifications for Prehistoric Reborn (also LGPL-3.0):
 *   - relocated to package com.prehistoricreborn.lib.citadel so it can never clash with an installed Citadel
 *     (no shared class names, mod id, network channel, mixins or registries); no dependency on Citadel
 *   - ported to Minecraft 1.21.1 / NeoForge 21.1
 *   - renamed to IEntityDataTagHolder; implemented directly by our own entity (synced through SynchedEntityData),
 *     so Citadel's LivingEntity mixin and PropertiesMessage packet are not needed
 */
package com.prehistoricreborn.lib.citadel.entity;

import net.minecraft.nbt.CompoundTag;

/**
 * An entity carrying a free-form, client-synced and saved property tag.
 *
 * @author Alexthe666 (Citadel)
 */
public interface IEntityDataTagHolder {

    CompoundTag getEntityDataTag();

    void setEntityDataTag(CompoundTag nbt);
}
