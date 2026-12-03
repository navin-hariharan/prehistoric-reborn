package com.prehistoricreborn.entity.ai;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Works out whether a spot is an enclosed hiding place (a house, a hut, a small cave) and where its ways out are.
 * <p>
 * Flood-fills the walkable INDOOR cells (no open sky above) from the hiding spot. Doors, trapdoors and gates count
 * as walkable - the player can open them. Every walkable OUTDOOR cell touching the indoor area, at ground level, is
 * an exit; exits next to each other are merged into one opening. If the indoor area is too big (cave system, huge
 * building) or the spot isn't indoors at all, there is nothing to ambush.
 * <p>
 * Pure logic over a {@link Cells} view of the world so it can be unit-tested without Minecraft.
 */
public final class HidingSpotAnalyzer {
    private HidingSpotAnalyzer() {}

    /** Minimal world view: integer block coordinates. */
    public interface Cells {
        /** No collision for a walker (air, plants, open OR closed doors / gates / trapdoors). */
        boolean walkable(int x, int y, int z);

        /** Open sky directly above (outdoors). */
        boolean sky(int x, int y, int z);

        /** Something solid to stand on at this cell's floor. */
        boolean floor(int x, int y, int z);
    }

    /** One way out: centre of a merged opening (block coordinates). */
    public record Exit(double x, double y, double z, int size) {}

    /**
     * @return the exits of the enclosure containing (sx, sy, sz), or null if it is not a small enclosure
     */
    public static List<Exit> findExits(Cells w, int sx, int sy, int sz, int radius, int maxCells) {
        int[] start = findIndoorStart(w, sx, sy, sz);
        if (start == null) return null;
        Set<Long> seen = new HashSet<>();
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        List<int[]> exitCells = new ArrayList<>();
        Set<Long> exitSeen = new HashSet<>();
        queue.add(start);
        seen.add(key(start[0], start[1], start[2]));
        int[][] dirs = {{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, 1, 0}, {0, -1, 0}};
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            for (int[] d : dirs) {
                int x = c[0] + d[0];
                int y = c[1] + d[1];
                int z = c[2] + d[2];
                long k = key(x, y, z);
                if (seen.contains(k)) continue;
                if (!w.walkable(x, y, z)) continue;
                if (Math.abs(x - start[0]) > radius || Math.abs(z - start[2]) > radius || Math.abs(y - start[1]) > radius) {
                    return null;                                   // spills out of the search box: not a small enclosure
                }
                if (w.sky(x, y, z)) {
                    if (d[1] != 0) continue;                       // up through a hole in the roof: not a way out
                    if (openOutside(w, x, y, z)) {
                        // outdoor cell touching the inside: an exit if you can walk out through it
                        if (w.floor(x, y, z) && exitSeen.add(k)) exitCells.add(new int[]{x, y, z});
                        continue;
                    }
                    // a small patch of sky inside (skylight, tiny courtyard): still part of the inside
                }
                seen.add(k);
                if (seen.size() > maxCells) return null;           // too big (cave system / huge building)
                queue.add(new int[]{x, y, z});
            }
        }
        return merge(exitCells);
    }

    /** Does this open-sky cell lead out into the open (rather than being a skylight / closed courtyard)? */
    private static boolean openOutside(Cells w, int sx, int sy, int sz) {
        Set<Long> seen = new HashSet<>();
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{sx, sy, sz});
        seen.add(key(sx, sy, sz));
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            if (seen.size() >= 48 || Math.abs(c[0] - sx) + Math.abs(c[2] - sz) >= 8) return true;
            for (int[] d : dirs) {
                for (int dy = -1; dy <= 1; dy++) {
                    int x = c[0] + d[0];
                    int y = c[1] + dy;
                    int z = c[2] + d[1];
                    long k = key(x, y, z);
                    if (seen.contains(k) || !w.walkable(x, y, z) || !w.sky(x, y, z)) continue;
                    seen.add(k);
                    queue.add(new int[]{x, y, z});
                    break;
                }
            }
        }
        return false;
    }

    /** The hiding spot itself, or an indoor walkable cell right next to it (the last sighting may be in the doorway). */
    private static int[] findIndoorStart(Cells w, int sx, int sy, int sz) {
        for (int r = 0; r <= 2; r++) {
            for (int dy = 0; dy <= 1; dy++) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                        int x = sx + dx;
                        int y = sy + dy;
                        int z = sz + dz;
                        if (w.walkable(x, y, z) && !w.sky(x, y, z)) return new int[]{x, y, z};
                    }
                }
            }
        }
        return null;
    }

    private static List<Exit> merge(List<int[]> cells) {
        List<List<int[]>> groups = new ArrayList<>();
        for (int[] c : cells) {
            List<int[]> home = null;
            for (List<int[]> g : groups) {
                for (int[] o : g) {
                    if (Math.abs(o[0] - c[0]) + Math.abs(o[1] - c[1]) + Math.abs(o[2] - c[2]) <= 3) {
                        home = g;
                        break;
                    }
                }
                if (home != null) break;
            }
            if (home == null) {
                home = new ArrayList<>();
                groups.add(home);
            }
            home.add(c);
        }
        List<Exit> exits = new ArrayList<>();
        for (List<int[]> g : groups) {
            double x = 0;
            double y = 0;
            double z = 0;
            for (int[] c : g) {
                x += c[0] + 0.5D;
                y += c[1];
                z += c[2] + 0.5D;
            }
            exits.add(new Exit(x / g.size(), y / g.size(), z / g.size(), g.size()));
        }
        return exits;
    }

    private static long key(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFF);
    }
}
