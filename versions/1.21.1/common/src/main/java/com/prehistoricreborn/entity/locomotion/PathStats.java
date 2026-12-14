package com.prehistoricreborn.entity.locomotion;

/**
 * Counters for /prehistoricreborn perf: what the dinosaurs' pathfinding costs on this server, since the last reset.
 * Server thread only (the client never counts: single player shares this class with the render thread). Plain
 * increments - nothing here is more than a field write on the hot paths.
 */
public final class PathStats {
    private PathStats() {}

    /** Full searches (GroundPlanner.plan). */
    public static long searches;
    /** Searches that had to wait a tick: the per-world budget (PathBudget) was spent. */
    public static long budgetWaits;
    /** Paths extended to a quarry that moved a little, instead of a new search. */
    public static long extensions;
    public static long nodes;
    public static int maxNodes;
    /** Searches that ended without reaching the goal (out of nodes / range, or no way there). */
    public static long unreached;
    public static long planNanos;
    public static long maxPlanNanos;
    /** Terrain cell reads (McTerrain.kind) and the ones the shared cache didn't have (read from the chunk). */
    public static long terrainReads;
    public static long terrainMisses;
    public static long since = System.nanoTime();

    static void search(int expanded, boolean reached, long nanos) {
        searches++;
        nodes += expanded;
        if (expanded > maxNodes) maxNodes = expanded;
        if (!reached) unreached++;
        planNanos += nanos;
        if (nanos > maxPlanNanos) maxPlanNanos = nanos;
    }

    public static void reset() {
        searches = budgetWaits = extensions = nodes = unreached = planNanos = maxPlanNanos = terrainReads = terrainMisses = 0;
        maxNodes = 0;
        since = System.nanoTime();
    }
}
