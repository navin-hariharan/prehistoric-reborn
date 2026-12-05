package com.prehistoricreborn.entity;

import org.jetbrains.annotations.Nullable;
import net.minecraft.core.BlockPos;
import com.prehistoricreborn.platform.event.CommonEvents;
import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * You can't sleep with an Indoraptor hunting near your house at night ("You may not rest now; there are monsters
 * nearby") - and getting into bed is a sound it hears: it comes for the bed (and the slow reach of its arm is for
 * whoever lies in it).
 */
public final class IndoraptorEvents {
    private static final double RANGE = 48.0D;

    private IndoraptorEvents() {}

    public static void register() {
        CommonEvents.PLAYER_SLEEP.register(IndoraptorEvents::onSleep);
    }

    @Nullable
    private static Player.BedSleepingProblem onSleep(ServerPlayer player, BlockPos pos, @Nullable Player.BedSleepingProblem problem) {
        if (!IndominusConfig.indoPreventSleep() || problem != null) return problem;
        if (player.isCreative() || player.isSpectator()) return problem;
        Level level = player.level();
        Vec3 bed = Vec3.atCenterOf(pos);
        boolean near = false;
        for (Indoraptor raptor : level.getEntitiesOfClass(Indoraptor.class, new AABB(pos).inflate(RANGE, 24.0D, RANGE),
                r -> r.isAlive() && !r.isBaby() && !r.isFeigning() && r.getBehaviourState() != IndominusState.SLEEP)) {
            near = true;
            if (raptor.getTarget() == null) {
                ModLog.info("{} hears {} getting into bed at {} - comes for the bed", ModLog.who(raptor), ModLog.who(player),
                        pos.toShortString());
                raptor.onGlimpse(bed);
            }
        }
        return near ? Player.BedSleepingProblem.NOT_SAFE : null;
    }
}
