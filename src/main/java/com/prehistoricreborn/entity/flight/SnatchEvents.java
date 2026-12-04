package com.prehistoricreborn.entity.flight;

import com.prehistoricreborn.util.ModLog;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * The player side of the snatch (game bus):
 * <ul>
 *   <li><b>Never fatal</b>: a player a flier has snatched is protected from the moment of the grab until they land
 *       (dropped, struggled free, or let go when the flier was killed): the fall - and the talons themselves - can
 *       take them down to half a heart, never further. The fall damage is capped after armour, Feather Falling,
 *       Protection and Resistance have done their part (LivingDamageEvent.Pre); landing in water, on hay, slime or a
 *       bed reduces it as usual. The flier picks the drop height from the real fall-damage rule to make it hurt
 *       ({@link FlightSnatch}); this cap is the guarantee.</li>
 *   <li><b>Struggling</b>: sneaking (the dismount key) in its grip doesn't simply drop you - each press is a struggle
 *       against the grip ({@link FlightSnatch#onStruggle}); enough of them, or a few hard blows, and it lets go.</li>
 * </ul>
 */
public final class SnatchEvents {
    /** Protected players: UUID -> server tick until which the protection lasts. */
    private static final Map<UUID, Long> PROTECTED = new HashMap<>();
    /** Players a flier has just let go of: no flier snatches them again until this server tick. */
    private static final Map<UUID, Long> DROPPED = new HashMap<>();
    private static long lastPrune;

    private SnatchEvents() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(SnatchEvents::onMount);
        NeoForge.EVENT_BUS.addListener(SnatchEvents::onDamage);
        // the times are the server's tick count, which starts again at 0 with the next world (single player: same UUID)
        NeoForge.EVENT_BUS.addListener(SnatchEvents::onServerStopped);
    }

    /** Protects a snatched player from a deadly fall for the next {@code ticks} ticks (refreshed while it holds them). */
    public static void protect(ServerPlayer player, int ticks) {
        long now = player.server.getTickCount();
        PROTECTED.put(player.getUUID(), now + ticks);
        if (now - lastPrune > 1200) {
            lastPrune = now;
            for (Iterator<Map.Entry<UUID, Long>> it = PROTECTED.entrySet().iterator(); it.hasNext(); ) {
                if (it.next().getValue() < now) it.remove();
            }
            for (Iterator<Map.Entry<UUID, Long>> it = DROPPED.entrySet().iterator(); it.hasNext(); ) {
                if (it.next().getValue() < now) it.remove();
            }
        }
    }

    /** A flier let go of this player: none of them snatches them again for {@code ticks} (no chain of drops). */
    public static void dropped(ServerPlayer player, int ticks) {
        DROPPED.put(player.getUUID(), player.server.getTickCount() + (long) ticks);
    }

    public static boolean recentlyDropped(ServerPlayer player) {
        Long until = DROPPED.get(player.getUUID());
        return until != null && until >= player.server.getTickCount();
    }

    public static boolean isProtected(ServerPlayer player) {
        Long until = PROTECTED.get(player.getUUID());
        return until != null && until >= player.server.getTickCount();
    }

    private static void onMount(EntityMountEvent event) {
        if (!event.isDismounting()) return;
        Entity rider = event.getEntityMounting();
        Entity vehicle = event.getEntityBeingMounted();
        if (!(rider instanceof Player player) || !(vehicle instanceof SnatchingFlier flier)) return;
        if (!player.isAlive() || !vehicle.isAlive() || !player.isShiftKeyDown()) return;   // (teleports, death, logging off: let go)
        if (!flier.snatch().holds(player)) return;
        event.setCanceled(true);
        if (!player.level().isClientSide()) flier.snatch().onStruggle(player);
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        PROTECTED.clear();
        DROPPED.clear();
        lastPrune = 0L;
    }

    private static void onDamage(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !isProtected(player)) return;
        boolean fall = event.getSource().is(DamageTypeTags.IS_FALL);
        if (!fall && !(event.getSource().getEntity() instanceof SnatchingFlier)) return;
        float allowed = Math.max(0.0F, player.getHealth() + player.getAbsorptionAmount() - 1.0F);
        if (event.getNewDamage() > allowed) {
            ModLog.info("{} survives the {} with half a heart (snatched by a flier: {} -> {})", ModLog.who(player),
                    fall ? "fall" : "talons", ModLog.num(event.getNewDamage(), 1), ModLog.num(allowed, 1));
            event.setNewDamage(allowed);
        }
        if (fall) PROTECTED.remove(player.getUUID());                  // landed: that was the fall
    }
}
