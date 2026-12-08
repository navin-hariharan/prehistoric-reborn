package com.prehistoricreborn.item;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.Indoraptor;
import com.prehistoricreborn.registry.ModSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import com.prehistoricreborn.platform.Services;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The Targeting Laser (Jurassic World: Fallen Kingdom): a laser sight and the acoustic signal Wu trained the
 * Indoraptor to answer. Hold use and aim: every Indoraptor within 64 blocks hears the signal - it ROARS, then stands and
 * watches the red dot while you pick the target. Keep the dot on something (any creature, or a boat, a minecart, an
 * armour stand...): the unit beeps faster as it locks on, and after a second on target it sends the signal - the
 * Indoraptors CHARGE it and attack. They leave the one holding the laser alone while it is in use and while they are
 * on the job (and for a few seconds after) - then they are hunters again. The Atrociraptors imprinted on the one aiming
 * it (Jurassic World Dominion) watch the dot too, and hunt down whatever creature it locks onto (see Atrociraptor).
 */
public class TargetingLaserItem extends Item {
    private static final double RANGE = 64.0D;
    private static final int LOCK_TICKS = 20;
    private static final DustParticleOptions DOT = new DustParticleOptions(new Vector3f(1.0F, 0.06F, 0.04F), 0.9F);
    private static final DustParticleOptions BEAM = new DustParticleOptions(new Vector3f(1.0F, 0.1F, 0.06F), 0.35F);
    /** Per player: what the dot is on and for how long (server side). */
    private static final Map<Player, Lock> LOCKS = new WeakHashMap<>();

    private static final class Lock {
        Entity target;
        int ticks;
    }

    public TargetingLaserItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) LOCKS.remove(player);       // (a fresh aim: a use that ended without release left its lock)
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;                                    // aimed like a rifle sight
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remainingUseDuration) {
        if (!(level instanceof ServerLevel server) || !(user instanceof Player player)) return;
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = eye.add(look.scale(RANGE));
        BlockHitResult block = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 stop = block.getType() == HitResult.Type.MISS ? end : block.getLocation();
        AABB sweep = player.getBoundingBox().expandTowards(look.scale(RANGE)).inflate(1.0D);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, stop, sweep,
                e -> !e.isSpectator() && e.isPickable() && e != player, eye.distanceToSqr(stop));
        Vec3 dot = stop;
        Entity target = null;
        if (hit != null) {
            Entity e = hit.getEntity();
            e = Services.PLATFORM.partOwner(e);
            if (e != player) {
                target = e;
                dot = hit.getLocation();
            }
        }
        // the red dot (everyone sees it) and a faint beam now and then
        server.sendParticles(DOT, dot.x, dot.y, dot.z, 2, 0.02D, 0.02D, 0.02D, 0.0D);
        if (player.tickCount % 3 == 0) {
            Vec3 from = eye.add(look.scale(0.6D)).add(0.0D, -0.15D, 0.0D);
            double len = from.distanceTo(dot);
            for (double d = 1.5D; d < len; d += 2.5D) {
                Vec3 p = from.add(dot.subtract(from).normalize().scale(d));
                server.sendParticles(BEAM, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        // the acoustic signal: beeps that speed up as it locks on, then the tone that sends them
        Lock lock = LOCKS.computeIfAbsent(player, p -> new Lock());
        if (target == null || target != lock.target) {
            lock.target = target;
            lock.ticks = 0;
        } else {
            lock.ticks++;
        }
        // while it is picking a target, the Indoraptors hear it: they roar, then watch the dot
        if (lock.ticks < LOCK_TICKS && player.tickCount % 4 == 0 && IndominusConfig.indoLaserTargeting()) {
            final Vec3 seen = dot;
            final Entity marked = target;
            for (Indoraptor raptor : level.getEntitiesOfClass(Indoraptor.class, player.getBoundingBox().inflate(64.0D),
                    r -> r.isAlive() && r != marked && !r.isBaby())) {
                raptor.hearLaser(player, seen);
            }
        }
        // ... and the Atrociraptors that answer this player's laser (Jurassic World Dominion: trained to it)
        if (lock.ticks < LOCK_TICKS && player.tickCount % 4 == 0) {
            final Vec3 seen = dot;
            final Entity marked = target;
            for (com.prehistoricreborn.entity.Atrociraptor raptor : level.getEntitiesOfClass(com.prehistoricreborn.entity.Atrociraptor.class,
                    player.getBoundingBox().inflate(com.prehistoricreborn.entity.Atrociraptor.LASER_RANGE), r -> r != marked && r.answersLaserOf(player))) {
                raptor.hearLaser(player, seen);
            }
        }
        int every = target == null ? 20 : lock.ticks < LOCK_TICKS ? Math.max(3, 9 - lock.ticks / 3) : 20;
        if (player.tickCount % every == 0) {
            float pitch = target == null ? 1.0F : lock.ticks >= LOCK_TICKS ? 1.6F : 1.15F + lock.ticks * 0.02F;
            level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.INDO_LASER_BEEP.get(), SoundSource.PLAYERS, 0.6F, pitch);
        }
        if (target != null && lock.ticks == LOCK_TICKS) {
            int answered = 0;
            if (IndominusConfig.indoLaserTargeting()) {
                for (Indoraptor raptor : level.getEntitiesOfClass(Indoraptor.class, player.getBoundingBox().inflate(64.0D),
                        r -> r.isAlive() && r != lock.target && !r.isBaby())) {
                    if (target instanceof LivingEntity le) raptor.designate(le, player);
                    else raptor.designateObject(target, player);
                    answered++;
                }
            }
            if (target instanceof LivingEntity le) {
                for (com.prehistoricreborn.entity.Atrociraptor raptor : level.getEntitiesOfClass(com.prehistoricreborn.entity.Atrociraptor.class,
                        player.getBoundingBox().inflate(com.prehistoricreborn.entity.Atrociraptor.LASER_RANGE), r -> r != le)) {
                    if (raptor.laserMark(le, player)) answered++;
                }
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.INDO_LASER_BEEP.get(), SoundSource.PLAYERS, 1.0F, 0.7F);
            player.displayClientMessage(Component.translatable(answered > 0 ? "item.prehistoricreborn.targeting_laser.locked"
                    : "item.prehistoricreborn.targeting_laser.locked_none", target.getDisplayName()), true);
        }
    }

    @Override
    //#if MC >= 12102
    //$$ public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int timeLeft) {
    //$$     if (!level.isClientSide() && user instanceof Player player) LOCKS.remove(player);   // (LOCKS is the server thread's)
    //$$     return true;
    //$$ }
    //#else
    public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int timeLeft) {
        if (!level.isClientSide() && user instanceof Player player) LOCKS.remove(player);   // (LOCKS is the server thread's)
    }
    //#endif

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.prehistoricreborn.targeting_laser.tooltip"));
    }
}
