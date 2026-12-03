package harness;

import com.prehistoricreborn.entity.locomotion.SteerMath;
import com.prehistoricreborn.entity.locomotion.StuckMonitor;

/**
 * The movement layer's speed control and stuck recovery, simulated tick by tick:
 * <ul>
 *   <li>a big animal (the T. rex's turn rates: 8.5 deg/tick running, 11 trotting, 14 walking) runs a path with a 90
 *       and a 135 degree corner, with and without slowing for the corners (SteerMath.cornerFactor): with it, it must
 *       hold the line (small overshoot) and never circle a waypoint;</li>
 *   <li>smooth speed: from a standstill it reaches its run without a jump in speed, and eases in to the end;</li>
 *   <li>the stuck monitor (StuckMonitor): pushing against a trunk -> a sidestep within a second, then backing up, then
 *       the other side, then giving up; an agile animal leaps instead; a free run or a slow stalk never trips it.</li>
 * </ul>
 */
public final class SteerTest {
    static int failures;

    static void check(boolean ok, String what) {
        System.out.println((ok ? "  ok   " : "  FAIL ") + what);
        if (!ok) failures++;
    }

    /** Result of running the path. */
    record Run(double overshoot, int ticks, boolean finished, double maxJerk, double endSpeed, int skid, double entry) {
    }

    static float turnRate(double v) {
        return v > 0.25D ? 8.5F : v > 0.18D ? 11.0F : 14.0F;
    }

    static Run run(boolean brake) {
        double[][] wp = {{0, 0}, {20, 0}, {20, 20}, {6, 34}};
        double x = 0, z = -6, yaw = 0, v = 0;               // yaw: degrees, 0 = +x here
        int next = 1;
        double reach = 1.2D, overshoot = 0, maxJerk = 0, lastV = 0;
        int skid = 0;
        double entry = -1;
        int t = 0;
        double top = 0.33D;
        // first get onto the line at the start
        x = 0;
        z = 0;
        for (; t < 1200 && next < wp.length; t++) {
            double tx = wp[next][0], tz = wp[next][1];
            double dx = tx - x, dz = tz - z;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist < reach) {
                if (next == 1) entry = v;                                // speed going into the 90-degree corner
                next++;
                continue;
            }
            float want = (float) Math.toDegrees(Math.atan2(dz, dx));
            float err = SteerMath.wrap(want - (float) yaw);
            float rate = turnRate(v);
            if (Math.abs(err) > 40.0F && v > 0.2D) skid++;              // swinging round hard at speed
            yaw += Math.max(-rate, Math.min(rate, err));
            double factor = 1.0D;
            float abs = Math.abs(err);
            if (abs > 35.0F) factor *= Math.max(0.3D, Math.min(1.0D, 1.0D - (abs - 35.0D) / 80.0D));
            if (brake && next + 1 < wp.length) {
                double ax = wp[next + 1][0] - tx, az = wp[next + 1][1] - tz;
                double cos = (dx * ax + dz * az) / (dist * Math.sqrt(ax * ax + az * az));
                float corner = (float) Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, cos))));
                factor *= SteerMath.cornerFactor(v, rate, corner, dist, reach);
            }
            if (brake && next == wp.length - 1) {
                factor *= SteerMath.arriveFactor(dist, v, 0.12F * 0.25F);
            }
            double target = top * factor;
            v = brake ? SteerMath.ramp(v, target, 0.4D, 0.06F, 0.12F) : target;
            maxJerk = Math.max(maxJerk, Math.abs(v - lastV));
            lastV = v;
            x += Math.cos(Math.toRadians(yaw)) * v;
            z += Math.sin(Math.toRadians(yaw)) * v;
            // overshoot past the first corner: how far beyond x = 20 it swings; past the second: off the diagonal
            if (next == 2) overshoot = Math.max(overshoot, x - 20.0D);
            if (next == 3) overshoot = Math.max(overshoot, (x + z - 40.0D) / Math.sqrt(2.0D));
        }
        return new Run(overshoot, t, next >= wp.length, maxJerk, v, skid, entry);
    }

    public static void main(String[] args) {
        System.out.println("--- corners (a T. rex at a run) ---");
        Run raw = run(false);
        Run smart = run(true);
        System.out.printf("  without slowing for corners: overshoot %.2f blocks, %d ticks, %d ticks swinging round hard at speed, finished %s%n",
                raw.overshoot(), raw.ticks(), raw.skid(), raw.finished());
        System.out.printf("  with SteerMath:              overshoot %.2f blocks, %d ticks, %d ticks swinging round hard at speed, finished %s, largest speed step %.3f b/t%n",
                smart.overshoot(), smart.ticks(), smart.skid(), smart.finished(), smart.maxJerk());
        check(smart.finished(), "it gets round both corners and to the end (no circling a waypoint)");
        check(smart.entry() < raw.entry() - 0.03D, String.format("it slows BEFORE the 90-degree corner (enters it at %.2f b/t, not %.2f)", smart.entry(), raw.entry()));
        check(smart.overshoot() < 2.5D, "overshoot under 2.5 blocks");
        check(smart.maxJerk() <= 0.4D * 0.12D + 1.0E-6D, "speed changes smoothly (at most " + String.format("%.3f", 0.4D * 0.12D) + " b/t per tick)");
        check(smart.endSpeed() < 0.2D, "it eases in to the end of the path (" + String.format("%.2f", smart.endSpeed()) + " b/t)");
        check(SteerMath.cornerFactor(0.33D, 8.5F, 10.0F, 3.0D, 1.2D) == 1.0F, "a gentle bend: full speed");
        check(SteerMath.cornerFactor(0.33D, 8.5F, 120.0F, 1.0D, 1.2D) < 0.6F, "a hairpin right ahead: little more than half speed");
        check(SteerMath.cornerFactor(0.33D, 30.0F, 90.0F, 0.5D, 0.5D) > SteerMath.cornerFactor(0.33D, 8.5F, 90.0F, 0.5D, 1.2D),
                "an agile animal keeps more of its speed round the same corner");

        System.out.println("--- stuck recovery ---");
        StuckMonitor m = new StuckMonitor();
        StuckMonitor.Action first = StuckMonitor.Action.NONE;
        int at = -1;
        for (int t = 0; t < 40 && at < 0; t++) {
            StuckMonitor.Action a = m.tick(10.0D, 10.0D, true, 0.3D, true, true, false, false);
            if (a != StuckMonitor.Action.NONE) {
                first = a;
                at = t;
            }
        }
        check(first == StuckMonitor.Action.SIDESTEP_LEFT && at <= 20, "nose against a trunk: steps out to the open side after " + at + " ticks (" + first + ")");
        StuckMonitor.Action[] seq = new StuckMonitor.Action[3];
        for (int k = 0; k < 3; k++) {
            for (int t = 0; t < 80; t++) {
                StuckMonitor.Action a = m.tick(10.0D, 10.0D, true, 0.3D, true, true, true, false);
                if (a != StuckMonitor.Action.NONE) {
                    seq[k] = a;
                    break;
                }
            }
        }
        check(seq[0] == StuckMonitor.Action.BACK_UP && seq[1] != null && seq[1] != StuckMonitor.Action.BACK_UP && seq[2] == StuckMonitor.Action.GIVE_UP,
                "still stuck: backs up, then steps out the other way, then gives up (" + seq[0] + ", " + seq[1] + ", " + seq[2] + ")");
        StuckMonitor leaper = new StuckMonitor();
        StuckMonitor.Action la = StuckMonitor.Action.NONE;
        for (int t = 0; t < 40 && la == StuckMonitor.Action.NONE; t++) la = leaper.tick(0, 0, true, 0.3D, true, true, true, true);
        check(la == StuckMonitor.Action.LEAP, "an agile animal leaps clear instead (" + la + ")");
        StuckMonitor free = new StuckMonitor();
        boolean tripped = false;
        for (int t = 0; t < 400; t++) tripped |= free.tick(t * 0.3D, 0, true, 0.3D, false, true, true, false) != StuckMonitor.Action.NONE;
        check(!tripped, "a free run never trips it");
        StuckMonitor stalk = new StuckMonitor();
        tripped = false;
        for (int t = 0; t < 400; t++) tripped |= stalk.tick(t * 0.06D, 0, true, 0.07D, false, true, true, false) != StuckMonitor.Action.NONE;
        check(!tripped, "nor a slow stalk");
        StuckMonitor brush = new StuckMonitor();
        tripped = false;
        for (int t = 0; t < 400; t++) tripped |= brush.tick(t * 0.25D, 0, true, 0.3D, t % 7 == 0, true, true, false) != StuckMonitor.Action.NONE;
        check(!tripped, "nor brushing past a fence while it keeps moving");

        System.out.println(failures == 0 ? "SteerTest: all passed" : "SteerTest: " + failures + " FAILED");
        if (failures > 0) System.exit(1);
    }
}
