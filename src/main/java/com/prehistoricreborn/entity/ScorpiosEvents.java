package com.prehistoricreborn.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * "Drawn to electrical sparks" (Camp Cretaceous: it went to the sparking fence in the storm): every Scorpios within
 * 160 blocks of a lightning strike charges over to it. Purely a listener; never cancels anything.
 */
public final class ScorpiosEvents {
    private ScorpiosEvents() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, EntityJoinLevelEvent.class, ScorpiosEvents::onJoin);
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof LightningBolt bolt) || !(event.getLevel() instanceof ServerLevel level)) return;
        for (ScorpiosRex scorpios : level.getEntitiesOfClass(ScorpiosRex.class, new AABB(bolt.blockPosition()).inflate(160.0D, 64.0D, 160.0D),
                s -> s.isAlive() && !s.isBaby())) {
            scorpios.rushTo(bolt.position(), 1.7F, "is drawn to the LIGHTNING strike");
        }
    }
}
