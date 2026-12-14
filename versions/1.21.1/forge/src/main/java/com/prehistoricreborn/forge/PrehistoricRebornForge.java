package com.prehistoricreborn.forge;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.lab.LabMachineBlockEntity;
import com.prehistoricreborn.platform.Registrars;
import com.prehistoricreborn.platform.event.CommonEvents;
import com.prehistoricreborn.platform.registry.DeferredRegister;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.PlayLevelSoundEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
//#if MC >= 12106
//$$ import net.minecraftforge.eventbus.api.bus.BusGroup;
//$$ import net.minecraftforge.eventbus.api.listener.Priority;
//#else
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
//#endif
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Forge entry point: registers the common code's content and wires Forge's events to the common handlers. */
@Mod(PrehistoricReborn.MODID)
public final class PrehistoricRebornForge {
    //#if MC >= 12106
    //$$ // EventBus 7 (Forge 56+ / 1.21.6 - version unsure): one bus per event type (XEvent.BUS), the mod's events through its
    //$$ // BusGroup; a cancellable event's listener cancels it by returning true (Predicate)
    //$$ public PrehistoricRebornForge(FMLJavaModLoadingContext context) {
    //$$     BusGroup modBus = context.getModBusGroup();
    //$$     PrehistoricReborn.registerConfig();
    //$$     PrehistoricReborn.init();
    //$$
    //$$     // ---- registries, attributes, spawn rules, creative tabs
    //$$     RegisterEvent.getBus(modBus).addListener(PrehistoricRebornForge::onRegister);
    //$$     EntityAttributeCreationEvent.BUS.addListener(e -> PrehistoricReborn.registerAttributes(e::put));
    //$$     SpawnPlacementRegisterEvent.BUS.addListener(e -> PrehistoricReborn.registerSpawnPlacements(new Registrars.SpawnPlacementRules() {
    //$$         @Override
    //$$         public <T extends Entity> void register(EntityType<T> type, SpawnPlacementType placement, Heightmap.Types heightmap,
    //$$                                                 SpawnPlacements.SpawnPredicate<T> predicate) {
    //$$             e.register(type, placement, heightmap, predicate, SpawnPlacementRegisterEvent.Operation.REPLACE);
    //$$         }
    //$$     }));
    //$$     BuildCreativeModeTabContentsEvent.BUS.addListener(e -> PrehistoricReborn.addCreative(e.getTabKey(), e::accept));
    //$$
    //$$     // ---- game events -> common events
    //$$     EntityJoinLevelEvent.BUS.addListener(Priority.LOW, (EntityJoinLevelEvent e) -> CommonEvents.fireEntityJoin(e.getEntity(), e.getLevel()));
    //$$     LivingDeathEvent.BUS.addListener(Priority.LOWEST, (LivingDeathEvent e) -> CommonEvents.fireLivingDeath(e.getEntity(), e.getSource()));
    //$$     EntityMountEvent.BUS.addListener((EntityMountEvent e) -> e.isDismounting() && !CommonEvents.fireDismount(e.getEntityMounting(), e.getEntityBeingMounted()));
    //$$     LivingDamageEvent.BUS.addListener((LivingDamageEvent e) -> e.setAmount(CommonEvents.fireLivingDamage(e.getEntity(), e.getSource(), e.getAmount())));
    //$$     ServerStoppedEvent.BUS.addListener(e -> {
    //$$         TICKING.clear();
    //$$         CommonEvents.fireServerStopped();
    //$$     });
    //$$     PlayerSleepInBedEvent.BUS.addListener(e -> {
    //$$         if (!(e.getEntity() instanceof ServerPlayer player)) return;
    //$$         Player.BedSleepingProblem before = e.getResultStatus();
    //$$         Player.BedSleepingProblem after = CommonEvents.firePlayerSleep(player, e.getPos(), before);
    //$$         if (after != before) e.setResult(after);
    //$$     });
    //$$     // (sounds and entity ticks: server side only, as on Fabric)
    //$$     PlayLevelSoundEvent.AtPosition.BUS.addListener(Priority.LOWEST, e -> {
    //$$         if (!e.getLevel().isClientSide()) {
    //$$             CommonEvents.firePlaySound(e.getLevel(), e.getPosition(), null, e.getSound(), e.getSource(), e.getNewVolume());
    //$$         }
    //$$     });
    //$$     PlayLevelSoundEvent.AtEntity.BUS.addListener(Priority.LOWEST, e -> {
    //$$         if (e.getEntity() != null && !e.getLevel().isClientSide()) {
    //$$             CommonEvents.firePlaySound(e.getLevel(), e.getEntity().position(), e.getEntity(), e.getSound(), e.getSource(), e.getNewVolume());
    //$$         }
    //$$     });
    //$$     ExplosionEvent.Detonate.BUS.addListener(Priority.LOWEST, e -> CommonEvents.fireExplosion(e.getLevel(), e.getExplosion()));
    //$$     LivingEvent.LivingTickEvent.BUS.addListener((LivingEvent.LivingTickEvent e) -> noteTicking(e.getEntity()));
    //$$     TickEvent.LevelTickEvent.Post.BUS.addListener(e -> {
    //$$         if (!e.level().isClientSide()) fireTicked(e.level());
    //$$     });
    //$$     ProjectileImpactEvent.BUS.addListener(Priority.LOWEST, e -> CommonEvents.fireProjectileImpact(e.getProjectile(), e.getRayTraceResult()));
    //$$     PlayerEvent.PlayerLoggedInEvent.BUS.addListener(e -> {
    //$$         if (e.getEntity() instanceof ServerPlayer player) CommonEvents.firePlayerLogin(player);
    //$$     });
    //$$     RegisterCommandsEvent.BUS.addListener(e -> CommonEvents.fireCommands(e.getDispatcher(), e.getBuildContext(), e.getCommandSelection()));
    //$$     // (no EntityInteract on Forge 56+: the entity-specific one, which comes first)
    //$$     PlayerInteractEvent.EntityInteractSpecific.BUS.addListener((PlayerInteractEvent.EntityInteractSpecific e) -> {
    //$$         InteractionResult result = CommonEvents.fireEntityInteract(e.getEntity(), e.getLevel(), e.getHand(), e.getTarget());
    //$$         if (result == InteractionResult.PASS) return false;
    //$$         e.setCancellationResult(result);
    //$$         return true;
    //$$     });
    //$$     AttachCapabilitiesEvent.BlockEntities.BUS.addListener(PrehistoricRebornForge::onAttachCapabilities);
    //$$
    //$$     if (FMLEnvironment.dist == Dist.CLIENT) com.prehistoricreborn.forge.client.PrehistoricRebornForgeClient.init(modBus);
    //$$ }
    //#else
    //#if MC >= 12005
    public PrehistoricRebornForge(FMLJavaModLoadingContext context) {
    //#else
    //$$ // (Forge 47: the mod's constructor takes no arguments on every 47.x)
    //$$ public PrehistoricRebornForge() {
    //$$     FMLJavaModLoadingContext context = FMLJavaModLoadingContext.get();
    //#endif
        IEventBus modBus = context.getModEventBus();
        PrehistoricReborn.registerConfig();
        PrehistoricReborn.init();

        // ---- mod bus: registries, attributes, spawn rules, creative tabs, config
        modBus.addListener(PrehistoricRebornForge::onRegister);
        modBus.addListener((EntityAttributeCreationEvent e) -> PrehistoricReborn.registerAttributes(e::put));
        modBus.addListener((SpawnPlacementRegisterEvent e) -> PrehistoricReborn.registerSpawnPlacements(new Registrars.SpawnPlacementRules() {
            @Override
            public <T extends Entity> void register(EntityType<T> type, SpawnPlacementType placement, Heightmap.Types heightmap,
                                                    SpawnPlacements.SpawnPredicate<T> predicate) {
                e.register(type, placement, heightmap, predicate, SpawnPlacementRegisterEvent.Operation.REPLACE);
            }
        }));
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> PrehistoricReborn.addCreative(e.getTabKey(), e::accept));

        // ---- game bus -> common events
        IEventBus bus = MinecraftForge.EVENT_BUS;
        bus.addListener(EventPriority.LOW, false, EntityJoinLevelEvent.class, e -> CommonEvents.fireEntityJoin(e.getEntity(), e.getLevel()));
        bus.addListener(EventPriority.LOWEST, false, LivingDeathEvent.class, e -> CommonEvents.fireLivingDeath(e.getEntity(), e.getSource()));
        bus.addListener((EntityMountEvent e) -> {
            if (e.isDismounting() && !CommonEvents.fireDismount(e.getEntityMounting(), e.getEntityBeingMounted())) e.setCanceled(true);
        });
        bus.addListener((LivingDamageEvent e) -> e.setAmount(CommonEvents.fireLivingDamage(e.getEntity(), e.getSource(), e.getAmount())));
        bus.addListener((ServerStoppedEvent e) -> {
            TICKING.clear();
            CommonEvents.fireServerStopped();
        });
        bus.addListener((PlayerSleepInBedEvent e) -> {
            if (!(e.getEntity() instanceof ServerPlayer player)) return;
            Player.BedSleepingProblem before = e.getResultStatus();
            Player.BedSleepingProblem after = CommonEvents.firePlayerSleep(player, e.getPos(), before);
            if (after != before) e.setResult(after);
        });
        // (sounds and entity ticks: server side only, as on Fabric - the client fires these for every sound it plays and
        // every entity it ticks, and no common handler wants them there)
        bus.addListener(EventPriority.LOWEST, false, PlayLevelSoundEvent.AtPosition.class, e -> {
            if (!e.getLevel().isClientSide()) {
                CommonEvents.firePlaySound(e.getLevel(), e.getPosition(), null, e.getSound(), e.getSource(), e.getNewVolume());
            }
        });
        bus.addListener(EventPriority.LOWEST, false, PlayLevelSoundEvent.AtEntity.class, e -> {
            if (e.getEntity() != null && !e.getLevel().isClientSide()) {
                CommonEvents.firePlaySound(e.getLevel(), e.getEntity().position(), e.getEntity(), e.getSound(), e.getSource(), e.getNewVolume());
            }
        });
        bus.addListener(EventPriority.LOWEST, false, ExplosionEvent.Detonate.class, e -> CommonEvents.fireExplosion(e.getLevel(), e.getExplosion()));
        bus.addListener((LivingEvent.LivingTickEvent e) -> noteTicking(e.getEntity()));
        bus.addListener((TickEvent.LevelTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END && !e.level.isClientSide()) fireTicked(e.level);
        });
        bus.addListener(EventPriority.LOWEST, false, ProjectileImpactEvent.class,
                e -> CommonEvents.fireProjectileImpact(e.getProjectile(), e.getRayTraceResult()));
        bus.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer player) CommonEvents.firePlayerLogin(player);
        });
        bus.addListener((RegisterCommandsEvent e) -> CommonEvents.fireCommands(e.getDispatcher(), e.getBuildContext(), e.getCommandSelection()));
        bus.addListener((PlayerInteractEvent.EntityInteract e) -> {
            InteractionResult result = CommonEvents.fireEntityInteract(e.getEntity(), e.getLevel(), e.getHand(), e.getTarget());
            if (result != InteractionResult.PASS) {
                e.setCanceled(true);
                e.setCancellationResult(result);
            }
        });
        bus.addGenericListener(BlockEntity.class, PrehistoricRebornForge::onAttachCapabilities);

        if (FMLEnvironment.dist == Dist.CLIENT) com.prehistoricreborn.forge.client.PrehistoricRebornForgeClient.init(modBus);
    }
    //#endif

    // ---- CommonEvents.ENTITY_TICK: after the entity ticked, as on NeoForge (EntityTickEvent.Post) and Fabric (a mixin at
    // the end of the entity's tick). Forge has no post-tick event for single entities - its living tick event fires as
    // the tick starts - so the entity is noted then, and its handlers run at the end of its level's tick (after it
    // ticked, same game tick). Server thread only; a level's list is taken out whole each tick (nothing stays behind).
    private static final Map<Level, List<LivingEntity>> TICKING = new WeakHashMap<>();

    private static void noteTicking(LivingEntity entity) {
        if (!entity.level().isClientSide()) TICKING.computeIfAbsent(entity.level(), l -> new ArrayList<>()).add(entity);
    }

    private static void fireTicked(Level level) {
        List<LivingEntity> ticked = TICKING.remove(level);
        if (ticked == null) return;
        for (LivingEntity entity : ticked) {
            if (!entity.isRemoved() && entity.level() == level) CommonEvents.fireEntityTick(entity);
        }
    }

    /** Puts the common DeferredRegisters' entries into the game's registries. */
    private static void onRegister(RegisterEvent event) {
        for (DeferredRegister<?> register : DeferredRegister.all()) registerInto(event, register);
    }

    private static <T> void registerInto(RegisterEvent event, DeferredRegister<T> register) {
        if (!event.getRegistryKey().equals(register.getRegistryKey())) return;
        register.registerAll((id, value) -> event.register(register.getRegistryKey(), id, () -> value));
    }

    private static final ResourceLocation ITEMS_CAP = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "lab_items");

    /** Item access (pipes of other mods) for every lab machine; vanilla hoppers also use the machine's container side. */
    //#if MC >= 12106
    //$$ private static void onAttachCapabilities(AttachCapabilitiesEvent.BlockEntities event) {
    //#else
    private static void onAttachCapabilities(AttachCapabilitiesEvent<BlockEntity> event) {
    //#endif
        if (!(event.getObject() instanceof LabMachineBlockEntity be)) return;
        LazyOptional<IItemHandler> handler = LazyOptional.of(() -> new ItemHandlerAdapter(be.itemHandler(null)));
        event.addCapability(ITEMS_CAP, new ICapabilityProvider() {
            @Override
            public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
                return ForgeCapabilities.ITEM_HANDLER.orEmpty(capability, handler);
            }
        });
        event.addListener(handler::invalidate);              // (the machine broken or replaced: pipes let go of it)
    }

    /** The common item handler seen as Forge's IItemHandler. */
    private record ItemHandlerAdapter(com.prehistoricreborn.util.items.IItemHandler inner) implements IItemHandler {
        @Override
        public int getSlots() {
            return this.inner.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return this.inner.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return this.inner.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return this.inner.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return this.inner.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return this.inner.isItemValid(slot, stack);
        }
    }
}
