package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;

/**
 * You can't sleep with an Indoraptor hunting near your house at night ("You may not rest now; there are monsters
 * nearby") - and getting into bed is a sound it hears: it comes for the bed (and the slow reach of its arm is for
 * whoever lies in it).
 */
public final class IndoraptorEvents {
    private static final double RANGE = 48.0D;

    private IndoraptorEvents() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(IndoraptorEvents::onSleep);
    }

    private static void onSleep(CanPlayerSleepEvent event) {
        if (!IndominusConfig.indoPreventSleep() || event.getProblem() != null) return;
        ServerPlayer player = event.getEntity();
        if (player.isCreative() || player.isSpectator()) return;
        Level level = event.getLevel();
        Vec3 bed = Vec3.atCenterOf(event.getPos());
        boolean near = false;
        for (Indoraptor raptor : level.getEntitiesOfClass(Indoraptor.class, new AABB(event.getPos()).inflate(RANGE, 24.0D, RANGE),
                r -> r.isAlive() && !r.isBaby() && !r.isFeigning() && r.getBehaviourState() != IndominusState.SLEEP)) {
            near = true;
            if (raptor.getTarget() == null) {
                ModLog.info("{} hears {} getting into bed at {} - comes for the bed", ModLog.who(raptor), ModLog.who(player),
                        event.getPos().toShortString());
                raptor.onGlimpse(bed);
            }
        }
        if (near) event.setProblem(Player.BedSleepingProblem.NOT_SAFE);
    }
}
