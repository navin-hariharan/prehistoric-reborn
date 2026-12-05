package com.prehistoricreborn.platform.services;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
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
import org.jetbrains.annotations.Nullable;

/** What differs between NeoForge, Fabric and Forge, as seen from the common code. One implementation per loader. */
public interface IPlatformHelper {
    /** "NeoForge", "Fabric" or "Forge". */
    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    /** The game's config folder (config/). */
    java.nio.file.Path getConfigDir();

    /** A spawn egg whose entity type may not be registered yet when the item is made. */
    SpawnEggItem createSpawnEgg(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor, int highlightColor, Item.Properties properties);

    /** A lab machine's block item (Forge hooks the machines' item renderer in through the item; the others register it). */
    com.prehistoricreborn.item.lab.LabBlockItem createLabBlockItem(net.minecraft.world.level.block.Block block, Item.Properties properties);

    /** A builder for the mod's own creative tab (vanilla's builder needs a row and column on Fabric). */
    CreativeModeTab.Builder creativeTabBuilder();

    /** Places the tab after the given one where the loader supports ordering (NeoForge, Forge); no-op on Fabric. */
    void tabsBefore(CreativeModeTab.Builder builder, ResourceKey<CreativeModeTab> before);

    /** A menu type whose client-side menu is made from extra data the server sends when it opens the menu. */
    <M extends AbstractContainerMenu> MenuType<M> createMenuType(MenuFactory<M> factory);

    /** Opens a menu made with {@link #createMenuType}, writing its extra data. */
    void openMenu(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> extraData);

    /** The loader's taming event (NeoForge / Forge AnimalTameEvent): true = another mod cancelled the taming. */
    boolean onAnimalTame(Animal animal, Player tamer);

    /** The player's persisted data (kept through death), for small mod flags. Changes are kept with {@link #setPersistedData}. */
    CompoundTag getPersistedData(ServerPlayer player);

    void setPersistedData(ServerPlayer player, CompoundTag data);

    /** An entity's extra saved data (NeoForge / Forge: getPersistentData(); Fabric: a saved data attachment). Mutable. */
    CompoundTag getPersistentData(Entity entity);

    /** Can fire spread to / burn this block from this side? (NeoForge / Forge: per-block hook; Fabric: vanilla's lava-ignitable flag.) */
    boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction face);

    /** A body part of a multipart entity (this mod's or another mod's / the ender dragon's) -> the whole entity. */
    Entity partOwner(Entity entity);

    /** The sound type of a block where it is (NeoForge / Forge let modded blocks vary it by position; Fabric: vanilla's). */
    SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity);

    @FunctionalInterface
    interface MenuFactory<M extends AbstractContainerMenu> {
        M create(int containerId, Inventory inventory, FriendlyByteBuf extraData);
    }
}
