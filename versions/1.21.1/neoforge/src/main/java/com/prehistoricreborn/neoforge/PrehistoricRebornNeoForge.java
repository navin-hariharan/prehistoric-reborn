package com.prehistoricreborn.neoforge;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.lab.LabMachineBlockEntity;
import com.prehistoricreborn.platform.Registrars;
import com.prehistoricreborn.platform.event.CommonEvents;
import com.prehistoricreborn.platform.registry.DeferredRegister;
import com.prehistoricreborn.registry.ModBlockEntities;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
//#if MC < 260100
import net.neoforged.neoforge.items.IItemHandler;
//#endif
import net.neoforged.neoforge.registries.RegisterEvent;

/** NeoForge entry point: registers the common code's content and wires NeoForge's events to the common handlers. */
@Mod(PrehistoricReborn.MODID)
public final class PrehistoricRebornNeoForge {
    public PrehistoricRebornNeoForge(IEventBus modBus, ModContainer container) {
        PrehistoricReborn.registerConfig();
        PrehistoricReborn.init();

        // ---- mod bus: registries, attributes, spawn rules, creative tabs, capabilities, config
        modBus.addListener(PrehistoricRebornNeoForge::onRegister);
        modBus.addListener((EntityAttributeCreationEvent e) -> PrehistoricReborn.registerAttributes(e::put));
        modBus.addListener((RegisterSpawnPlacementsEvent e) -> PrehistoricReborn.registerSpawnPlacements(new Registrars.SpawnPlacementRules() {
            @Override
            public <T extends Entity> void register(EntityType<T> type, SpawnPlacementType placement, Heightmap.Types heightmap,
                                                    SpawnPlacements.SpawnPredicate<T> predicate) {
                e.register(type, placement, heightmap, predicate, RegisterSpawnPlacementsEvent.Operation.REPLACE);
            }
        }));
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> PrehistoricReborn.addCreative(e.getTabKey(), e::accept));
        modBus.addListener(PrehistoricRebornNeoForge::onCapabilities);

        // ---- game bus -> common events (same priorities as the mod used before the multi-loader split)
        IEventBus bus = NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.LOW, false, EntityJoinLevelEvent.class, e -> CommonEvents.fireEntityJoin(e.getEntity(), e.getLevel()));
        bus.addListener(EventPriority.LOWEST, false, LivingDeathEvent.class, e -> CommonEvents.fireLivingDeath(e.getEntity(), e.getSource()));
        bus.addListener((EntityMountEvent e) -> {
            if (e.isDismounting() && !CommonEvents.fireDismount(e.getEntityMounting(), e.getEntityBeingMounted())) e.setCanceled(true);
        });
        bus.addListener((LivingDamageEvent.Pre e) -> e.setNewDamage(CommonEvents.fireLivingDamage(e.getEntity(), e.getSource(), e.getNewDamage())));
        bus.addListener((ServerStoppedEvent e) -> CommonEvents.fireServerStopped());
        bus.addListener((CanPlayerSleepEvent e) -> e.setProblem(CommonEvents.firePlayerSleep(e.getEntity(), e.getPos(), e.getProblem())));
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
        bus.addListener((EntityTickEvent.Post e) -> {
            if (!e.getEntity().level().isClientSide()) CommonEvents.fireEntityTick(e.getEntity());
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
    }

    /** Puts the common DeferredRegisters' entries into the game's registries. */
    private static void onRegister(RegisterEvent event) {
        for (DeferredRegister<?> register : DeferredRegister.all()) registerInto(event, register);
    }

    private static <T> void registerInto(RegisterEvent event, DeferredRegister<T> register) {
        if (!event.getRegistryKey().equals(register.getRegistryKey())) return;
        register.registerAll((id, value) -> event.register(register.getRegistryKey(), id, () -> value));
    }

    //#if MC >= 260100
    //$$ /**
    //$$  * Item access (hoppers, pipes) for every lab machine: NeoForge's transfer API (26.x: IItemHandler is gone) over the
    //$$  * machine's WorldlyContainer, which has the same rules as LabMachineBlockEntity.AutomationHandler - as on Fabric.
    //$$  */
    //$$ private static void onCapabilities(RegisterCapabilitiesEvent event) {
    //$$     event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.LAB_MACHINE.get(),
    //$$             net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper::new);
    //$$ }
    //#else
    /** Item access (hoppers, pipes) for every lab machine; see LabMachineBlockEntity.AutomationHandler for the rules. */
    private static void onCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.LAB_MACHINE.get(),
                (LabMachineBlockEntity be, net.minecraft.core.Direction side) -> new ItemHandlerAdapter(be.itemHandler(side)));
    }

    /** The common item handler seen as NeoForge's IItemHandler. */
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
    //#endif
}
