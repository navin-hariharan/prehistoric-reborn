package harness;

import com.prehistoricreborn.entity.ai.HidingSpotAnalyzer;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Unit tests for HidingSpotAnalyzer on hand-built worlds. */
public class AmbushTest {
    /** Ground at y=0 everywhere (y<=0 solid). Set of extra solid blocks; roofs block "sky" for columns below them. */
    static class World implements HidingSpotAnalyzer.Cells {
        final Set<Long> solid = new HashSet<>();
        final Set<Long> doors = new HashSet<>();
        final Set<Long> leaves = new HashSet<>();
        static long k(int x, int y, int z) { return ((long) (x + 5000) << 40) | ((long) (y + 500) << 20) | (z + 5000); }
        void set(int x, int y, int z) { solid.add(k(x, y, z)); }
        void door(int x, int y, int z) { doors.add(k(x, y, z)); }
        boolean isSolid(int x, int y, int z) { return y <= 0 || solid.contains(k(x, y, z)) || leaves.contains(k(x, y, z)); }
        public boolean walkable(int x, int y, int z) { return doors.contains(k(x, y, z)) || !isSolid(x, y, z); }
        public boolean sky(int x, int y, int z) {
            for (int yy = y; yy < 60; yy++) if (solid.contains(k(x, yy, z)) || doors.contains(k(x, yy, z))) return false; // leaves ignored (NO_LEAVES heightmap)
            return true;
        }
        public boolean floor(int x, int y, int z) { return isSolid(x, y - 1, z) && !leaves.contains(k(x, y - 1, z)); }
    }

    /** Box house x0..x1, z0..z1, walls 1..3, roof at 4. */
    static void house(World w, int x0, int z0, int x1, int z1) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            w.set(x, 4, z);
            boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
            if (edge) for (int y = 1; y <= 3; y++) w.set(x, y, z);
        }
    }

    static void openDoor(World w, int x, int z) { w.solid.remove(World.k(x, 1, z)); w.solid.remove(World.k(x, 2, z)); }
    static void closedDoor(World w, int x, int z) { openDoor(w, x, z); w.door(x, 1, z); w.door(x, 2, z); }

    static int fails = 0;
    static void check(String name, List<HidingSpotAnalyzer.Exit> exits, int expected) {
        int n = exits == null ? -1 : exits.size();
        boolean ok = n == expected;
        if (!ok) fails++;
        System.out.println((ok ? "PASS " : "FAIL ") + name + ": exits=" + n + " expected=" + expected + (exits == null ? "" : " " + exits));
    }

    public static void main(String[] a) {
        World w = new World(); house(w, 0, 0, 8, 6); closedDoor(w, 4, 0);
        check("house, one closed door", HidingSpotAnalyzer.findExits(w, 4, 1, 3, 16, 1800), 1);

        w = new World(); house(w, 0, 0, 8, 6); openDoor(w, 4, 0); openDoor(w, 4, 6);
        check("house, two doors on opposite walls", HidingSpotAnalyzer.findExits(w, 4, 1, 3, 16, 1800), 2);

        w = new World(); house(w, 0, 0, 8, 6); openDoor(w, 3, 0); openDoor(w, 4, 0);
        check("house, double-wide doorway = one exit", HidingSpotAnalyzer.findExits(w, 4, 1, 3, 16, 1800), 1);

        w = new World(); house(w, 0, 0, 8, 6); openDoor(w, 2, 0); openDoor(w, 8, 3); openDoor(w, 5, 6);
        check("house, three doors (no ambush)", HidingSpotAnalyzer.findExits(w, 4, 1, 3, 16, 1800), 3);

        w = new World(); house(w, 0, 0, 8, 6); closedDoor(w, 4, 0); w.solid.remove(World.k(4, 4, 3));
        check("house with a hole in the roof (not an exit)", HidingSpotAnalyzer.findExits(w, 4, 1, 3, 16, 1800), 1);

        w = new World(); house(w, 0, 0, 8, 6); closedDoor(w, 4, 0); w.solid.remove(World.k(0, 2, 3));
        check("house with an open window (jump out = exit at floor? no - window sill has wall below)", HidingSpotAnalyzer.findExits(w, 4, 1, 3, 16, 1800), 1);

        w = new World(); house(w, 0, 0, 8, 6); closedDoor(w, 4, 0);
        check("last seen in the doorway outside", HidingSpotAnalyzer.findExits(w, 4, 1, -1, 16, 1800), 1);

        w = new World();
        check("open field (not indoors)", HidingSpotAnalyzer.findExits(w, 0, 1, 0, 16, 1800), -1);

        w = new World(); for (int x = -30; x <= 30; x++) for (int z = -30; z <= 30; z++) w.set(x, 3, z);   // huge overhang/cave roof
        check("huge covered area (too big)", HidingSpotAnalyzer.findExits(w, 0, 1, 0, 16, 1800), -1);

        w = new World(); house(w, 0, 0, 8, 6); closedDoor(w, 4, 0);
        for (int x = -6; x <= 14; x++) for (int z = -6; z <= 12; z++) for (int y = 7; y <= 9; y++) w.leaves.add(World.k(x, y, z));
        check("house under a forest canopy", HidingSpotAnalyzer.findExits(w, 4, 1, 3, 16, 1800), 1);

        w = new World();
        for (int x = -10; x <= 10; x++) for (int z = 0; z <= 20; z++) for (int y = 1; y <= 8; y++) w.set(x, y, z);   // hillside
        for (int z = 0; z <= 6; z++) { w.solid.remove(World.k(0, 1, z)); w.solid.remove(World.k(0, 2, z)); }          // tunnel
        for (int x = -2; x <= 2; x++) for (int z = 6; z <= 9; z++) for (int y = 1; y <= 3; y++) w.solid.remove(World.k(x, y, z)); // chamber
        check("small cave with one tunnel", HidingSpotAnalyzer.findExits(w, 0, 1, 8, 16, 1800), 1);

        System.out.println(fails == 0 ? "ALL AMBUSH TESTS PASSED" : fails + " FAILED");
        if (fails > 0) System.exit(1);
    }
}
