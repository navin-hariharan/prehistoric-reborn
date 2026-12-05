package com.prehistoricreborn.entity;

import net.minecraft.world.damagesource.DamageSource;
import com.prehistoricreborn.platform.event.CommonEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

/**
 * The scavenger's nose: when something dies, every hungry Rugops within ~64 blocks smells the fresh blood and comes to
 * feed on the carcass (or to see what died). Purely a listener; never cancels anything.
 */
public final class RugopsEvents {
    private RugopsEvents() {}

    public static void register() {
        CommonEvents.LIVING_DEATH.register(RugopsEvents::onDeath);
    }

    private static void onDeath(LivingEntity victim, DamageSource source) {
        if (victim instanceof Rugops || !(victim.level() instanceof ServerLevel level)) return;
        double r = Rugops.BLOOD_SCENT;
        for (Rugops rugops : level.getEntitiesOfClass(Rugops.class, new AABB(victim.blockPosition()).inflate(r, 24.0D, r),
                g -> g.isAlive() && !g.isBaby())) {
            rugops.smellKill(victim);
        }
    }
}
