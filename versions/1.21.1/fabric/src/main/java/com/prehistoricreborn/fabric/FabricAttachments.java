package com.prehistoricreborn.fabric;

import com.prehistoricreborn.PrehistoricReborn;
//#if MC >= 12004
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
//#endif
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

/**
 * Saved data attachments standing in for NeoForge's / Forge's entity persistent data. Before Fabric API's attachments
 * (Minecraft 1.20.4) the data lives in a field that mixin.EntityDataMixin adds to every entity and saves with it.
 */
public final class FabricAttachments {
    //#if MC < 12004
    //$$ /** The player's data that survives death, inside its persistent data (copied to the respawned player). */
    //$$ public static final String PLAYER_PERSISTED_KEY = "PlayerPersisted";
    //$$
    //$$ /** Implemented by every entity (mixin.EntityDataMixin). */
    //$$ public interface LegacyDataHolder {
    //$$     CompoundTag prehistoricreborn$persistentData();
    //$$ }
    //#else
    /** Any entity's extra saved data (getPersistentData). */
    public static final AttachmentType<CompoundTag> PERSISTENT_DATA = AttachmentRegistry.<CompoundTag>builder()
            .persistent(CompoundTag.CODEC).initializer(CompoundTag::new)
            .buildAndRegister(ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "persistent_data"));
    /** A player's data that survives death (NeoForge's / Forge's "PlayerPersisted" tag). */
    public static final AttachmentType<CompoundTag> PLAYER_PERSISTED = AttachmentRegistry.<CompoundTag>builder()
            .persistent(CompoundTag.CODEC).initializer(CompoundTag::new).copyOnDeath()
            .buildAndRegister(ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "player_persisted"));

    //#endif

    private FabricAttachments() {}

    public static void init() {
        // (class loading registers the attachment types)
        //#if MC < 12004
        //$$ net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
        //$$     CompoundTag old = ((LegacyDataHolder) oldPlayer).prehistoricreborn$persistentData();
        //$$     if (old.contains(PLAYER_PERSISTED_KEY)) ((LegacyDataHolder) newPlayer).prehistoricreborn$persistentData().put(PLAYER_PERSISTED_KEY, old.getCompound(PLAYER_PERSISTED_KEY).copy());
        //$$ });
        //#endif
    }
}
