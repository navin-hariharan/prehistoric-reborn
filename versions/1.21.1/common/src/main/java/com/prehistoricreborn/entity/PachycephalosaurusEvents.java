package com.prehistoricreborn.entity;

import net.minecraft.world.phys.HitResult;
import com.prehistoricreborn.platform.event.CommonEvents;
import com.prehistoricreborn.IndominusConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Anything a player throws or shoots that hits a Pachycephalosaurus is a taunt - even what does no harm and never
 * reaches its hurt() (a splash potion, an ender pearl, a fishing hook, a wind charge): it holds a grudge
 * ({@link Pachycephalosaurus#taunt}). Purely a listener; never cancels anything.
 */
public final class PachycephalosaurusEvents {
    private PachycephalosaurusEvents() {}

    public static void register() {
        CommonEvents.PROJECTILE_IMPACT.register(PachycephalosaurusEvents::onImpact);
    }

    private static void onImpact(Projectile projectile, HitResult result) {
        if (!(result instanceof EntityHitResult hit)) return;
        Entity target = hit.getEntity();
        if (target instanceof IndominusPart part) target = part.getParent();
        if (!(target instanceof Pachycephalosaurus pachy) || pachy.level().isClientSide() || !IndominusConfig.pachyTauntByProjectiles()) return;
        if (projectile.getOwner() instanceof Player p) pachy.taunt(p, "hit it with a " + projectile.getType().toShortString());
    }
}
