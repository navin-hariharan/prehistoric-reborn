package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

/**
 * Anything a player throws or shoots that hits a Pachycephalosaurus is a taunt - even what does no harm and never
 * reaches its hurt() (a splash potion, an ender pearl, a fishing hook, a wind charge): it holds a grudge
 * ({@link Pachycephalosaurus#taunt}). Purely a listener; never cancels anything.
 */
public final class PachycephalosaurusEvents {
    private PachycephalosaurusEvents() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, ProjectileImpactEvent.class, PachycephalosaurusEvents::onImpact);
    }

    private static void onImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit)) return;
        Entity target = hit.getEntity();
        if (target instanceof IndominusPart part) target = part.getParent();
        if (!(target instanceof Pachycephalosaurus pachy) || pachy.level().isClientSide() || !IndominusConfig.pachyTauntByProjectiles()) return;
        Projectile projectile = event.getProjectile();
        if (projectile.getOwner() instanceof Player p) pachy.taunt(p, "hit it with a " + projectile.getType().toShortString());
    }
}
