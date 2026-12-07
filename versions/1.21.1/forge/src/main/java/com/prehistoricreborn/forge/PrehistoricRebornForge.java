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
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

/** Forge entry point: registers the common code's content and wires Forge's events to the common handlers. */
@Mod(PrehistoricReborn.MODID)
public final class PrehistoricRebornForge {
    public PrehistoricRebornForge(FMLJavaModLoadingContext context) {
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
        bus.addListener((ServerStoppedEvent e) -> CommonEvents.fireServerStopped());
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
        // (Forge has no post-tick event for single entities: a living entity's tick event, which fires as its tick starts)
        bus.addListener((LivingEvent.LivingTickEvent e) -> {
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
        bus.addGenericListener(BlockEntity.class, PrehistoricRebornForge::onAttachCapabilities);

        if (FMLEnvironment.dist == Dist.CLIENT) com.prehistoricreborn.forge.client.PrehistoricRebornForgeClient.init(modBus);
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
    private static void onAttachCapabilities(AttachCapabilitiesEvent<BlockEntity> event) {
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
