package com.prehistoricreborn.fabric;

import com.prehistoricreborn.PrehistoricReborn;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

/** Saved data attachments standing in for NeoForge's / Forge's entity persistent data. */
public final class FabricAttachments {
    /** Any entity's extra saved data (getPersistentData). */
    public static final AttachmentType<CompoundTag> PERSISTENT_DATA = AttachmentRegistry.<CompoundTag>builder()
            .persistent(CompoundTag.CODEC).initializer(CompoundTag::new)
            .buildAndRegister(ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "persistent_data"));
    /** A player's data that survives death (NeoForge's / Forge's "PlayerPersisted" tag). */
    public static final AttachmentType<CompoundTag> PLAYER_PERSISTED = AttachmentRegistry.<CompoundTag>builder()
            .persistent(CompoundTag.CODEC).initializer(CompoundTag::new).copyOnDeath()
            .buildAndRegister(ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "player_persisted"));

    private FabricAttachments() {}

    public static void init() {
        // (class loading registers the attachment types)
    }
}
