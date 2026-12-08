package com.prehistoricreborn.fabric;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.platform.Registrars;
import com.prehistoricreborn.platform.event.CommonEvents;
import com.prehistoricreborn.platform.registry.DeferredRegister;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
//#if MC >= 12003
import net.minecraft.core.dispenser.BlockSource;
//#else
//$$ import net.minecraft.core.BlockSource;
//#endif
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;

/** Fabric entry point: registers the common code's content and wires Fabric API events (and the mixins) to the common handlers. */
public final class PrehistoricRebornFabric implements ModInitializer {
    /** The order the registries are filled in (what is made later may need what was made earlier: items need entity types). */
    private static final List<ResourceKey<? extends Registry<?>>> ORDER = List.of(Registries.SOUND_EVENT, Registries.MOB_EFFECT,
            //#if MC >= 12005
            Registries.DATA_COMPONENT_TYPE,
            //#else
            //$$ Registries.ATTRIBUTE,
            //#endif
            Registries.BLOCK, Registries.ENTITY_TYPE, Registries.ITEM, Registries.BLOCK_ENTITY_TYPE,
            Registries.MENU, Registries.CREATIVE_MODE_TAB);

    @Override
    public void onInitialize() {
        PrehistoricReborn.registerConfig();

        PrehistoricReborn.init();
        registerContent();
        FabricAttachments.init();

        PrehistoricReborn.registerAttributes(FabricDefaultAttributeRegistry::register);
        PrehistoricReborn.registerSpawnPlacements(new Registrars.SpawnPlacementRules() {
            @SuppressWarnings({"unchecked", "rawtypes"})
            @Override
            public <T extends Entity> void register(EntityType<T> type, SpawnPlacementType placement, Heightmap.Types heightmap,
                                                    SpawnPlacements.SpawnPredicate<T> predicate) {
                SpawnPlacements.register((EntityType) type, placement, heightmap, (SpawnPlacements.SpawnPredicate) predicate);
            }
        });
        for (ResourceKey<CreativeModeTab> tab : List.of(CreativeModeTabs.TOOLS_AND_UTILITIES, CreativeModeTabs.NATURAL_BLOCKS)) {
            ItemGroupEvents.modifyEntriesEvent(tab).register(entries -> PrehistoricReborn.addCreative(tab, entries::accept));
        }
        registerSpawnEggDispensing();

        // ---- game events -> common handlers (the rest come from the mixins in fabric/mixin)
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            MultipartTracker.onLoad(entity, level);
            CommonEvents.fireEntityJoin(entity, level);
        });
        ServerEntityEvents.ENTITY_UNLOAD.register(MultipartTracker::onUnload);
        ServerLivingEntityEvents.AFTER_DEATH.register(CommonEvents::fireLivingDeath);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> CommonEvents.fireServerStopped());
        EntitySleepEvents.ALLOW_SLEEPING.register((player, pos) ->
                player instanceof ServerPlayer sp ? CommonEvents.firePlayerSleep(sp, pos, null) : null);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> CommonEvents.firePlayerLogin(handler.player));
        CommandRegistrationCallback.EVENT.register(CommonEvents::fireCommands);
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> CommonEvents.fireEntityInteract(player, level, hand, entity));
    }

    /** Puts the common DeferredRegisters' entries into the game's registries, registry by registry in ORDER. */
    private static void registerContent() {
        List<DeferredRegister<?>> all = new ArrayList<>(DeferredRegister.all());
        for (ResourceKey<? extends Registry<?>> key : ORDER) {
            for (DeferredRegister<?> register : all) if (register.getRegistryKey().equals(key)) registerInto(register);
        }
        for (DeferredRegister<?> register : all) if (!ORDER.contains(register.getRegistryKey())) registerInto(register);
    }

    @SuppressWarnings("unchecked")
    private static <T> void registerInto(DeferredRegister<T> register) {
        Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.get(register.getRegistryKey().location());
        if (registry == null) throw new IllegalStateException("No registry " + register.getRegistryKey().location());
        register.registerAll((id, value) -> Registry.register(registry, id, value));
    }

    /** Vanilla gives its own spawn eggs to dispensers at bootstrap, before mods' eggs exist: the same for the mod's eggs. */
    private static void registerSpawnEggDispensing() {
        DefaultDispenseItemBehavior spawn = new DefaultDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                //#if MC >= 12003
                Direction direction = source.state().getValue(DispenserBlock.FACING);
                net.minecraft.server.level.ServerLevel level = source.level();
                net.minecraft.core.BlockPos pos = source.pos();
                //#else
                //$$ Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
                //$$ net.minecraft.server.level.ServerLevel level = source.getLevel();
                //$$ net.minecraft.core.BlockPos pos = source.getPos();
                //#endif
                //#if MC >= 12005
                EntityType<?> type = ((SpawnEggItem) stack.getItem()).getType(stack);
                //#else
                //$$ EntityType<?> type = ((SpawnEggItem) stack.getItem()).getType(stack.getTag());
                //#endif
                try {
                    type.spawn(level, stack, null, pos.relative(direction), MobSpawnType.DISPENSER, direction != Direction.UP, false);
                } catch (Exception e) {
                    return ItemStack.EMPTY;
                }
                stack.shrink(1);
                level.gameEvent(null, GameEvent.ENTITY_PLACE, pos);
                return stack;
            }
        };
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof SpawnEggItem && BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(PrehistoricReborn.MODID)) {
                DispenserBlock.registerBehavior(item, spawn);
            }
        }
    }
}
