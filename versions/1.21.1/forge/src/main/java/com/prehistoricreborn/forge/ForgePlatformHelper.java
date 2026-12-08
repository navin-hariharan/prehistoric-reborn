package com.prehistoricreborn.forge;

import com.prehistoricreborn.item.lab.LabBlockItem;
import com.prehistoricreborn.platform.services.IPlatformHelper;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
//#if MC < 12109
import net.minecraftforge.common.ForgeSpawnEggItem;
//#endif
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

/** The Forge side of the platform services (META-INF/services). */
public final class ForgePlatformHelper implements IPlatformHelper {
    @Override
    public String getPlatformName() {
        return "Forge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        //#if MC >= 260100
        //$$ return ModList.isLoaded(modId);            // (Forge 6x: static)
        //#else
        return ModList.get().isLoaded(modId);
        //#endif
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLEnvironment.production;
    }

    @Override
    public java.nio.file.Path getConfigDir() {
        return net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get();
    }

    @Override
    public SpawnEggItem createSpawnEgg(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor, int highlightColor, Item.Properties properties) {
        //#if MC >= 12109
        //$$ // 1.21.9: the type comes from the item properties (no colours; the entity types are registered first)
        //$$ return new SpawnEggItem(properties.spawnEgg(type.get()));
        //#else
        return new ForgeSpawnEggItem(type, backgroundColor, highlightColor, properties);
        //#endif
    }

    /**
     * The lab machines' client item extensions (their custom item renderer), set by the client setup
     * (forge.client.PrehistoricRebornForgeClient) - so this class names no client-only code.
     */
    public static volatile Supplier<IClientItemExtensions> labItemExtensions;

    /** Forge draws an item with a custom renderer when the item says so in initializeClient (called on the client only). */
    @Override
    public LabBlockItem createLabBlockItem(Block block, Item.Properties properties) {
        return new LabBlockItem(block, properties) {
            @Override
            public void initializeClient(Consumer<IClientItemExtensions> consumer) {
                Supplier<IClientItemExtensions> extensions = labItemExtensions;
                if (extensions != null) consumer.accept(extensions.get());
            }
        };
    }

    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        return CreativeModeTab.builder();
    }

    @Override
    public void tabsBefore(CreativeModeTab.Builder builder, ResourceKey<CreativeModeTab> before) {
        builder.withTabsBefore(before);
    }

    @Override
    public <M extends AbstractContainerMenu> MenuType<M> createMenuType(MenuFactory<M> factory) {
        return IForgeMenuType.create(factory::create);
    }

    @Override
    public void openMenu(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> extraData) {
        //#if MC >= 12005
        player.openMenu(provider, extraData);
        //#else
        //$$ net.minecraftforge.network.NetworkHooks.openScreen(player, provider, extraData);
        //#endif
    }

    @Override
    public boolean onAnimalTame(Animal animal, Player tamer) {
        return ForgeEventFactory.onAnimalTame(animal, tamer);
    }

    @Override
    public CompoundTag getPersistedData(ServerPlayer player) {
        return player.getPersistentData().getCompound(ServerPlayer.PERSISTED_NBT_TAG);
    }

    @Override
    public void setPersistedData(ServerPlayer player, CompoundTag data) {
        player.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, data);
    }

    @Override
    public CompoundTag getPersistentData(Entity entity) {
        return entity.getPersistentData();
    }

    @Override
    public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        return state.isFlammable(level, pos, face);
    }

    @Override
    public Entity partOwner(Entity entity) {
        return entity instanceof PartEntity<?> part ? part.getParent() : entity;
    }

    @Override
    public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        return state.getSoundType(level, pos, entity);
    }
}
