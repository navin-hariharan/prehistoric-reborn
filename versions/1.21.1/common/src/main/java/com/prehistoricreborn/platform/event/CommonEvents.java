package com.prehistoricreborn.platform.event;

import com.mojang.brigadier.CommandDispatcher;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The game events the mod listens to, loader-neutral. Common code registers handlers here (from the mod's init); each
 * loader module fires them from its own events - NeoForge / Forge event bus listeners, Fabric API callbacks, and on
 * Fabric a few small mixins where Fabric API has no such event (see fabric/src/main/java/.../mixin, each one documented).
 * All handlers run on the logical side the loader event runs on; they check the side themselves, as before.
 */
public final class CommonEvents {
    private CommonEvents() {}

    /** An entity joined a level (spawned or loaded). Server side on Fabric; both sides on NeoForge / Forge. */
    public static final Hook<EntityJoin> ENTITY_JOIN = new Hook<>();
    /** A living entity died (after other mods had the chance to cancel the death). */
    public static final Hook<LivingDeath> LIVING_DEATH = new Hook<>();
    /** A rider is about to get off its vehicle: any handler returning false keeps it on. */
    public static final Hook<Dismount> DISMOUNT = new Hook<>();
    /**
     * Damage about to be taken: handlers may lower it. The amount is after armour and enchantment / potion protection,
     * before absorption hearts - the same point on every loader (NeoForge LivingDamageEvent.Pre, Forge LivingDamageEvent,
     * Fabric: LivingEntityMixin / PlayerMixin right after getDamageAfterMagicAbsorb).
     */
    public static final Hook<LivingDamage> LIVING_DAMAGE = new Hook<>();
    /** The server stopped (single player: the world was closed). */
    public static final Hook<Runnable> SERVER_STOPPED = new Hook<>();
    /** A player tries to sleep: handlers may set a problem (null = allowed). */
    public static final Hook<PlayerSleep> PLAYER_SLEEP = new Hook<>();
    /** A sound is played in a level (server side, on every loader). */
    public static final Hook<PlaySound> PLAY_SOUND = new Hook<>();
    /** An explosion is detonating. */
    public static final Hook<ExplosionDetonate> EXPLOSION = new Hook<>();
    /**
     * After an entity ticked, server side: NeoForge EntityTickEvent.Post, Fabric right after its tick (ServerLevelMixin);
     * Forge, which has no post-tick event for single entities, at the end of the level's tick for every living entity
     * that ticked in it (PrehistoricRebornForge) - after the entity's own tick on every loader.
     */
    public static final Hook<EntityTick> ENTITY_TICK = new Hook<>();
    /** A projectile hit something. */
    public static final Hook<ProjectileImpact> PROJECTILE_IMPACT = new Hook<>();
    /** A player logged in (server). */
    public static final Hook<PlayerLogin> PLAYER_LOGIN = new Hook<>();
    /** Command registration. */
    public static final Hook<CommandRegistration> COMMANDS = new Hook<>();
    /** A player right-clicks an entity: the first handler returning something other than PASS ends the interaction. */
    public static final Hook<EntityInteract> ENTITY_INTERACT = new Hook<>();
    /** Client: an item tooltip is being built. */
    public static final Hook<ItemTooltip> ITEM_TOOLTIP = new Hook<>();

    // ------------------------------------------------------------------------------------------ firing (loader glue)

    public static void fireEntityJoin(Entity entity, Level level) {
        for (EntityJoin h : ENTITY_JOIN.handlers) h.onJoin(entity, level);
    }

    public static void fireLivingDeath(LivingEntity entity, DamageSource source) {
        for (LivingDeath h : LIVING_DEATH.handlers) h.onDeath(entity, source);
    }

    /** @return false: the dismount is cancelled */
    public static boolean fireDismount(Entity rider, Entity vehicle) {
        for (Dismount h : DISMOUNT.handlers) if (!h.allowDismount(rider, vehicle)) return false;
        return true;
    }

    public static float fireLivingDamage(LivingEntity entity, DamageSource source, float amount) {
        for (LivingDamage h : LIVING_DAMAGE.handlers) amount = h.onDamage(entity, source, amount);
        return amount;
    }

    public static void fireServerStopped() {
        for (Runnable h : SERVER_STOPPED.handlers) h.run();
    }

    @Nullable
    public static Player.BedSleepingProblem firePlayerSleep(ServerPlayer player, BlockPos pos, @Nullable Player.BedSleepingProblem problem) {
        for (PlayerSleep h : PLAYER_SLEEP.handlers) problem = h.onSleep(player, pos, problem);
        return problem;
    }

    public static void firePlaySound(Level level, Vec3 pos, @Nullable Entity entity, @Nullable Holder<SoundEvent> sound, SoundSource source, float volume) {
        for (PlaySound h : PLAY_SOUND.handlers) h.onSound(level, pos, entity, sound, source, volume);
    }

    public static void fireExplosion(Level level, Explosion explosion) {
        for (ExplosionDetonate h : EXPLOSION.handlers) h.onExplosion(level, explosion);
    }

    public static void fireEntityTick(Entity entity) {
        for (EntityTick h : ENTITY_TICK.handlers) h.onTick(entity);
    }

    public static void fireProjectileImpact(Projectile projectile, HitResult hit) {
        for (ProjectileImpact h : PROJECTILE_IMPACT.handlers) h.onImpact(projectile, hit);
    }

    public static void firePlayerLogin(ServerPlayer player) {
        for (PlayerLogin h : PLAYER_LOGIN.handlers) h.onLogin(player);
    }

    public static void fireCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context, Commands.CommandSelection selection) {
        for (CommandRegistration h : COMMANDS.handlers) h.register(dispatcher, context, selection);
    }

    public static InteractionResult fireEntityInteract(Player player, Level level, InteractionHand hand, Entity target) {
        for (EntityInteract h : ENTITY_INTERACT.handlers) {
            InteractionResult r = h.onInteract(player, level, hand, target);
            if (r != InteractionResult.PASS) return r;
        }
        return InteractionResult.PASS;
    }

    public static void fireItemTooltip(ItemStack stack, Item.TooltipContext context, TooltipFlag flag, List<Component> lines) {
        for (ItemTooltip h : ITEM_TOOLTIP.handlers) h.onTooltip(stack, context, flag, lines);
    }

    // ------------------------------------------------------------------------------------------ types

    /** A list of handlers. */
    public static final class Hook<T> {
        private final List<T> handlers = new CopyOnWriteArrayList<>();

        public void register(T handler) {
            this.handlers.add(handler);
        }

        public boolean isEmpty() {
            return this.handlers.isEmpty();
        }
    }

    @FunctionalInterface public interface EntityJoin { void onJoin(Entity entity, Level level); }
    @FunctionalInterface public interface LivingDeath { void onDeath(LivingEntity entity, DamageSource source); }
    @FunctionalInterface public interface Dismount { boolean allowDismount(Entity rider, Entity vehicle); }
    @FunctionalInterface public interface LivingDamage { float onDamage(LivingEntity entity, DamageSource source, float amount); }
    @FunctionalInterface public interface PlayerSleep {
        @Nullable Player.BedSleepingProblem onSleep(ServerPlayer player, BlockPos pos, @Nullable Player.BedSleepingProblem problem);
    }
    @FunctionalInterface public interface PlaySound {
        void onSound(Level level, Vec3 pos, @Nullable Entity entity, @Nullable Holder<SoundEvent> sound, SoundSource source, float volume);
    }
    @FunctionalInterface public interface ExplosionDetonate { void onExplosion(Level level, Explosion explosion); }
    @FunctionalInterface public interface EntityTick { void onTick(Entity entity); }
    @FunctionalInterface public interface ProjectileImpact { void onImpact(Projectile projectile, HitResult hit); }
    @FunctionalInterface public interface PlayerLogin { void onLogin(ServerPlayer player); }
    @FunctionalInterface public interface CommandRegistration {
        void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context, Commands.CommandSelection selection);
    }
    @FunctionalInterface public interface EntityInteract { InteractionResult onInteract(Player player, Level level, InteractionHand hand, Entity target); }
    @FunctionalInterface public interface ItemTooltip { void onTooltip(ItemStack stack, Item.TooltipContext context, TooltipFlag flag, List<Component> lines); }
}
