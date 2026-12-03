package harness;

import com.prehistoricreborn.entity.ai.StealthRules;
import java.util.HashSet;
import java.util.Set;

/**
 * Unit tests for StealthRules (entity/ai): the view cone and its edges, range, occlusion (a hand-built block world with
 * an exact voxel ray walk standing in for the game's ClipContext), the multi-point body test and the per-quarry
 * awareness memory with its timings (seen -> aware for stealthForgetSeconds, then forgotten), plus the small hunters'
 * group / hurt rule. Exits 1 on a failure.
 */
public class StealthTest {
    static int fails = 0, checks = 0;

    static void check(String name, boolean got, boolean want) {
        checks++;
        if (got != want) {
            fails++;
            System.out.println("FAIL " + name + ": got " + got + ", want " + want);
        }
    }

    /** Solid unit blocks; an exact (Amanatides-Woo) walk of the cells the segment passes through. */
    static class Blocks implements StealthRules.Occlusion {
        final Set<Long> solid = new HashSet<>();
        int rays;

        static long k(int x, int y, int z) {
            return ((long) (x + 5000) << 40) | ((long) (y + 500) << 20) | (z + 5000);
        }

        void set(int x, int y, int z) {
            solid.add(k(x, y, z));
        }

        void wall(int x, int y0, int y1, int z0, int z1) {
            for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) set(x, y, z);
        }

        @Override
        public boolean clear(double fx, double fy, double fz, double tx, double ty, double tz) {
            rays++;
            int x = (int) Math.floor(fx), y = (int) Math.floor(fy), z = (int) Math.floor(fz);
            int ex = (int) Math.floor(tx), ey = (int) Math.floor(ty), ez = (int) Math.floor(tz);
            double dx = tx - fx, dy = ty - fy, dz = tz - fz;
            int sx = dx > 0 ? 1 : -1, sy = dy > 0 ? 1 : -1, sz = dz > 0 ? 1 : -1;
            double tMaxX = dx == 0 ? Double.MAX_VALUE : ((sx > 0 ? x + 1 - fx : fx - x) / Math.abs(dx));
            double tMaxY = dy == 0 ? Double.MAX_VALUE : ((sy > 0 ? y + 1 - fy : fy - y) / Math.abs(dy));
            double tMaxZ = dz == 0 ? Double.MAX_VALUE : ((sz > 0 ? z + 1 - fz : fz - z) / Math.abs(dz));
            double tdX = dx == 0 ? Double.MAX_VALUE : 1.0 / Math.abs(dx);
            double tdY = dy == 0 ? Double.MAX_VALUE : 1.0 / Math.abs(dy);
            double tdZ = dz == 0 ? Double.MAX_VALUE : 1.0 / Math.abs(dz);
            for (int i = 0; i < 10000; i++) {
                if (solid.contains(k(x, y, z))) return false;
                if (x == ex && y == ey && z == ez) return true;
                if (tMaxX < tMaxY && tMaxX < tMaxZ) {
                    if (tMaxX > 1.0) return true;
                    x += sx; tMaxX += tdX;
                } else if (tMaxY < tMaxZ) {
                    if (tMaxY > 1.0) return true;
                    y += sy; tMaxY += tdY;
                } else {
                    if (tMaxZ > 1.0) return true;
                    z += sz; tMaxZ += tdZ;
                }
            }
            return true;
        }
    }

    /** Direction at {@code deg} degrees off +X, in the horizontal plane. */
    static double[] dir(double deg) {
        double r = Math.toRadians(deg);
        return new double[]{Math.cos(r), 0.0, Math.sin(r)};
    }

    static boolean cone(double lookDeg, double toDeg, double half) {
        double[] l = dir(lookDeg), d = dir(toDeg);
        return StealthRules.inCone(l[0], l[1], l[2], d[0] * 7.0, d[1], d[2] * 7.0, half);   // (d not normalised)
    }

    public static void main(String[] args) {
        // ---- the cone, its edges (60 degrees: the player's), wide (120: prey animals), degenerate cases
        double p = StealthRules.PLAYER_VIEW_HALF_ANGLE;
        check("straight ahead", cone(0, 0, p), true);
        check("59.5 deg: inside", cone(0, 59.5, p), true);
        check("60.5 deg: outside", cone(0, 60.5, p), false);
        check("-59.5 deg (other side): inside", cone(0, -59.5, p), true);
        check("90 deg: outside the player's view", cone(0, 90, p), false);
        check("behind: outside", cone(0, 180, p), false);
        check("looking the other way round the wrap (350 vs 15)", cone(350, 15, p), true);
        double a = StealthRules.ANIMAL_VIEW_HALF_ANGLE;
        check("animal: 90 deg to the side is seen", cone(0, 90, a), true);
        check("animal: 119.5 deg inside", cone(0, 119.5, a), true);
        check("animal: 120.5 deg outside", cone(0, 120.5, a), false);
        check("animal: straight behind is blind", cone(0, 180, a), false);
        check("180 deg sees everything", cone(0, 180, 180.0), true);
        check("point at the eye: inside", StealthRules.inCone(1, 0, 0, 0, 0, 0, 10.0), true);
        check("no look direction: nothing", StealthRules.inCone(0, 0, 0, 1, 0, 0, 60.0), false);
        check("0 deg cone: only dead ahead", StealthRules.inCone(1, 0, 0, 5, 0.0, 0, 0.0), true);
        check("0 deg cone: a hair off is out", StealthRules.inCone(1, 0, 0, 5, 0.01, 0, 0.0), false);
        // looking up (pitch): a hunter below the gaze
        check("looking 70 deg up, hunter level ahead: out", StealthRules.inCone(Math.cos(Math.toRadians(70)), Math.sin(Math.toRadians(70)), 0,
                10, 0, 0, p), false);
        check("looking 50 deg up, hunter level ahead: in", StealthRules.inCone(Math.cos(Math.toRadians(50)), Math.sin(Math.toRadians(50)), 0,
                10, 0, 0, p), true);

        // ---- range and occlusion, several body points
        Blocks w = new Blocks();
        double[] body = {20.5, 6.5, 0.5, 20.5, 3.0, 0.5, 20.5, 7.4, 0.5};      // head, body, top of a big hunter at x=20
        check("open ground, in view", StealthRules.seesAny(0.5, 1.6, 0.5, 1, 0, 0, body, 64, p, w), true);
        check("out of range", StealthRules.seesAny(0.5, 1.6, 0.5, 1, 0, 0, body, 15, p, w), false);
        check("looking away", StealthRules.seesAny(0.5, 1.6, 0.5, -1, 0, 0, body, 64, p, w), false);
        w.wall(10, 0, 2, -3, 3);                                                   // a 3-high wall: the body hidden...
        check("behind a low wall, the head shows over it", StealthRules.seesAny(0.5, 1.6, 0.5, 1, 0, 0, body, 64, p, w), true);
        w.wall(10, 3, 6, -3, 3);                                                   // ... now all of it
        check("behind a high wall: hidden", StealthRules.seesAny(0.5, 1.6, 0.5, 1, 0, 0, body, 64, p, w), false);
        int before = w.rays;
        StealthRules.seesAny(0.5, 1.6, 0.5, -1, 0, 0, body, 64, p, w);
        check("looking away costs no ray (cheap tests first)", w.rays == before, true);
        before = w.rays;
        StealthRules.seesAny(0.5, 1.6, 0.5, 1, 0, 0, body, 5, p, w);
        check("out of range costs no ray", w.rays == before, true);
        Blocks open = new Blocks();
        before = open.rays;
        StealthRules.seesAny(0.5, 1.6, 0.5, 1, 0, 0, body, 64, p, open);
        check("first clear point ends the test (1 ray)", open.rays - before == 1, true);
        // a tree trunk in front of the body only: the head (first point) still clear
        Blocks trunk = new Blocks();
        trunk.wall(15, 0, 2, 0, 0);
        check("trunk hides the legs, not the head", StealthRules.seesAny(0.5, 1.6, 0.5, 1, 0, 0, body, 64, p, trunk), true);
        // only the edge of the body inside the cone: still seen (any point counts)
        double[] wide = {10.5, 1.5, -9.0, 10.5, 1.5, 0.0};                         // tail far to the side, body ahead-ish
        check("one point in the cone is enough", StealthRules.seesAny(0.5, 1.5, 0.5, dir(-90)[0], 0, dir(-90)[2], wide, 64, p, open), true);

        // ---- the sight range by size and light
        check("a big hunter is seen further than a small one",
                StealthRules.sightRange(16, 16, 112, 5.0, 15, false) > StealthRules.sightRange(16, 16, 112, 0.5, 15, false), true);
        check("capped", StealthRules.sightRange(16, 16, 112, 50.0, 15, false) == 112.0, true);
        check("darker: shorter", StealthRules.sightRange(16, 16, 112, 2.0, 0, false) < StealthRules.sightRange(16, 16, 112, 2.0, 15, false), true);
        check("night vision: the dark doesn't matter",
                StealthRules.sightRange(16, 16, 112, 2.0, 0, true) == StealthRules.sightRange(16, 16, 112, 2.0, 15, false), true);

        // ---- the memory: aware for forgetTicks after the last sighting, then forgotten
        long forget = StealthRules.forgetTicks(30.0);
        check("30 s = 600 ticks", forget == 600L, true);
        StealthRules.Memory m = new StealthRules.Memory();
        check("never seen: unaware", m.aware(7, 1000, forget), false);
        check("never seen: sinceSeen MAX", m.sinceSeen(7, 1000) == Long.MAX_VALUE, true);
        m.saw(7, 1000);
        check("just seen: aware", m.aware(7, 1000, forget), true);
        check("599 ticks later: aware", m.aware(7, 1599, forget), true);
        check("600 ticks later: still aware (edge)", m.aware(7, 1600, forget), true);
        check("601 ticks later: forgotten", m.aware(7, 1601, forget), false);
        m.saw(7, 1500);                                                            // seen again: the clock restarts
        check("seen again: aware 30 s from then", m.aware(7, 2100, forget), true);
        check("... and forgotten after", m.aware(7, 2101, forget), false);
        m.saw(7, 1200);                                                            // an older report never rewinds it
        check("an older sighting doesn't rewind", m.sinceSeen(7, 2000) == 500L, true);
        check("other quarry unaffected", m.aware(8, 1500, forget), false);
        check("0 s memory: aware only the same tick", m.aware(7, 1500, 0L) && !m.aware(7, 1501, 0L), true);
        m.forget(7);
        check("forget()", m.aware(7, 1500, forget), false);
        for (int i = 0; i < 40; i++) m.saw(i, 100 + i);
        check("bounded", m.size() <= StealthRules.Memory.MAX_ENTRIES, true);
        check("the oldest dropped first", !m.aware(0, 140, forget) && m.aware(39, 140, forget), true);
        m.prune(100000, forget);
        check("prune drops the forgotten", m.size() == 0, true);

        // ---- a stalk, tick by tick: a quarry that turns round
        StealthRules.Memory s = new StealthRules.Memory();
        boolean everAware = false;
        long spottedAt = -1;
        for (long t = 0; t < 400; t += 4) {
            double look = t < 200 ? 180 : 0;                                       // facing away, then turns round at t=200
            double[] l = dir(look);
            if (StealthRules.seesAny(0.5, 1.6, 0.5, l[0], l[1], l[2], body, 64, p, open)) {
                s.saw(1, t);
                if (spottedAt < 0) spottedAt = t;
            }
            everAware |= s.aware(1, t, forget) && t < 200;
        }
        check("unaware while it looks away", everAware, false);
        check("spotted the moment it turns", spottedAt == 200, true);
        check("aware 30 s after it last looked", s.aware(1, 396 + 600, forget) && !s.aware(1, 396 + 601, forget), true);

        // ---- the small hunters: a group, or a player hurt / asleep
        check("lone, healthy: no", StealthRules.smallHunterAttacks(1, 3, 20, 20, 0.5F, false), false);
        check("pair, healthy: no", StealthRules.smallHunterAttacks(2, 3, 20, 20, 0.5F, false), false);
        check("three: yes", StealthRules.smallHunterAttacks(3, 3, 20, 20, 0.5F, false), true);
        check("lone, half health: yes", StealthRules.smallHunterAttacks(1, 3, 10, 20, 0.5F, false), true);
        check("lone, 11/20: no", StealthRules.smallHunterAttacks(1, 3, 11, 20, 0.5F, false), false);
        check("lone, asleep: yes", StealthRules.smallHunterAttacks(1, 3, 20, 20, 0.5F, true), true);
        check("pack size 1: always", StealthRules.smallHunterAttacks(1, 1, 20, 20, 0.0F, false), true);

        System.out.println(fails == 0 ? "ALL STEALTH TESTS PASSED (" + checks + " checks)" : fails + " of " + checks + " STEALTH TESTS FAILED");
        if (fails > 0) System.exit(1);
    }
}
