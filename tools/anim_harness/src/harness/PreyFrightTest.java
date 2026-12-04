package harness;

import com.prehistoricreborn.entity.sound.NoiseCallGate;
import com.prehistoricreborn.entity.sound.PreyFright;
import com.prehistoricreborn.entity.sound.PreyFright.Source;
import com.prehistoricreborn.entity.sound.PreyFright.State;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.entity.sound.SoundResponse;

import java.util.Random;

/**
 * Prey and sounds (SoundResponse, PreyFright): the per-species policy table (prey RUN, the big plant-eaters STAND their
 * ground, only the hunters INVESTIGATE, a tamed pet by its owner stays CALM), what frightens prey, how far it runs, the
 * way it runs (away from the SOUND - behind, beside, in front - bent round walls, never back toward it), the herd taking
 * up the alarm (bounded, staggered) and the rate limits (one flight per burst of noise, calls at most once per cooldown).
 */
public final class PreyFrightTest {
    private static int fails;

    private static void check(String what, boolean ok, String detail) {
        System.out.println((ok ? "  ok   " : "  FAIL ") + what + (ok ? "" : " - " + detail));
        if (!ok) fails++;
    }

    private static void species(String id, boolean herbivore, SoundResponse expected) {
        SoundResponse got = SoundResponse.forSpecies(id, herbivore);
        check(id + " -> " + expected, got == expected, "got " + got);
    }

    /** Angle (degrees) between the flight and straight away from the sound. */
    private static double offAway(double[] dir, double lx, double lz, double sx, double sz) {
        double ax = lx - sx;
        double az = lz - sz;
        double len = Math.sqrt(ax * ax + az * az);
        double dot = (dir[0] * ax + dir[1] * az) / len;
        return Math.toDegrees(Math.acos(Math.max(-1.0D, Math.min(1.0D, dot))));
    }

    private static boolean unit(double[] d) {
        return Math.abs(d[0] * d[0] + d[1] * d[1] - 1.0D) < 1.0E-6D;
    }

    public static void main(String[] args) {
        // ---- the policy table
        for (String id : new String[] {"hypsilophodon", "othnielia", "gallimimus", "parasaurolophus", "corythosaurus", "edmontosaurus", "lambeosaurus", "maiasaura",
                "protoceratops", "microceratus", "oviraptor", "compsognathus"}) {
            species(id, false, SoundResponse.PREY_FLEE);
            species(id, true, SoundResponse.PREY_FLEE);
        }
        for (String id : new String[] {"triceratops", "styracosaurus", "sinoceratops", "ankylosaurus", "stegosaurus", "therizinosaurus",
                "pachycephalosaurus", "brachiosaurus", "diplodocus", "ankylodocus", "apatosaurus", "mamenchisaurus", "camarasaurus", "nigersaurus",
                "dreadnoughtus", "vectipelta"}) {
            species(id, true, SoundResponse.STAND_GROUND);
        }
        for (String id : new String[] {"indominus_rex", "tyrannosaurus_rex", "velociraptor", "microraptor", "dimorphodon", "spinosaurus"}) {
            species(id, false, SoundResponse.INVESTIGATE);
        }
        species("dodo", true, SoundResponse.INVESTIGATE);           // a plant-eater, but fearless and curious: it goes to look
        species("patagotitan", true, SoundResponse.STAND_GROUND);
        species("chasmosaurus", true, SoundResponse.STAND_GROUND);
        species("mammoth", true, SoundResponse.STAND_GROUND);
        species("deinotherium", true, SoundResponse.STAND_GROUND);
        species("elasmotherium", true, SoundResponse.STAND_GROUND);
        species("arsinoitherium", true, SoundResponse.STAND_GROUND);
        species("paraceratherium", true, SoundResponse.STAND_GROUND);
        species("megatherium", true, SoundResponse.STAND_GROUND);
        species("some_new_herbivore", true, SoundResponse.STAND_GROUND);
        species("some_new_hunter", false, SoundResponse.INVESTIGATE);
        int walkers = 0;
        for (SoundResponse r : SoundResponse.values()) if (r.investigates()) walkers++;
        check("only INVESTIGATE walks over to a sound", walkers == 1 && SoundResponse.INVESTIGATE.investigates(), walkers + " responses do");

        // ---- per animal: tamed by its owner / sitting = calm, tamed far from it = its kind, config off = stand
        check("tamed, owner near: CALM", SoundResponse.resolve(SoundResponse.PREY_FLEE, true, false, true, true) == SoundResponse.CALM, "not calm");
        check("tamed, sitting: CALM", SoundResponse.resolve(SoundResponse.PREY_FLEE, true, true, false, true) == SoundResponse.CALM, "not calm");
        check("tamed Microraptor by its owner: CALM", SoundResponse.resolve(SoundResponse.INVESTIGATE, true, false, true, true) == SoundResponse.CALM,
                "not calm");
        check("tamed, owner far: runs like its kind", SoundResponse.resolve(SoundResponse.PREY_FLEE, true, false, false, true) == SoundResponse.PREY_FLEE,
                "not prey");
        check("wild prey: PREY_FLEE", SoundResponse.resolve(SoundResponse.PREY_FLEE, false, false, false, true) == SoundResponse.PREY_FLEE, "not prey");
        check("[prey] fleeFromSounds off: prey stands (never investigates)",
                SoundResponse.resolve(SoundResponse.PREY_FLEE, false, false, false, false) == SoundResponse.STAND_GROUND, "not standing");
        check("wild hunter: INVESTIGATE", SoundResponse.resolve(SoundResponse.INVESTIGATE, false, false, false, true) == SoundResponse.INVESTIGATE,
                "changed");

        // ---- what frightens it
        for (SoundKind k : SoundKind.values()) {
            check("its herd's " + k + " never frightens", !PreyFright.frightens(k, 4.0F, 1.0D, Source.KIN), "frightened");
            check("its friend's " + k + " never frightens", !PreyFright.frightens(k, 4.0F, 1.0D, Source.FRIEND), "frightened");
        }
        for (Source src : Source.values()) {
            check("an animal's call (CREATURE, " + src + ") never frightens", !PreyFright.frightens(SoundKind.CREATURE, 4.0F, 1.0D, src), "frightened");
        }
        check("another plant-eater's footfalls: no", !PreyFright.frightens(SoundKind.CONSPECIFIC, 0.8F, 3.0D, Source.OTHER), "frightened");
        check("another plant-eater's call: no", !PreyFright.frightens(SoundKind.DINOSAUR, 2.0F, 3.0D, Source.OTHER), "frightened");
        check("a hunter's footfalls close by: yes", PreyFright.frightens(SoundKind.CONSPECIFIC, 0.5F, 8.0D, Source.PREDATOR), "calm");
        check("a hunter's roar 30 blocks off: yes", PreyFright.frightens(SoundKind.CONSPECIFIC, 4.0F, 30.0D, Source.PREDATOR), "calm");
        check("a hunter's footfalls 30 blocks off: no", !PreyFright.frightens(SoundKind.CONSPECIFIC, 0.5F, 30.0D, Source.PREDATOR), "frightened");
        check("a player walking 6 blocks off: yes", PreyFright.frightens(SoundKind.STEP, 0.42F, 6.0D, Source.PLAYER), "calm");
        check("a player walking 12 blocks off: no", !PreyFright.frightens(SoundKind.STEP, 0.42F, 12.0D, Source.PLAYER), "frightened");
        check("a player sprinting 12 blocks off: yes", PreyFright.frightens(SoundKind.STEP, 0.75F, 12.0D, Source.PLAYER), "calm");
        check("a blast 60 blocks off: yes", PreyFright.frightens(SoundKind.EXPLOSION, 4.0F, 60.0D, Source.NONE), "calm");
        check("a blast 100 blocks off: no (heard, not run from)", !PreyFright.frightens(SoundKind.EXPLOSION, 4.0F, 100.0D, Source.NONE), "frightened");
        check("a blast set off by another animal: yes", PreyFright.frightens(SoundKind.EXPLOSION, 4.0F, 20.0D, Source.OTHER), "calm");
        check("a bell 18 blocks off: yes", PreyFright.frightens(SoundKind.MECHANISM, 2.0F, 18.0D, Source.NONE), "calm");
        check("a door 18 blocks off: no", !PreyFright.frightens(SoundKind.MECHANISM, 1.0F, 18.0D, Source.NONE), "frightened");
        check("a door 10 blocks off: yes", PreyFright.frightens(SoundKind.MECHANISM, 1.0F, 10.0D, Source.NONE), "calm");
        check("an arrow landing 10 blocks off: yes", PreyFright.frightens(SoundKind.IMPACT, 0.9F, 10.0D, Source.PLAYER), "calm");
        check("a block broken 10 blocks off: yes", PreyFright.frightens(SoundKind.NOISE, 1.0F, 10.0D, Source.PLAYER), "calm");
        check("a block broken 20 blocks off: no", !PreyFright.frightens(SoundKind.NOISE, 1.0F, 20.0D, Source.PLAYER), "frightened");

        // ---- how far it runs
        double min = 12.0D;
        double max = 24.0D;
        boolean inRange = true;
        boolean closerFarther = true;
        boolean louderFarther = true;
        for (SoundKind k : SoundKind.values()) {
            if (k == SoundKind.CREATURE) continue;
            double prev = Double.MAX_VALUE;
            for (double d = 0.0D; d <= 64.0D; d += 2.0D) {
                double run = PreyFright.fleeDistance(k, 1.0F, d, min, max);
                if (run < min - 1.0E-9D || run > max + 1.0E-9D) inRange = false;
                if (run > prev + 1.0E-9D) closerFarther = false;
                prev = run;
            }
            if (PreyFright.fleeDistance(k, 2.0F, 4.0D, min, max) < PreyFright.fleeDistance(k, 0.5F, 4.0D, min, max) - 1.0E-9D) louderFarther = false;
        }
        check("it runs " + (int) min + ".." + (int) max + " blocks", inRange, "out of range");
        check("the closer the sound, the farther it runs", closerFarther, "not monotone");
        check("the louder the sound, the farther it runs", louderFarther, "not monotone");
        check("a blast beside it: (nearly) the full distance", PreyFright.fleeDistance(SoundKind.EXPLOSION, 4.0F, 2.0D, min, max) > 22.0D,
                "" + PreyFright.fleeDistance(SoundKind.EXPLOSION, 4.0F, 2.0D, min, max));
        check("never frightened: no run", PreyFright.fleeDistance(SoundKind.CREATURE, 1.0F, 1.0D, min, max) == 0.0D, "runs");

        // ---- which way: away from the SOUND, whatever way it faces
        PreyFright.Blocked open = (dx, dz) -> false;
        double[] d1 = PreyFright.fleeDirection(0, 0, 0, -10, 0.0F, open);              // behind it (facing +z)
        check("sound behind: runs straight ahead (+z)", d1 != null && unit(d1) && d1[1] > 0.999D, d1 == null ? "null" : d1[0] + "," + d1[1]);
        double[] d2 = PreyFright.fleeDirection(0, 0, 0, 10, 0.0F, open);               // in front (facing +z, toward it)
        check("sound in front: turns and runs back (-z), not on toward it", d2 != null && d2[1] < -0.999D, d2 == null ? "null" : d2[0] + "," + d2[1]);
        double[] d3 = PreyFright.fleeDirection(0, 0, 10, 0, 0.0F, open);               // to its left side (+x)
        check("sound to one side (+x): runs to the other side (-x)", d3 != null && d3[0] < -0.999D, d3 == null ? "null" : d3[0] + "," + d3[1]);
        double[] d4 = PreyFright.fleeDirection(0, 0, 0.1, 0.1, 90.0F, open);            // right on top of it
        check("sound on top of it: runs the way it faces", d4 != null && unit(d4) && d4[0] < -0.999D, d4 == null ? "null" : d4[0] + "," + d4[1]);
        // a wall straight away (a cone of +-20 degrees blocked): bends 30 degrees
        PreyFright.Blocked wall = (dx, dz) -> dz > Math.cos(Math.toRadians(20.0D));
        double[] d5 = PreyFright.fleeDirection(0, 0, 0, -10, 0.0F, wall);
        check("wall straight away: bends 30 degrees round it", d5 != null && Math.abs(offAway(d5, 0, 0, 0, -10) - 30.0D) < 0.5D,
                d5 == null ? "null" : "" + offAway(d5, 0, 0, 0, -10));
        // walls everywhere but straight sideways
        PreyFright.Blocked corridor = (dx, dz) -> Math.abs(dz) > 0.01D;
        double[] d6 = PreyFright.fleeDirection(0, 0, 0, -10, 0.0F, corridor);
        check("only sideways open: runs sideways (90 degrees), not back", d6 != null && Math.abs(offAway(d6, 0, 0, 0, -10) - 90.0D) < 0.5D,
                d6 == null ? "null" : "" + offAway(d6, 0, 0, 0, -10));
        // the only open way is back toward the sound: it holds its ground (null)
        PreyFright.Blocked cornered = (dx, dz) -> dz > -0.5D;
        check("cornered (only toward the sound is open): stays and watches", PreyFright.fleeDirection(0, 0, 0, -10, 0.0F, cornered) == null,
                "runs toward it");
        // random walls from random sources: never a flight toward the sound
        Random rnd = new Random(42);
        int toward = 0;
        int ran = 0;
        for (int i = 0; i < 20000; i++) {
            double sx = rnd.nextGaussian() * 10.0D;
            double sz = rnd.nextGaussian() * 10.0D;
            if (sx * sx + sz * sz < 1.0D) continue;
            double c = rnd.nextDouble() * Math.PI * 2.0D;
            double w = rnd.nextDouble() * Math.PI;
            PreyFright.Blocked b = (dx, dz) -> {
                double a = Math.atan2(dz, dx) - c;
                a = Math.atan2(Math.sin(a), Math.cos(a));
                return Math.abs(a) < w;
            };
            double[] d = PreyFright.fleeDirection(0, 0, sx, sz, rnd.nextFloat() * 360.0F, b);
            if (d == null) continue;
            ran++;
            if (offAway(d, 0, 0, sx, sz) > 90.0D + 1.0E-6D || !unit(d)) toward++;
        }
        check("20000 random walls and sounds: never runs toward the sound (" + ran + " flights)", toward == 0, toward + " toward it");

        // ---- the herd: bounded, staggered, nearest first
        boolean bounded = true;
        boolean ordered = true;
        int prevDelay = 0;
        for (int i = 0; i < 40; i++) {
            int dl = PreyFright.herdDelay(i, 2.0D + i);
            if (dl <= 0 || dl > PreyFright.MAX_HERD_DELAY) bounded = false;
            if (dl < prevDelay) ordered = false;
            prevDelay = dl;
        }
        check("herd-mates set off 1.." + PreyFright.MAX_HERD_DELAY + " ticks after", bounded, "out of range");
        check("the nearer herd-mates first", ordered, "not in order");
        check("at most " + PreyFright.MAX_HERD + " herd-mates told, within " + (int) PreyFright.HERD_RADIUS + " blocks",
                PreyFright.MAX_HERD > 0 && PreyFright.MAX_HERD <= 12 && PreyFright.HERD_RADIUS <= 24.0D, "unbounded");
        {
            State mate = new State();
            boolean started = mate.fright(100, 0, 64, -10, 16.0D, PreyFright.herdDelay(2, 8.0D));
            boolean pendingFirst = mate.phase(100) == State.Phase.PENDING;
            boolean runsLater = mate.phase(100 + PreyFright.herdDelay(2, 8.0D)) == State.Phase.RUN;
            check("a herd-mate told of it waits its turn, then runs", started && pendingFirst && runsLater,
                    started + " " + pendingFirst + " " + runsLater);
            check("told again by another herd-mate: no second flight", !mate.fright(103, 0, 64, -10, 16.0D, 3), "second flight");
        }

        // ---- once per burst: footsteps every 8 ticks
        {
            State st = new State();
            int flights = 0;
            for (long t = 0; t < 200; t += 8) if (st.fright(t, 0, 64, -8, 14.0D, 0)) flights++;
            check("a stream of footsteps while it runs: one flight", flights == 1, flights + " flights");
            st.arrived(200);
            check("far enough: it turns and watches", st.phase(200) == State.Phase.WATCH, "" + st.phase(200));
            check("a sound just after it stopped: no new flight yet", !st.fright(210, 0, 64, -8, 14.0D, 0), "flight");
            check("a frightening sound while it watches: off again", st.fright(210 + PreyFright.REFLEE_TICKS, 0, 64, -8, 14.0D, 0), "stays");
            st.arrived(300);
            int calm = 160;
            check("still on edge before calmSeconds", !st.calmed(300 + calm - 1, calm), "calmed");
            st.heard(400);
            check("a faint sound keeps it watching", !st.calmed(300 + calm, calm) && st.calmed(400 + calm, calm), "calmed too soon / never");
            st.calm();
            check("calm again: the next fright is a new flight", st.fright(1000, 0, 64, -8, 14.0D, 0), "no flight");
        }
        {
            State st = new State();
            int jumps = 0;
            for (long t = 0; t < 1200; t += 5) if (st.mayStartle(t)) jumps++;
            check("the startle jump at most once per " + PreyFright.STARTLE_GAP + " ticks", jumps <= 1200 / PreyFright.STARTLE_GAP + 1, jumps + " jumps");
        }
        // ---- the alarm call: a bell rung every half second for a minute, a herd of five - each calls at most once per 8 s
        {
            int cooldown = 160;
            int n = 5;
            State[] herd = new State[n];
            for (int i = 0; i < n; i++) herd[i] = new State();
            int[] calls = new int[n];
            int sameTick = 0;
            for (long t = 0; t < 1200; t += 10) {
                int now = 0;
                for (int i = 0; i < n; i++) {
                    long herdLast = NoiseCallGate.never();
                    for (int j = 0; j < n; j++) if (j != i) herdLast = Math.max(herdLast, herd[j].calls.lastCall());
                    if (herd[i].calls.tryCall(t, cooldown, herdLast)) {
                        calls[i]++;
                        now++;
                    }
                }
                if (now > 1) sameTick++;
            }
            boolean each = true;
            for (int c : calls) if (c > 1200 / cooldown + 1) each = false;
            check("a bell every half second: each animal calls at most once per 8 s", each, java.util.Arrays.toString(calls));
            check("the herd never calls all at once", sameTick == 0, sameTick + " ticks with several calls");
        }

        System.out.println(fails == 0 ? "prey fright: all passed" : "prey fright: " + fails + " FAILED");
        if (fails > 0) System.exit(1);
    }
}
