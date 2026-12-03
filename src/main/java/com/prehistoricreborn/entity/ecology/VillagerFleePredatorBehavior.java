package com.prehistoricreborn.entity.ecology;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;

/**
 * Villagers panic at a predator the vanilla way, with no flicker. Their hostiles sensor ({@code VILLAGER_HOSTILES})
 * only knows vanilla monster types and rewrites {@code NEAREST_HOSTILE} on every scan - empty for a dinosaur - and the
 * panic activity's {@code VillagerCalmDown} (priority 0) ends the panic in the very tick it finds no hostile. So this
 * behaviour is added to the villager's CORE activity at a priority BELOW 0 ({@link #PRIORITY}): the brain ticks its
 * sensors first, then starts behaviours in priority order, so every tick this one writes the predator back into
 * {@code NEAREST_HOSTILE} right after the sensor and right before the panic trigger ({@code VillagerPanicTrigger}, core
 * priority 0) and the calm-down look at it. The panic package then runs as for a zombie: it flees
 * ({@code SetWalkTargetAwayFrom} NEAREST_HOSTILE), rings no bells it wouldn't ring anyway, and calms down a moment after
 * the predator is gone (the sensor clears the memory, this no longer writes it).
 * <p>
 * Zero duration: it starts, writes the memory and is stopped again in the same tick (canStillUse is false), so it is
 * ready to start again next tick. The predator is the one {@link VanillaMobReactions} found (scanned every 10 ticks).
 */
public class VillagerFleePredatorBehavior extends Behavior<Villager> {
    public static final int PRIORITY = -10;

    public VillagerFleePredatorBehavior() {
        super(ImmutableMap.of(), 0, 0);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Villager villager) {
        return VanillaMobReactions.threatOf(villager) != null;
    }

    @Override
    protected void start(ServerLevel level, Villager villager, long gameTime) {
        LivingEntity threat = VanillaMobReactions.threatOf(villager);
        if (threat != null) villager.getBrain().setMemory(MemoryModuleType.NEAREST_HOSTILE, threat);
    }
}
