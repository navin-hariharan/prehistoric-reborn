package com.prehistoricreborn.entity.ai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hunting together ("clever girl"). Pure Java (no Minecraft classes): the game's {@code PackBlackboard} and the harness
 * simulator (HuntSimTest) both drive a {@link Board} - one per quarry - a few times a second.
 * <ol>
 *   <li><b>SET-UP</b>: roles are handed out to the hunters on the same quarry. The CHASER drives the quarry (from
 *       behind - or, next to a wall, a cliff or water, from the open side, driving it into the dead end:
 *       cornering). Two FLANKERS run wide to either side of its line of escape, a little ahead of it, the first on the
 *       side it is not watching (a player's view cone) or, for an animal, the side with the most room to run; a
 *       fourth waits AHEAD on the escape line (the ambush). Watched by a player, the chaser FEINTS: it charges in and
 *       veers off, holding the eye while the others close from the sides.</li>
 *   <li><b>CONVERGE</b>: once the flankers are in place (or the quarry turns into one of them, or time is up), they
 *       all go in at once, each from its own side - spread round the quarry, never piling onto the same spot.</li>
 * </ol>
 * Assignment is by least total running (with a little hysteresis, so roles don't flip back and forth).
 */
public final class PackTactics {
    private PackTactics() {}

    public enum Role {
        CHASER("driving"), FEINT("feinting"), FLANK_LEFT("flanking_left"), FLANK_RIGHT("flanking_right"), AMBUSH("cutting_off"),
        STRIKE("closing_in");

        /** Short key: Jade line, the trace log. */
        public final String key;

        Role(String key) {
            this.key = key;
        }
    }

    public record Hunter(int id, double x, double z, double speed) {}

    /**
     * The quarry: position, velocity (blocks / tick), and where it looks ({@code watchful}: a player - its view cone
     * matters; animals see nearly all round).
     */
    public record Quarry(double x, double z, double vx, double vz, double lookX, double lookZ, boolean watchful) {}

    /**
     * A hunter's job: its role and the point to run to. For STRIKE, {@code sideX, sideZ} is the unit direction (from
     * the quarry) of the side it closes in from: near the quarry it aims at its own intercept point pushed out that way,
     * so the pack doesn't stack up on one spot. Zero for the other roles.
     */
    public record Slot(Role role, double x, double z, double sideX, double sideZ) {
        public Slot(Role role, double x, double z) {
            this(role, x, z, 0.0D, 0.0D);
        }
    }

    /** Most it spends setting up before everyone goes in regardless (ticks). */
    public static final int SETUP_MAX = 100;

    public static final class Board {
        private final Map<Integer, Slot> slots = new HashMap<>();
        private final Map<Integer, Role> assigned = new HashMap<>();
        private boolean converge;
        private long setupStart = Long.MIN_VALUE;
        private long lastUpdate = Long.MIN_VALUE;
        private int size;

        public Slot slot(int id) {
            return this.slots.get(id);
        }

        public boolean converging() {
            return this.converge;
        }

        public int size() {
            return this.size;
        }

        /** Due for an update (every {@code interval} ticks)? */
        public boolean due(long now, int interval) {
            return this.lastUpdate == Long.MIN_VALUE || now - this.lastUpdate >= interval || now < this.lastUpdate;
        }

        /**
         * Re-plan. {@code reach}: about how close a hunter must get to strike; {@code terrain}: the world round the
         * quarry (null: open ground). {@code allowFeint}: the species feints (raptors).
         */
        public void update(long now, List<Hunter> hunters, Quarry q, double reach, EscapePlanner.Terrain terrain, boolean allowFeint) {
            this.lastUpdate = now;
            this.size = hunters.size();
            if (hunters.size() < 2) {
                this.slots.clear();
                this.assigned.clear();
                this.converge = false;
                this.setupStart = Long.MIN_VALUE;
                return;
            }
            if (this.setupStart == Long.MIN_VALUE) this.setupStart = now;
            // escape direction: where it is running - or, standing, away from the pack
            double cx = 0.0D;
            double cz = 0.0D;
            double nearest = Double.MAX_VALUE;
            for (Hunter h : hunters) {
                cx += h.x();
                cz += h.z();
                nearest = Math.min(nearest, Math.hypot(h.x() - q.x(), h.z() - q.z()));
            }
            cx /= hunters.size();
            cz /= hunters.size();
            double sp = Math.hypot(q.vx(), q.vz());
            double ex;
            double ez;
            if (sp > 0.04D) {
                ex = q.vx() / sp;
                ez = q.vz() / sp;
            } else {
                ex = q.x() - cx;
                ez = q.z() - cz;
                double l = Math.hypot(ex, ez);
                if (l < 1.0E-4D) {
                    ex = 1.0D;
                    ez = 0.0D;
                } else {
                    ex /= l;
                    ez /= l;
                }
            }
            // got clean away from all of them: regroup (set up again)
            if (this.converge && nearest > 26.0D) {
                this.converge = false;
                this.setupStart = now;
            }
            if (!this.converge) {
                boolean timeUp = now - this.setupStart > SETUP_MAX;
                boolean onIt = nearest < reach * 2.0D;
                boolean inPlace = !this.slots.isEmpty();
                for (Hunter h : hunters) {
                    Role r = this.assigned.get(h.id());
                    Slot s = this.slots.get(h.id());
                    if (r == null || s == null) {
                        inPlace = false;
                        continue;
                    }
                    if (r == Role.FLANK_LEFT || r == Role.FLANK_RIGHT || r == Role.AMBUSH) {
                        double ds = Math.hypot(h.x() - s.x(), h.z() - s.z());
                        // in its slot - or already level with / ahead of the quarry on its side (cutting it off)
                        double ahead = (h.x() - q.x()) * ex + (h.z() - q.z()) * ez;
                        if (ds > 3.5D && ahead < -1.0D) inPlace = false;
                    }
                }
                if (timeUp || onIt || inPlace) this.converge = true;
            }
            this.slots.clear();
            if (this.converge) {
                this.strikeSlots(hunters, q, reach);
                return;
            }
            this.setupSlots(hunters, q, ex, ez, reach, terrain, allowFeint);
        }

        private void setupSlots(List<Hunter> hunters, Quarry q, double ex, double ez, double reach, EscapePlanner.Terrain terrain,
                                boolean allowFeint) {
            double lx = -ez;                                         // "left" of its escape line
            double lz = ex;
            double sp = Math.hypot(q.vx(), q.vz());
            double radius = EscapePlanner.clamp(4.0D + reach * 2.0D, 6.0D, 10.0D);
            double lead = EscapePlanner.clamp(sp * 25.0D, 3.0D, 9.0D);
            // which flank first: the side the player is NOT watching; for an animal the side with more room to run
            int first = 1;
            if (q.watchful()) {
                double lookSide = q.lookX() * lx + q.lookZ() * lz;     // > 0: looking off to the left
                first = lookSide > 0.0D ? -1 : 1;
            } else if (terrain != null) {
                double roomL = EscapePlanner.freeRun(terrain, q.x(), q.z(), (ex + lx) * 0.7071D, (ez + lz) * 0.7071D, 12, false);
                double roomR = EscapePlanner.freeRun(terrain, q.x(), q.z(), (ex - lx) * 0.7071D, (ez - lz) * 0.7071D, 12, false);
                first = roomL >= roomR ? 1 : -1;
            }
            // cornering: a wall / cliff / water close on one side - the chaser comes from the other side
            double chaseX = q.x() - ex * 3.0D;
            double chaseZ = q.z() - ez * 3.0D;
            if (terrain != null) {
                double[] weak = EscapePlanner.weakestSide(terrain, q.x(), q.z(), 10);
                if (weak != null) {
                    chaseX = q.x() - weak[0] * 3.0D;
                    chaseZ = q.z() - weak[1] * 3.0D;
                }
            }
            List<Role> roles = new ArrayList<>();
            List<double[]> spots = new ArrayList<>();
            roles.add(Role.CHASER);
            spots.add(new double[] {chaseX, chaseZ});
            for (int i = 1; i < hunters.size(); i++) {
                Role r;
                double[] spot;
                if (i == 3) {
                    r = Role.AMBUSH;
                    spot = new double[] {q.x() + ex * 14.0D, q.z() + ez * 14.0D};
                } else {
                    int side = (i % 2 == 1) ? first : -first;
                    double rr = radius * (1.0D + 0.35D * ((i - 1) / 4));
                    r = side > 0 ? Role.FLANK_LEFT : Role.FLANK_RIGHT;
                    spot = new double[] {q.x() + ex * lead * 0.6D + lx * side * rr, q.z() + ez * lead * 0.6D + lz * side * rr};
                }
                roles.add(r);
                spots.add(spot);
            }
            int[] perm = assign(hunters, spots, this.previousOrder(hunters, roles));
            this.assigned.clear();
            for (int i = 0; i < hunters.size(); i++) {
                Hunter h = hunters.get(i);
                int ri = perm[i];
                Role r = roles.get(ri);
                double[] s = spots.get(ri);
                if (r == Role.CHASER && allowFeint && q.watchful()) {
                    // watched by the player: charge in and veer off to one side, holding the eye
                    double tx = h.x() - q.x();
                    double tz = h.z() - q.z();
                    double l = Math.hypot(tx, tz);
                    double look = l < 1.0E-3D ? 0.0D : (q.lookX() * tx + q.lookZ() * tz) / l;
                    if (look > 0.75D && l > 3.0D) {
                        double a = Math.toRadians(50.0D) * first * -1.0D;
                        double rx = (tx / l) * Math.cos(a) - (tz / l) * Math.sin(a);
                        double rz = (tx / l) * Math.sin(a) + (tz / l) * Math.cos(a);
                        r = Role.FEINT;
                        s = new double[] {q.x() + rx * 4.5D, q.z() + rz * 4.5D};
                    }
                }
                this.assigned.put(h.id(), r == Role.FEINT ? Role.CHASER : r);
                this.slots.put(h.id(), new Slot(r, s[0], s[1]));
            }
        }

        /** The role order the hunters had last time (for hysteresis), or null if the pack changed. */
        private int[] previousOrder(List<Hunter> hunters, List<Role> roles) {
            int[] prev = new int[hunters.size()];
            boolean[] used = new boolean[roles.size()];
            for (int i = 0; i < hunters.size(); i++) {
                Role r = this.assigned.get(hunters.get(i).id());
                if (r == null) return null;
                int idx = -1;
                for (int j = 0; j < roles.size(); j++) {
                    if (!used[j] && roles.get(j) == r) {
                        idx = j;
                        break;
                    }
                }
                if (idx < 0) return null;
                used[idx] = true;
                prev[i] = idx;
            }
            return prev;
        }

        /**
         * Everyone in: a striking point for each, spread round the quarry so they come from different sides and
         * don't stack up (each keeps roughly the side it is on).
         */
        private void strikeSlots(List<Hunter> hunters, Quarry q, double reach) {
            int n = hunters.size();
            double[] ang = new double[n];
            Integer[] order = new Integer[n];
            for (int i = 0; i < n; i++) {
                Hunter h = hunters.get(i);
                ang[i] = Math.atan2(h.z() - q.z(), h.x() - q.x());
                order[i] = i;
            }
            java.util.Arrays.sort(order, (a, b) -> Double.compare(ang[a], ang[b]));
            double minSep = Math.min(Math.PI * 2.0D / n, Math.toRadians(100.0D));
            double[] want = new double[n];
            for (int k = 0; k < n; k++) want[k] = ang[order[k]];
            // relax: push neighbours apart until they are minSep apart (a few passes are plenty for n <= 8)
            for (int pass = 0; pass < 12; pass++) {
                for (int k = 0; k < n; k++) {
                    int k2 = (k + 1) % n;
                    double gap = want[k2] - want[k];
                    if (k2 == 0) gap += Math.PI * 2.0D;
                    if (gap < minSep) {
                        double push = (minSep - gap) * 0.5D;
                        want[k] -= push;
                        want[k2] += push;
                    }
                }
            }
            double standoff = Math.max(1.0D, reach * 0.7D);
            double lead = 6.0D;
            for (int k = 0; k < n; k++) {
                Hunter h = hunters.get(order[k]);
                this.slots.put(h.id(), new Slot(Role.STRIKE, q.x() + q.vx() * lead + Math.cos(want[k]) * standoff,
                        q.z() + q.vz() * lead + Math.sin(want[k]) * standoff, Math.cos(want[k]), Math.sin(want[k])));
            }
        }
    }

    /**
     * Hunters to spots: the assignment (hunter i takes spot perm[i]) with the least total running plus a share of the
     * longest run (so they arrive together). All permutations up to 6 hunters, greedy beyond. A previous assignment
     * ({@code prev}, may be null) is kept unless the new one is clearly (20%) better.
     */
    static int[] assign(List<Hunter> hunters, List<double[]> spots, int[] prev) {
        int n = hunters.size();
        double[][] cost = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                cost[i][j] = Math.hypot(hunters.get(i).x() - spots.get(j)[0], hunters.get(i).z() - spots.get(j)[1]);
            }
        }
        int[] best = new int[n];
        double[] bestCost = {Double.MAX_VALUE};
        if (n <= 6) {
            int[] perm = new int[n];
            for (int i = 0; i < n; i++) perm[i] = i;
            permute(perm, 0, cost, best, bestCost);
        } else {
            boolean[] used = new boolean[n];
            for (int i = 0; i < n; i++) {
                int bj = -1;
                for (int j = 0; j < n; j++) if (!used[j] && (bj < 0 || cost[i][j] < cost[i][bj])) bj = j;
                used[bj] = true;
                best[i] = bj;
            }
            bestCost[0] = total(best, cost);
        }
        if (prev != null && prev.length == n && total(prev, cost) <= bestCost[0] * 1.2D) return prev;
        return best;
    }

    private static void permute(int[] p, int k, double[][] cost, int[] best, double[] bestCost) {
        if (k == p.length) {
            double c = total(p, cost);
            if (c < bestCost[0]) {
                bestCost[0] = c;
                System.arraycopy(p, 0, best, 0, p.length);
            }
            return;
        }
        for (int i = k; i < p.length; i++) {
            int t = p[k];
            p[k] = p[i];
            p[i] = t;
            permute(p, k + 1, cost, best, bestCost);
            p[i] = p[k];
            p[k] = t;
        }
    }

    private static double total(int[] p, double[][] cost) {
        double sum = 0.0D;
        double max = 0.0D;
        for (int i = 0; i < p.length; i++) {
            double c = cost[i][p[i]];
            sum += c;
            max = Math.max(max, c);
        }
        return sum + 0.5D * max;
    }

    /**
     * STRIKE: how far out to its own side of the quarry a hunter aims while closing in - half the distance (up to 6
     * blocks), shrinking to a little under its reach at the end. Each comes in along its own spoke.
     */
    public static double strikeOffset(double distToQuarry, double reach) {
        return Math.max(Math.min(reach, distToQuarry * 0.5D), Math.min(3.0D, distToQuarry * 0.3D));
    }

    /**
     * Keeps pack-mates from piling up: if another hunter is already closer to the aim and within {@code spacing} of it,
     * the aim slides sideways (away from that one) by {@code spacing}. (Each STRIKE hunter also comes in along its
     * own spoke: {@link #strikeOffset}.)
     */
    public static double[] spaceOut(double aimX, double aimZ, double selfX, double selfZ, int selfId, List<Hunter> others, double spacing) {
        double mine = Math.hypot(selfX - aimX, selfZ - aimZ);
        for (Hunter h : others) {
            if (h.id() == selfId) continue;
            double dh = Math.hypot(h.x() - aimX, h.z() - aimZ);
            if (dh < spacing && dh < mine) {
                double ox = aimX - h.x();
                double oz = aimZ - h.z();
                double l = Math.hypot(ox, oz);
                if (l < 1.0E-3D) {
                    // right on it: slide perpendicular to my line of approach
                    ox = -(aimZ - selfZ);
                    oz = aimX - selfX;
                    l = Math.max(1.0E-3D, Math.hypot(ox, oz));
                }
                return new double[] {h.x() + ox / l * spacing, h.z() + oz / l * spacing};
            }
        }
        return new double[] {aimX, aimZ};
    }
}
