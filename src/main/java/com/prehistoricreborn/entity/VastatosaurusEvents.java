package com.prehistoricreborn.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * An opportunistic scavenger with a tyrannosaur's nose: when something dies, every hungry Vastatosaurus rex within
 * ~48 blocks smells the fresh kill and comes to feed on it (or to see what killed it). Purely a listener; never
 * cancels anything.
 */
public final class VastatosaurusEvents {
    private VastatosaurusEvents() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, LivingDeathEvent.class, VastatosaurusEvents::onDeath);
    }

    private static void onDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim instanceof VastatosaurusRex || !(victim.level() instanceof ServerLevel level)) return;
        for (VastatosaurusRex vrex : level.getEntitiesOfClass(VastatosaurusRex.class, new AABB(victim.blockPosition()).inflate(56.0D, 24.0D, 56.0D),
                v -> v.isAlive() && !v.isBaby())) {
            vrex.smellKill(victim);
        }
    }
}
