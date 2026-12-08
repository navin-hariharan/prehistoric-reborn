package com.prehistoricreborn.fabric;

import com.prehistoricreborn.platform.PartEntityBase;
import com.prehistoricreborn.platform.services.IPlatformHelper;
import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import java.util.function.Supplier;
//#if MC >= 12004
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
//#endif
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
//#if MC >= 12005
import net.minecraft.network.codec.ByteBufCodecs;
//#endif
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** The Fabric side of the platform services (META-INF/services). */
public final class FabricPlatformHelper implements IPlatformHelper {
    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public java.nio.file.Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    /** Fabric registers the entity types before the items (PrehistoricRebornFabric), so vanilla's egg works. */
    @Override
    public SpawnEggItem createSpawnEgg(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor, int highlightColor, Item.Properties properties) {
        return new SpawnEggItem(type.get(), backgroundColor, highlightColor, properties);
    }

    @Override
    public com.prehistoricreborn.item.lab.LabBlockItem createLabBlockItem(net.minecraft.world.level.block.Block block, Item.Properties properties) {
        return new com.prehistoricreborn.item.lab.LabBlockItem(block, properties);
    }

    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        return FabricItemGroup.builder();
    }

    @Override
    public void tabsBefore(CreativeModeTab.Builder builder, ResourceKey<CreativeModeTab> before) {
        // Fabric lists mod tabs after the vanilla ones (on its tab pages): no ordering to set
    }

    /** The extra data travels as raw bytes (Fabric's ExtendedScreenHandlerType with a byte-array codec). */
    @Override
    public <M extends AbstractContainerMenu> MenuType<M> createMenuType(MenuFactory<M> factory) {
        //#if MC >= 12005
        return new ExtendedScreenHandlerType<M, byte[]>((id, inventory, data) -> factory.create(id, inventory, new FriendlyByteBuf(Unpooled.wrappedBuffer(data))),
                ByteBufCodecs.BYTE_ARRAY);
        //#else
        //$$ return new ExtendedScreenHandlerType<M>(factory::create);
        //#endif
    }

    @Override
    public void openMenu(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> extraData) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        byte[] bytes;
        try {
            extraData.accept(buf);
            bytes = new byte[buf.readableBytes()];
            buf.readBytes(bytes);
        } finally {
            buf.release();
        }
        //#if MC >= 12005
        player.openMenu(new ExtendedScreenHandlerFactory<byte[]>() {
            @Override
            public byte[] getScreenOpeningData(ServerPlayer p) {
                return bytes;
            }
        //#else
        //$$ player.openMenu(new ExtendedScreenHandlerFactory() {
        //$$     @Override
        //$$     public void writeScreenOpeningData(ServerPlayer p, FriendlyByteBuf out) {
        //$$         out.writeBytes(bytes);
        //$$     }
        //#endif

            @Override
            public Component getDisplayName() {
                return provider.getDisplayName();
            }

            @Nullable
            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inventory, Player p) {
                return provider.createMenu(id, inventory, p);
            }
        });
    }

    /** Fabric has no taming event: nobody can cancel it. */
    @Override
    public boolean onAnimalTame(Animal animal, Player tamer) {
        return false;
    }

    @Override
    public CompoundTag getPersistedData(ServerPlayer player) {
        //#if MC >= 12004
        return ((AttachmentTarget) player).getAttachedOrCreate(FabricAttachments.PLAYER_PERSISTED);
        //#else
        //$$ CompoundTag all = this.getPersistentData(player);
        //$$ if (!all.contains(FabricAttachments.PLAYER_PERSISTED_KEY, net.minecraft.nbt.Tag.TAG_COMPOUND)) all.put(FabricAttachments.PLAYER_PERSISTED_KEY, new CompoundTag());
        //$$ return all.getCompound(FabricAttachments.PLAYER_PERSISTED_KEY);
        //#endif
    }

    @Override
    public void setPersistedData(ServerPlayer player, CompoundTag data) {
        //#if MC >= 12004
        ((AttachmentTarget) player).setAttached(FabricAttachments.PLAYER_PERSISTED, data);
        //#else
        //$$ this.getPersistentData(player).put(FabricAttachments.PLAYER_PERSISTED_KEY, data);
        //#endif
    }

    @Override
    public CompoundTag getPersistentData(Entity entity) {
        //#if MC >= 12004
        return ((AttachmentTarget) entity).getAttachedOrCreate(FabricAttachments.PERSISTENT_DATA);
        //#else
        //$$ return ((FabricAttachments.LegacyDataHolder) entity).prehistoricreborn$persistentData();
        //#endif
    }

    /**
     * What NeoForge / Forge answer by default: the fire block's burn odds for it (vanilla's flammable blocks, plus what
     * other mods add through Fabric API's flammable block registry, which feeds the same odds).
     */
    @Override
    public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        return Blocks.FIRE instanceof FireBlock fire && fire.getBurnOdds(state) > 0;
    }

    @Override
    public Entity partOwner(Entity entity) {
        if (entity instanceof PartEntityBase<?> part) return part.getParent();
        if (entity instanceof EnderDragonPart part) return part.parentMob;
        return entity;
    }

    @Override
    public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        return state.getSoundType();
    }
}
