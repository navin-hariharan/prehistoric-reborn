package com.prehistoricreborn.neoforge;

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
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
//#if MC < 12109
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
//#endif
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;

/** The NeoForge side of the platform services (META-INF/services). */
public final class NeoForgePlatformHelper implements IPlatformHelper {
    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        //#if MC >= 260100
        //$$ return !FMLEnvironment.isProduction();
        //#else
        return !FMLEnvironment.production;
        //#endif
    }

    @Override
    public java.nio.file.Path getConfigDir() {
        return net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get();
    }

    @Override
    public SpawnEggItem createSpawnEgg(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor, int highlightColor, Item.Properties properties) {
        //#if MC >= 12109
        //$$ // 1.21.9: the type comes from the item properties (no colours; the entity types are registered first)
        //$$ return new SpawnEggItem(properties.spawnEgg(type.get()));
        //#else
        return new DeferredSpawnEggItem(type, backgroundColor, highlightColor, properties);
        //#endif
    }

    @Override
    public com.prehistoricreborn.item.lab.LabBlockItem createLabBlockItem(net.minecraft.world.level.block.Block block, Item.Properties properties) {
        return new com.prehistoricreborn.item.lab.LabBlockItem(block, properties);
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
        return IMenuTypeExtension.create((id, inventory, buf) -> factory.create(id, inventory, buf));
    }

    @Override
    public void openMenu(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> extraData) {
        player.openMenu(provider, extraData::accept);
    }

    @Override
    public boolean onAnimalTame(Animal animal, Player tamer) {
        return EventHooks.onAnimalTame(animal, tamer);
    }

    @Override
    public CompoundTag getPersistedData(ServerPlayer player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
    }

    @Override
    public void setPersistedData(ServerPlayer player, CompoundTag data) {
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, data);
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
