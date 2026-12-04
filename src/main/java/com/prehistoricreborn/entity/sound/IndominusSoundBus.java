package com.prehistoricreborn.entity.sound;

import com.prehistoricreborn.util.ModLog;
import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Sound half of the Indominus' hearing: sounds the SERVER plays are offered to every Indominus within earshot,
 * filtered by the policy in {@link SoundKind} - players, Prehistoric Reborn dinosaurs, doors / redstone, fuses,
 * prey calls (when hungry or hurt). Other mobs' sounds are ignored.
 * <p>
 * Explosions are caught separately through NeoForge's {@link ExplosionEvent.Detonate} (fired for vanilla TNT,
 * creepers, beds, respawn anchors AND other mods' bombs that use the normal explosion system), because their sound
 * is played on the client - they are heard from {@link IndominusConfig#explosionHearingRange()} (250) blocks.
 * <p>
 * Purely a listener: it never cancels or changes anything. Near-zero cost when no Indominus is loaded.
 */
public final class IndominusSoundBus {

    /** Loaded, server-side, living Indominus. Weak so unloaded entities never leak. Server thread only. */
    private static final Set<IndominusRex> ACTIVE = Collections.newSetFromMap(new WeakHashMap<>());
    /** Reaction sounds (a hiss answering a door...) are themselves heard; this keeps that chain shallow. */
    private static int depth;

    private IndominusSoundBus() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, PlayLevelSoundEvent.AtPosition.class, IndominusSoundBus::onAtPosition);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, PlayLevelSoundEvent.AtEntity.class, IndominusSoundBus::onAtEntity);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, ExplosionEvent.Detonate.class, IndominusSoundBus::onExplosion);
        ModLog.info("Indominus hearing registered (sounds, explosions)");
    }

    /** Called by each living animal once it is in a server level (and again if it was untracked). */
    public static void track(IndominusRex rex) {
        ACTIVE.add(rex);
    }

    public static void untrack(IndominusRex rex) {
        ACTIVE.remove(rex);
    }

    private static void onAtPosition(PlayLevelSoundEvent.AtPosition event) {
        dispatchSound(event.getLevel(), event.getPosition(), null, event.getSound(), event.getSource(), event.getNewVolume());
    }

    private static void onAtEntity(PlayLevelSoundEvent.AtEntity event) {
        Entity entity = event.getEntity();
        if (entity == null) return;
        dispatchSound(event.getLevel(), entity.position(), entity, event.getSound(), event.getSource(), event.getNewVolume());
    }

    private static void onExplosion(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        if (!(level instanceof ServerLevel) || ACTIVE.isEmpty()) return;   // (server first: the client thread must never touch ACTIVE)
        Explosion explosion = event.getExplosion();
        // tiny bursts (wind charges...) don't carry like real blasts
        float range = explosion.radius() < 2.0F ? 48.0F : IndominusConfig.explosionHearingRange();
        ModLog.debug("Explosion at {} (radius {}) - audible to Indominus within {} blocks", ModLog.pos(explosion.center()),
                explosion.radius(), range);
        deliver(level, explosion.center(), explosion.getDirectSourceEntity(), 4.0F, SoundKind.EXPLOSION, range);
    }

    private static void dispatchSound(Level level, Vec3 pos, @Nullable Entity entity, @Nullable Holder<SoundEvent> sound,
                                      SoundSource source, float volume) {
        // the client fires these events too (its own sounds, on the render thread): ServerLevel is checked first, because
        // even isEmpty() of a WeakHashMap-backed set purges stale entries - a write - and ACTIVE belongs to the server thread
        if (!(level instanceof ServerLevel) || ACTIVE.isEmpty() || sound == null || volume <= 0.0F) return;
        if (source == SoundSource.MUSIC || source == SoundSource.RECORDS || source == SoundSource.AMBIENT
                || source == SoundSource.WEATHER) {
            return;
        }
        ResourceLocation id = sound.value().getLocation();
        // nobody within the farthest this sound could carry: done, before the costlier lookups below
        float vol = Math.min(volume, 4.0F);
        float reach = id.getPath().contains("explo") ? IndominusConfig.explosionHearingRange()
                : Math.max(SoundKind.FUSE.fixedRange, IndominusRex.earshot(vol));
        if (!anyListener(level, pos, reach)) return;
        // Entity.playSound() plays at the entity's exact position without telling us who made it: look it up
        Entity maker = entity != null ? entity : findMaker(level, pos);
        SoundKind kind = classify(id.getPath(), maker);
        if (kind == null) return;
        // sneaking is silent: a crouching player's footsteps, throws and shots are never heard
        if (HearingRules.sneaking(maker) && maker instanceof Player && (kind == SoundKind.STEP
                || has(id.getPath(), ".throw", ".shoot", "crossbow", ".swing", "sweep"))) {
            return;
        }
        deliver(level, pos, maker, vol, kind, IndominusRex.hearingDistance(kind, vol));
    }

    private static boolean anyListener(Level level, Vec3 pos, float range) {
        double rangeSqr = range * (double) range;
        for (IndominusRex rex : ACTIVE) {
            if (rex.level() == level && !rex.isRemoved() && rex.distanceToSqr(pos) <= rangeSqr) return true;
        }
        return false;
    }

    private static void deliver(Level level, Vec3 pos, @Nullable Entity maker, float volume, SoundKind kind, float range) {
        if (depth >= 2) return;
        double rangeSqr = range * (double) range;
        List<IndominusRex> listeners = null;
        for (IndominusRex rex : ACTIVE) {
            if (rex.level() != level || rex.isRemoved() || !rex.isAlive()) continue;
            if (rex.distanceToSqr(pos) > rangeSqr) continue;
            if (listeners == null) listeners = new ArrayList<>(2);
            listeners.add(rex);
        }
        if (listeners == null) return;
        depth++;
        try {
            for (IndominusRex rex : listeners) {
                if (maker == rex) continue;                       // its own voice / steps
                if (maker instanceof Projectile p && p.getOwner() == rex) continue;
                if (maker == null && kind != SoundKind.EXPLOSION && rex.position().distanceToSqr(pos) < 0.01D) continue;
                rex.onHeard(pos, maker, volume, kind);
            }
        } finally {
            depth--;
        }
    }

    @Nullable
    private static Entity findMaker(Level level, Vec3 pos) {
        List<Entity> found = level.getEntities((Entity) null, new AABB(pos, pos).inflate(0.05D),
                e -> e.position().distanceToSqr(pos) < 1.0E-4D);
        return found.isEmpty() ? null : found.get(0);
    }

    private static boolean has(String path, String... parts) {
        for (String part : parts) {
            if (path.contains(part)) return true;
        }
        return false;
    }

    /** Classifies a sound and applies the hearing policy; null = it doesn't care about this sound. */
    @Nullable
    static SoundKind classify(String path, @Nullable Entity maker) {
        // the Targeting Laser's signal is not a noise to go and look at: the Indoraptor answers it directly
        // (TargetingLaserItem -> Indoraptor#hearLaser / #designate), and the others don't know it
        if (has(path, "targeting_laser")) return null;
        // anything, from anyone
        if (has(path, "explode", "explosion")) return SoundKind.EXPLOSION;
        if (has(path, "primed", "fuse", "ignite")) return SoundKind.FUSE;
        if (has(path, "door", "fence_gate", "lever", "button", "pressure_plate", "tripwire", "note_block", "bell",
                "piston", "dispenser", "dropper", "comparator", "repeater", "chest", "barrel", "shulker_box", "anvil",
                "crafter", "hopper")) {
            return SoundKind.MECHANISM;
        }
        // other Prehistoric Reborn creatures
        if (maker instanceof IndominusRex) return SoundKind.CONSPECIFIC;
        if (HearingRules.isDinosaur(maker) && !(maker instanceof Projectile)) return SoundKind.DINOSAUR;
        // players and what they throw / shoot / ride
        if (HearingRules.playerMade(maker)) {
            if (maker instanceof Projectile) return has(path, ".hit", "land", "break", "throw", "shoot") ? SoundKind.IMPACT : SoundKind.NOISE;
            if (has(path, ".step", "footstep")) return SoundKind.STEP;
            return maker instanceof Player || maker instanceof AbstractVillager ? SoundKind.PLAYER : SoundKind.NOISE;
        }
        // prey calls (only acted on when hungry / hurt)
        if (HearingRules.isFoodAnimal(maker) && !has(path, ".step")) return SoundKind.CREATURE;
        return null;                                          // every other mob, ambient block sounds...: ignored
    }
}
