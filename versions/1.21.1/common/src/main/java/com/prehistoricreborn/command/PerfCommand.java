package com.prehistoricreborn.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.locomotion.PathStats;
import com.prehistoricreborn.platform.event.CommonEvents;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.Locale;

/**
 * {@code /prehistoricreborn perf} (operators): what the mod's animals cost the server - how many are loaded, and their
 * pathfinding since the last {@code /prehistoricreborn perf reset}: full searches, the ones that waited for the
 * per-tick budget, nodes expanded, goals not reached, planner time and the terrain cache's hit rate (PathStats). For
 * modpack reports: what to paste when the server lags with many dinosaurs.
 */
public final class PerfCommand {
    private PerfCommand() {}

    public static void register() {
        CommonEvents.COMMANDS.register(PerfCommand::onRegister);
    }

    private static void onRegister(CommandDispatcher<CommandSourceStack> d, CommandBuildContext context, Commands.CommandSelection selection) {
        d.register(Commands.literal("prehistoricreborn")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("perf")
                        .executes(PerfCommand::show)
                        .then(Commands.literal("reset").executes(PerfCommand::reset))));
    }

    private static int reset(CommandContext<CommandSourceStack> ctx) {
        PathStats.reset();
        ctx.getSource().sendSuccess(() -> Component.literal("Prehistoric Reborn: performance counters reset"), false);
        return 1;
    }

    private static int show(CommandContext<CommandSourceStack> ctx) {
        int animals = 0, moving = 0;
        for (ServerLevel level : ctx.getSource().getServer().getAllLevels()) {
            for (Entity e : level.getAllEntities()) {
                if (e instanceof IndominusRex rex) {
                    animals++;
                    if (rex.getNavigation().isInProgress()) moving++;
                }
            }
        }
        double secs = Math.max(1.0E-3D, (System.nanoTime() - PathStats.since) / 1.0E9D);
        long n = PathStats.searches;
        double reads = PathStats.terrainReads;
        String[] lines = {
                String.format(Locale.ROOT, "Prehistoric Reborn - the last %.0f s (/prehistoricreborn perf reset starts again):", secs),
                String.format(Locale.ROOT, " animals loaded: %d (%d following a path)", animals, moving),
                String.format(Locale.ROOT, " path searches: %d (%.1f/s); waited a tick for the budget: %d; paths extended instead: %d",
                        n, n / secs, PathStats.budgetWaits, PathStats.extensions),
                String.format(Locale.ROOT, " nodes: %.0f per search (max %d); goals not reached: %d (%.0f %%)",
                        n == 0 ? 0.0D : (double) PathStats.nodes / n, PathStats.maxNodes, PathStats.unreached,
                        n == 0 ? 0.0D : 100.0D * PathStats.unreached / n),
                String.format(Locale.ROOT, " planner time: %.2f ms per second (%.2f ms per search, max %.2f ms)",
                        PathStats.planNanos / 1.0E6D / secs, n == 0 ? 0.0D : PathStats.planNanos / 1.0E6D / n, PathStats.maxPlanNanos / 1.0E6D),
                String.format(Locale.ROOT, " terrain cache: %.1f %% hits (%d reads)",
                        reads == 0 ? 100.0D : 100.0D * (1.0D - PathStats.terrainMisses / reads), PathStats.terrainReads)};
        for (String line : lines) ctx.getSource().sendSuccess(() -> Component.literal(line), false);
        return animals;
    }
}
