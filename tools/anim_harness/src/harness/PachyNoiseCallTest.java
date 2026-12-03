package harness;

import com.prehistoricreborn.entity.sound.NoiseCallGate;

/**
 * The Pachycephalosaurus' calls at noises (NoiseCallGate): a bell rung every tick (a redstone clock, a villager, a player
 * spamming it, several bells at once) must draw at most one angry call per cooldown from each animal, a herd must take
 * turns (never two in the same tick), and the listening stance must not loop for the same bell - but a new noise
 * elsewhere is listened to at once.
 */
public final class PachyNoiseCallTest {
    private static int fails;

    private static void check(String what, boolean ok, String detail) {
        System.out.println((ok ? "  ok   " : "  FAIL ") + what + (ok ? "" : " - " + detail));
        if (!ok) fails++;
    }

    public static void main(String[] args) {
        final int cooldown = 15 * 20;
        final int minutes = 3;
        final int ticks = minutes * 60 * 20;
        final int maxCalls = (ticks + cooldown - 1) / cooldown;

        // ---- one animal, a bell every tick (and three bells every tick: several sounds per tick)
        for (int bells : new int[]{1, 3}) {
            NoiseCallGate g = new NoiseCallGate();
            int calls = 0;
            long last = Long.MIN_VALUE;
            long minGap = Long.MAX_VALUE;
            for (long t = 0; t < ticks; t++) {
                for (int b = 0; b < bells; b++) {
                    // each ring reaches several call sites (hearing snap, startle, snarl, the listen grunt, the snort)
                    for (int site = 0; site < 4; site++) {
                        if (g.tryCall(t, cooldown, NoiseCallGate.never())) {
                            calls++;
                            if (last != Long.MIN_VALUE) minGap = Math.min(minGap, t - last);
                            last = t;
                        }
                    }
                }
            }
            check(bells + " bell(s) every tick for " + minutes + " min: at most one call per 15 s", calls <= maxCalls && calls >= maxCalls - 1,
                    calls + " calls (expected ~" + maxCalls + ")");
            check(bells + " bell(s): calls at least 15 s apart", minGap >= cooldown, "min gap " + minGap);
        }
        {
            NoiseCallGate g = new NoiseCallGate();
            check("the first ring is answered at once", g.tryCall(0, cooldown, NoiseCallGate.never()), "denied");
            check("the next ring a tick later is not", !g.tryCall(1, cooldown, NoiseCallGate.never()), "allowed");
            check("one tick short of 15 s: still quiet", !g.tryCall(cooldown - 1, cooldown, NoiseCallGate.never()), "allowed");
            check("15 s on: it calls again", g.tryCall(cooldown, cooldown, NoiseCallGate.never()), "denied");
        }

        // ---- a herd of five, all hearing the same bell every tick (in the same order every tick, as the server does)
        {
            int n = 5;
            NoiseCallGate[] herd = new NoiseCallGate[n];
            for (int i = 0; i < n; i++) herd[i] = new NoiseCallGate();
            int[] calls = new int[n];
            long lastAny = Long.MIN_VALUE;
            long minHerdGap = Long.MAX_VALUE;
            int sameTick = 0;
            for (long t = 0; t < ticks; t++) {
                int thisTick = 0;
                for (int i = 0; i < n; i++) {
                    long newest = NoiseCallGate.never();
                    for (int j = 0; j < n; j++) if (j != i) newest = Math.max(newest, herd[j].lastCall());
                    if (herd[i].tryCall(t, cooldown, newest)) {
                        calls[i]++;
                        thisTick++;
                        if (lastAny != Long.MIN_VALUE) minHerdGap = Math.min(minHerdGap, t - lastAny);
                        lastAny = t;
                    }
                }
                if (thisTick > 1) sameTick++;
            }
            boolean each = true;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) {
                sb.append(calls[i]).append(' ');
                if (calls[i] > maxCalls || calls[i] == 0) each = false;
            }
            check("herd of " + n + ": each calls, at most once per 15 s", each, "calls " + sb);
            check("herd of " + n + ": never two calls in the same tick", sameTick == 0, sameTick + " ticks with several calls");
            check("herd of " + n + ": calls staggered >= " + NoiseCallGate.HERD_SPACING + " ticks apart", minHerdGap >= NoiseCallGate.HERD_SPACING,
                    "min gap " + minHerdGap);
        }

        // ---- the listening stance: once per cooldown for the same bell, at once for a noise elsewhere
        {
            NoiseCallGate g = new NoiseCallGate();
            int listens = 0;
            for (long t = 0; t < ticks; t++) {
                if (g.mayListen(t, cooldown, t == 0)) {
                    g.listened(t);
                    listens++;
                }
            }
            check("same bell every tick: the listening stance at most once per 15 s", listens <= maxCalls, listens + " listens");
            NoiseCallGate h = new NoiseCallGate();
            h.listened(100);
            check("a new noise elsewhere: it listens at once", h.mayListen(101, cooldown, true), "denied");
            check("the same noise again: no", !h.mayListen(101, cooldown, false), "allowed");
        }

        System.out.println(fails == 0 ? "pachycephalosaurus noise calls: all passed" : "pachycephalosaurus noise calls: " + fails + " FAILED");
        if (fails > 0) System.exit(1);
    }
}
